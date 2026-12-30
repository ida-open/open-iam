# Slice slice-616: Prozessbefehl `REQUEST_ASSIGNMENT` bauen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) ·
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) ·
[ADR-0040](../../adr/0040-governance-rollen-anfragen-funktionstrennung.md) ·
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) ·
[ADR-0208](../../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md)

**Berührte Spec-Stellen:** `SPEC-401` Nr. 1 bis 4 · `SPEC-310` Nr. 3 bis 6 · `SPEC-402` Nr. 7 c), f), h), i), Nr. 8 und
Nr. 9 h) · `SPEC-348` Nr. 11 · `SPEC-311` Nr. 3 und Nr. 5 e) · `SPEC-309` Nr. 8 c) · `SPEC-057` (`SEC-53`, `SEC-54`,
`SEC-59`, je der Teil zu Anfragen der Verarbeitung) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Prozess kann mit `REQUEST_ASSIGNMENT` eine Rolle beantragen. Der Antrag nennt als Antragsteller alle
Urheber, auch die der Stände, die er prüft, und keiner von ihnen entscheidet darüber.

**Bedrohung, im Wortlaut** (Grenze `ARC-004`, `SEC-53`): Eine Person ändert einen Stand, den der Antrag prüft, etwa ihre
Vorgesetzte oder eine frühere Zuweisung, und ein Prozess aus dem Ereignis einer anderen beantragt danach eine Rolle für
sie. Fehlt sie unter den Urhebern, könnte sie über den Antrag entscheiden oder ohne Genehmigungspflicht profitieren.

**Herkunft:** [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) nimmt die
Urheber der Stände, die der Antrag prüft (`SPEC-402` Nr. 7 f)), in §1 aus und übergibt sie diesem Slice. Der Befehl hat
keinen Handler, und kein offener Slice nannte ihn. `slice-380` §1 hatte ihn `open-iam-governance` zugeordnet, ohne
einen Slice zu nennen;
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) baut nur `AccessRequestPort` und
`AccessOffers`. Es gibt noch kein Release.

**Warum ein eigener Slice:** [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) hat
bereits drei Liefer-Punkte, und der Antrag prüft die Funktionstrennung, die erst
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) baut.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Umsetzung von `AccessRequestPort` und keine Anfragen von Principals —
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md).
- Keine Prüfung der Funktionstrennung selbst —
  [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md); dieser Slice ruft sie auf und liest
  die Zuweisungslagen dazu.
- Keine Anfrage auf einen Zugriff und keine der Art `REVOKE` — `SPEC-401` Nr. 1 schließt beide für Prozesse aus. Der
  Antrag liest deshalb keine Angebotslage; die in `SEC-53` (g) trägt
  [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md).
- Kein eigener Begriff von Genehmigungspflicht — Rechte an mehrfach genutzten Zielobjekten ergänzt
  [slice-612](slice-612-rechte-an-mehrfach-genutzten-zielobjekten-in-zuweisung-und-rollenfreigabe-pruefen.md) in der
  gemeinsamen Prüfung.
- Keine Lesungen der Auswertung (Regel, Felder, Pfade) —
  [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md); dieser Slice übernimmt
  ihre Urheber.
- Kein Aufruf aus einer Activity — [slice-297](slice-297-registrierte-prozess-activities-ausfuehren.md) bindet
  Activities an; der Handler führt `execute` dafür schon.
- Die übrigen Fälle aus `SEC-54` und `SEC-59` — sie betreffen Entzug und Ausnahmen für eigene Anfragen, nicht diesen
  Befehl (§6).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Befehl:** `REQUEST_ASSIGNMENT` legt eine Anfrage `ASSIGN` mit den Prüfungen nach `SPEC-310` Nr. 3 an, oder
      nichts. `requester.causes` umfasst die Urheber der Wirkung und aller geprüften Stände nach `SPEC-402` Nr. 7 f).
- [ ] **Anfrage der Verarbeitung:** Kein Urheber entscheidet über sie, niemand nimmt sie zurück, und ihre Ausführung
      prüft die Urheber erneut.
- [ ] **Nachweis:** Die Teile von `SEC-53`, `SEC-54` und `SEC-59` zu Anfragen der Verarbeitung laufen in
      `make e2e-embedded`, je mit roter Mutation.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] **E2E-Szenarien:** `POL-E2E-038`, `POL-E2E-042`, `POL-E2E-048` laufen vollständig in `make e2e-embedded`. Jeder
      Teilfall des Wortlauts hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je
      Teilfall eine Zelle, bevor der Slice nach `in-progress/` geht.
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
| `iam/application/open-iam-governance/src/main/` | neu | Handler als `ProcessCandidateCommandHandler` mit `prepare`, `apply` und `execute`; gemeinsamer Antragsweg mit `AccessRequestPort` aus slice-508; Lesen der geprüften Stände samt Urhebern; Entscheidung, Rücknahme und Ausführung für Anfragen der Verarbeitung |
| `iam/application/open-iam-governance/src/test/` | neu | Zellen A, U, S und E |
| `iam/application/open-iam-access/src/main/kotlin/io/github/pt9912/openiam/iam/access/AssignmentGate.kt` | Abgleich | Zuweisungslagen mit Urhebern lesen; Halter der Rolle bei offener Anfrage, soweit slice-508 ihn nicht schon anbindet |
| `iam/testing/open-iam-testing/` | update | Aufbau eines Befehls der Verarbeitung; die Ausnahme von `ARQ-SC-02` in `AccessRequestContract.kt` bleibt, weil der Port keinen solchen Antrag annimmt |
| `referenzanwendung/src/main/` (`Basiskomposition.kt`) | update | Handler und Felddeklaration binden |
| `referenzanwendung/src/durchstich/` | neu | Zellen D |
| `tools/repo/process-proof/` | update | Sollform, soweit `make process-proof-check` sie nennt |
| `docs/user/regelpakete.md`, `docs/user/zugriffe-verwalten.md` | update | Der Befehl gilt nicht mehr als „noch nicht verfügbar“; Anfragen eines Prozesses |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix, Beschreibung der neuen Fälle, Stempel aus den Läufen |

**Matrix nach Klassen** (Stufe U ist `make test`, D ist `make e2e-embedded`):

| Zelle | Klasse | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| A1 | Gültiger Antrag, mit und ohne `validFrom`/`validTo` | Anfrage `REQUESTED` samt Frist, Halter, Audit und Ereignis; keine Berechtigung gefragt | Berechtigung wird gefragt; Halter fehlt | U, D |
| A2 | Rolle ohne Ende zugewiesen; Anfrage `ASSIGN` offen | `NO_EFFECT`, nichts entsteht | `ASSIGNMENT_ALREADY_EXISTS` bzw. `ACCESS_REQUEST_DUPLICATE` | U |
| A3 | Rolle mit Ende zugewiesen; Anfrage beendet; offene `REVOKE` | Anfrage entsteht | jede Zuweisung bzw. jede Anfrage zählt | U |
| A4 | Eingaben: Begründung fehlt, leer, 1, 2000, 2001 Zeichen; Identität bzw. Rolle fehlt oder gehört einem anderen Mandanten | Code nach `SPEC-310` Nr. 3 a), keine Anfrage | Grenze um eins verschoben; fremder Mandant wird unterschieden | U |
| A5 | Nr. 3 b): Identität nicht zuweisbar, `PLANNED`, Art nicht zugelassen, Höchstdauer, Stufe `MANAGER` ohne wirksame Vorgesetzte | je Code; `PLANNED` zulässig | je Prüfung ausgelassen | U |
| A6 | Funktionstrennung: Konflikt; mit gültiger Ausnahme; Ausnahme von einem auslösenden Urheber genehmigt | `SOD_CONFLICT`; Anfrage; `OWN_ADVANTAGE_REJECTED` | Prüfung ausgelassen; Genehmigende der Ausnahme nicht verglichen | U |
| A7 | Zwei Hindernisse zugleich, je benachbartes Paar der Reihenfolge: Existenz, eigener Vorteil, `NO_EFFECT`, übrige Prüfungen | das frühere entscheidet | Paar vertauscht | U |
| A8 | Begünstigte ist Person eines auslösenden Urhebers, auch über Dienstidentität; Rolle mit und ohne Genehmigungspflicht | ohne: `OWN_ADVANTAGE_REJECTED`; mit: Anfrage | Genehmigungspflicht nicht gelesen; Vergleich über Principal statt Person | U, D |
| U1 | Urheber allein in `$id` der Identität | steht in `requester.causes` | Lesung ausgelassen | U |
| U2 | allein in der Position der Art der Identität | wie U1 | Lesung ausgelassen | U |
| U3 | allein in der Zuweisungslage der beantragten Rolle, auch nach Beenden | wie U1 | nur bestehende Zuweisungen zählen | U, D |
| U4 | allein in der Kantenmenge `identity_manager`, auch leer; allein in einer Position der Vorgesetzten | wie U1 | Kantenmenge bzw. Ziel ausgelassen | U, D |
| U5 | allein in der Zuweisungslage einer Rolle, die die Funktionstrennung liest, auch an einer anderen Identität der Person | wie U1 | nur die beantragte Rolle; nur die genannte Identität | U, D |
| U6 | Träger fehlt; Stand mit `unknown` | Ersatzmenge; `CAUSES_MISSING`, `FAILED`, keine Anfrage | fehlender Träger gilt als leer | U |
| U7 | Rolle, Ausnahme, offene Anfrage | bringen keine Urheber (`SPEC-402` Nr. 7 f) (1) bis (3)) | Urheber der Rolle vereinigt | U |
| S1 | Auslöser `ObjectChanged.v2`: Kandidaten O und N mit gleichen und mit verschiedenen Feldern | Wahl nach `SPEC-401` Nr. 4; genau eine Anfrage mit den Urhebern des gewählten | `prepare` schreibt; Urheber von N bei Wahl von O | U, D |
| S2 | Anderer Auslöser: `RelationChanged.v2` | Weg über `execute`, gleiche Prüfungen | `execute` prüft weniger als `prepare` | U |
| S3 | Wiederholung desselben Schritts nach Abbruch; gleichzeitiger Antrag eines Principals | genau eine Anfrage | `commandId` nicht deterministisch; Prüfung vor der Sperre | U, D |
| S4 | Handler nicht gebunden; falscher Feldtyp | Aktivierung `PROCESS_DEFINITION_INVALID` | Bindung nicht geprüft | U |
| S5 | Der Antrag scheitert auf N, O wäre zulässig, und danach folgt ein Entzug; ebenso ein eigener Vorteil bei gleichen Kandidaten (`SPEC-401` Nr. 4 k), Teil von R8 aus [slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)) | keine Anfrage, Audit `REJECTED_FALLBACK` mit `omitted`, die Rolle endet genau einmal | O wird ausgeführt; der Befehl ist vom Auslassen ausgenommen | U |
| E1 | Urheber entscheidet, auch über zweiten Principal und mit `onlyBy` oder `checked`; Unbeteiligte entscheidet | `FOUR_EYES_VIOLATION`; zulässig | nur der erste Urheber zählt; `onlyBy` nimmt aus | U, D |
| E2 | Rücknahme durch Urheber, Begünstigte, Dritte | `ACCESS_DENIED` | Urheber gilt als Antragsteller | U |
| E3 | Ausführung nach Genehmigung; inzwischen benötigt sie eine Ausnahme, die ein Urheber genehmigt hat | Zuweisung mit `origin.causes`; keine Zuweisung | Urheber gehen bei der Ausführung verloren | U |
| D1 | `SEC-53`: U beendet die eigene Rolle A bzw. setzt ihre Vorgesetzte, Prozess aus Vs Ereignis beantragt B für U; mit und ohne Genehmigungspflicht; Gegenprobe mit unbeteiligter X | Anfrage, über die U nicht entscheidet; `OWN_ADVANTAGE_REJECTED`; X zulässig | wie U3 bzw. U4 | D |
| D2 | `SEC-54`, `SEC-59`: Anfrage für die auslösende Person und eigene Entscheidung darüber | `OWN_ADVANTAGE_REJECTED` bzw. `FOUR_EYES_VIOLATION`, auditiert | wie E1 | D |

Die Satztabelle trägt der Planner vor `next` → `in-progress` hier ein, wenn die Schnittstellen aus
[slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) und
[slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) stehen.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md)
und [slice-509](slice-509-funktionstrennung-rezertifizierung-und-berichte-bauen.md) liegen in `done/`.
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liegt dann ebenfalls in
`done/`, weil `wave-005-iam` erst nach `wave-004-kern` öffnet; dasselbe gilt für
[slice-699](../in-progress/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md), auf
dessen Weiterlaufen S5 aufbaut.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Entscheidung und Ausführung der Anfragen der Verarbeitung gehen in einen eigenen
  Slice; bis dahin bindet die Komposition den Befehl nicht.
- `in-progress` → `open` (blockiert): Der Antrag prüft einen Stand, den `SPEC-402` Nr. 7 f) weder nennt noch ausnimmt;
  der Architect entscheidet.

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

- `SPEC-310` Nr. 3 stellt den eigenen Vorteil „nach der Existenz in a)“ und nennt danach `NO_EFFECT`; ob ungültige
  Eingaben aus a) vor dem eigenen Vorteil abgewiesen werden, sagt der Satz nicht. A7 lässt dieses Paar offen, bis der
  Architect es vor dem Start entscheidet — **Ausgang:** bei der Closure.
- `SEC-54` und `SEC-59` nennt kein anderer offener Slice; ihre übrigen Fälle haben noch keinen Träger —
  **Ausgang:** bei der Closure.
- Baut [slice-508](slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) den Antragsweg so, dass er
  einen handelnden Principal voraussetzt, entsteht hier ein zweiter Weg mit eigenen Prüfungen — **Ausgang:** bei der
  Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `open-iam-governance`,
`open-iam-testing` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-23, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/abschliessende-liste-unvollstaendig` (Stände, die der
Antrag prüft) und `BEO-ALL/szenario-der-nachweisliste-ohne-fall` (`SEC-54`, `SEC-59`).

Alle berührten Sub-Areas GF.
