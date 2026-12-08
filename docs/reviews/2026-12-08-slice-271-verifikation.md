# Verifikation · slice-271 · 2026-12-08

**Rolle** Verifier · **Integrierter Stand** `0ca9e927c256f6cbe2329f0c76bb73018c4cfa10` · **Implementer-Stand**
`94747e3b3ac886ee276d010635a49ad32554f60b`

**Verdikt** DoD-Lieferpunkte und Entscheidungskonformität bestätigt. Die verbleibenden Closure-Schritte betreffen
Planung und Ablage.

Geprüft im unabhängigen, sauberen Leseklon gegen
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) /20,
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) /0069/0073, SPEC-082, SPEC-440 Nr. 6
und SPEC-441 Nr. 7, Slice-DoD sowie den unabhängigen R1-Review ohne Befunde. Die Pfaddifferenz zwischen Implementer-
und integriertem Stand enthält ausschließlich die mitübernommenen Planungs-, Evidence- und Reviewdokumente zu 268
und 049. Sensor, Fixtures, Quellcode, Build- und Portinventar sind bytegleich. Der veröffentlichte Nachfolger
`b0ce23518` ändert ausschließlich vier Teststempel von BLF-Security und Referenzanwendung auf JDK 21 und 25.

## DoD und Planabgleich

| Zusage | Nachschau |
|---|---|
| Zwei getrennte, zonengebundene Konstrukteregeln | Die beidseits begrenzten Muster erfassen `AuditLog`, `PostgresAuditLog`, `AuditChainStore` und `PostgresAuditChainStore`. Die Append- und Kettenrollen sind getrennt. Ihre Ausnahmen umfassen die Portdeklaration, PostgreSQL-Implementierung, das Vertragskit und den Referenz-Durchstich. Die Kompositionsfreigabe gilt über die ausdrückliche Verdrahtungszone. `composition_root: forbid` nimmt beide Regeln aus der globalen Freigabe. Die übrigen Architekturregeln bleiben aktiv. `AuditWriter` und `AuditQueryPort` sind von den beiden Mustern nicht erfasst. |
| Quellverschiebung und ABI | Der Move-Commit `c609d8594` meldet viermal R100. `ChainedAuditWriter.kt` und `AuditIssuerKeyRecord.kt` behalten das Kotlin-Paket `io.github.pt9912.openiam.blf.security`. `Basiskomposition.kt` und `BlfModelComposition.kt` behalten `io.github.pt9912.openiam.referenzanwendung`. Alle vier Blobs und Source Sets bleiben gleich. Damit ändern sich deklarierte Klassenpfade und Signaturen nicht. Das Portinventar ist gegenüber dem bisherigen Hauptstand unverändert. Im Gate liefen die Kotlin-Kompilierung für BLF-Security und Referenzanwendung sowie die Referenztests auf JDK 21 und 25. |
| Kanonische Dokumentation und verbleibende Prüfung | SPEC-082 benennt ARCH-NEG-29 und ARCH-NEG-30. Sensorindex, Sensorgrenze, Reviewer-Regel und W003-Trigger-Anker zeigen auf dieselbe Bindung und denselben Umfang. B33 prüft qualifizierte Typen, Aliasse und den Nachbarpfad. B34 hält Kotlin-Textliteral, Interpolation und Java-String auseinander. B35 prüft den Verdrahtungspfad und zwei unabhängige Befunde auf derselben verbotenen Quellzeile. Der Sonderfall eines gespiegelten Pfadteils ist als beobachtete Scannergrenze gebunden. |

## Sensoren und Gegenbelege

- Der gepinnte a-check meldet auf `94747e3b` im Produktionsbaum 0 Befunde und Exit 0. Die regulären Fixtures melden
  35 Beispielgruppen mit exakt 53 Sollbefunden, die sechs Wrapper-Schlüsselproben jeweils Exit 2. `make docs-check`
  ist grün. Logs, Quell-SHA, Stempel und rohe Ausgaben `/tmp/open-iam-271-implementer-belege.LFnAlv` .
- Die Entfernung jeder neuen Regel verliert exakt drei eigene B33- bzw. B34-Befunde und einen der beiden gleichen
  B35-Befunde. Die globale Kompositionsfreigabe verliert exakt beide B35-Befunde. Die Entfernung der grünen
  Spiegelfixture lässt die Sollbefundmenge erhalten und scheitert an der gesonderten Dateibindung. Der unzulässige
  `strings` -Wert erreicht den gepinnten Scanner und liefert Exit 2 ohne normale Befundausgabe. Die drei
  Multimengen-Fehlläufe und die zwei weiteren negativen Läufe enden jeweils mit Make-Exit 2. Roh-Diffs, Fehlmengen
  und Logs liegen im selben Belegordner.
- `make gates` endete auf `0ca9e927` erfolgreich. Die Gate-Datei nennt denselben SHA. Produktionsscan und SOLID
  meldeten 0 Befunde, der Vertragssensor 556 PASS und 0 FAIL, die Stempel-Selbstprobe 254 erwartete Ergebnisse. 38
  von 44 Einheiten wurden übernommen. Der Fixture-Stempel stammt aus dem erfolgreich ausgeführten Lauf mit
  identischem Eingang. Rohlog `/tmp/open-iam-wave003-268-publication.H1JmdT/gates-271.log` .
- `make durchstich` , `make durchstich-keycloak` und `make durchstich-ganzer-weg` endeten auf `0ca9e927` jeweils mit
  Exit 0. Die unabhängige XML-Zählung ergibt 197 PostgreSQL-Fälle in 32 Suites, 13 Keycloak-Fälle und einen
  Ganzer-Weg-Fall. Es gab keine Fehler, Fehlschläge oder Skips. Belegordner
  `/tmp/open-iam-wave003-271-smokes.euPq76` .

## Liefergrenzen und Ablage

Der Scanner prüft ausgeschriebene Namen auf Quellzeilen. Zulässige Pfadteile werden als Teilstrings gesucht,
einschließlich identischer gespiegelter Pfadteile. Empfängertypen aus Inferenz, Weitergabe und Funktionsreferenzen
sowie die Methodenwahl innerhalb zulässiger Rollen bleiben beim Rollenreview. Die Aufbewahrung nutzt `archive` und
`remove` . `removeCheckpoints` gehört zur Löschung einer ganzen Mandantenkette. Prüfpunkt und Restore nutzen
`saveCheckpoint` im spezifizierten Ablauf. Die Laufzeitumsetzung der offenen Audit-Prüfpunkt-, Verify-, Restore-,
Abfrage- und Aufbewahrungspfade verbleibt in ihren Slices. Zur Closure bleiben die Ablage von Review und
Verifikation, Lerneintrag, Registersichtung und Risikoausgänge.
