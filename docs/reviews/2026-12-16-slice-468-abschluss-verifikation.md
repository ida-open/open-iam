# Verifikation zu Slice 468 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-468`, veröffentlichte Anspruchsbasis `fc11a4a09f48af11d63a13ac3aa5ed2bf452c0ef`,
technischer Prüfstand `7a94687d6943e8e7ec9baca0efbb83e8b4816de0`.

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

- Slice 468 §1–3 und §5–7, Welle 011 §3 und §5 sowie die Grenzen von Slice 353, Slice 465, Slice 466 und Slice 467.
  `SPEC-256` Nr. 2 c), `SPEC-429` Nr. 5 d) und e) und Nr. 9, `SPEC-537` bis `SPEC-539` und `SPEC-542` Anm. 10.
- Ereignisse und Prozesse, Audit, Persistenzschema und prüfbare Artefakte.
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- Referenzkomposition, Stempel, Abdeckung, Kennungen und E2E-Träger.
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [Betreiberanleitung der Auditprüfung](../referenzanwendung/audit-pruefung.md), `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Audit-CLI.** Die Pflichtwerte für JDBC-URL, Installation und Schlüsselpfad fehlen oder enthalten
  jeweils nur Leerraum. Die Intervallfälle verwenden ein ungültiges Format und `PT25H`. Ein
  Verbindungsbezug würde in jedem dieser Fälle einen Testfehler auslösen. Ohne Intervallangabe und
  mit `PT12H` erreicht jeweils genau eine Anfrage mit der gebundenen JDBC-URL die kontrollierte
  `SQLException`. Alle Varianten liefern Status 2 und genau ein geparstes JSON-Objekt mit
  `result=NOT_EXECUTED` und `scope=run`.
- **Brokerbau.** Der öffentliche Konstruktor der Basiskomposition fordert die Prüfung sofort an.
  Der Test kreuzt Calculation allein und mit Prozessrolle mit `REQUIRED` und `DEVIATION`. Er
  vergleicht Abonnementanzahl und Zuordnung der Namen zu Ereignismengen. Die Prozessrolle führt
  zusätzlich `RoleAssignmentChanged.v1`. Die Anfrage führt die gewählte Dauerhaftigkeit als Wert.
  `verifyCalculationBroker()` liefert `VERIFIED`, der Publisher hat weiterhin exakt die eine
  bereits beobachtete Anfrage. Bei der Prüfung bleibt der Verbindungs-Leihzähler null.
- **Herkunftsprojektion.** Fehlende und nur aus Leerraum bestehende Pfadangabe erzeugen bytegleich
  das Legacy-Dateipaar. Der explizite Pfad verweist auf eine geschriebene neutrale Modelldatei.
  Der Test liest Quellen und Ziele als YAML, vergleicht die jeweiligen Historientabellen,
  `[tenant_id, id, version]` auf beiden Seiten, die drei erwarteten Quellspalten sowie im Ziel
  dieselbe Spaltenabbildung mit der zusätzlichen `provenance`-Spalte. Deren Deklaration ist
  `{type: json}` ohne Pflichtangabe.
- **Unit-Läufe, Sensoren und Kennung.** Beide JDKs führen die fünf neuen Fälle regulär aus.
  `SPEC-429` Nr. 5 d) und e) sowie Nr. 9 werden am beobachteten Rahmen von Anfrage und
  gespeichertem Ergebnis geprüft. Audit- und Schema-Orakel tragen ihren Umfang im Falltext.
  Sensorindex und Beschreibung nennen die neuen Unit-Bindungen und ihre Grenzen.
- **Messung.** 924/1.212 gedeckte Zeilen, 447/749 Zweige, 75 % Untergrenze und 46 Zeilen Zielrest
  bis 80 %. Spezifikationswert, Historie und Gate-Konfiguration stimmen überein.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **E2E.** Der Diff unter `referenzanwendung/` erfüllt den Auslöser. Die Closure fährt die
  zwei Targets nacheinander nach dem Hauptstandsabgleich und belegt Exit, Commit und die
  Einzelberichte von `AuditVerifierDurchstichTest`, `ProzessBrokerDurchstichTest`,
  `RegistryTextUpgradeDurchstichTest` und `ObjectVersionProvenancePostgresTest`.
- **Berichte und Closure.** Reviewer und Verifier prüfen getrennt. §7 verankert die beiden
  Berichte, Lerneintrag, Registersichtung und belegte Risikoausgänge. Die drei Paarungen prüft
  die Wellen-Closure.

## Öffentliche Einstiege und Liefergrenzen

Beide öffentlichen `main`-Signaturen und die vorhandenen Profile bleiben gleich. Die Audit-CLI
bindet weiterhin `System.getenv`, `DriverManager.getConnection`, Standardausgabe und
`exitProcess`. Die intern gebundene Funktion prüft die Pflichtwerte und das Intervall in derselben
Reihenfolge und setzt die bisherige Fehlergrenze für Status und Laufmeldung um. Das Herkunftsprofil
liest mit der bisherigen Umgebungsvariable die angegebene Datei oder die Legacy-Ressource zuerst.
Danach bestimmt es den Zielpfad und ruft die Projektion auf. Die neuen Parameter sind Kotlin-intern.
Publisher und Observer aus dem Testquellsatz bleiben Testdoubles.

Die Audit-Suite beobachtet den Start bis zum ersten Verbindungsbezug, die Broker-Suite die
Anfrage an den Publisher und die Schema-Suite zwei neutrale Dateien. Der Prozessstart mit echten
Statuswerten und Kettenprüfung, native Zustellung und Konfiguration sowie physischer Katalog,
DDL und Installation liegen bei den bestehenden nativen Trägern.

## Messung und Laufbelege

- Der veröffentlichte Ausgang `d78025267` hält 899/1.209 gedeckte Zeilen, technisch auf
  `3cd881b1e` vermessen. Zwischen Messbasis und Veröffentlichung liegen Closure-Dokumente.
  Bis zum veröffentlichten Anspruch änderten sich ausschließlich Planungsdokumente.
- Der isolierte Vorablauf auf `3cd881b1e` mit dem festgehaltenen Quelldiff endete um
  13:25:28 MEZ mit Exit 0. Die offizielle reguläre Messung auf
  `f28751a9e84b5178a6fae9ddcb95953420f06da2` endete um 13:33:46 MEZ mit Exit 0.
  Die archivierten JUnit-Suiten belegen je JDK alle fünf neuen Fälle ohne Fehler,
  Fehlschläge oder Auslassungen. `7a94687d6` übernimmt Matrix und echte Stempel bei
  bytegleichen Quellen. Die JDK-21-Messdatei führt die Eingabekennung ihres PASS-Stempels.
- Die offizielle Messung ergibt 924/1.212 Zeilen (76,2 %) und 447/749 Zweige (59,6 %).
  Zähler und Nenner steigen um 25 beziehungsweise drei Zeilen. Das 80-%-Ziel erfordert
  970 gedeckte Zeilen. Der Abstand sinkt von 69 auf 46 Zeilen. Die an der Sperrklinke
  berechneten 75 % erhöhen die bisherige Untergrenze von 70 %.
- Die Matrix nennt 2.348 Fälle mit Kennung, 504 Festlegungen ohne Nachweis und null Befunde.
  `SPEC-429` steigt von 20 auf 21 Unit-Fälle.
- Das Vollgate lief am 16. Dezember von 13:34:06 bis 13:38:36 MEZ auf dem sauberen Stand
  `7a94687d6` und endete mit Exit 0. Das Doku-Gate prüfte 2.786 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `dcd99c4ff07c7e73e45a2036e1e172d749c4fecd407a94c78a85b8850abcd7a9`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlenden oder ungültigen
  Integrations- beziehungsweise Generatoreinheiten. Die drei Integrationsstempel und die zwei
  DDL-Stempel sind gegenüber der veröffentlichten Anspruchsbasis bytegleich.

## Empfindlichkeit der Orakel

Die Prüfkopie basiert auf `7a94687d6`. Die drei getrennten Varianten ändern allein synthetische
Eingaben oder Testbeobachtungen. Der Lauf `make test` endete um 13:38:22 MEZ mit dem erwarteten Exit 2.
Die archivierten XML-Suiten belegen je JDK drei gezielte `org.opentest4j.AssertionFailedError`
und fünf weiterhin bestandene neue reguläre Fälle. Beide JDKs melden in diesen Suiten null
Laufzeitfehler und null Auslassungen.

- **Audit-JSON.** Die Probe ersetzt `NOT_EXECUTED` im beobachteten Testtext durch `OK`.
  Der Vergleich des geparsten Objekts meldet bei erhaltenem `scope=run` genau die abweichende
  Ergebniskennung. Das Orakel steht in Zeile 79 von `AuditCliStartTest` der Prüfkopie.
- **Brokerereignismenge.** Die Probe lässt `RelationChanged.v2` allein in der Erwartung aus.
  Die Anfrage enthält diesen Typ neben `ObjectChanged.v2` weiterhin. Der Mengenvergleich in
  Zeile 141 von `KompositionsStartTest` der Prüfkopie meldet genau diesen Unterschied.
- **Schemaauswahl.** Ein leerer Probe-Pfad erzeugt die Legacy-Historien für `account`,
  `identity` und `role`. Der Vergleich in Zeile 113 von `ReferenzschemaOfflineProfileTest`
  erwartet die Modellhistorie `obj_blf_messperson_history`.

## Verdikt

**Verdikt.** Die technische DoD, der Plan-vs-Code-Abgleich und die belegten Unit-Prüfungen sind bestätigt.
Der unabhängige Code-Review prüfte denselben technischen Stand. Die Closure verankert die beiden
Berichte, den Lerneintrag, die Risikoausgänge, das Vollgate auf dem Liefercommit und beide E2E-Belege.
Die E2E-Zuordnung folgt [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
