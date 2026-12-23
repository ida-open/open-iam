# Nachschau: slice-061, Erasure-Form und historische Einrichtung — 2026-12-21

**Rolle:** Reviewer · **Prüfstand:** `cfeec6557` · **Gegenstand:** genaue Formnachschau auf den tatsächlich
gebauten Artefakten beider gepinnter JDKs und E-1a der Einrichtungsnachschau. Geltende Normen SPEC-441 Nr. 2,
Nr. 4 d)/g), SPEC-256 Nr. 1 b) und Nr. 2 b), SPEC-402 Nr. 7 j), SPEC-082, SPEC-460 Nr. 12, Accepted
[ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
[ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md) und
[ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md) und slice-061 §2/3. Eingänge:
`cfeec6557` und die festen JDK-Berichte unter
`/tmp/061-form-r6`, der vorige eingefrorene Formbericht `/tmp/061-form-r4` und die tatsächlichen Laufprotokolle
`/tmp/061-relation-typed-build-r5.log` und `/tmp/061-relation-typed-build-r6.log`. Der Reviewer nahm keine
Produkt-, Sensor- oder Sollstandsänderung vor und startete keine schweren Läufe.

## E-1a: historische Layoutinventur

**Geschlossen.** Die echte vollständige physische Ausgangsinventur bleibt ein gebundener Gegenstand. Der aktuelle
Einrichtungssnapshot muss vollständig darin enthalten sein. Der neue Einrichtungsweg akzeptiert wieder zusätzlich
fortbestehende historische Typen. Die ursprüngliche E-1-Korrektur bleibt erhalten, denn das konkrete Legacy-Profil
bindet seine vollständige historische Dreiermenge unabhängig von der aktuellen Prozess-Registry in
`LegacyStandCauseSetup` und gleicht die dazugehörigen deklarierten Objekt- und Relationslayouts ab.

Der neue gemeinsame reguläre PostgreSQL-Fall in `StandCauseUpgradeIntegrationTest` heißt
`Einrichtung bindet auch fortbestehende historische Layouts des Ausgangsinventars`. Er verwendet den tatsächlichen
historisch erweiterten Ausgangskatalog, ein Objekt des aktuellen Typs und ein weiterhin physisch vorhandenes
historisches Rollenobjekt. Der echte Einrichtungsaufruf erhält Fachwert und Historie des Rollenobjekts, richtet
allein den aktuellen Snapshot mit vier Typen ein und wiederholt den Auftrag wirkungslos. Die vollständige
Inventurprüfung und unabhängige physische Katalogbindung gelten weiter. Ein historischer Layoutbeleg wird also
weder aus dem gebundenen Inventar noch aus dem Datenbestand entfernt.

Das echte PostgreSQL-Integrationstarget lief in R5 (Protokoll Zeilen 1631–1632) mit dem beobachteten Hash
`a9c43ce7863772b7c403c7c8071d8cf06835312372a92d71757d196ddee2d1d1` und `PASS`. Derselbe
Integrationsstempel ist im Prüfcommit eingecheckt; R6 übernimmt ihn nach Eingangsprüfung (Zeilen 1572–1573).
Die R6-Vertragsprüfung beobachtet 596 bestandene Fälle und 0 fehlgeschlagene Fälle (Zeile 1570). Der
Legacy-Durchstich gehört weiterhin zur vorgesehenen regulären Closure-E2E.

## Vollständige konkrete Erasure-Brücke

Das frühere Formreview hatte die fachliche Zulässigkeit der Standträger-Erasure bestätigt, aber ihre vollständige
unmittelbare Körper- und Grenzbindung im Formnachweis offen geführt. Diese Bindung ist jetzt in den tatsächlichen
beiden R6-Artefaktberichten vorhanden. Die Prüfgrenze erfasst die vollständigen beschlossenen Körper des öffentlichen
`PostgresStandCauseStore.eraseTenant`, des `JdbcStandCauses`-Konstruktors und seiner lokalen Erasure samt Fabrikkörper.
Die bestehende Ortsprüfung führt die zusätzlichen konkreten lokalen Erasure-Kanten. Ihre vorherigen Einträge und
Zählregeln bleiben erhalten. Die regulären neutralen Beispiele halten weiterhin die bekannten Befunde.

Im vollständigen JVM-Körper des öffentlichen Speicheraufrufs wird `limit` vor dem Datenzugriff auf Positivität
geprüft. Der JDBC-Zugang wird durch die vorhandene Transaktion und genau deren angeforderten Mandanten bestimmt.
Der lokale Konstruktor speichert dieselben beiden gebundenen Argumente. Sein Erasure-Körper verwendet diese
Verbindung und den gebundenen Mandanten und reicht die tatsächliche Grenze an den gemeinsamen Erasure-Vertrag
weiter; dessen Ergebnis geht an den Aufrufer. Der Fabrikkörper hält ausschließlich die beiden mandantengebundenen
Standträgertabellen in derselben bisherigen Modellform fest. `RecordErasure.erase`, die alte Modulressourcen-Fabrik
`RecordErasure.of` und `JdbcTableErasure.erase` behalten ihre bisher bestätigten Körper und Aufrufbindungen. Damit
bleiben der reguläre Mandanten-/Tx-/Limitvertrag, die Gesamtsumme und die installationsbezogene Abgrenzung erhalten.

## Tatsächlich gebaute Basiskomposition

Der unmittelbar aus dem aktuellen Hauptartefakt gelesene Hauptkonstruktor von `Basiskomposition` trägt die neue
Wirkungsbindung. Der lesende Vergleich seiner symbolischen Aufrufe, Feldzugriffe, Erzeugungsformen und
Quellbindungen mit dem R4-Körper stimmt mit dem tatsächlichen Quellendiff überein:

- Der gemeinsame `PostgresStandCauseStore` wird mit dem bereits ausgewählten und gebundenen Objektport gebaut.
- `DormantRelationWriter` erhält den tatsächlichen Identitäts-Satzspeicher, denselben Standport und den
  vorhandenen Katalog. Der Identitätsteilnehmer erhält diesen Writer an der geschuldeten Stelle.
- `ObjectComponent` und der bei gebundener Provisionierung erzeugte `OrderProcessor` erhalten dieselbe
  Standportinstanz. Die jeweiligen geänderten Konstruktordeskriptoren entsprechen den tatsächlichen neuen
  Argumenten. Die bisherige übrige Produktverdrahtung bleibt erhalten.
- Der bisher unabhängig bestätigte Modulressourcenkreis, seine Profilbindung, die Ressourcenliste und daraus
  gebildete `recordStores`-Liste sowie die gebundenen Prozess-, Katalog-, Audit-, Berechtigungs- und
  Installationsroutinen behalten ihre konkreten symbolischen Bindungen. Der unveränderte restliche Formbestand
  bestätigt dies. Änderungen der JVM-Offsets, lokalen Slotnummern und Deskriptoren folgen den neuen Konstruktionen.

## Konkreter beobachteter Formdelta

Die bisherige gemeinsame und jeweilige JDK-Sollform wurde vollständig mit den tatsächlich gespeicherten Berichten
`actual.tsv`, `authority-findings.txt`, `findings.txt` und den Körpern beider JDKs verglichen:

| Vergleichsgröße | JDK 21 | JDK 25 |
|---|---:|---:|
| Bisherige Sollformen | 3521 | 3521 |
| Exakt erhaltene bisherige Formen | 3519 | 3519 |
| Geändert deklarierte bzw. gebaute bisherige Formen | 2 | 2 |
| Neue zusätzliche Formen | 10 | 10 |
| Tatsächlicher Formumfang | 3531 | 3531 |
| Orts-/Autoritätsbefunde | 0 | 0 |
| Neutrale Ergebnisse | 12 | 12 |
| Ausdrucks-Neutralergebnisse | 4 | 4 |

Alle zehn neuen und die zwei geänderten Formen sind zwischen beiden JDKs im Inhalt gleich. Die 12 und 4
neutralen Berichte sind je JDK vollständig identisch zum vorigen tatsächlichen Formbericht. Die verbleibenden
zwölf Formabweichungen gegen den bisherigen Sollstand bezeichnen ausschließlich folgende tatsächlich geprüften
Zusatzbindungen und die zwei aus ihnen hervorgehenden geänderten deklarativen bzw. gebauten Formen:

| Formgruppe | Geprüfter normierter Zuwachs |
|---|---|
| Sechs zusätzliche Aufruf-/Referenzformen | Der reguläre öffentliche Standport-Einstieg zur lokalen Erasure; die lokale Erasure mit der vorhandenen Erasure-Fabrik, der konkreten Fabrikreferenz, dem gebundenen JDBC-Erasure-Empfänger und der gemeinsamen Erasure-Operation; die neue zweitabellige Fabrik mit dem vorhandenen Erasure-Konstruktor. |
| Vier zusätzliche vollständige Memberformen | `PostgresStandCauseStore.eraseTenant`, `JdbcStandCauses.<init>`, `JdbcStandCauses.eraseTenant`, `RecordErasure.Companion.standCauses`. |
| Eine erweiterte Klassenform | Die deklarierte Companion-Klasse von `RecordErasure` erhält die neue geschuldete Standträgerfabrik. |
| Eine geänderte bisherige Memberform | Der vollständige vorhandene Hauptkonstruktor von `Basiskomposition` mit der oben nachgeprüften zusätzlichen, konkret gebundenen Standport- und Writer-Initialisierung. |

Der bisherige gemeinsame und JDK-spezifische Sollbestand außerhalb dieser zwei geänderten Formen ist unverändert.
Insbesondere sind alle bisher geschlossenen Prozess-, Katalog-/Publikations-/Installationsformen 289 und die
Ausdrucks-/Namens-/Datensatzwertformen 308 einschließlich der wirkenden Empfänger und Projektionskörper erhalten.

## Verdikt

**Die fachliche und technische Form-Nachschau des konkreten R6-Deltas ist bestätigt.** Die vollständigen neuen
Brückenkörper und die tatsächliche öffentliche Speichergrenze tragen den vorigen Formbefund. Der konkret
beobachtete, eng begrenzte Sollformzuwachs ist nach der bestehenden
[ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md)/0149-Regel fachlich
freigabefähig.
Der Umfang dieser Bestätigung ist genau die obige zehnteilige additive Formmenge und die beiden konkret
nachgeprüften erweiterten Formen. Die bestehende geschlossene Orts-, Form- und Wirkungsprüfung und alle anderen
Sollformen bleiben verbindlich. Nach dem tatsächlichen neuen Stand sind beide gepinnten JDK-Prüfungen zusammen
mit den regulären Sensoren erneut vollständig auszuführen. Diese Nachschau ersetzt die abschließende unabhängige
Verifikation und die regulären Closure-Läufe nicht. Weitere laufende 061-Bauänderungen liegen außerhalb des
fest geprüften R6-Deltas und unterliegen ihrer eigenen tatsächlichen Form- und Fachprüfung.
