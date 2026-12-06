// ApiKeyStore: remembers the player's Gemini API key between runs, in a private file in their home folder
//
// ApiKeyStore
// - Path file
// + ApiKeyStore(Path file)
// + static ApiKeyStore inHomeFolder()
// + String load()
// + void save(String key)
// + void clear()
// + Path getFile()
package app;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.PosixFilePermissions;
import java.nio.file.attribute.UserPrincipal;
import java.util.EnumSet;
import java.util.List;
import java.util.Properties;

/**
 * Saves the Gemini API key on this computer so the player only types it once.
 *
 * How the key is kept safe:
 * - It is stored in the player's home folder (e.g. C:\Users\you\.csc207-text-adventure),
 *   never in the project folder, so it can't be committed to git by accident.
 * - The file is made readable by the current user only (Windows ACL, or chmod 600 on Mac/Linux).
 * - It is written to a temporary file first and then moved, so a crash never leaves half a key.
 * The key is not encrypted: anyone logged in as the same user can read it,
 * just like the GEMINI_API_KEY environment variable.
 */
public class ApiKeyStore {

    /** Folder in the user's home folder that holds the settings file. */
    public static final String FOLDER_NAME = ".csc207-text-adventure";
    /** Name of the settings file. */
    public static final String FILE_NAME = "gemini.properties";

    private static final String PROPERTY = "gemini.api.key";

    private final Path file;

    /**
     * @param file where to keep the key; tests pass a file in a temporary folder
     */
    public ApiKeyStore(Path file) {
        this.file = file;
    }

    /**
     * @return a store that keeps the key in ~/.csc207-text-adventure/gemini.properties
     */
    public static ApiKeyStore inHomeFolder() {
        return new ApiKeyStore(Paths.get(System.getProperty("user.home"), FOLDER_NAME, FILE_NAME));
    }

    /**
     * @return the saved key, or null if none is saved (or the file can't be read)
     */
    public String load() {
        if (!Files.isRegularFile(file)) {
            return null;
        }
        Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            properties.load(in);
        } catch (IOException e) {
            return null;
        }
        String key = properties.getProperty(PROPERTY);
        return (key == null || key.isBlank()) ? null : key.trim();
    }

    /**
     * Saves the key, replacing any key saved before.
     *
     * @param key the Gemini API key; must not be blank
     * @throws IOException if the file can't be written
     */
    public void save(String key) throws IOException {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("API key must not be empty");
        }
        Path folder = file.toAbsolutePath().getParent();
        Files.createDirectories(folder);

        Path temp = Files.createTempFile(folder, "gemini", ".tmp");
        try {
            onlyOwnerCanRead(temp);
            Properties properties = new Properties();
            properties.setProperty(PROPERTY, key.trim());
            try (OutputStream out = Files.newOutputStream(temp)) {
                properties.store(out, "Gemini API key for the CSC207 text adventure. Do not share this file.");
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
        onlyOwnerCanRead(file);
    }

    /**
     * Forgets the saved key (deletes the file). Does nothing if no key is saved.
     *
     * @throws IOException if the file exists but can't be deleted
     */
    public void clear() throws IOException {
        Files.deleteIfExists(file);
    }

    /**
     * @return where the key is kept
     */
    public Path getFile() {
        return file;
    }

    // Lets only the current user read and write the file (best effort: skipped if the file system can't do it)
    private static void onlyOwnerCanRead(Path path) {
        try {
            if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
                Files.setPosixFilePermissions(path, PosixFilePermissions.fromString("rw-------"));
                return;
            }
            AclFileAttributeView acl = Files.getFileAttributeView(path, AclFileAttributeView.class);
            if (acl != null) {
                UserPrincipal owner = Files.getOwner(path);
                AclEntry ownerOnly = AclEntry.newBuilder()
                        .setType(AclEntryType.ALLOW)
                        .setPrincipal(owner)
                        .setPermissions(EnumSet.of(
                                AclEntryPermission.READ_DATA, AclEntryPermission.WRITE_DATA,
                                AclEntryPermission.APPEND_DATA, AclEntryPermission.READ_ATTRIBUTES,
                                AclEntryPermission.WRITE_ATTRIBUTES, AclEntryPermission.READ_NAMED_ATTRS,
                                AclEntryPermission.WRITE_NAMED_ATTRS, AclEntryPermission.READ_ACL,
                                AclEntryPermission.WRITE_ACL, AclEntryPermission.DELETE,
                                AclEntryPermission.SYNCHRONIZE))
                        .build();
                acl.setAcl(List.of(ownerOnly));
            }
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            // The key is still saved in the user's own home folder, which other users normally can't open
        }
    }
}
