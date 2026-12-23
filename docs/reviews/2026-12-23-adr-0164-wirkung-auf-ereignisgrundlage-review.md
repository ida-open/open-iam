# Review-Report: ADR-0164 — 2026-12-23

**Review-Art:** Design — geprüft gegen Lastenheft, Spezifikation und angenommene ADRs (Modul 10 §Drei Review-Arten).

**Gegenstand:** Zweig `spec-beleg`, Commit `f9e2101ba`, Basis `8e8e14c2b` auf `main`: vorgeschlagene ADR, Index und
Spezifikationsentwurf.

**Skill:** `.harness/skills/reviewer.md` @ Version 15 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als Tag und Pfad in Inline-Code. Ein Pfad auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md); die Vorschläge 0162 (`720ca8e6f`) und 0163
  (`c1da19aec`) auf ihren Zweigen
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- SPEC-401 Nr. 1 e), Nr. 3 b) und c), Nr. 4, SPEC-402 Nr. 7 c) bis e), SPEC-441 Nr. 4 f), SPEC-457 Nr. 2, 5 und 6,
  SPEC-462, SPEC-994 Nr. 3
- Review-Report zu slice-566 vom 2026-12-22 (F-1, F-5), `AGENTS.md`

Reine Textprüfung. Kein Test und keine Probe gefahren. Der Quelltext von slice-566 diente allein zum Verständnis.

---

## Findings

Schema: §Output-Schema des Reviewer-Skills, `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form:
Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | `SAME` verlangt denselben Weg. Laufen zwei Zweige vor dem Schreibschritt wieder zusammen, erreichen O und N ihn beide und schreiben dasselbe; die Angabe ist trotzdem `DIFFERENT`, und O verliert die eigene Schreibung. [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 verlangt nur die maßgeblichen Bedingungen, von denen Erreichen und Wirkung abhängen. Die ADR nennt die engere Regel weder als Abweichung noch als Folge. | [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2, SPEC-401 Nr. 4 a) | Die ADR Nr. 1 · „`SAME` verlangt denselben Weg“; SPEC-441 Nr. 4 f) (3) · „jeder Besuch aus `branches` dasselbe Ziel“ | nein — Vergleich der Texte; ein Fall mit zusammenlaufenden Zweigen fehlt in der Fitness Function | Engere Regel als Ergänzung ausgewiesen |
| F-2 | MEDIUM | Die ADR regelt Entfernungen und verlangt dafür zwei rote Fälle. Ein Prozessbefehl entfernt aber keinen Wert, ein fehlender Wert ist `EVALUATION_ERROR`. Die Fälle lassen sich mit keiner zulässigen Definition herstellen. | SPEC-401 Nr. 1 e) (1), SPEC-462 Nr. 4 | Die ADR · „Fehlt der Wert auf beiden Seiten, ist es `SAME`“; Fitness Function · „Entfernung auf beiden Seiten“ | nein — Vergleich der Texte | Prüfform für unerreichbaren Fall |
| F-3 | LOW | Die Konsequenzen schließen die Angabe in den konstruktiven Nachweis nach SPEC-401 Nr. 4 j) ein, die Fitness Function nennt dafür keine Prüfung und kein Target. | Konsequenzen der ADR; [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) | Die ADR · „schließt die neue Angabe und ihren Schreibweg ein“ | nein — Vergleich der Texte | Folge ohne Prüfform |

### Ablauf zu F-1

Regel r liest `x`; `BRANCH` geht nach A oder B, beide führen mit `next` zu S. S schreibt `status = gesperrt`.

| Zeitpunkt | O | N |
|---|---|---|
| Auslöser, danach ändert P3 `x` | Weg über A | Weg über B |
| S schreibt | erreicht S, ergäbe `gesperrt` | schreibt `gesperrt`, Angabe `DIFFERENT` |
| späterer Schritt liest `status` | alter Wert | `gesperrt` |

**Warum F-1 nicht blockiert:** Einen Weg zu einem unzulässigen Recht oder zu einem dauerhaft ausbleibenden Entzug habe
ich nicht gefunden. Vergibt O deshalb eine Rolle an P3, steht P3 seit S in der Urhebermenge von `status`, und die
Prüfung weist den Vorteil ab. Betrifft der Entzug auf N gerade P3, wirkt O ohne ihn, und die Folgeinstanz holt ihn auf
dem neuen Stand nach (SPEC-401 Nr. 4 f) und h)).

**Warum F-2 nicht blockiert:** Die Regel für Entfernungen ist wirkungslos, nicht falsch. Schon
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) und SPEC-401 Nr. 4 a) nennen sie.

## Antworten auf die Prüffragen

1. **Zuverlässig bestimmbar?** Ja. Scheitert die Auswertung eines Kandidaten, scheitert der ganze Schritt (SPEC-457
   Nr. 2) und es entsteht kein Beleg; bei jedem Beleg liegen also O und N vollständig vor. Ein Wegwechsel führt den
   Zielschritt erst im nächsten Aufruf aus. Mehrere Felder tragen je eine eigene Angabe, mehrere Schreibungen zählen in
   Commit-Reihenfolge gegen das damalige O. Nach einem Konflikt rollt alles zurück, der neue Versuch bildet die Angabe
   neu. `SAME` ist eng genug, um keinen allein auf N entstandenen Wert nach O zu lassen; es ist eher zu eng (F-1).
2. **Urheber:** Kein Befund. `SAME` heißt, O hätte denselben Wert selbst geschrieben. Die Urheber kommen nicht aus der
   Angabe, sondern aus dem Träger der geschriebenen Position; er enthält auch die über Relationen gelesenen und wächst
   nur. O liest dieselbe Menge wie N. Damit ist F-5 aus slice-566 für neue Belege geschlossen, ebenso F-1 von dort.
3. **Pseudonymisierte Attribute:** Mit
   [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) vereinbar, nicht
   blockierend. Die Anforderung verbietet Klartext und
   Pseudonym in Nachweisen und beendet nach der Vernichtung das Vergleichen von Pseudonymen. Sie verlangt nicht, das
   Ergebnis einer früheren Entscheidung zu löschen; `ruleState` und das Regelresultat der Instanz bleiben schon heute.
   Die Angabe enthält weder Wert noch Form, hat keinen Ausgabeweg und entfällt mit dem Objekt. Die ADR benennt den Rest
   offen.
4. **Bestand, Schema, Löschen, Replay, Nachweis:** Kein blockierender Befund. Fehlt die Angabe, gilt sie nie als `SAME`;
   im Zweifel endet der Schritt ohne Wirkung. Die JSON-Spalte braucht keine Schemaänderung. Die Angabe entfällt mit der
   Version, Tilgung betrifft nur berechnete Werte, die ein Prozess nicht schreibt. Ein Replay schreibt keinen Beleg.
   Zum konstruktiven Nachweis siehe F-3.
5. **0162, 0163, 0164:** Kein Widerspruch, und 0164 trägt allein. Von 0162 braucht sie nichts: Dort geht es um Urheber
   ausgeführter Schritte, hier um den Wert in O. Von 0163 auch nicht: Ohne sie kann ein Vergleich im Schritt selbst
   scheitern wie heute, dann entsteht kein Beleg. Umgekehrt ersetzt 0164 die Vorschläge nicht. Beim Zusammenführen
   (`git merge-tree`) gibt es mit 0163 einen Textkonflikt allein im ADR-Index, mit 0162 dort und in der Spezifikation.
6. **Form:** Ergänzung ist richtig, sofern F-1 benannt ist. `Schärft:` deckt jeden geänderten Abschnitt. Die
   Spezifikation nennt weder ADR noch Slice. Die Alternativen sind mit zutreffenden Gründen verworfen.

## Hinweise für den Bau-Slice

1. Wirkt O, ist jeder Eintrag `SAME`, auch wenn sich ein `ruleState` zwischen O und N unterscheidet. Der Fitness-Fall
   „gleicher Wert bei verschiedener Entscheidung“ braucht deshalb einen Schritt, in dem N wirkt, etwa wegen eines
   zweiten Felds oder eines anderen Wegs.
2. Ein Feld, das auf N nichts ändert, bekommt keinen Eintrag, auch wenn es auf O etwas geändert hätte. Das ist wie
   bisher und in der ADR genannt; ein Fall mit zwei Feldern sollte es festhalten.
3. Bestand: Liest ein Feld mit Pfad zusätzlich ein `result`, genügen gleiche direkte Lesungen nicht; auch das
   Regelresultat muss auf beiden gleich sein. SPEC-401 Nr. 4 a) sagt das nur über die allgemeinen Bedingungen.
4. Ein älterer Programmstand liest während eines Versionswechsels Belege mit der neuen Angabe. Geregelt ist nur die
   Gegenrichtung. Prüfen, ob das Lesen ein unbekanntes Feld verträgt.
5. Bei einem pseudonymisierten Zielfeld sind die berechneten Werte vor der Pseudonymisierung zu vergleichen, nicht die
   Formen; nach einem Schlüsselwechsel tragen gleiche Werte verschiedene Formen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ausgabewege der Angabe (Vorschau, Audit, Log, Trace, Driving Ports) | geprüft, ohne Befund: ausgeschlossen, mit rotem Fall für die Vorschau |
| Activity-Befehle und andere Auslöser | geprüft, ohne Befund: Sie laufen über `execute` ohne Standwahl und brauchen die Angabe nicht |
| Folgeinstanz | geprüft, ohne Befund: Sie liest nur Schreibungen derselben Instanz |
| Beispiel `max(Pfadwert, source)` | nachgerechnet, ohne Befund |
| Referenz-Richtung, Index, `Schärft:` | geprüft, ohne Befund |

**Suchausdrücke** in `spec/`: `effectOnOriginal`, „historische Reauswertung“, „historischen Reauswertung“, „erneut aus“,
`provenance`.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Engere Regel als Ergänzung ausgewiesen · Prüfform für unerreichbaren Fall · Folge ohne
Prüfform

## Verdikt

**Merge-blockierend:** nein. **Vorlagereif:** ja. F-1 bis F-3 betreffen den Text der ADR und lassen sich nach der
Annahme dort nicht mehr ändern; sie gehören deshalb vorher zum Architect.

**Übergabe:** Die Findings gehen an den Architect, die Hinweise an den Bau-Slice. Der Report ersetzt keine Verifikation.

## Nachtrag: Nachschau an `687f0bf5e`

Geprüft ist allein der Diff `833d7bfd7..687f0bf5e`. Grundlage ist der Text; ein Testlauf gehört nicht dazu.

### Ausgang der Findings

| Finding | Ausgang |
|---|---|
| F-1 | behoben für den Wert in O; die neue Regel öffnet eine Lücke bei den Urhebern, siehe F-4 |
| F-2 | behoben: Die Entfernung ist als nicht vorkommend benannt, ihre Prüffälle sind gestrichen |
| F-3 | behoben: Der konstruktive Nachweis steht mit Sollform, rotem Fall und Targets in der Fitness Function |
| Hinweis 2 | übernommen, mit Fall: Ein Feld ohne Änderung auf N bekommt keinen Eintrag |
| Hinweis 3 | übernommen, mit Fall: Im Bestand muss auch das gelesene Regelresultat gleich sein |

### Neues Finding

| Nr. | Kategorie | Befund | Quelle | Stelle |
|---|---|---|---|---|
| F-4 | HIGH | `SAME` übernimmt einen Wert nach O, den O nur wegen einer Angabe von U ergibt, ohne dass U an der geschriebenen Position steht. Ein späterer Schritt gibt U daraus eine Rolle. Die ADR nimmt das ausdrücklich hin | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), SPEC-402 Nr. 7 e) | ADR, Prüfungstabelle „O kam über andere Lesungen zum selben Wert“ und Nr. 3; SPEC-441 Nr. 4 f) (3) |

**Ablauf zu F-4.** X ist die Identität von U. Die Prozessdefinition:

- R0 liest `h`. Bei `h = "links"` folgt R1, sonst geht es gleich zu S. Auf R1 folgt ebenfalls S, ohne `BRANCH` auf R1.
- R1 trifft zu, wenn `b = "x"`.
- S schreibt an X `c = if(coalesce(result(R1), true), "ja", "nein")`.
- Danach liest R2 `h2`. Bei `h2 = "frei"` vergibt der Prozess eine Rolle an X, wenn `c = "ja"`. Sonst liest er `g` und
  endet.

1. U setzt `b = "x"`. Danach löst T den Prozess aus; dabei sind `h = "links"` und `h2 = "frei"`.
2. P setzt `h = "rechts"`, bevor S fällig ist.
3. S: O geht über R1 und ergibt „ja“, weil U `b` gesetzt hat. N geht direkt zu S; `result(R1)` fehlt, und auch N ergibt
   „ja“. Der Weg weicht ab, also wirkt N. Auf dem Weg von O stehen vor S nur `EVALUATE_RULE` und `BRANCH`: `SAME`.
   An `c` stehen T und P, nicht U, denn N las `b` nicht.
4. P setzt `h2 = "gesperrt"`, U setzt `g`.
5. Rollenschritt: N liest `g` und vergibt nichts. U ist dadurch hinzugekommen, und der Befehl von O betrifft X. Also
   wirkt O. Es liest `h`, `h2`, `c`; R1 steht in keinem `BRANCH` und in keinem `result` dieses Schritts. U fehlt
   unter den Urhebern; die Prüfung auf eigene Vorteile lässt den Befehl zu, und U erhält die Rolle.

Ohne die Änderungen von P wirkt O schon bei S, U steht an `c`, und die Rolle wird abgewiesen. Das Ergebnis hängt damit
vom Zeitpunkt fremder Änderungen ab, und U gewinnt eine Rolle aus der eigenen Angabe. Beides
schließt die Anforderung unter g) aus. Hätte U `b` anders gesetzt, wäre die Angabe `DIFFERENT` und die Rolle bliebe aus:
Die Wirkung hängt an U.

Zwei Aussagen der ADR dazu stimmen nicht:

- **„wie bisher“:** Die Fassung `f9e2101ba` verlangte gleiche Regelresultate; dort war der Fall `DIFFERENT`. Die Lücke
  entsteht erst mit der weiteren Regel.
- **„etwa in `coalesce`“:** Ein Ausdruck wertet jedes Argument aus, ohne Kurzschluss (SPEC-460 Nr. 10 b)). O und N lesen
  für dasselbe Feld dieselben Positionen, und deren Urheber zählen im neuesten Stand. Der Unterschied entsteht allein
  über ein `result`, dessen Regel nur auf dem Weg von O ausgewertet wurde.

Eng ist der Fall trotzdem: Steht auf dem Weg von O ein `BRANCH` auf R1, zählen dessen Urheber bei jedem späteren Schritt
von O ohnehin mit (SPEC-402 Nr. 7 e)). Einen Prüffall für die Urheber bei zusammenlaufenden Zweigen führt die ADR nicht.

### Antworten

1. **Wert allein aus N in O:** nein. O ergibt den Wert aus eigenen Eingaben und erreicht den Schritt ohne unbekannten
   Zwischenschritt; Schritte auf dem gelaufenen Weg sind ausgeführt, ihr Ausgang ist bekannt. Die Bedingung ist aus
   Definition, beiden Auswertungen und gelaufenem Weg bestimmbar, und jede Richtung hat einen roten Fall.
2. **Hingenommene Grenze:** Die Anforderung trägt sie nicht, siehe F-4. Dass der gespeicherte Wert aus N stammt, genügt
   nicht: Für die spätere Wirkung aus O zählt, warum O ihn übernimmt.
3. **Einarbeitung:** richtig. Unschädlicher Rest: SPEC-401 Nr. 4 a) nennt weiter „einschließlich einer Entfernung“.

### Verdikt der Nachschau

**Merge-blockierend:** ja, wegen F-4. **Vorlagereif:** nein. HIGH 1, MEDIUM 0, LOW 0, INFO 0.

**Finding-Klasse:** Urheber einer übernommenen Wirkung fehlen. Die Korrektur muss jede Stelle abdecken, an der O eine
Eigenschreibung wegen einer Lesung übernimmt, die nur O hatte, auch bei der Prüfung des Bestands.

**Übergabe:** F-4 geht an den Architect.

## Nachtrag: Zweite Nachschau an `9f4a4c4fc`

Geprüft ist allein der Diff `cc4029a3a..9f4a4c4fc`, am Text; ein Testlauf gehört nicht dazu.

**F-4 ist geschlossen:** Der dort beschriebene Ablauf ergibt `DIFFERENT`, und U erhält die Rolle nicht. Die engere Regel
öffnet aber die Gegenrichtung (F-5).

| Nr. | Kategorie | Befund | Quelle | Stelle |
|---|---|---|---|---|
| F-5 | HIGH | O verliert eine eigene Schreibung, die auf beiden Wegen gleich entsteht, und behält den überholten Wert. Ein späterer Schritt vergibt daraus eine Rolle, die weder der Ereignisstand noch der aktuelle Stand ergibt | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | ADR Nr. 1 a), Prüfungstabelle „Zusammenlaufende Zweige“: „Ein unzulässiges Recht entsteht daraus nicht“ |
| F-6 | MEDIUM | „Lesen dieselben Stände“ gilt über Relationen nur, wenn beide Auswertungen denselben Lesestand haben. Das ist nirgends zugesagt und hat keinen Prüffall | SPEC-401 Nr. 4 i), SPEC-457 Nr. 5 a) | ADR Nr. 1 b); SPEC-441 Nr. 4 f) (3) |

### Ablauf zu F-5

X ist die Identität von U. Die Prozessdefinition:

- R0 liest `h`. Bei `h = "links"` folgt R1, sonst gleich S. Auf R1 folgt ebenfalls S.
- S schreibt an X `c = "nein"`, auf beiden Wegen.
- R2: Bei `c = "ja"` vergibt der Prozess Rolle A an X und endet. Sonst folgt R3: Bei `g = "x"` vergibt er Rolle B an X.

1. Beim Auslöser durch T sind `h = "links"`, `g = "alt"` und `c = "ja"`; `c` hat die Personalabteilung gesetzt.
2. P setzt `h = "rechts"`. S ist fällig: Der Weg weicht ab, N wirkt und schreibt „nein“. Die Angabe ist `DIFFERENT`, O
   behält `c = "ja"`.
3. U setzt `g = "x"`.
4. N kommt zu Rolle B an X. U ist hinzugekommen, also wirkt O. O liest `c = "ja"` und führt zu Rolle A.
5. O las `h` und `c`, nicht den neuen Stand von `g`, den allein N auf seinem Weg liest. In den Urhebern stehen T, P und
   die Personalabteilung, nicht U. Die Prüfung lässt Rolle A zu.
6. Die Folgeinstanz findet `c = "nein"` vor, kommt zu Rolle B und wird wegen U abgewiesen. Rolle A bleibt.

| Vergleich | Ergebnis |
|---|---|
| ohne die Änderung von P | O trägt „nein“, keine Rolle |
| ohne die Änderung von U | N wirkt, keine Rolle |
| mit beiden | U hat Rolle A |

U gewinnt die Rolle also erst durch die eigene Änderung an `g`, und das Ergebnis hängt vom Zeitpunkt der Änderung von P
ab. Beides schließt die Anforderung aus. Die Begründung der ADR trägt hier nicht: Die Urheber an `c` nennen U nicht, und
die Folgeinstanz holt nur einen ausgebliebenen Entzug nach, sie nimmt keine zu Unrecht vergebene Rolle zurück.

**Korrektur am ersten Bericht:** Dort steht zu F-1, ein Weg zu einem unzulässigen Recht sei nicht gefunden. Betrachtet
war nur der Fall, dass P selbst die Rolle erhält. Mit einer dritten Person gibt es den Weg.

**Gleiche Klasse, schon bisher:** Setzt P statt `h` vor S `c = "nein"`, ändert S auf N nichts.
Es entsteht kein Eintrag, O behält „ja“, ab Schritt 3 läuft alles gleich. Diese Regel ist nicht neu; die ADR schreibt
sie in der Zeile „Feld, das am gesperrten Objekt nichts ändert“ fest. Ob sie hier oder getrennt behandelt wird,
entscheidet der Architect.

### Ablauf zu F-6

Die Auswertungen von O und N laufen nacheinander. Schreibt dazwischen jemand die Beziehung von Objekt Y1 auf Y2 um und
liest die Transaktion je Anweisung den neuesten Stand, liest O den Wert von Y1 und N denselben Wert von Y2. Wirkt N
wegen eines zweiten Felds, ist die Angabe `SAME`, und der Urheber des Werts an Y1 fehlt an der Position. Das Fenster ist
sehr klein; für sich hält der Befund die Vorlage nicht auf.

### Antworten

1. **Ganze Klasse von F-4:** ja, bei gemeinsamem Lesestand (F-6). Pfade beginnen bei beiden Kandidaten am selben Objekt.
   Beziehungen und Zielobjekte kommen für beide aus der laufenden Transaktion, nicht aus der Ereignisversion. Eine
   vorher geänderte Beziehung führt deshalb beide auf dasselbe Ziel, eine später geänderte berührt die Angabe nicht.
2. **Bestand, verschiedenes Regelresultat:** Für fehlende Urheber sicher, denn O übernimmt nichts. Der Fall endete
   bisher ohne Wirkung und läuft jetzt mit dem alten Wert weiter; damit gilt F-5 auch hier.
3. **Verhältnis zu ADR 0098:** Als Ergänzung zulässig. „Maßgeblich“ ist dort nicht näher bestimmt, und die ADR nennt
   ihre Lesart offen; eine Ablösung braucht es dafür nicht. Das Streichen von „einschließlich einer Entfernung“ ist in
   Ordnung, weil kein Prozessbefehl einen Wert entfernt.
4. **Prüffälle:** Alle neuen Fälle sind herstellbar, und die genannten Mutationen machen sie rot. „Derselbe Weg, ein
   `result` weicht ab, gleicher Wert“ braucht ein zweites, abweichendes Feld, sonst wirkt O. Im Bestandsfall muss die
   Regel der Verzweigung ohne Relationspfad auskommen, sonst bleibt er offen. Ein Fall zu F-5 fehlt.

### Verdikt der zweiten Nachschau

**Merge-blockierend:** ja, wegen F-5. **Vorlagereif:** nein. HIGH 1, MEDIUM 1, LOW 0, INFO 0.

**Finding-Klasse:** O weicht von dem ab, was die Instanz auf dem Ereignisstand selbst geschrieben hätte. F-4 und F-5
sind die beiden Richtungen: einen Wert ohne seine Urheber übernehmen, oder einen eigenen Wert verlieren. Die Korrektur
muss beide zugleich abdecken, auch für den Bestand.

**Übergabe:** F-5 und F-6 gehen an den Architect.
