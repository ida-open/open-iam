# Verifikations-Report: slice-442 – 2026-12-14

**Art:** Verifikation der DoD, der Entscheidungen und des Diffs nach
`v7.0.0` · `regelwerk/modul-11-verification.md`.

**Gegenstand:** `1c42bd929..302b01664` auf `slice-442`, mit `1c42bd929` als Basis auf `main`. Geprüft im
separaten Arbeitsbaum auf `verify-slice-442`. Erstbericht `3c3d1eb14` und unabhängige Nachschau `9040b083b`
liegen auf den Review-Zweigen.

**Rolle:** Verifier · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-14

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei, Baseline-Stellen als Tag und Pfad in Inline-Code.

## DoD je Punkt

| # | Zusage aus §2 | Stand | Beleg |
|---|---|---|---|
| 1 | Entscheidung vor Umsetzung und Präzisierung in `SPEC-545` Anm. 12 | Erfüllt | `30374d640` entscheidet A für horizontale Einrückung und B für KDoc-Fließtext der IAM-Verbraucher-Probe. Der erste Eingriff ist `b4d80fe5e`. `acda9aab2` präzisiert die Zeilenform der Zäune. Anm. 12 Nr. 1 a), Nr. 2 a) und Nr. 6 beschreiben Tabellenformen, Herkunft und die zeilenweise Erkennung ohne ADR- oder Slice-Verweis. |
| 2 | Selbsttest mit roten Mutationen, Fallliste, Matrix, Herkunftsgrenze und Rest in §7 | Erfüllt | Die Selbstprobe deckt die Satztabelle ab. Matrix und Fallliste sind bytegleich mit den eingecheckten bzw. protokollierten Ergebnissen. Die drei betroffenen Tags liefern je den unten belegten Unit-Fall. Die IAM-Verbraucher-Probe verbleibt im externen Build und erzeugt keinen Herkunftshinweis. §7 beschreibt den vollständigen Katalogfall `POL-CT-20` als verbleibenden Nachweis. |
| 3 | Sensor-Beschreibung und Index im selben Commit | Erfüllt | `b4d80fe5e` und `acda9aab2` ändern Beispiele und Erzeuger zusammen mit der Beschreibung und der Zeile in §Sensors. `153cb1a7c` kürzt die Tabellenzelle. Die Sensorzeile behauptet keine Bestandszahl. |
| 4 | `make gates` und Prüfung auf E2E-Auslöser | Erfüllt für `302b01664` | Gate-HEAD und Baumhash bestätigt. Nach `SPEC-542` Anm. 10 Nr. 7 enthält der Diff keinen E2E-Auslöser. §5 verlangt zudem den Gate-Beleg auf `main` an der Closure. |
| 5 | Review mit Bericht | Erfüllt | Erstbericht `3c3d1eb14` führt F-1 bis F-3. Nachschau `9040b083b` schließt sie am geprüften Stand. Beide Berichte sind auf ihren Review-Zweigen abgelegt. |
| 6 | Doku-Update bei Änderung eines öffentlichen Vertrags | Erfüllt für die geänderte Werkzeugform | Die Entwickleranleitung beschreibt eingerückte Tabellen und die Herkunft der IAM-Verbraucher-Probe. Der Vertrag der Ports bleibt außerhalb des Diffs. |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | Offen zur Slice-Closure | §7 trägt den Rest zu `POL-CT-20`. Lerneintrag sowie Anker auf Review und Verifikation folgen bei der Closure. |
| 8 | Beobachtungs-Register mit Beleg oder Ausgang in §7 | Offen zur Slice-Closure | §8 nennt die vorhandene Beobachtung `BEO-ALL/katalog-kennung-der-ersten-spalte-gilt-als-tag-kennung`. Der Diff trägt noch keinen neuen Beleg oder Ausgang in §7. |
| 9 | Ausgang je Risiko aus §6 | Offen zur Slice-Closure | Der Lauf belegt die Gegenfälle zu Zitaten und Codezäunen. Die RUN-Ausgaben belegen die betroffenen Teststempel. Die Ausgänge stehen noch nicht in §7. |
| 10 | Drei Paarungen Anker, Folge-Slice und Register | Offen zur Wellen-Closure | Die Prüfung ist der Wellen-Closure zugeordnet. |

## Plan, Entscheidungen und Grenzen

Der Diff enthält die in §3 benannten Fach- und Werkzeugdateien, die erzeugte Matrix, die Stempel und den
Slice-Plan. In den drei Kotlin-Dateien ändern sich ausschließlich KDocs. Die Umzugsbilanz zählt 2379 Fälle auf
beiden Ständen und null bilanzpflichtige Fälle. Der Diff ändert weder die Testaufrufe noch das produktive Verhalten.
Die DoD verlangt weder weitere Nachtag-Arbeiten noch Ergebnisse der Integrations- und E2E-Stufen, strengen Modus
oder zusätzliche Gate-Targets. Die entsprechenden Grenzen aus §1 und den Vorgänger-Slices bleiben gewahrt.

- Die erste Zelle zählt am Zeilenanfang sowie nach Leerzeichen und Tabulatoren, mit oder ohne Code-Span. Der
  Erzeuger liest die vereinbarte Textform. Die Beispiele prüfen Freitext am Abschnittstag und die davon getrennte
  Katalogkennung. Zitate und Codezäune führen zu `nicht-definiert`. Die Zaunproben prüfen die Öffnung hinter
  Listenmarkern, die Schließbedingungen und die echte Tabelle nach dem Zaun.
- `OWN-ADAPTER-06` zählt als ein bestandener Unit-Fall. Die externe Probe prüft alle fünf positiven
  `IdentitySource`-Fixtures und dieselbe Menge mit genau `SRC-CT-03` als rotem Gegenfall. Danach schreibt sie
  `OWN-ADAPTER-06 SRC-CT-03`. Der getaggte IAM-Testkit-Fall vergleicht den vollständigen Inhalt der Ergebnisdatei.
  Die Herkunft gehört zu `open-iam-testing`. Der Selbsttest hält für ein getaggtes Projekt ohne Herkunft weiterhin
  den Hinweis und für den Fall mit Fließtext dessen Ausbleiben.
- `SPEC-393` trägt die beobachteten 1000 ms bei unverstrichener Zeit und die Abweisung des injizierten Timeouts als
  `POLICY_UNAVAILABLE`. Der Test ruft den Rollen-Warteschritt direkt auf. Für `SPEC-382` Nr. 3 prüft der zweite
  Fall Ausnahme, blockierenden Provider und fehlende Rollenmenge an beiden Aktionsarten. Die Zähler halten Port
  und Lesesicht bei jeder Abweisung auf null. Bei Wiederkehr erreicht `security-officer` den synthetischen
  Policy-Port. Die Matrix zählt je einen zusätzlichen Unit-Fall bei `SPEC-393` und `SPEC-382`. Die
  Absatzangabe und die genaue Beobachtung stehen in der Fallliste. Für `POL-CT-20` gibt es keine Fall- oder
  Matrixzeile.
- §7 hält den restlichen `POL-CT-20` mit konkreter Policy-Umsetzung, kontrolliertem Provider, den drei
  Ausfallformen für beide Aktionsarten, fehlender Schreibwirkung und fehlendem Audit-Ereignis sowie `ALLOW` nach
  Wiederkehr fest. slice-161 ist als vorgesehener Träger genannt. Dessen aktuelle DoD führt `POL-CT-06`.
  Die Übernahme des vollständigen Orakels in slice-161 ist beim Planner offen.

Die Auslegung folgt den Katalogkennungen aus der ersten Tabellenspalte, der Herkunft aus `make test` und der
Regel, nach der Review und Verifikation den Tag gegen die Assertion halten. Lastenheft und Architektur verlangen
den Nachweis am eigenen Adapter und führen den Autorisierungsschritt und die konkrete Policy als getrennte
Komponenten (`ARC-034`, `ARC-082`, `ARC-083`). Der Diff ändert diese Zusagen nicht.
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
[ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md),
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)

## Sensorbelege

| Lauf | Ergebnis |
|---|---|
| `make gates`, Implementer | `slice-442-review-gates.log` zeigt die grünen Sensoren. `gates-passed.head` enthält `302b016644d37c8a155ed2a41496fc59544e0986`. Der aus dem sauberen Verifier-Baum berechnete Inhalts-Hash `e9b30ca59bf91a21c1d5d898c325d047fa1edcdea0743d067ad246a78515d9c2` stimmt mit `gates-passed.diffsha` überein. |
| Unit-Stempel, Implementer | Die geänderten acht Unit-Stempel stehen mit ihren Hashes im Gate-Lauf als `PASS`. Die originären `gelaufen PASS`-Zeilen stehen für sechs Einheiten in `slice-442-review-matrix.log` und für beide IAM-Testkit-Einheiten in `slice-442-spec-abdeckung.log`. |
| `make integration-test`, Implementer | `slice-442-integration.log` zeigt fünf Einheiten mit `PASS`, darunter eine Generator-Stichprobe und die gelaufene Keycloak-Integration. Der dort beobachtete Hash steht in `bf7a596bf` und im geprüften Stand. |
| `make stempel-check`, selbst | Exit 0, „Selbstprobe und Stempel gueltig“. Keine Integrations- oder Generator-Einheit ohne gültigen Stempel. Aus dem Implementer-Lauf stammen Einheitenliste und Hüllen. Der Prüfer berechnet die Integrations-Hashes gegen den Verifier-Baum neu. |
| `make spec-abdeckung`, selbst | Exit 0, 1313 Fälle mit Kennung, 539 Festlegungen ohne Nachweis, null Befunde. Die erzeugte Matrix gleicht dem Commit byteweise. Die Fallliste gleicht `slice-442-review-faelle.tsv` byteweise. Herkunft und Vertragsberichte stammen aus dem beobachteten Implementer-Lauf. |
| `make spec-abdeckung-selbsttest`, selbst | Exit 0, 28 Beispiele und 58 wirksame Mutationen. Unter anderem werden Spaltenerkennung, Zitate, Zaunöffnung, Schließbedingungen und fehlende Herkunft bei gezielter Verletzung rot. |
| `make umzugsbilanz`, selbst | Exit 0 bei Basis `1c42bd929`, null Befunde und Hinweise. |
| `make docs-check`, selbst | Prüfung des vorliegenden Berichts mit dem gepinnten Host-Carrier, Exit 0. |

Die eigenen Auswertungen nutzten vorhandene Laufmetadaten und übersprangen die erneute Test- und Werkzeugvorprüfung
per `make -o`. Der vollständige Gate-Lauf und der Integrationslauf stammen aus den Implementer-Protokollen. Belege
zur Herkunft und Gültigkeit der Stempel folgen aus [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)
und [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).

## Verdikt

**Implementierung und Entscheidung konform am Stand `302b01664`.** Keine zusätzlichen Implementierungsbefunde.
Vor der Slice-Closure übernimmt der Planner `POL-CT-20` mit dem vollständigen Orakel in slice-161, ergänzt §7
um Lerneintrag, Review und Verifikation, dokumentiert den Ausgang beider Risiken und verankert den Registerbeleg
oder dessen Ausgang. Der Gate-Beleg auf `main` gehört zur Closure. Die drei Paarungen prüft die Wellen-Closure.
