# ADR-0040: Governance: Rollenkatalog, Zugriffsanfragen, Funktionstrennung und Rezertifizierung

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
[`LH-FA-40`](../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod),
[`LH-FA-41`](../../../spec/lastenheft.md#lh-fa-41--befristete-zuweisungen),
[`LH-FA-42`](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[`LH-FA-43`](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
[`LH-QA-37`](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
[`LH-QA-08`](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[`LH-FA-25`](../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[`LH-FA-24`](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[`LH-FA-32`](../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-47`](../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte),
[`LH-FA-49`](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
[`LH-FA-50`](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0006](0006-transaktionale-outbox.md), [ADR-0008](0008-generischer-framework-kern.md),
[ADR-0009](0009-zentraler-business-logic-catalog.md), [ADR-0021](0021-workflow-engine.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0026](0026-lebenszyklus-der-identitaet.md), [ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0044](0044-vertrag-des-policy-ports.md),
[ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0046](0046-urheber-und-prozessbefehle.md),
[ADR-0047](0047-zielaenderungen-mit-zweiter-person.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md),
[ADR-0050](0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
[ADR-0053](0053-genehmigungsstufen-und-vertretung.md),
[ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)

**Schärft:** [`ARC-006`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-073`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-019`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-025`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-026`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-075`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-076`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-077`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-078`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-079`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-080`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-081`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-091`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-093`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-096`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-109`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-111`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis),
[`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
[`SPEC-092`](../../../spec/specification.md#spec-092--providerneutraler-securitycontext),
[`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen),
[`SPEC-100`](../../../spec/specification.md#spec-100--iam-modulgrenzen),
[`SPEC-110`](../../../spec/specification.md#spec-110--iam-artefaktmatrix),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-185`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-336`](../../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel),
[`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person),
[`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber),
[`SPEC-364`](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben),
[`SPEC-383`](../../../spec/specification.md#spec-383--aktionen),
[`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben),
[`SPEC-225`](../../../spec/specification.md#spec-225--sollzustand-je-zielkonto-aus-zustand-und-grund),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung),
[`SPEC-308`](../../../spec/specification.md#spec-308--rollenkatalog-und-freigabe-der-rollenänderung),
[`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke),
[`SPEC-310`](../../../spec/specification.md#spec-310--zugriffsanfragen-und-genehmigung),
[`SPEC-311`](../../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen),
[`SPEC-312`](../../../spec/specification.md#spec-312--rezertifizierung),
[`SPEC-313`](../../../spec/specification.md#spec-313--berechtigungsberichte),
[`SPEC-314`](../../../spec/specification.md#spec-314--governance-ports-berechtigungen-audit-ereignisse-und-datenschutz),
[`SPEC-315`](../../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung),
[`SPEC-316`](../../../spec/specification.md#spec-316--persistenzschema-der-governance),
[`SPEC-317`](../../../spec/specification.md#spec-317--governance-e2e-szenarien-und-gates),
[`SPEC-318`](../../../spec/specification.md#spec-318--fehlercodes-der-governance),
[`SPEC-323`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-324`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-325`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-326`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-327`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-328`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-329`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-330`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-331`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-332`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-333`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-334`](../../../spec/specification.md#5-metriken-und-tracing-felder),
[`SPEC-412`](../../../spec/specification.md#spec-412--vertretung-beim-genehmigen-und-rezertifizieren),
[`SPEC-413`](../../../spec/specification.md#spec-413--auswahl-der-beantragbaren-rollen),
[`SPEC-423`](../../../spec/specification.md#spec-423--zugriffsangebote-definition-und-freigabe),
[`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung),
[`SPEC-425`](../../../spec/specification.md#spec-425--zugriffsanfragen-auf-einzelne-objekte),
[`SPEC-433`](../../../spec/specification.md#3-defaults-und-konstanten)

## Kontext

Die Anforderungen [`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bis
[`LH-FA-43`](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) und
[`LH-FA-52`](../../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte) machen die Governance
je Mandant zum Teil des Frameworks: Rollenkatalog, Zugriffsanfragen mit Genehmigung, Funktionstrennung, befristete
Zuweisungen, Rezertifizierung und Berichte. Sie legen Invarianten fest, die an jedem Weg gelten, auf dem eine Zuweisung
entsteht: Eine genehmigungspflichtige Rolle wird nie direkt zugewiesen, auch nicht aus dem Regelkatalog, und
genehmigungspflichtig ist auch jede Rolle mit Rechten in einem Ziel, dessen Abbildung Identitäten auf eine
Mehrnutzerklasse legt ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md)), und für eine Identität mit
Service-Account jede Rolle mit Rechten dort
([ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md)); niemand weist einer Identität der
eigenen Person direkt eine Rolle zu; unverträgliche Rollen entstehen auch durch gleichzeitige Zuweisungen nicht ohne
Ausnahme; eine Höchstdauer gilt immer. Eine Genehmigung braucht eine zweite Person (Vier-Augen-Regel), und das gilt
auch für Änderungen
der Rollendefinition: Wer eine Rolle ändert, gibt die Änderung nicht selbst frei, niemand gibt eine Änderung an der
eigenen Rolle frei, und niemand benennt sich selbst. Verglichen werden Identitäten und Personen, nicht Principals allein
([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)). Beim Handeln und Lesen gilt
Deny-by-default: Eine Verantwortung, eine Benennung, ein Vorgesetztenverhältnis oder eine Systemrolle allein genügt
nicht; eine Regel des Berechtigungsmodells, die ausdrücklich daraus ableitet, ist eine Erlaubnis. Ausgenommen ist allein
die eigene Anfrage. Eine genehmigte Anfrage, die nicht mehr ausführbar ist (etwa neue Funktionstrennungsregel, geänderte
Rolle), endet im Zustand „gescheitert“ ohne Teilwirkung; tritt der Begünstigte aus oder wird er gelöscht, endet jede
offene Anfrage zu ihm so. Zeitgesteuerte Übergänge laufen ohne Kubernetes, Broker und Scheduler-Dienst, idempotent und
nachholend ([ADR-0026](0026-lebenszyklus-der-identitaet.md) setzt dafür das Muster). Welche Identität ein Principal ist,
bestimmt allein die Zuordnung des Frameworks
([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)); über Zugriffe entscheidet die Policy
([ADR-0043](0043-eigene-autorisierung-mit-ausgelieferter-policy.md)). Genehmigungsstufen und Vertretung entscheidet
[ADR-0053](0053-genehmigungsstufen-und-vertretung.md), Zugriffe auf einzelne Objekte und den Bestellkatalog
[ADR-0054](0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md).

Entscheidungsdruck: Liegt eine der Invarianten nur in einem der Wege (Anfrage, direkte Zuweisung, Regelkatalog,
Verlängerung, Rezertifizierung), umgeht sie ein anderer. Liegt sie in einer kundenänderbaren Prozessdefinition oder
Policy, kann eine Fehlkonfiguration sie abschalten. Ein späterer Wechsel des Schreibwegs beträfe Daten und Audit.

## Entscheidung

Wir wählen **die Governance als Use Cases der IAM-Module mit einem einzigen Schreibweg für Zuweisungen: Die
Zuweisungsschranke in `open-iam-access` prüft jede Zuweisung in der Transaktion des Schreibens; Anfragen, Ausnahmen,
Kampagnen und Berichte liegen in `open-iam-governance` mit eigenen Zustandsdatensätzen und idempotenter
Zeitsteuerung**.

1. **Zwei Module, eine Richtung.** `open-iam-access` führt den Rollenkatalog
   ([`ARC-075`](../../../spec/architecture.md#1-komponenten-übersicht)) und die Zuweisungen mit Beginn, Ende, Herkunft
   und Ausnahmen ([`ARC-076`](../../../spec/architecture.md#1-komponenten-übersicht)) sowie die Zugriffsangebote und
   Zugriffe; `open-iam-governance` führt Zugriffsanfragen, Vertretungen, Bestellkatalog, Ausnahmegenehmigung,
   Rezertifizierung und Berichte ([`ARC-077`](../../../spec/architecture.md#1-komponenten-übersicht) bis
   [`ARC-080`](../../../spec/architecture.md#1-komponenten-übersicht)). `open-iam-governance` hängt von
   `open-iam-access` ab, nie umgekehrt. Die Schranke gilt deshalb auch in einer Anwendung, die die Governance nicht
   einbindet.
2. **Ein Schreibweg.** Anfrage, direkte Zuweisung, Zuweisung aus einem Prozess des Regelkatalogs, Verlängerung und
   Rezertifizierung gehen durch die Zuweisungsschranke. Sie prüft Genehmigungskennzeichen (Default gesetzt),
   Höchstdauer, Zustand und Art der Identität und die Funktionstrennung je Person mit gültigen Ausnahmen in der
   Transaktion des Schreibens; sie weist die direkte Zuweisung an die eigene Person und eine Zuweisung an auslösende
   Personen einer Verarbeitung ab ([ADR-0046](0046-urheber-und-prozessbefehle.md)). Änderungen an den Identitäten einer
   Person werden dabei gegeneinander serialisiert
   ([`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 3 a)). Zustand, Audit,
   Outbox und Aufträge entstehen in einer Transaktion ([ADR-0006](0006-transaktionale-outbox.md)). Diese Prüfungen
   gelten bei jeder Umsetzung der Policy.
3. **Rollenänderungen mit Freigabe.** Jede Änderung der Rollendefinition, vom Anlegen bis zum Löschen, ist bis zur
   Freigabe ein offener Vorschlag: Es gilt die bisherige Definition, und eine neue Rolle ist weder beantragbar noch
   zuweisbar. Je Rolle ist höchstens ein Vorschlag offen, und freigegeben wird genau sein Inhalt, von einer anderen
   Person, zu deren Identitäten keine die Rolle trägt (nicht beendete Zuweisung) oder als Begünstigte einer offenen
   Anfrage verlangt; der Ändernde kann zurückziehen, ein zur Freigabe Berechtigter ablehnen. Auch die Änderung, wer
   genehmigen darf, braucht damit eine zweite Person, und das Anlegen einer Rolle drei, weil niemand sich selbst als
   verantwortlich benennt. Ob eine Rollenänderung den Handelnden begünstigt, prüft
   [ADR-0045](0045-aenderungen-zu-eigenen-gunsten.md). Rollen und Zuweisungen sind über die allgemeine Objekt- und
   Relationsverwaltung nicht schreibbar, nur über die Use Cases dieses Moduls. Eine offene Änderung wird nicht
   freigegeben, solange die vorlegende Person gesperrt, ausgetreten, gelöscht oder mit fälligem Austritt ist; das gilt
   für Rollen, Zugriffsangebote, Zielabbildungen und Quellenkonfigurationen gleich
   ([`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person) Nr. 12).
4. **Funktionstrennung im Katalog.** Die Regeln sind Teil des Regelkatalogs und werden wie Regelpakete versioniert,
   geprüft und freigegeben ([ADR-0009](0009-zentraler-business-logic-catalog.md),
   [ADR-0050](0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
   [`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis)). Der Konflikt wird je Person
   bestimmt, über ihre Identität und die verantworteten Dienstidentitäten, und geprüft beim Antrag, bei der Genehmigung,
   bei der Ausführung, bei der direkten Zuweisung, bei der Rezertifizierung und beim Benennen einer Verantwortlichen
   ([`SPEC-311`](../../../spec/specification.md#spec-311--funktionstrennung-und-ausnahmen)). Ausnahmen sind Daten der
   Zuweisungen, enden höchstens 90 Tage nach ihrer Genehmigung, werden vom Security Officer genehmigt, nicht vom
   Begünstigten, und wer die Ausnahme genehmigt, genehmigt weder die zugehörige Anfrage, in beiden Reihenfolgen, noch
   weist er die dadurch zulässige Rolle direkt zu oder benennt dafür. Die Genehmigung wird an jeder Identität der
   Person erlaubt verlangt, und die Ausnahme deckt allein diese Identitäten, keine später hinzukommende. Eine neue Regel
   und der Ablauf einer Ausnahme melden Konflikte und entziehen nichts. Abgeleitete Rechte aus Beziehungen oder
   Bedingungen eines Berechtigungsmodells sind nicht erfasst.
5. **Anfragezustände als Datensatz.** Sieben Zustände: beantragt, genehmigt, abgelehnt, zurückgezogen, verfallen,
   ausgeführt, gescheitert. Wer genehmigt, bestimmen die Genehmigungsstufen der Rolle: Verantwortliche, benannte
   Genehmigende oder die Vorgesetzte des Begünstigten
   ([ADR-0049](0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md)), auch in Vertretung
   ([ADR-0053](0053-genehmigungsstufen-und-vertretung.md)). Genehmigung und Ausführung sind getrennte Übergänge; jeder
   ist ein Compare-and-Set, und die Ausführung ändert Zustand und Zuweisung gemeinsam oder gar nicht. Entfällt eine
   Zustimmung (Sicherheitssperre des Zustimmenden oder der Identität der vertretenen bzw. festlegenden Person selbst,
   Setzen der Vorgesetzten
   oder Benennen einer Verantwortlichen durch ihn), entfallen die der späteren Stufen mit ihr, und eine genehmigte, noch
   nicht ausgeführte Anfrage ist wieder beantragt. „Gescheitert“ trägt einen Grund aus einer geschlossenen, codierten
   Menge und entsteht nie aus einem vorübergehenden technischen Fehler oder der Sperre des Mandanten, die Ausführung
   wird dann nachgeholt. Beim Austritt und beim Löschen des Begünstigten scheitern seine offenen Anfragen, beantragte
   wie genehmigte, in derselben Transaktion; der Grund unterscheidet beides nicht und nennt keinen Grund der
   Deaktivierung. Die Antragsfrist ist je Installation konfigurierbar (Default 14 Tage). Über eine Anfrage der
   Verarbeitung entscheidet keine der auslösenden Personen.
6. **Zeitsteuerung.** Ein Worker je Modul ([`ARC-081`](../../../spec/architecture.md#1-komponenten-übersicht), Paket
   `adapter.driving`) führt Beginn und Ende der Zuweisungen und Zugriffe, den Ablauf der Ausnahmen und Vertretungen, die
   Antragsfrist und das Fristende der Kampagnen aus, je Mandant in dessen Kontext; er ruht bei gesperrtem Mandanten.
   Diese Übergänge brauchen keine eigene Erlaubnis der Policy und führen die Urheber mit
   ([ADR-0046](0046-urheber-und-prozessbefehle.md)). Weder die Prozessausführung noch eine Workflow-Engine trägt den
   Zustand einer Genehmigung ([ADR-0021](0021-workflow-engine.md)).
7. **Principals und Rollen des Frameworks.** Verantwortung (`owners`), Vorgesetztenverhältnis, Benennung (`reviewers`)
   und Systemrolle sagen, wer in Frage kommt; handeln und lesen darf er erst mit der ausdrücklichen Erlaubnis der Policy
   ([ADR-0044](0044-vertrag-des-policy-ports.md)). Eine Anfrage entscheidet nur ein Principal, den die Rolle für die
   offene Stufe bestimmt oder der eine solche Person vertritt, **und** dem die Policy `access.request.approve` erlaubt.
   Mit derselben Erlaubnis lesen Verantwortliche und die Vorgesetzte die Anfragen, und wer eine Anfrage gerade
   entscheiden darf, auch benannt oder in Vertretung, liest sie, solange er das darf; sonst geben Benennung und
   Vertretung kein Leserecht. Ein Prüfender entscheidet und liest seine Kampagne mit `recertification.decide`, der
   Security Officer mit `sod.exception.approve` und `recertification.escalation.decide`. Der Antragsteller liest und
   zieht seine eigene Anfrage ohne Berechtigung zurück. Genehmigen, Ablehnen, Rezertifizieren, Zustimmen und Ablehnen
   zum Start einer Kampagne mit automatischem Entzug, Freigeben und Ablehnen einer Änderung einer Rolle oder eines
   Zugriffsangebots, Festlegen einer Vertretung und Genehmigen einer Ausnahme sind entscheidende Handlungen: Sie
   brauchen die zugeordnete, aktive Identität einer Person, und die Vier-Augen-Regel vergleicht Personen
   ([`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person)); fehlt die
   Zuordnung, wird abgewiesen. Der Security Officer ist eine feste Systemrolle `security-officer` außerhalb des
   Rollenkatalogs; wer sie wem zuteilt, entscheidet die Anwendung. Er verantwortet im Mandanten auch die Allowlist der
   Freigeber-Schlüssel und die Policy der Keycloak-Anbindung, weil beides Betriebsentscheidungen eines Mandanten sind.
   Das Ändern beider ist kein Anwendungsfall des Frameworks: Woher die Werte kommen und wer sie ändern darf, liegt bei
   der Anwendung. Das Framework erhält die Allowlist von der Anwendung über den Driving Port `AllowlistPort`, der keinen
   Sicherheitskontext nimmt, vergleicht sie mit dem zuletzt übernommenen Stand und erfasst jede Änderung selbst im
   Audit, bevor sie gilt ([`SPEC-336`](../../../spec/specification.md#spec-336--übernahme-der-freigeberschlüssel)). Er
   ist nicht der Security Owner, die Rolle im Projekt. Eine Kampagne wird nur angelegt, wenn der Policy-Port jedem
   benannten Prüfenden `recertification.decide` aus seinen Festlegungen erlaubt und niemand sich selbst benennt.
8. **Berichte und Prüfende.** Der Bericht liest den aktuellen Stand je Mandant, auch die Zugriffe aus Angeboten, die wie
   Zuweisungen rezertifiziert werden. Er und die Prüfenden einer Kampagne sehen bei pseudonymisierten Attributen nur
   Pseudonyme; keiner von beiden löst eine Rückführung aus ([ADR-0027](0027-pseudonymisierung-im-framework.md)).
   Abgeleitete Rechte enthält er nicht; sie beantworten die Berechtigungsabfragen.
9. **Audit und Datenschutz.** Jeder Schritt ist ein Audit-Ereignis
   ([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)). Das Audit trägt Kennungen, Berechtigungsnamen
   und Kennzeichen; Name und Beschreibung einer Rolle und Freitext-Begründungen stehen beim Datensatz, nicht im Audit
   ([`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)).

10. **Automatischer Entzug nur mit zweiter Person.** Legt eine Kampagne den automatischen Entzug fest, wird ihr Start
    vorgelegt (Zustand `PENDING`), und sie startet erst mit der Zustimmung einer anderen Person als der anlegenden und
    der vorlegenden ([`LH-FA-42`](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) h),
    [`SPEC-312`](../../../spec/specification.md#spec-312--rezertifizierung) Nr. 7). Es gelten die Muster der übrigen
    Freigaben: eigene Berechtigung, entscheidende Handlung, Vergleich der Personen, keine Benennung der eigenen Person
    als Prüfende, Prüfung auf eigene Vorteile, keine Zustimmung bei gesperrter oder ausgetretener anlegender oder
    vorlegender Person, Verfall nach einem Restore. Zurück zieht allein der vorlegende Principal. Eine nicht zugestimmte
    Vorlage verfällt am Fristende durch die Zeitsteuerung, mit Audit und Ereignis, ohne Eskalation. Eine Kampagne wird
    nach dem Anlegen nicht geändert, und die Positionen entstehen mit der Zustimmung; so wachsen Umfang und Prüfende
    danach nicht, und die Frist wird nicht kürzer. Kampagnen ohne automatischen Entzug starten ohne zweite Person.
11. **Zustimmung zum gezeigten Umfang.** Vor der Zustimmung liefert eine Vorschau die Positionen, die entstünden,
    gefiltert auf das, was die Person lesen darf, und eine Prüfsumme über den ganzen Umfang, auch das Verborgene. Die
    Zustimmung nennt die Prüfsumme; bei geändertem Umfang wird sie abgewiesen, und die Positionen sind genau die
    verglichenen. Wer eine Position nicht lesen darf, kann nicht zustimmen: Niemand bestätigt Ungesehenes, wie bei der
    Zuordnung von Konten ([`SPEC-364`](../../../spec/specification.md#spec-364--zuordnen-ausnehmen-und-aufheben)) und
    der Bestätigung unbestimmter Werte
    ([`SPEC-403`](../../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte)). Die Prüfsumme
    erfasst die Zugehörigkeit zum Umfang, nicht Gültigkeit oder Attribute.
12. **Kein automatischer Entzug nach Sperre oder Restore.** Läuft die Frist in einer Mandantensperre ab oder bestand die
    Kampagne im Stand eines angegebenen Restores, trägt sie dauerhaft einen Vermerk, und das Fristende eskaliert nur
    ([`LH-FA-42`](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) i),
    [`SPEC-312`](../../../spec/specification.md#spec-312--rezertifizierung) Nr. 8). Die Definition der Kampagne bleibt
    unverändert. Ob die Frist in eine Sperre fiel, entscheidet die Zeitsteuerung aus den Sperrzeiträumen am
    Mandantensatz, nicht aus dem Zeitpunkt ihres Laufs; die Mandantenverwaltung kennt dafür keine Kampagnen
    ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)). Der Lauf hält den Mandantensatz dabei geteilt
    gesperrt, nach dem Rechtezähler wie jede ändernde Transaktion, und ein Übergang des Mandanten bestimmt seinen
    Zeitpunkt erst unter der ausschließlichen Sperre
    ([`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 2); so entsteht nach einem Entzug
    kein Sperrzeitraum, der die Frist rückwirkend erfasst, solange die Uhren der Instanzen übereinstimmen.
13. **Zustimmung nur, wenn jemand entscheiden darf.** Die Zustimmung wird abgewiesen, wenn über eine Position kein
    benannter Prüfender entscheiden darf: nicht aktiv, Benennung ruhend, ohne Erlaubnis der Policy oder eigene bzw.
    verantwortete Zuweisung ([`SPEC-312`](../../../spec/specification.md#spec-312--rezertifizierung) Nr. 7 h)).
    Vertretungen zählen nicht: Verlangt ist ein benannter Prüfender, und eine Vertretung ist befristet. Die Vorschau
    sagt mit einem einzigen Kennzeichen, ob das für den Umfang zutrifft, und nur dem, der alles lesen darf; mehr als
    die Abweisung selbst verrät es nicht. Maßgeblich ist der Stand der Zustimmung.
14. **Genehmigung für Mehrnutzer- und Service-Account-Rechte.** Eine Rolle mit Rechten in einem Ziel, dessen Abbildung
    Identitäten auf eine Mehrnutzerklasse legt, ist genehmigungspflichtig, auch ohne Genehmigungskennzeichen; ebenso,
    für eine Identität mit Service-Account, jede Rolle mit Rechten in dessen Ziel
    ([`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) g),
    [`SPEC-309`](../../../spec/specification.md#spec-309--zuweisungen-und-zuweisungsschranke) Nr. 8). Eine Erklärung
    des Betreibers nimmt ein Ziel aus der ersten Regel aus
    ([`SPEC-357`](../../../spec/specification.md#spec-357--bindung-von-quellen-und-zielen-durch-den-betreiber) Nr. 7).
    Der vorhandene Genehmigungsweg gilt unverändert. Weil Rolle, Abbildung und Konten sich nach einer Zuweisung ändern
    können, prüft außer der Zuweisungsschranke jede Handlung eines Mandanten, die solche Rechte schaffen kann, die
    Freigaben von Rollenänderung und Abbildung und das Zuordnen eines Service-Accounts, und weist ab, solange eine
    direkte Zuweisung der Rolle besteht, wie das Löschen einer Rolle mit Zuweisungen abgewiesen wird. `open-iam-access`
    und `open-iam-provisioning` fragen einander über zwei Verträge in `open-iam-api`; keine Modulkante entsteht.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Ein Schreibweg mit Zuweisungsschranke in `open-iam-access`, Verfahren in `open-iam-governance` mit eigenen Zuständen (**gewählt**) | Jede Invariante steht einmal und gilt für jeden Weg; die Gleichzeitigkeit ist in der Transaktion entscheidbar; läuft in einer JVM ohne zusätzliche Infrastruktur; der Modulgraph zeigt die Richtung | Alle Zuweisungen einer Identität laufen durch eine serialisierte Prüfung; zwei neue Zeitsteuerungen im Dauerbetrieb; die Zustandsmaschinen der Governance sind eigener Code |
| B — Anfragen und Kampagnen als deklarative Prozesse der Prozessausführung, mit eigener Ausführung oder Workflow-Engine | Wiederverwendung von Zustandsführung, Timern und Wiederanlauf ([ADR-0021](0021-workflow-engine.md)); Abläufe wären je Kunde anpassbar | Zustände und Vier-Augen-Regel liegen im Lastenheft fest, eine Prozessdefinition ist kundenänderbar und könnte sie umgehen; die geschlossene Menge der Step-Typen müsste wachsen; die direkte Zuweisung brauchte die Schranke trotzdem außerhalb des Prozesses |
| C — Genehmigung in einem externen Ticket- oder Workflow-System, das Framework nimmt nur das Ergebnis entgegen | Wenig eigener Code; vorhandene Werkzeuge der Organisation | [`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) schließt das externe System als Genehmigungsort aus; die Vier-Augen-Regel wäre nicht prüfbar, Audit und Mandantentrennung lägen außerhalb |
| D — Genehmigungspflicht und Funktionstrennung als Regeln der Policy-Prüfung, ohne eigenen Schreibweg | Kein neues Konzept; die Policy entscheidet ohnehin jeden Zugriff ([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)) | Das Berechtigungsmodell ist je Mandant konfigurierbar und eine eigene Umsetzung frei, beide könnten die Invarianten abschalten; die Policy entscheidet je Aufruf und serialisiert Zuweisungen nicht |
| E — Nichts tun: das Framework liefert nur Rollenzuweisungen, die Anwendung baut die Verfahren | Kleinster Umfang des Frameworks | [`LH-FA-38`](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) bis [`LH-FA-43`](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) sind Abnahmegegenstand; jede Anwendung baute die Invarianten neu und unterschiedlich |

Für die Freigabe von Rollenänderungen wurden zusätzlich verglichen:

| Option | Pro | Contra |
|---|---|---|
| **A — Unwirksamer Änderungsvorschlag der Rolle, wirksam mit der Freigabe durch einen anderen Principal (gewählt)** | Die Rolle bleibt ein Objekt mit Versionen; die Zuweisungsschranke sieht nur freigegebene Definitionen | Ein eigener Zustand neben der Rolle und ein eigener Use Case der Freigabe |
| B — Rollendefinitionen als Teil eines Regelpakets mit dessen signierter Freigabe | Ein Freigabeverfahren für alles Deklarative | Rollen wären keine Objekte mit Zuweisungen mehr, und jede kleine Änderung bräuchte ein neues Paket mit Signatur |
| C — Direkte Änderung, nur auditiert | Kein zusätzlicher Schritt | Eine Person änderte allein, wer genehmigt und ob genehmigt werden muss, und hübe so die Vier-Augen-Regel der Anfragen auf |

Für das Handeln und Lesen aus Verantwortung, Benennung oder Systemrolle wurden zusätzlich verglichen:

| Option | Pro | Contra |
|---|---|---|
| **A — Verantwortung, Benennung oder Systemrolle und ausdrückliche Erlaubnis der Policy (gewählt)** | Deny-by-default gilt für Handeln und Lesen; Betreiber entziehen oder erteilen es an einer Stelle | Zur Beziehung kommt eine Erlaubnis der Policy; fehlt sie, bleiben Anfragen liegen und Positionen werden überfällig |
| B — Verantwortung, Benennung oder Systemrolle sind die Zuteilung, die Policy wirkt nur durch ein ausdrückliches `DENY` | Eine Einrichtung genügt | Ein Weg am Deny-by-default vorbei: Wer die Rollendefinition ändert oder eine Kampagne anlegt, erteilt eine Berechtigung, die die Policy nie vergeben hat |
| C — Nur die Policy entscheidet, Verantwortung und Benennung dienen der Anzeige | Ein Ort der Berechtigung | Die Rolle und die Kampagne bestimmen nicht mehr, wer entscheidet, wie [`LH-FA-39`](../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) und [`LH-FA-42`](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) es verlangen |
| D — Erlaubnis nur zum Handeln, Lesen folgt aus Verantwortung oder Benennung | Verantwortliche und Prüfende sehen ohne weitere Einrichtung, worum es geht | Begründungen und Berechtigungsdaten würden ohne Festlegung der Policy offengelegt ([`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)) |

Für den Nachweis einer Änderung der Freigeberschlüssel wurden zusätzlich verglichen:

| Option | Pro | Contra |
|---|---|---|
| **A — Das Framework erfasst den Unterschied beim Übernehmen (gewählt)** | Kein Änderungsweg ohne Ereignis, soweit die Änderung wirksam wird; kein eigener Anwendungsfall nötig | Der Handelnde ist nur die Angabe der Anwendung; Zwischenstände fehlen |
| B — Die Anwendung schreibt das Ereignis selbst | Sie kennt den Handelnden und jeden Zwischenstand | Ein vergessener Aufruf hinterlässt keine Spur, und die Schreiber der Kette wären nicht mehr abschließend |
| C — Anwendungsfall des Frameworks zum Ändern, mit eigener Berechtigung | Handelnder geprüft, jede Änderung einzeln | Widerspricht [`LH-FA-14`](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) (Out-of-Scope) und braucht eine Verwaltung der Schlüssel im Framework |
| D — Kein Ereignis für die Liste, nur für jede Freigabe | Kein Zustand zu vergleichen | Ein hinzugefügter Schlüssel bliebe bis zu seiner ersten Verwendung unsichtbar |

Zu Rechten über eine Identität auf einer Mehrnutzerklasse oder mit Service-Account:

| Option | Pro | Contra |
|---|---|---|
| **A — Rolle mit Rechten dort genehmigungspflichtig, Freigaben abgewiesen, solange direkte Zuweisungen bestehen (gewählt)** | Keine Reihenfolge aus Zuweisung, Rollenänderung und Abbildung führt an einer zweiten Person zur Zuweisung vorbei; ein vorhandener Genehmigungsweg | Eine Freigabe kann an Altbestand scheitern, den jemand zuvor entzieht und neu beantragt; zwei Personen können es weiterhin |
| B — Allein die Zuweisungsschranke prüft, bestehende Zuweisungen bleiben wie beim Genehmigungskennzeichen | Keine Freigabe wird blockiert | Eine zuvor allein angelegte Zuweisung wirkt, sobald Rolle oder Abbildung ihr Rechte geben |
| C — Sollzustand solcher Ziele nur aus Zuweisungen aus Anfragen | Keine Freigabe wird blockiert, jede Reihenfolge erfasst | Eine bestehende Zuweisung verlöre still ihre Wirkung; Zuweisung und Ziel widersprächen sich |
| D — Wer das Zielobjekt nutzt, etwa die Mitglieder, als eigene Person prüfen | Auch eine genehmigende Mitnutzende wäre erfasst | Mitgliedschaften und Nutzungen außerhalb des Frameworks bleiben unsichtbar; Prüfungen hingen am Stand des Ziels |

Zur zweiten Person beim automatischen Entzug:

| Option | Pro | Contra |
|---|---|---|
| **A — Zustimmung zum Start, Positionen mit der Zustimmung (gewählt)** | Der Umfang wächst nach der Zustimmung nicht; ein Zustand mehr, kein zweiter Datensatz | Der Zeitpunkt der Zustimmung bestimmt die verbleibende Zeit; ohne Vorschau bliebe der Umfang ungesehen (siehe unten) |
| B — Positionen schon bei der Vorlage festhalten | Die Zustimmende sieht eine feste Menge | Die Menge veraltet bis zur Zustimmung und ist nicht der Stand beim Start |
| C — Zustimmung zum Anlegen, Start danach allein | Kein neuer Schritt vor dem Start | Zwischen Zustimmung und Start wächst der Umfang |
| D — Zweite Person erst vor dem Entzug am Fristende | Sie sieht genau, was entzogen wird | Der Entzug verschiebt sich hinter die Frist und hinge an einer weiteren Handlung |
| E — Zweite Person für jede Kampagne | Ein Verfahren für alle | Mehr Aufwand auch dort, wo ohne Entscheidung nichts entzogen wird |

Dazu, was die Zustimmende vorher sieht:

| Option | Pro | Contra |
|---|---|---|
| **A — Vorschau mit Prüfsumme, Zustimmung nur mit Leserecht auf alles (gewählt)** | Zugestimmt wird genau dem Gesehenen, ohne zweiten Datensatz | Die Zustimmende braucht Leserechte am ganzen Umfang; bei viel Bewegung ist die Vorschau wiederholt nötig |
| B — Keine Vorschau, Zustimmung zur Definition der Kampagne | Kein weiterer Schritt | Wen der automatische Entzug trifft, sieht niemand vorher |
| C — Vorschau mit Prüfsumme, Zustimmung auch mit verborgenen Positionen | Weniger Leserechte nötig | Die zweite Person verantwortete einen Entzug, den sie nicht gesehen hat |
| D — Vorschau ohne Prüfsumme | Einfacher Aufruf | Zwischen Ansicht und Zustimmung wächst der Umfang unbemerkt |

Zu Positionen, über die niemand entscheiden darf:

| Option | Pro | Contra |
|---|---|---|
| **A — Zustimmung abweisen, ein Kennzeichen in der Vorschau (gewählt)** | Kein automatischer Entzug beginnt über eine Position, die schon dann kein Prüfender entscheiden darf; die Vorschau verrät weder Position noch Prüfenden noch Grund | Die Ursache muss jemand selbst suchen; eine Kampagne mit festen Prüfenden ist dann nicht mehr startbar und neu anzulegen; Ausfälle nach der Zustimmung bleiben |
| B — Prüfung allein beim Anlegen | Kein weiterer Abweisungsgrund | Zwischen Anlegen und Zustimmen ausgefallene Prüfende und eigene Zuweisungen führen sicher zum Entzug |
| C — Vorschau markiert jede betroffene Position | Die Ursache ist sofort zu finden | Die Zustimmende erführe je Identität, dass etwa die Prüfenden für sie verantwortlich oder gesperrt sind |
| D — Am Fristende solche Positionen nur eskalieren | Auch spätere Ausfälle wären erfasst | Ob jemand hätte entscheiden dürfen, ist am Fristende über die ganze Laufzeit zu beurteilen; wer sich unfähig macht, hebt den Entzug auf |

Zum automatischen Entzug nach Mandantensperre oder Restore:

| Option | Pro | Contra |
|---|---|---|
| **A — Für die betroffene Kampagne dauerhaft entfallen, nur eskalieren (gewählt)** | Niemandem wird entzogen, weil Prüfende nicht handeln konnten oder ihre Entscheidungen verloren sind | Jede überfällige Position entscheidet jemand von Hand; bis dahin bestehen die Zugriffe; nach einem Restore trifft es auch noch nicht gestartete Kampagnen; eine Einzelperson kann den Entzug durch eine Sperre über die Frist aufheben |
| B — Entzug wie geplant nachholen | Kein weiterer Zustand | Ein Entzug ohne Möglichkeit zu bestätigen oder gegen eine verlorene Bestätigung |
| C — Frist um die Dauer der Sperre verlängern | Die Prüfenden erhalten ihre Zeit zurück | Eine angelegte Kampagne würde geändert; nach einem Restore ist die verlorene Zeit unbekannt |
| D — Erneute Zustimmung einer zweiten Person vor dem Entzug | Der Entzug bleibt möglich | Ein weiterer Zustand mit eigener Frist; was verloren ging, sieht auch die zweite Person nicht |

Zum Bezugspunkt der Funktionstrennung:

| Option | Pro | Contra |
|---|---|---|
| A — Je Person, über alle ihre Identitäten, auch beim Benennen (**gewählt**) | Eine verantwortete Dienstidentität ist kein Umweg | Serialisierung und Prüfung über mehrere Identitäten; eine Benennung kann an Rollen scheitern |
| B — Je Identität | Einfache Prüfung und Serialisierung | Unverträgliche Rollen ließen sich auf Person und Dienstidentität verteilen |
| C — Je Principal | Keine Zuordnung nötig | Ein zweiter Zugang genügte zum Umgehen |

Zum Wirkungsbereich einer Ausnahme:

| Option | Pro | Contra |
|---|---|---|
| A — Erlaubnis an jeder Identität der Person, Wirkung allein für diese (**gewählt**) | Die Ausnahme wirkt nirgends, wo die Policy sie nicht erlaubt hat | Eine später hinzukommende Dienstidentität braucht eine neue Ausnahme, und eine Benennung, die nur mit ihr zulässig wäre, wird abgewiesen: Erst benennen ohne die unverträgliche Rolle, dann genehmigen |
| B — Erlaubnis an jeder Identität der Person, Wirkung auch für später hinzukommende | Benennungen und neue Dienstidentitäten brauchen keine zweite Genehmigung | Die Ausnahme erreicht Identitäten, an denen die Policy sie nie geprüft hat |
| C — Erlaubnis allein an der genannten Identität | Eine Frage je Genehmigung | Eine an einer Dienstidentität erlaubte Ausnahme erlaubt der Person selbst die unverträglichen Rollen |

Zu offenen Änderungen, deren vorlegende Person nicht mehr handeln darf:

| Option | Pro | Contra |
|---|---|---|
| A — Freigabe abweisen, Vorschlag bleibt offen (**gewählt**) | Wer gesperrt oder ausgeschieden ist, bewirkt nichts mehr; Zurückziehen und Ablehnen bleiben möglich | Eine berechtigte Änderung muss neu vorgelegt werden oder auf das Ende der Sperre warten |
| B — Vorschläge bei Sperre und Austritt selbsttätig verwerfen | Kein liegen bleibender Vorschlag | Eine aufgehobene Sperre brächte den Vorschlag nicht zurück; jeder Weg des Lebenszyklus müsste alle Vorschläge kennen |
| C — Allein die Freigebende entscheidet | Keine zusätzliche Prüfung | Eine Sperre wegen Kompromittierung ließe die untergeschobene Änderung freigebbar |

## Konsequenzen


- Positiv: Genehmigungspflicht, Funktionstrennung und Höchstdauer gelten auf jedem Weg und sind an einer Stelle prüfbar.
- Positiv: Der Nachweis läuft ohne Broker, Workflow-Engine und externe Systeme.
- Negativ: Nach dem Aufheben einer Sperre ist die offene Änderung der Person wieder freigebbar.
- Negativ: Vor der Freigabe einer Abbildung oder Rollenänderung, die Mehrnutzer- oder Service-Account-Rechte schafft,
  und vor dem Zuordnen eines Service-Accounts sind bestehende direkte Zuweisungen zu entziehen und Prozesse zu ändern;
  Rollen mit solchen Rechten brauchen mehr Genehmigungen. Zwei Personen gemeinsam, auch mit einer, die das Zielobjekt
  mitnutzt oder das Client-Geheimnis kennt, geben ihm weiterhin Rechte (`THR-059`).
- Negativ: Die Serialisierung je Person und die Prüfung in der Transaktion kosten Durchsatz bei vielen gleichzeitigen
  Zuweisungen an ihre Identitäten.
- Negativ: Weil das Genehmigungskennzeichen standardmäßig gesetzt ist, weist eine Anwendung ohne eingebundene
  Governance jede Zuweisung einer solchen Rolle ab, auch aus dem Regelkatalog; automatische Zuweisungen verlangen
  Rollen, bei denen das Kennzeichen mit Freigabe gelöscht wurde.
- Negativ: Jede Rollenänderung braucht zwei Personen mit Identität und das Anlegen eine dritte als verantwortliche. Die
  ersten Identitäten und Zuordnungen entstehen im Startzustand
  ([ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md)); welche Principals das sind und wie ihre
  Berechtigungen entstehen, entscheidet die Anwendung. Eine Ausnahme von Deny-by-default oder von der Vier-Augen-Regel
  gibt es nicht.
- Negativ: Jedes Genehmigen, Prüfen und Lesen aus Verantwortung, Vorgesetztenverhältnis, Benennung oder Systemrolle
  braucht die Erlaubnis der Policy; fehlt sie, bleiben Anfragen liegen und verfallen, und Positionen einer Kampagne
  werden überfällig, bei wirksamem automatischem Entzug werden sie entzogen.
- Negativ: Wer als Einzige eine Rolle genehmigen kann, erhält sie erst, wenn eine weitere Person sie genehmigen kann.
- Positiv: Eine Kampagne mit Prüfenden ohne Erlaubnis entsteht nicht, und ein automatischer Entzug beginnt nicht, wenn
  bei der Zustimmung über eine Position kein benannter Prüfender entscheiden darf.
- Negativ: Fällt ein Prüfender erst nach der Zustimmung aus (nicht mehr aktiv, Benennung ruhend, Erlaubnis entzogen,
  Verantwortung übernommen), wirkt der automatische Entzug am Fristende auch über Positionen, die dann niemand der
  Prüfenden entscheiden darf. Das ist in Kauf genommen.
- Negativ: Der Policy-Port muss für einen benannten Principal ohne dessen Sicherheitskontext antworten
  ([ADR-0044](0044-vertrag-des-policy-ports.md)). Eine Policy, die nur Berechtigungen aus dem Token auswertet, kann
  keine Kampagne anlegen lassen. Ein Entzug der Erlaubnis nach dem Anlegen bleibt möglich; er zeigt sich bei der
  Zustimmung zum Start mit automatischem Entzug, sonst erst bei der Entscheidung.
- Negativ: Ein automatischer Entzug braucht zwei Personen, und die zustimmende braucht Leserecht am ganzen Umfang. Eine
  Mindestdauer zwischen Zustimmung und Frist gibt es nicht; eine späte Zustimmung lässt den Entzug nach kurzer Zeit
  wirken.
- Negativ: Eine Position mit Funktionstrennungskonflikt ohne gültige Ausnahme kann niemand bestätigen und wird entzogen,
  auch wenn ein Prüfender sie behalten will ([`LH-FA-42`](../../../spec/lastenheft.md#lh-fa-42--rezertifizierung) h)).
- Negativ: Vorschau und Zustimmung haben keine Obergrenze; bei sehr großem Umfang wartet ein Sperren des Mandanten auf
  die Zustimmung, und sie kann an einer Zeitgrenze scheitern.
- Negativ: Nach einer Frist in der Mandantensperre und nach einem Restore entscheidet über jede offene Position jemand
  von Hand. Andere Ausfälle, eine Sperre, die vor der Frist endet, und ein Restore ohne Angabe lassen den Entzug ohne
  weitere Prüfung wirken, und bei abweichenden Uhren der Instanzen kann eine Sperre um die Frist falsch eingeordnet
  werden.
- Negativ: Eine einzelne Person kann den mit zweiter Person gestarteten automatischen Entzug dauerhaft aufheben, auch zu
  eigenen Gunsten, indem sie den Mandanten über die Frist sperrt oder zur Löschung vormerkt: mit der Berechtigung zum
  Sperren des eigenen Mandanten oder zur Mandantenverwaltung. Die Mandantensperre bleibt eine Handlung ohne zweite
  Person ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)), weil sie im Notfall sofort wirken muss; die
  Bedrohung steht im Bedrohungsregister (`THR-032`), nachvollziehbar ist es über das Audit.
- Negativ: Wege zum Ändern der Freigabeschlüssel und der Policy der Keycloak-Anbindung baut jede Anwendung selbst.
- Positiv: Der Nachweis einer Änderung der Allowlist hängt nicht davon ab, dass jede Anwendung ihn selbst schreibt.
- Negativ: Wer geändert hat, steht im Ereignis nur, wenn die Anwendung es mitgibt, und ungeprüft. Erfasst wird der
  Unterschied zum letzten übernommenen Stand: Änderungen, die dazwischen wieder zurückgenommen wurden, sieht niemand.
- Negativ: Instanzen mit abweichenden Listen überschreiben einander abwechselnd; das zeigt sich nur an den Ereignissen,
  und ein entfernter Schlüssel kann so zurückkehren. Eine Instanz, deren Übernahme scheitert, aktiviert nichts, andere
  prüfen weiter gegen den früheren Stand.
- Negativ: Beim Security Officer liegen Ausnahmen der Funktionstrennung, eskalierte Prüfungen, Sicherheitssperren und
  die Allowlist der Freigeber-Schlüssel, also auch, wessen Signatur eine Funktionstrennungsregel oder das
  Berechtigungsmodell ändern kann. Die Trennung von Ersteller und Freigeber eines Regelpakets bleibt
  ([`SPEC-041`](../../../spec/specification.md#spec-041--regelpaket-freigabenachweis)).
- Negativ: Eine Rolle, die viele Identitäten tragen, lässt nur wenige als Freigebende zu; trägt sie jeder zur Freigabe
  Berechtigte, ist keine Änderung freizugeben, bis ein Berechtigter ohne diese Rolle bestimmt ist.
- Negativ: Das Audit allein sagt nach dem Löschen einer Rolle nicht mehr, wie sie hieß und was sie beschrieb, weil die
  Versionshistorie mit dem Objekt endet.
- Negativ: Der Wert „Begünstigter nicht zuweisbar“ an einer Anfrage lässt ihre Leser auf Austritt oder Löschen
  schließen, nicht auf welches von beiden.
- Negativ: Die Zeitsteuerung ist weiterer Dauerbetrieb; fällt sie aus, enden befristete Rechte verspätet (nachgeholt),
  nicht von selbst.
- Negativ: Nur der aktuelle Stand ist berichtbar; ein Bericht zu einem zurückliegenden Stichtag entsteht aus dem Audit
  und ist nicht Funktion des Frameworks.
- Negativ: Dass allein `open-iam-access` Zuweisungen und Ausnahmen schreibt
  ([`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) e)), weist
  `architecture-check` nicht ab. `open-iam-governance` darf von `open-iam-access` abhängen und dessen Verträge
  aufrufen; ob ein Aufruf schreibt, steht in keinem Import, und a-check drückt es nicht aus, deshalb gibt es kein
  Beispiel. Akzeptiert: Über die Driving Ports weisen die Port-Contract-Fixtures und `SEC-33` ein Schreiben an der
  Zuweisungsschranke vorbei ab (Tabelle), und jede Änderung der Governance läuft durch das Code-Review; ungeprüft
  bleibt ein Schreiben aus einem Modul der Governance an `ARC-076` vorbei über einen Driven Port. Träger: Der
  Reviewer-Skill (`.harness/skills/reviewer.md`) führt die Regel als Zeile. Trigger: ein Verstoß, den das Review
  übersehen hat (Messgröße: ein Fall); drückt a-check die Regel aus, wird sie ein Beispiel
  ([`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)), und die Hinnahme entfällt.
- Folgepflicht: Der Lebenszyklus der Identität ruft beim Austritt und beim Löschen einen Vertrag der IAM-API, den
  `open-iam-governance` implementiert; `open-iam-identity` hängt nicht von der Governance ab.
- Folgepflicht: Die Zustände, Übergänge, Berechtigungen, Fehlercodes, Fristen und das Governance-Szenario legt die
  Spezifikation fest; die Liste der Module mit zweiter Rolle ([ADR-0001](0001-hexagonale-kotlin-module.md),
  [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis)) führt `open-iam-access` und
  `open-iam-governance`.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Zwei Personen, die zusammenwirken, kommen durch jede Vier-Augen-Regel: Genehmigung und Ausnahme, Organisationsdaten, Quellen, Zielabbildung, Vertretung und Zugriffsangebot (`THR-033`, `THR-038`, `THR-043`, `THR-052`, `THR-053`, `THR-056`) | `ARC-077`, `ARC-078`, `ARC-091`, `ARC-093`, `ARC-096`, `ARC-109`, `ARC-111` | Die zweite Person ist die verlangte Schranke; jede so geschützte Handlung steht mit beiden Beteiligten im Audit | eine Anforderung eine dritte Person oder eine Erkennung abgesprochener Handlungen verlangt, oder eine Absprache zu einem nicht gewollten Recht führt (Messgröße: ein Fall) |
| Wer eine Rollenänderung freigibt, kann die geänderte Rolle nach der Freigabe selbst erhalten (`THR-033`) | `ARC-075` | Die Prüfung auf die eigene Rolle gilt zum Zeitpunkt der Freigabe; eine spätere Zuweisung an die eigene Person entsteht allein aus einer von anderen genehmigten Anfrage | so ein Recht ohne Mitwirkung einer weiteren Person entsteht (Messgröße: ein Fall) |
| Eine Anfrage, die genehmigt wurde, bevor die Rolle genehmigungspflichtig war, zählt als Genehmigung (`THR-059`) | `ARC-077` | Über die Zuweisung hat eine zweite Person entschieden; die Freigaben, die Mehrnutzer- oder Service-Account-Rechte neu schaffen, weisen ab, solange Zuweisungen ohne genehmigte Anfrage bestehen | eine so weiter geltende Zuweisung Rechte an einer Mehrnutzerklasse gibt, die die Genehmigenden nicht kannten (Messgröße: ein Fall) |
| Eine einzelne Person kann durch eine Sperre des Mandanten über den Fristzeitpunkt den mit zweiter Person gestarteten automatischen Entzug dauerhaft aufheben, auch zu eigenen Gunsten; gibt es keinen anderen Security Officer, entscheidet in der Kampagne niemand über ihre eigenen Positionen (`THR-032`) | `ARC-079` | Die Mandantensperre muss im Notfall sofort wirken und bleibt eine Handlung ohne zweite Person; Sperre und entfallener Entzug sind auditiert, und die Positionen werden überfällig | eine Mandantensperre erkennbar dazu dient, einen Entzug aufzuheben (Messgröße: ein Fall) |
| Die Wege zum Ändern der Freigabeschlüssel und der Policy der Keycloak-Anbindung baut jede Anwendung selbst; wer geändert hat, steht im Ereignis nur, wenn die Anwendung es mitgibt, und ungeprüft | `ARC-025` | Das Framework erfasst jede Änderung der Liste selbst, bevor sie gilt; Weg und Zugriffsprüfung sind Sache der Anwendung (Nr. 7) | eine Änderung der Liste ohne den Nachweis des Frameworks gilt, oder ein Auftraggeber verlangt, dass das Framework den Änderer prüft oder den Weg liefert (Messgröße: ein Fall) |
| Erfasst wird der Unterschied zum letzten übernommenen Stand: Eine zwischen zwei Übernahmen zurückgenommene Änderung sieht niemand; Instanzen mit abweichenden Listen überschreiben einander abwechselnd, und ein entfernter Schlüssel kann zurückkehren | `ARC-025` | Die Liste gehört dem Betreiber je Mandant; jede Übernahme ist ein Ereignis, und eine Instanz, deren Übernahme scheitert, aktiviert nichts | ein zurückgenommener oder zurückgekehrter Schlüssel zu einer Freigabe führt, die der Security Officer nicht wollte, oder eine Komposition mit mehreren Instanzen abweichende Listen verlangt (Messgröße: ein Fall) |
| Fällt die Zeitsteuerung aus, enden befristete Rechte verspätet (nachgeholt), nicht von selbst | `ARC-081` | Berichte, Zuweisungsschranke und Sollzustand behandeln eine Zuweisung oder einen Zugriff mit abgelaufenem Ende als beendet, auch vor dem Lauf ([`SPEC-315`](../../../spec/specification.md#spec-315--befristete-zuweisungen-und-zeitsteuerung) Nr. 6); die Beziehung eines Zugriffs wirkt bis zum Lauf, höchstens um den Rückstand ([`SPEC-424`](../../../spec/specification.md#spec-424--zugriffe-schutz-der-beziehung-verantwortliche-des-zielobjekts-und-befristung) Nr. 4); der Rückstand ist als Metrik sichtbar | ein Recht wirkt über sein Ende hinaus um mehr als den Rückstand der Zeitsteuerung oder nach einem erfolgreichen Lauf, oder der Rückstand überschreitet die Alarmschwelle, ohne dass ein Lauf ihn abbaut (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Architekturtest (Werkzeug: [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), a-check) | Keine Kante von `open-iam-access` zu `open-iam-governance` (Allowlist der Build-Datei, Beispiel `ARCH-NEG-18`); kein Modul der Governance importiert eine Workflow- oder Connector-Bibliothek (Importverbote und Allowlist der Build-Datei) | `make architecture-check`, `make architecture-fixtures` |
| Port-Contract-Fixtures | Zwei gleichzeitige Zuweisungen unverträglicher Rollen an dieselbe Identität: höchstens eine gelingt; ein Compare-and-Set auf eine Anfrage wirkt genau einmal; ein Schreibzugriff auf eine Rolle oder Zuweisung über die allgemeine Objekt- und Relationsverwaltung wird abgewiesen | `make contract-test` |
| Security-Negativtests | `SEC-32` (Selbstgenehmigung), `SEC-33` (Umgehung der Zuweisungsschranke), `SEC-50` (Selbstbenennung), `SEC-58` (direkte Zuweisung an die eigene Person) und `SEC-81` (Mehrnutzer- und Service-Account-Rechte) ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Sicherheitsfall | `SEC-36`: je Änderung der Allowlist genau ein Ereignis; scheitert die Erfassung, keine Übernahme und keine Aktivierung in der Instanz | `make security-negative-test` |
| Governance-E2E mit steuerbarer Uhr | Die Pflichtfälle aus [`LH-QA-37`](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) in beiden Kompositionen des Nachweises ([`SPEC-317`](../../../spec/specification.md#spec-317--governance-e2e-szenarien-und-gates)), darunter `GOV-E2E-015` (entfallene Zustimmung), `GOV-E2E-021` (dieselbe Person), `GOV-E2E-024` (Selbstzuweisung), `GOV-E2E-040` (zweite Person, Vorschau und entscheidungsfähige Prüfende beim Kampagnenstart), `GOV-E2E-041` (kein automatischer Entzug nach Sperre und Restore) und `GOV-E2E-042` (Mehrnutzer- und Service-Account-Rechte) | `make governance-e2e-embedded`, `make governance-e2e-distributed` |
| Payload-Scanner im Governance-Lauf | Keine Begründung und kein Klartext pseudonymisierter Attribute in Audit, Logs, Telemetrie, Fehlern und Exporten, im Audit auch kein Name und keine Beschreibung einer Rolle ([`LH-QA-37`](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e)) | `make governance-e2e-embedded`, `make governance-e2e-distributed` |

Die Regel „nur `open-iam-access` schreibt Zuweisungen und Ausnahmen“ steht nicht in der Tabelle: Keine Regel von a-check
hält sie (Konsequenzen, Negativ), und Review ist keine Fitness Function.

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- das Lastenheft Benachrichtigungen, wiederkehrende Kampagnen oder Rollenhierarchien verlangt;
- ein anderer Ausfall als Sperre oder Restore zu einem Entzug führt, dem die Prüfenden nicht begegnen konnten, oder die
  Zustimmung an fehlendem Leserecht oder wiederholt geändertem Umfang scheitert;
- ein automatischer Entzug eine Position trifft, die nach der Zustimmung kein Prüfender mehr entscheiden durfte, eine
  Mandantensperre erkennbar dazu dient, ihn aufzuheben, oder Kampagnen wiederholt an fehlenden Prüfenden scheitern;
- jemand allein über eine Identität auf einer Mehrnutzerklasse oder mit Service-Account Rechte erlangt, oder
  abgewiesene Freigaben und Zuordnungen den Betrieb solcher Ziele verhindern;
- eine Zuweisung entsteht, die die Zuweisungsschranke nicht passiert hat, oder das Fixture der gleichzeitigen
  Zuweisungen zwei Erfolge zeigt (Messgröße: ein Fall);
- die Serialisierung je Person im Lauf nach
  [`LH-QA-06`](../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) die Zielwerte verfehlt;
- eine Komposition die Genehmigung nur über ein externes System abbilden kann und das Lastenheft das zulässt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-26 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Fitness Function auf a-check nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) gestellt und auf die Regeln begrenzt, die a-check hält; „nur `open-iam-access` schreibt Rollen und Zuweisungen“ als akzeptiertes Negativ nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3; Trigger zu den hingenommenen Folgen des `AllowlistPort` und zur Zeitsteuerung | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Trigger zur Zeitsteuerung an eine Bedingung gebunden, die nicht schon durch den Rückstand erfüllt ist, Warum tragbar nennt die Zugriffe; Regel zu Schreibern auf „Zuweisungen und Ausnahmen“ nach `SPEC-076` e), `SPEC-076` in `Schärft:`; akzeptiertes Negativ ohne Voraussetzung aus [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md), der Bezug entfällt | Review-Report [`2026-12-02-adr-paket-governance.md`](../../reviews/2026-12-02-adr-paket-governance.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
