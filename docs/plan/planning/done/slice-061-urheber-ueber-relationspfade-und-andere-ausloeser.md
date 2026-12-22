# Slice slice-061: Urheber über Relationspfade und andere Auslöser: Träger und Einrichtung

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
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) (Scope);
[ADR-0072](../../adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
[ADR-0021](../../adr/0021-workflow-engine.md),
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md).

**Berührte Spec-Stellen:** `SPEC-001` · `SPEC-402` Nr. 7 und 8 · `SPEC-004` j) · `SPEC-057` (`SEC-53`, `SEC-103` h)) ·
`SPEC-124` · `SPEC-125` j) · `SPEC-253` Nr. 10 c) · `SPEC-309` Nr. 3 k) · `SPEC-340` Nr. 1 und 5 c) ·
`SPEC-386` Nr. 8 und 9 · `SPEC-401` Nr. 2 bis 4 · `SPEC-406` · `SPEC-440` Nr. 2, 3 und 6 k) ·
`SPEC-441` Nr. 4 g) und Nr. 9 (`PERS-CT-29`) · `SPEC-462` · `SPEC-465` · `ARC-004` · `ARC-087`

**Verantwortlich:** Codex (Implementer), Zweig slice-061.

**Autor:** Claude Code. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Bedrohung, im Wortlaut** (Grenze `ARC-004` mit `ARC-087`; Eigenschaft, die sie verletzt: die Urheber nach
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) und die Prüfung auf Vorteile, Fall `SEC-53`
zu `THR-046`): Eine Prozessinstanz liest beim Schritt auch Objekte, die eine Regel oder ein Befehlsfeld über Relationen
erreicht, und Instanzen entstehen auch aus anderen Ereignissen als `ObjectChanged.v2` (`RelationChanged.v2`,
deklarierte Ereignisse). Ändert eine Person ein so gelesenes Objekt oder eine Beziehung zu ihren Gunsten, nachdem die
Instanz entstanden ist, prüft die Instanz ihre Wirkung allein gegen die Urheber ihres Ereignisses und des auslösenden
Objekts. Beispiel: Die Regel liest die Abteilung über die Relation `x_abteilung`; P2 hängt sich an eine andere
Abteilung, während die Instanz von P1 läuft, und die Instanz weist P2 mit den Urhebern {P1} eine Rolle zu.

**Ziel:** Die Urheber, die eine Instanz bei ihrer Wirkung trägt, umfassen auch die Urheber der Objekte und Beziehungen,
die sie über Relationen liest, und gelten für jede Art von Auslöser. Wie, legt
[ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) fest (angenommen am
2026-12-19, Ausgang *gemindert*): Jede Position, Kantenmenge und Zuweisungslage hat eine Urhebermenge, die nur wächst
und die jeder Schreibweg vereinigt; jede Lesung eines Schritts bringt sie aus dem neuesten Stand mit, für O und N
gleich; Bestand ohne Träger ist `unknown`, ohne Übernahme. Die Sätze stehen in `SPEC-402` Nr. 7 und den Stellen
oben.

**Schnitt** (2026-12-19, Planner, Einsortierung nach
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md); Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 061a): Dieser Slice baut die
Träger und die Einrichtung — `StandCauseStore`, die Pflichtangabe `causes`, die Vereinigung in jedem Schreibweg samt
den Verwendern in `open-iam-identity` und `open-iam-access` und das Upgrade mit `unknown`. Die Lesungen des Schritts,
den Auslöser `RelationChanged.v2` in `EventTrigger` (Eingang: slice-444 §1) und die Fälle `SEC-53` im Durchstich trägt
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md), der nach diesem Slice
startet. Die
Bedrohung oben mindern beide zusammen; dieser Slice allein schließt sie nicht.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Lesungen eines Schritts (`SPEC-402` Nr. 7 d) bis i)), `results[].causes`, die Urheber der Wirkung, der Auslöser
  `RelationChanged.v2` in `EventTrigger` und die Fälle `SEC-53` —
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md); Schnitt vom
  2026-12-19, weil drei
  schwere Liefer-Punkte über sieben Module einen Lauf übersteigen.
- Das auslösende Objekt selbst — die Entscheidung auf dem Stand des Ereignisses, zerlegt in `slice-057` (Grundlage der
  Instanz), [slice-543](../done/slice-543-standwahl-ohne-eigenaenderungen.md),
  [slice-544](../done/slice-544-wegwechsel-mit-rueckwechselgrenze.md) und
  [slice-545](../done/slice-545-eigenaenderungen-mit-positionsbelegen.md).
- Prüfung auf Vorteile über den Weg hinaus, den die Instanz geht (`SPEC-386`, `SPEC-404`) — `wave-005-iam`.
- Das Verwerfen über den noch zu bauenden `RecalculationJobPort` mit seinen Wirkungen nach SPEC-004 l) trägt
  [slice-522](../open/slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md). Das Ende des Vermerks
  des Verwerfens und die noch zu bauende Bestätigung über `UndeterminedValuePort` tragen
  [slice-417](../open/slice-417-vermerk-des-verwerfens-mit-der-naechsten-berechnung-enden-lassen.md) und
  [slice-512](../open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md). Sie verwenden denselben
  verbindlichen Speicher-/Urhebervertrag, den 061 für die bereits vorhandenen produktiven Berechnungswege baut.
  Die Überholungsentscheidung zu SPEC-004 j)/l) trägt
  [slice-174](../open/slice-174-ueberholter-wert-ohne-wertaenderung-und-nachlesen-der-einarbeitung.md).
- Die nachfolgend normierten Standarten `Link`, `Offers`, `Protection` und die Bestätigungsteile von
  `PERS-CT-29` haben die tatsächlichen Träger 315, 561, 563 und 562; die Basis- und Ergänzungsfälle
  laufen im selben gemeinsamen Vertragsbestand. SPEC-441 Nr. 4 g) und Nr. 9 bleiben vollständig verbindlich.
- Bedingungen außerhalb der Stände nach
  [ADR-0130](../../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md) (Einzelschreiber,
  `Offers`, Policy-Bedingung und weitere Fachwege) —
  [slice-561](../open/slice-561-einzelschreiber-angebotslage-und-verknuepfungslage-bauen.md); `Link`, die
  beiden Fachschreiber mit den nötigen W4-Restore-Wegen und `ARCH-NEG-41`/`-42` trägt
  [slice-315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md). Schutzlage und Bestätigung —
  [slice-563](../open/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) und
  [slice-562](../open/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md). Sie setzen diesen
  Slice voraus.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Träger: `StandCauseStore` mit beiden Persistenzadaptern; `causes` als Pflichtangabe an `ObjectStore.insert` und
      `update`, `RelationStore.insert` und `delete`; vollständige Bindung der obligatorischen `writtenProperties`
      mit der Urheberzuordnung und erwarteten neuen Version nach SPEC-441 Nr. 4 g) (2)
      ([ADR-0150](../../adr/0150-gebundene-schreibmenge-der-objektpersistenz.md), nach Annahme);
      Vereinigung ohne Version in `ObjectWriter.apply`, beim Zurückschreiben, bei der normierten Vermerkwirkung,
      der Kontofortschreibung, über `DormantRelationWriter` und in der Zuweisungsschranke
      (`SPEC-402` Nr. 7 b), c), g),
      `SPEC-441` Nr. 4 g)); die Zuweisungsschranke vereinigt auch ohne Wertänderung und prüft die
      einschlägigen Stände nach SPEC-402 Nr. 7 f) Einleitung. Jeder angelegte Träger beginnt mit der Ersatzmenge
      nach `SPEC-402` Nr. 7 h); die zugehörigen
      Basisfälle von `PERS-CT-29` zu Positionen, Kanten, Zuweisungslage, Setup, Wiederholung, Mandant,
      Rollback und Gültigkeit einschließlich ihrer bisherigen Gegenproben sind vollständig nachgewiesen.
      Objekt-Trägerentfernung und die vollständige mandantenbezogene `eraseTenant`-Operation nach
      SPEC-441 Nr. 4 g)/9 sind samt tatsächlichen anwendbaren ISO-Fällen nach SPEC-304 Nr. 1 an beiden
      Adaptern belegt. Der neue Port mit `portId` `stand-cause-store` ist im geschlossenen Katalog nach
      SPEC-299 Nr. 6 und mit öffentlichem Testkit-Einstieg registriert. Die ausgeführten Basisfälle
      erscheinen in beiden tatsächlichen Vertragsberichten als Teilfälle von PERS-CT-29 nach SPEC-081;
      der Teil-Vermerk nennt die noch ausstehenden Link-, Offers-, Protection- und Bestätigungsanteile.
      315, 561, 563 und 562 führen diesen Teil-Vermerk nach ihren tatsächlich ausgeführten Ergänzungen
      fort; allein der vollständige ausgeführte Vertragsfall erlaubt den vollständigen Nachweis.
- [x] Einrichtung: Das Upgrade schreibt `$id` mit `unknown` je bestehendem Objekt und den Einrichtungsstand je Typ,
      ein `CAUSES_UNKNOWN` je Mandant, `blf.causes.unknown` zählt einmal (`SPEC-402` Nr. 7 j), `SPEC-406`); die
      Anwenderdokumentation nennt die Folgen nach `SPEC-402` Nr. 7 k).
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] `make gates` grün; `make stempel-check` mit gültigen Integrations- und Generatorstempeln. Bei Bedarf
      `make integration-test` und die tatsächlich erzeugten Stempel. Auslöser nach SPEC-542 Anm. 10 Nr. 7
      verpflichten die seriellen Closure-E2Es `make e2e-embedded` und `make keycloak-e2e-embedded`.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — im Repo **mit** Wellen von der nächsten
      Welle-Closure (auch für Slices ohne Wellen-Zugehörigkeit).
 (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Persistence.kt`, neuer `StandCauseStore.kt` in demselben Paket | update / neu | Normierter gemeinsamer Basisvertrag, Pflicht-CauseSet an den tatsächlichen Objekt-/Relationsspeichern; obligatorischer fachlich benannter Schreibumfang an der Objektaktualisierung und vollständige Ursachenzuordnung. |
| `blf/adapters/driven/blf-persistence-postgresql` Hauptquellen `PostgresStores.kt`, `PostgresRegisteredObjectStore.kt`, `PostgresSchema.kt`, `SnapshotSchemaTables.kt`, neuer `PostgresStandCauseStore.kt` | update / neu | Beide produktiven Objektpfade, RelationStore, gemeinsamer Transaktionsvertrag, neutrale Adapter-Tabellen und Basisträger. |
| `blf/testing/blf-testing` Testkit `MemoryObjectAndRelationStores.kt`, `MemoryDatabase.kt`, `MemoryPersistence.kt`, neuer `MemoryStandCauseStore.kt`; `ObjectStoreContract.kt`, `RelationStoreContract.kt`, gemeinsamer `StandCauseStoreContract.kt` und vorhandene `ContractCases.kt`, `ContractReport.kt`, `MemoryContracts.kt` | update / neu | Tatsächliche In-Memory-Bindung und reguläre geteilte PERS-CT-29-Vertragsfälle für die zugeordneten Abschnitte. Spätere 315/561/563/562 ergänzen genau denselben Vertragsbestand. |
| `blf/core/blf-engine` Hauptquellen `EngineObjectWriter.kt`, `ObjectComponent.kt`, `ObjectRelationWriter.kt`, `ObjectWriteBack.kt`, `ObjectDeletionCleanup.kt`, `RecalculationPreparation.kt`, `RelationExpressionReads.kt`, `RecalculationRunner.kt`, `RecalculationRightCheck.kt` | update / abgleichen | Alle tatsächlichen regulären Schreib- und Löschwege zur gemeinsamen Position, Kante und deren Herkunft; je Ergebnisattribut der tatsächlich benannte Eingangsstand einschließlich Kanten, Rückschreiben, Gleichwert-Bestätigung und normierte Vermerkwirkung mit dem jeweiligen Auftrags-CAS. |
| `iam/application/open-iam-identity`: `IdentityMutationParticipant.kt`, `RecordDormancy.kt`, neuer gemeinsamer `DormantRelationWriter.kt`; `iam/application/open-iam-access`: `AssignmentGate.kt`, `RecordEffectiveRoles.kt`; `iam/application/open-iam-provisioning`: `Accounts.kt`, `OrderProcessor.kt` (tatsächlicher VERIFIED-Vertrag) | update / neu / abgleichen | Tatsächliche schon vorhandene Produkt-Aufrufer der geänderten Store-Verträge, ruhende Beziehungen und Zuweisungslage einschließlich der vertraglichen Herkunftsfortschreibung, gleicher und entfallender Konto-Eigenschaften unter ihrer Auftragsherkunft. |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/`: `Referenzschema.kt`, `komposition/Basiskomposition.kt`, `komposition/BlfModelComposition.kt`, externer Einrichtungs-/Upgrade-Träger nach dem vorhandenen Muster `ObjectVersionProvenanceUpgrade.kt` | update / neu | Tatsächlich gebundene Speicher beider normalen Kompositionen, neutraler Schema- und einmaliger externer Bestandsweg einschließlich Setup, Audit und dokumentierter Wirkung. |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/fixtures/ddl/`, insbesondere `referenzschema/schema.yaml`, `schema.sql` und neues neutrales Einrichtungs-/Upgrade-Paar; `docs/referenzanwendung/registry-text-upgrade.md`, `docs/user/betrieb-restore.md` | update / neu | Die vorhandenen Generator- und Integrationspfade halten Schemaeingang, tatsächlichen Altbestand und fachliche Einrichtung zusammen. |
| `PostgresObjectStoreTest.kt`, `PostgresRegisteredObjectStoreTest.kt`, `PostgresRelationStoreTest.kt` (Persistenz); `EngineObjectWriterTest.kt`, `ObjectPortDeletionReplayTest.kt`, `RecalculationTest.kt`, `RecalculationRightCheckTest.kt` (Engine/Testkit); `MutationParticipantTest.kt`, `DormancyTest.kt` (Identity); `AssignmentGateTest.kt` (Access); `KontoTest.kt` (Provisioning) | update / neu | Regulärer Speicher-/Fachtest der tatsächlichen vorhandenen Aufrufer, vollständige Beobachtung der Standwerte und Folgen. Weitere konkrete Aufrufer per Suchabgleich der verpflichtenden Signatur anpassen. |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql/PersistenzVertragsfaelleTest.kt`; produktive Speicherbindung und bestehende `RecordErasure.kt` | update | Gemeinsamer Vertragslauf am realen PostgreSQL-Adapter, Objekt-/Mandantenträgerentfernung und Erasure-Speicherintegration des neuen Ports. |
| `referenzanwendung/src/durchstich/`: `ObjectDeletionCleanupDurchstichTest.kt`, `ObjectVersionProvenancePostgresTest.kt`, `RegistryObjectPortDurchstichTest.kt`, `ModelRecalculationPostgresTest.kt`, neuer Standursprungs-/Einrichtungsdurchstich; PostgreSQL-Integrationsfälle entsprechend dem tatsächlichen Upgrade-Träger | update / neu | Produktive Anwendung und echter Altbestand, vollständige Schemaableitung, wiederholbare Einrichtung, konsistente Herkunft nach Commit/Rücklauf, Audit und Mandantengrenze. |
| `tools/repo/ports/driven.tsv`, `tools/repo/ports/signaturstand.txt`, `repo.mk` bei erforderlichem Upgrade-Target, `harness/README.md`, betroffene Sensorbeschreibungen, `docs/developer/spec-abdeckung.md` | update | Tatsächlich erzeugter Vertragsstand, gebundener normierter Upgrade-Lauf, reale Integration und Matrix. |

**Konkrete Zustands- und Prüftabelle der Basisträger (SPEC-402 Nr. 7 b), c), h), j), SPEC-441 Nr. 4 g)):**

| Ausgang | Reguläre Operation | Festgeschriebener oder gelesener Bestand |
|---|---|---|
| Leerer Mandant | Objekt mit benannten Eigenschaften anlegen | `$id` und die benannten Positionen tragen die Anlageurheber. |
| Objekt nach Anlage, Position oder Kantenmenge ohne Träger | `read`, danach `unite` | Lesen liefert Anlageurheber ohne Schreiben; die Vereinigung fügt die neuen Urheber hinzu. |
| Bestandsobjekt ohne Träger, Typ mit Einrichtung | `recordSetup`, Lesen einer bekannten und einer später hinzugekommenen Position | `$id` gekennzeichnet mit `unknown`; bekannte Position/ausgehende Kantenmenge `unknown`, andere `OPERATION`. |
| Gekennzeichneter Bestand ohne Typ-Einrichtungsstand | `read` und `unite` | Ersatzmenge `unknown` entsprechend SPEC-402 Nr. 7 h). |
| Bereits eingerichteter Typ | `recordSetup` wiederholen | Einrichtungsstand und Träger unverändert. |
| Identität mit Anlageurhebern | Zuweisungslage lesen und vereinigen | Ersatzmenge von `$id`, Menge wächst beim Schreiben. |
| Träger mit bekannten und unbekannten Urhebern | Zwei reguläre Transaktionen schreiben dieselbe Menge | Ursprüngliche Einträge samt `unknown` bleiben, beide Schreibmengen sind enthalten. |
| Ausgeführte Vereinigung in offener Transaktion | Arbeitsvorgang scheitert, Rollback | Nächste Lesung sieht den vorherigen Stand. |
| Gleiche Kennungen in A und B | Lesen, Fortschreiben, Objektentfernung und `eraseTenant` | Nur der eigene Mandantenbestand ändert sich; begrenzte Erasure zählt Träger und Einrichtungsdatensätze. |
| Gültiger benannter Objekt-Schreibumfang mit zugehöriger vollständiger Version | Anlage, Update mit gleichem, geändertem und entferntem Wert, ungenannte Nachbarposition; auch zwei zulässige numerisch gleiche Dezimallisten-Kodierungen | `causes` ist vollständig an die tatsächlichen benannten Positionen gebunden; beide Wertvergleiche halten dieselbe gültige Wertsemantik; gespeicherte Werte, Urheber und Historie stimmen überein. |
| Geschlossener öffentlicher Speichervertrag | Neutrale Gültigkeitsfälle mit fehlenden und zusätzlichen Urheberzuordnungen; Zustände fehlender Wert, leere Liste und `UndeterminedValue`; vorherige Versions- und Geltungsraumfälle | Vorgeschriebene Gültigkeitsprüfung vor Zugriff; unterschiedliche Zustände bleiben unterscheidbar. Bei widersprüchlichem Nachzustand Programmfehler vor Schreiben, falscher erwarteter Version `false`; geschützte Standmengen und Bestand unverändert. |
| Berechnete Ergebnispositionen mit verschiedenen benannten Eingängen und Kantenmengen | Regulärer Worker schreibt neue Version und bestätigt gleiches Ergebnis; auch alle benannten Zweige und eine leere Kantenmenge | Je erfolgreicher Ausgabe ihre eigene geschuldete Ursachenzuordnung aus Auftrag und zugehörigen Eingangsständen; übrige Ausgaben und Standmengen erhalten; keine neue Version allein für Gleichwert-Bestätigung. |
| Reguläre Berechnungs-/Vermerkfälle | Erfolgreicher Abschluss, gesetztes `UndeterminedValue`, Ende eines Vermerks, `POLICY_LIMIT_EXCEEDED` mit Retry, `POLICY_UNAVAILABLE` | Tatsächlich geschuldete Positionen, Urheber, Vermerk, Audit und jeweiliger Auftrags-CAS gemeinsam; wiederholbarer Fall mit Policygrenze hält die geschuldete Vermerkwirkung, reine wirkungslose Wiederholung erhält den Bestand. Die erforderliche Zustands- und Versionssemantik bleibt gültig. |
| Konto mit verifiziertem Auftrag und gültiger Paarbindung | Reguläre Anlage, Nachführen mit geändertem und entferntem optionalen Feld, tatsächlich verlangte Gleichwertfortschreibung und reine Verifikation ohne verlangtes Kontoschreiben | Auftragurheber an den benannten Positionen, ungenannte Erweiterungsposition erhalten, Gleichwertfortschreibung mit unveränderter Objektversion, reine Verifikation ohne Standwirkung; vollständige `VERIFIED`-Transaktion und Führerschaft des Paars erhalten. |

Die Basisträger erhalten typisierte Schlüssel und verwenden die vorhandene Transaktion des jeweiligen Adapters.
Die PostgreSQL-Schlüssel werden eindeutig als Liste kodiert, Schreibungen einer Menge über den mandantenbezogenen
Schlüssel bis Transaktionsende serialisiert. Der Einrichtungsschreiber serialisiert pro Mandant und Typ und liest
Bestandsobjekte über den gebundenen Objektport. Die Einrichtung wird allein im ausdrücklich vorgesehenen Upgrade
aufgerufen. Das Memory-Testkit hält denselben Bestand in der Überlagerung der gemeinsamen Memory-Transaktion.

**Regulärer Abnahmeweg:** Die geteilten Basisfälle von PERS-CT-29 werden an beiden tatsächlich gebundenen
Speichern ausgeführt. Sie prüfen objekt- und kantenbezogene persistierte Werte im regulären Schreibweg,
Nicht-Verlust vorhandener Urheber, Gleichwertschreiben, Wiederholung, vollständiges Setup mit realem
Altbestand, atomare Fehler- und Mandantengrenze. Die tatsächliche neue Eingabebindung nach SPEC-441 Nr. 4 g) (2)
für alle benannten Eigenschaften wird im gemeinsamen Portvertrag einschließlich der Eingabegültigkeit vor Zugriff,
der gültigen Wertsemantik und dem vollständigen Nachzustand unter der Versionsprüfung nach der obigen Tabelle
beobachtet. Die regulären Aufrufer prüfen die vom gültigen Schreibvorgang bestimmte Menge und `NO_EFFECT` sowie
jede tatsächlich zurückgeschriebene, bestätigte oder durch die normierte Vermerkwirkung geschriebene
Ergebnisposition mit ihrer eigenen Herkunft und dem konkreten Auftragszustand. `RecalculationPreparation` und
`RelationExpressionReads` führen dafür je Ergebnisattribut die zugehörigen Eingangspositionen und Kantenmengen
seines im gepinnten Stand deklarierten `RuleDependency.readPaths`, auch genannte Zweige und tatsächlich leere
Kantenmengen. Der reguläre `RecalculationRunner`-Fall mit zwei berechneten Ausgaben und verschiedenen Eingangsständen
liest ihre jeweils gespeicherte Urhebermenge nach Commit, auch bei einer Gleichwert-Bestätigung. Die bestehenden
Schutzprüfungen, die wirksame Wertsemantik, die normale Ergebnispriorität und die Audit-/Auftragsursachen gelten.
`Accounts.verified` im regulären `OrderProcessor.writeTransition` ist Träger der vollständigen Anlage,
Nachführung, optionalen Entfernung und des verlangten Gleichwertschreibens mit der gespeicherten Auftragsherkunft
und beobachteter Version nach SEC-103 h); `KontoTest` hält den realen Nachbarwert und die zugehörigen Standmengen.
Die bestehende Versionspositions- und Feldbelegsemantik nach SPEC-441 Nr. 4 f) und SPEC-401 Nr. 4 wird weiterhin
an den regulären Fachfällen beobachtet. Der produktive Einrichtungsweg und dessen tatsächlicher
PostgreSQL-Nachweis halten den normierten Ausgang einschließlich Audit und eines späteren gewöhnlichen
Schreibens. Der gemeinsame Vertragsbestand lässt die vollständigen späteren PERS-CT-29-Anteile ihren
benannten Trägern zugeordnet; die Norm und ihre Gesamtpflicht bleiben bindend. Der öffentliche Testkit-
Einstieg verwendet die echte `stand-cause-store`-Kennung mit dem, je Adapter, vollständigen zugeordneten
Store-Aufbau. `MemoryContracts.kt` und der PostgreSQL-Träger `PersistenzVertragsfaelleTest.kt` führen
dieselben Basisfälle mit tatsächlichen Ergebnissen aus. `ContractCase.partial` bezeichnet mit dem
vorhandenen Teil-Vermerk die fehlenden Teilanteile; der tatsächliche XML-/JSON-Bericht nennt Kennung,
Adapter, Ergebnis und Teil-Vermerk nach SPEC-081, einschließlich des JUnit-Zusatzes `(Teil)`. Der
Portkatalog und die reguläre Vertragsprüfung werden mit der neuen Bindung gehalten. In den bereits
zugeordneten Folgeslices wird der Teil-Vermerk an der tatsächlich erweiterten Fallmenge fortgeschrieben.
Die vorhandenen Objekt- und Mandantenentfernungswege prüfen die vollständige Löschung der zugehörigen
Träger samt Setup-Bestand und wiederholbarer `eraseTenant`-Operation. Der spätere produktive Mandanten-
Löschworker behält seinen Träger 510, der Adaptervertrag und seine reale Erasure-Bindung entstehen hier.

**Einrichtung und Wiederkehr:** Der externe Einrichter bindet vor seiner Änderung die neutrale Ausgangs- und Ziel-
Schemadatei, das vollständige Ausgangsinventar der installierten Objekt- und Relationslayouts (auch fortbestehende
Layouts), die tatsächlichen physischen Ausgangs- und Zielkataloge, den Snapshot der Einrichtung und die Revision.
Er verwendet im Wartungsfenster eine gemeinsame Installationstransaktion. Sie hält den exklusiven Katalogzugang,
installiert die neutrale Ergänzung, führt die Typ-Einrichtungen aller bestehenden Mandanten außer `DELETED` aus und
schreibt je Mandant mit mindestens einer neuen Kennzeichnung ein `CAUSES_UNKNOWN`-Audit. Vor dem Commit prüft sie
auch den Zielkatalog und hält einen installationsbezogenen Abschlussbeleg ohne Fach- und Urheberdaten fest. Das
Einrichtungsergebnis zählt nach bestätigtem Commit einmal je betroffenem Mandant. Der abgeschlossene, gebundene
Übergang ist bei Wiederkehr wirkungslos, auch wenn seitdem neue Typen oder Mandanten entstanden sind. Frische
Installationen des Zielschemas haben keinen Einrichtungsbedarf. Ein unvollständiges Ziellayout oder ein Ziel ohne
passenden Upgradebeleg beendet den Upgradeaufruf vor Änderungen. Grundlage SPEC-256 Nr. 2 b), SPEC-402 Nr. 7 j),
Die Legacy-Einrichtung nimmt die drei tatsächlich installierten Typen `identity`, `role` und `account` und ihre
gebundene historische Deklaration samt belegter Aliaszuordnung aus dem neutralen Ausgangsschema. Auch beim
gebundenen Abschluss prüft der Einrichter den fortbestehenden physischen Katalog seiner Ergänzungstabellen.
Die Objektlöschung nimmt die zugehörigen Träger einschließlich beider Kennungen einer Zuweisungslage mit.
SPEC-441 Nr. 2 g) und SPEC-455 Nr. 2 b).

- **Planpräzisierung 2026-12-21 (R2):** F-1 des
  [gemeinsamen Planreviews](../../../reviews/2026-12-21-wave-004-061-315-561-umplanung-review.md)
  verankert den tatsächlich erzeugten Vertragsbericht, die Katalogbindung und den vollständigen Basisaufbau.

- **Planpräzisierung R3 (2026-12-22, freigegeben):** Vollständige Pflichtschreibmenge, gültige Wertsemantik und
  tatsächliche Positions-/Ursachenbindung der vorhandenen regulären Schreiber nach der technischen Entscheidung
  [ADR-0150](../../adr/0150-gebundene-schreibmenge-der-objektpersistenz.md). Der Operator hat die nachgeprüften
  Entscheidungen der Welle ausdrücklich freigegeben („Ja welle freigegeben“), darunter diese Normfassung R2.
  [Entwurfsreview](../../../reviews/2026-12-21-slice-061-adr-0150-spec-plan-review.md) und
  [Nachschau](../../../reviews/2026-12-21-slice-061-adr-0150-spec-plan-nachschau.md) tragen die Freigabe. Der
  ADR-Index wurde beim Übernehmen an die inzwischen angenommene Nummer 0149 angepasst; die Norm ist inhaltsgleich.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.
- **Planänderung 2026-12-19** (Architect): Nach der Annahme von
  [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) trägt der Slice ihren Bau;
  §2 nennt dafür drei Liefer-Punkte statt einem, §3 die berührten Module. Der Port in `blf-api` steht damit fest
  (Rückführung „zu groß“ in §4). Ob der Slice vor dem Start geschnitten wird, etwa Träger und Einrichtung vor den
  Schritt, entscheidet der Planner.
- **Planänderung 2026-12-19** (Planner, Einsortierung): geschnitten. Der Liefer-Punkt „Schritt“, die Zeile `blf-process`
  und die Durchstich-Tests gehen an
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md); hier bleiben Träger,
  Verwender und
  Einrichtung.

- **Startabgleich 2026-12-21:** `main` steht auf `90d2b2ded`; 545, 289 und 560 liegen in `done/`.
  Die gemeinsam nachgeprüfte und vom Operator freigegebene Umplanung trägt die Reihenfolge 061 → 315 → 566 → 561.
  Slice 308 läuft auf Zweig `slice-308`, verantwortlich Codex (Implementer), geprüfter Stand `b27330886`.
  Sein Lieferdiff ändert den Hauptquelltext von `blf-api` nicht. Gemeinsame Test- und Sensorpfade werden vor
  dem Schreibzugriff übergeben, und 308 wird zuerst auf `main` integriert. Der konkrete Portvertrag wird
  vor seinem Bau mit der geltenden Spezifikation und dem Architekturabgleich gehalten.

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `MutationRightsBackgroundPostgresTest` „Rückschreiben und Prozessbefehl zugunsten der auslösenden Person werden nach zwei Schritten abgewiesen“ | `MutationRightsBackgroundPostgresTest` „die Prozesszuweisung bleibt auch nach einer fremden Fortschreibung abgewiesen“ | `MutationRightsBackgroundPostgresTest` „bei einer bestehenden regulären Rolle wird die eigene begünstigende Berechnung zurückgehalten“ |

Die erste Prüfung beobachtet den fortdauernden Zuweisungsschutz samt Abweisung, fehlender Relation und fehlender
Sollzustandsmeldung. Die zweite trägt die berechnete Schutzwirkung mit Vermerk, Audit und Auftragsabschluss am
rechtmäßig bestehenden Rollenbestand.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-545](../done/slice-545-eigenaenderungen-mit-positionsbelegen.md) liegt
in `done/`.
Beide ändern `EngineObjectWriter.kt` und die Ports in `blf-api`, und
[slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) liest die Mengen dieses
Slice an der
Standwahl, die mit slice-545 vollständig ist. Kein Slice in `in-progress/` ändert den Hauptquelltext von `blf-api`
(Ort: die Pläne in `in-progress/`).
Die noch laufende 308 schreibt in ihren eigenen Evaluator-/Policy-/Reader-Pfaden. Betroffene gemeinsame
Tests, Sensoren und erzeugte Belege werden vor ihrer Bearbeitung konkret übergeben. 308 geht vor 061
nach main; 061 übernimmt den integrierten Stand vor seiner Closure.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Träger und Verwender passen nicht mit dem Upgrade in einen Lauf; dann geht das
  Upgrade der Einrichtung (Liefer-Punkt „Einrichtung“) in einen eigenen Slice danach.
- `in-progress` → `open` (blockiert): Ein Schreibweg nach `SPEC-402` Nr. 7 c) ist im Hauptquelltext nicht ohne eine
  Änderung erreichbar, die [ADR-0125](../../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)
  nicht trägt; dann folgt eine Festlegung vor dem Bau.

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

- Die Mengen wachsen mit jedem Schreibweg, und der Träger wird zu groß für eine Zeile — **Ausgang:** weiter offen.
  Die regulären Fach- und Adapterfälle belegen die Speicherung und Vereinigung. Eine Messung des längerfristigen
  Mengenwachstums und maximaler Zeilengrößen liegt nicht vor; der Ausgang steht im Beobachtungs-Register
  `BEO-ALL/wachstum-gespeicherter-urhebermengen-ungemessen`.
  Das Risiko der Prüfung, die mehr abweist als nötig, steht seit dem Schnitt in §6 von
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md).
- Eine Sicherung hält im Code ohne Fall, der unter ihrem Bruch rot wird (`BEO-ALL/tragende-stelle-ohne-fall`) —
  **Ausgang:** entfallen. Die unabhängige DoD-Nachschau hat die vier zunächst unvollständigen
  Orakel in V-1 bis V-4 geprüft; die tatsächliche Abschlussverifikation verankert alle geschuldeten
  regulären Fach- und Sensorbelege. Der frühere Befund ist im Beobachtungs-Register erfasst.

## 7. Closure-Notiz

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

- **Was hat funktioniert:** [ADR-0150](../../adr/0150-gebundene-schreibmenge-der-objektpersistenz.md)
  und die zugehörige Spezifikation sind angenommen. Der gemeinsame
  `StandCauseStore` in Memory und PostgreSQL, die verpflichtende Schreibmengen-/Versionsbindung,
  die Objekt-, Relations-, Zuweisungs-, Ruhe- und Kontofortschreibung, die vollständige Objekt-/Mandanten-
  trägerentfernung und die tatsächliche Einrichtung für Altbestände sind geliefert. Die Basisfälle erscheinen
  in den ausgeführten Adapterberichten `memory.stand-cause-store` bzw. `postgresql.stand-cause-store` als
  `PERS-CT-29 (Teil)` mit dem Vermerk `ohne Link (315), Offers (561), Protection (563), Bestätigung (562)`.
  PERS-CT-18 und ISO-01/03 sind im gemeinsamen Vertragslauf bestanden. Die Anwenderfolgen sind in
  `docs/referenzanwendung/registry-text-upgrade.md` und `docs/user/betrieb-restore.md` dokumentiert.
  Die unabhängige [R2-Code-Nachschau](../../../reviews/2026-12-22-slice-061-r2-code-nachschau.md) hat die
  Befunde des R2-Reviews geschlossen. Die
  [DoD-Nachschau](../../../reviews/2026-12-22-slice-061-verifikation-nachschau.md)
  bestätigt die ergänzten Orakel V-1 bis V-4. Die unabhängige
  [Abschlussverifikation](../../../reviews/2026-12-22-slice-061-verifikation-abschluss.md) bestätigt die
  gesamte DoD-Lieferung mit 0 offenen fachlichen Befunden.
- **Prüfbelege:** Auf dem tatsächlich geprüften sauberen `872cda42b25d0c34f56bfd7a69087b205b88bd3b`
  stimmen die vollständigen Gates- und Durchstichbelege überein. `make gates` PASS, `make stempel-check`
  gültig, 596 Vertragsfälle PASS/0 FAIL, fünf Integrationseinheiten PASS, 3043 getaggte Fälle/0 Formbefunde,
  je JDK 3531 geprüfte Formen/0 Befunde, 23 Module ohne Abdeckungsunterschreitung, 0 Dokumentationsbefunde
  und 0 SOLID FAIL. Die tatsächlich erzeugte Matrix liegt vor. Die seriellen E2E-Läufe nutzten dasselbe Artefakt
  `sha256:2c96383af7a9ab373ea9f5d4fd538894f16d9b09842179be2ac7b53391488f61`; alle drei `lauf.tsv`
  verankern denselben Commit, sauberen Baum und Exit 0. Die späteren reinen Berichts-/Closure-Dokumente
  erhalten einen Gate-Beleg auf dem endgültig zu integrierenden und zu pushenden HEAD; der Produktbeleg
  bleibt am tatsächlich geprüften Commit verankert.

  | Target / tatsächliche Einheit | Fälle | PASS | FAIL / ERROR / Skip | JUnit-Zeit (s) | Wandzeit (s) |
  |---|---:|---:|---:|---:|---:|
  | `make e2e-embedded`, `durchstichTest` (Exit 0) | 209 | 209 | 0 / 0 / 0 | 480,162 | 533 |
  | `make keycloak-e2e-embedded`, `keycloakTest` (Exit 0) | 14 | 14 | 0 / 0 / 0 | 24,343 | 164 (mit ganzem Weg) |
  | `make keycloak-e2e-embedded`, `ganzerWegTest` (Exit 0) | 1 | 1 | 0 / 0 / 0 | 8,081 | |
  | Summe | 224 | 224 | 0 / 0 / 0 | 512,586 | 697 |

- **Was ging anders als geplant:** Die normative Schreibmengenbindung wurde durch
  [ADR-0150](../../adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) präzisiert. R2-Review
  und DoD-Vorabgleich führten zu Korrekturen und ergänzten regulären Orakeln. Auf `ab254a46c` bestand der erste
  tatsächliche Embedded-Durchstich 188 von 206 Fällen (561 s, Exit 2). Der anschließende Lauf auf `3027edee8`
  bestand 207 von 209 Fällen (526 s, Exit 2). Die unabhängige
  [Prüfung der E2E-Korrekturen](../../../reviews/2026-12-22-slice-061-e2e-korrektur-review.md) und die
  [R15-Zielprüfung](../../../reviews/2026-12-22-slice-061-e2e-zielpruefung-r15.md) tragen die korrigierten
  tatsächlichen Fachorakel. Die vollständige reguläre Wiederholungsabnahme besteht alle 224 Fälle. Die drei
  Serien einschließlich der abschließenden Keycloak-Abnahme beanspruchten insgesamt 1784 s Wandzeit. Die
  abschließende erfolgreiche Serie dauerte 697 s; der kumulierte Aufwand bleibt davon getrennt sichtbar.
- **Steering-Loop-Eintrag:** Die fachliche Standursachenmenge folgt der wirklich ausgeführten Schreibmenge,
  der Objektversion und dem tatsächlichen Bestätigungsumfang. Die Abnahme hält auch den übernommenen
  Altbestand nach der Einrichtung, die vollständige Trägerentfernung und die tatsächlichen unveränderten
  Fachstände bei regulärer Fortsetzung. Ein gemeinsamer Vertragsbeleg wird als Teilnachweis geführt, bis
  alle seine tatsächlichen Träger geliefert sind. Die Nachprüfung der regulären Komposition auf dem finalen
  Produktstand bleibt verbindlich. Die Schreibmengen-/Versionsbindung ist in
  [ADR-0150](../../adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) und der angenommenen
  SPEC-441 Nr. 4 g) (2) verkörpert — liegt in `spec/specification.md §SPEC-441 Nr. 4 g) (2)` · seit slice-061.
- **Beobachtungs-Register:** Belege `evidence/slice-061.md` in
  `BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger`, `BEO-ALL/tragende-stelle-ohne-fall` und
  `BEO-ALL/wachstum-gespeicherter-urhebermengen-ungemessen`. Letzterer trägt den offenen Größen-/Messausgang.
- **Folge-Slices:** [slice-315](../in-progress/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) übernimmt Link
  und vollständige reguläre Archivwiederanwendung/READY.
  [slice-566](../in-progress/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)
  trägt Prozesslesungen und die vollständige Wirkungsursprungsbindung (SEC-53). Die verbleibenden Standarten
  Offers, Protection und Bestätigung tragen
  [slice-561](../open/slice-561-einzelschreiber-angebotslage-und-verknuepfungslage-bauen.md),
  [slice-563](../open/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) und
  [slice-562](../open/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md). Sie schreiben den
  tatsächlichen Teilvermerk zu PERS-CT-29 nach ihren regulären Vertragsläufen fort; der vollständige Vertragsfall
  wird erst bei tatsächlicher Vollständigkeit ausgewiesen. Die drei Paarungen werden an der W4-Closure geprüft.
- **Risiken aus §6:** Das Größenwachstum bleibt als Beobachtung offen. Die zunächst unvollständigen
  Prüforakel sind mit der tatsächlichen Abschlussverifikation geschlossen.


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
