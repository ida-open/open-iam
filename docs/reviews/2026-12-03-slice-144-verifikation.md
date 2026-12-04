# Review-Report: slice-144 (Verifikation) — 2026-12-03

**Review-Art:** Verifikation (Modul 11) — Code und Spec gegen DoD, Plan, `SPEC-253` Nr. 2, 3, 10 und 12, `SPEC-254`,
`SPEC-076` d) und die Entscheidungen; Frage: Bauen wir es richtig? Kein Code-Review, keine Validierung.

**Gegenstand:** slice-144 auf `origin/main` (Stand `6d1a5720`); Bau f8ce5426, fdd6f875, a0d55bea; Review-Report
`2026-12-03-slice-144` (834e0a83; 0 HIGH, 3 MEDIUM, 1 LOW, 5 INFO); Spec-Nachzug cb2b77a1 (`SPEC-253` Nr. 12, `E2E-060`)
und der Nachzug in slice-145 (984a22db); Einarbeitung deafaed3 und Stempel 6d1a5720.

**Skill:** `.claude/agents/verifier` (Modul 11) · **Maschine:** w1; Bau, Review und Verifikation sind Subagenten
derselben Maschine — gleiche Maschine, anderer Kontext · eigener Wegwerf-Worktree `../open-iam-ver144` auf `6d1a5720`,
Mutationen in einer Kopie davon unter dem Scratchpad der Sitzung, nie in `/Development/open-iam`.
**Modell:** Sonnet 5.5 (`claude-sonnet-5-5`) · **Datum:** 2026-12-03

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-144`, `SPEC-253`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code (`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
> Reviewer-Skill). Das Feld `Pfad` nennt den Stand des Laufs.

**Eingangs-Kontext:**

- Slice-Plan slice-144 (§1 bis §8); slice-145 (Träger von `@ExtendsType`, Typregistratur, Prüfung der Kennzeichnungen),
  slice-075 (Träger des Tests auf Logik im Typmodul)
- [`ADR-0002`](../plan/adr/0002-code-first-objektmodell.md),
  [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)
- `SPEC-253` Nr. 1 bis 12, `SPEC-254`, `SPEC-255` Nr. 1, `SPEC-308` Nr. 1, `SPEC-337` Nr. 1, `SPEC-338` Nr. 3,
  `SPEC-076` d)
- [`LH-FA-01`](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [`LH-FA-21`](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)
- `AGENTS.md` (§3.2, §3.7, §3.8, §4, §6) und der Reviewer-Skill (Zeile „Kotlin-Zeile über 120 Zeichen“)

**Läufe dieses Verifiers:** `make architecture-check` (0 Befunde), `make test` (Exit 0; 40 von 42 Einheiten
übernommen, Stichprobe `test-blf-model-jdk21` und `test-open-iam-access-jdk21`), `make contract-test` (111 Fälle
`PASS`), `make architecture-fixtures` (Exit 0), `make solid-check` (Exit 0), `make docs-check-host` (Exit 0),
`make stempel-check` (Exit 0). 18 Mutationen in der Kopie, je ein `make test`, Ergebnis unten. Nicht gefahren: die drei
Durchstich-Targets (Docker bei anderen), `make gates` (es überschriebe den gemeinsamen Nachweis; er liegt für `6d1a5720`
vor, siehe DoD-Tabelle).

---

## Bestätigte DoD-Zeilen (Behauptung gegen Beleg)

| DoD-Zeile | Urteil | Beleg des Verifiers |
|---|---|---|
| 1 Annotationen und `TypeModuleProvider` in `blf-api` in der Form von `SPEC-253` Nr. 12, ohne `@ExtendsType`; Ergänzungen geschlossen nach Nr. 3, Datentypen nach `SPEC-254` | bestätigt, mit V-2 | `Types.kt`: `@ObjectType(id)`, `@Attribute(id)`, `@Relation` (wiederholbar; `id`, `target`, `min` 0, `max` `RELATION_UNBOUNDED`, drei Booleans), `@Extensible`, `@Managed`, `@ParticipantRequired`, `@Required`, `@Unique`, `@Indexed`, `@Calculated`, `@Range(min: String, max: String)`, `@Size(min 0, max Int.MAX_VALUE)`, `@Decimal(precision, scale)`, `@Pseudonymized(value)` mit `PseudonymizationMode` (`DETERMINISTIC`, `TOKENIZED`); Retention `RUNTIME` je Annotation (Test, Mutation rot); Ziele Klasse bzw. Konstruktorparameter und Feld wie in der Tabelle von Nr. 12; die sieben Ergänzungen von Nr. 3 vollständig, keine weitere; `@ExtendsType` fehlt wie zugesagt; `TypeModuleProvider.types: List<Class<*>>` |
| 2 Typartefakte deklarieren Typen und Attribute nach Nr. 10 mit den Kennzeichnungen nach Nr. 12 d), hängen allein von `blf-api` ab; `architecture-check` grün, `architecture-fixtures` unverändert grün | bestätigt | Zeile für Zeile unten; die drei Build-Dateien tragen allein `api(project(":blf-api"))`; `.a-check.yml` und `tools/repo/architecture-settings.gradle.kts` unverändert; `make architecture-check` 0 Befunde, `make architecture-fixtures` Exit 0 |
| 3 `make gates` grün | bestätigt am Nachweis, nicht neu gefahren | `.harness/state/gates-passed.head` im Hauptarbeitsbaum = `6d1a5720` (Zeitstempel 23:00 UTC, nicht von diesem Lauf); der Nachweis ist ein Stolperdraht, kein Lauf-Beleg (`harness/README.md` §Sensors); die Einzelläufe oben sind eigene Läufe |
| 4 Review mit Report | bestätigt | Report 834e0a83: 0 HIGH, 3 MEDIUM (F-1 bis F-3), jedes mit Ausgang, siehe unten |
| 5 Doku-Update, falls öffentlicher Vertrag berührt | bestätigt | Vertrag der Annotationen steht in `SPEC-253` Nr. 12 (cb2b77a1); kein Target geändert, keine Zeile in `harness/README.md` §Sensors fällig; `make docs-check-host` Exit 0 |
| 6 bis 9 (Closure-Notiz, Register, Risiko-Ausgänge, Paarungen) | offen, erwartet | §7 steht auf „offen bis zur Closure“; die drei Risiken in §6 tragen „bei Closure“ statt eines Ausgangs; Häkchen der DoD offen; kein Befund vor der Closure |

### Zeile für Zeile: Typartefakte gegen `SPEC-253` Nr. 10 und Nr. 12 d)

| Typ / Relation | Soll | Ist | Gehalten durch (Mutation) |
|---|---|---|---|
| `identity` | `@Extensible`, `@ParticipantRequired`, nicht `@Managed`, keine Attribute (Klasse ohne Konstruktorfeld) | gleich | `@ParticipantRequired` entfernt: rot; `@Managed` ergänzt: rot |
| `identity_unit` | → `org_unit`, 0..1 (`SPEC-337` Nr. 1); managed, hidden | gleich | `managed` entfernt: rot; `removedWithTarget` ergänzt: rot |
| `identity_manager` | → `identity`, 0..1; managed, `removedWithTarget`, hidden | gleich | `readableViaObjectPorts = false` entfernt: rot |
| `identity_responsible` | → `identity`, 0..1 (`SPEC-338` Nr. 3); managed, `removedWithTarget`, hidden | gleich | `removedWithTarget` entfernt: rot |
| `org_unit` | `@Managed`, nicht erweiterbar, `name` Pflicht `@Size(1, 255)`, ohne `@Unique` | gleich | `@Managed` entfernt: rot |
| `org_unit_parent` | → `org_unit`, 0..1; managed, hidden | gleich | `managed` entfernt: rot |
| `role` | `@Extensible`, `@Managed`; acht Attribute: `name` `@Unique` `@Size(1, 255)`, `description` `@Size(1, 1024)`, `permissions`, `owners`, `approvalRequired`, `approvalStages` `@Size(1, 3)`, `identityKinds`, `maxAssignmentDays` nullbar | gleich; die Untergrenze trägt der Typ nicht (kein `@Range`) | `@Managed` entfernt: rot; `maxAssignmentDays` `Long` zu `Int`: rot; `permissions` `List<String>` zu `List<Long>`: rot |
| `role_assignment` | → `identity`, `min` 0, ohne Obergrenze; managed, hidden | gleich | `hidden` entfernt: rot |
| `access_offer` | `@Extensible`, `@Managed`; neun Attribute nach f), `relationTypeId` `@Unique`, keine Relation | gleich | `@Extensible` entfernt: rot |
| `account` | `@Extensible`, `@Managed`; sechs Attribute, `state` `AccountState` (`ACTIVE`, `DISABLED`) Pflicht, `activationPending` und `stableId` nullbar, `serviceAccount` Pflicht | gleich | `@Managed` entfernt: rot |
| `account_of` | → `identity`, 1..1; managed, nicht hidden | gleich | `managed` entfernt: rot |

Die Zuordnung je Typ nach Nr. 12 d) stimmt in allen vier Listen: `@Managed` an vier Typen, `@ParticipantRequired` allein
an `identity`, `managed = true` an sechs Relationen, `removedWithTarget = true` an zwei,
`readableViaObjectPorts = false` an fünf; `account_of` ist nicht verborgen, `role_assignment` nicht `removedWithTarget`.

### Mutationen (18 nachgefahren, alle rot)

`removedWithTarget` von `identity_responsible` entfernt · `@Managed` von `role` entfernt · `managed` von
`identity_unit` entfernt · `readableViaObjectPorts = false` von `role_assignment` entfernt · `managed` von `account_of`
entfernt · `@ParticipantRequired` von `identity` entfernt · `@Managed` an `identity` ergänzt · `@Pseudonymized(value)`
zu `mode` (rot durch Übersetzungsfehler im Test) · `@Extensible` von `access_offer` entfernt · `removedWithTarget` an
`identity_unit` ergänzt · `maxAssignmentDays` `Long` zu `Int` · `permissions` zu `List<Long>` (F-3) · Voreinstellung
von `readableViaObjectPorts` auf `false` · `@Managed` von `org_unit` entfernt · `managed` von `org_unit_parent`
entfernt · `readableViaObjectPorts` von `identity_manager` entfernt · `@Range` zu `Long` (rot durch Übersetzungsfehler)
· `@Managed` von `account` entfernt. Die vom Bau als „nicht einzeln gesehen“ genannten (`removedWithTarget` an
`identity_responsible`, `@Managed` an `role`, `managed` und `hidden` der anderen Relationen) sind darunter und je rot.

### Review-Funde F-1 bis F-9

| Fund | Stand | Beleg |
|---|---|---|
| F-1 Kennzeichnungen ohne Form | behoben | `SPEC-253` Nr. 12 d) trägt Form, Zuordnung und Prüfort (cb2b77a1); Annotationen und Setzung im Code, je Typ und Relation gehalten (Tabelle oben); die Lücke steht nicht mehr in §3 |
| F-2 `@ExtendsType` ohne Träger | Ausgang vorhanden | slice-145 nennt `@ExtendsType` in Ziel, Tabelle (`blf-api`, Zeile „update“) und §3; `git grep` findet es dort, in keinem anderen offenen Slice; §1 von slice-144 und DoD Zeile 1 schließen es aus |
| F-3 Elementtyp einer Liste nicht gehalten | behoben | `DeclarationReader.typeName` führt `List<String>`; Mutation `List<Long>` rot |
| F-4 `@Pseudonymized` `mode` | behoben | Element heißt `value` (`SPEC-253` Nr. 12 c)); Test liest `.value`, Mutation rot; kein Java-Fall, siehe V-4 |
| F-5 vier Setzungen als API | behoben | `@Range` mit `String`, Spec Nr. 12 a) und b); §3 führt die öffentliche API nach [`LH-FA-21`](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) mit den Voreinstellungen; Rest V-2 |
| F-6 `Class<*>` statt `KClass` | akzeptiert (INFO) | §3 nennt die Lesart; `make architecture-check` 0 Befunde |
| F-7 Pflicht am Verhalten gelesen | akzeptiert (INFO) | unverändert; ein Wegfall der Compiler-Prüfung machte den Test rot, nicht still grün |
| F-8 Leser: Literal, KDoc | behoben | Leser nutzt `RELATION_UNBOUNDED`; KDoc nennt nur Java-Reflection; Grenze der drei Kopien in §3 und §6, Rest V-3 |
| F-9 Untergrenze `maxAssignmentDays` | behoben | KDoc nennt die Prüfung durch den Anwendungsfall; §3 benennt die Lesart |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Der Durchstich-Beleg liegt nur als Behauptung im Auftrag vor („Exit 0 auf d02aeccb und 5377c606“): Beide Commits sind keine Vorfahren von `origin/main` (Rebase), kein Log nennt einen Commit, und die einzigen auffindbaren Logs der drei Targets (`durchstich*.log` im Scratchpad der Sitzung, 22:01 bis 22:02 UTC) liegen vor dem Commit 5377c606 (22:37 UTC). Nicht-Markdown zwischen 5377c606 und deafaed3 sowie zwischen d02aeccb und 6d1a5720: keine Datei, die Behauptung deckte also den Stand, wäre sie belegt; sie ist es nicht. | [`ADR-0071`](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `AGENTS.md` §6 (Beleg mit Commit, Vorgänger auf dem Hauptzweig) | `.claude/agents/verifier.md` · „bestätigt die Verifikation den Beleg der drei Durchstich-Targets“; Scratchpad · `durchstich.log`, `durchstich-keycloak.log`, `durchstich-ganzer-weg.log` | nein — ein Lauf der drei Targets auf dem Stand der Closure (Docker) | Durchstich-Beleg ohne Commit und vor späteren Nicht-Markdown-Änderungen |
| V-2 | LOW | `SPEC-253` Nr. 12 nennt für `managed`, `removedWithTarget` und `readableViaObjectPorts` keine Voreinstellung („je `Boolean`“) und sagt „ein Element ohne Voreinstellung ist Pflicht“; `Types.kt` setzt `false`, `false`, `true`, und §3 führt sie als öffentliche API, nicht als Lesart oder Lücke. Wörtlich wäre jedes der drei Elemente an jeder `@Relation` Pflicht. | `SPEC-253` Nr. 12 (Tabelle, Einleitung); [`LH-FA-21`](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) | `spec/specification.md` · „`managed`, `removedWithTarget`, `readableViaObjectPorts` (je `Boolean`)“; `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Types.kt` · „val readableViaObjectPorts: Boolean = true“ | ja — Test der Voreinstellung hält sie (Mutation rot), die Spec sagt sie nicht | Voreinstellung der Annotation in der Spezifikation nicht genannt |
| V-3 | LOW | Der Auflösungs-Trigger der drei Kopien von `DeclarationReader` („Trigger der Zusammenführung ist `slice-145`“, §3 und §6) hat in slice-145 keinen Träger: Weder Ziel noch Tabelle noch §3 nennen den Leser oder dass die Tests der Typartefakte sich auf die Registratur stützen; dessen Ziel prüft die Registratur gegen die Typartefakte, die umgekehrte Richtung steht nicht da. | `AGENTS.md` §3.7 (Rang-Zeiger, auflösbares Feld); Plan slice-144 §6 | Plan slice-144 §6 · „Trigger der Zusammenführung ist `slice-145`“; Plan slice-145 · Ziel und Tabelle ohne „DeclarationReader“ | ja — `git grep DeclarationReader` über `docs/plan/planning` | Trigger nennt einen Slice, der ihn nicht trägt |
| V-4 | INFO | Zwei Test-Zeilen sind länger als 120 Zeichen (`AccessTypesTest` Zeile 18: 126; `IdentityTypesTest` Zeile 30: 129); die Regel gilt für `src/main`, kein Verstoß. Ein Fall in Java-Form für `@Pseudonymized(DETERMINISTIC)` fehlt (nur Kotlin-Probe), die Kurzform in Java bleibt ungeprüft. | Reviewer-Skill (Zeile „Kotlin-Zeile über 120 Zeichen“) | `iam/types/open-iam-access-types/src/test/kotlin/io/github/pt9912/openiam/iam/types/access/AccessTypesTest.kt` · Zeile 18 | ja — Zeilenlänge | Zeile über der Grenze außerhalb von `src/main` |
| V-5 | INFO | Der Gate-Nachweis (`gates-passed.head`) trägt den Zeitstempel 23:00 UTC und stammt nicht aus diesem Lauf; er belegt den HEAD, nicht welche Gates liefen. | `harness/README.md` §Sensors (Hook als Stolperdraht) | `.harness/state/gates-passed.head` · `6d1a5720` | nein | Nachweis ohne Lauf-Beleg |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Annotationen gegen `SPEC-253` Nr. 2, 3, 12 | geprüft, ohne Befund außer V-2: Namen, Ziele, Elemente, Voreinstellungen von `@Size` (0, `Int.MAX_VALUE`) und `@Relation` (`min` 0, `max` `RELATION_UNBOUNDED`) wie in der Tabelle; `@Range` mit `String`, `@Decimal` ohne Voreinstellung, `@Pseudonymized(value)`; `@Repeatable` an `@Relation` |
| Geschlossene Menge der Ergänzungen | geprüft, ohne Befund: `@Range`, `@Size`, `@Decimal`, `@Unique`, `@Indexed`, `@Calculated`, `@Pseudonymized` — keine weitere; Verwendung in den Typartefakten nach `SPEC-254` Nr. 1 zulässig (`@Unique` an `TEXT`, `@Size` an `TEXT` und `LIST`) |
| Datentypen nach `SPEC-254` | geprüft, ohne Befund: `String`, `Long` (nullbar), `Boolean`, `List<String>`, `enum class` |
| Logik im Typmodul, `SPEC-076` d), `SPEC-253` Nr. 1 b) | geprüft, ohne Befund: in `src/main` der drei Typartefakte keine Methode mit Rumpf, kein `init`, kein Getter mit Rumpf; Importe allein aus `blf.api`; Provider mit Property und Initialisierer; der Leser mit Reflection liegt unter `src/test`; Träger des Tests auf Logik ist slice-075 (nicht zugesagt) |
| Provider und `ServiceLoader` | geprüft, ohne Befund: je Artefakt ein Eintrag unter `META-INF/services`, der den Provider nennt; Tests lesen ihn über `ServiceLoader` |
| „Ausdrücklich NICHT“ und „Benannt statt gebaut“ | geprüft, ohne Befund: keine DoD-Zeile sagt `@ExtendsType`, Laden und Prüfen der Typen, Snapshot, Prüfung der Kennzeichnungen an fremden Typen, den Test auf Logik (slice-075) oder die Schemaableitung zu; die Untergrenze von `maxAssignmentDays` und `maxAccessDays` trägt der Typ nicht, wie §3 sagt |
| Grenzen der Vorgänger-Slices | geprüft, ohne Befund: der Satz der a-check-Beispiele und die Allowlists sind unverändert; kein Vorgänger sagt Typartefakte mit Inhalt zu |
| Grenze der drei Kopien des Lesers | geprüft: in §3 (Grenze bis slice-145) und §6 (Risiko mit Trigger) benannt; die Kopien sind in Wortlaut gleich (`diff` ohne Paketzeile leer); Rest V-3 |
| Zeilen ≤ 120 in `src/main`, Suppression (`AGENTS.md` §3.2) | geprüft, ohne Befund: keine Zeile über 120 in `Types.kt` und den sechs Quelldateien der Typartefakte, kein `@Suppress`; `make solid-check` Exit 0 |
| Kommentare (`AGENTS.md` §3.7) | geprüft, ohne Befund: KDoc nennen Spezifikationsstelle und Zustand, keinen Konjunktiv über verworfene Alternativen |
| `stempel/` (`AGENTS.md` §3.8, [`ADR-0070`](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)) | geprüft, ohne Befund: `make test` übernimmt 40 von 42 Einheiten, `make stempel-check` Exit 0; der Lauf in der Kopie schrieb keinen Stempel in den Arbeitsbaum |
| Belegstand | geprüft: 6d1a5720 ist Vorfahr von `origin/main` (gleich ihm); f8ce5426 bis deafaed3 liegen davor; Nicht-Markdown zwischen 5377c606 und deafaed3 und zwischen d02aeccb und 6d1a5720: keine Datei (nur `roadmap`, die Pläne von slice-153 und der Welle sowie `spec/specification.md`); Rest V-1 |
| `AGENTS.md` §4 (Zahlen aus dem Bestand) | geprüft, ohne Befund: keine Target-Zeile und keine Sensor-Beschreibung geändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Durchstich-Beleg ohne Commit und vor späteren Nicht-Markdown-Änderungen ·
Voreinstellung der Annotation in der Spezifikation nicht genannt · Trigger nennt einen Slice, der ihn nicht trägt ·
Zeile über der Grenze außerhalb von `src/main` · Nachweis ohne Lauf-Beleg

## Verdikt

**Merge-blockierend:** nein für den Stand auf `main`; Annotationen, Typartefakte und Kennzeichnungen halten gegen DoD,
Plan und `SPEC-253` Nr. 2, 3, 10 und 12, alle 18 Mutationen sind rot. V-1 blockiert die **Closure**: Der Beleg der drei
Durchstich-Targets mit Exit 0 braucht einen Lauf mit genanntem Commit auf dem Stand der Closure (oder einen Beleg auf
dem Vorgänger mit der leeren Dateiliste oben). V-2 ist ein Nachzug an der Spezifikation (Voreinstellungen nennen oder
die Elemente zu Pflicht machen), V-3 ein Nachzug an slice-145 oder an §6; V-4 und V-5 sind INFO.

**Übergabe:** Findings gehen an den Planner (V-2: Spezifikation; V-3: Plan von slice-145; V-1: Beleg), die
Finding-Klassen in die Slice-Closure §7. Diese Verifikation ersetzt weder Review noch Validierung.
