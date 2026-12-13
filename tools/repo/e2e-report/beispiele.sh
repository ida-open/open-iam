# beispiele.sh — die Beispiele von make e2e-report-selbsttest mit ihrem Soll (SPEC-283 Nr. 4, SPEC-089; ADR-0102).
# Gelesen von tools/repo/e2e-report-selbsttest.sh (source); jede Funktion b_<name> ist ein Beispiel. Sie aendert den
# Basisbaum (basis im Selbsttest) und nennt das Soll:
#   soll <exit>              der Exit des Werkzeugs
#   befund <zeile>           eine Zeile `befund …` auf stdout; die Menge dieser Zeilen ist genau die Menge der Angaben
#   zeile <text>             <text> steht in der Ausgabe (stdout und stderr)
#   matrix <zeile>           <zeile> ist eine Zeile von matrix.md
#   voll                     matrix.md ist genau stdin; bericht.json und berichte/ sind genau ihr Soll (unten)
#   aenderungen              der Baum bleibt mit seinen Aenderungen; sonst committet der Selbsttest sie und setzt den
#                            Commit der Laufnachweise, die auf den alten HEAD zeigen, auf den neuen
#   festschreiben            committet sofort, was das Beispiel bis dahin geaendert hat, wie danach ohne `aenderungen`
# Bei Exit 2 vor dem Schreiben entsteht kein build/e2e-report/; mit `geschrieben` entsteht er auch bei Exit 2.
# Basisbaum: Lastenheft LH-FA-01, LH-FA-02, LH-FA-03, LH-FA-26, LH-QA-01; SPEC-280 mit LH-FA-01 und LH-FA-02 (Szenario),
# LH-FA-03 „— (Gate)“, LH-FA-26 „ausgenommen“; Laeufe embedded/e2e-a/taskA und embedded/e2e-b/taskB. Fallliste:
# AlphaTest „eins“ (LH-FA-01, E2E-001, SPEC-001, LH-QA-01) und „drei“ (E2E-003) in taskA, BetaTest „zwei“ (LH-FA-02 Happy, E2E-002) in
# taskB mit Parameter, dazu der Unit-Fall UnitTest „u“ mit LH-FA-02 und POL-E2E-019; alle PASS, Exit 0.

# Eine Anforderung mit bestandenem Szenario, Ausnahme mit Klasse, ausgenommen, andere Stufe: die ganze Ausgabe.
b_voll() {
	soll 0
	voll <<-'MD'
		# E2E-Abdeckung je Komposition

		Erzeugt von `make e2e-report` (`SPEC-283` Nr. 4) aus der Fallliste von `make spec-abdeckung` und den Läufen
		der E2E-Targets; nicht von Hand ändern. Commit `@KOPF@`, Stand `sha256:d1`.
		Eine Zelle nennt die bestandenen Szenarien der Anforderung in der Komposition, „fehlend“ heißt: keines.
		„andere Stufen“ nennt Fälle außerhalb der E2E mit der Anforderung; sie zählen nicht als Szenario.

		## Matrix

		| Anforderung | embedded | andere Stufen |
		|---|---|---|
		| LH-FA-01 | E2E-001 | — |
		| LH-FA-02 | E2E-002 | POL-E2E-019 Vertragsfall OWN-ADAPTER-04 (Unit, PASS) |
		| LH-FA-03 | — (Gate) | — |
		| LH-FA-26 | ausgenommen | — |

		## Läufe

		| Komposition | Target | Lauf | runId | Exit | JUnit-Zeilen |
		|---|---|---|---|---|---|
		| embedded | e2e-a | taskA | lauf-taskA | 0 | 2 |
		| embedded | e2e-b | taskB | lauf-taskB | 0 | 2 |

		## Befunde

		Keine.
	MD
	cat >"$SOLL/bericht.json" <<-'JSON'
		{
		  "schemaVersion": 1,
		  "commit": "@KOPF@",
		  "artifactDigest": "sha256:d1",
		  "runtimes": ["embedded"],
		  "functionCoverage": {
		    "LH-FA-01": {"embedded": ["E2E-001"]},
		    "LH-FA-02": {"embedded": ["E2E-002"]},
		    "LH-FA-03": {"nachweis": "—", "klasse": "Gate"},
		    "LH-FA-26": {"nachweis": "ausgenommen"}
		  }
		}
	JSON
	cat >"$SOLL/embedded-taskB.json" <<-'JSON'
		[
		  {"schemaVersion": 1, "runId": "lauf-taskB", "commit": "@KOPF@", "artifactDigest": "sha256:d1", "scenarioId": ["E2E-002"], "runtime": "embedded", "status": "PASS", "durationMs": 1500, "evidenceRefs": ["build/e2e/embedded/taskB/junit/TEST-p.BetaTest.xml"], "toolVersion": "gradle-9", "class": "p.BetaTest", "case": "zwei(Path)[1]"},
		  {"schemaVersion": 1, "runId": "lauf-taskB", "commit": "@KOPF@", "artifactDigest": "sha256:d1", "scenarioId": ["E2E-002"], "runtime": "embedded", "status": "PASS", "durationMs": 2, "evidenceRefs": ["build/e2e/embedded/taskB/junit/TEST-p.BetaTest.xml"], "toolVersion": "gradle-9", "class": "p.BetaTest", "case": "zwei(Path)[2]"}
		]
	JSON
}

# LH-QA-21 Gegenprobe 1: ein Szenario aus dem Lauf entfernt.
b_szenario_entfernt() {
	junit taskA p.AlphaTest 'drei()|PASS'
	soll 1
	befund 'befund nicht-ausgefuehrt: embedded a/src/durchstich/p/AlphaTest.kt AlphaTest "eins"'
	befund 'befund fehlend: LH-FA-01 embedded'
	matrix '| LH-FA-01 | fehlend; E2E-001 (fehlt) | — |'
}

# Eine Anforderung, die kein E2E-Fall nennt; ein Unit-Fall mit ihr zaehlt nicht.
b_ohne_fall() {
	grep -v "$(printf '\tLH-FA-01\t')" build/spec-abdeckung/faelle.tsv >x && mv x build/spec-abdeckung/faelle.tsv
	printf 'u/src/test/p/UnitTest.kt\tUnitTest\tv\ttest\tUnit\tLH-FA-01\t-\t-\tPASS\n' >>build/spec-abdeckung/faelle.tsv
	soll 1
	befund 'befund fehlend: LH-FA-01 embedded'
	matrix '| LH-FA-01 | fehlend | UnitTest "v" (Unit, PASS) |'
}

# LH-QA-21 Gegenprobe 3, Basiskomposition: ein erwarteter Lauf fehlt.
b_lauf_fehlt() {
	rm -rf build/e2e/embedded/taskB
	soll 2
	zeile 'Lauf taskB (embedded) fehlt — make e2e-b'
}

b_lauf_ohne_exit() {
	grep -v '^exit' build/e2e/embedded/taskB/lauf.tsv >x && mv x build/e2e/embedded/taskB/lauf.tsv
	soll 2
	zeile 'ist abgebrochen'
}

b_exit_ohne_roten_fall() {
	sed -i 's/^exit\t0$/exit\t1/' build/e2e/embedded/taskB/lauf.tsv
	soll 2
	zeile 'endete mit Exit 1 ohne roten Fall'
}

b_ohne_junit() {
	rm -f build/e2e/embedded/taskB/junit/*.xml
	soll 2
	zeile 'Lauf taskB (embedded) hat keine JUnit-Zeile'
}

b_junit_unlesbar() {
	printf '<html/>\n' >build/e2e/embedded/taskB/junit/TEST-kaputt.xml
	soll 2
	zeile 'ist kein lesbarer JUnit-Bericht'
}

b_anderer_commit() {
	sed -i 's/^commit\t.*$/commit\t0000000000000000000000000000000000000000/' build/e2e/embedded/taskA/lauf.tsv
	soll 2
	zeile 'gehoert zu Commit 0000000000000000000000000000000000000000'
}

b_unsauber() {
	sed -i 's/^sauber\tja$/sauber\tnein/' build/e2e/embedded/taskA/lauf.tsv
	soll 2
	zeile 'lief auf einem Stand mit Aenderungen'
}

b_lauf_passt_nicht() {
	sed -i 's/^target\te2e-a$/target\te2e-x/' build/e2e/embedded/taskA/lauf.tsv
	soll 2
	zeile 'build/e2e/embedded/taskA/lauf.tsv passt nicht zu'
}

b_komposition_falsch() {
	printf 'wolke\te2e-c\ttaskC\n' >>tools/repo/e2e-report/laeufe.tsv
	soll 2
	zeile 'Komposition wolke ist weder embedded noch distributed'
}

b_failure() {
	junit taskA p.AlphaTest 'eins()|FAIL' 'drei()|PASS'
	soll 1
	befund 'befund nicht-bestanden: embedded taskA AlphaTest "eins" FAIL'
	befund 'befund fehlend: LH-FA-01 embedded'
	matrix '| LH-FA-01 | fehlend; E2E-001 (FAIL) | — |'
}

b_skipped() {
	junit taskA p.AlphaTest 'eins()|SKIPPED' 'drei()|PASS'
	soll 1
	befund 'befund nicht-bestanden: embedded taskA AlphaTest "eins" SKIPPED'
	befund 'befund fehlend: LH-FA-01 embedded'
}

# Eine JUnit-Zeile error: die Matrix entsteht, Exit 2.
b_error() {
	junit taskA p.AlphaTest 'eins()|ERROR' 'drei()|PASS'
	soll 2
	geschrieben
	befund 'befund fehler: embedded taskA AlphaTest "eins" ERROR'
	befund 'befund fehlend: LH-FA-01 embedded'
}

# Ein parametrisierter Fall ist PASS nur, wenn jede seiner Zeilen es ist.
b_parametrisiert() {
	junit taskB p.BetaTest 'zwei(Path)[1]|PASS' 'zwei(Path)[2]|FAIL'
	soll 1
	befund 'befund nicht-bestanden: embedded taskB BetaTest "zwei" FAIL'
	befund 'befund fehlend: LH-FA-02 embedded'
}

b_ohne_szenario() {
	junit taskB p.BetaTest 'zwei(Path)[1]|PASS' 'zwei(Path)[2]|PASS' 'vier()|PASS'
	soll 1
	befund 'befund ohne-szenario: embedded taskB BetaTest "vier"'
}

b_doppelt() {
	junit taskB p.BetaTest 'zwei(Path)[1]|PASS' 'zwei(Path)[2]|PASS'
	printf '%s\n' '<testsuite name="p.AlphaTest">' '<testcase name="eins()" classname="p.AlphaTest" time="0"/>' \
		'</testsuite>' >build/e2e/embedded/taskB/junit/TEST-p.AlphaTest.xml
	soll 1
	befund 'befund doppelt: embedded p.AlphaTest "eins()" taskA taskB'
}

b_entitaet() {
	printf 'a/src/durchstich/p/DeltaTest.kt\tDeltaTest\ta & <b>\tdurchstich\tE2E\tE2E-004\t-\t-\tnicht bewertet\n' \
		>>build/spec-abdeckung/faelle.tsv
	printf '%s\n' '<testsuite name="p.DeltaTest">' \
		'<testcase name="a &amp; &lt;b&gt;()" classname="p.DeltaTest" time="0.1"/>' '</testsuite>' \
		>build/e2e/embedded/taskA/junit/TEST-p.DeltaTest.xml
	soll 0
}

b_zweite_komposition() {
	printf 'distributed\te2e-d\ttaskD\n' >>tools/repo/e2e-report/laeufe.tsv
	lauf distributed e2e-d taskD
	junit taskD p.BetaTest 'zwei(Path)[1]|PASS' 'zwei(Path)[2]|PASS' distributed
	soll 1
	befund 'befund nicht-ausgefuehrt: distributed a/src/durchstich/p/AlphaTest.kt AlphaTest "eins"'
	befund 'befund nicht-ausgefuehrt: distributed a/src/durchstich/p/AlphaTest.kt AlphaTest "drei"'
	befund 'befund fehlend: LH-FA-01 distributed'
	matrix '| LH-FA-01 | E2E-001 | fehlend; E2E-001 (fehlt) | — |'
	matrix '| LH-FA-02 | E2E-002 | E2E-002 | POL-E2E-019 Vertragsfall OWN-ADAPTER-04 (Unit, PASS) |'
}

b_ohne_klasse() {
	sed -i 's/| — (Gate) |$/| — Gate |/' spec/specification.md
	soll 1
	befund 'befund ohne-klasse: LH-FA-03'
	befund 'befund fehlend: LH-FA-03 embedded'
}

b_unbekannte_klasse() {
	sed -i 's/| — (Gate) |$/| — (Sonstiges) |/' spec/specification.md
	soll 1
	befund 'befund ohne-klasse: LH-FA-03'
	befund 'befund fehlend: LH-FA-03 embedded'
}

b_ausnahme_unzulaessig() {
	sed -i 's/| E2E-002 (SPEC-085) → `status` |$/| ausgenommen nach LH-QA-21 |/' spec/specification.md
	soll 1
	befund 'befund ausnahme-unzulaessig: LH-FA-02'
	matrix '| LH-FA-02 | E2E-002 | POL-E2E-019 Vertragsfall OWN-ADAPTER-04 (Unit, PASS) |'
}

b_faelle_fehlen() {
	rm build/spec-abdeckung/faelle.tsv
	soll 2
	zeile 'build/spec-abdeckung/faelle.tsv fehlt — make spec-abdeckung'
}

b_spec_280_fehlt() {
	sed -i 's/^### SPEC-280 /### SPEC-279 /' spec/specification.md
	soll 2
	zeile 'hat keinen Abschnitt SPEC-280'
}

b_liste_fehlt() {
	rm tools/repo/e2e-report/laeufe.tsv
	soll 2
	zeile 'tools/repo/e2e-report/laeufe.tsv fehlt'
}

b_lastenheft_fehlt() {
	rm spec/lastenheft.md
	soll 2
	zeile 'spec/lastenheft.md fehlt'
}

b_spezifikation_fehlt() {
	rm spec/specification.md
	soll 2
	zeile 'spec/specification.md fehlt'
}

b_faelle_leer() {
	: >build/spec-abdeckung/faelle.tsv
	soll 2
	zeile 'build/spec-abdeckung/faelle.tsv fehlt — make spec-abdeckung'
}

# Die Fallliste entstand vor dem Commit HEAD (der Selbsttest datiert jeden Commit auf 2001).
b_faelle_alt() {
	touch -t 200001010000 build/spec-abdeckung/faelle.tsv
	soll 2
	zeile 'build/spec-abdeckung/faelle.tsv ist aelter als HEAD — make spec-abdeckung'
}

b_kein_commit() {
	rm -rf .git
	soll 2
	zeile 'kein Commit in'
}

# Ein Tag nach den Laeufen gesetzt und nicht committet: der Bericht gilt nicht fuer HEAD.
b_aenderungen() {
	aenderungen
	datei a/src/durchstich/p/NeuTest.kt <<-'KT'
		/** @spec E2E-009 */
	KT
	soll 2
	zeile 'der Arbeitsbaum hat Aenderungen gegen HEAD'
}

b_lastenheft_ohne_fa() {
	printf '# Lastenheft\n\n#### LH-QA-01 — Qualität\n' >spec/lastenheft.md
	soll 2
	zeile 'spec/lastenheft.md nennt keine LH-FA'
}

# Der Abschnitt SPEC-280 ohne Zeile LH-FA; die Zeile des folgenden Abschnitts zaehlt nicht.
b_spec_280_ohne_zeile() {
	awk '/^### SPEC-281/ { danach = 1 } danach || !/^\| \[LH-FA-/' spec/specification.md >x && mv x spec/specification.md
	soll 2
	zeile 'der Abschnitt SPEC-280 hat keine Zeile LH-FA'
}

b_liste_leer() {
	printf '# Laeufe\n' >tools/repo/e2e-report/laeufe.tsv
	soll 2
	zeile 'tools/repo/e2e-report/laeufe.tsv nennt keinen Lauf'
}

b_liste_ohne_task() {
	printf 'embedded\te2e-c\n' >>tools/repo/e2e-report/laeufe.tsv
	soll 2
	zeile 'Zeile ohne Komposition, Target und Task'
}

b_liste_spalte_zu_viel() {
	printf 'embedded\te2e-c\ttaskC\tx\n' >>tools/repo/e2e-report/laeufe.tsv
	soll 2
	zeile 'Zeile ohne Komposition, Target und Task'
}

# Je Feld von lauf.tsv ein Beispiel ohne das Feld.
for _feld in lauf target runtime runId commit artifactDigest sauber toolVersion; do
	eval "b_feld_fehlt_$_feld() {
		grep -v '^$_feld	' build/e2e/embedded/taskB/lauf.tsv >x && mv x build/e2e/embedded/taskB/lauf.tsv
		soll 2
		zeile 'build/e2e/embedded/taskB/lauf.tsv: Feld $_feld fehlt oder steht doppelt'
	}"
done
unset _feld

b_feld_doppelt() {
	printf 'runId\tnoch-einer\n' >>build/e2e/embedded/taskB/lauf.tsv
	soll 2
	zeile 'build/e2e/embedded/taskB/lauf.tsv: Feld runId fehlt oder steht doppelt'
}

b_lauf_name_passt_nicht() {
	sed -i 's/^lauf\ttaskA$/lauf\ttaskX/' build/e2e/embedded/taskA/lauf.tsv
	soll 2
	zeile 'build/e2e/embedded/taskA/lauf.tsv passt nicht zu'
}

b_runtime_passt_nicht() {
	sed -i 's/^runtime\tembedded$/runtime\tdistributed/' build/e2e/embedded/taskA/lauf.tsv
	soll 2
	zeile 'build/e2e/embedded/taskA/lauf.tsv passt nicht zu'
}

b_junit_ohne_klasse() {
	printf '%s\n' '<testsuite name="p.GammaTest">' '<testcase name="g()" time="0"/>' '</testsuite>' \
		>build/e2e/embedded/taskB/junit/TEST-p.GammaTest.xml
	soll 2
	zeile 'TEST-p.GammaTest.xml ist kein lesbarer JUnit-Bericht'
}

# Exit ungleich 0 mit einem roten Fall ausser FAIL: der Lauf zaehlt, der Fall ist der Befund.
b_exit_mit_skipped() {
	sed -i 's/^exit\t0$/exit\t1/' build/e2e/embedded/taskA/lauf.tsv
	junit taskA p.AlphaTest 'eins()|SKIPPED' 'drei()|PASS'
	soll 1
	befund 'befund nicht-bestanden: embedded taskA AlphaTest "eins" SKIPPED'
	befund 'befund fehlend: LH-FA-01 embedded'
}

b_exit_mit_error() {
	sed -i 's/^exit\t0$/exit\t1/' build/e2e/embedded/taskA/lauf.tsv
	junit taskA p.AlphaTest 'eins()|ERROR' 'drei()|PASS'
	soll 2
	geschrieben
	befund 'befund fehler: embedded taskA AlphaTest "eins" ERROR'
	befund 'befund fehlend: LH-FA-01 embedded'
}

# Rangfolge ERROR, FAIL, SKIPPED, PASS: das schlechtere Ergebnis zuerst, das bessere danach.
b_rang_fail_vor_skipped() {
	junit taskB p.BetaTest 'zwei(Path)[1]|FAIL' 'zwei(Path)[2]|SKIPPED'
	soll 1
	befund 'befund nicht-bestanden: embedded taskB BetaTest "zwei" FAIL'
	befund 'befund fehlend: LH-FA-02 embedded'
	matrix '| LH-FA-02 | fehlend; E2E-002 (FAIL) | POL-E2E-019 Vertragsfall OWN-ADAPTER-04 (Unit, PASS) |'
}

b_rang_error_vor_fail() {
	junit taskB p.BetaTest 'zwei(Path)[1]|ERROR' 'zwei(Path)[2]|FAIL'
	soll 2
	geschrieben
	befund 'befund fehler: embedded taskB BetaTest "zwei" ERROR'
	befund 'befund fehlend: LH-FA-02 embedded'
}

# Ein committeter Stempel, danach neu geschrieben: kein Eingang, der Bericht gilt.
b_stempel_geaendert() {
	mkdir -p stempel
	printf 'hash 1\n' >stempel/test-a
	festschreiben
	printf 'hash 2\n' >stempel/test-a
	aenderungen
	soll 0
}

# Eine committete Zeile von SPEC-280, danach geaendert.
b_spec_geaendert() {
	sed -i 's/| — (Gate) |$/| — (Prozess) |/' spec/specification.md
	aenderungen
	soll 2
	zeile 'der Arbeitsbaum hat Aenderungen gegen HEAD'
}

# Eine committete Datei ausserhalb der Eingaenge, danach geloescht.
b_datei_geloescht() {
	printf 'x\n' >NOTIZ
	festschreiben
	rm NOTIZ
	aenderungen
	soll 2
	zeile 'der Arbeitsbaum hat Aenderungen gegen HEAD'
}

# Ein Szenario mit zwei Faellen: der erste fehlt in der Komposition, der zweite ist PASS; das Szenario besteht nicht.
b_szenario_fall_fehlt_zuerst() {
	printf 'a/src/durchstich/p/AlphaTest.kt\tAlphaTest\tdrei\tdurchstich\tE2E\tE2E-001\t-\t-\tnicht bewertet\n' \
		>>build/spec-abdeckung/faelle.tsv
	junit taskA p.AlphaTest 'drei()|PASS'
	soll 1
	befund 'befund nicht-ausgefuehrt: embedded a/src/durchstich/p/AlphaTest.kt AlphaTest "eins"'
	befund 'befund fehlend: LH-FA-01 embedded'
	matrix '| LH-FA-01 | fehlend; E2E-001 (fehlt) | — |'
}

# Ein Szenario mit einem Fall ERROR und einem fehlenden: das Szenario steht als fehlt, das schlechteste Ergebnis.
b_szenario_error_und_fehlt() {
	printf 'a/src/durchstich/p/AlphaTest.kt\tAlphaTest\tdrei\tdurchstich\tE2E\tE2E-001\t-\t-\tnicht bewertet\n' \
		>>build/spec-abdeckung/faelle.tsv
	junit taskA p.AlphaTest 'eins()|ERROR'
	soll 2
	geschrieben
	befund 'befund fehler: embedded taskA AlphaTest "eins" ERROR'
	befund 'befund nicht-ausgefuehrt: embedded a/src/durchstich/p/AlphaTest.kt AlphaTest "drei"'
	befund 'befund fehlend: LH-FA-01 embedded'
	matrix '| LH-FA-01 | fehlend; E2E-001 (fehlt) | — |'
}

# Jede Klasse von „—“ und „ausgenommen“ an LH-FA-27.
b_klassen_und_27() {
	printf '\n#### LH-FA-04 — Vier\n\n#### LH-FA-05 — Fuenf\n\n#### LH-FA-06 — Sechs\n\n#### LH-FA-27 — Weitere\n' \
		>>spec/lastenheft.md
	awk '{ print } /^\| \[LH-FA-26\]/ {
		print "| [LH-FA-04](lastenheft.md#lh-fa-04--vier) | SPEC-001 | — | — (Lieferung) |"
		print "| [LH-FA-05](lastenheft.md#lh-fa-05--fuenf) | SPEC-001 | — | — (Prozess) |"
		print "| [LH-FA-06](lastenheft.md#lh-fa-06--sechs) | SPEC-001 | — | — (Dokumentation) |"
		print "| [LH-FA-27](lastenheft.md#lh-fa-27--weitere) | SPEC-001 | — | ausgenommen nach LH-QA-21 |"
	}' spec/specification.md >x && mv x spec/specification.md
	soll 0
	matrix '| LH-FA-03 | — (Gate) | — |'
	matrix '| LH-FA-04 | — (Lieferung) | — |'
	matrix '| LH-FA-05 | — (Prozess) | — |'
	matrix '| LH-FA-06 | — (Dokumentation) | — |'
	matrix '| LH-FA-26 | ausgenommen | — |'
	matrix '| LH-FA-27 | ausgenommen | — |'
}

# Ein senkrechter Strich im Gegenstand eines Befunds bricht die Tabelle der Matrix nicht.
b_strich_im_befund() {
	junit taskB p.BetaTest 'zwei(Path)[1]|PASS' 'zwei(Path)[2]|PASS'
	printf '%s\n' '<testsuite name="p.StrichTest">' '<testcase name="a|b()" classname="p.StrichTest" time="0"/>' \
		'</testsuite>' >build/e2e/embedded/taskB/junit/TEST-p.StrichTest.xml
	soll 1
	befund 'befund ohne-szenario: embedded taskB StrichTest "a|b"'
	matrix '| ohne-szenario | embedded taskB StrichTest "a\|b" |'
}
