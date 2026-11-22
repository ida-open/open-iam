# ADR-0024: Testumgebungen der Cloud- und Infrastruktur-Ziele

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-30`](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele), [`LH-QA-29`](../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e), [`LH-QA-22`](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), [`LH-RB-10`](../../../spec/lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele), [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung), [ADR-0018](0018-provisionierungsziele-connector-vertrag.md)

**Schärft:** [`SPEC-146`](../../../spec/spezifikation.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich), [`SPEC-153`](../../../spec/spezifikation.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien), [`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien), [`SPEC-205`](../../../spec/spezifikation.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele), [`SPEC-206`](../../../spec/spezifikation.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung)

## Kontext

[`LH-QA-29`](../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e) verlangt je ausgeliefertem Cloud- oder Infrastruktur-Ziel eine reproduzierbare Testumgebung oder Emulation, und der Bericht muss ausweisen, dass eine Emulation Protokollverhalten und nicht echtes Cloud-Verhalten belegt. Die Gates laufen ohne Netz und ohne Zugangsdaten eines Anbieters ([`SPEC-052`](../../../spec/spezifikation.md#spec-052--security-test-harness-und-orakel)); die sechs Ziele unterscheiden sich stark: Kubernetes lässt sich real betreiben, für AWS IAM Identity Center, Azure RBAC und Google Workspace gibt es keinen offiziellen Emulator, und Vault steht seit Version 1.14 unter einer Lizenz, die den freien Betrieb einschränkt (BUSL 1.1).

Entscheidungsdruck: Ohne eine festgelegte Umgebung je Ziel hat der Pflichtfall von [`LH-QA-29`](../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e) keinen Gegenstand, und eine zu grobe Emulation behauptet Cloud-Verhalten, das sie nicht hat.

## Entscheidung

Wir wählen **je Ziel die kleinste belastbare Umgebung, ausgewiesen als Instanz oder Emulation, auf einem gemeinsamen Target-Fake-Rahmen** ([`SPEC-205`](../../../spec/spezifikation.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele)).

1. **Kubernetes RBAC:** Control-Plane-only-Cluster (`kube-apiserver` und `etcd` als Container, per Digest); RBAC wird real durchgesetzt, keine Emulation.
2. **AWS IAM und AWS IAM Identity Center** (zwei getrennte Ziele): moto (Apache-2.0, `motoserver/moto`, per Digest) für die Dienste IAM bzw. Identity Center mit einem gemeinsamen eigenen dünnen Proxy, der Lücken schließt (bei IAM die Paginierung, die moto laut Dokumentation nicht durchgängig bietet; bei Identity Center UpdateUser, UpdateGroup, Suche über `ExternalId`, Paginierung) und Fehler injiziert (429, `Throttling`, verzögerte Sichtbarkeit, Teilausfälle). Die Abdeckung der genutzten Operationen weist der Bericht je Operation aus ([`SPEC-206`](../../../spec/spezifikation.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung)).
3. **HashiCorp Vault:** OpenBao (MPL-2.0, Dev-Server als Container, per Digest); die API-Kompatibilität zum jeweils unterstützten Vault wird je Release belegt.
4. **Azure RBAC:** eigener schmaler ARM-Stub für `roleAssignments` und `roleDefinitions`.
5. **Google Workspace / Cloud Identity:** ein eigener Emulator der Directory API (Benutzer, Gruppen, Mitglieder) mit Authentisierung per Domain-wide Delegation; generierte Mocks ohne Verhalten genügen nicht.
6. Der Bericht weist `INSTANCE` oder `EMULATION` aus ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4); ein Lauf gegen ein echtes Testkonto ist eine optionale Zusatzprüfung.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Eine kommerzielle Emulationsplattform für alle Ziele (LocalStack) | Eine Umgebung für AWS und Azure, fertige Dienste | AWS IAM Identity Center und die Azure-Durchsetzung gehören zu kostenpflichtigen Plänen und brauchen einen Auth-Token mit Netzzugriff; die Lizenz ist nicht abschließend geprüft; das passt nicht zum netzlosen Gate ([`SPEC-073`](../../../spec/spezifikation.md#spec-073--sbom-supply-chain-gates)); Google und Vault deckt sie nicht ab |
| B — Echtes Testkonto je Anbieter als Pflichtlauf | Belegt echtes Cloud-Verhalten einschließlich Eigenheiten des Anbieters | Verlangt Zugangsdaten und Netz im Gate, kostet Geld, ist nicht reproduzierbar (Drosselung, verzögerte Sichtbarkeit) und verletzt die Regel ohne produktive oder fremde Zugangsdaten ([`SPEC-052`](../../../spec/spezifikation.md#spec-052--security-test-harness-und-orakel)) |
| C — Ein eigener Emulator für jedes der sechs Ziele | Volle Kontrolle über Fehlerinjektion und Digest, kein fremdes Produkt | Hoher Aufwand und das Risiko, Anbieterverhalten falsch nachzubauen, auch dort, wo es ein belastbares Produkt gibt (Kubernetes, moto) |
| **D — Kleinste belastbare Umgebung je Ziel auf einem gemeinsamen Target-Fake-Rahmen** | Reale Durchsetzung, wo sie möglich ist (Kubernetes); freie, per Digest fixierte Produkte, wo sie reichen (moto, OpenBao); eigene schmale Stubs nur, wo nichts existiert (Azure, Google); der Rahmen mit Effektjournal und Fehlerinjektion wird wiederverwendet | Sechs Ziele mit fünf verschiedenen Umgebungen; fünf der sechs Ziele sind Emulationen und belegen nur Protokollverhalten; der AWS-Proxy, der ARM-Stub und der Google-Emulator sind eigener Code, der gepflegt und gegen die Anbieter-Dokumentation abgeglichen werden muss |

## Konsequenzen

- Positiv: Jedes ausgelieferte Ziel hat eine reproduzierbare Umgebung ohne Netz und ohne Anbieter-Zugangsdaten; Fehler wie Drosselung und verzögerte Sichtbarkeit sind injizierbar ([`SPEC-153`](../../../spec/spezifikation.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien)).
- Positiv: Der Bericht trennt Instanz und Emulation und überhöht eine Emulation nicht.
- Negativ: Die eigenen Stubs können vom Verhalten des Anbieters abweichen; die Lücke wird nur durch die optionale Zusatzprüfung gegen ein echtes Testkonto geschlossen.
- Negativ: Google Workspace wird nur ausgeliefert, wenn der Auftraggeber es nutzt und der eigene Emulator existiert ([`LH-FA-30`](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-optionale-provisionierungsziele)).
- Folgepflicht: Je Release wird die API-Kompatibilität von OpenBao zum unterstützten Vault belegt; Images werden per Digest gepinnt und im Lizenz-Gate geprüft ([ADR-0013](0013-sbom-und-software-supply-chain-security.md)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Integrations-E2E | `CLOUD-E2E-001` bis `CLOUD-E2E-012` laufen je ausgeliefertem Ziel gegen die Umgebung nach [`SPEC-205`](../../../spec/spezifikation.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele) in Embedded und jedem ausgelieferten Betriebsadapter ([`SPEC-153`](../../../spec/spezifikation.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien)) | `make cloud-e2e-embedded`, `make cloud-e2e-distributed` |
| Berichtsprüfung | Jeder Bericht trägt `testEnvironment`, bei Containern `targetImageDigest`; ein Tag ohne Digest oder ein abweichender Digest bricht den Lauf mit Exit 2 ([`SPEC-155`](../../../spec/spezifikation.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3 und 4) | `make connector-e2e-report` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Anbieter oder ein offenes Projekt einen Emulator oder eine Testumgebung für AWS IAM, AWS IAM Identity Center, Azure RBAC oder Google Workspace veröffentlicht, die die Pflichtfälle ohne Netz und ohne Zugangsdaten trägt;
- eine Abweichung zwischen eigenem Stub und Anbieter in der Zusatzprüfung gegen ein echtes Testkonto auftritt (Messgröße: ein Pflichtfall, der im Stub besteht und beim Anbieter scheitert);
- OpenBao in der API-Kompatibilitätsprüfung je Release für ein unterstütztes Vault eine Abweichung in den genutzten Endpunkten meldet;
- die Lizenz eines der gepinnten Produkte wechselt (etwa von einer freien auf eine einschränkende).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
| 2026-11-22 | AWS IAM als eigenes Ziel neben AWS IAM Identity Center aufgenommen; Abdeckung von moto je Operation ausgewiesen | — |
