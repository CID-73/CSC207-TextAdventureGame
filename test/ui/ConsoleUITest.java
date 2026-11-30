package ui;

import engine.Choice;
import engine.GameEngine;
import engine.Npc;
import engine.Story;
import engine.StoryNode;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Runs ConsoleUI with scripted input and checks what it prints.
 */
public class ConsoleUITest {

    private String run(GameEngine game, String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new ConsoleUI(game, new Scanner(input), out).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    private GameEngine villageGame() {
        Map<String, Npc> npcs = Map.of("smith", new Npc("smith", "Old Blacksmith", "A grumpy blacksmith"));
        Map<String, StoryNode> nodes = new HashMap<>();
        nodes.put("square", new StoryNode("square", "A village square.",
                List.of(new Choice("Go home", "home"), new Choice("Unwritten path", "missing")),
                List.of("smith")));
        nodes.put("home", new StoryNode("home", "You are home.", List.of()));
        return new GameEngine(new Story("Village", "square", nodes, npcs), "Alex", null,
                (npc, scene, history, message) -> "You said: " + message);
    }

    @Test
    void testPlaysToTheEnd() {
        String output = run(villageGame(), "1\n");

        assertTrue(output.contains("Title: Village"));
        assertTrue(output.contains("Player name: Alex"));
        assertTrue(output.contains("1. Go home"));
        assertTrue(output.contains("You are home."));
        assertTrue(output.contains("The End"));
    }

    @Test
    void testTalkModeShowsRepliesAndReturnsToChoices() {
        String output = run(villageGame(), "T1\nHello\n\nbye\n1\n");

        assertTrue(output.contains("T1. Talk to Old Blacksmith"));
        assertTrue(output.contains("You are talking to Old Blacksmith. Type 'bye' to leave."));
        assertTrue(output.contains("Old Blacksmith: You said: Hello"));
        assertTrue(output.contains("Type something to say, or 'bye' to leave.")); // empty line rejected
        assertTrue(output.contains("You leave Old Blacksmith."));
        assertTrue(output.contains("The End"));
    }

    @Test
    void testInvalidInputAsksAgain() {
        String output = run(villageGame(), "abc\nT9\n1\n");

        assertTrue(output.contains("Your choice (1-2, or T1 to talk): "));
        assertTrue(output.contains("Please enter a number from 1 to 2, or T1 to talk."));
        assertTrue(output.contains("The End"));
    }

    @Test
    void testUnavailableNpcShowsLostInThoughtAndAllowsRetry() {
        Map<String, Npc> npcs = Map.of("smith", new Npc("smith", "Old Blacksmith", "A grumpy blacksmith"));
        Map<String, StoryNode> nodes = new HashMap<>();
        nodes.put("square", new StoryNode("square", "A village square.",
                List.of(new Choice("Go home", "home")), List.of("smith")));
        nodes.put("home", new StoryNode("home", "You are home.", List.of()));
        // No dialogue service, so every talk attempt fails
        GameEngine game = new GameEngine(new Story("Village", "square", nodes, npcs), "Alex");

        String output = run(game, "T1\nHello\nbye\n1\n");

        assertTrue(output.contains("Old Blacksmith seems lost in thought... (try again, or type 'bye')"));
        assertFalse(output.contains("Old Blacksmith: "));
        assertTrue(output.contains("The End"));
    }

    @Test
    void testUnwrittenPathKeepsPlayerInScene() {
        String output = run(villageGame(), "2\n1\n");

        assertTrue(output.contains("That path isn't available yet. Try another choice."));
        assertTrue(output.contains("The End"));
    }

    @Test
    void testRunningOutOfInputSaysGoodbye() {
        assertTrue(run(villageGame(), "").contains("No more input. Goodbye!"));
        assertTrue(run(villageGame(), "T1\nHello\n").contains("No more input. Goodbye!"));
    }
}
