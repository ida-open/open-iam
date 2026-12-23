# ADR-0162: Urheber schon ausgeführter Prozessschritte

**Status:** Deprecated (nie angenommen, vom Operator verworfen)

**Datum:** 2026-12-22

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) teils: Nr. 5 a), die
Aufzählung der Mengen, die zu den Urhebern einer Wirkung gehören. Die übrige Entscheidung gilt unverändert. Ergänzen
reicht nicht, weil Nr. 5 a) die Mengen abschließend nennt.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-39](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0130](0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md),
[ADR-0151](0151-aufrufgebundene-standursachen-der-prozessauswertung.md)

**Schärft:** [SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 e), g) und
i) bis m),
[SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz),
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 8 c),
[SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 3 a) und Nr. 4 d) und f),
[SPEC-454](../../../spec/specification.md#spec-454--prozess-port) Nr. 11,
[SPEC-457](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung) Nr. 6 d),
[SPEC-462](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities) Nr. 3,
[SPEC-994](../../../spec/specification.md#spec-994--bestätigen-von-ständen-mit-unbekannten-urhebern) Nr. 1 und 8,
[SPEC-057](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel) (`SEC-53`)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Wer eine Verarbeitung auslöst, gewinnt daraus ohne die Zustimmung anderer keinen Vorteil
([LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g)). Nach der am 2026-12-19 bestätigten Lesart
zählt dafür jede Änderung, die ein Prozessschritt liest, vor wie nach dem Auslöser. ADR-0125 Nr. 5 a) ordnet einer
Wirkung die Urheber zu, von deren Ständen „Wirkung oder Erreichen abhängen“, und zählt sie auf: Felder, Regelresultate
jedes `BRANCH` und jedes `result`, die Prüfungen des Befehls selbst.

Die Aufzählung ist enger als ihr Grund. Ein Schritt wird erst erreicht, wenn jeder frühere gelungen ist, und ein
gescheiterter Schritt wird wiederholt. Wer das Hindernis beseitigt, lässt die folgenden Schritte erst zu.

**Bedrohung** (Grenze `ARC-004` mit `ARC-087`, Fall `SEC-53` zu `THR-046`): U beseitigt, woran ein früherer Schritt
scheitert, und ein späterer Schritt wirkt für U, ohne dass U als auslösend gilt. Zwei Abläufe, beide aus einem Ereignis
`RelationChanged.v2` von V, aus dem Text hergeleitet und nicht ausgeführt:

1. **Gescheiterte Regel:** Schritt 1 wertet eine Regel mit einer Division durch das Attribut `x` aus; das Ergebnis
   verwendet kein `BRANCH`. `x` ist 0, der Schritt scheitert und wird wiederholt. U setzt `x` auf 1. Schritt 1 gelingt,
   Schritt 2 weist U eine Rolle zu. Als Urheber gilt V, nicht U.
2. **Gescheiterter Befehl:** Schritt 1 legt eine Beziehung einer Art mit `max` 1 an und scheitert an der bestehenden. U
   entfernt sie. Schritt 1 gelingt, Schritt 2 weist U eine Rolle zu. Wieder gilt allein V als Urheber.

**Gegenrichtung.** Dieselbe Anforderung sagt zu, dass ein Wechsel durch einen Prozess zu Ende läuft (Boundary „Wechsel
durch Prozess“). Ablauf 3: U trug R1 aus einem Prozess, gab R1 selbst zurück und bekam R1 später von Hand wieder. V
versetzt U. Der Prozess ruft `END_ASSIGNMENT` R1 (ohne Wirkung, die Zuweisung stammt von Hand), entfernt die alte
Beziehung und weist R2 zu. Zählte jeder in Schritt 1 geprüfte Stand, stünde U wegen der früheren Rückgabe in den
Urhebern, und R2 bliebe aus. An dieser Rückgabe hing aber nichts: `END_ASSIGNMENT` gelingt mit und ohne Zuweisung.

## Entscheidung

Wir wählen **A': Für jede spätere Wirkung einer Instanz zählen die Stände, an denen ein schon ausgeführter Schritt
hätte scheitern können.**

1. **Was zählt.** Die Menge jedes Regelresultats, auch ohne `BRANCH`; die Mengen der Feld- und Parameterausdrücke; je
   Befehl die Stände, die er prüft. Ausgenommen sind abschließend die Stände, die nur zwischen „gewirkt“ und „nichts zu
   tun“ entscheiden: die Zuweisungslage der genannten Rolle (`ASSIGN_ROLE`, `END_ASSIGNMENT`, `REQUEST_ASSIGNMENT`),
   Kantenmenge und Ziel bei `DELETE_RELATION` und das bisherige Ziel bei `REPLACE_RELATION`, jeweils soweit keine
   andere Prüfung des Befehls sie liest.
2. **Wo es steht.** Die Instanz führt eine Menge `passedCauses`. Der Commit des gelungenen Schritts vereinigt sie; sie
   wächst nur. Eine Folgeinstanz übernimmt sie, ein Wegwechsel lässt sie stehen. Mehrere Befehle einer Activity zählen
   untereinander wie Schritte.
3. **Wer meldet.** Der Handler einer Befehlsart übergibt die zählenden Mengen je Befehl genau einmal. Fehlt die
   Übergabe, scheitert der Schritt ohne Wirkung.
4. **Bestand.** Eine Instanz ohne die Angabe gilt nach ihrem ersten Schritt als `unknown` und entzieht dann allein.
5. **Grenze.** Die Ausnahmen für Prüfungen ohne Stand (ADR-0125 Nr. 5 c), ADR-0130 Nr. 8) gelten auch hier. Wer allein
   einen vergebenen eindeutigen Wert freigibt oder Zustand bzw. Verantwortliche einer Identität ändert und so einen
   früheren Schritt gelingen lässt, gilt dadurch nicht als auslösend.

## Prüfung gegen das Zielbild

| Fall | Ergebnis |
|---|---|
| Schleifen | Es gibt keine: Ein Sprung führt nur zu einem späteren Schritt. Ein Wegwechsel kann einen Teil erneut erreichen; die Vereinigung bleibt gleich |
| Parallele Wege | Eine Instanz hat genau einen aktuellen Schritt. Mehrere Instanzen haben getrennte Mengen; über Ereignisse und Folgeinstanzen gehen sie weiter |
| Warten, Zeitablauf | Die Urheber eines konsumierten Ereignisses stehen schon in den `causes`; ein Zeitablauf hat keinen Urheber; eine abgelaufene Frist beendet die Instanz |
| Activity, `EMIT_EVENT` | Parameter und Befehle zählen; das erzeugte Ereignis trägt die Menge weiter. Was der Code der Activity sonst liest, bleibt die bestehende Grenze |
| Wiederholung (Replay) | Aufzeichnung, Fortschritt und Menge stehen im selben Commit; eine Wiederholung fügt nichts hinzu |
| Löschen, Restore | Die Menge trägt allein Kennungen und endet mit der Instanz. Nach einem Restore gilt der gesicherte Stand der Instanz samt Menge |
| Unbekannte Urheber | Liest ein gelungener Schritt einen solchen Stand, entzieht die Instanz danach allein. Der Weg heraus ist ein neuer Lauf nach der Bestätigung; die laufende Instanz behält ihre Menge |
| Größe | Eine Menge je Instanz, nicht je Schritt; höchstens die Vereinigung der gelesenen Mengen. SPEC-402 setzt keine Obergrenze, auch diese ADR nicht. Annahme, nicht gemessen; hält sie nicht, greift der Trigger |
| Antrag und Genehmigung in einem Prozess | Schritt 1 legt für I eine Anfrage auf R1 an, M genehmigt, Schritt 2 wartet darauf, Schritt 3 weist I die Rolle R2 zu: gelingt. Fragt Schritt 3 R2 an, entscheidet M darüber nicht, wie heute schon, weil M in den Urhebern des Ereignisses steht |
| Wechsel durch Prozess | Ablauf 3 läuft zu Ende |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A: alle gelesenen und geprüften Stände jedes ausgeführten Schritts | eine Regel ohne Ausnahme; schließt Ablauf 1 und 2 | bricht den zugesagten Wechsel (Ablauf 3); wer eine Rolle je selbst zurückgab, verliert jede Rolle, die ein Prozess nach ihrem `END_ASSIGNMENT` vergibt |
| **A': die Stände, an denen ein ausgeführter Schritt hätte scheitern können (gewählt)** | schließt Ablauf 1 und 2, lässt Ablauf 3 gelingen; Regel und Grund decken sich | abschließende Ausnahmeliste je Befehlsart; neue Angabe an der Instanz und eine Meldung je Handler |
| B: nur alle ausgeführten Regelresultate | kein neuer Träger, die Mengen stehen schon an der Instanz | Ablauf 2 bleibt offen |
| C: als Grenze benennen, nichts bauen | kein Bau | beide Abläufe bleiben offen; engt die bestätigte Lesart ein und braucht dafür die Zustimmung des Operators |
| D: nur nach einem gescheiterten Versuch zählen | wenige zusätzliche Abweisungen | wer das Hindernis vor dem ersten Versuch beseitigt, bleibt unerkannt, entgegen „vor wie nach dem Auslöser“ |

## Konsequenzen

- Positiv: Beide Abläufe enden mit `OWN_ADVANTAGE_REJECTED`; der zugesagte Wechsel läuft zu Ende.
- Negativ, mehr Abweisungen: Hat U einen Stand geschrieben, an dem ein früherer Schritt hätte scheitern können, bekommt
  U aus späteren Schritten derselben Instanz nichts. Beispiel: Schritt 1 legt einen Ausweis mit dem selbst gepflegten
  Anzeigenamen von U an, Schritt 2 weist U eine Rolle zu; die Rolle bleibt aus. Schritt 1 wirkt weiter. Abhilfe: die
  Zuweisung im Prozess vor den lesenden Schritt stellen oder eine Zugriffsanfrage, die andere genehmigen.
- Negativ, weniger Genehmigende: Wer einen solchen Stand geschrieben hat, entscheidet nicht über eine Anfrage, die die
  Instanz danach anlegt. Es braucht eine andere berechtigte Person.
- Negativ, eigene Anfrage: Die Ausnahme für selbst beantragte, von anderen genehmigte Rollen gilt nur, solange kein
  anderer Eintrag der Person zählt (SPEC-402 Nr. 9 g)). Diese Regel bleibt; sie trifft jetzt mehr Fälle, weil auch
  frühere Schritte Einträge beitragen.
- Bestand: Laufende Instanzen älterer Fassungen entziehen nach dem Upgrade allein. Vor dem ersten Release gibt es nach
  Annahme keine produktive Installation.
- Kosten, Annahme, nicht gemessen: je Schritt eine Vereinigung im ohnehin geschriebenen Datensatz der Instanz.
- Akzeptiertes Negativ: die Grenze nach Nr. 5. Ein Träger für die Eindeutigkeit sammelte jede Schreibung des Attributs
  im Mandanten und wiese dann fast jeden ab (ADR-0125, Konsequenzen).
- Folgepflicht nach Annahme: der Bau mit den Fällen (n) bis (u) von `SEC-53`; die Anwenderdokumentation nennt
  Reihenfolge der Schritte, Folge für Genehmigende und Grenze.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Durchstich, `SEC-53` (n), (o), (p) | Ablauf 1 und 2 enden mit `OWN_ADVANTAGE_REJECTED`, mit X statt U gelingen sie; Ablauf 3 endet `COMPLETED`. Rot unter „Regelresultat zählt nur über `BRANCH`“, „allein Regelresultate zählen“ und „Zuweisungslage zählt bei `END_ASSIGNMENT` für spätere Schritte“ | `make e2e-embedded` |
| Einheitsfälle, `SEC-53` (q) bis (u) | Activity mit zwei Befehlen, Anfrage, `EMIT_EVENT`, Bestandsinstanz, Wegwechsel und Folgeinstanz, je mit der dort genannten roten Mutation | `make test` |
| Einheitsfall je Befehlsart | Der Handler übergibt genau die zählenden Mengen, auch bei `NO_EFFECT`; ohne Übergabe `CAUSES_MISSING` ohne Wirkung. Rot unter „fehlende Übergabe gilt als leer“ | `make test` |

## Re-Evaluierungs-Trigger

Eines dieser Ereignisse: Eine Befehlsart kommt hinzu, oder eine Prüfung liest einen der ausgenommenen Stände neu und
kann daran abweisen. Eine Prozessdefinition darf zu einem früheren Schritt springen oder mehrere Schritte zugleich
ausführen. Ein Change Request ändert den Satz zu den auslösenden Personen in
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g). Oder ein Lauf von `make skalierungsmessung`
bzw. ein Betriebsbefund zeigt, dass die Größe der Mengen die Schwelle von
[LH-QA-06](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) reißt; die Zahl steht in der
Closure-Notiz des Slice, der es feststellt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | Auslegungsfrage aus slice-566 |
| 2026-12-23 | Deprecated: vom Operator verworfen, ohne je angenommen zu sein | [Review](../../reviews/2026-12-22-adr-0162-urheber-frueherer-schritte-review.md) |

**Vermerk (2026-12-23).** Der Operator hat die Entscheidung verworfen. Grund: Das Review zeigt, dass sie ihr Ziel
nicht erreicht und zugleich gewöhnliche Abläufe aussperrt. Mehrere Wege, ein Hindernis zu beseitigen, bleiben trotz
der neuen Regel offen (F-1 bis F-3), ein zugesagter Wechsel durch einen Prozess kann abbrechen (F-4), und Personen
gelangen dauerhaft in Urhebermengen von Ständen, die sie nie geschrieben haben (F-5). Der Spezifikationsentwurf dazu
entfällt. [ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) gilt unverändert; die
Teilablösung im Kopf ist nie wirksam geworden, ebenso `Schärft:`. Ob das bloße Beseitigen eines Hindernisses als
Auslösen zählt, ist eine Frage der Anforderung und wird im Lastenheft entschieden, nicht in einer ADR. Die Nummer 0162
wird nicht neu vergeben.

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**. Spätere Korrekturen oder Schärfungen entstehen
als neue ADR mit `Supersedes ADR-0162` (Baseline-Regelwerk `modul-04-adrs.md` §Hard Rule für Accepted-ADRs).
