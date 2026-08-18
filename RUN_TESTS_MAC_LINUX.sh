#!/usr/bin/env bash
set -euo pipefail

rm -rf bin
mkdir -p bin

javac -cp "lib/junit-platform-console-standalone-1.7.2.jar" -d bin $(find src -name '*.java' -print)
java -jar lib/junit-platform-console-standalone-1.7.2.jar -cp bin --scan-class-path
