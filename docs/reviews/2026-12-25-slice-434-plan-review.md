# Review-Report: slice-434 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-434 (Speicherantworten und Sperren der Objektpfade der Engine), Commit `574a861b2`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-300 Nr. 5 und Nr. 6, SPEC-387 Nr. 7, SPEC-388 Nr. 1, SPEC-401 Nr. 3 e), SPEC-440 Nr. 5 d), SPEC-441 Nr. 1 a),
  Nr. 2 e), Nr. 4 und Nr. 6 d), `PERS-CT-12`, `PERS-CT-25`, SPEC-461 Nr. 6
- `AGENTS.md` §3, wave-004-kern; Pläne zu slice-446, slice-448, slice-558, slice-561, slice-568, slice-569, slice-747
- Zweige slice-280, slice-296, slice-742 (geänderte Dateien gegen die gemeinsame Basis)
- Code in `blf-engine`: `ObjectComponent.kt`, `EngineObjectWriter.kt`, `ObjectRelationWriter.kt`, `ObjectListings.kt`,
  `ObjectMutationRights.kt`, `MutationReadView.kt`, `RelationExpressionReads.kt`, `ReverseRelationReads.kt`,
  `ObjectValidations.kt`, `ObjectDeletionCleanup.kt`, `RecalculationBlockNotes.kt`, `RecalculationScheduler.kt`,
  `ArchivedObjectDeletion.kt`, `ObjectTransactions.kt`; dazu `ModelRightsChangeGuard.kt`, `ModelPath.kt`,
  `RecalculationStoreContract.kt`, `RecalculationStoreBlockCases.kt`, `ContractViolationTest.kt`

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation; Aussagen dazu folgen aus dem gelesenen Code.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Eine Reaktion fehlt in der Spezifikation: Eine eigene Beziehung zeigt auf ein Ziel, für das der Speicher eine fremde Zeile oder keine liefert. „Als gäbe es sie nicht“ lässt offen, ob der Pfad dort ohne Ziel endet oder die Antwort vertragswidrig ist. Heute ist beides `EVALUATION_ERROR`. Der Plan verlangt „nicht gefolgt, nicht gelesen“, nennt aber kein Ergebnis. | SPEC-300 Nr. 5; SPEC-441 Nr. 1 a); SPEC-461 Nr. 6 | Plan §1, Tabelle Nr. 17; `RelationExpressionReads.kt` · `readTarget` | nein — Entscheidung | Reaktion ohne Festlegung |
| F-2 | MEDIUM | Zustandsmatrix und Satztabelle fehlen; §3 verschiebt sie auf später. Damit fehlen die zwei Fälle, die ein naheliegender Bau verfehlt: Wird eine fremde Zeile aus einer vollen Seite entfernt, ist die Seite kürzer als `limit`, und fast jede Schleife der Engine hält das für das Ende. Und fremde Zeilen dürfen nicht gegen `max` zählen. | wave-004-kern §4; SPEC-300 Nr. 5; SPEC-441 Nr. 4 a) (2) | Plan §3; `ObjectListings.kt` · `visiblePage`; `ObjectRelationWriter.kt` · `all`; `RelationExpressionReads.kt` · `edges` | nein — Review | Matrix fehlt |
| F-3 | MEDIUM | Zu Nr. 17 sind drei Erwartungen in `blf-engine` nicht baubar. Eine Seite von Objekten liefert `ObjectEntry { id, version }` ohne Mandant; dort ist eine fremde Zeile nicht erkennbar. `restrictedToReadable` und `POLICY_QUERY_SCAN_SIZE` gehören zu Ports, die noch keine Umsetzung haben. Und die Lesesicht der Policy-Entscheidung liest `ModelPath` in `blf-policy` ohne Prüfung des Mandanten; slice-558 führt sie bei slice-434, dessen Dateitabelle das Modul nicht nennt. | SPEC-300 Nr. 5 (Grenze); SPEC-387 Nr. 7 | Plan §1, Tabelle Nr. 17, und §3; `Persistence.kt` · `ObjectEntry`; `ModelPath.kt` | ja — Suche im Hauptquelltext | Erwartung ohne Gegenstand |
| F-4 | MEDIUM | Die Stellen von Nr. 17 sind unvollständig. Weitere Leser in `blf-engine` prüfen den Mandanten nicht oder werfen `ScopeViolation`: `find` und Seiten in `ObjectRelationWriter`, `getRelation` und `listRelations`, `ValidationReads`, `MutationReadView.untouched`, `EngineObjectWriter.open`, `ObjectComponent.get`, die Prozessbefehle, `ObjectDeletionCleanup` und `ArchivedObjectDeletion`. Das Delta in `ObjectMutationRights` ist dagegen keine Leseantwort: Es darf die fremde Zeile nie erreichen, und die Prüfung dort bleibt. | SPEC-300 Nr. 5; SPEC-388 Nr. 1 | Plan §1, Liste Nr. 17, §2 zweiter Punkt, §3 | ja — Fälle unten | Fundstellen unvollständig |
| F-5 | MEDIUM | Der Tag `PERS-CT-25` an `blocksCompareAndSet` wäre falsch: Der Vertrag führt den Fall unter `PERS-CT-12`, und `ContractViolationTest` erwartet den Defekt `BLOCK_REMOVE_STALE_ACCEPTED` allein dort. Unter `PERS-CT-25` läuft kein `removeBlock`. Ein KDoc, das es behauptet, ändert den Vertragsbericht nicht. | `AGENTS.md` §3.7; SPEC-441 Nr. 9 | Plan §2, zweiter Punkt; `RecalculationStoreContract.kt` · `pendingWork`, `keysAndPutBlock` | ja — `make contract-test` | Tag behauptet mehr als der Fall |
| F-6 | LOW | Der Plan trennt Gebautes nicht von Offenem. Nr. 4 ist im Hauptcode gebaut: Jedes `false` endet mit `CONFLICT`. Nr. 7 ebenso: `update` und `delete` lesen mit `forUpdate`, mit Relationen in der Sperrreihenfolge. Es fehlen dort nur Fälle. Die Zeilennummern in Nr. 17 sind veraltet. | Maintainability | Plan §1 und §3; `RecalculationBlockNotes.kt`, `RecalculationScheduler.kt`, `EngineObjectWriter.kt` · `open`, `ObjectRelationWriter.kt` | ja — Suche im Quelltext | Ist-Angabe veraltet |
| F-7 | LOW | Der Start ist heute nicht erfüllt, und eine Berührung fehlt. slice-296 ändert `ProcessStepEvaluation.kt` im Hauptquelltext von `blf-engine`. slice-561 ändert `ObjectProcessObjectCommands.kt`, `ObjectProcessRelationCommands.kt` und `ObjectValidations.kt`, die auch dieser Slice braucht; weder Plan noch Welle ordnen beide. | wave-004-kern, Reihenfolge der Objektpfade | Plan §4 | ja — Vergleich der Zweige | Berührung nicht genannt |
| F-8 | LOW | Der Dateiname sagt „in der Spezifikation festlegen“, und die Zeile **Welle** sagt „der Slice ändert Spezifikation“. §1 schließt genau das aus. Die Überschrift stimmt. | `AGENTS.md` §3.7 | Dateiname; Plan, Zeile **Welle** | nein — Review | Titel passt nicht zum Inhalt |

## Wortlaut

**F-1, Satz für `SPEC-300` Nr. 5, nach „Nach Kennung gelesen ergibt sie die Antwort für eine nicht vorhandene Kennung
nach Nr. 6.“ (Vorschlag, der Architect entscheidet):**

> Liefert der Speicher zum Ziel oder zur Quelle einer eigenen Relation eine solche Zeile, gilt auch die Relation beim
> Lesen als nicht vorhanden: Ein Pfad endet dort ohne Ziel, und die übrigen Relationen zählen weiter. Liefert er dazu
> keine Zeile, ist das eine vertragswidrige Antwort (SPEC-441 Nr. 1 a)).

**F-3, in der Tabelle §1 die Erwartung zu Nr. 17 ersetzen:**

> fremde Zeile wird beim Lesen verworfen, bevor etwas aus ihr entsteht: nicht gefolgt, nicht gelesen, kein Guard; nach
> Kennung `OBJECT_NOT_FOUND` bzw. `RELATION_INVALID` wie für eine unbenutzte Kennung; in einer Seite von Relationen
> kein Treffer, zählt nicht gegen `limit` oder `max`, nennt keinen Cursor, und die Seite liest hinter ihr weiter;
> Logeintrag ohne Werte und Kennungen. Erkennbar ist sie allein, wo die Antwort einen Mandanten trägt: an Objekten,
> Versionen, Relationen und der Lesesicht, nicht an `ObjectEntry`

**F-3, §1 „Ausdrücklich NICHT“ ergänzen:**

> - `restrictedToReadable`, `POLICY_QUERY_SCAN_SIZE` und Prüfwerte (`SPEC-300` Nr. 5, `SPEC-387` Nr. 7) — die Slices,
>   die diese Ports bauen; heute hat keiner eine Umsetzung.
> - Die Lesesicht im Entscheidungsweg der Policy (`ModelPath` und `ModelEvaluation` in `blf-policy`) — ein eigener
>   Slice in `wave-004-kern`, nach diesem; dieser Slice filtert die Lesesicht allein in `MutationReadView`.
> - Aufträge, Vermerke und offene Urheber eines anderen Mandanten aus `RecalculationStore` — derselbe Folge-Slice; sie
>   sind keine Objektpfade.

**F-4, §3, Zeile `blf/core/blf-engine/src/main/` ersetzen:**

> Nr. 17: Eine Stelle verwirft fremde Zeilen für alle Leser der Objektpfade, vor `ObjectStoreReads` und `RelationStore`.
> Eine Seite füllt sie bis `limit` nach oder endet, wenn der Speicher endet. Sie steht vor `ObjectComponent.get`,
> `EngineObjectWriter.open`, `ObjectRelationWriter`, `ObjectListings`, den beiden Prozessbefehlen, `ValidationReads`,
> `RelationExpressionReads`, `ReverseRelationReads`, `ObjectDeletionCleanup` und `ArchivedObjectDeletion`.
> `MutationReadView` verwirft ebenso, was die Lesesicht liefert. Unverändert bleiben die Prüfungen auf einen fremden
> Mandanten im Delta (`ObjectMutationRights`, Konstruktor von `MutationReadView`): Dorthin gelangt keine Zeile mehr, ein
> Verstoß ist ein Programmfehler.
> Nr. 3: Seiten über `limit`, außer der Ordnung oder mit doppelter Kennung sowie andere Art, Quelle, Kennung oder
> anderer Typ als verlangt enden an derselben Stelle mit `PERSISTENCE_UNAVAILABLE`, in der Lesesicht der Prüfung auf
> Vorteile mit `POLICY_UNAVAILABLE`.
> Nr. 5: `EngineObjectWriter`, `ObjectComponent.deleteObjectRow`, `ObjectRelationWriter` und `ObjectWriteBack`.
> Nr. 4 und Nr. 7: keine Änderung, allein Fälle.

**F-4, §2, im zweiten Punkt den Satz „Zu Nr. 17 legen sich …“ ersetzen:**

> Zu Nr. 17 legt sich `RelationRowsOfForeignTenantTest` auf das Verwerfen fest: kein Fehler, kein Ziel. Der Fall zum
> Delta in `ObjectMutationRightsTest` bleibt ein Programmfehler ohne Aufruf des Guards und verliert den Verweis auf
> diesen Slice. In `ObjectDeletionCleanupTest` bleibt `ScopeViolation` bei fremder Transaktion und fremdem Objekt; die
> letzte Teilprüfung mit einer fremden Version aus dem Speicher folgt Zelle R7.

**F-5, §2, im zweiten Punkt den Satz „Zu Nr. 4 trägt der Testkit-Fall …“ ersetzen:**

> Zu Nr. 4 bekommt `PERS-CT-25` in `RecalculationStoreContract.keysAndPutBlock` einen eigenen Fall in
> `RecalculationStoreBlockCases`: `removeBlock` mit veralteter und mit passender `version` und ohne Vermerk.
> `ContractViolationTest` erwartet `BLOCK_REMOVE_STALE_ACCEPTED` danach unter `PERS-CT-12` und `PERS-CT-25`.
> `blocksCompareAndSet` bleibt unter `PERS-CT-12`.

In der Dateitabelle kommen `RecalculationStoreContract.kt` und `ContractViolationTest.kt` in `blf-testing` hinzu. Der
Vertragslauf gegen PostgreSQL ändert sich mit; die Closure fährt `make integration-test`.

**F-2, §3, Matrix einfügen (Stufe überall Unit in `blf-engine`, außer R3):**

| Zelle | Lage | Erwartung | Rote Mutation |
|---|---|---|---|
| A1 | Nr. 3: Speicher liefert eine Seite mit a) mehr als `limit` Zeilen, b) falscher Ordnung, c) einer Kennung zweimal; je beim Pfad vorwärts, rückwärts, `listRelations` und beim Löschen | `PERSISTENCE_UNAVAILABLE`, nichts geschrieben | je Prüfung entfällt; `EVALUATION_ERROR` bleibt |
| A2 | Nr. 3: `find` liefert ein Objekt anderen Typs bzw. anderer Kennung | `PERSISTENCE_UNAVAILABLE` | Prüfung entfällt |
| A3 | Nr. 3: Lesesicht der Prüfung auf Vorteile liefert eine Seite wie in A1 | `POLICY_UNAVAILABLE`, auditiert, nichts geschrieben | Seite wird verwendet |
| A4 | Nr. 3: Auswertung liest einen von zwei Pfaden; der andere hätte eine vertragswidrige Seite | der Befehl gelingt; gelesen `PERSISTENCE_UNAVAILABLE` | Fehler wirkt ohne Lesen |
| V1 | Nr. 4: `putBlock` bzw. `removeBlock` liefert einmal `false`, danach `true`; je beim Zurückschreiben und beim Löschen des Objekts | zweiter Versuch gelingt, der erste schrieb nichts | `false` übergangen |
| V2 | Nr. 4: immer `false` beim Löschen | `PERSISTENCE_UNAVAILABLE` nach der Höchstzahl der Versuche | `false` übergangen |
| S1 | Nr. 5: je Operation (`insert`, `update`, `delete` am Objekt; `insert`, `delete` an der Relation) jeder der drei Codes, am Objektport | der eigene Code allein nach `SPEC-441` Nr. 4 c), sonst `PERSISTENCE_UNAVAILABLE`; nichts geschrieben | fremder Code weitergereicht; eigener Code als Ausfall |
| S2 | Nr. 5: dieselben Paare an einem Objekt- und einem Relationsbefehl eines Prozesses | eigener Code als `CommandRejected`, sonst `PERSISTENCE_UNAVAILABLE`, keine Abweisung | wie S1 |
| L1 | Nr. 7: `update` ohne Relationen, mit zwei Relationen, deren Ziele vor und hinter dem Objekt stehen; `delete` ebenso | Objekt mit `forUpdate`, Folge nach `typeId` und Kennung, vor der Prüfung der Version | `forUpdate` falsch; Objekt vor allen Zielen gesperrt |
| R1 | Nr. 17: Speicher liefert zur Kennung ein fremdes Objekt: `get`, `update`, `delete`, `UPDATE_OBJECT`, Quelle eines Relationsbefehls | `OBJECT_NOT_FOUND`, kein Guard, kein Wächter | Zeile nicht verworfen |
| R2 | Nr. 17: `getRelation` und zu entfernende Relation fremd; Ziel einer neuen Relation fremd | wie eine unbenutzte Kennung | Zeile nicht verworfen |
| R3 | Nr. 17: `listRelations` mit `limit` 2 und den Zeilen eigen, fremd, eigen, eigen; dieselbe Liste ohne die fremde | Einträge und `nextCursor` gleich | gekürzte Seite gilt als Ende; Cursor nennt die fremde Zeile |
| R4 | Nr. 17: volle erste Seite allein aus fremden Relationen, danach eine eigene; je Pfad vorwärts, rückwärts, Validierung, Löschen und Lesesicht | die eigene wird gelesen | gekürzte Seite gilt als Ende |
| R5 | Nr. 17: `max` 1, eine eigene und eine fremde Relation derselben Quelle; je beim Pfad und beim Anlegen | der Pfad liest die eigene; ohne eigene gelingt das Anlegen | fremde zählt gegen `max` |
| R6 | Nr. 17: eigene Relation auf ein a) fremdes, b) fehlendes Ziel, daneben eine gültige | nach der Festlegung zu F-1: a) nur das gültige Ziel, b) `PERSISTENCE_UNAVAILABLE` | a) `EVALUATION_ERROR`; b) übergangen |
| R7 | Nr. 17: fremde Version beim Löschen eines Objekts mit Tresorverweis | ihr Token wird nicht freigegeben, das Löschen gelingt | Token freigegeben; `ScopeViolation` |
| R8 | Nr. 17: Log zu R1 und R4 | ein Eintrag je Verstoß, ohne Kennung, Wert und Mandant; die Antwort nennt ihn nicht | Eintrag fehlt; Kennung im Text |

R3 läuft gegen den Objektport mit einem Speicher-Double, das die fremde Zeile einstreut. Vor dem Bau prüft der
Implementer den Bestand zu V1 (`RecalculationRightCheckTest`, bisher allein `putBlock`) und S1
(`ObjectMutationCommandRightsTest`, `ObjectProcessRelationCommandsTest`, `ObjectRelationUniquenessTest`);
ein Fall, der die Zelle schon trägt, bekommt nur den Tag.

**Satztabelle:**

| Satz | Zellen |
|---|---|
| `SPEC-441` Nr. 1 a) | A1 bis A4 |
| `SPEC-441` Nr. 6 d), `PERS-CT-25` | V1, V2 und der Vertragsfall |
| `SPEC-441` Nr. 4 c), `SPEC-401` Nr. 3 e) | S1, S2 |
| `SPEC-440` Nr. 5 d) | L1 |
| `SPEC-300` Nr. 5 und Nr. 6 | R1 bis R8 |
| `SPEC-441` Nr. 4 a) (2) | R3, R4 für Relationen; `page` und `pageByValue`: Ausnahme, ohne Mandant in der Antwort |
| `SPEC-387` Nr. 7 | Ausnahme: Port ohne Umsetzung |

**F-7, §4, Start ergänzen:**

> slice-296 liegt in `done/`: Er ändert `ProcessStepEvaluation.kt`. Dieser Slice und slice-561 laufen nicht
> nebeneinander; wer zuerst beginnt, geht zuerst nach `main`. Die Festlegung zu `SPEC-300` Nr. 5 (Relation auf eine
> fremde oder fehlende Zeile) steht auf `main`.

In wave-004-kern an der Zeile „Objektpfade der Engine“ ergänzen: „slice-434 und slice-561 nacheinander, weil beide die
Prozessbefehle und die Validierungen der Engine ändern“.

**F-6 und F-8:** Die Zeile **Welle** endet nach dem Link auf die Welle mit „der Slice baut, was `SPEC-300`, `SPEC-440`
und `SPEC-441` an den fünf Stellen festlegen.“ In Nr. 17 der Liste die Zeilennummern durch die Namen der Funktionen
ersetzen (`check`, `readTarget`, `addSources`). Datei mit einem reinen `git mv` umbenennen in
`slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md`; die Verweise folgen im nächsten Commit.

## Antworten zu den Fragen des Auftrags

- **Festlegungen in der Spezifikation:** Nr. 3, 4, 5, 7 und 17 stehen, mit dem Wortlaut der Tabelle. Offen ist allein
  der Randfall aus F-1.
- **Schon gebaut:** Nr. 4 und Nr. 7 im Hauptcode, bei Nr. 5 die eigenen Codes. Offen sind Nr. 3, der falsche Code an
  einer Operation (Nr. 5) und Nr. 17.
- **Größe:** nach F-3 in einem Lauf tragbar. Wird die gemeinsame Stelle aus F-4 zu groß, geht Nr. 17 allein in einen
  eigenen Slice; Nr. 3, 4, 5 und 7 bleiben zusammen.
- **slice-280, slice-742:** keine Berührung im Hauptquelltext. slice-280 schreibt nur Stempel derselben Test-Einheiten.
- **slice-446:** liest `blf-engine` nur. **slice-448:** ändert die Vertragsfälle zu `PERS-CT-12`; nicht nebeneinander.
- **slice-568, slice-569:** Reihenfolge stimmt. slice-569 Nr. 10 baut darauf auf, dass ein Pfadfehler seinen Code
  behält; A4 hält das.
- **slice-747, neue Texte zu `SPEC-366`, `SPEC-402` und `SPEC-123`:** keine Berührung mit den fünf Stellen.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Vertragswidrige Lesesicht bei der Prüfung auf Vorteile | `ModelRightsChangeGuard` bildet jede andere Ausnahme schon auf `POLICY_UNAVAILABLE` ab; A3 belegt es |
| Codes von `RelationStore.insert` | beide Codes werden übersetzt, am Port und im Prozessbefehl |
| Wiederholung bei `CONFLICT` | Objektport und Neuberechnung wiederholen; am Port endet sie mit `PERSISTENCE_UNAVAILABLE` |
| Dateien und Testklassen des Plans | alle vorhanden |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen:** Reaktion ohne Festlegung (1) · Matrix fehlt (1) · Erwartung ohne Gegenstand (1) · Fundstellen
unvollständig (1) · Tag behauptet mehr als der Fall (1) · Ist-Angabe veraltet (1) · Berührung nicht genannt (1) ·
Titel passt nicht zum Inhalt (1)

## Verdikt

**So nicht baubar.** Baubar, sobald F-1 festgelegt ist, F-2 bis F-5 eingearbeitet sind und slice-296 in `done/` liegt.

**Übergabe:** Der Architect entscheidet F-1. Der Planner arbeitet den Wortlaut ein und legt den Folge-Slice zu F-3 an.

## Nachschau — 2026-12-25

**Gegenstand:** Plan zu slice-434, Commit `675f42526`, gegen `SPEC-441` Nr. 1 b), `SPEC-300` Nr. 5, `SPEC-461` Nr. 6 und
den Code. Kein Test und keine Mutation gefahren.

**Befunde des Planreviews:** F-1 ist durch `SPEC-441` Nr. 1 b) entschieden, F-2 bis F-8 sind eingearbeitet.

**Zellen und Tabellen:** A4 und R4 bis R10 passen zum Text der Spezifikation. R10 trifft den Bestand: Die Vorschau
endet bei einem fehlenden Objekt schon mit `MissingInput`. Die Dateitabelle reicht; alle betroffenen Dateien liegen in
den genannten Verzeichnissen.

**Neue Befunde, alle LOW, sie blockieren nicht:**

| ID | Befund | Pfad |
|---|---|---|
| N-1 | Die Neuberechnung hält Pfadfehler als `ErrorCode` fest. `TransactionFailed` hat keinen; ohne Anpassung ginge der Konflikt eines nicht gelesenen Pfads verloren oder würde zu einem Code. Außerdem sieht dort kein Aufrufer `PERSISTENCE_UNAVAILABLE`; R6 nennt für diesen Weg kein Ergebnis. | `RecalculationPreparation.kt` · `calculate`; `ObjectWriteBack.kt` |
| N-2 | Fängt der Bau in `RelationExpressionReads` jede Ausnahme, hält er auch das Signal der Vorschau für ein fehlendes Objekt fest. Die Prüfung auf ausstehende Werte übergeht einen festgehaltenen Fehler, und R10 verfehlt `MissingInput`. | `RelationExpressionReads.kt` · `resolveOne`; `RuleGraphCalculationPreview.kt` · `pendingInputs` |
| N-3 | Der Satz zu `getRelation` und `listRelations` mit fehlendem Ende hat keine Zeile in der Satztabelle. | Plan §3 |

**Wortlaut N-1 und N-2**, in der Zeile `blf/core/blf-engine/src/main/` nach „… (`SPEC-461` Nr. 6).“:

> Festgehalten werden dort allein `BlfException` und `TransactionFailed`; jede andere Ausnahme, auch das Signal der
> Vorschau für ein fehlendes Objekt, geht sofort weiter. `RecalculationPreparation` und `ObjectWriteBack` tragen den
> Fehler eines Pfads als Ausnahme statt als `ErrorCode`, damit `CONFLICT` wiederholt wird.

**Wortlaut N-1**, Zelle R6: Lage um „und einer Neuberechnung“ ergänzen, Erwartung um:

> bei der Neuberechnung nach den Versuchen ein gescheiterter Versuch des Auftrags, der Wert bleibt unverändert

**Wortlaut N-3**, Satztabelle:

| Satz | Zellen |
|---|---|
| `SPEC-441` Nr. 1 b), `getRelation` und `listRelations` mit fehlendem Ende | Ausnahme: `SPEC-440` Nr. 4 c) gilt unverändert, die Lesbarkeit entscheidet der Autorisierungsschritt |

**Verdikt:** Baubar, auch neben slice-296.
