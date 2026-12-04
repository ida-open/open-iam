# Slice slice-204: Szenarien von InventoryPort und den übrigen Operationen von ProvisioningOrderPort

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
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung);
[LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten);
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung);
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität);
[ADR-0092](../../adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) (`Proposed`).

**Berührte Spec-Stellen:** `SPEC-483` · `SPEC-363` · `SPEC-364` · `SPEC-366` · `SPEC-119` · `SPEC-299`

**Verantwortlich:** Claude Code (Maschine w3, Zweig `slice-204`)

**Autor:** Claude Code (Maschine w3). **Datum:** 2026-12-04.

---

## 1. Ziel und Abgrenzung


Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Szenarien der Operationen, die `slice-195` benannt statt gebaut hat, in `open-iam-testing`:
`InventoryPort`
(Lauf, Bericht, Vorschau und Zuordnen, Ausnehmen, Aufheben) und von `ProvisioningOrderPort` `resumeTarget`,
`releasableTargets` und `confirmAccountRelease`. Sie laufen gegen ein vertragskonformes Testdouble und werden unter
eingespielter Verletzung rot, in der Form von `slice-195` (Fixture-Kennung `<KÜRZEL>-SC-nn`, `portId` je Port, Katalog
der Verletzungen je Zusage). Kennungen und Formen, die die Spezifikation nicht festlegt, wählt der Plan nicht, er nennt
sie als Lücke an den Architect.

**Übernimmt:** `slice-195` (Punkt „Benannt statt gebaut“ in dessen §3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Szenarien von `read`, `list` und `decide` von `ProvisioningOrderPort` sowie von `TargetMappingPort` und
  `TargetAdoptionPort` — `slice-195`; sie liegen gebaut vor, ihre Fixture ist der Aufbau, den dieser Slice erweitert.
- Die Architect-Fragen aus `slice-195` §3 — Träger offen, Trigger: seine Antwort; dieser Slice wählt keine Antwort und
  prüft nur, was die Spezifikation schon festlegt.
- Fehlercodes, die `ErrorCode` nicht führt (`ACCOUNT_RELEASE_INVALID`, `PROVISIONING_RESUME_REJECTED`) — `wave-005-iam`;
  ein Szenario prüft die Abweisung ohne Zustandsänderung, keinen Code.
- Umsetzung der Ports in `open-iam-provisioning` — `wave-005-iam`; die Szenarien laufen gegen Doubles des Testkits.

**Keine Mindestzahl.** Ein Slice mit *einem* echten Ausschluss ist besser als
einer mit vier erfundenen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

- [ ] Bestandsaufnahme: `InventoryPort` mit Fixture-Kennung, `portId`, grün gegen ein vertragskonformes Testdouble und
      rot gegen eines mit Verletzung; was ein Szenario nicht prüft, steht als Teil-Vermerk im Bericht.
- [ ] Sammel-Wiederaufnahme: `resumeTarget` von `ProvisioningOrderPort` ebenso.
- [ ] Freigabe zum Löschen: `releasableTargets` und `confirmAccountRelease` ebenso.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor.
- [ ] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/testing/open-iam-testing/src/main` | neu und update | Szenarien und Fixture von `InventoryPort`; `ProvisioningOrderFixture` um Ziele, Identitäten im Zustand `DELETED` und Freigaben |
| `iam/testing/open-iam-testing/src/test` | neu und update | Testdoubles, Katalog der Verletzungen |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

Der Implementer ergänzt in seinem ersten Lauf die Tabelle der Szenarien je Port nach dem Muster von `slice-195` §3.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-195` liegt in `done/`, und kein Slice, der dieselben Dateien in
`open-iam-testing` ändert, liegt in `in-progress/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): `InventoryPort` braucht einen eigenen Aufbau für Konten
  und Läufe und trennt sich dann als eigener Slice.
- `in-progress` → `open` (blockiert — Carveout?): Eine `SPEC-*` der genannten Ports wird in Name, Operation oder Typ
  geändert, oder `slice-143` ändert eine Signatur nach.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst.

- Ein Abschnitt nennt zu wenig Wirkung, um ein Szenario abzuleiten; das Szenario wäre eine Erfindung —
  **Ausgang:** bei Closure (benannte Spec-Lücke statt Szenario).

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

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/dod-sagt-ungebautes-zu` als Risiko in §6; die Szenarien tragen je Zusage einen Fall mit Gegenbeispiel, und die
DoD sagt nur zu, was §3 nicht als „benannt statt gebaut“ führt.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.

