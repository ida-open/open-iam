# Review-Report: slice-571 — Verifikation — 2026-12-22

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft und Spezifikation, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-571` @ `8ae070750` (nicht auf `main`), verglichen mit `71d895428` auf `main`.
Alle Dateien des Unterschieds nennt `git diff --name-only 71d895428 8ae070750`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext:**

- Plan slice-571 (§1, §2, §3 mit Matrix und Satztabelle, §4, §6), Code-Review vom selben Tag
- Lauf- und Mutationsprotokolle des Implementers
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung)
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) ·
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)
- SPEC-441 Nr. 2, 4 bis 7, SPEC-256 Nr. 1 a) und 7, SPEC-446 Nr. 3, SPEC-388 Nr. 7, SPEC-401 Nr. 3 c),
  SPEC-542 Anm. 10 Nr. 1, 5, 6 und 7
- `AGENTS.md` §3 (Hard Rules), `harness/conventions.md` (Kritikalität)

---

## DoD-Punkte

*Ausstehend* heißt: Der Punkt gehört an die Closure.

| DoD-Punkt | Stand | Kritikalität | Beleg |
|---|---|---|---|
| Persistenz, Nr. 1, 3, 5 bis 8, 16, 17, 19 | bestätigt | korrektheitskritisch: verfälschte Auditkette, falsche Löschmenge, verlorener Konflikt; Nr. 1 und 19 auch Mandantentrennung | Hauptcode gegen SPEC-441, SPEC-256 und SPEC-446 gelesen; Fälle je Zelle unten; Integration gegen PostgreSQL grün; eigene Mutationen rot |
| Nr. 19: beide Bindungen, zweiter Mandant, Altform ohne Tag | bestätigt | sicherheitskritisch: Mandantentrennung | `PersistenzVertragsfaelleTest` (Adapter), `MemoryDoublesTest` (Double), je mit B; der Fall auf der Altform fehlt in der Fallliste von `make spec-abdeckung` |
| Verträge `PERS-CT-11`, `-12`, `-13`, `-18`, `-21` gegen Adapter und Double | bestätigt | korrektheitskritisch | `make contract-test` 597 Fälle `PASS`; dieselben Verträge in der Integrationseinheit `PASS` |
| Nr. 21, vorhandener Fall in `ProcessKernelTest` | bestätigt | korrektheitskritisch: Schritt ohne Wirkung muss gezählt enden | Fall trägt `SPEC-401 Nr. 3 c)`; fünf Mutationen des Implementers rot |
| Eine Mutation je geänderter Reaktion, eigener Arbeitsbaum | bestätigt | — | Protokolle, siehe „Mutationsbelege“ |
| Tags, `make spec-abdeckung` | bestätigt für `8ae070750` | unkritisch | 0 Befunde; Matrix nach dem Merge `c7d78ab6b` erzeugt und unverändert im Stand; zum neuen `main` siehe „Für die Closure“ |
| `make gates`, Stempel committet | bestätigt | — | Protokoll bis `stempel-check`, Gate-Nachweis nennt `8ae070750`, Arbeitsbaum danach sauber |
| `make stempel-check` | bestätigt | — | im selben Lauf „Selbstprobe und Stempel gueltig“, keine Integrations- oder Generator-Einheit genannt |
| E2E-Targets | ausstehend | — | `make e2e-embedded` und `make keycloak-e2e-embedded` |
| E2E zusätzlich vor dem Review | entfällt | — | Der Diff ändert unter `referenzanwendung/` allein `RegistryStoreTestTypes.kt` im Quellsatz `test`, nicht Start oder Verdrahtung |
| Review | bestätigt | — | Bericht liegt vor, nicht blockierend; F-1 mit `5cb81191c`, F-2 mit `b422ffadc` behoben |
| Doku-Update | bestätigt | unkritisch | `harness/sensors/contract-test.md`, `harness/sensors/test.md`; kein öffentlicher Vertrag geändert |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen | ausstehend | — | §6 und §7 stehen auf „bei Closure“ |

Keine DoD-Zeile sagt etwas zu, das §1 unter „Ausdrücklich NICHT“ ausschließt. Die Korrektur in
`ReadableEqualityFormsTest` steht als mitgenommene Testkorrektur in §1 und §3.

## Matrix aus §3

| Zellen | Ergebnis | Träger und Prüfung |
|---|---|---|
| 1a bis 1d | bestätigt | `PERS-CT-18` mit drei Paaren aus Kette und Ereignis: `seal` einmal, Ketten und Köpfe gleich, Meldung ohne Kennung; `PostgresAuditLogTest` mit denselben drei Paaren |
| 3a, 3b | bestätigt | `PostgresConnectionPoolTest`, Tag statt der offenen Frage |
| 5a bis 5c | bestätigt | `PostgresErasureLimitTest` mit elf Operationen, 0 und −1 ohne eine Anweisung, 1 mit gebundenem Wert 1; `MemoryErasureLimitTest` mit denselben elf; Tresor in `PostgresPseudonymVaultTest` |
| 6a bis 6h | bestätigt | `PERS-CT-21`, `PostgresRegisteredObjectStoreTest`, `MemoryDoublesTest` |
| 7a bis 7c | bestätigt | `PostgresSchemaTest`; 7c vergleicht den Text jeder Tabelle, also auch jede Spalte und jeden Constraint |
| 8a | bestätigt | `PERS-CT-13` mit Nanosekundenanteil 1 und 999 999 999 über `unhandled`, `unsent` und `trace` |
| 16a bis 16d | bestätigt | `PersistenceSettingsTest`, `PostgresVaultSetupTest`. „Keine Verbindung geöffnet“ folgt aus dem Bau: Der Vorrat erhält allein gültige Einstellungen |
| 17a bis 17f, 17h | bestätigt | `PostgresUnitOfWorkTest`, `PostgresAbortedTransactionTest` (fünf Operationen je mit `23505` und `23514`), `PostgresConnectionPoolTest` |
| 17g | bestätigt | `PERS-CT-11`: Die zweite Transaktion wartet, endet mit `CONFLICT`, und der Satz der ersten bleibt |
| 19a, 19b | bestätigt | siehe DoD |
| 20a, 20b | bestätigt | `PERS-CT-12`, neu `leaseUntil` gleich `now`; sieben `DUE_*` in `ContractViolationTest` |
| 21 | bestätigt | siehe DoD |

## Korrektur zu F-2 über den Vorschlag hinaus

Bestätigt. SPEC-441 Nr. 4 a) (3) nennt „bei `COLUMN` eine Form für ein Attribut ohne `TOKENIZED`“ einen
Programmfehler vor jedem Zugriff. Ein Attribut, das der Typ nicht führt, trägt kein `TOKENIZED`; die Form ist dort
also abzuweisen, und die Prüfung allein des unbestimmten Werts hätte die Stelle nur halb erfüllt. Ein Klartext bleibt
zulässig und trifft nichts, bei `FORM_TABLE` trifft auch eine Form nichts. Das Double entscheidet gleich. Im
Hauptcode ruft kein Anwendungsfall `pageByValue` auf; ein Aufrufer, der sich auf die leere Seite verlässt, besteht
nicht. Zelle 6h hält das Verhalten, und eine eigene Mutation dagegen ist rot.

## Mutationsbelege

Eigene Stichprobe in einer Wegwerfkopie von `8ae070750`, gefahren sind die Tests von `blf-persistence-postgresql`
bzw. `blf-testing`; ohne Mutation 5109 Fälle grün. Keine Mutation wiederholt eine des Implementers.

| Mutation | Ergebnis |
|---|---|
| Auditkette: beide Vergleiche mit „und“ statt „oder“ | rot |
| Auditkette: Prüfung erst nach dem Schreiben des Ereignisses | rot |
| Auditkette: anderer Programmfehler statt `ScopeViolation` | rot |
| Auditkette im Double: allein ein anderer Mandant abgewiesen | rot |
| `23505` ohne die `SQLException` als Ursache | rot |
| `CONFLICT` für die ganze Klasse `23` an den anlegenden Operationen | rot |
| `23514` allgemein `CONFLICT` | rot |
| Double: zweites `insert` prüft ohne Sperre auf den Mandantensatz | rot |
| Löschung: 0 zulässig an `RecalculationStore.eraseTenant` | rot |
| Löschung: negativ zulässig an `RecalculationStore.eraseTenant` | rot |
| Löschung: negativ zulässig an `CommandStore.purge` | rot |
| Löschung: nächste Tabelle trotz verbrauchtem `limit` | rot |
| F-2: nicht geführtes Attribut zählt als `TOKENIZED` | rot |

Protokolle des Implementers: Die Läufe zu den Zellen 1 bis 21 stammen vom Stand vor der Korrektur zu F-2; die davon
berührten Zellen 6b bis 6h sind danach neu gefahren und rot. Grün blieb allein `limit` am `PostgresStandCauseStore`; das
ist gleichwertig, weil `RecordErasure` dieselbe Prüfung vor der ersten Anweisung führt. Gegen PostgreSQL sind zwei
Gruppen mit zusammen neun Mutationen rot. Der Vergleichslauf ohne Mutation endet dort mit Exit 1: Alle Fälle sind
grün, danach fehlt in der Wegwerfkopie der Bericht von `make contract-test` für den Abgleich. Den grünen Lauf
belegt `make integration-test` auf dem Stand von `8ae070750`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | INFO | Zwei geänderte Dateien stehen nicht in der Tabelle in §3: `MemoryPersistence.kt` (reicht dem Double das Attribut mit `TOKENIZED`, in der Zeile zu Nr. 6 nur umschrieben) und `harness/sensors/test.md`. Beide gehören zum Umfang. | Plan §3 | `blf/testing/blf-testing/src/testFixtures/…/MemoryPersistence.kt`; `harness/sensors/test.md` | ja — `git diff --name-only` | Dateiliste des Plans unvollständig |

## Für die Closure

1. `main` steht inzwischen auf `f627ddc1b` und ändert die Spezifikation, keine der hier berührten Stellen und keine
   Quelldatei. Nach dem Merge entstehen Matrix (`make spec-abdeckung`) und, soweit nötig, Stempel neu.
2. Danach laufen auf dem Stand, der nach `main` geht, genau zwei Targets je einmal und nacheinander:
   `make e2e-embedded` und `make keycloak-e2e-embedded`. Auslöser ist `RegistryStoreTestTypes.kt` (SPEC-542 Anm. 10
   Nr. 7); weitere E2E-Targets der Tabelle dort bestehen nicht. `make integration-test` ist nur nötig, wenn
   `make stempel-check` nach dem Merge eine Einheit nennt.
3. Die Closure-Notiz nennt je Target Exit 0 und den Commit. Bis jetzt nennt der Plan keinen Commit als Beleg.
   `8ae070750` und die Commits davor liegen auf `main`, wenn der Zweig ohne Rebase und ohne Squash
   gemergt wird. Ändert sich nach den Läufen eine Datei außerhalb der Ausnahme, laufen sie erneut.
4. Zu den Risiken in §6: Aufrufer von `classify` und von `pageByValue` sind geprüft, beide Risiken nach diesem Stand
   entfallen. Die Folge für Vorlagen und Stempel ist eingetreten und erledigt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Hauptcode von `blf-persistence-postgresql` gegen SPEC-441, SPEC-256, SPEC-446 | geprüft, ohne Befund |
| Verträge, Double, `Defect` | geprüft, ohne Befund |
| DDL-Vorlagen: sieben Paare, je Spalte und Index zu `token` | geprüft, wie in §3 benannt |
| „Fall → Ziel“ gegen `make umzugsbilanz` | geprüft, drei Fälle bilanziert, 0 Befunde |
| Archivmodul | nicht geändert außer dem Stempel; §3 nennt keine Änderung dort |
| `make contract-test`, `make integration-test`, `make gates` | nicht selbst gefahren, Protokolle gelesen |
| E2E | nicht gefahren, gehört an die Closure |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Dateiliste des Plans unvollständig

## Verdikt

**Merge-blockierend:** nein. Alle Liefer-Punkte der DoD sind auf `8ae070750` bestätigt. Offen sind allein die Punkte
der Closure: Merge von `main` mit neuer Matrix, die beiden E2E-Targets, Closure-Notiz, Register und Ausgänge der
Risiken.

**Übergabe:** an den Planner; V-1 kann er beim Schließen in §3 nachtragen.
