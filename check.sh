#!/bin/sh
# Compiles the game and validates its data. Needs a JDK (9+) and Python 3.
set -e
cd "$(dirname "$0")"
rm -rf build/check && mkdir -p build/check
# Dialogs.java needs JavaFX and is left out, as in web/build.sh.
javac -nowarn --release 8 -encoding ISO-8859-1 -d build/check \
  web/WebLauncher.java $(find trunk/src -name '*.java' ! -name Dialogs.java)
echo "Compile OK"
python3 tools/validate.py "$@"
