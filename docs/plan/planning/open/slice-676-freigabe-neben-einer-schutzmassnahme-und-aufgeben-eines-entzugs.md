# Slice slice-676: Freigabe neben einer Schutzmaßnahme und Aufgeben eines Entzugs

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), c), e), f),
h) · [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) („Boundary (Löschumfang,
Ressource einer Fachdomäne)“) · [ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md),
[ADR-0191](../../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (neues Objekt nach dem Löschen)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 2 b) und c) · `SPEC-677` Nr. 5 und Nr. 7 a) · `SPEC-679` Nr. 2 bis Nr. 4 ·
`SPEC-681` · `SPEC-682` (`PRV-CT-158` ohne die Teilfälle späterer Slices, Teilfälle aus
`PRV-CT-102`, `PRV-CT-156`, `PRV-CT-161` und `PRV-CT-209`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Lebt an einer Ressource nur noch eine Schutzmaßnahme, behandelt die Bibliothek sie wie eine verwaiste, ohne
die Maßnahme aufzugeben. Einen Entzug, den kein Bedarf mehr braucht und den das Ziel ablehnt, kann ein Berechtigter
ausdrücklich aufgeben.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Er trägt die Teile von
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md) und
[ADR-0191](../../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md), die Löschfreigabe und Löschumfang voraussetzen;
[slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) hat dafür keinen Raum. Der Operator
hat Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Schutzmaßnahme und allein lebende Maßnahme ohne Löschfreigabe —
  [slice-675](slice-675-schutzmassnahme-und-deaktivierender-bedarf.md).
- `inSync`, `openOnly` und `orphaned` —
  [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md). Bis dahin gibt es keine
  Lesesicht; die Fälle lesen Journal und Audit.
- Aufgegebener Entzug nach einem Wechsel des Zugangs —
  [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md). Bis dahin gibt es keinen Wechsel (G-1).
- `retireBinding`, „offen“ und der Entzug nach einem Leeren —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `iam` — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md): Dort gibt `DISCARD` nach
  `SPEC-677` Nr. 5 nichts auf.
- Neue Typen: Beide Entscheidungen brauchen keine weitere Signatur.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Behandlung neben einer Schutzmaßnahme:** Löschfreigabe, `KEEP` und gelöschtes Quellobjekt bei allein lebender
      Maßnahme; A-1 bis A-8 sind grün, ihre Mutationen rot.
- [ ] **Aufgeben:** Wirkung von `DISCARD`, Kennzeichen an der Ressource, Meldung und Audit; A-9 bis A-21 sind
      grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, wann `DISCARD` einen Entzug aufgibt, was danach im Ziel
      stehen kann und dass der Entzug einer lebenden Schutzmaßnahme geschuldet bleibt.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671 und 666 bleiben grün, auch
      G-1 bis G-4. Den Übergangsfall „Allein lebende Schutzmaßnahme bis slice-676“ aus slice-666 ersetzen A-1, A-2 und
      A-5, „Verworfener Entzug bis slice-676“ aus slice-839 ersetzt A-9; „Fall → Ziel“ nennt beide
      (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Der Signaturstand der Ports ist unverändert (`make port-signaturen-check`).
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | Behandlung bei allein lebender Maßnahme, Aufgeben unter der Sperre der Ressource, Kennzeichen eines aufgegebenen Entzugs |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-158`, Teilfälle aus `PRV-CT-102` und `PRV-CT-156` nach den Zellen unten, Teilfälle aus `PRV-CT-161` und `PRV-CT-209` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. e ist ein Bedarf
ohne `protective`, m eine Schutzmaßnahme, a ein Mitglied, das allein e verlangte.

**Behandlung neben einer Schutzmaßnahme** (`SPEC-675` Nr. 2 b) und c), `SPEC-679` Nr. 4;
[ADR-0190](../../adr/0190-form-eines-entziehenden-bedarfs.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| A-1 Freigabe neben m | B, `PRV-CT-156` | m mit `absentMembers = {x}` lebt allein, `REMOVE`: mit Freigabe `{m}` ein `DELETE`; ebenso mit einer Freigabe `{e}` aus der Zeit vor m. Leeres `demands`: `OBJECT_VERSION_CONFLICT` | Die spätere Maßnahme macht die Freigabe `{e}` unwirksam; `demands` lässt m aus |
| A-2 Behalten neben m | B, `PRV-CT-156` | `KEEP` mit `{m}`: kein `DELETE`. m erst nach `KEEP` erfasst, Ist `{a, x}`: allein x entfernt, a bleibt. `retireBinding`: slice-659 | `KEEP` mit lebendem m wirkt nicht; die Maßnahme entfernt auch a |
| A-3 m mit `DISABLED` | B, `PRV-CT-156` | `REMOVE`: nach dem `DISABLE` ohne Freigabe folgt das `DELETE` erst mit ihr | `DELETE` ohne Freigabe |
| A-4 m mit `ABSENT` | B, `PRV-CT-156` | `onLastDemand = DISABLE`, Freigabe `{m}`: ein `DELETE` | Freigabe folgt allein `onLastDemand` |
| A-5 Quellobjekt gelöscht | B, `PRV-CT-156` | m lebt, das Quellobjekt von e wird gelöscht: dieselbe Behandlung je `onLastDemand`; der Entzug von m läuft weiter; nach dem Ende von m entfällt die Ressource | Ressource entfällt trotz lebender Maßnahme; sie bleibt nach deren Ende |
| A-6 Beleg erst danach | B, `PRV-CT-156` | Beim Löschen fehlt der Beleg: nicht verwaist; mit dem Beleg dieselbe Behandlung wie in A-5 | Der später entstandene Beleg führt nach dem Löschen nicht zur Behandlung |
| A-7 Behaltene Quellobjekte | B, `PRV-CT-156` | Je eigener Lauf: (1) e entfällt vor dem Löschen seines Quellobjekts, m lebt; (2) danach entfällt auch m, dessen Quellobjekt beim Löschen noch besteht; (3) wie (1), e wechselt vorher auf `protective` und entfällt danach. Mit dem Löschen stehen bestätigte Inhalte von e nirgends mehr; in (1) und (3) läuft der Entzug von m weiter, und nach dem Ende von m entfällt die Ressource. (4) m mit `ABSENT` lebt allein, Quellobjekt von e gelöscht, danach entfällt m, `RETAIN`: Sobald nichts mehr aussteht, entfällt die Ressource, obwohl das Quellobjekt von m besteht | Die Ressource behält das Quellobjekt nicht, solange allein m lebt; sie behält das von m statt das von e; sie bleibt, wenn m erst nach dem Löschen endet; der Wechsel auf `protective` zählt nicht als Entfall |
| A-8 Verwerfen nach dem Löschen | B, `PRV-CT-156`, `PRV-CT-158` | Quellobjekt von e gelöscht, m eines anderen gegen x lebt, `RETAIN`; ein Auftrag entzieht a und x und wird abgewiesen, `DISCARD`: kein Aufruf, a ist aufgegeben, x bleibt zu entfernen. Die nächste Bestandsaufnahme zeigt x: ein neuer Auftrag entzieht allein x, `VERIFIED` | `DISCARD` gibt auch den Entzug der lebenden Schutzmaßnahme auf |

**Aufgeben** (`SPEC-677` Nr. 5 und Nr. 7 a), `SPEC-679` Nr. 2;
[ADR-0191](../../adr/0191-entzug-ohne-lebenden-bedarf-aufgeben.md)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| A-9 Aufgeben | B, `PRV-CT-158` | `RETAIN`, e entfallen, Entzug von a in `QUARANTINED`, je weil das Ziel ihn abweist und weil die Ressource nicht eindeutig lesbar ist. `DISCARD` durch einen Berechtigten: kein Schreibaufruf, genau ein Audit-Ereignis mit Person, `resourceId`, `REMOVAL_ABANDONED` und ohne Namen; der Name a steht nirgends mehr | `DISCARD` gibt erst nach dem Löschen des Quellobjekts auf; Ereignis ohne `REMOVAL_ABANDONED`; Name bleibt gespeichert |
| A-10 Ohne Berechtigung | B, `PRV-CT-158` | `DISCARD`: abgewiesen, auditiert, der Entzug bleibt geschuldet | Berechtigung nicht geprüft |
| A-11 Vorab verworfen | B, `PRV-CT-102`, `PRV-CT-158` | `DISCARD`, während e lebt: ohne `REMOVAL_ABANDONED`, der Entzug bleibt geschuldet; nach dem Entfall von e trägt ihn ein neuer Auftrag, und dessen `DISCARD` gibt ihn auf. `retireBinding`: slice-659 | `DISCARD` gibt auch bei lebendem Bedarf auf; Ereignis mit `REMOVAL_ABANDONED` bei lebendem Bedarf |
| A-12 Neben einer Schutzmaßnahme | B, `PRV-CT-158` | m gegen x lebt, der Auftrag trägt a und x: a aufgegeben, x geschuldet, genau eine Meldung `PROTECTIVE_MEASURE_BLOCKED`; eine Bestandsaufnahme zeigt x: ein neuer Entzug von x. Dasselbe, wenn das Quellobjekt von e gelöscht ist. m mit `ABSENT`: nichts aufgegeben | Entzug der lebenden Schutzmaßnahme mit aufgegeben; sie verhindert, dass a aufgegeben wird; Verwerfen ohne Meldung |
| A-13 Wieder sichtbar | B, `PRV-CT-158` | Eine Bestandsaufnahme zeigt a: `DriftHandler` gefragt, ohne Antwort kein Aufruf | Aufgegebener Inhalt wird ohne Vorlage entfernt |
| A-14 Neuer Bedarf | B, `PRV-CT-158` | Neuer Bedarf mit b, a steht im Ziel: a entfernt, b hinzugefügt, `DriftHandler` dazu nicht gefragt | Neuer Bedarf lässt a als Abweichung stehen |
| A-15 Gleichzeitig | B, `PRV-CT-158` | `DISCARD` und neuer Bedarf mit b in beiden Reihenfolgen: dasselbe Ergebnis wie A-14 | Bedarf wird ohne Sperre der Ressource geprüft |
| A-16 Ungeklärter Aufruf | B, `PRV-CT-158` | `ADD_MEMBER` a ohne geklärten Ausgang, `DISCARD`: Die Schreibsperre bleibt bis zur Klärung. `retireBinding`: slice-659 | `DISCARD` hebt die Schreibsperre auf |
| A-17 Behandlung bleibt | B, `PRV-CT-158` | `REMOVE` ohne Freigabe: Nach `DISCARD` des Entzugs von a steht das Löschen aus; eine Freigabe löscht | `DISCARD` beendet auch die Behandlung nach `REMOVE` |
| A-18 Ende des Kennzeichens | B, `PRV-CT-158` | a aufgegeben, ein zählendes Lesen ohne Abweichung, c von Hand eingefügt, neuer Bedarf mit b: c bleibt und wird dem `DriftHandler` vorgelegt. `inSync`: slice-656; anderer Zugang: slice-657 | Kennzeichen endet allein mit einem neuen Bedarf |
| A-19 Fremdes nach dem Löschen | B, `PRV-CT-161` | Wie L-24 aus slice-666, `QUARANTINED` mit `OWNERSHIP_MISSING`: Danach entfällt ein Bedarf mit `ABSENT`, `DISCARD`: kein offener Auftrag, keine Löschfreigabe, das Objekt steht. Mit neuem Bedarf `PRESENT`, Vorschau und Freigabe gelingt `adopt` | `DISCARD` lässt die Löschfreigabe bestehen; `adopt` verlangt vorher `releaseOwnership` |
| A-20 `RESUME` gibt nichts auf | B, `PRV-CT-209`, Überholt | Kein Bedarf ohne `protective` lebt. Der überholte Auftrag 1 trägt den Entzug wie der jüngere Auftrag 2, `RESUME` zu 1: `DISCARDED` mit `ORDER_SUPERSEDED`, kein `REMOVAL_ABANDONED`, der Entzug bleibt geschuldet, 2 wird `VERIFIED` | Ende des überholten Auftrags gibt den Entzug auf |
| A-21 Aufgegeben vor der Rückkehr | B, Zusatz nach `SPEC-677` Nr. 9 a) und Nr. 5 | Wie OA-2 aus slice-734, a ist vor der Rückkehr durch `DISCARD` aufgegeben: Der Aufruf steht in `calls`, kein Auftrag zu a entsteht | Aufgegebenes wird mit der Rückkehr wieder entzogen; offener Aufruf fehlt |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Lebende Bedarfe bei der Entscheidung | einer ohne `protective` · allein Schutzmaßnahme · keiner |
| Form von m | Mitglied · `DISABLED` · `ABSENT`; erfasst vor · nach dem Entfall von e |
| Löschfreigabe | keine · `{e}` von davor · `{m}` · leer · `KEEP` |
| Quellobjekt von e | besteht · gelöscht mit · ohne Beleg · gelöscht nach dem Entfall von e |
| Verworfener Auftrag | trägt a · a und x · allein x; abgewiesen · nicht eindeutig lesbar · Ausgang unbekannt; beendet durch `DISCARD` · durch `RESUME` als überholt |
| Nach dem Aufgeben | Lesen zeigt a · zeigt keine Abweichung · neuer Bedarf davor · danach · gleichzeitig |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat A-1 bis A-21 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`. A-21 ist noch ungeprüft.

**Start** (`next` → `in-progress`): [slice-666](slice-666-loeschfreigabe-und-loeschumfang-der-bibliothek.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3
`blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-677](slice-677-nicht-gefuehrte-objekte-nennen-und-entfernen.md) beginnt; kein Release der Bibliothek vor
[slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die beiden Gegenstände gehen nicht in einem Review durch;
  die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Nach dem Aufgeben kann ein Zugang im Ziel bestehen bleiben, den kein Bedarf mehr trägt. Sichtbar ist er erst durch die
  Lesesicht aus slice-656 und bis dahin allein im Audit. — **Ausgang:** bei der Closure.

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
