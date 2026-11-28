"""Liest aus den veröffentlichten Gradle-Modulbeschreibungen die verlangte Java-Version."""
import datetime
import hashlib
import json
import urllib.request

BASIS = "https://repo1.maven.org/maven2/io/micronaut"
VERSION = "5.2.26"
MODULE = ["micronaut-context", "micronaut-inject", "micronaut-http-server-netty"]

print("Abrufdatum:", datetime.date.today().isoformat())
for name in MODULE:
    url = f"{BASIS}/{name}/{VERSION}/{name}-{VERSION}.module"
    with urllib.request.urlopen(url, timeout=60) as antwort:
        inhalt = antwort.read()
    daten = json.loads(inhalt)
    werte = sorted(
        {
            v["attributes"]["org.gradle.jvm.version"]
            for v in daten.get("variants", [])
            if "org.gradle.jvm.version" in v.get("attributes", {})
        }
    )
    print()
    print("Adresse:", url)
    print("SHA-256:", hashlib.sha256(inhalt).hexdigest())
    print("Version:", daten["component"]["version"])
    print("org.gradle.jvm.version:", werte)
