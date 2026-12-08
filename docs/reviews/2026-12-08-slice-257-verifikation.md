# Verifikation · slice-257 · 2026-12-08

**Rolle** Verifier · **Hauptstand** `c896e73704588f61b38ae1f21827987542835e3f` · **Herkunftsstand**
`e676e262caa44aadf54ebc7fcfaf9a735b94d2ff`

**Verdikt** DoD-Lieferpunkte und Entscheidungskonformität für den Lieferumfang von Slice 257 bestätigt. Die
verlustfreie Abbildung für gewöhnliches skalares Registry-TEXT folgt in Slice 270.

Geprüft im unabhängigen, sauberen Leseklon gegen
[LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) /02/21/36,
[ADR-0028](../plan/adr/0028-persistenzschema-ableitung-der-schemadatei.md) /0038, SPEC-001/253/254/256,
SPEC-440/441/443/470, Slice-DoD sowie unabhängige Reviews R1 und R2. Der Herkunftsdiff seit `725690887` ist mit
`git diff --check` sauber. `e676e262` nennt das abgeleitete Registry-Schema und den Bestandsübertrag auch in der
Target-Zeile von `make durchstich` in `harness/README.md` . Die verlinkte Sensorbeschreibung führt die neuen Fälle.
Damit ist R2 F-4 am Herkunftsstand statisch geschlossen.

Im integrierten Stand sind 26/31 Herkunftspfade bytegleich. Die fünf gemeinsamen Dateien `ObjectComponent.kt` ,
`Errors.kt` , `harness/README.md` , `harness/sensors/durchstich.md` und `tools/repo/ports/signaturstand.txt` tragen
auch Slice 267. Die Objektkomponente behält Managed-Prüfung und Unique-Fehlerabbildung. Zusätzliche Attributfragen
sind allein im getrennten Modellprofil aktiviert. PostgreSQL-Adapter und Schemaquellen sind gegenüber `e676e262`
bytegleich.

Der veröffentlichte Hauptstand `fc7406a33` folgt dem Prüfstand mit genau 42 Stempel-Dateien. Der Diff enthält keine
weitere Datei.

## DoD und Planabgleich

| Zusage | Nachschau |
|---|---|
| Registrierte ObjectStore-Werte und Suche | Die Referenzkomposition bindet Snapshot, Objektport und produktive PostgreSQL-Adapter an das beim Aufbau festgelegte Registry-Schema. Live, JSON-Historie und COLUMN teilen die typisierte Wertabbildung. Aus der Historie sind fehlende, unbestimmte und bestimmte Werte unterscheidbar. R1 F-1/F-2 sind fachlich abgedeckt: LIST-Gleichheit am Speicherport hält Reihenfolge, leere Liste und U+0000. Das Elementobjekt mit `textParts` bleibt vom gleichlautenden gewöhnlichen String unterscheidbar. Die native LIST-Gleichheit ist ein Beleg am Driven Port nach SPEC-441 Nr. 4 a) (3). |
| Scope, CAS, Beziehungen, Grenzen und Formen | `typeOf` liest bekannte Tabellen in genau einem Mandanten, verbirgt fremde Kennungen und meldet lokale Mehrdeutigkeit neutral. COLUMN und FORM_TABLE filtern vor der Seitengrenze. Objekt- und Relationsvertrag laufen auf dem produktiven Adapter mit beiden FK-Varianten. Live, Historie und Formen hängen am selben Objekt und werden an seiner Grenze gelöscht. Erasure arbeitet mit begrenzten fachlichen Schlüsseln. Das Löschprotokoll hält ersten Zeitpunkt und Mikrorundungsrest sowie den Zustand einer Bestätigung. R1 F-3 ist abgedeckt: Anlage und Änderung melden `UNIQUENESS_VIOLATED` mit registriertem Attributpfad und halten den bisherigen Stand. |
| Registry-Komposition, Managed-Schutz und Bestandsübertrag | Der normale Objektport trifft den Registry-Speicher. Bei `create` und `update` ohne eingebettete Relationsänderungen wird die Managed-Markierung nach Replay und Autorisierung geprüft, vor den sichtbaren Existenz-, Versions- und Feldprüfungen. Der negative Teil von SEC-103 (a) belegt also `ACCESS_DENIED` bei fehlender Berechtigung und die auditierte verwaltete Abweisung mit unverändertem Stand bei berechtigtem Aufruf. Der Bestandsfall überträgt Objekt, zwei vollständige Historienversionen und Relation in die getrennte Registry-Datenbank. Der Port liest die Werte und schreibt eine dritte Version. |
| Genauer Schnitt | Slice 181 trägt Managed-Schutz für `delete`, direkte und eingebettete Relationsmutationen. W007 trägt die vollständige Migration und Parität von Bestands- und Registry-Komposition. Die Katalogtabellen liegen in der gemeinsamen neutralen Modulressource. Legacy-Durchstich, Messung und Registry-Probe behalten ihre ausdrücklich gewählte Schemaform. |

## Beobachtete Sensoren und Gegenbelege

- Herkunft `e676e262` , fokussiertes `make durchstich` Exit 0. Das JUnit-Roharchiv enthält neun erfolgreiche Fälle
  ohne Fehler oder Skips. Acht Fälle stammen aus dem committeten Testbestand, einer aus der separat eingespielten
  Scalar-Explorationsprobe. Darunter läuft der eingebettete Objekt- und Relationsvertrag mit `RESTRICT` und ohne
  ausdrücklich gesetzte Löschaktion. SHA, Selektion, Zusatzfall, Log und Roh-XML liegen in
  `/tmp/open-iam-257-fokusbeleg.9k8aJc` .
- Auf derselben Herkunft erzeugen sechs gezielte Produktänderungen in einem Gegenlauf fünf erwartete rote
  JUnit-Fälle von acht, Exit 2. Die Rohassertionen beobachten leeren LIST-Treffer, fremde Kennung in `typeOf` ,
  falsche Managed-Abweisung und falschen Unique-Code. Das Sammelorakel beobachtet außerdem den falschen
  FK-Fehlertyp, den verlorenen Zeitrest und fremde Objekte, unter PERS-CT-04, PERS-CT-22 und ISO-01. Belege
  `/tmp/open-iam-257-fokusbeleg.kYpwne` .
- Ein separater Ein-Änderungs-Gegenlauf umgeht ausschließlich die Kodierung für U+0000 in TEXT-LIST. Genau der
  LIST-Fall meldet `PERSISTENCE_UNAVAILABLE` , sieben weitere Fälle bleiben grün, Exit 2. Belege
  `/tmp/open-iam-257-fokusbeleg.Mjt6ol` .
- Herkunftsnachweis für statische Sensoren, darunter SOLID mit 0 Befunden, liegt in `/tmp/open-iam-257-solid.1Ya2ic`
  . Auf `c896e737` endete `make gates` mit Exit 0. Die SOLID-Prüfung meldet 0 Befunde, der Vertragssensor 556 PASS
  und 0 FAIL, die Stempel-Selbstprobe 254 erwartete Ergebnisse. 0 von 44 Einheiten wurden übernommen. Log
  `/tmp/open-iam-wave003-257-267-gates.log` .
- Der gemeinsame PostgreSQL-Durchstich auf `554a32f3309046f2d10b738562c32347967a7601` endete mit Exit 0 und 189/189.
  Der Nachfolger `c896e737` ändert ausschließlich `slice-267-signierten-mandantenmodellstand-aktivieren.md` und
  `wave-003-persistenz.md` . `make durchstich-keycloak` und `make durchstich-ganzer-weg` auf `c896e737` endeten Exit
  0 mit 13/13 und 1/1. Die drei Nachweise zeigen keine Fehler oder Skips. Rohdaten
  `/tmp/open-iam-slice-267-evidence/554a32f33` und `/tmp/open-iam-wave003-257-267-keycloak.CFI9Je` . Die
  PostgreSQL-Rohdaten wurden unabhängig in `/tmp/open-iam-verify-257-267-evidence.aJn4R8` gesichert.

## Betreiberentscheidung zu skalarem TEXT

Die separate Explorationsprobe installiert Bestands-TEXT und über die registrierte `@Size` -Form abgeleitetes
`VARCHAR(8)` . Beide produktiven Speicher melden beim direkten Insert eines einzelnen TEXT-Werts mit eingebettetem
U+0000 PostgreSQL `SQLSTATE 22021` im `UNAVAILABLE` -Transaktionspfad. Danach ist das Objekt unsichtbar, der
Schreibvorgang ist zurückgerollt. Der erfolgreiche Probeausgang bestätigt diese Abweisung und den Rollback. Die
beiden bestehenden physischen Spaltenformen bleiben unverändert. LIST speichert dagegen über die separat bewiesene
JSONB-Elementkodierung verlustfrei. Der Betreiber hat entschieden, den portablen U+0000-Vertrag für gewöhnliche
skalare Registry-TEXT-Werte über eine verlustfreie JSON-Abbildung zu erhalten. Die Umsetzung samt Schema-, Speicher-
und Rundreisenachweis ist Slice 270 in Wave 003 zugeordnet. Die Explorationsprobe bleibt ein Beleg über die
physische Grenze des bestehenden Stands. Für die Closure sind Lerneintrag, Register und Risikoausgänge nachzuführen.
