#!/bin/bash
set -euo pipefail

VERSION=${1:-2.5.0}
echo "Building version ${VERSION}"
PLATFORM=${2:-amd64}
case "$PLATFORM" in
  amd64|arm64) ;;
  *) echo "ERROR: unsupported PLATFORM '$PLATFORM' (use amd64 or arm64)" >&2; exit 1 ;;
esac
echo "Building  for the platform ${PLATFORM}"
# Build the fat JAR
sbt "; set version := \"${VERSION}\" ; assembly"

# Resolve the actual assembly output path
JAR_PATH=$(find target -name "iws-api-assembly-${VERSION}.jar" -type f | head -1)
if [[ -z "$JAR_PATH" || ! -f "$JAR_PATH" ]]; then
  echo "ERROR: could not resolve assembly output path" >&2
  exit 1
fi

cp "$JAR_PATH" app.jar
echo "Copied $JAR_PATH -> app.jar"

# JVM image (optional, if you still want it)

[[ -f Dockerfile.native-distroless ]] || { echo "ERROR: Dockerfile.native-distroless not found" >&2; exit 1; }

# Native distroless image (amd64)
docker buildx build --builder iws-build --no-cache \
  -f Dockerfile.native-distroless \
  --platform="linux/${PLATFORM}" \
  -t "bateka/iws-api:${VERSION}-native-${PLATFORM}-distroless" --load .

echo "Done: iws-api:${VERSION} and bateka/iws-api:${VERSION}-native-${PLATFORM}-distroless"
