# ADR-0147: Vollständiger konstruktiver Modulnachweis

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** OpenAI Codex (Architect)

**Supersedes:** [ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
ausschließlich die besondere Rotnachweisform der Fitness-Zeilen „Initialisierungsfall, Bindung“ (Bindungsgrundlage und
Eintragen), „Löschlauf, Verzeichnis“ (allein die vorgelagerte lesende Bindungsentscheidung), „Austragen“ (vollständige
aktuelle Tabellenprüfung) und „Initialisierungsfall, verlangte Ports“ (allein die Pflichtportdeklaration für Identity,
Access, Governance und Provisionierung nach SPEC-341 Nr. 1 i) ohne die Pflichtports des Einschränkungsprotokolls).
Die sechs einzeln abgelösten technischen Gegenbelegpflichten und ihr Geltungsbereich sind in der Entscheidung bestimmt.

**Bezug:**
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-37](../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0132](0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md),
[ADR-0144](0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md).

**Schärft:** [SPEC-428](../../../spec/specification.md#spec-428--initialisierung-und-abschalten) Nr. 8 g)
(Nachweis der sechs konkreten Zusagen aus Nr. 8 a) bis f) und SPEC-341 Nr. 1 i)),
[SPEC-446](../../../spec/specification.md#spec-446--datensätze-und-recordstore) Nr. 1 (Portzuordnung gemäß Nr. 5).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die technische Vollständigkeit des Modulverzeichnisses, der Bindungsentscheidung und der verlangten
Initialisierungsports trägt die Schutzwirkung bei der Wiederanwendung von Löschungen und bei der
Mandantenlöschung. Die tatsächliche autoritative Quelle, der geschlossene Wert und die Wirkung bilden zusammen
den Gegenstand des Nachweises. ADR-0144 hat diesen stärkeren Produktvertrag vor dem Bau festgelegt und die
Entscheidung über die Ablösung der bisherigen sechs besonderen Fitness-Bedingungen ausdrücklich dem tatsächlichen
Stärkenachweis vorbehalten.

Der unabhängige [Verifikationsbericht](../../reviews/2026-12-21-slice-564-adr-0144-konstruktive-verifikation.md)
bestätigt auf dem tatsächlich gebauten Prüfstand `4ad56fe3ceaeb6ad174f1c5738b5648b5e9abbfb` alle sechs
Kausalaussagen. Er verbindet je Aussage vollständige tatsächliche Quellen, fachliche Mengen-, Wert- und
Resultatrelationen, geschlossene Erzeuger- und Empfängerbindung, tatsächlich beobachtete neutrale Struktur- und
Vertragsgegenbelege sowie reguläre Wirkungsbeobachtung. Die JDK-Tests sind auf beiden gepinnten JDKs grün.
Der tatsächliche Vertragslauf meldet 592 PASS und 0 FAIL, seine 78 Katalogproben die erwarteten Ergebnisse.
PERS-CT-31, PERS-CT-32 und PERS-CT-33 sind jeweils vollständig im Memory- und im realen PostgreSQL-Adapter
bestanden. Die PostgreSQL-DDL- und Integrationseinheiten sind erfolgreich ausgeführt.
Der Verifier bestätigt jede der sechs tatsächlich geprüften technischen Kausalaussagen als mindestens gleich
stark. Die gesamten übrigen Gate-, Integrations-, Matrix-, Stempel- und Abschlussdurchstichprüfungen stehen
unter ihren bisherigen Abnahmepflichten.

## Entscheidung

1. Für die sechs technischen Kausalaussagen gilt in der ausgelieferten tatsächlich gebundenen Komposition
   mit den nachgewiesenen Memory- und PostgreSQL-Adaptern der vollständige konstruktive Nachweis nach
   SPEC-428 Nr. 8 g). Die sechs besonderen früheren Rotnachweisformen dieser Aussagen werden jeweils durch
   die gesamte zugehörige konstruktive Nachweiskette ersetzt. Alle folgenden Glieder sind gemeinsam
   erforderlich. Sie tragen die vollständige jeweilige fachliche Zusage einschließlich ihrer regulären
   Erfolgs-, Abweisungs- und Fehlerausgänge.

   | Gegenstand | Konstruktive Zusicherung |
   | --- | --- |
   | Verzeichnis als Modulbindungsgrundlage der Wiederanwendung | Ausschließlich tatsächlicher vollständiger registrierter Bestand und wirkliche Artefakt-/Teilnehmerdeklaration. |
   | Dauerhafte Registrierung vor Modulschreiben | Vollständiger additiver Nachzustand in derselben Transaktion sowie bestätigter Rücklauf vor Freigabe der gebundenen Startempfänger. |
   | Vollständigkeit der lesenden Bindungsentscheidung | Allgemein vollständige exakte Mengendifferenz der beiden tatsächlichen Quellen, disjunkte Resultate und Bindung an die richtige Quelle und den wirklichen Empfänger. |
   | Fehlerausgang der lesenden Bindungsentscheidung | Gemeinsamer Sperrpunkt, Anzahl und sämtliche eindeutigen Seiten derselben vollständigen Lesung sowie eigener Fehlerausgang bei Lese- oder Vollständigkeitsfehlern. |
   | Vollständige Tabellenprüfung beim Austragen | Dieselbe aktuelle Ressourcen- und Typableitung wie beim tatsächlichen Layout, exakte Befunddomäne, lesbare Leerheit aller Tabellen und aktiver Beleg an genau der gesperrten Registry-Zeile. |
   | Vollständige Pflichtportdeklaration | Konfigurationsgebundene Sollstruktur, vollständige Vereinigung, exakte Projektion in `requiredPorts()` und typisierte Bindung der Pflichten und wirklichen Teilnehmer vor Start. |

2. Für jede dieser Aussagen verbindet die Prüfung die vollständig gebundene tatsächliche autoritative Quelle
   mit der geschlossenen Mengen-/Wert-/Resultatrelation und dem verbindlichen tatsächlichen Erzeuger- und
   Empfängerkreis. Die Fachrelation ist durch die allgemeine Bedeutung der geprüften geschlossenen Operationen
   und die vollständige unabhängige endliche Wert- bzw. Bedingungstabelle belegt. Die lokalen
   Compiler-/Tree-Prüfungen nach SPEC-076 und die gebauten produktiven Klassenpfade belegen verpflichtende
   Struktur, Erzeuger, Verbraucher und symbolische Reihenfolgen. Die Prüfung umfasst hierfür trennende
   neutrale Struktur- und Vertragsfixtures mit tatsächlich beobachtetem richtigem Fehlerbefund und einen
   tatsächlich erfolgreichen Lauf am regulären Produkt. Der Verifier prüft zusätzlich die fachliche Daten-
   und Kontrollbindung des vollständigen konkreten Pfades an den tatsächlichen Quellen und Empfängern.

3. Die vollständigen regulären Vertrags-, Adapter- und Modulfälle tragen die wirkliche Speicher- und
   Kompositionsbindung. Sie lesen die tatsächlichen Verzeichnis-, Tabellen-, Teilnehmer-, Commit- und
   Fehlerzustände und deren Wirkungsgrenzen. Die drei Manifestverträge nach SPEC-441 Nr. 9 (PERS-CT-31 bis
   PERS-CT-33) gelten für die tatsächlich eingesetzten Adapter. Die unabhängige Prüfung bildet jede der sechs
   fachlichen Kausalaussagen auf diese beobachteten regulären Ergebnisse und die vollständige konstruktive
   Herleitung ab. Jedes erforderliche fehlende oder nicht bestätigte Prüfglied blockiert die Abnahme.

4. Der Geltungsbereich dieser Entscheidung umfasst die vorgelagerte Modulbindung beim Löschprotokoll,
   die Registrierung vor Modulschreiben, den reinen Bindungsentscheid vor dem Löschlauf, die
   Leerheitsprüfung der aktuellen Layoutdomäne beim Austragen und die Pflichtports nach SPEC-341 Nr. 1 i)
   ohne `RestrictionLogArchive` und `IamRestrictionLedger`. Die tatsächliche Wiederanwendung bis READY,
   die produktive Bindung des Löschworkers samt DELETION_PENDING, WARN, Metrik und DELETED, die Bindung und
   Wiederanwendung des Einschränkungsprotokolls sowie die weitergehende historische Layout- und
   Laufzeitschreiberbindung sind durch ihre vollständigen bisherigen Wirkungs- und Gegenbelege zu prüfen.
   Auch die registrierungsunabhängige Bestandslesung nach ADR-0136 behält ihren vollständigen Nachweisvertrag.
   Die sechs konstruktiven Nachweisketten tragen die besondere technische Form in genau diesem
   Geltungsbereich. Die fachlichen Zusagen, Sicherheitsfälle, übrigen Fitness-Zeilen, Adapterverträge,
   allgemeinen Rotbelegregeln sowie sämtliche vorgeschriebenen Release- und Abschluss-E2Es gelten fort.
   Die Baseline-Module 11 und 13 bleiben maßgeblich. Eine bloße Sammlung von Formtests oder regulären
   Einzelbeispielen erfüllt die neue vollständige Zusicherung nicht.

## Verglichene Alternativen

| Option | Pro | Contra |
| --- | --- | --- |
| Bisherige besondere Einzelprüfung beibehalten | Bestehende Beweisform bleibt verbindlich. | Der bereits vollständig nachgewiesene allgemeine konstruktive Satz liefert weiterhin zusätzliche Belege. |
| Getrennte reguläre Produktbeispiele | Geringerer Aufwand. | Die Vollständigkeit der Quellen, der geschlossenen Relation und des wirklichen Wirkungspfades ist damit allein nicht bewiesen. |
| **Vollständiger konstruktiver Nachweis mit realen Adapter- und Modulfällen** | Die unabhängig bestätigte geschlossene vollständige Kette trägt die sechs fachlichen Implikationen allgemein für den geprüften Pfad. | Jede Änderung der Quellen, Wirkungsbindung oder geschlossenen Relation verlangt die erneute Prüfung aller betroffenen Glieder. |

## Konsequenzen

- Die konkrete Teilablösung gilt nach ausdrücklicher Annahme der gemeinsamen Entscheidung und Spezifikation.
  Die vollständigen bisherigen Fach-, Schutz- und Fehlervorgaben nach SPEC-125, SPEC-301, SPEC-341,
  SPEC-428 und SPEC-446 gelten. Die übrigen Nachweise der ADR-0132, die zusätzlichen Nachweise aus ADR-0144
  und die Entscheidung ADR-0136 gelten.
- Die unabhängige Verifikation korreliert die vollständige Herleitung, lokale trennende Struktur- und
  Vertragsbelege und die tatsächlichen ausführungsgebundenen Beobachtungen. Die geprüfte Aussage bleibt an
  den konkreten ausgelieferten Quellen- und Wirkungspfad gebunden. Die Erweiterung auf neue Adapter,
  Teilnehmerschemata oder Layoutklassen verlangt die vollständige Bestätigung der betroffenen Ketten.
- Die vollständigen Sicherheits-, Datenschutz-, E2E- und Release-Nachweise nach dem Lastenheft und
  SPEC-054 bis SPEC-057 sowie die vorgeschriebenen normalen Gate- und Closure-Läufe bleiben verbindlich.
  Ein fehlender verpflichtender Beleg blockiert die Abnahme.

## Fitness Function

| Gemeinsames Prüfglied | Regel | Make-Target |
| --- | --- | --- |
| Geschlossene lokale Relationen | Allgemeine Mitgliedschafts-, Differenz-, Domänen-, Resultat- und Pflichtportgesetze mit vollständiger unabhängiger endlicher Tabelle. | `make test` |
| Tatsächliche Struktur und Wirkungsempfänger | Attribuierte Quell- und Symbolform, API, gebaute Hauptklassenpfade, private Erzeuger, wirklicher Empfängerkreis und trennende neutrale Strukturfixtures auf beiden JDKs. | `make test`, `make architecture-check` |
| Verzeichnis- und Speicherbindung | Vollständige gesperrte Lesung, registrierter Nachzustand, bestätigter Commit, Layout- und Leerheitsbefunde samt Fehlerausgängen. PERS-CT-31 bis PERS-CT-33 in beiden Adaptern. | `make contract-test`, `make contract-test-probe`, `make integration-test-blf-persistence-postgresql` |
| Reguläre Modul- und Portfälle | Verzeichnis und Teilnehmer, Commit- und Startfolge, gebundene und fehlende Module, vollständige Tabellen, Austragen und erneute Registrierung, verlangte und fehlende Portinstanzen. | `make test`, `make integration-test` |
| Vollständige unabhängige Kausalkette | Bestätigung aller sechs fachlichen Zusagen an den tatsächlichen Quellen, geschlossenen Relationen, Empfängern und tatsächlich beobachteten konkreten Laufbelegen. | Verifier |
| Fortgeltende Durchstichabnahme | Tatsächliche reguläre Abschlussdurchstiche auf dem abschließenden Lieferstand gemäß dem üblichen Abnahmevertrag. | `make e2e-embedded`, `make keycloak-e2e-embedded` |

## Re-Evaluierungs-Trigger

Eine Änderung der autoritativen Verzeichnis-, Layout- oder Teilnehmerquelle, ein neuer Empfänger einer
Registrierungs-, Bindungs- oder Leerheitsfreigabe, eine Änderung der geprüften lokalen Relationen oder ein
weiterer Speicheradapter erfordert für die betroffenen Aussagen den erneuten vollständigen
Konstruktions- und Wirkungsnachweis vor der Abnahme.

## Geschichte

| Datum | Ereignis | Verweis |
| --- | --- | --- |
| 2026-12-21 | Proposed, unabhängiger Stärkenachweis liegt vor | slice-564 |
| 2026-12-21 | Accepted. Der Operator nimmt Entscheidung und Spezifikation R2 an. | [Review](../../reviews/2026-12-21-slice-564-adr-0147-spec-review.md) |
