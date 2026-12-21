# Slice slice-545: Eigenänderungen mit Positionsbelegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Scope);
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
[ADR-0046](../../adr/0046-urheber-und-prozessbefehle.md),
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
[ADR-0139](../../adr/0139-tatsaechliche-direkte-positionsbeobachtung.md),
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme),
[ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md),
[ADR-0143](../../adr/0143-wertgebundene-herkunft-der-standwahl.md).

**Berührte Spec-Stellen:** `SPEC-401` Nr. 3 b), Nr. 4 a), b), e), h) und i) · `SPEC-441` Nr. 4 f) · `SPEC-457` Nr. 5 ·
`SPEC-456` Nr. 5 · `SPEC-124` · `ARC-004` · `ARC-087` · `SPEC-061` · `SPEC-076` · `SPEC-082` ·
`SPEC-107` · `SPEC-110` · `SPEC-513` Anm. 6 Nr. 3 · `SPEC-542` Anm. 10 Nr. 1

**Verantwortlich:** Codex (Implementer), Zweig slice-545.

**Autor:** Claude (Planner). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Zerlegung von [slice-057](../done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md) nach dessen
Startabgleich in §3 (Rückführung „blockiert“: der Positionsbeleg der Eigenwirkung entsteht erst mit dem Objektbefehl);
dieser Slice trägt dort Teil d). Die Bedrohung steht im Wortlaut in
[slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md); dieser Slice schließt den Weg über eine eigene
Feldkopie
eines fremd geänderten Werts.

**Ziel:** Eine Prozessschreibung am auslösenden Objekt hinterlässt je geänderter Attributposition einen Positions- und
Wegbeleg nach `SPEC-441` Nr. 4 f), und O nimmt nach
[ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 2 allein die so belegten
Eigenänderungen derselben Instanz auf, während N die über sie gelangte Fremdherkunft bis zur Wirkung führt.

Abgleich mit [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md): Dessen Frage d) ist in
`SPEC-401` Nr. 1 e) (4) beantwortet: Jedes Attribut von `properties` ist ein eigenes Feld `properties.<attributeId>`,
als Position nach `SPEC-401` Nr. 4 und in `fieldDependencies` nach `SPEC-457` Nr. 5. Diese Stelle ist der Eingang dieses
Slice: Sie legt fest, was eine Attributposition ist und welche gelesenen Positionen ein Beleg nennt. Die Handler von
`CREATE_OBJECT` und `UPDATE_OBJECT` baut slice-528; dieser Slice ergänzt
an ihnen die Belege.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Objektbefehle selbst und Werttypen —
  [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md); die Antwort auf Frage d) steht in
  `SPEC-401` Nr. 1 e) (4), dieser Slice übernimmt sie.
- Kandidaten ohne Eigenänderungen, Wahl, Fallback und `PROVENANCE_MISSING` —
  [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md); Wegwechsel und Rückwechselgrenze —
  [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md). Hier kommt allein der Fall hinzu, dass
  eine
  Eigenänderung die Rückwechselgrenze nicht aufhebt.
- Ablage und Lesen der Versionsherkunft —
  [slice-295](../done/slice-295-herkunft-von-objektversionen-bewahren.md) hat den Vertrag geliefert; dieser Slice
  erzeugt die Prozessbelege darin.
- Objektbefehle aus einer Activity — [slice-297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md).
- Der Ausdruck `result` — [slice-312](../open/slice-312-produktive-prozessausdruecke-anbinden.md); ein Beleg nennt
  Regelresultate, soweit der Kern sie schon kennt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Positions- und Wegbelege der Prozessschreibung.** Jede Schreibung eines Objektbefehls am auslösenden Objekt
      legt je geänderter Attributposition `ProcessWriteProvenance` nach `SPEC-441` Nr. 4 f) im Commit der Version ab:
      schreibender Schritt, gelesene Positionen, verwendete Regelresultate und Verzweigungen, gebunden an Instanz,
      Belegversionen und festgeschriebenen Befehl, je Feld `properties.<attributeId>` (`SPEC-401` Nr. 1 e) (4)).
      Ein Fall in
      `make integration-test-blf-persistence-postgresql` hält die Belege nach dem Bereinigen der Outbox lesbar.
- [x] **O mit Eigenänderungen in `make test`.** Nach `SPEC-401` Nr. 4 a) kommen in Commit-Reihenfolge allein die je
      Position auch auf O belegten Eigenänderungen hinzu (Bedingung in O erfüllt, gleiche typisierte Wirkung
      einschließlich Entfernung). Gleiche Principals, Definition oder Korrelation belegen keine Eigenänderung; ein
      früher N-Schritt ersetzt die Grundlage von O nicht. N führt fremde Ursprünge über eigene Zwischenschreibungen
      weiter (b)). Eine Eigenänderung hebt die Rückwechselgrenze nicht auf (e)). `processBasis` unterscheidet die um
      Eigenänderungen ergänzte Grundlage vom gesperrten Stand (`SPEC-456` Nr. 5). Eine eigene Schreibung mit Beleg
      endet nicht mehr nach g).
- [x] **K-2 und Eigenwirkung am produktiven Weg.** Nach `SPEC-401` Nr. 4 h) zweiter Fall kopiert eine Eigenmutation mit
      `UPDATE_OBJECT` einen fremd geänderten Wert in eine später gelesene Position: O behält den belegten
      Ereigniswert, N führt die Fremdherkunft bis zur Wirkung, die betroffene Person erhält keine Rolle; ohne
      Positionsbeleg bleiben Befehl, Erfolg und Folgeinstanz aus. Ein eigenes Literal aus einem in O gültigen Schritt
      bleibt in O sichtbar, dasselbe Literal aus einem nur in N erreichbaren Schritt bleibt ausgeschlossen.
      Für den zweiten Gegenfall nach h) gilt im nach `SPEC-401` Nr. 4 j) gebundenen direkten Profil der vollständige
      konstruktive Nachweis nach [ADR-0146](../../adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md).
      Der unabhängige Verifier bestätigt dessen tatsächlich ausgeführte Prüfglieder und vollständige fachliche
      Implikation. Das reguläre gemeinsame Kompositionsprüfglied und die übrigen Gegenfälle laufen am produktiven
      `advance` in `make e2e-embedded`. Dort liest ein Fall die Rückwechselgrenze aus `branch_returns`
      zurück: Replay, Eigenänderung und eine für den Branch irrelevante Fremdänderung lassen den N-Zweig gesperrt
      (Fitness Function „Rückwechsel“ in
      [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md); übernommen aus dem Code-Review von
      [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md), F-3).

### Abnahme- und Closure-Pflichten

- [x] Zustands- und Satztabelle: §3 nennt vor dem ersten Code-Commit den Zustandsraum aus dem Wortlaut von `SPEC-401`
      Nr. 4 a), b) und h) zweiter Fall sowie `SPEC-441` Nr. 4 f) (je Position: eigene Schreibung belegt oder nicht,
      Bedingung in O erfüllt oder nicht, Wirkung gleich, verschieden oder Entfernung, Literal aus O-gültigem oder nur
      N-erreichbarem Schritt, Fremdwert kopiert oder nicht; Paare, wo die Spezifikation eine Rangfolge setzt) und
      jeden Satz dieser Stellen mit Fall, Probe mit Träger oder Ausnahme mit Grund.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
- [x] E2E an der Closure nach `SPEC-542` Anm. 10 Nr. 7 (der Diff ändert Dateien unter `referenzanwendung/`): jedes
      E2E-Target nach Nr. 1 einmal, nacheinander, auf dem Stand, der nach `main` geht; Exit und Commit in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update: [`docs/user/regelpakete.md`](../../../user/regelpakete.md) nennt, wann eine eigene Schreibung in der
      Ereignisgrundlage mitwirkt.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

**Startabgleich auf dem Hauptzweig `935a961dc`.** Die Closure-Pläne von
[slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) und
[slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md) liegen in `done/`.
`ObjectProcessObjectCommands` bindet beide Objektbefehle. `ProcessStandwahl` arbeitet mit den zwei Versionen,
`ProcessWegwechselTest` belegt die Rückwechselgrenze. F27 aus
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) legt die Feldgrenze
`properties.<attributeId>` fest. Für diesen Start ist keine fachliche Entscheidung offen. Der Rückführungstrigger
aus §4 gilt, wenn der vorhandene Herkunftsvertrag die festgelegten Belege nicht trägt.

| Datei / Komponente | Änderungs-Art | Begründung und beobachtbarer Ausgang |
|---|---|---|
| `blf/core/blf-process` · `ProcessStandwahl.kt`, `ProcessVersionHistory.kt`, `ProcessFieldEvidence.kt`, `ProcessHistoricalWrite.kt` | update und neu | `choose`, `candidate`, `foreign` und `returnLimited`: Versionsbereich unter Objektsperre lesen, belegte Eigenwirkungen je Position prüfen, O samt Positionsversionen bilden, N bis zu relevanten fremden Ursprüngen verfolgen. |
| `blf/core/blf-process` · `ProcessCommandStep.kt`, `ProcessWegwechsel.kt`, `ProcessKernel.kt` | update | `handler.prepare` erhält die Belege des tatsächlich gewählten Kandidaten. `basis` führt pro festgehaltener Auswertung die gelesenen Overlays, auch beim Fallback auf O. Replay verwendet den vorhandenen Command-Eintrag. |
| `blf/core/blf-engine` · `ObjectProcessObjectCommands.kt`, `EngineObjectWriter.kt` | update | Der bestehende Handler nimmt `fieldProvenance` in den vorbereiteten Befehl auf. `afterObjectWrite` und `ObjectWriteEffects` schreiben bei einer wirksamen Änderung im Versionscommit die Provenienz mit Ereignis- und Befehlsbezug. Der Vergleich von vorher und nachher bestimmt geschriebene und entfernte Positionen. |
| `blf/core/blf-engine` · `ProcessStepEvaluation.kt`; `blf/ports/blf-api` · `ProcessCandidates.kt`, `ObjectVersionProvenance.kt` | update (Engine, Candidate-Port) / read (Versionsport) | `CandidateStepInputs` unterscheidet leere von fehlenden Abhängigkeiten. Die zusätzliche interne Positionsbeobachtung unten nutzt dieselbe `CandidateSubject`-Bindung. `ProcessFieldProvenance.attributeId` trägt die Attributkennung ohne das Befehlsfeldpräfix. |
| `blf-persistence-postgresql` · `ObjectVersionProvenanceJson.kt` | read | Einstieg, Fortsetzung und Speicherung des bereits bestehenden Belegformats. Der Speicherbaustein ändert das Format und die bestehenden Signaturen nicht und migriert keine Altversion. |
| `blf/core/blf-engine/src/test` · `ObjectProcessObjectCommandsTest.kt` | update | Nach wirksamem Update Beleg am selben Objekt und derselben Version prüfen. Unverändertes Feld, NO_EFFECT und Abweisung erzeugen keinen zusätzlichen Feld- oder Versionsbeleg. |
| `blf/core/blf-process/src/test` · `ProcessOwnWritesTest.kt`, `StandwahlFixture.kt` | neu und update | Zustandsraum unten über Kandidaten, gebundene Belege, Gründe, Trace und Rückwechsel prüfen. |
| `blf-persistence-postgresql/src/integration` · `ObjectVersionProvenanceIntegrationTest.kt` | update | Den festgeschriebenen Positionsbeleg nach Entfernen des Outbox-Eintrags über den Herkunftsport lesen und die konkreten Positions-, Entscheidungs- und Branchbezüge vergleichen. |
| `referenzanwendung/src/durchstich` · `ProzessStandwahlPostgresTest.kt`, `ProzessRechteFixture.kt`, `ProzessEigenwirkungPakete.kt` | update und neu | E2E K-2: `UPDATE_OBJECT`, getrennte Kandidaten, endgültiger Rollenbestand, fehlender Beleg und aus `branch_returns` gelesene Rückwechselgrenze. `ObjektFallbackFixture.kt` und `ObjectVersionProvenancePostgresTest.kt` liefern bestehende Aufbauten für Objektbefehl und Outbox-Bereinigung. |
| `docs/user/regelpakete.md`, `docs/developer/spec-abdeckung.md` | update | Anwendervertrag zur Eigenwirkung sowie nach letztem Merge erzeugte Matrix. |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/integration-test.md`, `harness/sensors/durchstich.md` | update | Die bei Unit, PostgreSQL-Integration und Embedded-E2E hinzugekommenen Fälle an ihren Sensoren mitführen. |

### Ergänzung vor Code zur freigegebenen Positionsmenge

[ADR-0135](../../adr/0135-positionsnachweis-je-objektversion.md) und die freigegebene Fassung von SPEC-401 Nr. 4 g),
SPEC-440 Nr. 2 d) und SPEC-441 Nr. 4 f) binden `changedAttributeIds` an jede neue Objektversion. Die Rückführung aus
§4 verlangt hier kein Upgrade alter Versionen. Ihre fehlende Mengenangabe bleibt ausdrücklich lesbar.

| Datei oder Träger | Änderung und Beleg |
|---|---|
| `ObjectVersionProvenance.kt`, `ObjectVersionProvenanceJson.kt`, `ObjectVersionProvenanceJsonTest.kt` | Fehlende Menge im Bestand, vollständige leere und nichtleere Mengen unterscheiden. Herkunfts- und Ereignisbezug erhalten. JVM-Aufrufformen und Signaturstand prüfen. |
| `EngineObjectWriter.kt`, `ObjectWriteBack.kt`, reguläre Objektports und `ObjectProcessObjectCommands.kt` | Aus wirksamem Vorher-/Nachherbild und den gesetzten pseudonymisierten Feldern die Menge bestimmen. Nur das endgültige Kandidaten-apply benötigt deckungsgleiche Positionsbelege. |
| `ObjectProcessObjectCommandsTest.kt`, `EngineObjectWriterTest.kt`, `ProcessOwnWritesTest.kt` | Anlage ohne und mit Attributen, fachlich gleicher gewöhnlicher Wert, Entfernung, erneute Pseudonymsetzung, unberührter Nachbar und NO_EFFECT. Activity-execute mit zwei Eingaben. |
| `ProcessVersionHistory.kt`, `ProcessStandwahl.kt` | Vollständige Menge für Eigenwirkung, Fremdurheber und Branchgrenze lesen. Bei Altdaten positive Positionsbelege erhalten, eindeutige Nichtberührung unterscheiden, ungeklärte relevante Lesung nach g) beenden. |
| `ObjectStoreContract.kt`, Verträge und Speicherbindungen in `blf-testing`, `ObjectVersionProvenanceIntegrationTest.kt` | Regulärer Vertragsträger für vier Herkunftsformen, Versionsbereich, Transaktionsrollback und Mandantengrenze. PostgreSQL-Beleg nach Bereinigung und Löschung prüfen. |
| `ObjectVersionProvenancePostgresTest.kt`, Sensoren, Anwenderdoku und Matrix | Reguläre Fremdschreibungen mit gleicher Form von der Änderung nur des Nachbarn am gespeicherten Stand unterscheiden. Durchstich an der Closure. |

Der öffentliche JVM-Vergleich von `ObjectVersionProvenance` vor und nach der Erweiterung erhält alle bisherigen
Deskriptoren, einschließlich der Konstruktoren und der Default-Brücke für `copy`. Die neue Positionsmenge nimmt an
Wertgleichheit und Kopie teil. Der dreistellige Kotlin-Aufruf und die JVM-Kopie eines belegten Stands erhalten die
Menge. Der Quell-Signaturstand entsteht durch `make port-signaturen-schreiben`.

Der Quellschutz-Durchstich in `SourcePseudonymEqualityDurchstichTest.kt` verwendet den regulären Objektport.
Die nachgewiesene Gleichheit lässt den Quellenwächter passieren. Der frische Befehl für die ausdrücklich
genannte Pseudonymposition erzeugt eine Version. Replay und gewöhnlicher gleicher Wert behalten ihren Stand.
Der Durchstich liest die Positionsmengen erneut nach der Outbox-Bereinigung und prüft die Tresorverweise der Historie.
Im Testkit erhält `ObjectStoreSubject` bei getrennter Bindung den Herkunftsport über den Konstruktor.
Die PostgreSQL-Integration führt den Vertrag auf diesem Weg aus.

Der Activity-Fall ruft den echten Handler über `execute` aus einer Funktion mit zwei Eingabeparametern auf.
Er prüft die geschriebene Position, ihren Wert und ihre Urheber. Der Paketlader kennzeichnet
`INVOKE_ACTIVITY` als bisher nicht unterstützten Schritttyp.

Die Nacharbeit zum [Code-Review](../../../reviews/2026-12-20-slice-545-positionsnachweis-code-review.md) bindet den
Herkunftsport vor der ersten Versionsschreibung. Die Rückschreibung einer Nachberechnung prüft denselben Port.
Bei regulärer Entfernung eines deterministisch pseudonymisierten Werts leert der Writer die Formtabelle für P.
Eine frische ausdrückliche Nennung von P mit `null` bei bereits fehlendem Wert belegt nach SPEC-440 Nr. 2 c) und d)
P und schreibt eine Version. Eine ausgelassene, unveränderte Position zählt nicht. Prozessbefehle können nach
SPEC-401 Nr. 1 e) (1) keine Position entfernen. Der Memory-Träger bewahrt die übergebene Positionsmenge auch bei
Wiederverwendung des Eingabesets. Der Leserfall prüft die Feldbelege einer fremden neuen Prozessversion für N
und Rückwechsel. Ein unberührter Nachbar behält seine Herkunft.

Der öffentliche Portfall (heute in `ObjectPositionCommandTest.kt`) scheiterte auf beiden JDKs vor der Korrektur mit
`PSEUDONYMIZATION_UNAVAILABLE` in `ObjectComponent.digestForWrite`. Der reguläre Befehl für P→null enthält
keinen zu pseudonymisierenden Wert. Der vorhandene Befehlsdigest erfasst die ausdrückliche Nennung als null.
Mit der Wertprüfung am selben Port bestehen auf JDK 21 und 25 die Entfernung, die Nennung bei fehlendem Wert,
der Replay und der Befehl ohne P.

Im positiven Rollenfall von `ProzessStandwahlPostgresTest.kt` verbindet eine Leseabfrage in
`ProzessRechteFixture.kt` die gespeicherte Entscheidung des Schritts `pruefen` der Elterninstanz mit
`origin_decision_id` der Zuweisung. Der Test vergleicht Kandidat und Empfänger mit der erwarteten Wahl.
Das Ausführungsaudit nennt die Kennung der Zuweisung. Der letzte Schritt bereinigt den Befehlsspeicher
vor dem Commit. Der Rückgabewert `resourceId` des Rollenbefehls ist anschließend nicht mehr lesbar.

### Freigegebener erster Baustein der unabhängigen Herkunftsprüfung

**Abgleich `6190b5239`, 2026-12-21.** Der Operator hat die zusätzliche Entwicklung zur Verifikation von Lieferpunkt 3
freigegeben. Der erste Baustein liefert eine eigenständige Beobachtung der im regulären Prozessauswerter fachlich
gelesenen direkten Attributpositionen. Die öffentliche Kandidatenauswertung, ihre Fehlerpfade und die bestehenden
Herkunftsbelege behalten ihre Bedeutung nach SPEC-457 Nr. 5. Die Beobachtung ergänzt den noch offenen Nachweis F-1
([Invariantenprüfung](../../../reviews/2026-12-21-slice-545-invariantenpruefung.md)).

Der regulär gebundene Reader lädt für `EVALUATE_RULE` und `APPLY_COMMAND` direkte `resource`-Attribute sowie
`$id`, Literale der Typen TEXT, BOOLEAN, INTEGER, UUID und DECIMAL und die `Call`-Formen in
`RulePackageReader.OPERATIONS`. Die unabhängige Beobachtung entsteht an
der tatsächlichen fachlichen Lesung im `Evaluator`, nach der bisherigen Aufwandsbuchung und mit demselben
Mapzugriff. Technische Größen-, Typ- und Budget-Lesungen sowie `$id` sind keine beobachteten Attributpositionen.
Die erfolgreiche Beobachtung nennt pro Regel bzw. Feld die deduplizierte Liste in der Reihenfolge des ersten
Zugriffs. Der Kandidat bindet diese Kennungen an `typeId`, `objectId`, die jeweilige Positionsversion bzw.
`inputObjectVersion` und `attributeId` nach SPEC-457 Nr. 5 a) und b).

Die bestehende öffentliche Kandidatenauswertung und ein interner beobachteter Einstieg nutzen dieselbe private
Auswertung, ohne Zweitauswertung. Beobachtungen sind optional, aufruflokal und enthalten ausschließlich technische
Positionsbezüge. Bei erfolgreicher Auswertung gibt der interne Einstieg einen unveränderlichen Snapshot zurück.
Ein Fehler liefert den bestehenden Fehlerausgang ohne abgeschlossenen Beobachtungsbeleg. Kein öffentlicher Port,
keine Persistenz, kein Audit und keine neue Autorisierungsentscheidung sind Gegenstand dieses Bausteins.

| Datei / Komponente | Änderungs-Art | Begründung und beobachtbarer Ausgang |
|---|---|---|
| `blf/core/blf-engine` · `Evaluator.kt`, `ProcessStepEvaluation.kt` | update | Interne tatsächliche Leseaufzeichnung am bestehenden regulären Auswerter und Zuordnung je Regel bzw. Feld zur Version des Kandidaten. Bestehende Signaturen und Ausgaben erhalten. |
| `blf/core/blf-engine/src/test` · `EvaluatorPositionObservationTest.kt`, `ProcessPositionObservationTest.kt` | neu | Unabhängig erwartete Positionslisten und Werte, legitime regel- und befehlsbezogene neutrale Eingaben am geladenen Stand. Dieselben Ergebnisse, Fehler und Schritte mit und ohne Beobachter. |
| `blf/core/blf-engine/src/test` · `InMemory.kt`, `EvaluatorTest.kt`; `blf/testing/blf-testing/src/test` · `ProcessStepEvaluationTest.kt` | read | Bestehende Fixtures `StubCatalog` und `InMemoryObjects` sowie reguläre öffentliche Vertragsfälle. |
| `harness/README.md`, `harness/sensors/test.md`, `docs/developer/spec-abdeckung.md` | update | Sensor um die fachliche Leseaufzeichnung ergänzen, neue Tags und Matrix nach dem letzten Merge erzeugen. |

### Zustands- und Satztabelle vor Code zur Leseaufzeichnung

| Vertragsstelle und Zustand | Ausgang und Träger |
|---|---|
| SPEC-460 Nr. 2, 3 a), 4: zugelassene `Literal`- und `DecimalLiteral`-Formen, `$id`; direktes Attribut mit Wert, fehlendes Attribut, nicht gelesener Nachbar | Literal und Kennung ergeben keine Attributposition. Direkte Lesung ergibt genau die jeweilige Positionskennung einschließlich der fehlenden Position. Der Nachbar gehört allein zur technischen Größenrechnung. Unveränderte Werte und Fehler. Engine-Unit. `DateTimeLiteral` im generischen Auswerter bleibt durch seine bestehenden Fälle regressionsgeprüft. |
| SPEC-460 Nr. 5, 6, 10, 11: `Call` mit einer, zwei, drei oder mehreren Eingaben, verschachtelt und wiederholt | Für jede unterstützte Funktion ein gültiges neutrales Beispiel mit vorab bestimmter Positionsreihenfolge und Sollwert. Erwartete Funktionsmenge explizit gegen `RulePackageReader.OPERATIONS` vergleichen. Erstes Vorkommen pro Position, Tiefe zuerst von links. Engine-Unit. |
| SPEC-460 Nr. 6 und 10 b), c): `and`, `or`, `not`, `eq`, `ne`, `isNull`, `exists`, `if`, `coalesce` | Alle Argumente werden heute ausgewertet; auch die nicht gewählte `if`-Seite und die späteren `coalesce`-Argumente erscheinen. Je Wahlrichtung, fehlendes und vorhandenes Argument sowie leerer Sammlungswert. Unverändertes Resultat. |
| SPEC-460 Nr. 5–7: `lt`, `le`, `gt`, `ge`, `add`, `sub`, `mul`, `div`, `abs`, `min`, `max`, `round`, `floor`, `ceil`, `toNumber` | Positionen aller fachlich gelesenen Argumente, auch Sammlung als einziges Argument von `min` und `max` und erlaubte Integer-/Dezimalwahl. Bei Rechenfehler bisheriger Fehler, kein abgeschlossener Beleg. |
| SPEC-460 Nr. 6 und 8: `concat`, `trim`, `lower`, `upper`, `length`, `substring`, `contains`, `startsWith`, `endsWith`, `replaceLiteral`, `toText` | Positionen der Argumente und unveränderte Textwirkung. Beide erlaubten Stelligkeiten von `substring` sowie mehrstellige Verkettung. Bei ungültiger fachlicher Texteingabe gleicher Fehler wie zuvor. |
| SPEC-460 Nr. 10 a), c), d), SPEC-340 Nr. 7: fehlender, leerer, unbestimmter und pseudonymisierter Wert | Fehlend, leer, unbestimmt und pseudonymisiert zählen bei tatsächlicher Lesung jeweils als Position. Unveränderte Sonderwert- und Fehlerausgänge. Die Beobachtung erfasst keine Werte oder Formtexte. |
| SPEC-460 Nr. 11, SPEC-043, SPEC-457 Nr. 2 und 5 b): Aufwand und erster Fehler | Vergleich mit und ohne Beobachtung derselben gewöhnlichen Ausdrücke: gleiche Schrittzahl, gleicher Ergebniswert bzw. Fehlercode und Aufwandsgrenzen. Technische Größenlesung ohne Positionsbeleg, Fehler gemäß bestehender Auswertung ohne neues Resultat. |
| SPEC-457 Nr. 1, 5 a), b), c): gebundene Regel und Befehlsfelder, mehrere Feldpositionen und `when` ohne Ausdruck | Neutraler gültiger Regel-/Befehlstest am geladenen Stand mit `StubCatalog` und `InMemoryObjects`: Regel und jedes Feld besitzen eigene Beobachtungsmengen, bei Literal oder fehlendem `when` leer. Öffentliche Resultate und deklarative Belege unabhängig vergleichen. |
| SPEC-457 Nr. 5 a), b), c): Kandidat mit bzw. ohne besondere Positionsversion, gelesene Abwesenheit und wiederholter Aufruf | Eigene Versionsangabe und Ersatz durch `inputObjectVersion` vergleichen, auch für die gelesene fehlende Position. Öffentlicher Aufruf und beobachteter Aufruf verwenden denselben gebundenen Kandidaten. Abgelöster, unveränderlicher Snapshot; zweiter Aufruf beeinflusst den ersten nicht. |

Alle Testeingaben in diesem Baustein sind typmäßig zulässige, berechtigungsneutrale Regel- bzw. Auswertungsausdrücke
einschließlich ihrer regulären Auswertungsfehler.
Die tatsächliche Belegaufnahme wird am regulären Einstieg unabhängig von der syntaktischen Abhängigkeitsermittlung
beobachtet. Die Gegenprobe für den neuen Beobachtungsbeleg ist der ausbleibende fachliche Beobachtungseintrag bei
gleichem gültigem Ausdruck; die bisherige Schutzwirkung bleibt bestehen. Fälle tragen die einschlägigen `@spec`-Tags.
`make test` auf beiden JDKs, `make spec-abdeckung` und `make gates` belegen diesen Baustein.

Die nach wie vor getrennt zu bearbeitenden Beweisgrenzen sind die vollständige Verbindung über den Prozessport,
die endgültige Entscheidung und den Rollenbestand. Relationspfade und `result` werden im bestehenden Prozessprofil
nicht produktiv ausgewertet; ihre Anbindung hat die bisherigen Träger aus §1. Die Auswertung zusätzlicher
Sammlungs-/Datumsfunktionen und Literalformen bleibt außerhalb des heutigen geladenen Prozessprofils. Ein alter
Versionsbeleg ist lesbar
nach [ADR-0135](../../adr/0135-positionsnachweis-je-objektversion.md). Er enthält keine neue Beobachtung. Der spätere
Nachweisprüfer benötigt eine bestätigte Bestandslösung, die die zulässigen bisherigen Fälle erhält. Lieferpunkt 3,
Fitness Function und die bisherigen Closure-Pflichten gelten vollständig weiter.

### Freigegebener zweiter Baustein der unabhängigen Herkunftsprüfung

**Abgleich `8f3a97053`, 2026-12-21.** Der erste Baustein auf `12d1bcc30` ist unabhängig bestätigt
([Verifikation](../../../reviews/2026-12-21-slice-545-positionsbeobachtung-verifikation.md)). Der Aufruf der
Engine beobachtet bereits die tatsächlichen direkten Positionen. Der Operator hat den anschließenden Baustein
nach gemeinsamem Review und Nachschau des Entwurfs R2 von
[ADR-0139](../../adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) und SPEC-457 Nr. 5 c), d) freigegeben.
Der Zusatzvertrag trägt den Beobachtungsbeleg von der Engine bis zur Kandidaten-Lesemenge. Der lokale Befund
ist ein Verifikationsbeleg zur Zuordnung der direkten Positionen. Die bestehenden Herkunfts- und
Schutzentscheidungen verwenden weiterhin ihre bisherigen fachlichen Eingänge.

`ObservedProcessCandidateEvaluation` ergänzt die bestehende SAM-Schnittstelle. `ObservedCandidateStepInputs`
enthält die regulären `CandidateStepInputs` und separat die unveränderlichen `CandidateRead`-Listen und
Feldzuordnungen der tatsächlichen Beobachtung. Die gemeinsame Aufrufoperation des Prozesskerns, beispielsweise
`evaluateCandidateWithObservation`, erhält den gebundenen Adapter, `StepRef`, den gebundenen Schritt und die
bisherigen Eingänge in der bestehenden Transaktion. Sie führt genau einen tatsächlichen Aufruf aus und gibt
die regulären Inputs, den lokalen Befund und die Positionsbezüge zurück. Über diese tatsächlich auch von
`ProcessStandwahl` verwendete Operation prüft das Testkit die reale Modulbindung. Der interne Kandidatenpfad
fasst die zugehörigen direkten Positionsbeobachtungen bis zur bisherigen Lesemenge zusammen.

| Datei / Komponente | Änderungs-Art | Begründung und beobachtbarer Ausgang |
|---|---|---|
| `blf/ports/blf-api` · `ProcessCandidates.kt` | update | Additive Beobachtungsfähigkeit und abgelöster Ergebnis-Snapshot mit separat beobachteten Positionslisten. Bestehende SAM-, Kandidaten- und Ergebnisformen erhalten, KDoc an Nr. 5 c), d) angleichen. |
| `blf/core/blf-engine` · `ProcessStepEvaluation.kt`, `Evaluator.kt` (read) | update / read | Den verfügbaren Pilot-Einstieg über den Zusatzvertrag anbinden. Regulärer und beobachteter Aufruf nutzen weiterhin denselben Auswerter mit unverändertem Ergebnis, Aufwand und Fehlerausgang. |
| `blf/core/blf-process` · neue `ProcessCandidateObservation.kt`, `ProcessStandwahl.kt` | neu / update | Gemeinsame neutrale Aufrufoperation und Vergleich der gebundenen Regel-/Feldform, deklarativen und tatsächlich beobachteten Positionsbezüge an beiden Aufrufstellen in `candidate`. Aggregierter lokaler Befund am internen Kandidatenergebnis bis zur bisherigen Lesemenge. |
| `blf/core/blf-process/src/test` · neue `StandwahlObservationTest.kt`, `ProcessCandidateObservationTest.kt`; `StandwahlFixture.kt`, `ProcessStandwahlTest.kt` (read) | neu / read | Tatsächliche Verwendung der Aufrufoperation und Zuordnung am internen neutralen Kandidatenpfad prüfen; reine synthetische Formen der lokalen Belegdiagnose getrennt prüfen. |
| `blf/testing/blf-testing/src/test` · neue `ProcessCandidateObservationBindingTest.kt`; `EngineWorld.kt`, `ProcessStepEvaluationTest.kt` (read) | neu / read | Reale Engine und gebundenes neutrales Paket zusammen mit der tatsächlich verwendeten Aufrufoperation des Prozesskerns über vorhandene Testkanten ausführen, Ergebnis und lokalen Befund unmittelbar beobachten. |
| `blf/core/blf-engine/src/test` · `ProcessPositionObservationTest.kt`, `EvaluatorPositionObservationTest.kt` | update / read | Interne Pilotbelege erhalten; die Aufrufform des ergänzten Vertrags bei den Tests der Beobachtung anpassen. |
| `tools/repo/ports/signaturstand.txt`, `harness/README.md`, `harness/sensors/test.md`, `docs/developer/spec-abdeckung.md` | update | Additiven Port-Textstand erzeugen, die tatsächlich verwendete Testbindung mitführen, neue Fälle taggen und Matrix nach letztem Merge erzeugen. |

### Zustands- und Satztabelle vor Code zur modulübergreifenden Übergabe

Die folgenden Belege verwenden regulär gebundene berechtigungsneutrale Regel- bzw. NOTE-Auswertungen,
deren Versionsbezüge und separat davon reine technische Diagnosedaten. Für Vergleiche zweier regulärer
Auswertungen stellt ein deterministischer ID-Erzeuger gleiche Eingangsbedingungen her. Kein Fall konstruiert
eine unzulässige Rollenvergabe. Alle Beobachtungen bleiben im Aufruf, und der Befund hat keine Schutzwirkung.

| Vertragsstelle und Zustand | Ausgang und Träger |
|---|---|
| SPEC-457 Nr. 5 c), d), [ADR-0139](../../adr/0139-tatsaechliche-direkte-positionsbeobachtung.md) Nr. 1, 3: bestehender Adapter und Adapter mit ergänzender Fähigkeit | `StandwahlObservationTest`: bisheriger Adapter ruft einmal `evaluate` auf, Beobachtung fehlt. Ergänzende Bindung ruft genau einmal `evaluateObserved` auf, die bisherige Antwort bleibt gleich. Der gewöhnliche Aufruf solcher Adapter bleibt möglich. |
| Nr. 5 a), b), d), ADR Nr. 1, 2: real gebundener Schritt, Regel mit direkten Lesungen oder ohne Lesung, Befehlsfelder mit mehreren Lesungen oder leeren Listen | `ProcessCandidateObservationBindingTest`: die tatsächliche vom Kandidatenpfad verwendete Aufrufoperation mit `EngineWorld` und `PackageCatalog` aufrufen. Reguläres Ergebnis, erwartete tatsächliche Positionslisten und Diagnose gemeinsam prüfen; genau eine Engine-Auswertung je Aufruf. |
| Nr. 5 a), d), ADR Nr. 2: Kandidat mit regulären gültigen unterschiedlichen Positionsversionen sowie Ersatz durch `inputObjectVersion`, gelesene Abwesenheit | Im Testkit die gemeinsam gebundenen Typ-, Objekt-, Attribut- und Versionsbezüge anhand unabhängig formulierter Sollpositionen prüfen. Die Beobachtung bezieht sich allein auf die tatsächlich ausgeführte aktuelle Auswertung. |
| Nr. 5 d), ADR Nr. 2: wiederholte fachliche Position, technische Größenlesung und Objektkennung, leeres Ergebnis, Snapshot nach Aufruf | Bestehende Engine-Fälle plus Wrapper-/Testkit-Fall: einmalige Positionsnennung in Erstlesereihenfolge, keine technischen Positionen, abgelöste unveränderliche Regelliste, Feldlisten und Feldzuordnung. Zweite Auswertung ändert den ersten Snapshot nicht. |
| Nr. 5 d), ADR Nr. 2, 3: Form von Regel- und Befehlsfeldauswertung mit vorhandenem leerem oder gefülltem Beleg | Reine neutrale Formdiagnose in `ProcessCandidateObservationTest` für den exakt gebundenen Schritt: Regel mit beiderseits vorhandenen Regellisten und leeren Feldzuordnungen; Befehlsfeldschritt ohne Regellisten, mit genau den gebundenen Feldschlüsseln. Leere Listen zählen als tatsächliche Beobachtung. |
| Nr. 5 d), ADR Nr. 2, 3: fehlende oder zusätzliche Regel-/Feldliste, zusätzliches leeres Feld, getrennte Feldzuordnung, doppelte Beobachtungsposition | Reine neutrale technische Belegformfälle mit künstlichen Positionsobjekten: der lokale Formbefund ist abweichend. Eine nicht vorhandene Zusatzfähigkeit hat dagegen den Befund fehlend. Reguläre Inputs und Entscheidung bleiben unverändert. |
| Nr. 5 d), ADR Nr. 3: Vergleich korrekt zugeordneter vollständiger Positionsbezüge und für sich anders gebundener neutraler Belegdaten | Reine technische Belegformdiagnose: vollständige Tupel je Regel bzw. Feld und gebundene Positionsversion vergleichen. Übereinstimmung nur bei vollständiger, richtiger Zuordnung; abweichende Listenform oder Zuordnung trägt allein den abweichenden Diagnosebefund. |
| Nr. 5 d), ADR Nr. 3: Bildung der direkten Kandidaten-Lesemenge aus allen zugehörigen aktuellen Auswertungen | `StandwahlObservationTest`: neutrale Regel- und Befehlsfelder eines regulären Kandidatenaufrufs im internen Kandidatenpfad prüfen. Der zusammengefasste Befund bestätigt die vollständige Menge nur bei bestätigter Zuordnung aller Aufrufe. Getrennte Kandidatenaufrufe und jeweils eigene Befunde/Lesemengen beobachten. |
| Nr. 5 d), ADR Nr. 3: Kandidat ohne tatsächlich ausgeführten Auswertungsaufruf; Kandidat außerhalb des unterstützten direkten Profils mit `resultSteps` | Interne Prozess-Unit: ohne tatsächlichen Aufruf ist keine Beobachtung verfügbar. Mit nichtleeren `resultSteps` bleibt die Einzelpositionsdiagnose möglich, der aggregierte Vollständigkeitsbefund ist nicht verfügbar. Fachliche Inputs, Herkunftsbeurteilung und Schutzentscheidung bleiben auf dem bestehenden Weg. |
| Nr. 2 und Nr. 5 b), d), ADR Nr. 4: erfolgreicher regulärer Aufruf und Fehler der regulären Auswertung, bestehende technische Aufwandserfassung | Testkit und Prozess-Unit: Fehlercode der regulären Auswertung bleibt gleich, kein abgeschlossener Beobachtungsbefund. Bestehende Engine-Fälle belegen Aufwand und Auswertung, der ergänzende Vertrag führt keine zweite Engine-Auswertung durch. |
| Nr. 5 c), d), ADR Nr. 4, 5: Beobachtung im Aufruf, heutige historische Reauswertung und zuvor gespeicherte zulässige Bestandsbelege | Die Beobachtung enthält allein technische Positionsbezüge samt Diagnose, weder Audit, Prozesszustand, Historie noch Driving Ports werden erweitert. Die heutigen Reauswertungen behalten ihre bisherige fachliche Behandlung. Keine rückwirkende Beobachtung oder neue Bestandsvoraussetzung. Bestehende Historien-/Bestandsfälle bleiben. |
| SPEC-063, SPEC-079, SPEC-532, ADR Nr. 1 und Konsequenzen: alte Adapter, bestehende Aufrufformen und neue additive Form | Bestehende Unit- und Vertragsfälle mit unveränderten Adaptern; Reviewer vergleicht den öffentlichen Diff in `blf-api`, `blf-engine` und `blf-process` auf additive Kompatibilität. `make port-signaturen-schreiben` erzeugt den Textstand, `make port-signaturen-check` vergleicht ihn. Die eigenständige Release-ABI-Prüfung bleibt geschuldet. |

Die Gegenbelege dieses Bausteins betreffen ausschließlich die lokale neutrale Beobachtungs- und Diagnosezusage.
Die regulären fachlichen Auswertungen, zugelassenen Bestandsformen und Schutzentscheidungen bleiben vollständig
erhalten. Tags nach [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
`make test` auf beiden JDKs, `make spec-abdeckung`, aktueller Port-Signaturstand
und `make gates` belegen den Baustein. E2E erfolgt nach der bisherigen Closure-Pflicht aus §2.

Der zweite Baustein endet an der direkten Lesemenge des konkreten Kandidaten. Der weitere Nachweis über
die vollständige historische Herkunft und ihre endgültige Rollenwirkung ist gesondert vorzubereiten. Die
Bestandsbehandlung nach [ADR-0135](../../adr/0135-positionsnachweis-je-objektversion.md), Lieferpunkt 3 und
die Fitness Function aus [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) bleiben
maßgeblich. F-1 der Slice-Verifikation bleibt bis zum geforderten vollständigen Nachweis offen.


### Dritter Baustein der unabhängigen Herkunftsprüfung: speichergebundene Kompositionsprobe

**Abgleich `f46e9dbac`, 2026-12-21.** Der zweite Baustein auf `98c9b90e0` verbindet die tatsächliche
Positionsbeobachtung mit der Kandidaten-Lesemenge. Der Operator hat die weitere Entwicklung bis zur Verbindung
mit der festgeschriebenen Rollenwirkung freigegeben und die gemeinsam geprüfte Fassung R2 von
[ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md) und der betroffenen Spec-Stellen angenommen.
Der Baustein liefert eine zusätzliche, reguläre Kompositionsprobe mit realen Teilnehmern und einem
gemeinsam gebundenen Speicher. Die Form-, Port- und Teststufenregeln der getroffenen Entscheidungen bleiben
maßgeblich. F-1 der Slice-Verifikation behält seinen bisherigen E2E-Träger.

Die produktive `Basiskomposition` bindet ihre PostgreSQL-Adapter selbst. Für die zusätzliche Unit-Probe
bindet allein der Test die vorhandenen wirklichen Fach- und Kernkomponenten über ihre Konstruktoren und die
bisherigen neutralen Verträge an den gemeinsamen Speicher. Der im Test verwendete Prozess ist ein gewöhnlicher
zulässiger Prozess mit einem freigegebenen Paket, berechtigungsneutralen Fachwerten und einer Rolle ohne
Permissions. Der Empfänger führt die regulären Voraussetzungen der Zuweisung; der Fall konstruiert weder einen
unzulässigen Rollenvorteil noch eine Verletzung eines Schutzmechanismus. Der Prüfer beobachtet den regulären
gebundenen Ablauf und prüft dessen Belege. Er wird von genau dieser Probe tatsächlich aufgerufen.

Die vorhandene Beobachtungsfähigkeit und die neutralen Versions-, Entscheidungs- und Befehlsverträge tragen
den Testbeleg. Im Test gebundene Pass-through-Beobachter zeichnen ausschließlich die tatsächlich an den
Ports auftretenden technischen Kennungen auf und reichen alle Aufrufe, Resultate und Fehler unverändert
weiter. Der unabhängige Prüfer hält diese Angaben gegen die neutralen Sollbezüge des legitimen Fachfalls
und die nach Transaktionsabschluss im selben Speicher erneut gelesene Wirkung. Die Probe erfindet keine
Belege aus früheren Auswertungen. Die interne Kandidatendiagnose ist durch den zweiten Baustein getragen.
Für die begrenzte gemeinsame Speicherbeobachtung ist keine zusätzliche produktive Portform erforderlich.

| Träger | Tatsächlich gebundene Komponenten und ihre Grenze |
|---|---|
| Paket, Stand und Auswertung | `RulePackageCatalog`, `RuleStands`, `ProcessStepEvaluation` mit der Beobachtungsfähigkeit nach [ADR-0139](../../adr/0139-tatsaechliche-direkte-positionsbeobachtung.md). Regulär freigegebenes neutrales Paket über vorhandene Freigabe und berechtigten Katalogaufruf. `Freigabe.kt`, `DefaultAuthorizationStep`, `GrantPolicy`, `MemoryPolicyData` mit `MemoryDeterminations` und die regulären Testaufbauten liefern vorhandene Bindungsformen. Kein Double der fachlichen Auswertung oder Autorisierung. |
| Prozess- und Rollenteilnehmer | `ProcessKernel` mit `StandwahlPorts`, `AssignmentGate` und seinem realen Rollenhandler, `RecordIdentityDirectory`, `RecordAssignmentRevision`, passende `AssignmentPeople`-Bindung. `Basiskomposition` ist die Referenz für diese Kopplungen. Die für die gewählte reguläre Bindung vorgesehenen Schutzkomponenten bleiben vollständig. Keine Ersatzentscheidung oder testweises Fortlassen einer vorgesehenen Schutzprüfung. |
| Gemeinsamer Speicher | Eine `MemoryDatabase` und `MemoryUnitOfWork`; `MemoryObjectStore` einschließlich `ObjectVersionProvenanceStore`, `MemoryRecordStore` aus `RecordDeclarations.load()`, `MemoryRelationStore`, `MemoryTenantRegistry`, `MemoryCounterStore`, `MemoryCommandStore`, `MemoryAuditLog` und `MemoryOutboxStore`. Katalog-, Prozess-, Identity- und Access-Tabellen stammen aus ihren vorhandenen Schemaressourcen. |
| Neutraler Umgebungskontext | `DefaultCommandLedger`, `ProcessStepAudit` mit `ChainedAuditWriter` und `OutboxEventWriter` mit den Speicherports. Die Sollzustandsbenachrichtigung nimmt ein neutraler testlokaler `DesiredStateParticipant` wie in `AssignmentGateTest` entgegen; die Probe belegt die tatsächlich ausgeführte Zuweisung und ihre Benachrichtigung, keinen externen Zielzustand. Weitere Fakes nur an neutralen Ports ohne Vertragsfälle. |
| Vertragsbelege der Doubles | `MemoryContracts`/`MemoryPersistence` führen die Speicherports über ihre Vertragsfälle: `UnitOfWorkContract`, `ObjectStoreContract` einschließlich Versionsherkunft (`PERS-CT-20`), `RecordStoreContract`, `RelationStoreContract`, `TenantRegistryContract`, `CounterStoreContract`, `CommandStoreContract`, `AuditLogContract`, `OutboxStoreContract`. `PolicyMemoryContracts`/`MemoryPolicySystem` trägt `PolicyDataSourceContract`. Der Testplan nennt je tatsächlich gebundenem zusätzlichem Double den zugehörigen Vertrag oder den neutralen Port ohne Vertragsfall. `make contract-test` bestätigt die vorhandenen tatsächlichen Vertragsträger. |

| Datei / Komponente | Änderungs-Art | Begründung und beobachtbarer Ausgang |
|---|---|---|
| `referenzanwendung/build.gradle.kts` | update | Allein `testImplementation(testFixtures(project(":blf-testing")))` ergänzen. Produktionsquellen, Hauptklassenpfad, Publikationsgrenze und vorhandene Testquellsätze unverändert erhalten. |
| `referenzanwendung/src/test` · neue `ProzessHerkunftSpeicherTest.kt`, `ProzessHerkunftPruefer.kt` | neu | Testlokale reale Speicherkomposition, deren neutraler Fachbestand und Beobachter. Der Prüfer wird aus der regulären gemeinsamen Probe aufgerufen und bestätigt die technisch gebundene Spur bis zur tatsächlich festgeschriebenen zulässigen Rollenwirkung. Getrennte neutrale Formfälle prüfen das Orakel. |
| `referenzanwendung/src/main` · `komposition/Basiskomposition.kt`, `Freigabe.kt`; bestehende positive Referenz- und Testkit-Fälle | read | Vorhandene Bindungsformen und reguläre Teilnehmer nutzen. Kein produktiver Probeaufbau, kein zusätzlicher Driving Port, keine Änderungen an den produktiven Schutzmechanismen. |
| `.a-check.yml`, `tools/repo/architecture-referenzanwendung.gradle.kts` | update / neu | Genaue normalisierte Sollform der tatsächlich gemeinsam reviewten Referenz-Build-Datei. Regel unter `shapes` wie bei der Settings-Sollform (`dialect: kotlin`, `mode: exact`); bestehende Modulregeln bleiben. |
| `tools/repo/architecture/beispiele/baum/referenzanwendung/build.gradle.kts`, `tools/repo/architecture/beispiele/erwartet.txt` | neu / update | Isolierte neutral abweichende Build-Form für `ARCH-NEG-33`, allein die Konfiguration der zusätzlichen Testkante unterscheidet sich von der gestempelten Sollform. `B41` ist auf 545 und 564 nächstfrei; bei Bau erneut prüfen. Erwarteter Befund `shape-differs` mit tatsächlichem Laufanker. |
| `tools/repo/architecture-fixtures.sh` | update | Neue Sollform in die Fixture-Kopie nehmen, Beispielzahl nachziehen, den genau vorgesehenen Build-Diff des Beispiels gegen die gestempelte Sollform prüfen. Der einzelne bestehende a-check-Lauf hält weiterhin die gesamte erwartete Befundmultimenge. |
| `tools/repo/stempel.sh` | update | Die neue Sollform in `SATZ_EINGANG[fixtures-architecture-check]` ergänzen nach SPEC-513 Anm. 6 Nr. 3. Die Projektquellen und Projekt-Build-Dateien bleiben außerhalb dieses Fixture-Hashes, die versionierten Fixture-Dateien bleiben Eingang. |
| `harness/README.md`, `harness/sensors/test.md`, `harness/sensors/architecture-check.md`, `docs/developer/spec-abdeckung.md` | update | Bestehende Sensorzeilen und Beschreibungen um die tatsächliche Testbindung, Sollform und Fixture ergänzen. Einschlägige Tags und Matrix nach letztem Merge aus den beobachteten Fällen erzeugen. |

### Zustands- und Satztabelle vor Code zur speichergebundenen Kompositionsprobe

| Vertragsstelle und Zustand | Ausgang und Träger |
|---|---|
| [ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md) Nr. 1, SPEC-061, SPEC-107, SPEC-110: erlaubte Testkante und bestehende übrige Klassenpfade | Review der tatsächlich gebauten vollständigen Referenz-Build-Datei mit Sollform; genaue Kante allein in `testImplementation`. Bestehende Quellsätze, deren Testklassenpfade und die Haupt-/Publikationsgrenze bleiben. Kein veröffentlichter Fixture-Träger. |
| SPEC-076, SPEC-082, `ARCH-NEG-33`, [ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md) Nr. 3: erlaubte Form und neutral abweichende Zusatzkante im isolierten Beispielbaum | `make architecture-check` grün am erlaubten Stand; `make architecture-fixtures` meldet den tatsächlichen erwarteten `shape-differs`-Anker für `B41`. Der genaue Fixture-Diff wird gegen die versionierte Sollform geprüft, die bisherigen Beispiele bleiben. |
| SPEC-513 Anm. 6 Nr. 3: vollständige Eingänge der Fixture-Einheit und ihrer Formprüfung | Beide Sollform-Dateien stehen neben bisherigen Eingängen im gestempelten Satz. Neue Fixture-Datei und erwarteter Befund sind enthalten. `make architecture-fixtures`, `make stempel-check` prüfen den gebauten Eingang und tatsächlichen Befund. Keine handgeschriebene PASS-Datei. |
| SPEC-542 Anm. 10 Nr. 1 a), [ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md) Nr. 1, 2: tatsächliche gemeinsame Fachkomposition mit gebundenem Speicher | `ProzessHerkunftSpeicherTest` läuft im Referenz-Test-Task auf beiden JDKs. Tatsächlicher legitimer Prozess, echte Engine/Prozesskern/Handler-Ausführung und gemeinsam gebundene vertragstreue Speicherports. Kein Docker, Netz oder laufender externer Dienst; kein E2E-Fall. |
| SPEC-457 Nr. 5, SPEC-441 Nr. 4 f), SPEC-456 Nr. 5: Beobachtung, zulässige gebundene Positionsversion und vorhandene technische Versionsbelege | Der real gebundene Kandidatenaufruf liefert den separaten Beobachtungsbeleg. Der Prüfer vergleicht tatsächliche direkte Positionen, Version und gebundenen Aufruf mit den unabhängig erwarteten technischen Bezügen des regulären legitimen Falls und den in dieser Ausführung wirklich verwendeten Herkunftsbelegen. |
| SPEC-441 Nr. 4 f), [ADR-0135](../../adr/0135-positionsnachweis-je-objektversion.md): gebundene heutige Belege und zulässige historische Formen | Historische Angaben aus dem neutralen Bestand gemäß bestehendem Versionsvertrag lesen. Eine heutige Beobachtung belegt nur den heutigen Aufruf. Bekannte eindeutige historische Formen bleiben in den bestehenden Fällen; der Prüfer erfindet keinen zurückliegenden Beobachtungsnachweis und ändert keine fachliche Bestandsbehandlung. |
| SPEC-401 Nr. 3, SPEC-456 Nr. 5: regulär zulässiger gemeinsamer Aufruf und festgeschriebene Rollenwirkung | Die Probe prüft gemeinsam die tatsächlich beobachteten Positions-, Versions-, Entscheidungs-, Transaktions- und Befehlsbezüge der legitimen Ausführung. Die Pass-through-Beobachter erfassen die tatsächlich übergebene Transaktion; die Probe liest nach Abschluss über dieselben Speicherports die reale gespeicherte Rollenwirkung und ihre technischen Bezüge erneut. Keine lediglich erwartete oder simulierte Zuweisung. |
| Normprobe mit vollständig zuordenbaren bzw. separat synthetisch fehlenden oder mehrdeutigen technischen Belegdaten | Derselbe unabhängige Prüfer wird im echten regulären Kompositionsfall aufgerufen. Reine technische Formfälle prüfen seine Aussagekraft getrennt: eindeutiger Beleg bestätigt, fehlende oder mehrdeutige Zuordnung nicht bestätigt. Die Formfälle verändern keinen Rollenprozess, keine gespeicherte Fachwirkung und keine Schutzentscheidung. |
| SPEC-542 Anm. 10 Nr. 1 b), c) und Nr. 6, 7: Speicherbeleg gegenüber realen Adapter- und E2E-Läufen | Belegreichweite ist die tatsächlich verwendete Speicherkomposition und der zulässige legitime Fall. Vorhandene echte Adapter-Vertrags- und Integrationsläufe sowie der kombinierte K-2-Durchstich nach SPEC-401 und [ADR-0098](../../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) bleiben Pflicht. Keine Allgemeinaussage über PostgreSQL, Sperren, Abbruch, Konkurrenz oder weitere Schutzfälle. |

Der Baustein prüft die tatsächliche zusätzliche Bindung und ihren neutralen Beobachtungsbeleg. Seine Gegenproben
betreffen die neue Architektur-Sollform im isolierten Fixture-Baum und technische Belegformen des unabhängigen
Testprüfers. `make architecture-check`, `make architecture-fixtures`, `make test` auf beiden JDKs,
`make contract-test`, `make spec-abdeckung` und `make gates` liefern die vorhandenen Sensorbelege. Der Matrix-
und Stempelstand trägt deren tatsächliche gültige Eingänge. Alle früheren Lieferpunkte und Closure-Pflichten
bleiben. Die hier begrenzte zusätzliche Probe schließt F-1 allein nicht.

Slice 564 verwendet die Test-Fixtures-Kante bereits. Die gemeinsame Normfassung nach
[ADR-0140](../../adr/0140-speichergebundene-kompositionsproben.md) wird in beiden Slices geführt; der dortige Test
wird am tatsächlichen Build- und Teststand gegen die neue Testbindung geprüft. Beim gemeinsamen Merge die genaue
Build-Sollform und den Fixture-Diff auf dem gemeinsamen Stand prüfen.


### Verbindlicher Bau- und Nachweisplan zur Wiederaufnahme

Der Operator hat [ADR-0143](../../adr/0143-wertgebundene-herkunft-der-standwahl.md) und die Spezifikation
R2 freigegeben. Der [Design-Review](../../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-review.md)
und die [Nachschau](../../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-nachschau.md) bestätigen die
Vor-Bau-Machbarkeit auf `2e044c0fa`. Die vollständigen eingefrorenen Planunterlagen liegen als unveränderte
[Entwurfsfassung](../../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-entwurf-r2.txt) und
[H3-Nachtrag](../../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-h3-r2.txt) im Reviewverzeichnis.
Alle zehn Prüfsummen des Freigabemanifests stimmen. Der Nachtrag trägt die präzisierte Ermittlung der
Fremdbeitragssammlung, die auch leer sein kann. Die bisherige fachliche Schutzabnahme bleibt verbindlich.

| Baustein / konkrete Dateien | Gebundene Aussage und Träger |
|---|---|
| `Evaluator.kt`, `ProcessStepEvaluation.kt` (Engine) | Interner abgeschlossener Werttyp, direkte Wert-/Positionsbindung bei der tatsächlichen Lesung, vollständige geordnete Vereinigung der ausgewerteten Argumentbezüge. Einmalige Auswertung; reguläre `StepInputs` und `CandidateDependencies` sind Projektionen desselben Resultats. Semantische Portverträge und optionale Positionsbeobachtung bleiben. |
| `ProcessVersionHistory.kt`, `HistoryOriginProof.kt`, `ProcessHistoricalWrite.kt`, `ProcessFieldEvidence.kt` | Gebundene Werte und Versionsreferenzen, unabhängige Prüfung der lokalen geschlossenen Herkunftsrelation aus autoritativen historischen Fakten. Wurzel-/Nachfolger-/Beitragsbindung, fachlich unveränderte getrennte Auswertung von O und Rückwechsel-/Folgegrundlagen. |
| `ProcessStandwahl.kt`, `CheckedProcessCandidate.kt`, `ProcessCommandStep.kt`, `ProcessWegwechsel.kt` | Obligatorischer intern geprüfter unveränderlicher Kandidat am tatsächlichen frischen Vorbereitungspfad. Der reale Handler erhält denselben Wert-/Feld-/Ursprungsbezug. Bestehende Handler-/Transaktionsbindung und Prüfung gelten weiter. |
| `EvaluatorPositionObservationTest.kt`, `ProcessPositionObservationTest.kt`, `ProcessStepEvaluationTest.kt` | Vollständiger regulärer Ausdrucksumfang (die 35 zugelassenen Operatoren gegen den Reader-Bestand), Literale, Kennung, direkte Lesung vorhanden/fehlend/unbestimmt, Verschachtelung, Wiederholung, Dezimalumformung, Fehler/Budget sowie optionale Beobachtung. Unabhängige neutrale Erwartungswerte und Herkunftspositionen. |
| `HistoryOriginProofTest.kt`, `HistoryFactsTest.kt`, `CheckedCandidateBindingTest.kt`, `ProcessOwnWritesTest.kt`, bestehender Provenienzvertrag und PostgreSQL-Integration | Basiswurzeln, belegte Weitergabe, gebundene Beiträge, legitime eigene Feldbelege, gemeinsam erreichte Referenzen, gültige Altformen, unvollständige neutrale Belegdatensätze, bedarfsgesteuerte Einzelpositionen. Die reine lokale Prüffunktion prüft den vollständigen Beleg ohne Fachwirkung. |
| `CandidateOriginStructureTest.kt` in `blf-testing`, `tools/repo/build-tools-verify.sh`, technische Selbstprobe | Gebaute Hauptklassen beider gepinnter JDKs: obligatorische Wertrepräsentation, geschlossene Erzeugung und frische Vorbereitung ausschließlich am vorgesehenen Typ. Neutrale fehlerhafte technische Fixture liefert den konkreten Strukturfehler; positive Fixture und tatsächliche Hauptklassen erfüllen die Regel. Bestehende Architektur-/Port-Sensoren bleiben. |
| Reguläre speichergebundene Komposition und bestehende reguläre PostgreSQL-Fälle | Technischer Zusammenhang von gebundener Herkunft, tatsächlicher Vorbereitung und persistierter zulässiger Wirkung; die unabhängige Verifikation prüft die stärkere gesamte technische Zusicherung. |

Die lokale H3-Prüfung validiert vor der frischen Vorbereitung die tatsächlich benötigten Wurzeln, sämtliche
normativ notwendigen Nachfolger und die zugehörigen gebundenen Beiträge. Die materielle Herkunft des
geprüften Resultats folgt den autoritativen gespeicherten Fakten. Eine unbelegte erforderliche Zuordnung
führt zum geltenden Fehlerabschluss. Der reguläre `CauseSet` entsteht aus der vollständigen Beitragssammlung
und dem vorhandenen nichtleeren Kontext. Die bestehende ursprüngliche PostgreSQL-Abnahme bleibt offen,
bis die unabhängige Verifikation die gesamte tatsächlich gebaute Leistung überprüft hat.

**Nacharbeit aus dem unabhängigen
[Code-Zwischenreview](../../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-code-review-zwischenstand.md).**
Der geprüfte Urheberwert hat abgelöste Ursprungs- und Akteursmengen; `HistoryOriginProofTest` hält den technischen
Aliaswechsel und die tatsächliche Beitrags-/Kontextvereinigung fest. Gegenwartsbezogene Bindungsfehler gehören
zum vorhandenen Auswertungsfehlerkanal, historisch fehlende erforderliche Fakten zur bisherigen Herkunftsabweisung.
`CheckedCandidateBindingTest` prüft den tatsächlichen Fehlerkanal der technischen Bindung an neutraler Grundlage.
`HistoryFactsTest` ergänzt die unabhängigen erwarteten relevanten und irrelevanten Positions-/Altbestandsbezüge
am realen lokalen Versionspfad. Die JVM-Fitness hält die tatsächlichen Konstruktoraufrufe der geprüften Typen;
neutrale technische Fixtures prüfen fehlende, wiederholte und nicht am erwarteten Besitzer gebundene Aufrufstellen.

Der reguläre PostgreSQL-Fall mit der Prüfrolle ohne Berechtigung vergleicht den gespeicherten Schreibbeleg
seiner Eigenkopie vollständig gegen die unabhängig vor der Ausführung beobachtete Eingabeversion und die
festgelegte Leseposition. Die unveränderte gewöhnliche Kopie erzeugt keinen Feldbeleg; die geänderte Kopie
belegt die konkrete Leseposition. In beiden Fällen enthält der Schreibbeleg die geänderte literale Markierung.
Die Menge der Feldbelege entspricht den fachlich geänderten Positionen (SPEC-441 Nr. 4 f)). Die Instanz- und
Schrittzuordnung und der bestehende Bezug von Regelergebnis,
Zuweisung und Ausführungsaudit werden geprüft. Die regulären Eingänge können dieselbe Urhebermenge liefern.
Die Unterscheidung verschiedener Urheberbeiträge trägt die unabhängige lokale H3-Prüfung mit den
Standwahlfällen im Speicher.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `SourcePseudonymEqualityDurchstichTest` „geführte gleiche Werte behalten Form, Version und Tresorverweis“ | `SourcePseudonymEqualityDurchstichTest` „geführte gleiche Pseudonyme behalten ihre Form und belegen jede frische Schreibung“ | Ziel hält alles |

Der Fall hält die Prüfung des Quellschutzes, des Replays und der Tresorverweise.
Die erwarteten Versionen frischer Schreibungen folgen SPEC-440 Nr. 2 d) und
[ADR-0135](../../adr/0135-positionsnachweis-je-objektversion.md).

### Zustands- und Satztabelle vor Code

| Vertragsstelle und Zustand | Ausgang und Träger |
|---|---|
| `SPEC-441` Nr. 4 f) (1), (2), (4), (5): Version mit Beleg, lesbare Altversion ohne Beleg, fehlende Version, fremder Mandant, Rollback, Bereinigung oder Löschung | Bestehende Persistenzfälle in `ObjectVersionProvenanceIntegrationTest` und `ObjectVersionProvenancePostgresTest` erhalten. Integration ergänzt die Prozessfelder nach Outbox-Bereinigung. Beim Rollback sind Version und Beleg zusammen verworfen. |
| f) (3): wirksames Update mit mehreren vorgeschlagenen Feldern, darunter geändertes, entferntes und unverändertes Feld | Writer-Fall: je geänderter Position ein Beleg mit Instanz-, Schritt- und Command-ID, Ereignis und Urhebern. Die generische Herkunftslesung prüft eine gespeicherte Entfernung separat. Ein `UPDATE_OBJECT` entfernt nach `SPEC-401` Nr. 1 e) (1) keinen Wert. Die Version eines anderen Objekts sowie ein durch CREATE neu angelegtes Objekt sind keine Eigenversion des Auslösers. |
| f) (3), `SPEC-457` Nr. 5: Literal, direkt gelesene vorhandene oder fehlende Position, verwendetes Regelresultat und Branch-Besuch | Gewählte Feldabhängigkeit von Erreichbarkeitsbedingungen unterscheiden, deren Lesepositionen mit Version übernehmen. Leere belegte Abhängigkeit beim Literal. MATCHED und NOT_MATCHED mit konkreter Entscheidung, belegtes NOT_EVALUATED ohne Entscheidungskennung. Branch mit Schritt, Ziel und Wegwechselzahl. Ausgeführte Regel ohne erforderlichen Beleg: Nr. 4 g). Träger: Handler- und Standwahlfälle. Produktiver Ausdruck `result` bleibt bei slice-312. |
| `SPEC-401` Nr. 4 a): eigene Instanz oder andere Instanz bei identischen Principals, Definition und Korrelation | Prozess-Unit: nur belegte Wirkung derselben Instanz für O zulassen. Mehrere Eigenversionen in Commit-Reihenfolge, auch zweimal auf derselben Position. Ein früher auf N festgeschriebener Schritt ändert die Ereignisgrundlage nicht. |
| a): Weg in O erreichbar oder nur in N; typisierte Wirkung in O gleich, verschieden oder Entfernung | Je Attribut separat. Übernahme allein bei erreichbarem Weg **und** gleicher typisierter Wirkung; zwei Felder derselben Version mit unterschiedlichem Ausgang. Entfernung wie gleiche Wertwirkung prüfen, entfernte Position als solche weiterlesen. Ein Literal aus dem O-Weg bleibt sichtbar, dasselbe Literal aus reinem N-Weg fehlt. Prozess-Unit und PostgreSQL-K-2. |
| a), b), `SPEC-456` Nr. 5: Lesung mit und ohne Positionsüberlagerung | Trace O bindet Ereignisversion und für diese Entscheidung gelesene Eigenpositionen in Commit-Reihenfolge, auch gelesene Abwesenheit; Trace N bindet gesperrte Version mit leeren Overlays. Beide nennen die gesperrte Version. Kandidatenvorschau ohne Schreibung oder Wertkopie in der Instanz. |
| b), h) zweiter Fall: fremde Position direkt gelesen, in ein später gelesenes Feld kopiert oder über Regelresultat bzw. Wegbedingung wirksam; irrelevante Fremdänderung als Kontrolle | N liest den gesperrten Stand. Die Urheber des Ereignisses und der relevanten fremden Ursprünge bleiben über eigene Zwischenschritte erhalten. K-2 am produktiven `advance`: O behält den belegten Ereigniswert; die hinzugekommene betroffene Person erhält keine Rolle. Im Test die persistierte Zuweisung und den gewählten Kandidaten prüfen. |
| a), b): konsumierte Warteereignisse und neuester Urheberstand der Träger, auch bei älterem Wert | Der bestehende Wartepfad und die Urheber der Instanz bleiben erhalten. Die zusätzlichen Träger für Relationslesungen und ihre Einrichtung sind gemäß Wellenplan bei slice-061/slice-566. Die Positionsableitung in diesem Slice gilt für das auslösende Objekt. |
| e), h): derselbe verlassene Branch nach Rückwechsel bei Replay, relevanter Eigenänderung oder irrelevanter Fremdänderung; Gegenfälle relevante Fremdänderung und anderer Branch | Bestehende `ProcessWegwechselTest`-Fälle plus Eigenänderung. Auf PostgreSQL den gespeicherten Stand erneut einlesen und zeigen, dass O auch ohne jetzt betroffene hinzugekommene Identität gewählt bleibt. Replay vervielfacht weder Beleg noch Wirkung. |
| g), h): erforderlicher Positions-, Weg- oder Entscheidungsbeleg fehlt; regulär gelöschte Ereignisversion und temporärer Lesefehler als Abgrenzung | Bei dauerhaftem Belegmangel kein Befehl, NO_EFFECT-Erfolg, Command-Eintrag oder Folgeinstanz. FAILED mit wertfreiem Audit `PROVENANCE_MISSING` und `EVALUATION_ERROR` ohne Wiederholung. Die vorhandenen Fälle für gelöschte Version und wiederholbaren Lesefehler behalten ihre Ausgänge. |

Der erste Rotlauf auf dem Startstand mit dem neuen Writer-Fall ergab auf JDK 21 und 25 an Version 2
`processWrite=null` statt des Belegs für `title`. Der anschließende Lauf mit Writer und Prozesskern war grün.
Der PostgreSQL-Kopiefall verwendet zwei `UPDATE_OBJECT` und eine Textmarkierung am ausgewählten Ziel. Er liest
den Auswahlnachweis. Ein zweites Paket verbindet denselben Kopierschritt und Branch mit dem produktiven Rollenhandler.
Die Kontrolle verwendet eine Rolle ohne Permissions und zwei reguläre Delegaten. Sie prüft ohne und mit Änderung
zum zweiten Delegaten die einzige aktive Zuweisung und die Benachrichtigung des Sollzustands. Den Pfad mit einer
hinzugekommenen betroffenen Identität fährt der Markierungsfall.
Replay, Eigenänderung und eine irrelevante Fremdänderung werden im
Rückwechsel-Fall anhand der erneut gelesenen `branch_returns` geprüft.
Bei aktiven Bestandsinstanzen zeigt der Prozess-Command-Eintrag, ob ein früherer wirksamer Objektbefehl ohne
entsprechenden Versionsbezug geblieben ist. Der Fall unterscheidet APPLIED von NO_EFFECT.
Bei gleicher gespeicherter Pseudonymform benennt der Schreibschritt die
Position unabhängig vom Feldbeleg. Der Unitfall prüft den vollständigen Beleg, den fehlenden Feldbeleg, Alteinträge
mit APPLIED und NO_EFFECT sowie eine vom Schreiben unberührte Position.
Bei einer fremden Prozessschreibung bindet der Leser den angegebenen Schritt an die Definition der schreibenden
Instanz. Eine gleiche Form mit fehlendem Feldbeleg wird nur bei unabhängiger Zuordnung zum Nachbarfeld als unberührt
gelesen. Der Writer-Fall beobachtet APPLIED und danach NO_EFFECT samt unveränderter Version. Die Quellenlesung und die
Rückwechselgrenze prüfen je die fremde Schreibung, den belegten Nachbarn und den nicht mehr auflösbaren Schreiber.

Drei isolierte Änderungen an den Eingängen von `ProcessOwnWritesTest` nach Übernahme von `1303cd821` ergaben auf
JDK 21 und 25 je drei fehlgeschlagene Fälle. Jede Variante behielt das Orakel des zuvor grünen Ausgangsfalls bei.

| Geänderter Eingang | Fall und beobachteter Ausgang |
|---|---|
| Das Gatter für das Literal gilt bereits in der Ereignisversion. | „das Literal eines allein auf N erreichten Schritts bleibt aus O“ liest in O `fest` statt `anfang`. |
| Die Fremdversion vor der Kopie trägt als Urheber P1. | „zwei Positionen derselben Eigenversion haben unterschiedliche Grundlagen“ liest nach der Kopie nur P1 statt P1 und P3. |
| Eine andere Instanz schreibt nach der Rückwechselgrenze dieselbe Position. | „Rückwechsel unterscheidet eigene und fremde Schreibung an derselben Position“ liest `foreignSince=true` statt `false`. |

Die drei Fehlermeldungen betreffen Kandidatenwert, Urhebermenge und Rückwechsel. Der produktive Standwähler blieb
für diese Eingangspaarungen unverändert. Der E2E-Lauf folgt der Closure-Pflicht aus §2.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md) und
[slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) liegen in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Belege verlangen eine neue Form von
  `ProcessWriteProvenance` mit Upgrade gespeicherter Herkunft; das wird ein eigener Slice davor.

- `in-progress` → `open` (Unterbrechung des Laufs): Der Operator entscheidet nach Inkrafttreten dieses Triggers
  ausdrücklich über die Aussetzung und lässt die Priorität der Wiederaufnahme offen. Voraussetzung dafür ist,
  dass die unabhängige Verifikation F-1 als offen führt und die unabhängige Prüfung des vorgeschlagenen
  produktiven Herkunftsvertrags keinen vollständigen ausführbaren Abnahmeweg bestätigt.
- Vor der Rückführung verankert der Planner hier den tatsächlichen Beschluss, den letzten Verifikationsbericht
  mit dessen Prüfstand, die unabhängige Beurteilung des Abnahmewegs und die erhaltene Zweigspitze. Die Berichte
  bleiben über ihren Pfad und den dazugehörigen Commit im erhaltenen Zweig auflösbar.
  Zweig, Arbeitsbaum und Belege bleiben erhalten. Die DoD und die Zuständigkeit für den Befund bleiben bei diesem
  Slice. Die Reservierung der Schreibpfade endet mit der Rückführung; der Planner setzt `Verantwortlich:` auf
  `—` und benennt die bisherige Verantwortung im Beschlussbeleg.
- Wiederaufnahme nach einer solchen Unterbrechung: Der Verantwortliche benennt einen konkret verfügbaren
  und unabhängig bestätigten vollständigen Abnahmeweg für F-1. Nach Priorisierung
  gelten der Starttrigger oben, der Abgleich der tatsächlichen Schreibpfade, ein freier Lauf und der Anspruch
  auf `main`. Die Verifikation entscheidet später am integrierbaren Stand über den Befund.

**Rückführungsgrund (2026-12-21).** Die ausdrückliche Freigabe des Operators umfasst die Umplanung
und die Rückführung nach Wirksamwerden des Trigger-Commits `61a0563f9`; die Wiederaufnahme bleibt offen.
Bisher verantwortlich: Codex (Implementer), Zweig `slice-545`, erhaltene Spitze `2e044c0fa`.
F-1 ist offen gemäß den Berichten im Verzeichnis `docs/reviews/` des erhaltenen Zweigs:
`2026-12-20-slice-545-rollenvergabe-nachverifikation.md` und
`2026-12-21-slice-545-stufe3-verifikation.md` (Prüfstand `c90905b1d`, Bericht in `61fa48af6`).
`2026-12-21-slice-545-abnahmeweg-review.md` (`2e044c0fa`) bestätigt die fehlende
vollständige Abnahmemöglichkeit für den Herkunftsvertrag. Der Worktree bleibt für die Wiederaufnahme erhalten.

**Wiederaufnahme (2026-12-21).** Der Operator hat den gemeinsam nachgeprüften Entwurf der wertgebundenen
Herkunft R2 und die Wiederaufnahme freigegeben. Der Bericht
`2026-12-21-slice-545-wertgebundene-herkunft-nachschau.md` im Reviewverzeichnis des wiederaufzunehmenden Zweigs
bestätigt die konkrete Vor-Bau-Machbarkeit des vollständigen Bau- und Nachweisplans.
Der neue Bauauftrag folgt der angenommenen Spezifikation; §3 wird vor der Produktänderung auf die im
gemeinsam geprüften Entwurf ausgewiesene Datei- und Abnahmeplanung nachgezogen. Unabhängige Beurteilung
der tatsächlich gebauten vollständigen Leistung sowie die bisherige Abnahmepflicht bleiben Teil der Closure;
F-1 bleibt offen. Der erhaltene Zweig wird nach dem Anspruch um den aktuellen Hauptzweigstand ergänzt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

DoD vollständig, Review-Report liegt vor, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Die Belege je Position vergrößern die Versionsherkunft so, dass das Schreiben eines Objekts messbar langsamer wird —
  **Ausgang:** weiter offen. In einer Wegwerfkopie des Slice nach Übernahme von `1303cd821` durchlief die PG-Probe
  pro Paar denselben Objekt-Update mit Outbox-Eintrag, Versionsherkunft und Commit. Er erfasste die Zeit unmittelbar
  vor dem Update bis zur Rückkehr aus dem Commit. Eine Variante speichert einen Positionsbeleg mit je einer Lesung,
  Entscheidung und Verzweigung. Die andere speichert dieselbe allgemeine Herkunft ohne Positionsbeleg. Nach zwölf
  Aufwärmpaaren wechselte die Reihenfolge bei den 60 Messpaaren. Median ohne Beleg 12,611 ms, mit Beleg 13,035 ms.
  Der Median der gepaarten Differenz war +0,338 ms, die Quartile waren −1,263 und +1,733 ms. Bei 35 Paaren dauerte die
  Variante mit Beleg länger. Die Streuung umfasst beide Vorzeichen. Weitere Feldanzahlen und Lasten sind unvermessen.
  [Beobachtungsbeleg](../observations/BEO-ALL/aufwand-der-positionsherkunft-unter-weiterer-last-ungemessen/evidence/slice-545.md).
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** entfallen für die vollständige geschuldete Schutzimplikation im gebundenen direkten Profil.
  Die drei Eingangspaarungen in §3, die unabhängig bestätigten lokalen Struktur- und Semantikprüfglieder
  mit ihren neutralen Gegenfällen und der tatsächliche reguläre Kompositionsnachweis tragen die angenommene
  Fitness nach [ADR-0146](../../adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md).
  Die [Abschlussverifikation](../../../reviews/2026-12-21-slice-545-adr-0146-abschlussverifikation.md) schließt F-1/V-1.
  Der [Beobachtungsbeleg](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-545.md) hält
  die ursprüngliche Abnahmelücke und ihre Auflösung fest.

## 7. Closure-Notiz

Früherer Abnahmebefund zu Lieferpunkt 3 und SPEC-401 Nr. 4 h)
([Verifikation F-1](../../../reviews/2026-12-20-slice-545-verifikation.md)): Der Fall zur Eigenkopie
beobachtet die Auswahl und die Zielmarkierung. Der Rollenfall beobachtet die Zuweisung unter zwei zulässigen
Delegaten. Auf diesem Prüfstand fehlte ein gemeinsamer Ausführungsbeleg für den Rollenbestand der betroffenen Person
im Schutzfall.
Die [Nachverifikation der Rollenvergabe](../../../reviews/2026-12-20-slice-545-rollenvergabe-nachverifikation.md)
bestätigt F-2 auf dem damaligen E2E-Stand. Für die zusätzliche SQL-Assertion stand die Ausführung aus.

In `ProzessRechteFixture.state().assignments` liest die SQL-Abfrage `iam_role_assignment` für `tenant.value`.
Die betroffene Person ist über `identity == test.own` bestimmbar. Die Fixture legt die Rolle und den
Principal-Link zu dieser Identität an. Die Person hat zu Beginn keine Zuweisung. Der Fall lädt das Paket
`ProzessEigenwirkungPakete.EIGENKOPIE`. Dessen beide Objektbefehle schreiben Attribute. `followUps` liest
die Kennungen der Folgeinstanzen. Ob die Zielmarkierung `original` oder `test.own` trifft, lässt die Rollenliste
der Person in beiden Fällen leer. Ein Vorher-Nachher-Vergleich dieser Liste unterscheidet die Zielwahl daher nicht.

Die Prüfungen vor der Rückführung liefen auf `2e1f4b794` mit Hauptzweig `ff91ed37f`. Der Gate-Stempel und die drei
Laufnachweise unter `build/e2e/embedded/` nennen diesen HEAD. Jeder E2E-Nachweis meldet einen sauberen Stand
und Exit 0. Die JUnit-Berichte zählen bei allen drei Tasks jeweils null ausgelassene und null fehlerhafte Fälle.

| Target | Ausgeführte Fälle | Dauer |
|---|---|---|
| `make e2e-embedded` | `durchstichTest` 189 | 379,73 s |
| `make keycloak-e2e-embedded` | `keycloakTest` 12 und `ganzerWegTest` 1 | 165,07 s |

Zu F-2 prüft `ProzessStandwahlPostgresTest` auf beiden Wegen das Literal „belegt“. Die Eigenkopie auf dem
in O erreichbaren Weg bestand in 6,914 s. Der nur in N erreichbare Schreibschritt bestand in 2,822 s und
las nach dem Rückwechsel wieder „ereignis“. Der getrennte Kontrollfall zur zulässigen Rollenzuweisung
bestand in 3,447 s. Die Integrationsprüfung meldete fünf Einheiten PASS, der Vertragslauf 589 Fälle PASS.
Die Abdeckungsmatrix zählt 2847 Fälle mit Kennung, 592 Festlegungen ohne Nachweis und null Formbefunde.

### Wiederaufnahme: tatsächlich ausgeführte Nachweise

Die [Code-Nachschau](../../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-code-nachschau.md) auf
`2488756aa` schließt die drei Befunde des Code-Zwischenreviews. Der erste reguläre PostgreSQL-Lauf dieses
Stands meldete 188 von 189 Fällen PASS und einen Fehler im neuen lesenden Orakel (316,747 s).
Die unabhängige [Orakel-Nachschau](../../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-c-orakel-nachtrag.md)
auf `e498f1f61` bestätigt die vollständige Positionsmengenerwartung gemäß SPEC-441 Nr. 4 f) (3).
Der Funktionslängenbefund des nachfolgenden Gates ist durch den rein strukturellen Testhelferauszug in
`d2e778ef2` behoben. Beide regulären Fachhandlungen und der geprüfte Produktcode bleiben erhalten.

Auf dem sauberen Stand `d2e778ef2` meldete `make gates` Exit 0. Sein HEAD-Stempel entspricht dem Prüfstand.
Der Vertragslauf zählt 589 Fälle PASS, alle Integrationsstempel sind gültig. `make spec-abdeckung` zählt 2900
Fälle mit Kennung, 592 Festlegungen ohne Nachweis und null Befunde. Die drei E2E-Laufnachweise unter
`build/e2e/embedded/` nennen exakt diesen Commit, `sauber=ja` und Exit 0. Ihre JUnit-Berichte enthalten
insgesamt 202 ausgeführte Fälle, null Fehler und null ausgelassene Fälle.

| Target | Ausgeführte Fälle | Dauer |
|---|---|---|
| `make e2e-embedded` | `durchstichTest` 189 | 320,014 s |
| `make keycloak-e2e-embedded` | `keycloakTest` 12 und `ganzerWegTest` 1 | 143,045 s |

Der konkrete reguläre Rollenfall von `ProzessStandwahlPostgresTest` bestand mit dem präzisierten
Feldbeleg- und Ursachenorakel in 3,04 s. Die unabhängige
[Stärkeverifikation](../../../reviews/2026-12-21-slice-545-wertgebundene-herkunft-verifikation.md)
bestätigt den konstruktiven technischen Satz H1/H2/H3/B/P/T/C am tatsächlichen Produkt. Auf diesem Prüfstand
standen die besondere Abnahme und F-1 bis zur Annahme der normativen Fitness-Präzisierung offen.

Der zusätzlich gefahrene `make e2e-report` erzeugt zu denselben grünen Laufnachweisen die Berichte und
Matrix unter `build/e2e-report/`. Der Sensor meldet 249 Befunde, davon 49 Anforderungen ohne bestandenes
kataloggebundenes Szenario und 200 Fälle ohne Szenariozuordnung. Die
[unabhängige Bewertung](../../../reviews/2026-12-21-slice-545-e2e-report-bewertung.md) ordnet die
globale Zuordnung der vollständigen Kompositions- und Release-Abnahme zu. Der konkrete reguläre Rollenfall
war bereits vor Wiederaufnahme ohne Katalog-Kennung vorhanden.

Der KDoc-Nachtrag dieses Falls kennzeichnet die tatsächlich geprüften Anforderungsanteile und den vollständigen
Feldbeleg nach [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 f) und 5.
Die neu erzeugte Matrix zählt 2900 Fälle mit Kennung, 591 Festlegungen ohne Nachweis und null Formbefunde.
Der Diff am Testquelltext besteht aus drei hinzugefügten `@spec`-Zeilen. Nach SPEC-542 Anm. 10 Nr. 6 b) und 7
sowie [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) Nr. 1 ist auch dieser
KDoc-Nachtrag unter `referenzanwendung/` ein Auslöser des erneuten E2E-Laufs am endgültigen Closure-Stand.

### Angenommene normative Fitness-Präzisierung

Der Operator hat [ADR-0146](../../adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md) und die
dazugehörige Spezifikation R3 für den bereits tatsächlich verifizierten konstruktiven Nachweis angenommen.
Der gemeinsame [Review](../../../reviews/2026-12-21-slice-545-adr-0146-spec-review.md) und die
[Nachschau](../../../reviews/2026-12-21-slice-545-adr-0146-spec-nachschau.md) bestätigen die Fassung.
Die unveränderte eingefrorene [Stärkematrix](../../../reviews/2026-12-21-slice-545-adr-0146-staerkematrix.txt)
führt die tatsächlich vorliegenden Prüfglieder und den Normabgleich. Der übernommene Patch trägt SHA-256
`c4461bb8019e78fbc17f41572461112d891d4bad96c36357703bb4817ded837b` aus dem geprüften Freigabemanifest.
Die normative Nachweisform für den dritten Lieferpunkt gilt im abgegrenzten tatsächlich gebundenen direkten
Profil. Die vollständige fachliche Schutzwirkung, alle übrigen Nachweise sowie die unabhängige Bestätigung
des endgültigen Lieferstands sind verbindlich. `main` mit den parallelen Ansprüchen auf `96e417390` ist vor
dem endgültigen Prüflauf übernommen (`f37bc7296`). Die tatsächliche Closure-Abnahme erfolgt auf diesem
zusammengeführten und normativ geprägten Stand.

### Endgültige ausgeführte Closure-Abnahme

Der saubere normativ geprägte Stand `ed13b6aff` enthält den letzten Merge von `main` (`96e417390`).
`make gates` meldet Exit 0 und seinen exakt zugehörigen HEAD-Stempel. Die Vertragsprüfung zählt 589 Fälle PASS.
`make integration-test` meldet fünf gültige Einheiten PASS, einschließlich einer tatsächlich gefahrenen
Archivstichprobe. `make spec-abdeckung` wurde nach dem Main-Merge neu erzeugt und zählt 2900 Fälle mit Kennung,
591 Festlegungen ohne Nachweis und null Formbefunde. Die erzeugte Matrix und die gültigen Stempel sind bytegleich
ihren eingecheckten Fassungen. Die Dokumentenprüfung meldet 3254 Dateien und null Befunde.

| Target auf `ed13b6aff` | Ausgeführte Fälle | Exit | Dauer |
|---|---|---|---|
| `make e2e-embedded` | `durchstichTest` 189 | 0 | 377,656 s |
| `make keycloak-e2e-embedded` | `keycloakTest` 12 und `ganzerWegTest` 1 | 0 | 163,251 s |

Die drei tatsächlichen Laufnachweise unter `build/e2e/embedded/` nennen exakt `ed13b6aff`, `sauber=ja`, Exit 0
und denselben Artefakt-Digest `sha256:37a15f68db7a3ad0699409baca33907602c95fdf65109b0999f614bcb2a0daf1`.
Die JUnit-Berichte zählen 202 ausgeführte Fälle, null Fehler und null ausgelassene Fälle. Der konkrete reguläre
Rollenfall in `ProzessStandwahlPostgresTest` besteht einschließlich der tatsächlichen Feld-, Entscheidungs-,
Ursprungs- und Wirkungsbelege in 3,391 s. Serielle Laufzeit beider E2E-Targets 540,907 s.
Die unabhängige [Abschlussverifikation](../../../reviews/2026-12-21-slice-545-adr-0146-abschlussverifikation.md)
bestätigt F-1/V-1 im angenommenen Geltungsbereich als geschlossen und meldet null neue Befunde.

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

- **Was hat funktioniert:** Die tatsächlichen Positions- und Wegbelege bleiben nach Bereinigung der Outbox lesbar.
  Wert- und Versionsbindung, Eigenänderungen und historische Herkunft sind durch die unabhängigen Prüfglieder
  bis zur regulären gespeicherten Wirkung bestätigt. Die
  [Abschlussverifikation](../../../reviews/2026-12-21-slice-545-adr-0146-abschlussverifikation.md) bestätigt alle
  Lieferpunkte, F-1/V-1 geschlossen, keine neuen Befunde. Beide seriellen Closure-E2E-Targets bestanden
  auf `ed13b6aff` alle 202 Fälle in 540,907 s.
- **Was ging anders als geplant:** Der ursprüngliche Abnahmebefund verlangte eine vollständige Begründung der
  historischen Schutzwirkung. Nach Rückführung und Wiederaufnahme wurde der stärkere konstruktive Vertrag
  aus den tatsächlich unabhängigen Struktur-, Semantik-, Speicher- und Kompositionsbelegen hergeleitet und
  gemäß [ADR-0146](../../adr/0146-konstruktiver-nachweis-der-historischen-schutzwirkung.md) angenommen.
  Der reguläre Durchstich und seine tatsächlichen Feld-, Herkunfts- und Wirkungsbelege gehören zur angenommenen
  Fitness; die [Stärkematrix](../../../reviews/2026-12-21-slice-545-adr-0146-staerkematrix.txt) hält ihre
  fachliche Implikation fest. Die globale E2E-Katalogzuordnung führt weiterhin 249 Befunde; die
  [unabhängige Bewertung](../../../reviews/2026-12-21-slice-545-e2e-report-bewertung.md) weist ihre
  vollständige Zuordnung den Kompositions- und Release-Trägern der Wellen 007 und 008 zu. Die konkrete
  Tagpflicht der geänderten Fälle ist erfüllt.
- **Steering-Loop-Eintrag:** Stärkere konstruktive Nachweise verbinden die vollständige fachliche Zusage
  über die tatsächlich gebundenen Erzeuger, geprüften lokalen Invarianten und die persistierte reguläre Wirkung.
  Der unabhängige Stärkebeweis mit tatsächlich ausgeführten, trennenden neutralen Prüfgliedern geht der
  Annahme der präzisen Fitness voraus; die anschließende Verifikation hält deren Geltungsbereich und
  den endgültigen Lieferstand gegen die Annahme.
  liegt in: `spec/specification.md §SPEC-401 Nr. 4 j)` · seit slice-545
- **Beobachtungs-Register (`../observations/`):**
  [Dauer der Durchstiche](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-545.md)
  (540,907 s bei T3 1200 s),
  [Abnahmelücke](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-545.md)
  und [offener Leistungsumfang](../observations/BEO-ALL/aufwand-der-positionsherkunft-unter-weiterer-last-ungemessen/evidence/slice-545.md).
- **Folge-Slices:** [slice-061](../in-progress/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) übernimmt
  die Standwahl am auslösenden Objekt als Eingang für weitere Urheber- und Relationspfade.
  [slice-434](../open/slice-434-reaktionen-der-objektpfade-der-engine-in-der-spezifikation-festlegen.md)
  und [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  übernehmen die geschlossenen Vorgänger gemäß Wellenplan. Die kompositionsübergreifende Release-Katalogmatrix
  bleibt bei den dafür vorgesehenen Kompositions- und Release-Wellen in der
  [Roadmap](../in-progress/roadmap.md).
- **Risiken aus §6:** Das Leistungsrisiko für weitere Feldanzahlen und Lasten bleibt offen und ist im Register
  verankert. Die ursprüngliche Schutz-Abnahmelücke ist durch die tatsächlich bestätigte angenommene Fitness
  geschlossen. Die nächste Wellen-Closure prüft die drei Paarungen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` als Risiko in §6.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
