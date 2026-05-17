#!/usr/bin/env bash

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
JAVA_HOME="${REPO_ROOT}/.local-jdks/java-17"

if [[ ! -x "${JAVA_HOME}/bin/java" ]]; then
  echo "Java 17 was not found at ${JAVA_HOME}" >&2
  return 1 2>/dev/null || exit 1
fi

export JAVA_HOME
case ":${PATH}:" in
  *":${JAVA_HOME}/bin:"*) ;;
  *) export PATH="${JAVA_HOME}/bin:${PATH}" ;;
esac
