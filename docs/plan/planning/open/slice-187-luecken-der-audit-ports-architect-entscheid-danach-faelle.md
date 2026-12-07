# Slice slice-187: Lücken der Audit-Ports: Architect-Entscheid, danach Fälle

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:**
[LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit);
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität);
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) (Scope);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-458` · `SPEC-207` · `SPEC-222` · `SPEC-482` · `SPEC-441` · `SPEC-304` · `SPEC-299`

**Verantwortlich:** —

**Autor:** Claude Code (Planner). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Lücken, die `slice-136` bei den Audit-Ports benannt statt gebaut hat, stehen in der Spezifikation fest,
und Typen, Doubles und Fälle von `AuditKeyProvider`, `AuditVerifier` und `AuditChainStore` folgen ihr, soweit die
Festlegung am Port sichtbar ist. Gewählt sind heute die Formen in Klammern; der Architect bestätigt oder legt anders
fest:

- **G-2** `AuditSigningKey.publicKey`: Typ und Kodierung (`java.security.PublicKey`); Vorschlag: die Form in
  `SPEC-458`.
- **G-3** Form der Signatur von `ECDSA_P256` (`SPEC-207` sagt „losgelöste Signatur“): der Fall nimmt DER und `r‖s` als
  gültig; die Prüfoperation braucht eine Form.
- **G-6** `ChainVerification.result` bei Befunden nur der Schwere `NOTICE` (`SPEC-222` Nr. 4 g): `OK` oder `FINDINGS`;
  die Szenarien prüfen heute allein `FINDINGS` bei `MANIPULATION`.
- **G-8** Kennungen `AKP-CT-04` und `ISO-01` des Ports `audit-key`: in `SPEC-458` Nr. 5 aufnehmen oder streichen, und
  `AuditKeyProvider` in die Liste der Isolationsfälle von `SPEC-304` Nr. 1 aufnehmen (Verifikation V-5).
- **G-9** Reihenfolge von `InitializationReport.auditVerification` (`SPEC-482` Nr. 5): die Szenarien vergleichen nach
  `tenantId`; Vorschlag: die Ordnung des Restore (`SPEC-222` Nr. 5) auch für den Bericht.
- **G-10** `AuditChainStore.records` mit einem `after`, das die Kette nicht führt (`SPEC-441` Nr. 7 a)): `SPEC-481`
  Nr. 3 verlangt dafür `SCHEMA_VALIDATION_FAILED`, das der Port nur erkennt, wenn `records` es unterscheidbar macht;
  danach ein Fall in `PERS-CT` von `audit-chain-store`.
- **G-11** Art der Ausnahme von `AuditKeyProvider.sign` für einen unbekannten und für den Schlüssel eines anderen
  Geltungsraums (`SPEC-304` Nr. 1 „wie nicht vorhanden“, `SPEC-458` ohne Fehlercode): ob die Fälle die beiden gleich
  antworten lassen.
- **G-185-1** Kennungen der Szenarien der fünf Driving Ports (`SPEC-102`, `SPEC-299` Nr. 2 b)), die `slice-185` wählt;
  Vorschlag: Zeilen in `SPEC-299` Nr. 6.

- **Rest aus `slice-186`** (SPEC-301 Nr. 4): Feldform von `tenantChange` bei `TENANT_CHANGE` mit `REJECTED`
  im Installationsaudit für nicht vorhandene oder ungültig bezeichnete Mandanten. Der Architect entscheidet, ob die
  Gruppe fehlt oder welche Angaben ohne Mandantensatz stehen. Die Feldform für Ereignisse eines vorhandenen
  Mandanten bleibt beschrieben. Die API von `slice-186` kann die Installationsabweisung ohne Zustandsgruppe tragen.

- **Rest aus `slice-237`** (SPEC-341 Nr. 3, SPEC-340 Nr. 2): exakte `organisation.transition`-Codes und
  Feldkombinationen für die vier Organisationsaktionen. Die Festlegung ordnet `linkRef` der Relation oder einer
  der vier Stellungen zu, nennt das Bezugsobjekt je Ruheeintrag und die zulässigen Angaben bei Abweisung
  verwalteter Schreibversuche. Die Audit-Feldform darf keine Namen, Begründungen oder Quelleninhalte führen.
  Für `PSEUDONYMIZATION_RUN` ist außerdem der genaue `outcome` beim Ende in Quarantäne mit der Form eines
  etwaigen `reasonCode` festzulegen (SPEC-241 Nr. 2 c), SPEC-123 d), SPEC-484 Nr. 4). SPEC-239 Nr. 7 b)
  bindet `EXECUTED` für das gesonderte Migrationsende in `REIDENTIFICATION`.

- **Rest aus `slice-238`:** Für `source.releasedBy` bleibt die Audit-Serialisierung des Principal-Paars oder
  zusätzlicher Identitätsfelder festzulegen (SPEC-366 Nr. 3 a), SPEC-360 Nr. 7). Für die Optionals von
  `sourceRun` und `inventory` sind Codekatalog, Feldkombinationen je Übergang und `sourceRun` bei
  `SOURCE_VALUES_READ` offen. Festzulegen sind die Audit-Teilmenge von `holdReasons` und `counts` aus dem
  Quellenbericht, `windowStart` sowie Darstellung und Präsenz des kontobezogenen Suchwerts
  (SPEC-366 Nr. 3 b), SPEC-359 Nr. 10, SPEC-364 Nr. 5). Für `targetChange` fehlen vollständige Übergangscodes,
  die Herkunft von `state` und die Feldkombinationen je Aktion und Ergebnis, insbesondere bei Abweisung und
  Restore. Der ausgeführte Code `APPROVE` bindet `derivationId` (SPEC-408 Nr. 4 und 9). Offen ist, ob der
  Audit-Vertrag bei einer erfolgreichen Freigabe weitere Codes verwendet. Beim abgewiesenen Wiederaufnahme-Paar
  steht `subjectId` mit
  `FOUR_EYES_VIOLATION` fest (SPEC-408 Nr. 7 d) (6)); der genaue Audit-Übergangscode dieser Abweisung ist offen.
  Vorläufige Audit-Kodierungen sind bei `slice-238` ausgeschlossen.

**Geprüft vor dem Schnitt, nicht doppelt getragen:** `slice-173` (Einstiegs-Ports), `slice-169` (Tresor und
Schlüsselsatz) und `slice-176` (Rückführung und Ablage) tragen keine dieser Lücken; kein Slice in `open/` nennt
`AuditSigningKey`, `ChainVerification.result` oder `AuditChainStore.records` als Gegenstand einer Lücke. G-1 und G-7
trägt `slice-185` bzw. `slice-186`; G-4 und G-5 sind keine Lücke bzw. folgenlos.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Festlegung selbst — sie ist eine Änderung der Spezifikation und gehört dem Architect; dieser Slice ändert keine
  Stelle der Spezifikation und startet erst, wenn sie auf `main` liegt.
- Die Szenarien der fünf Driving Ports — `slice-185`; die Felder von `AuditEvent` — `slice-186`
  und `slice-236` bis `slice-238`.
- Umsetzung in `blf-security` und Prüfoperation — `wave-004-kern`.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Lücken G-2, G-3, G-6, G-8, G-9, G-10, G-11 und G-185-1 stehen in der Spezifikation fest
      (Entscheid des Architect). Die in §1 übernommenen Audit-Fragen zur Installationsabweisung, Organisation,
      zum Laufende in Quarantäne sowie zu Quellen, Bestandsaufnahme und Zieländerung sind entschieden.
      Typen, Doubles und Fälle folgen den Festlegungen; was am Port nicht sichtbar ist, steht als
      Teil-Vermerk.
- [ ] Je Festlegung ein Fall mit einer Verletzung, die ihn und nur die Fälle färbt, die dieselbe Zusage prüfen
      (`AKP-CT`, Szenarien von `auditVerification`, `PERS-CT` von `audit-chain-store`).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` | update (Architect) | die Festlegungen; nicht dieser Lauf |
| `blf/ports/blf-api/src/main` | update | Typ von `AuditSigningKey.publicKey`, `ChainVerification`, Rückgabe von `AuditChainStore.records`, soweit die Festlegung sie ändert |
| `blf/testing/blf-testing/src/main`, `src/test` | update | Fälle `AKP-CT`, Szenarien `FLC-SC`, `PERS-CT`; Doubles und Katalog der Verletzungen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Welche Datei ein Entscheid berührt, ergänzt der Implementer nach der Festlegung; fällt eine Lücke ohne Wirkung am Port
aus, steht sie als Teil-Vermerk.


**G-10 festgelegt.** `SPEC-441` Nr. 7 a) bestimmt die neutrale Ausnahme `AuditCursorNotFound` für nicht
in der Kette geführte Cursor. `SPEC-481` Nr. 3 ordnet den Lesezugriff nach den Zugangsprüfungen ein und
bildet die Ausnahme auf `SCHEMA_VALIDATION_FAILED` ab. `318755f4` ist der geprüfte Textstand.
`make gates` endete auf diesem Commit mit Exit 0.
[Spec-Review](../../../reviews/2026-12-07-slice-187-spec-review-g10.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-187-spec-review-g10-r2.md).

**G-8, G-9 und G-11 festgelegt.** `SPEC-458` und `SPEC-304` führen die Schlüsselzustände und den Isolationsfall.
`SPEC-482` Nr. 5 ordnet Restore-Befunde nach der UTF-8-Bytefolge der Mandantenkennungen; die Installation folgt.
`SPEC-458` Nr. 3 und der Fall `AKP-CT-02` verlangen eine identische neutrale Abweisung für fremde und unbekannte
Schlüssel. Der geprüfte Textstand `75b7567c` bestand `make gates` mit 514 Vertragsfällen.
[Spec-Review](../../../reviews/2026-12-07-slice-187-spec-review-routine.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-187-spec-review-routine-r2.md).

**G-185-1 festgelegt.** Die 14 in `slice-185` verifizierten Driving-Fälle stehen in `SPEC-481` Nr. 7,
`SPEC-482` Nr. 9, `SPEC-300` Nr. 2 e) und `SPEC-480` Nr. 6 f). Der geprüfte Textstand `b09b039d`
bestand `make gates` mit 541 Vertragsfällen.
[Spec-Review](../../../reviews/2026-12-07-slice-187-spec-review-g185-1.md) ·
[Nachreview](../../../reviews/2026-12-07-slice-187-spec-review-g185-1-r2.md).

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Spezifikation auf `main` schließt die Lücken G-2, G-3, G-6, G-8, G-9, G-10,
G-11, G-185-1 und die aus den Audit-Feldgruppen in §1 übernommenen Fragen. `slice-136` liegt in `done/`, und kein
Slice, der dieselben Dateien in `blf-api` oder `blf-testing` ändert, liegt in `in-progress/`. Der Slice geht
`slice-147` voraus, damit der Signaturstand keine ungeklärte Form ablegt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Festlegungen ändern mehr als zwei Familien
  (Schlüsselbestand, Prüfung, Kettenspeicher); der Slice teilt sich dann nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Der Architect legt eine der Lücken anders fest, als der Plan sie
  führt, und ändert damit eine `SPEC-*` der Ports von `slice-136`.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Der Architect entscheidet eine Lücke anders, als `slice-136` sie gewählt hat; die Fälle und Doubles von `slice-136`
  sind dann nachzuziehen — **Ausgang:** bei Closure.
- Eine Festlegung ist am Port nicht sichtbar (etwa die Prüfform von `ECDSA_P256` in `wave-004-kern`); sie steht als
  Teil-Vermerk statt als Fall — **Ausgang:** bei Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen: `BEO-ALL/spec-luecke-ohne-traeger` (offen):
jede Lücke trägt diesen Slice als Datei; `BEO-ALL/uebergebener-befund-ohne-traeger` (verkörpert): die Lücken von
`slice-136` stehen hier, nicht als „Vorschlag“; `BEO-ALL/pflichtfall-widerspricht-der-zusage` (offen): ein Orakel
bleibt innerhalb der Festlegung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
