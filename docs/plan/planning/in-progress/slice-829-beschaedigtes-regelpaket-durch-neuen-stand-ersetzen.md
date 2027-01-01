# Slice slice-829: Ein beschädigtes Regelpaket durch einen neuen Stand ersetzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md). Ihr Ziel in §1 nennt den Regelkatalog als Teil des Kerns; die
Aktivierung entstand dort.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)

**Berührte Spec-Stellen:** `SPEC-041` f) (4), (5) und i) ·
[LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4 · `SPEC-005` Nr. 4 ·
`SPEC-461` Nr. 2 a) · `SPEC-463` Nr. 5 · `SPEC-044` · `SPEC-466` (`REG-E2E-021`). Die Texte sind mit diesem Plan
festgelegt; der Bau ändert sie nicht.

**Verantwortlich:** pt9912, Zweig `slice-829`.

**Autor:** Claude (Architect). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Lädt der aktive Stand eines Regelpakets nicht, lässt sich ein späterer, freigegebener Stand desselben Pakets
aktivieren. Danach sind alle berechneten Attribute, die das Paket noch führt, zur Neuberechnung vorgesehen.

**Ist** (gelesen an `c97c531f7`; die mit P gekennzeichneten Punkte mit Proben belegt an `37b4ee904`, seitdem ist
`blf-catalog`, `blf-model` und `blf-rules` unverändert):

- P: `affectedTypes` in `RulePackageCatalog.kt` lädt den abgelösten Stand, um geänderte Regeln zu finden. Ist sein
  Inhalt verändert oder fehlt seine Entgegennahme, endet die Aktivierung mit `RULE_PACKAGE_INTEGRITY_FAILED`. Nur ein
  Stand ohne Regeln berechneter Attribute ist aktivierbar.
- P: Ein anderes Paket, dessen aktiver Stand nicht lädt, weist die Aktivierung ab, mit Ereignis zu seinem Stand.
- Ein nicht typprüfbarer Stand eines anderen Pakets endet heute mit `RULE_PACKAGE_REJECTED`, weil `RuleChecker.check`
  ihn wie einen Kandidaten prüft.
- `abortWitnesses` endet am ersten früheren Stand, der nicht lädt, auch wenn ein anderer die Definition belegt.
- Ein offener Aktivierungsauftrag eines nicht ladenden Stands hält die jüngeren des Mandanten auf: `RuleActivationWork`
  nimmt den mit der kleinsten `version` und `sequence` und scheitert an ihm jedes Mal. Ohne den Abschluss nach
  `SPEC-041` f) (4) bliebe die Neuberechnung des neuen Stands aus.

**Ausdrücklich NICHT in diesem Slice:**

- Kein Weg, der mehrere zugleich nicht ladende Pakete ablöst — `SPEC-041` f) (5) nennt die Grenze und die Abhilfe.
- Keine Änderung an schon angelegten Aufgaben der Neuberechnung, die den alten Stand pinnen — für sie gelten Versuche,
  `QUARANTINED` und Verwerfen nach `SPEC-004` unverändert.
- Keine Felder `attributeIds` und `revision` am Aktivierungsauftrag —
  [slice-626](../open/slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md) führt sie ein
  und übernimmt dabei, dass nach der Ablösung eines nicht ladenden Stands alle Attribute als geändert gelten.
- Kein Berechtigungsmodell — seine Aktivierung hat eine eigene Prüfung (`SPEC-384`).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [x] **Ablösen:** Ein späterer Stand desselben Pakets wird aktiviert, obwohl der aktive nicht lädt; jeder Typ mit
      einer Regel eines berechneten Attributs erhält einen Auftrag, offene frühere Aufträge des Pakets sind
      abgeschlossen. Ein Fehler der Datenhaltung wird dabei nie geduldet (RP-1 bis RP-7, RP-17).
- [x] **Nachweis:** Das Ereignis zum nicht ladenden Stand entsteht je Stand einmal, mit der Aktivierung oder mit ihrer
      Abweisung (RP-1, RP-8, RP-9).
- [x] **Anderes Paket und Abbruchangaben:** Der nicht ladende Stand eines anderen Pakets und ein unbelegter Abbruch
      weisen mit dem festgelegten Code ab; ein belegter Abbruch gelingt. Der Weg läuft im E2E (RP-10 bis RP-16).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [x] Der Diff ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [x] Anwenderdoku nach §3 angepasst.
- [x] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [x] Unabhängiges Review und unabhängige Verifikation mit Berichten unter `docs/reviews/`.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben, oder §7 nennt, dass keine Beobachtung anfiel.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/RulePackageCatalog.kt` | update | `affectedTypes`, `checkActivation`, `publishRegular`, `abortWitnesses`; mehrere Ereignisse je Abweisung |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/PackageContentReader.kt`, `PackageApprovals.kt` | update | Die Abweisung des Inhalts durch `PackageLoad` trägt eine eigene Art (`ContentNotLoadable`); aus der Schlüsselquelle verliert sie sie |
| `blf/core/blf-catalog/src/main/kotlin/io/github/pt9912/openiam/blf/catalog/ActivationJobAccess.kt` <!-- d-check:ignore (entsteht mit diesem Slice) --> | neu | Zugang des Katalogs zu den drei Operationen der Aktivierungsaufträge |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/komposition/` (`Basiskomposition.kt`, `BlfModelComposition.kt`), `blf/testing/blf-testing/src/test/` (`KatalogWelt.kt`) | update | Zugang des Katalogs zu `openActivations` und `updateActivation` neben `insertActivation` |
| `blf/core/blf-catalog/src/test/` (`CatalogFixture.kt`) | update | Zugang in der neuen Form |
| `blf/core/blf-catalog/src/test/` (`FreigabenachweisTest.kt`) | update | Die Aktivierung mit beschädigtem Vorgänger gelingt; das Ereignis zu ihm steht vor dem der Aktivierung |
| `referenzanwendung/src/test/` (`ProzessHerkunftSpeicherTest.kt`) | update | Zugang in der neuen Form |
| `blf/testing/blf-testing/src/test/`, eigene Testklassen für Ablösung, Ausnahmen und Abbruchangaben | neu | RP-1 bis RP-14, RP-16, RP-17 an den gebundenen Doubles ([ADR-0108](../../adr/0108-gebundene-doubles-als-test-fixtures-und-satzspeicher-ueber-deklarierte-tabellen.md)) |
| `referenzanwendung/src/durchstich/` | update | RP-15 (`REG-E2E-021`) |
| `tools/repo/process-proof/soll.tsv`, `JvmProofPolicy.java` | update | Aufrufe des Katalogs stehen im Soll; neu abgeleitet, nicht von Hand. Die Auswahlliste nennt die Methoden, die Belege für Abbrüche lesen; `AuthorityRules.java` bleibt |
| `docs/user/regelpakete.md`, `docs/user/autorisierung-einrichten.md` | update | neuer Abschnitt zum Ersetzen eines nicht ladenden Pakets, Schritte unten; Abhilfe zu `RULE_PACKAGE_INTEGRITY_FAILED` |
| `docs/user/auftraege-und-warteschlangen.md` | update | „er braucht den alten Stand nicht“ gilt nur, wenn ein anderer Stand die Definition belegt; Weg in zwei Schritten, solange die Entgegennahme des alten Stands besteht, sonst ist sie zuerst wiederherzustellen (`SPEC-005` Nr. 4); spätere Version als weitere Abhilfe |
| `harness/README.md`, `harness/sensors/` | update | Zeilen der geänderten Targets |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt; Stempel, die die Läufe schreiben |

**Schritte für die Anwenderdoku** (`SPEC-041` f) (4) und (5)):

1. Am Audit-Ereignis mit `LOADED` und `REJECTED` bzw. am Code der Abweisung das Paket bestimmen, dessen Stand nicht
   lädt.
2. Laden mehrere nicht: zuerst die gemeinsame Ursache prüfen, also `INSTALLATION_ID`, Schlüsselhistorie, eingebundene
   Typen und Deklarationen; danach Entgegennahmen und Inhalte wiederherstellen, bis höchstens ein Paket übrig ist.
   Erneutes `submit` eines bekannten Stands stellt nichts wieder her.
3. Das übrige Paket unter neuer `version` mit neuen Unterschriften übergeben und aktivieren; danach die anderen.
4. Hält der Auftrag eines früheren Stands die Aktivierungsarbeit auf, obwohl der aktive Stand lädt, hilft keine neue
   Version: den früheren Stand wiederherstellen.

**Text** für `docs/user/auftraege-und-warteschlangen.md`, Absatz „Der Stand einer Instanz lädt nicht“,
Punkt „Beheben“. Er baut auf dem Text von
[slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md) auf und
ist eingetragen:

> Binden Sie die fehlende Deklaration bzw. den Befehl wieder, oder stellen Sie den Paketstand her. Oder legen Sie den
> Abbruch der Definition mit `processAborts` in einer neuen `version` fest. Das gelingt ohne den alten Stand, wenn ein
> anderer früherer Stand des Pakets lesbar ist und die Definition führte. Führte allein der alte Stand sie, gehen Sie in
> zwei Schritten vor: Aktivieren Sie eine `version`, die die Definition führt, ohne sie abzubrechen, und brechen Sie sie
> mit der nächsten ab. Fehlt die Entgegennahme des alten Stands, stellen Sie sie zuerst wieder her.

**Ausnahmen je Aufrufstelle**, gelesen an `c97c531f7`. Geduldet wird nach der Herkunft der Abweisung, nie nach ihrem
Code: allein die vermerkte Abweisung des eigenen Ladevertrags (`LoadRejections`), die Abweisung des Inhalts durch
`PackageLoad` und die der Typprüfung von P1. „Weiter“ heißt: P1 bleibt aktiv, nichts ist geschrieben.
`TransactionFailed` läuft bei `CONFLICT` neu und endet sonst mit `PERSISTENCE_UNAVAILABLE`; eine andere `BlfException`
behält ihren Code; jede übrige Ausnahme verlässt den Aufruf unverändert.

| Aufrufstelle | Art der Ausnahme | Ausgang | Zelle |
|---|---|---|---|
| P1: `standReceipt` | Entgegennahme fehlt (`LoadCheckFailed`) | geduldet, Ereignis nach i) | RP-2 |
| P1: `RecordStore.get` der Entgegennahme | `TransactionFailed`; `BlfException` mit `PERSISTENCE_UNAVAILABLE`; `IllegalArgumentException` | weiter | RP-5 |
| P1: `canonical` mit `ReceivedApproval.parse` und `checkLoad` | `digest`, Nachweis, Bindung, Unterschrift, Schlüssel fehlt in der Historie (`LoadCheckFailed`) | geduldet, Ereignis nach i) | RP-1, RP-2 |
| P1: Lesen der Schlüssel (`TenantAllowlist.historical`, `legacyKeys` der Anwendung) | `TransactionFailed`; `BlfException` jedes Codes, auch `RULE_SNAPSHOT_UNAVAILABLE` und die eines anderen Ladevertrags; andere `RuntimeException` | weiter | RP-5 |
| P1: `PackageLoad.read` | Umschlag oder fremde Operation (`RejectedRulePackageLoad`, dort `LoadCheckFailed`) | geduldet, Ereignis nach i) | RP-2 |
| P1: `PackageLoad.read` | anderer Inhalt (`BlfException` mit `RULE_SNAPSHOT_UNAVAILABLE`) | geduldet, ohne Ereignis | RP-3 |
| P1: `RuleChecker.check`, neu; `snapshot` liest allein im Speicher | `BlfException` der Prüfung, gleich welchen Codes | geduldet, ohne Ereignis | RP-3 |
| P2: `approvals.checkActivation`, `content.regular`, `RuleChecker`, `checkTogether`, `DeclaredEventCycles`, `CatalogPublicationProof` | jede | wie heute | RP-6 |
| Q: `activeForPublication` | `TransactionFailed`; `BlfException` mit `PERSISTENCE_UNAVAILABLE`, auch bei unvollständigem Lesen | weiter | RP-16 |
| Q: `loadRegular` | `LoadCheckFailed`; `RULE_SNAPSHOT_UNAVAILABLE` des Inhalts | Abweisung nach f) (5) | RP-10, RP-11 |
| Q: `loadRegular`, Datenhaltung und Schlüsselquelle | wie bei P1 | weiter | RP-16 |
| Q: `RuleChecker.check` | `BlfException` der Prüfung, heute `RULE_PACKAGE_REJECTED` | Abweisung mit `RULE_SNAPSHOT_UNAVAILABLE` | RP-11 |
| Frühere Stände: `count` und `find` in `abortWitnesses` | `TransactionFailed`; `BlfException` mit `PERSISTENCE_UNAVAILABLE`, auch bei unvollständigem Lesen | weiter | RP-16 |
| Frühere Stände: `get` der Entgegennahme in `readHistorical` | fehlt: `RejectedRulePackageLoad`, heute außerhalb von `checkedLoad` und deshalb nicht vermerkt | belegt nichts; Ereignis nach i), dafür vermerken | RP-14 |
| Frühere Stände: `content.historical` | `LoadCheckFailed`; `RULE_SNAPSHOT_UNAVAILABLE` des Aufbaus | belegt nichts; Ereignis nach i) allein beim ersten | RP-13, RP-14 |
| Frühere Stände: Datenhaltung und Schlüsselquelle; Schlüssel oder `sequence` passt nicht zur Zeile (`unavailable`) | wie bei P1; `PERSISTENCE_UNAVAILABLE` | weiter | RP-16 |
| `openActivations`, `updateActivation`, `insertActivation` | `TransactionFailed`; `BlfException`; `updateActivation` liefert `false` | weiter; `false` gilt als `CONFLICT`; eine `BlfException` aus Abschluss und Anlage mit dem Ereignis zu P1 und dem der Abweisung | RP-17 |
| Zugang zu den Aufträgen nicht gebunden, P1 lädt nicht | `BlfException` mit `PORT_NOT_CONFIGURED` | `PORT_NOT_CONFIGURED`, nichts aktiviert; Ereignis zu P1 und das der Abweisung | RP-17 |
| Teilnehmer `activated`; `AuditWriter.append` mit beiden Ereignissen | `BlfException` des Teilnehmers; `TransactionFailed` beim Anhängen | Abweisung mit beiden Ereignissen; weiter | RP-9 |

**Festlegungen des Baus zu dieser Tabelle:**

- „Nichts ist geschrieben“ meint Stände, Aufträge und Abbruchfestlegungen. Eine `BlfException` aus der Prüfung des
  Katalogs hinterlässt das Ereignis nach h) mit ihrem Code. Steht ein Ereignis zu einem geduldeten Stand an, hinterlässt
  auch eine `BlfException` nach der Prüfung beide Ereignisse (`SPEC-041` i)): aus `updateActivation`,
  `insertActivation` und beim fehlenden Zugang zu den Aufträgen. Die Ablösung ist zurückgerollt; die Ereignisse
  entstehen in einer eigenen Transaktion. `openActivations` läuft vor dem Laden von P1, dort steht noch keines an.
  Steht keines an, verlässt die `BlfException` den Aufruf wie im Bestand ohne Ereignis, ebenso eine
  `TransactionFailed`.
- Die offenen Aufträge früherer Stände liest der Katalog vor der Prüfung, sobald das Paket einen aktiven Stand hat. Ein
  Auftrag eines anderen Mandanten in der Antwort zählt nicht (`SPEC-300` Nr. 5). Ohne gebundenen Zugang ist nicht
  feststellbar, ob einer offen ist; der Katalog lädt P1 dann auch ohne Regel eines berechneten Attributs in P2.
- Die Ereignisse zu Übergabe und Aktivierung eines Regelpakets tragen `EXECUTED`, `packageId` und `sequence`, aber
  kein `ruleApproval` mit `RECEIVED` bzw. `ACTIVATED`, Ersteller und Freigebendem. Die Abweichung von `SPEC-041` h)
  bestand vor diesem Slice, slice-834 behebt sie; die Fälle hier halten `EXECUTED` fest. `docs/user/regelpakete.md`
  nennt den Stand des Codes.
- `SPEC-041` i) verlangt für das Ereignis mit `LOADED` allein die Folge in der Kette. Sein `occurredAt` ist der
  Zeitpunkt des Ladens und kann nach dem des Ereignisses der Aktivierung liegen.
- Q wird vor dem Inhalt von P2 vollständig geprüft, auch gegen die Typen: Bei nicht typprüfbarem Q und geändertem P2
  gilt der Code zu Q (Fall zu RP-11).
- Ohne Regel eines berechneten Attributs in P2 und ohne offenen Auftrag wird P1 nicht geladen und hinterlässt kein
  Ereignis (Fall zu RP-7).
- Belegen mehrere nicht lesbare frühere Stände eine `definitionId` nicht, gilt der Code des zuerst gelesenen.
- RP-5, Mutation „Duldung nach dem Typ statt nach dem Vermerk“: Für sich ändert sie kein Verhalten, weil
  `PackageApprovals` und der Ladevertrag die Abweisung eines anderen Stands zuvor in eine einfache `BlfException`
  wandeln. Rot wird sie zusammen mit dem Wegfall dieser Umwandlung.
- RP-16: Stand 1 führt den abgebrochenen Prozess neben Stand 0; so wird auch eine beim früheren Stand geduldete
  `BlfException` sichtbar, obwohl ein anderer Stand die Definition belegt.

**Zustandsraum:** Paket des nicht ladenden Stands (dasselbe aktiv, dasselbe früher, ein anderes) mal Art, auf die er
nicht lädt: Inhalt geändert, Entgegennahme fehlt, fremder Geltungsraum im Nachweis, `digest` nachgewiesen und Inhalt
nicht ladbar, nicht typprüfbar. P1 ist der aktive, P2 der spätere Stand des Pakets P, Q ein anderes Paket.

| Zelle | Aufbau | Erwartung | Rote Mutation | Stufe |
|---|---|---|---|---|
| RP-1 | P1 mit zwei Regeln berechneter Attribute an T1 und T2, Inhalt geändert; P2 ändert allein die an T1 | P2 aktiv, P1 `RETIRED`; Aufträge für T1 und T2; Ereignisse in dieser Folge: `LOADED`/`REJECTED` mit P1, Akteur `system`/`catalog`, Korrelation des Aufrufs; `ACTIVATED` | Abweisung wie heute; allein T1 erhält einen Auftrag; Ereignis zu P1 fehlt; Folge vertauscht | Unit |
| RP-2 | wie RP-1, je: Entgegennahme von P1 fehlt; Nachweis unlesbar; Schlüssel fehlt in der Historie; Unterschrift falsch; fremde Operation bei passendem `digest`; Nachweis mit anderer `installationId` bzw. anderem Mandanten | wie RP-1, `reasonCode` `RULE_PACKAGE_INTEGRITY_FAILED`, bei den letzten beiden `RULE_PACKAGE_SCOPE_MISMATCH` | Duldung allein für den Code der Integrität; Unterschrift bzw. Mandant ungeprüft | Unit |
| RP-3 | P1 mit nachgewiesenem `digest`, je: Ereignistyp nicht mehr deklariert; gegen die Typen nicht mehr typprüfbar | P2 aktiv, Aufträge allein von P2 für T1 und T2, die von P1 abgeschlossen, `RULE_ACTIVATION` läuft bis ohne Rest; kein Ereignis zu P1 | Duldung allein für Ladeabweisungen mit Stand; Typen des alten Stands ungeprüft; Abschluss allein bei vermerkter Abweisung | Unit |
| RP-4 | Gegenprobe: P1 heil; ebenso P1 heil mit Prozess ohne gebundenen Teilnehmer, P2 ohne Prozess | Auftrag allein für T1, ein Ereignis, offene Aufträge von P1 unverändert | Alle Regeln gelten immer als geändert; Abschluss auch bei heilem P1; der Vergleich verlangt den Teilnehmer für P1 | Unit |
| RP-5 | Lesen der Entgegennahme von P1 und der Schlüssel, je: `TransactionFailed` mit `CONFLICT` und `UNAVAILABLE`; `BlfException` mit `PERSISTENCE_UNAVAILABLE`; aus der Schlüsselquelle außerdem `BlfException` mit `RULE_SNAPSHOT_UNAVAILABLE`, `RejectedRulePackageLoad` eines anderen Stands und `IllegalStateException`, dazu das Lesen eines anderen, nicht ladbaren bzw. geänderten Stands | weiter nach der Tabelle oben; kein Ereignis mit `LOADED`; offene Aufträge unverändert | Je eine: jede `BlfException` wird geduldet; Duldung nach dem Code `RULE_SNAPSHOT_UNAVAILABLE`; Duldung nach dem Typ statt nach dem Vermerk; `TransactionFailed` wird geduldet; jede `RuntimeException` wird geduldet; `ContentNotLoadable` der Schlüsselquelle behält ihre Art | Unit |
| RP-6 | P1 nicht ladend; P2 selbst mit geändertem Inhalt, mit Zyklus, mit fehlender Unterschrift, mit einer Prozessdefinition von Q | Abweisung mit dem Code zu P2, P1 bleibt aktiv | Duldung umfasst P2; Definitionen von Q ungeprüft | Unit |
| RP-7 | P1 nicht ladend, sein Auftrag für T1 und der eines früheren Stands offen, daneben ein offener von Q; P2 einmal mit Regel an T1, einmal ohne Regel eines berechneten Attributs; danach `RULE_ACTIVATION` bis ohne Rest | Aufträge von P1 und früher `completed` ohne neue Aufgaben, der von Q unberührt; für P2 je Objekt von T1 eine Aufgabe mit der `sequence` von P2 | Kein Abschluss: der Lauf scheitert an P1; Abschluss auch bei Q; P1 wird ohne Regel in P2 nicht geladen | Unit |
| RP-8 | wie RP-1, P1 auch früherer Stand für `processAborts`, das ein heiler P0 belegt | P2 aktiv, zu P1 genau ein Ereignis | Ereignis je Lesung | Unit |
| RP-9 | P1 nicht ladend, danach scheitert die Aktivierung am Teilnehmer; der Teilnehmer liest selbst einen weiteren nicht ladenden Stand; und: erster Versuch endet mit Konflikt beim Anhängen | Abweisung mit ihrem Code, Ereignisse zu P1 und zur Abweisung, P1 aktiv; beim weiteren Stand je ein Ereignis zu P1 und zu ihm; beim Konflikt gelingt der zweite Versuch, je Ereignis genau eines | Ereignis geht mit der Transaktion verloren; vorgemerktes Ereignis entfällt beim weiteren Stand; Ereignis je Versuch | Unit |
| RP-10 | Aktiver Stand von Q nicht ladend: Inhalt geändert, Entgegennahme fehlt, andere `installationId`; P2 aktivieren | `RULE_PACKAGE_INTEGRITY_FAILED` bzw. `RULE_PACKAGE_SCOPE_MISMATCH`, ein Ereignis, das Q nennt; kein Stand geändert | Q wird übergangen, P2 aktiv; Code stets der der Integrität | Unit |
| RP-11 | Q nicht ladbar bzw. nicht typprüfbar bei nachgewiesenem `digest` | `RULE_SNAPSHOT_UNAVAILABLE`, ein Ereignis nach h) zu P2; kein Stand geändert | Code `RULE_PACKAGE_REJECTED` wie heute | Unit |
| RP-12 | Q nicht ladend; Q2 aktivieren, danach P2; und: P1 und Q nicht ladend, P2 und Q2 aktivieren | Q2 gelingt, P2 gelingt; beide abgewiesen, jede nennt das andere Paket | Q2 wird wegen Q abgewiesen; zwei nicht ladende lassen eines durch | Unit |
| RP-13 | `processAborts` in P2 nennt eine Definition, je: P1 (Inhalt geändert) und ein heiler P0 führten sie, in beiden Lesefolgen; allein ein unveränderter früherer Stand führte sie, dessen Typ bzw. Ereignistyp die Anwendung nicht mehr registriert bzw. deklariert | P2 aktiv, Abbruch festgehalten; im zweiten Fall ohne Ereignis zu einem früheren Stand, wenn P2 keine Regel eines berechneten Attributs führt | Lesen endet am ersten nicht ladenden Stand; frühere Stände werden gegen Typen bzw. Deklarationen geprüft | Unit |
| RP-14 | wie RP-13, je: allein P1 führte sie, sein Inhalt ist geändert, seine Entgegennahme fehlt bzw. sein Aufbau ist bei passendem `digest` nicht lesbar; zwei frühere Stände laden mit verschiedenen Codes nicht, in beiden Folgen; keiner führte sie, alle sind lesbar; P2 führt sie ohne Angabe, P3 nennt sie | `RULE_PACKAGE_INTEGRITY_FAILED` mit einem Ereignis zu P1, ebenso ohne Entgegennahme; `RULE_SNAPSHOT_UNAVAILABLE` mit Ereignis nach h); Code des zuerst gelesenen mit je einem Ereignis; `PROCESS_DEFINITION_INVALID`; P3 aktiv, Abbruch festgehalten | Unbelegte Angabe wird angenommen; Code stets `PROCESS_DEFINITION_INVALID`; fehlende Entgegennahme bleibt unvermerkt; Code des zuletzt gelesenen | Unit |
| RP-15 | `REG-E2E-021` | wie dort | Nicht ladender P1 wird nicht geduldet (RP-1); nicht ladendes Q wird übergangen (RP-10) | E2E |
| RP-16 | Lesen der Zustände, von Q und der früheren Stände samt ihren Schlüsseln, mit den Arten aus RP-5; unvollständige Seite; Satz eines früheren Stands mit fremdem Schlüssel oder zu hoher `sequence` | weiter nach der Tabelle; kein Ereignis mit `LOADED` | Fehler der Datenhaltung gilt als nicht ladender Stand bzw. als nicht belegend; Schlüssel bzw. `sequence` ungeprüft | Unit |
| RP-17 | P1 nicht ladend, sein Auftrag offen; `openActivations`, `updateActivation` und `insertActivation` werfen je `TransactionFailed` mit `CONFLICT` und `UNAVAILABLE` und `BlfException`; `updateActivation` liefert einmal `false`; und: P1 nicht ladend, der Zugang zu den Aufträgen ist nicht gebunden, P2 mit und ohne Regel eines berechneten Attributs; und: P1 heil, ein früherer Stand nicht ladend, `insertActivation` weist ab | weiter nach der Tabelle; bei `BlfException` aus Abschluss und Anlage und ohne Zugang genau ein Ereignis mit `LOADED` vor dem der Abweisung, Stände und Aufträge unverändert; nach `false` gelingt der zweite Versuch, Auftrag genau einmal abgeschlossen; ohne Zugang `PORT_NOT_CONFIGURED`, P1 aktiv | `false` wird übergangen; Fehler beim Abschluss wird geduldet; fehlender Zugang wird übergangen; das vorgemerkte Ereignis entfällt | Unit |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-041` f) (4): wann ein Stand nicht lädt | RP-1 bis RP-3; Datenhaltung: RP-5, RP-16, RP-17 |
| f) (4): hält die Aktivierung nicht auf; der spätere wird vollständig geprüft | RP-1, RP-6 |
| f) (4) und [LH-FA-03.a](../../../../spec/specification.md#lh-fa-03a--recalculation) Nr. 4: alle Regeln gelten als geändert | RP-1, RP-4 |
| f) (4) und Nr. 4: offene Aufträge schließen ab; wann geladen wird | RP-7, RP-4, RP-17 |
| f) (4): Grenze beim früheren Stand mit offenem Auftrag | Ausnahme: nicht gebaut, Anwenderdoku Schritt 4 |
| f) (5): Abweisung, Code, Ereignis, Grenze | RP-10 bis RP-12; Abhilfe des Betreibers: Anwenderdoku Schritt 2 |
| i): Ereignis in der Transaktion, je Stand einmal, Folge; bei späterer Abweisung | RP-1, RP-8, RP-9 |
| `SPEC-005` Nr. 4: Lesen allein auf den Aufbau; wer nichts belegt; Code; zwei Schritte | RP-13, RP-14 |
| Nr. 4: Fehler der Datenhaltung | RP-16 |
| Nr. 4: fehlende Entgegennahme zuerst wiederherstellen | Bestand für die ungeklärte Zuordnung (a)); Anwenderdoku |
| `SPEC-461` Nr. 2 a), `SPEC-463` Nr. 5, `SPEC-044`: Verweise | RP-3, RP-10, RP-11 |
| `SPEC-466`, `REG-E2E-021` | RP-15 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat Planung und Bau am 2027-01-01 erlaubt.

**Start** (`next` → `in-progress`), alle Bedingungen:

- Spezifikation und Plan sind unabhängig gelesen; offene Befunde sind eingearbeitet.
- Kein Slice in `in-progress/` nennt in §3 `RulePackageCatalog.kt`. Erfüllt am 2027-01-01.

**Neben [slice-642](../done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md)** kann der Bau beginnen.
642 ändert `blf-engine`, `blf-process` und `ProcessReadCauses.kt`, dieser Slice keine davon. Gemeinsam sind
`Basiskomposition.kt` und `BlfModelComposition.kt`, `soll.tsv`, `docs/developer/spec-abdeckung.md`,
`harness/README.md`, `harness/sensors/`, `spec/specification.md` und `stempel/`: Wer später integriert, übernimmt `main`
und erzeugt Soll, Matrix und Stempel neu. Die Änderung an
`docs/user/auftraege-und-warteschlangen.md` setzt auf dem Text von 642 auf und folgt ihm deshalb; vor der Closure
dieses Slice liegt 642 in `done/`.

**Bindung nach außen:** [slice-626](../open/slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md)
ändert dieselben Stellen des Katalogs und läuft nicht daneben.

**Rückführungen:**

- `in-progress` → `next`: Der Abschluss offener Aufträge verlangt eine neue Operation an einem Port.
- `in-progress` → `open`: Zwei der genannten Spec-Stellen verlangen für denselben Fall Verschiedenes; der Architect
  entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist grün, Review und Verifikation liegen vor, und die Closure-Notiz nennt
den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Wer den ersetzenden Stand aktiviert oder unterschreibt, ist danach Urheber auch der Werte, deren Regel gleich blieb;
  bei vielen Objekten entsteht je Objekt eine Aufgabe. — **Ausgang:** eingetreten wie festgelegt: RP-1 und RP-7 zeigen
  es, und `docs/user/regelpakete.md` nennt die Neuberechnung aller Attribute. Träger ist
  [slice-626](../open/slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md), der die geänderten Attribute je
  Auftrag speichert und für diesen Fall alle nennt (dort A7).
- Der Nachweis der Prozessübergänge (`make process-proof-check`) lässt den Abschluss der Aufträge im Katalog nicht zu,
  weil `RegularPublication` allein neue Aufträge führt. — **Ausgang:** entfallen: Der Nachweis ist grün, `soll.tsv` ist
  neu abgeleitet, `AuthorityRules.java` unverändert.
- Ein offener Auftrag eines schon früher abgelösten Stands, der nicht lädt, bleibt offen, solange der aktive Stand des
  Pakets lädt (Grenze in `SPEC-041` f) (4)). Ein solcher Bestand ist nicht beobachtet. — **Ausgang:**
  weiter offen, `BEO-ALL/auftrag-eines-frueheren-nicht-ladenden-stands-bleibt-offen`; die Abhilfe nennt
  `docs/user/regelpakete.md` unter „Grenzen“.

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

**2027-01-01** · Alle drei Liefer-Punkte sind gebaut und belegt, auch im E2E. Das
[Review](../../../reviews/2027-01-01-slice-829-review.md) nennt zwei MEDIUM (F-1, F-2), drei LOW und ein INFO. F-1 bis
F-5 sind behoben, F-6 ist in §3 geklärt; die Nachschau hat nichts Blockierendes. Die
[Verifikation](../../../reviews/2027-01-01-slice-829-verifikation.md) ist bestanden; den E2E, den sie offen ließ, belegt
die Tabelle unten. V-1, V-3 und V-4 sind nachgetragen. Vor dem Bau las ein
[Planreview](../../../reviews/2027-01-01-slice-829-plan-review.md) den Plan.

### Geliefert

- Lädt der aktive Stand eines Regelpakets nicht, ersetzt ihn ein späterer, vollständig geprüfter Stand desselben Pakets.
  Alle berechneten Attribute des neuen Stands werden neu berechnet, offene Aufträge früherer Stände des Pakets enden.
- Geduldet wird nach der Herkunft der Abweisung, nie nach ihrem Code. Ein Fehler der Datenhaltung oder der
  Schlüsselquelle löst keinen Stand ab.
- Das Ereignis zum nicht ladenden Stand entsteht je Stand einmal, auch wenn die Aktivierung danach abgewiesen wird.
- Lädt ein anderes Paket nicht, ist die Aktivierung mit dem Code zu dessen Stand abgewiesen. Ein Prozessabbruch gelingt,
  wenn ein lesbarer früherer Stand ihn belegt.

### E2E-Läufe an der Closure

Ausgelöst nach `SPEC-542` Anm. 10 Nr. 7 durch Dateien unter `referenzanwendung/`. Der Stand `1ce453386` enthält `main`
bis `55c02e04c`.

| Target | Commit | Zeit | Exit | Fälle | Wartezeit | Laufzeit |
|---|---|---|---|---|---|---|
| `make e2e-embedded` | `1ce453386` | 2027-01-01, 14:09 bis 15:21 | 0 | 518 | 0,003 s | 4282 s |
| `make keycloak-e2e-embedded` | `1ce453386` | 2027-01-01, 15:21 bis 15:27 | 0 | 15 | keine | 381 s |

- **Betriebsart:** `make e2e-embedded` lief seriell in einer Gruppe über den Runner (`auto --closure`), weil auf dem
  Rechner kein Freigabelauf für zwei Gruppen vorlag. Build höchstens 300 % CPU und 3 GiB, PostgreSQL 200 % und 1 GiB.
  `make keycloak-e2e-embedded` lief mit höchstens 300 % CPU und 6 GiB.
- **Rechner:** 20 CPU-Kerne, 31 GiB RAM, davon beim Start 17 GiB verfügbar.
- **Zeitgleich:** andere `make`-Läufe auf dem Rechner, darunter Gates und Integrationstests; kein zweites E2E-Target.
- **RP-15:** Der Fall von `RegelpaketAbloesungDurchstichTest` und die sieben von `RuleActivationPostgresTest` sind grün.
- **Mutationen zu RP-15:** über den Runner in einem Klon von `1ce453386`, allein mit dieser Testklasse. Ohne Mutation
  Exit 0. Wird der nicht ladende Stand nicht geduldet (RP-1), ist der Fall rot an der Aktivierung des neuen Stands von
  A. Wird der nicht ladende Stand des anderen Pakets übergangen (RP-10), ist er rot, weil B nicht abgewiesen wird.

Seit `1ce453386` ändern sich allein Stempel und Markdown-Dateien. Sie fallen unter die Ausnahme nach `SPEC-542`
Anm. 10 Nr. 6.

### Weitere Belege

- **Gates:** `make gates` Exit 0 auf `40e6249c0`. Danach ändern sich Dokumentation, Spezifikation und Pläne; auf dem
  letzten Stand des Zweigs läuft es vor dem Übergang nach `main` noch einmal.
- **Verträge und Integration:** `make contract-test` Exit 0 auf `1ce453386`. `make integration-test` dort mit fünf
  Einheiten `PASS`, davon drei gefahren und zwei übernommen; `make stempel-check` Exit 0 auf `40e6249c0`.
- **Mutationen:** Jede Zelle hat ihre roten Mutationen (§3), RP-15 oben. Von den übrigen 60 Mutationen bleibt allein M13
  grün; sie ist gleichwertig, M13b an derselben Stelle ist rot. Die Verifikation fuhr zwölf eigene; grün blieb allein A7
  (V-1), und A7 ist mit dem Fall aus `9b6a61156` rot.

### Verlauf und Lerneintrag

- **Was hat funktioniert:** Die Tabelle der Ausnahmen je Aufrufstelle stand vor dem Bau. Sie trennt den nicht ladenden
  Stand vom Ausfall der Datenhaltung und gab jeder Zelle ihre Mutation.
- **Was ging anders als geplant:**
  - Wies die Anlage oder der Abschluss eines Auftrags die Ablösung ab, fehlte das Ereignis zum nicht ladenden Stand
    (F-1). Der Plan hatte „ohne Ereignis“ festgelegt, gegen `SPEC-041` i); Plan und Code sind berichtigt.
  - Vier tragende Stellen hatten zunächst keinen Fall (F-2 bis F-4, V-1).
  - Der zusätzliche Lauf von `make e2e-embedded` liegt nach Review und Nachschau, nicht davor (V-2). Der Lauf in der
    Tabelle oben erfüllt den Punkt der Sache nach.
  - Der erste Lauf von `make integration-test` endete an der Einheit des Keycloak-Connectors mit `ERROR`, vor dem ersten
    Fall: Das gepinnte Image fehlte auf dem Rechner (V-5). Nach dem Holen ist der Lauf mit gleichem Eingang `PASS`.
- **Lerneintrag, neuer Sensor:** `RegelpaketAbloesungTest`, `RegelpaketAbloesungAusnahmenTest` und
  `RegelpaketAbloesungAbbruchTest` halten in `make test` die Ablösung, die Ausnahmen je Aufrufstelle und die Belege
  eines Abbruchs;
  liegt in: `harness/sensors/test.md` `§Testbindung der Katalognachweise` · seit slice-829
- **Gelernt:**
  - Merkt ein Vorgang ein Ereignis vor, prüft ein Fall je späterem Ausgang, ob es ankommt, auch bei einem Fehler nach
    bestandener Prüfung.
  - Ein Vergleich von Aufträgen mit `containsAll` übersieht zurückgebliebene. Wer Abschluss prüft, vergleicht die genaue
    Menge.

**Beobachtungs-Register:** neu sind `BEO-ALL/auftrag-eines-frueheren-nicht-ladenden-stands-bleibt-offen` (drittes Risiko
aus §6), `BEO-ALL/zusaetzlicher-e2e-lauf-nach-dem-review` (V-2) und `BEO-ALL/gepinntes-image-fehlt-vor-dem-lauf` (V-5).
Wieder aufgetreten, je mit Beleg, und schon verkörpert:

- `BEO-ALL/tragende-stelle-ohne-fall` (F-2 bis F-4, V-1)
- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung` (F-1)
- `BEO-ALL/doku-nennt-festlegung-der-spezifikation-nicht` (F-5)
- `BEO-ALL/plan-tabelle-neben-dem-code` (V-3)

**Folge-Slices:** [slice-834](../open/slice-834-freigabenachweis-im-audit-jedes-regelpakets-fuehren.md) trägt den
Freigabenachweis im Audit (V-4) und mit FN-11 das Ereignis zu einer `BlfException` nach bestandener Prüfung, wenn alle
Stände laden (N-1 der Nachschau). Danach folgt
[slice-626](../open/slice-626-attribute-und-stand-am-aktivierungsauftrag-fuehren.md).
[slice-831](../open/slice-831-beziehungen-trotz-beschaedigtem-regelpaket-entfernen.md) wartet außerdem auf slice-705,
die Annahme seiner ADR und die Freigabe des Baus,
[slice-836](../open/slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md) auf die Vorgänger in seinem §4.

**Paarungen:** Der Zielort trägt `seit slice-829`, jede Kennung des Registers hat ihren Beleg, und die genannten
Folge-Slices liegen in `open/`. Das Kästchen in §2 setzt die Closure der Welle.

**Übernahme:** ohne Rebase und ohne Squash, damit die genannten Commits auf `main` liegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-catalog`, die Kompositionen und Tests darin.

**Vorgelagert — offene Beobachtungen sichten:** Der Übergang nach `next/` sichtet das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
