# ADR-0047: Zieländerungen mit zweiter Person und Neuableitung

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0010](0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0046](0046-urheber-und-prozessbefehle.md),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)

**Schärft:** [`ARC-005`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-096`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
[`SPEC-402`](../../../spec/specification.md#spec-402--urheber-erzeuger-causes-und-träger),
[`SPEC-404`](../../../spec/specification.md#spec-404--eigene-vorteile-durch-konten-und-zuordnungen-in-zielen),
[`SPEC-407`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-408`](../../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme),
[`SPEC-409`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-410`](../../../spec/specification.md#5-metriken-und-tracing-felder)

## Kontext

Die Abbildung eines Ziels mit Geltungsbereich und Positivliste bestimmt, welche Konten und Zuordnungen der Sollzustand
verlangt; die automatische Erstübernahme bestimmt, welche vorhandenen Konten ein Auftrag verwaltet.
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) l) verlangt für jede Änderung der Abbildung und
jedes Einschalten der Erstübernahme die Freigabe durch eine zweite Person; das Ausschalten wirkt sofort. Eine Prüfung
auf eigene Vorteile nach [`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h) findet für diese
Änderungen nicht statt. Die übrige Connector-Konfiguration legt allein der Betreiber fest. Mit der Freigabe folgt der
Sollzustand aller betroffenen Identitäten dem neuen Stand.

Entscheidungsdruck: Eine Abbildung wirkt auf alle Identitäten, auch auf die der Pflegenden. Eine Prüfung auf eigene
Vorteile wiese die Änderung ab, die jeder aktiven Identität ein Konto abverlangt, und eine Freigabe, deren Neuableitung
an einem einzigen Paar scheitert, dürfte weder den Stand zurückhalten noch die übrigen warten lassen.

## Entscheidung

Wir wählen **vorgelegte Änderungen, die erst die Freigabe durch eine zweite Person wirksam macht, an Stelle der Prüfung
auf eigene Vorteile, und eine in derselben Transaktion angelegte, in Gruppen fortsetzbare Neuableitung**.

1. **Vorlegen und Freigeben.** Je Ziel ist höchstens eine Änderung offen; freigegeben wird genau ihr Inhalt, mit eigener
   Berechtigung von einem anderen Principal, mit eingebundener Identitätsverwaltung von einer anderen Person. Ablehnen
   und Zurückziehen lassen den Stand unverändert. Freigegeben wird nicht, solange die vorlegende Person gesperrt oder
   ausgeschieden ist ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
   [`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 12). Außer
   dem Ausschalten der Erstübernahme ändert keine Handlung eines Mandanten den Stand ohne Freigabe; ein Ziel ohne
   freigegebene Abbildung erhält keine Aufträge.
2. **Freigabe statt Prüfung.** Das Framework prüft diese Änderungen nicht auf eigene Vorteile. Vorlegende und
   Freigebende sind für das, was allein wegen der Freigabe folgt, nicht auslösend
   ([ADR-0046](0046-urheber-und-prozessbefehle.md)); sonst gilt die Prüfung nach
   [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md) unverändert.
3. **Wirksamwerden.** Die Freigabe schreibt Stand, Audit und Neuableitung in einer Transaktion unter dem Rechtezähler.
   Vorhandene Aufträge behalten ihre versionierte Abbildung.
4. **Neuableitung.** Ein Worker leitet je Subjekt und Ziel den Sollzustand nach dem neuen Stand ab, in Gruppen, mit
   Cursor, Lease und Fencing, nach Abbruch oder Restore fortsetzbar und ohne doppelte Aufträge. Ein scheiterndes Paar
   hält die anderen nicht auf; es wird wiederholt und nach der Höchstzahl der Versuche zur manuellen Wiederaufnahme
   ausgewiesen. Eine spätere Freigabe derselben Art, das Entfernen des Ziels oder, bei der Erstübernahme, das
   Ausschalten lösen sie ab. Wer selbst oder dessen Person betroffen ist, nimmt eine an seiner Identität gescheiterte
   Ableitung nicht wieder auf ([`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung)).
5. **Betreiber.** Die übrige Connector-Konfiguration und die Bindungen legt allein der Betreiber fest; kein Driving Port
   nimmt sie an. Wie die Bindungen das Framework erreichen, legt
   [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) fest.

## Verglichene Alternativen

Zum Schutz der Änderung:

| Option | Pro | Contra |
|---|---|---|
| A — Freigabe durch eine zweite Person statt Prüfung auf eigene Vorteile (**gewählt**) | Abbildungen für alle bleiben möglich; zwei Personen verantworten die Wirkung; kein Auswerten aller Identitäten beim Freigeben | Beide können sich darin begünstigen; jedes Ziel braucht zwei Personen |
| B — Prüfung auf eigene Vorteile, auch bei Zieländerungen | Dieselbe Regel auf jedem Weg | Jede Änderung, die allen und damit auch den Pflegenden ein Konto abverlangt, wäre abgewiesen; spätere Zuweisungen erfasst die Prüfung nicht; vom Lastenheft ausgeschlossen |
| C — Direkte Änderung mit Audit | Kein Verfahren | Eine Person allein setzte Konten und Rechte in Zielen; vom Lastenheft ausgeschlossen |
| D — Abbildung allein durch den Betreiber | Keine Freigabe im Framework | Mandanten könnten ihre Ziele nicht pflegen, und eine Person allein änderte die Wirkung |
| E — Abbildung als Teil eines signierten Regelpakets | Ein Freigabeverfahren für alles Deklarative | Jede Änderung eines Ziels bräuchte ein neues Paket mit Signaturschlüsseln statt der Berechtigung eines Principals |

Zur Ableitung nach der Freigabe:

| Option | Pro | Contra |
|---|---|---|
| A — Auftrag in der Transaktion der Freigabe, Abarbeitung in Gruppen (**gewählt**) | Nach Abbruch fortsetzbar; Freigabe bleibt kurz; Fehler einzelner Paare sind sichtbar | Bis zum Ende gelten alte und neue Sollstände nebeneinander; ein weiterer Worker im Betrieb |
| B — Alle Paare in der Transaktion der Freigabe | Sofort konsistent | Dauer wächst mit dem Bestand; ein scheiterndes Paar verhindert die Freigabe |
| C — Erst bei der nächsten Änderung eines Paars oder der Drift-Prüfung ableiten | Kein eigener Auftrag | [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) l) verlangt, dass die Aufträge mit der Freigabe entstehen; Paare ohne Änderung blieben auf dem alten Stand |

## Konsequenzen

- Positiv: Eine Person allein ändert weder Abbildung noch Erstübernahme; das Ausschalten bleibt sofort möglich.
- Negativ: Wer mit einer zweiten Person freigibt, kann sich darin begünstigen, auch erst über eine spätere Zuweisung;
  beide stehen dafür ein.
- Negativ: Ohne Identitätsverwaltung unterscheidet das Framework nur Principals; eine Person mit zwei Principals ändert
  allein.
- Negativ: Wer die übrige Connector-Konfiguration oder eine Bindung festlegt, kann allein ändern, wo und womit ein
  Auftrag wirkt.
- Negativ: Eine Zuordnung zu einem Zielobjekt, das die Positivliste nicht mehr nennt, bleibt im Ziel und wird nur als
  Abweichung gemeldet. Entzogen wird sie allein, wenn zuerst eine Änderung sie bei belassener Positivliste nicht mehr
  verlangt und erst danach eine weitere das Objekt aus der Liste nimmt.
- Negativ: Die Neuableitung erzeugt Last nach der Zahl der Subjekte; Paare in Quarantäne brauchen eine Handlung.
- Negativ: Ein Mandant braucht zwei Principals, mit Identitätsverwaltung zwei Personen, um ein Ziel einzurichten.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Ohne Identitätsverwaltung ändert eine Person mit zwei Principals Abbildung oder Erstübernahme allein (`THR-052`) | `ARC-096` | Ohne Identitäten unterscheidet das Framework allein Principals | eine solche Änderung zu Gunsten der Person wirkt (Messgröße: ein Fall) |
| Wer die übrige Connector-Konfiguration oder eine Bindung festlegt, ändert ohne Freigabe, wo und womit ein Auftrag wirkt (`THR-046`, `THR-052`) | `ARC-096` | Connector-Konfiguration und Bindung liegen beim Betreiber; eine Freigabe durch Principals eines Mandanten gilt für Abbildung und Erstübernahme | das Lastenheft die Konfiguration der Connectoren in die Hand der Mandanten legt |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Autorisierungs-E2E | `POL-E2E-050`, `POL-E2E-053` bis `POL-E2E-056` ([`SPEC-399`](../../../spec/specification.md#spec-399--autorisierung-e2e-szenarien-messung-und-gates)) | `make authz-e2e-embedded`, `make authz-e2e-distributed` |
| Governance-E2E | `GOV-E2E-020`: Freigeben und Ablehnen als entscheidende Handlung ([`SPEC-317`](../../../spec/specification.md#spec-317--governance-e2e-szenarien-und-gates)) | `make governance-e2e-embedded`, `make governance-e2e-distributed` |
| Port-Contract-Fixtures | Von zwei gleichzeitigen Vorlagen zu einem Ziel gelingt genau eine ([`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)) | `make contract-test` |
| Security-Negativtests | `SEC-60` und `SEC-61` ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft eine Prüfung auf eigene Vorteile oder weitere Freigebende für Zieländerungen verlangt, oder die
  Konfiguration der Connectoren in die Hand der Mandanten legt;
- ein Zeitwert zwischen Freigabe und Wirkung zugesagt wird, den die Neuableitung im Bestand des Lastprofils verfehlt;
- eine Änderung eines Ziels ohne Freigabe wirksam wird (Messgröße: ein Fall in `SEC-61`);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
