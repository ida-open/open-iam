# Probe P7: Release, Attestierungen, Index und Notices von d-migrate v1.16.1 (GitHub und ghcr.io), nur lesend.
import hashlib, json, re, sys, urllib.error, urllib.request

REPO = "pt9912/d-migrate"
TAG = "v1.16.1"
DIGEST = "sha256:b6fb10d2edee8b3cc3def21c3de89e7f3a70441a7ac973d559dba51a2d59cb08"
ACCEPT = ("application/vnd.oci.image.index.v1+json, application/vnd.docker.distribution.manifest.list.v2+json, "
          "application/vnd.oci.image.manifest.v1+json, application/vnd.docker.distribution.manifest.v2+json")


def get(url, headers=None, method="GET"):
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0", **(headers or {})}, method=method)
    try:
        resp = urllib.request.urlopen(req, timeout=60)
        return resp.status, resp.read()
    except urllib.error.HTTPError as e:
        return e.code, e.read()


print("## Release", TAG, "(GitHub API)")
status, body = get(f"https://api.github.com/repos/{REPO}/releases/tags/{TAG}")
release = json.loads(body)
print("published_at:", release["published_at"])
print("Assets:", ", ".join(a["name"] for a in release["assets"]))
print("Signaturdatei unter den Assets (.sig, .asc, .pem, .sigstore, .bundle, .cosign):",
      [a["name"] for a in release["assets"] if re.search(r"\.(sig|asc|pem|sigstore|bundle|cosign)$", a["name"])])

print("## GitHub-Attestations-API zum Digest")
status, body = get(f"https://api.github.com/repos/{REPO}/attestations/{DIGEST}")
print("HTTP", status, body.decode()[:200])

token = json.loads(get(f"https://ghcr.io/token?scope=repository:{REPO}:pull")[1])["token"]
auth = {"Authorization": "Bearer " + token, "Accept": ACCEPT}

print("## Digest der Manifest-Liste des Tags", TAG[1:])
req = urllib.request.Request(f"https://ghcr.io/v2/{REPO}/manifests/{TAG[1:]}", headers=auth, method="HEAD")
with urllib.request.urlopen(req, timeout=60) as resp:
    found = resp.headers["Docker-Content-Digest"]
print(found, "gleich dem Pin" if found == DIGEST else "ABWEICHEND vom Pin " + DIGEST)

print("## cosign-Signatur-Tag", DIGEST.replace(":", "-") + ".sig")
status, body = get(f"https://ghcr.io/v2/{REPO}/manifests/{DIGEST.replace(':', '-')}.sig", auth, "HEAD")
print("HTTP", status)

print("## Index des Images", DIGEST)
status, body = get(f"https://ghcr.io/v2/{REPO}/manifests/{DIGEST}", auth)
index = json.loads(body)
print(index["mediaType"])
attestation = None
for m in index["manifests"]:
    print(m["digest"], m["platform"], m.get("annotations"))
    if m.get("annotations", {}).get("vnd.docker.reference.type") == "attestation-manifest":
        attestation = m["digest"]

print("## Attestation-Manifest (Schichten)")
status, body = get(f"https://ghcr.io/v2/{REPO}/manifests/{attestation}", auth)
for layer in json.loads(body)["layers"]:
    print(layer["mediaType"], layer.get("annotations"))

print("## THIRD-PARTY-NOTICES.md des Releases (SHA-256) und Zeile mit ojdbc11")
status, body = get(f"https://github.com/{REPO}/releases/download/{TAG}/THIRD-PARTY-NOTICES.md")
print(hashlib.sha256(body).hexdigest())
print([line for line in body.decode().splitlines() if "ojdbc11" in line][:2])

print("## ojdbc-Version am Tag", TAG, "(gradle.properties)")
status, body = get(f"https://raw.githubusercontent.com/{REPO}/{TAG}/gradle.properties")
for number, line in enumerate(body.decode().splitlines(), 1):
    if line.startswith("oracleJdbcVersion"):
        print(f"{number}:{line}")
