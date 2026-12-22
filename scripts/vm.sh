#!/usr/bin/env bash
# A Debian Linux VM with real Docker, inside Termux. Run: bash scripts/vm.sh
set -euo pipefail
pkg install -y qemu-system-aarch64-headless qemu-utils genisoimage openssl-tool curl
dir="$HOME/.dockdroid-vm"
mkdir -p "$dir" && cd "$dir"
if [ ! -f disk.qcow2 ]; then
    url=https://cdimage.debian.org/cdimage/cloud/trixie/latest
    img=debian-13-genericcloud-arm64.qcow2
    curl -fL -C - -o "$img" "$url/$img"
    curl -fsSL "$url/SHA512SUMS" | grep " $img\$" | sha512sum -c -
    echo "Choose a password for the VM user 'dock':"
    hash=$(openssl passwd -6)
    cat > user-data <<EOF
#cloud-config
ssh_pwauth: true
users:
  - name: dock
    shell: /bin/bash
    lock_passwd: false
    passwd: '$hash'
    sudo: ALL=(ALL) ALL
package_update: true
packages: [docker.io, docker-cli, docker-compose]
runcmd:
  - usermod -aG docker dock
EOF
    echo "instance-id: dockdroid" > meta-data
    genisoimage -quiet -output seed.iso -volid cidata -joliet -rock user-data meta-data
    qemu-img resize "$img" 12G
    mv "$img" disk.qcow2
fi
termux-wake-lock
echo "Booting. The first boot installs Docker and can take a long time."
echo "Stop with: sudo poweroff (inside the VM)."
exec qemu-system-aarch64 -M virt -cpu max -smp 4 -m 1536 -nographic \
    -bios "$PREFIX/share/qemu/edk2-aarch64-code.fd" \
    -drive if=virtio,format=qcow2,file=disk.qcow2 \
    -drive if=virtio,format=raw,file=seed.iso \
    -nic user,model=virtio-net-pci,hostfwd=tcp:127.0.0.1:2222-:22
