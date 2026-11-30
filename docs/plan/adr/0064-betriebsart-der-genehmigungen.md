# ADR-0064: Betriebsart der Genehmigungen: Zwei-Personen- oder Ein-Personen-Betrieb

**Status:** Proposed

**Datum:** 2026-11-30

**Autor:** Architekturentwurf

**Bezug:**
[`LH-QA-18`](../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[`LH-FA-17`](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases),
[`LH-FA-19`](../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft),
[`LH-FA-21`](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0011](0011-threat-modeling-und-security-architecture.md),
[ADR-0013](0013-sbom-und-software-supply-chain-security.md)

**Schärft:** [`SPEC-498`](../../../spec/specification.md#spec-498--nachweis-von-genehmigungen),
[`SPEC-502`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben),
[`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel),
[`SPEC-071`](../../../spec/specification.md#spec-071--ausnahme--und-risikoakzeptanzvertrag),
[`SPEC-079`](../../../spec/specification.md#spec-079--api-abi-kompatibilitätsvertrag),
[`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme),
[`ARC-031`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-032`](../../../spec/architecture.md#1-komponenten-übersicht)

---

## Kontext

Ausnahmen zu Befunden der Lieferkette, Risikoakzeptanzen des Threat Models und die Freigabe eines inkompatiblen Release
sind Genehmigungen, mit denen ein Gate des Projekts etwas durchlässt, das es sonst blockiert
([`SPEC-498`](../../../spec/specification.md#spec-498--nachweis-von-genehmigungen)). Die Zwei-Personen-Regel verlangt
dafür zwei Menschen. Ein Projekt, das nur einer führt, kann dann keine Genehmigung erzeugen: Der erste blockierende
Befund hält jedes Release an. Kommt eine zweite Person dazu, soll die Regel ohne Änderung der Gates wieder gelten.

Der Ein-Personen-Betrieb lockert ein Gate. Die Bedrohung, die er annimmt: „Eine Person genehmigt allein, was sie selbst
beantragt hat, und veröffentlicht damit eine Schwachstelle, ein offenes Risiko oder einen Bruch, den niemand sonst
geprüft hat.“ Die Grenze liegt am Release-Gate und an der Publikation
([`ARC-031`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-032`](../../../spec/architecture.md#1-komponenten-übersicht)). Tragbar ist das, solange es keine zweite Person
gibt: Die Alternative ist kein Release, die Genehmigung bleibt unterschrieben, befristet und im Release-Nachweis
sichtbar, und was keine Ausnahme freigibt, gibt auch eine Selbstfreigabe nicht frei.

Die Vier-Augen-Regeln des laufenden Systems sind nicht Gegenstand dieser Entscheidung.

## Entscheidung

Wir wählen **eine einstellbare Betriebsart mit dem Zwei-Personen-Betrieb als Vorgabe**.

1. Die Betriebsart gilt allein für die Genehmigungen nach
   [`SPEC-498`](../../../spec/specification.md#spec-498--nachweis-von-genehmigungen) Nr. 1.
2. Den Ein-Personen-Betrieb setzt allein die geschützte Einstellung des Release-Prozesses, aus der auch der
   Vertrauensanker kommt, mit Begründung. Eine Angabe im geprüften Stand wird abgewiesen; ohne Einstellung gelten zwei
   Personen.
3. Er hebt allein das Verbot der Selbstfreigabe auf. Unterschrift je Rolle, Höchstdauern, die eine Verlängerung und die
   nicht ausnehmbaren Verstöße bleiben.
4. Der Release-Nachweis weist die Betriebsart und jede Selbstfreigabe aus.
5. Maßgeblich ist die Betriebsart bei der Prüfung: Nach dem Wechsel zu zwei Personen gibt eine frühere Selbstfreigabe
   nichts mehr frei.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Allein die Zwei-Personen-Regel | Zwei Menschen bei jeder Genehmigung, soweit der Anker richtig geführt ist | Ein Ein-Personen-Projekt kann keine Ausnahme erzeugen und beim ersten blockierenden Befund nicht mehr veröffentlichen |
| B — Selbstfreigabe immer zulässig | Keine Einstellung | Die zweite Person bleibt auch dann ohne Wirkung, wenn es sie gibt |
| C — Betriebsart in einer Datei des Repositorys | Versioniert und sichtbar | Ein Änderungsantrag könnte die Regel abschalten und im selben Zug die Genehmigung mitbringen |
| **D — Geschützte Einstellung, Vorgabe zwei Personen, Selbstfreigabe ausgewiesen (gewählt)** | Beide Betriebsformen; die Lockerung ist begründet und im Nachweis sichtbar | Der Schutz hängt an der Plattform; das Gate kann ihn nicht prüfen |

Eine eigene ADR statt eines Nachtrags in [ADR-0013](0013-sbom-und-software-supply-chain-security.md): Die Entscheidung
trifft auch Risikoakzeptanzen ([ADR-0011](0011-threat-modeling-und-security-architecture.md)) und
Versionsentscheidungen, lockert ein Gate und hat einen eigenen Trigger.

## Konsequenzen

- Positiv: Ein Projekt mit einer Person kann veröffentlichen; eine zweite Person braucht allein das Entfernen der
  Einstellung und ihren Eintrag im Vertrauensanker.
- Negativ (Preis des Ein-Personen-Betriebs): Niemand sonst prüft eine Genehmigung. Ein Irrtum oder ein übernommener
  Schlüssel einer Person genügt.
- Negativ: Das Gate unterscheidet Personen an den `principal`. Ein Mensch mit zwei Schlüsseln unter zwei `principal`
  erfüllt auch den Zwei-Personen-Betrieb; wer den Anker führt, verhindert das, nicht das Gate. Es erkennt allein
  denselben `publicKey` unter zwei `principal`.
- Negativ: Der Antragsteller ist eine Angabe, die allein die genehmigende Person unterschreibt. Sie kann im
  Zwei-Personen-Betrieb einen anderen Namen eintragen als den eigenen, ohne dass das Gate es merkt.
- Negativ: Ob der Wert, den ein Gate erhält, aus der geschützten Einstellung stammt, prüft es nicht; ein geänderter
  Workflow, der den Wert selbst übergibt, bleibt dem Review überlassen.
- Negativ: Nicht belegt ist, dass die CI-Plattform eine geschützte Einstellung bietet, die auch die Läufe eines
  Änderungsantrags erhalten; ohne sie gelten dort zwei Personen, und `threat-model-check` weist eine selbst genehmigte
  Risikoakzeptanz dort ab.
- Negativ: Beim Wechsel zu zwei Personen blockiert jeder Befund, den eine Selbstfreigabe trug, bis eine zweite Person
  die Verlängerung genehmigt; ist die Verlängerung schon verbraucht, blockiert er wie jeder ausgeschöpfte Befund.
- Folgepflicht: Die Einstellung richtet ein, wer die Berechtigungskonfiguration des Repositorys führt
  ([`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Genehmigungs-Prüfer | Selbstfreigabe allein im Ein-Personen-Betrieb; ungültige Einstellung oder Angabe im geprüften Stand ergibt `ERROR` (`SC-15`, `SC-16`; [`SPEC-116`](../../../spec/specification.md#spec-116--supply-chain-negativtestorakel)) | `make supply-chain-check` |
| Threat-Model-Prüfer | Dasselbe für Risikoakzeptanzen (`TM-08`, `TM-09`; [`SPEC-049`](../../../spec/specification.md#spec-049--security-review-gate)) | `make threat-model-check` |
| ABI-Prüfer | Beide Unterschriften einer Person blockieren allein im Zwei-Personen-Betrieb (`P-05g`; [`SPEC-066`](../../../spec/specification.md#spec-066--negative-publikationsfixtures)) | `make api-compatibility-check` |
| Nachweis-Abgleich | Betriebsart und Selbstfreigaben im Release-Nachweis ([`SPEC-090`](../../../spec/specification.md#spec-090--abgrenzung-und-abnahme)) | `make release-evidence-check` |

## Re-Evaluierungs-Trigger

Erneut prüfen, sobald eine zweite Person genehmigen kann (Messgröße: ein zweiter Mensch ist als Security Owner,
Release-Manager oder Vertretung benannt oder führt Berechtigungen im Repository): Dann endet der Ein-Personen-Betrieb
durch Entfernen der Einstellung. Ebenso, wenn ein Release-Nachweis eine Selbstfreigabe ausweist, obwohl eine solche
Person benannt ist.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-30 | Proposed | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
