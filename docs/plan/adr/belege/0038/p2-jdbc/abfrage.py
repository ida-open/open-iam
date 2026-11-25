# Probe P2 zu ADR-0038 (Teil b): Aussagen der Dokumentation des PostgreSQL-JDBC-Treibers.
import re, urllib.request

URL = "https://jdbc.postgresql.org/documentation/use/"
html = urllib.request.urlopen(urllib.request.Request(URL, headers={"User-Agent": "Mozilla/5.0"}),
                              timeout=60).read().decode("utf8", "replace")
body = re.sub(r"\s+", " ", re.sub(r"<[^>]+>", " ", re.sub(r"<script.*?</script>|<style.*?</style>", "", html,
                                                          flags=re.S)))
print("##", URL, "(abgerufen am 2026-11-24)")
for pattern in [r"sslmode \( String \) Default prefer.{0,330}", r"sslfactory\( String \) Default \S+"]:
    m = re.search(pattern, body)
    print("  Treffer:" if m else "  KEIN TREFFER:", m.group(0) if m else pattern)
