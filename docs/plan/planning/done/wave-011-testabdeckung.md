# Welle wave-011-testabdeckung: Testabdeckung

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** kein Meilenstein-Bezug.

**Verantwortlich:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Die Welle misst die Tests an zwei Größen und schließt die Lücken, die beide zeigen. **Abdeckung der Festlegungen:** Jede
Festlegung aus Lastenheft und Spezifikation, die ein Test nachweisen kann, hat einen bestandenen Test, der sie nennt;
Form, Erzeuger und Matrix entscheidet und baut
[slice-342](slice-342-abdeckung-der-festlegungen-durch-tests-belegen.md). **Zeilenabdeckung:** Jedes Modul
mit
Hauptcode außer den Testkits (`blf-testing`, `open-iam-testing`) erreicht das Ziel von 80 % der Zeilen nach `SPEC-538`
allein mit den Unit-Tests aus `make test`, die Läufe mit Testumgebung zählen nicht (Vorgabe des Operators vom
2026-12-10, [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) aus
[slice-328](slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) hält sie fest), und
seine Untergrenze in `make coverage-check` ist nach
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 auf den erreichten Stand
angehoben; `make coverage-check` bleibt mit Stempeln in `make gates`. Die Fälle prüfen Zusagen aus Lastenheft und
Spezifikation; ein Modul, dessen ungedeckte Zeilen keine Zusage tragen, bleibt mit benannter Spec-Lücke darunter, statt
Fälle ohne Prüfung zu bekommen.

Der Bericht von [slice-327](slice-327-abdeckung-durch-die-durchstiche-messen.md) (Stand
`0999b2e7d`, mit dem Merge `f1dc964a1` auf `main`) zeigt: Rechnet man Durchstiche und `make test` zusammen, liegt jedes
Modul mit Hauptcode über 80 % der Zeilen außer `open-iam-api` (71,9 %). Ausgeführt heißt nicht geprüft; deshalb
zählen die Läufe mit Testumgebung nicht zum Ziel. Dass viele Module vor allem über die Durchstiche getestet sind, ist
historisch; die Modul-Slices holen es mit Unit-Tests auf, und `make durchstich-abdeckung` zeigt ihnen als Diagnose je
Modul, wie viele Zeilen die Läufe mit Testumgebung über `make test` hinaus erreichen.

Stand der Messung allein durch `make test` am 2026-12-10 (`2352b6a44`), Zeilen: `blf-policy` 15,1 %, `blf-security`
29,1 %, `blf-engine` 64,2 %, `blf-process` 67,6 %, `blf-catalog` 77,6 %, `blf-model` 78,2 %, `open-iam-identity` 9,6 %,
`open-iam-access` 59,3 %, `open-iam-api` 71,7 %, `open-iam-domain` 73,6 %, `blf-persistence-postgresql` 23,2 %,
`blf-archive-postgresql` 0 %, `referenzanwendung` 19,0 %; alle übrigen Module liegen über 80 %. Der Neuschnitt der
Modul-Slices nimmt den letzten Bericht von `make coverage-check` auf `main` (2026-12-10), Abweichungen um 0,1 Punkte.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- [slice-320](wave-012-teststufen/slice-320-testabdeckung-als-gate-festlegen.md) liegt in `done/`:
  `make coverage-check` steht in `make gates`, die Untergrenzen der Einführung stehen in `SPEC-539`.
- [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) und
  [ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md) stehen auf `Accepted`.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle Slices aus §4 liegen in `done/`.
- Jedes Modul aus §1 außer `blf-persistence-postgresql` erreicht das Zeilenziel nach `SPEC-538` allein mit den
  Unit-Tests aus `make test`, ausgenommen Module mit benannter Spec-Lücke; das Ziel der Persistenz trägt
  [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) in
  `wave-015-restabdeckung` ([Drift-Log](../in-progress/roadmap.md#historische-trigger-verschiebungen), 2026-12-17).
  Jede Untergrenze in `SPEC-539` ist nach
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 auf dem Closure-Stand
  angehoben. Die Referenzanwendung erreicht 982 von 1.218 Unit-Zeilen (80,6 %) bei 80 % Untergrenze.
  [Slice 469 §7](slice-469-rollenbindung-neuberechnung-und-messmodelle-belegen.md#7-closure-notiz)
  hält den Laufbeleg fest.
- Die Matrix der Festlegungen aus slice-342 ist auf dem Closure-Stand erzeugt. Die Positionen unter „Ohne Nachweis“
  trägt `wave-015-restabdeckung`; die Zuordnungen in den Tabellen unten sind gegen den Closure-Stand geprüft.
- `make gates` ist auf `main` grün; die bestehenden E2E-Targets nach `SPEC-542` Anm. 10 Nr. 1 laufen auf dem Stand grün,
  der die letzte Untergrenze anhebt.
- Trigger-Audit mit gemessenen Werten: [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) 
  (`make gates` im Mittel der Welle über 60 s; Einzelwert der Einführung rund 65 s, aus der Closure von `slice-320`),
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
  (`make coverage-check` über 15 s, Messdateien über 5 MB),
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) (die Läufe mit Testumgebung an
  der Closure zusammen über 20 Minuten, seit der vollständigen Umstellung die bestehenden E2E-Targets nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4; Messort sind die Dauern, die jede Closure eines
  Slice der Welle mit diesen Läufen nennt; Ausgangswert 564 s aus der Closure von `slice-328`) und die ADR aus
  slice-342 ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), spürbarer Beitrag des
  Selbsttests zum Vollgate). Messwert und Folge stehen in
  [slice-464](slice-464-spec-abdeckungs-selbsttest-als-fixture-satz-stempeln.md) §1.
- Closure-Notiz in `wave-011-testabdeckung-results.md`.

### Zugeordnete Nachweise aus der Matrix

Die Tabelle benennt bereits belegte Positionen des Blocks *Ohne Nachweis*. Die Prüfstände sind auf `main`
veröffentlicht. An der Wellen-Closure werden die Nachweiszuordnungen gegen den endgültigen Stand geprüft.

| Festlegung | Nachweis | Geprüfte Aussage |
|---|---|---|
| `SPEC-178` | [`make solid-check` und `make solid-fixtures`](../../../../harness/sensors/solid-check.md), H01 | Zyklomatische Komplexität je Funktion, Grenzwert 15 und Befund bei Überschreitung. |
| `SPEC-179` | [`make solid-check` und `make solid-fixtures`](../../../../harness/sensors/solid-check.md), H02 und H05 | 60 Funktionszeilen, Befund bei Überschreitung und Behandlung von Leer- und Kommentarzeilen. |
| `SPEC-180` | [`make solid-check` und `make solid-fixtures`](../../../../harness/sensors/solid-check.md), H03 | 600 Klassenzeilen und Befund bei Überschreitung. |
| `SPEC-539` | [`make coverage-check`](../../../../harness/sensors/coverage-check.md) und Pinabgleich von `make docs-check` | Moduluntergrenzen, Abgleich mit der Spezifikation und Anwendung auf die Messung. Der Wellenstand wird nach der Regel in [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) erneut abgeglichen. |
| `SPEC-259` | `make test` mit `SnapshotFormTest` und `PostgresSchemaTest`, beide auf JDK 21 und JDK 25 | Beide Tests vergleichen den Digest mit SHA-256 über die jeweiligen kanonischen Bytes und prüfen Präfix und Hexform. |
| `SPEC-136` | `make help`, bestanden auf dem über [Slice 459](slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md) veröffentlichten Stand `8ccab5715` | Listet die öffentlichen Targets aus den eingebundenen Make-Dateien. Der damalige Lauf führt beide eingebetteten E2E-Einstiege auf. |
| `SPEC-538` | [`make coverage-check`](../../../../harness/sensors/coverage-check.md), `make coverage-fixtures` auf `d78025267`, [historische Vereinigungsrechnung](../../adr/belege/0099/durchstiche/bericht.tsv) | Der historische Lauf beobachtet die Vereinigung komplementärer Messdaten. Gate und Fixtures belegen 80-%-Ziel, Abstand, separate Untergrenze und Unit-Eingangsauswahl. Die Modul-Zielerreichung steht im jeweiligen Lieferbeleg. |
| [SPEC-046](../../../../spec/specification.md#4-fehler-codes-und-logging-felder) | [Slice 477 §7](slice-477-ablehnungen-am-objektport-belegen.md#7-closure-notiz) | Die Kennung verweist auf SPEC-012. Dessen zwei Ablehnungsfälle auf JDK 21 und 25 tragen die fachliche Festlegung. |

Die Fortschreibung nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7
nutzt die bestandene Unit-Messung auf `adbfeee1a`. Die Regel ergibt
`blf-api` 95 aus 2.257/2.316, `blf-catalog` 95 aus 1.296/1.350, `blf-model` 90 aus 1.401/1.534,
`blf-rules` 90 aus 163/181 und `open-iam-access` 95 aus 297/312 gedeckten Zeilen. Die Untergrenzen stehen
zeichengetreu in der Spezifikation und in der Gate-Konfiguration.

### Werkzeugfestlegungen

Die folgenden Belege gehören zur Matrixsektion *Festlegungen eines Werkzeugs*. Das auf `191a6df78`
veröffentlichte Liefergate von [Slice 468](slice-468-audit-cli-brokerbindung-und-schemaprojektion-belegen.md)
bindet die gepinnten Werkzeuge sowie die gültigen Fixture-Stempel. Die Doku-Prüfung lief im Liefergate über
`make docs-check-host` mit der gepinnten d-check-Version.

| Festlegung | Prüfträger | Geprüfte Aussage |
|---|---|---|
| `SPEC-022` | `make architecture-check` und `make architecture-fixtures` | Das gebundene Gate prüft Schichten und Importe sowie die freigegebenen Build-Kanten. Die Fixture-Fälle prüfen Kernimporte, Adaptergrenzen und die zyklische Build-Kante. |
| `SPEC-023` | [`make docs-check-host`](../../../../harness/sensors/docs-check.md) auf `bb5eb8433` | Der grüne Lauf verwendet die aktiven Prüfungen für Links, Anker, Entscheidungs- und Anforderungskennungen, Referenzrichtung und Codepfade. |
| `SPEC-024` | [`make test`](../../../../harness/sensors/test.md) auf `c525ccee2`, Liefergate von [Slice 475](slice-475-abweisung-fehlender-und-nicht-typpruefbarer-regelstaende-belegen.md#7-closure-notiz) | Unit-Läufe ohne Testumgebung mit Konflikt-, Wiederholungs- und Zyklusfällen. Bytegleiche Schemaableitung, unbekannter Schlüssel, Mandantenschlüssel und neutrale Generator-Fixtures sind geprüft. Typ-Erweiterungen werden bei Kollision und fehlendem `@Extensible` abgewiesen. `make contract-test` liest Testkit-Berichte, `make coverage-check` die JaCoCo-Messdateien. |
| `SPEC-286` | [`make docs-check`](../../../../harness/sensors/docs-check.md), `d-check`-Zeilenlängenfälle zu Grenze und Format | Das gepinnte Werkzeug zählt Markdown-Codepunkte und meldet Überschreitungen mit Ort und Länge. Tabellen, Zäune und überlange Wörter folgen ihrer jeweiligen Prüfregel. |
| `SPEC-294` | `make docs-check` mit den konfigurierten Pins, `d-check`-Pin-Fixtures | Je Quelle wird genau ein Treffer verlangt. Die Fälle prüfen gleiche Werte, Abweichung, fehlenden und mehrdeutigen Treffer. |
| `SPEC-487` | [Umgebungs- und Versionsprüfungen](../../../../harness/sensors/environment-check.md), Doku-Gate auf `bb5eb8433` | Beide Inventarprüfungen, die Prüfung des d-check-Pins und die Prüfung der gepinnten Build-Werkzeuge samt Gradle-Wrapper waren vor dem Doku-Gate grün. |
| `SPEC-504` | `make docs-check` mit aktivem Review-Modul, `d-check`-Review-Fixtures | Lebende Pläne mit Review-Zusage brauchen den zugeordneten Bericht. Rekursive Suche und der erlaubte reine Archivbestand sind geprüft. |
| `SPEC-513` | `make test`, `make stempel-probe`, `make stempel-check` und Fixture-Sätze auf `c525ccee2`, Liefergate von [Slice 475](slice-475-abweisung-fehlender-und-nicht-typpruefbarer-regelstaende-belegen.md#7-closure-notiz) | Passende Stempel tragen übernommene Unit- und Fixture-Ergebnisse. Die Stichprobe fährt erneut. Gestellte Läufe prüfen Eingangshash, Berichtsbindung und Belegentzug. Der Integrationslauf erneuerte drei Adapterstempel, fuhr den Archivgenerator als Stichprobe und übernahm den Persistenzgenerator. |
| `SPEC-532` | `make port-signaturen-check` mit der eingebauten Probe `SIG-01` bis `SIG-08` | Der Signaturstand beider Portmodule wird aus dem Kotlin-Text abgeleitet und byteweise verglichen. Die Probe belegt reproduzierbares Schreiben, den Signaturdiff, die definierten Exit-Codes und den unveränderten Stand bei abgebrochener Ableitung. |
| `SPEC-537` | [`make coverage-check` und `make coverage-fixtures`](../../../../harness/sensors/coverage-check.md) | Die gebundenen Unit-Messdateien tragen Modulzählung, Untergrenze und Zielabstand. Die Fälle beobachten getrennte JDBC-Zähler, Berichtsform und die Ausgänge für gültige, unterschwellige und ungültige Prüfstände. |
| `SPEC-540` | [Rohberichte auf `0999b2e7d`](../../adr/belege/0099/durchstiche/bericht.tsv), [Wiederholungsmessung in Slice 346](slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md#beobachtete-läufe), [Lauf mit JDBC-Ausweis](#durchstich-abdeckungsmessung-nach-slice-480) | Die Läufe belegen getrennte Zählung, Vereinigung und JDBC-Ausweis. Die vollständige aktuelle Exit-Tabelle braucht eigene Belege. |
| `SPEC-544` | `make umzugsbilanz` und `make umzugsbilanz-fixtures` | Git-Basis, Wegfall oder Wechsel von Testfällen, Ziel- und Restzeile sowie Exit und Berichte. |
| `SPEC-545` | `make spec-abdeckung` und `make spec-abdeckung-selbsttest` | Deterministische Fallliste und Matrix, Quellenbindung samt Integrationsstempeln und definierte Eingabe- und Abweisungsfälle. |

### Offene Nachweise und Produktabhängigkeiten

Welle 011 bleibt auf Test- und Nachweisarbeit nach [§6](#6-out-of-scope-für-diese-welle) begrenzt.
Die folgenden Positionen bleiben
in der [Matrix unter „Ohne Nachweis“](../../../developer/spec-abdeckung.md#ohne-nachweis). Für den Wellenabschluss gilt
der Closure-Trigger in §3. Teilbelege und offene Produktabhängigkeiten werden dort mit ihrem Prüfumfang bewertet.

Die Wiederholungsmessung auf `9d56d077f` bestätigt das Ziel von 80 % für 19 der 20 Module mit gemessenen
Hauptquellen außerhalb der Testkits. Alle konfigurierten Untergrenzen sind grün. Die einzige verbleibende
Ziellücke liegt in der PostgreSQL-Persistenz.
[Slice 476](slice-476-anzeigenamen-neuberechnung-und-zyklusabweisung-belegen.md#7-closure-notiz)
belegt Happy und Negative zu
[LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung).
[Slice 477](slice-477-ablehnungen-am-objektport-belegen.md#7-closure-notiz) belegt die neutralen
Ablehnungen am Objektport nach SPEC-012. Die Matrixzahl sinkt von 493 auf 492 Festlegungen ohne
Nachweis. Die Befundliste ist leer.
[Slice 479](slice-479-schemaableitung-und-ddl-freien-betrieb-belegen.md#7-closure-notiz)
belegt Happy und Negative zu [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen).
Die Matrix weist für beide Kriterien einen bestandenen PostgreSQL-Integrationsfall aus. Sie enthält
490 Positionen ohne direkt zugeordneten Nachweis. Das Boundary-Kriterium bleibt dort offen.

[Slice 481](slice-481-schema-snapshots-beim-neustart-belegen.md#7-closure-notiz)
belegt Happy und Negative zu
[LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)
mit zwei bestandenen Fällen am eingebetteten Schemaport und am vorhandenen PostgreSQL-Schema.
Die Matrix führt 488 Positionen ohne direkt zugeordneten Nachweis und meldet keine Befunde.

| Festlegung | Vorhandener Beleg | Offener Nachweis |
|---|---|---|
| [SPEC-010](../../../../spec/specification.md#4-fehler-codes-und-logging-felder), [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), Negative | [`ObjectComponentTest`](../../../../blf/core/blf-engine/src/test/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponentTest.kt) prüft den Fehlercode für fehlende Pflichtfelder, Wertebereich und Listenlänge sowie den leeren Objektbestand. | Das vollständige Produktfehlerkriterium für Pflichtfeld, Wertebereich und Referenzkardinalität verlangt einen strukturierten Fehler mit Attributpfad ohne Feldwert und das Ausbleiben der Anlage. Der Referenzpfad führt [`RELATION_INVALID`](../../../../blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectRelationWriter.kt). |
| [SPEC-214](../../../../spec/specification.md#3-defaults-und-konstanten) | [`ProcessWorkTest`](../../../../blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProcessWorkTest.kt) prüft den Ablauf einer gesetzten Lease und das Scheitern nach dem letzten Versuch. [`ProcessKernelTest`](../../../../blf/core/blf-process/src/test/kotlin/io/github/pt9912/openiam/blf/process/ProcessKernelTest.kt) prüft ausdrücklich definierte Wartefristen. | Der gemeinsame Nachweis für ausgelassene Schrittparameter mit acht Versuchen, 300 s und Backoff samt `FAILED`-Ausgang steht aus. [Slice 296](../open/slice-296-deklarierte-prozessereignisse-erzeugen.md) und [Slice 297](../open/slice-297-registrierte-prozess-activities-ausfuehren.md) führen die offenen produktiven Schrittarten. |
| [SPEC-245](../../../../spec/specification.md#3-defaults-und-konstanten) | [`PseudonymEqualityFormsTest`](../../../../blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/pseudonym/PseudonymEqualityFormsTest.kt) liest eine vorbereitete T1-Form. | Die produktive Erzeugung aus 256 Zufallsbits und die Ausgabe als 43 Base64url-Zeichen bleiben offen. [Slice 317](../open/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) führt den Produktpfad. |
| [SPEC-394](../../../../spec/specification.md#3-defaults-und-konstanten), [SPEC-395](../../../../spec/specification.md#3-defaults-und-konstanten) | Die [Testkit-Vertragssuite](../../../../blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/PolicyQueryScenarios.kt) prüft die Stapelgrenze und das Seitenbudget mit [`MemoryPolicyQuery`](../../../../blf/testing/blf-testing/src/testFixtures/kotlin/io/github/pt9912/openiam/blf/testing/memory/MemoryPolicyQuery.kt). | Ein Nachweis am produktiven [`PolicyQueryPort`](../../../../spec/specification.md#spec-387--berechtigungsabfragen) steht aus. |
| [SPEC-078](../../../../spec/specification.md#spec-078--port-contract-fixture), [SPEC-500](../../../../spec/specification.md#spec-500--vertragsfälle-weiterer-driven-ports) | [`IdentitySourceContract`](../../../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/IdentitySourceContract.kt) führt `SRC-CT-01` bis `SRC-CT-05`. | Der Isolationsbeleg für `IdentitySource` auf Vertragsstufe steht nach [SPEC-304 Nr. 1](../../../../spec/specification.md#spec-304--mandantentrennung-im-nachweis) aus. |
| [SPEC-326](../../../../spec/specification.md#3-defaults-und-konstanten), [SPEC-374](../../../../spec/specification.md#3-defaults-und-konstanten), [SPEC-376](../../../../spec/specification.md#3-defaults-und-konstanten), [SPEC-377](../../../../spec/specification.md#3-defaults-und-konstanten) | [`ASG-SC-08`](../../../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/RoleAssignmentContract.kt), `GRT-SC-06`, `ROL-SC-15` und [`SRC-CT-03`](../../../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/IdentitySourceContract.kt) tragen Teilbelege auf Vertragsstufe. [Governance](../../../../iam/application/open-iam-governance/build.gradle.kts) und [CSV](../../../../iam/adapters/driven/sources/open-iam-source-csv/build.gradle.kts) sind als Module konfiguriert. | Die produktiven Grenzen von Governance-Stapeln und CSV-Eingaben gehören zu den [Trägern der Wellen 005 und 006](../in-progress/roadmap.md#nächste-wellen). |
| [SPEC-280](../../../../spec/specification.md#spec-280--rückverfolgbarkeit-lastenheft--spezifikation) Nr. 1–3 | Der Mengenabgleich auf `fdc29f89d` bestätigt Nr. 1. Alle 110 Kennungen des Lastenhefts stehen je einmal in der Tabelle. Die vier zurückgezogenen Kennungen sind so ausgewiesen. | Die fachliche Prüfung der Zuordnungen und der Szenario- und Berichtsfelder nach Nr. 2 und 3 bleibt offen. |
| [SPEC-089](../../../../spec/specification.md#spec-089--e2e-reportvertrag) | Der Liefergate-Lauf von [Slice 479](slice-479-schemaableitung-und-ddl-freien-betrieb-belegen.md#7-closure-notiz) prüft in gestellten Berichten Laufbindung und Abweisung fehlender, doppelter und falsch zugeordneter Ergebnisse. Die eingebetteten Läufe von [Slice 431](slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md#7-closure-notiz) liefern echte JUnit-Ergebnisse. | Vollständige JSON-Berichte beider Kompositionen mit Familienfeldern, Paritätsvergleich und Release-Archivierung sind offen. Die [Wellen 007 und 008](../in-progress/roadmap.md#nächste-wellen) tragen die betreffenden Kompositions- und Release-Nachweise. |
| [SPEC-283](../../../../spec/specification.md#spec-283--funktionsnachweis-durch-die-referenzanwendung) Nr. 3 und 4 | Der eingebettete Bericht von [Slice 431](slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md#7-closure-notiz) führt `functionCoverage` für alle 53 Funktionskennungen. Er meldet offene Zuordnungen. Das grüne Liefergate von Slice 479 prüft den Bericht und die Abweisungsfälle mit gestellten Eingaben. | Ein vollständiger grüner Bericht mit Funktionsnachweisen für alle geforderten Kompositionen und Bausteine bleibt Teil der Kompositions- und Release-Nachweise. |

[SPEC-297 — zurückgezogen](../../../../spec/specification.md#spec-297--zurückgezogen) ist der kanonische Status.
Die [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) zählt dieselbe Zeile weiter als offen.

[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#4-trigger) bleibt
offen, bis die 80 % Unit-Zeilenabdeckung rechnerisch erreichbar sind. Die historische Messung
des [Outbox-Piloten von Slice 474](slice-474-jdbc-bindung-von-outbox-leselogik-trennen.md#7-closure-notiz)
ergab 2.227 von 3.247 gedeckten Unit-Zeilen und 371 fehlende Zeilen bis 80 %.
Die unabhängige
[Nachprüfung](slice-474-jdbc-bindung-von-outbox-leselogik-trennen.md#nachlauf-der-klassenmessung)
bestätigt diese Werte auf `a334715c2` mit der korrigierten Klassenkennung.
Die Liefermessung von
[Slice 478](slice-478-jdbc-bindung-von-outbox-markierungen-und-loeschung-trennen.md#7-closure-notiz)
auf `17cf49d33` ergab 2.242 von 3.233 gedeckten Unit-Zeilen (69,3 %) und 1.346 von 1.988 gedeckten Zweigen.
[Slice 480](slice-480-bestehende-persistenzpfade-mit-unit-faellen-absichern.md#7-closure-notiz)
erreicht 2.268 von 3.233 gedeckten Unit-Zeilen (70,1 %) und 1.385 von 1.988 gedeckten Zweigen.
Die Untergrenze beträgt nach der Sperrklinke 70 %. Bis 80 % fehlen 319 gedeckte Zeilen.
Der kumulierte Vorversuch zu Slice 350 mit 283 fehlenden Zeilen beruht auf einer eigenen Messbasis.
Für die Kombination ist eine gemeinsame Messung erforderlich.


Der separate
[Slice 482](slice-482-jdbc-bindung-von-zaehlersitzung-und-audit-kopf-trennen.md#7-closure-notiz)
misst 2.313 von 3.240 gedeckten Unit-Zeilen (71,3 %) und
1.403 von 1.988 gedeckten Zweigen. Bis 80 % fehlen 279 Unit-Zeilen.

[Slice 483](slice-483-grenzen-von-indizes-und-constraints-der-schemaableitung-belegen.md#7-closure-notiz)
belegt sechs Index- und Constraint-Orakel an der vorhandenen Schemaableitung. Die Persistenz erreicht
2.319 von 3.240 gedeckten Unit-Zeilen (71,5 %). Bis 80 % fehlen 273 Unit-Zeilen.

### Durchstich-Abdeckungsmessung nach Slice 480

`make durchstich-abdeckung` endete auf `6fc5b4e31` am 16. Dezember 2026 um 20:15:41 MEZ mit Exit 0.
Der Bericht führt sechs Einheiten mit Umgebung und 22 Einheiten aus `make test`.
Für die PostgreSQL-Persistenz weist er 3.057 von 3.233 Zeilen mit Umgebung und 2.268 von 3.233
Unit-Zeilen aus. Die Vereinigung umfasst 3.117 Zeilen. Die Umgebung erreicht 849 Zeilen zusätzlich.
Der separate JDBC-Ausweis enthält die Outbox-Lese- und Schreibklasse und die Audit-Archivklasse.
Die Umgebung erreicht darin 22, 21 und 29 von jeweils 22, 21 und 29 Zeilen.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

Die Kennung verweist auf die Slice-Datei in ihrem Lifecycle-Verzeichnis.
Der Pfad nennt den Ort, keinen Status — er wird beim Übergang des Slice wie jeder
andere Link nachgezogen, und ein Link-Check meldet das fehlende Ziel, wenn es
vergessen wird.

| Slice | Titel | Module | Bezug |
|---|---|---|---|
| [slice-327](slice-327-abdeckung-durch-die-durchstiche-messen.md) | Abdeckung durch die Durchstiche messen | Messlauf der Durchstiche (`build-logic`, `tools/repo/`) | [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0100](../../adr/0100-jacoco-artefakte-allein-agent-und-core.md), [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| [slice-328](slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md) | Abdeckungsziel mit Durchstichen entscheiden | Folge-ADR, Spezifikation, Messlauf der Durchstiche (Architect) | [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| [slice-342](slice-342-abdeckung-der-festlegungen-durch-tests-belegen.md) | Abdeckung der Festlegungen durch Tests belegen | ADR, Spezifikation, Erzeuger der Matrix, Probe der Tags | [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md), [ADR-0094](../../adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md) |
| [slice-418](slice-418-testkommentare-von-catalog-process-rules-und-security-in-tag-form-bringen.md) | Testkommentare von blf-catalog, blf-process, blf-rules und blf-security in Tag-Form bringen | Testquellen von `blf-catalog`, `blf-process`, `blf-rules`, `blf-security` | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-419](slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md) | Testkommentare von blf-api, blf-persistence-postgresql und blf-archive-postgresql in Tag-Form bringen | Testquellen von `blf-api`, `blf-persistence-postgresql`, `blf-archive-postgresql` | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-420](slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md) | Testkommentare von blf-testing in Tag-Form bringen | Testquellen von `blf-testing` | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-421](slice-421-testkommentare-von-blf-engine-in-tag-form-bringen.md) | Testkommentare von blf-engine, open-iam-identity, open-iam-access und open-iam-domain in Tag-Form bringen | Testquellen von `blf-engine`, `open-iam-identity`, `open-iam-access`, `open-iam-domain` (mit slice-425) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-422](slice-422-testkommentare-von-blf-policy-und-blf-model-tests-in-tag-form-bringen.md) | Testkommentare von blf-policy und blf-model-tests in Tag-Form bringen | Testquellen von `blf-policy`, `blf-model-tests` | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-423](slice-423-testkommentare-von-open-iam-provisioning-in-tag-form-bringen.md) | Testkommentare von open-iam-provisioning in Tag-Form bringen | Testquellen von `open-iam-provisioning` | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-424](slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md) | Testkommentare von open-iam-connector-keycloak, open-iam-api und open-iam-testing in Tag-Form bringen | Testquellen von `open-iam-connector-keycloak`, `open-iam-api`, `open-iam-testing` | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-425](slice-425-testkommentare-von-identity-access-und-domain-in-tag-form-bringen.md) | Testkommentare von open-iam-identity, open-iam-access und open-iam-domain in Tag-Form bringen | Gegenstand bei [slice-421](slice-421-testkommentare-von-blf-engine-in-tag-form-bringen.md) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-426](slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) | Integrationsfälle von Persistenz, Archiv und Keycloak-Connector mit Tags versehen | Quellsatz `integration` von Persistenz, Archiv, Keycloak-Connector (mit slice-427 und slice-428) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-427](slice-427-integrationsfaelle-der-persistenz-zu-objekten-datensaetzen-und-sperren-taggen.md) | Integrationsfälle der Persistenz zu Objekten, Datensätzen, Sperren und Zählern mit Tags versehen | Gegenstand bei [slice-426](slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-428](slice-428-integrationsfaelle-von-outbox-neuberechnung-archiv-und-connector-taggen.md) | Integrationsfälle von Outbox, Neuberechnung, Archiv und Keycloak-Connector mit Tags versehen | Gegenstand bei [slice-426](slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-429](slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md) | E2E-Fälle zu Policy, Rechten, Identität, Audit, Neuberechnung, Regeln und Registry taggen | Quellsatz `durchstich` der Referenzanwendung (Policy, Rechte, Identität, Audit, Neuberechnung, Regeln, Registry; mit slice-430) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-430](slice-430-e2e-faelle-zu-neuberechnung-regeln-objekten-und-registry-taggen.md) | E2E-Fälle zu Neuberechnung, Regeln, Objekten und Registry mit Szenario und Anforderung taggen | Gegenstand bei [slice-429](slice-429-e2e-faelle-zu-policy-rechten-mandanten-identitaet-und-audit-taggen.md) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-431](slice-431-e2e-faelle-zu-prozessen-broker-pseudonymen-und-keycloak-taggen.md) | E2E-Fälle zu Prozessen, Broker, Pseudonymen, Keycloak taggen | Quellsatz `durchstich` der Referenzanwendung (Prozesse, Broker, Pseudonyme, Keycloak) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-459](slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md) | Unit-Testkommentare der Referenzanwendung in Tag-Form bringen | Quellsatz `test` der Referenzanwendung nach veröffentlichtem Slice 352 | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-432](slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md) | Ergebnis der Integrations- und E2E-Fälle in die Matrix der Festlegungen aufnehmen | Matrix der Festlegungen, `tools/repo/spec-abdeckung.sh` (Architect) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-329](slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md) | Abdeckungslücken in Katalog, Modell und IAM-Ports schließen | `blf-catalog`, `blf-model`, `open-iam-api`, `open-iam-domain` | [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) |
| [slice-343](slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) | Lesen von Modellpaket und Prüffällen belegen | `blf-policy` | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) |
| [slice-330](slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) | Laden und Auswerten des Berechtigungsmodells belegen | `blf-policy` | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) |
| [slice-331](slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md) | Rechtewächter und Änderungsvergleich der Policy belegen | `blf-policy` | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-40](../../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod), [ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md), [ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) |
| [slice-332](slice-332-betreiberbindung-belegen.md) | Betreiberbindung belegen | `blf-security` | [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-46](../../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0051](../../adr/0051-fuehrende-quellen-und-bestandsaufnahme.md) |
| [slice-344](slice-344-auditpruefung-und-schluesselbestand-belegen.md) | Auditprüfung und Schlüsselbestand belegen | `blf-security` | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) |
| [slice-409](slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md) | Lücken der Auditprüfung und des Schlüsselbestands | Spezifikation, Testquellen von `blf-testing` | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-408](slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md) | Budget und offene Festlegungen der Betreiberbindung | Spezifikation, `blf-security`, Testquellen von `blf-testing` | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-345](slice-345-identitaet-und-verzeichnis-belegen.md) | Identität und Verzeichnis belegen | `open-iam-identity` | [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte), [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) |
| [slice-413](slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md) | Gelöschte Identität und Lücken der Identitätssicht | Spezifikation, Testquellen von `open-iam-identity` | [LH-FA-32](../../../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) |
| [slice-333](slice-333-identitaeten-und-zugriffssicht-belegen.md) | Identitäten und Zugriffssicht belegen | `open-iam-identity`, `open-iam-access` | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-38](../../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen), [ADR-0026](../../adr/0026-lebenszyklus-der-identitaet.md) |
| [slice-416](slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md) | Lücken der geschützten Änderung und der Verantwortlichkeiten | Zähler, Teilnehmer-/Wächtergrenzen und Zugriffssicht in `open-iam-identity` und `open-iam-access` | [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [LH-FA-47](../../../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte), [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) |
| [slice-334](slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md) | Objektbefehle und Rechteprüfung der Engine belegen | `blf-engine` | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) |
| [slice-437](slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md) | Reihenfolgen und Schritte der Objektpfade der Engine auf die Spezifikation stellen | Testquellen von `blf-engine` | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-438](slice-438-mandantenkennung-der-aufrufe-der-engine-belegen.md) | Mandantenkennung der Aufrufe der Engine belegen | Testquellen von `blf-engine` | [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-439](slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md) | Löschen und Rechteprüfung der Engine zu den restlichen Zusagen belegen | Testquellen von `blf-engine` | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-441](slice-441-raender-der-tags-von-api-testkit-und-keycloak-faellen-auf-die-festlegung-stellen.md) | Ränder der Tags von API-, Testkit- und Keycloak-Fällen auf die Festlegung stellen | Testquellen von `open-iam-api` und `open-iam-connector-keycloak` | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-442](slice-442-eingerueckte-tabelle-und-herkunft-des-verbraucher-projekts-in-der-abdeckung-entscheiden.md) | Eingerückte Tabelle und Herkunft des Verbraucher-Projekts in der Abdeckung entscheiden | Spezifikation, Werkzeug der Matrix (`tools/repo/spec-abdeckung.sh`, Architect) | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-445](slice-445-bestandsfaelle-ohne-kennung-von-rules-catalog-process-und-security-taggen.md) | Bestandsfälle ohne Kennung von blf-rules, blf-catalog, blf-process und blf-security taggen | Testquellen von `blf-rules`, `blf-catalog`, `blf-process`, `blf-security` | [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-447](slice-447-bestandsfaelle-ohne-kennung-von-blf-testing-taggen.md) | Bestandsfälle ohne Kennung von blf-testing taggen | Testquellen von `blf-testing` | [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-449](slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md) | Bestandsfälle ohne Kennung von blf-api, blf-persistence-postgresql und blf-archive-postgresql taggen | Testquellen von `blf-api`, `blf-persistence-postgresql` | [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-335](slice-335-neuberechnung-der-engine-belegen.md) | Neuberechnung der Engine belegen | `blf-engine` | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) |
| [slice-346](slice-346-ausfuehrung-und-aktivierung-der-neuberechnung-belegen.md) | Ausführung und Aktivierung der Neuberechnung belegen | `blf-engine` | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) |
| [slice-336](slice-336-nachrichteneingang-der-engine-belegen.md) | Nachrichteneingang der Engine belegen | `blf-engine` | [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md) |
| [slice-337](slice-337-prozesskern-belegen.md) | Prozesskern belegen | `blf-process`, `blf-engine` | [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [ADR-0021](../../adr/0021-workflow-engine.md) |
| [slice-347](slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md) | Datensätze und Sperren der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md), [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) |
| [slice-348](slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md) | Registrierte Objekte der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-01](../../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), [ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) |
| [slice-338](slice-338-objekt-und-befehlsspeicher-der-postgresql-persistenz-abdecken.md) | Objekt- und Befehlsspeicher der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md), [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) |
| [slice-349](slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md) | Aufträge der Neuberechnung in der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md), [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) |
| [slice-339](slice-339-neuberechnung-und-zaehler-der-postgresql-persistenz-abdecken.md) | Neuberechnung und Zähler der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf), [ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md), [ADR-0061](../../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) |
| [slice-340](slice-340-audit-und-tresor-der-postgresql-persistenz-abdecken.md) | Audit und Tresor der PostgreSQL-Persistenz abdecken | `blf-persistence-postgresql` | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) |
| [slice-341](slice-341-postgresql-archiv-abdecken.md) | PostgreSQL-Archiv abdecken | `blf-archive-postgresql` | [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md) |
| [slice-351](slice-351-basiskomposition-der-referenzanwendung-abdecken.md) | Basiskomposition der Referenzanwendung abdecken | `referenzanwendung` | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) |
| [slice-352](slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md) | Ziele, Freigabe und Modellkomposition der Referenzanwendung abdecken | `referenzanwendung` | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete), [LH-FA-45](../../../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md), [ADR-0050](../../adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) |
| [slice-353](slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md) | Versionswechsel, Schemaeingänge und Offline-Audit der Referenzanwendung abdecken | `referenzanwendung` | [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung), [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit), [LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md), [ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) |
| [slice-465](slice-465-lokalen-start-der-referenzkompositionen-belegen.md) | Lokalen Start der Referenzkompositionen belegen | `referenzanwendung` | [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung), [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-466](slice-466-offline-schemaprofile-und-herkunftsplan-vorbereitung-belegen.md) | Offline-Schemaprofile und Herkunftsplan-Vorbereitung belegen | `referenzanwendung` | [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-467](slice-467-audit-aufbau-und-gebundenen-migrationsablauf-belegen.md) | Audit-Aufbau und gebundenen Migrationsablauf belegen | `referenzanwendung` | [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-468](slice-468-audit-cli-brokerbindung-und-schemaprojektion-belegen.md) | Audit-CLI, Brokerbindung und Schemaprojektion belegen | `referenzanwendung` | [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-469](slice-469-rollenbindung-neuberechnung-und-messmodelle-belegen.md) | Rollenbindung, Neuberechnung und Messmodelle belegen | `referenzanwendung` | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-470](slice-470-zwei-katalognachweise-in-der-matrix-verankern.md) | Zwei Katalognachweise in der Matrix verankern | `blf-catalog` | [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-471](slice-471-versionsfrage-und-objektaenderung-in-der-matrix-belegen.md) | Versionsfrage und Objektänderung in der Matrix belegen | `blf-engine`, `referenzanwendung` | [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-472](slice-472-eingabebytegrenze-und-neuberechnungs-lease-belegen.md) | Eingabebytegrenze und Neuberechnungs-Lease belegen | `blf-engine` | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-QA-14](../../../../spec/lastenheft.md#lh-qa-14--ressourcengrenzen-und-sichere-fehler), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-473](slice-473-schemasummen-und-pseudonymformate-belegen.md) | Schemasummen und Pseudonymformate belegen | `blf-catalog`, `blf-persistence-postgresql`, `blf-security` | [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich), [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-475](slice-475-abweisung-fehlender-und-nicht-typpruefbarer-regelstaende-belegen.md) | Abweisung fehlender und nicht typprüfbarer Regelstände belegen | `blf-engine`, `blf-testing` | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [LH-FA-04](../../../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-476](slice-476-anzeigenamen-neuberechnung-und-zyklusabweisung-belegen.md) | Anzeigenamen-Neuberechnung und Zyklusabweisung belegen | `blf-catalog`, `blf-engine` | [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-477](slice-477-ablehnungen-am-objektport-belegen.md) | Ablehnungen am Objektport belegen | `referenzanwendung` | [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |
| [slice-479](slice-479-schemaableitung-und-ddl-freien-betrieb-belegen.md) | Schemaableitung und DDL-freien Betrieb belegen | `blf-persistence-postgresql` | [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [ADR-0115](../../adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) |
| [slice-480](slice-480-bestehende-persistenzpfade-mit-unit-faellen-absichern.md) | Bestehende Persistenzpfade mit Unit-Fällen absichern | `blf-persistence-postgresql` | [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung), [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) |
| [slice-481](slice-481-schema-snapshots-beim-neustart-belegen.md) | Schema-Snapshots beim Neustart belegen | `referenzanwendung` | [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich), [ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) |
| [slice-483](slice-483-grenzen-von-indizes-und-constraints-der-schemaableitung-belegen.md) | Grenzen von Indizes und Constraints der Schemaableitung belegen | `blf-persistence-postgresql` | [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen), [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) |
| [slice-484](slice-484-carveouts-der-welle-011-pruefen.md) | Carveouts der Welle 011 prüfen | Carveout-Register und Prüfbelege | [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung), [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) |
| [slice-371](slice-371-solid-check-unabhaengig-von-pfadlaenge-und-dateizahl.md) | `make solid-check` unabhängig von Pfadlänge und Dateizahl | Prüfer von `make solid-check` (`tools/repo/solid/`) | [LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung), [ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) |
| [slice-407](slice-407-zustandsfaelle-der-rollen-und-vormerkungsquelle-im-katalog.md) | Zustandsfälle der Rollen- und Vormerkungsquelle im Katalog | Katalog von `blf-testing`, `open-iam-access` | [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) |
| [slice-443](slice-443-make-spec-abdeckung-prueft-dass-die-stelle-eines-tags-in-der-festlegung-existiert.md) | `make spec-abdeckung` prüft, dass die Stelle eines Tags in der Festlegung existiert | Werkzeug `tools/repo/spec-abdeckung.sh` (Implementer) | [ADR-0113](../../adr/0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) |
| [slice-450](slice-450-kennungen-der-vertragsfaelle-und-form-der-matrix-der-festlegungen-entscheiden.md) | Kennungen der Vertragsfälle und Form der Matrix der Festlegungen entscheiden | Spezifikation (`SPEC-545` Anm. 12, Tabellen der Kennungen), Architect | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-451](slice-451-make-spec-abdeckung-prueft-fallkennungen-im-code-gegen-die-spezifikation.md) | `make spec-abdeckung` prüft Fallkennungen im Code gegen die Spezifikation und verlinkt die Matrix | Werkzeug `tools/repo/spec-abdeckung.sh`, Matrix `docs/developer/spec-abdeckung.md` (nach slice-450) | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) |
| [slice-464](slice-464-spec-abdeckungs-selbsttest-als-fixture-satz-stempeln.md) | Spec-Abdeckungs-Selbsttest als Fixture-Satz stempeln | `make spec-abdeckung-selbsttest`, Stempel und Sensoren (Architect, dann Implementer) | [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md), [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) |
| [slice-455](slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md) | Offene E2E-Nachweise der Referenzanwendung zuschneiden | Szenarien-Katalog und Träger der fehlenden Pflicht-Orakel (Architect) | [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md), [ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) |

Die Liefer-Punkte stehen in §2 jedes Plans, höchstens drei je Slice. Das Anheben der Untergrenzen und die gezielten
Mutationsproben sind Closure-Pflichten jedes Slice, keine Liefer-Punkte.

`slice-371` ist kein Modul-Slice: Er hebt keine Untergrenze und hat keine Mutationsprobe als Closure-Pflicht. Er steht
hier, weil keine offene Welle die Gates trägt und diese Welle sie braucht: Ihr Closure-Trigger verlangt `make gates`
grün auf `main`, ihre Modul-Slices lassen die Prüfmenge von `make solid-check` wachsen, und jeder ihrer Läufe in einem
eigenen Arbeitsbaum (`AGENTS.md` §6) stieß an die Länge der Eingabe von Detekt (Befund W-3 aus der Verifikation von
`slice-330`). Er startet sofort, vor dem nächsten Modul-Slice, und zählt nicht gegen das WIP-Limit in §5, weil er weder
`tools/repo/coverage/untergrenzen.txt` noch `SPEC-539` schreibt. Seine Closure (§7 des Plans) belegt die Übergabe per
Argumentdatei: Die Länge der Wurzel und die Zahl der Kotlin-Dateien begrenzen `make solid-check` nicht mehr, und
`make solid-fixtures` prüft eine Eingabe über der Grenze. Für die Modul-Slices bleibt aus ihr: Ein Liefer-Punkt, der
einen Zustand vor dem Diff nennt, misst ihn am Ausgangsstand
(`BEO-ALL/dod-vorbedingung-nicht-am-ausgangsstand-gemessen`).

`slice-407` ist kein Modul-Slice, sondern ein Fall-Slice nach §5: Die Zusage der Zustandsfilter in `SPEC-388` Nr. 1 e)
hat im Katalog des Testkits keinen Fall, eine eigene Umsetzung ohne Filter besteht ihn (Lerneintrag der Closure von
[slice-394](wave-012-teststufen/slice-394-logik-von-identity-und-access-aus-dem-durchstich-ziehen.md)). Er steht
hier und nicht in
`wave-012-teststufen`, weil er keinen Fall zwischen Stufen verschiebt, und nicht in `wave-004-kern` wie die Träger aus
slice-330, weil er kein Verhalten ändert: Die Spezifikation bekommt Fälle zu einer bestehenden Zusage, der Hauptcode
bleibt außer den Fixture-Schnittstellen des Testkits unberührt. Er hebt keine Untergrenze und startet unabhängig von der
Reihenfolge der Modul-Slices.

`slice-443` ist ein Werkzeug-Slice wie `slice-371`. Die Abdeckungsmatrix prüft die Existenz der strukturierten
Stelle eines gebundenen `SPEC`-Tags in ihrem Abschnitt. Falsche Nummern und Buchstaben werden als Formbefund
der Tag-Zeile gemeldet. Die fachliche Zuordnung von Wortlaut und Fall hält das Review. Anlass waren die
Nachschauen von `slice-334`, `slice-418`, `slice-420` und `slice-424`. Der Slice teilt
`tools/repo/spec-abdeckung.sh` mit
[slice-432](slice-432-ergebnis-der-integrations-und-e2e-faelle-in-die-matrix-aufnehmen.md).

`slice-450` und `slice-451` sind Träger am Werkzeug der Matrix wie `slice-442` und `slice-443`, kein Modul-Slice. Anlass
ist die Frage des Nutzers vom 2026-12-14, was `PSEUDO-E2E-009.10` sei: Die Kennung eines Vertragsfalls im Testcode steht
meist in keiner Zeile der Spezifikation, und kein Wächter prüft es. `slice-450` entscheidet als Architect Form, Ort,
Doppelung und Reichweite der Kennungen und die Form der Links in der Matrix; `slice-451` baut die Prüfung und die
Links nach der Entscheidung. Beide teilen `tools/repo/spec-abdeckung.sh` und `SPEC-545` Anm. 12 mit `slice-432`,
`slice-442` und `slice-443`; die Reihenfolge regeln die Start-Bedingungen in §4 ihrer Pläne. Sie zählen nicht gegen das
WIP-Limit in §5, weil sie weder `tools/repo/coverage/untergrenzen.txt` noch `SPEC-539` schreiben.

[slice-464](slice-464-spec-abdeckungs-selbsttest-als-fixture-satz-stempeln.md) trägt den gemessenen
Trigger für den Selbsttest aus §3. Er fällt außerhalb des Modul-WIP-Limits in §5, weil er die Bindung eines
Fixture-Satzes ändert. Die Untergrenzen und die Modul-Testdateien liegen außerhalb seines Schnitts. Mit slice-443,
slice-432, slice-450 und slice-451 teilt er `SPEC-545` Anm. 12. Die Arbeiten an dieser Anmerkung laufen nacheinander.
§4 von slice-464 nennt die Prüfungen beim Start und vor der Zusammenführung.

Die Lücken der Spezifikation, die der Nachtag von `blf-api` und der Persistenz fand (21 Fälle ohne tragenden Satz und
Ist-Anteile getaggter Fälle), tragen die Nummern 13 bis 17 von
[slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
in `wave-004-kern` §4.

Die Abweichungen und Lücken, die die Fälle von
[slice-330](slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) in `blf-policy` fanden,
tragen [slice-375](../open/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md) bis
[slice-378](../open/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md). Sie stehen nicht in dieser
Welle, sondern in `wave-004-kern` §4: Sie ändern Spezifikation und Hauptcode, heben keine Untergrenze und gleichen die
Policy an, wie die Träger aus slice-343 (`slice-360` bis `slice-366`). Für die Modul-Slices bleibt aus slice-330: Die
DoD eines Test-Slice nennt den Zustandsraum aus dem Wortlaut der Spezifikation, §3 trägt die Matrix vor dem ersten
Fall, und ein Befund wird an der ganzen Klasse geschlossen (`.claude/agents/`, seit slice-330).

Der Architect-Slice [slice-455](slice-455-offene-e2e-nachweise-der-referenzanwendung-zuschneiden.md) startet
nach der Closure von slice-429.
Er ordnet die fehlenden Orakel für Versionskonflikt, Löschumfang, Aktivierungsfolge und Policy-Zielbedingung den
Katalogzeilen oder einer Klausel und einem auflösbaren Träger zu. Er schreibt keine Abdeckungsuntergrenzen und gehört
zur Nachtag-Gruppe, weil deren Fallinventur die offenen Nachweise trägt.

[slice-416](slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md) belegt für G1/G3
die echte Wurzelanlage, die Grenze der Endpunktsperren beim Relationsabgleich und die frühe Zählerfolge im
isolierten Identitätslöschanlass. In der geplanten IAM-Welle trägt
[slice-460](../open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) die produktive Identitätslöschung
mit Quellenvermerken, früher Erhöhung der Identitätszähler, Ablage und Restore.
[slice-461](../open/slice-461-organisationsport-mit-zaehlern-anbinden.md) trägt die Organisationsbefehle und
[slice-462](../open/slice-462-identitaetsanlage-und-verantwortung-anbinden.md) die Identitätsanlage und die Benennung
einer Verantwortlichen am jeweiligen Fachport. Die Closure der Testabdeckungswelle prüft die lokalen Fälle und
die auflösbaren Träger.

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Reihenfolge: `slice-327` zuerst, weil er die Folgepflicht aus `slice-320` und die Datengrundlage von `slice-328` ist.
  Dann `slice-328` (Zeilenabdeckung) und `slice-342` (Abdeckung der Festlegungen), nacheinander nach dem WIP-Limit
  unten, in beliebiger Folge. Danach gelten die Reihenfolge der Modultabelle und die Startbedingungen darunter.
- Die Modul-Slices beginnen, wenn `slice-328` in `done/` liegt und seine Folge-ADR `Accepted` ist; sie setzen die
  Bezugsgröße voraus (allein `make test`). Erfüllt: [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) ist
  `Accepted`. Stand: Nr. 1
  [slice-329](slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md) ist geschlossen, Nr. 2
  [slice-343](slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md) und Nr. 3
  [slice-330](slice-330-laden-und-auswerten-des-berechtigungsmodells-belegen.md) sind geschlossen, ebenso Nr. 4
  [slice-331](slice-331-rechtewaechter-und-aenderungsvergleich-der-policy-belegen.md) und Nr. 5
  [slice-332](slice-332-betreiberbindung-belegen.md) (`blf-security` 94,9 %, Untergrenze
  90) und Nr. 6 [slice-344](slice-344-auditpruefung-und-schluesselbestand-belegen.md) (`blf-security`
  97,2 %, Untergrenze 95), dessen Lücken in der Spezifikation
  [slice-409](slice-409-luecken-der-auditpruefung-und-des-schluesselbestands.md) geschlossen hat
  (`blf-security` 97,3 %, Untergrenze bleibt 95), ebenso
  [slice-408](slice-408-budget-und-offene-festlegungen-der-betreiberbindung.md) mit den offenen
  Festlegungen der Betreiberbindung aus slice-332 (`blf-security` 97,6 %, Untergrenze bleibt 95); ebenso Nr. 7
  [slice-345](slice-345-identitaet-und-verzeichnis-belegen.md) (`open-iam-identity` 68,7 %, Untergrenze
  65), dessen Lücken
  [slice-413](slice-413-geloeschte-identitaet-und-luecken-der-identitaetssicht.md) trägt; ebenso Nr. 8
  [slice-333](slice-333-identitaeten-und-zugriffssicht-belegen.md) (`open-iam-identity` 98,4 %,
  Untergrenze 95; `open-iam-access` 94,2 %, Untergrenze 90), dessen Lücken
  [slice-416](slice-416-luecken-der-geschuetzten-aenderung-und-der-verantwortlichkeiten.md) trägt.
- Die Folgepflicht „erster Slice, der eine JDBC-Klasse ausnimmt“ aus
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) trägt der erste Slice mit einer tatsächlichen
  Klassenausnahme. Solange die Auswertung auf `main` fehlt, weist der Planner diese Folgepflicht vor Beginn
  der gemeinsamen Änderungen genau einem Lauf zu. Dieser nennt die übersetzte Klasse und ihren Integrationsträger
  in §3 sowie den Gate-Schnitt in §1 und in der DoD. Die Zuweisung gilt bis zum Merge der Auswertung oder bis der
  Lauf sie zurückgibt. Ist die Aufgabe frei und sind beide Ausnahmen tragfähig, hat der laufende Persistenz-Slice
  Vorrang. Der andere Lauf bearbeitet seine Modulquellen mit sämtlichen Klassen
  im Nenner und gleicht eine eigene Ausnahme nach der Zusammenführung der Auswertung mit `main` erneut ab.
  `slice-342` blockiert die Folgepflicht nicht: Findet seine Matrix Festlegungen ohne
  Nachweis, schneidet der Planner dafür eigene Fall-Slices; die Modul-Slices bleiben, wie sie sind.
- Neuschnitt am 2026-12-10 nach den Vorgaben des Operators (Drift-Log der Roadmap): Jeder Modul-Slice bringt ein Modul
  oder eine kleine Gruppe von Modulen mit Unit-Tests auf mindestens 80 % der Zeilen oder hebt, wo ein Modul für einen
  Lauf zu groß ist, als Teil einer benannten Folge die Untergrenze; je Slice höchstens rund 400 ungedeckte Zeilen im
  Gegenstand, geteilt nach Klassen gleicher Zusage. Kein Modul-Slice ist entfallen: `slice-329` bis `slice-341` tragen
  weiter, die abgegebenen Teile tragen `slice-343` bis `slice-353`. Ist-Werte aus dem letzten Bericht von
  `make coverage-check` auf `main`; die Untergrenze hebt jeder Slice nach der Sperrklinke
  ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7).
- Begründung der Reihenfolge: zuerst `slice-329`, die kleinsten Abstände, als Erprobung des Ablaufs; dann die Module mit
  Sicherheitsfunktion nach Abstand (`blf-policy`, `blf-security`, `open-iam-identity` mit `open-iam-access`), dann der
  Kern (`blf-engine`, `blf-process`); zuletzt die Adapter und die Referenzanwendung, deren Unit-Tests gegen Fakes
  schmaler Interfaces und der Ports laufen ([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7) und
  deren Weg am wenigsten erprobt ist. Innerhalb eines Moduls steht der Teil zuerst, der
  den Testaufbau anlegt.

| Nr. | Slice | Ist (Bericht 2026-12-10) | Ziel des Slice |
|---|---|---|---|
| 1 | slice-329 | `blf-catalog` 77,6 %; `blf-model` 78,2 %; `open-iam-api` 71,7 %; `open-iam-domain` 73,6 % | `blf-catalog` ≥ 80 %; `blf-model` ≥ 80 %; `open-iam-api` ≥ 80 %; `open-iam-domain` ≥ 80 % |
| 2 | slice-343 | `blf-policy` 15,1 % | `blf-policy` Untergrenze anheben |
| 3 | slice-330 | `blf-policy` beim Start messen | `blf-policy` Untergrenze anheben |
| 4 | slice-331 | `blf-policy` beim Start messen | `blf-policy` ≥ 80 % |
| 5 | slice-332 | `blf-security` 29,1 % | `blf-security` Untergrenze anheben |
| 6 | slice-344 | `blf-security` 95,5 % (Neuschnitt 2026-12-12, 80 % erreicht) | Festlegungen von Prüfoperation, Siegelschlüssel und Schlüsselstand ohne Fall belegen; `blf-security` Untergrenze anheben |
| 7 | slice-345 | `open-iam-identity` 9,6 % | `open-iam-identity` Untergrenze anheben |
| 8 | slice-333 | `open-iam-identity` beim Start messen; `open-iam-access` 59,3 % | `open-iam-identity` ≥ 80 %; `open-iam-access` ≥ 80 % |
| 9 | slice-334 | `blf-engine` 64,2 % | `blf-engine` Untergrenze anheben |
| 10 | slice-335 | `blf-engine` beim Start messen | `blf-engine` Untergrenze anheben |
| 11 | slice-346 | `blf-engine` beim Start messen | `blf-engine` Untergrenze anheben |
| 12 | slice-336 | `blf-engine` beim Start messen | `blf-engine` ≥ 80 % |
| 13 | slice-337 | Startmessung je Modul; Vorabmessung in [slice-337](slice-337-prozesskern-belegen.md#1-ziel-und-abgrenzung) | `blf-process` ≥ 80 %; `blf-engine` hält Untergrenze 90; Anhebung je Modul nach Sensorhinweis |
| 14 | slice-347 | `blf-persistence-postgresql` 23,2 % | `blf-persistence-postgresql` Untergrenze anheben |
| 15 | slice-348 | `blf-persistence-postgresql` beim Start messen | `blf-persistence-postgresql` Untergrenze anheben |
| 16 | slice-338 | `blf-persistence-postgresql` beim Start messen | `blf-persistence-postgresql` Untergrenze anheben |
| 17 | slice-349 | `blf-persistence-postgresql` beim Start messen | `blf-persistence-postgresql` Untergrenze anheben |
| 18 | slice-339 | `blf-persistence-postgresql` beim Start messen | Untergrenze 60 % bei gemessenen 63,3 %. Nächste Anhebung in der Persistenzfolge prüfen. |
| 19 | slice-340 | `blf-persistence-postgresql` beim Start messen | `blf-persistence-postgresql` Untergrenze anheben |
| 20 | slice-341, parallel zur Persistenzfolge | `blf-archive-postgresql` beim Start messen, historisch 0,0 % | `blf-archive-postgresql` ≥ 80 % |
| 21 | slice-351 | `referenzanwendung` 19,2 % nach Slice 340 | `referenzanwendung` Untergrenze anheben |
| 22 | slice-350, Start gemäß seinem §4 | `blf-persistence-postgresql` beim Start neu messen | `blf-persistence-postgresql` ≥ 80 % Unit-Zeilenabdeckung |
| 23 | slice-352 | `referenzanwendung` beim Start messen | `referenzanwendung` Untergrenze anheben |
| 24 | slice-353 | `referenzanwendung` 35,5 % (422/1.187) nach Slice 459 | Versionswechsel, Schemaeingänge und Offline-Audit belegen, Untergrenze nach Sperrklinke fortschreiben und Rest bis 80 % ausweisen |
| 25 | slice-465 | `referenzanwendung` 50,2 % (597/1.187) nach Slice 353 | Lokale Starts belegen, Untergrenze nach Sperrklinke fortschreiben und Rest bis 80 % ausweisen |
| 26 | slice-466 nach veröffentlichter 465 | `referenzanwendung` 68,5 % (814/1.187) nach Slice 465 | Offline-Schemaprofile und Herkunftsplan-Vorbereitung belegen, Untergrenze und Rest ausweisen |
| 27 | slice-467 nach veröffentlichter 466 | `referenzanwendung` 72,1 % (857/1.187) nach Slice 466 | Audit-Aufbau und gebundene Migration belegen und Rest bis 80 % ausweisen |
| 28 | slice-468 nach veröffentlichter 467 | `referenzanwendung` 74,3 % (899/1.209) nach Slice 467 | Audit-CLI, Brokerbindung und Schemaprojektion belegen, Untergrenze und Rest ausweisen |
| 29 | slice-469 nach veröffentlichter 468 | `referenzanwendung` 76,2 % (924/1.212) nach Slice 468 | Rollenbindung, Neuberechnung, lokale Einstiege und Messmodelle belegen, Untergrenze nach Regel anheben |
| 30 | slice-470 nach veröffentlichter 469 | Beide Vorabfälle bestanden und genau zwei Abgänge aus dem Matrixrest | Katalog-Lifecycle und Schemavergleich mit den beiden bestehenden Methoden belegen |
| 31 | slice-471 nach veröffentlichter 470 | Vorhandene Unit- und PostgreSQL-Träger zur Objektversion sind im Plan belegt | Versionskonflikt nach Berechtigung und gespeicherter Versionswechsel von 5 auf 6 |
| 32 | slice-472 nach veröffentlichter 471 | Bestehende Engine-Träger und kombinierte Vorabmessung im Plan belegt | Standard-Eingabegrenze und Neuberechnungs-Defaults mit Lease-CAS belegen |
| 33 | slice-473 nach veröffentlichter 472 | Kombinierte Vorabmessung und freier Schema-Testpfad zu Slice 350 | Vorhandene Digest-Orakel direkt zuordnen, Formspalten und `D1` belegen |
| 34 | slice-475 nach veröffentlichter 473 | Zwei grüne Unit-Orakel je JDK und nur `SPEC-030` als belegter Matrixabgang im Vorablauf | Fehlenden und nicht typprüfbaren Regelstand samt fachlich unverändertem Zustand belegen |
| 35 | slice-476 nach veröffentlichter 475 | Unit-Orakel auf beiden JDKs grün, Vorablauf mit genau Happy und Negative zu [LH-FA-03](../../../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) als Abgänge | Anzeigenamen neu berechnen, zyklische Entwürfe mit erhaltenem aktiven Stand abweisen |

- Je Zeitpunkt hält höchstens ein Slice der Modulfolge `in-progress/`. Für die ausdrücklich parallel geführten
  Slices gelten die jeweiligen Startbedingungen. Abschließende Änderungen an
  `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` laufen nacheinander.
- [slice-341](slice-341-postgresql-archiv-abdecken.md) kann neben der Persistenzfolge bis
  [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) laufen.
  `blf-archive-postgresql` und `blf-persistence-postgresql` haben getrennte Quell-, DDL- und Integrationsdateien.
  Beim Anspruch gelten der Pfadabgleich und die Kernwellenbedingung in Slice 341 §4. Seine Startmessung erfasst
  den Archivwert mit allen Klassen im Nenner. Der Operator hat am 2026-12-16 den Start von Slice 351 nach
  den veröffentlichten Abschlüssen von Slice 340 und 341 vorgezogen. Slice 350 bleibt währenddessen in Planung.
  Seine geprüften Erweiterungskandidaten betreffen Löschbudget, Lesestand und Schemaableitung. Für den Start von
  350 ist eine belegbare Reichweite bis zu seinen 80 % erforderlich. Beim späteren Anspruch werden die gebundenen
  Persistenzports und die gemeinsam genutzten Fixtures gegen den veröffentlichten Stand abgeglichen.
- Die Slices zum Nachtaggen (slice-418 bis slice-432, slice-445, slice-447, slice-449 und slice-459, hervorgegangen
  aus slice-410 und den Closures von slice-418, slice-419 und slice-420) schreiben weder
  `tools/repo/coverage/untergrenzen.txt` noch `SPEC-539` und zählen außerhalb des WIP-Platzes der Modulfolge.
  Ihre Startbedingungen prüfen, ob ein Slice in `in-progress/` Testdateien desselben Moduls in großem Umfang ändert.
  Der Operator hat am 2026-12-16 Slice 459 nach dem veröffentlichten Slice 352 vorgezogen.
  [Slice 459](slice-459-referenzanwendung-unit-testkommentare-in-tag-form-bringen.md) belegt danach
  für die Referenzanwendung 35,5 % (422/1.187) bei 35 % Untergrenze.
- Der Operator hat am 2026-12-16
  [Slice 353](slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
  als fachlich begrenzte
  Etappe freigegeben. Für den Anspruch gelten seine Startbedingungen einschließlich
  Pfadabgleich und freiem Modulplatz. Neue oder geänderte Fälle erhalten ihre Tags im selben Slice. Der Schlusslauf
  hält mindestens die veröffentlichte Untergrenze von 35 %. Die Sperrklinke bestimmt eine mögliche Anhebung. §7
  hält den erreichten Stand und den Rest bis 80 % fest. Dieser Rest bleibt im Abschlusskriterium aus §3. Die
  Produktpfade der Policy, des Archivs und der Prozess- und Broker-Nachweise tragen
  [Slice 073](../open/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md),
  [Slice 315](../open/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md),
  [Slice 316](../open/slice-316-explizite-archivabschaltung-anbinden.md) und
  [Slice 463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md). Der Folgeabgleich
  ordnet noch belegbare Unit-Pfade anhand des Schlusslaufs zu.
- Auf die veröffentlichte Etappe 353 folgt
  [Slice 465](slice-465-lokalen-start-der-referenzkompositionen-belegen.md).
  §7 belegt 814 von 1.187 gedeckten Unit-Zeilen (68,5 %) nach 597. Die Untergrenze beträgt 65 %.
  Der Abstand zum Wellenziel nach §3 beträgt 136 Zeilen.
- Am freien Modulplatz folgt auf die veröffentlichte Etappe 465
  [Slice 466](slice-466-offline-schemaprofile-und-herkunftsplan-vorbereitung-belegen.md).
  §7 belegt 857 von 1.187 gedeckten Unit-Zeilen (72,1 %) nach 814. Die Untergrenze beträgt 70 %.
  Der Abstand zum Wellenziel nach §3 beträgt 93 Zeilen.
- Am freien Modulplatz folgt auf die veröffentlichte Etappe 466
  [Slice 467](slice-467-audit-aufbau-und-gebundenen-migrationsablauf-belegen.md).
  §7 belegt 899 von 1.209 gedeckten Unit-Zeilen (74,3 %) bei 70 % Untergrenze.
  Der Abstand zum Wellenziel nach §3 ist um 24 auf 69 Zeilen gesunken.
- Am freien Modulplatz folgt auf die veröffentlichte Etappe 467
  [Slice 468](slice-468-audit-cli-brokerbindung-und-schemaprojektion-belegen.md).
  §7 belegt 924 von 1.212 gedeckten Unit-Zeilen (76,2 %) bei 75 % Untergrenze.
  Der Abstand zum Wellenziel nach §3 ist um 23 auf 46 Zeilen gesunken.
- Nach der veröffentlichten Etappe 468 folgt
  [Slice 469](slice-469-rollenbindung-neuberechnung-und-messmodelle-belegen.md).
  §7 belegt 982 von 1.218 gedeckten Unit-Zeilen (80,6 %) bei 80 % Untergrenze.
  Die Referenzanwendung erreicht damit ihr Modulziel nach §3.
- Die bestehende Katalog-Suite trägt zwei weitere Matrixzuordnungen.
  [Slice 470](slice-470-zwei-katalognachweise-in-der-matrix-verankern.md) verankert die beiden Belege.
  §7 belegt den Lifecycle und den Schemavergleich, beide mit regulären Unit-Läufen.
  Die erzeugte Matrix führt danach 502 Festlegungen im Block *Ohne Nachweis*.
- Die vorhandenen Objektprüfungen tragen den nächsten Versionsnachweis.
  [Slice 471](slice-471-versionsfrage-und-objektaenderung-in-der-matrix-belegen.md) trägt beide Orakel.
  §7 belegt den Unit-Konflikt und den nativen Versionswechsel. Die Matrix führt danach 500 offene Positionen.
- Auf den veröffentlichten Versionsnachweis folgt
  [Slice 472](slice-472-eingabebytegrenze-und-neuberechnungs-lease-belegen.md).
  Die Engine-Etappe belegt die Standard-Eingabebytegrenze und die Wiederholungs- und Lease-Regeln
  der Neuberechnung. §7 belegt beide Unit-Zuordnungen. Die Matrix führt danach 498 offene Positionen.
- Auf den veröffentlichten Engine-Nachweis folgt am freien Schema-Testpfad
  [Slice 473](slice-473-schemasummen-und-pseudonymformate-belegen.md).
  Die Unit-Fälle verbinden die vorhandenen Schemasummen direkt mit der Matrix und belegen Formspalten sowie `D1`.
  §7 belegt beide Unit-Zuordnungen und den erneuerten Integrationsstempel. Die Matrix führt 496 offene Positionen.
- Nach der Closure von Slice 337 können die Engine-Fallslices
  [437](slice-437-reihenfolgen-und-schritte-der-objektpfade-der-engine-auf-die-spezifikation-stellen.md)
  und [slice-439](slice-439-loeschen-und-rechtepruefung-der-engine-zu-den-restlichen-zusagen-belegen.md)
  neben der Modulfolge laufen. Beide ändern Testquellen von `blf-engine`. Untergrenzen und `SPEC-539` liegen
  außerhalb ihres Schnitts. Wegen gemeinsamer Testdateien läuft 437 vor 439.
  [slice-421](slice-421-testkommentare-von-blf-engine-in-tag-form-bringen.md) misst danach den verbleibenden
  Bestand für das Nachtaggen. Von diesen drei Slices hält jeweils höchstens einer `in-progress/`.
- Bei paralleler Arbeit werden beim Anspruch die geplanten Schreibpfade aus §3 gegen
  die laufenden Slices abgeglichen. Der Vergleich vor der Zusammenführung hält zusätzlich die tatsächlichen
  Schreibpfade gegen den neuen Stand von `main`. Gepflegte Testquellen und Testkit-Dateien werden je Pfad von
  einem Lauf geändert. Die Startbedingung zur gleichzeitig bearbeiteten Komponente der Kernwelle gilt auch hier.
  Jeder Implementer arbeitet in seinem eigenen Zweig und Arbeitsbaum (§6 in [AGENTS.md](../../../../AGENTS.md)).
  Die Zusammenführungen und ihre Abschlussläufe laufen nacheinander. Bei einer Anhebung misst
  `make coverage-check` nach dem letzten Merge von `main` erneut. Die Sperrklinke folgt dieser Messung.
  In der gemeinsamen Zeile von `tools/repo/coverage/untergrenzen.txt` und `SPEC-539` prüft der Lauf für
  `blf-archive-postgresql`, `blf-persistence-postgresql` und `referenzanwendung` den neuen Wert des eigenen Moduls
  und alle bereits veröffentlichten Werte. Beim Merge hält der Lauf die Historienzeilen und Test-Sensorbindungen.
  Der Lauf erzeugt die Matrix erneut und prüft die Stempel auf diesem Stand. Die Closure hält die nötigen
  Integrationsläufe und `make gates` auf dem zusammengeführten Stand. Die Docker-Läufe laufen nacheinander.
- Jeder Slice dieser Welle, der Fälle schreibt, trägt für jeden neuen oder geänderten Fall die Kennungen, die er
  prüft, als `@spec` im KDoc ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1
  und Nr. 5; Syntax in `harness/sensors/spec-abdeckung.md` §Der Tag) und committet die Matrix aus `make
  spec-abdeckung` — als Haken der DoD in jedem Plan. Den Bestand der angefassten Dateien taggt der Nachtag-Slice des
  Moduls, nicht der Slice, der Fälle schreibt.
- Läuft neben `wave-004-kern`. Ein Slice dieser Welle startet nicht, solange ein Slice aus `wave-004-kern`, der dieselbe
  Komponente ändert, in `in-progress/` liegt; jeder Plan nennt diese Slices in §4. Umgekehrt halten die angehobenen
  Untergrenzen jeden späteren Slice aus `wave-004-kern` und `wave-005-iam`: Wer Code eines Moduls ändert, bringt die
  Fälle mit, die die Untergrenze halten.
- Blockiert: keine Welle. Wird blockiert von: keiner Welle; der Trigger in §2 ist ein Slice.
- Nachweisregel für die offenen Modul-Slices 338, 349, 339, 340, 350, 351, 352 und 353, vom Operator am
  2026-12-16 bestätigt. Jede testbare Zusage erhält einen bestandenen Unit- oder Integrationsfall. Für jede
  Fehlerklasse hält die Tabelle vor dem Review eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand fest.
  Die relevanten regulären Eingabestände bleiben in der Satztabelle. Der Lauf nutzt beobachtete Gegenproben
  weiter als Belege und bindet eine ausgewählte Code-Mutation an den getrennten Prüfstand nach `AGENTS.md` §6.
  Die Zuordnung für Slice 341 hält dessen eigener Plan nach gesonderter Betreiberentscheidung fest.
- Die Satztabelle erfasst jedes zugesagte Glied einer Aufzählung, jeweils mit passendem regulärem Test oder
  benanntem Träger. Für die genannten Modul-Slices folgt die Auswahl der Gegenproben den Fehlerklassen.
  Eine Spec-Lücke braucht einen fehlenden Spezifikationssatz. Eine Abweichung vom geltenden Wortlaut bekommt
  den zuständigen Träger für den Code-Abgleich (Verifikation von
  [slice-343](slice-343-lesen-von-modellpaket-und-prueffaellen-belegen.md), F-1, F-4, V-1, H-3).
- Führt ein Plan eine Übergabeliste „Benannt statt gebaut“, ist sie abschließend: Sie entsteht aus jeder Meldestelle
  des Codes im Gegenstand, gehalten gegen die Spezifikation, nicht aus den Fällen, die dem Lauf begegnen (Review und
  Verifikation von [slice-360](slice-360-bericht-der-modellpruefung-festlegen.md), F-2, V-1).
- Ein Test-Slice schließt die Klasse eines Befunds über den Code, nicht über die Fälle (Lerneintrag von
  [slice-334](slice-334-objektbefehle-und-rechtepruefung-der-engine-belegen.md): Review und Verifikation fanden
  dieselben Klassen in vier Läufen, weil jede Korrektur die gemeldete Stelle schloss). Vier Regeln: (1) Die Liste
  tragender Stellen entsteht aus dem Code des Gegenstands (je Mandanten-Argument, je Bedingung, je Aufruf an
  Speicher, Tresor, Guard und Participant), nie aus den Fällen oder aus der Liste „Zeilen ohne Fall“: Eine Zeile, die
  läuft, steht dort nicht, ihr Ergebnis kann ungeprüft sein. (2) Eine Assertion auf Ordnung, Schrittfolge oder
  „nichts geschrieben“ nach einer Ausnahme steht nur dort, wo die Spezifikation sie nennt; sonst prüft der Fall die
  Menge oder das Ergebnis, oder die Stelle geht als Nummer an den Träger. (3) `make spec-abdeckung` prüft
  Tag-Kennungen und strukturierte Stellen. Für beide Testkits prüft es die Regelkennungen und die Eindeutigkeit
  der Port-Regel-Paare. Die Matrixlinks verweisen auf die definierenden Überschriften · seit slice-451. Das Review
  liest den Wortlaut gegen das beobachtete Testergebnis. Ein Klassen-Tag gilt, wenn alle Fälle ihn tragen.
  (4) Ersetzt ein Lauf eine KDoc, liest er danach die ganze Datei auf die alte, die stehen blieb.
  Die Gegenproben des Verifiers stehen mit Fall, Erwartung und beobachtetem Ausgang im Plan. Geplante
  Mutationsläufe benennen Stelle und erwartete Farbe und beginnen vor dem Review. · seit slice-334 —
  Durchsetzung: Review und Verifikation; Auflösungs-Trigger: Closure dieser Welle.
- Ein Nachtag-Slice, der Kommentare in Tag-Form bringt, trägt drei weitere Regeln (Lerneintrag von
  [slice-424](slice-424-testkommentare-von-connector-api-und-testkit-der-iam-module-in-tag-form-bringen.md):
  Review und Verifikation fanden dieselbe Klasse in zwei Runden, und eine Datei des Gegenstands fiel zuerst durch den
  Review): (5) Ein Review, der einen Gegenstand dem Folge-Slice zuweist, nennt die Stelle im Plan (§1 oder §3), die
  ihn ausschließt; fehlt sie, gehört er in den Slice. (6) Die Liste der entfallenen Kennungen entsteht je Datei gegen
  die Quellen der Basis, mit Grund; ein Tag, den das Werkzeug nicht annimmt (Kennung in einer eingerückten Tabelle,
  Projekt ohne Zeile in der Herkunft), geht als Träger an einen Slice, nicht als Umlenkung auf eine Nachbarkennung in
  den Tag. (7) Ein Fall, dessen Rumpf das Ist festschreibt, wo die Festlegung schweigt oder anders sagt, trägt den
  Tag nur für den Teil, den er prüft, nennt die Abweichung im KDoc mit der Nummer des Trägers und führt eine Kennung
  je Tag-Zeile. · seit slice-424 — Durchsetzung: Review und Verifikation; Auflösungs-Trigger: Closure dieser Welle.
- Ein Nachtag-Slice trägt drei weitere Regeln (Lerneintrag von
  [slice-418](slice-418-testkommentare-von-catalog-process-rules-und-security-in-tag-form-bringen.md):
  Review und Verifikation fanden Klassen, die die Regeln 5 bis 7 nicht fassen): (8) Ein Klassen-KDoc, das eine Kennung
  nannte, bindet jeden Fall der Klasse: Wer die Kennung beim Umformen kürzt, entscheidet je Fall zwischen Tag und
  Ausnahme in §7; der Ausschluss „Fall ohne Kennung im Kommentar“ des Plans liest den Kommentar der Basis
  einschließlich des Klassen-KDocs. (9) Ein Kommentar, der die Spezifikation verneint („gilt so im Code; die
  Spezifikation nennt …“), sagt es erst nach einer Suche in `spec/specification.md` nach Stichwort, Fehlercode und
  Operation des Gegenstands; Regel 7 gilt auch unter einem Klassen-Tag: Der Fall nennt die Abweichung im KDoc, und
  trägt die Klasse gemischte Fälle, steht der Tag am Fall, weil der Klassen-Tag jeden Fall mitzählt. (10) Eine Zahl im
  Befund, im Plan und in der Closure (Fälle, Fälle ohne Tag, entfallene Kennungen) entsteht aus einem benannten
  Messbefehl am Stand, der nach `main` geht (`build/spec-abdeckung/faelle.tsv`, `git diff`), nicht aus einer
  Aufzählung: Der Review nannte „neun“ Fälle und zählte sieben auf; Review 157, Verifikation 159 und der Kopf 167 Fälle
  mit Tag. · seit slice-418 — Durchsetzung: Review und Verifikation; Auflösungs-Trigger: Closure dieser Welle.
- (10, geschärft) Das Inventar der Fälle ohne Tag entsteht je Testdatei aus den Quellfällen abzüglich der eindeutigen
  Fälle derselben Datei in `build/spec-abdeckung/faelle.tsv`. Die Verifikation gleicht die verbleibenden Fälle je Datei
  mit der Inventartabelle in §7 ab. Die endgültige Fallliste des Slice ist der Eingang. · seit slice-422 — Durchsetzung:
  Verifikation; Auflösungs-Trigger: Closure dieser Welle.
- Ein Nachtag-Slice trägt eine weitere Regel (Lerneintrag von
  [slice-420](slice-420-testkommentare-von-blf-testing-in-tag-form-bringen.md): Die Befunde F-1 bis F-8 des
  Reviews kehrten nach der Nacharbeit als V-1 bis V-5 der Verifikation wieder): (11) Eine Nacharbeit zu einem Befund
  an einem Tag liest danach jeden Tag desselben Falls und jeden Klassen-Tag der Datei gegen den Rumpf und ergänzt, wo
  der Rumpf mehr als eine Festlegung prüft, den Tag für den Teil, den die korrigierte Stelle nicht trägt, statt den
  alten zu ersetzen; ein Tag, den der Basistext lieferte, gilt dabei nicht als gelesen. Ein Fall, dessen Rumpf zwei
  Festlegungen prüft, trägt zwei Tags (V-1: der Fall-Tag entfiel, der Klassen-Tag zählte den Fall weiter; V-3:
  `SPEC-384` ersetzte `SPEC-041`; V-4: der Rumpf verifiziert die Kette und hält die Projektionsbytes fest, ein
  Tag). · seit slice-420 — Durchsetzung: Review und Verifikation; Auflösungs-Trigger: Closure dieser Welle.
- Ein Nachtag-Slice schärft Regel 9 des Eintrags „seit slice-418“ (Lerneintrag von
  [slice-419](slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md): Review und
  Verifikation fanden fünf KDoc-Sätze, die die Spezifikation verneinten, wo eine Stelle besteht — F-1 zweimal, F-2, F-3
  und V-2 —, obwohl Regel 9 die Suche verlangte): (9, geschärft) Der Lauf nennt in seinem Bericht je Satz, der die
  Spezifikation verneint („gilt so im Code“, „legt … nicht fest“, „nennt … nicht“, „schweigt“), die Suchbegriffe, mit
  denen er `spec/specification.md` durchsucht hat. Zu ihnen gehören neben Stichwort, Fehlercode und Operation der Typ-,
  Feld- und Spaltenname des Gegenstands (Tabellenzeilen anderer Festlegungen nennen ihn nur so, etwa `CauseSet` und
  `causes`) und die Wirkung, die der Fall verneint (ein Satz zu Log, Trace oder Audit nennt den Gegenstand nicht beim
  Namen). Review und Verifikation halten die Liste gegen eine Suche nach diesen Wendungen im Diff. · seit slice-419 —
  Durchsetzung: Review und Verifikation; Auflösungs-Trigger: Closure dieser Welle.
- Ein Nachtag-Slice schärft Regel 11 des Eintrags „seit slice-420“ (Lerneintrag von
  [slice-447](slice-447-bestandsfaelle-ohne-kennung-von-blf-testing-taggen.md): Review F-1 und F-2 standen
  als „Tag nennt mehr, als der Fall prüft“, und die Nacharbeit zu F-4 setzte einen neuen Tag derselben Klasse, V-2):
  (11, geschärft) Ein Tag, den die Nacharbeit neu setzt, auch zu einem Befund „vergessene Zuordnung“, ist ein neuer
  Tag: Der Lauf liest ihn vor dem Commit Satz für Satz gegen den Rumpf, einschließlich dessen, was der Rumpf
  überspringt (`continue`, `?: return`, nicht geprüfte Zweige), und der Tag nennt allein die Teile, die der Fall
  prüft; der Rest steht im KDoc. · seit slice-447 — Durchsetzung: Review und Verifikation; Auflösungs-Trigger:
  Closure dieser Welle.
- Ein Nachtag-Slice schärft Regel 9 des Eintrags „seit slice-419“ (Lerneintrag von
  [slice-445](slice-445-bestandsfaelle-ohne-kennung-von-rules-catalog-process-und-security-taggen.md): Review F-1
  stand als „Dass die Abweisung kein Ereignis erzeugt, gilt so im Code“, und der Code erfasst das Ereignis; nur der
  Stand-In des Falls wirft ohne eines): (9, geschärft) Ein Satz „gilt so im Code“ liest den Hauptcode der Stelle, nicht
  den Aufbau des Falls; erzeugt ein Stand-In oder Double das Ist, nennt das KDoc den Aufbau („der Aufbau des Falls
  wirft ohne …“) und die Stelle der Spezifikation, die der Fall nicht prüft. · seit slice-445 — Durchsetzung: Review
  und Verifikation; Auflösungs-Trigger: Closure dieser Welle.
- Register-Sichtung (2026-12-10): `BEO-ALL/abdeckung-beim-umzug-der-tests-verloren` (offen, 1×) — Module mit Tests in
  einem anderen Modul (`blf-model`, `open-iam-access-types`) messen über die Vereinigung aller Einheiten;
  `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) — die Module bekommen ihre Entscheidung vor den
  Fällen (`slice-328`); `BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) — kein Plan hat
  mehr als drei Liefer-Punkte, die Matrix der Festlegungen ist darum ein eigener Slice;
  `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus` (offen, 7×; Ausgang steht aus, nicht Gegenstand dieser Welle)
  — wer in einem Slice dieser Welle eine solche Lücke findet, zählt sie dort.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- Kein neues Verhalten und kein Umbau des Hauptcodes — die Welle liefert Fälle; eine Naht über Sichtbarkeit oder
  Konstruktor hinaus ist ein eigener Slice.
- Keine Fälle zur Vorschau berechneter Werte in `blf-engine` — `slice-326` aus `wave-004-kern` legt ihren Vertrag fest;
  ihre Fälle bringt der Slice mit, der ihn baut.
- Keine Fälle zu `EngineJfr`, `EngineMessmarken` und den Messklassen der Persistenz und der Referenzanwendung — sie
  tragen die Messung von `make skalierungsmessung`;
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) verlangt sie nicht.
- Kein Ziel für Zweige und kein Mutationslauf als Gate —
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und Alternative D; die
  Mutationsproben der Slices sind gezielt und von Hand.
- Keine Senkung eines Ziels und keine weitere Ausnahme neben den Testkits und den JDBC-Klassen nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8 — beides braucht eine ADR (`AGENTS.md` §3.6,
  [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 8).
- Keine Module, die erst entstehen — sie bekommen ihre Untergrenze mit dem Slice, der sie anlegt.
- Kein Zeilenziel für `blf-persistence-postgresql` und keine Zuordnung der Positionen unter „Ohne Nachweis“ — beides
  trägt `wave-015-restabdeckung` mit
  [slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md) (Drift-Log der
  Roadmap, 2026-12-17).

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: `wave-011-testabdeckung-results.md` in `done/`, neben dieser Datei.

Zähler: ../observations/README.md (Ruheort-Pfad).
