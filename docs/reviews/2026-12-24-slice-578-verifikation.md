# Review-Report: slice-578 — Verifikation — 2026-12-24

**Review-Art:** Verifikation (Modul 11) — gegen DoD und Spezifikation, dazu Plan gegen Code.

**Gegenstand:** Zweig `slice-578` @ `47ee51b79`, Basis `5b98748bf` auf `main`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan slice-578 mit DoD, §3 (Zellen R-1 bis R-31, Satztabelle), §6 und §7; Review vom 2026-12-24
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md)
- [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
- SPEC-222 Nr. 5; SPEC-428 Nr. 3, 4, 6 und 8; SPEC-446 Nr. 5; SPEC-386 Nr. 6; SPEC-366 Nr. 8; SPEC-441 Nr. 2 e);
  SPEC-445; SPEC-513; SPEC-542

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Kein Fall belegt, dass der Start der Referenzanwendung die Bindungen zurücksetzt. Entfernt man `+ operatorBindings` aus den Teilnehmern des Restores, bleiben die gefahrenen Unit-Fälle und alle vier Fälle in `RestoreAngabePostgresTest` grün. `OperatorBindingPostgresTest` und `OperatorBindingOperationsTest` rufen `applyRestore` selbst auf. Der Code ist richtig. | SPEC-428 Nr. 3 d), SPEC-366 Nr. 8 | `Basiskomposition.kt` · `participants.map { it.participant } + operatorBindings` | ja — Start mit Angabe über der `Basiskomposition` nach übergebener Bindung; danach gilt keine Bindung und keine Belegung | Tragende Stelle ohne Fall |
| V-2 | MEDIUM | Kein Fall hat eine Kette mit mehr als 100 Ereignissen. Liest `RestoredChain` nur die erste Seite, bleiben alle gefahrenen Unit-Fälle grün. Der Code ist richtig. | SPEC-222 Nr. 5 Einleitung und (b) | `RestoredChain.kt` · `while (page.size == PAGE_SIZE)` | ja — `AUDIT_RESTORE` und Kettenkopf auf der zweiten Seite, danach zweiter Start mit derselben Angabe | Tragende Stelle ohne Fall |
| V-3 | LOW | Fehler der Datenhaltung beim Erfassen haben keinen Fall. Drei Mutationen bleiben grün: keine Wiederholung bei `CONFLICT`; der Fehler nach dem letzten Versuch wird nicht zu `PERSISTENCE_UNAVAILABLE`; `TransactionFailed` wird nicht zu `InitializationFailed`. Der Start bliebe auch dann geschlossen; es fehlte die Wiederholung oder der Code. | SPEC-441 Nr. 2 e), SPEC-445, SPEC-428 Nr. 4 | `StoredAuditRecovery.kt` · `attempt`; `RestoreInitialization.kt` · `catch (failure: TransactionFailed)` | ja — `CONFLICT` einmal und fünfmal, `UNAVAILABLE` | Tragende Stelle ohne Fall |
| V-4 | INFO | Plan gegen Diff: R-31 steht in der Zellentabelle, fehlt aber in der DoD und in der Satztabelle, ebenso SPEC-386 Nr. 6 und SPEC-446 Nr. 5. „Umfang“ nennt 30 Zellen, es sind 31. In `betrieb-restore.md` endet „auch keinen anderen Mandanten;“ mit einem Leerzeichen am Zeilenende. | Plan §2, §3 | `slice-578` · „Liefer-Punkte“, „Satztabelle“, „Umfang“ | ja — durch Lesen | Plan nennt anderes als der Diff |

**Folge, falls die Stelle später bricht:**

- **V-1:** Bindungen und Belegungen aus der Sicherung gelten nach dem Restore ohne erneute Übergabe weiter. Der Zugang
  einer Instanz bleibt bis zu ihrer eigenen Übergabe geschlossen.
- **V-2:** Steht `AUDIT_RESTORE` hinter dem hundertsten Ereignis, schreibt jeder Start mit derselben Angabe ein
  weiteres Ereignis und einen weiteren Prüfpunkt. Außerdem begänne die Lücke 1970 statt beim Kettenkopf.

## DoD-Punkte

| DoD-Punkt | Stand | Kritikalität | Beleg |
|---|---|---|---|
| Audit-Erfassung | Code erfüllt, Fälle unvollständig (V-2, V-3) | korrektheitskritisch: verfälschter Nachweis über verlorene Ereignisse | `RestoreErfassungTest`, `RestoreNachholenTest`, `RestoreInitialisierungTest`, `AuditPruefoperationTest`; R-17 am Adapter in `AuditLesepfadIntegrationTest`; E2E siehe unten |
| Initialisierung | Code erfüllt, Fälle unvollständig (V-1) | sicherheitskritisch: alte Zielbindungen blieben gültig | `RestoreStartReihenfolgeTest`, `RestoreInitialisierungTest`, `OperatorBindingOperationsTest`, `BasiskompositionTest` |
| Nachweis R-12, R-13 | Fälle liegen vor; auf dem Endstand nicht belegt | korrektheitskritisch: Nachweis am produktiven Weg | `RestoreAngabePostgresTest`, Tag [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a); siehe „E2E“ |
| Nachweis Anleitung | erfüllt | unkritisch: beschreibt, entscheidet nicht | `betrieb-restore.md` nennt Übergabe, fehlenden Schlüssel, Entfernen der Angabe und unbekannte Mandanten |
| Satztabelle; jede Zelle unter ihrer Mutation rot | nicht bestätigt (V-1, V-2, V-4) | sicherheitskritisch wegen V-1 | „Eigene Mutationen“; die genannten Sätze haben keinen Fall, der sie hält |
| `@spec` und Matrix | erfüllt | unkritisch: Nachweis, keine Wirkung | Tags an den neuen Fällen, Matrix im Diff |
| Integrationsstempel | erfüllt | unkritisch: Nachweis, keine Wirkung | `stempel-check` lief in `make gates` ohne Befund; Berichte der drei Integrationseinheiten vom 2026-12-24 mit `PASS`, Stempel in `47ee51b79` |
| E2E vor dem Review | erfüllt | – | Laufnachweis `durchstichTest`: `464e8e340`, sauber, Exit 0 |
| Alle E2E-Targets auf dem Stand für `main` | offen | korrektheitskritisch: Nachweis am produktiven Weg | Sache der Closure |
| `make gates` | erfüllt | – | Gate-Nachweis nennt `47ee51b79`, sein Prüfwert gleicht dem des Arbeitsbaums; Bericht von `contract-test`: 599 Fälle, 0 Fehler |
| Review | erfüllt | – | Bericht liegt bei; F-1 und F-5 im Code behoben, F-2 in SPEC-446 Nr. 5, F-3 und F-4 in Plan §6 |
| Closure-Notiz, Register, Risiken aus §6 | ausstehend | – | Sache der Closure |
| Drei Paarungen | ausstehend | – | Sache der Wellen-Closure |

Keine Zeile der DoD sagt zu, was §1 ausschließt.

## Zellen

| Zellen | Stand | Träger |
|---|---|---|
| R-1 bis R-3, R-6, R-14, R-16, R-18, R-21, R-25 | erfüllt | `RestoreErfassungTest` |
| R-5, R-15, R-27, R-29, R-30 | erfüllt | `RestoreNachholenTest`; R-5, R-15 und R-27 auch in `RestoreAngabePostgresTest` |
| R-7, R-10, R-19, R-24 | erfüllt | `RestoreInitialisierungTest` |
| R-4, R-17 | erfüllt | Unit wie oben und `RestoreAngabePostgresTest`; R-17 auch in `AuditLesepfadIntegrationTest` |
| R-8, R-9, R-20 | erfüllt | `RestoreStartReihenfolgeTest` |
| R-11, R-26 | erfüllt am Teilnehmer; seine Verdrahtung ohne Fall (V-1) | `OperatorBindingOperationsTest`, `RestoreInitialisierungTest`, `RestoreErfassungTest` |
| R-31 | erfüllt | `OperatorBindingOperationsTest` |
| R-22 | erfüllt | `BasiskompositionTest` |
| R-23 | erfüllt | `AuditPruefoperationTest` |
| R-12, R-13, R-28 | Fälle liegen vor; Endstand siehe „E2E“ | `RestoreAngabePostgresTest` |

## Eigene Mutationen

Gefahren in einer Wegwerfkopie von `47ee51b79`, danach gelöscht. Der Grundlauf war grün. Er umfasste in `blf-testing`
die Klassen zu Restore, Bindungen und Auditprüfung, in der Referenzanwendung die zu Restore, `Basiskomposition` und
Modulstart. Die Zeilen mit „mehrere“ liefen zum Teil gebündelt; rot wurde je der Fall, der zur Mutation gehört.

| Zusage | Mutation | Ergebnis |
|---|---|---|
| Schritte wirken einmal (R-11) | Marke je `restoreId` nicht beachtet | rot |
| ein `AUDIT_RESTORE` je Angabe (R-4) | vorhandenes Ereignis nicht beachtet | rot, vier Fälle |
| zwei Instanzen (R-4, R-13, R-28) | Kettenkopf beim Lesen nicht gesperrt | an PostgreSQL rot, zwei Fälle; im Unit-Lauf grün, weil die Doubles nicht sperren |
| Grenzen der Lücke (R-1, R-2) | dreimal um eins verschoben; n ohne die Sekunden | rot, alle vier |
| Nachholen (R-5) | Prüfpunkt wird nicht nachgeholt | rot |
| `WARN` bei abweichender Angabe (R-15) | Meldung entfällt | rot, vier Fälle |
| Mandantensatz gesperrt (R-31) | ohne Sperre; Sperre erst je Zeile | rot, beide |
| Kopf, Anker, Signaturausfall, Meldungen (R-3, R-5, R-6, R-10, R-14, R-15) | mehrere | rot |
| Reihenfolge, Installation, `DELETED` (R-7, R-8, R-17 bis R-20) | mehrere | rot |
| Wahl des Schlüssels (R-21) | je Bedingung einzeln | rot, alle sechs |
| Pflichtport, Prüfer, unbekannter Mandant (R-22 bis R-24) | mehrere | rot |
| Zeiten, neuer Mandant, beschädigter Bestand (R-25 bis R-27, R-29, R-30) | mehrere | rot |
| Bindungen im Startweg | V-1 | grün, auch an PostgreSQL |
| Kette über 100 Ereignisse | V-2 | grün |
| Fehler der Datenhaltung | drei Mutationen aus V-3 | grün |

Nicht selbst mutiert sind R-9, R-12 und R-16; ihre Fälle sind gelesen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Einmal je `restoreId` und Mandant an Kette und Teilnehmer | geprüft, ohne Befund |
| Ereignis und Prüfpunkt unter derselben Sperre des Kettenkopfs | geprüft, ohne Befund |
| Sperrfolge der Mandantensätze nach SPEC-386 Nr. 6 | geprüft, ohne Befund |
| SPEC-446 Nr. 5 gegen `AdoptOperatorBindings` | geprüft, ohne Befund |
| [ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md) | kein Widerspruch; ihre Fitness Function trägt slice-661, im Plan benannt |
| Sensor-Beschreibungen `test.md`, `durchstich.md`, `integration-test.md` | geprüft, ohne Befund |

## E2E

`RestoreAngabePostgresTest` belegt den Slice in `make e2e-embedded`; alle vier Fälle liegen im Code:

| Fall | Zellen |
|---|---|
| Restore mit getrennter, zuerst angehaltener Ablage | R-12, R-20 (E2E-025) |
| zwei Instanzen mit derselben Angabe | R-4, R-13 (E2E-028, Teil `restore`) |
| ausstehender Prüfpunkt | R-5, R-15, R-27, R-28 |
| ohne Kennung der Installation | R-17 |

Dazu kommt der angepasste `OperatorBindingPostgresTest`. Der Lauf des Implementers auf `464e8e340` war grün. Danach
änderten sich unter anderem `StoredAuditRecovery.kt` und `AdoptOperatorBindings.kt`. Auf `47ee51b79` war hier allein
`RestoreAngabePostgresTest` grün, gefahren in der Wegwerfkopie mit eigener Umgebung. Das ersetzt keinen Lauf der
Targets. `make keycloak-e2e-embedded` hat keinen eigenen Fall zu diesem Slice; die Closure fährt es wegen der
Änderungen unter `referenzanwendung/`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Plan nennt anderes als der Diff

## Verdikt

**Merge-blockierend:** ja — wegen V-1 und V-2. Der Produktcode erfüllt die Liefer-Punkte; es fehlen Fälle.

**Übergabe:** V-1 bis V-4 an den Implementer, die Finding-Klassen in die Closure. V-3 lässt sich im selben Zug
schließen. Danach genügt eine Nachverifikation dieser Punkte.

## Nachverifikation

**Gegenstand:** `slice-578` @ `5525577c4`, allein V-1 bis V-4, der neue `WARN`-Text mit Anleitung, R-9 und R-16.
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

| Punkt | Ergebnis |
|---|---|
| V-1 | behoben. `BasiskompositionTest` startet die Referenzanwendung mit Restore-Angabe nach übergebener Bindung. Danach gelten weder Bindung noch Belegung; nach erneuter Übergabe bleiben beide beim nächsten Start mit derselben Angabe. |
| V-2 | behoben. `RestoreNachholenTest` führt eine Kette mit über 120 Ereignissen; Kettenkopf und `AUDIT_RESTORE` liegen auf der zweiten Seite. |
| V-3 | behoben. `RestoreInitialisierungTest` zählt die Versuche bei ein-, vier- und fünfmal `CONFLICT` und bei `UNAVAILABLE`; ein zweiter Fall prüft Code und Ursache in `InitializationFailed`. |
| V-4 | behoben. R-31 bis R-34 stehen in DoD, Zellen- und Satztabelle, SPEC-386 Nr. 6, SPEC-441 Nr. 2 e), SPEC-445 und SPEC-446 Nr. 5 in der Satztabelle. „Umfang“ nennt 34 Zellen, die Tabelle führt 34. Das Leerzeichen in der Anleitung ist entfernt. |
| `WARN`-Text | stimmt mit dem Auslöser überein; der alte Text steht nur noch im Review-Bericht. Die Anleitung trennt geänderte Angabe und geänderte Kette, ihr Verweis auf „Die Audit-Kette prüfen“ trifft. |
| R-9 | bestätigt, jetzt auch mutiert. Der Start über die `Basiskomposition` ohne Angabe schreibt kein `AUDIT_RESTORE` und liefert keine Prüfung. |
| R-16 | bestätigt, jetzt auch mutiert. |

**Mutationen**, gefahren in einer Wegwerfkopie von `5525577c4`, danach gelöscht; der Grundlauf war grün:

| Stelle | Mutation | Ergebnis |
|---|---|---|
| V-1 | `operatorBindings` fehlt in den Teilnehmern | rot, vorher grün |
| V-1 | Marke je `restoreId` nicht beachtet | rot, auch im neuen Fall |
| V-2 | nur die erste Seite gelesen | rot, vorher grün |
| V-2 | `AUDIT_RESTORE` nur auf der ersten Seite gesucht | rot |
| V-3 | keine Wiederholung; Fehler nach dem letzten Versuch nicht abgebildet; `TransactionFailed` durchgereicht | rot, alle drei, vorher grün |
| V-3 | ein Versuch mehr; jeder Fehler wiederholt | rot, beide |
| R-9 | Schritt d) ohne Angabe ausgeführt | rot |
| R-16 | fehlender Prüfpunkt bricht ab; fehlendes Ereignis zum Kopf bricht ab; Anker aus dem Vorgänger des ersten Ereignisses | rot, alle drei |

**Double `TabellenDatenbank`:** Die zwei neuen Abfragen sind gegen das SQL in `PostgresAuditChainStore.kt` gelesen,
nicht gegen PostgreSQL gefahren. Seite, Reihenfolge, Grenze, unbekanntes Ereignis,
leere Kette und Bindung der Installation ergeben dasselbe wie dort.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-5 | INFO | Das Double erkennt beide Abfragen allein am Anfang des SQL und wertet den Rest nicht aus. Ändert sich eine Bedingung im Speicher, bleibt der Fall zu V-1 grün. Das KDoc nennt diese Grenze nicht; dort heißt es, eine nicht unterstützte Anweisung sei ein Fehler. Das SQL selbst halten die Fälle an PostgreSQL. | AGENTS.md §3.7 | `TabellenDatenbank.kt` · `auditPage`, `installationCheckpoints` | ja — durch Lesen | Grenze eines Doubles nicht benannt |

**Verdikt der Nachverifikation: nicht merge-blockierend.** V-5 ist freigestellt; ein Satz im KDoc genügt. Der DoD-Punkt
„jede Zelle wird unter ihrer Mutation rot“ ist bis auf R-12 bestätigt; R-12 fährt der Implementer selbst. Offen bleiben
die Pflichten der Closure, darunter beide E2E-Targets auf dem Stand für `main`.
