# ADR-0115: Integrationsnachweis je Einheit in der Abdeckungsmatrix

**Status:** Accepted

**Datum:** 2026-12-16

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 2 c) für den
zusätzlichen Block *Integrationsnachweis je Einheit* und Nr. 3 c) für den Prüfstatus je Integrationseinheit.

**Bezug:** [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0102](0102-teststufen-unit-integration-e2e.md),
[ADR-0114](0114-kennungen-aus-vertragsberichten-pruefen.md).

**Schärft:** [`SPEC-545`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12
Nr. 2 c), 3 b) und 4 bis 6. Nr. 6 beschreibt die Grenze zwischen dem Integrationsstatus je geprüfter
Einheit, den unbewerteten Integrationstestfällen und den Fallresultaten im E2E-Bericht.

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

`make spec-abdeckung` zählt getaggte Integrations- und E2E-Fälle. Für Integration steht je Einheit ein Stempel
mit Prüfsumme des Eingangs bereit. Seine Einheit ist der ganze Lauf des Quellsatzes. Die JUnit-Berichte eines
frischen Integrationslaufs liegen lokal im Build-Verzeichnis. Ein übernommener Stempel kann ohne diese
JUnit-Berichte vorliegen.
[Integrationssensor](../../../harness/sensors/integration-test.md#ablauf)

Der E2E-Bericht verbindet JUnit-Zeilen mit den erwarteten Läufen und der Fallliste. Er prüft deren Bezug auf
den sauberen Commit und führt das Ergebnis je Fall und Komposition. Die Laufdaten liegen lokal unter
`build/e2e/`.
[E2E-Reportsensor](../../../harness/sensors/e2e-report.md#vertrag)

## Entscheidung

Wir führen in der eingecheckten Matrix den **geprüften Integrationsnachweis je Einheit**. Die Matrixspalten
für Integration und E2E zählen die getaggten Fälle. Die Integrationstabelle weist je Einheit die Kennung,
ihren Prüfstatus und bei `Einheit PASS` einen Verweis auf den geprüften Stempel aus. Die Reihenfolge folgt den
Kennungen. Der Stempel führt den Eingangshash. Die Tabelle steht im Block *Integrationsnachweis je Einheit*.
Die Fallliste führt für Integration und E2E `nicht bewertet` in der Ergebnisspalte ihrer Tabulatorstruktur.
Der fallgenaue E2E-Nachweis steht im Bericht von `make e2e-report` für den zugehörigen sauberen Commit.

1. Die Einheitenliste `build/stempel/einheiten` des letzten `make test` bestimmt die Zeilen der
   Integrationstabelle. In diese Tabelle gehen allein registrierte Integrationseinheiten der Form
   `integration-<Projekt>-jdk<z>` ein. Die Kennungen sind eindeutig. Für den Pfadanteil `<Projekt>` sind
   Buchstaben, Ziffern, Punkt, Unterstrich und Bindestrich zulässig. Eine Liste ohne Integrationseinheit
   ergibt eine leere Integrationstabelle.
2. Ein erwarteter Stempel gilt als formgültig, wenn der Prüfer eine reguläre Datei ohne Symlink mit genau den
   vier Zeilen in dieser Reihenfolge liest: `format 1`, `einheit <Einheitenkennung>`,
   `hash <64 kleingeschriebene Hexzeichen>`, `ergebnis PASS`. Die Kennung stimmt mit der erwarteten
   Einheit überein. Für einen formgültigen Stempel ruft die Matrix die vorhandene Leseoperation
   `bash tools/repo/stempel.sh integration-hash <Einheitenkennung>` im ausgewerteten Baum auf.
   Die Operation liefert bei Exit 0 genau eine Zeile mit 64 kleingeschriebenen Hexzeichen oder mit
   `nicht-stempelbar (<Grund>)`. Der Status ist `Einheit PASS`, wenn der gelesene Stempelhash und der
   neu berechnete Eingangshash übereinstimmen.
3. Der geprüfte Stempel ist als relativer Link zur Stempeldatei hinterlegt. In den übrigen Zeilen steht
   `nicht bewertet` mit einem dieser festen Gründe.

   | Eingang | Grund in der Matrix |
   |---|---|
   | Kein Stempel vorhanden | Stempel fehlt |
   | Stempeldatei mit falschem Typ, Format, Einheit oder Ergebnis | Stempelform ungültig |
   | Gelesener und berechneter Hash sind verschieden | Eingangshash weicht ab |
   | Leseoperation meldet `nicht-stempelbar (<Grund>)` | Einheit nicht stempelbar |

   Diese Zustände lassen den Exit 0 eines ansonsten befundfreien Diagnoseaufrufs zu. Eine fehlende oder
   unlesbare Einheitenliste, eine mehrdeutige oder formwidrige Integrationskennung darin, ein Lesefehler
   an einer erwarteten regulären Stempeldatei, ein fehlgeschlagener Hashaufruf oder dessen Ausgabe außerhalb
   der festgelegten Form sind Auswertungsfehler mit Exit 2 vor Ablage der Ausgaben.
4. Der Integrationshash bindet die Werte von `uname -s` und `uname -m` über die bestehende Hashberechnung
   an den Eingang. Die veröffentlichte Matrix entsteht auf dem dokumentierten Entwicklungsstand mit
   `uname -s` gleich `Linux` und `uname -m` gleich `x86_64`. Der Hashvergleich verwendet die
   tatsächlich gelesenen Werte. Ein Stempel aus anderer Plattform mit abweichendem Hash ergibt
   `nicht bewertet` mit dem Grund `Eingangshash weicht ab`.
   [Entwicklungsumgebung](../../developer/bauen-und-testen.md)
5. `make spec-abdeckung` behandelt die Zustände für fehlende Belege als Hinweise im Diagnosewerkzeug.
   `make e2e-report` liest die Fallliste aus `make spec-abdeckung` und die lokalen E2E-Laufdaten.
   Die Paarregeln und kanonischen Verweise gelten nach
   [ADR-0114](0114-kennungen-aus-vertragsberichten-pruefen.md).

## Verglichene Alternativen

| Option | Nutzen | Kosten |
|---|---|---|
| A · Tag-Anzahlen wie bisher | Reproduzierbare Matrix aus den bisherigen Eingängen. | Der geprüfte Integrationsstatus bleibt außerhalb der Matrix. |
| **B · Geprüfter Status je Integrationseinheit** | Die Matrix verweist auf geprüfte Stempel. | Sie bewertet ganze Einheiten. |
| C · Dauerhafte Fallberichte | Die Matrix kann den Status je Fall und Laufstand führen. | Ein Verfahren zur Ablage und Bindung wäre erforderlich. |

## Konsequenzen

- Die Integrationszeile verweist auf den Stempel der geprüften Einheit. Der relative Verweis bleibt bei einer
  Erneuerung des Stempels derselbe. Einen einzelnen Integrationstest belegt sein zugeordneter Lauf.
- `make stempel-check` kann einen abweichenden Integrationshash mit Exit 0 melden. Die Matrix verwendet den
  Hashvergleich je Einheit als Orakel.
  [`SPEC-542`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 10 Nr. 5 und 10.
- Dieselben Eingänge ergeben dieselben Ausgaben. Die Gültigkeit einer Zeile bezieht sich auf die dokumentierten
  Eingänge beim Erzeugen der Matrix.
- Die fünf Blöcke *Ohne Nachweis*, *Allein außerhalb von `make test`*, *Festlegungen eines Werkzeugs*,
  *Getaggt, nicht bestanden* und *Befunde* folgen
  [ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 2 c) mit den Links nach
  [ADR-0114](0114-kennungen-aus-vertragsberichten-pruefen.md).
- `make e2e-report` ruft zuerst `make spec-abdeckung` auf und prüft dann den sauberen Arbeitsbaum einschließlich
  der versionierten Matrix. Ändert ein erneuerter Integrationsstempel den Status in der Matrix, bildet der Commit
  mit dem geprüften Stempel und der neu erzeugten Matrix den Eingang des E2E-Berichts.
  [E2E-Reportsensor](../../../harness/sensors/e2e-report.md#vertrag)
- Nach Annahme folgt der Nachzug von Spezifikation und Historie, Abdeckungswerkzeug, Fixture-Satz und
  Sensorbeschreibung.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Abdeckungsmatrix mit echten Hüllen und Stempeln | Die Integrationstabelle nennt registrierte Einheiten und den jeweils geprüften Status. | `make spec-abdeckung` |
| Gestellte Bäume | Passender, fehlender, formwidriger, hashfremder und nicht stempelbarer Beleg. | `make spec-abdeckung-selbsttest` |
| Gestellte Bäume | Die Integrationstabelle führt allein registrierte Integrationseinheiten. | `make spec-abdeckung-selbsttest` |
| Gestellte Bäume | Scheiternder oder formwidriger Hashaufruf ergibt Exit 2 vor der Ablage. | `make spec-abdeckung-selbsttest` |
| Gestellte Bäume | Die Matrix ist bei gleichen Eingängen bytegleich. Die Fallliste folgt der Form des E2E-Berichts. | `make spec-abdeckung-selbsttest`, `make e2e-report-selbsttest` |

## Re-Evaluierungs-Trigger

Die Entscheidung wird erneut geprüft, sobald eine Integrations- oder E2E-Einheit einen auf einem anderen
Checkout wiederauffindbaren Fallbericht mit prüfbarer Bindung an ihren Eingang oder Commit ablegt. Maßgeblicher
Beleg ist der aus diesem Checkout gelesene Bericht mit Fallkennung, Status und geprüfter Herkunft.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-16 | Proposed | [Slice 432](../planning/in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md) |
| 2026-12-16 | Accepted | Operator-Freigabe im Slice-Lauf. |

Nach `Accepted` erhält eine spätere Schärfung eine Folge-ADR mit `Supersedes`.
