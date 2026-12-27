#!/bin/sh
# Builds the browser version into ./dist (needs a JDK and zip).
set -e
cd "$(dirname "$0")/.."
rm -rf dist build && mkdir -p dist build
javac -nowarn --release 8 -encoding ISO-8859-1 -d build web/WebLauncher.java $(find trunk/src -name '*.java' ! -name Dialogs.java)
jar cf dist/game.jar -C build .
(cd trunk && zip -qr ../dist/assets.zip config events gamefiles images interface items maps music notes portraits roles sprites texts *.tiles tiles.gif quicksave.dat)
cp web/index.html dist/

