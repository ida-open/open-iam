# Verifikation zu Slice 465 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-465`, veröffentlichte Anspruchsbasis `10ffbe0aa6027c696692f5539f00d08ba51c5cb6`,
technischer Prüfstand `3b5ccd2385105f13a45d8a4529080fafdd6292cf`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

**Eingangs-Kontext**

- Slice 465 §1–3 und §5–7, Welle 011 §3 und §5 sowie die Liefergrenzen von Slice 351,
  Slice 352 und Slice 353. `SPEC-101`, `SPEC-441` Nr. 2 h) (1), `SPEC-453` Nr. 1,
  `SPEC-514`, `SPEC-537` bis `SPEC-539` und `SPEC-542` Anm. 10.
- Die Anforderungen an Provisionierungsziel, Bibliothekskomposition und Mandantenbezug.
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Zusammensetzung, stempelbare Unit-Messung, Kennungen und Verifikationspflichten.
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie `v7.0.0` · `regelwerk/modul-11-verification.md`
  §Bewusstes Brechen für DoD-Testbehauptungen. Die Prüfung liest feste Git-Objekte, JUnit-XML und
  Laufquittungen im Slice-Worktree und in der getrennten Gegenprobenkopie.

## Plan- und DoD-Abgleich

- **Basiswurzel.** Die eingespeiste Verbindungsquelle liefert genau einen physischen Bezug. Der Decorator
  erhält einmal einen echten `PostgresConnectionPool`. Beim Aufbau bleiben Ausleihen und Schließungen null.
  Der Callback erhält den mit `rules` referenzgleichen Katalog. Der gelesene Snapshot entspricht `IDENTITY`.
  Die statische Keycloak-Bindung hält Mandant, Zielkennung, Bindungskennung, Adresse und Typ. Das Schließen
  der Komposition ergibt einen physischen Schließaufruf.
- **Neutrale Modellkomposition.** Eine eigene beobachtete Quelle mit gleichem Pool- und Schließorakel. Der
  Callback erhält denselben Katalog wie `app.catalog`. Der Snapshot `blf_messperson` stimmt wertgleich
  überein. Die zusätzliche Abfrage nach `identity` liefert null.
- **Reguläre Messung und Sperrklinke.** `814/1.187` gedeckte Modulzeilen, Untergrenze 65 %, Nettozuwachs 217
  Zeilen gegenüber `597/1.187`. Zielrest 136 Zeilen zu 80 %. Konfiguration, Spezifikationswert und Historie
  sind gleichlautend. Die Closure verankert den veröffentlichten Ausgang.
- **Kennungen und Matrix.** Beide KDocs benennen allein den geprüften Verbindungsbezug aus `SPEC-441`
  Nr. 2 h) (1). Der Basisfall kennzeichnet aus `SPEC-453` Nr. 1 die beobachteten Konfigurationsfelder.
  Ziel- und Bindungskennung sind synthetisch und verschieden. Matrix, Sensorindex und Beschreibung
  entsprechen diesem Prüfumfang.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **E2E.** Die Testquelle im Referenzmodul erfüllt den Auslöser. Die Closure fährt die beiden Targets
  nacheinander nach dem letzten Hauptstandsabgleich und belegt Exit und Commit in §7.
- **Getrennte Berichte.** Der Reviewer prüfte den Diff bis `3b5ccd238`. Dieser Bericht bestätigt im
  getrennten Kontext die fachlichen Orakel und Laufbelege. Beide Berichte gehören vor dem Lifecycle-Move
  nach `docs/reviews/`.
- **Closure und Register.** §7 braucht den Lerneintrag, die Registersichtung und belegte Risikoausgänge.
  Die drei Paarungen prüft die Wellen-Closure.

**Liefergrenzen.** Die Suite beobachtet den regulären lokalen Konstruktoraufruf und die verfügbaren statischen
Katalogwerte. Der JDBC-Ersatz akzeptiert nur `close`. Seine Zähler beobachten Bezug, Ausleihe und Schließen.
Der Secret-Provider des Basisfalls unterbricht einen Aufruf mit einem Testfehler. Der Prüfumfang der beiden Tests
endet am Katalog-Callback und an der statischen Zielbindung. Transaktionen, Verleihverhalten, Schema,
`initialize`, `attach`, Zielzugriff, Betreiberübernahme, Autorisierung, Secret-Auflösung, Broker und Archivstart
haben ihren eigenen Nachweisträger. Die DoD-Zeilen zu den zwei Konstruktoren bleiben innerhalb der Abgrenzung von
§1 und der Liefergrenzen von Slice 351 bis Slice 353.

## Messung und Laufbelege

- Der reguläre Lauf auf `e99d8c7107088f210d14a6f65bd78656e5ad227c` endete um 12:04:32 MEZ
  mit Exit 0. Die XML-Suiten `jdk21-e99d8c710.xml` und `jdk25-e99d8c710.xml` belegen je zwei
  bestandene Fälle ohne Auslassungen. Die Unit-Stempel beider JDKs führen `PASS`. Die JDK-21-Messdatei
  führt dieselbe Eingabekennung wie ihr Unit-Stempel. Die referenzbezogenen Stempel und die Matrix
  gingen ohne zusätzliche Testquelländerung in `3b5ccd238` ein.
- Der veröffentlichte Messstand `113504fae` liefert `597/1.187` Zeilen. Bis zur veröffentlichten
  Anspruchsbasis änderten sich ausschließlich die drei Planungsdokumente. Der reguläre Lauf ergibt
  `814/1.187` Zeilen (68,5 %) und `375/749` Zweige (50,0 %). Bei unverändertem Nenner braucht das
  80-%-Ziel mindestens 950 Zeilen. Die Untergrenze folgt als größtes Vielfaches von fünf unter 68,5 %.
  Die Messung vereint Unit-Eingänge. E2E-Daten zählen separat. Der Diff enthält keine neue Ausnahme.
- Die Matrix des regulären Laufs nennt 2.340 Fälle mit Kennung, 504 Festlegungen ohne Nachweis und null
  Befunde. `SPEC-441` gewinnt zwei Unit-Fälle. `SPEC-453` erhält seinen ersten Matrixeintrag.
  Der Matrixeintrag bestätigt die Kennung und Teststufe. Die Prüfung der Reichweite bleibt an
  den konkreten beobachteten Eigenschaften.
- Das Vollgate lief am 16. Dezember von 12:06:50 bis 12:11:17 MEZ auf dem sauberen Stand
  `3b5ccd238` und endete mit Exit 0. Das Doku-Gate prüfte 2.772 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `2276c7471742bb3a862c7c85ead35769755b6b8e10afc5eb9ca05dcd468a154a`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlende oder ungültige Integrationseinheit
  oder Generatoreinheit. Die drei Integrationsstempel und die zwei DDL-Stempel sind gegenüber
  dem veröffentlichten Hauptstand bytegleich.

## Empfindlichkeit der Orakel

Die getrennte Kopie basiert auf `3b5ccd238`. Der aufgezeichnete Quellunterschied ergänzt im Unit-Test vier
Varianten des Basisfalls. Der Produktquelltext bleibt bytegleich. Der Lauf `make test` endete um 12:12:07 MEZ
mit dem erwarteten Exit 2. Die Suiten `orakel-jdk21.xml` und `orakel-jdk25.xml` belegen je vier
`org.opentest4j.AssertionFailedError` an den vorgesehenen Prüfstellen, zwei zugleich bestandene reguläre Fälle
und null Auslassungen oder Laufzeitfehler.

- **Katalogwert.** Die Abfrage nach einem unbekannten Typ erhält beim Vergleich mit `IDENTITY` null,
  Zeile 117 der Prüfkopie.
- **Verbindungszahl.** Ein auf zwei physische Verbindungen konfigurierter Vorrat liefert zwei Bezüge
  bei erwartetem einem Bezug, Zeile 168.
- **Bindungskennung.** Der Vergleich liest die geänderte synthetische Bindungskennung bei unverändert
  erwarteter Kennung, Zeile 205.
- **Schließzahl.** Ein zusätzlicher Schließaufruf in der Testprobe ergibt zwei Schließungen bei
  erwartetem einem Schließen, Zeile 256.

## Befund am Plan und Verdikt

§3 des technischen Planstands nennt eine synthetisch geänderte Zielkennung als Gegenprobe.
Die getrennte Probe ändert die **Bindungskennung**. Der reguläre Basisfall prüft Zielkennung
und Bindungskennung unabhängig. Die Closure führt als Nachweisgegenstand die Bindungskennung
und präzisiert §3 im Inhaltscommit.

**Verdikt.** Die technische DoD, der Plan-vs-Code-Abgleich und die belegten Unit-Prüfungen sind bestätigt.
Vor dem Merge liegen die präzisierte Gegenprobe in §3, die Inhalte der Closure-Notiz, beide Berichte
und das Vollgate auf dem Liefercommit vor. Die E2E-Belege trägt die Closure gemäß
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) ein.
