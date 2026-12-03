# Verifikation slice-119: Zuordnung der Teile „für den Bau“ und der sieben Gates zu Wellen — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
den Report des Reviews (`docs/reviews/2026-12-03-slice-119.md`, F-1 bis F-9) und
[LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
[LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene).
Gegenstand sind `6cec9864` (Roadmap), `e18c8c3e` (Nachtrag), `9220fa87` (Ist-Stand), die Einarbeitung des Reviews in
`73b9ef3a`, `2422f238`, `16ad7f66` und der Spec-Commit `01d65cca` (Release-Zeile von `SPEC-088`).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Keine Aussage des Reviews ist übernommen: Die Zuordnungen
sind gegen die Berichte der Spec-Reviews (Archiv von `wave-009-spec-review`, per `zipfile` gelesen, `unzip` fehlt),
die Spezifikation und die Slice-Dateien selbst gelesen. Es lag kein Sensor-Beleg des Implementers vor; gefahren ist
`make docs-check-host`.

**Stand:** `01d65cca`, zugleich `origin/main`. Arbeitsbaum detached, nach den Läufen sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die Liefer-Punkte der DoD sind im Stand erfüllt: Alle 22 nachgeprüften Zuordnungen tragen, die
Vollständigkeit stimmt, die sieben Gates stehen mit Quellen in `wave-008-release`, das Drift-Log trägt nur
Umplanungen, der Spec-Commit ist stratenrein. Offen bleiben die Punkte „ohne zu zählen“ (Closure-Notiz, Ausgänge aus §6,
Register, `make gates`, Kästchen). Drei LOW am Plan-Kopf, am Nachtrag und am Drift-Log; kein HIGH, kein MEDIUM.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 3 | 5 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. Kein Kästchen gesetzt,
nichts nach `done/` bewegt.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Abgleich: jedes MEDIUM der vier Teile einem Slice (mit Zustand) oder einer Welle zugeordnet; behobene als erledigt | Die Grundlage steht in §3 (Tabelle) und im Nachtrag; jede Kennung der Tabelle „Die übrigen für den Bau“ trägt dort einen Slice oder eine Welle (Vollständigkeit unten); `slice-060`, `slice-065`, `slice-034`, `slice-069` liegen in `done/`, die übrigen Träger in `open/`. Die Tabelle **in der Closure-Notiz** fehlt: §7 „offen bis zur Closure“ | teils (Closure-Notiz offen) |
| (2a) | Zeilen der bauenden Wellen tragen „liest vor dem Bauen“ mit Kennungen | `wave-002-ports`, `-003-persistenz`, `-004-kern`, `-005-iam`, `-006-adapter`, `-007-kompositionen`, `-008-release` tragen die Formel, je mit Befundkennung und Gegenstand; die Zeile jeder Welle deckt sich mit dem Nachtrag (Zeile für Zeile verglichen) | ja |
| (2b) | Umfang von `wave-008-release` nennt die sieben Gates | Zeile nennt alle sieben mit Quelle (`SPEC-049`, `-073`, `-106`, `-105`, `-090`, `-065`, `-079`); Quellen unten | ja |
| (2c) | Eine Zeile im Drift-Log nennt die Umplanung | Zeile 2026-12-03 `wave-008-release` führt die sieben Gates; nur Umplanung, keine Schließung (L-3 zur Vollständigkeit) | ja, mit L-3 |
| (3) | Nachtrag in `done/wave-009-spec-review-results.md`: Zuordnung dort oder Verweis auf die Roadmap; datiert, „steht aus“ gilt nicht mehr; alter Satz bleibt | Abschnitt „Zuordnung Teil → Welle“: alter Absatz unverändert (Diff nur Zusatz, 33 Zeilen), Nachtrag vom 2026-12-03 sagt „galt am 2026-12-02; er gilt nicht mehr“ und nennt die Roadmap als Träger des Zustands; Liste dort als „Zuordnung vom 2026-12-03“ (L-2) | ja, mit L-2 |
| (4) | `make gates` grün | nicht gefahren; nur `docs/` und `spec/` geändert, Markdown ([ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) und Hook-Weg in `harness/README.md` §Sensors). `make docs-check-host` Exit 0, 742 Dateien, 0 Befunde | teils (nicht gefahren) |
| (5) | Review durchgeführt, Report liegt vor, kein Self-Review | `docs/reviews/2026-12-03-slice-119.md` (Review w3, Skill Version 9); F-1 bis F-9 eingearbeitet (Tabelle unten) | ja |
| (6) | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen) |
| (7) | Beobachtungs-Register fortgeschrieben oder „keine angefallen“ | nicht geschrieben | nein (offen) |
| (8) | Risiken aus §6 mit Ausgang | beide ohne Ausgang; der Stand zeigt, dass beide entfallen (kein MEDIUM ohne Welle; Reihenfolge der Wellen unberührt, Drift-Log nennt allein die Gates) | nein (offen) |
| (9) | Paarungen von der nächsten Welle-Closure getragen | nicht prüfbar vor der Closure | nicht prüfbar |

## Zuordnungen selbst nachvollzogen (22 von 31 Zeilen der Tabelle in §3)

Maßstab: Wortlaut des Befunds im Bericht (Archiv), Baustein in der Zeile der Welle, Spezifikation. Keine Abweichung.

| Zuordnung | Beleg |
|---|---|
| 015 M-3 (AD, Sollzustand) → `wave-006-adapter` | Wortlaut: [LH-FA-44](../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel), `LC-E2E-008`; die zwölf `open-iam-connector-*` stehen in der Zeile |
| 015 M-4, M-5, M-10 → `wave-005-iam` | Drift-Prüfung, Metrik, Abstand: `SPEC-183`, `SPEC-225`; `open-iam-provisioning` in der Zeile |
| 015 M-8 → `wave-005-iam` | `TargetMappingPort` „Umsetzung `open-iam-provisioning`“ (Spezifikation, Ports); Abweisung steht in `SPEC-452` Nr. 2 i) |
| 015 M-11 → `wave-006-adapter` | Fremdbestand, SCIM-`members`: `SPEC-138` Nr. 7, `SPEC-142`; Connectoren |
| 015 M-6 → `slice-060` (done) | `slice-060` führt „M-6“ im Plan und im Liefer-Punkt 1 („unbekannter Ausgang“ gleich gelesen) |
| 031 N-M-1 → `slice-065` (done) | dreimal genannt |
| 031 N-M-5 → `slice-034` (done) | Archivtext: Befunde N-M-7 und N-M-5, Rücknahme eines Werts wie Entzug; Ziel deckt sich mit dem Bericht |
| 031 N-M-8, N-M-10 → `slice-051`, `slice-096` | Slice-Dateien nennen die Kennung |
| 031 N-M-2 → `slice-069` (done) | Datei nennt N-M-2 und `SPEC-074`, `SPEC-079` |
| 031 N-M-3, N-M-9 → `slice-098` | Datei nennt beide |
| 016 M-1 Rest → `wave-008-release` | Berichtsform der Gates nach `SPEC-065`; Release-Nachweis (`SPEC-090`) liest sie |
| 016 M-2, M-8, M-9, M-10 → `wave-008-release` | Lieferkette, Ablage nach Veröffentlichung, `SPEC-065` (e), tägliche Neubewertung: Release-Pflicht nach `SPEC-073` |
| 016 M-3 Nr. 11, 12, 14, 15 → `wave-002-ports` | Verbote der Architekturprüfung; die Zeile führt Architektur-Fixtures, die Ports und Typen brauchen |
| 016 M-3 Nr. 13 (`HEX-02`) → `wave-005-iam` | Import in einem IAM-Fachmodul; die Module baut `wave-005-iam` |
| 016 M-4, M-5 → `wave-007-kompositionen` | `e2e-conformance` (`SPEC-088` Main/Integration), Fixture-Schema `SPEC-083`; „E2E, Konformität“ in der Zeile |
| 016 M-6, 017 M-11 → `wave-003-persistenz` | [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung); Schemadatei und Persistenzadapter in der Zeile; derselbe Gegenstand |
| 017 M-13 → `wave-003`, `-004`, `-005` | Digest der `commandId` (`SPEC-443`, Persistenz-Port), Prüfwert (`SPEC-402` Nr. 3 g): „den Prüfwert bildet der Kern“), Cursor und HMAC (`SPEC-387`, `SPEC-362`, `SPEC-364`: IAM-Module) |
| 017 M-1, M-4, M-5 → `wave-008-release` | Frist des Korrektur-Release, `SC-04`, Gegenprobe `threat-model-check`: Gates der Welle |
| 017 M-8, M-14 → `wave-007-kompositionen` | `SEC-04` ist ein Sicherheitsfall der Stufe Main (`SPEC-054`); REST-Adapter gehört nach `SPEC-279` zur Referenzanwendung |
| 017 M-10 → `wave-008-release` | Wortlaut: Restore-Test nicht als Release-Gate geführt wie `SPEC-203` Nr. 1 bis 3; „Wiederherstellungsmessung“ in der Zeile |
| 017 M-12 → `wave-008-release` | `usability-check` und Aufzählung der Tabellen in `SPEC-204` Nr. 2 (Befund: „Usability-Gate, sobald es besteht“) |
| 017 M-15, M-17 → `wave-006-adapter` | `blf-observability-otel`; Keycloak-Ziel mit `KC-E2E-007` in der Zeile |
| 017 M-7, M-16 → `slice-018`; M-9 → `slice-097`; X-1 → `slice-096`; 014 M-1 bis M-10 → `slice-094` | Dateien nennen die Kennungen; alle in `open/` |

**Vollständigkeit.** Jede Kennung der Tabelle „Die übrigen für den Bau, je Teil“ der Ergebnisnotiz (014: M-1 bis M-10;
015: M-3/4/5/8/10/11; 016: M-1 bis M-6, M-8 bis M-10; 017: M-1/4/5/7/8/9/10/11/12/13/14/15/17, X-1; 031:
N-M-1/2/3/5/8/9/10)
steht im Nachtrag und in der Roadmap bei genau einem Träger. Drei sind nach Teilen geteilt und benennen die Teile:
016 M-1 (Slice `slice-069`, Rest Welle), 016 M-3 (Nr. 13 an `wave-005-iam`), 017 M-13 (drei Wellen). Zusätzlich führt
der
Nachtrag 015 M-6, 017 M-16 und 017 X-1, die die Tabelle nicht nennt; keine Doppelung, kein Fehlender.

## Die sieben Gates in `wave-008-release`

| Gate | Quelle (selbst gelesen) | bestätigt |
|---|---|---|
| `library-first-e2e` | Release-Zeile `SPEC-088` nennt `make library-first-e2e (SPEC-105)`; `SPEC-105` „Gate: `make library-first-e2e`“ | ja |
| `dependency-check` | Release-Zeile `SPEC-088` (`SPEC-106`); `SPEC-106` | ja |
| `release-evidence-check` | Release-Zeile `SPEC-088` (`SPEC-090`); `SPEC-090` „Abgleich des Release-Nachweises“ | ja |
| `publication-check` | `SPEC-065`: Target, Prüfinhalt, „fehlende oder übersprungene Pflichtchecks blockieren den Release“; nicht in der Release-Zeile von `SPEC-088` | ja (Quelle `SPEC-065`) |
| `api-compatibility-check` | `SPEC-065` nennt das Target; `SPEC-079` (Vertrag), `SPEC-081` (Bericht); `SPEC-090` gleicht seinen Bericht ab | ja |
| `supply-chain-check` | `SPEC-073`: „Für Releases sind beide Targets verpflichtend“; Trigger [ADR-0013](../plan/adr/0013-sbom-und-software-supply-chain-security.md), [ADR-0042](../plan/adr/0042-lizenzpruefung-der-images-und-keine-image-veroeffentlichung.md) (Lizenzprüfung am selben Gate) | ja |
| `threat-model-check` | `SPEC-049` (Gate-Target), `SPEC-090` verlangt seinen Bericht mit `commit` und `artifactDigest`; Trigger [ADR-0011](../plan/adr/0011-threat-modeling-und-security-architecture.md) | ja |

Das Makefile führt keines der sieben (kein Treffer in `Makefile`, `repo.mk`, `harness/mk/`); die Zeile sagt „Umfang“,
nicht
„vorhanden“.

**`threat-model-check` als Abweichung von `SPEC-054`.** `SPEC-054`, Zeile „Gate-Lauf“, führt „Threat-Model-Referenzen,
Security-Impact-Record, Fixture-Schema, statische Regelpaketprüfung“ als blockierend; das Target nennt der Absatz
darunter
ohne Stufe. Der Satz im Nachtrag nennt: Gate-Lauf nach `SPEC-054`, Bau mit `wave-008-release`, bis dahin ohne Gate,
akzeptiertes Negativ, keine Senkung einer Schwelle (Entscheidung des Architects vom 2026-12-03), früher nur mit Slice im
Gate-Bau. Das deckt sich mit §3 Frage 1 und mit AGENTS.md §3.6 (kein Gate wird gelockert, es fehlt noch; `SPEC-121`
Nr. 2 führt ein solches Gate als `NOT_IMPLEMENTED`). Der Satz bezeichnet die Abweichung als Stand gegen Ziel, nicht als
Widerspruch der Spezifikation. Bestätigt.

## Einarbeitung des Reviews (F-1 bis F-9)

| Befund | Stand | Urteil |
|---|---|---|
| F-1 Nachtrag führt Zustand | Nachtrag nennt die Roadmap als Träger des Zustands, datiert die Liste; die Kurzform der Zuordnung steht weiter dort | teils, siehe L-2 |
| F-2 Drift-Log mischt | Zeile nennt allein die Umplanung der sieben Gates; die Zuordnung der Befunde steht nicht mehr dort | behoben, Rest L-3 |
| F-3 Plan zu eng zu `SPEC-204` | §3 Frage 2 liest „Nr. 2 … gelten für jedes Release“ und nennt die Lücke in der Release-Zeile; Spec-Commit liefert sie | behoben |
| F-4 Grenze fehlt in §1 | §1 „Eine neue Prüfung, ob die Spezifikation einen Befund heute noch zeigt“ | behoben |
| F-5 DoD widerspricht Regel | DoD sagt „der alte Satz bleibt als Historie stehen“ | behoben |
| F-6 Satz zum Negativ | im Nachtrag und in §3 Frage 1 | behoben |
| F-7 Befunde nur im Archiv | Roadmap nennt je Befund den Gegenstand in Klammern | behoben |
| F-8 Antworten nur im Kanal | §3 „entschieden am 2026-12-03“, fünf Fragen | behoben |
| F-9 [ADR-0011](../plan/adr/0011-threat-modeling-und-security-architecture.md) `Proposed` | §3 „Beobachtung“ | behoben |

## Spec-Commit `01d65cca` (zweiter Leser, ein Satz)

Der Satz stimmt: `make usability-check (SPEC-204)` steht in der Release-Zeile von `SPEC-088` vor „Reportprüfung“, deckt
sich mit `SPEC-204` Nr. 1 („Nr. 2 und jeder andere Nachweis gelten für jedes Release“) und Nr. 2 (Target), und die
Historie-Zeile hat zwei Zellen wie der Kopf `| Datum | Änderung |`. Hinzugefügte Zeilen: 0 Treffer auf `slice`, `wave`,
`ADR-`, `Welle`; keine Zeile über 120 Zeichen außer der Tabellenzeile selbst (Tabellenzeile, `SPEC-286`; Gate grün).
Die Message nennt [LH-QA-31](../../spec/lastenheft.md#lh-qa-31--usability-einstieg-und-fehlermeldungen), keine
`SPEC-`/`ARC-`-Kennung, endet mit der Co-Authored-By-Zeile.

## Plan gegen Diff

- §3 nennt drei Dateien (Roadmap, Nachtrag, Report). Im Diff seit `02c060f` liegen Roadmap, Nachtrag, Plan und der
  Report
  des Reviews; darüber hinaus Dateien anderer Läufe (`slice-070`, `slice-093`, `slice-114`, `spec/`, `stempel/`; andere
  Commits, nicht Gegenstand).
- **Kopf und §1 gegen den Spec-Commit:** Der Kopf sagt „Berührte Spec-Stellen: — (nur gelesen)“, §1 „Ausdrücklich NICHT:
  Eine Änderung der Spezifikation“; die Release-Zeile von `SPEC-088` ist geändert (L-1).
- „Benannt statt gebaut“: Der Bau der Gates bleibt ungebaut; keine DoD-Zeile sagt zu, was §1 „Ausdrücklich NICHT“ führt
  (Befund nur bei Kopf/§1, siehe L-1). Die Zuordnung behauptet keine Behebung.
- Durchstich-Belege nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) sind
  nicht verlangt: Der Slice ändert allein Dateien unter `docs/` und `spec/`, alle Markdown. `make durchstich`,
  `make durchstich-keycloak` und `make durchstich-ganzer-weg` sind nicht gefahren, `make gates` ebenfalls nicht.

## Roadmap derivativ, Zeilenlänge

- Die Zeilen der Wellen nennen Gegenstand und Kennung („liest vor dem Bauen“), keinen Zustand, keine Chronik; Trigger
  der
  sieben Wellen unverändert, Reihenfolge der Tabelle unverändert.
- Hinzugefügte Zeilen der sechs Commits: keine über 120 Zeichen außer Tabellenzeilen; `make docs-check-host` Exit 0,
  `linelength` ohne Befund.

## Befunde

**HIGH, MEDIUM:** keine.

**LOW**

- **L-1 Kopf und §1 des Plans gegen den Spec-Commit.** Kopf „Berührte Spec-Stellen: —“ und §1 „Ausdrücklich NICHT: eine
  Änderung der Spezifikation“ stimmen mit dem Stand nicht überein: `01d65cca` ändert `SPEC-088` und die Historie von
  `spec/specification.md`. §3 Frage 2 nennt den Commit als Folgeänderung und „kein weiterer Liefer-Punkt“, nennt ihn
  aber
  nicht im Kopf und nicht in §1; die Tabelle §3 führt `spec/specification.md` nicht. Ein Leser des Kopfes erwartet keine
  Spec-Änderung. Zusage und Stand auseinander: DoD-Zeile gibt es nicht, der Befund liegt am Plan, nicht am Code.
- **L-2 Nachtrag führt Kurzform und Zustand der Slices.** Der Nachtrag verweist auf die Roadmap, führt aber weiter die
  volle Zuordnung der Wellen (je Teil) und den Zustand der Träger (`done/`, `open/`) im Präsens eines Zeitdokuments. Er
  datiert die Liste und sagt, den Zustand führe die Roadmap; die Wellen-Kurzform dupliziert dennoch die Roadmap (F-1 des
  Reviews verlangte, sie nicht zu führen). Für die Träger-Slices ist der Nachtrag die einzige Stelle; für die Wellen
  nicht. Wandert eine Zeile der Roadmap („liest vor dem Bauen“) bei einer Welle-Closure, driften beide Quellen.
- **L-3 Drift-Log nennt die Aufnahme von `usability-check` nicht.** Die Zeile `wave-008-release` führt die sieben Gates;
  die Roadmap-Zeile nimmt zusätzlich `usability-check` (`SPEC-204` Nr. 2) in den Umfang auf. Auch das ist eine
  Umplanung des Umfangs und steht nicht im Drift-Log (die DoD verlangt „die Umplanung“).

**INFO**

- **N-1 Warum-Spalte des Drift-Logs.** „Release-Stufe von `SPEC-088` und Pflichtchecks nach `SPEC-065` verlangen sie“
  trägt für `library-first-e2e`, `dependency-check`, `release-evidence-check` (`SPEC-088`) und `publication-check`
  (`SPEC-065`); `threat-model-check`, `supply-chain-check` und `api-compatibility-check` stehen in `SPEC-073`,
  `SPEC-090`, `SPEC-079` bzw. den Triggern. Die Aussage ist zu pauschal, nicht falsch.
- **N-2 Folge von `SPEC-090` für `usability-check`.** `SPEC-090` verlangt einen Bericht „für jedes `make`-Target der
  Release-Zeile von SPEC-088“; mit der neuen Zeile gilt das für `usability-check`, dessen Berichtsform `SPEC-204` nicht
  festlegt. Die Aufnahme in `016 M-1` (Berichtsform der Gates) liest `wave-008-release` ohnehin; der Punkt gehört
  dorthin.
- **N-3 M-12 mit Annahme.** Der Plan führt M-12 als Annahme (Frage 2); der Befund selbst (Aufzählung der Tabellen in
  `SPEC-204` Nr. 2) bleibt von der Release-Zeile unberührt und wird mit dem Gate gelesen.
- **N-4 Zählung der Teile.** 016 M-1, M-3 und 017 M-13 sind nach Teilen auf Träger verteilt; „genau eine Zuordnung“
  gilt je
  Teil. Der Nachtrag benennt die Teile.
- **N-5 `slice-034` in zwei Orten.** Der Nachtrag nennt „`done/`, Archiv `wave-010-durchstich`“; die Datei liegt im
  Verzeichnis als Stub neben `archive.zip`, der Volltext im Archiv. Die Angabe stimmt.

## Grenzen dieser Verifikation

- `make gates` und die drei Durchstiche nicht gefahren (nur `docs/` und `spec/`,
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)); `make
  docs-check-host` brauchte im Arbeitsbaum die kopierte Werkzeugablage (`.harness/state`, ignoriert).
- 22 von 31 Zeilen der Tabelle in §3 sind gegen die Berichte nachvollzogen; die übrigen neun (Träger-Slices außer den
  genannten, `014 M-1` bis `M-10` als Block) nur gegen die Slice-Datei, nicht gegen den Wortlaut jedes Befunds.
- Die Berichte lagen im Archiv; das Lastenheft ist nicht neu bewertet; ob die Spezifikation einen Befund heute noch
  zeigt,
  ist laut §1 nicht Gegenstand.
