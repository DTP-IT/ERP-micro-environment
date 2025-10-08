#!/usr/bin/env sh
set -e
mc alias set local http://minio:9000 "$MINIO_ROOT_USER" "$MINIO_ROOT_PASSWORD"
for b in users-bucket departments-bucket chat-bucket timekeeping-bucket; do
  mc mb -p local/$b || true
  mc anonymous set download local/$b || true
done
