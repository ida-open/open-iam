"""Liest die oeffentlichen Signaturschluessel (JWKS) oeffentlicher Aussteller und gibt je Schluessel die Laenge aus."""
import base64
import datetime
import json
import urllib.request

SOURCES = {
    "Microsoft Entra ID (common)": "https://login.microsoftonline.com/common/v2.0/.well-known/openid-configuration",
    "Microsoft Entra ID (organizations)": "https://login.microsoftonline.com/organizations/v2.0/.well-known/openid-configuration",
    "Google": "https://accounts.google.com/.well-known/openid-configuration",
}


def get(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "doc-probe"}), timeout=30) as r:
        return json.load(r)


for name, url in SOURCES.items():
    print(f"===== {name}\nAbruf: {datetime.date.today().isoformat()}\n{url}")
    config = get(url)
    print("jwks_uri:", config["jwks_uri"])
    print("id_token_signing_alg_values_supported:", config.get("id_token_signing_alg_values_supported"))
    keys = get(config["jwks_uri"])["keys"]
    lengths = {}
    for key in keys:
        if key.get("kty") == "RSA":
            modulus = base64.urlsafe_b64decode(key["n"] + "=" * (-len(key["n"]) % 4))
            bits = int.from_bytes(modulus, "big").bit_length()
            lengths[bits] = lengths.get(bits, 0) + 1
        else:
            lengths[key.get("kty")] = lengths.get(key.get("kty"), 0) + 1
    print("Schluessel je Laenge:", lengths)
