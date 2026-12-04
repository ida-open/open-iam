# Zweitlesen Lastenheft 0.97.0 (Zweig slice-131, 717df6e9)

**Rolle:** Zweitleser w3, gleiche Maschine, anderer Kontext. **Zählung:** 0 HIGH, 4 MEDIUM, 3 LOW, 1 INFO.

# Zweitlesen Lastenheft 0.97.0 (origin/slice-131,
[LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle))

Stand: Commits 717df6e9, eec028ae gegen origin/main. Zeilen = Datei im Stand origin/slice-131.

Wortlaut gegen Slice §1: b), c), e) stimmen mit den Vorschlaegen O-1/O-2/O-3 Option 1 ueberein.
Nichts fehlt, nichts Zusaetzliches im Lastenheft. Keine ADR/Slice/Welle/SPEC/ARC/Hash im Diff.
Neue Textzeilen <= 120; die Historie-Zeile ist lang wie ihre Nachbarn (Tabelle).

## MEDIUM

M-1 Zusage "begrenzt durch die Schutzschwellen" ersetzt durch "zaehlen die Schutzschwellen nicht", zu weit
- quelle: [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e),
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e)
- pfad: spec/lastenheft.md:5193-5196 "verborgener Wert kann wie ein leerer wirken ... das zählen die Schutzschwellen"
- befund: Vorher galt fuer jedes verborgene abgebildete Feld "begrenzt durch die Schutzschwellen". Jetzt steht
  "ein verborgener Wert" allgemein, ohne Einschraenkung auf Enddatum/Austritt; "ihr" hat zwei Bezuege (die
  Eigenschaften, die technische Identitaet).
- fehlerszenario: Ein abgebildetes Feld ist verborgen und wirkt leer.
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e) Aenderungen zaehlt
  das
  Entfernen eines gefuehrten Attributs und eines Eintrittsdatums (Z. 4121-4124) und haelt den Lauf an. Nach
  neuem Wortlaut liest eine Umsetzung "zaehlen nicht" und schliesst den Fall aus der Zaehlung aus; eine andere
  haelt an. Die bestehende Zusage ist fuer abgebildete Felder abgeschwaecht oder zweideutig. Nur der
  ausbleibende Austritt (Verluste zaehlt nur gesetzte/vorgezogene Daten) ist sachlich nicht erfasst.
  Slice §1 O-2 begruendet die Aussage nur fuer `endDate`.
- verifizierbar: nein (Lesart)
- klasse: Abschwaechung einer Zusage durch zu allgemeinen Ersatzsatz
- [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e) bleibt erreichbar
  ([LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) a) "Es gelten die Regeln von
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)", d) nennt es); der
  direkte
  Verweis aus 53 e) entfaellt. Das ist konsistent, solange M-1 nicht als Aufhebung gelesen wird.

M-2 "fehlt eine Eigenschaft" gegen "verborgener Wert": Abgrenzung offen, kein Akzeptanzkriterium
- quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e), Akzeptanzkriterien
  (Slice §1 O-2)
- pfad: spec/lastenheft.md:5193-5196 "fehlt eine dieser Eigenschaften, scheitert der Lauf"
- befund: Zwei Faelle stehen nebeneinander: Eigenschaft fehlt (Lauf scheitert) und Wert verborgen (wirkt leer,
  Lauf laeuft). Das Lastenheft sagt nicht, welcher Fall eintritt, wenn die Identitaet ein Feld nicht lesen darf
  und die Schnittstelle es weglaesst bzw. leer liefert. Die neue Zusage "scheitert" hat keinen Fall; das
  Negative-Kriterium (Z. 5213-5216) prueft nur das Kennzeichen des Bewerbers.
- fehlerszenario: Enddatum nicht lesbar. Umsetzung A scheitert, Umsetzung B liefert still "kein Austritt";
  beide sind lastenheftkonform, B laesst Austritte ausbleiben. Fuer Klasse und Vorrang-Kennzeichen steht
  ebenso kein Fall, der das Scheitern prueft.
- verifizierbar: nein
- klasse: Zusage ohne Kriterium; zwei Lesarten

M-3 O-3 ohne Akzeptanzkriterium, "Tag des Laufs" ohne Zeitpunkt
- quelle: [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) (Z. 2591),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) a)
- pfad: spec/lastenheft.md:5171 "Der Tag des Laufs ist der Kalendertag in der"
- befund: Neue Zusage (Zone der Installation) ohne Boundary-Fall; es steht nicht, ob der Tag bei Beginn oder
  zum Lesezeitpunkt des Laufs gilt.
- fehlerszenario: Installation in UTC+13, Lauf kurz nach lokaler Mitternacht: Enddatum = heutiger lokaler Tag.
  UTC-Tag fuehrt "beendet" gegenueber lokalem Tag anders; ein Lauf ueber Mitternacht teilt Personen auf zwei
  Tage. Kein Fall faengt eine Umsetzung mit UTC statt Installationszone.
- verifizierbar: nein
- klasse: Zusage ohne Kriterium

M-4 Versionszaehler 0.97.0 kollidiert mit origin/slice-129
- quelle: Lastenheft-Kopf/Historie, Slice §4
- pfad: spec/lastenheft.md "**Version:** 0.97.0" und Historie "| 0.97.0 | 2026-12-03 | SAP SuccessFactors"
- befund: `git diff origin/main origin/slice-129 -- spec/lastenheft.md` zeigt ebenfalls Kopf 0.97.0 und eine
  Historie-Zeile 0.97.0 ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)) an
derselben Stelle (nach 0.96.0). Beide Zweige aendern dieselbe
  Kopfzeile und das Tabellenende.
- fehlerszenario: Der zweite Merge hat zwei Textkonflikte; wird er als "beide behalten" geloest, stehen zwei
  Zeilen 0.97.0 in der Historie, und der Kopf nennt eine Version fuer zwei Aenderungen. Slice §4 nennt den
  Koordinator, aber §6 fuehrt das Risiko nicht, und die DoD-Zeile "Kopf traegt die naechste Version" ist
  abgehakt, obwohl die Nummer offen ist.
- verifizierbar: ja (git merge-tree)
- klasse: Versionszaehler-Kollision zwischen Zweigen

## LOW

L-1 Aufzaehlung der Auswahl-Eigenschaften nicht abschliessend gekennzeichnet
- pfad: spec/lastenheft.md:5191 "(Kennzeichen und Klasse des Beschäftigungsverhältnisses, Enddatum,"
- befund: Die Klammer nennt die Eigenschaften der Auswahl; das Kennzeichen des Bewerbers
  ([LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) d), Z. 5213)
  ist ebenfalls Auswahl-Eigenschaft und steht nicht darin. "Kennzeichen des Beschaeftigungsverhaeltnisses"
  und "Kennzeichen des Bewerbers" sind nicht eindeutig getrennt.
- szenario: Umsetzung liest die Klammer als abschliessend und behandelt Bewerber-Kennzeichen als nicht von e) erfasst.
- verifizierbar: nein; klasse: Vollstaendige Zuordnung (Liste)

L-2 Zeilenumbruch in c) nach Einfuegung
- pfad: spec/lastenheft.md:5172 "Zeitzone der Installation. Solange die Person ein nicht beendetes, auch künftiges,"
- befund: Zeile deutlich kuerzer als der Umbruch der Folgezeilen (Einschub ohne Neuumbruch). Kein Verstoss gegen 120.
- verifizierbar: ja (Doku-Gate liest nur Obergrenze); klasse: Umbruch nach Einschub

L-3 Slice §1 und §4 widersprechen sich zur Nummer; Stand-Angabe veraltet
- pfad: Slice-Datei "hier steht keine Nummer" (§1) gegen "der Kopf trägt 0.97.0" (§4); §4 "Stand 0.93.0"
- befund: §1 sagt, der Plan nenne keine Nummer; §4 nennt 0.97.0. §1/§4 fuehren als Stand 0.93.0, der Kopf
  war schon 0.96.0.
- verifizierbar: nein; klasse: Stand im Plan nicht fortgeschrieben

## INFO

I-1 Konsistenz mit Nachbarn, ohne Befund
- [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) a)/b) (Zeitzone wie
  Rueckkehrdatum, [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) "Zeitzone der
  Installation", Default UTC, Z. 2591):
  O-3-Satz stimmt dazu. Der "Eintritt vom vorrangigen Verhaeltnis" passt zu
[LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) b) (PLANNED, kuenftiges
  Eintrittsdatum) und zu
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) h).
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), Glossar (Z. 6429) und §1-Kurzfassung (Z. 51) sagen
nichts
  Gegenlaeufiges. [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) e)
"Kreislauf" (Eintrittsdatum aus SF) unberuehrt.
- Historie-Zeile: vier Zellen wie alle Nachbarzeilen (Verweis "—"), Datum 2026-12-03, nennt nur
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle).
- Akzeptanzkriterium O-1: das bestehende Boundary "mehrere Beschaeftigungsverhaeltnisse" (zwei laufende ohne
  vorrangiges, "unterscheiden sich in einem abgebildeten Feld") deckt die Abweisung bei verschiedenem Beginn
  nicht ausdruecklich; als Pflichtfall der Spezifikation ausreichend, im Lastenheft nur sinngemaess.
- DoD-Zeilen "make docs-check und make gates gruen" im Slice offen; nicht geprueft (keine make-Targets).

## Geprueft, ohne Befund
- Decken-Regel (spec/lastenheft.md Diff): ohne Befund.
- Wortlaut b), c), e) gegen Slice §1: ohne Befund.
- docs/plan/planning/in-progress/slice-131-*.md DoD, §4: nur L-3, M-4.

## Zaehlung
HIGH 0 · MEDIUM 4 · LOW 3 · INFO 1 (I-1 mit Unterpunkten)

