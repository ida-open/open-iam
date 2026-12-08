# Verifikation · slice-267 · 2026-12-08

**Rolle** Verifier · **Hauptstand** `c896e73704588f61b38ae1f21827987542835e3f` · **Herkunft**
`ac55f1b9bde6fddb230c6e2c51f7d6533e5effb4`

**Verdikt** DoD-Lieferpunkte und Entscheidungskonformität bestätigt. Die dokumentarischen Closure-Schritte stehen
unten.

Geprüft im unabhängigen, sauberen Leseklon gegen
[LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) /21/50,
[ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) /0044, SPEC-041, SPEC-346,
SPEC-382/384/385/388, SPEC-442/460, Slice-DoD sowie Code-Reviews R1 bis R4. Der Quellenvergleich seit `224ba4d5c`
ergibt 17/22 bytegleiche Herkunftspfade. Fünf gemeinsame Dateien führen die Änderungen von Slice 257 und 267
zusammen: `ObjectComponent.kt` , `Errors.kt` , `harness/README.md` , `harness/sensors/durchstich.md` und
`tools/repo/ports/signaturstand.txt` . Das Registry-Schema und der PostgreSQL-Objektspeicher nutzen dieselbe
neutrale Typregistrierung wie der Compiler. Sie führt keine IAM-Identitätstypen. Die Modellkomposition übernimmt die
Mandanten-Allowlist und historische Schlüssel über den produktiven Pfad aus Slice 269. Der normale Referenzeinstieg
behält seine Policy-Bindung.

Der veröffentlichte Hauptstand `fc7406a33` folgt dem Prüfstand mit genau 42 Stempel-Dateien. Der Diff enthält keine
weitere Datei.

## DoD und Planabgleich

| Zusage | Nachschau |
|---|---|
| Kanonische Pakete, Signaturen, Modellstand und Atomizität | Katalogempfang hält je Paketkennung die Art und je Mandant die Reihenfolge. Der gemeinsame Modellslot wahrt über Paketkennungen hinweg genau einen aktiven Stand und die höchste je aktivierte Sequenz. Aktivierung nimmt den Rights-Zähler zuerst im ADVANCE-Modus. Zustandswechsel, Rücknahme des alten aktiven Stands und Audit bilden eine Transaktion. Aktives Laden liest den mandantenbezogenen kanonischen Inhalt aus dem Receipt, prüft Digest, Geltungsbereich und Signaturen gegen historische Schlüssel. Der Autorenentwurf nutzt den historischen Verifikationspfad bereits bei direkter Compilerabfrage und erfordert in DRAFT nur die Signatur AUTHOR. |
| Compiler und produktive Policy | Dieselbe Auswertung trägt die typgeprüften Prüffälle und den Laufzeitweg. Modellabwesenheit ergibt DENY. Der Compiler berücksichtigt registrierte Attribute, gibt tatsächliche Lesereferenzen aus und behandelt `call.permissions` getrennt. Das Modellprofil stellt explizite Attributfragen bei Objektänderung und -lesung, unterstützt Attributschutz und prüft das erreichte Objekt im Registry-Speicher. Fälle zu fehlender oder unbestimmter Eigenschaft, konkretem Verbot, Typquantifizierung und technischer Fehlerpräzedenz laufen am Modell und an seinen Prüffällen. Eine behauptete Identität wird im identitätsfreien Profil vor der Policy abgewiesen und auditiert. |
| Fehler und Rollback | Der PostgreSQL-Nachweis variiert Modell, Geltungsraum, Freigaben, Sequenz und Prüffälle. Abgewiesene Übergaben oder Aktivierungen lassen den aktiven Stand und den Rechtezähler unverändert. Auditfehler rollen gemeinsam zurück. Beschädigter aktiver Inhalt liefert technische Abweisung mit eigenem LOADED-Ereignis. Ein fremder gespeicherter Nachweis behält im Ereignis den genauen Scope-Code, während der Policy-Aufrufer `FAILED` mit `POLICY_UNAVAILABLE` sieht. |
| Port- und Regelkompatibilität | Der Signaturstand enthält den Modellzugang. Die gesicherten `javap`-Ausgaben von `Expr.Attr` für Baseline und `554a32f3` sind bytegleich, einschließlich Konstruktor und `copy`-Default. Reguläre Regelausdrücke behalten Grammatik und Tiefendiagnose. Der qualifizierte Bezug `call.permissions` wird im Modellparser gebildet. ABI-Belege `/tmp/open-iam-slice-267-evidence/abi`. |

## Beobachtete Sensoren und Gegenbelege

- `make gates` endete auf `c896e737` mit Exit 0. SOLID meldete 0 Befunde, der Vertragssensor 556 PASS und 0 FAIL,
  die Stempel-Selbstprobe 254 erwartete Ergebnisse. 0 von 44 Einheiten wurden übernommen. Log
  `/tmp/open-iam-wave003-257-267-gates.log` .
- PostgreSQL-Durchstich auf `554a32f3309046f2d10b738562c32347967a7601` Exit 0, 189/189, einschließlich 9/9
  Modellfälle und 8/8 Registry-/Bestands-/Mandantenfälle. `c896e737` ändert danach ausschließlich den Plan für Slice
  267 und die Wellen-Planungsdatei. `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf `c896e737`
  endeten mit Exit 0, 13/13 und 1/1. Alle XML-Summen ohne Fehler oder Skips. Rohdaten
  `/tmp/open-iam-slice-267-evidence/554a32f33` und `/tmp/open-iam-wave003-257-267-keycloak.CFI9Je` .
- Drei getrennte Gegenläufe auf Basis `554a32f3` erreichten jeweils genau eine beabsichtigte Fehlassertion und Exit
  2. Unterdrückter Ladegrund führt zu `RULE_PACKAGE_INTEGRITY_FAILED` statt `RULE_PACKAGE_SCOPE_MISMATCH` . Ohne
  historische Entwurfssignaturprüfung bleibt `RejectedModelLoad` aus. Ohne Auswertung der Typquantifizierung
  scheitert die erwartete Entscheidung mit `typverbot` und `kein_typrecht` . Diffs, Logs und Roh-XML
  `/tmp/open-iam-slice-267-evidence/554a32f33/red-{load-scope,draft-proof,type-policy}` .

## Liefergrenzen und Ablage

Slice 268 bindet den Worker und den realen Modellleseweg der Messkomposition. Vollständige Modell- und
Sprachabdeckung, Installationsmodell, Rechteabfragen und dauerhafte Regelkomposition bleiben in Slice 073 und seinen
Folgepfaden. Das verifizierte Profil arbeitet mit dem neutralen Typ und ohne Zuordnung zu IAM-Identitäten. Für die
Closure stehen die KDoc-Präzisierung des Modellpfads in `RulePackageCatalog` , Lerneintrag, Register und
Risikoausgänge an. Die Paarungsprüfung gehört zur Wellen-Closure.
