# Review-Report: slice-145 (Verifikation) — 2026-12-04

> **Zitier-Form.** Dieser Report friert ein. Er zitiert Kennungen (`slice-145`, `SPEC-253`), `make <target>` und
> Baseline-Stellen als Tag + Pfad in Inline-Code; das Feld `Pfad` nennt den Stand des Laufs.

**Zählung:** HIGH 0, MEDIUM 1, LOW 3, INFO 2.

**Review-Art:** Verifikation, geprüft gegen DoD, Plan (§1 Ziel und Abgrenzung, §3 Benannt statt gebaut, §6 Risiken)
und die benannten Grenzen der Vorgänger-Slices. Der Code-Diff ist Sache des Reviewers.

**Kontext:** Gleiche Maschine, anderer Kontext (Maschine w1). Bau, Review und Verifikation sind Subagenten derselben
Maschine. Ich habe frisch in einem eigenen Wegwerf-Arbeitsbaum geprüft. `.harness/state` ist von dort kopiert, `tools`
ist der Symlink. Im Hauptbaum habe ich nichts geändert. Kein Commit, kein Push.

**Gegenstand und Stand:**
- Stand ist `origin/main` = `af14ab26`.
- Bau: `f1cb4596`, `9cd532b9`, `2f044750`, `0576bb36`. Einarbeitung: `57f07b09`, `ed4a6ea3`, Stempel `14672e13`, Plan
  `af14ab26`.
- Review: `docs/reviews/2026-12-04-slice-145.md` (`8328224e`, 0 HIGH / 7 MEDIUM / 6 LOW / 4 INFO). Die Zählung im
  Report stimmt mit seiner Findings-Tabelle überein.
- Spec: `591484ee` (SPEC-253 Nr. 2, 4 g), 8, 12; SPEC-254; SPEC-255; SPEC-256).
- Alle genannten Hashes sind Vorfahren von `origin/main` (`merge-base --is-ancestor`).

**Skill/Modell:** Verifier-Typ (Modul 11), claude-sonnet-5-5.

## Eingangs-Kontext

- `slice-145` §1 bis §3, §6 und die DoD in §2.
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) samt Akzeptanzkriterien,
  [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- SPEC-253 (Nr. 2 bis 12), SPEC-254, SPEC-255, SPEC-002, SPEC-259.
- [ADR-0002](../plan/adr/0002-code-first-objektmodell.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- Review-Report `2026-12-04-slice-145`.
- Vorgänger-Grenzen:
  - `slice-052` und `slice-071` §3/§6.
  - `slice-144` (Träger `@ExtendsType` und `DeclarationReader`).
  - `CO-008` R-44.
  - Roadmap-Zeilen `wave-003-persistenz` und `wave-004-kern`.
- `AGENTS.md` §3.1 bis §3.8 und §4.

## Belege und was gefahren wurde

| Beleg | Befund |
|---|---|
| Stand und Vorfahren | Alle Hashes liegen auf `main`. Zwischen `14672e13` und `af14ab26` ändert sich nur die Plan-Markdown-Datei. Nicht-Markdown seit `14672e13`: keine. Der Beleg-Satz „gilt, solange `blf/`, `iam/`, `referenzanwendung/` unverändert" hält. |
| `make test` | Exit 0. 40 von 42 Einheiten übernommen, Stichprobe PASS. Die Stempel von `14672e13` passen zum Baum. |
| `make architecture-check`, `architecture-fixtures`, `solid-check`, `contract-test` | Je Exit 0. architecture-check: 0 Befunde. solid-check: 0 Befunde. contract-test: 197 Fälle PASS. |
| `make docs-check-host`, `stempel-check` | Je Exit 0, 0 Befunde. |
| `make gates` | Nicht gefahren. Die Bestätigung ruht auf dem Stempel-Commit `14672e13` („nach grünem make gates") und auf meinen Einzel-Sensoren. |
| Drei Durchstiche | Nicht gefahren (Vorgabe). Der Beleg des Bauers steht allein als Satz im Plan (§3), ohne eingecheckten Lauf-Nachweis (siehe V-5). |
| Zeilen ≤120 in `src/main`, Suppression | Siehe Negativbefunde. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | **Trigger nennt Slice, der ihn nicht trägt; F-17 nicht eingearbeitet.** Die Roadmap-Zeile `wave-003-persistenz` und `CO-008` R-44 nennen `slice-145` als Träger von `schemaVersion` (`ObjectChanged.v2`). Trigger: „der Snapshot führt eine Version". Dieser Slice führt sie jetzt (`SchemaSnapshot.version`, Ableitung `sha256:`). Der Plan nimmt `schemaVersion` weder in die DoD, noch in die „Ausdrücklich NICHT"-Liste, noch in §3 „Benannt statt gebaut", noch in §6 auf. `git grep schemaVersion` im Plan: kein Treffer. Der Schreiber (`OutboxEventWriter`) setzt sie weiter nicht. Die Zeilen R-44 („`SchemaSnapshot` trägt keine Version") und die Roadmap-Zeile sind nach diesem Slice sachlich falsch. Der Review nannte das als F-17 (INFO), der Plan erwähnt es nicht. Die Zusage der Vorgänger lautet „Träger `slice-145`". Die DoD sagt dazu nichts, das ist ein Befund an der DoD und am Plan, nicht am Code. | `slice-071` §3/§6; `slice-052` §6; `CO-008` R-44; Roadmap Zeile `wave-003-persistenz`; Review F-17; `AGENTS.md` §3.7 (Zustandsfelder) | `slice-145` §1/§2/§3/§6 (kein `schemaVersion`); `CO-008` · „trägt keine Version"; `roadmap.md` · „Träger `slice-145` (Typregistratur, Version des Snapshots), Trigger: der Snapshot führt eine Version" | ja — `git grep -n schemaVersion` im Plan, in `CO-008` und in der Roadmap | Trigger nennt Slice, der ihn nicht trägt (`BEO-ALL/trigger-nennt-slice-der-ihn-nicht-traegt`) |
| V-2 | LOW | **Java-Lesart ohne Träger und strenger als die Spezifikation.** SPEC-253 Nr. 4 g) regelt das Lesen nur für „eine Kotlin-Klasse" (Name des Felds an der Stelle des Konstruktorparameters; Anzahl und Typen müssen passen). Eine Java-Klasse, die kein Record ist, kennt die Spezifikation nicht. Die Registratur weist jede solche Klasse mit zwei Feldern gleichen Typs ab (`name`/`description` als `String` ist der Normalfall). [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) nennt „Java-Typen über Annotationen". Praktisch bleiben für Java Records und Klassen mit lauter verschiedenen Feldtypen. Die Abweisung ist fail-closed, hält die Review-Probe F-2 und ist im Plan als Lesart benannt („bis der Architect sie bestätigt"). §6 führt dafür keine eigene Zeile, nur den allgemeinen Ausgang „bei Closure". Bewertung: Die Lesart ist als Sicherung vertretbar. Sie braucht aber vor der Closure eine Entscheidung (Namen über `-parameters`, Position wie bei Kotlin, oder nur Records) und einen Träger. | `SPEC-253` Nr. 2, Nr. 4 g); [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Beschreibung; `slice-145` §3 „Lesarten und Lücken" | `ClassShape.kt` · `Zuordnung der Konstruktorparameter zu den Feldern nicht eindeutig`; `slice-145` §3 · „bis der Architect sie bestätigt" | ja — `JavaClassTypes.Ambiguous`; Mutation M05/M06 rot | Spec-Lücke ohne Träger |
| V-3 | LOW | **Nachweise `E2E-030`, `E2E-035`, `E2E-037` ohne Träger; Doku im Präsens.** SPEC-255 Nr. 3 e) nennt als Nachweis E2E-030 und E2E-035, Nr. 5 nennt E2E-037. Der Plan nennt unter „Benannt" nur `E2E-037` („der Nachweis ist E2E-037") ohne Slice oder Roadmap-Zeile als Träger. E2E-030 und E2E-035 fehlen im Plan ganz. `docs/referenzanwendung/schema-werkzeuge.md` §9 schreibt im Präsens „Die Referenzanwendung zeigt im Nachweis (`E2E-030`) den Vergleich…". `git grep SnapshotComparator -- referenzanwendung` findet keinen Aufruf. Die Fälle je Operation (DoD Nr. 2) sind gebaut und rot unter Mutation. Offen ist allein der Verweis auf den Träger der E2E-Nachweise und die Zeitform der Doku. | `SPEC-255` Nr. 3 e), Nr. 5; `SPEC-085`; `slice-145` §3 „Benannt"; `docs/referenzanwendung/schema-werkzeuge.md` §9 | `slice-145` §3 · „der Nachweis ist `E2E-037`"; `schema-werkzeuge.md` · „Die Referenzanwendung zeigt im Nachweis (`E2E-030`)" | ja — `git grep` | Benannt statt gebaut ohne Träger |
| V-4 | LOW | **F-9 nur teilweise behoben.** `SchemaQueryTest` „die Operationen ändern nichts" hält jetzt `before = registry.snapshots.toList()`, vergleicht also nicht mehr dieselbe Liste mit sich. Die Registratur hält aber `List.copyOf` (unveränderlich). Eine Änderung von `listTypes`/`getType` an der Registratur kann es nicht geben. Der Fall ist ohne Produktionsmutation rot, sein Name sagt mehr, als er belegt. Die Unveränderlichkeit tragen andere Fälle (M03, M04 rot). Ich habe die Mutation nicht gefahren; das Urteil ist aus dem Code gelesen. | AGENTS.md §3.7 (Test-KDoc nennt, was der Fall belegt); Review F-9 | `SchemaQueryTest.kt` · `die Operationen ändern nichts - der Satz der Typen bleibt, auch nach Abweisungen` | ja (Lesen) | Test belegt nicht, was sein Name sagt |
| V-5 | INFO | **Durchstich-Beleg ist eine Behauptung im Plan, ohne eingecheckten Nachweis.** [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt „Exit 0 auf dem verifizierten Stand". Der Plan nennt Exit 0 auf `14672e13`. Zwischen `14672e13` und `af14ab26` ändert sich nur Markdown, also trägt der Satz formal. Ich habe die Durchstiche nicht gefahren und den Exit-Code nicht selbst gesehen. Die drei Targets sind im Verifikationsstand unbestätigt. | [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) | `slice-145` §3 · „Belege des Implementers" | nein (Docker, Vorgabe: nicht fahren) | Behauptung ohne Bestätigung |
| V-6 | INFO | **Außerhalb des Slice:** `iam/ports/open-iam-api/src/main/kotlin/…/IdentityLifecyclePort.kt` Zeile 22 hat 121 Zeichen. Die Datei steht nicht im Diff von `slice-145`, der Fund ist Bestand. Die übrigen Zeilen in `src/main` unter `blf/`, `iam/` und `referenzanwendung/` liegen bei höchstens 120. | Vorgabe des Auftrags (Zeilen ≤120) | `IdentityLifecyclePort.kt:22` | ja | Bestand außerhalb des Slice |

## Verifikation je DoD-Zeile

| DoD-Zeile | Stand | Beleg |
|---|---|---|
| 1. Typregistratur: Laden über `ServiceLoader`, Prüfung der Deklarationen, Referenzen und geschlossenen Mengen, Fehler mit Feldpfad; Fall je Fehlerart (Negative) und je Datentyp nach SPEC-254 | bestätigt | `TypeRegistry.load` und `register`. Fälle: `TypeRegistryTest`, `…InvalidTest`, `…BoundariesTest`, `TypeExtensionTest`, `TypeMarkingsTest`, `TypartefakteTest`. Je Datentyp: ein Fall „jeder Datentyp nach SPEC-254". Je Fehlerart: ein Fall je Abweisungsgrund. |
| 2. Snapshot-Ableitung und Version deterministisch, `SnapshotComparator` nach SPEC-255 Nr. 3, `SchemaQueryPort` in `blf-api` und von `blf-catalog` umgesetzt, Fall je Operation | bestätigt | `SnapshotFormTest` (zwei Läufe gleiche Bytes), `SnapshotComparatorTest`, `SchemaQueryTest` (beide Operationen, alle Fehlercodes nach SPEC-255 Nr. 5). |
| 3. `make gates` grün | bestätigt über den Stempel-Commit `14672e13`; nicht neu gefahren | Siehe Belege. |
| 4. Review durchgeführt, Report unter `docs/reviews/` | erfüllt | `docs/reviews/2026-12-04-slice-145.md`. Das Kästchen ist noch offen (Closure). |
| 5. Doku-Update | kein Fund | `SchemaQueryPort` steht schon in der Driving-Port-Liste von `docs/user/eigenen-adapter-schreiben.md`. Offen ist V-3. |
| 6. bis 9. (Closure-Notiz, Register, Risiken §6, Paarungen) | **offen** | Das ist vor der Closure erwartet. §7 steht auf „offen bis zur Closure", §6 trägt „Ausgang: bei Closure". |

## Plan-vs-Code und Abgleich mit „Benannt" / „NICHT"

- Keine DoD-Zeile sagt zu, was §1 „Ausdrücklich NICHT" oder §3 „Benannt statt gebaut" ausschließt.
- Der Code hält diese Grenzen:
  - **Mapper** (SPEC-253 Nr. 5, 9): nicht gebaut. Die KDoc von `TypeRegistry` nennt die Grenze. Träger ist die
    Roadmap-Zeile `wave-004-kern`, Trigger „Start des Slice, der die Anwendungsfälle der Objekte auf die
    Typregistratur stützt". Mit `git grep` bestätigt.
  - **Typen je IAM-Modul** (Nr. 11): nicht gebaut. Träger ist `wave-004-kern`, Trigger „Start des Slice, der
    `FrameworkLifecycle` baut". Bestätigt.
  - **Engine-Prüfung für `DECIMAL`, `DATE`, `DATETIME`, `ENUM`, `LIST`:** Träger ist der Halbsatz „aus `slice-145`
    weiter offen" in `wave-004-kern` (siehe F-7), Trigger „Start des ersten Slice mit Code in `blf-engine` oder
    `blf-rules`, der einen Wert dieser Datentypen prüft". Bestätigt. Die zweite Form (`SchemaSnapshot(typeId,
    attributes)` und Sicht `attributes`) entfällt dort. Die KDoc in `Schema.kt` nennt sie, die Registratur bildet sie
    nie.
  - **Contract-Szenarien `SchemaQueryPort`:** keine. SPEC-078 gilt Driven Ports. Siehe V-3 für den E2E-Träger.
  - **Verbot, gegen einen früheren Stand abzuweisen:** durch die API-Form gehalten, die Registratur nimmt keinen
    früheren Stand.
- Die drei Kopien `DeclarationReader` sind entfernt. `git grep` findet nur noch Plan- und Register-Prosa. Je
  Typartefakt bleibt der `ServiceLoader`-Fall, der Rest liegt in `TypartefakteTest` der Referenzanwendung.
- Das Aufnahme-Risiko aus `slice-144` („Trigger nennt Slice, der ihn nicht trägt", Zusammenführung der Kopien) ist
  erfüllt.
- Der Plan §1 nennt `@ExtendsType` und die Kennzeichnungen. Beide sind gebaut (`Types.kt`, `ClassReader.checkMarks`,
  `TypeMarkings`).

## Review F-1 bis F-17 — Ausgang

| Review-Finding | Stand |
|---|---|
| F-1 Unveränderlichkeit | behoben: `enumValues` und `attributes` kopiert bzw. unveränderlich. M01 bis M04 rot. |
| F-2 Zuordnung nach Stelle | durch Mehrdeutigkeits- und Typprüfung behoben. M05 und M06 rot. Rest: V-2 (Lesart). |
| F-3 `decimal` und `max` in der Form | behoben. M07 und M08 rot. |
| F-4 `@Extensible` je Typ | behoben (`TypartefakteTest` sammelt jede Abweichung). M09 rot. |
| F-5 Gleichheit an den Grenzen | behoben. M10 bis M14 rot. |
| F-6 `attributeId`-Form | durch Spec `591484ee` (SPEC-253 Nr. 2, Lesart und Eindeutigkeit ohne Unterschied der Schreibweise) geschlossen. Der Code folgt. M15 und M16 rot. |
| F-7 zweite Form des Snapshots | Träger ist der Halbsatz „aus `slice-145` weiter offen" in `wave-004-kern`, Trigger beobachtbar, per `git grep` bestätigt. Rest: V-1. |
| F-8 Folgefehler | behoben (`failed`-Menge). M18 rot. |
| F-9 Test vergleicht mit sich | teilweise: V-4. |
| F-10 `firstOrNull`, `LinkageError`, `LockMode` | behoben. M17 rot. Die anderen beiden laut Plan in `TypeRegistryBoundariesTest`; ich habe sie nicht selbst gefahren. |
| F-11, F-12 (Dezimaltext, Zusatzabweisungen) | durch Spec `591484ee` geschlossen (SPEC-255 Nr. 2, SPEC-254 Nr. 1, SPEC-253 Nr. 2 und Nr. 8 c). |
| F-13 KDoc „mal wiederholt" | behoben: „insgesamt höchstens [maxAttempts] Ausführungen". |
| F-14, F-15, F-16 INFO | F-16 durch Fall „die Merkmale einer Änderung decken jedes Feld" gehalten. F-14 und F-15 bleiben Annahmen. |
| F-17 `CO-008` R-44 | **nicht eingearbeitet**, siehe V-1. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Registratur: `load` und `register` (`ServiceLoader`, Provider-Fehler, Ganz-oder-gar-nicht, Sortierung nach `typeId`, kleinster Feldpfad als Ursache) | geprüft, ohne Befund. M18 bis M21 rot. Ein Provider-Ausfall könnte als Folgefehler „Ziel der Relation unbekannt" den Pfad des Providers (Klassenname) überstimmen. Ich habe das nicht sondiert; kein Fund. |
| Erweiterung nach SPEC-253 Nr. 8 und 9 (`x_`-Präfix, Pflicht, doppelt, überschreibend, ohne `@Extensible`, unbekannter Typ, `@ExtendsType`+`@ObjectType`, `@Relation` an Erweiterung; Nr. 8 d) bei jeder Registrierung) | geprüft, ohne Befund. M09, M15, M16, M19, M20 rot. |
| Kennzeichnungen (Nr. 12 d): Typen, Relationen, Elemente von `@Relation`, eigene unveränderliche Sicht, nicht im Snapshot | geprüft, ohne Befund. `TypeMarkingsTest` und `TypartefakteTest` tragen sie. |
| `SnapshotForm`: Reihenfolge, Version, Unveränderlichkeit, `decimal`/`max`, Digest nach SPEC-259 (SHA-256 über die Form ohne `version`) | geprüft, ohne Befund. M01 bis M04, M07, M08 rot. |
| `SnapshotComparator` gegen SPEC-255 Nr. 3 a) bis d): Grenzen `>`/`>=`, `<=`/`<`, fehlendes `max`, `range`/`size`/`decimal`/`enumValues`, Reihenfolge der Änderungen, Kurzschluss bei gleicher `version` | geprüft, ohne Befund. M22 bis M26 rot. |
| `SchemaQuery`: Reihenfolge `NOT_INITIALIZED` zuerst, `LockMode.SHARED`, Wiederholung, Fehlercodes | geprüft, ohne Befund. M17 rot. |
| Hard Rules §3.2 (keine Suppression im Bestand), §3.3, §3.4, §3.8 (Stempel; `make stempel-check` Exit 0, Stempel nach meinem Lauf unverändert) | ohne Befund. `git grep @Suppress|noqa|nolint` in `blf`, `iam`, `referenzanwendung`: keine Treffer. |
| AGENTS.md §4 (Sensors-Zeile nachziehen, Zahlen im Bestand) | ohne Befund. Die Zeilen von `harness/README.md` §Sensors sind generisch, der Slice ändert keinen Vertrag eines Targets. |
| Kommentare nach §3.7 in `src/main` | ohne Befund. Zwei Test-Texte stehen im Konjunktiv („die Zuordnung bliebe offen", „ein neues Feld bräuchte einen Fall"). Das ist beschreibend und kein Fund. |
| `docs-check` (SPEC-286, SPEC-294, SPEC-504) | `make docs-check-host` Exit 0, 0 Befunde. |

## Mutationen (selbst gefahren, auf `af14ab26`, je Wegwerfkopie, nach jeder Mutation zurückgesetzt)

28 Mutationen. Rot 28, überlebend 0. Alle über `make test`; im Wegwerf-Arbeitsbaum mit `git checkout -- .`
zurückgesetzt, danach Baum sauber. Das waren die zwölf geforderten Bereiche plus Zusätze.

| Nr. | Mutation | Rot unter |
|---|---|---|
| M01 | `enumValues` ohne Kopie | `SnapshotFormTest`, `TypeRegistryTest` |
| M02 | `attributes` als veränderliche Abbildung (blf-api) | `SnapshotFormTest`, `TypeRegistryTest` |
| M03 | Listen des Snapshots veränderlich | `SnapshotFormTest`, `TypeRegistryTest` |
| M04 | Liste der Registratur veränderlich | `TypeRegistryTest` |
| M05 | Java-Mehrdeutigkeitsprüfung entfernt | `TypeRegistryBoundariesTest` |
| M06 | Typvergleich Feld/Parameter entfernt | `TypeRegistryBoundariesTest` |
| M07 | `decimal` aus der Form | `SnapshotFormTest`, `SnapshotComparatorTest` |
| M08 | `max` der Relation aus der Form | `SnapshotFormTest`, `SnapshotComparatorTest` |
| M09 | `@Extensible` von `role` entfernt | `TypartefakteTest` |
| M10 | `@Size` `>` zu `>=` | `TypeRegistryBoundariesTest` |
| M11 | `@Range` `>` zu `>=` | `TypeRegistryBoundariesTest` |
| M12 | `@Decimal` scale `>` zu `>=` | `TypeRegistryBoundariesTest` |
| M13 | `{0,39}` zu `{0,38}` (`typeId`) | `TypeRegistryBoundariesTest` |
| M14 | `{0,39}` zu `{0,38}` (`attributeId`) | `TypeRegistryBoundariesTest` |
| M15 | `attributeId` mit Unterschied der Schreibweise | `TypeRegistryBoundariesTest` |
| M16 | erster statt zweiter Name im Pfad | `TypeRegistryBoundariesTest` |
| M17 | `LockMode.SHARED` zu `NONE` | `SchemaQueryTest` |
| M18 | kleinster Feldpfad zu erster Befund | `TypeRegistryInvalidTest` |
| M19 | Ganz-oder-gar-nicht (`failIfAny` entfernt) | `TypartefakteTest`, `TypeExtensionTest`, `TypeRegistryBoundariesTest` |
| M20 | Freigabe `@Extensible` ignoriert | `TypartefakteTest`, `TypeExtensionTest` |
| M21 | Sortierung nach `typeId` entfernt | `SchemaQueryTest`, `TypartefakteTest`, `TypeRegistryTest` |
| M22 | `@Size`-Mindestlänge im Vergleich `<=` zu `<` | `SnapshotComparatorTest` |
| M23 | `@Decimal` scale im Vergleich `>=` zu `>` | `SnapshotComparatorTest` |
| M24 | Relationen vor Attributen | `SnapshotComparatorTest` |
| M25 | Kurzschluss gleicher `version` ohne `isNotEmpty` | `SnapshotComparatorTest` |
| M26 | fehlendes `max` einer Relation gleich 0 | `SnapshotComparatorTest` |
| M27 | `max` unter `min`: `<` zu `<=` | `TypartefakteTest`, `TypeMarkingsTest` |
| M28 | `@Calculated` an Pflichtattribut zugelassen | `TypeRegistryInvalidTest` |

Anmerkung: M09 und M26 liefen im zweiten Durchgang, weil mein erstes Muster nicht passte (Skript-Fehler, kein Befund).
Beide sind rot. Die Mutationen der Lesart („Java-Klasse mit zwei Feldern gleichen Typs") sind M05 und M06.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 (V-1) |
| LOW | 3 (V-2, V-3, V-4) |
| INFO | 2 (V-5, V-6) |

**Finding-Klassen dieses Laufs:** Trigger nennt Slice, der ihn nicht trägt · Spec-Lücke ohne Träger · Benannt statt
gebaut ohne Träger · Test belegt nicht, was sein Name sagt · Behauptung ohne Bestätigung

## Verdikt

**Code-Konformität:** bestätigt. DoD-Liefer-Punkte 1 und 2 sind erfüllt. Jede Zeile hat einen Fall, der unter der
jeweiligen Mutation rot wird (28 von 28 rot). Alle gefahrenen Sensoren sind grün (Liste oben). Die Review-Befunde F-1
bis F-16 sind behoben oder durch die Spec `591484ee` und Roadmap-Träger mit Ausgang versehen. Ausnahmen sind F-9
(teilweise) und F-17 (offen).

**Zu klären vor der Closure (Planner):**
- **V-1 (MEDIUM):** Die Roadmap-Zeile `wave-003-persistenz` und `CO-008` R-44 nennen `slice-145` als Träger von
  `schemaVersion`, der Trigger ist mit diesem Slice eingetreten. Der Plan nimmt es nirgends auf. Vor der Closure
  braucht es einen neuen Träger bzw. Trigger. Die Zeilen sind nachzuziehen, ohne dass `AGENTS.md` §3.7 gebrochen wird
  (Zustand und Beleg, keine Chronik). `CO-008` ist ein Zeitdokument. Das Nachziehen ist ein Planner-Vorgang, kein
  Code.
- **V-2:** Für die Java-Lesart braucht es die Architect-Entscheidung samt Träger.
- **V-3:** Für E2E-030/-035/-037 braucht es eine Träger-Kennung, und `schema-werkzeuge.md` §9 ist anzupassen oder zu
  qualifizieren.
- **V-4:** Der Fall „ändern nichts" ist umzubenennen oder zu stärken.
- Die offenen DoD-Punkte 6 bis 9 (Closure-Notiz, Register, §6-Ausgänge, Paarungen) bleiben Closure-Pflicht.

**Nicht bestätigt (Grenzen des Laufs):**
- Die drei Durchstiche und ein eigener Lauf von `make gates` (V-5).
- Review-Mutationen F-10 für `firstOrNull` und `LinkageError` habe ich nicht selbst gefahren.
- Ob ein Provider-Ausfall den Ursachenpfad überstimmt, habe ich nicht sondiert.

**Übergabe an den Planner:** V-1 bis V-4 vor der Closure. V-5 ist informell: Der Bauer kann den Beleg im Plan durch
den Lauf-Nachweis (Zeitstempel/Log) ersetzen, wenn der Planner das verlangt. Der Wegwerf-Arbeitsbaum ist sauber, die
Mutationsprotokolle liegen außerhalb des Repos; beide sind entfernbar.
