#!/usr/bin/env bash
# Ultimate Chat Translator — compilation locale du JAR.
#
# Le projet embarque le Gradle wrapper (gradlew, Gradle 9.8) : aucune
# installation de Gradle n'est nécessaire. fabric-loom 1.19 exige un JDK 25
# ou plus pour faire tourner Gradle ; le mod reste compilé en Java 21.
#
# Usage : ./build.sh [clean]
set -euo pipefail
cd "$(dirname "$0")"

RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; NC='\033[0m'

if ! command -v java >/dev/null 2>&1; then
    echo -e "${RED}✗ Java introuvable.${NC} Installe un JDK 25+ :"
    echo "    Arch   : sudo pacman -S jdk-openjdk"
    echo "    Debian : sudo apt install openjdk-25-jdk"
    exit 1
fi

JAVA_MAJOR=$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/ {print $2}')
if [ "${JAVA_MAJOR%%.*}" -lt 25 ]; then
    echo -e "${RED}✗ JDK ${JAVA_MAJOR} détecté, JDK 25 ou plus requis pour la compilation.${NC}"
    echo "  (Le JAR produit fonctionne toujours avec le Java 21 de Minecraft.)"
    exit 1
fi
echo -e "${GREEN}✓ JDK ${JAVA_MAJOR}${NC}"

TASKS=(build)
if [ "${1:-}" = "clean" ]; then
    TASKS=(clean build)
fi

echo -e "${YELLOW}→${NC} Compilation (${TASKS[*]})..."
./gradlew --no-daemon "${TASKS[@]}"

JAR_PATH=$(find build/libs -maxdepth 1 -type f -name 'chat_language_translate-*.jar' ! -name '*-sources.jar' | sort -V | tail -1)
if [ -z "$JAR_PATH" ]; then
    echo -e "${RED}✗ JAR non généré.${NC}"
    exit 1
fi
echo -e "${GREEN}◆ Build réussi :${NC} $JAR_PATH ($(du -h "$JAR_PATH" | cut -f1))"
echo "  Copie-le dans .minecraft/mods/ et lance Minecraft avec Fabric."
