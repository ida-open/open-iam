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

- [x] **(1) Lesen vor dem Ende — teilweise, Rest `slice-116`:** In der Verzweigung `FAILED` liest `OrderProcessor`
      (oder ein weiterer Versuch liest zuerst) vor dem dauerhaften Ende des Auftrags jeden verlangten Entzug; ein
      Entzug, der aussteht, hält den Auftrag offen und wird im nächsten Versuch allein gesendet, sofern er fehlt. Das
      Ende mit dem `reasonCode` der ersten Abweisung folgt, wenn kein Entzug mehr aussteht (`SPEC-137` Nr. 11 c) (1)
      bis (4)). Der Fall des Fehlers ohne verlangten Entzug ändert sein Verhalten nicht. **Gebaut und bestätigt
      (Verifikation):** `OrderProcessor` liest bei `PERMANENT`, gesendetem Schreiben und verlangtem Entzug vor dem
      Ende einmal und hält den Auftrag bei Lesefehler, unbekanntem Ausgang oder ohne Treffer offen; Lesefehler
      `PERMANENT`, `AMBIGUOUS` und mehrere Treffer enden mit ihrem Grund. **Nicht gebaut, nicht erfüllt:** Das Lesen
      wertet allein „Treffer ohne Fehler“, nicht, ob `differences` noch einen `REVOKE` zeigen; ein stehender, nicht
      abgewiesener Entzug beendet den Auftrag mit der Abweisung (Probe P-1 der Verifikation). Träger dieses Rests ist
      [slice-116](../in-progress/slice-116-abgewiesene-entzuege-im-ergebnis-von-apply.md).
      „`SPEC-137` Nr. 11 c) (1) erfüllt“ sagt dieser Slice nicht.
- [x] **(2) Zähler im Zieldouble:** `FakeTarget` führt dauerhaft die Reihenfolge von Schreib- und Leseaufrufen (Zähler);
      `PROV-E2E-022` Fall 3 prüft in beiden Reihenfolgen, dass das letzte Lesen nach dem letzten Entzug liegt und der
      Auftrag mit dem `reasonCode` der Abweisung endet, nie `VERIFIED`.
- [x] **(3) Mutationsbeleg:** Der Fall ist rot unter der Mutation „Lesen in der Verzweigung `FAILED` entfernt“
      (der Auftrag endet, ohne den anderen Entzug zu lesen; das ist der Stand vor diesem Slice) und grün ohne
      sie; der Beleg läuft in einer Wegwerfkopie des committeten Stands und steht in der Closure-Notiz.
- [x] `make docs-check` und `make gates` grün.
- [x] `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` je Exit 0 auf dem Stand der
      Verifikation. Die Pflicht ist ausgelöst:
      [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) nennt Produktcode unter `iam/`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben, kein Zähler gesetzt.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen, siehe §7.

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

**Beleg der Closure (DoD (3)).** Zwei Stände, zwei Zählungen, beide am Lauf. Die Verifikation fuhr M-1 auf `77f9c39`
in einer Wegwerfkopie: rot mit 10 Fällen (darunter Fall 3 in beiden Reihenfolgen), ohne Mutation 119 Fälle grün; M-2
rot mit denselben 10, M-5 mit 3, X-1 bis X-4 je rot mit einem Fall. Die Zählung oben auf `d39b889` nennt für M-1 13 und
für M-2 14 Fälle; der Unterschied liegt an Fällen von `slice-106` im Lesen, die in derselben Datei dazukamen, und an den
Fällen aus `d39b889`. Ein Abgleich der beiden Fall-Listen gegeneinander liegt nicht vor; keine der Zahlen ist von der
anderen abgeleitet. N-2 und N-3 sind nach `d39b889` rot (Zählung des Bauers); die Verifikation sah sie auf `77f9c39`
noch grün (V-3) und hat sie danach nicht neu gefahren. N-1 bleibt grün und ist die benannte Grenze „Lease-Ablauf“.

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

- Schnitt mit `slice-060` an `OrderProcessor.kt` — **Ausgang: entfallen.** Der Start-Trigger (§4) hielt: `slice-060`
  lag in `done/`; die Verifikation las den Diff `0beed14^..77f9c39` je Commit, weil er Dateien von `slice-060`,
  `slice-106` und `slice-107` enthält, und fand die Zerlegung von `execute` verhaltensgleich (119 Fälle grün).
- Das zusätzliche Lesen verlängert den Auftrag um Zeit, in der Lease und `TARGET_VISIBILITY_WINDOW` laufen —
  **Ausgang: zwei Teile.** Lease: Ein Lease-Ablauf kommt im Fall 3 nicht vor (Verifikation V-5; `LEASE` 300 s, kein
  Fall stellt die Uhr innerhalb eines Laufs vor); N-1 ist grün. Zulässig, weil `finish` mit Compare-and-Set abfängt und
  der Versuch bei Verlust nichts schreibt, aber in keinem Fall belegt — **benannte Grenze** ohne Träger-Slice, bis ein
  Fall die Lease innerhalb eines Laufs abstellt. Sichtbarkeitsfenster: **offen mit Träger `slice-116`**.
- Die Durchstiche brauchen Docker und beim ersten Lauf Netz — **Ausgang: eingetreten, ohne Folge.** Die Verifikation
  fuhr alle drei seriell auf `77f9c39`, Exit 0 (`make durchstich` 52 s, `make durchstich-keycloak` 46 s,
  `make durchstich-ganzer-weg` 40 s); sie führen `RevocationOutcomeTest` nicht, belegen die Testumgebung.
- Abgewiesen oder ausstehend (F-1 des Reviews, V-1) — **Ausgang: offen mit Träger `slice-116`**; der Plan nennt es als
  benannte Grenze, `CO-008` R-41 führt den Rest.
- Der Grund des Lesens für den offenen Auftrag ist nur die Fehlerklasse (V-7) — **Ausgang: benannte Grenze.**
  `retryAfterWrite` persistiert keinen `reasonCode`; die Spec sagt „der Grund“, der Code trägt `RETRYABLE`. Ein Fall
  prüft den `reasonCode` nicht, weil keiner ankommt; die Frage, ob die Spec ihn verlangt, ist keiner Stelle
  zugewiesen.
- `AUS-005` (`OrderProcessor.kt`, Komplexität, Frist 2027-03-31, `slice-064`) erscheint im Bericht von `solid-check`
  nicht (V-6) — **Ausgang: Hinweis an `slice-064`, Ursache nicht geklärt.** Nicht als erledigt behauptet.

## 7. Closure-Notiz

**Vorbehalt:** Der Planner schreibt diese Notiz und ist kein Reviewer von ihr; ein anderer Kontext hat sie nicht
gelesen.

- **Ergebnis:** DoD (1) ist **teilweise** geliefert, Rest `slice-116`; DoD (2) und (3) sind geliefert. Der Auftrag
  endet nach `FAILED` mit `PERMANENT` und gesendetem Entzug erst nach einem Lesen; ein vorübergehender Lesefehler oder
  ein Lesen ohne Treffer hält ihn offen und zählt nicht gegen `PROVISIONING_MAX_READ_RETRIES`. Offen bleibt, ob ein
  stehender Entzug abgewiesen oder ausstehend ist (V-1, Probe P-1: `QUARANTINED` mit `INSUFFICIENT_RIGHTS`, obwohl
  `viewer` weder abgewiesen noch verifiziert war). Verifikation auf `77f9c39`: 0 HIGH, 1 MEDIUM, 2 LOW, 4 INFO;
  `make gates` und die drei Durchstiche Exit 0. Seitdem sind V-2, V-3 (N-2, N-3) und V-4 in `d39b889`, `1d6f248` und
  `e165f9d` eingearbeitet; diese Änderungen hat die Verifikation nicht gesehen (Mutationsstand siehe §3).
- **Was hat funktioniert:** Die Spec-Entscheidung zum Lesen vor dem Ende kam aus dem Review von `slice-107`, dort als
  Abweichung benannt und mit R-41 geführt; der Plan konnte sie ohne Rückführung bauen. Der Zähler `calls` im
  `FakeTarget` macht „letztes Lesen nach dem letzten Entzug“ zu einem Wächter (M-1 und M-2 rot); er war vorher
  nur eine Einmalprobe außerhalb des Tests. Der Architect gab F-1 an einen eigenen Slice, statt den Port im laufenden
  Slice zu ändern.
- **Was ging anders als geplant:**
  - F-1 (Review) und V-1 (Verifikation): Die DoD (1) sagte zu, ein ausstehender Entzug halte den Auftrag offen; das
    Lesen kann ihn von einem abgewiesenen nicht trennen, weil das Ergebnis von `apply` die abgewiesenen Entzüge nicht
    nennt. §3 führte die Grenze ehrlich, die DoD nicht; erst die Closure bringt beide zur Deckung. Träger `slice-116`.
  - F-2, F-3: Die Eintrittsbedingungen (`PERMANENT`, `writeSent`) und zwei Zweige des Lesens (mehrere Treffer,
    `OUTCOME_UNKNOWN`) hatten keinen Fall; X-1 bis X-4 blieben grün, jetzt je rot. Diese Fälle gehören damit zu diesem
    Slice, nicht zu `slice-116`.
  - V-3: N-2 und N-3 blieben grün (N-3 an einer Zeile dieses Slice: Lesen mit der Kennung des Treffers); `d39b889`
    baut die Fälle, die Verifikation hat sie nicht neu gefahren. N-1 (Lease) bleibt grün, benannte Grenze.
  - Die Zerlegung von `execute` in `settleFailed` und `readBeforeEnd` war nicht geplant: `solid-check` verlangte sie,
    der Plan sah eine Änderung in der Verzweigung vor. Verhaltensgleich nach der Verifikation.
  - F-4 und V-4: Ein Commit im Plan löste nach einem Rebase nicht auf, und die Zahlen der Mutationstabelle waren auf
    einem früheren Stand gezählt; beides nachgezogen, die Zahlen stehen jetzt mit Stand in §3.
  - V-2: Ein KDoc in `RevocationOutcomeTest` sagte „verifiziert“, der Fall belegt das Lesen vor dem Ende; berichtigt.
- **Steering-Loop-Eintrag:** **Geschärfte Regel für den nächsten Lauf (gezählt, nicht verkörpert):** Ein Liefer-Punkt
  der DoD, dessen Prüfung eine Information braucht, die der Port nicht liefert, gehört nicht in die DoD, solange der
  Port sie nicht trägt; der Plan nennt dann die benannte Grenze mit Träger *und* die DoD formuliert sie als Rest, nicht
  als Zusage. Und ein Fall, der „liest“ belegt, belegt nicht „verifiziert“: Er prüft den Inhalt des Lesens oder sagt
  nur, dass gelesen wurde (V-2). **Benannte Spec-Lücke:** `SPEC-450` Nr. 2 nennt die abgewiesenen Entzüge im Ergebnis
  von `apply` nicht, `SPEC-137` Nr. 11 c) (3) legt den Fall „stehender, nicht abgewiesener Entzug“ nicht fest;
  Träger `slice-116`, Punkt (1). Es wurde nichts verkörpert, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** Je Klasse eine Datei `evidence/slice-113.md`, kein Zähler gesetzt:
  - `BEO-ALL/tragende-stelle-ohne-fall` (F-2, F-3: X-1 bis X-4; V-3: N-2, N-3; geschlossen bis auf N-1)
  - `BEO-ALL/dod-sagt-ungebautes-zu` (V-1: DoD (1) gegen die benannte Grenze in §3)
  - `BEO-ALL/kommentar-beschreibt-nicht-den-code` (V-2: KDoc „verifiziert“)
  - `BEO-ALL/plan-tabelle-neben-dem-code` (F-4, V-4: Commit-Anker und Zahlen der Mutationstabelle)
  - Keine Klasse trifft: F-5 (Zeilenverweis von R-41, gehört der Closure), F-6 und F-7, V-5 bis V-7 (benannte Grenzen).
- **Folge-Slices:** [`slice-116`](../in-progress/slice-116-abgewiesene-entzuege-im-ergebnis-von-apply.md) (abgewiesene
  Entzüge im Ergebnis, Sichtbarkeitsfenster, Fall zum Lease-Ablauf als Kandidat);
  [`slice-117`](../done/slice-117-jitter-im-backoff-der-provisionierung.md) startet erst nach dieser Closure
  (beide ändern `OrderStateMachine.kt`); `slice-064` bekommt den Hinweis zu `AUS-005` (V-6, Ursache nicht geklärt).
- **Carveouts:** In [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) ist R-41 geteilt: das
  Lesen aufgelöst, der Rest (abgewiesen oder ausstehend, Sichtbarkeitsfenster) offen mit Träger `slice-116`.
- **Risiken aus §6:** alle mit Ausgang (siehe §6): eines entfallen, eines eingetreten ohne Folge, zwei benannte
  Grenzen (Lease, Grund als Klasse), zwei offen mit Träger bzw. Hinweis (`slice-116`, `slice-064`).
- **Drei Paarungen:** Anker: keine Regel verkörpert, kein Anker nötig. Folge-Slice: `slice-116` liegt als Datei in
  `open/`, `slice-117` und `slice-064` tragen die übrigen Punkte. Register: die Dateien oben.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen; kein Treffer für `OrderProcessor` und das
Lesen nach `FAILED` außer der Abweichung aus `slice-107`.

Alle berührten Sub-Areas GF.
