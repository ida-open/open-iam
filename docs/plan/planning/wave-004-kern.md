# Welle wave-004-kern: Regeln, Neuberechnung und Prozesskern

**Lifecycle:** Diese Datei entsteht bei der **Eröffnung** der Welle und liegt
flach unter `docs/plan/planning/`; bei Closure wandert sie per `git mv` nach
`done/` (neben ihre `wave-<Kennung>-results.md`). Der Zustand ist die
Verzeichnis-Position — kein Status-Feld. **Geplante Wellen bekommen noch keine
Datei:** Sie stehen in der Roadmap unter *Nächste Wellen* und nirgends sonst —
zwei Positionen, nicht drei.

**Zielmeilenstein:** Beitrag zu M4 Funktionsumfang.

**Verantwortlich:** Codex. **Datum:** 2026-12-09.

---

## 1. Welle-Ziel

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht.

Der Kern verarbeitet deklarierte Regeln und Prozesse mit demselben fachlichen Ergebnis nach einem
Wiederanlauf. Eine Objektänderung entlang einer deklarierten Relation führt über den gespeicherten
berechneten Wert zur Zuweisung oder zum Entzug einer Rolle. Die ausgelieferte Policy, die produktiven
Prozessports und die Audit-Prüfung gehören zum Kern.

## 2. Trigger (Welle startet)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Regeln — ein Trigger ist **beobachtbar** dann, wenn ein *anderer*
Mensch ohne Rückfrage sagen kann, ob er eingetreten ist; ein Datum darf erwähnt
werden, aber nie Trigger sein. Und der **Start**-Trigger ist **kein Ergebnis
dieser Welle**: Steht er in der Slice-Liste unten, ist er falsch platziert.

- [Wave 003](done/wave-003-persistenz-results.md) liegt in `done/`.
- Die Spezifikation auf `main` führt Ausdrücke, Regeln, Prozessdefinitionen und Paketdateien
  ([SPEC-460](../../../spec/specification.md#spec-460--ausdrücke-form-werte-und-typen) bis SPEC-463).
- [ADR-0061](../adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) steht auf `Accepted`.
  Die Spezifikation führt die Entscheidung zum Rückschreiben abgelöster Regelstände.

## 3. Closure-Trigger (Welle schließt)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wann Arbeit eine Welle braucht — der Trigger muss das *Mehr* gegenüber den
einzelnen Slice-DoDs benennen; kann er das nicht, liegt keine Welle vor.

- Alle zugeordneten Slices liegen in `done/` und der gemeinsame Stand ist auf `main` integriert.
- `make gates` und `make keycloak-e2e-embedded` bestehen auf diesem Stand. Eine Objektänderung über einen
  Relationspfad löst Neuberechnung und Rollenzuweisung aus. Nach einer weiteren Änderung entfällt die
  Rolle. PostgreSQL belegt Wert, Aufträge und korrelierte Audit-Ergebnisse. Keycloak belegt die Rolle und
  ihren Entzug. [slice-768](done/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md)
  liefert den Fall am Kern und das Fixture E2E-042 mit beiden Outbox-Ausgangszuständen
  und den Orakeln zu Nachholen, Recht und verspätetem Prozessereignis.
  [slice-290](done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md) belegt SEC-05
  (a)–(f) am produktiven Einstieg der Basiskomposition. Die verteilten Läufe folgen in
  [slice-512](open/slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md) und sind mit dem vollständigen
  LH-Paritäts- und Matrixbeleg Abnahmebedingung von M4.
- Die aktivierten Regelstände, die Wiederholung der Aufträge und der Lauf ohne auswertbares Ereignis sind
  an den Pflichtfällen der Slice-Pläne belegt.
- Die Closure-Notiz verankert Prüfstand, Ausgang der Trigger-Prüfung und Carveout-Audit.
- Die Wellen-Closure wägt T3 nach [ADR-0101](../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab.
  [slice-645](done/slice-645-regel-szenarien-zu-ausdruecken-und-paketen.md) §7 belegt 1452 Sekunden,
  [slice-644](done/slice-644-szenarien-zu-nicht-verwendeten-staenden-frueherer-schritte.md) §7 belegt 1459 Sekunden und
  [slice-737](done/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md) §7 belegt 1485 Sekunden.
  [slice-646](done/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md) §7 belegt 1510 Sekunden.
  [slice-777](done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md) §7 belegt 1546 Sekunden.
  [slice-739](done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) §7
  belegt 1730 Sekunden.
  [slice-446](done/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md) §7
  belegt 1704 Sekunden.
  [slice-563](done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) §7
  belegt 1735 Sekunden.
  [slice-168](done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md) §7
  belegt 1651 Sekunden.
  [slice-745](done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md) §7
  belegt 1661 Sekunden.
  [slice-788](done/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md) §7
  belegt 1717 Sekunden.
  [slice-787](done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md) §7
  belegt 1876 Sekunden.
  [slice-795](done/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md) §7
  belegt 1997 Sekunden.
  [slice-636](done/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) §7
  belegt 2031 Sekunden.
  [slice-789](done/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md) §7
  belegt 2059 Sekunden.
  [slice-312](done/slice-312-produktive-prozessausdruecke-anbinden.md) §7
  belegt 2029 Sekunden.
  [slice-648](done/slice-648-entzug-im-zweifel.md) §7
  belegt 1977 Sekunden.
  [slice-316](done/slice-316-explizite-archivabschaltung-anbinden.md) §7
  belegt 2059 Sekunden.
  [slice-304](done/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) §7
  belegt 2811 Sekunden.
  [slice-562](done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md) §7
  belegt 2163 Sekunden.
  [slice-699](done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md) §7
  belegt 2158 Sekunden.
  [slice-572](done/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) §7
  belegt 2895 Sekunden.
  [slice-799](done/slice-799-mandanten-vor-modell-regelstaenden-und-abbildungen-pruefen.md) §7
  belegt 2532 Sekunden.
  [slice-567](done/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) §7
  belegt 2167 Sekunden.
  [slice-798](done/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md) §7
  belegt 1266 Sekunden.
  [slice-820](done/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md) §7
  belegt 1165 Sekunden.
  [slice-776](done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md) §7
  belegt 1403 Sekunden. Alle Messungen außer der von slice-820 liegen über der
  Schwelle von 1200 Sekunden.
- Das Trigger-Audit zu [ADR-0137](../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md)
  berücksichtigt den [Messbericht](../adr/belege/0137/messbericht-slice-572.md) von slice-572.
  Profil A verfehlt die Quote im ersten Nachlauf. Der Architect bestätigt die Entscheidung
  unverändert. Die Ursachenklärung trägt
  [slice-819](open/slice-819-skalierung-der-neuberechnung-mit-bestaetigter-modulbindung-eingrenzen.md).
  F-3 und F-5 im [Code-Review](../../reviews/2026-12-31-slice-572-code.md) lösten die erneute
  Prüfung auch auf der Bereitstellungsseite aus. Das
  [ergänzende Urteil](../../reviews/2026-12-31-slice-572-architekt-trigger.md) bestätigt die Entscheidung auch
  dafür unverändert. Die Korrektur und die Gegenproben trägt
  [slice-572](done/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) K4 und §7.
  V-3 der [Verifikation](../../reviews/2026-12-31-slice-572-verifikation.md) betrifft zusätzlich die
  Identität des Bestands bei Leerheitsnachweis und Veröffentlichung. Der
  [Architect](../../reviews/2026-12-31-slice-572-architekt-trigger-v3.md) bewertet den Schutz und
  die Vollständigkeit der Layoutquelle erneut. Auch die direkte Verzeichnislesung bei der Übernahme
  löst die Prüfung von [ADR-0144](../adr/0144-konstruktive-modulbindung-und-vollstaendige-evidenz.md)
  aus. Beide Entscheidungen bleiben bestehen.
  [ADR-0147](../adr/0147-vollstaendiger-konstruktiver-modulnachweis.md) verlangt die erneute
  Zuordnung der Quellen und Gegenproben zu den fünf betroffenen Aussagen.
  F-6 und V-4 betreffen auch die Systemkataloge und verdeckte Tabellen. Die
  [Nachschau](../../reviews/2026-12-31-slice-572-code-nachschau-verifikation.md) bestätigt die Korrekturen.
  Die PostgreSQL-Kontrolle trägt die Übernahme des erneuten Nachlaufs auf den korrigierten Stand.
  Der [zweite Nachlauf](../adr/belege/0137/messbericht-slice-572-nachlauf-2.md) erreicht in A 1,72620230.
  Der Auslöser der ersten Nachreihe bleibt eingetreten.
  Laut [Schlussurteil](../../reviews/2026-12-31-slice-572-architekt-nachlauf.md) ist die Messpflicht erfüllt.
  Die korrigierte Reihe löst keine weitere Neubewertung aus.
  Die [Nachverifikation](../../reviews/2026-12-31-slice-572-nachverifikation.md) bestätigt die Zuordnung
  zu allen fünf Aussagen einschließlich der Gegenproben.
- Der Lese-Schritt prüft den dritten Beleg zur
  [Modulbindung](observations/BEO-ALL/aufwand-der-modulschreibbindung-ungemessen/evidence/slice-572.md) und zum
  [Make-Exit](observations/BEO-ALL/exit-des-skripts-hinter-dem-exit-von-make/evidence/slice-572.md).
  Der Lese-Schritt erfasst auch die alte Erwartung an die Übernahme der Formtabelle
  [im Test](observations/BEO-ALL/durchstich-fall-ausserhalb-des-schnitts-lehrt-alten-zustand/evidence/slice-572.md).
- Der Lese-Schritt berücksichtigt die
  [Gegenprobe zu V6](observations/BEO-ALL/fall-rot-an-anderer-stelle/evidence/slice-799.md).
- Das Trigger-Audit zu [ADR-0164](../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)
  prüft, ob nach `REVOKED_IN_DOUBT` eine Zuweisung von Hand wieder angelegt wurde. In diesem Fall ist zu prüfen,
  ob der Prozess zu oft ohne Grund entzieht
  ([Beobachtung](observations/BEO-ALL/entzug-im-zweifel-mit-manueller-wiedervergabe/observation.md)).
- Das Trigger-Audit zu [ADR-0208](../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md)
  prüft mehr als drei Auswahlen mit `REJECTED_FALLBACK` am selben Schritt einer Instanz, die Vergabe einer
  ausgelassenen Rolle oder Beziehung von Hand nach `REJECTED_FALLBACK` mit `omitted` und die Verfügbarkeit
  einer lesbaren Relationshistorie
  ([Beobachtung](observations/BEO-ALL/regulaeres-ende-trotz-ausgelassenem-befehl/observation.md)).
- Die Wellen-Closure prüft für den Steering Loop die jeweils dritten Belege zur
  [Länge der Sensorzelle](observations/BEO-ALL/sensorzelle-nach-merge-zu-lang/evidence/slice-787.md)
  und zur [Objektzuordnung](observations/BEO-ALL/schluessel-ohne-dimension-des-datenmodells/evidence/slice-787.md).
- Die Wellen-Closure prüft die dritten Belege aus slice-562 zur
  [Adapterausnahme](observations/BEO-ALL/vertragsfall-verlangt-verhalten-eines-ziels/evidence/slice-562.md)
  und zum [Abfrageplan](observations/BEO-ALL/abfrageplan-bei-anderer-verteilung-offen/evidence/slice-562.md).
  Für `unknownSubjects` bleibt offen, wie viele Träger PostgreSQL je Seite eines großen Mandanten
  filtern und sortieren muss.
- Das Trigger-Audit prüft auch [ADR-0225](../adr/0225-leserecht-des-connectors-belegen.md) (erster
  Re-Evaluierungs-Trigger: ein Ziel, an dem keiner der drei Wege möglich ist). Anlass war SR Linux: Gelten dort Rollen,
  kann eine Rolle ihre eigenen Regeln ohne Hinweis verbergen. Open NET hat am 2026-12-24 an 26.3.3 und 26.7.2 im
  Container einen Weg gemessen: Mit einer aktiven Pathz-Policy und `use-exclusively` auf `true` gelten die Rollen für
  Pfade nicht, und `Pathz.Get` liefert die ganze Policy oder einen Fehler. In sechs Läufen mit je über 1300 Lesungen
  fehlte der geprüfte Eintrag nie, wenn Wert und Policy davor und danach gleich waren und kein Verbot zeigten. Die
  Abfrage der Rechte ist dort also möglich, und der Trigger ist nicht eingetreten; die Entscheidung bleibt. Allein mit
  Rollen gilt das Ziel weiter als nicht nachgewiesen. Nicht gemessen: Hardware, RADIUS, TACACS. Den Nachweis je Klasse
  führt erst `PTC-CT-36` am Connector. Ein Mensch hat das noch nicht bestätigt.

## 4. Slices in dieser Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine — der Zustand eines Slice ist sein
Lifecycle-Verzeichnis und wird hier **nicht** gespiegelt.

Die Kennung verweist auf die Slice-Datei in ihrem Lifecycle-Verzeichnis.
Der Pfad nennt den Ort, keinen Status — er wird beim Übergang des Slice wie jeder
andere Link nachgezogen, und ein Link-Check meldet das fehlende Ziel, wenn es
vergessen wird.

| Slice                                                                                                                               | Titel                                                                                             | Bezug                                                                                                                                                                                                                                          |
| ----------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| [slice-735](done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md)                                     | Wartende Prozessinstanzen ohne Broker nach dem Commit fortsetzen                                  | SPEC-492, SPEC-440, SPEC-462                                                                                                                                                                                                                   |
| [slice-296](done/slice-296-deklarierte-prozessereignisse-erzeugen.md)                                                               | Deklarierte Prozessereignisse erzeugen                                                            | SPEC-402, SPEC-462, SPEC-465                                                                                                                                                                                                                   |
| [slice-280](done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md)                                                         | Schlüsselabgleich und Anlage der Pseudonymisierungsläufe                                          | SPEC-236, SPEC-241, SPEC-495                                                                                                                                                                                                                   |
| [slice-602](done/slice-602-ziel-nur-mit-handelndem-principal-entfernen.md)                                                          | Ziel nur mit handelndem Principal entfernen                                                       | SPEC-357, SPEC-368, SPEC-440, [ADR-0161](../adr/0161-entfernen-eines-ziels-nur-mit-handelndem-principal.md)                                                                                                                                    |
| [slice-073](done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md)                                                          | Ausgelieferte Policy in jeder Komposition mit Rolle                                               | SPEC-382, SPEC-384                                                                                                                                                                                                                             |
| [slice-768](done/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md)                                                 | Nachholen nach verspätetem Ereignis am Kern belegen                                               | SPEC-083, SPEC-085                                                                                                                                                                                                                             |
| [slice-434](done/slice-434-speicherantworten-und-sperren-der-objektpfade-der-engine-bauen.md)                                       | Speicherantworten und Sperren der Objektpfade der Engine bauen (Nr. 3, 4, 5, 7, 17)               | SPEC-172, SPEC-235, SPEC-236, SPEC-386, SPEC-388, SPEC-440, SPEC-441                                                                                                                                                                           |
| [slice-561](done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)                                                          | Angebotslage und Stände der Wächter bauen                                                         | SPEC-366, SPEC-402, SPEC-440, SPEC-441, [ADR-0130](../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)                                                                                                                     |
| [slice-645](done/slice-645-regel-szenarien-zu-ausdruecken-und-paketen.md)                                                           | Regel-Szenarien zu Ausdrücken und Paketen in der Basiskomposition                                 | SPEC-466                                                                                                                                                                                                                                       |
| [slice-646](done/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md)                                                | Regel-Szenarien zu fehlenden Werten und Validierungen                                             | SPEC-466                                                                                                                                                                                                                                       |
| [slice-615](done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)                             | Pseudonymisierte Attribute in Regeln über Gleichheitsformen vergleichen, auch über Relationspfade | SPEC-238, SPEC-235, SPEC-460                                                                                                                                                                                                                   |
| [slice-739](done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)                                     | Pseudonymisierungsläufe ausführen, Suchformen entfernen                                           | SPEC-240, SPEC-241, SPEC-484, SPEC-486                                                                                                                                                                                                         |
| [slice-736](done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md)                                                     | Prozess durch ein deklariertes Ereignis beginnen                                                  | SPEC-005, SPEC-462, SPEC-465, SPEC-466                                                                                                                                                                                                         |
| [slice-737](done/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md)                                                         | Prozesse ohne eigenen Vorteil im E2E belegen                                                      | SPEC-399, SPEC-386                                                                                                                                                                                                                             |
| [slice-635](done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md)                                                 | Pseudonymisierte Werte im Prozessschritt vergleichen                                              | SPEC-238, SPEC-401, SPEC-457                                                                                                                                                                                                                   |
| [slice-704](done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md)                                                    | Validierungen über Gleichheitsformen vergleichen, auch über Relationspfade                        | SPEC-238, SPEC-461, SPEC-235                                                                                                                                                                                                                   |
| [slice-740](done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md)                                                            | Tresor auf den neuen Schlüssel umstellen                                                          | SPEC-239, SPEC-241                                                                                                                                                                                                                             |
| [slice-738](done/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md)                                             | Prozess durch weitere Ereignisse des Frameworks beginnen                                          | SPEC-465, SPEC-462                                                                                                                                                                                                                             |
| [slice-563](done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md)                                               | Schutzlage und Angebotslage beim Löschprotokoll bauen                                             | SPEC-402, SPEC-365, [ADR-0132](../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 1 und 2                                                                                                              |
| [slice-290](done/slice-290-engine-limits-und-fehlerdaten-am-laufzeiteinstieg-binden.md)                                             | Grenzen der Auswertung einstellen und überall durchsetzen                                         | SPEC-043, SPEC-047, SPEC-127, SPEC-460                                                                                                                                                                                                         |
| [slice-796](done/slice-796-regelabhaengigkeiten-abfragen.md)                                                                        | Regelabhängigkeiten abfragen                                                                      | SPEC-456, SPEC-027                                                                                                                                                                                                                             |
| [slice-797](done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md)                                                                | Objekte nach gleichem Wert auswählen (übernimmt slice-305)                                        | SPEC-025, SPEC-238, SPEC-288                                                                                                                                                                                                                   |
| [slice-279](done/slice-279-produktive-rueckfuehrung-anbinden.md)                                                                    | Produktive Rückführung                                                                            | SPEC-239, SPEC-484                                                                                                                                                                                                                             |
| [slice-776](done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md)                                                      | Driving Ports im Kontext einer Activity sperren                                                   | SPEC-401, SPEC-082                                                                                                                                                                                                                             |
| [slice-784](done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md)                                              | Fäden, Abschalten und Mandantensperre im Prozess-Worker                                           | SPEC-454, SPEC-1010, SPEC-428, SPEC-301                                                                                                                                                                                                        |
| [slice-297](open/slice-297-registrierte-prozess-activities-ausfuehren.md)                                                           | Registrierte Prozess-Activities ausführen                                                         | SPEC-401, SPEC-454, SPEC-462                                                                                                                                                                                                                   |
| [slice-303](done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md)                                                      | Entscheidungswirkungen an der Laufzeit                                                            | SPEC-456, SPEC-461, SPEC-462                                                                                                                                                                                                                   |
| [slice-789](done/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md)                                                 | Stände der Vorschau und des Modells im Audit nennen                                               | SPEC-123, SPEC-386, SPEC-388                                                                                                                                                                                                                   |
| [slice-641](done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md)                                                          | Offene Positionen auf der Ereignisgrundlage behandeln                                             | SPEC-401                                                                                                                                                                                                                                       |
| [slice-787](done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md)                                                     | Pseudonymisierte Werte auf der Ereignisgrundlage                                                  | SPEC-401, SPEC-238, SPEC-242, SPEC-457                                                                                                                                                                                                         |
| [slice-636](done/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md)                                           | Szenarien zur Gleichheit pseudonymisierter Werte in Regeln                                        | SPEC-242                                                                                                                                                                                                                                       |
| [slice-168](done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md)                                                  | Szenarien der Rückführung mit dem Kern und im E2E                                                 | SPEC-239, SPEC-242, SPEC-484                                                                                                                                                                                                                   |
| [slice-795](done/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md)                                         | Läufe der Pseudonymisierung mit dem Kern und im E2E belegen                                       | SPEC-239, SPEC-241, SPEC-242                                                                                                                                                                                                                   |
| [slice-562](done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md)                                             | Speichervertrag für die Bestätigung von Ständen mit unbekannten Urhebern                          | SPEC-994, SPEC-441, [ADR-0131](../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)                                                                                                                                              |
| [slice-642](done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md)                                                           | Urheber über berechnete Attribute zählen                                                          | SPEC-401, SPEC-004                                                                                                                                                                                                                             |
| [slice-775](done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md)                                                 | Gestörten Mandanten im Prozess-Worker überspringen                                                | SPEC-486, SPEC-454                                                                                                                                                                                                                             |
| [slice-777](done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)                                           | Gestörten Mandanten in den übrigen Läufen überspringen                                            | SPEC-486, SPEC-531                                                                                                                                                                                                                             |
| [slice-780](open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md)                                                    | Eingaben einer Activity auf der Ereignisgrundlage                                                 | SPEC-401, SPEC-441                                                                                                                                                                                                                             |
| [slice-785](done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md)                                  | Provisionierungsaufträge in der festgelegten Sperrfolge bearbeiten                                | SPEC-386, SPEC-441, SPEC-119, SPEC-365, SPEC-301, SPEC-440                                                                                                                                                                                     |
| [slice-788](done/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md)                                     | Mandantensperre während eines Provisionierungsauftrags beachten                                   | SPEC-301, SPEC-210, SPEC-119                                                                                                                                                                                                                   |
| [slice-781](open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md)                                                | Module mit Activities ohne Driving Ports prüfen                                                   | SPEC-082, SPEC-401, SPEC-299                                                                                                                                                                                                                   |
| [slice-804](done/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md)                                         | Gehaltene Körper ohne Treffer in process-proof-check melden                                       | SPEC-082, SPEC-005                                                                                                                                                                                                                             |
| [slice-806](done/slice-806-decideforauthorization-in-process-proof-check-halten.md)                                                 | `decideForAuthorization` und `checkScope` in process-proof-check halten                           | SPEC-082, SPEC-300, SPEC-382, SPEC-385, SPEC-388                                                                                                                                                                                               |
| [slice-807](done/slice-807-fremde-installation-in-der-audit-kette-abweisen-und-belegen.md)                                          | Fremde Installation in der Audit-Kette abweisen und belegen                                       | SPEC-441, SPEC-440, SPEC-352                                                                                                                                                                                                                   |
| [slice-808](done/slice-808-fremde-und-verdeckte-zeilen-in-der-audit-pruefung-melden.md)                                             | Fremde und verdeckte Zeilen in der Audit-Prüfung melden                                           | SPEC-441, SPEC-222                                                                                                                                                                                                                             |
| [slice-809](done/slice-809-audit-daten-ohne-mandantensatz-melden.md)                                                                | Audit-Daten ohne Mandantensatz melden                                                             | SPEC-222, SPEC-441, SPEC-482                                                                                                                                                                                                                   |
| [slice-774](open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md)                                                   | Letzten Ausgang am Neuberechnungsauftrag speichern                                                | SPEC-004, SPEC-441                                                                                                                                                                                                                             |
| [slice-767](open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md)                                                             | Neuberechnung vor der Standwahl abwarten                                                          | SPEC-401, SPEC-124                                                                                                                                                                                                                             |
| [slice-771](done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md)                                          | Herkunft der Modultabellen im Installationsstand nachweisen                                       | SPEC-256, SPEC-428                                                                                                                                                                                                                             |
| [slice-772](done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md)                                         | `ModuleUseStore` mit Vertragsfall und PostgreSQL-Adapter bauen                                    | SPEC-441 und PERS-CT-30                                                                                                                                                                                                                        |
| [slice-572](done/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md)                                               | Schreibbindung und Austragung von Modulen bauen                                                   | SPEC-256, SPEC-386, SPEC-428, SPEC-441, SPEC-203                                                                                                                                                                                               |
| [slice-316](done/slice-316-explizite-archivabschaltung-anbinden.md)                                                                 | Explizite Archivabschaltung und Wiederanschluss                                                   | SPEC-352, SPEC-411, SPEC-428                                                                                                                                                                                                                   |
| [slice-312](done/slice-312-produktive-prozessausdruecke-anbinden.md)                                                                | Produktive Prozessausdrücke                                                                       | SPEC-457, SPEC-460, SPEC-462                                                                                                                                                                                                                   |
| [slice-648](done/slice-648-entzug-im-zweifel.md)                                                                                    | Entzug im Zweifel ausführen                                                                       | SPEC-401, SPEC-123                                                                                                                                                                                                                             |
| [slice-790](open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md)                                                  | Entzug im Zweifel neben einem unbestimmten Attribut ausführen                                     | SPEC-401, SPEC-124, SPEC-462                                                                                                                                                                                                                   |
| [slice-699](done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md)                                             | Prozess nach einem Scheitern am geänderten Stand weiterlaufen lassen                              | SPEC-401, SPEC-123, SPEC-124                                                                                                                                                                                                                   |
| [slice-448](done/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)             | Abweichungen zwischen Fällen und Festlegungen der Port-Module angleichen (Nr. 2, 4, 13–15, 18)    | SPEC-441, SPEC-382, SPEC-383, SPEC-387, SPEC-403, SPEC-128, SPEC-236, SPEC-446, SPEC-256, SPEC-470, SPEC-222, SPEC-314, SPEC-123, SPEC-532, SPEC-402, SPEC-204, SPEC-004, SPEC-239, SPEC-501, SPEC-366, SPEC-483, SPEC-514, SPEC-515, SPEC-530 |
| [slice-366](done/slice-366-principal-quellen-im-modellausdruck-belegen.md)                                                          | Principal-Quellen im Modellausdruck belegen                                                       | SPEC-460, SPEC-384                                                                                                                                                                                                                             |
| [slice-799](done/slice-799-mandanten-vor-modell-regelstaenden-und-abbildungen-pruefen.md)                                    | Mandanten vor Modell, Regelständen und Abbildungen prüfen                                         | SPEC-300, SPEC-386, SPEC-440                                                                                                                                                                                                                   |
| [slice-820](done/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md)                                                 | Attributrechte bei jeder Policy fragen und Leserecht vor dem Ändern verlangen                     | SPEC-382, SPEC-383, SPEC-385, SPEC-440, SPEC-443, [ADR-0243](../adr/0243-attributfragen-an-jede-policy.md), [ADR-0244](../adr/0244-leserecht-vor-dem-aendern.md)                                                                               |
| [slice-825](in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md)                                                   | Datenbankfehler beim Lesen der Rechteprüfung weitergeben                                          | SPEC-388, SPEC-441, SPEC-382, SPEC-461, SPEC-004, SPEC-401                                                                                                                                                                                     |
| [slice-829](in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md)                                                         | Ein beschädigtes Regelpaket durch einen neuen Stand ersetzen                                      | SPEC-041, SPEC-005, SPEC-461, SPEC-463                                                                                                                                                                                                         |
| [slice-822](open/slice-822-pruefung-am-lesbaren-bestand-und-vorhanden-allein-unter-dem-genannten-typ.md) | Prüfung am lesbaren Bestand und „vorhanden“ allein unter dem genannten Typ | SPEC-126, SPEC-383, SPEC-440, SPEC-456, [ADR-0246](../adr/0246-pruefung-einer-aenderung-am-lesbaren-bestand.md) |
| [slice-798](done/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md)                                                  | Mandantenkontext, Mandantengrenze und Leserechte im E2E belegen                                   | SPEC-057, SPEC-085, SPEC-126, SPEC-300                                                                                                                                                                                                         |
| [slice-304](done/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)                                                           | Regelprüfung und Simulation an der Laufzeit anbinden                                              | SPEC-025, SPEC-033, SPEC-456                                                                                                                                                                                                                   |
| [slice-568](done/slice-568-rechte-und-pruefreaktionen-der-objektpfade-der-engine-bauen.md)                                          | Rechte und Prüfreaktionen der Objektpfade der Engine bauen                                        | SPEC-440, SPEC-388, SPEC-386, SPEC-366                                                                                                                                                                                                         |
| [slice-446](done/slice-446-abweichungen-zwischen-faellen-und-festlegungen-von-blf-testing-entscheiden.md)                           | Zehn Festlegungen in blf-testing einschließlich Vertragsbericht und Prüfzeit der Vormerkungen     | SPEC-443, SPEC-357, SPEC-336, SPEC-087, SPEC-236, SPEC-120, SPEC-235, SPEC-440, SPEC-455, SPEC-429, SPEC-299, SPEC-450, SPEC-388, SPEC-424, SPEC-315, SPEC-454, SPEC-304, SPEC-386, SPEC-081, SPEC-542, SPEC-041                               |
| [slice-782](done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md)                                               | Handelnden und Zeichen der Freigeberschlüssel prüfen                                              | SPEC-336, SPEC-128                                                                                                                                                                                                                             |
| [slice-743](done/slice-743-freigabeschluessel-der-installation-uebernehmen.md)                                                      | Freigabeschlüssel der Installation übernehmen                                                     | SPEC-336, SPEC-446, SPEC-352, SPEC-354                                                                                                                                                                                                         |
| [slice-745](done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md)                                                     | Abweisungen am Aussteller erfassen und begrenzen                                                  | SPEC-300, SPEC-352, SPEC-446, SPEC-486, [ADR-0093](../adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md)                                                                                                                    |
| [slice-569](open/slice-569-auswertung-tresor-und-pseudonyme-der-objektpfade-der-engine-bauen.md)                                    | Auswertung, Tresor und Pseudonyme der Objektpfade der Engine bauen                                | SPEC-236, SPEC-461, SPEC-460, SPEC-441                                                                                                                                                                                                         |
| [slice-826](open/slice-826-leserecht-des-moduls-an-ausgeschlossenen-relationsarten.md) | Leserecht des Moduls an ausgeschlossenen Relationsarten | SPEC-253, SPEC-383, SPEC-440, SPEC-456, [ADR-0246](../adr/0246-pruefung-einer-aenderung-am-lesbaren-bestand.md) und eine Folge-ADR |
| [slice-832](in-progress/slice-832-gespeicherte-form-am-waechter-des-objektports.md) | Gespeicherte Form am Wächter des Objektports | SPEC-366, SPEC-440, SPEC-235 |
| [slice-833](open/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md) | Ausnahmen an den Ports des Kerns vollständig einordnen | SPEC-004, SPEC-238, SPEC-388, SPEC-454, SPEC-486, SPEC-492 |
| [slice-834](open/slice-834-freigabenachweis-im-audit-jedes-regelpakets-fuehren.md) | Freigabenachweis im Audit jedes Regelpakets führen | SPEC-041, SPEC-123, SPEC-442 |
| [slice-835](open/slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md) | Übernahmen, Arbeitsfäden und Start nach jeder Ausnahme geregelt beenden | SPEC-336, SPEC-357, SPEC-428, SPEC-486 |
| [slice-837](open/slice-837-pruefung-nach-dem-letzten-versuch.md) | Prüfung nach dem letzten Versuch | SPEC-004, SPEC-124, SPEC-428, SPEC-454, SPEC-486, SPEC-998 |
| [slice-762](done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md)                                                                | Fremde Zeilen in der Policy verwerfen                                                             | SPEC-300, SPEC-388, SPEC-441, SPEC-385                                                                                                                                                                                                         |
| [slice-783](done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md)                                                         | Fremde Zeilen in der Neuberechnung verwerfen                                                      | SPEC-300, SPEC-441                                                                                                                                                                                                                             |
| [slice-791](done/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md)                                                 | Fremde Zeilen außerhalb der Engine verwerfen                                                      | SPEC-300, SPEC-441                                                                                                                                                                                                                             |
| [slice-794](open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md)                                                           | Fremde Zeilen in den IAM-Modulen verwerfen                                                        | SPEC-300, SPEC-441, SPEC-225                                                                                                                                                                                                                   |
| [slice-567](done/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md)                                              | Fehlerbehandlung der Worker nach `java.lang.Error`                                                | SPEC-486, SPEC-531, SPEC-382                                                                                                                                                                                                                   |
| [slice-057](done/slice-057-entscheiden-auf-dem-stand-des-ereignisses.md)                                                            | Instanzgrundlage für die Entscheidung auf dem Stand des Ereignisses                               | SPEC-124, SPEC-454                                                                                                                                                                                                                             |
| [slice-061](done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md)                                                    | Urheber über Relationspfade und andere Auslöser: Träger und Einrichtung                           | SPEC-402, SPEC-459                                                                                                                                                                                                                             |
| [slice-062](done/slice-062-pruefungen-von-kern-und-regelpaket.md)                                                                   | Prüfungen von Kern und Regelpaket                                                                 | SPEC-460, SPEC-486                                                                                                                                                                                                                             |
| [slice-153](done/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)                                     | Prüfwert und Szenarien der Prozess- und Messaging-Ports                                           | SPEC-429, SPEC-454                                                                                                                                                                                                                             |
| [slice-181](done/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md)                            | Objektbefehle und Abfragen einschließlich Relationen                                              | SPEC-440, SPEC-441                                                                                                                                                                                                                             |
| [slice-244](done/slice-244-prozessstart-aus-rollenzuweisung.md)                                                                     | Prozessstart aus Rollenzuweisung                                                                  | SPEC-005, SPEC-462                                                                                                                                                                                                                             |
| [slice-273](done/slice-273-audit-verifier-und-kanonische-governance.md)                                                             | AuditVerifier und kanonische Governance-Hashform                                                  | SPEC-123, SPEC-222                                                                                                                                                                                                                             |
| [slice-277](done/slice-277-produktiven-nachrichteneingang-anbinden.md)                                                              | Produktiver Nachrichteneingang                                                                    | SPEC-402, SPEC-429                                                                                                                                                                                                                             |
| [slice-278](done/slice-278-produktive-prozessports-anbinden.md)                                                                     | Produktive Prozessports                                                                           | SPEC-454, SPEC-491                                                                                                                                                                                                                             |
| [slice-281](done/slice-281-skalare-relationspfade-in-regeln-auswerten.md)                                                           | Skalare Relationspfade in Regeln auswerten                                                        | SPEC-186, SPEC-460, SPEC-461                                                                                                                                                                                                                   |
| [slice-282](done/slice-282-betroffene-objekte-rueckwaerts-bestimmen.md)                                                             | Betroffene Objekte rückwärts bestimmen                                                            | SPEC-026, SPEC-125, SPEC-291                                                                                                                                                                                                                   |
| [slice-283](done/slice-283-regelaktivierung-in-gruppen-abarbeiten.md)                                                               | Regelaktivierung in Gruppen abarbeiten                                                            | SPEC-004, SPEC-041, SPEC-441                                                                                                                                                                                                                   |
| [slice-284](done/slice-284-neuberechnung-aus-offenen-urhebern-nachholen.md)                                                         | Neuberechnung aus offenen Urhebern nachholen                                                      | SPEC-386, SPEC-402, SPEC-419                                                                                                                                                                                                                   |
| [slice-285](done/slice-285-mehrfachpfade-und-listen-in-regeln-auswerten.md)                                                         | Mehrfachpfade und Listen in Regeln auswerten                                                      | SPEC-186, SPEC-460, SPEC-461                                                                                                                                                                                                                   |
| [slice-286](done/slice-286-vorrang-von-berechnungsstaenden-sichern.md)                                                              | Vorrang von Berechnungsständen sichern                                                            | SPEC-004, SPEC-027, SPEC-386                                                                                                                                                                                                                   |
| [slice-287](done/slice-287-objectwriter-und-autorisierung-trennen.md)                                                               | ObjectWriter und Autorisierung trennen                                                            | SPEC-386, SPEC-440, SPEC-443                                                                                                                                                                                                                   |
| [slice-288](done/slice-288-relationsmutationen-und-messaging-fuer-neuberechnung-anbinden.md)                                        | Relationsmutationen und Messaging für die Neuberechnung anbinden                                  | SPEC-026, SPEC-125, SPEC-291                                                                                                                                                                                                                   |
| [slice-289](done/slice-289-prozess-wirkbeginn-und-abbrueche-bei-paketaktivierung-binden.md)                                         | Prozess-Wirkbeginn und Abbrüche bei Paketaktivierung binden                                       | SPEC-005, SPEC-041, SPEC-440                                                                                                                                                                                                                   |
| [slice-291](done/slice-291-rechtewirksame-objektmutation-und-sperrwahl-anbinden.md)                                                 | Rechtewirksame Objektmutation und Sperrwahl anbinden                                              | SPEC-341, SPEC-386, SPEC-388                                                                                                                                                                                                                   |
| [slice-292](done/slice-292-ursachen-von-neuberechnungsauftraegen-typengetreu-speichern.md)                                          | Ursachen von Neuberechnungsaufträgen typengetreu speichern                                        | SPEC-004, SPEC-441                                                                                                                                                                                                                             |
| [slice-293](done/slice-293-daten-gewoehnlicher-objekte-beim-loeschen-bereinigen.md)                                                 | Daten gewöhnlicher Objekte beim Löschen bereinigen                                                | SPEC-125, SPEC-240, SPEC-443                                                                                                                                                                                                                   |
| [slice-294](done/slice-294-signiertes-mandantenmodell-und-policy-lesesicht.md)                                                      | Signiertes Mandantenmodell und Policy-Lesesicht                                                   | SPEC-384, SPEC-385, SPEC-388                                                                                                                                                                                                                   |
| [slice-295](done/slice-295-herkunft-von-objektversionen-bewahren.md)                                                                | Herkunft von Objektversionen bewahren                                                             | SPEC-256, SPEC-402, SPEC-440, SPEC-441                                                                                                                                                                                                         |
| [slice-298](done/slice-298-mandantengebundene-principal-und-ruhenssicht-anbinden.md)                                                | Mandantengebundene Principal- und Ruhenssicht                                                     | SPEC-340, SPEC-346, SPEC-348                                                                                                                                                                                                                   |
| [slice-299](done/slice-299-produktive-policy-leser-fuer-zugriffsdaten-binden.md)                                                    | Produktive Policy-Leser für Zugriffsdaten                                                         | SPEC-314, SPEC-316, SPEC-388                                                                                                                                                                                                                   |
| [slice-300](done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md)                                                    | Geschützte Prozesszuweisung und Entzug                                                            | SPEC-309, SPEC-386, SPEC-401                                                                                                                                                                                                                   |
| [slice-301](done/slice-301-geschuetzte-identitaetsmutation-und-pflichtbindung-anbinden.md)                                          | Identity-Objektpfad mit Pflichtbindung                                                            | SPEC-341, SPEC-366, SPEC-440                                                                                                                                                                                                                   |
| [slice-302](done/slice-302-validierungsregeln-am-objektpfad-anbinden.md)                                                            | Validierungsregeln am Objektpfad                                                                  | SPEC-025, SPEC-461                                                                                                                                                                                                                             |
| [slice-306](done/slice-306-numerische-regelausdruecke-anbinden.md)                                                                  | Numerische Regelausdrücke                                                                         | SPEC-186, SPEC-460                                                                                                                                                                                                                             |
| [slice-307](done/slice-307-text-regelausdruecke-anbinden.md)                                                                        | Textoperationen der Regelsprache                                                                  | SPEC-186, SPEC-460                                                                                                                                                                                                                             |
| [slice-308](done/slice-308-sammlungs-regelausdruecke-anbinden.md)                                                                   | Sammlungs- und Datumsausdrücke in Regel und Policy (übernimmt slice-309)                          | SPEC-186, SPEC-460                                                                                                                                                                                                                             |
| [slice-309](done/slice-309-datums-regelausdruecke-anbinden.md)                                                                      | Datums- und Zeitoperationen der Regelsprache (aufgelöst in slice-308)                             | SPEC-186, SPEC-460                                                                                                                                                                                                                             |
| [slice-310](done/slice-310-korrelationskennungen-beim-prozesswiederanlauf-erhalten.md)                                              | Korrelationskennungen beim Prozesswiederanlauf                                                    | SPEC-042, SPEC-454, SPEC-462                                                                                                                                                                                                                   |
| [slice-311](done/slice-311-ladeaudit-in-prozess-und-aktivierungsarbeit-anbinden.md)                                                 | Ladeaudit in Prozess und Aktivierungsarbeit                                                       | SPEC-041, SPEC-442                                                                                                                                                                                                                             |
| [slice-313](done/slice-313-rueckkehrbereiche-bei-der-paketzulassung-pruefen.md)                                                     | Rückkehrbereiche bei der Paketzulassung                                                           | SPEC-401, SPEC-462                                                                                                                                                                                                                             |
| [slice-314](done/slice-314-gleichheitsformen-fuer-gefuehrte-identitaetswerte-anbinden.md)                                           | Gleichheitsformen geführter Identity-Werte                                                        | SPEC-236, SPEC-356                                                                                                                                                                                                                             |
| [slice-315](done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)                                                          | Aktive Archivwiederanwendung vor Freigabe                                                         | SPEC-125, SPEC-362, SPEC-411, SPEC-428                                                                                                                                                                                                         |
| [slice-317](done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md)                                                     | Pseudonymisierte Objektwerte schreiben                                                            | SPEC-235, SPEC-236, SPEC-240, SPEC-440                                                                                                                                                                                                         |
| [slice-318](done/slice-318-schluesselbestand-und-siegelzeile-persistieren.md)                                                       | Schlüsselbestand und Siegelzeile                                                                  | SPEC-236, SPEC-237                                                                                                                                                                                                                             |
| [slice-319](done/slice-319-portable-neuberechnungsbasis-speichern.md)                                                               | Portable Ausgangswerte für Neuberechnungsvermerke                                                 | SPEC-386, SPEC-441                                                                                                                                                                                                                             |
| [slice-321](done/slice-321-loeschen-und-relationsbefehle-unter-aktivem-modell-pruefen.md)                                           | Löschen und Relationsbefehle unter aktivem Modell                                                 | SPEC-386, SPEC-440, SPEC-441                                                                                                                                                                                                                   |
| [slice-322](done/slice-322-eigene-vorteile-ueber-gruppe-vorgesetzte-und-abteilung-belegen.md)                                       | Eigene Vorteile über Gruppe, Vorgesetzte und Abteilung                                            | SPEC-348, SPEC-386                                                                                                                                                                                                                             |
| [slice-323](done/slice-323-hintergrundverarbeitung-zu-eigenen-gunsten-belegen.md)                                                   | Hintergrundverarbeitung zu eigenen Gunsten                                                        | SPEC-386, SPEC-401, SPEC-402                                                                                                                                                                                                                   |
| [slice-326](done/slice-326-vorschauvertrag-berechneter-objektwerte-festlegen.md)                                                    | Vorschauvertrag berechneter Objektwerte                                                           | SPEC-386, SPEC-388                                                                                                                                                                                                                             |
| [slice-357](done/slice-357-untergruppe-der-ed25519-freigabeschluessel-festlegen.md)                                                 | Untergruppe der Ed25519-Freigabeschlüssel                                                         | SPEC-336                                                                                                                                                                                                                                       |
| [slice-358](done/slice-358-felder-der-abgewiesenen-allowlist-uebergabe-festlegen.md)                                                | Felder der abgewiesenen Allowlist-Übergabe                                                        | SPEC-336, SPEC-123                                                                                                                                                                                                                             |
| [slice-360](done/slice-360-bericht-der-modellpruefung-festlegen.md)                                                                 | Bericht der Modellprüfung                                                                         | SPEC-387, SPEC-384                                                                                                                                                                                                                             |
| [slice-361](done/slice-361-struktur-der-modellregeln-festlegen.md)                                                                  | Struktur der Modellregeln                                                                         | SPEC-384, SPEC-385                                                                                                                                                                                                                             |
| [slice-362](done/slice-362-struktur-der-prueffaelle-festlegen.md)                                                                   | Struktur der Prüffälle                                                                            | SPEC-384                                                                                                                                                                                                                                       |
| [slice-363](done/slice-363-jeden-verstoss-und-jedes-pflichtfeld-des-modells-melden.md)                                              | Jeden Verstoß und jedes Pflichtfeld des Modells melden                                            | SPEC-387, SPEC-384                                                                                                                                                                                                                             |
| [slice-364](done/slice-364-ausdruecke-und-werte-des-modells-angleichen.md)                                                          | Ausdrücke und Werte des Modells                                                                   | SPEC-384, SPEC-186, SPEC-460                                                                                                                                                                                                                   |
| [slice-365](done/slice-365-aktionen-und-datensaetze-im-modell-annehmen.md)                                                          | Aktionen, Datensätze und Doppel eines Prüffalls im Modell (übernimmt slice-415)                   | SPEC-383, SPEC-384                                                                                                                                                                                                                             |
| [slice-370](done/slice-370-person-einer-dienstidentitaet-ohne-wirksame-verantwortung-belegen.md)                                    | Person einer Dienstidentität ohne wirksame Verantwortung                                          | SPEC-348                                                                                                                                                                                                                                       |
| [slice-375](done/slice-375-fehlende-argumente-und-gelesene-werte-der-modellauswertung-festlegen.md)                                 | Fehlende Argumente, gelesene Werte und unvollständige Anfragen der Policy (übernimmt slice-378)   | SPEC-385, SPEC-460                                                                                                                                                                                                                             |
| [slice-376](done/slice-376-fehlerausgaenge-beim-laden-des-modellstands-angleichen.md)                                               | Fehlerausgänge beim Laden des Modellstands                                                        | SPEC-041, SPEC-382                                                                                                                                                                                                                             |
| [slice-377](done/slice-377-wege-und-aufwand-der-relationsauswertung-angleichen.md)                                                  | Wege, Aufwand und Ansatz eines Schritts der Relationsauswertung (übernimmt slice-452)             | SPEC-385                                                                                                                                                                                                                                       |
| [slice-378](done/slice-378-antwort-der-policy-auf-unvollstaendige-anfragen-festlegen.md)                                            | Antwort der Policy auf unvollständige Anfragen (aufgelöst in slice-375)                           | SPEC-382, SPEC-385                                                                                                                                                                                                                             |
| [slice-379](done/slice-379-ausgangswert-eines-neuberechnungsvermerks-in-seiner-form-fuehren.md)                                     | Ausgangswert eines Neuberechnungsvermerks in seiner Form                                          | SPEC-386, SPEC-388                                                                                                                                                                                                                             |
| [slice-380](done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md)                                                 | Relationsbefehle eines Prozesses                                                                  | SPEC-386, SPEC-401                                                                                                                                                                                                                             |
| [slice-528](done/slice-528-objektbefehle-eines-prozesses-anbinden.md)                                                               | Objektbefehle eines Prozesses                                                                     | SPEC-401, SPEC-457, SPEC-460, SPEC-462                                                                                                                                                                                                         |
| [slice-531](done/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md)                            | Stand und Code fremder Ausnahmen an den Fangstellen außerhalb des Ladens                          | SPEC-041, SPEC-442, SPEC-382, SPEC-386                                                                                                                                                                                                         |
| [slice-400](done/slice-400-satzspeicher-bedient-nur-deklarierte-tabellen.md)                                                        | Satzspeicher bedient nur deklarierte Tabellen                                                     | SPEC-446, SPEC-301                                                                                                                                                                                                                             |
| [slice-381](done/slice-381-personen-des-ausloesenden-urhebers-an-der-zuweisungsschranke-belegen.md)                                 | Personen des auslösenden Urhebers an der Zuweisungsschranke                                       | SPEC-309, SPEC-348                                                                                                                                                                                                                             |
| [slice-391](done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md)                                         | Auswertung der Bedingungen im Änderungsvergleich                                                  | SPEC-385, SPEC-386, SPEC-460                                                                                                                                                                                                                   |
| [slice-411](done/slice-411-jede-lese-regel-des-modellberichts-in-beiden-richtungen-belegen.md)                                      | Jede Lese-Regel des Modellberichts in beiden Richtungen                                           | SPEC-387                                                                                                                                                                                                                                       |
| [slice-415](done/slice-415-doppel-innerhalb-eines-eintrags-eines-prueffalls-festlegen.md)                                           | Doppel innerhalb eines Eintrags eines Prüffalls (aufgelöst in slice-365)                          | SPEC-384                                                                                                                                                                                                                                       |
| [slice-433](done/slice-433-nachbarfelder-der-lese-regeln-des-modellberichts-belegen.md)                                             | Nachbarfelder der Lese-Regeln des Modellberichts                                                  | SPEC-387                                                                                                                                                                                                                                       |
| [slice-435](done/slice-435-zustand-nach-gescheitertem-schreiben-des-kontos-entscheiden.md)                                          | Zustand nach gescheitertem Schreiben des Kontos                                                   | SPEC-253                                                                                                                                                                                                                                       |
| [slice-440](done/slice-440-abweichungen-zwischen-faellen-und-festlegungen-der-keycloak-anbindung-und-des-testkits-entscheiden.md)   | Abweichungen zwischen Fällen und Festlegungen der Keycloak-Anbindung und des Testkits             | SPEC-450, SPEC-220, SPEC-365, SPEC-138, SPEC-452, SPEC-299, SPEC-366, SPEC-441, SPEC-104                                                                                                                                                       |
| [slice-444](done/slice-444-reaktionen-der-typregistrierung-der-schemaabfrage-und-des-snapshot-vergleichs-des-katalogs-festlegen.md) | Reaktionen der Typregistrierung, der Schemaabfrage und des Snapshot-Vergleichs des Katalogs       | SPEC-253, SPEC-255, SPEC-300, SPEC-465, SPEC-440, SPEC-041, SPEC-354, SPEC-486, SPEC-454, SPEC-462, SPEC-386                                                                                                                                   |
| [slice-452](done/slice-452-ansatz-eines-schritts-im-modellbericht-entscheiden.md)                                                   | Ansatz eines Schritts im Modellbericht (aufgelöst in slice-377)                                   | SPEC-387                                                                                                                                                                                                                                       |
| [slice-453](done/slice-453-zeitzonen-und-principals-ohne-utf8-form-der-identitaetssicht-entscheiden.md)                             | Zeitzonen und Principals ohne UTF-8-Form der Identitätssicht                                      | SPEC-339, SPEC-346, SPEC-340                                                                                                                                                                                                                   |
| [slice-454](done/slice-454-restarbeit-und-leerlauf-der-neuberechnung.md)                                                            | Restarbeit und Leerlauf der Neuberechnung                                                         | SPEC-486 Nr. 1 und 1 a), SPEC-512                                                                                                                                                                                                              |
| [slice-488](done/slice-488-budgets-unter-eins-als-installationsfehler-abweisen.md)                                                  | Budgets unter eins als Installationsfehler abweisen                                               | SPEC-445, `CO-008` R-46                                                                                                                                                                                                                        |
| [slice-543](done/slice-543-standwahl-ohne-eigenaenderungen.md)                                                                      | Standwahl ohne Eigenänderungen                                                                    | SPEC-401, SPEC-457, SPEC-386, `CO-008` R-16                                                                                                                                                                                                    |
| [slice-544](done/slice-544-wegwechsel-mit-rueckwechselgrenze.md)                                                                    | Wegwechsel mit Rückwechselgrenze                                                                  | SPEC-401, SPEC-124                                                                                                                                                                                                                             |
| [slice-545](done/slice-545-eigenaenderungen-mit-positionsbelegen.md)                                                                | Eigenänderungen mit Positionsbelegen                                                              | SPEC-401, SPEC-441, SPEC-457                                                                                                                                                                                                                   |
| [slice-548](done/slice-548-standard-rolle-des-keycloak-ziels-unter-anderer-sprachumgebung-abweisen.md)                              | Standard-Rolle des Keycloak-Ziels unter anderer Sprachumgebung abweisen                           | SPEC-220                                                                                                                                                                                                                                       |
| [slice-549](done/slice-549-form-des-keycloak-realms-festlegen.md)                                                                   | Form des Keycloak-Realms festlegen                                                                | SPEC-220, SPEC-452                                                                                                                                                                                                                             |
| [slice-550](done/slice-550-vorgang-der-ladeabweisungen-im-prozesspfad-oeffnen.md)                                                   | Vorgang der Ladeabweisungen im Prozesspfad öffnen                                                 | SPEC-041, SPEC-401, SPEC-441                                                                                                                                                                                                                   |
| [slice-551](done/slice-551-selbsttest-des-keycloak-connectors-bauen.md)                                                             | Selbsttest des Keycloak-Connectors bauen                                                          | SPEC-220                                                                                                                                                                                                                                       |
| [slice-555](done/slice-555-folgeinstanz-je-elterninstanz-und-ausloeseereignis-bauen.md)                                             | Folgeinstanz je Elterninstanz und Auslöseereignis bauen                                           | SPEC-401, SPEC-124, SPEC-454                                                                                                                                                                                                                   |
| [slice-556](done/slice-556-gleichheit-pseudonymisierter-werte-und-zahlzweige-im-modell-festlegen.md)                                | Gleichheit pseudonymisierter Werte und Zahlzweige im Modell festlegen                             | SPEC-385, SPEC-238, SPEC-460                                                                                                                                                                                                                   |
| [slice-558](done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md)                                              | Spezifikation der offenen Slices von wave-004 festlegen                                           | SPEC-382 bis SPEC-388, SPEC-401, SPEC-402, SPEC-441, SPEC-460                                                                                                                                                                                  |
| [slice-557](done/slice-557-abbruchzustand-nach-recordviolation-im-gebundenen-double.md)                                             | Abbruchzustand nach RecordViolation im gebundenen Double                                          | SPEC-446 Nr. 3 g), SPEC-441 Nr. 9                                                                                                                                                                                                              |
| [slice-564](done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md)                                              | Modulverzeichnis und Bindung beim Löschprotokoll bauen                                            | SPEC-428, SPEC-446, SPEC-301, [ADR-0132](../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und 7                                                                                                    |
| [slice-560](done/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md)                                               | Schreibbindung und Voraussetzungen für das Austragen festlegen                                    | SPEC-428 Nr. 8 b), [ADR-0132](../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7                                                                                                                     |
| [slice-566](done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)                                                 | Urheber über Relationspfade im Prozessschritt lesen                                               | SPEC-402, SPEC-465, SPEC-462                                                                                                                                                                                                                   |
| [slice-570](done/slice-570-abweichungen-von-blf-security-angleichen.md)                                                             | Abweichungen zwischen Fällen und Festlegungen von `blf-security` angleichen                       | SPEC-440, SPEC-382, SPEC-314, SPEC-222, SPEC-128                                                                                                                                                                                               |
| [slice-571](done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md)                                                    | Abweichungen zwischen Fällen und Festlegungen von Persistenz und Archiv angleichen                | SPEC-441, SPEC-470, SPEC-446, SPEC-445                                                                                                                                                                                                         |
| [slice-578](done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md)                                             | Restore-Angabe bei der Initialisierung im Audit erfassen                                          | SPEC-222, SPEC-352, SPEC-428                                                                                                                                                                                                                   |
| [slice-582](done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md)                                 | Neuberechnung mit unbekannten Urhebern gegen jede Identität prüfen                                | SPEC-386, SPEC-402, [ADR-0158](../adr/0158-quellmenge-berechneter-werte-und-tilgung-nach-dem-loeschen.md) Nr. 6                                                                                                                                |
| [slice-614](done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md)                               | Unzulässige Verwendung pseudonymisierter Attribute in Regeln und Prozessen abweisen               | SPEC-238, SPEC-186, SPEC-460                                                                                                                                                                                                                   |
| [slice-630](done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md)                                                    | Gleichheitsformen je Wert speichern und entfernen                                                 | SPEC-235, SPEC-256, SPEC-441                                                                                                                                                                                                                   |
| [slice-631](done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md)                                                  | Gleichheitsformen je Wert über die Lesesicht lesen                                                | SPEC-388, SPEC-238                                                                                                                                                                                                                             |
| [slice-632](done/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md)                                                     | Bestand in die Formtabelle der Werte übernehmen                                                   | SPEC-256                                                                                                                                                                                                                                       |
| [slice-633](done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)                         | Prozessschritt bei Ausfall der Schlüsselverwaltung ohne Versuch wiederholen                       | SPEC-124, SPEC-382, SPEC-684                                                                                                                                                                                                                   |
| [slice-634](done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md)                                                    | Quelle der Gleichheitsformen beim Start verlangen, Aufruf von `keys` abweisen                     | SPEC-388, SPEC-235, SPEC-082                                                                                                                                                                                                                   |
| [slice-617](done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md)                                              | Ergebnis eigener Schreibungen auf O an der Instanz festhalten                                     | SPEC-124, SPEC-401                                                                                                                                                                                                                             |
| [slice-638](done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md)                                                     | Tresoreintrag für eine Änderung gesperrt lesen                                                    | SPEC-236, SPEC-500                                                                                                                                                                                                                             |
| [slice-639](done/slice-639-gemeinsamer-lesestand-beider-kandidaten.md)                                                              | Gemeinsamer Lesestand beider Kandidaten eines Prozessschritts                                     | SPEC-457                                                                                                                                                                                                                                       |
| [slice-640](done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md)                                                        | Ergebnisliste der Ereignisgrundlage an der Instanz speichern                                      | SPEC-124, SPEC-454                                                                                                                                                                                                                             |
| [slice-650](done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md)                                                    | Pseudonymisierte Werte im Prozessbefehl schreiben                                                 | SPEC-401, SPEC-236, SPEC-242                                                                                                                                                                                                                   |
| [slice-651](done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md)                                       | Entzug aus dem Stand des Ereignisses bei unbestimmtem Attribut                                    | SPEC-401, SPEC-124                                                                                                                                                                                                                             |
| [slice-696](done/slice-696-validierungen-am-prozessbefehl-auswerten.md)                                                             | Validierungen am Prozessbefehl auswerten                                                          | SPEC-461, SPEC-401, SPEC-440                                                                                                                                                                                                                   |

### Anschlussbedingungen aus der Roadmap

- Für `CO-008` R-19 liefern [Slice 302](done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) und
  [Slice 303](done/slice-303-entscheidungswirkungen-an-die-laufzeit-anbinden.md) die produktiven Regelwirkungen.
  302 und 303 tragen die regulären Schreib- und Prozesswirkungen samt ihrem Ladeaudit; die Validierungen am Befehl eines
  Prozesses trägt [slice-696](done/slice-696-validierungen-am-prozessbefehl-auswerten.md).
  [Slice 304](done/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md)
  bindet den Port mit allen vier Operationen
  und trägt die Aufrufform- und Ladeauditbelege aus R-19/R-20 für `validate` und `evaluate`; die für
  `analyzeDependencies` trägt [slice-796](done/slice-796-regelabhaengigkeiten-abfragen.md),
  die für `findByAttribute`
  [slice-797](done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md). [Slice
  306](done/slice-306-numerische-regelausdruecke-anbinden.md) trägt in R-19 die numerischen Ausdrücke von der Typprüfung
  bis zur Laufzeit, [Slice 307](done/slice-307-text-regelausdruecke-anbinden.md) die Textoperationen. Weiter offen sind
  Sammlungen und Datumsoperationen; beide trägt [slice-308](done/slice-308-sammlungs-regelausdruecke-anbinden.md), der
  den Gegenstand von [slice-309](done/slice-309-datums-regelausdruecke-anbinden.md) übernommen hat. Die Zuordnung der
  restlichen Fälle bleibt bei [Slice 062](done/slice-062-pruefungen-von-kern-und-regelpaket.md).
- [slice-797](done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md) bindet den typisierten Suchpfad an
  `findByAttribute`
  und trägt dessen produktiven Kennungsfall aus E2E-039 sowie die vollständigen Such-/SEC-29-/Audit-Belege
  aus [Slice 305](done/slice-305-typisierte-gleichheitsauswahl-anbinden.md). Mit der freigegebenen
  Gegenstandsübernahme wandert seine Wellenzählung vollständig zu 797; die Kennung bleibt als Gegenstandsadresse
  auflösbar (Modul 5 §Ein Slice, dessen Gegenstand ein anderer übernimmt).
- [Slice 310](done/slice-310-korrelationskennungen-beim-prozesswiederanlauf-erhalten.md) führt E2E-046
  am produktiven Prozessport und Nachrichteneingang.
- [Slice 311](done/slice-311-ladeaudit-in-prozess-und-aktivierungsarbeit-anbinden.md) trägt den Ladeaudit
  aus R-20 für Prozessschritt und Aktivierungsarbeit.
- [Slice 312](done/slice-312-produktive-prozessausdruecke-anbinden.md) vervollständigt den Prozesskontext
  für R-19
  um Relationen und frühere Regelergebnisse als Werte.
- [Slice 313](done/slice-313-rueckkehrbereiche-bei-der-paketzulassung-pruefen.md) trägt die Prüfung bei
  der Paketzulassung nach [ADR-0098](../adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).
  Die produktive Standwahl liegt bei [slice-543](done/slice-543-standwahl-ohne-eigenaenderungen.md),
  [slice-544](done/slice-544-wegwechsel-mit-rueckwechselgrenze.md) und
  [slice-545](done/slice-545-eigenaenderungen-mit-positionsbelegen.md).
- [Slice 314](done/slice-314-gleichheitsformen-fuer-gefuehrte-identitaetswerte-anbinden.md) liefert die
  Gleichheitsbindung für den Quellschutz in Slice 301 und die Laufzeitsuche in Slice 797.
  [Slice 315](done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) benötigt die Pflichtbindung aus
  Slice 301 und den Zuweisungspfad aus Slice 300. Welle 004 schließt mit aktiver Archivwiederanwendung.
  [Slice 316](done/slice-316-explizite-archivabschaltung-anbinden.md) ergänzt die ausdrückliche Betriebsoption.
- [Slice 319](done/slice-319-portable-neuberechnungsbasis-speichern.md) trägt den Ausgangswert des
  Neuberechnungsvermerks. Slice 291 setzt den portablen Blockspeicher voraus.
- [Slice 318](done/slice-318-schluesselbestand-und-siegelzeile-persistieren.md) liefert den erfassten
  Schlüsselbestand und die Siegelzeile für Slice 314 und
  [Slice 317](done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md).
  Slice 317 bindet die Pseudonymisierung im regulären Objekt-Writer und liefert den geplanten neuen geschützten
  Speicher-/Gleichheitsformstand samt fachlicher Eindeutigkeitsprüfung und Datenbankgrenze vor der synchronen
  Validierung (SPEC-235 Nr. 4, SPEC-253 Nr. 6). 302 setzt seinen vollständigen regulären Writeranschluss
  auf den integrierten 317-Stand und belegt die Reihenfolge der gültigen Eindeutigkeitsstufe vor REJECT
  (SPEC-461 Nr. 3 b)). Der Schlüsselabgleich folgt in Slice 280, die Läufe in Slice 739 und 740,
  die produktive Rückführung in Slice 279.

- Regelsprache (`blf-rules`), Neuberechnung und Lifecycle (`blf-engine`), Prozesse (`blf-process`), Regelkatalog
  (`blf-catalog`), Policy (`blf-policy`), lokale Auftragsverarbeitung; darunter `slice-062`, `slice-073` und
  [`slice-153`](done/slice-153-pruefwert-fall-szenarien-und-e2e-der-prozess-und-messaging-ports.md)
  (Prüfwert-Fall `MSG-CT-15` und Szenarien an `MessageIntakePort`, `ProcessStepPort` und
  `ProcessInstanceQueryPort`),
  [`slice-168`](done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md)
  (Szenarien an `ReidentificationPort` mit Double und Kern sowie Rückführung in der Basiskomposition) und
  [`slice-181`](done/slice-181-objectcomponent-delete-list-und-relationen-umsetzen-szenarien-ocp-und-oqp.md)
  (Umsetzung von `delete`, `list` und den Relationen in `ObjectComponent`, Szenarien `OCP` und `OQP`, verwaltete
  Abweisungen bei Löschung sowie direkten und eingebetteten Relationsänderungen aus `SEC-103` (a)).
- Fall `revokedAt` gleich dem Zeitpunkt der Aktivierung (`SPEC-041` e)); Freigabenachweis der Regelpakete:
  Base64-Form, Vergleich, `signedAt` (`slice-110`); Installations-Allowlist der Freigabeschlüssel, mit `actor` und
  `WARN` samt `scope` nach `SPEC-336` Nr. 1, und Abweisung vor der Initialisierung (Träger:
  [slice-743](done/slice-743-freigabeschluessel-der-installation-uebernehmen.md)); die Mandanten-Übernahme mit
  kanonischer Schlüsselprüfung ist in
  [slice-269](done/wave-003-persistenz/slice-269-uebernommene-freigabeschluessel-fuer-modellaktivierung.md) belegt.
- Pflichtfälle zu `SPEC-454` Nr. 7, benannt statt gebaut: Vormerken ohne wartende Instanz setzt nichts, eine Instanz
  in anderem Zustand als wartend wird nicht vorgezogen, die wartende wird mit und ohne Adapter auf `now` gesetzt
  (`slice-093`).
- Obergrenze der Abweisungen am Aussteller (`SPEC-352` Nr. 7): Zähler, Sammelereignis, Metrik, Konfigurationswerte und
  Umsetzung von `IssuerRejectionPort` in `blf-security` (Träger:
  [slice-745](done/slice-745-abweisungen-am-aussteller-erfassen-und-begrenzen.md)).
  `ISO-09`, `SEC-112` und `SEC-114` trägt slice-511, das Zählen der Mandantenverwaltung slice-510,
  `SEC-113` und `E2E-056` slice-512.
- Liest vor dem Bauen: `slice-017` M-13 zum Prüfwert der Urheber (`SPEC-402`).
  [Slice 300](done/slice-300-prozesszuweisung-und-entzug-geschuetzt-ausfuehren.md) belegt die getrennten Folgen
  der Abweisung für direkte Prozessbefehle (`SPEC-401` Nr. 3 e) (3), CO-008 R-12).
  Für `CauseSet` trägt die Aktivierung einen geprüften Urheber außerhalb `COMMAND` (CO-008 R-3).
  Die weiterführenden fachlichen Erzeugungs-, Vereinigungs- und Personenpfade aus Slice 052
  (`SPEC-348` Nr. 7) bleiben offen. Der erste Erzeuger von `unknown` setzt
  [Slice 354](open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md) voraus.
  [Slice 278](done/slice-278-produktive-prozessports-anbinden.md) liest `eventTypes` für `WAIT_FOR_EVENT`.
  Offen bleiben `StepInputs.trace` statt `decisionId`, die übrigen noch ungebundenen Teile von
  `ProcessDeclarations`, darunter `activities`, sowie `validFrom?` und `validTo?` von
  `ASSIGN_ROLE` (`SPEC-457`, `SPEC-401` Nr. 1). Der jeweilige Auslöser ist der Start des Slice, der das
  Feld liest. Der erste Schreiber des Gültigkeitsendes belegt atomar `RoleAssignmentChanged.v1.validTo?`
  (CO-008 R-44).
- aus `slice-055` weiter offen: die Prüfoperation des Audits bildet den kanonischen Inhalt mit der Lesart, dass
  leere Objekte und Listen in `before` und `after` auf jeder Tiefe samt Schlüssel entfallen (`SPEC-123` a) (2) und
  (4); `SPEC-314` Nr. 4 c) nennt sie nicht als optional), Trigger: Start des Slice, der `AuditVerifier` umsetzt;
  ebenso Zahlen über 2^53 und einzelne Surrogate in `CanonicalJson` (RFC 8785 gibt einen Doppelwert aus und verlangt
  Wohlgeformtheit; die Spezifikation nennt keine Obergrenze), und die Maskierung nach RFC 8785, die `Jcs`
  (Paketdateien) und `CanonicalJson` je für sich führen (Trigger: ein dritter Nutzer oder eine Änderung der
  Maskierung in einem von beiden).
- [slice-488](done/slice-488-budgets-unter-eins-als-installationsfehler-abweisen.md) belegt für
  `CO-008` R-46 den Installationsfehler bei einem Transaktionsbudget unter 1 (`SPEC-445`).
- [slice-244](done/slice-244-prozessstart-aus-rollenzuweisung.md) trägt aus `slice-071` die Instanzanlage.
  Der Auslöser `RoleAssignmentChanged.v1` startet sie mit passender wirksamer Definition
  (`CO-008` R-31b, `SPEC-005` Nr. 5, `SPEC-462` Nr. 2). Der feste Typ ist `identity`.
  Unzulässige Filter werden abgewiesen. Trigger: Die Kernwelle ist offen und Slice 071 liegt in `done/`.
  Als eigener Prüfpunkt aus Slice 071 bleibt die ungetypte Fehlform von
  `EventTrigger.of`; ohne Fall unter Mutation bleiben `subjectId ?: return` in `ProcessKernel.start` (äquivalent,
  solange jedes Ereignis des Wegs ein Objekt hat; Trigger wie oben) und die Lesart von `change` aus `payload` in
  `EventTrigger` (Trigger: Start des Slice, der eine Definition mit `change` im Auslöser in den Fall nimmt), und die
  Reihenfolge von `events.append` vor `recalculation.schedule` in `ObjectComponent` (Trigger: Start des Slice, der
  `RecalculationScheduler` testbar macht).
- aus `slice-139` weiter offen: Code weicht von der Spezifikation ab: `StepInputs.decisionId` statt
  `trace: DecisionTrace?`, `ProcessDeclarations` nur `commands`, `ProcessCommands` und `ProcessCommand` fehlen in
  `blf-api` (`SPEC-457`, `SPEC-401` Nr. 3), Trigger: Start des Slice im Prozesskern.
- aus `slice-145` weiter offen, je mit Trigger: `OutboxEventWriter` setzt `schemaVersion` von `ObjectChanged.v2` aus
  `SchemaSnapshot.version` (`SPEC-465` Nr. 1; `SchemaSnapshot` führt die Version, der Schreiber setzt sie nicht),
  Trigger: Start des Slice, der den `EventWriter` an die Typregistratur bindet; die Nutzung von
  `propertyDefinitions` in `RuleChecker`, `Evaluator` und den verbliebenen Verbrauchern (`SPEC-002`), die Bindung
  von `BusinessLogicRuntime.validate` an die Snapshot-Prüfung und von `findByAttribute` an die typisierte Suche aus
  dem Anschluss von `slice-266` sowie Berechnung, Vorschau und Baseline-Replay der erweiterten Objektwerte
  (`SPEC-386`, `SPEC-388`, `SPEC-403`; Anschlussstellen in `slice-266` §3), Trigger: Start des ersten Slice mit
  Laufzeitvalidierung bzw. einer Berechnung dieser Typen, der vorhandene öffentliche Objekteingang liegt in
  `wave-003-persistenz`; der Konstruktor `SchemaSnapshot(typeId, attributes)` ohne Version und die Sicht
  `attributes` entfallen nach Umstellung der letzten Aufrufer; der Mapper zwischen Typ und `properties` mit mehreren
  Sichten je Typ (`SPEC-253` Nr. 5 und Nr. 9), Trigger: Start des Slice, der die Anwendungsfälle der Objekte auf die
  Typregistratur stützt; die Prüfung der verlangten Typen je IAM-Modul in der Initialisierung (`SPEC-253` Nr. 11,
  `SPEC-428` Nr. 3 b), `TYPE_REGISTRATION_INVALID` mit `typeId` in `parameter` ), Träger:
  [slice-611](open/slice-611-verlangte-typen-der-iam-module-beim-start-pruefen.md).
- Die Fehlerform der Referenzinitialisierung bleibt aus dem Nachweis in §3 und §7 von
  [slice-351](done/wave-011-testabdeckung/slice-351-basiskomposition-der-referenzanwendung-abdecken.md) offen. Der
  Aufruf
  `FrameworkLifecycle.initialize` prüft das Bereinigungsintervall und die Gruppengröße nach `SPEC-428` Nr. 3 a)
  und Nr. 4. Bei einer Abweisung nennt `InitializationFailed.parameter` `EVENT_CAUSES_CLEANUP_INTERVAL` oder
  `EVENT_CAUSES_CLEANUP_BATCH_SIZE`, der Lebenszyklus kehrt nach `CREATED` zurück. Der Trigger ist der Start des
  Slice, der `FrameworkLifecycle` in `blf-engine` baut.
- aus `slice-149` weiter offen: `OBJECT_REFERENCED` bei ausgehenden Relationen (der Anwendungsfall entfernt sie
  vorher, `SPEC-440` Nr. 2 f)) und `RELATION_INVALID` bei fehlender Quelle (Sache des Anwendungsfalls, `SPEC-441`
  Nr. 4 c)), Trigger: Start des Slice, der `ObjectCommandPort` oder `ObjectQueryPort` umsetzt (`slice-181`; die
  Festlegung des Architects führt `slice-180` ).
- aus `slice-150` weiter offen: Zustellen und Wiederholen der Outbox, Abarbeiten der Aufträge und der Aktivierungen,
  Übernehmen des Trace-Kontexts und die Wirkung von `DISCARDED` im `RecalculationRunner`, Trigger: Start des Slice,
  der `RecalculationRunner` und die Zustellung der Outbox an die Ports bindet.
- aus `slice-162` weiter offen: die Abbildung von `RuleSeed.fails` und `HIDE` (Verbot für `attribute.read` ohne
  `attributeId` im Prüffall) auf eine Auswertung der Umsetzung, die Fixture setzt beide abstrakt, Trigger: Start von
  `slice-073`.
- aus `slice-196` weiter offen: `PSEUDONYM_QUERY_UNSUPPORTED` ohne Fall (der Port könnte ihn über `addressUse`
  `VALUE` oder `OTHER` auf einem pseudonymisierten Attribut auslösen, die Fixture führt kein solches Attribut und
  nicht die Berechtigung `pseudonym.query` samt Audit, `SPEC-238` Nr. 3), liest vor dem Bauen `slice-196` §3
  „Benannt statt gebaut“, Trigger: Start des ersten Slice, der die Gleichheitsauswahl über ein pseudonymisiertes
  Attribut in `blf-engine` oder `blf-security` umsetzt; er erweitert die Fixture um ein pseudonymisiertes Attribut
  und baut den Fall. Aus
  [`slice-193`](done/wave-002-ports/slice-193-luecken-der-policy-ports-architect-entscheid-danach-faelle.md):
  fehlender aktueller Signierschlüssel bei benötigtem Folgecursor liefert `POLICY_UNAVAILABLE` für die ganze Seite
  (`SPEC-387`). Trigger: Bau der produktiven Berechtigungsabfrage mit Cursor-Kodierung.
- aus [`slice-242`](done/wave-002-ports/slice-242-unbekannte-cursor-am-auditchainstore-abweisen.md):
  `AuditQueryPort` bildet `AuditCursorNotFound` hinter der Zugangsprüfung auf `SCHEMA_VALIDATION_FAILED` ab
  (`SPEC-481` Nr. 3); Trigger: Start des Slices für die Audit-Abfrage.
- Bei Anbindung der produktiven Verwahrung die widersprüchliche Festlegung aktiver Pseudonymschlüssel nach
  SPEC-236 Nr. 8 h) gegen getrennte, konsistente Instanzsichten prüfen. Befund aus
  [Slice 169][slice169].
- Aus dem Prüffall
  [`slice-173`](done/wave-002-ports/slice-173-luecken-der-einstiegs-ports-architect-entscheid-danach-faelle.md)
  : die kanonische Bytefolge von `previewDigest` nach `SPEC-403` gegen einen unabhängig berechneten SHA-256-Wert
  prüfen; Auslöser: produktive Vorschau von `UndeterminedValuePort`.
- am produktiven Anschluss von `UndeterminedValuePort` Initialisierung, weitere Mandantenzustände und unabhängige
  Policy-Leserechte an Objekt und Attribut belegen. In `E2E-054` beim Bestätigungspfad
  `CALCULATION_CONFIRMATION.actor` mit `issuer` und `principalId` des bestätigenden Principals prüfen (`slice-243`,
  `SPEC-403` Nr. 4 und `SPEC-123` ). Träger dieser und der vorigen Bedingung ist
  [slice-583](open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) (`wave-014-nachtraege-am-kern`).
- am produktiven Anschluss von `AllowlistPort` und `OperatorBindingPort` Initialisierung und Registrierung,
  Aktivierungen nach Schreibfehler, wirksame Quellen- und Zielläufe nach Änderung und konkurrierende Übernahme mit
  Versionsschutz belegen (`slice-198`, `SPEC-336`, `SPEC-357` ).
- aus [slice-329](done/wave-011-testabdeckung/slice-329-abdeckungsluecken-in-katalog-modell-und-iam-ports-schliessen.md)
  weiter
  offen: die Reihenfolge von Übernahme und Aktivierung desselben Mandanten (`SPEC-336` Nr. 5). Die Sperre `ordered` in
  `TenantAllowlist`, `PackageApprovals` und `RulePackageCatalog` hält sie; kein Fall läuft nebenläufig, und eine
  fehlende oder zu feine Sperre bleibt unter allen Fällen grün. Belegt wird: Eine Aktivierung, die während einer
  scheiternden Übernahme desselben Mandanten beginnt, wird mit `RULE_PACKAGE_NOT_APPROVED` abgewiesen, eine nach
  einer gelungenen gegen deren Stand geprüft. Mutationen: Sperre entfernt und je Aufruf neu angelegt; eine gröbere
  Sperre über mehrere Mandanten ist für die Reihenfolge äquivalent. Der Versionsschutz der konkurrierenden Übernahme
  (Zeile darüber) trägt diese Reihenfolge nicht. Träger ist
  [slice-743](done/slice-743-freigabeschluessel-der-installation-uebernehmen.md) mit Zelle I13; er ändert
  `ordered`.
- `PSEUDO-E2E-011` (`SPEC-242`) beim Bau der produktiven Kern-Pseudonymisierung: Provider-/Tresorausfall, fehlender
  aktiver Schlüssel und Siegelungsgrenze prüfen, mit unverändertem Objekt, Tresor und Outbox, neutraler Antwort und
  Log ohne Klartext sowie erfolgreicher Wiederholung nach Wiederherstellung (`slice-225`).
- [slice-273](done/slice-273-audit-verifier-und-kanonische-governance.md) bindet den AuditVerifier und die
  kanonische Governance-Hashform (CO-004 Teil 4b).
- aus `slice-785` weiter offen: Hängt ein `MutationParticipant` sein Audit in `applied` an, hält er den Kettenkopf vor
  den Sperren der Teilnehmer nach ihm (`SPEC-386` Nr. 6, `SPEC-440` Nr. 5 n)). Ein Zyklus mit einer Transaktion eines
  weiteren Moduls bleibt möglich; PostgreSQL bricht eine Seite ab, sie wiederholt, verloren geht nichts. Vorschlag des
  [Reviews](../../reviews/2026-12-25-slice-785-review.md) (F-1): `applied` gibt die Ereignisse zurück. Trigger: Der
  Architect entscheidet, spätestens vor dem Start des Slice, der neben der Provisionierung einen zweiten Teilnehmer
  bindet. Ebenso offen (F-6): Hält eine lange Transaktion den Rechtezähler eines Mandanten ausschließlich, wartet
  `runDue` über alle Mandanten dort ohne Zeitgrenze. Trigger: Der Betrieb meldet solche Wartezeiten.

### Sichtung des Beobachtungs-Registers

Die offenen Beobachtungen mit Bezug zum Kern bleiben in den Slice-Planungen sichtbar. Bei der Eröffnung erreicht
keine offene Beobachtung die Schwelle für einen eigenen Slice.

| Beobachtung                                                                                                           | Planungsbezug                                                              |
| --------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------- |
| [Urheber über offene Verarbeitungsketten](observations/BEO-ALL/urheberregeln-oeffnen-ketten/state.md)                 | Urheber über Relationspfade, produktiver Nachrichteneingang und Nachholen. |
| [Verhalten im gesamten Durchstich](observations/BEO-ALL/verhalten-erst-im-ganzen-weg/state.md)                        | Rollenvergabe und Rollenentzug im gemeinsamen Wellenlauf.                  |
| [Mittel des Aufrufers](observations/BEO-ALL/mittel-des-aufrufers-der-faelle-ohne-spezifikation/state.md)              | Vertragsfälle von Slice 153 und Slice 168.                                 |
| [Eingabeprüfung und Berechtigung](observations/BEO-ALL/eingabepruefung-vor-berechtigung/state.md)                     | Produktive Prozessports, Rückführung und Pseudonymisierung.                |
| [Adapterfehler und technischer Vertrag](observations/BEO-ALL/ausnahme-des-adapters-ausserhalb-der-abbildung/state.md) | AuditVerifier und produktive Audit-Abfrage.                                |

## 5. Abhängigkeiten

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Roadmap-Struktur: fünf Abschnitte.

- Die offenen Slices stehen in §4 oben, in der Reihenfolge ihrer Abarbeitung. Wessen Vorgänger in `done/` liegen, darf
  vorgezogen werden; maßgeblich ist die Startbedingung in §4 des jeweiligen Plans.
  Slice 303 kann vor oder nach slice-615 und slice-635 starten. Slice 635 setzt slice-615 voraus.
  Slice 304 wartet auf slice-303, slice-615, slice-704, slice-796 und slice-797.
- Wave 003 liefert Persistenz, Objekt- und Relationsspeicher sowie die Speicherbelege für Audit und Aufträge.
- Die produktiven Ports aus Slice 277 und 278 gehen Slice 153 voraus. Die Rückführung aus Slice 279
  und die Läufe aus Slice 739 und 740 gehen Slice 168 voraus; Slice 739 folgt Slice 280 und 632, Slice 740 folgt Slice
  739.
- Wave 005 baut auf dem Kern auf. Wave 007 belegt die gemeinsame Komposition mit den weiteren Adaptern.
- Slice 281 liefert skalare Pfade für Slice 282. Der lokale Attributpfad kann vorhandene Relationen verwenden.
  Öffentliche Relationsänderungen und der Löschpfad folgen auf Slice 287 und Slice 181.
- Slice 285 belegt die Mehrfachpfade.
- Slice 298 liefert Principal- und Ruhenssicht. Slice 299 verwendet sie für die produktiven Access-Quellen.
  Slice 301 bindet die Wächter und Teilnehmer am Identity-Objektpfad. Zusammen mit der lesenden Policy
  aus Slice 294 sind die drei Slices Voraussetzungen für Slice 291.
  Slice 300 bindet die Zuweisungsschranke und den Entzug an dessen
  Rechtevergleich. Slice 073 führt anschließend, nach slice-296, den Rollenweg in PostgreSQL unter der ausgelieferten
  Policy; [slice-768](done/slice-768-nachholen-nach-verspaetetem-ereignis-am-kern-belegen.md)
  folgt ihm. Den Weg bis Keycloak unter der Policy trägt
  [slice-769](open/slice-769-feste-zuteilung-entfernen-und-keycloak-weg-unter-der-policy-fahren.md) in
  `wave-017-natives-image`, weil er `account` braucht; der Closure-Trigger verlangt Rolle und Entzug in Keycloak, nicht
  die Policy auf diesem Weg.
- Slice 321 bindet Löschen und Relationsbefehle an den Rechtevergleich aus Slice 291 und geht Slice 073 voraus.
  Slice 322 belegt auf Slice 291 und Slice 321 die übrigen Quellen eigener Vorteile.
  [slice-370](done/slice-370-person-einer-dienstidentitaet-ohne-wirksame-verantwortung-belegen.md) folgt auf
  Slice 322
  und belegt die Person einer Dienstidentität ohne wirksame Verantwortung. Slice 326 folgt auf Slice 291, Slice 323
  auf Slice 291 und Slice 300.
  [slice-379](done/slice-379-ausgangswert-eines-neuberechnungsvermerks-in-seiner-form-fuehren.md)
  folgt auf Slice 326.
- Die Aufwandsgrenze beim Löschen vieler Relationen aus Slice 321 misst der für `wave-005-iam` vorgesehene
  [slice-359](open/slice-359-aufwandsgrenze-bei-grossen-aenderungen-ohne-vorteil-messen.md), spätestens beim Start von
  `wave-005-iam`.
- Die Bau-Träger der Urheber-Entscheidungen aus
  [slice-558](done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) laufen in Folge:
  [slice-061](done/slice-061-urheber-ueber-relationspfade-und-andere-ausloeser.md) (Träger und Einrichtung) →
  [slice-315](done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) (W4-Wiederanwendung vor READY,
  Einzelschreiber und Link-Unterbau) →
  [slice-566](done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) (Lesungen des Schritts;
  beide
  [ADR-0125](../adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md)) →
  [slice-561](done/slice-561-angebotslage-und-staende-der-waechter-bauen.md)
  (Angebotslage als Stand und Stände der Wächter im Prozessbefehl nach
  [ADR-0130](../adr/0130-bedingungen-eines-prozessbefehls-ausserhalb-der-staende.md)) →
  [slice-563](done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md) (nach
  [slice-315](done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md)) →
  [slice-562](done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md)
  ([ADR-0131](../adr/0131-bestaetigung-von-staenden-mit-unbekannten-urhebern.md)).
  Slice-562 startet mit dem Aufbau für den Speichervertrag aus §3 A. Nach bestätigter Übergabe des auf
  `main` integrierten Stands von 648 und 316 kann er nach §4 Speicher und Prozesslesung neben 304 bauen.
  Die von 304 belegten Pfade und Deskriptoren bleiben bis zu dessen Übergabe gesperrt. §3 C führt die
  Nachweise zusammen. Die Integration auf `main` folgt 648 → 316 → 304 → 562.
  [slice-564](done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md)
  ([ADR-0132](../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 3 und 7) geht
  slice-315 und [slice-560](done/slice-560-austragen-eines-moduls-gegen-laufende-prozesse-sperren.md) voraus.
  [slice-572](done/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md)
  folgt auf die Closure von 564 und
  560 und die Annahme der Folgeentscheidung zum Austragen. Der Bau belegt den externen Vertrag, die geschützten
  Schreibwege und die Austragung am installierten Stand.
  Nach 772 und 316 darf 572 gemäß §4 seines Plans allein die Hülle um die Transaktion und die Fälle aus
  §3 A vorziehen. B setzt die bestätigte Übergabe der auf `main` integrierten Stände von 304, 562
  und 699 voraus. Die Basiskomposition bleibt bis zur Integration von 572 für 799 gesperrt.
  Die Integration folgt 304 → 562 → 699 → 572 → 799.
  564 liefert den Modulentscheid für den Löschlauf. 315 belegt bei offenem Löschprotokolleintrag die erfolgreiche
  Wiederanwendung, bevor die Initialisierung `READY` erreicht.
  [slice-510](open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md)
  belegt dessen produktiven Aufruf im fälligen Worker, beide Endausgänge sowie WARN und Metrik in W005.
  slice-315 trägt [ADR-0129](../adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md). Nr. 5
  und 6 der ADR zu slice-564 trägt
  [slice-565](open/slice-565-bindung-beim-einschraenkungsprotokoll-und-wiederanwenden-als-unknown-bauen.md) in
  `wave-005-iam`, weil er das Einschränkungsprotokoll aus slice-534 voraussetzt.
- Für den Befehlsweg, der die Kandidatenwahl nach SPEC-401 Nr. 4 erreicht, liefern slice-543 bis slice-545 die
  produktive Standwahl. Die abschließende Prüfung verfolgt bis zum Ziel dieselbe persistierte Rollenzuweisung.
- Die Standwahl ist aus slice-057 zerlegt und läuft in Folge: slice-057 (Felder der Instanz, `start_key`, R-15) →
  slice-543 (Standwahl ohne Eigenänderungen, R-16) → slice-544 (Wegwechsel, K-1) → slice-545 (Eigenänderungen, K-2).
  slice-545 startet zusätzlich erst nach slice-528, dessen Frage d) zu `fieldDependencies` er als Eingang nimmt.
  Landet slice-528 vor slice-545, endet ein späterer Befehl derselben Instanz nach einer eigenen Schreibung am
  auslösenden Objekt bis dahin nach SPEC-401 Nr. 4 g).
- [slice-555](done/slice-555-folgeinstanz-je-elterninstanz-und-ausloeseereignis-bauen.md) trägt die
  Folgepflichten
  von [ADR-0122](../adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) und startet, wenn die ADR auf
  `Accepted` steht, slice-544 in `done/` liegt und gemergt ist und kein Slice in `in-progress/`
  `ProcessCommandStep.kt` ändert; der Architect entscheidet zuerst die Kollisionsregel des Upgrades.
- [slice-380](done/slice-380-objekt-und-relationsbefehle-eines-prozesses-anbinden.md) folgt auf Slice 323 und
  bindet
  die Relationsbefehle eines Prozesses an die Objektkomponente.
  [slice-528](done/slice-528-objektbefehle-eines-prozesses-anbinden.md) folgt auf slice-380; der Architect
  entscheidet dort zuerst Form, Typen und Auswertung von `properties`, dann bindet der Slice `CREATE_OBJECT` und
  `UPDATE_OBJECT`. [slice-530](open/slice-530-ausloesende-eintraege-nach-rolle-in-beiden-pfaden-waehlen.md) gehört zu
  `wave-005-iam`: Er startet mit dem ersten Slice, der in einem Hauptquelltext `onlyBy` setzt, und Kandidat ist neben
  [slice-324](open/slice-324-aktivierung-mit-zwei-unterzeichnenden-belegen.md) der Antragsweg dieser Welle.
  [slice-531](done/slice-531-stand-und-code-fremder-ausnahmen-an-den-fangstellen-ausserhalb-des-ladens.md) folgt
  auf slice-376 und startet, wenn slice-376 in `done/` liegt und slice-454 nicht in `in-progress/`. Er schließt die
  Klasse „Code einer fremden Ausnahme übernommen“ an den Fangstellen außerhalb des Ladens in Katalog, Engine und
  Autorisierungsschritt, je Stelle mit Fall und Mutation.
  [slice-550](done/slice-550-vorgang-der-ladeabweisungen-im-prozesspfad-oeffnen.md) folgt auf slice-531 und
  startet,
  wenn slice-531 in `done/` liegt und slice-530 nicht in `in-progress/`; beide ändern `ProcessKernel`. Er öffnet den
  Vorgang der Ladeabweisungen im Prozesspfad, nimmt einer fremden Ladeabweisung aus einem Befehl den Stand und macht
  die Bindung des Vermerks an den Faden prüfbar.
  [slice-381](done/slice-381-personen-des-ausloesenden-urhebers-an-der-zuweisungsschranke-belegen.md) folgt auf
  Slice 323 und belegt die Personen des auslösenden Urhebers an der Zuweisungsschranke aus Slice 300.
- **Vorrang:** Sobald slice-331 aus `wave-011-testabdeckung` in `done/` liegt, ist
  [slice-391](done/slice-391-auswertung-der-bedingungen-im-aenderungsvergleich-angleichen.md) der nächste zu
  startende Slice dieser Welle. Der Wächter gegen Änderungen zu eigenen Gunsten erkennt den Wegfall eines Verbots nicht,
  das vorher wegen eines fehlenden Werts unbekannt war, und lässt die Änderung zu (Code-Review von slice-331, F-1). Bis
  dahin hält der Vorrang keinen anderen Slice an. slice-391 geht slice-364, slice-365, slice-366 und
  slice-375 voraus, die `ModelEvaluation` ändern und den Gleichlauf mit dem Vergleich nach seiner Frage 1 tragen,
  slice-377, der die Relationsauswertung in `blf-policy` ändert, und slice-073, der den Rollenweg über die Policy führt.
- [slice-551](done/slice-551-selbsttest-des-keycloak-connectors-bauen.md) startet, wenn
  [slice-549](done/slice-549-form-des-keycloak-realms-festlegen.md) in `done/` liegt und gemergt ist. Er baut
  den Selbsttest des Keycloak-Connectors nach `SPEC-220` Nr. 9 für `readState` und `apply`, auf den `SPEC-220`
  Nr. 1 c) (2) und `THR-020` die Begrenzung der Wirkung stützen; `listAccounts` ruft ihn in
  [slice-510](open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md).
- Slice 284 nutzt die Betroffenen-Suche aus Slice 282. Slice 286 schützt die von Slice 283 angelegten Aufgaben.
- Slice 292 bindet die Textursache von Aktivierungsaufträgen und das neutrale Upgrade vor Slice 283.
- Slice 295 liefert den Versionsherkunftsvertrag für slice-543 und slice-545. Die K-Fälle aus slice-544 und
  slice-545 nutzen den Schritt- und Warteereignispfad aus Slice 278. slice-545 schließt die Standwahl am auslösenden
  Objekt ab; danach startet Slice 061.
- Slice 278 liefert den Dispatcher für den Abbruchpfad aus Slice 289. Beide gehen der Ereignisausgabe in Slice 296
  und der laufenden Activity mit Abbruchnachweis in Slice 297 voraus.
- Vorrang haben nach der Entscheidung des Operators 545 und 564. Die Rückführungs- und Wiederaufnahmegründe
  stehen in §4 der jeweiligen Pläne. 545 übernimmt die ersten gemeinsamen Schreibpfade; 564 übernimmt
  nach deren abgestimmter Freigabe und seinem eigenen bestätigten Starttrigger. Ihr fachlich disjunkter
  Arbeitsumfang kann nach dem Schreibpfadabgleich parallel bearbeitet werden. Parallel klären Architect und
  Verifier die noch ausstehenden Nachweise von 289. Für dessen Wiederaufnahme des Implementer-Laufs gelten
  der vorhandene Starttrigger und die verfügbare Schreibpfadzuordnung. Gemeinsame Schreibvorgänge führt jeweils
  genau der Lauf aus, dem die Pfade zum betreffenden Zeitpunkt zugeordnet sind.
  545 bearbeitet die Evaluator- und Herkunfts-/Prozesspfade seines §3, 564 die Modulverzeichnis-, Manifestport-,
  zugehörigen Adapter- und Initialisierungspfade seines §3. Der Dateiabgleich bestimmt die tatsächlich disjunkten
  Schreiborte; je Datei und Zweig schreibt jeweils ein Implementer-Lauf. Nach bestätigtem Starttrigger kann 564
  mit seinen disjunkten Pfaden beginnen. Gemeinsame Norm-, Inventar- und Zusammenschaltungsänderungen der beiden
  Zweige erfolgen nach Übergabe der betreffenden Schreibpfade; eine noch ausstehende Closure hält freigegebene
  disjunkte Arbeit nicht an. 289 bearbeitet seine lokalen Zustands-, Sperr- und Installerverträge sowie die
  zugehörige Strukturfitness auf den nach Dateiabgleich freigegebenen Pfaden. Die gemeinsame Prozesskomposition
  und die gemeinsamen Kernpfade übernimmt der jeweilige Lauf nach der abgestimmten Schreibübergabe.
  Gemeinsame Schreibpfade sind insbesondere `ProcessKernel.kt`, `tools/repo/ports/signaturstand.txt`,
  `Basiskomposition.kt`, `BlfModelComposition.kt`, die referenzanwendungsgebundenen Aktivierungs-Durchstiche,
  die gemeinsam betroffenen DDL-Paare unter `blf-persistence-postgresql/src/integration/fixtures/ddl/`
  (insbesondere `referenzschema/schema.yaml` und `referenzschema/schema.sql`) sowie Sensoren, Abdeckungsmatrix
  und Stempel. Dazu gehören die gemeinsamen Spezifikations- und ADR-Indexdateien, die in beiden
  wiederaufzunehmenden Zweigen angenommene Entscheidung zur speichergebundenen Kompositionsprobe,
  die Referenz-Buildform sowie die gemeinsamen Persistenz- und Architekturprüfungen. Vor jeder Übergabe stimmen die
  Verantwortlichen die gemeinsamen Pfade einschließlich ihrer Plan- und Normänderungen vor dem Schreiben ab.
  Die noch nicht abgeschlossenen Zweige und deren Arbeitsbäume bleiben erhalten; die Wiederaufnahme verwendet
  diese Zweige nach dem Anspruch auf dem Hauptzweig. Die nach ihrer jeweiligen Closure integrierbaren
  Lieferstände gehen nacheinander auf den Hauptzweig. Vor Integration übernimmt der fortsetzende Lauf den
  aktuellen Hauptzweigstand und erzeugt die gemeinsam betroffenen DDL-Paare regulär aus den Moduldeklarationen
  des kombinierten Stands; die Portsignaturdatei folgt den kombinierten Ports. Die Verifikation beurteilt
  betroffene Aussagen, vorgeschriebene Messung und Closure-Läufe auf dem jeweiligen kombinierten Stand.
  Vorhandene Befunde und Messungen behalten ihren Prüfstand.
- Slice 174 (`wave-014-nachtraege-am-kern`) klärt den Grenzfall beim manuellen Verwerfen.
- [slice-578](done/slice-578-restore-angabe-bei-der-initialisierung-im-audit-erfassen.md) ergänzt den
  Wiederanlauf aus
  slice-315 um die Restore-Angabe im Audit und startet nach slice-315. Er wartet auf keinen weiteren Slice dieser Welle;
  Slices aus `wave-005-iam`, `wave-014-nachtraege-am-kern` und `wave-016-fachdomaenenunabhaengiges-blf` setzen ihn
  voraus.
- [slice-529](open/slice-529-zeitzone-der-installation-lesen-und-bei-der-initialisierung-erfassen.md) gehört zu
  `wave-005-iam`, weil er nach slice-510 startet;
  [slice-436](open/slice-436-grenze-feld-ohne-felder-beim-ausstehenden-entzug-festlegen.md)
  gehört zu `wave-006-adapter`, weil er nach slice-554 startet.
- **Einsortierung nach slice-558** ([Bericht](../../reviews/2026-12-19-slice-558-einordnung-wave-004.md)). Die Stränge
  laufen je in Folge; ein Strang hält einen anderen nicht an, außer wo eine Datei geteilt ist (Ort: §3 der Pläne).
  - `blf-policy` und `blf-model`: slice-365 (nach slice-391 und slice-362) → slice-375 → slice-377 → slice-366; dieser
    ändert keinen Hauptcode und darf neben slice-296, slice-280 und slice-434 laufen.
  - `Basiskomposition.kt`: [slice-280](done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) (sein
    letzter Schritt) → [slice-073](done/slice-073-ausgelieferte-policy-statt-fester-zuteilung.md) →
    [slice-615](done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) →
    [slice-316](done/slice-316-explizite-archivabschaltung-anbinden.md) →
    [slice-304](done/slice-304-regelabhaengigkeiten-aus-dem-katalog-lesen.md) →
    [slice-572](done/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) §3 B nach der Übergabe
    aus 304, 562 und 699. slice-073 und slice-615 dürfen
    tauschen. slice-296 liegt vor allen auf `main`.
  - `ProcessKernel.kt`: slice-296 →
    [slice-775](done/slice-775-gestoerten-mandanten-im-prozess-worker-ueberspringen.md)
    → slice-642, slice-648, slice-699, slice-774 und slice-767. Daneben slice-775, slice-434 und slice-280 →
    [slice-777](done/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md)
    (die übrigen Läufe);
    darauf wartet keiner der anderen.
  - Activities: [slice-776](done/slice-776-driving-ports-im-kontext-einer-activity-sperren.md),
    nach slice-775 und
    slice-434, nicht neben slice-777, → [slice-297](open/slice-297-registrierte-prozess-activities-ausfuehren.md),
    dieser auch nach slice-296, slice-767 und
    [slice-784](done/slice-784-faeden-abschalten-und-mandantensperre-im-prozess-worker.md), →
    [slice-780](open/slice-780-eingaben-einer-activity-auf-der-ereignisgrundlage.md), dieser auch nach slice-641;
    die Texte zu `SPEC-401` Nr. 4 a) (5) „Activity“ und (8) stehen auf `main`; slice-297 →
    [slice-781](open/slice-781-import-von-driving-ports-in-activity-modulen-abweisen.md). slice-784
    folgt auf slice-775 und wartet sonst auf keinen Slice. An `ProcessKernel.kt` arbeitet nur ein Lauf.
    776 ist abgeschlossen: Jede ändernde Operation eines Driving Ports weist einen Aufruf aus einer Activity ab. 297
    wartet noch auf slice-767 und auf freie Prozess- und Engine-Pfade, 781 auf 297.
  - Prüfung der Prozessübergänge: slice-775 →
    [slice-804](done/slice-804-gehaltene-koerper-ohne-treffer-in-process-proof-check-melden.md) →
    [slice-806](done/slice-806-decideforauthorization-in-process-proof-check-halten.md), dieser nicht neben
    slice-642, slice-743 oder slice-784, weil alle `soll.tsv` ändern.
  - Kette der Installation im Audit:
    [slice-807](done/slice-807-fremde-installation-in-der-audit-kette-abweisen-und-belegen.md) →
    [slice-808](done/slice-808-fremde-und-verdeckte-zeilen-in-der-audit-pruefung-melden.md) →
    [slice-809](done/slice-809-audit-daten-ohne-mandantensatz-melden.md).
    Der Nutzer hat den Bau von slice-808 nach slice-807 freigegeben. O1 belegt `SEC-13` (l) für slice-766.
    Meldet die Prüfung trotz lesbarer Mandantensätze reproduzierbar Exit 2, prüft die Welle den Fehlerfang
    um den Registerzugriff. Zeigt der Abfrageplan von `chainTenantIds` einen vollständigen Lauf über die Ereignisse,
    prüft die Welle die Verteilung der Kennungen und die Indexzugriffe. slice-807 läuft nicht neben slice-745,
    slice-637, slice-699 oder slice-608, weil sie dieselben Tests oder Doubles ändern; eine Reihenfolge verlangt das
    nicht.
  - Sperrfolge der Provisionierung:
    [slice-785](done/slice-785-provisionierungsauftraege-in-der-festgelegten-sperrfolge-bearbeiten.md) →
    [slice-788](done/slice-788-mandantensperre-waehrend-eines-provisionierungsauftrags-beachten.md),
    dieser auch nach
    der Freigabe von Lastenheft 0.136.0. Beide vor slice-660 (`wave-016-fachdomaenenunabhaengiges-blf`) und nicht neben
    slice-777, slice-785 möglichst davor; slice-297 wartet auf keinen von beiden.
  - Module austragen: slice-296 →
    [slice-771](done/slice-771-herkunft-der-modultabellen-im-installationsstand-nachweisen.md) →
    [slice-772](done/slice-772-moduleusestore-mit-vertragsfall-und-postgresql-adapter-bauen.md) →
    [slice-572](done/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md),
    dieser auch nach slice-316. Die
    ersten zwei ändern `Basiskomposition.kt` nicht; slice-771 erzeugt seine DDL-Stände erst nach dem Merge von
    slice-280.
  - Regelausdrücke: [slice-528](done/slice-528-objektbefehle-eines-prozesses-anbinden.md) → slice-308.
    Nach der Integration von 564 kann 308 disjunkten Produktionscode im eigenen Arbeitsbaum umsetzen und
    die Nachweise vorbereiten. Der Startabgleich und die Meldung neuer Abnahmeforderungen stehen in 308 §4.
    377 und 545 schließen auf ihren Lieferständen ab und gehen vor 308 nach `main`. Auf ihrer integrierten
    Fassung ergänzt 308 die Fälle gemeinsam mit den Sensorzeilen. Handlernachweis, Prüfung der betroffenen
    Aussagen und Läufe auf dem gemeinsamen Stand folgen 308 §5.
  - Urheber: slice-545 → slice-061 → slice-315 → slice-566 → slice-561 → slice-563 → slice-562 (Kette oben);
    slice-561 auch nach slice-434 und nach slice-280; dieser erzeugt dieselben DDL-Stände.
  - Objektpfade der Engine: slice-528, slice-545 und slice-061 → slice-434 → slice-561 → slice-568 und slice-642 →
    slice-822 → slice-569 → slice-826;
    slice-434 und slice-561 nacheinander, weil beide die Prozessbefehle und die Validierungen der Engine ändern;
    slice-434 darf neben slice-296 laufen. 568 ist abgeschlossen: Eine unbekannte Antwort der
    Rechteprüfung wirkt wie eine nicht erreichbare Policy, und der `ObjectWriter` nimmt mehrere Handelnde an.
    [slice-825](in-progress/slice-825-datenbankfehler-beim-lesen-der-rechtepruefung-weitergeben.md) folgt auf
    568, 642 und die Prüfung durch den Architect (alle erfüllt). Danach folgt
    [slice-833](open/slice-833-ausnahmen-an-den-ports-des-kerns-vollstaendig-einordnen.md), der den Datenbankfehler
    schon eingestuft braucht, dann slice-774, danach
    [slice-837](open/slice-837-pruefung-nach-dem-letzten-versuch.md) und zuletzt slice-569. Nach 833 folgt auch
    [slice-835](open/slice-835-uebernahmen-arbeitsfaeden-und-start-nach-jeder-ausnahme-beenden.md), der neben 774
    und 837 laufen kann und ebenfalls vor 569 liegt. 825 teilt `RelationExpressionReads.kt` mit 569
    und die Speicher der Neuberechnung mit 774; 833, 774 und 837 teilen `RecalculationRunner.kt`.
    [slice-829](in-progress/slice-829-beschaedigtes-regelpaket-durch-neuen-stand-ersetzen.md) ändert `blf-catalog`
    und wartet auf keinen Slice; 642, nach dem er schließt, ist abgeschlossen.
    Ihm folgt [slice-834](open/slice-834-freigabenachweis-im-audit-jedes-regelpakets-fuehren.md), der dieselbe Datei
    ändert. Er geht vor 709, 626 und 748 (`wave-014-nachtraege-am-kern`) und 712 (`wave-005-iam`).
    [slice-822](open/slice-822-pruefung-am-lesbaren-bestand-und-vorhanden-allein-unter-dem-genannten-typ.md) folgt auf
    568 und 642 (beide erfüllt), weil alle drei den Hauptquelltext von `blf-engine` ändern; er läuft nicht neben 569.
    Mit [slice-832](in-progress/slice-832-gespeicherte-form-am-waechter-des-objektports.md)
    teilt er `ObjectComponent.kt`;
    beide laufen nacheinander, die Folge ist frei. Beide gehen vor 569.
    [slice-826](open/slice-826-leserecht-des-moduls-an-ausgeschlossenen-relationsarten.md) folgt auf 822 und 569 und
    läuft neben keinem Slice, der `blf-engine` ändert. Er wartet auf eine Folge-ADR samt Spezifikation und auf die
    Freigabe zum Bau.
    [slice-820](done/slice-820-attributfragen-an-jede-policy-und-leserecht-vor-dem-aendern.md)
    ist abgeschlossen: Der Kern fragt jede Policy je Attribut und verlangt das Leserecht vor dem Ändern. 568 und
    642 haben diesen Stand übernommen.
    [slice-762](done/slice-762-fremde-zeilen-in-der-policy-verwerfen.md) ändert allein `blf-policy` und wartet
    auf keinen Slice. Nach slice-434 folgt
    [slice-783](done/slice-783-fremde-zeilen-in-der-neuberechnung-verwerfen.md), an `blf-engine` nicht neben
    slice-642, slice-774 oder slice-777.
    [slice-791](done/slice-791-fremde-zeilen-ausserhalb-der-engine-verwerfen.md)
    ist abgeschlossen: Die Prüfung der Speicherantworten liegt in `blf-model`, Prozess und Sicherheit lesen darüber.
    Darauf folgt [slice-794](open/slice-794-fremde-zeilen-in-den-iam-modulen-verwerfen.md), nicht neben slice-785
    oder slice-788.
  - Unbekannte Urheber in der Neuberechnung: slice-315 und slice-571 →
    [slice-582](done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md). Er führt
    `unknown` in `RightsChange` ein;
    [slice-354](open/slice-354-entziehende-prozessbefehle-mit-unbekannten-urhebern-begrenzen.md) folgt ihm. An
    `blf-engine` läuft er nicht neben slice-568 oder slice-569.
  - Pseudonymisierte Attribute in Regeln ([ADR-0163](../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md)):
    slice-566 →
    [slice-614](done/slice-614-unzulaessige-verwendung-pseudonymisierter-attribute-in-regeln-abweisen.md);
    slice-566 → [slice-630](done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) →
    [slice-631](done/slice-631-gleichheitsformen-je-wert-ueber-die-lesesicht-lesen.md);
    [slice-634](done/slice-634-quelle-der-gleichheitsformen-beim-start-verlangen.md) und
    [slice-633](done/slice-633-prozessschritt-bei-ausfall-der-schluesselverwaltung-ohne-versuch-wiederholen.md)
    nach
    slice-566, slice-633 außerdem nach slice-650. slice-614, slice-631 und slice-634 →
    [slice-615](done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md) →
    [slice-704](done/slice-704-validierungen-ueber-gleichheitsformen-vergleichen.md) (Validierungen mit diesem
    Vergleich), dieser auch nach slice-302 und slice-696. slice-615 und slice-633 →
    [slice-635](done/slice-635-pseudonymisierte-werte-im-prozessschritt-vergleichen.md). slice-296, slice-775 und
    slice-434 → slice-303;
    slice-434 → [slice-789](done/slice-789-staende-der-vorschau-und-des-modells-im-audit-nennen.md);
    beide warten nicht aufeinander, slice-615 und slice-635 sind keine Vorgänger. Für slice-303 und slice-787
    gilt die Aufteilung in §§3 und 4 beider Pläne. Der später integrierende Slice belegt R3/O6 auf dem gemeinsamen
    Stand vor der Übernahme in `main`. slice-704 und slice-635 dürfen nach
    slice-615 nebeneinander laufen, slice-704 nicht neben slice-561; der Bau beider ist nach slice-615 und slice-434
    freigegeben. Neben slice-563 und slice-738 gilt für slice-704 der abgegrenzte Schnitt in §§3 und 4 seines
    Plans. Der jeweils spätere Lauf belegt die Zusammenführung vor dem Merge nach `main`.
    [slice-632](done/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md) folgt slice-630 und
    liegt vor slice-739.
    [slice-636](done/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) folgt
    slice-317, slice-302, slice-696, slice-704, slice-635 und slice-739. slice-304 folgt slice-704, slice-796 und
    slice-797. Schlüsselwechsel: slice-280 und slice-632 → slice-739 → slice-740, dieser vor slice-795 und slice-524.
    slice-279 → slice-168 →
    [slice-795](done/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md),
    dieser auch nach slice-739. slice-168 startet erst, wenn der Text zum Umfang einer Freigabe (`SPEC-239` Nr. 3 b),
    `SEC-24` (d)) auf `main` liegt. [slice-279](done/slice-279-produktive-rueckfuehrung-anbinden.md)
    folgt slice-280.
    slice-280 geht nach slice-735 und slice-296 auf `main`, die Bindung an die Antwort zu `total` ist erfüllt
    (`SPEC-241` Nr. 2 e)). Für die Vernichtung gilt die
    [Betriebsanleitung](../../user/pseudonymisierung.md#einen-schlüssel-wechseln-oder-vernichten).
    slice-316 ist kein Vorgänger, slice-317 nur über slice-650 für slice-633
    und slice-635; an `Basiskomposition.kt` gleicht ab, wer als Zweiter nach `main` geht. slice-615 startet, wenn
    slice-735 und slice-296 auf `main` liegen: gemeinsam sind `Basiskomposition.kt` und `soll.tsv`, mit slice-296 auch
    `RuleChecker.kt`. Planreview bestanden; der Nutzer hat den Bau am 2026-12-24 freigegeben.
  - Ergebnis eigener Schreibungen auf O
    ([ADR-0164](../adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md)):
    [slice-639](done/slice-639-gemeinsamer-lesestand-beider-kandidaten.md) und
    [slice-640](done/slice-640-ergebnisliste-der-ereignisgrundlage-speichern.md), beide ohne offenen Vorgänger, →
    [slice-617](done/slice-617-wirkung-einer-eigenschreibung-auf-o-im-beleg-festhalten.md). Danach
    [slice-651](done/slice-651-entzug-aus-dem-stand-des-ereignisses-bei-unbestimmtem-attribut.md)
    ([ADR-0167](../adr/0167-ende-des-wartens-bei-fremder-aenderung.md)), dann nebeneinander:
    slice-651, slice-633 und slice-582 →
    [slice-642](done/slice-642-urheber-ueber-berechnete-attribute-zaehlen.md),
    dieser auch nach slice-296 und slice-434. 642 ist abgeschlossen: Urheber zählen auch über berechnete Attribute,
    eine offene Position geht einem Auswertungsfehler vor, und eine Neuberechnung ohne Versuch ist sichtbar.
    Darauf folgt
    [slice-774](open/slice-774-letzten-ausgang-am-neuberechnungsauftrag-speichern.md), dieser auch nach slice-280,
    slice-825 und slice-833, →
    [slice-767](open/slice-767-neuberechnung-vor-der-standwahl-abwarten.md); slice-617, slice-296 und slice-775 →
    [slice-641](done/slice-641-offene-positionen-auf-der-ereignisgrundlage.md) →
    [slice-648](done/slice-648-entzug-im-zweifel.md), dieser auch nach slice-651.
    slice-648, slice-642 und slice-767 →
    [slice-790](open/slice-790-entzug-im-zweifel-neben-einem-unbestimmten-attribut.md), dieser vor slice-643. slice-641
    und slice-635 → [slice-787](done/slice-787-pseudonymisierte-werte-auf-der-ereignisgrundlage.md); slice-648,
    slice-699 und slice-780 warten nicht darauf. Die letzten Teile liegen in
    `wave-014-nachtraege-am-kern`: [slice-643](open/slice-643-berechnete-attribute-auf-der-ereignisgrundlage.md) braucht
    die Quellmengen aus slice-581, [slice-653](open/slice-653-stand-je-eigener-schreibung-an-der-instanz-festhalten.md)
    folgt auf slice-641 und slice-780, [slice-652](open/slice-652-warten-auf-die-aufgabe-eines-vermerks-mit-frist.md)
    braucht ihn und die Aufgaben der Vermerke aus slice-627, und
    [slice-773](open/slice-773-warten-ueber-zwischenwerte-mit-frist.md) (Zwischenwerte) folgt ihm.
  - Tresorlesung mit Sperre: slice-582 →
    [slice-638](done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) → slice-317 und slice-740.
    slice-317 → [slice-650](done/slice-650-pseudonymisierte-werte-im-prozessbefehl-schreiben.md) → slice-633 und
    slice-651; diese beiden laufen nicht nebeneinander.
  - Ereignisse eines Prozesses:
    [slice-735](done/slice-735-wartende-prozessinstanzen-ohne-broker-nach-dem-commit-fortsetzen.md) →
    [slice-296](done/slice-296-deklarierte-prozessereignisse-erzeugen.md) →
    [slice-736](done/slice-736-prozess-durch-ein-deklariertes-ereignis-beginnen.md) →
    [slice-738](done/slice-738-prozess-durch-weitere-ereignisse-des-frameworks-beginnen.md); slice-296 →
    [slice-737](done/slice-737-prozesse-ohne-eigenen-vorteil-im-e2e-belegen.md),
    unabhängig von slice-736. Die Slices 735, 296, 736 und 737 sind abgeschlossen. Der Beginn durch weitere
    Framework-Ereignisse bleibt bei slice-738. slice-634 geht slice-735 und slice-296 voraus.
    slice-567 folgt slice-735 wegen des gemeinsamen Workers. Planreview von slice-735 bis slice-738 bestanden
    ([Bericht](../../reviews/2026-12-24-slice-735-bis-738-plan-review.md)). Die zwei Sätze der
    Spezifikation für slice-735 liegen auf `main`. Der Nutzer hat den Bau von slice-736 und slice-737 nach slice-296 und
    von slice-738 nach slice-736 am 2026-12-25 freigegeben.
  - Validierungen am Prozessbefehl: slice-302, slice-617, slice-650 und slice-651 →
    [slice-696](done/slice-696-validierungen-am-prozessbefehl-auswerten.md) → slice-636. Er ist
    abgeschlossen; slice-633 und slice-641 bauen auf seinem Stand auf.
  - Weiterlaufen nach einem Scheitern
    ([ADR-0208](../adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md)): slice-650, slice-651, slice-696,
    slice-641 und slice-434 →
    [slice-699](done/slice-699-prozess-nach-scheitern-am-geaenderten-stand-weiterlaufen.md).
    Er läuft nicht neben slice-642, slice-774, slice-767 oder slice-648. Den Teil zu `REQUEST_ASSIGNMENT` trägt
    slice-616 in `wave-005-iam`.
  - Szenarien ohne eigenen Bau:
    [slice-644](done/slice-644-szenarien-zu-nicht-verwendeten-staenden-frueherer-schritte.md)
    ohne offenen Vorgänger;
    [slice-645](done/slice-645-regel-szenarien-zu-ausdruecken-und-paketen.md) nach slice-614;
    [slice-646](done/slice-646-regel-szenarien-zu-fehlenden-werten-und-validierungen.md)
    nach slice-302, ohne offenen Vorgänger.
  - Port-Module: slice-545 → slice-448; slice-557 → slice-571; slice-570 ohne Vorgänger; slice-571 und
    slice-602 → slice-446; slice-602 →
    [slice-782](done/slice-782-handelnden-und-zeichen-der-freigeberschluessel-pruefen.md) → slice-743.
    slice-743 steht nach slice-782, weil beide `TenantAllowlist.kt`, das Double
    und die Szenarien ändern und slice-782 `actor` und `WARN` einführt. In dieser Welle wartet kein Slice auf slice-743;
    er liegt vor ihrer Closure in `done/`, weil slice-712 in `wave-005-iam` den Stand der Installation braucht.
  - Abweisungen am Aussteller: slice-280 → slice-745. slice-280 legt den ersten Worker in `blf-security` an
    und ändert dieselbe Schemaressource.
  - Fehler der Worker: slice-280 → slice-777 → slice-567, dieser auch nach slice-784. Die Texte des Architects dazu
    stehen auf `main`. slice-567 ist abgeschlossen, mit den Lauf-Fällen aus 739, dem Aussteller aus 745
    und beiden Kompositionen. `RecalculationRunner.kt` geht danach an 791, der den integrierten Stand
    von 567 übernimmt.
  - Regelwirkungen, Prozessausdrücke, Runtime und Engine-Grenzen:
    slice-317 → slice-302 → slice-303 → slice-304 (vollständige
    Writerintegration von 302 nach 317, disjunkte 302-Grundlagen wie unten).
    slice-796, slice-797 und slice-615 → slice-704 gehen slice-304 ebenso voraus; er bindet den ganzen öffentlichen
    Runtime-Port. slice-797 trägt den Gegenstand von 305 und startet nach slice-434 und nach dem Satz zu `SPEC-025`.
    slice-796 startet, wenn slice-280 und slice-296 auf `main` liegen, und läuft nicht neben Slices, die
    `RuleChecker.kt` ändern.
    [slice-798](done/slice-798-mandantenkontext-und-mandantengrenze-im-e2e-belegen.md)
    ist abgeschlossen. Er änderte allein Tests und Testkit und baute die E2E-Fälle auf der Mandantenprüfung aus
    [slice-799](done/slice-799-mandanten-vor-modell-regelstaenden-und-abbildungen-pruefen.md).
    Nach slice-434 darf 799 gemäß §4 seines Plans neben 562, 699 und 572 allein die Vorprüfung und
    Lesetransaktion mit eigenen Fällen aus §3 A bauen. `ObjectComponent.kt` bleibt frei.
    Erst nach der Übergabe des integrierten Stands von 572 übernimmt 799 in §3 B die Basiskomposition,
    die gemeinsamen Tests und Nachweise. Neben B darf kein anderer Lauf `ObjectComponent.kt` oder
    `Basiskomposition.kt` beanspruchen. slice-312 steht
    außerhalb der Kette: Er startet nach slice-296, slice-775 und slice-434, vor oder nach slice-303, aber nicht neben
    slice-303, slice-615, slice-635 oder slice-704, weil sie dieselben Auswertungsdateien ändern. slice-290 steht
    außerhalb der Kette: Er startet nach slice-434, vor oder nach slice-303, aber nicht neben Slices, die dieselben
    Auswertungsdateien ändern. Er kommt so früh wie möglich, weil er einen Fehler im Bestand behebt: Ein Prozessschritt
    hat heute je Feld ein eigenes Budget. Er wartet auf den Text zu den Grenzen der Auswertung. Die disjunkten
    Paket-/Checker-/Kern- und eigenen Fallträger von 302 können parallel zum Urheberstrang entstehen. 061 → 315 hat
    Vorrang bei `EngineObjectWriter.kt`, `ObjectComponent.kt`, `ObjectRelationWriter.kt`, `ObjectWriteBack.kt`,
    `ObjectMutationHooks.kt`, `ObjectDeletionCleanup.kt` und beiden Kompositionen sowie den geteilten Tests. 302
    übernimmt die gemeinsamen Dateien erst nach bestätigter Übergabe auf integriertem Besitzstand. Die vollständige
    315/566/561-Folge bleibt verbindlich. 566 darf nach unabhängig geprüfter und freigegebener Umplanung die reservierte
    Paket- und Typbindung der vorhandenen Prozessausdrücke mit eigenen regulären Modell- und Checker-Fällen vorziehen.
    Bei Prozessauswertung, Writer-/Kompositions- und Strukturprüfungsdateien steht die konkrete Übergabe vor der
    gemeinsamen Änderung. 302 hält die von 566 beanspruchten Prozesspfade bis zu dessen tatsächlicher Integration frei.
    317 kann nach tatsächlichem Architect-Startabgleich mit reserviertem disjunktem Pseudonymbaustein- und eigenem
    Unit-Fall-Pfad im eigenen Worktree starten. Die vollständige Lieferung bleibt bis zur gebundenen Produktintegration
    auf seinem Zweig. Die gemeinsame produktive Writer-/Kompositionsbindung von 317 folgt nach der tatsächlich
    integrierten 061-/315-/566-Grundlage und den konkreten Schreibübergaben der verbindlichen Urheberfolge (561, danach
    563 und 562 bei ihren jeweils tatsächlich gemeinsam beanspruchten Pfaden). 317 übergibt den vollständig integrierten
    geschützten Schreibstand einschließlich fachlicher Eindeutigkeitsprüfung, Datenbankgrenze und tatsächlicher
    regulärer Belege an 302, das seinen eigenen regulären REJECT-Writeranschluss darauf vollendet. Der 303-Anschluss
    setzt 566 auf `main` voraus. 302, 303 und 304 integrieren in dieser Reihenfolge; Signaturen, Sensoren,
    Strukturbelege und Matrix auf dem jeweils gemeinsamen Stand. Die weitere Komposition führt SEC-05 in slice-512 aus.
    Dort liegen Vergleich und vollständiger LH-Matrixbeleg.
- Jeder Slice dieser Welle, der Fälle schreibt, trägt für jeden neuen oder geänderten Fall die Kennungen, die er
  prüft, als `@spec` im KDoc ([ADR-0111](../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1
  und Nr. 5; Syntax in `harness/sensors/spec-abdeckung.md` §Der Tag) und committet die Matrix aus `make
  spec-abdeckung` — als Haken der DoD in jedem noch nicht gestarteten Plan. Den Bestand der angefassten Dateien taggt
  der Nachtag-Slice des Moduls ([wave-011-testabdeckung](done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4),
  nicht der Slice, der Fälle
  schreibt.

## 6. Out-of-Scope für diese Welle

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Eröffnung Schritt 1 — Out-of-Scope gehört zur
Zielsetzung: Was nicht ausdrücklich ausgeschlossen ist, dehnt die Welle, bis
der Closure-Trigger unerreichbar wird.

- IAM-Fachanwendungen wie Governance, Identity und Provisionierung im vollen Umfang gehören zu Wave 005.
- Wave 005 bindet die vier eingebauten Policy-Datensatzpfade aus SPEC-384 Nr. 2 c) an die produktiven Leser
  von Zuweisungen, Anträgen und Kampagnen. Wave 004 belegt die Objekt- und Relationsregeln.
- Die W4-Referenzinstallation bindet für den Rollenweg `open-iam-access` ohne `open-iam-governance`.
  Nach SPEC-314 Nr. 1 gibt es dort keine Anträge. Die Access-Quellen lesen Zuweisungen, vorgemerkte Zugriffe
  und Rollenverantwortung aus ihrem wirklichen Bestand. W5 bindet auch die Governance-Beiträge zu
  `unended` und `planned`, sobald das Governance-Modul zur Komposition gehört.
- Connectoren und die Adapter-Produktarbeit gehören zu Wave 006.
- Quellmengen und Tilgung berechneter Werte sowie das Bestätigen unbestimmter Werte
  ([slice-581](open/slice-581-quellmengen-berechneter-werte-fuehren.md),
  [slice-583](open/slice-583-bestaetigen-unbestimmter-berechneter-werte-bauen.md) bis
  [slice-585](open/slice-585-tilgung-bei-nicht-gelungener-neuberechnung-beenden.md)) gehören zu
  `wave-014-nachtraege-am-kern`; hier liegt allein
  [slice-582](done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md), weil
  slice-315
  die ersten unbekannten Urheber erzeugt.
- Die produktiven IAM-Durchstiche für SEC-53 (j), (k) und (m) gehören zu Welle 005. Die Kernstände und
  ihre Einzelschreiber liegen bei
  [slice-315](done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md) mit ihren regulären
  W4-Archivwegen, Angebotslage als Stand und Stände der Wächter im Prozessbefehl bei
  [slice-561](done/slice-561-angebotslage-und-staende-der-waechter-bauen.md) und
  [slice-563](done/slice-563-schutzlage-und-angebotslage-beim-loeschprotokoll-bauen.md), der Speichervertrag der
  Bestätigung mit `CNF-03` bei
  [slice-562](done/slice-562-bestaetigung-von-staenden-mit-unbekannten-urhebern-bauen.md). Port und
  Durchstich der Bestätigung ([slice-792](open/slice-792-staende-mit-unbekannten-urhebern-vorlegen-und-freigeben.md),
  [slice-793](open/slice-793-bestaetigung-unbekannter-urheber-in-der-referenzanwendung.md)) gehören zu Welle 005.
  Zugriffsschranke und Datensätze der Zugriffe mit (h) trägt
  [slice-750](open/slice-750-zugriffsschranke-und-datensaetze-der-zugriffe-bauen.md) in Welle 005.
  [slice-508](open/slice-508-zugriffsanfragen-angebote-und-befristete-zuweisungen-bauen.md) prüft (j) an AccessOffers,
  [slice-460](open/slice-460-iam-quellenloeschung-mit-sperrvermerken-anbinden.md) (k) an SourcePort.unlink und
  [slice-510](open/slice-510-lebenszyklus-datierung-quellen-und-bestandsaufnahme-bauen.md) (m) an SourcePort.remove. Die
  Einheitsfälle zu `Link` einschließlich ihrer roten Gegenproben liegen bei den Aufrufstellen: Quellenentfernung bei
  510, Anlage und Verknüpfung im Lauf, Entknüpfen, Identitätslöschung und Vermerkanwendung bei 460.
- Die vollständige E2E-Parität beider Kompositionen gehört zum gemeinsamen Meilenstein M4 über Wave 004 bis Wave 007.
- Release-Abnahme und releasebindendes Last-Gate liegen in Wave 008.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-traceability.md`
§Herkunfts-Anker für Steering-Loop-Regeln — dort die **Ruheort-Regel**: Die
beiden Zeiger unten sind so zu schreiben, wie sie vom Ruheort `done/` auflösen,
nicht vom Schreibort.

Ergebnis: `wave-004-kern-results.md` entsteht bei der Closure in `done/`.

Zähler: ../observations/README.md (Ruheort-Pfad, aktueller Link in §4).

[slice169]: done/wave-002-ports/slice-169-luecken-von-tresor-und-schluesselsatz-architect-entscheid-danach-faelle.md
