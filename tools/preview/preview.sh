#!/bin/bash
# Draws the seasons on this computer, no TV needed. See Preview.java for the arguments; repeat them for more pictures.
# Example: tools/preview/preview.sh out.png 20270310 3 day light 4 8000
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"; SRC="$HERE/../../src/com/roomremote/launcher"; OUT="$HERE/../../build/preview"
JAR=$HOME/android-sdk/platforms/android-34/android.jar
mkdir -p "$OUT"
cd "$SRC"
javac -nowarn -Xlint:-options -d "$OUT" -cp "$JAR" -sourcepath "$HERE/shim" $(find "$HERE/shim" -name '*.java') "$HERE/com/roomremote/launcher/Preview.java" \
  Backdrop.java Beat.java Clouds.java SunView.java DotGrid.java Falling.java Ground.java Visitors.java Decor.java LampView.java TileTop.java Helper.java Look.java Mood.java Season.java Weather.java
cd - >/dev/null
java -Djava.awt.headless=true -cp "$OUT:$JAR" com.roomremote.launcher.Preview "$@"
