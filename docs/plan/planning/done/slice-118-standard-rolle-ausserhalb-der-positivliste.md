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

- [x] **(1) Reihenfolge:** `OrderProcessor` reicht dem Ziel beim Lesen und bei `apply` keine Zuordnung außerhalb der
      Positivliste als Wert der Vorgabe; ein Auftrag mit der Standard-Rolle außerhalb der Positivliste endet mit
      `PRIVILEGE_EXCEEDED` — mit und ohne Treffer, mit und ohne ausstehenden Entzug, nach den Entzügen wie bisher.
      Test auf Auftragsebene: ein Ziel, das die Standard-Rolle wie der Keycloak-Connector mit `MAPPING_VIOLATION`
      beantwortet, sieht sie nie; der Auftrag endet `PRIVILEGE_EXCEEDED`, kein `apply` mit ihr.
- [x] `KeycloakTargetVerbotTest.assertNeverAssigned` (beide Fälle) bleibt grün und unverändert.
- [x] `make gates` grün; der Slice berührt Code, `make test` fährt die Tests mit Stempel (`stempel/` schreibt allein der
      Lauf).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; `make durchstich-keycloak` an der Closure, falls der Slice
      `KeycloakTarget` berührt (Gate-Index `harness/README.md` §Sensors).
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt` (`Attempt.read`, `Attempt.permitted`, die zwei Aufrufe von `Revocations.goal`) | update | Punkt 1: `permitted` führt die Vorgabe ohne die Zuordnungen außerhalb der Positivliste; `read` reicht dem Ziel nur sie, und das Ziel der Entzüge rechnet aus ihr. `plan` und `blockedReason` rechnen weiter mit `current.desired` |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/StandardRolleAusserhalbPositivlisteTest.kt` | neu | Punkt 1: fünf Fälle auf Auftragsebene (ohne Treffer, Treffer ohne Entzug, Treffer mit Entzug, Treffer mit Deaktivieren, Vorgabe ohne Angabe zu Zuordnungen) |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningFixture.kt` | update | Punkt 1, fünfter Fall: `managedGrants` nimmt `wanted` als `List<TargetGrant>?`; `null` ist die Vorgabe ohne Angabe zu Zuordnungen |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/Doubles.kt` | update | `FakeTarget.violatingGrant` beantwortet `readState` mit dieser Zuordnung wie der Connector mit `MAPPING_VIOLATION`; `apply` mit ihr zeichnet nur auf; `FakeTarget.read` zeichnet die Vorgabe jedes Lesens auf |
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
| Vorgabe ohne Angabe zu Zuordnungen (`assignments` ohne Wert): `VERIFIED`, kein Entzug, das Ziel erhält keine Angabe | Zweig „nicht vergleichen“ von `permitted` |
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
`in-progress/`. [slice-114](../done/wave-002-ports/slice-114-nacharbeit-zu-konto-und-sollzustand.md) liegt dort im Review;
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

Ausgang je Risiko nach der Closure (`modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst):

- Die Kürzung der Vorgabe ändert die Differenzen eines vorhandenen Treffers und damit `verified` oder
  `visibilityWait` — **Ausgang: entfallen.** Die vorhandenen Fälle zu `PRIVILEGE_EXCEEDED` (`ProvisioningTest`,
  `FehlerwegeKontoTest`) laufen unverändert grün (Verifikation: 224 Tests im Modul, 0 Fehler); die Mutation „Kürzung
  entfernt jede Zuordnung“ färbt 58 bestehende Fälle, die Kürzung hält sie also.
- Der Fall bildet die Antwort des Ziels im Double nach, nicht den Keycloak-Connector — **Ausgang: weiter offen.**
  `KeycloakTargetVerbotTest` hält den Connector (14 Tests grün, Verifikation); dass er einen Auftrag mit der
  Standard-Rolle in der Vorgabe so beantwortet, wie das Double es nachbildet (`UserGrants.plan`, `Grants.kt`:
  `MAPPING_VIOLATION`), hält kein Durchstich: `KeycloakDurchstichTest` und `GanzerWegTest` blenden `default-roles-`
  beim Lesen aus und fahren keinen Auftrag mit ihr in der Vorgabe. Träger: die Zeile `wave-006-adapter` der
  [Roadmap](../in-progress/roadmap.md) (Fall der Standard-Rolle gegen die echte Instanz, mit den Connectoren);
  Trigger: der erste Lauf des Keycloak-Ziels gegen eine echte Instanz in dieser Zeile.
- Die Reihenfolge trifft mehr als die Standard-Rolle (jede Art, die der Connector vor der Positivliste ablehnt) —
  **Ausgang: entfallen.** Die Kürzung trifft jede Zuordnung außerhalb der Positivliste, das Ergebnis ändert sich allein
  bei der Standard-Rolle (§3 „Betroffene Arten“; Review Prüffrage 2 und Verifikation bestätigen es); eine weitere Art
  ist nicht betroffen, ein Slice dafür entsteht nicht.
- Eine Fassung öffnet eine neue Lücke (`BEO-ALL/korrektur-erzeugt-neue-luecke`) — **Ausgang: entfallen** für den Pfad,
  **eingetreten und behoben** für zwei Zweige ohne Fall: Kein Pfad führt eine Zuordnung außerhalb der Positivliste
  zum Ziel (Review Prüffrage 1, Negativbefund der Verifikation: zwei Aufrufstellen, beide hinter `permitted()`); der
  Zweig „nicht vergleichen“ (F-4, fünfter Fall) und der `apply`-Zweig von `violatingGrant` (F-5, entfernt) hatten
  keinen Fall und sind in `0ac91d87` behoben.
- Lesart von `SPEC-137` Nr. 11 a): Die Entzugsvorgabe nennt nur Zuordnungen der Positivliste. Lesart bestätigt durch die
  Schärfung vom 2026-12-03 (`bdddcc3d`); der Schnitt im Aufrufer folgt ihr. — **Ausgang: entfallen**, die Lücke ist
  entschieden.
- Grenze: Löschen mit `allowDelete`, Wiederaufnahme und `verify`, `readBeforeEnd` und `alreadyPresent` mit der
  Standard-Rolle haben keinen eigenen Fall; alle Pfade laufen über `Attempt.read` und `Attempt.execute`, und die
  Mutation „`read` kürzt `current.desired` statt `obj`“ färbt bestehende Fälle (Review M08, F-7: drei
  Fälle). — **Ausgang: weiter offen**, kein Slice in `open/`: Eine Einzelstelle hält alle Pfade, keiner umgeht sie
  (Review F-7). Trigger: Ein Pfad bekommt einen eigenen Zugriff auf das Ziel neben `Attempt.read` und
  `Attempt.execute`, oder die Mutation an `read` färbt keinen Fall mehr; dann entsteht der Fall mit dem Pfad.
- Grenze: Ein weiterer Aufrufer von `Revocations.goal` hält die Positivliste nur, wenn er `permitted()` reicht; der
  Fall „mit Entzug“ färbt sich bei einem Fehler in `plan`, nicht in einem künftigen Aufrufer. — **Ausgang: weiter
  offen.** Ein Fall kann einen Aufrufer, den es nicht gibt, nicht färben; die Bedingung steht im KDoc von
  `Revocations.goal` (`0ac91d87`). Trigger: Ein zweiter Aufrufer von `Revocations.goal` entsteht; sein Slice prüft, ob
  er `permitted()` reicht, und trägt dafür einen Fall.

## 7. Closure-Notiz

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Review und Verifikation sind „gleiche Maschine, anderer Kontext“ (`modul-08-agentenrollen.md`): Bauer,
Reviewer und Verifier sind Subagenten von `open-iam-w3` in je frischem Kontext, kein zweiter Mensch und keine zweite
Maschine.

- **Ergebnis:** Der Liefer-Punkt der DoD (Reihenfolge) ist geliefert: `OrderProcessor` reicht dem Ziel beim Lesen und
  bei `apply` keine Zuordnung außerhalb der Positivliste (`Attempt.permitted`, `Attempt.read`); ein Auftrag mit der
  Standard-Rolle außerhalb endet `PRIVILEGE_EXCEEDED`, mit und ohne Treffer, mit und ohne ausstehenden Entzug, nach den
  Entzügen. Code `cb6e2a5b`, Nacharbeit zum Review `0ac91d87`. Review
  [`docs/reviews/2026-12-03-slice-118.md`](../../../reviews/2026-12-03-slice-118.md) (`84cdacd0`): 0 HIGH, 0 MEDIUM,
  2 LOW, 6 INFO. Verifikation
  [`docs/reviews/2026-12-03-slice-118-verifikation.md`](../../../reviews/2026-12-03-slice-118-verifikation.md)
  (`7d8c594c`): 0 HIGH, 0 MEDIUM, 3 LOW, 4 INFO; DoD (1), (2), (4) bestätigt, (3) teils, (5) und (6) offen bis zu dieser
  Closure. Die zwei Mutationen, die in beiden Berichten als äquivalent überleben (`Revocations.goal` in `execute`,
  `current.desired` im Pfad ohne Sperre), sind in beiden Berichten gefahren und begründet.
- **DoD, Stand der Closure:**
  - (1) Reihenfolge, (2) `KeycloakTargetVerbotTest` und (4) Review: gesetzt, belegt durch Review und Verifikation.
  - (3) `make gates`: gesetzt. Die Verifikation konnte den Gesamtlauf nicht fahren (V-3, V-7: Docker belegt); er lief
    in dieser Closure im Closure-Arbeitsbaum auf `7d8c594c` (`origin/main`, Arbeitsbaum sauber) mit Exit 0, darin
    `architecture-check`, `architecture-fixtures`, `solid-check`, `stempel-check` und die Dokumentenprüfung.
  - (5) Closure-Notiz und Durchstiche: gesetzt, die Durchstiche siehe unten. `KeycloakTarget` ist nicht berührt
    (Diff auf `iam/adapters` leer); die drei Läufe stehen trotzdem, weil der Slice Produktcode in
    `open-iam-provisioning` ändert ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
    Nr. 3).
  - (6) Ausgang je Risiko: gesetzt, siehe §6.
  - Kein Doku-Update: Die DoD sagt keines zu. `docs/user/ziele-und-quellen.md` nennt `PRIVILEGE_EXCEEDED` für eine
    Zuordnung außerhalb der Positivliste allgemein, `docs/user/betrieb-rechte-im-ziel.md` rät, die Standard-Rolle nicht
    in die Positivliste zu schreiben; beides widerspricht dem Verhalten nicht (Verifikation, Abschnitt Doku-Update).
  - Klasse `dod-sagt-ungebautes-zu`: kein Auftreten. Keine DoD-Zeile verlangt, was „Ausdrücklich NICHT“ oder „Benannt
    statt gebaut“ ausschließt (Verifikation, Negativbefund).
- **Beleg der Pflichtläufe nach
  [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 (V-3):**
  - Lauf des Bauers auf `cb6e2a5b` (Hauptzweig): `make durchstich`, `make durchstich-keycloak` und
    `make durchstich-ganzer-weg` je Exit 0. Er stand bis zu dieser Closure in keinem Artefakt, nur in der Aussage des
    Auftrags.
  - Änderungen seit `cb6e2a5b` in `iam/` und `blf/` (`git diff --stat cb6e2a5b..origin/main -- iam blf`): fünf Dateien,
    31 Zeilen hinzu, 11 weg, allein KDoc und Test-Code: `blf/…/blf/api/Rules.kt` (KDoc, aus `slice-112`),
    `open-iam-provisioning/…/Revocations.kt` (KDoc, Nacharbeit), `Doubles.kt`, `ProvisioningFixture.kt` und
    `StandardRolleAusserhalbPositivlisteTest.kt` (Test-Code, Nacharbeit). Der Produktcode des Bauers gilt damit für
    den Stand, den die Läufe belegen.
  - Neu gefahren in dieser Closure, Arbeitsbaum außerhalb des Repos (`git worktree` von `origin/main`), Commit
    `7d8c594c` auf dem Hauptzweig, nacheinander: `make gates`, `make durchstich`, `make durchstich-keycloak`,
    `make durchstich-ganzer-weg`, je Exit 0. Docker war frei (`docker ps` ohne fremde Läufe). Der Beleg gilt, solange
    sich `iam/` und `blf/` auf dem Hauptzweig bis zur Übernahme nicht über KDoc und Tests hinaus ändern.
- **Was hat funktioniert:** Die Mutationstabelle des Plans trug: Review (15 Mutationen, elf an Stellen ohne Zeile) und
  Verifikation (sechs) fuhren sie nach; die Zeilen, die rot sein sollten, waren rot (vier Fälle, zwei Fälle bzw. 58
  bestehende), die zwei äquivalenten grün. Der Fall auf Auftragsebene mit einem Ziel, das die Standard-Rolle wie der
  Connector beantwortet, fand den Fehler dort, wo er saß: im Aufrufer, nicht im Connector. Die Lücke in `SPEC-137`
  Nr. 11 a) (Bedingung „innerhalb der Positivliste“ der Entzugsvorgabe) meldete der Bauer als Lücke und baute sie
  nicht in Stille; der Architect hat sie am 2026-12-03 geschärft (`bdddcc3d`), der Schnitt folgt der Schärfung. Die
  Verifikation hat die Schärfung ein zweites Mal gegen `SPEC-137` Nr. 8 und `SPEC-220` Nr. 6 a) gelesen.
- **Was ging anders als geplant:**
  - **Lesart von `SPEC-137` Nr. 11 a):** Der Plan trug sie als Risiko; der Bauer meldete die Lücke, `bdddcc3d` hat sie
    geschärft (Ausgang „entfallen“). Review F-2: Der Plan-Kopf nannte `SPEC-137` Nr. 11 a) nicht, obwohl der Schnitt an
    ihr hängt; nachgezogen.
  - **Review F-1, F-3, F-4, F-5, F-7:** KDoc von `Revocations.goal` nannte die Bedingung nicht (F-1, KDoc in
    `0ac91d87`); zwei Stellen ohne beobachtbare Wirkung als zweite Stelle geführt (F-3, als äquivalent in die
    Mutationstabelle aufgenommen); Zweig „nicht vergleichen“ ohne Fall (F-4, fünfter Fall); `apply`-Zweig von
    `violatingGrant` ohne Fall (F-5, Zweig entfernt); Pfade hinter der gemeinsamen Stelle ohne eigenen Fall (F-7,
    Grenze in §6).
  - **Review F-6 ist überholt (V-4):** Das Review las in `SPEC-137` Nr. 8 kein „auch nicht zum Lesen“; der Wortlaut
    steht seit `c090682e` (2026-12-03). Kein Gang an den Architect nötig. Warum das Review ihn nicht sah, ist nicht
    belegt (ein Stand ohne `c090682e` ist möglich; V-4 nennt nur, dass der Zusatz zu `cb6e2a5b` und `bdddcc3d` noch
    fehlte); es wird deshalb nicht gezählt.
  - **V-1:** §3 führte `ProvisioningFixture.kt` nicht in der Dateitabelle, und die Tabelle „Fälle je Zusage“ nannte vier
    Fälle statt fünf; in der Closure berichtigt (§3).
  - **V-2:** §6 trug für sechs von sieben Risiken „bei Closure“; die Ausgänge stehen jetzt in §6, die zwei Grenzen und
    das Risiko des Doubles bleiben offen mit Trigger bzw. Träger.
  - **V-3:** Der Beleg der Durchstiche stand in keinem Artefakt; er steht oben mit Commit und Dateiliste.
  - **V-5 (§1 gegen den Schnitt):** §1 sagt, der Slice berühre allein die Standard-Rolle. Gebaut ist die breitere
    Fassung: `permitted()` kürzt jede Zuordnung außerhalb der Positivliste, DoD (1) sagt es so; das Ergebnis ändert sich
    allein bei der Standard-Rolle, weil das Ziel die übrigen nie vor der Positivliste ablehnte (§3 „Betroffene Arten“).
    §1 bleibt als Plan-Wortlaut stehen und wird hier berichtigt; die DoD sagt nichts Ungebautes zu.
  - **V-6:** `FakeTarget.violatingGrant` beantwortet allein `readState` wie der Connector; die Seite von `apply` hält
    `assertNeverSeen`. DoD (1) „wie der Keycloak-Connector beantwortet“ gilt für das Lesen.
- **Steering-Loop-Eintrag:** **Gezählt, nicht verkörpert:** Alle vier Klassen, die der Lauf trifft, sind verkörpert,
  und das Review fand sie, nicht der Bauer: `tragende-stelle-ohne-fall` (F-4, F-5, F-7: die Mutation an Stellen ohne
  Zeile), `kopf-des-plans-hinter-diff-und-dod` (F-2), `plan-tabelle-neben-dem-code` (V-1, F-3) und
  `beleg-und-gelaufener-stand-getrennt` (V-3). Die Regeln stehen in den Skills und Commands der Rollen; sie hielten im
  Review und in der Verifikation, nicht im Bau. Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
  **Benannte Spec-Lücke:** `SPEC-137` Nr. 11 a): Die Entzugsvorgabe nennt allein Zuordnungen der Positivliste; Nr. 8
  trägt „auch nicht zum Lesen“. Die Lücke ist entschieden (`bdddcc3d`, `c090682e`), nicht offen; gemeldet hat sie der
  Bauer, nicht ein Review. **Kein neuer Sensor:** Die Antwort des Connectors auf die Standard-Rolle in der Vorgabe hält
  kein Durchstich (§6, zweites Risiko); der Träger ist die Zeile `wave-006-adapter` der Roadmap.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-118.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-4, F-5, F-7)
  - `BEO-ALL/kopf-des-plans-hinter-diff-und-dod` (F-2)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (V-1, F-3)
  - `BEO-ALL/beleg-und-gelaufener-stand-getrennt` (V-3)
  - Keine Klasse trifft: `dod-sagt-ungebautes-zu` (V-5 betrifft §1, nicht die DoD, und geht in die andere Richtung:
    der Plan sagt weniger, als gebaut ist); `korrektur-erzeugt-neue-luecke` (der Slice trägt die Folge einer
    Korrektur aus `slice-108`, erzeugt aber keine neue Lücke; der Zähler bleibt);
    `festlegung-folgt-dem-code-ohne-lesung` (der Bauer hat die Stelle des Codes gelesen und die Lücke gemeldet).
  - Schwelle 3: Die vier Klassen tragen den Ausgang `verkörpert`; durch diese Closure erreicht keine Klasse mit dem
    Stand `offen` 3 Dateien. Unabhängig von diesem Slice steht `BEO-ALL/messung-unter-fremdlast` mit drei Dateien
    (`slice-001`, `slice-007`, `slice-036`) auf `offen`: Der Lese-Schritt der Welle-Closure (`modul-06-roadmap.md`)
    weist ihr den Ausgang zu; diese Closure verkörpert sie nicht.
- **Folge-Slices:** keiner neu. Träger der offenen Punkte: die Zeile `wave-006-adapter` der
  [Roadmap](../in-progress/roadmap.md) (Fall der Standard-Rolle gegen die echte Instanz); die zwei Grenzen aus §6
  tragen einen Trigger, keinen Slice.
- **Carveouts:** [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) führt den Rest von R-30
  („Ausgang am Auftrag“, in der Zeile `slice-108` zugeschrieben): Er ist mit diesem Slice geschlossen. Die Zeile R-30
  bleibt wie sie ist; eine Geschichtszeile hält es fest, und `slice-118` steht in der Folge-Slice-Liste. Der Slice
  ändert keine andere Zeile. Die Roadmap-Zeile `wave-005-iam` nennt „Reihenfolge Positivliste vor Lesen: `slice-118`“
  nicht mehr, weil der Slice den Gegenstand erledigt.
- **Risiken aus §6:** alle mit Ausgang: drei entfallen (Differenzen des Treffers, weitere Arten, Lesart), eines bei
  entfallenem Pfad eingetreten und behoben (zwei Zweige ohne Fall), drei weiter offen mit Träger bzw. Trigger (Double
  gegen den Connector, Pfade ohne eigenen Fall, weiterer Aufrufer von `Revocations.goal`).
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: keiner angelegt; die Zeile
  `wave-006-adapter` ist Träger, keine Slice-Datei. Register: die vier Dateien oben; jedes Verzeichnis trägt ein nicht
  leeres `evidence/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/korrektur-erzeugt-neue-luecke` trifft den Gegenstand; der
Zähler bleibt, der Slice setzt keinen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
