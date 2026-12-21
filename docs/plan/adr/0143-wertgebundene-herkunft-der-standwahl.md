# ADR-0143: Wertgebundene Herkunft der Standwahl

**Status:** Accepted

**Datum:** 2026-12-21

**Autor:** Codex (Architect)

**Baut auf:** [ADR-0139](0139-tatsaechliche-direkte-positionsbeobachtung.md). Dessen fakultative
Beobachtungsfähigkeit und unabhängige Diagnose gelten weiter.

**Bezug:** [LH-FA-04](../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[LH-FA-50](../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-21](../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[LH-QA-22](../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen),
[ADR-0098](0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0135](0135-positionsnachweis-je-objektversion.md).

**Schärft:** [SPEC-401](../../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 3 b), Nr. 4 i),
[SPEC-441](../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler) Nr. 4 f) (3),
[SPEC-457](../../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung)
Nr. 5 c), d), e).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Die bisherige zusätzliche tatsächliche Positionsbeobachtung ist getrennt vom fachlichen Auswertungsresultat.
Sie erlaubt eine unabhängige Formprüfung des konkreten Aufrufs. Die vollständige semantische Herkunft muss jedoch
vom tatsächlichen gelesenen Wert über die Auswertung, den historischen Bezug und die konkrete Schutzentscheidung
bis zur festgeschriebenen Wirkung gebunden sein. Die bestehende Verifikation korreliert dies für konkret ausgeführte
reguläre Vorgänge. Der geforderte gemeinsame historische Schutzdurchstich nach ADR-0098 bleibt offen.

Die bereits vorhandene rekursive Wertrepräsentation der Engine ermöglicht, die maßgebliche direkte Herkunft
an den tatsächlichen Wert zu binden und ihre Fortführung zentral aus der tatsächlichen Auswertung abzuleiten.
Die bestehende Versionshistorie hält die autoritativen gespeicherten Zustände und Herkunftsfakten gemeinsam.
Der bestehende Vorbereitungs-/Anwendungsvertrag bindet die fachliche Entscheidung an Befehl und Transaktion.

## Entscheidung

1. Im aktuell gelieferten direkten Standwahlprofil verwendet die ausgelieferte Auswertung eine intern wertgebundene
   Herkunft. Jede tatsächliche
   fachliche direkte Lesung erhält Wert einschließlich Abwesenheit und den gebundenen Positionsbezug aus derselben
   Kandidatengrundlage. Die rekursive interne Wertrepräsentation trägt die zugehörigen Eingangsbezüge. Der
   gewöhnliche Operatoraufruf vereinigt die Bezüge sämtlicher nach der geltenden Semantik tatsächlich ausgewerteter
   Argumente. Typumformung und Wahl eines Rückgabewerts erhalten die zugehörige Herkunft. Die bisherige Wert-,
   Auswertungsgrenzen- und Fehlersemantik gilt weiter.
2. Die bestehende neutrale Kandidatenschnittstelle bleibt erhalten. Die ausgelieferte Auswertung leitet das
   reguläre Kandidatenergebnis und seine korrespondierenden Abhängigkeitsbezüge aus der tatsächlichen wertgebundenen
   internen Form derselben einmaligen Auswertung ab. Gebundene Regel- und Wegentscheidungen ergänzen die benötigten
   Herkunftsfakten nach dem bestehenden Prozessvertrag. Die Ausdrucks- und Schrittmenge sowie die zulässigen
   bestehenden Adapter- und Aufrufformen bleiben erhalten.
3. Der Prozesskern bindet die tatsächlich gelesenen Werte beim Auflösen der vorhandenen Versionshistorie an ihre
   zugehörigen Versions- und Positionsbezüge. Er ermittelt die geschuldete historische Herkunft aus den tatsächlich
   benötigten Bezügen, den tatsächlich verwendeten Regel-/Wegbedingungen und den maßgeblichen gespeicherten Fakten.
   Gültige Altformen behalten die Bedeutung nach ADR-0135. Für neue wirksame Feldschreibungen im Profil stammen die
   zugehörigen Feldbelege aus dieser wertgebundenen Auswertungs- und Weggrundlage. Sie werden über den bestehenden
   regulären Schreiber im Commit der neuen Objektversion nach SPEC-441 Nr. 4 f) festgehalten. Kein neues paralleles
   Herkunfts- oder Wertregister entsteht.
4. Jede frische erforderliche Kandidaten-/Wirkungsentscheidung besitzt intern eine unveränderliche, allein nach
   der erforderlichen Herkunftsprüfung erzeugte Grundlage. Die tatsächliche frische Vorbereitung erhält die zu ihr
   gehörenden Befehlsfelder, Urheber und Feldbezüge. Die bestehende Schutzentscheidung erhält genau diese Urheber
   und Werte. Der für den endgültigen Kandidaten tatsächlich vorbereitete Befehl und seine Wirkung verwenden
   denselben Transaktionszusammenhang. Wegwechsel, Folgeanlage, Rückgriff, frische Vorbereitung auch bei `NO_EFFECT`,
   Replay, andere Profile, normative Fehler- und Wiederanlaufregeln bleiben nach ihren geltenden Verträgen gebunden.
5. Der neue Konstruktionssatz ist am tatsächlichen Produkt nach den lokalen Wert-/Herkunfts-, Speicher-, Typ-,
   Befehls- und Zusammenschaltungsverträgen zu belegen. Die gewöhnlichen neutralen Ausdrucks- und Vertragsprobeformen
   und die bereits vorhandenen normalen PostgreSQL-Fachfälle bilden seine ausführbaren Träger. Die unabhängige
   Verifikation muss die vollständige lokale Herleitung für das konkrete fachliche Standwahlprofil und die
   tatsächliche obligatorische Verwendung bis zur Schutzentscheidung/Wirkung begründen. Die bisherigen gemeinsamen
   Abnahme- und Rot-Beleg-Pflichten bleiben verbindlich. Eine Folgeentscheidung über eine mindestens gleich starke
   Abnahmeform kann erst auf der tatsächlich nachgewiesenen vollständigen neuen Zusicherung beruhen.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| Bisheriges diagnostisches Beobachten beibehalten | Bestehende geprüfte reguläre Belege und Adapterbindungen bleiben gültig. | Die Vollständigkeit des wertgebundenen internen Herkunftstransports ist keine Zusicherung der Konstruktion. |
| Verpflichtender unabhängiger Prüfer über getrennt errechnete Ergebnisse | Explizite Prüfung gebundener Belege. | Die tatsächlich verwendete Herkunft muss weiterhin aus separaten Beobachtungs- und Ergebnislisten zusammengeführt werden. |
| **Herkunft beim tatsächlichen Wert führen und bis zur geprüften Befehlsgrundlage binden** | Kleiner geschlossener Konstruktionspfad der gelieferten direkten Auswertung, tatsächliche Wert- und Herkunftsbindung bis zur Wirkung über die bestehende Autoritäts-/Transaktionskette. | Geänderte interne Wertrepräsentation, lokale Begründung der tatsächlichen Herkunftssemantik, Bestands- und Erzeugerbindung. |

## Konsequenzen

- Bestehende `StepInputs`, `CandidateStepInputs`, `ProcessCandidateEvaluation`, `CandidateSubject` und
  bisherige Aufrufformen behalten ihre Signaturen und bestehende reguläre Semantik. Die bisherige fakultative
  Beobachtung bleibt erhalten. Der ausgelieferte interne Wertpfad stärkt seine Konstruktionsgarantie bei den
  unveränderten fachlichen Portzusagen. Ein anderer konformer Adapter muss den geltenden Portvertrag erfüllen;
  [LH-FA-21](../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) verlangt keine identischen
  internen Algorithmen. Das tatsächliche Review prüft Signatur und Verhalten.
  Die Release-ABI-Prüfung nach SPEC-079 ist eine normative Release-Pflicht; der erste Release steht aus, und ihr
  Träger ist auf dem vorliegenden Stand noch nicht gebaut.
- Der aktuelle minimale Nachweisumfang umfasst die tatsächlich unterstützten direkten Auswertungsformen. Künftige
  ergänzende Ausdrucksformen und bereits anderweitig definierte Fähigkeiten werden gemäß ihrem jeweiligen Vertrag
  mit der tatsächlich erforderlichen Herkunftsbindung ergänzt. Die bisherigen Fachzusagen werden nicht erweitert
  oder verengt. Die neue Prüfung benötigt keine neue persistente Wertablage.
- Die bestehende Architektur- und Testtoolchain trägt statische und ausgeführte lokale Zusagen. Die unabhängige
  fachliche Herleitung über den aktiven geschlossenen Wert-/Herkunftspfad und die tatsächliche historische
  Komposition ist erforderlich. Das Entwicklungsmandat setzt ihre konkret bestätigte Ausführbarkeit voraus.

## Fitness Function

| Prüfung | Beobachtung | Make-Target |
|---|---|---|
| Geschlossener wertgebundener tatsächlicher Auswertungspfad | Jede reguläre erfolgreiche direkte Auswertung führt die zur tatsächlich gelesenen Position gehörige Herkunft im selben Wert. Alle zugelassenen Operatoren übernehmen die tatsächlich verwendeten Bezüge einschließlich Sonderzuständen und Typumformung. Unabhängige neutrale Erwartungsfälle prüfen den tatsächlichen Wert und die Bezüge. | `make test` |
| Strukturelle Autoritäts-/Typbindung | Nur der tatsächliche geprüfte Kandidatenpfad darf die frische Vorbereitung speisen. Eine reine technische negative Strukturfixture verletzt die konkret festgelegte Regel und lässt deren Prüfung aus genau diesem Grund scheitern. | `make architecture-check`, `make architecture-fixtures`, `make test` |
| Geschuldeter historischer Feld- und Ursachenbeleg | Tatsächlich gebundene Positions-/Wegbezüge einer zulässigen regulären Feldschreibung stimmen mit der in derselben Transaktion geschriebenen Version und Auswertung überein. Bestandsformen, Fehler, Rollback und Dauerhaftigkeit bleiben nach ihren vorhandenen Verträgen prüfbar. | `make test`, `make contract-test`, `make integration-test-blf-persistence-postgresql` |
| Tatsächliche gemeinsame reguläre Speicherkomposition | Bestehende legitime Fälle korrelieren wertgebundene Herkunft, konkrete Vorbereitung, tatsächliche Entscheidung und persistierte reguläre Rollen-/Objektwirkung. Die unabhängige Prüfung der konkreten lokalen Kompositionsbegründung verbindet die maßgeblichen Fach-/Portverträge. | `make test`, `make e2e-embedded` |
| Ursprüngliche fachliche Schutzabnahme | Bestehende vollständige Zusagen nach SPEC-401 Nr. 4 h) und ADR-0098. | `make e2e-embedded` |

## Re-Evaluierungs-Trigger

Eine neu tatsächlich unterstützte Auswertungsform oder neue autoritative Herkunftsquelle benötigt eine Eingangsbindung
außerhalb der nachgewiesenen lokalen Konstruktions- und Erzeugerregeln.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-21 | Proposed | slice-545 |
| 2026-12-21 | Accepted. Der Operator nimmt Entscheidung und Spezifikation R2 an. | [Design-Review](../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-review.md) und [Nachschau](../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-nachschau.md) |
