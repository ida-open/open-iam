# Review-Report: ADR-0189, nicht geführte Objekte nennen und entfernen — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0189](../plan/adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md) in `b77a4282f` auf dem
Zweig `plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Stands. Der Vertragsfall des
Connectors heißt hier schon `PTC-CT-20` (vorher `PTC-CT-18`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) zum Löschumfang,
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
- SPEC-674 Nr. 4 c); SPEC-675 Nr. 2, 4 bis 7; SPEC-676 Nr. 1; SPEC-677; SPEC-678; SPEC-679; SPEC-682
- [ADR-0181](../plan/adr/0181-zurueckhalten-bei-der-initialisierung.md),
  [ADR-0185](../plan/adr/0185-pruefwert-nach-dem-restore.md),
  [ADR-0186](../plan/adr/0186-schutz-der-teile-beim-schreiben.md)
- `AGENTS.md`

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Teil B kann ein fremdes Objekt löschen: eine Kopie. Ablauf: Jemand exportiert ein von uns angelegtes Objekt, ändert den Namen und legt es neu an; das Merkmal steht in den Metadaten und wandert mit. Es weist „diese Bindung“ aus, also ist die Kopie `OWN`. Die Person liest „nachweislich eigenes“ und gibt frei. Der Auftrag liest dasselbe Merkmal erneut und löscht. Das Lastenheft verlangt eigene Merkmale **und** eine passende stabile Kennung. Ohne lokalen Beleg prüft im Entwurf niemand die Kennung. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c), SPEC-675 Nr. 4 a) | ADR · „wahr allein bei einem Merkmal, das diese Bindung“ | ja, `PTC-CT-20` erweitert | Merkmal ohne Bezug zum Objekt |
| F-2 | HIGH | Der Entwurf ändert die Bedeutung des Merkmals auch in `FOUND` und bindet es an die einzelne Bindung. Ablauf: Eine Bindung wird abgelöst, die `bindingId` wechselt, die Objekte im Ziel tragen das Merkmal der Vorgängerin. `PTC-CT-20` verlangt dafür „falsch oder leer“. Trotz lokalem Beleg ist die Ressource dann nach SPEC-675 Nr. 4 a) mehrdeutig, sofern nicht feststeht, dass kein fremdes Merkmal vorliegt. Nach einer Ablösung schreibt dort kein Auftrag mehr, auch kein Entzug. | SPEC-675 Nr. 4 a) und Nr. 7 c) | ADR · „dieselbe Bedeutung wie in `FOUND`“, `PTC-CT-20` | ja, `PTC-CT-20` erweitert | Neue Bedeutung für bestehenden Weg |
| F-3 | HIGH | Der Nachweis gilt nur für den Bestandslauf, nicht für das Löschen. Ablauf: `OWN` und Freigabe unter Connector 1 mit `PTC-CT-20`; der Auftrag wartet. Die neue Fassung bindet Connector 2 ohne diesen Fall. Der Auftrag liest dessen unbelegtes Merkmal und löscht. Auch ein Bestandslauf ohne `PTC-CT-20` hat kein Orakel. | SPEC-678 Nr. 2 | ADR · „behandelt die Bibliothek sie im Bestandslauf als leer“ | ja, `PRV-CT-150` und `PRV-CT-153` erweitert | Nachweis nicht am Schreibaufruf geprüft |
| F-4 | MEDIUM, blockiert | Der Löschweg versagt bei Klassen mit `absenceGrants`, etwa der NetworkPolicy, nach der Open NET gefragt hat. Dort leert der Auftrag zuerst. Ohne `Ownership`-Eintrag gibt es keine `managedFields`, und ein Aufruf auf ein Feld außerhalb davon ist `FIELD_NOT_MANAGED`. Der Zugang wird also weder geleert noch gelöscht. | SPEC-675 Nr. 4 c), SPEC-677 Nr. 1 g) | ADR · „Er genügt allein für das Löschen“ | ja, `PRV-CT-152` erweitert | Voraussetzung eines Teilschritts fehlt |
| F-5 | MEDIUM, blockiert | Die akzeptierte Grenze zum Datenschutz stimmt nicht. Sie sagt, zu einem Eintrag sei „nie ein Bedarf geführt“ gewesen und er ende mit dem nächsten Lauf. Ablauf: Person P wird gelöscht, die Klasse hat `RETAIN`, oder jemand entscheidet `KEEP`. Die Bibliothek vergisst die Ressource, das Objekt bleibt im Ziel. Der nächste Lauf speichert seinen `externalKey` wieder, und jeder weitere ebenso, solange das Objekt besteht. Die Frage an den Operator nennt das nicht. | [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), SPEC-679 Nr. 4 f) | ADR · „Er endet mit dem nächsten Lauf oder der Frist“ | ja, `PRV-CT-151` erweitert | Grenze kleiner beschrieben, als sie ist |
| F-6 | MEDIUM, blockiert | `iam` ist nicht ausgenommen. SPEC-674 Nr. 4 c) erlaubt `INVENTORY` für `iam`, also ist `run` dort möglich. Dann speichert die Bibliothek Kontonamen in der Liste, bis zu 30 Tage. `findings` ist für `iam` `ACCESS_DENIED`, niemand kann sie lesen, und das Löschen einer Identität entfernt sie nicht. Für Berichte der Bestandsaufnahme von `iam` verlangt der Löschumfang genau das. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) | ADR · „`findings` nennt jedes Objekt“ | ja, `PRV-CT-151` erweitert | Fachdomäne `iam` nicht abgegrenzt |
| F-7 | MEDIUM, blockiert nicht | Eine alte Liste bleibt zu lange stehen. Ablauf: Lauf 1 `COMPLETE`, Lauf 2 `INCOMPLETE`, Lauf 3 `COMPLETE`. Mit dem Ende von Lauf 3 entfällt nur „die Liste des vorigen Laufs“, also die von Lauf 2. Lauf 1 bleibt bis zur Frist `AVAILABLE`, mit Personenangaben und veralteten `OWN`. Der Entscheidungsteil sagt zudem „höchstens die Liste des jüngsten beendeten Laufs“; das passt nicht zur Ausnahme. | ADR, Entscheidung A | ADR · „entfällt die Liste des vorigen Laufs“ | ja, `PRV-CT-151` erweitert | Vorgänger statt aller früheren |
| F-8 | MEDIUM, blockiert nicht | Die Begründung aus dem Lastenheft trägt so nicht. Buchstabe b) lässt Verträge und Signaturen unverändert, und „Out-of-Scope“ schließt neue Port-Methoden und geänderte Connector-Verträge aus. Die ADR leitet die neue Methode und das neue Feld aber gerade aus Buchstabe d) ab und sagt zu b) nichts. In der Sache passt es, siehe Antwort 2. | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) b) | ADR · „Beides ist schon zugesagt“ | nein, Review | Quelle trägt die Aussage nicht |
| F-9 | LOW | Zwei Installationen mit demselben Mandanten am selben Ziel, etwa eine aus der Sicherung gestartete Kopie, tragen dasselbe Merkmal. Jede sieht Objekte der anderen als `OWN`. Das Lastenheft macht diese Abgrenzung zur Pflicht des Betreibers; neu ist, dass daraus eine Löschung folgen kann. Die Frage an den Operator sagt dagegen „Fremde Objekte … löscht es nie“. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c) | ADR · „Frage an den Operator“ | nein, Review | Grenze nicht genannt |

## Wortlaut

**F-1 bis F-3, SPEC-678 Nr. 1,** statt „`ownershipMarker` hat in `InventoryItem` dieselbe Bedeutung …“ bis zum Ende des
Absatzes:

> `ownershipMarker` trägt in `InventoryItem` wie in `FOUND` nur die im konkreten Zielvertrag belegte Aussage. Als
> Nachweis für ein Objekt ohne lokalen Eigentumsbeleg (SPEC-675 Nr. 4 d)) und für `OWN` und `NOT_OWN` (SPEC-679 Nr. 1)
> gilt die Angabe allein, wenn `PTC-CT-20` für die freigegebene Umsetzung bestanden ist; sonst gilt sie dort als leer.
> Der Fall verlangt: Wahr ist sie allein bei einem Merkmal, das dieses Objekt unter seiner eigenen Adresse im Ziel als
> von dieser Fachdomäne dieses Mandanten angelegt oder übernommen ausweist. Ein Merkmal, das mit dem Inhalt an eine
> andere Adresse kopiert wurde, genügt nicht. Falsch ist sie, wenn das Objekt nachweislich kein solches trägt, sonst
> leer. Eine Ablösung der Bindung ändert sie nicht.

Das Merkmal unterscheidet damit zwei Bindungen desselben Mandanten und derselben Fachdomäne nicht. Nötig wäre das nur
bei nachweislich geteiltem Bereich. Dafür in SPEC-679 Nr. 1, statt „und bei einer Bindung mit `coordinationRef` jedes,
das nicht `OWN` ist“:

> und bei einer Bindung mit `coordinationRef` jedes; dort entsteht auch kein Befund nach SPEC-675 Nr. 4 d)

In der Entscheidung A und in `PRV-CT-151` entsprechend: Bei geteiltem Bereich nennt die Liste allein die Zahl.

`PTC-CT-20`, Fall:

> `list` und `read` für ein eigenes Objekt; dasselbe nach einer Ablösung der Bindung; eine Kopie des eigenen Objekts
> samt Merkmal unter anderem Namen und in einem anderen Teil; Objekte mit dem Merkmal eines anderen Mandanten und einer
> anderen Fachdomäne; ein fremdes; eines ohne Merkmal

Orakel:

> wahr allein bei den ersten beiden; falsch oder leer bei den übrigen; `list` und `read` widersprechen sich nicht

Rote Mutation: Der Connector vergleicht das Merkmal nicht mit der Adresse des Objekts.

**F-3 und F-4, SPEC-675 Nr. 4 d),** statt „Der Auftrag sendet erst, wenn … `WRITE_LOCKED`.“:

> Der Auftrag sendet jeden Aufruf, auch einen leerenden (SPEC-677 Nr. 1 g)), erst, wenn sein eigener Vorab-Abgleich das
> Objekt nach a) an seinem eigenen Merkmal als eigen erkennt und `PTC-CT-20` für die dann freigegebene Umsetzung
> bestanden ist; sonst gilt Nr. 6 mit `OWNERSHIP_MISSING` bzw. `WRITE_LOCKED`. Beim Leeren gelten alle Felder und
> Mitglieder der Klasse als verwaltet.

In `PRV-CT-150` am Ende:

> Connector ohne `PTC-CT-20`, der wahr meldet: `UNDETERMINED`, `releaseRemoval` ist `OWNERSHIP_MISSING`

In `PRV-CT-152` am Ende:

> Klasse mit `absenceGrants` unter der Restore-Sperre: sofort geleert, `DELETE` erst nach deren Freigabe

In `PRV-CT-153` am Ende:

> Freigabe erteilt, danach neue Fassung mit einer Umsetzung ohne `PTC-CT-20`: kein Aufruf, `OWNERSHIP_MISSING`

Rote Mutationen: Der Nachweis wird allein im Bestandslauf geprüft; der leerende Aufruf verlangt `managedFields`.

**F-5, akzeptierte Grenzen,** statt des dritten Punkts:

> - Die Liste kann Angaben zu einer schon gelöschten Person nennen: wenn das Objekt erst nach der Sicherung entstand,
>   und wenn es nach `RETAIN` oder `KEEP` im Ziel stehen blieb. Die Bibliothek kann es keinem Quellobjekt mehr zuordnen.
>   Ein einzelner Eintrag endet spätestens mit der Frist. Solange das Objekt im Ziel steht, nennt es aber jeder neue
>   Lauf wieder. Bei verwaisten Konten der IAM-Bestandsaufnahme gilt dasselbe ohne Frist.

SPEC-679 Nr. 4 a), nach „sie entfallen nach Nr. 1.“:

> Das gilt auch für ein Objekt, dessen Ressource nach f) entfallen ist und das im Ziel noch steht; ein späterer Lauf
> nennt es wieder.

In `PRV-CT-151` am Ende:

> `RETAIN`, Quellobjekt gelöscht, Ressource entfallen: Vor dem nächsten Lauf keine Angabe, danach der `externalKey`
> allein in der Liste, nach der Frist entfernt

**F-6, SPEC-679 Nr. 1,** am Ende des Entwurfs:

> Für die Fachdomäne `iam` entsteht keine Liste, und der Satz zum Nachweis für `inventory` gilt nicht; ihren Bericht
> regelt SPEC-363.

In `PRV-CT-151`: „Lauf für `iam`: kein Eintrag gespeichert“. Rote Mutation: Die Liste entsteht für jede Fachdomäne.

**F-7, SPEC-679 Nr. 1,** statt „Mit dem Ende eines Laufs … der vorige `COMPLETE` ist.“:

> Endet ein Lauf `COMPLETE`, entfallen alle früheren Listen derselben Bindung; endet er `INCOMPLETE`, entfallen alle
> früheren außer der des letzten Laufs in `COMPLETE`.

In der Entscheidung A: „Je Bindung bestehen höchstens die Liste des letzten vollständigen und die eines späteren
unvollständigen Laufs“. In `PRV-CT-151`: „`COMPLETE`, `INCOMPLETE`, `COMPLETE`: allein die letzte Liste ist
`AVAILABLE`“.

**F-8, „Technik oder Zusage?“,** ergänzen, die Kennungen dort verlinkt:

> Getragen wird das von Buchstabe h) und i) der fachdomänenunabhängigen Provisionierung: Bestandsaufnahme und
> Eigentumsnachweis sind Garantien des Connectors, und die Fachdomäne muss sie nutzen können. Buchstabe b) der
> Situationsklassifikation hält Verträge und Signaturen für die Klassifikation des Vorab-Abgleichs fest. Diese ändert
> sich nicht und braucht das neue Feld nicht; ein Connector darf es leer lassen. `blf-provisioning-api` hat noch keinen
> Signaturstand, den die Ergänzung ändern könnte.

**F-5 und F-9, Frage an den Operator:**

> 1. **Darf die Bestandsaufnahme solche Objekte einzeln nennen, mit der Angabe, ob sie nachweislich eigene sind?**
>    Empfehlung: ja. Die Liste sehen allein Berechtigte der Fachdomäne. Sie kann Namen von Personen enthalten, auch von
>    solchen, deren Daten im System schon gelöscht sind, wenn ihr Zugang im Zielsystem noch steht. Jede Liste wird nach
>    spätestens 30 Tagen gelöscht. Solange der Zugang im Zielsystem steht, erscheint der Name mit jeder neuen
>    Bestandsaufnahme wieder.
> 2. **Darf die Fachdomäne ein nachweislich eigenes Objekt aus dieser Liste zum Löschen freigeben?** Empfehlung: ja. Das
>    setzt ein Ja zu 1 voraus. Vor dem Löschen prüft das System erneut, dass es ein eigenes ist. Fremde Objekte und
>    solche ohne erkennbares Merkmal löscht es nicht. Einen Fall kann es nicht erkennen: Verwalten zwei Installationen
>    denselben Mandanten im selben Zielbereich, etwa eine aus der Sicherung gestartete Kopie, hält jede die Objekte der
>    anderen für eigene. Das muss der Betreiber wie bisher ausschließen.

## Antworten

1. **Kann Teil B Fremdes löschen?** Im Entwurf ja, siehe F-1 und F-3. Mit dem Wortlaut oben gilt:
   - **Kopie:** erkannt, weil das Merkmal zur Adresse des Objekts passen muss.
   - **Ausgetauschtes Objekt gleichen Namens:** ohne eigenes Merkmal nicht gelöscht (`PRV-CT-153`). Hat es jemand unter
     derselben Adresse samt Merkmal neu angelegt, ist es nicht unterscheidbar. Zwischen Lesen und `DELETE` bleibt
     dasselbe kurze Fenster wie bei jedem Löschen der Bibliothek.
   - **Anderer Mandant, andere Fachdomäne:** nicht gelöscht, `PTC-CT-20` prüft es.
   - **Andere Bindung desselben Mandanten:** nur bei geteiltem Bereich möglich, und dort gibt es kein `OWN`.
   - **Andere Installation mit gleichem Mandanten:** nicht erkennbar, siehe F-9.
2. **Trägt das Lastenheft beides unverändert?** Ja. Verlangt sind eine ausdrückliche neue Freigabe und nachgewiesenes
   Eigentum; beides ist da, sobald F-1 behoben ist. Fremde Objekte bleiben unverändert, und der Entfall des Bedarfs
   allein löscht nichts. Das neue Feld passt, wenn die ADR es wie in F-8 begründet.
3. **Datenschutz:** 30 Tage, Lesen nur mit `READ` und das Entfallen beim Restore sind tragbar. Die Grenze ist es auch,
   aber erst, wenn der Operator sie so sieht, wie sie ist (F-5). Für `iam` darf keine Liste entstehen (F-6).
4. **`PARTIAL` endet `INCOMPLETE`:** Das bricht keinen bestehenden Fall und schließt eine Lücke: Bisher konnte ein nur
   teilweise nachgewiesener Bestand als Beleg für Abwesenheit gelten. Mit einem solchen Connector gibt es dann keinen
   vollständigen Lauf, wie ihn SPEC-675 Nr. 3 b) vor einem weiteren Stand nennt; dort bleibt der Nachweis als zweiter
   Weg. Empfohlen für den Vorspann von SPEC-682: „Sagt ein Fall nichts anderes, ist `inventory = COMPLETE`
   nachgewiesen.“
5. **Kleinste Lösung:** ja. Der Weg über den Bedarf `ABSENT` nutzt Freigabe, Sperren und Audit, die es schon gibt.
   - **Zurückhalten je Bindung:** Ein einschränkendes Löschen läuft auch unter dieser Sperre.
   - **Prüfwert nach dem Restore:** Schritt 1 nennt richtig, dass das Warten zuerst enden muss.
   - **Schutz der Teile:** An Klassen in `unguardedClasses` läuft das einschränkende `DELETE` nach erneutem Lesen.
6. **Fälle und Mutationen:** mit dem Fake-Connector ausführbar. Es fehlen allein die Ergänzungen oben.

## Negativbefunde

- Der Kreis aus Freigabe und Eigentumsnachweis besteht wie beschrieben; der Befund durchbricht ihn an der richtigen
  Stelle.
- Kein neuer Fehlercode, keine neue Audit-Aktion; die abschließenden Listen bleiben.
- Ein gleichzeitiger berechtigter Bedarf `PRESENT` führt zum Konflikt und nicht zum Löschen.
- Kein Spec-Text des Entwurfs nennt eine ADR oder einen Slice.

## Verdikt

**Noch nicht vorlagereif.** F-1 bis F-6 zuerst übernehmen; F-7 bis F-9 können im selben Schritt mit. Die Richtung der
Entscheidung ist richtig, und Teil A trägt allein, sobald F-5 und F-6 behoben sind. Danach genügt ein Blick auf den
Diff.

---

## Nachschau am Stand `ef12bc52e`

Gelesen ist der Diff der ADR gegenüber `a59a0bac8`, gegen die Spezifikation desselben Stands. Abläufe und Fälle sind
am Text hergeleitet, nichts ist ausgeführt.

**F-1 bis F-9 sind behoben.** Die Abweichungen vom vorgeschlagenen Wortlaut sind tragfähig, siehe unten. Neu sind vier
Befunde, zwei davon vor der Vorlage zu beheben.

| ID | Kategorie | Befund | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|
| N-1 | MEDIUM, blockiert | SPEC-680 Nr. 2 widerspricht Teil B im Hauptfall. Dort läuft unter der Restore-Sperre sofort allein ein einschränkender Auftrag „auf eine Ressource mit Eigentumsnachweis“; das Entfernen ohne ihn „ist `OWNERSHIP_MISSING` und wird abgewiesen“. Der Merkmalsbefund ist ausdrücklich kein Eigentumsnachweis. Ablauf: Restore mit Angabe, Sperre besteht, `OWN`, Bedarf `ABSENT`, Freigabe. `PRV-CT-152` verlangt das `DELETE`, SPEC-680 Nr. 2 die Abweisung. Die ADR nennt SPEC-680 weder im Entwurf noch in `Schärft`. Der Fehler lag schon im ersten Entwurf; das erste Review hat ihn übersehen. | SPEC-680 Nr. 2 | ja, `PRV-CT-152` | Bestehende Regel nicht nachgezogen |
| N-2 | MEDIUM, blockiert die Vorlage | Frage 2 an den Operator sagt „Einen Fall kann es nicht erkennen“. Es sind zwei: Die ADR nennt unter den akzeptierten Grenzen auch das Objekt, das jemand unter derselben Adresse samt Merkmal neu anlegt. Der Operator entscheidet sonst über eine kleinere Grenze, als sie ist. Frage 1 spricht zudem allein von mehreren Mandanten; die Regel gilt für jede Bindung mit `coordinationRef`, auch innerhalb eines Mandanten. | ADR, „Frage an den Operator“ | nein, Review | Grenze kleiner beschrieben, als sie ist (wie F-5) |
| N-3 | LOW | `PTC-CT-08` belegt mit dem Zusatz allein die Richtung von früher nach neu. Soll ein früherer Stand nach einem Restore weiter gelten, verlangt der Fall sonst alles auch umgekehrt. Ohne den Zusatz liest der frühere Stand die nach der Sicherung angelegten Objekte als `UNDETERMINED`. Das löscht nichts Falsches, nimmt dort aber Teil B die Wirkung. | ADR · „`PTC-CT-08`, am Ende des Orakels“ | ja, `PTC-CT-08` | Umkehrrichtung fehlt |
| N-4 | LOW | Die Schrittfolge nennt keinen Ausweg, wenn die Nachfolgerin das Objekt nach einer Ablösung nicht findet. Es gibt ihn, siehe Antwort 3. | ADR, Schrittfolge | nein, Review | Ausweg nicht genannt |

Die Klasse von N-2 trat schon mit F-5 auf. Beide Fragen sind deshalb ganz gegen die akzeptierten Grenzen gelesen: Es
fehlen allein diese beiden Angaben. Zu N-1 sind alle Stellen zu „Eigentumsnachweis“ in SPEC-675 bis SPEC-680 gelesen;
nachzuziehen ist allein SPEC-680 Nr. 2.

### Wortlaut

**N-1, SPEC-680 Nr. 2,** statt „Ein einschränkender Auftrag auf eine Ressource mit Eigentumsnachweis läuft sofort; das
Entfernen einer Ressource ohne Eigentumsnachweis ist“ (B):

> Ein einschränkender Auftrag auf eine Ressource mit Eigentumsnachweis läuft sofort, ebenso das Löschen und Leeren im
> Fall von SPEC-675 Nr. 4 d); das Entfernen einer Ressource ohne beides ist

`Schärft` nennt zusätzlich SPEC-680 Nr. 2.

**N-2, Frage 2,** statt „Einen Fall kann es nicht erkennen: Verwalten“ bis „wie bisher ausschließen.“:

> Zwei Fälle kann es nicht erkennen. Erstens: Verwalten zwei Installationen denselben Mandanten im selben Zielbereich,
> etwa eine aus der Sicherung gestartete Kopie, hält jede die Objekte der anderen für eigene. Das muss der Betreiber
> wie bisher ausschließen. Zweitens: Legt jemand im Zielsystem ein Objekt unter demselben Namen am selben Ort samt
> unserem Kennzeichen neu an, gilt es als unseres.

**N-2, Frage 1,** statt „Teilen sich mehrere Mandanten einen Zielbereich“:

> Teilen sich mehrere Anbindungen einen Zielbereich, auch die verschiedener Mandanten

**N-3, `PTC-CT-08`,** am Ende des Zusatzes:

> ; soll ein früherer Wert nach einem Restore ohne neue Freigabe weiter gelten, gilt das auch umgekehrt

**N-4, Schrittfolge,** an Schritt 5:

> Findet die Umsetzung das Objekt nach einer Ablösung nicht und ist es im Ziel nachweislich weg, den Bedarf ebenfalls
> entfallen lassen und, außer bei `RETAIN`, mit `KEEP` die Behandlung beenden.

### Antworten

1. **F-1, `UNDETERMINED` statt „falsch“:** trägt. `UNDETERMINED` öffnet die Freigabe nie, und der Auftrag sendet allein
   bei einem passenden eigenen Merkmal. Die engere Bedeutung von „falsch“ passt zu SPEC-678 Nr. 1, wonach „falsch“ oder
   leer allein nichts über fremde Merkmale beweist. Der Wunsch von Open NET ist erfüllt, außer bei geteiltem Bereich.
2. **F-2, `PTC-CT-08`:** trägt auch über mehrere Ablösungen. Der Fall gilt je Paar, und sein Orakel schließt ein, was
   die frühere Umsetzung von einer noch früheren als eigen las. Jedes Paar gibt die Zusage also weiter. Mit
   [ADR-0175](../plan/adr/0175-zielbindung-mit-mehreren-teilen.md) ist das vereinbar: Sie nennt den Fall
   nicht. Er stammt aus [ADR-0169](../plan/adr/0169-abloesung-und-stilllegung-einer-zielbindung.md) und ist seither
   ergänzt. Die Verschärfung verlangt nichts Neues in der Sache: Läse die Nachfolgerin das Merkmal nicht, wäre die
   Ressource schon heute mehrdeutig, und kein Entzug liefe. Der Weg über `Schärft` genügt.
3. **Befund nach der Ablösung:** Gleichbehandlung mit dem Eigentumsnachweis ist richtig; sonst gälte ein nicht
   gefundenes Objekt als entfernt. Der Auftrag bleibt stehen, solange der Bedarf `ABSENT` lebt und kein Lesen das Objekt
   zeigt. Dauerhaft hängt der Entzug nicht: Entfällt der Bedarf, ist bei `RETAIN` nichts mehr zu behandeln, und sonst
   beendet `KEEP` die Behandlung, das keinen Eigentumsnachweis verlangt.
   - **Rest, nicht neu:** Eine Stelle, die die Sperre aus dem mehrdeutigen Befund ohne ein eindeutiges Lesen beendet,
     habe ich nur für Ressourcen gefunden, deren Quellobjekt gelöscht ist. Besteht es noch, kann die Ressource als offen
     gelten und das Stilllegen der Bindung verhindern. Das betrifft heute jede übernommene Ressource. Es gehört in einen
     Folge-Slice, nicht hierher.
4. **F-3, `OWNERSHIP_MISSING` mit `QUARANTINED`:** stimmt mit SPEC-677 Nr. 2 e) überein. Der Vorrang der Ränge 1 bis 3
   ist richtig gesetzt: mehrdeutig bleibt `WRITE_LOCKED`, außerhalb bleibt `FIELD_NOT_MANAGED`, und ein unter dem Zugang
   vorgefundenes, inzwischen fehlendes Objekt gilt als entfernt.
5. **Geteilter Bereich:** sicher genug, um den Namen zu zeigen. `OWN` setzt `PTC-CT-20` voraus, und das Merkmal hält
   Mandant, Fachdomäne und Adresse fest. Ein gezeigter Name ist damit einer, den die eigene Fachdomäne selbst vergeben
   hat. Alles andere wird gezählt. Dass dort kein Befund entsteht, lässt sich nicht umgehen: `coordinationRef` bleibt
   bei einer neuen Fassung und bei einer Ablösung unverändert.

**Kann ein fremdes Objekt gelöscht werden?** Nur in den zwei Fällen aus N-2, die sich am Merkmal nicht erkennen lassen.

| Fall | Ergebnis |
|---|---|
| Kopie unter anderem Namen oder in einem anderen Teil | `UNDETERMINED`, keine Freigabe |
| Merkmal eines anderen Mandanten oder einer anderen Fachdomäne | nie `OWN` |
| Tausch des Objekts nach der Freigabe, ohne passendes eigenes Merkmal | der Auftrag liest erneut und sendet nichts |
| Wechsel zu einer Umsetzung ohne `PTC-CT-20` nach der Freigabe | der Auftrag sendet nichts |
| Ablösung mit geändertem Schlüssel, der ein anderes Objekt trifft | dessen Merkmal passt nicht; der Auftrag sendet nichts |
| Andere Bindung im geteilten Bereich | kein Befund, keine Freigabe |

**Fragen an den Operator:** Frist, Obergrenze, Wiederkehr des Namens, Leserecht und die Folge eines doppelten Nein sind
richtig. Zu ändern ist N-2.

**Absatz für Open NET:** In der ADR, im Commit und in den Plänen dieses Stands steht keiner; geprüft ist er deshalb
nicht. Folgender Text gibt den Entwurf richtig wieder, solange der Operator noch nicht entschieden hat:

> Vorgesehen, aber noch nicht entschieden: Die Bestandsaufnahme nennt jedes gefundene Objekt, das die BLF nicht führt,
> mit Bindung, Klasse und `externalKey`, und dazu, ob es nachweislich eigen, nachweislich fremd oder unbekannter
> Herkunft ist. Ausnahme: Teilt sich eine Bindung ihren Bereich nachweislich mit einer anderen, nennt die Liste allein
> eigene Objekte und zählt die übrigen. Vollständig ist sie nur, wenn der Lauf `COMPLETE` ist und nichts allein gezählt
> wurde. Löschen könnt ihr darüber nur eigene Objekte, mit eurer Freigabe und nicht im geteilten Bereich. Dafür muss
> das Eigentumsmerkmal Mandant, Fachdomäne und die Adresse des Objekts im Ziel festhalten, beim Lesen mit der
> tatsächlichen Adresse verglichen werden und eine Ablösung der Bindung überdauern. Es enthält keine Klarnamen.

### Verdikt der Nachschau

**Vorlagereif, sobald N-1 und N-2 im Wortlaut übernommen sind.** N-3 und N-4 können im selben Schritt mit. Eine weitere
Durchsicht ist dafür nicht nötig.

## Gegenlesen der Übernahme

**Gegenstand:** Übernahme in `1ada891b6`, gelesen gegen den angenommenen Entwurf in `b884569f2`. Verglichen sind alle
Sätze des Entwurfs mit der Spezifikation, maschinell und danach von Hand; ausgeführt ist nichts.

**Ergebnis:** vollständig und im Wortlaut übernommen, kein Befund. Die Fälle nennen statt des Teils ihr Kriterium.
Abdeckungstabelle, Historie und Sicht sind nachgezogen.

**Die vier Angleichungen** bringen keine neue Zusage:

| Stelle | Prüfung |
|---|---|
| SPEC-486 Nr. 1, Lauf mit abgelaufener Liste | folgt aus der Tabelle, die der Entwurf ändert; ohne den Satz hätte das Entfernen der Einträge keine Einheit |
| SPEC-288, Prüfreihenfolge | reiner Verweis; die Reihenfolge steht im Entwurf zu SPEC-679 Nr. 1 |
| SPEC-679 Nr. 2, unbekannte `runId` | der Entwurf verlangt `ACCESS_DENIED`; die Stelle sagt allein, welchen Objektbezug das Ereignis trägt, und nennt nur, was der Aufrufer selbst angab |
| `SPEC-1002` | nächste freie Kennung nach `SPEC-1001`; Wert und Grenzen wie im Entwurf |

### Aussage für Open NET: Eigentumsmerkmal

Belegt am Stand `639a82dce`:

| Aussage | Stelle |
|---|---|
| Wahr ist die Angabe allein, wenn das Merkmal das Objekt unter seiner eigenen Adresse im Ziel als von dieser Fachdomäne dieses Mandanten angelegt oder übernommen ausweist | SPEC-678 Nr. 1 |
| Eine Ablösung der Bindung ändert die Angabe nicht, auch nicht mit anderem Klassennamen oder Schlüssel; eine neue Umsetzung liest auch die Merkmale der früheren | SPEC-678 Nr. 1; `PTC-CT-20`, `PTC-CT-08` in SPEC-682 |
| Weder Zugangsdaten noch Klartext geschützter Werte | SPEC-678 Nr. 1 |
| Keine Klarnamen; ein Wert aus Mandant, Fachdomäne und Adresse, ohne `bindingId`, Klassenname, `externalKey`, Umsetzung und Konfiguration | allein [ADR-0189](../plan/adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md), „Was das Merkmal leisten muss“ |
| Ein Format schreibt die Spezifikation nicht vor. Der Connector legt es fest; die Bibliothek erhält allein wahr, falsch oder leer | SPEC-678 Nr. 1, Typ `ownershipMarker: Boolean?` und „im konkreten Zielvertrag belegte Aussage“ |
| Der Connector vergleicht in `read` und `list` nach derselben Regel; beide dürfen einander nicht widersprechen | SPEC-678 Nr. 1; `PTC-CT-20` |
| Liste: wahr ist `OWN`, falsch `NOT_OWN`, leer `UNDETERMINED`; ohne bestandenen `PTC-CT-20` immer `UNDETERMINED` | SPEC-679 Nr. 1; SPEC-678 Nr. 1 |
| Vor dem Löschen eines nicht geführten Objekts liest der Auftrag das Merkmal selbst noch einmal | SPEC-675 Nr. 4 d) |

> Das Format des Merkmals legt ihr mit eurem Connector fest; die BLF gibt keines vor. Das Merkmal muss euren Mandanten,
> eure Fachdomäne und die Adresse des Objekts im Ziel festhalten. Es darf nicht von `bindingId`, Klassenname,
> `externalKey`, Connector-Fassung oder Konfiguration abhängen und enthält weder Zugangsdaten noch Klarnamen noch
> geschützte Werte im Klartext. Euer Connector vergleicht es beim Lesen und in der Liste auf dieselbe Weise mit der
> Adresse, unter der das Objekt wirklich steht. Passt alles, meldet er wahr. Ist das Objekt nachweislich fremd, meldet
> er falsch. Sonst lässt er die Angabe leer, auch bei einer Kopie. Die Liste zeigt das als eigen, fremd oder Herkunft
> unbekannt. Als Nachweis zählt die Angabe erst, wenn euer Connector den Vertragsfall `PTC-CT-20` besteht; bis dahin
> steht dort immer „Herkunft unbekannt“. Eine neue Fassung des Connectors muss die Merkmale der früheren weiter
> erkennen.
