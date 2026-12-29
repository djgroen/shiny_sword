# The Shiny Sword

A Java tactical RPG with walkabout maps and turn-based battles.

## Commands
- `./check.sh` compiles the game and validates the data. Run it before and after changes.
- `python3 tools/validate.py --all` lists every data problem, including known ones.
- `python3 tools/validate.py --update` rewrites `tools/baseline.txt`. Use it after
  fixing problems, never to hide a new one.
- Run the game from `trunk/`, because all data paths are relative to it:
  `cd trunk && java -cp ../build/check Shiny_Sword`
- `web/build.sh` makes the browser build (CheerpJ) in `dist/`.

## Layout
- `trunk/src/`: Java sources. `Shiny_Sword` is the game, `Smee` the map editor.
- `trunk/maps/`: `.smf` maps and `.tiles` tilesets (serialized Java objects),
  `.scriptfile` (map settings and zones), `.entityfile` (who is on the map).
- `trunk/events/`: dialogue and scripted events.
- `trunk/gamefiles/`: monsters, items, classes, shops and so on.

## Rules
- Keep code Java 8 compatible. Sources are compiled as ISO-8859-1.
- `Dialogs.java` needs JavaFX and is excluded from builds.
- Renaming fields or classes that are serialized (`SMF_*`, `state/`) can break
  existing maps and saves.
- File names are case-sensitive on Linux and on the web.

## Data pitfalls
- Entity entries are numbered from 1, event entries from 0. A gap ends loading.
- Event names are shared across files. A name that is already loaded ends the
  loading of the file that repeats it.
- In `.properties`-style files a repeated key silently replaces the earlier one.
