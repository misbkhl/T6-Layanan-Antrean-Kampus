#!/usr/bin/env bash
# Kompilasi dan jalankan demo AplikasiAntrean (JDK 21+).
set -euo pipefail
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out src/main/java/*.java
java -cp out:src/main/resources AplikasiAntrean "$@"
