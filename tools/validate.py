#!/usr/bin/env python3
"""Checks the game data for mistakes that the game would ignore or trip over.

  validate.py            fail on problems not listed in tools/baseline.txt
  validate.py --all      list every problem
  validate.py --update   record the current problems as the baseline
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
GAME = ROOT / "trunk"
BASELINE = ROOT / "tools" / "baseline.txt"
problems = set()


def rel(path):
    return path.relative_to(GAME).as_posix()


def report(path, message):
    problems.add(f"{rel(path)}: {message}")


def files(pattern):
    return sorted(GAME.glob(pattern))


def properties(path):
    """A small reader for Java .properties files. Reports repeated keys."""
    result, pending = {}, ""
    for raw in path.read_text(encoding="latin-1").splitlines():
        line = pending + raw.lstrip()
        pending = ""
        if not line or line[0] in "#!":
            continue
        if (len(line) - len(line.rstrip("\\"))) % 2:
            pending = line[:-1]
            continue
        match = re.match(r"((?:\\.|[^=:\s\\])*)\s*[=:]?\s*(.*)", line)
        key, value = match.group(1), match.group(2)
        if key and not key.startswith("=") and result.get(key, value) != value:
            report(path, f"key '{key}' is set twice; only the last value is used")
        result[key] = value
    return result


def need(path, target, what):
    """Reports a missing file. Case matters, as on Linux."""
    if not target:
        return
    current = GAME
    for part in Path(target.strip()).parts:
        names = {p.name for p in current.iterdir()} if current.is_dir() else set()
        if part not in names:
            report(path, f"{what} '{target}' not found")
            return
        current = current / part


def check_numbering(path, data, field, start):
    """The game reads entries in order and stops at the first missing number."""
    pattern = re.compile(rf"(\d+)\.{field}$")
    numbers = {int(m.group(1)) for m in map(pattern.match, data) if m}
    expected = start
    while expected in numbers:
        expected += 1
    for number in sorted(n for n in numbers if n > expected):
        report(path, f"entry {number} is never loaded: entry {expected} is missing")
    return sorted(numbers)


def main():
    events = {}  # event name -> files defining it
    loaded = []
    for path in files("events/**/*.events") + [GAME / "gamefiles" / "eventfile"]:
        data = properties(path)
        for n in check_numbering(path, data, "name", 0):
            events.setdefault(data[f"{n}.name"], []).append(rel(path))
        loaded.append((path, data))

    for name, where in sorted(events.items()):
        for file in sorted(set(where)):
            if where.count(file) > 1:
                report(GAME / file, f"event '{name}' is defined twice; loading "
                       "stops at the second one")
        if len(set(where)) > 1:
            first, *others = sorted(set(where))
            report(GAME / first, f"event '{name}' is also defined in "
                   + ", ".join(others))

    def need_event(path, name):
        name = (name or "").strip()
        if name not in ("", "-1", "personality") and name not in events:
            report(path, f"event '{name}' does not exist")

    for path, data in loaded:
        for key, value in data.items():
            if re.match(r"\d+\.next\.\d+$", key):
                need_event(path, value)
            elif re.match(r"\d+\.text\.\d+$", key) and ">>" in value:
                need_event(path, value.split(">>")[1])
            elif re.match(r"\d+\.textfile$", key):
                need(path, value and f"texts/{value}", "text file")

    for path in files("maps/**/*.scriptfile"):
        data = properties(path)
        for key, value in data.items():
            if key == "general.music":
                need(path, value, "music")
            elif key == "general.nextmap" or re.match(r"zone\.\d+\.target$", key):
                need(path, value and f"maps/{value}.scriptfile", "map")
            elif key == "general.mapfile":
                need(path, f"maps/{value}.smf", "map")
            elif key == "general.entityfile":
                need(path, f"maps/{value}.entityfile", "entity file")
            elif key in ("general.linkedtileset", "gen.tileset"):
                need(path, f"maps/{value}", "tileset")
            elif re.match(r"(zone\.\d+|start)\.eventfile$", key):
                need(path, f"events/{value}", "event file")
            elif re.match(r"(zone\.\d+|start)\.event$", key):
                need_event(path, value)

    for path in files("maps/**/*.entityfile"):
        data = properties(path)
        check_numbering(path, data, "source", 1)
        for key, value in data.items():
            if re.match(r"\d+\.(source|atkimage\[\d+\])$", key):
                need(path, value, "image")
            elif re.match(r"\d+\.portrait$", key):
                need(path, value and f"portraits/{value}", "portrait")
            elif re.match(r"\d+\.eventfile$", key):
                need(path, f"events/{value}", "event file")
            elif re.match(r"\d+\.event$", key):
                need_event(path, value)

    for name in ("monsterfile", "itemfile"):
        path = GAME / "gamefiles" / name
        for key, value in properties(path).items():
            if re.search(r"\.(image|atkimage\[\d+\])$", key):
                need(path, value, "image")

    found = sorted(problems)
    if "--update" in sys.argv:
        BASELINE.write_text("".join(p + "\n" for p in found), encoding="utf-8")
        print(f"Baseline written: {len(found)} known problems")
        return 0
    known = set()
    if BASELINE.exists():
        known = set(BASELINE.read_text(encoding="utf-8").splitlines())
    shown = found if "--all" in sys.argv else [p for p in found if p not in known]
    for problem in shown:
        print(problem)
    new = len(problems - known)
    print(f"Data: {new} new, {len(problems & known)} known, "
          f"{len(known - problems)} fixed since baseline")
    return 1 if new else 0


if __name__ == "__main__":
    sys.exit(main())
