# Slice slice-792: Stände mit unbekannten Urhebern vorlegen und freigeben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** `wave-005-iam` ([Roadmap](../in-progress/roadmap.md#nächste-wellen)).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und m) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) und m) ·
[ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md).

**Berührte Spec-Stellen:** `SPEC-994` Nr. 2 bis 6 und 8 bis 11 (`CNF-01`, `-02`, `-04`, `-05`, `-06`, `-08`, `-09`) ·
`SPEC-348` Nr. 1, 5, 6, 8 und 12 · `SPEC-383` · `SPEC-386` Nr. 6 · `SPEC-389` · `SPEC-443` · `SPEC-123` · `SPEC-129` ·
`ARC-088` — gelesen, nicht geändert.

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

**Ziel:** `unknown` hat einen Ausgang: Zwei Personen sehen die Stände eines Gegenstands, deren Urheber unbekannt sind,
und bestätigen sie über `UnknownCausesPort`. Danach gelten beide als Urheber jeder Wirkung, die einen dieser Stände
liest.

**Schnitt** (2026-12-25, nach dem [Planreview](../../../reviews/2026-12-25-slice-562-plan-review.md), F-4): aus
[slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md),
der den Speichervertrag trägt.

**Welle:** Kein Slice der Welle 4 wartet hierauf. In `wave-005-iam` entstehen die Angaben zu Angeboten, Quellen und
Schutz, die die Vorschau zeigt. Der Nutzer hat die
Verschiebung nach Angabe des Koordinators am 2026-12-25 bestätigt.

**Entscheidung des Architects** (F-3; `SPEC-994` Nr. 3 und 6, der Text steht auf `main`): Der Kern liest Inhalt und
Betroffene über `StandContentSource`, einen Vertrag in `blf-api` je Modul, nicht je Art von Stand: Eine Kantenmenge
setzt sich aus Relationen, Ruheeinträgen und vorgemerkten Zugriffen zusammen, eine Schutzlage aus zwei Beiträgen. Fehlt
die Quelle eines komponierten Moduls, scheitert die Initialisierung; ist kein Modul der Art komponiert, bestätigt
niemand. Dieselbe Quelle nennt mit `stands` die Zuweisungs- und Verknüpfungslagen ohne eigenen Träger. `approve` hält
den Rechtezähler ausschließlich, ohne ihn zu erhöhen, und bestimmt die Stände danach neu.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Speichervertrag und kein Lesen ab Version (`CNF-03`) —
  [slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md).
- Keine Bindung in der Referenzanwendung, kein `CNF-07` und kein `CAU-E2E-22` —
  [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md).
- Kein Bestätigen des unbestimmten Werts selbst —
  [slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md).
- Kein Inhalt zu Angebot und Schutz aus dem führenden Modul: Angebote baut
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md), das Ende des
  Schutzes [slice-786](slice-786-ende-des-schutzes-eines-merkmals-festhalten.md). `CNF-02` stellt `unknown` über
  `StandCauseStore.unite` und den Inhalt über ein Double her.
- Keine Oberfläche und kein Lauf über viele Gegenstände —
  [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md) verlangt je Gegenstand eine Vorlage.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Sehen:** `list` und `preview` nennen allein Erlaubtes, und jeder Inhalt ist gezeigt oder die Vorschau endet (C1,
      C2, C8, C9, C12 bis C16).
- [ ] **Bestätigen:** `propose`, `approve`, `reject` und `withdraw` mit zwei Personen, Sperre und Audit (C1 bis C5,
      C10, C17).
- [ ] **Vorlage im Speicher:** höchstens eine offene je Gegenstand, je Mandant, gelöscht mit ihm (C6, C7, C11).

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
| `blf-api`: `UnknownCausesPort`, `StandContentSource`, Fehlercodes; `tools/repo/ports/driving.tsv`, `tools/repo/ports/signaturstand.txt` | neu / update | Port und Vertrag für die Inhalte |
| `blf-engine`: Anwendungsfall der Bestätigung | neu | Vorschau, Digest, Reihenfolge der Freigabe, Ausschlüsse, Audit |
| `DefaultAuthorizationStep.kt` in `blf-security`, `GrantPolicy` | update | `causes.confirm.approve` in `RESERVED`; Systemrolle nach `SPEC-348` |
| Tabelle der Vorlagen: Schemaressource, DDL-Stände, Löschung mit dem Mandanten, Weg für bestehende Datenbanken | neu / update | höchstens eine offene Vorlage je Gegenstand |
| `open-iam-access`, `open-iam-identity`: Umsetzung von `StandContentSource` | neu | Zuweisungen, vorgemerkte Zugriffe, Ruheeinträge, Verknüpfungen |
| Tests in `blf-engine`, `blf-security` und beiden IAM-Modulen; Vertragsfall des Ports in `blf-testing` | neu | Zellen der Matrix |
| Anwenderdokumentation unter `docs/user/` | update | In einem kleinen Mandanten bestätigt bei vielen Betroffenen niemand |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Größe:** Das Planreview nennt sie.

**Matrix nach Klassen** (Wortlaut der `CNF`-Fälle in `SPEC-994` Nr. 11; das Planreview ergänzt Teilfälle und
Mutationen):

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| C1 | `CNF-01`: Objekt mit jeder Art seiner Stände, darunter eine Position ohne eigenen Träger | jeder Stand ohne `unknown`, mit W, V und F; Rolle allein an eine Identität ohne V und F | Unit | wie `CNF-01` |
| C2 | `CNF-02`: Angebotslage und Schutzlage | bestätigt ohne Objekt; Betroffene ausgeschlossen | Unit | wie `CNF-02` |
| C3 | `CNF-04` am Double mit Haltepunkt: a) `approve` wartet am Rechtezähler; b) ein Prozessschritt hält zwischen dem Lesen eines Werts und dem Lesen seiner Urhebermenge an, während `approve` läuft; c) zwischen Vorlage und Freigabe entsteht ein neuer Stand mit `unknown`; d) zwei gleichzeitige Freigaben | a) und b) `approve` wartet, bis der Schritt endet, und der Schritt liest `unknown`; c) `CAUSES_CONFIRMATION_CHANGED`; d) eine gelingt | Unit | Rechtezähler geteilt; Stände vor der Sperre bestimmt; Digest vor der Sperre gebildet |
| C4 | `CNF-05`: Ausschlüsse der Personen und fehlende Rechte | `FOUR_EYES_VIOLATION` bzw. `ACCESS_DENIED`, je auditiert | Unit | je Prüfung: sie fehlt |
| C5 | `reject`, `withdraw`, danach `approve`; V gesperrt oder ausgetreten | `CAUSES_CONFIRMATION_INVALID`; bei V bleibt die Vorlage offen | Unit | Vorlage bleibt nach `reject` offen |
| C6 | `CNF-06`: dieselbe Kennung in zwei Mandanten; fremde Vorlage | B unverändert; `OBJECT_NOT_FOUND` bzw. ungültige Vorlage | Unit | Mandant nicht verglichen |
| C7 | zweite Vorlage zum selben Gegenstand, auch gleichzeitig | `CAUSES_CONFIRMATION_OPEN`, genau eine offen | Unit, Integration | Eindeutigkeit fehlt |
| C8 | `CNF-08`: Form der Anfrage je Gegenstand; Filter und Seiten von `list` | genau die erlaubten Gegenstände | Unit | wie `CNF-08` |
| C10 | Wiederholung mit derselben `commandId`; `approve` mit verändertem Inhalt | dieselbe Antwort; `CAUSES_CONFIRMATION_CHANGED`, Vorlage beendet | Unit | Handlung zweimal ausgeführt |
| C11 | Löschen des Mandanten; Rollback; Upgrade einer Datenbank ohne die Tabelle | keine Vorlage bleibt; nichts bestätigt; Bestand unverändert | Integration | Tabelle fehlt in der Löschung |
| C9 | `CNF-09`: Kantenmenge mit Relation, Ruheeintrag und vorgemerktem Zugriff aus zwei Quellen, in beiden Reihenfolgen der Bindung | alles gezeigt, gleicher `previewDigest` | Unit | allein die erste Quelle gefragt; Reihenfolge der Bindung im Digest |
| C12 | Identität der Einrichtung mit beendeter Zuweisung und mit Verknüpfung, je ohne Träger; eine zweite ohne Verknüpfung | beide gezeigt und bestätigt; eine Rolle ohne je bestandene Zuweisung und die fehlende Verknüpfung stehen nicht darin | Unit | `stands` nicht gerufen |
| C13 | `CNF-09`: Quelle eines komponierten Moduls fehlt; `Offers` mit `unknown` ohne komponiertes `open-iam-access`; Quelle fällt aus | `PORT_NOT_CONFIGURED` bei der Initialisierung; ebenso bei `preview`, `propose` und `approve`; Fehler, keine Vorschau | Unit | Ausfall oder fehlende Quelle gilt als leer |
| C14 | `CNF-09`: Aufrufer ohne Leserecht an einem von zwei Einträgen einer Quelle; an einem gezeigten Attribut mit `HIDE` und mit `DENY`, auch ungeschützt | `ACCESS_DENIED` ohne Teilinhalt | Unit | Eintrag still ausgelassen; `HIDE` lässt das Attribut weg; allein geschützte gefragt |
| C15 | `CNF-09`: dieselben Kennungen in A und B, dazu eine allein in B und eine unbekannte | unter A allein der Inhalt von A, für die beiden letzten leere Angaben | Unit | Quelle ohne Mandant |
| C16 | Schutzlage, die je eine der beiden Quellen nennt | geschützt, wenn eine sie nennt | Unit | allein die erste Quelle gefragt |
| C17 | Betroffener allein über einen vorgemerkten Zugriff; Betroffener allein über einen Wert des geschützten Attributs bzw. als Ende einer Beziehung der angebotenen Art, den keine Quelle nennt | je `FOUR_EYES_VIOLATION`; der Kern liest dafür allein die Identitäten der eigenen Person | Unit | `identities` nicht geprüft; Ausschluss allein nach `identities` |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-994` Nr. 2: Port, Seiten, höchstens eine offene | C7, C8 |
| Nr. 3: Vorschau und Digest; Inhalt aus Modulen | C1, C2, C10; C9, C12 bis C16 |
| ebenda: Umsetzung im führenden Modul, soweit es seine Daten noch nicht baut | Ausnahme: Angebote [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md), Ende des Schutzes [slice-786](slice-786-ende-des-schutzes-eines-merkmals-festhalten.md) |
| Nr. 4: Berechtigung | C4, C8, C14 |
| Nr. 5: zwei Personen | C2, C4, C5, C17 |
| Nr. 6: Reihenfolge der Freigabe, Rechtezähler ausschließlich (`SPEC-386` Nr. 6) | C3, C5, C10; die echte Sperre: Ausnahme, [slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md) |
| Nr. 7 | Ausnahme: [slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md) |
| Nr. 8: beide sind Urheber | C1; im Durchstich: Ausnahme, [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md) |
| Nr. 9: Audit und Mandant | C4, C5, C6, C11; Restore: Ausnahme, [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md) |
| Nr. 10: ohne Identitätsverwaltung | C4 |
| [ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md), Fitness Function (`make test`) | C1 bis C6, C8, C9; `CNF-03`: Ausnahme, [slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md) |
| DoD Sehen / Bestätigen / Vorlage im Speicher | C1, C2, C8, C9, C12 bis C16 / C1 bis C5, C10, C17 / C6, C7, C11 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Text des Architects zu `SPEC-994` Nr. 3 und 6
steht nach Freigabe durch den Nutzer seit dem 2026-12-25 auf `main`
([Review](../../../reviews/2026-12-25-spec-994-unbekannte-urheber-review.md)). Ein Planreview dieses Slice liegt vor und
ist eingearbeitet.

**Start** (`next` → `in-progress`):
[slice-562](../done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md)
liegt in `done/`. Kein Slice in `in-progress/` nennt in §3 `DefaultAuthorizationStep.kt` (Ort: die Pläne in
`in-progress/`). Der Nutzer gibt den Bau eigens frei.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor
[slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md) und
[slice-583](slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) beginnen.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Umsetzungen in den IAM-Modulen (C9, C12, C16) gehen als eigener Slice direkt
  danach, vor [slice-793](slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md).
- `in-progress` → `open` (blockiert): Zu einer Art von Stand nennt kein Modul Inhalt oder Betroffene; der Architect
  entscheidet.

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

- In einem kleinen Mandanten bleibt bei vielen Betroffenen niemand, der bestätigen darf. So ist es entschieden
  ([ADR-0131](../../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)) — **Ausgang:** bei der Closure.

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
`blf-security`, die Persistenz und zwei IAM-Module.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall`.

Alle berührten Sub-Areas GF.
