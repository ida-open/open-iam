# Verifikation von slice-448 am 2026-12-29

**Rolle** Verifier, Codex in unabhängigem Kontext. Geprüft ist der Zweig `slice-448` ab `4c4a3ca23` auf
`main` bis einschließlich „Zuordnungen der Ressourcenarten in beiden Initialisierern prüfen“,
Baum `372ab8264f18e3fd0617e70f0eaff622dbe57579`. Grundlagen sind der Plan §§1–6, die Festlegungen aus slice-558,
das [Erstreview](2026-12-29-slice-448.md), die [Nachschau](2026-12-29-slice-448-nachschau.md) und die Laufbelege.

## Befunde

### V-1 · MEDIUM · Textform der Laufzeiteingaben

`SPEC-128` verlangt für die Textform der vier Typen „allein Kennungen“. Die Matrix N4 und die Fälle in
`EntryTypesTest` prüfen den Ausschluss von Attributwert und `previewDigest`. Zwei weitere Angaben stehen im Text
der Eingaben. Das zeigen die Textschablonen der gebauten Klassen von `blf-api` und der Aufbau des grünen Falls
„die Textform der Eingaben der Laufzeit nennt keinen Wert“.

| Typ und Stelle in `Runtime.kt` | Im Text des Falls | Bedeutung |
|---|---|---|
| `EvaluationRequest`, 126–137 | `simulate=true` | Schalter für die Simulation nach `SPEC-456` Nr. 3 a) und b). Die Datenklasse gibt ihn auch bei geschützter Textform von `change` aus. |
| `AttributeQuery`, 191–192 | `addressUse=NONE` | Angabe zum Inhalt der Anfrageadresse nach `SPEC-238` Nr. 3 a). Die eigene Textform gibt sie ausdrücklich aus. |

Beide Angaben beschreiben die Verwendung der Eingabe. Sie sind keine Kennungen. Die Mutation an
`ProposedChange` ergibt auf beiden JDKs einen Fehler bei `EvaluationRequest` wegen des Attributwerts.
Sie lässt die Lücke bei `simulate` unberührt. Für `AttributeQuery` gilt das entsprechend beim Suchwert.
Die engere Erwartung von F53 erfasst damit nur einen Teil des Satzes aus `SPEC-128`.

**Rückgabe an den Implementer.** Die Ausgabe auf Kennungen begrenzen. Die vorhandenen Fälle für N4 für
beide Typen schärfen und die beiden Abweichungen getrennt rot belegen. Den Ausschluss von Wert und Digest
einschließlich `change` erhalten. Dateitabelle, Matrix, Sensorbeschreibungen und Laufbelege nachziehen.

### V-2 · LOW · Verweise im Plankopf

§2 zitiert [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und `SPEC-542` Anm. 10
Nr. 7 und 1. Im Kopf fehlen beide Verweise. §3 führt die E2E-Regel als gelesen.
Den Bezug und die berührten Stellen gemäß `.claude/commands/implement-slice.md` Schritt 18 ergänzen.

## Abgleich von Plan, Entscheidungen und Code

Die Entscheidungen zu Nr. 1 bis 21 stehen in slice-558 §3. Die Abgrenzung aus §1 entspricht den Übergaben
aus slice-419 und slice-449. Nr. 9 bis 12 trägt slice-570, die übrigen ausgeklammerten Nummern slice-571.
Der Fall zur Pseudonymisierung aus slice-280 bleibt erhalten. Der Diff ändert keine Spec-Schicht.
Die Anleitung zur Autorisierung nennt die Felder je Art und die Ausnahme vor der Policy-Entscheidung.

| Zelle | Bestätigung aus Aufbau, Tag und roten Gegenproben |
|---|---|
| N2 | `SPEC-382` Nr. 1 h). Für sechs Arten entstehen je vier Paare. OBJECT verlangt beide Kennungen, NEW lässt bei vorhandenem Typ beide Objektformen zu. Zwei Arten tragen allein den Typ, zwei keine der Kennungen. Das ergibt sieben zulässige und 17 unzulässige Formen. Wegfall der Typ- oder Objektprüfung und beide unzulässigen Einschränkungen bei NEW fallen auf. |
| N2 Form | F-1 geschlossen. Der Tausch von OBJECT und RECORD trifft allein `Resource$WhenMappings.<clinit>`, der Tausch von NEW gegen RECORD in der Typmenge allein `Resource.<clinit>`. Der Konstruktor bleibt in beiden Proben gleich. Die frühere Auswahl übersah die erste Änderung. Das entspricht dem Nachweis der wirksamen Zuordnungen nach `SPEC-460` Nr. 12 und [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Nr. 2. |
| N4 | Wert in Validierung, Abfrage, Auswertung samt Änderung und Vorschau sowie Digest allein in der Vorschau führen zum erwarteten Fehler. V-1 bleibt offen. |
| N14a–c | `SPEC-402` Nr. 1, `SPEC-204` Nr. 2 und `SPEC-004` i). Listenvergleich, Auslassen einer Menge oder von `unknown`, engeres oder weiteres Namensmuster und leere Standardmeldung fallen auf. Das Paket der Ursache bleibt `rules.a`. Ohne Bindung entsteht der Auftrag mit `rules.b`, beim Verbot jeder Aktivierung scheitert der gültige Auftrag. |
| N15a–b | `SPEC-239` Nr. 5, `SPEC-501` Nr. 7 a) und `SPEC-483` Nr. 9 d). Beide technischen und alle vier fachlichen Phasen unterscheiden die Zulässigkeit von `grantId`. Der Systemakteur scheitert bei Beginn und Abschluss der Entfernung und bei ausgeführter Kontofreigabe. Sein Verbot bei der jeweiligen Abweisung macht den Fall rot. |
| N15c | `SPEC-366` Nr. 3 e) und c). Die erste fehlende Kopie liefert an Position 1 eine Null, die zweite an Position 0 eine 42. Auch die Zulassung von 31 oder 33 Bytes und das Auslassen der Ausgangsprüfung je Aktion fallen auf. |
| P1 | `SPEC-341` Nr. 10. Die Voreinstellung an `SourcePortRuns` ergibt `runs$default` und einen zusätzlichen Treffer bei der Methodenzahl. Die Java-Probe findet bei Auslassen eines Fundorts jeweils allein `direct$default` oder `helper$default`. Die Kotlin-Probe erfasst den gemeinsamen Namen einmal. |

Die vier Fälle zu früheren JVM-Konstruktoren bleiben gemäß F62 ohne Tag. Der Signaturstand ist unverändert
([ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) Nr. 5).
Die Tags folgen [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.

## Sensorbelege und Übergabe

- Der Gate-Beleg stimmt mit dem geprüften Baum überein. Das Protokoll des Implementers zeigt Exit 0,
  53 übernommene Einheiten, 602 bestandene Vertragsfälle, fünf gültige Integrationseinheiten, 4636 Fälle
  mit Kennung ohne Formbefund und je JDK 3959 geprüfte Formen ohne Befund. Keine Abdeckungsunterschreitung.
- Die Mutationszuordnung und Fehlermeldungen aus den Läufen des Implementers zeigen je JDK 56 rote
  BLF-Proben und vier rote IAM-Fälle bei drei Eingriffen. Die Gegenproben zur Form liegen separat vor.
- Eigenes `make stempel-check` mit Exit 0 ohne Hinweis auf ungültige oder fehlende Integrations- oder
  Generatorstempel. `git diff --check` blieb ohne Befund. Der Diff enthält keinen E2E-Auslöser.

**Lieferpunkt Angleichung offen.** V-1 und V-2 gehen vor der Closure zur Korrektur und Nachverifikation zurück.
Die Closure ergänzt den Lerneintrag, den Registerausgang und die Ausgänge beider Risiken aus §6. Nach einem
Merge sind die Stempel auf dem Lieferstand zu prüfen. Die drei Paarungen prüft die Wellen-Closure.
