# User Stories

These describe what the game does from the player's point of view.
Each story lists what must be true for it to count as done.

| # | Story | In one line |
|---|---|---|
| 1 | [Start a new adventure](#1-start-a-new-adventure) | Enter a name and start playing |
| 2 | [Read scenes and make choices](#2-read-scenes-and-make-choices) | The player decides where the story goes |
| 3 | [Never hit a dead end](#3-never-hit-a-dead-end) | AI writes the scenes nobody has written yet |
| 4 | [Talk to characters](#4-talk-to-characters) | Have a conversation with the people you meet |
| 5 | [Reach an ending and play again](#5-reach-an-ending-and-play-again) | Every story ends, and can start over |
| 6 | [Save and continue later](#6-save-and-continue-later) | Stop playing and pick up where you left off |

---

## 1. Start a new adventure

> As a player, I want to start a new adventure and enter my name,
> so I can jump straight into the story.

**Done when**
- The start screen asks for the player's name and has a Start button.
- Pressing Start (or Enter) opens the first scene of the story, with the story's title and the player's name at the top.
- If the name is left empty, the player is called "Traveller".
- The start screen says whether AI features are on or off, so the player knows what to expect.

## 2. Read scenes and make choices

> As a player, I want to read the current scene and pick from the available choices,
> so that I can shape where the adventure goes.

**Done when**
- Each scene shows its description and a numbered button for every choice.
- Picking a choice moves the player to the scene it leads to.
- While the next scene is being prepared, the player sees "Writing the next scene…" and can't click anything,
  so a choice can't be picked twice.
- If the next scene can't be shown, the player stays where they are and sees a short message explaining why.

## 3. Never hit a dead end

> As a player, I want new scenes to be created automatically when I explore a path nobody has written yet,
> so that I never run into a dead end.

**Done when**
- Picking a path that hasn't been written yet creates a new scene that fits the story so far,
  with two or three new choices.
- After 8 AI-written scenes, the story is brought to an ending, so it doesn't go on forever.
- The first time the game is opened, it asks for the player's AI key in a window that hides what is typed,
  remembers the key for next time, and lets the player change or remove it later.
  The player can also choose to play without AI.
- If a new scene can't be created (no AI key, no internet, the AI service is busy),
  the player stays in the current scene and sees a message; they can try again or pick another path.

## 4. Talk to characters

> As a player, I want to open a conversation with a character in the scene, send messages,
> and close it when I'm done, so that I can interact with the characters.

**Done when**
- Every character in the current scene has a "Talk to …" button with their picture (if they have one).
- The conversation window shows the character's picture and everything said so far;
  the player types a message and the character answers in their own personality.
- Characters remember what the player told them earlier, even after leaving and coming back.
- Empty messages are not sent.
- If the character can't answer right now, the window shows "*name* seems lost in thought... try again"
  and keeps the player's message, so it can be sent again.
- Talking never moves the player. To move on, the player first leaves the conversation.

## 5. Reach an ending and play again

> As a player, I want to reach an ending scene when the story concludes and then restart the game,
> so I can try a different path.

**Done when**
- Reaching an ending shows a "Game Over" screen with the ending's text.
- "Play again" goes back to the start screen, and the next game starts from the beginning of the story.

## 6. Save and continue later

> As a player, I want to save my progress and load it from the start menu,
> so I don't have to start over every time.

**Done when**
- During the game, a "Save game" button saves the current progress and confirms it with a message.
- The start menu shows "Continue saved game" whenever there is a saved game, even after the game was closed.
- Continuing returns the player to the exact scene they saved in, with every scene seen so far
  (including AI-written ones) and everything the characters were told.
- There is one save; saving again replaces it.
- The game can't be saved while talking to a character or after the story has ended.
- If the saved game can't be loaded (for example the save is damaged), the start menu says so,
  and the player can still start a new game.
