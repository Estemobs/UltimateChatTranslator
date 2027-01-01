#!/usr/bin/env bash
# Adds the screenshots listed below to the Modrinth gallery.
# Pictures whose title is already there are skipped, and nothing is ever deleted:
# to replace a picture, delete it on Modrinth first.
# The token needs the "Write projects" scope.
set -euo pipefail

API=${MODRINTH_API:-https://api.modrinth.com/v2}
PROJECT=ultimatechattranslator
: "${MODRINTH_TOKEN:?missing}"

existing=$(curl -sSf "$API/project/$PROJECT" | jq -r '.gallery[].title')

# add FILE FEATURED ORDER TITLE DESCRIPTION
add() {
  if grep -qxF -- "$4" <<<"$existing"; then
    echo "Already there: $4"
    return
  fi
  local query
  query=$(jq -rn --arg e "${1##*.}" --arg f "$2" --arg o "$3" --arg t "$4" --arg d "$5" \
    '"ext=\($e)&featured=\($f)&ordering=\($o)&title=\($t|@uri)&description=\($d|@uri)"')
  curl -sS --fail-with-body -X POST "$API/project/$PROJECT/gallery?$query" \
    -H "Authorization: $MODRINTH_TOKEN" -H "Content-Type: image/${1##*.}" --data-binary "@$1"
  echo "Added: $4"
}

add docs/images/chat.webp true 0 "Chat translation" \
  "Click [Translate] and the translation appears below the message."
add docs/images/signs-and-menus.webp false 1 "Signs, menus and tooltips" \
  "Left: the original. Right: the same signs and shop menu with the mod set to English."
add docs/images/settings.webp false 2 "Settings" \
  "Choose the languages for received and sent messages, and the language of the menu itself."
