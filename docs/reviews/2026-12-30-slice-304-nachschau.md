# Review-Report: slice-304 — Nachschau — 2026-12-30

**Review-Art:** Nachschau zu F-1 bis F-10 und Prüfung der Folgewirkungen

**Gegenstand:** slice-304 ab `cee6dedbd` auf `main` bis einschließlich „Abgeschlossene Archivabschaltung und
Prozessrechte vom Hauptzweig übernehmen“. Eigener Archivabzug des festen Prüfstands. Prüfwert des Diffs mit
`git diff --binary` und `git hash-object --stdin` `16ab0e84dd7b9c81b3dbb09b76e4c4ad05bfe870`.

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
- Erstbericht, Auslegung des Architects zu F-1, Korrekturplan, Übergabe zur Nachschau einschließlich e5 und e6.
  Für die Tags zusätzlich
  [LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) und
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), für die Grenzen
  [LH-QA-14](../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-3 | HIGH | Bei Überschreitung von `maxSteps` während des Vorablesens verliert der Pfad sämtliche Ziele für die Attributprüfung. Trotz verweigertem `attribute.read` am ersten Ziel liefert die Auswertung bei einem zweiten Ziel den Budgetfehler statt `ACCESS_DENIED`. | [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), SPEC-456 Nr. 6 a) und b), SEC-79 | `RelationExpressionReads.kt` · „catch (failure: BlfException)“ und „ResolvedRelationPath(emptyList(), input.bytes, failure“, `RuntimeImage.kt` · „if (failure is EvaluationBudgetExceeded) continue“ | ja, `make test` mit einem und zwei Zielen bei drei Schritten | Budgetfehler vor Eingaberechten und Abfrageaudit |
| F-11 | HIGH | Bei lesbarem Objekt und lesbarem `code` an der Bytegrenze verrät der Wechsel zwischen Trace und Budgetfehler, ob das verborgene optionale Attribut `blank` gesetzt ist. Die Größenberechnung zählt auch die Werte solcher Nebenfelder an Quelle und Pfadzielen, deren Rechte der Aufruf nicht prüft. | [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), SPEC-456 Nr. 6, [ADR-0009](../plan/adr/0009-zentraler-business-logic-catalog.md) „Auswerten ohne Aussage über Verborgenes“ | `RuntimeImage.kt` · „Evaluator.evaluate(expr, local, related“, `Evaluator.kt` · „resource.properties.entries.sumOf“, `RelationExpressionReads.kt` · „val size = ExpressionBudget.sizeOf(target, uuids)“ | ja, `make test` mit gleichem lesbarem Eingabestand und verborgenem Boolean, einmal gesetzt und einmal fehlend | Budgetfehler vor Eingaberechten und Abfrageaudit |

## Prüfweg

Gezielt nachgeschlagen wurden `maxSteps`, `maxDepth`, `maxInputBytes`, `attribute.read`, `pseudonym.query`,
`SEC-79`, `EVALUATION_BASIS_DORMANT` und die Katalogkennungen aus dem Erstbericht. Maßgeblich sind SPEC-043
a) bis g), SPEC-126, SPEC-186 Nr. 3, SPEC-238 Nr. 3 e), SPEC-340 Nr. 7, SPEC-382 Nr. 1, SPEC-456 Nr. 3 und 6,
SPEC-460 Nr. 3 c), 6 und 7 und SPEC-461 Nr. 2, 4 und 6.

**F-3.** `DECIDE` prüft `isEmpty` auf der Sammlung der Werte von `code` über eine Relation mit `max = 2`.
Die Policy erlaubt jedes `object.read` und verweigert `attribute.read` für `code` am ersten Ziel.
Bei `maxSteps = 3` zählen für das Vorablesen Pfad, Quelle und erstes Ziel. Ein einziges Ziel erreicht
`requirePosition`, mit einem zweiten scheitert der vierte Schritt. Die Objektkennungen in `touched` bleiben,
die Liste für `requirePosition` ist leer. SPEC-456 Nr. 6 b) regelt auch den Fall einer unbestimmbaren Lesemenge.
Ebenso kann bei nachträglich gesenktem `maxDepth` bereits der erste Schritt vor jeder Zielprüfung abbrechen.
Bei bestimmbaren und erlaubten Eingaben gilt die Grenze gemäß SPEC-043 e) und f).

**F-11.** Bei `maxInputBytes = 128` genügt im gespeicherten Zustand `DECIDE exists(code)` mit 128 ASCII-Zeichen
in `code` und sonst leerem Objekt. Das Setzen von `blank` auf falsch kostet ein Byte. Alle gelesenen Regelpositionen
und deren Rechte sind identisch. Schon `ExpressionBudget.subject` entscheidet nun anders, bevor der Ausdruck
ausgewertet wird. Für verborgene Nebenfelder an Pfadzielen gilt dieselbe Rechnung über `PathInput.retain`.
SPEC-186 Nr. 3 zählt jedes gelesene Objekt zur Eingabe. Die Abgrenzung des gezählten Inhalts mit Blick auf die
Vertraulichkeit liegt dem Architect zur Klärung vor. Beide offenen Befunde beruhen auf der Codeprüfung.

## Nachschau der Korrekturen

| Befund | Ergebnis |
|---|---|
| F-1 | Geschlossen. Der Altwertvergleich an relevanten Positionen folgt der Leserechtsprüfung. Fehlende, gleiche, verschiedene und entfernte Werte, reine Vorgaben und betroffene Ziele sind abgedeckt. |
| F-2 | Geschlossen. Das KDoc beschreibt die gemeinsame Transaktion. |
| F-3 | Teilweise behoben. Beim Überschreiten von `maxInputBytes` bleiben die Identitäten und die Vorgabe für die Rechteprüfung und das Abfrageaudit erhalten. Die Klasse bleibt offen. |
| F-4 | Geschlossen. Beide Pfade prüfen den gewandelten Zielwert über `calculatedValue`. Der Fall mit DECIMAL(3,1) trennt 99 von 1000. |
| F-5 | Geschlossen. Die Fälle laufen in `blf-testing` mit `EngineWorld`. Die Beobachtung delegiert an `MemoryPolicyData`. |
| F-6 | Geschlossen. Alle zehn PostgreSQL-Fälle tragen fachliche Kennung und Kriterium. |
| F-7 | Geschlossen. N1 vergleicht den Tabellenstand einschließlich Outbox. P2 ruft auch den gespeicherten Stand ohne Simulation auf. |
| F-8 | Geschlossen. Der Kardinalitätsfall nutzt `DENY` für `object.read`. |
| F-9 | Geschlossen. Jede berechnete Position gleicht beide Lesesichten ab. Der Fall prüft Entscheidung und Aktion bei gleicher Existenz und verschiedenem Zwischenwert. |
| F-10 | Geschlossen. Die geänderten Hauptquellzeilen von BLF halten 120 Zeichen ein. |

Der übergebene Lauf von `make gates` meldet Exit 0, ebenso der ungefilterte Vorlauf von `make e2e-embedded`
mit der Kennung `openiam-durchstich-2080213-30014`. Zum Prüfstand ändern sich nur `docs/` und `stempel/`.
Die eigene Zählung der XML ergibt 470 Tests in 90 Berichten, null Fehler, Fehlschläge und übersprungene Tests.
Die Unit-Belege zeigen bei 18 Fällen vier Fehlschläge vor und keinen nach der Korrektur. rev1, rev2 und rev3
liefern vier, zwei und drei Fehlschläge. Die Gegenproben u1 bis u11 stimmen mit den Zählungen der Übergabe
überein. Im gefilterten PostgreSQL-Lauf bestehen alle elf Fälle, er1 und er2 zeigen drei und einen Fehlschlag.
Die Gruppen e1 bis e6 liefern neun, sechs, vier, vier, fünf und zwei Fehlschläge. Der Filter der beiden
nachgeholten Gruppen ist bytegleich mit dem des grünen Laufs. Keine eigenen Wiederholungen der Mutationen.
Die Abschlussläufe stehen aus.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-engine/src/main`, Altwert, Transaktionszusage, Zielwert und ruhende Beziehungen | geprüft, ohne weiteren Befund |
| `blf/testing/blf-testing/src/test`, Umzug, Speicherdoubles, Kardinalität und neue Gegenproben | geprüft, ohne weiteren Befund |
| `blf/testing/blf-testing/src/main`, `src/testFixtures` und `verbraucher`, Regelwahl | geprüft, ohne weiteren Befund |
| `referenzanwendung/src/main` und `tools/repo/process-proof`, Laufzeitbindung und Sollwert | geprüft, ohne weiteren Befund |
| `referenzanwendung/src/durchstich`, Tags, Altwert, Korrelation und Pfadrechte | geprüft, ohne weiteren Befund |
| `docs/plan/planning`, `docs/user`, `docs/developer` und `stempel`, Korrekturplan und Herkunft der Belege | geprüft, ohne weiteren Befund |
| `harness` und `harness/sensors`, betroffene Targets | geprüft, ohne weiteren Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Budgetfehler vor Eingaberechten und Abfrageaudit

## Verdikt

**Merge-blockierend:** ja. F-3 bleibt teilweise offen, F-11 betrifft die Vertraulichkeit bei sonst erlaubten Eingaben.

**Übergabe:** Zurück an den Implementer. Die nächste Nachschau prüft die Klasse über Quelle und Pfadziele,
die verschiedenen Budgetgrenzen und die zugehörigen Auditfolgen. Die Verifikation der Lieferpunkte folgt gesondert.
