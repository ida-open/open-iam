# Slice slice-658: Erweiterndes Entfernen und Zurückhalten je Zielbindung

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), h),
i), j) · [ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md),
[ADR-0172](../../adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md),
[ADR-0181](../../adr/0181-zurueckhalten-bei-der-initialisierung.md),
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md) (Teilfall mit `absenceGrants`),
[ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md) (`absenceGrants`),
[ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md) (`absenceGrants`),
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) (`absenceGrants`),
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) und
[ADR-0209](../../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) (erweiternde Entfernung),
[ADR-0218](../../adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md) (Lesen vor `HELD`),
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (Leeren mit leerer Menge),
[ADR-0236](../../adr/0236-schutzmassnahme-oeffnet-keinen-zugang.md) und
[ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 1 und Nr. 5, darin a) und b) · `SPEC-678` Nr. 2 · `SPEC-676` Nr. 1 e) und
Nr. 3 · `SPEC-677` Nr. 1, Nr. 2 e), Nr. 6 und Nr. 7 b), f) · `SPEC-1014` · `SPEC-455` Nr. 2 · `SPEC-674` Nr. 3 e) ·
`SPEC-428` Nr. 1 · `SPEC-679` Nr. 2 · `ARC-222`, `ARC-223` · `SPEC-681`, `SPEC-682` (darin `PRV-CT-226`, `PRV-CT-227`
ohne den Deskriptor, die Ablösung und `iam`, und aus `PRV-CT-225` das Löschen mit `absenceGrants` und `ports` {9, 10})

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Entfernen, das einen Zugang öffnet, gilt als Erweiterung und wartet auf dieselben Freigaben; eine Fachdomäne
kann erweiternde Aufträge einer Zielbindung zurückhalten, auch schon bei der Initialisierung, ohne Entzüge anzuhalten.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der Operator hat den Schnitt am
2026-12-23 freigegeben, zunächst allein das Anlegen der Pläne.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Übergang der Ursachen bei einer Ablösung (Teilfall aus `PRV-CT-97`) —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Stilllegung trotz eines angehaltenen Entfernens, das immer Zugang erweitert —
  [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-23 bis SR-26).
- Öffnendes Entfernen nach dem Anwenden des Löschprotokolls (`E2E-065` (f) bis (q), (s), (w)) —
  [slice-672](slice-672-oeffnendes-entfernen-nach-dem-loeschprotokoll-zurueckhalten.md). Deshalb gilt G-5 aus slice-657
  über diesen Slice hinaus bis dorthin.
- Eine Bindung in `RETIRED` bei der Abfrage nach `PRV-CT-119` —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md), der den Zustand außerhalb von `iam` baut.
- Eine Ersetzung, die die Bibliothek über zwei Ressourcen selbst ordnet: Die Reihenfolge hält die Fachdomäne ein
  ([ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md)).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Erweiterndes Entfernen:** Angaben an Klasse, Mitgliedern und Feld, Einstufung und Reihenfolge nach
      [ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md); die Zellen zu `PRV-CT-89`, `PRV-CT-90`,
      `PRV-CT-92`, `PRV-CT-93`, `PRV-CT-117`, `PRV-CT-141`, `PRV-CT-152` und `PRV-CT-156`, „Zurückgekehrter
      weiterer Wert“ (`PRV-CT-05`), die vier zur Übernahme und
      die zu [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) sind grün, ihre Mutationen rot,
      und `PTC-CT-11` läuft. Die drei Angaben haben keine Voreinstellung; eine öffnende Entfernung für eine
      Schutzmaßnahme ist zurückgehalten (O-1 bis O-11, `PRV-CT-226`), und die zwei Zellen zu `PRV-CT-225` sind grün.
      Eine Bindung, die `NEVER` angibt, wo der Connector das Öffnen nicht ausschließt, ist abgewiesen (L-1 bis L-7);
      L-1 ersetzt E-10 aus slice-541, „Fall → Ziel“ nennt es (`make umzugsbilanz`).
- [ ] **Zurückhalten je Bindung:** `holdExtensions`, `releaseExtensions`, `confirmEnvironment` und Höchstalter nach
      [ADR-0172](../../adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md); die Zellen zu `PRV-CT-94` bis
      `PRV-CT-97` und zu `PRV-CT-109` sind grün, ihre Mutationen rot.
- [ ] **Zurückhalten bei der Initialisierung:** Vertrag `InitializationHoldCheck` und seine Abfrage nach
      [ADR-0181](../../adr/0181-zurueckhalten-bei-der-initialisierung.md); die Zellen zu `PRV-CT-10`, `PRV-CT-118` und
      `PRV-CT-119` sind grün, ihre Mutationen rot, und die Anwenderdokumentation nennt, dass die Fachdomäne vor
      `releaseExtensions` ihren Stand angleicht.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: `PRV-CT-04`, `PRV-CT-08`, `PRV-CT-09`, `PRV-CT-19`, `PRV-CT-21`, `PRV-CT-25`, `PRV-CT-26` und
      `PRV-CT-98` bis `PRV-CT-102` bleiben grün; `ErrorCode` bleibt unverändert.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert die Initialisierung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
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
| `blf/ports/blf-provisioning-api/` | update | Angaben zur Wirkung des Entfernens an Klasse, Mitgliedern und Feld, `confirmationMaxAge`, `ExtensionHold`, `HoldReason`; `holdExtensions`, `releaseExtensions`, `confirmEnvironment` und ihre Werte in `AuthorityOperation` (`SPEC-675`, `SPEC-677` Nr. 6) |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Einstufung am Istzustand, Leeren vor Löschen, `blf_prov_extension_hold`; `blf_prov_resource` hält den Beginn des Zurückhaltens je Feld und für die Mitglieder |
| `blf/ports/blf-provisioning-api/`, `blf/core/blf-provisioning/` | update | Vertrag `InitializationHoldCheck`; Abfrage je Bindung in `checkBindings`, Ursache, Logeintrag und Audit (`SPEC-674` Nr. 3 e), `SPEC-677` Nr. 6 f)) |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | Ersatz einer Ressource, deren Löschen öffnet, Zurückhalten und Höchstalter mit der Voraussetzung gleich gehender Uhren, `InitializationHoldCheck` und das Angleichen des Stands vor `releaseExtensions`; welche Angabe zur Wirkung des Entfernens zu welcher Angabe des Connectors passt |
| Connector-Vertrag des Testkits und sein Lauf | update | `PTC-CT-11` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Vertragsfälle `PRV-CT-89`, `PRV-CT-90` und `PRV-CT-92` bis `PRV-CT-97` (`PRV-CT-88` und `PRV-CT-91` sind nicht vergeben), `PRV-CT-118`, `PRV-CT-119`, `PRV-CT-226` und `PRV-CT-227`, Teilfälle aus `PRV-CT-225`, `PRV-CT-10`, `PRV-CT-117`, `PRV-CT-152`, `PRV-CT-156`, `PRV-CT-143`, `PRV-CT-99`, `PRV-CT-100` und `PRV-CT-102` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector; Klassen der bestehenden Fälle geben `false` bzw. `NEVER` an, wo der Fall nichts sagt |
| Metrikliste des Telemetrie-Adapters | update | `blf.provisioning.protective.withheld.age` (`SPEC-1014`, `SPEC-455` Nr. 2) |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | IAM-Anschluss für `PRV-CT-93`, `PRV-CT-95` und `PRV-CT-118` |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, I der
IAM-Anschluss, V eine Vertrags- oder Signaturprüfung.

**Bau-Zellen zum Entfernen, das einen Zugang erweitert** (`SPEC-675` Nr. 1, `SPEC-676` Nr. 1 e) und Nr. 3, `SPEC-677`
Nr. 1; [ADR-0171](../../adr/0171-entfernen-das-einen-zugang-erweitert.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Öffnendes Löschen | B, `PRV-CT-89` | Unter der Restore-Sperre sind die Einträge sofort entfernt und verifiziert, das `DELETE` ist `HELD` ohne Versuchsverbrauch und läuft nach der Freigabe; `DISABLE` ebenso | `DELETE` bzw. `DISABLE` mit `absenceGrants` als einschränkend eingestuft |
| Andere Klassen | B, `PRV-CT-89`; V, `make port-signaturen-check` | Die Klasse mit `absenceGrants = false` ist sofort gelöscht; die Angabe hat keine Voreinstellung | Klasse mit `absenceGrants = false` wird zurückgehalten; `absenceGrants` erhält eine Voreinstellung |
| Leeren vor Löschen | B, `PRV-CT-89` | Auch ohne Restore wird vor dem Löschen geleert; Leeren `REJECTED`: `QUARANTINED`, kein `DELETE` | Leeren fehlt; Leeren im erweiternden Auftrag; `DELETE` trotz abgelehnten Leerens |
| Abweisen vor Zurückhalten | B, `PRV-CT-89` | Ohne Eigentum `OWNERSHIP_MISSING`, ohne Löschfreigabe `REMOVAL_NOT_AUTHORIZED`, nie `HELD`, nichts geleert | `HELD` vor der Prüfung von Eigentum oder Löschfreigabe; Leeren ohne Löschfreigabe |
| Ersatz | B, `PRV-CT-89` | Die alte Ressource behält alle Einträge, bis die neue `VERIFIED` und die Löschfreigabe erteilt ist | Leeren oder Löschen ohne Löschfreigabe, sobald der Bedarf entfallen ist |
| Deaktivieren, das öffnet | B, `PRV-CT-117` | `DISABLE` nach `onLastDemand` mit `absenceGrants`: nichts geleert oder deaktiviert, `REMOVAL_NOT_AUTHORIZED`; nach der Freigabe geleert und deaktiviert | Deaktivieren verlangt mit `absenceGrants` keine Freigabe; geleert vor der Freigabe |
| Übernahme bei ungeklärtem Leeren | B, Zusatz nach `SPEC-675` Nr. 5 d) | Klasse mit `absenceGrants`, je eigener Lauf vor `DELETE` und vor `DISABLE`: Der leerende Aufruf steht noch in `calls`: `adopt` `WRITE_LOCKED` | Sperre übergeht den leerenden Aufruf |
| Erweiternde Entfernung in einer Übernahme | B, `PRV-CT-177` | Fremdes Objekt, der erweiternde Auftrag trägt eine erweiternde Entfernung: Der Marker geht ihr voraus, `ADOPTED`. Fachdomäne mit `RestoreHold`: gleich im gemischten Auftrag. Ein Deaktivieren mit Löschfreigabe steht in keinem Auftrag der Übernahme | Marker wartet auch auf eine erweiternde Entfernung, kein Abschluss; Übernahme deaktiviert ohne Löschfreigabe |
| Gescheiterte erweiternde Entfernung | B, `PRV-CT-177` | Sie scheitert und wird verworfen: Das Objekt trägt den Marker und gilt als fremd, kein weiterer Aufruf, auch nicht aus der neuen Ableitung und, eigener Lauf, nach einem Neustart vor dem nächsten Abgleich. Eine neue Übernahme gelingt, danach gilt es als eigen | Objekt gilt am geschriebenen Marker als eigen; Angabe zum Ende nicht gespeichert; sie bleibt nach `ADOPTED` |
| Verbotener Inhalt vor der erweiternden Entfernung | B, `PRV-CT-179` | Neustart, nachdem der Marker am fremden Objekt gesetzt ist und bevor die erweiternde Entfernung folgt; z, gegen das eine Schutzmaßnahme lebt, kommt hinzu: kein Aufruf für z vor `ADOPTED`, danach entfernt | Nach einem Neustart gilt das Objekt am eigenen Marker als eigen |
| Bedarf mit `DISABLED`, der öffnet | B, `PRV-CT-156` | Schutzmaßnahme m mit `DISABLED`, danach e entfallen: zuerst geleert, dann `DISABLE`, beides ohne Löschfreigabe. Eigener Lauf: e wechselt auf `DISABLED` und nennt a: geleert, `DISABLE`, danach `inSync` wahr und kein Hinzufügen von a; e wechselt zurück: `ENABLE` und a | `DISABLE` ohne vorheriges Leeren; geleerte Inhalte werden unter `DISABLED` wieder hinzugefügt; `DISABLED` verlangt eine Löschfreigabe |
| Leeren mit leerer Menge | B, `PRV-CT-225`, Löschen mit `absenceGrants` | Leere Menge für `sources`, danach `DELETE` | Leeren sendet nichts; `ports` mit `LAST` wird geleert |
| Leer heißt „alle“ | B, `PRV-CT-225`, `ports` {9, 10} | 9 bleibt, `HELD`; nach der Freigabe leer | Leere Menge unter der Sperre; 10 bleibt |
| Nicht geführtes Objekt | B, `PRV-CT-152` | Befund `OWN`, Bedarf `ABSENT` und Löschfreigabe unter der Restore-Sperre: sofort geleert, `DELETE` erst nach deren Freigabe | Das Leeren verlangt verwaltete Felder an der Ressource; `DELETE` läuft unter der Restore-Sperre |
| Öffnendes Löschen an einer offenen Klasse | B, `PRV-CT-141` | Klasse in `unguardedClasses`, `DELETE` mit `absenceGrants`, Löschfreigabe erteilt: `CAPABILITY_MISSING`, kein `DELETE` | Erweiterndes `DELETE` läuft an einer genannten Klasse |
| Letzter Eintrag eines Felds | B, `PRV-CT-90` | `LAST`: `{a}` nach `{b}` ist ein Aufruf, `{a, c}` nach `{b, c}` erst `{c}`, dann `{b, c}`; `ALWAYS`: erst `{a, b}`, dann `{b}` | Schnittmenge auch, wenn sie leer ist; `LAST` wie `NEVER`; `LAST` wie `ALWAYS`; einschränkender Schritt entfällt bei mehreren Einträgen |
| Reihenfolge bei Mitgliedern | B, `PRV-CT-90` | `ADD_MEMBER` vor `REMOVE_MEMBER`; ist es `REJECTED`, folgt kein `REMOVE_MEMBER`, die Teilwirkung ist erfasst, nichts wird kompensiert | Entfernung zuerst; Entfernung trotz gescheiterter Operation; Kompensation |
| Neutraler Auftrag davor | B, `PRV-CT-90` | Ist er nicht `VERIFIED`, auch `DISCARDED`, folgt keine erweiternde Entfernung | `DISCARDED` des neutralen Auftrags genügt |
| Teil unter der Restore-Sperre | B, `PRV-CT-90` | `{a, b}` nach `{c}` und nach leer: sofort ein Aufruf mit einem der beiden, der Rest `HELD`, auch bei Mitgliedern | Ganzer Auftrag `HELD`; sofort geleert |
| Rückführung einer Abweichung | B, `PRV-CT-92` | `RESTORE` unter der Restore-Sperre: zusätzlicher Eintrag sofort entfernt, fehlender `HELD` | `UNION` als Ganzes verglichen |
| Rangfolge der Werte | B, `PRV-CT-92` | `[DENY, ALLOW]`: `ALLOW` nach `DENY` läuft sofort, umgekehrt und bei einem Wert außerhalb der Liste `HELD` | Rangfolge nicht gelesen; Rangfolge umgekehrt; Wert außerhalb gilt als verengend |
| Zurückgekehrter weiterer Wert | B, `PRV-CT-05`, „Entwurf ohne `PROCEED`“, `SPEC-677` Nr. 9 a) | `[DENY, ALLOW]`, `PTC-CT-15` bestanden, Frist 10 Minuten: Worker 1 füllt allein den Entwurf mit `ALLOW` und verliert die Lease; ein Auftrag danach setzt `DENY`, `VERIFIED`. Mit der Rückkehr ohne `PROCEED` mit `UNKNOWN` entsteht ein einschränkender Auftrag für `DENY`, auch unter der Erweiterungssperre, vor dem Ende der Frist nicht `VERIFIED`. Der Entwurf wirkt vorher: `DENY` wird mit dem nächsten Lesen wieder gesetzt | Auftrag gilt als erweiternd; Feld wird geleert; `ALLOW` bleibt stehen |
| Einstufung am Istzustand | B, `PRV-CT-92` | Erweitert die Operation erst am gelesenen Istzustand, wird sie nicht gesendet und ein erweiternder Auftrag entsteht | Art allein aus der Ableitung |
| Beleg | B, `PRV-CT-93` | Ohne Vollständigkeitsbeleg keine erweiternde Entfernung; fällt er vor dem Schreibaufruf weg, `REMOVAL_NOT_AUTHORIZED` | Ohne Beleg abgeleitet; Beleg beim Schreiben nicht geprüft |
| Schutzmaßnahme `ABSENT` neben einem Bedarf | B, `PRV-CT-93` | Geleert ohne `DELETE`; ohne leerbaren Inhalt `PROTECTIVE_MEASURE_BLOCKED`; mit einer Löschfreigabe, die beide nennt, läuft nach Entfall des Bedarfs das `DELETE` | `DELETE` unter Konflikt; keine Meldung ohne leerbaren Inhalt; `DELETE` mit einer Freigabe, die die Maßnahme nicht nennt |
| Schutzmaßnahme gegen das einzige Mitglied | B, `PRV-CT-93` | Bei `LAST` bleibt das Mitglied, je unter Restore-Sperre, Erweiterungssperre und Sperre der Bindung, je `desiredVersion` eine Meldung; auch nach dem Ende bleibt es | Nach dem Ende entfernt; Meldung nur bei `ABSENT`; keine Meldung |
| Verbleibender Eintrag | B, `PRV-CT-93` | Bei `LAST`, Ist `{a, b}`, leerem Soll und Schutzmaßnahme gegen a unter der Restore-Sperre wird a sofort entfernt; der Eintrag ohne Schutzmaßnahme bleibt stehen | Stets der kleinste Eintrag bleibt |
| Nicht verwalteter Inhalt | B, `PRV-CT-93` | Bei einer übernommenen Ressource mit nicht verwaltetem Feld läuft das Löschen | Leeren verlangt ihn mit |
| Regeln der Vorlage | B, `PRV-CT-93` | Je Regel aus `SPEC-675` Nr. 1 ist die Vorlage `SCHEMA_VALIDATION_FAILED`, auch ohne `presenceGrants` | je Regel: Prüfung fehlt; Prüfung nur mit `presenceGrants` |
| `iam` unverändert | I, `PRV-CT-93` | Einstufung und Reihenfolge aller bestehenden Fälle bleiben | Neue Einstufung gilt auch für `iam` |
| Ersatz in einem Aufruf | Connector-Vertrag, `PTC-CT-11` | Zu keinem Zeitpunkt fehlt das Objekt oder ein fortbestehender Eintrag, ein ersetztes Feld ist nie leer; sonst `CAPABILITY_MISSING` | Fake-Connector löscht und legt neu an; Nachweis nicht verlangt |

**Bau-Zellen zur öffnenden Entfernung für eine Schutzmaßnahme** (`SPEC-675` Nr. 1 und Nr. 5, `SPEC-676` Nr. 3,
`SPEC-677` Nr. 7 b) und f), `SPEC-1014`, `SPEC-455` Nr. 2;
[ADR-0236](../../adr/0236-schutzmassnahme-oeffnet-keinen-zugang.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| O-1 Pflichtangabe | V, Signaturstand | `absenceGrants`, `memberRemovalGrants` und `removalGrants` ohne Voreinstellung | Je Angabe: Voreinstellung ergänzt |
| O-2 Alles andere sofort | B, `PRV-CT-226`, „Letzter Eintrag“ | Ist {a, b, x}: genau a bleibt, b und x sofort entzogen; für a kein Aufruf und kein offener Auftrag; je für Mitglieder und `ports` | Alles wartet mit; a auch entfernt; Regel allein für Felder; Regel allein für Mitglieder |
| O-3 Sichtbar | B, `PRV-CT-226`, „Letzter Eintrag“ | `removalWithheld` wahr, `inSync` falsch, genau eine Meldung, auch nach Bestandsaufnahme und Neustart; `DriftHandler` nicht gefragt | Keine Meldung; Meldung je Übernahme; `inSync` wahr; als Abweichung vorgelegt; jede Bestandsaufnahme legt einen Auftrag an |
| O-4 Letzter Eintrag und gelesener Stand | B, `PRV-CT-226`, „Neben gewöhnlichem Bedarf“, „Erst beim Lesen der letzte“ und „Beim Lesen nicht mehr der letzte“ | a bleibt zurückgehalten, bis m entfällt, auch wenn sein Bedarf erst nach dem Entzug von x entfällt; danach als Erweiterung entfernt. Ist x beim Lesen der letzte, kein Aufruf; steht z daneben, x sofort entzogen | a trotz m entfernt; allein bei gleichzeitigem Entfall geprüft; a bleibt nach dem Ende von m zurückgehalten; Art allein aus der Ableitung; ohne Auftrag nach dem letzten Lesen entschieden |
| O-5 `ALWAYS` | B, `PRV-CT-226`, „`ALWAYS`“ | x bleibt trotz verlangtem a; `NEVER` daneben wird entzogen | `ALWAYS` wie `LAST`; der ganze Auftrag wartet |
| O-6 Ersetzen | B, `PRV-CT-226`, Ausweg (1) | Ein Aufruf mit {b}; `ADD_MEMBER` vor `REMOVE_MEMBER`; scheitert er, bleibt x | x bleibt trotz b; x zuerst entfernt |
| O-7 Deaktivieren | B, `PRV-CT-226`, Ausweg (2) | Ein `DISABLE` ohne Löschfreigabe, x bleibt | `DISABLE` wartet mit; x wird danach entfernt |
| O-8 Bedarf und Ende der Maßnahme | B, `PRV-CT-226`, Auswege (4) und (5) | x bleibt, solange m lebt; danach je nach Bedarf als Erweiterung entfernt oder stehen gelassen | Entfall des Bedarfs entfernt x trotz m; x bleibt nach dem Ende von m zurückgehalten; x läuft unter der Restore-Sperre |
| O-9 Löschen | B, `PRV-CT-226`, Ausweg (3) und „`absenceGrants`“ | Mit Freigabe `{m}` ein `DELETE`; mit `absenceGrants` als Erweiterung, x bis dahin im Ziel | `DELETE` wartet auf x; x beim Leeren entfernt |
| O-10 Ohne Schutzmaßnahme | B, `PRV-CT-225`, `ports` {9, 10} | Nach der Freigabe der Sperre leer | Auch der gewöhnliche Wegfall wird zurückgehalten |
| O-11 Metrik | B, `PRV-CT-226`, „Letzter Eintrag“ und Auswege | Alter des frühesten Beginns über zwei Mandanten und zwei Felder, nach dessen Ende des nächsten; steigt mit der Uhr, auch über eine neue `desiredVersion`, nach jedem Ausweg außer (2) 0; keine Kennung am Messwert | Spätester Beginn; Beginn je Sollversion neu gesetzt; bleibt nach dem Ende stehen |

**Bau-Zellen zum Abgleich mit dem Connector** (`SPEC-675` Nr. 5 a) und b), `SPEC-678` Nr. 2;
[ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md)). „Ebenda“ meint den Fall der Zeile davor:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| L-1 Widerspruch | B, `PRV-CT-227`, „Abgewiesen“, als neue Bindung | Feld bzw. Mitglieder mit `NEVER` bei `UNRESTRICTED`: `SCHEMA_VALIDATION_FAILED` mit Klasse und Feld, nichts gespeichert | Prüfung fehlt für Felder; für Mitglieder; Fehler nennt die Stelle nicht |
| L-2 „Weiß nicht“ | ebenda | `UNKNOWN` ebenso abgewiesen | `UNKNOWN` wie `NOT_UNRESTRICTED` |
| L-3 Ohne `grants` | ebenda | ebenso abgewiesen | Prüfung allein bei `grants` |
| L-4 Angenommen | B, `PRV-CT-227`, „Angenommen“ | `LAST`, `ALWAYS`, Klasse ohne `UPDATE` bzw. `REMOVE_MEMBER`, beobachtetes `partField` | je Fall abgewiesen |
| L-5 Beleg | B, `PRV-CT-227`, „Nachweis“ | `NEVER` ohne Beleg für `NOT_UNRESTRICTED`: Freigabe `CAPABILITY_MISSING`, je Feld und Mitglieder und je `configurationDigest`; ohne Beleg gelingt sie mit `LAST`, ohne `UPDATE` bzw. `REMOVE_MEMBER` und bei einem Feld, das der Nachweis als nicht änderbar nennt | Mitglieder ohne Prüfung; Beleg eines anderen Werts zählt; Beleg auch bei `LAST`, ohne `UPDATE` oder bei nicht änderbarem Feld verlangt |
| L-6 Neue Version | B, `PRV-CT-227`, „Neuer Connector“, ohne die Ablösung | `BLOCKED`, erneute Vorlage abgewiesen, kein Schreibaufruf | Prüfung allein bei der ersten Vorlage |
| L-7 `absenceGrants` | B, `PRV-CT-227`, „`absenceGrants` und `presenceGrants`“ | Einziger erlaubender Inhalt leer unbeschränkt: mit `NEVER` und mit `LAST` abgewiesen; mit einem weiteren, leer geschlossenen Feld angenommen | `LAST` angenommen; auch mit dem weiteren Feld abgewiesen |

**Bau-Zellen zum Zurückhalten von Erweiterungen je Bindung** (`SPEC-677` Nr. 1 und Nr. 6, `SPEC-675` Nr. 5 f),
`SPEC-679` Nr. 2; [ADR-0172](../../adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Nur Erweiterungen | B, `PRV-CT-94` | `ADD_MEMBER` ist `HELD` ohne Schreibaufruf; `REMOVE_MEMBER` und ein neutraler Auftrag werden `VERIFIED`; eine zweite Bindung arbeitet ganz | Entzug bzw. neutraler Auftrag wartet; Sperre gilt der ganzen Fachdomäne |
| Erweiternde Anlage | B, `PRV-CT-94` | Klasse mit `presenceGrants = false`, je eigener Lauf unter `holdExtensions` und unter der Restore-Sperre, je mit einem Wert eines Felds mit `grants`, auch dem ersten aus `narrowToWide`, und mit einem Mitglied bei `membersGrant`: Es entsteht ein einziger Auftrag, `EXTENDING` in `HELD`, ohne Aufruf. Nach dem Ende genau ein `CREATE` mit allen Feldern und Mitgliedern | Art allein aus `presenceGrants`; Mitglieder zählen nicht; `narrowToWide` macht die Anlage einschränkend oder neutral; eine Anlage ohne den Wert geht sofort hinaus |
| Neutrale Anlage | B, `PRV-CT-94` | Dieselbe Klasse ohne einen solchen Wert und ohne Mitglied: Der Auftrag ist `NEUTRAL` und wird unter der Sperre `VERIFIED` | Jede Anlage gilt als erweiternd |
| Aktivieren nach deaktivierter Anlage | B, `PRV-CT-94` | Das Ziel legt deaktiviert an, die Sperre entsteht zwischen `CREATE` und `ENABLE`: Das `ENABLE` des erweiternden Auftrags wartet in `HELD` | Art des `ENABLE` allein aus `presenceGrants` |
| Prüfung je Aufruf | B, `PRV-CT-94` | Sperre zwischen zwei Aufrufen: Der zweite beginnt nicht, `results` bleiben. `holdExtensions`, während die Transaktion, die einen Aufruf freigibt, noch offen ist: Es antwortet erst nach deren Ende, und danach wird kein erweiternder Aufruf freigegeben | Nur beim Übernehmen geprüft; ohne `FOR SHARE` |
| Kein Sperrgrund | B, `PRV-CT-94` | Bindung bleibt `ACTIVE` mit gleicher `version` | Bindung wird `BLOCKED`; `version` steigt |
| Unbekannter Ausgang | B, `PRV-CT-94` | Erweiternder Auftrag: Schreibsperre bleibt, `HELD` erst nach der Klärung (`SPEC-677` Nr. 3 c)) | `HELD` vor der Klärung |
| Entzug überholt | B, `PRV-CT-94` | Neue Sollversion mit Entzug läuft, der alte Auftrag endet `DISCARDED` | Alter Auftrag in `HELD` hält den Entzug auf |
| Gemischter Auftrag | B, `PRV-CT-94` | Mit `RestoreHold` werden die Entzüge gesendet, danach ist der Auftrag `HELD`, auch wenn das Ziel nun alles zeigt, was er trägt (Zusatz nach `SPEC-677` Nr. 6 c)) | Ganzer Auftrag `HELD`; `VERIFIED` nach dem Senden trotz Sperre |
| Sollzustand schon da | B, `PRV-CT-94`, Sollzustand schon da | Unter `holdExtensions` zeigt das Ziel das zu entfernende Feld nicht mehr: gelesen, kein Schreibaufruf, `VERIFIED`, nie `HELD` | `HELD` vor dem Lesen gesetzt |
| Kein Lesen in `HELD` | B, `PRV-CT-94`, Sollzustand schon da | Das Feld fehlt im Ziel erst, nachdem der Auftrag `HELD` ist: kein Lesen, bleibt `HELD`; nach `releaseExtensions` `VERIFIED` ohne Schreibaufruf | Auftrag in `HELD` wird übernommen und gelesen; nach dem Ende gesendet, ohne zu lesen |
| Manuell gesperrte Bindung | B, `PRV-CT-94`, Sollzustand schon da | Kein Lesen, `RETRYABLE` mit `BINDING_NOT_ACTIVE`, auch unter `holdExtensions` | Gelesen trotz manueller Sperre; `HELD` statt `RETRYABLE` |
| Werte je Versuch unter Sperre | B, `PRV-CT-143` | Fachdomäne mit `AttemptValues`, Sperre der Bindung, je ohne und mit Entzug: Ein Entzug wird gesendet, danach `HELD`, auch wenn das Ziel den Sollzustand schon zeigt (Zusatz nach `SPEC-677` Nr. 6 c)); `prepareComplete` ist nicht gerufen, und der Übergang nach `HELD` erhöht weder `attempts` noch `readRetries` | `prepareComplete` unter der Sperre gerufen; der Übergang erhöht einen Zähler |
| Lesesicht | B, `PRV-CT-94` | `holds` nennt `BINDING_HOLD`, `causes` nennt `ENV_CHANGED`, `code` des Auftrags ist leer | Ursache als Auftragscode; Ursache fehlt in der Sicht |
| Versuche | B, `PRV-CT-94`, `PRV-CT-95` | `attempts` bleiben beim Zurückhalten; Setzen und Beenden nach jedem gescheiterten Versuch endet nach `PROVISIONING_MAX_ATTEMPTS` in `QUARANTINED` | Beim Zurückhalten auf 0 gesetzt; Zurückhalten zählt als Versuch |
| Wiederanlauf | B, `PRV-CT-95` | Nach dem Ende läuft der Auftrag mit dem geltenden Soll, auch bei Ende während des Übergangs und nach Prozessabbruch | Übergang liest nicht erneut; kein Abgleich im Arbeitslauf; alter Sollzustand |
| Mehrere Gründe | B, `PRV-CT-95` | Restore-Sperre, gesetzte Sperre und mehrere Ursachen in jeder Reihenfolge: `HELD` bis zum letzten Ende | Ende eines Grunds gibt alle frei; zweite Ursache ersetzt die erste |
| Erwarteter Stand | B, `PRV-CT-95` | `releaseExtensions` mit altem Stand ist `OBJECT_VERSION_CONFLICT`, die Sperre bleibt | Stand nicht geprüft |
| Berechtigung | B und I, `PRV-CT-95` | Mit `ENVIRONMENT_CONFIRM` allein gelingt die Bestätigung, `releaseExtensions` ist `ACCESS_DENIED`; ohne Berechtigung und für `iam` jede Operation, je auditiert | `releaseExtensions` fragt `ENVIRONMENT_CONFIRM`; je Operation: für `iam` zugelassen |
| Fremde Bindung | B, `PRV-CT-95` | Jede Operation zu einer unbekannten oder fremden Bindung ist `ACCESS_DENIED`, auditiert, der Datensatz des anderen Mandanten unverändert | je Operation: Mandant nicht geprüft |
| Form der Angaben | B, `PRV-CT-95`, `PRV-CT-96` | Unzulässiger `causeCode` (leer, mit Kleinbuchstaben, mit 65 Zeichen) und Höchstalter null sind `SCHEMA_VALIDATION_FAILED` | je Regel: Prüfung fehlt |
| Audit | B, `PRV-CT-95` | Setzen und Beenden nennen Person und `cause`, keine Werte | Ereignis oder `cause` fehlt, je für Setzen und Beenden |
| Höchstalter | B, `PRV-CT-96` | Ohne gültige Bestätigung `HELD` mit `CONFIRMATION_DUE`, der Entzug läuft; nach 10 Minuten erneut `HELD` | Höchstalter nicht geprüft; Entzug wartet |
| Neustart | B, `PRV-CT-96` | Start einer von zwei Instanzen lässt die Bestätigung gelten; stehen beide länger als das Höchstalter, ist sie abgelaufen | Start einer Instanz löscht die Bestätigung |
| Zeitpunkt der Beobachtung | B, `PRV-CT-96` | Das Alter zählt ab `observedAt`; ein älterer Wert ist ohne Wirkung; bis 60 s nach `now` gilt `now`, danach `SCHEMA_VALIDATION_FAILED` | Zeitpunkt der Meldung statt der Beobachtung; ohne die 60 s; ohne Grenze danach; älterer Wert überschreibt |
| Bestätigung beendet keine Sperre | B, `PRV-CT-96` | Bei gesetzter Sperre bleibt der Auftrag `HELD` | Bestätigung beendet die gesetzte Sperre |
| Reine Erneuerung | B, `PRV-CT-96` | Kein Audit-Ereignis | Ereignis je Bestätigung |
| Restore | B, `PRV-CT-97` | Die Bestätigung der Sicherung gilt nicht, die gesetzte Sperre besteht fort | Bestätigung der Sicherung gilt; Restore löscht die gesetzte Sperre |
| Neue Freigabe | B, `PRV-CT-97` | Die Bestätigung ist gelöscht, die gesetzte Sperre bleibt | `approveBinding` behält die Bestätigung; `approveBinding` löscht die Sperre |
| Freigabe einer Fassung | B, `PRV-CT-109` | Nach der Freigabe eines weiteren Teils sind `causes` gleich und `confirmedAt` gelöscht | Freigabe löscht `causes`; `confirmedAt` bleibt |
| Allein geändertes Höchstalter | B, `PRV-CT-109` | Eine Vorlage allein mit anderem `confirmationMaxAge` folgt denselben Regeln: geltende Fassung bis zur Freigabe, zweite Person, neue `version` | Höchstalter gilt schon mit der Vorlage |

**Sätze zum Lesen vor `HELD`** (`SPEC-677` Nr. 6 c);
[ADR-0218](../../adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md) Nr. 6): Zurückgehalten ist
allein der Schreibaufruf, vorher wird gelesen: „Sollzustand schon da“. Die Ausnahme nach Nr. 8 e): „Werte je Versuch
unter Sperre“. Schon etwas gesendet: „Gemischter Auftrag“. In `HELD` erst wieder nach dem Ende aller Gründe: „Kein
Lesen in `HELD`“. Aus der Fitness Function der Entscheidung liegt hier allein die Zeile zu `PRV-CT-94`, in
`make contract-test`.

**Bau-Zellen zum Zurückhalten bei der Initialisierung** (`SPEC-674` Nr. 3 e), `SPEC-677` Nr. 6 f), `SPEC-428` Nr. 1;
[ADR-0181](../../adr/0181-zurueckhalten-bei-der-initialisierung.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Vor dem Start | B, `PRV-CT-118` | Restore ohne Angabe, `causeFor` nennt `STATE_REWOUND` für B1: Nach `READY` ist `ADD_MEMBER` an B1 `HELD` mit `BINDING_HOLD`, ohne einen erweiternden Aufruf im Journal; keine `ProvisioningRestoreLock` | Abfrage erst nach `startWorkers`; Abfrage allein mit `RestoreNotice` |
| Nur Erweiterungen | B, `PRV-CT-118` | `REMOVE_MEMBER` an B1 wird `VERIFIED`; B1 ist `ACTIVE` mit gleicher `version`; nach `releaseExtensions` läuft das Hinzufügen | Ursache hält auch Entzüge an; sie sperrt die Bindung |
| Je Bindung | B, `PRV-CT-118` | B2 ohne Ursache arbeitet ganz | Antwort für B1 gilt für alle Bindungen |
| Keine Umsetzung und leere Antwort | B, `PRV-CT-10`, `PRV-CT-118` | Der erweiternde Auftrag läuft; eine startende Instanz mit leerer Antwort lässt den Datensatz unverändert, die laufende schreibt Erweiterungen weiter | Jeder Start setzt eine Ursache; leere Antwort erhöht `version`; fehlende Umsetzung hält an |
| Laufende Instanz | B, `PRV-CT-118` | Eine startende mit Ursache: Auch die laufende gibt danach keinen erweiternden Aufruf frei | Ursache steht allein im Speicher der startenden |
| Neben der Restore-Sperre | B, `PRV-CT-118` | Mit `RestoreNotice` und Ursache: `HELD`, bis beide beendet sind, in beiden Reihenfolgen | Ende eines Grunds gibt frei |
| Kein Aufruf für `iam` | I, `PRV-CT-118` | `causeFor` wird für `iam` nie aufgerufen | `causeFor` auch für `iam` |
| Wiederholung | B, `PRV-CT-119` | Zwei Instanzen mit derselben Ursache und eine Wiederholung nach späterem Scheitern: ein Eintrag, ein Audit-Ereignis, `version` um eins erhöht; `releaseExtensions` mit dem nach dem ersten Start gelesenen Stand gelingt | Gesetzte Ursache erhöht `version` oder schreibt ein Ereignis |
| Reihenfolge | B, `PRV-CT-119` | Stand angeglichen und Sperre beendet, während eine dritte Instanz am Datensatz wartet: keine neue Ursache. Beendet ohne Angleichen: Der nächste Start setzt sie | Erst gefragt, dann gesperrt |
| Kein Warten der Worker | B, `PRV-CT-119` | `causeFor` der startenden Instanz ist angehalten: Ein `REMOVE_MEMBER` der laufenden an derselben Bindung wird `VERIFIED` | Schreibsperre schon vor der Abfrage |
| Konflikt | B, `PRV-CT-119` | Ein einmaliger `CONFLICT` in `causeFor`, je geworfen und abgefangen: neue Abfrage, `READY`, keine Ursache `INITIALIZATION_CHECK_FAILED` | `CONFLICT` gilt als gescheiterte Abfrage; abgefangener Konflikt gilt als Antwort |
| Gescheiterte Abfrage | B, `PRV-CT-119` | `causeFor` wirft, nennt einen leeren Code, Kleinbuchstaben oder 65 Zeichen: `INITIALIZATION_CHECK_FAILED`, `READY`, Entzug `VERIFIED`, Log ohne Text der Ausnahme, die übrigen Bindungen geprüft | Initialisierung scheitert; Fehler gilt als leere Antwort; Code ungeprüft; Text der Ausnahme im Log |
| Leere Antwort nach gesetzter Ursache | B, `PRV-CT-119` | Die Ursache bleibt | Leere Antwort beendet sie |
| Zweite Umsetzung | B, `PRV-CT-119` | Zwei Umsetzungen für eine Fachdomäne: `PORT_NOT_CONFIGURED` | Die zuletzt gebundene gilt |
| Log und Audit | B, `PRV-CT-118`, `PRV-CT-119` | Ein `WARN` mit Mandant, Fachdomäne, Bindung und Code und ein Audit-Ereignis mit `cause` ohne Werte, beides allein bei neu gesetzter Ursache | Logeintrag fehlt; Logeintrag auch bei schon gesetzter Ursache; Ereignis oder `cause` fehlt |
| Gesperrte Bindung | B, `PRV-CT-119` | Eine Bindung in `BLOCKED` wird gefragt | `BLOCKED` ausgelassen |
| Mandant im Löschlauf | B, Zusatz nach `SPEC-428` Nr. 1 und `SPEC-677` Nr. 6 f) | `erasureStartedAt` ist gesetzt: keine Abfrage, keine Ursache; in `DELETION_PENDING` ohne `erasureStartedAt` wird gefragt | Ausnahme fehlt; sie gilt schon ab `DELETION_PENDING` |

**Bau-Zellen zu Abweichung und gewollter Änderung** (`SPEC-677` Nr. 1 f) und g), Nr. 4 und Nr. 7;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Leerer Rest bei `LAST` | B, `PRV-CT-99` | `{a, b}` nach `{b}`, b fehlt im Ziel: kein Aufruf, `QUARANTINED` mit `DRIFT_DETECTED`. Nach `RESTORE` beim Feld ein Aufruf mit `{b}`, bei Mitgliedern `ADD_MEMBER` b vor `REMOVE_MEMBER` a. Soll leer: a wird entfernt | Letzter Eintrag trotz nicht leerem Soll entfernt; auch bei leerem Soll nicht entfernt |
| Rangfolge und `RESTRICT` | B, `PRV-CT-100` | `[DENY, ALLOW]`: Soll `DENY`, im Ziel `ALLOW`: ein Aufruf mit `DENY`, Richtung `MORE`; Soll `ALLOW`, im Ziel `DENY`: kein Aufruf, Richtung `LESS` (`SPEC-679` Nr. 1) | Leeres Feld geschrieben; Rangfolge umgekehrt gelesen; `UNKNOWN` trotz Rangfolge |
| Geheimes Listenfeld unter der Sperre der Bindung | B, `PRV-CT-102` | Feld mit `UNION`, `secret` und `grants`, ein Eintrag entfällt: `HELD`, genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED` ohne Wert, nach dem Ende geschrieben | Keine Meldung; mehrfach gemeldet; vor dem Ende geschrieben |
| Löschen mit `absenceGrants` | B, `PRV-CT-102` | Von Hand eingefügtes x wird beim Leeren ohne Vorlage entfernt | x bleibt stehen oder wird vorgelegt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Wirkung des Entfernens | einschränkend · erweiternd als Ganzes (`absenceGrants`) · erweiternd beim letzten Eintrag (`LAST`) · bei jedem (`ALWAYS`) |
| Angabe des Connectors zu leerem Feld bzw. leeren Mitgliedern | `UNRESTRICTED` · `UNKNOWN` · `NOT_UNRESTRICTED` mit · ohne Beleg; dazu Angabe der Bindung `NEVER` · `LAST` · `ALWAYS`; Feld bzw. Mitglieder änderbar · nicht |
| Klasse | mit Nachweis für `partsGuarded` · in `unguardedClasses` |
| Anlage bei `presenceGrants = false` | mit Wert eines Felds mit `grants` · mit Mitglied bei `membersGrant` · ohne beides; Ziel legt aktiv · deaktiviert an |
| Inhalt einer Schutzmaßnahme bei `LAST` | nicht der letzte · der letzte, ein anderer verlangt · keiner verlangt · erst beim Lesen der letzte · beim Lesen nicht mehr; daneben ein letzter ungenannter Eintrag |
| Ende des Zurückhaltens | ersetzt · deaktiviert · gelöscht · Bedarf entfallen · Maßnahme entfallen |
| Gründe des Zurückhaltens | keiner · Restore-Sperre · gesetzte Sperre mit einer · mit mehreren Ursachen · Bestätigung fällig; einzeln und zusammen |
| Auftrag | allein einschränkend · allein erweiternd · neutral · gemischt mit `RestoreHold` |
| Ziel beim Lesen vor `HELD` | zeigt den Sollzustand · zeigt ihn nicht · zeigt ihn erst, nachdem der Auftrag `HELD` ist; Bindung `ACTIVE` · manuell gesperrt |
| Vollständigkeitsbeleg | vorhanden · fehlt · entfällt vor dem Schreibaufruf |
| Bestätigung | keine · jung · abgelaufen · aus der Sicherung |
| Antwort von `causeFor` | nicht umgesetzt · leer · neue Ursache · schon gesetzte · Ausnahme oder unzulässiger Code · `CONFLICT`; Restore mit · ohne Angabe |
| Instanzen bei der Initialisierung | eine startet · eine läuft daneben · zwei starten · eine wartet am Datensatz |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat „Zurückgekehrter weiterer Wert“, O-1 bis O-11, L-1 bis L-7 und die
zwei Zellen zu `PRV-CT-225` gegen die Spezifikation gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`.
L-1 bis L-7 sind gelesen ([Review](../../../reviews/2026-12-25-adr-0238-review.md)), die übrigen noch ungeprüft
([Review](../../../reviews/2026-12-24-offener-aufruf-ohne-lease-review.md)).

**Start** (`next` → `in-progress`): [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md) liegt in `done/`.
[ADR-0181](../../adr/0181-zurueckhalten-bei-der-initialisierung.md) ist angenommen, ihr Text steht gegengelesen in der
Spezifikation ([Gegenlesen der Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0180-0181-0182-0185-review.md));
§3 führt Fälle und rote Mutationen. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning` oder
`open-iam-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-672](slice-672-oeffnendes-entfernen-nach-dem-loeschprotokoll-zurueckhalten.md) oder
[slice-801](slice-801-einschraenkungen-einer-fachdomaene-im-arbeitsbereich-fuehren.md) beginnt; kein
Release der Bibliothek vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bau verlangt eine Änderung, die jeder gebaute Connector
  umsetzen muss; dann trägt ein eigener Slice die Connectoren.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Zwei Entscheidungen in einem Lauf: `PRV-CT-93` prüft beide zusammen (Schutzmaßnahme unter der Sperre der Bindung).
  Trägt der Umfang vor `next/` nicht, ist die Naht nach dem ersten Liefer-Punkt, dieser Teilfall geht in den
  späteren. — **Ausgang:** bei der Closure.
- `SPEC-677` Nr. 6 f) nannte die Ausnahme für einen Mandanten im Löschlauf nicht (F-1 im
  [Gegenlesen der Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0180-0181-0182-0185-review.md)). —
  **Ausgang:** entfallen: Die Spezifikation nennt sie seit 2026-12-23 an beiden Stellen.
- [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) führt Teilfälle zu öffnendem Entfernen und
  zum Leeren vor dem Löschen. — **Ausgang:** entfallen: Sie ist seit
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
