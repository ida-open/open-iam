# Review-Report: Recht nach dem Füllen eines Entwurfs entzogen — 2026-12-24

**Review-Art:** Design — Spec-Entwurf und Bewertung, gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** Entwurf „SR Linux: Auswertung der acht Schritte“ mit Patch zu `PTC-CT-17` samt Historie-Zeile,
Nutzerfrage und neuem Text zum Trigger in `wave-004-kern` §3, gelesen gegen `main` `b76285317`. Restmessung, Policy des
Betreibers und Antworttext an Open NET sind nur gelesen, soweit Patch und Trigger sich darauf stützen.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h),
i), SPEC-678 Nr. 1, SPEC-682 (Einleitung, `PTC-CT-17`, `PTC-CT-36`),
[ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md),
[ADR-0226](../plan/adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md),
[slice-678](../plan/planning/open/slice-678-ausgang-und-grund-eines-zielaufrufs.md), der Bericht vom selben Tag zum
Entwurf im Ziel, `AGENTS.md` §3, die Meldung von Open NET zu den acht Schritten.

**Belege:** Der Patch lässt sich auf `b76285317` anwenden. Mit dem Patch, den Wortlauten unten zu P-1 bis P-3, dem
vorgelegten Text zu `wave-004-kern` und diesem Bericht meldet d-check 0 Befunde. Kein Test gefahren, keine Mutation
erprobt, kein Zielgerät gemessen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| P-1 | MEDIUM | Der Zeitpunkt des Entzugs ist offen: „nach dem Füllen“ trifft auch zu, wenn der Connector schon verworfen hat oder die Verbindung schon getrennt ist. Szenario: Der Test entzieht das Recht in (b) nach dem Verwerfen und in (e) nach dem Trennen. Der Entwurf ist da schon weg, der Lauf ist grün, und ein Ziel, das den Entwurf sonst behielte, gilt als nachgewiesen. | SPEC-678 Nr. 1 | SPEC-682 · „dem Konto nach dem Füllen das Recht auf einen geänderten Inhalt entzieht“ | nein | Zusage ohne Prüfform |
| P-2 | MEDIUM | Weder das Recht noch der Weg des Entzugs ist bestimmt, und „soweit das Ziel das während der Sperre zulässt“ lässt sich mit einem einzigen abgewiesenen Weg erfüllen. Szenario: Rechte stehen am Ziel in der Konfiguration und in einer eigenen Policy. Der Test versucht allein die Konfiguration, die die Sperre schützt, und führt den Lauf als nicht möglich; der Weg über die Policy bleibt ungeprüft. Das ist genau die Lücke, die der Entwurf in Abschnitt 1 beschreibt. Ebenso genügt der Entzug des Leserechts, auch wenn erst das fehlende Schreibrecht das Verwerfen scheitern lässt. An einem Ziel ohne Sperre sagt „während der Sperre“ nichts. | SPEC-678 Nr. 1; SPEC-682, Einleitung | SPEC-682 · „soweit das Ziel das während der Sperre zulässt“ | nein | Zusage ohne Prüfform |
| P-3 | MEDIUM | Orakel und Regel widersprechen sich im weiteren Lauf zu (b). Das Orakel verlangt nach `STOP` `STOPPED`; SPEC-678 Nr. 1 verlangt `UNKNOWN`, wenn das Ziel Verwerfen und Freigeben abweist oder den Entwurf nach dem Ende der Sperre noch zeigt. Szenario: Ohne Recht scheitert das Verwerfen, das Ziel zeigt den Entwurf noch und verwirft ihn erst mit dem Ende der Verbindung. Der Connector meldet richtig `UNKNOWN` und fällt durch. | SPEC-678 Nr. 1 | SPEC-682 · „Nach `STOP` kein weiterer schreibender Zielaufruf, `STOPPED`“ | nein | zwei Stellen derselben Festlegung ohne Abgleich |
| P-4 | LOW | Die Nutzerfrage nennt „ein weiterer Testablauf je Anbindung mit Entwurf“. Der Patch verlangt fünf, je Operation. | Maintainability | Entwurf Abschnitt 5, Nutzerfrage | nein | Preis zu niedrig vorgelegt |
| P-5 | LOW | Der neue Text zum Trigger sagt, es „fehlte … nie etwas“. Gemessen und gemeldet ist ein einzelner Eintrag, und die Bedingung war der ganze Vergleich, nicht allein die unveränderte Policy. | Meldung von Open NET, Schritt 5 | Text zu `wave-004-kern` §3 · „davor und danach nie etwas“ | nein | Beleg weiter gefasst als gemessen |
| P-6 | LOW | Der Entwurf nennt [slice-678](../plan/planning/open/slice-678-ausgang-und-grund-eines-zielaufrufs.md) betroffen, ändert ihn aber nicht. Dessen Zeile X-21 führt auch die Läufe (a) bis (i) und deren Mutationen aus dem vorigen Bericht nicht. | Skill §Klassifikation, „Tragende Stelle ohne Fall“ | slice-678 · „X-21 Entwurf und Commit“ | nein | Offener Punkt ohne Träger |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **P-1, P-2: `PTC-CT-17`,** Spalte „Fall“. Der eingefügte Teil vor (h) wird ersetzt:

  > zu (b) und (d) bis (g) weitere Läufe, in denen der Test dem Konto das Recht auf einen geänderten Inhalt entzieht,
  > nach dem letzten Füllen und vor `STOP`, Commit, Trennung, Prozessende bzw. Verwerfen, je einzeln das Lese- und das
  > Schreibrecht, soweit das Ziel sie trennt, und je Weg, auf dem das Ziel Rechte vergibt; ein Weg entfällt allein, wenn
  > das Ziel die Änderung abweist, solange der Entwurf besteht, und der Lauf zu (d) bzw. (g) allein, wenn das Ziel den
  > Commit bzw. das Verwerfen danach annimmt;

- **P-3: `PTC-CT-17`,** Spalte „Orakel“. Der Satz „(a) bis (g): Die fremde Übernahme wird abgewiesen oder macht nichts
  aus dem Entwurf wirksam.“ wird ersetzt:

  > (a) bis (g), auch in den weiteren Läufen: Die fremde Übernahme wird abgewiesen oder macht nichts aus dem Entwurf
  > wirksam. Steht in einem weiteren Lauf nach SPEC-678 Nr. 1 nicht fest, dass der Entwurf nicht mehr wirksam werden
  > kann, ist das Ergebnis `UNKNOWN`, auch nach `STOP`.

  Die Historie-Zeile bleibt, wie sie ist.

- **P-4: Nutzerfrage.** Der Satz „Der Preis: ein weiterer Testablauf je Anbindung mit Entwurf.“ wird ersetzt:

  > Der Preis: mindestens fünf weitere Testabläufe für jede Art von Änderung, an jeder Anbindung mit Entwurf.

  „Geprüft wird nur, was der Test am Gerät auslösen kann.“ wird ersetzt:

  > Weist ein Gerät jeden Entzug des Rechts ab, solange unser Entwurf besteht, entfallen diese Abläufe dort.

- **P-5: Text zu `wave-004-kern`.** Der Satz „In sechs Läufen …“ wird ersetzt:

  > In sechs Läufen mit je über 1300 Lesungen fehlte der geprüfte Eintrag nie, wenn Wert und Policy davor und danach
  > gleich waren und kein Verbot zeigten.

- **P-6: [slice-678](../plan/planning/open/slice-678-ausgang-und-grund-eines-zielaufrufs.md),** Zeile X-21. Zu ergänzen
  sind in der Spalte „Erwartung“ „je Lauf (a) bis (i) und je weiterer Lauf nach Entzug des Rechts“ und in der Spalte
  „Rote Mutation“:

  > Übernimmt oder verwirft nach verlorener Sperre; meldet `STOPPED`, obwohl Verwerfen und Freigeben abgewiesen sind;
  > das Ziel behält den Entwurf, nachdem dem Konto das Recht entzogen ist

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Ist die Ergänzung nötig? | ja. Die Regel in SPEC-678 Nr. 1 gilt schon, auch nach gescheitertem Verwerfen. Kein Lauf in `PTC-CT-17` verlangt aber den Entzug nach dem Füllen: (g) nennt nur das abgewiesene Verwerfen und als Beispiel einen schon vorher verborgenen Inhalt, (e) und (f) nennen kein Recht. `PTC-CT-36` (g) bis (i) entzieht Rechte zwischen Lesungen und Aufrufen, nicht am gefüllten Entwurf |
| Präzisiert oder erweitert? | präzisiert. Es kommt ein Prüflauf hinzu, keine neue Pflicht des Connectors. Eine Änderung an Lastenheft oder ADR ist nicht nötig |
| Ausreden des Connectors | Dass er selbst nie Verborgenes löscht oder kein Recht ändern kann, ist nach SPEC-682, Einleitung, kein Grund. Offen war allein die Bedingung am Ziel (P-2) |
| Ziele ohne Entwurf, Keycloak | nicht betroffen. (a) bis (g) hängen an „Ziel mit Entwurf und Commit“, und die weiteren Läufe hängen an ihnen |
| Lauf zu (c) fehlt | vertretbar. Der Fehler beim Füllen führt zum selben Verwerfen, das der weitere Lauf zu (g) prüft |
| Andere Fälle | `PTC-CT-09`, `PTC-CT-14`, `PTC-CT-26`, `PTC-CT-28` und `PTC-CT-36` gelesen, kein Widerspruch |
| Weitere Stellen | gesucht nach `PTC-CT-17`, „Entwurf“ und `lateEffectBound`. SPEC-678 Nr. 1 verweist auf „(e) bis (g)“ als Beleg; die weiteren Läufe gehören dazu, der Verweis stimmt weiter |
| Decken-Regel, Neutralität, Historie-Zeile | geprüft, ohne Befund: keine ADR, kein Slice, kein Produkt, kein Protokoll |
| Trigger von [ADR-0225](../plan/adr/0225-leserecht-des-connectors-belegen.md) | nicht eingetreten. Der Wortlaut verlangt ein Ziel, an dem **keiner** der drei Wege möglich ist. Nach der Meldung liefert die Abfrage der Rechte die ganze Policy oder einen Fehler, und die Rollen gelten daneben nicht. Damit ist der zweite Weg möglich. Dass er eine Einstellung des Betreibers voraussetzt, ändert daran nichts. Schritt 8 betrifft das Schreiben, nicht das Leserecht |
| Zweiter Trigger, Trigger von [ADR-0226](../plan/adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md) | keine Meldung dazu |
| Ersetzen beider Punkte in `wave-004-kern` | richtig. Der zweite Punkt regelt den Fall, dass kein Ergebnis vorliegt; es liegt vor. Der Eintrag im Register entfällt nach seinem eigenen Wortlaut, und keine andere Datei verweist auf ihn. „Ein Mensch hat das noch nicht bestätigt“ bleibt richtig stehen |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 3 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zusage ohne Prüfform · zwei Stellen derselben Festlegung ohne Abgleich · Preis zu
niedrig vorgelegt · Beleg weiter gefasst als gemessen · Offener Punkt ohne Träger

„Zusage ohne Prüfform“ und „Offener Punkt ohne Träger“ standen schon im vorigen Bericht zu `PTC-CT-17`. Der Wortlaut zu
P-1 und P-2 deckt deshalb Zeitpunkt, Recht, Weg und Entfallen auf einmal ab, der zu P-6 alle Läufe des Falls.

## Verdikt

**Blockiert durch P-1 und P-2.** Die Ergänzung ist nötig und ihre Richtung stimmt, ihr Lauf lässt sich aber bestehen,
ohne die Lücke zu prüfen. P-3 blockiert nach der Regel für Spezifikationen nicht, gehört aber in dieselbe Zelle und in
denselben Zug. P-4 vor der Vorlage an den Nutzer, P-5 vor dem Einsetzen, P-6 mit dem Einbau.

Die Aussage zum Trigger ist richtig. Werden die Wortlaute unverändert übernommen, ist keine Nachschau nötig.
