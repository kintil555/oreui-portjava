#!/usr/bin/env bash
# Downloads the Minecraft 26.4 Fabric jar and decompiles it with Vineflower into ./decompiled (git-ignored).
# Usage: scripts/decompile.sh [package-prefix-glob ...]   e.g. scripts/decompile.sh 'net/minecraft/client/gui/*'
set -euo pipefail
cd "$(dirname "$0")/.."
WORK=build/decompile
JAR_URL="https://github.com/kintil555/mc-version-jar/raw/26.4-fabric/26_4.jar"
VF_URL="https://github.com/Vineflower/vineflower/releases/download/1.11.1/vineflower-1.11.1.jar"
mkdir -p "$WORK" decompiled
[ -f "$WORK/26_4.jar" ] || curl -fsSL -o "$WORK/26_4.jar" "$JAR_URL"
[ -f "$WORK/vineflower.jar" ] || curl -fsSL -o "$WORK/vineflower.jar" "$VF_URL"
if [ "$#" -eq 0 ]; then set -- 'net/minecraft/client/gui/*' 'net/minecraft/world/inventory/*'; fi
rm -rf "$WORK/classes" && mkdir -p "$WORK/classes"
unzip -q "$WORK/26_4.jar" "$@" -d "$WORK/classes"
java -Xmx2g -jar "$WORK/vineflower.jar" -dgs=1 -log=ERROR "$WORK/classes" decompiled/
echo "Decompiled sources are in ./decompiled (Mojang code: do not commit)."
