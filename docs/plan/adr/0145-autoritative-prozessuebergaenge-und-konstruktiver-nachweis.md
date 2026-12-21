# ADR-0145: Autoritative Prozessübergänge und konstruktiver Nachweis

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** Codex (Architect)

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-14](../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
[LH-QA-19](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[ADR-0021](0021-workflow-engine.md), [ADR-0060](0060-kern-ports-und-transaktionsfuehrung.md).

**Schärft:** [SPEC-005](../../../spec/specification.md#spec-005--prozessdefinition) Nr. 7,
[SPEC-440](../../../spec/specification.md#spec-440--objekt--und-relationsports) Nr. 6 g),
[SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 3/9,
[SPEC-463](../../../spec/specification.md#spec-463--paketdatei-digest-und-unterschriften) Nr. 1 c),
[SPEC-282](../../../spec/specification.md#spec-282--migrationsschritt-der-referenzanwendung),
[SPEC-082](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[ARC-004](../../../spec/architecture.md#arc-004), [ARC-025](../../../spec/architecture.md#arc-025).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

## Kontext

[LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
fordert die Bindung an den wirksamen Paketstand, den Abbruch früherer Instanzen ab Aktivierung,
den Fortbestand der übrigen, Audit und Wiederanlauf. Die regulären Anwendungs- und Adapterfälle prüfen
Aktivierung, Zeitgrenze, Abbruch, Transaktion und Restore. Die zusätzliche Kausalbelegpflicht für die
fachlichen Schutz- und Integritätsbehauptungen verlangt einen konkret autoritativen Zusammenhang von
tatsächlich gelesenen Daten, Entscheid und wirkender Transaktion.

Die vorhandenen Verträge `CounterStore`, `RecordStore`, `UnitOfWork` und `AuditWriter` begründen lokale
Sperr-, Lese-, Scope- und Transaktionseigenschaften. Eine separate Bool-Angabe, ein allgemeiner
Wirkungsaufruf oder eine lediglich erwartete Herkunftsangabe ergibt aus diesen Verträgen noch keinen
Nachweis der konkreten fachlichen Entscheidung und ihrer Eingabe. Ein zusätzlicher allgemeiner formaler
Prüfer für Kotlin, JDBC und SQL ist dafür weder vorhanden noch erforderlich. Der technische Schnitt
soll die kleinen lokalen Entscheidungsrelationen und deren reale Wirkungskanten verbindlich machen.

## Entscheidung

Wir wählen **autoritative, unveränderliche Entscheidungs- und Transaktionskontexte aus den tatsächlichen
Quellen mit geschlossenen Wirkungseingängen und einer konkreten Struktur-Fitness des gebauten Produkts**.

1. Die reguläre Veröffentlichung konstruiert nach der bisherigen vollständigen Prüfung einen Publikations-
   kontext mit genau dem geprüften Inhalt, dem tatsächlichen Aktivierungszeitpunkt, Principal, Urhebern,
   gebundenem Teilnehmer und derselben Transaktion. Das vollständige aktive Definitionsinventar und
   tatsächliche historische Zeugen tragen die zulässigen Prozesskennungen. Katalog-, Wirkbeginn-, Abbruch-
   und Auditbuchungen gehören zu dessen Ein-Transaktions-Routine. Die Modellveröffentlichung bleibt ihr
   eigener geprüfter Pfad. Der interne `ActivationParticipant` konsumiert den Publikationskontext.
2. Die Prozesskomponente konstruiert aus dem tatsächlich gebundenen Stand und gespeicherten Zustand
   die disjunkte Disposition, den Start- oder Fortsetzungskontext und die zum jeweiligen Ausgang passende
   Zustandsbuchung. Fachliche Neueffekte verwenden den gebundenen Kontext. Spezialisierte Fehler-, Abort-,
   Dispatcher- und Empfangsbuchungen haben ihre jeweils geschlossene erlaubte Wirkung. Der bestehende
   Kandidaten-/Folgeinstanzvertrag bleibt gebunden. Der legitime Mandantenlöschlauf behält seine eigenen
   vorhandenen Erasure-Eingänge. Alle bestehenden Freigabe-, Rechte-, Laden-, Retry- und Schutzregeln gelten.
3. Die konkrete tatsächliche Sperre des gemeinsamen Paket- bzw. Rechtezählerschlüssels liefert den
   transaktionsgebundenen Sperrkontext; die Bindung an denselben Tx und Schlüssel ist verpflichtend an
   der Wirkung. Der reguläre Schritt hält den geteilten, die Aktivierung den ausschließlichen Paketlock.
   Die Prozessrolle des Brokers erwirbt die Rights-Sperre im vorhandenen `beforeTrace`-Hook vor der
   unveränderten Nachrichtenprüfung. Der gewöhnliche Prozesseingang bindet den bereits vom Aufrufer
   gehaltenen Rights-Schlüssel erneut. Ein Wiedererwerb gibt zugleich gehaltene Ausschließlichkeit nicht ab
   und verändert den Zählerwert nicht. Die bisherige Reihenfolge der ersten Sperren bleibt gewahrt.
4. Der externe Installer für alte Entwicklungsbestände führt allein die vollständig geprüfte, tatsächlich
   aus der vorhandenen Modulressource erzeugte Erweiterung durch CREATE der beiden neuen Tabellen und
   ihres Index in der einheitlichen JDBC-Transaktion aus. Der vollständige tatsächliche Altzustand und
   die bisherige Stopplage bestimmen die zulässige Einrichtung. Eine unklare Quelle oder Abweichung führt
   zu keiner DDL-Freigabe. Die Runtime konstruiert nach Restore aus dem tatsächlich wiederhergestellten
   gespeicherten Zustand; Herkunfts- und Zustandsbelege werden nicht aus früheren Transaktionen fortgetragen.
5. Kleine fachliche Relationen und privilegierte unmittelbare Quell-/Wirkungsbrücken haben eine
   strukturell geschlossene, prüfbare Implementierungsform. Der Prüfer liest die wirklichen Hauptquellen
   und gebauten Hauptartefakte mit den vorhandenen gepinnten JDKs. Die neuen technischen Fitness-Fälle
   verwenden neutrale Strukturbeispiele. Reguläre tatsächliche Produkt-/Port-/Persistenz-/E2E-Belege
   bleiben geschuldet. Die Gleich- oder Höherwertigkeit zur zuvor geschuldeten konkreten Abnahme wird am
   vollständig gebauten realen Produkt unabhängig bestätigt. Diese angenommene Entscheidung allein
   bestätigt keine erfüllte Wirkung und keinen bisherigen offenen Fehler- oder Kausalbeleg.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Bestehende Funktionsfälle und nachgelagerte unabhängige Prüfberichte weiterführen | Kleiner zusätzlicher Bauaufwand; die normalen positiven und abgewiesenen Fälle liefern echte Zustandsbelege | Die autoritative Verbindung von Quelle und tatsächlicher Wirkung ist nicht zusätzlich konstruktiv erzwungen; einzelne geschützte Kausalbehauptungen benötigen weiterhin einen vollständigen qualifizierten Nachweis |
| B — Allgemeine formale Prüfung der bestehenden Kotlin-/SQL-Programme | Könnte eine große Zahl abgeleiteter technischer und fachlicher Behauptungen gemeinsam behandeln | Keine im Bestand qualifizierte gemeingültige Verifikation des realen JVM-/SQL-/Portverhaltens; unverhältnismäßiger zusätzlicher Werkzeug- und Modellierungsaufwand |
| **C — Lokale konstruktive Kontexte, kontrollierte Wirkungseingänge und konkrete Struktur-Fitness (gewählt)** | Tatsächliche Werte und Wirkungsbindung werden in der produktiven Form überprüfbar gemacht; vorhandene kausal geprüfte lokale Portverträge sind wiederverwendbar | Erfordert kleine verbindliche interne Übergabetypen, Quellen-/Wirkungsinventar, fortlaufende Strukturprüfung und die vollständige unabhängige Prüfung der realen Integration |

## Konsequenzen

- Katalog-, Prozess- und Einrichtungsentscheidungen haben überprüfbare vollständige Quellen und eine
  konkrete abgeschlossene Ergebnismenge. Fehler-/Abbruchbuchung und fachliche Wirkung haben getrennte
  autoritative Eingänge. Der gespeicherte Abbruchursprung wird vollständig an seinen späteren Audit-Actor
  gebunden; der Zeitpunkt des späteren Audit-Ereignisses ist weiterhin der tatsächliche Abbruchzeitpunkt.
- Neue Wirkungskanten oder abweichende Quellbrücken müssen in die geprüfte geschlossene Form aufgenommen
  werden. Der Aufbau nutzt bestehende Datensätze, lokale Portverträge und dieselbe physische Datenhaltung.
  Die externe Einrichtung erhält eine Create-only-Prüfung ihrer tatsächlichen generierten Erweiterung.
- Der ausführende Slice hält die vollständige Datei-/Wirkungs-/Vertragsfallmatrix, die tatsächlichen
  Gradle-/JDK-Artefakte, den konkreten Fitness-Report, reguläre Belege und unabhängige Verifikation. Die
  ursprünglichen fachlichen Abnahmen einschließlich aller ausgelösten E2E-Läufe und die bestehende
  Kausalbelegpflicht bleiben maßgeblich. Eine etwaige Gleich- oder Höherwertigkeit wird erst am gebauten
  und unabhängig geprüften Produkt entschieden.

## Fitness Function

| Tooling | Regel | Bindung |
|---|---|---|
| Gepinnte JDKs, `JavacTask` und JVM-Symbolprüfung der tatsächlich gebauten Hauptartefakte | Der konkrete geschlossene Quellen-/Erzeugungs-/Konsumkreis, die autoritativen Kontextwerte, die vollständigen lokalen Relationen, Schlüssel-/Tx-/Ursprungsprojektionen, die eine Aktivierungs-/Installer-Transaktion und die vollständige Wirkungsschnittstellenliste entsprechen SPEC-082. | Eigenständige lokale Fitness im bestehenden Gate-Aufbau; konkrete Targetzeile und Sensor-Bindung entstehen mit der Implementierung. |
| Bestehender Portvertrag und regulärer Produkt-/Schema-/Restore-Nachweis | Tatsächliche normale Betriebs- und Fehlervorgänge, vollständige Daten-/Audit-/Sperrbeobachtung und gebaute Artefakte. Die neue technische Struktur-Fitness besitzt ihre eigenen neutralen kausalen technischen Fixtures. | Bestehende `make test`, `make contract-test`, `make integration-test`, `make gates` und die vorgeschriebene E2E-Closure. |

## Re-Evaluierungs-Trigger

Eine zusätzliche echte Wirkungsschnittstelle, eine neue Prozess-Step-Art, ein neuer Portadapter oder eine
Änderung der physischen Schema-/Transaktionsform, deren Bindung mit der geschlossenen Form nicht mehr
vollständig belegt werden kann, löst die geprüfte Fortschreibung der technischen Entscheidung aus.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-21 | Proposed | slice-289 |
| 2026-12-21 | Accepted, gemeinsam geprüfte Fassung R2b vom Operator angenommen | [Nachschau](../../reviews/2026-12-21-slice-289-adr-0145-spec-plan-nachschau.md) |
