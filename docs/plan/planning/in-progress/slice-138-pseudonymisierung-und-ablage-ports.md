# Slice slice-138: Ports der Pseudonymisierung und der Ablage außerhalb der Datenhaltung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung);
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Scope);
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md),
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md).

**Berührte Spec-Stellen:** `SPEC-236` · `SPEC-241` · `SPEC-484` · `SPEC-411` · `SPEC-500` · `SPEC-346` · `SPEC-348` ·
`SPEC-279`

**Verantwortlich:** Claude Code (open-iam-w2), Zweig slice-138

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Ports der Pseudonymisierung und der Ablage stehen nach der Spezifikation in `blf-api`:
`PseudonymKeyProvider`, `PseudonymVault`, `LookupKeyProvider`, `DeletionLogArchive`,
`DurableMarkArchive` sowie die Driving Ports `ReidentificationPort` und `PseudonymizationRunPort` (`SPEC-484`). Die
Fälle `PKP-CT`, `VLT-CT`, `LKP-CT`, `DLA-CT` und `DMA-CT` laufen gegen Testdoubles.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `PrincipalIdentity` (`SPEC-348` Nr. 7): Die Spezifikation nennt keine Operation und keinen Typ, nur Aufgaben in Prosa
  (Spec-Lücke G-1); der Folge-Slice in `open/` kommt mit der Closure.
- Das Verfahren der Pseudonymisierung, der Tresor im Persistenzadapter und der Adapter `blf-archive-postgresql` —
  `wave-003-persistenz` und `wave-004-kern`.
- Die Läufe und die Rückführung selbst (`blf-security`) — `wave-004-kern`; hier die Szenarien der Driving Ports gegen
  ein Double.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die sieben Ports stehen mit den Typen ihrer Signaturen; Fehlercodes und Mandantenbindung entsprechen den genannten
      `SPEC-*`.
- [ ] `PKP-CT` (`SPEC-236` Nr. 1), `VLT-CT-01` bis `-05`, `LKP-CT-01` bis `-03`, `DLA-CT-01` bis `-02`, `DMA-CT-01` bis
      `-03` laufen im Gerüst von `slice-134` grün gegen ein vertragskonformes Testdouble, rot gegen eines mit
      Verletzung; dazu die `ISO-*`, die für diese Ports gelten (`ISO-01` bis `-04` und `-06`; `ISO-05`, `-07`, `-08`,
      `-09` gelten ihnen nicht), darunter `ISO-06` für Tresor, Schlüsselsatz und `DeletionLogArchive`
      (`SPEC-304` Nr. 1).
- [ ] Zu `ReidentificationPort` und `PseudonymizationRunPort` stehen die Szenarien, die `SPEC-484` nennt; wo er keine
      nennt, steht die Spec-Lücke im Bericht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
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
| `blf/ports/blf-api/src/main` | neu | fünf Dateien mit den Ports und Typen: Schlüssel, Tresor, Suchschlüssel, Ablagen, Rückführung und Läufe; `ErrorCode` um acht Codes aus `SPEC-484` Nr. 6 ergänzt |
| `blf/testing/blf-testing/src/main` | neu | je Port eine Datei mit Einstieg und Fällen (`PKP-CT`, `VLT-CT`, `LKP-CT`, `DLA-CT`, `DMA-CT`, dazu `ISO-*`), zwei Dateien mit den Szenarien der Driving Ports, eine mit den Hilfen `expectFailure`, `expectNotFound`, `expectCode` |
| `blf/testing/blf-testing/src/test` | neu | Testdoubles der sieben Ports (`memory/`), eigener Katalog `PseudonymDefect`, Einstieg `PseudonymContracts`, `PseudonymViolationTest`; `ContractGateTest` nimmt die Ports in Bericht und Liste der Kennungen auf (zwei Stellen) |
| `harness/README.md`, `docs/developer/bauen-und-testen.md` | update | Zeile von `make contract-test` nennt die zwei Driving Ports (`AGENTS.md` §4) |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |
| `blf-model` | keine Änderung | kein Datensatz des Domain-Modells nötig: die Typen der Signaturen liegen in `blf-api` (`SPEC-279` Nr. 2 e)) |

**Gemessen vor dem Code (Bestand und Spezifikation):** `blf-api` führt keinen der sieben Ports; `ActorRecord` liegt in
`Causes.kt`. Die geschlossene Liste (`SPEC-279` Nr. 1) nennt `PseudonymKeyProvider`, `PseudonymVault`,
`DeletionLogArchive`, `DurableMarkArchive`, `LookupKeyProvider`, `ReidentificationPort`, `PseudonymizationRunPort`.

| Port (`portId`) | Fälle laut Spezifikation | Gebaut |
|---|---|---|
| `PseudonymKeyProvider` (`pseudonym-key`) | `PKP-CT-01` bis `-04`; `ISO-01` (gleiche `keyId` in A und B); `ISO-06` ist das Orakel von `PKP-CT-02` | alle |
| `PseudonymVault` (`pseudonym-vault`) | `VLT-CT-01` bis `-05`; `ISO-01` bis `-04`, `-06` | alle; `ISO-04`: das zweite Mal in A wird abgewiesen |
| `LookupKeyProvider` (`lookup-key`) | `LKP-CT-01` bis `-03`; `ISO-01` | alle; `ISO-06` ist das Orakel von `LKP-CT-03` |
| `DeletionLogArchive` (`deletion-log-archive`) | `DLA-CT-01`, `-02`; `ISO-01`, `-04`, `-06` | alle; `ISO-04`: Idempotenz statt Verletzung (`SPEC-411` Nr. 5) |
| `DurableMarkArchive` (`durable-mark-archive`) | `DMA-CT-01` bis `-03`; `ISO-01`, `-03`, `-04` | alle; `ISO-03` ist `purge` |
| `ReidentificationPort` | kein Fall; `SPEC-484` verweist auf `PSEUDO-E2E-006` (`SPEC-242`) und `SEC-24` | Szenarien `PSEUDO-E2E-006.1` bis `.11`, soweit am Port sichtbar |
| `PseudonymizationRunPort` | kein Fall; `SPEC-484` verweist auf `PSEUDO-E2E-009` | Szenarien `PSEUDO-E2E-009.1` bis `.5`, soweit am Port sichtbar |

`ISO-02` und `ISO-03` gelten den Ports, die eine Auswahl bzw. ein Ändern tragen (Tresor; `purge`); `ISO-05` (Relation),
`ISO-07` (`UnitOfWork`, `TenantRegistry`), `ISO-08` und `ISO-09` (Driving Adapter) gelten diesen Ports nicht.

**Benannt statt gebaut (die DoD sagt es nicht zu):**

- `PrincipalIdentity` (`SPEC-348` Nr. 7): Die Spezifikation nennt keine Operation und keinen Typ der Signatur, nur
  Aufgaben in Prosa; der Port wird nicht deklariert (Spec-Lücke G-1, Träger: Slice in `open/` bei der Closure).
- Vom Port nicht gelesene Zusagen: `activeKeyId`, `keyState` und `randomBytes` von `PseudonymKeyProvider` führt keine
  Zeile von `PKP-CT`; `keyState` wird in `PKP-CT-01` gegen `keys` gehalten, `activeKeyId` und `randomBytes` ohne Fall.
- Ereignisse `REIDENTIFICATION`, Scanner und `SEC-24` (`PSEUDO-E2E-006`): am Port nicht sichtbar, Teil-Vermerk.
- Szenarien ohne Port-Anteil: `PSEUDO-E2E-009` über 501 Objekte und `REKEY_VAULT` selbst (`wave-004-kern`).
- Fälle gegen PostgreSQL und gegen `blf-archive-postgresql` — `wave-003-persistenz`.

**Spec-Lücken (nicht erfunden; je Lücke ein Slice in `open/`, den die Closure anlegt):** G-1 `PrincipalIdentity`;
G-2 Tresor: Parameter und Rückgabe von `find`, `get`, `insert`, `addRef`, `release`, `reseal`, `eraseTenant` stehen nur
über `VaultEntry` und `VLT-CT`, die Form der Abweisung eines doppelten `insert` und das Verhalten für einen
unbekannten Eintrag nennt keine Stelle (der Fall nimmt jede Ausnahme bzw. jedes Ergebnis hin und prüft den Zustand);
G-3 `activeKeyId` ohne aktiven Schlüssel, `keyState` für einen unbekannten Schlüssel (der Fall nimmt Ausnahme oder
`null` hin, nie einen Zustand); G-4 Typ von `grantId`, `runId`, `cursor`, `markId` und `payload` (gewählt: `UUID`,
`UUID`, `String`, `String`, kanonisches JSON als `String`); G-5 allein der Übergang nach `EXPIRED` („verstrichen“,
`SPEC-239` Nr. 3 a)): Das Szenario prüft für `execute` und `REJECT` „vor `expiresAt`“, bei Gleichheit also die
Abweisung; G-6 Aufruf, an dem ein stabiles Attribut `REIDENTIFICATION_NOT_POSSIBLE` ist (`request`, `decide` oder
`execute`: das Szenario nimmt den ersten, der abweist); G-9a Code der Abweisung von `execute` durch einen anderen
Principal als den Anfordernden (das Szenario nimmt jede Abweisung hin und prüft den Zustand); `execute` in `REQUESTED`
und `REJECTED` ebenso. Keine Lücke: „Freigabe für ein anderes Objekt oder Attribut“ ist am Port nicht ausdrückbar
(`execute` nimmt allein `grantId`, Teil-Vermerk); die Seitengröße des Laufports legt `SPEC-288` fest (Voreinstellung
100, Höchstwert 1000), das Szenario `.2` prüft beide Ränder und die Voreinstellung. Weitere Teil-Vermerke: Das Leserecht
je Attribut kennt die Fixture nur als Gesamtrecht; die Ordnung der Läufe nach `runId` ist nur auf Kennungen mit
niedrigem höchsten Bit geprüft (Ordnungsform der Kennung nicht festgelegt); die Berechtigung bei der Wiederholung einer
`commandId` (`SPEC-443` Nr. 4) und das Ergebnis aus der Aufzeichnung bei mehreren Principals sind nicht geprüft.
Die Fixture-Kennungen `PSEUDO-E2E-006.n` und `-009.n` unterteilen die Szenarien von `SPEC-242`; der Bericht führt sie
so.

**Rollen der Fabrikmittel (Aufbau der Fälle, `SPEC-299` Nr. 2 d)):** Der Aufrufer reicht je Port ein Mittel, das den
Zustand herstellt, den der Port nicht herstellt (`PseudonymKeyCustody`: Schlüssel einführen, ruhen, widerrufen,
kompromittieren, Bestätigung der Vernichtung, Erreichbarkeit; `LookupKeyCustody`; `ArchiveFaults`; für die Driving
Ports ein `...Fixture` mit Objekt, Principal und Uhr).

**Gelesen wurden (nicht geändert):** `SPEC-236`, `SPEC-239`, `SPEC-241` Nr. 2, `SPEC-242` (`PSEUDO-E2E-006`, `-009`),
`SPEC-247`, `SPEC-279` Nr. 1, `SPEC-288`, `SPEC-299`, `SPEC-304` Nr. 1, `SPEC-346` Nr. 2, `SPEC-348`, `SPEC-362` Nr. 1,
`SPEC-411` Nr. 1 bis 6, `SPEC-484`, `SPEC-500`. Der Diff ändert keine Stelle der Spezifikation.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-134` liegt in `done/` (Gerüst von `make contract-test`), und kein Slice, der
dieselbe Datei in `blf-api` bzw. `open-iam-api` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Mehr als zwei Schichten (Deklaration, Double, Fälle) wachsen
  über die Ports hinaus; die Ports teilen sich dann in zwei Slices nach Familie.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert.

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

- Der Slice wächst an der Aufwandsgrenze; erreicht `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` mit ihm 3×, ist sie
  eine Lücke und braucht einen eigenen Slice — **Ausgang:** bei Closure.
- Eine Operation oder ein Typ steht in der Spezifikation nicht oder nur in Prosa; sie wird als Spec-Lücke benannt, nicht
  erfunden — **Ausgang:** bei Closure.
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** bei Closure.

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (1×, offen):
höchstens drei Liefer-Punkte, gezählt in §2; `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (2×, offen): ein dritter
Fall in dieser Welle machte den Eintrag zur Lücke, deshalb Risiko in §6; `BEO-ALL/abschliessende-liste-unvollstaendig`
(1×, offen): Die Portliste ist die geschlossene Liste aus `SPEC-279` Nr. 1, nicht der Bestand im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
