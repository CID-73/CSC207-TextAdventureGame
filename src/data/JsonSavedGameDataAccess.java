// JsonSavedGameDataAccess: keeps the saved game in a JSON file (by default ~/.csc207-text-adventure/save.json)
//
// JsonSavedGameDataAccess implements SavedGameDataAccess
// - Path file
// + JsonSavedGameDataAccess(Path file)
// + static JsonSavedGameDataAccess inHomeFolder()
// + void save(SavedGame game)
// + SavedGame load()
// + boolean hasSavedGame()
// + Path getFile()
package data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import engine.Choice;
import engine.DialogueLine;
import engine.GameState;
import engine.Npc;
import engine.SavedGame;
import engine.Story;
import engine.StoryNode;
import usecase.SaveDataException;
import usecase.SavedGameDataAccess;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves the game as readable JSON, for example:
 * <pre>
 * {
 *   "version": 1,
 *   "story": { "title": "...", "startNodeId": "square", "nodes": [...], "npcs": [...] },
 *   "state": { "playerName": "Cid", "currentNodeId": "cave", "history": ["square", "cave"],
 *              "conversations": { "blacksmith": [ { "speaker": "PLAYER", "text": "Hello" }, ... ] } },
 *   "generatedCount": 0
 * }
 * </pre>
 * The JSON is built field by field (not by Gson reflection), so the entities don't need
 * to know about JSON, and renaming a private field can't silently break old save files.
 */
public class JsonSavedGameDataAccess implements SavedGameDataAccess {

    /** Version of the file format; files with another version are refused. */
    public static final int FORMAT_VERSION = 1;
    /** Folder in the user's home folder that holds the save file (shared with the API key). */
    public static final String FOLDER_NAME = ".csc207-text-adventure";
    /** Name of the save file. */
    public static final String FILE_NAME = "save.json";

    private final Path file;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    /**
     * @param file where to keep the saved game; tests pass a file in a temporary folder
     */
    public JsonSavedGameDataAccess(Path file) {
        this.file = file;
    }

    /**
     * Creates a data access object that uses ~/.csc207-text-adventure/save.json.
     *
     * @return the data access object for the real save file
     */
    public static JsonSavedGameDataAccess inHomeFolder() {
        return new JsonSavedGameDataAccess(Paths.get(System.getProperty("user.home"), FOLDER_NAME, FILE_NAME));
    }

    public Path getFile() {
        return file;
    }

    @Override
    public boolean hasSavedGame() {
        return Files.isRegularFile(file);
    }

    @Override
    public void save(SavedGame game) throws SaveDataException {
        JsonObject root = new JsonObject();
        root.addProperty("version", FORMAT_VERSION);
        root.add("story", storyToJson(game.getStory()));
        root.add("state", stateToJson(game.getState()));
        root.addProperty("generatedCount", game.getGeneratedCount());

        try {
            Path folder = file.toAbsolutePath().getParent();
            Files.createDirectories(folder);
            // Write a temporary file first, then move it, so a crash never leaves half a save file
            Path temp = Files.createTempFile(folder, "save", ".tmp");
            try {
                try (Writer out = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                    gson.toJson(root, out);
                }
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException e) {
            throw new SaveDataException("the save file could not be written (" + e.getMessage() + ")", e);
        }
    }

    @Override
    public SavedGame load() throws SaveDataException {
        if (!hasSavedGame()) {
            throw new SaveDataException("there is no saved game");
        }
        JsonObject root;
        try (Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            root = JsonParser.parseReader(in).getAsJsonObject();
        } catch (IOException e) {
            throw new SaveDataException("the save file could not be read (" + e.getMessage() + ")", e);
        } catch (JsonParseException | IllegalStateException e) {
            throw new SaveDataException("the save file is damaged", e);
        }

        try {
            int version = root.get("version").getAsInt();
            if (version != FORMAT_VERSION) {
                throw new SaveDataException("the save file was made by another version of the game");
            }
            Story story = storyFromJson(root.getAsJsonObject("story"));
            GameState state = stateFromJson(root.getAsJsonObject("state"));
            return new SavedGame(story, state, root.get("generatedCount").getAsInt());
        } catch (RuntimeException e) {
            // Missing fields (NullPointerException), wrong types, or data the entities refuse
            throw new SaveDataException("the save file is damaged", e);
        }
    }

    // ----- Story -----

    private static JsonObject storyToJson(Story story) {
        JsonObject json = new JsonObject();
        json.addProperty("title", story.getTitle());
        json.addProperty("startNodeId", story.getStartNodeId());

        JsonArray nodes = new JsonArray();
        for (StoryNode node : story.getNodes()) {
            nodes.add(nodeToJson(node));
        }
        json.add("nodes", nodes);

        JsonArray npcs = new JsonArray();
        for (Npc npc : story.getNpcs().values()) {
            JsonObject npcJson = new JsonObject();
            npcJson.addProperty("id", npc.getId());
            npcJson.addProperty("name", npc.getName());
            npcJson.addProperty("persona", npc.getPersona());
            npcs.add(npcJson);
        }
        json.add("npcs", npcs);
        return json;
    }

    private static JsonObject nodeToJson(StoryNode node) {
        JsonObject json = new JsonObject();
        json.addProperty("id", node.getId());
        json.addProperty("description", node.getDescription());
        JsonArray choices = new JsonArray();
        for (Choice choice : node.getChoices()) {
            JsonObject choiceJson = new JsonObject();
            choiceJson.addProperty("text", choice.getText());
            choiceJson.addProperty("targetNodeId", choice.getTargetNodeId());
            choices.add(choiceJson);
        }
        json.add("choices", choices);
        json.add("npcIds", stringsToJson(node.getNpcIds()));
        return json;
    }

    private static Story storyFromJson(JsonObject json) {
        Map<String, StoryNode> nodes = new HashMap<>();
        for (JsonElement element : json.getAsJsonArray("nodes")) {
            StoryNode node = nodeFromJson(element.getAsJsonObject());
            nodes.put(node.getId(), node);
        }
        Map<String, Npc> npcs = new HashMap<>();
        for (JsonElement element : json.getAsJsonArray("npcs")) {
            JsonObject npcJson = element.getAsJsonObject();
            Npc npc = new Npc(npcJson.get("id").getAsString(), npcJson.get("name").getAsString(),
                    npcJson.get("persona").getAsString());
            npcs.put(npc.getId(), npc);
        }
        return new Story(json.get("title").getAsString(), json.get("startNodeId").getAsString(), nodes, npcs);
    }

    private static StoryNode nodeFromJson(JsonObject json) {
        List<Choice> choices = new ArrayList<>();
        for (JsonElement element : json.getAsJsonArray("choices")) {
            JsonObject choiceJson = element.getAsJsonObject();
            choices.add(new Choice(choiceJson.get("text").getAsString(),
                    choiceJson.get("targetNodeId").getAsString()));
        }
        return new StoryNode(json.get("id").getAsString(), json.get("description").getAsString(),
                choices, stringsFromJson(json.getAsJsonArray("npcIds")));
    }

    // ----- Game state -----

    private static JsonObject stateToJson(GameState state) {
        JsonObject json = new JsonObject();
        json.addProperty("playerName", state.getPlayerName());
        json.addProperty("currentNodeId", state.getCurrentNodeId());
        json.add("history", stringsToJson(state.getHistory()));

        JsonObject conversations = new JsonObject();
        for (Map.Entry<String, List<DialogueLine>> entry : state.getConversations().entrySet()) {
            JsonArray lines = new JsonArray();
            for (DialogueLine line : entry.getValue()) {
                JsonObject lineJson = new JsonObject();
                lineJson.addProperty("speaker", line.getSpeaker().name());
                lineJson.addProperty("text", line.getText());
                lines.add(lineJson);
            }
            conversations.add(entry.getKey(), lines);
        }
        json.add("conversations", conversations);
        return json;
    }

    private static GameState stateFromJson(JsonObject json) {
        Map<String, List<DialogueLine>> conversations = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("conversations").entrySet()) {
            List<DialogueLine> lines = new ArrayList<>();
            for (JsonElement element : entry.getValue().getAsJsonArray()) {
                JsonObject lineJson = element.getAsJsonObject();
                lines.add(new DialogueLine(DialogueLine.Speaker.valueOf(lineJson.get("speaker").getAsString()),
                        lineJson.get("text").getAsString()));
            }
            conversations.put(entry.getKey(), lines);
        }
        return new GameState(json.get("playerName").getAsString(), json.get("currentNodeId").getAsString(),
                stringsFromJson(json.getAsJsonArray("history")), conversations);
    }

    // ----- Helpers -----

    private static JsonArray stringsToJson(List<String> strings) {
        JsonArray array = new JsonArray();
        for (String s : strings) {
            array.add(s);
        }
        return array;
    }

    private static List<String> stringsFromJson(JsonArray array) {
        List<String> strings = new ArrayList<>();
        for (JsonElement element : array) {
            strings.add(element.getAsString());
        }
        return strings;
    }
}
