# ADR-0022: Mandantenfähigkeit: gemeinsame Tabellen mit Mandantenkennung

**Status:** Accepted

**Datum:** 2026-12-02

**Autor:** Architekturentwurf

**Bezug:**
[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e),
[`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation),
[`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz),
[`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0006](0006-transaktionale-outbox.md),
[ADR-0008](0008-generischer-framework-kern.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0026](0026-lebenszyklus-der-identitaet.md), [ADR-0027](0027-pseudonymisierung-im-framework.md),
[ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md),
[ADR-0050](0050-regelpakete-unterschriften-bindung-und-reihenfolge.md)

**Schärft:** [`ARC-037`](../../../spec/architecture.md#1-komponenten-übersicht),
[`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
[`SPEC-053`](../../../spec/specification.md#spec-053--abdeckungsmatrix-der-kompositionen),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture),
[`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog),
[`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-300`](../../../spec/specification.md#spec-300--mandantenkontext-und-isolation),
[`SPEC-480`](../../../spec/specification.md#spec-480--oidc-adapter-konfiguration-und-sicherheitskontext),
[`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung),
[`SPEC-302`](../../../spec/specification.md#spec-302--fehlercodes-des-mandantenkontexts-und-der-mandantenverwaltung),
[`SPEC-304`](../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis),
[`ARC-071`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-072`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-073`](../../../spec/architecture.md#1-komponenten-übersicht)

## Kontext

[`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) verlangt, dass eine
Installation mehrere Mandanten führt und ihre Daten trennt;
[`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) verlangt die Verwaltung der Mandanten als
Funktion des Frameworks. [`LH-QA-07`](../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) verlangt, dass ein
nicht autorisierter Akteur keine fremden Objekte liest, und
[`LH-FA-23`](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e)
fordert einen Pflichtfall zur Mandantentrennung. Zu entscheiden ist, wie die Daten der Mandanten getrennt sind, wo die
Trennung durchgesetzt wird und wie der Mandant an jeden Port gelangt; das bestimmt Schema, Persistenz, Ereignisse,
Audit, Schlüssel und Testaufbau jeder Komposition.

Eine Installation ist die Einheit aus Datenhaltung und Prozessen, ein Mandant ein Datenraum darin. Ein externer
Identitätsbereich (Realm, Domäne, Konto, Namespace eines Zielsystems) ist kein Mandant
([`SPEC-095`](../../../spec/specification.md#spec-095--berechtigungs--und-mandantengrenzen)).

Entscheidungsdruck: Jede Lösung mit gemeinsamer Datenhaltung verschiebt die Isolationsgarantie von der Infrastruktur in
jede Abfrage, und ein vergessener Filter ist ein Datenleck (`THR-012`,
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)). Zugleich bleibt der Kern
domänenneutral ([ADR-0008](0008-generischer-framework-kern.md)); ein Datenraum je Aufruf ist ein generisches Konzept,
kein IAM-Wissen.

## Entscheidung

Wir wählen **eine gemeinsame Datenhaltung mit gemeinsamen Tabellen, in denen jede Zeile eines Mandanten die
Mandantenkennung `tenantId` trägt; jeder Aufruf eines Ports trägt den Mandantenkontext, und der Persistenzadapter
erzwingt die Mandantenkennung in jeder Abfrage und Mutation**
([`SPEC-042`](../../../spec/specification.md#spec-042--security-context),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)).

1. **Zuordnung.** Objekte, Relationen, Ereignisse (Outbox), Aufträge (Neuberechnung, Provisionierung), Zugriffsanfragen,
   Rezertifizierungskampagnen ([ADR-0040](0040-governance-rollen-anfragen-funktionstrennung.md)), Audit, Löschprotokoll,
   Pseudonym-Tresor und die Regelpakete eines Mandanten gehören genau einem Mandanten. Keinem Mandanten gehören die
   Mandantensätze und die Datensätze der Installation, darunter ihr Audit, die Allowlist ihrer Freigeber-Schlüssel und
   die Stände ihres Berechtigungsmodells ([ADR-0050](0050-regelpakete-unterschriften-bindung-und-reihenfolge.md)). Der
   Typbestand ist ein Snapshot je Installation ([ADR-0002](0002-code-first-objektmodell.md)); Mandanten unterscheiden
   sich in Daten, Regelpaketen, Konfiguration, Policies und Zielsystemen, nicht in den Typen. Objektkennungen bleiben
   global eindeutig; die Eindeutigkeit eines Feldes gilt je Mandant, und eine Relation verbindet nur Objekte desselben
   Mandanten.
2. **Mandantenkontext.** Die Eingaben der Driving Ports und der Sicherheitskontext tragen den Mandanten, die Driven
   Ports bekommen ihn mit. Woher der Driving Adapter ihn nimmt (Token-Claim, Pfad, Header), entscheidet der Adapter; das
   Framework legt nur den Kontext am Port und die Pflicht fest. Eine Pflicht gilt für jede Wahl: Nimmt ein Adapter den
   Mandanten für den Aufruf eines Principals nicht aus einem verifizierten Claim, setzt er ihn allein, wenn verifizierte
   Angaben der Authentisierung den Principal für ihn ausweisen, sonst weist er mit `ACCESS_DENIED` vor jedem
   Datenzugriff ab; `permissions` und Policy weisen keinen Mandanten aus
   ([`SPEC-300`](../../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3, `ISO-08`). Fehlt der
   Kontext oder ist er mehrdeutig, weist das Framework den Aufruf vor jedem Zugriff mit einem eindeutigen Fehlercode ab;
   ein gesperrter Mandant weist Aufrufe ebenso ab
   ([`SPEC-042`](../../../spec/specification.md#spec-042--security-context)).

   **Bindung der Aussteller.** Eine zweite Pflicht jedes Driving Adapters, der Principals eines Ausstellers annimmt: Je
   Aussteller ist ausdrücklich genau eine Angabe festgelegt, eine nicht leere Liste der Mandanten, für die er gilt, oder
   alle mit Begründung; einen Default gibt es nicht. Einen Aufruf für einen anderen Mandanten, auch eine Aktion der
   Mandantenverwaltung an ihm, weist er mit `ACCESS_DENIED` vor jedem Datenzugriff ab, gleich woher er den Mandanten
   nimmt ([`SPEC-300`](../../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 2 e), `ISO-09`). Die
   Liste der Mandanten nennt allein die, für die der Aussteller gilt. Weist ein Adapter
   einen gültig authentisierten Aufruf so ab, erfasst er das über einen Port im Audit der Installation, weil sonst kein
   Nachweis eines Zugriffsversuchs über die Mandantengrenze entstünde. Der
   OIDC-Adapter setzt das in seiner Konfiguration um
   ([ADR-0016](0016-identity-provider-und-provisioning-connector-integration.md)).
3. **Isolation im Persistenzadapter.** Der Adapter setzt die Mandantenkennung in jede Abfrage und jede Mutation; die
   abgeleitete Schemadatei führt `tenant_id` an jeder mandantengebundenen Tabelle, Primärschlüssel und Indizes
   berücksichtigen sie, Eindeutigkeitsindizes gelten je Mandant
   ([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)).
   Port-Contract-Fixtures aller Ports prüfen die Isolation: Ein Zugriff über die Mandantengrenze liefert nichts, ändert
   nichts und verrät nichts; jeder eigene Adapter besteht sie
   ([`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)).
4. **Wirkung für den Aufrufer.** Ein Objekt eines anderen Mandanten verhält sich wie ein nicht vorhandenes, mit
   demselben Fehler und ohne Hinweis auf seine Existenz. Es gibt keine mandantenübergreifende Abfrage, Auswertung oder
   Relation, kein Verschieben eines Objekts zwischen Mandanten und keinen Principal mit Datenzugriff über Mandanten.
5. **Audit und Schlüssel je Mandant.** Jeder Mandant führt eine eigene Audit-Kette mit eigenen Prüfpunkten und einem
   eigenen Signaturschlüssel für sie ([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)) und einen
   eigenen Schlüsselsatz und Tresor der Pseudonymisierung ([ADR-0027](0027-pseudonymisierung-im-framework.md));
   Ereignisse tragen die Mandantenkennung als Pflichtfeld `tenantId`, die Ereignisse der Objekt- und Relationsänderung
   in der Version `.v2`; der Nachrichtenschlüssel bleibt die Objektkennung
   ([ADR-0006](0006-transaktionale-outbox.md)).
6. **Mandantenverwaltung.** Anlegen, Sperren, Aufheben und Löschen mit Frist (nach dem Muster der Fristen der Identität,
   [ADR-0026](0026-lebenszyklus-der-identitaet.md)) sind berechtigte, auditierte Anwendungsfälle der IAM-Module; ein
   Mandant ist selbst ein Objekt der Installation im Grundschema. Die Berechtigung zur Verwaltung gibt keinen Zugriff
   auf Mandantendaten.
   - a) **Installationsverwalter.** Alle Übergänge liegen beim Installationsverwalter: Er handelt in einem Kontext ohne
     Mandantenkennung, ohne Datenzugriff. Für jede Aktion an einem Mandanten, auch das Anlegen, muss der Aussteller
     seines Principals für diesen Mandanten gelten (Nr. 2).
   - b) **Sperren des eigenen Mandanten.** Zusätzlich gibt es eine Berechtigung im Mandantenkontext, mit der ein
     Principal genau den eigenen Mandanten sperren kann (Übergang `SUSPEND`). Sie ist keine Verwaltungsberechtigung der
     Installation, gibt keinen Zugriff auf Daten anderer Mandanten und wird in der Policy des Mandanten zugeteilt
     (Deny-by-default); ihr Gebrauch steht in der Audit-Kette des Mandanten. Alle übrigen Übergänge bleiben beim
     Installationsverwalter. Ein gesperrter Mandant weist jeden Aufruf in ihm ab, also auch das Aufheben durch den
     Mandanten selbst; aufheben kann nur der Installationsverwalter.
   - c) **Anlegen.** Das Anlegen nimmt nur die Kennung des Mandanten. Das Framework bestimmt weder einen ersten
     Principal noch eine erste Berechtigung im neuen Mandanten; wer sie vergibt, liegt bei der Anwendung.
   - d) **Löschen.** Beim Löschen lässt die Installation die Schlüssel der Pseudonymisierung des Mandanten über den Port
     vernichten, bevor er als gelöscht gilt ([ADR-0027](0027-pseudonymisierung-im-framework.md)); der Löschlauf ist ab
     seinem Beginn nicht zurücknehmbar ([`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung)); den
     Signaturschlüssel der Audit-Prüfpunkte und seinen Verifikationsschlüssel nicht vor Ablauf der Audit-Aufbewahrung
     seiner Ereignisse ([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)).
7. **Kern.** Der Mandantenkontext an den Ports ist ein generisches Konzept des Kerns; die Mandantenverwaltung liegt in
   den IAM-Modulen oberhalb des Kerns ([ADR-0008](0008-generischer-framework-kern.md)).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| **A — Gemeinsame Tabellen mit Mandantenkennung, Erzwingung im Persistenzadapter und Mandantenkontext an jedem Port (gewählt)** | Ein Betrieb, ein Schema und eine Schemadatei für alle Mandanten; ein Typbestand; die Isolation hängt an einer Stelle (Adapter), die Contract-Fixtures prüfen; die Mandantenverwaltung ist ein Anwendungsfall statt eines Betriebsvorgangs | Ein vergessener Filter in einem Adapter ist ein Datenleck (`THR-012`); Last und Ausfall teilen sich alle Mandanten; jeder Port, jedes Ereignis und jeder Testfall trägt den Kontext |
| B — Ein Schema je Mandant in einer gemeinsamen Datenhaltung | Trennung auf Schema-Ebene, ein Datenbankbetrieb | Schemadatei und Anlegen des Schemas je Mandant; die Mandantenverwaltung braucht DDL-Rechte, die das Framework nicht hat ([`LH-FA-34`](../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)); Outbox und Audit müssen je Schema getrennt geführt werden |
| C — Eine Komposition mit mandantenabhängigem Routing auf getrennte Datenhaltungen | Trennung der Daten, ein Prozess für viele Mandanten | Eine JVM bedient mehrere Datenhaltungen: Modulgrenzen sind keine Sandbox ([`LH-FA-15`](../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)), und ein Fehler im Routing legt die Mandanten offen; jeder neue Mandant verlangt eine Datenhaltung |
| D — Eine Installation je Mandant, ohne Mandantenkontext an den Ports | Isolation durch Infrastruktur statt durch Code; der Kern bleibt ohne Mandantenkonzept | Betrieb, Migration und Sicherung je Mandant; keine Verwaltung der Mandanten im Framework ([`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)); ein Auftraggeber mit vielen kleinen Mandanten trägt höhere Kosten |
| E — Mandantenfilter nur in der Fachlogik der Aufrufer, ohne Erzwingung im Adapter | Kein Eingriff in die Adapter | Die Isolation hängt an der Vollständigkeit jedes Aufrufers; ein eigener Adapter kann sie nicht erzwingen und keine Fixture prüft sie am Port |
| F — Verwaltung: jeder Übergang nur beim Installationsverwalter | Eine Berechtigung, ein Kontext; ein Mandant kann sich nicht selbst sperren | Ein Mandant, dessen Zugang kompromittiert ist, bleibt bis zum Eingriff des Installationsverwalters offen; die Sperre hängt an einer Stelle außerhalb des Mandanten |
| **G — Verwaltung: Sperren des eigenen Mandanten zusätzlich im Mandantenkontext, alle übrigen Übergänge beim Installationsverwalter (gewählt)** | Ein Mandant kann sich bei Verdacht auf Missbrauch selbst sofort sperren; die Berechtigung reicht nur auf den eigenen Mandanten und gibt keinen Datenzugriff; Aufheben, Löschvormerkung und Löschung bleiben beim Installationsverwalter | Eine zweite Berechtigung und ein zweiter Zugangsweg zu `SUSPEND`; ein Principal mit dieser Berechtigung kann seinen Mandanten für alle Nutzer abschalten (Verfügbarkeit), und nur der Installationsverwalter hebt die Sperre auf |
| H — Verwaltung: der Mandant löst alle Übergänge für sich selbst aus | Der Mandant ist unabhängig vom Installationsverwalter | Löschen und Aufheben einer Sperre läge bei dem, der gesperrt ist oder wurde; ein kompromittierter Zugang könnte den Mandanten samt Daten zur Löschung vormerken; die Verwaltung der Installation entfiele als Kontrolle |

Zur Bindung des Mandanten an die Authentisierung:

| Option | Pro | Contra |
|---|---|---|
| **A — Der Adapter bindet den Mandanten an verifizierte Angaben (gewählt)** | Ein frei gewählter Pfad oder Header öffnet keinen fremden Mandanten; das Framework bleibt ohne eigene Anmeldung | Das Framework sieht nicht, woher der Adapter den Mandanten nimmt; allein ein Vertragsfall belegt die Pflicht |
| B — Allein die Policy des Zielmandanten entscheidet | Keine Pflicht des Adapters | Berechtigungen aus dem Sicherheitskontext gälten in jedem Mandanten, dessen Modell sie liest |
| C — Allein der Claim darf den Mandanten nennen | Einfach prüfbar | Adapter mit Mandant im Pfad oder Header wären unzulässig, auch wo die Angaben mehrere Mandanten ausweisen |
| D — Das Framework prüft die Tokens selbst | Eine Stelle für die Prüfung | Das Framework bräuchte eine eigene Anmeldung und wäre an ein Verfahren gebunden |

Zur Bindung eines Ausstellers an Mandanten:

| Option | Pro | Contra |
|---|---|---|
| **A — Je Aussteller ausdrücklich eine Liste oder begründet alle, ohne Default (gewählt)** | Wer bei einem Aussteller Claims setzt, erreicht allein dessen Mandanten; die Entscheidung für alle Mandanten ist sichtbar und begründet | Jede Komposition muss die Angabe führen; mit einer Liste verlangt ein neuer Mandant eine Änderung der Konfiguration; das Framework sieht die Aussteller eines Adapters nicht |
| B — Jeder konfigurierte Aussteller gilt für alle Mandanten | Keine Angabe nötig | Ein Aussteller, der einen Mandanten bedienen soll, könnte Principals für jeden Mandanten ausweisen |
| C — Fehlende Angabe bedeutet alle Mandanten | Kurze Konfiguration im einfachen Fall | Eine vergessene Angabe öffnet alle Mandanten, ohne dass es jemand entschieden hat |
| D — Die Bindung als Daten eines Mandanten oder der Installation im Framework führen | Änderbar im Betrieb | Ein Principal oder eine Fehlkonfiguration der Policy könnte die Vertrauensgrenze verschieben; das Framework kennt die Aussteller eines Adapters nicht |

## Konsequenzen

- Positiv: Die Trennung wird an einer Stelle durchgesetzt und am Port geprüft; ein eigener Adapter besteht dieselben
  Isolations-Fixtures wie der des Frameworks.
- Positiv: Typdefinitionen, Snapshots und Schemadatei ([ADR-0002](0002-code-first-objektmodell.md)) gelten je
  Installation einmal, und eine Änderung der Typen trifft alle Mandanten zugleich.
- Negativ: Die Isolation ist eine Eigenschaft des Codes, nicht der Infrastruktur; ein Fehler eines Adapters betrifft
  alle Mandanten der Installation (`THR-012`).
- Negativ: Wo der Adapter den Kontext aus einem Claim liest, bestimmt der Aussteller des Tokens den Mandanten unter
  denen, für die er gilt; die Vertrauensgrenze ist der konfigurierte Aussteller
  ([`SPEC-091`](../../../spec/specification.md#spec-091--inbound-oidc-vertrauensgrenze)).
- Negativ: Die Bindung der Aussteller erzwingt der Driving Adapter; bei einem eigenen belegt sie allein der
  Vertragsfall, und ein Aufruf, der keinen Mandanten nennt, unterliegt ihr nicht, außer der Liste der Mandanten, der
  der Adapter die zulässigen Mandanten übergibt.
- Negativ: Datenhaltung, Last und Ausfall teilen sich alle Mandanten einer Installation; Appends der Audit-Kette
  serialisieren nur je Mandant ([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)).
- Negativ: Jeder Port, jedes Ereignis und jeder Testfall trägt den Mandantenkontext; ein Aufruf ohne ihn ist ein Fehler.
- Negativ: Das Sperren des eigenen Mandanten ist eine Berechtigung innerhalb des Mandanten: Wer sie hält, kann den
  Mandanten für alle Nutzer abschalten, und nur der Installationsverwalter hebt die Sperre auf. Wer im neuen
  Mandanten die erste Berechtigung erhält, ist Sache der Anwendung; das Framework prüft diesen Schritt nicht.
- Negativ: Die Ereignisse der Objekt- und Relationsänderung tragen `tenantId` als Pflichtfeld in der Version `.v2`;
  ein Konsument, der die Mandantenkennung nicht liest, bearbeitet Ereignisse mehrerer Mandanten ununterscheidbar.
- Folgepflicht: Ein Adapter, der Daten speichert oder liest, erzwingt die Mandantenkennung und besteht die
  Isolations-Fixtures, bevor er in einer Installation mit mehreren Mandanten läuft.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Während der Sperre eines Mandanten ruhen auch Entzüge: Konten Ausgetretener bleiben in den Zielen aktiv, auch bei erreichtem Austrittsdatum (`THR-039`) | `ARC-071` | Die Sperre hält jeden Zielaufruf des Mandanten an; [`LH-FA-37`](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) sagt das auch für Entzüge | das Lastenheft Entzüge während der Sperre verlangt oder ein während der Sperre aktives Konto eines Ausgetretenen genutzt wird (Messgröße: ein Fall) |
| Ein Aufruf, der keinen Mandanten nennt, unterliegt der Bindung der Aussteller nicht; allein die Liste der Mandanten bekommt vom Adapter die zulässigen Mandanten und nennt nur die, für die der Aussteller gilt (Konsequenzen, Punkt zur Bindung der Aussteller) | `ARC-071` | Die übrigen Aufrufe ohne Mandanten gelten der Installation oder tragen den Mandanten als Parameter ([`SPEC-300`](../../../spec/specification.md#spec-300--mandantenkontext-und-isolation) Nr. 3 f)); die Liste der Mandanten nennt allein die, für die der Aussteller gilt (Nr. 2); `ISO-09` belegt das je Driving Adapter | ein ordnungsgemäß ausgeführter Lauf von `SEC-80` oder `ISO-09` einen Aufruf ohne Mandanten zeigt, der Kennung oder Zustand eines Mandanten liefert, für den der Aussteller nicht gilt, oder ein Driving Adapter einen weiteren Aufruf ohne Mandanten mit Daten mehrerer Mandanten anbietet (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| E2E | `E2E-010`: Zugriff eines Principals, der nur in Mandant A berechtigt ist, auf Mandant B in derselben Installation verweigert, ohne Datenleck, Mutation oder Ereignis ([`SPEC-085`](../../../spec/specification.md#spec-085--verbindlicher-framework-e2e-katalog)) | `make e2e-embedded`, `make e2e-distributed` |
| Security-Negativtest | `SEC-12`: Aufruf ohne und mit mehrdeutigem Mandantenkontext und Zugriff über die Mandantengrenze werden abgewiesen, ohne Hinweis auf die Existenz eines fremden Objekts ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Security-Negativtest und E2E | Ein Principal mit der Berechtigung zum Sperren des eigenen Mandanten sperrt diesen, nicht einen fremden; ein gesperrter Mandant weist auch das Aufheben durch den eigenen Principal ab; die Berechtigung wird nur in der Policy des Mandanten zugeteilt; das Anlegen erzeugt ein Ereignis in der Kette des neuen Mandanten ([`SPEC-304`](../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis), [`SPEC-302`](../../../spec/specification.md#spec-302--fehlercodes-des-mandantenkontexts-und-der-mandantenverwaltung)) | `make security-negative-test`, `make e2e-embedded`, `make e2e-distributed` |
| Security-Negativtest und Vertragsfall | `SEC-74` am Testaufbau mit einem Driving Adapter, der den Mandanten aus einem Header nimmt, samt Gegenprobe ohne Bindung, und `ISO-08` je Driving Adapter, der ihn nicht aus einem Claim nimmt: ein nicht ausgewiesener Mandant wird vor jedem Datenzugriff abgewiesen ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel), [`SPEC-304`](../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis)) | `make security-negative-test`, `make contract-test` |
| Security-Negativtest und Vertragsfall | `SEC-80` am OIDC-Adapter und `ISO-09` je Driving Adapter, der Principals eines Ausstellers annimmt: Ein Mandant, für den der Aussteller nicht gilt, wird vor jedem Datenzugriff abgewiesen, und eine Konfiguration ohne oder mit beiden Angaben ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel), [`SPEC-304`](../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis)) | `make security-negative-test`, `make contract-test` |
| Port-Contract-Fixtures | Zugriff über die Mandantengrenze liefert nichts, ändert nichts und leckt nichts, für jeden Port mit Daten ([`SPEC-078`](../../../spec/specification.md#spec-078--port-contract-fixture)) | `make contract-test` |
| Ableitungstest des Persistenzadapters | Jede mandantengebundene Tabelle der Schemadatei führt `tenant_id`; Primärschlüssel und Eindeutigkeitsindizes berücksichtigen sie ([`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei)) | `make test` |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Auftraggeber mandantenübergreifende Abfragen, das Verschieben von Objekten zwischen Mandanten oder Typen je
  Mandant verlangt ([`LH-FA-36`](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
  ändert sich);
- `E2E-010`, `SEC-12` oder eine Isolations-Fixture bei ordnungsgemäß ausgeführtem Lauf einen Zugriff über die
  Mandantengrenze melden, dessen Ursache in einer gemeinsam genutzten Ressource liegt (etwa einem geteilten
  Regelpaket-Speicher oder Schlüsselbund);
- ein Auftraggeber oder eine Rechtsvorschrift für einen Mandanten eine eigene Datenhaltung verlangt;
- zu Nr. 2 (Bindung an die Authentisierung und an den Aussteller): `SEC-74`, `SEC-80`, `ISO-08` oder `ISO-09`
  ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
  [`SPEC-304`](../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis)) bei ordnungsgemäß ausgeführtem
  Lauf rot sind, weil ein Aufruf einen Mandanten erreicht, den die Angaben der Authentisierung nicht ausweisen oder für
  den der Aussteller nicht gilt, und die Ursache in der Pflicht des Adapters liegt statt in einem einzelnen Adapter
  (etwa weil ein Adapter den Mandanten nicht selbst ausweisen kann; Messgröße: ein Fall);
- ein Auftraggeber verlangt, dass ein Mandant weitere Übergänge der Mandantenverwaltung (Aufheben, Löschvormerkung)
  selbst auslöst, oder ein Fall zeigt, dass das Sperren des eigenen Mandanten missbraucht wurde, um ihn abzuschalten;
- die Lastmessung
  ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung))
  zeigt, dass die Last eines Mandanten die Zielwerte von
  [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance) für andere Mandanten verfehlen lässt;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-26 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: Make-Target der Port-Contract-Fixtures `make contract-test`; Re-Evaluierungs-Trigger zu Nr. 2; Grenze zu Aufrufen ohne Mandanten als hingenommene Folge mit Trigger | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Verweis der Zeile zu Aufrufen ohne Mandanten auf den Punkt statt auf die Zählung; Trigger und „Warum tragbar“ dieser Zeile im Wortlaut | Review-Report [`2026-12-02-adr-paket-persistenz.md`](../../reviews/2026-12-02-adr-paket-persistenz.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Accepted nach Durchsicht in getrenntem Kontext ohne HIGH und Freigabe des Operators | Review-Berichte [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) und des Pakets (persistenz) — die Verweise verfallen mit den Berichten, die Entscheidung bleibt gültig |
