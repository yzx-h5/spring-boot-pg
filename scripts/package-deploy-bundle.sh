#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUTPUT_DIR="${ROOT_DIR}/build/deploy"
BUNDLE_DIR="${OUTPUT_DIR}/bundle"

declare -a SERVICES=(
  "gateway-service"
  "auth-service"
  "user-service"
  "file-service"
)

rm -rf "${BUNDLE_DIR}"
mkdir -p "${BUNDLE_DIR}/bin" "${BUNDLE_DIR}/jars" "${BUNDLE_DIR}/systemd" "${BUNDLE_DIR}/env"

echo "Building executable jars ..."
"${ROOT_DIR}/gradlew" \
  :gateway-service:bootJar \
  :auth-service:bootJar \
  :user-service:bootJar \
  :file-service:bootJar

for service in "${SERVICES[@]}"; do
  jar_path="$(find "${ROOT_DIR}/${service}/build/libs" -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar' | head -n 1)"
  if [[ -z "${jar_path}" ]]; then
    echo "Missing jar for ${service}" >&2
    exit 1
  fi

  cp "${jar_path}" "${BUNDLE_DIR}/jars/${service}.jar"
done

cp "${ROOT_DIR}/deploy/bin/run-service.sh" "${BUNDLE_DIR}/bin/run-service.sh"
cp "${ROOT_DIR}/deploy/systemd/spring-boot-pg@.service" "${BUNDLE_DIR}/systemd/"
cp "${ROOT_DIR}"/deploy/env/*.example "${BUNDLE_DIR}/env/"
cp "${ROOT_DIR}/scripts/install-systemd-services.sh" "${BUNDLE_DIR}/install-systemd-services.sh"
cp "${ROOT_DIR}/README.md" "${BUNDLE_DIR}/README.md"

chmod +x "${BUNDLE_DIR}/bin/run-service.sh"
chmod +x "${BUNDLE_DIR}/install-systemd-services.sh"

archive_path="${OUTPUT_DIR}/spring-boot-pg-deploy.tar.gz"
tar -C "${BUNDLE_DIR}" -czf "${archive_path}" .

echo "Deployment bundle created:"
echo "  ${archive_path}"
echo
echo "Bundle contents:"
echo "  jars/      executable Spring Boot jars"
echo "  bin/       service runner"
echo "  systemd/   systemd unit template"
echo "  env/       environment file examples"
echo "  install-systemd-services.sh"
