# Verifikation slice-098: Ablage archivierter Nachweise und Vertrauensanker — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
[LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) und
[LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates). Gegenstand sind die Commits
`3ad44cd3`, `961e9e36`, `8bdf690d`, `4bd485d3` und `04364f36`; das Review `2026-12-03-slice-098.md` ist Eingang, nicht
Beleg.

**Vorbehalt:** gleiche Maschine, anderer Kontext. Bau, Review und Verifikation liefen auf Maschine w2 durch Subagenten
(gleiches Modell), die Verifikation in einem eigenen Arbeitsbaum (`ver-098`) in frischem Kontext. Es hat kein anderer
Mensch gebaut, gelesen oder geprüft; das ist kein unabhängiger Prüfer im Sinn von Modul 8, und diese Verifikation
ersetzt keinen. Ein blinder Fleck, den das Modell teilt, kann allen drei Läufen entgehen. Keine Aussage des Plans, der
Commit-Nachrichten oder des Reviews ist ohne eigenes Lesen oder eigenen Lauf übernommen. Es lag kein Sensor-Beleg des
Implementers vor; gefahren ist `make docs-check-host`.

**Stand:** `04364f36` (Vorfahre von `origin/main`). Der Arbeitsbaum trägt zwei ignorierte Symlinks unter
`.harness/state/` (nicht committet); er ist sonst sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die beiden Liefer-Punkte der DoD (N-M-3, N-M-9) sind im Stand erfüllt, die zehn Funde des Reviews sind am
Text eingearbeitet. Die Nacharbeit führt keinen Widerspruch zu `SPEC-121` Nr. 4, `SPEC-127` Nr. 2 a) oder `SPEC-498`
ein. Ein MEDIUM: Der Schlüssel `<version>` der Ablage ist bei zwei getrennten Versionslinien (BLF, IAM) nicht
eindeutig. Offen bleibt, was erst die Closure liefert.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 1 | 3 |

## DoD Zeile für Zeile

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | N-M-3: Ablage steht in der Spezifikation (Feld und Ort nach `SPEC-090`, `SPEC-498` Nr. 5), mit Pflichtfall bei fehlender Ablage | `SPEC-071` Nr. 3 a) bis d): `release-nachweise/<version>.json`, `release-nachweise/versionen.txt`, Gate liest allein sie, ohne Netz; `SPEC-498` Nr. 5: Feld `record` in `approvals[]`; `SPEC-090`: Abschnitt „Genehmigungen im Release-Nachweis“ nennt `record` und die Ablage; `SC-17`: Version ohne Datei, nicht lesbare Datei, `recordId` ohne `record`, je `ERROR` (Exit 2) | ja, siehe V-1 |
| (2) | N-M-9: `SPEC-198` nennt Ablageort und Aussteller bzw. Kennung oder überlässt sie ausdrücklich der Harness-Konfiguration; `SC-14` und `SPEC-127` Nr. 2 a) lesen sich gleich | `SPEC-198`: Eintrag der Harness-Konfiguration, im Repository versioniert, Pfad legt sie selbst fest (wie `SPEC-199`), Werte zeichengenau, Muster `ERROR`. `SPEC-127` Nr. 2 a): „Aussteller und Kennung nach `SPEC-198` im Eintrag der Harness-Konfiguration, die Gate-Konfiguration hat dafür keinen Schlüssel“. `SC-14` (unverändert): Gate-Konfiguration mit `SIGNING_TRUST_ANCHOR` ist `ERROR`. Drei Stellen sagen dasselbe | ja |
| (3) | N-I-1 und N-I-2: je ein Ausgang in der Closure-Notiz | Die Ausgänge stehen in §6 (N-I-1 entfallen, Fassung unverändert; N-I-2 weiter offen, Träger `slice-006`); die Closure-Notiz (§7) ist „offen bis zur Closure“ | teilweise (Ausgang gefasst, Notiz offen), siehe V-2 |
| — | `make gates` grün | nicht gefahren: Der Diff ändert allein Markdown unter `spec/` und `docs/`; [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt für diesen Slice keinen Beleg der Durchstiche. Gefahren ist `make docs-check-host`: 1014 Dateien, 0 Befunde | teilweise (Doku-Gate ja, `make gates` ungefahren) |
| — | Review durchgeführt, Report liegt vor | `docs/reviews/2026-12-03-slice-098.md` (Reviewer-Subagent auf w2, Skill Version 9); F-1 bis F-10 siehe unten | ja |
| — | Doku-Update, falls ein öffentlicher Vertrag berührt ist | `grep` auf `release-nachweise`, `versionen.txt` außerhalb von `spec/`, Plan, Reviews: keine Treffer; keine Anleitung nennt die Gates | ja (keine nötig) |
| — | Closure-Notiz mit Lerneintrag | §7 „offen bis zur Closure“ | nein (offen) |
| — | Beobachtungs-Register fortgeschrieben | §7 offen; §8 nennt zwei Treffer der Sichtung, setzt keinen Zähler | nein (offen) |
| — | Jedes Risiko aus §6 trägt einen Ausgang | §6: jede Zeile trägt „Ausgang“ (bei Closure, entfallen, weiter offen mit Träger); die Bestätigung gehört in die Closure | offen |
| — | Drei Paarungen getragen | von der nächsten Welle-Closure | offen |

Die DoD sagt zu, was §1 „Ausdrücklich NICHT“ und §6 nicht ausschließen: Keine Zeile verlangt eine Änderung des
Lastenhefts, einen Bau der Gates `supply-chain-check` und `release-evidence-check`, eine Messung der Variante N mit
`deny` oder den Anwenderdoku-Teil N-M-10. Die Vorgänger-Grenzen sind gewahrt: Das Lastenheft ist unberührt (Prüfung 5),
`SPEC-081` und `SPEC-197` bleiben als „weiter offen“ mit Träger `wave-008-release` benannt und werden nicht
mitentschieden.

## Prüfungen im Einzelnen

**1. Die Funde des Reviews am Text.**

| Fund | Stand im Text | bestätigt |
|---|---|---|
| F-1 (MEDIUM) Vollständigkeit der Liste | `SPEC-071` Nr. 3 a): „Vollständig ist sie, wenn sie jede `previousVersion` der Berichte von `make api-compatibility-check` (`SPEC-079`) führt; das prüft `make release-evidence-check` (`SPEC-090`)“. `SPEC-090`: eine `previousVersion` ohne Eintrag ist ein Befund (`FAIL`), samt Gegenprobe. Nr. 3 d) nennt „nie eingetragen“ und „samt Datei entfernt“ nur noch für eine Version, die kein Bericht nennt. `previousVersion` ist ein Feld des `ApiCompatibilityReport` (`SPEC-079`). Randform: V-1 | ja |
| F-2 (MEDIUM) Fälle von `SC-17` | Die Zeile nennt je eine Ausnahme der Lieferkette und eine `RiskAcceptance`: (a) erste allein im Nachweis plus Verlängerung, (b) erste in Register und Nachweis plus Verlängerung, (c) erste und Verlängerung im Nachweis plus weitere Verlängerung, (d) Schlüssel mit `revokedAt` plus Verlängerung; dazu drei Negativfälle. Erwartung: (a), (b), (d) PASS, in (b) zählt der Record einmal; (c) FAIL; die drei übrigen `ERROR` (Exit 2). Gegen `SPEC-071` Nr. 2 a), c) und `SPEC-498` Nr. 4 c) gelesen: stimmt | ja |
| F-3 (MEDIUM) Ausgang der Bedrohungen | `THR-080` und `THR-081` stehen im Register: je sieben Zellen, Stufe Hoch, Gegenmaßnahme, Fall (`SC-17`; `SC-14`, `SC-18`), „Nicht verhindert“ und „Stufe und Weg“ mit Verweis auf [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates). Der Ort des Ausgangs ist benannt: Registerzeile plus Zeile `wave-008-release` der Roadmap (Trigger: der Bau von `release-evidence-check`); beide Zeilen fallen nach `SPEC-115` und `SPEC-114` Nr. 4 unter die Release-Sperre für Hoch. `THR-017` nennt die nicht erneute Prüfung archivierter Records, `THR-016` trägt `SC-18`. Kein Doppel (`grep … \| sort \| uniq -d` leer); Zeilen 7 Zellen; `SC-01` bis `SC-18` lückenlos; keine Kollision mit dem Block `THR-080` bis `THR-089` (nur `THR-080`, `THR-081` vergeben). Siehe V-4 | ja |
| F-4 (MEDIUM) Schreibweg | `SPEC-071` Nr. 3 a): „als eigene Änderung, die wie jede Änderung `make gates` durchläuft und in den Hauptzweig übernommen wird; das nächste Release beginnt erst danach“; Roadmap-Zeile gleich. Gegen `.githooks/pre-push` gelesen: Der Doku-Weg erlaubt allein `.md` unter `docs/`, `spec/` und der Wurzel; eine JSON-Datei unter `release-nachweise/` braucht den Nachweis eines grünen `make gates` in demselben Arbeitsbaum, ein Worktree ohne eigenen Gate-Lauf bleibt abgewiesen. `harness/README.md` §Safety sagt dasselbe. Der Wortlaut ist mit Hook und README vereinbar. Siehe V-5 | ja |
| F-5 (MEDIUM) Träger zu N-I-1 | Plan §6: „Ausgang: entfallen, Fassung unverändert“, Entscheidung des Architects Option 1; der Satz zum Folge-Slice mit Vorschlagsnummer von `w1` ist weg, „ein Träger-Slice entsteht nicht“. Siehe V-2 | ja, mit V-2 |
| F-6 (LOW) gefälschte Datei | Plan §6: „eine gefälschte Datei erhöht die Zählung und kann über `expiresAt` und `extends` die zulässige Höchstdauer der Verlängerung weiten“; gleich in `THR-080` („Zählung, `extends`, `expiresAt`“); gegen `SPEC-071` Nr. 2 a), b) und Nr. 3 b) gelesen: trägt | ja |
| F-7 (LOW) Beispiel der Option (2) | Plan §6: „der `scope` der `RiskAcceptance` hat keine Wertemenge (das Register führt in der Spalte Scope `Basis`, `Beide` und `Weitere`)“. Spalte per `awk` gezählt: `Basis` 3, `Beide` 79, `Weitere` 6; `embedded`, `distributed` stehen nicht mehr | ja |
| F-8 (INFO) Status des fehlenden Records | `SPEC-071` Nr. 3 c): `ERROR` (Exit 2, fehlender Nachweis nach `SPEC-121` Nr. 4), am laufenden Release `FAIL` von `make release-evidence-check`. `SPEC-121` Nr. 4 führt „fehlender … Nachweis“ unter Exit 2, Befund unter Exit 1; `SPEC-090` führt `FAIL`. Die zwei Status sind erklärt und widersprechen den Exit-Codes nicht | ja |
| F-9 (INFO) Rand des Ankers | `SPEC-198`: Pfad bei der Harness-Konfiguration „wie bei `SPEC-199`“, beide Werte zeichengenau, ein Muster ist kein Wert; `SC-18` ergänzt den Fall „Muster (`*`)“; `SPEC-127` Nr. 2 a) und `THR-081` nennen das Muster als `ERROR` | ja |
| F-10 (INFO) Plan-Kopf, DoD, Vault-Entwurf | Plan-Kopf nennt `SC-14` weiter als gelesen, nicht geändert (Klammer im Kopf „`SC-17`, `SC-18`“, `SC-14` nur in §3 und §6 als gelesen); DoD-Zeile zu N-I-1 und N-I-2 nennt die fünf Ausgangsarten einschließlich „weiter offen mit Träger“; der Entwurf des Falls zu Vault steht in §6 mit Träger `slice-006`, die Zeile dort bleibt Aufgabe des Planers (im Text benannt) | ja |

**2. SPEC-071 Nr. 2 und Nr. 3 untereinander; gegen `SPEC-090`, `SPEC-498` Nr. 5, `SPEC-121` Nr. 4.**
Nr. 2 c) zählt Register und Nachweis, ein Record in beiden zählt einmal; Nr. 3 b) lässt Schlüssel, `extends`,
`approvedAt`, `expiresAt` aus dem Record folgen, den der Nachweis führt; Nr. 3 c) setzt die Zeile der fehlenden Datei
auf `ERROR` und deckt Nr. 2 c) Satz 3 („Fehlt der Nachweis eines veröffentlichten Release“). `SPEC-498` Nr. 5 führt
`record` im Bericht „wie angewandt (Ablage: `SPEC-071` Nr. 3)“; Nr. 4 c) (`revokedAt` macht eine Genehmigung ungültig)
trifft den archivierten Record nicht, weil Nr. 2 c) Satz 2 ihn nicht erneut prüft; `SC-17` (d) belegt das. Kein
Widerspruch. Randformen: V-1, V-3.

**3. Fehlercodes und Status.** `ERROR` Exit 2 für die drei Mängel der Ablage und für den fehlenden Anker; `FAIL` Exit 1
für `previousVersion` ohne Eintrag und für `record` am laufenden Nachweis; `SC-17` (c) `FAIL`, Verbot der zweiten
Verlängerung (`DENY` nach `SPEC-071` Nr. 2 a)). Alle Werte stehen in der Menge nach `SPEC-121` Nr. 2 und Nr. 4. Neue
Fehlercodes entstehen nicht.

**4. Plan-vs-Diff.** Plan §3 nennt `spec/specification.md` (`SPEC-071`, `SPEC-498`, `SPEC-090`, `SPEC-116`,
`SPEC-115`, `SPEC-198`, `SPEC-127`, Historie), die Roadmap-Zeile `wave-008-release` und „keine“ für `docs/user/`,
`docs/developer/`, `SPEC-056`, `SPEC-146`, `SPEC-212`. Der Diff `3ad44cd3~1..04364f36` berührt genau drei Dateien:
`spec/specification.md`, `roadmap.md` und den Plan; `SPEC-056`, `SPEC-146`, `SPEC-212` und beide Doku-Verzeichnisse
sind unberührt. `SPEC-127` Nr. 2 a) ist nicht in diesen fünf Commits geändert (der Wortlaut „Aussteller und Kennung“
stammt aus dem Vorgänger `4ded3f53`); §3 nennt es als zu lesende Stelle, der Befund ist keiner. Jeder der fünf Commits
trägt [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin),
keine `SPEC-`/`ARC-`-Kennung und als letzte Zeile `Co-Authored-By`. Historie: je Änderung eine Zeile, alle zwei Zellen.

**5. Spezifikation, Lastenheft, Form.** `git diff 4066e27f..HEAD --stat -- spec/lastenheft.md`: leer; das Lastenheft
ist unberührt. Die hinzugefügten Zeilen unter `spec/` tragen keine ADR-, Slice-, Wellen- oder Hash-Kennung (Diff nach
`ADR-`, `slice-`, `wave-` und Hex-Folgen durchsucht: kein Treffer). Die Zeilen über 120 Zeichen sind Tabellenzeilen
bzw. Zeilen mit Link (das Gate nimmt sie aus). `make docs-check-host`: 1014 Dateien, 138 Zeilen mit einem Wort über der
Grenze ausgenommen, 0 Befunde. Das Verzeichnis der Anforderungen führt `SPEC-071`, `SC-17`, `SC-18` bei
[LH-FA-19](../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft)
und [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin).

**6. Plan §6 „woher ohne Netz?“ zu `SPEC-081` und `SPEC-197`.** §6: „weiter offen; Träger: die Zeile `wave-008-release`
der Roadmap“. Die Zeile nennt am Ende: „Referenzartefakte und SBOMs früherer Releases ohne Netz: Ablage wie `SPEC-071`
Nr. 3, liest vor dem Bauen `SPEC-081` und `SPEC-197`“ (Wortlaut vor diesem Slice vorhanden, Verweis stimmt).

## Befunde

| # | Kat. | Befund | Rolle |
|---|---|---|---|
| V-1 | MEDIUM | Der Schlüssel der Ablage ist nicht eindeutig. `SPEC-071` Nr. 3 legt `release-nachweise/<version>.json` und eine Liste `versionen.txt` fest, `SPEC-200` und `SPEC-059` sagen aber „BLF und IAM werden getrennt versioniert“; ein Release (`SPEC-067` b)) veröffentlicht Artefakte beider Matrizen, und keine Stelle nennt eine einzelne „Release-Version“. `previousVersion` ist je Artefakt (`SPEC-079`) und gehört zu einer der zwei Linien. Zwei Linien mit gleicher Nummer (BLF 0.4.0, IAM 0.4.0) wählen dieselbe Datei; die Prüfung „Liste führt jede `previousVersion`“ (Nr. 3 a), `SPEC-090`) wäre durch die Nummer der anderen Linie erfüllt, und `ERROR` bei Version ohne Datei kennt keine Linie. Das Review hat den Schlüssel gegen Linien nicht gelesen. Die DoD-Zeile („Feld und Ort“) ist erfüllt; die Lücke liegt an dem, was die Festlegung benennt, nicht an der Zusage | Architect (Schlüssel nach Linie oder Release-Version festlegen, Fall in `SC-17` oder `SPEC-090`) |
| V-2 | LOW | Plan §6 zu N-I-1 trägt „Ausgang: entfallen“ und zugleich „Die Annahme kippt beobachtbar mit der ersten zweiten Akzeptanz mit anderem `scope` …; dann ist das eine neue Entscheidung …; ein Träger-Slice entsteht nicht“. Das ist ein Re-Evaluierungs-Trigger ohne Träger (Modul 4: eine akzeptierte Annahme trägt eine ADR mit Warum und Trigger); der Ausgang gehört dann unter „akzeptiert mit Begründung“, nicht „entfallen“. Das Review (F-5) hat denselben Mangel benannt; die Nacharbeit nimmt den Träger weg, statt ihn zu nennen. Keine Wirkung auf die Spezifikation | Planner (Wortlaut des Ausgangs in der Closure-Notiz) |
| V-3 | INFO | `SPEC-071` Nr. 3 c) „Das Gate liest allein diese Liste und diese Dateien“ steht neben Nr. 2 c) (auch das Register im Repository) und neben `SC-17` mit einer `RiskAcceptance`, die `threat-model-check` führt (`SPEC-056`). Gemeint ist erkennbar „aus früheren Releases allein“; der Satz sagt „Gate“ im Singular für zwei Gates. Keine Folge für Zählung oder Status | Architect, bei Gelegenheit |
| V-4 | INFO | „Reihe lückenlos“ gilt für `SC-01` bis `SC-18`, nicht für `THR`: Lücken `THR-082` bis `THR-089` und `THR-091` bis `THR-093` (Block 080 bis 089 für `w2` vorgemerkt, 091/092 für einen anderen Slice, laut Verifikation `slice-030`); sie bestanden vor diesem Slice. `THR-080` und `THR-081` füllen den Anfang des Blocks | — |
| V-5 | INFO | `SPEC-071` Nr. 3 a) sagt als Tatsache, die Ablage durchlaufe `make gates`. Gehalten wird das nur vom Stolperdraht `.githooks/pre-push` (lokal, `--no-verify` umgeht ihn) und von der DoD jedes Slice; Nr. 3 d) nennt „wer die Ablage schreibt“ als nicht geprüft, nicht aber den Durchlauf. `THR-080` führt beides unter „Nicht verhindert“ nur als „wer die Ablage schreibt“. Kein Widerspruch zu Hook oder README | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` | durch diesen Slice unberührt, geprüft |
| ADR-, Slice-, Wellen-, Hash-Kennung in hinzugefügten Zeilen unter `spec/` | gesucht, nicht gefunden |
| `SPEC-`/`ARC-`-Kennung in den fünf Commit-Nachrichten; [LH-QA-18](../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin); Zeile `Co-Authored-By` | geprüft, in allen fünf |
| Doppelte Kennungen `THR`, `SEC`, `E2E`, `PERS-CT`, `PSEUDO-E2E`, `SC`, `PERF-GATE` | `uniq -d` leer |
| Registerzeilen `THR-016`, `-017`, `-018`, `-080`, `-081`: Zellenzahl | je 7 |
| Kollision von `THR-080`, `THR-081` mit anderen Blöcken | gesucht, nicht gefunden (nur Erwähnungen als vorgemerkt) |
| Widerspruch Exit-Codes (`SPEC-121` Nr. 4) zu `ERROR`/`FAIL` der Ablage | gesucht, nicht gefunden |
| Widerspruch `SPEC-127` Nr. 2 a) / `SC-14` zu `SPEC-198` | gesucht, nicht gefunden |
| `docs/user/`, `docs/developer/`, `SPEC-056`, `SPEC-146`, `SPEC-212` im Diff | nicht berührt |
| Suppression, gelockerte Schwelle, Stempel von Hand, `git mv` | nicht berührt |
| Zeilenlänge, Anker, `d-check` | 0 Befunde |

## Grenzen dieser Verifikation

- `make gates` und die Durchstiche sind nicht gefahren (nur Markdown; Docker nicht gestartet). Das Doku-Gate ist
  gefahren.
- Die Gates `supply-chain-check` und `release-evidence-check` existieren nicht; die Fälle `SC-17`, `SC-18` und die
  Gegenproben sind gegen den Text, nicht gegen einen Lauf gelesen.
- Die Prüfung von V-1 liest `SPEC-059`, `SPEC-067`, `SPEC-079`, `SPEC-200`; `SPEC-064` (Veröffentlichung) ist nicht im
  Ganzen auf eine Release-Version gelesen.
- Kein anderer Mensch hat gelesen (Vorbehalt oben). Die Closure-Punkte der DoD sind offen und gehören der Closure.

## Summary

0 HIGH, 1 MEDIUM, 1 LOW, 3 INFO. Beide Liefer-Punkte der DoD sind bestätigt: die Ablage der Nachweise (Datei, Liste,
Feld `record`, `ERROR` bei fehlender Ablage, Pflichtfall `SC-17`) und der Ablageort des Ankers (`SPEC-198`,
`SPEC-127` Nr. 2 a), `SC-14`, `SC-18` gleichlautend). Die Funde F-1 bis F-10 des Reviews sind am Text bestätigt,
der Schreibweg ist mit `.githooks/pre-push` und `harness/README.md` vereinbar. Neu ist V-1: Bei zwei Versionslinien
(BLF, IAM) benennt der Schlüssel `<version>` der Ablage keine Linie. `make docs-check-host` ist grün; `make gates` ist
für diesen Markdown-Diff nicht verlangt. Offen: Closure-Notiz, Register, Ausgang der Risiken, drei Paarungen.
