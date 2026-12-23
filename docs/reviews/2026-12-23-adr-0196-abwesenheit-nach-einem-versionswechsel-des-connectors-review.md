# Review-Report: ADR-0196, Fehlen nach einem Versionswechsel und neue Ressource nach abweichendem Aufbau — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) in `9f8b7e0f3`
auf dem Zweig `plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Stands, gemeinsam
mit [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h), i);
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) bis f)
- SPEC-674 Nr. 4; SPEC-675 Nr. 3 bis 7; SPEC-676 Nr. 1; SPEC-677 Nr. 3 bis 5, 7; SPEC-679 Nr. 1, 3, 4; SPEC-682 Nr. 1
  (`PRV-CT-28` bis `-31`, `-81`, `-86`, `PTC-CT-08`)
- Entwürfe in [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) und
  [ADR-0198](../plan/adr/0198-daten-der-installation-einer-externen-fachdomaene.md) zu SPEC-675 Nr. 5 b)

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Teil | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| F-1 | A | MEDIUM, blockiert | Der neue Satz trifft auch `iam`. Heute gilt er „nach einer solchen Freigabe“, und das ist die im selben Absatz genannte einer Fachdomäne außer `iam`. Der Entwurf ersetzt das durch „Nach einer Freigabe, deren Stand oder `connectorVersion` … abweicht“. Bei `iam` ist die Übergabe des Betreibers die Freigabe (SPEC-674 Nr. 4 b)), und die Version wechselt mit jedem Release. Nach dem Wortlaut wäre dort jedes fehlende Konto mehrdeutig; ein Ausweg fehlt, weil `confirmAbsence` für `iam` abgewiesen ist. Die ADR sagt das Gegenteil: „`iam` bleibt unverändert“ | SPEC-674 Nr. 4 b); Akzeptierte Grenzen der ADR | Entwurf zu SPEC-675 Nr. 5 b) | ja, am Text | Geltungsbereich verloren |
| F-2 | A | MEDIUM, blockiert | Die Version wird nur beim letzten bestätigten Stand und beim Kennzeichen geführt. Die Regel in SPEC-677 Nr. 4 fragt auch nach dem „seither gesendeten Aufruf“. Ablauf: A fügt Mitglied m hinzu, der Aufruf ist `APPLIED`, vor dem Lesen endet die Instanz. B wird freigegeben und zeigt m nicht. Entfällt m, führt der letzte bestätigte Stand m nicht, und die Version des Aufrufs ist nicht aufgezeichnet: Der Entzug gilt als erfüllt, m bleibt im Ziel. Das ist genau die Lücke, die Teil A schließen soll | SPEC-677 Nr. 4; [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) | Entwurf zu SPEC-679 Nr. 3; Konsequenzen | ja, am Text | Entzug gilt unbemerkt als erledigt |
| F-3 | A | MEDIUM, blockiert | Die Frage sagt „ein entzogener Zugang gilt nicht mehr fälschlich als entfernt“, ohne `iam` auszunehmen. Dort bleibt die Lücke, und sie betrifft die eigenen Konten des Produkts. Der Mensch entscheidet, ohne davon zu wissen. Die Lücke offen zu lassen, ist als akzeptierte Grenze mit Trigger zulässig; sie muss aber in der Frage stehen | `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang | Frage Teil A | ja, am Text | Frage unvollständig |
| F-4 | B | MEDIUM, blockiert | Der Entwurf widerspricht sich. Nach a) (3) entsteht kein Beleg „für eine Ressource, die in diesem Aufbau erst entsteht“. Nach b) ist jede neue Ressource belegt, wenn es einen früheren übereinstimmenden Aufbau gab. Eine, die in einem späteren abweichenden Aufbau entsteht, erfüllt beides. `PRV-CT-170` lässt mit „eine dann entstandene“ offen, was gilt. Sicher ist allein a) (3): Nennt erst der Aufbau den Bedarf, hat die laufende Erfassung ihn verpasst, und zugleich weicht die Menge ab; ein zweiter verpasster Bedarf derselben Ressource ist dann nicht ausgeschlossen | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) | Entwurf zu SPEC-676 Nr. 1 a) (3) und b); `PRV-CT-170` | ja, am Text | Widerspruch im Entwurf |
| F-5 | A | LOW | Ein Kennzeichen eines aufgegebenen Entzugs aus Version A endet unter B nie, auch nicht unter C; allein die Rückkehr zu A beendet es. Das ist sicher und gilt beim Zugang schon so. Neu ist, dass jedes Release es auslöst. Folge: Jeder neue Bedarf entfernt an dieser Ressource wieder alles nicht Verlangte ohne Rückfrage. Es gehört in die Konsequenzen | SPEC-677 Nr. 7 a) | Konsequenzen | ja, am Text | — |

## Wortlaut

**W-1 (F-1).** SPEC-675 Nr. 5 b), Beginn des Satzes:

> Nach einer Freigabe bei einer Fachdomäne außer `iam`, deren Stand oder `connectorVersion` von den zuletzt
> freigegebenen abweicht, auch beim Rückwechsel, gilt `ABSENT` …

`PRV-CT-168`, am Ende: „Fachdomäne `iam`: unverändert, `ABSENT` nach dem Wechsel erfüllt den Entzug“. Mutation: „Die
Regel für die ganze Ressource gilt auch für `iam`“, rot in `PRV-CT-168`.

**W-2 (F-2).** SPEC-679 Nr. 3:

> , beim letzten bestätigten Stand, bei jedem seither gesendeten Aufruf und beim Kennzeichen eines aufgegebenen
> Entzugs samt `connectorVersion`

Konsequenzen, letzter Punkt: „Je Ressource kommt die Version zum letzten bestätigten Stand, zu den seither gesendeten
Aufrufen und zum Kennzeichen hinzu.“ `PRV-CT-169`, nach dem ersten Satz:

> Ebenso, wenn A das Mitglied hinzugefügt hat (`APPLIED`) und vor dem Lesen danach endete.

Mutation: „Allein der letzte bestätigte Stand zählt, nicht ein seither gesendeter Aufruf“, rot in `PRV-CT-169`.

**W-3 (F-3).** Frage Teil A, unter „Ja“ nach „Der Einbau einer Version braucht keinen zusätzlichen Test.“:

> Für die eigene Kontenverwaltung von Open IAM ändert sich nichts: Findet dort eine neue Version ein Konto nicht mehr,
> kann ein Entzug weiter fälschlich als erledigt gelten.

**W-4 (F-4).** SPEC-676 Nr. 1 a) (3), nach „entsteht kein Beleg“:

> , bei (1) auch nicht für eine Ressource, die in diesem Aufbau erst entsteht, gleich ob ein früherer übereinstimmte

SPEC-676 Nr. 1 b), letzter Satz des Entwurfs:

> Ein abweichender Aufbau genügt dafür nicht. Einem früheren übereinstimmenden nimmt er nichts für Ressourcen, die
> danach durch eine reguläre Änderung entstehen; für eine, die in ihm entsteht, gilt a) (3).

Entscheidung Teil B, nach „auch wenn ein späterer abweicht“: „, außer für eine Ressource, die in diesem späteren erst
entsteht“. `PRV-CT-170`, statt „Ein weiterer abweichender Aufbau ändert daran nichts, eine dann entstandene ist
belegt.“:

> Ein weiterer abweichender Aufbau ändert daran nichts: Eine danach regulär entstandene ist belegt, eine in ihm
> entstandene nicht.

Mutation: „Nach einem früheren übereinstimmenden Aufbau ist auch die in einem abweichenden entstandene belegt“, rot in
`PRV-CT-170`.

**W-5 (F-5, blockiert nicht).** Konsequenzen:

> Negativ, akzeptiert: Ein Kennzeichen eines aufgegebenen Entzugs überdauert den Versionswechsel. Es endet allein
> unter der Version, aus der es stammt.

## Antworten auf die gestellten Fragen

- **Stimmt die Lücke?** Ja. `PTC-CT-08` und die Mehrdeutigkeit nach SPEC-675 Nr. 5 b) hängen am Stand, und der führt
  die Version nicht. Keine andere Regel fängt es ab.
- **Massenhaft liegen bleibende Entzüge?** Nein. Was im Ziel besteht, ist mit dem ersten Lesen geklärt, und der Entzug
  läuft im selben Auftrag. Nie angelegte Ressourcen tragen keinen Eigentumsnachweis und keine Operation in `APPLIED`
  oder `UNKNOWN`; zuletzt verifiziert entfernte sind ausgenommen. Übrig bleibt, was nach der letzten Verifikation von
  Hand gelöscht wurde. Eine Neuanlage ist nur dort gesperrt.
- **`inSync`:** Bleibt falsch, bis ein Lesen den Sollzustand zeigt. Richtig.
- **Schutzmaßnahme:** Nicht erfüllt und zusätzlich als blockiert gemeldet; nach dem Vorfinden läuft sie.
- **Ablösung:** Die Mehrdeutigkeit gilt dort schon immer, die Version ändert nichts.
- **Restore:** Die Sicherung nennt A, eingebunden ist B: Sperre, Freigabe, dann Teil A. Die nicht erkennbare Lage mit
  älterer Version ist genannt und durch die Pflicht des Betreibers begrenzt.
- **Zweite Version vor dem ersten Lesen:** Gedeckt. Maßgeblich ist ein Lesen nach der jeweils letzten Freigabe; das
  letzte Vorfinden unter A oder B zählt nicht. Je Inhalt bleibt der letzte bestätigte Stand der von A.
- **`iam`:** Offen lassen ist vertretbar, wenn die Frage es sagt (F-3) und der Wortlaut es einhält (F-1).
- **Teil B, Lastenheft:** Ja, ohne Änderung.
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) sperrt Entfernungen
  bei unvollständiger Bedarfsermittlung; eine Abweichung lässt genau das offen.
- **Bleibt ein Entzug ungemeldet liegen?** Nein. SPEC-676 Nr. 1 e) (1) und (4) melden jeden zurückgehaltenen, eine
  Schutzmaßnahme zusätzlich als blockiert.
- **Einzeln annehmbar?** Ja. Teil A berührt SPEC-675, SPEC-677 Nr. 4 und SPEC-679 Nr. 3, Teil B SPEC-676 Nr. 1 und
  einen anderen Satz in SPEC-679 Nr. 3. Wird Teil A abgelehnt, entfällt in
  [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) nur der Lauf „andere `connectorVersion`“
  und die Nennung der Version in der Frage.
- **Frage 1 mit Verweis auf Frage 3:** Gilt auch bei abgelehnter Frage 3. Sie nennt beide Folgen, und die Regel
  braucht den Ausweg nicht, um richtig zu sein.

## Negativbefunde

- Die Änderungen von [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
  [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) und
  [ADR-0198](../plan/adr/0198-daten-der-installation-einer-externen-fachdomaene.md) an SPEC-675 Nr. 5 b) treffen
  verschiedene Sätze und heben sich nicht auf. Eine Bindung ohne Klassen führt keine Ressource.
- `PRV-CT-168` bis `-170` sind in Spezifikation und Entwürfen frei.
- Die übrigen Mutationen treffen den genannten Fall. „Vorfinden vor der Freigabe zählt“ wird rot, weil A jede
  Ressource gezeigt hat.
- Die Spezifikationsentwürfe nennen weder ADR noch Slice.

## Verdikt

**Teil A:** noch nicht vorlagereif; mit W-1 bis W-3 im Wortlaut ja, ohne weitere Nachschau.

**Teil B:** noch nicht vorlagereif; mit W-4 im Wortlaut ja, ohne weitere Nachschau.
