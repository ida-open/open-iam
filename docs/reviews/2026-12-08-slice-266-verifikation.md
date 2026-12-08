# Verifikation · slice-266 · 2026-12-08

**Rolle** Verifier · **Hauptstand** `e440496e90a47bdc5eeac8151b22e094b43a7f9e` · **Herkunft**
`8f337dd557a056e52820ade96d73371ceccf304f`

**Verdikt** DoD-Lieferpunkte und Entscheidungskonformität bestätigt. Die dokumentarischen Closure-Schritte stehen
unten.

Geprüft im unabhängigen, sauberen Leseklon gegen die DoD, SPEC-001, SPEC-079, SPEC-254/255, SPEC-364/450,
SPEC-382/443, [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) und
Code-Reviews R1 bis R4. In der Integration sind 32 von 36 geänderten Dateien bytegleich zum Herkunftsstand. In den
vier gemeinsamen Dateien `harness/README.md` , `Basiskomposition.kt` , `BasiskompositionTest.kt` und
`tools/repo/ports/signaturstand.txt` ergänzt die Betreiberbindung den Laufzeit-Zugang am Ziel. Die Prüfung der
skalaren Quellkorrelation verwendet weiterhin den vollständigen registrierten Identity-Snapshot und läuft vor der
Verwendung des Ziels. Die zusammengeführten Kompositionstests führen beide Zusagen. Das öffentliche Portinventar
enthält beide Änderungen. Die Nutzerdokumentation für die Portimplementierung steht in
`docs/developer/bauen-und-testen.md` , Abschnitt „Portable Objektwerte im Port-Vertrag“.

Die statische Prüfung erfolgte auf dem Hauptzweig-Vorgänger `af1375fa318f9392820c3b99acae3b632f879543` . Der erste
Lauf von `make gates` endete dort mit Exit 2, weil die Korrelationsprobe in `BasiskompositionTest.kt` noch
`ZielKonfiguration(emptyList())` übergab. Der einzige Diff zu `e440496e` setzt im selben Test
`requiresSecrets = false` für das bereits an den Provider gebundene Testziel. Der Prüfungspfad erreicht damit die
unveränderten Assertions für `CONNECTOR_CONFIGURATION_INVALID` und `correlation.sourceAttributeId` . Produktivcode
und alle drei Durchstich-Quellsätze sind bytegleich. Die unabhängige XML-Nachschau auf `e440496e` sieht in beiden
Referenz-Testtasks jeweils 13/13 grün, einschließlich der korrigierten Korrelationsprobe.

## Plan, Code und beobachtete Nachweise

| Zusage | Verifikation |
|---|---|
| Portabler Objektwert und seine Grenzen | `ObjectValue` nimmt DECIMAL, DATE, DATETIME, ENUM sowie Listen aus Text oder Ganzzahlen über die vollständigen registrierten `propertyDefinitions` auf. ENUM wird als snapshotgebundener Text behandelt, UUID als kanonischer Text. Die bestehenden Skalare, Schutzformen, `RecordValue` und der skalare Zielvertrag behalten ihre Grenzen. Das Port-Orakel prüft Lesen und Schreiben der neuen Werte, unveränderte Darstellung vorhandener Skalarwerte und dass `ObjectChanged.v2` keine Attributwerte veröffentlicht. |
| Snapshot, Digest, Replay und Verbrauch | Objektbefehle prüfen Wertfamilie und Aufnahmefähigkeit im Snapshot. Native Werte halten Datumsspanne, UTC-Mikrosekunde, aufgelöste Dezimalgröße, kumulatives Dezimalbudget und Listenreihenfolge. Der kanonische Digest trägt neue Wertfamilien und erhält vorhandene Skalar-/MAC-Byteformen. Replay erhält die ungeschützten Werte und reduzierte Kennungen geschützter Eingaben für die Autorisierungsfrage. `ValidationRequest` nutzt die gemeinsame Snapshotprüfung. Die portablen `ObjectStore.pageByValue`-Vertragsfälle behandeln Skalarwerte und weisen Listen als Suchwerte ab. Die Zieltests prüfen festes Mapping und inkompatibles gespeichertes Attribut. Der Runtime-Zielvertrag bleibt skalar. |
| Textlisten und Unicode | Die Korrektur aus R4 prüft einzelne Surrogate vor der JSON-/UTF-8-Ausgabe. Der echte Objektport unterscheidet einen Schemafehler bei Neuanlage von `COMMAND_ID_CONFLICT` beim Replay. Die Orakel beobachten leeren Ledger, Rücklesen eines gültigen Paares, Wiederholung, Listenreihenfolge und die Kollisionsform mit einem gespeicherten Fragezeichen vor einer erneuten Autorisierungsfrage. |
| Öffentliche Signatur und Kompatibilität | Der Signaturstand beschreibt geänderte Nutzertypen. Die aus dem kompilierten JAR gelesenen Java-Signaturen führen `List<? extends ObjectValue>` für `pageByValue` und `Map<String,ObjectValue>` für den Objektgetter. Die JVM-Deskriptoren der betroffenen Container bleiben `List` und `Map`. Kotlin-Overrides und typisierte Leser müssen den neuen Typ verwenden. Der Referenzvergleich ist gegen den vorigen Hauptstand ausgeführt. Lokale Release-Tags fehlen. Der Versionsentscheid nach SPEC-079 entsteht beim Nachweis eines betroffenen veröffentlichten Portstands. Java-Beleg `/tmp/open-iam-266-jvm-signaturen.txt`. |

## Sensoren und Gegenbelege

- `make gates` endete auf `e440496e` mit Exit 0. Die Gate-Datei `.harness/state/gates-passed.head` nennt denselben
  SHA. Die Testmatrix ist grün, SOLID meldet 0 Befunde, der Vertragssensor 556 PASS und 0 FAIL, die
  Stempel-Selbstprobe 254 erwartete Ausgänge. Der Testlauf übernahm 0/44 Stempel. 42 Testeinheiten und zwei
  Fixture-Stichproben liefen.

- Herkunft `8f337dd5` , fokussierte Objektfälle 32/32, Exit 0. Die kombinierte Mutation auf demselben Stand meldet
  genau drei vorgesehene Abweichungen bei vertauschter Listenfolge, ungeprüfter Neuanlage und einer Replay-Kollision
  von einzelnem Surrogat mit Fragezeichen, Exit 2. Roh-XML `/tmp/open-iam-266-r3-positiv.7WPAsW` und
  `/tmp/open-iam-266-r3-ohne-schutz-und-reihenfolge.3JFocS` .
- Frühere Gegenprobe auf `ec113dd3` meldet acht erwartete Objektabweichungen (Kanonform, native Familien,
  Datumsspanne, Einzel- und Summenbudget, Rundreise, geschützte Wiedergabe) und eine beim inkompatiblen bestehenden
  Zielabgleichswert. Roh-XML `/tmp/open-iam-266-rotbeleg.00vtuU` .
- Auf dem Hauptzweig-Vorgänger `af1375fa` endeten `make durchstich` , `make durchstich-keycloak` und
  `make durchstich-ganzer-weg` jeweils mit Exit 0. Das XML-Archiv enthält 160 PostgreSQL-Fälle, 13 Keycloak-Fälle
  und einen Ganzer-Weg-Fall, jeweils ohne Fehler und Skips. Die Nachweise sind auf den verifizierten Stand
  übertragbar, da der einzige Folgediff die Unit-Test-Fixture betrifft. Rohlog des ersten Gateversuchs
  `/tmp/open-iam-wave003-249-266-gates-af1375fa-fail.log` , Log des neuen Gate-Laufs
  `/tmp/open-iam-wave003-249-266-gates.log` , Durchsticharchiv `/tmp/open-iam-wave003-249-266-db.p3Ofcy` .

- Der BLF-Testkit-Negativtest erwartet für `PAGE_BY_VALUE_IGNORES_AFTER` die Fallmenge `PERS-CT-20` und `ISO-02` .
  Die frühere Ausführung auf `175f76bf` beobachtete diese genaue Fallmenge. Rohbeleg
  `/tmp/open-iam-266-fokusbeleg.TrU7sV` .

## Liefergrenzen und Ablage

Slice 257 trägt den produktiven PostgreSQL-Adapter für Registry-Abbildung, Live-/Historienwerte, native Suche,
Formen und Löschgrenzen. W004 trägt Regeln für native Objektwerte, berechnete Werte, die produktiven Validierungs-
und Attributabfragen und die Ereignisschema-Folge. W005 trägt Vorschläge, Freigaben und Provenienzpfade der
Zuordnung, W006 den REST-Transport. Zur Closure bleiben die Verankerung als Voraussetzung in slice-257, Lerneintrag,
Register und Risikoausgänge sowie die Ablage von Review und Verifikation im Repo. Die Paarungsprüfung gehört zur
Wellen-Closure.
