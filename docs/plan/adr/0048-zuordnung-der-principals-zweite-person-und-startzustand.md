# ADR-0048: Zuordnung der Principals im Framework mit zweiter Person und Startzustand

**Status:** Accepted

**Datum:** 2026-11-28

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
[ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)

**Schärft:** [`ARC-016`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-026`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-055`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-089`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-24.a`](../../../spec/specification.md#lh-fa-24a--zuordnung-der-principals),
[`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
[`SPEC-092`](../../../spec/specification.md#spec-092--providerneutraler-securitycontext),
[`SPEC-346`](../../../spec/specification.md#spec-346--zuordnung-der-principals),
[`SPEC-347`](../../../spec/specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber),
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
[`SPEC-349`](../../../spec/specification.md#spec-349--principal-zuordnung-ports-berechtigungen-audit-und-datensätze),
[`SPEC-350`](../../../spec/specification.md#spec-350--fehlercodes-der-principal-zuordnung-und-der-unterschriften),
[`SPEC-351`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-353`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-355`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

Ein Principal ist durch Aussteller und Kennung bestimmt, und welcher Principal welche Identität ist, führt das Framework
selbst ([`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung)). An dieser Angabe hängen
die Vier-Augen-Regel, die entscheidenden Handlungen und der Vergleich, ob zwei Handelnde dieselbe Person sind
([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)). Wer die Zuordnung allein
ändern kann, kann sich eine scheinbar zweite Person schaffen oder in fremdem Namen handeln.

Ein neuer Mandant hat weder Identitäten noch Zuordnungen, und das Framework hat keinen Startweg, der Rechte zuteilt
([`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell)). Eine Regel, die von Anfang an eine zweite
Person verlangt, wäre dort nicht erfüllbar. Auch später können die handlungsfähigen Personen fehlen, etwa nach einem
Austritt oder dem Wegfall eines Ausstellers.

## Entscheidung

Wir wählen **die Zuordnung von Principals zu Identitäten als eigene Daten der IAM-Module mit eigenen Use Cases: Sie ist
allein maßgeblich, und außerhalb eines begrenzten Startzustands wirkt jede Änderung erst mit der Zustimmung einer
zweiten Person**.

1. **Maßgeblich ist die Zuordnung** ([`ARC-089`](../../../spec/architecture.md#1-komponenten-übersicht),
   `open-iam-identity`). Je Mandant gibt es höchstens eine Identität je Principal. Sie wird bei jedem Aufruf vor der
   Berechtigung in der Transaktion der Operation bestimmt. Eine Identität, die ein Driving Adapter nennt, ist höchstens
   eine Angabe; weicht sie ab, wird abgewiesen. Providerspezifische Claims oder Adapter bestimmen nicht, wer jemand ist
   ([`SPEC-346`](../../../spec/specification.md#spec-346--zuordnung-der-principals)).
2. **Eigener Schreibweg.** Zuordnen, Ändern und Lösen laufen allein über die Use Cases der Zuordnung, nicht als
   Attribut oder Relation über die Objektverwaltung. Niemand ändert die Zuordnung des eigenen Principals, und niemand
   ordnet einen Principal einer Identität der eigenen Person zu oder löst eine solche Zuordnung.
3. **Zweite Person.** Eine Änderung ist eine Anforderung, auch über eine Liste, die erst mit der Zustimmung als Ganzes
   wirkt, bis dahin nichts ändert und zurückgezogen, abgelehnt werden, verfallen und entfallen kann.
4. **Startzustand.** Ein neuer Mandant ordnet ohne Zustimmung zu. Der Startzustand endet, sobald zwei verschiedene
   Personen eine Zuordnung haben oder hatten, und kehrt nicht von selbst wieder. Öffnen kann ihn danach nur der
   Betreiber, befristet und über einen Eingang, den kein Principal und keine Policy erreicht
   ([ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md),
   [`SPEC-347`](../../../spec/specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber)).
5. **Ein Vertrag für „dieselbe Person“.** Der Vertrag `PrincipalIdentity` liefert allen Modulen Identität, Person und
   Vergleich; die Module vergleichen Personen allein über ihn
   ([`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person)).
6. **Datenschutz und Restore.** Nach dem Löschen einer Identität hält die Zuordnung den Principal nur noch als Suchwert,
   gebildet mit einem Schlüssel des Mandanten hinter dem Port `LookupKeyProvider`, außerhalb des Frameworks verwahrt.
   Nach einem Restore gelten die Zuordnungen und der Startzustand des Sicherungsstands; mit der Restore-Angabe der
   Initialisierung ([ADR-0056](0056-ausdrueckliche-initialisierung-und-integrationen.md)) entfallen offene
   Anforderungen, und Öffnungen werden geschlossen. Ohne die Angabe wirkt eine im wiederhergestellten Stand offene
   Öffnung bis zu ihrem Ende.

Zustände, Prüfreihenfolgen, Fristen und Fehlercodes legt die Spezifikation fest (`Schärft:`).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Zuordnung im Framework, zweite Person außerhalb des Startzustands (gewählt)** | Eine Aussage darüber, wer ein Principal ist, für jede Komposition und jeden Identity Provider; „dieselbe Person“ ist auch über mehrere Konten erkennbar; keine Änderung allein | Eigene Daten, Use Cases und ein Startablauf je Mandant; jede spätere Änderung braucht zwei handlungsfähige Personen; ein Zähler je Mandant serialisiert Änderungen und Entscheidungen |
| B — Die Identität kommt aus einem Claim des Tokens oder aus dem Driving Adapter | Keine Daten und keine Verwaltung im Framework; die Zuordnung entsteht dort, wo die Konten entstehen | Wer den Claim oder den Adapter konfiguriert, bestimmt, wer wer ist, ohne zweite Person und ohne Audit des Frameworks; jede Anbindung bildet die Angabe anders; widerspricht [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) |
| C — Zuordnung als Attribut oder Relation der Identität, geschrieben über die Objektverwaltung und von der Policy geschützt | Kein eigenes Konzept; Versionierung und Audit der Objektverwaltung | Die Policy ist je Mandant konfigurierbar; eine berechtigte Person, eine Regel oder ein Import könnte allein eine zweite Person erzeugen |
| D — Eigene Use Cases, berechtigt und auditiert, ohne zweite Person | Einfacher Ablauf; kein Startzustand und kein Eingang des Betreibers nötig | Wer das Zuordnen darf, hebt jede Vier-Augen-Regel allein auf; Abnahmekriterien von [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) wären verfehlt |
| E — Zweite Person von Anfang an, die ersten Zuordnungen setzt ein Startweg des Frameworks oder der Betreiber | Kein Zeitraum, in dem eine Person allein zuordnet | Ein weiterer Weg am Berechtigungsmodell vorbei, der festlegt, wer wer ist; widerspricht dem Startzustand, den [`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) verlangt |

Für das Fehlen handlungsfähiger Personen wurden zusätzlich verglichen:

| Option | Pro | Contra |
|---|---|---|
| **A — Befristetes Öffnen allein durch den Betreiber (gewählt)** | Ausweg ohne Recht im Mandanten; Beginn, Ende und jede Zuordnung stehen im Audit | Während der Öffnung handelt eine Person allein; der Auslöser ist außerhalb des Frameworks abzusichern |
| B — Der Startzustand kehrt von selbst zurück, sobald weniger als zwei Personen handeln können | Kein Eingriff von außen | Austritt, Sperre oder Löschen wären Wege, die zweite Person abzuschaffen |
| C — Kein Wiederöffnen | Keine Ausnahme von der zweiten Person | Ein Mandant ohne zwei handlungsfähige Personen bliebe dauerhaft ohne Zuordnung neuer Principals |

## Konsequenzen

- Positiv: Wer ein Principal ist, steht an einer Stelle, ist auditiert und unabhängig vom Identity Provider.
- Positiv: Ein neuer Mandant kommt ohne Startweg aus, der Rechte zuteilt.
- Negativ: Nach dem Startzustand braucht jede Zuordnung zwei handlungsfähige Personen neben der betroffenen Identität.
- Negativ: Im Startzustand, auch im wieder geöffneten, kann eine berechtigte Person allein Principals zuordnen und so
  eine scheinbar zweite Person schaffen; diese Zuordnungen bestehen fort.
- Negativ: Jeder Aufruf mit Mandantenkontext liest die Zuordnung in seiner Transaktion.
- Negativ: Ein Restore belebt gelöste oder geänderte Zuordnungen und kann den Startzustand wiederherstellen.
- Negativ: Ein weiterer Pflicht-Port und je Mandant weitere Schlüssel, die der Betreiber nicht vernichten darf,
  solange Daten oder Sicherungen sie nennen.
- Negativ: Ein Principal ohne zugeordnete Identität ist von anderen nur als Principal unterscheidbar.
- Folgepflicht: Die Anwenderdokumentation beschreibt den Start eines Mandanten, das Wiederöffnen und die Pflicht, den
  Auslöser abzusichern
  ([`SPEC-347`](../../../spec/specification.md#spec-347--wiederöffnen-des-startzustands-durch-den-betreiber)).

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Im Startzustand, auch im wieder geöffneten, handelt eine Person allein und kann eine scheinbar zweite Person schaffen; der Betreiber bestimmt die Öffnungen, und ein Restore belebt gelöste Zuordnungen (`THR-041`) | `ARC-089` | Ein neuer Mandant kommt so ohne Startweg aus, der Rechte zuteilt; die Öffnung ist allein dem Betreiber möglich, befristet und auditiert, und jede dabei wirksame Zuordnung ist gekennzeichnet | eine im Startzustand oder durch einen Restore wirksame Zuordnung dazu führt, dass eine Person allein eine Handlung zweier Personen ausführt (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Governance-E2E mit steuerbarer Uhr | `GOV-E2E-016` bis `GOV-E2E-020` und `GOV-E2E-023`: Startzustand, zweite Person, Wiederöffnen, gelöschte Identität, entscheidende Handlungen, offene Anforderungen | `make governance-e2e-embedded`, `make governance-e2e-distributed` |
| Sicherheitsfall | `SEC-40`: keine Zuordnung und keine Handlung über eigene, vorgetäuschte oder umgehende Wege | `make security-negative-test` |
| Port-Contract-Fixtures | Die Fälle der Gleichzeitigkeit nach [`SPEC-349`](../../../spec/specification.md#spec-349--principal-zuordnung-ports-berechtigungen-audit-und-datensätze) Nr. 5 | `make contract-test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft verlangt oder zulässt, die Zuordnung aus einem externen System oder aus dem Token zu übernehmen;
- eine Zuordnung außerhalb von Startzustand und Öffnung ohne zweite Person wirksam wird oder eine entscheidende Handlung
  zweier Principals derselben zugeordneten Person gelingt (Messgröße: ein Fall);
- Betreiber den Startzustand wiederkehrend öffnen müssen, um den regulären Betrieb zu führen;
- das Lesen der Zuordnung je Aufruf die Zielwerte von
  [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) verfehlen lässt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-28 | Proposed | — |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
