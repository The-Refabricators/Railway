#!/usr/bin/env bash
# Boot a clean Fabric dedicated server with the built Steam 'n' Rails jar and
# Create Refabricated jar, running a full Mixin audit and verifying clean startup.
set -euo pipefail

ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"

CREATE_JAR="${1:-${CREATE_JAR:-}}"
if [ -z "$CREATE_JAR" ]; then
  mc_ver=$(sed -n 's/^minecraft_version *= *//p' gradle.properties | tr -d '[:space:]')
  create_ver=$(sed -n 's/^create_fabric_version *= *//p' gradle.properties | tr -d '[:space:]')
  for dir in create create-refabricated; do
    sibling="$ROOT/../$dir/build/libs/create-fabric-${mc_ver}-${create_ver}.jar"
    if [ -f "$sibling" ]; then
      CREATE_JAR="$sibling"
      break
    fi
  done
fi

if [ -z "$CREATE_JAR" ] || [ ! -f "$CREATE_JAR" ]; then
  echo "Create Refabricated jar not found; pass path as argument or set CREATE_JAR." >&2
  exit 1
fi

RAILWAYS_JAR=$(find fabric/build/libs -maxdepth 1 -name 'Steam_Rails-*.jar' ! -name '*-sources.jar' ! -name '*-dev.jar' -printf '%T@ %p\n' | sort -nr | head -n 1 | cut -d' ' -f2-)
if [ -z "$RAILWAYS_JAR" ] || [ ! -f "$RAILWAYS_JAR" ]; then
  echo "Built Steam 'n' Rails jar is missing; run ./gradlew :fabric:build first." >&2
  exit 1
fi

minecraft_version=$(sed -n 's/^minecraft_version *= *//p' gradle.properties | tr -d '[:space:]')
loader_version=$(sed -n 's/^fabric_loader_version *= *//p' gradle.properties | tr -d '[:space:]')
fapi_version=$(sed -n 's/^fabric_api_version *= *//p' gradle.properties | tr -d '[:space:]')
if [ -z "$minecraft_version" ] || [ -z "$loader_version" ] || [ -z "$fapi_version" ]; then
  echo "Could not read Minecraft/Loader/Fabric API versions from gradle.properties" >&2
  exit 1
fi

SMOKE_ROOT="$ROOT/build/smoke-server"
CACHE_DIR="$ROOT/build/smoke-cache"
TMP_DIR="$ROOT/build/smoke-tmp"
mkdir -p "$SMOKE_ROOT" "$CACHE_DIR" "$TMP_DIR"

rm -rf "$SMOKE_ROOT/mods" "$SMOKE_ROOT/world" "$SMOKE_ROOT/logs" "$SMOKE_ROOT/config" \
  "$SMOKE_ROOT/defaultconfigs" "$SMOKE_ROOT/.fabric" "$SMOKE_ROOT/crash-reports" \
  "$SMOKE_ROOT/console.log" "$SMOKE_ROOT/stdin.fifo"
mkdir -p "$SMOKE_ROOT/mods"

GRADLE_CACHE="${GRADLE_USER_HOME:-$HOME/.gradle}/caches/modules-2/files-2.1"
fapi_jar=$(find "$GRADLE_CACHE/net.fabricmc.fabric-api/fabric-api/$fapi_version" -name "fabric-api-$fapi_version.jar" 2>/dev/null | head -n 1 || true)
if [ -z "$fapi_jar" ] || [ ! -f "$fapi_jar" ]; then
  fapi_jar="$CACHE_DIR/fabric-api-$fapi_version.jar"
  if [ ! -f "$fapi_jar" ]; then
    fapi_version_url="${fapi_version//+/%2B}"
    curl -fsSL "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$fapi_version_url/fabric-api-$fapi_version_url.jar" -o "$fapi_jar"
  fi
fi

launcher_cache="$CACHE_DIR/fabric-server-launch.jar"
if [ ! -f "$launcher_cache" ]; then
  curl -fsSL "https://meta.fabricmc.net/v2/versions/loader/$minecraft_version/$loader_version/1.1.0/server/jar" -o "$launcher_cache"
fi
cp "$launcher_cache" "$SMOKE_ROOT/fabric-server-launch.jar"

printf 'eula=true\n' > "$SMOKE_ROOT/eula.txt"
printf 'online-mode=false\nlevel-name=world\nmax-tick-time=-1\n' > "$SMOKE_ROOT/server.properties"
printf 'serverJar=server.jar\n' > "$SMOKE_ROOT/fabric-server-launcher.properties"

cp "$CREATE_JAR" "$SMOKE_ROOT/mods/"
cp "$RAILWAYS_JAR" "$SMOKE_ROOT/mods/"
cp "$fapi_jar" "$SMOKE_ROOT/mods/"

FIFO="$SMOKE_ROOT/stdin.fifo"
mkfifo "$FIFO"

(
  cd "$SMOKE_ROOT"
  exec "${JAVA_BIN:-java}" -Xmx2G \
    -Djava.io.tmpdir="$TMP_DIR" \
    -Drailways.force_mixin_audit=true \
    -jar fabric-server-launch.jar nogui < "$FIFO" > "$SMOKE_ROOT/console.log" 2>&1
) &
SERVER_PID=$!

exec 3>"$FIFO"
DONE=0
DEADLINE=$((SECONDS + 180))
while [ "$SECONDS" -lt "$DEADLINE" ]; do
  if grep -q 'Done (' "$SMOKE_ROOT/console.log" 2>/dev/null; then
    DONE=1
    echo "stop" >&3
    break
  fi
  if ! kill -0 "$SERVER_PID" 2>/dev/null; then
    break
  fi
  sleep 1
done
exec 3>&-

if [ "$DONE" != "1" ]; then
  kill "$SERVER_PID" 2>/dev/null || true
  wait "$SERVER_PID" 2>/dev/null || true
  rm -f "$FIFO"
  echo "Production server smoke test did not reach Done. Tail of console log:" >&2
  tail -n 100 "$SMOKE_ROOT/console.log" >&2
  exit 1
fi

wait "$SERVER_PID" || true
rm -f "$FIFO"

if grep -qE 'MixinApplyError|InvalidInjectionException|InjectionError|Parsing error loading recipe|Couldn'\''t parse data file' "$SMOKE_ROOT/console.log"; then
  echo "Production server smoke test found errors in console log:" >&2
  grep -nE 'MixinApplyError|InvalidInjectionException|InjectionError|Parsing error loading recipe|Couldn'\''t parse data file' "$SMOKE_ROOT/console.log" >&2
  exit 1
fi

echo "Production server smoke test and Mixin audit passed."
grep -E 'Steam '\''n'\'' Rails|Loaded [0-9]+ recipes|Done \(' "$SMOKE_ROOT/console.log" || true
