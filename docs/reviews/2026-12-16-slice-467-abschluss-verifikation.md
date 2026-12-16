# Verifikation zu Slice 467 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-467`, veröffentlichte Anspruchsbasis `b79f0ce777044a3e78a71344cd1b538377fd7824`,
technischer Prüfstand `3cd881b1e7c09c912d8063cd5c96e2af74dcb169`.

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

- Slice 467 §1–3 und §5–7, Welle 011 §3 und §5 sowie die Liefergrenzen aus Slice 353, Slice 465 und Slice 466.
  `SPEC-256` Nr. 2 b), `SPEC-458` Nr. 1, `SPEC-482` Nr. 7 und `SPEC-537` bis `SPEC-542`.
- Audit, Persistenzschema und prüfbare Artefakte.
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- Referenzkomposition, Stempel, Abdeckung, Kennungen und E2E-Träger.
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

- **Öffentlicher Audit-Aufruf.** Der öffentliche Konstruktor bindet den normalen Lesepfad.
  Vor der Initialisierung beobachtet der Test `NOT_INITIALIZED`. Die Verbindungsprobe hätte einen
  Bezug mit einem Testfehler beendet. Die Liste der Schlüsselabfragen bleibt leer.
- **Öffentlicher Prüfpunkt.** Der TSV-Dateileser liefert den P-256-Schlüssel als `PublicKey` in
  X.509/SPKI-Form mit dem erwarteten Mandanten, der Kennung, dem Algorithmus und beiden
  Gültigkeitsgrenzen. Der Prüfvektor und die Java-Signaturprüfung bestätigen seine Verwendbarkeit.
  Der für die Installation geladene Bestand bleibt leer. Schlüsselwahl nach Zeit, Widerruf und
  Prüfung einer vollständigen Kette bleiben bei ihren bestehenden Trägern.
- **Manifest.** Der Test verwendet den regulären Dateiplan. Er beobachtet Öffnen, Prüfen, Digest-Lesen
  und Schließen zunächst der Quelle und dann des Ziels. Das gelesene Manifest enthält die gewählte
  Revision, beide injizierten Katalogdigests sowie die separat berechneten Quell-, Ziel-, DDL- und
  Berichtsdigests.
- **Installationssitzung.** Eine Sitzung liest Auto-Commit, schaltet es aus und fordert mit der
  beobachteten Tabellenliste exklusiven Zugang an. Darin folgen Prüfung und Digest des Ausgangs,
  der unveränderte DDL-Text und Prüfung und Digest des Ziels. Der Commit-Aufruf folgt dem Block,
  dann schließt die Sitzung. Die Aufzeichnung belegt die Übergaben an der internen Naht.
- **Unit-Läufe, Kennungen und Messung.** Beide JDKs führen die vier neuen Fälle regulär aus.
  `SPEC-482` Nr. 7, `SPEC-458` Nr. 1 und `SPEC-256` Nr. 2 b) halten die schmalen Aussagen zu
  Initialisierungsgrenze, öffentlichem Schlüssel und Manifest. Der Sitzungsfall beschreibt seine
  Übergaben im KDoc. Beide Sensorstellen nennen die neue Bindung. 899/1.209 Zeilen, 69 Zeilen
  Zielrest, 70 % Untergrenze.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **E2E.** Der Diff unter `referenzanwendung/` erfüllt den Auslöser. Die Closure fährt die
  zwei Targets nacheinander nach dem Hauptstandsabgleich und belegt Exit und Commit in §7.
  Die beiden konkreten JDBC-Träger sind `RegistryTextUpgradeDurchstichTest` und
  `ObjectVersionProvenancePostgresTest`.
- **Getrennte Berichte, Lerneintrag und Register.** Reviewer und Verifier prüfen getrennt.
  §7 verankert beide Berichte, Lerneintrag, Registersichtung und belegte Risikoausgänge.
  Die drei Paarungen prüft die Wellen-Closure.

## Abgleich der JDBC-Strecke und Liefergrenzen

Die öffentlichen Einstiegssignaturen der Registry und des Herkunftspfads bleiben gleich. Beide rufen
weiter `prepareBound` und `installBound` mit JDBC-Lieferanten auf. Die neuen Schnittstellen und
Entry-Methoden sind Kotlin-intern, der JDBC-Adapter privat. In der JDBC-Strecke wird pro Katalog weiterhin
dasselbe `plan.checkCatalog` vor demselben Digest auf der gebundenen Verbindung aufgerufen.

Die Prüfung der Manifestfelder und die Auto-Commit-Voraussetzung haben denselben Ort. Die sortierte
Menge aus Katalog- und Plantabellen wird mit derselben Qualifizierung an die Sperre gebunden.
Dasselbe Statement hält `SET LOCAL`, den Sperraufruf und die DDL. Die Kataloglesungen laufen
über dieselbe Verbindung innerhalb des Blocks. Das Statement schließt vor Commit. Der
`Exception`-Pfad versucht weiter Rollback und erhält dessen etwaigen Fehler als unterdrückte
Ausnahme zum ursprünglichen Fehler. Das äußere `use` schließt die JDBC-Verbindung.
Die Unit-Orakel beobachten die Übergaben an der Naht. Physische Kataloge, Sperren, DDL, Commit,
Rollback und der Erhalt vorhandener Werte sind Gegenstand der JDBC-Durchstiche.

## Messung und Laufbelege

- Der reguläre Lauf auf `2a7fe95accefe79102960da238fd522c5c7b4307` endete um 13:01:12 MEZ mit Exit 0.
  Die sechs archivierten JUnit-Suiten belegen je JDK alle vier neuen Fälle ohne Fehler,
  Fehlschläge oder Auslassungen. `3cd881b1e` übernimmt Matrix und echte Stempel bei bytegleichen
  Quellen. Die JDK-21-Messdatei führt die Eingabekennung ihres PASS-Stempels.
- Die veröffentlichte Vergleichsbasis `2df74c336` hält 857/1.187 gedeckte Zeilen.
  Bis zum veröffentlichten Anspruch änderten sich ausschließlich Planungsdokumente.
  `make coverage-check` misst 899/1.209 Zeilen (74,3 %) und 416/749 Zweige (55,5 %).
  Zähler und Nenner steigen um 42 beziehungsweise 22 Zeilen. Das 80-%-Ziel erfordert 968
  gedeckte Zeilen. Der Abstand sinkt von 93 auf 69 Zeilen. `SPEC-539` und Gate-Konfiguration
  führen die nach der Sperrklinke gültigen 70 %. Etappen- und Wellenziel bleiben getrennt.
- Die Matrix nennt 2.347 Fälle mit Kennung, 504 Festlegungen ohne Nachweis und null Befunde.
  In den Zeilen zu `SPEC-256`, `SPEC-458` und `SPEC-482` steigt die Zahl der Unit-Fälle um je eins.
- Das Vollgate lief am 16. Dezember von 13:01:42 bis 13:06:11 MEZ auf dem sauberen Stand
  `3cd881b1e` und endete mit Exit 0. Das Doku-Gate prüfte 2.781 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `4a904220e99d47a03e32564abf62d3cc45c450e93e0653be26c513d3c20a5447`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlenden oder ungültigen
  Integrations- beziehungsweise Generatoreinheiten. Die drei Integrationsstempel und die zwei
  DDL-Stempel sind gegenüber der veröffentlichten Anspruchsbasis bytegleich.

## Empfindlichkeit der Orakel

Die Prüfkopie basiert auf `3cd881b1e`. Die drei getrennten Varianten ändern allein synthetische
Eingaben oder gelesene Testwerte. Der Lauf `make test` endete um 13:06:26 MEZ mit dem erwarteten Exit 2.
Die archivierten XML-Suiten belegen je JDK drei gezielte `org.opentest4j.AssertionFailedError`
und vier weiterhin bestandene neue reguläre Fälle. Beide JDKs melden in diesen Suiten null
Laufzeitfehler und null Auslassungen.

- **Manifest.** Der Zielkatalog der Probe liefert einen anderen synthetischen Digest. Das gelesene
  `target.catalog` führt diesen Wert und der Manifestvergleich meldet die Abweichung,
  Zeile 139 in `RegistryTextUpgradeTest` der Prüfkopie.
- **DDL-Beobachtung.** Ein zusätzlicher Zeilenumbruch ausschließlich im gelesenen Testwert macht
  den Vergleich des DDL-Texts rot, Zeile 164 derselben Datei. Der Produktablauf übergibt die
  ursprüngliche DDL unverändert.
- **Initialisierungsgrenze.** Die Probe meldet den initialisierten Zustand. Der reguläre
  Verbindungsbezug erreicht dadurch den kontrollierten Testabbruch in Zeile 167 von
  `AuditVerificationCompositionTest`. Das erwartete Vorprüfungsorakel für `BlfException`
  sieht den `AssertionError` des beobachteten Verbindungsaufrufs.

## Verdikt

**Verdikt.** Die technische DoD, der Plan-vs-Code-Abgleich und die belegten Unit-Prüfungen sind bestätigt.
Der unabhängige Code-Review prüfte denselben technischen Stand. Die Closure verankert die beiden
Berichte, den Lerneintrag, die Risikoausgänge, das Vollgate auf dem Liefercommit und beide E2E-Belege.
Die E2E-Zuordnung folgt [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
