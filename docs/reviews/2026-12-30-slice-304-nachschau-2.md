# Review-Report: slice-304 — Zweite Nachschau — 2026-12-30

**Review-Art:** Gezielte Nachschau zu F-3 und F-11 einschließlich Folgewirkungen

**Gegenstand:** slice-304 ab `cee6dedbd` auf `main` bis einschließlich „Matrix und Stempel für die Prüfungen
der Laufzeitgrenzen übernehmen“. Eigener Archivabzug des festen Prüfstands. Der Korrekturvergleich beginnt
nach „Abgeschlossene Archivabschaltung und Prozessrechte vom Hauptzweig übernehmen“. Prüfwert des gesamten
Diffs mit `git diff --binary` und `git hash-object --stdin` `ebe20f105c94337f6c5121db39ee75e78cc52ab9`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- slice-304 §§1–4 und 6 mit der Planübergabe und dem Implementerbericht. Die Übergabe betrifft auch slice-316
  und slice-648. Nachbarn an den Modulgrenzen und am Anwendungsstart sind slice-074, slice-567, slice-811 und
  slice-813. Vergleichbare Befunde der Reviews zu slice-303, slice-312, slice-787 und slice-789 samt Nachschauen.
- [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-12](../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  [LH-QA-11](../../spec/lastenheft.md#lh-qa-11--zentralität-und-regeltransparenz). In der Sicht ARC-003, ARC-008,
  ARC-010,
  ARC-018, ARC-019, ARC-023, ARC-061 und ARC-069.
- Für Regeln, Anwendung und Verträge [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md),
  [ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md),
  [ADR-0007](../plan/adr/0007-deploymentunabhaengiges-framework.md) bis
  [ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md),
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) und
  [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md). Für die Prüfungen
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0117](../plan/adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) und
  [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md). Angrenzende
  Entscheidungen zu den berührten Komponenten
  [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md),
  [ADR-0083](../plan/adr/0083-verwerfen-quarantaenierter-neuberechnungsauftraege-mit-unbestimmtem-wert.md),
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md),
  [ADR-0123](../plan/adr/0123-gleichheit-pseudonymisierter-werte-im-berechtigungsmodell.md),
  [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
  [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md),
  [ADR-0158](../plan/adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md),
  [ADR-0165](../plan/adr/0165-urheber-zwischen-aktivierung-und-neuberechnung.md) und
  [ADR-0166](../plan/adr/0166-urheber-der-folgen-und-grenzen-am-vermerk.md).
- `AGENTS.md` §§3–6, `harness/README.md`, `.claude/commands/implement-slice.md` und Reviewer-Skill.
- Erstbericht, erste Nachschau und Auslegung des Architects zu den Eingabegrößen,
  [LH-FA-15](../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).
  Korrekturplan zu Pfadrechten und Eingabegrößen, Übergabe zur zweiten Nachschau mit Mutationsgruppen b1 bis b5.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| — | — | Keine neuen Findings | — | — | — | — |

## Nachschau der Korrekturen

| Befund | Ergebnis |
|---|---|
| F-3 | Geschlossen. Erreichte Pfadziele bleiben auch bei Überschreiten der Schritt-, Tiefen- oder Bytegrenze für die Rechteprüfung und das Abfrageaudit erkennbar. Eine Verweigerung führt vor der Auswertung zu `ACCESS_DENIED`. Bei zulässiger Lesung erhält der Auswerter den Fehler des Pfads. |
| F-11 | Geschlossen. Die Größe richtet sich je Regel und Weg nach den gelesenen Werten. Die Belegung des verborgenen Nebenfelds entscheidet weder am Ausgangsobjekt noch am Pfadziel über die Bytegrenze. Nennt die Regel die geschützte Position, gilt das Leserecht auch beim Fehlen des Werts. |

Die in der ersten Nachschau geschlossenen Befunde F-1, F-2 und F-4 bis F-10 bleiben geschlossen.
Die Prüfung der Klasse „Budgetfehler vor Eingaberechten und Abfrageaudit“ umfasst die Vorbereitung der Ziele,
die Reihenfolge der Rechte und Abfragen sowie die Eingabegrößen bei Validierung, Entscheidung und Simulation.

## Prüfweg

Suchausdrücke im Gesamttext waren unter anderem `maxSteps`, `maxDepth`, `maxInputBytes`,
`EVALUATION_BUDGET_EXCEEDED`, `attribute.read`, `pseudonym.query`, `PSEUDONYM_QUERY`, `$id`,
`SEC-79`, `THR-048`, `SPEC-043`, `SPEC-186` und `SPEC-456`. Maßgeblich waren SPEC-027, SPEC-043 a) bis h),
SPEC-126, SPEC-172 bis SPEC-174, SPEC-186 Nr. 3, SPEC-238 Nr. 3 e), SPEC-340 Nr. 3 und 7,
SPEC-456 Nr. 2, 3 und 6, SPEC-460 Nr. 3, 4, 10 und 11, SPEC-461 Nr. 2, 3 und 6 sowie SEC-05 und SEC-79.

Bei F-3 vermerkt `PathInput.measure` für die Rechteprüfung die erste überschrittene Grenze.
`forEachSource` führt die weiteren Schritte pro Quelle fort. `RuntimeImage.prepare` erhält die Zielidentitäten
und die Referenz auf eine eigene Vorgabe. Bei drei Schritten prüft der Fall das Recht am ersten Ziel allein,
dann die Verweigerung am ersten und am zweiten von zwei Zielen. Die gesenkte Tiefe greift bereits vor dem
ersten Ziel. Beide Fälle prüfen den Grenznamen mit Recht und die Codes der abgewiesenen Gleichheitsabfragen.

Bei F-11 begrenzt `RuntimeInputs` die angerechneten Werte je Durchlauf auf die gelesenen Namen.
`ValidationRules` erhält die Auswahl am Laufzeitport. `RuntimeImage.calculate` bezieht neu berechnete
Werte in die Größe der Folgeregel ein. Der Auswerter zählt den gleichen Pfad einmal, getrennte Wege
zum selben Objekt jeweils für sich. Das Vorablesen lässt Werte reiner Zwischenstationen bei der
Größenberechnung aus. Für andere Aufrufer von `RelationExpressionReads` bleibt die bisherige Zählweise
erhalten. Die Objektkennung bleibt wie im bisherigen Eingabebudget Metadatum.

Die Fälle an Quelle und Ziel prüfen 128 und 129 Bytes bei fehlendem, falschem und wahrem `blank`.
Am Auditfall ergeben 125 Bytes des Zieltexts und drei Bytes der eigenen Vorgabe genau die Grenze.
Der Rechenfall verdoppelt 64 bzw. 65 Bytes und prüft das Budget der anschließenden Entscheidung.

**Belege.** Die eigene Auszählung der XML ergibt im unveränderten Prüfabzug 25 bestandene Fälle.
Alle fünf Mutationsgruppen verwenden denselben Stand und denselben Filter. Die Änderungen und die
Fehlermeldungen der Gegenproben stimmen mit den jeweils benannten Fällen überein.

| Probe | Beobachtung |
|---|---|
| b1 | Beide neuen Pfadfälle erhalten den Budgetfehler anstelle der Rechteverweigerung. |
| b2 | Fünf Fälle scheitern bei Einbezug sämtlicher Werte des Ausgangsobjekts. |
| b3 | Zwei Fälle scheitern bei Einbezug sämtlicher Werte des Pfadziels. |
| b4 | Drei Fälle übersehen die erwartete Grenzüberschreitung ohne Zielbytes. |
| b5 | Zwei Fälle scheitern bei doppelter Zählung und ausgelassenem Berechnungsergebnis. |

Der anfängliche Eindeutigkeitsfehler im Aufbau des zweiten Ziels ist kein Beleg für F-3. Die Mutation b1
belegt beide Verweigerungen am korrigierten Aufbau. Es gab in den fünf Gruppen jeweils 25 Fälle, keine
übersprungenen Tests und keine technischen Fehler. Der vorgelegte Lauf von `make gates` meldet Exit 0.
Bis zum Prüfkopf ändern sich danach allein Stempel und Abdeckungsmatrix. `git diff --check` für die
Korrekturen blieb ohne Befund. Es gab keine eigene Wiederholung der Mutationen.

**Grenze der Prüfung.** Für die Rechteprüfung werden auch nach Überschreiten des Auswertungsbudgets
die noch erreichbaren Zielidentitäten bestimmt. Der Aufwand hängt weiter von den erreichbaren Kanten
und Objekten ab. Die Prüfung umfasst keine Lastmessung dieses Zugriffs. Der ungefilterte Vorlauf der
Portbindung mit 470 Fällen gehört zum Stand der ersten Nachschau. Das Korrekturdelta ändert weder
Komposition noch Referenzanwendung. Die zusätzliche Wiederholung und die Abschlussläufe sind hier
nicht als Ergebnis des neuen Stands gewertet.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/main`, Pfadauflösung, Rechte, Audit, Grenzen, Validierung und Neuberechnung | geprüft, ohne weiteren Befund |
| `blf/testing/blf-testing/src/test`, Aufbau, Eingabegrenzen und Mutationsbelege | geprüft, ohne weiteren Befund |
| `docs/plan/planning`, Korrekturplan und Zuordnung der Fälle | geprüft, ohne weiteren Befund |
| `docs/developer` und `stempel`, Herkunft der erzeugten Änderungen | geprüft, ohne weiteren Befund |
| `harness` und `harness/sensors`, Nachzug der Prüffälle | geprüft, ohne weiteren Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen Klassen

## Verdikt

**Merge-blockierend:** nein. F-3 und F-11 sind geschlossen.

**Übergabe:** An den Verifier zur Prüfung der Lieferpunkte und der ausstehenden Abschlussnachweise.
