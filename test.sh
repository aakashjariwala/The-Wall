#!/bin/sh
# Compiles the app and its tests, and runs them. Needs Java 11 or newer. The first run downloads JUnit 4 into build/lib.
set -e
cd "$(dirname "$0")"
mkdir -p build/lib build/test

fetch() { # <path on Maven Central> <SHA-256>
  jar="build/lib/$(basename "$1")"
  [ -f "$jar" ] || curl -fsSL "https://repo1.maven.org/maven2/$1" -o "$jar"
  echo "$2  $jar" | shasum -a 256 -c - >/dev/null
}
fetch junit/junit/4.13.2/junit-4.13.2.jar 8e495b634469d64fb8acfa3495a065cbacc8a0fff55ce1e31007be4c16dc57d3
fetch org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar 66fdef91e9739348df7a096aa384a5685f4e875584cce89386a7a47251c4d8e9
JARS=build/lib/junit-4.13.2.jar:build/lib/hamcrest-core-1.3.jar

find "CS Project/src/SocialMedia" -name '*.java' -exec javac -encoding UTF-8 -Xlint:none -cp "$JARS" -d build/test {} +
java -Djava.awt.headless=true -cp "build/test:$JARS" org.junit.runner.JUnitCore SocialMedia.Tester SocialMedia.TestServer
