# ADR-0018: Provisionierungsziele: gemeinsamer Connector-Vertrag und Zielfamilien

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[`LH-FA-28`](../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
[`LH-FA-29`](../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[`LH-FA-30`](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele),
[`LH-FA-31`](../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel),
[`LH-FA-44`](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-46`](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[`LH-FA-54`](../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e),
[`LH-RB-16`](../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff),
[`LH-RB-17`](../../../spec/lastenheft.md#lh-rb-17--sap-successfactors-schnittstelle),
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion),
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
[`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e),
[`LH-QA-28`](../../../spec/lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e),
[`LH-QA-29`](../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e),
[`LH-QA-30`](../../../spec/lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e),
[`LH-QA-41`](../../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e),
[`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc),
[`LH-RB-08`](../../../spec/lastenheft.md#lh-rb-08--scim-20-standard),
[`LH-RB-09`](../../../spec/lastenheft.md#lh-rb-09--ldap-v3-standard),
[`LH-RB-10`](../../../spec/lastenheft.md#lh-rb-10--öffentliche-ziel-apis-der-cloud--und-infrastruktur-ziele),
[`LH-RB-11`](../../../spec/lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele),
[ADR-0003](0003-deklarative-ausdruckssprache.md), [ADR-0014](0014-solid-und-architecture-fitness-functions.md),
[ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md),
[ADR-0026](0026-lebenszyklus-der-identitaet.md),
[ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0066](0066-sap-successfactors-quelle-und-ziel.md), [ADR-0067](0067-port-module-und-domain-modelle.md),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)

**Schärft:** [`ARC-005`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-017`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`ARC-043`](../../../spec/architecture.md#arc-043--provisionierungszustandsmaschine),
[`ARC-049`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-051`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-052`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-053`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-054`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-074`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-112`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-501`](../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen),
[`SPEC-013`](../../../spec/specification.md#4-fehler-codes-und-logging-felder),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
[`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag),
[`SPEC-138`](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation),
[`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren),
[`SPEC-140`](../../../spec/specification.md#spec-140--paginierung-des-zielbestands),
[`SPEC-141`](../../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction),
[`SPEC-142`](../../../spec/specification.md#spec-142--scim-operationen-abgleich-und-paginierung),
[`SPEC-143`](../../../spec/specification.md#spec-143--scim-fehlerklassen),
[`SPEC-144`](../../../spec/specification.md#spec-144--ldap-operationen-abgleich-paginierung-und-verweise),
[`SPEC-145`](../../../spec/specification.md#spec-145--ldap-fehlerklassen),
[`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich),
[`SPEC-147`](../../../spec/specification.md#spec-147--cloud--und-infrastruktur-ziele-fehlerklassen),
[`SPEC-148`](../../../spec/specification.md#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung),
[`SPEC-149`](../../../spec/specification.md#spec-149--jdbc-fehlerklassen),
[`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien),
[`SPEC-151`](../../../spec/specification.md#spec-151--scim-integrations-e2e-szenarien),
[`SPEC-152`](../../../spec/specification.md#spec-152--ldap-integrations-e2e-szenarien),
[`SPEC-153`](../../../spec/specification.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien),
[`SPEC-154`](../../../spec/specification.md#spec-154--jdbc-integrations-e2e-szenarien),
[`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien),
[`SPEC-156`](../../../spec/specification.md#spec-156--bedrohungsregister-der-provisionierungsziele),
[`SPEC-160`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-161`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-162`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-163`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-164`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-165`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-166`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-182`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-184`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-210`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers),
[`ARC-050`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern),
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus),
[`SPEC-135`](../../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api),
[`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele),
[`SPEC-206`](../../../spec/specification.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung),
[`SPEC-319`](../../../spec/specification.md#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung),
[`SPEC-320`](../../../spec/specification.md#spec-320--active-directory-fehlerklassen),
[`SPEC-321`](../../../spec/specification.md#spec-321--active-directory-testinstanz-der-integrations-e2e),
[`SPEC-322`](../../../spec/specification.md#spec-322--active-directory-integrations-e2e-szenarien),
[`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen),
[`SPEC-451`](../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz),
[`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema),
[`SPEC-453`](../../../spec/specification.md#spec-453--zielkonfiguration-und-wahl-des-connectors),
[`SPEC-483`](../../../spec/specification.md#spec-483--port-der-provisionierungsaufträge),
[`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
[`SPEC-408`](../../../spec/specification.md#spec-408--freigabe-der-änderungen-von-abbildung-und-erstübernahme),
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-363`](../../../spec/specification.md#spec-363--bestandsaufnahme-der-zielsysteme),
[`SPEC-364`](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben),
[`SPEC-365`](../../../spec/specification.md#spec-365--erstübernahme-und-schutz-des-abgleichsmerkmals),
[`ARC-114`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-507`](../../../spec/specification.md#spec-507--connector-für-sap-successfactors),
[`SPEC-508`](../../../spec/specification.md#spec-508--sap-successfactors-testumgebung-pflichtfälle-und-gates)

## Kontext

[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) verlangt austauschbare Connectoren, die Zielsysteme
mit einem berechneten Sollzustand abgleichen. Neben Keycloak
([`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel)) führt das Lastenheft sechs
weitere Zielfamilien: SCIM 2.0 ([`LH-FA-28`](../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel)),
LDAP v3 ([`LH-FA-29`](../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel)), die Cloud- und
Infrastruktur-Ziele
([`LH-FA-30`](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele)), JDBC
([`LH-FA-31`](../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel)), Active
Directory ([`LH-FA-44`](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel),
[`LH-RB-16`](../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff)) und SAP SuccessFactors
([`LH-FA-54`](../../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[`LH-RB-17`](../../../spec/lastenheft.md#lh-rb-17--sap-successfactors-schnittstelle)). Jedes Release
liefert alle Familien; keine ist Voraussetzung für die Nutzung des Frameworks, eine Anwendung bindet nur die Connectoren
ihrer Ziele ein; das System ist jeweils nur Client. Die Ausnahmen in den Zusagen, die SAP SuccessFactors als Ziel
braucht, das allein ändert, legt [ADR-0066](0066-sap-successfactors-quelle-und-ziel.md) fest; diese ADR trifft sie
nicht. Sie berühren hier Nr. 1 und Nr. 31, in [ADR-0026](0026-lebenszyklus-der-identitaet.md) Nr. 2, 4 und 8. Wird diese
ADR oder ADR-0026 vor ADR-0066 angenommen, ist die Qualifikation ihrer Nummern nur noch durch eine Folge-ADR möglich.
Die Kriterien aller Familien verlangen dieselben Eigenschaften
(Verifikation des Zielzustands durch Lesen, keine doppelte Wirkung bei Wiederholung, Abgleich über den gesamten
Zielbestand, nachvollziehbarer Fehler oder Quarantäne statt stillem Erfolg, keine Zugangsdaten in Meldungen,
[`LH-QA-23`](../../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion));
familienspezifisch sind die Schutzanforderungen von
[`LH-FA-29`](../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel),
[`LH-FA-30`](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) und
[`LH-FA-31`](../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) sowie
[`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik).

Je Connector verlangen [`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) bis
[`LH-QA-30`](../../../spec/lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e) (für Keycloak
[`LH-QA-24`](../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e), für Active Directory
[`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e), für SAP
SuccessFactors
[`LH-QA-41`](../../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e))
reproduzierbare Integrations-E2E; die Standards bzw. öffentlichen APIs der Ziele sind Randbedingungen
([`LH-RB-07`](../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) bis
[`LH-RB-11`](../../../spec/lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele)). Welchen Umfang
ein Release liefert und nachweist, legt [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) fest.

Entscheidungsdruck: Sieben Zielfamilien mit gemeinsamen Anforderungen und unterschiedlichen Protokollen; eine
Wiederholung darf nicht je Familie anders wirken
([`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), Boundary), und der Kern darf von
keiner Client-Bibliothek eines Ziels abhängen
([`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`SPEC-061`](../../../spec/specification.md#spec-061--modul-abhängigkeitsregeln)).

## Entscheidung

Wir wählen **einen gemeinsamen Connector-Vertrag am Port `ProvisioningTarget`
([`ARC-049`](../../../spec/architecture.md#1-komponenten-übersicht)) und je Zielfamilie einen eigenen, einzeln
einzubindenden Connector-Adapter, der den Vertrag erfüllt und nur trägt, was am Protokoll des Ziels hängt: Operationen,
Abgleich, Paginierung und die Zuordnung von Antworten zu Fehlerklassen**.

1. **Ein Vertrag für alle Familien.** Der Vertrag
   ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag)), externe Kennung,
   Abgleichsmerkmal, Vorab-Abgleich und Verifikation durch Lesen
   ([`SPEC-138`](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation)),
   Fehlerklassen und die geschlossene Menge der Ursachencodes
   ([`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren)), die
   Paginierung des Zielbestands ([`SPEC-140`](../../../spec/specification.md#spec-140--paginierung-des-zielbestands))
   sowie Zugangsdaten, Transportabsicherung und Redaction
   ([`SPEC-141`](../../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction)) sind
   familienunabhängig. Die Zustandsmaschine ist für alle Familien dieselbe: Sie liegt im IAM-Modul
   `open-iam-provisioning`, der Port im Port-Modul `open-iam-api`
   ([ADR-0067](0067-port-module-und-domain-modelle.md)), beide nicht im BLF-Kern
   ([`ARC-005`](../../../spec/architecture.md#1-komponenten-übersicht),
   [`ARC-043`](../../../spec/architecture.md#arc-043--provisionierungszustandsmaschine),
   [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
   [`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
   Nr. 3). Lease, Versuchszähler, Wiederaufnahme aus unbekanntem Ausgang über `RECONCILING`, `RETRIES_EXHAUSTED` und die
   manuelle Entscheidung über quarantänierte Aufträge (Wiederaufnahme oder Verwerfen, autorisiert und auditiert; niemand
   entscheidet über einen Auftrag zur eigenen Person,
   [`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
   Nr. 3) sind Teil dieser gemeinsamen Maschine und nicht je Familie verschieden; ihre Defaults
   ([`SPEC-164`](../../../spec/specification.md#3-defaults-und-konstanten),
   [`SPEC-165`](../../../spec/specification.md#3-defaults-und-konstanten),
   [`SPEC-166`](../../../spec/specification.md#3-defaults-und-konstanten)) sowie die des Zielzugriffs
   ([`SPEC-160`](../../../spec/specification.md#3-defaults-und-konstanten) bis
   [`SPEC-163`](../../../spec/specification.md#3-defaults-und-konstanten)) gelten familienübergreifend. Die
   Fehlerklassen bilden auf die Fehlercodes `CONNECTOR_RETRYABLE`
   ([`SPEC-013`](../../../spec/specification.md#4-fehler-codes-und-logging-felder)) und `CONNECTOR_PERMANENT_FAILURE`
   ([`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts)) ab,
   und jeder Ausgang eines Auftrags erzeugt ein Audit-Ereignis
   ([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis)).
2. **Ein Connector-Adapter je Zielfamilie.** SCIM ([`ARC-051`](../../../spec/architecture.md#1-komponenten-übersicht),
   [`SPEC-142`](../../../spec/specification.md#spec-142--scim-operationen-abgleich-und-paginierung),
   [`SPEC-143`](../../../spec/specification.md#spec-143--scim-fehlerklassen)), LDAP
   ([`ARC-052`](../../../spec/architecture.md#1-komponenten-übersicht),
   [`SPEC-144`](../../../spec/specification.md#spec-144--ldap-operationen-abgleich-paginierung-und-verweise),
   [`SPEC-145`](../../../spec/specification.md#spec-145--ldap-fehlerklassen)), Cloud und Infrastruktur
   ([`ARC-053`](../../../spec/architecture.md#1-komponenten-übersicht),
   [`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich),
   [`SPEC-147`](../../../spec/specification.md#spec-147--cloud--und-infrastruktur-ziele-fehlerklassen)) und JDBC
   ([`ARC-054`](../../../spec/architecture.md#1-komponenten-übersicht),
   [`SPEC-148`](../../../spec/specification.md#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung),
   [`SPEC-149`](../../../spec/specification.md#spec-149--jdbc-fehlerklassen)). Active Directory ist ein eigenes Ziel mit
   eigenem Connector-Artefakt `open-iam-connector-active-directory`
   ([`ARC-074`](../../../spec/architecture.md#1-komponenten-übersicht)), getrennt vom LDAP-Connector: Er spricht LDAP
   nur mit Transportabsicherung, legt Konten deaktiviert an und setzt kein Passwort; Passwort und erstes Aktivieren sind
   Sache des Verzeichnisbetriebs. Solange das System ein neu angelegtes Konto nicht selbst deaktiviert hat, verlangt
   sein Sollzustand weder aktiv noch deaktiviert, damit das erste Aktivieren keine Abweichung ist. Späteres Deaktivieren
   und Reaktivieren folgt dem Sollzustand; ein Konto ohne Passwort aktiviert der Connector nicht (Nr. 19), und lehnt das
   Verzeichnis eine Reaktivierung ab, endet der Auftrag im dauerhaften Fehler. SAP SuccessFactors hat als weitere
   Familie einen eigenen Connector-Adapter `open-iam-connector-successfactors`
   ([`ARC-114`](../../../spec/architecture.md#1-komponenten-übersicht),
   [`SPEC-507`](../../../spec/specification.md#spec-507--connector-für-sap-successfactors)); seine Abbildung, die
   Feldadressen und die Ausnahmen in den Zusagen legt [ADR-0066](0066-sap-successfactors-quelle-und-ziel.md) fest. Eine
   Familie legt nur fest, welche Antwort ihres Ziels in welche Klasse fällt; Keycloak
   ([`ARC-050`](../../../spec/architecture.md#1-komponenten-übersicht)) erfüllt denselben Vertrag und behält seine
   Zuordnung in [`SPEC-135`](../../../spec/specification.md#spec-135--fehlerklassen-der-keycloak-admin-api). Jeder
   Connector ist ein Driven Adapter mit einer eigenen technischen Identität nach dem Prinzip der geringsten Rechte
   ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 5). Gruppen löscht kein
   Connector ([`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) a)); für eine Gruppenklasse gilt ein
   Ziel als eines ohne Löschen. Bei SCIM, LDAP und Active Directory nimmt eine Gruppenklasse außerdem keine Identität
   auf: Eine Abbildung, die das verlangt, ist ungültig und wird beim Vorlegen und Freigeben abgewiesen. Bei den Cloud-
   und Infrastruktur-Zielen bleibt sie zulässig, weil nur sie einer Gruppe Rollen, Policies oder Berechtigungssätze
   gibt; Verlassen und Deaktivieren entziehen die Zuordnungen der Gruppe, und die Gruppe bleibt
   ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 10,
   [`SPEC-225`](../../../spec/specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund)). Ob eine
   Abbildung Identitäten auf eine Mehrnutzerklasse legt, eine Klasse, deren Rechte mehrere nutzen können
   ([`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) n),
   [`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema) Nr. 3), meldet der Connector;
   eine Rolle mit Rechten dort ist genehmigungspflichtig
   ([`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) g),
   [`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 8,
   [ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)). Für `User` bei Kubernetes und `entity` bei Vault,
   und allein für sie, kann der Betreiber je Ziel in der Bindung erklären, dass jedes Subjekt genau einer Person oder
   einem Programm gehört; ohne Erklärung gilt die Pflicht
   ([`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 7).
   Die Erklärung steht bei der Bindung, weil diese je Ziel gilt, allein vom Betreiber kommt und auditiert ist; der
   Connector meldet die Klasse weiter unverändert, und das Framework wendet die Ausnahme an.
3. **Abhängigkeiten.** Ein Connector-Artefakt ist nie Pflichtabhängigkeit eines IAM-Moduls oder des Kerns und hängt nur
   auf den Port und veröffentlichte Ports; Client-Bibliotheken der Ziele (SCIM-, LDAP-, Cloud-SDK-Bibliotheken,
   JDBC-Treiber) sind Abhängigkeit allein des jeweiligen Connector-Artefakts bzw. der Anwendung
   ([`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien),
   [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix)). Ob ein Connector ein SDK des Ziels nutzt
   oder einen schmalen eigenen Client, entscheiden je Ziel die Kriterien (a) bis (c) aus
   [ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md) Nr. 4 (Timeout-Budgets je Aufruf
   erzwingbar, Fehlerklassifikation beim Connector, keine Kopplung an eine nicht unterstützte Server-Version). Jedes
   Release liefert alle Connector-Artefakte des Zuschnitts (ein Artefakt je Ziel, bei Cloud und Infrastruktur sechs;
   [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
   [`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
   [`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)).
4. **Entscheidungslogik bleibt im Katalog.** Die Abbildung eines Ziels, darin die von Berechtigungsnamen (Entitlements)
   auf Zuordnungen, ist versionierte, validierte, deklarative Konfiguration ohne Entscheidungslogik
   ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 4,
   [`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema)); ein Connector entscheidet
   nichts ([`SPEC-035`](../../../spec/specification.md#spec-035--geschäftslogik-verbot-in-adaptern)).
5. **Schutzregeln liegen im Connector, nicht im Kern**, weil nur der Connector das Protokoll des Ziels kennt und nur
   dort Maskierung, Bezeichner und Weiterleitungen geprüft werden können: Zuordnung, Definitionsrechte, Anweisungen,
   Maskierung und Transport legen [`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag)
   Nr. 8, [`SPEC-141`](../../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction),
   [`SPEC-142`](../../../spec/specification.md#spec-142--scim-operationen-abgleich-und-paginierung),
   [`SPEC-144`](../../../spec/specification.md#spec-144--ldap-operationen-abgleich-paginierung-und-verweise),
   [`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich)
   und [`SPEC-148`](../../../spec/specification.md#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung)
   fest. Die Positivliste der Software begrenzt eine zu weit berechtigte Identität nicht; deshalb begrenzt der Betreiber
   die Rechte zusätzlich im Ziel (Pflichtkonfiguration nach
   [`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers)),
   die Bedrohung führt `THR-020`. Weil kein erprobtes Ziel die Identität allein auf die Zuordnungen der Positivliste
   begrenzt, nennt die Spezifikation je Ziel, was es begrenzt und was nicht, behauptet allein Belegtes und behandelt
   die Identität als Administrator ihres Bereichs; was davon hingenommen ist, steht unter Konsequenzen. Enger gefasst
   ist die Konfiguration, wo eine engere Form belegt ist: bei Vault ohne die allgemeinen Pfade `identity/entity` und
   `identity/group`, mit beschränkten Policy-Werten und nach Entscheidung 23; bei LDAP und Active Directory ist
   die erprobte Regelmenge bzw. Delegation die Form, für die die Grenzen gelten, bei Active Directory ohne Konten mit
   Verwaltungsrechten in der Such-Basis; bei Kubernetes schließt die Software `system:`-Namen auch für Gruppen aus. Die
   Grenzen gelten für unmittelbare Zuordnungen; dass ein gelistetes Objekt nichts Weiteres vermittelt, ist Pflicht des
   Betreibers, weil das System die Verschachtelung im Ziel nicht liest.
6. **Nachweis je Familie.** Integrations-E2E gegen eine Testinstanz bzw. Emulation je Ziel und Datenbankprodukt
   ([`SPEC-151`](../../../spec/specification.md#spec-151--scim-integrations-e2e-szenarien) bis
   [`SPEC-154`](../../../spec/specification.md#spec-154--jdbc-integrations-e2e-szenarien)), Harness, Gates und Bericht
   nach [`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) mit allen
   familienübergreifenden Pflichtfällen `PROV-E2E` (Nr. 6), den Bedrohungen der Provisionierungsziele und ihren
   Security-Fällen
   ([`SPEC-156`](../../../spec/specification.md#spec-156--bedrohungsregister-der-provisionierungsziele)). Die Läufe
   jedes Ziels gehören zu jedem Release; ein fehlender, nicht ausgeführter oder fehlgeschlagener Lauf blockiert es
   ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 1).

Nicht Gegenstand dieser ADR sind Zielprodukte und -versionen, die Authentisierungsverfahren zum Ziel, das
Abgleichsmerkmal je Ziel und die Testumgebungen: Sie stehen in der Spezifikation
([`SPEC-138`](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation)
Nr. 2, [`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 3) und,
für die Cloud- und Infrastruktur-Ziele, in
[`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele). Das Verfahren
der Transportabsicherung und die Drift-Policy gelten für alle Familien einheitlich und stehen in der Spezifikation
([`SPEC-141`](../../../spec/specification.md#spec-141--zugangsdaten-transportabsicherung-und-redaction) Nr. 3,
[`SPEC-182`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-184`](../../../spec/specification.md#3-defaults-und-konstanten)). Die Werkzeugklasse der Architekturprüfung, die
den Abhängigkeitsvertrag prüft, legt [ADR-0069](./0069-a-check-allein-als-architektur-pruefer.md) fest.
7. **Das Framework bildet die Zielvorgabe, der Connector vergleicht und schreibt.** Der Port ist typisiert
   ([`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen)): Das
   Framework wendet Abbildung und Sollzustand an; der Connector liest, vergleicht mit den Regeln seines Ziels und
   schreibt allein die Differenz, begleitet von einer Sitzung des Frameworks für Fencing und Eigentumsnachweis. Alle
   Familien teilen ein Abbildungsschema mit zielabhängigem Geltungsbereich, Klassen und Zuordnungsarten
   ([`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema)), die der Connector selbst
   prüft; Konfiguration und Wahl des Connectors je Ziel kommen von der Komposition
   ([`SPEC-453`](../../../spec/specification.md#spec-453--zielkonfiguration-und-wahl-des-connectors)). Aufträge und ihr
   Paar sind Datensätze des Moduls
   ([`SPEC-451`](../../../spec/specification.md#spec-451--provisionierungsauftrag-datensatz-und-persistenz),
   [ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md)).
8. **Aufträge über einen Driving Port.** `ProvisioningOrderPort` liest, listet und entscheidet Aufträge, auch ohne
   Identitätsverwaltung. Lesen verlangt `provisioning.order.read` und `object.read` am Quellobjekt, Entscheiden
   `provisioning.order.decide` je Auftrag mit erwarteter Version und `commandId`. Die Sicht trägt weder Zielvorgabe noch
   Kennungen im Ziel, Personen oder Attributwerte. Die Sammel-Wiederaufnahme verlangt die Berechtigung auch dann, wenn
   kein Auftrag wartet, nennt je abgewiesenem Auftrag den Fehlercode und verschweigt Aufträge, die der Principal nicht
   lesen darf, kenntlich an `restrictedToReadable`. Über denselben Port nennt das Framework die Ziele, die zum Löschen
   einer Identität freizugeben sind ([ADR-0026](0026-lebenszyklus-der-identitaet.md))
   ([`SPEC-483`](../../../spec/specification.md#spec-483--port-der-provisionierungsaufträge)).
9. **Entfernen eines Ziels.** Ein Ziel entfernt allein der Betreiber, ausdrücklich über die Bindungen; Weglassen allein
   entfernt nichts. In der Transaktion der Übernahme entfallen Abbildung und Erstübernahme, offene Änderungen verfallen,
   und jeder nicht abgeschlossene Auftrag wird verworfen; das Framework ruft das Ziel nicht auf, und die Aufzeichnungen
   verwalteter Konten bleiben
   ([`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 4,
   [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) m)). Aus der Konfiguration der Komposition darf
   ein Ziel mit wirksamer Abbildung erst danach verschwinden; sonst scheitert die Initialisierung
   ([`SPEC-453`](../../../spec/specification.md#spec-453--zielkonfiguration-und-wahl-des-connectors) Nr. 2). Die
   Übergabe, die ein Ziel entfernt, erhöht zuerst den Rechtezähler des Mandanten, sodass kein gleichzeitig entstehender
   Auftrag stehen bleibt. Geht ein Entfernen durch einen Restore verloren, wiederholt der Betreiber es ohne neue
   Bindung: Er führt das Ziel mit der zuletzt gültigen Kennung seiner Bindung wieder in der Zielliste und nennt diese
   Kennung als entfernt. Es zählt, dass Zielkonfiguration, Abbildung oder ein offener Auftrag sie nennen, sodass auch
   ein früherer Ersatz der Bindung das Entfernen nicht wirkungslos macht
   ([`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 4 h)
   und i)).
10. **Konten von Programmen.** Der Port kennt Konten, unter denen ein Programm selbst handelt (`serviceAccount`): nur
    für Dienstidentitäten, nie selbsttätig übernommen oder gelöscht. Konten, die ein Ziel nicht aufzählt, sucht der
    Connector nach Abgleichswerten, die das Framework nennt (`serviceMatchValues`), sodass allein er die Eigenheit
    seines Ziels kennt
    ([`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 2
    e)); verwaltete nennt es zusätzlich mit ihrer externen Kennung (`serviceExternalIds`), damit ein geändertes oder
    nachträglich pseudonymisiertes Abgleichsmerkmal sie nicht aus dem Bericht nimmt. Trägt ein solches Konto
    Verwaltungsrechte (`administrativeRights`), begrenzt das Framework die Zielvorgabe auf
    Entzug und Deaktivieren (Nr. 2 f)), sodass kein Connector diese Grenze selbst nachbilden muss. Von den
    mitgelieferten Connectoren nutzt all das allein der für Keycloak; die Gründe stehen in
    [ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md) Nr. 9, der Nachweis unter
    [Belege](#belege).
11. **Die Objektklasse der Identitäten wechselt nicht, solange Konten bestehen**
    ([`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema) Nr. 2 i)). Ein `account`
    führt keine Klasse; nach einem Wechsel zeigte seine externe Kennung auf ein Objekt der früheren Klasse, und die
    Genehmigungspflicht richtete sich nach der neuen. Die Abweisung braucht keine Annahme darüber, wie ein Connector
    eine solche Kennung behandelt.
12. **Namen mit `system:` bei Kubernetes** werden weder als Benutzer noch als Gruppe zugeordnet, auch nicht mit der
    Erklärung zur Eindeutigkeit, nach
   [`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich)
    Nr. 10. Die Erklärung betrifft allein, wie viele unter einem Benutzernamen handeln, und ist kein Weg, über `User`
    oder `Group` Subjekte anderer Art zu erreichen; eine Bindung an `system:authenticated` gäbe jedem Angemeldeten die
    Rolle.
13. **Ein im Ziel verschwundenes verwaltetes Konto** behandelt das Framework für alle Connectoren mit eigenen Konten
    gleich
    ([`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 2
    g)). Deaktivieren und Löschen gelten als erreicht: Der Connector findet nichts, woran er sie ausführen könnte, und
    ein dauerhaft fehlerhafter Auftrag hielte Sperre, Austritt und das Löschen der Identität ohne Ausweg auf. Ein an
    seiner Stelle entstandenes Konto wird nie selbsttätig übernommen, auch nicht bei eingeschalteter Erstübernahme, weil
    das Abgleichsmerkmal allein nicht belegt, dass es derselben Person oder demselben Programm gehört; allein die
    bestätigte Zuordnung löst die Aufzeichnung ab
    ([`SPEC-364`](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben) Nr. 2 a)), und erst mit
    ihrer Bestätigung, damit eine entfallene Zuordnung kein Paar ohne `account` zurücklässt. Das Fehlen stellt das
    Framework am Lesen des Connectors fest, sodass keine Familie eine eigene Regel braucht; ein Connector darf dafür
    ein neu angelegtes Konto nicht unter der alten Kennung melden (`TGT-CT-11`).
14. **Die Kennung eines Datenbankkontos ist die OID seiner Rolle**
    ([`SPEC-148`](../../../spec/specification.md#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung)
    Nr. 9), weil sie beim Umbenennen bleibt und beim Neuanlegen wechselt, während der Name ein neues Konto träfe.
    Der Nachweis der eigenen Anlage führt die OID, damit nach verlorener Prüfung kein gleichnamiges Konto als selbst
    angelegt gilt. Bezeichner und im Modus `ACCOUNTS_AND_ROLES` Konto- und Rollennamen über 63 Byte werden vor jedem
    Aufruf abgewiesen (Nr. 2 a)), weil PostgreSQL sie kürzt und eine Anweisung dann ein anderes Objekt träfe; Werte in
    Zeilen sind keine Bezeichner.
15. **Eine Mitgliedschaft zählt, gleich wer sie vergeben hat**
    ([`SPEC-148`](../../../spec/specification.md#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung)
    Nr. 10). PostgreSQL beantwortet den Entzug einer fremd vergebenen Mitgliedschaft mit einer Warnung und lässt sie
    bestehen; ohne Lesen über alle Vergeber gälte der Entzug als ausgeführt. Der Auftrag endet dauerhaft, die übrigen
    Entzüge und Änderungen ohne neue Rechte (Entscheidung 28) bleiben festgeschrieben, damit Sperre und die eigenen
    Entzüge nicht an der fremden Vergabe scheitern.
16. **Vault-Objekte werden vor dem Anlegen gelesen**, nach
   [`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich)
    Nr. 11, weil Vault beim Anlegen unter vorhandenem Namen ohne Fehler überschreibt. Das Rennen zwischen Lesen und
    Schreiben lässt sich im Ziel auf den erprobten Wegen nicht schließen und ist hingenommen.
17. **AWS IAM Identity Center gleicht über `UserName` und `DisplayName` ab und übernimmt nie selbsttätig**
    ([`SPEC-206`](../../../spec/specification.md#spec-206--aws-genutzte-operationen-und-abdeckung-der-testumgebung)
    Nr. 3). `CreateUser` und `CreateGroup` führen nach der Dokumentation kein `ExternalIds`, und die Suche nach einem
    eindeutigen Attribut kennt für Benutzer `userName`. Ein Name belegt nicht, dass ein Objekt demselben Zweck dient;
    wiedererkannt wird ein angelegtes Objekt deshalb über seine Kennung bzw. das Kennzeichen der Anlage.
18. **Eine Aussage über ein Ziel steht allein, wo ein Beleg sie trägt**; Emulationen belegen Aussagen über den
    Connector, nicht über den Anbieter ([ADR-0024](0024-testumgebungen-der-cloud-ziele.md)).
19. **Der Active-Directory-Connector aktiviert kein Konto ohne Zeitpunkt des Passworts**, nach
 [`SPEC-319`](../../../spec/specification.md#spec-319--active-directory-gegenstand-operationen-abgleich-und-aktivierung)
    Nr. 6 d), und verlässt sich dafür nicht auf das Verzeichnis, weil die erprobte Testinstanz ein Konto ohne Passwort
    aktiviert. Geprüft wird `pwdLastSet`, das ohne gesetztes Passwort 0 ist. Es ist ein Näherungsmerkmal: Dass ein
    Zeitpunkt ein Passwort belegt, ist nicht erprobt, und dass eine Pflicht zur Änderung bei der nächsten Anmeldung 0
    ergibt, ist eine Annahme; ein solches Konto wird dann ebenfalls nicht aktiviert.

20. **Entzüge laufen unabhängig vom Rest**
    ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 11,
    [`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 6 f)):
    Der Connector sendet sie zuerst und schreibt sie fest, und bei einer Abweisung vor dem Aufruf übergibt das Framework
    allein sie. Sperre, Austritt und Rücknahme eines Rechts dürfen nicht an einer fehlenden Definition, einem
    abgelehnten Wert oder einer Zuordnung außerhalb der Positivliste hängen. Der Auftrag gilt dabei nie als ausgeführt.
    Die Reihenfolge liegt im Connector, weil nur er weiß, welche Prüfung und welcher Aufruf allein die übrigen
    Änderungen betreffen.
21. **Änderungen an gemeinsamen Zielobjekten ordnet eine Sperre der Datenhaltung**
    ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 12,
    [`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 6 g)),
    weil Aufträge verschiedener Paare dieselbe Liste lesen und zurückschreiben und ein Ziel wie Vault auf den erprobten
    Wegen kein bedingtes Schreiben bietet. Der Connector nimmt sie, weil nur er das Objekt kennt, das ein Aufruf ändert.
    Der Schlüssel nennt den `targetType` und das Objekt, nicht Mandant, Ziel oder Gegenstelle: Zwei Bindungen können
    dasselbe Zielsystem unter verschiedenen Adressen erreichen, und zu viel zu serialisieren kostet allein Zeit.
22. **Gesperrte Felder je Ziel sind zweiteilig**
   ([`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema) Nr. 2 l)): Fest gesperrt
   bleiben Zustand, Anmeldegeheimnis, Mitgliedschaft und Rollen sowie Strukturfelder, weil Lebenszyklus, Positivliste
   und Connector-Vertrag allein sie führen dürfen; die übrigen sind Vorgabe und je Abbildung freischaltbar, mit
   Freigabe und Audit, weil Betriebe solche Felder aus Stammdaten pflegen und die zweite Person die Wirkung auf Rechte
   verantworten kann. Öffentliche Schlüssel und Zertifikate zur Anmeldung sind keine Geheimnisse und freischaltbar.
   Strukturfeld ist, was die Art bestimmt, vom Ziel geführt wird oder außerhalb der Operationen des Ziels
   liegt. Die Einordnung stammt aus den Schemata der Ziele und ist an ihnen nicht erprobt. Bei `ldap` und
   `active-directory` gehören dazu die Attribute, die Anmeldegeheimnis, Vorgaben dazu oder Gültigkeit führen (RFC 3112,
   RFC 2307, Password Policy, bei `ldap` auch die Schemata von Samba und Kerberos); auch diese Zuordnung ist
   Schemawissen ohne Beleg im Repository. `shadowFlag` steht nicht darin, weil ihm keine Wirkung zugeschrieben ist.
   Felder, die dem entsprechen, was ein anderes Ziel führt, sind wie dort eingeordnet. Zugesagt sind die je Ziel
   festgelegten Felder ohne Vollständigkeit, weil eine feste Liste nicht jedes Schema umfassen kann. Das Lastenheft
   nennt davon für die meisten Ziele wenige Kernfelder als Mindestumfang, damit eine Fortschreibung der Spezifikation
   sie nicht freigibt; für `aws-iam`, `azure` und `kubernetes` nennt es keine.
23. **Vault: Gruppen allein unter einem Namenspräfix**
   ([`SPEC-146`](../../../spec/specification.md#spec-146--cloud--und-infrastruktur-ziele-gegenstand-rechte-und-abgleich)
    Nr. 11 und Nr. 12,
   [`SPEC-212`](../../../spec/specification.md#spec-212--rechtebegrenzung-im-ziel-pflichtkonfiguration-des-betreibers)):
    Policies stehen unmittelbar am Objekt, die Pflichtkonfiguration verbietet der technischen Identität ihre eigene
    Entity über Kennung und Namen, und der Betreiber hält Gruppen mit dem Präfix frei von nicht gelisteten Policies und
    aus privilegierten Gruppen und leitet keine Rechte aus `metadata` einer Entity oder Gruppe ab. Das Präfix gehört
    zur Abbildung und hat den Default `iam-`, weil allein die Beschränkung auf ein Präfix schützt, nicht sein Wortlaut.
    Gemessen ist das Ableiten aus `metadata` einer Entity; für Gruppen folgt die Pflicht derselben Form, ohne Messung.
24. **Bei LDAP zieht das Verzeichnis die Verweise nach**
   ([`SPEC-144`](../../../spec/specification.md#spec-144--ldap-operationen-abgleich-paginierung-und-verweise) Nr. 8),
   nicht der Connector, weil ein Verzeichnis Verweise auch in Gruppen führt, die der Connector weder lesen noch ändern
   darf. Bei OpenLDAP braucht es `refint` mit `olcRefintNothing`: Gemessen (`belege/0018/ldap-refint-2.6.16/`) bleibt
   ohne es beim Löschen der einzige Wert stehen, mit ihm steht dort der Platzhalter, auch bei sofortiger Neuanlage und
   ohne Eintrag am Platzhalter-DN. Der Platzhalter-DN muss dem Servicekonto verschlossen sein, sonst erbte es, was der
   gelöschte Eintrag hatte.
25. **Die Meldung einer Abweichung nennt ihren Gegenstand** über Identität und Suchwert des Kontos
    ([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis) g)), weil Audit-Ereignisse weder Namen noch
    externe Kennungen tragen.
26. **Verweise nach Namen sind Pflicht des Betreibers, und das Framework hilft dabei**
   ([`SPEC-144`](../../../spec/specification.md#spec-144--ldap-operationen-abgleich-paginierung-und-verweise) Nr. 9,
   [`SPEC-501`](../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen)):
   `refint` erfasst `memberUid` nicht (gemessen, R1 bis R6). Die Funktionen finden ohne Wirkung und entfernen allein
   auf ausdrücklichen Aufruf, weil ein Name inzwischen einem anderen gehören kann; sie zeigen dessen Träger vorher und
   verlangen dafür die ausdrückliche Angabe.
27. **Eigene Anmeldung und eigener Port**
   ([`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
   [`SPEC-501`](../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen)):
   Entfernen braucht Rechte außerhalb des Geltungsbereichs der Abbildung; gäbe sie der Betreiber dem Servicekonto,
   wüchsen dessen Rechte für jeden Auftrag. Der Driving Port `TargetReferencePort` ist in `open-iam-api` deklariert und
   in `open-iam-provisioning` umgesetzt ([ADR-0067](0067-port-module-und-domain-modelle.md) Nr. 1), also in der
   Anwendungsschicht und nicht im Connector, weil Berechtigung und Audit Sache des Frameworks sind. Der Driven Port
   `TargetReferences` liegt ebenfalls in `open-iam-api`; ihn setzt der Connector um, hier der LDAP-Connector
   ([`SPEC-501`](../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen)
   Nr. 1).
28. **Neue Rechte folgen erst auf ausgeführte Entzüge**
   ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 11 e)), bei jedem Ziel,
   damit ein abgewiesener Entzug zusammen mit einer neuen Zuordnung nicht zu mehr Rechten führt, als vorher und nachher
   verlangt sind.

29. **Der Betreiber begrenzt, wo die Verweisfunktionen wirken**
   ([`SPEC-501`](../../../spec/specification.md#spec-501--ldap-verweise-auf-ehemalige-konten-finden-und-entfernen)
   Nr. 4, [`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber)),
   in derselben Bindung wie die getrennte Anmeldung, weil die Rechte dieses Kontos im Verzeichnis nicht je Mandant
   geschnitten sein müssen. Der frühere Distinguished Name liegt unter einer Konto-Basis, damit in einer gemeinsam
   genannten Gruppe nach Distinguished Name allein eigene Konten entfernt werden; bei Namen leistet das keine Basis.
   Ob ein Distinguished Name darin liegt, beantwortet der Connector, weil nur er die Vergleichsregeln seines
   Verzeichnisses kennt. Ein Name mit `=` wird abgewiesen: Ein Distinguished Name in Textform führt es immer, und so
   braucht die Grenze kein Wissen darüber, welche Attribute Distinguished Names tragen.
30. **Das Audit eines Entfernens führt Suchwerte**
   ([`SPEC-364`](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben) Nr. 5) von Konto, Wert und
   Eintrag, weil Audit-Ereignisse weder Namen noch Distinguished Names tragen. Verwendet wird die vorhandene Funktion,
   die auch die Meldung einer Abweichung nutzt, ohne neuen Schlüsselzweck. Ohne Schlüssel wird nichts entfernt. Die
   Suchwerte entstehen über die Schreibweise des Aufrufs, nicht über eine normalisierte Form, weil sich Distinguished
   Names ohne das Schema des Verzeichnisses nicht verlässlich vereinheitlichen lassen. Ein Attribut steht allein nach
   einem Fund im Ereignis, und die Zahl der Verweise je Aufruf ist begrenzt, damit kein Aufrufer Text in die Kette
   schreibt.
31. **Die Rücknahme eines Werts ist ein Entzug**
   ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 11 f) und g)), weil an
   einem freigeschalteten Feld eine Anmeldung oder ein Recht hängen kann. Ausgenommen sind Felder, in denen ein Wert
   allein einschränkt, weil ihr Entfernen erweitern würde. Welche das sind, ist Schemawissen ohne Beleg im Repository.
   Lässt sich ein Wert nicht ohne Nachfolger entfernen, ersetzt der Connector ihn nach den übrigen Entzügen, sonst ließe
   sich ein Pflichtattribut nie ändern. Behält das Ziel ihn allein, weil eine Abweisung den Nachfolger zurückhält, trägt
   der Auftrag deren Ursachencode, weil sonst derselbe Auftrag je nach Ziel wiederaufnehmbar wäre oder nicht. Die
   Definition des Entzugs steht einmal; auch die Rückführung pseudonymer Werte folgt ihr, weil zwei Aufzählungen die
   Rücknahme je nach gelesener Stelle ausfallen ließen.

## Verglichene Alternativen

Zu Entzügen neben einer scheiternden Änderung:

| Option | Pro | Contra |
|---|---|---|
| **A — Der Connector sendet Entzüge zuerst; das Framework übergibt bei eigener Abweisung allein sie (gewählt)** | Wirkt bei jeder Fehlerursache; ein Aufruf je Versuch | Änderungen eines Auftrags sind nicht mehr gemeinsam atomar; die Reihenfolge eines eigenen Connectors belegt allein der Vertragsfall |
| B — Das Framework ruft je Auftrag zweimal auf, erst für die Entzüge | Auch ein eigener Connector hält die Reihenfolge ein | Ein zusätzliches Lesen und Schreiben je Auftrag; die Regeln einer Familie nach einem abgewiesenen Entzug verteilten sich auf zwei Aufrufe |
| C — Der Auftrag bleibt eine Einheit | Kein Teilstand | Sperre und Austritt scheitern an jeder anderen Änderung desselben Auftrags |

Zu Änderungen an gemeinsamen Zielobjekten:

| Option | Pro | Contra |
|---|---|---|
| **A — Sperre je Objekt in der Datenhaltung (gewählt)** | Wirkt über Prozesse; allein dasselbe Objekt wartet | Der Connector muss sie rufen; ein verspäteter Aufruf mit unbekanntem Ausgang bleibt möglich |
| B — Alle Aufträge eines Ziels nacheinander | Kein Beitrag des Connectors | Ein langsamer Auftrag hält jeden anderen auf, auch ohne gemeinsames Objekt |
| C — Bedingtes Schreiben im Ziel verlangen | Wirkt auch gegen Dritte | Nicht jedes Ziel bietet es, Vault auf den erprobten Wegen nicht |
| D — Serialisierung je Prozess | Keine Daten | Wirkt nicht bei mehreren Instanzen |

Zur Form der Pflichtkonfiguration bei Vault (Buchstaben der Probe unter [Belege](#belege)):

| Option | Pro | Contra |
|---|---|---|
| **N — Namenspräfix, Policy-Werte beschränkt, Policies am Objekt (gewählt), mit `deny` auf die eigene Entity** | Keiner der erprobten Angriffe eskalierte; Gruppen anlegen, zuordnen und entziehen gelingt | Gruppen ohne Präfix sind nicht verwaltbar; eine nicht gelistete Policy am Objekt verhindert auch den Entzug; drei Pflichten beim Betreiber; N mit `deny` ist nicht als eine Form gemessen |
| P — Gruppen einzeln benannt | Keiner der erprobten Angriffe eskalierte | Keine neue Gruppe anlegbar; jede Gruppe einzeln in der Policy |
| E, D, X — fremde Policy in der Liste, `denied_parameters` oder `deny`-Pfade statt Beschränkung | Entzug neben fremder Policy teils möglich | Erprobte Angriffe eskalieren |
| T, H, Z — Träger- bzw. Haltergruppen | Entzug neben fremder Policy gelingt | Zuordnungen liefen über Gruppen, die der Betreiber anlegt oder das System zusätzlich führt; Gegenstand ist die Policy am Objekt |

Zu Verweisen nach Distinguished Name:

| Option | Pro | Contra |
|---|---|---|
| **A — Das Verzeichnis zieht sie nach (gewählt)** | Erfasst auch Gruppen außerhalb der Rechte des Connectors | Pflicht des Betreibers, die das System nicht prüft |
| B — Der Connector zieht selbst nach | Keine Voraussetzung | Gruppen außerhalb der Abbildung sieht und ändert er nicht |

Zu Verweisen nach Namen:

| Option | Pro | Contra |
|---|---|---|
| **A — Pflicht des Betreibers, dazu Funktionen zum Finden und auf Aufruf Entfernen (gewählt)** | Nichts geschieht ohne Entscheidung; auch außerhalb des Geltungsbereichs | Pflicht bleibt beim Betreiber; eigenes Konto im Verzeichnis |
| B — Allein die Pflicht | Kein neuer Port | Jeder Betrieb baut die Suche selbst |
| C — Selbsttätig beim Löschen und Umbenennen entfernen | Kein Handgriff | Ein inzwischen vergebener Name verlöre Rechte; das Servicekonto bräuchte Schreibrechte weit über die Abbildung hinaus |

Zu neuen Rechten nach einem gescheiterten Entzug:

| Option | Pro | Contra |
|---|---|---|
| **A — Bei keinem Ziel (gewählt)** | Rechte steigen nie, während ein Entzug aussteht; eine Regel | Ein dauerhaft abgewiesener Entzug hält auch erwünschte Zuordnungen auf |
| B — Je Ziel verschieden | Mehr geht durch | Welche Rechte entstehen, hinge vom Ziel ab |

Zu den gesperrten Feldern:

| Option | Pro | Contra |
|---|---|---|
| **A — Fest gesperrt und freischaltbar (gewählt)** | Schutz als Vorgabe, eigener Weg mit zweiter Person | Zwei Listen je Ziel zu pflegen |
| B — Eine feste Liste ohne Ausnahme | Einfach | Pflege von etwa `gidNumber` nur mit eigenem Connector |
| C — Alles freischaltbar | Volle Freiheit | Zustand und Zuordnungen hätten zwei Wege, die sich widersprechen |

Zur Grenze der Verweisfunktionen:

| Option | Pro | Contra |
|---|---|---|
| **A — Basen in der Betreiberbindung (gewählt)** | Gilt unabhängig von den Rechten im Verzeichnis; der Betreiber nennt gemeinsame Gruppen bewusst | Überschneidungen erkennt das System nicht; eine weitere Angabe je Ziel |
| B — Allein die Rechte des Kontos im Verzeichnis | Keine neue Angabe | Das System prüft sie nicht; ein weit berechtigtes Konto wirkt über Mandanten |
| C — Der Geltungsbereich der Abbildung | Schon vorhanden | Ihn ändern zwei Personen des Mandanten selbst; Gruppen außerhalb sind gerade der Zweck |

Zu einem Distinguished Name im Namensweg:

| Option | Pro | Contra |
|---|---|---|
| **A — Namen mit `=` abweisen (gewählt)** | Gilt für jede Schreibweise und jedes Attribut, ohne Schema | Ein Name, der `=` enthält, ist mit den Funktionen nicht entfernbar |
| B — Bekannte DN-Attribute in `nameAttributes` abweisen | Namen bleiben frei | Ein unbekanntes Attribut mit Distinguished Names bliebe offen |
| C — Der Betreiber nennt die Namensattribute | Eng | Eine weitere Angabe; ein falsch genanntes Attribut öffnet den Weg wieder |

Zum Audit eines Verweis-Entfernens:

| Option | Pro | Contra |
|---|---|---|
| **A — Suchwerte (gewählt)** | Kein Klartext; ein bekannter Wert lässt sich zuordnen | Zuordnen braucht den Schlüssel; unbekannte Werte lassen sich nicht ablesen |
| B — Namen und Distinguished Names | Unmittelbar lesbar | Personenbezug in einer Kette, die nicht geändert wird |
| C — Allein Zahlen | Nichts Zusätzliches | Wessen Verweise entfernt wurden, bleibt offen |

Zur Rücknahme eines Werts neben einem abgewiesenen Teil:

| Option | Pro | Contra |
|---|---|---|
| **A — Entfernen ist Entzug, außer bei einschränkenden Feldern (gewählt)** | Ein zurückgenommener Schlüssel wirkt nicht weiter | Liste einschränkender Felder je Ziel zu pflegen; ihre Verschärfung wartet auf den ganzen Auftrag |
| B — Jedes Entfernen ist Entzug | Eine Regel | Das Leeren einer Beschränkung gäbe neben einem abgewiesenen Teil mehr Rechte |
| C — Kein Entzug | Keine Teilstände an Feldern | Ein zurückgenommener Wert bleibt, solange ein anderer Teil scheitert |

Zum Aufbau eines gemeinsamen Vertrags:

| Option | Pro | Contra |
|---|---|---|
| A — Ein Connector je Zielsystem ohne gemeinsamen Vertrag: Jeder Connector definiert Abgleich, Verifikation und Fehlerbehandlung selbst | Jeder Connector nutzt die Eigenheiten seines Ziels ohne Rücksicht auf die anderen; die Familien lassen sich unabhängig voneinander umsetzen | Vorab-Abgleich, Verifikation, Quarantäne und Redaction würden je Familie eigenständig umgesetzt, obwohl die Kriterien aller Familien dieselben Eigenschaften verlangen ([`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [`LH-FA-28`](../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) bis [`LH-FA-31`](../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel), [`LH-FA-44`](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel)); die Zustandsmaschine nach [`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) wäre nicht für alle gleich, und der Port-Contract-Test ([`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)) hätte keinen gemeinsamen Maßstab für die Fehlerfälle; eine Lücke wie ein Teilbestand, der als Istzustand gilt, fiele familienweise erst im jeweiligen E2E auf |
| B — Ein generischer REST-/Mapping-Connector für alle Ziele: Zielzugriff, Filter und Fehlerzuordnung als deklarative Beschreibung | Ein Artefakt und eine Testinstanz-Klasse; ein weiteres Ziel entsteht durch Konfiguration statt durch einen Adapter | LDAP (Paged Results, Referrals, Ergebniscodes) und JDBC (Treiber, lokale Transaktion, gebundene Parameter) sind keine REST-Ziele; die Beschreibung müsste Filtermaskierung nach RFC 4514 und RFC 4515, parametrisierte Anweisungen und seitenweises Lesen ausdrücken und wäre damit eine zweite deklarative Sprache neben der Ausdruckssprache des Katalogs ([ADR-0003](./0003-deklarative-ausdruckssprache.md)) mit eigener Positivliste und eigenem Negativtest-Bestand; Konfiguration, die Anweisungstext oder Filter bestimmt, rückte in die Nähe der kundenseitigen Anweisungen, die [`LH-QA-01`](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) und [`LH-FA-31`](../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) ausschließen |
| C — Nichts tun: Nur der Port `ProvisioningTarget` ist festgelegt, Connectoren entstehen in der Anwendung | Kein Pflegeaufwand für Vertrag und Zielfamilien; Umfang und Technik bleiben offen | [`LH-FA-28`](../../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) bis [`LH-FA-31`](../../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel) beschreiben das Verhalten der Connectoren als Anforderung des Systems; ohne gemeinsame Festlegung entstünden Verifikation, Fehlerklassen und Ursachencodes in jeder Anwendung anders, und weder der Abgleich über den gesamten Zielbestand noch die Redaction wären nachweisbar ([`LH-QA-27`](../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e) bis [`LH-QA-30`](../../../spec/lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e)) |
| **D — Gemeinsamer Vertrag plus ein Connector-Adapter je Zielfamilie** | Was alle Kriterien teilen, steht einmal (Vertrag, Zustandsmaschine, Port-Contract-Fixtures); jede Familie trägt nur die Protokollspezifika; Client-Bibliotheken bleiben je Connector-Artefakt, und eine Anwendung erhält nur die der eingebundenen Connectoren | Der Vertrag muss die Eigenschaften aller Familien tragen, auch die nur einer Familie (verzögerte Sichtbarkeit bei Cloud- und Infrastruktur-Zielen, nicht transaktionale Konto- und Rollenanweisungen bei JDBC); sieben Adapter brauchen je eine Testinstanz oder Emulation und eigene Pflege |

Für den Zugang zu Active Directory wurden zusätzlich verglichen:

| Option | Pro | Contra |
|---|---|---|
| **A — Eigener Connector, Konten deaktiviert und ohne Passwort (gewählt)** | Das Ziel hat seine Eigenschaften (Aktivierungszustand, Kennwortrichtlinie) an einer Stelle; kein Passwort durchläuft das Framework; [`LH-FA-44`](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) verlangt ein eigenes Ziel | Ein weiteres Artefakt und eine weitere Testinstanz; ein neues Konto ist ohne Handlung des Verzeichnisbetriebs nicht nutzbar |
| B — Profil im LDAP-Connector | Ein Protokollclient, weniger Code | [`LH-FA-44`](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) trennt die Ziele; Verhalten, Fehlerklassen und Nachweis des LDAP-Ziels würden von Eigenheiten eines Produkts abhängen |
| C — Eigener Connector, der ein Initialpasswort setzt und das Konto aktiviert | Neue Konten sind sofort nutzbar | Passwortvergabe ist ausgeschlossen; ein Passwort bräuchte Erzeugung, Zustellung und Schutz und stünde in Secret-Pfaden des Frameworks |

Zur Aufteilung zwischen Framework und Connector:

| Option | Pro | Contra |
|---|---|---|
| **A — Framework bildet die Zielvorgabe, Connector vergleicht und schreibt (gewählt)** | Kontobedarf, Positivliste und Vorschau sind in jeder Familie gleich; ein eigener Connector übersetzt nur ins Protokoll | Breite, familienneutrale Typen; das Framework vertraut darauf, dass der Connector vor jedem Schreiben fragt und die Bindung vergleicht |
| B — Der Connector wendet Abbildung und Berechtigungsnamen selbst an | Schmaler Port | Jede Familie und jeder eigene Connector bildet anders ab; Vorschau und Neuableitung wären nicht vergleichbar |
| C — Das Framework plant jeden Einzelaufruf am Ziel | Der Connector trifft nichts | Transaktionen über JDBC und das Ersetzen ganzer Listen passen nicht in vorgeplante Einzelaufrufe |

Zum Abbildungsschema:

| Option | Pro | Contra |
|---|---|---|
| **A — Ein gemeinsames Schema mit zielabhängigen Zeichenketten (gewählt)** | Ein neues Ziel ändert die öffentliche API nicht; das Framework wertet Positivliste und Kontobedarf aus | Klassen und Arten werden erst zur Laufzeit geprüft |
| B — Ein Typ je Zielfamilie | Prüfung zur Übersetzungszeit | Jedes Ziel änderte die öffentliche API, auch ein eigener Connector wäre nicht möglich |
| C — Freie Dokumente je Connector | Volle Freiheit | Das Framework könnte weder Positivliste noch Vorschau auswerten |

Zum Löschen von Gruppen:

| Option | Pro | Contra |
|---|---|---|
| **A — Gruppen werden nie gelöscht (gewählt)** | Kein Weg entfernt mit einer Gruppe die Rechte auch nicht verwalteter Mitglieder; der Gegenstand ist in jeder Familie gleich | Leere Gruppen bleiben im Ziel, der Betreiber räumt sie auf |
| B — Löschen auf ausdrückliche Anforderung des Sollzustands | Das Ziel bleibt ohne Handarbeit sauber | Der Sollzustand `DELETED` entsteht allein aus dem Lebenszyklus der Identität; für Gruppen bräuchte es einen eigenen Weg und eigene Regeln |
| C — Leere Gruppen selbsttätig löschen | Keine Handarbeit | Ohne Mitglieder aus Sicht des Systems heißt nicht ungenutzt im Ziel |

Zu Identitäten auf Gruppenklassen:

| Option | Pro | Contra |
|---|---|---|
| **A — Abweisen bei SCIM, LDAP und Active Directory, zulassen bei Cloud und Infrastruktur (gewählt)** | Rollen, Policies und Berechtigungssätze bleiben für Gruppen der Cloud-Ziele erreichbar; wo die Gruppe nichts davon erhält, zeigt sich der Fehler beim Vorlegen | Zwei Regeln je Zielfamilie; bei Cloud-Zielen steht eine Identität für eine Gruppe |
| B — In allen Zielen abweisen | Eine Regel; kein Austritt trifft eine Gruppe | Keine Gruppe eines Cloud-Ziels erhielte noch eine Rolle oder Policy, obwohl der Gegenstand dieser Ziele das verlangt |
| C — In allen Zielen zulassen und nur das Löschen auslassen | Eine Regel | Bei SCIM, LDAP und Active Directory stünde eine Identität für eine Gruppe, ohne dass diese etwas erhielte, was eine Gruppe braucht |
| D — Zuordnungen auch an Quellobjekte ohne Lebenszyklus | Gruppen erhielten Rollen und Policies ohne Identität dahinter | Zuweisung, Genehmigung, Funktionstrennung und Rezertifizierung gelten allein für Identitäten und müssten erweitert werden |

Zu den Klassen, deren Rollen eine Genehmigung brauchen:

| Option | Pro | Contra |
|---|---|---|
| **A — Mehrnutzerklassen, vom Connector gemeldet (gewählt)** | Erfasst Gruppen, annehmbare Rollen und Dienstkonten; gewöhnliche Benutzerkonten bleiben direkt zuweisbar; eigene Connectoren melden ihre Klassen selbst | Mehr Genehmigungen; in Kubernetes- und Vault-Zielen für jede Rolle; die Meldung eines eigenen Connectors ist nicht prüfbar |
| B — Allein Gruppenklassen | Weniger Genehmigungen | Wer eine annehmbare Rolle oder ein Dienstkonto mitnutzt, gäbe ihm allein Rechte |
| C — Jede Abbildung von Identitäten | Keine Einstufung, nichts zu melden | Keine direkte Zuweisung mit Zielwirkung mehr, auch nicht an Benutzerkonten |
| D — Je Zielobjekt feststellen, wer es nutzt | Erfasst auch mehrfach genutzte Benutzerkonten | Mitgliedschaften, Vertrauensregeln und Anmeldungen liegen außerhalb des Gegenstands und sind nicht in jedem Ziel lesbar |

Zu `User` bei Kubernetes und `entity` bei Vault:

| Option | Pro | Contra |
|---|---|---|
| **A — Mehrnutzerklasse, außer der Betreiber erklärt je Ziel die Eindeutigkeit (gewählt)** | Sicherer Default; Betriebe mit einer Anmeldung je Person weisen direkt und aus Regeln zu; die Aussage trifft, wer die Anmeldung einrichtet | Das Framework prüft die Erklärung nicht |
| B — Immer Mehrnutzerklasse | Keine ungeprüfte Aussage | Weder Regeln noch Prozesse weisen in diesen Zielen Rechte zu |
| C — Nie Mehrnutzerklasse | Keine zusätzlichen Genehmigungen | Wer einen Namen oder eine `entity` mitnutzt, gäbe sich allein Rechte |
| D — Erklärung in der Abbildung des Mandanten mit Freigabe | Ohne Zutun des Betreibers | Zwei Personen eines Mandanten höben die Pflicht auf, ohne die Anmeldung des Ziels zu verantworten |
| E — Das Framework prüft die Anmeldung des Ziels | Belegte statt erklärte Eindeutigkeit | Anmeldeverfahren und Aliasse sind nicht Gegenstand und im Ziel nicht vollständig lesbar |

Zum Wechsel der Objektklasse der Identitäten:

| Option | Pro | Contra |
|---|---|---|
| **A — Vorlegen und Freigeben abweisen, solange Konten oder offene Aufträge bestehen (gewählt)** | Keine Kennung wird in einer anderen Klasse verwendet; unabhängig vom Connector | Ein Wechsel braucht ein weiteres Ziel |
| B — Das `account` führt seine Klasse und zählt für die Genehmigungspflicht weiter | Wechsel am selben Ziel | Der Connector müsste Konten zweier Klassen in einem Ziel behandeln |
| C — Aufträge zu Konten der früheren Klasse enden im Fehlerstatus | Wechsel am selben Ziel | Sperre und Austritt wirkten an diesen Konten nicht |

Zum verschwundenen verwalteten Konto:

| Option | Pro | Contra |
|---|---|---|
| **A — Deaktivieren und Löschen gelten als erreicht; ein neues wird allein nach Bestätigung zugeordnet und löst die Aufzeichnung ab (gewählt)** | Sperre, Austritt und Löschen bleiben nicht stehen; nichts wird selbsttätig übernommen | Ein neues, nicht verwaltetes Konto kann aktiv sein, während der Auftrag erfolgreich ist und die Identität gelöscht wird; ein verschobenes oder verborgenes gilt als verschwunden |
| B — Der Auftrag bleibt im Fehlerstatus, bis jemand eingreift | Kein Erfolg, solange etwas Gleichnamiges aktiv ist | Ohne Weg zum Zuordnen ließe sich die Identität nicht löschen |
| C — Das neue Konto selbsttätig übernehmen | Sperre wirkt sofort | Das Abgleichsmerkmal belegt nicht, dass es derselben Person dient; das Framework deaktivierte ein fremdes Konto |
| D — Löschen der Identität allein mit ausdrücklicher Freigabe | Die Entscheidung ist sichtbar | Ein weiterer Freigabegrund, und Sperre und Austritt blieben stehen |

Zur Begrenzung der technischen Identität im Ziel:

| Option | Pro | Contra |
|---|---|---|
| **A — Je Ziel benennen, was begrenzt ist, und die Identität als Administrator behandeln (gewählt)** | Die Aussage stimmt mit den Zielen überein; der Betreiber schützt, was zu schützen ist | Keine Begrenzung auf die Positivliste; mehr Pflichten beim Betreiber |
| B — Die Begrenzung auf die Positivliste zusagen | Einfache Aussage | In keinem erprobten Ziel erfüllt |
| C — Engere Konfigurationen verlangen, bis die Zusage hält | Kleinerer Schaden bei Missbrauch | Für die meisten Ziele nicht belegt; erprobte Verschärfungen verhindern Aufgaben |
| D — Ziele ohne Begrenzung nicht liefern | Kein ungeschütztes Ziel | Das Lastenheft verlangt die Ziele |

Zum Entzug einer fremd vergebenen Mitgliedschaft:

| Option | Pro | Contra |
|---|---|---|
| **A — Eigene Vergabe entziehen, Rest ohne neue Rechte festschreiben, Auftrag dauerhaft fehlerhaft (gewählt)** | Nie stiller Erfolg; Rechte sinken, soweit möglich; Sperre wirkt | Der Betrieb muss die fremde Vergabe zurücknehmen |
| B — Alles zurückrollen | Kein Teilstand | Auch Sperre und eigene Entzüge unterblieben |
| C — Als erfolgreich melden und nur melden | Kein Stau | Das Recht wirkt weiter, obwohl der Entzug als ausgeführt gilt |
| D — Superuser für den Connector verlangen | Jede Vergabe entziehbar | Die Identität könnte alles im Cluster |

Zur Kennung eines Datenbankkontos:

| Option | Pro | Contra |
|---|---|---|
| **A — OID der Rolle (gewählt)** | Bleibt beim Umbenennen, wechselt beim Neuanlegen | Zwischen Prüfung und Commit bleibt eine Lücke; vergibt ein Neuaufbau der Zieldatenbank neue OIDs, gelten verwaltete Konten als verschwunden, und Sperre und Austritt gelten ohne Schreiben als ausgeführt |
| B — Name und Kennzeichen im Kommentar | Auch nach einem Restore stabil | Der Kommentar ist lesbar und von Inhabern von `ADMIN` überschreibbar; übernommene Konten haben keinen |
| C — Name allein | Nichts Zusätzliches | Ein neu angelegtes Konto gälte als das verwaltete und erhielte seine Rollen |

Zum Anlegen in Vault:

| Option | Pro | Contra |
|---|---|---|
| **A — Vor dem Anlegen lesen (gewählt)** | Vorhandenes wird nicht überschrieben | Rennen zwischen Lesen und Schreiben |
| B — Allein die Fähigkeit `create` vergeben | Das Ziel schützte | Verweigert auch neue Namen |
| C — Nicht anlegen | Kein Überschreiben | Das Lastenheft verlangt das Anlegen |

Zum Abgleich bei AWS IAM Identity Center:

| Option | Pro | Contra |
|---|---|---|
| **A — `UserName` und `DisplayName`, ohne selbsttätige Übernahme (gewählt)** | Beim Anlegen setzbar; kein fremdes Objekt wird übernommen | Vorhandene Gruppen bleiben fremd; Benutzer brauchen die Bestätigung |
| B — `ExternalId` | Eigenes Merkmal für die Provisionierung | Beim Anlegen nicht setzbar |
| C — Wie A mit automatischer Erstübernahme | Vorhandene Gruppen übernehmbar | Ein gleicher Name reichte, ein fremdes Objekt zu übernehmen |
| D — `NickName` als Abgleichsmerkmal | Eigenes Feld | Keine Suche danach; Gruppen haben es nicht |

Zum Aktivieren ohne Passwort:

| Option | Pro | Contra |
|---|---|---|
| **A — Der Connector prüft `pwdLastSet` (gewählt)** | Unabhängig vom Verzeichnis | Auch Konten ohne Zeitpunkt trotz Passwort werden nicht aktiviert |
| B — Der Ablehnung des Verzeichnisses vertrauen | Kein zusätzliches Lesen | Die erprobte Testinstanz aktiviert ein Konto ohne Passwort |
| C — Nie reaktivieren | Keine Prüfung | Das Lastenheft verlangt die Reaktivierung |

## Konsequenzen

- Positiv: Ein Provisionierungsauftrag durchläuft in jeder Familie denselben Ablauf (Vorab-Abgleich, `apply`,
  Verifikation durch Lesen) und dieselben Zustände; die Port-Contract-Fixtures decken alle Connectoren ab
  ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 6).
- Positiv: Kern und IAM-Domänenmodule bleiben frei von Client-Bibliotheken der Ziele (`ARCH-NEG-10`,
  [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)).
- Negativ: Jedes Release braucht die Integrations-E2E aller Ziele mit ihren Testumgebungen; ein fehlgeschlagener Lauf
  eines einzigen Ziels blockiert das ganze Release.
- Negativ: Solange ein Ziel entfernt ist, bewirken Austritt, Sperre und Entzug dort nichts, und ein verworfener Auftrag
  mit unbekanntem Ausgang wird nicht geklärt.
- Negativ: Leere Gruppen sammeln sich in den Zielen, bis der Betreiber sie dort entfernt.
- Negativ: Zuordnungen tragen allein Identitäten
  ([`SPEC-225`](../../../spec/specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund) Nr. 7). Eine
  Gruppe eines Cloud-Ziels erhält Rollen, Policies oder Berechtigungssätze deshalb nur über eine auf sie abgebildete
  Identität. Je Ziel bildet ein Quelltyp auf eine Klasse ab
  ([`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema)), sodass Benutzer und Gruppen
  getrennte Ziele brauchen. Tritt diese Identität aus oder wird sie gesperrt, verlieren alle Mitglieder der Gruppe die
  Rechte aus ihren Zuordnungen.
- Negativ: Wer das Zielobjekt einer Mehrnutzerklasse nutzt, etwa die Mitglieder einer Gruppe, kennt keine Prüfung des
  Frameworks. Jede Rolle mit Rechten dort braucht deshalb eine Genehmigung, und die Freigabe einer Abbildung kann an
  bestehenden direkten Zuweisungen scheitern; zwei Personen, auch mit einer, die das Objekt mitnutzt, geben ihm
  weiterhin Rechte. In Kubernetes- und Vault-Zielen sind alle Klassen Mehrnutzerklassen, sodass ohne Erklärung des
  Betreibers weder Regeln noch Prozesse dort Rechte zuweisen. Ein mehrfach genutztes Konto einer anderen Klasse erfasst
  die Regel nicht, ausgenommen ein Service-Account bei Keycloak
  ([ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md) Nr. 9), und die Mehrnutzerklassen
  eigener Connectoren meldet allein er.
- Negativ: Eine unzutreffende Erklärung zur Eindeutigkeit bemerkt das Framework nicht. Nach ihrer Rücknahme bleiben
  bestehende Zuweisungen wirksam, anders als bei einer Freigabe, die an ihnen scheitert, weil eine Rücknahme nicht
  verhindert werden soll.
- Negativ: Wer die Objektklasse der Identitäten eines Ziels wechseln will, richtet ein weiteres Ziel ein; die Konten
  des bisherigen bleiben dort.
- Negativ: Das Fehlen eines Kontos stellt das Framework allein durch Lesen im Geltungsbereich fest. Ein verschobenes
  oder verborgenes Konto gilt als verschwunden, Zuordnungen außerhalb des Kontos bleiben, und eine erneut vergebene
  Kennung macht das neue Konto ununterscheidbar
  ([`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 2 g)).
- Negativ: Bei eigenen Connectoren weist das Framework keine Abbildung auf Gruppenklassen ab; dass sie keine Gruppe
  löschen, belegen allein sie.
- Negativ: Der Vertrag ist der gemeinsame Nenner. Was nur eine Familie braucht, steht als Deklaration der Familie
  ([`SPEC-138`
  Nr. 5](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation),
  [`SPEC-148`](../../../spec/specification.md#spec-148--jdbc-abbildung-anweisungen-transaktion-und-paginierung)
  Nr. 4); wird es zum Sonderfall im Vertrag, verliert der Vertrag seine Funktion.
- Negativ: Eine Änderung des Vertrags oder der Ursachencode-Menge
  ([`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren), geschlossene
  Menge nach [`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 1)
  betrifft alle Connectoren, ihre Fixtures und Berichte; eine neue Familie braucht neben dem Adapter Szenarien,
  Testinstanz und Bedrohungseinträge.
- Negativ: Verifikation durch Lesen und Abgleich über den gesamten Zielbestand kosten Leseaufrufe je Auftrag; gegen Rate
  Limits der Ziele wirkt die Retry-Policy ([`SPEC-165`](../../../spec/specification.md#3-defaults-und-konstanten),
  [`SPEC-166`](../../../spec/specification.md#3-defaults-und-konstanten)), nicht der Vertrag, und die Seitengröße ist
  ein konfigurierbarer Default ([`SPEC-160`](../../../spec/specification.md#3-defaults-und-konstanten),
  [`SPEC-140`](../../../spec/specification.md#spec-140--paginierung-des-zielbestands)).
- Negativ: Eine Emulation statt einer Testinstanz belegt das Verhalten der Emulation, nicht das des Anbieters; der
  Bericht weist `INSTANCE` oder `EMULATION` aus
  ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4), und
  welche Ziele eine Instanz erhalten, steht in
  [`SPEC-205`](../../../spec/specification.md#spec-205--testumgebungen-der-cloud--und-infrastruktur-ziele).
- Negativ: Die manuelle Entscheidung über quarantänierte Aufträge ist ein Command mit eigener Berechtigung; ohne
  Berechtigung bleibt ein Auftrag in `QUARANTINED`
  ([`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen)
  Nr. 3, `SEC-18`), und der Betrieb braucht Verantwortliche für diese Entscheidung.
- Negativ: Der Nachweis zu Active Directory gilt für die Testinstanz eines AD-kompatiblen Domänencontrollers und belegt
  nicht das Verhalten eines Microsoft Active Directory
  ([`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e)).
- Negativ: Unter der Pflichtkonfiguration bei Vault verwaltet das Framework allein Gruppen mit dem Namenspräfix, und an
  einer Entity oder Gruppe mit einer Policy außerhalb der Positivliste scheitert jede Änderung ihrer Policies, auch der
  Entzug beim Austritt; die übrigen Entzüge laufen.
- Negativ: Weil Entzüge vor den übrigen Änderungen festgeschrieben werden, kann ein Konto zwischen beiden weniger Rechte
  tragen als vorher und nachher, und ein Auftrag kann teilweise wirken.
- Negativ: Änderungen an einem viel genutzten Zielobjekt, etwa einer großen Gruppe, laufen nacheinander und begrenzen
  den Durchsatz an ihm.
- Negativ: Wer ein fest gesperrtes Feld aus Stammdaten pflegen will, braucht einen eigenen Connector; ein
  freigeschaltetes Feld kann Rechte außerhalb der Positivliste geben, dafür stehen die Freigebenden ein.
- Negativ: Solange ein Entzug dauerhaft abgewiesen ist, vergibt der Auftrag keine neuen Rechte.
- Negativ: Ohne Festlegung der Basen in der Betreiberbindung wirken die Verweisfunktionen nicht, und ohne erreichbare
  Schlüsselverwaltung entfernen sie nichts.
- Negativ: Ein einschränkendes Feld bleibt auch dann unverändert, wenn die verlangte Änderung allein verschärft, solange
  ein anderer Teil des Auftrags abgewiesen ist.
- Negativ: Ein Feld weiterer Schemata, das Zustand, Anmeldung oder Rechte steuert und nicht festgelegt ist, erkennt das
  System nicht.
- Negativ: Ein Suchwert findet sich allein über die Schreibweise des Aufrufs.
- Negativ: Eine fremd vergebene Mitgliedschaft hält den Auftrag, bis der Betrieb sie zurücknimmt.
- Negativ: Bei AWS IAM Identity Center ist keine automatische Erstübernahme möglich, und eine vorhandene Gruppe lässt
  sich nicht übernehmen.
- Negativ: Ein Active-Directory-Konto ohne Zeitpunkt des letzten Setzens eines Passworts bleibt deaktiviert.
- Folgepflicht: Produkte, Versionen, Authentisierung zum Ziel, Abgleichsmerkmal je Ziel und Testumgebung sind je
  Connector vor Aktivierung seines Gates festzulegen
  ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien)).

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Ändert ein anderer als das System eine Liste zwischen Lesen und Zurückschreiben, geht sein Eintrag verloren, und ein von ihm entfernter, etwa ein bei einem Vorfall entferntes Mitglied, kehrt zurück | `ARC-053`, `ARC-051` | Auf den erprobten Wegen bietet Vault kein bedingtes Schreiben; wo ein Ziel eines bietet (ETag), verwendet der Connector es; die Betreiberanleitung nennt die Folge | ein Ziel ein bedingtes Schreiben bietet oder ein entfernter Eintrag so zurückkehrt (Messgröße: ein Fall) |
| Ein Aufruf mit unbekanntem Ausgang wirkt erst nach dem folgenden Auftrag am selben Objekt und nimmt dessen Änderung zurück | `ARC-049` | Ein verspäteter Aufruf lässt sich ohne bedingtes Schreiben nicht abweisen; die Prüfung auf Abweichungen erfasst die Zuordnungen verwalteter Objekte | eine so zurückgekehrte Zuordnung auftritt (Messgröße: ein Fall) |
| Der Betreiber verletzt eine Voraussetzung bei Vault oder LDAP: Die technische Identität gibt sich über eine Gruppe mit dem Präfix oder über `metadata` Rechte außerhalb der Positivliste, oder ein neuer Eintrag erbt über einen stehen gebliebenen Verweis nach DN oder Namen Gruppenrechte (`THR-020`) | `ARC-053`, `ARC-052` | Eine Form ohne diese Voraussetzungen ist nicht erprobt; die Betreiberanleitung nennt sie je Ziel; die Identität gilt als Administrator ihres Bereichs | eine Form belegt ist, die eine Voraussetzung entbehrlich macht, oder eine Verletzung auftritt (Messgröße: ein Fall) |
| Die Verweisfunktionen finden Verweise außerhalb der genannten Basen und Attribute, in anderen Datenbanken und außerhalb des Verzeichnisses nicht, und ein während des Entfernens neu angelegtes Konto desselben Namens bleibt unerkannt; bei überschneidenden Festlegungen wirken sie auf Verweise eines anderen Mandanten (`THR-060`) | `ARC-112` | Das Entfernen geschieht allein auf ausdrücklichen Aufruf, zeigt Träger des Namens vorher und ist auditiert; die Pflicht bleibt beim Betreiber. Die Grenze „gemeinsame LDAP-Gruppe zweier Mandanten: ein Principal von A entfernt `memberUid`-Verweise, die B gehören“ ist **akzeptiert** (Rahmen [`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)): Nr. 29 legt die Basen je Bindung des Betreibers fest, der gemeinsame Gruppen bewusst nennt (Option A der Grenze der Verweisfunktionen); ein Name nach `memberUid` trägt keinen Mandanten, und die Erkennung überschneidender Festlegungen bräuchte den Vergleich der Bindungen über Mandanten, den das System heute nicht führt und für den es keinen belegten Bedarf gibt | ein Betreiber nutzt ein Verzeichnis für mehrere Mandanten, oder die Erkennung überschneidender Festlegungen wird billig; die Minderung ist die Erkennung überschneidender Festlegungen der Basen verschiedener Mandanten; ein falscher Verweis wird entfernt (Messgröße: ein Fall) |
| Das System prüft die Rechtebegrenzung im Ziel nicht: Setzt der Betreiber die Pflichtkonfiguration nicht oder unvollständig um, trägt die technische Identität mehr Rechte, als die Konfiguration gäbe, die ein kompromittierter oder fehlerhafter Connector nutzen kann (`THR-020`, `THR-037`) | `ARC-049` | Das System ändert die Konfiguration nicht, und die Software prüft die Positivliste vor jedem Aufruf. Für Keycloak, Kubernetes, OpenLDAP, Active Directory (an der Testinstanz), PostgreSQL und SCIM (soweit das Ziel Berechtigungen kennt) versucht ein Pflichtfall Operationen unmittelbar am Ziel (`SPEC-212`); für die übrigen Ziele gibt es keinen | eine nicht umgesetzte Konfiguration zu einer Zuordnung außerhalb der Positivliste führt (Messgröße: ein Fall) oder eine Anforderung verlangt, dass das System die Konfiguration im Ziel prüft |
| Auch vollständig umgesetzt begrenzt die Pflichtkonfiguration die technische Identität nicht auf die Zuordnungen der Positivliste: Sie kann je Ziel, was `SPEC-212` als nicht begrenzt nennt, etwa sich selbst benannte Rechte geben, fremde Zuordnungen entfernen und Konten anlegen, mit deren Kennwort sich jemand anmeldet; für AWS, Google, Azure, Microsoft Active Directory, OpenBao und Vault Enterprise ist keine Begrenzung belegt (`THR-020`, `THR-037`) | `ARC-049` | Die Software prüft die Positivliste vor jedem Aufruf; die Identität gilt als Administrator ihres Bereichs und ist so zu schützen; was nicht begrenzt ist, steht je Ziel in `SPEC-212` und in der Betreiberanleitung; die Pflichtfälle halten es je Release fest | eine Konfiguration belegt ist, die eine dieser Möglichkeiten nimmt, ohne eine Aufgabe zu verhindern, eine Testumgebung für ein Ziel ohne Beleg bereitsteht oder die Zugangsdaten bzw. der Connector missbraucht werden (Messgröße: ein Fall) |
| Bei einem eigenen Connector erzwingt das Framework den Vergleich der Gegenstellen mit der Bindung des Betreibers nicht (`THR-045`) | `ARC-049` | Den Vergleich belegt der Vertragsfall des Testkits; einen eigenen Connector bindet die Anwendung selbst ein | das Framework die Verbindungen eigener Connectoren selbst aufbauen kann oder ein Connector die Bindung umgeht (Messgröße: ein Fall) |
| Legt ein anderer zwischen dem Lesen und dem Anlegen eine gleichnamige Entity oder Gruppe in Vault an, überschreibt Vault sie ohne Fehler, und das System führt sie als angelegt | `ARC-053` | Auf den erprobten Wegen verhindert Vault das nicht, und die Fähigkeit `create` allein weist auch neue Namen ab; das Fenster ist ein Aufruf. Das Überschreiben ist über die allgemeinen Pfade erprobt, über den Namenspfad der Pflichtkonfiguration nicht | Vault ein bedingtes Anlegen bietet oder ein Objekt so überschrieben wird (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeug: [ADR-0069](./0069-a-check-allein-als-architektur-pruefer.md)) | Weder der generische Kern noch ein IAM-Domänenmodul importiert eine Client-Bibliothek eines Provisionierungsziels; `ARCH-NEG-10` schlägt an ([`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien), [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | `make architecture-check` |
| Port-Contract-Tests mit gemeinsamen Fixtures | Jeder Connector besteht die Fixtures einschließlich der Fehlerfälle nach [`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren) ([`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) Nr. 6, [`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)) | `make contract-test` |
| Integrations-E2E Active Directory | Pflichtinhalt aus [`LH-QA-36`](../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e): Anlegen deaktiviert ohne Passwort, erstes Aktivieren im Verzeichnis ohne Drift, abgelehnte Reaktivierung im dauerhaften Fehler, Verbindung ohne Transportabsicherung nicht aufgebaut, Drift, Fremdbestand, Entzug, Rechtegrenze, Quarantäne; in beiden Kompositionen des Nachweises | `make ad-e2e-embedded`, `make ad-e2e-distributed` |
| Port-Contract-Fixtures | `TGT-CT` je Connector, darunter `TGT-CT-11`: ein neu angelegtes Konto erscheint nicht unter der Kennung des gelöschten ([`SPEC-450`](../../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 10) | `make contract-test` |
| Integrations-E2E Ziele | Grenzen im Ziel mit Gegenprobe (`CLOUD-E2E-014`, `LDAP-E2E-010`, `AD-E2E-013`, `JDBC-E2E-013`, `SCIM-E2E-009`); Datenbankkonten (`JDBC-E2E-014` bis `JDBC-E2E-016`), Aktivieren ohne Passwort (`AD-E2E-008`), Vault und Identity Center (`CLOUD-E2E-017`, `CLOUD-E2E-018`) | `make cloud-e2e-embedded`, `make jdbc-e2e-embedded`, `make ldap-e2e-embedded`, `make ad-e2e-embedded`, `make scim-e2e-embedded` |
| Integrations-E2E Kubernetes RBAC und Vault | `CLOUD-E2E-016`: Erklärung zur Eindeutigkeit allein für `User` und `entity`, Rücknahme, Audit, `system:`-Namen ([`SPEC-153`](../../../spec/specification.md#spec-153--cloud--und-infrastruktur-integrations-e2e-szenarien)) | `make cloud-e2e-embedded`, `make cloud-e2e-distributed` |
| Port-Contract-Fixtures und Integrations-E2E | Entzüge laufen neben einer scheiternden Änderung (`TGT-CT-12`, `PROV-E2E-019`); Änderungen an gemeinsamen Zielobjekten nacheinander (`TGT-CT-13`, `PROV-E2E-020`); gesperrte Felder abgewiesen und Freischaltungen wirksam (`TGT-CT-08`, `PROV-E2E-021`); Verweise finden und entfernen (`REF-CT`, `LDAP-E2E-013` bis `LDAP-E2E-015`, `SEC-83`); Entzug samt Wertrücknahme neben verweigerter Rückführung (`POL-E2E-034`); Verweise bei LDAP (`LDAP-E2E-012`); Präfix und eigene Entity bei Vault (`CLOUD-E2E-019`) | `make contract-test`, `make ldap-e2e-embedded`, `make cloud-e2e-embedded` |
| Integrations-E2E je Familie | Alle Szenarien der Zielfamilien ([`SPEC-151`](../../../spec/specification.md#spec-151--scim-integrations-e2e-szenarien) bis [`SPEC-154`](../../../spec/specification.md#spec-154--jdbc-integrations-e2e-szenarien)) sowie alle familienübergreifenden Fälle `PROV-E2E` mit den Orakeln aus [`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 5 und 6, in beiden Kompositionen des Nachweises; für SAP SuccessFactors die Fälle `SF-E2E` ([`SPEC-508`](../../../spec/specification.md#spec-508--sap-successfactors-testumgebung-pflichtfälle-und-gates)), die [ADR-0066](0066-sap-successfactors-quelle-und-ziel.md) in ihrer Fitness Function trägt | `make scim-e2e-embedded`, `make scim-e2e-distributed`, `make ldap-e2e-embedded`, `make ldap-e2e-distributed`, `make cloud-e2e-embedded`, `make cloud-e2e-distributed`, `make jdbc-e2e-embedded`, `make jdbc-e2e-distributed`, `make successfactors-e2e-embedded`, `make successfactors-e2e-distributed` |
| Berichtsprüfung | Berichte tragen `connectorFamily`, `target`, `targetVersion`, `targetImageDigest` und `testEnvironment`; kein Pflichtfall fehlt oder wurde übersprungen ([`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 4) | `make connector-e2e-report` |
| Security-Negativtests | Je Connector die Fälle zu den Bedrohungen der Zielfamilien, darunter Zugangsdaten-Leck, Rechte-Eskalation, Injection, unverschlüsselte Verbindung, nicht berechtigte manuelle Entscheidung ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel), [`SPEC-156`](../../../spec/specification.md#spec-156--bedrohungsregister-der-provisionierungsziele)) | `make security-negative-test` |

Exit-Codes und Ergebnisstatus der Targets legen
[`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien) Nr. 1 und
[`SPEC-121`](../../../spec/specification.md#spec-121--geschlossene-mengen-und-ergebnisstatus) Nr. 2 und 4 fest.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- ein Pflichtfall der Integrations-E2E einer Familie
  ([`SPEC-151`](../../../spec/specification.md#spec-151--scim-integrations-e2e-szenarien) bis
  [`SPEC-154`](../../../spec/specification.md#spec-154--jdbc-integrations-e2e-szenarien),
  [`SPEC-508`](../../../spec/specification.md#spec-508--sap-successfactors-testumgebung-pflichtfälle-und-gates), alle
  familienübergreifenden Fälle `PROV-E2E`,
  [`SPEC-155`](../../../spec/specification.md#spec-155--harness-gates-und-nachweise-der-zielfamilien)
  Nr. 6) nur mit einer Abweichung vom gemeinsamen Ablauf bestehbar ist, die weder
  [`SPEC-137`](../../../spec/specification.md#spec-137--gemeinsamer-connector-vertrag) noch eine Deklaration der Familie
  trägt (Messgröße: ein solcher Fall genügt);
- Rollen oder Policies an Gruppen eines Ziels ohne eine dafür angelegte Identität verlangt werden oder ein weiteres Ziel
  Gruppen Rechte gibt, für das die Abbildung heute abgewiesen wird;
- jemand allein Rechte an etwas erlangt, das mehrere nutzen, dessen Klasse nicht als Mehrnutzerklasse gilt, oder die
  Genehmigungen für Kubernetes- bzw. Vault-Ziele deren Betrieb verhindern (Messgröße: ein Fall);
- sich eine Erklärung zur Eindeutigkeit als unzutreffend erweist oder nach ihrer Rücknahme bestehende Zuweisungen
  Rechte an Mitnutzende geben (Messgröße: ein Fall);
- ein Connector einen Fehlerfall nur mit einem Ursachencode außerhalb der geschlossenen Menge aus
  [`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren) klassifizieren
  kann;
- `make connector-e2e-report` bei ordnungsgemäß ausgeführtem Lauf `VERIFICATION_MISMATCH` meldet, weil ein Ziel
  Änderungen länger verzögert sichtbar macht, als die Retry-Policy abdeckt
  ([`SPEC-138`
  Nr. 5](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation));
- ein Konto als verschwunden galt, das im Ziel aktiv fortbestand (Messgröße: ein Fall);
- ein Entzug als verifiziert gilt, obwohl die Zuordnung besteht, ein Auftrag ein anderes als das verwaltete
  Datenbankkonto trifft oder ein Konto ohne Passwort aktiviert wird (Messgröße: ein Fall);
- AWS beim Anlegen ein Merkmal annimmt, das nur die Provisionierung setzt, oder ein Konto trotz Passwort wegen
  fehlenden Zeitpunkts nicht reaktiviert werden kann (Messgröße: ein Fall);
- das Lastenheft den Connector-Umfang ([`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung)) um ein Ziel
  erweitert, dessen Protokoll weder einen stabilen Abgleich über ein Merkmal noch das Lesen des gesamten Zielbestands
  erlaubt ([`SPEC-138`
  Nr. 2](../../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation),
  [`SPEC-140`](../../../spec/specification.md#spec-140--paginierung-des-zielbestands));
- zu den Entscheidungen Nr. 8, 9, 11, 12, 22, 27, 28, 30 und 31 (Messgröße je Fall: ein Fall):
  - Nr. 8: jemand ohne `provisioning.order.read` bzw. `provisioning.order.decide` liest oder entscheidet einen Auftrag,
    oder die Sicht nennt Zielvorgabe, Kennungen im Ziel, Personen oder Attributwerte;
  - Nr. 9: ein Ziel verschwindet ohne ausdrückliche Entfernung über die Bindungen, ein Auftrag bleibt nach dem Entfernen
    stehen oder das Framework ruft ein entferntes Ziel auf;
  - Nr. 11: die Kennung eines Kontos wird in einer anderen Objektklasse verwendet als in der seiner Anlage;
  - Nr. 12: ein Name mit `system:` wird bei Kubernetes als Benutzer oder Gruppe zugeordnet;
  - Nr. 22: ein nicht festgelegtes Feld gibt Zustand, Anmeldung oder Rechte eines Kontos, oder ein Auftraggeber
    verlangt, dass ein fest gesperrtes Feld freischaltbar ist;
  - Nr. 27: Verweise werden unter der Anmeldung des Connectors entfernt statt unter der eigenen, oder ohne Berechtigung
    und Audit des Frameworks;
  - Nr. 28: ein Auftrag vergibt eine neue Zuordnung, während ein Entzug aussteht oder dauerhaft abgewiesen ist, oder
    ein Auftraggeber verlangt, dass erwünschte Zuordnungen einem dauerhaft abgewiesenen Entzug folgen;
  - Nr. 30: ein Ereignis eines Entfernens trägt einen Namen oder Distinguished Name im Klartext, oder ein Entfernen
    geschieht ohne Schlüssel;
  - Nr. 31, an einem Ziel, dessen Connector Werte entfernt (SAP SuccessFactors entfernt nach
    [`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung) keinen Wert und zählt hier nicht): ein
    zurückgenommener Wert trägt im Ziel weiter eine Anmeldung oder ein Recht, ein als einschränkend ausgenommenes Feld
    erweitert beim Entfernen Rechte, oder ein Pflichtattribut lässt sich nicht ändern;
- ein Betreiber ein Verzeichnis für mehrere Mandanten nutzt, oder die Erkennung überschneidender Festlegungen der
  Basen billig wird (Grenze „gemeinsame LDAP-Gruppe zweier Mandanten“; Folge ist die Minderung durch Erkennung
  überschneidender Festlegungen);
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Belege

[`belege/0016/`](belege/0016/README.md): Der Service-Account eines Keycloak-Clients fehlt in der ungefilterten
Benutzerliste, die exakte Suche findet ihn, nach seinem Löschen scheitert der Tokenabruf des Clients, und
Verwaltungsrollen aus einer Gruppe nennt allein die Abfrage der effektiven Rollen. Darauf stützen sich die Konten von
Programmen am Port (Entscheidung 10). Was die Proben nicht zeigen, steht in ihrem `README.md`.

[`belege/0018/`](belege/0018/README.md): Eine Bindung an einen Kubernetes-Benutzernamen gelingt, ohne dass ein
Benutzer angelegt ist, und verschiedene Anmeldedaten handeln unter einem Benutzernamen; unter einer Vault-`entity`
handeln auch Anmeldungen verschiedener Namen. Darauf
stützt sich, dass Kubernetes `User` und Vault `entity` Mehrnutzerklassen sind. Ob sie in einer bestimmten Installation
mehrere nutzen, bestimmt deren Einrichtung; darauf stützt sich die Erklärung des Betreibers. Dort liegen außerdem die
Proben mit eingeschränkter Identität zu Kubernetes, Vault, PostgreSQL, OpenLDAP, Samba AD DC und SCIM: was die
Identität kann und nicht kann, Kennungen nach Neuanlage, fremd vergebene Mitgliedschaften, gekürzte Namen, das
Überschreiben beim Anlegen in Vault und das Aktivieren ohne Kennwort. Darauf stützen sich Entscheidung 5, 12 und 14
bis 16 und 19. `vault-varianten-2.2.2/` zeigt die Formen der Pflichtkonfiguration bei Vault, das `deny` auf die eigene
Entity (an den Formen P und T), Rechte über Gruppen und über `metadata` bei verletzter Voraussetzung und das
Zurückschreiben einer veralteten Liste; darauf stützen sich Entscheidung 21 und 23. `ldap-rechte-2.6.16/` (C1, C2, E2)
zeigt, dass ohne `refint` Verweise stehen bleiben, dass `refint` sie beim Umbenennen und Löschen nachzieht und den
einzigen Wert einer Gruppe stehen lässt. `ldap-refint-2.6.16/` zeigt, dass mit `olcRefintNothing` dort der Platzhalter
steht, auch bei sofortiger Neuanlage und ohne Eintrag am Platzhalter-DN, dass Umbenennen und Verschieben den Verweis
nachziehen, dass das Dienstkonto den Platzhalter-DN auf den erprobten Wegen nicht besetzen konnte und dass `memberUid`
in jedem Fall stehen bleibt; darauf stützen sich Entscheidung 24 und 26. Nicht gemessen sind eine zweite Datenbank und
das Anlegen an einem fehlenden Platzhalter-DN durch das Dienstkonto. Was die Proben sonst nicht zeigen, steht in ihrem
`README.md`.

[`belege/0024/`](belege/0024/README.md): Die Dokumentation des Identity Store führt bei `CreateUser` und `CreateGroup`
kein `ExternalIds` und für die Suche nach eindeutigem Attribut `userName` und `emails.value`. Darauf stützt sich
Entscheidung 17.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-21 | Proposed | — |
| 2026-11-30 | Nachträge Nr. 20 bis 31: Entzüge unabhängig vom Rest, Sperre je Zielobjekt, gesperrte Felder, Vault-Präfix, Verweise bei LDAP (Verzeichnis, Namen, Basen, Audit), eigene Anmeldung und eigener Port, neue Rechte erst nach Entzügen, Rücknahme eines Werts als Entzug | — |
| 2026-12-01 | Ort des Ports: Port-Modul `open-iam-api` | [ADR-0067](0067-port-module-und-domain-modelle.md) |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Nr. 27 auf Deklaration in `open-iam-api` und Umsetzung in `open-iam-provisioning`; SAP SuccessFactors als Ziel in Kontext und Familienzählung; Werkzeugverweis auf [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md); Sammeltrigger zu Nr. 8, 9, 11, 12, 22, 27, 28, 30 und 31; Geschichte der Nachträge | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Trigger zu Nr. 31 nimmt SAP SuccessFactors aus, dessen Connector keinen Wert entfernt; SAP SuccessFactors in Nr. 2, in der Fitness Function der Integrations-E2E und im ersten Trigger; Nr. 27 nennt den Driving Port `TargetReferencePort` und den Driven Port `TargetReferences`; Hinweis, welche Nummern [ADR-0066](0066-sap-successfactors-quelle-und-ziel.md) berührt (hier Nr. 1 und 31, in [ADR-0026](0026-lebenszyklus-der-identitaet.md) Nr. 2, 4 und 8) | Review-Report [`2026-12-02-adr-paket-iam.md`](../../reviews/2026-12-02-adr-paket-iam.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Nachzug, weiter Proposed: Grenze „gemeinsame LDAP-Gruppe zweier Mandanten“ als akzeptiert mit Warum und Trigger; zwei Anforderungen mehr in `Bezug:` | [`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
