# ADR-0122: Folgeinstanz je Elterninstanz und Auslöseereignis

**Status:** Accepted

**Datum:** 2026-12-18

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) allein in Nr. 6 im Satz „Sie ist
je Mandant, Ursprunginstanz und Schritt eindeutig, mit eigener Instanzkennung.“ und in der Fitness-Zeile
„PostgreSQL-Durchstich“ (ohne Zusatz), soweit beide die Eindeutigkeit der Folgeinstanz betreffen. Die eigene
Instanzkennung, der Auslöser der Folgeinstanz, ihre Urheber, die Koexistenz mit der gewöhnlichen Instanz und alle
übrigen Entscheidungen von ADR-0098 gelten fort.

**Bezug:** [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).

**Schärft:**
[`SPEC-124`](../../../spec/specification.md#spec-124--prozessinstanz),
[`SPEC-401`](../../../spec/specification.md#spec-401--befehle-eines-prozesses),
[`SPEC-454`](../../../spec/specification.md#spec-454--prozess-port).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Wählt ein `APPLY_COMMAND` O wegen einer gegenüber dem Auslöser hinzugekommenen Identität, legt derselbe Commit nach
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 6 eine Folgeinstanz derselben Definition an.
Sie beginnt mit dem Ereignis der gesperrten Version und den Urhebern der Versionen nach dem Auslöser der
Elterninstanz und durchläuft die ganze Definition auf dieser Grundlage. Eindeutig ist sie bisher je Mandant,
Elterninstanz und Schritt. SPEC-401 Nr. 4 f), SPEC-124 und der `start_key` `["followUp", parentInstanceId,
sourceStepId]` nach SPEC-454 Nr. 11 setzen das um, der Kern ebenso.

Der Schritt im Schlüssel ist die falsche Achse. Die Folgeinstanz deckt keinen Schritt ab, sondern ein Ereignis: Sie
wertet jeden Schritt der Definition auf der neueren Version aus. Daraus folgen zwei Fehler.

1. **Zwei Folgeinstanzen zum selben Ereignis.** Wählen zwei Befehlsschritte derselben Elterninstanz bei derselben
   gesperrten Version wegen derselben hinzugekommenen Identität O, entstehen zwei Folgeinstanzen mit demselben
   Auslöser und denselben Urhebern. Sie sind reine Duplikate. `CREATE_OBJECT` kennt kein `NO_EFFECT` und legt zwei
   Objekte an. Das widerspricht der Fitness-Absicht von ADR-0098 („die Wiederholung der Elternwirkung erzeugt keine
   weitere Folgeinstanz“). Das Boundary-Kriterium von
   [`LH-FA-04`](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) schließt den doppelten
   fachlichen Effekt wörtlich nur für einen erneut zugestellten Schritt aus; die Doppelung hier entsteht aus zwei
   einmal ausgeführten Schritten, liegt aber in derselben Richtung. Im Referenzpaket tritt der Fall nach einem
   Wegwechsel am Schritt `revoke` auf; dort enden beide Folgeinstanzen mit `OWN_ADVANTAGE_REJECTED`, die Doppelung
   bleibt also ohne Wirkung, besteht aber.
2. **Keine Folgeinstanz für eine neuere Version.** Ein nach einem Wegwechsel erneut erreichter Schritt S, der wegen
   einer in V2 hinzugekommenen Identität O wählt, findet den Schlüssel aus seiner ersten Anlage zu V1 vor und legt
   nichts an. Aus dem Kern abgeleitet, nicht durch einen Fall belegt: Aufgefangen wird V2 nur bedingt.
   - Die Folgeinstanz zu V1 hat V1 als Ereignisversion. Erreicht sie ihren Befehlsschritt erst nach dem Commit von
     V2 und betrifft der Befehl die in V2 hinzugekommene Identität, wählt sie selbst O und legt ihre eigene
     Folgeinstanz zu V2 an. Hat sie ihre Befehlsschritte vor V2 schon ausgeführt oder ist beendet, fängt sie V2
     nicht auf.
   - Eine gewöhnliche Instanz zum Ereignis von V2 entsteht nur, wenn eine Definition eines aktiven Stands auf dieses
     Ereignis passt (Ereignistyp, Typ und `change`, `ProcessKernel.accept`). Ein Prozess, der etwa nur auf die
     Anlage eines Objekts startet, erhält für die Änderung V2 keine gewöhnliche Instanz. Sie bindet außerdem den
     dann aktiven Stand und allein die Urheber von V2, nicht den Stand und die Urhebermenge der Elterninstanz.

   Damit bleibt eine Lücke: Ist die Folgeinstanz zu V1 schon über ihre Befehle hinaus und passt V2 auf keine
   Definition, bleibt die Wirkung für die in V2 hinzugekommene Identität aus.

Die Koexistenz einer Folgeinstanz mit der gewöhnlichen Instanz desselben Ereignisses hat ADR-0098 entschieden; sie
ist nicht Gegenstand dieser Entscheidung.

## Entscheidung

Wir wählen **die Eindeutigkeit der Folgeinstanz je Mandant, Elterninstanz und Ereigniskennung der gesperrten
Version**.

1. **Schlüssel.** Der `start_key` einer Folgeinstanz lautet `["followUp", parentInstanceId, triggerEventId]`;
   `triggerEventId` ist die Ereigniskennung der gesperrten Version, die schon heute ihr Auslöser ist. Ein weiterer
   Befehlsschritt derselben Elterninstanz, der bei derselben gesperrten Version O wegen einer hinzugekommenen
   Identität wählt, legt keine zweite an. Ein erneut erreichter oder anderer Schritt, der bei einer neueren
   gesperrten Version so wählt, legt die Folgeinstanz zu deren Ereignis an.
2. **Herkunft.** `followUpOf { instanceId, stepId }` bleibt die Herkunft und nennt den Schritt der ersten Anlage.
   Das Auswahl-Audit nennt `followUpInstanceId` wie bisher allein im Commit, der die Folgeinstanz anlegt.
3. **Bestand.** Das Upgrade bindet jede bestehende Folgeinstanz an den neuen Schlüssel aus `follow_up_of.instanceId`
   und ihrer `trigger_event_id`. Ergeben zwei Zeilen denselben neuen Schlüssel, trägt ihn genau eine nach einer
   deterministischen Regel der Spezifikation; die übrigen behalten ihren bisherigen Schlüssel und laufen weiter.
   Das Upgrade löscht und beendet keine Instanz und ergänzt weder Ereignisversion noch Urheber.
4. **Anlage.** Ob die Folgeinstanz besteht, entscheidet der `start_key`, nicht eine aus ihm abgeleitete
   Instanzkennung: Eine übernommene Bestandszeile trägt die Kennung ihres alten Schlüssels.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Status quo hinnehmen (je Elterninstanz und Schritt) | Keine Änderung an Spec, Schema und Kern | Duplikate je Befehlsschritt mit doppelter Objektanlage; eine neuere Version am erneut erreichten Schritt bleibt ohne Folgeinstanz, aufgefangen nur bedingt |
| **B — je Elterninstanz und Auslöseereignis** | Eine Folgeinstanz je Ereignis, das sie abdeckt; ein neues Ereignis erhält seine eigene; der Auslöser liegt schon in der Zeile | Upgrade der Bestandsschlüssel mit Kollisionsregel; mehr Folgeinstanzen, wenn die Elterninstanz viele neuere Versionen sieht |
| C — je Elterninstanz, Schritt und Auslöseereignis | Schließt Fehler 2, ohne den Schlüssel der ersten Anlage aufzugeben | Fehler 1 bleibt: Zwei Schritte bei derselben Version legen weiter zwei gleiche Folgeinstanzen an |
| D — je Mandant, Definition und Auslöseereignis, über Elterninstanzen hinweg | Fasst auch Folgeinstanzen verschiedener Eltern oder einer Kette zum selben Ereignis zusammen | Die Urhebermenge hängt von der Elterninstanz ab; die zuerst angelegte gewänne, und eine kleinere Urhebermenge schwächte die Prüfung auf eigene Vorteile |

## Konsequenzen

- Positiv: Je Elterninstanz und Ereignis entsteht höchstens eine Folgeinstanz; ein von ihr nicht abgedecktes neueres
  Ereignis erhält seine eigene. Die Zahl der Folgeinstanzen einer Elterninstanz bleibt durch ihre ausgeführten
  Befehlsschritte begrenzt.
- Negativ: Bestehende Folgeinstanzen brauchen ein Upgrade; doppelte Bestandszeilen laufen zu Ende, statt
  zusammenzufallen.
- Grenze, hingenommen: Eine Folgeinstanz zu V1, die selbst eine Folgeinstanz zu V2 anlegt, und die Elterninstanz, die
  bei V2 ebenfalls eine anlegt, ergeben zwei Folgeinstanzen zum Ereignis von V2 mit verschiedenen Urhebermengen.
  Option D schlösse das nur um den Preis einer schwächeren Urheberprüfung. Der Fall setzt zwei fremde Versionen
  während des Laufs der Elterninstanz voraus, die zweite während des Laufs der ersten Folgeinstanz.
- Folgepflicht, Spezifikation: SPEC-401 Nr. 4 f) (Eindeutigkeit je Mandant, Elterninstanz und Ereigniskennung der
  gesperrten Version), SPEC-124 („je Mandant und `followUpOf` eindeutig“ entfällt; `followUpOf` nennt den Schritt
  der ersten Anlage), SPEC-454 Nr. 11 (`start_key` `["followUp", parentInstanceId, triggerEventId]`, Upgrade
  bestehender Folgezeilen samt Kollisionsregel, Feldbeschreibung von `followUpOf`).
- Folgepflicht, Kern: `StartKey.followUp` und `insertFollowUp` in `blf-process` nach Nr. 1 und Nr. 4.
- Folgepflicht, Fälle: der PostgreSQL-Fall „wiederholte Einfügung derselben Folgeanlage“ mit derselben Elterninstanz
  und demselben Ereignis aus einem zweiten Schritt; der Fall im Referenzpaket (`revoke` nach dem Wechsel) kippt auf
  genau eine Folgeinstanz.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Test des Befehlsschritts | Zwei Befehlsschritte wählen bei derselben gesperrten Version O wegen derselben hinzugekommenen Identität: genau eine Folgeinstanz, `followUpOf` nennt den ersten Schritt, das Audit des zweiten nennt keine `followUpInstanceId`. Ein nach dem Wegwechsel erneut erreichter Schritt bei neuerer Version legt eine zweite zum neuen Ereignis an. Replay und Rollback legen keine an. | `make test` |
| Referenzpaket | Das Beispiel wechselt den Weg und wählt an `revoke` erneut O: genau eine Folgeinstanz zum Ereignis. | `make test` |
| PostgreSQL | Die wiederholte Einfügung derselben Folgeanlage aus einem zweiten Schritt scheitert an `(tenant_id, start_key)`; eine Folgeanlage zu einem anderen Ereignis derselben Elterninstanz gelingt. Das Upgrade bindet Bestandszeilen an den neuen Schlüssel, bei zwei Zeilen genau eine, ohne Instanz zu löschen. | `make integration-test-blf-persistence-postgresql` |

## Re-Evaluierungs-Trigger

Ein Fall oder ein Betriebsbefund zeigt eine doppelte fachliche Wirkung aus zwei Folgeinstanzen zum selben Ereignis
aus einer Kette nach Grenze unter Konsequenzen; dann ist Option D mit einer Vereinigung der Urheber neu zu prüfen.
Ebenso, wenn eine hinzugekommene Identität einer neueren Version trotz dieser Entscheidung ohne Wirkung bleibt, oder
wenn die Spezifikation Folgeinstanzen über mehrere Elterninstanzen zusammenführt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-18 | Proposed nach Entscheidung des Betreibers, die Eindeutigkeit als Folge-ADR zu fassen | slice-544 |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
