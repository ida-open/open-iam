# Review-Report: Restore im Audit präzisiert (Spezifikation) — 2026-12-24

**Review-Art:** Design — Spezifikation gegen Lastenheft, übrige Spezifikation und angenommene ADRs.

**Gegenstand:** Commit `a4106a544` auf dem Zweig `plan-start` (nicht auf `main`): SPEC-222 Nr. 5, SPEC-352 Nr. 4,
SPEC-428 Nr. 3 g) und Nr. 6, SPEC-482 Nr. 5; dazu die Zellen des Architects zu slice-578.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
  [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md); THR-003, THR-075
- SPEC-123, SPEC-222, SPEC-226, SPEC-301, SPEC-352, SPEC-354, SPEC-428, SPEC-441, SPEC-446, SPEC-458, SPEC-482;
  Plan zu slice-578; `AGENTS.md`
- Prüfer im Code: `AuditCheckpointChecks`, `AuditRecordChecks`, `StoredAuditVerifier`, `AuditChainVerification`
- Vorgabe des Nutzers laut Auftrag: Start auch ohne erreichbaren Signaturschlüssel; die Signatur wird mit derselben
  Restore-Angabe nachgeholt.

Alle Abläufe sind aus Text und Code hergeleitet, keiner ist ausgeführt. Gesucht wurde in der ganzen Spezifikation nach
`recordRestore`, `lastKnownSequence`, `restoredAt`, `AUDIT_RESTORE`, `AUDIT_CHAIN_REMOVED`, `blf_restore`,
`lastRestoreId`, `SPEC-222 Nr. 5`, `INSTALLATION_ID` und `THR-003`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Bei Signaturausfall steht das Ereignis ohne Prüfpunkt, die Zeile in `blf_restore` entsteht aber allein in der Transaktion des Prüfpunkts. Bis zum Nachholen nennt `lastRestoreId` den Stand vor dem Restore, und eine im Verlustfenster verbrauchte oder widerrufene Genehmigung gilt nach `READY` wieder. | [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) Nr. 5, SPEC-446 Nr. 5 und Nr. 7 e) | `spec/specification.md` · „geschrieben in der Transaktion dieses Prüfpunkts“ | ja, durch einen Teilfall zu `PRV-CT-104` | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-2 | HIGH, blockiert | Ein Mandant in `DELETED` ohne Ereignis und Prüfpunkt entfällt aus Erfassung und Prüfung, ohne dass ein Nachweis der verfahrensgemäßen Entfernung verlangt ist. Eine von Hand gelöschte Kette wird bei der Restore-Prüfung nicht gemeldet, auch nicht bei bekannter letzter Nummer. | [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) b), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) Nr. 5 | `spec/specification.md` · „weil das Aufbewahrungsverfahren seine Kette entfernt hat“ | ja, durch eine Zelle ohne `AUDIT_CHAIN_REMOVED` | Ausnahme ohne prüfbare Bedingung |
| F-3 | MEDIUM, blockiert | Liegt der Kettenkopf nach `restoredAt`, liegt `from` nach `to`; ein solcher `gap` erklärt nichts, und die Prüfung meldet dauerhaft `CHECKPOINT_SEQUENCE_GAP`. Das trifft eine nachgereichte Angabe und jeden nach dem Restore angelegten Mandanten, sobald eine weitere Instanz mit derselben Angabe startet. | [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) d), [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | `spec/specification.md` · „`to` ist `restoredAt`, der Zeitpunkt des Abschlusses“ | ja, durch zwei Zellen | Zeitgrenzen aus zwei Uhren ohne Reihenfolge |
| F-4 | MEDIUM, an den Verfasser | Das Nachholen vergleicht `to` der Angabe mit dem des Ereignisses, ohne die Genauigkeit zu nennen. Trägt `restoredAt` feinere Stellen, als gespeichert werden, sind die Werte nie gleich, und der Prüfpunkt entsteht nie. | SPEC-222 Nr. 5 (g), SPEC-123 a) (3), SPEC-268 | `spec/specification.md` · „dieselben Werte `fromSequence`, `toSequence` und `to`“ | ja, mit `restoredAt` in Nanosekunden | Vergleich ohne Wertsemantik |
| F-5 | MEDIUM, an den Verfasser | Geregelt ist nur „ohne `INSTALLATION_ID` und ohne Kette“. Fehlt die Kennung bei bestehender Kette, ist kein Ausgang genannt; Zelle R-17 erwartet bei fehlender Kennung stets den Entfall. Der Restore fehlte dann im Audit der Installation. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), SPEC-354 | `spec/specification.md` · „Ohne `INSTALLATION_ID` (SPEC-354) und ohne Kette“ | ja, durch einen Lauf mit Kette ohne Kennung | Kombination zweier Bedingungen offen |
| F-6 | MEDIUM, an den Verfasser | Bleibt die Restore-Angabe in der Konfiguration, wird ein gelöschter Prüfpunkt n nach einem Neustart mit derselben Nummer n neu signiert, samt Änderungen an den Ereignissen seit dem Restore. Eine Prüfung mit der letzten bekannten Nummer n meldet nichts. | THR-003, SPEC-222 Nr. 5 (d) und (g) | `docs/user/betrieb-restore.md` · „Reichen Sie die Angabe an `initialize` weiter“ | ja, mit Kürzung auf den Stand vor n | Eingang des Betreibers ohne Ende der Geltung |
| F-7 | MEDIUM, an den Verfasser | Den Zellen fehlen Fälle zu Sätzen des Texts, siehe „Vollständigkeit der Zellen“. | Plan zu slice-578, Satztabelle | Zellen R-1 bis R-20 | ja | Tragende Stelle ohne Fall |
| F-8 | INFO, Entscheidung | Solange der Prüfpunkt aussteht, meldet eine Prüfung mit einer verlorenen Nummer `CHECKPOINT_NEWEST_MISSING`, also `MANIPULATION`, obwohl der Restore angegeben ist. | [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) c) und d) | `spec/specification.md` · „erklärt kein Ausweis eine fehlende Nummer“ | ja | Folge einer Entscheidung nicht ausgewiesen |

### Zu F-1: Ablauf und Wortlaut

1. Eine Genehmigung G wird nach der Sicherung verbraucht. Der Restore bringt sie unverbraucht zurück.
2. Beim Start mit Angabe fehlt der Schlüssel. Das Ereignis steht, `blf_restore` hat keine Zeile, der Start gelingt.
3. `lastRestoreId` liefert denselben Wert wie bei der Erteilung. G gilt und wird ein zweites Mal verbraucht.

Ein zweiter Fall betrifft die Reihenfolge: Steht der Prüfpunkt des ersten Restores aus und nennt der zweite ein
früheres `restoredAt`, ist n des zweiten kleiner. `lastRestoreId` wählt nach der höchsten Nummer und nennt den ersten.

**Wortlaut SPEC-446 Nr. 5, Zeile `blf_restore`:**

> (erfasste Restores je Mandant, je mit der `sequence` n nach SPEC-222 Nr. 5 (d), geschrieben in der Transaktion des
> Ereignisses `AUDIT_RESTORE`, auch wenn der Prüfpunkt nach SPEC-222 Nr. 5 (g) aussteht)

**Wortlaut SPEC-222 Nr. 5 (d), zu ergänzen:**

> Ereignis, Zeile in `blf_restore` und Prüfpunkt entstehen in einer Transaktion; bei Signaturausfall (g) entstehen
> Ereignis und Zeile ohne ihn. Führt `blf_restore` für eine andere `restoreId` eine `sequence` N, zu der kein Prüfpunkt
> besteht, ist n größer als N.

**Wortlaut `PRV-CT-104`, zu ergänzen:**

> Signaturausfall beim Restore: Die Genehmigung ist schon vor dem Nachholen nicht verwendbar; das Nachholen ergibt keine
> zweite Zeile. Zweiter Restore mit früherem `restoredAt`, während der Prüfpunkt des ersten aussteht: `lastRestoreId`
> nennt den zweiten.

[ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) ist angenommen und sagt „Prüfpunkt und
Restore-Zeile beide oder keines“. Die Änderung braucht deshalb eine Folge-ADR, siehe Entscheidung 1.

### Zu F-2: Deckung und Wortlaut

**Deckt eine Entscheidung die genannte Grenze?** Nein. THR-003 und
[ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) nehmen allein hin, dass das Löschen des
jüngsten Prüfpunkts samt der Ereignisse danach unbemerkt bleibt, solange die Prüfung die letzte Nummer nicht kennt.
Hier entfällt die Prüfung ganz, also auch mit bekannter Nummer. Nr. 5 derselben ADR verlangt den Eintrag im Audit der
Installation gerade, „weil sonst nichts mehr belegte, dass und wann entfernt wurde“.

**Billiger Schutz:** ja, `AUDIT_CHAIN_REMOVED` genügt. Das Ereignis entsteht in derselben Transaktion wie die Entfernung
und liegt in derselben Datenhaltung, steht also in jedem Sicherungsstand, der die Entfernung enthält. `lastRemovedHash`
gleicht dem `eventHash` des Kettenkopfs, denn der Kopf bleibt nach SPEC-441 Nr. 7 e) stehen. Die Kette der Installation
schützt das Ereignis mit ihrem eigenen Schlüssel.

**Zweite Stelle:** Die Prüfoperation regelt den Fall nicht („solange seine Kette besteht“). Der Prüfer meldet für jede
entfernte Kette `CHAIN_BROKEN`, weil der Kopf ein Ereignis nennt, das fehlt. `make audit-chain-verify` meldete so jede
rechtmäßig entfernte Kette als Manipulation. Die Regel gehört deshalb nach Nr. 4 b), und Nr. 5 (a) verweist darauf.

**Wortlaut SPEC-222 Nr. 4 b), neue Ziffer:**

> (3) **Entfernte Kette:** Führt ein Mandant in `DELETED` weder Ereignis noch Prüfpunkt, sucht die Prüfung im Audit der
> Installation, Archiv eingeschlossen, das Ereignis `AUDIT_CHAIN_REMOVED` mit seiner `tenantId`. Gleicht dessen
> `lastRemovedHash` dem `eventHash` des Kettenkopfs, ist die Kette verfahrensgemäß entfernt: Das Ergebnis ist `OK` ohne
> Prüfgrenzen, und `lastKnownSequence` bleibt außer Betracht. Sonst ist es `CHAIN_BROKEN`.

**Wortlaut SPEC-222 Nr. 5 (a), dritter Satz:**

> Ist die Kette eines Mandanten in `DELETED` nach Nr. 4 b) (3) verfahrensgemäß entfernt, entfallen für ihn (b) bis (d)
> (Lesart der Spezifikation: Er hat kein Audit mehr; den Restore erfasst das Audit der Installation). Fehlt der
> Nachweis, entfallen (b) bis (d) ebenso, und die Prüfung meldet `CHAIN_BROKEN`.

In SPEC-482 Nr. 5 entfällt dann der Zusatz „soweit die Prüfung nicht entfällt“ für Mandanten; für die Installation
bleibt er. Was gilt, wenn `AUDIT_CHAIN_REMOVED` selbst nach Ablauf seiner Frist entfernt ist, ist Entscheidung 2.

**Zelle R-18, zu ergänzen:** Ereignisse und Prüfpunkte gelöscht, kein `AUDIT_CHAIN_REMOVED` bzw. eines mit anderem Hash
bzw. anderer `tenantId`: `CHAIN_BROKEN`, der Start gelingt. Rote Mutation: Entfall ohne Blick ins Audit der
Installation.

### Zu F-3: Ablauf und Wortlaut

Restore um 10:00, alle Instanzen starten mit Angabe. Um 11:00 entsteht Mandant C, um 12:00 startet eine weitere Instanz
mit derselben Angabe. Für C ist die `restoreId` nicht erfasst. `from` ist 11:00, `to` ist 10:00: Der neue Prüfpunkt
trägt einen `gap`, der nichts erklärt. Der Befund bleibt, weil Prüfpunkte nicht geändert werden. Dasselbe geschieht in
jeder Kette, wenn der erste Start die Angabe vergaß und schon Ereignisse schrieb.

**Wortlaut SPEC-222 Nr. 5 (b), nach dem Satz zu `to`:**

> Liegt der `occurredAt` des Kettenkopfs nach `restoredAt`, etwa bei einer nachgereichten Angabe, ist `from` gleich
> `to`.

**Wortlaut SPEC-222 Nr. 5 (a), zu ergänzen:**

> Ein Mandant, dessen Kette mit einem `CREATE` nach `restoredAt` beginnt, gehört nicht zum wiederhergestellten Bestand;
> für ihn entfallen (b) bis (d).

**Zellen:** Kettenkopf nach `restoredAt`: `RESTORE_GAP`, kein `MANIPULATION` (Mutation: `from` bleibt der Kopf). Mandant
nach dem Restore angelegt, zweiter Start mit derselben Angabe: kein `AUDIT_RESTORE` bei ihm (Mutation: jeder Mandant
ohne diese `restoreId` erfasst).

### Zu F-4 bis F-6: Vorschläge

- **F-4**, SPEC-222 Nr. 5 (b): „`to` ist `restoredAt`, auf Millisekunden abgeschnitten (SPEC-268); mit diesem Wert
  rechnen auch (d) und der Vergleich nach (g).“
- **F-5**, SPEC-222 Nr. 5 (a): „Besteht die Kette der Installation und fehlt `INSTALLATION_ID`, scheitert die
  Initialisierung mit `INSTALLATION_CONFIGURATION_INVALID`.“ R-17 bekommt dazu einen Lauf.
- **F-6**, `docs/user/betrieb-restore.md`: „Entfernen Sie die Restore-Angabe, sobald alle Instanzen `READY` sind und
  kein Prüfpunkt aussteht.“ Ohne (g) gab es den Weg auch, dann musste zusätzlich `AUDIT_RESTORE` fehlen. Der Logeintrag
  `INFO` mit derselben Nummer ist das einzige Anzeichen.

### Vollständigkeit der Zellen

Neben den Zellen zu F-1 bis F-5 fehlen:

| Satz | Fehlender Fall | Rote Mutation |
|---|---|---|
| (g) „Maßgeblich ist das jüngste `AUDIT_RESTORE`“ | Prüfpunkt steht aus, neuer Start mit anderer `restoreId`: ein Prüfpunkt zur neuen, keiner zur alten | erstes statt jüngstes Ereignis gewählt |
| (g) Vergleich von `fromSequence` | Prüfpunkt r nach dem ersten Start gelöscht: kein `sign` | allein L und `restoredAt` verglichen |
| (g) nachgeholt genau einmal | zwei Instanzen holen gleichzeitig nach: ein Prüfpunkt, ein `AUDIT_CHECKPOINT` | Prüfung vor der Sperre des Kettenkopfs |
| (f) mit (g) | Schlüssel fehlt allein der Installation | Ausfall dort beendet den Start |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Lücke bei L kleiner oder gleich r | geprüft, ohne Befund: `gap` r + 1 bis r mit n = r + 1; der Prüfer nimmt ihn als `RESTORE_GAP` an |
| Leere Kette der Installation, Kette ohne Prüfpunkt | geprüft, ohne Befund: r = 0, `fromSequence` 1, Anker ist die Wurzel; `headAuditId` ist im Vertrag schon optional |
| Nachholregel (g), Fälschung über die Datenbank | geprüft: Ein eingefügtes oder geändertes `AUDIT_RESTORE` führt ohne Angabe des Betreibers zu keiner Signatur; es kann das Nachholen nur aufhalten, und `WARN` läuft weiter. Offen bleibt F-6 |
| Ereignisse zwischen Restore und Nachholen | geprüft, ohne Befund: ungeschütztes Fenster nach THR-003, wie bei jedem Signaturausfall |
| Reihenfolge des Startwegs, R-20 | geprüft, ohne Befund: stimmt mit SPEC-428 Nr. 3 c), d), f), g) überein; das Eintragen der Module schreibt kein Audit-Ereignis |
| Prüfung bei der Initialisierung ohne `lastKnownSequence` | geprüft, ohne Befund: n liegt über L; steht der Prüfpunkt aus, entsteht kein falscher Befund |
| Aufschub nach dem Restore, SPEC-226 Nr. 6 | geprüft, ohne Befund: hängt am Ereignis, nicht am Prüfpunkt |
| Decken-Regel, Historie-Zeile | geprüft, ohne Befund: keine ADR, kein Slice, kein Commit genannt |
| [ADR-0052](../plan/adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) | geprüft, ohne Befund: Lücke vor dem Anwenden der Ablage; „neue Absicherung“ folgt bei Ausfall später, gedeckt durch [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) c) |

## Offene Entscheidungen

1. **Folge-ADR zu [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) (F-1).** Empfehlung: Die
   Restore-Zeile entsteht mit dem Ereignis. Die Alternative, `READY` bis zur Signatur aufzuhalten, widerspricht der
   Vorgabe des Nutzers.
2. **Nachweis der Entfernung nach Ablauf seiner eigenen Frist (F-2).** `AUDIT_CHAIN_REMOVED` darf das
   Aufbewahrungsverfahren der Installation später selbst entfernen. Danach ist eine rechtmäßig entfernte Kette nicht
   mehr von einer gelöschten zu unterscheiden. Empfehlung: Hat die Kette der Installation schon einen Anfang entfernt
   und fehlt das Ereignis, meldet die Prüfung keinen Befund, sondern ein `WARN` mit `tenant_id`; die Grenze steht in
   THR-003 und in einer ADR. Alternative: Das Ereignis bleibt unbefristet; dann entfernt das Verfahren in der Kette der
   Installation auch nichts, was danach kam.
3. **Befund bei ausstehendem Prüfpunkt (F-8).** Empfehlung: so lassen, weil ein unsigniertes Ereignis nichts belegen
   kann, und es als Lesart in SPEC-222 Nr. 5 (g) kennzeichnen. Der Nutzer sollte die Folge kennen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 5 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zwei Stellen derselben Festlegung ohne Abgleich · Ausnahme ohne prüfbare Bedingung ·
Zeitgrenzen aus zwei Uhren ohne Reihenfolge · Vergleich ohne Wertsemantik · Kombination zweier Bedingungen offen ·
Eingang des Betreibers ohne Ende der Geltung · Tragende Stelle ohne Fall · Folge einer Entscheidung nicht ausgewiesen

## Verdikt

**Merge-blockierend:** ja — F-1, F-2 und F-3 widersprechen einer angenommenen ADR bzw. dem Lastenheft. F-4 bis F-7
blockieren nach der Regel für Spezifikationen nicht und gehen an den Verfasser; F-8 ist eine Entscheidung.

**Übergabe:** an den Architect. slice-578 beginnt erst mit dem korrigierten Text. Der Teil von F-1 zu `blf_restore`
betrifft auch slice-661, das die Tabelle baut.

## Nachschau — 2026-12-24

**Gegenstand:** Diff `165fdb26d..c51f7b355` auf `plan-start`, darin
[ADR-0215](../plan/adr/0215-restore-eines-mandanten-mit-dem-audit-ereignis-festhalten.md) (Proposed), und die Zellen
„Stand nach Review“ zu slice-578. Einzige Nachschau. Aus Text und Code hergeleitet, kein Test ausgeführt.

### Stand der Befunde

| ID | Ergebnis |
|---|---|
| F-1 | behoben, besser als der Vorschlag: `position` hängt weder an Uhr noch Prüfpunkt; auch der zweite Restore bei ausstehendem erstem ist richtig |
| F-2 | tragbar aufgeteilt: Die Prüfung findet statt und meldet `CHAIN_BROKEN`; rechtmäßig entfernt erst slice-514. Zwei Ergänzungen dorthin, siehe N-4 |
| F-3, F-4, F-5 | behoben; Folge zu F-3 in N-3 |
| F-6 | Pflicht und Grenze benannt; die Hinnahme hat keine Entscheidung, siehe N-1 |
| F-7 | behoben: R-15, R-17 bis R-19, R-23 bis R-28 decken die genannten Sätze |
| F-8 | als Lesart gekennzeichnet; die Folge kennt der Nutzer noch nicht aus der Vorlage |

**Aktiver Mandant ohne Ereignisse und Prüfpunkte (R-16):** richtig. Das neue Ereignis trägt als `previousHash` den Hash
des stehenden Kettenkopfs, der Anker ist die Wurzel; `AuditRecordChecks` meldet dann `CHAIN_BROKEN`. Auch der strengere
Bereich der Lücke (R-23) erzeugt mit den Regeln (b) und (d) keinen falschen Befund.

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM, blockiert | THR-003 nimmt neu hin, dass ein gelöschter Prüfpunkt des Restores auch bei bekannter Nummer unbemerkt bleibt. Die angenommene Entscheidung hält das Löschen gerade deshalb für tragbar, weil die Prüfung es mit der Nummer meldet. Keine ADR trägt die neue Hinnahme, und die neue ADR sagt, die alte bleibe. | [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), hingenommene Bedrohungen, Zeile 2 | `spec/specification.md` · „auch mit dieser Nummer, denn der nächste Start“ | nein — Entscheidung | Hinnahme ohne Entscheidung |
| N-2 | MEDIUM, an den Verfasser | `from` ist der `occurredAt` des Kettenkopfs. Fehlt dessen Ereignis, wie in R-16, gibt es den Wert nicht: `AuditHead` führt allein `auditId` und `eventHash`. | SPEC-222 Nr. 5 (b), SPEC-441 Nr. 7 | `spec/specification.md` · „bei einer Kette, an die nie angefügt wurde“ | ja, R-16 mit Erwartung für `from` | Randfall der Regel ohne Wert |
| N-3 | MEDIUM, an den Verfasser | Für einen nach dem Restore angelegten Mandanten entfallen nur (b) bis (d). Die übrigen Schritte aus SPEC-428 Nr. 3 d) sind nicht ausgenommen, und ohne Ereignis belegt nichts, dass sie gewirkt haben. Ein späterer Start mit derselben Angabe könnte seine Bindungen und Anforderungen verwerfen. | SPEC-428 Nr. 6 | `spec/specification.md` · „Je Mandant und für die Installation wirken die Schritte“ | ja, R-26 mit `applyRestore` | Ausnahme nur an einer von zwei Stellen |
| N-4 | LOW, an slice-514 | Die Übergabe zu F-2 steht nur in der Zellen-Datei, nicht im Plan von slice-514. Und „jede entfernte Kette ist `CHAIN_BROKEN`“ gilt nur, solange der Kettenkopf steht: Ist auch er gelöscht, meldet der Prüfer `OK`. | [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) b), `AuditRecordChecks.finish` | Zellen-Datei · „Heute meldet der Prüfer“ | ja, mit gelöschtem Kopf | Übergabe ohne Artefakt |
| N-5 | LOW, an den Verfasser | Die neue ADR nennt für `PRV-CT-104` allein `make e2e-embedded`. In der abgelösten stehen dafür `make contract-test` und `make integration-test`; diese Zeile gehört nicht zum Umfang der Ablösung und gälte fort. | [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md), Fitness Function | neue ADR · `Supersedes` | ja | Umfang der Ablösung unvollständig |
| N-6 | MEDIUM, blockiert | Nachgelesen am Stand `4bd6bad5d`: Der Wortlaut zu N-3 unten war zu weit, die Sperren bis zur Freigabe gelten zu Recht auch für den später angelegten Mandanten. Die Aufzählung ist aber unvollständig: Das dauerhafte Sperren des automatischen Entzugs (SPEC-312 Nr. 8 b)) ist weder Verwerfen, Schließen oder Beenden noch eine Sperre bis zur Freigabe; das Lastenheft beschränkt es auf Kampagnen im wiederhergestellten Stand. Ebenso offen ist das Kennzeichen der Bindungen (SPEC-675 Nr. 3 b)). R-26 passt. | [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) g), [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung) i) | `spec/specification.md` · „verwirft, schließt und beendet keiner dieser Schritte etwas“ | ja, Kampagne mit `autoRevoke` in C, danach Start mit derselben Angabe | Ausnahme mit unvollständiger Aufzählung; **behoben**, siehe SPEC-428 Nr. 6 |
| N-7 | LOW, an den Verfasser | Nachgelesen am Stand `695682b7b`: N-6 ist behoben, die Ableitung ist richtig bei fehlendem erstem Ereignis, entfernter Kette und abgelaufenem Anfang, im Zweifel wird verworfen, und die Sperren gelten in jedem Mandanten. Zwei Lücken beim zweiten Start: Hatte ein wiederhergestellter Mandant weder Ereignis noch Kettenkopf, ist sein erstes Ereignis das `AUDIT_RESTORE` des ersten Starts, liegt nach `restoredAt`, und `recordRestore` liefert `false`. Und „je `restoreId` einmal“ lässt offen, ob `recordRestore` erneut gerufen wird, obwohl `restoredTenants` das voraussetzt. | SPEC-222 Nr. 5, SPEC-428 Nr. 1 | `spec/specification.md` · „Allein dann liefert `recordRestore` `false`“ | ja, Mandant ohne Kette und Kopf, zweiter Start mit derselben Angabe | Randfall der Regel beim zweiten Start; **behoben**, siehe SPEC-222 Nr. 5 und Nr. 5 (a) |
| N-8 | MEDIUM, blockiert | Nachgelesen am Stand `4d6258acd`: Fehlt allein der öffentliche Schlüssel des jüngsten Prüfpunkts (`CHECKPOINT_KEY_UNKNOWN`), ist seine Gültigkeit unbekannt. Nr. 5 (d) nimmt dann einen älteren Anker oder die Kettenwurzel und signiert ihn; eine rechtmäßig gekürzte Kette meldet `CHAIN_BROKEN` auch noch, wenn der Schlüssel nachgereicht ist. Bei nicht lesbarem Schlüsselbestand steht der Prüfpunkt aus; dass der Anker erst beim Nachholen bestimmt wird, sagt (g) nicht. SPEC-428 Nr. 6 ist richtig; SPEC-986 Nr. 5 widerspricht mit „mit jeder Initialisierung“ (nicht blockierend). | [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), SPEC-222 Nr. 4 h) | `spec/specification.md` · „oder seine Signatur nicht gültig, ist r dennoch“ | ja, R-30 mit fehlendem altem Schlüssel und gekürzter Kette, danach Schlüssel nachgereicht | Unbekannt gleich ungültig behandelt; **behoben**, siehe SPEC-222 Nr. 5 (d) und (g), SPEC-986 Nr. 5 |

### Wortlaut

**N-1, neue ADR, eigener Abschnitt nach „Konsequenz“:**

> **Hingenommene Bedrohung.** Ergänzt [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).
> Solange der Betreiber die Restore-Angabe übergibt, signiert ein Neustart einen gelöschten Prüfpunkt des Restores mit
> derselben Nummer neu. Das Löschen samt der Änderungen an den Ereignissen seit dem Restore fällt dann auch mit
> bekannter Nummer nicht auf (`THR-003`, Grenze `ARC-056`). Tragbar, weil der Betreiber die Angabe entfernt, sobald alle
> Instanzen `READY` sind und kein Prüfpunkt aussteht, und ein zweiter Logeintrag mit derselben Nummer es anzeigt. Eine
> Unterscheidung in der Datenhaltung träfe derselbe Eingriff. Erneut prüfen, wenn ein solcher Eingriff festgestellt wird
> (Messgröße: ein Fall) oder ein Speicher außerhalb der Datenhaltung die letzte Nummer führt.

Dazu `Bezug:` bei der alten ADR „bleibt, ergänzt um eine hingenommene Bedrohung“ und `Schärft:` SPEC-113 (THR-003)
und SPEC-428 Nr. 6.

**N-1 und F-8, neue ADR, „Zur Annahme durch den Operator“, Zusatz:**

> **Zwei Folgen des Starts ohne Schlüssel und der Restore-Angabe:** Bis die Signatur nachgeholt ist, meldet eine Prüfung
> mit einer verlorenen Nummer eine Manipulation, obwohl der Restore angegeben ist. Und die Restore-Angabe muss nach dem
> Wiederanlauf aus der Konfiguration entfernt werden; bis dahin könnte jemand mit Schreibzugriff auf die Datenbank
> Audit-Einträge seit dem Restore ändern, ohne dass die Prüfung es meldet.

**N-2, SPEC-222 Nr. 5 (b):** nach „bei einer Kette, an die nie angefügt wurde,“ einfügen:

> oder deren Ereignis zum Kettenkopf nicht lesbar vorhanden ist,

R-16 (Zusatz) erwartet dann `from` = `1970-01-01T00:00:00Z` und `headAuditId` des stehenden Kopfs; Mutation: Start
scheitert am fehlenden Ereignis.

**N-3, SPEC-428 Nr. 6,** nach „je `restoreId` einmal.“:

> Ein Mandant, der nach dem Restore angelegt ist (SPEC-222 Nr. 5 (a)), gehört nicht dazu; für ihn wirkt keiner dieser
> Schritte.

R-26 erwartet zusätzlich: kein `applyRestore` für C, auch beim dritten Start; Mutation: Teilnehmer für jeden Mandanten
gerufen.

**N-4, Plan zu slice-514:** die Übergabe aus der Zellen-Datei übernehmen, mit dem Zusatz „Fehlt auch der Kettenkopf, ist
das Ergebnis bei einem Mandanten in `DELETED` ebenfalls `CHAIN_BROKEN`“.

**N-5, neue ADR, `Supersedes`,** zu ergänzen: „in der Zeile ‚Testkit‘ der Fitness Function die Zuordnung von
`PRV-CT-104`; der Fall läuft in `make e2e-embedded`“. SPEC-682 nennt ihn dann neben `PRV-CT-135` bis `PRV-CT-140`.

### Die neue ADR im Übrigen

| Prüfpunkt | Ergebnis |
|---|---|
| Alternativen | vier, je mit Abwägung; B, C und D zu Recht verworfen. D trifft zu: Nach dem Entfernen des Ereignisses gälte die alte Genehmigung wieder |
| Fitness Function | jede Entscheidung mit roter Mutation; „keine Zeile für `DELETED`“ deckt die Zelle bei slice-661 |
| Trigger | beobachtbar, mit Ort |
| Umfang der Ablösung | Zeile, Auswahl, Ablauf, Fall und Mutation getroffen; Nr. 5 der abgelösten bleibt zu Recht; offen allein N-5 |
| Text gegen Spezifikation | SPEC-446 Nr. 5 und Nr. 7 e) und `PRV-CT-104` stimmen wörtlich überein |
| Übergabe an slice-661 | W-14 und W-16 benannt; der Plan selbst folgt nach der Annahme, auch §2 und §3 („in der Transaktion des Prüfpunkts“) |

### Verdikt der Nachschau

**Merge-blockierend:** ja, allein N-1. F-1, F-3, F-4, F-5 und F-7 sind erledigt; N-2 bis N-5 blockieren nicht.

**Vorlage an den Nutzer:** Die neue ADR kann vorgelegt werden, sobald der Wortlaut zu N-1 eingefügt ist.
Die Entscheidung selbst ist richtig. Eine weitere Nachschau ist nicht nötig, wenn der Wortlaut übernommen wird.
