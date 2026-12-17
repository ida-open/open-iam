# CR — Reichweite des Notfallentzugs

**Projekt:** ida-open/open-iam  
**Status:** Angenommen (2026-12-17), Lastenheft 0.107.0; Nachtrag der Prüfform nach Review in 0.107.1 (§7)  
**Geänderte Anforderungen:**
[LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h),
[LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k); keine neue Kennung  
**Entscheidung des Auftraggebers (2026-12-17):** angenommen.  
**Änderungsart:** Änderung bestehender Zusagen  

## 1. Ausgangssituation und Motivation

Einen Notfallentzug löst nach
[LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) „ein Principal [aus], dem
die Systemrolle `security-officer` nach
[LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) zugeteilt ist“; die Systemrolle
gilt je Mandant (Glossar „Security Officer“). Ein Vertrauensanker, ein Aussteller oder eine Vertrauensdomäne gilt nach
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) dagegen für „eine nicht
leere Liste von Mandanten oder ausdrücklich alle“. Wie weit der Entzug durch den Security Officer eines Mandanten
reicht, sagt keine Stelle: Er könnte einen Anker auch für die übrigen Mandanten entziehen, für die er gilt, und damit
über die Grenze seines Mandanten wirken, die
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c) sonst zieht („keinen
Principal mit Datenzugriff über Mandanten“).

Dieselbe Lücke hat die Schutzoperation nach
[LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k): Sie schränkt
„Rechte, Vertrauen oder Zugriffe“ ein, und eine Quelle von Sicherheitsinformationen kann nach
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) ebenfalls für mehrere
Mandanten gelten. Sie gehört deshalb in diesen Antrag.

## 2. Ziel und Abgrenzung

Ein Notfallentzug und eine Schutzoperation des Security Officers wirken allein in seinem Mandanten. Einen
Vertrauensanker, der für mehrere oder alle Mandanten gilt, entzieht mandantenübergreifend allein der Betreiber der
Installation. Nicht Gegenstand: eine mandantenübergreifende Schutzoperation (einen solchen Vertrauensanker deckt der
Notfallentzug durch den Betreiber; eine Quelle sperrt ihre Verwaltung nach
[LH-FA-60](../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur) a)); der Weg, auf dem der Betreiber
die Übergabe macht (Sache der Spezifikation).

## 3. Beantragte Lastenheftänderungen

### Notfallentzug: Reichweite

**Beschreibung:** An
[LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h) wird angefügt:

> Ein Notfallentzug durch den Security Officer eines Mandanten wirkt allein in diesem Mandanten
> ([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)), auch bei einem
> Vertrauensanker, Aussteller oder einer Vertrauensdomäne, die nach
> [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) für mehrere oder alle
> Mandanten gelten: Ein betroffener Nachweis wird dann allein in diesem Mandanten nicht mehr angenommen, und ein
> Notfallentzug mit Wirkung in einem anderen Mandanten wird abgewiesen. In mehreren Mandanten wirkt ein Notfallentzug
> allein, wenn ihn der Betreiber der Installation als Übergabe nach
> [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) auslöst; er gilt dann in
> jedem Mandanten, für den der Vertrauensanker, Aussteller oder die Vertrauensdomäne gilt, und steht im Audit jedes
> dieser Mandanten. Für ihn gelten die übrigen Sätze dieses Punkts; an die Stelle der Systemrolle und der Bedingung nach
> [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j) tritt die Übergabe des
> Betreibers, und die Selbstausschlussregeln nach
> [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k) entfallen.

**Akzeptanzkriterien** (neu in
[LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf)):

- **Happy Path (Reichweite):** Gegeben: Ein Vertrauensanker V, der nach
  [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) für die Mandanten A und
  B gilt, und je ein gültiger Nachweis mit V in A und in B. Wenn: der Betreiber der Installation einen Notfallentzug von
  V auslöst. Dann: werden beide Nachweise sofort abgewiesen, und der Entzug steht im Audit von A und im Audit von B.
- **Boundary (Reichweite):** Gegeben: Der Fall von „Happy Path (Reichweite)“. Wenn: der Security Officer von A einen
  Notfallentzug von V auslöst. Dann: wird der Nachweis mit V in A sofort abgewiesen und der in B weiter angenommen, und
  der Entzug steht allein im Audit von A.
- **Negative (Reichweite):** Gegeben: Der Fall von „Happy Path (Reichweite)“. Wenn: der Security Officer von A einen
  Notfallentzug von V mit Wirkung in B oder in allen Mandanten auslösen will. Dann: wird er mit einer eindeutigen
  Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert, und in B wird der Nachweis mit V weiter angenommen.

### Schutzoperation: Reichweite

**Beschreibung:** An [LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k)
wird nach „Die Schutzoperation ergänzt die Wege ohne Erlaubnis der Policy nach
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g).“ eingefügt:

> Sie wirkt allein im Mandanten des auslösenden Security Officers
> ([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)), auch gegenüber einer
> Quelle von Sicherheitsinformationen ([LH-FA-60](../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur)
> a)) oder einem Vertrauensanker, die für mehrere oder alle Mandanten gelten; eine Schutzoperation mit Wirkung in einem
> anderen Mandanten wird abgewiesen. Mandantenübergreifend entzieht einen Vertrauensanker allein der Notfallentzug durch
> den Betreiber nach [LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h).

**Akzeptanzkriterium** (neu in
[LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)):

- **Boundary (Reichweite):** Gegeben: Eine Quelle von Sicherheitsinformationen Q, die nach
  [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) für die Mandanten A und
  B gilt. Wenn: der Security Officer von A eine Schutzoperation gegen Q auslöst und danach eine mit Wirkung in B
  auslösen will. Dann: wirkt die erste allein in A, und in B gelten die Aussagen von Q unverändert; die zweite wird mit
  einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen und auditiert.

## 4. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) | Aufzählung der Übergaben des Betreibers „(Wiederöffnen des Startzustands, [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) h); Bindungen, [LH-FA-45](../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a); zugelassene Freigabeschlüssel, [LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete))“ ergänzen um „; Notfallentzug für mehrere Mandanten, [LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h)“ |
| [LH-FA-23](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) | Zugriffe über die Mandantengrenze umfassen auch Notfallentzug und Schutzoperation eines Security Officers gegenüber einem Vertrauensanker bzw. einer Quelle, die auch für einen anderen Mandanten gilt ([LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h), [LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k)) |
| Abschnitt 6 des Lastenhefts (Glossar) | Eintrag „Security Officer“: „löst ohne Erlaubnis der Policy eine Schutzoperation ([LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) k)) und einen Notfallentzug ([LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf) h)) aus“ ergänzen um „, beide mit Wirkung allein in seinem Mandanten“ |

[LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j),
[LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) und
[LH-QA-13](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) g)
gelten unverändert: Sie betreffen das Auslösen durch den Security Officer und die Ausnahme von der getrennten Freigabe,
die auch für den Notfallentzug durch den Betreiber gilt; ein Änderungsauftrag entsteht daraus nicht.

## 5. Verfahren

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Dieser Antrag ändert Anforderungen, die
die Anträge [CR — Providerneutrale kryptografische Identitätsnachweise](CR-kryptografische-identitaetsnachweise.md) und
[CR — Fachdomänenunabhängige dynamische Policy-Entscheidungen](CR-dynamische-blf-policy.md) angelegt haben; er setzt
deren Annahme voraus (Lastenheft 0.103.0 und 0.104.0). Er wird nach dem Antrag [CR — Auslöser der Sicherheitssperre im
Einschränkungsprotokoll](CR-ausloeser-der-sicherheitssperre-im-einschraenkungsprotokoll.md) angenommen, mit dem er
keine Anforderung teilt.

## 6. Entscheidungen

Der Auftraggeber hat am 2026-12-17 entschieden: Ein Notfallentzug durch den Security Officer eines Mandanten wirkt nur
in diesem Mandanten; für einen Vertrauensanker, der für mehrere oder alle Mandanten gilt, wirkt er mandantenübergreifend
nur, wenn ihn ein mandantenübergreifend zuständiger Betreiber auslöst. Die Schutzoperation erhält dieselbe Klarstellung.
Zuständig über die Mandanten ist der Betreiber der Installation
([Glossar](../../../spec/lastenheft.md#glossar-plattformbetreiber-betreiber) „Plattformbetreiber, Betreiber“); er
handelt über eine Übergabe nach
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), wie beim Wiederöffnen des
Startzustands.

## 7. Nachtrag nach Review (Lastenheft 0.107.1)

Das Review fand zwei Randfälle ohne Kriterium. Der Nachtrag ergänzt die Prüfform; die Zusagen und die Entscheidung
bleiben unverändert. Neu unter den Akzeptanzkriterien von
[LH-FA-57](../../../spec/lastenheft.md#lh-fa-57--vertrauensanker-widerruf-und-wiederanlauf):

> - **Negative (Reichweite des Betreibers):** Gegeben: Der Fall von „Happy Path (Reichweite)“ und ein Mandant C, für
>   den V nicht gilt, mit einem gültigen Nachweis mit einem Vertrauensanker W. Wenn: der Betreiber der Installation
>   einen Notfallentzug von V auslöst. Dann: wird der Nachweis mit W in C weiter angenommen, und der Entzug steht nicht
>   im Audit von C.

Neu unter den Akzeptanzkriterien von
[LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung):

> - **Boundary (Reichweite eines Vertrauensankers):** Gegeben: Ein Vertrauensanker V, der nach
>   [LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) für die Mandanten A
>   und B gilt, und je ein gültiger Nachweis mit V in A und in B. Wenn: der Security Officer von A eine
>   Schutzoperation auslöst, die das Vertrauen in V sperrt. Dann: wird der Nachweis mit V in A nicht mehr angenommen
>   und der in B weiter angenommen, und die Schutzoperation steht allein im Audit von A.
