// SaveGameOutputData: what the presenter needs after a successful save
package usecase.savegame;

/**
 * Output data of the Save Game use case.
 */
public final class SaveGameOutputData {

    private final String playerName;
    private final String sceneDescription;

    /**
     * @param playerName       the name of the player whose game was saved
     * @param sceneDescription the scene the game was saved in
     */
    public SaveGameOutputData(String playerName, String sceneDescription) {
        this.playerName = playerName;
        this.sceneDescription = sceneDescription;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getSceneDescription() {
        return sceneDescription;
    }
}
