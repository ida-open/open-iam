# Review-Report: Planreview slice-448 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-448 auf `main` `2c653cfc4`, gegen `542b907ef` abgeglichen;
Zweige slice-280 `2607c6921`, slice-434 `9a57481d9`, slice-782 `2c653cfc4`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** slice-558 §3 (F49, F51, F53, F62, F63, F64); SPEC-382 Nr. 1 h), SPEC-128, SPEC-532 Anm. 7,
SPEC-402 Nr. 1, SPEC-204 Nr. 2, SPEC-004 i), SPEC-239 Nr. 5, SPEC-501 Nr. 7, SPEC-366 Nr. 3, SPEC-483 Nr. 9, SPEC-341
Nr. 10; [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md); `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** fast der ganze Hauptcode. Offen ist dort allein `objectId` an `Resource`.

| Nummer | Hauptcode | Fälle |
|---|---|---|
| 2 (F51) | `typeId` geprüft, `objectId` nicht | anzugleichen |
| 4 (F53) | erfüllt | `EvaluationRequest` fehlt, Tags fehlen |
| 13 (F62) | nichts zu tun | bleiben ohne Tag |
| 14 (F63) | erfüllt | Muster des Falls zu eng, Tags fehlen |
| 15 (F64) | erfüllt | KDoc überholt, `COMPLETED` mit Systemakteur fehlt |
| 18 (F49) | erfüllt | Prüfung erfasst 14 Ports statt aller |

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Plan hat keine Matrix. Er verweist auf slice-558 und verlangt, die Dateien je Nummer erst „vor dem Code“ zu nennen. Dass vom Hauptcode nur eine Prüfung fehlt, steht nirgends. | Modul 5, Ziel-Form Slice | Plan §3 | ja — `git grep` | Matrix fehlt |
| F-2 | MEDIUM | Nr. 13 lässt offen, ob die vier Fälle entfallen. Entfallen sie, bleiben die früheren Konstruktoren in `Audit.kt` ohne Lauf, und die gemessene Abdeckung von `blf-api` sinkt; außerdem braucht jeder Fall einen Eintrag in „Fall → Ziel“, den der Plan nicht führt. F62 erlaubt, sie ohne Tag zu lassen. Das ist ohne Änderung erreicht. | F62, [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md) | Plan §2, Nr. 13 | ja — `make coverage-check` | Offene Wahl |
| F-3 | LOW | Die Startbedingungen stammen aus der Zeit vor dem Schnitt. `SPEC-441` und die Fälle zu `PERS-CT-12` trug slice-571, er liegt in `done/`. slice-434 und slice-440 berühren den Rest nicht. Gemeinsam ist allein `ErrorCodeTest.kt` mit slice-280. | Plan §1, Schnitt | Plan §4 | ja — `git diff main...slice-280` | Unnötige Bedingung |
| F-4 | LOW | Eine Liste `PORTS` gibt es nicht; sie heißt `PORTS_MIT_VOREINSTELLUNGSSATZ`. Eine von Hand geführte Liste verliert den nächsten Port. Dieselbe Klasse ermittelt schon alle öffentlichen Interfaces (`publicInterfaces()`). | F49 | `JavaCallersTest.java` | ja — P1 | Liste statt Bestand |

## Wortlaute

**§1, Ziel,** davor einfügen:

> **Rest dieses Slice:** Nr. 2, 4, 14, 15 und 18. Der Hauptcode erfüllt die Festlegungen bis auf die Prüfung von
> `objectId` an `Resource`; sonst ändern sich Fälle, KDocs und Tags. Nr. 13 ist erfüllt: Die vier Fälle bleiben ohne
> Tag, und ihre KDocs nennen den Grund (F62). Kein Fall entfällt.

**§2, Angleichung:** ersetzen

> - [ ] **Angleichung:** Jede Zelle aus §3 hat ihren Fall mit dem genannten Tag und wird unter ihrer Mutation rot; kein
>       KDoc dieser Fälle nennt die Festlegung noch als offen oder als „gilt so im Code“.

**§3, Matrix:** neu

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| N2 | `Resource` je Art: `typeId` und `objectId` je vorhanden und fehlend, 24 Formen; Tag `SPEC-382` Nr. 1 h) an beiden Fällen, `SPEC-383` entfällt | bilden lassen sich allein `OBJECT` mit beiden, `NEW` mit Typ und mit oder ohne Objekt, `ALL_OF_TYPE` und `ANY_OF_TYPE` allein mit Typ, `TENANT` und `RECORD` ohne beide; sonst `IllegalArgumentException` | Unit | Prüfung von `objectId` bei `ALL_OF_TYPE` entfernt; Pflicht bei `OBJECT` entfernt; bei `NEW` verlangt |
| N4 | Textform von `ValidationRequest`, `EvaluationRequest` mit `change`, `AttributeQuery`, `UndeterminedPreview` mit gesetztem Wert und Digest; Tag `SPEC-128` | weder Wert noch `previewDigest` | Unit | je Typ die Textform der Datenklasse; bei `EvaluationRequest` die von `ProposedChange` |
| N14a | `CauseSet` in anderer Reihenfolge, mit anderem `unknown`; Tag `SPEC-402` Nr. 1 | gleich; ungleich | Unit | Vergleich als Liste; `unknown` nicht verglichen |
| N14b | jeder Name von `ErrorCode` gegen genau `[A-Z][A-Z0-9_]*`, dazu Proben `X1`, `X_` und `1X`, `x`, `X-`; Meldung einer `BlfException` ohne eigene; Tag `SPEC-204` Nr. 2 | jeder Name passt; Proben passen bzw. passen nicht; Meldung ist der Name | Unit | Muster des Falls auf `[A-Z][A-Z_]*[A-Z]` zurückgesetzt; Meldung leer |
| N14c | Auftrag aus einer Aktivierung mit fremdem und mit gleichem Paket; Tag `SPEC-004` i) | `IllegalArgumentException`; bildet sich | Unit | Prüfung entfernt; jede Aktivierung abgewiesen |
| N15a | `grantId` bei `TARGET_APPLY`, `MIGRATION` und bei den vier übrigen Phasen; Tag `SPEC-239` Nr. 5 | wirft; bildet sich | Unit | Bedingung entfernt; `grantId` überall abgewiesen |
| N15b | Verweisentfernung mit Systemakteur bei `STARTED`, `COMPLETED` und `REJECTED`; Kontofreigabe bei `EXECUTED` und `REJECTED`; Tags `SPEC-501` Nr. 7 a), `SPEC-483` Nr. 9 d) | wirft bei `STARTED`, `COMPLETED` und `EXECUTED`; `REJECTED` trägt ihn | Unit | allein `STARTED` geprüft; Systemakteur auch bei `REJECTED` verboten |
| N15c | Suchwert nach Änderung des Eingabe- und des Ausgabepuffers; Ausgang außerhalb von `EXECUTED` und `REJECTED`; Tags `SPEC-366` Nr. 3 e) und c) | unverändert; wirft | Unit | Kopie entfernt; Ausgang ungeprüft |
| P1 | jedes Interface aus `publicInterfaces()`; Gegenprobe: ein gestelltes Interface des Testquellsatzes mit Voreinstellung; Tag `SPEC-341` Nr. 10 | kein Befund; Gegenprobe genau ein Befund | Unit | Voreinstellung an einem Parameter von `SourcePortRuns`; Prüfung liest `DefaultImpls` nicht |

**§3, Dateitabelle:** ersetzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `Authorization.kt` (`blf-api`) | update | N2: Prüfung und KDoc an `Resource` |
| `ResourceTest`, `EntryTypesTest`, `CauseSetTest`, `ErrorCodeTest`, `RecalculationJobTest`, `AuditIdentityChangesTest`, `AuditSourceAndTargetChangesTest` (`blf-api`) | update | N2 bis N15c |
| `JavaCallersTest.java` und ein gestelltes Interface (`open-iam-api`, Testquellsatz) | update / neu | P1; Klassenkommentar und `PORTS_MIT_VOREINSTELLUNGSSATZ` entfallen für diesen Fall |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix, Stempel aus den Läufen |

**§3, Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-382` Nr. 1 h): Form je Art | N2; `PolicyRequest` gebaut (`PolicyRequestTest`) |
| `SPEC-128`: Textform der vier Typen | N4 |
| `SPEC-402` Nr. 1 / `SPEC-204` Nr. 2 / `SPEC-004` i) | N14a / N14b / N14c |
| `SPEC-204` Nr. 2: `make usability-check` | Ausnahme: das Target ist nicht gebaut |
| F64 | N15a bis N15c |
| `SPEC-341` Nr. 10 | P1 |
| F62 | keine Zelle: keine Zusage, vier Fälle ohne Tag |

**§4, Start:**

> Keine offene Bedingung; slice-545, slice-419 und slice-558 liegen in `done/`. Der Nutzer gibt den Bau frei. slice-280
> ergänzt `ErrorCodeTest.kt`: Wer als Zweiter auf `main` geht, gleicht die Datei ab. Jede Änderung am Hauptquelltext von
> `blf-api` macht die Stempel aller Einheiten ungültig, die das Modul lesen; laufende Zweige fahren sie nach ihrem Merge
> neu. Deshalb geht dieser Slice in einem Stück auf `main`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Aufrufer von `Resource` | im gelesenen Bestand bildet nur `ResourceTest` eine künftig unzulässige Form; das Lesen eines Modells weist `objectId` außerhalb von `OBJECT` schon vorher ab |
| Gespeicherte Fragen (`CommandRecordJson`) | lesen allein, was `Resource` beim Schreiben schon war; kein Aufrufer schrieb eine unzulässige Form |
| Voreinstellungen in `open-iam-api` | ich habe keine an einer Operation gefunden; P1 dürfte ohne Änderung am Hauptcode grün sein |
| slice-446, slice-782, slice-743 | keine gemeinsame Datei |
| Größe | eine Datei im Hauptcode, 8 Testdateien, ein Lauf |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen:** Matrix fehlt · Offene Wahl · Unnötige Bedingung · Liste statt Bestand

## Verdikt

**Baubar:** ja, sofort, sobald F-1 und F-2 eingearbeitet sind und der Nutzer den Bau freigibt. Eine Nachschau ist nicht
nötig, wenn die Wortlaute unverändert übernommen werden.
