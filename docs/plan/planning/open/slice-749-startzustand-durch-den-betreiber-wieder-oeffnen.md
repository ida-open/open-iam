# Slice slice-749: Startzustand durch den Betreiber wieder öffnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) d) ·
[ADR-0048](../../adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md)

**Berührte Spec-Stellen:** `SPEC-347` · `SPEC-355` · `SPEC-346` Nr. 4 b), Nr. 4 c), Nr. 10 und Nr. 11 · `SPEC-349` Nr. 3
bis Nr. 5 und Nr. 7 c) · `SPEC-428` Nr. 3 d) · `SPEC-101` · `GOV-E2E-018` · `SEC-40` — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Betreiber öffnet den Startzustand eines Mandanten befristet über `PrincipalBootstrapPort` und schließt ihn
wieder. Solange die Öffnung wirkt, gelingen direkte Änderungen der Zuordnungen ohne Zustimmung.

**Herkunft:** [slice-746](slice-746-zuordnungen-der-principals-aendern-und-aenderungen-zustimmen.md) schließt das
Wiederöffnen aus. Geprüft am 2026-12-24 in `open/`, `next/`, `in-progress/` und `done/`: Kein Slice baut den Port.
[slice-511](slice-511-providerneutrale-authentisierung-bauen.md) führte `SPEC-347` allein als zugeordnete Stelle,
[slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
entscheidet nur eine Lesart zu seiner Signatur.

**Ist, geprüft am Code von `main` am 2026-12-24:** Port und Typen stehen in `open-iam-api`, die Audit-Form
`PRINCIPAL_BOOTSTRAP_OPENING` und der Fehlercode in `blf-api`. `open-iam-identity` hat weder Umsetzung noch Tabelle. Der
Aufruf der Teilnehmer nach einem Restore (`InitializationParticipant.applyRestore`) besteht seit
[slice-578](../done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md). Die Anwenderdokumentation
beschreibt den Weg schon ([Startzustand](../../../user/autorisierung-einrichten.md#den-startzustand-wieder-öffnen)).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine direkte Änderung, keine Anforderung und kein Ende des Startzustands —
  [slice-746](slice-746-zuordnungen-der-principals-aendern-und-aenderungen-zustimmen.md) baut sie vorher; hier kommt
  allein die Öffnung als zweite Bedingung der direkten Änderung hinzu.
- Kein Entfall offener Anforderungen nach einem Restore — slice-746 baut ihn mit den Anforderungen. Kein
  Einschränkungsprotokoll —
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md); hier schließt
  der Restore allein die Öffnungen.
- Kein `FrameworkLifecycle` —
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md); der Schritt hängt am vorhandenen
  `applyRestore`.
- Kein Betriebsweg der Referenzanwendung, der den Port auslöst, und keine Prüfung ihrer Schnittstellen — sie kommen mit
  `wave-007-kompositionen`; bis dahin gibt es keine Schnittstelle für Principals.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Öffnen und Schließen:** `open` und `close` haben eine Umsetzung mit Datensatz und Audit in einer Transaktion.
- [ ] **Wirkung:** Eine direkte Änderung gelingt während der Öffnung und trägt sie im Ereignis; nach dem Ende, nach
      `close` und nach einem Restore mit Angabe gelingt sie nicht mehr.
- [ ] **Vertrag und Komposition:** Vertragsfälle laufen gegen Double und Umsetzung, der Fall der Gleichzeitigkeit nach
      `SPEC-349` Nr. 5 an PostgreSQL; die Referenzkomposition stellt den Port bereit, `GOV-E2E-018` ist dort belegt.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert Dateien unter `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die
      Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt vor dem Review zusätzlich einmal
      `make e2e-embedded`.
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
| `iam/application/open-iam-identity/src/main/` (Umsetzung von `PrincipalBootstrapPort`, `PrincipalRecords.kt`) | neu / update | Öffnen, Schließen, Zähler, Audit |
| `iam/application/open-iam-identity/src/main/` (Umsetzung von `PrincipalLinkPort` aus slice-746) | update | Öffnung als Bedingung der direkten Änderung; `reopened` und `openingUntil` im Ereignis |
| `iam/application/open-iam-identity/src/main/` (`IdentityInitializationPorts.kt` oder eigener Teilnehmer) | update / neu | `applyRestore` schließt die Öffnungen |
| `iam/application/open-iam-identity/src/main/resources/META-INF/open-iam/schema/open-iam-identity.yaml` | update | Tabelle `iam_principal_opening`, Schlüssel `opening_id` nach `tenant_id` |
| `iam/testing/open-iam-testing/src/main/` | neu | Vertrag des Ports und Double |
| `iam/application/open-iam-identity/src/test/` | update | Einheitsfälle, Vertragslauf |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Schema, Fall der Gleichzeitigkeit |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` | update | Port bereitstellen, Teilnehmer binden, abgeleitete Schemadatei |
| `referenzanwendung/src/durchstich/` | neu | `GOV-E2E-018` an zwei Instanzen |
| `docs/user/autorisierung-einrichten.md` | update | Abgleich des vorhandenen Abschnitts mit dem gebauten Verhalten; bei `PRINCIPAL_OPENING_INVALID` auch die ungültige Kennung nennen |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Zustandsraum:** Mandant (unbekannt, aktiv, gesperrt) · `openingId` (ungültig, neu, geführt mit gleichem oder anderem
`until`) · `until` gegen `now` · Öffnung (keine, offen, abgelaufen, geschlossen) · Weg des Endes (Zeit, `close`,
Restore mit und ohne Angabe). Rangfolge in `open`: Mandant vor Kennung vor Frist.

**Matrix:**

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O1 | `open` mit neuer Kennung, aktiver Mandant | Datensatz `OPEN` mit `openedAt`, ohne `closedAt`; ein Ereignis `OPENED` mit Kennung und `until`, `actor` `operator`; Zähler erhöht | Unit, Vertrag | Ereignis fehlt; Zähler bleibt |
| O2 | Mandant unbekannt; gesperrt; gesperrt und zugleich Kennung mit anderem `until` | `TENANT_UNKNOWN`; `TENANT_SUSPENDED` in beiden Fällen; kein Datensatz; kein Ereignis | Unit, Vertrag | Prüfung entfällt; Kennung vor dem Mandanten geprüft; Abweisung wegen des Mandanten erfasst |
| O3 | Kennung leer, 1, 64 und 65 Zeichen; je ein Zeichen außerhalb der Menge, auch Umlaut; ein einzelnes Surrogat; U+FFFF | 1 und 64 gelingen; sonst `PRINCIPAL_OPENING_INVALID`, ein Ereignis `REJECTED` mit `reasonCode`, `actor` `operator`, ohne `principalOpening`; kein Datensatz; die Kennung steht weder im Ereignis noch im Log | Unit, Vertrag | Grenze um eins verschoben; Buchstaben jeder Schrift zugelassen; Ereignis fehlt; `principalOpening` mit der ungültigen Kennung; Ersatzwert `invalid` |
| O4 | `until` gleich `now`, 1 µs danach, `now` + 24 h, 1 µs darüber, Vergangenheit; `now` auf ganzer Mikrosekunde: `now` + 900 ns, `now` + 24 h + 900 ns; `Instant.MAX` | `now` + 1 µs und `now` + 24 h gelingen; sonst `PRINCIPAL_OPENING_INVALID`, ein Ereignis `REJECTED`, kein Datensatz; `now` + 900 ns wird abgewiesen; `now` + 24 h + 900 ns gelingt und ist als `now` + 24 h gespeichert; `Instant.MAX` wird abgewiesen, Ereignis ohne `principalOpening` | Unit, Vertrag | `<` und `≤` vertauscht; Ereignis fehlt; Frist vor dem Kürzen geprüft; gerundet statt gekürzt |
| O5 | geführte Kennung mit gleichem `until`: offen, geschlossen, abgelaufen; Wiederholung mit demselben feineren `until` (Nanosekunden) | gespeicherter Stand, kein Ereignis, geschlossen bleibt geschlossen; derselbe gespeicherte Stand, die erste Rückgabe gleicht der zweiten in jedem Feld | Unit, Vertrag | Wiederholung öffnet erneut; Frist vor der Kennung geprüft; Vergleich mit dem ungekürzten Wert; Rückgabe mit ungekürztem `until` oder `openedAt` |
| O6 | geführte Kennung mit anderem `until`: offen, geschlossen, abgelaufen; dieselbe Kennung in einem zweiten Mandanten | `PRINCIPAL_OPENING_INVALID`, Datensatz gleich, ein Ereignis `REJECTED` mit der Kennung und dem übergebenen `until`; der zweite Mandant öffnet | Unit, Vertrag | `until` überschrieben; Suche ohne Mandant; Ereignis fehlt; Ereignis nennt das gespeicherte `until` |
| O7 | Audit scheitert bei `open`; bei `close` | Fehler, keine Öffnung; Fehler, Öffnung bleibt `OPEN` | Unit | Ereignis in eigener Transaktion |
| O8 | Das Schreiben des Ereignisses einer Abweisung scheitert | `PERSISTENCE_UNAVAILABLE`, nichts geändert (`SPEC-442` Nr. 3) | Unit | `PRINCIPAL_OPENING_INVALID` trotz Fehler |
| C1 | `close` bei keiner, einer und zwei offenen, dazu einer abgelaufenen und einer geschlossenen Öffnung | jede `OPEN` wird `CLOSED` mit `closedAt` und je einem Ereignis `CLOSED`; die geschlossene bleibt; ohne offene kein Ereignis | Unit, Vertrag | nur die erste geschlossen; abgelaufene ausgelassen |
| C2 | `close` im gesperrten Mandanten; ein zweiter Mandant mit offener Öffnung | geschlossen; der zweite bleibt offen | Unit, Vertrag | Prüfung auf aktiv; Schließen ohne Mandant |
| W1 | direkte Änderung nach Ende des Startzustands: ohne Öffnung, offen vor `until`, genau bei `until`, nach `close` | nur bei offener Öffnung vor `until` zulässig, sonst `PRINCIPAL_APPROVAL_REQUIRED` ohne Änderung | Unit | Zustand oder Zeit nicht geprüft; `≤` statt `<` |
| W2 | während der Öffnung: ohne Berechtigung; eigener Principal; Identität der eigenen Person | `ACCESS_DENIED`; `FOUR_EYES_VIOLATION` | Unit | Öffnung umgeht die Prüfung |
| W3 | während der Öffnung: Anforderung mit Zustimmung | gelingt wie ohne Öffnung | Unit | Anforderung während der Öffnung abgewiesen |
| W4 | Ereignis der direkten Änderung: in der Öffnung; im Startzustand ohne Öffnung | `reopened = true` und `openingUntil`; beide Felder fehlen | Unit | Felder vertauscht oder immer gesetzt |
| W5 | `close` und direkte Änderung gleichzeitig, beide Reihenfolgen | Änderung vor dem Commit von `close` oder `PRINCIPAL_APPROVAL_REQUIRED`; nie eine Änderung danach | Integration (PostgreSQL) | Öffnung vor der Sperre des Zählers gelesen |
| R1 | Restore mit Angabe: Stand mit offener, abgelaufener und geschlossener Öffnung in zwei Mandanten; zweiter Start mit derselben Angabe | offene und abgelaufene `CLOSED`, Ereignis nach `AUDIT_RESTORE` mit `actor` `restore`; der zweite Start erfasst nichts | Unit | Teilnehmer nicht gerufen; `actor` `operator` |
| R2 | Start ohne Angabe auf einem Stand mit offener Öffnung | sie wirkt bis `until` | Unit | jeder Start schließt |
| R3 | `open` nach dem Restore mit einer Kennung, die der Stand nicht führt | neue Öffnung mit Ereignis `OPENED` | Unit | `open` weist im Mandanten mit einer vom Restore geschlossenen Öffnung ab |
| E1 | `GOV-E2E-018` ohne den Teil zu Schnittstellen, an zwei Instanzen und nach Neustart | wie dort | E2E (`make e2e-embedded`) | Komposition bindet den Teilnehmer nicht; Öffnung nur im Speicher der Instanz |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-347` Nr. 1: Port ohne Sicherheitskontext, kein Teil anderer Ports | Port besteht; O1 ruft ihn ohne Kontext; kein Adapter im Diff, Review |
| `SPEC-347` Nr. 1: Auslöser absichern nennt die Anwenderdokumentation | [Text](../../../user/betrieb-restore.md#auslöser-des-betreibers-absichern) besteht; Review |
| `SPEC-347` Nr. 2 a) | O2 |
| `SPEC-347` Nr. 2 b) | O3, O5, O6 |
| `SPEC-347` Nr. 2 c), `SPEC-355` | O4 |
| `SPEC-347` Nr. 2 d) | O1, O7 |
| `SPEC-347` Nr. 2 e) | O2, O3, O4, O6, O8 |
| `SPEC-347` Nr. 3 | C1, C2, O7 |
| `SPEC-347` Nr. 4 | W1 bis W3, W5; in allen Instanzen E1 |
| `SPEC-347` Nr. 5 | W4 |
| `SPEC-347` Nr. 6: Ende, Neustart | W1, C1, E1 |
| `SPEC-347` Nr. 6: Restore mit und ohne Angabe, neue Öffnung | R1 bis R3 |
| `SPEC-347` Nr. 7, `SPEC-101` | Ausnahme: Voraussetzung und Grenze, kein Verhalten; Text besteht, Review |
| `SPEC-346` Nr. 4 b) und c) | W1, W2 |
| `SPEC-346` Nr. 10: Öffnung und Schließung erhöhen den Zähler | O1, C1, W5 |
| `SPEC-346` Nr. 11: Öffnungen entfallen mit dem Mandanten | Ausnahme: Das Löschen des Mandanten baut [slice-510](slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md); die Tabelle trägt `tenant_id` |
| `SPEC-349` Nr. 3 b) | O1, O3, O4, O6, C1, R1 |
| `SPEC-349` Nr. 4 | Tabelle im Schema; O6, Integration |
| `SPEC-349` Nr. 5, letzter Satz | W5 |
| `SPEC-349` Nr. 7 c) | O3, O5 |
| `SPEC-428` Nr. 3 d): Schließen vor anderem Schreiben | R1 |
| [LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h) mit Boundary und Negative zum Wiederöffnen | W1, W2, C2, E1 |
| `GOV-E2E-018`: Suche nach einer Operation an Schnittstellen, Mandantenkonfiguration und Regelpaket | Ausnahme: `wave-007-kompositionen` für Schnittstellen; der Teil zu Konfiguration und Regelpaket läuft in E1 |
| `SEC-40`: Teil zum Startzustand | W1, W2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): `SPEC-347` Nr. 2 e) steht auf `main`.

**Start** (`next` → `in-progress`):
[slice-746](slice-746-zuordnungen-der-principals-aendern-und-aenderungen-zustimmen.md) liegt in `done/`, bei einer
Teilung der Teil mit der direkten Änderung. Das Planreview liegt unter `docs/reviews/` und ist eingearbeitet, und der
Nutzer gibt den Bau eigens frei.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Port und Wirkung gehen mit `GOV-E2E-018` nicht in einem Review
  durch; der E2E-Fall wird ein eigener Slice.
- `in-progress` → `open` (blockiert): Der Aufruf der Teilnehmer nach einem Restore reicht für die Reihenfolge nach
  `SPEC-428` Nr. 3 d) nicht; der Architect entscheidet.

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

- **Erfasste Abweisungen:** `SPEC-347` verlangte das Ereignis ausdrücklich nur bei der Frist (Nr. 2 c)). Ob auch eine
  ungültige Kennung, ein anderes `until` und ein gesperrter Mandant erfasst werden und was das Ereignis bei einer
  ungültigen Kennung nennt, war offen. — **Ausgang:** entfallen, festgelegt in `SPEC-347` Nr. 2 e) und `SPEC-349` Nr. 3
  b).
- **Genauigkeit von `until`:** Der Speicher kürzt auf Mikrosekunden. Ob eine Wiederholung mit
  feinerem `until` ein anderer Wert ist, war offen. — **Ausgang:** entfallen, festgelegt in `SPEC-347` Nr. 2 b).
- **Schemadatei neben anderen Slices:** Weitere Slices ändern `open-iam-identity.yaml` und die abgeleiteten Schemas. Wer
  als Zweiter auf `main` geht, leitet neu ab und fährt die Integration. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-identity`, das
Testkit der IAM-Ports, die Fälle der Persistenz, die Referenzkomposition und eine Seite der Anwenderdokumentation.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-24, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (festgelegtes
Verhalten ohne Slice).

Alle berührten Sub-Areas GF.
