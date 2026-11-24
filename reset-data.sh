#!/bin/sh
# Rewrites data/ with fresh sample data (tools/SampleDataBuilder).
cd "$(dirname "$0")" || exit 1
./build.sh || exit 1
javac --release 17 -encoding UTF-8 -cp bin -d bin tools/SampleDataBuilder.java || exit 1
java -cp bin SampleDataBuilder
