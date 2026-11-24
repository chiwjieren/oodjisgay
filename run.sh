#!/bin/sh
# Builds and starts SDAMS. Run from any folder.
cd "$(dirname "$0")" || exit 1
./build.sh || exit 1
java -cp bin sdams.Main
