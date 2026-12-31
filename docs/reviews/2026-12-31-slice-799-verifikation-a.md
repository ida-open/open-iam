# Teilverifikation von slice-799 §3 A am 31.12.2026

**Review-Art** Unabhängige Prüfung von A1 bis A4 gegen Plan, DoD, Entscheidungen und Laufbelege nach der Nachschau.

**Gegenstand** Eigene Archivkopie auf Grundlage von `c329ab525` auf `main` mit dem Plan von slice-799,
`ObjectTransactions.kt`, `ObjectMutationPreparationTest.kt`, `harness/README.md` und `harness/sensors/test.md`.
Der Gesamtdiff der fünf Dateien hat mit `git hash-object --stdin` den Wert
`0a07fc02d48c51b76cf4eaaf4071342c4f111309`.

**Rolle** Verifier gemäß `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform** `.harness/skills/reviewer.md` @ 18 · **Modell** GPT-6 (Codex) · **Datum** 2026-12-31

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

- slice-799 §§1 bis 4, 6 und 8, Grenze von slice-434,
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) a) bis c),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
  ARC-002 und ARC-071 bis ARC-073, SPEC-300 Nr. 2 b), 3 b), d) und e), SPEC-301 Nr. 1, 2 und 5,
  SPEC-302, SPEC-386 Nr. 6, SPEC-440 Nr. 5, SPEC-441 Nr. 1 bis 3 und SPEC-542 Anm. 10.
- [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), AGENTS.md §§3 bis 6,
  `harness/README.md`,
  `.claude/commands/implement-slice.md` und die Abgrenzung der E2E nach
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Erstbeleg `799-impl-proof.md`, Review `799-review-a.md`, Nacharbeit `799-a-nacharbeit.md`,
  Nachschau `799-review-a-r2.md` und die lokalen Belegpakete `799-a-belege-NBtEcpDL` und `799-an-iqPUTSvB`.

## Abgleich von Plan, DoD und Code

Der Diff bleibt in §3 A. Der Plan geht der Korrektur voraus. Beide Sensorangaben zu `make test` stehen
jeweils im Fall-Commit. Die Änderungen nach dem jeweiligen Teststand betreffen bis zum zugehörigen
Bericht allein den Plan. Quelltexte und Gesamtdiffs stimmen mit den Prüfsummen der beiden Reviews
überein. Die spätere Matrix und die Teststempel liegen im gesonderten Prüfstand.

`prepareObjectMutation` führt die Fachentscheidung in der Engine. Die erste `UnitOfWork` führt genau
`find(tx, A, NONE)` im Raum von A aus. Die zweite Transaktion beginnt erst nach erfolgreicher Rückkehr
der ersten. Die Funktion wiederholt selbst keinen Versuch. Das entspricht
[ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md). Die Tests in
`blf-testing` verwenden gemäß
[ADR-0108](../plan/adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md) zwei
beobachtete Zugänge zur selben `MemoryUnitOfWork` und
delegieren die Speicheraufrufe an die gebundene `MemoryTenantRegistry`. Jeder Testfall hat einen
eigenen Speicher. Das Double speichert die übergebenen Sätze unverändert und liest sie über den Wert
der Kennung. Jeder Aufruf von `execute` erzeugt eine eigene Transaktion.

| Zelle | Aufbau und beobachtete Wirkung |
|---|---|
| A1 | B ist aktiv. A fehlt oder ist nach Löschvormerkung und Ablauf der Frist als `DELETED` erhalten. Beide Aufrufe liefern nach genau einer Abfrage `TENANT_UNKNOWN`. Der Lesezugang bleibt geschlossen. |
| A2 | Die getrennten Aufbauten setzen A auf `SUSPENDED` oder `DELETION_PENDING`. Beide sind aus `ACTIVE` in Version 2 erreichbar. Die Frist der Vormerkung beträgt einen Tag. Beide Male endet die Spur mit der ersten Transaktion und `TENANT_SUSPENDED`. |
| A3 | A liegt mit einer neuen, wertgleichen Kennung in Version 1 vor. Nach der Vorprüfung erhält der Leseauftrag die Transaktion des zweiten Zugangs und liefert dasselbe Ergebnisobjekt zurück. Das Update mit erwarteter Version 1 schreibt die Sperre in Version 2 fest. Ein neuer Aufruf endet wie A2. |
| A4 | A ist gesperrt. Der Beobachter fragt A ab und ersetzt die Antwort jeweils durch einen Satz mit Kennung B in jedem der vier Zustände. Jedes Mal bleibt `workReturned` falsch und der Lesezugang geschlossen. Die Ausnahme trägt `PERSISTENCE_UNAVAILABLE`. |

**F-1 bestätigt behoben.** Der Mandantensatz gehört zur Installation. Die abweichende Kennung verletzt
den Abfragevertrag nach SPEC-441 Nr. 1 a) und 3 f). Der Vergleich über `TenantId.equals` findet vor der
Zustandswahl im ersten Auftrag statt. Dessen Ausnahme verhindert nach Nr. 2 a) die normale Rückkehr.
Die Vorprüfung gibt weder eine Kennung noch den Zustand von B aus. A4 misst den Abbruch am Double.
Ein Datenbank-Rollback ist damit nicht beobachtet.

**F-2 bestätigt behoben.** Der Plan nennt den Abbau und das gesicherte Paket des ersten Laufs.
Der angegebene Prüfzweig stimmt mit `pruefzweig` überein und ergänzt allein Stempel.

## Gegenproben und Sensoren

Beide Pakete bestehen `sha256sum --check SHA256SUMS`. Die Patches bestehen `git apply --check`
in den jeweiligen Archivkopien. Nach Angleichung von Klassenname und Funktionsaufruf stimmen
sämtliche Fallkopien mit der jeweiligen Ausgangsklasse überein. Ich habe aus den XML-Dateien
je Variante die fehlgeschlagenen Fälle, Fehlermeldungen und ausgewiesenen Ursachen verglichen.
Auf JDK 21 und 25 stimmen sie nach Bereinigung der Objektadressen überein. In den geprüften
Klassen gibt es weder übersprungene Fälle noch XML-Einträge unter `errors`. Keine Läufe wiederholt.

| Stand | `make test` je JDK | Gegenprobe mit `make test` je JDK |
|---|---|---|
| A1 bis A3 vom 30.12. | Exit 0, fünf Fälle grün | Exit 2, fünf Kontrollen grün, 45 Fehlschläge in 16 Varianten |
| A1 bis A4 vom 31.12. | Exit 0, sechs Fälle grün | Exit 2, sechs Kontrollen grün, 73 Fehlschläge in 29 Varianten |

| Varianten im korrigierten Stand | Auslösende Beobachtung |
|---|---|
| `Missing`, `Deleted`, `Suspended`, `Pending` | Unerlaubter Leseauftrag in A1 bzw. A2, bei `Suspended` auch im zweiten Aufruf von A3. |
| `WrongTenant`, `WrongScope`, `WrongScopeAndTenant` | Alle Fälle erkennen die Abweichung durch `ScopeViolation` oder den geprüften Transaktionsraum. |
| `Shared`, `ReadBeforeCheck`, `RepeatedFind`, `Swapped` | Alle Fälle erkennen die falsche Spur bzw. die falsche Transaktion bei `find`. |
| `SameTransaction`, `NestedRead`, `WrongReadScope`, `RepeatedRead`, `CachedTenant` | A3 erkennt falsche Transaktion, Verschachtelung, Raum, zweiten Leseauftrag oder Lesen trotz nachträglicher Sperre. |
| `Identity`, `NullToo` | A3 weist den Referenzvergleich nach, A1 den falschen Ausfallcode bei fehlendem Satz. |
| `WrongExpected`, `Inverse` | A1 mit Löschung, beide A2 und A3 erhalten den Ausfallcode. A4 erreicht den verbotenen Leseauftrag. |
| `NoCheck`, `SkipACTIVE`, `SkipSUSPENDED`, `SkipDELETION_PENDING`, `SkipDELETED` | A4 erkennt den Leseauftrag bei aktivem B und den jeweiligen Zustandsfehler bei den übrigen Auslassungen. |
| `WrongCode`, `AfterCommit`, `StateFirst`, `ReadOnMismatch` | A4 erkennt `POLICY_UNAVAILABLE`, die normale Rückkehr des Auftrags, `TENANT_SUSPENDED` oder das Öffnen des Lesezugangs. |

Der gesonderte Prüfbaum `f1ffeb5f9e1d4da6eda41bea78a36e7e2685e093` entspricht `gates.tree` und
ergänzt zum Lieferstand ausschließlich Matrix und Teststempel. `make -k spec-abdeckung gates` endete
mit Exit 0. Das Protokoll weist die Übernahme aller 53 stempelbaren Testeinheiten aus. Die beiden
Hashes von `blf-testing` entsprechen dem erfolgreichen Testlauf. Die Fallliste führt die sechs
Unit-Fälle mit PASS. Die Tags passen zum geprüften Umfang nach
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md). Die Matrixerzeugung meldet
keinen Befund, der Selbsttest einen übernommenen PASS und `make contract-test` 637 bestandene Fälle.

## Umfang der Bestätigung und offene Pflichten

- **Vorprüfung** A1 bis A4 sind an der Funktion belegt. `ObjectComponent.plannedMutation` ruft
  weiterhin direkt den Lesezugang auf. Offen sind V1 bis V4, V7, V10 und V11 einschließlich
  der Lesespur, Antwort und Wirkung an den fünf Objektoperationen.
- **Zweite Prüfung** `commandAccess` führt weiterhin `verify` vor `beginMutation` oder `resolve` aus.
  V5 und V6 mit Rechtezähler, Rollback und Wiederholung im selben Aufruf bleiben offen.
- **Driving Ports der Identität** V8 und V9 bleiben offen. Die drei Lieferpunkte überschreiten
  weder die Abgrenzung von slice-434 noch §1 und „Benannt statt gebaut“ von slice-799.
  Der Datenbanknachweis mit Anweisungsprotokoll gehört zu slice-798. Fehlender oder mehrdeutiger
  Kontext sowie Verwaltungsübergänge sind keine Zusagen dieser Teilprüfung.
- **Integration** Das Gate-Protokoll meldet bei `make stempel-check` ungültige Eingangshashes für
  `integration-blf-archive-postgresql-jdk21`, `integration-blf-persistence-postgresql-jdk21` und
  `integration-open-iam-connector-keycloak-jdk21`. Die Pflicht aus SPEC-542 Anm. 10 Nr. 6 a) ist
  offen. Nach der Übergabe gilt für den gemeinsamen Stand bei fehlender Gültigkeit
  `make integration-test` durch den Implementer und erneute Prüfung aller Stempel.
- **Gesamtstand** Die Anbindung, die vollständige Satztabelle mit Gegenproben, Matrix und Stempel im
  Lieferzweig, Gates, der zusätzliche Lauf `make e2e-embedded` vor dem Review der Verdrahtung sowie
  Review und Verifikation des integrierten Stands stehen aus. Die E2E-Läufe nach SPEC-542 Anm. 10
  Nr. 6 b) und 7 gehören zur Closure. Die Risiken zur Laufzeit und zur Abweisung bei beschädigtem Modell,
  Register, Lerneintrag und Prüfung der Paarungen bleiben bei Slice- und Wellen-Closure.

## Ergebnis

Kein neuer Befund in §3 A. F-1 und F-2 sind für A geschlossen. Die Sperre von B nach §4 bleibt
bestehen. Diese Teilverifikation bestätigt keine Gesamt-DoD und erteilt keine Mergefreigabe.
