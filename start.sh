#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if ! docker info >/dev/null 2>&1; then
  echo "Starting Docker Desktop..."
  open -a Docker
  until docker info >/dev/null 2>&1; do
    sleep 2
  done
fi

echo "Starting Academic ERP containers..."
docker compose up -d --build

echo "Waiting for http://localhost:5173 ..."
until curl -fsS http://localhost:5173 >/dev/null 2>&1; do
  sleep 1
done

open -a "Google Chrome" http://localhost:5173
echo "Opened http://localhost:5173 in Google Chrome."
