# ADR-0148: Vollständiger konstruktiver Prozessnachweis

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** OpenAI Codex (Architect)

**Supersedes:** [ADR-0145](0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md), ausschließlich die
besondere bisherige Kausalbelegform der vier in der Entscheidung einzeln bestimmten Aussagegruppen
(Entscheidung Nr. 5 und Konsequenzen). Die geschlossenen Produktkontexte, die Struktur-Fitness und die
regulären fachlichen Nachweise dieser Entscheidung gelten fort.

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0021](0021-workflow-engine.md), [ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md).

**Schärft:** [SPEC-005](../../../spec/specification.md#spec-005--prozessdefinition) Nr. 7 i)
(vollständiger konstruktiver Nachweis der Prozesswirkung aus Nr. 7 a) bis h) einschließlich der
Einrichtung nach [SPEC-282](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung) Nr. 4).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die bisherige [Verifikation](../../reviews/2026-12-21-slice-289-verifikation.md) bestimmt vier getrennte
Kausalaussagen zu Gültigkeit und fachlicher Wirkung (V-1), Sperrwirkung und Commitordnung (V-2),
Bestandswahrung und Restore (V-3) sowie vollständiger Abbruchherkunft und Auditdarstellung (V-4).
[ADR-0145](0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) hat vor dem Bau festgelegt,
dass die konkreten autoritativen Quellen und die geschlossenen fachlichen Relationen die tatsächlichen
Transaktions- und Wirkungseingänge bestimmen. Die Entscheidung über die Gleich- oder Höherwertigkeit zur
bisherigen konkreten Kausalbelegform setzte den vollständigen unabhängigen Nachweis am gebauten Produkt voraus.

Der unabhängige [Gesamtbericht](../../reviews/2026-12-21-slice-289-adr-0145-konstruktive-verifikation-gesamt.md)
auf dem tatsächlichen Prüfstand `e443a40b6d3fcfda9247fe190ff5dbb8341b2b5a` bestimmt die vier Aussagegruppen einzeln
und bestätigt ihre konstruktive Kausalerfassung im geprüften Umfang als mindestens gleichwertig. Die geschlossenen
Quellen-, Wirkungs- und Wertrelationen und ihre wirklichen Erzeuger- und Empfängerbindungen sind unabhängig gelesen.
Die tatsächliche `make process-proof-check`-Prüfung meldet je JDK 2621 Quell- und JVM-Formen und 0 Befunde.
Der unabhängige Vergleich bestätigt zusätzlich je JDK 12 konkret erwartete neutrale Formbefunde.
Die regulären Unit-Matrizen auf JDK 21 und 25, 589 Vertragsfälle im Vertragslauf und 116 Fälle des PostgreSQL-
Vertragsberichts sind tatsächlich grün. PERS-CT-02 und PERS-CT-10 sind für beide Adapter einzeln bestanden.
Die vier PostgreSQL-Upgradefälle sind grün. Der kombinierte Gate-, Integrations- und Matrixlauf endete mit Exit 0,
fünf Integrations-/Generator-Einheiten PASS und 2943 Fällen mit Kennung ohne Formbefund. Die erzeugten Matrix- und
Laufstempel sind in `ef31cfc06` erhalten. Der Verifier bestätigt keine neuen fachlichen Produktabweichungen oder
konstruktiven Beleglücken. Die vollständigen regulären Durchstichbelege zu Sperren, Commit, Auditzeitwert und Restore
gehören zur abschließenden Abnahme. Die bisherige besondere Form gilt bis zur ausdrücklichen Annahme.

## Entscheidung

1. Für die vier technischen Kausalaussagen gilt in der tatsächlich gebundenen ausgelieferten Prozesskomponente
   der vollständige konstruktive Nachweis nach SPEC-005 Nr. 7 i). Er umfasst die tatsächlichen regulären Paket-,
   Start-, Schritt-, Warte-, Fehler- und Abbruchpfade der nachgewiesenen Referenzkomposition mit ihren konkret
   geprüften Prozess- und Nachrichteneingängen, die tatsächlich gebundenen Memory- und PostgreSQL-Adapter und
   den begrenzten externen Installer nach SPEC-282 Nr. 4. Die jeweilige besondere bisherige Kausalbelegform
   wird durch die gesamte zugehörige konstruktive Nachweiskette mit den folgenden vier Zusicherungen abgelöst.

   | Gegenstand | Konstruktive Zusicherung |
   | --- | --- |
   | V-1: Gültigkeit, Bindung und fachliche Wirkung | Vollständiger tatsächlich gelesener aktiver Bestand, benötigte historische Zeugen und geprüfte Teilnahme. Exakte aktive Stand-, Zeit-, Scope- und Schlüsselbindung, vollständige Wirkbeginn-/Abbruchrelation, disjunkte Disposition und geschlossene Start-, Fortsetzungs-, Abbruch- und Fehlerresultate. Tatsächlicher Handler, Kandidatenwirkung und Folgeinstanz konsumieren den jeweils gebundenen Kontext. |
   | V-2: Sperrwirkung und Commitordnung | Tatsächlich erworbene Rights- und Paketautorität, identische Transaktion und Schlüssel bis zur Wirkung und Transaktionsende. Erhaltene gemeinsame bzw. ausschließliche Bindung beim Wiedererwerb. Unveränderte vollständige Nachrichtenprüfung und wirkliche beobachtete Sperr- und Commitfolge. |
   | V-3: Bestandswahrung, Rücklauf und Restore | Ein-Transaktions-Routine mit vollständig geprüftem Vor- und Nachzustand und Audit. Gesperrte vollständige Altbestandsprüfung und einzige gebundene Create-only-Erweiterung aus der tatsächlichen Modulressource. Tatsächliche Fehler-, Rollback-, Rücklauf-, Bestands- und Restore-Beobachtungen. |
   | V-4: Abbruchherkunft und Audit | Vollständige tatsächlich gebundene Markierungsrelation samt Sequenz, Aktivierungszeit, Actor, Issuer und Urhebern, Erhalt bereits gespeicherter Festlegungen, erste maßgebliche Festlegung je Instanz. Tatsächlicher Audit-Actor und tatsächlicher Abbruchzeitpunkt in der gemeinsamen Zustands- und Auditbuchung. |

2. Die jeweilige fachliche Zusicherung folgt aus vollständigen tatsächlichen Quellen, geschlossenen lokalen
   Mengen-, Schlüssel-, Wert-, Zeit- und Resultatrelationen und der verpflichtenden realen Erzeuger- und
   Empfängerbindung. Die vollständigen lokalen fachlichen Fallorakel belegen die disjunkten Ergebnismengen.
   Die JDK-Struktur-Fitness nach SPEC-082 erfasst den tatsächlichen Quellen-, Erzeugungs-, Konsum-, Sperr-,
   Transaktions- und Wirkungskreis einschließlich der unmittelbar wirkenden Kotlin-Brückenkörper.
   Sie prüft beide gepinnten JDKs und beobachtet für jede zugehörige technische Zusage den richtigen trennenden
   Befund ihrer neutralen technischen Beispiele. In der wirklichen Produktform sind sämtliche gebundenen
   Quellen und Wirkungsschnittstellen zu erfassen. Der Verifier prüft die fachliche Herleitung aus den
   tatsächlichen lokalen Relationen, den konkreten tatsächlichen Brücken und vollständigen lokalen
   Vertragsorakeln. Eine bloße Übereinstimmung von Formwerten oder eine Sammlung regulärer Einzelbeispiele
   genügt für diese Kausalaussagen nicht.

3. Die regulären Wirkungsbelege gehören zu jeder Kette. Dazu gehören die gewöhnlichen gültigen und
   abgewiesenen Pakete, die tatsächlichen Broker- und Nicht-Broker-Prozesspfade, Zeitgrenze, Lade-,
   Scope-, Zustands-, Retry- und Abschlussfälle, die konkrete PG-Commitfolge bei regulären parallelen
   Vorgängen, die reguläre Abweisung und erfolgreiche Einrichtung alter Entwicklungsdaten,
   die tatsächliche Abbruchherkunft, der tatsächliche getrennte Audit-Zeitwert, der vollständige
   Rollback mit Auditfehler und erfolgreichem Nachlauf sowie der physische Restore mit Fortsetzung
   aus dem tatsächlich wiederhergestellten Zustand. Die vollständigen regulären Fälle belegen die
   jeweiligen konkreten Werte und die wirkliche Wirkung. Die Port-, Integrations- und Durchstichverträge
   bleiben verbindlich. Der bereits kausal nachgewiesene WorkResult-Vorzustandsbeleg behält seinen
   eigenständigen Nachweisvertrag. Jedes fehlende oder nicht bestätigte erforderliche Glied blockiert die Abnahme.

4. Diese besondere technische Nachweisform betrifft ausschließlich die vier genannten Aussagegruppen.
   Die Produktregeln zur Freigabe und Integritätsprüfung, sämtliche Befehls- und Rechteprüfungen, die
   Nachrichtenprüfung, die fachlichen Fehlerausgänge, die Zustands- und Schutzrelationen, die Mandantenlöschung,
   die Ausführung und Wirkung extern laufender Activities und die übrigen Ausführungsprofile behalten ihre
   jeweiligen vollständigen Verträge und Abnahmen. Die bereits angenommene eigenständige Nachweisform
   der historischen Schutzwirkung bei einem Prozessbefehl nach
   [ADR-0146](0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md) gilt fort.
   Die Fitness-Zeilen von [ADR-0021](0021-workflow-engine.md) und
   [ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md) bleiben verbindlich. Alle weiteren Kausalbelege,
   allgemeinen Rotbelegregeln, Sicherheits-, Datenschutz-, E2E- und Release-Nachweise nach dem Lastenheft,
   SPEC-054 bis SPEC-057 und SPEC-542 gelten fort. Baseline-Module 11 und 13 bleiben maßgeblich.

## Verglichene Alternativen

| Option | Pro | Contra |
| --- | --- | --- |
| Bisherige besondere Kausalbelegform fortführen | Gewohnte Belegform bleibt verbindlich. | Der bereits gebaute konstruktive Nachweis der tatsächlichen Quellen und Wirkungsbindungen bleibt ein zusätzlicher Nachweis. |
| Getrennte reguläre Produktbeispiele | Geringerer Aufwand bei Einzelbeobachtungen. | Die Vollständigkeit der tatsächlichen Quellen, Relationen und Wirkungskanten ist durch Einzelbeobachtungen allein nicht begründet. |
| **Vollständiger konstruktiver Nachweis mit regulären Wirkungsbelegen** | Die vollständige geprüfte Herleitung verbindet die geschützten fachlichen Zusagen mit tatsächlichen Quellen, Bindungen und beobachteten Wirkungen. | Jede Änderung der geschlossenen Form, Quellen-, Adapter- oder Wirkungskanten erfordert einen erneuten vollständigen Abgleich der betroffenen Ketten. |

## Konsequenzen

- Die technische Teilablösung gilt nach ausdrücklicher Annahme der gemeinsamen Entscheidung und Spezifikation.
  Die Produkt-, Transaktions-, Speicher- und Betriebsverträge nach SPEC-005, SPEC-440, SPEC-441, SPEC-446,
  SPEC-463 und SPEC-282 gelten vollständig. Die geschlossene konstruktive Produktform nach
  [ADR-0145](0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) bleibt verbindlich.
- Der unabhängige Verifier bindet die vier vollständig hergeleiteten Kausalaussagen an die konkreten tatsächlichen
  Quell- und JVM-Artefakte, die trennenden technischen und fachlichen Vertragsbelege und die beobachteten regulären
  Fach-, Integrations- und Durchstichläufe. Eine Erweiterung auf neue Ausführungsprofile, Prozess-Step-Arten,
  Speicher-/Broker-/Prozessadapter oder Wirkungseingänge verlangt den vollständigen erneuten Nachweis der
  betroffenen Aussagen.
- Die Sicherheits-, Datenschutz-, End-to-End- und Release-Nachweise nach dem Lastenheft und SPEC-054 bis SPEC-057
  bleiben verbindlich. Die vorgeschriebenen vollständigen Gate-, Integrations-, Matrix-, Stempel- und Abschluss-
  Durchstichläufe gelten nach SPEC-542. Ein fehlender verpflichtender Beleg blockiert die Abnahme.

## Fitness Function

| Gemeinsames Prüfglied | Regel | Make-Target |
| --- | --- | --- |
| Geschlossene lokale Relationen | Vollständige fachliche Wert- und Fallrelationen am Reader, Katalog, Prozesskern, Aktivierungsteilnehmer und der Einrichtung. | `make test` |
| Tatsächliche Struktur und Wirkungskreis | Wirkliche Java-Hauptquellen, gebaute JVM-Hauptartefakte und gebundene Komposition samt Installer, vollständige lokale Quelle-/Erzeuger-/Verbraucher- und Wertprojektion sowie trennende neutrale Strukturfixtures je JDK nach SPEC-082. | `make process-proof-check` |
| Port- und konkrete Adapterbindung | Reguläre lokale Portbelege und ihre tatsächliche Adapterbindung. Insbesondere vollständige RecordStore-Lesung und Schlüssel-/Bereichsbezug, CounterStore-Sperre mit Reentry, UnitOfWork- und Audit-Transaktionsverträge. | `make contract-test`, `make integration-test` |
| Einrichtung und Bestand | Reguläre JDBC- und PostgreSQL-Einrichtungsfälle nach SPEC-282 Nr. 4 samt tatsächlichem Altbestands- und Schemaabgleich, Commit und Fehlerfolge. | `make test`, `make integration-test-blf-persistence-postgresql` |
| Reguläre Produkt-/Durchstichfälle | Tatsächliche normale Broker-/Prozesspfade, vollständige PG-Commit-, Bestands-, Zustands-, Herkunfts- und Auditbeobachtungen, Restore und Fortsetzung im wiederhergestellten Aufbau. | `make e2e-embedded`, `make keycloak-e2e-embedded` |
| Vollständige unabhängige Kausalkette | Bestätigung aller vier Aussagen an den tatsächlichen Quellen, vollständigen Relationen, konkreten Empfängern, trennenden Belegen und beobachteten regulären Wirkungen. | Verifier |

## Re-Evaluierungs-Trigger

Eine Änderung der autoritativen Quellen, einer geschlossenen fachlichen Relation, eines tatsächlichen Quellen- oder
Wirkungseingangs, eine neue Prozess-Step-Art, ein neuer Adapter oder eine Änderung der Schema-, Sperr- oder
Transaktionsbindung löst die erneute unabhängige vollständige Prüfung der betroffenen Kausalketten vor Abnahme aus.

## Geschichte

| Datum | Ereignis | Verweis |
| --- | --- | --- |
| 2026-12-21 | Proposed | slice-289 |
| 2026-12-21 | Accepted. Der Operator nimmt Entscheidung und Spezifikation R4 an. | [Nachschau](../../reviews/2026-12-21-slice-289-adr-0148-spec-nachschau.md) |
