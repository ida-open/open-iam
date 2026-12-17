# Welle wave-015-restabdeckung — Restabdeckung — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-015-restabdeckung
**Abschluss:** 2026-12-17
**Verantwortlich:** Claude (Planner), Entscheidungen beim Menschen

## Was wurde geliefert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — *was gelernt wurde*: geliefert · was
funktionierte · was anders lief. Mit ID-Bezug, wo es einen gibt.

- **Code und Tests nur in `slice-350`.** Die übrigen fünf Slices liefern Entscheidungen und Zuordnungen, keinen Code
  und keine Fälle.
- **Zeilenziel der Persistenz:** [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) (`slice-489`, Wahl
  des Menschen: Option C) setzt für `blf-persistence-postgresql` das Ziel 75 % auf derselben Bezugsgröße nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md); `SPEC-537` Anm. 8 und `SPEC-538` ziehen nach.
  `slice-350` erreicht es mit Unit-Fällen hinter internen Nähten (Policy-Lesesicht, Objektspeicher, Outbox, Löschbudget,
  Sperrschlüssel und Sperrliste) und fünf weiteren JDBC-Klassen, zusammen zehn: 2.396 von 3.175 Zeilen (75,4 %), Start
  2.319 von 3.240. Die Untergrenze steigt nach der Sperrklinke von 70 auf 75; `make coverage-check` liest die Zeile
  `ziele:` und nennt Ziel und Abstand je Modul.
- **Alle übrigen Module** mit Hauptcode außer den Testkits stehen bei 80 % oder mehr, von `blf-archive-postgresql` mit
  80,8 % und `referenzanwendung` mit 80,6 % bis `open-iam-access-types`, `open-iam-domain`, `open-iam-identity-types`
  und `open-iam-provisioning-types` mit 100 %.
- **Strenger Modus entschieden:** [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md)
  (`slice-485`) ist `Accepted` und löst
  [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 4,
  [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Nr. 4 (letzter Satz) und
  [ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md) Nr. 4 teils ab. Ein Prüfziel hält die
  eingecheckte Matrix byte-gleich zum Erzeuger und weist Formbefunde ab (Bau: `slice-495`); „Ohne Nachweis“ bleibt
  Hinweis; sechs Klassen mit Trägerform ordnen die Positionen; Mutationsproben als Beleg der Tags sind verworfen.
- **Zuordnung:** Jede der 488 Positionen unter „Ohne Nachweis“ hat eine Klasse nach Nr. 4 der
  [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) und einen Träger: `slice-490` (185
  Positionen des Lastenhefts), `slice-491` (148 Stellen bis `SPEC-199`), `slice-492` (155 ab `SPEC-200`). Klassen: Test
  29, Produkt 440, Gate 9, Verfahren 5, Spec-Lücke 4, Zurückgezogen 1. Neue Träger sind 26 Slices in `open/`,
  `slice-500` bis `slice-525`; bestehende Träger nehmen ihre Stellen in Bezug und DoD an.

## Was hat funktioniert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3.

- Erst die Entscheidung, dann der Bau: `slice-489` vor `slice-350`, `slice-485` vor den Zuordnungen. `slice-350`
  startete mit einer rechnerisch belegten Reichweite und erreichte das Ziel; die Zuordnungs-Slices stritten nicht über
  Klassen.
- Der Mengenvergleich mit `comm` statt einer Durchsicht: In jeder Zuordnung lief er nach jeder Umstufung erneut, und
  der Gesamtabgleich über die drei Tabellen am Closure-Stand ist leer (488 zu 488, `comm -3` 0, `uniq -d` 0; §7 von
  `slice-492`). `BEO-ALL/abgleich-ohne-vollstaendigkeit` bekam in der Welle keinen Beleg.
- Die Zuordnung in drei Slices nacheinander nach Bestand am Planstand: Jeder las die neuen Träger seines Vorgängers,
  keine Position fiel zwischen zwei Tabellen.

## Was ging anders als geplant?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — jede Zeile moeglichst mit der Konsequenz,
die daraus schon gezogen wurde (Folge-Slice, Spec-Version).

- Das Ziel 80 % für `blf-persistence-postgresql` aus §1 der Welle hielt nicht: Mit den Grenzen von
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) fehlten 212 Zeilen bei 165 Zeilen Logik. Die
  Lockerung auf 75 % trägt [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md), gewählt vom Menschen;
  der Abstand ist 0,0, eine weitere ungedeckte Zeile macht das Gate rot.
- Die Empfehlung an den Menschen in `slice-489` nannte eine Obergrenze, die ihr eigenes Kriterium nicht hielt (173
  statt 165 Logik-Zeilen); das Review fand es vor der Wahl. Konsequenz: Regel im Architect-Typ (Steering-Loop unten).
- Die Klasse Test stand in allen drei Zuordnungen anfangs zu oft, weil der Code nicht gelesen war (`slice-490`: 33 auf
  19 nach Review); `slice-491` und `slice-492` stuften nach Review weiter um. Konsequenz: Regel in Schritt 13 des
  Implementer-Ablaufs.
- Die Konsequenz „kein Fall prüft SQL-Text“ in [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) hält
  nicht: Die neuen Fälle prüfen über `RecordSqlProbe` den SQL-Text wie der Bestand (Verifikation von `slice-350`, F-5).
  Ausgang im Trigger-Audit.
- Mit dieser Ergebnisnotiz tritt der erste Re-Evaluierungs-Trigger von
  [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) ein; Träger ist `slice-527`.

## Trigger-Audit

- **Carveouts:** Der Carveout-Audit `slice-526` prüfte am 2026-12-17 auf dem veröffentlichten Stand `69a700f04` beide
  aktiven Akten und den Diff der Welle seit dem letzten Audit (`ada0ed7ed..69a700f04`):

  | Carveout | Ausgang | Verbleibender Nachweis |
  |---|---|---|
  | [CO-002](../../carveouts/CO-002-keycloak-ziel-ohne-mandantenbindung-und-verbote.md) | Weiter aktiv. Der Diff der Welle berührt den Keycloak-Connector nicht; `slice-249` belegt Orte und Zugangsdaten je Mandant, die Bedingungen 1 und 2 tragen `slice-048` und `slice-058`. | `slice-250` in `open/` trägt Gegenstellenbindung und Tokenabruf aus Trigger 3. |
  | [CO-008](../../carveouts/CO-008-gebaute-abweichungen-des-durchstichs.md) | Weiter aktiv. Das Register führt 49 Kennungen; in `blf-persistence-postgresql`, dem einzigen Modul mit Code-Änderung, nennt die Tabelle allein das aufgelöste R-7. | Kein Folge-Slice eines offenen Punkts liegt neu in `done/`. `slice-454` liegt unverändert in `in-progress/`; den Auflösungsbeleg zu R-46 trägt `slice-488`. |

  Der [Index](../../carveouts/README.md) weist zwei aktive und sechs aufgelöste Akten aus; beide aktiven Akten und der
  Index tragen das Prüfdatum 2026-12-17. Keine Akte nimmt ein Gate aus. Review und Verifikation von `slice-526`
  stehen bei dieser Notiz noch aus; er schließt vor dem Wellen-Move.
- **Gates mit Reifestufen:** keine fällig. Kein Gate des Repos führt Reifestufen; die Untergrenzen von
  `make coverage-check` setzt die Sperrklinke, und der Lauf auf `69a700f04` nennt keine Anhebung. Alle Module von
  `d-check` sind aktiv.
- **ADRs:**
  - [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md): kein Trigger eingetreten.
    `blf-persistence-postgresql` steht bei 75,4 %, nicht bei 80 %; kein Slice hält fest, dass 75 % ohne Testumgebung
    nicht erreichbar sind; kein anderes Modul steht unter 80 %; keine andere ADR löst
    [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ab. **Konsequenz bewertet:** Der Satz „kein Fall
    prüft SQL-Text“ unter *Konsequenzen* hält nicht. `RecordSql` ist ein Interface des Moduls, dessen Methoden SQL-Text
    und Parameter nehmen; die neuen Fälle der Policy-Lesesicht und des Satzspeichers prüfen über
    `RecordSqlProbe.expectQuery` den genauen Text, wie elf Testdateien mit 162 Erwartungen auf dem Stand `3744d2605`
    vor der ADR. Die Entscheidung in Nr. 1 bis 4 (Ziel 75 %, höchstens zehn Klassen, Unit-Fälle gegen Fakes der
    Nähte, Sperrklinke) ruht nicht auf dem Satz; Fakes schmaler Interfaces des Moduls lässt
    [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 ausdrücklich zu. Ausgang: bestätigt, keine
    Folge-ADR; der Satz bleibt als unzutreffende Erwartung im Protokoll der angenommenen ADR. Er gehört zur Klasse
    `BEO-ALL/empfehlung-auf-ungepruefter-annahme`, deren Beleg aus `slice-489` schon zählt; die Regel dieser Closure im
    Architect-Typ verlangt auch die Konsequenzen einer Option vor der Vorlage nachgerechnet.
  - [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md): **Trigger eingetreten** mit dieser
    Ergebnisnotiz — sie weist für jede Position unter „Ohne Nachweis“ eine Klasse nach Nr. 4 und einen Träger nach. Zu
    entscheiden sind eine Liste für Gate, Verfahren und Zurückgezogen (C2) und ein Befund für eine neue Position ohne
    Klasse. Träger `slice-527`, Start nach `slice-495`. Die übrigen vier Trigger sind nicht eingetreten: kein Beleg
    einer Festlegung, die ihren einzigen Fall verlor; die Belege von `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` aus
    dieser Welle (`slice-350`) fand das Review vor der Closure des setzenden Slice; keine Entscheidung zur Laufzeit von
    `make gates`; kein neuer Block der Matrix.
  - [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md): kein Trigger eingetreten. Zehn JDBC-Klassen
    ausgenommen, eine in `blf-archive-postgresql`, neun in `blf-persistence-postgresql` — genau die Grenze, nicht
    darüber; die größte mit 29 Zeilen. Jede weitere Ausnahme lässt den Trigger eintreten
    ([ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md), Konsequenzen). `slice-350` belegte die Zeilen
    der fünf neuen Klassen mit einem Lauf der Integrationseinheit mit Agent; das ist nicht der Bericht des Messlaufs
    nach Nr. 4 (`make durchstich-abdeckung`), den der Trigger meint, sondern der Integrationsfall je Operation nach
    [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md) Nr. 2. Kein Modul hielt in zwei Closures fest,
    dass es keine Fälle ohne Testumgebung fand. Laufzeit der E2E-Targets: Verifikation unten.
  - [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md): **Trigger weiter
    eingetreten** — die Klassen-Kennung der Messdatei bei inkrementeller Übersetzung bekam in dieser Welle ihren dritten
    Beleg (`BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums`); eingetreten seit der Closure von
    `wave-011-testabdeckung`, Träger `slice-486`. Messdateien und Stempel unter `stempel/` zusammen unter 1 MB
    (Grenze: 5 MB). Keine Untergrenze sank: [ADR-0116](../../adr/0116-restweg-der-persistenz-zum-zeilenziel.md)
    senkt das Ziel eines Moduls, die Untergrenze stieg von 70 auf 75.
  - [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md): **Trigger weiter eingetreten** — `make gates`
    braucht mit gültigen Stempeln weiter Minuten statt 60 s. Eingetreten seit der Closure von `wave-012-teststufen`,
    zwei Wellen zuvor; Träger `slice-487`. Bei der nächsten Wellen-Closure liegt der Eintritt drei Wellen zurück; bis
    dahin braucht `slice-487` seine Entscheidung.
  - [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md): Der erste Trigger ist mit
    [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md) entschieden. Die übrigen sind nicht
    eingetreten: kein übersprungener Fall zählte als bestanden; Ergebnisse von Integration oder E2E sind ohne
    Testumgebung weiter nicht lesbar; `BEO-ALL/test-belegt-nicht-was-sein-name-sagt` bekam keinen Beleg; keine neue
    Annotation, `@Nested`-Klasse oder kein neues Testwerkzeug.
  - [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md),
    [ADR-0114](../../adr/0114-kennungen-aus-vertragsberichten-pruefen.md) und
    [ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md): kein Trigger eingetreten.
    Kein Review-Report der Welle nennt zwei gleich bezeichnete Stellen an einem Tag; keine neue Stufe der
    Vertragsberichte; keine Einheit legt einen auf anderem Checkout lesbaren Fallbericht ab.
  - [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md): kein Trigger eingetreten. Mit Code schloss allein
    `slice-350`, ohne Auslöser nach `SPEC-542` Anm. 10 Nr. 7 und damit ohne E2E-Lauf;
    `make integration-test-blf-persistence-postgresql` lief mit `PASS`. Ob ein Slice ohne Lauf einen Bruch
    verursachte, zeigen die E2E-Läufe dieser Closure (Verifikation unten).
- **Hard Rules:** Die Regeln mit Auflösungs-Trigger in `AGENTS.md` (§3.1 Signaturprüfung beim Schreiben der Prüfsummen,
  §3.8 [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) abgelöst),
  `.claude/commands/implement-slice.md` (Zeilenlänge bis zur Annahme von
  [ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md), die `Proposed` ist; Umzugsbilanz bis zur
  Ablösung von [ADR-0109](../../adr/0109-umzugsbilanz-als-gate.md); Stempel und Messdatei bis zur Ablösung von
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) bzw.
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md); eigener Fake eines Ports bis
  zu einem Gate; Nachricht von `make slice-mv` bis zu einem Werkzeugstand mit Kennung — das Werkzeug schreibt weiter
  keine), `.claude/agents/` und `.harness/skills/reviewer.md`
  ([ADR-0073](../../adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) ist `Accepted`, aber kein Träger
  nennt `SPEC-279` Nr. 4 e) und f): `slice-078` trägt `SPEC-279` nach `slice-492` für `ARCH-NEG-20`) — keiner ist
  eingetreten. 0 fällig. Die drei neuen Regeln dieser Closure sind permanent.

## Steering-Loop-Einträge

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 (hier stehen **nur** Beobachtungen, die im
Register 3× erreicht haben; jeder Eintrag nennt seine `BEO-<KUERZEL>/<slug>`) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (Feld
und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der Backticks; die
**Spec-Lücke** trägt statt `liegt in` ihre `LH-*`-ID — das ist kein Versehen).

Gelesen ist jeder Eintrag mit drei oder mehr Belegen und dem Stand `offen`; es sind drei. Jede Regel trägt
`· seit wave-015-restabdeckung`. Keine bestehende Regel trug sie: Die Regeln zum Lesen gegen die tragende Stelle in
Schritt 18 betreffen Sätze mit „allein“, „nur“, „immer“ oder „ohne“, Fälle und Doubles, nicht die Aussage „gebaut“
oder die Einstufung als Spec-Lücke; der Architect-Typ las bisher Sätze der Spezifikation und Trigger, keine Vorlage
an den Menschen.

- **Architect-Typ** ergänzt: Eine Wahl, die dem Menschen vorgelegt wird, ruht auf geprüften Angaben; jede Zahl,
  Wirkung, Voraussetzung und Konsequenz einer Option ist vor der Vorlage gegen Messung, Bestand oder Stelle
  nachgerechnet, sonst steht sie als Annahme mit ihrem Ausgang da. Durchsetzung: Review; permanent.
  — liegt in `.claude/agents/architect.md In diesem Repo`.
  Auslöser: `BEO-ALL/empfehlung-auf-ungepruefter-annahme` (`slice-031`, `slice-037`, `slice-489` — 3×).
- **Implementer-Ablauf** ergänzt: „Gebaut“ oder „der Code folgt“ (in einer Zuordnung die Klasse Test) steht erst nach
  der Lesung der Stelle in `src/main`, je Satz und Variante, mit Datei und Symbol; eine Probe über Namen ist keine
  Lesung. Durchsetzung: Review und Verifikation; permanent.
  — liegt in `.claude/commands/implement-slice.md Schritt 13`.
  Auslöser: `BEO-ALL/festlegung-folgt-dem-code-ohne-lesung` (`slice-108`, `slice-363`, `slice-490`, `slice-491`,
  `slice-492` — 5×).
- **Implementer-Ablauf** ergänzt: Ein Punkt steht als Spec-Lücke erst, wenn Spezifikation und Lastenheft nach Kennung
  und Gegenstand durchsucht sind und kein Satz ihn prüfbar festlegt; sonst ist er Abweichung, fehlender Fall oder
  fehlender Prüfer. Durchsetzung: Review; permanent.
  — liegt in `.claude/commands/implement-slice.md Schritt 13`.
  Auslöser: `BEO-ALL/zusage-als-spec-luecke-gefuehrt` (`slice-330`, `slice-343`, `slice-492` — 3×).

Über der Schwelle, aber nicht `offen`: `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (6×, geplant, `slice-495`),
`BEO-ALL/worktree-verdeckt-fehler-des-hauptbaums` (3×, geplant, `slice-486`; der dritte Beleg kam in dieser Welle) und
`BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` (3×, geplant, `slice-359`).

## Beobachtungs-Register (Zeiger)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register — der Zähler wird **nicht** hier gepflegt; diese
Sektion ist ein Zeiger und trägt keine Daten.

Der Zähler steht in [`../observations/`](../observations/).
Was in dieser Welle **3×** erreicht hat, steht oben unter
*Steering-Loop-Einträge*. Danach führt kein Eintrag mit drei oder mehr Belegen den Stand `offen`.

## Folge-Slices

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — **derivativ**: Diese Liste zeigt nur,
das Original ist die Slice-Datei. Jeder genannte Folge-Slice muss als Datei im
Planning-Lifecycle existieren; genannt ohne angelegt ist dieselbe Klasse wie
ein halluziniertes Gate.

- `slice-526` (Carveouts der Welle 015 prüfen), Carveout-Audit dieser Closure; schließt vor dem Wellen-Move.
- `slice-527` (Strengen Modus für zugeordnete Positionen ohne Nachweis entscheiden), wellenlos, Träger des ersten
  Re-Evaluierungs-Triggers von
  [ADR-0117](../../adr/0117-aktualitaet-und-form-der-abdeckungsmatrix-als-gate.md).
- `slice-495` (Prüfziel für Aktualität und Form der Abdeckungsmatrix), wellenlos, Bau nach `slice-485`.
- `slice-500` bis `slice-525`, Träger der Positionen ohne Nachweis aus `slice-490` bis `slice-492`, alle in `open/`;
  ihre Aufnahme in eine Welle entscheidet der Planner mit den Wellen 004 bis 008.
- `slice-486` (Klassen-Kennung der Messdatei bei inkrementeller Übersetzung entscheiden) und `slice-487`
  (Laufzeitschwelle von `make gates` entscheiden), wellenlos, Träger der eingetretenen Trigger von
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md).

## Verifikation

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 1 — keine Behauptung ohne nachprüfbaren
Anker (Hash, Lauf, Zahl).

- Die sechs liefernden Slices aus §4 der Welle liegen in `done/`, jeder mit Review- und Verifikationsbericht unter
  `docs/reviews/` (`2026-12-17-slice-<N>-review.md` und `-verifikation.md` für 350, 485, 489, 490, 491 und 492). Der
  Carveout-Audit `slice-526` liegt bei dieser Notiz in `in-progress/`; Review und Verifikation stehen aus, er schließt
  vor dem Wellen-Move.
- `make gates` Exit 0 auf `69a700f04` (Stand nach dem letzten Slice, ohne die Dokumente dieser Closure; Gate-Nachweis
  des Repos). `make coverage-check` meldet 22 Module, keines unter der Untergrenze, 22 Messdateien, zehn JDBC-Klassen
  ausgenommen; `blf-persistence-postgresql` 75,4 % (2.396/3.175), Untergrenze und Ziel 75, Abstand 0,0; jedes andere
  Modul mit Ziel 80 % mit Abstand 0,0. Der Lauf auf dem Stand des Self-Close-Commits steht im Gate-Nachweis des Repos.
- Gesamtabgleich der Positionen „Ohne Nachweis“ gegen die drei Zuordnungstabellen am Closure-Stand nach dem Merge
  `167ccedd4`: 488 zu 488, `comm -3` 0, `uniq -d` 0 (§7 von `slice-492`).
- Auf `69a700f04` (frischer Worktree, nacheinander, Speicherdeckel): `make e2e-embedded` Exit 0 (381 s),
  `make keycloak-e2e-embedded` Exit 0 (146 s), `make integration-test` Exit 0 (61 s mit vorausgehendem
  `make contract-test`; fünf Einheiten `PASS`, davon eine als Stichprobe), `make spec-abdeckung` Exit 0 (2.404 Fälle
  mit Kennung, 488 Festlegungen ohne Nachweis, 0 Befunde; die eingecheckte Matrix blieb unverändert). Die E2E-Targets
  liefen zusammen unter 20 Minuten.
- `make e2e-report` endet mit Exit 1: 53 Anforderungen, davon 41 ohne bestandenes Szenario; 226 Befunde, die
  E2E-Fälle ohne Szenario-Kennung. Das ist der Stand der Release-Abnahme nach `SPEC-283` Nr. 4, kein Gate.
