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

- [ ] **(1)** Je ein Test trägt die Kennung `TGT-CT-12`, `TGT-CT-14`, `PROV-E2E-019` und `PROV-E2E-022` und führt den
      Fall nach der Spec; `TGT-CT-14` deckt beide Reihenfolgen von Abweisung und unbekanntem Ausgang; `grep` der
      Kennungen in `*.kt` trifft je Kennung.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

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
Deaktivieren und Entzug einer Zuordnung, (d) für das Deaktivieren, dazu die zwei Entzüge mit Abweisung des ersten;
`PROV-E2E-022`: alle drei Fälle, der dritte in beiden Reihenfolgen.

Als `notApplicable` geführt, weil weder Connector noch Zieldouble Attribute führen: `TGT-CT-12` Fall 3 bis 8 und der
abgewiesene Wert in Fall 1, in `PROV-E2E-019` (c), die freischaltbaren und einschränkenden Felder und das unbestimmte
berechnete Attribut. Nicht ausführbar am Code: `SECURITY_HOLD` mit (a) in `PROV-E2E-019` — `DesiredStateRecorder`
schreibt nie `DISABLED`, die Lebenszyklus-Sperre erreicht die Provisionierung nicht; der Test schreibt den Auftrag
selbst.

Teilfälle ohne Lesen vor dem Ende: `PROV-E2E-022` Fall 3, `PROV-E2E-019` (b) (Deaktivieren und Entzug einer Zuordnung)
und die zwei Entzüge mit Abweisung des ersten. Nach `SPEC-137` Nr. 11 c) endet der Auftrag mit dem Grund der Abweisung
erst, wenn der gleichzeitig gesendete Entzug durch Lesen verifiziert ist. `OrderProcessor` liest im zweiten Versuch
einmal vor dem Senden und beendet den Auftrag bei `FAILED` ohne Lesen danach. Die Tests tragen „Teilfall ohne Lesen
vor dem Ende“ im Namen, belegen Wirkung am Ziel und Endzustand und legen `lastErrorCode` und den Zustand nach dem
ersten Versuch (allein „offen“) nicht fest. Die Leseaufzeichnung im Zieldouble und der Produktcode gehören zu
[slice-113](../open/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md); dort hält der Fall dann
das Lesen.

`PROV-E2E-019` (d) läuft für das Deaktivieren und für den Entzug einer Zuordnung. Die Zeitgrenze der Fälle von
`TGT-CT-14` Fall 2 und `TGT-CT-12` Fall 1 prüft eine Antwort, die erst nach fünf Sekunden mit Erfolg kommt: Nur die
Zeitgrenze des Connectors ergibt `OUTCOME_UNKNOWN`.

## 4. Trigger

**Start** (`next` → `in-progress`): frei.

**Rückführungen:**

- `in-progress` → `open`: Ein Fall der Spec ist am Code nicht ausführbar und braucht erst eine Festlegung des Architect.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Fall der Spec deckt sich nicht mit dem gebauten Verhalten — **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/zusage-ohne-prueffall` — Pflichtfall ohne Träger im Code.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
