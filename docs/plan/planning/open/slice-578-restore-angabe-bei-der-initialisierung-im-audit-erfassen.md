# Slice slice-578: Restore-Angabe bei der Initialisierung im Audit erfassen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle — die Closure-Bedingung ist die DoD. Er liegt vor Slices aus drei Wellen
([wave-005-iam, wave-014-nachtraege-am-kern](../in-progress/roadmap.md#nächste-wellen),
[wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md)); eine eigene Welle oder eine
Kante zwischen ihnen braucht er nicht.

**Bezug:** [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a) (Restore als
Audit-Ereignis je Mandant, ausgewiesene Lücke) ·
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)

**Berührte Spec-Stellen:** `SPEC-222` Nr. 2 c) bis e) und Nr. 5 a) bis d) und f) · `SPEC-352` Nr. 4 · `SPEC-428` Nr. 1,
Nr. 3 d) und g), Nr. 4 bis Nr. 6 · `SPEC-482` Nr. 5 und Nr. 6 · `SPEC-085` (`E2E-025` mit Restore-Angabe, `E2E-028` Teil
`restore`) — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-22.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Nennt der Betreiber beim Start einen Restore, erfasst die Initialisierung ihn vor jedem anderen Schreiben je
Mandant und für die Installation genau einmal im Audit, weist die Lücke in einem signierten Prüfpunkt aus und prüft
danach die Ketten. Eine Manipulation neben der Lücke bleibt ein Befund.

**Herkunft:** Die Verifikation von [slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)
(V-2) fand für diesen Teil von [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a)
keinen Slice, der ihn liefert. `RestoreNotice` und `AuditRecovery` stehen als Vertrag in `blf-api`; im Hauptcode setzt
sie nichts um, und keine Stelle erzeugt einen Prüfpunkt.

**Warum ein eigener, vorgezogener Slice:**
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) hat drei Liefer-Punkte und läuft nach
`wave-004-kern` ohne Kante zu
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md),
[slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md),
[slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md),
[slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md) und
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Diese fünf und
die auf 541 folgenden Teile, darunter
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), beschreiben Fälle mit
Restore-Angabe und brauchen eine Initialisierung, die sie entgegennimmt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Umsetzung von `FrameworkLifecycle` mit Zuständen, Frist und vollständigem Bericht — sie baut
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) auf dem hier gebauten Schritt.
- Keine weiteren Folgen des Restore nach `SPEC-428` Nr. 3 d) (Anforderungen, Öffnungen, Läufe, Kampagnen, Sperren,
  Zurückhalten von Aufträgen) — jeder Teilnehmer bringt sie mit seinem eigenen Slice in `applyRestore` mit; hier wird
  der Aufruf gebaut und am vorhandenen Teilnehmer der Betreiberbindung belegt.
- Kein Merkmal des Brokers — es entsteht mit dem Messaging-Adapter in
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).
- Keine Prüfpunkte nach Zeit oder Zahl und keine Aufbewahrung — sie trägt
  [slice-514](slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md), mit derselben
  Erzeugung.
- Keine Messung von RPO und RTO — sie trägt
  [slice-580](slice-580-wiederherstellung-der-datenhaltung-messen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Audit-Erfassung:** `AuditRecovery` hat in `blf-security` eine Umsetzung für Mandanten und Installation. Die
      Zellen R-1 bis R-6 und R-14 in §3 laufen in `make test`, R-4 und R-5 auch in `make integration-test`.
- [ ] **Initialisierung:** Der Start der Referenzanwendung nimmt die Restore-Angabe des Betreibers entgegen, erfasst sie
      vor jedem anderen Schreiben, ruft danach `applyRestore` der gebundenen Teilnehmer, wendet die Ablage an und
      liefert die Prüfung je Kette. Die Zellen R-7 bis R-11 laufen in `make test`.
- [ ] **Nachweis:** R-12 und R-13 laufen in `make e2e-embedded` mit eigenem Tag zu
      [LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a) neben dem aus
      slice-315; die Betreiberanleitung nennt, wie die Angabe übergeben wird.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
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
| `blf/core/blf-security/src/main/` (Paket `audit/chain`) | neu | Umsetzung von `AuditRecovery`, Erzeugung und Signatur eines Prüfpunkts |
| `blf/core/blf-engine/src/main/` | neu | Schritte d) und g) der Initialisierung mit `RestoreNotice` und Aufruf der Teilnehmer |
| `referenzanwendung/src/main/` (`komposition/`) | update | Angabe des Betreibers lesen, Schritt vor `IdentityArchiveStartup` binden |
| `blf/core/blf-security/src/test/`, `blf/core/blf-engine/src/test/`, `referenzanwendung/src/test/` | neu | R-1 bis R-11 und R-14 |
| Integrationseinheit der Persistenz | update | R-4 und R-5 auf PostgreSQL |
| `referenzanwendung/src/durchstich/` | neu | R-12 und R-13 |
| `docs/user/betrieb-restore.md`, `docs/referenzanwendung/` | update | Übergabe der Angabe in der Referenzanwendung |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md`, `stempel/` | update | neue Fälle, Matrix, Stempel aus den Läufen |

**Zellen** (r ist die `sequence` des jüngsten wiederhergestellten Prüfpunkts, L die `lastKnownSequence` des Betreibers,
S die Sekunden bis `restoredAt`, n die `sequence` des neuen Prüfpunkts):

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| R-1 | L angegeben, je unter, gleich und über r | n = max(r, L) + 1; bei L über r reicht `gap` von r + 1 bis L, `from` ist `occurredAt` des Kettenkopfs; Grenzen von `gap` bei L gleich und unter r nach der Festlegung aus §4 | n = r + 1 | Unit |
| R-2 | L fehlt; S je unter und über r | n = max(r, S) + 1, `toSequence` ist n - 1 | n aus r allein | Unit |
| R-3 | Restore eines Mandanten und der Installation | `AUDIT_RESTORE` trägt `restoreId`, Grenzen der Lücke und `headAuditId`, keine Inhalte; der Prüfpunkt ist mit dem Schlüssel des Geltungsraums signiert und als `AUDIT_CHECKPOINT` erfasst | `headAuditId` des neuen Ereignisses bzw. Schlüssel eines anderen Geltungsraums | Unit |
| R-4 | dieselbe `restoreId` zweimal nacheinander und in zwei Instanzen gleichzeitig; danach eine andere `restoreId` | je Kette genau ein Ereignis und ein Prüfpunkt mit `gap`; die andere `restoreId` wirkt erneut | Prüfung auf vorhandene `restoreId` ausgelassen bzw. ohne Sperre | Unit, Integration |
| R-5 | Signierer fällt nach dem Anfügen des Ereignisses aus; danach neuer Start | Ausgang des ersten Starts nach der Festlegung aus §4; am Ende je Kette genau ein Ereignis und ein Prüfpunkt mit `gap` | Ereignis ohne Prüfpunkt gilt als erledigt | Unit, Integration |
| R-6 | Prüfpunkt mit unzulässiger Zeichenkette nach `SPEC-222` Nr. 2 c) (F58 aus slice-558 §3, bisher slice-514) | `IllegalArgumentException` vor `sign`; der Signierer wird nicht gerufen, es entsteht weder Prüfpunkt noch `AUDIT_CHECKPOINT` | Prüfung nach `sign` | Unit |
| R-7 | Angabe mit L für einen von zwei Mandanten und für die Installation | aufsteigend nach `tenantId`, zuletzt die Installation; jede Kette rechnet mit ihrer Angabe, der andere Mandant ohne | L eines Mandanten für alle verwendet bzw. Installation zuerst | Unit |
| R-8 | Angabe, dazu eine archivierte Löschung und ein archivierter Vermerk | in jeder Kette steht `AUDIT_RESTORE` vor jedem Ereignis dieses Starts; `applyRestore` läuft danach und vor der Ablage | Ablage vor dem Schritt d) angewendet | Unit |
| R-9 | derselbe Bestand ohne Angabe | kein `AUDIT_RESTORE`, kein `applyRestore`, keine Prüfung im Ergebnis; Löschung und Vermerk wirken | Schritt d) ohne Angabe ausgeführt | Unit |
| R-10 | Lücke mit verlorenem Prüfpunkt; dazu ein Ereignis außerhalb der Lücke entfernt | ohne Entfernen `RESTORE_GAP` als `NOTICE` und kein `MANIPULATION`; mit Entfernen `CHAIN_BROKEN`; der Start gelingt in beiden Fällen, das Ergebnis führt je Kette eine Prüfung | Befund innerhalb des Mandanten als Lücke gewertet bzw. Start scheitert am Befund | Unit |
| R-11 | `applyRestore` eines Teilnehmers scheitert; danach neuer Start mit derselben Angabe | Fehler mit Code, keine Anfrage bedient; danach wirkt der Teilnehmer, und je Kette bleibt es bei einem Ereignis | Teilnehmer nach erfasster `restoreId` übersprungen | Unit |
| R-12 | `E2E-025` mit Restore-Angabe: PostgreSQL zurückgesetzt, Ablage behält ihren Stand und ist zuerst angehalten | zuerst `ARCHIVE_UNAVAILABLE` ohne bediente Anfrage; danach sind Löschung und Vermerk vor der ersten Anfrage wirksam, je Kette ein `AUDIT_RESTORE` trotz zweier Versuche, die Lücke ist ausgewiesen | Angabe beim zweiten Versuch verworfen bzw. doppelt erfasst | E2E |
| R-13 | `E2E-028`, Teil `restore`: zwei Instanzen mit derselben Angabe | beide starten; je Kette genau ein `AUDIT_RESTORE`; beide führen die Prüfung je Kette | wie R-4 | E2E |
| R-14 | Restore eines Mandanten und der Installation, je mit und ohne Observability-Adapter | je Prüfpunkt die Metrik `blf.audit.checkpoint` und ein Logeintrag `INFO` mit `sequence` und `tenant_id` bzw. `scope`, ohne Inhalte | Meldung ausgelassen bzw. ohne `sequence` | Unit |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Der Architect hat festgelegt oder bestätigt: was für eine Kette ohne Ereignis und
ohne Prüfpunkt gilt; welche Grenzen `gap` bei L gleich und unter r trägt; ob der Start scheitert oder der Prüfpunkt
nachgeholt wird, wenn der Signierer beim Prüfpunkt nach dem Restore ausfällt (`SPEC-222` Nr. 3 gegen Nr. 5 d)). R-1 und
R-5 bekommen danach ihre Erwartung.

**Start** (`next` → `in-progress`):
[slice-315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) liegt in `done/`, und kein Slice in
`in-progress/` ändert den Startweg der Referenzanwendung oder das Paket `audit/chain` von `blf-security`. Auf die
Closure von `wave-004-kern` wartet er nicht.

**Bindung nach außen:** Dieser Slice liegt in `done/`, bevor der Teil von slice-510 mit der Bestandsaufnahme,
[slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md),
[slice-535](slice-535-erlaubende-provisionierungsauftraege-nach-dem-restore-zurueckhalten-und-freigeben.md),
[slice-538](slice-538-vertrauensanker-widerruf-und-notfallentzug-bauen.md),
[slice-540](slice-540-trust-infrastruktur-neubewertung-und-schutzoperation-bauen.md),
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md),
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) oder
[slice-514](slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Erzeugung des Prüfpunkts verlangt eine Schemaänderung der
  Persistenz; dann trägt ein eigener Slice Erzeugung und Schema, und dieser behält Initialisierung und Nachweis.
- `in-progress` → `open` (blockiert): Ein Satz der berührten Stellen lässt zwei Lesarten zu; §6 nennt sie, und der
  Slice wartet auf den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die drei Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Offen sind die Werte einer Kette ohne Ereignis oder ohne Prüfpunkt, die Grenzen von `gap` bei L gleich und unter r und
  der Ausgang des Starts bei einem Signaturausfall nach dem Restore. Alle drei klärt der Architect vor `next/` (§4).
  — **Ausgang:** bei der Closure.
- [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md) und
  [slice-514](slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md) bauen auf
  Initialisierung und Prüfpunkt auf; ein anderer Zuschnitt dort verlangt einen Umbau. — **Ausgang:** bei der Closure.
- Der Slice liegt auf dem Weg zu mehreren anderen; verzögert er sich, wartet auch
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) samt den
  darauf folgenden slice-656 bis slice-660, slice-663, slice-666 und slice-667. — **Ausgang:** bei der Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-security`,
`blf-engine` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-22, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/benannt-statt-gebaut-ohne-traeger` (dieser Slice ist
der Träger zu V-2 der Verifikation von slice-315) und `BEO-ALL/tragende-stelle-ohne-fall` (jede Zelle mit roter
Mutation).

Alle berührten Sub-Areas GF.
