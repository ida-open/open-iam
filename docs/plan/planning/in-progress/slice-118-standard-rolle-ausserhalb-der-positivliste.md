# Slice slice-118: Standard-Rolle außerhalb der Positivliste endet mit PRIVILEGE_EXCEEDED

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** `wave-005-iam`.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).

**Berührte Spec-Stellen:** `SPEC-220` Nr. 6 a) · `SPEC-137` Nr. 8 und Nr. 11 a) · `SPEC-452` Nr. 2 e) — alle nur
gelesen, nicht geändert.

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
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt` (`Attempt.read`, `Attempt.permitted`, die zwei Aufrufe von `Revocations.goal`) | update | Punkt 1: `permitted` führt die Vorgabe ohne die Zuordnungen außerhalb der Positivliste; `read` reicht dem Ziel nur sie, und das Ziel der Entzüge rechnet aus ihr. `plan` und `blockedReason` rechnen weiter mit `current.desired` |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/StandardRolleAusserhalbPositivlisteTest.kt` | neu | Punkt 1: fünf Fälle auf Auftragsebene (ohne Treffer, Treffer ohne Entzug, Treffer mit Entzug, Treffer mit Deaktivieren, Vorgabe ohne Angabe zu Zuordnungen) |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/Doubles.kt` | update | `FakeTarget.violatingGrant` beantwortet `readState` mit dieser Zuordnung wie der Connector mit `MAPPING_VIOLATION`; `FakeTarget.read` zeichnet die Vorgabe jedes Lesens auf |
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/Revocations.kt` | update (KDoc) | Das KDoc von `goal` nennt: Die Funktion rechnet aus der Vorgabe, die der Aufrufer reicht; die Positivliste greift im Aufrufer vor dem Aufruf. Das Verhalten bleibt |
| `docs/reviews/<datum>-slice-118-….md` | neu | Review-Report (Reviewer, nicht dieser Lauf) |

Nicht berührt: `Grants.kt` (`UserGrants.plan`), `KeycloakTarget.kt` (`readState`) und `ProvisioningTest.kt` — gelesen,
damit der Fall die Antwort des Ziels nachbildet; ihr Verhalten bei Aufruf mit der Standard-Rolle ist `SPEC-220` Nr. 6
a) und bleibt.

**Gelesen wurden:** `Revocations.kt` (`goal`, `pending`), `Grants.kt` (`UserGrants.plan`: `unknown` ist die
Standard-Rolle oder eine Art der Positivliste, die der Connector nicht kennt), `KeycloakTarget.kt`,
`KeycloakTargetVerbotTest.kt` (`assertNeverAssigned`), `RevocationsTest.kt`, `ProvisioningTest.kt` (Fälle zu
`PRIVILEGE_EXCEEDED`), `Doubles.kt` (`FakeTarget`).

**Schnitt (festgelegt, 5→4):** `read` kürzt die Vorgabe um die Zuordnungen, die `inPositiveList` nicht nennt, bevor es
`readState` ruft; derselbe Filter steht in `permitted()`, und `plan` und `execute` rufen `Revocations.goal` mit
`permitted()` statt mit `current.desired`. `Revocations.goal` ändert sein Verhalten nicht, allein sein KDoc:
`RevocationsTest` legt fest, dass die Entzugsvorgabe getragene Client-Rollen und Gruppen behält, die die Positivliste
nicht nennt. `Revocations.goal` behält verlangte Zuordnungen, die das Objekt trägt; trägt es die Standard-Rolle, steht
sie ohne `permitted()` in der Vorgabe von `apply`. Die Differenzen eines Treffers ändern sich nicht, soweit sie die
Positivliste betreffen: `REVOKE` nennt Zuordnungen der Positivliste, und die gekürzte Vorgabe lässt sie unberührt.

**Test und engster Sensor:** `StandardRolleAusserhalbPositivlisteTest`, `ProvisioningTest` (Gradle-Test des Moduls
`open-iam-provisioning`) und `KeycloakTargetVerbotTest`.

**Fälle je Zusage (Punkt 1):**

| Fall | Zusage |
|---|---|
| ohne Treffer: `PRIVILEGE_EXCEEDED`, `readState` ohne Standard-Rolle, kein `apply`, keine Schreibung | Reihenfolge vor dem Lesen, ohne Treffer |
| Treffer ohne ausstehenden Entzug: `PRIVILEGE_EXCEEDED`, kein `apply` | Reihenfolge, Treffer ohne Entzug |
| Treffer mit ausstehendem Entzug (Konto trägt die Standard-Rolle und `editor`): `editor` entzogen, `apply` ohne Standard-Rolle, `PRIVILEGE_EXCEEDED` | Reihenfolge nach den verlangten Entzügen, Vorgabe von `apply` |
| Treffer mit verlangtem Deaktivieren: deaktiviert, `PRIVILEGE_EXCEEDED` | Entzugsweg über den Zustand |

**Mutationstabelle (gesehen in einer Wegwerfkopie des Arbeitsbaums außerhalb des Repos):**

| Mutation am Code | rot | Beleg |
|---|---|---|
| `read` reicht die Vorgabe ungekürzt | alle vier Fälle (`MAPPING_VIOLATION` statt `PRIVILEGE_EXCEEDED`) | gesehen |
| `Revocations.goal` rechnet aus `current.desired` | die Fälle mit Entzug und mit Deaktivieren (`apply` sieht die Standard-Rolle) | gesehen |
| Kürzung entfernt jede Zuordnung | die bestehenden Fälle in `ProvisioningTest` | gesehen |
| `Revocations.goal` in `execute` (`revoking`) rechnet aus `current.desired` | keiner | äquivalent: `pending` liest nur `differences` und `state` |
| `execute` im Pfad ohne Sperre erhält `permitted()` statt `current.desired` | keiner | äquivalent: ohne Sperre nennt die Vorgabe nichts außerhalb der Positivliste |
| `permitted` rechnet mit `orEmpty()` statt `?.` | der Fall ohne Angabe zu Zuordnungen | gesehen |

**Betroffene Arten (zu §6):** Der Connector lehnt vor der Positivliste allein die Standard-Rolle ab; die unbekannte
Art prüft er nur für Zuordnungen der Positivliste. Die Kürzung trifft jede Zuordnung außerhalb der Positivliste, ihr
Ergebnis ändert sich allein bei der Standard-Rolle, weil das Ziel die übrigen nie ablehnte.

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
- Lesart von `SPEC-137` Nr. 11 a): Die Entzugsvorgabe nennt nur Zuordnungen der Positivliste. Lesart bestätigt durch die
  Schärfung vom 2026-12-03 (bdddcc3d); der Schnitt im Aufrufer folgt ihr. — **Ausgang:** entfallen, die Lücke ist
  entschieden.
- Grenze: Löschen mit `allowDelete`, Wiederaufnahme und `verify`, `readBeforeEnd` und `alreadyPresent` mit der
  Standard-Rolle haben keinen eigenen Fall; alle Pfade laufen über `Attempt.read` und `Attempt.execute`, und die
  Mutation „`read` kürzt `current.desired` statt `obj`“ färbt bestehende Fälle. — **Ausgang:** bei Closure; Träger
  nennt die Closure (Slice in `open/`, wenn der Pfad einen Fall verlangt).
- Grenze: Ein weiterer Aufrufer von `Revocations.goal` hält die Positivliste nur, wenn er `permitted()` reicht; der
  Fall „mit Entzug“ färbt sich bei einem Fehler in `plan`, nicht in einem künftigen Aufrufer. — **Ausgang:** bei
  Closure.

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
