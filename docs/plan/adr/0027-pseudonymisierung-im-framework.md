# ADR-0027: Pseudonymisierung im Framework

**Status:** Proposed

**Datum:** 2026-11-22

**Autor:** Architekturentwurf

**Bezug:** [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[`LH-QA-33`](../../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
[`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[`LH-RB-12`](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[`LH-FA-01`](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[`LH-FA-02`](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[`LH-FA-06`](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`LH-QA-03`](../../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0006](0006-transaktionale-outbox.md),
[ADR-0008](0008-generischer-framework-kern.md), [ADR-0011](0011-threat-modeling-und-security-architecture.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0026](0026-lebenszyklus-der-identitaet.md)

**Schärft:** [`ARC-061`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-062`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-235`](../../../spec/spezifikation.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
[`SPEC-236`](../../../spec/spezifikation.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor),
[`SPEC-237`](../../../spec/spezifikation.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym),
[`SPEC-238`](../../../spec/spezifikation.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen),
[`SPEC-239`](../../../spec/spezifikation.md#spec-239--rückführung),
[`SPEC-240`](../../../spec/spezifikation.md#spec-240--löschen-vernichten-und-restore),
[`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel),
[`SPEC-242`](../../../spec/spezifikation.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates),
[`SPEC-243`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-244`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-245`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-246`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-247`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-248`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-249`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-250`](../../../spec/spezifikation.md#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen),
[`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
[`SPEC-252`](../../../spec/spezifikation.md#6-externe-verträge),
[`SPEC-001`](../../../spec/spezifikation.md#spec-001--objektinstanz),
[`SPEC-002`](../../../spec/spezifikation.md#spec-002--schema-snapshot),
[`SPEC-028`](../../../spec/spezifikation.md#spec-028--konformitätsfixture),
[`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze),
[`SPEC-107`](../../../spec/spezifikation.md#spec-107--blf-modulmatrix),
[`SPEC-112`](../../../spec/spezifikation.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries),
[`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister),
[`SPEC-119`](../../../spec/spezifikation.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-120`](../../../spec/spezifikation.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-122`](../../../spec/spezifikation.md#spec-122--logische-komponenten),
[`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis),
[`SPEC-125`](../../../spec/spezifikation.md#spec-125--relationen-und-löschen),
[`SPEC-129`](../../../spec/spezifikation.md#spec-129--transportabbildung-der-fehlercodes),
[`SPEC-139`](../../../spec/spezifikation.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren),
[`SPEC-186`](../../../spec/spezifikation.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition),
[`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben),
[`SPEC-207`](../../../spec/spezifikation.md#3-defaults-und-konstanten),
[`SPEC-222`](../../../spec/spezifikation.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel),
[`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures)

## Kontext

[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) verlangt, dass die
Deklaration des Attributs am Typ (im Code der Anwendung) festlegt, ob der Wert eines Textattributs pseudonymisiert wird,
und zwar stabil (derselbe Klartext ergibt dasselbe Pseudonym) oder rückführbar. Bisher trug das System Attributwerte im
Klartext in Objektzustand, Versionshistorie, Ereignissen und Aufträgen; nur Audit, Logs und Telemetrie waren wertfrei
([`SPEC-123`](../../../spec/spezifikation.md#spec-123--audit-ereignis),
[`SPEC-128`](../../../spec/spezifikation.md#spec-128--logfelder)). Personenbezogene Attribute wie Anmeldename oder
E-Mail-Adresse ließen sich von außen nicht schützen, weil der Kern diese Orte selbst schreibt. Die
Datenschutz-Grundverordnung nennt die Pseudonymisierung (Art. 4 Nr. 5) als Begriff mit Zusatzinformationen, die
gesondert aufbewahrt und gesichert werden, als Maßnahme des Datenschutzes durch Technikgestaltung (Art. 25) und der
Sicherheit der Verarbeitung (Art. 32 Abs. 1 lit. a); die Randbedingung
[`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) verlangt die Orientierung
daran und an der BSI TR-02102-1 für jedes kryptographische Verfahren.

Randbedingungen: Die Pseudonymisierung muss in der Transaktion der Mutation entstehen, damit weder ein Teilzustand noch
ein Klartext-Fallback möglich ist ([ADR-0006](0006-transaktionale-outbox.md),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--embedded-betrieb-ohne-verteilte-infrastruktur)), und sie muss ohne
Kubernetes, Broker oder externen Dienst in der Embedded Runtime laufen. Der Kern bleibt IAM-frei
([ADR-0008](0008-generischer-framework-kern.md)); die Schlüssel bezieht das Framework über einen Port und verwahrt sie
nicht. Audit-Ereignisse tragen schon keine Attributwerte und bleiben unberührt
([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)). Ein Connector erhält nur das, was seine Abbildung
braucht ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung)), und Zielsysteme brauchen den Klartext etwa eines
Anmeldenamens. Die Regel-Engine ist deterministisch und ohne I/O
([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`SPEC-043`](../../../spec/spezifikation.md#spec-043--engine-limits)) und darf deshalb keinen Tresor befragen.

Entscheidungsdruck: Ohne eine Festlegung im Framework entstünde in jeder Anwendung eine eigene, nicht prüfbare Lösung,
und Versionshistorie, Outbox und Aufträge trügen weiter Klartext. Eine Fehlentscheidung betrifft die Schlüsselhaltung:
Ein verlorener Schlüssel macht Werte unwiederbringlich, ein kompromittierter hebt den Schutz auf.

## Entscheidung

Wir wählen **einen Port `Pseudonymizer` im Kern (Modul `blf-security`) mit zwei Arten je Attribut: stabil per
HMAC-SHA-256 mit Attributkontext und rückführbar per Zufallstoken mit gesiegeltem Tresor in derselben transaktionalen
Datenhaltung, mit Schlüsseln, die das Framework über einen Port bezieht und nicht verwahrt**
([`SPEC-235`](../../../spec/spezifikation.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
[`SPEC-236`](../../../spec/spezifikation.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor),
[`SPEC-237`](../../../spec/spezifikation.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym)).

1. **Eigenschaft und Wirkungsbereich.** Die Eigenschaft `pseudonymization` (`NONE`, `DETERMINISTIC`, `TOKENIZED`) wird
   am Feld des Typs mit `@Pseudonymized` deklariert und gehört damit zum unveränderlichen Snapshot; sie gilt nur für
   Textattribute. Objektzustand, Versionshistorie, Outbox-Payloads, persistierte Aufträge, Exporte, Replays und
   Testdaten tragen nur die Form; der Klartext existiert im Speicher der Operation und, bei `TOKENIZED`, gesiegelt im
   Tresor
   ([`SPEC-235`](../../../spec/spezifikation.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge)).
2. **Reihenfolge.** Die Schema-Validierung läuft am Klartext, danach wird pseudonymisiert, danach laufen die Regeln auf
   dem Zustand mit den Formen; fällt Schlüssel oder Tresor aus, scheitert die Mutation ohne Fallback
   ([`SPEC-235`](../../../spec/spezifikation.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
   [`SPEC-236`](../../../spec/spezifikation.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor)).
3. **Verfahren.** `DETERMINISTIC` ist HMAC-SHA-256 über Installation, Typ, Attribut und NFC-normalisierten Klartext mit
   längenpräfixierter Kodierung; `TOKENIZED` ist ein 256-Bit-Zufallstoken, dessen Klartext mit AES-256-GCM gesiegelt im
   Tresor liegt, gefunden über einen HMAC-Suchschlüssel, sodass derselbe Klartext im selben Kontext dasselbe Token
   ergibt ([`SPEC-237`](../../../spec/spezifikation.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym),
   [`SPEC-243`](../../../spec/spezifikation.md#3-defaults-und-konstanten) bis
   [`SPEC-246`](../../../spec/spezifikation.md#3-defaults-und-konstanten)).
4. **Regeln und Abfragen.** Regeln sehen ein pseudonymisiertes Attribut nur als Existenz und als Gleichheit mit einem
   Wert desselben Attributs; Abfragen sind auf Gleichheit über die Formen beschränkt; Teiltext, Bereich, Muster und
   Sortierung gibt es nicht
   ([`SPEC-238`](../../../spec/spezifikation.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen)).
5. **Rückführung.** Nur `TOKENIZED` ist rückführbar. Auf Anforderung braucht sie zwei verschiedene Principals, ist je
   Objekt, befristet und einmalig und wird je Phase auditiert; im Auftrag löst die Provisioning-Komponente die Attribute
   der Abbildung im Speicher des Versuchs auf, der Connector hält weder Schlüssel noch Tresor
   ([`SPEC-239`](../../../spec/spezifikation.md#spec-239--rückführung)).
6. **Löschen, Vernichten, Wechsel.** Das Löschen des Objekts gibt die Tresoreinträge frei; die Vernichtung eines
   Schlüssels macht seine Pseudonyme unbestätigbar bzw. unlesbar; die Änderung der Deklaration in einem neuen Release
   der Typen ist eine freigabepflichtige Migration mit Lauf, der Wechsel des Tresorschlüssels ein Lauf ohne Änderung des
   Objektzustands ([`SPEC-240`](../../../spec/spezifikation.md#spec-240--löschen-vernichten-und-restore),
   [`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel)).

Der Abgleich mit der Technischen Richtlinie führte zu zwei Anpassungen außerhalb dieser Entscheidung, die der Wortlaut
der TR-02102-1 (Version 2026-01) erzwang: RSA mit mindestens 3000 Bit und `RS256` nicht mehr in der Allowlist der
Tokenprüfung ([`SPEC-091`](../../../spec/spezifikation.md#spec-091--inbound-oidc-vertrauensgrenze),
[`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)).
Die Mindestlänge ist eine Angleichung an die Richtlinie; dass `RS256` später wieder zugelassen wurde, ist eine bewusste
Abweichung von ihr und steht in [ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md).

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Port mit HMAC (stabil) und Zufallstoken mit gesiegeltem Tresor (rückführbar), Schlüssel über einen Port (**gewählt**) | Pseudonym im Sinn von Art. 4 Nr. 5 DSGVO: Zusatzwissen (Schlüssel, Tresor) getrennt vom Objektzustand; Gleichheitsabfrage ohne Klartext; Rückführung nur über einen auditierten Pfad; Löschen je Person über die Tresoreinträge; HMAC-SHA-256 und AES-256-GCM sind in der TR-02102-1 gelistet (Abschnitte 3.1 und 5.2); läuft in der Embedded Runtime ohne zusätzliche Infrastruktur | Ein neuer Dauerbestandteil (Provider, Tresor, Läufe); ein stabiles Pseudonym lässt sich ohne den Klartext nicht in einen neuen Schlüssel überführen; die Gleichheit der Pseudonyme verrät Gleichheit der Werte (Häufigkeitsanalyse); Regeln können pseudonymisierte Werte nicht verarbeiten |
| B — Feldverschlüsselung des Werts im Objektzustand (AES-GCM mit Schlüssel über einen Port) | Reversibel ohne Tresor; ein Verfahren | Gleichheitsabfrage nur mit deterministischer Verschlüsselung, die Muster preisgibt, sonst gar nicht; jede Person trägt Chiffrat in Versionen, Ereignissen und Aufträgen, das Löschen je Person erfordert die Vernichtung des gemeinsamen Schlüssels; die IV-Verwaltung nach TR-02102-1 Abschnitt 3.1.2 (höchstens 2^32 Aufrufe je Schlüssel bei zufälligen IV) wäre je Wert zu führen; Schlüsselwechsel verlangt das Umschreiben aller Zustände |
| C — Hash des Werts ohne Schlüssel (SHA-256) | Einfach, ohne Schlüsselverwaltung, SHA-256 steht in Tabelle 4.1 der TR-02102-1 | Bei kleinem Wertebereich oder bekanntem Format durch Wörterbuch oder Durchprobieren umkehrbar: Es gibt kein Zusatzwissen, also kein Pseudonym im Sinn von Art. 4 Nr. 5 DSGVO; dieselbe Berechnung in jedem System erlaubt Verkettung über Systeme |
| D — Aufgabe der Anwendung ohne Unterstützung des Frameworks | Kein Code im Framework | Der Kern schreibt Objektzustand, Versionshistorie, Outbox und Aufträge selbst; von außen ist dort nichts ersetzbar. In jeder Anwendung entstünde eine andere Lösung, ohne gemeinsame Orakel, ohne Parität zwischen den Runtimes und ohne prüfbare Rückführung |
| E — Datenbank- oder Plattformverschlüsselung allein (Datenträger, Tablespace, Spalte durch die Datenbank) | Transparent für die Anwendung; Art. 32 Abs. 1 lit. a nennt die Verschlüsselung | Schützt gegen den Verlust von Datenträgern, nicht gegen Zugriff mit Datenbankrechten und nicht gegen Anwendungspfade; Ereignisse, Aufträge, Exporte und Replays tragen den Klartext; kein Zusatzwissen im Sinn der Pseudonymisierung; sie ergänzt die Entscheidung als Maßnahme des Betriebs, ersetzt sie nicht |
| F — Rückführung im Connector (der Connector hält Schlüssel und Tresorzugriff) | Der Klartext entsteht erst am Ziel | Jedes Connector-Artefakt bekäme Schlüssel und Tresor und damit eine breite Angriffsfläche; der Connector-Vertrag und das Modulgraph-Gate ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) sperren Abhängigkeiten des Connectors auf Fachmodule und Schlüssel; die Rechtegrenze der Abbildung wäre nicht an einer Stelle durchgesetzt |

## Konsequenzen

- Positiv: Objektzustand, Versionshistorie, Ereignisse, Aufträge, Exporte und Replays tragen für konfigurierte Attribute
  nur Formen; die Gleichheitsabfrage bleibt ohne Klartext möglich; die Rückführung ist nur berechtigt möglich und
  auditiert, ihr Pfad im Auftrag ist auf die Attribute der Abbildung begrenzt.
- Positiv: Der Kern und die Embedded Runtime brauchen nur die Kryptographie des JDK und den Port zur
  Schlüsselverwaltung; der Tresor liegt in der Datenhaltung der Installation und entsteht und vergeht mit der Mutation.
- Negativ: Ein stabiles Pseudonym lässt sich ohne den Klartext nicht rotieren
  ([`SPEC-241`](../../../spec/spezifikation.md#spec-241--änderung-der-definition-migrationsläufe-und-schlüsselwechsel)
  Nr. 4): Ein neuer Schlüssel gilt für neue Pseudonyme, die alten bleiben unter ihrem Schlüssel abfragbar, und nach der
  Vernichtung des alten Schlüssels sind sie nicht mehr bestätigbar. Rückführbare Pseudonyme sind rotierbar, weil der
  Tresor den Klartext hält.
- Negativ: Die Gleichheit der Pseudonyme zeigt Gleichheit der Werte innerhalb eines Attributkontexts
  (Häufigkeitsanalyse, Korrelation zwischen Objekten); wer Datenhaltung und Schlüssel zugleich beherrscht, kann
  Kandidatenwerte bestätigen und rückführbare Werte öffnen; das steht als Restrisiko in `THR-028` und `THR-029`
  ([`SPEC-113`](../../../spec/spezifikation.md#spec-113--stride-risikoregister)).
- Negativ: Regeln können einen pseudonymisierten Wert nur auf Existenz und Gleichheit prüfen; ein berechnetes Attribut
  (etwa ein Anzeigename aus Vor- und Nachname) kann kein pseudonymisiertes Attribut verwenden, und eine Invariante auf
  dem Klartext ist als Wertebereich zu formulieren.
- Negativ: Verlust oder Vernichtung eines Schlüssels ist nicht umkehrbar (`THR-030`); die Verwahrung und Sicherung der
  Schlüssel verantwortet der Betreiber der Installation
  ([`SPEC-202`](../../../spec/spezifikation.md#spec-202--rollen-und-freigaben) Nr. 9). Die Vernichtung wirkt auf alle
  Pseudonyme eines Schlüssels, nicht auf eine Person; die Löschung einer Person bleibt das Löschen ihres Objekts.
- Negativ: Der Zähler der Siegelungen (höchstens 2^32 je Schlüssel) ist eine Pflicht des Providers; die TR-02102-1 macht
  diese Grenze für zufällige 96-Bit-IV bei GCM verbindlich.
- Negativ: Zufallsquelle, TLS-Parameter und die Signaturverfahren der Release-Artefakte sind in der Spezifikation nicht
  gegen die TR-02102-1 belegt (Zeilen `gegen die TR zu prüfen` in
  [`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1))
  und vor der Abnahme zu schließen.
- Annahmen dieser Entscheidung, die der Auftraggeber bestätigt, ehe die ADR `Accepted` wird: Pseudonymisierbar sind nur
  Textattribute; zulässige Änderungen der Deklaration sind `NONE` nach `DETERMINISTIC`, `NONE` nach `TOKENIZED` und
  `TOKENIZED` nach `DETERMINISTIC` (keine Rückstellung auf Klartext); die Gültigkeit einer Freigabe der Rückführung
  beträgt eine Stunde und gilt für ein Objekt; die Zwecke der Rückführung sind ein geschlossener Code ohne Freitext;
  Unicode-Normalform NFC ohne Faltung der Groß- und Kleinschreibung.
- Folgepflicht: Das Framework bezieht die Schlüssel über den Port `PseudonymKeyProvider` und den Tresor über eine eigene
  Datenbankrolle; Verwahrung, Einführung, Ruhestellung, Widerruf und Vernichtung der Schlüssel liegen außerhalb des
  Frameworks beim Betreiber der Installation; die Berechtigungen `pseudonym.reidentify.request`,
  `pseudonym.reidentify.approve`, `pseudonym.reidentify.target` und `schema.pseudonymization.approve` teilt die Policy
  der Installation zu.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/spezifikation.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Pseudonymisierungs-E2E mit Test-Schlüsseln und steuerbarer Uhr | `PSEUDO-E2E-001` bis `PSEUDO-E2E-013` laufen in der Embedded Runtime und in jedem ausgelieferten Betriebsadapter; der Payload-Scanner findet den Klartext nirgends außerhalb des gesiegelten Tresors; ein fehlender oder nicht ausführbarer Pflichtfall ist Exit 1 bzw. 2 ([`SPEC-242`](../../../spec/spezifikation.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates)) | `make pseudonymization-e2e-embedded`, `make pseudonymization-e2e-distributed` |
| Berichtsprüfung | Der Bericht trägt `pseudonymizationCoverage` mit allen Szenario-IDs je Runtime und `keySource = TEST_KEYS`; ein fehlendes Feld oder eine fehlende ID bricht den Lauf mit Exit 2 | `make pseudonymization-e2e-report` |
| Security-Negativtests | `SEC-23` (Offenlegung, Wörterbuchangriff, Kontexttrennung), `SEC-24` (Missbrauch der Rückführung) und `SEC-25` (Ausfall, Kompromittierung, Vernichtung) bestehen in beiden Runtimes ([`SPEC-057`](../../../spec/spezifikation.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Architekturtest ([ADR-0014](0014-solid-und-architecture-fitness-functions.md)) | `ARCH-NEG-11`: Kein Connector-Artefakt, kein IAM-Domänenmodul und kein Lesepfad außerhalb von `ARC-061` greift auf `PseudonymKeyProvider` oder `PseudonymVault` zu; der Kern bleibt IAM-frei ([`SPEC-082`](../../../spec/spezifikation.md#spec-082--negative-architecture-fixtures), `ARCH-NEG-09`) | `make architecture-check` |
| Port-Contract-Fixtures | Provider und Tresor-Adapter bestehen die Fehlerfälle `PSEUDONYMIZATION_UNAVAILABLE`, die Siegelungsgrenze und die Schlüssellänge ([`SPEC-236`](../../../spec/spezifikation.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor), [`SPEC-244`](../../../spec/spezifikation.md#3-defaults-und-konstanten)) | `make conformance-check` |
| Review des Abgleichs | Jedes im System festgelegte kryptographische Verfahren trägt eine Zeile in [`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1), jede Zeile die gelesene Fassung der TR; die Prüfung ist ein Review im Security-Review-Prozess ([`SPEC-114`](../../../spec/spezifikation.md#spec-114--security-review-prozess)), kein eigenes Gate | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Datenschutzbeauftragte des Auftraggebers die Wirkung der Vernichtung eines Schlüssels nicht als ausreichend
  einordnet oder der Auftraggeber weitere Datentypen als Text, die Rückstellung auf Klartext oder eine Rotation stabiler
  Pseudonyme verlangt ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
  ändert sich);
- eine neue Fassung der TR-02102-1 HMAC-SHA-256, AES-256-GCM oder die Parameter dieser Entscheidung nicht mehr empfiehlt
  oder eine Zeile `gegen die TR zu prüfen` in
  [`SPEC-251`](../../../spec/spezifikation.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)
  ein Ergebnis `abweichend` erhält;
- `SEC-23` oder `PSEUDO-E2E-001` bis `PSEUDO-E2E-013` einen Klartext außerhalb des Tresors oder eine Übereinstimmung
  ohne Schlüssel findet;
- die Leistungsmessung
  ([`SPEC-203`](../../../spec/spezifikation.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) mit
  pseudonymisierten Attributen die Zielwerte von [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance)
  verfehlt, deren Ursache in Provider- oder Tresoraufrufen liegt (Messgröße: p95 der Mutation);
- eine Installation die Siegelungsgrenze von 2^32 je Schlüssel in zwei aufeinanderfolgenden Releases im Probebetrieb zu
  mehr als der Hälfte ausschöpft.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-22 | Proposed | — |
