// Portraits: finds the picture of an NPC by name, e.g. "Old Blacksmith" -> resources/portraits/old_blacksmith.png
//
// Portraits
// + static String fileNameFor(String npcName)
// + static ImageIcon icon(String npcName, int size)
package gui;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Loads NPC portraits for the GUI.
 *
 * To give an NPC a portrait, put a square PNG in resources/portraits/ named after the NPC:
 * lower case, with every run of other characters turned into "_".
 * For example "Old Blacksmith" -> old_blacksmith.png, "Cave Hermit" -> cave_hermit.png.
 *
 * NPCs without a picture (e.g. ones Gemini invents) simply get no portrait.
 */
public final class Portraits {

    /** Folder on the classpath that holds the pictures. */
    public static final String FOLDER = "/portraits/";

    // Pictures already read, by file name; null means "looked, but there is no picture"
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private Portraits() {
    }

    /**
     * @param npcName the NPC's name, e.g. "Old Blacksmith"
     * @return the picture's file name, e.g. "old_blacksmith.png"
     */
    public static String fileNameFor(String npcName) {
        String slug = npcName.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
        // Drop "_" at either end, e.g. from "Old Blacksmith!"
        slug = slug.replaceAll("^_+|_+$", "");
        return slug + ".png";
    }

    /**
     * @param npcName the NPC's name
     * @param size    width and height of the icon in pixels
     * @return the portrait scaled to size x size, or null if the NPC has no picture
     */
    public static ImageIcon icon(String npcName, int size) {
        if (npcName == null || npcName.isBlank()) {
            return null;
        }
        BufferedImage image = load(fileNameFor(npcName));
        if (image == null) {
            return null;
        }
        return new ImageIcon(image.getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }

    // Reads a picture once and remembers it (Swing only calls this from the UI thread)
    private static BufferedImage load(String fileName) {
        if (CACHE.containsKey(fileName)) {
            return CACHE.get(fileName);
        }
        BufferedImage image = null;
        try (InputStream in = Portraits.class.getResourceAsStream(FOLDER + fileName)) {
            if (in != null) {
                image = ImageIO.read(in);
            }
        } catch (IOException e) {
            // A broken picture is treated like a missing one: the game still works without it
            image = null;
        }
        CACHE.put(fileName, image);
        return image;
    }
}
