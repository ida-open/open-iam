# Review-Report: Planreview slice-562 — 2026-12-25

**Review-Art:** Plan · **Gegenstand:** slice-562 auf `main` `ffcd48394`

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse; ein
> Pfad auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:** SPEC-994, SPEC-402 Nr. 7, SPEC-441 Nr. 4 g) und Nr. 9 (`PERS-CT-29`), SPEC-348, SPEC-123;
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m);
[ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md); Pläne slice-561, slice-563,
slice-583, slice-786; `AGENTS.md`.

**Verfahren:** nur gelesen. Kein Gate, kein Testlauf.

**Schon gebaut:** `StandCauseStore` mit `unite`, `read`, `recordSetup` und `eraseTenant` in beiden Adaptern, die drei
Aktionen `causes.*` in `blf-policy`, die Systemrolle im Autorisierungsschritt, `PrincipalIdentity.samePerson`. Vom Port,
vom Use Case, von der Vorlage, den Fehlercodes und der Sperre besteht nichts.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `list` ist mit dem festgelegten Port nicht baubar. `StandCauseStore` hat keine Operation, die Gegenstände mit `unknown` oder die Stände eines Gegenstands nennt. Ein Stand kann `unknown` auch ohne eigenen Träger tragen, über die Ersatzmenge. | SPEC-994 Nr. 1 und 2, SPEC-441 Nr. 4 g) | `StandCauseStore.kt` · „interface StandCauseStore“ | ja — `git grep` | Port unvollständig |
| F-2 | MEDIUM | `confirmedFrom` lässt sich speichern, aber nicht lesen. `read` nennt nur die Menge und kennt die verwendete Version nicht. Ohne sie vereinigt kein Leser `unknown` für eine ältere Version, und der Kandidat O gäbe P nach der Bestätigung die Rolle. | SPEC-994 Nr. 7, SPEC-402 Nr. 7 d), `CNF-03` | SPEC-441 Nr. 4 g) · „read“ | ja — `CNF-03` | Port unvollständig |
| F-3 | MEDIUM | Die Vorschau zeigt Ruheeinträge, vorgemerkte Zugriffe, Zuweisungen, Verknüpfungen, Angebote und den Schutz eines Merkmals. Sie gehören IAM-Modulen; `blf-engine` darf von keinem abhängen. Für Verknüpfung, Angebot und Schutz gibt es keinen Vertrag in `blf-api`, für die übrigen nur einen Teil der Angaben. Der Plan nennt das nicht. | SPEC-994 Nr. 3 und 5 b), SPEC-061 | Plan §3, Dateitabelle · `blf-engine` | ja — `make architecture-check` | Vertrag fehlt |
| F-4 | MEDIUM | Zu groß: Speichervertrag, Port mit sechs Operationen und acht Fallgruppen, Komposition mit neuer Rolle und dazu das fremde Szenario `POL-E2E-003`. Matrix und Satztabelle fehlen. | Modul 5, Ziel-Form Slice | Plan §2, §3 | ja — Review | Zu groß |
| F-5 | MEDIUM | Die Ablage fehlt im Plan: neue Spalten an `blf_stand_cause`, eine Tabelle für die Vorlage mit höchstens einer offenen je Gegenstand, ihre Schemaressource, die Löschung mit dem Mandanten, die DDL-Stände und der Weg für bestehende Datenbanken. | SPEC-256, SPEC-441 Nr. 4 d) | Plan §3; `postgresql-base.yaml` · „blf_stand_cause“ | ja — `make integration-test` | Schreibweg übersehen |
| F-6 | LOW | §6 verlangt für `CNF-04` PostgreSQL, die Spezifikation `make test`. Die echte Sperre belegt `PERS-CT-29` am Adapter; `CNF-04` prüft die Reihenfolge im Use Case am Double. | SPEC-994 Nr. 11 | Plan §6 | nein — Review | Teststufe widersprüchlich |

## Schnitt

| Slice | Inhalt | Start |
|---|---|---|
| slice-562 (`wave-004-kern`) | Speichervertrag: Gegenstände und Stände mit `unknown`, Sperre, Bestätigen, Bestätigende, Lesen ab Version; `PERS-CT-29`, `CNF-03` | nach slice-561, slice-563 und Antwort auf Frage 1 |
| neu (R): „Stände mit unbekannten Urhebern vorlegen und freigeben“ | Port, Use Case, Vorlage, Vorschau, Rechte, Ausschlüsse, Audit; `CNF-01`, `-02`, `-04`, `-05`, `-06`, `-08` | nach slice-562 und Antwort auf Frage 2; eigenes Planreview |
| neu (S): „Bestätigung in der Referenzanwendung“ | `SystemRoleProvider`, Bindung, `CNF-07`, `CAU-E2E-22`, Anwenderdokumentation; `POL-E2E-003`, wenn er als erster bindet | nach R; eigenes Planreview |

**Welle für R und S:** Kein Slice der Welle 4 wartet auf sie; slice-786, slice-535 und slice-591 liegen in Welle 5,
slice-583 in Welle 14. Ich empfehle `wave-005-iam`, vor slice-786: Dort entstehen die Angaben zu Angeboten, Quellen und
Schutz, die die Vorschau zeigt. Bis dahin bleibt `unknown` wie heute ohne Ausgang; ein Recht entsteht daraus nicht. Die
Verschiebung entscheidet der Nutzer mit dem Planner.

## Fragen an den Architect

1. **Vor slice-562:** Welche Operationen ergänzt `StandCauseStore`? Empfehlung, SPEC-441 Nr. 4 g):

   ```text
   unknownSubjects(tx, tenantId, after?: CauseSubject, limit): List<CauseSubject>
   unknownStands(tx, tenantId, subject: CauseSubject): List<StandKey>
   read(tx, tenantId, stand: StandKey, usedVersion?): CauseSet
   ```

   > (7) `unknownSubjects` nennt jeden Gegenstand nach SPEC-994 Nr. 1 mit mindestens einem Stand, dessen Menge `unknown`
   > trägt, in der Reihenfolge nach SPEC-994 Nr. 2; `unknownStands` nennt diese Stände. Beide zählen Stände ohne
   > eigenen Träger über ihre Ersatzmenge mit. `read` mit `usedVersion` vereinigt `unknown`, wenn der Träger
   > `confirmedFrom` führt und `usedVersion` davor liegt; ohne `usedVersion` gilt der aktuelle Stand.

2. **Vor R:** Woher erhält der Kern Inhalt und Betroffene der Stände, die IAM-Module führen? Empfehlung: ein Vertrag in
   `blf-api`, den das führende Modul je Art von Stand umsetzt und die Komposition bindet, wie `EffectiveRoleSource`:

   > `StandContentSource` liefert zu einem `StandKey` den zu zeigenden Inhalt in kanonischer Form, die Fragen nach dem
   > Leserecht je gezeigter Datenart und die Identitäten nach SPEC-994 Nr. 5 b). Fehlt zu einer Art, an der `unknown`
   > steht, die Umsetzung, enden `preview`, `propose` und `approve` mit `PORT_NOT_CONFIGURED`; niemand bestätigt
   > Ungesehenes.

## Wortlaute für slice-562

**§1, Ziel:** ersetzen

> **Ziel:** Der Speicher der Urhebermengen kennt den Ausgang aus `unknown`. Er nennt die Gegenstände und Stände, deren
> Urheber unbekannt sind, sperrt sie für eine Bestätigung, ersetzt `unknown` durch die Bestätigenden und nennt sie. Wer
> danach einen älteren Wert verwendet, liest weiter `unknown`.

**§1, Ausschlüsse, neu:**

> - Kein Driving Port, keine Vorschau, keine Vorlage, keine Rechte — R. Bis dahin ruft niemand `confirm`.
> - Keine Bindung in der Referenzanwendung und kein `POL-E2E-003` — S.

**§2, Liefer-Punkte:** ersetzen

> - [ ] **Bestätigen:** `lockForConfirm`, `confirm` und `confirmers` in beiden Adaptern (B1 bis B5).
> - [ ] **Finden:** Gegenstände und Stände mit `unknown`, auch ohne eigenen Träger (B6, B7).
> - [ ] **Ab Version:** Eine Lesung einer älteren Version enthält `unknown` (B8, B9).

**§3, Dateitabelle:** ersetzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `StandCauseStore.kt` in `blf-api`, `tools/repo/ports/signaturstand.txt` | update | Operationen, `CauseSubject`; der Kommentar zu den Folgeteilen entfällt |
| `JdbcStandCauses.kt`, `PostgresStandCauseStore.kt`, `postgresql-base.yaml` | update | Sperre, Vergleich, Spalten für `confirmedFrom`, `confirmedBy` und das Finden von `unknown` |
| In-Memory-Persistenz und Vertragsfall zu `PERS-CT-29` in `blf-testing` | update | dieselben Fälle an beiden |
| DDL-Fixtures der Persistenz, `docs/referenzanwendung/registry-text-upgrade.md` und ein Upgrade-Target | update / neu | bestehende Datenbanken erhalten die Spalten |
| `ProcessStepEvaluation.kt`, `CandidateReads.kt` (`blf-engine`) | update | die verwendete Version an `read` |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung, Stempel |

**§3, Größe:** „etwa 12 Kotlin-Dateien, davon 6 im Hauptcode“.

**§3, Matrix:** neu. „Vertrag“ heißt: Double in `make test`, PostgreSQL in
`make integration-test-blf-persistence-postgresql`.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | `confirm` nach der Sperre an einem Träger mit `unknown` und W, je Art von Stand; daneben ein zweiter Träger desselben Objekts | W, V und F, kein `unknown`, Ursprung `CAUSES_CONFIRMATION`; der zweite unverändert | Vertrag | W entfernt; alle Träger des Objekts geändert |
| B2 | `lockForConfirm` mit Trägern in anderer Reihenfolge und einem fehlenden, je Art von Stand | jeder gesperrt; der fehlende mit seiner Ersatzmenge angelegt; Mengen unter der Sperre | Vertrag | fehlender mit leerer Menge; Menge vor der Sperre gelesen |
| B3 | offener `unite`, danach `lockForConfirm`; offene Sperre, danach `unite`, `insert`, `update` und `delete`; zwei gleichzeitige Sperren; gleichzeitiges Anlegen | die zweite Transaktion wartet; beim Anlegen `CONFLICT`; keine Angabe geht verloren | Vertrag | geteilte Sperre; Anlegen ohne Konflikt |
| B4 | `confirm` mit veraltetem `expected`; ohne Sperre in dieser Transaktion | `CONFLICT` ohne Schreiben; Programmfehler vor dem Schreiben | Vertrag | Schreiben ohne Vergleich |
| B5 | `confirmers` ohne Bestätigung, nach einer, nach zweien, über mehrere Träger | leer; genau die Bestätigenden, je einmal | Vertrag | nennt alle Einträge des Trägers |
| B6 | Gegenstände mit `unknown`: Objekt mit Träger, Objekt allein über die Ersatzmenge, Relationsart, Mitglied; daneben solche ohne `unknown`; `limit` 1 über alle Seiten | jeder genau einmal, in der festgelegten Reihenfolge; die übrigen fehlen | Vertrag | allein eigene Träger; Reihenfolge nach Schlüsseltext |
| B7 | Stände eines Objekts: `$id`, Position mit und ohne Träger, Kantenmenge, Zuweisungslage, `Link`; nach B1 an allen; danach ein neuer `unite` mit `unknown` | genau die mit `unknown`; danach keiner; danach dieser eine | Vertrag | Position ohne Träger fehlt; bestätigter Stand bleibt bestätigt |
| B8 | `read` mit älterer, gleicher und neuerer Version als `confirmedFrom`, ohne Version, ohne Bestätigung | allein die ältere bringt `unknown` | Vertrag | Version nicht verglichen; gleiche Version gilt als älter |
| B9 | `CNF-03`: Bestätigung über den Speicher; die Instanz zum Ereignis wählt O mit dem Wert aus Version e, eine andere N | O: `CAUSES_MISSING`, keine Rolle für P; N: Zuweisung ohne `unknown` | Unit | die Engine übergibt die Version nicht; sie übergibt die gesperrte |
| B10 | zwei Mandanten mit denselben Kennungen; Rollback; Löschen des Objekts; `eraseTenant`; fremder Geltungsraum | getrennt; nichts bestätigt; Angaben entfallen mit dem Träger; `ScopeViolation` | Vertrag | Schreiben ohne Mandant |
| B11 | Upgrade einer Datenbank mit Trägern mit und ohne `unknown`, zweimal | Mengen unverändert, B6 findet dieselben Gegenstände; der zweite Lauf ändert nichts | Integration | bestehende Träger mit `unknown` fehlen in der Liste |

**§3, Satztabelle:**

| Satz | Ausgang |
|---|---|
| SPEC-441 Nr. 4 g) (6), (7) | B1 bis B8, B10 |
| SPEC-994 Nr. 1 Satz 1 und 2 | B1, B6, B7 |
| SPEC-994 Nr. 7, SPEC-402 Nr. 7 d) | B8, B9 |
| SPEC-994 Nr. 2 bis 6, 8 bis 10 | Ausnahme: R |
| `PERS-CT-29`, Teil der Bestätigung | B1 bis B5, B10 |
| `CNF-03` | B9 |
| übrige `CNF`-Fälle, `CAU-E2E-22` | Ausnahme: `CNF-07` und `CAU-E2E-22` S, die anderen R |
| DoD Bestätigen / Finden / Ab Version | B1 bis B5, B10 / B6, B7, B11 / B8, B9 |

**§4, Start:**

> slice-561 und slice-563 liegen in `done/`: Sie ändern `StandCauseStore.kt`, `JdbcStandCauses.kt` und die Arten von
> Stand.
> Der Architect hat Frage 1 beantwortet, und die Sätze stehen in der Spezifikation. Kein Slice in `in-progress/` nennt
> in §3 `StandCauseStore.kt`, `postgresql-base.yaml` oder `ProcessStepEvaluation.kt` (Ort: die Pläne in `in-progress/`).
> Der Nutzer gibt den Bau frei.

**§6:** Risiko ersetzen durch „`unknownSubjects` liest über alle Objekte der Einrichtung; die Rückprüfung nennt den Plan
der Abfrage auf PostgreSQL — **Ausgang:** bei der Closure“.

**Andere Pläne:** slice-583: Vorgänger bleibt slice-562 (`confirmers`) und kommt R hinzu. slice-786: Start nach S statt
slice-562 (`CAU-E2E-21` e)). slice-535 und slice-591: „slice-562“ beim `SystemRoleProvider` durch S ersetzen. slice-563:
Verweis zu `CNF-02` auf R. `wave-004-kern` und Roadmap nach der Entscheidung zur Welle.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| [ADR-0131](../plan/adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) gegen SPEC-994 | stimmen überein; beide lassen F-1 bis F-3 offen, kein Widerspruch |
| Lastenheft | kein Change Request nötig; geändert werden allein Verträge |
| Rechte und Systemrolle | Aktionen stehen im Modell; `causes.confirm.approve` in `RESERVED` und `GrantPolicy` gehört zu R |
| `CNF-02` ohne gebaute Angebote | über `StandCauseStore.unite` herstellbar, wie der Plan sagt |
| Laufende Zweige | keine Berührung; slice-280 ändert DDL-Stände und liegt vor slice-561 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen:** Port unvollständig (F-1, F-2) · Vertrag fehlt · Zu groß · Schreibweg übersehen · Teststufe
widersprüchlich

F-1 und F-2 sind dieselbe Klasse. Geprüft ist jede Operation, die SPEC-994 am Speicher braucht: finden, sperren,
bestätigen, Bestätigende nennen, ab Version lesen; die erste und die letzte fehlen.

## Verdikt

**Baubar:** in der heutigen Fassung nein. Geschnitten ja, sobald F-1, F-2, F-4 und F-5 eingearbeitet sind, der Architect
Frage 1 beantwortet hat, slice-561 und slice-563 in `done/` liegen und der Nutzer den Bau freigibt. Eine Nachschau ist
für slice-562 nicht nötig, wenn die Wortlaute unverändert übernommen werden und der Architect der Empfehlung folgt.
