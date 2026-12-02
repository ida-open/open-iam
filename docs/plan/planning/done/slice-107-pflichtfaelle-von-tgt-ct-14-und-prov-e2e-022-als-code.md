# Slice slice-107: Pflichtfälle von TGT-CT-14 und PROV-E2E-022 als Code

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`.

**Welle:** ohne Welle — es gibt keine Closure-Bedingung, die von der DoD verschieden ist.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

**Berührte Spec-Stellen:** `SPEC-137` Nr. 11 c) · `SPEC-450` (`TGT-CT-12`, `TGT-CT-14`) · `SPEC-155`
(`PROV-E2E-019`, `PROV-E2E-022`).

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-107`)

**Autor:** Planner. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Pflichtfälle `TGT-CT-14` und `PROV-E2E-022` stehen allein in der Spezifikation; kein Test trägt die
Kennung im Code, wie schon bei `TGT-CT-12` und `PROV-E2E-019` (Nachschau N-3, Verifikation V-3 von `slice-065`). Der
Slice legt je Fall die Kennung an einen Test, der ihn führt, und ergänzt, was fehlt: bei `TGT-CT-14` die Reihenfolge
„unbekannter Ausgang zuerst, Abweisung danach“.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ein Rahmen für `TGT-CT` über alle Connectoren — gehört zu `wave-006-adapter`, die die Connectoren führt; hier laufen
  die Fälle am Keycloak-Connector und in `ProvisioningTest`.
- Der Fall von `TGT-CT-14` für JDBC mit Sitzung (`notApplicable`) — der JDBC-Connector kommt mit `wave-006-adapter`.
- Änderungen an `spec/` — die Fälle stehen dort; wo der Code abweicht, ist das ein Befund, kein Teil dieses Slice.

## 2. Definition of Done

- [x] **(1)** Je ein Test trägt die Kennung `TGT-CT-12`, `TGT-CT-14`, `PROV-E2E-019` und `PROV-E2E-022` und führt den
      Fall nach der Spec; `TGT-CT-14` deckt beide Reihenfolgen von Abweisung und unbekanntem Ausgang; `grep` der
      Kennungen in `*.kt` trifft je Kennung.
      Beleg: Verifikation, Tabelle Spec-Fall → Test (`grep`: 4, 7, 7, 4 Testnamen), bestätigt auf `e064e81`.
      **Vorbehalt:** V-1 (Fall `SECURITY_HOLD` mit (a)) und V-2 hat die Verifikation gefunden und `a0a0d8c` danach
      behoben; keine Nachschau, die Probe des Verifikators war dieselbe Wegwerf-Probe. Die benannten Teilfälle (Lesen
      vor dem Ende) gelten als benannt, nicht als gedeckt (§7).
- [x] `make gates` grün. Beleg: im Closure-Lauf auf `a0a0d8c` grün (Exit 0, `7 Befund(e), davon 0 FAIL`,
      `stempel-check: Selbstprobe und Stempel gueltig`); die Verifikation belegt es auf `e064e81`, zusammen mit den drei
      Durchstich-Targets (je Exit 0).
- [x] Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review. Beleg:
      [Review](../../../reviews/2026-12-02-slice-107.md) (w3; Bau w2).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag (§7).
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `open-iam-connector-keycloak` · `KeycloakTargetKindsTest.kt` | update | Kennung `TGT-CT-12`, `TGT-CT-14`; zweite Reihenfolge |
| `open-iam-connector-keycloak` · `TargetTestBase.kt` | update | Antwort, die bis zur Zeitgrenze hängt (Timeout als Fall) |
| `open-iam-provisioning` · `RevocationOutcomeTest.kt` | neu | Kennung `PROV-E2E-019`, `PROV-E2E-022` |
| `open-iam-provisioning` · `ProvisioningFixture.kt` | update | `managedGrants` und `pendingOrder` aus `ProvisioningTest.kt`, damit die Fälle in einer eigenen Klasse stehen; `solid-check` begrenzt die Klasse auf 600 Zeilen |
| `open-iam-provisioning` · `ProvisioningTest.kt` | update | die beiden Hilfen wandern in die Fixture, Fälle unverändert |
| `open-iam-provisioning` · `Doubles.kt` | update | Das Zieldouble lässt eine neue Zuordnung scheitern (Fehlerschlüssel `assign:<Art>:<Name>`) |

**Ist-Stand (Implementer):** Keycloak, `TGT-CT-14`: alle fünf Fälle je mit Wiederholung, der dritte in beiden
Reihenfolgen und ohne vorübergehenden Fehler (erste Abweisung); `TGT-CT-12`: erster Fall mit nicht vorhandener
Definition, unbekannter Art und Zeitgrenze, zweiter Fall. Provisionierung, `PROV-E2E-019`: (a) und (b) je für
Deaktivieren und Entzug einer Zuordnung, (a) zusätzlich mit `SECURITY_HOLD` über den Sollzustand des Wegs, (d) für das
Deaktivieren und für den Entzug einer Zuordnung, dazu die zwei Entzüge mit Abweisung des ersten; `PROV-E2E-022`: alle
drei Fälle, der dritte in beiden Reihenfolgen.

Als `notApplicable` geführt, weil weder Connector noch Zieldouble Attribute führen: `TGT-CT-12` Fall 3 bis 8 und der
abgewiesene Wert in Fall 1, in `PROV-E2E-019` (c), die freischaltbaren und einschränkenden Felder und das unbestimmte
berechnete Attribut.

Teilfälle ohne Lesen vor dem Ende: `PROV-E2E-022` Fall 3, `PROV-E2E-019` (b) (Deaktivieren und Entzug einer Zuordnung)
und die zwei Entzüge mit Abweisung des ersten. Nach `SPEC-137` Nr. 11 c) endet der Auftrag mit dem Grund der Abweisung
erst, wenn der gleichzeitig gesendete Entzug durch Lesen verifiziert ist. `OrderProcessor` liest im zweiten Versuch
einmal vor dem Senden und beendet den Auftrag bei `FAILED` ohne Lesen danach. Die Tests tragen „Teilfall ohne Lesen
vor dem Ende“ im Namen, belegen Wirkung am Ziel und Endzustand und legen `lastErrorCode` und den Zustand nach dem
ersten Versuch (allein „offen“) nicht fest. Die Leseaufzeichnung im Zieldouble und der Produktcode gehören zu
[slice-113](../in-progress/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md);
dort hält der Fall dann das Lesen.

Die Zeitgrenze der Fälle von
`TGT-CT-14` Fall 2 und `TGT-CT-12` Fall 1 prüft eine Antwort, die erst nach fünf Sekunden mit Erfolg kommt: Nur die
Zeitgrenze des Connectors ergibt `OUTCOME_UNKNOWN`.

## 4. Trigger

**Start** (`next` → `in-progress`): frei.

**Rückführungen:**

- `in-progress` → `open`: Ein Fall der Spec ist am Code nicht ausführbar und braucht erst eine Festlegung des Architect.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Fall der Spec deckt sich nicht mit dem gebauten Verhalten — **Ausgang:** eingetreten: `OrderProcessor` liest vor
  dem dauerhaften Ende nicht (`PROV-E2E-022` Fall 3, `PROV-E2E-019` (b), zwei Entzüge mit abgewiesenem ersten);
  Träger
  [slice-113](../in-progress/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md) und die Zeile R-41
  in [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md); siehe §7.
- Die Zeitgrenzen von 500 ms in `KeycloakTargetKindsTest` flackern auf einer belasteten Maschine — **Ausgang:**
  entfallen im gemessenen Umfang: drei ruhige Läufe und ein Lauf unter Last grün, langsamster Fall 1,44 s
  (Verifikation V-5). Eine stärker belegte Maschine ist nicht gemessen; tritt es auf, zählt es als
  `BEO-ALL/flackernder-fall-unter-last` bei dem Slice, in dem es auftritt.

## 7. Closure-Notiz

- **Was hat funktioniert:** Die vier Pflichtfälle haben je einen Test im Code, nur Testcode im Diff (`src/main`: 0
  Dateien). Vier eigene Mutationen der Verifikation (Zeitgrenze, `KeycloakTarget.change`, `OrderProcessor.verify`,
  `OrderStateMachine.applyFailed`) sind rot, die Zeitgrenze hält seit `cf311c3`. Review (w3) und Verifikation (w1)
  liefen auf anderen Maschinen als der Bau (w2). `make gates` und die drei Durchstich-Targets enden auf `e064e81`
  mit Exit 0, `make gates` im Closure-Lauf auf `a0a0d8c` ebenso.
- **Was ging anders als geplant:**
  - Review F-1 bis F-3 (MEDIUM): Teilfall nur im Plan, Zeitgrenze nicht geprüft (Mutation M5 grün), (d) für den Entzug
    einer Zuordnung ohne Fall; alle in `cf311c3` behoben.
  - Verifikation V-1 (MEDIUM): Der Fall `SECURITY_HOLD` mit (a) hatte keinen Test, weil Plan und Kommentar ihn
    „nicht ausführbar“ nannten; er war ausführbar. V-2 (LOW): §3 widersprach sich zu (d). Beide behoben in `a0a0d8c`.
    **Vorbehalt:** V-1 und V-2 sind nach der Verifikation behoben, keine Nachschau; die Probe des Verifikators war
    dieselbe Wegwerf-Probe. Der Test steht, `make gates` ist grün; ein Verifikator hat ihn nicht gesehen.
  - V-3 (LOW): Die Abweichung stand nicht in §6 und nicht in CO-008; beides steht (§6; R-41, `4263cab`, nennt slice-107
    und slice-113). Nichts fehlt; slice-107 löst keine CO-008-Zeile auf, es sind Tests.
- **Berichte:** [Review](../../../reviews/2026-12-02-slice-107.md) (0 HIGH, 3 MEDIUM, 6 INFO),
  [Verifikation](../../../reviews/2026-12-02-slice-107-verifikation.md) (0 HIGH, 1 MEDIUM, 2 LOW, 3 INFO). Die Closure
  ist von einem Planner geschrieben, der seine eigene Notiz nicht reviewt.
- **Teilfälle (nicht gedeckt, benannt):** `PROV-E2E-022` Fall 3 (beide Reihenfolgen), `PROV-E2E-019` (b) (Deaktivieren
  und Entzug einer Zuordnung) und die zwei Entzüge mit abgewiesenem ersten tragen „Teilfall ohne Lesen vor dem Ende“ im
  Namen; sie belegen Wirkung am Ziel und Endzustand, nicht das Lesen. Sie bleiben Teilfälle bis
  [slice-113](../in-progress/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md)
  (Produktabweichung in `OrderProcessor`; R-41 in CO-008 führt slice-107 und slice-113). `notApplicable` (Keycloak ohne
  Attribute) steht im Kommentar, kein Test erzeugt es; die Regel für den „abgewiesenen Wert“ in `TGT-CT-12` Fall 1
  fehlt in der Spec (Review 5).
- **Restrisiko:** Flackern der Zeitgrenzen von 500 ms nur im gemessenen Umfang ausgeschlossen (§6).
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Wer einen Fall der
  Spec im Plan „nicht ausführbar“ nennt, führt vorher eine Probe am Code aus und nennt sie; V-1 behauptete es ohne
  Probe, ein Probetest von einer Minute widerlegte es. Dazu: Ein Test einer Zeitgrenze wird rot, wenn man die Grenze
  verlängert (Mutation), sonst prüft ein 500 des Ziels dasselbe (F-2). **Benannte Spec-Lücke:** `TGT-CT-12` Fall 1,
  „abgewiesener Wert“, ohne `notApplicable`-Regel (Review 5);
  Träger [slice-108](../open/slice-108-spec-luecken-aus-dem-review-von-slice-065.md)
  Punkt (4). Es wurde nichts verkörpert, deshalb steht kein Feld
  `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-107.md`, kein Zähler gesetzt:
  - `BEO-ALL/zusage-ohne-prueffall` (F-3, V-1: Pflichtfall-Zeile ohne Test; Träger der Klasse war dieser Slice)
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-2: Zeitgrenze, Mutation M5 grün)
  - `BEO-ALL/auslassung-ohne-benennung` (F-1: Teilfall nur im Plan, im Code als gedeckt lesbar)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (V-3: Abweichung ohne CO-008-Zeile und ohne Folge-Slice-Verweis)
- **Folge-Slices:** [slice-113](../in-progress/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md)
  (Lesen vor dem dauerhaften Ende; schließt die Teilfälle);
  [slice-108](../open/slice-108-spec-luecken-aus-dem-review-von-slice-065.md) (Spec-Lücke zu `TGT-CT-12`, Punkt (4)).
- **Carveouts:** keiner neu; R-41 in [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) bleibt
  offen und führt slice-107 als Träger der Teilfälle.
- **Validation:** nicht nötig. Der Slice ändert Testcode; ein Wert für End-Nutzer entsteht nicht.
- **Risiken aus §6:** beide mit Ausgang. (1) Abweichung zwischen Fall und gebautem Verhalten: eingetreten, Träger
  slice-113 und R-41. (2) Flackern: entfallen im gemessenen Umfang (V-5).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` — Pflichtfall ohne Träger im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
