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

- [x] **(1) Spezifikation (eigener, reviewter Commit, vor dem Code):** `SPEC-450` Nr. 2 nennt die abgewiesenen
      Entzüge im Ergebnis von `apply` (Typ, Art und Schlüssel wie in `differences`, leer, wenn keiner abgewiesen
      ist). `SPEC-137` Nr. 11 c) (3) legt die Regel für das zusätzliche Lesen fest: ein sichtbarer, nicht abgewiesener
      Entzug hält den Auftrag offen, auch im Sichtbarkeitsfenster; Ende mit dem `reasonCode` der ersten Abweisung,
      wenn jeder noch sichtbare Entzug abgewiesen ist. Die Spezifikation nennt weder Slice noch ADR.
      *Beleg:* neun Spec-Commits `a69221c`, `ce03426`, `679af90`, `267ff9e`, `50d5ade` (vor dem Code), `442485b`,
      `4a689c5`, `807364f`, `323c42d` (nach Review, Verifikation und Nachschau; Randformen kamen nach und nach, §7).
      Zweiter Leser w2; die ersten sieben nennen Nachschau und Verifikation als gelesen. `323c42d` las w2 vor dem
      Code (Nachricht im Kanal, kein Befund); `807364f` las w2 erst nach dem Code-Review und nach dieser Closure
      (Nachricht im Kanal am 2026-12-03, kein Befund, Wortlaut gleich der Entscheidung von w1).
- [x] **(2) Code:** `ProvisioningResult` trägt die abgewiesenen Entzüge; `KeycloakTarget` füllt sie aus den
      Antworten des Ziels; `readBeforeEnd` wertet sie wie in §1 und beachtet `TARGET_VISIBILITY_WINDOW`. Ein Ziel
      ohne Angabe verhält sich wie bisher. *Grenze:* Für ein Ziel mit `null` gilt P-1 nicht; Träger `wave-006-adapter`
      (§6).
- [x] **(3) Fälle mit Mutation:** P-1 (`editor` abgewiesen, `viewer` angenommen und wieder gesetzt: der Auftrag bleibt
      offen, nicht `QUARANTINED` mit `INSUFFICIENT_RIGHTS`) und P-2 (Entzug im Fenster noch nicht sichtbar: offen bis
      zum Ende des Fensters) als Tests; je ein Wächter, rot unter der Mutation: „abgewiesen“ wird mit „ausstehend“
      gleichgesetzt, und umgekehrt. Je Mutation rot, mit Stand und Commit auf dem Hauptzweig.
      Die Fälle aus F-2 und F-3 des Reviews (X-1 bis X-4) trägt
      [slice-113](../done/slice-113-lesen-aller-verlangten-entzuege-vor-dem-ende-des-auftrags.md).
      *Beleg:* Tabelle in §3 (Stand `e9d2500` bzw. `a81dbe1`, beide auf dem Hauptzweig); Verifikation 6 von 6,
      Nachschau 24 von 26 rot (zwei grün: Mc seither behoben, Mf benannt), Nachverifikation 8 von 8. *Grenzen:* P-3 und
      `ATTRIBUTE` laufen gegen Doubles, `DELETE` allein in `RevocationsTest` (§3, §6).
- [x] `make docs-check` und `make gates` grün: Nachverifikation auf `f440884` (`make gates` 45 s, Exit 0); die Closure
      auf `c760f40` (`make gates` Exit 0, mit dem Doku-Gate; Läufe in §7).
- [x] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) nennt Produktcode
      unter `iam/`): Nachverifikation auf `f440884` (57 s, 49 und 44 s, 37 s); die Closure auf `c760f40` (§7), weil
      `a81dbe1` danach `Revocations.kt` änderte.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review:
      Review w2 `2026-12-03-slice-116.md`, Nachschau w2 `2026-12-03-slice-116-nachschau.md`.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag (§7).
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-450` Nr. 2, `SPEC-137` Nr. 11 c) (3)) | update, eigener Commit | Punkt 1 |
| `iam/ports/open-iam-api/src/main/kotlin/io/github/pt9912/openiam/iam/api/Provisioning.kt` | update | Punkt 2: Feld |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/main/kotlin/…/KeycloakTarget.kt` | update | Punkt 2 |
| `iam/application/open-iam-provisioning/src/main/kotlin/…/OrderProcessor.kt` | update | Punkt 2: `readBeforeEnd` |
| `…/open-iam-provisioning/…/Revocations.kt`; `…/open-iam-connector-keycloak/…/Grants.kt`, `Rejections.kt` (neu) | update | Punkt 2: Wertung, Zuordnungen mit `grant`, Sammeln der Abweisungen |
| `iam/application/open-iam-provisioning/src/test/kotlin/…` (`Doubles.kt`, `RevocationOutcomeTest.kt`) | update | Punkt 3 |
| `iam/adapters/driven/connectors/open-iam-connector-keycloak/src/test/kotlin/…` | update | Punkt 3: Fall zur Liste |
| `harness/README.md` §Sensors | update, falls ein Target neue Fälle fährt | `AGENTS.md` §4 |
| `docs/reviews/<datum>-slice-116-….md` | neu | Review-Report |

Test: Der engste Sensor ist `RevocationOutcomeTest`, dann die Tests von `KeycloakTarget`; dann `make gates` und die
drei Durchstiche. Reihenfolge: Spezifikation zuerst, reviewt, dann Code.
**Umsetzung (Stand `c760f40`; gilt allein diese Fassung, sie ersetzt den Plan vor dem Code und dessen Fortschreibung
nach Review, Verifikation und Nachschau; Code folgt `SPEC-450` Nr. 2 h) und Nr. 5, `SPEC-137` Nr. 11 c) (3)):**

- **Port (`Provisioning.kt`).** Neuer Typ `RejectedRevocation(kind, name, grant, reasonCode)`; `Difference` trägt
  zusätzlich `grant: TargetGrant?`, `old` und `new` (je `List<TypedValue>?`, der Typ steht im Block „Typen“ von
  `SPEC-450`); `ProvisioningResult.rejectedRevocations: List<RejectedRevocation>? = null`. Ein Ziel, das die Angabe
  nicht liefert, ändert sich nicht (Vorgabe `null`). Konstruktor und `copy` der drei Typen in `open-iam-api` sind
  binär inkompatibel, quellkompatibel durch die Vorgabewerte; ein eigener Connector braucht eine Neuübersetzung (F-8).
  Kein weiterer Port und kein weiteres Ziel ändert sich.
- **Wertung (`Revocations.kt`).** `outstanding(observed, rejected)` nimmt die Einträge von `differences`, die ein
  Entzug nach `SPEC-137` Nr. 11 sind (`REVOKE`, `DEACTIVATE`, `DELETE`, und `ATTRIBUTE`, wenn ein Wert aus `old` in
  `new` fehlt, ohne `new` jeder Wert; allein Hinzufügen ist kein Entzug) und die nicht in `rejected` stehen. Verglichen
  wird im Framework nach `kind`, `name` und `grant` (Art, `qualifier`, Name der Zuordnung), an dieser einen Stelle;
  der Connector vergleicht nichts neu, er nennt `kind`, `name` und `grant` in `readState` (bei `ASSIGN` und `REVOKE`)
  und in der Liste (bei `REVOKE`). Nennt ein abgewiesener `REVOKE` kein `grant`, liefert `KeycloakTarget` für die
  ganze Liste `null`.
- **`readBeforeEnd` (`OrderProcessor.kt`).** Nach dem Lesen mit genau einem Treffer: Liste `null` → Ende mit dem Grund
  der Abweisung aus `failure` (wie bisher); Liste angegeben und `outstanding` nicht leer → offen: im laufenden
  Sichtbarkeitsfenster `RECONCILING` nach `SPEC-138` Nr. 5 (`visibilityWait`, kein neuer Versuch, kein `apply` bis
  zum Ende des Fensters), sonst `RETRYABLE` als Versuch ohne gespeicherten Code; `outstanding` leer → Ende mit dem
  `reasonCode` des ersten Eintrags der Liste, bei leerer Liste mit dem aus `failure`. `CONNECTOR_RETRYABLE` ist die
  Klassifikation nach `SPEC-139`, kein gespeichertes Feld; `lastErrorCode` bleibt in offenen Pfaden `null`, nur
  `quarantine` setzt ihn. Die Zweige des Lesens (Fehler, kein Treffer, mehrere Treffer) bleiben; `settleFailed` reicht
  die Liste weiter; `OrderProcessor` bleibt unter den Schwellen von `make solid-check`.
- **Erschöpfung der Versuche und Fenster (F-4, vom Architect entschieden).** (a) Bei erschöpften Versuchen gilt
  `RETRIES_EXHAUSTED` (`SPEC-210`, `SPEC-165`); der Grund der Abweisung steht im Log (`lastFailure` des Laufs), nicht im
  Auftrag (Grenze, §6). (b) Bei einem Ziel mit Sichtbarkeitsfenster führt `SPEC-138` Nr. 5 das erneute Lesen im Fenster
  ohne Code; nach dem Ende des Fensters gilt, was die Versuche sagen: `RETRYABLE` als Versuch, dann Erschöpfung. Keine
  neue Spec-Stelle.
- **`KeycloakTarget`.** `Collected` liegt in `Rejections.kt` (intern) und führt je Entzug `kind`/`name`/`grant`
  (`DEACTIVATE`/`enabled` ohne `grant`, `REVOKE`/Name der Zuordnung) mit dem `reasonCode` der Abweisung, in der
  Reihenfolge der Entzüge im `apply`; `Write.revokes` (`Grants.kt`) trägt die Entzüge, die ein Aufruf deckt (ein Aufruf
  für mehrere Realm-Rollen: jede Rolle ist abgewiesen). Jedes Ergebnis von `apply` trägt die Liste (angegeben, ohne
  Abweisung leer, auch bei `ALREADY_PRESENT`, `STOPPED` und `FAILED`); ein vorübergehender Fehler, eine fehlende
  Anmeldung und `TRANSPORT_NOT_SECURED` sind keine Abweisung; nennt ein abgewiesener Entzug keinen `reasonCode`, ist
  die ganze Liste `null`.
- **Tests.** `FakeTarget` hat einen Schalter für das Ziel ohne Angabe (`null`), füllt sonst die Liste wie Keycloak und
  trägt `extraDifferences`. `RejectedRevocationsTest`: P-1, P-2, P-3 (Realm- und Client-Rolle `ops`), leere Liste mit
  `PERMANENT`, `null`, Abgrenzung Versuch und Fenster, Erschöpfung; `RevocationsTest`: die reine Funktion (auch
  `DELETE`, `ATTRIBUTE`, Nicht-Entzüge); `KeycloakTargetRejectedTest`: `TGT-CT-14` Fall 6 (drei Ziele: abgewiesen und
  angenommen, ohne abgewiesenen Entzug, ohne Angabe), ein Test von `Collected`, derselbe Name in `apply` und
  `readState`.
- **Weitergaben der Liste, je ein roter Fall:** Ziel → Ergebnis (Keycloak-Test, Fake-Ziel), Ergebnis →
  `readBeforeEnd` (`settleFailed`), `readBeforeEnd` → Zustand des Auftrags (offen / Ende mit Code).
- **Grenzen (Ausgänge in §6):** `Revocations.pending` und `goal` zählen das Entfernen eines Werts nicht, `outstanding`
  zählt es; `TargetObject` trägt keine Felder, daher stimmen beide überein, die Kopplung steht in der KDoc von
  `pending`. Eine gemeinsame Funktion wäre keine billige Änderung (`pending` entscheidet über `apply`). Kein Ziel im
  Repo liefert `ATTRIBUTE`-Differenzen; die Fälle laufen über `FakeTarget.extraDifferences`.
- **Nicht in diesem Lauf:** `spec/` (die Spec-Commits stehen vor und nach dem Code getrennt), Backoff, Zahl der
  Versuche, ein Lease-Fall nach `apply` (V-5, N-1 von `slice-113`), andere Ziele als Keycloak.

**Mutationen** (Wegwerfkopie als `git worktree` außerhalb des Repos, die Tests von `open-iam-provisioning` bzw.
`open-iam-connector-keycloak` auf beiden JDKs; rot heißt Exit 1 des Test-Tasks, die Zahl nennt die roten Fälle, jeder
einmal gezählt, mit vollem Fallnamen unterschieden). Stand: alle Zeilen außer Mc und G-9 bis G-13 auf `e9d2500`
(gefahren vor dem Rebase auf `807364f`, der allein `spec/` ändert); Mc und G-9 bis G-13 auf `a81dbe1` (gefahren vor
dem Rebase auf `323c42d`, der keinen Code ändert), nach Entfernen der ohne Wirkung gebliebenen Bedingung `new == null
||` in `outstanding`. Ohne Mutation sind alle Fälle der beiden Module grün; jede Mutation übersetzt. Reihe M, E, G-1,
G-2, G-7 und G-9 bis G-13 ändern `open-iam-provisioning`, die übrigen `open-iam-connector-keycloak`. Die Zahlen sind
ungekürzt gezählt (eine Zählung nach dem auf 100 Zeichen gekürzten Fallnamen ließ zwei Fälle mit gleichem Anfang
zusammenfallen); bei der Reihe E, G-1, G-2, G-7 und G-9 bis G-13 ohne die Fälle des zuvor gefahrenen Keycloak-Moduls.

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
einen HTTPS-Server. Grenzen: `ATTRIBUTE` läuft allein über das Double; `DELETE` ist allein in `RevocationsTest` belegt;
die Mutation Mf der Nachschau (ein abgewiesener `REVOKE` ohne `grant` weist jeden `REVOKE` des Namens ab) bleibt
grün, Wirkung allein bei einem Ziel, das `SPEC-450` Nr. 5 bricht.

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

Jedes Risiko trägt seinen Ausgang (eingetreten · entfallen · gehalten · benannte Grenze mit Träger oder Trigger).

- Die Antwort des Ziels trennt „abgewiesen“ nicht je Entzug, sodass `KeycloakTarget` die Liste nicht füllen kann —
  **Ausgang: entfallen.** Keycloak antwortet je Aufruf; K-1 bis K-10 und G-3 sind rot, die Rückführung „zu groß“
  trat nicht ein.
- Das Ende des Fensters hängt an der Uhr des Auftrags — **Ausgang: gehalten.** Der Fall zu P-2 läuft mit fester Uhr;
  M-6 und M-7a sind rot, ebenso das Ignorieren des Fensters in Verifikation (V4) und Nachverifikation („Fenster“).
- Ein Auftrag, der im Fenster offen bleibt, verliert den Grund der Abweisung bis zum Ende — **Ausgang: entfallen.** Der
  Fall „erster Eintrag“ hält, dass das Ende den `reasonCode` der ersten Abweisung trägt (M-5a, M-5b rot).
- Das Lesen nach `apply` hat kein eigenes Lease-Budget, und kein Fall stellt die Lease innerhalb eines Laufs ab (V-5
  und N-1 von `slice-113`): Wird das Fenster befragt, wird der Lauf länger. — **Ausgang: benannte Grenze, kein
  Fall.** Trigger: ein Fall stellt die Lease innerhalb eines Laufs ab; `slice-114` (Punkt 1, F-12) baut einen solchen
  Fall für `recordCreation` und kann den Lesepfad mitnehmen.
- **F-1:** Entzüge gleichen Namens aus Realm- und Client-Rolle sind nach `name` allein nicht zu trennen — **Ausgang:
  eingetreten, behoben** (`Difference` und `RejectedRevocation` führen `grant`; G-1 bis G-8 rot, P-3 und die Proben
  P-A bis P-D der Nachschau).
- **F-2:** Die vierte Art `ATTRIBUTE` fehlte in `outstanding` — **Ausgang: eingetreten, behoben für `outstanding`**
  (G-9 bis G-13 rot); `pending` und `goal` siehe N-4.
- **F-3:** Name und Schreibweise der Entzüge in `apply` und `readState` — **Ausgang: eingetreten, behoben** (Y-8, Y-9,
  Y-16, Y-20 rot; Fall „nennen apply und das Lesen jeden Entzug unter demselben Namen“).
- **F-4, Erschöpfung:** Nach der Erschöpfung der Versuche trägt der Auftrag `RETRIES_EXHAUSTED`, der Grund der
  Abweisung nur das Log (`lastFailure` des Laufs). — **Ausgang: benannte Grenze.** Trigger: ein Betreiber braucht den
  Grund der Abweisung nach der Erschöpfung; ein Slice-Träger besteht nicht.
- **F-4, `VERIFICATION_MISMATCH` im Fenster:** — **Ausgang: entschieden** vom Architect (§3, (b)): das erneute Lesen im
  Fenster führt keinen Code, danach gelten die Versuche; keine neue Spec-Stelle.
- **N-4:** `Revocations.pending` zählt `ATTRIBUTE` nicht, `outstanding` schon. — **Ausgang: benannte Grenze**, Träger
  `slice-114` (Punkt 1); heute wirkungslos, weil `TargetObject` keine Felder führt.
- **N-5:** Der Typ von `old` und `new` stand nur im Code. — **Ausgang: erledigt** mit dem Spec-Commit `323c42d`
  (Block „Typen“ von `SPEC-450`).
- **F-8:** `ProvisioningResult`, `Difference` und `RejectedRevocation` sind binär inkompatibel geändert. — **Ausgang:
  benannte Grenze**: quellkompatibel durch Vorgabewerte; `SPEC-079` führt für Erstversionen keine Referenzversion, ein
  Gate dafür führt das Repo nicht. Trigger: das API-Kompatibilitäts-Gate wird Gate dieses Repos, oder ein Connector
  außerhalb des Repos entsteht.
- Ein Ziel ohne Angabe (`null`) hält P-1 nicht. — **Ausgang: offen mit Träger** `wave-006-adapter` (Roadmap: „je
  Connector, der Entzüge ausführt, die Angabe `rejectedRevocations`“); R-41b in CO-008.
- `ATTRIBUTE` läuft allein über das Ziel-Double, und ob Keycloak den Fall als `notApplicable` meldet (`TGT-CT-14`),
  hält kein Fall (N-2 der Nachverifikation); `DELETE` ist allein in `RevocationsTest` belegt. — **Ausgang: benannte
  Grenze.** Trigger: ein Ziel liefert eine `ATTRIBUTE`-Differenz oder weist ein Löschen einzeln ab; Träger
  `wave-006-adapter`.
- N-6: `outstanding` vergleicht die Werte aus `old` und `new` genau, ohne die Familienregel nach `SPEC-138` Nr. 7
  („soweit der Standard der Familie es vorsieht“); ein abgewiesener `REVOKE` ohne `grant` weist keinen ab (Mf grün,
  Wirkung allein bei einem Ziel, das `SPEC-450` Nr. 5 bricht). — **Ausgang: benannte Grenze.** Trigger: ein Ziel mit
  Familienregel (etwa `caseIgnoreMatch`) liefert `old` und `new`; Träger `wave-006-adapter`.
- `AUS-005` (`OrderProcessor.kt`) erscheint im Bericht von `solid-check` nicht mehr. — **Ausgang: Hinweis, nicht
  entfernt.** Der Hinweis steht seit `slice-113` in §6 von `slice-064`, das vor dem Umbau prüft, ob die Ausnahme noch
  einen Befund deckt; die Closure ändert `tools/repo/solid/ausnahmen.txt` nicht.

## 7. Closure-Notiz

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen. Gebaut hat den Slice der Implementer-Subagent von `open-iam-w3`.

- **Ergebnis:** Alle drei Liefer-Punkte der DoD sind geliefert. `ProvisioningResult` nennt die abgewiesenen Entzüge,
  `KeycloakTarget` füllt sie, `readBeforeEnd` wertet sie: P-1 bleibt offen statt `QUARANTINED` mit
  `INSUFFICIENT_RIGHTS`, ein im Fenster noch nicht sichtbarer Entzug hält den Auftrag bis zum Ende des Fensters.
  Review (w2, F-1 bis F-9), Verifikation (w1, V-1 bis V-5, vor dem Review), Nachschau (w2, N-1 bis N-6) und
  Nachverifikation (w1 auf `f440884`: 0 HIGH, 0 MEDIUM, 0 LOW, 4 INFO) liegen unter `docs/reviews/`. Pflichtläufe
  nach [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md): Nachverifikation auf `f440884`
  `make durchstich` 57 s, `make durchstich-keycloak` 49 und 44 s, `make durchstich-ganzer-weg` 37 s, `make gates`
  45 s, alle Exit 0; die Closure fuhr dieselben vier Läufe auf `c760f40` (Stand nach `a81dbe1`, der `Revocations.kt`
  änderte): `make gates` 33 s, `make durchstich` 17 s, `make durchstich-keycloak` 39 s, `make durchstich-ganzer-weg`
  31 s, alle Exit 0. Die Nachverifikation hat die Änderungen nach `f440884` nicht gesehen (Einarbeitung der Nachschau,
  `c760f40`); w1 prüfte sie in einem Satz (N-1, N-2).
- **Was hat funktioniert:** Die Verifikation lief vor dem Review (V-1) und fand die Lücke im Plan §1 (V-2) früh; das
  Review fand mit Proben, die es in einer Wegwerfkopie fuhr, F-1 (gleichnamige Zuordnungen), die kein Fall und keine
  Mutation des Bauers getroffen hatte. Die Mutationstabelle trug in der Gegenprobe: Nachschau und Nachverifikation
  fuhren je mehrere Zeilen nach, alle Zahlen stimmten. Der Bauer führte jede Grenze (Lease, `ATTRIBUTE`, `DELETE`,
  Erschöpfung) in §3, so konnte die DoD gegen „benannt statt gebaut“ geprüft werden: kein Treffer.
- **Was ging anders als geplant:**
  - Die Festlegung des Architect brauchte neun Spec-Commits statt einem: Nullbarkeit, `reasonCode` je Eintrag, `grant`
    am Entzug, die vier Arten, der Typ von `old` und `new`, ein Maß für den Vergleich fanden sich erst im Review
    und in der Nachschau, nicht beim Schreiben der Festlegung. Vier dieser Commits (`442485b`, `4a689c5`, `807364f`,
    `323c42d`) entstanden nach dem ersten Code und nach dem Review, mit w2 als zweitem Leser; `442485b` und
    `4a689c5` verlangten Code (`e9d2500`), der gebaute Port änderte sich dadurch binär (F-8).
  - F-1 bis F-3 (Review) und N-2 (Nachschau): Gleichnamige Zuordnungen, die vierte Art, Name und Schreibweise und
    `ASSIGN` einer Client-Rolle hatten keinen roten Fall; Mc und Y-8, Y-9 blieben grün, jetzt rot.
  - N-1 (Nachschau, HIGH): Ein Test-KDoc beschrieb im Konjunktiv die verworfene Alternative (`RETRYABLE` riefe …) —
    die Klasse, die seit `slice-113` in `AGENTS.md` §3.7 und im Reviewer-Skill steht. Die Regel stand im Kontext des
    Laufs und hielt den Satz nicht; gehalten hat ihn erst das Review, denn §3.7 nennt kein Gate, das die Zeitform
    sieht. Behoben in `a81dbe1`.
  - N-3 (Erschöpfung und `VERIFICATION_MISMATCH`) und N-4 (`pending`) standen nur in §3, ohne Ausgang: §6 trägt die
    Zeile „Jedes Risiko hat einen Ausgang“ nicht für Punkte aus §3. Mit dieser Closure tragen beide einen Ausgang.
  - Plan §3 trug zwei Fassungen nebeneinander (Plan der Umsetzung, Fortschreibung); die Closure führt sie auf die
    geltende Fassung (Stand `c760f40`) zusammen, die Mutationstabelle bleibt mit Zahlen und Stand.
  - F-7: Die Zahl M-1 stand nach einer Zählung mit gekürzten Fallnamen; jetzt ungekürzt gezählt (14).
- **Steering-Loop-Eintrag:** **Geschärfte Regel (gezählt, nicht verkörpert):** (1) Ein Spec-Commit nach dem Review
  hat einen zweiten Leser nur, wenn jemand ihn bestellt: Der Bauer meldet jeden solchen Commit, der Architect bestellt
  den Leser, und die Verifikation vermerkt ihn (dritter Beleg dieser Klasse, siehe Register). (2) Eine verkörperte
  Regel gegen ein Muster fängt es nicht, solange allein der Reviewer sie hält: N-1 war `kommentar-beschreibt-nicht-den-
  code`, verkörpert seit `slice-113` (Regel in `AGENTS.md`, Klasse im Reviewer-Skill), und der Bauer schrieb den
  Konjunktiv trotzdem; der Sensor ist das Review, kein Gate. **Benannte Spec-Lücken:** geschlossen im Lauf: Typ von
  `old` und `new` (`323c42d`), `grant` am Entzug, die vier Arten (`442485b`, `4a689c5`); offen mit Trigger: der Code der
  Abweisung nach der Erschöpfung (§6). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-116.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-3: Y-8, Y-9; F-7: drei Stellen; N-2: Mc)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (N-1: Konjunktiv über die verworfene Alternative)
  - `BEO-ALL/spec-commit-nach-dem-review` (`442485b`, `4a689c5`, `807364f`, `323c42d` nach Review und Nachschau)
  - `BEO-ALL/uebergebener-befund-ohne-traeger` (N-3, N-4: benannt in §3, ohne Ausgang in §6)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (F-7: Zahl M-1; N-6: zwei Fassungen in §3)
  - Keine Klasse trifft: F-5 und V-2 (Plan §1 sagte „leere Liste“, behoben), F-6, F-8, N-5, N-6 (INFO, benannte
    Grenzen), N-2 der Nachverifikation (Grenze).
- **Folge-Slices:** keine neuen. Träger der Grenzen: `slice-114` (Punkt 1: `pending` und `ATTRIBUTE`, Lease-Fall),
  `slice-064` (`AUS-005`), `wave-006-adapter` (Roadmap: je Connector die Angabe `rejectedRevocations`; `ATTRIBUTE`,
  `DELETE`, Familienregel).
- **Carveouts:** In [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) ist R-41 für das Gebaute
  aufgelöst (Keycloak: abgewiesen und ausstehend sind unterscheidbar, das Sichtbarkeitsfenster wird befragt); der Rest
  steht als R-41b mit Träger `wave-006-adapter` (ein Ziel ohne die Angabe `rejectedRevocations`).
- **Risiken aus §6:** alle mit Ausgang (siehe §6): drei entfallen oder gehalten, drei eingetreten und behoben (F-1 bis
  F-3), eines entschieden (`VERIFICATION_MISMATCH`), eines erledigt (N-5), sechs benannte Grenzen mit Trigger oder
  Träger (Lease, Erschöpfung, N-4, F-8, `ATTRIBUTE`/`DELETE`, N-6), eines offen mit Träger (`null`), ein Hinweis
  (`AUS-005`).
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: `slice-114` und `slice-064` liegen
  als Dateien in `open/`; `wave-006-adapter` hat noch keine Datei (Zeile der Roadmap, kein Slice). Register: die
  Dateien oben; jedes Verzeichnis trägt ein nicht leeres `evidence/`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** keine trifft den Gegenstand.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
