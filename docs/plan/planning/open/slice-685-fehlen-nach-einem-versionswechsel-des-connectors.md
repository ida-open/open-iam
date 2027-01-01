# Slice slice-685: Fehlen nach einem Versionswechsel des Connectors

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c), e), f), i),
j) · [LH-FA-63](../../../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), c) ·
[ADR-0196](../../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) (Teil A)

**Berührte Spec-Stellen:** `SPEC-675` Nr. 3 b), c), Nr. 5 b) und Nr. 7 c) · `SPEC-677` Nr. 4 · `SPEC-679` Nr. 3 ·
`SPEC-682` (`PRV-CT-168` und `PRV-CT-169` ohne `iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Findet eine neue Version des Connectors ein Objekt nicht, gilt sein Entzug nicht als erledigt, und es entsteht
kein zweites. Das Fehlen zählt erst, wenn die neue Version das Objekt einmal gezeigt hat.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0196](../../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) angelegt. Er setzt neben der
erneuten Vorlage aus slice-541 die neue Fassung aus slice-663 voraus, der dafür keinen Raum hat. Der Operator hat
Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Fehlen nach anderem `configurationDigest` — [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md); nach
  anderem Zugang — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md), der dieselbe Regel auf den Zugang
  erweitert.
- Nicht gezeigter Inhalt nach einer Ablösung mit anderer Version —
  [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- `iam`, dessen Verhalten bleibt — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-68).
- Ausweg, wenn das Objekt wirklich fehlt — [slice-686](slice-686-abwesenheit-einer-ressource-bestaetigen.md). Bis dahin
  bleibt der Entzug offen und gemeldet.
- Neue Ressource nach abweichendem Aufbau (Teil B, `PRV-CT-170`) —
  [slice-673](slice-673-klassifikation-und-vollstaendigkeitsbeleg-der-bibliothek.md).
- Ältere Version nach einem Restore, die auch die Sicherung nennt: nicht erkennbar
  ([ADR-0196](../../adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md)); die Dokumentation nennt die
  Pflicht des Betreibers.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ganze Ressource:** `ABSENT` nach einer Freigabe mit anderer Version; VW-1 bis VW-8 sind grün, ihre Mutationen
      rot.
- [ ] **Mitglied und Feldwert:** Entzug eines nicht gezeigten Inhalts; VW-9 bis VW-13 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation empfiehlt einen Bestandslauf unmittelbar nach der Freigabe; die
      Betreiberanleitung nennt, dass nach einem Restore keine ältere Version eingebunden wird.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677, 682, 691,
      695, 667, 663, 683 und 684 bleiben grün, auch `PRV-CT-28`, `PRV-CT-31` und `PRV-CT-39`, G-1 bis G-3 und G-4 mit
      der Ausnahme aus slice-667. Den Übergangsfall „Versionswechsel bis slice-685“ aus slice-839 ersetzt VW-2; „Fall →
      Ziel“ nennt ihn (`make umzugsbilanz`).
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | Mehrdeutigkeit bei der Freigabe; `connectorVersion` am letzten bestätigten Stand, an jedem seither gesendeten Aufruf und am Kennzeichen eines aufgegebenen Entzugs |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-168` und `PRV-CT-169` ohne `iam` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) -->, Betreiberanleitung der Release-Dokumentation | update | dritter Liefer-Punkt |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`. A und B sind
zwei Versionen derselben `connectorId` mit gleichem Prüfwert; B zeigt steuerbar Objekte, Mitglieder und Feldwerte von A
nicht.

**Ganze Ressource** (`SPEC-675` Nr. 5 b)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| VW-1 Freigabe ohne Nachweis | B, `PRV-CT-168` | Ohne `PTC-CT-08` gelingt die Freigabe von B, als erneute Vorlage der gesperrten Bindung und als neue Fassung | Freigabe verlangt `PTC-CT-08` für die Version |
| VW-2 Nicht gezeigt, Entzug | B, `PRV-CT-168` | Je auf beiden Wegen der Freigabe Entzug, `DELETE` mit Löschfreigabe und Schutzmaßnahme `ABSENT`: nicht `VERIFIED`, `WRITE_LOCKED`, gemeldet, die Schutzmaßnahme auch `PROTECTIVE_MEASURE_BLOCKED`. Vor der Freigabe war das Objekt zuletzt vorgefunden | Versionswechsel macht `ABSENT` nicht mehrdeutig; allein bei erneuter Vorlage, nicht bei neuer Fassung; Vorfinden vor der Freigabe zählt |
| VW-3 Nicht gezeigt, Anwesenheit | B, `PRV-CT-168` | Auch nach `RESTORE` keine Anlage | `RESTORE` legt trotz Mehrdeutigkeit an |
| VW-4 Lauf und zweites Lesen | B, `PRV-CT-168` | Ein vollständiger Bestandslauf ohne das Objekt und ein zweites `ABSENT` ändern nichts | Bestandslauf ohne das Objekt beendet die Mehrdeutigkeit; das zweite `ABSENT` zählt |
| VW-5 Gezeigt | B, `PRV-CT-168` | Der Entzug läuft im ersten Auftrag nach der Freigabe; ein späteres `ABSENT` zählt | Mehrdeutigkeit überdauert das Vorfinden |
| VW-6 Ausnahmen | B, `PRV-CT-168` | Nie angelegt und vor dem Wechsel verifiziert gelöscht: Die Anlage läuft | Auch nie angelegte Ressourcen werden mehrdeutig |
| VW-7 Rückwechsel | B, `PRV-CT-168` | Unter B angelegt, danach A, das es nicht zeigt: wie VW-2 und VW-3 | Rückwechsel zählt nicht als Wechsel |
| VW-8 Restore | B, `PRV-CT-168` | Restore mit Angabe auf den Stand mit A, eingebunden B: Nach der Freigabe von B wie VW-2 und VW-3 | Nach einem Restore gilt B als schon freigegeben |

**Mitglied und Feldwert** (`SPEC-677` Nr. 4 und Nr. 7 a)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| VW-9 Nicht gezeigter Inhalt | B, `PRV-CT-169` | B zeigt die Ressource, aber weder ein unter A bestätigtes Mitglied noch einen Feldwert; beide sind zu entziehen: genau je ein Entzug gesendet, `VERIFIED` erst nach `APPLIED` und Lesen | Entzug eines nicht gezeigten Inhalts gilt ohne Aufruf als erfüllt |
| VW-10 Abgewiesen | B, `PRV-CT-169` | `REJECTED`: `QUARANTINED` und gemeldet | `REJECTED` gilt als erfüllt, weil das Lesen den Inhalt nicht zeigt |
| VW-11 Nie gelesene Wirkung | B, `PRV-CT-169` | A hat das Mitglied hinzugefügt (`APPLIED`) und endete vor dem Lesen danach: wie VW-9 | Allein der letzte bestätigte Stand zählt, nicht ein seither gesendeter Aufruf |
| VW-12 Unter B bestätigt | B, `PRV-CT-169` | Nach einem Stand, den B bestätigt hat, genügt für den nächsten Entzug das Lesen | Die Regel gilt auch nach einem unter B bestätigten Stand |
| VW-13 Aufgegebener Entzug | B, `PRV-CT-169` | Unter A aufgegeben: Ein Lesen unter B, das den Inhalt nicht zeigt, beendet das Kennzeichen nicht; ein neuer Bedarf entfernt ihn, sobald B ihn zeigt | Ein Lesen unter B beendet das Kennzeichen |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Version | unverändert · A nach B · A nach B nach A; Freigabe als erneute Vorlage · als neue Fassung · nach einem Restore |
| Lesen unter der neuen Version | Objekt gezeigt · nicht gezeigt; Inhalt gezeigt · nicht gezeigt |
| Vorgeschichte der Ressource | nie angelegt · angelegt und gelesen · allein `APPLIED` · verifiziert gelöscht |
| Verlangt | Anwesenheit · Entzug eines Inhalts · `DELETE` mit Löschfreigabe · Schutzmaßnahme |
| Kennzeichen eines aufgegebenen Entzugs | keines · aus der früheren Version |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat VW-1 bis VW-13 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor
[slice-688](slice-688-warten-auf-ein-belegtes-ziel.md) beginnt; kein Release der Bibliothek vor
slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ganze Ressource und Inhalt gehen nicht in einem Review
  durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis slice-686 hat ein wirklich gelöschtes Objekt nach einem Versionswechsel keinen Ausweg. Die Folge ist auf Tests
  begrenzt (G-1, ab slice-657 G-5). — **Ausgang:** bei der Closure.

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
