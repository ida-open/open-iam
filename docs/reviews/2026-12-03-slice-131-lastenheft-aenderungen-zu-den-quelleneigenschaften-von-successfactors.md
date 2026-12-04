# Review-Report: slice-131-lastenheft-aenderungen-zu-den-quelleneigenschaften-von-successfactors — 2026-12-03

**Review-Art:** Design (Lastenheft-Änderung, Wortlaut gegen Plan, Freigabe und Spec-Straten).

**Gegenstand:** `git diff origin/main...slice-131` (Zweig `slice-131`, Commits 717df6e9 und eec028ae, nach dem Rebase
auf `main` 0261acca und 6364ba71); [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle)
b), c), e), Lastenheft 0.96.0 nach 0.97.0.

**Skill:** `.harness/skills/reviewer.md` @ Version 9
**Modell:** Sonnet 5.5 · **Datum:** 2026-12-03

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link (`v7.0.0` · `regelwerk/<datei>.md` §<Abschnitt>). Ein
> `pfad`-Feld auf den **geprüften Gegenstand** zitiert den Stand des Laufs und darf ihn festhalten.

**Vorbehalt:** gleiche Maschine, anderer Kontext (Modul 8). Keine Einschätzung des Implementers ist ungeprüft
übernommen: Der Wortlaut ist Zeichen für Zeichen gegen die Vorschläge in §1 des Plans gelesen, die Widerspruchssuche
läuft mit `grep` und Lesen über Lastenheft und Spezifikation. Gefahren: `.harness/state/bin/d-check` (0 Befunde),
Zeilenlänge der hinzugefügten Zeilen. Nicht gefahren: `make gates` (kein Code im Diff; Sache des Verifiers).

**Eingangs-Kontext:**

- Slice `slice-131` (§1 O-1 bis O-3, §2, §3, §4, §6) einschließlich der Entscheidung des Operators in §4 (Freigabe
  „126–129, 131“ vom 2026-12-03, Option 1 je Punkt)
- [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)
- [SPEC-506](../../spec/specification.md#spec-506--quell-adapter-für-sap-successfactors),
  [SPEC-507](../../spec/specification.md#spec-507--connector-für-sap-successfactors),
  [SPEC-358](../../spec/specification.md#spec-358--port-der-führenden-quelle-und-csv-adapter),
  [SPEC-450](../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen), `SPEC-231`,
  `THR-061`, `SF-E2E-018`, `SF-E2E-019` (nur lesend, nicht geprüft, soweit sie nicht widersprechen)
- `AGENTS.md` §3.3, §3.4, §3.5

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**; Quelle der Form:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der alte Satz sagte, ein verborgenes **abgebildetes** Feld wirke wie ein leeres, „begrenzt durch die Schutzschwellen“; das stimmt, denn ein leerer Wert entfernt das Attribut und zählt unter den Änderungen ([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e)). Der neue Satz spricht von „Wert“ ohne Einschränkung auf das Enddatum, und „das“ bezieht sich auf den Austritt oder auf den ganzen Vorgang; in der zweiten Lesart sind verborgene abgebildete Felder und verborgene Auswahl-Eigenschaften (`isECRecord`, `assignmentClass`: die Person fiele aus der Grundmenge und zählte als verschwunden) ausdrücklich nicht mehr begrenzt, obwohl sie es sind. | [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e), [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e) | `spec/lastenheft.md` · „ein ihr verborgener Wert kann wie ein leerer wirken und einen Austritt ausbleiben lassen, das zählen die Schutzschwellen nicht“ | nein (Lesart) | Ersatzsatz nimmt eine bestehende Begrenzung nicht mit und ist weiter gefasst als seine Begründung |
| F-2 | MEDIUM | Die Aufzählung benennt die Eigenschaften der Auswahl; „Kennzeichen des Beschäftigungsverhältnisses“ ist `isECRecord`, das Kennzeichen des Bewerbers (`hiringNotCompleted`, [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) a) und das Kriterium „… das Kennzeichen des Bewerbers nicht lesen darf“) fehlt, obwohl die Spezifikation es mit denselben Rechten und derselben Folge (Lauf scheitert) führt. Das Wort „Kennzeichen“ trägt im selben Abschnitt zwei Gegenstände. | [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e), Akzeptanzkriterium „Negative (Bewerber und ohne Employee Central)“; `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium (Listen vollständig, Prüffrage Vollständige Zuordnung des Skills) | `spec/lastenheft.md` · „(Kennzeichen und Klasse des Beschäftigungsverhältnisses, Enddatum, Kennzeichnung als vorrangig)“ | nein | Aufzählung unvollständig gegenüber der Gegenstelle im selben Abschnitt |
| F-3 | MEDIUM | Keines der Akzeptanzkriterien (ab „Akzeptanzkriterien:“) prüft die Zone des Tags des Laufs, das Scheitern bei fehlender fester Eigenschaft (das Kriterium „Negative (Teilbestand)“ nennt nur ein abgebildetes Feld) oder den Eintritt vom vorrangigen Verhältnis bei zwei laufenden ohne vorrangiges (das Kriterium „Boundary (mehrere Beschäftigungsverhältnisse)“ nennt allgemein „ein abgebildetes Feld“, das Eintrittsdatum nicht ausdrücklich). `SF-E2E-018` und `SF-E2E-019` tragen die Fälle allein in der Spezifikation. | [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) (Akzeptanzkriterien), Skill §Spec-Review Prüffrage 4 | `spec/lastenheft.md` · „Der Tag des Laufs ist der Kalendertag in der Zeitzone der Installation.“ und „fehlt eine dieser Eigenschaften, scheitert der Lauf“ | nein | Neue Zusage ohne Kriterium im Lastenheft |
| F-4 | LOW | Mit 0.97.0 nennt das Lastenheft die Zone; die Spezifikation führt weiter die Lesart („diese Spezifikation wählt sie“) und die Historienzeile „Lesart zu [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c)“. Die Spec-Folge in §1 nennt diese Stelle nicht (sie nennt `SPEC-506` Nr. 9 und `THR-061`). | Maintainability (Konfliktregel Lastenheft › Spezifikation) | `spec/specification.md` · SPEC-358 Nr. 1: „das Lastenheft nennt für den ‚Tag des Laufs‘ keine Zone, allein die der Installation“ | nein | Lesart-Satz überlebt die Entscheidung, die ihn überflüssig macht |
| I-1 | INFO | `slice-129` trägt im Kopf ebenfalls 0.97.0; beim Merge kollidieren Kopf und letzte Historienzeile. Die Nummer legt der Koordinator fest (§4 des Slice); die Historienzeile ist dann neu zu ordnen, nicht inhaltlich zu ändern. | Maintainability | `spec/lastenheft.md` · „**Version:** 0.97.0“ | ja — `git merge-tree` | Versionszähler-Kollision zwischen Zweigen |
| I-2 | INFO | Das Lastenheft sagt nicht, wann eine Änderung der Zone für den Tag des Laufs gilt; `SPEC-231` und §1 sagen „sofort“. [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) („noch nicht wirksame Daten“) regelt Kalendertage, nicht diesen Tag, kein Widerspruch. Rolle: Architect, nur falls der Operator es zusagen will. | [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | `spec/lastenheft.md` · c) „Der Tag des Laufs …“ | nein | Zusage nur im Plan, nicht im Lastenheft |
| I-3 | INFO | Trägt der vorrangige Satz einer bereits aktiven Person einen künftigen Beginn, ergibt sich nach [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) b) eine Abweisung des Datums (`LIFECYCLE_DATE_INVALID`); das ist der „Preis“ aus §1 und keine neue Wirkung. Rolle: keine. | [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) | `spec/lastenheft.md` · b) „das Eintrittsdatum kommt wie jede andere Angabe vom vorrangigen Beschäftigungsverhältnis“ | nein | Folge einer bestehenden Regel |
| I-4 | INFO | Der Satz zur Zone steht in c) und gilt dem Lauf der Quelle; für den Connector ([LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)) hängt der „Tag der Übernahme“ (`SPEC-450` Nr. 2 i), `SPEC-507` Nr. 4) allein an der Spezifikation, die präzisiert. Rolle: Architect bei der Spec-Folge. | [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) | `spec/lastenheft.md` · c) „Der Tag des Laufs …“ | nein | Zusage der Quelle ohne Gegenstück beim Ziel |

### Szenario, Deckung und Umfang je Finding

- **F-1:** Ein Betreiber liest den Satz in der zweiten Lesart, verlässt sich bei einem verborgenen E-Mail-Feld nicht auf
  die Schutzschwellen und richtet Rechte oder Überwachung falsch aus; oder ein Prüfer verlangt vom Adapter, dass das
  Entfernen durch einen verborgenen Wert nicht gezählt wird. Deckung: Der Wortlaut folgt dem Vorschlag in §1; die
  Begründung dort (nur `endDate`) trägt den Entfall der Begrenzung für abgebildete Felder nicht. Die Regeln von
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e) gelten über
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) a) weiter, es entfällt also
  keine Regel, wohl aber der ausdrückliche Hinweis, und der neue Satz kann ihm widersprechen.
  `SPEC-506` Nr. 9 und `THR-061` schränken auf `endDate` und ausbleibende Austritte ein; das Lastenheft tut es nicht.
  Entscheidung: Architect, mit Rückfrage beim Operator, da der Wortlaut freigegeben ist.
- **F-2:** Ein Betreiber liest „Kennzeichen“ als Bewerber-Kennzeichen, vergibt das Recht auf `hiringNotCompleted` und
  nicht auf `isECRecord`; der Lauf scheitert mit `SOURCE_UNAVAILABLE` (sichtbar, ohne stillen Schaden), die Anleitung
  kann sich auf zwei verschiedene Listen berufen. Gegenfall: Liest er es als `isECRecord`, fehlt in seiner Liste das
  Recht, dessen Fehlen [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) d) ohnehin
  scheitern lässt.
- **F-3:** Ein Adapter rechnet den Tag des Laufs in UTC statt in der Zone der Installation, eine Abnahme gegen das
  Lastenheft allein wäre grün. Umfang: §1 schließt „Lastenheft-Umfang über die drei Punkte hinaus“ ohne Freigabe aus,
  die Freigabe nennt keine Kriterien; ein Kriterium ist eine eigene Entscheidung des Operators. Die Lücke ist benannt,
  nicht vom Slice zu schließen.
- **F-4:** Benannt, nicht geändert.

## Antworten auf die Prüfaufträge

**(1) Wortlaut gegen §1.** O-1 und O-3 stehen im Wortlaut des Vorschlags; O-3 ist als eigener Satz vor „Solange die
Person …“ eingefügt, ohne den Rest zu berühren. O-2 entspricht dem Vorschlag Zeichen für Zeichen (nur um den Umbruch
verschoben). Der Entfall des Satzteils „begrenzt durch die Schutzschwellen
([LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e))“ ist vom Wortlaut
des Vorschlags gedeckt, **nicht** von seiner Begründung: §1 O-2 nennt allein den Fall „verborgenes `endDate`“.
Ob damit eine Zusage entfällt, ist F-1.

**(2) Fragen des Implementers.**

- „Kennzeichen des Beschäftigungsverhältnisses“: nach `SPEC-506` Nr. 3 und Nr. 9 sind die festen Eigenschaften
  `isECRecord`, `assignmentClass`, `endDate`, `User.isPrimaryAssignment`; `hiringNotCompleted` steht gesondert. Der
  Wortlaut lässt beide Lesarten zu und nennt das Kennzeichen des Bewerbers in der Aufzählung nicht, das das
  Akzeptanzkriterium „Negative (Bewerber …)“ voraussetzt (F-2).
- Zone und „sofort der neuen Zone“: kein Widerspruch zu
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität). Dessen Satz „gilt für noch nicht wirksame
  Daten“ regelt die Kalendertage Rückkehr, Eintritt, Austritt und Wiedereintritt; der Tag des Laufs ist keines davon,
  und der neue Satz sagt nichts über den Zeitpunkt einer Änderung der Zone. „Sofort der neuen“ steht nur in §1, nicht im
  Lastenheft (INFO I-2).
- [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) b) gegen Eintritt vom vorrangigen
  Verhältnis: kein Widerspruch. Liefert der vorrangige Satz einer schon `ACTIVE` gewesenen Person einen künftigen
  Beginn, weist [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) b) das Datum ab;
  das ist die vorhandene Regel, nicht neu (INFO I-3).

**(3) Decken-Regel.** Keine `SPEC-*`, `ARC-*`, `ADR-*`, `THR-*`, Slice-, Wellen- oder `LF-*`-Kennung und keine
Nennung der Spezifikation in den hinzugefügten Lastenheft-Zeilen (Kopf, b), c), e), Historie). Negativbefund.

**(4) Kopf und Historie.** Kopf 0.97.0, Historienzeile mit Datum und Änderung, Wortlaut deckt alle drei Punkte; ohne
Verweis nach unten. Der Zweig `slice-129` trägt ebenfalls 0.97.0 im Kopf (INFO I-1).

**(6) Zeilen und Gate.** Alle hinzugefügten Zeilen des Lastenhefts sind höchstens 120 Zeichen lang, bis auf die
Historienzeile (Tabellenzeile, wie alle früheren). `.harness/state/bin/d-check`: 1218 Dateien, 0 Befunde.

## Widersprüche in Lastenheft und Spezifikation (benannt, nicht geändert)

- **Lastenheft** — [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) Kriterien
  Boundary/Negative: kein Widerspruch zu b), c), e). „Negative (Bewerber …)“ fordert Scheitern bei nicht lesbarem
  Kennzeichen des Bewerbers; e) sagt für verborgene Werte „kann wie ein leerer wirken“, für dieses Kennzeichen scheitert
  der Lauf nach `SPEC-506` Nr. 3 (F-2, F-1). [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) e) und
  [LH-FA-48](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt): kein Widerspruch außer der
  Mehrdeutigkeit in F-1.
- **Spezifikation** — `SPEC-506` Nr. 3, Nr. 5, Nr. 8, Nr. 9: stimmen mit b) und e) überein. `SPEC-506` Nr. 9 ist enger
  als e) (nur `endDate`, ausbleibende Austritte). `SPEC-507` Nr. 4, `SPEC-450` Nr. 2 i), `SPEC-231`: stimmen mit c)
  überein. `SPEC-358` Nr. 1: F-4. `THR-061`: stimmt überein (Gegenmaßnahme „Schutzschwellen gegen Verluste“ gilt für
  Verluste, der Rest „verborgenes `endDate`“ ist benannt). `SF-E2E-018` und `SF-E2E-019` (Fall 8): stimmen überein, kein
  Fall dreht sich.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` Kopf und Historie 0.97.0 | geprüft, ohne Befund (Nummer: I-1) |
| Lastenheft, Absatz b) der Quelle (O-1) | geprüft, ohne Befund; Wortlaut wie Vorschlag |
| Lastenheft, Absatz c) der Quelle (O-3) | geprüft, ohne Befund; Wortlaut wie Vorschlag (F-3, I-2) |
| Decken-Regel, hinzugefügte Lastenheft-Zeilen | geprüft, ohne Befund |
| Slice-Datei (§2 Häkchen, §4 Entscheidung) | geprüft, ohne Befund; offene DoD-Zeilen sind nicht Sache dieses Laufs |
| `git mv` und Inhalt im selben Commit (§3.3) | geprüft, ohne Befund; kein Move im Diff |
| Zeilenlänge, `d-check` | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Ersatzsatz nimmt eine bestehende Begrenzung nicht mit und ist weiter gefasst als seine
Begründung · Aufzählung unvollständig gegenüber der Gegenstelle im selben Abschnitt · Neue Zusage ohne Kriterium im
Lastenheft · Lesart-Satz überlebt die Entscheidung, die ihn überflüssig macht

## Verdikt

**Merge-blockierend:** nein — der Wortlaut von O-1 bis O-3 ist freigegeben; die drei MEDIUM sind Lesart-Fragen an den
Operator (`LF-131-1` bis `LF-131-3`) und das LOW der Nachzug der Spezifikation (`LF-131-4`), je mit Träger im Drift-Log
der Roadmap und im Slice §6. Diese Begründung ist bei der Umsetzung auf die Vorlage ergänzt und vom Reviewer zu
bestätigen.

**Übergabe:** Findings gehen an den Implementer; die **Finding-Klassen** gehen zusätzlich in die Slice-Closure §7 und
von dort in den Zähler. Dieser Report ist ein **Lauf-Beleg** und ersetzt keine Verifikation (Modul 11).
