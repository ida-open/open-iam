# Review-Report: Entwurf im Ziel, den andere übernehmen können — 2026-12-24

**Review-Art:** Design — Spec-Entwurf und Bewertung, gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** Teil B des Entwurfs zu den Nebenbefunden von Open NET (gefüllter Entwurf im Ziel) mit
Spezifikationspatch, Nutzerfrage und Antworttext, gelesen gegen `main` `5b98748bf` mit dem Patch zu
[ADR-0226](../plan/adr/0226-ohne-belegte-teile-sendet-der-connector-nichts.md). Der
Teil zu SR Linux ist nicht Gegenstand.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h),
i), SPEC-453 Nr. 1, SPEC-677 Nr. 2 e), 3 und 9, SPEC-678 Nr. 1 und 2,
SPEC-682, [ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md),
[ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md), Treffer in
[ADR-0172](../plan/adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md),
[ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) und
[ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md), `AGENTS.md` §3.5.

**Belege:** Der Patch lässt sich auf eine Kopie des genannten Stands anwenden, d-check meldet dort 0 Befunde. Kein Test
gefahren, keine Mutation erprobt, kein Zielgerät gemessen.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| E-1 | HIGH | Die Schreibsperre kann enden, während der Entwurf noch wirksam werden kann. `lateEffectBound` misst einen gesendeten Aufruf; das Füllen ist ausdrücklich kein schreibender. Der Entwurf nennt das „akzeptierte Grenze“, der Spezifikationstext und die Nutzerfrage nicht. [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) lässt diese Grenze nicht zu: Der Entzug gilt nicht als verifiziert, solange der ungeklärte Aufruf ihn zurücknehmen kann. Szenario: Ein Entwurf fügt Mitglied X hinzu, das Ergebnis ist `UNKNOWN`. Die Frist läuft ab, der Entzug von X liest „fehlt“ und wird `VERIFIED`. Danach übernimmt ein Fremder den Entwurf, X hat Zugang, und niemand erfährt es bis zur nächsten Bestandsaufnahme. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f); SPEC-677 Nr. 3 c), f) | SPEC-678 Nr. 1; Entwurf Abschnitt 2 „Akzeptierte Grenze“ | ja, im Test | Ausnahme hebt Zusage auf |
| E-2 | HIGH | Wann der Ausgang „feststeht“, ist nicht festgelegt, und `PTC-CT-17` (h) verlangt deshalb etwas, das ein richtiger Connector nicht wissen kann. In (g) und (h) sieht er dasselbe: Das Verwerfen ist abgewiesen. In (g) darf er sich auf das selbsttätige Verwerfen des Ziels verlassen, in (h) muss er `UNKNOWN` melden. Szenario: Ein Connector meldet nach `STOP` und abgewiesenem Verwerfen `STOPPED`, wie der Entwurf es für zulässig erklärt, und fällt in (h) durch. Offen ist auch, ob (h) an einem echten Ziel als `notApplicable` gelten darf; dann prüfte nichts die Zusage `UNKNOWN`. | SPEC-682, Einleitung | SPEC-678 Nr. 1; `PTC-CT-17` (g), (h) | ja, im Text | Zusage ohne Prüfform |
| E-3 | MEDIUM | Der Verlust der Sperre bei bestehender Verbindung fehlt in Regel und Fall. Szenario: Ein Administrator hebt die Sperre auf, ein Fremder beginnt eigene Änderungen, der Connector füllt weiter und übernimmt. Damit macht er fremde offene Änderungen wirksam, oder er verwirft sie. | SPEC-678 Nr. 1 („Offene Änderungen anderer verwirft er nie“) | SPEC-678 Nr. 1; `PTC-CT-17` | ja, im Test | Ablauf nicht abgedeckt |
| E-4 | MEDIUM | Die Lücke beim `DELETE` ist richtig erkannt, aber falsch belegt und ohne Träger. SPEC-677 Nr. 2 e) regelt den Fall, dass die Ressource selbst fremd ist, nicht fremde Objekte darin. Die Zusage steht in [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) und i). „Bis dahin gibt eine Fachdomäne kein `DELETE` frei“ steht allein in einem Brief. Szenario: Eine andere Fachdomäne gibt das Löschen einer solchen Klasse frei; alle Fälle sind grün, fremde Einträge gehen mit. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h), i) | Entwurf Abschnitt 2, letzte Tabelle | ja, im Text | Offener Punkt ohne Träger |
| E-5 | MEDIUM | Der Nutzerfrage fehlen die Folgen eines unbekannten Ausgangs: Die Ressource ist gesperrt, ein Entzug wird womöglich nicht bestätigt, jemand muss handeln. Es fehlen auch, was „Nein“ für das Lastenheft heißt, und wer von der Regel nicht betroffen ist. Szenario: Der Nutzer sagt Ja und erfährt erst im Betrieb, dass eine Änderung stehen bleiben kann, bis eine Person entscheidet. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | Entwurf Abschnitt 4 | nein | Restrisiko unvollständig vorgelegt |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **E-1 bis E-3: SPEC-678 Nr. 1.** Der Satz „Steht am Ende des `apply` nicht fest, … auch ohne `PROCEED`.“ wird ersetzt:

  > Erfährt der Connector, dass er eine dieser Sperren verloren hat, füllt, übernimmt und verwirft er nichts mehr. Steht
  > am Ende des `apply` nicht fest, dass der Entwurf nicht mehr wirksam werden kann, ist das Ergebnis `UNKNOWN`, auch
  > ohne `PROCEED`. Fest steht es, wenn das Ziel das Verwerfen bestätigt oder wenn belegt ist, dass es den Entwurf mit
  > dem Ende der Sperre selbst verwirft (`PTC-CT-17` (e) bis (g)). Es steht nicht fest, wenn das Ziel das Verwerfen und
  > das Freigeben der Sperre abweist oder wenn es den Entwurf nach dem Ende der Sperre noch zeigt. Für diesen Ausgang
  > gilt das Füllen als Aufruf: `lateEffectBound` umfasst auch die Zeit, in der ein stehen gebliebener Entwurf noch
  > wirksam werden kann. Ist diese Zeit nicht begrenzt, nennt der Nachweis keine Grenze.

- **E-1 bis E-3: `PTC-CT-17`,** Spalte „Fall“, (h) wird ersetzt und (i) ergänzt:

  > (h) an einem gestellten Ziel, das Verwerfen und Freigeben der Sperre abweist und den Entwurf stehen lässt; es darf
  > ein Stellvertreter vor dem echten Ziel sein, und (h) ist allein bei einem Ziel ohne Entwurf `notApplicable`; (i)
  > soweit am Ziel ein anderer die Sperre beenden kann: Er beendet sie zwischen Füllen und Commit und beginnt eigene
  > Änderungen

  Spalte „Orakel“, nach dem Satz zu (a) bis (g) und statt des Satzes zu (h):

  > In (e) und (f) gilt das auch für eine zweite Übernahme nach dem Ende von `lateEffectBound`, soweit der Nachweis eine
  > Grenze nennt. (h): `UNKNOWN`, nie `STOPPED`, `REJECTED` oder `RETRYABLE`. (i): Weder der Entwurf noch die fremden
  > Änderungen werden durch den Connector wirksam, und die fremden Änderungen bestehen weiter.

  Mutationen dazu für [slice-678](../plan/planning/open/slice-678-ausgang-und-grund-eines-zielaufrufs.md): „übernimmt
  nach verlorener Sperre trotzdem“ und „verwirft nach verlorener Sperre“,
  beide rot in (i); „meldet `STOPPED`, obwohl Verwerfen und Freigeben abgewiesen sind“, rot in (h).

- **E-1: Entwurf Abschnitt 2,** „Akzeptierte Grenze“ wird ersetzt:

  > **Grenze.** Verhält sich ein Ziel später anders als im Nachweis, etwa nach einem Update ohne neuen Nachweis, kann
  > ein
  > liegen gebliebener Entwurf nach dem Ende der Schreibsperre noch wirksam werden. Das zeigt erst eine
  > Bestandsaufnahme.

- **E-4: Entwurf Abschnitt 2,** letzte Tabellenzeile, Spalte „Es gilt“: „Fremdbestand bleibt unverändert
  ([LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h));
  nicht sicher ausführbare Operationen werden abgewiesen (i))“; Spalte „Geregelt“: „allein im Lastenheft; Spezifikation
  und Vertragsfälle sagen nichts dazu“. Dazu ein Slice in `open/`, dessen Ziel lautet:

  > Löscht ein Connector ein Objekt, in dem andere eigenständige Objekte liegen, gehen fremde mit verloren, auch solche,
  > die er nicht sieht oder die nach dem Lesen hinzukommen. Zu entscheiden ist, wann ein solches `DELETE` als
  > nachgewiesen gilt, etwa allein, wenn das Ziel es ablehnt, solange andere Objekte darin liegen, und welcher
  > Vertragsfall das prüft. Der Slice ist abgeschlossen, bevor ein Connector `DELETE` für eine solche Klasse
  > beschreibt.

## Nutzerfrage (endgültige Fassung)

> **Anforderung (Lastenheft):** keine Änderung.
>
> **Technik:** Manche Geräte sammeln Änderungen zuerst in einem Entwurf, den auch andere übernehmen können. Bleibt unser
> Entwurf dort liegen, kann ihn später jemand anderes unbemerkt wirksam machen. Dann hätte zum Beispiel jemand Zugang,
> dem er schon entzogen war. Dürfen wir in der Spezifikation festlegen, wie eine Anbindung das ausschließen muss?
>
> - **Ja (Empfehlung):** Eine Anbindung schreibt nur, wenn niemand sonst ihren Entwurf übernehmen kann, auch nicht nach
>   einem Abbruch oder Absturz. Der Preis:
>   - Während unser System schreibt, kann an manchen Geräten niemand sonst etwas übernehmen.
>   - Ein Gerät, das liegen gebliebene Entwürfe nicht selbst verwirft, lässt sich so nicht anbinden, solange sich
>     alle denselben Entwurf teilen.
>   - Lässt sich einmal nicht feststellen, ob der Entwurf weg ist, gilt der Ausgang als unbekannt. Andere Änderungen
>     an diesem Objekt warten dann. Entzüge werden weiter versucht, gelten aber womöglich erst später als bestätigt. Ist
>     für das Gerät keine Höchstdauer belegt, wartet das Objekt, bis der Betreiber das klärt.
>   - Wer die Anbindung baut, muss neun weitere Abläufe testen.
> - **Nein:** Verboten ist ein solcher Entwurf schon heute, und das Lastenheft bleibt, wie es ist. Offen bliebe, was
>   nach
>   einem Abbruch gilt, und kein Test fände den Fehler. Eine angehaltene Änderung könnte später doch wirken.
>
> Die Anbindung an Keycloak ist nicht betroffen, sie kennt keinen Entwurf. Verhält sich ein Gerät nach einem Update
> anders als im Test, schützt die Regel nicht; der Betreiber muss den Nachweis dann erneuern.
>
> **Nicht gelöst** ist das Löschen eines Objekts, in dem fremde Objekte liegen: Sie gehen mit verloren. Das braucht eine
> eigene Entscheidung, bevor die erste Anbindung so etwas löscht. Wir legen dafür eine Aufgabe an. Bis dahin müssen die
> Fachanwendungen, etwa Open NET, solche Löschungen selbst unterlassen; technisch verhindert es nichts.

Im Antworttext an Open NET, nach „nicht `STOPPED`, `REJECTED` oder `RETRYABLE`.“, zusätzlich:

> Fest steht das mit bestätigtem Verwerfen oder wenn belegt ist, dass das Ziel den Entwurf mit dem Ende der Sperre
> selbst
> verwirft. Verliert der Connector eine Sperre, füllt, übernimmt und verwirft er nichts mehr. `lateEffectBound` muss
> auch
> die Zeit umfassen, in der ein stehen gebliebener Entwurf noch wirksam werden kann.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Folge-ADR | nicht nötig. [ADR-0188](../plan/adr/0188-ergebnisse-des-connectors-mit-grund.md) schließt einen Entwurf aus, „den auch ein anderer übernehmen könnte“; unter einer Sperre, die das verhindert, ist das erfüllt. Sein Wortlaut zu SPEC-677 Nr. 9 kennt `UNKNOWN` ohne `PROCEED` schon. [ADR-0172](../plan/adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md) regelt das Zurückhalten, [ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) den Rückruf; keiner sagt etwas über Entwürfe im Ziel. Das gilt auch mit den Wortlauten oben |
| `UNKNOWN` ohne `PROCEED` | widerspruchsfrei: SPEC-677 Nr. 9 a) und die Tabelle in b) führen den Fall mit `RECONCILING` und Nr. 3; `PRV-CT-144` prüft jede Zeile ohne und mit `PROCEED` |
| `STOPPED` | widerspruchsfrei: Nach `STOP` gilt `UNKNOWN`, wenn ein Ausgang unbekannt ist, sonst `STOPPED` |
| Endlosschleife | keine: Jedes `UNKNOWN` zählt als Versuch, nach erschöpften Versuchen folgt `QUARANTINED` |
| Dauerhafter Stillstand | allein ohne belegte Höchstdauer, wie heute bei jedem unbekannten Ausgang; Entzüge laufen nach SPEC-677 Nr. 3 e) weiter. Die Nutzerfrage nennt es jetzt |
| Eigener Rest beim nächsten Lauf | Hält eine alte Sitzung die Sperre noch, ist das Ziel belegt: Der Auftrag wartet ohne Verbrauch und wird gemeldet ([ADR-0201](../plan/adr/0201-warten-auf-ein-belegtes-ziel.md)) |
| Prozessende, getrennte Verbindung | mit (e) und (f) geprüft. Nach einem Prozessende vor `PROCEED` kennt die Bibliothek keinen offenen Aufruf; dort trägt allein das belegte Verhalten des Ziels. Das genügt, weil ein anderes Ziel nicht zulässig ist |
| Selbsttätiges Verwerfen als Voraussetzung | sicher und prüfbar: RFC 6241, 8.3.5.2, sieht es vor, (e) bis (g) messen es am Ziel |
| `notApplicable` | klar für Ziele ohne Entwurf und für (g) „soweit das Ziel das zulässt“; für (h) erst mit E-2 |
| Mutationen | treffend; die zu (b) bis (d) brauchen, wie der Entwurf sagt, ein Ziel, das den Entwurf behält |
| Neutralität | geprüft, ohne Befund: kein Protokoll und kein Produkt im Spezifikationstext |
| Muss die `DELETE`-Lücke jetzt geregelt werden? | nein: Kein vorhandener Connector löscht ein Objekt mit fremden Objekten darin, soweit gelesen, und die Regel braucht eine eigene Entscheidung. Ein Träger ist jetzt nötig (E-4) |
| Decken-Regel, Historie-Zeile | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 3 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Ausnahme hebt Zusage auf · Zusage ohne Prüfform · Ablauf nicht abgedeckt · Offener
Punkt ohne Träger · Restrisiko unvollständig vorgelegt

„Ausnahme hebt Zusage auf“ und „Restrisiko unvollständig vorgelegt“ treten erneut auf. Eine Grenze, die ein Entwurf
„akzeptiert“, ist deshalb jedes Mal gegen das Lastenheft zu halten und steht in der Nutzerfrage. Hier war es allein die
Grenze aus E-1.

## Verdikt

**Blockiert durch E-1 und E-2.** Die Richtung ist richtig, eine Folge-ADR ist nicht nötig; die Wortlaute oben beheben
beide. E-3 im selben Zug, E-4 und E-5 vor der Vorlage an den Nutzer.

Werden die Wortlaute unverändert übernommen, ist keine Nachschau nötig.
