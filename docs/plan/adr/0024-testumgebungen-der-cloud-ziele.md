# ADR-0024: Testumgebungen der Cloud- und Infrastruktur-Ziele

**Status:** Proposed

**Datum:** 2026-11-29

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-30`](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
[`LH-QA-29`](../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e)

**Schärft:**
[`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich),
[`SPEC-153`](../../../spec/specification.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien),
[`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele),
[`SPEC-206`](../../../spec/specification.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung)

## Kontext

[`LH-QA-29`](../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e) verlangt
je Cloud- oder Infrastruktur-Ziel eine reproduzierbare Testumgebung oder Emulation, und der Bericht muss ausweisen, dass
eine Emulation Protokollverhalten und nicht echtes Cloud-Verhalten belegt. Die Gates laufen ohne Netz und ohne
Zugangsdaten eines Anbieters ([`SPEC-052`](../../../spec/specification.md#spec-052--security-test-harness-und-orakel));
die sechs Ziele unterscheiden sich stark: Kubernetes lässt sich real betreiben, für AWS IAM Identity Center, Azure RBAC
und Google Workspace gibt es keinen offiziellen Emulator, und Vault steht ab Version 1.15 unter der Business Source
License 1.1 (die Version 1.14 war das letzte Release unter MPL-2.0, OpenBao zweigt von ihr ab); die BUSL steht nicht in
der Lizenzpolitik ([`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten)) und würde im Lizenz-Gate zur
manuellen Klärung markiert.

Entscheidungsdruck: Ohne eine festgelegte Umgebung je Ziel hat der Pflichtfall von
[`LH-QA-29`](../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e) keinen
Gegenstand, und eine zu grobe Emulation behauptet Cloud-Verhalten, das sie nicht hat.

## Entscheidung

Wir wählen **je Ziel die kleinste belastbare Umgebung, ausgewiesen als Instanz oder Emulation, auf einem gemeinsamen
Target-Fake-Rahmen**
([`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele)).

1. **Kubernetes RBAC:** Control-Plane-only-Cluster (`kube-apiserver` und `etcd` als Container, per Digest); RBAC wird
   real durchgesetzt, keine Emulation.
2. **AWS IAM und AWS IAM Identity Center** (zwei getrennte Ziele): moto (Apache-2.0, `motoserver/moto`, per Digest) für
   die Dienste IAM bzw. Identity Center mit einem gemeinsamen eigenen dünnen Proxy, der Lücken schließt (bei IAM die
   Paginierung, die die Dokumentation von moto nicht erwähnt; bei Identity Center die Lücken, die
   [`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele) in der
   Tabellenzeile nennt) und Fehler injiziert (429, `Throttling`, verzögerte Sichtbarkeit, Teilausfälle). Die Abdeckung
   der genutzten Operationen weist der Bericht je Operation aus
   ([`SPEC-206`](../../../spec/specification.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung)).
3. **HashiCorp Vault:** OpenBao (MPL-2.0, Dev-Server als Container, per Digest); die API-Kompatibilität zum jeweils
   unterstützten Vault wird je Release belegt.
4. **Azure RBAC:** eigener schmaler ARM-Stub für `roleAssignments` und `roleDefinitions`.
5. **Google Workspace / Cloud Identity:** ein eigener Emulator der Directory API (Benutzer, Gruppen, Mitglieder) mit
   Authentisierung per Domain-wide Delegation; generierte Mocks ohne Verhalten genügen nicht.
6. Der Bericht weist `INSTANCE` oder `EMULATION` aus
   ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4); ein Lauf
   gegen ein echtes Testkonto ist eine optionale Zusatzprüfung.
7. **Was eine Emulation belegt:** Ein Lauf gegen moto, auch hinter dem eigenen Proxy, belegt Aussagen über den
   Connector. Eine Aussage über AWS stützt sich allein auf die Dokumentation des Herstellers oder auf einen Lauf gegen
   ein echtes Konto; für die übrigen Emulationen gilt dasselbe gegenüber ihrem Anbieter
   ([`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele)). Sonst
   gälte eine Eigenheit der Nachbildung als Verhalten des Anbieters, auch eine Rechtedurchsetzung, die dort nicht
   besteht oder anders wirkt.

**Belege.** Die Abdeckung des Dienstes IAM durch moto ist am 2026-11-24 an der Dokumentation von moto abgefragt; das
Skript und die Ausgabe liegen unter [`belege/0024/`](belege/0024/README.md) (P1), dazu ein Lauf des Containers (P2)
und die API-Referenz zu `ExternalIds` (P3).

| Aussage | Quelle und Stelle | Abruf bzw. gelesen am | Beleg |
|---|---|---|---|
| Alle Operationen aus [`SPEC-206`](../../../spec/specification.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung) Nr. 1 sind in moto als implementiert markiert (`[X]`) | Dokumentation von moto, Seite „iam“ (`docs.getmoto.org/en/latest/docs/services/iam.html`) | 2026-11-24 | P1 |
| `GetGroup` hat keine Paginierung (Hinweis „Pagination is not yet implemented“); für die übrigen Operationen aus Nr. 1 nennt die Seite keinen Hinweis zu `Marker` und `MaxItems` | dieselbe Seite | 2026-11-24 | P1 |
| `ListGroupsForUser` und `ListEntitiesForPolicy`, die der Connector nicht aufruft, führt die Dokumentation von moto als nicht implementiert (`[ ]`); moto 5.2.6 beantwortet sie | dieselbe Seite; Lauf des Containers | 2026-11-24; 2026-11-29 | P1, P2 |
| Identity Center in moto 5.2.6: `UpdateUser` und `UpdateGroup` enden mit 500, die Suche nach `ExternalId` findet nichts | Lauf des Containers | 2026-11-29 | P2 |
| `CreateUser` und `CreateGroup` des Identity Store führen kein Eingabefeld `ExternalIds` | API-Referenz von AWS; Dienstmodell von botocore 1.44.9 | 2026-11-29 | P3, P2 |
| Die Suche eines Benutzers über ein eindeutiges Attribut kennt `userName` und `emails.value` | API-Referenz von AWS (`GetUserId`) | 2026-11-29 | P3 |

Nicht belegt, also Annahmen, sind außerdem die Lizenzstände von Vault und OpenBao, die Bedingungen von LocalStack und
dass es für die genannten Ziele keinen offiziellen Emulator gibt; die Lizenzen prüft vor der Aufnahme das Lizenz-Gate.
Nicht belegt ist ferner, dass eine künftig gepinnte Version von moto sich wie 5.2.6 verhält; der Abdeckungsnachweis
([`SPEC-206`](../../../spec/specification.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung) Nr. 5)
belegt je Lauf, dass die gepinnte Version die Operationen beantwortet.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Eine kommerzielle Emulationsplattform für alle Ziele (LocalStack) | Eine Umgebung für AWS und Azure, fertige Dienste | Je nach Dienst verlangt die Plattform ein Konto bzw. einen Auth-Token mit Netzzugriff, was nicht zum netzlosen Gate ([`SPEC-073`](../../../spec/specification.md#spec-073--sbom-supply-chain-gates)) passt; ihre Lizenz- und Planbedingungen wären vor einer Aufnahme im Lizenz-Gate zu klären ([`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten)); Google und Vault deckt sie nicht ab |
| B — Echtes Testkonto je Anbieter als Pflichtlauf | Belegt echtes Cloud-Verhalten einschließlich Eigenheiten des Anbieters | Verlangt Zugangsdaten und Netz im Gate, kostet Geld, ist nicht reproduzierbar (Drosselung, verzögerte Sichtbarkeit) und verletzt die Regel ohne produktive oder fremde Zugangsdaten ([`SPEC-052`](../../../spec/specification.md#spec-052--security-test-harness-und-orakel)) |
| C — Vault-Container (ab Version 1.15, BUSL 1.1) mit fixierter Version statt OpenBao | Das echte Produkt statt einer API-kompatiblen Emulation; Instanz statt Emulation im Bericht | Die Lizenz steht nicht in der Lizenzpolitik ([`SPEC-196`](../../../spec/specification.md#3-defaults-und-konstanten)) und müsste im Lizenz-Gate manuell geklärt werden; ein Release des Testwerkzeugs, das den Container mitliefert, hinge an dieser Klärung; die Wahl von OpenBao ist deshalb eine Lizenzentscheidung, kein Funktionsargument |
| D — Vault 1.14.x (letzte MPL-2.0-Version) fixiert | Echtes Vault-Verhalten unter freier Lizenz | Ein alter Stand, der nach Annahme keine Sicherheitskorrekturen mehr erhält; die genutzten Endpunkte neuerer Vault-Versionen wären nicht abgedeckt |
| E — Ein eigener Emulator für jedes der sechs Ziele | Volle Kontrolle über Fehlerinjektion und Digest, kein fremdes Produkt | Hoher Aufwand und das Risiko, Anbieterverhalten falsch nachzubauen, auch dort, wo es ein belastbares Produkt gibt (Kubernetes, moto) |
| **F — Kleinste belastbare Umgebung je Ziel auf einem gemeinsamen Target-Fake-Rahmen** | Reale Durchsetzung, wo sie möglich ist (Kubernetes); freie, per Digest fixierte Produkte, wo sie reichen (moto, OpenBao); eigene schmale Stubs nur, wo nichts existiert (Azure, Google); der Rahmen mit Effektjournal und Fehlerinjektion wird wiederverwendet | Sechs Ziele mit fünf verschiedenen Umgebungen; fünf der sechs Ziele sind Emulationen und belegen nur Protokollverhalten; der AWS-Proxy, der ARM-Stub und der Google-Emulator sind eigener Code, der gepflegt und gegen die Anbieter-Dokumentation abgeglichen werden muss |

## Konsequenzen

- Positiv: Jedes Ziel hat eine reproduzierbare Umgebung ohne Netz und ohne Anbieter-Zugangsdaten; Fehler wie Drosselung
  und verzögerte Sichtbarkeit sind injizierbar
  ([`SPEC-153`](../../../spec/specification.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien)).
- Positiv: Der Bericht trennt Instanz und Emulation und überhöht eine Emulation nicht.
- Negativ: Aussagen über das Verhalten eines Anbieters, etwa zur Rechtebegrenzung oder zur Eindeutigkeit von Namen,
  bleiben ohne Dokumentation oder Testkonto offen.
- Negativ: Die eigenen Stubs können vom Verhalten des Anbieters abweichen; die Lücke wird nur durch die optionale
  Zusatzprüfung gegen ein echtes Testkonto geschlossen.
- Negativ: Jedes Release liefert Google Workspace / Cloud Identity
  ([`LH-FA-30`](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele)); der
  eigene Emulator ist damit Voraussetzung jedes Release, und ein fehlender oder fehlgeschlagener Lauf blockiert es.
- Folgepflicht: Je Release wird die API-Kompatibilität von OpenBao zum unterstützten Vault belegt; Images werden per
  Digest gepinnt und im Lizenz-Gate geprüft
  ([`SPEC-070`](../../../spec/specification.md#spec-070--vulnerability-license-policy)).

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Integrations-E2E | Die Szenarien `CLOUD-E2E-001` bis `CLOUD-E2E-018` laufen je Ziel, soweit sie es nennen, (`CLOUD-E2E-014` nur für Kubernetes RBAC) gegen die Umgebung nach [`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele) in beiden Kompositionen des Nachweises ([`SPEC-153`](../../../spec/specification.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien)) | `make cloud-e2e-embedded`, `make cloud-e2e-distributed` |
| Berichtsprüfung | Jeder Bericht trägt `testEnvironment`, bei Containern `targetImageDigest`; ein Tag ohne Digest oder ein abweichender Digest bricht den Lauf mit Exit 2 ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3 und 4) | `make connector-e2e-report` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Anbieter oder ein offenes Projekt einen Emulator oder eine Testumgebung für AWS IAM, AWS IAM Identity Center,
  Azure RBAC oder Google Workspace veröffentlicht, die die Pflichtfälle ohne Netz und ohne Zugangsdaten trägt;
- eine Abweichung zwischen eigenem Stub und Anbieter in der Zusatzprüfung gegen ein echtes Testkonto auftritt
  (Messgröße: ein Pflichtfall, der im Stub besteht und beim Anbieter scheitert);
- OpenBao in der API-Kompatibilitätsprüfung je Release für ein unterstütztes Vault eine Abweichung in den genutzten
  Endpunkten meldet;
- die Lizenz eines der gepinnten Produkte wechselt (etwa von einer freien auf eine einschränkende).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
