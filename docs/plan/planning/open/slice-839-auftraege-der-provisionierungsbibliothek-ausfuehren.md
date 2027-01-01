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
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) (Entzug neben einer Abweichung),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (Anlage nur mit Nachweis),
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (Zusammenführung und Leeren)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 2 und Nr. 3, `SPEC-675` Nr. 3 und Nr. 5, `SPEC-676` Nr. 2, `SPEC-677` bis
`SPEC-679`, `SPEC-681`, `SPEC-682` (darin `PRV-CT-225`, Zusammenführung und Leeren, und `PRV-CT-229` (1) und (8), nicht
lesbarer Auftrag) · `SPEC-119` Nr. 3 · `SPEC-013`, `SPEC-164`, `SPEC-210` (Lease) · `SPEC-279` Nr. 2 b) · `SPEC-301` Nr.
1 f) und Nr. 6 a) · `SPEC-428` Nr. 1 · `SPEC-486` · `SPEC-531` Nr. 4 (`BGW-SC-10`) · `SPEC-532` · `SPEC-1016` ·
`ARC-043`, `ARC-222`, `ARC-223`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Bibliothek führt die Aufträge einer Fachdomäne aus: Ein Worker übernimmt sie, liest das Ziel, schreibt
nur, was geschuldet ist, verifiziert durch Lesen und stellt Unklares in Quarantäne. Ein steckengebliebener Auftrag hält
einen späteren Entzug nicht auf; die Ausnahme nach unbekanntem Ausgang steht in §6.

**Herkunft:** der zweite von vierzig Teilen des bisherigen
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
- Verhältnis älterer und jüngerer Aufträge, Umgang mit einer Abweichung und manuelle Entscheidung —
  [slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md), der unmittelbar folgt; zusammen war
  es für ein Review zu groß. Hier bleibt, woran ein Entzug hängt: Er wartet nicht auf einen steckengebliebenen Auftrag,
  läuft vor der Erweiterung und neben einer Abweichung und geht mit einem gescheiterten Auftrag nicht verloren.
- Stabile Kennung, `PTC-CT-23` und `PTC-CT-24` —
  [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md), der auf slice-840 folgt.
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
- Vertragsfälle und Signal der nicht lesbaren Zeile für die Arbeiten der IAM-Module —
  [slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md); für Neuberechnung,
  Prozessschritt und Abbruch — [slice-836](slice-836-nicht-lesbare-zeile-einer-faelligen-einheit.md).
- `FIELD_NOT_MANAGED` —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Zugangsdaten einer Fachdomäne außer `iam` — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md); bis dahin
  läuft allein der Fake-Connector im Test.

## 2. Definition of Done

### Liefer-Punkte

- [ ] **Ausführung:** `blf-provisioning` führt fällige Aufträge über die Schleife aus, mit Lease, Vorab-Abgleich,
      Auswertung der Nachweise, Verifikation, Stand je Inhalt und Quarantäne; die Zellen in §3 sind grün, ihre
      Mutationen rot.
- [ ] **Nicht lesbare Zeile und Grenzen:** Der Vertragsfall `BGW-SC-10` mit dem Signal, NP-1 bis NP-4, G-1 bis G-3 und
      die Übergangsfälle sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt den Ablauf eines Auftrags, dass ein fehlender Nachweis auch
      Entzüge anhält, und die nicht lesbare Zeile; der Hinweis aus slice-541, dass kein Auftrag ausgeführt wird,
      entfällt.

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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` | update | nur Codes der Ausführung aus `SPEC-681`, die slice-824 und slice-541 nicht anlegen |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Auftrag, Lease und ihr Verlängern, Prüfungen je Schreibaufruf, Vorab-Abgleich, Verifikation, Quarantäne |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/DesiredStateRecorderImpl.kt` <!-- d-check:ignore (geplante Datei) --> | update | Stand je Inhalt als Grundlage der Operationen |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ResourceOwnership.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Stabile Kennung und lokaler Beleg der eigenen Anlage |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/adapter/driving/DomainProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Schleife über `BackgroundWorkPort` (`SPEC-279` Nr. 2 b), `SPEC-674` Nr. 2) |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Lease, Stand je Inhalt, Beleg der eigenen Anlage und Schreibsperre, soweit slice-541 sie nicht anlegt |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Work.kt`, `tools/repo/ports/signaturstand.txt` | update | Arbeit `DOMAIN_PROVISIONING_ORDER` (`SPEC-486`) und ihr Textstand |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-01`, `PRV-CT-02` (Anlage), `PRV-CT-03`, `PRV-CT-05`, `PRV-CT-11`, `PRV-CT-13`, `PRV-CT-14`, `PRV-CT-18`, `PRV-CT-21`, `PRV-CT-22`, `PRV-CT-24`, `PRV-CT-26`, `PRV-CT-29`, `PRV-CT-37` bis `PRV-CT-39`, `PRV-CT-98` bis `PRV-CT-100`, `PRV-CT-114`, `PRV-CT-141` (Art `target`), `PRV-CT-204` (Session), `PRV-CT-225` (Zusammenführung, Leeren, Ablage beim Schreiben und Vergleichen), `PRV-CT-229` (1) und (8), je mit den Teilfällen der Zellen unten; `PRV-CT-37` ohne die Konfiguration (slice-663); dazu die Übergangsfälle; der Nachweis für `CREATE` als Zusatz nach `SPEC-678` Nr. 1 |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningDomainFixture.kt` <!-- d-check:ignore (geplante Datei) --> | update | Testquelle der Zugangsdaten; Schnittstelle, die eine Zeile unlesbar macht, für NP-1 bis NP-4 |
| Connector-Vertrag und Fake-Connector aus slice-824 | update | nur wenn die Bibliothek eine Ausprägung des Fake-Connectors braucht, die dort fehlt; die Fälle bleiben |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/BackgroundWorkScenarios.kt` und sein Lauf gegen `blf-provisioning` | update | `BGW-SC` für `DOMAIN_PROVISIONING_ORDER` (`SPEC-486` Nr. 4); neuer Fall `BGW-SC-10` mit der optionalen Schnittstelle der Fixture, die eine Zeile unlesbar macht (`SPEC-531` Nr. 4) |
| `blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/`, neben `TenantRun.kt`, und sein Unit-Test in `blf/testing/blf-model-tests/` | neu | Übergehen und Melden einer nicht lesbaren Zeile als gemeinsamer Baustein: Zähler je Aufruf, sein Name ist ein Parameter (hier `blf.work.row.unreadable`), Warnung höchstens einmal je Replikat, Arbeit und Zeile in 300 s (`SPEC-486` Nr. 1 d) (2), `SPEC-1016`). Wer zuerst baut, dieser Slice oder slice-836, legt ihn an |
| `.a-check.yml`, `tools/repo/architecture/beispiele/`, `harness/sensors/architecture-check.md` | update | `adapter.driving` von `blf-provisioning` als Zone mit Verbotsliste (`ARCH-NEG-23`); rotes Beispiel zu G-3; Beispiele nach `SPEC-082` |
| `harness/README.md` §Sensors, `harness/sensors/contract-test.md` | update | neue Fälle in `make contract-test` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/auftraege-und-warteschlangen.md` | update | dritter Liefer-Punkt; Text zur nicht lesbaren Zeile aus slice-838 §3 ohne den Satz zum neueren Auftrag (slice-840); `blf.work.row.unreadable` in der Tabelle der Signale |
| `docs/developer/auftraege-und-warteschlangen.md`, `docs/user/eigenen-adapter-schreiben.md` | update | Arbeit der Bibliothek, wartender Auftrag bei gesperrter Bindung, Bindung der Schleife |
| `spec/specification.md`, `spec/architecture.md` | update | nur wenn der Bau eine Festlegung präzisiert, mit Historie-Zeile |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Träger:** B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, V eine
Prüfung am Quelltext oder Build. Fälle binden Quelle und Schleife allein im Test.

**Anlage nur mit Nachweis:** Schon hier sendet die Bibliothek `CREATE` allein, wenn die Umsetzung `PTC-CT-22` für die
Klasse bestanden hat. Es gibt keinen Stand, in dem eine Anlage ohne diesen Nachweis läuft. Den zweiten Nachweis für
`CREATE` (`PTC-CT-24`) und den für jede andere Operation (`PTC-CT-23`) verlangt slice-681, der auf slice-840 folgt; bis
dahin läuft allein der Fake-Connector im Test (G-1 bis G-4).

**Übergänge:** Bis slice-840 läuft je Ressource ein Auftrag zugleich, eine Abweichung hält jeden Auftrag außer einem
Entzug an, und einen Auftrag in `QUARANTINED` löst allein die nächste Sollversion ab. Bis slice-673 gilt eine Änderung
am Inhalt eines geführten Bedarfs als belegt, ein ganz entfallener Bedarf löst keine Entfernung aus. Bis slice-674 endet
ein Auftrag nach unbekanntem Ausgang in `QUARANTINED`, und die Schreibsperre bleibt. Bis slice-678 fragt der Connector
schon vor jedem schreibenden Zielaufruf; ein Ergebnis, dessen Folge erst dort gebaut wird, endet in `QUARANTINED`. Bis
slice-666 ändert das Löschen eines Quellobjekts nichts. Wo ein Übergangsfall von der Spezifikation abweicht, ist das
zulässig, weil G-1 bis G-4 jedes Zielsystem ausschließen. Den genannten Slice nennt je Zeile die Zelle; er ersetzt den
Fall.

**Grenzen bis slice-840:** Ein Entzug, der selbst in `QUARANTINED` steht, läuft erst mit der nächsten Sollversion
weiter. Ob eine Erweiterung auch auf einen nicht lesbaren Entzug derselben `desiredVersion` wartet, belegt erst NP-8.
Beides erreicht kein Zielsystem und kein Release: G-1 bis G-4 gelten, und `wave-008-release` verlangt slice-840 in
`done/` ([Roadmap](../in-progress/roadmap.md#nächste-wellen)).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Klassifikation bis slice-673 | B, Übergangsfall ohne Kennung | Je eigener Lauf: (1) Ein Bedarf entfällt ganz: Sein Inhalt bleibt im Ziel, kein Auftrag entfernt ihn, der Befund ist gemeldet, und noch nicht Gesendetes davon wird nicht gesendet. (2) Der Vorab-Abgleich zeigt weder das eigene Objekt noch belegte Abwesenheit: `QUARANTINED` ohne Schreibaufruf | (1) Entfernung gesendet; Meldung fehlt. (2) Nicht lesbar gilt als abwesend: `CREATE` |
| Stabile Kennung bis slice-681 | B, Übergangsfall ohne Kennung | Klasse mit `identityField`, Umsetzung mit `PTC-CT-01` und `PTC-CT-22` und ohne `PTC-CT-23` und `PTC-CT-24`: Anlage und Änderung laufen, `targetIdentity` ist in jeder `WriteOperation` leer | `CREATE` läuft auch ohne `PTC-CT-22`; eine nicht verglichene Kennung steht in `targetIdentity` |
| Nicht nachgewiesene Operationen bis slice-684 | B, Übergangsfall ohne Kennung | Umsetzung ohne Nachweis für `CREATE`, die Liste `unprovenOperations` ist leer (slice-541): Die Freigabe gelingt, `CREATE` endet ohne Aufruf `QUARANTINED`. Kommt der Nachweis hinzu, legt nach einer neuen Initialisierung die nächste Sollversion ohne neue Freigabe an (`RESUME`: slice-840, WE-7) | `CREATE` ohne Nachweis gesendet |
| Versionswechsel bis slice-685 | B, Übergangsfall ohne Kennung | Nach der Freigabe einer anderen Version zeigt diese das eigene Objekt nicht: Ein offener Entzug ist ohne Aufruf `VERIFIED` | Der Entzug bleibt offen, oder ein Aufruf wird gesendet |
| Bestätigter Stand bis slice-693 | B, Übergangsfall ohne Kennung | `confirmedState` ist in jeder `WriteOperation` leer | Eine Operation trägt einen Stand, den niemand bestätigt hat |
| Aktivsein bis slice-673 | B, Übergangsfall ohne Kennung | Je eigener Lauf liefert `read` `active` falsch und kein `active`: weder `ENABLE` noch `DISABLE` gesendet, der Auftrag wird am übrigen Inhalt verifiziert | `ENABLE` gesendet; der Auftrag wartet auf `active` |
| Unbekannter Ausgang bis slice-674 | B, Übergangsfall ohne Kennung | Je eigener Lauf: Antwort `UNKNOWN`; Worker endet nach dem Senden ohne Ergebnis, danach Ablauf der Lease: Der Auftrag endet `QUARANTINED`, die Schreibsperre bleibt nach vorgestellter Uhr und Neustart, und kein Auftrag der Ressource schreibt, auch kein Entzug | Aufruf wiederholt; Sperre endet mit der Quarantäne; gesendeter Aufruf ohne Ergebnis gilt als nicht gesendet |
| Ausgang eines Zielaufrufs bis slice-678 | B, Übergangsfall ohne Kennung | Je eigener Lauf: `ALREADY_PRESENT`; `STOPPED` ohne `STOP`, auch mit Grund und Wartezeit; Ausnahme aus `apply`; Ergebnis mit `reasonCode` oder `retryAfter`; jedes Ergebnis ohne `PROCEED` außer `STOPPED` nach `STOP`: `QUARANTINED`, nie `VERIFIED`; der Grund steht weder am Auftrag noch im Audit. Nach einer Ausnahme mit `PROCEED` bleibt außerdem die Schreibsperre wie nach `UNKNOWN`. | `ALREADY_PRESENT` gilt als Erfolg; Grund gespeichert; Ausnahme nach `PROCEED` lässt die Ressource ohne Schreibsperre. |
| Rest der Lease und Startprüfung bis slice-716 | B, Übergangsfall ohne Kennung | `apply` liest 270 s: Die Bibliothek prüft den Rest nicht, `PROCEED` verlängert, der Aufruf wird gesendet und 60 s zurückgehalten; Worker 2 erhält den Auftrag währenddessen nicht. Eine `ConnectorBinding`, deren Summe gleich der Lease ist, startet. In slice-716 ersetzen ZL-5 und ZG-7 den Fall | `PROCEED` verlängert nicht: Worker 2 übernimmt nach 300 s |
| Kein Löschen im Ziel bis slice-666 | B, Übergangsfall ohne Kennung | Nach den abgewiesenen Freigaben aus „Löschfreigabe bis slice-666“ (slice-541) laufen alle fälligen Aufträge: Der Fake-Connector zeichnet kein `DELETE` auf, auch bei freigegebener Operation | `DELETE` ohne Löschfreigabe gesendet |
| Gelöschtes Quellobjekt bis slice-666 | B, Übergangsfall ohne Kennung | Das Quellobjekt eines Bedarfs wird gelöscht: Bedarf, Aufträge und Zielinhalt bleiben, der Fake-Connector zeichnet nichts auf | Bedarf entfällt ohne Entzug |
| Gemeldeter nicht deklarierter Inhalt bis slice-671 | B, Übergangsfall ohne Kennung | Klasse mit `fullyManaged = false`, der Connector meldet `PRESENT`: Der Auftrag wird `VERIFIED`, keine Abweichung im Audit. In slice-671 ersetzt V-22 den Fall | `PRESENT` hält den Auftrag an |
| Dauerhafte Speicherung bis slice-778 | B, Übergangsfall ohne Kennung | Der Fake-Connector nennt `PERSISTED`: `VERIFIED` wie bisher. Je eigener Lauf nennt er `TRANSIENT` und `UNDETERMINED`: nicht `VERIFIED`, zählt als lesende Wiederholung. In slice-778 ersetzt DS-1 den Fall | Eine andere Angabe gilt als `VERIFIED` |
| Ältere und jüngere Aufträge bis slice-840 | B, Übergangsfall ohne Kennung | Steht ein Auftrag in `IN_PROGRESS` oder `RECONCILING`, ruft kein anderer derselben Ressource etwas auf: bei `IN_PROGRESS` längstens bis zum Ablauf der Lease, bei `RECONCILING` bis zum Ende seines nächsten Lesens. Je eigener Lauf steht der ältere in `PENDING`, `RETRYABLE` mit laufendem Backoff und `QUARANTINED`, je ohne unbekannten Ausgang, und ist in `PENDING` und in `IN_PROGRESS` nicht lesbar: Der jüngere Entzug läuft ohne Vorstellen der Uhr, im letzten Fall mit dem Ende der Lease, und wird `VERIFIED`. Der ältere ruft danach nichts mehr auf, auch fällig oder wieder lesbar. In slice-840 ersetzen „Laufender Aufruf“, Z-12 bis Z-16 und NP-7 den Fall | Jeder nicht abgeschlossene ältere Auftrag hält den Entzug auf; der nicht lesbare über seine Lease hinaus; der ältere stellt den entzogenen Inhalt wieder her |
| Abweichung bis slice-840 | B, Übergangsfall ohne Kennung | Ein bestätigtes Mitglied oder ein bestätigter Eintrag eines Felds mit `UNION` fehlt im Ziel, oder ein nie verlangter steht zusätzlich dort: Der Entzug entfernt allein seinen Inhalt aus dem gelesenen Stand und wird `VERIFIED`; fehlt die ganze Ressource, ist er es ohne Schreibaufruf. Ein erweiternder oder neutraler Auftrag endet ohne Schreibaufruf `QUARANTINED` und hält den nächsten Entzug nicht auf. Nichts wird zurückgeführt. In slice-840 ersetzen „Keine stille Rückkehr“, „Ohne Vorlage“, „Ganze Listenfelder“ und „Fehlende Ressource“ den Fall | Entzug wartet, bis das ganze Soll stimmt; fehlender Inhalt still wiederhergestellt; erweiternder Auftrag schreibt neben der Abweichung |
| Manuelle Entscheidung bis slice-840 | B, Übergangsfall ohne Kennung | Dauerhafter Fehler, je eigener Lauf an einem einschränkenden und einem erweiternden Auftrag: `QUARANTINED`, kein Aufruf nach vorgestellter Uhr und Neustart. Ist die Ursache behoben, führt die nächste Sollversion den Entzug aus, ohne Entscheidung. In slice-840 ersetzen `PRV-CT-23` und WE-1 bis WE-6 den Fall | Auftrag bleibt `RETRYABLE`; der Entzug geht mit dem Auftrag in Quarantäne verloren |
| Übrige Nachweise bis zu ihrem Slice | B, Übergangsfall ohne Kennung | Nachweis mit `PTC-CT-01` und `PTC-CT-22`, ohne `PTC-CT-14`, `PTC-CT-28`, `PTC-CT-29`, `PTC-CT-30` und `PTC-CT-36`: Session, Lesen, `CREATE` und `UPDATE` laufen. Es lösen ab: `PTC-CT-14` slice-663; `PTC-CT-28` slice-716 und slice-684; `PTC-CT-29` slice-720; `PTC-CT-30` slice-725; `PTC-CT-36` slice-681 und slice-684 | Ein fehlender Fall hält die Klasse schon hier an |

**Nachweise des Connectors** (`SPEC-678` Nr. 2, „Übergabe der Nachweise“; Übergangsfall „Übrige Nachweise“ oben). NW-1
und NW-5 bis NW-7 trägt slice-541.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| NW-2 Zuordnung | B, Zusatz nach `SPEC-678` Nr. 2, „Übergabe der Nachweise“ a) | Nachweis mit anderer Version (auch allein anderen Build-Metadaten), anderer `connectorId` oder anderem `configurationDigest`, auch leer gegen einen Wert: Die Initialisierung gelingt, `CREATE` läuft nicht. Textgleich: `CREATE` läuft | Je Angabe: nicht verglichen |
| NW-3 Mehrere Produkte | B, Zusatz nach b) | Zwei Nachweise gleicher Zuordnung, `PTC-CT-22` nur in einem: `CREATE` nicht nachgewiesen; in beiden: läuft. Grenze 10 s und 30 s: 30 s; eine fehlt: keine Grenze; verschiedene `retrySafety`: `NONE` | Vereinigung statt Schnitt; kürzere Grenze gilt |
| NW-4 Keine Nachweise | B, Zusatz nach b) und c) | Leere `proofs`: Initialisierung gelingt; `CREATE`, `UPDATE` und der Entzug eines Mitglieds enden ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING`, der Entzug bleibt geschuldet; nach einer Initialisierung mit Nachweis führt ihn die nächste Sollversion aus (`RESUME`: slice-840, WE-7). Garantien `NONE`, auch wenn der Deskriptor mehr nennt; unbekannte `caseId` bleibt ohne Wirkung. Übergang: Ab slice-678 scheitert schon die Freigabe einer Klasse mit Feldern, ab slice-720 steht der Auftrag einer freigegebenen Bindung in `RETRYABLE` statt `QUARANTINED` (`PRV-CT-212`) | Deskriptor ersetzt den Nachweis; `UPDATE` läuft ohne `PTC-CT-01`; der Entzug gilt als erledigt; unbekannter Fall lässt den Start scheitern |

**Mehrere Einträge je Feld** (`SPEC-675` Nr. 1; [ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| E-2 Vereinigung | B, `PRV-CT-225`, Zusammenführung | `CREATE` mit genau {a, b, c}; nach dem Entfall von d1 genau {b, c}. Der Fake-Connector erhält jeden Wert unverändert, auch eine Zahl mit vielen Stellen und einen langen Text; das Lesen danach ergibt `VERIFIED` | Wert eines Bedarfs gewinnt; b geht mit d1 verloren; Wert vor dem Schreiben gekürzt oder gerundet |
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

**Fälle der Bibliothek** (`SPEC-682` Nr. 1); `PRV-CT-12`, `PRV-CT-16` und `PRV-CT-20` trägt slice-541, `PRV-CT-23`
slice-840:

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
| PRV-CT-24 Keine Geheimnisse | B, `PRV-CT-24` | Zugangsdatum und Wert eines Felds mit `secret` je synthetisch, Fehler je vor und nach dem Aufruf: Beide stehen weder in Fehler, Audit noch in Log, Trace und Metrik | Ausnahmetext übernommen; Feldwert im Audit |
| PRV-CT-26 Entzug zuerst | B, `PRV-CT-26` | Ein Sollzustand entfernt und ergänzt Mitglieder: Der einschränkende Auftrag ist `VERIFIED`, bevor der erweiternde schreibt | Beide zugleich gesendet; erweiternder zuerst |

**Schleife und wartender Auftrag** (`SPEC-279` Nr. 2 b), `SPEC-428` Nr. 1, `SPEC-486`, `SPEC-674` Nr. 2, `SPEC-675` Nr.
3 a), `SPEC-677` Nr. 2 a)). Der Re-Evaluierungs-Trigger von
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

**Nicht lesbarer Auftrag** (`SPEC-486` Nr. 1 d), `SPEC-531` Nr. 4), Herkunft
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md); NP-5 trägt
slice-541, NP-7 und NP-8 slice-840:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| NP-1 | B, `PRV-CT-229` (1), `BGW-SC-10` | Drei fällige Aufträge verschiedener Ressourcen, der erste nicht lesbar, ein übriger entzieht: `WorkResult(2, false)`, beide übrigen `VERIFIED`, der Entzug wirkt genau einmal, die Zeile ist unverändert | Lesefehler beendet die Gruppe; Zeile zählt in `more` |
| NP-2 | B, `BGW-SC-10` | NP-1 dreimal in 300 s und einmal danach: `blf.work.row.unreadable` steigt je Aufruf um 1; zwei Warnungen mit `order_id`, ohne Inhalt und Ausnahmetext | Still übergangen; Warnung je Aufruf |
| NP-3 | B, `BGW-SC-10` | NP-1, danach Zeile lesbar: nach gespeichertem Stand bearbeitet, genau einmal | Übergehen ändert Zustand, Versuche oder Lease |
| NP-4 | B, `PRV-CT-229` (8) | `TransactionFailed` beim Lesen: Mandant gescheitert, Zähler unverändert | Ausfall gilt als nicht lesbare Zeile |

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
| `SPEC-678` Nr. 1 | Die Bibliothek bricht den Connector nicht ab; jüngere Aufträge warten bis zum Ablauf der Lease, auch ein Entzug; danach übernimmt ein anderer Worker | ZL-2, Übergangsfall „Ältere und jüngere Aufträge“; slice-840 („Laufender Aufruf“) |
| `SPEC-678` Nr. 1 | Ein gesendeter Aufruf folgt `SPEC-677` Nr. 3 | Ausnahme: slice-674 (ZL-4) |
| `SPEC-678` Nr. 1 | Senden nach dem Ende der Frist oder nach einem Stillstand hält keine Sperre auf; der Auftrag bleibt `VERIFIED` | Ausnahme: Grenze der Zusage, kein Verhalten der Bibliothek; slice-716 nennt sie dem Betreiber |

**Entzug und Stand je Inhalt** (`SPEC-677` Nr. 1 f), Nr. 4 und Nr. 7;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)). Umgang mit einer Abweichung: slice-840;
Aktivsein und letzter Bedarf: slice-673; Schutzmaßnahme: slice-675; unbekannter Ausgang: slice-674; `inSync`: slice-656;
Wechsel des Zugangs: slice-657; Rangfolge der Werte, `LAST` und Leeren vor dem Löschen: slice-658.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Verifikation des Teils | B, `PRV-CT-98` | Der Entzug ist neben einer Abweichung `VERIFIED`, aber erst nach dem Lesen seines Teils | Ganzes Soll verlangt; Teil ungeprüft `VERIFIED` |
| Geschuldetes bleibt | B, `PRV-CT-99` | Nach gescheitertem Hinzufügen von b fügt die nächste Version b ohne Vorlage hinzu. Nach gescheitertem Entzug von a entfernt die nächste Version a vor `ADD_MEMBER` d | Operationen allein aus zwei Sollversionen; Stand mit dem Auftrag verworfen; Fehlendes immer Abweichung |
| Ende des Entzugs | B, `PRV-CT-99` | a gelesen weg, c vorübergehend gescheitert, a wieder eingefügt: Der nächste Versuch entfernt a. Verspätete Wirkung und unbekannter Ausgang: slice-674 | „Zu entfernen“ endet mit dem ersten Lesen |
| Einzelwert entfällt | B, `PRV-CT-99` | Ein von Hand geändertes Feld ohne `UNION` ist nach dem Entfall leer | Von Hand geänderter Wert bleibt stehen |
| Geheimes Listenfeld | B, `PRV-CT-100` | Entfällt ein Eintrag eines Felds mit `UNION` und `secret`, enthält der geschriebene Wert ihn nicht | Kein Auftrag beim Entfall eines Eintrags |
| Liste offener Klassen bei der Art `target` | B, `PRV-CT-141`, Teilfall „Art `target`“ | Connector ohne Nachweis für `partsGuarded`: `unguardedClasses` ist leer (slice-541), und eine Anlage läuft. Erstübernahme: slice-673 | Bindung an das ganze Ziel nennt Klassen |

**Anlage ohne Wirkung auf Vorhandenes** (`SPEC-678` Nr. 1;
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Anlage nur mit Nachweis | B, Zusatz nach `SPEC-678` Nr. 1 | Die Umsetzung hat `PTC-CT-01` für `CREATE` und `UPDATE` bestanden, `PTC-CT-22` nicht: Die Freigabe der Bindung gelingt; `CREATE` endet ohne Aufruf `QUARANTINED` mit `CAPABILITY_MISSING`, `UPDATE` derselben Klasse läuft. Eine Klasse mit Nachweis in derselben Bindung wird angelegt | `CREATE` ohne Nachweis gesendet; Nachweis einer anderen Klasse genügt; auch das Ändern abgewiesen |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ausgang des Schreibaufrufs | bestätigt und gelesen · nur bestätigt · unbekannt (Übergang) |
| Nachweis der Klasse (`PTC-CT-01`, `PTC-CT-22`) | bestanden · fehlt · anderer Kontext · in einem von zweien; Bedarf verlangt Anlage · andere Operation |
| Älterer Auftrag der Ressource, jüngerer ist ein Entzug | keiner · ausstehend · Schreibaufruf läuft · `QUARANTINED`; lesbar · nicht lesbar |
| Lease des Auftrags | verlängert zwischen zwei Aufrufen · mit `PROCEED` · läuft während eines Aufrufs ab · läuft ohne schreibenden Aufruf ab; übernommen · nicht |
| Umsetzung des Connectors in der Instanz | freigegebene · andere Identität oder Version · fehlt |
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED`; je schon einmal `ACTIVE` · nie |
| Anstoß | Schleife vor dem Startsignal · danach · zwei Instanzen · nicht gebunden |
| Quelle der Zugangsdaten | Test · keine (G-1) |
| Stand eines Inhalts | hinzuzufügen · bestätigt · zu entfernen; Inhalt ist Anwesenheit, Aktivsein, Mitglied, Eintrag eines Felds mit `UNION`, Wert eines anderen Felds oder ein Feld mit `secret` als Ganzes |
| Abweichung | keine · Inhalt fehlt · zusätzlich · Ressource fehlt; gefunden durch einen Entzug · einen anderen Auftrag |
| Komposition | ohne IAM (G-4) |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`), erfüllt: Ein Reviewer hat die Übergangsfälle, E-2 bis E-4, NW-2 bis NW-4, die Fälle
der Bibliothek und die Aufteilung der Zellen auf slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741, 734 und 716
gegen die Spezifikation gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`. Der Planner hat über die
weitere Teilung entschieden: keine (§6). Bericht: [Plan-Review zur
Teilung](../../../reviews/2027-01-01-slice-541-839-840-plan-review.md); dessen Befunde F-5 bis F-7 stehen in §3.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) liegt in `done/`. Die Closure von
  [wave-004-kern](../wave-004-kern.md) ist keine Bedingung.
- Die Antwort zur Übergabe der Nachweise steht gegengelesen in der Spezifikation.
- Erfüllt: [slice-574](../done/slice-574-fehlerabbildung-an-driven-port-aufrufen-halten.md) liegt in `done/`.
- Erfüllt: Das Lastenheft 0.136.0 ist freigegeben und steht auf `main`; `SPEC-301` Nr. 6 a) (1) bis (3) und Nr. 1 f),
  `SPEC-210` und `SEC-31` nennen dort die Sperre des Mandanten während eines laufenden Versuchs (ZL-13).
- Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und keiner ändert `.a-check.yml` oder den Signaturstand
  der Ports.
- Erfüllt: Der Nutzer hat den Bau am 2027-01-01 freigegeben; die Freigabe von slice-541 umfasst diesen Teil und
  slice-840.

**Bindung nach außen:** in `done/`, bevor
[slice-840](slice-840-reihenfolge-abweichung-und-entscheidung-der-bibliothek.md) und
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md) beginnen; slice-838
nutzt die Schnittstelle zu `BGW-SC-10`. Kein Release der Bibliothek vor slice-687.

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

- **Umfang:** Auch ohne slice-840 bleibt dieser Teil der größte. Er wird nicht weiter geteilt; das Review liest ihn in
  zwei Gängen: zuerst Worker, Lease und Übergangsfälle, dann Nachweise, Zeitgrenzen und nicht lesbare Zeilen. Muss er
  doch geteilt werden, liegt die Naht bei NP-1 bis NP-4, `BGW-SC-10` und dem Baustein in `blf-model`. — **Ausgang:** bei
  der Closure.
- **Entzug und steckengebliebener Auftrag:** Ein unbekannter Ausgang sperrt die Ressource bis slice-674 auch für einen
  Entzug, weil bis dahin kein Lesen die Sperre löst. Das ist die einzige Lage, in der hier ein älterer Auftrag einen
  Entzug auf Dauer aufhält; G-1 bis G-4 und das fehlende Release verhindern die Folge. — **Ausgang:** bei der Closure.
- Bis zum Umzug bestehen zwei Zustandsmaschinen. Ein Fehler, den der Bau hier in der heutigen findet, wird an beiden
  Stellen behoben oder als Vermerk an slice-660 gegeben. — **Ausgang:** bei der Closure.
- Bis slice-840, 681, 673, 675, 674, 678, 733, 741, 734, 716, 666, 676, 682 bis 695, 697 und 698 folgt die Bibliothek
  der Spezifikation nur mit den Übergangsfällen aus §3. Verhindert ist die Folge durch G-1 bis G-4 und dadurch, dass es
  kein Release gibt. — **Ausgang:** bei der Closure.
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
