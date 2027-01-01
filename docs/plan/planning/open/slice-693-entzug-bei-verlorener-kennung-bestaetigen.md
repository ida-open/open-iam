# Slice slice-693: Entzug bei verlorener Kennung bestätigen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) j),
Boundary (bestätigter Entzug bei verlorener Kennung) ·
[LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i) ·
[ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) (Teil B),
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (Form)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 3 und Nr. 4 · `SPEC-675` Nr. 1, Nr. 4 g) und Nr. 6 · `SPEC-677` Nr. 2 e) ·
`SPEC-678` Nr. 1 · `SPEC-679` Nr. 2 bis Nr. 4 · `SPEC-681` · `SPEC-682` (`PRV-CT-192` bis `PRV-CT-194`, `PTC-CT-26`,
`SEC-537`; die Form von `PRV-CT-225`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine berechtigte Person sieht, was am Ziel steht und was zuletzt bekannt war, und bestätigt einen schon
freigegebenen Entzug für genau diesen Stand. Ändert sich das Objekt vorher, geschieht nichts. Es gilt danach nicht
wieder als eigenes.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md) angelegt. Er setzt die verlorene
Kennung (slice-692), öffnendes Löschen (slice-658), Werte je Versuch (slice-669), Koordination (slice-663) und
Versionswechsel (slice-685) voraus und ist von slice-692 getrennt, weil beide nicht in ein Review passen. Der Operator
hat Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `confirmedState` mit `ConfirmedState` und `ContentState` als Typen —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md).
- Ende von Befund und Bestätigung mit einer Ablösung —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Zweite Person beim Löschen über zwei Anmeldekonten derselben Person —
  [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md). Hier zählt der Principal.
- Deklarierte Lücke zwischen Prüfung und Wirkung, Sammelbestätigung — nicht vorgesehen
  ([ADR-0205](../../adr/0205-entzug-und-wiederherstellung-bei-verlorener-kennung.md)).
- Umsetzung in den Connectoren externer Fachdomänen — sie liegen außerhalb dieses Repositories; hier entsteht der
  Vertragsfall, gegen den sie laufen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Gegenüberstellung und Bestätigung:** `identityFinding`, `confirmRemoval`, Wirkung und Abweisungen; BE-1 bis
      BE-14 sind grün, ihre Mutationen rot.
- [ ] **Bindung an den Stand:** Vergleich in der Bibliothek und Prüfung ohne Lücke im Connector; BE-15 bis BE-26 sind
      grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, was die Person prüft und was sie nicht sieht; die
      Connector-Dokumentation nennt die Prüfung des bestätigten Stands und `narrowToWide` für erlaubende und sperrende
      Objekte.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile bleiben grün. Den Übergangsfall „Bestätigter Stand bis slice-693“ aus
      slice-839 ersetzt BE-3; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839 an, die in
`blf-provisioning-api` legen [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md)
und slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/` | update | `identityFinding`, `confirmRemoval`, `IdentityFinding`, `REMOVAL_CONFIRM` in `AuthorityOperation` |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Befund und Bestätigung an der Ressource, Vergleich vor jedem Aufruf, `confirmedState` je Operation, Person der Löschfreigabe, Löschumfang des Befunds |
| `iam/application/open-iam-provisioning/` (`ProvisioningAuthority`) | update | `REMOVAL_CONFIRM` für `iam` abgewiesen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-192` bis `PRV-CT-194` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-26`; das Testkit ändert und ersetzt das Objekt vor dem Zielaufruf und bricht unter der Sperre ab |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | IAM-Anschluss für BE-9 |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle in `make contract-test`; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, C der
Connector-Vertrag am Fake-Connector in `make contract-test`; der Fake-Connector trägt je Mutation den Fehler. I ist
der IAM-Anschluss. Die Klasse trägt einen Wert der Anlage als Kennung, `PTC-CT-26` ist nachgewiesen, der Test hat den
Wert geleert, ein Entzug eines Mitglieds und eine Erweiterung sind offen. Jede Abweisung prüft dazu: auditiert, kein
Aufruf, kein Zugriff auf das Ziel.

`sets` und `ContentState.fields` tragen je Feld eine Menge von Einträgen
([ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md)); die Zellen gelten unverändert.

**Gegenüberstellung und Bestätigung** (`SPEC-675` Nr. 4 g)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BE-1 Gegenüberstellung | B, `PRV-CT-192` | `ownershipMarker` leer und, eigener Lauf, wahr: `identityFinding` nennt gelesenen und bekannten Stand, den gelesenen Wert unter `identityField` und das zu entfernende Mitglied, auch wenn das Lesen es nach einem Wechsel der `connectorVersion` nicht zeigt; den erwarteten Wert nennt es nicht; bei einem verengenden `UPDATE` steht der zu schreibende Wert in `sets` | Leere Angabe `ownershipMarker` verhindert den Befund; nicht gezeigtes Mitglied fehlt; erwarteter Wert genannt; `sets` bleibt leer |
| BE-2 Geheimes Feld | B, `PRV-CT-192` | Ein abweichendes steht allein mit Namen darin; eines, das der Auftrag entfernt oder verengt, steht allein mit Namen in `removesSecrets` | Geheimer Wert steht in der Gegenüberstellung; `sets` oder `removes` nennt seinen Wert |
| BE-3 Bestätigen | B, `PRV-CT-192` | `confirmRemoval`: genau ein Aufruf mit `confirmedState` und leerer `targetIdentity`, nach dem Lesen `VERIFIED`, die Meldung der Schutzmaßnahme endet | `confirmedState` bleibt leer; `targetIdentity` ist neben `confirmedState` gesetzt; Meldung bleibt nach `VERIFIED` |
| BE-4 Kein Eigentum | B, `PRV-CT-192` | Eigentumsnachweis unverändert, `identityUnproven` wahr, `inSync` falsch, die Erweiterung ohne Aufruf | Bestätigung macht das Objekt eigen; sie gibt auch die Erweiterung frei |
| BE-5 Audit | B, `PRV-CT-192` | Genau ein Ereignis `REMOVAL_CONFIRMED` mit Person, Code und `orderId`, ohne Inhalte | Audit fehlt; es nennt Inhalte |
| BE-6 Löschen | B, `PRV-CT-192` | Freigabe durch P: Bestätigung durch P `FOUR_EYES_VIOLATION`; durch Q gelöscht, danach abwesend und `VERIFIED` | Dieselbe Person gibt das Löschen frei und bestätigt es |
| BE-7 Öffnendes Löschen | B, `PRV-CT-192` | Klasse mit `absenceGrants`: Das Leeren läuft, kein `DELETE` | Öffnendes Löschen läuft mit der Bestätigung des Leerens |
| BE-8 Erneut gesetzt | B, `PRV-CT-192` | Der Test setzt das Mitglied nach `VERIFIED` wieder: neuer Entzug, ohne neue Bestätigung kein Aufruf | Bestätigung gilt für den nächsten Entzug |
| BE-9 Ohne Berechtigung | B und I, `PRV-CT-193` | Ohne `REMOVAL_CONFIRM` und anderer Mandant (B), `iam` (I): `ACCESS_DENIED` für beide Operationen | `REMOVAL_CONFIRM` nicht gefragt; die `ProvisioningAuthority` von `iam` erlaubt es |
| BE-10 Kein Befund | B, `PRV-CT-193`; Teil außerhalb als Zusatz nach `SPEC-675` Nr. 4 g) | Je einzeln Merkmal falsch, zwei Treffer, nicht lesbar, Teil außerhalb der Bindung, `coordinationRef`, Fachdomäne mit `AttemptValues`, zwischendurch als abwesend gelesen, andere `findingId`: `OBJECT_VERSION_CONFLICT` | Wirkt bei fremdem Merkmal; Befund entsteht mit `AttemptValues`; nach zwischenzeitlicher Abwesenheit; bei `coordinationRef`; Befund entsteht trotz eines Teils außerhalb der Bindung; `findingId` nicht verglichen |
| BE-11 Sperrendes Objekt | B, `PRV-CT-193` | Feld mit `narrowToWide` `[DENY, ALLOW]`, zuletzt `ALLOW`, je eigener Lauf gelesen `DENY`, leer, nicht genannter Wert: `OBJECT_VERSION_CONFLICT` | Bestätigt wird auch ein Objekt, das jetzt sperrt; ein leeres Feld zählt als gleich |
| BE-12 Offenes | B, `PRV-CT-193` | Je einzeln Aufruf mit unbekanntem Ausgang, anderer Auftrag in `IN_PROGRESS` und in `RECONCILING`, offene Übernahmeabsicht, Restore-Sperre: `WRITE_LOCKED` | je Bedingung: Bestätigung gelingt |
| BE-13 Bindung und Nachweis | B, `PRV-CT-193` | In `BLOCKED`: `BINDING_NOT_ACTIVE`. Ohne `PTC-CT-26` und wartend nach einem Restore: `CAPABILITY_MISSING` | Wirkt an einer gesperrten Bindung; ohne Nachweis; trotz Warten nach dem Restore |
| BE-14 Umbenannt | B, `PRV-CT-193` | Ein Bestandslauf zeigt die bisherige Kennung unter anderem Namen: `OBJECT_VERSION_CONFLICT` | Wirkt trotz Umbenennungsbefund |

**Bindung an den Stand** (`SPEC-677` Nr. 2 e), `SPEC-678` Nr. 1; C je einschränkender Operation und je Schreibweg des
Ziels):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BE-15 Objekt geändert | B, `PRV-CT-194` | Je eigener Lauf nach dem Befund geändert: Mitglied, vom Entzug nicht berührtes Feld, bisher leeres Feld, Wert unter `identityField`, `ownershipMarker`, weitere Angabe zum Eigentum, bisher nicht abweichendes geheimes Feld; je vor der Bestätigung und zwischen ihr und dem Lesen: kein Aufruf, neue `findingId`, erst eine neue Bestätigung wirkt | Verglichen wird allein, was der Entzug berührt; je Angabe: nicht verglichen; Bestätigung überdauert einen neuen Stand |
| BE-16 Connector weist ab | B, `PRV-CT-194` | Antwort `OWNERSHIP_MISSING`: kein weiterer Aufruf, Bestätigung beendet | Nach der Abweisung erneut gesendet |
| BE-17 Fortsetzung | B, `PRV-CT-194` | Zwei Operationen, Abbruch nach der ersten, je eigener Lauf Entfernen, verengendes `UPDATE`, `DISABLE`; das Versionsmerkmal ist danach ein anderes: Der Auftrag setzt ohne neue Bestätigung fort | Bestätigung endet am verengten Feld; am Aktivsein; am Versionsmerkmal |
| BE-18 Umbenennung oder neue Löschfreigabe danach | B, `PRV-CT-194` | Je eigener Lauf nach der Bestätigung: Sie ist wirkungslos, kein Aufruf; die Person der neuen Freigabe ist `FOUR_EYES_VIOLATION` | Bestätigung überdauert einen Umbenennungsbefund; eine neue Löschfreigabe |
| BE-19 Neuer Rahmen | B, `PRV-CT-194` | Je einzeln neue `desiredVersion`, neue Fassung, anderer Zugang, Restore: Bestätigung wirkungslos, Befund entfallen | Bestätigung überdauert eine neue `desiredVersion`; je weiterem Anlass: sie bleibt |
| BE-20 Form, Wiederholung, Löschumfang | B, Zusatz nach `SPEC-675` Nr. 4 g) und `SPEC-679` Nr. 4 | Ungültiger `causeCode`: `SCHEMA_VALIDATION_FAILED`. Dieselbe `commandId`: gleiche Antwort, kein zweites Ereignis. Nach dem Ende des Auftrags steht kein Inhalt des Befunds mehr; die Aufzeichnung nennt die Quellobjekte | Form nicht geprüft; Wiederholung setzt erneut fort; Inhalte überdauern den Auftrag; `subjects` leer |
| BE-26 Befund bleibt oder endet | B, Zusatz nach `SPEC-675` Nr. 4 g) | `RESUME` ohne Bestätigung bei gleichem Stand: gleiche `findingId`, kein Aufruf. Der Test trägt nach der Bestätigung den ursprünglichen Wert ein: Befund und Bestätigung entfallen, der Entzug läuft mit `targetIdentity` und ohne `confirmedState` | Jedes Lesen ergibt einen neuen Befund; `confirmedState` steht auch nach der Wiederherstellung |
| BE-21 Unverändertes Objekt | C, `PTC-CT-26` | `APPLIED`, allein das Genannte entfernt | Weist einen unveränderten Stand ab; entfernt mehr als genannt |
| BE-22 Geändert oder ersetzt | C, `PTC-CT-26` | Je Durchgang Änderung nach dem Lesen der Bibliothek und unmittelbar vor dem schreibenden Aufruf, Ersatz durch anderen Inhalt, Ersatz durch gleichen Inhalt mit anderem Wert unter `identityField`, leeres Feld gefüllt, fremdes Merkmal gesetzt: `REJECTED` mit `OWNERSHIP_MISSING`, die Änderung des Tests steht | Liest vor dem Aufruf ohne Bedingung und ohne Sperre; `identity` nicht verglichen; nicht genanntes Feld nicht verglichen; `ownershipMarker` nicht verglichen |
| BE-23 Zweites Objekt | C, `PTC-CT-26` | Wo das Ziel es zulässt, ein zweites unter demselben Schlüssel: wie BE-22 | Ein zweites Objekt hält den Aufruf nicht auf |
| BE-24 Sperre und Abbruch | C, `PTC-CT-26` | Schließt eine Sperre Änderungen aus, scheitert jeder Versuch oder wirkt erst danach. Verbindung unter der Sperre abgebrochen: Ein weiterer `apply` gelingt, wirksam ist nichts, was kein Aufruf nennt | Sperre endet vor der Wirkung; offene Änderungen überdauern den Abbruch |
| BE-25 Erlauben und Sperren | C, `PTC-CT-26` | Kann ein Objekt beides, ändert der Test genau das: wie BE-22, und `FOUND` zeigt es vorher und nachher in einem Feld | `FOUND` zeigt die Wirkung in keinem Feld |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Wert unter `identityField` | geleert · anderer; `ownershipMarker` leer · wahr · falsch |
| Stand seit dem Befund | gleich · je Angabe geändert vor · nach der Bestätigung · unmittelbar vor dem Zielaufruf · ersetzt · zweites Objekt |
| Operation | Entfernen eines Mitglieds · verengendes `UPDATE` · `DISABLE` · Leeren vor öffnendem Löschen · `DELETE`; eine · zwei, Abbruch dazwischen |
| Feld mit `narrowToWide` | unverändert · sperrend · leer · nicht genannt |
| Offenes | nichts · Ausgang unbekannt · `IN_PROGRESS` · `RECONCILING` · Übernahmeabsicht · Restore-Sperre · Umbenennungsbefund |
| Bindung | `ACTIVE` · `BLOCKED` · wartend · mit `coordinationRef`; `PTC-CT-26` bestanden · nicht |
| Person | die der Löschfreigabe · andere · ohne Berechtigung · anderer Mandant · `iam` |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat BE-1 bis BE-26 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-692](slice-692-verlorene-kennung-anzeigen.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Slice geht nicht in einem Review durch. Zuerst
  Gegenüberstellung und Connector-Vertrag, ohne jedes Schreiben (BE-1, BE-2, BE-9 bis BE-11 für `identityFinding`, BE-21
  bis BE-25, aus BE-26 der gleiche Stand); danach Bestätigung, Wirkung und Vergleich.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Irrt sich die Person, trifft der Entzug ein fremdes Objekt. Die Entscheidung nimmt das hin; die Dokumentation nennt
  die Prüfung davor. — **Ausgang:** bei der Closure.
- Der Fake-Connector belegt den Vertrag, nicht das Verhalten eines wirklichen Ziels. Den Nachweis je Ziel führt sein
  Connector mit `PTC-CT-26`. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
