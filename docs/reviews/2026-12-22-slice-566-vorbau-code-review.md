# Review-Report: slice-566 – 2026-12-22

**Review-Art:** Code-Review gegen freigegebenen Vorbauplan und Konventionen.

**Gegenstand:** `b6c747045..90f2cfd2f616fbb0509c917de03d3eea1d2e3645`, vorgezogener Paket- und
Typabschnitt. Der spätere vollständige Produktanschluss bleibt im selben Slice.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- Fixierter Code-Diff und genehmigter Plan slice-566 §§2–4, insbesondere der vorgezogene Bauabschnitt.
  [Unabhängiger Planreview](2026-12-22-slice-566-vorbau-plan-review-r1.md) und die Implementer-Übergabe
  `/tmp/566-vorbau-handoff.md`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-460 Nr. 1–6 und 11,
  SPEC-461 Nr. 1 und 4, SPEC-462 Nr. 2–4, SPEC-401 Nr. 1, SPEC-402 Nr. 7, SPEC-457 Nr. 6,
  SPEC-124, SPEC-465 sowie ARC-004 und ARC-087.
- [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
  [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md),
  [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md).
- `AGENTS.md` §§3/6, `harness/README.md`, `harness/conventions.md`, `v7.0.0` ·
  `regelwerk/modul-10-review-harness.md` und Reviewer-Skill Version 12.
- Letzte einschlägige Reviews am Modell und Typchecker, slice-308 insbesondere Namensform, Endtypen und
  konstruktiver Nachweis, sowie die festgelegte spätere Lieferfolge aus dem genehmigten Vorbauplan.

## Findings

Die Findings folgen §Output-Schema des Reviewer-Skills, `v7.0.0` ·
`regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

Keine Findings.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Fester Diff und Dateireservierung | Geprüft, ohne Befund. `git diff --check` Exit 0. Der Diff enthält genau die vier freigegebenen Modell-, Checker- und Testdateien sowie 54 regulär erzeugte Stempel-/Messdateien. Prozess-, Writer-, Persistenz-, Kompositions- und Sollformdateien sind außerhalb dieses Diffs. |
| `blf-model`, reguläre Paketbildung | Geprüft, ohne Befund. `decideRule` und `commandStep` einschließlich Property-Projektion rufen dieselbe `boundedRelationExpression` auf. Die Hilfsfunktion benutzt den bereits etablierten Ausdrucksreader mit zugelassener Relationsform und der gemeinsamen bestehenden Tiefengrenze. Der gebildete Knoten erhält den vollständigen Pfad. Die unmittelbare Ausdrucksgrammatik, Quellen-, Namens-, Operator- und Deklarationsprüfung, Property-Pflicht und Prozessfehlerform bleiben im gemeinsamen normalen Reader erhalten. |
| `blf-rules`, reguläre Typbindung und Befehlsform | Geprüft, ohne Befund. Die tatsächlichen Reader-Einstiege erreichen die vorhandene `typeOf`/`attrType`-Relationstypauflösung. Sie bindet schrittweise die registrierte Zieltypdeklaration und Endattribut-/UUID-Typen, einschließlich der vorhandenen Sammlungstypen. `checkProcess` hält neben der bestehenden Typprüfung die nach SPEC-462 Nr. 4 geschuldete Literalbindung der Relationsart. Die bestehende Zieltyp- und Feldbindung der Objektbefehle liegt unverändert in `propertyError`. |
| `blf-model-tests`, Prüforakel | Geprüft, ohne Befund. Der neue Positivfall beobachtet die gebildeten Expr-Knoten und den tatsächlichen Feldsatz der regulären Paketform. Die Formfälle prüfen die jeweilige Ausdrucksstelle, die Tiefenfälle das zulässige Maximum und den verorteten Abweisungsfall für die drei bearbeiteten Kontexte. Die neue Testhilfsfunktion bleibt auf neutrale Paketfixtures beschränkt. |
| `blf-rules`-Tests, Prüforakel | Geprüft, ohne Befund. Der reguläre `RulePackageReader` bildet die Paketfixtures, der Checker liest die registrierten Schemata. Die positiven skalaren und mehrwertigen Formen, die Endtypbindung, die verorteten Typ-/Registrierungsfehler und die Textliteralbindung der Relationsart werden an normalen Checker-Ausgängen geprüft. Für die neu gebundene Property-Ausdrucksform ist der Erhalt der bisherigen Prüfung geschützter Relationsattribute ausdrücklich im regulären Checker-Fall beobachtet. |
| Normabgleich | Geprüft, ohne Befund. Suchen nach `SPEC-460`, `SPEC-461`, `SPEC-462`, `relationTypeId`, `Relationspfad`, `Befehlsfelder`, `APPLY_COMMAND` und `DECIDE` führen zur geschlossenen gemeinsamen Ausdrucksform (SPEC-460 Nr. 1–6/11), der Regel-/Prozessbindung (SPEC-461 Nr. 1/4, SPEC-462 Nr. 2–4) und der geschlossenen Befehls-/Property-Form (SPEC-401 Nr. 1). Die eigentliche Ursache-/Resultat-/Wirkungsbindung nach SPEC-402 Nr. 7, SPEC-457 Nr. 6 und SPEC-124 bleibt Gegenstand des vollständigen späteren Anschlusses. Keine konkurrierende Normlesart in diesem Vorbau. |
| AGENTS-Hard-Rules und Strukturbindung | Geprüft, ohne Befund. Keine neue Suppression, Schwellenänderung, neue Toolchain, öffentliche Portänderung oder Änderung von Accepted-ADRs. Die neuen Hauptcodezeilen halten die Review-Längengrenze. Die Sollformdateien sind unverändert, wie der genehmigte Plan für diesen Zwischenstand verlangt. |
| Tatsächliche Laufbelege | Geprüft, ohne Befund. Der Log `/tmp/566-vorbau-test-r2.log` trägt SHA-256 `0c2090ab75a228b3af974923b77e2f37b4e6bed9adf2285a76a3a637017fd094` und endet mit grünen Unit-Einheiten nach `BUILD SUCCESSFUL in 2m 44s`. Die vier zuständigen PASS-Hashwerte der Modell- und Rule-Unit-Einheiten stimmen mit den tatsächlichen Stempeln im Commit überein. Gelesene JUnit-XML bestätigen je JDK Reader 21/21 und Checker 26/26, je 0 Fehler und 0 übersprungene Fälle. |

Die separate Strukturprüfung auf diesem Vorbaustand ist gemäß Plan auszuführen und sichtbar zu halten. Der bisherige
Lauf `/tmp/566-vorbau-process-proof.log` meldet die erwarteten Formabweichungen. Die Sollform bleibt bis zum
vollständigen integrierten und unabhängig geprüften Anschluss unverändert. Dieses Code-Review beansprucht keinen
Gesamt-Gate- oder Closure-Beleg. Es wurden für die Review-Rolle keine eigenen schweren Prüfläufe gestartet.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein in Bezug auf die Code-Review-Befunde des reservierten Vorbaus. Der Vorbau bleibt auf
seinem eigenen Zweig; vollständige Integration und Lieferfreigabe erfordern weiterhin den genehmigten gemeinsamen
Anschluss und sämtliche geschuldeten Nachweise. Der Bericht bestätigt die reguläre lokale Paket-/Typing-Arbeit,
keine vorzeitige Slice-Closure.

**Übergabe:** Verifier für die unabhängige Prüfung des Vorbaunachweises und Planner für die vorgesehene
Dateiübergabe. Der vollständige 566-Anschluss, Sollform- und Gate-Nachweis bleiben in slice-566.
