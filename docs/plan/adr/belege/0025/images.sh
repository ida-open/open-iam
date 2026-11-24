#!/bin/sh
# Erstellungsdatum und Digest der Images der Läufe, wie sie lokal vorliegen (nach `docker pull` per Digest).
set -u
for ref in \
  ghcr.io/python-scim/scim2-server@sha256:0eed0df4a38eb7b609eff9b441a8b0fefd7118bf8b3a5c83f8cd15cef6d2d39f \
  ghcr.io/python-scim/scim2-cli@sha256:eeadcd1545f1f5f5eb07f928aa403d9eb949c34f7e7018cf44dd8ba62c42e56a \
  independentid/i2scim-universal@sha256:4e64a85970ce57024cfa6d4508e7ae7f7e6340c51935d0e1146292321d094c6c; do
  docker image inspect "$ref" --format "{{index .RepoDigests 0}} erstellt {{.Created}}"
done
