#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "==> Building AegisObfuscator tool..."
mvn -f tools/aegis-obfuscator/pom.xml -B -DskipTests clean package

echo "==> Building AegisCore (plain + obfuscated)..."
mvn -B -DskipTests clean package

VERSION="$(mvn -B help:evaluate -Dexpression=project.version -q -DforceStdout)"
echo "==> Done!"
ls -lh "target/AegisCore-${VERSION}.jar" "target/AegisCore-obf-${VERSION}.jar"
