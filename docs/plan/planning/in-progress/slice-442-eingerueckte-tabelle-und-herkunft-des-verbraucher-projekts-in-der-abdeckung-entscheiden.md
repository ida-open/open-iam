# Slice slice-442: Eingerückte Tabelle und Herkunft des Verbraucher-Projekts in der Abdeckung entscheiden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md) — Architect-Slice am Werkzeug der Matrix, ohne eigene
Untergrenze wie [slice-432](../open/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5 ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität). Keine neue Anforderung des
Lastenhefts.

**Berührte Spec-Stellen:** `SPEC-545` Anm. 12 Nr. 1 a) und die Festlegung zur Herkunft · `SPEC-299` Nr. 5 ·
`SPEC-513` · die Tabelle mit `POL-CT-20`.

**Verantwortlich:** Codex (Architect, Zweig `slice-442`).

**Autor:** Claude (Planner, Closure von
[slice-424](../done/slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md)).
**Datum:** 2026-12-13.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründung je Punkt.

**Ziel:** Zwei Ränder von `make spec-abdeckung`, die beim Review von slice-424 (F-6, F-7; Verifikation V-7) auffielen,
bekommen eine Entscheidung des Architects und danach Spezifikation, Werkzeug und Beispiel, oder stehen als benannte
Grenze:

1. **Eingerückte Tabelle** (F-6): Die Katalog-Kennung `OWN-ADAPTER-06` steht in der Tabelle von `SPEC-299` Nr. 5,
   die als Listenpunkt eingerückt ist. `tools/repo/spec-abdeckung.sh` erkennt Katalog-Kennungen nur an Tabellenzeilen am
   Zeilenanfang (`/^\|/`); `@spec OWN-ADAPTER-06` wäre `nicht-definiert`. `SPEC-545` Anm. 12 Nr. 1 a) definiert die
   Kennung als erste Spalte einer Tabelle der Spezifikation, ohne die Einrückung auszuschließen. Die Umlenkung
   `@spec SPEC-299 Nr. 5 Vertragsfall OWN-ADAPTER-06` (in `ContractGateTest` und `Vertragsprobe.kt`) ist formal
   zulässig, schreibt aber `SPEC-299` zu, nicht dem Vertragsfall; die Matrix hat keine Zeile `OWN-ADAPTER-06`.
   Derselbe Rand zeigte sich bei der Katalog-Kennung `POL-CT-20`: Sie steht in einer eingerückten Tabelle der
   Spezifikation (drei Leerzeichen vor dem `|`), und zwei Fälle in `SecurityTest` („POL CT 20 gibt bei unverstrichener
   Zeit …“, „POL CT 20 weist Ausfall vor Policy und Lesesicht ab …“) tragen sie als Wort im Namen und keinen Tag
   (Review und Verifikation von slice-418, F-8, V-5). Der Tag `@spec POL-CT-20` kommt an diese beiden Fälle, sobald
   die Entscheidung gilt (Lesart A oder B); bei Lesart C bleibt er aus, und die Grenze steht mit beiden Kennungen.
   Lesart A: Das Werkzeug liest die erste Spalte einer eingerückten Tabelle wie die am Zeilenanfang (Spezifikation
   und Werkzeug ändern sich, der Selbsttest bekommt ein Beispiel je Einrückung). Lesart B: Die Spezifikation führt
   die Tabelle am Zeilenanfang. Lesart C: Der Rand bleibt, mit Grund und Träger.
2. **Verbraucher-Projekt ohne Herkunftszeile** (F-7, V-7): Der Tag in
   `iam/testing/open-iam-testing/verbraucher/src/test/kotlin/beispiel/Vertragsprobe.kt` zählt nie: Das Projekt
   `verbraucher` hat keine Zeile in der Herkunft, `make spec-abdeckung` meldet in jedem Lauf den Hinweis „Projekt
   verbraucher hat keine Zeile in der Herkunft, der Tag zaehlt nicht“. Lesart A: Eine Einheit gibt dem Projekt eine
   Herkunft, der Tag zählt. Lesart B: Der Tag entfällt, der Hinweis verschwindet, der Fall bleibt ohne Kennung im
   Kommentar. Lesart C: Der Hinweis bleibt als bekannter Zustand (`SPEC-545` nennt ihn); dann nennt die Spezifikation
   den Grund.

Der Architect wählt je Nummer vor dem ersten Eingriff (§3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Keine Änderung von Fällen oder Tags außerhalb von `Vertragsprobe.kt`, der Umlenkung zu `OWN-ADAPTER-06` und der zwei
  Fälle „POL CT 20 …“ — die Fälle der Module tragen die Slices der Nachtag-Reihe und
  [slice-441](../done/slice-441-raender-der-tags-von-api-testkit-und-keycloak-faellen-auf-die-festlegung-stellen.md).
- Keine Aufnahme der Ergebnisse von Integrations- und E2E-Fällen in die Matrix — das trägt
  [slice-432](../open/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).
- Kein strenger Modus und keine Formprüfung in `make gates` — die Entscheidung darüber folgt nach
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) der
  Closure des letzten Nachtag-Slice.
- Kein neues Gate — ein Rand des Werkzeugs bekommt ein Beispiel im Selbsttest (`make spec-abdeckung-selbsttest`), kein
  eigenes Target.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Entscheidung und Spezifikation: Je Nummer 1 und 2 steht die Wahl des Architects in §3 vor dem ersten Eingriff;
      wo sie das Verhalten des Werkzeugs ändert, steht die Festlegung in `spec/specification.md` (`SPEC-545` Anm. 12),
      ohne ADR und Slice im Text. Zustandsraum aus dem Wortlaut: Tabelle (am Zeilenanfang · eingerückt mit Leerzeichen ·
      eingerückt mit Tabulator · in einem Zitat) gegen Kennung (definiert · nicht definiert) und Tag (nennt die
      Kennung · nennt `SPEC-299`); Projekt (Zeile in der Herkunft · keine) gegen Tag (zählt · Hinweis).
- [ ] Werkzeug und Beispiele (nur bei Lesart A oder einer Herkunftszeile): `tools/repo/spec-abdeckung.sh` und
      `make spec-abdeckung-selbsttest` tragen je Stand des Zustandsraums ein Beispiel, jede Mutation der Liste färbt
      eines rot; `make spec-abdeckung` endet mit Exit 0, die Matrix führt `OWN-ADAPTER-06` mit seinen Fällen oder der
      Hinweis zum Verbraucher-Projekt ist weg (nach Entscheidung).
- [ ] Sensor-Beschreibung und Index: `harness/sensors/spec-abdeckung.md` und die Zeile in `harness/README.md`
      §Sensors folgen dem gebauten Stand im selben Commit (`AGENTS.md` §4); jede Zahl der Zeile hält ein Lauf.
- [ ] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-545` Anm. 12, `SPEC-299` Nr. 5, Historie) | update | Festlegung zur eingerückten Tabelle und zur Herkunft, soweit der Architect sie wählt |
| `tools/repo/spec-abdeckung.sh` | update (bedingt) | Erkennung der Tabellenzeile (Lesart A) |
| `tools/repo/spec-abdeckung-selbsttest.sh` | update (bedingt) | Beispiel je Stand des Zustandsraums |
| `harness/sensors/spec-abdeckung.md`, `harness/README.md` | update (bedingt) | Beschreibung und Zeile folgen dem gebauten Stand |
| `iam/testing/open-iam-testing/src/test/kotlin/` (`ContractGateTest`) und `iam/testing/open-iam-testing/verbraucher/src/test/kotlin/beispiel/Vertragsprobe.kt` | update (bedingt) | Tag `OWN-ADAPTER-06` statt der Umlenkung; Tag des Verbraucher-Falls nach der Wahl |
| `blf/core/blf-security/src/test/` (`SecurityTest`, die zwei Fälle „POL CT 20 …“) | update (bedingt) | Tag `POL-CT-20` nach der Wahl zu Nr. 1 |
| `docs/developer/spec-abdeckung.md`, `docs/developer/` (Anleitung zur Matrix) | update | Matrix nach `make spec-abdeckung`; Anleitung, wo sie die Form nennt |
| `stempel/` | update | Stempel, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Vor dem ersten Eingriff** (Reihenfolge): (1) Der Implementer liest `SPEC-545` Anm. 12, `SPEC-299` Nr. 5,
`tools/repo/spec-abdeckung.sh` (Erkennung der Tabellenzeile) und den Abschnitt „Art und Ergebnis“ der Sensor-Datei und
schreibt Zustandsraum und Satztabelle der zitierten Sätze. (2) Der Architect wählt je Nummer die Lesart. (3) Erst dann
entstehen Änderungen. Die Gate-Kosten: Eine Änderung unter `tools/repo/` ändert die Stempel der Fixture-Einheit des
Werkzeugs, nicht die der Test-Einheiten.

**Mutationsläufe (geplant, vor dem Review nach dem letzten Beispiel):** Je Stand des Zustandsraums eine Mutation der
Erkennung (nur Zeilenanfang · jedes Leerzeichen · nur Leerzeichen, kein Tabulator) mit dem Beispiel, das rot wird;
Wegwerfbaum (`AGENTS.md` §6), jeder Lauf unter `systemd-run --user --scope -q -p MemoryMax=8G` mit `timeout`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-424](../done/slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md)
liegt in `done/` und gemergt auf `main`; kein Slice in `in-progress/` ändert `tools/repo/spec-abdeckung.sh` (bei
Konflikt mit
[slice-432](../open/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md) läuft zuerst dessen
Closure, weil beide das Werkzeug ändern).

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Satztabelle hat mehr als rund 30 Zeilen; dann teilt der Planner nach Nummer.
- `in-progress` → `open` (blockiert): slice-432 ändert die Erkennung der Tabellenzeile in einem Lauf, der nicht
  endet; dann wartet Nr. 1 dort.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Erkennung eingerückter Tabellen liest Zeilen, die keine Tabelle der Spezifikation sind (Beispiele in Codeblöcken
  und Zitaten); der Selbsttest bekommt dafür ein Gegenbeispiel, sonst zählt die Matrix Kennungen aus einem Beispiel.
- Der Eingang der Fixture-Einheit des Werkzeugs ändert sich; `make gates` fährt sie und schreibt ihren Stempel.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Offen bis zur Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-13 gesichtet. Treffer:
`BEO-ALL/katalog-kennung-der-ersten-spalte-gilt-als-tag-kennung` — der Gegenfall zu Nr. 1: die Kennung steht in der
ersten Spalte einer eingerückten Tabelle.

Alle berührten Sub-Areas GF.
