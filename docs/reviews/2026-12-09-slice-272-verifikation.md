# Verifikation von Slice 272 und der Abschlussbelege von Welle 003

**Rolle** Verifier · **Datum** 2026-12-09 · **Gemeinsamer Produktstand**
`4de9eb8b89876bb20e4b072a53d0e5c8342e762d` auf `main`. Die Dokumentänderungen wurden im separaten Audit-Entwurf
gegen diesen Stand geprüft. Der geprüfte Dokument-Commit ist `c59144d81fc4d5eac18f30901fe30743485dea4b`.
[Unabhängiger Review](2026-12-09-slice-272-review.md)
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) ·
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)

## Slice-Bestand und Lieferbelege

Die 27 Zeilen in §4 des Wellenplans entsprechen genau den 27 Slice-Plänen mit der Wellenkennung. Am Prüfstand
liegen 26 davon in `done/`. Der Carveout-Audit ist der letzte Slice im aktiven Zustand. Der Audit-Slice trägt die
Ergebnisnotiz und den Abschlussabgleich. Für alle 26 vorangehenden Slices sind eigenständige oder explizit nach
Slice aufgelöste gemeinsame Verifikationsbelege vorhanden. Der Hauptstandsbericht trägt unter anderem 053, 251
und 264. Die beiden Fachberichte tragen 258/259 und 260/261. Ihre technischen Probeumfänge und Exits bleiben an
ihre jeweils genannten Hauptstände gebunden. Die Archivierung kann diese Zuordnung übernehmen.

Die Messung aus Slice 049 verwendet den produktiven Rechtezähler und trennt den teilbaren A-Bestand von den
rechterelevanten B-Aufträgen. Der A-Lauf erreichte 1,533 gegenüber der Schwelle 1,600. Die Betreiberentscheidung
hält beide ADRs und den Zielwert aufrecht. Die Welle liefert diesen beobachteten Befund. Das releasebindende
Last-Gate hat einen eigenen Wellenpfad. [Messbericht](../plan/adr/belege/0023/messbericht-slice-049.md)

## Carveouts und weitere Trigger

Die drei im Index aktiven Akten entsprechen genau dem aktiven Dateibestand. Jede nennt den 9. Dezember 2026 als
letzte Prüfung und bestätigt ihre Weitergeltung mit einem beobachtbaren offenen Teil. Die älteren Teilbelege
sind in den jeweiligen Akten und in der Ergebnisnotiz an ihre Prüfnachweise gebunden.

- **CO-002.** Slice 249 belegt die Belegung der Zugangsdaten und Orte je Mandant. Die Gegenstellenbindung beim
  Abruf bleibt bei Slice 250. [Akte](../plan/carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md)
- **CO-004.** Die Speicherform der Audit-Feldgruppen ist belegt. Slice 273 trägt den produktiven AuditVerifier
  und die Governance-Hashform für Teil 4b.
  [Akte](../plan/carveouts/CO-004-persistenz-ohne-commandledger-und-verletzungen.md)
- **CO-008.** R-2, R-7 und R-17 sind über Slice 059 aufgelöst. Für R-44 fehlt die Zuweisung von `schemaVersion`
  im Objekt-Ereignisschreiber sowie `validTo` im geschriebenen Rollenzuweisungsereignis. Die beiden Auslöser
  stehen in der Kern- und IAM-Welle. Der Nachweis von `validTo` greift am ersten tatsächlichen Schreiber der
  Gültigkeit, auch wenn dieser bereits in der Kernwelle entsteht.
  [Akte](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md)

Die Re-Evaluierung des Migrationsgenerators hat sowohl die gepinnte Veröffentlichung als auch die erneuten
alten und neuen Vertragsproben zum Gegenstand. Die Adapter-Entscheidung bleibt gültig. Der Rollenbeleg
für die Audit-Persistenzports ist vorhanden. Die Lastbelege ändern weder die Audit-Kette noch die Regel zur
Rechtewirkung. Die Beobachtung eines einzelnen Warmlaufs der Gates liefert keinen Wellenmittelwert. Die
Prüfung der Review-Zusagen nach SPEC-504 ist in `.d-check.yml` aktiv.
[ADR-0065](../plan/adr/0065-pruefung-der-review-zusagen.md)

Der Werkzeugnachweis dokumentiert die Provenienz bei fehlender prüfbarer Signatur.
[Werkzeugnachweis](../plan/adr/belege/0034/versionswechsel-1.18.0/README.md)

## Paarungen und überlebende Slice-Pläne

Die beiden Steering-Loop-Einträge führen die passenden Zielabschnitte mit dem Anker `seit wave-003-persistenz`.
Die Wertgleichheit ist in `AGENTS.md` §3.9 für das Review verkörpert. Der Reviewer-Skill steht im Status
`Accepted`. Der Sensorabschnitt zur Skalierung trägt die belegte Semantik der Exit-Codes.
Beide Registerbeobachtungen haben je drei Belege und den Ausgang `verkörpert`. Die übrigen offenen Beobachtungen
liegen unter der Schwelle. Die Folge-Slices 073, 181, 250 und 273 lösen im Planning-Lifecycle auf. Der ECDSA-Rest
bleibt beim Freigabenachweis der Kernwelle.

Ein Vergleich der Git-Blobs und Lifecycle-Pfade zwischen `71d59432f` und `4de9eb8b8` ergibt 23 unveränderte
Slice-Pläne in `open/` oder `next/`. Die sechs Gruppen der Ergebnisnotiz decken genau diese Menge und benennen
für jede Gruppe den fachlichen Grund zur Weiterführung. Der Vergleich umfasst die nach der Port-Welle erfolgte
Archivbereinigung und deren übernommene Verweise.

## Gemeinsamer Gate- und Durchstichstand

Das Vollgate lief am Hauptstand `4de9eb8b89876bb20e4b072a53d0e5c8342e762d` von 04:41:56 bis 04:48:00 UTC.
Die Datei `gates-passed.head` wurde um 04:48:00 UTC für genau diesen Commit geschrieben. Der Lauf übernahm
42 von 44 Einheiten. Die Stichprobe fuhr BLF-Testing auf JDK 21 und Policy auf JDK 25. Architektur und SOLID
meldeten null Befunde. Die Vertragsprüfung meldete 556 PASS und null FAIL. Die Stempel-Selbstprobe meldete
254 erwartete Ergebnisse ohne Abweichung. Das Gate-Rohlog ist `wave-gates.log`. Die Dauer von 364 s umfasst
die gezogene Stichprobe. Der Diff-Hash des Gate-Nachweises lautet
`b04c6e4087dda78395f3def100dc23ed94695650dfb675272a6c68e3b6277c6a`.

Der frische Klon war zum Start der Durchstichfolge auf demselben `4de9eb8b8` ausgecheckt. Die gesicherten
Exitdateien und XML-Berichte weisen für jeden der drei Durchstiche null Fehler, Fehlschläge und Skips aus.

| Lauf | Exit | Tests | Zeit einschließlich Start der Umgebung |
|---|---:|---:|---:|
| `make durchstich` | 0 | 203 | 275 s |
| `make durchstich-keycloak` | 0 | 13 | 69 s |
| `make durchstich-ganzer-weg` | 0 | 1 | 59 s |

Die Git-Kennung, Rohlogs sowie Start-, Ende- und Exitdateien der Durchstiche liegen unter
`/tmp/open-iam-slice270-root.x1SWES/` mit Präfix `wave-fresh`. Der ganze Weg belegt das Zusammenspiel
von Anlage, Regel, Rolle, Provisionierung und Entzug.

**Verdikt.** Der Carveout-Audit, die Paarungen und die Pflichtläufe sind verifiziert. Die Reihenfolge für
Abschlussnotiz, Slice-Move, Wellen-Move, Archivierung und Gate-Prüfung des endgültigen Dokumentstands liegt
beim Planner.
