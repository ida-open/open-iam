# Slice slice-798: Mandantenkontext und Mandantengrenze im E2E belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)

**Berührte Spec-Stellen:** `SPEC-085` (`E2E-010`, `E2E-020`) · `SPEC-300` · `SPEC-301` · `SPEC-302` · `SPEC-126` ·
`SPEC-123` · `SPEC-086` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** `E2E-020` läuft vollständig und `E2E-010` bis auf die Gleichheitsauswahl in der Basiskomposition mit
PostgreSQL.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die Gleichheitsauswahl aus `E2E-010` — [slice-797](slice-797-objekte-nach-gleichem-wert-auswaehlen.md) baut die
  Operation und trägt den Teilfall (Q18).
- Nicht die sieben Szenarien zu Typen, Mandanten und Pseudonymen aus
  [slice-707](slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) — sie liegen in einer anderen Welle.
- Nicht die weitere Komposition — [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Keine Änderung am Hauptcode; ein Befund geht als eigener Slice an die Stelle, die ihn verursacht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Mandantenkontext:** `E2E-020` läuft vollständig (M1 bis M7).
- [ ] **Mandantengrenze:** `E2E-010` läuft bis auf die Gleichheitsauswahl (T1 bis T5).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Der Diff ändert `referenzanwendung/`: Die Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`;
      §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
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
| `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/` (je eine neue Klasse zu `E2E-020` und `E2E-010`) | neu | M1 bis M7; T1 bis T5 |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Größe:** etwa drei Kotlin-Dateien (Schätzung), zwölf Zellen.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| M1 | `E2E-020`: Aufruf ohne `tenantId` | `TENANT_CONTEXT_MISSING` | E2E | fehlender Mandant fällt auf den einzigen bestehenden zurück |
| M2 | Kontext und Eingabe nennen verschiedene Mandanten | `TENANT_CONTEXT_AMBIGUOUS` | E2E | Mandant der Eingabe gilt |
| M3 | unbekannter Mandant | `TENANT_UNKNOWN` | E2E | Prüfung entfällt |
| M4 | Verwaltungskontext an einem Datenport | `TENANT_CONTEXT_MISSING` | E2E | Verwaltungskontext gilt für jeden Mandanten |
| M5 | A über `TenantRegistry` auf `SUSPENDED`, danach auf `ACTIVE`; Aufrufe in B vor, während und nach der Sperre | in A `TENANT_SUSPENDED`, danach gelingt derselbe Aufruf; in B nie abgewiesen | E2E | Sperre wirkt nicht; Sperre gilt für die Installation; Sperre bleibt nach der Aufhebung |
| M6 | Ereignis ohne `tenantId` am Nachrichteneingang | `TENANT_CONTEXT_MISSING` | E2E | Eingang nimmt den Mandanten des Consumers |
| M7 | Wirkung bei M1 bis M6 | keine Mutation, kein Ereignis, kein Auftrag; das Anweisungsprotokoll nennt keine mandantengebundene Tabelle | E2E | Prüfung nach dem ersten Lesen |
| T1 | `E2E-010`: aus A Lesen, Ändern und Löschen mit der Kennung eines Objekts aus B, je neben einer nicht vorhandenen Kennung | beide Antworten gleich | E2E | Mandant fehlt in der Abfrage des Objektspeichers; eigener Code für die fremde Kennung |
| T2 | aus A eine Relation auf ein Objekt in B; Ändern und Löschen der Relation in B | `RELATION_INVALID`; wie nicht vorhanden | E2E | Ziel ohne Mandanten gelesen |
| T3 | Bestand in B nach T1 und T2: Objekt, Relation, Regelpaket, Outbox-Ereignis | Versionen und Historie unverändert, kein Ereignis und kein Audit in B | E2E | Abweisung wird in der Kette von B erfasst |
| T4 | derselbe `@Unique`-Wert in A und in B, danach ein zweites Mal in A | gelingt; gelingt; `UNIQUENESS_VIOLATED` | E2E | Eindeutigkeit über Mandanten hinweg |
| T5 | Audit-Ketten von A und B | eigene Kettenwurzel; keine Kette nennt den anderen Mandanten | E2E | gemeinsame Kette |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `E2E-020`: sechs Aufrufe | M1 bis M6 |
| `E2E-020`: vor jedem Zugriff | M7 |
| `E2E-020`: nach der Aufhebung; Mandant B | M5 |
| `E2E-010`: Lesen, Ändern, Löschen | T1 |
| `E2E-010`: Gleichheitsauswahl | Ausnahme: [slice-797](slice-797-objekte-nach-gleichem-wert-auswaehlen.md), Q18 |
| `E2E-010`: Relation | T2 |
| `E2E-010`: B unverändert | T3 |
| `E2E-010`: `@Unique`-Wert; Ketten | T4; T5 |
| DoD Mandantenkontext / Mandantengrenze | M1 bis M7 / T1 bis T5 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Kein Vorgänger; der Slice ändert allein Testquellen. Der Nutzer hat
den Bau noch nicht freigegeben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): `E2E-020` und `E2E-010` trennen sich.
- `in-progress` → `open` (blockiert): Ein Szenario zeigt einen Fehler im Hauptcode; der Slice wartet auf dessen
  Korrektur.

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

- Teile beider Szenarien könnten schon belegt sein, ohne ihre Kennung zu tragen; dann bekommt der bestehende Fall den
  Tag statt eines zweiten — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert Tests der
Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
