# Inventur der Nacharbeits-Befunde Z-01 bis Z-86 und E1 bis E6 — 2026-12-03

**Zeitdokument:** Stand von `main` am 2026-12-03 (`1b961acf`), nicht fortgeschrieben. Es ersetzt die Liste
`nacharbeit-dod-2026-12-02.md`, die als zweites Register außerhalb des Lifecycle entfernt wird; den Zustand eines
Befunds führen künftig die Slices, das Beobachtungs-Register, die Roadmap und die Ergebnisnotizen der Wellen.

**Ausgang je Zeile** (genau einer):

- **a erledigt** — Beleg: Commit oder Slice in `done/`.
- **b Träger** — Slice in `open/`, `next/` oder `in-progress/`, Roadmap-Zeile oder Register-Beleg trägt den Befund.
- **c entfallen** — mit Begründung (Schlüssel unten).
- **d kein Träger** — `d-N`: ein neuer Slice (`slice-119` bis `slice-121`) trägt ihn; `d-E<n>`: die Entscheidung des
  Menschen `E<n>` steht aus, bis dahin kann kein Slice den Befund tragen.

**Schlüssel zu c:**

- **c1** Beleg nicht nachholbar: Das Archiv ist eingefroren oder der Stand von damals ist vergangen. Der
  Verifikationsbericht unter `docs/reviews/` (`*-verifikation.md`) hält den Befund. Regel ab jetzt:
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 b),
  `.claude/commands/close-welle.md` Schritt 1 und 3, `.claude/commands/implement-slice.md` Schritt 22 und 24.
- **c2** INFO ohne Anspruch an einen Träger.
- **c3** Der Ausgang im Register trägt in der Form; er sagt weniger als der Beleg, der Zähler zählt Dateien.
- **c4** Gegenstandslos: der Slice, an dem der Befund hing, liegt in `done/`.

## Zählung

| Ausgang | Zeilen |
|---|---|
| a erledigt | 13 |
| b Träger | 23 |
| c entfallen | 38 |
| d kein Träger | 12 |

Von den 12 Zeilen mit d tragen drei neue Slices (`d-N`), neun hängen an einer Entscheidung des Menschen (`d-E<n>`).

## Zeilen Z-01 bis Z-86

| Z | Ausgang | Befund | Beleg bzw. Träger |
|---|---|---|---|
| Z-01 | a | Risiken von slice-001: Ausgänge tragen nicht | Nachtrag in der Ergebnisnotiz wave-001 (`c28ee42`); Register `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` |
| Z-02 | c1 | slice-001: Closure ohne Verifikation | Verifikationsbericht ist die Nachholung |
| Z-03 | c1 | slice-001: `make gates` ohne Lauf-Anker | — |
| Z-04 | a | slice-001: Messbericht §1 und §10 gegen den Nachtrag | Nachtrag im Messbericht geht vor; Ergebnisnotiz wave-001 führt die richtige Fassung (`c28ee42`) |
| Z-05 | c1 | slice-001: §3 nennt anderen Ort des Messberichts | Plan eingefroren; Begründung in MR-001 |
| Z-06 | a | slice-001: Register zur Closure unvollständig | `evidence/slice-001.md` liegt in allen vier Klassen |
| Z-07 | a | slice-003: Übersetzungsziel 25 von `blf-micronaut` ohne Beleg | `ec027e5`: Closure-Kriterium in Roadmap-Zeile wave-007; Stand in `BEO-ALL/zugesagte-versionsbreite-ungebaut` |
| Z-08 | a | slice-003: drei Finding-Klassen ohne Register-Beleg | `94578ea`: `evidence/slice-003.md` in den drei Klassen |
| Z-09 | d-E5 | slice-003: Vorgabe „.viper.sh installiert nur“ | E5 offen; Entscheidung des Menschen |
| Z-10 | a | slice-003: Spec-Lücke Basispakete | `slice-104` in `done/` (`5750a237`, `b2035eaa`); Verifikation `2026-12-03-slice-104-verifikation.md` |
| Z-11 | c1 | slice-003: `make gates` ohne Ausgabe | — |
| Z-12 | c2 | slice-003: 0 von 28 Stempeln nach gebrochenem Test | INFO ohne Anspruch an einen Träger |
| Z-13 | c1 | slice-014: `make gates` ohne Beleg | — |
| Z-14 | b | slice-014: H-4 (gelöschte Identität, anderes Korrelationsmerkmal) | `slice-009` (open), seit `a702f6d` mit Befund-Kennung |
| Z-15 | c1 | slice-014: Paarungen ungesetzt; Lerneintrag ohne `LH-*` | Paarungen nachgeprüft, Ergebnisnotiz wave-009 Abschnitt „Paarungen“ |
| Z-16 | c1 | slice-014: „14 Agentenminuten“ ohne Messung | — |
| Z-17 | d-E4 | slice-014: Ungelesener Rest des Gebiets | E4 offen; Ergebnisnotiz wave-009 nennt ihn „offen, Entscheidung des Menschen“ |
| Z-18 | b | slice-014: M-1 bis M-10 „für den Bau“ ohne Slice-Kennung; M-3 gegen [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) | `slice-094` (open); M-3 als Lastenheft-Vorrang in §1 |
| Z-19 | c1 | slice-015: Paarungen offen | wie Z-15 |
| Z-20 | c1 | slice-015: `make gates` ohne Beleg | — |
| Z-21 | c1 | slice-015: Lerneintrag ohne `LH-*` | — |
| Z-22 | c1 | slice-015: Unabhängigkeit des Review-Laufs nicht belegbar | — |
| Z-23 | c3 | slice-015: Risiko „weiter offen“ trotz Eintritt im Beleg | Register `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` trägt in der Form |
| Z-24 | c1 | slice-015: „15 Agentenminuten“ ohne Messung | — |
| Z-25 | c1 | slice-015: Form von Bericht und Plan-Kopf | — |
| Z-26 | c3 | slice-015: Register-Beleg nennt Teilmenge der Findings | `BEO-ALL/zusage-ohne-prueffall` zählt Dateien |
| Z-27 | b | slice-015: M-6, N-I-2, N-M-8 ohne Slice | M-6: `slice-060` (done, ausgeführt); N-M-8: `slice-051` (open); N-I-2: `slice-098` (open) |
| Z-28 | d-E4 | slice-015: Negativzeilen [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) bis 44 tragen nur so weit wie „Ungeprüft“ | E4 offen |
| Z-29 | d-E4 | slice-016: SPEC-298, SPEC-405 nie gelesen | E4 offen |
| Z-30 | b | slice-016: 12 von 15 Finding-Klassen ohne Register-Eintrag | `slice-095` (open) |
| Z-31 | c1 | slice-016: Negativbefund-Tabelle kein vollständiger Index | — |
| Z-32 | c1 | slice-016: Paarungen offen | wie Z-15 |
| Z-33 | c1 | slice-016: Lerneintrag nennt Befund-Nummern statt `LH-*` | — |
| Z-34 | c1 | slice-016: `make gates`, Agentenminuten, Freigaben ohne Beleg | — |
| Z-35 | d-N | slice-016: Gates `threat-model-check` bis `api-compatibility-check` fehlen; Roadmap-Zeile wave-008 nennt sie nicht | `slice-119` |
| Z-36 | c1 | slice-017: Closure ohne Verifikation | wie Z-02 |
| Z-37 | d-E4 | slice-017: fünf Kennungen ohne Negativbefund | E4 offen |
| Z-38 | b | slice-017: X-1 Anleitung eigene Policy | `slice-096` (open) |
| Z-39 | c1 | slice-017: `make gates` ohne Beleg | — |
| Z-40 | c1 | slice-017: Paarungen offen; Lerneintrag ohne `LH-*` | wie Z-15 |
| Z-41 | d-E4 | slice-017: zwölf Pflichtfall-Reihen und SPEC-057 ungelesen | E4 offen |
| Z-42 | b | slice-017: M-9 Obergrenze der Fehlerrate „für den Bau“ | `slice-097` (open) |
| Z-43 | b | slice-017: M-16 Metriken der Prüfpunkte, Signal fällt aus | `slice-018` (open), Ziel und DoD nennen M-16 |
| Z-44 | c1 | slice-031: Lerneintrag zu slice-032 ohne `LH-*`; Anker rot | Lücke selbst getragen von `slice-032` (open) |
| Z-45 | c1 | slice-031: Risiko mit zwei Ausgängen | — |
| Z-46 | c1 | slice-031: reviewter Stand ist kein Commit | — |
| Z-47 | a | slice-031: N-M-2 Felder `approvalMode`, `approvals[]` | `slice-069` in `done/` (DoD ausgeführt; Verifikation `2026-12-02-slice-069-verifikation.md`) |
| Z-48 | a | slice-031: N-M-4, N-M-6 als „kein Slice“ geführt | Nachtrag in Ergebnisnotiz wave-009 (`ee0bdb0`, `fb48bd6c`): `slice-034`, `6f9a931` |
| Z-49 | c1 | slice-031: `make gates` ohne Lauf; Paarungen rot | — |
| Z-50 | a | slice-031: N-M-1 `reasonCode` bei zwei Teilen | `slice-065` in `done/` (DoD-Punkt 3 ausgeführt; Verifikation `2026-12-02-slice-065-verifikation.md`) |
| Z-51 | b | slice-031: N-L-2 Sperrvermerke (SPEC-356 Nr. 3 f) | `slice-009` (open), nennt SPEC-356 |
| Z-52 | b | slice-031: N-L-3 Anwenderdoku „Teilweise ausgeführt“ | `slice-096` (open) |
| Z-53 | b | slice-031: N-M-3, N-M-8, N-M-9, N-M-10, N-I-1, N-I-2 „im Bericht, Teil …“ | `slice-098` (N-M-3, N-M-9, N-I-1, N-I-2), `slice-051` (N-M-8), `slice-096` (N-M-10) |
| Z-54 | d-E3 | slice-034: Mandantengrenze bei geteilter LDAP-Gruppe | E3 offen; [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) `Proposed` |
| Z-55 | b | slice-034: N-L-1 bis N-L-4, N-I-2 ohne Ausgang | `slice-100` (open) |
| Z-56 | b | slice-034: `accountRef` allein nach Namen | `slice-100` (open) |
| Z-57 | c1 | slice-034: Paarungen ungesetzt | wie Z-15 |
| Z-58 | c1 | slice-034: `make gates` ohne dauerhaften Beleg | — |
| Z-59 | b | slice-035: HIGH-1 Selbstkorrektur ohne Review | `slice-103` (open) |
| Z-60 | b | slice-035: MEDIUM-1 Zähler bei Tresorausfall | `slice-101` (open) |
| Z-61 | d-E2 | slice-035: [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) um Ausnahme abgeschwächt | E2 offen; `slice-101` schreibt sie weder fort noch zurück |
| Z-62 | c1 | slice-035: `make gates` ohne Beleg | — |
| Z-63 | c1 | slice-035: Kopf und §3 des Plans hinter dem Bau | Beobachtung `BEO-ALL/plan-tabelle-neben-dem-code` zählt es |
| Z-64 | b | slice-035: LOW-3 SPEC-119 Nr. 3 ohne Vorbehalt | `slice-101` (open) |
| Z-65 | b | slice-035: LOW-4 Kriterium „Entzug ohne Zusatzwissen“ | `slice-101` (open) |
| Z-66 | c1 | slice-035: Paarungen nicht bestätigt | Anker gedeckt durch `slice-101` |
| Z-67 | b | slice-037: geschlossener Stand nicht reviewt (N1 bis N3) | `slice-103` (open) |
| Z-68 | b | slice-037: M2 bis M7, L1, L2, L4 bis L6, N4 ohne Slice | `slice-102` (open) |
| Z-69 | d-E1 | slice-037: Abschwächungen [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), 32, 05 p) für SuccessFactors | E1 offen; [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) `Proposed` |
| Z-70 | b | slice-037: `evidence/slice-037.md` fehlt in `empfehlung-auf-ungepruefter-annahme` | `slice-103` (open), DoD nennt die Datei |
| Z-71 | b | slice-037: Beleg zu [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) nicht erneuerbar | `slice-102` (open) |
| Z-72 | b | slice-037: zwei Zahlen von SPEC-505 über den Beleg hinaus | `slice-102` (open) |
| Z-73 | c1 | slice-037: `make gates` ohne Beleg | — |
| Z-74 | d-N | slice-037: [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) ohne Folgepflicht gegenüber [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md)/0026, `Schärft:` unvollständig | `slice-120` |
| Z-75 | a | slice-038: Risiko „entfallen“, [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) löst Stellen ab | Nachtrag in Ergebnisnotiz wave-010 (`c815320a`): berichtigt auf eingetreten |
| Z-76 | b | slice-038: `evidence/slice-038.md` fehlt in `korrektur-erzeugt-neue-luecke` | `slice-103` (open), DoD nennt die Datei |
| Z-77 | a | slice-038: AGENTS.md §3.1 nennt Build-Konfiguration nicht | `slice-104` in `done/` (`0f8a5d85`, `1fcd4dea`) |
| Z-78 | c1 | slice-038: Paarungen offen | wie Z-15 |
| Z-79 | c1 | slice-038: `2a7d9a0` ändert fremden Plan ohne Vermerk | — |
| Z-80 | b | slice-038: S1 und I3 ohne Ausgang | `slice-100` (open) |
| Z-81 | c1 | slice-038: [ADR-0008](../plan/adr/0008-generischer-framework-kern.md)-Satz vor dem Statuswechsel | ADR `Accepted`; Ausgang „Architect entscheidet“ steht im Nachtrag wave-010 |
| Z-82 | c1 | slice-038: `make gates` ohne Beleg | — |
| Z-83 | d-N | slice-038: Trigger-Audit deckt [ADR-0012](../plan/adr/0012-maven-modularisierung-bom-versionierung.md) und [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) nicht | `slice-121` |
| Z-84 | a | Umschnitt F-1 bis F-3, I-1 bis I-8 | `slice-076` und `slice-077` in `done/`; F-1, F-3, I-1, I-8 getragen |
| Z-85 | c4 | Umschnitt F-2: zehn Kriterien in drei Zeilen | `slice-076` in `done/`; die Größenfrage stellt sich nicht mehr |
| Z-86 | a | Kurzberichte 024 bis 027: Gegenstand übernommen | `slice-076`, `slice-077` in `done/`; Gegenstand geliefert |

## Entscheidungen E1 bis E6

| E | Ausgang | Stand | Folge |
|---|---|---|---|
| E1 | d | SuccessFactors: Abschwächungen von [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) und Voraussetzung „Mandant mit Employee Central“; [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) `Proposed` | Z-69; hält `wave-006-adapter` auf (Startbedingung) |
| E2 | d | Regel „nie `VERIFIED`“ und Ausnahme in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) bei Tresorausfall; `slice-101` schreibt sie weder fort noch zurück | Z-61; Umfang von `slice-103` |
| E3 | d | Mandantengrenze bei geteilter LDAP-Gruppe; [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) `Proposed` | Z-54 |
| E4 | d | Ungelesenes der Spec-Reviews; MR-005 kennt keinen Folgelauf | Z-17, Z-28, Z-29, Z-37, Z-41 |
| E5 | d | `.viper.sh` vergleicht Versionen weiter, SPEC-487 sagt es; die Vorgabe „installiert nur“ ist nie ausgelegt worden | Z-09 |
| E6 | c4 | `slice-024` bis `slice-027` und ihre Nehmer `slice-076`, `slice-077` liegen in `done/`; die Übernahme gilt | Z-84, Z-85, Z-86 |

E1 bis E5 stehen unverändert zur Entscheidung des Menschen (Fragen und Optionen im Bericht des Planners an den
Operator). E6 hat sich durch die Closure von `slice-076` und `slice-077` erledigt.
