# Slice slice-688: Warten auf ein belegtes Ziel

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), e), f), i),
Boundary (Sperre am Ziel), Negative (Fehler und Quarantäne) ·
[ADR-0201](../../adr/0201-warten-auf-ein-belegtes-ziel.md),
[ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md)

**Berührte Spec-Stellen:** `SPEC-676` Nr. 3 · `SPEC-677` Nr. 9 · `SPEC-678` Nr. 1 · `SPEC-679` Nr. 2 und Nr. 3 ·
`SPEC-166` · `SPEC-1004` · `SPEC-681` · `SPEC-682` (`PRV-CT-200` ohne `iam`, `PRV-CT-201`, `PTC-CT-27`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Hält ein anderer am Ziel eine Sperre oder offene Änderungen, wartet der Auftrag und läuft von selbst weiter,
sobald das Ziel frei ist. Dasselbe gilt, wenn das Ziel das Ende einer nötigen Sperre nicht sicherstellt oder das
Verwerfen eines eigenen Rests abweist. Dauert es an, wird es gemeldet. Eine Schutzmaßnahme, die in Quarantäne endet, ist
immer gemeldet.

**Herkunft:** einer von neununddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0201](../../adr/0201-warten-auf-ein-belegtes-ziel.md) angelegt. Er setzt Ausgang und Grund
(slice-678), das Löschen eines Quellobjekts (slice-666) und die Abweisung wegen der Teile (slice-663) voraus. Der
Operator hat Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `STOPPED` mit `reasonCode` und `retryAfter` als Typ —
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md);
  `waitingSince` am Auftrag —
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- `iam`, dessen `STOPPED` ohne `STOP` unverändert bleibt —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) (U-69).
- Ziel, dessen Transportabsicherung scheitert — [slice-721](slice-721-warten-auf-ein-nicht-gesichertes-ziel.md),
  direkt danach.
- Wann der Connector so anhält: abgewiesenes erstes Verwerfen — geliefert mit
  [slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md); Ende der Sperre und falsche
  Einstellung — geliefert mit [slice-741](slice-741-sperre-am-ziel-endet-von-selbst.md).
- Ausgefallenes Ziel: Es endet weiter nach den Höchstzahlen in Quarantäne
  ([ADR-0201](../../adr/0201-warten-auf-ein-belegtes-ziel.md)).
- Bestätigter Entzug für einen gelesenen Stand —
  [slice-693](slice-693-entzug-bei-verlorener-kennung-bestaetigen.md).
- Umsetzung in den Connectoren externer Fachdomänen — sie liegen außerhalb dieses Repositories; hier entsteht der
  Vertragsfall, gegen den sie laufen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Warten:** Wartezeit, Zähler, Meldung und Metrik; BZ-1 bis BZ-12, BZ-21 und BZ-22 sind grün, ihre
      Mutationen rot.
- [ ] **Quarantäne einer Schutzmaßnahme und Connector-Vertrag:** BZ-13 bis BZ-20 sind grün, ihre Mutationen rot.
- [ ] **Dokumentation:** Die Connector-Dokumentation nennt, was als belegt zählt, dass Sperren vor `beforeWrite`
      entstehen und fremde Änderungen bestehen bleiben; die Betriebsdokumentation nennt Metrik, Alarm und Eingriff.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 681, 673, 675, 674, 678, 733, 741, 734, 716, 671, 666, 676, 677, 682, 691,
      695, 667, 663, 683, 684 und 685 bleiben grün, auch G-1 bis G-3 und G-4 mit der Ausnahme aus slice-667. Den
      Übergangsfall „Belegtes Ziel bis slice-688“ aus slice-678 ersetzen BZ-1 und BZ-3, „Schutzmaßnahme in Quarantäne
      bis slice-688“ aus slice-675 ersetzt BZ-13; „Fall → Ziel“ nennt beide (`make umzugsbilanz`).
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
| `blf/core/blf-provisioning/`, `blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | `waiting_since` am Auftrag, Wartezeit nach Dauer, Meldung je Beginn, Messwert über alle Mandanten, Meldung je Übergang einer Schutzmaßnahme nach `QUARANTINED` |
| Metrikliste des Telemetrie-Adapters | update | `blf.provisioning.target.occupied.age` neben den vorhandenen Messwerten |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-200` ohne `iam`, `PRV-CT-201` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) --> | update | Lauf gegen Bibliothek, Beispiel-Fachdomäne und Fake-Connector |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-27`; das Testkit hält am Ziel eine fremde Sperre und fremde offene Änderungen |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle in `make contract-test`; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, C der
Connector-Vertrag am Fake-Connector in `make contract-test`; der Fake-Connector trägt je Mutation den Fehler.

**Warten** (`SPEC-677` Nr. 9 e); steuerbare Uhr, Jitter fest; je ein Entzug, eine Erweiterung und eine Schutzmaßnahme,
`STOPPED` ohne `STOP` mit deklariertem Grund):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BZ-1 Kurz belegt | B, `PRV-CT-200` | Frei nach 20 s: Übernahmen nach 2, 4, 8, 16 und 32 s, die letzte `VERIFIED`; `readRetries` und `attempts` bis dahin 0; ein Audit-Ereignis mit dem Grund, keine Meldung | Warten zählt als lesende Wiederholung; Wartezeit fest 300 s; Meldung sofort |
| BZ-2 Lang belegt | B, `PRV-CT-200` | Mehr Übernahmen als beide Höchstzahlen zusammen: nie `QUARANTINED`, Abstand nie über 300 s; danach frei: `VERIFIED` ohne Entscheidung | Allein Entzüge warten ohne Zähler; Abstand wächst über 300 s |
| BZ-3 Meldung | B, `PRV-CT-200` | Nach mehr als 300 s je Auftrag genau einmal `TARGET_OCCUPIED` mit dem Grund als `cause` | Keine Meldung; Meldung je Übernahme |
| BZ-4 Wartende Schutzmaßnahme | B, `PRV-CT-200` | Dazu genau einmal `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik | Schutzmaßnahme beim Warten nicht als blockiert gemeldet |
| BZ-5 Metrik | B, `PRV-CT-200`; zwei Mandanten als Zusatz nach `SPEC-1004` | `blf.provisioning.target.occupied.age` zeigt das Alter des frühesten Beginns, auch aus einem zweiten Mandanten, und nach dem Ende 0; keine Kennung am Messwert | Messwert nennt den spätesten Beginn; er bleibt nach dem Ende stehen |
| BZ-6 Quellobjekt gelöscht | B, `PRV-CT-200` | Quellobjekt einer wartenden Erweiterung gelöscht, kein Entzug steht aus: `DISCARDED`, `waitingSince` leer, Metrik 0 | `waitingSince` bleibt nach `DISCARDED` ohne Übernahme stehen |
| BZ-7 Andere Instanz | B, `PRV-CT-200` | Sie übernimmt: `waitingSince` gleich, Wartezeit und Meldung zählen ab dem ersten Beginn | `waitingSince` beginnt mit jeder Übernahme neu |
| BZ-8 `retryAfter` | B, `PRV-CT-200` | Größer als das Backoff: Es gilt, höchstens 300 s | `retryAfter` an `STOPPED` wirkt nicht |
| BZ-9 Anderer Grund | B, `PRV-CT-200` | Ein weiteres Audit-Ereignis; `waitingSince` und die eine Meldung bleiben | Ereignis je Übernahme; anderer Grund beginnt das Warten neu |
| BZ-10 Nach `PROCEED` | B, `PRV-CT-200` | `STOPPED` in derselben Übernahme: `RECONCILING`, `attempts` plus eins, kein Warten | `STOPPED` nach `PROCEED` wartet ohne Zähler |
| BZ-11 Danach anderer Fehler | B, `PRV-CT-200` | `RETRYABLE` ohne `PROCEED`: `waitingSince` leer, `readRetries` steigt, nach der Höchstzahl `QUARANTINED` | `waitingSince` überdauert ein anderes Ergebnis |
| BZ-12 Nicht deklarierter Grund | B, `PRV-CT-200` | Grund verworfen, sonst wie BZ-1 | Nicht deklarierter Grund gespeichert; er beendet das Warten |
| BZ-21 Sperre nicht möglich | B, Zusatz nach `SPEC-677` Nr. 9 e) und dem Kriterium „Boundary (Sperre am Ziel)“ | Der Fake-Connector braucht eine Sperre; an je einer eigenen Ressource sind Entzug, Erweiterung und Schutzmaßnahme fällig. Je eigener Lauf: Die Einstellung des Ziels ist abgeschaltet; das Ziel zeigt sie nicht; es weist das Verwerfen eines eigenen Rests ab. Die Ursache wird erst nach mehr Übernahmen als beide Höchstzahlen zusammen behoben. Bis dahin: Ziel unverändert, nie `QUARANTINED`, je Auftrag genau einmal `TARGET_OCCUPIED`, für die Schutzmaßnahme genau einmal `PROTECTIVE_MEASURE_BLOCKED`. Danach alle drei `VERIFIED` ohne Entscheidung einer Person, aus dem Rest ist nichts wirksam | Je Ursache: Connector meldet sie als `REJECTED`; meldet sie als `RETRYABLE`; allein die Erweiterung wartet; nach der Behebung wird der Rest mit übernommen |
| BZ-22 Dabei überholt | B, wie BZ-21 | Während des Wartens überholt ein neuer Sollzustand einen der Aufträge: `DISCARDED`, nach der Behebung kein Schreibaufruf zu ihm | Aktualität nach dem Warten nicht erneut geprüft |

**Schutzmaßnahme in Quarantäne** (`SPEC-676` Nr. 3):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BZ-13 Jede Ursache | B, `PRV-CT-201` | Je eigener Lauf `REJECTED`, erschöpfte lesende Wiederholungen, erschöpfte Versuche: `QUARANTINED` und genau einmal `PROTECTIVE_MEASURE_BLOCKED` in Audit, Outbox und Metrik | Schutzmaßnahme in `QUARANTINED` nicht gemeldet |
| BZ-14 Wegen der Teile abgewiesen | B, `PRV-CT-201` | Genau eine Meldung | Beide Regeln melden denselben Übergang |
| BZ-15 Erneut in Quarantäne | B, `PRV-CT-201` | Nach `RESUME` wieder `QUARANTINED`: eine zweite Meldung | Meldung je Auftrag statt je Übergang |
| BZ-16 Gewöhnlicher Entzug | B, `PRV-CT-201` | `REJECTED`: `QUARANTINED`, keine solche Meldung | Gewöhnlicher Entzug als Schutzmaßnahme gemeldet |

**Connector-Vertrag** (`SPEC-678` Nr. 1; je Operation und je Schreibweg des Ziels):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| BZ-17 Belegt | C, `PTC-CT-27` | Fremde Sperre und in eigenem Lauf fremde offene Änderungen: `STOPPED` mit deklariertem Grund, `beforeWrite` nicht gerufen, Ziel unverändert, fremde Sperre und Änderungen bestehen; danach freigegeben: derselbe Aufruf `APPLIED` | Verwirft fremde Änderungen; bricht die fremde Sperre; sperrt erst nach `beforeWrite` |
| BZ-18 Vorher nicht feststellbar | C, `PTC-CT-27` | Ziel, dessen Belegung erst der schreibende Aufruf zeigt: `beforeWrite` genau einmal gerufen, sonst wie BZ-17; der Nachweis nennt das | Meldet die beim Schreiben erkannte Belegung als `RETRYABLE`; Nachweis nennt die Ausnahme nicht |
| BZ-19 Eigene Sperre endet | C, `PTC-CT-27` | Nach `STOP` und nach einem Fehler vor dem Schreiben kann ein anderer sofort sperren. Kann der Connector die Sperre nicht freigeben (`PTC-CT-17` (k)), gilt die Frist aus slice-741 | Hält die Sperre nach `STOP`; nach einem Fehler |
| BZ-20 Nicht belegt | C, `PTC-CT-27` | Je einzeln Verbindung abgelehnt, Zeitüberschreitung, Anmeldung abgewiesen, Recht fehlt: nie `STOPPED`. Ausgenommen sind allein das abgewiesene erste Verwerfen (`PTC-CT-17` (j), slice-733) und die nicht lesbare Einstellung ((k), slice-741) | Meldet eine abgelehnte Verbindung als `STOPPED`; meldet ein beim Schreiben fehlendes Recht als `STOPPED` |

**Kriterium und Fitness Function:**

| Stelle | Ausgang |
|---|---|
| Kriterium „Boundary (Sperre am Ziel)“ | BZ-21, BZ-22; am Connector: slice-733 (X-40, X-41), slice-741 (SP-4) |
| [ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md): Warten zählt als Wiederholung; Meldung entfällt (`make contract-test`) | BZ-1, BZ-2; BZ-3 |
| [ADR-0228](../../adr/0228-sperre-schuetzt-teile-und-entwurf.md): übrige Zeilen | slice-733, slice-741, slice-663 |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ziel | frei · fremde Sperre · fremde offene Änderungen · Einstellung falsch · nicht sichtbar · eigener Rest nicht verwerfbar · gestört; Belegung vor · erst beim Schreiben erkennbar |
| Ergebnis der Übernahme | `STOPPED` ohne · mit `PROCEED` · nach `STOP` · anderes Ergebnis |
| Dauer | bis 300 s · darüber; Beginn in dieser · einer anderen Instanz |
| Auftrag | Entzug · Erweiterung · Schutzmaßnahme |
| Grund und Wartezeit | deklariert · anderer · nicht deklariert; `retryAfter` leer · kleiner · größer als das Backoff |
| Ende des Wartens | frei · anderer Fehler · Quellobjekt gelöscht · neue Sollversion |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat BZ-1 bis BZ-22 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`):
[slice-685](slice-685-fehlen-nach-einem-versionswechsel-des-connectors.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-721](slice-721-warten-auf-ein-nicht-gesichertes-ziel.md) beginnt;
kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Warten und Connector-Vertrag gehen nicht in einem Review
  durch; die Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Entstehen laufend neue Sollversionen, beginnt das Warten jeweils neu, und die Meldung bleibt aus. Die Entscheidung
  nimmt das hin; die Dokumentation nennt es. — **Ausgang:** bei der Closure.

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
