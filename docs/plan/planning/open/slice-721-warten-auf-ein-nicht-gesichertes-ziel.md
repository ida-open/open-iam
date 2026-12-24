# Slice slice-721: Warten auf ein nicht gesichertes Ziel

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), e), f),
Boundary (Transportabsicherung) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz)
Negative (SSH) · [ADR-0216](../../adr/0216-tls-je-zielbindung-durch-die-bibliothek.md) (Folge einer gescheiterten
Prüfung, dort nicht entschieden)

**Berührte Spec-Stellen:** `SPEC-677` Nr. 9 b) und f) · `SPEC-678` Nr. 1 (Ausnahme von der Situationssperre) ·
`SPEC-674` Nr. 3 und `SPEC-675` Nr. 5 (`waitingSince`) · `SPEC-676` Nr. 3 · `SPEC-679` Nr. 2 · `SPEC-681` ·
`SPEC-1004` · `SPEC-682` (`PRV-CT-206` ohne „Stilllegung“ und `iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ist ein Ziel nicht sicher erreichbar, etwa mit abgelaufenem Zertifikat, wartet der Auftrag, wird sofort
gemeldet und läuft nach der Reparatur ohne Entscheidung einer Person weiter. Das gilt für Entzug, Erweiterung und
Schutzmaßnahme.

**Herkunft:** am 2026-12-24 mit dem Lastenheft 0.131.0 angelegt. Er baut auf dem Warten aus
[slice-688](slice-688-warten-auf-ein-belegtes-ziel.md) auf; dort hätte er mit zwanzig Zellen keinen Raum. Er ist kein
Teil des bisherigen [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md). Der Operator
hat den Bau nicht freigegeben.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Wartezeit, Zähler, Meldung und Metrik des Wartens — geliefert mit
  [slice-688](slice-688-warten-auf-ein-belegtes-ziel.md).
- Stilllegung mit Rest trotz wartendem Entzug (TW-6) — [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md);
  erst dort gibt es sie.
- `iam` bleibt beim dauerhaften Fehler — [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
  (U-72); gemeinsame Wiederaufnahme dort:
  [slice-722](../in-progress/slice-722-gemeinsame-wiederaufnahme-nach-gescheiterter-transportabsicherung.md).
- Prüfung der Gegenstelle selbst — [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md); hier genügt
  ein Fake-Connector, der sie scheitern lässt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Warten:** TW-1 bis TW-5 und TW-7 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Betriebsdokumentation nennt Meldung, Metrik, Alarm und Eingriff und dass der Auftrag
      von selbst weiterläuft.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-688 bleiben grün, ebenso alle früheren Teile. Den Übergangsfall „Nicht
      gesichertes Ziel bis slice-721“ aus slice-678 ersetzen TW-1 und TW-3; „Fall → Ziel“ nennt ihn
      (`make umzugsbilanz`).
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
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

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/` <!-- d-check:ignore (geplante Datei) --> | update | Folge von `TRANSPORT_NOT_SECURED` vor dem ersten `PROCEED`, Meldung `TARGET_NOT_SECURED`, keine Situation und keine Sperre |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-206` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | zweiter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Zeilen der geänderten Läufe; Matrix neu erzeugt |

Träger ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, Fall `PRV-CT-206`;
steuerbare Uhr, Jitter fest; je ein Entzug, eine Erweiterung und eine Schutzmaßnahme an eigener Ressource, je mit
`UNREADABLE` und mit `REJECTED`.

| Zelle | Träger | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| TW-1 Ohne Höchstzahl | `PRV-CT-206`, Warten | Mehr Übernahmen als beide Höchstzahlen zusammen: nie `QUARANTINED`, `attempts` und `readRetries` 0; danach alle drei `VERIFIED` ohne Entscheidung, `waitingSince` leer, Metrik 0 | `readRetries` steigt |
| TW-2 Meldung | `PRV-CT-206`, Warten | Mit dem ersten Scheitern je Auftrag genau einmal `TARGET_NOT_SECURED`, für die Schutzmaßnahme genau einmal `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik; ein neuer Beginn meldet erneut; `SPEC-1004` zeigt das Alter | Meldung erst nach der Höchstwartezeit; Meldung je Versuch |
| TW-3 Keine Sperre | `PRV-CT-206`, Warten | Keine Situation und keine Sperre der Ressource | `UNREADABLE` sperrt die Ressource |
| TW-4 Abgrenzung | `PRV-CT-206`, Abgrenzung | `REJECTED` mit diesem Grund nach einem `PROCEED` derselben Übernahme und `UNREADABLE` mit einem Aufruf in `calls`: allgemeine Regel, `waitingSince` leer | Warten verdeckt einen unbekannten Ausgang |
| TW-5 Überholt | `PRV-CT-206`, Warten | Ein inzwischen überholter Auftrag: `DISCARDED`, kein Schreibaufruf nach der Reparatur | Aktualität nicht erneut geprüft |
| TW-7 Manuelle Sperre | Zusatz nach `SPEC-677` Nr. 9 f) | Die nächste Übernahme endet allein wegen der manuellen Sperre der Bindung: `waitingSince` und `reasonCode` bleiben | Manuelle Sperre leert `waitingSince` |

**Satztabelle zu `SPEC-677` Nr. 9 f):**

| Stelle | Ausgang |
|---|---|
| Bedingung: Grund, kein `PROCEED`, kein Aufruf in `calls`; `UNREADABLE` und `REJECTED` | TW-1, TW-4 |
| Meldung mit dem ersten Scheitern | TW-2 |
| keine Situation, keine Sperre | TW-3 |
| manuelle Sperre | TW-7; Stilllegung: slice-697 (SR-22) |
| außer für `iam` | slice-660 (U-72) |
| Kriterium „Boundary (Transportabsicherung)“ | TW-1, TW-2, TW-5; keine Zugangsdaten an die Gegenstelle: slice-720 (TB-4) |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ergebnis | `UNREADABLE` · `REJECTED`, je mit · ohne diesen Grund; vor · nach `PROCEED`; Aufruf in `calls` · keiner |
| Auftrag | Entzug · Erweiterung · Schutzmaßnahme; aktuell · überholt |
| Ende des Wartens | Prüfung gelingt · anderer Fehler · belegtes Ziel · manuelle Sperre · neuer Beginn |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat TW-1 bis TW-5 und TW-7 gegen die Spezifikation gelesen; der Bericht
liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-688](slice-688-warten-auf-ein-belegtes-ziel.md) liegt in `done/`. Kein
Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md)
beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Bau verlangt eine Änderung am Warten aus slice-688, die
  dessen Fälle ändert.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Fällt ein Ziel mit vielen offenen Aufträgen aus, entsteht je Auftrag eine Meldung. Die Dokumentation nennt es. —
  **Ausgang:** bei der Closure.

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
