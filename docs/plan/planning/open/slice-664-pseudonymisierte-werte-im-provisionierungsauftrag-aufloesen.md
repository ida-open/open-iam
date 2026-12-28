# Slice slice-664: Pseudonymisierte Werte im Provisionierungsauftrag auflösen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0187](../../adr/0187-werte-eines-auftrags-je-versuch.md)

**Berührte Spec-Stellen:** `SPEC-239` Nr. 1 und Nr. 2 Einleitung, a), b), e) (1) · `SPEC-242` (`PSEUDO-E2E-007`,
`PSEUDO-E2E-022`) · `SPEC-057` (`SEC-24` (e)) · `POL-E2E-034` · `SPEC-137` Nr. 11 · `SPEC-382` Nr. 5 g) · `SPEC-674`
Nr. 2, Nr. 3 f) und Nr. 4 · `SPEC-677` Nr. 8 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein Auftrag schreibt den Klartext eines rückführbar pseudonymisierten Attributs in ein Zielsystem, wenn die
Abbildung das Attribut nennt und die Policy es erlaubt. Der Klartext bleibt im Speicher des Versuchs. Ist die Auflösung
verweigert oder dauerhaft nicht möglich, wirken allein die Entzüge.

**Herkunft:** Beim Zuteilen von `PSEUDO-E2E-018` und `PSEUDO-E2E-019` am 2026-12-23 gefunden: `open-iam-provisioning`
löst keine pseudonymisierten Werte auf, und kein Slice trug das.
[slice-279](../in-progress/slice-279-produktive-rueckfuehrung-anbinden.md)
  baut die Rückführung für einen anfordernden Principal,
nicht die im Auftrag.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ablauf je Versuch in der Bibliothek —
  [slice-669](slice-669-werte-eines-auftrags-je-versuch-in-der-bibliothek.md); hier setzt `iam` den Vertrag um.
- Ausfall des Tresors oder nicht auswertbare Policy —
  [slice-665](slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md), der auf der Auflösung hier aufbaut.
- Anforderung, Freigabe und Ausführung einer Rückführung durch einen Principal —
  [slice-279](../in-progress/slice-279-produktive-rueckfuehrung-anbinden.md).
- Schreiben pseudonymisierter Werte im Objekt — slice-317.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Auflösung je Versuch:** `PSEUDO-E2E-007` ohne Ausfall des Tresors läuft; P1 bis P5 und P10 bis P12 sind grün,
      ihre Mutationen rot.
- [ ] **Verweigert oder nicht möglich:** `PSEUDO-E2E-022` (a), (c), (d), (g) und (i), `SEC-24` (e) und der Teil von
      `POL-E2E-034` ohne `pseudonym.reidentify.target` laufen; P6 bis P9 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Anwenderdokumentation nennt, wann ein Ziel Klartext erhält und welches Recht der Worker
      dafür braucht.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
- [ ] Bestand: Die Fälle der Provisionierung und die aus slice-660 bleiben grün; umziehende Fälle stehen in „Fall →
      Ziel“ (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] Signaturstand der Ports nachgezogen
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt jede neue
      Operation.
- [ ] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt vor dem Review einmal zusätzlich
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

Die Pfade stehen nach [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md); vor
`next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `iam/application/open-iam-provisioning/src/main/` und `src/test/` | update | Umsetzung von `AttemptValues`: Auflösung je Versuch, Frage nach `pseudonym.reidentify.target`, Audit, Aufteilung in Entzüge und übrigen Sollzustand |
| `IamTargetConnector` in `open-iam-provisioning` nach slice-660 | update | Der Adapter vergleicht Klartext unter der `attemptId` und nennt der Bibliothek allein Formen (`SPEC-674` Nr. 4) |
| Zielkonfiguration aus slice-507 | update | Abweisung einer Vorlage mit pseudonymisiertem Kennungs- oder Abgleichsfeld |
| `referenzanwendung/src/main/`, `referenzanwendung/src/durchstich/` | update | Tresor und Schlüssel am Worker; E2E mit Fake-Zielsystem und Effektjournal |
| `docs/user/ziele-und-quellen.md`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md` | update | dritter Liefer-Punkt, neue Fälle, Matrix |

Träger: U ist ein Fall in `open-iam-provisioning` in `make test`, E der Lauf mit PostgreSQL und Fake-Zielsystem in
`make e2e-embedded`.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| P1 Attribut genannt | E, `PSEUDO-E2E-007` | Klartext steht im Journal genau in den Zielaufrufen des Auftrags, nicht in Auftrag, Nachweis, Audit, Log | Klartext in der Zielvorgabe gespeichert |
| P2 Audit | U und E, `PSEUDO-E2E-007` | je Versuch ein `REIDENTIFICATION` mit `TARGET_APPLY` und `provisioning-worker` | kein Ereignis bei allein verglichenem Wert |
| P3 Nicht genannt, `DETERMINISTIC` | E, `PSEUDO-E2E-007`, `SEC-24` (e) | Anlage: `QUARANTINED` mit `MAPPING_VIOLATION` ohne Zielaufruf; mit Entzug: Entzug gelesen, danach kein schreibender Aufruf | Anlage ohne das Feld geschrieben; Entzug unterbleibt |
| P4 Vorlage | U, `PSEUDO-E2E-007` | Abgleichsmerkmal, `namingAttribute`, Schlüsselspalte oder kennungsbildendes Feld aus pseudonymisiertem Attribut: `CONNECTOR_CONFIGURATION_INVALID`, nichts geändert | je Feld: angenommen |
| P5 Wirksame Abbildung nach neuem Release | U, `PSEUDO-E2E-007` | Anlage `MAPPING_VIOLATION` ohne Zielaufruf; Entzug allein und neben einer Änderung wirkt | Klartext wird Kennung; Entzug abgewiesen |
| P6 Policy verweigert | E, `PSEUDO-E2E-007`, `PSEUDO-E2E-022` (a), `POL-E2E-034` | Entzug einmal, gelesen; `QUARANTINED` mit `MAPPING_VIOLATION`, ein Versuch, keine Wiederholung | Entzug fragt die Policy; danach `VERIFIED` |
| P7 Eintrag fehlt | U und E, `PSEUDO-E2E-022` (d), (i) | wie P6; Wiederaufnahme ohne Eintrag endet ebenso, mit Eintrag `VERIFIED` ohne schreibenden Aufruf | Fehlender Eintrag gilt als vorübergehend |
| P8 Gegenprobe | E, `PSEUDO-E2E-022` (c) | `VERIFIED` nach einem Versuch | Entzug wartet auf einen zweiten Versuch |
| P9 Keine Auflösung nötig | U, `PSEUDO-E2E-022` (g) | Sperre mit `DETERMINISTIC` und nicht genanntem Attribut bei verweigerter Policy: `VERIFIED`, ein Versuch, keine Auflösung | jedes `TOKENIZED`-Attribut des Objekts gilt als nötig |
| P10 Vergleich im Adapter | U, `IamTargetConnector` | Gleicher Wert im Ziel: die Form des Auftrags; abweichender Wert: als abweichend genannt, nie weggelassen; nicht geliefertes Feld: genannt | Form trotz abweichendem Wert gemeldet; abweichender Wert weggelassen; nicht geliefertes Feld weggelassen |
| P11 Nach dem Schreiben | U, `IamTargetConnector` | Wert in einem Feld aus `carriedFields` zurückgenommen, gesendet, danach `VERIFIED` | Nach `APPLIED` weiter der alte Wert genannt |
| P12 Grund eines abgewiesenen Entzugs | U, `IamTargetConnector` | Ein Wert bleibt mangels Nachfolger, ein Entzug wird abgewiesen: gemeldet ist der Grund des Entzugs | Grund des behaltenen Werts gemeldet |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Attribut | `TOKENIZED` genannt · nicht genannt · `DETERMINISTIC` · ohne Pseudonym |
| Auftrag | Anlage · Entzug allein · Entzug neben Änderung · Änderung allein |
| Auflösung | gelingt · Policy verweigert · Eintrag fehlt · Schlüssel vernichtet |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) ist eröffnet.
[slice-669](slice-669-werte-eines-auftrags-je-versuch-in-der-bibliothek.md),
[slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md),
[slice-279](../in-progress/slice-279-produktive-rueckfuehrung-anbinden.md),
[slice-507](slice-507-rollenkatalog-und-abbildung-der-ziele-mit-freigabe-bauen.md) und
[slice-247](slice-247-connector-mapping-und-sichtbarkeitsfenster.md) liegen in `done/`, und kein Slice in
`in-progress/` ändert `open-iam-provisioning`.

**Bindung nach außen:** in `done/`, bevor
[slice-665](slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md) beginnt.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt geht nicht zusammen mit den anderen in einem
  Review durch.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Bis [slice-665](slice-665-entzuege-bei-ausfall-von-tresor-oder-policy-ausfuehren.md) in `done/` liegt, ist das
  Verhalten bei einem Ausfall nicht vollständig belegt. Bis dahin gibt es kein Release mit Auflösung im Auftrag. —
  **Ausgang:** bei der Closure.
- Der Teil von `POL-E2E-034` mit freigeschaltetem Feld braucht den Träger aus
  [slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md) §6. — **Ausgang:** bei der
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
