# Review-Report: slice-072 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Plan und die Entscheidungen, nicht gegen den Diff (Review) und
nicht gegen den realen Bedarf (Validierung). **Rolle:** Verifier (gleiche Maschine, anderer Kontext, Modul 8 und
Modul 11). Frage: Bauen wir es richtig, gemessen an DoD, Plan und den Entscheidungen — nicht: Ist der Diff gut
(Review), nicht: Ist es das Richtige (Validierung). Nichts ist repariert; der Bericht geht an den Planner.

**Gegenstand:** `slice-072` auf `origin/main`, Stand `644324ee` (Bau `6e96c78e`, `e55f837b`, `b00edca1`;
Review-Einarbeitung `ca96ae29`, `644324ee`). Seither liegt auf `origin/main` ein weiterer Commit (`36bb5028`), der
allein Markdown ändert. Gearbeitet wurde im Wegwerf-Arbeitsbaum `open-iam-ver072`, nie im Arbeitsbaum des Repos.

**Skill:** keiner (Verifier-Rolle, `v7.0.0` · `regelwerk/modul-11-verification.md`; kein Reviewer-Skill) ·
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Vorbehalt:** gleiche Maschine, anderer Kontext (Modul 8). Alle Sensoren dieser Verifikation liefen auf der Maschine
des Implementers (anderer Kontext); `make test` und die Stempel sind unabhängig neu gerechnet, der Nachweis von
`make gates` und die Durchstiche nicht (siehe F-5).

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Plan slice-072 (§1 bis §8)
- Review-Report `2026-12-03-slice-072.md` (0 HIGH, 5 MEDIUM, 2 LOW, 2 INFO)
- `SPEC-486`, `SPEC-531`, `SPEC-301` Nr. 6 a)
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7,
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
- `git show` der fünf Commits
- [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- `AGENTS.md` (Hard Rules)

---

## Selbst gefahren (Belege nicht übernommen)

| Sensor | Ergebnis |
|---|---|
| `make test` auf `644324ee` | Exit 0; 28 von 30 Einheiten übernommen (Hash des Arbeitsbaums stimmt mit den Stempeln überein, auch die vier des Moduls `open-iam-provisioning` und der Referenzanwendung), zwei Stichproben gelaufen; Arbeitsbaum danach sauber |
| `make architecture-check` | 0 Befunde |
| `make solid-check` | 0 Befunde (133 Kotlin-Dateien) |
| `make docs-check-host` | 1208 Dateien, 0 Befunde |
| `make stempel-check` | Selbstprobe und Stempel gültig |
| `make compose-pin-check` | 11 Image-Zeilen |
| Zeilen über 120 Zeichen, `src/main` unter `iam/` und `blf/` | keine neue oder geänderte Zeile (Regel des Reviewer-Skills) |
| Suppression (`@Suppress`, `@SuppressWarnings`, `noqa`, `nolint`) im Diff der fünf Commits | 0 Treffer |
| Reste von `ProvisioningWorkPort` und `provisioningWorker {` außerhalb von Reports, Register, `done/` | keine |

**Nicht gefahren:** `make gates` (er überschriebe den gemeinsamen Nachweis `.harness/state/gates-passed.*`), die drei
Durchstich-Targets (Docker bei anderen Läufen). Der Nachweis des Arbeitsbaums der Hauptkopie nennt `0109885b`
(Vorfahr von `644324ee`, vor `ca96ae29`); der Hash des sauberen Baums auf `644324ee` (`69fae2d3…`) ist nicht der
des Nachweises (`c360517d…`) — der Nachweis deckt den geprüften Stand nicht.

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills** — der
verbindlichen Single Source of Truth. Die Spalten unten sind nur
**gespiegelt** (Bequemlichkeit beim Ausfüllen), nicht neu definiert; bei
Abweichung gilt der Skill bzw. dessen Quelle
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Beleg der Durchstiche und der Gates fehlt für den geprüften Stand. Der Slice ändert Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/`, die keine Markdown-Dateien sind (`OrderProcessor.kt`, `ProvisioningWorker.kt`, `Provisioning.kt`, `Basiskomposition.kt`, `GanzerWegTest.kt`, `KeycloakDurchstichTest.kt`, `.a-check.yml`, Tests). Weder im Plan noch in einem Commit steht ein Beleg der drei Durchstich-Targets (Rest unter F-1 in den Ergänzungen). | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), DoD Zeilen 2b und 3 | — | ja — `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` (nicht von dieser Verifikation gefahren), `make gates` auf dem Stand der Closure | Beleg zur Closure fehlt (offen, keine Verletzung vor der Closure) |
| F-2 | LOW | `runOnce` liefert 0, obwohl andere Mandanten bearbeitet sind. Scheitert ein Mandant mit `PERSISTENCE_UNAVAILABLE`, bearbeitet der Port die übrigen und wirft danach; der Worker fängt, setzt `lastFailure`, liefert 0 und beendet die Schleife über die Gruppen. `processed` der gesunden Mandanten dieses Aufrufs geht aus dem Rückgabewert verloren, und weitere Gruppen (`more`) der gesunden Mandanten folgen erst im nächsten Lauf (Rest unter F-2 in den Ergänzungen). | `SPEC-486` Nr. 1 b), Plan §6 | `ProvisioningWorker.runOnce` · `OrderProcessor.allTenants` | ja — Fall mit Ausfall eines Mandanten durch den Worker | Folge der Entscheidung nicht vollständig benannt |
| F-3 | LOW | §6 sagt „Ausgang bei Closure“ ohne Wert. Das erste Risiko („Sicherung ohne Fall“) trägt „Ausgang: bei Closure“, kein Wert (eingetreten, entfallen, weiter offen); die beiden anderen tragen „weiter offen, Träger bei Closure“ ohne benannten Träger. | DoD Zeile 8, Modul 5 §Offene Risiken | — | nein | Ausgang offen |
| F-4 | INFO | Testdateien mit Zeilen über 120 Zeichen. Die Regel des Reviewer-Skills gilt für `src/main`; die neue Datei `IamBackgroundWorkPortTest.kt` trägt fünf Zeilen über 120 Zeichen (Namen der Fälle, ein Aufruf, ein KDoc-Satz mit Zeilenumbruch mitten im Satz), geänderte Zeilen in `AuditTest`, `ProvisioningTest` und weiteren Tests ebenso (Rest unter F-4 in den Ergänzungen). | — | `IamBackgroundWorkPortTest.kt` | — | — |
| F-5 | INFO | Gleiche Maschine. Alle Sensoren dieser Verifikation liefen auf der Maschine des Implementers (anderer Kontext); `make test` und die Stempel sind unabhängig neu gerechnet, der Nachweis von `make gates` und die Durchstiche nicht. | — | — | — | — |

### Ergänzungen zu den Befunden

Der Rest der Befund-Texte, die in der Tabelle auf ein bis zwei Sätze gekürzt stehen, im Wortlaut des Laufs.

- **F-1:** `ca96ae29` ändert beide Durchstich-Tests und `Basiskomposition` nach dem Bau; ein Beleg vor `ca96ae29` deckte
  den Stand nicht, und jeder Beleg muss auf einem Vorfahr von `origin/main` liegen. Seit `644324ee` ist allein
  Markdown hinzugekommen (`36bb5028`), der Beleg darf also auf `644324ee` oder später liegen. Zusätzlich: Die
  Durchstiche fahren jetzt `ALL_TENANTS` gegen PostgreSQL und lesen die Mandanten über `TenantRegistry.list` im Bereich
  `Installation`; die Fälle belegen das nur gegen `MemoryTenantRegistry`.
- **F-2:** §6 nennt nur die Ausnahme außer `PERSISTENCE_UNAVAILABLE`, nicht diesen Weg, der die Spezifikation befolgt.
- **F-3:** Vor der Closure zulässig; der erste ist nach den Fällen dieses Laufs zu entscheiden, die beiden anderen
  brauchen einen Träger (`slice` oder Welle) mit Kennung.
- **F-4:** Das Bestandsmuster der Testdateien; kein Verstoß.

## Nachweis der Mutationen

Neun Mutationen auf dem committeten Stand, je `make test`, danach zurückgesetzt; alle neun färben rot. Die drei, die
der Review als überlebend nannte (M5, M8, M11), sind als V4, V5 und V3 wiederholt und jetzt rot.

| Nr. | Stelle | Mutation | Ergebnis |
|---|---|---|---|
| V1 | `ProvisioningWorker.runGroups` (Worker-Bereich) | `WorkScope.AllTenants` → `WorkScope.Installation` | rot, darunter `der Worker ruft PROVISIONING_ORDER mit ALL_TENANTS …` (341 Meldungen, der Aufruf scheitert überall) |
| V2 | `runTenant` (`more`-Rand) | `due.size == groupSize` → `due.size > groupSize` | rot (`bei genau einer Gruppe Fälligem …`, `Grenze - unter der Gruppe …`, `ALL_TENANTS vermischt …`) |
| V3 | `runTenant` (Mandantenzustand) | Ruhen nur für `SUSPENDED`, nicht `DELETION_PENDING` | rot (`ein gesperrter Mandant und einer in Löschung …`, `ALL_TENANTS bearbeitet jeden aktiven …`) |
| V4 | `allTenants` | Weiterwerfen anderer Fehler als `PERSISTENCE_UNAVAILABLE` entfernt | rot (`ein anderer Fehler als PERSISTENCE_UNAVAILABLE …`) |
| V5 | `allTenants` | Umhüllung von `tenants.list` mit `persistence {}` entfernt | rot (`scheitert das Lesen der Mandanten …`) |
| V6 | `allTenants` | `more = more \|\| result.more` → `more = result.more` | rot (`ALL_TENANTS vermischt … more`) |
| V7 | `runDue` | Prüfung der Arbeit entfernt | rot (`jede Arbeit eines anderen IAM-Moduls …`) |
| V8 | `OrderStateMachine.isDue` | Fälligkeitsprüfung `nextRunAt` entfernt | rot, aber allein durch `OrderStateMachineTest`; der Fall zu zwei Aufrufen bleibt grün |
| V9 | `runTenant`/`claim` | Fälligkeitsgrenze der Abfrage und `takeIf` in `claim` entfernt | rot, darunter `zwei gleichzeitige Aufrufe derselben Arbeit wirken je Auftrag einmal` |

Zu V8 und V9: Der Fall zu zwei Aufrufen hält zwei Sicherungen (Abfragegrenze, `takeIf`) in Tiefe; jede allein färbt
ihn nicht, beide zusammen schon. Das ist die Form der Sicherung, kein Mangel des Falls.

## Antworten auf die Schwerpunkte

1. **Alle fünf MEDIUM des Reviews behoben oder mit Ausgang** (Nummern „Review F-n“ sind die des Review-Reports):
   - Review F-1 (Worker ruft je Mandant): behoben — `ProvisioningWorker` ruft `PROVISIONING_ORDER` mit
     `WorkScope.AllTenants`, der Parameter `tenants` ist weg, `Basiskomposition.provisioningWorker()` und beide
     Durchstiche nehmen keine Liste mehr (V1 rot). Die Folgen stehen in §6 (siehe unten).
   - Review F-2 (eigene ungebaute Arbeit wie fremde abgewiesen): nicht behoben, aber benannt — Lücke in §6 mit Trigger
     `wave-005-iam`, `OrderProcessor.runDue` nennt die vier Arbeiten im KDoc, der Fall `jede Arbeit eines anderen
     IAM-Moduls …` schließt sie aus (`own`-Menge) und hält sie nicht als Vertrag fest; sein KDoc sagt das.
   - Review F-3 (Name `bei genau so vielen wie die Gruppe falsch`): behoben — der Fall heißt jetzt `bei genau einer
     Gruppe Fälligem ist more wahr, der nächste Aufruf bearbeitet nichts und meldet more falsch` und prüft das im
     Rumpf (V2 rot); die Abweichung von `SPEC-486` Nr. 1 steht in §6 mit Grenze und Trigger.
   - Review F-4 (`DELETION_PENDING`, Umhüllung von `tenants.list`): behoben durch Fälle (V3, V5 rot).
   - Review F-5 (zwei gleichzeitige Aufrufe): behoben durch den Fall `zwei gleichzeitige Aufrufe derselben Arbeit
     wirken je Auftrag einmal` (V9 rot; inneres Ergebnis `0`, ein Benutzer im Ziel, zwei schreibende Aufrufe).
   - Review F-6 (anderer Fehler): behoben durch Fall (V4 rot). Review F-7 (Zeilen): behoben, keine Zeile über 120 in
     `src/main` von `iam/`. Review F-8, F-9: INFO, unverändert gültig.
2. **Worker ruft `ALL_TENANTS` (`SPEC-486` Nr. 1 a)):** bestätigt im Code (`ProvisioningWorker.kt`), im Fall und unter
   V1. Die Folgen sind in §6 ehrlich benannt: `lastFailure` und Log nennen den Mandanten nicht mehr; die Ausnahme eines
   Mandanten außer `PERSISTENCE_UNAVAILABLE` endet den Aufruf; der Fall zum Fang je Mandant aus `slice-048` ist durch
   den Fall zur Ausnahme eines Aufrufs ersetzt; Grenze und Trigger stehen dort. Eine Folge fehlt — F-2 oben.
3. **Spec-Lücken `SPEC-531` Nr. 3 und Nr. 4:** nicht verdeckt. §3 („Benannt statt gebaut“) und §6 nennen die Lücke
   (eigene, ungebaute Arbeit hat keinen Zustand und keinen Code in der Spezifikation), der Fall hält sie nicht als
   Vertrag, `OrderProcessor.runDue` sagt es im KDoc. Der KDoc des Ports (`Provisioning.kt`) nennt allein die Arbeit
   eines anderen Moduls und `INSTALLATION` — das ist der Wortlaut der Spezifikation, nicht mehr.
4. **Mutationen:** neun gefahren (mindestens die geforderten vier: Worker-Scope V1, `more`-Rand V2, Mandantenzustand
   V3, Fehlerwege V4 und V5), alle rot (Tabelle oben).
5. **`.a-check.yml`:** `IamBackgroundWorkPort` steht in der bestehenden Namensliste unter `constructs` (ein Name, keine
   neue Zeile); `make architecture-check` 0 Befunde. Folgepflicht Code aus
   [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7 erfüllt.
6. **Kommentarregel (`AGENTS.md` §3.7):** Die KDoc von `ProvisioningWorker`, `OrderProcessor.runDue`,
   `IamBackgroundWork` und `IamBackgroundWorkPort` stehen im Indikativ über den Zustand; keine verworfene Alternative,
   kein „früher“. Die Fälle benennen, was sie belegen (der Name aus F-3 stimmt jetzt mit dem Rumpf überein).
7. **Zeilen ≤ 120 und Suppression:** siehe Tabelle; Hinweis zu Testdateien in F-4.

## Plan gegen Code

| Plan §3 | Befund |
|---|---|
| `open-iam-api`: `IamBackgroundWork` (15 Werte) und `IamBackgroundWorkPort`, `WorkResult` und `WorkScope` von `blf-api`, eigener `WorkResult` entfällt | wie geplant; Fall `der Port nennt die fünfzehn Arbeiten nach SPEC-531` hält Zahl und Namen |
| `OrderProcessor`: `TENANT`, `ALL_TENANTS`, gesperrter Mandant `processed` 0, unbekannt `TENANT_UNKNOWN`, `INSTALLATION` und andere Arbeit `SCHEMA_VALIDATION_FAILED`; liest über `TenantRegistry` | wie geplant; auch `DELETION_PENDING` ruht, `DELETED` gilt unter `TENANT` als unbekannt, unter `ALL_TENANTS` als übersprungen |
| `ProvisioningWorker` an `IamBackgroundWorkPort`, `ALL_TENANTS`, ohne `tenants` | wie geplant |
| `Basiskomposition`, Durchstiche | wie geplant (`provisioningWorker()` ohne Liste) |
| `.a-check.yml` | wie geplant |
| Tests, Doubles | wie geplant (`MemoryTenantRegistry`, `activeTenants`) |

Nicht im Plan, im Diff: keine. „Ausdrücklich NICHT“ (§1): keine Worker anderer Module, keine Architekturprüfung der
Bindung, `groupSize` unverändert — im Diff nichts davon gebaut. „Benannt statt gebaut“ (§3): die vier eigenen Arbeiten
und die Module `identity`, `access`, `governance` sind nicht umgesetzt, die DoD sagt sie nicht zu. Keine DoD-Zeile
sagt zu, was diese Listen ausschließen.

## DoD Zeile für Zeile

| Zeile | Stand | Beleg |
|---|---|---|
| 1. Port, Umsetzung, Fälle je Bereich, Ruhen, Fehlerweg, zwei Aufrufe, fremde Arbeit, Mutation rot | **bestätigt** | Code und Fälle gelesen; `make test` grün; V1 bis V9 rot; die Grenzen aus §6 (Rand von `more`, Fang je Mandant) tragen Fall bzw. Ausgang |
| 2a. `ProvisioningWorker` ruft allein diesen Port, `ProvisioningWorkPort` entfällt | **bestätigt** | Code, Suche ohne Rest |
| 2b. `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` grün | **nicht bestätigt** | kein Beleg im Repo (§7 offen); siehe F-1 |
| 3. `make gates` grün | **nicht bestätigt** | nicht gefahren (gemeinsamer Nachweis); Teilsensoren grün (Tabelle oben); Nachweis deckt den Stand nicht |
| 4. Review, Report unter `docs/reviews/` | **bestätigt** | `2026-12-03-slice-072.md`; die Einarbeitung (`ca96ae29`) ist hier mitgeprüft, kein zweiter Review |
| 5. Doku-Update | **offen bis Closure** | kein Dokument außerhalb von Reports, Register und `done/` nennt den alten Port; `CO-008` R-33 zieht bei Closure nach |
| 6. Closure-Notiz mit Steering-Loop-Lerneintrag | **offen bis Closure** | §7 ist „offen bis zur Closure“ |
| 7. Beobachtungs-Register | **offen bis Closure** | |
| 8. Jedes Risiko aus §6 trägt einen Ausgang | **offen bis Closure** | die drei Risiken stehen als „weiter offen, Träger bei Closure“ bzw. `wave-005-iam` |
| 9. Drei Paarungen | **offen bis Closure** | |

Gezählt: 9 Zeilen. Bestätigt: 1 und 4, dazu 2a als Hälfte von Zeile 2. Nicht bestätigt: 2b und 3 (F-1). Offen bis
Closure: 5 bis 9 (fünf Zeilen; bei Zeile 5 liegt kein Fund vor).

## Negativbefunde

Aus den Sensoren, der Suche und dem Abgleich oben; keine neue Prüfung.

| Bereich | Ergebnis |
|---|---|
| `make architecture-check`, `make solid-check` | geprüft, ohne Befund (0 Befunde je Lauf) |
| `make docs-check-host`, `make stempel-check`, `make compose-pin-check` | geprüft, ohne Befund |
| `make test` auf `644324ee` | geprüft, ohne Befund (Exit 0, 28 von 30 übernommen, zwei Stichproben grün) |
| Zeilen über 120 Zeichen in `src/main` unter `iam/` und `blf/` | geprüft, ohne Befund (keine neue oder geänderte Zeile) |
| Suppression im Diff der fünf Commits | geprüft, ohne Befund (0 Treffer) |
| Reste von `ProvisioningWorkPort` und `provisioningWorker {` | geprüft, ohne Befund (keine außerhalb von Reports, Register, `done/`) |
| Diff gegen Plan §3 und „Ausdrücklich NICHT“ (§1) | geprüft, ohne Befund (nichts im Diff außerhalb des Plans) |
| Mutationen V1 bis V9 | geprüft, ohne Befund (alle neun rot, auch die Überlebenden des Reviews M5, M8, M11) |
| Kommentarregel `AGENTS.md` §3.7 an den vier KDoc | geprüft, ohne Befund |
| `.a-check.yml` und Folgepflicht Code von [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Beleg zur Closure fehlt · Folge der Entscheidung nicht vollständig benannt ·
Ausgang offen

## Verdikt

**Merge-blockierend:** vom Lauf nicht angegeben; kein HIGH. Closure-reif ist der Slice noch nicht (unten).

Code, Fälle und Plan stimmen; die fünf MEDIUM des Reviews sind behoben (Review F-1, F-3 bis F-5) oder benannt
(Review F-2, Spec-Lücke). Closure-reif ist der Slice noch nicht: die Belege der drei Durchstich-Targets und von
`make gates` auf einem Stand ab `644324ee` fehlen, und §7 samt Ausgängen aus §6 ist offen. Kein HIGH, kein Befund an
der DoD selbst (keine Zeile sagt zu, was §1 oder „Benannt statt gebaut“ ausschließen).

**Übergabe an den Planner:** F-1 an den Implementer (Belege vor der Closure, auf `origin/main`-Vorfahr); F-2 und F-3
in die Closure-Notiz.
