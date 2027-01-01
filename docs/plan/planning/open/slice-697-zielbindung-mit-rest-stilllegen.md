# Slice slice-697: Zielbindung mit Rest stilllegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i) ·
[LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e) ·
[LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md),
[ADR-0218](../../adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md) ·
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (nicht lesbares Ziel)

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-674` Nr. 3 und Nr. 4 c) · `SPEC-675` Nr. 3 d), Nr. 5 und Nr. 7 f)
(1) bis (3) · `SPEC-679` Nr. 2, Nr. 3 und Nr. 4 e) · `SPEC-681` · `SPEC-682` (`PRV-CT-202`, `PRV-CT-206` Teil
„Stilllegung“, `PRV-CT-220` Teil „Stilllegung mit Rest“, `PRV-CT-221` Teil „Stilllegung“,
`PRV-CT-228` Teil „Fremdes Ende“, `PRV-CT-229` (14)) · `SPEC-057` (`SEC-538`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Fällt ein Connector für immer weg, beenden zwei berechtigte Personen die Zielbindung, obwohl Entzüge offen
sind. Sie sehen vorher, was offen bleibt und warum der Connector nicht arbeiten kann. Jeder aufgegebene Entzug ist
auditiert und gemeldet.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) angelegt. Er liegt direkt nach
slice-659, weil er dessen Stilllegung ergänzt; dort hätte er keinen Raum. Am 2026-12-24 kam mit
[ADR-0218](../../adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md) die Ausnahme für ein
angehaltenes Entfernen hinzu, das immer Zugang erweitert. Die Baufreigabe gibt allein der Nutzer; sie steht aus.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Stilllegung mit einem ungeklärten Aufruf, belegter Bereich, Freigabenummern und Feststellung beider Personen —
  [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md). Bis dahin ist sie abgewiesen (SR-19).
- Gewöhnliche Stilllegung und Ablösung — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Das Zurückhalten selbst und das Lesen vor `HELD` — geliefert mit
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md).
- Vergleich von Personen statt Principals — [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md)
  (PV-15).
- Verwerfen eines einzelnen wartenden Auftrags — nicht vorgesehen
  ([ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md)).
- `iam` legt keine Bindung mit Rest still; hier allein die Abweisung (SR-8).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Rest und Voraussetzungen:** `bindingRemainder` und jede Abweisung; SR-1, SR-3 bis SR-13, SR-25 und SR-26
      sind grün, ihre Mutationen rot.
- [ ] **Stilllegung:** Wirkung, Meldung und gleichzeitige Vorgänge; SR-2, SR-14 bis SR-24, SR-27 bis SR-29 und NP-10
      sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt den Ablauf vom Beenden der Bedarfe über die Sperre bis
      zur zweiten Bestätigung, dass sie endgültig ist, dass ein Mensch verbliebene Rechte im Ziel entfernt und dass ein
      angehaltenes Entfernen, das immer Zugang erweitert, nicht hindert: Der alte Wert bleibt stehen, auch wenn ein
      engerer gewünscht war.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aller vorigen Teile bleiben grün, auch `PRV-CT-78` und `PRV-CT-79`.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, `open-iam-api` unverändert (`make port-signaturen-check`).
- [ ] Der Slice ändert die Schleife in der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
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
| `blf/ports/blf-provisioning-api/` | update | `bindingRemainder`, `abandonBinding`, `BindingRemainder`, `BINDING_ABANDON` in `AuthorityOperation` |
| `blf/ports/blf-api/` | update | `connectorReason` am Audit-Block der Bibliothek; bestehende Ereignisse behalten Bytes und Hashes |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Rest mit Prüfwert, erste Bestätigung an der Bindung, Abweisungen, Stilllegung in einer Transaktion |
| `iam/application/open-iam-provisioning/` | update | `BINDING_ABANDON` für `iam` abgewiesen |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-202` und `PRV-CT-229` (14) nach den Zellen unten |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `referenzanwendung/src/durchstich/` | update | Träger P: SR-14 und SR-15 an PostgreSQL |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | Matrix neu erzeugt; Beschreibung der Läufe an PostgreSQL |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, P derselbe Fall
an PostgreSQL in `make e2e-embedded`, I der Vertragslauf mit `iam`. Sagt eine Zelle nichts anderes, hat die Bindung zwei
Ressourcen mit je einem zu entfernenden Mitglied, der letzte Bedarf ist entfallen, die Umsetzung fehlt, kein Aufruf ist
ungeklärt, und die Bindung ist manuell gesperrt. P1 und P2 sind verschiedene Personen.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| SR-1 Rest | B, `PRV-CT-202` | Je eigener Lauf wartet der Auftrag mit `PORT_NOT_CONFIGURED`, mit `CONNECTOR_NOT_ADMITTED` und wegen fehlenden Nachweises: `retireBinding` ist `BINDING_IN_USE`; nach `blockBinding` nennt `bindingRemainder` zwei Ressourcen, zwei Entzüge und den Grund, `areaHeld` falsch. `bindingResources` mit `openOnly` nennt beide | Der Grund fehlt im Rest; Entzüge ohne Auftrag fehlen in der Zahl |
| SR-2 Stilllegung | B, `PRV-CT-202` | P1 `false`, P2 `true`: `RETIRED`, beide Aufträge `DISCARDED` mit ihrem letzten `code`, kein Aufruf des Connectors, ein `ABANDONMENT_STATED`, ein `BINDING_ABANDONED`, je Ressource ein `REMOVAL_ABANDONED` in Audit und Outbox. Eine neue Bindung im selben Bereich ist sofort freigebbar. Je eigener Lauf gelingt die Stilllegung ebenso, wenn die Umsetzung eingebunden ist und die Zulassung `DENIED` ist, der Nachweis fehlt, die Bindung vor der manuellen Sperre wegen der Connector-Version gesperrt war oder die Zuordnung des Betreibers fehlt; im vorletzten Lauf steht ein Entzug ohne Auftrag aus | Eine Person genügt; der Rest wird nicht je Ressource gemeldet; nach der Stilllegung entsteht eine neue Ableitung; der Bereich bleibt belegt; je Grund: Der Connector gilt als brauchbar; `BINDING_ABANDONED` fehlt in der Outbox |
| SR-3 Voraussetzung fehlt | B, `PRV-CT-202` | Je eigener Lauf ohne manuelle Sperre, mit lebendem Bedarf, mit lebender Schutzmaßnahme, mit vorgelegter Nachfolgerin: `BINDING_IN_USE`, auditiert, nichts geändert | je Voraussetzung: Prüfung fehlt |
| SR-4 Laufend und Restore | B, `PRV-CT-202` | Auftrag in `IN_PROGRESS` und, eigener Lauf, nicht freigegebene Restore-Sperre: `WRITE_LOCKED`, auditiert | je Grund: Prüfung fehlt |
| SR-5 Rest geändert | B, `PRV-CT-202` | Der Rest ändert sich zwischen P1 und P2: `OBJECT_VERSION_CONFLICT`; danach bestätigt P2 als erste Person. Eigener Lauf, anderer Stand der Bindung: ebenso `OBJECT_VERSION_CONFLICT`. Die erste Bestätigung ändert `version` nicht. Nach P1 nennt der Rest P1 als `statedBy`, nach der Änderung niemanden | Die zweite Person bestätigt einen anderen Rest; `digest` lässt `desiredVersion` aus; `statedBy` überdauert die Änderung |
| SR-6 Zwei Personen | B, `PRV-CT-202`; Ende der Sperre als Zusatz nach `SPEC-675` Nr. 7 f) (3) | Zweimal P1: `FOUR_EYES_VIOLATION`. Eigener Lauf: P1 bestätigt, die Bindung wird erneut freigegeben und wieder gesperrt: P2 ist die erste Person, `false` | P1 zählt zweimal; die erste Bestätigung überdauert das Ende der Sperre |
| SR-7 Berechtigung | B, `PRV-CT-202`; unbekannte Bindung als Zusatz nach `SPEC-675` Nr. 7 f) (1) | `abandonBinding` ohne `BINDING_ABANDON`, auch mit `BINDING_RETIRE`, und `bindingRemainder` ohne `READ`: `ACCESS_DENIED`. Eine unbekannte Bindung und die eines anderen Mandanten ebenso. `causeCode` in anderer Form: `SCHEMA_VALIDATION_FAILED` | `BINDING_RETIRE` genügt; die Antwort verrät, dass die Bindung besteht; jede Form wird angenommen |
| SR-8 `iam` | I, `PRV-CT-202` | `abandonBinding` für eine Bindung von `iam`: `ACCESS_DENIED` für jeden Principal | Für `iam` zulässig |
| SR-9 Brauchbarer Connector | B, `PRV-CT-202` | Umsetzung eingebunden und zugelassen, Entzug in `RETRYABLE`: `BINDING_IN_USE`; ebenso, wenn die Quelle für Zulassungen allein `UNAVAILABLE` liefert. Eigener Lauf: Die gehaltene Antwort ist `DENIED`, die erneute Frage liefert `ADMITTED` bzw. `UNAVAILABLE`: `BINDING_IN_USE` | Ein ausführbarer Entzug hindert nicht; ein Ausfall der Quelle gilt als unbrauchbarer Connector; die gehaltene Antwort zählt statt der erneuten Frage |
| SR-10 In Quarantäne | B, `PRV-CT-202` | Umsetzung brauchbar, beide Entzüge in `QUARANTINED`: Stilllegung gelingt | Ein Entzug in `QUARANTINED` hindert auf Dauer |
| SR-11 Entzug ohne Auftrag | B, `PRV-CT-202` | Umsetzung brauchbar, je eigener Lauf: zurückgehaltener Entzug ohne Auftrag; `REMOVE` ohne Freigabe: `BINDING_IN_USE` | Allein Aufträge zählen |
| SR-12 Nach einem Neustart | B, `PRV-CT-202` | Neu gestartete Instanz vor ihrer ersten Übergabe im Mandanten: `BINDING_IN_USE` | Fehlende Übergabe gilt als unbrauchbarer Connector |
| SR-13 Grund ändert sich | B, `PRV-CT-202` | Der Grund wechselt zwischen P1 und P2: `OBJECT_VERSION_CONFLICT`. `ABANDONMENT_STATED` und `BINDING_ABANDONED` nennen Code, Grund und `causeCode`; `connectorReason` steht an keinem anderen Ereignis | Der Grund geht nicht in `digest` ein; er fehlt im Audit |
| SR-14 Gleichzeitiger Bedarf | B und P, `PRV-CT-202` | Beide Reihenfolgen: `BINDING_IN_USE` für die Stilllegung oder `BINDING_NOT_ACTIVE` für den Bedarf mit Rollback der fachlichen Änderung. Der Lauf ist nur gültig, wenn der Haltepunkt erreicht ist | Die Bindung ist nicht gesperrt: Ein Bedarf entsteht an einer stillgelegten Bindung |
| SR-15 Gleichzeitige Freigabe | P, `PRV-CT-202` | Gleichzeitig `approveBinding` einer koordinierten Bindung, beide Reihenfolgen: kein `40P01` | Bindung vor der Sperrzeile gesperrt |
| SR-16 Offene Übernahme | B, `PRV-CT-202` | Absicht beendet, kein `ADOPTED`, kein neuer Auftrag; das Ereignis zum Ende der Übernahme ohne `orderId` und `code` | Die Absicht bleibt offen; der Abbruch leitet neu ab |
| SR-17 Stillgelegt ist endgültig | B, Zusatz nach `SPEC-675` Nr. 7 f) (2) | Erneutes `abandonBinding` ohne belegten Bereich: `BINDING_NOT_ACTIVE`, auditiert | Zweite Stilllegung meldet erneut |
| SR-18 Was endet | B, Zusatz nach `SPEC-119` Nr. 3 und `SPEC-675` Nr. 7 f) (3) | Je Auftrag in `PENDING`, `RETRYABLE`, `QUARANTINED` und `HELD`: `DISCARDED`. Löschfreigabe und Stand je Inhalt sind beendet, `operations` jedes Auftrags ist leer, ein laufender Bestandslauf endet `INCOMPLETE`; der Eigentumsnachweis bleibt aufgezeichnet | je Gegenstand: Er bleibt bestehen bzw. der Nachweis ist gelöscht |
| SR-19 Ungeklärter Aufruf bis slice-698 | B, Übergangsfall ohne Kennung | Je eigener Lauf: ein Aufruf mit unbekanntem Ausgang: `BINDING_IN_USE`; `lateEffectsExcluded` wahr: `OPERATION_NOT_RELEASED`; je auditiert, nichts geändert | Stilllegung gelingt, und der Bereich ist trotz ungeklärtem Aufruf frei; die Angabe wird angenommen und nicht beachtet |
| SR-21 Weiter offen sichtbar | B, `PRV-CT-202` | Nach der Stilllegung ist `inSync` an beiden Ressourcen falsch, auch nach einem Neustart. Eigener Lauf: verwaist mit `REMOVE` ohne Freigabe, das letzte Lesen entsprach dem Sollzustand: danach ebenso falsch | `abandonBinding` setzt das Kennzeichen eines aufgegebenen Entzugs nicht; es gilt allein für Ressourcen mit Auftrag |
| SR-22 Nicht gesichertes Ziel | B, `PRV-CT-206`, Stilllegung | Der Entzug wartet mit `TRANSPORT_NOT_SECURED`, danach manuelle Sperre und eine Übernahme, die allein wegen ihr endet: `waitingSince` bleibt, `abandonBinding` gelingt mit zwei Personen, der Rest nennt den Grund. Eigener Lauf: Nach der Reparatur wartet er nicht mehr: `BINDING_IN_USE` | Wartender Entzug zählt als noch ausführbar; manuelle Sperre leert `waitingSince` |
| SR-23 Angehaltene Erweiterung | B, `PRV-CT-202`, angehaltene Erweiterung | Der dort genannte Aufbau mit einem Feld und `ALWAYS`: `holdExtensions`, dann entfällt der letzte Bedarf, Auftrag `HELD`. Nach `blockBinding` P1 `false`, P2 `true`: `RETIRED`, Auftrag `DISCARDED`, ein `REMOVAL_ABANDONED`, kein Schreibaufruf, der alte Wert steht im Ziel | Ausnahme fehlt |
| SR-24 Grund, Reihenfolge und Inhalt | B, `PRV-CT-202`, angehaltene Erweiterung; ohne Auftrag als Zusatz nach `SPEC-675` Nr. 7 f) (2) | Je eigener Lauf wie SR-23: erst `blockBinding`, dann entfällt der Bedarf; allein `CONFIRMATION_DUE`; statt des Felds ein Mitglied mit `memberRemovalGrants = ALWAYS`; ohne Vollständigkeitsbeleg, also kein Auftrag zur Entfernung | Ausnahme hängt am Zustand `HELD`; allein die gesetzte Sperre zählt; Ausnahme gilt nur für Feldwerte; sie verlangt einen Auftrag |
| SR-25 Ohne Grund | B, `PRV-CT-202`, angehaltene Erweiterung | Je eigener Lauf: kein Grund nach `SPEC-677` Nr. 6; `releaseExtensions` zwischen P1 und P2: `BINDING_IN_USE`, auditiert, nichts geändert | Ausnahme gilt ohne Grund; zweiter Aufruf prüft den Grund nicht neu |
| SR-26 Anderer Entzug hindert | B, `PRV-CT-202`, angehaltene Erweiterung; `DISABLE` als Zusatz nach `SPEC-675` Nr. 7 f) (2) | Unter `holdExtensions`, je eigener Lauf: daneben ein Mitglied mit `NEVER`, Auftrag in `RETRYABLE`; Fachdomäne mit `RestoreHold`, ein gemischter Auftrag entfernt das Feld und ein Mitglied mit `NEVER`; ein letztes Mitglied mit `LAST`, Auftrag in `HELD`, auch wenn der Test danach im Ziel ein weiteres hinzufügt; `absenceGrants` mit `REMOVE` und mit `DISABLE` ohne Löschfreigabe: `BINDING_IN_USE`. Nach `KEEP` ist die Stilllegung zulässig | Ausnahme gilt der ganzen Ressource; sie gilt dem ganzen Auftrag; `LAST` zählt wie `ALWAYS`; Löschen bzw. Deaktivieren bei `absenceGrants` ist ausgenommen |
| SR-27 Nicht lesbares Ziel | B, `PRV-CT-220`, Stilllegung mit Rest | Das Ziel verschweigt den Inhalt, der Auftrag des Entzugs steht in `QUARANTINED`: `bindingRemainder` nennt den Entzug; unter der manuellen Sperre legen zwei Personen die Bindung still. Eigener Lauf ohne Nachweis `PTC-CT-36`: ebenso | Entzug fehlt im Rest; ein Entzug in `QUARANTINED` hindert die Stilllegung; ohne Nachweis `BINDING_IN_USE` |
| SR-28 Nicht belegt gespeichert | B, `PRV-CT-221`, Stilllegung; Rest als Zusatz nach `SPEC-675` Nr. 7 f) (2) | Der Entzug wartet mit `NOT_PERSISTED`, das Quellobjekt ist gelöscht, die Bindung wird manuell gesperrt, eine weitere Übernahme folgt; zwei Personen legen mit Rest still: Bindung `RETIRED`, Auftrag `DISCARDED`, der aufgegebene Entzug gemeldet, danach keine Angabe der Ressource mehr. `retireBinding` vorher: `BINDING_IN_USE` | Der wartende Entzug gilt als noch ausführbar |
| SR-29 Zeiten beim fremden Ende | B, `PRV-CT-228`, Fremdes Ende | Die Stilllegung verwirft den Auftrag während eines `read` in `RECONCILING`; der Worker kehrt danach zurück: `closedAt` ist der Zeitpunkt der Stilllegung, `timesComplete` falsch, und keine Angabe ändert sich mehr. Die Angaben baut [slice-810](slice-810-zeiten-eines-auftrags-in-der-lesesicht.md) | `timesComplete` wird allein bei der Übernahme falsch; die späte Rückkehr schreibt Zeiten |
| SR-20 Löschumfang | B, `PRV-CT-203` | Das Quellobjekt wird nach der Stilllegung gelöscht: Ressource, `externalKey` und Eigentumsnachweis entfallen sofort, auch ohne Vollständigkeitsbeleg | Der aufgegebene Entzug gilt als ausstehend; Angaben bleiben an der stillgelegten Bindung |
| NP-10, Teil Stilllegen: nicht lesbarer Auftrag | B, `PRV-CT-229` (14), Herkunft [slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md) | Nicht lesbarer Auftrag in `IN_PROGRESS`: Vor Ablauf seiner Lease ist die Stilllegung `WRITE_LOCKED`, danach hindert er sie nicht mehr und ist mit ihr `DISCARDED` | `IN_PROGRESS` sperrt auf Dauer |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-675` Nr. 7 f): außer für `iam`; `BINDING_ABANDON`; kein Zugriff auf das Ziel | SR-8; SR-7; SR-2 |
| (1) Rest, `digest`, Grund, `ACCESS_DENIED` | SR-1; SR-5, SR-13; SR-1, SR-13; SR-7 |
| (1) `areaHeld`, `areaUntil`, Aufrufe im Rest | [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) (BB-1, BB-2) |
| (2) Abweisungen | SR-17; SR-5; SR-4; SR-3, SR-9, SR-11; SR-6 |
| (2) „Noch ausführbar“ und „brauchbar“; Antwort `DENIED` auf die erneute Frage | SR-9 bis SR-12; SR-2 |
| (2) Entzug hinter einem ungeklärten Aufruf | [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) (BB-1) |
| (2) Ausnahme: Entfernen mit `ALWAYS`, solange ein Grund besteht; mit und ohne Auftrag, auch unter der manuellen Sperre | SR-23, SR-24; SR-25 |
| (2) Jeder andere ausstehende Entzug hindert weiter: dieselbe Ressource, derselbe Auftrag, `LAST`, `DISABLE`, `REMOVE` | SR-26 |
| (3) Erste und zweite Bestätigung; Wirkung in einer Transaktion | SR-2, SR-5, SR-6; SR-14, SR-16, SR-18 |
| (3) Kennzeichen eines aufgegebenen Entzugs, `inSync` bleibt falsch (`SPEC-677` Nr. 7 a)) | SR-21 |
| (3) `RestoreNotice`; Bestätigung an einer stillgelegten Bindung | [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) (BB-17; BB-13) |
| (4), (5) | [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) |
| `SPEC-675` Nr. 3 d): Sperrzeile vor der Zielbindung | SR-15 |
| `SPEC-675` Nr. 5: `ActorRecord` je erster Bestätigung | [slice-694](slice-694-personenvergleich-der-provisionierungsbibliothek.md) (PV-14, PV-15) |
| `SPEC-119` Nr. 3: Übergänge nach `DISCARDED` | SR-18; `RECONCILING` [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) (BB-16) |
| `SPEC-679` Nr. 2: Ereignisse, Meldung, `connectorReason` | SR-2, SR-13, SR-16; `LATE_EFFECTS_EXCLUDED` [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) (BB-11) |
| `SPEC-679` Nr. 4 e) ohne ungeklärten Aufruf | SR-20 |
| `SPEC-681`: `BINDING_IN_USE`, `WRITE_LOCKED`, `FOUR_EYES_VIOLATION` | SR-3, SR-9; SR-4; SR-6 |
| `SEC-538`: Voraussetzungen und Nachweis; Bereich | SR-2 bis SR-13; [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) |
| Fitness Function [ADR-0207](../../adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md): `PRV-CT-202` in `make contract-test`; `make port-signaturen-check` | SR-1 bis SR-16 und SR-21, der Lauf liest den Bericht aus `make test`; zwei Teilfälle BB-1; Signaturstand nach §2 |
| Fitness Function [ADR-0218](../../adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md), `make contract-test` | `PRV-CT-202`: SR-23 bis SR-26; `PRV-CT-94`: [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md) |
| `SPEC-674` Nr. 3, Zeiten eines Auftrags: Ende einer Bearbeitung ohne das Ergebnis ihres Workers | SR-29; übrige Sätze [slice-810](slice-810-zeiten-eines-auftrags-in-der-lesesicht.md) |
| `PRV-CT-221`, „Stilllegung“ ([ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md)) | SR-28; Fitness Function: [slice-778](slice-778-auf-dauerhafte-speicherung-im-ziel-warten.md) |
| `SPEC-678` Nr. 1, „Belegtes Leserecht“ ([ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md)) | SR-27 für die Stilllegung; Fitness Function: [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) und die dort genannten Slices |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Bindung | nicht gesperrt · manuell gesperrt · mit vorgelegter Nachfolgerin · `RETIRED`; von `iam` |
| Connector | fehlt · nicht zugelassen · ohne Nachweis · ohne `PTC-CT-36` · Ziel verschweigt Inhalt · brauchbar · Quelle `UNAVAILABLE` · vor der ersten Übergabe |
| Offenes | lebender Bedarf · Schutzmaßnahme · Entzug mit · ohne Auftrag · Übernahme · Bestandslauf; Auftrag je Zustand |
| Wirkung des Entfernens | `NEVER` · `LAST` · `ALWAYS`, Feldwert · Mitglied; allein · neben einem anderen in derselben Ressource · im selben Auftrag; `REMOVE` · `DISABLE` bei `absenceGrants` |
| Grund des Zurückhaltens | keiner · gesetzte Sperre · `CONFIRMATION_DUE` · Ende zwischen den Bestätigungen; vor · nach der manuellen Sperre; Restore-Sperre: SR-4 |
| Zwischen den Bestätigungen | nichts · Rest · Grund · Stand der Bindung geändert · Sperre beendet; dieselbe · andere Person |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat SR-1 bis SR-29 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. SR-27 bis SR-29 sind noch ungeprüft.

**Start** (`next` → `in-progress`): [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md) liegt in `done/`.
Kein Slice in `in-progress/` nennt in §3 `blf-provisioning` oder `open-iam-provisioning`, und der Operator hat den Bau
freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md) beginnt;
kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Voraussetzungen und Stilllegung gehen nicht in einem Review
  durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten. Im ersten Teil laufen alle Prüfungen und die erste
  Bestätigung; der Aufruf, der `true` lieferte, ist bis zum zweiten Teil `OPERATION_NOT_RELEASED`. SR-10, der Teil von
  SR-13 zu `BINDING_ABANDONED` und der Lauf nach `KEEP` aus SR-26 gehören zum zweiten Teil.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Nach der Stilllegung können im Ziel Rechte stehen bleiben; die Entscheidung nimmt das an, ebenso einen alten Wert,
  dessen engeren Nachfolger das Ziel abgewiesen hat. Meldung und Dokumentation nennen es. — **Ausgang:** bei der
  Closure.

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
