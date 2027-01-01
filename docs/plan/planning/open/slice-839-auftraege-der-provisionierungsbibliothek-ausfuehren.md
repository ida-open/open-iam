# Slice slice-839: Aufträge der Provisionierungsbibliothek ausführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) a), b), d) bis i)
· [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen),
[LH-FA-61](../../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) d), k),
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (Anlage nur mit Nachweis),
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (Zusammenführung und Leeren)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 2 und Nr. 3, `SPEC-675` Nr. 3 und Nr. 5, `SPEC-676` Nr. 2, `SPEC-677` bis
`SPEC-679`, `SPEC-681`, `SPEC-682` (darin `PRV-CT-225`, Zusammenführung und Leeren, und `PRV-CT-229` (1), (2), (4) und
(8), nicht lesbarer Auftrag) · `SPEC-119` Nr. 3 · `SPEC-013`, `SPEC-164`, `SPEC-210` (Lease) · `SPEC-279` Nr. 2 b) ·
`SPEC-301` Nr. 1 f) und Nr. 6 a) · `SPEC-428` Nr. 1 · `SPEC-486` · `SPEC-531` Nr. 4 (`BGW-SC-10`) · `SPEC-532` ·
`SPEC-1016` · `ARC-043`, `ARC-222`, `ARC-223`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Bibliothek führt die Aufträge einer Fachdomäne aus: Ein Worker übernimmt sie, liest das Ziel, schreibt
nur, was geschuldet ist, verifiziert durch Lesen und stellt Unklares in Quarantäne, über das ein Berechtigter
entscheidet.

**Herkunft:** der zweite von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2027-01-01 abgetrennt, weil er
für ein Review zu groß war ([Plan-Review](../../../reviews/2027-01-01-slice-541-plan-review.md), F-2). Bindung, Bedarf
und Auftrag in `PENDING` liefert slice-541. Die Kennungen der Zellen sind unverändert.

**Zwei Umsetzungen im Übergang:** Bis [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) führt
`open-iam-provisioning` seine Aufträge selbst aus. Beide verwalten nie dasselbe Ziel: Keine Komposition mit `iam` bindet
die Bibliothek ein (G-4, slice-541), und ohne Quelle für Zugangsdaten schreibt die Bibliothek nirgends (G-1).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Port-Modul mit `DomainProvisioningPort`, Vorlage und Freigabe einer Bindung, `checkBindings`, Erfassung und
  Zusammenführung des Bedarfs, `OrderStore`, gemeinsamer Commit — geliefert mit slice-541.
- `TargetConnector`, seine Typen und der Connector-Vertrag am Fake-Connector — geliefert mit
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md).
- Was slice-541 §1 einem späteren Teil zuweist, liegt auch hier dort; die Begründungen gelten unverändert. Für die
  Ausführung sind das vor allem die folgenden Punkte.
- Stabile Kennung, `PTC-CT-23` und `PTC-CT-24` —
  [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md), der unmittelbar folgt.
- Situationsklassifikation, letzter Bedarf und Erstübernahme —
  [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md).
- Restore-Sperre, `HELD`, jede Fortsetzung nach unbekanntem Ausgang und die Frist nach der Übernahme eines hängenden
  Aufrufs (ZL-4) — [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md).
- Folge, Zähler, Grund und Wartezeit je Ergebnis eines Zielaufrufs —
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md).
- Zu kurzer Rest der Lease, Prüfung der Zeitgrenzen beim Start, Meldung einer verlorenen Lease (ZL-5, ZL-7, ZL-9, ZL-10,
  ZL-12) — [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md).
- Vorlage und Rückführung einer Abweichung — [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md). Bis
  dahin steht eine Abweichung im Audit, und nichts wird zurückgeführt.
- Jedes Löschen im Ziel — [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md).
- Ungeklärter Aufruf eines überholten Auftrags (`PRV-CT-209`) — slice-674; kein Aufgeben durch `RESUME` —
  [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md); `FIELD_NOT_MANAGED` —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Zugangsdaten einer Fachdomäne außer `iam` — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md); bis dahin
  läuft allein der Fake-Connector im Test.

## 2. Definition of Done

### Liefer-Punkte

- [ ] **Ausführung:** `blf-provisioning` führt fällige Aufträge über die Schleife aus, mit Lease, Vorab-Abgleich, Anlage
      nur mit Nachweis, Verifikation, Stand je Inhalt und Quarantäne; die Zellen in §3 sind grün, ihre Mutationen rot.
- [ ] **Entscheidung und Grenzen:** WE-1 bis WE-6, NP-1 bis NP-4, NP-7, NP-8, G-1 bis G-3 und die Übergangsfälle sind
      grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt den Ablauf eines Auftrags, die Entscheidung über einen Auftrag
      in Quarantäne, dass `RESUME` einen überholten Auftrag beendet, und die nicht lesbare Zeile; der Hinweis aus
      slice-541, dass kein Auftrag ausgeführt wird, entfällt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand der Bibliothek: Die Fälle aus slice-541 bleiben grün. Den Übergangsfall „Kein Zielaufruf bis slice-839“
      ersetzt „Schleife führt aus“; „Fall → Ziel“ nennt ihn (`make umzugsbilanz`).
- [ ] Spec-Review der Festlegungen nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) liegt vor dem
      ersten Code-Commit vor; ein Review einer übernommenen ADR zählt für deren Stellen.
- [ ] Bestand: Die Vertrags-, Integrations- und E2E-Fälle von `iam` laufen unverändert.
- [ ] Der Slice ändert Start und Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
      `make e2e-embedded`; die Läufe an der Closure bleiben geschuldet.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen, `open-iam-api` unverändert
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

Die Bauform folgt der tatsächlichen Modulstruktur nach `SPEC-674`; ändert sie sich, zieht derselbe Commit die Tabelle
nach.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/`, `tools/repo/ports/signaturstand.txt` | update | `ProvisioningOrderDecisionPort` |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` | update | nur Codes der Ausführung aus `SPEC-681`, die slice-824 und slice-541 nicht anlegen |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Auftrag, Lease und ihr Verlängern, Prüfungen je Schreibaufruf, Vorab-Abgleich, Verifikation, Quarantäne |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DesiredStateRecorderImpl.kt` <!-- d-check:ignore (geplante Datei) --> | update | Stand je Inhalt als Grundlage der Operationen |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ResourceOwnership.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Stabile Kennung und lokaler Beleg der eigenen Anlage |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/adapter/driving/DomainProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Schleife über `BackgroundWorkPort` (`SPEC-279` Nr. 2 b), `SPEC-674` Nr. 2) |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Lease, Stand je Inhalt, Beleg der eigenen Anlage und Schreibsperre, soweit slice-541 sie nicht anlegt |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Work.kt` | update | Arbeit `DOMAIN_PROVISIONING_ORDER` (`SPEC-486`) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-01`, `PRV-CT-02` (Anlage), `PRV-CT-03`, `PRV-CT-05`, `PRV-CT-11`, `PRV-CT-13`, `PRV-CT-14`, `PRV-CT-18`, `PRV-CT-21` bis `PRV-CT-24`, `PRV-CT-26`, `PRV-CT-29`, `PRV-CT-37` bis `PRV-CT-39`, `PRV-CT-98` bis `PRV-CT-100`, `PRV-CT-114`, `PRV-CT-141` (Art `target`), `PRV-CT-204` (Session), `PRV-CT-209`, `PRV-CT-225` (Zusammenführung, Leeren), `PRV-CT-229` (1), (2), (4) und (8), je mit den Teilfällen der Zellen unten; `PRV-CT-37` ohne die Konfiguration (slice-663); dazu die Übergangsfälle; der Nachweis für `CREATE` als Zusatz nach `SPEC-678` Nr. 1 |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningDomainFixture.kt` <!-- d-check:ignore (geplante Datei) --> | update | Testquelle der Zugangsdaten; nicht lesbare Zeile für NP-1 bis NP-4, NP-7 und NP-8 |
| Connector-Vertrag und Fake-Connector aus slice-824 | update | nur wenn die Bibliothek eine Ausprägung des Fake-Connectors braucht, die dort fehlt; die Fälle bleiben |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/BackgroundWorkScenarios.kt` und sein Lauf gegen `blf-provisioning` | update | `BGW-SC` für `DOMAIN_PROVISIONING_ORDER` (`SPEC-486` Nr. 4) |
| `.a-check.yml`, `tools/repo/architecture/beispiele/`, `harness/sensors/architecture-check.md` | update | `adapter.driving` von `blf-provisioning` als Zone mit Verbotsliste (`ARCH-NEG-23`); rotes Beispiel zu G-3; Beispiele nach `SPEC-082` |
| `harness/README.md` §Sensors, `harness/sensors/contract-test.md` | update | neue Fälle in `make contract-test` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/auftraege-und-warteschlangen.md` | update | dritter Liefer-Punkt; Text zur nicht lesbaren Zeile aus slice-838 §3 |
| `docs/developer/auftraege-und-warteschlangen.md`, `docs/user/eigenen-adapter-schreiben.md` | update | Arbeit der Bibliothek, wartender Auftrag bei gesperrter Bindung, Bindung der Schleife |
| `spec/specification.md`, `spec/architecture.md` | update | nur wenn der Bau eine Festlegung präzisiert, mit Historie-Zeile |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Träger:** B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, V eine
Prüfung am Quelltext oder Build. Fälle binden Quelle und Schleife allein im Test.

**Anlage nur mit Nachweis:** Schon hier sendet die Bibliothek `CREATE` allein, wenn die Umsetzung `PTC-CT-22` für die
Klasse bestanden hat. Es gibt keinen Stand, in dem eine Anlage ohne diesen Nachweis läuft. Den zweiten Nachweis für
`CREATE` (`PTC-CT-24`) und den für jede andere Operation (`PTC-CT-23`) verlangt slice-681, der unmittelbar folgt; bis
dahin läuft allein der Fake-Connector im Test (G-1 bis G-4).

**Übergänge:** Bis slice-673 gilt eine Änderung am Inhalt eines geführten Bedarfs als belegt, ein ganz entfallener
Bedarf löst keine Entfernung aus. Bis slice-674 endet ein Auftrag nach unbekanntem Ausgang in `QUARANTINED`, und die
Schreibsperre bleibt. Bis slice-678 fragt der Connector schon vor jedem schreibenden Zielaufruf; ein Ergebnis, dessen
Folge erst dort gebaut wird, endet in `QUARANTINED`. Bis slice-666 ändert das Löschen eines Quellobjekts nichts, und bis
slice-676 bleibt ein verworfener Entzug geschuldet. Wo ein Übergangsfall von der Spezifikation abweicht, ist das
zulässig, weil G-1 bis G-4 jedes Zielsystem ausschließen. Den genannten Slice nennt je Zeile die Zelle; er ersetzt den
Fall.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Klassifikation bis slice-673 | B, Übergangsfall ohne Kennung | Je eigener Lauf: (1) Ein Bedarf entfällt ganz: Sein Inhalt bleibt im Ziel, kein Auftrag entfernt ihn, der Befund ist gemeldet, und noch nicht Gesendetes davon wird nicht gesendet. (2) Der Vorab-Abgleich zeigt weder das eigene Objekt noch belegte Abwesenheit: `QUARANTINED` ohne Schreibaufruf | (1) Entfernung gesendet; Meldung fehlt. (2) Nicht lesbar gilt als abwesend: `CREATE` |
| Stabile Kennung bis slice-681 | B, Übergangsfall ohne Kennung | Klasse mit `identityField`, Umsetzung mit `PTC-CT-22` und ohne `PTC-CT-23` und `PTC-CT-24`: Anlage und Änderung laufen, `targetIdentity` ist in jeder `WriteOperation` leer | `CREATE` läuft auch ohne `PTC-CT-22`; eine nicht verglichene Kennung steht in `targetIdentity` |
| Nicht nachgewiesene Operationen bis slice-684 | B, Übergangsfall ohne Kennung | Umsetzung ohne Nachweis für `CREATE`, die Liste `unprovenOperations` ist leer (slice-541): Die Freigabe gelingt, `CREATE` endet ohne Aufruf `QUARANTINED`. Kommt der Nachweis hinzu, läuft es nach einer neuen Initialisierung und `RESUME` ohne neue Freigabe | `CREATE` ohne Nachweis gesendet |
| Versionswechsel bis slice-685 | B, Übergangsfall ohne Kennung | Nach der Freigabe einer anderen Version zeigt diese das eigene Objekt nicht: Ein offener Entzug ist ohne Aufruf `VERIFIED` | Der Entzug bleibt offen, oder ein Aufruf wird gesendet |
| Bestätigter Stand bis slice-693 | B, Übergangsfall ohne Kennung | `confirmedState` ist in jeder `WriteOperation` leer | Eine Operation trägt einen Stand, den niemand bestätigt hat |
| Aktivsein bis slice-673 | B, Übergangsfall ohne Kennung | Je eigener Lauf liefert `read` `active` falsch und kein `active`: weder `ENABLE` noch `DISABLE` gesendet, der Auftrag wird am übrigen Inhalt verifiziert | `ENABLE` gesendet; der Auftrag wartet auf `active` |
| Unbekannter Ausgang bis slice-674 | B, Übergangsfall ohne Kennung | Je eigener Lauf: Antwort `UNKNOWN`; Worker endet nach dem Senden ohne Ergebnis, danach Ablauf der Lease: Der Auftrag endet `QUARANTINED`, die Schreibsperre bleibt nach vorgestellter Uhr, Neustart und `decide`, und kein Auftrag der Ressource schreibt, auch kein Entzug | Aufruf wiederholt; Sperre endet mit der Quarantäne oder durch `decide`; gesendeter Aufruf ohne Ergebnis gilt als nicht gesendet |
| Ausgang eines Zielaufrufs bis slice-678 | B, Übergangsfall ohne Kennung | Je eigener Lauf: `ALREADY_PRESENT`; `STOPPED` ohne `STOP`, auch mit Grund und Wartezeit; Ausnahme aus `apply`; Ergebnis mit `reasonCode` oder `retryAfter`; jedes Ergebnis ohne `PROCEED` außer `STOPPED` nach `STOP`: `QUARANTINED`, nie `VERIFIED`; der Grund steht weder am Auftrag noch im Audit. Nach einer Ausnahme mit `PROCEED` bleibt außerdem die Schreibsperre wie nach `UNKNOWN`. | `ALREADY_PRESENT` gilt als Erfolg; Grund gespeichert; Ausnahme nach `PROCEED` lässt die Ressource ohne Schreibsperre. |
| Rest der Lease und Startprüfung bis slice-716 | B, Übergangsfall ohne Kennung | `apply` liest 270 s: Die Bibliothek prüft den Rest nicht, `PROCEED` verlängert, der Aufruf wird gesendet und 60 s zurückgehalten; Worker 2 erhält den Auftrag währenddessen nicht. Eine `ConnectorBinding`, deren Summe gleich der Lease ist, startet. In slice-716 ersetzen ZL-5 und ZG-7 den Fall | `PROCEED` verlängert nicht: Worker 2 übernimmt nach 300 s |
| Kein Löschen im Ziel bis slice-666 | B, Übergangsfall ohne Kennung | Nach den abgewiesenen Freigaben aus „Löschfreigabe bis slice-666“ (slice-541) laufen alle fälligen Aufträge: Der Fake-Connector zeichnet kein `DELETE` auf, auch bei freigegebener Operation | `DELETE` ohne Löschfreigabe gesendet |
| Gelöschtes Quellobjekt bis slice-666 | B, Übergangsfall ohne Kennung | Das Quellobjekt eines Bedarfs wird gelöscht: Bedarf, Aufträge und Zielinhalt bleiben, der Fake-Connector zeichnet nichts auf | Bedarf entfällt ohne Entzug |
| Verworfener Entzug bis slice-676 | B, Übergangsfall ohne Kennung | `DISCARD` eines Entzugs: kein `REMOVAL_ABANDONED`, der Inhalt bleibt zu entfernen, die nächste Sollversion entzieht ihn | Entzug gilt als erledigt |
| Gemeldeter nicht deklarierter Inhalt bis slice-671 | B, Übergangsfall ohne Kennung | Klasse mit `fullyManaged = false`, der Connector meldet `PRESENT`: Der Auftrag wird `VERIFIED`, keine Abweichung im Audit. In slice-671 ersetzt V-22 den Fall | `PRESENT` hält den Auftrag an |
| Dauerhafte Speicherung bis slice-778 | B, Übergangsfall ohne Kennung | Der Fake-Connector nennt `PERSISTED`: `VERIFIED` wie bisher. Je eigener Lauf nennt er `TRANSIENT` und `UNDETERMINED`: nicht `VERIFIED`, zählt als lesende Wiederholung. In slice-778 ersetzt DS-1 den Fall | Eine andere Angabe gilt als `VERIFIED` |

**Nachweise des Connectors** (`SPEC-678` Nr. 2): Platz für NW-2 (Zuordnung), NW-3 (mehrere Produkte), NW-4 (keine
Nachweise) und den Übergangsfall zu den übrigen Nachweisen bis zu ihrem Slice. Ihren Text liefert der Architect mit der
Festlegung zur Übergabe der Nachweise ([Plan-Review](../../../reviews/2027-01-01-slice-541-plan-review.md), F-1, F-4);
er steht vor dem Start hier. NW-1, NW-5 und NW-6 trägt slice-541.

**Mehrere Einträge je Feld** (`SPEC-675` Nr. 1; [ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| E-2 Vereinigung | B, `PRV-CT-225`, Zusammenführung | `CREATE` mit genau {a, b, c}; nach dem Entfall von d1 genau {b, c} | Wert eines Bedarfs gewinnt; b geht mit d1 verloren |
| E-3 Gleichheit | B, `PRV-CT-225`, andere Reihenfolge und `keys` | Kein Auftrag; `VERIFIED` | Vergleich nach Reihenfolge |
| E-4 Leeren | B, `PRV-CT-225`, letzter Eintrag von `sources` entfällt | `UPDATE` mit leerer Menge allein für `sources`; beide Formen des Lesens `VERIFIED` | Feld fehlt in der Operation; `ports` mitgesendet; leere Menge gilt als Abweichung |

**Schreibgrenze:** `blf-provisioning` baut eine `TargetSession` allein aus einer gebundenen Quelle, und das Modul
liefert keine. Die Quelle wird an genau einer Stelle je Fachdomäne gebunden; außerhalb von Tests verwendet diese Stelle
allein `open-iam-provisioning` ab slice-660, und nur für `iam`.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| G-1 | B, Fall „ohne Quelle“ | Komposition ohne `iam` über die öffentlichen Einstiege mit einer Fachdomäne, deren Bindung `ACTIVE` ist und je einen fälligen Entzug und einen erweiternden Auftrag hat: kein Aufruf von `SecretProvider` oder Connector für sie, auch kein lesender, kein Auftrag `VERIFIED` | Worker ruft den Connector ohne Quelle |
| G-2 Stelle zum Binden | V, `make architecture-check` | Die Stelle zum Binden der Quelle verwendet keine Hauptquelle außerhalb von `blf-provisioning`; dort baut allein der Worker eine `TargetSession` | Hauptquelle eines anderen Moduls bindet eine Quelle |
| G-3 | V, `make architecture-check` | Keine Hauptquelle und keine veröffentlichte Abhängigkeit verwendet die Testquelle; `make architecture-fixtures` führt dazu ein rotes Beispiel | Komposition bindet die Testquelle |

G-4 und der übrige Teil von G-2 bleiben aus slice-541. G-1 bis G-3 gelten bis slice-657, der sie durch die Prüfung der
Zuordnung ersetzt.

**Connector-Identität und -Version**
([ADR-0154](../../adr/0154-connector-identitaet-und-version-in-der-zielbindung.md)):

| Stelle | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|
| 677 Nr. 2 a), `PRV-CT-29` | Regulärer Worker erhält den eindeutig priorisierten Mandanten-, Bindungs- oder Versionsbefund, Versionsabbruch vor Versand ohne zusätzlichen Versuch, bei Versionssperre Quarantäne und bei allein lokal abweichendem Stand Wiederaufnahme; `BINDING_NOT_ACTIVE` nach den Zellen „Wartender Entzug“ und „Freigabe weckt“ | Maßgeblicher Befund, Meldung, Auftragszustand oder Versuchszählung ist falsch |
| 678 Nr. 2, `PRV-CT-37` | Ausführungsgrundlage an tatsächlich nachgewiesenen Kontext gebunden | Diagnose der Fähigkeit bzw. nachgewiesene Ergebnisform weicht ab |
| 677 Nr. 2 a), `PRV-CT-38` | Mehrteiliger regulärer Auftrag mit bestätigter erster Teilwirkung: legitime zwischenzeitliche Bindungssperre hat neue Revision; nächste reguläre Ausführungsprüfung liefert `BINDING_NOT_ACTIVE`, Audit und erhält Teilwirkung, kein weiterer Zielaufruf, kein `VERIFIED` | Revision oder zugehöriger regulärer Auftragsbefund stimmt mit dem tatsächlichen Bindungsstand nicht überein |
| 675 Nr. 5 b), 677, `PRV-CT-39` | Regulär offener Auftrag ohne unbekannten Ausgang: nach Neufreigabe derselben Bindung tatsächlicher Vorab-Abgleich der freigegebenen Umsetzung vor erstem Schreiben, aktueller Befund berücksichtigt und vollständige Verifikation | Vorab-Abgleich oder seine Reihenfolge bzw. sein berücksichtigter Befund fehlt im beobachteten regulären Ablauf |

**Fälle der Bibliothek** (`SPEC-682` Nr. 1); `PRV-CT-12`, `PRV-CT-16` und `PRV-CT-20` trägt slice-541:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| PRV-CT-01 Durchlauf | B, `PRV-CT-01` | Eigene Klasse, Bedarf, Connector: Das Ziel zeigt den Sollzustand, der Auftrag ist nach dem Lesen `VERIFIED` und auditiert | `VERIFIED` ohne Lesen; Audit-Ereignis fehlt |
| PRV-CT-02 Anlage | B, `PRV-CT-02`, Anlage | Klasse mit allein `CREATE` und `DELETE`: Die Anlage wird `VERIFIED`. Entfernung: slice-666 (L-21) | Anlage verlangt eine Operation, die die Klasse nicht hat |
| PRV-CT-03 Zwei Ressourcen | B, `PRV-CT-03` | Zwei Ressourcen eines Quellobjekts, eine geändert: ein Auftrag für sie, für die andere weder Auftrag noch Schreibaufruf | Jede Ressource des Quellobjekts neu geschrieben |
| PRV-CT-11 Transaktion | B, `PRV-CT-11` | Rollback: kein Auftrag und nach einem Durchgang kein Zielaufruf. Abbruch nach dem Commit und Neustart: Der Auftrag läuft, jede Wirkung einmal | Auftrag außerhalb der Transaktion gespeichert; Auftrag nach dem Neustart nicht gefunden |
| PRV-CT-13 Verwaltungsgrenze | B, `PRV-CT-13` | Je eigener Lauf: Änderung ohne Eigentumsnachweis `OWNERSHIP_MISSING`, nicht freigegebene Operation `OPERATION_NOT_RELEASED`: kein Schreibaufruf, nicht geführte Felder unverändert. `FIELD_NOT_MANAGED`: slice-663; Teilfall der Klassifikation: slice-673 | je Code: Prüfung entfällt |
| PRV-CT-14 Mandantengrenze | B, `PRV-CT-14` | Auftrag, dessen Bindung einem anderen Mandanten gehört: `TENANT_BINDING_MISMATCH`, auditiert; weder Fake-Connector noch `SecretProvider` zeichnen etwas auf | Zugangsdaten vor der Prüfung gelesen; Ereignis fehlt |
| PRV-CT-18 Teilausführung | B, `PRV-CT-18` | Der erste von zwei Schreibaufrufen wirkt, der zweite scheitert: `partial` steht am Auftrag, er ist nicht `VERIFIED`, und die erste Wirkung bleibt | Erfolg gemeldet; erste Wirkung zurückgenommen; `partial` fehlt |
| PRV-CT-22 Fähigkeit | B, `PRV-CT-22` | Bedarf verlangt eine Operation, die der Connector nicht nennt: `CAPABILITY_MISSING`, kein Schreibaufruf | Andere Operation ersetzt sie; Aufruf gesendet |
| PRV-CT-23 Quarantäne | B, `PRV-CT-23` | Dauerhafter Fehler: `QUARANTINED`. Unberechtigte Entscheidung abgewiesen, berechtigte nur mit allen Schutzgrenzen, beide auditiert; Einzelheiten in WE-1 bis WE-6 | Auftrag bleibt `RETRYABLE`; Entscheidung umgeht eine Schutzgrenze |
| PRV-CT-24 Keine Geheimnisse | B, `PRV-CT-24` | Zugangsdatum und Wert eines Felds mit `secret` je synthetisch, Fehler je vor und nach dem Aufruf: Beide stehen weder in Fehler, Audit noch in Log, Trace und Metrik | Ausnahmetext übernommen; Feldwert im Audit |
| PRV-CT-26 Entzug zuerst | B, `PRV-CT-26` | Ein Sollzustand entfernt und ergänzt Mitglieder: Der einschränkende Auftrag ist `VERIFIED`, bevor der erweiternde schreibt | Beide zugleich gesendet; erweiternder zuerst |

**Schleife, Reihenfolge und wartender Auftrag** (`SPEC-279` Nr. 2 b), `SPEC-428` Nr. 1, `SPEC-486`, `SPEC-674` Nr. 2,
`SPEC-675` Nr. 3 a), `SPEC-677` Nr. 1 e) und Nr. 2 a)). Der Re-Evaluierungs-Trigger von
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) zu Nr. 6 tritt ein und ist bestätigt:
[Review der Spec-Lücken](../../../reviews/2026-12-23-spec-luecken-vor-slice-541-und-660-review.md), „Worker und Anstoß“.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Schleife führt aus | B, `PRV-CT-114` | Komposition ohne IAM-Module: Allein die gebundene Schleife führt einen fälligen Auftrag zu `VERIFIED` | Schleife nicht gebunden: Auftrag bleibt `PENDING` |
| Startsignal | B, `PRV-CT-114` | Vor dem Startsignal ruft die Schleife nichts auf | Startsignal nicht beachtet: Aufruf vor `READY` |
| Zwei Instanzen | B, `PRV-CT-114` | Ein Auftrag, ein Schreibaufruf | Übernahme ohne Compare-and-Set |
| Wartender Entzug | B, `PRV-CT-29` | Gesperrte Bindung, zwei Durchgänge: `RETRYABLE`, `attempts` unverändert, nicht `QUARANTINED`, der Befund genau einmal auditiert und gemeldet. Mit Schutzmaßnahme: slice-675 | `BINDING_NOT_ACTIVE` verbraucht einen Versuch; Meldung bei jedem Durchgang |
| Freigabe weckt | B, `PRV-CT-29` | Mit der Freigabe der Bindung ist der Entzug bei unveränderter Uhr fällig und wird `VERIFIED` | Freigabe setzt nicht auf fällig |
| Anstoß | B, `BGW-SC` für `DOMAIN_PROVISIONING_ORDER` | Die Szenarien nach `SPEC-486` Nr. 4 laufen gegen den Worker von `blf-provisioning`. `DOMAIN_INVENTORY_RUN`: slice-671 (V-15) | `more` stets falsch; gelöschter Mandant bearbeitet |
| Schleife allein über den Port | V, `ARCH-NEG-23` | Das Beispiel im Paket `adapter.driving` von `blf-provisioning` ist ein Befund `forbidden-construct` | `UnitOfWork` in der Schleife importiert; Zeile `blf-provisioning` fehlt in der Verbotsliste, Beispiel ohne Befund |
| Laufender Aufruf, `SPEC-677` Nr. 1 e) | B, `PRV-CT-05` | `ADD_MEMBER` für X gesendet, Wirkung und Antwort am Fake-Connector zurückgehalten: Der jüngere Entzug von X ruft bis zur Antwort, längstens bis zum Ablauf der Lease, nichts auf und endet nicht `VERIFIED`, bevor der ältere Auftrag abgeschlossen ist; danach fehlt X im Ziel | Die Prüfung auf ältere Aufträge in `IN_PROGRESS` und `RECONCILING` entfällt: Der Entzug liest X als abwesend und endet `VERIFIED`, danach wirkt `ADD_MEMBER` |
| Z-12, `SPEC-677` Nr. 1 e) (`RECONCILING`, jede Art) | B, `PRV-CT-05` | Der ältere Auftrag steht nach bekanntem Ausgang wegen abweichenden Istzustands in `RECONCILING`: Ein jüngerer einschränkender, erweiternder und neutraler Auftrag ruft je nichts auf, bis der ältere den Zustand verlässt | Prüfung nennt allein `IN_PROGRESS`; Prüfung gilt allein für `RESTRICTING` |
| Z-13, `SPEC-677` Nr. 1 e) (überholter Auftrag) | B, `PRV-CT-05` | Älterer Auftrag mit zwei Schreibaufrufen, der jüngere entsteht während des ersten: Der zweite wird nicht gesendet. Der ältere endet `DISCARDED`, nie `VERIFIED`, auch wenn er nur einen Schreibaufruf hat | Aktualität wird allein zu Beginn des Versuchs geprüft; überholter Auftrag verifiziert noch und endet `VERIFIED` |
| Z-15, `SPEC-677` Nr. 1 e) (andere Zustände) | B, `PRV-CT-05` | Älterer Auftrag je in `PENDING`, `RETRYABLE` mit laufendem Backoff, `QUARANTINED`, je ohne unbekannten Ausgang: Der jüngere Entzug läuft ohne Vorstellen der Uhr. `HELD`: slice-674 | Jeder nicht abgeschlossene ältere Auftrag hält den jüngeren auf |
| Z-16, `SPEC-677` Nr. 1 e) (Warten) | B, `PRV-CT-05` | Während des Wartens bleiben `attempts` und `code` des jüngeren unverändert, es entsteht keine Abweisung im Audit und keine Meldung | Warten endet als `RETRYABLE` mit gezähltem Versuch oder wird gemeldet |
| Z-25, `SPEC-677` Nr. 2 e) (Bindung des Befunds) | B, `PRV-CT-21`, `PRV-CT-38`, `PRV-CT-39` | Zwischen Vorab-Abgleich und Versand ändert sich der Bindungs- oder Eigentumsstand erkennbar: Vor dem Versand liest der Auftrag erneut und entscheidet nach dem neuen Befund; die übrigen Prüfungen laufen je Schreibaufruf | Befund des ersten Lesens gilt für den ganzen Auftrag |

**Manuelle Entscheidung** (`SPEC-677` Nr. 5, `SPEC-674` Nr. 2, `SPEC-119` Nr. 3) über `ProvisioningOrderDecisionPort`:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| WE-1 Schutzgrund | B, `PRV-CT-209`, Schutzgrund | Entzug zur aktuellen `desiredVersion` in `QUARANTINED`, je eigener Lauf mit `PRIVILEGE_EXCEEDED` und `SCOPE_VIOLATION`. `RESUME` bei fortbestehender Ursache: angenommen, erneut `QUARANTINED`, der Entzug bleibt geschuldet. Ursache behoben: derselbe Auftrag `VERIFIED`, keine neue `desiredVersion`. `FIELD_NOT_MANAGED`: slice-663 | `RESUME` weist bei einem der zwei Gründe mit `PROVISIONING_RESUME_REJECTED` ab |
| WE-2 Überholt | B, `PRV-CT-209`, Überholt | Auftrag 1 in `QUARANTINED`, der jüngere Auftrag 2 trägt den Entzug. `RESUME` zu 1: Die Antwort zeigt `DISCARDED` mit `ORDER_SUPERSEDED`, kein Lesen und kein Schreibaufruf für 1, auditiert; 2 wird `VERIFIED` | Überholter Auftrag abgewiesen; er geht nach `RECONCILING` |
| WE-3 Gleichzeitige Sollversion | B, `PRV-CT-209`, Überholt | Die neue Sollversion entsteht gleichzeitig mit `RESUME`: 1 endet in beiden Reihenfolgen `DISCARDED` | Überholt wird ohne Sperre der Ressource geprüft |
| WE-4 Unberechtigt | B, `PRV-CT-209`, Unberechtigt | Ohne `ORDER_DECISION`: unverändert `QUARANTINED`, auditiert | `ORDER_DECISION` nicht geprüft; Abweisung nicht auditiert |
| WE-5 Identitätsverwaltung eingebunden | B, `PRV-CT-209`, Identitätsverwaltung eingebunden | Gestelltes `PrincipalIdentity`, je bei `RESUME` und `DISCARD`: berechtigter Principal ohne Identität `IDENTITY_CONTEXT_MISSING`, mit Dienstidentität `ACCESS_DENIED`; unverändert `QUARANTINED`, auditiert | Bedingung nach `SPEC-348` Nr. 2 entfällt für andere Fachdomänen |
| WE-6 Gemeinsam | B, Zusatz nach `SPEC-119` Nr. 3 | Abbruch nach dem Zustandswechsel, vor dem Commit: weder neuer Zustand noch Audit-Ereignis, je bei `RESUME` und `DISCARD` | Ereignis in eigener Transaktion |

Dass ein Connector seine eigene Grenze in jedem `apply` erneut prüft, ist seine Pflicht: Der Fake-Connector tut es in
WE-1, die Connector-Dokumentation nennt es, und das Review jedes Connectors prüft es.

**Lease** (`SPEC-119` Nr. 3, `SPEC-678` Nr. 1 letzter Absatz). Uhr gestellt; Aufbau 5 s, Aufruf 30 s, Lease 300 s.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| ZL-1 Verlängern zwischen zwei Aufrufen | B, `PRV-CT-05` | `read` dauert 200 s, `apply` liest danach 200 s. Worker 2 versucht 350 s nach der Übernahme zu übernehmen: Er erhält den Auftrag nicht; `beforeWrite` liefert bei 400 s `PROCEED` | Verlängert allein mit `PROCEED`; Lease läuft ab der Übernahme durch: Worker 2 übernimmt bei 350 s |
| ZL-2 Verlängern mit `PROCEED`, nicht während eines Aufrufs | B, `PRV-CT-05` | Der Fake-Connector antwortet nach `PROCEED` nicht: 1 ms vor dem Ende der Lease ab diesem `PROCEED` übernimmt Worker 2 nicht, mit ihrem Ende schon | Verlängerung im Hintergrund, auch während des Aufrufs; `PROCEED` verlängert nicht |
| ZL-3 Rückkehr nach dem Verlust | B, `PRV-CT-05` | Der erste Aufruf kehrt nach der Übernahme zurück und fragt erneut: `STOP`, kein Aufruf, sein Ergebnis steht nicht am Auftrag | `beforeWrite` prüft die Übernahme nicht; Ergebnis ohne Vergleich der `leaseVersion` geschrieben |
| ZL-8 Ablauf ohne schreibenden Aufruf | B, `PRV-CT-05` | Der Worker endet nach der Übernahme, ohne zu schreiben: Nach Ablauf der Lease steigt `readRetries` um eins, `attempts` nicht, `CONNECTOR_RETRYABLE` steht am Auftrag | Code fehlt am Auftrag; Ablauf zählt als Versuch oder gar nicht |
| ZL-11 Kennung der Instanz | B, Zusatz nach `SPEC-674` Nr. 3 | Zwei Instanzen und eine zweite Initialisierung der ersten: drei verschiedene UUIDs, je genau ein Eintrag `INFO` mit `lease_owner`; ein übernommener Auftrag trägt als `leaseOwner` die Kennung der Instanz, die ihn übernahm | Name des Rechners oder Worker statt der Kennung; Kennung bleibt über die Initialisierung hinweg gleich; Eintrag fehlt |
| ZL-13 Sperre des Mandanten | B, Zusatz nach `SPEC-301` Nr. 6 a) | Der Mandant wird je eigener Lauf gesperrt: vor der Übernahme, vor `read`, vor dem ersten schreibenden Aufruf, zwischen zwei schreibenden Aufrufen, vor dem Ergebnis; je `SUSPENDED` und `DELETION_PENDING`. Danach kein Zielaufruf, `beforeWrite` liefert `STOP`, der Auftrag samt Zählern bleibt unverändert; eine vorher gesendete Anlage behält ihre Kennung am Nachweis. Nach dem Aufheben und Ablauf der Lease entsteht jede Wirkung einmal, `readRetries` ist unverändert, und war der unterbrochene Versuch der letzte zulässige, ist einer mehr erlaubt | je Stelle: Prüfung entfällt; Mandant allein bei der Auswahl geprüft; Ablauf zählt als lesende Wiederholung; Kennung verworfen; der weitere Versuch entfällt |
| ZG-10 Zeitgrenzen in der Session | B, `PRV-CT-204`, Teil „Session“ | Drei Zielbindungen derselben Art: eine mit Eintrag in `bindingTimeouts`; eine ohne, erst nach dem Start angelegt; eine ohne in einem zweiten Mandanten mit der `bindingId` der ersten. Die zweite und dritte erhalten `timeouts` der Einbindung. `read` und `apply` erhalten je die geltenden Werte | Eintrag nicht beachtet; Eintrag gilt für die ganze Art; Eintrag allein nach `bindingId` ohne Mandant gesucht: Die dritte erhält die Werte der ersten |

In ZL-2 endet der Auftrag nach der Übernahme nach dem Übergangsfall „Unbekannter Ausgang bis slice-674“; die Frist
nach der Übernahme trägt dort ZL-4.

**Nicht lesbarer Auftrag** (`SPEC-119` Nr. 3, `SPEC-677` Nr. 1 e)), Herkunft
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md); NP-5 trägt
slice-541:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| NP-1 | B, `PRV-CT-229` (1), `BGW-SC-10` | Drei fällige Aufträge verschiedener Ressourcen, der erste nicht lesbar, ein übriger entzieht: `WorkResult(2, false)`, beide übrigen `VERIFIED`, der Entzug wirkt genau einmal, die Zeile ist unverändert | Lesefehler beendet die Gruppe; Zeile zählt in `more` |
| NP-2 | B, `BGW-SC-10` | NP-1 dreimal in 300 s und einmal danach: `blf.work.row.unreadable` steigt je Aufruf um 1; zwei Warnungen mit `order_id`, ohne Inhalt und Ausnahmetext | Still übergangen; Warnung je Aufruf |
| NP-3 | B, `BGW-SC-10` | NP-1, danach Zeile lesbar: nach gespeichertem Stand bearbeitet, genau einmal | Übergehen ändert Zustand, Versuche oder Lease |
| NP-4 | B, `PRV-CT-229` (8) | `TransactionFailed` beim Lesen: Mandant gescheitert, Zähler unverändert | Ausfall gilt als nicht lesbare Zeile |
| NP-7 | B, `PRV-CT-229` (4) | Alter Auftrag setzt R und ist nicht lesbar, der jüngere entzieht R; danach ist der alte lesbar: Der jüngere wird `VERIFIED`, bei laufender Lease des alten erst nach ihrem Ablauf; der alte ist mit dessen Beginn `DISCARDED` und schreibt nach der Heilung nicht; R fehlt. `HELD` und offener Aufruf: slice-674 | Jüngerer wartet auf die Heilung; Lease nicht beachtet; alter schreibt nach der Heilung |
| NP-8 | B, `PRV-CT-229` (2) | Gleiche `desiredVersion`: Die Erweiterung wartet auf den nicht lesbaren Entzug, der Entzug läuft neben der nicht lesbaren Erweiterung. Übernahme: slice-695 | Erweiterung überholt den Entzug; Entzug wartet auf die Erweiterung |

**Satztabelle zur Lease:**

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-119` Nr. 3 | Der Worker hält den Auftrag für die Dauer der Lease | ZL-2 |
| `SPEC-119` Nr. 3 | Verlängern allein zwischen zwei Aufrufen und mit `PROCEED`, solange kein anderer übernommen hat; nie während eines Aufrufs | ZL-1, ZL-2, ZL-3 |
| `SPEC-119` Nr. 3 | zu kurzer Rest vor dem ersten `PROCEED` und seine Zählung | Ausnahme: slice-716 (ZL-5, ZL-7); bis dahin der Übergangsfall |
| `SPEC-119` Nr. 3, `SPEC-210`, `SPEC-013` | Ablauf ohne schreibenden Aufruf zählt als lesende Wiederholung und trägt `CONNECTOR_RETRYABLE` | ZL-8 |
| `SPEC-119` Nr. 3 | „Verlorene Lease“: Logeinträge und Zähler | Ausnahme: slice-716 (ZL-9, ZL-10) |
| `SPEC-674` Nr. 3, `SPEC-128` | `leaseOwner` ist die Kennung der Instanz, je Initialisierung neu, mit Logeintrag | ZL-11 |
| `SPEC-301` Nr. 6 a) (1) bis (3), Nr. 1 f), `SPEC-210` | Nach einer Sperre des Mandanten kein Zielaufruf, Auftrag unverändert, Beleg einer Anlage, Zählung | ZL-13; zusammen mit einer unbeantworteten Rückfrage nach dem Neustart [slice-802](slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md) W2; für `iam` slice-785, slice-788 und slice-660 |
| `SPEC-164` | Summe der Zeitgrenzen kleiner als die Lease | Ausnahme: slice-716 (ZG-7) |
| `SPEC-678` Nr. 1, „Zeitgrenzen je Ziel“ | Eintrag der Zielbindung vor `timeouts` der Einbindung, auch für eine spätere Zielbindung; jede Session trägt die geltenden Werte | ZG-10; Wirkung auf Startprüfung und Rest, Abweisung ungültiger Werte: Ausnahme, slice-716 (ZG-7, ZL-5); `iam`: slice-660 (ZG-9) |
| `SPEC-678` Nr. 1 | Die Bibliothek bricht den Connector nicht ab; jüngere Aufträge warten bis zum Ablauf der Lease, auch ein Entzug; danach übernimmt ein anderer Worker | ZL-2, „Laufender Aufruf“ |
| `SPEC-678` Nr. 1 | Ein gesendeter Aufruf folgt `SPEC-677` Nr. 3 | Ausnahme: slice-674 (ZL-4) |
| `SPEC-678` Nr. 1 | Senden nach dem Ende der Frist oder nach einem Stillstand hält keine Sperre auf; der Auftrag bleibt `VERIFIED` | Ausnahme: Grenze der Zusage, kein Verhalten der Bibliothek; slice-716 nennt sie dem Betreiber |

**Abweichung und gewollte Änderung** (`SPEC-677` Nr. 1 f), Nr. 4 und Nr. 7, `SPEC-679` Nr. 2;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)). Aktivsein und letzter
Bedarf: slice-673; Schutzmaßnahme: slice-675; unbekannter Ausgang: slice-674; Vorlage und Antworten: slice-671;
`inSync`: slice-656; Wechsel des Zugangs: slice-657; Rangfolge der Werte, `LAST` und Leeren vor dem Löschen: slice-658.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Keine stille Rückkehr | B, `PRV-CT-98` | Soll `{a, b, c}`, b fehlt im Ziel, neues Soll `{b, c}`: Das Journal zeigt genau `REMOVE_MEMBER` a, der Auftrag ist `VERIFIED`, b fehlt weiter. Danach `{b, c, d}`: genau `ADD_MEMBER` d. Vorlage und Rückkehr nach `RESTORE`: slice-671 (V-1) | Operationen aus Soll gegen Istzustand |
| Ohne Vorlage | B, `PRV-CT-100`, Teilfall „nicht umgesetzt“ | Findet ein Auftrag eine Abweichung, steht sie mit `DRIFT_DETECTED` und `REPORT_ONLY` im Audit, der Auftrag wird `VERIFIED`, und nichts wird zurückgeführt; ohne Namen von Mitgliedern und Feldwerte | Abweichung ohne Audit-Ereignis; ohne Umsetzung zurückgeführt; Name im Audit |
| Ganze Listenfelder | B, `PRV-CT-98`, `PRV-CT-100` | Feld mit `UNION`: Geschrieben werden `{c}`, dann `{c, d}`, nie b; ein zusätzliches x bleibt | Soll geschrieben; Schnittmenge aus Istzustand und Soll geschrieben |
| Verifikation des Teils | B, `PRV-CT-98` | Der Entzug ist neben einer Abweichung `VERIFIED`, aber erst nach dem Lesen seines Teils | Ganzes Soll verlangt; Teil ungeprüft `VERIFIED` |
| Geschuldetes bleibt | B, `PRV-CT-99` | Nach gescheitertem Hinzufügen von b fügt die nächste Version b ohne Vorlage hinzu. Nach gescheitertem Entzug von a entfernt die nächste Version a vor `ADD_MEMBER` d | Operationen allein aus zwei Sollversionen; Stand mit dem Auftrag verworfen; Fehlendes immer Abweichung |
| Ende des Entzugs | B, `PRV-CT-99` | a gelesen weg, c vorübergehend gescheitert, a wieder eingefügt: Der nächste Versuch entfernt a. Verspätete Wirkung und unbekannter Ausgang: slice-674 | „Zu entfernen“ endet mit dem ersten Lesen |
| Fehlende Ressource | B, `PRV-CT-99` | Der Entzug ist `VERIFIED` ohne Schreibaufruf; ein neues Mitglied endet `QUARANTINED` mit `DRIFT_DETECTED`, ohne Anlage. Anlage nach `RESTORE`: slice-671 (V-2) | Anlage trotz fehlender Ressource |
| Einzelwert entfällt | B, `PRV-CT-99` | Ein von Hand geändertes Feld ohne `UNION` ist nach dem Entfall leer | Von Hand geänderter Wert bleibt stehen |
| Geheimes Listenfeld | B, `PRV-CT-100` | Entfällt ein Eintrag eines Felds mit `UNION` und `secret`, enthält der geschriebene Wert ihn nicht | Kein Auftrag beim Entfall eines Eintrags |
| Liste offener Klassen bei der Art `target` | B, `PRV-CT-141`, Teilfall „Art `target`“ | Connector ohne Nachweis für `partsGuarded`: `unguardedClasses` ist leer (slice-541), und eine Anlage läuft. Erstübernahme: slice-673 | Bindung an das ganze Ziel nennt Klassen |

**Anlage ohne Wirkung auf Vorhandenes** (`SPEC-678` Nr. 1;
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Anlage nur mit Nachweis | B, Zusatz nach `SPEC-678` Nr. 1 | Umsetzung ohne bestandenen `PTC-CT-22`: Die Freigabe der Bindung gelingt; `CREATE` endet ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING`, `UPDATE` derselben Klasse läuft. Eine Klasse mit Nachweis in derselben Bindung wird angelegt | `CREATE` ohne Nachweis gesendet; Nachweis einer anderen Klasse genügt; auch das Ändern abgewiesen |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ausgang des Schreibaufrufs | bestätigt und gelesen · nur bestätigt · unbekannt (Übergang) |
| Nachweis `PTC-CT-22` der Klasse | bestanden · fehlt; Bedarf verlangt Anlage · andere Operation |
| Älterer Auftrag der Ressource | keiner · ausstehend · Schreibaufruf läuft · `RECONCILING` nach bekanntem Ausgang · `QUARANTINED` |
| Manuelle Entscheidung | `RESUME` · `DISCARD`; Auftrag aktuell · überholt · gleichzeitig überholt; Ursache behoben · besteht fort; berechtigt · nicht · ohne Identität · Dienstidentität |
| Lease des Auftrags | verlängert zwischen zwei Aufrufen · mit `PROCEED` · läuft während eines Aufrufs ab · läuft ohne schreibenden Aufruf ab; übernommen · nicht |
| Umsetzung des Connectors in der Instanz | freigegebene · andere Identität oder Version · fehlt |
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED`; je schon einmal `ACTIVE` · nie |
| Anstoß | Schleife vor dem Startsignal · danach · zwei Instanzen · nicht gebunden |
| Quelle der Zugangsdaten | Test · keine (G-1) |
| Stand eines Inhalts | hinzuzufügen · bestätigt · zu entfernen; Inhalt ist Anwesenheit, Aktivsein, Mitglied, Eintrag eines Felds mit `UNION`, Wert eines anderen Felds oder ein Feld mit `secret` als Ganzes |
| Abweichung | keine · Inhalt fehlt · zusätzlich · beides · Ressource fehlt; gefunden durch einen Auftrag |
| Komposition | ohne IAM (G-4) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat die Übergangsfälle, E-2 bis E-4, WE-1 bis WE-6, die Fälle der
Bibliothek und die Aufteilung der Zellen auf slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734 und 716 gegen die
Spezifikation gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`. Der Planner hat über die weitere
Teilung (§6) entschieden.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) liegt in `done/`. Die Closure von
  [wave-004-kern](../wave-004-kern.md) ist keine Bedingung.
- Die Antwort zur Übergabe der Nachweise steht gegengelesen in der Spezifikation, und §3 führt NW-2 bis NW-4 und den
  Übergangsfall zu den übrigen Nachweisen.
- Entschieden ist, welcher Slice `BGW-SC-10` und das Signal `blf.work.row.unreadable` für
  `DOMAIN_PROVISIONING_ORDER` baut (§6); liegt beides bei einem anderen Slice, ist er in `done/`.
- Erfüllt: [slice-574](../done/slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md) liegt in `done/`.
- Erfüllt: Das Lastenheft 0.136.0 ist freigegeben und steht auf `main`; `SPEC-301` Nr. 6 a) (1) bis (3) und Nr. 1 f),
  `SPEC-210` und `SEC-31` nennen dort die Sperre des Mandanten während eines laufenden Versuchs (ZL-13).
- Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und keiner ändert `.a-check.yml` oder den Signaturstand
  der Ports.
- Erfüllt: Der Nutzer hat den Bau am 2027-01-01 freigegeben; die Freigabe von slice-541 umfasst diesen Teil.

**Bindung nach außen:** in `done/`, bevor
[slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Ausführung geht nicht in einem Review durch; die Naht
  steht in §6. Verlangt der Bau eine Änderung, die jeder gebaute Connector umsetzen muss, trägt ein eigener Slice die
  Connectoren.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- **Umfang:** Auch dieser Teil kann für ein Review zu groß sein. Die nächste Naht liegt zwischen dem Ablauf eines
  einzelnen Auftrags und dem Verhältnis mehrerer: Reihenfolge älterer und jüngerer Aufträge, Abweichung und manuelle
  Entscheidung gingen in einen eigenen Slice. Vor `next/` zu entscheiden. — **Ausgang:** bei der Closure.
- **Herkunft von `BGW-SC-10` und Signal:** NP-1 bis NP-3 brauchen den Vertragsfall, den slice-838 plant, NP-2 das
  Signal, das [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md) für andere Arbeiten baut
  ([Plan-Review](../../../reviews/2027-01-01-slice-541-plan-review.md), F-3). Vor dem Start zu entscheiden. —
  **Ausgang:** bei der Closure.
- Bis zum Umzug bestehen zwei Zustandsmaschinen. Ein Fehler, den der Bau hier in der heutigen findet, wird an beiden
  Stellen behoben oder als Vermerk an slice-660 gegeben. — **Ausgang:** bei der Closure.
- Bis slice-681, 673, 675, 674, 678, 733, 741, 734, 716, 666, 676, 682 bis 695, 697 und 698 folgt die Bibliothek der
  Spezifikation nur mit den Übergangsfällen aus §3. Verhindert ist die Folge durch G-1 bis G-4 und dadurch, dass es kein
  Release gibt. — **Ausgang:** bei der Closure.
- **Frage an den Architect, Zeitgrenzen je Ziel:** Über welche Angabe erhält die Bibliothek die Zeitgrenzen eines
  Ziels? — **Ausgang:** entfallen: `SPEC-678` Nr. 1 nennt `ConnectorBinding` mit `timeouts` und `bindingTimeouts` und
  gibt die geltenden Werte in `TargetSession.timeouts` weiter; ZG-10 prüft es.
- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells`: Sperren und Stand je Inhalt brauchen Mandant, Ziel, Umfang und
  Version. — **Ausgang:** bei der Closure.
- `BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung`: Die Fehlerausgänge des Connectorpfads sind an der wirklichen
  Schnittstelle zu beobachten; slice-574 liefert die Regel davor. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) ist am 2026-12-17 für
slice-541 gesichtet. Treffer neben §6:
`BEO-ALL/umsetzung-vor-der-abloesenden-adr` (verkörpert) und `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`. Beim
Start erneut zu sichten.

Alle berührten Sub-Areas GF.
