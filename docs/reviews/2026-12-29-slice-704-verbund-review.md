# Review-Report: slice-704 — Verbundprüfung — 2026-12-29

**Review-Art:** Unabhängiges Code-Review der Zusammenführung gegen Plan, Entscheidungen und Konventionen

**Gegenstand:** slice-704 seit der [ersten Verifikation](2026-12-29-slice-704-verifikation.md), mit den
Bindungen aus slice-563, slice-738 und slice-745, der zusätzlichen Probe B3 und den gemeinsamen Sollformen.
Geprüfter Baum `a148ec7d94d8c37b1c26a226642757d7b54a312d`.

**Skill:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex, Reviewer) · **Datum:** 2026-12-29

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

- Plan slice-704 §§3 und 4, paralleles Planreview, Erstbericht und Nachschau zu slice-704,
  Review und Nachschau zu slice-563, Review zu slice-738, Implementer- und Verbundbericht.
- `AGENTS.md` §§3 bis 6,
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), ARC-061 und ARC-083.
  Für die Auswertung gelten [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md),
  [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) und
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md).
  Die Prüfbelege folgen [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Suche in der gesamten Spezifikation nach `SPEC-238`, `SPEC-401`, `SPEC-402`, `SPEC-366`, `SPEC-461`,
  `valueEqualityForms`, `Schutzlage`, `Vorteilsprüfung`, `OWN_ADVANTAGE_REJECTED`, `EVALUATION_ERROR`
  und `PSEUDONYMIZATION_UNAVAILABLE`. Abgeglichen wurden besonders SPEC-238 Nr. 1 d) bis f),
  SPEC-366 Nr. 1 a), SPEC-401 Nr. 4 d), SPEC-402 Nr. 7 f), SPEC-461 Nr. 3 und die Einträge der
  Vergleichsfehler im Fehlerkatalog.

## Findings

Keine neuen Befunde. Die Zuordnungen aus der [Nachschau](2026-12-29-slice-704-nachschau.md) bleiben erhalten.

## Prüfung der Zusammenführung

**B3 an beiden Handlern.** Die Instanz liefert P. Der Selbstvergleich liest `secret`.
Die Änderung schreibt `blank`, die Beziehung betrifft `department` am Quelltyp. U kommt jeweils nur über
`StandKey.Protection` in den Kreis der Handelnden. Beide Handler geben die Schutzlage an
`ProcessCommandChecks.guarded` und melden das Ergebnis der Validierung gestaffelt.
Der Test belegt folgende Entscheidungen für beide Befehle.

| Wächter | Formenquelle | Schutzlage | Ergebnis | Handelnde im Rechtevergleich |
|---|---|---|---|---|
| weist bei U ab | keine lesbare Form oder Ausfall | U | `ACCESS_DENIED` | kein Aufruf |
| keiner | Ausfall | U | `PSEUDONYMIZATION_UNAVAILABLE` | kein Aufruf |
| keiner | keine lesbare Form | U | `OWN_ADVANTAGE_REJECTED` | P und U |
| keiner | keine lesbare Form | V | `EVALUATION_ERROR` | P und V |

Die Gegenproben `704-verbundobj` und `704-verbundrot` entfernen getrennt die jeweilige Schutzlage.
Beide Patches beschränken den Testlauf zusätzlich auf die betroffene Klasse. Beide XML-Auswertungen belegen
auf JDK 21 genau einen Fehlschlag unter zwölf Fällen. Beim abweisenden Wächter kam im neuen Fall eine
`BlfException` anstelle der erwarteten `CommandRejected`. Die Prüfung des Rückgriffs auf O liegt getrennt
im Prozesskern. Der neue Fall prüft die Entscheidung des Handlers.

**Sollformen.** Beide vor dem Fortschreiben ermittelten Diffs stimmen in allen Hunks mit den Änderungen
gegenüber der eingebrachten Sollform von slice-738 überein. `RuleChecker.attributeValueType` erlaubt
den einfachen Pfad und hält die Sperre berechneter Attribute. Im Konstruktor der Basiskomposition
erhält `ProcessStepEvaluation` die Auswertungsquelle und liefert die Validierungen mit der gebundenen
Quelle ruhender Beziehungen. Beide gebauten Methodenmengen enthalten die erwarteten Einträge.
Je JDK stimmt die gesamte `actual.tsv` mit der Vereinigung der 3955 gemeinsamen Formen und der
unveränderten JDK-spezifischen Form von `ProcessActivationInstallation.java` überein.
Die Berichte für Auswahl, Wirkungsorte und Sollvergleich sind auf JDK 21 und 25 leer.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/main` | geprüft, ohne Befund. Geplante Objektformen, Schutzlagen und Sperre am Quelltyp bleiben gemeinsam wirksam. |
| `blf/core/blf-engine/src/test` | geprüft, ohne Befund. Beide Fixtures erhalten `resourceType` mit Vorgabe `article` und die optionale Formenquelle. `ProcessProtectionTest` verwendet `identity`. |
| `blf/core/blf-rules` | geprüft, ohne Befund. Die Prüfung der Framework-Auslöser und die der geschützten Pfade bestehen nebeneinander. |
| `blf/testing/blf-testing` | geprüft, ohne Befund. Die Fälle zu den Kandidaten und zum Prozessbeginn sind im gemeinsamen Lauf enthalten. |
| `referenzanwendung/src/main` | geprüft, ohne Befund. Quelltyp am Identitätswächter, Objektspeicher am Zugriffsteilnehmer, Ausstellerabweisungen und Prozessdeklarationen sind erhalten. |
| `referenzanwendung/src/test` | geprüft, ohne Befund. Die Fälle zur Komposition und die Prüfung der Ereignistabelle liefen auf beiden JDKs. |
| `referenzanwendung/src/durchstich` | geprüft, ohne Befund. Die XML-Berichte enthalten die Validierungs-, Schutzlagen- und Archivfälle aus §4. |
| `docs/user` | geprüft, ohne Befund. Die Hinweise zu Vergleich, Ausnahmen beim eigenen Vorteil und Prozessauslösern stehen zusammen in `regelpakete.md`. |
| `docs/developer` | geprüft, ohne Befund. Die Fallliste führt B3 mit SPEC-238, SPEC-401 und SPEC-402 jeweils als PASS. |
| `harness` und `harness/sensors` | geprüft, ohne Befund. Index und Beschreibung erfassen den gemeinsamen Fall. |
| `tools/repo/process-proof` | geprüft, ohne Befund. Der Abgleich erfasst beide JDKs einschließlich der Zusatzformen. |
| `stempel` | geprüft, ohne Befund. Gegenüber dem Stand des Gate-Laufs kamen ausschließlich Stempel und Abdeckungsmatrix hinzu. |

**Beleggrenze.** Eigenständig geprüft wurden Diff und Leerraum, die beiden Mutationspatches mit den
Auswertungen, die erzeugten JVM-Berichte und die JUnit-XML. Die zehn ausgewählten Klassen enthalten je
JDK dieselben 77 bestandenen Fälle. Die Abschlussläufe weisen 418 bestandene Fälle für `make e2e-embedded`
und 14 plus einen für `make keycloak-e2e-embedded` aus. Die drei Laufberichte nennen denselben sauberen Stand
und Exit 0. Das Protokoll `704-verbund2.log` belegt für den Lauf einschließlich `make gates` Exit 0,
626 bestandene Vertragsfälle und gültige Stempel. Kein eigener Build oder erneuter Lauf der Mutationen.
Die fachliche Prüfung der unabhängig gelieferten Teile außerhalb der Schnittstellen verbleibt bei deren Reviews.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein.

**Übergabe:** Zur unabhängigen Verifikation des gemeinsamen Stands.
