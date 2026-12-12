# beispiele.sh — die Beispiele von make umzugsbilanz-fixtures mit ihren Sollbefunden (SPEC-544 Anm. 11 Nr. 8).
# Gelesen von tools/repo/umzugsbilanz-fixtures.sh (source); jede Funktion b_<name> ist ein Beispiel. Sie baut ihr
# Repository mit den Helfern des Laufs und nennt das Soll:
#   soll <exit>                    der Exit des Gates
#   befund <pfad> <fall> <grund>   eine Zeile `pfad: fall: grund` auf stdout; die Menge der Befundzeilen ist genau die
#                                  Menge dieser Angaben (ein Befund des Aufbaus hat den Fall -)
#   zeile <text>                   <text> steht in der Ausgabe (stdout und stderr)
#   nicht <text>                   <text> steht nicht in der Ausgabe
#   json <text> / xml <text>       <text> steht in umzugsbilanz.json bzw. umzugsbilanz.xml des Berichts
# Das Standard-Repository (repo): main mit zwei Commits, darauf der Zweig arbeit. Faelle: AlphaTest „eins“ und „zwei“
# in a/src/test, BetaTest „drei“ in a/src/durchstich, GammaTest „vier“ in b/src/test und c/src/test. Plaene: der
# Traeger docs/plan/planning/open/slice-2-traeger.md nennt in §3 AlphaTest „eins“, BetaTest „drei“ und AlphaTest
# „zwei “ (mit Leerzeichen, nicht wortgleich), GammaTest „vier“ allein in §4; der abgeschlossene
# docs/plan/planning/done/slice-3-fertig.md nennt BetaTest „drei“; die Entscheidung docs/plan/adr/0001-entscheidung.md.
# Der Plan des Umzugs ist $PLAN (in-progress/), seine Links gelten ab in-progress/.

A=a/src/test/kotlin/p/AlphaTest.kt
B=a/src/durchstich/kotlin/p/BetaTest.kt
EINS='`AlphaTest` „eins“'
ZWEI='`AlphaTest` „zwei“'
DREI='`BetaTest` „drei“'
VIER='`GammaTest` „vier“'
TRAEGER='[slice-2](../open/slice-2-traeger.md)'
FERTIG='[slice-3](../done/slice-3-fertig.md)'
ADR='[ADR-0001](../../adr/0001-entscheidung.md)'

# Fall: Wegfall, Tabelle fehlt.
b_wegfall_ohne_tabelle() {
	repo
	kt "$A" AlphaTest zwei
	commit
	soll 1
	befund "$A" "$EINS" ohne-zeile
	zeile "Wegfall aus a/src/test"
}

# Fall: unveraendert, auch mit geaenderter Datei.
b_unveraendert() {
	repo
	printf '// Kommentar\n' >>"$A"
	commit
	soll 0
}

# Fall: neu, ohne Tabelle.
b_neu() {
	repo
	kt "$A" AlphaTest eins zwei fuenf
	commit
	soll 0
}

# Fall: innerhalb des Quellsatzes verschoben (Paket und Datei), ohne Tabelle.
b_verschoben_im_ort() {
	repo
	git rm -q "$A"
	kt a/src/test/kotlin/q/Andere.kt AlphaTest eins zwei
	commit
	soll 0
}

# Fall: Quellsatz gewechselt, keine Tabelle.
b_wechsel_ohne_zeile() {
	repo
	git rm -q "$B"
	kt a/src/integration/kotlin/p/BetaTest.kt BetaTest drei
	commit
	soll 1
	befund "$B" "$DREI" ohne-zeile
	zeile "Wechsel des Quellsatzes von a/src/durchstich nach a/src/integration"
}

# Fall: Quellsatz gewechselt, Ziel gleichen Namens, Rest loest auf (gruen).
b_wechsel_gruen() {
	repo
	git rm -q "$B"
	kt a/src/integration/kotlin/p/BetaTest.kt BetaTest drei
	plan <<-ZEILEN
		| $DREI | $DREI | $ZWEI · $TRAEGER |
	ZEILEN
	commit
	soll 0
	nicht "umzugsbilanz: Hinweis:"
}

# Fall: an einem von zwei Orten weggefallen, keine Tabelle.
b_zwei_orte() {
	repo
	git rm -q c/src/test/kotlin/p/GammaTest.kt
	commit
	soll 1
	befund c/src/test/kotlin/p/GammaTest.kt "$VIER" ohne-zeile
	zeile "Wegfall aus c/src/test"
}

# Tabelle: Plan im Diff ohne Zeile fuer den Fall; die Zeile eines Falls ohne Bilanzpflicht traegt ihren Hinweis.
b_plan_ohne_zeile() {
	repo
	kt "$A" AlphaTest zwei
	plan <<-ZEILEN
		| $DREI | $DREI | Ziel hält alles |
	ZEILEN
	commit
	soll 1
	befund "$A" "$EINS" ohne-zeile
	zeile "umzugsbilanz: Hinweis: $PLAN: $DREI: Ziel haelt alles"
}

# Tabelle: Zeile in einem Plan ausserhalb des Diffs (auf main vor der Basis).
b_plan_ausserhalb_des_diffs() {
	repo
	git checkout -q main
	plan <<-ZEILEN
		| $EINS | $ZWEI | Ziel hält alles |
	ZEILEN
	commit
	git checkout -q arbeit
	git reset -q --hard main
	kt "$A" AlphaTest zwei
	commit
	soll 1
	befund "$A" "$EINS" ohne-zeile
}

# Tabelle: Zeile ausserhalb von §3, sonst gueltig.
b_zeile_ausserhalb_3() {
	repo
	kt "$A" AlphaTest zwei
	KAPITEL=4 plan <<-ZEILEN
		| $EINS | $ZWEI | Ziel hält alles |
	ZEILEN
	commit
	soll 1
	befund "$A" "$EINS" ohne-zeile
}

# Tabelle: andere Kopfzeile ist Prosa.
b_kopfzeile_anders() {
	repo
	kt "$A" AlphaTest zwei
	KOPF='| Fall | Ziel | Rest |' plan <<-ZEILEN
		| $EINS | $ZWEI | Ziel hält alles |
	ZEILEN
	commit
	soll 1
	befund "$A" "$EINS" ohne-zeile
}

# Ziel: Testmethode genannten Namens, Rest Ziel haelt alles (gruen mit Hinweis); neu und nicht verfolgt.
b_ziel_haelt_alles() {
	repo
	kt "$A" AlphaTest "eins neu" zwei
	plan <<-ZEILEN
		| $EINS | \`AlphaTest\` „eins neu“ | Ziel hält alles |
	ZEILEN
	soll 0
	zeile "umzugsbilanz: Hinweis: $PLAN: $EINS: Ziel haelt alles"
	json '"hinweise":[{"datei":"docs/plan/planning/in-progress/slice-1-umzug.md","zeile":15,'
}

# Ziel: Traeger in open/ nennt den Fall wortgleich in §3 (gruen).
b_traeger_gruen() {
	repo
	kt "$A" AlphaTest zwei
	plan <<-ZEILEN
		| $EINS | $TRAEGER | $ZWEI |
	ZEILEN
	commit
	soll 0
}

# Ziel: Traeger nennt den Fall nicht wortgleich, nennt ihn allein ausserhalb von §3.
b_traeger_nennt_nicht() {
	repo
	kt "$A" AlphaTest eins
	git rm -q c/src/test/kotlin/p/GammaTest.kt
	plan <<-ZEILEN
		| $ZWEI | $TRAEGER | $EINS |
		| $VIER | $TRAEGER | Ziel hält alles |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$ZWEI" traeger-nennt-nicht
	befund "$PLAN" "$VIER" traeger-nennt-nicht
}

# Ziel und Rest: der Plan der Zeile nennt sich selbst als Traeger.
b_traeger_selbst() {
	repo
	kt "$A" AlphaTest zwei
	plan <<-ZEILEN
		| $EINS | [selbst](slice-1-umzug.md) | [selbst](slice-1-umzug.md) |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$EINS" traeger-selbst
	befund "$PLAN" "$EINS" rest-unaufgeloest
	zeile "rest-unaufgeloest"
	zeile "traeger-selbst: $PLAN"
}

# Ziel: Traeger in done/, Traeger existiert nicht.
b_traeger_abgeschlossen_und_fehlt() {
	repo
	git rm -q "$B"
	kt "$A" AlphaTest zwei
	plan <<-ZEILEN
		| $DREI | $FERTIG | $ZWEI |
		| $EINS | [slice-9](../open/slice-9-gibt-es-nicht.md) | $ZWEI |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$DREI" traeger-abgeschlossen
	befund "$PLAN" "$EINS" traeger-fehlt
}

# Ziel: genannte Methode fehlt; genannte Methode ohne Test-Annotation.
b_testmethode_fehlt_ohne_annotation() {
	repo
	kt "$A" AlphaTest zwei -hilfe
	git rm -q "$B"
	plan <<-ZEILEN
		| $EINS | \`AlphaTest\` „gibt es nicht“ | Ziel hält alles |
		| $DREI | \`AlphaTest\` „hilfe“ | Ziel hält alles |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$EINS" testmethode-fehlt
	befund "$PLAN" "$DREI" testmethode-ohne-annotation
}

# Ziel: Gegenstand entfaellt mit aufloesender Entscheidung, Rest — (gruen mit Hinweis).
b_gegenstand_entfaellt() {
	repo
	kt "$A" AlphaTest zwei
	plan <<-ZEILEN
		| $EINS | Gegenstand entfällt: $ADR | — |
	ZEILEN
	commit
	soll 0
	zeile "umzugsbilanz: Hinweis: $PLAN: $EINS: Gegenstand entfaellt (docs/plan/adr/0001-entscheidung.md)"
}

# Ziel: Gegenstand entfaellt mit einem Link, der nicht aufloest.
b_adr_fehlt() {
	repo
	kt "$A" AlphaTest zwei
	plan <<-ZEILEN
		| $EINS | [ADR-0009](../../adr/0009-gibt-es-nicht.md) | — |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$EINS" adr-fehlt
}

# Ziel: leer, ohne Angabe, Link weder auf Plan noch auf Entscheidung, mehr als eine Angabe.
b_ziel_leer_form_mehrdeutig() {
	repo
	kt "$A" AlphaTest
	git rm -q "$B" c/src/test/kotlin/p/GammaTest.kt
	plan <<-ZEILEN
		| $EINS |  | Ziel hält alles |
		| $ZWEI | folgt im naechsten Slice | Ziel hält alles |
		| $DREI | [Notiz](../README.md) | Ziel hält alles |
		| $VIER | \`GammaTest\` „vier“ · $TRAEGER | Ziel hält alles |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$EINS" ziel-leer
	befund "$PLAN" "$ZWEI" ziel-form
	befund "$PLAN" "$DREI" ziel-form
	befund "$PLAN" "$VIER" ziel-mehrdeutig
}

# Rest: leer; „hält keiner“ und „KEIN FALL“ (Quellsatz gewechselt × Zeile vorhanden × Rest verboten).
b_rest_leer_und_verboten() {
	repo
	git rm -q "$B"
	kt a/src/integration/kotlin/p/BetaTest.kt BetaTest drei
	kt "$A" AlphaTest
	plan <<-ZEILEN
		| $DREI | $DREI | hält keiner |
		| $EINS | $TRAEGER | KEIN FALL |
		| $ZWEI | $DREI |  |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$DREI" rest-verboten
	befund "$PLAN" "$EINS" rest-verboten
	befund "$PLAN" "$ZWEI" rest-leer
}

# Rest: — ohne Entscheidung im Ziel; nach einer Entscheidung etwas anderes als —.
b_rest_entfall() {
	repo
	kt "$A" AlphaTest
	plan <<-ZEILEN
		| $EINS | $TRAEGER | — |
		| $ZWEI | $ADR | $EINS |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$EINS" rest-entfall
	befund "$PLAN" "$ZWEI" rest-entfall
}

# Rest: ein Eintrag loest nicht auf, eine Entscheidung im Rest, ein leerer Eintrag.
b_rest_unaufgeloest() {
	repo
	kt "$A" AlphaTest
	git rm -q "$B"
	plan <<-ZEILEN
		| $EINS | $TRAEGER | $DREI · \`AlphaTest\` „gibt es nicht“ |
		| $ZWEI | $DREI | $ADR |
		| $DREI | $TRAEGER | $DREI · |
	ZEILEN
	kt a/src/integration/kotlin/p/BetaTest.kt BetaTest drei
	commit
	soll 1
	befund "$PLAN" "$EINS" rest-unaufgeloest
	befund "$PLAN" "$ZWEI" rest-unaufgeloest
	befund "$PLAN" "$DREI" rest-unaufgeloest
}

# Exit und Bericht: zwei Befunde einer Zeile; JSON und JUnit XML.
b_zwei_befunde_einer_zeile() {
	repo
	kt "$A" AlphaTest zwei
	plan <<-ZEILEN
		| $EINS | \`AlphaTest\` „gibt es nicht“ | hält keiner |
	ZEILEN
	commit
	soll 1
	befund "$PLAN" "$EINS" testmethode-fehlt
	befund "$PLAN" "$EINS" rest-verboten
	json '{"gate":"umzugsbilanz","status":"FAIL",'
	json '"ruleId":"testmethode-fehlt","modul":"docs/plan/planning/in-progress/slice-1-umzug.md"'
	json '"bilanz":[{"fall":"`AlphaTest` „eins“","ort":"a/src/test","art":"Wegfall aus a/src/test",'
	xml '<testsuite name="umzugsbilanz" tests="1" failures="1" errors="0">'
	xml '<testcase classname="a/src/test" name="`AlphaTest` „eins“"><failure message='
}

# Basis: main mit Vorgaenger, direkter Commit, weggefallen ohne Tabelle.
b_main_mit_vorgaenger() {
	repo
	git checkout -q main
	kt "$A" AlphaTest zwei
	commit
	soll 1
	befund "$A" "$EINS" ohne-zeile
	zeile "(HEAD^1, HEAD liegt auf main)"
}

# Basis: main nach dem Merge eines Zweigs, der einen Fall entfernt.
b_main_nach_merge() {
	repo
	kt "$A" AlphaTest zwei
	commit
	git checkout -q main
	git merge -q --no-ff -m merge arbeit
	soll 1
	befund "$A" "$EINS" ohne-zeile
	zeile "(HEAD^1, HEAD liegt auf main)"
}

# Basis: main ohne Vorgaenger (gruen, nichts zu pruefen).
b_main_ohne_vorgaenger() {
	leeres_repo
	kt "$A" AlphaTest eins
	commit
	soll 0
	zeile "umzugsbilanz: Hinweis: HEAD hat keinen Vorgaenger, nichts zu pruefen"
}

# Basis: main fehlt, origin/main vorhanden; weggefallen ohne Tabelle (rot, Basis aus origin/main).
b_origin_main() {
	klon
	git checkout -q -b arbeit
	git branch -q -D main
	kt "$A" AlphaTest zwei
	commit
	soll 1
	befund "$A" "$EINS" ohne-zeile
	zeile "Referenz origin/main"
}

# Basis: weder main noch origin/main.
b_keine_referenz() {
	repo
	git branch -q -m main stamm
	soll 2
	befund - - keine-referenz
}

# Basis: kein gemeinsamer Vorfahr.
b_kein_vorfahr() {
	repo
	git checkout -q --orphan fremd
	commit
	soll 2
	befund - - kein-vorfahr
}

# Basis: flacher Klon ohne Basis.
b_flacher_klon() {
	FLACH=1 klon
	soll 2
	befund - - flacher-klon
}

# Quelltext: Klassenkopf mit val und var im primaeren Konstruktor; die innere Klasse traegt ihre Faelle, auch wenn die
# aeussere eine Methode gleichen Namens hat.
b_konstruktor() {
	repo
	git checkout -q main
	datei a/src/test/kotlin/p/DTest.kt <<-'KT'
		package p

		class DTest(@TempDir val dir: Path, var n: Int = 0) {
		    @Test fun d1() {}
		}

		class ETest {
		    @Test fun e1() {}

		    inner class Sub(val x: Int) {
		        @Test fun e1() {}
		    }
		}
	KT
	commit
	git checkout -q -B arbeit
	datei a/src/test/kotlin/p/DTest.kt <<-'KT'
		package p

		class DTest(@TempDir val dir: Path, var n: Int = 0) {
		    @Test fun d1() {}
		}

		class ETest {
		    @Test fun e1() {}

		    inner class Sub(val x: Int) {
		    }
		}
	KT
	commit
	soll 1
	befund a/src/test/kotlin/p/DTest.kt '`Sub` „e1“' ohne-zeile
	nicht klasse-unerkannt
}

# Quelltext: Klasse unter @Nested neben einem Befund (Exit 2 vor Exit 1, beide genannt).
b_nested_und_befund() {
	repo
	datei "$A" <<-'KT'
		package p

		class AlphaTest {
		    @Test
		    fun zwei() {}

		    @Nested
		    inner class Innen {
		        @Test fun innen() {}
		    }
		}
	KT
	commit
	soll 2
	befund "$A" - nested
	befund "$A" "$EINS" ohne-zeile
}

# Quelltext: Annotation ohne erkennbare Methode; Fall ohne umgebende Klasse.
b_quelltext_unlesbar() {
	repo
	datei a/src/test/kotlin/p/Unlesbar.kt <<-'KT'
		package p

		class UnlesbarTest {
		    @Test
		    val keineMethode = 1
		}

		@Test
		fun ohneKlasse() {}
	KT
	commit
	soll 2
	befund a/src/test/kotlin/p/Unlesbar.kt - methode-unerkannt
	befund a/src/test/kotlin/p/Unlesbar.kt - klasse-unerkannt
	zeile "Zeile 4"
	zeile "Zeile 8"
}

# Erkennung: eine abweichende Selbstprobe (Erkennung mit geaendertem Quelltext der Probe) ergibt Exit 2.
b_selbstprobe() {
	repo
	sed 's/^    fun einfach() {$/    fun anders() {/' "$PRUEFER" >"$WEG/kaputt.sh"
	PRUEFER_LAUF="$WEG/kaputt.sh"
	soll 2
	befund - - selbstprobe
	zeile "Selbstprobe weicht ab"
}

# Basis: ein git ohne --is-shallow-repository gibt die Option woertlich aus; das Gate endet mit Exit 2.
b_flach_unbekannt() {
	FLACH=1 klon
	sed 's/^flach="$(git rev-parse --is-shallow-repository)"/flach="$(echo --is-shallow-repository)"/' "$PRUEFER" \
		>"$WEG/alt.sh"
	PRUEFER_LAUF="$WEG/alt.sh"
	soll 2
	zeile "antwortet nicht mit true oder false: --is-shallow-repository"
	nicht "Hinweis"
}

# Lauf aus einem Unterverzeichnis: dasselbe Ergebnis wie aus der Wurzel.
b_unterverzeichnis() {
	repo
	kt "$A" AlphaTest zwei
	commit
	LAUF_IN=a/src
	soll 1
	befund "$A" "$EINS" ohne-zeile
}

# Ein scheiterndes git mitten in der Kette (Objekt der Basis fehlt) ergibt Exit 2, nie gruen.
b_git_scheitert() {
	repo
	kt "$A" AlphaTest zwei
	commit
	objekt="$(git rev-parse "main:$A")"
	rm -f ".git/objects/${objekt:0:2}/${objekt:2}"
	soll 2
	zeile "umzugsbilanz: git grep scheitert"
}
