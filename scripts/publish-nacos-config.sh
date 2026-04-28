#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CONFIG_DIR="${ROOT_DIR}/infra/nacos/config"
NACOS_SERVER_ADDR="${NACOS_SERVER_ADDR:-127.0.0.1:8848}"
NACOS_NAMESPACE="${NACOS_NAMESPACE:-public}"
NACOS_GROUP="${NACOS_CONFIG_GROUP:-DEFAULT_GROUP}"
NACOS_USERNAME="${NACOS_USERNAME:-nacos}"
NACOS_PASSWORD="${NACOS_PASSWORD:-nacos}"

declare -a CONFIG_FILES=(
  "gateway-service.yml"
  "auth-service.properties"
  "auth-service-dev.properties"
  "user-service.properties"
  "user-service-dev.properties"
  "file-service.properties"
)

publish_config() {
  local file_name="$1"
  local file_path="${CONFIG_DIR}/${file_name}"
  local type="properties"

  if [[ "${file_name}" == *.yml || "${file_name}" == *.yaml ]]; then
    type="yaml"
  fi

  echo "Publishing ${file_name} to Nacos ${NACOS_SERVER_ADDR} ..."
  curl --fail --silent --show-error \
    -X POST "http://${NACOS_SERVER_ADDR}/nacos/v1/cs/configs" \
    --data-urlencode "username=${NACOS_USERNAME}" \
    --data-urlencode "password=${NACOS_PASSWORD}" \
    --data-urlencode "tenant=${NACOS_NAMESPACE}" \
    --data-urlencode "group=${NACOS_GROUP}" \
    --data-urlencode "dataId=${file_name}" \
    --data-urlencode "type=${type}" \
    --data-urlencode "content@${file_path}"
  echo "Published ${file_name}"
}

for config_file in "${CONFIG_FILES[@]}"; do
  publish_config "${config_file}"
done

echo "All Nacos config templates published."
