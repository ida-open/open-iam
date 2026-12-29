# Slice slice-562: Speichervertrag für die Bestätigung von Ständen mit unbekannten Urhebern

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) ·
[ADR-0158](../../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6.

**Berührte Spec-Stellen:** `SPEC-994` Nr. 1, 7 und 11 (`CNF-03`) · `SPEC-402` Nr. 2 (`CAUSES_CONFIRMATION`) und Nr. 7
b), d) und h) · `SPEC-441` Nr. 4 g) und Nr. 9 (`PERS-CT-29`) · `SPEC-457` Nr. 5 a) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-19; fortgeschrieben 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Speicher der Urhebermengen kennt den Ausgang aus `unknown`. Er nennt die Gegenstände und Stände, deren
Urheber unbekannt sind, sperrt sie für eine Bestätigung, ersetzt `unknown` durch die Bestätigenden und nennt sie. Wer
danach einen älteren Wert verwendet, liest weiter `unknown`.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-562-plan-review.md), F-4): Port,
Vorlage, Vorschau und Rechte trägt [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md),
die Bindung in der Referenzanwendung
[slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md). Kein Slice der Welle 4 wartet auf
sie; beide liegen in `wave-005-iam`, vom Nutzer nach Angabe des Koordinators am
2026-12-25 bestätigt. Bis dahin bleibt `unknown`
wie heute ohne Ausgang; ein Recht entsteht daraus nicht.

**Entscheidung des Architects** (F-1, F-2; `SPEC-441` Nr. 4 g) (7), der Text steht auf `main`): `StandCauseStore` erhält
`unknownSubjects` und `unknownStands`, dieses mit `members`, den Attributen und Relationsarten des Typs. `read` verlangt
`usedVersion` als Pflichtangabe; `null` heißt „aktueller Stand“. Fehlt der Träger einer Position und ist ihre
Ersatzmenge die von `$id`, gilt dessen `confirmedFrom`. Eine gemerkte Menge gilt je Version. Zuweisungs- und
Verknüpfungslagen ohne Träger nennt der Speicher nicht; sie ergänzt
[slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Driving Port, keine Vorschau, keine Vorlage, keine Rechte —
  [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md). Bis dahin ruft niemand `confirm`.
- Keine Bindung in der Referenzanwendung und kein `POL-E2E-003` —
  [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md).
- Die Stände selbst und die Ersatzmengen — `slice-061`, `slice-315`, `slice-566`,
  [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md) (`Offers`) und
  [slice-563](../in-progress/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) (`Protection`).
- Kein Bestätigen des unbestimmten Werts selbst —
  [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md), der `confirmers` aus diesem Slice liest.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Bestätigen:** `lockForConfirm`, `confirm` und `confirmers` in beiden Adaptern (B1 bis B5).
- [ ] **Finden:** Gegenstände und Stände mit `unknown`, auch ohne eigenen Träger (B6, B7).
- [ ] **Ab Version:** Eine Lesung einer älteren Version enthält `unknown` (B8, B9).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `StandCauseStore.kt` in `blf-api`, `tools/repo/ports/signaturstand.txt` | update | Operationen, `CauseSubject`; der Kommentar zu den Folgeteilen entfällt |
| `JdbcStandCauses.kt`, `PostgresStandCauseStore.kt`, `postgresql-base.yaml` | update | Sperre, Vergleich, Spalten für `confirmedFrom`, `confirmedBy` und das Finden von `unknown` |
| In-Memory-Persistenz und Vertragsfall zu `PERS-CT-29` in `blf-testing` | update | dieselben Fälle an beiden |
| DDL-Fixtures der Persistenz, `docs/referenzanwendung/registry-text-upgrade.md` und ein Upgrade-Target in `repo.mk` | update / neu | bestehende Datenbanken erhalten die Spalten |
| `ProcessStepEvaluation.kt`, `CandidateReads.kt` (`blf-engine`) | update | die verwendete Version an `read`; Schlüssel der gemerkten Menge mit Version |
| alle übrigen Aufrufer von `StandCauseStore.read` | update | `usedVersion` hat keinen Standardwert; wer den aktuellen Stand liest, übergibt `null` |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung, Stempel |

**Größe:** etwa 12 Kotlin-Dateien, davon 6 im Hauptcode.

**Matrix nach Klassen.** „Vertrag“ heißt: Double in `make test`, PostgreSQL in
`make integration-test-blf-persistence-postgresql`.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | `confirm` nach der Sperre an einem Träger mit `unknown` und W, je Art von Stand; daneben ein zweiter Träger desselben Objekts | W, V und F, kein `unknown`, Ursprung `CAUSES_CONFIRMATION`; der zweite unverändert | Vertrag | W entfernt; alle Träger des Objekts geändert |
| B2 | `lockForConfirm` mit Trägern in anderer Reihenfolge und einem fehlenden, je Art von Stand | jeder gesperrt; der fehlende mit seiner Ersatzmenge angelegt; Mengen unter der Sperre | Vertrag | fehlender mit leerer Menge; Menge vor der Sperre gelesen |
| B3 | offener `unite`, danach `lockForConfirm`; offene Sperre, danach `unite`, `insert`, `update` und `delete`; zwei gleichzeitige Sperren; gleichzeitiges Anlegen | die zweite Transaktion wartet; beim Anlegen `CONFLICT`; keine Angabe geht verloren | Vertrag | geteilte Sperre; Anlegen ohne Konflikt |
| B4 | `confirm` mit veraltetem `expected`; ohne Sperre in dieser Transaktion | `CONFLICT` ohne Schreiben; Programmfehler vor dem Schreiben | Vertrag | Schreiben ohne Vergleich |
| B5 | `confirmers` ohne Bestätigung, nach einer, nach zweien, über mehrere Träger | leer; genau die Bestätigenden, je einmal | Vertrag | nennt alle Einträge des Trägers |
| B6 | Gegenstände mit `unknown`: Objekt mit Träger, Objekt allein über die Ersatzmenge, Relationsart, Mitglied; daneben solche ohne `unknown`; `limit` 1 über alle Seiten; Identität der Einrichtung, bei der allein eine Zuweisungslage ohne Träger besteht | jeder genau einmal, in der festgelegten Reihenfolge; die übrigen fehlen; ihr Objekt steht in der Liste | Vertrag | allein eigene Träger; Reihenfolge nach Schlüsseltext |
| B7 | Stände eines Objekts: `$id`, Position mit und ohne Träger, mit und ohne Wert, Kantenmenge mit und ohne Träger; Zuweisungslage und `Link` je mit und ohne Träger; ein Mitglied außerhalb des Einrichtungsstands; nach B1 an allen; danach ein neuer `unite` mit `unknown` | genau die mit `unknown`; Zuweisungslage und `Link` allein mit Träger; das Mitglied außerhalb fehlt; danach keiner; danach dieser eine | Vertrag | Position ohne Träger fehlt; bestätigter Stand bleibt bestätigt; `members` nicht gelesen |
| B8 | `read` mit älterer, gleicher und neuerer Version als `confirmedFrom`, ohne Version, ohne Bestätigung; Position ohne eigenen Träger nach der Bestätigung von `$id`; Version zu einer Kantenmenge; Attribut außerhalb des Einrichtungsstands ohne Träger, nach der Bestätigung von `$id` mit älterer Version | allein die ältere bringt `unknown`; ohne eigenen Träger bringt die ältere als die von `$id` `unknown`; an der Kantenmenge Programmfehler; am Attribut außerhalb `OPERATION` ohne `unknown` | Vertrag | Version nicht verglichen; gleiche Version gilt als älter; `confirmedFrom` allein am eigenen Träger; `confirmedFrom` von `$id` gilt für jeden fehlenden Träger |
| B9 | `CNF-03`: Bestätigung über den Speicher; die Instanz zum Ereignis wählt O mit dem Wert aus Version e, eine andere N; je mit O zuerst und mit N zuerst ausgewertet; dazu ein Pfad, der auf das auslösende Objekt zurückführt; dazu O mit einem ausgerechneten Wert | O: `CAUSES_MISSING`, keine Rolle für P, in beiden Reihenfolgen, auch mit dem Pfad; der ausgerechnete Wert liest mit der Version seines Eintrags und bringt die Urheber des Eintrags mit; N: Zuweisung ohne `unknown` | Unit | die Engine übergibt die Version nicht; sie übergibt die gesperrte; Menge je Stand ohne Version gemerkt |
| B10 | zwei Mandanten mit denselben Kennungen; Rollback; Löschen des Objekts; `eraseTenant`; fremder Geltungsraum | getrennt; nichts bestätigt; Angaben entfallen mit dem Träger; `ScopeViolation` | Vertrag | Schreiben ohne Mandant |
| B11 | Upgrade einer Datenbank mit Trägern mit und ohne `unknown`, zweimal | Mengen unverändert, B6 findet dieselben Gegenstände; der zweite Lauf ändert nichts | Integration | bestehende Träger mit `unknown` fehlen in der Liste |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-441` Nr. 4 g) (6) und (7) | B1 bis B8, B10 |
| ebenda (7): Zuweisungs- und Verknüpfungslage ohne Träger ergänzt der Aufrufer | Ausnahme: [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) |
| ebenda: `null` allein beim aktuellen Stand; ausgerechneter Wert | B9; übrige Aufrufer: Review |
| `SPEC-457` Nr. 5 a): gemerkte Menge je Version | B9 |
| `SPEC-994` Nr. 1 Satz 1 und 2 | B1, B6, B7 |
| `SPEC-994` Nr. 7, `SPEC-402` Nr. 7 d) | B8, B9 |
| `SPEC-994` Nr. 2 bis 6, 8 bis 10; Nr. 6: Rechtezähler ausschließlich | Ausnahme: [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md); Rechtezähler C3 (`CNF-04`) |
| `PERS-CT-29`, Teil der Bestätigung | B1 bis B5, B10 |
| `CNF-03` | B9 |
| übrige `CNF`-Fälle, `CAU-E2E-22` | Ausnahme: `CNF-07` und `CAU-E2E-22` [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md), die anderen [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) |
| [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md), Fitness Function: Sperre, Vergleich, `confirmedFrom` | B2 bis B4, B8, B9; übrige Zeilen: Ausnahme, [slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) und [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md) |
| DoD Bestätigen / Finden / Ab Version | B1 bis B5, B10 / B6, B7, B11 / B8, B9 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-561](../done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
  und
[slice-563](../in-progress/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md)
liegen in `done/`: Sie ändern
`StandCauseStore.kt`, `JdbcStandCauses.kt` und die Arten von Stand. Der Text des Architects zu `SPEC-441` Nr. 4 g) (7)
steht nach Freigabe durch den Nutzer seit dem 2026-12-25 auf `main`
([Review](../../../reviews/2026-12-25-spec-994-unbekannte-urheber-review.md)). Kein Slice in `in-progress/` nennt in §3
`StandCauseStore.kt`, `postgresql-base.yaml` oder `ProcessStepEvaluation.kt` (Ort: die Pläne in `in-progress/`). Das
[Planreview](../../../reviews/2026-12-25-slice-562-plan-review.md) ist eingearbeitet, und der Nutzer hat den Bau nach
Angabe des Koordinators am 2026-12-25 freigegeben, nach slice-561 und slice-563.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-792](slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md) und
[slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) beginnen und bevor `wave-004-kern` schließt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Das Finden (B6, B7, B11) geht als eigener Slice direkt danach.
- `in-progress` → `open` (blockiert): Eine Art von Stand kommt hinzu, die `SPEC-994` Nr. 1 keinem Gegenstand zuordnet
  (Re-Evaluierungs-Trigger von [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)).

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- `unknownSubjects` liest über alle Objekte der Einrichtung; die Rückprüfung nennt den Plan der Abfrage auf
  PostgreSQL — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-api`, `blf-engine`,
die Persistenz und `blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
