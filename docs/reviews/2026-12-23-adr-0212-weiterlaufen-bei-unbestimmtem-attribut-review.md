# Review-Report: ADR-0212, Weiterlaufen bei unbestimmtem Attribut — 2026-12-23

**Review-Art:** Design — vorgeschlagene Entscheidung mit Entwurf für die Spezifikation, vor der Vorlage.

**Gegenstand:** [ADR-0212](../plan/adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md) (`Proposed`) in `f373b895e` auf
dem Zweig `plan-start`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und l)
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md),
  [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md)
- SPEC-123, SPEC-340 Nr. 3 und Nr. 7, SPEC-386 Nr. 9 a), SPEC-401 Nr. 3 e) und Nr. 4, SPEC-462 Nr. 3 und Nr. 4
- slice-643, slice-651, slice-652, slice-653, slice-699 (je die Teile zu diesem Fall)
- Code: `ProcessStepEvaluation`, `ProcessStandwahl` (Ausschnitte)

**Vorgehen:** Text und Code sind gelesen, die Fälle daran hergeleitet. Tests sind nicht gefahren.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Der zweite Fall läuft auch weiter, wenn niemand das auslösende Objekt geändert hat. Die Begründung „O und N unterscheiden sich allein in den Angaben des Objekts“ übersieht berechnete Attribute: O nimmt sie aus der Ereignisversion, N aus der aktuellen. Beispiel: Eine Regel verlangt `k` und eine Angabe über eine ruhende Beziehung. Beim Auslöser ist `k` „nein“, beide Sichten ergeben „nein“. Danach bringt die Änderung eines anderen Objekts oder eine Aktivierung `k` auf „ja“, bestimmt und ohne Vermerk. Nun ergeben die Sichten „ja“ und „nein“. Der Entwurf lässt dann die Zuweisung aus und beendet die Instanz regulär. Der Leitsatz und die Tabelle in Nr. 1 verlangen den gescheiterten Versuch | Nr. 1 der Entscheidung; SPEC-401 Nr. 4 a) (4) | Entwurf k) (1), zweiter neuer Fall; U8 | ja, U8 (c) unten | Entwurf gegen Entscheidung |
| F-2 | MEDIUM | Bei den Urhebern fehlen die einer Aktivierung. SPEC-401 Nr. 4 a) (7) zählt „jeder Änderung und Aktivierung“, der Entwurf zu k) (3) allein die Änderung. Treffen beide zusammen, läuft der Prozess weiter, und die aktivierende Person ist nicht sicher erfasst, wenn `REPLACE_RELATION` ihr nützt | SPEC-401 Nr. 4 a) (7) | Nr. 3; Entwurf k) (3) | ja, U9 (b) mit V als Aktivierender | Urheber unvollständig |
| F-3 | MEDIUM | Die Frage ist keine offene Wahl: „Nein“ verlangt eine Ausnahme im Lastenheft, das der Operator eben so freigegeben hat. Außerdem fehlt eine Folge, die er kennen sollte: Eine Beziehung kann auf das ursprüngliche Ziel umgestellt werden | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | Frage an den Operator | nein, Review | Entscheidungsgrundlage |
| F-4 | MEDIUM | Dass erneutes Setzen desselben Werts als Beleg genügt, prüft keiner der Fälle U1 bis U10. Der Beleg dafür hängt am Rechtezähler (slice-652, slice-653) und die übrige Feststellung an slice-643. Unter „Aufwand“ fehlt [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) als Voraussetzung | Nr. 1 der Entscheidung | Fitness Function; Aufwand | ja, U1 (b) unten | Fall fehlt |
| F-5 | LOW | k) (1) sagt nicht, dass zuerst gewartet wird. Während des Wartens ergibt a) (7) ebenfalls keinen Entzug, der Fall träfe also dem Wortlaut nach schon zu | Nr. 2 Punkt 1 der Entscheidung | Entwurf k) (1), erster neuer Fall | ja | Vorrang nur an einer Stelle |
| F-6 | MEDIUM, außerhalb des Entwurfs | SPEC-401 Nr. 4 k) steht seit `69fcdfb47` in SPEC-402, hinter dessen Nr. 4. Alle Verweise auf SPEC-401 Nr. 4 k) gehen damit ins Leere, auch die dieser Entscheidung. Mein Review der Übernahme hat das übersehen und „in Ordnung“ gemeldet; dort war nur der Wortlaut verglichen, nicht der Ort | SPEC-401, SPEC-402 | Spezifikation, auch auf `main` | ja, Suche | Text am falschen Ort |

F-2 bis F-5 blockieren nicht, sollten aber in derselben Überarbeitung behoben werden. F-6 ist unabhängig von der
Annahme zu beheben.

## Wortlaut

### F-1

**Nr. 1, zweiter Punkt,** ab „Ein weiterer Beleg“:

> O und N müssen sich dabei in einer gelesenen Angabe des auslösenden Objekts unterscheiden. Bei einem berechneten
> Attribut genügt der Unterschied allein nicht, denn er kann von einem anderen Objekt oder einer Aktivierung kommen;
> dort ist derselbe Beleg nötig wie im ersten Fall.

**Kopf,** `Supersedes`, statt „und beim unbestimmten Attribut gilt nicht, dass …“:

> und in beiden gilt nicht, dass ein weiterer Beleg der Ursache entbehrlich ist, sobald sie an einem berechneten
> Attribut hängt.

**SPEC-401 Nr. 4 k) (1),** zweiter neuer Fall:

> - N liest kein unbestimmtes Attribut, seine Auswertung endet nach SPEC-340 Nr. 3 d) (4) mit
>   `EVALUATION_BASIS_DORMANT`, die von O nicht, und O und N tragen an mindestens einer gelesenen Position des
>   auslösenden Objekts verschiedene typisierte Werte. Ein berechnetes Attribut zählt dafür nur, wenn nach a) (5) eine
>   fremde Änderung an einem eingehenden Attribut des auslösenden Objekts festgestellt ist; ohne `originalState` zählt
>   es nicht. Dann verwendet der Schritt O nach (2).

**U8,** dritter Lauf:

> (c) Die Regel liest ein berechnetes Attribut und die ruhende Beziehung; allein ein anderes Objekt ändert sich, das
> Attribut bekommt einen anderen bestimmten Wert, und nun entscheiden beide Sichten verschieden: gescheiterter Versuch.
> Rote Mutation: Jeder Unterschied an einem berechneten Attribut zählt.

**SPEC-401 Nr. 4 h), achtzehntens,** am Ende:

> ebenso, wenn die Regel statt der Angabe ein berechnetes Attribut liest, das allein durch ein anderes Objekt oder eine
> Aktivierung einen anderen bestimmten Wert erhielt.

### F-2

**Nr. 3** und **SPEC-401 Nr. 4 k) (3):** „jeder als fremd festgestellten Änderung“ wird

> jeder als fremd festgestellten Änderung und Aktivierung

### F-3

**Überschrift und Text** statt „Frage an den Operator“:

> ## Zur Annahme durch den Operator
>
> Das Lastenheft sagt seit 0.129.0 zu, dass eine spätere Änderung am auslösenden Objekt einen Entzug nicht aufhält. Ein
> Fall ist technisch noch offen: Die Änderung macht einen berechneten Wert unbestimmt. Diese Entscheidung schließt ihn.
> Eine andere Antwort brauchte eine Ausnahme im Lastenheft.
>
> Was damit in Kauf genommen wird:
>
> - Eine neue Rolle entfällt sofort, auch wenn sich der Wert kurz darauf wieder bestimmen ließe. Jemand muss sie dann
>   von Hand vergeben; der Hinweis steht nur im Audit. Das trifft auch eine Person, deren Angabe ein Dritter berechtigt
>   geändert hat.
> - Soll der Prozess eine Beziehung umstellen, geht sie auf das Ziel, das beim Auslöser galt, auch wenn sich dieses
>   Ziel aus dem inzwischen unbestimmten Wert ergab.
>
> Wer beides vermeiden will, wählt Alternative D: Der Prozess verbraucht erst alle Versuche und läuft dann weiter. Die
> alte Rolle bleibt so lange bestehen.

Der Absatz „Zur Kenntnis“ bleibt.

### F-4

**U1,** zweiter Lauf:

> (b) `k` liest eine pseudonymisierte Angabe und wird nach dem Auslöser durch ein anderes Objekt unbestimmt; U setzt die
> Angabe erneut mit demselben Wert: weiter. Rote Mutation: Eine Änderung mit `sameValue` zählt nicht.

**Aufwand:**

> klein, zusätzlich zu [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
> [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) und
> [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md), deren Bau vorausgesetzt ist, samt
> der Feststellung fremder Änderungen aus dem Rechtezähler. Das ist eine Schätzung.

### F-5

**SPEC-401 Nr. 4 k) (1),** erster neuer Fall, Anfang:

> - N liest ein unbestimmtes Attribut, nach a) (4) ist nicht zu warten, und a) (7) ergibt keinen Entzug.

### F-6

Der Block von „k) **Weiterlaufen nach einem Scheitern:**“ bis zum Ende von (7) zieht wörtlich aus SPEC-402 nach
SPEC-401, hinter Nr. 4 j) und vor die Überschrift von SPEC-402. Sonst ändert sich nichts.

## Antworten

1. **Herleitung: richtig.** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) nennt keine Ausnahme
   für unbestimmte Werte. Der Satz über Fälle, in denen sich das Ergebnis nicht mehr feststellen lässt, greift nicht:
   O trägt den Wert bestimmt. [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) deckt den
   Fall nicht. k) (1) nennt den Fehlercode nicht, und a) (7) sagt ausdrücklich „Sonst scheitert der Versuch“.
2. **Voraussetzung, Vorrang und Audit tragen,** mit F-5; bei den Urhebern fehlt F-2. Ein neuer Weg zu einem eigenen
   Recht entsteht nicht: Zuweisungen und neue Beziehungen entfallen, und bei `REPLACE_RELATION` zählt mit, wer den Wert
   unbestimmt gemacht hat. Ein Dritter kann durch `REPLACE_RELATION` eine Beziehung nach dem ursprünglichen Wert
   erhalten. Das lässt g) ausdrücklich zu, und l) steht nicht entgegen, weil der Wert beim Auslöser bestimmt war.
   Der Operator soll es wissen (F-3).
3. **Der zweite Fall gehört hierher,** denn es ist dieselbe Zusage und derselbe Fehlercode. Ohne zusätzlichen Beleg
   genügt er nur bei unmittelbar gelesenen, nicht berechneten Angaben (F-1).
4. **Vertretbar.** Der Entzug steht in der freigegebenen Definition, und kein Recht entsteht. Die umgekehrte Regel gäbe
   jedem einen Weg, den Entzug mit einer zweiten Ursache aufzuhalten.
5. **U1 bis U10 sind nach dem Text herstellbar,** die Mutationen trennen; es fehlen U1 (b) und U8 (c). Gebaut werden
   sollte es in einem eigenen Slice. slice-699 hat schon drei Liefer-Punkte und 26 Zellen. Der Slice braucht slice-651
   und slice-699, für die Feststellung slice-643 und für U1 (b) slice-652, das slice-653 voraussetzt. „Nach 651 und
   699“ allein genügt also nicht. Er liegt vor dem ersten Release. V4 in slice-651 behält alle Läufe ohne Entzug; der
   Lauf mit einem Entzug erst hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT` gilt bis zu diesem Slice und wird dort
   umgestellt. Z6 in slice-699 bleibt, weil dort kein Entzug folgt.
6. **Eine Vorlage zur Annahme reicht,** mit den Folgen in einfachen Worten (F-3). Eine echte Wahl besteht allein
   zwischen sofort und erst nach verbrauchten Versuchen. Die Empfehlung für sofort teile ich: Sie folgt
   [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md).

## Negativbefunde

- Der Ausschluss einer offenen Position auf O widerspricht dem Lastenheft nicht; g) regelt diesen Fall eigens.
- Die bestehenden Gegenfälle neuntens bis zwölftens in SPEC-401 Nr. 4 h) bleiben gültig.
- Der Rückgriff bei eigenem Vorteil in U9 (b) passt zu k) (6): Der Versuch zählt, die Instanz endet nicht sofort.
- `REJECTED_FALLBACK` und `UNDETERMINED_ATTRIBUTE` treffen nach dem Entwurf nie denselben Schritt.
- `ProcessStepEvaluation` meldet ein unbestimmtes Befehlsfeld heute mit `EVALUATION_ERROR`; slice-651 trennt das vorher
  ab. SPEC-340 Nr. 7 a) nennt für Befehlsfelder keinen eigenen Code, SPEC-401 Nr. 4 a) (7) legt ihn über SPEC-340 fest.
- Alternativen, Trigger und Grenzen sind vorhanden. Der Entwurf nennt keine Entscheidung und keinen Slice.
- Nicht geprüft: ob die Laufzeit der Suche nach dem Entzug sich ändert, und die Durchstich-Fälle am Code.

## Verdikt

**Nicht vorlagereif wegen F-1.** Mit dem Wortlaut zu F-1 ist die Entscheidung vorlagereif; F-2 bis F-5 kommen am besten
gleich mit. F-6 ist getrennt davon zu beheben, bevor der Entwurf übernommen wird.

---

## Nachschau `4033de9cf` und `fe1bfebd4` — 2026-12-23

Gelesen sind beide Diffs und die Voraussetzungen in
[ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md).
Der verschobene Block ist per Prüfsumme
vor und nach dem Commit verglichen, die Verweise sind per Suche geprüft. Tests sind nicht gefahren.

| Befund | Stand |
|---|---|
| F-1 | geschlossen: Nr. 1, Kopf, k) (1), U8 (c) und achtzehntens verlangen denselben Beleg |
| F-2 | geschlossen, mit eigenem Lauf in U9 (b) und neunzehntens; Hinweis N-3 |
| F-3 | geschlossen. Die zwei Möglichkeiten sind besser als mein Satz: Sie stellen die eine echte Wahl und nennen beide Folgen |
| F-4 | geschlossen: U1 (b), sechzehntens und Aufwand |
| F-5 | geschlossen |
| F-6 | geschlossen auf `plan-start`: k) steht in SPEC-401 Nr. 4 hinter j), der Block ist wortgleich, SPEC-402 geht von Nr. 4 direkt zu Nr. 5. Alle Verweise nennen SPEC-401 Nr. 4 k) und treffen ihn, keiner nennt SPEC-402. Auf `main` fehlt der Commit noch |

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Die Lücke aus F-1 besteht auch in den angenommenen Fällen von k) (1). Hinnehmen, aber nennen; Begründung und Wortlaut unten | SPEC-401 Nr. 4 k) (1) | Hingenommen | nein, Review | Grenze nicht genannt |
| N-2 | LOW | Die Tabellenzeile zur Instanz ohne Liste nennt immer den gescheiterten Versuch. Nach dem Entwurf läuft der zweite Fall bei einer unmittelbar gelesenen Angabe auch dort weiter | Entwurf k) (1) | Nr. 1, letzte Tabellenzeile | ja | Tabelle und Entwurf |
| N-3 | INFO | In U9 (b) kann die aktivierende Person schon über den Beitrag der Regel am Vermerk oder über die Urhebermenge von K zählen. Die Mutation „Urheber der Aktivierung fehlen“ bleibt dann grün. Der Bau-Slice stellt den Lauf so her, dass allein die Aktivierung sie nennt | SPEC-386 Nr. 9 a) (1) | U9 (b) | ja, Mutation | Hinweis für den Planner |

Keiner blockiert.

### Entscheidung zu N-1: hinnehmen

- **Kein Verstoß.** [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) sagt das Weiterlaufen nur
  für Änderungen am auslösenden Objekt zu, verbietet es sonst aber nicht. Es entsteht kein Recht, und der Entzug steht
  auf dem Weg von O in der freigegebenen Definition.
- **Nur zwei Codes anzugleichen, löste es nicht.** Dieselbe Lücke haben die Abweisung von N mit `CommandRejected`
  und die
  Abweisung eines gewählten O. Alle Fälle anzugleichen, hieße eine eben angenommene Entscheidung im Kern zu ändern.
- **Der Beleg kostete Schutz.** Ist die Änderung nicht feststellbar oder fehlt `originalState`, bliebe ein zugesagter
  Entzug aus. slice-699 hinge zudem an slice-643 und slice-652.
- **Der Unterschied zum unbestimmten Wert ist begründbar.** Unbestimmt ist ein Wert oft nur vorübergehend, bis jemand
  ihn bestätigt oder die Beziehung nicht mehr ruht. Dort kann ein späterer Versuch noch alles bewirken.

Die Begründung in [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md), O und N
unterschieden
sich allein durch Änderungen am auslösenden Objekt, stimmt für berechnete Attribute aber nicht. Weil jene Entscheidung
unveränderlich ist, gehört die Grenze hierher.

**Neue Zeile unter „Hingenommen“:**

> | In den übrigen Fällen aus 
> [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md)
> läuft der Prozess auch weiter, wenn O und N sich allein
> in einem berechneten
> Attribut unterscheiden, das ein anderes Objekt oder eine Aktivierung geändert hat. Eine Zuweisung kann dann ausfallen,
> obwohl niemand das auslösende Objekt geändert hat | Es entsteht kein Recht, und der Entzug steht in der freigegebenen
> Definition; ein verlangter Beleg hielte zugesagte Entzüge auf, wo er fehlt | der Fall gemeldet wird |

In der Datei steht sie in einer Zeile, die Kennung als Link.

**N-2, letzte Tabellenzeile in Nr. 1, erste Spalte:**

> Die Instanz führt keine Liste ihrer eigenen Schreibungen, und die Ursache hängt an einem berechneten Attribut

### Verdikt der Nachschau

**Vorlagereif.** N-1 und N-2 sollten vor der Vorlage mit hinein; eine weitere Nachschau brauchen sie nicht.

---

## Übernahme `f564e34cb` und `463f95b10` — 2026-12-23

Verglichen ist die Spezifikation vor `463f95b10` mit der nach `f564e34cb`, wortweise und je Abschnitt, damit neben dem
Wortlaut auch die Lage jeder Einfügung geprüft ist. Jeder Block der beiden Entwürfe ist zusätzlich im neuen Text
gesucht. Tests sind nicht gefahren.

**Keine Findings.**

| Geprüft | Ergebnis |
|---|---|
| SPEC-401 Nr. 4 a) (7) | wörtlich, an der Stelle von „Sonst scheitert der Versuch“; der Satz zum nächsten Befehl bleibt |
| SPEC-401 Nr. 4 h) | „Neunzehn“; sechzehntens bis neunzehntens hinter fünfzehntens und vor i) |
| SPEC-401 Nr. 4 k) (1) | beide Fälle wörtlich, hinter dem ersten und vor den beiden zu O; „Dann gilt dasselbe“ bezieht sich weiter auf den Fall davor |
| SPEC-401 Nr. 4 k) (3), (4), (6) | wörtlich, am Ende von (3), als erster Satz von (4), hinter „Nr. 3 e)“ in (6) |
| SPEC-123 | beide Einfügungen wörtlich, in den Sätzen zu `UNDETERMINED_ATTRIBUTE` und zu `rejectedCode` |
| SPEC-340 Nr. 3 d) und Nr. 7 a) | wörtlich, an der Stelle der ersetzten Sätze |
| Historie | je eine Zeile am Ende, richtige Stellen, keine Entscheidung und kein Slice genannt; keine bestehende Zeile geändert |
| Index und Vermerke | Entscheidung angenommen, die beiden teils abgelösten tragen den Vermerk in Datei und Index; geändert ist dort allein der Status |
| Entscheidung selbst | N-1 bis N-3 eingearbeitet, „sofort“ vermerkt, sonst unverändert |

**Teil zu [ADR-0211](../plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md)** gegen `fe441b8fa`:
vollständig und wörtlich. SPEC-513 Anm. 6 Nr. 1 (drei Stellen), Nr. 3 am Ende, Nr. 10, Nr. 11 vor Anm. 7, SPEC-487
Anm. 4 und die Zeile der Historie stehen an der vorgesehenen Stelle. Der Vermerk zur Teilablösung steht wie im Entwurf
vorgesehen allein im Index. `f564e34cb` ändert an diesem Teil nichts.

Außer diesen Einfügungen unterscheidet sich kein Wort der Spezifikation; die gleichzeitige Bearbeitung hat nichts
verloren oder verdoppelt. Dass der Text zu dieser Entscheidung in einem Commit mit anderer Kennung liegt, nennt die
Nachricht von `f564e34cb`; das genügt.

### Verdikt der Übernahme

**In Ordnung.**
