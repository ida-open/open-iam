# Slice slice-840: Reihenfolge, Abweichung und manuelle Entscheidung der Provisionierungsbibliothek

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h) und i)
· [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md),
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)

**Berührte Spec-Stellen:** `SPEC-119` Nr. 3 · `SPEC-348` Nr. 2 · `SPEC-532` · `SPEC-674` Nr. 2 und Nr. 3 · `SPEC-677`
Nr. 1 e) und f), Nr. 2 b) und e), Nr. 4, Nr. 5 und Nr. 7 · `SPEC-679` Nr. 2 · `SPEC-682` (`PRV-CT-05`, `PRV-CT-21`,
`PRV-CT-23`, `PRV-CT-38`, `PRV-CT-39`, `PRV-CT-98` bis `PRV-CT-100`, `PRV-CT-209` und `PRV-CT-229` (2) und (4), je mit
den Teilfällen der Zellen unten) · `ARC-222`, `ARC-223`

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

**Ziel:** Mehrere Aufträge derselben Ressource laufen in der Folge ihrer Sollversionen, ein überholter schreibt nicht
weiter, eine Abweichung im Ziel ist gemeldet und hält keine gewollte Änderung auf, und über einen Auftrag in Quarantäne
entscheidet ein Berechtigter.

**Herkunft:** der dritte von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2027-01-01 aus
[slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md) abgetrennt, weil er für ein Review zu groß
war ([Plan-Review](../../../reviews/2027-01-01-slice-541-plan-review.md), F-2). Die Kennungen der Zellen sind
unverändert; neu sind WE-7 und WE-8.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Worker, Lease, Vorab-Abgleich, Verifikation, Stand je Inhalt, Entzug vor Erweiterung, Entzug neben einer Abweichung,
  Übergehen und Melden einer nicht lesbaren Zeile — geliefert mit slice-839.
- Älterer Auftrag in `HELD`, ungeklärter Aufruf eines überholten Auftrags (`PRV-CT-209`), nicht lesbarer Auftrag mit
  offenem Aufruf — [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md), der Restore-Sperre
  und Fortsetzung nach unbekanntem Ausgang baut.
- Kein Aufgeben eines Entzugs durch `RESUME`, Aufgeben durch `DISCARD` —
  [slice-676](slice-676-freigabe-neben-einer-schutzmassnahme-und-aufgeben-eines-entzugs.md); `FIELD_NOT_MANAGED` —
  [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md).
- Vorlage und Rückführung einer Abweichung, `DriftHandler` und Bestandslauf —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md). Bis dahin steht eine Abweichung im Audit, und
  nichts wird zurückgeführt.
- Schutzmaßnahme — [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md); Situationsklassifikation und
  letzter Bedarf — [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md).
- `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); `ProvisioningOrderPort` bleibt
  daneben bestehen.

## 2. Definition of Done

### Liefer-Punkte

- [ ] **Reihenfolge und Abweichung:** „Laufender Aufruf“, Z-12, Z-13, Z-15, Z-16, Z-25, NP-7, NP-8 und die Zellen zur
      Abweichung sind grün, ihre Mutationen rot.
- [ ] **Manuelle Entscheidung:** `ProvisioningOrderDecisionPort` mit `RESUME` und `DISCARD`; `PRV-CT-23`, WE-1 bis WE-8
      und der Übergangsfall zum verworfenen Entzug sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt die Folge mehrerer Aufträge, die Meldung einer Abweichung, die
      Entscheidung über einen Auftrag in Quarantäne und dass `RESUME` einen überholten Auftrag beendet.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541 und slice-839 bleiben grün, auch G-1 bis G-4. Die Übergangsfälle „Ältere und
      jüngere Aufträge bis slice-840“, „Abweichung bis slice-840“ und „Manuelle Entscheidung bis slice-840“ aus
      slice-839 ersetzen die dort genannten Zellen; „Fall → Ziel“ nennt alle drei (`make umzugsbilanz`).
- [ ] Spec-Review der Festlegungen nach [MR-005](../../../../harness/conventions/MR-005-spec-review.md) liegt vor dem
      ersten Code-Commit vor; ein Review einer übernommenen ADR zählt für deren Stellen.
- [ ] Bestand: Die Vertrags-, Integrations- und E2E-Fälle von `iam` laufen unverändert.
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

Die Pfade in `blf-provisioning` legen slice-541 und slice-839 an; vor `next/` wird die Tabelle gegen den Bestand
gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/`, `tools/repo/ports/signaturstand.txt` | update | `ProvisioningOrderDecisionPort` mit `RESUME` und `DISCARD` |
| `blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Errors.kt` | update | `PROVISIONING_RESUME_REJECTED`, soweit es noch fehlt (`SPEC-681`) |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | Aktualität und Befund je Schreibaufruf, Warten auf den älteren Auftrag, Abweichung |
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/OrderDecisions.kt` <!-- d-check:ignore (geplante Datei) --> | neu | Umsetzung von `ProvisioningOrderDecisionPort` mit Berechtigung, Sperre der Ressource und Audit in einer Transaktion |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> und sein Lauf in `src/test/` | update | Fälle der Zellen unten |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningDomainFixture.kt` <!-- d-check:ignore (geplante Datei) --> | update | `ProvisioningAuthority` mit `ORDER_DECISION`; gestelltes `PrincipalIdentity` (WE-5) |
| `harness/README.md` §Sensors, `harness/sensors/contract-test.md` | update | neue Fälle in `make contract-test` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, `docs/user/auftraege-und-warteschlangen.md` | update | dritter Liefer-Punkt; der Satz zum neueren Auftrag aus slice-838 §3 |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

**Träger:** B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`.

**Reihenfolge der Aufträge** (`SPEC-119` Nr. 3, `SPEC-677` Nr. 1 e) und Nr. 2 b) und e)); NP-7 und NP-8 kommen aus
[slice-838](slice-838-nicht-lesbare-zeile-in-provisionierung-zuweisung-und-rollenneuberechnung.md):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Laufender Aufruf, `SPEC-677` Nr. 1 e) | B, `PRV-CT-05` | `ADD_MEMBER` für X gesendet, Wirkung und Antwort am Fake-Connector zurückgehalten: Der jüngere Entzug von X ruft bis zur Antwort, längstens bis zum Ablauf der Lease, nichts auf und endet nicht `VERIFIED`, bevor der ältere Auftrag abgeschlossen ist; danach fehlt X im Ziel | Die Prüfung auf ältere Aufträge in `IN_PROGRESS` und `RECONCILING` entfällt: Der Entzug liest X als abwesend und endet `VERIFIED`, danach wirkt `ADD_MEMBER` |
| Z-12, `SPEC-677` Nr. 1 e) (`RECONCILING`, jede Art) | B, `PRV-CT-05` | Der ältere Auftrag steht nach bekanntem Ausgang wegen abweichenden Istzustands in `RECONCILING`: Ein jüngerer einschränkender, erweiternder und neutraler Auftrag ruft je nichts auf, bis der ältere den Zustand verlässt | Prüfung nennt allein `IN_PROGRESS`; Prüfung gilt allein für `RESTRICTING` |
| Z-13, `SPEC-677` Nr. 1 e) (überholter Auftrag) | B, `PRV-CT-05` | Älterer Auftrag mit zwei Schreibaufrufen, der jüngere entsteht während des ersten: Der zweite wird nicht gesendet. Der ältere endet `DISCARDED`, nie `VERIFIED`, auch wenn er nur einen Schreibaufruf hat | Aktualität wird allein zu Beginn des Versuchs geprüft; überholter Auftrag verifiziert noch und endet `VERIFIED` |
| Z-15, `SPEC-677` Nr. 1 e) (andere Zustände) | B, `PRV-CT-05` | Älterer Auftrag je in `PENDING`, `RETRYABLE` mit laufendem Backoff, `QUARANTINED`, je ohne unbekannten Ausgang: Der jüngere Entzug läuft ohne Vorstellen der Uhr. `HELD`: slice-674 | Jeder nicht abgeschlossene ältere Auftrag hält den jüngeren auf |
| Z-16, `SPEC-677` Nr. 1 e) (Warten) | B, `PRV-CT-05` | Während des Wartens bleiben `attempts` und `code` des jüngeren unverändert, es entsteht keine Abweisung im Audit und keine Meldung | Warten endet als `RETRYABLE` mit gezähltem Versuch oder wird gemeldet |
| Z-25, `SPEC-677` Nr. 2 e) (Bindung des Befunds) | B, `PRV-CT-21`, `PRV-CT-38`, `PRV-CT-39` | Zwischen Vorab-Abgleich und Versand ändert sich der Bindungs- oder Eigentumsstand erkennbar: Vor dem Versand liest der Auftrag erneut und entscheidet nach dem neuen Befund; die übrigen Prüfungen laufen je Schreibaufruf | Befund des ersten Lesens gilt für den ganzen Auftrag |
| NP-7 | B, `PRV-CT-229` (4) | Alter Auftrag setzt R und ist nicht lesbar, der jüngere entzieht R; danach ist der alte lesbar; je eigener Lauf mit dem alten Auftrag in `PENDING`, `RETRYABLE`, `RECONCILING` und `IN_PROGRESS`: Der jüngere wird `VERIFIED`, bei laufender Lease des alten erst nach ihrem Ablauf; der alte ist mit dessen Beginn `DISCARDED` und schreibt nach der Heilung nicht; R fehlt. `HELD` und offener Aufruf: slice-674 | Jüngerer wartet auf die Heilung; Lease nicht beachtet; alter schreibt nach der Heilung |
| NP-8 | B, `PRV-CT-229` (2) | Gleiche `desiredVersion`: Die Erweiterung wartet auf den nicht lesbaren Entzug, der Entzug läuft neben der nicht lesbaren Erweiterung. Übernahme: slice-695 | Erweiterung überholt den Entzug; Entzug wartet auf die Erweiterung |

**Abweichung und gewollte Änderung** (`SPEC-677` Nr. 1 f), Nr. 4 und Nr. 7, `SPEC-679` Nr. 2;
[ADR-0173](../../adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)). „Verifikation des Teils“, „Geschuldetes
bleibt“, „Ende des Entzugs“, „Einzelwert entfällt“ und „Geheimes Listenfeld“ liefert slice-839. Vorlage und Antworten:
slice-671; `inSync`: slice-656.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| Keine stille Rückkehr | B, `PRV-CT-98` | Soll `{a, b, c}`, b fehlt im Ziel, neues Soll `{b, c}`: Das Journal zeigt genau `REMOVE_MEMBER` a, der Auftrag ist `VERIFIED`, b fehlt weiter. Danach `{b, c, d}`: genau `ADD_MEMBER` d. Vorlage und Rückkehr nach `RESTORE`: slice-671 (V-1) | Operationen aus Soll gegen Istzustand |
| Ohne Vorlage | B, `PRV-CT-100`, Teilfall „nicht umgesetzt“ | Findet ein Auftrag eine Abweichung, steht sie mit `DRIFT_DETECTED` und `REPORT_ONLY` im Audit, der Auftrag wird `VERIFIED`, und nichts wird zurückgeführt; ohne Namen von Mitgliedern und Feldwerte | Abweichung ohne Audit-Ereignis; ohne Umsetzung zurückgeführt; Name im Audit |
| Ganze Listenfelder | B, `PRV-CT-98`, `PRV-CT-100` | Feld mit `UNION`: Geschrieben werden `{c}`, dann `{c, d}`, nie b; ein zusätzliches x bleibt | Soll geschrieben; Schnittmenge aus Istzustand und Soll geschrieben |
| Fehlende Ressource | B, `PRV-CT-99` | Der Entzug ist `VERIFIED` ohne Schreibaufruf; ein neues Mitglied endet `QUARANTINED` mit `DRIFT_DETECTED`, ohne Anlage. Anlage nach `RESTORE`: slice-671 (V-2) | Anlage trotz fehlender Ressource |

**Manuelle Entscheidung** (`SPEC-677` Nr. 5, `SPEC-674` Nr. 2, `SPEC-119` Nr. 3) über `ProvisioningOrderDecisionPort`:

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| PRV-CT-23 Quarantäne | B, `PRV-CT-23` | Dauerhafter Fehler: `QUARANTINED`. Unberechtigte Entscheidung abgewiesen, berechtigte nur mit allen Schutzgrenzen, beide auditiert; Einzelheiten in WE-1 bis WE-6 | Auftrag bleibt `RETRYABLE`; Entscheidung umgeht eine Schutzgrenze |
| WE-1 Schutzgrund | B, `PRV-CT-209`, Schutzgrund | Entzug zur aktuellen `desiredVersion` in `QUARANTINED`, je eigener Lauf mit `PRIVILEGE_EXCEEDED` und `SCOPE_VIOLATION`. `RESUME` bei fortbestehender Ursache: angenommen, erneut `QUARANTINED`, der Entzug bleibt geschuldet. Ursache behoben: derselbe Auftrag `VERIFIED`, keine neue `desiredVersion`. `FIELD_NOT_MANAGED`: slice-663 | `RESUME` weist bei einem der zwei Gründe mit `PROVISIONING_RESUME_REJECTED` ab |
| WE-2 Überholt | B, `PRV-CT-209`, Überholt | Auftrag 1 in `QUARANTINED`, der jüngere Auftrag 2 trägt den Entzug. `RESUME` zu 1: Die Antwort zeigt `DISCARDED` mit `ORDER_SUPERSEDED`, kein Lesen und kein Schreibaufruf für 1, auditiert; 2 wird `VERIFIED` | Überholter Auftrag abgewiesen; er geht nach `RECONCILING` |
| WE-3 Gleichzeitige Sollversion | B, `PRV-CT-209`, Überholt | Die neue Sollversion entsteht gleichzeitig mit `RESUME`: 1 endet in beiden Reihenfolgen `DISCARDED` | Überholt wird ohne Sperre der Ressource geprüft |
| WE-4 Unberechtigt | B, `PRV-CT-209`, Unberechtigt | Ohne `ORDER_DECISION`: unverändert `QUARANTINED`, auditiert | `ORDER_DECISION` nicht geprüft; Abweisung nicht auditiert |
| WE-5 Identitätsverwaltung eingebunden | B, `PRV-CT-209`, Identitätsverwaltung eingebunden | Gestelltes `PrincipalIdentity`, je bei `RESUME` und `DISCARD`: berechtigter Principal ohne Identität `IDENTITY_CONTEXT_MISSING`, mit Dienstidentität `ACCESS_DENIED`; unverändert `QUARANTINED`, auditiert | Bedingung nach `SPEC-348` Nr. 2 entfällt für andere Fachdomänen |
| WE-6 Gemeinsam | B, Zusatz nach `SPEC-119` Nr. 3 | Abbruch nach dem Zustandswechsel, vor dem Commit: weder neuer Zustand noch Audit-Ereignis, je bei `RESUME` und `DISCARD` | Ereignis in eigener Transaktion |
| WE-7 Nachweis kommt hinzu | B, Zusatz nach `SPEC-678` Nr. 2, „Übergabe der Nachweise“ | Je eigener Lauf stehen eine Anlage und der Entzug eines Mitglieds mangels Nachweis in `QUARANTINED`. `RESUME` ohne neue Initialisierung: erneut `QUARANTINED`. Nach einer Initialisierung mit Nachweis und `RESUME`: `VERIFIED`, ohne neue Freigabe und ohne neue Sollversion. Ab slice-720 steht ein solcher Auftrag in `RETRYABLE` und läuft ohne Entscheidung | Ein seit dem Start hinzugekommener Nachweis gilt sofort; `RESUME` verlangt eine neue Freigabe |
| WE-8 Nach unbekanntem Ausgang bis slice-674 | B, Übergangsfall ohne Kennung | Zum Übergangsfall „Unbekannter Ausgang bis slice-674“ aus slice-839, je eigener Lauf `RESUME` und `DISCARD`: Die Schreibsperre bleibt, und kein Auftrag der Ressource schreibt | Sperre endet durch `decide` |
| Verworfener Entzug bis slice-676 | B, Übergangsfall ohne Kennung | `DISCARD` eines Entzugs: kein `REMOVAL_ABANDONED`, der Inhalt bleibt zu entfernen, die nächste Sollversion entzieht ihn | Entzug gilt als erledigt |

Dass ein Connector seine eigene Grenze in jedem `apply` erneut prüft, ist seine Pflicht: Der Fake-Connector tut es in
WE-1, die Connector-Dokumentation nennt es, und das Review jedes Connectors prüft es.

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Älterer Auftrag der Ressource | keiner · ausstehend · Schreibaufruf läuft · `RECONCILING` nach bekanntem Ausgang · `QUARANTINED`; lesbar · nicht lesbar, Lease läuft · abgelaufen |
| Jüngerer Auftrag | einschränkend · erweiternd · neutral; gleiche · größere `desiredVersion`; entsteht vor · während des Schreibaufrufs |
| Abweichung | keine · Inhalt fehlt · zusätzlich · beides · Ressource fehlt; gefunden durch einen Auftrag |
| Manuelle Entscheidung | `RESUME` · `DISCARD`; Auftrag aktuell · überholt · gleichzeitig überholt; Ursache behoben · besteht fort; berechtigt · nicht · ohne Identität · Dienstidentität |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`), erfüllt: Ein Reviewer hat die Zellen und ihre Aufteilung auf slice-839, 840, 671, 674
und 676 gegen die Spezifikation gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`. Bericht: [Plan-Review
zur Teilung](../../../reviews/2027-01-01-slice-541-839-840-plan-review.md); dessen Befund F-8 steht in §3.

**Start** (`next` → `in-progress`), alle Bedingungen:

- [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md) liegt in `done/`, und mit ihm slice-541.
  Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung.
- Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und keiner ändert den Signaturstand der Ports.
- Erfüllt: Der Nutzer hat den Bau am 2027-01-01 freigegeben; die Freigabe von slice-541 umfasst diesen Teil.

**Bindung nach außen:** in `done/`, bevor
[slice-681](slice-681-stabile-kennung-und-aenderung-ohne-fremde-wirkung.md) beginnt, und vor dem ersten Release
([Roadmap](../in-progress/roadmap.md#nächste-wellen), `wave-008-release`): Bis dahin löst ein Entzug in Quarantäne sich
allein mit der nächsten Sollversion.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Naht liegt zwischen der manuellen Entscheidung und den
  beiden übrigen Themen.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Die Übergangsfälle aus slice-839 sind enger als die Regeln hier. Ein Fall aus slice-839, der sich auf einen davon
  stützt, ändert seinen Ausgang; er wird beim Start gesucht und in „Fall → Ziel“ genannt. — **Ausgang:** bei der
  Closure.
- `BEO-ALL/schluessel-ohne-dimension-des-datenmodells`: Die Suche nach älteren Aufträgen braucht Mandant, Bindung und
  Ressource. — **Ausgang:** bei der Closure.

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
