# Zweitlesen: Spezifikation und
[ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) zu slice-183 (bad23388) —
2026-12-04

**Zählung:** HIGH 0, MEDIUM 1, LOW 4, INFO 2.


**Review-Art:** Zweitlesen Spezifikation (Design-Review gegen Spec, ADR, Hard Rules; nicht gegen die DoD)

**Gegenstand:** Commit bad23388 (Worktree detached origin/main, Ahn von HEAD 8711653a):
`spec/specification.md`, [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md),
ADR-Index, Plan slice-183 §3.

**Skill:** `.harness/skills/reviewer.md` @ Version 10 · **Modell:** Sonnet 5.5 · **Datum:** 2026-12-04

**Eingangs-Kontext:**

- slice-183 §1/§3 (Lücken 1 bis 10, Entscheid-Tabelle)
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) (Proposed),
  [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md),
  [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md); SPEC-299, SPEC-304, SPEC-110, SPEC-181, SPEC-441 Nr.
  10, SPEC-450, SPEC-501
- `AGENTS.md` (Hard Rules), `.a-check.yml` (Kanten testing-Module), `tools/repo/solid/detekt.yml`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Entscheid legt je Port eine Fixture-Schnittstelle mit sechs Mittelarten fest; Plan §3 setzt auf `AccessFixture` (heute 10 Funktionen) sechs weitere (`setNow`, `auditEvents`, `outbox`, `recalculationJobs`, `forTenant`, `allow`). Das sind 16 gegen `MAX_FUNCTIONS_PER_INTERFACE` 11; die Prüfmenge von `make solid-check` schließt `iam/testing` ein. Weder Spec noch ADR noch Plan nennen Teil-Interfaces (SPEC-441 Nr. 10 gilt allein für Ports) oder eine Ausnahme. | SPEC-181; AGENTS.md §3.6 | `spec/specification.md` · „Die Fixture ist eine Schnittstelle des Testkits, die der Aufrufer für seinen Adapter umsetzt" | ja — `make solid-check` | Schwelle der Schnittstellenbreite nicht in den Entscheid einbezogen |
| F-2 | LOW | Die Fitness-Function-Zeile „Beispiel-Adapter: `OWN-ADAPTER-02` besteht mit dem Aufbau eines Driving Adapters" trifft nicht zu: `OWN-ADAPTER-02` führt einen Adapter für `BusinessLogicRuntime`, nicht für `driving-adapter`/`ISO-09`. | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) · „`OWN-ADAPTER-02` besteht mit dem Aufbau eines Driving Adapters" | nein | Fitness-Function nennt Fall mit anderem Gegenstand |
| F-3 | LOW | TGT-CT-04 führt den Ausgang `teil` als Berichtswert; die Spezifikation definiert ihn nirgends (nur Skript/Code kennen „Teil-Vermerk"). | SPEC-299 Nr. 2 c) / SPEC-081 | `spec/specification.md` · „berichtet den zweiten Lauf als `teil`" | nein | Berichtswert ohne Definition in der Spec |
| F-4 | LOW | Lesart „Begründung von `alle` ist nicht leer und nicht nur Leerraum; ein eigener Adapter weist mindestens diese beiden ab" legt eine Abweisungspflicht für fremde Adapter fest, die das Lastenheft nur als „mit Begründung" trägt. Sie ist gekennzeichnet und eng, aber eine Lastenheft-Lesart, die der Operator bestätigen könnte. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung); modul-03 | `spec/specification.md` · „eine Begründung ist ein nicht leerer Text" | nein | Lesart des Lastenhefts durch Architect gesetzt |
| F-5 | LOW | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) nennt die Hilfen „API, die dem ABI-Vergleich folgen"; SPEC-299 Nr. 1 bindet den ABI-Vergleich allein an Ports, und der Trigger spricht von „sobald der ABI-Vergleich die Fixtures erfasst". Ob `blf-testing` heute im Vergleich liegt, sagt keine Stelle. | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md), SPEC-079 | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) · „Die Hilfen sind API und folgen dem ABI-Vergleich" | ja — `make api-compatibility-check` (soweit Target vorhanden) | Wirkung auf ABI-Umfang nicht belegt |
| F-6 | INFO | Spec Nr. 2 d) (1) bis (4) und e) sind normativ, während [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) und [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md) `Proposed` sind; fällt [ADR-0092](../plan/adr/0092-testkit-der-iam-ports-als-eigenes-modul.md), fällt der Rahmen (ADR nennt das als Annahme). Folge-Slices 199/201/202 bauen auf dem Stand. | Modul 4 | [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) · „Annahmen" | nein | Spec-Festlegung vor Annahme der tragenden ADR |
| F-7 | INFO | Ort von `RecordingIssuerRejections` (`blf-testing` oder `open-iam-testing`) ist weder in Spec noch ADR genannt; `IssuerRejectionPort` liegt in `blf-api`, beide Kanten sind nach Allowlist zulässig. | SPEC-299 | `spec/specification.md` · „`RecordingIssuerRejections`" | nein | Ortsangabe offen, kein Widerspruch |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel: Diff von `spec/specification.md` (Zusätze + Historie-Zeile) | geprüft, ohne Befund (keine ADR, kein Slice, keine Welle, kein Hash; nur SPEC-Verweise) |
| [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Form: Status Proposed, `Schärft:` aufwärts (SPEC-299, SPEC-304, ARC-034), Kontext aufwärts, Alternativen A bis G mit Trade-off, Fitness Function, Trigger | geprüft, ohne Befund |
| ADR-Index (`docs/plan/adr/README.md`) | geprüft, ohne Befund (Zeile 0095, Proposed) |
| Lücken 1 bis 4, 6 bis 10 aus slice-183 §1 | geprüft, je beantwortet und eindeutig; Lesart gekennzeichnet; kein Widerspruch zu SPEC-450 Nr. 5/7, SPEC-501 Nr. 4 c), SPEC-358, SPEC-368 |
| Allowlist-Kanten (`.a-check.yml`) | geprüft, ohne Befund: `open-iam-testing` darf `blf-testing`; Spec verlangt keine Kante `blf-testing` auf `open-iam-api` |
| `runCases`/`ContractCase`/`oracle` öffentlich, `IamCases.kt` entfällt | geprüft, ohne Befund bei a-check (keine Regel gegen `public` in `blf/testing`, Kanten unverändert); Umfang ABI siehe F-5 |
| Fehlercodes des Entscheids | geprüft, ohne Befund: `SOURCE_UNAVAILABLE` und `ACCESS_DENIED` in `ErrorCode`; `ALREADY_PRESENT` (Outcome), `RETRYABLE` (`ErrorClass`), `MATCH_AMBIGUOUS` (Auftragsgrund) sind keine `ErrorCode`-Werte und werden nicht als solche geführt |
| Neue SPEC-Nummern, Anker | geprüft, ohne Befund: keine neue `SPEC-*`; Verweise (SPEC-480 Nr. 1, SPEC-368, SPEC-506, SPEC-531, SPEC-383, SPEC-315) lösen auf |
| Präzisieren statt erweitern | geprüft: Pflicht je Mittel (Nr. 2 d) (3)) folgt dem bestehenden Satz in SPEC-081; Restpunkt F-4 |
| Zeilenlänge ≤120 | geprüft: eine Zeile darüber, `ISO-09` ist Tabellenzeile (ausgenommen) |
| `make docs-check-host` | nicht gelaufen: im Wegwerf-Worktree meldet `make environment-check` „d-check fehlt"; Grün ungeprüft |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Schwelle der Schnittstellenbreite nicht in den Entscheid einbezogen ·
Fitness-Function nennt Fall mit anderem Gegenstand · Berichtswert ohne Definition in der Spec · Lesart des Lastenhefts
durch Architect gesetzt · Wirkung auf ABI-Umfang nicht belegt · Spec-Festlegung vor Annahme der tragenden ADR

## Verdikt

**Merge-blockierend:** nein — F-1 blockiert nicht die Spec, wohl aber den Bau von `AccessFixture` (rotes `make
solid-check`); vor slice-199/201/202 klären (Teil-Interfaces oder ADR-gestützte Ausnahme).

**Übergabe:** an Architect (F-1, F-2, F-3, F-5), an Operator (F-4 als Lesart-Bestätigung).

