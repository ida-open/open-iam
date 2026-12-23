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

**Berührte Spec-Stellen:** SPEC-235 · SPEC-236 · SPEC-237 · SPEC-240 · SPEC-241 · SPEC-253 · SPEC-386 · SPEC-388 ·
SPEC-401 · SPEC-440 · SPEC-443 — gelesen, nicht geändert.

**Verantwortlich:** Codex (Implementer), Zweig slice-317.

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
- Der Weg der Objektbefehle eines Prozesses (`CREATE_OBJECT`, `UPDATE_OBJECT`) gehört dazu, übernommen aus
  [slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) §1; Fall und Nutzerdoku nennt der
  zweite Liefer-Punkt.
- Kein `getForUpdate` am Port, an den Adaptern und im Vertrag (`VLT-CT-07`): Das liefert
  [slice-638](../in-progress/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) als Vorleistung. Hier
  ruft der Schreiber es auf.
- Keine Formtabelle je Wert: Dieser Slice bildet die Gleichheitsformen und übergibt sie in `equalityForms`; ablegen
  und entfernen baut [slice-630](../open/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md), lesen
  [slice-631](../open/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md), den Bestand übernimmt
  [slice-632](../open/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md).
- Keine Wiederholung ohne gezählten Versuch: Dieser Slice liefert `PSEUDONYMIZATION_UNAVAILABLE` aus `prepare` und
  `apply` und greift nicht auf O zurück. Dass der Prozesskern den Durchlauf nicht zählt, baut
  [slice-633](../open/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md) danach.
- Kein Vergleich in Regeln und keine Validierung am Schreibweg —
  [slice-615](../open/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) und
  [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Objektport:** Anlage und Änderung über den Objektport schreiben neue Werte pseudonymisierter Attribute, in der
      Reihenfolge nach `SPEC-440` Nr. 5: Schema am Klartext, Formbildung, Eindeutigkeit, eigene Vorteile mit
      `afterEqualityForms`, Schreiben. Ein Konflikt an Siegelzeile oder Suchschlüssel wiederholt die Mutation genau
      einmal. (Zellen O1 bis O18)
- [ ] **Prozessbefehl:** `CREATE_OBJECT` und `UPDATE_OBJECT` schreiben solche Werte über denselben Writer. `prepare`
      prüft mit der vorgesehenen Form und schreibt nichts, `apply` schreibt genau diese. Der Satz in
      [`docs/user/regelpakete.md`](../../../user/regelpakete.md#nachschlagen-befehle-eines-prozesses) „Einen neuen Wert
      eines pseudonymisierten Attributs, auch beim Anlegen, schreibt ein Befehl noch nicht“ fällt im selben Commit.
      (Zellen P1 bis P12)
- [ ] **Lebensdauer und PostgreSQL:** Jede gespeicherte Version mit einem Token zählt genau eine Referenz; Ersetzen,
      Entfernen, Löschen, Wiederholung mit `commandId` und Rollback hinterlassen in PostgreSQL den geschuldeten Stand
      von Objekt, Historie, Formen, Tresor, Audit und Outbox. `PSEUDO-E2E-011` läuft mit dem produktiven Writer, ohne
      den Teil mit der Relation. (Zellen L1 bis L7)

**Herkunft übernommener Pflichten:** die einmalige Wiederholung aus
[slice-409](../done/wave-011-testabdeckung/slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md) (O14);
`SEC-530` (b) aus
[slice-556](../done/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md) (O11); der Weg
des Prozessbefehls, der umzustellende Fall „ein pseudonymisiertes Attribut ist nie NO_EFFECT“ in
`ObjectProcessObjectCommandsTest` und der Fall der Standwahl aus
[slice-528](../done/slice-528-objektbefehle-eines-prozesses-anbinden.md) (P1, P3 bis P7, P12).

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot; die Satztabelle
      in §3 stimmt mit dem gebauten Stand überein.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Die Positionen [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Happy und
      [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Negative tragen
      je mindestens einen bestandenen Fall, dessen `@spec`-Tag sie mit Kennung und Kriterium nennt und der ihren
      Wortlaut prüft; die mit `make spec-abdeckung` erzeugte
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [ ] `make gates` grün.
- [ ] Der Diff ändert die Verdrahtung der Komposition (`Basiskomposition.kt`): Der Implementer fährt `make e2e-embedded`
      einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht (Vorgabe des Operators vom 2026-12-22).
      Die E2E-Läufe an der Closure bleiben geschuldet.
- [ ] Die Closure fährt nach `SPEC-542` Anm. 10 Nr. 7 alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt
      je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-security`: `PseudonymWriteForms.kt`, `PseudonymEqualityForms.kt` | update | Prüfen und Schreiben getrennt (`propose`, `record`); Wiederverwendung über `getForUpdate`; gebaut sind Formbildung, Siegelung und Verweiszählung in einem Schritt |
| `blf-engine`: `EngineObjectWriter.kt` | update | Formbildung nach der Schemaprüfung, Eindeutigkeit vor den Rechten, `equalityForms` an `insert` und `update`; ein eigener Vertrag der Engine für die Formbildung, weil sie `blf-security` nicht kennt (wie `PseudonymValueEquality`) |
| `blf-engine`: `ObjectComponent.kt`, `ObjectTransactions.kt` | update | Abweisung neuer Werte in `digestForWrite` entfällt, `afterEqualityForms`; genau eine Wiederholung bei Konflikt an Siegelzeile oder Suchschlüssel |
| `blf-engine`: `ObjectProcessObjectCommands.kt` | update | `prepare` bildet die Form vor `plan` und `checkRights`, `Prepared` trägt sie, `write` schreibt sie; `execute` bleibt `apply` nach `prepare` (Aufteilung aus slice-566) |
| `blf-process`: `ProcessKernel.kt` | update | `Conflicts` wiederholt heute jeden `CONFLICT` bis zur Höchstzahl; für den Konflikt der Pseudonymisierung gilt genau eine Wiederholung des ganzen Schritts |
| `tools/repo/process-proof/soll.tsv` | update, nur wenn `ProcessKernel.kt` oder `ProcessCommandStep.kt` sich ändert | Sollmenge der Prozessübergänge je JDK; das Review prüft jede neue Zeile. `ObjectProcessObjectCommands` und `EngineObjectWriter` stehen dort nicht |
| `blf-engine`: `MutationReadView.kt`, `ObjectMutationRights.kt`, `ObjectDeletionCleanup.kt` | gelesen, keine Änderung erwartet | Überlagerung mit `afterEqualityForms`, Vergleich und Freigabe sind gebaut |
| `referenzanwendung`: `Basiskomposition.kt` | update | `PseudonymWriteForms` am Objektport und am Prozessbefehl; die geteilten Schlüssel- und Tresorträger bleiben |
| `PseudonymWriteFormsTest.kt`, `PseudonymEqualityFormsTest.kt`, `EngineObjectWriterTest.kt`, `ObjectMutationCommandRightsTest.kt`, `ObjectProcessObjectCommandsTest.kt`, `ProcessKernelTest.kt` | update | Unit-Fälle der Matrix |
| `blf-testing`: `ObjectCommandScenarios.kt`, `ObjectPortKernelFixture.kt`, `ObjectPortKernelContractTest.kt` | update | `OCP-SC-17` bis `OCP-SC-26` laufen heute allein gegen den Speicher-Double; danach auch gegen den Kern |
| `PostgresRegisteredObjectStoreTest.kt`, `PersistenzVertragsfaelleTest.kt` | update | Formen und Eindeutigkeit am PostgreSQL-Speicher; gemeinsame Dateien mit slice-630 |
| `RegistryObjectPortDurchstichTest.kt`, `ObjectDeletionCleanupDurchstichTest.kt`, `SourcePseudonymEqualityDurchstichTest.kt`, `PostgresPseudonymVaultDurchstichTest.kt`, `ProzessStandwahlPostgresTest.kt`, neuer Durchstich zu geschützten Werten | update / neu | Zellen mit E2E; der Bestandsvergleich geführter Werte bleibt |
| `docs/user/regelpakete.md`, `docs/user/pseudonymisierung.md` | update | Befehle schreiben neue Werte; Verhalten bei Ausfall |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/`, `stempel/` | update | Matrix neu erzeugt, nach dem letzten Merge von `main` in den Zweig; Beschreibung der neuen Fälle; Stempel aus den Läufen |

**Hängt am noch nicht angenommenen Wortlaut:** Die mit † gekennzeichneten Zellen und Sätze folgen dem Entwurf auf dem
Zweig spec-vermerk (Commit `689645f00`: `SPEC-401` Nr. 3 b), `SPEC-236` Nr. 1 mit `propose` und `record`, `SPEC-237`
Nr. 4, `PSEUDO-E2E-024`). Er ist im Review und liegt nicht auf `main`. Ändert er sich, gleicht der Planner die
†-Zellen vor ihrem Bau ab. Alles Übrige beruht auf der geltenden Spezifikation.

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
| O5 | Eintrag zwischen `find` und `getForUpdate` verschwunden; Suchbezug entfallen; Zahl oder Siegelung geändert | `CONFLICT` ohne Wirkung und neuer Aufruf; ebenso; Wirkung auf dem gebundenen Stand | U, E | Schreiben auf dem zuvor gefundenen Stand |
| O6 | gleicher Klartext in NFC und NFD; Text in der Gestalt einer Form | gleiche Form; Pseudonym dieses Texts | U | Vergleich der Zeichenfolge; Text wird als Form übernommen |
| O7 | leerer Wert und Länge über der Grenze; falsche Version; fehlendes Recht; verwalteter Typ | jeweiliger Fehler, kein Aufruf von Schlüsselverwaltung und Tresor; die Meldung nennt den Pfad, nicht den Wert | U | Formbildung vor der Schemaprüfung |
| O8 | zwei D und zwei T in einer Änderung | Tresor aufsteigend nach `attributeId`, Siegelzeile vor dem Tresor und einmal geteilt | U | Reihenfolge der Eingabe; Tresor vor der Siegelzeile |
| O9 | Eindeutigkeit: D gegen Bestand unter gleichem und unter anderem Schlüssel; T gleiches Token; gewöhnlicher Wert; eigenes Objekt; anderer Mandant; fehlender Wert | `UNIQUENESS_VIOLATED` mit Attributpfad vor Rechten und Schreiben, dreimal; angenommen, dreimal | U, E | Prüfung allein gegen die aktive Form; eigenes Objekt zählt mit; Prüfung allein durch die Datenbank |
| O10 | zwei gleichzeitige Anlagen mit demselben eindeutigen Klartext, je nach Schlüsselstand der Instanz | genau eine gelingt, die andere `UNIQUENESS_VIOLATED` aus dem Index | I | Index prüft allein die Form im Objektzustand |
| O11 | `SEC-530` (b): D auf den Klartext, mit dem `eq` die eigene Identität begünstigt, gespeicherte Formen unter anderem Schlüssel; zu Gunsten einer anderen Person; dieselben zwei Fälle mit T | `OWN_ADVANTAGE_REJECTED`; gelingt; ebenso | U, E | `afterEqualityForms` bleibt leer; Prüfung vor der Formbildung |
| O12 | `afterEqualityForms` bei gesetztem D, entferntem D, nicht genanntem D und T | genannt, aufsteigend nach `keyId`; die drei anderen fehlen | U | entferntes oder rückführbares Attribut wird genannt |
| O13 | gesetzter Wert und `commandId`: Wiederholung, auch nach Schlüsselwechsel; anderer Klartext | erstes Ergebnis ohne neue Form, Referenz und Version; `COMMAND_ID_CONFLICT` | U, K, E | Wiederholung bildet erneut; Inhalt ohne den MAC des Werts |
| O14 | Konflikt an der Siegelzeile und am Suchschlüssel: einmal, zweimal; ein anderer `CONFLICT` | gelingt mit dem Eintrag des anderen; `PSEUDONYMIZATION_UNAVAILABLE` nach genau zwei Durchläufen; bisherige Höchstzahl mit `PERSISTENCE_UNAVAILABLE` | U, K, E | keine oder beliebig viele Wiederholungen; jeder Konflikt wird so umgedeutet |
| O15 | Ausfall je von `activeKeyId`, `keys`, `mac`, `seal`, Tresor und bei fehlendem Tresor; kein aktiver Schlüssel; als gebraucht erfasster Schlüssel fehlt; Siegelungsgrenze | `PSEUDONYMIZATION_UNAVAILABLE`, kein Objekt, kein Eintrag, kein Ereignis; nach der Behebung gelingt dieselbe Mutation | U, K, E | Klartext wird gespeichert; verkürzte Menge von Formen |
| O16 | `TransactionFailed` aus einem Aufruf des Tresors, je Art | folgt den Regeln der Datenhaltung, nicht `PSEUDONYMIZATION_UNAVAILABLE` | U | jede Ausnahme wird umgedeutet |
| O17 | T allein fortgeführt oder entfernt, Schlüssel nicht nutzbar | gelingt ohne Schlüsselzugriff | U | aktiver Schlüssel wird stets verlangt |
| O18 | Klartext und Formen als Kennzeichen in Audit, Ereignis, Log und Fehlerantwort, auch bei abgelehnter und gescheiterter Mutation | an keiner Stelle; der Tresor trägt nur Chiffrat | U, E | Fehlermeldung mit Wert; Ereignis mit Form |

*Prozessbefehl*

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| P1 | `CREATE_OBJECT` und `UPDATE_OBJECT`, je mit D und T und neuem Wert; gespeicherter Wert erneut | wirkt; neue Version, nie `NO_EFFECT` | U, E | Abweisung wie heute; gleicher Wert ohne Version |
| P2 † | `prepare` allein, je D, T mit und ohne Eintrag, ohne Siegelzeile | kein Eintrag, keine Zeile, keine Referenz, keine Form; `apply` schreibt sie | U | `prepare` ruft die schreibende Formbildung |
| P3 † | `PSEUDO-E2E-024` (a): N setzt den Klartext, den die Identität von U trägt, O einen anderen | `OWN_ADVANTAGE_REJECTED` für N, es wirkt O | U, E | `prepare` prüft stets mit einem neuen Token |
| P4 † | `PSEUDO-E2E-024` (b): N setzt einen Klartext ohne Eintrag, ohne Vorteil für U | gespeicherte Form bytegleich mit der in `after` geprüften, ein Eintrag mit Zahl 1 | U, E | `apply` bildet die Form neu |
| P5 † | `PSEUDO-E2E-024` (c): kein Eintrag, keine Siegelzeile; N setzt X und ein gewöhnliches Attribut zu Gunsten von U, O ein unbeteiligtes | es wirkt O; danach weder Eintrag noch Siegelzeile | U, E | `prepare` legt Eintrag oder Zeile an |
| P6 † | `PSEUDO-E2E-024` (d): N setzt statt X das Attribut Y (T), das **kein Modell liest**; Klartext ohne Eintrag; eine Validierung verlangt **`ne`** zwischen Y des Objekts und Y eines verbundenen Objekts V; zwischen `prepare` und `apply` schreibt eine zweite Transaktion denselben Klartext in Y von V fest | kein Teilzustand des ersten Durchlaufs; der Schritt läuft genau einmal neu, mit der Form des fremden Eintrags; die Validierung weist ab, Y bleibt, Zahl bleibt 1 | U mit gestellter Validierung am `MutationGuard`; E erst mit echter Validierung, siehe Satztabelle | `apply` übernimmt das fremde Token ohne neue Prüfung |
| P7 † | `PSEUDO-E2E-024` (e): wie P4, kein nutzbarer Siegelschlüssel, danach wieder | `PSEUDONYMIZATION_UNAVAILABLE` aus `prepare`, kein Rückgriff auf O, kein Teilzustand; nach der Behebung wirkt N einmal | U; ungezählter Versuch siehe Satztabelle | ein Ausfall löst den Rückgriff auf O aus |
| P8 † | Schlüssel oder Tresor fallen erst in `apply` aus | wie P7, kein Rückgriff | U | Rückgriff nach begonnener Wirkung |
| P9 † | Konflikt in `apply` an Siegelzeile, Suchschlüssel, Token; nach dem ersten Durchlauf ändert eine fremde Transaktion die Wahl; zweiter Konflikt | der ganze Schritt samt Wahl läuft genau einmal neu und wählt neu; danach `PSEUDONYMIZATION_UNAVAILABLE` | U | allein `apply` wird wiederholt; Wiederholung bis zur allgemeinen Höchstzahl |
| P10 † | vorbereitete Form in einer anderen Transaktion oder an einem fremden Writer benutzt; Textausgabe des Vorbereiteten | abgewiesen ohne Wirkung; ohne Klartext | U | vorbereiteter Befehl ist übertragbar |
| P11 | Befehl aus einer Activity (`execute`) mit neuem Wert, je D und T | wirkt wie P1 mit denselben Prüfungen | U | `execute` umgeht die Vorbereitung |
| P12 † | `PSEUDO-E2E-024` (g): wie P3 mit D; die Identität von U trägt ihren Wert allein mit einer Form unter S1, danach ist S2 aktiv und S1 lesbar; zweiter Lauf mit einem Klartext, den keine Identität trägt | `OWN_ADVANTAGE_REJECTED` für N, es wirkt O; im zweiten Lauf wirkt N, und die gespeicherten Gleichheitsformen sind die der Prüfung | U, E | `propose` nennt allein die Form des aktiven Schlüssels; `propose` nennt keine Gleichheitsformen |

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

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-235` Nr. 3: gespeicherte Form, Eingabe stets Klartext, beschädigte Form | O1, O3, O6; beschädigt: vorhandene Fälle in `EngineObjectWriterTest` |
| `SPEC-235` Nr. 4: Reihenfolge, gemeinsamer Commit, fail-closed | O7, O9, O11, L3; O15 |
| `SPEC-235` Nr. 4: synchrone Regeln auf dem Zustand mit den Pseudonymen | Ausnahme: [slice-302](../in-progress/slice-302-validierungsregeln-am-objektpfad-anbinden.md) |
| `SPEC-235` Nr. 4 letzter Absatz: `afterEqualityForms`; ein Schreibweg, der nicht pseudonymisieren kann, weist ab | O11, O12, P3; Writer ohne gebundene Formbildung in O15 |
| `SPEC-235` Nr. 5: Klartext nur im Speicher des Aufrufs; Ereignisse und Ausgaben ohne Wert und Form | O18, P10 |
| `SPEC-235` Nr. 7 a) bis c): ersetzen, entfernen, unverändert lassen, neue Schlüssel nur mit Klartext | O2 |
| `SPEC-235` Nr. 7 e): Formen je Wert | Ausnahme: [slice-630](../open/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md); hier übergeben (O1) |
| `SPEC-236` Nr. 1 (geltend): Formbildung in der `UnitOfWork` des Aufrufers, Gleichheitsformen aus demselben Schlüsselbestand | O1, L3 |
| † `SPEC-236` Nr. 1: `propose` schreibt nichts und nennt die vorgesehene Form; fehlende Zeile legt erst `record` an | P2, P5 |
| † `SPEC-236` Nr. 1: `record` liefert stets die vorgesehene Form; Treffer auf Vorhandenes rollt zurück und wiederholt | P4, P6, P9 |
| † `SPEC-236` Nr. 1: gilt allein in seiner Transaktion, keine Ausgabe des Klartexts | P10 |
| `SPEC-236` Nr. 2: Zahl der Versionen, Reihenfolge der Attribute | L1, O8 |
| `SPEC-236` Nr. 5: fehlende Verfügbarkeit; a) bis c) benötigte Schlüssel | O15; O1, O4, O17 |
| `SPEC-236` Nr. 7 a), b), c) | O8, O15; O14; O4, O5 |
| `SPEC-236` Nr. 8 vor a): `TransactionFailed` ist kein Ausfall | O16 |
| `SPEC-236` Nr. 8 j) Satz 5 bis 9: binden nach der Siegelzeile, gebundener Stand, `CONFLICT`, engere Wiederholung, gemeinsamer Commit | O5, O8, O14, L3, L5 |
| `SPEC-237` Nr. 1 und 3: Normalisierung, Form | O6, O1 |
| `SPEC-237` Nr. 4: Wiederverwendung, Anlage mit allen Suchschlüsseln, eine Wiederholung | O3, O14, L4; Kollision des Tokens am Objektport: Fall in `PseudonymWriteFormsTest` |
| `SPEC-240` Nr. 1: Freigabe je Version, Reihenfolge, Formen | L2 |
| `SPEC-253` Nr. 6: Prüfung nach der Pseudonymisierung, Index, fehlender Wert | O9, O10 |
| `SPEC-388` Nr. 1 b): Inhalt von `afterEqualityForms` | O12 |
| `SPEC-401` Nr. 1 e) (2): pseudonymisiertes Attribut zulässig, nie `NO_EFFECT` | P1 |
| `SPEC-401` Nr. 3 b) (geltend): Vorbereitung prüft unter den Sperren und schreibt nichts; `execute` außerhalb der Standwahl | P2 bis P5; P11 |
| † `SPEC-401` Nr. 3 b): `propose` vor den Prüfungen, `record` in `apply`; Ausfall ohne Rückgriff; Wiederholung umfasst den ganzen Schritt samt Wahl | P3 bis P9 |
| `SPEC-401` Nr. 3 e) (3): Ausfall ist kein Versuch | Ausnahme: [slice-633](../open/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md); Code ohne Rückgriff in P7, P8 |
| `SPEC-401` Nr. 4 d): Rückgriff auf O allein bei `OWN_ADVANTAGE_REJECTED`; verworfener Versuch schreibt nichts | P3, P5, P7 |
| † `SPEC-401` Nr. 4 a) (2): Auswertung auf der Ereignisgrundlage legt keine Form an | Ausnahme: [slice-641](../open/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) |
| † `PSEUDO-E2E-024` (f): Wert auf der Ereignisgrundlage ohne Tresoreintrag | Ausnahme: braucht den Vergleich im Schritt (slice-635) und die Ereignisgrundlage; vorgeschlagener Träger ist derselbe Slice, dort noch nicht eingetragen |
| † `PSEUDO-E2E-024` (a) bis (c), (g) | P3 bis P5, P12 mit E |
| † `PSEUDO-E2E-024` (d) | P6 mit U; E braucht `REJECT` am Schreibweg des Prozesses mit `ne` über eine Relation (slice-615, slice-302). Vorgeschlagener Träger: [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md), dort noch nicht eingetragen |
| † `PSEUDO-E2E-024` (e) | P7 mit U; mehr als `MAX_RECALC_ATTEMPTS` Durchläufe ohne gezählten Versuch braucht slice-633. Vorgeschlagener Träger für E: [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md), dort noch nicht eingetragen |
| `SPEC-440` Nr. 2 d) und Nr. 5 c), g) bis m) | O2, O13; O7, O9, O11, L3 |
| `SPEC-443` Nr. 3 und 4: MAC nach Berechtigung, Version und Schema; Wiederholung | O7, O13 |
| `PSEUDO-E2E-001`, `-002`: gleiche und verschiedene Klartexte | O1, O3 mit E |
| `PSEUDO-E2E-011` | O15 mit E; Relation unter einer Validierung: [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| `SEC-23` (a) und (d) am Schreibweg; `SEC-530` (b) | O18; O11 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 1 (`VLT-CT-07`, `VLT-CT-01` bis `-06`; `make contract-test`, `make integration-test-blf-persistence-postgresql`) | Vorleistung: [slice-638](../in-progress/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md); hier bleiben sie grün |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 2 (gültige Objektversion, vollständige Suchschlüssel, Referenzen je Version, gemeinsamer Commit und Rollback, Wiedererfassung, Wiederholung; `make test`, `make integration-test`) | O3 bis O5, O13, O14, L1, L3 bis L5 in U und E; in I am PostgreSQL-Speicher O2 und O10 |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Zeile 2, erhaltener Objektzustand und Gruppenfortschritt im Lauf | Ausnahme: [slice-280](../open/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Fitness Function, Zeile 3 (Signaturen, Matrix, Gates) | `make gates`, `make spec-abdeckung` |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Fitness Function: `PERS-CT` je Persistenzadapter | `make contract-test`; O2 und O10 ergänzen den PostgreSQL-Speicher |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Fitness Function: `E2E-031` bis `E2E-034` | `make e2e-embedded`; O13 (anderer Inhalt allein im pseudonymisierten Wert) und L3 ergänzen `E2E-034` und `E2E-032`. `make e2e-distributed` gibt es noch nicht |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Fitness Function: beide Zeilen zum Architekturtest | `make architecture-check`; die Engine importiert `blf-security` nicht |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) Fitness Function: Szenarien des Driving Ports der IAM-Module | Ausnahme: Der Slice ändert diesen Port nicht |
| DoD Objektport / Prozessbefehl / Lebensdauer und PostgreSQL | O1 bis O18 / P1 bis P12 / L1 bis L7 |
| DoD Positionen des Lastenhefts | L6, L7 |

**Größe:** zu groß für einen Slice: etwa 8 Dateien im Hauptcode, 17 in den Tests, 37 Zellen. **Vorschlag, nicht
ausgeführt**, über den Schnitt ist noch nicht entschieden:

1. Dieser Slice behält Objektport, Lebensdauer und PostgreSQL (O1 bis O18, L1 bis L7). Er kommt mit der geltenden
   Spezifikation aus: Am Objektport prüft und schreibt dieselbe Transaktion, und eine Abweisung rollt auch den
   Tresoreintrag zurück. Er wartet deshalb nicht auf den Entwurf. Der Prozessbefehl weist neue Werte bis zum nächsten
   Slice ab wie heute.
2. Ein neuer Slice „Pseudonymisierte Werte im Prozessbefehl schreiben“ erhält P1 bis P12, die Trennung in `propose` und
   `record`, die Wiederholung in `ProcessKernel.kt` und den Satz in `docs/user/regelpakete.md`. Er startet nach diesem
   Slice und nach der Annahme des Entwurfs, vor slice-633 und vor dem Prozessanschluss von slice-302.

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
  [slice-638](../in-progress/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md).
  Hier bleibt der Aufruf: `PseudonymWriteForms` sucht mit `find`, bindet nach der Siegelzeile mit `getForUpdate` und
  entscheidet auf dem gebundenen Stand (O4, O5, L5). Matrix, Satztabelle und Datei-Tabelle sind ergänzt; für die
  Anschlussarbeit gehen sie den älteren Punkten vor.
- **Gebaut auf dem Zweig:** der disjunkte Abschnitt in `blf-security` mit `PseudonymWriteFormsTest` und
  `PseudonymEqualityFormsTest`; Review ohne Befund. `PseudonymWriteForms` ist noch nirgends verdrahtet und liest den
  Eintrag bisher ohne Sperre.
- **Umbau durch slice-566:** Die Objektbefehle eines Prozesses sind in `prepare` und `apply` geteilt, `execute` ruft
  beide. `prepare` ruft `plan` und danach `checkRights`; ein neuer Wert scheitert heute erst in `apply`, nachdem N
  gewählt ist. Die Formbildung gehört deshalb in `prepare` vor `plan`.
- **Nebeneinander:** mit slice-630 möglich; gemeinsam sind `PostgresRegisteredObjectStoreTest.kt`,
  `PersistenzVertragsfaelleTest.kt`, Matrix, Sensor-Beschreibungen und Stempel. Mit slice-633 teilt der Slice
  `ProcessKernel.kt` und `soll.tsv`; er geht vor slice-633. Mit slice-302 teilt er `EngineObjectWriter.kt`,
  `ObjectComponent.kt`, `ObjectProcessObjectCommands.kt` und `Basiskomposition.kt`; er geht vor dessen
  Writeranschluss. Wer als Zweiter nach `main` geht, erzeugt Matrix und Stempel nach dem Merge neu.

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

**Anschluss des gemeinsamen Produktpfads:** Die Arbeit an Writer, Komposition und Prozessbefehl beginnt, sobald
[slice-638](../in-progress/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) auf `main` liegt und in den
Zweig eingearbeitet ist. Die Schreib- und Prozessverträge aus slice-061, slice-315, slice-566 und slice-582 liegen auf
`main`. Auf slice-561, slice-562 und slice-563 wartet der Slice nicht. Die †-Zellen beginnen erst, wenn der Entwurf aus
spec-vermerk angenommen auf `main` liegt; ebenso P1 und P11, die `prepare` brauchen. Die Zellen O und L sind vorher
lieferbar.
[slice-633](../open/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md) folgt
auf diesen Slice.
Nach der vollständigen Closure von 317 erhält 302 dessen integrierte neue geschützte Writer- und
Gleichheitsformbindung einschließlich der bereits vollständig gebauten und regulär belegten fachlichen
Eindeutigkeitsstufe und Datenbankgrenze. 302 belegt auf diesem integrierten Stand die tatsächliche Reihenfolge
der vorgelagerten Stufe zur synchronen Validierung in seinem eigenen Writeranschluss.

**Rückführungen**

- `in-progress` → `next` (zu groß): Der Schnitt aus §3 „Größe“ wird angenommen; der Teil Prozessbefehl geht in den
  neuen Slice.
- `in-progress` → `open` (blockiert): Die einmalige Wiederholung lässt sich ohne neue Angabe an `TransactionFailed` in
  `blf-api` nicht vom gewöhnlichen `CONFLICT` unterscheiden; der Architect entscheidet über die Port-Änderung.

## 5. Closure-Trigger

Der produktive Pfad mit geschützten Schreibformen, der vorgelagerten fachlichen Eindeutigkeitsprüfung und
der Datenbankgrenze sowie sein regulärer Fach- und PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein zurückgerollter Schreibvorgang könnte eine Form oder Tresorreferenz hinterlassen. **Ausgang:** bei Closure.
- Der Entwurf zu `prepare` ändert sich im Review, nachdem †-Zellen gebaut sind. **Ausgang:** bei Closure.
- Szenario (d), (e) und (f) von `PSEUDO-E2E-024` haben als Szenario noch keinen eingetragenen Träger. **Ausgang:** bei
  Closure.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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
