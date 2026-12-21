# Verifikation des konstruktiven Nachweises · slice-308 · 2026-12-21

**Prüf-Art:** unabhängiger Verifier gemäß `v7.0.0` · `regelwerk/modul-11-verification.md`.

**Prüfstand:** `3a871f01a48e0603c90a1105aebe19e8754a526b`.
Der tatsächlich kombinierte Quellmerge `e41330cfd21685425cf7264607bdd944a62ae595` enthält
`6f7248186ee5a8ea460ae2589ce983f7a0f3f366` für 308 und
`15b6ea212ed832fe4ba7a6a92518b0c6bf19126d` für 289. Hinzu kommt der bereits unabhängig
geprüfte rein additive technische Strukturprüfstand. Die reguläre E2E- und Slice-Closure steht noch an.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Maßstab:** slice-308 §§2–5, SPEC-460 Nr. 3–6, SPEC-253 Nr. 2, SPEC-262, SPEC-383 Nr. 2 a),
SPEC-384 Nr. 3–4, SPEC-385 Nr. 1 und 4, SPEC-310 Nr. 1 und 2, SPEC-312 Nr. 1,
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md) und unabhängig geprüfter konkreter Nachweisentwurf.

## Unabhängig gelesene Form- und Quellbelege

Der unabhängig geprüfte isolierte Vorlauf auf `d6240cb72b7a64f17e147729198cbb9abda86d93` enthält die
vollständigen sechs tatsächlichen Namens-/Domänen-/Projektionsketten. Sein vorheriger Sollvergleich hatte
für 896 neu hinzukommende, noch unbestätigte Formen den erwarteten Befund ZUSATZ. Die bisherige Menge
von 2625 Formen war unverändert. Die vier eigenen neutralen Formfälle beobachteten die tatsächliche
Strukturprüfung von Empfänger, Deskriptor, Datenposition und Rückgabekonsum. Dies ist in der
[Formvorlauf-Verifikation](2026-12-21-slice-308-konstruktive-verifikation-formvorlauf.md) einzeln beschrieben.

Die tatsächliche Prüfung der nun integrierten Arbeitskopie verwendet die zuvor unabhängig als vollständig
beurteilte rein additive Sollform. Die Berichte sind in `/tmp/308-integrated-15b6ea212-proof/` unverändert
gesichert. Das Prüfsummenmanifest wurde persönlich mit `sha256sum -c` abgeglichen. Der SHA-256 seiner Datei
`SHA256SUMS` lautet `e792938c2024feb9b66d1e70c645cdb5990e4e618c4b8e083831acf06f6aad83`.

Jede tatsächliche Formmenge, jeder Körper-, Quell- und Neutralbefundbericht sowie die Autoritätsberichte
sind für das jeweilige JDK bytegleich mit den unabhängig gelesenen Vorlaufberichten. Das tatsächlich
verwendete gemeinsame Sollinventar hat SHA-256
`a09ec55743de611748ae2f149197642d6d3fe487229acac214f5b98cdd07facf`.
Seine Vereinigung mit dem jeweiligen unveränderten JDK-spezifischen Inventar ergibt exakt die jeweilige
tatsächliche Formmenge. Damit ist der zuvor erwartete Zusatzbefund tatsächlich vollständig aufgelöst.

| Tatsächlich beobachtete Formprüfung | JDK21 | JDK25 |
|---|---:|---:|
| Unverändert erhaltene frühere Prozessformen | 2625 | 2625 |
| Zusätzliche konkret unabhängig bestätigte Formen | 896 | 896 |
| Tatsächliche Gesamtform | 3521 | 3521 |
| Form-/Autoritätsbefunde am aktuellen Soll | 0 | 0 |
| Tatsächliche frühere neutrale Formbefunde wie erwartet | 12 | 12 |
| Tatsächliche neue neutrale Formbefunde wie erwartet | 4 | 4 |

Der konkrete Quellabgleich mit dem isolierten geprüften Vorlauf ergibt bytegleiche Verzeichnisse der
Main- und Testpfade von `blf-model`, dessen Modelltests, `blf-rules`, `blf-policy` und `blf-engine`.
Die konkret erweiterte `build.gradle.kts`-/`repo.mk`-Bindung, der Shell-Eingang und die neuen sowie
erweiterten Java-Sensorquellen stimmen ebenfalls bytegleich mit der unabhängig geprüften Form überein.
Die zuvor unabhängig zugeordneten tatsächlichen Wirkungs- und Konsumformen gelten deshalb am jetzt
gebauten Produktstand in derselben konkreten gebundenen Fassung.

## Tatsächlich beobachtete reguläre Wert- und Typprüfungen

| Testklasse | `test` | `testJdk25` |
|---|---:|---:|
| CollectionDateExpressionsTest | 5/5 | 5/5 |
| RulePackageReaderTest | 18/18 | 18/18 |
| RuleCheckerTest | 22/22 | 22/22 |
| ModelExpressionTypesTest | 9/9 | 9/9 |
| ModelExpressionValuesTest | 9/9 | 9/9 |
| ModelCaseRecordsTest | 14/14 | 14/14 |
| MutationConditionReaderTest | 17/17 | 17/17 |
| EvaluatorPositionObservationTest | 6/6 | 6/6 |
| ObjectCommandLiteralUpdateTest | 1/1 | 1/1 |
| ModelPathDecisionTest | 29/29 | 29/29 |
| ProcessOwnWritesTest | 9/9 | 9/9 |
| HistoryOriginProofTest | 5/5 | 5/5 |
| CandidateOriginStructureTest | 3/3 | 3/3 |

Die tatsächlich gelesenen XML-Bereiche enthalten jeweils null Fehler und null übersprungene Fälle.
Die beiden zusätzlich integrierten Reader-Abbruchlistenfälle des Prozessslices sind im regulären
Reader-Träger mit 18/18 enthalten. Der frühere vollständig gelesene Quell-/Wertpfad, der wieder gelesene
Handlerwert sowie die regulären Graph-, Herkunfts- und Strukturträger der vorherigen Slices sind am
kombinierten Produktstand erneut grün.

## Die sechs konstruktiven Kausalaussagen

| Gegenstand | Bestätigte konkrete technische Kette und reguläres Orakel |
|---|---|
| Namensform `attr.name` | Der tatsächlich gelesene Reader-Knoten bindet die quellabhängige Form und gibt den geprüften Namen an seinen wirklichen Ausdruckskonsumenten. Die gewöhnlichen zulässigen Namen unterscheiden sich an konkret beobachteten Fällen von der engeren vorhandenen Kennungssprache. Die Form-, Kontext- und Grenzlängenfälle und die tatsächlich vollständige Reader-/Ausdrucksform einschließlich regulärer DECIDE-/Prozess- und Policy-Einstiege tragen die Kausalität. |
| Namensform `effect.attributeId` | Die konkret geprüfte Kennung wird in der tatsächlichen Wirkung und den realen Paket-/Regelwertträgern unverändert an die wirkliche registrierte Typprüfung übertragen. Die normalen Form-/Grenzfälle beobachten denselben gelesenen Wert und den verorteten Formfehler. |
| Datensatz-Enum-Domäne | Die eine autoritative Deklaration und der konkret gebundene Typsnapshot führen Art, Feld und die vollständige Werteliste. Die tatsächlich gebaute gemeinsame Mitgliedschaftsrelation wird im normalen Modelltypprüfer konsumiert. Jede deklarierte Konstante ist gegen die vollständige endliche Wertelistenzuordnung getestet, einschließlich des tatsächlich verorteten gewöhnlichen Modellverstoßes. |
| Datensatzwert `state` | Die tatsächliche Art-/Kennungs- und Feldbindung aus dem normalen Fall bis zum wirklichen Modellprüfergebnis ist vollständig in der ausgewählten Form. Reguläre gleicher/anderer/fehlender Feldwert und tatsächliche Anzeige des fachlichen Ergebnisses bei falscher Test-Erwartung werden am eigenen Enum-Feld beobachtet. |
| Datensatzwert `offerId` | Dieselbe tatsächlich gebaute gebundene Kette mit eigener beobachteter regulärer UUID-Wertrelation. |
| Datensatzwert `relationTypeId` | Dieselbe tatsächlich gebaute gebundene Kette mit eigener beobachteter regulärer TEXT-Wertrelation. |

Die vollständigen fachlichen lokalen Ketten sind in der unabhängigen Formvorlauf-Verifikation je
Gegenstand an den wirklichen Formkörpern hergeleitet. Die unabhängige Prüfung der aktuellen tatsächlichen
Nachweise findet diese identische konkrete Struktur, tatsächliche Neutralformen und die wiederholten
regulären Wert- und Typprüfungen. In Kombination tragen sie die sechs in §2 besonders bezeichneten
Kausalaussagen vollständig im konkret geprüften gebauten Umfang.

## Reguläre Gate-, Integrations- und Matrixbelege

Der tatsächlich ausgeführte vollständige Lauf `make -j1 gates integration-test spec-abdeckung`
auf dem kombinierten Lieferarbeitsstand (Basis `e41330cfd`, ergänzter Sensor und tatsächlich erzeugte
Prüfstände) ist mit Exit 0 beendet. Der tatsächliche Gate-Marker bezeichnet diesen beim Lauf gültigen
HEAD `e41330cfd21685425cf7264607bdd944a62ae595`. Die geprüften Eingänge und die erzeugten
Prüfbelege sind in `3a871f01a` anschließend unverändert committet. Der Diff enthält keine weitere
Änderung an Produkt-, Test- oder Durchstichquellen, die neue Sollform stimmt mit der beobachteten
Formmenge überein. Das exakte Schlussgate auf dem späteren endgültigen Liefer- und Closure-Commit
bleibt erforderlich. Persönlich gelesener Nachweis: `/tmp/308-integrated-15b6ea212-gates.log`.

| Tatsächlich geprüfte Einheit | Ergebnis |
|---|---|
| `make docs-check-host` | 3333 Dateien, null Befunde |
| SOLID und Architektur | null FAIL und unveränderte Architekturzusagen |
| `make test` | beide JDK-Matrizen PASS, die oben einzeln gelesenen XML-Ausgänge |
| `make process-proof-check` | 3521/0 je JDK, zwölf bisherige und vier neue tatsächlich erwartete Neutralbefunde |
| `make contract-test` | 592/592 PASS, BLF 440 und IAM 152, tatsächlich ausgeführt |
| Coverage | 23 Module, null unter der unveränderten Untergrenze |
| `make integration-test` | fünf Generator-/Integrations-Einheiten tatsächlich PASS |
| PostgreSQL-Vertragsbericht | 119/119 PASS, null FAIL |
| PostgreSQL-Persistenz, Upgrade, Modulbindung | 16/16, 4/4 und 2/2 tatsächlich beobachtete Fälle, null Fehler und Skip |
| `make spec-abdeckung` | 3011 Fälle mit Kennung, 589 Festlegungen ohne Nachweis, null Formbefunde |

Die fünf zuvor fälligen Generator-/Integrationsstempel sind durch ihre tatsächlichen Prüfeinheiten
im selben Lauf erneuert. Die jeweilige DDL-/Archiv-/Persistenz-/Keycloak-Integration ist im Log als
tatsächlich gelaufen PASS ausgewiesen. Der gültige Abschlussstempelstand und die Abdeckungsmatrix
sind auf dem endgültigen gemeinsamen Main-Abgleich nach den geltenden Regeln erneut zu bestätigen.

Die konkrete selbstständige Buchungsinvariante aus slice-377 bleibt erhalten. Der tatsächliche
Graph-/Evaluation-Körper ist erneut gebunden, die reguläre Policy-Grenzfallklasse ist tatsächlich
29/29 je JDK grün. Die unabhängig bestätigte Herkunftsrelation aus slice-545 befindet sich weiterhin
im gebauten Prozess- und Vorbereitungsverbund; die lokalen Positions-, Herkunfts-, Eigenwirkungs-
und neutralen Formfälle sind auf beiden JDKs erneut bestanden. Die neue innere Ausdruckswertform
wird im selben fachlichen Auswertungsaufruf in die bisherige portable Wert-/Positionsrelation
überführt. Der reguläre Objektbefehl-Träger verwendet die drei ausgewerteten Paketliterale über
den gebundenen Handler und liest alle drei gespeicherten Werte erneut. Die 2625 bereits bestätigten
Prozessformen von 289 samt direktem Autoritätskreis und zwölf neutralen tatsächlichen Befunden
bleiben exakt erhalten. Die reale integrierte Prozessupgrade-Abnahme ist ebenfalls grün.
Die gemeinsame reguläre E2E-Abnahme der früheren und der neuen fachlichen Zusagen (insbesondere
PG-Mehrfachpfad, UTC-Rückschreibung, produktive Policy-Zeitbedingung und die gespeicherte
historische Prozessgrundlage und gebundene Rollenwirkung nach dem angenommenen Vertrag) bleibt geschuldet.

Der Hauptzweigstand nach der 289-Closure `d91a0a5db` unterscheidet sich von der im geprüften 308-Merge
enthaltenen Fassung `15b6ea212` durch Plan-/Beobachtungsdokumentation und zwei erzeugte Coverage-Belege.
Der unabhängige Diff weist keine Änderung der Main-, Test- oder Durchstichquellen aus. Die noch
vorzunehmende dokumentarische Main-Integration und der abschließende reguläre Schlusslauf bleiben
Pflicht. Der Prüfnachweis für die sechs konkreten technischen Relationen ist auf dem tatsächlich
gebauten und mit vollständigem Gate-/Integrations-/Matrixlauf belegten Stand vorhanden.

## Verdikt

Die sechs in slice-308 §2 ausdrücklich bezeichneten besonderen Kausalbeleggegenstände (zwei
Namensformbindungen, eine konkrete Enum-Domäne und drei einzelne Datensatzwertzuordnungen) sind auf
`3a871f01a48e0603c90a1105aebe19e8754a526b` tatsächlich unabhängig mindestens gleichwertig konstruktiv
nachgewiesen. Die reale integrierte vollständige Formprüfung, die neutralen technischen Orakel,
die vollständigen lokalen fachlichen Namens-/Werttabellen und die regulären tatsächlich gebundenen
Modellprüfungsausgänge bestätigen gemeinsam die konkrete Kausalität jeder der sechs Zusagen.
Kein neuer fachlicher Befund am geprüften tatsächlichen gebundenen Lieferstand.

Der bisherige spezifische besondere Belegvertrag bleibt bis zur ausdrücklich angenommenen präzisen
technischen Teilentscheidung abnahmebindend. Eine gemeinsam geprüfte mögliche normative Teilablösung
kann jetzt auf die sechs konkret bestätigten technischen Beleggegenstände begrenzt werden. Alle
übrigen fachlichen, Sicherheits-, Integrations-, Release-, E2E-, Gate-, Stempel-, Rotbeleg- und
DoD-Pflichten gelten vollständig. Die reguläre PG-/Keycloak-E2E-Abnahme am endgültigen abgestimmten
Lieferstand, der exakte endgültige Gate-Nachweis und die unabhängige Lifecycle-Closure bleiben offen.
