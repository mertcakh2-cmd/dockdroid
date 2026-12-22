.PHONY: apk docker-apk vm tunnel publish
apk: ; gradle assembleDebug
docker-apk: ; docker build -t dockdroid-build . && docker run --rm -v "$(CURDIR)":/src dockdroid-build
vm: ; bash scripts/vm.sh
tunnel: ; bash scripts/tunnel.sh $(HOST)
publish: ; bash scripts/publish.sh
