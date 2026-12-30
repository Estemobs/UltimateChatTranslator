#!/usr/bin/env bash
# Ultimate Chat Translator — local build of the JAR.
#
# The project ships the Gradle wrapper (gradlew, Gradle 9.8): there is no
# need to install Gradle. fabric-loom 1.19 needs JDK 25 or later to run
# Gradle; the mod is still compiled for Java 21.
#
# Usage: ./build.sh [clean]
set -euo pipefail
cd "$(dirname "$0")"

RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; NC='\033[0m'

if ! command -v java >/dev/null 2>&1; then
    echo -e "${RED}✗ Java not found.${NC} Install a JDK 25+:"
    echo "    Arch:   sudo pacman -S jdk-openjdk"
    echo "    Debian: sudo apt install openjdk-25-jdk"
    exit 1
fi

JAVA_MAJOR=$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/ {print $2}')
if [ "${JAVA_MAJOR%%.*}" -lt 25 ]; then
    echo -e "${RED}✗ JDK ${JAVA_MAJOR} found, the build needs JDK 25 or later.${NC}"
    echo "  (The resulting JAR still runs on Minecraft's Java 21.)"
    exit 1
fi
echo -e "${GREEN}✓ JDK ${JAVA_MAJOR}${NC}"

TASKS=(build)
if [ "${1:-}" = "clean" ]; then
    TASKS=(clean build)
fi

echo -e "${YELLOW}→${NC} Building (${TASKS[*]})..."
./gradlew --no-daemon "${TASKS[@]}"

JAR_PATH=$(find build/libs -maxdepth 1 -type f -name 'chat_language_translate-*.jar' ! -name '*-sources.jar' | sort -V | tail -1)
if [ -z "$JAR_PATH" ]; then
    echo -e "${RED}✗ No JAR was produced.${NC}"
    exit 1
fi
echo -e "${GREEN}◆ Build successful:${NC} $JAR_PATH ($(du -h "$JAR_PATH" | cut -f1))"
echo "  Copy it to .minecraft/mods/ and start Minecraft with Fabric."
