# ADR-0027: Pseudonymisierung im Framework

**Status:** Accepted

**Datum:** 2026-12-02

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
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur),
[ADR-0002](0002-code-first-objektmodell.md), [ADR-0006](0006-transaktionale-outbox.md),
[ADR-0008](0008-generischer-framework-kern.md),
[ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
[ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0026](0026-lebenszyklus-der-identitaet.md),
[ADR-0048](0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)

**Schärft:** [`ARC-061`](../../../spec/architecture.md#1-komponenten-übersicht),
[`ARC-062`](../../../spec/architecture.md#3-externe-abhängigkeiten),
[`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
[`SPEC-236`](../../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor),
[`SPEC-237`](../../../spec/specification.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym),
[`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen),
[`SPEC-239`](../../../spec/specification.md#spec-239--rückführung),
[`SPEC-240`](../../../spec/specification.md#spec-240--löschen-vernichten-und-restore),
[`SPEC-241`](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung),
[`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates),
[`SPEC-243`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-244`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-245`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-246`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-247`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-248`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-249`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-250`](../../../spec/specification.md#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen),
[`SPEC-251`](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1),
[`SPEC-252`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-287`](../../../spec/specification.md#6-externe-verträge),
[`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei),
[`SPEC-001`](../../../spec/specification.md#spec-001--objektinstanz),
[`SPEC-002`](../../../spec/specification.md#spec-002--schema-snapshot),
[`SPEC-028`](../../../spec/specification.md#spec-028--konformitätsfixture),
[`SPEC-107`](../../../spec/specification.md#spec-107--blf-modulmatrix),
[`SPEC-112`](../../../spec/specification.md#spec-112--threat-model-scope-assets-datenflüsse-und-trust-boundaries),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`SPEC-119`](../../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen),
[`SPEC-120`](../../../spec/specification.md#spec-120--fehlercodes-zu-den-negative-kriterien-des-lastenhefts),
[`SPEC-122`](../../../spec/specification.md#spec-122--logische-komponenten),
[`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-125`](../../../spec/specification.md#spec-125--relationen-und-löschen),
[`SPEC-129`](../../../spec/specification.md#spec-129--transportabbildung-der-fehlercodes),
[`SPEC-139`](../../../spec/specification.md#spec-139--fehlerklassen-und-ursachencodes-der-connectoren),
[`SPEC-186`](../../../spec/specification.md#spec-186--geschlossene-mengen-der-regelsprache-und-der-prozessdefinition),
[`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben),
[`SPEC-207`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-222`](../../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-383`](../../../spec/specification.md#spec-383--aktionen),
[`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt),
[`SPEC-484`](../../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung),
[`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung),
[`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt),
[`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema),
[`SPEC-495`](../../../spec/specification.md#3-defaults-und-konstanten),
[`SPEC-496`](../../../spec/specification.md#6-externe-verträge)

## Kontext

[`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) verlangt, dass die
Deklaration des Attributs am Typ (im Code der Anwendung) festlegt, ob der Wert eines Textattributs pseudonymisiert wird,
und zwar stabil (derselbe Klartext ergibt dasselbe Pseudonym) oder rückführbar. Der Kern schreibt Attributwerte selbst
in Objektzustand, Versionshistorie und Aufträge; wertfrei sind Ereignisse
([`SPEC-465`](../../../spec/specification.md#spec-465--domain-events-umschlag-und-inhalt)), Audit, Logs und Telemetrie
([`SPEC-123`](../../../spec/specification.md#spec-123--audit-ereignis),
[`SPEC-128`](../../../spec/specification.md#spec-128--logfelder)). Personenbezogene Attribute wie Anmeldename oder
E-Mail-Adresse ließen sich von außen nicht schützen, weil der Kern diese Orte selbst schreibt. Die
Datenschutz-Grundverordnung nennt die Pseudonymisierung (Art. 4 Nr. 5) als Begriff mit Zusatzinformationen, die
gesondert aufbewahrt und gesichert werden, als Maßnahme des Datenschutzes durch Technikgestaltung (Art. 25) und der
Sicherheit der Verarbeitung (Art. 32 Abs. 1 lit. a); die Randbedingung
[`LH-RB-14`](../../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben) verlangt die Orientierung
daran und an der BSI TR-02102-1 für jedes kryptographische Verfahren.

Randbedingungen: Die Pseudonymisierung muss in der Transaktion der Mutation entstehen, damit weder ein Teilzustand noch
ein Klartext-Fallback möglich ist ([ADR-0006](0006-transaktionale-outbox.md),
[`LH-FA-10`](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[`LH-QA-09`](../../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur)), und sie
muss ohne Kubernetes, Broker oder externen Dienst laufen. Der Kern bleibt IAM-frei
([ADR-0008](0008-generischer-framework-kern.md)); die Schlüssel bezieht das Framework über einen Port und verwahrt sie
nicht. Audit-Ereignisse tragen schon keine Attributwerte und bleiben unberührt
([ADR-0023](0023-audit-aufbewahrung-und-manipulationserkennung.md)). Ein Connector erhält nur das, was seine Abbildung
braucht ([ADR-0018](0018-provisionierungsziele-connector-vertrag.md),
[`LH-FA-05`](../../../spec/lastenheft.md#lh-fa-05--provisionierung)), und Zielsysteme brauchen den Klartext etwa eines
Anmeldenamens. Die Regel-Engine ist deterministisch und ohne I/O
([`LH-FA-12`](../../../spec/lastenheft.md#lh-fa-12--zentrale-verwaltung-und-nachvollziehbarkeit-der-geschäftslogik),
[`SPEC-043`](../../../spec/specification.md#spec-043--engine-limits)) und darf deshalb keinen Tresor befragen.

Entscheidungsdruck: Ohne eine Festlegung im Framework entstünde in jeder Anwendung eine eigene, nicht prüfbare Lösung,
und Versionshistorie und Aufträge trügen weiter Klartext. Eine Fehlentscheidung betrifft die Schlüsselhaltung:
Ein verlorener Schlüssel macht Werte unwiederbringlich, ein kompromittierter hebt den Schutz auf.

**Belege.** Die Quellen des Abgleichs mit der DSGVO und den Grundschutz-Bausteinen
([`SPEC-250`](../../../spec/specification.md#spec-250--abgleich-mit-der-dsgvo-und-den-bsi-bausteinen)) sind am
2026-11-22 gelesen; eine erneute Abfrage liegt nicht vor.

| Aussage | Quelle und Stelle | Abruf bzw. gelesen am | Beleg |
|---|---|---|---|
| Das IT-Grundschutz-Kompendium Edition 2023 ist die aktuelle Ausgabe; die PDFs tragen kein Ausgabedatum | bsi.bund.de, Seite „IT-Grundschutz-Bausteine (Edition 2023)“ | 2026-11-22 | — |
| Die Bausteine ORP.4, OPS.1.1.5 und CON.2 sind vollständig gelesen | Kompendium Edition 2023, Bausteine als PDF von bsi.bund.de | 2026-11-22 | — |
| Die Datenschutz-Grundverordnung (Verordnung (EU) 2016/679) ist mit Art. 4 Nr. 5, 5, 17, 25 und 32 im Wortlaut der deutschen Fassung gelesen, mit der konsolidierten Fassung 02016R0679-20160504 | Amt für Veröffentlichungen der EU (EUR-Lex), CELEX 32016R0679 und konsolidierte Fassung 02016R0679-20160504 | 2026-11-22 | — |

## Entscheidung

Wir wählen **einen Port `Pseudonymizer` im Kern (Modul `blf-security`) mit zwei Arten je Attribut: stabil per
HMAC-SHA-256 mit Attributkontext und rückführbar per Zufallstoken mit gesiegeltem Tresor in derselben transaktionalen
Datenhaltung, mit Schlüsseln, die das Framework über einen Port bezieht und nicht verwahrt**
([`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge),
[`SPEC-236`](../../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor),
[`SPEC-237`](../../../spec/specification.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym)).

1. **Eigenschaft und Wirkungsbereich.** Die Eigenschaft `pseudonymization` (`NONE`, `DETERMINISTIC`, `TOKENIZED`) wird
   am Feld des Typs mit `@Pseudonymized` deklariert und gehört damit zum unveränderlichen Snapshot; sie gilt nur für
   Textattribute. Objektzustand, Versionshistorie, persistierte Aufträge und Exporte tragen nur die Form; Ereignisse
   tragen weder Wert noch Form ([ADR-0006](0006-transaktionale-outbox.md)); Audit, Logs, Telemetrie,
   Entscheidungsnachweise und Fehlerantworten tragen weder Klartext noch Form; der Klartext existiert im Speicher der
   Operation und, bei `TOKENIZED`, gesiegelt im Tresor, festgelegt in
   [`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge).
2. **Reihenfolge.** Die Schema-Validierung läuft am Klartext, danach wird pseudonymisiert, danach laufen die Regeln auf
   dem Zustand mit den Formen; fällt Schlüssel oder Tresor aus, scheitert die Mutation ohne Fallback,
   nach
   [`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge)
   und [`SPEC-236`](../../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor).
3. **Verfahren.** `DETERMINISTIC` ist HMAC-SHA-256 über Mandant, Typ, Attribut und NFC-normalisierten Klartext mit
   längenpräfixierter Kodierung; `TOKENIZED` ist ein 256-Bit-Zufallstoken, dessen Klartext mit AES-256-GCM gesiegelt im
   Tresor liegt, gefunden über HMAC-Suchschlüssel unter jedem lesbaren `MAC`-Schlüssel, sodass derselbe Klartext im
   selben Kontext dasselbe Token ergibt, auch während Instanzen verschiedene `MAC`-Schlüssel als aktive führen
   ([`SPEC-237`](../../../spec/specification.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym),
   [`SPEC-243`](../../../spec/specification.md#3-defaults-und-konstanten) bis
   [`SPEC-246`](../../../spec/specification.md#3-defaults-und-konstanten)). Jeder Mandant hat einen eigenen
   Schlüsselsatz (`MAC`, `VAULT`) und einen eigenen Tresor; derselbe Klartext ergibt in zwei Mandanten verschiedene
   Pseudonyme ([ADR-0022](0022-mandantenfaehigkeit-gemeinsame-tabellen.md)).
4. **Regeln und Abfragen.** Regeln sehen ein pseudonymisiertes Attribut nur als Existenz und als Gleichheit mit einem
   Wert desselben Attributs; Abfragen sind auf die Gleichheitsauswahl über die Formen beschränkt
   ([`SPEC-287`](../../../spec/specification.md#6-externe-verträge),
   [`SPEC-496`](../../../spec/specification.md#6-externe-verträge)); Teiltext, Bereich, Muster und Sortierung gibt es
   nicht ([`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen)).
5. **Gleichheit über einen Schlüsselwechsel.** Zu jedem Wert eines stabilen Attributs speichert das Framework in der
   Transaktion der Mutation die Gleichheitsformen: die Form desselben Klartexts unter jedem lesbaren `MAC`-Schlüssel, in
   einer Formtabelle je Attribut mit einem Index auf der Form, eindeutig bei `@Unique`
   ([`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge)
   Nr. 7, [`SPEC-256`](../../../spec/specification.md#spec-256--persistenzschema-ableitung-der-schemadatei) Nr. 9).
   Gleichheitsauswahl, Vergleich in Regeln und Eindeutigkeit prüfen gegen diese Formen; solange ein früherer Schlüssel
   lesbar ist, bleiben Gleichheit und Eindeutigkeit über Pseudonyme unter altem und neuem Schlüssel entscheidbar, auch
   bei zwei gleichzeitigen Anlagen im Moment des Wechsels. Voraussetzung ist, dass ein neuer Schlüssel auf allen
   Instanzen lesbar ist, bevor er auf einer aktiv wird; einer Instanz, der ein schon gebrauchter Schlüssel fehlt,
   scheitern Mutationen; ein bloß eingeführter hält keine an. Der Lauf des Tresors entfernt allein Suchschlüssel
   vernichteter Schlüssel, sodass auch eine Instanz mit älterer Sicht keinen noch gültigen entfernt. Lesbar ist jeder
   `MAC`-Schlüssel, den der Port ohne Vernichtung nennt, auch ein widerrufener oder kompromittierter; ein solcher ist
   nie aktiv ([`SPEC-236`](../../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor) Nr. 3
   a)). Nach der Vernichtung eines Schlüssels entfernt ein Lauf `PURGE_KEY_FORMS` seine Formen.
6. **Rückführung.** Nur `TOKENIZED` ist rückführbar. Auf Anforderung eines Principals braucht sie die Freigabe durch
   einen anderen; ist die Identitätsverwaltung eingebunden, ist die Freigabe eine entscheidende Handlung, und beide sind
   auch nicht dieselbe Person
   ([`SPEC-348`](../../../spec/specification.md#spec-348--entscheidende-handlungen-und-dieselbe-person)). Sie ist je
   Objekt, befristet und einmalig und wird je Phase auditiert; im Auftrag löst die Provisioning-Komponente die Attribute
   der Abbildung im Speicher des Versuchs auf, der Connector hält weder Schlüssel noch Tresor; der Lauf des Wechsels des
   Tresorschlüssels (`REKEY_VAULT`) ist der dritte Empfänger, getragen von dem am Bestand des Ports erkannten Wechsel
   des Schlüssels; er wird mit Anzahl auditiert, mit einem Ereignis je Lauf des Auftrags, nicht je Rückführung. Ein Lauf
   reicht vom Start oder von der Wiederaufnahme aus `QUARANTINED` bis `COMPLETED` oder `QUARANTINED`; die Anzahlen aller
   Läufe eines abgeschlossenen Auftrags ergeben zusammen die Zahl seiner Objekte
   ([`SPEC-239`](../../../spec/specification.md#spec-239--rückführung) Nr. 7).
7. **Löschen, Vernichten, Wechsel.** Das Löschen des Objekts gibt die Tresoreinträge frei; die Vernichtung eines
   Schlüssels macht seine Pseudonyme unbestätigbar bzw. unlesbar; die Änderung der Deklaration eines bestehenden
   Attributs in einem neuen Release der Typen stellt keinen Bestand um, das Framework führt dafür keinen
   Migrationsauftrag aus, der Wechsel des Tresorschlüssels ist ein Lauf ohne Änderung des Objektzustands
   ([`SPEC-240`](../../../spec/specification.md#spec-240--löschen-vernichten-und-restore),
   [`SPEC-241`](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung)).
8. **Gleichheitsauswahl als eigenes Recht.** Über ein pseudonymisiertes Attribut wählt nur aus, wem die Policy
   `pseudonym.query` ausdrücklich erlaubt; Leserechte genügen nicht. Jeder Aufruf, auch jede Folgeseite, und jede
   Abweisung ist ein Audit-Ereignis ohne Wert, Form und Treffer; ausgenommen sind die Abweisungen ohne Wirkung vor
   jedem Datenzugriff (`NOT_INITIALIZED`, die Form der `correlationId`) und der Ausfall der Datenhaltung. Ohne den
   Commit des Ereignisses gibt es keine Treffer
   ([`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen) Nr. 3
   e)). Den Suchwert nimmt eine Schnittstelle allein im Anfragerumpf an, weil Adressen in Protokollen liegen, die das
   Framework nicht führt. Dasselbe gilt, wenn ein Aufrufer `validate` oder `evaluate` selbst einen Wert eines
   pseudonymisierten Attributs vorgibt, den eine Regel vergleicht: Auch das bestätigt Kandidaten
   ([`SPEC-456`](../../../spec/specification.md#spec-456--eingaben-und-ergebnisse-der-laufzeit-decision-trace) Nr. 6).
9. **Zwei Driving Ports.** `ReidentificationPort` führt Anforderung, Entscheidung und Ausführung; die Ausführung trägt
   keine `commandId`, weil der Klartext nie aufgezeichnet wird, und eine verlorene Antwort braucht eine neue
   Anforderung. `PseudonymizationRunPort` listet und liest Läufe mit `pseudonymization.run.read` und nimmt einen Lauf
   aus der Quarantäne mit `pseudonymization.run.resume` wieder auf, was keine entscheidende Handlung ist. Beide liegen
   in `blf-api`, ihre Umsetzung in `blf-security`, und beide sind ohne Identitätsverwaltung nutzbar
   ([`SPEC-484`](../../../spec/specification.md#spec-484--ports-der-rückführung-und-der-läufe-der-pseudonymisierung)).
10. **Schlüsselbestand und Vernichtung.** Der Port der Schlüssel nennt Bestand und Zustand jedes Schlüssels eines
    Mandanten; Änderungen erkennt das Framework selbst am Vergleich mit dem zuletzt erfassten Stand, statt auf eine
    Meldung des Providers zu bauen. Der erfasste Stand wächst allein, sodass Instanzen mit verschiedenen Sichten ihn
    nicht hin und her schreiben. Beim Löschen eines Mandanten verlangt es die Vernichtung über den Port; eine
    Umsetzung darf melden, dass der Betreiber vernichtet und bestätigt, und bis dahin gilt der Mandant nicht als
    gelöscht. Gesiegelt wird allein unter dem erfassten Siegelschlüssel, den eine gesperrte Zeile je Mandant hält, und
    ein wiederverwendeter Eintrag unter einem anderen wird dabei neu gesiegelt: So entsteht nach dem Wechsel kein
    Eintrag mehr unter dem früheren, und er lässt sich nach den Läufen ohne Verlust vernichten. Der Preis ist, dass beim
    Wechsel eine Instanz mit abweichender Sicht keine rückführbaren Werte ablegt. Ein Scheitern der abweichenden Instanz
    allein genügte nicht, weil laufende Transaktionen und Verweise auf noch nicht verarbeitete Einträge offen blieben
    ([`SPEC-236`](../../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor),
    [`SPEC-301`](../../../spec/specification.md#spec-301--mandantenverwaltung) Nr. 5 e)).
11. **Keine Wege am Schutz vorbei.** Aus einem pseudonymisierten Attribut entsteht weder Abgleichsmerkmal noch externe
    Kennung noch Name eines Zielobjekts, ohne Abweichung
    ([`SPEC-452`](../../../spec/specification.md#spec-452--abbildung-eines-ziels-schema) Nr. 2 j)), und der Policy-Port
    erhält zu einem noch nicht gespeicherten Wert weder Klartext noch Form
    ([`SPEC-382`](../../../spec/specification.md#spec-382--policy-port-und-autorisierungsschritt) Nr. 1 h)).

Diese Entscheidung legt die Verfahren der Pseudonymisierung fest. Die Verfahren der Tokenprüfung (Allowlist und
RSA-Mindestlänge) gehören nicht dazu; ihre Abweichung von der Richtlinie steht in
[ADR-0029](0029-zulassung-von-rs256-trotz-tr-02102-1.md).

Teilentscheidung: Wie bleiben Gleichheit und Eindeutigkeit stabiler Pseudonyme über einen Wechsel des `MAC`-Schlüssels
entscheidbar?

| Option | Pro | Contra |
|---|---|---|
| **A — Gleichheitsformen unter jedem lesbaren Schlüssel je Wert speichern (gewählt)** | Gleichheitsauswahl, Regeln und `@Unique` entscheiden über alte und neue Formen, auch bei zwei gleichzeitigen Anlagen im Moment des Wechsels (Eindeutigkeit über den Index der Formtabelle); kein Klartext nötig, weil die Formen bei der Mutation entstehen, die ihn hat | Je lesbarem Schlüssel eine Zeile mehr je Wert; eine Tabelle je stabilem Attribut; ein Objekt, das seit dem Wechsel nicht geändert wurde, hat keine Form unter dem neuen Schlüssel: Nach der Vernichtung des alten ist es nicht mehr auffindbar und nimmt nicht mehr an der Eindeutigkeit teil, ein weiteres Objekt mit seinem Klartext wird dann angenommen; ein Lauf zum Entfernen der Formen eines vernichteten Schlüssels |
| B — Nur die Form unter dem aktiven Schlüssel speichern, Suche über die Formen aller lesbaren Schlüssel | Kein zusätzlicher Speicher | Zwei Werte mit Formen unter verschiedenen Schlüsseln sind in Regeln nicht vergleichbar; zwei gleichzeitige Anlagen desselben Klartexts unter altem und neuem Schlüssel verletzen `@Unique` unerkannt; verfehlt [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) |
| C — Beim Wechsel alle Formen unter den neuen Schlüssel überführen | Eine Form je Wert, keine Formtabelle | Ein stabiles Pseudonym lässt sich ohne den Klartext nicht überführen; der Klartext ist nicht gespeichert, ein Lauf dafür ist nicht möglich |
| D — Einen Wechsel des `MAC`-Schlüssels nicht zulassen | Keine Mehrdeutigkeit der Formen | Ein kompromittierter Schlüssel bliebe in Gebrauch; [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) verlangt den Wechsel |

Teilentscheidung: Wer darf über ein pseudonymisiertes Attribut nach Gleichheit auswählen?

| Option | Pro | Contra |
|---|---|---|
| **A — Eigene Berechtigung `pseudonym.query` mit Audit je Aufruf (gewählt)** | Wer lesen darf, kann nicht ohne Weiteres Klartexte raten; jeder Versuch ist nachvollziehbar | Eine Regel mehr im Modell; ein Audit-Ereignis je Seite; die Zahl der Kandidaten bleibt unbegrenzt |
| B — Leserechte am Typ und Attribut genügen | Keine zusätzliche Einrichtung | Jeder Leser kann Kandidatenwerte bestätigen, ohne Spur |
| C — Zusätzlich eine Mengengrenze je Principal und Zeitraum | Begrenzt das Raten | Zähler mit Zustand je Principal in jeder Instanz; eine Grenze ohne Anforderung, die berechtigte Läufe träfe |
| D — Keine Gleichheitsauswahl über pseudonymisierte Attribute | Kein Orakel an der Abfrage | Das Auffinden eines Objekts zu einem bekannten Wert entfiele |

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Port mit HMAC (stabil) und Zufallstoken mit gesiegeltem Tresor (rückführbar), Schlüssel über einen Port (**gewählt**) | Pseudonym im Sinn von Art. 4 Nr. 5 DSGVO: Zusatzwissen (Schlüssel, Tresor) getrennt vom Objektzustand; Gleichheitsabfrage ohne Klartext; Rückführung nur über einen auditierten Pfad; Löschen je Person über die Tresoreinträge; HMAC-SHA-256 und AES-256-GCM sind in der TR-02102-1 gelistet (Abschnitte 3.1 und 5.2); läuft ohne zusätzliche Infrastruktur | Ein neuer Dauerbestandteil (Provider, Tresor, Läufe); ein stabiles Pseudonym lässt sich ohne den Klartext nicht in einen neuen Schlüssel überführen; die Gleichheit der Pseudonyme verrät Gleichheit der Werte (Häufigkeitsanalyse); Regeln können pseudonymisierte Werte nicht verarbeiten |
| B — Feldverschlüsselung des Werts im Objektzustand (AES-GCM mit Schlüssel über einen Port) | Reversibel ohne Tresor; ein Verfahren | Gleichheitsabfrage nur mit deterministischer Verschlüsselung, die Muster preisgibt, sonst gar nicht; jede Person trägt Chiffrat in Versionen und Aufträgen, das Löschen je Person erfordert die Vernichtung des gemeinsamen Schlüssels; die IV-Verwaltung nach TR-02102-1 Abschnitt 3.1.2 (höchstens 2^32 Aufrufe je Schlüssel bei zufälligen IV) wäre je Wert zu führen; Schlüsselwechsel verlangt das Umschreiben aller Zustände |
| C — Hash des Werts ohne Schlüssel (SHA-256) | Einfach, ohne Schlüsselverwaltung, SHA-256 steht in Tabelle 4.1 der TR-02102-1 | Bei kleinem Wertebereich oder bekanntem Format durch Wörterbuch oder Durchprobieren umkehrbar: Es gibt kein Zusatzwissen, also kein Pseudonym im Sinn von Art. 4 Nr. 5 DSGVO; dieselbe Berechnung in jedem System erlaubt Verkettung über Systeme |
| D — Aufgabe der Anwendung ohne Unterstützung des Frameworks | Kein Code im Framework | Der Kern schreibt Objektzustand, Versionshistorie und Aufträge selbst; von außen ist dort nichts ersetzbar. In jeder Anwendung entstünde eine andere Lösung, ohne gemeinsame Orakel, ohne Parität zwischen den Kompositionen und ohne prüfbare Rückführung |
| E — Datenbank- oder Plattformverschlüsselung allein (Datenträger, Tablespace, Spalte durch die Datenbank) | Transparent für die Anwendung; Art. 32 Abs. 1 lit. a nennt die Verschlüsselung | Schützt gegen den Verlust von Datenträgern, nicht gegen Zugriff mit Datenbankrechten und nicht gegen Anwendungspfade; Versionen, Aufträge und Exporte tragen den Klartext; kein Zusatzwissen im Sinn der Pseudonymisierung; sie ergänzt die Entscheidung als Maßnahme des Betriebs, ersetzt sie nicht |
| F — Rückführung im Connector (der Connector hält Schlüssel und Tresorzugriff) | Der Klartext entsteht erst am Ziel | Jedes Connector-Artefakt bekäme Schlüssel und Tresor und damit eine breite Angriffsfläche; der Connector-Vertrag ([`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien) Nr. 1) und die Allowlists der Build-Dateien unter [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) sperren Kanten des Connectors auf Fachmodule, den Zugriff auf Schlüssel und Tresor über einen veröffentlichten Port hält kein Gate (Konsequenzen); die Rechtegrenze der Abbildung wäre nicht an einer Stelle durchgesetzt |

Teilentscheidung: Wer vernichtet die Schlüssel eines gelöschten Mandanten, und woran sieht das Framework das?

| Option | Pro | Contra |
|---|---|---|
| **A — Operation am Port, die vernichtet oder meldet, dass der Betreiber vernichtet und bestätigt (gewählt)** | Die zugesagte Vernichtung ist prüfbar; eine Verwahrung mit Handarbeit bleibt möglich | Ein Mandant bleibt in der Löschung, solange die Bestätigung fehlt |
| B — Der Betreiber vernichtet außerhalb, ohne Rückmeldung | Kein Port | Der Mandant gälte als gelöscht, während seine Schlüssel ohne Signal bestehen |
| C — Der Port vernichtet immer selbst | Eine Bedeutung der Antwort | Verwahrungen, deren Vernichtung ein Mensch auslöst, ließen sich nicht anbinden |

## Konsequenzen

- Positiv: Objektzustand, Versionshistorie, Aufträge und Exporte tragen für konfigurierte Attribute nur Formen; die
  Gleichheitsabfrage bleibt ohne Klartext möglich; die Rückführung ist nur berechtigt möglich und auditiert, ihr Pfad im
  Auftrag ist auf die Attribute der Abbildung begrenzt.
- Positiv: Der Kern braucht nur die Kryptographie des JDK und den Port zur
  Schlüsselverwaltung; der Tresor eines Mandanten liegt in der Datenhaltung der Installation und entsteht und vergeht
  mit der Mutation.
- Negativ: Ein stabiles Pseudonym lässt sich ohne den Klartext nicht rotieren
  ([`SPEC-241`](../../../spec/specification.md#spec-241--schlüsselwechsel-und-läufe-der-pseudonymisierung)
  Nr. 3): Ein neuer Schlüssel gilt für neue Pseudonyme, die alten bleiben unter ihrem Schlüssel abfragbar, und nach der
  Vernichtung des alten Schlüssels sind sie nicht mehr bestätigbar. Rückführbare Pseudonyme sind rotierbar, weil der
  Tresor den Klartext hält.
- Negativ: Die Gleichheitsformen kosten je lesbarem `MAC`-Schlüssel eine Zeile je Wert eines stabilen Attributs und
  einen Index; mit der Zahl lesbarer Schlüssel wächst der Aufwand jeder Mutation. Ein Objekt, das seit dem Wechsel
  nicht geändert wurde, hat nur Formen unter den älteren Schlüsseln. Nach deren Vernichtung ist es über die
  Gleichheitsauswahl nicht mehr auffindbar und nimmt nicht mehr an der Eindeutigkeit teil: Ein weiteres Objekt mit
  seinem Klartext wird angenommen, und bei `@Unique` entsteht ein Duplikat
  ([`SPEC-235`](../../../spec/specification.md#spec-235--pseudonymisierung-eigenschaft-wirkungsbereich-und-reihenfolge)
  Nr. 7 d)). Eine Form unter dem neuen Schlüssel entsteht nur mit einer Mutation, die den Klartext liefert.
- Negativ: Ein widerrufener oder kompromittierter `MAC`-Schlüssel bleibt bis zu seiner Vernichtung lesbar; unter ihm
  gebildete Formen kann ein Angreifer mit dem Schlüssel für Kandidatenwerte bestätigen, bis die Vernichtung Gleichheit
  und Eindeutigkeit gegenüber diesen Formen beendet (`THR-030`).
- Negativ: Die Gleichheit der Pseudonyme zeigt Gleichheit der Werte innerhalb eines Attributkontexts
  (Häufigkeitsanalyse, Korrelation zwischen Objekten); wer Datenhaltung und Schlüssel zugleich beherrscht, kann
  Kandidatenwerte bestätigen und rückführbare Werte öffnen; die Bedrohungen führen `THR-028` und `THR-029`
  ([`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister)).
- Negativ: Dass kein Connector-Artefakt, kein IAM-Modul der Anwendungsschicht und kein Lesepfad außerhalb von `ARC-061`
  auf `PseudonymKeyProvider` oder `PseudonymVault` zugreift (`ARCH-NEG-11`), weist `architecture-check` nicht ab: Die
  Kante auf die Port-Module erlaubt `.a-check.yml`, und eine Zeile unter `constructs`, die beide Namen auf die Module
  des Frameworks beschränkt, führt sie nicht. a-check 0.25.0 drückt die Regel für Connector und IAM-Modul als solche
  Zeile mit Zonen aus, für den Lesepfad außerhalb von `ARC-061` nur, soweit `ARC-061` einen Modulpfad hat; ein Beispiel
  läuft noch nicht ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4,
  [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3). Der Trigger „a-check drückt die
  Regel aus“ ist mit dem Pin v0.25.0 eingetreten. Ausgang: Die Regel kommt als Zeile in `.a-check.yml` mit Beispiel
  nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1, ein Slice in `open/` trägt sie,
  und mit dem Beispiel entfällt die Hinnahme; bis dahin hält das Review die Regel. Akzeptiert bis dahin: Ein Connector
  hängt nach
  [`SPEC-150`](../../../spec/specification.md#spec-150--connector-artefakte-und-abhängigkeitsregeln-der-zielfamilien)
  Nr. 1 allein auf `ProvisioningTarget` und veröffentlichte Ports, den Klartext erhält er allein im Auftrag
  ([`SPEC-239`](../../../spec/specification.md#spec-239--rückführung) Nr. 2), und jede Änderung eines
  Connector-Artefakts oder eines IAM-Moduls läuft durch das Code-Review; ungeprüft bleibt ein Zugriff auf Provider oder
  Tresor über den veröffentlichten Port. Träger: Der Reviewer-Skill (`.harness/skills/reviewer.md`) führt die Regel als
  Zeile unter „Regel, die kein Gate hält“. Trigger: ein Verstoß, den das Review übersehen hat (Messgröße: ein Fall),
  oder die Zeile in `.a-check.yml` liegt vor und trifft legitimen Code (Messgröße: ein Fall); dann prüft diese ADR den
  Schnitt der Regel.
- Negativ: Regeln können einen pseudonymisierten Wert nur auf Existenz und Gleichheit prüfen; ein berechnetes Attribut
  (etwa ein Anzeigename aus Vor- und Nachname) kann kein pseudonymisiertes Attribut verwenden, und eine Invariante auf
  dem Klartext ist als Wertebereich zu formulieren.
- Negativ: Verlust oder Vernichtung eines Schlüssels ist nicht umkehrbar (`THR-030`); die Verwahrung und Sicherung der
  Schlüssel verantwortet der Betreiber der Installation
  ([`SPEC-202`](../../../spec/specification.md#spec-202--rollen-und-freigaben) Nr. 9). Die Vernichtung wirkt auf alle
  Pseudonyme eines Schlüssels, nicht auf eine Person; die Löschung einer Person bleibt das Löschen ihres Objekts.
- Negativ: Der Zähler der Siegelungen (höchstens 2^32 je Schlüssel) ist eine Pflicht des Providers; die TR-02102-1 macht
  diese Grenze für zufällige 96-Bit-IV bei GCM verbindlich.
- Negativ: Der Zufall für Token und IV ist nur so gut wie der Generator hinter dem Port: Die Klasse nach AIS 20/31
  weist der Betreiber für seine Plattform nach
  ([`SPEC-251`](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)
  Nr. 13).
- Festlegungen, auf denen diese Entscheidung ruht: Pseudonymisierbar sind nur Textattribute; die Pseudonymisierung
  eines bestehenden Attributs und der Wechsel von rückführbar auf stabil stellen keinen Bestand um
  ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) b));
  eine Freigabe der Rückführung gilt eine Stunde und für ein Objekt
  ([`SPEC-247`](../../../spec/specification.md#3-defaults-und-konstanten)); die Zwecke der Rückführung sind ein
  geschlossener Code ohne Freitext
  ([`SPEC-239`](../../../spec/specification.md#spec-239--rückführung)); Klartexte gelten in Unicode-Normalform NFC ohne
  Faltung der Groß- und Kleinschreibung
  ([`SPEC-237`](../../../spec/specification.md#spec-237--verfahren-stabiles-und-rückführbares-pseudonym)).
- Folgepflicht: Das Framework bezieht die Schlüssel über den Port `PseudonymKeyProvider` und den Tresor über eine eigene
  Datenbankrolle; Verwahrung, Einführung, Ruhestellung und Widerruf der Schlüssel und ihre Vernichtung im laufenden
  Mandanten liegen außerhalb des Frameworks beim Betreiber der Installation; die Vernichtung beim Löschen eines
  Mandanten verlangt das Framework über den Port; die Berechtigungen `pseudonym.reidentify.request`,
  `pseudonym.reidentify.approve`, `pseudonym.reidentify.target`, `pseudonym.query`, `pseudonymization.run.read` und
  `pseudonymization.run.resume` teilt die Policy des Mandanten zu. Eine geänderte Deklaration verlangt dagegen keine
  Freigabe: Sie wirkt mit dem Release der Typen.

**Hingenommene Bedrohungen und Folgen.** Die Grenze ist die genannte Komponente aus `Schärft:`.

| Bedrohung bzw. Folge | Grenze | Warum tragbar | Erneut prüfen, wenn |
|---|---|---|---|
| Die Abweisung `UNIQUENESS_VIOLATED` bestätigt an einem `@Unique`-Attribut auch ohne `pseudonym.query`, dass ein Wert vorhanden ist (`THR-028`) | `ARC-061` | Die Eindeutigkeit verlangt die Abweisung, und [`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) sagt nicht zu, dass sie das Vorhandensein verbirgt | das Lastenheft das Verbergen verlangt oder das Bestätigen über Abweisungen im Betrieb ausgenutzt wird (Messgröße: ein Fall) |
| Wer `pseudonym.query` hat, bestätigt Kandidatenwerte ohne Begrenzung ihrer Zahl (`THR-028`) | `ARC-061` | Eine Mengengrenze bräuchte Zähler je Principal in jeder Instanz und träfe ohne Anforderung berechtigte Läufe (Alternative C zum eigenen Recht); jede Abfrage ist auditiert | eine Anforderung eine Mengengrenze verlangt oder das Raten ausgenutzt wird (Messgröße: ein Fall) |

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Pseudonymisierungs-E2E mit Test-Schlüsseln und steuerbarer Uhr | Alle Szenarien `PSEUDO-E2E` laufen in beiden Kompositionen des Nachweises; der Payload-Scanner findet den Klartext nirgends außerhalb des gesiegelten Tresors; ein fehlender oder nicht ausführbarer Pflichtfall ist Exit 1 bzw. 2 ([`SPEC-242`](../../../spec/specification.md#spec-242--pseudonymisierungs-e2e-szenarien-und-gates)) | `make pseudonymization-e2e-embedded`, `make pseudonymization-e2e-distributed` |
| Berichtsprüfung | Der Bericht trägt `pseudonymizationCoverage` mit allen Szenario-IDs je Komposition und `keySource = TEST_KEYS`; ein fehlendes Feld oder eine fehlende ID bricht den Lauf mit Exit 2 | `make pseudonymization-e2e-report` |
| Security-Negativtests | `SEC-23` (Offenlegung, Wörterbuchangriff, Kontexttrennung), `SEC-24` (Missbrauch der Rückführung), `SEC-25` (Ausfall, Kompromittierung, Vernichtung) und `SEC-73` (Raten über die Gleichheitsauswahl) bestehen in beiden Kompositionen des Nachweises ([`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel)) | `make security-negative-test` |
| Architekturtest (a-check nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)) | Der Kern bleibt IAM-frei (`ARCH-NEG-09`, [`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures)) | `make architecture-check`, `make architecture-fixtures` |
| Architekturtest mit a-check (Soll, nicht gebaut) | `ARCH-NEG-11`: Kein Connector-Artefakt, kein IAM-Domänenmodul und kein Lesepfad außerhalb von `ARC-061` greift auf `PseudonymKeyProvider` oder `PseudonymVault` zu; a-check 0.25.0 drückt sie aus, `.a-check.yml` führt dazu noch keine Zeile und kein Beispiel läuft ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4), bis dahin hält das Review die Regel (Konsequenzen) | `make architecture-check` |
| Port-Contract-Fixtures | Provider und Tresor-Adapter bestehen die Fehlerfälle `PSEUDONYMIZATION_UNAVAILABLE`, die Siegelungsgrenze, die Schlüssellänge und `PKP-CT` (Bestand, Mandant, Vernichtung) ([`SPEC-236`](../../../spec/specification.md#spec-236--pseudonymizer-schlüsselbestand-und-tresor), [`SPEC-244`](../../../spec/specification.md#3-defaults-und-konstanten)) | `make conformance-check` |
| Review des Abgleichs | Jedes im System festgelegte kryptographische Verfahren trägt eine Zeile in [`SPEC-251`](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1), jede Zeile die gelesene Fassung der TR; die Prüfung ist ein Review im Security-Review-Prozess ([`SPEC-114`](../../../spec/specification.md#spec-114--security-review-prozess)), kein eigenes Gate | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- der Datenschutzbeauftragte des Auftraggebers die Wirkung der Vernichtung eines Schlüssels nicht als ausreichend
  einordnet oder der Auftraggeber weitere Datentypen als Text, die Umstellung eines bestehenden Attributs mit Bestand,
  die Rückstellung auf Klartext oder eine Rotation stabiler Pseudonyme mit Überführung der bestehenden Formen verlangt
  ([`LH-FA-33`](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ändert sich);
- eine neue Fassung der TR-02102-1 HMAC-SHA-256, AES-256-GCM oder die Parameter dieser Entscheidung nicht mehr empfiehlt
  oder eine Zeile der Verfahren dieser Entscheidung in
  [`SPEC-251`](../../../spec/specification.md#spec-251--abgleich-der-kryptographischen-festlegungen-mit-bsi-tr-02102-1)
  (Nr. 10 bis Nr. 13) ein anderes Ergebnis als `konform` erhält;
- `SEC-23`, `SEC-73` oder ein Szenario `PSEUDO-E2E` einen Klartext außerhalb des Tresors oder eine Übereinstimmung
  ohne Schlüssel findet;
- die Leistungsmessung
  ([`SPEC-203`](../../../spec/specification.md#spec-203--leistungs--skalierungs--und-wiederherstellungsmessung)) mit
  pseudonymisierten Attributen die Zielwerte von [`LH-QA-05`](../../../spec/lastenheft.md#lh-qa-05--api-performance)
  verfehlt, deren Ursache in Provider- oder Tresoraufrufen oder im Schreiben der Gleichheitsformen liegt (Messgröße: p95
  der Mutation);
- ein Anwender mit seinen Messwerten meldet, dass ein Mandant bei ihm die Siegelungsgrenze von 2^32 je Schlüssel zu mehr
  als der Hälfte ausgeschöpft hat;
- eine Anforderung die Rückführung ohne Freigabe durch eine zweite Person, über mehrere Objekte je Freigabe oder mit
  einem Zweck als Freitext verlangt, oder ein Betreiber weist aus, dass die Frist der Freigabe für den Auftrag nicht
  reicht (Nr. 6; Messgröße: ein Fall);
- eine Anwendung verlangt, dass die Ausführung der Rückführung nach einer verlorenen Antwort ohne neue Anforderung
  wiederholbar ist, oder dass die Wiederaufnahme eines Laufs aus der Quarantäne eine entscheidende Handlung ist
  (Nr. 9; Messgröße: ein Fall);
- ein Wechsel des Siegelschlüssels lässt die Ablage rückführbarer Werte auf einer Instanz mit abweichender Sicht länger
  scheitern, als ein Betreiber hinnimmt, oder ein Mandant bleibt in der Löschung, weil die Bestätigung der Vernichtung
  fehlt (Nr. 10; Messgröße: ein Fall);
- das Review übersieht einen Verstoß gegen die Regel zu `PseudonymKeyProvider` und `PseudonymVault` (Messgröße: ein
  Fall), oder die Zeile dazu in `.a-check.yml` liegt vor und trifft legitimen Code (Messgröße: ein Fall); dann prüft
  diese ADR den Schnitt der Regel. Der frühere Trigger „a-check drückt die Regel aus“ ist mit dem Pin v0.25.0
  eingetreten: Die Regel kommt als Zeile mit Beispiel nach
  [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1;
- eine Bedingung der Spalte „Erneut prüfen, wenn“ unter den hingenommenen Bedrohungen und Folgen eintritt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-11-23 | Proposed | — |
| 2026-12-02 | Nachzug nach Durchsicht, weiter Proposed: `ARCH-NEG-11` als Soll und akzeptiertes Negativ nach [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3, die Fitness Function nennt allein `ARCH-NEG-09` als laufende Regel; Alternative F auf [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) statt auf das abgelöste Modulgraph-Gate gestellt; Nr. 8 an die Ausnahmen von [`SPEC-238`](../../../spec/specification.md#spec-238--regeln-und-abfragen-auf-pseudonymisierten-attributen) Nr. 3 e) angeglichen (Abweisung ohne Wirkung vor dem Datenzugriff, Ausfall der Datenhaltung); Trigger zu Nr. 6, Nr. 9 und Nr. 10 | Review-Report [`2026-12-02-adr-annahme-wave-002.md`](../../reviews/2026-12-02-adr-annahme-wave-002.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-02 | Nachzug nach Review des Pakets, weiter Proposed: Der Trigger „a-check drückt die Regel aus“ zu `ARCH-NEG-11` ist mit dem Pin v0.25.0 eingetreten, Ausgang ist die Regel als Zeile mit Beispiel, bis dahin hält das Review; neue Trigger nennen einen übersehenen Verstoß oder eine Zeile, die legitimen Code trifft; der Träger im Reviewer-Skill ist nicht mehr künftig | Review-Report [`2026-12-02-adr-paket-sicherheit.md`](../../reviews/2026-12-02-adr-paket-sicherheit.md) — der Verweis verfällt mit dem Bericht, die Entscheidung bleibt gültig |
| 2026-12-03 | Accepted nach Freigabe des Operators | — |
