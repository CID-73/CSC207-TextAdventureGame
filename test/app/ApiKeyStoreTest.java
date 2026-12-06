package app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests ApiKeyStore with a file in a temporary folder (never the real home folder).
 */
public class ApiKeyStoreTest {

    @TempDir
    Path tempDir;

    private ApiKeyStore store() {
        return new ApiKeyStore(tempDir.resolve("settings").resolve(ApiKeyStore.FILE_NAME));
    }

    @Test
    void testLoadWithNothingSavedReturnsNull() {
        assertNull(store().load());
    }

    @Test
    void testSaveThenLoadInANewStoreReturnsTheKey() throws IOException {
        // A new ApiKeyStore stands for the next time the game is opened
        store().save("  test-key-123  ");

        assertEquals("test-key-123", store().load());
        assertTrue(Files.isRegularFile(store().getFile()));
    }

    @Test
    void testSaveReplacesTheOldKey() throws IOException {
        ApiKeyStore store = store();
        store.save("old-key");
        store.save("new-key");

        assertEquals("new-key", store.load());
        // Only the settings file is left; the temporary file was moved or deleted
        try (var files = Files.list(store.getFile().getParent())) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void testClearForgetsTheKey() throws IOException {
        ApiKeyStore store = store();
        store.save("test-key");
        store.clear();

        assertNull(store.load());
        assertFalse(Files.exists(store.getFile()));
        // Clearing again does nothing
        store.clear();
    }

    @Test
    void testSaveRejectsBlankKey() {
        assertThrows(IllegalArgumentException.class, () -> store().save("   "));
        assertThrows(IllegalArgumentException.class, () -> store().save(null));
    }

    @Test
    void testHomeFolderStoreIsOutsideTheProject() {
        Path file = ApiKeyStore.inHomeFolder().getFile();

        assertTrue(file.startsWith(System.getProperty("user.home")));
        assertTrue(file.endsWith(Path.of(ApiKeyStore.FOLDER_NAME, ApiKeyStore.FILE_NAME)));
    }
}
