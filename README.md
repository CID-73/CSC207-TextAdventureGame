# The Dragon's Cave — an AI-powered text adventure

A story game you play by reading and choosing. Each scene describes where you are and gives you a few
choices; what you pick decides where the story goes. You can talk to the people you meet, and they answer
in their own personality.

The story is never finished: when you take a path nobody has written yet, an AI (Google Gemini) writes the
next scene on the spot, so you never hit a dead end. You can save at any time and continue later.

CSC207 group project. Java 11, Swing.

![A scene with choices, and a conversation with the Old Blacksmith](docs/images/screenshots.png)

---

## What you can do

| | User story |
|---|---|
| 1 | **Start a new adventure** — enter your name and jump straight into the story. |
| 2 | **Read scenes and make choices** — every choice changes where the adventure goes. |
| 3 | **Never hit a dead end** — unwritten paths are written by AI as you explore them. |
| 4 | **Talk to characters** — chat with the people in a scene; they remember what you said. |
| 5 | **Reach an ending and play again** — every story ends, and you can start over. |
| 6 | **Save and continue later** — pick up exactly where you left off. |

Each story, with what must be true for it to be done, is in **[docs/user-stories.md](docs/user-stories.md)**.

---

## Running the game

**You need:** Java 11 or newer. IntelliJ IDEA is the easiest way to run it (it includes Maven).

### In IntelliJ
1. Open the project folder. IntelliJ recognises it as a Maven project
   (if it doesn't, right-click `pom.xml` → *Add as Maven Project*).
2. Open `src/gui/GuiMain.java` and click the green ▶ next to `main`.

### From the command line (with Maven installed)
```
mvn compile exec:java -Dexec.mainClass=gui.GuiMain     # window version
mvn compile exec:java                                  # console version
```

### AI features (optional)
Without a key the game still runs, but only the scenes that are already written can be played
and characters can't answer.

1. Get a free Gemini API key at [Google AI Studio](https://aistudio.google.com/apikey).
2. Start the game. The first time, it asks for the key (what you type is shown as `*`).
   It is remembered for next time; **Change API key** on the start screen replaces or removes it.

Alternatives: set the environment variable `GEMINI_API_KEY` (used when no key was saved in the game,
and by the console version). `GEMINI_MODEL` picks another model (default: `gemini-3.1-flash-lite`).

### Where your data is kept
Everything is stored in your user folder, never in the project, so it can't be committed by accident:

| File | What |
|---|---|
| `~/.csc207-text-adventure/gemini.properties` | your API key (readable by your user account only) |
| `~/.csc207-text-adventure/save.json` | your saved game (readable JSON) |

---

## How it is built

### Clean Architecture

```mermaid
flowchart TB
    subgraph FD["Frameworks & drivers"]
        swing["Swing views<br/>(StartPanel, ScenePanel, DialogueWindow…)"]
        http["Gemini REST API<br/>(GeminiClient)"]
        file["JSON save file<br/>(JsonSavedGameDataAccess)"]
        main["GuiMain / ui.Main / AppSetup<br/>(wire everything together)"]
    end
    subgraph IA["Interface adapters"]
        ctrl["Controllers<br/>GameController, DialogueController, SaveLoadController"]
        pres["Presenters + view models<br/>SaveGamePresenter, LoadGamePresenter, GameViewModel…"]
        gw["Gemini adapters<br/>GeminiSceneGenerator, GeminiNpcDialogueService"]
    end
    subgraph UC["Use cases"]
        game["Game (api) ← GameEngine<br/>play, choose, talk, generate scenes"]
        save["SaveGame / LoadGame interactors"]
        ports["SceneGenerator, NpcDialogueService,<br/>SavedGameDataAccess (interfaces)"]
    end
    subgraph EN["Entities"]
        ent["Story, StoryNode, Choice, Npc, GameState, DialogueLine, SavedGame"]
    end
    FD --> IA --> UC --> EN
    gw -. implements .-> ports
    file -. implements .-> ports
```

Every dependency points inward. The game rules (`engine`) use only the Java standard library: no Swing,
no Gemini, no files. Gemini and the save file are plugged in through interfaces that the inner layers own
(`SceneGenerator`, `NpcDialogueService`, `SavedGameDataAccess`), so they can be replaced by fakes in tests
or by something else later without changing the game.

| Package | Layer | What's in it |
|---|---|---|
| `engine` | Entities + use cases | the story model and the game rules (`GameEngine`) |
| `api` | Use case boundary | `Game` interface and the data the UIs read (`ChoiceView`, `NpcView`) |
| `usecase` | Use cases | Save Game and Load Game (interactors, boundaries, input/output data) |
| `gemini` | Adapters + drivers | turns Gemini's REST API into scenes and NPC replies |
| `data` | Drivers | saves and loads games as JSON |
| `gui` | Adapters + drivers | controllers, presenters, view models and Swing views |
| `ui` | Adapters + drivers | the console version |
| `app` | Main | builds the story, the engine and Gemini; stores the API key |

### Saving a game, step by step
```
"Save game" button → SaveLoadController → SaveGameInteractor → SavedGameDataAccess (interface)
                                                  │                       ↑ implemented by
                                                  │              JsonSavedGameDataAccess (writes save.json)
                                                  └→ SaveGameOutputBoundary → SaveGamePresenter → GameViewModel → ScenePanel
```

### Design choices
- **Dependency Inversion:** the engine defines `SceneGenerator` / `NpcDialogueService`;
  the `gemini` package implements them. The save use cases define `SavedGameDataAccess`; `data` implements it.
- **Single Responsibility:** saving is split into a controller, an interactor, a data access object and a presenter;
  `Portraits` only finds pictures; `ApiKeyStore` only stores the key.
- **Open/Closed:** a character gets a portrait by adding `resources/portraits/<name>.png`, without changing code;
  a different save format needs only a new `SavedGameDataAccess`.
- **Patterns:** Strategy (interchangeable scene generators and dialogue services, real or fake),
  Adapter (`GeminiSceneGenerator` adapts the Gemini API to `SceneGenerator`),
  Facade (`GameEngine` gives both UIs one simple `Game` interface),
  Observer (views listen to view models).
- **Responsive UI:** slow work (waiting for Gemini) runs in the background through `TaskRunner`;
  tests use a runner that does the work immediately, so controllers are tested without threads or Swing.

---

## Tests and code quality

```
mvn test      # all unit tests
mvn verify    # tests + Checkstyle; fails if there is any style problem
```

- **Tests:** the engine, the Gemini adapters (with a fake API), the save/load use cases (with an in-memory store),
  the JSON save file, the controllers (with a `FakeGame`) and the Swing views.
- **Checkstyle:** rules in [`checkstyle.xml`](checkstyle.xml) (based on the Sun checks: 4-space indentation,
  120-character lines, Javadoc on public classes and methods, no `*` imports, no magic numbers outside the GUI).
  Deliberate exceptions are listed with reasons in [`checkstyle-suppressions.xml`](checkstyle-suppressions.xml).
  In IntelliJ, install the *CheckStyle-IDEA* plugin and choose `checkstyle.xml` to see problems while typing.
- **Continuous integration:** [GitHub Actions](.github/workflows/ci.yml) runs `mvn verify` on every pull request
  and every push to `main`.
- **Workflow:** every change goes through a feature branch and a pull request, which is reviewed by a teammate
  and merged only when the checks pass.

---

## Project layout
```
src/
  api/        Game interface and view data
  engine/     story model and game rules
  usecase/    save / load use cases
  gemini/     Gemini client and adapters
  data/       JSON save file
  gui/        Swing GUI (controllers, presenters, view models, views)
  ui/         console version
  app/        wiring, demo story, API key storage
resources/portraits/   character pictures
test/         JUnit 5 tests, same packages as src/
docs/         user stories, screenshots
```
