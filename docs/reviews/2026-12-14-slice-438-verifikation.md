# Verifikations-Report: slice-438 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und die Hard Rules
(`AGENTS.md` §3.2, §3.7, §3.8). Gefragt ist „Bauen wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der
Diff-Review (Reviewer, Report `2026-12-14-slice-438-review.md`). Es folgt keine weitere Nachschau.

**Gegenstand:** slice-438, Zweig `slice-438`, Kopf `ea6676202`. `main` bei `6aab53bbe` liegt im Zweig; Review-Stand
`65e59345c`. Nach dem Review neu: die Klasse `RelationRowsOfForeignTenantTest` (`84eb1fc0a`), der Fall zum Delta in
`ObjectMutationRightsTest` (`9ce2859cd`), die Nacharbeit zu F-4 und F-5 (`6d7e6e698`), Plan, Matrix, Stempel
(`ea6676202`).

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, Diff, Spezifikation (`SPEC-300` Nr. 5 und Nr. 6, `SPEC-388` Nr. 1, `SPEC-441` Nr. 2 g),
`SPEC-442`, `SPEC-542` Anm. 10 Nr. 7) mit geöffneter Stelle, Regeln 1 bis 11 der Welle `wave-011-testabdeckung`, die
Träger-Dateien slice-434, slice-346, slice-335, slice-337. Kein `make gates`, kein `make test`, kein E2E-Target, kein
Push (Auftrag). Vor den Mutationen habe ich auf das Ende fremder `make`-Läufe gewartet (`pgrep -x make`).

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die
> Sensor-Datei.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| `git status` im Arbeitsbaum | sauber |
| `.harness/state/gates-passed.head` | `ea6676202…` = Kopf |
| `.harness/state/gates-passed.diffsha` gegen `tools/harness/working-tree-hash.sh` | gleich (`02af93d5…`) |
| `make stempel-check` (ohne Docker) | Exit 0, „Selbstprobe und Stempel gueltig“, keine Einheit ohne gültigen Stempel |
| `make umzugsbilanz` | PASS; Basis `6aab53bbe`; Fälle 2312 gegen 2344; bilanzpflichtig 0, Befunde 0 |
| `git diff 6aab53bbe HEAD --name-only` | nur `blf/core/blf-engine/src/test/`, `stempel/`, `docs/`; kein `src/main`, kein `referenzanwendung/`, kein `tools/repo/` |
| `@Test` im Diff der Testquellen gegen `main` | 32 neu, 0 entfernt; jeder neue `@Test` hat in der KDoc davor ein `@spec` |
| Suppression im Diff (`Suppress`, `noqa`) | keine |
| Matrix gegen Tags (`git grep "@spec SPEC-300"`, `-388`, `-441` auf `main` und Kopf) | Zuwachs gleich: 300 +19, 388 +5, 441 +20; `SPEC-442` 5 Fälle, Matrix 5 |
| Mutationen M1 bis M5 | siehe unten |

## Mutationen (selbst gefahren)

Wegwerfkopie des committeten Stands `ea6676202` (eigener Arbeitsbaum neben dem Repo, danach entfernt), je Mutation
`:blf-engine:test` (240 Fälle) unter `systemd-run --user --scope -p MemoryMax=8G` und `timeout`; Skripte nur im
Scratchpad.

| Nr. | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| M1 | `RelationExpressionReads` 119 (Mandant der Kante) | Bedingung `false` | rot — `RelationRowsOfForeignTenantTest`, Relation nicht gefolgt |
| M2 | `RelationExpressionReads` 124 (Mandant des Ziels) | Bedingung `false` | rot — `RelationRowsOfForeignTenantTest`, Zielobjekt nicht gelesen |
| M3 | `ReverseRelationReads` 41 | Bedingung `false` | rot — `RelationRowsOfForeignTenantTest`, Quelle des Rückwärtspfads |
| M4 | `ObjectMutationRights` 148 (Delta) | `check(true)` | rot — `ObjectMutationRightsTest`, Delta erreicht den Guard nicht |
| M5 | `RecalculationRightCheck` 140 (`removeBlock`) | fremder Mandant | rot — `RecalculationRightCheckTenantTest`, Vermerk im Mandanten |

Jeder Lauf: genau ein Fall rot (240 Fälle, 1 fehlgeschlagen), und der rote Fall ist der, den der Plan nennt. M5 trifft
einen Fall, den die Nacharbeit zu F-4 (`assertOnlyOwn`) umgeformt hat: Die gelockerte Zusicherung („mindestens ein
Aufruf, alle im eigenen Mandanten“) fängt die Mutation weiter.

## DoD Zeile für Zeile

| DoD-Zeile (§2) | Beleg | Urteil |
|---|---|---|
| Zustandsraum und Satztabelle | §3 trägt Satztabelle (acht Sätze mit Zelle und Fall), Liste der Mandanten-Argumente (14 Klassen-Zeilen) und die Suchbegriffe `scope`, `job.`, `instance.`, `caller.`; „Nicht in der Liste, mit Träger“ nennt je Klasse einen Träger | erfüllt |
| Fälle: Doubles werten die Kennung aus, je Zelle ein Fall rot in `blf-engine` | Doubles: `requireOwnTenant`, Zeilen je Mandant, `InMemoryLedger` gegen `key.tenantId`; keine Assertion entfernt, 0 `@Test` weg; Tabelle „Mutationsläufe, gefahren“ 173 Kandidaten, 167 rot, 6 Überlebende mit Ausgang; M1 bis M5 hier bestätigt | erfüllt |
| `checkManaged` (fünf Stellen) mit „Aufruf entfernt“ | fünf Fälle in `ObjectMutationCommandRightsTest`; Plan nennt die Stelle der Zusage (`SPEC-440` Nr. 5 f)) vor dem Fall; 47 Kandidaten von `ObjectComponent` rot | erfüllt |
| Tags: `@spec` je neuem oder geändertem Fall, Stellennummer gegen Wortlaut, Matrix committet | Tag an jedem neuen Fall; Matrix `docs/developer/spec-abdeckung.md` im Kopf, Zuwachs deckt sich mit den Tags; Lesung der Nummern: V-2 und V-3 unten | erfüllt mit Auflage |
| Reiner Test-Slice, `git diff --stat` in §7 | Diff gegen `main`: nur Testquellen von `blf-engine`, `stempel/`, Matrix, Plan, Review; `src/main` unberührt. §7 trägt den Beleg noch nicht (Closure-Notiz offen) | Sache bestätigt; Eintrag in §7 offen (Closure) |
| `make gates` grün; E2E nach `SPEC-542` Anm. 10 Nr. 7 | Kopf-Datei und Hash gleich dem Kopf. Auslöser nach Nr. 7: nein — kein Pfad unter `referenzanwendung/`, kein `tools/repo/`-Skript eines E2E-Targets im Diff (die Stempel von `referenzanwendung` liegen unter `stempel/`) | erfüllt; kein E2E nötig |
| Review durchgeführt, Report liegt vor | `2026-12-14-slice-438-review.md`, 0 HIGH, F-1 bis F-6; Nacharbeit nach dem Review in vier Commits | erfüllt |
| Doku-Update bei öffentlichem Vertrag | kein Vertrag berührt (Testquellen) | entfällt |
| Closure-Notiz, Beobachtungs-Register, Risiken §6, Paarungen | noch nicht geschrieben; Sache der Closure | offen (Closure) |

Abgrenzung §1 gewahrt: kein Fall der Reihenfolge (slice-437), kein `src/main`, keine Fälle außerhalb von `blf-engine`,
kein Mutationswerkzeug. Die Doubles-Änderungen in `EngineObjectWriterTest`, `ObjectMutationHooksTest`,
`ObjectMutationRightsOrderTest`, `RecalculationFixture` und `InMemory.kt` verschärfen allein (`requireOwnTenant`);
Rümpfe von Bestandsfällen ändern sich nicht.

## Die nach dem Review neuen Stellen, Tag gegen Wortlaut und Rumpf

| Stelle | Tag | Lesung gegen Wortlaut und Rumpf |
|---|---|---|
| `RelationRowsOfForeignTenantTest` (drei Fälle) | `SPEC-300` Nr. 5, `SPEC-441` Nr. 2 g) | Rümpfe prüfen die Wirkung (Zeile nicht gefolgt, Ziel nicht gelesen, Wurzelmenge leer); die Fälle schreiben die Form der Antwort nicht fest: `resolve` fängt den Fehler des Pfads in `failure` ab, der Rückwärtsfall fängt `BlfException`. Das KDoc nennt das Ist `EVALUATION_ERROR`. Nr. 2 g) trägt (Speicher mit Mandant, fremde Zeile). Nr. 5 siehe V-2 |
| `ObjectMutationRightsTest` „Objekt eines anderen Mandanten im Delta“ | `SPEC-388` Nr. 1 | Rumpf ruft beide Überladungen von `check` für Löschen, Ändern, Anlegen; erwartet `ScopeViolation` oder `IllegalStateException`, nie einen Guard-Aufruf (`guardChecks == 0`). Form offen, Wirkung geprüft; M4 rot. Nr. 1 siehe V-3 |
| `ObjectMutationCommandRightsTest`, fünf `checkManaged`-Fälle | `SPEC-440` Nr. 5 f), `SPEC-442` Nr. 1 | `assertManagedRejected` prüft Code, unveränderte Objekte, Relationen, Ereignisse, Aufzeichnungen und das Audit `REJECTED`; `SPEC-442` Nr. 1 b) und c) (Rollback, Audit in neuer Transaktion) trägt den Zweit-Tag. Zähler und Tresor prüft der Rumpf nicht; der Tag nennt Nr. 1 im Ganzen, Teile a) und d) liegen am Rand. Kein Befund |
| `ObjectCommandContentTest`, `RecalculationRightCheckTenantTest`, `ObjectDeletionCleanupTest` (F-4) | unverändert | Die Aufrufzahl ist entweder „mindestens ein Aufruf, alle eigen“ oder im KDoc als Ist benannt (sechs, kein Satz); Tags bleiben |

## Befunde

| ID | Klasse | Befund | Beleg |
|---|---|---|---|
| V-1 | Träger fehlt noch | Die Übergabe-Tabelle des Plans stimmt mit den Träger-Dateien überein, schließt aber F-1 nur zur Hälfte: Sie benennt, dass slice-434 keine Stelle für „Zeile oder Objekt eines anderen Mandanten aus dem Speicher“ führt (Nr. 3 ist „Vertragswidrige Eingaben der Lesesicht“, Nr. 10 „Fehler eines aufgelösten Relationspfads“) und dass kein offener Slice `RuleStands`, `RecalculationPreparation` oder `RecalculationPriority` nennt. Die Einträge selbst stehen noch in keiner Träger-Datei | `git grep RuleStands` in `docs/plan/planning/open/` nennt nur slice-429 (E2E); slice-346 führt `RecalculationRunner`, `RuleActivationWork`, nicht `RuleStands`; slice-335 nennt `RecalculationScheduler`, `RecalculationCatchup`, `InitialCalculationProof`; slice-337 nennt `ProcessStepEvaluation` |
| V-2 | Tag deckt mehr als der Fall prüft (LOW) | `SPEC-300` Nr. 5 verpflichtet den **Persistenzadapter**, keine Zeile eines anderen Mandanten zu liefern. Die drei Fälle stellen einen Speicher, der gegen Nr. 5 verstößt, und prüfen die Verteidigung der Engine („wie nicht vorhanden“, Nr. 6). Nr. 6 nennt als Antwort `RELATION_INVALID`; das Ist ist `EVALUATION_ERROR`, die Fälle lassen es offen. Der Tag Nr. 5 trägt nur den Teil „kein Zugriff liest eine Zeile eines anderen Mandanten“ als Voraussetzung | `spec/specification.md` Nr. 5 und Nr. 6 von `SPEC-300` |
| V-3 | Tag deckt mehr als der Fall prüft (LOW) | `SPEC-388` Nr. 1 lässt den Vertrag (Guard) bei abweichender Kennung in einer übergebenen Instanz `ScopeViolation` werfen. Der Fall prüft, dass die Engine das Objekt **vor** dem Guard abweist. Das steht in Nr. 1 nicht; das KDoc nennt das Ist (`IllegalStateException`), nicht den Träger der Festlegung (Regel 7 der Welle verlangt dessen Nummer) | KDoc des Falls; Träger noch nicht eingetragen (V-1) |

Befunde V-2 und V-3 sind Zusätze zu Tag und KDoc, kein Fehler des Falls: Beide Fälle prüfen Wirkung und lassen die Form
offen, die Mutationen sind rot. Sie blockieren nicht.

## Beobachtungen (keine Befunde dieses Slice)

- **`main` ist weitergezogen.** Auf `main` liegt inzwischen `3c6abe8a4` (slice-413: Testquellen der Identitätssicht und vier
  Zeilen in `spec/specification.md`); der Zweig enthält ihn nicht. Die Matrix und die Stempel im Kopf sind gegen
  `6aab53bbe` richtig. Bei der Closure führt der Planner `main` neu ein und erzeugt Matrix und Stempel danach neu
  (`AGENTS.md` §6, Beleg mit Commit auf dem Hauptzweig). Die Matrix-Zeilen der Stellen dieses Slice ändert der
  Stand nicht (die neuen Spezifikationszeilen liegen vor `SPEC-441` Nr. 1 und in den Abschnitten der Identität).
- **Gemeldeter Einmalausfall.** Der Implementer meldete, ein `make test` sei einmal an `EngineContractsTest > nach dem
  Fall haelt ein voller Puffer …` (`blf-testing`) gescheitert, der Wiederholungslauf grün. Das ist der Fall, den
  slice-414 stabilisiert; slice-414 liegt noch nicht auf `main`. Ich habe ihn nicht gefahren. Er gehört nicht zu den
  Dateien dieses Diffs (`blf-testing` unberührt).
- **Überlebende, benannt und getragen.** `RecalculationBlockAccess` 46 und `ObjectMutationRights` 135 sind „nicht
  tragend“ mit Begründung im Plan; `ObjectMutationRights` 135 hat `checkNotNull(change.after)` und die Prüfung der
  Liste dahinter, die Aussage hält gegen den Code. Die Aussage zu 46 habe ich nicht neu gefahren (Review hat sie
  nach Hauptcode geprüft).

## Auflagen für die Closure

1. **Träger eintragen (V-1):** Der Planner führt die Zeilen der Tabelle „Übergabe an den Planner“ in die Träger ein:
   eine neue Stelle in slice-434 („Zeile oder Objekt eines anderen Mandanten aus dem Speicher“, Reaktion der Engine;
   deckt `ObjectMutationRights` 148, `RelationExpressionReads` 119/124, `ReverseRelationReads` 41) und ein Punkt in
   slice-346 für den Cache-Schlüssel von `RuleStands` 41/91 (Fall „Stand des Mandanten `b` kommt nicht aus dem Cache
   von `a`“). Bis dahin gilt „Abweichung ohne Spec-Satz“ nicht als geführt (`BEO-ALL/spec-luecke-ohne-traeger`).
2. **Tag und KDoc (V-2, V-3):** `RelationRowsOfForeignTenantTest` führt `SPEC-300` Nr. 6 statt oder neben Nr. 5 (oder
   sagt im KDoc, dass Nr. 5 die Voraussetzung ist); beide Fälle nennen im KDoc den Träger der offenen Form, sobald
   Auflage 1 die Nummer vergibt. Das ist ein Kommentar- und Tag-Nachzug ohne Lauf der Fälle.
3. **Closure-Pflichten:** `main` neu einführen, Matrix und Stempel neu erzeugen, `make gates` auf dem Stand, der nach
   `main` geht; §7 mit `git diff --stat` (reiner Test-Slice), Closure-Notiz mit Lerneintrag, Beobachtungs-Register,
   Ausgang je Risiko aus §6, Haken der DoD.
4. **Klasse für die Closure:** Die Befundklasse „Träger führt den Gegenstand nicht“ (slice-334 V-2, hier F-1) ist
   in diesem Slice nach einer Runde zur Hälfte geschlossen (Benennung vorhanden, Eintrag offen); der Eintrag ist der
   zweite Schritt, nicht eine neue Runde.

## Verdikt

**Erfüllt mit Auflagen.** Die DoD ist in allen Lieferpunkten belegt: Fälle und Doubles tragen (fünf von fünf
Mutationen rot, jede im vorgesehenen Fall), kein Bestandsfall geschwächt, Umzugsbilanz ohne Befund, nur Testquellen,
Stempel und Dokumente im Diff, kein E2E-Auslöser, Gate-Nachweis am Kopf. Offen sind allein Closure-Handlungen (Träger
eintragen, Tag- und KDoc-Nachzug V-2 und V-3, `main` neu einführen mit neuer Matrix, §7 und Closure-Notiz). Es folgt
keine weitere Nachschau.

**Übergabe:** an den Planner (Auflagen 1, 3, 4); an den Implementer für Auflage 2, falls die Closure den Nachzug in
diesem Slice führt.
