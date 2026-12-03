# Slice slice-116: Abgewiesene Entzüge im Ergebnis von `apply`

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (p),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel).
Herkunft: [Review von slice-113](../../../reviews/2026-12-02-slice-113.md) (F-1, F-2, F-3; Punkte (1) und (4) der
Abweichungen).

**Berührte Spec-Stellen:** `SPEC-450` Nr. 2 (Ergebnis von `apply`) · `SPEC-137` Nr. 11 c) (3) — beide werden
geschärft (Punkt 1); `SPEC-138` (Ergebnis, Verifikation) · `SPEC-139` · `SPEC-210` — gelesen, nicht geändert.

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-116.

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Das zusätzliche Lesen vor dem dauerhaften Ende eines Auftrags unterscheidet einen abgewiesenen Entzug von
einem ausstehenden. Heute wertet `readBeforeEnd` in `OrderProcessor` allein „Treffer ohne Fehler“ und prüft nicht,
ob `differences` noch einen `REVOKE` zeigen. Das Lesen kann deshalb einen abgewiesenen Entzug nicht von einem
angenommenen, aber wirkungslosen oder noch nicht sichtbaren trennen. Probe P-1 des Reviews: `editor` ist abgewiesen,
`viewer` angenommen und wieder gesetzt; der Auftrag endet `QUARANTINED` mit `INSUFFICIENT_RIGHTS` und
`roles=[editor, viewer]`, obwohl `viewer` nie abgewiesen und nie verifiziert war. Probe P-2: Das
Sichtbarkeitsfenster (`TARGET_VISIBILITY_WINDOW`) wird nicht befragt.

**Festlegung des Architect (2026-12-02):**

- `ProvisioningResult` (`SPEC-450`, `SPEC-138`) nennt die **abgewiesenen Entzüge** des Aufrufs: eine Liste der
  Entzüge, die das Ziel dauerhaft abwies, je mit Art und Schlüssel wie in `differences`. `KeycloakTarget` füllt sie.
- `readBeforeEnd` wertet danach: Bleibt im Lesen ein Entzug in `differences`, der nicht abgewiesen ist, ist der Entzug
  ausstehend; der Auftrag bleibt offen (`RETRYABLE`, als Versuch) mit dem Grund des Lesens und endet nicht mit der
  Abweisung. Sind alle noch sichtbaren Entzüge abgewiesen, endet der Auftrag mit dem `reasonCode` der ersten
  Abweisung.
- Das Sichtbarkeitsfenster gilt: Ein wirksamer Entzug, der im Fenster noch nicht sichtbar ist, lässt den Auftrag
  offen bis zum Ende des Fensters.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Änderung des Wiederholungsverhaltens** (Backoff, Zahl der Versuche, `PROVISIONING_MAX_READ_RETRIES`) — der Slice
  ändert allein, wann das Lesen den Auftrag offen hält; wann ein Versuch beginnt und wie viele es gibt, regelt
  `SPEC-210` und bleibt. Das zusätzliche Lesen zählt weiter als Versuch, nicht als lesende Wiederholung.
- **Neue Fehlerklasse oder neuer `reasonCode`** — der offene Auftrag trägt den Grund des Lesens, das Ende den
  `reasonCode` der Abweisung; beide gibt es. Eine neue Klasse wäre eine Änderung von `SPEC-139`.
- **Das Lesen selbst** (wann gelesen wird, die Verzweigung `FAILED`) — Gegenstand von
  [slice-113](../done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md); dieser Slice
  setzt auf dessen Stand auf.
- **Das Lastenheft** — [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) sagt das Verhalten
  schon („verifiziert oder abgewiesen“); es schärft die Spezifikation, nicht die Zusage.
- **Andere Ziele als Keycloak** — nur `KeycloakTarget` weist Entzüge einzeln ab; ein Ziel, das die Angabe nicht
  liefert, liefert `null`, und das Verhalten bleibt wie bisher. Die leere Liste ist die Angabe „keiner abgewiesen“
  und schaltet die neue Wertung ein.

## 2. Definition of Done

Drei Liefer-Punkte:

- [ ] **(1) Spezifikation (eigener, reviewter Commit, vor dem Code):** `SPEC-450` Nr. 2 nennt die abgewiesenen
      Entzüge im Ergebnis von `apply` (Typ, Art und Schlüssel wie in `differences`, leer, wenn keiner abgewiesen
      ist). `SPEC-137` Nr. 11 c) (3) legt die Regel für das zusätzliche Lesen fest: ein sichtbarer, nicht abgewiesener
      Entzug hält den Auftrag offen, auch im Sichtbarkeitsfenster; Ende mit dem `reasonCode` der ersten Abweisung,
      wenn jeder noch sichtbare Entzug abgewiesen ist. Die Spezifikation nennt weder Slice noch ADR.
- [ ] **(2) Code:** `ProvisioningResult` trägt die abgewiesenen Entzüge; `KeycloakTarget` füllt sie aus den
      Antworten des Ziels; `readBeforeEnd` wertet sie wie in §1 und beachtet `TARGET_VISIBILITY_WINDOW`. Ein Ziel
      ohne Angabe verhält sich wie bisher.
- [ ] **(3) Fälle mit Mutation:** P-1 (`editor` abgewiesen, `viewer` angenommen und wieder gesetzt: der Auftrag bleibt
      offen, nicht `QUARANTINED` mit `INSUFFICIENT_RIGHTS`) und P-2 (Entzug im Fenster noch nicht sichtbar: offen bis
      zum Ende des Fensters) als Tests; je ein Wächter, rot unter der Mutation: „abgewiesen“ wird mit „ausstehend“
      gleichgesetzt, und umgekehrt. Je Mutation rot, mit Stand und Commit auf dem Hauptzweig.
      Die Fälle aus F-2 und F-3 des Reviews (X-1 bis X-4) trägt
      [slice-113](../done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md).
- [ ] `make docs-check` und `make gates` grün.
- [ ] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) nennt Produktcode
      unter `iam/`).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-450` Nr. 2, `SPEC-137` Nr. 11 c) (3)) | update, eigener Commit | Punkt 1 |
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/Provisioning.kt` | update | Punkt 2: Feld |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/…/KeycloakTarget.kt` | update | Punkt 2 |
| `iam/application/open-iam-provisioning/src/main/kotlin/…/OrderProcessor.kt` | update | Punkt 2: `readBeforeEnd` |
| `iam/application/open-iam-provisioning/src/test/kotlin/…` (`Doubles.kt`, `RevocationOutcomeTest.kt`) | update | Punkt 3 |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/…` | update | Punkt 3: Fall zur Liste |
| `harness/README.md` §Sensors | update, falls ein Target neue Fälle fährt | `AGENTS.md` §4 |
| `docs/reviews/<datum>-slice-116-….md` | neu | Review-Report |

Test: Der engste Sensor ist `RevocationOutcomeTest`, dann die Tests von `KeycloakTarget`; dann `make gates` und die
drei Durchstiche. Reihenfolge: Spezifikation zuerst, reviewt, dann Code.

**Plan der Umsetzung (Schritt 4, Code folgt der Spezifikation `SPEC-450` Nr. 2 h) und `SPEC-137` Nr. 11 c) (3)):**

- `Provisioning.kt` (Port): neuer Typ `RejectedRevocation(kind: DifferenceKind, name, reasonCode)`;
  `ProvisioningResult.rejectedRevocations: List<RejectedRevocation>? = null`. Ein Ziel, das die Angabe nicht liefert,
  ändert sich nicht: der Vorgabewert ist `null`. Kein weiterer Port und kein weiteres Ziel ändert sich.
- `Revocations.kt`: reine Funktion `outstanding(observed, rejected)`: die Einträge von `differences` der Arten
  `REVOKE`, `DEACTIVATE`, `DELETE` (die Entzüge nach `SPEC-137` Nr. 11), die nicht in `rejected`
  stehen (Vergleich nach `kind` und `name`).
- `OrderProcessor.readBeforeEnd` wertet nach dem Lesen mit genau einem Treffer: Liste `null` → Ende mit dem Grund der
  Abweisung aus `failure` (wie bisher); Liste angegeben und `outstanding` nicht leer → offen: im laufenden
  Sichtbarkeitsfenster `visibilityWait` (kein neuer Versuch, kein `apply` bis zum Ende des Fensters), sonst `RETRYABLE`
  als Versuch ohne eigenen `reasonCode`; `outstanding` leer → Ende mit dem `reasonCode` des ersten Eintrags der Liste,
  bei leerer Liste mit dem aus `failure`. Die Zweige des Lesens (Fehler, kein Treffer, mehrere Treffer) bleiben.
  `settleFailed` reicht die Liste weiter; `OrderProcessor` bleibt unter den Schwellen von `make solid-check`, die
  Auswertung liegt in kleinen Funktionen.
- `KeycloakTarget`: `Collected` zieht in eine eigene Datei (`Rejections.kt`, intern) und führt je Entzug `kind`/`name`
  (`DEACTIVATE`/`enabled`, `REVOKE`/Name der Zuordnung) mit dem `reasonCode` der Abweisung, in der Reihenfolge der
  Entzüge im `apply`; `Write` trägt die Entzüge, die ein Aufruf deckt (ein Aufruf für mehrere Realm-Rollen: jede
  Rolle ist abgewiesen). Das Ergebnis jedes `apply` trägt die Liste (angegeben, ohne Abweisung leer); nennt ein
  abgewiesener Entzug keinen `reasonCode`, ist die ganze Liste `null`.
- Tests: `FakeTarget` bekommt eine Schalter-Eigenschaft für das Ziel ohne Angabe (`null`) und füllt sonst die Liste wie
  Keycloak; `RevocationOutcomeTest` die Fälle P-1, P-2, leere Liste mit `PERMANENT`, `null`, Abgrenzung Versuch und
  Fenster; `RevocationsTest` die reine Funktion (auch `DELETE`, Nicht-Entzüge); im Keycloak-Test `TGT-CT-14` Fall 6
  (drei Ziele: abgewiesen und angenommen, ohne abgewiesenen Entzug, ohne Angabe) und ein Test von `Collected`.
- Weitergaben der Liste, je ein Fall: Ziel → Ergebnis (Keycloak-Test; Fake-Ziel), Ergebnis → `readBeforeEnd`
  (`settleFailed`, `RevocationOutcomeTest`), `readBeforeEnd` → Zustand des Auftrags (offen / Ende mit Code).
- Mutationen in einer Wegwerfkopie des committeten Stands, Tabelle unten.
- Ausdrücklich nicht in diesem Lauf: `spec/`, Backoff, Zahl der Versuche, ein Lease-Fall nach `apply` (V-5, N-1: die
  Grenze bleibt benannt, §6), andere Ziele als Keycloak.

**Fortschreibung nach Review und Verifikation (Schritt 4, 6→4):**

- **Typänderung am Port (F-8).** `Difference` trägt zusätzlich `grant: TargetGrant?`, `old` und `new` (je
  `List<TypedValue>?`), `RejectedRevocation` trägt `grant`; `ProvisioningResult` bekam `rejectedRevocations`.
  Konstruktor und `copy` der drei Typen in `open-iam-api` ändern sich, binär inkompatibel (quellkompatibel durch
  Vorgabewerte `null`); ein eigener Connector braucht eine Neuübersetzung. Die Spezifikation legt den Typ von `old`
  und `new` nicht fest; gewählt ist `List<TypedValue>?`, weil ein Feld mehrwertig sein kann.
- **Vergleich (F-1).** Die Wertung vergleicht `Revocations.outstanding` im Framework nach `kind`, `name` und `grant`
  (Art, `qualifier`, Name der Zuordnung); der Connector vergleicht nichts neu, er nennt `kind`, `name` und `grant` in
  `readState` (bei `ASSIGN` und `REVOKE`) und in der Liste (bei `REVOKE`). Nennt ein abgewiesener `REVOKE` kein
  `grant`, liefert `KeycloakTarget` `null` für die Liste.
- **Alle vier Arten (F-2).** `outstanding` zählt auch `ATTRIBUTE`, wenn ein Wert aus `old` in `new` fehlt (ohne `new`:
  jeder Wert); allein Hinzufügen ist kein Entzug. Grenze: Kein Ziel im Repo liefert `ATTRIBUTE`-Differenzen; die Fälle
  laufen über `FakeTarget.extraDifferences`. `Revocations.pending` (Entscheidung vor `apply`) zählt `ATTRIBUTE` weiter
  nicht und bleibt unverändert.
- **Zustand im Fenster.** Gewählt ist `RECONCILING` nach `SPEC-138` Nr. 5 (`visibilityWait`), weil `RETRYABLE` im
  nächsten Lauf sofort wieder `apply` riefe und das Fenster übergehen würde. `CONNECTOR_RETRYABLE` ist die
  Klassifikation nach `SPEC-139`, kein gespeichertes Feld; `lastErrorCode` bleibt in offenen Pfaden `null`, nur
  `quarantine` setzt ihn.
- **Erschöpfung der Versuche und Fenster (F-4), vom Architect entschieden.** (a) Bei erschöpften Versuchen gilt
  `RETRIES_EXHAUSTED` (`SPEC-210`, `SPEC-165`); der Grund der Abweisung steht im Log (`lastFailure` des Laufs), nicht
  im Auftrag. Benannte Grenze mit Trigger: ein Betreiber braucht den Grund der Abweisung nach der Erschöpfung (§6).
  (b) Bei einem Ziel mit Sichtbarkeitsfenster führt `SPEC-138` Nr. 5 das erneute Lesen im Fenster ohne Code; nach dem
  Ende des Fensters gilt, was die Versuche sagen: `RETRYABLE` als Versuch, dann Erschöpfung. Keine neue Spec-Stelle.
- **`pending` und `ATTRIBUTE` (Grenze).** `Revocations.pending` und `goal` zählen das Entfernen eines Werts nicht,
  `outstanding` zählt es; `TargetObject` trägt keine Felder, daher stimmen beide überein. Träger der Angleichung ist
  `slice-114`, der die Felder ergänzt; die Kopplung steht in der KDoc von `pending`. Eine gemeinsame Funktion wäre
  keine billige Änderung (`pending` entscheidet über `apply`), das Verhalten bleibt.
- **Typ von `old` und `new` (Architect legt fest).** `List<TypedValue>?` ist im Code gewählt; die Spezifikation legt
  den Typ nicht fest. Der Architect legt ihn im Block „Typen“ von `SPEC-450` fest; der Code ändert sich nicht.
- **P-1 für ein Ziel ohne Angabe (`null`).** Der Rechte-Rest bleibt dort, wo ein Ziel die Liste nicht liefert; Träger
  ist `wave-006-adapter` der Roadmap (§6).
- **Gleichnamige Zuordnungen und mehrwertiges Feld (P-3).** Fälle in `RejectedRevocationsTest` (Realm-Rolle und
  Client-Rolle `ops`, mehrwertiges Feld) und `KeycloakTargetRejectedTest` (derselbe Name in `apply` und `readState`).

**Mutationen** (Wegwerfkopie als `git worktree` außerhalb des Repos, die Tests von `open-iam-provisioning` bzw.
`open-iam-connector-keycloak` auf beiden JDKs; rot heißt Exit 1 des Test-Tasks, die Zahl nennt die roten Fälle, jeder
einmal gezählt, mit vollem Fallnamen unterschieden). Stand: alle Zeilen außer Mc und G-9 bis G-13 auf `e9d2500`
(gefahren vor dem Rebase auf `807364f`, der allein `spec/` ändert); Mc und G-9 bis G-13 auf `a81dbe1` (gefahren vor
dem Rebase auf `323c42d`, der keinen Code ändert), nach Entfernen der ohne Wirkung gebliebenen Bedingung `new == null
||` in `outstanding`. Ohne Mutation sind alle Fälle der beiden Module grün; jede Mutation übersetzt. Reihe M, E, G-1,
G-2, G-7 und G-9 bis G-13 ändern `open-iam-provisioning`, die übrigen `open-iam-connector-keycloak`. Frühere Zählung
(Stand `65b4c47`): M-1 nannte 10 Fälle, gezählt wurde nach dem auf 100 Zeichen gekürzten Fallnamen, zwei Fälle mit
gleichem Anfang fielen zusammen; die Zahlen dieser Tabelle sind ungekürzt gezählt, die der Reihe E, G-1, G-2, G-7 und
G-9 bis G-13 ohne die Fälle des zuvor gefahrenen Keycloak-Moduls.

| # | Mutation | Ergebnis |
|---|---|---|
| M-1 | „abgewiesen“ gilt als „ausstehend“ (`outstanding` filtert die abgewiesenen nicht) | rot, 14 Fälle |
| M-2a | „ausstehend“ gilt als „abgewiesen“ (Filter umgekehrt) | rot, 18 Fälle |
| M-2b | jeder sichtbare Entzug gilt als abgewiesen | rot, 12 Fälle |
| M-3 | `null` wird wie die leere Liste gelesen | rot, 2 Fälle |
| M-4 | die leere Liste wird wie `null` gelesen | rot, 2 Fälle |
| M-5a | `reasonCode` des letzten statt des ersten Eintrags | rot, 1 Fall |
| M-5b | `reasonCode` aus `failure` statt aus der Liste | rot, 1 Fall |
| M-6 | Sichtbarkeitsfenster ignoriert (Zweig `waitsForVisibility()` entfernt) | rot, 1 Fall |
| M-7a | Versuchszählung im Fenster falsch (`attempts + 1`) | rot, 1 Fall |
| M-7b | Lesen außerhalb des Fensters zählt als lesende Wiederholung (`writeSent = false`) | rot, 3 Fälle |
| M-8 | Rückfall auf `failure` zu früh (leere Liste beendet sofort) | rot, 2 Fälle |
| M-9a | Weitergabe Ergebnis → `readBeforeEnd`: `null` statt der Liste | rot, 8 Fälle |
| M-9b | Weitergabe Ergebnis → `readBeforeEnd`: leere Liste statt der Liste | rot, 12 Fälle |
| M-10 | Weitergabe `readBeforeEnd` → `afterRead`: Liste verworfen | rot, 8 Fälle |
| M-11 | Zuordnen (`ASSIGN`) zählt als Entzug | rot, 6 Fälle |
| M-12 | Löschen (`DELETE`) zählt nicht als Entzug | rot, 1 Fall |
| M-13 | Deaktivieren (`DEACTIVATE`) zählt nicht als Entzug | rot, 1 Fall |
| K-1 | `KeycloakTarget` füllt die Liste nicht (`null`) | rot, 8 Fälle |
| K-2 | Liste im Pfad `FAILED` leer | rot, 5 Fälle |
| K-3 | Reihenfolge der Einträge vertauscht | rot, 2 Fälle |
| K-4 | `reasonCode` je Eintrag vertauscht (der erste Code für alle) | rot, 1 Fall |
| K-5 | vorübergehender Fehler gilt als Abweisung | rot, 1 Fall |
| K-6 | gemeinsamer Aufruf der Realm-Rollen nennt nur den ersten Entzug | rot, 1 Fall |
| K-7 | Deaktivieren geht nicht als Entzug in die Liste | rot, 2 Fälle |
| K-8 | fehlender `reasonCode` ergibt keine `null`-Liste | rot, 2 Fälle |
| K-9 | leere Liste wird `null` | rot, 4 Fälle |
| K-10 | fehlende Anmeldung gilt als Abweisung | rot, 3 Fälle |
| Y-8 | Entzug einer Client-Rolle ohne Eintrag in `Write.revokes` (F-3) | rot, 1 Fall |
| Y-9 | Name in `Write.revokes` klein geschrieben (F-3) | rot, 1 Fall |
| Y-10 | `TRANSPORT_NOT_SECURED` gilt als Abweisung (F-7) | rot, 1 Fall |
| Y-12a | `ALREADY_PRESENT` ohne Liste (F-7) | rot, 1 Fall |
| Y-12b | `STOPPED` vor den Entzügen ohne Liste (F-7) | rot, 1 Fall |
| Y-16 | Name des Deaktivierens in `differences` abweichend (F-3) | rot, 2 Fälle |
| Y-20 | Name des Deaktivierens in der Liste abweichend (F-3) | rot, 2 Fälle |
| E-1 | Erschöpfung: der offene Entzug zählt als lesende Wiederholung (F-4) | rot, 3 Fälle |
| E-2 | Erschöpfung: ein nicht abgewiesener Entzug endet sofort mit der Abweisung (F-4) | rot, 7 Fälle |
| G-1 | Vergleich nur nach `name` (F-1) | rot, 3 Fälle |
| G-2 | Vergleich nur nach `kind` und `name`, ohne `grant` (F-1) | rot, 2 Fälle |
| G-3 | Weitergabe Ziel → Ergebnis: `grant` nicht in der Liste | rot, 6 Fälle |
| G-4 | Weitergabe Ziel → Lesen: `REVOKE` ohne `grant` | rot, 2 Fälle |
| G-5 | Lesen: `ASSIGN` ohne `grant` | rot, 1 Fall |
| G-6 | `Write.revokes` ohne `grant` | rot, 5 Fälle |
| G-7 | Weitergabe Ergebnis → `readBeforeEnd`: `grant` entfernt | rot, 10 Fälle |
| G-8 | abgewiesener `REVOKE` ohne `grant` ergibt keine `null`-Liste | rot, 1 Fall |
| G-9 | `ATTRIBUTE` zählt nie als Entzug (F-2) | rot, 2 Fälle |
| G-10 | `ATTRIBUTE` zählt immer als Entzug (F-2) | rot, 2 Fälle |
| G-11 | `ATTRIBUTE`: Hinzufügen zählt als Entzug (F-2) | rot, 2 Fälle |
| G-12 | `ATTRIBUTE`: Wegfall mit Zugang zählt nicht (F-2) | rot, 2 Fälle |
| G-13 | `ATTRIBUTE` ohne `new`: nicht alle Werte (F-2; seit `a81dbe1` über `new != null &&`) | rot, 1 Fall |
| Mc | `ASSIGN` einer Client-Rolle ohne `qualifier` im `grant` (N-2) | rot, 1 Fall (`ASSIGN` einer Client-Rolle) |
| N-1 | Lease-Verlust im zusätzlichen Lesen nach `apply` | nicht gefahren, Grenze: kein Fall stellt die Lease innerhalb eines Laufs ab (V-5, N-1 von `slice-113`); das Lesen hat kein eigenes Lease-Budget |

Jede Weitergabe trägt rote Fälle: Ziel → Ergebnis (K-1, K-2, G-3), Ergebnis → `readBeforeEnd` (M-9a, M-9b, G-7),
`readBeforeEnd` → Auswertung (M-10, G-1, G-2). Das Ziel-Double `FakeTarget` ist nicht mutiert; die Fälle von
`open-iam-provisioning` halten die Wertung gegen sein Ergebnis, die von `open-iam-connector-keycloak` das Füllen gegen
einen HTTPS-Server. Grenzen: `ATTRIBUTE` läuft allein über das Double; `DELETE` ist allein in `RevocationsTest` belegt.

## 4. Trigger

**Start** (`next` → `in-progress`):
[slice-113](../done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md)
liegt in `done/`, und kein anderer Slice in `in-progress/` ändert `OrderProcessor.kt` oder
`Provisioning.kt`. Alle Punkte sind festgelegt.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Liste der abgewiesenen Entzüge erzwingt eine Änderung weiterer Ziele oder
  Ports über `KeycloakTarget` hinaus — der Punkt geht als eigener Slice nach `open/`.
- `in-progress` → `open` (blockiert): Das Review der Spezifikation (Punkt 1) fordert eine andere Form des Ergebnisses
  oder berührt einen Lastenheft-Satz — Change Request beim Menschen.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die drei Durchstiche sind grün auf dem verifizierten Stand,
und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Die Antwort des Ziels trennt „abgewiesen“ nicht je Entzug, sodass `KeycloakTarget` die Liste nicht füllen kann —
  **Ausgang:** bei Closure; dann gilt der Rückführungsgrund „zu groß“, und die Grenze steht in der KDoc der Stelle.
- Das Ende des Fensters hängt an der Uhr des Auftrags; ein Fall mit fester Uhr hält es — **Ausgang:** bei Closure.
- Das Lesen nach `apply` hat kein eigenes Lease-Budget, und kein Fall stellt die Lease innerhalb eines Laufs ab (N-1
  der Verifikation von `slice-113`, V-5): Wird das Fenster befragt, wird der Lauf länger. Der Slice nimmt einen Fall
  mit Lease-Verlust nach `apply` als Kandidaten auf oder lässt die Grenze benannt. — **Ausgang:** bei Closure.
- Ein Auftrag, der im Fenster offen bleibt, verliert den Grund der Abweisung bis zum Ende — **Ausgang:** bei Closure;
  der Fall hält, dass das Ende den `reasonCode` der ersten Abweisung trägt.
- Nach der Erschöpfung der Versuche trägt der Auftrag `RETRIES_EXHAUSTED`, der Grund der Abweisung nur das Log
  (`lastFailure` des Laufs). — **Ausgang:** Grenze benannt; Trigger: ein Betreiber braucht den Grund der Abweisung
  nach der Erschöpfung.
- `Revocations.pending` zählt `ATTRIBUTE` nicht, `outstanding` schon. — **Ausgang:** Grenze benannt; Träger
  `slice-114`, der die Felder in `TargetObject` ergänzt.
- Ein Ziel ohne Angabe (`null`) hält P-1 nicht. — **Ausgang:** Träger `wave-006-adapter` (Roadmap).
- Der Typ von `old` und `new` steht nur im Code. — **Ausgang:** Der Architect legt ihn im Block „Typen“ von `SPEC-450`
  fest.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
