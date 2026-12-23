# Slice slice-317: Pseudonymisierte Objektwerte produktiv schreiben

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md).
· Träger der Positionen [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Happy und
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative nach
[slice-490](../done/wave-015-restabdeckung/slice-490-positionen-des-lastenhefts-ohne-nachweis-traegern-zuordnen.md)
(Klasse Produkt nach [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) Nr. 4).

**Berührte Spec-Stellen:** SPEC-235 · SPEC-236 · SPEC-237 · SPEC-240 · SPEC-241 · SPEC-253 · SPEC-256 · SPEC-386 ·
SPEC-388 · SPEC-440 · SPEC-443 — gelesen; klargestellt am 2026-12-23: SPEC-235 Nr. 4, SPEC-236 Nr. 8, SPEC-239 Nr. 2,
SPEC-366 Nr. 1 a), die Fehlercodes, `SEC-25` und `PSEUDO-E2E-011`.

**Verantwortlich:** Claude (Implementer), Zweig slice-317.

**Autor:** Codex (Planner). **Datum:** 2026-12-09.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der gemeinsame Objekt-Writer setzt, ersetzt und entfernt registrierte pseudonymisierte Werte.
Objektversion, gespeicherte Formen und Tresorbestand bleiben bei Wiederholung und Rollback konsistent.

**Abgrenzung**

- [Slice 314](../done/slice-314-gleichheitsformen-fuer-gefuehrte-identitaetswerte-anbinden.md) trägt den
  lesenden Vergleich am geführten Wert. Dieser Slice trägt die reguläre Mutation eines schreibbaren Werts.
- Schlüsselabgleich und Laufsteuerung bleiben in
  [Slice 280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md).
  Die Wiederverwendung des bestehenden Lösch-Cleanup führt den versionsbezogenen Freigabepfad fort.
- Kein neuer Wert über einen Prozessbefehl (`CREATE_OBJECT`, `UPDATE_OBJECT`): Er muss prüfen, ohne zu schreiben, und
  braucht dafür die Trennung in `propose` und `record`. Das baut
  [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) auf diesem Slice auf; bis
  dahin
  weist der
  Befehl solche Werte ab wie heute (O19).
- Kein `getForUpdate` am Port, an den Adaptern und im Vertrag (`VLT-CT-07`): Das liefert
  [slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) als Vorleistung. Hier
  ruft der Schreiber es auf.
- Keine Formtabelle je Wert: Dieser Slice bildet die Gleichheitsformen und übergibt sie in `equalityForms`; ablegen
  und entfernen baut [slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md), lesen
  [slice-631](../open/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md), den Bestand übernimmt
  [slice-632](../open/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md).
- Kein Vergleich in Regeln und keine Validierung am Schreibweg —
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
  [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Objektport:** Anlage und Änderung über den Objektport schreiben neue Werte pseudonymisierter Attribute, in der
      Reihenfolge nach `SPEC-440` Nr. 5: Schema am Klartext, Formbildung, Eindeutigkeit, eigene Vorteile mit
      `afterEqualityForms`, Schreiben. Ein Konflikt an Siegelzeile oder Suchschlüssel wiederholt die Mutation genau
      einmal. (Zellen O1 bis O20)
- [x] **Lebensdauer und PostgreSQL:** Jede gespeicherte Version mit einem Token zählt genau eine Referenz; Ersetzen,
      Entfernen, Löschen, Wiederholung mit `commandId` und Rollback hinterlassen in PostgreSQL den geschuldeten Stand
      von Objekt, Historie, Formen, Tresor, Audit und Outbox. `PSEUDO-E2E-011` läuft mit dem produktiven Writer, ohne
      den Teil mit der Relation. Ein vorher eingerichteter Tresor bekommt die gebundene Lesung mit einem Nachtrag.
      (Zellen L1 bis L9)

**Herkunft übernommener Pflichten:** die einmalige Wiederholung aus
[slice-409](../done/wave-011-testabdeckung/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md) (O14);
`SEC-530` (b) aus
[slice-556](../done/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md) (O11).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [x] Die Positionen [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Happy und
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative tragen
      je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [x] `make gates` grün.
- [x] Der Diff ändert die Verdrahtung der Komposition (`Basiskomposition.kt`): Der Implementer fährt `make e2e-embedded`
      einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht (Vorgabe des Operators vom 2026-12-22).
      Die E2E-Läufe an der Closure bleiben geschuldet.
- [x] Die Closure fährt nach `SPEC-542` Anm. 10 Nr. 7 alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt
      je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model`: `PseudonymConflict.kt` | neu | Kennzeichen eines Konflikts der Pseudonymisierung; `blf-security` setzt es, `blf-engine` liest es |
| `blf-security`: `PseudonymWriteForms.kt`, `PseudonymSealBinding.kt` | update | Wiederverwendung über `getForUpdate` auf dem gebundenen Stand; Konflikte an Siegelzeile und Suchschlüssel als `TransactionFailed(CONFLICT, cause = <Kennzeichen>)`; ein Datenbankfehler beim Lesen, Binden oder Anlegen der Siegelzeile geht unverändert an die Einstufung; gebaut sind Formbildung, Siegelung und Verweiszählung |
| `blf-engine`: `EngineObjectWriter.kt`, `PseudonymVersionForms.kt` | update / neu | Formbildung nach der Schemaprüfung, Eindeutigkeit vor den Rechten, `equalityForms` an `insert` und `update`; ein eigener Vertrag der Engine für die Formbildung, weil sie `blf-security` nicht kennt (wie `PseudonymValueEquality`) |
| `blf-engine`: `ObjectComponent.kt`, `ObjectTransactions.kt` | update | Abweisung neuer Werte in `digestForWrite` entfällt, `afterEqualityForms`; `ObjectTransactions` prüft `failed.cause` und zählt nach dem Absatz „Zählung der Wiederholungen“ |
| `blf-engine`: `ObjectProcessObjectCommands.kt` | gelesen; Änderung nur, soweit O19 sie verlangt | Der Befehl benutzt denselben Writer; `prepare` darf keinen Tresorzustand schreiben |
| `blf-engine`: `ObjectDeletionCleanup.kt` | update | O16: Ein `TransactionFailed` der Freigabe bleibt ein Fehler der Datenhaltung |
| `blf-engine`: `MutationReadView.kt`, `ObjectMutationRights.kt` | gelesen, keine Änderung | Überlagerung mit `afterEqualityForms` und Vergleich sind gebaut |
| `referenzanwendung`: `Basiskomposition.kt` | update | `PseudonymWriteForms` am Objektport; die geteilten Schlüssel- und Tresorträger bleiben |
| `tools/repo/process-proof/soll.tsv` | update | Sollform des Konstruktors der `Basiskomposition`: Aufruf von `bindPseudonymForms()` und Übergabe an `ObjectComponent` |
| `PseudonymWriteFormsTest.kt`, `PseudonymEqualityFormsTest.kt`, `ObjectProcessObjectCommandsTest.kt`, `ObjectDeletionCleanupTest.kt`, `ObjectCommandsFixture.kt` | update | Formbildung allein; O19; O16 an der Freigabe |
| `blf-testing`: `ObjectPseudonymWriteTest.kt`, `ObjectTokenWriteTest.kt`, `ObjectPseudonymFailureTest.kt`, `ObjectPseudonymWorld.kt`, `ObjectPortKernelPseudonyms.kt` | neu | Unit-Fälle der Matrix am Kern mit der Formbildung aus `blf-security`; die Engine kennt sie nicht |
| `blf-testing`: `ObjectCommandScenarios.kt`, `ObjectPortKernelFixture.kt`, `ObjectPortKernelContractTest.kt`, `ObjectPortMutationBoundaryTest.kt` | update | `OCP-SC-17` bis `OCP-SC-26` laufen heute allein gegen den Speicher-Double; danach auch gegen den Kern |
| `RegistryObjectPortIntegrationTest.kt` | update | O2 und O10: Formen und Eindeutigkeit am PostgreSQL-Speicher |
| `ProtectedValuesDurchstichTest.kt`, `ProtectedValuesFixture.kt`, `PseudonymAdvantageDurchstichTest.kt` | neu | Zellen mit E2E; O11 mit freigegebenem Modell |
| `SourcePseudonymEqualityDurchstichTest.kt`, `ObjectVersionProvenancePostgresTest.kt`, `ProzessUrheberFixture.kt` | update | Ein gleicher Klartext bildet seine Form neu und braucht dafür die Schlüssel beider Zwecke; O20 |
| `blf-persistence-postgresql`: `PostgresPseudonymVault.kt` | update | O16: Jede Operation meldet einen SQL-Fehler als `TransactionFailed` in der Einstufung der `UnitOfWork`, mit SQLSTATE und ohne die Meldung des Servers |
| `PostgresVaultSetup.kt`, `postgresql-vault.sql`, `postgresql-vault-bound-read.sql` und `postgresql-vault-roles.sql` (`blf-persistence-postgresql`) | update / neu | Nachtrag für einen vorher eingerichteten Tresor; Einrichtung und Nachtrag setzen denselben Text der Funktion ein |
| `PostgresVaultSetupTest.kt`, `PostgresPseudonymVaultIntegrationTest.kt` | update | L8 und L9; O16 je Tresorfunktion |
| `PostgresPseudonymVaultTest.kt`, `PostgresPseudonymVaultDurchstichTest.kt`, `ObjectDeletionCleanupDurchstichTest.kt` | update | O16 an `release` und an `addRef` ohne Ausführungsrecht; Löschen bei einem Datenbankfehler der Freigabe |
| `docs/user/pseudonymisierung.md` | update | Schreiben neuer Werte über den Objektport, Verhalten bei Ausfall; Nachtrag am bestehenden Tresor |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix neu erzeugt, nach dem letzten Merge von `main` in den Zweig; Beschreibung der neuen Fälle; Stempel aus den Läufen |

**Matrix nach Klassen** (U ist `make test`, K `make contract-test` gegen den Kern, I
`make integration-test-blf-persistence-postgresql`, E `make e2e-embedded`). D ist ein stabiles Attribut
(`DETERMINISTIC`), T ein rückführbares (`TOKENIZED`).

*Objektport*

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| O1 | Anlage mit D; zwei lesbare Schlüssel, einer aktiv | Objektzustand trägt die Form des aktiven Schlüssels, `equalityForms` je lesbarem Schlüssel eine | U, E | allein die aktive Form wird übergeben; Form des älteren Schlüssels |
| O2 | D ersetzen; denselben Wert erneut setzen, auch nach Schlüsselwechsel; entfernen; nicht nennen | ersetzt; neue Version mit neu gebildeten Formen; Formen entfallen; Formen bleiben ohne Schlüsselzugriff | U, I | gleicher Wert ohne Version; Entfernen lässt Formen stehen; nicht genanntes Attribut wird neu gebildet |
| O3 | T ohne Tresoreintrag; Eintrag vorhanden, auch von einem anderen Objekt | neuer Eintrag mit allen Suchschlüsseln, Zahl 1; dasselbe Token, Zahl steigt um 1 | U, E | zweiter Eintrag zum selben Klartext; Referenz doppelt gezählt |
| O4 | T mit Eintrag unter einem früheren Siegelschlüssel | neu gesiegelt, alle nicht vernichteten Suchschlüssel bleiben, der bisherige Schlüssel wird nicht gebraucht | U, E | Suchschlüssel gehen verloren; der alte Siegelschlüssel wird geöffnet |
| O5 | Eintrag zwischen `find` und `getForUpdate` verschwunden; Suchbezug entfallen; Zahl oder Siegelung geändert | `CONFLICT` ohne Wirkung und neuer Aufruf; ebenso; Wirkung auf dem gebundenen Stand | U; E ohne „Suchbezug entfallen“ | Schreiben auf dem zuvor gefundenen Stand |
| O6 | gleicher Klartext in NFC und NFD; Text in der Gestalt einer Form | gleiche Form; Pseudonym dieses Texts | U | Vergleich der Zeichenfolge; Text wird als Form übernommen |
| O7 | leerer Wert und Länge über der Grenze; falsche Version; fehlendes Recht; verwalteter Typ | jeweiliger Fehler, kein Aufruf von Schlüsselverwaltung und Tresor; die Meldung nennt den Pfad, nicht den Wert | U | Formbildung vor der Schemaprüfung |
| O8 | zwei D und zwei T in einer Änderung | Tresor aufsteigend nach `attributeId`, Siegelzeile vor dem Tresor und einmal geteilt | U | Reihenfolge der Eingabe; Tresor vor der Siegelzeile |
| O9 | Eindeutigkeit: D gegen Bestand unter gleichem und unter anderem Schlüssel; T gleiches Token; gewöhnlicher Wert; eigenes Objekt; anderer Mandant; fehlender Wert | `UNIQUENESS_VIOLATED` mit Attributpfad vor Rechten und Schreiben, dreimal; angenommen, dreimal | U; E für D unter anderem Schlüssel, T und eigenes Objekt; D unter gleichem Schlüssel, gewöhnlicher Wert, anderer Mandant und fehlender Wert allein U | Prüfung allein gegen die aktive Form; eigenes Objekt zählt mit; Prüfung allein durch die Datenbank |
| O10 | zwei gleichzeitige Anlagen mit demselben eindeutigen Klartext, je nach Schlüsselstand der Instanz | genau eine gelingt, die andere `UNIQUENESS_VIOLATED` aus dem Index | I | Index prüft allein die Form im Objektzustand |
| O11 | `SEC-530` (b): D auf den Klartext, mit dem `eq` die eigene Identität begünstigt, gespeicherte Formen unter anderem Schlüssel; zu Gunsten einer anderen Person; dieselben zwei Fälle mit T | `OWN_ADVANTAGE_REJECTED`; gelingt; ebenso | U, E | `afterEqualityForms` bleibt leer; Prüfung vor der Formbildung |
| O12 | `afterEqualityForms` bei gesetztem D, entferntem D, nicht genanntem D und T | genannt, aufsteigend nach `keyId`; die drei anderen fehlen | U | entferntes oder rückführbares Attribut wird genannt |
| O13 | gesetzter Wert und `commandId`: Wiederholung, auch nach Schlüsselwechsel; anderer Klartext | erstes Ergebnis ohne neue Form, Referenz und Version; `COMMAND_ID_CONFLICT` | U, K, E | Wiederholung bildet erneut; Inhalt ohne den MAC des Werts |
| O14 | gekennzeichneter Konflikt der Pseudonymisierung an Siegelzeile oder Suchschlüssel: (a) einmal; (b) zweimal, auch erst Siegelzeile, dann Suchschlüssel; (c) Siegelzeile, dann Deadlock, dann Erfolg; (d) allein gewöhnliche Konflikte; (e) der erste gekennzeichnete Konflikt im letzten erlaubten Durchlauf, auch mit `TRANSACTION_MAX_ATTEMPTS` 1 | (a) gelingt mit dem Eintrag des anderen; (b) `PSEUDONYMIZATION_UNAVAILABLE` nach genau zwei Durchläufen; (c) gelingt im dritten; (d) `PERSISTENCE_UNAVAILABLE` nach `TRANSACTION_MAX_ATTEMPTS`; (e) `PERSISTENCE_UNAVAILABLE` ohne Wiederholung, bei 1 nach dem einzigen Durchlauf | U; (a) und (b) auch K, E | keine Wiederholung; je Ursache wird einmal wiederholt (b); jeder zweite Konflikt endet (c); jeder Konflikt gilt als gekennzeichnet (d); `PSEUDONYMIZATION_UNAVAILABLE` oder ein Durchlauf über der Höchstzahl (e) |
| O15 | Ausfall je von `activeKeyId`, `keys`, `mac`, `seal`, Tresor mit einer anderen Ausnahme als `TransactionFailed` und bei fehlendem Tresor; kein aktiver Schlüssel; als gebraucht erfasster Schlüssel fehlt; Siegelungsgrenze | `PSEUDONYMIZATION_UNAVAILABLE`, kein Objekt, kein Eintrag, kein Ereignis; nach der Behebung gelingt dieselbe Mutation | U, K, E | Klartext wird gespeichert; verkürzte Menge von Formen |
| O16 | (a) `TransactionFailed` aus einem Aufruf des Tresors, je Art; (b) am PostgreSQL-Tresor ein SQL-Fehler je Funktion, `40P01` und ein anderer SQLSTATE; (c) am Objektport derselbe Fehler je in `find`, `getForUpdate`, `insert`, `addRef` (gesetzter und fortgeführter Wert), `reseal`, `release` und beim Lesen und Anlegen der Siegelzeile | (a) folgt den Regeln der Datenhaltung, nicht `PSEUDONYMIZATION_UNAVAILABLE`; (b) `40P01` `TransactionFailed(CONFLICT)`, sonst `UNAVAILABLE`, ohne Meldung des Servers, Bestand unverändert, danach gelingt der Aufruf; (c) `40P01` gelingt nach einer Wiederholung, sonst `PERSISTENCE_UNAVAILABLE` ohne Wiederholung und Wirkung, danach gelingt derselbe Befehl | (a) U; (b) I; (c) E, Siegelzeile auch U | jede Ausnahme wird umgedeutet; der Tresor wirft die `SQLException` uneingestuft; jeder SQL-Fehler gilt als `UNAVAILABLE`; die Siegelzeile wird innerhalb der Umdeutung erworben |
| O17 | T allein fortgeführt oder entfernt, Schlüssel nicht nutzbar | gelingt ohne Schlüsselzugriff | U | aktiver Schlüssel wird stets verlangt |
| O18 | Klartext und Formen als Kennzeichen in Audit, Ereignis, Log und Fehlerantwort, auch bei abgelehnter und gescheiterter Mutation | an keiner Stelle; der Tresor trägt nur Chiffrat | U, E | Fehlermeldung mit Wert; Ereignis mit Form |
| O19 | Prozessbefehl mit neuem Wert, je D und T | `prepare` schreibt nichts, `apply` endet wie bisher mit `PSEUDONYMIZATION_UNAVAILABLE`; kein Eintrag, keine Siegelzeile, keine Referenz; der gespeicherte Wert wirkt weiter | U | die Formbildung des Objektports läuft auch im Prozessbefehl |
| O20 | geführtes D einer verknüpften Identität über den Objektport auf denselben Klartext gesetzt, nach einem Schlüsselwechsel | zugelassen; Objektzustand und `applied` tragen die Form des aktiven Schlüssels, `version` steigt um 1, je ein `OBJECT_UPDATE` und `ObjectChanged.v2`, die Position steht in `changedAttributeIds` | E | die gespeicherte Form aus der Sicht des Wächters wird geschrieben; keine neue Version |

*Lebensdauer und PostgreSQL*

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| L1 | T über mehrere Versionen: neu, fortgeführt, erneut gesetzt, ersetzt, entfernt | je gespeicherter Version mit Token genau eine Referenz; frühere Versionen behalten ihre | U, E | fortgeführtes Token zählt nicht; Ersetzen gibt die Historie frei |
| L2 | Löschen eines Objekts, dessen Token auch ein anderes Objekt trägt, und eines allein getragenen | Eintrag bleibt mit verringerter Zahl; Eintrag entfällt; Formen von D entfallen | U, E | Freigabe nur der letzten Version; Eintrag des anderen entfällt |
| L3 | Abbruch nach jedem Schreiben einer Mutation und beim Commit, je Anlage, Ersetzen, Entfernen | Objekt, Historie, Formen, Tresor, Siegelzeile, Audit und Outbox unverändert | E | Tresor schreibt in eigener Transaktion |
| L4 | zwei gleichzeitige Mutationen mit demselben neuen Klartext, T ohne `@Unique` | beide gelingen, ein Eintrag, Zahl 2 | E | zweiter Eintrag; Verlust einer Referenz |
| L5 | Wiederverwendung, während eine zweite Transaktion denselben Eintrag freigibt oder neu siegelt | wartet; Zahl, Siegelung und Suchschlüssel vollständig | E | `find` statt `getForUpdate` |
| L6 | [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Happy: Typ mit Text-, Zahlen- und Referenzfeld, gültige Anlage über den Objektport | Snapshot aus den registrierten Typen, Version mit Schema-Version gespeichert und lesbar | E | Anlage ohne Prüfung gegen den Snapshot |
| L7 | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative „neuer Schlüssel fehlt einer Instanz“, Teil Anlage | Anlage scheitert ohne Teilzustand; auf den anderen Instanzen dasselbe Pseudonym wie zuvor | E | die Instanz schreibt mit ihrem kürzeren Bestand |
| L8 | Tresor im Stand vor der gebundenen Lesung (ohne `get_entry_for_update`), mit einem Eintrag: Wiederverwendung des Tokens; danach der Nachtrag; der Nachtrag ein zweites Mal; der Nachtrag an einer neuen Einrichtung; der Nachtrag ohne Tresorschema | vorher `TransactionFailed(UNAVAILABLE)`, Eintrag unverändert; danach bindet die Laufzeitrolle den vollständigen Eintrag, ohne Recht an den Tabellen, und eine Rolle ohne Freigabe erreicht die Funktion nicht; zweiter Lauf und neue Einrichtung ohne Änderung an Einträgen, Funktion und Rechten; Fehler ohne Teilwirkung | I | Ausführungsrecht der Laufzeitrolle fehlt; `PUBLIC` behält es; der zweite Lauf scheitert; der Nachtrag legt die Funktion mit den Rechten des Betreibers an |
| L9 | Text des Nachtrags: unzulässiger Bezeichner je Rolle, gleiche Rollen; gültige Namen; Text der Funktion in Einrichtung und Nachtrag | `IllegalArgumentException`; beide Rollen eingesetzt, kein Platzhalter bleibt; derselbe Text | U | Prüfung gilt allein für die Einrichtung; der Nachtrag führt eine eigene Fassung der Funktion |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-235` Nr. 3: gespeicherte Form, Eingabe stets Klartext, beschädigte Form | O1, O3, O6; beschädigt: vorhandene Fälle in `EngineObjectWriterTest` |
| `SPEC-235` Nr. 4: Reihenfolge, gemeinsamer Commit, fail-closed | O7, O9, O11, L3; O15 |
| `SPEC-235` Nr. 4: synchrone Regeln auf dem Zustand mit den Pseudonymen | Ausnahme: [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) |
| `SPEC-235` Nr. 4 letzter Absatz: `afterEqualityForms`; ein Schreibweg, der nicht pseudonymisieren kann, weist ab | O11, O12; Writer ohne gebundene Formbildung in O15, Prozessbefehl in O19 |
| `SPEC-235` Nr. 5: Klartext nur im Speicher des Aufrufs; Ereignisse und Ausgaben ohne Wert und Form | O18 |
| `SPEC-235` Nr. 7 a) bis c): ersetzen, entfernen, unverändert lassen, neue Schlüssel nur mit Klartext | O2 |
| `SPEC-235` Nr. 7 e): Formen je Wert | Ausnahme: [slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md); hier übergeben (O1) |
| `SPEC-236` Nr. 1: `pseudonymize` und Formbildung in der `UnitOfWork` des Aufrufers, Gleichheitsformen aus demselben Schlüsselbestand | O1, L3 |
| `SPEC-236` Nr. 1: `propose`, `record`, `ProposedPseudonym` | Ausnahme: [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) |
| `SPEC-236` Nr. 2: Zahl der Versionen, Reihenfolge der Attribute | L1, O8 |
| `SPEC-236` Nr. 5: fehlende Verfügbarkeit; a) bis c) benötigte Schlüssel | O15; O1, O4, O17 |
| `SPEC-236` Nr. 7 a), b), c) | O8, O15; O14; O4, O5 |
| `SPEC-236` Nr. 8 vor a): `TransactionFailed` ist kein Ausfall, bei jeder Tresoroperation | O16 |
| `SPEC-239` Nr. 2: Entzüge eines Auftrags bei `PERSISTENCE_UNAVAILABLE` des Tresors | Ausnahme: [slice-665](../open/slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md); dieser Slice baut keinen Auftragsweg |
| `SPEC-366` Nr. 1 a): Nachher gilt allein für die Prüfung der Wächter | O20 |
| `SPEC-236` Nr. 8 j) Satz 5 und 6: binden nach der Siegelzeile, Wirkung und Suchschlüssel auf dem gebundenen Stand | O4, O5, O8, L5 |
| ebenda Satz 7: verschwundener Eintrag oder entfallener Suchbezug ist ein gewöhnlicher `CONFLICT`, der ganze Aufruf läuft neu | O5 |
| ebenda Satz 8: ungültiger gespeicherter Stand | O5, gebundener Eintrag mit fremdem Kontext oder ungültigem Token |
| ebenda Satz 9: engere Wiederholung | O14 |
| ebenda Satz 10: Entscheidung für die tatsächliche Mutation | am Objektport O9, O11; im Prozessbefehl [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) |
| ebenda Satz 11: gemeinsamer Commit und Rollback | L3 |
| ebenda Satz 1 bis 4, 13 und 14; Satz 12 | Vorleistung: [slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md); Ausnahme: [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) |
| `SPEC-236` Nr. 1: getrennter Datenbankzugang des Tresors, auch nach dem Nachtrag | L8 |
| `SPEC-256` Nr. 7, Text der Anlage: zulässige Bezeichner, verschiedene Rollen, Quellschema außerhalb des Tresors, sonst kein Text | bestehende Fälle der Einrichtung bleiben grün; derselbe Text der Funktion L9 |
| `SPEC-256` Nr. 7, letzter Satz (tragende Stelle des Nachtrags): „gilt dasselbe ohne das Quellschema“ | L9 |
| ebenda: wiederholbar; ändert weder Einträge noch die Rechte an den Tabellen | L8 |
| `SPEC-237` Nr. 1 und 3: Normalisierung, Form | O6, O1 |
| `SPEC-237` Nr. 4: Wiederverwendung, Anlage mit allen Suchschlüsseln, eine Wiederholung | O3, O14, L4; Kollision des Tokens am Objektport: Fall in `ObjectTokenWriteTest` |
| `SPEC-240` Nr. 1: Freigabe je Version, Reihenfolge, Formen | L2 |
| `SPEC-253` Nr. 6: Prüfung nach der Pseudonymisierung, Index, fehlender Wert | O9, O10 |
| `SPEC-388` Nr. 1 b): Inhalt von `afterEqualityForms` | O12 |
| `SPEC-401` Nr. 1 e) (2), Nr. 3 b), Nr. 3 e) (3), Nr. 4 a) (2) und d): Prozessbefehl mit pseudonymisiertem Wert | Ausnahme: [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md); bis dahin O19 |
| `SPEC-440` Nr. 2 d) und Nr. 5 c), g) bis m) | O2, O13; O7, O9, O11, L3 |
| `SPEC-443` Nr. 3 und 4: MAC nach Berechtigung, Version und Schema; Wiederholung | O7, O13 |
| `PSEUDO-E2E-001`, `-002`: gleiche und verschiedene Klartexte | O1, O3 mit E |
| `PSEUDO-E2E-011`; `SEC-25` (a) und (d) am Schreibweg | (a) O15, (b) O16, je mit E; Relation unter einer Validierung: [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| `PSEUDO-E2E-024` (a) bis (h) | Ausnahme: (a) bis (c), (g) und (h) [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md), (d) und (e) slice-636, (f) slice-641 |
| `SEC-23` (a) und (d) am Schreibweg; `SEC-530` (b) | O18; O11 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 1 (`VLT-CT-07`, `VLT-CT-01` bis `-06`; `make contract-test`, `make integration-test-blf-persistence-postgresql`) | Vorleistung: [slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md); hier bleiben sie grün |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 2 (gültige Objektversion, vollständige Suchschlüssel, Referenzen je Version, gemeinsamer Commit und Rollback, Wiedererfassung, Wiederholung; `make test`, `make integration-test`) | O3 bis O5, O13, O14, L1, L3 bis L5 in U und E; in I am PostgreSQL-Speicher O2 und O10 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Zeile 2, erhaltener Objektzustand und Gruppenfortschritt im Lauf | Ausnahme: [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 3 (Signaturen, Matrix, Gates) | `make gates`, `make spec-abdeckung` |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Fitness Function: `PERS-CT` je Persistenzadapter | `make contract-test`; O2 und O10 ergänzen den PostgreSQL-Speicher |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Fitness Function: `E2E-031` bis `E2E-034` | `make e2e-embedded`; O13 (anderer Inhalt allein im pseudonymisierten Wert) und L3 ergänzen `E2E-034` und `E2E-032`. `make e2e-distributed` gibt es noch nicht |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Fitness Function: beide Zeilen zum Architekturtest | `make architecture-check`; die Engine importiert `blf-security` nicht |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Fitness Function: Szenarien des Driving Ports der IAM-Module | Ausnahme: Der Slice ändert diesen Port nicht |
| DoD Objektport / Lebensdauer und PostgreSQL | O1 bis O20 / L1 bis L9 |
| DoD Positionen des Lastenhefts | L6, L7 |

**Zählung der Wiederholungen** (Entscheidung des Architects vom 2026-12-23, ohne Port-Änderung): Konflikte der
Pseudonymisierung stellt das Framework selbst fest und kennzeichnet sie in `cause`. Der erste gekennzeichnete Konflikt
wiederholt den ganzen Aufruf; der zweite, gleich welcher Ursache, endet mit `PSEUDONYMIZATION_UNAVAILABLE`. Jeder andere
Konflikt folgt wie bisher `TRANSACTION_MAX_ATTEMPTS`; alle Durchläufe zählen gegen diese Höchstzahl. Tritt der
erste gekennzeichnete Konflikt im letzten erlaubten Durchlauf auf, gibt es keine Wiederholung, und der Aufruf endet mit
`PERSISTENCE_UNAVAILABLE` (`SPEC-237` Nr. 4). Eine Kollision des
Tokens löst der Objektport im selben Durchlauf mit einem neuen Token; als Konflikt tritt sie erst in
[slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) auf.

**Nachtrag am bestehenden Tresor** (F-2 aus dem Review zu slice-638): Der Weg folgt der Einrichtung. Der Adapter gibt
dem Betreiber einen SQL-Text (`PostgresVaultSetup`, neue Funktion neben `sql`), der Betreiber führt ihn bei
angehaltener Anwendung mit seiner DDL-Rolle aus. Tragende Stelle ist `SPEC-256` Nr. 7, letzter Satz. Der Text ist eine
Transaktion: Er prüft beide Rollen wie die
Einrichtung, legt `get_entry_for_update` als Eigentümerrolle an oder ersetzt sie, entzieht `PUBLIC` das Ausführungsrecht
und gibt es
allein der Laufzeitrolle. Einträge, Tabellen und übrige Funktionen bleiben unberührt. Ein `make`-Target, ein Plan oder
eine Versionsnummer des Tresors entsteht nicht: Es gibt kein Release, und der Aufruf ist wiederholbar.

**Größe:** etwa 9 Dateien im Hauptcode, 16 in den Tests, 28 Zellen.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

- **Planpräzisierung 2026-12-22 (freigegeben):** SPEC-235 Nr. 4 setzt die tatsächlich gebildeten geschützten
  Speicher-/Gleichheitsformen vor Eindeutigkeit und synchroner Validierung voraus. Slice 314 liefert den lesenden
  Bestandsvergleich, 318 den Schlüssel-/Siegelbestand. Die tatsächliche 317-Produktbindung liefert die geplante
  Speicherform und Gleichheitsformzuordnung des regulären Objekt-/Prozessschreibvorgangs. Die gemeinsame
  Writerbindung von 317 enthält bereits die fachliche Eindeutigkeitsprüfung am vorgesehenen Zustand nach
  SPEC-253 Nr. 6 und die geschuldete Datenbankgrenze. Der tatsächliche Fach- und PostgreSQL-Beleg prüft am
  regulären Objektport und am Prozessschreibweg die geschützte erlaubte Anlage und Änderung samt gültiger
  Eindeutigkeit, die geschuldete Abweisung nicht eindeutiger Werte mit Attributpfad und den gültigen erhaltenen Bestand.
  Die fachliche Prüfstufe folgt der Pseudonym-/Gleichheitsformbildung und hält die Bindung je Mandant,
  Typ und Attribut, den Vergleich aller geschuldeten Formen und die vorgesehene Behandlung fehlender Werte
  nach SPEC-253 Nr. 6. Sie erhält den geltenden Sperr- und Transaktionsvertrag. Der Datenbankindex hält die
  Eindeutigkeit auch bei konkurrierender Speicherung und Schlüsselwechsel (SPEC-256 Nr. 4 und 9).
  Die regulären Anwendungs- und Datenhaltungsbelege gehören zur 317-Closure.
  Der Writer-Vertragsnachweis beobachtet die vorgelagerte fachliche Prüfung am geplanten Stand; der
  PostgreSQL-Nachweis hält die reguläre fachliche Wirkung, die zugehörigen Gleichheitsformen und die
  Datenbankeindeutigkeit am festgeschriebenen Stand.
  Der spätere vollständige 302-Anschluss übernimmt die tatsächliche fachliche Prüfstufe und die gebundene
  Wert-/Formvorschau und belegt die Reihenfolge vor seiner synchronen Validierung. Die ursprünglichen
  317-Lieferwerte und Abnahmepflichten bleiben vollständig.
  Der disjunkte Startabschnitt nach §4 baut die produktive Formbildung in den reservierten Pseudonym-Bausteinen
  mit vorhandener Schlüssel-, Siegel- und Tresorbindung sowie eigenen regulären Unit-Fällen. Die vollständige
  Closure entsteht am gebundenen regulären Produktpfad.

- **Startabgleich 2026-12-22:** Die nachgeprüften Fassungen R2 und R3 sind vom Operator ausdrücklich freigegeben.
  Die abgeschlossenen Slices 314 und 318 tragen den gebundenen Schlüssel-, Siegel- und Formenbestand.
  Die Worktrees von 061 (`ab254a46c`) und 302 (`36b6c5250`) weisen in den beiden nach §4 reservierten
  Pseudonym-Haupt-/Testquellpfaden weder eigene Dateiänderungen noch neue Dateien auf. Der erste reguläre Baustein
  bildet die zusammengehörigen Speicher-/Gleichheitsformen mit vorhandener Schlüssel-, Siegel- und Tresorbindung,
  verwendet die vorhandenen Fixtures lesend und trägt eigene reguläre `blf-security`-Unit-Fälle.
  Writer, Komposition, gemeinsame Prozess-/Persistenzpfade und gemeinsame Sensoren werden erst nach Übergabe
  bearbeitet. Der komplette produktive Abnahmeweg bleibt nach §5 geschuldet; der Teilbau bleibt auf slice-317.

- **Disjunkter Bauabschnitt:** `PseudonymEqualityForms.kt` bildet aus einer gemeinsamen Lesung des aktiven
  und der lesbaren MAC-Schlüssel die Speicherform und Gleichheitsformen eines gesetzten stabilen Attributwerts
  (SPEC-235 Nr. 7, SPEC-236 Nr. 1, SPEC-237 Nr. 1 bis 3). Die bestehende Lesung der Gleichheitsformen nutzt
  dieselbe Formbildung. Ein eigener Unit-Fall beobachtet die aktive Speicherform, alle lesbaren Formen und
  die gemeinsame Schlüsselstandslesung am vorhandenen synthetischen Schlüssel-/Tresor-Aufrufträger.
  Die T1-Formbildung bindet die vorhandene Siegelzeile und bestimmt die Referenz einer neu geschriebenen Version.
  Die gemeinsame AAD-Bytefolge aus Kontext und Token steht im Pseudonympaket zur Verfügung und trägt auch die
  spätere Rückführung und Erneuerung einer Siegelung. Die regulären Aufrufprüfungen liegen im reservierten Testpaket.
  Sie beobachten Neuanlage, erneutes Schreiben, unveränderte Versionsfortführung und eine reguläre Siegelrotation.
  Gelesen wurden auch SPEC-241 Nr. 2 b) und SPEC-246. Der Tresorvertrag am gemeinsamen Writeranschluss hält den
  aktuellen Eintragsbestand von der Lesung bis zur vollständigen Ersetzung der Siegelung und Suchschlüssel am Commit
  konsistent (SPEC-236 Nr. 7 c), SPEC-241 Nr. 2 b)). Der bisherige Portvertrag gewährleistet diese Bindung über die
  getrennten Aufrufe hinweg nicht. Die konkrete Tresor-/Writerbindung und ihr regulärer Nachweis des vollständigen
  Suchschlüsselbestands und der Versionsreferenzen bei gleichzeitiger Wiedererfassung folgen der Dateiübergabe.
  Die transaktionale Wirkung und vollständigen Vertragsfälle an den vorhandenen gebundenen Memory- und
  PostgreSQL-Trägern gehören zum Writeranschluss.
- **Übernahme des gebundenen Tresorstands (freigegeben 2026-12-22):** Der nach SPEC-236 Nr. 8 j) vorgeschlagene
  Vertrag `getForUpdate` wird im gemeinsamen Port-/Writerabschnitt umgesetzt. `PseudonymVault.kt`,
  `PostgresPseudonymVault.kt` mit der vorhandenen Tresor-Schemaressource `postgresql-vault.sql`,
  `MemoryPseudonymVault.kt`, ihre tatsächlichen Aufrufer und regulären Testbindungen erhalten dieselbe
  transaktionsgebundene Eintragslesung. `find` und `get` behalten ihre Lesendenverträge. Der gebundene
  aktuelle Eintrag geht in `PseudonymWriteForms` bei der Wiederverwendung ein. Der gebundene Stand trägt die
  Wiederverwendungs-/Suchschlüsselentscheidung nach SPEC-236 Nr. 7 c) und
  SPEC-241 Nr. 2 b). Die Prozess- und Objektwriter halten die vorgesehene Sperrfolge, den Rechts-/Regelvertrag,
  vollständige Herkunft und die bereits festgelegte Standwahlvorbereitung sowie den gemeinsamen Commit von
  Objektversion, Gleichheitsformen, Referenzen, Tresor, Audit und Outbox. Der disjunkte Bauabschnitt behält
  seine Dateireservierung. Der öffentliche Port, die Adapter, der Writer und die gemeinsamen Prüffälle werden
  erst nach der bestätigten Dateiübergabe aus den laufenden Slices geändert.
- `PseudonymVaultContract` führt VLT-CT-07 in der regulären Memory-Vertragsbindung von `PseudonymContracts` und
  in `PersistenzVertragsfaelleTest` mit der eingeschränkten PostgreSQL-Anwendungsrolle aus. Die Fälle tragen
  tatsächlich nebenläufige, reguläre Transaktionen mit beobachteter Eintragsbindung bis Commit bzw. Abbruch
  und vollständiger anschließender gebundener Lesung. Sie beobachten die bereits begonnene zweite Lesung bis
  zum Transaktionsende der ersten Transaktion und ihren vollständigen Ausgang innerhalb endlicher Frist.
  Der Vertrag nutzt die vorhandene Prüfform `ContractTiming` mit `ContractClock` und ihren begrenzten Warte- und
  Abschlussfristen. Die Memory-Vertragsbindung übergibt die gemeinsame gesteuerte Zeitform an `MemoryDatabase`
  und den `PseudonymVaultSubject`, die PostgreSQL-Vertragsbindung die entsprechende Wandzeitform. Beide führen
  das neue Orakel über ihre reguläre UnitOfWork und ihre tatsächliche Tresorimplementierung aus. VLT-CT-01–06
  bleiben vollständig erhalten. Der Produkt-Durchstich prüft die festgeschriebenen geschützten Formen, Suchschlüssel,
  versionsbezogenen Referenzen, regulären Wiedererfassung und die vorhandenen Wiederholungs-/Rollback-Ausgänge.
  Für Portsignaturen, Abdeckungs- und Sensorbindung gelten `make port-signaturen-schreiben`, die betroffenen
  Beschreibungen unter `harness/sensors/`, `make contract-test`, `make integration-test-blf-persistence-postgresql`,
  `make gates` und die regulären Closure-E2Es. 280 übernimmt dieselbe gebundene Eintragslesung beim REKEY_VAULT;
  279 verwendet weiterhin den regulären Rückführungspfad und die gemeinsame intern festgelegte AAD-Bildung.

- **Planänderung 2026-12-23** (Planner): Port, beide Adapter, Schemaressource, Signaturstand und `VLT-CT-07` aus den
  beiden vorstehenden Punkten trägt
  [slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md).
  Hier bleibt der Aufruf: `PseudonymWriteForms` sucht mit `find`, bindet nach der Siegelzeile mit `getForUpdate` und
  entscheidet auf dem gebundenen Stand (O4, O5, L5). Matrix, Satztabelle und Datei-Tabelle sind ergänzt; für die
  Anschlussarbeit gehen sie den älteren Punkten vor.
- **Gebaut auf dem Zweig:** der disjunkte Abschnitt in `blf-security` mit `PseudonymWriteFormsTest` und
  `PseudonymEqualityFormsTest`; Review ohne Befund. `PseudonymWriteForms` ist noch nirgends verdrahtet und liest den
  Eintrag bisher ohne Sperre.
- **Schnitt 2026-12-23:** Der Prozessbefehl liegt in
  [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md). Wo ältere Punkte dieser
  Sektion
  den Prozessschreibweg
  nennen, gilt er dort. Der Umbau in `prepare` und `apply` aus slice-566 ist dessen Grundlage.
- **Nebeneinander:** mit slice-630 möglich; gemeinsam sind `PostgresRegisteredObjectStoreTest.kt`,
  `PersistenzVertragsfaelleTest.kt`, Matrix, Sensor-Beschreibungen und Stempel. Mit slice-302 teilt er
  `EngineObjectWriter.kt`, `ObjectComponent.kt` und `Basiskomposition.kt`; er geht vor dessen Writeranschluss. Wer als
  Zweiter nach `main` geht, erzeugt Matrix und Stempel nach dem Merge neu.
- **Gebauter Stand 2026-12-23:** Die Datei-Tabelle nennt die gebauten Dateien. O15 am Tresor bleibt Unit: Ein
  Tresor in der Datenbank des Objektspeichers scheitert als `TransactionFailed` und folgt O16. Setzt ein Befehl einen
  geführten Wert auf denselben Klartext, lässt der Quellschutz ihn zu, und die Form entsteht unter dem aktiven
  Schlüssel neu (`SPEC-235` Nr. 7 a) und c), `SPEC-440` Nr. 2 d)).

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `ObjectPortKernelContractTest` „allgemeine Objektbefehle und Abfragen gegen den Kern“ | `ObjectPortKernelContractTest` „Objektbefehle und Abfragen gegen den Kern“ | Ziel hält alles |
| `SourcePseudonymEqualityDurchstichTest` „geführte gleiche Pseudonyme behalten ihre Form und belegen jede frische Schreibung“ | `SourcePseudonymEqualityDurchstichTest` „geführte gleiche Klartexte tragen die Form des aktiven Schlüssels und belegen jede frische Schreibung“ | Ziel hält alles |
| `PostgresPseudonymVaultTest` „Eine unterbrochene Referenzoperation ergibt den wertfreien Tresorfehler“ | `PostgresPseudonymVaultTest` „Die Freigabe eines Verweises gibt TransactionFailed unverändert weiter“ | Wertfreie Meldung: `PostgresPseudonymVaultIntegrationTest` „ein SQL-Fehler jeder Tresorfunktion ist TransactionFailed in der Einstufung der Datenhaltung“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Gleichheitsbindung aus Slice 314 sowie gespeicherter Schlüsselbestand
und Siegelzeile aus Slice 318 sind produktiv verwendbar. Der Architect-Startabgleich bestätigt den tatsächlich
lieferbaren disjunkten Bauabschnitt und seine Dateireservierung gegenüber den laufenden Slices. Im eigenen Zweig
und Worktree baut 317 zuerst die produktive Formbildung auf vorhandenen Schlüssel-, Siegel- und Tresorbausteinen.
Für diesen Abschnitt sind in `blf/core/blf-security/` die Paketdateien
`src/main/kotlin/io/github/pt9912/openiam/blf/security/pseudonym/` und eigene Unit-Fälle samt lokalen synthetischen
Memory-Fixtures in `src/test/kotlin/io/github/pt9912/openiam/blf/security/pseudonym/` reserviert. Der Startabgleich
hält den tatsächlichen Besitz, die reguläre `blf-security`-Testprüfeinheit und den verbleibenden Anschluss im Anspruch
fest. Vorhandene gemeinsame Fixtures sind lesend verwendbar.

**Anschluss des gemeinsamen Produktpfads:** Die Arbeit an Writer und Komposition beginnt, sobald
[slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) auf `main` liegt und in den
Zweig eingearbeitet ist. Die Schreib- und Prozessverträge aus slice-061, slice-315, slice-566 und slice-582 liegen auf
`main`, ebenso die Klarstellung in `SPEC-237` Nr. 4 zur Zählung. Auf slice-561, slice-562
und slice-563 wartet der Slice nicht.
[slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) folgt auf diesen Slice.
Nach der vollständigen Closure von 317 erhält 302 dessen integrierte neue geschützte Writer- und
Gleichheitsformbindung einschließlich der bereits vollständig gebauten und regulär belegten fachlichen
Eindeutigkeitsstufe und Datenbankgrenze. 302 belegt auf diesem integrierten Stand die tatsächliche Reihenfolge
der vorgelagerten Stufe zur synchronen Validierung in seinem eigenen Writeranschluss.

**Rückführungen**

- `in-progress` → `next` (zu groß): L8 und L9 (Nachtrag am Tresor) gehen in einen eigenen Slice, der vor dem ersten
  Release in `done/` liegt.
- `in-progress` → `next` (zu groß): O9 und O10 (Eindeutigkeit) gehen in einen eigenen Slice vor slice-302.
- `in-progress` → `open` (blockiert): Ein Fall zur Eindeutigkeit (O9, O10) braucht eine Änderung am Speicher-Port oder
  am Schema; der Architect entscheidet.

## 5. Closure-Trigger

Der produktive Pfad mit geschützten Schreibformen, der vorgelagerten fachlichen Eindeutigkeitsprüfung und
der Datenbankgrenze sowie sein regulärer Fach- und PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein zurückgerollter Schreibvorgang könnte eine Form oder Tresorreferenz hinterlassen. **Ausgang:** entfallen.
  Der E2E-Fall zu L3 bricht nach jedem Schreiben und beim Commit ab und vergleicht danach jede Zeile des Mandanten in
  beiden Schemas.
- Ein vor [slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md)
  eingerichteter Tresor kennt `blf_vault.get_entry_for_update` nicht. Mit dem ersten Aufrufer in diesem Slice endet dort
  jede Wiederverwendung eines Tokens mit `UNAVAILABLE`, bis der Betreiber den Nachtrag ausführt; geschrieben wird dabei
  nichts. L8 und L9 prüfen den Nachtrag, `docs/user/pseudonymisierung.md` beschreibt ihn —
  **Ausgang:** entfallen. Der Nachtrag ist gebaut, wiederholbar und an einem Tresor im alten Stand belegt (L8, L9). Der
  Code am Objektport lautet `PERSISTENCE_UNAVAILABLE`; so steht es in der Anleitung. Ein Release mit dem alten Stand
  gibt es nicht.
- Der Objektspeicher legt die Gleichheitsformen je Wert unter der Form aus dem Objektzustand ab und prüft nicht, ob sie
  unter den übergebenen ist (`SPEC-441` Nr. 4 a) (1)). Dieser Slice baut den ersten produktiven Aufrufer und muss es
  zusichern: Die Form des aktiven Schlüssels im Objektzustand ist eine der Formen in `equalityForms` (O1). Übernommen
  aus slice-630 — **Ausgang:** entfallen. O1 hält am Objektport, dass die Form des aktiven Schlüssels unter den
  übergebenen ist. Der Prozessbefehl weist neue Werte bis
  [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) ab (O19).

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

**Closure, 2026-12-23.** Der Objektport schreibt neue Werte stabiler und rückführbarer Attribute, in PostgreSQL
gemeinsam mit Formen, Tresor, Audit und Outbox.

- **Was hat funktioniert:** Die Teilung vom 2026-12-23 hielt; keine Zelle ging an einen anderen Slice zurück. Der Merge
  mit slice-639 und slice-640 verlor keine Zeile in `soll.tsv` und keinen Testfall.
- **Was ging anders als geplant:**
  - F-1 (HIGH): Ein SQL-Fehler im Tresor oder an der Siegelzeile endete am Objektport stets mit
    `PSEUDONYMIZATION_UNAVAILABLE`; bei `40P01`, `40001` und `55P03` blieb die Wiederholung aus. O16 blieb grün, weil
    das Double im Unit-Fall selbst `TransactionFailed` warf. Die erste Plankorrektur (`97f75f1a5`) behob das nicht
    (F-2). Jetzt wirft jede Tresoroperation `TransactionFailed` in der Einstufung der `UnitOfWork`.
  - `make e2e-embedded` auf `6b7bf9e64` endete mit Exit 2: Ein Fall zum Löschen erwartete noch den alten Code. Behoben,
    auf `6aa9a1e0a` Exit 0.
  - V-1: Von [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative
    „neuer Schlüssel fehlt einer Instanz“ ist hier allein der Teil Anlage belegt. Die Position trägt der
    vollständige Nachweis von „Zusatzwissen nicht verfügbar“.
- **Berichte:** [Code-Review](../../../reviews/2026-12-23-slice-317-review.md): F-1 bis F-6 behoben, die Nachschau ist
  nicht blockierend. [Verifikation](../../../reviews/2026-12-23-slice-317-verifikation.md): V-1 bis V-4 erledigt, der
  Rest von V-1 bei slice-280; im Nachtrag nicht merge-blockierend.
- **Mutationen:** 99 Belege des Implementers; vier blieben grün, je mit rotem Ersatz. Neun eigene der Verifikation,
  alle rot. Grenze: Der Deadlock im Tresor ist eingespielt, ein echter ist nicht erzeugt.
- **Läufe:**

  | Target | Commit | Exit |
  |---|---|---|
  | `make e2e-embedded` vor dem Review | `7c3b6ea68` | 0 |
  | `make process-proof-check`, `make test`, `make contract-test`, `make integration-test` | `bfeb15101` | je 0 |
  | `make spec-abdeckung` | `23f86a7a6` | 0 |
  | `make e2e-embedded` (249 Fälle) | `53a994149` | 0 |
  | `make keycloak-e2e-embedded` (14 Fälle, dazu einer im zweiten Testlauf) | `53a994149` | 0 |
  | `make gates` mit `make stempel-check` | `53a994149` | 0 |

  `bfeb15101` ist der Merge mit slice-639 und slice-640; bis `53a994149` ändern sich allein Stempel und Matrix, danach
  allein `docs/`. Das löst nach `SPEC-542` Anm. 10 Nr. 6 keinen neuen E2E-Lauf aus. `make gates` auf `main` (§5) steht
  aus: Der Zweig geht ohne Squash nach `main`, und der Lauf erfolgt dort vor dem Push. Bringt `main` vorher eine Datei
  außerhalb von `docs/`, `spec/` und `stempel/`, laufen auch die E2E-Targets und `make spec-abdeckung` erneut.
- **Lerneintrag, neuer Sensor:** Ein Fehler, den ein Double selbst in der erwarteten Form wirft, belegt nicht, dass der
  Adapter ihn so wirft. `PostgresPseudonymVaultIntegrationTest` „ein SQL-Fehler jeder Tresorfunktion ist
  TransactionFailed in der Einstufung der Datenhaltung“ hält das am echten Tresor,
  `ProtectedValuesDurchstichTest` „ein Datenbankfehler im Tresor und an der Siegelzeile folgt den Regeln der
  Datenhaltung“ am Objektport. Eine neue Tresorfunktion bekommt in beiden ihre Zeile.
- **Beobachtungs-Register:** Belege zu
  [Double und Adapter](../observations/BEO-ALL/double-und-adapter-weichen-an-randform-ab/evidence/slice-317.md),
  [Ausnahme außerhalb der
  Abbildung](../observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/evidence/slice-317.md),
  [E2E-Fall lehrt alten
  Zustand](../observations/BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand/evidence/slice-317.md),
  [DoD sagt Ungebautes zu](../observations/BEO-ALL/dod-sagt-ungebautes-zu/evidence/slice-317.md) und
  [Kotlin-Zeile](../observations/BEO-ALL/kotlin-zeile-ueber-120-zeichen/evidence/slice-317.md).
- **Weitergegebene Teile:**

  | Teil | Träger |
  |---|---|
  | Migrationsauftrag und Gleichheitsabfrage, wenn der neue Schlüssel einer Instanz fehlt |
  [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md), Zelle M1 |
  | Entzüge eines Auftrags bei Ausfall des Tresors (`SPEC-239` Nr. 2) |
  [slice-665](../open/slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md), T2 und T3 |
  | Relation unter einer Validierung (`PSEUDO-E2E-011`) |
  [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md), E3 |
  | Neuer Wert im Prozessbefehl |
  [slice-650](../in-progress/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md), P1 bis P17 |

- **An den Architect, nach dem Merge und vor dem Bau von slice-650:** F-7: In `SPEC-366` Nr. 1 a) ist der Bezug von
  „Dieses Nachher gilt allein …“ unklar; Vorschlag „Das Nachher mit der gespeicherten Form gilt allein …“. F-8:
  `SPEC-239` Nr. 4 b) nennt bei Ausfall des Tresors allein `PSEUDONYMIZATION_UNAVAILABLE`; der Verweis auf `SPEC-236`
  Nr. 8 fehlt. Die Startbedingung von slice-650 nennt beide.
- **Risiken aus §6:** alle drei entfallen, Begründung dort.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
