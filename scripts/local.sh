#!/usr/bin/env bash
# Containers on the phone itself (no root, no daemon) via proot-distro.
# Examples: scripts/local.sh install alpine
#           scripts/local.sh login alpine
#           scripts/local.sh build -t myapp:1.0 --install-as myapp .
set -euo pipefail
command -v proot-distro >/dev/null || pkg install -y proot-distro
exec proot-distro "$@"
