# DockDroid
Android remote control for Docker, plus on-phone containers through Termux.
Not affiliated with Docker, Inc.

## Remote Docker (the app)
1. On a computer running Docker, enable SSH. Your user needs Docker access.
2. In Termux: `bash scripts/tunnel.sh user@host`
3. Open the app and tap **Info**.

The API call box reaches other Engine API endpoints, e.g.
`POST /volumes/create {"Name":"data"}`. Interactive exec, attach, image build,
Compose and streaming events are not supported in the app.

While the tunnel is open, other apps on the phone can also reach it, and Docker
access is effectively root on the host. Close it when done. Never expose port
2375 to a network.

## On the phone (no root)
`bash scripts/local.sh install alpine`, then `bash scripts/local.sh login alpine`.
This is proot-distro, not a Docker daemon.
