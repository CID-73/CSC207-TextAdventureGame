package data;

import app.DemoStory;
import engine.DialogueLine;
import engine.FakeSceneGenerator;
import engine.GameEngine;
import engine.SavedGame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import usecase.SaveDataException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the JSON save file, always in a temporary folder (never the real save file).
 */
public class JsonSavedGameDataAccessTest {

    @TempDir
    Path tempDir;

    private JsonSavedGameDataAccess dataAccess() {
        return new JsonSavedGameDataAccess(tempDir.resolve("saves").resolve(JsonSavedGameDataAccess.FILE_NAME));
    }

    // A game with a generated scene and a conversation, so everything that can be saved is there
    private static GameEngine playedGame() {
        GameEngine game = new GameEngine(DemoStory.create(), "Cid", new FakeSceneGenerator(),
                (npc, scene, history, message) -> "Hmph, " + message);
        game.talkTo(0, "Hello");
        game.choose(1);
        return game;
    }

    @Test
    void testNoSaveAtFirst() {
        assertFalse(dataAccess().hasSavedGame());
        assertThrows(SaveDataException.class, () -> dataAccess().load());
    }

    @Test
    void testSaveThenLoadGivesTheSameGame() throws SaveDataException {
        GameEngine game = playedGame();
        dataAccess().save(game.toSavedGame());

        // A new data access object stands for the next time the game is opened
        JsonSavedGameDataAccess next = dataAccess();
        assertTrue(next.hasSavedGame());
        SavedGame loaded = next.load();

        assertEquals("Cid", loaded.getState().getPlayerName());
        assertEquals("forest", loaded.getState().getCurrentNodeId());
        assertEquals(List.of("square", "forest"), loaded.getState().getHistory());
        assertEquals(1, loaded.getGeneratedCount());
        assertEquals(game.getDescription(), loaded.getStory().getNode("forest").getDescription());
        assertEquals("The Dragon's Cave", loaded.getStory().getTitle());
        assertEquals(2, loaded.getStory().getNpcs().size());

        List<DialogueLine> talk = loaded.getState().getConversation("blacksmith");
        assertEquals(2, talk.size());
        assertEquals(DialogueLine.Speaker.PLAYER, talk.get(0).getSpeaker());
        assertEquals("Hello", talk.get(0).getText());
        assertEquals("Hmph, Hello", talk.get(1).getText());

        // The loaded game can be played on
        GameEngine restored = new GameEngine(loaded, new FakeSceneGenerator(), null);
        assertEquals(game.getDescription(), restored.getDescription());
        restored.choose(0);
        assertEquals(3, restored.toSavedGame().getState().getHistory().size());
    }

    @Test
    void testSavingAgainReplacesTheOldSave() throws SaveDataException, IOException {
        JsonSavedGameDataAccess dataAccess = dataAccess();
        dataAccess.save(new GameEngine(DemoStory.create(), "First").toSavedGame());
        dataAccess.save(new GameEngine(DemoStory.create(), "Second").toSavedGame());

        assertEquals("Second", dataAccess.load().getState().getPlayerName());
        try (var files = Files.list(dataAccess.getFile().getParent())) {
            assertEquals(1, files.count(), "only the save file is left, no temporary files");
        }
    }

    @Test
    void testDamagedFileGivesClearError() throws IOException {
        JsonSavedGameDataAccess dataAccess = dataAccess();
        Files.createDirectories(dataAccess.getFile().getParent());
        Files.writeString(dataAccess.getFile(), "{ not json", StandardCharsets.UTF_8);

        SaveDataException e = assertThrows(SaveDataException.class, dataAccess::load);
        assertEquals("the save file is damaged", e.getMessage());
    }

    @Test
    void testFileWithMissingFieldsGivesClearError() throws IOException {
        JsonSavedGameDataAccess dataAccess = dataAccess();
        Files.createDirectories(dataAccess.getFile().getParent());
        Files.writeString(dataAccess.getFile(), "{ \"version\": 1 }", StandardCharsets.UTF_8);

        SaveDataException e = assertThrows(SaveDataException.class, dataAccess::load);
        assertEquals("the save file is damaged", e.getMessage());
    }

    @Test
    void testFileFromAnotherVersionIsRefused() throws IOException {
        JsonSavedGameDataAccess dataAccess = dataAccess();
        Files.createDirectories(dataAccess.getFile().getParent());
        Files.writeString(dataAccess.getFile(), "{ \"version\": 99 }", StandardCharsets.UTF_8);

        SaveDataException e = assertThrows(SaveDataException.class, dataAccess::load);
        assertTrue(e.getMessage().contains("another version"));
    }

    @Test
    void testHomeFolderSaveIsOutsideTheProject() {
        Path file = JsonSavedGameDataAccess.inHomeFolder().getFile();

        assertTrue(file.startsWith(System.getProperty("user.home")));
        assertTrue(file.endsWith(Path.of(JsonSavedGameDataAccess.FOLDER_NAME, JsonSavedGameDataAccess.FILE_NAME)));
    }
}
