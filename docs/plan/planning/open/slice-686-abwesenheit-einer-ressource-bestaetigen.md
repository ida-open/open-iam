# Slice slice-686: Abwesenheit einer Ressource bestätigen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i),
j) · [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), c), f) ·
[ADR-0197](../../adr/0197-abwesenheit-einer-ressource-bestaetigen.md) ·
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (verschwiegenes Objekt)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 5 f) und Nr. 6 · `SPEC-677` Nr. 4, Nr. 6 a) und Nr. 7 a), c), e) ·
`SPEC-679` Nr. 2 und Nr. 3 · `SPEC-681` · `SPEC-682` (`PRV-CT-171` bis `PRV-CT-173` ohne Ablösung und `iam`,
`confirmAbsence` aus `PRV-CT-220`, `SEC-534`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Kann die Bibliothek nach einem Wechsel nicht sagen, ob ein Objekt fehlt oder nur nicht gefunden wird,
bestätigen zwei berechtigte Personen sein Fehlen. Danach zählt das nächste Lesen; taucht das Objekt wieder auf, gilt die
Bestätigung nicht mehr.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0197](../../adr/0197-abwesenheit-einer-ressource-bestaetigen.md) angelegt. Er liegt nach slice-656 und slice-657,
weil er die Lesesicht erweitert und den Wechsel des Zugangs braucht; Umbenennungsbefund und Versionswechsel kommen aus
slice-682 und slice-685. Der Operator hat Schnitte als Planung
freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `confirmAbsence` und `ABSENCE_CONFIRM` als Typen —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- Zweifel nach einer Ablösung aus `PRV-CT-171` und Übergang von Bestätigung und Vermerk —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `iam` aus `PRV-CT-172` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-67).
- Zwei Anmeldekonten derselben Person (`PRV-CT-176`) —
  [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md).
- Prüfung der Aussage durch die Bibliothek — nicht vorgesehen
  ([ADR-0197](../../adr/0197-abwesenheit-einer-ressource-bestaetigen.md)).
- Fehlt nur ein Mitglied oder Feldwert, sendet die Bibliothek den Entzug ohnehin —
  [slice-685](slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md) und slice-657.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Bestätigen:** Zweifel, zwei Personen, erneutes Lesen und Abweisungen; AB-1 bis AB-15 und AB-27 sind grün, ihre
      Mutationen rot.
- [ ] **Widerlegen:** Wieder gezeigtes, umbenanntes und fremdes Objekt, Restore; AB-16 bis AB-26 und AB-28 bis AB-30
      sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, was beide Personen im Ziel prüfen, den empfohlenen
      Bestandslauf davor, die Folge eines Irrtums und dass die Fachdomäne jeweils die handelnde Person übergibt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677, 682,
      691, 695, 667, 663, 683, 684, 685, 688, 660, 679, 656, 657 und 669 bleiben grün, auch G-5. Den Übergangsfall
      „Abwesenheit bestätigen bis slice-686“ aus slice-541 ersetzen AB-1, AB-2 und AB-8; „Fall → Ziel“ nennt ihn
      (`make umzugsbilanz`).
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
| `blf/ports/blf-provisioning-api/` | update | `ResourceView.absenceUnconfirmed` und `absenceStatedBy` |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Abwesenheitszweifel, erste Bestätigung und Vermerk an der Ressource; `confirmAbsence`; Widerlegung durch Auftrag und Bestandslauf; Audit |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-171` bis `PRV-CT-173` ohne die Teilfälle späterer Slices und ohne `iam` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. P und Q sind
zwei berechtigte Personen. Der Test löscht das Objekt im Ziel und wechselt danach, je eigener Lauf, Prüfwert, Zugang
oder `connectorVersion`. Jede Abweisung prüft dazu: Aufträge und Sperren unverändert, auditiert, kein Zugriff auf das
Ziel.

**Bestätigen** (`SPEC-675` Nr. 6):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| AB-1 Erste Bestätigung | B, `PRV-CT-171` | Je Art des Wechsels: mehrdeutig, `absenceUnconfirmed` wahr. P: `false`, `absenceStatedBy` ist P, kein Lesen; der Entzug eines vor dem Wechsel bestätigten Mitglieds bleibt offen | Die erste Bestätigung wirkt |
| AB-2 Zweite Bestätigung | B, `PRV-CT-171` | Q: `true`; der Auftrag liest erneut und ist `VERIFIED`, kein Schreibaufruf | `VERIFIED` ohne erneutes Lesen; der Entzug des früher bestätigten Mitglieds wird trotz bestätigter Abwesenheit gesendet |
| AB-3 Löschen und Schutzmaßnahme | B, `PRV-CT-171` | `DELETE` mit Löschfreigabe und Schutzmaßnahme `ABSENT` ebenso; deren Meldung endet | Bestätigung wirkt allein für den Entzug eines Inhalts; Meldung bleibt |
| AB-4 Anwesenheit verlangt | B, `PRV-CT-171` | Nach Q keine Anlage, nach `RESTORE` genau eine | Nach der Bestätigung entsteht ohne `RESTORE` eine Anlage |
| AB-5 Lesen nach Q | B, `PRV-CT-171` | Zeigt es das Objekt: Der Entzug wird gesendet. Ist es nicht lesbar: nicht `VERIFIED` | Bestätigung geht dem Lesen vor |
| AB-6 Erneuter Wechsel | B, `PRV-CT-171` | Danach ein weiterer Zugangswechsel: kein neuer Zweifel | Ein erneuter Zugangswechsel setzt den Zweifel wieder |
| AB-7 Audit | B, `PRV-CT-171` | `ABSENCE_STATED` und `ABSENCE_CONFIRMED` mit Person und Code, ohne `externalKey` und Kennung | Audit fehlt; es nennt den `externalKey` |
| AB-8 Ohne Berechtigung | B, `PRV-CT-172` | Ohne `ABSENCE_CONFIRM`, mit einer unbekannten `resourceId` und der eines anderen Mandanten: `ACCESS_DENIED` | `ABSENCE_CONFIRM` nicht gefragt; andere Mandanten erhalten einen eigenen Code |
| AB-9 Dieselbe Person | B, `PRV-CT-172` | Zweimal P: `FOUR_EYES_VIOLATION` | Dieselbe Person genügt |
| AB-10 Ohne Zweifel | B, `PRV-CT-172`; `PRV-CT-220`, Verschwiegenes Objekt | Je einzeln Ressource gezeigt, nicht lesbar, vom Ziel verschwiegen und deshalb `UNREADABLE`, `ABSENT` ohne Zweifel, andere `desiredVersion`: `OBJECT_VERSION_CONFLICT` | Wirkt ohne Zweifel; bei nicht lesbarem Ziel; `expectedVersion` nicht verglichen |
| AB-11 Offenes | B, `PRV-CT-172` | Je einzeln Aufruf mit unbekanntem Ausgang, Auftrag in `IN_PROGRESS` und in `RECONCILING`, offene Übernahmeabsicht: `WRITE_LOCKED` | Wirkt trotz unbekanntem Ausgang; trotz laufendem Auftrag; trotz Übernahmeabsicht |
| AB-12 Zustand der Bindung | B, `PRV-CT-172` | In `BLOCKED`: `BINDING_NOT_ACTIVE`; wartend nach einem Restore: `CAPABILITY_MISSING` | Wirkt an einer gesperrten Bindung; trotz Warten nach dem Restore |
| AB-13 Umbenannt | B, `PRV-CT-172` | Objekt umbenannt und vom Bestandslauf gezeigt: `OBJECT_VERSION_CONFLICT` | Wirkt trotz Umbenennungsbefund |
| AB-14 Erste Bestätigung entfällt | B, `PRV-CT-172` | Nach P ändert sich je einzeln ein Bedarf, die Fassung, der Zugang: `absenceStatedBy` leer, Q liefert `false` | Sie überdauert eine neue `desiredVersion`; eine neue Fassung; einen Zugangswechsel |
| AB-15 Form und Wiederholung | B, Zusatz nach `SPEC-675` Nr. 5 und Nr. 6 | `causeCode` mit ungültiger Form: `SCHEMA_VALIDATION_FAILED`, der Wert steht nicht im Audit. Wiederholung mit derselben `commandId`: gleiche Antwort, kein zweites Ereignis | Form nicht geprüft; die Wiederholung durch P zählt als zweite Bestätigung |
| AB-27 Zweifel endet nach P | B, Zusatz nach `SPEC-675` Nr. 6 | Nach P zeigt ein Lesen das Objekt: `absenceStatedBy` leer. Danach löscht der Test es: `ABSENT` zählt, Q erhält `OBJECT_VERSION_CONFLICT` | Erste Bestätigung überdauert das Ende des Zweifels |

**Widerlegen** (`SPEC-675` Nr. 6, `SPEC-677` Nr. 7 c)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| AB-16 Wieder gezeigt | B, `PRV-CT-173` | Je eigener Lauf durch Auftrag und Bestandslauf, bisherige Kennung, ein verlangtes und ein nicht mehr verlangtes Mitglied: `ABSENCE_REFUTED`, gemeldet, ohne Vorlage genau ein Entzug des zweiten | Ein späteres Vorfinden ändert nichts; es wird nur als Abweichung vorgelegt; allein ein Auftrag widerlegt |
| AB-17 Schutzmaßnahme | B, `PRV-CT-173` | Mit `DISABLED`: wieder deaktiviert | Schutzmaßnahme gilt nach der Bestätigung als dauerhaft erledigt |
| AB-18 Verwaist | B, `PRV-CT-173` | Nach dem letzten Bedarf gelöscht verlangt: kein Aufruf, auch kein Entzug eines Mitglieds, ohne neue Freigabe; `ORPHANED` gemeldet | Die frühere Löschfreigabe lebt auf; Mitglieder werden ohne Freigabe entfernt |
| AB-19 Kein erledigter Entzug | B, `PRV-CT-173` | Allein Anwesenheit verlangt: Ein nicht verlangtes Mitglied wird dem `DriftHandler` vorgelegt und bleibt bei `REPORT_ONLY` | Nicht verlangter Inhalt ohne Vorlage entfernt |
| AB-20 Umbenennung danach | B, `PRV-CT-173` | Ein Bestandslauf zeigt die bisherige Kennung unter anderem Namen: `ABSENCE_REFUTED`, gemeldet, der Entzug steht wieder aus, nach `RESTORE` keine Anlage; endet der Befund, ist eine neue Bestätigung möglich | Ein Umbenennungsbefund nach der Bestätigung ändert nichts |
| AB-21 Andere Kennung | B, `PRV-CT-173` | Klasse, deren Kennung das Ziel vergibt: mehrdeutig, `identityChanged` wahr, kein Aufruf | Ein anderes Objekt gilt als wieder gezeigtes eigenes |
| AB-22 Restore | B, `PRV-CT-173` | Auf den Stand vor Q: Der Zweifel besteht wieder, der Entzug ist nicht `VERIFIED` | Vermerk übersteht den Restore außerhalb der Datenhaltung |
| AB-23 Ende des Vermerks | B, Zusatz nach `SPEC-675` Nr. 6 | Nach eigener Anlage in `APPLIED` zeigt ein Lesen das neue Objekt: keine Widerlegung, keine Meldung | Vermerk überdauert die eigene Anlage |
| AB-24 Quellobjekt gelöscht | B, Zusatz nach `SPEC-679` Nr. 4 | Der Entzug hing allein am Zweifel: Mit `VERIFIED` entfällt die Ressource samt Bestätigung und Vermerk | Vermerk hält die Ressource |
| AB-25 Ohne gespeicherte Kennung | B, Zusatz nach `SPEC-675` Nr. 6 | Ressource ohne Eigentumsnachweis mit Merkmalsbefund `OWN`, Bedarf `ABSENT`, `PTC-CT-20` bestanden; nach P und Q ist das Löschen `VERIFIED`. Ein späteres Lesen zeigt das Objekt mit eigenem Merkmal: `ABSENCE_REFUTED`, gemeldet; ohne neue Löschfreigabe kein `DELETE` | Ohne gespeicherte Kennung widerlegt nichts |
| AB-26 Bedarf mit `DISABLED` | B, Zusatz nach `SPEC-675` Nr. 6 | Kein erledigter Entzug, der Bedarf verlangt `DISABLED`, das Objekt erscheint aktiv: deaktiviert, ohne Vorlage | Aktivsein wird allein als Abweichung vorgelegt |
| AB-28 Bis zum nächsten Schreibaufruf | B, Zusatz nach `SPEC-675` Nr. 6 | Nach Q und `RESTORE` legt die Bibliothek die Ressource an; der Test löscht sie, danach wechselt der Zugang: wieder mehrdeutig, `absenceUnconfirmed` wahr, ein Entzug nicht `VERIFIED` | Bestätigung gilt nach einem Schreibaufruf weiter |
| AB-29 Umfang und Vermerk | B, Zusatz nach `SPEC-675` Nr. 6 | Wie AB-16; das Objekt führt auch ein nie verlangtes Mitglied: ohne Vorlage ebenso entzogen. Vor dem Wiedererscheinen steht der Name des erledigten Mitglieds in keiner Tabelle | Nie Verlangtes wird allein vorgelegt; der Vermerk speichert den Namen |
| AB-30 Zurückbenannt | B, Zusatz nach `SPEC-675` Nr. 6 | Wie AB-20, danach zeigt ein Lesen das Objekt wieder unter seiner `ResourceRef`: nicht mehr mehrdeutig, der wieder ausstehende Entzug läuft | Ressource bleibt bis zu einer neuen Bestätigung mehrdeutig |

**Satztabelle:** Stellen ohne Nummer davor gehören zu `SPEC-675` Nr. 6.

| Satz | Ausgang |
|---|---|
| Rangfolge der Situationen, Lesart zur Schutzmaßnahme, Schlussabsatz | [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md) |
| Abwesenheit unter dem aktuellen Zugang | [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md); andere Version [slice-685](slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md) |
| Teile der Ressource | [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md) |
| Zweifel: letztes Lesen `ABSENT`, allein wegen Fassung, Zugang, Version oder Widerlegung mehrdeutig; nach einer Ablösung | AB-1, AB-10, AB-20; [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| Fragt `ABSENCE_CONFIRM`; Form von `causeCode`; `expectedVersion` | AB-8; AB-15; AB-10 |
| Aussage der Person über das Ziel | Ausnahme: nicht prüfbar, dritter Liefer-Punkt und §6 |
| `BINDING_NOT_ACTIVE`; `CAPABILITY_MISSING` | AB-12 |
| `WRITE_LOCKED` bei `calls`, `IN_PROGRESS`, `RECONCILING`, Übernahmeabsicht | AB-11 |
| `OBJECT_VERSION_CONFLICT` ohne Zweifel, bei anderer `desiredVersion`, bei Umbenennungsbefund | AB-10, AB-13 |
| `FOUR_EYES_VIOLATION` | AB-9 |
| Unbekannte `resourceId` und die eines anderen Mandanten; kein Zugriff auf das Ziel | AB-8; AB-1 und jede Abweisung |
| Erste Bestätigung: festgehalten, `false` | AB-1 |
| Sie entfällt mit `desiredVersion`, Freigabe, Zugang · Ende des Zweifels · Ablösung | AB-14 · AB-27 · [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| Zweite: `true`, steht verifizierter Abwesenheit gleich, bis ein Schreibaufruf gesendet wird oder ein Lesen das Objekt zeigt | AB-2, AB-3, AB-6; AB-28; AB-16 |
| Neue `desiredVersion`, Vermerk; Aufträge lesen erneut; Anlage nach `SPEC-677` Nr. 7 e) | AB-2, AB-22; AB-2, AB-5; AB-4 |
| Widerlegung durch Lesen oder Bestandslauf mit bisheriger Kennung | AB-16, AB-21 |
| Widerlegung ohne belegte Kennung durch einen eindeutig eigenen Treffer | AB-25. Ausnahme: Ist eine Kennung gespeichert und zeigt der Treffer keine, ist er nach `SPEC-675` Nr. 4 a) nie eindeutig eigen; der Fall ist nicht herstellbar |
| Erledigter Entzug: jeder nicht verlangte Inhalt ohne Vorlage; Vermerk ohne Namen und Werte | AB-16, AB-29 |
| Sonst Abweichung | AB-19 |
| Was Schutzmaßnahme oder `DISABLED` ausschließt, ist immer zu entfernen | AB-17, AB-26 |
| Ohne Bedarf verwaist, sonst nichts entfernt; Löschfreigabe lebt nicht auf | AB-18; AB-18, AB-25 |
| Vermerk entfällt mit eigener Anlage und mit der Ressource; Ablösung | AB-23, AB-24; [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) |
| Umbenennung: widerlegt, gemeldet, Entzug steht wieder aus, nichts angelegt; Ende durch neue Bestätigung oder Lesen | AB-20; AB-20, AB-30 |
| Lesart zur Tatsache `ABSENT` | Ausnahme: Auslegung ohne eigenes Verhalten; das Lesen danach prüfen AB-2 und AB-5 |
| `SPEC-675` Nr. 5: Vergleich der Principals; Personen und `ActorRecord` | AB-9; [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md) |
| `SPEC-675` Nr. 5 f): `absenceUnconfirmed`, `absenceStatedBy` | AB-1, AB-14, AB-27; übrige Sätze [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) |
| `SPEC-677` Nr. 4 und Nr. 7 a): Regel zum Wechsel gilt nicht bei bestätigter Abwesenheit | AB-2; die Regel selbst [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) und [slice-685](slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md) |
| `SPEC-677` Nr. 6 a): Form des Codes | AB-15; übrige Sätze [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) |
| `SPEC-677` Nr. 7 c), e): Abweichung; fehlende Ressource | AB-16, AB-19; AB-4; übrige Sätze [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md), [slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md) und [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) |
| `SPEC-679` Nr. 2 und Nr. 3: drei Ereignisse; Zweifel, Bestätigung und Vermerk gespeichert | AB-7, AB-16, AB-20; AB-22 |
| `SPEC-681`: Codes von `confirmAbsence` | AB-8 bis AB-13, AB-15 |
| Fitness Function [ADR-0197](../../adr/0197-abwesenheit-einer-ressource-bestaetigen.md): `PRV-CT-171` bis `PRV-CT-173` in `make contract-test`; Signatur | AB-1 bis AB-14, AB-16 bis AB-22, der Lauf liest den Bericht aus `make test`; `make port-signaturen-check` |
| `SPEC-678` Nr. 1, „Belegtes Leserecht“ ([ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md)) | AB-10 für `confirmAbsence`; Fitness Function und übrige Teile von `PRV-CT-220`: [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) und die dort genannten Slices |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ursache des Zweifels | keine · anderer Prüfwert · anderer Zugang · andere Version · Ablösung (slice-659) · Umbenennung nach der Bestätigung |
| Letztes Lesen | gezeigt · `ABSENT` · nicht lesbar |
| Bestätigung | keine · durch P · durch P und Q; danach unverändert · Bedarf, Fassung oder Zugang geändert · widerlegt |
| Verlangt | Entzug eines Inhalts · `DELETE` · Schutzmaßnahme · Anwesenheit; Bedarf lebt · verwaist · Quellobjekt gelöscht |
| Offenes | nichts · Ausgang unbekannt · `IN_PROGRESS` · `RECONCILING` · Übernahmeabsicht · Umbenennungsbefund |
| Objekt danach | fehlt · bisherige Kennung · ohne gespeicherte Kennung am Merkmal eigen · unter anderem Namen · andere Kennung |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat AB-1 bis AB-30 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. Der Teil aus `PRV-CT-220` in AB-10 ist noch ungeprüft.

**Start** (`next` → `in-progress`): [slice-729](slice-729-absicherung-einer-eigenen-lesung-der-fachdomaene.md) liegt
in `done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) beginnt; kein Release der Bibliothek
vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Slice geht nicht in einem Review durch. Zuerst
  Zweifel, erste Bestätigung und Abweisungen, die zweite Bestätigung bleibt `OPERATION_NOT_RELEASED`; danach Wirkung und
  Widerlegung zusammen. Sonst bliebe ein Entzug erledigt, obwohl das Objekt wieder erscheint.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Irren sich beide Personen und findet der Connector das Objekt nie, bleibt ein Zugang unbemerkt bestehen. Die
  Entscheidung nimmt das hin; die Dokumentation nennt die Prüfung davor. — **Ausgang:** bei der Closure.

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
