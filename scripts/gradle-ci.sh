#!/bin/bash
# Runs Gradle on CI. The parallel jobs sometimes hit the download limit of Maven Central (429);
# only then the build is repeated. Any other failure is reported at once.
set -uo pipefail
log=$(mktemp)
for attempt in 1 2 3 4; do
  ./gradlew "$@" --console=plain 2>&1 | tee "$log" && exit 0
  grep -q "status code 429" "$log" || exit 1
  [ "$attempt" = 4 ] && exit 1
  echo "Maven Central limit reached, attempt $attempt. Waiting."
  sleep $((attempt * 45))
done
