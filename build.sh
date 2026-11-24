#!/bin/sh
# Builds SDAMS into bin/. Any warning stops the build.
cd "$(dirname "$0")" || exit 1
rm -rf bin
mkdir bin

# JDK 21+ has a "this-escape" warning that fires on every Swing screen; turn it off only if it exists
LINT="-Xlint:all,-serial"
if javac --help-lint | grep -q "this-escape"; then
  LINT="$LINT,-this-escape"
fi

find src -name "*.java" > bin/sources.txt
if javac --release 17 -encoding UTF-8 "$LINT" -Werror -d bin @bin/sources.txt; then
  echo "BUILD OK"
else
  echo "BUILD FAILED"
  exit 1
fi
