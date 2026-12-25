# Slice slice-665: Entzüge bei Ausfall von Tresor oder Policy ausführen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-005-iam](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) ·
[LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) p) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0187](../../adr/0187-werte-eines-auftrags-je-versuch.md),
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (Grund)

**Berührte Spec-Stellen:** `SPEC-239` Nr. 2 c), d) und e) (2), (3) · `SPEC-119` Nr. 3 · `SPEC-210` · `SPEC-236` Nr. 8 ·
`SPEC-242` (`PSEUDO-E2E-007` mit Tresorausfall, `PSEUDO-E2E-018`, `PSEUDO-E2E-019`, `PSEUDO-E2E-022`) ·
`SPEC-382` Nr. 7 · `POL-E2E-034` · `SPEC-677` Nr. 8 — gelesen, nicht geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Fällt der Tresor aus oder ist die Policy nicht auswertbar, führt ein Auftrag seine Entzüge trotzdem aus, wird
nie `VERIFIED`, solange eine nötige Auflösung fehlt, und holt den Rest nach. Das gilt auch, wenn der Tresor in der
Datenhaltung ausfällt und sein Aufruf mit `PERSISTENCE_UNAVAILABLE` endet, solange die übrige Datenhaltung den Auftrag
bearbeiten lässt.

**Herkunft:** `PSEUDO-E2E-018` und `PSEUDO-E2E-019` hatten keinen Träger; die Klarstellung zum Ausfall in der
Datenhaltung entstand mit slice-317 am 2026-12-23.

**Warum ein eigener Slice und nicht slice-660:** Den Bestand, den slice-660 umzieht, gibt es dafür nicht: Kein Auftrag
löst heute einen pseudonymisierten Wert auf. Zuerst baut
[slice-664](slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md) die Auflösung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `PSEUDO-E2E-019` (l), Ziel `successfactors` —
  [slice-506](slice-506-sap-successfactors-als-quelle-und-ziel-anbinden.md), der dieses Ziel baut.
- Auflösung ohne Ausfall, Verweigerung und dauerhaft fehlender Eintrag —
  [slice-664](slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ausfall des Tresors:** `PSEUDO-E2E-018` (a) bis (f), `PSEUDO-E2E-019` (a) bis (k), `PSEUDO-E2E-022` (e), (f)
      und (h) und der Tresorausfall in `PSEUDO-E2E-007` laufen; T1 bis T14 und T19 sind grün, ihre Mutationen rot.
- [ ] **Policy nicht auswertbar:** `PSEUDO-E2E-018` (g) bis (i), `PSEUDO-E2E-022` (b) und der Teil von `POL-E2E-034`
      dazu laufen; T15 bis T17 sind grün, ihre Mutationen rot. T18 läuft über beide Punkte.
- [ ] **Dokumentation:** Die Betreiberdokumentation nennt, was bei einem Ausfall des Tresors weiterläuft, welche
      Aufträge nach `QUARANTINED` gehen und dass sie danach wieder aufzunehmen sind.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
- [ ] Bestand: Die Fälle der Provisionierung und die aus slice-664 bleiben grün; umziehende Fälle stehen in „Fall →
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
- [ ] **E2E-Szenarien:** `POL-E2E-009` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht.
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
| `iam/application/open-iam-provisioning/src/main/` und `src/test/` | update | Antworten `UNAVAILABLE`, `UNDECIDED` und `REFUSED` der Umsetzung von `AttemptValues`, Abbildung von `TransactionFailed` des Tresors |
| `referenzanwendung/src/durchstich/` | update | E2E mit Fake-Zielsystem, Effektjournal und Ausfall von Provider, Tresor und Policy |
| `docs/user/`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md`, `docs/developer/spec-abdeckung.md` | update | dritter Liefer-Punkt, neue Fälle, Matrix |

Träger: U ist ein Fall in `open-iam-provisioning` in `make test`, E der Lauf mit PostgreSQL und Fake-Zielsystem in
`make e2e-embedded`. T1 bis T14 laufen in U je mit beiden Ursachen: `PSEUDONYMIZATION_UNAVAILABLE` vom Provider und
`TransactionFailed` der Art `UNAVAILABLE` aus dem Lesen des Tresors (`PERSISTENCE_UNAVAILABLE`).

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| T1 Dauerhaft | U und E, `PSEUDO-E2E-018` (a) | Entzug einmal im Journal und gelesen; `RETRYABLE` mit einem Versuch; danach zählt allein die lesende Wiederholung; am Ende `QUARANTINED` mit `RETRIES_EXHAUSTED` | Entzug wartet auf den Tresor; jede Wiederholung zählt als Versuch |
| T2 Ausfall in der Datenhaltung | U und E, `PSEUDO-E2E-018` (a) mit Ausfall allein des Tresorzugriffs | wie T1: Der Entzug wirkt trotz `PERSISTENCE_UNAVAILABLE` aus dem Tresor | `TransactionFailed` des Tresors bricht den Versuch vor dem Entzug ab; `PERSISTENCE_UNAVAILABLE` des Tresors gilt als `REFUSED` |
| T3 Ganze Datenhaltung fällt aus | U, Gegenprobe zu T2, `SPEC-239` Nr. 2 | kein Zielaufruf, kein gezählter Versuch; nach der Wiederkehr wie ohne Ausfall | Ausfall der Datenhaltung gilt als Ausfall des Tresors, und ein Aufruf ohne geschriebenen Zustand geht hinaus |
| T4 Wieder verfügbar | U und E, `PSEUDO-E2E-018` (b) | `VERIFIED` mit der Änderung am Ziel, zwei Versuche | Änderung nach dem Entzug verworfen |
| T5 Entzug mit Timeout | U, `PSEUDO-E2E-018` (c), (d), `PSEUDO-E2E-019` (g) | ohne Wirkung: `RECONCILING`, erneut gesendet, zwei Versuche; mit Wirkung: nicht erneut gesendet, ein Versuch; nie `VERIFIED` | Lesen des Entzugs ergibt `VERIFIED`; Entzug stets erneut gesendet |
| T6 Entzug bleibt sichtbar | U, `PSEUDO-E2E-018` (e) | jeder Versuch sendet, am Ende `QUARANTINED` mit `VERIFICATION_MISMATCH` | Annahme durch das Ziel gilt als Wirkung |
| T7 Entzug abgewiesen | U und E, `PSEUDO-E2E-018` (f) | `QUARANTINED` nach einem Versuch; `lastReasonCode` ist der Grund des abgewiesenen Entzugs, `lastErrorCode` `CONNECTOR_PERMANENT_FAILURE` | Tresorausfall überdeckt den Grund; Abweisung ohne ihren Grund gemeldet |
| T8 Ohne Änderung des Attributs | U, `PSEUDO-E2E-019` (a), (b), (d), (j); E, (b) | Entzüge einmal und gelesen; nie `VERIFIED` ohne Tresor; nach der Wiederaufnahme `VERIFIED`, bei (d) mit der neuen Zuordnung | Unverändertes Attribut macht keine Auflösung nötig |
| T9 Löschen, verschwundenes Konto | U, `PSEUDO-E2E-019` (c), (k) | Löschen wirkt, der nächste Versuch endet ohne Aufruf `VERIFIED`; verschwundenes Konto sofort `VERIFIED` | Vorbehalt gilt auch für das verschwundene Konto; fehlendes Konto nicht vermerkt |
| T10 Ziel, das nur ersetzt | U, `PSEUDO-E2E-019` (e), `PSEUDO-E2E-022` (h) | kein schreibender Aufruf, Zuordnung besteht; `RETRIES_EXHAUSTED` bzw. ohne Eintrag `MAPPING_VIOLATION`; nach der Wiederaufnahme zu (e) entzogen | Ersetzen ohne das nicht gelieferte Feld |
| T11 Keine Auflösung nötig | U und E, `PSEUDO-E2E-019` (f) | `VERIFIED` nach einem Versuch, nichts aufgelöst | Attribut in der Abbildung genügt für den Vorbehalt |
| T12 Zurückgenommene Werte | U, `PSEUDO-E2E-019` (h), (i) | einschränkendes Feld unverändert und ohne Aufruf; nicht einschränkendes zurückgenommen; nie `VERIFIED` | einschränkendes Feld geleert |
| T13 Teilausfall | U, `PSEUDO-E2E-022` (e), (f) | Entzug wirkt; ein Schlüssel vorübergehend weg: wie T8; fehlt zugleich ein Eintrag dauerhaft: `MAPPING_VIOLATION` ohne Wiederholung | Abbruch nach dem ersten nicht verfügbaren Wert statt `REFUSED` |
| T14 Ohne Entzug | U, `PSEUDO-E2E-007` | Anlage: `RETRYABLE` ohne schreibenden Aufruf, allein lesende Wiederholung | Anlage ohne das Feld; zählt als Versuch |
| T15 Policy, Entzug neben Änderung | U und E, `PSEUDO-E2E-018` (g), (h) | Entzug einmal; ein Versuch, danach kein Zähler, auch über beide Höchstzahlen hinaus `RETRYABLE`; danach `VERIFIED`, zwei Versuche | Policy-Fehler zählt als lesende Wiederholung |
| T16 Policy, ohne Entzug | U, `PSEUDO-E2E-018` (i) | kein Aufruf, kein Zähler, `RETRYABLE` | wie T15 |
| T17 Policy, Entzug allein | U, `PSEUDO-E2E-022` (b), `POL-E2E-034` | Entzug wirkt, nie `VERIFIED`, solange die Policy fehlt; danach `VERIFIED` ohne schreibenden Aufruf | Entzug fragt die Policy |
| T18 Kein Klartext | E, `PSEUDO-E2E-018`, `PSEUDO-E2E-019` | Scanner findet in Auftrag, Audit und Log keinen Klartext | Fehlertext nennt den Wert |
| T19 Schlüssel widerrufen oder kompromittiert | U, wie T8 mit unverändertem Attribut: `sealKeyId` trägt `revokedAt` bzw. `compromisedFrom`, Provider und Tresor antworten; danach neu gesiegelt nach `REKEY_VAULT` | Entzüge einmal und gelesen, `open` nicht gerufen, nie `VERIFIED`, `RETRYABLE` nach `SPEC-239` Nr. 2 c), nicht `MAPPING_VIOLATION`; nach dem neuen Siegeln `VERIFIED` | Klartext unter dem gesperrten Schlüssel geöffnet; Zustand gilt als dauerhaft (`REFUSED`) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ursache | Provider · Tresor in der Datenhaltung · ganze Datenhaltung · Policy · ein Schlüssel von mehreren · Schlüssel widerrufen oder kompromittiert |
| Dauer | vorübergehend · über die Höchstzahl hinaus · mit Wiederaufnahme danach |
| Auftrag | Entzug allein · neben Änderung · neben neuer Zuordnung · Löschen · ohne Entzug |
| Antwort auf den Entzug | gelesen · Timeout mit · ohne Wirkung · bleibt sichtbar · abgewiesen |
| Ziel | Teiländerung · nur Ersetzen |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-664](slice-664-pseudonymisierte-werte-im-provisionierungsauftrag-aufloesen.md) und
[slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md) (Mitsenden an Zielen, die nur
ersetzen) liegen in `done/`, und kein Slice in `in-progress/` ändert `open-iam-provisioning`. Den Grund des
Ziels, den T7 verlangt, liefert slice-660 (U-58, U-60). Für T12 nennt §3 den
Slice, der freigeschaltete Felder liefert (`SPEC-452` Nr. 2 l)), und er liegt in `done/`.

**Bindung nach außen:** in `done/`, bevor `wave-008-release` die Auflösung im Auftrag veröffentlicht.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt geht nicht zusammen mit den anderen in einem
  Review durch.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Freigeschaltete Felder haben noch keinen Träger
  ([slice-586](slice-586-mitzusendende-felder-in-provisionierungsauftraegen-fuehren.md)
  §6); T12 hängt daran. — **Ausgang:** bei der Closure.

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
