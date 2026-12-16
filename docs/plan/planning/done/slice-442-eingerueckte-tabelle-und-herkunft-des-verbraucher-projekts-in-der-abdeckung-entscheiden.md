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
Untergrenze wie [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).

**Bezug:** [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5 ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität). Keine neue Anforderung des
Lastenhefts.

**Berührte Spec-Stellen:** `SPEC-545` Anm. 12 Nr. 1 a), Nr. 2 a) und Nr. 6 · `SPEC-299` Nr. 5 (`OWN-ADAPTER-06`) ·
`SPEC-382` Nr. 3 und `SPEC-393` für die Unit-Teilnachweise, `SPEC-382` Nr. 8 für deren Grenze · `SPEC-513` Anm. 6
und `SPEC-537` Anm. 8 Nr. 3 als Grundlage der Herkunft.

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
   (Review und Verifikation von slice-418, F-8, V-5). Die beiden Fälle belegen die Teilzusagen aus `SPEC-393` und
   `SPEC-382` Nr. 3. Den vollständigen Katalogfall führt §7 mit seinem Folge-Slice.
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
  [slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).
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

- [x] Entscheidung und Spezifikation: Die Wahl des Architects steht für beide Fragen vor der Umsetzung in §3.
      `SPEC-545` Anm. 12 nennt die Tabellenformen und die Herkunftsgrenze ohne ADR- und Slice-Verweise.
- [x] Werkzeug und Beispiele: `make spec-abdeckung-selbsttest` deckt die Fälle der Satztabelle in §3 ab. Jede
      Mutation der Liste färbt ein Beispiel rot. `make spec-abdeckung` endet mit Exit 0. Die Fallliste weist die
      betroffenen Unit-Fälle für `OWN-ADAPTER-06`, `SPEC-393` und `SPEC-382` Nr. 3 aus. `POL-CT-20` bleibt ohne
      Matrixzeile, der Rest steht in §7. Die IAM-Verbraucher-Probe bleibt im Testaufbau und ihr Herkunftshinweis
      entfällt mit ihrem Tag.
- [x] Sensor-Beschreibung und Index: `harness/sensors/spec-abdeckung.md` und die Zeile in `harness/README.md`
      §Sensors folgen dem gebauten Stand im selben Commit (`AGENTS.md` §4); jede Zahl der Zeile hält ein Lauf.
- [x] `make gates` grün; ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die
      bestehenden E2E-Targets nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-545` Anm. 12, Historie) | update | Tabellenform und Herkunftsgrenze |
| `tools/repo/spec-abdeckung.sh` | update | Kennungen aus eingerückten Tabellen |
| `tools/repo/spec-abdeckung-selbsttest.sh` und `tools/repo/spec-abdeckung/` | update | Sollbeispiele und Mutationen |
| `harness/sensors/spec-abdeckung.md`, `harness/README.md` | update | Beschreibung und Zeile folgen dem gebauten Stand |
| `iam/testing/open-iam-testing/src/test/kotlin/` (`ContractGateTest`) | update | Tag `OWN-ADAPTER-06` an der Prüfung der Ergebnisdatei |
| `iam/testing/open-iam-testing/verbraucher/src/test/kotlin/beispiel/Vertragsprobe.kt` | update | KDoc nennt den Vertragsfall im Fließtext |
| `blf/core/blf-security/src/test/` (`SecurityTest`, die zwei Fälle „POL CT 20 …“) | update | Unit-Teilnachweise `SPEC-393` und `SPEC-382` Nr. 3 |
| `docs/developer/spec-abdeckung.md`, `docs/developer/` (Anleitung zur Matrix) | update | Matrix nach `make spec-abdeckung` und Anleitung, soweit sie die Regeln beschreibt |
| `stempel/` | update | Vom Testlauf beobachtete Stempel der betroffenen Einheiten (`AGENTS.md` §3.8) |

### Entscheidung des Architects vor der Umsetzung

1. **Lesart A, führende horizontale Einrückung zulassen.** Die Matrix-Entscheidung (Nr. 1 b)) und `SPEC-545`
   Anm. 12 Nr. 1 a) bestimmen die Kennung anhand der ersten Spalte einer Tabelle. `OWN-ADAPTER-06` in `SPEC-299`
   Nr. 5 und `POL-CT-20` in `SPEC-382` Nr. 8 stehen in regulären Tabellen innerhalb von Listenpunkten. Beide
   verwenden drei führende Leerzeichen. Derselbe Tabellenaufbau trägt die übrigen `OWN-ADAPTER`- und `POL-CT`-Kennungen
   sowie weitere Kataloge. Das Werkzeug erkennt die erste Spalte am Zeilenanfang und nach führenden Leerzeichen
   oder Tabulatoren. Die Kennung kann in einem Code-Span stehen. Tabellenzeilen in Zitaten und umzäunten Codeblöcken
   definieren keine Kennung. `SPEC-545` Anm. 12 Nr. 6 nennt die zeilenweise Textform als Grenze der Erkennung. Die
   Kataloge behalten ihre Zuordnung zu den Listenpunkten.
   [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
2. **Lesart B, KDoc des Verbraucher-Beispiels als Fließtext.** Das Beispiel unter `verbraucher/src/test` wird in den
   separaten Gradle-Build `eigener-adapter` kopiert. Dessen Testlauf ist Voraussetzung für den Test-Task des jeweiligen
   Testkits. Der Test-Task von `open-iam-testing` prüft in `ContractGateTest` den Eintrag `OWN-ADAPTER-06 SRC-CT-03`
   der vom Verbraucher geschriebenen Ergebnisdatei. Dieser Fall trägt den Tag `@spec OWN-ADAPTER-06`. Die Herkunft
   nennt die gemessene Einheit des Testkits. Die Matrix-Entscheidung führt die Verbraucher-Beispiele als Ausnahme bei
   der Herkunft und bindet die Matrix an die vorhandenen Ergebnisse (Nr. 3 a) und e)). `SPEC-545` Anm. 12 Nr. 2 a)
   benennt diese Grenze für die beiden externen Verbraucher-Beispiele. Der Hinweis bleibt für einen getaggten
   Unit-Fall wirksam, dessen Projekt in der Herkunft fehlt. Der Nachweis des eigenen Adapters nach `SPEC-299` Nr. 5
   wird durch den Verbraucher-Lauf und seine Ergebnisdatei erbracht.
   [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
   [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)

Die Auslegung folgt den bestehenden Entscheidungen über Kennungen, Testkit-Einheiten und die Herkunft ihrer
Messungen. Eine Folge-ADR ist entbehrlich. Der Selbsttest der Matrix ist nach `SPEC-545` Anm. 12 Nr. 5 stempelfrei.
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)

| Stelle und Eingabe | Beobachtbares Ergebnis |
|---|---|
| Tabellenzeile am Zeilenanfang oder eingerückt mit Leerzeichen, Tabulatoren oder beiden; gültige erste Spalte, Tag nennt sie | Kennung definiert, Fall und Matrixzeile für diese Kennung |
| Gültige erste Spalte; Tag nennt `SPEC-299` und führt die Katalog-Kennung im Freitext | Fall und Matrixzeile für `SPEC-299`; Freitext in der Fallliste |
| Kennung steht ausschließlich in einem Zitat oder umzäunten Codeblock oder kommt in keiner Tabelle vor; Tag nennt sie | Befund `nicht-definiert`, Exit 1 |
| Zaunöffnung direkt nach geordnetem oder ungeordnetem Listenmarker mit horizontalem Abstand | Kennungen im Zaun sind undefiniert; die echte Tabelle nach der Schließmarke definiert ihre Kennung |
| Zaunmarke mit Listenmarker, fremdem Zeichen, zu wenig Zeichen oder Textrest in einem aktiven Zaun | Der Zaun bleibt aktiv, bis eine reine, passende Schließmarke folgt |
| Nummernähnlicher Text ohne horizontalen Abstand oder mit mehr als neun Ziffern vor der Zaunmarke | Der Text öffnet keinen Zaun; die folgende Tabelle definiert ihre Kennung |
| Unit-Projekt hat eine Herkunftszeile mit `PASS`; Fall hat einen gültigen Tag | Fall zählt für die getaggte Kennung |
| Unit-Projekt hat keine Herkunftszeile; Fall hat einen gültigen Tag | Hinweis; Fall fehlt in Fallliste und Matrix |
| Unit-Projekt hat keine Herkunftszeile; Fall führt die Kennung im Fließtext ohne Tag | Fall fehlt in Fallliste und Matrix; kein Herkunftshinweis für diesen Fall |

**Mutationsläufe (geplant, vor dem Review nach dem letzten Beispiel):** Erkennung nur am Zeilenanfang, Erkennung
mit Leerzeichen ohne Tabulator, Zulassen eines Zitats und Übergehen des Codezauns färben je ein Beispiel rot. Der
Selbsttest prüft weiter den Hinweis für einen getaggten Fall ohne Herkunft. Der Lauf findet im Wegwerfbaum statt
(`AGENTS.md` §6), mit `timeout` und Speicherdeckel (`systemd-run --user --scope -q -p MemoryMax=8G`).

### Ist-Abgleich des Implementers

| Datei | Fälle im Bestand | Erwartete Kennung an den betroffenen Fällen |
|---|---|---|
| `iam/testing/open-iam-testing/src/test/kotlin/io/github/pt9912/openiam/iam/testing/ContractGateTest.kt` | 5 | `OWN-ADAPTER-06` am Fall der Ergebnisdatei |
| `iam/testing/open-iam-testing/verbraucher/src/test/kotlin/beispiel/Vertragsprobe.kt` | 1 | `OWN-ADAPTER-06` als Fließtext im KDoc |
| `blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/SecurityTest.kt` | 18 | `SPEC-393` am Zeitbudget, `SPEC-382` Nr. 3 an Ausfall und Wiederkehr |

Der Sollvergleich der Fallliste hält je Einrückung die Katalog-Kennung und für den Abschnittstag die Kennung
`SPEC-299` mit dem Katalog im Freitext. Die Matrix bestätigt die getrennten Zeilen. Der Gegenfall enthält
zitierte Zeilen sowie Beispiele in Zäunen aus Backticks und Tilden. Die Herkunftsprobe enthält einen getaggten
Fall mit Herkunft sowie je einen Fall ohne Herkunft, mit Tag und mit Fließtext. Der Selbsttest vergleicht dafür
auch die negativen Ausgaben für Matrix und Herkunftshinweis.

Der externe Verbraucher prüft weiter das Boundary-Kriterium „eigener Adapter“ aus
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität). Die zwei Ausgänge der
Vertragsprobe stehen in ihrem Testaufbau. Breaking-Change-Freigabe, Port-Sichtbarkeit und weitere Port-Verträge
bleiben bei den vorhandenen Contract- und ABI-Prüfungen. Dieser Diff berührt keinen der Auslöser in
`SPEC-542` Anm. 10 Nr. 7.

### Nacharbeit aus dem Review

- F-1: Der direkte Rollen-Warteschritt belegt bei unverbrauchtem Budget 1000 ms und die Abweisung des Timeouts
  als `POLICY_UNAVAILABLE` (`SPEC-393`). Die zweite Probe belegt bei werfendem, blockierendem oder `null`
  lieferndem Provider die Abweisung vor Policy-Port und Lesesicht und die frische Abfrage mit Wiederkehr
  (`SPEC-382` Nr. 3). Das Ergebnis nach Wiederkehr stammt von einem synthetischen Policy-Port. Der volle
  Katalogfall verlangt die konkrete Policy-Umsetzung im Autorisierungsschritt sowie die Beobachtung an den
  Schreib- und Audit-Grenzen der Operation. Diese Träger liegen außerhalb der beiden Unit-Fälle. §7 hält den
  verbleibenden Vertragsnachweis mit seinem Folge-Slice fest.
- F-2: Die Spezifikationsdateien auf `bf7a596bf` enthalten eingerückte freistehende Backtick-Zäune. Die Probe
  ergänzt die direkte Öffnung an einem Aufzählungsmarker oder einer Nummer mit Punkt oder Klammer. Der
  Zeilenleser wertet Listenmarker bei der Öffnung aus. Im aktiven Zaun sind eine kürzere oder fremde Marke,
  eine Marke nach einem Listenmarker und eine Schließmarke mit Textrest Code. Mutationen der Öffnung und der
  Schließbedingungen müssen je eine Probe rot machen. Eine echte Tabelle nach dem Zaun hält dessen Ende.
- F-3: Die Entwickleranleitung benennt die KDoc-Form allein an der IAM-Verbraucher-Probe.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`open` → `next` → `in-progress`):
[slice-424](../done/slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md)
liegt in `done/` und gemergt auf `main`; kein Slice in `in-progress/` ändert `tools/repo/spec-abdeckung.sh` (bei
Konflikt mit
[slice-432](../in-progress/slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md) läuft zuerst dessen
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
- Geänderte Kommentare sind Eingänge der betroffenen Test-Einheiten. Der Testlauf schreibt ihre Stempel nach einem
  beobachteten `PASS`.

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

- **Was hat funktioniert.** Der Tabellenleser erfasst `OWN-ADAPTER-06` aus der eingerückten Tabelle. Der Unit-Fall
  des IAM-Testkits beobachtet die Ergebnisdatei der externen Verbraucher-Probe. Die Probe behält ihre Kennung im
  KDoc-Fließtext und erzeugt keinen Herkunftshinweis. Die [Entwickleranleitung](../../../developer/bauen-und-testen.md)
  beschreibt die Tabellenform und die Herkunft genau für diese Probe.
- **Was ging anders als geplant.** Das Review fand zwei zu breite Tags (`POL-CT-20`) und einen Codezaun direkt an
  einem Listenmarker, an dem der Leser Code für eine Tabelle hielt. Der Hinweis zum KDoc-Fließtext war weiter gefasst
  als der Aufbau. Die Nacharbeit stellt die Unit-Tags auf `SPEC-393` und `SPEC-382` Nr. 3, ergänzt Zaunproben und
  präzisiert die Entwickleranleitung. `POL-CT-20` hat noch keine Zeile in der Abdeckungsmatrix.
- **Review und Verifikation.** Die unabhängige Nachschau schließt F-1 bis F-3 am Implementer-Stand `302b01664`.
  Die Verifikation bestätigt Entscheidung, Implementierung und Matrix auf diesem Stand. Validator n/a, weil die
  Lieferung den internen Matrix-Sensor betrifft. [Erstbericht](../../../reviews/2026-12-14-slice-442-review.md),
  [Nachschau](../../../reviews/2026-12-14-slice-442-review-nachschau.md),
  [Verifikation](../../../reviews/2026-12-14-slice-442-verifikation.md)
- **Sensor-Belege.** Auf `302b01664` endeten `make gates`, `make spec-abdeckung` und `make spec-abdeckung-selbsttest`
  mit Exit 0. Die Verifikation bestätigte Fallliste und Matrix bytegleich und `make umzugsbilanz` ohne Befunde.
  `make stempel-check` meldete alle Integrations- und Generator-Stempel gültig. Der geprüfte Diff enthält keinen
  Auslöser nach `SPEC-542` Anm. 10 Nr. 7. `make gates -j2` auf `main` endete auf `f42424fcd` mit Exit 0.
- **Belegstände auf `main`.** Die Korrektur der Lifecycle-Commit-Nachrichten ließ die Dateibäume unverändert.
  `9bbf082c3` entspricht dem geprüften Implementer-Stand `302b01664`, `173bed382` dem Integrationslauf auf
  `bf7a596bf` und `a267612d8` dem Gate-Stand `f42424fcd`. Zwischen den jeweiligen Paaren änderte sich keine Datei.
- **Steering-Loop-Eintrag, geschärfte Prüfform.** Der Selbsttest einer Änderung am Tabellenleser prüft die genaue
  Befundmenge und den Eintrag für die echte Tabelle nach einem Codezaun am Listenmarker. Eine falsch erkannte Codezeile
  und eine falsch verworfene Tabellenzeile können im selben Lauf denselben Exit liefern. Die Probe
  `codezaun_am_listenmarker` prüft deshalb auch die Falllisten- und Matrixzeile für die echte Tabelle.
  Auslöser `BEO-ALL/waechter-zusage-gilt-am-rand-nicht`.
- **Beobachtungs-Register.** Je ein Beleg `evidence/slice-442.md` zu
  `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft`, `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` und
  `BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle`. Die Erkennung eingerückter Tabellen schließt den Gegenfall
  aus `slice-424` zu `BEO-ALL/katalog-kennung-der-ersten-spalte-gilt-als-tag-kennung`. Die drei Paarungen prüft
  die Wellen-Closure.
- **Folge-Slice.** [slice-161](../open/slice-161-pol-ct-06-entscheidende-handlung-ueber-den-autorisierungsschritt.md)
  übernimmt `POL-CT-20` im gemeinsamen Aufbau mit `POL-CT-06`. Der vollständige Nachweis verlangt den echten
  Autorisierungsschritt mit der ausgelieferten Policy und kontrolliertem `SystemRoleProvider`. Für die gewöhnliche
  und die vorbehaltene Aktion lautet das Ergebnis bei Ausnahme, Zeitüberschreitung oder fehlender Rollenmenge
  `POLICY_UNAVAILABLE`, ohne Portaufruf, Schreibwirkung oder Audit-Ereignis. Nach Wiederkehr mit
  `security-officer` ergibt die konkrete Policy für beide Aktionen `ALLOW`.
- **Risiken aus §6.**
  1. Code und Zitate liefern scheinbare Tabellenkennungen: **entfallen**. Die Leserregeln und roten Gegenproben
     halten den Ausschluss in den vereinbarten Zeilenformen. F-2 und sein Ausgang stehen in der Nachschau.
  2. Geänderte Kommentare machen Stempel ungültig: **entfallen**. Die Läufe beobachteten `PASS` für die geänderten
     Eingänge und schrieben ihre Stempel. Die Verifikation bestätigte die Stempel am geprüften Stand.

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
