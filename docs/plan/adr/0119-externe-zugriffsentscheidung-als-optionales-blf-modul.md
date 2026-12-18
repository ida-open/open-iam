# ADR-0119: Externe Zugriffsentscheidung als optionales BLF-Modul mit serverseitiger Bindung

**Status:** Accepted

**Datum:** 2026-12-17

**Autor:** Claude (Architect)

**Bezug:** [`LH-FA-58`](../../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung),
[`LH-FA-59`](../../../spec/lastenheft.md#lh-fa-59--vertrauenswürdige-sicherheitsinformationen-und-verpflichtende-auflagen),
[`LH-FA-60`](../../../spec/lastenheft.md#lh-fa-60--generische-trust-infrastruktur),
[`LH-FA-61`](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-43`](../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy);
Rahmen: [ADR-0044](0044-vertrag-des-policy-ports.md) (Policy-Port der internen Entscheidung),
[ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) (Ablage und Restore),
[ADR-0014](0014-solid-und-architecture-fitness-functions.md) und
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Fitness Functions)

**Schärft:** [`SPEC-646`](../../../spec/specification.md#spec-646--modul-blf-decision-ports-und-abhängigkeiten) bis
[`SPEC-657`](../../../spec/specification.md#spec-657--aktionen-audit-und-datensätze-der-dynamischen-policy),
[`SPEC-659`](../../../spec/specification.md#spec-659--vertragsfälle-der-dynamischen-policy),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis) (Aktionen und Block `decision`),
[`SPEC-555`](../../../spec/specification.md#spec-555--widerruf-status-und-zeitgrenzen) Nr. 3 (`reason = PROTECTIVE`)
und Nr. 5 (Invalidierung nicht über das Ereignis),
[`SPEC-362`](../../../spec/specification.md#spec-362--verknüpfungen-sperren-und-vermerke-außerhalb-der-datenhaltung)
(Kategorien der dynamischen Policy),
[`SPEC-386`](../../../spec/specification.md#spec-386--änderungen-rechterelevanter-beziehungen-und-attribute) Nr. 6
(Rechtezähler und Sperrfolge),
[`SPEC-549`](../../../spec/specification.md#spec-549--gemeinsamer-prüfweg-der-nachweisprofile)
Nr. 1 (`TrustStatePort.entry`),
[`SPEC-557`](../../../spec/specification.md#spec-557--vertrauens--und-sperrstände-in-der-ablage-und-bestätigung-nach-restore) Nr. 2 a)
(Übernahme einer Sperre `PROTECTIVE`),
die Zeile `CalculatedValuePreview` in
[`SPEC-388`](../../../spec/specification.md#spec-388--autorisierung-verträge-datensätze-audit-mandant-und-datenschutz),
[`LH-FA-58.a`](../../../spec/specification.md#lh-fa-58a--fachdomänenunabhängige-zugriffsentscheidung) bis
[`LH-FA-61.a`](../../../spec/specification.md#lh-fa-61a--neubewertung-und-kontrollierte-durchsetzung), die Zeile
`blf-decision` in [`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`ARC-215`](../../../spec/architecture.md#arc-215) bis [`ARC-221`](../../../spec/architecture.md#arc-221)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Das Lastenheft sagt eine Zugriffsentscheidung für Anwendungen ohne IAM-Fachtypen zu, mit Sicherheitsinformationen
aus gebundenen Quellen, Auflagen, Gültigkeitsgrenzen, Invalidierung laufender Zugriffe, einer Schutzoperation des
Security Officers und einer Sperre externer Freigaben nach einem Restore. Der Policy-Port nach
[ADR-0044](0044-vertrag-des-policy-ports.md) entscheidet jeden internen Zugriff synchron im Use Case und kennt weder
Enforcement Points noch Zugriffe, die über die Entscheidung hinaus laufen. Drei Fragen sind offen:

1. **Ort:** in `blf-policy`, in einem eigenen Modul oder in den IAM-Modulen.
2. **Bindung:** Wie eine Entscheidung an Enforcement Point, Zugriff, Subjekt, Ressource und Aktion gebunden wird,
   damit sie nicht für etwas anderes verwendet werden kann.
3. **Rückfall nach einem Restore:** woran die Initialisierung einen älteren Stand erkennt, auch ohne Angabe des
   Restores, und wo dieser Nachweis steht. Das Lastenheft verlangt die bestehende Ablage, keine zweite.

Die neuen Kategorien der Ablage sind weiterer Zustand, der einen Restore überstehen muss; damit ist ein
Re-Evaluierungs-Trigger von [ADR-0052](0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md)
eingetreten. Geprüft: Die Ablage, ihre Pflicht-Ports, die Reihenfolge des Restores und die Betreiber-Eingänge tragen
die Kategorien ohne Änderung; neu sind allein Einträge der geschlossenen Liste der Vermerke. Die Entscheidung von
ADR-0052 bleibt bestätigt, eine Folge-ADR entsteht nicht.

Annahmen: Jede Komposition, die externe Entscheidungen anbietet, bindet `RecordStore` und die Ablage; Enforcement
Points erreichen das Framework bei jeder Eröffnung synchron. Kippt eine davon, kippt die Entscheidung.

## Entscheidung

Wir wählen **ein eigenes optionales Modul `blf-decision` im BLF-Kern mit Ports in `blf-api`, eine serverseitige
Bindung über einen Prüfwert statt eines signierten Tokens, und Epoche und Modellstand als Vermerke in der bestehenden
Ablage**.

1. **Ort.** `blf-decision` hängt von `blf-api`, `blf-model`, `blf-rules` und `blf-engine` ab, nicht von IAM-Modulen,
   `blf-policy` oder Adaptern, und kein veröffentlichtes Modul hängt von ihm ab. Was die IAM-Module zwingend prüfen,
   kommt über den Vertrag `DecisionSubjectGuard` in der Komposition hinzu. Die interne Entscheidung über den
   Policy-Port bleibt unverändert; ein eigener Datenbestand entsteht nicht, die Datensätze stehen im `RecordStore`.
2. **Bindung.** Eine Entscheidung trägt `bindingDigest`, SHA-256 über das kanonische JSON von Mandant, Enforcement
   Point, Zugriff, Subjekt, Ressource, Aktion, Entscheidung, Epoche und Gültigkeit. Jede Verwendung prüft ihn am
   Framework, zusammen mit dem Invalidierungsstand; ohne Prüfung bei `open` eröffnet der Enforcement Point keinen
   Zugriff.
3. **Rückfall.** Die Epoche und der aktive Modellstand je Mandant stehen als Vermerke in der Ablage
   (`DECISION_EPOCH`, `DECISION_POLICY`), neben den Sperren von Quellen und Enforcement Points. Mit
   Angabe eines Restores erhöht die Initialisierung die Epoche und setzt je Mandant die Sperre externer Freigaben;
   ohne Angabe erkennt sie den Rückfall am Vergleich mit der Ablage. Die Sperre gibt allein der Security Officer mit
   Erlaubnis der Policy frei. Damit hängt die Sperre externer Freigaben nicht an der Darstellung des
   Einschränkungsprotokolls der IAM-Module.
4. **Schutzoperation.** Eine geschlossene Menge einschränkender Arten, deklariert im Modell des Mandanten, ohne Frage
   an die Policy, mit Wirkung allein im Mandanten des Aufrufs.
5. **Invalidierung im Anlass.** Jede Änderung, die eine Entscheidung tragen kann, invalidiert in ihrer eigenen
   Transaktion vor dem Commit: Objekte und Relationen über `MutationParticipant`, Lebenszyklus, Zuweisungen und
   Zugriffe der IAM-Komposition über den Vertrag `DecisionInvalidation`. Eine Sperre je Schlüssel des
   Abhängigkeitsstands ordnet Entscheidung und Änderung. Ein Verbraucher der Outbox wäre ein Weg nach dem Commit, in
   dem ein `open` noch gelänge.
6. **Audit je Entscheidung.** Entscheidungen, Invalidierung, Auflagen und Durchsetzungsnachweise sind Ereignisse der
   Audit-Kette des Mandanten in der Transaktion ihrer Wirkung; ohne geschriebenes Ereignis wirkt nichts. Der
   Entscheidungssatz trägt zusätzlich Eingaben und Erklärung.
7. **Eigene Vorteile.** `blf-decision` prüft als `MutationGuard` Änderungen der Werte, die das aktive Modell liest,
   dreiwertig auf eigene Gunst, ohne `blf-policy` vorauszusetzen.
8. **Aussagen nach einem Restore.** Jede Aussage trägt die Epoche ihrer Übernahme; nach einer Erhöhung gilt eine
   ältere nicht mehr, und ein Widerruf steht als Vermerk in der Ablage.
9. **Vertrauen aus einer Hand.** `blf-decision` führt keinen eigenen Sperrstand für Vertrauensanker. Quellen nennen
   Einträge der Vertrauenskonfiguration, Signatur und Sperre prüft `TrustStatePort`, und die Schutzoperation
   `BLOCK_TRUST_ANCHOR` legt über den Vertrag `TrustProtection` eine Sperre des Mandanten in der Vertrauenskonfiguration
   an, zusammen mit ihrem Audit-Ereignis in der Transaktion der Schutzoperation. Ein zweiter Sperrstand neben dem der
   Nachweisprofile driftete gegen ihn, und ein Nachweis wäre in einem Weg gesperrt und im anderen nicht.
10. **Eigene Vorteile wie bei der Policy.** Die Prüfung auf eigene Vorteile des Entscheidungsmodells nutzt den
    Rechtezähler und die Vorschau berechneter Werte der Policy, statt eigene Sperren und eine eigene Berechnung zu
    führen; die Köpfe des Abhängigkeitsstands haben ihren Platz in derselben Sperrfolge. Zwei Sperrfolgen in einer
    Transaktion ergäben Deadlocks, und eine eigene Berechnung wiche von der Neuberechnung ab.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nichts festlegen, die Anwendung baut den Weg selbst | Kein Aufwand im Framework | Die Zusagen hätten keinen Träger; jeder Enforcement Point erfände Bindung und Invalidierung neu |
| B — Erweiterung von `blf-policy` | Ein Modul für alle Entscheidungen, Modell und Auswertung liegen schon dort | Der Policy-Port ist synchron und ohne Zustand über die Entscheidung hinaus; Quellen, Zugriffe, Maßnahmen und Worker machten `blf-policy` zu einem Modul mit Hintergrundarbeit und eigenem Bestand; eine Anwendung mit eigener Policy verlöre die externe Entscheidung oder müsste `blf-policy` doch einbinden |
| C — Umsetzung in den IAM-Modulen | Zugriff auf Identitäten und Lebenszyklus ohne Vertrag | Bricht die Zusage ohne IAM-Fachtypen; eine Anwendung ohne IAM-Module hätte keine externe Entscheidung |
| D — eigenes Modul mit signiertem Entscheidungstoken, das der Enforcement Point offline prüft | Eröffnung ohne Aufruf des Frameworks; skaliert ohne Rundreise | Der Invalidierungsstand lässt sich offline nicht prüfen; Schlüsselverwaltung und Widerruf des Tokens kämen hinzu; ein verlorener Widerruf wirkt bis zum Ablauf |
| **E — eigenes Modul `blf-decision`, serverseitige Bindung, Vermerke in der Ablage (gewählt)** | Ohne IAM-Typen; Bindung und Invalidierung an einer Stelle geprüft; kein neuer Schlüssel; kein zweiter Speicher für den Nachweis | Jede Eröffnung braucht das Framework; die Ablage wird für `blf-decision` Pflicht; die Epoche nach `READY` braucht einen bestätigten Eintrag vor der ersten Entscheidung |

## Konsequenzen

- Positiv: Eine Anwendung ohne IAM-Module kann externe Entscheidungen nutzen; die IAM-Komposition bringt ihre Prüfungen
  über einen schmalen Vertrag ein; ein Restore öffnet keine entzogene Erlaubnis.
- Negativ: Die Eröffnung eines Zugriffs hängt an der Verfügbarkeit des Frameworks; ist es nicht erreichbar, eröffnet
  der Enforcement Point nicht. Die Ablage ist mit `blf-decision` nicht abschaltbar.
- Negativ: Das Audit je Entscheidung bindet die Last der Kette an die Entscheidungsrate; die Messung nach
  [`LH-QA-43`](../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) läuft mit ihm.
- Negativ: Eine Änderung, die eine Entscheidung trägt, scheitert, wenn ihre Invalidierung scheitert.
- Negativ: Bis der Auftraggeber die Werte nach
  [`LH-QA-43`](../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) setzt, sind Höchstgültigkeit,
  Uhrabweichung und Eskalationsfrist technische Defaults.
- Folgepflicht: Fitness Functions nach dem Abschnitt unten; Fälle `DEC-CT`, `SIG-CT`, `PEP-CT` im Testkit und
  `DPOL-E2E` mit Messung nach `SPEC-660`; die Lesarten der Spezifikation (Zugriffsverweigerung der Schutzoperation,
  Sperre je bestehendem Mandanten) legt der Architect dem Operator vor.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target |
|---|---|---|
| a-check | `ARCH-NEG-36`: Import aus `io.github.pt9912.openiam.iam` oder `io.github.pt9912.openiam.blf.policy` in den Hauptquellen von `blf-decision` und jede Projektkante seiner Build-Datei außer `blf-api`, `blf-model`, `blf-rules`, `blf-engine` | `make architecture-check` |
| a-check | `ARCH-NEG-37`: Projektkante auf `blf-decision` aus einem Modul außer der Referenzanwendung und `blf-testing` | `make architecture-check` |
| Testkit | `DEC-CT-01` bis `DEC-CT-16`, `SIG-CT-01` bis `SIG-CT-08`, `PEP-CT-01` bis `PEP-CT-08` | `make test` |

Die Beispiele der beiden Regeln entstehen mit dem Modul (`make architecture-fixtures`); bis dahin hält das Review die
Grenze.

## Re-Evaluierungs-Trigger

- Der Auftraggeber legt per Change Request Zielwerte nach
  [`LH-QA-43`](../../../spec/lastenheft.md#lh-qa-43--nachweis-der-dynamischen-policy) fest, und das Protokoll
  `dynamicPolicyDuration` im Release-Nachweis zeigt eine Eröffnungslatenz über dem Zielwert, die allein aus dem Aufruf
  von `open` folgt; dann ist Option D erneut zu wägen.
- Eine Komposition soll externe Entscheidungen ohne Ablage anbieten.
- Eine Anforderung verlangt, dass ein Enforcement Point ohne Erreichbarkeit des Frameworks eröffnet.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-17 | Proposed | Festlegungen zur dynamischen Policy |
| 2026-12-18 | Accepted durch den Menschen | — |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
