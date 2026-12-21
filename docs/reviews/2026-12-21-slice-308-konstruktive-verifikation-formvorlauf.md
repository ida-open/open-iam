# Verifikation des integrierten Formvorlaufs · slice-308 · 2026-12-21

**Prüf-Art:** unabhängiger Verifier gemäß `v7.0.0` · `regelwerk/modul-11-verification.md`.

**Prüfstand:** `d6240cb72b7a64f17e147729198cbb9abda86d93`, isolierte tatsächliche Main-Artefakte
in `/tmp/open-iam-308-289-preview.lQ9Qkv`. Produktbasis des isolierten Merge `616855276` sind
`6f7248186ee5a8ea460ae2589ce983f7a0f3f366` für 308 und `60ad75c31` für 289. Der gemeinsame
Hauptzweigstand und die reale Slice-Closure stehen noch aus.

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
[ADR-0003](../plan/adr/0003-deklarative-ausdruckssprache.md) und der unabhängig geprüfte technische
Nachweisentwurf. Die sechs konkret bezeichneten Belegpflichten bleiben verbindlich.

## Tatsächlich beobachteter isolierter Formvorlauf

Der Produktionsquellstand von 308 trägt die gewöhnlichen Wert-/Typ-/Namens- und Datensatzfälle.
Der gebaute technische Prüfkreis ergänzt den bisherigen Prozesssensor um die tatsächlich gelieferten
Main-Artefakte der Module blf-rules und blf-policy. Die neue Auswahl der technischen Formen arbeitet
als zusätzliche Vereinigung mit dem alten Auswahlkreis. Die frühere Prozessformprüfung und ihre
Ortsregeln bleiben in der tatsächlichen Implementierung erhalten. Derselbe gepinnte Parser liest die
wirklichen Klassen und Deskriptoren samt Körpern, dynamischen Aufrufstellen und synthetischen Brücken.

Das Log `/tmp/308-combined-proof-preview.log` enthält den tatsächlichen Aufruf
`make -j1 process-proof-check` unter dem vorgegebenen Speicherlimit. Der Gradle-Hauptquellträger war
grün. Der anschließende Sollvergleich endete mit Werkzeug-Exit 1 (Make Exit 2), allein wegen der noch
fehlenden zusätzlichen Sollformen. Die 896 zusätzlichen Formen sind vor der unabhängigen Beurteilung
noch bewusst im Kandidatenstatus. Der tatsächliche Lauf liefert diese Befundmengen je gepinntem JDK:

| Beobachtung | JDK21 | JDK25 |
|---|---:|---:|
| Früherer vollständiger Sollumfang einschließlich jeweiliger JDK-Form | 2625 | 2625 |
| Frühere Formen in derselben Identität und unveränderten Form vorhanden | 2625 | 2625 |
| Neue tatsächliche Formen | 896 | 896 |
| Tatsächliche Gesamtform | 3521 | 3521 |
| FEHLT oder FORM gegenüber altem Soll | 0 | 0 |
| ZUSATZ gegenüber altem Soll | 896 | 896 |
| Direkte Orts-/Autoritätsbefunde | 0 | 0 |
| Tatsächliche bisherige neutrale Formbefunde wie erwartet | 12 | 12 |
| Tatsächliche zusätzliche neutrale Formbefunde wie erwartet | 4 | 4 |

Die unabhängige Mengenprüfung hat jede tatsächliche Zeile der bisherigen gemeinsamen und
JDK-spezifischen Sollform erneut mit der tatsächlichen Ausgabe verglichen. Alle früheren 2625
Formzeilen einschließlich ihrer Hashwerte sind erhalten. Die 896 zusätzlichen Zeilen sind
zwischen beiden JDKs exakt gleich und entsprechen bytegleich der vorgelegten Zusatzmenge.
`proposed-soll.tsv` zusammen mit den jeweiligen unveränderten JDK-Zeilen ergibt jeweils exakt die
3521 tatsächlichen Einträge. Die Körperberichte beider JDKs sind bytegleich.

Die vorgeschlagene neue gemeinsame Sollform ist deshalb rein additiv. Ihr SHA-256 lautet
`a09ec55743de611748ae2f149197642d6d3fe487229acac214f5b98cdd07facf`.
Beide tatsächlichen Zusatzmengen haben SHA-256
`58b572e0bcaf51586359820977d916ad60f182d8d2844fb9142f389b9d68098e`.
Der gemeinsame JVM-Körperbericht hat SHA-256
`758b776e71460380619e34d3baa4a2e88cc716ca89552870a6f5d1756ddc2256`.
Die vollständige Datei `SHA256SUMS` unter `/tmp/308-proof-preparation/integrated-inventory/` wurde
persönlich mit `sha256sum -c` abgeglichen. Der folgende fachliche Abgleich bezieht sich auf diese
tatsächlich gelesenen Formkörper und die feste Quell-/Methodenbindung.

## Unabhängige Beurteilung der konkreten Kausalrelationen

### A und B · Namensform und Wirkungsziel

Die frühere unabhängige Verifikation hält je Quelle die tatsächlich gelesene Form und die
entgegenstehende reine Klassifikation bezüglich der engeren Kennungssprache fest (Commit `b3711ade4`).
Der weitere reale Teststand `ad3cc729c` ergänzt die zulässige Attributkennung der Länge 40 und den
verorteten Formfehler der Länge 41. Die tatsächlichen Reader-Fälle sind auf beiden JDKs grün,
`CollectionDateExpressionsTest` 5/5, `RulePackageReaderTest` 16/16, je null Fehler und Skip.
Das Log `/tmp/308-name-boundaries.log` enthält 3290 geprüfte Dateien ohne Befund, null SOLID-FAIL,
die erfolgreiche Testmatrix und 2968 Fälle mit Kennung ohne Formbefund.

Die im tatsächlichen kombinierten Körperbericht gelesene Form `attributeExpression` hält die geprüfte
Quelle, den gelesenen Namenswert und seine Kontextzuordnung bis zum erzeugten `Expr.Attr`. Die gekapselte
Namensform verwendet das tatsächlich ausgewählte geeignete Muster und gibt denselben Namen an den
Knotenkonsumenten weiter. Die Form hält den vorgelagerten Reader-Einstieg, seine regulären DECIDE- und
Prozess-/Step-/Objektbefehlsreader einschließlich ihrer tatsächlichen Brücken und gefüllten Wertträger.
Die gültigen und verortet abgewiesenen Namen aus der gewöhnlichen Testtabelle sind damit am tatsächlich
gebundenen Reader konsumierte Werte. Die unveränderte Klassifikation der engeren Kennungssprache ist an
diesen gültigen neutralen Namen direkt bestätigt. Der gewöhnliche Kontextfall für `$id` bleibt erhalten.

Der tatsächliche Körper `setCalculatedRule` bindet die gelesene Kennung an die Attributnamensform und
verwendet denselben Wert in `Effect.SetCalculated`. Die gefüllten `Rule`-, `RulePackage`- und
`ReadPackage`-Formen halten die Wirkung bis `RuleChecker.checkTyped`. Dieser liest die konkrete
Wirkungskennung, die konkrete Typkennung und die auf dem Snapshot registrierte Attributdeklaration.
Die isolierte kombinierte Form enthält die wirklichen Konstruktoren, Getter und synthetischen Zugänge
beider Ketten. Die zwei zuvor gemeldeten Selektionslücken zu den Paket-/Regelwertträgern und den normalen
Prozess-/DECIDE-Einstiegen sind im tatsächlich gebauten Inventar enthalten.

Die Kausalität der zwei Namensaussagen ist am beobachteten Produktstand als konstruktive lokale Relation
geschlossen. Der konkrete reguläre Namenswert und sein Gegenfall, seine tatsächlich konsumierte Prüfung,
seine Klassenform und die einschlägige neutrale Formempfindlichkeit tragen die Aussage gemeinsam.

### C · Konkrete Datensatzdomäne

Der unabhängige vorherige Abgleich `b3711ade4` enthält die vollständige Wertelistentabelle der betroffenen
Datensatzarten gegen die festgelegten Mengen. Jede im Bestand deklarierte Enum-Konstante wurde gegen jedes
betroffene Feld über die gewöhnliche Modellprüfung typgeprüft. Tatsächlicher `ModelCaseRecordsTest` je
JDK 14/14, null Fehler und Skip. Die Werteform, Art-/Feldzuordnung und der verortete Modellverstoß sind
beobachtet. Die neue Testmethode hält die vorgegebene endliche Domänenmenge ausdrücklich als eigene
Wertrelation.

Im kombinierten tatsächlichen Formbericht ist dieselbe deklarative Feldquelle Ausgangspunkt sowohl des
konkreten Typ-Snapshots als auch der regulären Wertlesung. `ModelPackageReader` verwendet bei einer
Datensatzressource den typisierten Snapshot genau der tatsächlichen Art. Die konkret gelesene Eigenschaft
wird durch `ModelExpressionTypes` an Typ und Domäne ihres Attributs gebunden. Die gebaute gemeinsame
Enum-Relation entspricht vollständig der geprüften Zuordnungs- und Mitgliedschaftsrelation, einschließlich
Rückgabeverbrauch bei der normalen Typprüfung. Ihre tatsächliche Initialisierung und die Aufrufe über
Reader, Typsnapshot und konkrete Modellprüfung sind in der ausgewählten Form enthalten. Zusammen mit
der tatsächlichen vollständigen endlichen Werttabelle ist die lokale Domänenkausalität geschlossen.

### D · Drei tatsächliche Datensatzfelder bis zum Modellprüfergebnis

Der unabhängige vorherige Testabgleich `b3711ade4` hat für `state`, `offerId` und `relationTypeId` jeweils
den regulären passenden, anderen und fehlenden Wert zur tatsächlichen Entscheidung und den Fall einer
falschen gewöhnlichen Prüffallerwartung am tatsächlich passenden Wert (`actual=ALLOW`, `passed=false`)
beobachtet. Jeder dieser Fälle gehört zur tatsächlichen grünen Modellprüfung beider JDKs und hält sein
eigenes Feld und seinen deklarierten Typ.

Der tatsächliche Körperkreis des isoliert integrierten Artefakts hält die vollständige Datensatzquelle,
die deklarierte Art und ihre Kennung, den gebildeten Feldsatz aus dem konkreten Fall und dessen Übergabe
in die tatsächlich verwendete Modellanfrage. `RecordRef.stored` bindet den Datensatz an sein Tupel aus Art
und Kennung. `ModelCaseReader.resource` übernimmt seine Felder im realen Resource-Konstruktor. Der gebaute
`ModelCase` übergibt die tatsächliche Ressource in seiner normalen Anfrage. `TenantModelPolicy.checkCandidate`
wertet den gebundenen Fall mit dieser Anfrage aus und trägt den tatsächlich beobachteten fachlichen Ausgang
als Ergebnis. Die gebaute reguläre Wertlesung in `ModelEvaluation` verwendet genau diese Feldquelle; die
Wertfunktion erhält den dort tatsächlich gelesenen typisierten Wert. Der vollständige Formkreis umfasst
die gewöhnlichen Übergabe-, Projektions-, Konsum- sowie Konstruktor-/Getterformen und die synthetischen
Brücken dieser konkreten Relation. Die örtliche fachliche Kette und die beobachteten Wertfälle sind für
die drei Feldtypen jeweils geschlossen.

### Neutrale technische Formempfindlichkeit

Die vier Zusatzfälle sind eigenständige compilierte Anzeigeformen. Der tatsächliche JDK-Compiler baut
sie mit dem gepinnten Werkzeug. Die passende Form wird gegen ihre ausdrücklich festgelegte neutrale
Sollform gehalten, die vier Abweichungen ergeben je ihren vorgesehenen FORM-Befund. Die tatsächliche
Formprüfung unterscheidet den benutzten Empfänger, Deskriptor, Datenposition und Rückgabeverbrauch.
Die neutralen Formen und die Markierung der echten Befunde verwenden dieselbe vollständige Formnormalisierung
und denselben Vergleich wie die tatsächlich gebauten Produktformen. Sie tragen die technische Sensitivität.
Die tatsächliche fachliche Bedeutung der Produktformen ergibt sich aus der obigen unabhängigen Lesung
und den tatsächlich beobachteten regulären Werttabellen.

## Erhaltung des bisherigen Prozessnachweises und Mergeabgleich

Die formale Erhaltung der 2625 zuvor tatsächlich geprüften Prozessformen ist im isolierten Vorlauf exakt
nachgewiesen. Sämtliche früheren direkten Orts-/Autoritätsbedingungen gelangen in dieselbe Prüfung und
ergaben null Befunde. Die zwölf früheren neutralen Orakel bleiben vollständig beobachtet. Die neue
Selektionsregel ergänzt den tatsächlichen früheren Auswahlkreis, die alte Normalisierung und frühere
Sollformen bleiben erhalten. Zulässige zusätzliche Ausdrucksformen wirken daher auf die nachgewiesenen
früheren Katalog-/Prozessbindungen im betrachteten gemeinsamen Stand als reine Ergänzung.

Der unabhängige Vergleich des vorherigen isolierten 308-Inventars (900 Formen) mit dem kombinierten
Vorläufer ergibt die acht konkret ausgewiesenen früheren Schlüssel. Vier alte isolierte Konstruktor- und
Lambdaidentitäten entfallen durch die bereits geprüfte neue Paketform, vier zugehörige Körper- und
Klasseneinträge ändern sich. Der tatsächlich kombinierte Paketkonstruktor enthält seine zusätzliche
Abbruchlistenkomponente. Die übrigen Datenprojektionen von Regel-, Prozess-, Schema- und Inhaltswerten
bleiben in den tatsächlichen neu gebauten Formen an ihre bisherigen Argumentpositionen gebunden.
Das aktuelle Paketlesen enthält seine neue reguläre Abbruchlistenrelation. Der Abbruchlistenfall
und die Reader-/Namens- und Prozessliteralfälle bleiben in der tatsächlich zusammengeführten Testquelle.
Die überholte Ablehnung von nun unterstütztem `processAborts` entfällt, die übernommenen positiven und
verorteten Formfälle bilden die aktuelle zugesagte Sprache ab. Die neue unterstützte Datumsoperation
wird im syntaktischen Negativfall durch eine weiterhin unzulässige Operation ersetzt, die frühere
Ablehnungs- und Audit-Zusage bleibt erhalten. Die regulären Fach- und Sensorbeschreibungen beider Slices
stehen in der kombinierten Fassung. Die Matrix/Stempel sind auf dem finalen Stand durch ihre tatsächlichen
Prüfeinheiten zu erneuern.

Die früher bestätigten 377-/545-Ausgänge und deren tatsächlich wirksame Struktur-/Lesepfadbedingungen
sind dem separaten 308-Produktstand in der Zwischenverifikation zugeordnet. Ihre vollständige reguläre
Wiederprüfung auf dem gemeinsamen tatsächlichen Lieferstand bleibt eine Abnahmebedingung von 308.

## Verdikt und Übergabe

Die sechs tatsächlich gebauten und unabhängig gelesenen lokalen Kausalketten (zwei Namensformen, eine
konkrete Datensatz-Enum-Domäne und drei konkrete Feldwertprojektionen) sind im geprüften isolierten
Artefakt durch die vollständige konkrete Strukturrelation, die regulären beobachteten Wert-/Typ-/Namens-
und Modellprüffälle und die tatsächlichen neutralen Formbefunde mindestens gleichwertig konstruktiv
erfasst. Die 896 vorgeschlagenen additiven Sollformen sind als konkrete technische Grundlage unabhängig
beurteilt. Für deren Übernahme ist der tatsächliche endgültige Main-Merge und die Wiederprüfung der
Formrelation am daraus real gebauten Produktstand erforderlich. Das vorläufig ausgeführte Soll-Gate
meldete die neu hinzukommenden Formen mit Exit 1. Das exakte tatsächliche endgültige Gate bleibt fällig.

Kein neuer fachlicher Produktbefund in diesem abgegrenzten kombinierten Vorlauf. Die frühere besonders
bezeichnete Nachweisform in §2 bleibt bis zur ausdrücklich angenommenen gemeinsamen technischen
Entscheidung und vollständigen tatsächlichen Erfüllung ihrer Voraussetzungen verbindlich und offen.
Eine präzise normative Entscheidung darf ausschließlich die sechs konkret nachgewiesenen technischen
Beleggegenstände betreffen. Alle regulären Fach-, Sicherheits-, Port-, PG-/E2E-, Gate-, Stempel-,
Abdeckungsmatrix- und sonstigen DoD-Pflichten sowie die bereits angenommenen früheren konstruktiven
Verträge bleiben vollständig. Kein Closure-Häkchen oder formeller Schluss einer bisherigen Pflicht.
