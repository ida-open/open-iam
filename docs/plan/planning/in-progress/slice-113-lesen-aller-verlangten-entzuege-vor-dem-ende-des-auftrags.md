# Slice slice-113: Lesen aller verlangten Entzüge vor dem dauerhaften Ende des Auftrags

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) (Scope),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
Herkunft: Abweichung in §3 von
[slice-107](../done/slice-107-pflichtfaelle-von-tgt-ct-14-und-prov-e2e-022-als-code.md).

**Berührte Spec-Stellen:** `SPEC-137` Nr. 11 c) mit (3) und (4) · `SPEC-155` (`PROV-E2E-022`) — beide nur gelesen,
nicht geändert.

**Verantwortlich:** open-iam-w3 (Agent), Zweig slice-113.

**Autor:** Claude Code (Planner). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein Auftrag, dessen `apply` mit `FAILED` endet, endet dauerhaft erst, nachdem jeder verlangte Entzug durch
Lesen verifiziert oder selbst dauerhaft abgewiesen ist. Heute liest `OrderProcessor`
(`iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt`)
im zweiten Versuch einmal vor dem Senden; in der Verzweigung `FAILED` von `execute` ruft er
`OrderStateMachine.applyFailed` und beendet den Auftrag ohne weiteres Lesen. `SPEC-137` Nr. 11 c) verlangt: Dauerhaft
endet der Auftrag erst, wenn jeder verlangte Entzug durch Lesen verifiziert oder dauerhaft abgewiesen ist;
Nr. 11 c) (4):
Der nächste Versuch liest zuerst und sendet allein, was fehlt; Nr. 11 c) (3): Ein lesender Aufruf, der die Entzüge
bestimmt, ist der Weg zu diesem Wissen. Der dritte Fall von `PROV-E2E-022` (ein Entzug dauerhaft abgewiesen, ein anderer
vorübergehend ausgefallen) endet damit im zweiten Versuch mit dem `reasonCode` der ersten Abweisung, sobald der andere
Entzug gelesen und verifiziert ist.

Ausgänge des zusätzlichen Lesens in der Verzweigung `FAILED` (Festlegung des Architects,
`SPEC-137` Nr. 11 c) (1) und (3)):

- Das Lesen zeigt alle verlangten Entzüge verifiziert oder dauerhaft abgewiesen: Der Auftrag endet mit dem `reasonCode`
  der ersten Abweisung.
- Das Lesen scheitert vorübergehend oder liefert kein Ergebnis: Der Auftrag bleibt offen und wird wiederholt
  (`RETRYABLE`), mit dem Grund des Lesens, nicht mit der früheren Abweisung; er zählt als Versuch des Auftrags.
- Das Lesen scheitert dauerhaft: Der Auftrag endet mit dessen `reasonCode`.
- Das zusätzliche Lesen nach geschriebenen Entzügen ist kein schreibender Versuch (`SPEC-210`) und zählt nicht gegen
  `PROVISIONING_MAX_READ_RETRIES`, weil schon geschrieben wurde.

Heute belegt `RevocationOutcomeTest` (`open-iam-provisioning/src/test`) nur den Endzustand dieses Falls, nicht das
Lesen vor dem Ende. Die Prüfung „letztes Lesen liegt nach dem letzten Entzug“ mit einem Zähler im `FakeTarget` war in
beiden Reihenfolgen rot (Lesen bei einem Schreibaufruf, erwartet zwei) und steht wegen `make gates` nicht im Test.
Dieser Slice liefert den Produktcode und stellt den Zähler dauerhaft in das Zieldouble.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Die übrigen Produktabweichungen aus dem Review von
  [slice-060](../done/slice-060-konto-und-sollzustand-der-provisionierung.md)**
  (Atomarität, Lesen des Markers, `subjectPersonIds`) — sie gehören zu `slice-060` selbst bzw. zu den Zeilen des
  Sammel-Carveouts [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md), die der Planner von
  `slice-060` mit dessen Closure schreibt; dieser Slice ist der Träger der CO-008-Zeile R-36 ff. des Nachtrags zu
  `slice-060` und legt keine Zeile an.
- **`SECURITY_HOLD` (a) in `PROV-E2E-019`** — ein fehlender Testfall in `slice-107`, kein Mangel im Produktcode
  (`DesiredStateRecorder` bildet `DISABLED` ab, die Verifikation von `slice-107` belegt es mit einem Probetest); er
  gehört nicht zu diesem Slice.
- **Backoff und Versuchszählung** — dieser Slice ändert nicht, wann ein Versuch beginnt oder wie viele es gibt; er
  ändert allein, was im Versuch nach `FAILED` geschieht. Das zusätzliche Lesen zählt nach `SPEC-210` nicht als
  schreibender Versuch.
- **Spezifikation und Lastenheft** — beide sagen das Verhalten schon; der Code zieht nach, nicht die Quelle.
- **Andere Ausgänge von `execute`** (`STOPPED`, `ALREADY_PRESENT`, `ACCEPTED`) — sie lesen heute schon oder enden aus
  eigenem Grund; ein Eingriff dort wäre ein anderer Vorgang.

## 2. Definition of Done

Drei Liefer-Punkte:

- [ ] **(1) Lesen vor dem Ende:** In der Verzweigung `FAILED` liest `OrderProcessor` (oder ein weiterer Versuch liest
      zuerst) vor dem dauerhaften Ende des Auftrags jeden verlangten Entzug; ein Entzug, der aussteht, hält den Auftrag
      offen und wird im nächsten Versuch allein gesendet, sofern er fehlt. Das Ende mit dem `reasonCode` der ersten
      Abweisung folgt, wenn kein Entzug mehr aussteht (`SPEC-137` Nr. 11 c) (1) bis (4)). Der Fall des Fehlers ohne
      verlangten Entzug ändert sein Verhalten nicht.
- [ ] **(2) Zähler im Zieldouble:** `FakeTarget` führt dauerhaft die Reihenfolge von Schreib- und Leseaufrufen (Zähler);
      `PROV-E2E-022` Fall 3 prüft in beiden Reihenfolgen, dass das letzte Lesen nach dem letzten Entzug liegt und der
      Auftrag mit dem `reasonCode` der Abweisung endet, nie `VERIFIED`.
- [ ] **(3) Mutationsbeleg:** Der Fall ist rot unter der Mutation „Lesen in der Verzweigung `FAILED` entfernt“
      (der Auftrag endet, ohne den anderen Entzug zu lesen; das ist der Stand vor diesem Slice) und grün ohne
      sie; der Beleg läuft in einer Wegwerfkopie des committeten Stands und steht in der Closure-Notiz.
- [ ] `make docs-check` und `make gates` grün.
- [ ] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation. Die Pflicht ist ausgelöst:
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) nennt Produktcode unter `iam/`.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/kotlin/io/github/pt9912/openiam/iam/provisioning/OrderProcessor.kt` | update | Punkt 1: Lesen in der Verzweigung `FAILED` von `execute` |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/Doubles.kt` | update | Punkt 2: Zähler der Aufrufe im `FakeTarget` |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/RevocationOutcomeTest.kt` | update | Punkt 2 und 3: Prüfung des Lesens in `PROV-E2E-022` Fall 3 |
| `docs/reviews/<datum>-slice-113-….md` | neu | Review-Report |

Je Ausgang des Lesens (§1) gibt es einen Fall: verifiziert, vorübergehend gescheitert, dauerhaft gescheitert.

**Plan (Schritt 4), je Liefer-Punkt.**

1. **Lesen vor dem Ende** (`SPEC-137` Nr. 11 c) (1) bis (4)). `OrderProcessor.Attempt.execute` nimmt vor dem
   Aufruf auf, ob der Auftrag einen Entzug verlangt (`Revocations.pending` über `Revocations.goal` des
   Treffers). Endet `apply` mit `FAILED` dauerhaft (`PERMANENT`), ist ein schreibender Aufruf gesendet und ein
   Entzug verlangt, liest der Versuch einmal (`readBeforeEnd`) und entscheidet nach dem Ausgang des Lesens:
   Treffer ohne Fehler → Ende wie bisher mit dem `reasonCode` der Abweisung (`applyFailed`); Lesefehler
   `PERMANENT` oder `AMBIGUOUS` → Ende mit dessen Grund; Lesefehler vorübergehend, unbekannter Ausgang oder kein
   Treffer → `RETRYABLE` über `applyFailed` mit gesendetem Schreiben (der Versuch zählt, `readRetries` bleibt);
   mehrere Treffer → `MATCH_AMBIGUOUS` wie in `run`. Alle übrigen Ausgänge von `apply` und jeder Fehler ohne
   verlangten Entzug laufen unverändert. `OrderStateMachine` bleibt ungeändert.
2. **Zähler im Zieldouble.** `FakeTarget.calls` führt jeden Lese- (`read`) und jeden gesendeten Schreibaufruf
   (`write:<Schlüssel>`, `create`) in der Reihenfolge; `RevocationOutcomeTest` prüft mit ihm, dass der letzte Aufruf
   des zweiten Versuchs ein Lesen ist und nach dem letzten Schreiben liegt. Die fünf Tests „Teilfall ohne Lesen vor dem
   Ende“ heißen danach nicht mehr so, soweit der Fall nun ganz gedeckt ist.
3. **Fälle je Ausgang** (`RevocationOutcomeTest`): `PROV-E2E-022` Fall 3 in beiden Reihenfolgen (verifiziert); Lesen
   scheitert vorübergehend (`RETRYABLE`, `readRetries` 0, `attempts` zählt, kein Ende; danach Ende mit dem Grund der
   Abweisung); Lesen scheitert dauerhaft (Ende mit dessen `reasonCode`); Lesen ohne Treffer (offen).

**Mutationen** (Wegwerfkopie, `git worktree` außerhalb des Repos, `make test` je Mutation; rot heißt Exit 2 mit den
genannten Fällen in `RevocationOutcomeTest`, beide JDKs). Die Zahlen der Reihen M, X und N sind auf `d39b889` gezählt:
jeder rote Fall einmal, Fälle von `slice-106` im Lesen eingeschlossen; M-7 ist nicht neu gefahren. Die Reihen M liefen
zuerst auf einem Vorgänger von `d0e69a7` vor einem Rebase, der keine Datei unter `iam/` änderte, die Reihe X auf
`d7b3c1f`, die Reihe N erstmals auf `d39b889`.

| # | Mutation | Ergebnis |
|---|---|---|
| M-1 | Lesen in der Verzweigung `FAILED` entfernt (`if (false && …)`) | rot, 13 Fälle: alle Fälle mit Lesen vor dem Ende (`PROV-E2E-019` (b) und zwei Entzüge, `PROV-E2E-022` Fall 3 in beiden Reihenfolgen), die Ausgänge des Lesens und die Fälle von `slice-106` im Lesen |
| M-2 | Lesen vor dem Aufruf von `apply` statt danach (Zustand aus dem früheren Lesen) | rot, 14 Fälle, Fall 3 in beiden Reihenfolgen |
| M-3 | Vorübergehend gescheitertes Lesen wird als Ende mit dem Grund der Abweisung gewertet | rot, 2 Fälle (vorübergehend, `retryAfter` im Lesen von `slice-106`) |
| M-3b | Lesen ohne Treffer wird als Ende gewertet | rot, 1 Fall (ohne Ergebnis) |
| M-4 | Dauerhaft gescheitertes Lesen wird übergangen (Ende mit dem Grund der Abweisung) | rot, 1 Fall (dauerhaft) |
| M-5 | Das zusätzliche Lesen zählt gegen `PROVISIONING_MAX_READ_RETRIES` (`readFailed` statt `applyFailed`) | rot, 3 Fälle (vorübergehend, ohne Ergebnis, unbekannter Ausgang; `readRetries` 1 statt 0) |
| M-6 | Das Lesen gilt für jeden Auftrag, auch ohne verlangten Entzug | rot, 1 Fall (ohne verlangten Entzug) |
| M-7 | Reihenfolge der Entzüge im Ziel-Double vertauscht (`revokes.reversed()`) | grün, wie gewollt: die Fälle halten in beiden Reihenfolgen, die Mutation prüft die Unabhängigkeit der Fälle von der Reihenfolge, nicht den Wächter |
| X-1 | Eintritt ohne die Bedingung `PERMANENT` | rot, 2 Fälle (vorübergehender Fehler liest nicht zusätzlich; `retryAfter` von `slice-106`) |
| X-2 | Eintritt ohne die Bedingung `writeSent` | rot, 1 Fall (Abweisung vor jedem Schreiben liest nicht) |
| X-3 | Zweig „mehrere Treffer“ des zusätzlichen Lesens entfernt | rot, 1 Fall (`MATCH_AMBIGUOUS`) |
| X-4 | Umwandlung `OUTCOME_UNKNOWN` nach `RETRYABLE` des Lesens entfernt | rot, 2 Fälle (unbekannter Ausgang bleibt `RETRYABLE`; `slice-106`) |
| N-1 | `if (lost) return` nach `apply` in `execute` entfernt (Lease verloren) | grün, Grenze: kein Fall stellt die Lease innerhalb eines Laufs ab; benannte Grenze „Lease-Ablauf“ unten, ungetestet |
| N-2 | Vorgabe bei `FAILED` ohne Fehler `PERMANENT` statt `OUTCOME_UNKNOWN` | rot, 1 Fall (`FAILED` ohne Fehler bleibt `RECONCILING`, kein Lesen) |
| N-3 | `settleFailed` übergibt dem Lesen `goal` ohne `externalId` des Treffers | rot, 1 Fall (Konto ohne Kennung im Auftrag, Ziel antwortet nach `apply` allein über die Kennung) |

**Benannte Grenzen dieses Slice.**

- **Abgewiesen oder ausstehend (Träger `slice-116`).** `readBeforeEnd` wertet allein „Treffer ohne Fehler“, nicht, ob
  `differences` noch einen `REVOKE` zeigen; ein abgewiesener Entzug ist von einem angenommenen, aber wirkungslosen oder
  noch nicht sichtbaren nicht zu unterscheiden. Das Sichtbarkeitsfenster `TARGET_VISIBILITY_WINDOW` befragt das Lesen
  nicht. Der Architect legt fest: `ProvisioningResult` nennt künftig die abgewiesenen Entzüge des Aufrufs, und
  `readBeforeEnd` wertet damit; das ist ein Port-Vertrag mit eigenem Slice `slice-116`, der nach der Closure dieses
  Slice beginnt. Dieser Slice ändert dafür den Produktcode nicht.
- **Lease-Ablauf.** Das Lesen nach `apply` hat kein eigenes Lease-Budget; fällt die Lease aus und übernimmt ein
  anderer Worker, scheitert der Compare-and-Set in `finish` und der Versuch schreibt nichts. Das ist zulässig, aber in
  keinem Fall belegt; ein Lease-Ablauf kommt im Fall 3 nicht vor.
- **Grund des Lesens.** `retryAfterWrite` persistiert keinen `reasonCode`; „mit dem Grund des Lesens“ heißt für den
  offenen Auftrag allein die Fehlerklasse des Lesens (`RETRYABLE`).
- **Benennung.** `Attempt.settleFailed` heißt anders als `OrderStateMachine.applyFailed`, ruft es aber für den Ausgang;
  dessen KDoc („`apply` endete mit einem Fehler“) deckt damit auch den Lesefehler aus `readBeforeEnd`.

## 4. Trigger

**Start** (`next` → `in-progress`): `slice-060` liegt in `done/` (beobachtbar:
`docs/plan/planning/done/slice-060-*.md` existiert). Beide Slices ändern `OrderProcessor.kt` und laufen nacheinander,
nicht nebeneinander. `slice-107` ist kein Trigger.

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Das Lesen verlangt eine Festlegung, die `SPEC-137` Nr. 11 c) nicht trägt (etwa
  was ein Lesen ohne Ergebnis für den Ausgang heißt) — Spec-Lücke, die der Architect zuerst schließt.

## 5. Closure-Trigger

DoD vollständig, Review-Report liegt vor, `make gates` und die drei Durchstiche sind grün auf dem verifizierten Stand,
der Mutationsbeleg steht in der Notiz, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Schnitt mit `slice-060` an `OrderProcessor.kt` — **Ausgang:** durch den Start-Trigger (§4) ausgeschlossen; bei
  Closure bestätigt.
- Das zusätzliche Lesen verlängert den Auftrag um Zeit, in der Lease und `TARGET_VISIBILITY_WINDOW` laufen —
  **Ausgang:** bei Closure; die Prüfung nennt, ob ein Lease-Ablauf im Fall 3 vorkommt.
- Die Durchstiche brauchen Docker und beim ersten Lauf Netz — **Ausgang:** bei Closure.
- Abgewiesen oder ausstehend, Sichtbarkeitsfenster und Lease-Ablauf (Grenzen in §3) — **Ausgang:** `slice-116` trägt den
  ersten Teil; der Lease-Ablauf bleibt bei Closure als benannte Grenze.

## 7. Closure-Notiz

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register (`../observations/`):** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen; kein Treffer für `OrderProcessor` und das
Lesen nach `FAILED` außer der Abweichung aus `slice-107`.

Alle berührten Sub-Areas GF.
