# beispiele.sh — die Beispiele von make spec-abdeckung-selbsttest mit ihrem Soll (SPEC-545 Anm. 12 Nr. 5).
# Gelesen von tools/repo/spec-abdeckung-selbsttest.sh (source); jede Funktion b_<name> ist ein Beispiel. Sie ergaenzt
# den Basisbaum (basis im Selbsttest) und nennt das Soll:
#   soll <exit>              der Exit des Werkzeugs
#   faelle                   die Zeilen der Fallliste ohne Kopf und ohne Vertragsfaelle, aus stdin, Felder durch `;`;
#                            ohne Aufruf ist dieser Teil der Fallliste leer
#   mit_vertrag              die Vertragsfaelle gehoeren zum Vergleich der Fallliste
#   befund <zeile>           eine Befundzeile auf stdout; die Menge der Befundzeilen ist genau die Menge dieser Angaben
#   zeile <text>             <text> steht in der Ausgabe (stdout und stderr)
#   matrix <zeile>           <zeile> ist eine Zeile der Matrix
#   nicht_matrix <zeile>     <zeile> ist keine Zeile der Matrix
#   voll                     die Matrix ist genau stdin
# Bei Exit 2 entsteht weder Fallliste noch Matrix.
# Basisbaum: Lastenheft LH-FA-01 (Anker mit Ö und Satzzeichen), LH-FA-02, LH-QA-01, LH-RB-01; Spezifikation
# LH-FA-01.a, SPEC-001 (Ueberschrift), SPEC-002 (Tabellenzeile), Katalog REG-E2E-016 (Code-Span) und SEC-01, SPEC-998
# und SPEC-997 im Zaun, §7 mit SPEC-003 und SPEC-004 in der ersten Tabelle, danach SPEC-005 und SPEC-006. Herkunft:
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
		| \`K-CT-01\` | 0 | 1 | 0 | 0 |
		| \`K-CT-02\` | 0 | 0 | 0 | 0 |
		| $LINK Boundary | 1 | 0 | 0 | 0 |
		| [LH-FA-01.a](../../spec/specification.md#lh-fa-01a--verfeinerung-eins) | 0 | 0 | 0 | 1 |
		| [LH-QA-01](../../spec/lastenheft.md#lh-qa-01--qualität) | 0 | 0 | 0 | 0 |
		| \`REG-E2E-016\` | 0 | 0 | 0 | 1 |
		| \`SPEC-001\` | 2 | 0 | 0 | 0 |
		| \`SPEC-003\` | 0 | 0 | 1 | 0 |

		## Ohne Nachweis

		| Festlegung |
		|---|
		| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--zweite-anforderung) |
		| \`SPEC-002\` |
		| \`SPEC-005\` |
		| \`SPEC-006\` |

		## Allein außerhalb von \`make test\`

		| Festlegung | Integration | E2E |
		|---|---|---|
		| [LH-FA-01.a](../../spec/specification.md#lh-fa-01a--verfeinerung-eins) | 0 | 1 |
		| \`REG-E2E-016\` | 0 | 1 |
		| \`SPEC-003\` | 1 | 0 |

		## Festlegungen eines Werkzeugs

		| Festlegung |
		|---|
		| \`SPEC-004\` |

		## Getaggt, nicht bestanden

		| Art | Datei | Klasse | Fall | Kennung | Ergebnis |
		|---|---|---|---|---|---|
		| Contract | - | - | - | \`K-CT-02\` | FAIL |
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
	matrix "| \`SPEC-001\` | 1 | 0 | 0 | 0 |"
	matrix "| Unit | a/src/test/kotlin/p/AlphaTest.kt | AlphaTest | eins | \`SPEC-001\` | nicht gelaufen |"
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
		/** @spec SPEC-001 */
		class FremdTest {
		    @Test
		    fun zwei() {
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
	zeile "Projekt x hat keine Zeile in der Herkunft"
	zeile "spec-abdeckung: Hinweis: $A/Hilfe.kt: Klasse Hilfe traegt einen Tag und hat keinen erkannten Fall"
	matrix "| \`SPEC-001\` |"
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

# Befund: Kennung nicht definiert — unbekannt, im Zaun, mit Satzzeichen, klein, unbekannte Verfeinerung.
b_nicht_definiert() {
	datei "$A1" <<-'KT'
		class AlphaTest {
		    /**
		     * @spec SPEC-999
		     * @spec LH-FA-99
		     * @spec SPEC-001,
		     * @spec SPEC-998
		     * @spec SPEC-997
		     * @spec spec-001
		     * @spec LH-FA-02.a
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
	befund "$A1:5: nicht-definiert: SPEC-001,"
	befund "$A1:6: nicht-definiert: SPEC-998"
	befund "$A1:7: nicht-definiert: SPEC-997"
	befund "$A1:8: nicht-definiert: spec-001"
	befund "$A1:9: nicht-definiert: LH-FA-02.a"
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

# Exit 2: Herkunft fehlt, auch mit Befund (Exit 2 vor Exit 1).
b_ohne_herkunft() {
	rm build/stempel/abdeckung/herkunft
	datei "$A1" <<-'KT'
		/** @spec */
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
