# Slice slice-118: Standard-Rolle außerhalb der Positivliste endet mit PRIVILEGE_EXCEEDED

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** `wave-005-iam`.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

**Berührte Spec-Stellen:** `SPEC-220` Nr. 6 a) · `SPEC-137` Nr. 8 · `SPEC-452` Nr. 2 e) — alle nur gelesen, nicht
geändert.

**Verantwortlich:** w3 (Zweig slice-118)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Code folgt der Spezifikation im Teilfall der Standard-Rolle. Nennt die Zielvorgabe `default-roles-<realm>`
in `assignments` und nennt die Positivliste sie nicht, endet der Auftrag mit `PRIVILEGE_EXCEEDED` (`SPEC-220` Nr. 6 a),
`SPEC-137` Nr. 8, `SPEC-452` Nr. 2 e)). Der Code liefert in einem Teil der Fälle `MAPPING_VIOLATION`:

- `UserGrants.plan` (Keycloak-Connector, `Grants.kt`) setzt `unknown` für die Standard-Rolle, ohne die Positivliste zu
  prüfen.
- Gibt es den Benutzer und steht kein Entzug aus, scheitert schon `KeycloakTarget.readState` mit `MAPPING_VIOLATION`.
- `OrderProcessor.run` wertet `state.failure` vor der Prüfung der Positivliste in `plan`; `PRIVILEGE_EXCEEDED` entsteht
  heute nur ohne Treffer oder bei ausstehendem Entzug.

Gewollt ist die Reihenfolge der Auswertung: Die Positivliste greift vor dem Lesen und vor dem Plan des Ziels. Die
Standard-Rolle außerhalb der Positivliste erreicht das Ziel nie als Wert der Vorgabe; der Auftrag endet nach den
verlangten Entzügen mit `PRIVILEGE_EXCEEDED`, wie `SPEC-137` Nr. 8 es für jede Zuordnung außerhalb der Positivliste
festlegt. Der Fall auf Auftragsebene belegt das: Standard-Rolle nicht in der Positivliste, `PRIVILEGE_EXCEEDED`, kein
Aufruf an das Ziel, der einen Verstoß der Spezifikation festlegt (kein `apply` mit der Standard-Rolle, kein Lesen mit
ihr).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Änderung der Spezifikation** — die drei Stellen legen den Fall fest; der Code weicht ab, nicht die Spezifikation.
- **Die Sicht (`spec/architecture.md`)** — sie ist abgeleitet und ändert sich nicht.
- **Andere Zuordnungsarten** — die Reihenfolge für Rollen, Gruppen und Client-Rollen außerhalb der Positivliste
  gilt schon (`ProvisioningTest`); der Slice berührt allein die Standard-Rolle.
- **Standard-Rolle innerhalb der Positivliste** — der bestehende Fall `KeycloakTargetVerbotTest.assertNeverAssigned`
  (`MAPPING_VIOLATION` am Connector, nie zugeordnet) bleibt unverändert; `SPEC-220` Nr. 6 a) legt ihn so fest.
- **Der Connector-Vertrag** — `UserGrants.plan` und `readState` behalten ihr Verhalten bei Aufruf mit der
  Standard-Rolle; die Prüfung liegt im Auftrag, weil allein dort die Positivliste je Auftrag ausgewertet wird.

## 2. Definition of Done

Ein Liefer-Punkt:

- [ ] **(1) Reihenfolge:** `OrderProcessor` reicht dem Ziel beim Lesen und bei `apply` keine Zuordnung außerhalb der
      Positivliste als Wert der Vorgabe; ein Auftrag mit der Standard-Rolle außerhalb der Positivliste endet mit
      `PRIVILEGE_EXCEEDED` — mit und ohne Treffer, mit und ohne ausstehenden Entzug, nach den Entzügen wie bisher.
      Test auf Auftragsebene: ein Ziel, das die Standard-Rolle wie der Keycloak-Connector mit `MAPPING_VIOLATION`
      beantwortet, sieht sie nie; der Auftrag endet `PRIVILEGE_EXCEEDED`, kein `apply` mit ihr.
- [ ] `KeycloakTargetVerbotTest.assertNeverAssigned` (beide Fälle) bleibt grün und unverändert.
- [ ] `make gates` grün; der Slice berührt Code, `make test` fährt die Tests mit Stempel (`stempel/` schreibt allein der
      Lauf).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag; `make durchstich-keycloak` an der Closure, falls der Slice
      `KeycloakTarget` berührt (Gate-Index `harness/README.md` §Sensors).
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt` (`run`, `plan`, `read`) | update | Punkt 1: Die Positivliste (`ref.mapping.positiveList`) vor `read(current.desired)` auswerten; das Lesen und der Plan sehen die Vorgabe ohne die Zuordnungen außerhalb der Positivliste, `plan` und `blockedReason` führen `PRIVILEGE_EXCEEDED` wie bisher aus der vollständigen Vorgabe |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningTest.kt` (Nachbarfall zu Zeile 341) | update | Punkt 1: Fall auf Auftragsebene mit der Standard-Rolle außerhalb der Positivliste, Ziel-Double antwortet auf sie mit `MAPPING_VIOLATION` |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/Doubles.kt` | update, falls das Ziel-Double die Vorgabe nicht aufzeichnet | der Fall liest aus, was das Ziel bei `readState` und `apply` erhielt |
| `docs/reviews/<datum>-slice-118-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Nicht berührt: `Grants.kt` (`UserGrants.plan`) und `KeycloakTarget.kt` (`readState`) — gelesen, damit der Fall die
Antwort des Ziels nachbildet; ihr Verhalten bei Aufruf mit der Standard-Rolle ist `SPEC-220` Nr. 6 a) und bleibt.

**Schnitt, den der Lauf wählt:** Die Vorgabe wird vor dem Lesen um die Zuordnungen außerhalb der Positivliste
gekürzt; der Entzug nach `SPEC-137` Nr. 8 rechnet weiter gegen die vollständige `current.desired`
(`Revocations.goal`, `blockedReason`). Bevor der Lauf schneidet, liest er, was `read` und `Revocations.goal` mit
`assignments` tun, und legt den Schnitt hier fest (5→4); eine Kürzung, die die Differenzen eines Treffers ändert, ist
ein Plan-Defekt dieses Abschnitts, kein Grund für Änderung am Connector.

**Test und engster Sensor:** `ProvisioningTest` (Gradle-Test des Moduls `open-iam-provisioning`) und
`KeycloakTargetVerbotTest`.

**Mutations-Erwartung:** Entfällt die Kürzung der Vorgabe vor `read` (oder prüft ein Lauf die Positivliste wieder nach
`state.failure`), liefert das Ziel-Double `MAPPING_VIOLATION` beim Lesen, `OrderStateMachine.readFailed` setzt diesen
Grund, und der neue Fall wird rot (`MAPPING_VIOLATION` statt `PRIVILEGE_EXCEEDED`). Wird die Kürzung zu weit, etwa
auch für die Zuordnungen der Positivliste, wird der bestehende Fall `nach den Entzügen PRIVILEGE_EXCEEDED` rot, weil
`Revocations.goal` die Zuordnung dann als nicht verlangt entzieht.

**Benannt statt gebaut:** eine Prüfung der Positivliste im Connector — die Positivliste gehört dem Auftrag je
Zielkonfiguration, der Connector bekommt sie nur über das Abbild.

## 4. Trigger

**Start** (`next` → `in-progress`): Kein anderer Lauf steht in `open-iam-provisioning/OrderProcessor.kt` in
`in-progress/`. [slice-114](../done/slice-114-nacharbeit-zu-konto-und-sollzustand.md) liegt dort im Review;
der Start folgt nach dessen `done/`, damit der spätere den Stand des früheren liest.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Kürzung der Vorgabe verlangt eine Änderung am Port-Vertrag der Ziele — der
  Punkt geht als eigener Slice nach `open/`.
- `in-progress` → `open` (blockiert): Die Fassung der Spezifikation erweist sich als widersprüchlich (etwa `SPEC-137`
  Nr. 8 gegen `SPEC-220` Nr. 6 a) bei ausstehendem Entzug) — das ist eine Spec-Lücke und ein eigener Slice für die
  Spezifikation, nicht eine Entscheidung im Code.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Kürzung der Vorgabe ändert die Differenzen eines vorhandenen Treffers und damit `verified` oder
  `visibilityWait` — **Ausgang:** bei Closure; die vorhandenen Fälle zu `PRIVILEGE_EXCEEDED` (`ProvisioningTest`,
  `FehlerwegeKontoTest`) laufen unverändert und belegen es.
- Der Fall bildet die Antwort des Ziels im Double nach, nicht den Keycloak-Connector — **Ausgang:** bei Closure;
  `KeycloakTargetVerbotTest` hält den Connector, und `make durchstich-keycloak` fährt an der Closure den Weg gegen
  Keycloak.
- Die Reihenfolge trifft mehr als die Standard-Rolle (jede Art, die der Connector vor der Positivliste ablehnt) —
  **Ausgang:** bei Closure; der Lauf benennt, welche Arten das betrifft, und trägt eine weitere als `open/`-Slice ein.
- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` trifft den Gegenstand; der
Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
