# Review-Report: slice-057 — 2026-12-17

**Review-Art:** Code-Review gegen Plan, ADR und Hard Rules (Teil a) „Instanzgrundlage“). Die DoD prüft der Verifier.

**Gegenstand:** `slice-057`, Zweig `slice-057`, Commits `f3ae0e993` (Plan), `200291fa3` (Code, Fixtures, Doku, Stempel)
und `66a3bbbb6` (Umzug der Fälle, Matrix). Start-Abgleich und Zerlegung davor nur als Kontext gelesen.

**Skill:** `.harness/skills/reviewer.md` @ Version 12.
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-17

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**
> — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code**. Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand
> des Laufs.

**Eingangs-Kontext**

- Plan `slice-057` §1 bis §3, darin Satztabelle, Lesarten und „Rest zu EXCLUSIVE“.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse);
  SPEC-124, SPEC-454 Nr. 11, SPEC-456 Nr. 5 a), SPEC-386 Nr. 6, SPEC-463 Nr. 3, SPEC-465 Nr. 1, SPEC-003,
  SPEC-542 Anm. 10 Nr. 7, SPEC-513 Anm. 6.
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1,
  [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-15 und R-16.
- `slice-543` (nur auf diesem Zweig in `open/`), `docs/referenzanwendung/registry-text-upgrade.md`,
  `harness/sensors/integration-test.md`, `AGENTS.md` §3 und §4, Review vom 2026-12-09 zu `slice-057`.
- Die Mutationsliste M1 bis M10 aus dem Implementer-Bericht lag diesem Lauf nicht vor. Die Mutationsfrage ist
  deshalb gegen die Fälle selbst beantwortet: Für jede tragende Stelle wurde gelesen, ob ein Fall unter ihrem Bruch
  rot wird.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `finishExpiredLease` sperrt die Instanz jetzt `EXCLUSIVE` und entfernt danach mit `clearCommands` die Zeilen in `blf_command`. Damit steht die Instanz vor den Schlüsseln der `commandId`, umgekehrt zu SPEC-386 Nr. 6; vor dem Diff lag das Löschen vor dem Schreiben der Instanz. Szenario: Ein verspäteter Schritt derselben Instanz hält nach `put` mit `ON CONFLICT DO UPDATE` eine Zeile in `blf_command` und wartet auf die Instanz, `finishExpiredLease` hält die Instanz und wartet auf das `DELETE` dieser Zeile. PostgreSQL bricht eine der beiden Transaktionen als Deadlock ab. Der Fall `eine erschoepfte Instanz mit abgelaufener Lease und abgewiesenem Stand endet unter EXCLUSIVE` trägt `@spec SPEC-386 Nr. 6`, prüft aber keine Reihenfolge. Der Ersatz des `CommandLedger` in `ProcessKernelGrundlageTest` schreibt nichts in `lockOrder`, deshalb kann in keinem der vier Sperrfälle eine Vertauschung mit den Befehlsschlüsseln rot werden. | SPEC-454 Nr. 11, SPEC-386 Nr. 6; Reviewer-Skill §Tragende Stelle ohne Fall | `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` · `val current = locked(tx, expired.tenantId, expired.instanceId)`, gefolgt von `clearCommands(tx, current)` | ja: Sperrjournal mit Befehlsschlüsseln in `make test`; Mutation „`clearCommands` vor `locked`“ | Sperrfolge zwischen Instanz und Befehlsschlüsseln umgekehrt; Tragende Stelle ohne Fall |
| F-2 | MEDIUM | Die Lesart „Umschlag ohne `aggregateVersion` legt die Instanz ohne `triggerObjectVersion` an“ widerspricht dem Umschlag nach SPEC-465 Nr. 1 und SPEC-003. Dort ist `aggregateVersion` Pflicht und eine Ganzzahl ab 1. Die Rolle `calculation` weist denselben Mangel am selben Eingang mit `UNREADABLE` ab (`CalculationEvent.read`). Der Prozesskern nimmt ihn still hin. `as? Long` lässt außerdem 0 und negative Werte durch. Dann bindet die Instanz eine Version, die es nicht gibt, statt gar keine. Szenario: Ein über den Broker empfangenes `ObjectChanged.v2` mit `aggregateVersion` 0 oder ohne das Feld verbraucht den Auslöser und legt eine Instanz an. Deren Grundlage scheitert erst bei der Standwahl in `slice-543` nach SPEC-401 Nr. 4 g), statt am Eingang abgewiesen zu werden. Der Plan begründet die Lesart mit Testumschlägen ohne das Feld. Das ist kein Grund aus der Spezifikation. Das ist eine Lesart am Rand und gehört an den Architect. | SPEC-124, SPEC-465 Nr. 1, [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 1 | `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/EventTrigger.kt` · `envelope["aggregateVersion"] as? Long,` | ja: Fall mit `aggregateVersion` 0 und ohne das Feld am Eingang `receive` | Fehlerweg am Eingang uneinheitlich zwischen zwei Rollen |
| F-3 | MEDIUM | Der Plan führt den Rest zu „Wer die Instanz ändert, liest sie unter `EXCLUSIVE`“ ohne vorherige Sperre: Schrittausführung (`held` vor `applyStep` und `fail`), `enqueueCancellation` und `ProcessDispatch`. Als Träger nennt er `slice-543` mit dem Zusatz „vom Planner in slice-543 aufzunehmen“. `slice-543` nennt diesen Rest nicht, auch nicht unter §1 oder §3. CO-008 R-15 umfasst nur Übernahme und Abschluss und löst sich mit diesem Slice auf. Die Begründung „eine frühe Instanzsperre verletzte die Objektfolge“ trägt nur für den Schritt, nicht für `enqueueCancellation`, das keine Objektzeile sperrt. Szenario: Mit der Closure gilt R-15 als aufgelöst. Die verbleibende Abweichung von SPEC-454 Nr. 11 steht dann in keinem Carveout und keinem Slice in `open/`. | SPEC-454 Nr. 11, [CO-008](../plan/carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) R-15 | `docs/plan/planning/in-progress/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md` · `(Vorschlag des Implementers, vom Planner in slice-543 aufzunehmen)` | ja: `grep` in `slice-543` und CO-008 | Rest einer Spec-Zusage ohne benannten Träger |
| F-4 | LOW | Die Betriebsanleitung führt für einen Bestand vor den Wartezeiten einen einzigen Lauf von d-migrate. Ausgangsschema ist `process-waiting-upgrade-before`, Ziel die aktuelle Prozessressource, danach folgt der Nachschritt. Sie sagt, `make integration-test-blf-persistence-postgresql` belege den Startschlüssel. Die Integrationsfälle fahren aber die beiden Paare `process-waiting-upgrade` und `process-start-key-upgrade` nacheinander. Der dokumentierte Weg in einem Schritt hat keinen Fall. | `AGENTS.md` §3.7 (Behauptung gegen die Stelle), Maintainability | `docs/referenzanwendung/registry-text-upgrade.md` · `Zielschema ist in beiden Fällen die aktuelle neutrale` | ja: Hinweg in einem Schritt im Integrationsfall | Dokumentierter Weg weicht vom belegten Weg ab |
| F-5 | LOW | Die Datei-Tabelle in §3 führt `ProcessKernelTest.kt` als „update“, obwohl diese Datei nach `66a3bbbb6` gegenüber dem Planstand unverändert ist. `ProcessKernelGrundlageTest.kt`, `EventTriggerTest.kt`, `Events.kt`, `ProcessInstanceQueriesTest.kt`, `NeutralesUpgradeIntegrationTest.kt` und das Fixture `berechnungsstand-vorher` fehlen in der Tabelle; sie stehen teils nur im Absatz „Nachgezogen im Lauf“. | `v7.0.0` · `regelwerk/modul-09-implementierung.md` §Rücksprungkanten-Regeln („Der Plan lebt in §3“) | `docs/plan/planning/in-progress/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md` · `Felder, Doppelzustellung, Bestandsinstanz ohne Wegwechselzahl, \`EXCLUSIVE\` je Weg` | nein | Datei-Tabelle nicht fortgeschrieben |
| F-6 | LOW | Das KDoc von `StartKey` sagt „Kennungen stehen in Kleinschreibung“. Klein geschrieben sind nur die UUIDs, `definitionId` und `sourceStepId` gehen unverändert ein. Der Nachschritt in SQL folgt dem Code, nicht dem Satz. | `AGENTS.md` §3.7 | `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessInstances.kt` · `sourceStepId]\`. Kennungen stehen in Kleinschreibung.` | nein | Kommentar sagt mehr als der Code |
| F-7 | LOW | `trigger_causes` wird allein bei `ObjectChanged.v2` geschrieben. Das KDoc von `ProcessInstance` sagt, bei einem anderen Auslöser fehle das Feld. Kein Fall legt eine Instanz aus einem anderen Typ an und prüft das Fehlen; die Mutation „`takeIf` entfernt“ bleibt grün. | `AGENTS.md` §3.7, Reviewer-Skill §Tragende Stelle ohne Fall | `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` · `.takeIf { event.type == EventTrigger.OBJECT_CHANGED },` | ja: Mutation in `make test` | Zusage im KDoc ohne Gegenfall |
| F-8 | INFO | `claimOne` wirft `CONFLICT`, wenn der gesperrte Stand vom gelesenen abweicht; das KDoc nennt das. Für die reguläre Übernahme und die erschöpfte Instanz stellt kein Fall einen abweichenden Stand her; die Mutation „Vergleich entfernt“ bleibt grün. Tragend ist der Vergleich vor allem im Wartezweig, für die anderen beiden Wege hält das Compare-and-Set auf `leaseVersion`. | SPEC-454 Nr. 11 | `blf/core/blf-process/src/main/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernel.kt` · `if (locked(tx, current.tenantId, current.instanceId) != current) {` | ja | Konfliktzweig ohne Fall |
| F-9 | INFO | Die Lesart „`start_key` im neutralen Schema optional“ ist tragfähig. Ein Hinweg mit `required` scheiterte an einer gefüllten Tabelle. Die gewöhnliche Eindeutigkeit hält zusätzlich der Primärschlüssel, weil `instanceId` aus Mandant, Definition und Ereigniskennung gebildet wird. Eine Zeile ohne Schlüssel entsteht nur, wenn der Nachschritt fehlt oder ein Schreiber den Schlüssel weglässt. Der Schreiber der Folgeanlage in `slice-543` nennt den Schlüssel `followUp` in §3. SPEC-454 Nr. 11 sagt nicht, ob die Spalte nach dem Upgrade Pflicht ist. Soll die Datenbank sie erzwingen, entscheidet das der Architect. | SPEC-454 Nr. 11, SPEC-124 | `blf/core/blf-process/src/main/resources/META-INF/open-iam/schema/blf-process.yaml` · `start_key: { type: text }` | nein | Pflicht einer Spalte nach Upgrade offen |
| F-10 | INFO | Zum E2E-Auslöser nach SPEC-542 Anm. 10 Nr. 7: Kein Pfad der geschlossenen Liste ist berührt. Es gibt keine Datei unter `referenzanwendung/`, kein Skript unter `tools/repo/` und keinen Rahmen nach SPEC-513 Anm. 6. Ein E2E-Lauf ist an der Closure also nicht geschuldet, obwohl Persistenz und Upgrade berührt sind. Der Stempel `test-open-iam-connector-keycloak` ist neu, `integration-open-iam-connector-keycloak-jdk21` nicht; dieser passt deshalb vermutlich nicht mehr. Die Closure-Pflicht dazu prüft der Verifier. Der Zweig steht auf `9b2431cf8`, `main` ist weiter. Matrix und die im Plan genannten Stände `9b2431cf8` und `9c1e9aa58` lösen auf `main` erst nach einem Merge ohne Rebase auf (`AGENTS.md` §6). | SPEC-542 Anm. 10 Nr. 7, `AGENTS.md` §6 | `stempel/integration-open-iam-connector-keycloak-jdk21` | ja: `make stempel-check` | Hinweis an Verifier |

**Wiederkehrende Klasse.** „Tragende Stelle ohne Fall“ stand schon im Review vom 2026-12-09 zu `slice-057` (dort F-2)
und tritt hier wieder auf (F-1, F-7, F-8). Verlangt ist die Abdeckung der Klasse, nicht die Einzelkorrektur. Für jede
Stelle, die dieser Slice als Sperre oder Sperrfolge nach SPEC-454 Nr. 11 und SPEC-386 Nr. 6 einführt, schreibt das
Sperrjournal jede Sperre des Wegs, auch die Befehlsschlüssel. Für jede Zusage in einem KDoc dieses Diffs wird ein
Fall unter ihrem Bruch rot, oder §3 führt sie als ungeprüft.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Felder nach SPEC-124 und SPEC-454 Nr. 11 | Geprüft, ohne Befund. `triggerObjectVersion`, `triggerCauses`, `pathChanges`, `branchReturns`, `followUpOf` und `results[].processBasis` stehen in den Spalten ihres Namens. `trigger_causes` hat die Textform von `causes`, die Listen und Objekte stehen als `json`. Eine Bestandszeile ohne `path_changes` liest sich als 0. `processBasis` hat die Form `ProcessDecisionBasis` nach SPEC-456 Nr. 5 a) ohne Attributwerte. Ein Ergebnis ohne Grundlage behält seine bisherige Textform, der Fall dazu vergleicht die Bytes. |
| `start_key` und kanonische Form | Geprüft, ohne Befund. Der Kern schreibt den Schlüssel mit `CanonicalJson` (RFC 8785, `\b \t \n \f \r` kurz, übrige Zeichen unter U+0020 als `\u00xx` klein). `to_json` in PostgreSQL maskiert dieselben Zeichen in derselben Schreibweise. Die UUID als Text ist in beiden Fällen klein geschrieben. Der Integrationsfall prüft `"`, `\`, U+0001 und ein Zeichen außerhalb von ASCII gegen die Textform des Kerns, der Unit-Fall zusätzlich `\n`. Die übrigen Kurzformen haben keinen eigenen Fall; beide Seiten maskieren sie gleich. |
| Upgrade und Transaktion | Geprüft, ohne Befund. Der Hinweg legt den eindeutigen Index an, solange alle `start_key` SQL-NULL sind, und entfernt danach den alten. Der Nachschritt sperrt die Tabelle und bindet jede Zeile ohne Schlüssel. Bestandsschlüssel bleiben eindeutig, weil die alte Eindeutigkeit über Definition und Triggerkennung galt. Beide Fälle der Integration fahren Hinwege und Nachschritt in einer Transaktion. Ereignisversion und Urheber bleiben SQL-NULL. Koexistenz und die Abweisung einer Wiederholung mit `blf_process_instance_start` sind belegt. |
| Paar `process-waiting-upgrade` | Geprüft, ohne Befund. Die Dateien sind seit ihrem Entstehen unverändert, und `after.yaml` gleicht byte-genau `process-start-key-upgrade/before.yaml`. `upgrade-vorher/schema.*` bleibt unverändert, weil `upgradeAusgaenge` das neue Ausgangsmodul als Ziel eines Paars ausnimmt. |
| Sperren in `claimOne` | Geprüft, ohne Befund außer F-1 und F-8. In `claimDue` und `advance` folgen Rechtezähler (geteilt), Mandantensatz, `clearCommands` der terminalen Pläne und danach die Instanzen aufsteigend nach `instanceId`. Das entspricht SPEC-386 Nr. 6. Je Weg wird ein Fall rot, wenn die Sperre fehlt. |
| Tags gegen Rumpf, Umzug | Geprüft, ohne Befund außer F-1. Jeder neue Fall trägt `@spec` mit der Kennung, die er prüft. Die acht Fälle aus `200291fa3` stehen in `66a3bbbb6` unverändert in `ProcessKernelGrundlageTest`. `ProcessKernelTest` ist gegenüber dem Stand vor dem Slice netto unverändert. Kein Fall von `main` fällt weg, deshalb braucht es keine Zeile „Fall → Ziel“. |
| Kommentare nach `AGENTS.md` §3.7 | Geprüft, ohne Befund außer F-6 und F-7. Kein Kommentar beschreibt eine verworfene Alternative oder abwesenden Text. |
| Zeilenlänge | Geprüft, ohne Befund: keine neue Zeile in `src/main` unter `blf/` über 120 Zeichen. |
| Sensor-Beschreibungen (`AGENTS.md` §4) | Geprüft, ohne Befund. `harness/sensors/integration-test.md` nennt das neue Paar und den Nachschritt. Die Zeilen in `harness/README.md` §Sensors bleiben zutreffend. |
| Hard Rules §3.2, §3.3, §3.5, §3.8 | Geprüft, ohne Befund. Keine Inline-Suppression, kein Move mit Inhalt im selben Commit, keine `Accepted`-ADR berührt, Stempel nur in den Commits der Läufe. |
| Schnitt gegen §1 | Geprüft, ohne Befund. Standwahl, Wegwechsel, Eigenänderungen, `processSelection` und die Anlage der Folgeinstanz sind nicht gebaut. Die Felder werden nur geführt. Kein Port in `blf-api` ist geändert. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:**
Sperrfolge zwischen Instanz und Befehlsschlüsseln umgekehrt · Tragende Stelle ohne Fall · Fehlerweg am Eingang
uneinheitlich zwischen zwei Rollen · Rest einer Spec-Zusage ohne benannten Träger · Dokumentierter Weg weicht vom
belegten Weg ab · Datei-Tabelle nicht fortgeschrieben · Kommentar sagt mehr als der Code · Zusage im KDoc ohne
Gegenfall · Konfliktzweig ohne Fall · Pflicht einer Spalte nach Upgrade offen · Hinweis an Verifier.

## Verdikt

**Merge-blockierend:** ja, bis F-1 im Slice behoben ist und F-2 und F-3 mit Übergabe-Artefakt bei ihrer Rolle liegen.
F-1 ist eine Abweichung von der Sperrfolge, die dieser Diff einführt. F-2 und F-3 brauchen keine Codeänderung in
diesem Slice, sondern eine Entscheidung bzw. einen Träger. LOW und INFO blockieren nicht.

**Übergabe:** F-1, F-4 bis F-7 an den Implementer. F-2 und F-9 an den Architect als Lesart zu SPEC-465 Nr. 1 und
SPEC-454 Nr. 11, mit dem Plan-Abschnitt „Lesart zur Ereignisversion“ als Eingang. F-3 an den Planner: Aufnahme in
`slice-543` oder eine Zeile in CO-008. F-10 an den Verifier. Nach der Korrektur von F-1 prüft eine gezielte
Nachschau die behobenen MEDIUM-Befunde am korrigierten Diff.
