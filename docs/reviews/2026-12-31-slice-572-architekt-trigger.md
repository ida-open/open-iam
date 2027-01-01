# Slice 572 · Ergänzung zum Urteil über [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)

**31.12.2026 · Architect · Schreibweg und Stand der Messung**

**Ich bestätige [ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) unverändert.** Der
  eigenständige Auslöser zum ungeschützten Schreiben ist
in der geprüften Vorfassung durch F-3 und F-5 auf der Seite der Bereitstellung eingetreten. Am
Korrekturstand ergibt sich aus keinem der fünf Befunde ein fortbestehender ungeschützter Schreibweg.
Der Auslöser zur Skalierung ist getrennt eingetreten. Das Urteil im Messbericht zu 572 gilt fort.

## Maßstab

Für das Auslösen genügt ein konkret erreichbarer schreibfähiger Weg ohne den für den betroffenen
Bestand geforderten Transaktionsschutz. Eine tatsächlich eingetretene unzulässige Datenänderung
oder einen entsprechenden Commit belegen die Gegenproben zu F-3 und F-5 nicht. Der Befund beruht
auf der Reihenfolge von Auswahl, Sperre und Änderung im geprüften Code.

[ADR-0137](../plan/adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 1–3 verlangt in der Laufzeit
  geteilten Schutz aller gebundenen Namen und danach die
Bestätigung der eigenen Bindung vor der Facharbeit. Nr. 6 verlangt beim Wechsel des Bestands den
Ausschluss für alle tatsächlich betroffenen Artefakte. Fehlt der Eigentümer in der Sperrmenge,
schützt die offene JDBC-Transaktion den Wechsel gegenüber seiner Bindung und dem Werkzeug nicht.
Diese Lücke trifft den Zweck der Entscheidung ebenso wie eine ungeschützte Fachtransaktion.
Der Betreiberlauf braucht hierfür keine Laufzeitbindung. Die gemeinsame Grundlage sind die
vollständige Zuordnung der Daten für die Mandantenlöschung und die sichere Stilllegung eines Moduls
nach [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), SPEC-256 Nr. 1 und SPEC-428 Nr.
  8.

## Befunde und Träger

- **F-3 · K4.** Unter READ COMMITTED konnte die spätere Lesung in
  `PostgresValueFormUpgrade.kt` einen inzwischen veröffentlichten Typ für Anlage und Befüllung
  der Wertformtabelle aufnehmen. Sein Eigentümer fehlte in der früher gebildeten Sperrmenge.
  Jetzt hält `ValueFormUpgradeRun.run` die exklusive Veröffentlichungssperre schon vor dem ersten
  Katalogzugriff, auch bei zunächst leerer Auswahl. `forTables` erwirbt danach den Ausschluss der
  Eigentümer bzw. den umfassenden Ausschluss bei fehlendem Nachweis. Die Gegenprobe beobachtet
  die Zulassung der zweiten Übernahme an der ersten Kataloglesung.
- **F-5 · K4.** Bei Text- und Urheberwechsel konnte die gemeinsame Installationssitzung aus
  einem anderen Schema die Eigentümer für eine Änderung in `public` bestimmen. Der Adapter konnte
  damit die falschen Namen ausschließen. `RegistryTextUpgrade.JdbcUpgradeSession.catalogTables`
  setzt nun den Suchpfad vor der Bestandslesung. `ModuleSchemaExclusion.forTables` vergleicht unter
  der Veröffentlichungssperre zusätzlich die tatsächlich aufgelösten Namen für Herkunft und
  Wiederanwendungskatalog mit den Relationen in `public`. Die Gegenproben prüfen den vorangestellten
  Suchpfad und temporäre Namenszwillinge. Die fehlerhafte Zuordnung zu einem anderen gültigen
  Eigentümer ist die aus der Vorfassung hergeleitete Folge.
- **F-1 und F-2 · K3.** Der zweite Modellstart gab die bestehende Bindung zu früh frei.
  Weitere Arbeit scheiterte am Schreibschutz. Der bereits ausgegebene Betreiberport meldete nach
  Verlust die falsche Fehlerkennung. Auch dort blieb die Facharbeit gesperrt. Jetzt serialisiert
  `BlfModelComposition` die Starts und das Schließen und prüft vor der Rücknahmegrenze.
  `Basiskomposition` bindet die Bereitschaft an `AdoptOperatorBindings.apply`. Der Empfänger
  weist vor dem Zugriff mit `NOT_INITIALIZED` ab. Der Wiederherstellungsschritt bleibt getrennt.
- **F-4 · K9.** Die Lücke lag im Test der Lesesicht. Die produktive Prüfung in
  `PostgresUnitOfWork` und im Policy-Budget blieb unverändert. Neu belegt sind die Abweisung
  des UPDATE im Budget und des Löschens über die Tresorfunktion sowie die gemeinsame Zeilensperre
  über einen unabhängigen Sperrversuch. Eine absichtlich entfernte Prüfung in der Mutationskopie
  löst keine Neubewertung für den regulären Adapter aus.

**Träger ist Slice 572 selbst.** K4 schließt die beiden Bereitstellungswege in den vorhandenen
Änderungstransaktionen. Damit fehlt die Bedingung für die Rückführung nach §4. K3 und K9 tragen
die übrigen Korrekturen. Für §6 entfällt an den geprüften K3-Einstiegen das Risiko einer umgangenen
Laufzeithülle. Den eingetretenen Auslöser für die Bereitstellung mit K4 und diesem Urteil in §7
und beim Trigger-Audit von wave-004-kern festhalten. Die Nachschau und Verifikation bleiben
eigenständige Prüfungen. Die Entscheidung verlangt weder eine Vertragsänderung noch einen
zusätzlichen Folge-Slice für die fünf Befunde. Der weitere Lebenszyklus bleibt bei Slice 522.

## Standabgleich zur Messung

Seit dem in `docs/plan/adr/belege/0137/README.md` ausgewiesenen Nachlauf sind in `src/main` und
`src/messung` ausschließlich die sechs oben genannten geänderten Produktdateien betroffen
(`PostgresValueFormUpgrade.kt`, `ModuleSchemaExclusion.kt`, `RegistryTextUpgrade.kt`,
`BlfModelComposition.kt`, `Basiskomposition.kt`, `AdoptOperatorBindings.kt`). Die Messquellen,
die Transaktionshülle, der Sitzungsnachweis und die Auswertung sind unverändert. Die Änderungen
aus 816 in der Build-Datei betreffen den Durchstich. Das gemeinsam genutzte
`durchstich-schema.sh` setzt seine neuen Docker-Optionen nur bei gesetztem
`OPENIAM_EMBEDDED_PROJECT`. Der reguläre Messaufruf setzt es nicht.

Die Startverdrahtung hat sich geändert. In A wird der Betreiberzugang konstruiert, die Messung
ruft seine Übergabe nicht auf. In B durchläuft jedes Replikat einmal erfolgreich `attach` ohne
konkurrierenden Start oder Schließen. Der neue Monitor umschließt den Start. Die erfolgreiche
Abfolge der Ausleihen, Registrierung und Freigabe bleibt gleich. `Replikat.kt` baut vor dem
Startsignal auf. `Laufmessung.kt` Zeilen 137–139, 165–166 und 211–222 zählt ab der frühesten
Anforderung **aller** erfassten Ausleihen bis zum letzten bestätigten Schreib-Commit. Teile des
Starts liegen also im Zeitfenster. Eine exakt gleiche Laufzeit lässt sich daraus nicht ableiten.

**Für die Messpflicht aus 572 genügt der bestehende Nachlauf.** Die Korrekturen ändern weder
die gemessene Facharbeit noch die Abfolge des Modulschutzes, den Umfang der Sitzungskontrolle oder
das Messverfahren. Die Quoten bleiben den dokumentierten Messständen zugeordnet. Die Diagnose
des Einflusses der Bestätigung bleibt bei Slice 819, die verpflichtende Release-Messung bei
Slice 513. Eine verfehlte Pflichtquote sperrt die Veröffentlichung.

## Prüfgrundlage

Eigenes Archiv des Korrekturstands `d0a537760`, Delta ab `5a7c121bb`, zu beiden die Pfadlisten
gegen den Hauptzweig-Vorgänger `24c68a5bf` aus der Rollenübergabe. Abgleich des Nachlaufs
`2cbbde5ff` gegen den dort dokumentierten Hauptzweig-Vorgänger `a49c6856b` und gegen den
Korrekturstand. Code-Review F-1 bis F-5, Aufrufstellen K3F, K4F und K9F, Ergebnisse der Gegenproben
F2, F3/F4/F5 am Adapter und F1/F5 im Durchstich sowie die Eingrenzung ihrer Aussagen durch den
Implementer. Abgleich mit Implementer und Planner zum Messfenster. Keine eigenen Testläufe.

Gesucht in der Spezifikation nach den einschlägigen Abschnittskennungen, `ModuleUse`, Modulbindung,
Modulverzeichnis, Austragen, Austragung, schreibfähig, Formtabelle, `OperatorBindingPort` und
`PERS-CT-30`. Maßgeblich sind SPEC-256 Nr. 1 und 9 f), SPEC-428 Nr. 2, 3 c), 5, 7 und 8,
SPEC-441 Nr. 2 i) und 9, SPEC-386 Nr. 6, SPEC-357 und SPEC-203 Nr. 2 sowie ARC-008, ARC-009
und ARC-103. Hinzu kommen [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung). Baseline v7.0.0 Modul 4 und
  Modul 8 zum
Trigger-Audit. Das Urteil ergänzt den Messbericht, die angenommene ADR bleibt bestehen.
