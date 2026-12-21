# Verifikation slice-545 · Positionsbeobachtung — 2026-12-21

**Gegenstand:** Erster freigegebener Baustein des zusätzlichen Herkunftsnachweises aus §3 von `slice-545`.
Produktstand `12d1bcc30`, Sensor-Dokumentation `7ca288ee0`, Hauptzweigbasis `3fa8b1deb`.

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

- `slice-545` §3, Baustein der unabhängigen Herkunftsprüfung auf `8d582f191`.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  SPEC-457 Nr. 5, SPEC-460 Nr. 10–11, SPEC-043 und SPEC-401 Nr. 1 e) (4)–(5).
- `AGENTS.md`, Harness-Konventionen, Architect-Festlegung für die interne tatsächliche Positionsbeobachtung
  und [Code-Review](2026-12-21-slice-545-positionsbeobachtung-code-review.md).

---

## Findings

Keine neuen Befunde im geprüften Baustein. Für die gesamte DoD bleibt F-1 gemäß
[bisheriger Verifikation](2026-12-20-slice-545-verifikation.md) offen.

## Plan- und Entscheidungskonformität

- Der Diff `8d582f191..12d1bcc30` enthält die geplanten Code- und Testdateien, Testbindung,
  Abdeckungsmatrix und Stempel. Der Nachfolger `7ca288ee0` ändert allein die Sensorübersicht im Harness.
  Die Architektur-/Sicherheitsverträge, Datenhaltung und fachlichen Schutzentscheidungen sind unverändert.
- `Evaluator` zählt die vorhandenen Schritte und liest den fachlichen Wert einmal am bisherigen Zugriffspunkt.
  Für den internen beobachteten Aufruf entstehen ausschließlich technische Kennungen tatsächlicher direkter
  Positionen. Objektkennung, Budgetrechnung und Typdaten bleiben getrennt. Wiederholungen werden in der
  Reihenfolge ihres ersten Auftretens dedupliziert. Die Auswertung selbst bleibt unverändert.
- `ProcessStepEvaluation` nutzt für reguläre und beobachtete Kandidaten denselben privaten Auswertungspfad.
  Ergebnis, Fehler und deklarative Abhängigkeitsermittlung bleiben erhalten. Die Beobachtung bindet eigene
  Positionsversionen sowie die Ersatzversion des Kandidaten und unterscheidet Regel, Befehlsfeld, leer und
  fehlende Position. Beobachtete Listen und Feldzuordnung sind abgelöste, unveränderliche Kopien.
  Der reguläre öffentliche Vertrag enthält allein seine bisherige Antwort.
- `EvaluatorPositionObservationTest` hält die unabhängig angegebenen Positionsmengen und fachlichen Sollwerte
  gegen die beiden Aufrufe. Die explizite Funktionsmatrix entspricht dem Reader-Bestand mit 35 Funktionen.
  Literale, fehlende/leer gelesene/Sonderwerte, Objektkennung, Wiederholung, verschachtelte Argumentreihenfolge,
  numerische Weitung, Fehlerausgänge und Aufwand je Aufruf sind erfasst. Der Test auf Unveränderlichkeit und
  Aufruftrennung hält je erfolgreichen Aufruf die beobachtete Menge.
- `ProcessPositionObservationTest` verwendet den regulär geladenen Prozessstand. Regel und Felder besitzen
  eigenständige Positionsmengen mit unabhängigen Erwartungen über die tatsächliche Leseaufzeichnung, darunter
  gelesene Abwesenheit und Ersatzversion. Reguläre und beobachtete Ergebnisse werden verglichen. Belegte
  Abwesenheit und Sonderwerte sowie unveränderte Fehlerausgänge und Snapshot-Trennung sind erfasst.

## Beobachtete Laufbelege

Die folgenden Belege stammen aus dem archivierten Implementerlauf unter `545-positionsbeobachtung-beleg.9DserY`.
Der Verifier hat Protokolle, XML-Berichte, Stempel und Diff am genannten Commit verglichen.

| Lauf | Beobachteter Ausgang |
|---|---|
| `make test` auf `12d1bcc30` | Exit 0. `EvaluatorPositionObservationTest`: 5/5 je JDK. |
| `make test` auf `12d1bcc30` | `ProcessPositionObservationTest`: 5/5 je JDK. |
| `make spec-abdeckung` | Exit 0, 2868 gekennzeichnete Fälle, 592 Festlegungen ohne Nachweis, 0 Befunde. |
| Neutrale Beobachtungsgegenprobe, JDK 21 | 365 Engine-Fälle, davon 8 fehlgeschlagene Beobachtungsassertionen. |
| Neutrale Beobachtungsgegenprobe, JDK 25 | 365 Engine-Fälle, davon 8 fehlgeschlagene Beobachtungsassertionen. |

Die XMLs bestätigen in allen vier regulären Pilot-Suiten jeweils null Fehler, Fehlschläge und Auslassungen.
In der isolierten Gegenprobe fehlen die zusätzlich erwarteten nichtleeren Positionsaufzeichnungen. Beide neuen
Suiten haben dort pro JDK je vier gezielt fehlgeschlagene Assertions, die gewöhnlichen Engine-Fehlerfälle und
die übrigen Engine-Fälle bestehen. Der diffgeprüfte Gegenstand betrifft allein die neu eingeführte neutrale
Aufzeichnung. Daraus folgt die Aussagekraft des zusätzlichen Beobachtungsbelegs. Die Gegenprobe verändert
keine bestehende fachliche Schutzentscheidung. Exit 2 des neutralen Testlaufs entspricht den beobachteten
Assertionfehlern. Die Engine-Stempel des grünen Produktstands stimmen mit den ausgegebenen PASS-Hashes überein.

`make gates` auf sauberem `7ca288ee0` endete mit Exit 0. Der Gate-HEAD-Stempel trägt exakt diesen Commit.
Das archivierte Gate-Protokoll meldet null Doku-, Architektur- und SOLID-FAIL-Befunde, die Testmatrix
ist grün, die Coverage-Grenzen werden eingehalten und der abschließende Stempelcheck ist gültig. Der
E2E-Berichtsselbsttest besteht. Der geprüfte SHA256SUMS-Satz bestätigt die abgeglichenen archivierten Dateien.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Plan und Spec-Konformität des Bausteins | geprüft, ohne Befund |
| `Evaluator` und `ProcessStepEvaluation` | geprüft, ohne Befund |
| Neutrale Testmatrix, Sensoren und Laufbelege | geprüft, ohne Befund |
| Öffentliche Verträge und Altbestand im Diff | unverändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Verdikt:** Die zusätzlichen Zusagen des ersten Bausteins nach §3 sind für den beschriebenen direkten
Auswertungspfad bestätigt. Der Beleg trägt die neutrale Positionsbeobachtung. Der gemeinsame fachliche Beleg
der einschlägigen Herkunft bis zum gespeicherten Rollenbestand bleibt unter der geltenden Abnahme offen (F-1).

**Übergabe:** Der freigegebene Entwicklungsauftrag kann mit der unabhängigen Herkunftsprüfung weiterarbeiten.
Die Slice-Closure erfordert die vollständige bestehende DoD; ihre E2E-Pflichten sind unverändert. Der Verifier
hat keine eigenen Test- oder E2E-Läufe ausgeführt.
