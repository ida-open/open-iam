# Digest der Manifest-Liste eines Tags bei der Registry (HEAD auf /v2/<name>/manifests/<tag>).
import json, sys, urllib.request

ACCEPT = ("application/vnd.oci.image.index.v1+json, application/vnd.docker.distribution.manifest.list.v2+json, "
          "application/vnd.oci.image.manifest.v1+json, application/vnd.docker.distribution.manifest.v2+json")


def digest(registry, token_url, name, tag):
    token = json.load(urllib.request.urlopen(token_url, timeout=30))["token"]
    req = urllib.request.Request(f"https://{registry}/v2/{name}/manifests/{tag}", method="HEAD",
                                 headers={"Authorization": "Bearer " + token, "Accept": ACCEPT})
    resp = urllib.request.urlopen(req, timeout=30)
    return resp.headers["Docker-Content-Digest"], resp.headers["Content-Type"]


for registry, token_url, name, tag, pin in [
    ("registry-1.docker.io",
     "https://auth.docker.io/token?service=registry.docker.io&scope=repository:library/eclipse-temurin:pull",
     "library/eclipse-temurin", "21-jre",
     "sha256:d77e090ae1f6970c047b443c6f0a6c1358b0426d44432bb5a7753408cd43de0d"),
    ("ghcr.io", "https://ghcr.io/token?scope=repository:pt9912/d-migrate:pull", "pt9912/d-migrate", "1.13.0",
     "sha256:ea0b0cba63da45c236c2ca34cbac9d4e3b55bfe659171b6bbf65ca518926db3d"),
]:
    d, ct = digest(registry, token_url, name, tag)
    print(f"{registry}/{name}:{tag} -> {d} ({ct}); Pin der Referenzbestückung {pin}; "
          f"{'gleich' if d == pin else 'verschieden'}")
