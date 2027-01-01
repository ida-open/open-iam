# Slice slice-802: Warten, wenn die Fachdomäne nicht antwortet

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:**
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), j) ·
[ADR-0233](../../adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md) ·
[ADR-0201](../../adr/0201-warten-auf-ein-belegtes-ziel.md)

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-165` · `SPEC-301` Nr. 6 a) (1) · `SPEC-674` Nr. 3
· `SPEC-675` Nr. 5 f) · `SPEC-677` Nr. 2 h), Nr. 4, Nr. 6 c) und d) und Nr. 9 e) · `SPEC-678` Nr. 1
· `SPEC-679` Nr. 2 und Nr. 3 · `SPEC-681` · `SPEC-682` (`PRV-CT-70`, `PRV-CT-222`, `PRV-CT-223`) · `SPEC-1004`.
Für W2 prüft der Architect den Speichervertrag in `SPEC-674` und `SPEC-679` (je Nr. 3) vor dem Bau.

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

**Ziel:** Eine Störung in der Fachdomäne hält einen Auftrag nur auf, solange sie dauert. Die Lesesicht zeigt, welche
Operationen eines offenen Auftrags gewirkt haben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht eine Zeitgrenze für eine hängende Rückfrage — die Entscheidung sagt sie nicht zu.
- Nicht `iam` — für `iam` gilt der bestehende Vertrag weiter.
- Nicht Rückrufe, deren Ausnahme schon geregelt ist, etwa `ConnectorAdmission` —
  [slice-690](slice-690-ausfall-der-quelle-fuer-zulassungen.md).
- Nicht der fehlende `ReleaseCheck` — [slice-803](slice-803-verlangte-vertraege-je-fachdomaene-pruefen.md).
- Nicht die Felder von `OrderSummary` —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md); hier entstehen die Regeln,
  nach denen `results` geschrieben wird.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Warten:** Antwortet eine Rückfrage nicht, wartet der Auftrag ohne verbrauchten Versuch und wird nach der
      Höchstwartezeit gemeldet (R-1 bis R-8, R-11, W1, W2, W4 bis W6).
- [ ] **Teilwirkung und Berechtigung:** `results` nennt je Operation den Ausgang, und eine Ausnahme aus
      `ProvisioningAuthority` ist `POLICY_UNAVAILABLE` (R-9, R-10, W3).
- [ ] **Anleitung:** Fachdomänen: wann eine Rückfrage werfen darf und was dann geschieht. Betreiber: Meldung, Metrik und
      `results` lesen.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel (`SPEC-542` Anm. 10 Nr. 6 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander auf
      dem
      Stand für `main`; §7 nennt je Target Exit und Commit (`SPEC-542` Anm. 10 Nr. 6 b)).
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

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/` <!-- d-check:ignore (geplante Datei) --> | update | Ausnahme je Rückfrage, Warten, Meldung, weiterer Versuch, Schreibregeln zu `results` |
| `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Verbrauch der Ausnahme für eine ausgebliebene Fachantwort nach dem Neustart erkennen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> und sein Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector | update | `PRV-CT-222`, `PRV-CT-223`, Zusatz zu `PRV-CT-70` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/auftraege-und-warteschlangen.md` | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `harness/sensors/`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix; Stempel schreibt allein der Lauf |

**Größe:** etwa zehn Kotlin-Dateien (Schätzung), 17 Zellen.

**Matrix nach Klassen**:

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| R-1 | `PRV-CT-222`: `ReleaseCheck` wirft, je Entzug, Erweiterung und Schutzmaßnahme | kein Schreibaufruf; `RETRYABLE` mit `DOMAIN_CHECK_FAILED`; keine Situation und keine Sperre der Ressource | Unit | Ausnahme gilt als `RELEASED`; Warten sperrt die Ressource |
| R-2 | mehr Übernahmen als beide Höchstzahlen zusammen | `RETRYABLE`, beide Zähler gleich, Abstand nie über 300 s | Unit | Ausnahme zählt als Versuch; als lesende Wiederholung |
| R-3 | danach: Antwort `RELEASED`; `WITHDRAWN`; neue Sollversion während des Wartens | alle `VERIFIED` ohne Entscheidung, `waitingSince` leer; `DISCARDED`; der alte `DISCARDED` | Unit | Ausnahme gilt als `WITHDRAWN` |
| R-4 | Antwort nach 20 s; nach mehr als 300 s | keine Meldung; je Auftrag genau eine, für die Schutzmaßnahme genau einmal `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; `SPEC-1004` zeigt das Alter, danach 0 | Unit | keine Meldung; Meldung je Übernahme |
| R-5 | zwei Operationen, die Rückfrage wirft vor der zweiten; zwei Zielaufrufe in einem `apply` | die zweite nicht gesendet, `attempts` 1, `results` nennt allein die erste mit `APPLIED`; danach wird allein die zweite gesendet | Unit | Rückfrage nur vor dem ersten Aufruf |
| R-6 | Ausgang des ersten Aufrufs unbekannt, das Lesen zeigt ihn nicht, dann wirft die Rückfrage | kein erneutes Senden; `calls`, Schreibsperre und `outcomeUnknown` bleiben | Unit | Warten leert `calls` |
| R-7 | Konflikt der Transaktion, auch abgefangen; abgefangener Fehler der Datenhaltung mit Antwort `RELEASED` | wiederholt mit einem Schreibaufruf; kein Schreibaufruf | Unit | Antwort `RELEASED` übernommen |
| R-8 | `RestrictionLedger` wirft; Auftrag in `HELD` | wie `ReleaseCheck`; bleibt `HELD` | Unit | Ausnahme beendet das Zurückhalten |
| R-9 | `PRV-CT-223`: `ProvisioningAuthority` wirft, je schreibend und lesend, für vorhandene und unbekannte Kennung | `POLICY_UNAVAILABLE`, nichts geschrieben oder geliefert, genau ein Audit-Ereignis | Unit | Ausnahme gilt als `ALLOW`; unbekannte Kennung ergibt `ACCESS_DENIED` |
| R-10 | `PRV-CT-223`, `PRV-CT-70`: drei Operationen; die zweite endet mit `REJECTED`, `UNKNOWN`, Absturz nach `PROCEED`, zwei Zielaufrufen mit gemischtem Ausgang | `FAILED`, `UNKNOWN`, `UNKNOWN`, `UNKNOWN`; die dritte fehlt; `decide` liefert dieselbe Liste; kein Feldwert, kein Mitglied, keine Kennung des Ziels; ein Lesen des Ziels ändert die Liste nicht | Unit | teilweise gewirkter Aufruf als `FAILED`; Lesen setzt `UNKNOWN` auf `APPLIED` |
| R-11 | synthetischer Personenname im Text jeder Ausnahme | steht in keinem Log, Audit und Fehler; je Übernahme genau ein Logeintrag `WARN` mit `tenant_id`, Fachdomäne, `orderId` und Namen des Vertrags | Unit | Text im Logeintrag; kein Eintrag; Vertrag fehlt |
| W1 | `RestoreHold.state` wirft; `split` wirft; je reiner Entzug, gemischter Auftrag, Erweiterung | reiner Entzug `VERIFIED`; vom gemischten allein der Entzug gesendet, danach `RETRYABLE` mit `DOMAIN_CHECK_FAILED`; die Erweiterung sendet nichts. Bei `split` läuft allein der reine Entzug | Unit | alle warten; Ausnahme gilt als `NONE` |
| W2 | drei Operationen, die Rückfrage wirft im letzten zulässigen Versuch vor der zweiten; zweiter Lauf: auch im weiteren Versuch vor der dritten | `VERIFIED` ohne Entscheidung; `QUARANTINED` mit `RETRIES_EXHAUSTED` | Unit | kein weiterer Versuch; beliebig viele, Verbrauch nach einer Mandantensperre verloren (siehe W2 unten) |
| W3 | `PRV-CT-223`: Operation mit `FAILED` erneut gesendet; Absturz darin; Absturz direkt nach dem Ende des Aufrufs | `UNKNOWN` während des Aufrufs und nach dem Absturz; nie ein fehlender Eintrag bei `outcomeUnknown = false`; eigener Lauf: `UNKNOWN` ohne `PROCEED` nach verlorener Lease ergibt keinen Eintrag | Unit | `FAILED` bleibt stehen; Ausgang in eigener Transaktion; Eintrag trotz verlorener Lease |
| W4 | `AttemptValues`; die Änderung wirkt, ist nicht `PERSISTED`; je selbst gesendet und vorgefunden; dann wirft `ReleaseCheck`, je auch bei nicht lesbarem Ziel | `reasonCode` bleibt `NOT_PERSISTED`, `waitingSince` unverändert | Unit | `DOMAIN_CHECK_FAILED`; `NOT_PERSISTED` bleibt nur nach eigenem Senden |
| W5 | `state` wirft dauernd bei zwei Aufträgen in `HELD` desselben Mandanten | beide `HELD`; je Höchstwartezeit ein Logeintrag `WARN` | Unit | kein Eintrag; je Arbeitslauf einer |
| W6 | Connector nennt `DOMAIN_CHECK_FAILED` in `reasonCodes` (`SPEC-678` Nr. 1) | `CONNECTOR_CONFIGURATION_INVALID` | Unit | allein `NOT_PERSISTED` ist vorbehalten |

**W2 mit ZL-13 aus [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md).** Ein Auftrag
außerhalb von `iam` hat mehrere Operationen. In Lauf A unterbricht je eine Mandantensperre die Schreibversuche 8 und 9.
In Lauf B bleibt nach einem Schreiben in Versuch 8 die Fachantwort aus. Nach der Antwort unterbricht eine
Mandantensperre Versuch 9. In beiden Läufen hebt der Test die letzte Sperre auf, lässt das Lesen vorübergehend
scheitern und startet den Worker neu. Er lädt jeweils `attempts = 9`, `retryAfterSuspension = true` und den Grund
des Lesefehlers. In Versuch 10 bleibt nach einem Schreiben erneut die Fachantwort aus. Nur A erhält nach der Antwort
Versuch 11. B endet mit `QUARANTINED` und `RETRIES_EXHAUSTED`. Die Gegenprobe entscheidet allein anhand des Zählers,
des Sperrkennzeichens und des letzten Grundes und behandelt beide Läufe gleich.

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-677` Nr. 2 h): Warten, Zähler, Meldung | R-1 bis R-5, W2 |
| Nr. 2 h), Nr. 9 e): `waitingSince`, `reasonCode` nach einem gewirkten Aufruf; Nr. 4 | R-3, W4 |
| `SPEC-677` Nr. 2 h) (4): Log | R-11, W5 |
| `SPEC-677` Nr. 6 c) und d): `RestoreHold`, `HELD` | W1, W5, R-8 |
| `SPEC-674` Nr. 3: Ausnahme aus `ProvisioningAuthority`; Text der Ausnahme | R-9; R-11 |
| `SPEC-675` Nr. 5 f): `outcomeUnknown`, `results` | R-5, R-6, R-10; Signatur: Ausnahme, [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) |
| `SPEC-301` Nr. 6 a) (1), `SPEC-674` und `SPEC-679` jeweils Nr. 3, `SPEC-677` Nr. 2 h) (2) — Verbrauch der Ausnahme nach Neustart | W2 mit ZL-13 |
| `SPEC-679` Nr. 2: Schreibregeln zu `results` | R-10, W3 |
| `SPEC-678` Nr. 1: vorbehaltener Grund | W6 |
| `SPEC-119` Nr. 3, `SPEC-165`, `SPEC-681`: Zustand, Code und Grund | R-1, R-2, W2 |
| `SPEC-1004` | R-4 |
| `PRV-CT-222` / `PRV-CT-223` | R-1 bis R-8, R-11, W1, W2, W4, W5 / R-9 bis R-11, W3 |
| [ADR-0233](../../adr/0233-rueckfrage-an-die-fachdomaene-ohne-antwort.md), Fitness Function: `RELEASED` oder `WITHDRAWN`; Zählen; Meldung; `RestoreHold`; letzter Versuch; `ALLOW`, je `make contract-test` | R-1, R-3; R-2; R-4; W1; W2; R-9 |
| DoD Warten / Teilwirkung und Berechtigung / Anleitung | R-1 bis R-8, R-11, W1, W2, W4 bis W6 / R-9, R-10, W3 / Review der Anleitung gegen `SPEC-677` Nr. 2 h) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md) liegt in `done/`, und mit ihm
[slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) (Lesesicht),
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) (Prüfung von `HELD`),
[slice-669](slice-669-werte-eines-auftrags-je-versuch-in-der-bibliothek.md) (`AttemptValues`),
[slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md),
[slice-688](slice-688-warten-auf-ein-belegtes-ziel.md) und
[slice-778](slice-778-auf-dauerhafte-speicherung-im-ziel-warten.md). Kein Zweig eines Slice in `in-progress/` ändert
gegenüber `main` `blf-provisioning`
(`git diff --name-only main...<zweig>`), und kein Plan dort nennt sie in §3. Der Nutzer hat den Bau noch nicht
freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-689](slice-689-zulassung-eines-connectors-durch-die-fachdomaene.md)
beginnt; kein Release der Bibliothek vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Teilwirkung und Berechtigung (R-9, R-10, W3) gehen als eigener Slice voraus.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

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

- Nach der Mandantensperre ist der Verbrauch der einmaligen Ausnahme aus dem letzten Grund allein nicht erkennbar.
  Der Architect klärt vor dem Bau, wie der Speichervertrag den Verbrauch bis zum Zurücksetzen des Zählers
  dauerhaft unterscheidbar macht (W2 mit ZL-13, Spezifikationsreview zu slice-788, F-1). **Ausgang** bei der Closure.
- Eine Rückfrage, die hängt statt zu werfen, hält den Arbeitslauf weiter auf; die Anleitung verlangt eine eigene
  Zeitgrenze der Fachdomäne — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert die
Provisionierungsbibliothek und `blf-testing`.

**Vorgelagert — offene Beobachtungen sichten:** Gesichtet am 2026-12-25, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`,
`BEO-ALL/aufrufer-oder-sperre-ohne-vertrag`.

Alle berührten Sub-Areas GF.
