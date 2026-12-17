# Review-Report: slice-057 — 2026-12-17 (Nachschau)

**Review-Art:** Code-Review gegen Plan, ADR und Hard Rules, gezielte Nachschau zu den Befunden F-1 bis F-10 des ersten
Reviews (Teil a) „Instanzgrundlage“). Die einzige Nachschau dazu. Die DoD prüft der Verifier.

**Gegenstand:** `slice-057`, Zweig `slice-057`, Stand `5f8f72d49`. Gelesen sind die Commits nach `5475e740d`:
`23a0eae32` (Merge von `main` auf `2271acea1`), `485d2977c`, `ff8db5007`, `26a18b84a`, `56018629c`, `f1475241c`,
`4a7d2f25d` (Matrix), `cda215b3f` sowie die Stempel in `259d2e470`, `a6126b785` und `5f8f72d49`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12.
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**
> — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code**. Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand
> des Laufs.

**Eingangs-Kontext**

- Erstes Review vom 2026-12-17 zu `slice-057` (Befunde F-1 bis F-10), Plan `slice-057` §3 mit „Sperrfolge je Weg“,
  „Ereignisversion, streng gelesen“ und „Rest zu …“.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse); SPEC-386 Nr. 6, SPEC-454 Nr. 11,
  SPEC-465 Nr. 1 und Nr. 2, SPEC-003, SPEC-124, SPEC-402 Nr. 3 e) bis i), SPEC-421, SPEC-429 Nr. 6, SPEC-542 Anm. 10
  Nr. 7.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1,
  [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-15, `slice-543` (auf diesem Zweig in
  `open/`).
- Code: `ProcessKernel`, `ProcessInstances`, `ProcessClaimPlanner`, `EventTrigger`, `ProcessDispatch`,
  `OutboxEventWriter`, `BrokerMessageIntake`, `CalculationEvent`, der Prozess-Handler in `Basiskomposition`, die
  Ordnung von `find` in `PostgresStores`, `DefaultCommandLedger.lookup`, `RulePackageCatalog.standContent`.
- Testquellen: `ProcessKernelGrundlageTest`, `EventTriggerTest`, alle Quellen unter `referenzanwendung/src/durchstich/`,
  die `ObjectChanged.v2` an den Prozesskern geben.
- `AGENTS.md` §3 und §4. Die Mutationstabelle des Plans ist gegen den Diff gelesen; gefahren ist keine Mutation.

---

## Ausgang je Befund des ersten Reviews

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 | geschlossen | Jeder Sperrweg hält die Folge nach SPEC-386 Nr. 6, siehe „Sperrfolge, ganze Klasse“ unten. Das Journal führt `lookup` und `removeByCaller` des Ledgers als `commands` und das Audit als `audit`. Die Mutation „`clearCommands` nach der Sperre“ macht in `finishExpiredLease`, in der erschöpften Übernahme und in `advance` je einen Fall rot. |
| F-2 | für die Anlage geschlossen, Rest in N-2 | `EventTrigger.read` wirft bei fehlender `aggregateVersion`, bei 0, bei -1, bei Text und bei 9.5; der Fall prüft alle fünf und den gültigen Wert. Ohne gültige Version entsteht keine Instanz mehr. Offen ist der Ausgang auf dem Brokerweg (N-2). |
| F-3 | geschlossen | `enqueueCancellation` liest unter `EXCLUSIVE`, mit Fall. `slice-543` §1 zitiert den Satz aus SPEC-454 Nr. 11 und nennt `held` vor `applyStep` und `fail` sowie `ProcessDispatch`. Die DoD von `slice-543` verlangt je Weg einen Fall. CO-008 nennt den Rest bei Slice 543 im Text und im Protokoll. Die Begründung „Objektzeilen vor Instanzen“ trägt nur für den Schritt, nicht für `ProcessDispatch`; der Träger ist trotzdem benannt. |
| F-4 | geschlossen | Die Anleitung führt zwei Paare in Folge, der Nachschritt kommt nach beiden. Das entspricht dem Integrationsfall. |
| F-5 | geschlossen | Die Datei-Tabelle in §3 nennt `EventTrigger.kt`, `EventTriggerTest`, `Events.kt`, `ProcessInstanceQueriesTest`, `NeutralesUpgradeIntegrationTest`, `berechnungsstand-vorher` und die Umschläge in Testquellen. `ProcessKernelTest` ist unverändert und als unverändert geführt. |
| F-6 | geschlossen | Das KDoc von `StartKey` sagt, nur die UUIDs stehen klein. |
| F-7 | geschlossen | Der Fall `die Anlage aus RoleAssignmentChanged bindet weder Ereignisversion noch Urheber` legt die Instanz mit `aggregateVersion` 3 im Umschlag an und prüft, dass `trigger_causes` und `trigger_object_version` fehlen. Ohne `takeIf` wird er rot. |
| F-8 | geschlossen, mit N-3 | Nachgerechnet unter „Vergleich des gesperrten Stands“ unten: Alle drei Fälle werden ohne den Vergleich rot. |
| F-9 | unverändert INFO | Keine Handlung verlangt. |
| F-10 | überholt | Mit `ProzessArbeitsTest.kt` ändert der Diff jetzt eine Datei unter `referenzanwendung/`. Das ist ein Auslöser nach SPEC-542 Anm. 10 Nr. 7, die E2E ist an der Closure also geschuldet (N-1). Der Stempel `integration-open-iam-connector-keycloak-jdk21` ist in `5f8f72d49` neu geschrieben. |

### Sperrfolge, ganze Klasse

Folge nach SPEC-386 Nr. 6: Rechtezähler, Mandantensatz, Schlüssel der `commandId`, Katalogeintrag, Objektzeilen,
Korrelationskennungen, Prozessinstanzen aufsteigend nach `instanceId`, Kettenkopf des Audits.

| Weg | Folge im Code | Ergebnis |
|---|---|---|
| `claimDue` | Zähler `SHARED`, `active` (Mandant `SHARED`), `clearCommands` aller terminalen Kandidaten, dann `lockUnchanged` je Kandidat, sortiert mit `sortedBy { it.instanceId.toString() }` | hält. Die Textordnung der klein geschriebenen UUID gleicht der Byteordnung von `uuid` in PostgreSQL. `claims.plan` sperrt nichts: `standContent` liest Lebenszyklus und Beleg mit `LockMode.NONE`. |
| `advance` | Zähler, Mandant, Lesen ohne Sperre, `clearCommands` bei terminalem Plan, `claimOne` | hält |
| `finishExpiredLease` (aus `recordClaimRejection`) | Zähler, Mandant, Lesen ohne Sperre, `clearCommands`, `lockUnchanged`, Schreiben, Audit | hält; Fall mit vollständigem Journal |
| `enqueueCancellation` | allein die Instanz `EXCLUSIVE`; die Sperren davor nimmt der Aufrufer | hält. Außer Tests gibt es keinen Aufrufer. |
| `markWaiting` (nicht im Diff) | Korrelationssperre, dann Instanzen `EXCLUSIVE` in der Ordnung von `find`. Die Ordnung sind die Indexspalten nach den Gleichheiten, danach die Schlüssel, also `instance_id` aufsteigend. | hält |
| `applyStep`, `fail` (Rest bei `slice-543`) | Zähler, Mandant, `lookup` sperrt den Schlüssel (`DefaultCommandLedger`), Objekte im Handler, `clearCommands`, Compare-and-Set als Zeilensperre, Audit | Die implizite Zeilensperre liegt hinter Schlüsseln und Objekten. Die fehlende vorherige `EXCLUSIVE`-Lesung trägt `slice-543`. |

### Vergleich des gesperrten Stands (F-8), nachgerechnet

Der Testspeicher schreibt `concurrent` beim ersten `get` mit `EXCLUSIVE` in die Zeile und in `committed`. Auf
`committed` setzt der Rollback zurück. Das Compare-and-Set von `ProcessInstances.write` prüft `lease_version`,
`status` und `current_step`.

1. **Regulär:** `step_attempts` 0 wird beim Sperren `MAX_ATTEMPTS`. Der Vergleich wirft `CONFLICT`. Die Wiederholung
   plant erschöpft, entfernt die Schlüssel und schreibt `FAILED`. Ohne Vergleich bestünde das Compare-and-Set, weil
   `lease_version` gleich bleibt. Die Instanz liefe dann mit `step_attempts` 1 und `RUNNING`, der Fall würde rot.
2. **Erschöpft:** `MAX_ATTEMPTS` wird beim Sperren 0. Die Wiederholung übernimmt regulär (`step_attempts` 1,
   `RUNNING`, ein Ergebnis). Ohne Vergleich stünde `FAILED`, der Fall würde rot.
3. **`finishExpiredLease`:** Die Sperre bringt `lease_until` = jetzt + 60 s. Die Wiederholung liest die Lease als nicht
   abgelaufen und gibt `false`. Ohne Audit bleibt die Instanz `RUNNING`. Ohne Vergleich stünden `FAILED` und ein
   Auditereignis, der Fall würde rot.

Die Tags passen zum Rumpf: SPEC-454 Nr. 11 an den Vergleichs- und Sperrfällen, SPEC-386 Nr. 6 an den Fällen mit
Journal, SPEC-124 am Gegenfall zu F-7 und SPEC-465 Nr. 1 an beiden Fällen von `EventTriggerTest`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | `processEvent` in `ProzessTest` baut `ObjectChanged.v2` ohne `aggregateVersion`. Der Fall `wartende Prozessinstanz verbraucht eine fruehe Vormerkung und bereinigt abgelaufene Eintraege` gibt zwei solche Umschläge an `app.processes.start`. Nach `56018629c` wirft `EventTrigger.read` dort `IllegalArgumentException`, und `make e2e-embedded` wird rot. Der Plan sagt zu den Umschlägen: „welche, sagt der erste `make test`“. Die Quellen unter `src/durchstich/` laufen aber nicht in `make test`, deshalb wurde nur `ProzessArbeitsTest` nachgezogen. Mit `ProzessArbeitsTest.kt` ändert der Diff eine Datei unter `referenzanwendung/`, die E2E ist an der Closure also geschuldet (SPEC-542 Anm. 10 Nr. 7) und scheiterte dort. | SPEC-465 Nr. 1, SPEC-542 Anm. 10 Nr. 7; Plan §3 | `referenzanwendung/src/durchstich/kotlin/io/github/pt9912/openiam/referenzanwendung/ProzessTest.kt` · `private fun processEvent(subject: UUID, correlation: String, change: String, occurredAt: Instant): OutboxEntry {` | ja: `make e2e-embedded` | Pflichtfeld verschärft, Erzeuger außerhalb von `make test` nicht nachgezogen |
| N-2 | MEDIUM | Auf dem Brokerweg (`processBrokerHandler` → `ProcessKernel.receive`) bringt ein Umschlag ohne gültige `aggregateVersion` eine Ausnahme. `BrokerMessageIntake` antwortet darauf mit `RETRY`. Nach SPEC-429 Nr. 6 ist eine nicht lesbare Nachricht aber eine endgültige Abweisung mit `ACKNOWLEDGE`, gezählt in `blf.events.rejected` (`unreadable`, SPEC-421). Die Rolle `recalculation` weist denselben Mangel so ab (`CalculationEvent.read`). Szenario: Eine Outbox-Zeile trägt den Mangel selbst, durch einen Fehler des Schreibers oder eine Änderung in der Datenhaltung (Grenze SPEC-402 Nr. 3 i)). Die Nachricht wird dann ohne Höchstzahl erneut zugestellt (Nr. 6 a), b)) und kann spätere aufhalten (Nr. 6 c)). Über `OutboxEventWriter` entsteht so eine Zeile nicht, dort steht `require(event.aggregateVersion >= 1)`, und der Prüfwert bindet die Nachricht an die Zeile. Für `typeId`, `change`, `identityId`, `correlationId` und `payload` bestand derselbe Weg schon vor dem Diff; der Diff fügt `aggregateVersion` hinzu. Der Satz im Plan, die Spezifikation nenne keinen eigenen Ausgang, trifft für den Brokerweg nicht zu. | SPEC-429 Nr. 6, SPEC-421, SPEC-465 Nr. 1 | `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/EventTrigger.kt` · `?: throw IllegalArgumentException("aggregateVersion ist eine Ganzzahl ab 1"),` | ja: Fall am `MessageIntakePort` mit einer Outbox-Zeile ohne `aggregateVersion` | Fehlerweg am Eingang uneinheitlich zwischen zwei Rollen |
| N-3 | LOW | Die KDocs zweier Vergleichsfälle nennen als Ursache eine nebenläufige Übernahme bzw. eine neue Übernahme, die die Lease verlängert. Eine Übernahme erhöht aber `lease_version`, und das Compare-and-Set fände sie ohne den Vergleich. Gebaut ist eine Änderung allein an `step_attempts` bzw. `lease_until`. Belegt ist der Vergleich, nicht die genannte Ursache. | `AGENTS.md` §3.7 | `blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernelGrundlageTest.kt` · `Zwischen Lesen und Sperre verlängert eine neue Übernahme die Lease` | nein | Test-KDoc nennt eine andere Ursache als der Aufbau |
| N-4 | INFO | `main` steht auf `5ef13f637`, 29 Commits nach dem Merge-Stand `2271acea1`. Darunter sind Änderungen an `ProcessWorld.kt` und weiteren Fällen in `blf-testing`. Die Matrix soll nach dem letzten Merge von `main` entstehen. `9c1e9aa58` (Plan §3) und `5475e740d` liegen noch nicht auf `main`. Die Closure-Pflicht dazu prüft der Verifier. | `AGENTS.md` §6, Plan §2 | `docs/developer/spec-abdeckung.md` | ja: `git merge-base --is-ancestor` | Hinweis an Verifier |

**Wiederkehrende Klasse.** N-2 gehört zur Klasse „Fehlerweg am Eingang uneinheitlich zwischen zwei Rollen“, wie F-2 im
ersten Review. Die Einzelkorrektur an der Anlage hat die Klasse nicht geschlossen. Verlangt ist ihre vollständige
Abdeckung: Für jedes Pflichtfeld jedes Typs, den die Rolle `process` liest, gilt auf dem Brokerweg derselbe Ausgang wie
bei der Rolle `recalculation`, oder ein Träger nennt die Abweichung mit Wortlaut.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Verschiebung nach `ProcessInstances` | Geprüft, ohne Befund. `read` und `lockUnchanged` liegen in derselben `internal`-Klasse desselben Pakets und nutzen allein `RecordStore` aus `blf-api`. Keine neue Abhängigkeit, keine Sichtbarkeit über das Modul hinaus. Die KDocs stimmen mit dem Rumpf. Das alte `locked` ist entfernt, und kein Aufruf liest die Instanz mehr an `ProcessInstances` vorbei, außer `accept` und `markWaiting` (unverändert). |
| Träger des Rests (F-3) | Geprüft, ohne Befund. `slice-543` §1 und DoD übernehmen den Rest wörtlich aus Plan §3: Schrittausführung (`held` vor `applyStep` und `fail`) und `ProcessDispatch`. CO-008 nennt ihn in der Zeile zu R-15 und im Protokoll. |
| Merge von `main` | Geprüft, ohne Befund. `git show --cc 23a0eae32` zeigt allein den Konflikt im Drift-Log der Roadmap. Beide Zeilen sind behalten und die Datumsfolge stimmt. Sonst ist kein Inhalt außerhalb beider Eltern entstanden. |
| Fälle zu `EventTrigger` | Geprüft, ohne Befund. Jede der fünf Abwandlungen ändert den Text (`assertNotEquals`), der gültige Wert 1 und 9 wird gelesen, `RoleAssignmentChanged.v1` bleibt ohne Version. |
| Testquellen in `make test` | Geprüft, ohne Befund außer N-1. `ProcessWorld` trägt `aggregateVersion`. Die Fälle in `blf-process` bauen ihre Umschläge über `Events`. Außerhalb von `src/durchstich/` erreicht kein Umschlag ohne das Feld den Kern. |
| Kommentare nach `AGENTS.md` §3.7 | Geprüft, ohne Befund außer N-3. Kein Kommentar beschreibt eine verworfene Alternative oder abwesenden Text. |
| Zeilenlänge | Geprüft, ohne Befund: keine neue Zeile in `src/main` unter `blf/` über 120 Zeichen. |
| Hard Rules §3.2, §3.3, §3.5, §3.8 | Geprüft, ohne Befund. Keine Inline-Suppression, kein Move, keine `Accepted`-ADR berührt, Stempel allein in den Commits der Läufe. |
| Schnitt gegen §1 | Geprüft, ohne Befund. Standwahl, Wegwechsel, Eigenänderungen und die Sperre im Schritt sind nicht gebaut. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:**
Pflichtfeld verschärft, Erzeuger außerhalb von `make test` nicht nachgezogen · Fehlerweg am Eingang uneinheitlich
zwischen zwei Rollen (wiederkehrend) · Test-KDoc nennt eine andere Ursache als der Aufbau · Hinweis an Verifier.

## Verdikt

**Merge-blockierend:** ja, bis N-1 behoben ist. Sonst scheitert die an der Closure geschuldete E2E. F-1 bis F-8 sind
geschlossen. N-2 braucht keine Codeänderung in diesem Slice, aber vor der Closure einen Träger für die ganze Klasse
(Slice in `open/` oder Zeile in CO-008). Ob die Abweisung als nicht lesbar die verlangte Lesart von SPEC-429 Nr. 6 ist,
entscheidet der Architect. N-3 und N-4 blockieren nicht.

**Übergabe:** N-1 und N-3 an den Implementer. N-2 an den Architect (Lesart von „nicht lesbar“ in SPEC-429 Nr. 6 für die
Rolle `process`) und an den Planner (Träger der Klasse), mit diesem Report als Eingang. N-4 an den Verifier. Weitere
Nachschauen gibt es nicht; ob N-1 behoben ist, zeigt `make e2e-embedded` an der Closure.
