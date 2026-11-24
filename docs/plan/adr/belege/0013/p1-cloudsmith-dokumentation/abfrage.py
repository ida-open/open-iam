# Probe P1 zu ADR-0013: Aussagen der Cloudsmith-Dokumentation zu Maven (Hochladen, Ersetzen, Snapshots, Signatur).
import re, urllib.request

PAGES = {
    "https://docs.cloudsmith.com/formats/maven-repository": [
        r"The endpoint for the native Maven API is: https://maven\.cloudsmith\.io/WORKSPACE/REPOSITORY/",
        r"https://dl\.cloudsmith\.io/public/WORKSPACE/REPOSITORY/maven/",
        r"You will always need at least the package file and the POM file for uploading\.",
        r"To let a deploy replace a version, turn on Replace packages by default in the repository settings ?\.",
        r"Snapshots are handled differently from release artifacts because there can be many snapshots of the same "
        r"version, which is why it got renamed\.",
        r"it would sync as 1\.0\.0-&lt;DATETIME&gt;-1",
    ],
    "https://docs.cloudsmith.com/supply-chain-security/signing-keys": [
        r"Maven GPG Index Package",
    ],
}
for url, patterns in PAGES.items():
    html = urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"}),
                                  timeout=60).read().decode("utf8", "replace")
    body = re.sub(r"\s+", " ", re.sub(r"<[^>]+>", " ", re.sub(r"<script.*?</script>|<style.*?</style>", "", html,
                                                              flags=re.S)))
    print("##", url, "(abgerufen am 2026-11-24)")
    for pattern in patterns:
        m = re.search(pattern, body)
        print("  Treffer:" if m else "  KEIN TREFFER:", m.group(0) if m else pattern)
