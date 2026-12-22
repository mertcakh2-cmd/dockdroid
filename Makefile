.PHONY: apk docker-apk tunnel publish
apk: ; gradle assembleDebug
docker-apk: ; docker build -t dockdroid-build . && docker run --rm -v "$(CURDIR)":/src dockdroid-build
tunnel: ; bash scripts/tunnel.sh $(HOST)
publish: ; bash scripts/publish.sh
