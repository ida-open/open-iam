# Slice slice-199: Weitere `Throwable`-Hinnahmen der Verträge bei Ausfall: je Stelle entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [`wave-002-ports`](../wave-002-ports.md).

**Bezug:** [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität);
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md).

**Berührte Spec-Stellen:** `SPEC-382` Nr. 1 b) · `SPEC-087` · `SPEC-500` (`LKP-CT`, `DLA-CT`, `DMA-CT`, `SPV-CT`)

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

**Ziel:** Für jede Stelle, an der ein Vertrag bei Ausfall des Adapters jedes `Throwable` hinnimmt, steht fest, ob ein
`java.lang.Error` den Fall bestehen lässt, `ERROR` meldet oder `FAIL` — nach der Entscheidung des Architect zur Lesart von
`SPEC-382` Nr. 1 b) (Träger [`slice-193`](slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md)
G-163-2) und dem Muster, das [`slice-192`](../in-progress/slice-192-srp-ct-03-und-ckp-ct-03-fassen-allein-exception.md)
für `SRP-CT-03` und `CKP-CT-03` setzt (`attemptWithException`: `Exception` bleibt grün, `Error` ist `ERROR`). Die
Stellen, je einzeln zu entscheiden, weil `expectFailure` auch Fälle ohne Ausfall trägt:

- `expectFailure` in `ContractExpect.kt`: `LKP-CT-03` (`LookupKeyContract`), `DLA-CT-02` und `DMA-CT-03`
  (`ArchiveContracts`), die Schlüssel von Audit und Pseudonymisierung;
- `SecretProviderContract.refuses` (`SPV-CT-03`);
- `ProcessExecutionContract.refuses`.

**Herkunft:** `slice-192`, Review F-3 und Verifikation V-4; die Architect-Vorgabe zu `slice-192` (siehe dort §3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Entscheidung zur Lesart selbst — sie gehört dem Architect (`slice-193` G-163-2) und ist Start-Bedingung, nicht
  Gegenstand.
- `SRP-CT-03`, `CKP-CT-03` — `slice-192`; `ISO-01` `current(WITHOUT_KEYS)` — `slice-193`.
- Ein neuer Fall oder eine neue Verletzung über die Einengung der Hinnahme hinaus — der Slice ändert die Hinnahme, nicht
  die Menge der Fälle.
- `runCatching`-Stellen außerhalb eines Ausfall-Falls (etwa Prüfung eines `ScopeViolation`) — sie nehmen keinen Ausfall
  hin; findet der Lauf weitere Stellen mit Ausfall, nennt er sie in §7 als Folge-Slice.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Je Stelle aus §1 steht das Verdikt eines `Error` des Aufrufs nach der Entscheidung des Architect fest (bestanden,
      `ERROR` oder `FAIL`, begründet je Stelle) und der Vertrag folgt ihm; ein Double mit `Error` bei Ausfall färbt den
      Fall nach dem Verdikt, ein Double mit `Exception` bleibt grün (je ein Eintrag im Katalog der Verletzungen des
      jeweiligen Vertrags).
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
| `blf/testing/blf-testing/src/main` (`ContractExpect`, `SecretProviderContract`, `ProcessExecutionContract`, `ContractCases`) | update | je Stelle die Hinnahme nach dem Verdikt; `attemptWithException` aus `slice-192` ist das Muster |
| `blf/testing/blf-testing/src/test` (Kataloge der Verletzungen der betroffenen Verträge) | update | je Stelle eine Verletzung „`Error` bei Ausfall“ |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt die Zeilen, sobald die Entscheidung steht: Welche Stellen `expectFailure` trennt (Ausfall gegen
andere Fälle), sagt erst die Lesung der Aufrufer.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Der Architect hat die Lesart von `SPEC-382` Nr. 1 b) für alle Driven Ports
entschieden (`slice-193` G-163-2, einschließlich des Verdikts je Port, siehe dort §1), die Entscheidung liegt in der
Spezifikation auf `main`, `slice-192` liegt in `done/`, und kein Slice in `in-progress/` ändert dieselben Dateien in
`blf-testing`. Der Slice geht `slice-147` (Signaturstand) voraus.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Entscheidung fällt je Port verschieden; der Slice teilt
  sich dann nach Port.
- `in-progress` → `open` (blockiert — Carveout?): Die Entscheidung des Architect ist vor dem Start nicht eindeutig oder
  wird geändert.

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

- `expectFailure` trägt auch Fälle ohne Ausfall; eine Einengung dort färbt Fälle, die keinen Ausfall prüfen —
  **Ausgang:** bei Closure.
- Der Architect entscheidet je Port verschieden (V-3 aus `slice-192`); die Stellen folgen dann verschiedenen Verdikten —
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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/dod-sagt-ungebautes-zu` (verkörpert): jede DoD-Zeile gegen die
Liste „Ausdrücklich NICHT“ lesen; `BEO-ALL/tragende-stelle-ohne-fall` (verkörpert): zu jeder Sicherung ein Fall, der
unter ihrem Bruch rot wird.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
