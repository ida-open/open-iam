# Slice slice-659: Zielbindungen ablösen und stilllegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), d), e), i),
j), l) · [ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md),
[ADR-0170](../../adr/0170-zugangsdaten-einer-zielbindung-durch-den-betreiber.md),
[ADR-0172](../../adr/0172-erweiterungen-je-zielbindung-zurueckhalten.md),
[ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md),
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)
(Einträge der Bereiche),
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0181](../../adr/0181-zurueckhalten-bei-der-initialisierung.md)
(stillgelegte Bindung),
[ADR-0185](../../adr/0185-pruefwert-nach-dem-restore.md)
(Ablösung),
[ADR-0186](../../adr/0186-schutz-der-teile-beim-schreiben.md)
(Ablösung),
[ADR-0183](../../adr/0183-entzug-und-wiederholung-nach-unbekanntem-ausgang.md),
[ADR-0189](../../adr/0189-nicht-gefuehrte-objekte-nennen-und-entfernen.md),
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) und
[ADR-0191](../../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md) (je Ablösung und
Stilllegung), [ADR-0192](../../adr/0192-wirksame-freigabe-einer-zielbindung-erkennen.md) (Ablösung und
Stilllegung), [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
[ADR-0194](../../adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) (je Ablösung und Stilllegung),
[ADR-0195](../../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md),
[ADR-0196](../../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) und
[ADR-0197](../../adr/0197-abwesenheit-einer-ressource-bestaetigen.md) (je Ablösung),
[ADR-0206](../../adr/0206-auftraege-einer-uebernahme.md) und
[ADR-0209](../../adr/0209-verbotener-inhalt-waehrend-einer-uebernahme.md) (erneute Übernahme) ·
[ADR-0219](../../adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) (Ablösung) ·
[ADR-0222](../../adr/0222-pruefobjekte-fuer-eigene-lesungen-der-fachdomaene.md) (Ablösung und Stilllegung) ·
[ADR-0235](../../adr/0235-mehrere-werte-je-feld-einer-ressource.md) (Ablösung) ·
[ADR-0238](../../adr/0238-connector-nennt-was-leer-unbeschraenkt-wirkt.md) (Ablösung)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 1, Nr. 3, Nr. 5 und Nr. 7 · `SPEC-676` Nr. 1 d) und g) · `SPEC-677` Nr. 2,
Nr. 6 und Nr. 7 f) · `SPEC-678` Nr. 1 (Zeitgrenzen, TLS und SSH je Ziel) · `SPEC-451` Nr. 4 · `SPEC-357` Nr. 4 ·
`ARC-222`, `ARC-223` · `SPEC-681`, `SPEC-682` (darin aus `PRV-CT-225` und `PRV-CT-227` die Ablösung)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Eine Fachdomäne löst eine Zielbindung durch eine andere ab oder legt sie still, und Ressourcen, Eigentum,
offene Aufträge und Sperren bleiben dabei erhalten.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der Operator hat den Schnitt am
2026-12-23 freigegeben, zunächst allein das Anlegen der Pläne.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ersatz und Entfernen eines Ziels von `iam` durch den Betreiber (`PRV-CT-79` außer den Operationen) —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md), der den Zustand `RETIRED` dafür schon
  einführt.
- Veröffentlichung der Bibliothek als Artefakt — `wave-008-release`; sie folgt nach slice-687, weil der Vertrag erst
  mit ihm vollständig ist.
- Bestätigung einer Abwesenheit — [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md); hier allein ihr
  Verhalten bei einer Ablösung.
- Stilllegung einer Bindung mit offenem Rest (`PRV-CT-202`, `PRV-CT-203`) —
  [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) und
  [slice-698](slice-698-belegter-bereich-nach-einer-stilllegung.md).
- Bindung ohne Klassen, auch ihre Stilllegung (`PRV-CT-180`) —
  [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ablösung:** `replaces`, Übernahme des Bestands und Übersetzung alter Angaben nach
      [ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md); die Zellen zu `PRV-CT-74` bis
      `PRV-CT-77`, `PRV-CT-80` bis `PRV-CT-82`, zu `PTC-CT-08` und die Teilfälle der Ablösung aus `PRV-CT-84`,
      `PRV-CT-97`, `PRV-CT-102`, `PRV-CT-105`, `PRV-CT-117`, `PRV-CT-153`, `PRV-CT-155`, `PRV-CT-159`, `PRV-CT-164`,
      `PRV-CT-171`, `PRV-CT-178`, `PRV-CT-179`, `PRV-CT-211`, `PRV-CT-213`, `PRV-CT-225`, `PRV-CT-227`,
      `PRV-CT-05` („Rückkehr nach der Ablösung“)
      und zu `unguardedClasses`, `unprovenOperations` und den Zeitgrenzen sind grün, ihre Mutationen rot.
- [ ] **Stilllegung:** `retireBinding` und `RETIRED`; die Zellen zu `PRV-CT-78` und die der Stilllegung aus
      `PRV-CT-115`, `PRV-CT-119`, `PRV-CT-102`, `PRV-CT-137`, `PRV-CT-156`, `PRV-CT-158`, `PRV-CT-159`, `PRV-CT-165`,
      `PRV-CT-166`, `PRV-CT-207`, `PRV-CT-213` und `PRV-CT-05` („Rückkehr nach der Stilllegung“) sind grün, ihre
      Mutationen rot; `retireBinding` und `replaces` sind für `iam` abgewiesen (Zelle „Operationen für `iam`“).
- [ ] **Entfallender Teil:** Eine neue Fassung ohne einen bisherigen Teil und `leftParts`; die Zellen zu `PRV-CT-110`,
      `PRV-CT-111`, die der neuen Fassung aus `PRV-CT-117` und `PRV-CT-137` und die der Nachfolgerin aus `PRV-CT-109`
      sind grün, ihre Mutationen rot.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: `PRV-CT-20`, `PRV-CT-23`, `PRV-CT-27`, `PRV-CT-36` und `PRV-CT-98` bis `PRV-CT-102` bleiben grün,
      ebenso U-8a aus slice-660 und U-8b aus slice-679.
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
| `blf/ports/blf-provisioning-api/` | update | `RETIRED` für jede Fachdomäne, `replaces`, `BindingSuccession`, `retireBinding` mit `BINDING_RETIRE` (`SPEC-675`) |
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Ablösung, Übersetzung alter Angaben |
| `iam/application/open-iam-provisioning/` | update | Abweisung von `retireBinding` und `replaces` (`SPEC-674` Nr. 4 c)); Abgleich mit dem Übergang aus slice-660 |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | Ablösung und Stilllegung |
| Connector-Vertrag des Testkits und sein Lauf je Paar einer Ablösung | update | `PTC-CT-08` |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | Vertragsfälle `PRV-CT-74` bis `PRV-CT-78` und `PRV-CT-80` bis `PRV-CT-82`, `PRV-CT-110`, dazu die Teilfälle aus `PRV-CT-84`, `PRV-CT-97`, `PRV-CT-102`, `PRV-CT-105`, `PRV-CT-115`, `PRV-CT-117`, `PRV-CT-119`, `PRV-CT-109`, `PRV-CT-137`, `PRV-CT-111`, `PRV-CT-153`, `PRV-CT-155`, `PRV-CT-156`, `PRV-CT-158` und `PRV-CT-159`; Teilfälle aus `PRV-CT-164` bis `PRV-CT-166`; Teilfall aus `PRV-CT-171` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `iam/application/open-iam-provisioning/src/test/kotlin/io/github/pt9912/openiam/iam/provisioning/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | IAM-Anschluss für `PRV-CT-79`, Zelle „Operationen für `iam`“, und für `PRV-CT-112`, Zelle „Stilllegen gibt `iam` frei“ |
| `tools/repo/ports/signaturstand.txt` | update | Textstand |
| `referenzanwendung/src/durchstich/` | update | Träger P: Teilfälle aus `PRV-CT-137` und Ablösung der Einträge |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, I der
IAM-Anschluss, V eine Vertrags- oder Signaturprüfung.

**Bau-Zellen zu Ablösung und Stilllegung** (`SPEC-675` Nr. 3, Nr. 5 und Nr. 7, `SPEC-676` Nr. 1 d) und g), `SPEC-677`
Nr. 2, `SPEC-451` Nr. 4; [ADR-0169](../../adr/0169-abloesung-und-stilllegung-einer-zielbindung.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Vorgängerin bis zur Freigabe wirksam | B, `PRV-CT-74` | Zwischen Vorlage und Freigabe schreibt die Vorgängerin; danach ist sie `RETIRED`, die Nachfolgerin `ACTIVE`, und kein Aufruf läuft mehr über die Vorgängerin | Vorlage setzt die Vorgängerin `BLOCKED` |
| Offene Klassen der Nachfolgerin | B, Zusatz nach `SPEC-675` Nr. 3 und Nr. 7 | Die Vorgängerin nennt die Klasse in `unguardedClasses`, die neue Umsetzung hat den Nachweis: Die Liste der Nachfolgerin ist leer; umgekehrt nennt sie die Klasse | Liste der Vorgängerin übernommen |
| Nachweis entfällt vor der Ablösung | B, Zusatz nach `SPEC-675` Nr. 5 b) und Nr. 7 | Die Vorlage der Nachfolgerin nennt die Klasse nicht, danach entfällt der Nachweis: Freigabe `CAPABILITY_MISSING`, die Vorgängerin bleibt `ACTIVE` und schreibt | Freigabe einer Ablösung prüft den Nachweis nicht erneut |
| Nicht nachgewiesene Operationen der Nachfolgerin | B, Zusatz nach `SPEC-675` Nr. 3, Nr. 5 b) und Nr. 7 | Die Liste der Nachfolgerin folgt ihrer Umsetzung, nicht der Vorgängerin. Stimmt sie bei der Freigabe nicht mehr, je weil ein Nachweis entfällt und hinzukommt: `CAPABILITY_MISSING`, die Vorgängerin bleibt `ACTIVE` und schreibt | Liste der Vorgängerin übernommen; Freigabe einer Ablösung prüft die Liste nicht |
| Nicht gezeigter Inhalt der Nachfolgerin | B, Zusatz nach `SPEC-677` Nr. 4 | Nachfolgerin mit gleicher `connectorId` und anderer Version zeigt ein bestätigtes, zu entziehendes Mitglied nicht: genau ein Aufruf, `VERIFIED` erst nach `APPLIED` und Lesen | Mit der Ablösung geht die Version am bestätigten Stand verloren |
| Übernahme samt Eigentum | B, `PRV-CT-74` | Gleiche `resourceId`, Bedarfe, `desiredVersion`, Eigentum, Beleg und `RemovalRelease`; für die umbenannte Klasse ohne Offenes entsteht kein Auftrag | Neue `resourceId`; `RemovalRelease` verworfen; Umbenennung erzeugt einen Auftrag; Vollständigkeitsbeleg verworfen |
| Umfang einer übernommenen Ressource | B, `PRV-CT-74` | Bei `ADOPTED` bleibt ein neues Feld der Klasse `FIELD_NOT_MANAGED` | Umfang der neuen Klasse gilt auch bei `ADOPTED` |
| Verwaistes bleibt | B, `PRV-CT-74` | Verwaist mit `RETAIN`, neue Klasse mit `REMOVE`: kein Löschauftrag ohne Löschfreigabe | Behandlung der neuen Klasse gilt ohne Löschfreigabe |
| Auftrag zieht unverändert um | B, `PRV-CT-74` | Der wartende Entzug läuft mit derselben `orderId` unter der Nachfolgerin nach dem Vorab-Abgleich und wird `VERIFIED` | Auftrag verworfen und neu abgeleitet; Auftrag behält die alte `bindingId` |
| Nachfolgerin weckt | B, `PRV-CT-74`, eigener Lauf | Die Vorgängerin ist manuell gesperrt, und ihr Entzug wartet mit `BINDING_NOT_ACTIVE`; mit der Freigabe der Nachfolgerin samt `BINDING_REOPEN` ist er bei unveränderter Uhr fällig und wird `VERIFIED` | Der Übergang auf die Nachfolgerin lässt den Zeitpunkt des nächsten Versuchs stehen |
| Audit beider Bindungen | B, `PRV-CT-74` | Je ein Ereignis für Vorgängerin und Nachfolgerin | Ereignis der Vorgängerin fehlt |
| Schreibsperre bleibt | B, `PRV-CT-75` | Connector ohne bestandenen Fall `PTC-CT-15`: Schreibsperre, `RECONCILING` und Aufrufkontext bleiben; ohne gemeinsamen Nachweis kein Schreibaufruf, bei einer Schutzmaßnahme `PROTECTIVE_MEASURE_BLOCKED` | Freigabe löscht die Sperre; Freigabe löscht den Aufrufkontext |
| Entzug trotz Schreibsperre | B, Gegenlauf zu `PRV-CT-75` nach `SPEC-677` Nr. 3 e) | Neue Umsetzung mit bestandenem Fall `PTC-CT-15`: Der Entzug wird unter der Nachfolgerin sofort gesendet, `VERIFIED` erst nach der Frist; die offenen Aufrufe ziehen mit um | Entzug wartet auf den gemeinsamen Nachweis; offene Aufrufe gehen mit der Freigabe verloren |
| Quarantäne bleibt | B, `PRV-CT-75` | Quarantänisiertes `REMOVE_MEMBER` und `ADD_MEMBER` behalten Zustand, Code und Versuche und schreiben erst nach `RESUME` | Freigabe setzt `QUARANTINED` auf `PENDING`; ebenso allein für Entzüge |
| Übrige Sperren und Verwaistes | B, `PRV-CT-75` | Konfliktsperre, Erweiterungssperre, zurückgehaltene Entfernung und die Löschfreigabe einer verwaisten Ressource bleiben | je Art: entfällt mit der Freigabe |
| Abweisungsgründe | B, `PRV-CT-76` | Je Grund (1) bis (5) und (7), und bei (1) je Art des Offenen: `BINDING_IN_USE`, beide Bindungen, Ressourcen und Aufträge unverändert, auditiert | je Grund und je Art des Offenen: Prüfung fehlt |
| Grund (7) der Ablösung | B, `PRV-CT-155` | Je eigener Lauf mit erfülltem Entzug: Schutzmaßnahme mit `DISABLED`, Nachfolgeklasse ohne `DISABLE`; `absentMembers`, Nachfolgeklasse ohne `REMOVE_MEMBER`; `absentEntries` zu einem Feld, das entfällt bzw. `secret` wird: `BINDING_IN_USE`, beide Bindungen und der Bedarf unverändert | Grund (7) fehlt; er gilt nur für offene Entzüge |
| Umbenanntes Feld einer Schutzmaßnahme | B, `PRV-CT-155` | `absentEntries` nennt zwei Einträge: Die Ablösung gelingt, beide folgen dem neuen Namen; danach von Hand eingefügt, entfernt die Bibliothek sie dort ohne Vorlage | Die Umbenennung lässt `absentEntries` aus; nur einer der beiden folgt |
| Ein Wert statt mehrerer | B, `PRV-CT-225`, Ablösung | `sources` wird `EXCLUSIVE`, ein Bedarf verlangt zwei Einträge, nichts ist offen: `BINDING_IN_USE`, beide Bindungen und der Bedarf unverändert | Ablösung gelingt |
| Befund vor der Ablösung | B, `PRV-CT-153` | Befund `OWN`, danach Ablösung, die Nachfolgerin findet das Objekt nicht: nicht `VERIFIED` | Der Befund zählt nach einer Ablösung bei `ABSENT` nicht: Das Fehlen bestätigt das Löschen |
| Geänderte Angaben der Klasse | B, `PRV-CT-76` | Bei offener Ressource weist jede geänderte Angabe außer `fullyManaged` und einem strengeren `removalGrants` oder `memberRemovalGrants` ab, darunter `onLastDemand`, `grants` und eine nicht mehr freigegebene Operation; ein hinzugekommenes Feld gelingt | je Angabe: nicht verglichen; jede Änderung der Klasse weist ab |
| Anderes `fullyManaged` | B, `PRV-CT-211`, Ablösung | An der Klasse ändert sich allein `fullyManaged`, eine Ressource ist offen: Die Freigabe gelingt | Anderes `fullyManaged` gilt als geänderte Klasse |
| Strengere Angabe | B, `PRV-CT-227`, „Neuer Connector“, Ablösung | `NEVER` auf `LAST` bei offenem Entzug des letzten Eintrags bzw. Mitglieds: gelingt, danach kein Schreibaufruf dafür, zurückgehalten und gemeldet | `BINDING_IN_USE`; Auftrag läuft mit der alten Einstufung |
| Lockerere Angabe | B, `PRV-CT-227`, „Neuer Connector“, Ablösung | Eigener Lauf, der Connector nennt `NOT_UNRESTRICTED`, belegt: `LAST` auf `NEVER` mit offener Ressource: `BINDING_IN_USE` | gelingt |
| Widerspruch bei der Ablösung | B, `PRV-CT-227`, „Abgewiesen“ | `SCHEMA_VALIDATION_FAILED`, Vorgängerin unverändert | Prüfung fehlt bei `replaces` |
| Vier Augen | B, `PRV-CT-77` | Freigabe durch die vorlegende Person ist `FOUR_EYES_VIOLATION` | Personenvergleich fehlt für eine Ablösung |
| Abgrenzung | B, `PRV-CT-77` | Eine dritte Bindung im selben Bereich ist `BINDING_OVERLAP`; andere Teile, andere Fachdomäne und anderer Mandant sind abgewiesen | Ausnahme von der Überschneidung gilt für jede Bindung der Fachdomäne; je Angabe: nicht verglichen |
| Regeln der Vorlage einer Ablösung | B, `PRV-CT-77` | Je Regel aus `SPEC-675` Nr. 7 a) der dort genannte Code: anderer `endpoint`, andere `coordinationRef`, zwei Klassen auf dieselbe neue und geänderter Typ eines übernommenen Felds `SCHEMA_VALIDATION_FAILED`; ausführbarer Code in `key` `PROVISIONING_MAPPING_REJECTED`; veraltete `replaces.version`, je bei Vorlage und Freigabe, `OBJECT_VERSION_CONFLICT`; die Vorgängerin bleibt unverändert | je Regel: Prüfung fehlt |
| Höchstens eine Nachfolgerin | B, `PRV-CT-77` | Zweite vorgelegte Nachfolgerin und eine Vorgängerin in `RETIRED` sind abgewiesen; von zwei gleichzeitigen Freigaben gelingt eine, die andere ist `OBJECT_VERSION_CONFLICT` | Prüfung fehlt, je bei Vorlage und bei gleichzeitiger Freigabe |
| Gesperrte Vorgängerin | B, `PRV-CT-77` | Manuell gesperrte Vorgängerin ohne `BINDING_REOPEN`: `BINDING_NOT_ACTIVE` | Ablösung umgeht die manuelle Sperre |
| Atomar | B, `PRV-CT-77` | Abbruch vor dem Commit lässt Bindungen, Ressourcen und Aufträge unverändert | Aufträge ziehen in eigener Transaktion um |
| Stilllegung nur ohne Offenes | B, `PRV-CT-78` | Je lebendem Bedarf, jeder Art des Offenen und vorgelegter Nachfolgerin: `BINDING_IN_USE`. Eine Situationssperre allein und ein aufgegebener Entzug zählen nicht (`PRV-CT-158`) | je Bedingung: Prüfung fehlt |
| Stilllegung wirkt | B, `PRV-CT-78` | `RETIRED` ohne Zielzugriff, auditiert; die Liste nicht geführter Objekte ist entfernt (Zusatz nach `SPEC-679` Nr. 1); danach ist eine neue Bindung im selben Bereich freigebbar | Audit fehlt; Liste bleibt gespeichert; stillgelegte Bindung bleibt in der Überschneidungsprüfung |
| Wirksame Freigabe nach der Stilllegung | B, `PRV-CT-159` | Vorlage v freigegeben, danach `retireBinding`: `approvedVersion` v, `proposedBy` und `approvedBy` unverändert. Zusatz nach `SPEC-675` Nr. 5 f): nie freigegeben: leer | Stilllegung leert `approvedVersion` oder die Freigabepersonen |
| Wirksame Freigabe nach der Ablösung | B, `PRV-CT-159` | Nachfolgerin: Stand ihrer Vorlage. Vorgängerin in `RETIRED`: ihr bisheriger Wert, `proposedBy` und `approvedBy` unverändert | Ablösung setzt den Wert an der Vorgängerin; Ablösung leert `approvedBy` der Vorgängerin |
| Zeitgrenzen nach der Ablösung | B, Zusatz nach `SPEC-678` Nr. 1, „Zeitgrenzen je Ziel“ | Einbindung mit 35 s, Vorgängerin mit einem Eintrag in `bindingTimeouts` über 100 s, `apply` liest 230 s: Nach der Ablösung trägt jede Session der Nachfolgerin die 35 s, und ihr Aufruf wird gesendet. Eigener Lauf mit einem Eintrag für die Nachfolgerin, schon beim Start angegeben: Es gelten seine Werte | Eintrag der Vorgängerin geht auf die Nachfolgerin über: Der Rest reicht nicht; Eintrag ohne bestehende Zielbindung beim Start verworfen |
| TLS nach der Ablösung | B, `PRV-CT-205`, Session (d) und Lesesicht | Vorgängerin mit eigenem Eintrag für Anker und Abweichung, Nachfolgerin ohne: Jede Session der Nachfolgerin trägt die globalen Werte und die Anker der Einbindung; ihr `peerTrust.tls` ändert sich allein mit den Ankern der Einbindung | Eintrag der Vorgängerin gilt für die Nachfolgerin, je in der Session und im Prüfwert |
| SSH nach der Ablösung | B, `PRV-CT-208`, Bericht, Nachfolgerin | Vorgängerin mit `RSA_SHA2` und `passwordLogin`, Nachfolgerin ohne Eintrag: Jede Session der Nachfolgerin trägt die Voreinstellung, für sie entsteht weder Ereignis noch Eintrag in `sshDeviations` | Eintrag der Vorgängerin gilt für die Nachfolgerin |
| Kein Betrieb nach der Stilllegung | B, `PRV-CT-78` | Bestandslauf und neuer Bedarf sind `BINDING_NOT_ACTIVE`, der Bedarf mit Rollback der fachlichen Änderung | Bestandslauf beginnt; fachliche Änderung bleibt bestehen |
| Prüfwert nach der Stilllegung | B, `PRV-CT-207`, Lesesicht; `tls` als Zusatz nach `SPEC-675` Nr. 5 f) | Bindung mit hinterlegtem Schlüssel und eigenen Ankern: In `RETIRED` sind `peerTrust.ssh` und `peerTrust.tls` leer, auch an einer abgelösten Vorgängerin | je Wert: bleibt in `RETIRED` gefüllt |
| Prüfobjekte nach der Stilllegung | B, `PRV-CT-213`, Wechsel und Leer | In `RETIRED` ist `peerSecurity` leer. Ein vorher erhaltenes Objekt lässt nach der Stilllegung keine Gegenstelle mehr gelten: `clientContext` `TRANSPORT_NOT_SECURED`, `acceptsHostKey` falsch, `offer.hostKey` leer | `RETIRED` liefert ein Ergebnis; vorher erhaltenes Objekt gilt weiter |
| Prüfobjekte der Nachfolgerin | B, `PRV-CT-213`, Grenze | Nachfolgerin mit eigenem Eintrag für Anker, Abweichung und Schlüssel: Allein dieser gilt | Eintrag der Vorgängerin gilt für die Nachfolgerin |
| `RETIRED` ist endgültig | B, `PRV-CT-78` | Vorlage, Freigabe, Sperre und erneute Stilllegung sind `BINDING_NOT_ACTIVE`, auditiert, Zustand unverändert | je Operation: gelingt an einer stillgelegten Bindung |
| Kein Befund für Stillgelegtes | B, `PRV-CT-78` | `findings` ist leer, der Bericht der Initialisierung nennt die Bindung nicht, auch ohne Zuordnung | `findings` nennt `BINDING_VIOLATION` in `RETIRED` |
| Operationen für `iam` | I, `PRV-CT-79` | `retireBinding` und eine Vorlage mit `replaces` sind `ACCESS_DENIED` | je Operation: für `iam` zugelassen |
| Stilllegen gibt `iam` frei | I, `PRV-CT-112` | Die Bindung von `iam` ist wegen der `ACTIVE`-Bindung einer anderen Fachdomäne `BLOCKED` (slice-660, U-11). Nach Stilllegen der anderen und unveränderter Übergabe: `ACTIVE`, Entzug `VERIFIED`, kein `OPERATOR_BINDING_CHANGE` | Stillgelegte Bindung einer anderen Fachdomäne zählt für `iam` weiter |
| Restore vor der Ablösung | B, `PRV-CT-80` | Kein Schreibaufruf der Vorgängerin; nach wiederholter Ablösung läuft der Entzug sofort, der erweiternde Auftrag bleibt `HELD` | Ablösung hebt die Restore-Sperre auf |
| Zurückgenommene Wirkung unter der Restore-Sperre | B, `PRV-CT-80` | Nimmt eine Klasse `membersGrant` zurück, `absenceGrants` von `true` auf `false`, `memberRemovalGrants` oder `removalGrants` von `LAST` auf `NEVER` oder ändert sie die Folge in `narrowToWide`, ist die Freigabe je Angabe bis zum Ende der Restore-Sperre `BINDING_IN_USE` | Grund (6) fehlt; je Angabe aus Grund (6): nicht verglichen |
| Abwesenheit nach der Ablösung | B, `PRV-CT-81` | Trifft der neue Schlüssel kein Objekt, sind `DELETE` und Entzug `WRITE_LOCKED` und gemeldet, nie `VERIFIED`, ohne Anlage; zeigt ein Lesen das Objekt unter der belegten Kennung, laufen sie | `ABSENT` zählt als Zielabwesenheit; ein vollständiger Bestandslauf ohne die Kennung zählt als Zielabwesenheit |
| Abwesenheit nach der Ablösung bestätigen | B, `PRV-CT-171` | Ein vor der Ablösung bestätigtes Mitglied ist zu entziehen; der Test löscht das Objekt, danach Ablösung: mehrdeutig, `absenceUnconfirmed` wahr; P `false`, Q `true`, erneutes Lesen, `VERIFIED` ohne Schreibaufruf | Zweifel nach einer Ablösung gilt nicht als bestätigbar |
| Bestätigung vor der Ablösung | B, Zusatz nach `SPEC-675` Nr. 6 | Allein P hat bestätigt: Mit der Ablösung ist `absenceStatedBy` leer. Beide haben bestätigt: Der Vermerk geht über, kein neuer Zweifel, ein späteres Vorfinden widerlegt | Erste Bestätigung geht über; Vermerk geht verloren |
| Löschen ohne gesendeten Aufruf | B, Zusatz nach `SPEC-677` Nr. 9 b) | `DELETE` einer Ressource, die nach dem Restore noch auf das Ende des Wartens wartet, endet `APPLIED` ohne `PROCEED`: Ihre Abwesenheit gilt nicht nach `SPEC-675` Nr. 7 c) als verifiziert, sie bleibt nach der Ablösung mehrdeutig | `APPLIED` ohne `PROCEED` zählt für das Löschen |
| Anlage ohne Eigentumsnachweis | B, `PRV-CT-81` | `CREATE` in `APPLIED` ohne Nachweis: nach `RESUME` keine zweite Anlage | `APPLIED` ohne Eigentum ausgenommen |
| Ausnahme von der Mehrdeutigkeit | B, `PRV-CT-81` | Verifiziert Gelöschtes und eine als nicht gewirkt geklärte Anlage lassen sich anlegen; eine neue Schutzmaßnahme ist erfüllt | Ausnahme fehlt, je für verifiziert gelöscht und für geklärte Anlage |
| Nachweis der Nachfolge | B, `PRV-CT-81` | Ohne `PTC-CT-08` für das Paar ist die Freigabe `CAPABILITY_MISSING` | Freigabe ohne Nachweis |
| Laufende Freigabe | B, `PRV-CT-82` | Erfassung, Auftrag aus `RESTORE` und `releaseRemoval` warten und werden danach übersetzt; ein Worker mit älterem Lesestand schreibt nichts mehr | `FOR SHARE` fehlt, je Weg: Erfassung, `RESTORE`, `releaseRemoval`, Übernahme durch den Worker; `leaseVersion` unverändert |
| Übersetzung alter Angaben | B, `PRV-CT-82` | Nach einer und nach zwei Ablösungen wird ein Bedarf mit der ersten Bindung übersetzt und unter der letzten `VERIFIED`; eine neue Ressource erhält neue Klasse und neuen Schlüssel; ohne Nachfolgeklasse `BINDING_NOT_ACTIVE` mit Rollback | Bedarf mit abgelöster Bindung abgewiesen; allein eine Ablösung verfolgt; fehlende Nachfolgeklasse still übergangen |
| Vertrag der Nachfolge | Connector-Vertrag, `PTC-CT-08`, Paar einer Ablösung | Die neue Umsetzung liest dieselbe stabile Zielkennung, dieselben Feldwerte und Mitglieder; ein Merkmal, das die frühere als wahr liest, auch das einer noch früheren, liest sie ebenso | Fake-Connector bildet unter neuem Schlüssel eine andere Kennung; Merkmal der früheren Umsetzung nicht erkannt |
| Ablösung braucht die Zuordnung | B, `PRV-CT-84` | Allein die Zuordnung der Vorgängerin: Freigabe `BINDING_VIOLATION`, beide Bindungen unverändert; mit der der Nachfolgerin gelingt sie | Freigabe ohne Zuordnung der Nachfolgerin gelingt |
| Ablösung | B, `PRV-CT-97` | Die Ursachen beider Bindungen stehen an der Nachfolgerin, die Bestätigung nicht; an der abgelösten ist jede Operation `BINDING_NOT_ACTIVE` | Ursachen einer der beiden Bindungen gehen verloren; Bestätigung geht über |

**Bau-Zellen zum entfallenden Teil** (`SPEC-675` Nr. 5 b);
[ADR-0175](../../adr/0175-zielbindung-mit-mehreren-teilen.md)). `PRV-CT-110` ersetzt den Übergangsfall
„Entfallender Teil bis slice-659“ aus slice-663; „Fall → Ziel“ nennt ihn.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Offenes im entfallenden Teil | B, `PRV-CT-110` | Je Art (lebender Bedarf, wartender Entzug, Quarantäne, Schreibsperre, unbekannter Ausgang, Ressource in p1 und p2, unbekannte Teile, zuletzt gelesenes p2): `BINDING_IN_USE`, nichts geändert, ein Entzug läuft weiter. Offenes allein in p1 gelingt | Freigabe ohne Prüfung; frühere oder zuletzt gelesene Teile zählen nicht |
| Bestand belassen | B, `PRV-CT-110` | Verwaist mit `REMOVE` ohne Löschfreigabe: `BINDING_IN_USE`; mit `leftParts` gelingt es ohne Zielaufruf, mit offenem Löschauftrag nicht. Die nächste Vorlage beginnt leer | `leftParts` übergeht offene Aufträge; `leftParts` bleibt stehen |
| Gesperrte Bindung | B, `PRV-CT-110` | Erneute Vorlage ohne p2 bei Quarantäne in p2: `BINDING_IN_USE` | Erneute Vorlage prüft nicht |
| Gleichzeitiger Bedarf | B, `PRV-CT-110` | Bedarf in p2 wartet und wird abgewiesen, oder die Freigabe ist `BINDING_IN_USE` | Freigabe wartet nicht auf den Bedarf |
| Teil kommt zurück | B, `PRV-CT-110` | Objekt ohne eigene Merkmale ist fremd; bei eigenen Merkmalen wird ein verlangter, inzwischen fehlender Inhalt hinzugefügt | Eigentumsbeleg überdauert; Stand je Inhalt überdauert |
| Keine Namen | B, `PRV-CT-111` | Kein Name eines Teils in Audit, Fehlern, Logs und Metriken der Fälle zu `PRV-CT-110` | Audit nennt einen Teil |
| Fassung neben Nachfolgerin | B, `PRV-CT-109`, je eigener Lauf | Beide vorgelegt: Die Freigabe der einen gelingt, die der anderen ist danach `OBJECT_VERSION_CONFLICT` | Fassung und Nachfolgerin gelten als überschneidend |

**Bau-Zellen zu den Einträgen der Bereiche** (`SPEC-675` Nr. 3 d);
[ADR-0184](../../adr/0184-ueberschneidung-ueber-mandanten-und-uebergabe-der-zielbindungen.md)).
A und B sind zwei Mandanten.
Träger P sind dieselben Fälle an PostgreSQL als E2E aus `referenzanwendung/` hinter `make e2e-embedded` (`SPEC-682`):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Stilllegung über Mandanten | B und P, `PRV-CT-137` | Nach `retireBinding` in A ist der Bereich in B freigebbar, vorher ist die Freigabe `BINDING_OVERLAP` | Einträge einer stillgelegten Bindung bleiben |
| Neue Fassung ohne p2 | B und P, `PRV-CT-137` | Mit der Freigabe der Fassung von A ist p2 in B freigebbar; solange sie allein vorgelegt ist, ist die Freigabe in B `BINDING_OVERLAP` | Freigabe einer neuen Fassung lässt die Einträge der geltenden stehen; die Vorlage entfernt sie |
| Ablösung ersetzt die Einträge | B und P, Zusatz nach `SPEC-675` Nr. 3 d) | Nach der Freigabe der Nachfolgerin tragen allein ihre Einträge den Bereich; eine Freigabe in B bleibt `BINDING_OVERLAP`, nach Stilllegen der Nachfolgerin gelingt sie | Einträge der Vorgängerin bleiben; die Nachfolgerin erhält keine |

**Bau-Zellen zu Löschfreigabe und Abfrage bei der Initialisierung** (`SPEC-675` Nr. 2 c) und Nr. 7, `SPEC-677` Nr. 6 f);
[ADR-0180](../../adr/0180-wirkung-und-ende-der-loeschfreigabe.md),
[ADR-0181](../../adr/0181-zurueckhalten-bei-der-initialisierung.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Freigabe bei anderer Behandlung | B, `PRV-CT-117` | Verwaist mit `RETAIN`, neue Klasse `REMOVE`; Freigabe zu `REMOVE` mit lebendem Bedarf, neue Klasse `DISABLE` mit `absenceGrants`: je kein `DELETE` und kein `DISABLE` ohne neue Freigabe; eine neue wirkt | Freigabe wirkt für die andere Behandlung; alte Freigabe wird trotz anderer Behandlung zurückgegeben |
| Freigabe bei gleicher Behandlung | B, `PRV-CT-117` | Sie wirkt nach der Ablösung weiter | Freigabe geht mit der Ablösung verloren |
| `KEEP` vor der Ablösung | B, `PRV-CT-117` | Neue Klasse mit anderer Behandlung: weiter kein Auftrag | `KEEP` endet mit der Ablösung |
| Entfallender Teil mit `DISABLE` | B, `PRV-CT-117` | `leftParts` nennt den Teil, verwaist mit `DISABLE` und `absenceGrants` ohne Freigabe: Die Freigabe der Fassung gelingt; mit offenem Auftrag `BINDING_IN_USE` | Allein `REMOVE` ausgenommen; offener Auftrag ausgenommen |
| Stilllegen nach `KEEP` | B, `PRV-CT-115` | Je Lauf aus L-10 (slice-666) gelingt `retireBinding` nach `KEEP`, auch ohne `DELETE` in `released`; ohne `KEEP` ist es `BINDING_IN_USE` | Ressource bleibt nach `KEEP` offen |
| Stilllegen bei unbekanntem Ausgang | B, `PRV-CT-115` | `KEEP` nach `UNKNOWN` des `DELETE`: `BINDING_IN_USE` bis zur Klärung, danach gelingt es | `KEEP` beendet die Schreibsperre für die Prüfung der Stilllegung |
| Keine Abfrage nach Stilllegen | B, `PRV-CT-119` | `causeFor` wird für eine Bindung in `RETIRED` nicht aufgerufen | `RETIRED` gefragt |

**Bau-Zellen zum Stand nach einem Restore** (`SPEC-675` Nr. 3 b) und Nr. 7;
[ADR-0185](../../adr/0185-pruefwert-nach-dem-restore.md)).
Bezeichnungen wie in slice-663 §3:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Ablösung nach dem Restore | B, `PRV-CT-105` (d) | Ablösung mit D1 und in eigenem Lauf mit D3: Der Entzug wartet; nach der Bestätigung an der Nachfolgerin läuft er | Die Nachfolgerin trägt kein Kennzeichen |
| Restore vor eine Ablösung | B, `PRV-CT-105` (g) | Beide Werte leer, das Objekt entstand unter der neuen Umsetzung: Er wartet; nach der wiederholten Ablösung läuft er. Umkehrung belegt: Er läuft sofort | Verglichen wird allein der Wert, nicht die `connectorId` |
| Geänderter Schlüssel | B, `PRV-CT-105` (h), je eigener Lauf | Ablösung mit geändertem Schlüssel bei gleicher Umsetzung und gleichem Wert, je nach der Sicherung und erst nach dem Restore: Er wartet, nach der Bestätigung nicht mehr | je Lauf: Die Ablösung macht das Kennzeichen nicht unbestimmt |

**Bau-Zellen zu Abweichung und gewollter Änderung** (`SPEC-677` Nr. 4 und Nr. 7, `SPEC-675` Nr. 7;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Umbenanntes Feld | B, `PRV-CT-102` | Ein bestätigter Eintrag fehlt nach der Ablösung im Ziel: Abweichung, kein Aufruf | Stand unter dem alten Feldnamen verloren |
| Geschuldeter Entzug | B, `PRV-CT-102` | Entzug mit `DISCARD` verworfen, während der Bedarf lebt: Nach dessen Entfall trägt ihn ein neuer Auftrag, `retireBinding` ist `BINDING_IN_USE`; erst nach dessen `DISCARD` gelingt es | Stilllegung trotz zu entfernendem Inhalt; `DISCARD` gibt auch bei lebendem Bedarf auf |
| Stilllegung mit `RETAIN` | B, `PRV-CT-102` | `retireBinding` gelingt, wenn alles bestätigt ist, auch nach verworfener Anlage | Bestätigtes gilt als zu entfernen; nie hergestellte Anwesenheit gilt als zu entfernen |
| Lebende Schutzmaßnahme | B, `PRV-CT-102` | Nach `VERIFIED` gelingt die Ablösung mit geänderter Klasse | Inhalt bleibt zu entfernen, die Ablösung wird abgewiesen |

**Bau-Zellen zur Stilllegung nach dem Aufgeben und neben einer Schutzmaßnahme** (`SPEC-675` Nr. 2 b) und Nr. 7,
`SPEC-677` Nr. 5; [ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md),
[ADR-0191](../../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md)). Das Aufgeben selbst trägt
slice-676:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Nach dem Aufgeben | B, `PRV-CT-158` | `RETAIN`, Bedarf entfallen, Entzug in `QUARANTINED`, je abgewiesen und nicht eindeutig lesbar: Nach `DISCARD` gelingt `retireBinding` | Aufgegebener Entzug zählt als offen; Situationssperre zählt als offen |
| Schutzmaßnahme bleibt offen | B, `PRV-CT-158` | Der Auftrag trägt a und das x der lebenden Schutzmaßnahme: nach `DISCARD` `BINDING_IN_USE` | Der Entzug der lebenden Schutzmaßnahme wird mit aufgegeben |
| Ungeklärter Aufruf | B, `PRV-CT-158` | `ADD_MEMBER` ohne geklärten Ausgang: nach `DISCARD` `BINDING_IN_USE`, nach der Klärung gelingt es | `DISCARD` hebt die Schreibsperre auf |
| `REMOVE` ohne Freigabe | B, `PRV-CT-158` | Nach `DISCARD` des Entzugs von a steht das Löschen aus: `BINDING_IN_USE`; nach `KEEP` gelingt es | `DISCARD` beendet auch die Behandlung nach `REMOVE` |
| `RETAIN` nach `ABSENT` | B, `PRV-CT-158` | Das Leeren blieb unbestätigt, der Bedarf mit `ABSENT` entfällt: Nach `DISCARD` gelingt `retireBinding` | Unbestätigtes Leeren bleibt nach dem Aufgeben offen |
| Mehrdeutig ohne Offenes | B, `PRV-CT-158` | Kein Auftrag, nichts zu entfernen, der Bestandslauf ist mehrdeutig: `retireBinding` gelingt | Situationssperre zählt als offen |
| Aufgeben neben einer Ablösung | B, `PRV-CT-164` | Klasse, deren Kennung das Ziel vergibt; Konto ersetzt; je eigener Lauf Ablösung vor und nach `releaseOwnership`: Unter der Nachfolgerin gelingt `adopt` durch B, durch A ist es `FOUR_EYES_VIOLATION` | Ressource mit Vermerk bleibt nach der Ablösung mehrdeutig; der Vermerk geht nicht über |
| Aufgeben an einer stillgelegten Bindung | B, `PRV-CT-165` | `releaseOwnership` bei `RETIRED`: `BINDING_NOT_ACTIVE`, auditiert, Beleg unverändert | `RETIRED` nicht geprüft |
| Geschuldetes nach dem Aufgeben | B, `PRV-CT-166` | `REMOVE` und ein zu entfernendes Mitglied stehen aus, Beleg aufgegeben: `BINDING_IN_USE`; nach `KEEP` und dem Verwerfen des Entzugs gelingt `retireBinding` | Stilllegen gelingt, obwohl Geschuldetes aussteht |
| Löschfreigabe bei erneuter Übernahme | B, Zusatz nach `SPEC-675` Nr. 5 d) | Nach der Ablösung wird eine eigene Ressource mit geltender Löschfreigabe erneut übernommen: Die Freigabe endet, kein `DELETE` ohne neue | Erneute Übernahme lässt die Freigabe bestehen |
| Abbruch einer erneuten Übernahme | B, `PRV-CT-178` | Nach der Ablösung wird die eigene Ressource erneut übernommen, Schutzmaßnahme gegen x; Abbruch vor dem Entzug: x wird entfernt, das Eigentum besteht | Objekt gilt nach dem Abbruch als fremd; keine neue Ableitung |
| Entzug in einer erneuten Übernahme | B, `PRV-CT-178`; Ausfall als Zusatz nach `SPEC-677` Nr. 2 a) 6. (3) | Wie zuvor, je eigener Lauf `ADD_MEMBER` ohne Nachweis und Quelle für Zulassungen innerhalb der Frist nicht lesbar: x wird entfernt, die Erweiterung nicht gesendet | Die Übernahme hält auch an einer eigenen Ressource den Entzug zurück |
| Verbotener Inhalt neben einer erneuten Übernahme | B, `PRV-CT-179` | Eigene Ressource, nach der Ablösung erneut übernommen; Schutzmaßnahme gegen z, die Freigabe nennt z nicht. z kommt hinzu, während b in `QUARANTINED` und, eigener Lauf, in `HELD` steht, danach Bestandslauf: z entfernt, sein Auftrag trägt `adoption` falsch, die Absicht bleibt offen; `RESUME` bzw. Freigabe: `ADOPTED` | Am eigenen Objekt wartet z bis `ADOPTED`; das Ende des Auftrags für z mit `VERIFIED` beendet die Übernahme; er trägt `adoption` wahr (je eine) |
| Reihenfolge und Inhalt des eigenen Entzugs | B, `PRV-CT-179` | z kommt bei offenem Entzug von a hinzu: erst a, dann z, dann b, der Aufruf zu a nennt z nicht. Eigener Lauf, a kommt wieder hinzu, während der Auftrag für z offen ist: Sein Aufruf nennt a nicht, danach entzieht ein Auftrag mit `adoption` wahr a | Der Entzug von a nimmt z mit; der Auftrag für z nimmt a mit; zwei einschränkende Aufträge sind zugleich offen |
| Eigener Entzug scheitert | B, `PRV-CT-179` | Der Entzug von z scheitert: b wartet, gemeldet, die Absicht bleibt offen | b wird vor dem Ende des Entzugs gesendet; keine Meldung |
| Freigabe entzogen neben dem eigenen Entzug | B, `PRV-CT-179` | Freigabe entzogen, während b in `QUARANTINED` steht: Auftrag für z `DISCARDED` mit `RELEASE_WITHDRAWN`, Absicht beendet; mit der neuen, freigegebenen Sollversion wird z entfernt | `RELEASE_WITHDRAWN` am Auftrag für z lässt die Absicht offen; z gilt als aufgegeben |
| Verbotener Inhalt außerhalb des bisherigen Umfangs | B, `PRV-CT-179` | Mitglieder verwaltet die Ressource erst mit der neuen Übernahme: kein Aufruf für z vor `ADOPTED`, keine `FIELD_NOT_MANAGED`, gemeldet, danach entfernt; gleich nach einem Neustart | z außerhalb des bisherigen Umfangs erhält sofort einen Auftrag; der bisherige Umfang ist nicht gespeichert |
| Bestätigter Entzug vor der Ablösung | B, Zusatz nach `SPEC-675` Nr. 4 g) | Kennung verloren, Entzug bestätigt und noch nicht gesendet, dann Ablösung: Befund und Bestätigung entfallen, kein Aufruf ohne neue Bestätigung | Bestätigung geht auf die Nachfolgerin über |
| Rückkehr nach der Stilllegung | B, `PRV-CT-05`, `SPEC-677` Nr. 9 a), `SPEC-119` Nr. 3 | Worker 1 füllt allein einen Entwurf und kehrt ohne `PROCEED` mit `UNKNOWN` zurück, nachdem `retireBinding` gelungen ist: kein Eintrag in `calls`, kein Auftrag, der Bereich bleibt frei, genau ein Logeintrag `WARN` mit `SENT_POSSIBLE` | Eintrag an der stillgelegten Bindung; kein Logeintrag |
| Rückkehr nach der Ablösung | B, `PRV-CT-05`, `SPEC-677` Nr. 9 a) | Wie zuvor, statt der Stilllegung eine Ablösung: Der Aufruf steht an der Ressource unter der Nachfolgerin in `calls`, ein schon bestätigter Entzug ist dort wieder geschuldet | Ablösung verliert den Aufruf; Eintrag an der Vorgängerin |
| `KEEP` neben einer Schutzmaßnahme | B, `PRV-CT-156` | m lebt allein, `KEEP` mit `{m}`: `BINDING_IN_USE`; nach dem Entfall von m gelingt es | `retireBinding` übergeht eine lebende Schutzmaßnahme |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Zustand der Bindung | `PROPOSED` · `ACTIVE` · `BLOCKED` · `RETIRED`; ohne Ablösung · Vorgängerin mit vorgelegter Nachfolgerin · Nachfolgerin nach einer · nach zwei Ablösungen |
| Offenes an der Ressource bei Ablösung oder Stilllegung | nichts · jede Art aus `SPEC-675` Nr. 7 b) (1); Klasse unverändert · geändert |
| Aufruf ohne `PROCEED`, der später zurückkehrt | keiner · nach der Ablösung · nach der Stilllegung |
| Zuordnung der Zugangsdaten | allein Vorgängerin · auch Nachfolgerin |
| Zeitgrenzen in `bindingTimeouts` | kein Eintrag · allein Vorgängerin · auch Nachfolgerin |
| Zurückhalten | keine Ursache · je eine an beiden Bindungen |
| Löschfreigabe bei der Ablösung | keine · vorab · nach dem Entfall · `KEEP`; Behandlung der neuen Klasse gleich · anders |
| Erneute Übernahme einer eigenen Ressource | keine · ohne · mit verbotenem Inhalt im · außerhalb des bisherigen Umfangs; dabei offen: Entzug · Erweiterung in `QUARANTINED` · in `HELD` |
| Kennzeichen nach einem Restore | keines · Ablösung vor · nach dem Restore; Schlüssel gleich · geändert |
| Teile der neuen Fassung | alle bisherigen · einer entfällt, ohne · mit `leftParts` · kommt zurück; Offenes darin · keines |
| Andere Bindung im frei werdenden Bereich | keine · in einem anderen Mandanten, Freigabe vor · nach dem Entfallen |
| Fachdomäne | außer `iam` · `iam` |
| Initialisierung | mit Restore-Angabe · ohne |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat „Ein Wert statt mehrerer“, „Strengere Angabe“, „Lockerere Angabe“,
„Widerspruch bei der Ablösung“, „Prüfobjekte nach der Stilllegung“, „Prüfobjekte der Nachfolgerin“, „Rückkehr nach der
Stilllegung“ und „Rückkehr nach der Ablösung“ gegen die Spezifikation gelesen; der Bericht liegt nach der Vorlage
unter `docs/reviews/`. Die drei Zellen zu `PRV-CT-227` sind gelesen
([Review](../../../reviews/2026-12-25-adr-0238-review.md)), die übrigen fünf noch ungeprüft
([Review](../../../reviews/2026-12-24-offener-aufruf-ohne-lease-review.md)).

**Start** (`next` → `in-progress`): [slice-693](slice-693-entzug-bei-verlorener-kennung-bestaetigen.md)
und [slice-672](slice-672-oeffnendes-entfernen-nach-dem-loeschprotokoll-zurueckhalten.md) liegen in `done/`.
[ADR-0185](../../adr/0185-pruefwert-nach-dem-restore.md) ist angenommen, ihr Text steht gegengelesen in der
Spezifikation ([Gegenlesen der Übernahme](../../../reviews/2026-12-23-uebernahme-adr-0180-0181-0182-0185-review.md));
sie regelt das Kennzeichen auch für die Ablösung, und §3 führt die Teilfälle aus `PRV-CT-105`. Kein Slice in
`in-progress/` nennt in §3 `blf-provisioning` oder `open-iam-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) beginnt und bevor `wave-008-release` die
Bibliothek veröffentlicht. Vor dem ersten Release
liegt außerdem die schriftliche Bestätigung des Datenschutzbeauftragten nach
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) vor, und sie umfasst die
Ausnahme aus [ADR-0182](../../adr/0182-loeschumfang-in-der-provisionierungsbibliothek.md). Die Bedingung führt die
[Roadmap](../in-progress/roadmap.md) bei `wave-008-release`; die Closure dieses Slice hängt nicht daran.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bau verlangt eine Änderung, die jeder gebaute Connector
  umsetzen muss; dann trägt ein eigener Slice die Connectoren.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Die Freigabe einer Ablösung schreibt alle Ressourcen und offenen Aufträge der Vorgängerin in einer Transaktion um.
  Ihre Dauer bei großem Bestand ist nicht gemessen; solange sie läuft, warten Erfassung und Worker dieser Bindung. —
  **Ausgang:** bei der Closure.
- [slice-603](slice-603-entfernen-eines-ziels-in-der-komposition-anbinden.md) bindet das Entfernen eines Ziels von `iam`
  an und startet nach slice-660. Startet er vor diesem Slice, liest dieser §3 gegen den Bestand. — **Ausgang:** bei der
  Closure.
- [ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md) führt Teilfälle zu Ablösung und
  Stilllegung. — **Ausgang:** entfallen: Sie ist seit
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
