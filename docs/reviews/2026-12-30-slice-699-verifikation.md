# Verifikation von slice-699 am 2026-12-30

**Ergebnis.** Zwei Lieferpunkte sind im Prüfumfang bestätigt. Beim dritten fehlt der Vertragsnachweis
für R14. Die DoD ist damit offen. V-1 geht vor der Validierung und Closure an den Implementer zurück.

**Prüfstand.** Separates Archiv des Lieferstands `a1d66ca364eb26d1a82193aa581e91efb1cef1a8`.
Die Basis auf `main` ist `c8ce827acc454c443c651e0718aaf5cb318e6c62`. Geprüft sind die 120 Pfade
der Lieferung, davon 51 außerhalb der Stempel. Die Pfadliste stimmt mit Git überein, der SHA-256-Wert
des Inhaltsdiffs ohne Stempel ist `23b819cd86259e350cc9029ff8f1db7bf469795481387778afc530ad331c5597`.
`git diff --check` blieb ohne Befund. Zum geprüften Merge `341e195b0` kamen allein Matrix und Stempel hinzu.
Die fünfte Reviewrunde schließt F-20, der Review der Zusammenführung meldet keinen offenen Befund.

## V-1 · R14 fehlt im Vertragsbericht

**Bezug.** slice-699 §2 „Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe“, §3 R14 und
Satztabelle, [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) §Fitness Function R14,
SPEC-123 und [ADR-0094](../plan/adr/0094-bericht-von-contract-test-aus-dem-gestempelten-test-task.md).

Die Audit-Kette muss die alten Prüfsummen erhalten und die neue Auswahl ohne Attribut und Wert führen.
R14 nennt dafür ausdrücklich den Bericht von `make contract-test`. Nach `repo.mk` Z. 172–180 liest
dieses Target die Portberichte der beiden Testkits aus `make test`. Der gemeinsame Bericht enthält
637 bestandene Fälle. Für `audit-log` führt er PERS-CT-01, PERS-CT-07 und ISO-06, für
`audit-chain-store` zusätzlich PERS-CT-16, PERS-CT-18 und ISO-01/03.

`AuditChainStoreContract.kt` verwendet beim Anfügen `AuditLogContract.seal`.
`AuditLogContract.kt` Z. 53–87 erzeugt `contract.action` oder `AUDIT_CHECKPOINT` und setzt
`"e$number>$previous"` als Hash. Diese Kette prüft die Verkettung. Sie erzeugt keine Auswahl
mit `REJECTED_FALLBACK` und berechnet keine Prüfsumme über die kanonischen Bytes der Auswahl.
Die neuen Prüfungen in `AuditProcessSelectionSupplementTest` und `ChainedAuditWriterTest` gehören zu
`blf-model-tests` und `blf-security`. Die PostgreSQL-Vektoren laufen in der Integration. Keines dieser
Ergebnisse fließt als R14 in den Vertragsbericht ein.

**Gegenprobe und Abhilfe.** Die vorliegende Mutation A setzt `omitted` auch bei alten Ereignissen.
Der XML-Bericht zeigt die abweichende ältere Prüfsumme im Modelltest. Der gebundene Portfall muss
diese Änderung ebenfalls erkennen. Im Testkit eine Kette mit alter und neuer Auswahl an einen
passenden Vertragsfall binden, die bisherige Prüfsumme und den genauen zulässigen Inhalt der neuen
Auswahl prüfen und den roten Gegenfall dort belegen. Danach die Zuordnung in Plan, Sensoren und
Bericht prüfen. Für den geprüften Stand ist kein Fehler an der fachlichen Audit-Ausgabe belegt.

## Plan, Entscheidungen und Lieferung

1. **Weiterlaufen und Auslassen.** [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
   und [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) samt Grenzfall der späteren Änderung,
   SPEC-401 Nr. 3 e) (3) und Nr. 4 k) (1) bis (4), (6), SPEC-386 Nr. 9 b), ARC-004 und
   [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md)
   stimmen im vereinbarten Umfang mit dem Ablauf überein. `ProcessRejection` sucht auf dem Weg des
   Ereignisstands O. Bei noch offenem Regelergebnis zählen beide Ziele, auch hinter Timer und Meldung.
   Die Vorschau wertet die spätere Regel dabei noch nicht aus. `ProcessCommandStep` prüft den eigenen
   Vorteil des gesperrten Stands N zuerst nach d). Ein auszulassender Kopierbefehl schreibt bei
   Abweisung auf N den früheren Wert von O nicht zurück. Im Fall mit Version 2 der Quelle und
   Handänderung des Ziels in Version 3 bleiben Ziel und Version erhalten. Als übernommener Urheber zählt
   der Schreiber der Quelle. Bei einer Ersetzung entscheidet die unter der Sperre bestehende bisherige
   Beziehung. Ein beim Schreiben festgestellter Konflikt verwirft den Schritt.
2. **Spätere Schritte.** SPEC-124, SPEC-401 Nr. 4 k) (5), (7) und SPEC-462 Nr. 3 und 4 sind für
   R11 und R15 belegt. Die Rückkehr zur Vergabe hält `afterRejection`. Die spätere Sperre lässt die
   Vergabe mit `RETURN_LIMIT` und `omitted` ohne Fehlercode aus. Bei einer ausgelassenen Eingabe
   zählen die Weiche und die verwendeten Regelresultate. Eine spätere Fremdversion am selben Feld
   hebt die Sperre auf, eine Änderung der Notiz lässt sie bestehen. PostgreSQL liest beide
   Kennzeichen über eine neue Verbindung wieder. Bei R12 bleibt nach dem konkurrierenden Schreiben
   die belegende Transaktion erhalten, der erste Auftrag steht weiterhin auf `schreiben`, seine
   ursprüngliche Objektversion und sein Feldbeleg bleiben erhalten. Die Fortsetzung durch einen
   neuen Kern und die einmalige Wirkung nach dem Konflikt prüft die Durchstichstufe gemäß §3.
3. **Nachweis.** Z7 und die Unit-Prüfung von R14 bestätigen die bedingten Felder der Auswahl.
   `AuditProcessSupplement` schreibt `omitted` allein bei wahrem Kennzeichen. Die Map-Prüfung
   beschränkt den Inhalt auf die Auswahldaten. Bei k) (5) entfällt der Code in der Auswahl, für
   den gescheiterten Versuch zählt der Fehler weiterhin. Für die Vertragsstufe bleibt V-1.

Die eigenständige Wegsuche lässt die Regeln von slice-641 und slice-648 für offene Positionen
bestehen. Die Ausfälle aus slice-633, V4 aus slice-651 und die Validierung aus slice-696 bleiben
getrennt geprüft. [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) und
[ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) gelten im durch
[ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) erhaltenen Umfang.
§1 und „Benannt statt gebaut“ begrenzen die Zusagen auf den fälligen Prozessschritt.
`REQUEST_ASSIGNMENT` bleibt bei slice-616, Z1a und Activity-Eingaben bei slice-297 und slice-780,
die Ergänzungen aus [ADR-0212](../plan/adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md) bei slice-703. Der Neustart
belegt das Wiederlesen des bestätigten
Stands. Ein Absturz vor Auftragsbestätigung liegt außerhalb des Nachweises.

## Gegenproben und Sensoren

- Die roten XML-Belege A, C, D und Z3 zeigen unter anderem den ausgebliebenen Fortschritt bei
  Abweisung, die falsche Fehlerzählung, die aufgehobene Wegsperre, die fehlende Folgeinstanz und
  den Verlust eines Urhebers von N. Die PostgreSQL-Diagnose zeigt die verlorenen Kennzeichen und
  `entzug` statt `schreiben`. Die getrennten Proben an Ersetzung, Folgeentzug und Abweisung sowie
  an den Eingaben der Weiche und an beiden historischen Vorschauen treffen die jeweiligen Fälle.
- `make test` und `make contract-test` liefen mit Exit 0. Die gesicherten Einzelberichte enthalten
  je JDK 21 und 25 unter anderem 28 Fälle in `ProcessRejectionTest` und elf in
  `ProcessFallbackRouteTest`, alle grün. Die vier Ersetzungen der Validierungs- und Pseudonymfälle
  stimmen mit der Umzugsbilanz überein. Sie meldet 5352 zu 5405 Fällen und null Befunde.
- `make integration-test` lief mit Exit 0. Die XML-Berichte weisen acht Archiv-, 269 Persistenz-
  und zehn Keycloak-Fälle ohne Fehler und ohne ausgelassene Fälle aus. Beide DDL-Einheiten wurden
  mit gültigem Stempel übernommen. Die belegte Stufentrennung entspricht
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).
- `make gates` und `make stempel-check` endeten grün. Die Selbstprobe bestätigt die Stempel.
  Keine Integrations- oder Generatoreinheit fehlt. Für alle 58 Einheiten stimmen Kennung, Hash
  und PASS zwischen Archiv und Protokollen überein. Die 47 frisch bestandenen Einheiten stimmen
  mit der Liste der geänderten Stempel überein. Die Portprüfung und der Prozessnachweis auf beiden
  JDKs mit je 4056 Formen sind grün.
- Die erzeugte Matrix stimmt bytegenau mit der Lieferung überein. Die Fallliste trennt den
  historischen Kopierbeleg nach Nr. 4 a) (6), c) von der Vorschau hinter dem Warteziel nach k) (1),
  (7). Die drei Anwenderseiten erklären den regulären Abschluss, die Grenzen, die Auswertung im
  Audit und den Nachtrag von Hand. Das verbleibende Betriebsrisiko ist in §6 erfasst.

**Übergabe.** Die Prüfung verwendet die archivierten Laufbelege. Es gab keinen erneuten Build,
keine eigene E2E-Ausführung und keine Validierung. Die Pfade der Lieferung ändern weder Start noch
Verdrahtung der Komposition. Die E2E-Auslöser greifen an der Closure nach SPEC-542 Anm. 10 und
[ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md). Der frühere Vorlauf zählt dafür
nicht. Nach Korrektur von V-1 sind Nachschau und
Nachverifikation erforderlich. Berichtsablage, Abschlussläufe, Risikoausgänge, Lerneintrag,
Register und Wellenprüfung bleiben bei den vorgesehenen Rollen.
