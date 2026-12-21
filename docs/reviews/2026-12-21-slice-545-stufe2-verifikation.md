# Verifikation slice-545 · Modulübergreifende Positionsbeobachtung — 2026-12-21

**Gegenstand:** Zweiter freigegebener Baustein des zusätzlichen Herkunftsnachweises aus §3 von `slice-545`.
Produktstand `98c9b90e0`, formale Korrekturen `f46e9dbac`, Hauptzweigbasis `3fa8b1deb`.

**Rolle:** Verifier gemäß `.claude/agents/verifier.md` · **Modell:** GPT-6.2-sol · **Datum:** 2026-12-21

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- `slice-545` §3, zweiter Baustein der unabhängigen Herkunftsprüfung, Planstand `f9f32d4c2`.
- [ADR-0139](../plan/adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und SPEC-457 Nr. 5 c), d),
  Annahmestand `79227966b`, [R2-Nachschau](2026-12-21-slice-545-adr-0139-nachschau.md).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), SPEC-457 Nr. 2, SPEC-532,
  SPEC-063 und SPEC-079.
- `AGENTS.md`, Harness-Konventionen, Regelwerk `v7.0.0` · `regelwerk/modul-11-verification.md`,
  [Code-Review](2026-12-21-slice-545-stufe2-code-review.md) und
  [vorige Verifikation](2026-12-21-slice-545-positionsbeobachtung-verifikation.md).

---

## Findings

Keine neuen fachlichen Befunde am geprüften zweiten Baustein. Für die gesamte DoD bleibt F-1 gemäß
[bisheriger Verifikation](2026-12-20-slice-545-verifikation.md) offen.

## Plan- und Entscheidungskonformität

- Der Diff `f9f32d4c2..98c9b90e0` enthält genau die in §3 geführten Vertrags-, Auswertungs- und Testdateien
  sowie die Sensorbindung, Port-Signaturdatei, Abdeckungsmatrix und Teststempel. `f46e9dbac` ändert nur
  Zeilenumbrüche im Plan und in zwei Produktdateien. Die Architekturentscheidung entspricht der übergebenen
  freigegebenen R2. Die fachliche Abnahme und F-1 bleiben unverändert.
- `ObservedProcessCandidateEvaluation` erweitert den bisherigen SAM-Vertrag fakultativ. Der separate
  `ObservedCandidateStepInputs`-Datenträger hält die regulären Inputs und kopiert sämtliche tatsächlich
  beobachteten Positionslisten einschließlich der Feldzuordnung unveränderlich. Bestehende Signaturen
  sind erhalten. Die Engine verwendet denselben Auswertungspfad mit dem optionalen Aufzeichnungssammler.
- Die im Kandidatenpfad verwendete neutrale Aufrufoperation wertet den tatsächlich gebundenen Adapter
  im Aufruf des Prozesskerns einmal aus. Regel- und Feldlisten folgen dem gebundenen Schritt; vorhandene
  leere Listen und fehlende Beobachtungsfähigkeit sind getrennt. Der lokale Diagnosebefund vergleicht
  die direkten Bezüge und ihre technische Bindung an Typ, Objekt, Version und Feldzuordnung. Die Tests
  prüfen den vollständig gebundenen Aufruf, die eindeutige Beobachtung je Position und die Menge je Regel/Feld.
- Der reguläre Ergebnis-/Herkunftspfad des Prozesskerns verwendet dieselben bisherigen Inputs. Das
  interne Kandidatenergebnis hält die unabhängige Beobachtung bis zum Vergleich mit der bisherigen Lesemenge.
  Getrennte Kandidatenaufrufe und unvollständig beobachtete Kandidaten sind einzeln belegt. Ein Kandidat
  ohne Auswertung und einer außerhalb des direkten Ausdrucksprofils haben keinen bestätigten Gesamtbefund.
  Altadapter, reguläre Fehlerausgänge, Auswertungsregeln, Schutzentscheidungen, Persistenz und Audit bleiben
  gemäß dem tatsächlichen Diff erhalten. Die zusätzliche Diagnose enthält technische Positionskennungen.
- `ProcessCandidateObservationBindingTest` verwendet tatsächlich geladene Regeln und Felder der gebundenen
  Engine am selben Produktionsaufruf. Der Test vergleicht unabhängig die Positionsversionen und regulären
  Inputs, zählt den einzelnen Aufruf und prüft Fehler- und Snapshot-Trennung. `StandwahlObservationTest`
  verwendet neutrale Regeln/Felder und prüft die tatsächliche Weiterverarbeitung bis zur Lesemenge.
  `ProcessCandidateObservationTest` hält die reine Belegform, unveränderliche Kopien und Fehler unverändert.
  Der bereits bestätigte Engine-Pilot trägt weiterhin den direkten Auswertungsumfang und Aufwand.

## Beobachtete Laufbelege

Die Belege stammen aus dem archivierten Implementerlauf unter `545-stufe2-beleg.leuMz8`.
Gelesen wurden die XML-Berichte, Logs, zugeordneten Stempel und der geprüfte Diff.

| Lauf | Beobachteter Ausgang |
|---|---|
| `make test` auf `98c9b90e0` | Exit 0; `ProcessCandidateObservationTest`: 6/6 je JDK. |
| Regulärer Testlauf | `StandwahlObservationTest`: 5/5 je JDK. |
| Regulärer Testlauf | `ProcessCandidateObservationBindingTest`: 5/5 je JDK. |
| `make port-signaturen-check` | Exit 0; der Diff enthält zwei additive neutrale Vertragstypen. |
| `make spec-abdeckung` auf `98c9b90e0` | Exit 0; 2884 gekennzeichnete Fälle, 592 Festlegungen ohne Beleg, 0 Befunde. |
| Neutrale Beobachtungsgegenprobe, JDK 21 | Prozess: 4/137 rot; Testkit: 2/4664 rot (Beobachtungsassertionen). |
| Neutrale Beobachtungsgegenprobe, JDK 25 | Prozess: 4/137 rot; Testkit: 2/4664 rot (Beobachtungsassertionen). |

Die XMLs bestätigen in allen sechs regulären Suiten keine Fehler, Fehlschläge oder Auslassungen. Auch die
erneuerten regulären Tests auf `f46e9dbac` bestätigen 16/16 je JDK. Die archivierte isolierte neutrale
Gegenprobe endet mit Exit 2; ein einziger Diff betrifft ausschließlich zusätzliche Beobachtungskennungen.
Die auf beiden JDKs erwarteten Positions- und Diagnoseassertionen scheitern, die jeweils 6/6 Formfälle
bestehen und die übrigen Prozess- und Testkit-Fälle sind grün. Die fachlichen Inputs, Schutzentscheidungen
und ihre Wirkungen bleiben vollständig erhalten. Der Gegenbeleg bestätigt die neue Beobachtungszusage.

Das Vollgate auf `f46e9dbac` war grün und hat drei inzwischen ungültige Integrationseinheiten benannt.
`make integration-test` endete anschließend mit Exit 0 und fünf gültigen Einheiten, drei davon neu ausgeführt.
Die Hashes der drei erneuerten Integrationsstempel entsprechen den tatsächlichen PASS-Ausgaben. Der erneuerte
Lauf `make spec-abdeckung stempel-check` meldet Exit 0, dieselben 2884 gekennzeichneten Fälle und 592 Festlegungen
sowie null Befunde und keine ungültige Integrationseinheit. Die Stempelprüfungen bestätigen auch die beiden
Generator-Einheiten. Der Diff `f46e9dbac..3459c18ef` umfasst ausschließlich erzeugte Matrix, Stempel und Abdeckung.

`make gates` auf sauberem `3459c18ef` endete um 07:22:50 UTC mit Exit 0. Der Gate-HEAD-Stempel trägt exakt
`3459c18ef2106212c3acbe6e937d891820009973`. Das archivierte Vollgate meldet null Doku-, Architektur- und
SOLID-FAIL-Befunde,
die Coverage-Grenzen werden eingehalten, 589 reguläre Vertragsfälle sowie der E2E-Berichtsselbsttest bestehen.
Die geprüften Unit- und Integrations-PASS-Hashes stimmen mit dem Belegcommit überein. Alle 28 archivierten
Dateien wurden mit dem dortigen `SHA256SUMS` abgeglichen. Der E2E-Berichtsselbsttest prüft Berichtsfixtures;
E2E-Prüfungen des gesamten Slice bleiben Sache der Closure.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan, Entscheidung und Spec-Konformität des Bausteins | geprüft, ohne Befund |
| Additiver Beobachtungsvertrag und tatsächliche Engine-Bindung | geprüft, ohne Befund |
| Neutrale Aufrufoperation und Kandidaten-Lesemenge | geprüft, ohne Befund |
| Produktiver Schutzpfad, Persistenz und Audit im Diff | unverändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Verdikt:** Die zusätzlichen Zusagen des zweiten Bausteins nach §3 sind für den beschriebenen direkten
Auswertungspfad bestätigt. Der Beleg trägt die modulübergreifende Positionsbeobachtung bis zur
Kandidaten-Lesemenge. Die vollständige historische Herkunft und der gemeinsame fachliche Beleg bis zum
festgeschriebenen Rollenbestand bleiben unter der geltenden Abnahme offen (F-1).

**Übergabe:** Der freigegebene Entwicklungsauftrag kann mit Schritt 3 weiterarbeiten. Die Slice-Closure
setzt die vollständige bestehende DoD voraus. Der Verifier hat keine eigenen Test- oder E2E-Läufe ausgeführt.
