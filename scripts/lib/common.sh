# Shared helpers for repository build scripts.
# Sources optional machine-local environment from scripts/local.env.sh.

SCRIPT_LIB_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_LIB_DIR}/../.." && pwd)"
LOCAL_ENV="${REPO_ROOT}/scripts/local.env.sh"

if [[ -f "${LOCAL_ENV}" ]]; then
  set +u
  # shellcheck source=/dev/null
  source "${LOCAL_ENV}"
  set -u
fi
