# ADR-0167: Ende des Wartens auf eine Neuberechnung bei fremder Änderung

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), allein in Nr. 4
der Satz „Auf eine Neuberechnung aus der eigenen Schreibung oder aus einer Aktivierung wartet der Schritt, außer sie
steht in Quarantäne oder überschreitet die Grenze ihrer Prüfung.“ Er erhält eine dritte Ausnahme. Alles Übrige gilt
fort.

**Bezug:** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) f), g), h) und l),
[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) — teilweise abgelöst, siehe
`Supersedes`,
[ADR-0166](0166-urheber-der-folgen-und-grenzen-am-vermerk.md)

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a) (4) und h),
[SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz),
[SPEC-386](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Ein Prozess schreibt eine Angabe und liest danach ein Attribut K, das aus ihr berechnet wird. Trägt K einen Vermerk, ist
sein Wert unbestimmt, bis die Aufgabe des Vermerks ihn klärt. Der Schritt wartet deshalb auf sie, auch auf eine
jüngere Aufgabe, die an ihre Stelle trat. Jede Änderung einer Angabe, die der Vermerk führt, legt eine solche jüngere
Aufgabe an.

Daraus folgt eine Lücke: Der Prozess soll eine Rolle von U beenden, wenn K „nein“ ergibt. U darf eine andere Angabe
ändern, die in K eingeht. Schreibt U sie fortlaufend, steht bei jedem Durchlauf eine Aufgabe aus, und die Rolle bleibt,
solange U weiterschreibt. Es genügt, denselben Wert eines pseudonymisierten Attributs erneut zu schreiben.

[ADR-0164](0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) will gerade das verhindern: Die
betroffene Person soll ihren Entzug nicht selbst abwenden. Ihre Nr. 4 kennt aber nur zwei Ausnahmen vom Warten.

## Entscheidung

Wir wählen **das begrenzte Warten bei fremder Änderung**: Hält eine fremde Änderung die Neuberechnung in Gang, wartet
der Schritt höchstens, bis das Backoff seine Höchstwartezeit erreicht. Danach gilt die Regel für offene Positionen.

1. **Ausnahme.** Der Schritt wartet auf die Aufgabe des Vermerks eines Attributs nicht länger, wenn beides zutrifft:
   - Das Backoff des Durchlaufs erreicht vor dem Jitter die Höchstwartezeit. Mit den festgelegten Werten ist das der
     neunte Durchlauf, nach rund achteinhalb Minuten.
   - Der Vermerk trägt einen fremden Beitrag, der jünger ist als die eigene Schreibung und nach Beginn des Wartens
     entstand. Auch ein Beitrag mit `sameValue` zählt.
2. **Ohne solche Änderung** wartet der Schritt weiter ohne Höchstzahl. Das gilt auch für die gewöhnlichen Aufträge aus
   der eigenen Schreibung oder einer Aktivierung: Ihre Zahl wächst durch fremde Änderungen nicht.
3. **Nachweis.** Der erste wartende Durchlauf erhöht den Rechtezähler und hält den Stand davor an der Instanz fest.
   Jünger ist ein Beitrag mit höherer `revision`. Er ist sicher fremd, denn die Instanz schreibt nicht, während sie
   wartet. Eine einzelne Änderung zwischen eigener Schreibung und Beginn des Wartens zählt nicht: Sie hält die
   Neuberechnung nicht fortlaufend auf.
4. **Folge.** Das Attribut gilt als fremd geändert. Auf O ist es offen, soweit nicht nach ADR-0164 Nr. 4 der Wert der
   Ereignisversion gilt. N ergibt keinen Befehl, wenn es das unbestimmte Attribut liest; das ist kein gescheiterter
   Versuch. Ergibt O einen Entzug oder kommt dort im Zweifel einer in Betracht, wirkt er nach ADR-0164 Nr. 6, im Zweifel
   mit `REVOKED_IN_DOUBT`. Sonst endet die Instanz mit `FAILED`, mit Folgeinstanz nach den bestehenden Regeln. Eine
   Zuweisung oder eine andere Änderung entsteht daraus nie.
5. **Eigene Vorteile.** Die Urheber aller Beiträge des Vermerks zählen für O und N. Beendet der Entzug ein Verbot,
   greift die Prüfung auf eigene Vorteile auch gegen die Urheber der fremden Beiträge. Weist sie ihn ab, wirkt nichts.

**Prüfung gegen das Lastenheft.** [LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) lässt den
Entzug zu, wenn nach dem Auslöser außerhalb der Verarbeitung etwas geändert wird und sich deshalb nicht mehr feststellen
lässt, was sie sonst ergeben hätte. Wir lesen das so, dass es auch gilt, wenn die Änderungen die Feststellung über die
Frist hinaus aufhalten. Diese Lesart nimmt an, wer die ADR annimmt. Trägt sie nicht, braucht die Ausnahme zuerst einen
Satz im Lastenheft.

## Verglichene Alternativen

| Wahl | Dafür | Dagegen |
|---|---|---|
| **Nach der Frist im Zweifel entziehen, nur bei fremder Änderung** (gewählt) | Die betroffene Person kann den Entzug nicht aufhalten; nach einer einzelnen Änderung wirkt meist das berechnete Ergebnis | Ein Dritter kann einen Entzug auslösen; ein weiteres Feld an der Instanz |
| Weiter unbegrenzt warten (nichts tun) | Es wirkt stets das berechnete Ergebnis; kein Bau | Die betroffene Person behält die Rolle, solange sie weiterschreibt; sichtbar allein an Zähler und Logeintrag |
| Nach der Frist ohne Entzug enden | Niemand verliert ein berechtigtes Recht | Die betroffene Person wendet den Entzug endgültig ab, mit wenigen Minuten Schreiben; schlechter als Warten |
| Nur auf Aufgaben der eigenen Schreibung warten | Einfach; keine Frist | Nach der ersten fremden Änderung liest der Schritt ein unbestimmtes Attribut, verbraucht seine Versuche und endet mit `FAILED`; schon eine kurze Störung verhindert den Entzug |
| Wie gewählt, die eigene Schreibung über Versionsbelege bestimmen | Kein Feld an der Instanz | Relationen haben keine lesbare Historie; ob die Instanz sie selbst schrieb, ist am Beitrag nicht erkennbar |

## Konsequenzen

- Die Prozessinstanz erhält ein optionales Feld und eine Spalte. Fehlt es im Bestand, setzt es der nächste wartende
  Durchlauf.
- Der erste wartende Durchlauf sperrt den Rechtezähler einmal ausschließlich.
- Voraussetzung im Bau sind der Entzug im Zweifel, die offenen berechneten Attribute auf O und die Aufgabe des Vermerks.
  Bis dahin wartet der Schritt ohne Ende; ein Recht entsteht daraus nicht.
- Die Spezifikation ändert sich erst mit der Annahme. Der Wortlaut steht unter „Entwurf für die Spezifikation“.

**Hingenommene Bedrohungen.**

| Bedrohung | Warum hingenommen | Neu zu prüfen, wenn |
|---|---|---|
| Ein Dritter darf eine Angabe ändern, die in K eingeht. Durch laufendes Ändern hält er die Neuberechnung auf und löst einen Entzug bei U aus, den das berechnete Ergebnis nicht ergäbe. | Er muss die Angabe ohnehin ändern dürfen, gewinnt dadurch kein Recht, und jede Änderung und der Entzug mit Grund stehen im Audit. Ohne den Entzug könnte U dasselbe zum eigenen Schutz tun. ADR-0164 nimmt denselben Preis schon bei einer einzelnen Änderung hin | der erste Trigger unten eintritt |
| Die Neuberechnung steht aus einem anderen Grund lange aus, etwa weil die Policy nicht erreichbar war. Eine einzelne harmlose Änderung in dieser Zeit genügt dann für den Entzug im Zweifel. | Woran die Neuberechnung hängt, kann der Schritt nicht sicher trennen. Es entsteht kein Recht | wie oben |

Eine Folgeinstanz stellt das Recht nur wieder her, wenn K inzwischen bestimmt ist und die Person nicht selbst als
Urheber zählt. Sonst hilft eine neue Zuweisung.

## Entwurf für die Spezifikation

Nicht eingetragen; gilt erst mit der Annahme.

**SPEC-401 Nr. 4 a) (4) „Warten“, am Ende:**

> Auf die Aufgabe eines Vermerks wartet der Schritt außerdem nicht länger, wenn das Backoff dieses Durchlaufs vor dem
> Jitter die Höchstwartezeit erreicht (SPEC-166) und der Vermerk einen Beitrag trägt, dessen `revision` höher ist als
> `deferralRevision` (SPEC-124), auch einen mit `sameValue`. Ein solcher Beitrag ist fremd, denn die Instanz schreibt
> nicht, während sie wartet. Fehlt er, wartet der Schritt weiter; ebenso, solange für dieses Attribut ein gewöhnlicher
> Auftrag aus der eigenen Schreibung oder der Aktivierung aussteht oder er auf ein weiteres Attribut wartet. Sonst gilt
> für das Attribut eine fremde Änderung als festgestellt, ohne weiteren Beleg nach (5), und die `causes` der Beiträge
> des Vermerks zählen für beide Kandidaten. Liest N das unbestimmte Attribut, ergibt N keinen Befehl; das ist kein
> gescheiterter Versuch. O wirkt dann allein, wenn sein nächster Befehl `END_ASSIGNMENT` oder `DELETE_RELATION` ist oder
> nach (5) ein Entzug im Zweifel gilt, jeweils nach der Prüfung nach d); sonst gilt der letzte Punkt von (5). Liest N
> das Attribut nicht, gelten (5) und c) unverändert.

**SPEC-124, Feld `deferralRevision?` nach `stepDeferrals`:**

> `deferralRevision` nennt den Stand des Rechtezählers (SPEC-386 Nr. 6) vor dem Beginn des Wartens auf die Aufgabe eines
> Vermerks. Der erste Durchlauf, der so wartet und das Feld leer findet, erhöht den Zähler und setzt es auf den Stand
> davor. Es entfällt, sobald `stepDeferrals` auf 0 geht. Der Durchlauf, der das Warten nach SPEC-401 Nr. 4 a) (4) wegen
> einer fremden Änderung beendet, erzeugt den Logeintrag mit `code` gleich `RECALCULATION_PENDING`; in
> `blf.process.step.deferred` zählt er nicht, denn er wird nicht wiederholt.

**SPEC-386 Nr. 6, in der Aufzählung der erhöhenden Transaktionen:**

> der erste Durchlauf eines Prozessschritts, der auf die Aufgabe eines Vermerks wartet (SPEC-124),

**SPEC-401 Nr. 4 h), neuntens (aus „Acht weitere Fälle“ wird „Neun weitere Fälle“):**

> Neuntens ist der Aufbau wie in achtens, und U ändert nach Beginn des Wartens vor jedem Durchlauf eine andere Angabe,
> die `k` liest, einmal mit neuem und einmal mit demselben pseudonymisierten Wert: Im neunten Durchlauf endet die Rolle
> von U mit `REVOKED_IN_DOUBT`. Ändert statt U ein Dritter V die Angabe, endet sie ebenso, und V erhält nichts.
> Ändert niemand etwas, wartet der Schritt auch nach dem neunten Durchlauf. Beendet der Entzug ein Verbot zu Gunsten von
> V, weist die Prüfung ihn ab: `FAILED`, keine Wirkung.

Mit der Annahme gleicht derselbe Commit in SPEC-124 den Satz „am Schritt ändert sich dadurch nichts“ und die Spalten der
Prozessinstanz an.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| SPEC-401 Nr. 4 h) neuntens: Person verzögert den eigenen Entzug | U schreibt laufend, mit neuem und mit demselben Wert: Entzug im neunten Durchlauf mit `REVOKED_IN_DOUBT`, vorher Warten. Rot, wenn der Schritt weiter wartet, ohne Entzug endet, früher entscheidet oder `sameValue` nicht zählt | `make test`, `make e2e-embedded` |
| Ebenda: Dritter löst einen fremden Entzug aus | V schreibt laufend: Entzug bei U mit Grund im Audit, V gewinnt nichts. Rot, wenn verlangt wird, dass U selbst geändert hat, oder der Grund fehlt | `make test`, `make e2e-embedded` |
| Keine Änderung nach Beginn des Wartens; Änderung allein davor | Der Schritt wartet über den neunten Durchlauf hinaus. Rot, wenn die Frist allein genügt | `make test` |
| Eine Änderung nach Beginn, die Aufgabe wird vor der Frist fertig | Das berechnete Ergebnis wirkt. Rot, wenn die erste fremde Änderung das Warten beendet | `make test` |
| Entzug beendet ein Verbot zu Gunsten von V | `FAILED`, keine Wirkung. Rot, wenn die Urheber der fremden Beiträge fehlen | `make test` |
| Als nächster Befehl kommt allein eine Zuweisung in Betracht | `FAILED`, keine Rolle. Rot, wenn O sie vergibt | `make test` |
| Fremde Änderung an einer Angabe, die den Rechtezähler nicht erhöht | zählt als jünger. Rot, wenn der erste wartende Durchlauf den Zähler nicht erhöht | `make test` |
| Speichervertrag und Upgrade | Das Feld und sein Fehlen kommen unverändert zurück. Rot, wenn Fehlen als 0 gelesen wird | `make contract-test`, `make integration-test` |

## Re-Evaluierungs-Trigger

- Ein Audit-Ereignis `PROCESS_STEP_SELECTION` trägt `REVOKED_IN_DOUBT`, zu Instanz und Schritt gibt es
  den Logeintrag `RECALCULATION_PENDING`, und die Zuweisung wird danach von Hand wieder angelegt: Dann ist zu prüfen, ob
  die Frist zu kurz ist oder Dritte den Entzug missbrauchen.
- Die Werte des Backoffs in SPEC-166 ändern sich; an ihnen hängt die Frist.
- Das Lastenheft regelt neu, wann eine Verarbeitung im Zweifel entziehen darf.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-23 | Proposed | F-3 im [Review](../../reviews/2026-12-23-plan-start-gleicher-wert-warten-wiederholung-review.md); der Verweis verfällt mit seinem Ziel |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
