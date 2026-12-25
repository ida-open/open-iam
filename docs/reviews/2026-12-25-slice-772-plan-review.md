# Review-Report: Planreview slice-772 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-772 auf `plan-start` `9df6f07e6`; Code auf slice-296 `a58d6f805`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-441 Nr. 2 h) und i), Nr. 9 (`PERS-CT-30`), SPEC-299 Nr. 6, SPEC-428 Nr. 8, SPEC-542 Anm. 10
Nr. 7; [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md); `AGENTS.md` (Hard Rules).

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Zwei Zusagen der Spezifikation haben keine Zelle: die Frist der Bestätigung (5 s) und der gegenseitige Ausschluss von Bestätigung und Freigabe. Antwortet die Bindungssitzung nicht mehr, ohne dass die Verbindung abbricht, hinge jede Transaktion der Instanz unbegrenzt. | SPEC-441 Nr. 2 i) „Jede Bestätigung hat die Prüffrist nach h) (2)“, „schließen sich gegenseitig aus“ | Plan §3 · U3 bis U6 | ja — Zellen U9, U10 | Zusage ohne Fall |
| F-2 | MEDIUM | Offen ist, was `bind` tut, während ein Ausschluss besteht: warten oder scheitern. U8 setzt Scheitern voraus, sagt es aber nicht; ein Warten ohne Frist hielte den Start einer Instanz an, solange das Werkzeug läuft. | SPEC-441 Nr. 2 i); SPEC-428 Nr. 3 c) | Plan §3 · U8 | ja — U8 mit Frist | Verhalten bei Belegung nicht festgelegt |
| F-3 | MEDIUM | U1 fasst `PERS-CT-30` in einer Zelle zusammen. Der Vertragsfall hat acht Teilsätze, je Geltungsraum; „je Teilsatz eine“ Mutation lässt offen, welche. | Reviewer-Skill, „Tragende Stelle ohne Fall“ | Plan §3 · U1 | ja — `make contract-test` | Sammelzelle |
| F-4 | MEDIUM | Der neue Port fehlt im Katalog der Vertragsfälle. Ohne Eintrag in `tools/repo/ports/driven.tsv` prüft `make contract-test` seinen Lauf nicht. | SPEC-299 Nr. 6 | `tools/repo/ports/driven.tsv`; Plan §3 | ja — `make contract-test` | Vertragsfall nicht im Katalog |
| F-5 | LOW | `provenEmpty` muss bei fehlendem Nachweis `false` liefern, ohne die Transaktion abzubrechen. Der Leseweg aus slice-771 (`inspect`) bricht in diesem Fall ab; wer ihn übernimmt, verletzt den Vertrag. | SPEC-441 Nr. 2 i) | Plan §1 · „`provenEmpty` liest ihn“; `PostgresInstallationManifestStore.kt` · „throw tx.aborting(ManifestUnreadable(failure))“ | ja — U1 f | Abweichendes Fehlerverhalten nicht genannt |
| F-6 | LOW | Zwei Haken treffen nicht zu: Der Slice ändert weder `referenzanwendung/` noch den Start. Die Anleitung ist nicht beim Namen genannt. | SPEC-542 Anm. 10 Nr. 7 | Plan §2, §3 | nein — Review | Haken ohne Gegenstand |

## Wortlaute

**§3, Matrix:** U1 ersetzen durch

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U1 a | zwei Bindungen desselben Artefakts, je eine geschlossen; eine abweichende allein | Ausschluss `false`, solange eine der beiden besteht; mit der abweichenden allein `true` | Vertrag, beide Adapter | erste Freigabe löst alle; Name nicht verglichen |
| U1 b | geschützte Transaktion offen, Bindung geschlossen, je in Mandant und Installation, je Commit und Rollback | Ausschluss `false` bis zum Ende, danach `true` | Vertrag, beide Adapter | Schutz endet mit der Bindung |
| U1 c | alte Bindung nach `close`, ein Replikat bindet neu | `protect` der alten bleibt `UNAVAILABLE` | Vertrag, beide Adapter | Prüfung über den Namen |
| U1 d | Ausschluss besteht, neue Bindung | keine nutzbare Bindung vor dem Ende der Ausschlusstransaktion; danach gelingt sie | Vertrag, beide Adapter | `bind` prüft den Ausschluss nicht |
| U1 e | erste Bindung zweimal geschlossen, zweite offen | Ausschluss `false` | Vertrag, beide Adapter | zweites Schließen gibt die andere frei |
| U1 f | `provenEmpty` unter eigenem Ausschluss: leer mit Nachweis, ohne Nachweis, mit Daten, unbekanntes Artefakt | `true`, `false`, `false`, `false`; die Transaktion bleibt verwendbar | Vertrag, beide Adapter | fehlender Nachweis zählt als leer; Abbruch statt `false` |
| U1 g | `provenEmpty` ohne eigenen Ausschluss | Programmfehler vor dem Zugriff | Vertrag, beide Adapter | Prüfung entfernt |
| U1 h | `tryExclude` und `provenEmpty` im Mandantenraum | je `ScopeViolation` vor dem Zugriff | Vertrag, beide Adapter | Geltungsraum nicht geprüft |

U8 ersetzen und U9, U10 ergänzen:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| U8 | `bind` mit mehreren Namen, einer ist ausgeschlossen | `bind` scheitert sofort mit `TransactionFailed(UNAVAILABLE)`; kein Name bleibt gesperrt, keine Sitzung offen | Vertrag, beide Adapter | Teilsperren bleiben; `bind` wartet |
| U9 | Bindungssitzung nimmt an, antwortet aber nicht | `protect` endet nach der Prüffrist mit `UNAVAILABLE`; die Bindung bleibt ungültig, auch wenn die Sitzung wieder antwortet | Integration | Bestätigung ohne Frist |
| U10 | `close` gleichzeitig mit einer Bestätigung | entweder gelingt `protect`, und der Ausschluss ist bis zum Ende der Transaktion `false`, oder `protect` ist `UNAVAILABLE` | Integration | Bestätigung und Freigabe ohne gegenseitigen Ausschluss |

U9 stellt die Frist über den Aufbau des Adapters klein; der Fall wartet nicht auf der Wanduhr.

**§3, Festlegungen** (F-2, F-5):

> `bind` wartet nicht: Hält ein Werkzeug den Ausschluss, scheitert es sofort und gibt frei, was es schon hält. Die
> Komposition macht daraus in slice-572 `PORT_UNAVAILABLE`. Die Schlüssel der Sperren bildet `AdvisoryLockKeys` in einem
> eigenen Namensraum, in dem Bindung, Schutz und Ausschluss denselben Schlüssel verwenden.
>
> `provenEmpty` teilt mit `inspect` das Lesen von Nachweis und Tabellen, nicht das Fehlerverhalten: Ein fehlender oder
> unvollständiger Nachweis ist `false` ohne Abbruch; allein ein Lesefehler der Datenbank bricht ab.

**§3, Tabelle der Dateien** (F-4, F-6):

| `tools/repo/ports/driven.tsv` | update | `blf-testing`, `module-use-store`, `ModuleUseStore`; dazu ein Lauf ohne den Adapter, der `make contract-test` rot macht |
| `docs/user/eigenen-adapter-schreiben.md` | update | Vertrag und zusätzliche Sitzung für eigene Persistenzadapter |

**§2** (F-6): Die Haken zu `referenzanwendung/` und zu Start und Verdrahtung streichen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| U2 bis U7 | geprüft, ohne Befund; sie decken die Rennen zwischen Verlust, Schutz und Ausschluss |
| Verklemmung | keine gefunden: Namen aufsteigend, geteilte Sperren vertragen sich, der Ausschluss wartet nicht |
| Vorgänger slice-771, Folge slice-572 | stimmen; `Basiskomposition.kt` ist nicht berührt |
| Startbedingung zu `blf-api` | stimmt: slice-280 ändert dort `Errors.kt`, slice-316 ergänzt `ArchivePolicy`; beide berühren den Signaturstand |
| Größe | passt in einen Slice; der in §4 genannte Schnitt nach Port und Vertrag ist sauber |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 4 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Zusage ohne Fall · Verhalten bei Belegung nicht festgelegt · Sammelzelle · Vertragsfall
nicht im Katalog · Abweichendes Fehlerverhalten nicht genannt · Haken ohne Gegenstand

## Verdikt

**Baubar:** ja, sobald die Wortlaute eingearbeitet sind und slice-771 in `done/` liegt. Eine Nachschau ist nicht nötig,
wenn sie unverändert übernommen werden.
