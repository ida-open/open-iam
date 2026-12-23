# Unabhängiger Formreview – Standträger-Erasure (slice-061)

**Datum:** 2026-12-21 · **Rolle:** Reviewer · **Gegenstand:** unbearbeitete tatsächliche JDK-Formberichte des
061-Zwischenstands, reguläre Standport-Bindung aus `80cabdbc4`, eingegangener Wirkungsort der gemeinsamen Formprüfung.
Der Reviewer hat weder Produkt- noch Sensorquellen, Sollformen oder Laufbelege geändert. Ein eigener Lauf wurde
nicht gestartet. Die aktuell weiterbearbeiteten anderen Lieferteile erfordern ihren abschließenden Review.

## Fachlicher Gegenstand und Eingang

- SPEC-402 Nr. 7 b) und h), SPEC-441 Nr. 2 a), c) und g), Nr. 4 d) und g) (4), Nr. 9 PERS-CT-29, SPEC-304
  Nr. 1, SPEC-301 Nr. 5 b), [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- Accepted [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md) und
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md), insbesondere ihre
  vollständigen Wirkungs-, Transaktions- und
  Formpflichten gemäß SPEC-005 Nr. 7, SPEC-082 und SPEC-460 Nr. 12.
- slice-061 §2/3 (Standträger, ihre Speicherverträge und Erasure), slice-308 §2/7 und
  `harness/sensors/process-proof-check.md`.
- Lesender Abgleich des bereits real beobachteten `authority-findings.txt`, `actual.tsv` und `jvm-bodies.txt`
  jeweils beider JDKs gegen die gemeinsame und die jeweilige JDK-Sollform. Die Hauptquellen der betreffenden
  Speicher, ihre tatsächlichen Vertragsaufbauten und die früher unabhängig geprüfte Basisstufe wurden gelesen.

## Fachliches Urteil über den konkreten Löschweg

Der neue Driven Port `StandCauseStore` muss nach SPEC-441 Nr. 4 g) (4) die eigenen Träger entfernen können.
Sein `eraseTenant` zählt nach Nr. 4 d) Datensätze, begrenzt die Gesamtzahl je Aufruf und liefert bei leerem
Mandantenbestand 0. Die Erasure erhält die Geltungsraumbindung und die gemeinsame Transaktion. Der reguläre
Mandantenlöschlauf arbeitet unter den geschuldeten Sperren nach SPEC-301 Nr. 5 b). Die zugehörige Adapteroperation
ist Gegenstand von 061; die spätere vollständige produktive Löschlaufbindung hat ihren bereits zugeordneten Träger.

Die direkte gelieferte PG-Implementierung hält diese lokale Vertragspflicht ein:

| Prüfglied | Tatsächliche Bindung |
|---|---|
| `PostgresStandCauseStore.eraseTenant` | Verlangt eine positive Gesamtgrenze und verwendet `tx.jdbc(tenantId)` der aktiven Transaktion. Der bestehende JDBC-Transaktionszugriff prüft den Geltungsraum vor Datenzugriff. |
| `JdbcStandCauses.eraseTenant` | Der im Speicherzugriff gebundene Mandant und dieselbe Transaktionsverbindung bestimmen die reguläre lokale Erasure. Die Methode gibt die Gesamtsumme des vorhandenen Erasure-Helfers zurück. |
| `RecordErasure.standCauses` | Die feste Trägertabellenmenge entspricht den beiden mandantengebundenen Basisträgern und Einrichtungsständen dieser Norm. Die neue Fabrik erhält den privaten Konstruktor und den bestehenden Modulressourcen-Fabrikweg. |
| `RecordErasure.erase` und `JdbcTableErasure` | Der bestehende Wirkungs- und Zählpfad wird wiederverwendet. Er reicht die verbleibende positive Grenze und den gebundenen Mandanten durch; die bestehende Datenhaltung verwendet die Transaktionsverbindung und gebundene Mandantenparameter. Der bestehende Löschmechanismus und sein Modulressourcenvertrag sind unverändert. |
| `MemoryStandCauseStore.eraseTenant` | Entsprechender eigener Speichervertrag in der gemeinsamen Memory-Überlagerung; Mandantenbindung, positive Grenze, gemeinsame Anzahl und transaktionale Entfernung beider Trägerarten. |

Die Tabellenmenge enthält ausschließlich mandantenbezogene Urheberträger und deren Typ-Einrichtungsstände. Der
installationsbezogene Abschlussbeleg steht außerhalb dieser Erasure. Die lokale Bindung ist fachlich zulässig und
bildet eine konkret geschuldete Speicherwirkung. Sie führt keine fachliche Prozessentscheidung aus.

Der gemeinsame `StandCauseStoreContract` beobachtet in beiden Adapteraufbauten die begrenzten Erasure-Seiten und
Rückgabewerte einschließlich leerem Bestand, positive Grenzpflicht, zwei selbständig gespeicherte Mandantenbestände,
Erhalt des anderen Mandanten und Geltungsraum. Die zuvor von mir geprüfte Korrektur von PERS-CT-18 und ISO-03 ist
enthalten. Der gestempelte Memory-Vertragsbericht des festen Stands führt die entsprechenden tatsächlichen PASS-
Fälle. Die echte PG-Vertragsintegration der Einrichtungsstufe wurde bereits vom Implementer ausgeführt und war grün.
PERS-CT-29 ist insgesamt noch Teil, bis die übrigen zugeordneten Produktpfade tatsächlich belegt sind.

## Konkreter beobachteter Formdelta

Die bisherige gemeinsame Sollmenge zählt mit dem jeweiligen JDK-spezifischen Eintrag 3521 Formen. Der aktuelle
beobachtete Zwischenstand zählt je JDK 3527 Formen. Der Vergleich sortierter gemeinsamer und JDK-spezifischer
Soll-/Ist-Mengen ergibt auf beiden JDKs denselben fachlichen Deltaumfang:

| Befund | JDK 21 | JDK 25 |
|---|---:|---:|
| Exakt erhaltene bisherige Formen | 3520 | 3520 |
| Alte Klassenform, deren deklarierte Klasse erweitert ist | 1 | 1 |
| Neue oder erweiterte Formzeilen | 7 | 7 |
| Gemeldeter neuer Wirkungsort | 1 | 1 |
| Beobachtete bisherige neutrale Beispiele | 12 | 12 |
| Beobachtete Ausdrucks-Neutralbeispiele | 4 | 4 |

Alle Unterschiede der konkreten Soll-/Ist-Menge betreffen den Standträger-Erasure-Zuwachs und die damit geänderte
Deklaration der Companion-Klasse von `RecordErasure`. Die bestehende Klassenform erhält einen zusätzlichen Member.
Die schon enthaltenen Methodenformen der bisherigen Fabrik und Erasure sowie deren bestehende Wirkungs- und
Empfängerbindungen sind bytegleich im Formvergleich. Die sechs besonderen Formrelationen aus
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) und die
bisherigen geschlossenen Prozesskontexte sind in den beobachteten Formen vollständig erhalten.

Der gemeldete zusätzliche Wirkungsort bezeichnet den Übergang von der neuen lokalen Erasure des Standport-
Adapters zum bereits vorhandenen gemeinsamen Erasure-Vertrag. Der rote Befund ist eine korrekte Beobachtung der
zusätzlichen tatsächlichen Wirkungskante durch den bestehenden Sensor. Die Prüfung meldet den neuen Ort wie
vorgesehen. Ihre Entscheidung über die vollständige zulässige gebaute Form steht noch aus.

## Noch erforderliche vollständige Formbindung

Die neue unmittelbare Brücke muss dem weiterhin verbindlichen Nachweis der tatsächlichen lokalen Tx-, Mandanten-
und Wertprojektion nach SPEC-082 und
[ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)/0149 entsprechen. Die
beobachteten JVM-Formen halten bereits die
vollständige konkrete Fabrikform, die bestehenden Löschkörper sowie die zusätzlichen Aufrufe. Die vollständige
Körperform der neu angeschlossenen unmittelbaren Übergabebrücke ist im vorhandenen Bericht noch nicht als eigenes
verbindlich verglichenes Prüfglied ausgewiesen. Für die Abnahme sind auch ihre tatsächliche Eingabe- und
Transaktionsbindung und die zugehörige öffentliche Speichergrenze über dieselbe bestehende vollständige
Formprüfung zu halten. Der reguläre Port-/PG-Nachweis bleibt zugleich verpflichtend.

## Urteil zur Additivität und weiteren Prüfung

Die angenommene [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) fordert
ausdrücklich die Aufnahme neuer fachlich legitimer Wirkungskanten in die geprüfte
geschlossene Form. [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) Nr. 2 und 4
sowie seine Konsequenzen verlangen den nachvollziehbaren fachlichen
Sollabgleich und die erneute unabhängige vollständige Prüfung der betroffenen Ketten. Eine enge, ausdrücklich
freigegebene additive Erweiterung der konkreten geschlossenen Form für genau diesen normierten Standträger-
Erasureweg ist daher innerhalb der bestehenden Entscheidung grundsätzlich zulässig. Sie erweitert den tatsächlich
geprüften Wirkungskreis um die neue vertragliche Speicheroperation. Die bestehende strenge Form-, Orts-, Kontext-
und Wirkungspflicht bleibt maßgeblich; alle anderen geprüften Formen und Kausalbelege sind zu erhalten.

Der derzeitige rote Lauf und der vorliegende Teilreview sind noch keine solche vollständige Freigabe. Der konkrete
neue Übergabekörper und seine Bindungen müssen in die vollständige geprüfte Form aufgenommen und am tatsächlichen
integrierten Stand unabhängig bestätigt werden. Anschließend gelten die regulären beiden JDK-Prüfungen,
Port-/PG-Verträge, Gate- und Closure-Läufe. Eine Entscheidung, welche laufenden technischen Bauarbeiten davon
abhängen, trifft der koordinierende Agent unter den bestehenden Betreiberfreigaben.

**Verdikt:** Die konkrete lokale Standträger-Erasure ist fachlich zulässig. Ein enger genehmigter Sollformzuwachs ist
nach dem bestehenden Regelwerk möglich, sobald die vollständige zusätzliche Übergabebindung nachgewiesen und
unabhängig bestätigt ist. Die aktuelle Formabweichung bleibt bis dahin offen.
