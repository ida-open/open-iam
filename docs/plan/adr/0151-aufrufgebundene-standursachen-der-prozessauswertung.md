# ADR-0151: Aufrufgebundene Standursachen der Prozessauswertung

**Status:** Accepted

**Datum:** 2026-12-22

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md),
[ADR-0143](0143-wertgebundene-herkunft-der-standwahl.md),
[ADR-0148](0148-vollstaendiger-konstruktiver-prozessnachweis.md),
[ADR-0150](0150-gebundene-schreibmenge-der-objektpersistenz.md).

**Schärft:** [SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz) (Regelresultat),
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 e),
[SPEC-457](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung) Nr. 6,
[SPEC-461](../../../spec/specification.md#spec-461--regeln-und-wirkungen) Nr. 4,
[SPEC-462](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
Nr. 2 c),
[SPEC-120](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)
(Zeile `CAUSES_MISSING`).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR).

---

## Kontext

Die geltende Festlegung verlangt die Herkunft jedes fachlich gelesenen Stands einer Prozessauswertung und ihre
Weitergabe an Ergebnis und Wirkung. Der gemeinsame Standursachenspeicher folgt
[ADR-0150](0150-gebundene-schreibmenge-der-objektpersistenz.md) und
[ADR-0125](0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md). Die gebundenen Auswertungsverträge
in `blf-api` liefern heute den fachlichen Wert sowie bei Kandidaten die tatsächlich ausgewerteten direkten
Positions-/Versions- und Ergebnisbezüge. Die fakultative unabhängige direkte Positionsbeobachtung gehört zur
bereits festgelegten Form nach
[SPEC-457](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung)
Nr. 5. Die Urhebermengen der fachlich gelesenen Stände müssen für alle Auswertungen in derselben Transaktion an
den Prozesskern gelangen. Dafür gibt es noch keine konkrete Schnittstellenform. Die bisherige Modulgrenze zwischen
`blf-engine` und `blf-process` gestattet den Vertrag über `blf-api`.

Die unabhängige R1-Prüfung hat die tatsächlich erforderliche Objektlesung bei der normalen Auswertung geklärt.
Jedes `EVALUATE_RULE` läuft am vorhandenen auslösenden Objekt nach
[SPEC-462](../../../spec/specification.md#spec-462--prozessdefinition-auslöser-schritte-fristen-und-activities)
Nr. 2 und 3. Die ausgelieferte Auswertung und die Kandidatengrundlage prüfen das Bestehen fachlich vor der
Auswertung. Diese Lesung der Position `$id` trägt nach
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 d) und e) eine Menge
bei. Ein konstanter Ausdruck kann einen belegbar leeren *Ausdrucksbeitrag* haben. Das vollständige gespeicherte
Regelergebnis enthält die tatsächliche, gültige und nichtleere Vereinigung einschließlich der erforderlichen
Objektgrundlage. Damit trägt der vorhandene Ergebnisursachenvertrag in
[SPEC-124](../../../spec/specification.md#spec-124--prozessinstanz) die vollständige gültige Menge.
Die bestehende `CauseSet`- und Bestandsdarstellung ist für gespeicherte Resultate ausreichend.

Diese Entscheidung ergänzt die konkrete interne Herkunftsübergabe und klärt die bestehenden Fehlerfolgen. Die
angenommenen Urheber-, Ergebnis- und Nachweisentscheidungen werden fachlich erhalten. Die Komponenten- und
Sequenzsicht führt weiterhin denselben Auswertungsvertrag und dieselben Urheberträger.

## Entscheidung

Wir wählen **eine ergänzende neutrale, tatsächlich aufrufgebundene Herkunftsausgabe in der bestehenden
Auswertungsgrenze**.

1. `StepCauseEvaluation` und `ProcessCandidateCauseEvaluation` ergänzen die bestehenden Auswertungsverträge in
   `blf-api` gemäß
   [SPEC-457](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung)
   Nr. 6. Ihre Aufrufe `evaluateWithCauses` nehmen dieselben gebundenen Eingänge wie die vorhandenen Methoden
   an und liefern `StepInputsWithCauses` bzw. `CandidateStepInputsWithCauses` mit genau einem regulären
   fachlichen Auswertungsergebnis und getrennt den `StepReadCauses` aus derselben tatsächlichen Auswertung.
   Für Kandidaten ist die vorhandene unabhängige Positionsbeobachtung, wo gebunden, über die beobachtete
   reguläre Form obligatorisch enthalten und bleibt in ihrem gegenwärtigen Vertrag geprüft. Der tatsächliche
   Prozesskern verwendet die ergänzte Methode für jeden ausgewerteten Schritt (bei Standwahl die ergänzte
   Kandidatenmethode). Fehlt eine benötigte ergänzte Bindung einer Prozesskomposition, endet ihre
   Initialisierung mit `PORT_NOT_CONFIGURED`. Die bisherigen öffentlichen Auswertungsformen und Aufrufe bleiben
   gültig; die ergänzte Herkunftsausgabe lebt im tatsächlichen gebundenen Aufruf und der Transaktion.
2. Die `StepReadCauses` unterscheiden die fachlich erforderliche Objektgrundlage `subject` und je tatsächlich
   ausgewerteter Regel bzw. Feld und Parameter die `ExpressionReadCauses`. Ein Ausdrucksbeitrag führt seine
   tatsächlichen Standmengen und die tatsächlich ausgewerteten `resultSteps`. `StandReadContribution` ist
   geschlossen: `KNOWN_EMPTY` für die belegte Abwesenheit fachlicher Standlesungen oder `CAUSES` mit gültigem
   `CauseSet`. Die Herkunft jeder tatsächlich benötigten fachlichen Existenzlesung zählt `$id`; jede
   `EVALUATE_RULE`-Auswertung führt diese Menge als `subject`. Technische Größen-, Typ- und Deklarationszugriffe
   tragen keine zusätzliche Ursache bei. Bei den O/N-Kandidaten bleibt die jeweilige direkte Objektwertgrundlage
   maßgeblich; die zuletzt geltenden Mengen der gelesenen Stände werden nach der Wertlesung in der gleichen
   Transaktion verwendet. Physische direkte Positionsversionen und ihre tatsächliche unabhängige Beobachtung
   bleiben getrennt von den Standursachen. Fehlende gelesene Attributwerte, leere Kantenmengen und fehlende
   Träger verwenden die normierten Stand- und Ersatzmengen. Der unbekannte Beitrag einer tatsächlichen Lesung
   behält `unknown`. Die Konstanten-/Fehlwertentscheidung folgt weiterhin der geltenden
   [SPEC-461](../../../spec/specification.md#spec-461--regeln-und-wirkungen) Nr. 1 und 4.
3. Der Prozesskern bindet die tatsächlichen früheren Ergebnisbezüge und deren Ursachenzuordnungen. Er hält das
   vollständige gültige `CauseSet` des neu ausgewerteten Regelresultats mit seiner tatsächlichen Entscheidung
   fest, auch beim Wegwechsel und der Festschreibung gewählter Kandidatenergebnisse. Die Ursache des
   auslösenden Objekts ist bei `EVALUATE_RULE` ein beitragendes `CauseSet`; ein belegbar leerer
   Ausdrucksbeitrag fügt keine Ursache hinzu. Eine bereits festgeschriebene Regelursache bleibt bei erneuter
   Übernahme des betreffenden Ergebnisses erhalten. Das bestehende optionale `causes` eines Bestandsresultats
   ohne Herkunft folgt der normierten unbekannten Menge. Bei der tatsächlichen Wirkung werden alle
   geschuldeten Mengen einschließlich der Instanzursachen und der nach dem tatsächlichen Weg erforderlichen
   Ergebnis- und Feldbezüge vereinigt. Die Ursache einer Wirkung und der technische Nachweis der
   Kandidatenwahl sind eigenständige gebundene Zusagen.
4. Eine unvollständige oder formungültige geschuldete Herkunftsausgabe der tatsächlich gebundenen Auswertung
   führt zum bestehenden Schrittfehler `CAUSES_MISSING` ohne neue Fachwirkung. Die ungültige
   Ursachenangabe eines gespeicherten Resultats folgt dem bestehenden `CauseSet`-Fehlerweg, bei der
   fälligen Weiterverarbeitung als Fehlerabschluss der betroffenen Instanz. Lesen für Übernahme, Abbruch
   und Statusabfrage kann die Instanz unabhängig von der Fehlerfeststellung ihrer Ergebnisursachen behandeln.
   Der dauerhaft ungültige Herkunftsbeleg führt zu `FAILED` ohne Wiederholung nach den geltenden
   Transaktions-/Lease-/Abbruchbedingungen. Ein vorher feststehender Abbruch und die vorhandene
   Fehlerbuchung bei vorübergehender Störung, Ladeabweichung oder dauerhaft fehlender erforderlicher
   Versions-, Feld- oder Wegherkunft behalten ihre jeweiligen Folgen. Der Fehler wird je betroffener
   Instanz verarbeitet; nach bestätigtem Fehlerabschluss liefert `advance` `DONE`. Die bisher geschuldete
   Auditierung folgt der tatsächlich erfolgten Aktion, einschließlich Lade- und Auswahlaudit nach ihren
   geltenden Voraussetzungen. Ein Fehler der Herkunftsausgabe ist kein eigener Lade- oder Auswahlerfolg.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Bestehende Auswertungsausgabe unverändert allein verwenden | Kein neuer Verbindungstyp. | Die tatsächlich gelesenen Pfad-/Kanten-Standmengen erreichen den Prozesskern über die vorhandene Ausgabedarstellung nicht vollständig. |
| B — Eigentümer, Objekt- oder Paketzugriffe im Prozesskern eigenständig erneut auswerten | Der Prozesskern könnte selbst Mengen zusammentragen. | Die Mengen wären von der tatsächlich einmaligen fachlichen Auswertung entkoppelt und die bestehende Auswertungs- und Modulgrenze würde verletzt. |
| C — Bestehende öffentliche Ergebnis- oder direkte Beobachtungsform um Standursachen ergänzen | Wenige zusätzliche Typen. | Die geschlossenen veröffentlichten Formen und die direkte Beobachtung hätten eine neue Bedeutung, entgegen ihrer verbindlichen bisherigen Semantik. |
| **D — Ergänzende aufrufgebundene Herkunftsausgabe** | Die tatsächliche Auswertung liefert ihre Herkunft in der bestehenden Modulgrenze neben dem regulären Ergebnis, mit explizitem belegtem leeren Ausdrucksbeitrag. Die bestehenden `CauseSet`-, Instanz- und Auswertungsformen gelten vollständig. | Erfordert die konkrete ergänzte Bindung der beiden Auswertungswege und den vollständigen gemeinsamen Form-, Fehler- und Wirkungsnachweis. |

## Konsequenzen

- Die Ursache jedes neu festgehaltenen Regelresultats trägt ein gültiges `CauseSet`, auch bei einem konstanten
  Ausdruck im Schritt. Die belegte leere Menge wird ausschließlich als aufruflokaler
  Ausdrucksbeitrag dargestellt. Die tatsächliche fachlich erforderliche Objektgrundlage trägt ihre Menge bei.
- Die bestehende geschlossene `CauseSet`-Form, der Ergebnis-Codec, die gespeicherte Herkunft und die
  öffentliche Instanzabfrage behalten ihre gültige Datendarstellung. Bestandsresultate ohne Menge bleiben
  unbekannt. Die ergänzten internen Auswertungsformen benutzen ausschließlich den bisherigen Modulpfad.
- Vor Bau der vollständigen Prozessauswertung sind die konkreten Leser, Wert-/Ursachenbindung, regulären
  Ergebnis- und Wirkungsaufrufe und ihre Fehler-/Wiederanlaufpfade mit den bestehenden Formprüfungen abzustimmen.
  Zusätzliche produktive Ausdrucks- und Schrittarten verwenden dieselbe Bindung nach ihren jeweiligen
  vorhandenen Liefer- und Abnahmepflichten.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| Reguläre Ausdrucks- und Vertragsfälle | Tatsächliche direkte und relationale Auswertung, zulässige beide Formen des Ausdrucksbeitrags, tatsächliche Root-`$id`-Grundlage, gelesene Abwesenheit und leere Kantenmenge. Vollständige Regel-/Feldform, `resultSteps`-Bindung und vorhandene direkte Beobachtung beider Kandidaten in demselben Aufruf. | `make test` |
| Reguläre Ergebnis-/Codec-/Prozessfälle | Beide tatsächlichen Ergebniserzeuger (`ProcessKernel` und `ProcessStandwahl`), neue Ergebnisse aus ihren tatsächlichen Mengen, Erhalt bereits festgehaltener gültiger/älterer unbekannter Ursachen beim erneuten Schreiben; geschlossener Ergebnisübergang und Wiederlesung. Fällige fehlerhafte Herkunftsausgabe und bestehender ungültiger Ursachenwert mit wirkungslosem per-Instanz-Fehlerabschluss; vorübergehende Störung, Ladefehler, historische Herkunft, gültiger Abbruch und Statusabfrage nach ihrem bestehenden Vertrag. | `make test` |
| Regulärer PostgreSQL-Durchstich | Abgeschlossene reguläre Entscheidung und tatsächlicher gewählter Kandidaten-/Wirkpfad samt gespeicherten Ergebnisursachen vor/nach Commit und Wiederanlauf. Feld-, Weg-, Entscheidungs-, Versions-, Instanz- und Auditbelege bleiben erhalten. Die speichergebundene Memory-Kompositionsprobe der bestehenden 545-Abnahme bleibt ein eigener Träger. | `make integration-test`, `make e2e-embedded`, `make keycloak-e2e-embedded` |
| Bestehende Formprüfung und unabhängige Verifikation | Vorherige konstruktive Nachweise der tatsächlichen direkten Lesung und der Prozess-/Ausdrucksformen, vollständige additive Schnittstellen- und Ergebnisbindung am gebauten Produkt. Die bestehenden Security- und E2E-Abnahmepflichten einschließlich der Fälle zu [SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 7 l) gelten vollständig. | `make process-proof-check`, `make spec-abdeckung`, `make gates` |

## Re-Evaluierungs-Trigger

Eine weitere erlaubte fachliche Eingangsform, deren tatsächliche Standursachen in den ergänzten Auswertungsformen
nicht vollständig abgebildet werden können, oder eine Änderung des geschlossenen Erzeuger- und Standbegriffs nach
[SPEC-402](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger) Nr. 1, 2 und 7 a).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-22 | Proposed | slice-566 |
| 2026-12-22 | Accepted. Operatorfreigabe der gemeinsam nachgeprüften R2-Fassung. | [Nachschau](../../reviews/2026-12-22-slice-566-adr-0151-spec-plan-nachschau.md) |
