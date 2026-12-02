# ADR-0049: Verträge des Kerns für mitwirkende Module, ruhende Beziehungen, Organisation und Dienstidentitäten

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-47`](../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte),
[`LH-FA-48`](../../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt),
[`LH-FA-49`](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-26`](../../../spec/lastenheft.md#lh-fa-26--iam-iga-funktionen-als-einbettbare-libraries),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-QA-38`](../../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten),
[ADR-0008](0008-generischer-framework-kern.md), [ADR-0026](0026-lebenszyklus-der-identitaet.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md), [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0051](0051-fuehrende-quellen-und-bestandsaufnahme.md), [ADR-0053](0053-genehmigungsstufen-und-vertretung.md)

**Schärft:** [`ARC-002`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-091`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-092`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-47.a`](../../../spec/specification.md#lh-fa-47a--organisationsstruktur-und-vorgesetzte),
[`LH-FA-49.a`](../../../spec/specification.md#lh-fa-49a--dienstidentitäten),
[`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-231`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-337`](../../../spec/specification.md#spec-337--organisationsstruktur-und-vorgesetzte),
[`SPEC-338`](../../../spec/specification.md#spec-338--identitätsart-dienstidentität-und-verantwortliche),
[`SPEC-339`](../../../spec/specification.md#spec-339--datierter-eintritt-austritt-und-wiedereintritt),
[`SPEC-340`](../../../spec/specification.md#spec-340--ruhende-beziehungen),
[`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze),
[`SPEC-342`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-343`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-345`](../../../spec/specification.md#spec-345--fehlercodes-zu-organisation-datierung-dienstidentitäten-und-ruhenden-beziehungen),
[`SPEC-366`](../../../spec/specification.md#spec-366--quellen-und-bestandsaufnahme-ports-berechtigungen-audit-ereignisse-und-datensätze)

## Kontext

Die IAM-Module müssen in Änderungen und Auswertungen des generischen Kerns mitwirken: Eine Beziehung, die beim Austritt
entsteht, ruht sofort ([`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)), geführte und
geschützte Merkmale ändert kein anderer Weg, und aus ruhenden Beziehungen folgt nichts Gewährendes, Verbote wirken aber
weiter. Der Kern darf die IAM-Module dabei nicht kennen ([ADR-0008](0008-generischer-framework-kern.md)).

Zugleich verlangt das Lastenheft Organisationsbäume mit Vorgesetzten, die genehmigen können
([`LH-FA-47`](../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte)), und Dienstidentitäten mit
verantwortlicher Person ([`LH-FA-49`](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten)). Wer diese
Beziehungen frei schreiben kann, bestimmt, wer entscheidet. Zustände und datierte Übergänge der Identität entscheidet
[ADR-0026](0026-lebenszyklus-der-identitaet.md).

## Entscheidung

Wir wählen **Verträge in `blf-api`, über die Module in der Transaktion und in der Auswertung des Kerns mitwirken, und
Organisation, Dienstidentitäten und ruhende Beziehungen als von `open-iam-identity` verwaltete Daten mit eigenen Use
Cases**.

1. **Verträge des Kerns.**
   - `MutationParticipant`: sperrt zu Beginn einer Objekt- oder Relationsänderung und schreibt vor dem Commit mit; er
     weist nichts ab.
   - `MutationGuard`: erlaubt oder weist eine Änderung in ihrer Transaktion ab, zusätzlich zur Berechtigung.
   - `RestrictedRelationSource`: nennt der Auswertung die ruhenden Relationen eines Mandanten.
   - `RestrictionRecalculation`: legt Neuberechnungsaufgaben an, wenn sich eine Einschränkung ändert.

   Die ersten drei implementieren Module, den vierten der Kern. Ist ein teilnehmerpflichtiger Typ registriert und fehlt
   ein Pflichtvertrag, startet die Komposition nicht
   ([`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)).
2. **Verwaltete Typen und Relationen.** Einheiten, Zugehörigkeit, Vorgesetzte und Verantwortliche sind Objekte und
   Relationen des Objektmodells, geschrieben allein über Use Cases der IAM-Module; Objektports, Befehle und Regelpakete
   lesen sie nur.
3. **Organisation** ([`ARC-091`](../../../spec/architecture.md#1-komponenten-übersicht)). Die Einheiten eines Mandanten
   bilden Bäume ohne Zyklen, abgesichert durch einen Zähler je Mandant. Niemand setzt die Vorgesetzte der eigenen
   Person; wer sie zuletzt gesetzt hat, wird festgehalten. Wie die Vorgesetzte genehmigt, entscheiden
   [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md) und, als Stufe der Genehmigung,
   [ADR-0053](0053-genehmigungsstufen-und-vertretung.md).
4. **Dienstidentitäten.** Die Art `PERSON` oder `SERVICE` steht unveränderlich am Datensatz der Identität. Eine
   Dienstidentität hat eine verantwortliche Person; fällt sie weg, entstehen Eintrag und Ereignis, neue Zuweisungen
   scheitern, und nichts wird selbsttätig deaktiviert. Beide gelten als dieselbe Person
   ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)), auch für die Funktionstrennung;
   deshalb ist das Benennen einer Verantwortlichen ein Prüfpunkt, und der Vertrag `AssignmentRevision` serialisiert
   Änderungen an beiden ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
   [`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze)).
5. **Ruhende Beziehungen** ([`ARC-092`](../../../spec/architecture.md#1-komponenten-übersicht)). Beim Austritt entsteht
   je Beziehung und Stellung ein Ruheeintrag. Die Auswertung läuft mit allen und ohne die ruhenden Relationen; weichen
   die Sichten ab, ist der Wert unbestimmt, und nichts Gewährendes folgt daraus. Erst die Bestätigung durch eine
   unbeteiligte Person hebt die Ruhe auf, auch für eine entfernte und neu angelegte gleiche Beziehung.
6. **Datierung.** Alle Kalendertage des Lebenszyklus gelten in einer Zeitzone der Installation; je Mandant wird die
   angewandte festgehalten und ein Wechsel auditiert
   ([`SPEC-339`](../../../spec/specification.md#spec-339--datierter-eintritt-austritt-und-wiedereintritt) Nr. 2).

Prüfreihenfolgen, Berechtigungen, Datensätze und Fehlercodes legt die Spezifikation fest (`Schärft:`).

## Verglichene Alternativen

Für das Mitwirken der Module:

| Option | Pro | Contra |
|---|---|---|
| **A — Verträge in `blf-api`, Mitwirkung in derselben Transaktion (gewählt)** | Der Kern bleibt ohne IAM-Wissen; Schutz und Mitschreiben gelten auf jedem Schreibweg ohne Zeitfenster | Weitere öffentliche Verträge mit fester Sperrreihenfolge; jede Mutation läuft durch sie |
| B — Der Kern kennt Identitäten und Ruhezustände selbst | Keine Verträge; ein direkter Aufruf | Der Kern hinge an IAM-Begriffen, entgegen [ADR-0008](0008-generischer-framework-kern.md) |
| C — Die Module reagieren nach dem Commit auf Ereignisse | Lose Kopplung; kurze Transaktionen | Bis zur Verarbeitung wirken Beziehungen, die ruhen oder abzuweisen wären |
| D — Schutz nur in den Driving Ports der IAM-Module | Kein Eingriff in den Kern | Objektports, Befehle und Regeln umgehen ihn |

Für Organisation und Dienstidentitäten:

| Option | Pro | Contra |
|---|---|---|
| **A — Verwaltete Relationen und Art am Datensatz, eigene Use Cases (gewählt)** | Regeln und Berechtigungsmodell lesen sie wie andere Beziehungen; Zyklen und Selbstausschluss stehen an einer Stelle | Eigene Ports und ein Zähler je Mandant, der Strukturänderungen serialisiert |
| B — Freie Relationen und Attribute über die Objektverwaltung | Kein eigener Code; frei erweiterbar | Wer schreiben darf, setzt sich eine Vorgesetzte oder ändert die Art; Zyklen unter Gleichzeitigkeit sind nicht gesichert |
| C — Eigene Tabellen außerhalb des Objektmodells | Zugeschnittene Abfragen und Prüfungen | Regeln und Berechtigungsmodell bräuchten einen zweiten Weg zu diesen Beziehungen |
| D — Dienstidentität als eigener Typ | Eigene Attribute und Regeln | Lebenszyklus, Zuweisungen, Rezertifizierung und Berichte wären doppelt zu führen |

Für Beziehungen nach einem Austritt:

| Option | Pro | Contra |
|---|---|---|
| **A — Ruheeintrag und Auswertung mit und ohne ruhende Relationen (gewählt)** | Nichts Gewährendes, Verbote wirken; die Struktur bleibt für eine Rückkehr erhalten | Doppelte Auswertung; unbestimmte Werte muss jeder Leser behandeln |
| B — Beziehungen beim Austritt löschen | Einfache Auswertung | Verbote aus Beziehungen entfielen, und die Struktur ginge verloren; widerspricht [`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) |
| C — Ruhende Relationen in der Auswertung nur ausblenden | Eine Auswertung | Eine verneinte Bedingung würde durch das Ausblenden erfüllt und gäbe Rechte |
| D — Beziehungen leben bei der Rückkehr von selbst auf | Kein Aufwand bei der Rückkehr | Alte Rechte kehren ungeprüft zurück; widerspricht der verlangten Bestätigung |

Für die Zeitzone der Datierung:

| Option | Pro | Contra |
|---|---|---|
| **A — Eine Zeitzone je Installation, je Mandant festgehalten (gewählt)** | Eine Regel für alle Fälligkeiten; ein Wechsel ist erkennbar und auditiert | Mandanten in anderen Zeitzonen erleben verschobene Tagesgrenzen |
| B — Zeitzone je Mandant | Passende Tagesgrenzen | Eine weitere Mandanteneinstellung mit Wechselregeln, die das Lastenheft nicht verlangt |
| C — Zeitpunkte statt Kalendertage | Keine Zeitzone nötig | Eintritt und Austritt werden als Tage verwaltet; jeder Aufrufer müsste umrechnen |

## Konsequenzen

- Positiv: Der Kern bleibt generisch und ist ohne die IAM-Module nutzbar.
- Positiv: Kein Schreibweg umgeht geschützte Merkmale, verwaltete Relationen oder das Ruhen.
- Negativ: Wo ruhende Relationen erreicht werden, kostet die Auswertung zwei Durchläufe.
- Negativ: Unbestimmte Werte lassen Validierungen, Entscheidungen, Abfragen und Aufträge scheitern, bis bestätigt ist.
- Negativ: Nach jeder Rückkehr braucht es Handarbeit einer unbeteiligten Person.
- Negativ: Eine Dienstidentität ohne wirksame Verantwortliche bleibt aktiv; wer die Verantwortung abgibt, kann
  Zugangsdaten behalten.
- Negativ: Nach einem Restore lebt eine nach der Sicherung entfernte Vorgesetzte oder Verantwortliche wieder auf.
- Negativ: Eine Zeitzone je Installation gilt auch für Mandanten in anderen Zeitzonen.
- Folgepflicht: Ein eigener Persistenzadapter erfüllt die Vertragsfälle der Gleichzeitigkeit.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Eine Dienstidentität ohne wirksame Verantwortliche bleibt aktiv, und wer die Verantwortung abgibt, kann ihre Zugangsdaten behalten und mit ihr handeln (`THR-040`) | `ARC-091` | Zugangsdaten sind nicht Gegenstand des Systems; bis zur Neubesetzung sind neue Zuweisungen abgewiesen, und der Wegfall wird als Ereignis eskaliert | eine frühere Verantwortliche mit behaltenen Zugangsdaten eine ungewollte Wirkung erreicht (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest | Der generische Kern hat keine Abhängigkeit auf IAM-Module ([`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln)) | `make architecture-check` |
| Identitäts-E2E mit steuerbarer Uhr | `IDN-E2E-001` bis `IDN-E2E-005` und `IDN-E2E-013` bis `IDN-E2E-017`; Zeitzone: `IDN-E2E-012` | `make identity-e2e-embedded`, `make identity-e2e-distributed` |
| Sicherheitsfälle | `SEC-37` (Beeinflussung der Genehmigung), `SEC-39` (ruhende Beziehungen, Wegfall) | `make security-negative-test` |
| Port-Contract-Fixtures | Zyklen, Wegfall gegen Zuweisung, Austritt gegen Relation und Bestätigung ([`SPEC-341`](../../../spec/specification.md#spec-341--organisation-datierung-und-dienstidentitäten-ports-berechtigungen-audit-ereignisse-und-datensätze) Nr. 5) | `make contract-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft mehrere Einheiten oder Vorgesetzte je Identität, eine änderbare Identitätsart oder eine Zeitzone je
  Mandant verlangt;
- ein Modul einen Eingriff braucht, den keiner der Verträge ausdrückt, oder der Kern dafür IAM-Begriffe bräuchte;
- aus einer ruhenden Beziehung ein Recht, ein Auftrag oder eine Entscheidung folgt (Messgröße: ein Fall);
- die doppelte Auswertung die Zielwerte von
  [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) oder
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) verfehlen lässt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
