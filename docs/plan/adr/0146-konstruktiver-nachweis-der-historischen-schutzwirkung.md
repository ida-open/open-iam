# ADR-0146: Konstruktiver Nachweis der historischen Schutzwirkung

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** Codex (Architect)

**Supersedes:** [ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md), ausschließlich die
Fitness-Zeile „PostgreSQL-Durchstich, K-2 / F-1“ für die tatsächlich gebundene ausgelieferte Referenzkomposition
mit dem von der ausgelieferten Engine tatsächlich unterstützten Direktprofil;
[ADR-0143](0143-wertgebundene-herkunft-der-standwahl.md), ausschließlich die dortige Fitness-Zeile
„Ursprüngliche fachliche Schutzabnahme“ hinsichtlich der Nachweisform dieses einen Gegenfalls.

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-22](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung),
[ADR-0135](0135-positionsnachweis-je-objektversion.md),
[ADR-0143](0143-wertgebundene-herkunft-der-standwahl.md).

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 j)
(Nachweis des zweiten Gegenfalls nach Nr. 4 h)).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die bisherige Fitness legt für den zweiten historischen Schutzgegenfall einen konkreten gemeinsamen
PostgreSQL-Fachfall fest. Der fachliche Gegenfall ist Bestandteil der unveränderten Schutzanforderung.
ADR-0143 hat die tatsächliche, wertgebundene Auswertung, vollständige lokale historische Herkunftsauflösung und
obligatorische geprüfte Vorbereitung als neue technische Zusicherung im ausgelieferten direkten Standwahlprofil
festgelegt. Die tatsächliche Implementierung dieses geschlossenen Pfades erlaubt seiner fachlichen Herleitung und
ihrem realen Wirkungsträger eine gemeinsame unabhängige Prüfung. Die Produktlogik, die herkunftsabhängige
Kandidatenwahl und die fachlichen Zuweisungsschranken sind weiterhin nach SPEC-401/402/441/457 verbindlich.

Auf dem tatsächlich gebauten Produktstand `d2e778ef2` hat der unabhängige Verifier die vollständige
H1/H2/H3/B/P/T-Herleitung und die tatsächlich ausgeführte reguläre PostgreSQL-Komposition gemeinsam bestätigt.
Der [Verifikationsbericht](../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-verifikation.md),
Abschnitte „Regulärer produktiver Kompositionsbeleg“ und „Technische Stärkebeurteilung des tatsächlichen
Produktsatzes“, bewertet die vollständige tatsächliche Satzkette für die ursprüngliche geschützte
Herkunftsbehauptung in diesem abgegrenzten Profil als technisch mindestens gleich starke, allgemeinere
konstruktive Zusicherung. Der reguläre `make e2e-embedded`-Lauf belegt auf dem sauberen Stand
`d2e778ef2c9bba48b4fcb9f9e7b3a04db57aed11` 189 ausgeführte Fälle mit Exit 0. Die konkrete reguläre
PostgreSQL-Rollenkomposition lief in 3,04 s. Auch der nachfolgende reguläre `make keycloak-e2e-embedded`-Lauf
bestand auf demselben sauberen Stand. Beide E2E-Targets liefen seriell vollständig grün, zusammen 202
ausgeführte Fälle ohne Fail/Error/Skip. Die tatsächlich beobachteten neutralen JVM-Strukturgegenbelege
auf beiden JDKs und die vollständige lokale fachliche Herleitung gehören zu diesem Nachweis.

Die vorherige besondere Einzelprüfung ist kein beobachteter Lauf dieses Nachweises. Die neue tatsächliche
Zusicherung trägt die maßgebliche Schutzimplikation konstruktiv über den geschlossenen Wert-,
Herkunfts-, Entscheidungs- und Wirkungspfad. Der unabhängige gemeinsame Review dieses Folgeentwurfs
prüft die vollständige Stärkebeurteilung, alle ursprünglichen geschuldeten Schutzausgänge und den
Geltungsbereich der geänderten Form. Die alte besondere Fitness bleibt bis zur Operatorannahme
verbindlich. Die sonst geschuldeten Slice- und Release-Nachweise sind gesondert vollständig zu erbringen.

## Entscheidung

1. Der zweite Gegenfall der Standwahl nach SPEC-401 Nr. 4 h) erhält einen **vollständigen konstruktiven
   Kompositionsnachweis** nach Nr. 4 j) für die tatsächlich gebundene ausgelieferte Referenzkomposition mit dem
   von der ausgelieferten Engine tatsächlich unterstützten direkten Ausdrucksprofil. An die Stelle des
   einen hierfür ausdrücklich vorgeschriebenen gemeinsamen fachlichen E2E-Falls tritt dort die gemeinsam zu
   verifizierende technisch mindestens gleich starke, allgemeinere Zusicherung über den vollständigen tatsächlich
   gebauten Wert-, Herkunfts-, Entscheidungs- und Wirkungspfad. Der vollständige Nachweis trägt die ursprüngliche
   fachliche Schutzwirkung. Eine Menge unabhängiger Stichproben erfüllt die neue Zusicherung allein nicht.
2. Die Herleitung verbindet die vollständigen tatsächlichen direkten Lesungen und zugehörigen Feld-/Wegbelege,
   die geprüfte abgeschlossene historische Herkunftsrelation samt den nach Norm erforderlichen autoritativen
   Quellen, den ausschließlich geprüften internen Kandidaten-/Vorbereitungspfad, die tatsächlichen fachlichen
   Schutz-/Zuweisungsentscheidungen und denselben gebundenen Transaktions-/Wirkungskontext. Sie erfasst die
   ursprüngliche Ereignisgrundlage, die vollständige relevante Fremdherkunft, die Schutzentscheidung der
   tatsächlichen ausgewählten Wirkung und die geltenden Ausgänge bei fehlendem erforderlichem Beleg.
   Für jede in dieser konkreten Herleitung notwendige fachliche Aussage wird die vollständige Bedeutung des
   jeweiligen tatsächlichen gebundenen Trägers nachgewiesen. Die Bedingungen vertragstreuer gebundener
   gespeicherter Altbelege, Ports und Ausführungsprofile gelten nach den bestehenden Verträgen.
3. Die reale, reguläre PostgreSQL-Komposition belegt den tatsächlich benutzten geschlossenen historischen
   Herkunfts-/Entscheidungs-/Speicherpfad am legitimen vorhandenen Fachvorgang. Der Prüfer liest die unabhängigen
   konkreten Wert-/Versions- und Feldbezüge der tatsächlich ausgeführten historischen Prozesswirkung, die gebundene
   Entscheidung und die tatsächliche gespeicherte Rollenwirkung und ihre Herkunft. Er korreliert die realen
   Zustandsträger und Audit-Belege. Die tatsächliche örtliche historische Herleitung trägt die Unterscheidung
   verschiedener relevanter Urheberbeiträge. Die ausgeführte reguläre Komposition trägt die wirkliche
   Zusammenschaltung und gilt im Zusammenhang mit der nachgewiesenen vollständigen Herleitung und der
   tatsächlichen Schutzprüfung. Der unabhängige Verifier bestätigt, dass die fachliche Implikation alle
   ursprünglichen konkreten Schutz- und Fehlerausgänge aus SPEC-401 Nr. 4 h) zweiter Fall trägt.
4. Zu dieser konstruktiven Fitness gehören die konkreten unabhängigen Werte-/Herkunfts-, Feld-/Versions-,
   lokalen Abschluss-, Struktur-/Aufrufkreis-, Zuweisungs- und Transaktionsbelege samt den jeweils einschlägigen
   korrekt-kausalen Gegenbelegen. Der Verifier überprüft ihre tatsächlichen Ergebnisse und die vollständige
   Verbindung der jeweiligen fachlichen Zusagen. Das bisher geltende Bewusste Brechen aus den Baseline-Modulen
   11 und 13 bleibt maßgeblich. Alle trennenden Belege müssen die jeweils behauptete konkrete Prüfeigenschaft
   aus dem richtigen Grund prüfen; die tatsächliche strukturelle Gegenprobe ist ein Nachweis der obligatorischen
   technischen Struktur. Die fachliche Gesamtaussage wird zusätzlich durch die unabhängig bestätigte örtliche
   Herkunfts- und Kompositionsherleitung getragen. Bleibt ein erforderliches Glied unbewiesen, ist diese Fitness
   offen und blockiert die Abnahme.
5. Der Geltungsbereich der geänderten Form ist allein der zweite Gegenfall in dem tatsächlich unterstützten
   direkten Ausdrucksprofil und der nachweislich gebundenen ausgelieferten Referenzkomposition. Die
   Fachanforderungen, anderen Gegenfälle, semantisch verbindlichen Portverträge für andere Adapter, übrigen
   Prozess-/Auswertungsprofile und deren jeweilige Nachweise gelten fort. Alle Sicherheits-, E2E- und
   Release-Pflichten des Lastenhefts einschließlich ihrer geschuldeten Negativfälle, SPEC-057, insbesondere
   die betroffenen Schutztestpflichten, sowie die allgemeinen Abnahme- und Rot-Beleg-Regeln bleiben
   verbindlich. Die neue Fitness ist ein vollständiger zusätzlicher Nachweisvertrag der konkret geänderten
   technischen Beweisform. Keine offene Sicherheitsbelegpflicht wird ausgelagert oder durch Risikoakzeptanz
   oder ein formal grünes Ergebnis ersetzt.

## Verglichene Alternativen

| Option | Bewertung |
|---|---|
| Bisherigen ausdrücklich gemeinsamen Fachfall als Nachweisform beibehalten | Die bisherige Form bleibt bindend. Der zusätzliche konstruktive Satz liefert weiterhin zusätzliche Belege. |
| Getrennte reguläre Produktbeispiele als alleinige Ersatzabnahme | Geringer Aufwand, die vollständige gemeinsame historische Schutzwirkung folgt daraus allein nicht. Der unabhängige frühere Review hat diese Grenze festgestellt. |
| **Vollständig nachgewiesenen konstruktiven Satz und tatsächlich gebundene reguläre PostgreSQL-Komposition verwenden** | Der geschlossene Nachweis kann dieselbe fachliche Schutzimplikation mit einer stärkeren technischen, für den abgegrenzten ausgelieferten Pfad verpflichtenden Zusicherung tragen. Seine tatsächliche unabhängige Bestätigung ist Voraussetzung dieser Entscheidung. |

## Konsequenzen

- Die technische und fachliche Schutzanforderung in SPEC-401 Nr. 4 h), die angenommenen Produktentscheidungen und
  die übrigen Fitness-Zeilen von ADR-0098/0143 behalten ihren Vertrag. Ausschließlich die besonders bezeichnete
  frühere Nachweisform wird für den tatsächlich nachgewiesenen Geltungsbereich durch die vollständige in
  SPEC-401 Nr. 4 j) bestimmte Form ersetzt. Der tatsächliche Verifier-Abschluss muss die ursprünglich geschuldeten
  Ausgänge vollständig auf diese Herleitung abbilden.
- Die eingesetzten lokalen Neutral-, Struktur-, Speicher- und regulären E2E-Träger sind zusammen verbindlich.
  Eine Änderung der tatsächlichen Erzeuger-, Historien-, Entscheidungs- oder Speicherbindung erfordert den
  erneuten Abgleich der ganzen betroffenen Herleitung und die dazu geschuldeten Gegenbelege. Der Scope der
  konstruktiven Zusicherung darf bei erweiterten Ausdrucks- oder Bindungsformen nicht stillschweigend mitwachsen.
- [LH-QA-12](../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
  [LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
  [LH-QA-22](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
  [LH-QA-40](../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung) und SPEC-054 bis 057,
  einschließlich der vorgeschriebenen Sicherheits- und Release-E2E-Fälle,
  gelten vollständig fort. Jede Prüfung mit fehlenden, fehlgeschlagenen oder nicht ausgeführten Pflichtresultaten
  bleibt nach dem jeweils verbindlichen Vertrag blockierend. Alle fortgeltenden Gates werden auf dem maßgeblichen
  Stand ausgeführt und ihre tatsächlichen Resultate nachgewiesen. Die Risikobeurteilung `THR-046` bleibt kritisch.

## Fitness Function

| Konkretes gemeinsam erforderliches Prüfglied | Zu bestätigende Eigenschaft | Make-Target |
|---|---|---|
| Wert-/Feld-/Versionsherleitung der tatsächlichen ausgelieferten Engine | Vollständige tatsächlich gelesene direkte Positionen, Wert-/Versionsbindung, lokale Operator-/Sonderzustandssemantik, die zugehörigen tatsächlichen Feld- und Wegbezüge und ihr gespeicherter Versionsbeleg | `make test`, `make contract-test`, `make integration-test-blf-persistence-postgresql` |
| Lokale geschlossene historische Herkunftsrelation | Exakt notwendige Wurzeln, zugehörige autoritative Feld-/Wegbelege, vollständige erforderliche historische Nachfolger, richtige Ursachenvereinigung und geltende Bestands- und Fehlerausgänge | `make test`, `make contract-test` |
| Obligatorischer autoritativer Aufruf-/Vorbereitungskreis | Tatsächliche gebaute Wert-/Herkunftsträger, geschlossene Erzeugung, geprüfte frische Vorbereitung, konkret kontrollierter Symbol-/Aufrufkreis und trennende rein technische Strukturprobe | `make test`, `make architecture-check` |
| Vollständige fachliche Schutz-/Transaktionsbindung | Bestehende fachliche Schutzentscheidung und vorbereitete Wirkung verwenden dieselbe geprüfte Grundlage und Transaktion. Vollständige fachliche Herleitung einschließlich der Ausgänge bei fehlender Herkunft und der konkret geschuldeten Schutzimplikation, gestützt auf tatsächliche Verträge, Technik- und Speicherbelege | `make test`, `make contract-test`, `make integration-test`, unabhängige fachliche Verifikation |
| Reguläre gemeinsam gebundene PostgreSQL-Produktkomposition | Der tatsächlich gebundene legitime historische Prozessvorgang korreliert unabhängig beobachtete Eingabe-/Versions- und Feldbezüge, Entscheidung, persistierte Rollenwirkung und Herkunft einschließlich Audit-/Zustandsbindung | `make e2e-embedded` |

Der unabhängige Verifier bestätigt die konkrete vollständige Kombination aus den tatsächlich erfolgreichen
Prüfgliedern, ihren jeweils geschuldeten trennenden Belegen und der vollständigen fachlichen Implikation für den
zweiten Gegenfall. Der tatsächliche gemeinsame Produktlauf und die lokale Konstruktionsherleitung tragen
verschiedene notwendige Glieder desselben Beweises.

## Re-Evaluierungs-Trigger

Das ausgelieferte direkte Standwahlprofil erhält eine weitere tatsächlich unterstützte Herkunftsquelle oder eine
wesentliche Änderung der für die geprüfte Herkunft und tatsächliche Schutzwirkung maßgeblichen Konstruktion. Der
neue Umfang wird dann vor der Abnahme vollständig gegen den beschriebenen lokalen Nachweisvertrag geprüft.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-21 | Proposed, tatsächlicher Stärkenachweis liegt vor | slice-545 |
| 2026-12-21 | Accepted. Der Operator nimmt Entscheidung und Spezifikation R3 an. | [Review](../../reviews/2026-12-21-slice-545-adr-0146-spec-review.md) und [Nachschau](../../reviews/2026-12-21-slice-545-adr-0146-spec-nachschau.md) |
