# DockDroid
Jetpack Compose app that runs Docker over SSH. Not affiliated with Docker, Inc.

## My VM (on the phone, no root)
1. In Termux: `bash scripts/vm.sh` and choose a password.
2. Wait until first boot finishes installing Docker.
3. In the app: **My VM**, enter the password, **Test connection**.

The VM is emulated, so it is slow. It needs a 64-bit ARM phone, about 2 GB of
free RAM and several GB of storage.

## My own SSH
Tap **My own SSH** and enter a Linux server with Docker and password login.
Your user needs Docker access. The app trusts a server's key on first connect.

Terminal runs one command at a time (no interactive shells), up to 10 minutes.

## Extras
`scripts/local.sh` uses proot-distro. `scripts/tunnel.sh` plus
`cli/dockdroid.py` call the Docker Engine API from Termux.
