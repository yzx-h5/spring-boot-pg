#!/usr/bin/env bash

set -euo pipefail

if [[ ${EUID} -ne 0 ]]; then
  echo "Please run as root." >&2
  exit 1
fi

SOURCE_DIR="${1:-$(pwd)}"
APP_HOME="${APP_HOME:-/opt/spring-boot-pg}"
ENV_HOME="${ENV_HOME:-/etc/spring-boot-pg}"
SYSTEMD_HOME="${SYSTEMD_HOME:-/etc/systemd/system}"
RUN_USER="${RUN_USER:-spring}"
RUN_GROUP="${RUN_GROUP:-spring}"

for required_dir in "${SOURCE_DIR}/jars" "${SOURCE_DIR}/bin" "${SOURCE_DIR}/systemd" "${SOURCE_DIR}/env"; do
  if [[ ! -d "${required_dir}" ]]; then
    echo "Missing required directory: ${required_dir}" >&2
    exit 1
  fi
done

if ! getent group "${RUN_GROUP}" >/dev/null 2>&1; then
  groupadd --system "${RUN_GROUP}"
fi

if ! id -u "${RUN_USER}" >/dev/null 2>&1; then
  useradd --system --gid "${RUN_GROUP}" --home "${APP_HOME}" --shell /usr/sbin/nologin "${RUN_USER}"
fi

mkdir -p "${APP_HOME}/bin" "${ENV_HOME}"

install -m 755 "${SOURCE_DIR}/bin/run-service.sh" "${APP_HOME}/bin/run-service.sh"

for jar_file in "${SOURCE_DIR}"/jars/*.jar; do
  install -m 640 "${jar_file}" "${APP_HOME}/$(basename "${jar_file}")"
done

install -m 644 "${SOURCE_DIR}/systemd/spring-boot-pg@.service" \
  "${SYSTEMD_HOME}/spring-boot-pg@.service"

for env_example in "${SOURCE_DIR}"/env/*.example; do
  install -m 640 "${env_example}" "${ENV_HOME}/$(basename "${env_example}")"
done

chown -R "${RUN_USER}:${RUN_GROUP}" "${APP_HOME}"

systemctl daemon-reload

echo "Installed application files to ${APP_HOME}"
echo "Installed env examples to ${ENV_HOME}"
echo
echo "Next steps:"
echo "1. cp ${ENV_HOME}/common.env.example ${ENV_HOME}/common.env"
echo "2. Edit ${ENV_HOME}/common.env and any needed <service>.env files"
echo "3. systemctl enable --now spring-boot-pg@auth-service"
echo "4. systemctl enable --now spring-boot-pg@user-service"
echo "5. systemctl enable --now spring-boot-pg@file-service"
echo "6. systemctl enable --now spring-boot-pg@gateway-service"
