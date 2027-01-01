# Slice slice-657: Zugangsdaten je Zielbindung zuordnen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i), j) ·
[ADR-0170](../../adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (`APPLIED` ohne
`PROCEED`), [ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md) (Löschen nach dem
Wechsel), [ADR-0191](../../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md) (Kennzeichen je Zugang),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0196](../../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) (gemeinsame Regel zum nicht
gezeigten Inhalt) ·
[ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md) (verschwiegenes Objekt und Mitglied)

**Berührte Spec-Stellen:** `SPEC-357` · `SPEC-440` Nr. 6 · `SPEC-446` · `SPEC-674` Nr. 4 · `SPEC-675` Nr. 5 f) ·
`SPEC-677` Nr. 2 a), e) und Nr. 3 · `SPEC-678` Nr. 1 · `ARC-090`, `ARC-223` · `SPEC-681`, `SPEC-682` · `SPEC-057`
(`SEC-540`, Teil „kein verifizierter Entzug, geschuldet und gemeldet“)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Der Betreiber ordnet jeder Zielbindung ihre Zugangsdaten zu; erst damit kann eine Fachdomäne außer `iam` in
ein Zielsystem schreiben, und ohne passende Zuordnung greift die Bibliothek weder auf Ziel noch auf Zugangsdaten zu.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der Operator hat den Schnitt am
2026-12-23 freigegeben, zunächst allein das Anlegen der Pläne.

**Überschneidung mit `iam`:** Ab hier schreibt mehr als eine Fachdomäne. Dass keine den Bereich eines Ziels von `iam`
beansprucht, prüft die Bibliothek gegen die Bindungen, die
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) überträgt; deshalb liegt er davor.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht gezeigter Inhalt nach einer anderen `connectorVersion` (`PRV-CT-169`) —
  [slice-685](slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md). Hier kommt der Zugang zur selben
  Regel hinzu.
- Ausweg bei wirklich fehlender Ressource — [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md).
- Zuordnung bei einer Ablösung (Teilfall aus `PRV-CT-84`) —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `ssh` an einer Gegenstelle, in der Zuordnung und in `TargetSession.endpoints` —
  [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md). Bis dahin gibt es das Feld nicht, und kein
  Connector baut eine SSH-Verbindung als Transportabsicherung auf.
- `peerTrust` vor der Übergabe aus `PRV-CT-87` —
  [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md) (`tls`, TB-15) und
  [slice-725](slice-725-ssh-je-zielbindung-einstellen-und-durchsetzen.md) (`ssh`, SB-12); die Felder entstehen dort.
- Entfernen, das einen Zugang erweitert, und Zurückhalten je Bindung —
  [slice-658](slice-658-erweiterndes-entfernen-und-zurueckhalten-je-zielbindung.md). Bis dahin gilt jedes Entfernen als
  einschränkend. Deshalb bindet bis slice-672 keine Hauptquelle eine andere Fachdomäne als `iam` an die Bibliothek;
  Beispiel-Fachdomänen gibt es allein im Test (G-5). Kein Release vor
  [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).
- Gegenstelle der Ziele von `iam` am produktiven Pfad —
  [slice-250](slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md).
- `PTC-CT-36`, der Beleg des Connectors — geliefert mit
  [slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md); `confirmAbsence` bei einem
  verschwiegenen Objekt — [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md) (AB-10).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Zuordnung:** `DOMAIN_TARGET` in der Übergabe des Betreibers mit Prüfung, Belegung über Mandanten, Audit und
      Zugangskennung; die Zellen zu `PRV-CT-83`, `PRV-CT-85` und `PRV-CT-139` sind grün, ihre Mutationen rot.
- [ ] **Ausführung:** Prüfung der Zuordnung vor jedem Zugriff, Verhalten nach Kontowechsel, Restore und Neustart; die
      Zellen zu `PRV-CT-84`, `PRV-CT-86`, `PRV-CT-87`, `PRV-CT-102`, `PRV-CT-144`, `PRV-CT-153`, `PRV-CT-158`, den
      verschwiegenen Inhalten aus `PRV-CT-220` und der `accessId` aus `PRV-CT-105` und `PRV-CT-109` sind grün, ihre
      Mutationen rot. Sie lösen G-1 bis G-3 aus
      [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und
      [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md) und U-1 aus
      [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) ab: Testquelle und Beispiel entfallen,
      die Vertragsfälle nutzen die Zuordnung.
- [ ] **Connector-Vertrag:** `PTC-CT-09` und `PTC-CT-10` laufen gegen den Fake-Connector und jeden gebauten Connector.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: `PRV-CT-14`, `PRV-CT-24`, `PRV-CT-27` und `PRV-CT-98` bis `PRV-CT-102`, `PRV-CT-168` und `PRV-CT-169`
      bleiben grün; `TargetBinding` erhält kein Feld für Zugangsdaten.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert Übergabe und Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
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
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/OperatorBindings.kt` | update | Art `DOMAIN_TARGET` mit `domainId`, `OperatorDeclarations.domainTargetAccess` (`SPEC-357`) |
| `blf/core/blf-security/`: `OperatorBindingValidation.kt`, `AdoptOperatorBindings.kt`, `OperatorBindingChanges.kt`, `OperatorBindingRecords.kt`, `OperatorBindingCodec.kt`, `blf-security.yaml` | update | Prüfung, Belegung über Mandanten, Übernahme, Audit und Zugangskennung in `blf_operator_access` (`SPEC-357`, `SPEC-446`) |
| `blf/ports/blf-provisioning-api/` | update | `TargetSession.endpoints`, `BindingView.accessId` |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Prüfung der Zuordnung, Zugangskennung im Aufrufkontext |
| Betreiberanleitung der Release-Dokumentation | update | Zuordnung der Zugangsdaten je Zielbindung, Wechsel der Referenz, rein lesende Zugangsdaten der Fachdomäne außerhalb der Bibliothek ([ADR-0170](../../adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md)); fehlt dem Konto ein Leserecht, ruht auch der Entzug und der Zugang bleibt offen, bis das Recht besteht und eine berechtigte Person den Auftrag mit `RESUME` freigibt ([ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md)) |
| Connector-Vertrag des Testkits und seine Läufe | update | `PTC-CT-09`, `PTC-CT-10` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Vertragsfälle `PRV-CT-83` bis `PRV-CT-87`, Teilfälle des Zugangswechsels aus `PRV-CT-102`, `PRV-CT-144`, `PRV-CT-153` und `PRV-CT-158`, `accessId` aus `PRV-CT-105` und `PRV-CT-109`, verschwiegenes Objekt und Mitglied aus `PRV-CT-220` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |
| `.a-check.yml`, `tools/repo/architecture/beispiele/`, `harness/sensors/architecture-check.md` | update | G-5 mit rotem Beispiel |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, I der
IAM-Anschluss, V eine Vertrags- oder Signaturprüfung.

**Bau-Zellen zur Zuordnung der Zugangsdaten** (`SPEC-357`, `SPEC-674` Nr. 4, `SPEC-675` Nr. 5 f), `SPEC-677` Nr. 2 a)
und e), Nr. 3, `SPEC-678` Nr. 1; [ADR-0170](../../adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Gleiche Referenz im Mandanten | B, `PRV-CT-83` | Beide Aufträge `VERIFIED`; der Connector erhält genau die zugeordneten Referenzen, Gegenstellen und die Workload-Identität, auch allein mit ihr und mit zwei Referenzen | Belegung je Bindung; `endpoints` oder Workload-Identität nicht übergeben |
| Belegung über Mandanten | B, `PRV-CT-83` | Dieselbe Referenz im zweiten Mandanten, je als `DOMAIN_TARGET`, `TARGET` und Quelle: `OPERATOR_BINDING_INVALID`, Stand unverändert, der andere Mandant nicht genannt | `DOMAIN_TARGET` nicht in der Belegung; Vergleich je Art; Fehler nennt den Mandanten |
| Form der Zuordnung | B, `PRV-CT-83` | `domainId` `iam`, weder Referenz noch Workload-Identität, `targetId` und `settings` sind je abgewiesen | je Regel: Prüfung fehlt |
| Eindeutige Kennung | B, `PRV-CT-83` | Punkt in `bindingId` und Kennung einer anderen Fachdomäne sind bei der Vorlage `SCHEMA_VALIDATION_FAILED`, bei der Übergabe `OPERATOR_BINDING_INVALID` | Form oder andere Fachdomäne nicht geprüft, je für Vorlage und Übergabe |
| Vorbehalt der Kennungen | B, `PRV-CT-83` | `targetKind` gleich der Kennung eines ausgelieferten Adapters ist angenommen | Vorbehalt gilt auch für `DOMAIN_TARGET` |
| Nicht in der Liste für `iam` | I, `PRV-CT-139` | Eine Übergabe mit `TARGET` und `DOMAIN_TARGET`: `adopted` erhält allein die Bindungen mit `TARGET` | Liste enthält `DOMAIN_TARGET` |
| Prüfung vor dem Zugriff | B, `PRV-CT-84` | Ohne passende Zuordnung, je fehlend, mit anderem Port, anderem `adapterType` und anderer Fachdomäne, werden weder `SecretProvider` noch Connector gerufen | `SecretProvider` vor der Prüfung gerufen; je Angabe: nicht verglichen |
| Nur diese Bindung | B, `PRV-CT-84` | `READY`; Bindung bleibt `ACTIVE` mit gleicher `version`, ihr Auftrag `RETRYABLE` mit `BINDING_VIOLATION` und unveränderten `attempts`; die andere Bindung arbeitet | Initialisierung scheitert; Bindung wird `BLOCKED`; Auftrag wird `QUARANTINED`; Versuch zählt |
| Meldung einmal | B, `PRV-CT-84` | Über drei Runden eine Abweisung im Audit und bei einer Schutzmaßnahme ein `PROTECTIVE_MEASURE_BLOCKED` | Ereignis je Runde |
| Sicht und Bestandslauf | B, `PRV-CT-84` | `findings` nennt `BINDING_VIOLATION`, ein Bestandslauf beginnt nicht | Befund fehlt in der Sicht; Bestandslauf beginnt |
| Log nach der Übergabe | B, `PRV-CT-84` | Je ein `WARN` für die Bindung ohne Zuordnung und für eine Zuordnung mit unbekannter `bindingId`, keiner für die passende | `WARN` fehlt, je für Bindung und Zuordnung; Eintrag auch für die passende Bindung |
| Nachgereichte Zuordnung | B, `PRV-CT-84` | Nach der Übergabe läuft der Entzug ohne Freigabe und ohne weiteres Warten | Übergabe setzt den Auftrag nicht fällig; Freigabe verlangt |
| Wechsel ohne Freigabe | B, `PRV-CT-85` | Bindung bleibt `ACTIVE` mit gleicher `version`; der offene Entzug läuft mit der neuen Referenz; genau ein `OPERATOR_BINDING_CHANGE` mit `bindingId` | Bindung wird `PROPOSED` oder `BLOCKED`; Ereignis fehlt |
| Zugangskennung | B, `PRV-CT-85` | Neu bei neuer Referenz, gleich bei neuem Wert, dieselbe bei Rückkehr, je Fachdomäne verschieden | Aus der Referenz berechnet; bei Rückkehr neu; über Fachdomänen gleich; neuer Wert ergibt neue Kennung |
| Wechsel zwischen zwei Aufrufen | B, `PRV-CT-85` | Kein weiterer Aufruf mit der alten Session, danach Vorab-Abgleich und `VERIFIED` | Zugangskennung je Aufruf nicht geprüft |
| Neue Fassung lässt den Zugang | B, `PRV-CT-105`, `PRV-CT-109` | Nach der Freigabe einer Fassung mit anderem Teil oder anderem Prüfwert ist `accessId` gleich, und jede neue Session trägt dieselbe Zuordnung | Freigabe vergibt eine neue Zugangskennung |
| Nichts offengelegt | B, `PRV-CT-85` | Weder Referenz noch Wert noch Hash in Lesesicht, Audit, Fehler, Log, Trace und Metrik | Referenz im Audit oder in der Lesesicht |
| Unbekannter Ausgang ohne Beleg | B, `PRV-CT-86` | Connector ohne bestandenen Fall `PTC-CT-15`: Ohne Nachweis über beide Konten kein Schreibaufruf, für die Schutzmaßnahme `PROTECTIVE_MEASURE_BLOCKED`; mit Nachweis oder nach Rückkehr läuft der Entzug | Zugangskennung nicht im Aufrufkontext |
| Unbekannter Ausgang mit Beleg | B, `PRV-CT-86`, eigener Lauf | Connector mit bestandenem Fall `PTC-CT-15`: Der Entzug wird unter B sofort gesendet; eine Erweiterung wartet | Entzug wartet trotz Beleg auf den Nachweis über beide Konten; Erweiterung läuft mit |
| Abwesenheit unter neuem Zugang | B, `PRV-CT-86` | `ABSENT` unter B erfüllt keinen Entzug und führt zu keiner Anlage, auch beim zweiten Mal; nach einem `FOUND` unter B zählt ein späteres | `ABSENT` unter neuem Zugang zählt; ein früheres `ABSENT` gilt als vorgefunden |
| Nie gelesene Anlage | B, `PRV-CT-86` | Nach `APPLIED` ohne Lesen ist ein Entzug bei `ABSENT` nicht erfüllt; eine übernommene, nie beschriebene Ressource wird nicht angelegt | Ein Schreibaufruf genügt auch für einen Entzug; Bedingung gilt ohne jeden Schreibaufruf als erfüllt |
| Kein dauerhafter Stillstand | B, `PRV-CT-86` | Eine Anlage mit Timeout ohne Wirkung wird unter demselben Zugang fortgesetzt, ebenso eine in `APPLIED`, die nie gelesen wurde und im Ziel fehlt, bei weiter verlangter Anwesenheit; eine unter A abgebrochene, deren Ausgang unter A als nicht gewirkt geklärt ist, legt ihr Auftrag unter B an; verifiziert Gelöschtes ist unter B neu anlegbar | Schreibaufruf genügt auch für die Anlage nicht; Ausnahme fehlt, je für verifiziert gelöscht und für geklärte Anlage |
| Unsichtbarer Inhalt | B, `PRV-CT-86` | Der Entzug eines unter B fehlenden Mitglieds oder Feldwerts sendet genau einen Aufruf, auch nach abgebrochenem Versuch; bei `REJECTED` `QUARANTINED` | Entzug ohne Aufruf `VERIFIED`; Regel nur beim ersten Lesen; `REJECTED` gilt als erfüllt |
| Restore und Neustart | B, `PRV-CT-87` | Mit und ohne Restore-Angabe vor der Übergabe kein Zugriff auf Ziel oder Zugangsdaten; danach läuft der Entzug, der erweiternde Auftrag bleibt nach Restore `HELD` | Stand der Sicherung gilt; Auftrag vor der Übergabe übernommen |
| Startfenster | B, `PRV-CT-87` | Übergabe kurz nach `READY` ohne Meldung und ohne Höchstwartezeit; ohne Übergabe je Auftrag eine Meldung und höchstens drei Übernahmen über drei Höchstwartezeiten | Meldung bleibt ganz aus; Übergabe setzt ihn nicht fällig; gemeldeter Auftrag wird ohne Grenze übernommen |
| Lesesicht vor der Übergabe | B, `PRV-CT-87`, Lesesicht | Je nach Neustart, Restore mit und ohne Angabe: Vor ihrer Übergabe zeigt die Instanz `accessId` leer und `BINDING_VIOLATION` in `findings`, während eine zweite mit gelungener Übergabe die Zuordnung zeigt; nach der eigenen Übergabe zeigen beide dieselbe `accessId` wie zuvor | Sicht liest die gespeicherte Zuordnung; `findings` ohne `BINDING_VIOLATION`; Übergabe nach Neustart oder Restore vergibt eine neue Kennung |
| Zugang aus dem Verlustfenster | B, `PRV-CT-87`, Lesesicht | Ein Zugang, der erst nach der Sicherung hinzukam, erhält nach dem Restore mit seiner Übergabe eine neue `accessId`, auf beiden Instanzen dieselbe | Zugang bleibt ohne Kennung; jede Instanz vergibt eine eigene |
| Zwei Instanzen | B, `PRV-CT-87` | Die Instanz mit Übergabe führt auch einen von der anderen gemeldeten Auftrag ohne Wartezeit aus; zu einem Auftrag, der bei ihr vorübergehend scheitert, meldet die andere nichts | Gemeldeter Auftrag wartet auch dort; `claim` mit dem aktuellen Zeitpunkt |
| Gesperrter Mandant | B, `PRV-CT-87` | Kein Zugriff auf Ziel oder Zugangsdaten | Mandantensperre vor dem Zugriff nicht geprüft |
| Verschwiegenes Objekt | B, `PRV-CT-220`, Verschwiegenes Objekt | Das Ziel verschweigt ein unter demselben Zugang vorgefundenes Objekt; der Connector meldet `UNREADABLE` mit Grund. Je eigener Lauf `DELETE`, Entzug eines Mitglieds und Schutzmaßnahme mit `ABSENT`: nicht `VERIFIED`, gemeldet nach `QUARANTINED`, die Schutzmaßnahme als `PROTECTIVE_MEASURE_BLOCKED`; `inSync` falsch, kein `CREATE`, Eigentumsnachweis und Kennung bleiben. Danach lesbar und `RESUME`: Entzug gesendet und `VERIFIED` | `UNREADABLE` erfüllt den Entzug; es löst `CREATE` aus; Eigentumsnachweis oder Kennung entfällt; Meldung fehlt; `inSync` wahr |
| Verschwiegenes Mitglied | B, `PRV-CT-220`, Verschwiegenes Mitglied | Das Objekt ist sichtbar, das zu entziehende Mitglied verschwiegen, der Connector meldet `UNREADABLE`: wie „Verschwiegenes Objekt“, und keine Vorlage mit `missingMembers` | Verschwiegenes Mitglied gilt als entfernt; es wird als fehlend vorgelegt |
| Leserecht | Connector-Vertrag, `PTC-CT-09` | Ohne Leserecht, soweit das Ziel es erkennen lässt, `UNREADABLE`; Verschwiegenes prüft `PTC-CT-36` (slice-681). Das Entfernen eines unsichtbaren Mitglieds ist `REJECTED` | `ABSENT` statt `UNREADABLE`; kürzere Menge; `APPLIED` für ein unsichtbares Mitglied |
| Gegenstelle | Connector-Vertrag, `PTC-CT-10` | Zu einer Gegenstelle außerhalb von `endpoints` entsteht keine Verbindung; der Token-Abruf innerhalb gelingt | Weiterleitung verfolgt; Token-Abruf abgewiesen |
| G-5 | V, `make architecture-check` | Keine Hauptquelle außerhalb von `open-iam-provisioning` bindet eine Fachdomäne an die Bibliothek; `make architecture-fixtures` führt ein rotes Beispiel | Hauptquelle der Referenzanwendung bindet eine zweite Fachdomäne |

**Bau-Zellen zu Abweichung und gewollter Änderung** (`SPEC-677` Nr. 4, Nr. 7 und Nr. 8;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Wechsel des Zugangs | B, `PRV-CT-102` | Ein bestätigtes Mitglied entfällt nach dem Wechsel und ist unter dem neuen Zugang unsichtbar: genau ein Aufruf, erst danach `VERIFIED` | Unsichtbarer Inhalt beendet „zu entfernen“ |
| Nichts gesendet nach dem Wechsel | B, `PRV-CT-144` | Das zu entziehende Mitglied ist für den neuen Zugang unsichtbar, der Connector meldet `APPLIED` ohne `PROCEED`: nie `VERIFIED`, `RETRYABLE`, `readRetries` steigt, am Ende `QUARANTINED` und gemeldet. Wurde eine andere Operation derselben Übernahme gesendet: ebenso, allein `attempts` steigt. Gegenprobe mit gleichem Zugang: `VERIFIED` | `APPLIED` ohne `PROCEED` gilt als gesendetes Entfernen; `PROCEED` einer anderen Operation derselben Übernahme zählt für `APPLIED` |
| Nicht geführtes Objekt | B, `PRV-CT-153` | Befund `OWN` und Löschfreigabe, danach ein anderer Zugang, der das Objekt nicht sieht: nicht `VERIFIED` | `ABSENT` unter dem neuen Zugang bestätigt das Löschen |
| Aufgegebener Entzug | B, `PRV-CT-158` | a unter Zugang 1 bestätigt, Zugang 2 sieht a nicht, Entzug abgewiesen, `DISCARD`: Nach einem Bestandslauf unter Zugang 2 ohne a bleibt `inSync` falsch. Eine neue Schutzmaßnahme gegen a sendet einen Aufruf und ist erst nach `APPLIED` und Lesen `VERIFIED`. Eigener Lauf: Bestandslauf unter Zugang 1 ohne a: `inSync` wahr | Ein Lesen unter anderem Zugang beendet das Kennzeichen; das Kennzeichen führt keine Zugangskennung |
| Wechsel mit Werten je Versuch | B, `PRV-CT-143`, Teilfall „Zugang gewechselt“ | Fachdomäne mit `AttemptValues`; das neue Konto zeigt das zu entziehende Mitglied nicht, `prepareComplete` würde `REFUSED` liefern: Der Entzug wird gesendet, `prepareComplete` folgt erst nach `APPLIED` und erneutem Lesen. Weist das Ziel ab: `QUARANTINED` ohne `prepareComplete` | Ein nicht gezeigter Entzug gilt ohne Aufruf als bestätigt |

**Satz zum Leserecht** ([ADR-0225](../../adr/0225-leserecht-des-connectors-belegen.md), Fitness Function „`UNREADABLE`
erfüllt einen Entzug“ in `make contract-test`): „Verschwiegenes Objekt“ und „Verschwiegenes Mitglied“. Den Connector
prüft slice-681, die übrigen Teile von `PRV-CT-220` tragen die dort genannten Slices.

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Zuordnung der Zugangsdaten | noch nicht übergeben · fehlt · passt nicht · passt; seit dem letzten Aufruf unverändert · gewechselt · zurückgekehrt |
| Referenz | im Mandanten einmal · mehrfach · in einem anderen Mandanten, je als `DOMAIN_TARGET`, `TARGET` und Quelle |
| Ausgang des letzten Aufrufs unter dem früheren Zugang | bestätigt und gelesen · nur bestätigt · unbekannt, je mit und ohne bestandenen Fall `PTC-CT-15` |
| Lesen unter dem neuen Zugang | `FOUND` · `ABSENT` · Inhalt fehlt im Ergebnis |
| Lesen unter demselben Zugang | `FOUND` · `UNREADABLE`, weil das Ziel Objekt · Mitglied verschweigt; danach wieder lesbar |
| Instanzen | eine · zwei, eine ohne Übergabe; je Lesesicht vor · nach der eigenen Übergabe |
| Zugang nach einem Restore | in der Sicherung · erst danach hinzugekommen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat „Lesesicht vor der Übergabe“, „Zugang aus dem Verlustfenster“,
„Verschwiegenes Objekt“ und „Verschwiegenes Mitglied“ gegen die Spezifikation gelesen; der Bericht liegt nach der
Vorlage unter `docs/reviews/`. Alle vier sind noch ungeprüft.

**Start** (`next` → `in-progress`):
[slice-810](slice-810-zeiten-eines-auftrags-in-der-lesesicht.md) und
[slice-669](slice-669-werte-eines-auftrags-je-versuch-in-der-bibliothek.md) liegen in `done/`, und kein Slice
in `in-progress/` ändert `SPEC-357` oder nennt in §3 `blf-security`. Kein Slice in `in-progress/` nennt in §3
`blf-provisioning` oder `open-iam-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md)
beginnt; kein Release der Bibliothek vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bau verlangt eine Änderung, die jeder gebaute Connector
  umsetzen muss; dann trägt ein eigener Slice die Connectoren.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- [slice-250](slice-250-zugangsdaten-des-ziels-an-die-gegenstelle-binden.md) bindet Zugangsdaten und Gegenstelle für
  `iam` und fasst dieselben Verbindungswege an wie `TargetSession.endpoints`. Wer als Zweiter startet, liest §3 gegen
  den Bestand. — **Ausgang:** bei der Closure.
- `PTC-CT-09` und `PTC-CT-10` können an einem gebauten Connector eine Änderung verlangen, die einen eigenen Lauf
  braucht; dann gilt die Rückführung nach §4. — **Ausgang:** bei der Closure.
- [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) nennt den Kontowechsel, nach dem
  Bestätigtes als fehlend erscheint. — **Ausgang:** entfallen: Sie ist seit
  2026-12-23 angenommen, die Zellen stehen in §3.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md); die Treffer aus
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) §6 und §8 gelten auch hier.

Alle berührten Sub-Areas GF.
