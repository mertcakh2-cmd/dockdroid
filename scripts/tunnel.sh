#!/usr/bin/env bash
# Usage: scripts/tunnel.sh user@your-docker-host
set -euo pipefail
command -v ssh >/dev/null || pkg install -y openssh
echo "Tunnel open. Keep this session running; Ctrl+C closes it."
exec ssh -N -o ExitOnForwardFailure=yes -L 127.0.0.1:2375:/var/run/docker.sock "${1:?user@host}"
