# ADR-0236: Eine Schutzmaßnahme öffnet keinen Zugang

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) teilweise: die Voreinstellung „nie“ für
Mitglieder und Felder (Entscheidung Nr. 1, zweiter Satz) samt dem Satz dazu unter „Vergessene oder falsche Angabe“ und
das Entfernen des letzten Inhalts für eine Schutzmaßnahme nach dem Ende einer Sperre (Zeile „Schutzmaßnahme gegen das
einzige Mitglied“ und der Teilfall in `PRV-CT-93`)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b) bis e) und j),
„Boundary (Schutzmaßnahme)“, [ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0190](0190-form-eines-entziehenden-bedarfs.md),
[ADR-0218](0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md),
[ADR-0235](0235-mehrere-werte-je-feld-einer-ressource.md) — bleiben

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 1 und
Nr. 5, `SPEC-676` Nr. 3, `SPEC-677` Nr. 7 b) und f), `SPEC-682` (`PRV-CT-93`, `PRV-CT-226`), `SPEC-1014`,
`SPEC-455` Nr. 2

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Bei manchen Zielen heißt eine leere Liste „alle“. Wer dort den letzten Eintrag entfernt, entzieht einem den Zugang und
öffnet ihn allen. [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) lässt die Fachdomäne das je Feld und je
Mitgliedermenge angeben (`NEVER`, `LAST`, `ALWAYS`). Zwei Lücken bleiben:

1. Fehlt die Angabe, gilt `NEVER`. Ein Vergessen fällt niemandem auf, und das Leeren öffnet dann sogar unter einer
   Sperre.
2. Verlangt eine Schutzmaßnahme, dass der letzte Eintrag fehlt, wartet das Entfernen nur, solange eine Sperre besteht.
   Danach läuft es, und die Maßnahme bewirkt das Gegenteil des Verlangten.

**Technik oder Zusage:** Technik. Das Lastenheft trägt beides ohne Änderung:

- [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) knüpft das Sperren an eine
  Festlegung der Fachdomäne; ohne sie bleibt es beim sofortigen Lauf. Die Pflicht ändert daran nichts: `NEVER` ist die
  Aussage „öffnet nicht“, und dann läuft das Entfernen sofort. Sie verlangt allein, dass die Fachdomäne es sagt.
- e) lässt eine Schutzmaßnahme laufen, „deren sichere Ausführung nachgewiesen ist“, und verlangt, nicht ausführbare als
  Sicherheitsproblem zu melden. Ein Entzug, der allen Zugang gibt, ist keine sichere Ausführung.
- d) legt die Ableitung in die Fachdomäne. Sie hat einen Entzug verlangt, keine Öffnung; deshalb wählt die Bibliothek
  auch keinen Ausweg für sie. b) und c) bleiben: Gelöscht wird allein nach ausdrücklicher Vorgabe.

## Entscheidung

Wir wählen: **Jede Fachdomäne sagt je Klasse und Feld, ob ein Entfernen öffnet, und eine Schutzmaßnahme entfernt nie
einen Inhalt, dessen Wegfall öffnet.**

1. **Pflichtangabe.** `memberRemovalGrants` je Klasse und `removalGrants` je Feld haben wie `absenceGrants` keine
   Voreinstellung. Das gilt auch für Felder ohne `grants`: Eine Einschränkung auf bestimmte Quellen gewährt nichts, ihr
   Wegfall öffnet trotzdem.
2. **Alles andere sofort.** Eine Schutzmaßnahme entzieht jeden genannten Inhalt, dessen Entfernen nicht öffnet, wie
   bisher sofort. Bei `LAST` bleibt höchstens einer stehen.
3. **Der öffnende Rest bleibt.** Er wird nicht entfernt, auch ohne Sperre und auch, wenn daneben der letzte gewöhnliche
   Bedarf daran entfällt. Bei `LAST` gilt das für den letzten Inhalt, wenn der Sollzustand keinen anderen verlangt, bei
   `ALWAYS` für jeden genannten. Das gilt bei `LAST` auch für einen letzten Inhalt, den die Maßnahme nicht nennt,
   solange sie einen anderen desselben Felds nennt. Geleert gäbe das Ziel auch dem verbotenen wieder Zugang.
4. **Sichtbar.** Die Schutzmaßnahme ist `PROTECTIVE_MEASURE_BLOCKED`, je Sollversion einmal gemeldet. Die Lesesicht
   zeigt `removalWithheld`, und `inSync` ist falsch, solange es dauert. Es entsteht kein Auftrag, der wartet oder
   scheitert.
5. **Mitglieder** gelten wie Einträge.
6. **Löschen und Deaktivieren** einer Ressource bleiben, wie
   [ADR-0171](0171-entfernen-das-einen-zugang-erweitert.md) sie regelt.
7. **Ohne Schutzmaßnahme an diesem Feld oder dieser Mitgliedermenge** bleibt es ebenso: Entfällt der letzte gewöhnliche
   Bedarf an einem Inhalt, während die Ressource verlangt bleibt, wird er als Erweiterung entfernt. Diesen Sollzustand
   hat die Fachdomäne abgeleitet.
8. **`iam`** steht fest auf `NEVER`; dort ändert sich nichts.

## Wer entscheidet, und wie es weitergeht

Der verbotene Eintrag bleibt im Ziel und gibt weiter Zugang. Das ist das kleinere Übel gegenüber einem Zugang für alle,
aber kein Endzustand. Es entscheidet die Fachdomäne, über eine Regel oder eine Person mit ihrer Berechtigung:

| Weg | Was die Fachdomäne tut | Was geschieht | Grenze |
|---|---|---|---|
| Ersetzen | Sie verlangt einen anderen Eintrag, den die Maßnahme nicht nennt | Der neue wird gesetzt, der alte entfernt, ohne leere Zwischenstufe | nur bei `LAST`; wartet unter einer Sperre |
| Deaktivieren | Die Maßnahme verlangt `DISABLED` | Die Ressource wird deaktiviert, ohne Löschfreigabe, sofort | der Eintrag bleibt darin zurückgehalten; mit `absenceGrants` als Erweiterung |
| Löschen | Kein gewöhnlicher Bedarf mehr, dazu die Löschfreigabe | Die Ressource wird gelöscht | verlangt eine berechtigte Freigabe; mit `absenceGrants` als Erweiterung |
| Bewusst öffnen | Sie beendet die Maßnahme und lässt den Bedarf entfallen | Der Eintrag wird als Erweiterung entfernt | wartet unter jeder Sperre |
| Eintrag zulassen | Sie beendet die Maßnahme, der Bedarf bleibt | Der Eintrag bleibt | — |

Öffnet auch das Fehlen der Ressource (`absenceGrants`), schließt allein das Ersetzen den Zugang, ohne anderswo etwas zu
öffnen; sonst muss dort eine Person entscheiden. Eine Fachdomäne kann den passenden Weg von vornherein wählen: Sie kennt
ihre Angaben und den Sollzustand.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Wie bisher | Kein Aufwand | Eine Schutzmaßnahme öffnet, ohne dass jemand zustimmt; eine vergessene Angabe bleibt unbemerkt |
| B — Schutzmaßnahme beim Erfassen abweisen, wenn sie ein Feld mit `LAST` oder `ALWAYS` nennt | Früher, klarer Fehler | Beim Erfassen steht nicht fest, welcher Eintrag der letzte ist; auch der Entzug der übrigen scheiterte |
| C — Die Bibliothek deaktiviert oder löscht dann die Ressource | Zugang endet ohne Zutun | Löscht ohne ausdrückliche Vorgabe, trifft andere Bedarfe und kann selbst öffnen |
| D — Pflichtangabe allein bei Feldern mit `grants` | Weniger Angaben | Ein einschränkendes Feld ohne `grants` öffnet beim Leeren ebenso und bliebe unbemerkt |
| **E — Pflichtangabe überall, öffnenden Rest behalten und melden (gewählt)** | Kein Entzug hängt, der ohne Öffnung möglich ist; keine stille Öffnung | Ein verbotener Eintrag kann bleiben, bis die Fachdomäne entscheidet |

## Konsequenzen

- Positiv: Kein Weg der Bibliothek macht aus einer Schutzmaßnahme eine Öffnung.
- Negativ, akzeptiert: Der letzte verbotene Eintrag bleibt, bis die Fachdomäne entscheidet. Gemeldet wird einmal je
  Sollversion; danach zeigen es die Lesesicht und eine Metrik mit dem Alter. Nach dem Deaktivieren bleibt er dort
  stehen, obwohl die Ressource keinen Zugang mehr gibt.
- Negativ, akzeptiert: Eine falsche Angabe erkennt die Bibliothek nicht. Bei einem Feld, dessen Leere im Ziel
  unbeschränkt wirkt, nennt das die Beschreibung des Connectors
  ([ADR-0235](0235-mehrere-werte-je-feld-einer-ressource.md) Nr. 8), und die freigebende Person sieht beides.
- Folge für Bindungen: Solange die Schutzmaßnahme lebt, lässt sich eine Bindung ohnehin nicht stilllegen. Endet sie,
  gelten die Regeln aus [ADR-0218](0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md) unverändert.
  Bei einer Ablösung ist die Ressource offen; ihre Klasse bleibt so lange unverändert.
- Aufwand: Kein Umbau; die Bibliothek ist noch nicht gebaut. Die Angaben entstehen gleich ohne Voreinstellung, bevor ein
  Connector gegen den Vertrag gebaut wird; später wäre das eine brechende Änderung.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| `removalGrants`, `memberRemovalGrants` oder `absenceGrants` erhält eine Voreinstellung (je eine) | Signaturstand | `make port-signaturen-check` |
| Letzter Eintrag wird ohne Sperre oder nach ihrem Ende entfernt (je eine) | `PRV-CT-226`, `PRV-CT-93` | `make contract-test` |
| Letzter, nicht genannter Eintrag wird trotz lebender Maßnahme entfernt | `PRV-CT-226` | `make contract-test` |
| Veralteter Stand entscheidet: x bleibt, obwohl das Ziel einen weiteren Eintrag führt | `PRV-CT-226` | `make contract-test` |
| Metrik nennt den letzten statt den frühesten Beginn steht nach dem Ende nicht auf 0 oder beginnt mit einer neuen Sollversion neu (je eine) | `PRV-CT-226` | `make contract-test` |
| Übrige Einträge warten mit, oder es bleibt mehr als einer (je eine) | `PRV-CT-226` | `make contract-test` |
| Regel gilt allein für Felder oder allein für Mitglieder (je eine) | `PRV-CT-226` | `make contract-test` |
| `ALWAYS` wie `LAST` behandelt | `PRV-CT-226` | `make contract-test` |
| Art allein aus der Ableitung, nicht aus dem gelesenen Istzustand | `PRV-CT-226` | `make contract-test` |
| Keine Meldung, Meldung je Übernahme, `removalWithheld` falsch oder dem `DriftHandler` vorgelegt (je eine) | `PRV-CT-226` | `make contract-test` |
| Entfall des gewöhnlichen Bedarfs entfernt den Eintrag trotz lebender Maßnahme | `PRV-CT-226` | `make contract-test` |
| Zurückhalten endet nicht mit Ersatz, Löschen oder Ende der Maßnahme (je eine) | `PRV-CT-226` | `make contract-test` |
| Ohne Schutzmaßnahme wird der letzte Eintrag auch zurückgehalten | `PRV-CT-225` | `make contract-test` |

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet, dass ein so stehen gebliebener Eintrag im Betrieb länger bestand, weil Meldung und Metrik
  übersehen wurden.
- Eine Fachdomäne meldet eine Ressource, für die keiner der Wege in der Tabelle trägt.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-25: Vorgelegt als `Proposed`, Anlass ist das Review zu
  [ADR-0235](0235-mehrere-werte-je-feld-einer-ressource.md). Review gemeinsam mit dem Entwurf der
  Spezifikation: sieben Befunde, mit dieser Fassung eingearbeitet; Nachschau frei.
- 2026-12-25: Accepted durch den Operator.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
