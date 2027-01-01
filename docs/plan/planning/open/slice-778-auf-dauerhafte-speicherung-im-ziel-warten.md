# Slice slice-778: Auf dauerhafte Speicherung im Ziel warten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h),
Boundary (dauerhafte Speicherung) · [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md)

**Berührte Spec-Stellen:** `SPEC-677` Nr. 4 „Dauerhaft“ und Nr. 7 a) · `SPEC-678` Nr. 1 und Nr. 2 · `SPEC-674` Nr. 3 ·
`SPEC-675` Nr. 5 (Lesen offener Aufträge) · `SPEC-679` Nr. 2 · `SPEC-681` · `SPEC-1004` · `SPEC-682` (`PRV-CT-221` ohne
„Nach `VERIFIED`“, „Stilllegung“ und `iam`, `PTC-CT-37`) · `SPEC-057` (`SEC-541`), `SPEC-113` (`THR-520`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-25.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Kann ein Ziel eine Änderung durch einen Neustart verlieren, gilt sie erst als erledigt, wenn belegt ist, dass
sie gespeichert ist. Bis dahin wartet der Auftrag, wird gemeldet und sendet erneut, was ein Neustart zurücknimmt, ohne
Entscheidung einer Person.

**Herkunft:** am 2026-12-25 mit dem Lastenheft 0.135.0 und
[ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md) angelegt. Er baut auf dem Warten aus
[slice-688](slice-688-warten-auf-ein-belegtes-ziel.md) auf und folgt
[slice-721](slice-721-warten-auf-ein-nicht-gesichertes-ziel.md), das dasselbe Warten ändert. Er ist kein Teil des
bisherigen [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der Operator hat den Bau
nicht freigegeben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Typ `Persistence` an `FOUND`, `ABSENT` und `InventoryItem` —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md); bis hierher gilt der
  Übergangsfall in slice-541.
- Stilllegung mit wartendem Entzug — [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-28); erst dort gibt
  es sie.
- Bestandsaufnahme zu einem älteren Stand nach `VERIFIED` —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-34).
- `iam` nennt immer `PERSISTED` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-75); was
  für seine Ziele gilt, klärt [slice-779](slice-779-dauerhafte-speicherung-in-iam-zielen-festlegen.md).
- Lesesicht — [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md).
- Ein Connector zu einem echten Ziel — er liegt bei der Fachdomäne; hier entsteht der Vertragsfall, gegen den er läuft.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Warten:** Auftrag, Zähler, Meldung, Metrik und erneutes Senden; DS-1 bis DS-11 sind grün, ihre Mutationen rot.
- [ ] **Nachweis am Connector:** DS-12 bis DS-18 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Connector-Dokumentation nennt, was als Beleg der Speicherung zählt und dass der Connector
      nichts Fremdes mitspeichert; die Betriebsdokumentation nennt Meldung, Metrik, Alarm und Eingriff.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-688 und slice-721 bleiben grün, ebenso alle früheren Teile. Den Übergangsfall
      „Dauerhafte Speicherung bis slice-778“ aus slice-541 ersetzt DS-1; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/` <!-- d-check:ignore (geplante Datei) --> | update | Warten mit `NOT_PERSISTED`, Meldung `CHANGE_NOT_PERSISTED`, erneutes Senden nach einem Verlust, Folge eines fehlenden `PTC-CT-37`; `NOT_PERSISTED` als vorbehaltener Grund |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-221` ohne „Stilllegung“, „Nach `VERIFIED`“ und `iam` |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-37`; der Fake-Connector führt einen wirksamen und einen gespeicherten Stand und lässt sich hart neu starten |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

Träger ist der Vertragslauf mit Beispiel-Fachdomäne und Fake-Connector in `make contract-test`; steuerbare Uhr, Jitter
fest. Aufbau und Arten der Aufträge nennt `PRV-CT-221` in `SPEC-682`.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| DS-1 Warten | `PRV-CT-221`, Warten | Je Art, je mit `TRANSIENT` und `UNDETERMINED`: ein Schreibaufruf, danach `RETRYABLE` mit `NOT_PERSISTED`, Zähler gleich, nie `VERIFIED` oder `QUARANTINED` | `TRANSIENT` gilt als `VERIFIED`; `UNDETERMINED` ebenso; Warten zählt; Schreiben je Übernahme |
| DS-2 Meldung | `PRV-CT-221`, Warten | Nach mehr als 300 s je Auftrag einmal `CHANGE_NOT_PERSISTED`, kein `PROTECTIVE_MEASURE_BLOCKED`; `SPEC-1004` zeigt das Alter | Meldung entfällt; als blockierte Schutzmaßnahme gemeldet |
| DS-3 Gespeichert | `PRV-CT-221`, Gespeichert | `VERIFIED` ohne Schreibaufruf und ohne Entscheidung, `waitingSince` leer, Metrik 0 | Erneutes Senden vor `VERIFIED` |
| DS-4 Neustart | `PRV-CT-221`, Neustart | 30 Minuten nicht lesbar: Zähler und `waitingSince` gleich; spätestens 300 s nach der Rückkehr erneut gesendet, ohne `DriftHandler` | Unlesbares Ziel während des Wartens zählt als lesende Wiederholung; verlorene Anlage gilt als Abweichung |
| DS-5 Viele Neustarts | `PRV-CT-221`, Neustart | Mehr als `PROVISIONING_MAX_ATTEMPTS`: ebenso | Zähler beginnen nach einem Verlust nicht neu |
| DS-6 Abgrenzung | `PRV-CT-221`, Abgrenzung | Unlesbar vor dem ersten Warten: `readRetries` steigt, nach der Höchstzahl `QUARANTINED` | Jedes unlesbare Ziel wartet ohne Zähler |
| DS-7 Kurz verzögert | `PRV-CT-221`, Kurz verzögert | `PERSISTED` nach 5 s: `VERIFIED`, keine Meldung | Meldung mit dem ersten Warten |
| DS-8 Schon erfüllt | `PRV-CT-221`, Schon erfüllt | Inhalt fehlt beim ersten Lesen, `TRANSIENT`: kein Schreibaufruf, nicht `VERIFIED` | Regel gilt allein nach eigenem Schreiben |
| DS-9 Überholt | `PRV-CT-221`, Überholt | Neue Sollversion beginnt sofort | Wartender Auftrag steht in `RECONCILING` |
| DS-10 Ohne Nachweis | `PRV-CT-221`, Ohne Nachweis | `PERSISTED` ohne `PTC-CT-37`: wie `UNDETERMINED` | Angabe ohne Nachweis zählt |
| DS-11 Reihenfolge | Zusatz nach `SPEC-677` Nr. 1 | Entzug wartet: Der erweiternde Auftrag derselben Sollversion sendet nichts; nach `PERSISTED` läuft er | Erweiternder beginnt nach dem Schreiben des Entzugs |
| DS-12 Harter Neustart | `PTC-CT-37` (a) | Dasselbe Lesen zeigt danach dasselbe | Connector nennt `PERSISTED` vor dem Speichern |
| DS-13 Nicht gespeichert | `PTC-CT-37` (b), (c) | Bis zum Speichern nie `PERSISTED` | `PERSISTED` allein wegen der Schreibbestätigung; allein wegen der jetzt richtigen Einstellung |
| DS-14 Abweichung | `PTC-CT-37` (d) | `TRANSIENT`, übrige Angaben zeigen den wirksamen Stand | Connector zeigt den gespeicherten Stand als wirksam |
| DS-15 Ohne Leserecht | `PTC-CT-37` (e) | Nie `PERSISTED` | Verschwiegener Inhalt gilt als gleich |
| DS-16 Scheitern und Fremdes | `PTC-CT-37` (f), (g) | Nie `PERSISTED` für nicht Gespeichertes; kein Aufruf speichert allein dafür Fremdes mit | Connector speichert selbst |
| DS-17 Vorbehaltener Grund | Zusatz nach `SPEC-678` Nr. 2 | `reasonCodes` nennt `NOT_PERSISTED`: `CONNECTOR_CONFIGURATION_INVALID` | Der Connector darf den Grund selbst nennen |
| DS-18 Ziel eines Anbieters | `PTC-CT-37` (a), `notApplicable` | Mit dokumentierter Zusage besteht der Nachweis; ohne sie nie `PERSISTED` | `notApplicable` ohne Zusage zählt als bestanden |

**Satztabelle:**

| Stelle | Ausgang |
|---|---|
| `SPEC-677` Nr. 4 „Dauerhaft“: Warten, Meldung, Ende, erneutes Senden, Überholen | DS-1; DS-2, DS-7; DS-3; DS-4 bis DS-6; DS-9 |
| `SPEC-677` Nr. 1: Erweiterung nach dem Entzug | DS-11 |
| `SPEC-677` Nr. 7 a): allein `PERSISTED` bestätigt einen Inhalt | [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-35) |
| `SPEC-678` Nr. 1 „Dauerhaft gespeicherter Stand“; Nr. 2 (vorbehaltener Grund) | DS-12 bis DS-16, DS-18; DS-17 |
| `SPEC-675` Nr. 5: `NOT_PERSISTED` in `openOrders` | [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) |
| `SPEC-679` Nr. 2, `SPEC-1004` | DS-2, DS-3 |
| `PRV-CT-221`, „Nach `VERIFIED`“ · „Stilllegung“ · `iam` | [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-34) · [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-28) · [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-75) |
| `SEC-541`, `THR-520` | DS-1, DS-2, DS-4 und DS-12 bis DS-18; für `iam`: [slice-779](slice-779-dauerhafte-speicherung-in-iam-zielen-festlegen.md) |
| Kriterium „Boundary (dauerhafte Speicherung)“ | DS-1 bis DS-10 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „`TRANSIENT` oder `UNDETERMINED` gilt als `VERIFIED`“ (`make contract-test`) | DS-1 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Warten zählt als Versuch oder endet in `QUARANTINED`“ (`make contract-test`) | DS-1 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Beim Warten wird jedes Mal geschrieben“ (`make contract-test`) | DS-1 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Zurückgekehrter Inhalt wird nicht erneut entzogen“ (`make contract-test`) | DS-4 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Unlesbares Ziel während des Wartens zählt als lesende Wiederholung“ (`make contract-test`) | DS-4 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Zähler beginnen nach einem Verlust nicht neu“ (`make contract-test`) | DS-5 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Verlorene Anlage gilt als Abweichung“ (`make contract-test`) | DS-4 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Angabe ohne Nachweis `PTC-CT-37` zählt“ (`make contract-test`) | DS-10 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Connector nennt `PERSISTED` allein wegen der Schreibbestätigung; wegen der jetzt richtigen Einstellung“ (`make contract-test`) | DS-13 |
| Fitness Function [ADR-0230](../../adr/0230-aenderung-uebersteht-neustart-des-ziels.md): „Verschwiegener Inhalt im gespeicherten Stand gilt als gleich“ (`make contract-test`) | DS-15 |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Angabe des Lesens | `PERSISTED` · `TRANSIENT` · `UNDETERMINED`; mit · ohne Nachweis `PTC-CT-37` |
| Auftrag | Entzug · Erweiterung · Anlage · `DELETE` · Schutzmaßnahme; schon erfüllt · nach eigenem Schreiben |
| Ziel | speichert · nicht · später; Neustart keiner · einer · viele; nicht lesbar vor · während des Wartens |
| Ende des Wartens | gespeichert · verloren und erneut gesendet · überholt |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat DS-1 bis DS-18 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-721](slice-721-warten-auf-ein-nicht-gesichertes-ziel.md) liegt in `done/`,
damit auch [slice-688](slice-688-warten-auf-ein-belegtes-ziel.md). Kein Slice in `in-progress/` nennt in §3
`blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
beginnt, und vor [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md); kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): DS-12 bis DS-18 bilden den eigenen Slice „Nachweis am
  Connector“.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Speichert ein Ziel nie von selbst, wartet jeder Auftrag, bis der Betreiber handelt. Meldung und Metrik zeigen es, die
  Dokumentation nennt den Eingriff. — **Ausgang:** bei der Closure.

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
