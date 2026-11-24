# Probe P1 zu ADR-0032: Quellen der Artefakte des Runners (Maven Central) und Dokumentation von Flyway.
# Läuft in run.sh im Image python:3.12-slim (Digest dort); braucht Netz, schreibt nichts.
import hashlib, re, sys, urllib.request

PINS = {  # SHA-256 aus SPEC-282 (Anm. 2) zum Zeitpunkt der Probe
    "org/flywaydb/flyway-core/13.13.0/flyway-core-13.13.0.jar":
        "2b86eac1b6b5aeb7bc1f39aa487c5aea1d24b3b433875c3cea95b1d6bc4f9681",
    "org/flywaydb/flyway-database-postgresql/13.13.0/flyway-database-postgresql-13.13.0.jar":
        "4eecce17133eb64f960014ee1c6606182730eba7836ce0c46342a348be32661c",
    "org/flywaydb/flyway-database-cockroachdb/13.13.0/flyway-database-cockroachdb-13.13.0.jar":
        "a4edcb3217c580e83e479e0d85df979399037a6357b387ad4c97347fdc4a3381",
    "org/postgresql/postgresql/42.7.14/postgresql-42.7.14.jar":
        "73914527305a40cce504b0d3d90b23caf565136912d607ae8ae7c5895512332c",
}
CENTRAL = "https://repo1.maven.org/maven2/"
DOC = "https://documentation.red-gate.com/flyway/"


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    return urllib.request.urlopen(req, timeout=60).read()


def text(html):
    html = re.sub(r"<script.*?</script>|<style.*?</style>", "", html, flags=re.S)
    return re.sub(r"\s+", " ", re.sub(r"<[^>]+>", " ", html))


print("## Maven Central: Dateien, Veröffentlichungsdatum, Prüfsummen")
for path, pin in PINS.items():
    directory, name = path.rsplit("/", 1)
    listing = get(CENTRAL + directory + "/").decode()
    files = re.findall(r'<a href="([^"]+)" title="[^"]+">[^<]+</a>\s+(\d{4}-\d\d-\d\d \d\d:\d\d)\s+(\d+)', listing)
    row = [f for f in files if f[0] == name][0]
    suffixes = sorted({f[0][len(name):] for f in files if f[0].startswith(name) and f[0] != name})
    jar = get(CENTRAL + path)
    sha256 = hashlib.sha256(jar).hexdigest()
    sha1_central = get(CENTRAL + path + ".sha1").decode().split()[0]
    print(f"{name}: veröffentlicht {row[1]}, {row[2]} Byte; Dateien mit Endung {suffixes}")
    print(f"  SHA-1 Maven Central {sha1_central} {'==' if sha1_central == hashlib.sha1(jar).hexdigest() else '!='} berechnet")
    print(f"  SHA-256 berechnet {sha256} {'==' if sha256 == pin else '!='} Pin")

print("## POM: Lizenz, Abhängigkeit")
parent = get(CENTRAL + "org/flywaydb/flyway-parent/13.13.0/flyway-parent-13.13.0.pom").decode()
lic = re.search(r"<licenses>.*?</licenses>", parent, flags=re.S).group(0)
print("flyway-parent 13.13.0:", re.sub(r"\s+", " ", lic))
print("  Entwickler-Organisation:", re.findall(r"<organization>([^<]+)</organization>", parent)[-1])
pg = get(CENTRAL + "org/flywaydb/flyway-database-postgresql/13.13.0/flyway-database-postgresql-13.13.0.pom").decode()
print("flyway-database-postgresql 13.13.0 hängt ab von:", re.findall(r"<artifactId>(flyway-[a-z-]+)</artifactId>", pg))
drv = get(CENTRAL + "org/postgresql/postgresql/42.7.14/postgresql-42.7.14.pom").decode()
print("postgresql 42.7.14:", re.sub(r"\s+", " ", re.search(r"<licenses>.*?</licenses>", drv, flags=re.S).group(0)))

print("## Dokumentation von Flyway (documentation.red-gate.com), abgerufen am 2026-11-24")
PAGES = [
    ("reference/usage/api-java", r"Supported Java Versions.{0,150}"),
    ("reference/usage/api-java", r"Download Redgate Edition.{0,420}"),
    ("reference/configuration/flyway-namespace/flyway-clean-disabled-setting", r"Whether to disable clean.{0,40}|Type Boolean Default \w+"),
    ("reference/configuration/flyway-namespace/flyway-out-of-order-setting", r"Type Boolean Default \w+"),
    ("reference/configuration/flyway-namespace/flyway-validate-on-migrate-setting", r"Type Boolean Default \w+"),
    ("reference/configuration/flyway-namespace/flyway-placeholder-replacement-setting", r"Whether placeholders should be replaced\.|Type Boolean Default \w+"),
    ("reference/configuration/flyway-namespace/flyway-execute-in-transaction-setting", r"Whether Flyway should execute SQL within a transaction\.|Type Boolean Default \w+"),
    ("reference/configuration/flyway-namespace/flyway-group-setting", r"\(only recommended for databases with support for DDL transactions\)"),
    ("reference/commands/validate", r"Validate works by storing a checksum \(CRC32 for SQL migrations\)"),
    ("reference/commands/undo", r"Description Flyway Teams Undoes the most recently applied versioned migration\."),
]
for page, pattern in PAGES:
    body = text(get(DOC + page).decode("utf8", "replace"))
    hits = [m.group(0) for m in re.finditer(pattern, body)]
    print(f"{page}:", " | ".join(hits) if hits else "KEIN TREFFER")
