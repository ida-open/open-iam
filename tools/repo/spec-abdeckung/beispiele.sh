# beispiele.sh — die Beispiele von make spec-abdeckung-selbsttest mit ihrem Soll (SPEC-545 Anm. 12 Nr. 5).
# Gelesen von tools/repo/spec-abdeckung-selbsttest.sh (source); jede Funktion b_<name> ist ein Beispiel. Sie ergaenzt
# den Basisbaum (basis im Selbsttest) und nennt das Soll:
#   soll <exit>              der Exit des Werkzeugs
#   faelle                   die Zeilen der Fallliste ohne Kopf und ohne Vertragsfaelle, aus stdin, Felder durch `;`;
#                            ohne Aufruf ist dieser Teil der Fallliste leer
#   mit_vertrag              die Vertragsfaelle gehoeren zum Vergleich der Fallliste
#   befund <zeile>           eine Befundzeile auf stdout; die Menge der Befundzeilen ist genau die Menge dieser Angaben
#   zeile <text>             <text> steht in der Ausgabe (stdout und stderr)
#   nicht_zeile <text>       <text> fehlt in der Ausgabe
#   matrix <zeile>           <zeile> ist eine Zeile der Matrix
#   nicht_matrix <zeile>     <zeile> ist keine Zeile der Matrix
#   voll                     die Matrix ist genau stdin
#   matrix_unveraendert      Byte-Vergleich mit der vor dem Lauf abgelegten Matrix
#   ohne_matrix              bei einem Linkbefund entsteht keine Matrix
#   integrationszeilen      die Integrationszeilen in ihrer erwarteten Reihenfolge, aus stdin
#   $SOLL/bin                Verzeichnis, das vorn im PATH des Laufs steht
# Bei Exit 2 entsteht weder Fallliste noch Matrix.
# Basisbaum: Lastenheft LH-FA-01 (Anker mit Ö und Satzzeichen), LH-FA-02, LH-QA-01, LH-RB-01, Tabellenzeile LAS-01;
# Spezifikation LH-FA-01.a, Ueberschrift LH-FA-03, SPEC-001 (Ueberschrift), SPEC-002 (Tabellenzeile), Katalog
# REG-E2E-016 (Code-Span) und SEC-01, Tabellenzeile LH-FA-77, SPEC-998 und SPEC-997 im Zaun, §7 mit SPEC-003 und
# SPEC-004 in der ersten Tabelle, danach SPEC-005 und SPEC-006; definiert sind davon allein die nach Anm. 12 Nr. 1 a)
# definierenden, nicht LAS-01, LH-FA-03, LH-FA-77, SPEC-998 und SPEC-997. Herkunft:
# a PASS (uebernommen), f FAIL, g PASS (gelaufen, jdk25). Vertragsfaelle des Moduls k: K-CT-01 PASS, K-CT-02 FAIL.

A=a/src/test/kotlin/p
A1="$A/AlphaTest.kt"
LINK='[LH-FA-01](../../spec/lastenheft.md#lh-fa-01--öffentliche-api-kern-teil-a-und-cloud--und-ziel)'

# Form, Art, Bloecke: die ganze Matrix.
b_voll() {
	datei "$A1" <<-'KT'
		package p

		import org.junit.jupiter.api.Test

		/**
		 * Klasse mit Tag.
		 *
		 * @spec SPEC-001 Nr. 1
		 */
		class AlphaTest {
		    /** @spec LH-FA-01 Boundary Nr. 2 */
		    @Test
		    fun `eins`() {
		    }

		    @Test
		    fun zwei() {
		    }
		}
	KT
	datei b/src/integration/kotlin/p/BetaTest.kt <<-'KT'
		/** @spec SPEC-003 */
		class BetaTest {
		    @Test
		    fun drei() {
		    }
		}
	KT
	datei c/src/durchstich/kotlin/p/GammaTest.kt <<-'KT'
		class GammaTest {
		    /**
		     * @spec REG-E2E-016
		     * @spec LH-FA-01.a
		     */
		    @Test
		    fun vier() {
		    }
		}
	KT
	datei f/src/test/kotlin/p/DeltaTest.kt <<-'KT'
		class DeltaTest {
		    /** @spec LH-QA-01 */
		    @Test
		    fun fuenf() {
		    }
		}
	KT
	soll 0
	mit_vertrag
	faelle <<-'TSV'
		-;-;-;-;Contract;K-CT-01;-;port-k memory;PASS
		-;-;-;-;Contract;K-CT-02;-;port-k memory;FAIL
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-FA-01;Boundary;Nr. 2;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SPEC-001;-;Nr. 1;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;zwei;test;Unit;SPEC-001;-;Nr. 1;PASS
		b/src/integration/kotlin/p/BetaTest.kt;BetaTest;drei;integration;Integration;SPEC-003;-;-;nicht bewertet
		c/src/durchstich/kotlin/p/GammaTest.kt;GammaTest;vier;durchstich;E2E;LH-FA-01.a;-;-;nicht bewertet
		c/src/durchstich/kotlin/p/GammaTest.kt;GammaTest;vier;durchstich;E2E;REG-E2E-016;-;-;nicht bewertet
		f/src/test/kotlin/p/DeltaTest.kt;DeltaTest;fuenf;test;Unit;LH-QA-01;-;-;FAIL
	TSV
	voll <<-MD
		# Abdeckung der Festlegungen

		Erzeugt von \`make spec-abdeckung\` nach \`SPEC-545\` Anm. 12; nicht von Hand ändern. Zu lesen gegen
		[\`spec/lastenheft.md\`](../../spec/lastenheft.md) und [\`spec/specification.md\`](../../spec/specification.md).
		Unit und Contract zählen bestandene Fälle, Integration und E2E getaggte Fälle ohne Ergebnis. Ob ein Fall die
		Festlegung prüft, die sein Tag nennt, sagt die Matrix nicht.

		## Festlegungen mit Fällen

		| Festlegung | Unit | Contract | Integration | E2E |
		|---|---|---|---|---|
		| [K-CT-01](../../spec/specification.md#spec-001--eins) | 0 | 1 | 0 | 0 |
		| [K-CT-02](../../spec/specification.md#spec-001--eins) | 0 | 0 | 0 | 0 |
		| $LINK Boundary | 1 | 0 | 0 | 0 |
		| [LH-FA-01.a](../../spec/specification.md#lh-fa-01a--verfeinerung-eins) | 0 | 0 | 0 | 1 |
		| [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--qualität) | 0 | 0 | 0 | 0 |
		| [REG-E2E-016](../../spec/specification.md#spec-001--eins) | 0 | 0 | 0 | 1 |
		| [SPEC-001](../../spec/specification.md#spec-001--eins) | 2 | 0 | 0 | 0 |
		| [SPEC-003](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) | 0 | 0 | 1 | 0 |

		## Ohne Nachweis

		| Festlegung |
		|---|
		| $LINK Happy |
		| $LINK Negative |
		| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--zweite-anforderung) Boundary |
		| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--zweite-anforderung) Happy |
		| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--zweite-anforderung) Negative |
		| [SPEC-002](../../spec/specification.md#spec-001--eins) |
		| [SPEC-005](../../spec/specification.md#spec-005--fünf) |
		| [SPEC-006](../../spec/specification.md#spec-005--fünf) |

		## Allein außerhalb von \`make test\`

		| Festlegung | Integration | E2E |
		|---|---|---|
		| [LH-FA-01.a](../../spec/specification.md#lh-fa-01a--verfeinerung-eins) | 0 | 1 |
		| [REG-E2E-016](../../spec/specification.md#spec-001--eins) | 0 | 1 |
		| [SPEC-003](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) | 1 | 0 |

		## Integrationsnachweis je Einheit

		Der Status gilt je Einheit. Das fallgenaue E2E-Ergebnis steht im Laufbericht von \`make e2e-report\`.

		| Integrationseinheit | Status | Beleg oder Hinweis |
		|---|---|---|

		## Festlegungen eines Werkzeugs

		| Festlegung |
		|---|
		| [SPEC-004](../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) |

		## Getaggt, nicht bestanden

		| Art | Datei | Klasse | Fall | Kennung | Ergebnis |
		|---|---|---|---|---|---|
		| Contract | - | - | - | [K-CT-02](../../spec/specification.md#spec-001--eins) | FAIL |
		| Unit | f/src/test/kotlin/p/DeltaTest.kt | DeltaTest | fuenf | [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--qualität) | FAIL |

		## Befunde

		Keine.
	MD
}

# Form: Annotationen zwischen KDoc und Klasse, auch ueber mehrere Zeilen.
b_klasse_mit_annotationen() {
	datei "$A1" <<-'KT'
		/** @spec SPEC-002 */
		@TestInstance(TestInstance.Lifecycle.PER_CLASS)
		@ExtendWith(
		    Eins::class,
		    Zwei::class,
		)
		internal class AlphaTest {
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SPEC-002;-;-;PASS
	TSV
}

# Form: Vereinigung von Klasse und Fall; gleiche Kennung einmal mit Freitext des Falls, anderes Kriterium getrennt.
b_vereinigung() {
	datei "$A1" <<-'KT'
		/**
		 * @spec SPEC-001 Klasse
		 * @spec LH-FA-01 Happy
		 */
		class AlphaTest {
		    /**
		     * @spec SPEC-001 Fall
		     * @spec LH-FA-01 Negative
		     */
		    @Test
		    fun eins() {
		    }

		    @Test
		    fun zwei() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-FA-01;Happy;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-FA-01;Negative;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SPEC-001;-;Fall;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;zwei;test;Unit;LH-FA-01;Happy;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;zwei;test;Unit;SPEC-001;-;Klasse;PASS
	TSV
	matrix "| $LINK Happy | 2 | 0 | 0 | 0 |"
	matrix "| $LINK Negative | 1 | 0 | 0 | 0 |"
}

# Form: LH-FA-<NN> je Kriterium unter Ohne Nachweis; ein Tag ohne Kriterium hat eine eigene Zeile und deckt keines.
b_kriterium_ohne_nachweis() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec LH-FA-02 Happy
		     * @spec LH-FA-01
		     */
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-FA-01;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-FA-02;Happy;-;PASS
	TSV
	local zwei='[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--zweite-anforderung)'
	matrix "| $LINK | 1 | 0 | 0 | 0 |"
	matrix "| $zwei Happy | 1 | 0 | 0 | 0 |"
	matrix "| $zwei Boundary |"
	matrix "| $zwei Negative |"
	matrix "| $LINK Happy |"
	matrix "| $LINK Boundary |"
	matrix "| $LINK Negative |"
	nicht_matrix "| $zwei Happy |"
	nicht_matrix "| $zwei |"
	nicht_matrix "| $LINK |"
	zeile "spec-abdeckung: 1 Faelle mit Kennung, 10 Festlegungen ohne Nachweis, 0 Befunde"
}

# Form: Kriterium allein nach LH-FA-<NN> und allein in der Schreibweise der Spezifikation; LH-RB-<NN> steht, wenn
# ein Fall es nennt.
b_kriterium() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec SPEC-001 Happy
		     * @spec LH-FA-01.a Negative
		     * @spec LH-FA-02 Boundary   Nr.	3
		     * @spec LH-FA-01 happy
		     * @spec LH-QA-01 Negative
		     * @spec LH-RB-01
		     */
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-FA-01;-;happy;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-FA-01.a;-;Negative;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-FA-02;Boundary;Nr. 3;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-QA-01;-;Negative;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LH-RB-01;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SPEC-001;-;Happy;PASS
	TSV
	matrix "| [LH-RB-01](../../spec/lastenheft.md#lh-rb-01--rand) | 1 | 0 | 0 | 0 |"
}

# Form: einzeiliges KDoc vor einer Annotation in derselben Zeile wie fun; Javadoc an einer Java-Methode.
b_einzeilig_und_java() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /** @spec SPEC-001 */
		    @Test fun `eins mit Leerzeichen`() {
		    }
		}
	KT
	datei a/src/test/java/p/JavaTest.java <<-'JAVA'
		public class JavaTest {
		    /**
		     * @spec SPEC-002
		     */
		    @org.junit.jupiter.api.Test
		    void zwei() {
		    }
		}
	JAVA
	soll 0
	faelle <<-'TSV'
		a/src/test/java/p/JavaTest.java;JavaTest;zwei;test;Unit;SPEC-002;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins mit Leerzeichen;test;Unit;SPEC-001;-;-;PASS
	TSV
}

# Form: was kein Tag ist — Zeilenkommentar, Blockkommentar ein- und mehrzeilig, @spec mitten in der Zeile, anderes
# Wort, Name.
b_kein_tag() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    // @spec SPEC-001
		    @Test
		    fun eins() {
		    }

		    /* @spec SPEC-001 */
		    @Test
		    fun zwei() {
		    }

		    /**
		     * Siehe @spec SPEC-001.
		     * @specification SPEC-001
		     */
		    @Test
		    fun `drei SPEC-002`() {
		        // @spec SPEC-001
		    }

		    /*
		     * @spec SPEC-001
		     */
		    @Test
		    fun vier() {
		    }
		}
	KT
	soll 0
}

# Art: @Disabled am Fall, qualifiziert, und an der Klasse ergibt `nicht gelaufen`; ein Fall ohne bleibt PASS.
b_disabled() {
	datei "$A1" <<-'KT'
		/** @spec SPEC-001 */
		class AlphaTest {
		    @Disabled
		    @Test
		    fun eins() {
		    }

		    @org.junit.jupiter.api.Disabled("Grund")
		    @Test
		    fun zwei() {
		    }

		    @Test
		    fun drei() {
		    }
		}
	KT
	datei "$A/BetaTest.kt" <<-'KT'
		/** @spec SPEC-002 */
		@Disabled
		class BetaTest {
		    @Test
		    fun vier() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;drei;test;Unit;SPEC-001;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SPEC-001;-;-;nicht gelaufen
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;zwei;test;Unit;SPEC-001;-;-;nicht gelaufen
		a/src/test/kotlin/p/BetaTest.kt;BetaTest;vier;test;Unit;SPEC-002;-;-;nicht gelaufen
	TSV
	matrix "| [SPEC-001](../../spec/specification.md#spec-001--eins) | 1 | 0 | 0 | 0 |"
	matrix "| Unit | a/src/test/kotlin/p/AlphaTest.kt | AlphaTest | eins | [SPEC-001](../../spec/specification.md#spec-001--eins) | nicht gelaufen |"
}

# Kennung: Erste Spalte mit horizontaler Einrueckung; Freitext aendert den Schluessel nicht.
b_katalogtabellen() {
	cat >>spec/specification.md <<-'MD'

		### SPEC-299 — Eigener Adapter

		5. Stelle des Verweises mit anschließendem Freitext

		| ID | Fall |
		|---|---|
		| KAT-01 | Ebene Tabelle |

		1. Eingerueckte Tabelle:

		   | ID | Fall |
		   |---|---|
		   | `KAT-02` | Leerzeichen |
	MD
	printf '%s\n' $'\t| KAT-03 | Tabulator |' $' \t | `KAT-04` | Gemischt |' \
		'   | KAT-05 | Im Freitext des Tags |' >>spec/specification.md
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec KAT-01
		     * @spec KAT-02
		     * @spec KAT-03
		     * @spec KAT-04
		     * @spec SPEC-299 Nr. 5 Vertragsfall KAT-05
		     */
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;KAT-01;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;KAT-02;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;KAT-03;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;KAT-04;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SPEC-299;-;Nr. 5 Vertragsfall KAT-05;PASS
	TSV
	matrix '| [KAT-01](../../spec/specification.md#spec-299--eigener-adapter) | 1 | 0 | 0 | 0 |'
	matrix '| [KAT-02](../../spec/specification.md#spec-299--eigener-adapter) | 1 | 0 | 0 | 0 |'
	matrix '| [KAT-03](../../spec/specification.md#spec-299--eigener-adapter) | 1 | 0 | 0 | 0 |'
	matrix '| [KAT-04](../../spec/specification.md#spec-299--eigener-adapter) | 1 | 0 | 0 | 0 |'
	matrix '| [SPEC-299](../../spec/specification.md#spec-299--eigener-adapter) | 1 | 0 | 0 | 0 |'
	nicht_matrix '| [KAT-05](../../spec/specification.md#spec-299--eigener-adapter) | 1 | 0 | 0 | 0 |'
}

# Befund: Die erste Spalte eines Zitats oder Codebeispiels definiert keine Kennung.
b_katalog_im_beispiel() {
	cat >>spec/specification.md <<-'MD'

		> | ID | Fall |
		> |---|---|
		> | `DEMO-CT-01` | Zitat |

		1. Codebeispiel:

		   ````text
		   ```
		   | `DEMO-CT-02` | Code nach kuerzerer Marke |
		   ~~~~
		   | `DEMO-CT-05` | Code nach fremder Marke |
		   ````

		   ~~~text
		   | `DEMO-CT-03` | Code in Tilden-Zaun |
		   ~~~
	MD
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec DEMO-CT-01
		     * @spec DEMO-CT-02
		     * @spec DEMO-CT-03
		     * @spec DEMO-CT-04
		     * @spec DEMO-CT-05
		     */
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 1
	befund "$A1:3: nicht-definiert: DEMO-CT-01"
	befund "$A1:4: nicht-definiert: DEMO-CT-02"
	befund "$A1:5: nicht-definiert: DEMO-CT-03"
	befund "$A1:6: nicht-definiert: DEMO-CT-04"
	befund "$A1:7: nicht-definiert: DEMO-CT-05"
}

# Die Oeffnung kann Teil des Listenpunkts sein. Der Zaun endet an einer eigenen passenden Marke.
b_codezaun_am_listenmarker() {
	cat >>spec/specification.md <<-'MD'

		1. ```text
		   | FENCE-DEMO-01 | Zaun am nummerierten Punkt |
		   - ```
		   | FENCE-DEMO-02 | Hinter einem Listenmarker im Zaun |
		   ``` fortsetzung
		   | FENCE-DEMO-03 | Hinter einer Marke mit Textrest |
		   ```

		123456789) ~~~text
		           | FENCE-DEMO-04 | Zaun am Punkt mit Klammer |
		           ~~~

		+	~~~text
		  | FENCE-DEMO-05 | Zaun nach Plus |
		  ~~~

		* ```text
		  | FENCE-DEMO-06 | Zaun nach Stern |
		  ```

		- ```text
		  | FENCE-DEMO-07 | Zaun nach Bindestrich |
		  ```

		| ID | Fall |
		|---|---|
		| LIST-CAT-01 | Tabelle nach den Zaeunen |
	MD
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec FENCE-DEMO-01
		     * @spec FENCE-DEMO-02
		     * @spec FENCE-DEMO-03
		     * @spec FENCE-DEMO-04
		     * @spec FENCE-DEMO-05
		     * @spec FENCE-DEMO-06
		     * @spec FENCE-DEMO-07
		     * @spec LIST-CAT-01
		     */
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 1
	befund "$A1:3: nicht-definiert: FENCE-DEMO-01"
	befund "$A1:4: nicht-definiert: FENCE-DEMO-02"
	befund "$A1:5: nicht-definiert: FENCE-DEMO-03"
	befund "$A1:6: nicht-definiert: FENCE-DEMO-04"
	befund "$A1:7: nicht-definiert: FENCE-DEMO-05"
	befund "$A1:8: nicht-definiert: FENCE-DEMO-06"
	befund "$A1:9: nicht-definiert: FENCE-DEMO-07"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LIST-CAT-01;-;-;PASS
	TSV
	matrix '| [LIST-CAT-01](../../spec/specification.md#spec-005--fünf) | 1 | 0 | 0 | 0 |'
}

# Mehr als neun Ziffern oder fehlender Abstand lassen die Marke im Text stehen.
b_zaunmarke_nach_text() {
	cat >>spec/specification.md <<-'MD'

		1.```text

		| ID | Fall |
		|---|---|
		| LIST-CAT-02 | Tabelle hinter Text ohne Abstand |

		1234567890. ~~~text

		| ID | Fall |
		|---|---|
		| LIST-CAT-03 | Tabelle hinter Text mit zehn Ziffern |
	MD
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec LIST-CAT-02
		     * @spec LIST-CAT-03
		     */
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LIST-CAT-02;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;LIST-CAT-03;-;-;PASS
	TSV
	matrix '| [LIST-CAT-02](../../spec/specification.md#spec-005--fünf) | 1 | 0 | 0 | 0 |'
	matrix '| [LIST-CAT-03](../../spec/specification.md#spec-005--fünf) | 1 | 0 | 0 | 0 |'
}

# Art: Ergebnis der Einheit gleich mit welcher Entscheidung und welchem JDK.
b_herkunft() {
	datei g/src/test/kotlin/p/GammaTest.kt <<-'KT'
		/** @spec SPEC-005 */
		class GammaTest {
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		g/src/test/kotlin/p/GammaTest.kt;GammaTest;eins;test;Unit;SPEC-005;-;-;PASS
	TSV
	matrix '| [SPEC-005](../../spec/specification.md#spec-005--fünf) | 1 | 0 | 0 | 0 |'
}

# Art: anderer Quellsatz, Projekt ohne Herkunft, Klasse ohne Fall zaehlen nicht und stehen als Hinweis.
b_zaehlt_nicht() {
	datei a/src/messung/kotlin/p/MessTest.kt <<-'KT'
		/** @spec SPEC-001 */
		class MessTest {
		    @Test
		    fun eins() {
		    }
		}
	KT
	datei x/src/test/kotlin/p/FremdTest.kt <<-'KT'
		class FremdTest {
		    /** @spec SPEC-001 */
		    @Test
		    fun zwei() {
		    }

		    /** Prüft SEC-01. */
		    @Test
		    fun ohneTag() {
		    }
		}
	KT
	datei "$A/Hilfe.kt" <<-'KT'
		/** @spec SPEC-001 */
		class Hilfe {
		    fun drei() {
		    }
		}
	KT
	soll 0
	zeile "spec-abdeckung: Hinweis: a/src/messung/kotlin/p/MessTest.kt: MessTest \"eins\": Quellsatz messung hat keine Art"
	zeile 'FremdTest "zwei": Projekt x hat keine Zeile in der Herkunft'
	nicht_zeile 'FremdTest "ohneTag":'
	nicht_matrix '| [SEC-01](../../spec/specification.md#spec-001--eins) | 0 | 0 | 0 | 0 |'
	zeile "spec-abdeckung: Hinweis: $A/Hilfe.kt: Klasse Hilfe traegt einen Tag und hat keinen erkannten Fall"
	matrix "| [SPEC-001](../../spec/specification.md#spec-001--eins) |"
}

# Form: Fallname in Backticks mit einem Schluesselwort einer Klasse; Rest der Schlusszeile einer mehrzeiligen
# Annotation (weitere Annotation, Deklaration).
b_randformen() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /** @spec SPEC-001 */
		    @Test
		    fun `enum Wert bleibt`() {
		    }

		    /** @spec SPEC-002 */
		    @ParameterizedTest
		    @ValueSource(
		        strings = ["a"],
		    ) @Disabled
		    fun zwei(s: String) {
		    }

		    /** @spec SPEC-005 */
		    @Test
		    @Tag(
		        "x",
		    ) fun drei() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;drei;test;Unit;SPEC-005;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;enum Wert bleibt;test;Unit;SPEC-001;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;zwei;test;Unit;SPEC-002;-;-;nicht gelaufen
	TSV
}

# Ausgabe: `|` in Datei, Klasse und Fall einer Zeile der Matrix steht maskiert.
b_maskierung() {
	datei f/src/test/kotlin/p/DeltaTest.kt <<-'KT'
		class DeltaTest {
		    /** @spec LH-QA-01 */
		    @Test
		    fun `a | b`() {
		    }
		}
	KT
	soll 0
	faelle <<-'TSV'
		f/src/test/kotlin/p/DeltaTest.kt;DeltaTest;a | b;test;Unit;LH-QA-01;-;-;FAIL
	TSV
	local qa='[LH-QA-01](../../spec/lastenheft.md#lh-qa-01--qualität)'
	matrix "| Unit | f/src/test/kotlin/p/DeltaTest.kt | DeltaTest | a \\| b | $qa | FAIL |"
}

# Je Tag folgt ein Fall auf drei Zeilen. Der Tag des i-ten Falls steht in Zeile 3*i-1.
stellen_tags() {
	local i=0 tag
	{
		printf 'class AlphaTest {\n'
		while IFS= read -r tag; do
			i=$((i + 1))
			printf '    /** @spec %s */\n    @Test\n    fun stelle%02d() {}\n' "$tag" "$i"
		done
		printf '}\n'
	} | datei "$A1"
}

# Stellen in Überschrift, Anmerkung und gebundener Tabelle zählen mit vollständigem Freitext.
b_stellen_gueltig() {
	cat >>spec/specification.md <<-'MD'

		### SPEC-110 — Stellenformen

		- a) Frei
		- (b) Frei mit Klammer
		- c) Frei

		1. Erste Nummer
		   - a) Eingerückt

		   | Kopf | Wert |
		   |---|---|
		   | Zeile | Wert |

		- (b) Linksbündig nach der Tabelle
		- c) Unter Nummer 1

		2. Zweite Nummer
		3. Dritte Nummer
		9999999999999999. Hohe Nummer
		10000000000000000. Ihr Nachfolger

		Anm. 1: Gliederung unter Anmerkung.

		- a) Frei unter Anmerkung
		1. Nummer unter Anmerkung
		   - a) Buchstabe unter Nummer und Anmerkung

		Anm. 2: Eine Anmerkung ohne Untergliederung.

		## Tabellenabschnitt

		| Kennung | Anmerkung |
		|---|---|
		| SPEC-111 | `Anm. 3` |
		| SPEC-112 | Anm. 3 |

		Anm. 3: Gliederung für die Kennungen aus der Tabelle.
		1. Nummer in der gebundenen Anmerkung
		   - a) Buchstabe in der gebundenen Anmerkung
	MD
	stellen_tags <<-'TAGS'
		SPEC-110 a), b) und c)
		SPEC-110 Nr. 1 a) (999) bis c) und Nr. 2
		SPEC-110 Nr. 1 bis Nr. 3, 2 und Nr. 3 (77) Beleg
		SPEC-110 Nr. 1 beschrieben, siehe Nr. 999
		SPEC-110 Anm. 1
		SPEC-110 Anm. 1 a)
		SPEC-110 Anm. 1 Nr. 1 a)
		SPEC-111 Anm. 3 Nr. 1 a)
		SPEC-112 Anm. 3
		SPEC-110 Anm. 2
		SPEC-110 Nr. 9999999999999999 bis 10000000000000000
	TAGS
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle01;test;Unit;SPEC-110;-;a), b) und c);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle02;test;Unit;SPEC-110;-;Nr. 1 a) (999) bis c) und Nr. 2;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle03;test;Unit;SPEC-110;-;Nr. 1 bis Nr. 3, 2 und Nr. 3 (77) Beleg;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle04;test;Unit;SPEC-110;-;Nr. 1 beschrieben, siehe Nr. 999;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle05;test;Unit;SPEC-110;-;Anm. 1;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle06;test;Unit;SPEC-110;-;Anm. 1 a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle07;test;Unit;SPEC-110;-;Anm. 1 Nr. 1 a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle08;test;Unit;SPEC-111;-;Anm. 3 Nr. 1 a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle09;test;Unit;SPEC-112;-;Anm. 3;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle10;test;Unit;SPEC-110;-;Anm. 2;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle11;test;Unit;SPEC-110;-;Nr. 9999999999999999 bis 10000000000000000;PASS
	TSV
}

# Die Befundmenge nennt die erste tote Stelle je Tag, einschließlich ihres Nummernkontexts.
b_stellen_fehlen() {
	cat >>spec/specification.md <<-'MD'

		### SPEC-120 — Abschnitt

		1. Erste Nummer
		   - a) Unter Nummer 1
		2. Zweite Nummer
		   - b) Unter Nummer 2
		3. Dritte Nummer ohne Buchstaben

		   | Kopf | Wert |
		   |---|---|
		   | - g) | Tabelleninhalt |

		> 4. Nummer aus dem Zitat
		> - h) Buchstabe aus dem Zitat

		```text
		5. Nummer aus dem Zaun
		Anm. 9: Anmerkung aus dem Zaun
		- f) Buchstabe aus dem Zaun
		```

		#### Unterabschnitt

		6. Nummer aus der nächsten Überschrift

		### SPEC-121 — Nachbar

		7. Nummer aus der Nachbar-Festlegung
	MD
	stellen_tags <<-'TAGS'
		SPEC-120 Nr. 1 b)
		SPEC-120 Nr. 8 b)
		SPEC-120 Nr. 9 z)
		SPEC-120 Nr. 3 a)
		SPEC-120 Nr. 4
		SPEC-120 Nr. 5
		SPEC-120 Nr. 6
		SPEC-120 Nr. 7
		SPEC-120 Nr. 3 g)
		SPEC-120 Nr. 3 h)
		SPEC-120 Nr. 1 p) und Nr. 88
		SPEC-120 a)
		SPEC-121 Nr. 7
		SPEC-120
		SPEC-120 Text verweist auf Nr. 999
		LH-FA-01 Happy Nr. 999
		REG-E2E-016 z)
		SPEC-002 Nr. 1
		SPEC-120 Nr. 01
		SPEC-120 Anm. 9
	TAGS
	soll 1
	befund "$A1:2: stelle-nicht-definiert: SPEC-120 Nr. 1 b)"
	befund "$A1:5: stelle-nicht-definiert: SPEC-120 Nr. 8"
	befund "$A1:8: stelle-nicht-definiert: SPEC-120 Nr. 9"
	befund "$A1:11: stelle-nicht-definiert: SPEC-120 Nr. 3 a)"
	befund "$A1:14: stelle-nicht-definiert: SPEC-120 Nr. 4"
	befund "$A1:17: stelle-nicht-definiert: SPEC-120 Nr. 5"
	befund "$A1:20: stelle-nicht-definiert: SPEC-120 Nr. 6"
	befund "$A1:23: stelle-nicht-definiert: SPEC-120 Nr. 7"
	befund "$A1:26: stelle-nicht-definiert: SPEC-120 Nr. 3 g)"
	befund "$A1:29: stelle-nicht-definiert: SPEC-120 Nr. 3 h)"
	befund "$A1:32: stelle-nicht-definiert: SPEC-120 Nr. 1 p)"
	befund "$A1:35: stelle-nicht-definiert: SPEC-120 a)"
	befund "$A1:53: stelle-nicht-definiert: SPEC-002 Nr. 1"
	befund "$A1:59: stelle-nicht-definiert: SPEC-120 Anm. 9"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle13;test;Unit;SPEC-121;-;Nr. 7;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle14;test;Unit;SPEC-120;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle15;test;Unit;SPEC-120;-;Text verweist auf Nr. 999;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle16;test;Unit;LH-FA-01;Happy;Nr. 999;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle17;test;Unit;REG-E2E-016;-;z);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle19;test;Unit;SPEC-120;-;Nr. 01;PASS
	TSV
	matrix '| [SPEC-120](../../spec/specification.md#spec-120--abschnitt) | 3 | 0 | 0 | 0 |'
	matrix "| $A1 | 2 | stelle-nicht-definiert | [SPEC-120](../../spec/specification.md#spec-120--abschnitt) Nr. 1 b) |"
	nicht_matrix '| [SPEC-002](../../spec/specification.md#spec-001--eins) | 1 | 0 | 0 | 0 |'
}

# Eine Anmerkung gilt nur im gebundenen Abschnitt und trägt ihren eigenen Nummernkontext.
b_stellen_anmerkungen() {
	cat >>spec/specification.md <<-'MD'

		### SPEC-130 — Teilung nach Anmerkungen

		1. Vor der ersten Anmerkung

		Anm. 1: Erster Teil.
		2. Unter Anmerkung 1
		   - a) Unter Nummer 2

		Anm. 2: Zweiter Teil.
		3. Unter Anmerkung 2

		## Tabelle der Anmerkungen

		| Kennung | Anmerkung |
		|---|---|
		| SPEC-131 | Anm. 1 |
		| SPEC-132 | Prosa \| Anm. 1 |
		| SPEC-133 | `Anm. 9` |
		| SPEC-134 | Anm. 1 Zusatz |
		| SPEC-135 | Anm. 1 |

		Anm. 1: Gebundene Anmerkung.
		1. Gebundene Nummer
		   - a) Gebundener Buchstabe

		Anm. 2: Anmerkung ohne Bindung für die Kennungen der Tabelle.
		2. Unter Anmerkung 2

		## Fremder Abschnitt

		Anm. 9: Gleicher Wert wie in der fremden Tabelle.
		1. Fremde Nummer

		Anm. 1: Gleicher Wert wie in der vorherigen Überschrift.
		3. Fremde Nummer

		### SPEC-135 — Vorrang der Überschrift

		Anm. 2: Nur die eigene Anmerkung ist erreichbar.
		4. Nummer unter der Überschrift
	MD
	stellen_tags <<-'TAGS'
		SPEC-130 Anm. 1 Nr. 2
		SPEC-130 Nr. 2
		SPEC-130 Anm. 1 Nr. 3
		SPEC-130 Anm. 2 Nr. 2
		SPEC-131 Anm. 1 Nr. 1 a)
		SPEC-131 Nr. 1
		SPEC-131 Anm. 2
		SPEC-131 Anm. 1 Nr. 3
		SPEC-132 Anm. 1
		SPEC-133 Anm. 9
		SPEC-134 Anm. 1
		SPEC-135 Anm. 1
		SPEC-135 Anm. 2 Nr. 4
		SPEC-130 Anm. 99 Nr. 88 z)
	TAGS
	soll 1
	befund "$A1:5: stelle-nicht-definiert: SPEC-130 Nr. 2"
	befund "$A1:8: stelle-nicht-definiert: SPEC-130 Anm. 1 Nr. 3"
	befund "$A1:11: stelle-nicht-definiert: SPEC-130 Anm. 2 Nr. 2"
	befund "$A1:17: stelle-nicht-definiert: SPEC-131 Nr. 1"
	befund "$A1:20: stelle-nicht-definiert: SPEC-131 Anm. 2"
	befund "$A1:23: stelle-nicht-definiert: SPEC-131 Anm. 1 Nr. 3"
	befund "$A1:26: stelle-nicht-definiert: SPEC-132 Anm. 1"
	befund "$A1:29: stelle-nicht-definiert: SPEC-133 Anm. 9"
	befund "$A1:32: stelle-nicht-definiert: SPEC-134 Anm. 1"
	befund "$A1:35: stelle-nicht-definiert: SPEC-135 Anm. 1"
	befund "$A1:41: stelle-nicht-definiert: SPEC-130 Anm. 99"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle01;test;Unit;SPEC-130;-;Anm. 1 Nr. 2;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle05;test;Unit;SPEC-131;-;Anm. 1 Nr. 1 a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle13;test;Unit;SPEC-135;-;Anm. 2 Nr. 4;PASS
	TSV
}

# Ein ungültiger Bereich meldet seine ganze Spanne. Nach einem Trennwort zählt jedes weitere erkennbare Glied.
b_stellen_bereiche() {
	cat >>spec/specification.md <<-'MD'

		### SPEC-140 — Folgen und Bereiche

		- a) Freier Buchstabe
		- c) Freier Buchstabe hinter einer Lücke

		1. Erste Nummer
		   - a) Erste Grenze
		   - b) Zweite Grenze
		2. Zweite Nummer
		   - a) Erste Grenze
		   - c) Zweite Grenze hinter einer Lücke
		4. Vierte Nummer hinter einer Lücke
		   - b) Buchstabe in anderem Nummernkontext
	MD
	stellen_tags <<-'TAGS'
		SPEC-140 Nr. 2 bis 1
		SPEC-140 Nr. 2 a) bis Nr. 4 b)
		SPEC-140 Nr. 1 a) bis Nr. 4 b)
		SPEC-140 Nr. 1 bis 4
		SPEC-140 Nr. 2 a) bis c)
		SPEC-140 a) bis c)
		SPEC-140 Nr. 2 bis 3
		SPEC-140 Nr. 6 bis 7
		SPEC-140 Nr. 1 bis 2 a)
		SPEC-140 Nr. 1 b) bis a)
		SPEC-140 Nr. 1 und Nr. 5
		SPEC-140 Nr. 1 und Nr. 2 b)
		SPEC-140 Nr. 1 a) und b) und c)
		SPEC-140 Nr. 1 a) (12) und d)
		SPEC-140 Nr. 1 bis Text
		SPEC-140 Nr. 1,2 und 4
		SPEC-140 Nr. 1 a) und Nr. 2 c)
		SPEC-140 Nr. 1 bis 2, 4
	TAGS
	soll 1
	befund "$A1:2: stelle-nicht-definiert: SPEC-140 Nr. 2 bis 1"
	befund "$A1:5: stelle-nicht-definiert: SPEC-140 Nr. 2 a) bis Nr. 4 b)"
	befund "$A1:8: stelle-nicht-definiert: SPEC-140 Nr. 1 a) bis Nr. 4 b)"
	befund "$A1:11: stelle-nicht-definiert: SPEC-140 Nr. 1 bis 4"
	befund "$A1:14: stelle-nicht-definiert: SPEC-140 Nr. 2 a) bis c)"
	befund "$A1:17: stelle-nicht-definiert: SPEC-140 a) bis c)"
	befund "$A1:20: stelle-nicht-definiert: SPEC-140 Nr. 2 bis 3"
	befund "$A1:23: stelle-nicht-definiert: SPEC-140 Nr. 6 bis 7"
	befund "$A1:26: stelle-nicht-definiert: SPEC-140 Nr. 1 bis 2 a)"
	befund "$A1:29: stelle-nicht-definiert: SPEC-140 Nr. 1 b) bis a)"
	befund "$A1:32: stelle-nicht-definiert: SPEC-140 Nr. 5"
	befund "$A1:35: stelle-nicht-definiert: SPEC-140 Nr. 2 b)"
	befund "$A1:38: stelle-nicht-definiert: SPEC-140 Nr. 1 c)"
	befund "$A1:41: stelle-nicht-definiert: SPEC-140 Nr. 1 d)"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle15;test;Unit;SPEC-140;-;Nr. 1 bis Text;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle16;test;Unit;SPEC-140;-;Nr. 1,2 und 4;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle17;test;Unit;SPEC-140;-;Nr. 1 a) und Nr. 2 c);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle18;test;Unit;SPEC-140;-;Nr. 1 bis 2, 4;PASS
	TSV
}

# Die Befundrangfolge gilt je Zeile vor dem Zusammenführen der Tags einer Klasse und ihres Falls.
b_stellen_vorrang() {
	datei "$A1" <<-'KT'
		/** @spec SPEC-001 Nr. 1 */
		class AlphaTest {
		    /** @spec SPEC-001 Nr. 88 */
		    @Test
		    fun eins() {}
		}

		/** @spec SPEC-001 Nr. 99 */
		class BetaTest {
		    /**
		     * @spec SPEC-001 Nr. 1
		     * @spec SPEC-999 Nr. 6 z)
		     * @spec SPEC-001 Nr. 9
		     */
		    @Test
		    fun zwei() {}

		    /** @spec */
		    fun ohneKennung() {}

		    /** @spec SPEC-999 Nr. 8 z) */
		    fun ohneZielUndKennung() {}

		    /** @spec SPEC-001 Nr. 8 */
		    fun ohneZiel() {}
		}
	KT
	soll 1
	befund "$A1:3: stelle-nicht-definiert: SPEC-001 Nr. 88"
	befund "$A1:8: stelle-nicht-definiert: SPEC-001 Nr. 99"
	befund "$A1:12: nicht-definiert: SPEC-999"
	befund "$A1:13: stelle-nicht-definiert: SPEC-001 Nr. 9"
	befund "$A1:18: ohne-kennung: -"
	befund "$A1:21: ohne-ziel: SPEC-999"
	befund "$A1:24: ohne-ziel: SPEC-001"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SPEC-001;-;Nr. 1;PASS
		a/src/test/kotlin/p/AlphaTest.kt;BetaTest;zwei;test;Unit;SPEC-001;-;Nr. 1;PASS
	TSV
	matrix '| [SPEC-001](../../spec/specification.md#spec-001--eins) | 2 | 0 | 0 | 0 |'
	nicht_matrix '| `SPEC-999` | 1 | 0 | 0 | 0 |'
}


# Stellenmarker behalten ihre Grenze zu Satzzeichen, Wortfortsetzung und folgendem Glied.
b_stellen_formgrenzen() {
	cat >>spec/specification.md <<-'MD'

		### SPEC-150 — Marker und Fortsetzungen

		1. Erste Nummer
		   - a) Vorhandener Buchstabe
		   - c) Buchstabe hinter einer Lücke
		2. Nummer allein vor der Anmerkung

		Anm. 1: Eingrenzung für Stellenfolgen.
		- a) Freier Buchstabe unter Anmerkung 1
		1. Nummer unter Anmerkung 1
		   - a) Buchstabe unter Nummer 1
	MD
	stellen_tags <<-'TAGS'
		SPEC-150 Nr. 1 b)!
		SPEC-150 Nr. 999?
		SPEC-150 Nr. 1 b)…
		SPEC-150 Nr. 999!”
		SPEC-150 Nr. 1 b)»
		SPEC-150 Anm. 9?
		SPEC-150 Nr. 1 a)!
		SPEC-150 Nr. 1 a)…”
		SPEC-150 Anm. 1!
		SPEC-150 Nr. 999abc
		SPEC-150 Nr. 999ä
		SPEC-150 Nr. 999_suffix
		SPEC-150 Nr. 1 b)Zusatz
		SPEC-150 Nr. 1 b)ä
		SPEC-150 Nr. 1 b)_Zusatz
		SPEC-150 Nr. 777.5
		SPEC-150 Nr. 1 und 777.5
		SPEC-150 Anm. 1, Nr. 999
		SPEC-150 Anm. 1 und Nr. 999
		SPEC-150 Anm. 1, Nr. 2
		SPEC-150 Anm. 1, c)
		SPEC-150 Anm. 1 und c)
		SPEC-150 Anm. 1, Nr. 1 a)
		SPEC-150 Anm. 1 und Nr. 1 a)
		SPEC-150 Anm. 1, a)
		SPEC-150 Anm. 1, Prosa mit Nr. 999
		SPEC-150 Nr. 1 a) (1) und b)
		SPEC-150 Nr. 1 a) (0) und b)
		SPEC-150 Nr. 1 a) (01) und b)
		SPEC-150 Nr. 1 (01), Nr. 999
		SPEC-150 Nr. 1 a) (00) bis c)
		SPEC-150 Nr. 1 a) (0) und a)
		SPEC-150 Nr. 1 a) (01), a)
		SPEC-150 Nr. 1 a) (Wert) und b)
		SPEC-150 Nr. 1 a) (01) (000) und b)
		SPEC-150 Nr. 1 a) — Zusatz
		SPEC-150 Nr. 999—Zusatz
		SPEC-150 Nr. 1 b)„Kommentar“
		SPEC-150 Anm. 1 (01), Nr. 999
		SPEC-150 Anm. 1 (0) und c)
		SPEC-150 Anm. 1 (01), Nr. 1
		SPEC-150 Anm. 1 (01) Nr. 999
		SPEC-150 Anm. 1 bis Nr. 999
		SPEC-150 Anm. 1 (01) bis a)
		SPEC-150 Anm. 9 bis Nr. 1
		SPEC-150 Anm. 1 bis Abschnitt Nr. 999
		SPEC-150 Anm. 1 bis Anm. 9
		SPEC-150 Nr. 1 b)‼
		SPEC-150 Nr. 999 ?
		SPEC-150 Nr. 9992?
		SPEC-150 Nr. 1 b) ?
		SPEC-150 Anm. 9 ?
		SPEC-150 Anm. 9‼
		SPEC-150 Nr. 999。
		SPEC-150 Nr. 1 a)‼
		SPEC-150 Nr. 1 ?
		SPEC-150 Anm. 1 ?
		SPEC-150 Nr. 999?
		SPEC-150 Anm. 9?
		SPEC-150 Nr. 999Ä
		SPEC-150 Nr. 999α
		SPEC-150 Nr. 999٢
		SPEC-150 Nr. 1 b)α
		SPEC-150 Nr. 1 b)٢
		SPEC-150 Nr. 1 b)2
		SPEC-150 Nr. 999字
	TAGS
	soll 1
	befund "$A1:2: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:5: stelle-nicht-definiert: SPEC-150 Nr. 999"
	befund "$A1:8: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:11: stelle-nicht-definiert: SPEC-150 Nr. 999"
	befund "$A1:14: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:17: stelle-nicht-definiert: SPEC-150 Anm. 9"
	befund "$A1:47: stelle-nicht-definiert: SPEC-150 Nr. 777"
	befund "$A1:53: stelle-nicht-definiert: SPEC-150 Anm. 1 Nr. 999"
	befund "$A1:56: stelle-nicht-definiert: SPEC-150 Anm. 1 Nr. 999"
	befund "$A1:59: stelle-nicht-definiert: SPEC-150 Anm. 1 Nr. 2"
	befund "$A1:62: stelle-nicht-definiert: SPEC-150 Anm. 1 c)"
	befund "$A1:65: stelle-nicht-definiert: SPEC-150 Anm. 1 c)"
	befund "$A1:80: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:83: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:86: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:89: stelle-nicht-definiert: SPEC-150 Nr. 999"
	befund "$A1:92: stelle-nicht-definiert: SPEC-150 Nr. 1 a) bis c)"
	befund "$A1:104: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:110: stelle-nicht-definiert: SPEC-150 Nr. 999"
	befund "$A1:113: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:116: stelle-nicht-definiert: SPEC-150 Anm. 1 Nr. 999"
	befund "$A1:119: stelle-nicht-definiert: SPEC-150 Anm. 1 c)"
	befund "$A1:128: stelle-nicht-definiert: SPEC-150 Anm. 1 bis Nr. 999"
	befund "$A1:131: stelle-nicht-definiert: SPEC-150 Anm. 1 bis a)"
	befund "$A1:134: stelle-nicht-definiert: SPEC-150 Anm. 9 bis Nr. 1"
	befund "$A1:143: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:146: stelle-nicht-definiert: SPEC-150 Nr. 999"
	befund "$A1:149: stelle-nicht-definiert: SPEC-150 Nr. 9992"
	befund "$A1:152: stelle-nicht-definiert: SPEC-150 Nr. 1 b)"
	befund "$A1:155: stelle-nicht-definiert: SPEC-150 Anm. 9"
	befund "$A1:158: stelle-nicht-definiert: SPEC-150 Anm. 9"
	befund "$A1:161: stelle-nicht-definiert: SPEC-150 Nr. 999"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle07;test;Unit;SPEC-150;-;Nr. 1 a)!;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle08;test;Unit;SPEC-150;-;Nr. 1 a)…”;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle09;test;Unit;SPEC-150;-;Anm. 1!;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle10;test;Unit;SPEC-150;-;Nr. 999abc;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle11;test;Unit;SPEC-150;-;Nr. 999ä;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle12;test;Unit;SPEC-150;-;Nr. 999_suffix;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle13;test;Unit;SPEC-150;-;Nr. 1 b)Zusatz;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle14;test;Unit;SPEC-150;-;Nr. 1 b)ä;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle15;test;Unit;SPEC-150;-;Nr. 1 b)_Zusatz;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle17;test;Unit;SPEC-150;-;Nr. 1 und 777.5;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle23;test;Unit;SPEC-150;-;Anm. 1, Nr. 1 a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle24;test;Unit;SPEC-150;-;Anm. 1 und Nr. 1 a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle25;test;Unit;SPEC-150;-;Anm. 1, a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle26;test;Unit;SPEC-150;-;Anm. 1, Prosa mit Nr. 999;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle32;test;Unit;SPEC-150;-;Nr. 1 a) (0) und a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle33;test;Unit;SPEC-150;-;Nr. 1 a) (01), a);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle34;test;Unit;SPEC-150;-;Nr. 1 a) (Wert) und b);PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle36;test;Unit;SPEC-150;-;Nr. 1 a) — Zusatz;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle41;test;Unit;SPEC-150;-;Anm. 1 (01), Nr. 1;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle42;test;Unit;SPEC-150;-;Anm. 1 (01) Nr. 999;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle46;test;Unit;SPEC-150;-;Anm. 1 bis Abschnitt Nr. 999;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle47;test;Unit;SPEC-150;-;Anm. 1 bis Anm. 9;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle55;test;Unit;SPEC-150;-;Nr. 1 a)‼;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle56;test;Unit;SPEC-150;-;Nr. 1 ?;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle57;test;Unit;SPEC-150;-;Anm. 1 ?;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle58;test;Unit;SPEC-150;-;Nr. 999?;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle59;test;Unit;SPEC-150;-;Anm. 9?;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle60;test;Unit;SPEC-150;-;Nr. 999Ä;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle61;test;Unit;SPEC-150;-;Nr. 999α;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle62;test;Unit;SPEC-150;-;Nr. 999٢;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle63;test;Unit;SPEC-150;-;Nr. 1 b)α;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle64;test;Unit;SPEC-150;-;Nr. 1 b)٢;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle65;test;Unit;SPEC-150;-;Nr. 1 b)2;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle66;test;Unit;SPEC-150;-;Nr. 999字;PASS
	TSV
	matrix '| [SPEC-150](../../spec/specification.md#spec-150--marker-und-fortsetzungen) | 34 | 0 | 0 | 0 |'
}

# Befund: @spec ohne Kennung, auch einzeilig.
b_ohne_kennung() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec
		     * @spec SPEC-001
		     */
		    @Test
		    fun eins() {
		    }

		    /** @spec */
		    @Test
		    fun zwei() {
		    }
		}
	KT
	soll 1
	befund "$A1:3: ohne-kennung: -"
	befund "$A1:10: ohne-kennung: -"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SPEC-001;-;-;PASS
	TSV
	matrix "| $A1 | 3 | ohne-kennung | - |"
}

# Befund: Kennung nicht definiert — unbekannt je Form (SPEC, LH-FA, LH-QA, LH-RB, Verfeinerung, Katalog), im Zaun, mit
# Satzzeichen, klein, Tabellenzeile im Lastenheft, LH-Ueberschrift in der Spezifikation, LH-Kennung in einer Tabelle
# der Spezifikation.
b_nicht_definiert() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec SPEC-999
		     * @spec LH-FA-99
		     * @spec LH-QA-99
		     * @spec LH-RB-99
		     * @spec SPEC-001,
		     * @spec SPEC-998
		     * @spec SPEC-997
		     * @spec spec-001
		     * @spec LH-FA-02.a
		     * @spec POL-E2E-091
		     * @spec LAS-01
		     * @spec LH-FA-03
		     * @spec LH-FA-77
		     * @spec SEC-01
		     */
		    @Test
		    fun eins() {
		    }
		}
	KT
	soll 1
	befund "$A1:3: nicht-definiert: SPEC-999"
	befund "$A1:4: nicht-definiert: LH-FA-99"
	befund "$A1:5: nicht-definiert: LH-QA-99"
	befund "$A1:6: nicht-definiert: LH-RB-99"
	befund "$A1:7: nicht-definiert: SPEC-001,"
	befund "$A1:8: nicht-definiert: SPEC-998"
	befund "$A1:9: nicht-definiert: SPEC-997"
	befund "$A1:10: nicht-definiert: spec-001"
	befund "$A1:11: nicht-definiert: LH-FA-02.a"
	befund "$A1:12: nicht-definiert: POL-E2E-091"
	befund "$A1:13: nicht-definiert: LAS-01"
	befund "$A1:14: nicht-definiert: LH-FA-03"
	befund "$A1:15: nicht-definiert: LH-FA-77"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;eins;test;Unit;SEC-01;-;-;PASS
	TSV
}

# Befund: KDoc vor keiner Klasse und keinem Fall.
b_ohne_ziel() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /** @spec SPEC-001 */
		    fun hilfe() {
		    }

		    /** @spec SPEC-001 */
		    private val wert = 1

		    /** @spec SPEC-002 */

		    @Test
		    fun eins() {
		    }

		    /** @spec SPEC-005 */
		    // Kommentar
		    @Test
		    fun zwei() {
		    }
		}
		/** @spec SPEC-006 */
	KT
	soll 1
	befund "$A1:2: ohne-ziel: SPEC-001"
	befund "$A1:6: ohne-ziel: SPEC-001"
	befund "$A1:9: ohne-ziel: SPEC-002"
	befund "$A1:15: ohne-ziel: SPEC-005"
	befund "$A1:21: ohne-ziel: SPEC-006"
}

# Exit 2: ein Werkzeug scheitert (tr endet mit 1), auch mit Befund; bin/ im Soll steht vorn im PATH des Laufs.
b_werkzeug_scheitert() {
	mkdir -p "$SOLL/bin"
	printf '#!/bin/sh\nexit 1\n' >"$SOLL/bin/tr"
	chmod +x "$SOLL/bin/tr"
	datei "$A1" <<-'KT'
		/** @spec */
		class AlphaTest {
		}
	KT
	soll 2
	zeile "die Liste der Quellen scheitert"
}

# Exit 2: Herkunft fehlt, auch mit Befund (Exit 2 vor Exit 1).
b_ohne_herkunft() {
	rm build/stempel/abdeckung/herkunft
	datei "$A1" <<-'KT'
		/**
		 * @spec
		 * @spec SPEC-001 Nr. 999
		 */
		class AlphaTest {
		}
	KT
	soll 2
	zeile "build/stempel/abdeckung/herkunft fehlt"
}

# Exit 2: Herkunft der Vertragsfaelle fehlt.
b_ohne_vertragsherkunft() {
	rm build/reports/contract-test/herkunft
	soll 2
	zeile "build/reports/contract-test/herkunft fehlt"
}

# Exit 2: Bericht eines Moduls der Vertragsfaelle fehlt.
b_ohne_bericht() {
	printf 'm test-m-jdk21 uebernommen h PASS\n' >>build/reports/contract-test/herkunft
	soll 2
	zeile "build/reports/contract-test/m/contract-test.json fehlt"
}

# Exit 2: Bericht mit fremdem Kopf.
b_bericht_fremder_kopf() {
	sed -i 's/"gate":"contract-test"/"gate":"anderes"/' build/reports/contract-test/k/contract-test.json
	soll 2
	zeile "contract-test.json ist unlesbar"
}

# Exit 2: Bericht mit Fall ohne Ergebnis.
b_bericht_ohne_ergebnis() {
	sed -i 's/"ruleId":"K-CT-02","portId":"port-k","modul":"memory","ergebnis":"FAIL"/"ruleId":"K-CT-02"/' \
		build/reports/contract-test/k/contract-test.json
	soll 2
	zeile "contract-test.json ist unlesbar"
}

# Exit 2: Bericht mit Kopf und ohne Eintrag.
b_bericht_ohne_eintrag() {
	sed -i '/"ruleId":/d' build/reports/contract-test/k/contract-test.json
	soll 2
	zeile "contract-test.json ist unlesbar"
}

# Exit 2: Lastenheft fehlt.
b_ohne_lastenheft() {
	rm spec/lastenheft.md
	soll 2
	zeile "spec/lastenheft.md fehlt"
}

# Exit 2: Spezifikation fehlt.
b_ohne_spezifikation() {
	rm spec/specification.md
	soll 2
	zeile "spec/specification.md fehlt"
}

# Vertragsberichte folgen der Fallzeilenform der beiden Testkits.
vertragsbericht() {
	awk -F ';' '
		BEGIN { print "{\"gate\":\"contract-test\",\"status\":\"PASS\",\"befunde\":[" }
		{
			if (NR > 1) printf ",\n"
			printf "{\"ruleId\":\"%s\",\"portId\":\"%s\",\"modul\":\"%s\",\"ergebnis\":\"%s\"}", $1, $2, $3, $4
		}
		END { print "\n],\"kataloge\":[\n{\"katalog\":\"driven\",\"portId\":\"port-z\",\"faelle\":\"\"}\n]}" }
	' | datei "build/reports/contract-test/$1/contract-test.json"
}

# Bericht: geschlossene Bereiche mit Breite, Einzelwert, eingerückter Katalog und erlaubte Teilnummern.
b_vertragskennungen() {
	cat >>spec/specification.md <<-'MD'

		### Bereiche der Vertragskennungen

		| Familienpräfix | Dezimale Breite | Zulässige Nummern |
		|---|---:|---|
		| `PQP-SC` | 2 | `01–03` |
		| `CVP-CT` | 2 | `01` |

		### SPEC-242 — Szenarien

		   | ID | Ablauf | Verbindliches Orakel | Vertragsteilnummern nach Anm. 12 Nr. 2 b) |
		   |---|---|---|---|
		   | PSEUDO-E2E-006 | Szenario | Soll | - |
		   | `PSEUDO-E2E-009` | Szenario | Soll | `1–11` |
		   | `REPORT-CT-01` | Prüffall | Soll | - |
	MD
	printf 'm test-m-jdk21\n' >>build/reports/contract-test/herkunft
	vertragsbericht m <<-'DATEN'
		PQP-SC-01;port-z;memory;PASS
		PQP-SC-03;port-z;memory;PASS
		PQP-SC-04;port-z;memory;PASS
		PQP-SC-3;port-z;memory;PASS
		PQP-SC-00;port-z;memory;PASS
		PQX-SC-01;port-z;memory;PASS
		CVP-CT-01;port-z;memory;PASS
		CVP-CT-02;port-z;memory;PASS
		PSEUDO-E2E-009.10;port-z;memory;PASS
		PSEUDO-E2E-009.11;port-z;memory;PASS
		PSEUDO-E2E-009.12;port-z;memory;PASS
		PSEUDO-E2E-009.0;port-z;memory;PASS
		PSEUDO-E2E-009.01;port-z;memory;PASS
		PSEUDO-E2E-006.1;port-z;memory;PASS
		REPORT-CT-01;port-z;memory;PASS
	DATEN
	soll 1
	mit_vertrag
	local bericht=build/reports/contract-test/m/contract-test.json
	befund "$bericht:4: vertrag-kennung-nicht-definiert: PQP-SC-04 portId=port-z"
	befund "$bericht:5: vertrag-kennung-nicht-definiert: PQP-SC-3 portId=port-z"
	befund "$bericht:6: vertrag-kennung-nicht-definiert: PQP-SC-00 portId=port-z"
	befund "$bericht:7: vertrag-kennung-nicht-definiert: PQX-SC-01 portId=port-z"
	befund "$bericht:9: vertrag-kennung-nicht-definiert: CVP-CT-02 portId=port-z"
	befund "$bericht:12: vertrag-kennung-nicht-definiert: PSEUDO-E2E-009.12 portId=port-z"
	befund "$bericht:13: vertrag-kennung-nicht-definiert: PSEUDO-E2E-009.0 portId=port-z"
	befund "$bericht:14: vertrag-kennung-nicht-definiert: PSEUDO-E2E-009.01 portId=port-z"
	befund "$bericht:15: vertrag-kennung-nicht-definiert: PSEUDO-E2E-006.1 portId=port-z"
	faelle <<-'TSV'
		-;-;-;-;Contract;CVP-CT-01;-;port-z memory;PASS
		-;-;-;-;Contract;K-CT-01;-;port-k memory;PASS
		-;-;-;-;Contract;K-CT-02;-;port-k memory;FAIL
		-;-;-;-;Contract;PQP-SC-01;-;port-z memory;PASS
		-;-;-;-;Contract;PQP-SC-03;-;port-z memory;PASS
		-;-;-;-;Contract;PSEUDO-E2E-009.10;-;port-z memory;PASS
		-;-;-;-;Contract;PSEUDO-E2E-009.11;-;port-z memory;PASS
		-;-;-;-;Contract;REPORT-CT-01;-;port-z memory;PASS
	TSV
	matrix '| [PQP-SC-01](../../spec/specification.md#bereiche-der-vertragskennungen) | 0 | 1 | 0 | 0 |'
	matrix '| [PSEUDO-E2E-009.10](../../spec/specification.md#spec-242--szenarien) | 0 | 1 | 0 | 0 |'
	matrix '| [REPORT-CT-01](../../spec/specification.md#spec-242--szenarien) | 0 | 1 | 0 | 0 |'
}

# Die Portzuordnung gilt über beide Berichte. Ein abweichender Adapter macht kein neues Paar.
b_vertragspaare() {
	printf '| PERS-CT-01 | Prüffall |\n' >>spec/specification.md
	printf 'm test-m-jdk21\n' >>build/reports/contract-test/herkunft
	vertragsbericht k <<-'DATEN'
		PERS-CT-01;port-a;memory;PASS
	DATEN
	vertragsbericht m <<-'DATEN'
		PERS-CT-01;port-b;memory;PASS
		PERS-CT-01;port-a;daten;FAIL
	DATEN
	soll 1
	mit_vertrag
	befund 'build/reports/contract-test/m/contract-test.json:3: vertrag-kennung-doppelt: PERS-CT-01 portId=port-a'
	faelle <<-'TSV'
		-;-;-;-;Contract;PERS-CT-01;-;port-a memory;PASS
		-;-;-;-;Contract;PERS-CT-01;-;port-b memory;PASS
	TSV
	matrix '| [PERS-CT-01](../../spec/specification.md#spec-005--fünf) | 0 | 2 | 0 | 0 |'
}

# Der gestellte Bericht enthält den Adapterkatalog aus den Eingabezeilen dieser Funktion.
adapterkatalog() {
	local bericht="build/reports/contract-test/$1/contract-test.json"
	sed -i '/^],"kataloge":\[$/,$d' "$bericht"
	{
		printf '],"kataloge":[\n'
		cat
		printf ']}\n'
	} >>"$bericht"
}

adapterzeile() {
	printf '{"katalog":"driven","portId":"%s","faelle":"%s","weitereAdapter":"%s"}\n' "$1" "$2" "$3"
}

adapterfall() {
	printf 'K-CT-01;port-a;%s;%s\n' "$1" "$2"
}

adapterbericht() {
	soll 0
	vertragsbericht k
	adapterzeile port-a port-a/K-CT-01/memory modell | adapterkatalog k
	mit_vertrag
}

adapterliste() {
	printf '%s\n' "-;-;-;-;Contract;K-CT-01;-;port-a memory;$1" "-;-;-;-;Contract;K-CT-01;-;port-a modell;$2" | faelle
}

adapterwert() {
	matrix "| [K-CT-01](../../spec/specification.md#spec-001--eins) | 0 | $1 | 0 | 0 |"
}

b_adapter_beide_bestanden() {
	{ adapterfall memory PASS; adapterfall modell PASS; } | adapterbericht
	adapterliste PASS PASS
	adapterwert 1
}

b_adapter_andere_reihenfolge() {
	{ adapterfall modell PASS; adapterfall memory PASS; } | adapterbericht
	adapterliste PASS PASS
	adapterwert 1
}

b_adapter_erster_rot() {
	{ adapterfall memory FAIL; adapterfall modell PASS; } | adapterbericht
	adapterliste FAIL PASS
	adapterwert 0
	matrix '| Contract | - | - | - | [K-CT-01](../../spec/specification.md#spec-001--eins) | FAIL |'
}

b_adapter_zweiter_rot() {
	{ adapterfall memory PASS; adapterfall modell FAIL; } | adapterbericht
	adapterliste PASS FAIL
	adapterwert 0
}

b_adapter_fehlt() {
	adapterfall memory PASS | adapterbericht
	soll 1
	befund 'build/reports/contract-test/k/contract-test.json:4: vertrag-lauf-fehlt: K-CT-01 portId=port-a modul=modell'
	printf '%s\n' '-;-;-;-;Contract;K-CT-01;-;port-a memory;PASS' | faelle
	adapterwert 0
}

b_adapter_erster_fehlt() {
	adapterfall modell PASS | adapterbericht
	soll 1
	befund 'build/reports/contract-test/k/contract-test.json:4: vertrag-lauf-fehlt: K-CT-01 portId=port-a modul=memory'
	printf '%s\n' '-;-;-;-;Contract;K-CT-01;-;port-a modell;PASS' | faelle
	adapterwert 0
}

b_adapter_alle_laeufe_fehlen() {
	printf 'K-CT-02;port-z;memory;PASS\n' | adapterbericht
	soll 1
	befund 'build/reports/contract-test/k/contract-test.json:4: vertrag-lauf-fehlt: K-CT-01 portId=port-a modul=memory'
	befund 'build/reports/contract-test/k/contract-test.json:4: vertrag-lauf-fehlt: K-CT-01 portId=port-a modul=modell'
	printf '%s\n' '-;-;-;-;Contract;K-CT-02;-;port-z memory;PASS' | faelle
	adapterwert 0
}

adapterbericht_bindestrich() {
	{ adapterfall memory PASS; adapterfall - PASS; } | adapterbericht
	adapterzeile port-a port-a/K-CT-01/memory - | adapterkatalog k
}

b_adapter_bindestrich() {
	adapterbericht_bindestrich
	adapterwert 1
	printf '%s\n' '-;-;-;-;Contract;K-CT-01;-;port-a -;PASS' '-;-;-;-;Contract;K-CT-01;-;port-a memory;PASS' | faelle
}

adapter_modul_fehlt() {
	adapterbericht_bindestrich
	sed -i "$1" build/reports/contract-test/k/contract-test.json
	soll 1
	befund 'build/reports/contract-test/k/contract-test.json:3: vertrag-kennung-doppelt: K-CT-01 portId=port-a'
	befund 'build/reports/contract-test/k/contract-test.json:5: vertrag-lauf-fehlt: K-CT-01 portId=port-a modul=-'
	printf '%s\n' '-;-;-;-;Contract;K-CT-01;-;port-a memory;PASS' | faelle
	adapterwert 0
}

b_adapter_fehlendes_modulfeld() { adapter_modul_fehlt 's/"modul":"-",//'; }
b_adapter_leeres_modul() { adapter_modul_fehlt 's/"modul":"-"/"modul":""/'; }

b_adapter_unregistriert_und_doppelt() {
	{ adapterfall fremd PASS; adapterfall modell PASS; adapterfall memory PASS; adapterfall modell FAIL; } | adapterbericht
	soll 1
	befund 'build/reports/contract-test/k/contract-test.json:2: vertrag-kennung-doppelt: K-CT-01 portId=port-a'
	befund 'build/reports/contract-test/k/contract-test.json:5: vertrag-kennung-doppelt: K-CT-01 portId=port-a'
	adapterliste PASS PASS
	adapterwert 1
}

b_adapter_fremder_bericht() {
	printf 'm test-m-jdk21\n' >>build/reports/contract-test/herkunft
	adapterfall modell PASS | vertragsbericht k
	{ adapterfall memory PASS; adapterfall modell PASS; } | vertragsbericht m
	adapterzeile port-a port-a/K-CT-01/memory modell | adapterkatalog m
	soll 1
	mit_vertrag
	befund 'build/reports/contract-test/k/contract-test.json:2: vertrag-kennung-doppelt: K-CT-01 portId=port-a'
	adapterliste PASS PASS
	adapterwert 1
}

b_adapter_unterschiedliche_berichte_registrieren() {
	printf 'm test-m-jdk21\n' >>build/reports/contract-test/herkunft
	{ adapterfall memory PASS; adapterfall modell PASS; } | adapterbericht
	adapterfall fremd PASS | vertragsbericht m
	adapterzeile port-a port-a/K-CT-01/fremd modell | adapterkatalog m
	soll 1
	befund 'build/reports/contract-test/m/contract-test.json:4: vertrag-registrierung-ungueltig: K-CT-01 portId=port-a'
}

adapterregistrierung_ungueltig() {
	{ adapterfall memory PASS; adapterfall modell PASS; } | vertragsbericht k
	adapterzeile "$1" "$2" "$3" | adapterkatalog k
	soll 1
	mit_vertrag
	befund 'build/reports/contract-test/k/contract-test.json:5: vertrag-registrierung-ungueltig: K-CT-01 portId=port-a'
}

b_adapter_falsche_portzuordnung() { adapterregistrierung_ungueltig port-b port-a/K-CT-01/memory modell; }
b_adapter_mehrfach_angemeldet() { adapterregistrierung_ungueltig port-a port-a/K-CT-01/memory 'modell memory'; }
b_adapter_mehrere_fallnennungen() {
	adapterregistrierung_ungueltig port-a 'port-a/K-CT-01/memory port-a/K-CT-01/memory' modell
}

b_bericht_ohne_port() {
	sed -i 's/"portId":"port-k",//' build/reports/contract-test/k/contract-test.json
	soll 2
	zeile 'contract-test.json ist unlesbar (zeile 2)'
}

b_bericht_ohne_ende() {
	sed -i '$d' build/reports/contract-test/k/contract-test.json
	soll 2
	zeile 'contract-test.json ist unlesbar'
}

b_bericht_falsches_fallfeld() {
	sed -i 's/"befunde":/"ergebnisse":/;s/K-CT-01/FREMD-01/' build/reports/contract-test/k/contract-test.json
	soll 2
	zeile 'contract-test.json ist unlesbar (kopf)'
}

b_bericht_error_lesbar() {
	sed -i 's/"status":"FAIL"/"status":"ERROR"/;s/"art":"FAIL"/"art":"ERROR"/' \
		build/reports/contract-test/k/contract-test.json
	soll 0
	mit_vertrag
	faelle <<-'TSV'
		-;-;-;-;Contract;K-CT-01;-;port-k memory;PASS
		-;-;-;-;Contract;K-CT-02;-;port-k memory;FAIL
	TSV
	matrix '| [K-CT-02](../../spec/specification.md#spec-001--eins) | 0 | 0 | 0 | 0 |'
	matrix '| Contract | - | - | - | [K-CT-02](../../spec/specification.md#spec-001--eins) | FAIL |'
}

b_bericht_offenes_katalogkomma() {
	vertragsbericht k <<-'DATEN'
		FREMD-01;port-z;memory;PASS
	DATEN
	sed -i '/"katalog":/s/}$/},/' build/reports/contract-test/k/contract-test.json
	soll 2
	zeile 'contract-test.json ist unlesbar (zeile 5)'
}

b_bericht_exit_vorrang() {
	sed -i 's/K-CT-01/FREMD-01/' build/reports/contract-test/k/contract-test.json
	printf 'm test-m-jdk21\n' >>build/reports/contract-test/herkunft
	soll 2
	zeile 'build/reports/contract-test/m/contract-test.json fehlt'
}

b_falllistenablage_verzeichnis() {
	mkdir -p build/spec-abdeckung/faelle.tsv
	printf '# Vorhandene Matrix\n' >"$SOLL/vorlage"
	matrix_unveraendert "$SOLL/vorlage"
	: >"$SOLL/falllistenverzeichnis"
	soll 2
	zeile 'build/spec-abdeckung/faelle.tsv ist ein Verzeichnis'
}

# Die Matrix besitzt zwei Definitionsorte und eine fachfremde Überschrift.
matrixziele() {
	cat >>spec/specification.md <<-'MD'

		### SPEC-304 — Erste Überschrift

		| ID | Fall |
		|---|---|
		| ISO-01 | Erste Definition |
		| ISO-01 | Zweite Zeile unter derselben Überschrift |

		### SPEC-458 — Zweite Überschrift

		| ID | Fall |
		|---|---|
		| ISO-01 | Weitere Definition |

		### Fremde Überschrift

	MD
	stellen_tags <<-'TAGS'
		ISO-01
	TAGS
}

kanonische_ziele() {
	cat >>spec/specification.md <<-'MD'
		### Kanonische Matrixziele

		| Kanonische Überschrift | Kennung |
		|---|---|
	MD
	cat >>spec/specification.md
}

b_matrixziele_kanonisch() {
	matrixziele
	sed -i '/Erste Definition/a | SPEC-201 | Definition unter dem ersten Titel |\n| TAB-01 | Erste Zeile |\n| TAB-01 | Zweite Zeile |' \
		spec/specification.md
	sed -i '/Weitere Definition/a | SPEC-201 | Definition unter dem zweiten Titel |' spec/specification.md
	kanonische_ziele <<-'MD'
		| [`SPEC-304`](#spec-304--erste-überschrift) | `ISO-01` |
		| [`SPEC-458`](#spec-458--zweite-überschrift) | `SPEC-201` |
	MD
	stellen_tags <<-'TAGS'
		ISO-01
		SPEC-201
		TAB-01
	TAGS
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle01;test;Unit;ISO-01;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle02;test;Unit;SPEC-201;-;-;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle03;test;Unit;TAB-01;-;-;PASS
	TSV
	matrix '| [ISO-01](../../spec/specification.md#spec-304--erste-überschrift) | 1 | 0 | 0 | 0 |'
	matrix '| [SPEC-201](../../spec/specification.md#spec-458--zweite-überschrift) | 1 | 0 | 0 | 0 |'
	matrix '| [TAB-01](../../spec/specification.md#spec-304--erste-überschrift) | 1 | 0 | 0 | 0 |'
}

linkbefund() {
	local zeile="$1" ziel="$2" zulaessig='#spec-304--erste-überschrift, #spec-458--zweite-überschrift'
	soll 1
	befund "spec/specification.md:$zeile: matrix-linkziel-ungueltig: ISO-01 Ziel: $ziel; zulässig: $zulaessig"
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle01;test;Unit;ISO-01;-;-;PASS
	TSV
}

b_matrixziel_fehlt() {
	matrixziele
	printf '# Vorhandene Matrix\n\nStand der vorigen Auswertung.\n' >"$SOLL/vorlage"
	matrix_unveraendert "$SOLL/vorlage"
	local zeile
	zeile="$(grep -nF '| ISO-01 | Erste Definition |' spec/specification.md | cut -d: -f1)"
	linkbefund "$zeile" -
}

b_matrixziel_doppelt() {
	matrixziele
	kanonische_ziele <<-'MD'
		| [`SPEC-304`](#spec-304--erste-überschrift) | `ISO-01` |
		| [`SPEC-458`](#spec-458--zweite-überschrift) | `ISO-01` |
	MD
	ohne_matrix
	local zeile
	zeile="$(grep -nF '](#spec-304--erste-überschrift)' spec/specification.md | cut -d: -f1)"
	linkbefund "$zeile" '#spec-304--erste-überschrift, #spec-458--zweite-überschrift'
}

b_matrixziel_unaufloesbar() {
	matrixziele
	kanonische_ziele <<-'MD'
		| [Unbekannt](#unbekannt) | `ISO-01` |
	MD
	ohne_matrix
	linkbefund "$(wc -l <spec/specification.md)" '#unbekannt'
}

b_matrixziel_fachfremd() {
	matrixziele
	kanonische_ziele <<-'MD'
		| [Fremde Überschrift](#fremde-überschrift) | `ISO-01` |
	MD
	printf '# Vorhandene Matrix\n' >"$SOLL/vorlage"
	matrix_unveraendert "$SOLL/vorlage"
	linkbefund "$(wc -l <spec/specification.md)" '#fremde-überschrift'
}

b_anker_satzzeichen() {
	cat >>spec/specification.md <<-'MD'

		### SPEC-203 — Text → Überschrift

		####### SPEC-204 — Sieben Rauten

		1. Nummer unter der aktiven Überschrift

		| ID | Fall |
		|---|---|
		| KAT-11 | Unter der aktiven Überschrift |
	MD
	stellen_tags <<-'TAGS'
		SPEC-203 Nr. 1
		KAT-11
	TAGS
	soll 0
	faelle <<-'TSV'
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle01;test;Unit;SPEC-203;-;Nr. 1;PASS
		a/src/test/kotlin/p/AlphaTest.kt;AlphaTest;stelle02;test;Unit;KAT-11;-;-;PASS
	TSV
	matrix '| [SPEC-203](../../spec/specification.md#spec-203--text--überschrift) | 1 | 0 | 0 | 0 |'
	matrix '| [KAT-11](../../spec/specification.md#spec-203--text--überschrift) | 1 | 0 | 0 | 0 |'
	nicht_matrix '| [SPEC-204](../../spec/specification.md#spec-204--sieben-rauten) |'
}

INTEGRATIONS_HASH=aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
FREMDER_HASH=bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb

# Gestellte Stempel und explizite Hashdaten bilden die Schnittstelle des echten Lesers ab.
integrationsstempel() {
	local kennung="$1"
	mkdir -p stempel
	printf 'format 1\neinheit %s\nhash %s\nergebnis PASS\n' "$kennung" "$INTEGRATIONS_HASH" >"stempel/$kennung"
}

b_integrationsstatus() {
	datei build/stempel/einheiten <<-'TXT'
		ddl-a
		integration-z.jdk-jdk25
		integration-b-jdk21
		integration-c-jdk21
		integration-d_jdk-jdk21
		integration-a-jdk21
		integration-f-jdk21
		integration-g-jdk21
		integration-h-jdk21
		integration-i-jdk21
		integration-k-jdk21
		integration-l-jdk21
		test-f-jdk21
	TXT
	local teil
	for teil in a b c d_jdk f g h i k l u; do integrationsstempel "integration-$teil-jdk21"; done
	sed -i 's/^format 1$/format 2/' stempel/integration-b-jdk21
	sed -i 's/^einheit integration-f-jdk21$/einheit integration-a-jdk21/' stempel/integration-f-jdk21
	sed -i 's/^ergebnis PASS$/ergebnis FAIL/' stempel/integration-g-jdk21
	printf '\n' >>stempel/integration-h-jdk21
	sed -i "3a messdatei $FREMDER_HASH" stempel/integration-k-jdk21
	truncate -s -1 stempel/integration-l-jdk21
	mv stempel/integration-i-jdk21 stempel/gestelltes-ziel
	ln -s gestelltes-ziel stempel/integration-i-jdk21
	mkdir -p "$SOLL/hashdaten"
	printf '%s\n' "$INTEGRATIONS_HASH" >"$SOLL/hashdaten/integration-a-jdk21"
	printf '%s\n' "$FREMDER_HASH" >"$SOLL/hashdaten/integration-c-jdk21"
	printf '%s\n' 'nicht-stempelbar (gestellter Eingang)' >"$SOLL/hashdaten/integration-d_jdk-jdk21"
	cp "$SOLL/hashdaten/integration-a-jdk21" "$SOLL/hashdaten/integration-i-jdk21"
	cp "$SOLL/hashdaten/integration-a-jdk21" "$SOLL/hashdaten/integration-k-jdk21"
	cp "$SOLL/hashdaten/integration-a-jdk21" "$SOLL/hashdaten/integration-l-jdk21"
	datei a/src/integration/kotlin/p/AlphaIntegrationTest.kt <<-'KT'
		class AlphaIntegrationTest {
		    /** @spec SPEC-001 */
		    @Test
		    fun beispiel() {}
		}
	KT
	datei a/src/durchstich/kotlin/p/AlphaE2ETest.kt <<-'KT'
		class AlphaE2ETest {
		    /** @spec SPEC-001 */
		    @Test
		    fun beispiel() {}
		}
	KT
	soll 0
	faelle <<-'TSV'
		a/src/durchstich/kotlin/p/AlphaE2ETest.kt;AlphaE2ETest;beispiel;durchstich;E2E;SPEC-001;-;-;nicht bewertet
		a/src/integration/kotlin/p/AlphaIntegrationTest.kt;AlphaIntegrationTest;beispiel;integration;Integration;SPEC-001;-;-;nicht bewertet
	TSV
	integrationszeilen <<-'MD'
		| `integration-a-jdk21` | Einheit PASS | [Stempel](../../stempel/integration-a-jdk21) |
		| `integration-b-jdk21` | nicht bewertet | Stempelform ungültig |
		| `integration-c-jdk21` | nicht bewertet | Eingangshash weicht ab |
		| `integration-d_jdk-jdk21` | nicht bewertet | Einheit nicht stempelbar |
		| `integration-f-jdk21` | nicht bewertet | Stempelform ungültig |
		| `integration-g-jdk21` | nicht bewertet | Stempelform ungültig |
		| `integration-h-jdk21` | nicht bewertet | Stempelform ungültig |
		| `integration-i-jdk21` | nicht bewertet | Stempelform ungültig |
		| `integration-k-jdk21` | nicht bewertet | Stempelform ungültig |
		| `integration-l-jdk21` | nicht bewertet | Stempelform ungültig |
		| `integration-z.jdk-jdk25` | nicht bewertet | Stempel fehlt |
	MD
	matrix '| [SPEC-001](../../spec/specification.md#spec-001--eins) | 0 | 0 | 1 | 1 |'
}

b_integrationsregister_fehlt() {
	rm build/stempel/einheiten
	soll 2
	zeile 'build/stempel/einheiten fehlt oder ist unlesbar'
}

b_integrationsregister_unlesbar() {
	rm build/stempel/einheiten
	mkdir build/stempel/einheiten
	soll 2
	zeile 'build/stempel/einheiten fehlt oder ist unlesbar'
}

b_integrationsregister_doppelt() {
	printf '%s\n' integration-a-jdk21 integration-a-jdk21 >build/stempel/einheiten
	soll 2
	zeile 'build/stempel/einheiten Zeile 2: formwidrige oder doppelte Integrationskennung'
}

b_integrationsregister_form() {
	printf '%s\n' 'integration-a-jdkX' >build/stempel/einheiten
	soll 2
	zeile 'build/stempel/einheiten Zeile 1: formwidrige oder doppelte Integrationskennung'
}

integrationshash_eingang() {
	printf '%s\n' integration-a-jdk21 >build/stempel/einheiten
	integrationsstempel integration-a-jdk21
	soll 2
}

b_integrationshash_scheitert() {
	integrationshash_eingang
	mkdir -p "$SOLL/hashdaten"
	stellen_tags <<-'TAGS'
		SPEC-999
	TAGS
	printf 'Vorhandene Matrix\n' >"$SOLL/vorlage"
	matrix_unveraendert "$SOLL/vorlage"
	printf 'Vorhandene Fallliste\n' >"$SOLL/fallliste-alt"
	datei build/spec-abdeckung/faelle.tsv <"$SOLL/fallliste-alt"
	zeile 'Hashaufruf fuer integration-a-jdk21 gescheitert'
}

b_integrationshash_mehrzeilig() {
	integrationshash_eingang
	mkdir -p "$SOLL/hashdaten"
	printf '%s\n' 'weitere Zeile' "$INTEGRATIONS_HASH" >"$SOLL/hashdaten/integration-a-jdk21"
	zeile 'Ausgabe des Hashaufrufs fuer integration-a-jdk21 ist ungueltig'
}

b_integrationshash_falsche_ausgabe() {
	integrationshash_eingang
	mkdir -p "$SOLL/hashdaten"
	printf '%s\n' 'nicht-stempelbar ()' >"$SOLL/hashdaten/integration-a-jdk21"
	zeile 'Ausgabe des Hashaufrufs fuer integration-a-jdk21 ist ungueltig'
}

b_integrationshash_fremdwurzel() {
	integrationshash_eingang
	zeile 'Hashpruefung ausserhalb des Werkzeugbaums braucht explizite Fixture-Hashdaten'
}

b_integrationsstempel_lesefehler() {
	integrationshash_eingang
	local awk_pfad
	awk_pfad="$(command -v awk)"
	datei "$SOLL/bin/awk" <<-SH
		#!/usr/bin/env bash
		if [ "\${!#}" = stempel/integration-a-jdk21 ]; then exit 2; fi
		exec "$awk_pfad" "\$@"
	SH
	chmod +x "$SOLL/bin/awk"
	zeile 'stempel/integration-a-jdk21 ist unlesbar'
}
