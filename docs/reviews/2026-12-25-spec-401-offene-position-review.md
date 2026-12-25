# Review-Report: Offene Position bei zwei Wegen (SPEC-401, SPEC-124) — 2026-12-25

**Review-Art:** Design — Änderung der Spezifikation gegen Lastenheft, ADRs und übrige Spezifikation.

**Gegenstand:** `s-641-zwei-wege.patch` (SHA-256 beginnt mit `0fd9ec74`) und `s-299-grenze.patch` (`61ff30c3`) auf
`main` `542b907ef`; Vorarbeit zu slice-641, noch nicht committet.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- Planreview zu slice-641 (F-2 bis F-4) und die Begründung des Verfassers
- SPEC-124, SPEC-299 Nr. 2 g), SPEC-401 Nr. 3 d) und Nr. 4, SPEC-402 Nr. 7, SPEC-457 Nr. 5, SPEC-460, SPEC-462
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md),
  [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md)
- `OriginalStateRecording`, `ProcessVersionHistory`, `OriginalStateValues` für den Bestand; `AGENTS.md` (Hard Rules)

**Verfahren:** gelesen. Beide Patches lassen sich nacheinander anwenden; `make docs-check` in einer Wegwerfkopie: Exit
0, 0 Befunde. Kein Test, kein `make gates`.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Ein Feld kann ein Regelresultat lesen, das nur auf einem der möglichen Wege entsteht, etwa mit `coalesce` oder `isNull`. Derselbe Befehl nennt dann je Weg eine andere Identität. Die Suche besucht ihn einmal und sieht nur eine. Bleibt die hinzugekommene ungesehen, wirkt N, und der Entzug, den O auf dem anderen Weg ergäbe, bleibt still aus. Dasselbe gilt für den Wert eines Eintrags. | SPEC-460 Nr. 2 und Nr. 10 (`result` fehlt); [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | Patch 641, „Mögliche Wege“ · „besucht jeden Schritt höchstens einmal“ | ja — O16 d), O18 | Einmaliger Besuch verliert einen Weg |
| F-2 | MEDIUM | Führt ein Weg über `EMIT_EVENT` oder `INVOKE_ACTIVITY` zu einem Entzug und ein anderer daran vorbei, entscheidet der erste Besuch, ob er als „dahinter“ gilt. Nach dem Wortlaut kann der Entzug im Zweifel so entfallen, und die Instanz endet mit `FAILED`. | SPEC-401 Nr. 4 a) (5), Entzug im Zweifel, und (7) | Patch 641, „Mögliche Wege“ | ja — O18 | Einmaliger Besuch verliert einen Weg |
| F-3 | MEDIUM | Eine offene Position ist nun ein Beleg der fremden Änderung. Die abschließende Aufzählung in (7), wessen Urheber je Beleg in die Prüfung auf eigene Vorteile eingehen, nennt ihn nicht. Blieb die eigene Schreibung ohne Wirkung, fehlt der Verursacher im Stand; `adoptedCauses` zählt dort nicht. Ein Entzug im Zweifel kann dann ein Verbot zu seinen Gunsten beenden. | [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) Nr. 5; SPEC-124 | Patch 641, „Festgestellt“; SPEC-401 Nr. 4 a) (7) | ja — neue Zelle in slice-643 | Neuer Beleg ohne Urheber |
| F-4 | LOW | „eine Klasse, die einen Port umsetzt“ liest sich, als sähe der Einstieg solche Klassen am Ort selbst nicht. Nicht gesehen wird allein, dass die Activity statt des Ports eine umsetzende Klasse nennt. Die Historie sagt es richtig. | SPEC-299 Nr. 2 g) | Patch 299 | nein — Review | Satz mehrdeutig |

## Ersatzwortlaute

**F-1 und F-2**, SPEC-401 Nr. 4 a) (5), „Mögliche Wege“, nach „… auch wenn mehrere Wege zu ihm führen.“ einfügen:

> Dabei geht kein Weg verloren: Führt nicht jeder mögliche Weg zu einem Schritt über einen `EVALUATE_RULE`, ist dessen
> Regelresultat dort offen; ein Feld oder Parameter, das es mit `result` liest, liest eine offene Position. Ein Befehl
> liegt nur dann hinter `INVOKE_ACTIVITY` oder `EMIT_EVENT`, wenn jeder mögliche Weg zu ihm darüber führt.

**F-3**, SPEC-401 Nr. 4 a) (7), in der Aufzählung nach „beim Unterschied der Quellmengen die Urhebermenge des
Attributs“:

> , bei einer offenen Position die `causes` ihres Eintrags und die Urheber der fremden Änderungen, durch die sie offen
> ist

**F-4**, SPEC-299 Nr. 2 g), Grenze:

> Grenze: Ein anderes Modul, das die Activity ruft, einen Port, den sie nur über eine ihn umsetzende Klasse nennt, und
> einen zur Laufzeit gebildeten Namen sieht er nicht.

**Für den Planner:**

- slice-641, O16 ergänzen: „d) O erreicht den Schritt auf beiden Wegen, sein Feld liest mit `coalesce` ein `result`, das
  nur einer ausführt“; Erwartung: Eintrag `open`; rote Mutation: Wert des zuerst besuchten Wegs.
- slice-641, O18 ergänzen: „ein Befehl, dessen Identität je Weg verschieden ist, eine davon hinzugekommen“; Erwartung:
  gilt als betroffen, N wirkt nicht; rote Mutation: allein der erste Weg zählt.
- slice-648: „ein Entzug, zu dem `then` über `EMIT_EVENT` und `otherwise` unmittelbar führt“; Erwartung:
  `REVOKED_IN_DOUBT`; rote Mutation: Der erste Besuch entscheidet.
- slice-643: „`k` aus einer offenen Position, die eigene Schreibung blieb ohne Wirkung; V machte die Position offen, und
  der Entzug beendete ein Verbot zu Gunsten von V“; Erwartung: `FAILED`, keine Wirkung; rote Mutation: Urheber der
  offenen Position fehlen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Entzug bleibt still aus | behoben für den Fall aus dem Planreview: Der Eintrag nennt `open`; ohne ihn läse O den alten Wert. Es bleibt F-1 |
| Recht entsteht | außer F-3 kein Weg gefunden: Bei offener Position wirkt N nur wie bisher |
| Zwei Wege mit gleichem Wert | ohne Befund: Position nicht offen, Urheber beider Wege im Eintrag |
| Offenes Objektfeld | ohne Befund |
| (3) Urheber | ohne Widerspruch: „die seines bekannten Wegs“ gilt weiter, wenn feststeht, dass O den Schritt nicht erreicht |
| (4) berechnetes Attribut und Warten | ohne Widerspruch: Mit einer offenen Position gilt der dritte Punkt; die Frist des Wartens setzt eine festgestellte fremde Änderung voraus, und die liegt dann vor |
| (6) und Bestandsinstanzen | ohne Befund: Ohne Liste gilt (5) nicht. Mit Liste endet heute jeder Schritt, der auf O eine offene Position liest, nach g), bevor er einen Eintrag schreibt; ein falscher Eintrag ohne `value` kann so nicht entstanden sein |
| g) fehlende Herkunft | bleibt getrennt von „offen“ |
| h) Gegenfälle, k) | ohne Widerspruch; k) setzt weiter voraus, dass O keine offene Position liest |
| SPEC-462 | Sprünge gehen nur vorwärts; der einmalige Besuch begrenzt den Aufwand auf die Zahl der Schritte |
| [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md), [ADR-0167](../plan/adr/0167-ende-des-wartens-bei-fremder-aenderung.md) | außer F-3 ohne Widerspruch. Zwei voneinander abhängige `BRANCH` können einen Entzug im Zweifel ergeben, zu dem kein einzelner Wert führt; „beide Ziele“ stand schon vorher so in der Spezifikation |
| Patch 299 | Die Grenze trifft zu; zur Laufzeit weist der Port den Aufruf weiter ab |
| Decken-Regel | eingehalten |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Einmaliger Besuch verliert einen Weg · Neuer Beleg ohne Urheber · Satz mehrdeutig

F-1 und F-2 sind dieselbe Klasse. Geprüft sind alle Eigenschaften, die die Regel je Weg unterscheidet: Ziel eines
`BRANCH` (im Patch geregelt), Feldwert (F-1), Lage hinter `EMIT_EVENT` oder `INVOKE_ACTIVITY` (F-2), Urheber (über alle
besuchten Schritte vereinigt).

## Verdikt

**`s-641-zwei-wege.patch`:** merge-blockierend, F-1 bis F-3. Mit den Wortlauten oben ist er frei; eine Nachschau ist
dann nicht nötig.

**`s-299-grenze.patch`:** frei; F-4 blockiert nicht. Er setzt wegen der Historie auf den anderen Patch auf.

**Übergabe:** Befunde und Wortlaute gehen an den Verfasser, die Zellen an den Planner. Der Report ersetzt keine
Verifikation.

## Nachtrag: Abgleich der zweiten Fassung

**Gegenstand:** `s-641-zwei-wege-r2.patch` (SHA-256 beginnt mit `e024d6b9`) und `s-299-grenze-r2.patch` auf `main`
`542b907ef`.

| Befund | Ergebnis |
|---|---|
| F-1 | behoben. Der abweichende Halbsatz „Führt von den möglichen Wegen zu einem Schritt einer über einen `EVALUATE_RULE` und ein anderer nicht“ ist genauer als der Wortlaut des Reviews: Der träfe auch, wenn kein Weg über die Regel führt; dann fehlt das Resultat fest und ist nicht offen |
| F-2, F-3, F-4 | behoben, Wortlaute übernommen |

**Verdikt nach dem Abgleich:** beide Patches frei. Das Verdikt oben gilt der ersten Fassung.
