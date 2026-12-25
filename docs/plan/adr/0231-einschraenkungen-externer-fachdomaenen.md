# ADR-0231: Einschränkungen externer Fachdomänen liegen in der Ablage, ausgewertet von der Fachdomäne

**Status:** Accepted

**Datum:** 2026-12-25

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0181](0181-zurueckhalten-bei-der-initialisierung.md), allein für Fachdomänen, deren Modul Einträge
zu ihren Einschränkungen in der Ablage führt: Entscheidung Nr. 1, soweit der Vertrag freigestellt ist und ohne ihn
nichts geschieht, Nr. 3 Satz „Ein gewöhnlicher Neustart hält deshalb niemanden an“ und die Konsequenz, nach der die
Anwenderdokumentation von einer Ursache bei jedem Start abrät. Alles Übrige gilt unverändert.

**Bezug:** [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Ablage außerhalb der
Datenhaltung“, [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j),
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
„Initialisierung“, [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) b),
[ADR-0121](0121-einschraenkungsprotokoll-und-wiederanlaufsperre-nach-dem-restore.md),
[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md) — bleiben

**Schärft:**
[SPEC-1013](../../../spec/specification.md#spec-1013--einschränkungen-einer-externen-fachdomäne-in-der-ablage),
`SPEC-411` (Nr. 7 mit dem Namen der Tabelle), `SPEC-129`, `SPEC-446` Nr. 1, Nr. 5 und Nr. 7, `SPEC-674` Nr. 3 e),
`SPEC-301` Nr. 5 b), `SPEC-299` Nr. 6, `SPEC-500`, `SPEC-085` (E2E-026, E2E-069), `SPEC-057` (SEC-542), `SPEC-113`
(THR-521, DF-24, A-18), `ARC-097`, `ARC-100`, `ARC-102`

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Das Lastenheft sagt in [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) zu, dass das
Framework auch die Einträge einer Fachdomäne zu ihren Einschränkungen über Ports an einen Ablageort außerhalb der
Datenhaltung schreibt. Die Spezifikation hat dafür keinen Port: Die Arten des Einschränkungsprotokolls sind eine
geschlossene Menge von `iam`, und ein externes Modul erreicht allein seinen Arbeitsbereich. Die externe Fachdomäne Open
NET hat die Lücke gemeldet und führt bis dahin einen eigenen Port.

Sie möchte außerdem, dass ein Lesefehler die Initialisierung nicht beendet, damit Entzüge weiterlaufen.

**Bedrohung:** Nach einem Restore gilt eine beendete Freigabe einer externen Fachdomäne wieder, und niemand merkt es
(THR-521).

**Technik oder Zusage:** Technik, mit einer Klarstellung im Lastenheft zum Zeitpunkt der Auswertung.
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) j) lässt den Inhalt der
Einträge mit dem Anwenden bei der Initialisierung als festgestellt gelten. Wertet die Fachdomäne sie erst danach aus,
gilt er erst danach, und bis dahin beginnt in ihr keine Erweiterung.
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
verlangt weiter, dass die Initialisierung bei nicht lesbarer Ablage scheitert.

## Entscheidung

1. **Vierter Port** `DomainRestrictionArchive` in derselben Ablage, Pflicht allein für eine Komposition, die ihn
   braucht. Eine externe Fachdomäne erreicht ihn über ihren Arbeitsbereich, gebunden an die Fachdomäne
   und je Aufruf an einen Mandanten.
2. **Das Framework führt, die Fachdomäne wertet aus.** Das Framework schreibt in der Transaktion, überträgt, meldet den
   Rückstand und löscht mit dem Mandanten. Was ein Eintrag bewirkt, weiß allein die Fachdomäne.
3. **Zurückhalten ab dem Start ist Pflicht.** Bis die Fachdomäne ausgewertet hat, hält sie ihre Erweiterungen zurück,
   bei jedem Start und auch ohne Restore-Angabe. Dafür muss sie `InitializationHoldCheck` umsetzen, wenn sie Einträge
   führt und `blf-provisioning` nutzt; sonst startet die Anwendung nicht.
   [ADR-0181](0181-zurueckhalten-bei-der-initialisierung.md) stellt den Vertrag jeder Fachdomäne frei. Das ist für
   Fachdomänen mit solchen Einträgen abgelöst und bleibt für jede andere. In einem gesperrten Mandanten ruhen alle
   Aufträge, auch Entzüge; seine Einträge wertet die Fachdomäne nach dem Aufheben der Sperre aus. Bei abgeschalteter
   Ablage gibt es nichts auszuwerten, und die Fachdomäne darf das Zurückhalten beenden.
4. **Lesefehler:** Nach dem Start betrifft ein Eintrag in falscher Form allein seine Fachdomäne; ist die Tabelle nicht
   lesbar, betrifft das die Fachdomänen mit solchen Einträgen und keine andere. Beim Start liest das Framework die
   Einträge nicht. Ist aber die ganze Ablage nicht erreichbar, oder fehlt die Tabelle dieser Einträge oder das Recht
   darauf, scheitert der Start weiter für alle. Der Fehler nennt dann die Tabelle und ob sie fehlt oder nicht lesbar
   ist, für jede Tabelle der Ablage und ohne neuen Fehlercode.
5. **Löschen auch ohne das Modul:** Führt die Datenhaltung Einträge eines Mandanten, löscht ihn allein ein Prozess mit
   gebundenem Port, auch wenn das Modul ausgetragen ist.
6. **Inhalt** allein Kennungen und Codes in fester Form.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Der eigene Port der Fachdomäne bleibt die Lösung | Nichts zu bauen | Widerspricht [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung); jede Fachdomäne baut Übertragung, Rückstand und Löschen selbst; der Betreiber sichert eine weitere Ablage |
| B — Das Einschränkungsprotokoll für fremde Arten öffnen | Kein neuer Port | Ein unbekannter Eintrag beendet dort zu Recht den Start; die Ausnahme schwächte die Zusage für IAM, und ein Fehler einer Fachdomäne hielte alle an |
| C — Neue Kategorie der dauerhaften Vermerke | Kein neuer Port | Vermerke sind Zustände mit Setzen und Entfernen, keine Folge mit Zeitpunkt; ein fehlerhafter beendet den Start |
| D — Das Framework wendet die Einträge beim Start an | Wie bei IAM | Es kennt ihre Wirkung nicht; ein Fehler darin hielte jede Fachdomäne an |
| E — Start auch ohne erreichbare Ablage, allein für Entzüge | Entzüge liefen | Das Löschprotokoll wäre nicht angewendet: Nach einem Restore bestünden gelöschte Personen wieder. Widerspricht [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) und [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) |
| F — Wie G, das Zurückhalten bleibt freiwillig | Keine neue Pflicht | Ohne Restore-Angabe sendet ein Worker nach `READY` einen alten erweiternden Auftrag, bevor die Fachdomäne ihre Einträge gelesen hat |
| **G — Vierter Port, Auswertung durch die Fachdomäne, Zurückhalten als Pflicht (gewählt)** | Erfüllt das Lastenheft, ohne IAM zu berühren; ein Ort für Sicherung und Löschen | Neuer Port und neue Tabelle; ohne Frist wächst der Bestand |

## Konsequenzen

- Positiv: Das Löschen eines Mandanten erfasst auch diese Einträge, und der Rückstand ist an einer Stelle zu sehen.
- Positiv: Eigene Adapter der Ablage ohne externe Fachdomäne ändern sich nicht.
- Negativ, akzeptiert: Ist die Ablage beim Start nicht erreichbar, laufen auch keine Entzüge. Ein eigener Port der
  Fachdomäne ändert daran nichts, weil das Löschprotokoll immer gelesen wird.
- Negativ, akzeptiert: Auch nach einem gewöhnlichen Start warten die Erweiterungen der Fachdomäne, bis sie ausgewertet
  hat, auch in schon laufenden Instanzen. Das gilt auch für einen Notfallzugriff, den sie so bereitstellt.
- Positiv: Der Betreiber sieht bei jeder Tabelle der Ablage sofort, welche fehlt oder welcher das Leserecht fehlt.
- Negativ, akzeptiert: Einträge bleiben bis zum Löschen des Mandanten.
- Grenze, akzeptiert: Ob eine Kennung Personendaten enthält, prüft das Framework nicht.
- Grenze, akzeptiert: Kennt die Datenhaltung nach einem Restore keinen Eintrag eines Mandanten und ist der Port nicht
  gebunden, bleiben seine Einträge beim Löschen in der Ablage. Die Betreiberanleitung verlangt deshalb, den Port
  gebunden zu lassen, solange ein Mandant Einträge haben kann.
- Grenze, akzeptiert: Nach einem Eintrag in falscher Form erhält die Fachdomäne `UNREADABLE`, bis der Betreiber ihn in
  der Ablage berichtigt hat; der Logeintrag nennt seine Kennung.
- Grenze, akzeptiert: Ein Eintrag, der beim Verlust der Datenhaltung noch aussteht, fehlt. Das ist bei IAM ebenso.

## Fitness Function

| Mutation | Rot in | Target |
|---|---|---|
| Eintrag einer zurückgerollten Transaktion wird übertragen | `E2E-069` (a) | `make e2e-embedded` |
| Lesefehler nach dem Start liefert eine verkürzte Liste oder hält andere an (je eine) | `E2E-069` (c) | `make e2e-embedded` |
| Fehlender `InitializationHoldCheck` bei gebundenem `restrictions` wird nicht geprüft | `E2E-069` (b) | `make e2e-embedded` |
| Löschlauf ohne gebundenen Port endet mit `DELETED` | `E2E-069` (e) | `make e2e-embedded` |
| Die Tabelle der Einträge wird auch ohne Modul mit `restrictions` verlangt | `E2E-069` (d) | `make e2e-embedded` |
| `parameter` nennt die Tabelle nicht, oder fehlend und nicht lesbar sind vertauscht (je eine) | `E2E-026`, `E2E-069` (d) | `make e2e-embedded` |
| Der Löschlauf leert zuerst die Datenhaltung | `E2E-069` (e) | `make e2e-embedded` |
| `list` prüft den Zustand des Mandanten nicht | `E2E-069` (h) | `make e2e-embedded` |
| Start gelingt ohne erreichbare Ablage | `E2E-069` (d) | `make e2e-embedded` |
| `purge` lässt Einträge der Fachdomäne stehen | `DRA-CT-02`, `E2E-069` (e) | `make contract-test` |
| `list` ohne Bindung an die Fachdomäne | `DRA-CT-01` | `make contract-test` |
| Form eines Werts nicht geprüft | `E2E-069` (f) | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

- Eine Fachdomäne meldet, dass das Lesen ihrer Einträge nach dem Start zu lange dauert.
- Eine Fachdomäne braucht eine Aufbewahrungsfrist für ihre Einträge.
- Eine Fachdomäne meldet, dass das Zurückhalten nach dem Start einen nötigen Zugriff verhindert hat.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-25 | Proposed, Anlass ist eine Anfrage von Open NET | — |
| 2026-12-25 | Accepted durch den Operator | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-0231`.
