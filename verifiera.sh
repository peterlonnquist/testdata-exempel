#!/usr/bin/env bash
# Bygger och startar appen med och utan testdata och kontrollerar skillnaden.
set -euo pipefail
cd "$(dirname "$0")"

PORT="${PORT:-8089}"
URL="http://localhost:$PORT"
LOGG="$(mktemp)"
PID=""

stoppa() {
    if [[ -n "$PID" ]]; then
        kill "$PID" 2>/dev/null || true
        wait "$PID" 2>/dev/null || true
        PID=""
    fi
}
trap stoppa EXIT

starta() { # argument: ev. LOADER_PATH=...
    env "$@" java -jar app/build/libs/app.jar --server.port="$PORT" >"$LOGG" 2>&1 &
    PID=$!
    for _ in {1..60}; do
        kill -0 "$PID" 2>/dev/null || break
        curl -fs "$URL/grupper" >/dev/null 2>&1 && return
        sleep 1
    done
    cat "$LOGG"
    echo "FEL: appen startade inte"
    exit 1
}

forvanta() { # argument: miljö, förväntad statuskod
    local status
    status="$(curl -s -o /dev/null -w '%{http_code}' -X POST "$URL/testdata/grupper?antal=2")"
    if [[ "$status" != "$2" ]]; then
        echo "FEL: $1 gav $status, förväntade $2"
        exit 1
    fi
    echo "OK: $1 gav $status"
}

./gradlew build

starta -u LOADER_PATH
forvanta "prod (utan testdata)" 404
stoppa

starta LOADER_PATH="$PWD/testdata/build/libs"
forvanta "test (med testdata)" 201
echo "Grupper i test: $(curl -fs "$URL/grupper")"
