# Slice slice-405: Umzugsbilanz als Gate

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md) (das Gate, `Accepted`) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (§Übergang: die Umzüge, die das Gate
bilanziert) ·
[LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen) (Audit, Outbox,
Prozessstatus: die Teilzusicherungen, die beim Umzug wegfielen) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) (Gegenprobe „ein entferntes
Szenario lässt das Gate fehlschlagen“, hier für jeden Fall) ·
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
(allein die Form der Durchsetzung: Negativfixtures, Blockade vor dem Hauptzweig). Geprüft: Die Anforderung von
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) nennt
Abhängigkeiten und Zyklen nach
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), nicht
Testfälle; den Gegenstand des Gates sagt keine `LH-*` zu. Die neue ADR (§3, Schritt 0) nennt diese Bezüge.

**Berührte Spec-Stellen:** `SPEC-544` mit Anm. 11 in §7 und `SPEC-513` Anm. 6 Nr. 1 (Fixture-Satz
`fixtures-umzugsbilanz`), beide nach dem `Schärft:` von [ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md) vom
Architect geschrieben · `SPEC-513` Anm. 6 Nr. 3 (Eingänge des Satzes mit Dateinamen) zieht der Slice nach (§3) ·
gelesen: `SPEC-081` (Bericht), `SPEC-121` Nr. 4 (Exit-Codes).

**Verantwortlich:** Claude (Zweig `slice-405`).

**Autor:** Claude (Planner). **Datum:** 2026-12-12.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Ein Testfall verschwindet nicht mehr unbilanziert. `make umzugsbilanz` in `make gates` weist jeden
`@Test`, `@TestFactory` und `@ParameterizedTest` ab, der gegenüber der Basis wegfällt oder den Quellsatz wechselt und
nicht in einer Tabelle „Fall → Ziel“ in §3 eines Slice-Plans im Diff steht, mit auflösendem Ziel und auflösender
Spalte „Rest gehalten von“. `make umzugsbilanz-fixtures` hält das Verhalten an Beispielen mit Stempel nach
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

Anlass ist `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (Register, Belege `slice-145`, `slice-385`, `slice-388`,
`slice-399`; `slice-393` bringt den fünften): In jedem Fall fiel beim Umzug eine Zusicherung weg, und erst das Review
fand es. Drei Formen: der Fall ohne Nachfolger gelöscht; der neue Fall hält nur einen Teil (das Urteil statt Audit,
Outbox oder Auftrag); der Fall einem Träger zugeschrieben, der ihn nach seinem §1 nicht aufnehmen kann. Die erste prüft
das Gate ganz, die dritte bis zur Nennung im Plan des Trägers, die zweite allein in der Form der Tabelle; was dort nur
das Review kann, steht als Grenze in der Sensor-Beschreibung
`harness/sensors/umzugsbilanz.md`.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Werkzeug, das Teilzusicherungen erkennt (Vergleich der Assertions alter und neuer Fälle) — ob zwei Fälle
  dasselbe halten, ist eine Bedeutungsfrage; ein Textvergleich der Assertions meldet jede Umformulierung und übersieht
  eine gleich lautende Prüfung auf einem anderen Stand. Das Gate erzwingt die Spalte „Rest gehalten von“, das Review
  liest sie.
- Keine Prüfung, ob der Träger den Fall nach seinem §1 aufnehmen darf — §1 ist Prosa mit Begründungen; das Gate prüft,
  dass der Fall wortgleich in §3 des Trägers steht und der Träger nicht in `done/` liegt, das Review den Rest.
- Keine Mutationsprobe der Zielfälle (rot unter dem Fehler, den der alte Fall fand) — eigener Vorgang je Umzug-Slice
  nach dessen DoD; als Gate bräuchte sie Gradle und die Testumgebung des alten Falls.
- Kein Umschreiben der Tabellen in `done/`-Slices und kein Nachbilanzieren vergangener Umzüge — die Basis ist der
  Zweigpunkt, ein abgeschlossener Umzug liegt vor ihr; die Lücken der Belege sind behoben (Register).
- Kein Umbau der Pläne laufender Slices (`slice-392`, `slice-393`) in diesem Slice — sie gehören ihren Läufen; wie mit
  ihrem Bestand umgegangen wird, entscheidet der Mensch vor dem Start (§4).
- Keine Fälle außerhalb von Kotlin und Java und keine anderen Annotationen (`@RepeatedTest`, `@TestTemplate`,
  Kotest) — der Bestand nutzt allein die drei genannten; eine weitere nimmt die ADR in die geschlossene Menge auf.
- Keine Änderung an `make test`, an den Stempeln der Test-Einheiten oder am Pre-Push-Hook — das Gate liest Quelltext
  und git, es fährt keinen Test; der Hook verlangt den Nachweis von `make gates` schon, und damit dieses Gate.
- Keine Fälle unter `@Nested`-Klassen — der Bestand hat keine; die ADR legt fest, dass eine solche Klasse Exit 2
  ergibt, bis eine Folge-Entscheidung ihre Kennung festlegt.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] `make umzugsbilanz` in `make gates` nach dem neuen `SPEC`-Eintrag (Schärft der ADR aus §3, Schritt 0):
      Basis, Erkennung der Fälle, Form der Tabelle, Auflösung von Ziel und Rest, Exit 0/1/2 nach `SPEC-121` Nr. 4,
      Bericht nach `SPEC-081` (stdout je Befund `pfad: fall: grund`, JSON und JUnit XML unter
      `build/reports/umzugsbilanz/`). Der Bestand ist vor dem ersten Code gemessen (§3, Messung), die Entscheidung des
      Menschen über roten Bestand (§4) ist umgesetzt.
- [x] `make umzugsbilanz-fixtures` als Fixture-Satz `fixtures-umzugsbilanz` mit Stempel
      ([ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), `SPEC-513`), in der Ordnung von
      `make stempel-check`. Die Beispiele decken die Matrix unten; jedes rote Beispiel nennt seinen erwarteten Befund,
      und eine Mutation im eigenen Arbeitsbaum des committeten Stands (`AGENTS.md` §6) — Prüfung auf das Ziel, auf den
      Träger, auf die verbotenen Wörter und auf den Quellsatz je einzeln entfernt — macht den Satz rot (Exit 1 oder 2
      mit dem fehlenden Befund). Satztabelle des neuen `SPEC`-Eintrags: jeder Satz mit Zelle und Beispiel, Probe mit
      Träger oder Ausnahme mit Grund.
- [x] Sensor-Beschreibung `harness/sensors/umzugsbilanz.md`
      (Vertrag, Beispiele, Grenze mit dem, was allein das Review kann), Zeilen beider Targets in `harness/README.md`
      §Sensors im selben Commit wie das Target (`AGENTS.md` §4), Hilfetexte in `repo.mk`; die Form der Tabelle steht in
      `.claude/commands/implement-slice.md` dort, wo ein Umzug seinen Plan schreibt.
- [x] `make gates` grün.
- [x] Die Closure fährt `make durchstich`, `make durchstich-keycloak` und `make durchstich-ganzer-weg` nacheinander
      auf dem Stand, der nach `main` geht (Diff außerhalb der Ausnahmen: `tools/repo/`, `repo.mk`); Exit und Commit in
      §7. Dazu belegt sie, dass `make stempel-check` keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      nennt.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; Ausgang von `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` auf
      `verkörpert` mit Zielort `make umzugsbilanz` und Herkunfts-Anker `seit slice-405`.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

**Zustandsraum der Beispiele** (aus dem Wortlaut des Auftrags; der `SPEC`-Eintrag schärft ihn, die Satztabelle hält
beide gleich). Eingänge und ihre Stände:

| Eingang | Stände |
|---|---|
| Fall gegenüber der Basis | unverändert · weggefallen · Quellsatz gewechselt (gleiche Kennung in anderem `src/<satz>` oder Projekt) · an einem von zwei Orten weggefallen, am anderen geblieben · innerhalb des Quellsatzes verschoben (Paket oder Datei) · neu |
| Tabelle „Fall → Ziel“ | fehlt · Plan im Diff ohne Zeile für den Fall · Zeile vorhanden · Zeile in einem Plan außerhalb des Diffs · Zeile außerhalb von §3 |
| Ziel | Testmethode gleichen Namens im Arbeitsbaum · Testmethode genannten Namens · genannte Methode fehlt · genannte Methode ohne Test-Annotation · Träger in `open/`, `next/` oder `in-progress/`, Fall wortgleich in §3 · Träger nennt den Fall nicht oder nicht wortgleich · Träger in `done/` · Träger existiert nicht · Träger ist der Plan der Zeile · *Gegenstand entfällt* mit Link auf eine ADR, der auflöst · *Gegenstand entfällt* mit Link, der nicht auflöst · mehr als eine Angabe |
| Rest gehalten von | jeder Eintrag löst auf (Testmethode oder Träger wie beim Ziel) · ein Eintrag löst nicht auf · „hält keiner“ oder „kein Fall“ (auch in Groß- und Kleinschreibung) · leer · die feste Aussage, dass das Ziel alles hält · `—` bei *Gegenstand entfällt* |
| Basis | Zweig (`git merge-base HEAD <Referenz>`) · `main` mit Vorgänger (`HEAD^1`) · `main` ohne Vorgänger · `main` fehlt, `origin/main` vorhanden · beide fehlen · kein gemeinsamer Vorfahr · flacher Klon, dem die Basis fehlt · `git` antwortet auf `--is-shallow-repository` weder `true` noch `false` |
| Quelltext | lesbar · Klassenkopf mit Konstruktor-Parametern · Fall-Annotation ohne erkennbare Methode · Klasse unter `@Nested` |

Rangfolge: Exit 2 (Prüfaufbau ungültig: Basis nicht bestimmbar, `main` und `origin/main` fehlen, flacher Klon ohne
Basis, Fall nicht lesbar, `@Nested`) vor Exit 1
(Befund) vor Exit 0; ein Lauf mit Befund und ungültigem Aufbau endet mit 2 und nennt beide. Unter den Befunden einer
Zeile nennt das Gate jeden, nicht nur den ersten. Paare, die die Fälle tragen müssen: weggefallen × Tabelle fehlt;
weggefallen × Ziel fehlt; weggefallen × Träger nennt nicht; Quellsatz gewechselt × Zeile vorhanden × Rest verboten;
Quellsatz gewechselt × Ziel gleichen Namens × Rest löst auf (grün); innerhalb des Quellsatzes verschoben × keine
Tabelle (grün); Basis `main` mit Vorgänger × weggefallen ohne Tabelle (rot); Basis `main` ohne Vorgänger (grün, nichts
zu prüfen); Zeile außerhalb von §3 × sonst gültig (rot); an einem von zwei Orten weggefallen × keine Tabelle (rot);
*Gegenstand entfällt* × ADR löst auf × Rest `—` (grün, Hinweis); *Gegenstand entfällt* × Link löst nicht auf (rot);
`Ziel hält alles` (grün, Hinweis); `main` fehlt × `origin/main` vorhanden × weggefallen ohne Tabelle (rot, Basis aus
`origin/main`); beide fehlen (Exit 2); flacher Klon ohne Basis (Exit 2). Mindestens diese Beispiele: gelöschter Fall
ohne Tabelle, Ziel existiert nicht, Träger nennt den Fall nicht, verbotenes „hält keiner“, grüner Umzug,
Quellsatzwechsel.

**Satztabelle** (`SPEC-544` Anm. 11; der Implementer trägt je Zeile die Kennung des Beispiels oder der Probe ein; die
Beispiele sind die Funktionen `b_<name>` in `tools/repo/umzugsbilanz/fixtures/beispiele.sh`):

| Satz | Zellen des Zustandsraums | Ausgang | Beispiel oder Probe |
|---|---|---|---|
| Nr. 1 Basis | Basis, jeder Stand | je Stand ein Beispiel | Zweig: alle `b_*` auf `arbeit`; `b_main_mit_vorgaenger`, `b_main_nach_merge`, `b_main_ohne_vorgaenger`, `b_origin_main`, `b_keine_referenz`, `b_kein_vorfahr`, `b_flacher_klon`, `b_flach_unbekannt` |
| Nr. 2 Fall und Ort | Fall, jeder Stand; Quelltext | je Stand ein Beispiel; `@Nested` und Annotation ohne Methode Exit 2 | `b_unveraendert`, `b_wegfall_ohne_tabelle`, `b_wechsel_ohne_zeile`, `b_wechsel_gruen`, `b_zwei_orte`, `b_verschoben_im_ort`, `b_neu`, `b_konstruktor`; `b_nested_und_befund`, `b_quelltext_unlesbar` |
| Nr. 3 Tabelle | Tabelle, Ziel, Rest, jeder Stand | je Stand ein Beispiel; jeder Grund mindestens eines (Nr. 8) | Matrix in §3 |
| Nr. 4 Hinweise | `Ziel hält alles`; *Gegenstand entfällt* | Beispiel mit Hinweis bei Exit 0 | `b_ziel_haelt_alles`, `b_gegenstand_entfaellt`; Hinweis einer Zeile ohne Bilanzpflicht: `b_plan_ohne_zeile` |
| Nr. 5 Keine Ausnahme | — | Ausnahme: Abwesenheit einer Konfiguration; hält das Review | Ausnahme: das Skript liest keine Konfiguration und kennt keine Option außer `--bericht` und `--gruende` |
| Nr. 6 Exit und Bericht | Rangfolge; zwei Befunde einer Zeile | Beispiel Exit 2 mit Befund; Beispiel mit zwei Befunden; JSON und JUnit XML | `b_nested_und_befund` (Exit 2 mit Befund), `b_zwei_befunde_einer_zeile` (JSON, XML), `b_git_scheitert` (git scheitert mitten im Lauf) |
| Nr. 7 Erkennung | Quelltext | Selbstprobe im Skript; Mutation der Erkennung ergibt Exit 2 | Selbstprobe in `tools/repo/umzugsbilanz.sh`, darin `Konstruktor.kt` mit Konstruktor-Parametern und innerer Klasse; `b_selbstprobe` |
| Nr. 8 Beispiele | jeder Grund | Lauf hält Gründe gegen Beispiele; Mutationsprobe der Closure (DoD) | `tools/repo/umzugsbilanz-fixtures.sh` gegen `--gruende`; Mutationsprobe §7 |
| Nr. 9 Grenze | — | Ausnahme: Review, Sensor-Beschreibung | Ausnahme: `harness/sensors/umzugsbilanz.md` §Grenze |

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

**Schritt 0 — ADR, vor jedem Code.** Erledigt: [ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md) (`Accepted`),
Spezifikation `SPEC-544` Anm. 11. Was folgt, ist der Auftrag an den Architect vor der ADR; wo er abweicht, gelten
ADR und `SPEC-544`. Das Gate führt eine neue Fehlerklasse in `make gates` (ein Fall ohne Bilanz) und
einen neuen Prüfgegenstand (die Differenz gegen eine git-Basis statt des Stands allein); nach Baseline-Regelwerk
`modul-04-adrs.md` §Kernidee braucht das eine eigene ADR, ein Verweis auf
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) reicht nicht. Der Architect schreibt sie (Nummer aus dem
ADR-Index bei Anlage), mit mindestens drei Alternativen, etwa: Gate auf der Differenz (dieser Plan) · Pflichtspalte
allein im Review · Zählvergleich der Fälle je Modul ohne Zuordnung. Sie entscheidet mindestens:

1. **Basis.** Auf einem Zweig `git merge-base HEAD main`. Ist `HEAD` Vorfahr von `main` oder gleich (Lauf auf `main`),
   ist die Basis `HEAD^1`: für einen Merge der Stand vor ihm, für einen direkten Commit sein Vorgänger; ohne Vorgänger
   prüft das Gate nichts, Exit 0 mit Hinweis. Fehlt `main`, Exit 2. Verglichen wird die Basis mit dem Arbeitsbaum
   (verfolgte und nicht ignorierte Dateien), weil `make gates` den Arbeitsbaum nachweist, nicht `HEAD`.
2. **Fall und Ort.** Kennung eines Falls: Klassenname und Methodenname (in Backticks der Name ohne sie). Ort: Projekt
   und Quellsatz (`<projekt>/src/<satz>`). Weggefallen: die Kennung fehlt im Arbeitsbaum an jedem Ort. Quellsatz
   gewechselt: sie fehlt an einem Ort der Basis und steht an einem Ort, an dem sie in der Basis nicht stand.
   Verschiebung innerhalb eines Ortes (Paket, Datei) ist kein Umzug. Erkannt werden die drei Annotationen in
   `*.kt` und `*.java` unter `src/`; eine Annotation ohne erkennbare Methode oder eine `@Nested`-Klasse ergibt Exit 2.
3. **Tabelle.** Eine Tabelle unter einer Überschrift `### Fall → Ziel` in §3 eines Slice-Plans unter
   `docs/plan/planning/`, der sich zwischen Basis und Arbeitsbaum ändert. Kopfzeile genau
   `| Fall | Ziel | Rest gehalten von |`. Zelle `Fall`: `` `Klasse` „Methode“ ``. Zelle `Ziel`: ein Fall derselben Form,
   der im Arbeitsbaum als Testmethode mit einer der drei Annotationen steht, oder ein Link auf einen Slice-Plan in
   `open/`, `next/` oder `in-progress/`, in dessen §3 die Zelle `Fall` wortgleich steht. Zelle `Rest gehalten von`:
   eine oder mehrere Angaben derselben zwei Formen, durch `·` getrennt, jede auflösend, oder die feste Aussage
   `Ziel hält alles`; leer, „hält keiner“ und „kein Fall“ sind Befunde. Bestehende Tabellen anderer Form bleiben
   Prosa; ein Umzug ab der Closure schreibt diese Form zusätzlich oder statt ihrer.
4. **Exit und Bericht** nach `SPEC-121` Nr. 4 und `SPEC-081`; Rangfolge wie im Zustandsraum (§2).
5. **Grenze** — was die Sensor-Beschreibung als Sache des Reviews nennt: ob der Rest den Inhalt des alten Falls hält
   (Teilzusicherung), ob `Ziel hält alles` stimmt, ob der Träger den Fall nach seinem §1 aufnehmen kann, Fälle, die
   ihre Prüfung verlieren, ohne wegzufallen.

Der Mensch nimmt die ADR an. Danach schreibt der Architect den `SPEC`-Eintrag in §7 der Spezifikation nach ihrem
`Schärft:`; erst dann beginnt der Code.

**Messung des Bestands (vor dem Code, Planner, 2026-12-12).** Grobe Zählung mit `git grep` über die drei Annotationen
und den folgenden `fun` (Skript in der Wegwerfablage des Planners, kein Werkzeug des Slice): `main` (`7885c0968`) hat
1933 Fälle; fünf Kennungen stehen an zwei Orten (`ContractGateTest`), darum zählt der Ort mit. Gegen die Basis:
Zweig `slice-392` 9 weggefallen, Zweig `slice-393` 11 weggefallen; beide Pläne führen ihre Zuordnung in anderer Form
und wären unter dem Gate rot. Rückblick, je Merge gegen seinen ersten Vorgänger: `slice-385` nach `main` 67,
`slice-387` nach `main` 7, `slice-397` nach `main` 1 weggefallen; `main` mit `slice-399` in `slice-401` 119. `main`
selbst ist auf `7885c0968` gegen `HEAD^1` grün. Der Implementer wiederholt die Messung mit dem Werkzeug am Start und
nennt sie in §7.

**Beispiele je Zelle** (Matrix aus §2; Erwartung mit Spec-Stelle `SPEC-544` Anm. 11; Gründe nach Nr. 6 aus
`bash tools/repo/umzugsbilanz.sh --gruende`):

| Eingang | Stand | Beispiel | Erwartung (Nr.) |
|---|---|---|---|
| Fall | unverändert | `b_unveraendert` | Exit 0 (2) |
| Fall | weggefallen | `b_wegfall_ohne_tabelle` | Exit 1, `ohne-zeile`, Wegfall (2, 3 d)) |
| Fall | Quellsatz gewechselt | `b_wechsel_ohne_zeile`, `b_wechsel_gruen` | Exit 1 `ohne-zeile` mit Wechsel; mit Zeile Exit 0 (2) |
| Fall | an einem von zwei Orten weggefallen | `b_zwei_orte` | Exit 1, `ohne-zeile` (2) |
| Fall | innerhalb des Quellsatzes verschoben | `b_verschoben_im_ort` | Exit 0 (2) |
| Fall | neu | `b_neu` | Exit 0 (2) |
| Tabelle | fehlt | `b_wegfall_ohne_tabelle` | `ohne-zeile` (3 d)) |
| Tabelle | Plan im Diff ohne Zeile für den Fall | `b_plan_ohne_zeile` | `ohne-zeile` (3) |
| Tabelle | Zeile vorhanden | `b_wechsel_gruen`, `b_traeger_gruen` | Exit 0 (3) |
| Tabelle | Zeile in einem Plan außerhalb des Diffs | `b_plan_ausserhalb_des_diffs` | `ohne-zeile` (3) |
| Tabelle | Zeile außerhalb von §3; andere Kopfzeile | `b_zeile_ausserhalb_3`, `b_kopfzeile_anders` | `ohne-zeile` (3) |
| Ziel | Testmethode gleichen Namens | `b_wechsel_gruen` | Exit 0 (3 b)) |
| Ziel | Testmethode genannten Namens | `b_ziel_haelt_alles` | Exit 0 mit Hinweis (3 b), 4) |
| Ziel | genannte Methode fehlt; ohne Test-Annotation | `b_testmethode_fehlt_ohne_annotation` | `testmethode-fehlt`, `testmethode-ohne-annotation` (3 b), d)) |
| Ziel | Träger offen, anderer Plan als der der Zeile, Fall wortgleich in §3 | `b_traeger_gruen` | Exit 0 (3 b)) |
| Ziel | Träger nennt den Fall nicht wortgleich oder allein außerhalb von §3 | `b_traeger_nennt_nicht` | `traeger-nennt-nicht` (3 b)) |
| Ziel | Träger in `done/`; Träger existiert nicht | `b_traeger_abgeschlossen_und_fehlt` | `traeger-abgeschlossen`, `traeger-fehlt` (3 b)) |
| Ziel | Träger ist der Plan der Zeile, im Ziel und im Rest | `b_traeger_selbst` | `traeger-selbst`, `rest-unaufgeloest` (3 b), c), d)) |
| Ziel | *Gegenstand entfällt*, Link löst auf | `b_gegenstand_entfaellt` | Exit 0 mit Hinweis (3 b), 4) |
| Ziel | *Gegenstand entfällt*, Link löst nicht auf | `b_adr_fehlt` | `adr-fehlt` (3 b), d)) |
| Ziel | leer; ohne Angabe oder fremder Link; mehr als eine Angabe | `b_ziel_leer_form_mehrdeutig` | `ziel-leer`, `ziel-form`, `ziel-mehrdeutig` (3 b), d)) |
| Rest | jeder Eintrag löst auf (Testmethode · Träger) | `b_wechsel_gruen` | Exit 0 (3 c)) |
| Rest | ein Eintrag löst nicht auf; Entscheidung im Rest; leerer Eintrag | `b_rest_unaufgeloest` | `rest-unaufgeloest` (3 c), d)) |
| Rest | „hält keiner“, „KEIN FALL“; leer | `b_rest_leer_und_verboten` | `rest-verboten`, `rest-leer` (3 d)) |
| Rest | `Ziel hält alles` | `b_ziel_haelt_alles` | Hinweis, Exit 0 (4) |
| Rest | `—` bei *Gegenstand entfällt*; `—` ohne sie; anderes nach ihr | `b_gegenstand_entfaellt`; `b_rest_entfall` | Exit 0; `rest-entfall` (3 c)) |
| Basis | Zweig | alle `b_*` auf `arbeit` | Basis `git merge-base HEAD main` (1) |
| Basis | `main` mit Vorgänger (direkt, Merge) | `b_main_mit_vorgaenger`, `b_main_nach_merge` | Exit 1, Basis `HEAD^1` (1) |
| Basis | `main` ohne Vorgänger | `b_main_ohne_vorgaenger` | Exit 0 mit Hinweis (1) |
| Basis | `main` fehlt, `origin/main` vorhanden | `b_origin_main` | Exit 1, Referenz `origin/main` (1) |
| Basis | beide fehlen; kein gemeinsamer Vorfahr; flacher Klon | `b_keine_referenz`, `b_kein_vorfahr`, `b_flacher_klon` | Exit 2 (1) |
| Basis | `git` antwortet auf `--is-shallow-repository` weder `true` noch `false` | `b_flach_unbekannt` | Exit 2 (1) |
| Quelltext | `@Nested` neben einem Befund | `b_nested_und_befund` | Exit 2, beide genannt (2, 6) |
| Quelltext | Annotation ohne Methode; Fall ohne Klasse | `b_quelltext_unlesbar` | Exit 2, `methode-unerkannt`, `klasse-unerkannt` (2) |
| Quelltext | Klassenkopf mit `val`/`var` im primären Konstruktor; innere Klasse mit Konstruktor neben einer Methode gleichen Namens der äußeren | `b_konstruktor` | Exit 1, `ohne-zeile` für `Sub` „e1“, kein `klasse-unerkannt` (2) |
| Lauf | aus einem Unterverzeichnis; `git` scheitert | `b_unterverzeichnis`, `b_git_scheitert` | wie aus der Wurzel; Exit 2 (6) |

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md), ADR-Index | neu, update | Schritt 0 (Architect), erledigt |
| `spec/specification.md` §7 | update | `SPEC-544` Anm. 11 und `SPEC-513` Anm. 6 Nr. 1, mit Historie (Architect), erledigt |
| `spec/specification.md` §7, `SPEC-513` Anm. 6 Nr. 3 | update | Eingänge von `fixtures-umzugsbilanz` mit Dateinamen, mit Historienzeile |
| `tools/repo/umzugsbilanz.sh` | neu | Das Gate: Selbstprobe, Basis, Fälle beider Stände über `git grep`, Tabellen der Pläne im Diff, Auflösung, Bericht; bash, git, awk, sed, tr, sort, diff nach den Inventaren |
| `tools/repo/umzugsbilanz-fixtures.sh` | neu | Lauf der Beispiele als gestellte git-Repos in einem Wegwerfverzeichnis (wie `tools/repo/pre-push-probe.sh`), Vergleich von Exit und Befundmenge, Gründe gegen `--gruende` |
| `tools/repo/umzugsbilanz/fixtures/beispiele.sh` | neu | Die Beispiele mit ihren Sollbefunden; Quelltexte entstehen im Lauf, kein `*.kt` im Repo |
| `tools/repo/stempel.sh` | update | `fixtures-umzugsbilanz` in `SATZ_LAUF` und `SATZ_EINGANG` |
| `repo.mk` | update | `umzugsbilanz`, `umzugsbilanz-fixtures` in `GATE_CHECKS`, Ordnung vor `stempel-check` und nach `test` wie die übrigen Sätze |
| `stempel/fixtures-umzugsbilanz` | neu | Stempel des Laufs, nie von Hand (`AGENTS.md` §3.8) |
| `spec/specification.md` §7, `SPEC-544` Anm. 11 Nr. 2 und Nr. 3 b) | update | Nacharbeit des Reviews (F-3, F-2), mit Historienzeile |
| `stempel/test-*`, `stempel/*.abdeckung`, `stempel/fixtures-architecture-check`, `stempel/fixtures-solid-check`, `stempel/fixtures-coverage-check` | update | Allein die Zeile `hash`, geschrieben vom Lauf von `make gates`: `tools/repo/stempel.sh` ist Eingang jeder Einheit (Verifikation V-2) |
| `stempel/ddl-*`, `stempel/integration-*` | update | Allein die Zeile `hash`, geschrieben von `make integration-test` an der Closure: `stempel.sh` und `repo.mk` sind Eingang dieser Einheiten (Verifikation V-1) |
| `harness/sensors/umzugsbilanz.md`, `harness/README.md` §Sensors | neu, update | Vertrag, Tabelle, Grenze, Ausgänge, Beispiele |
| `.claude/commands/implement-slice.md` | update | Form der Tabelle in Schritt 12, an der Stelle, an der ein Umzug seinen Plan schreibt |

Commits: ADR; Spezifikation; Gate mit Target, Sensor-Zeile und Beschreibung; Beispiele mit Satz und Stempel; Auftrag
an den Implementer. Das Gate und seine Beispiele dürfen in einem Commit landen, wenn das Gate ohne Beispiele nicht
grün nachgewiesen wäre.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Drei Bedingungen, alle beobachtbar.

1. Die ADR aus §3, Schritt 0, steht auf `Accepted` (Architect schreibt, der Mensch nimmt an); bis dahin liegt der
   Slice in `open/`, und der Lauf des Architects ist der einzige Lauf an ihm. **Erfüllt:**
   [ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md) ist `Accepted`.
2. Der `SPEC`-Eintrag nach ihrem `Schärft:` ist auf `main`. **Erfüllt** mit der Zusammenführung des Commits, der
   `SPEC-544` und die Nennung in `SPEC-513` Anm. 6 Nr. 1 schreibt.
3. Der Mensch hat über den roten Bestand entschieden (§3, Messung), und die Entscheidung steht in diesem Plan. Zur
   Wahl: a) Slices, die bei der Closure noch in `in-progress/` liegen, schreiben ihre Zuordnung in die Form des Gates
   um, bevor sie `main` nach der Closure dieses Slice zusammenführen; b) ihre Zweige gelten bis zu ihrer Closure als
   Ausnahme in der Konfiguration des Gates, mit Folge-Slice je Zweig und Ablaufdatum; c) Carveout nach Modul 7.
   Vorschlag des Planners: a), weil die Zuordnung in beiden Plänen schon steht und nur die Form wechselt.
   **Entschieden** (Mensch, 2026-12-12, mit der Annahme der ADR): **Option a).** Ein Slice, der nach der Closure
   dieses Slice `main` zusammenführt, schreibt seine Zuordnung vorher in die Form nach `SPEC-544` Anm. 11 Nr. 3 um;
   das Gate erhält keine Ausnahme.

Der Slice startet vor `slice-389` und den übrigen Umzügen (`slice-395`, `slice-394` mit `slice-404`, und die Slices
auf den Zweigen `slice-392` und `slice-393`), damit sie unter dem Gate laufen. Er darf neben laufenden Umzug-Slices
entstehen: Er berührt `tools/repo/`, `repo.mk`, `stempel/`, Spezifikation und Doku, keine Testquelle; mit ihnen teilt
er allein `harness/README.md` §Sensors und die Historie der Spezifikation, Konflikte dort löst die Zusammenführung.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Erkennung der Fälle trägt nicht mit `awk` über den Quelltext (mehrzeilige
  Signaturen, Annotationen mit Argumenten, die Messung oben weicht von `make test` ab); dann zurück zum Architect, ob
  die Erkennung einen Parser braucht, und Schnitt in Gate mit Erkennung und Beispiele.
- `in-progress` → `open` (blockiert): Die Basis lässt sich in einem Lauf ohne `main` (frischer Klon ohne lokalen Zweig,
  Arbeitsbaum ohne gemeinsamen Vorfahren) nicht bestimmen, und Exit 2 würde `make gates` an einer Stelle rot machen, die
  bisher grün läuft; dann entscheidet der Architect in einer Folge-ADR die Basis.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün mit `make umzugsbilanz` darin, und die Closure-Notiz verankert
Messung, Review, Verifikation und den Ausgang `verkörpert` der Beobachtung.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Gate wird zur Formübung: Umzug-Slices füllen „Rest gehalten von“ mit einem auflösenden, aber unpassenden Fall
  oder mit `Ziel hält alles`, und die Teilzusicherung fällt wie vorher weg. Das Gate verlagert den Fund nur in eine
  Tabelle, die das Review liest. Gegenmittel: Die Grenze in der Sensor-Beschreibung und ein Punkt im Reviewer-Skill,
  den die Closure vorschlägt, wenn das Register danach wieder einen Beleg bekommt.
- Falsch-Positive durch die Erkennung über Text (Klassen gleichen Namens, Methoden mit Backticks und Sonderzeichen,
  generierte Quellen): Ein Gate, das grundlos rot wird, lädt zur Ausnahme ein. Die Messung am Start vergleicht die
  Zahl der erkannten Fälle je Test-Task mit den JUnit-Berichten von `make test`.
- Basis auf `main` nach einer Folge von Commits: Ein Umzug, der in mehreren direkten Commits auf `main` landet, prüft
  je Commit allein dessen Vorgänger; der Plan steht im Diff nur im Commit, der ihn ändert. Umzüge laufen auf Zweigen
  (`AGENTS.md` §6); das Risiko trifft einen Bruch dieser Regel.
- Lauf ohne lokalen Zweig `main` (frischer Klon, Prüfung in einer Wegwerfkopie nach `AGENTS.md` §6): Exit 2 macht
  `make gates` dort rot, wo es bisher grün lief. Die ADR lässt `origin/main` als Referenz zu (Nr. 1 a)); Exit 2 bleibt,
  wenn beide fehlen oder ein flacher Klon die Basis nicht trägt; die Beispiele tragen die Fälle.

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

Die Closure-Notiz entsteht aus den Lauf-, Mess-, Review- und Verifikationsbelegen.

**Messung mit dem Werkzeug (Implementer, 2026-12-12, vor dem ersten Commit des Gates).** `make umzugsbilanz` auf
`f9d4dd3ed` (Basis `HEAD^1`): je 1969 Fälle in Basis und Arbeitsbaum, Exit 0, kein Befund des Aufbaus (kein `@Nested`,
keine Annotation ohne Methode oder Klasse). Rückblick, je Merge in einem abgelösten Arbeitsbaum gegen `HEAD^1`:
slice-385 `d18fae611` 67, slice-387 `77f558cf2` 7, slice-397 `a89a7e13c` 1, slice-399 `d8bd41d84` 119 bilanzpflichtige
Paare, je Exit 1 mit `ohne-zeile` (alle Wegfall), gleich der Zählung des Planners. Abgleich mit den JUnit-Berichten des
Tasks `test` im Hauptarbeitsbaum: Jede der 1328 Kennungen einfacher Fälle (Berichtsname mit `()`) ist erkannt. Von den
260 erkannten Fällen in `src/test` ohne solchen Berichtsnamen tragen 83 `@TestFactory` (dynamische Namen im Bericht)
und 177 `@Test`; Stichprobe der zweiten Gruppe: Fälle, die nach dem letzten Bericht ihrer Klasse hinzukamen, und
Klassen ohne frischen Bericht, weil ihre Einheit den Stempel übernahm. Die Zweige `slice-392` und `slice-393` liegen
lokal nicht vor und sind nicht gemessen.

- **Was hat funktioniert:** `make umzugsbilanz` steht in `make gates` und ist auf dem Endstand grün (je 1969 Fälle in
  Basis und Arbeitsbaum, bilanzpflichtig 0). An den vier Merges des Rückblicks endet es mit Exit 1 und genau der
  Zählung des Planners, alle Befunde `ohne-zeile`, kein Befund des Aufbaus. Die Erkennung über Text trägt den Bestand:
  Jede der 1328 einfachen Kennungen aus den JUnit-Berichten ist erkannt, die Rückführung „zu groß“ aus §4 trat nicht
  ein.
- **Was ging anders als geplant:** Die Matrix wuchs im Lauf um drei Zellen: Konstruktor-Parameter im Klassenkopf
  (Review F-1), der Plan der Zeile als eigener Träger (F-2, Grund `traeger-selbst`) und ein `git` ohne
  `--is-shallow-repository` (F-5). Der Implementer fand außerdem, dass `git grep` ein unlesbares Objekt allein auf
  stderr meldet und mit Exit 1 endet wie ohne Treffer; das Gate bricht jetzt bei jeder Zeile auf stderr mit Exit 2 ab
  (`b_git_scheitert`).
- **Ausschluss „Stempel der Test-Einheiten“ (§1, Verifikation V-2):** Der Diff ändert in den Stempeln `test-*`, ihren
  `.abdeckung` und `fixtures-architecture-check`, `fixtures-solid-check`, `fixtures-coverage-check` allein die Zeile
  `hash`. Das ist Folge von `tools/repo/stempel.sh` als Eingang jeder Einheit; die Stempel schrieb der Lauf von
  `make gates` (`AGENTS.md` §3.8). Mechanik und Format der Stempel ändern sich nicht, und der Ausschluss meinte die
  Mechanik. Dasselbe gilt für die Integrations- und DDL-Stempel (V-1, unten).
- **Mutationsprobe (DoD 2):** Verifikation auf `ab164f8e5` in einem Wegwerf-Arbeitsbaum, je Mutation eine Zeile des
  Gates: Ziel, Träger („nennt“, `done/`, eigener Plan), verbotene Wörter, Quellsatz, Konstruktor (mit und ohne
  Selbstprobe) und `--is-shallow-repository`. Jede endet mit Exit 1 und nennt den fehlenden Befund. Die Eingänge des
  Satzes ändern sich nach `ab164f8e5` nicht.
- **Doku-Update:** `harness/sensors/umzugsbilanz.md` (Vertrag, Beispiele, Grenze 1 bis 6), `harness/README.md`
  §Sensors (beide Targets), Hilfetexte in `repo.mk`, Schritt 12 von `.claude/commands/implement-slice.md` (Form der
  Tabelle); `SPEC-544` Anm. 11 Nr. 2 und Nr. 3 b) und `SPEC-513` Anm. 6 Nr. 3 mit Historie.
- **Review:** [Review](../../../reviews/2026-12-12-slice-405-review.md), nachgearbeitet in `4f224eabc`.
  - F-1 (MEDIUM, Wächter erkennt den Gegenstand an engerer Form als zugesagt: Konstruktor-Parameter): behoben,
    Selbstprobe `Konstruktor.kt` und `b_konstruktor`.
  - F-2 (LOW, Wächter-Rand ohne benannte Grenze: Plan als eigener Träger): behoben, Grund `traeger-selbst`,
    `b_traeger_selbst`.
  - F-3 (LOW, Verhalten ohne Festlegung in der Spezifikation: `klasse-unerkannt`): behoben in `SPEC-544` Anm. 11 Nr. 2.
  - F-4 (LOW, Kommentar sagt mehr als der Code: Exit des Fixture-Laufs): behoben, Exit 1 allein am Ende des Laufs.
  - F-5 (LOW, Werkzeugoption ohne Inventar): behoben, anders als vorgeschlagen: Exit 2 bei jeder Antwort außer `true`
    und `false`, `b_flach_unbekannt`.
  - F-6 (INFO, Begleittext in Ziel und Rest): angenommen ohne Änderung.
  - F-7 (INFO, Beispielbäume anderer Gates): behoben, §Grenze Nr. 6.
  - F-8 (INFO, Basis in der Zeile von `harness/README.md`): behoben.
- **Verifikation:** [Verifikation](../../../reviews/2026-12-12-slice-405-verifikation.md), DoD am Code erfüllt.
  - V-1 (Integrations- und DDL-Stempel ungültig): behoben, `make integration-test` unten, Stempel in `131c79d51`.
  - V-2 (Stempel der Test-Einheiten trotz §1): benannt oben.
  - Die Nachträge 1 bis 5 stehen in §2 und §3, Nachtrag 6 in dieser Notiz.
- **Belege mit Commit:** `git merge main` auf `996eedd7c`: bereits aktuell (`main` bei `f9d4dd3ed`). Darauf
  `make gates` mit 12G Exit 0 in 128 s (`umzugsbilanz: PASS`, 1969 Fälle je Stand, bilanzpflichtig 0;
  `fixtures-umzugsbilanz` übernommen PASS). Auf `996eedd7c` nacheinander: `make durchstich` mit 8G Exit 0 in 267 s
  (217 Fälle, 0 rot), `make durchstich-keycloak` mit 8G Exit 0 in 66 s (12 Fälle, 0 rot),
  `make durchstich-ganzer-weg` mit 8G Exit 0 in 57 s (1 Fall), `make contract-test` mit 8G Exit 0 in 23 s (556 Fälle
  PASS, übernommen), `make integration-test` mit 8G Exit 0 in 229 s (fünf Einheiten gelaufen PASS; Integration
  Archiv 6, Persistenz 139, Keycloak-Konnektor 6 Fälle, dazu die zwei DDL-Einheiten). `131c79d51` ändert gegenüber
  `996eedd7c` allein die fünf Stempel dieser Einheiten; darauf `make stempel-check` Exit 0 in 31 s ohne ungültigen
  Stempel.
- **Risiken aus §6:**
  - Das Gate wird zur Formübung: **weiter offen** — es zeigt sich erst an den Umzügen unter dem Gate (`slice-389`,
    `slice-394`, `slice-395`, `slice-402`, `slice-403`); die Sensor-Beschreibung nennt es als Grenze Nr. 1, das Review
    liest die Spalte. Bekommt `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` einen Beleg unter dem Gate, schlägt
    jene Closure den Punkt im Reviewer-Skill vor.
  - Falsch-Positive der Erkennung über Text: **entfallen** für den Bestand — Abgleich mit den JUnit-Berichten (§7,
    Messung), F-1 behoben; was die Erkennung nicht trägt, nennt Grenze Nr. 3.
  - Basis auf `main` nach einer Folge direkter Commits: **weiter offen** — trifft allein einen Bruch der Zweig-Regel
    (`AGENTS.md` §6), steht als Grenze Nr. 4 in der Sensor-Beschreibung.
  - Lauf ohne lokalen Zweig `main`: **entfallen** — `origin/main` ist Referenz (`b_origin_main`); Exit 2 allein, wenn
    beide fehlen oder ein flacher Klon die Basis nicht trägt (`b_keine_referenz`, `b_flacher_klon`).
- **Lerneintrag (neuer Sensor):** `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (sechs Belege) ist verkörpert: Ein
  Fall, der gegenüber der Basis wegfällt oder den Quellsatz wechselt, steht in einer Tabelle „Fall → Ziel“ mit
  auflösendem Ziel und Rest, sonst wird `make gates` rot. Liegt in `.claude/commands/implement-slice.md` Schritt 12 ·
  seit slice-405; Durchsetzung `make umzugsbilanz` in `make gates`.
- **Beobachtungs-Register:**
  - `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren`
    ([Eintrag](../observations/BEO-ALL/abdeckung-beim-umzug-der-tests-verloren/observation.md)): Stand von `geplant` auf
    `verkörpert`.
  - Evidenz `slice-405` zu `BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht`
    ([Eintrag](../observations/BEO-ALL/exit-code-trennt-befund-und-abbruch-nicht/observation.md)), viertes Auftreten
    (`git grep` endet bei einem Lesefehler wie ohne Treffer). Der Eintrag ist schon verkörpert, der Stand bleibt.
    `BEO-ALL/exit-eines-gates-hinter-einer-pipe-verloren` passt nicht: Dort verdeckt eine Pipe den Exit, hier trägt
    der Exit selbst den Fehler nicht.
  - Kein offener Eintrag erreicht mit diesem Slice die Schwelle 3.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Werkzeuge
unter `tools/repo/`, `repo.mk`, Stempel, Spezifikation und Harness-Doku dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-12 durchgegangen. Treffer:

- `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (4×, mit `slice-393` 5×) — der Anlass; Ausgang `geplant` mit
  diesem Slice.
- `BEO-ALL/waechter-vor-dem-bestand` (offen, 2×) und `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×)
  — tragen Messung des Bestands und Start-Bedingung 3 in §4.
- `BEO-ALL/exit-eines-gates-hinter-einer-pipe-verloren` (offen, 1×) und
  `BEO-ALL/gate-ergebnis-haengt-an-der-wurzel-des-arbeitsbaums` (offen, 1×) — Risiken für ein Skript über git; die
  Beispiele fahren das Gate aus einem Unterverzeichnis und mit einem Fehler in der Mitte einer Pipe.
- `BEO-ALL/pflichtlauf-entfaellt-vor-dem-umzug-seiner-faelle` (offen, 2×) und
  `BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand` (offen, 2×) — Nachbarn des Anlasses; das Gate
  meldet den weggefallenen Fall, nicht den entfallenen Lauf. Kein Ausgang durch diesen Slice.

Alle berührten Sub-Areas GF.
