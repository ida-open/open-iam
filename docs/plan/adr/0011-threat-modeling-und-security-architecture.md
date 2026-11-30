# ADR-0011: Threat Modeling und Security Architecture

**Status:** Proposed

**Datum:** 2026-11-20

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling),
[`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[`LH-QA-13`](../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[`LH-QA-14`](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)

**Schärft:** [`ARC-024`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-025`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-026`](../../../spec/architecture.md#1-komponenten-übersicht),
[`LH-FA-13.a`](../../../spec/specification.md#lh-fa-13a--versioniertes-threat-model-und-review-gate),
[`LH-FA-14.a`](../../../spec/specification.md#lh-fa-14a--sicherer-regelpaket-lifecycle),
[`LH-FA-15.a`](../../../spec/specification.md#lh-fa-15a--security-enforcement),
[`SPEC-039`](../../../spec/specification.md#spec-039--threat-record),
[`SPEC-040`](../../../spec/specification.md#spec-040--security-impact-record),
[`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis),
[`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
[`SPEC-044`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-045`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-048`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-049`](../../../spec/specification.md#spec-049--security-review-gate),
[`SPEC-050`](../../../spec/specification.md#spec-050--security-negativtests),
[`SPEC-051`](../../../spec/specification.md#spec-051--gemeinsamer-security-fixture-vertrag),
[`SPEC-052`](../../../spec/specification.md#spec-052--security-test-harness-und-orakel),
[`SPEC-053`](../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen),
[`SPEC-054`](../../../spec/specification.md#spec-054--gate-stufen-und-exit-codes),
[`SPEC-055`](../../../spec/specification.md#spec-055--security-report-und-provenienz),
[`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-058`](../../../spec/specification.md#spec-058--abnahmekriterien-und-review-grenzen),
[`SPEC-112`](../../../spec/specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess)

## Kontext

[`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) verlangt für Framework,
IAM-/IGA-Anwendung und deren Kompositionen ein versioniertes Threat Model mit Assets, Datenflüssen,
Vertrauensgrenzen, STRIDE-Bedrohungen, Gegenmaßnahmen und Verifikationsnachweisen; jede Bedrohung hat eine ID und einen
Owner, und eine neue Trust Boundary oder privilegierte Regeloperation ohne Eintrag lässt die Freigabe scheitern.
[`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) verlangt
Integritätsprüfung und getrennte Autorisierung von Erstellung und Freigabe privilegierter Regeländerungen,
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
durchgängige Authentisierung, Autorisierung, Least Privilege und Ressourcenbegrenzung.
[`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) bis
[`LH-QA-14`](../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler) messen Abdeckung der Trust
Boundaries, Paket-Integrität und Privilegientrennung sowie Ressourcengrenzen mit sicherem Abbruch.

Das Framework teilt sich eine JVM mit der Anwendung, und Modulgrenzen des Builds sind keine Sandbox
([`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
Out-of-Scope); eine Komposition mit Broker und mehreren Services bringt Netzwerk-, Broker- und
Service-Identitätsgrenzen hinzu
([`SPEC-112`](../../../spec/specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries)).
Die Mandantengrenze innerhalb der gemeinsamen Datenhaltung ist eine Trust Boundary, die der Persistenzadapter
durchsetzt ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)); ein vergessener Filter ist ein Datenleck
(`THR-012`, [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)).
Deklarative Regeln können auch ohne ausführbaren Kundencode Privilegien verändern
([`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)). Security Owner,
Freigabeschwelle, die Rolle für Risikoakzeptanz und die maximale Gültigkeit von Ausnahmen führt
[`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben).

Entscheidungsdruck: Ohne systematisches Verfahren sind die Sicherheitsanforderungen nicht überprüfbar, und ein
Verfahren, das nur Werkzeuge ausführt, erfasst Geschäftslogik- und Architekturmissbrauch nicht.

## Entscheidung

Wir wählen **STRIDE je Datenfluss und Trust Boundary, ein versioniertes Bedrohungsregister mit Negativtest je Bedrohung
und ein verpflichtendes Security-Impact-Review mit Release-Gate bei sicherheitsrelevanten Änderungen**.

1. **Verfahren.** Die Bedrohungsanalyse folgt STRIDE je Datenfluss und Trust Boundary
   ([`SPEC-112`](../../../spec/specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries));
   das Register führt Bedrohungen mit Scope, inhärentem Risiko, Gegenmaßnahme und Negativtest
   ([`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
   [`SPEC-039`](../../../spec/specification.md#spec-039--threat-record)).
2. **Änderungs-Gate.** Eine Änderung an Assets, Datenflüssen, Rollen, Operatoren oder Trust Boundaries braucht einen
   Security-Impact-Record; ohne Review gibt es keinen Freigabestatus
   ([`SPEC-040`](../../../spec/specification.md#spec-040--security-impact-record),
   [`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess)). Restrisiken der Stufe hoch oder
   kritisch blockieren, sofern keine autorisierte, befristete Risikoakzeptanz vorliegt
   ([`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel)); eine Risikoakzeptanz
   macht einen fehlenden Test nie zu einem bestandenen.
3. **Regelpaket-Freigabe.** Freigaben privilegierter Pakete brauchen Integritätsnachweis und die Trennung von Erstellung
   und Freigabe ([`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis),
   [`SPEC-044`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
   [`SPEC-045`](../../../spec/specification.md#4-fehler-codes-und-logging-felder)).
4. **Prüfung.** `make threat-model-check` prüft Referenzen, Pflichtfelder und die Review-Entscheidung,
   `make security-negative-test` führt die Negativtests jeder Komposition aus; Fixture-, Report- und Gate-Verträge
   stehen
   in [`SPEC-049`](../../../spec/specification.md#spec-049--security-review-gate) bis
   [`SPEC-058`](../../../spec/specification.md#spec-058--abnahmekriterien-und-review-grenzen). Die maschinelle Prüfung
   ersetzt keine fachliche Risikoentscheidung.
5. **Grenze der Zusage.** Eine gemeinsame JVM ist keine Sicherheitsisolierung; für den Code der Anwendung in derselben
   JVM gibt es ein Policy- und Review-Gate, keinen Sandbox-Nachweis (`SEC-10`,
   [`SPEC-053`](../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Einmaliges Security-Dokument ohne Pflege | Geringer Anfangsaufwand; keine laufende Review-Pflicht | Veraltet mit der ersten Änderung; [`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) verlangt ein versioniertes Modell mit Neubewertung bei Änderungen und ein Gate, das bei fehlender Analyse die Freigabe verweigert |
| B — Nur automatisierte Scanner und Negativtests ohne Modell | Vollständig automatisierbar; keine Pflege eines Registers | Ein Test prüft nur, was jemand als Bedrohung benannt hat; Geschäftslogik- und Architekturmissbrauch (etwa Selbstfreigabe einer privilegierten Regel) hat ohne Modell keinen Auslöser, und [`LH-QA-12`](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) verlangt die Zuordnung jeder Trust Boundary zum Modell |
| C — Threat Modeling nur für Kompositionen mit Netzwerkgrenzen | Geringerer Umfang; die Netzwerk- und Broker-Grenzen sind klar benennbar | [`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling) verlangt alle Kompositionen; die Grenze zwischen dem Code der Anwendung und dem Framework in einer JVM (`TB-07`, `THR-010`, kritisch) bliebe unbewertet |
| **D — STRIDE mit versioniertem Risikoregister, Negativtests und Review-Gate** | Jede Bedrohung hat ID, Owner, Gegenmaßnahme und Negativtest; das Gate verbindet Modell und Freigabe; das Verfahren gilt für jede Komposition | Pflege- und Reviewaufwand je Änderung; die Qualität hängt an Security Owner und Einstufung, deren Rollen und Schwellen [`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) führt |

## Konsequenzen

- Positiv: Sicherheitsrelevante Datenflüsse, Rollen und Trust Boundaries werden vor der Freigabe geprüft; jede Bedrohung
  ist über ID, Owner, Gegenmaßnahme und Negativtest nachvollziehbar.
- Positiv: Die Kompositionen haben gemeinsame und spezifische Bedrohungsszenarien (`SEC-07` und
  `SEC-07E`, [`SPEC-053`](../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen)).
- Negativ: Die Einstufungen sind Architekturannahmen zum inhärenten Risiko, keine gemessenen Risiken
  ([`SPEC-112`](../../../spec/specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries));
  das Restrisiko sinkt erst mit implementierter Gegenmaßnahme und bestandenem Negativtest
  ([`SPEC-039`](../../../spec/specification.md#spec-039--threat-record)), ein Eintrag ohne `reviewDate` blockiert die
  Release-Stufe ([`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)), und Risikoakzeptanzen
  brauchen die Genehmigung des Security Owners
  ([`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel)).
- Negativ: Das Modell findet nur, was benannt wird; eine Garantie vollständiger Angriffserkennung gibt es nicht
  ([`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling), Out-of-Scope), und `SEC-10`
  belegt Policy-Konformität, keine Isolation.
- Negativ: Jede neue privilegierte Regeloperation, Trust Boundary oder Connector-Klasse löst eine Neubewertung aus
  ([`LH-FA-13`](../../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling)); das verlangsamt Änderungen an
  diesen Stellen.
- Folgepflicht: Die Rollen Security Owner und Release-Manager, die Freigabeschwelle und die Höchstdauer von Ausnahmen
  führt [`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben); die Rollen sind vor Aktivierung des
  Release-Gates zu besetzen ([`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Modell-/Referenzchecker | Alle Datenflüsse, Trust Boundaries und Bedrohungen referenziert, Pflichtfelder nach [`SPEC-039`](../../../spec/specification.md#spec-039--threat-record) gesetzt, Review-Entscheidung vorhanden, keine nicht akzeptierten hohen oder kritischen Risiken ([`SPEC-049`](../../../spec/specification.md#spec-049--security-review-gate)) | `make threat-model-check` |
| Security-Negativtests | Alle Fälle des Testkatalogs ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)), darunter Authentisierung und Autorisierung, Regelpaket-Manipulation, Audit, Secret-Redaction, Ressourcenlimits, Selbstfreigabe, Replay, Connectoren und Discovery-/JWKS-Abrufe; Abdeckung je Komposition nach [`SPEC-053`](../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen) | `make security-negative-test` |
| Report-Prüfung | JUnit XML und JSON nach Schema, Testvollständigkeit, referenzierte Bedrohungen, Artefaktbindung ([`SPEC-055`](../../../spec/specification.md#spec-055--security-report-und-provenienz)) | `make security-report-check` |

Stufen, Exit-Codes und Risikoakzeptanz der Targets legen
[`SPEC-054`](../../../spec/specification.md#spec-054--gate-stufen-und-exit-codes) und
[`SPEC-056`](../../../spec/specification.md#spec-056--risikoakzeptanz-und-ausnahmeregel) fest.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Befund aus Review, Negativtest oder Betrieb sich keiner Bedrohungs-ID aus
  [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
  [`SPEC-115`](../../../spec/specification.md#spec-115--supply-chain-flüsse-und-risikoregister) oder
  [`SPEC-156`](../../../spec/specification.md#spec-156--bedrohungsregister-der-provisionierungsziele) zuordnen lässt
  (Messgröße: ein Befund ohne ID genügt);
- eine neue privilegierte Regeloperation, eine neue Trust Boundary, eine Änderung des Mandantenmodells
  ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)), eine Connector-Klasse mit erweitertem Secret-Zugriff
  oder eine neue Isolationsgarantie der Laufzeit hinzukommt;
- der Security Owner ein kritisches oder hohes Risiko um mindestens eine Stufe abweichend vom inhärenten Risiko des
  Registers bewertet.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-20 | Proposed | — |
| 2026-11-30 | Re-Evaluierung: Befunde ohne Bedrohungs-ID und neue Trust Boundaries; Entscheidung bestätigt, fehlende Einträge des Registers offen | — |
