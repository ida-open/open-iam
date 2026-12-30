# Slice 787 · Korrekturen zur Nachschau

Basis auf `main` ist `5a043f04a`. Die Korrekturen folgen auf den zuerst geprüften Zweigstand `0e16e31f7` im
Arbeitsbaum `/Development/ida-open/open-iam-787`. Der gemeinsame R3/O6-Fall mit 303 bleibt wie vereinbart beim
später integrierenden Slice. Die Anpassung liegt in `/tmp/303-787-R3O6-rev.patch`.

## Änderungen

- **F-1** · `Basiskomposition` bindet `PseudonymEqualityForms.ruleForms` für den Prozess. Der Abruf der Liste läuft
  über `KeysWithinDeadline` mit der gemeinsamen Höchstfrist von 1000 ms, auch ohne Policy. Dem Provider wird allein
  die Mandantenkennung übergeben. Weder der Tresor noch die Transaktion wechseln den Faden. Eine ausbleibende Liste
  ergibt über `pseudonymOperation` den bestehenden Fehler für die Wiederholung. Auswahl, Schreibpfad und Tresorlauf
  von 740 behalten ihren Abruf. In O19 hält eine Sperre die Rückgabe der erfolgreichen Liste bis zum Abbruch oder
  zur Freigabe zurück. Der betroffene Schritt wartet ohne Versuch und ohne Wahl. Nach Freigabe wirkt er einmal.
- **F-2** · `OriginalStateRecording.prepare` ruft `OpenRoutes.uncertainOnBypass` erst für ein Feld eines eigenen
  `UPDATE_OBJECT` am Auslöser auf, wenn das Ziel und der Feldwert feststehen. Eine offene Objektkennung kann nur
  beim passenden oder selbst offenen Typ zu einem offenen Eintrag führen. O20 b setzt bei ausgefallenem `keys` ein
  gleichnamiges gewöhnliches Feld an einem anderen Typ mit fester oder auf O offener Kennung und legt ein solches
  Objekt an. Der Schritt wirkt jeweils und `originalState` des Auslösers bleibt gleich.
- **F-3** · Der Testaufbau sammelt die tatsächlich zurückgelieferten Suchformen im Speicher. O22 prüft die Ausgaben
  auf gespeicherte und ermittelte Formen. O6 verlangt für den positiven deterministischen Vergleich ausdrücklich
  eine `D1.mac-2.`-Form außerhalb der Versionshistorie. Die Fehlermeldung druckt die durchsuchten Ausgaben nicht.

## Gegenproben

Alle drei Proben liefen in `/tmp/787-revred` auf der Basis von `074e39b67` mit eigenem Cache über `make test` mit
lokalem Filter für `ProcessOriginalPseudonymTest`. Für den gefilterten Lauf zählt das JUnit-XML. Der äußere
Stempelabschluss meldet wegen der ausgelassenen Einheiten auch beim grünen Klassenlauf Exit 2. Kein Stempel aus der
Kopie wurde übernommen.

- `/tmp/787-revred.xml` hat genau drei rote Fälle. Der unmittelbare Abruf über `forms` beendet den Selbstvergleich
  trotz der erwarteten Verschiebung. Mit der alten Prozessauswertung hängt die fremde Schreibung. Die Ausgabe
  allein der neu ermittelten `D1.mac-2.`-Form in den Beobachtungen trifft O6.
- `/tmp/787-revbase.xml` zeigt die zusätzliche Gegenprobe. Die Ausgabe der Form bleibt beim alten Orakel
  unentdeckt. Allein der Vergleich von `originalState` bei offener Objektkennung wird rot, weil ein fremder Typ
  einen offenen Eintrag für `secret` hinterlässt.
- `/tmp/787-revfix.xml` enthält alle zehn grünen Klassenfälle mit der Typprüfung und vollständigem Orakel ohne
  absichtliche Ausgabe.

## Klassen für §7

Frist des Schlüsselabrufs fehlt im Vergleich · Vergleich außerhalb des betroffenen Objekts · Zusage weiter als
Testorakel

## Stand und Laufbelege

Die Korrekturen von F-1 bis F-3 stehen in `074e39b67`, die nach der Zusatzprobe engere Typprüfung und ihre
Gegenprobe in `a5b19b607`. Gegen diesen Stand ändern sich noch der Planumbruch, die Matrix, die JVM-Sollformen und
Stempel. Die erste Embedded-Prüfung wurde nach der zusätzlichen Typkorrektur kontrolliert abgebrochen, damit der
Lauf auf dem korrigierten Stand stattfinden kann. Der Runner hat im Abbruchpfad die eigenen Compose-Projekte
abgebaut.

Der erste Prüflauf `/tmp/787-review1.log` meldete außer den erwarteten JVM-Formänderungen eine überlange Planzeile.
`/tmp/787-reviewproof.log` belegt nach dem Umbruch 4640 geprüfte Dateien ohne Doku-Befund und je JDK die noch
nachzuziehenden Formen. JDK 21 und 25 lieferten dieselben sieben Änderungen an den JVM-Sollformen. In
`OriginalStateRecording.prepare` kommen drei direkte Zugriffe auf `equality`, `locked` und `paths` und zwei
zusätzliche Zugriffe auf `values` hinzu. Die drei geänderten Methodenkörper sind `prepare`, der Konstruktor der
`Basiskomposition` und `names`. Im Körper von `names` bleiben der Vergleich der Kennung und des Typs erhalten. Für
`typeId` steht ein `ldc` im Befehlsstrom. Die beiden JDK-spezifischen Einträge bleiben unverändert.

Der vollständige Prüflauf `/tmp/787-reviewgate.log` belegt am korrigierten Stand
`make -k test contract-test integration-test spec-abdeckung port-signaturen-check gates` mit Exit 0. Die zehn
Klassenfälle sind unter JDK 21 und 25 grün. Die Vertragstests melden 626 PASS. Archiv-, Persistenz- und
Keycloak-Integration liefen mit PASS. Beide JDKs bestätigen je 3954 Quell- und JVM-Formen ohne Befund. Die
Abdeckungsmatrix meldet 4717 Fälle mit Kennung, 579 Festlegungen ohne Nachweis und keinen Befund. Keines der 23
Module unterschreitet die Untergrenze. Die Dokuprüfung umfasst 4640 Dateien ohne Befund. Die Stempel stammen allein
aus den Läufen der jeweiligen Einheiten.

Die Belege, Sollformen und der Zeilenumbruch sind in `34920cfa6` festgeschrieben. Am Produktions- oder Testcode
ändert sich gegenüber dem Embedded-Stand `a5b19b607` dabei nichts. Die Wiederholung
`make port-signaturen-check gates` an `34920cfa6` endete mit Exit 0 (`/tmp/787-reviewhead.log`), der Arbeitsbaum
ist sauber.

`make e2e-embedded` lief in der sauberen Kopie `/tmp/787-probe` auf `a5b19b607` mit eigener Gradle-Ablage,
gebuchtem Speicher und isolierten Projekten. Der Lauf endete mit Exit 0 und 419 Fällen, Liste
`e3f7461899bb72f6901d320683caf7a776b68bedb49b6c527d0a98dee83c0b9f`. Die Belege stehen in `/tmp/787e2ereview2.log`
und `/tmp/e787review2/e787full.log`. Beide Arbeitsbäume sind sauber. Der gemeinsame Stand mit 303, 740 und 788 ist
noch separat zu prüfen.
