# Verifikation slice-051: Provisionierung schreibt ihr Audit — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
die Zusagen von `SPEC-123` (Ergebnis-Audit a) bis e1) und g)), `SPEC-139`, `SPEC-450` (`sameGrant`), `SPEC-451` Nr. 3
und Nr. 6, `SPEC-225` Nr. 3 b) und `SPEC-382` Nr. 4 mit
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), nach dem
[Review](2026-12-03-slice-051.md) (F-1 bis F-8) und den Nachzügen `3f976afa`, `e580a332`, `bbdd4da6`, `74fb23a2`.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-051 open-iam-w3, das Review hat w2
geschrieben. Keine Aussage des Plans oder des Reviews ist ohne eigenen Lauf oder eigenes Lesen übernommen; was ich nicht
selbst gefahren habe, steht unter „Nicht eigen gefahren“. Arbeitsbaum `/Development/open-iam-ver051` (detached), die
Mutationen liefen in einem `git clone` davon.

**Stand:** `16257270` auf `origin/main` (enthält `74fb23a2`, den letzten Commit des Slice, als Vorgänger). Bis zum Ende
dieses Laufs kamen auf `origin/main` allein Dateien unter `docs/` und `spec/` hinzu (`git diff --name-only`, keine
Datei außerhalb); der geprüfte Code ist unverändert. Der Arbeitsbaum war nach allen Läufen sauber, `docker ps -a` vor
und nach den Läufen leer.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Der Code hält, was die DoD zusagt. Zwei MEDIUM-Befunde liegen an den Trägern der Plan-Aussagen, nicht am
Code: Der Träger der benannten Grenzen (Roadmap-Zeile `wave-005-iam`) nennt sie nicht (V-1), und für den reviewten
Commit der Spezifikation (DoD Zeile 3) liegt kein Review-Beleg vor (V-2). Sechzehn von sechzehn Mutationen, die ich
für die Zusagen gefahren habe, sind rot; drei weitere überleben (eine äquivalente, zwei Lücken ohne Fall, V-4 und V-5).
`make gates` und die drei Durchstiche Exit 0. Offen sind Closure und die Nachzüge durch den Planner.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 2 | 2 | 4 |

## Befunde

- **V-1 MEDIUM — Der Träger der benannten Grenzen nennt sie nicht.** Plan §3 „Benannt statt gebaut“ und §6 führen als
  Grenzen mit Träger „Roadmap-Zeile `wave-005-iam`“: `SOURCE_OBJECT_DELETED`/`TARGET_REMOVED` beim Verwerfen, die
  Atomarität bei Quarantäne und Verwerfen nur gegen das Double, `GanzerWegTest` gegen PostgreSQL allein `VERIFIED`; §1
  legt dort auch die Umsetzung von `ACCOUNT_MISSING` ohne Identität ab. In `docs/plan/planning/in-progress/roadmap.md`
  steht die Zeile von `wave-005-iam` (Zeile 37), und kein Treffer für `SOURCE_OBJECT_DELETED`, `TARGET_REMOVED`,
  `ACCOUNT_MISSING` oder `slice-051` außerhalb der Reihenfolge-Zeilen der Drift-Tabelle (`grep` über die ganze
  Roadmap). Die Grenzen sind benannt, ihr Träger ist es nicht; wer `wave-005-iam` baut, liest sie dort nicht.
  Der Ausgang „bei Closure“ ist offen; die Zeile gehört vor der Closure nachgezogen, wie bei `slice-083` für
  `wave-006-adapter` (Commit `16257270`).
- **V-2 MEDIUM — DoD Zeile 3 sagt „reviewter Commit“, ein Review des Spec-Commits liegt nicht vor.** Der Commit
  `fbe6ea33` ist eigen (7 Einfügungen, 2 Löschungen, allein `spec/specification.md`), nennt
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) und
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), keine Struktur-Kennung,
  und liegt auf `origin/main`. Der Inhalt hält die Zusage (siehe Tabelle, Zeile 3). Ein
  Review-Bericht dazu fehlt: `docs/reviews/2026-12-03-slice-051.md` prüft `7a432a28~1` bis `f228711c` und nennt
  `fbe6ea33` nicht; `grep` nach `fbe6ea33` in `docs/reviews/` findet nichts. „Reviewt“ ist damit allein durch meinen
  Lesevorgang belegt, nicht durch die Review-Rolle. Entweder der Planner nimmt das Review des Commits in die Closure auf
  (Review-Lauf oder Vermerk) oder er schneidet die Zeile auf „eigener Commit an `spec/`“.
- **V-3 LOW — `Revocations`: zwei KDoc-Blöcke hintereinander, der des Objekts hängt am falschen Element.** Vor
  `internal typealias GrantEquality` stehen zwei Blöcke („Zielvorgabe allein der Entzüge …“ und „Maß zweier
  Zuordnungen“); `internal object Revocations` trägt keinen. „Sie nennt jedes Feld einzeln“ und „vergleicht sie allein
  über `same`“ beziehen sich auf ein Objekt, dem der Text nicht anhängt; Dokumentationswerkzeuge verwerfen den ersten
  Block. Kein Gate liest das (`make gates` grün).
- **V-4 LOW — Die Menge nach `SPEC-139` hat Fälle für drei Codes der dauerhaften Fehler; ein Eintrag weniger bleibt
  grün.** Fälle: `PRIVILEGE_EXCEEDED`, `TARGET_DEFINITION_MISSING`, `OPERATION_REJECTED` (ohne Code und mit Antworttext)
  und die drei Quarantäne-Codes. Mutation V16 (`SCOPE_VIOLATION` aus `PERMANENT`) und V17 (`INSUFFICIENT_RIGHTS`
  daraus) bleiben grün (Exit 0): Der Code würde im unveränderlichen Ereignis als `OPERATION_REJECTED` stehen. Dasselbe
  gilt nach Lesen der Menge für `CREDENTIALS_INVALID`, `OPERATION_UNSUPPORTED`, `TRANSPORT_NOT_SECURED`,
  `MAPPING_VIOLATION` und `BINDING_VIOLATION` (nicht gefahren). Der Plan nennt `SCOPE_VIOLATION` nicht als Grenze; das
  Review führt es als F-7 (INFO), das Risiko `BEO-ALL/tragende-stelle-ohne-fall` in §6 deckt die Klasse. Die Mengenprobe
  (Antworttext) ist belegt, die Vollständigkeit der Menge nicht.
- **V-5 INFO — Der Wächter `current.state != next.state` ist ohne Fall; die Mutation ist äquivalent.** Mutation V14
  (`if (true) event(`) bleibt grün: Kein Weg schreibt einen Auftrag von `VERIFIED`, `QUARANTINED` oder `DISCARDED` auf
  denselben Zustand (alle Schreibwege gehen durch `OrderWriter`, und die manuelle Entscheidung ist nicht gebaut). Der
  Wächter trägt, sobald `wave-005-iam` die Wiederaufnahme baut; ein Fall dafür gehört dann dazu.
- **V-6 INFO — Die Spalte „Rot“ der Mutationstabelle stammt vom Stand der ersten Läufe.** Eigene Zahlen (eindeutige
  Fälle, beide JDKs): Handelnder `system` / `bootstrap` 11 (Tabelle M5: 8), Quarantäne immer `QUARANTINED` 4 (M2: 1),
  `reasonCode` aus `lastErrorCode` 10 (M6: 1). Das Verhalten (rot) stimmt in jeder gefahrenen Zeile; spätere Fälle
  (`OPERATION_REJECTED`, Menge) machen mehr Fälle rot. Keine Zusage hängt an der Zahl.
- **V-7 INFO — `make gates` fuhr die Tests großenteils nicht.** 66 s, 28 von 30 stempelbaren Einheiten übernommen
  ([ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md)), Stichprobe `test-blf-process-jdk25` und
  `test-blf-rules-jdk21`; die Tests der Provisionierung liefen in den Mutationsläufen (Basis `gradle.sh test`: 43 s,
  27 von 30 übernommen).
- **V-8 INFO — `make gates` kennt keine Ausnahme, die der Slice neu setzt.** `tools/repo/solid/ausnahmen.txt` und
  `.d-check.yml` sind im Bereich `7a432a28~1` bis `HEAD` unverändert; `solid-check` meldet 7 Befunde, 0 `FAIL`; kein
  `@Suppress`, kein `@SuppressWarnings` in den berührten Modulen; Stempel unter `stempel/` entstanden im Lauf
  (`74fb23a2`), nach meinem `make gates` ist der Arbeitsbaum sauber (kein Stempel geändert).

## DoD Zeile für Zeile

Kästchen setze ich nicht.

| Zeile | Zusage | Beleg (gelesen oder gefahren) | bestätigt |
|---|---|---|---|
| 1 | Jeder Ausgang (`VERIFIED`, `PERMANENT_FAILURE`, `QUARANTINED`, Verwerfen als überholt) schreibt atomar genau ein Ereignis nach `SPEC-123`, ohne Zugangsdaten, Attributwerte, Zielantworttexte; Fall je Ausgang rot unter Mutation; der ganze Weg erreicht allein `VERIFIED`, `make durchstich-ganzer-weg` prüft die Ereignisse von Zuweisung und Entzug | `OrderWriter.write`: Compare-and-Set, `alongside()`, dann `audit.append` über denselben `tx`, nur bei Zustandswechsel nach `VERIFIED`/`QUARANTINED`/`DISCARDED`; Ereignis: `PROVISIONING_RESULT` (`VERIFIED`/`QUARANTINED`/`PERMANENT_FAILURE` nach `reasonCode` aus der Menge, sonst `OPERATION_REJECTED`) bzw. `PROVISIONING_DECISION` mit `DISCARDED`/`SUPERSEDED`; Handelnder `system` / `provisioning-worker`; `lastErrorCode` nirgends im Ereignis; `governance` leer; Fälle `AuditTest` (19) vergleichen das ganze Ereignis; `GanzerWegTest.provisioningResults` (ein Ereignis je Auftrag, allein `VERIFIED`, Kette nachgerechnet); V1 bis V6, V10, V13, V15, D1 rot; Läufe unten | ja |
| 2 | `verification.assignments` führt allein Zuordnungen der Positivliste (`SPEC-451` Nr. 3); Fall mit Rolle außerhalb im Ziel; die Vergleichsregeln des Ziels (`SPEC-452` Nr. 2 e)) entscheiden, nicht die Gleichheit, auch vor dem Aufruf | `OrderProcessor.inPositiveList` über `ProvisioningTarget.sameGrant` (Voreinstellung `a == b`, `KeycloakTarget` nach `UserGrants.sameGrant`); beide Stellen (`forbidden`, `Verification`) rufen sie; keine verbliebene Gleichheit von `TargetGrant` im Modul (`grep`); Fälle: Rolle `fremd`, `VIEWER` gegen `viewer` vor und nach dem Aufruf, Voreinstellung, `KeycloakTargetVergleichTest` (3); V7, V8, V9, V18 rot | ja |
| 3 | `SPEC-123` g) nennt, was `ACCOUNT_MISSING` für ein Quellobjekt ohne Identität trägt; eigener, reviewter Commit an `spec/` | `SPEC-123` g): „`identityId` ist seine Identität und fehlt, wenn das Konto zu einem Quellobjekt ohne Identität gehört (`accountRef` nennt es dann allein)“; Commit `fbe6ea33`, eigen, allein `spec/specification.md`, Vorgänger von `HEAD`; Umsetzung im Code bleibt bei `wave-005-iam` (§1 „Ausdrücklich NICHT“) | Text ja; „reviewt“ nicht belegt (V-2) |
| 4 | `make gates` grün | Exit 0, 66 s | ja |
| 5 bis 10 | Review, Doku, Closure, Register, Risiken, Paarungen | Review liegt (`2026-12-03-slice-051.md`, F-1 bis F-8 im Plan nachgezogen: F-1 durch Zeile 3, F-2 durch V11/V12, F-3 durch V10, F-4/F-5 im Text); `harness/README.md` §Sensors nennt die Ereignisse der Aufträge ohne Zahl; Closure-Notiz, Register und Ausgänge offen („bei Closure“) | Review ja, übrige offen |

## Gegen die Aufträge

| Punkt | Ergebnis |
|---|---|
| `OrderWriter` einziger Schreibweg | `grep ORDER_TABLE` und `records.update|insert` in `src/main`: `update` auf der Auftragstabelle allein in `OrderWriter.write`; sonst `insert` (neuer Auftrag, kein Übergang), `get`, `find`; kein `OrderStore`; die Tabelle nennen außerhalb des Moduls allein Tests der Referenzanwendung (Lesen, Anlegen) |
| Ereignis in derselben Transaktion, letzter Schritt | `OrderWriter.write`: nach `alongside()`; Fälle „Anfügen scheitert bei `VERIFIED`“ (Auftrag offen, kein Konto) und „bei Quarantäne“ (Ausnahme verlässt `runDue`); M9 des Plans (Ausnahme verschlucken) nicht gefahren, V6 (kein Compare-and-Set-Wächter) rot |
| Wechsel nach `VERIFIED`, `QUARANTINED`, `DISCARDED` | je ein Fall; Verwerfen auf drei Wegen (Änderung, nach dem Lesen, Übernahme), V3 rot mit drei Fällen |
| Handelnder, `lastErrorCode` | V4 (`bootstrap`) 11 rot, V5 (`lastErrorCode` als `reasonCode`) 10 rot |
| `reasonCode` aus der Menge, `PERMANENT` ohne Code → `OPERATION_REJECTED` | Fälle ohne Code, Antworttext, `TARGET_DEFINITION_MISSING`; V10 (Prüfung entfernt) 2 rot, V15 1 rot; Lücke V-4 |
| Nachweis und Entzüge über `sameGrant` | `Revocations.goal` und `outstanding` nehmen `same` als Parameter, `OrderProcessor` reicht `binding.target::sameGrant` (Zeilen 193, 213, 275); V11 1 rot (`VIEWER` neben verbotener Zuordnung), V12 2 rot (`RevocationsTest`, `RejectedRevocationsTest`) |
| `AuditWriter` Pflichtparameter | `DesiredStateRecorder(…, clock, audit, ids = …)` und `OrderProcessor(…, clock, audit, …)` ohne Voreinstellung; `Basiskomposition` übergibt `audit` an beide; jeder andere Aufrufer kompiliert allein mit Angabe (Gradle grün) |
| Grenzen mit Trägern | Alle vier benannt (§3, §6), Träger fehlt in der Roadmap (V-1); `SCOPE_VIOLATION` ohne eigenen Fall: V16 grün (V-4) |
| Plan gegen Code | Dateien der Tabelle §3 stimmen mit dem Diff überein (32 Dateien, Code, Tests, Stempel, `harness/README.md`, Slice); `spec/`, Lastenheft, ADRs im Slice unberührt; „Ausdrücklich NICHT“ (manuelle Entscheidung, `ACCOUNT_MISSING` im Code, Hash-Form) nicht gebaut |
| Kommentare, `@Suppress`, Zeilenlänge | KDoc von `OrderWriter`, `OrderProcessor`, `DesiredStateRecorder`, `ProvisioningTarget.sameGrant`, `UserGrants.sameGrant`, `AuditTest` im Indikativ, ohne verworfene Alternative (`AGENTS.md` §3.7); Ausnahme V-3 (Struktur, nicht Zeitform); kein `@Suppress`; Markdown ≤ 120 Zeichen außerhalb von Tabellenzeilen im Slice, im Review und in `harness/README.md` (`awk`); `make docs-check` in `make gates` grün |

## Mutationen

Eigene Wegwerfkopie (`git clone` des Arbeitsbaums, `git checkout --detach 16257270`, je Lauf `git checkout -- .`),
je `bash tools/repo/gradle.sh test` (beide JDKs); Basis Exit 0. Rot heißt Gradle-Exit 1, null `e:`-Zeilen. „Fälle“
zählt eindeutige rote Fälle, beide JDKs zusammen.

| # | Mutation (Stelle) | rot? | Fälle | Plan |
|---|---|---|---|---|
| V1 | `OrderWriter`: `VERIFIED` schreibt kein Ereignis | ja | 2 | M1 |
| V2 | Ausgang einer Quarantäne immer `QUARANTINED` | ja | 4 | M2 |
| V3 | `DISCARDED` schreibt kein Ereignis | ja | 3 | M4 |
| V4 | Handelnder `system` / `bootstrap` | ja | 11 | M5 |
| V5 | `reasonCode` des Ereignisses ist `lastErrorCode` | ja | 10 | M6 |
| V6 | `write` ohne Wächter des Compare-and-Set (`alongside` und Ereignis auch bei Fehlschlag) | ja | 5 | M8 |
| V7 | `Verification.assignments` ungefiltert | ja | 1 | M13 |
| V8 | `inPositiveList` nach Gleichheit von `TargetGrant` | ja | 1 | M14, M15 |
| V9 | `UserGrants.sameGrant` nach Gleichheit | ja | 1 | M16 |
| V10 | `reasonCode` ohne Prüfung gegen die Menge | ja | 2 | M26 |
| V11 | `Revocations.goal`: Gleichheit statt `same` | ja | 1 | M23 |
| V12 | `Revocations.outstanding`: Gleichheit statt `same` | ja | 2 | M24 |
| V13 | Verwerfen in der Änderung ohne `correlationId` der Änderung | ja | 1 | M12 |
| V15 | `TARGET_DEFINITION_MISSING` fehlt in `PERMANENT` | ja | 1 | M27 |
| V18 | allein die Prüfung vor dem Aufruf (`forbidden`) nach Gleichheit | ja | 1 | M15 |
| D1 | wie V1, `make durchstich-ganzer-weg` gegen PostgreSQL | ja (Exit 2) | `GanzerWegTest` (Zeile 295) | D1 |
| V14 | Ereignis auch ohne Zustandswechsel (`if (true)`) | **nein** | 0 | — (V-5) |
| V16 | `SCOPE_VIOLATION` fehlt in `PERMANENT` | **nein** | 0 | — (V-4) |
| V17 | `INSUFFICIENT_RIGHTS` fehlt in `PERMANENT` | **nein** | 0 | — (V-4) |

Sechzehn von sechzehn Mutationen aus der Tabelle des Plans rot (V1 bis V13, V15, V18, D1; V14 ist keine der Tabelle),
drei eigene Zusatzproben bleiben grün. Nicht gefahren: M3, M3b, M9, M10, M20, M21, M22, M25.

## Läufe

| Lauf | Exit | Dauer |
|---|---|---|
| `docker ps -a` vorher | leer | — |
| `make gates` | 0 | 66 s |
| `make durchstich` | 0 | 21 s |
| `make durchstich-keycloak` | 0 | 44 s |
| `make durchstich-ganzer-weg` | 0 | 39 s |
| `docker ps -a` nachher | leer | — |
| `make durchstich-ganzer-weg` mit D1 (Wegwerfkopie) | 2 | 47 s |

Seriell auf `16257270`; ein Lauf der drei Durchstiche je Exit 0 erfüllt
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a). `GanzerWegTest` lief
(`ganzerWegTest`, 1 Fall, 0 Fehler). Die Vorgabe, `make gates` bleibe schnell, hält (66 s, mit Stempeln).

## Nicht eigen gefahren

Mutationen M3, M3b, M9, M10, M20, M21, M22, M25 der Tabelle; ein Dauerlauf auf Flackern der Fälle (ein Lauf je Mutation,
Basis grün über zwei Läufe); die Codes von `PERMANENT` außer `INSUFFICIENT_RIGHTS` und `SCOPE_VIOLATION`; die
Atomarität bei Quarantäne und Verwerfen gegen PostgreSQL (benannte Grenze, kein Fall vorhanden).
