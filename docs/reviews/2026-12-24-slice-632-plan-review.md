# Review-Report: slice-632 — Bestand in die Formtabelle der Werte übernehmen — 2026-12-24

**Review-Art:** Plan — Slice-Plan gegen Lastenheft, Spezifikation, ADRs und den Code, auf dem er baut.

**Gegenstand:** Plan von `slice-632`, `main`, Commit `df4150482`. Der Auftrag nannte `cbbf1b95f`; seither kam allein
der Start von `slice-735` hinzu.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- Plan von `slice-632`; Pläne von `slice-280`, `slice-296` und `slice-735` für die Überschneidungen
- SPEC-124, SPEC-235 Nr. 7, SPEC-237 Nr. 3, SPEC-240, SPEC-241, SPEC-256 Nr. 9, SPEC-402 Nr. 3, SPEC-462 Nr. 6,
  SPEC-492 Nr. 3
- [ADR-0163](../plan/adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md) (Konsequenzen)
- [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)
- Code: die vorhandenen Upgrade-Läufe, `ProcessKernel.kt`, `BrokerMessageIntake.kt`, `JdbcOutboxWriteAccess.kt`

**Nicht gefahren.** Dieses Review liest allein. Aussagen über rote oder grüne Mutationen sind am Code hergeleitet, nicht
durch einen Lauf belegt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | **Der Plan sagt nicht, woran ein offenes `ObjectChanged.v2` zu erkennen ist, und die naheliegenden Spalten taugen dafür nicht.** Kein Produktcode ruft heute `markHandled` oder `markSent`; ohne Broker sind deshalb `handled_at` und `sent_at` an jeder Zeile leer. Mit Broker belegt `sent_at` allein den Versand. Den Fall „gesendet, aber bei einem Verbraucher offen“ gibt es ohne Broker nicht: `sentAt` entsteht dort erst, wenn alle Verbraucher angenommen haben. Lesbar ist die Verarbeitung an `blf_expected_event`: `ProcessEvents.accept` schreibt je Ereignis eine Zeile, heute im Commit, mit `slice-735` in `EVENT_PROCESSING`, mit Broker beim Empfang. **Fehlerszenario:** Prüft der Lauf die beiden Spalten, bricht er an jedem heutigen Bestand mit einer Objektänderung ab. Prüft er allein `sent_at`, übernimmt er mit Broker einen Bestand, dessen Ereignis später noch eine Instanz anlegt. | SPEC-256 Nr. 9 f), SPEC-462 Nr. 6 c), SPEC-492 Nr. 3 | Plan §3, B5; §4, zweite Rückführung | ja — `make integration-test-blf-persistence-postgresql` | Zustand ohne benanntes Merkmal |
| F-2 | HIGH | **Das Target hat keinen Gegenstand.** Kein Typ der Referenzanwendung führt ein stabiles Attribut; solche Typen stehen allein in Tests. Der Plan nennt keine Eingabe, aus der der Lauf die Typen eines Anwenders kennt. **Fehlerszenario:** Der Lauf leitet aus den Profilen der Referenzanwendung ab, findet keine Tabelle `pfv_`, endet mit Erfolg und lässt den Bestand des Anwenders ohne Formen. | SPEC-256 Nr. 9 f), [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) | Plan §2, Übernahme; §3, erste Zeile; `Referenzschema.kt` · `standCauseProfile` | ja — Suche nach `DETERMINISTIC` in den Hauptquellen | Lauf ohne Eingabe |
| F-3 | MEDIUM | **Die Mutation „Prüfung nach der Einrichtung“ in B4 bleibt grün.** Tabelle und Prüfung liegen in einer Transaktion; bricht die Prüfung danach ab, rollt PostgreSQL auch das DDL zurück. **Fehlerszenario:** B4 gilt als belegt, obwohl die genannte Mutation nichts zeigt. | Skill, Mutation je Zelle | Plan §3, B4 | ja — Integrationslauf mit der Mutation | Mutation ohne Wirkung auf das Orakel |
| F-4 | MEDIUM | **Der Schutz zwischen Prüfung und Übernahme ist offen gelassen** („Sperre oder angehaltene Anwendung“) und hat keine Zelle. **Fehlerszenario:** Eine laufende Anwendung legt nach der Prüfung eine Instanz an oder ändert ein Objekt; beides ist nach dem Commit nicht erkennbar. Das Muster sperrt alle Ausgangstabellen mit `ACCESS EXCLUSIVE`, bevor es prüft. | SPEC-256 Nr. 9 f), `PostgresStandCauseUpgrade.kt` · `prepare` | Plan §6, erster Punkt | ja — Integrationsfall mit zweiter Verbindung | Schutz ohne Festlegung |
| F-5 | LOW | B3 kennt keinen Klartext in der Historie. Er entsteht, wenn ein Release ein Attribut von `NONE` auf `DETERMINISTIC` stellt; das Framework ändert solche Werte nicht. Ungefiltert läge er danach auch in `pfv_`. | SPEC-241 Nr. 1, SPEC-237 Nr. 3 | Plan §3, B3 | ja — Integrationslauf | Wertklasse ohne Zelle |
| F-6 | LOW | B6 „zweiter Lauf ändert nichts“ sagt nicht, woran der Lauf das erkennt. Füllt er nach, stellt er nach einer Schlüsselvernichtung die Formen wieder her, die `PURGE_KEY_FORMS` entfernt hat. | SPEC-240 Nr. 3 | Plan §3, B6 | ja — Integrationslauf | Wiederholung ohne Merkmal |
| F-7 | LOW | Das genannte Muster `ObjectVersionProvenanceUpgrade.kt` passt nicht: Es lässt allein `AddColumn` zu. Eine neue Tabelle mit Fremdschlüssel und Index folgt `StandCauseUpgradePlan.kt`. Es fehlen `Referenzschema.kt`, `tools/repo/gradle.sh`, `ToolConnectionTest.kt`, `AdvisoryLockKeys.kt` und `DdlFixtureQuellen.kt`; `harness/README.md` §Sensors steht doppelt. | Plan §3, Dateitabelle | dort | nein — Lesart am Plan | Dateitabelle unvollständig |
| F-8 | LOW | Der Satztabelle fehlen Zeilen zu SPEC-235 Nr. 7 e), SPEC-256 Nr. 9 e) und zum Fehlertext („Art und Zahl, keine Werte“). | Plan §2, Abbruch | Plan §3, Satztabelle | nein — Lesart am Plan | Satztabelle ohne Zeile |

## Wortlaut für den Plan

**F-1, neuer Absatz vor der Matrix:** „**Offenes Ereignis.** Verarbeitung heißt die der Prozesse (`SPEC-492` Nr. 3 a),
`SPEC-462` Nr. 6 c)); nur sie liest frühere Werte. Ein `ObjectChanged.v2` ist abgeschlossen verarbeitet, wenn (a)
`blf_expected_event` seine `event_id` im selben Mandanten führt, (b) `handled_at` gesetzt ist oder (c) `sent_at` plus
`EVENT_CAUSES_RETENTION` erreicht ist, weil der Empfang es dann abweist (`SPEC-402` Nr. 3 c)). Sonst ist es offen. Die
Frist ist Pflichtangabe des Laufs. Ist das Merkmal nach (a) schon abgelaufen und entfernt, bricht der Lauf ab; das ist
die sichere Seite, und die Bedienung sagt es.“ Nach dem Versand ist `type` leer: Eine solche Zeile ohne Merkmal zählt
als offen, weil ihre Art nicht mehr lesbar ist.

**F-1, B5:**

| Klasse | Erwartung | Rote Mutation |
|---|---|---|
| (a) Zeile ohne Merkmal; (b) mit `sent_at` innerhalb der Frist, ohne `blf_expected_event` | Abbruch, Tabelle nicht angelegt | (a) Prüfung fehlt; (b) `sent_at` gilt als verarbeitet |
| (c) `blf_expected_event` vorhanden, `handled_at` und `sent_at` leer; (d) allein `handled_at`; (e) `sent_at` nach Ablauf der Frist; (f) nicht versandtes Ereignis anderer Art ohne Merkmal | kein Abbruch | (c) allein die Spalten der Outbox zählen; (d) allein `blf_expected_event` zählt; (e) Frist nicht gelesen; (f) Art nicht gelesen |

Die zweite Rückführung in §4 entfällt damit. Die Lesart weitet `SPEC-256` nicht; sie steht im Plan, und die
Spezifikation bleibt unverändert.

**F-2, §2 Übernahme:** „Ein Target nimmt die neutrale Schemadatei der Anwendung (Pflichtangabe), bestimmt daraus je
Tabelle `obj_<typeId>` und Spalte `a_<attributeId>` die Namen `pfm_` und `pfv_` (`SPEC-256` Nr. 9), richtet die
fehlenden `pfv_` in einer Transaktion ein und füllt sie. Führt die Datei keine `pfv_`, endet der Lauf mit Fehler.“ Dazu
Zelle B7 (Unit): „Datei ohne `pfv_`; `pfv_` ohne zugehörige `pfm_` oder Spalte“ — „Fehler vor der Verbindung“ — rote
Mutation: „leere Menge gilt als Erfolg“.

**F-3, B4:** Mutation „Prüfung auf `RUNNING` fehlt; jede Instanz bricht ab“.

**F-4, §3:** „Der Lauf nimmt zuerst die Sperre des Upgrades und `ACCESS EXCLUSIVE` auf alle Tabellen des Ausgangs,
danach prüft er.“ Neue Zelle B8 (Integration): „eine zweite Verbindung hat eine Instanz in `RUNNING` geschrieben und
noch nicht festgeschrieben, wenn der Lauf beginnt“ — „der Lauf wartet und bricht nach ihrem Commit ab“ — rote Mutation:
„Prüfung vor der Sperre“. Das Risiko in §6 verweist auf B8.

**F-5, B3** ergänzen: „Klartext einer Version vor der Deklaration“ — „keine Zeile; übernommen werden allein Werte der
Form `D1.<keyId>.<mac>`“. **B2** ergänzen: „auch eine Form gleich der des geltenden Werts; seine Zeilen aus `pfm_`
bleiben“.

**F-6, B6:** „Bestehen die `pfv_` des Ziels, endet der Lauf ohne Prüfung und ohne Wirkung mit ‚bereits eingerichtet‘,
auch wenn seither Formen entfernt wurden“, Mutation „der zweite Lauf füllt nach“.

## Überschneidungen

| Mit | Gemeinsam | Folge |
|---|---|---|
| `slice-735` | keine Hauptdatei. Fachlich `blf_expected_event` und `handled_at` | Die Regel aus F-1 gilt vor und nach `slice-735`. Kein Vorgänger |
| `slice-296` | keine Hauptdatei | keine |
| `slice-280` | `DdlFixtureQuellen.kt` und die aus `referenzschema` abgeleiteten Ausgangsstände, wenn `slice-280` seine Lauftabelle ergänzt | Der Zweite auf `main` erzeugt sie mit `make integration-ddl-schreiben-blf-persistence-postgresql` neu |
| allen | `harness/README.md`, Matrix, `stempel/` | nach dem Merge neu erzeugen |

`Basiskomposition.kt` und `ProcessKernel.kt` berührt dieser Slice nicht. `soll.tsv` führt aus `Referenzschema` allein
`<clinit>` und `getModule`; sie ändert sich nur, wenn der Slice dort ein Feld ergänzt, und wird dann nach dem Merge neu
erzeugt. Paralleler Bau ist vertretbar. Er geht auf `main`, sobald er fertig ist, möglichst vor `slice-280`.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Startbedingung | geprüft, erfüllt: `slice-630` liegt in `done/` |
| Schon gebaut | geprüft: Ableitung, Schreiben, Löschen und Entfernen für `pfv_` bestehen; eine Übernahme des Bestands gibt es nicht |
| Zustände einer Instanz | geprüft, ohne Befund: `RUNNING`, `COMPLETED`, `FAILED`, `ABORTED` ist die ganze Menge; eine wartende Instanz ist `RUNNING` |
| Teststufe | geprüft, ohne Befund: Kataloge, Sperren und Rücklauf gehören in die Integrationseinheit; dazu kommt B7 als Unit |
| Zeilen unter der Form des geltenden Werts | geprüft, ohne Befund: B1 folgt `RegisteredObjectLayout.kt` |
| Vernichtete Schlüssel | geprüft, ohne Befund bei Einrichtung vor dem Start der neuen Version: Deren Abgleich legt den Lauf `PURGE_KEY_FORMS` danach an; F-6 deckt die Wiederholung |
| Größe | geprüft, ohne Befund: zwei Liefer-Punkte |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zustand ohne benanntes Merkmal · Lauf ohne Eingabe · Mutation ohne Wirkung auf das
Orakel · Schutz ohne Festlegung · Wertklasse ohne Zelle · Wiederholung ohne Merkmal · Dateitabelle unvollständig ·
Satztabelle ohne Zeile

## Verdikt

**Start blockiert:** ja, durch F-1 bis F-4. Alle vier sind Korrekturen am Plan mit fertigem Wortlaut; Ziel und Schnitt
bleiben. F-5 bis F-8 blockieren nicht. Danach genügt eine Nachschau auf diese vier Punkte.

**Übergabe:** Die Findings gehen an den Planner. Der Report ersetzt keine Verifikation.


---

## Nachschau — 2026-12-24

**Gegenstand:** Plan von `slice-632`, Commit `4c7a49757`, Diff gegen `df4150482`.
**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6

**Gefahren** ist allein eine Probe des gepinnten d-migrate 1.18.0 an einer vorhandenen Schemadatei der Fixtures. Alles
andere ist am Code und an der Spezifikation gelesen.

### Stand der Befunde

| ID | Stand | Beleg |
|---|---|---|
| F-1 | erledigt | Regel „Offenes Ereignis“ in §3, B5 in zwei Zeilen mit einer Mutation je Klasse |
| F-2 | erledigt | Schemadatei als Pflichtangabe, B7; die Zuordnung weicht zu Recht vom Bericht ab, siehe unten |
| F-3 | erledigt | B4 mit den Mutationen „Prüfung auf `RUNNING` fehlt“ und „jede Instanz bricht ab“ |
| F-4 | erledigt | Reihenfolge der Sperren in §3, B8 |

F-5 bis F-8 sind ebenfalls eingearbeitet.

### Zuordnung der Tabellen

**Der Wortlaut des Berichts zu F-2 war an einer Stelle falsch.** Er wollte die Namen `pfm_` und `pfv_` aus der Spalte
`a_<attributeId>` bilden. Die Spalte steht in Kleinschreibung, die Hexziffern entstehen aus der `attributeId` wie
deklariert (SPEC-256 Nr. 2 und Nr. 9). Der Weg des Planners über die Schlüssel von `state` ist richtig.

| Frage | Ergebnis |
|---|---|
| Zwei `attributeId`, die sich nur in der Schreibung unterscheiden | An einem Typ nicht möglich: Die Registrierung weist sie ab (SPEC-253 Nr. 2), und die Ableitung bricht an der doppelten Spalte ab (`SnapshotSchemaTables.kt` · `objectTable`). Führt die Historie eine ältere Schreibweise, ergibt nur eine der beiden die Hexziffern |
| Verkürzung langer Namen | Es gibt keine: `typeId` und `attributeId` haben höchstens 40 Zeichen, `obj_<typeId>_history` damit höchstens 52. `identifier` weist einen zu langen Namen ab. Die `typeId` ist klein geschrieben und aus dem Fremdschlüssel wörtlich lesbar |
| Gelöschte Historie | Löschen entfernt Objekt, Historie und Formen gemeinsam. Zeilen in `pfm_` ohne Historie des Objekts entstehen so nicht |
| Redigierte Historie | Kein Hauptcode ändert `state`; das einzige `UPDATE` an der Historie schreibt `provenance`. Der geltende Wert steht auch in der Historie |
| Abbruch ohne Treffer | Richtig: Zeilen in `pfm_` ohne passenden Schlüssel sind ein widersprüchlicher Bestand. Ist `pfm_` leer und passt kein Schlüssel, gibt es nichts zu übernehmen |
| DDL je `pfv_` getrennt | Baubar: `schema migrate` zwischen der Datei ohne und mit einer `pfv_` liefert genau diese Tabelle mit Fremdschlüssel und Index |

B1 mit Großbuchstaben, B7 und B9 passen dazu; ihre Mutationen treffen. In B1 führt die Bildung aus dem Spaltennamen zum
Abbruch, in B9 fehlt sonst der Bestand ohne Meldung.

### Neue Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | **Der Plan regelt nicht, was gilt, wenn `pfm_` in der Datei steht, in der Datenbank aber fehlt**, und er nennt die Reihenfolge zur übrigen Migration nicht. **Fehlerszenario:** Eine neue Version führt ein weiteres stabiles Attribut ein. Der Lauf scheitert an dessen fehlender `pfm_`. Der Betreiber fährt deshalb zuerst die übrige Migration; sie legt alle `pfv_` leer an, auch die des alten Attributs. Danach meldet der Lauf „bereits eingerichtet“, und die früheren Formen fehlen ohne Meldung. | SPEC-256 Nr. 9 f) | Plan §3, „Zuordnung“ und „DDL“, B6, B9 | ja — `make integration-test-blf-persistence-postgresql` | Reihenfolge ohne Festlegung |
| N-2 | LOW | Dass die Zuordnung die Schreibung beachtet, wenn die Historie zwei Schreibweisen führt, hat keine Zelle. | SPEC-256 Nr. 9 | Plan §3, B1 | ja — Integrationslauf | Wertklasse ohne Zelle |

**Wortlaut zu N-1, §3 nach „DDL“:** „**Reihenfolge.** Der Lauf steht vor jeder anderen Migration, die `pfv_` anlegt; die
Bedienung sagt es zuerst. Fehlt zu einer `pfv_` der Datei die `pfm_` oder die Tabelle `obj_` in der Datenbank, legt der
Lauf diese `pfv_` nicht an, sondern nennt sie als Aufgabe der übrigen Migration. Führt die Historie für ein solches
Attribut dennoch Werte der Form `D1.<keyId>.<mac>`, bricht er ab. Fehlt danach keine andere `pfv_`, endet er ohne
Wirkung.“

**Wortlaut zu N-1, neue Zelle B10** (Integration), dazu in der Satztabelle B10 bei `SPEC-256` Nr. 9 f) Satz 1:

| Klasse | Erwartung | Rote Mutation |
|---|---|---|
| (a) zwei stabile Attribute in der Datei, `pfm_` nur für eines vorhanden; (b) wie (a), aber die Historie führt Formen des anderen | (a) die `pfv_` des vorhandenen entsteht und ist gefüllt, die andere fehlt und ist genannt; (b) Abbruch ohne Wirkung | (a) fehlende `pfm_` bricht ab; oder die leere `pfv_` wird angelegt; (b) Historie nicht gelesen |

**Wortlaut zu N-2, B1 ergänzen:** „eine frühere Version führt das Attribut zusätzlich in anderer Schreibung“ — „dieser
Schlüssel zählt nicht“ — Mutation „Vergleich ohne Unterschied der Schreibung“.

### Verdikt der Nachschau

**Start blockiert:** nein. F-1 bis F-4 sind erledigt, die Abweichungen des Planners sind richtig und eindeutig. N-1 geht
als fertiger Wortlaut vor dem ersten Code in den Plan; N-2 blockiert nicht. Eine weitere Nachschau ist nicht nötig.
