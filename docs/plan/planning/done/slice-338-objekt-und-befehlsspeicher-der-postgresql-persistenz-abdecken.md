# Slice slice-338: Objekt- und Befehlsspeicher der PostgreSQL-Persistenz abdecken

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6.

**Berührte Spec-Stellen:** `SPEC-300` Nr. 5 und 6 · `SPEC-441` Nr. 1, 2 g), 4, 8 und 9 · `SPEC-256` Nr. 3 ·
`SPEC-443` Nr. 2, 5 bis 9 · `SPEC-125` f) · `SPEC-411` Nr. 2 · `SPEC-539` (Untergrenzen).
`SPEC-440` und `SPEC-401` grenzen die Driving Ports und die Prozessausführung ab.

**Verantwortlich:** Codex · Zweig: `slice-338`

**Autor:** Claude (Planner). **Datum:** 2026-12-10.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Unit-Tests gegen schmale Modulnähte belegen die vorhandenen Objektoperationen im nicht registrierten
`PostgresObjectStore`, den Relationsspeicher, die Aufzeichnungen von Befehlen und das lokale Löschprotokoll.
Der Adapter hält Geltungsraum, Auswahl und Fehlerabbildung des jeweiligen Driven Ports. Die Fallmatrix in §3
benennt die Zusagen und den PostgreSQL-Beleg für die Wirkung in der Datenbank.

**Ist und Ziel:** Der Implementer trägt Startmessung für das Modul und die vier Klassen mit Commit und Untergrenze
in §3 ein, sobald Slice 348 geschlossen ist. `blf-persistence-postgresql` hebt seine Untergrenze nach der Sperrklinke.
80 % erreicht es mit
[slice-350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md).
Die Bezugsgröße ist allein `make test`
([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 1 bis 3).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die vorgesehenen Unit-Fälle liegen in `src/test`. Sichtbarkeit, Sperren, Bindungen und Constraints des Servers
  belegt die Integrationseinheit. Ein Fake beobachtet Aufträge und Ergebnisse an der Modulnaht.
- Hauptcode ändert sich nur an den Nähteingängen in §3 nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7. Braucht ein Fall einen Umbau außerhalb
  dieser Nähte, führt §4 den Slice zur Zerlegung zurück.
- [slice-347](../done/slice-347-datensaetze-und-sperren-der-postgresql-persistenz-abdecken.md) trägt
  Satzspeicher und Satzschlüssel.
  [slice-348](../done/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md) trägt den
  registrierten Objektspeicher samt Layout, Wertabbildung, Suche und Gleichheitsformen. Slice 338 trägt allein die
  Klasse `PostgresObjectDeletionLog`, auf die der registrierte Speicher seine Löschprotokoll-Operationen delegiert.
  `ObjectVersionProvenanceStore` ist ein eigener Port mit bestehendem PostgreSQL-Beleg für registrierte Objekte in
  `ObjectVersionProvenanceIntegrationTest`.
- Der nicht registrierte `PostgresObjectStore` liest und schreibt Alttabellen. `typeOf`, `pageByValue`,
  `removeForms`, mandantenweise Tilgung, Löschprotokoll und nicht leere Gleichheitsformen gehören zum registrierten
  Pfad. Das Altobjektschema im bestehenden Test enthält keinen eindeutigen Attributindex. Das `@Unique`-Orakel
  stammt aus dem registrierten Pfad. Der Fehlervertrag des doppelten Relationsschlüssels auf der Altform liegt bei
  [slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  Nr. 19. Der Slice baut keinen neuen Vertrag des Altschemas.
- Fachliche Prüfreihenfolge, Versionsbildung, Berechtigung und Audit liegen beim Anwendungsfall (`SPEC-440`
  Nr. 2 bis 6). Befehlsausführung, Herkunft und Wahl der Kennung eines Prozessschritts liegen bei `SPEC-401` und
  dem Prozesskern, die Wiederholungsentscheidung bei `SPEC-443` und dem Ledger. Ablageaufruf, Backoff und Restore
  folgen `SPEC-411` und `SPEC-125` f) und g) und liegen außerhalb des lokalen Speicherschnitts.
- Jeder Fall belegt eine Zusage der Spezifikation oder des Lastenhefts. Eine ungemessene Zeile ohne Zusage
  erzeugt keinen Fall. Ein Widerspruch zwischen Code und Zusage braucht einen Träger mit Kennung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Objekte: `PostgresObjectStore` belegt die Mandantenbindung, die vorhandenen Lese- und Seitenausgänge sowie
      Versionsvergleich, Historie und die Abbildung der Referenzverletzung nach §3.
- [x] Relationen: `PostgresRelationStore` belegt getrennte Auswahl nach Quelle und Ziel, Versionsvergleich,
      Löschgrenze und Fehlerzuordnung nach Referenz, Kardinalität und Eindeutigkeit. Die Grenze der Altform steht in §1.
- [x] Aufzeichnungen und Löschprotokoll: `PostgresCommandStore` und `PostgresObjectDeletionLog` belegen Schlüssel,
      Mandanten- und Geltungsraumgrenze sowie die Aufträge und Ergebnisse nach §3. Konkrete PostgreSQL-Fälle halten
      Sperren, Reihenfolge, Löschgrenzen und die Wirkung bei Wiederholung.
- [x] Die Satz- und Zustandsmatrix in §3 benennt je berührter Zusage den Unit-Fall, einen vorhandenen
      Integrationsträger oder den begründeten Ausschluss. Der Implementer verankert die konkreten Methoden je Zelle.
- [x] Falls der Slice eine JDBC-Klasse nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8
      ausnimmt, benennt §3 Klasse und Integrationsbeleg. Bei der ersten Ausnahme gelten zudem die Folgepflichten
      aus §3. Ohne Ausnahme nennt §7 den Ausgang und die Folgepflicht geht nach Welle §5 weiter.
- [x] Untergrenze: Die Zeilen von `blf-persistence-postgresql` in `tools/repo/coverage/untergrenzen.txt` und `SPEC-539`
      sind nach der Sperrklinke ([ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md)
      Nr. 7: größtes Vielfaches von 5 unter dem Ist) aus dem Lauf auf dem Closure-Stand angehoben, beide gleich, mit
      Zeile in der Historie der Spezifikation; `make coverage-check` meldet für sie keinen Hinweis auf eine höhere
      Untergrenze.
- [x] Erwartungen aus Spezifikation und Lastenheft: Jeder Fall nennt im KDoc die `LH-*`- oder `SPEC-*`-Stelle, deren
      Zusage er prüft; keine Erwartung ist aus der Ausgabe eines Laufs des Ist-Codes übernommen.
- [x] Nachweise gemäß [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten). Jede testbare Zusage aus §3
      verweist auf einen bestandenen Unit- oder Integrationsfall. Für jede Fehlerklasse nennt die Tabelle
      eine gezielte Gegenprobe mit Fall, Ausgang und Prüfstand. Offene Spec-Lücken haben ihren Träger in §7.
- [x] Reiner Test-Slice, belegt in §7 mit `git diff --stat` vom Start- bis zum Closure-Commit: Außer den Plan- und
      Review-Dokumenten unter `docs/plan/` und `docs/reviews/` ändern sich nur
      `blf/adapters/driven/blf-persistence-postgresql/src/test/` und `src/integration/` desselben Moduls,
      `spec/specification.md` (`SPEC-539`, Historie),
      `tools/repo/coverage/untergrenzen.txt`, `docs/developer/spec-abdeckung.md` und `stempel/`, dazu die Testnähte
      und die Testbindung in `harness/README.md`, `harness/sensors/test.md` und `harness/sensors/integration-test.md`
      nach AGENTS.md §4. Bei einer ersten JDBC-Klassenausnahme kommen die Gate- und Spezifikationsänderungen hinzu.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Zum Unit-Bestand stehen die Abgleiche in
      [slice-419](../done/slice-419-testkommentare-von-api-persistenz-und-archiv-in-tag-form-bringen.md)
      und [slice-449](../done/slice-449-bestandsfaelle-ohne-kennung-von-api-persistenz-und-archiv-taggen.md).
- [x] `make gates` grün und alle Integrations- und Generator-Stempel am Verifikationsstand gültig
      (`make stempel-check`). Fehlt ein gültiger Stempel, erzeugt der Implementer den bestandenen Bericht mit
      `make contract-test`, fährt `make integration-test` und committet die erzeugten Stempel.
      Für einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 fährt die Closure alle E2E-Targets
      nacheinander auf dem Stand, der nach `main` geht, und verankert je Target Exit und Commit in §7
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` | neu, update | Fälle zu den Liefer-Punkten aus §2 |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | Native Nacharbeit in den bestehenden Objekt- und Relationsfixtures |
| `PostgresStores.kt` und interne Nähte im selben Paket | update, neu | Objektzeile, Historie, Relation und Katalog an Modulnähte anbinden |
| `PostgresCommandStore.kt` und interne Befehlsnaht | update, neu | Schlüssel, Sperr- und Speicheraufträge |
| `PostgresObjectDeletionLog.kt` und interne Protokollnaht | update, neu | Speicher- und Bestätigungsaufträge |
| `harness/README.md`, `harness/sensors/test.md` | update | Testbindung der neuen Fälle nach AGENTS.md §4 |
| `harness/sensors/integration-test.md` | update | Beschreibung der nativen Nacharbeit nach AGENTS.md §4 |
| `spec/specification.md` (`SPEC-539`, Historie), `tools/repo/coverage/untergrenzen.txt` | update | Untergrenzen nach [ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 aus dem Lauf auf dem Closure-Stand; beide Zeilen gleich (Pin in `make docs-check`) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle |
| `stempel/` | update | Stempel und Messdateien, die `make gates` schreibt (`AGENTS.md` §3.8) |

**Native Nacharbeit nach unabhängiger Verifikation.** Die vorhandenen Fixtures ergänzen drei PostgreSQL-Fälle.
Zwei reguläre Transaktionen beobachten Objektzeilensperre und Freigabe mit begrenzter Warteprobe sowie lesender
Kontrolle. Eine veraltete Objektversion lässt den Berechnungsstand stehen, die erfolgreiche Löschung entfernt
ihn gemeinsam mit dem Objekt im Commit. Ein doppelter Relationsschlüssel im registrierten Typ ohne `max` 1
belegt `UNIQUENESS_VIOLATED` am Datenbank-Constraint. In der Sensorliste und Sensorbeschreibung stehen diese Fälle.

**Startabgleich.** `make coverage-check` misst Modulabdeckung aus `make test`. Der Implementer trägt vor dem ersten
Fall Ausgangscommit, Berichtsstand, Modulwert mit Untergrenze und ungedeckte Zeilen der vier Klassen hier ein.
`make durchstich-abdeckung` bleibt eine optionale Diagnose. Der Bestand in der folgenden Tabelle ist am Hauptstand
`e0b00f807` gelesen. Die Integrationsfälle in §3 von
[slice-426](../done/slice-426-integrationsfaelle-der-persistenz-zu-audit-tresor-und-signaturen-taggen.md)
sind nach ihren Assertions zugeordnet.

**Messung am veröffentlichten Ausgangscommit `67be3d205`.** `make coverage-check` endete am 2026-12-16 um
03:59 MEZ mit Exit 0. `coverage-check.json` unter `build/reports/coverage-check/` meldet für
`blf-persistence-postgresql` 43,1 % Zeilen (1385/3208) und 47,7 % Zweige (924/1934), Untergrenze 40 %.
Die Klassenauswertung nutzt dieselben PASS-Messdateien und zählt die Klassen einschließlich ihrer Binnenklassen.

| Klasse | Zeilen gedeckt / gesamt | Zeilen ungedeckt | Zweige gedeckt / gesamt |
|---|---:|---:|---:|
| `PostgresObjectStore` | 0 / 142 | 142 | 0 / 42 |
| `PostgresRelationStore` | 0 / 105 | 105 | 0 / 60 |
| `PostgresCommandStore` | 1 / 81 | 80 | 0 / 11 |
| `PostgresObjectDeletionLog` | 1 / 35 | 34 | 0 / 14 |

**Erster Schnitt.** `PostgresCommandStore` zerlegt die exakte Löschgrenze wie den gespeicherten Befehlszeitpunkt in
UTC-Mikrosekunde und Nanosekundenrest. Eine schmale Naht erhält die typisierte Grenze und das positive Limit.
`purge` und `eraseTenant` geben die erhaltene Anzahl zurück. Der jeweilige JDBC-Auftrag behält seine Auswahl und
Reihenfolge. `PostgresCommandStoreIntegrationTest` „CommandStore löscht auch innerhalb einer Mikrosekunde strikt vor
der Grenze und älteste zuerst“ belegt die Wirkung an der Grenze in PostgreSQL. Die folgende Matrix trägt die
weiteren Fälle und ihre Integrationsträger.

`PostgresCommandStoreTest` prüft die Übergabe der Löschgrenze mit und ohne Nanosekundenrest und die bestätigte
Anzahl bei Bereinigung und Tilgung. Alle drei Fälle bestanden auf JDK 21 und 25. `make spec-abdeckung` meldet
0 Befunde. `make coverage-check` meldet nach diesem Schnitt 43,3 % Modulabdeckung (1397/3222), Untergrenze 40 %.

**Weitere Schnitte.** `PostgresObjectDeletionLogTest` prüft die Übereinstimmung des fachlichen Schlüssels bei
Aufzeichnung und Bestätigung für die beiden regulären Eintragsformen sowie Seitengröße und Zeitabbildung der
ausstehenden Einträge. Die Wirkung von Wiederholung, Reihenfolge und Bestätigung in PostgreSQL hält `PERS-CT-22`.
Die Seitenfälle von `PostgresObjectStore` und `PostgresRelationStore` beobachten gewählte Seite und Rückgabeform an
der bestehenden SQL-Naht. Sie prüfen den ersten Seitenaufruf sowie Folgeaufrufe mit exklusivem Cursor und Limit.
`ObjektUndRelationsspeicherIntegrationTest` trägt die Datenbankwirkung der Objekt- und Relationsseiten.

`PostgresObjectAndRelationPagesTest` und `PostgresObjectDeletionLogTest` bestehen mit drei Fällen je Klasse auf JDK 21
und 25. Die Matrix meldet keine Befunde. Die Messung liegt bei 45,0 % Modulzeilen (1456/3231), Untergrenze 40 %.

**Schreibpfade.** Für Objekte bleiben Spaltenkatalog, Zustands- und Versionsauswahl, Historienauftrag und
Referenzfehlermeldung im Adapter. Die Fälle beobachten positive Schreibzahl, Versionskonflikt, Lesen der Historie
sowie die Zuordnung der Referenzfehler. Für Relationen prüfen die Fälle den Versionsvergleich, die tatsächliche
Löschmenge aus mehreren Tabellen und die Zuordnung der Constraint-Fehler. Für Befehlsspeichern und -lesen bleiben
Schlüssel, Aufruferform, Zeit und die Nutzdaten im bestehenden Datenformat. Die Fälle verwenden reguläre Aufträge und
beobachten den korrespondierenden Lese-, Sperr- und Schreibauftrag sowie dessen Ergebnis.

| Zusage | Unit-Beleg | PostgreSQL-Beleg |
|---|---|---|
| Objektzustand und Historie, Versionsvergleich, Referenzfehler | `PostgresObjectStoreTest` liest Zustand und Historie, schreibt Objekt und Historie und prüft Version, Löschfolgen und Referenzmeldung. | `ObjektUndRelationsspeicherIntegrationTest` hält Zustand, Historie, Version und den Referenzfehler. |
| Objektseite, Relationsauswahl und Cursor | `PostgresObjectAndRelationPagesTest` prüft Objektseite, Quell- und Zielseite sowie `between`. | `ObjektUndRelationsspeicherIntegrationTest` liest Objekt- und Relationsseiten mit der PostgreSQL-Byteordnung. |
| Relationsschreibpfade, Löschlimit und Constraint-Zuordnung | `PostgresRelationStoreTest` prüft Schreibwerte, Versionsvergleich, kumuliertes Limit und getrennte Fehlerzuordnung. | `ObjektUndRelationsspeicherIntegrationTest` und `PERS-CT-04` tragen die referenzielle Wirkung und das Löschlimit. |
| Vollständige Befehlsaufzeichnung, Schlüssel und Digest-Entzug | `PostgresCommandRecordTest` prüft Rundweg, unbelegten Schlüssel, Aufruferformen, Digest-Entzug und Aufruferbereinigung. | `PostgresCommandStoreIntegrationTest` hält die genaue Zeit und `PERS-CT-17` die Wirkung des Digest-Entzugs. |
| Befehlslimit, tatsächliche Löschzahl und Löschprotokoll | `PostgresCommandStoreTest` und `PostgresObjectDeletionLogTest` prüfen die gebundenen Aufträge und zurückgegebenen Ergebnisse. | `PostgresCommandStoreIntegrationTest` hält die genaue Löschgrenze und `PERS-CT-22` die Wirkung des Protokolls. |

**Stand der regulären Fälle.** 30 neue Fälle bestanden auf JDK 21 und 25. `make contract-test` meldet 558 PASS,
`make spec-abdeckung` meldet 0 Befunde. `make coverage-check` misst 50,7 % Zeilen (1618/3190) und 52,0 % Zweige
(1018/1954). Die Sperrklinke ergibt 50 %. Alle JDBC-Klassen zählen weiterhin zur Modulabdeckung.

**Nativer Beleg zu `a0292fbb4`.** `make integration-test-blf-persistence-postgresql` endete am 2026-12-16 um
04:27 MEZ mit Exit 0. JDK 21 führte 139 Tests ohne Skip aus und schrieb den Integrationsstempel. Die DDL-Einheit
übernahm den gültigen Stempel. Vier Unit-Fälle mit synthetischen Mandanten belegen `ScopeViolation` und das
Ausbleiben des ersten SQL- oder Speicherauftrags. Die vorhandenen Vertragsfälle `PERS-CT-18` und `PERS-CT-19`
prüfen den unveränderten Datenstand und die Meldung in PostgreSQL.

| Argument | Unit-Methode | Wirkung in PostgreSQL |
|---|---|---|
| Objektzustand | `PostgresObjectStoreTest` „Abweichender Objektmandant wird vor einem SQL Auftrag abgewiesen“ | `ObjektUndRelationsspeicherIntegrationTest` · Schreiben ohne Wirkung |
| Relation | `PostgresRelationStoreTest` „Abweichender Relationsmandant wird vor einem SQL Auftrag abgewiesen“ | `RelationStoreContract.scopeIsChecked` · `PERS-CT-18` |
| Befehlsschlüssel und Aufzeichnung | `PostgresCommandRecordTest` „Abweichender Befehlsmandant wird vor dem Datenbankzugang abgewiesen“ | `CommandStoreContract.tenantInTheArgumentMatches` · `PERS-CT-19` |
| Eintrag des Löschprotokolls | `PostgresObjectDeletionLogTest` „Abweichender Protokollmandant wird vor einem Speicherauftrag abgewiesen“ | `ObjectStoreContract.scopeIsChecked` · `PERS-CT-18` |

**Nähte.** Fakes implementieren das schmale Modulinterface mit typisierten Eingaben, Zeilen, Anzahl und Fehlerdaten.
`Transaction.jdbc` bleibt der Zugang der JDBC-Umsetzung zur vom Aufrufer gehaltenen Transaktion. Auswahl von
Mandant, Typ, Ende, Cursor und erwarteter Version, Folgeschritte bei erfolgreicher Zeilenmutation, Fehlerzuordnung
sowie Schlüssel- und Zeitabbildung bleiben in der gemessenen Logik. Der Unit-Fall beobachtet diese Entscheidungen
und deren Wirkung am Port. Vorhandene Bindungs- und Wertfunktionen bleiben die gemeinsame Grundlage. Ein Fake
ersetzt weder JDBC noch den Driven Port. Die physische Abfrage und Spaltenzuordnung bleiben beim JDBC-Zugriff.

**Satztabelle.** Die Matrix darunter führt die zugehörigen Zustände, Orakel und vorhandenen Integrationsträger aus.

| Stelle | Ausgang |
|---|---|
| `SPEC-300` Nr. 5 und 6, `SPEC-441` Nr. 2 g) | Geltungsraum und Mandantenprädikat innerhalb der Modulgrenze |
| `SPEC-441` Nr. 4 a), b) und e) (1), (2) | Objektzustand und -historie, Versionsvergleich, Seite und Sperrauftrag |
| `SPEC-441` Nr. 4 a) (1), (3), d), f) | Formen und Objekttilgung bei 348. Versionsherkunft ist ein eigener Port. |
| `SPEC-441` Nr. 4 a), b), c) und Nr. 6 h), `SPEC-256` Nr. 3 | Objektlöschung, Historie und Referenzfehler |
| `SPEC-441` Nr. 4 b) bis e), `SPEC-256` Nr. 3 | Relation, Versionsvergleich, Reihenfolge und Constraint-Abbildung |
| `SPEC-441` Nr. 8 vor a), `SPEC-443` Nr. 2, 5, 6, 8 und 9 | Aufzeichnung und Sperrauftrag mit vollständigem Schlüssel |
| `SPEC-441` Nr. 8 a), b) und 4 d), `SPEC-443` Nr. 7 | Befehlsbereinigung, Digest-Entzug und Limit |
| `SPEC-441` Nr. 4 a) (4), d), e) (3), `SPEC-125` f), `SPEC-411` Nr. 2 | Lokales Löschprotokoll und Bestätigung |
| `SPEC-440`, `SPEC-401` | Fachliche Operationen und Prozessausführung im Kern. Der Adapter speichert die Ergebnisse. |
| `SPEC-443` Nr. 1, 3 bis 7, 9 und 10 | Form, Inhaltsvergleich, Wiederholungsentscheidung und Restore im Ledger/Kern |
| `SPEC-125` f) und g), `SPEC-411` Nr. 2 | Atomarer Anlass und Wiederanwendung im Kern, Bestätigung im lokalen Port |
| `SPEC-441` Nr. 9 | Bestehende Port-Fixtures je Zeile der folgenden Matrix |

**Zustände und Orakel:**

- **Geltungsraum und Zeilenmandant.** `TENANT(A)` erlaubt Aufrufe für A, `INSTALLATION` für A und B. In
  `TENANT(A)` ergibt der Aufruf für B eine `ScopeViolation`. Trägt ein Objekt, eine Relation, ein Schlüssel,
  ein Record oder ein Löscheintrag selbst einen Mandanten, muss er in beiden Geltungsräumen zum Aufruf passen.
  Die Abweisung geht allen Datenhaltungsoperationen voraus; ihre Meldung enthält keine Mandantenkennung.
  Der Unit-Fall beobachtet den Argumentvergleich und die Weitergabe des jeweiligen Aufrufmandanten. Der reale
  Transaktionsraum und die Gleichheit der Ergebnisse bei fremdem und fehlendem Bestand bleiben PostgreSQL-Orakel.
  `ObjektUndRelationsspeicherIntegrationTest` prüft die Ablehnung im fremden `TENANT`, das abweichende Objektargument
  im `TENANT` und das wirkungslose Update einer fremden Objektzeile.
  `PersistenzVertragsfaelleTest` führt `PERS-CT-18`, `PERS-CT-19`, `ISO-01` und `ISO-03` des `CommandStoreContract`
  am Grundschema und `PERS-CT-18` der Objekt- und Relationsverträge am registrierten Schema. Der Rollback liegt bei
  `UnitOfWork`.
- **Objekt und Historie.** Vorhanden, fehlend oder fremd. `find` mit und ohne Sperrauftrag, Seite ohne `after`, nach
  bestehender oder fehlender Kennung und leerer Rest. `insert` und erfolgreiche `update` schreiben dieselbe Version
  in Live und Historie. Kein Treffer beim Versionsvergleich ergibt `false` ohne Historienauftrag. `versions` hält
  gespeicherte Zustände getrennt einschließlich der aktuellen Version. `ObjektUndRelationsspeicherIntegrationTest`
  prüft Mandant und Schemaversion in Zeile und Historie, die Byteordnung der Seiten und den fremden Update-Mandanten.
  Der Unit-Fall belegt die Auswahl des Sperrmodus. Der native Fall zur Objektzeilensperre beobachtet den vom
  Halter blockierten Schreibzugriff bis zum Commit. Ein lesender Zugriff bleibt währenddessen möglich.
  `PERS-CT-20` und `PERS-CT-21` am registrierten Schema halten weitere Historien- und Formfälle bei Slice 348.
- **Objektlöschung.** Passende Version entfernt Zustand, Historie und Berechnungsstand. Fehlende oder veraltete
  Version lässt sie stehen und ergibt `false`. Für den Berechnungsstand beobachtet der Unit-Fall den Auftrag bei
  Erfolg und sein Ausbleiben bei fehlendem Treffer. Referenzverletzung am Löschauftrag übersetzt die spezifizierten
  Fremdschlüsselzustände je einzeln nach `OBJECT_REFERENCED`. Andere Speicherfehler folgen der Transaktionsbehandlung.
  `ObjektUndRelationsspeicherIntegrationTest` prüft Version, Referenz, Objekt und Historie. Der Fall zum
  Berechnungsstand prüft dessen Fortbestand bei veralteter Version und die gemeinsame Sichtbarkeit der
  Löschung von Altobjekt und Berechnungsstand vor und nach dem erfolgreichen Commit (`SPEC-441` Nr. 6 h)).
  `PersistenzVertragsfaelleTest` hält `PERS-CT-04` an registrierten Tabellen mit `RESTRICT` und ohne explizite
  Löschaktion. Das Orakel des lokalen Protokolls folgt unten.
- **Relation.** `find`, `between`, `bySource` und `byTarget` nehmen ihre jeweiligen Schlüssel samt Mandant und Typ.
  Seitenfälle wie bei Objekten, `delete` mit passender, abweichender und fehlender Version. `eraseTenant` zählt
  Relationen und gibt jeder weiteren Tabelle das Restlimit. `insert` unterscheidet fehlende Quelle und fehlendes
  Ziel je einzeln, verletzten `max`-1-Index, andere Eindeutigkeit des registrierten Pfads und übrige Fehler.
  `ObjektUndRelationsspeicherIntegrationTest` prüft Auswahl, Byteordnung, `RELATION_INVALID` und Tilgung je Mandant.
  `RelationStoreContract` in `PersistenzVertragsfaelleTest` prüft `PERS-CT-04` einschließlich Versionsfall und beider
  Enden. Im registrierten Pfad belegt `PersistenzVertragsfaelleTest` die Zuordnung eines doppelten
  Primärschlüssels zu `UNIQUENESS_VIOLATED` am Relationstyp ohne `max` 1. Für die Altform gilt §1.
- **Befehlsaufzeichnung.** Schlüssel vorhanden oder unbelegt. Gleicher Schlüssel für Sperre und Lesen/Schreiben.
  Mandant, Aufrufer (Principal, Prozess, Quellenlauf), Operation und Kennung je einzeln variieren. Principal umfasst
  Aussteller und Kennung. Vollständiger Record bleibt fachlich gleich, auch mit fehlendem Digest und `macKeyId` sowie
  leeren Fragen und Subjekten. `removeByCaller` adressiert Aufrufer und Mandant. `PostgresCommandLockIntegrationTest`
  prüft Warten beim unbelegten Schlüssel und unabhängige Schlüssel. `CommandStoreContract` hält `PERS-CT-01`,
  `PERS-CT-08` und Isolation einschließlich `removeByCaller` und Mandantentilgung. `CommandRecordJsonTest` belegt
  den vorhandenen Feld-Rundweg, `PostgresCommandStoreIntegrationTest` die genaue gespeicherte Zeit. Ledger und
  Prozesskern entscheiden Wiederholung, Inhaltsvergleich sowie `COMMAND_ID_CONFLICT` nach `SPEC-443`.
- **Befehlsbereinigung.** `purge` wählt allein Principal und die strikte Zeitgrenze. Vor, genau an und nach der Grenze,
  auch innerhalb einer Mikrosekunde. `eraseTenant` wählt alle Aufrufer des Mandanten. Beide geben das Limit weiter
  und liefern die Zahl der gelöschten Zeilen. `dropDigests` wählt Mandant und Objektbezug und entfernt nur die zwei
  Digest-Felder. `PERS-CT-17` in `CommandStoreContract` prüft Grenzen, Aufruferarten, Fremdmandant und idempotenten
  Digest-Entzug mit unveränderten übrigen Feldern. `PostgresCommandStoreIntegrationTest` prüft die Grenze innerhalb
  einer Mikrosekunde.
- **Lokales Löschprotokoll.** Objektkennung gesetzt oder Mandanteneintrag ohne Kennung. Fachlicher Schlüssel ohne
  `deletedAt`, bei Aufzeichnung und Bestätigung identisch. `pendingDeletions` liefert höchstens `limit` ausstehende
  Einträge, bei gleicher Zeit zuerst den Mandanteneintrag, dann vorzeichenlose UUID-Ordnung. Wiederholte Aufzeichnung
  desselben Schlüssels mit anderem Zeitpunkt ist ohne Wirkung. `confirmArchived` betrifft einen ausstehenden
  Schlüssel. Bestätigt oder fehlend bleibt ohne Wirkung. `ObjectStoreRules.deletionLogAndErase` (`PERS-CT-22`) läuft
  gegen `PostgresRegisteredObjectStore` mit delegiertem Protokoll in `PersistenzVertragsfaelleTest`. Er prüft ersten
  Zeitpunkt, Reihenfolge, Wiederholung, Bestätigung und Fortbestand nach Mandantentilgung. `ISO-06` dort trägt
  den Protokollteil. Auslösen, externe Ablage und Restore liegen außerhalb von 338.

**Gezielte Gegenproben vor dem Review.** Die Zustands- und Satztabelle ordnet jeder testbaren Zusage den passenden
regulären Unit- oder Integrationsfall zu. Zu jeder Fehlerklasse nennt sie eine gezielte Gegenprobe, die den
zugesagten Fehlerausgang am richtigen Träger beobachtet. Bereits beobachtete Gegenproben behalten ihren
Prüfstand als Beleg. Für eine ausgewählte Code-Mutation gilt der getrennte Prüfstand nach `AGENTS.md` §6.

### Fallgenaue Nachweise

Die Unit-Methoden bestanden auf JDK 21 und 25. Der Lauf zum Argumentvergleich bei `eb8e1ea95` und der
native Prüfstand `a0292fbb4` haben dieselben Testquellen. `make spec-abdeckung` führt die Methoden
des veröffentlichten Stands mit ihren Festlegungen.

| Unit-Klasse | Methode | Festlegung |
|---|---|---|
| `PostgresObjectStoreTest` | „Abweichender Objektmandant wird vor einem SQL Auftrag abgewiesen“ | `SPEC-441` Nr. 2 g) (3) |
| `PostgresObjectStoreTest` | „Einfügen schreibt denselben Zustand in Objektzeile und Historie“ | `SPEC-441` Nr. 4 a) |
| `PostgresObjectStoreTest` | „Historie liefert gespeicherte Versionen und die aktuelle Version“ | `SPEC-441` Nr. 4 e) (2) |
| `PostgresObjectStoreTest` | „Lesen gibt vorhandenes oder fehlendes Objekt für den gewählten Sperrmodus zurück“ | `SPEC-441` Nr. 4 b) |
| `PostgresObjectStoreTest` | „Löschen meldet beide Referenzformen als OBJECT_REFERENCED“ | `SPEC-441` Nr. 4 c) |
| `PostgresObjectStoreTest` | „Löschen räumt den Berechnungsstand und die Historie nur nach dem Treffer auf“ | `SPEC-441` Nr. 4 a), b) |
| `PostgresObjectStoreTest` | „Änderung schreibt nur bei passender Version in die Historie“ | `SPEC-441` Nr. 4 a), b) |
| `PostgresObjectAndRelationPagesTest` | „Between liefert die Relation zwischen beiden Enden oder null“ | `SPEC-441` Nr. 4 |
| `PostgresObjectAndRelationPagesTest` | „Objektseite gibt Kennung und Version nach dem gewählten Cursor zurück“ | `SPEC-441` Nr. 4 a) (2) |
| `PostgresObjectAndRelationPagesTest` | „Relationsseiten verwenden das gewählte Ende und geben vollständige Relationen zurück“ | `SPEC-441` Nr. 4 e) |
| `PostgresRelationStoreTest` | „Abweichender Relationsmandant wird vor einem SQL Auftrag abgewiesen“ | `SPEC-441` Nr. 2 g) (3) |
| `PostgresRelationStoreTest` | „Einfügen erhält einen anderen Datenbankfehler“ | `SPEC-441` Nr. 4 c) |
| `PostgresRelationStoreTest` | „Einfügen meldet einen anderen eindeutigen Index als UNIQUENESS_VIOLATED“ | `SPEC-441` Nr. 4 c) |
| `PostgresRelationStoreTest` | „Einfügen ordnet Referenzfehler und den Quellenindex für max eins zu“ | `SPEC-441` Nr. 4 c) |
| `PostgresRelationStoreTest` | „Einfügen schreibt beide Enden und die Versionsnummer“ | `SPEC-441` Nr. 4 |
| `PostgresRelationStoreTest` | „Löschen liefert den Treffer zum Versionsvergleich“ | `SPEC-441` Nr. 4 b) |
| `PostgresRelationStoreTest` | „Tilgung gibt jeder Tabelle das verbleibende Limit weiter“ | `SPEC-441` Nr. 4 d) |
| `PostgresCommandRecordTest` | „Abweichender Befehlsmandant wird vor dem Datenbankzugang abgewiesen“ | `SPEC-441` Nr. 2 g) (3) |
| `PostgresCommandRecordTest` | „Aufruferbereinigung adressiert die Aufzeichnungen des Aufrufers“ | `SPEC-441` Nr. 8 |
| `PostgresCommandRecordTest` | „Aufzeichnung ohne Digest behält fehlende Felder beim Rundweg“ | `SPEC-443` Nr. 8 |
| `PostgresCommandRecordTest` | „Digestentzug betrifft die beiden Digestfelder zum Objektbezug“ | `SPEC-441` Nr. 8 b) |
| `PostgresCommandRecordTest` | „Schlüssel unterscheidet Mandant, Aufrufer, Operation und Kennung auch bei unbelegter Zeile“ | `SPEC-443` Nr. 2 und Nr. 8 |
| `PostgresCommandRecordTest` | „Speichern und Lesen behalten die vollständige Aufzeichnung“ | `SPEC-441` Nr. 8 · `SPEC-443` Nr. 8 |
| `PostgresCommandStoreTest` | „Bereinigung auf einer vollen Mikrosekunde liefert null gelöschte Aufzeichnungen“ | `SPEC-441` Nr. 8 a) |
| `PostgresCommandStoreTest` | „Bereinigung übergibt die Löschgrenze innerhalb einer Mikrosekunde und liefert die Anzahl“ | `SPEC-441` Nr. 8 a) |
| `PostgresCommandStoreTest` | „Tilgung übergibt das Limit und liefert die Anzahl ohne Zeitgrenze“ | `SPEC-441` Nr. 8 |
| `PostgresObjectDeletionLogTest` | „Abweichender Protokollmandant wird vor einem Speicherauftrag abgewiesen“ | `SPEC-441` Nr. 2 g) (3) |
| `PostgresObjectDeletionLogTest` | „Löschprotokoll gibt die angeforderte Seite mit genauen Zeitpunkten zurück“ | `SPEC-441` Nr. 4 e) (3) |
| `PostgresObjectDeletionLogTest` | „Mandanteneintrag verwendet bei Aufzeichnung und Bestätigung keine Objektkennung“ | `SPEC-441` Nr. 4 a) (4) |
| `PostgresObjectDeletionLogTest` | „Objektaufzeichnung und Bestätigung verwenden denselben Schlüssel“ | `SPEC-441` Nr. 4 a) (4) |

Die folgenden PostgreSQL-Methoden trugen die Zusagen am Stand `c93659bb9`, jeweils mit `PASS`. Die Vertragsmethode
für Objekte und Relationen führt `PERS-CT-04`, `PERS-CT-18`, `PERS-CT-20` bis `PERS-CT-22` und `ISO-06` aus.
Die Befehlsvertragsmethode führt `PERS-CT-01`, `PERS-CT-08`, `PERS-CT-17` bis `PERS-CT-19` sowie
`ISO-01` und `ISO-03` aus.

| PostgreSQL-Klasse | Methode | Orakel |
|---|---|---|
| `ObjektUndRelationsspeicherIntegrationTest` | „bySource und byTarget blättern mit after nach der vorzeichenlosen Kennung“ | Relation · Seiten, Quell- und Zielwahl, Byteordnung |
| `ObjektUndRelationsspeicherIntegrationTest` | „fehlendes Ziel, Ziel nur im anderen Mandanten und zweite Relation bei max 1 sind RELATION_INVALID“ | Relation · Referenz/Kardinalität |
| `ObjektUndRelationsspeicherIntegrationTest` | „ein Datensatz mit dem Mandanten B ist im Mandanten A eine ScopeViolation, ohne etwas zu schreiben“ | Geltungsraum · Objektargument ohne Speicherwirkung |
| `ObjektUndRelationsspeicherIntegrationTest` | „der Persistenzadapter aendert die Zeile eines anderen Mandanten nicht, auch ohne vorheriges Lesen“ | Geltungsraum · Objektzustand/Update |
| `ObjektUndRelationsspeicherIntegrationTest` | „delete prüft die Version, meldet ein referenziertes Objekt und entfernt Objekt und Historie“ | Objektlöschung · Version, Referenz, Live und Historie |
| `ObjektUndRelationsspeicherIntegrationTest` | „find und between nennen allein die Relation des eigenen Mandanten“ | Relation · Schlüssel, beide Enden, vorhandener/fehlender Treffer |
| `ObjektUndRelationsspeicherIntegrationTest` | „eine Operation mit dem Mandanten B in TENANT von A ist eine ScopeViolation ohne Kennung“ | Geltungsraum · Transaktionsbereich |
| `ObjektUndRelationsspeicherIntegrationTest` | „page nennt die Objekte des Typs im Mandanten aufsteigend nach der vorzeichenlosen Kennung“ | Objektseite · Cursor, Seitenform, Byteordnung |
| `ObjektUndRelationsspeicherIntegrationTest` | „die Zeile eines Objekts trägt Mandant und schemaVersion, auch in der Historie“ | Objekt und Historie · Zustandsrundweg |
| `ObjektUndRelationsspeicherIntegrationTest` | „ein doppelter Schluessel der Relation ist keine RELATION_INVALID“ | Relation · Altform der Eindeutigkeit · Slice 448 |
| `ObjektUndRelationsspeicherIntegrationTest` | „eraseTenant entfernt höchstens limit Relationen des Mandanten aus allen Tabellen und lässt B“ | Relation · Tilgungsmenge und Restlimit |
| `PersistenzVertragsfaelleTest` | „CommandStore erfüllt den Persistenzvertrag und weist eine Grenze von null ab“ | Befehlsaufzeichnung und -bereinigung · PERS-CT-01/08/17/18/19, ISO-01/03 |
| `PersistenzVertragsfaelleTest` | „Objekt- und Relationsverträge gelten mit RESTRICT und ohne ausdrückliche Löschaktion“ | Relation/Objekt/Löschprotokoll · PERS-CT-04/18/20/21/22, ISO-06 |
| `PostgresCommandLockIntegrationTest` | „direktes put wartet auf die Sperre des noch unbelegten Schlüssels“ | Befehlsaufzeichnung · Warten am unbelegten Schlüssel |
| `PostgresCommandLockIntegrationTest` | „Mandant Aufrufer Operation und Kennung bilden unabhängige Sperren“ | Befehlsaufzeichnung · unabhängige Schlüssel |
| `PostgresCommandStoreIntegrationTest` | „CommandStore löscht auch innerhalb einer Mikrosekunde strikt vor der Grenze und älteste zuerst“ | Befehlsbereinigung · exakte Zeitgrenze, älteste zuerst und Limit |
| `PostgresCommandStoreIntegrationTest` | „CommandStore bewahrt Nanosekunden beim Schreiben und Ersetzen“ | Befehlsaufzeichnung · Zeit-Rundweg und Ersetzung |
| `ProvisionierungsspeicherIntegrationTest` | „bySource ordnet die Kennung als vorzeichenlose Bytefolge, auch mit gesetztem höchsten Bit“ | Relation · Byteordnung |
| `ProvisionierungsspeicherIntegrationTest` | „byTarget liefert allein die Relationen des eigenen Mandanten“ | Relation · Ziel und Mandant |
| `ProvisionierungsspeicherIntegrationTest` | „delete entfernt allein bei passender Version“ | Relation · passendes/abweichendes expectedVersion |
| `ProvisionierungsspeicherIntegrationTest` | „bySource blättert mit after aufsteigend nach relationId, ohne den Cursor und ohne Wiederholung“ | Relation · Seitenfolge |
| `ProvisionierungsspeicherIntegrationTest` | „bySource liefert allein die Relationen der Quelle im eigenen Mandanten“ | Relation · Quelle und Mandant |
| `ObjektUndRelationsspeicherIntegrationTest` | „forUpdate hält die Objektzeile bis zum Commit der lesenden Transaktion“ | Objektzeilensperre · kontrollierte Leseoperation, blockierter Schreibzugriff, Freigabe am Commit |
| `ObjektUndRelationsspeicherIntegrationTest` | „Objektlöschung entfernt den Berechnungsstand erst bei passender Version“ | Altobjekt · Berechnungsstand bei veralteter Version und im erfolgreichen Löschcommit |
| `PersistenzVertragsfaelleTest` | „Doppelter Schlüssel einer registrierten Relation meldet UNIQUENESS_VIOLATED“ | Registrierte Relation · gewöhnliche Eindeutigkeit am echten Primärschlüssel |

**Nativer Lauf der Nacharbeit.** `make integration-test-blf-persistence-postgresql` endete auf
`c93659bb9` am 2026-12-16 um 05:11 MEZ mit Exit 0. Der PostgreSQL-Bericht zählt 142 Methoden in 30 Suiten,
ohne SKIP oder Fehler. Die Integration schrieb ihren Stempel, der Generator übernahm seinen gültigen Stempel.
Die weiteren Methoden belegen die Regression der übrigen Adapterpfade. Versionsherkunft gehört zum eigenen Port.

### Gezielte Gegenproben

| Fehlerklasse | Fall und beobachteter Ausgang | Prüfstand |
|---|---|---|
| Unpassender Transaktionsbereich | `ObjektUndRelationsspeicherIntegrationTest` „eine Operation mit dem Mandanten B in TENANT von A ist eine ScopeViolation ohne Kennung“. | `a0292fbb4`, PostgreSQL PASS |
| Abweichender Mandant im Argument | Die vier oben benannten Argumentmethoden erwarten `ScopeViolation` und ein leeres Auftragsprotokoll. | `eb8e1ea95`, Unit JDK 21 und 25, PASS |
| Veraltete Objektversion | `PostgresObjectStoreTest` „Änderung schreibt nur bei passender Version in die Historie“ beobachtet `false` ohne Historienauftrag. | `eb8e1ea95`, Unit JDK 21 und 25, PASS |
| Veraltete Relationsversion | `PostgresRelationStoreTest` „Löschen liefert den Treffer zum Versionsvergleich“ beobachtet `false` beim veralteten Stand. | `eb8e1ea95`, Unit JDK 21 und 25, PASS |
| Referenzfehler beim Löschen | `PostgresObjectStoreTest` „Löschen meldet beide Referenzformen als OBJECT_REFERENCED“ prüft den fachlichen Fehler für beide Serverzustände. | `eb8e1ea95`, Unit JDK 21 und 25, PASS |
| Fehlendes Relationsende oder Kardinalität | `PERS-CT-04` prüft fehlende Quelle und fehlendes Ziel je einzeln sowie die zweite Relation bei `max` 1. Der Ausgang ist `RELATION_INVALID`. | `a0292fbb4`, PostgreSQL PASS |
| Andere Eindeutigkeit und sonstiger Serverfehler | `PostgresRelationStoreTest` hält `UNIQUENESS_VIOLATED` für den anderen eindeutigen Index und die identische Ausnahme für den übrigen Serverfehler. | `eb8e1ea95`, Unit JDK 21 und 25, PASS |
| Fehlender Treffer und exklusive Seitengrenze | Die native `find`-/`between`-Methode beobachtet `null`. Die nativen Objekt- und Relationsseiten lassen die Cursorzeile aus und liefern am Ende eine leere Seite. | `a0292fbb4`, PostgreSQL PASS |
| Tabellengrenze und Restlimit | `PostgresRelationStoreTest` „Tilgung gibt jeder Tabelle das verbleibende Limit weiter“ beobachtet das Ende der Aufträge bei verbrauchtem Limit. | `eb8e1ea95`, Unit JDK 21 und 25, PASS |
| Unbelegter Befehlsschlüssel | `PostgresCommandLockIntegrationTest` „direktes put wartet auf die Sperre des noch unbelegten Schlüssels“ beobachtet das Warten bis zur Freigabe. | `a0292fbb4`, PostgreSQL PASS |
| Zeitgrenze der Befehlsbereinigung | `PostgresCommandStoreIntegrationTest` hält eine Aufzeichnung exakt an der Grenze und löscht nur ältere. | `a0292fbb4`, PostgreSQL PASS |
| Digest ohne passenden Objektbezug und Wiederholung | `PERS-CT-17` hält die übrigen Felder und die Zeilen ohne den Objektbezug. Wiederholter Entzug wirkt idempotent. | `a0292fbb4`, PostgreSQL PASS |
| Wiederholter oder unbekannter Löschprotokollschlüssel | `PERS-CT-22` hält ersten Zeitpunkt, Reihenfolge und Fortbestand des Protokolls. Wiederholte oder unbekannte Bestätigung bleibt wirkungslos. | `a0292fbb4`, PostgreSQL PASS |
| Belegte Altobjektzeile | Die Schreibtransaktion wartet nach erfolgreicher Kontrolllese auf den Halter; nach dessen Commit speichert sie die neue Version. | `c93659bb9`, PostgreSQL PASS |
| Berechnungsstand bei veralteter Version | Die veraltete Version lässt Objekt und Marker stehen. Die unabhängige Lese-Transaktion sieht beide bis zum erfolgreichen Löschcommit. | `c93659bb9`, PostgreSQL PASS |
| Doppelter Schlüssel im registrierten Typ | Der wiederholte Relationsschlüssel meldet `UNIQUENESS_VIOLATED`. Die festgeschriebene Relation bleibt vollständig erhalten. | `c93659bb9`, PostgreSQL PASS |

**JDBC-Ausnahme.** Eine Ausnahme setzt eine nach JaCoCo tatsächlich verzweigungsfreie Klasse und einen
Integrationsträger für ihre gesamte Wirkung voraus
([ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 8,
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 6). Ist 338 der erste solche Slice, trägt der
Plan vor dem Code den konkreten Pfad und Integrationsbeleg, den Gate-Eintrag, Auswertung und Bericht sowie
Exit 2 für Zweig, fehlende übersetzte Klasse oder unzulässiges Modul. Dazu gehören die Fälle in
`make coverage-fixtures` und die Festlegung in `SPEC-537` und `SPEC-539`. Die vorhandenen Klassen des
Gegenstands enthalten Verzweigungen. Die Eignung einer neuen Naht wird am übersetzten Stand geprüft. Eine Klasse
ohne vollständigen Integrationsbeleg bleibt im Nenner.

Eine schmale Umsetzung allein für den bereits berechneten Befehlssperrschlüssel kann sich auf
`PostgresCommandLockIntegrationTest` und `PERS-CT-08` stützen. Aufruferkodierung, Schlüsselbildung und Wahl des
Auftrags bleiben in der gemessenen Adapterlogik. Eine Umsetzung, die eine Altobjektzeile sperrt, Berechnungsstände
bei der Löschung entfernt oder beim Anlegen registrierter Relationen die gewöhnliche Eindeutigkeit abbildet,
braucht einen entsprechenden PostgreSQL-Nachweis vor der Ausnahme.

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [slice-328](../done/slice-328-abdeckungsziel-mit-durchstichen-entscheiden.md)
liegt in `done/`, und seine Folge-ADR zu
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ist `Accepted`;
[slice-348](../done/slice-348-registrierte-objekte-der-postgresql-persistenz-abdecken.md) liegt in `done/`.
Der Modul-WIP-Platz nach [Welle §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei. In `wave-004-kern`
liegt kein Slice derselben Komponente (slice-317, slice-321) in `in-progress/`. Der Implementer gleicht §3 vor dem
Start mit dem neuen Stand der gemeinsamen Nähte und der Startmessung ab.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ein Liefer-Punkt braucht eine Änderung des Portverhaltens
  oder einen Umbau außerhalb der Nähte in §3. Auch ein Gegenstand für mehrere Reviews geht zur Zerlegung zurück.
  Der Planner grenzt dann die Klassen nach ihren Verträgen ab und führt den erforderlichen Umbau mit Träger.
- `in-progress` → `open` (blockiert): Ein Slice aus `wave-004-kern`, der dieselbe Komponente ändert, geht nach
  `in-progress/`; dieser Slice wartet auf dessen Closure, weil seine Fälle sonst einen Stand prüfen, der gerade
  wechselt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, die Untergrenze ist nach der Sperrklinke angehoben, und die
Closure-Notiz verankert Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Ziel von 80 % ist mit Fällen zu Zusagen der Spezifikation nicht erreichbar, weil ungedeckte Zeilen keine Zusage
  tragen oder nur bei einem Fehler des Werkzeugs laufen.
- Ein Fall zeigt ein Verhalten gegen die Spezifikation; der Befund braucht einen Träger, bevor das Modul das Ziel
  erreichen kann.
- Ein Fake nimmt eine Datenbankwirkung vorweg, die der Unit-Fall damit nicht beobachtet. §3 fordert daher
  getrennte Nachweise für fachliche Adapterentscheidungen und für die PostgreSQL-Wirkung.
- Der erste JDBC-Ausschluss vergrößert den Schnitt um das Gate. Ob die Pflicht greift, wird vor dem Code anhand der
  §3-Fallmatrix und am übersetzten Stand geprüft. Eine Klasse ohne vollständigen Integrationsbeleg bleibt im Nenner.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

**Veröffentlichter technischer Stand.** `c1f57fcaf` enthält die Testnähte, 30 neue Unit-Fälle in sechs
Kotlin-Dateien, die gültigen Stempel und die Untergrenze von 50 %. `make gates` endete für diesen Commit mit Exit 0.
Der Nachweisabgleich folgt der auf `main` veröffentlichten Regel in `5e1bb0858`. Die Nacharbeit ergänzt drei
native Methoden in zwei bestehenden Integrationsklassen und ihre Sensorbindung. Der Diff zu `c1f57fcaf` hält
die Produktionsquellen unverändert. `c93659bb9` trägt die native Nachprüfung und die daraus erzeugten Stempel
stehen mit dem Beleg in §3.

**Geltungsgrenzen.** Die Altform des doppelten Relationsschlüssels hat ihren Träger in
[slice-448](../open/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
Nr. 19. §3 benennt die Grenzen des nativen Orakels und die Unit-Fälle für die zugehörigen Adapterentscheidungen.
Alle JDBC-Klassen zählen zur Abdeckung. Die Folgepflicht zum ersten JDBC-Ausschluss bleibt in Welle §5.

### Abschluss und Prüfbelege

Der technische Lieferdiff `239a7b092..c1f57fcaf` umfasst laut `git diff --stat` 26 Dateien. Dazu zählen fünf
Produktivdateien der vorgesehenen Testnähte, sechs Kotlin-Unit-Dateien, die Sensorbindungen, die Untergrenze,
Matrix, echte Stempel und Plan-/Review-Dokumente. Der Nachzug auf `4b5ef3c3b` ergänzt in den vorhandenen
PostgreSQL-Testdateien die Objektzeilensperre, die gemeinsame Sichtbarkeit der Löschung am Commit und den
regulären Eindeutigkeitsfehler. Der gezielte Lauf auf `c93659bb9` bestätigte 142 Tests in 30 Suiten ohne
Auslassung. Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergab keinen E2E-Auslöser.

Die unabhängige [Abschlussverifikation](../../../reviews/2026-12-16-slice-338-abschluss-verifikation.md)
hält die Fallzuordnungen und Grenzen fest. Das
[Code-Review](../../../reviews/2026-12-16-slice-338-teillieferung-review.md)
bestätigt die Testnähte. Die [Nachschau](../../../reviews/2026-12-16-slice-338-abschluss-review.md) bestätigt die
drei nativen Ergänzungen.
Die auf `5e1bb0858` veröffentlichte Nachweisregel ist in der Fallmatrix verwirklicht. Der Validator ist für den
unveränderten öffentlichen Speichervertrag ohne neue Anwenderwirkung nicht anwendbar.

Die Persistenzabdeckung stieg von 43,1 % auf 50,7 % bei vollständigem Klassennenner. Die Sperrklinke hob die
Untergrenze auf 50 % an. Das Modulziel bleibt bei der nachfolgenden Persistenzreihe.

### Risikoausgänge

- **Eingetreten.** Der Lieferstand liegt unter 80 % Modulabdeckung. Die Folge beginnt beim
  [Auftragsspeicher](../in-progress/slice-349-auftraege-der-neuberechnung-in-der-postgresql-persistenz-abdecken.md)
  und trägt das Gesamtziel bis Slice 350.
- **Entfallen.** Das Review der Testnähte fand im Lieferdiff keinen abweichenden Speichervertrag. Die Grenze der
  Altform des doppelten Relationsschlüssels hat ihren in §3 und §7 benannten Träger.
- **Entfallen.** Die Fallmatrix unterscheidet den vom Adapter erteilten Auftrag und die real beobachtete
  PostgreSQL-Wirkung. Beide Träger sind für die gelieferten Zusagen benannt.
- **Entfallen.** Alle JDBC-Klassen zählen im Modul. Welle §5 weist die erste Gate-Auswertung Slice 341 zu.

### Lerneintrag und Beobachtungs-Register

Beim Test einer neuen Speichernaht zeichnet das Orakel den weitergereichten Mandanten auf. Eine reguläre Gegenprobe
beobachtet die Abweisung eines unzulässigen Geltungsraums vor dem ersten Speicherauftrag. Bei gelesenen Seiten
hält das PostgreSQL-Orakel die Sortierung und der Unit-Fall beobachtet die Weitergabe von Anker und Limit.

- [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-338.md)
- [Kommentar und Fallkörper](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-338.md)

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice berührt Testquellen und die
Untergrenzen in Spezifikation und Gate-Konfiguration.

**Vorgelagert — offene Beobachtungen sichten:** Register am Hauptstand `e0b00f807` abgeglichen.
`BEO-ALL/fitness-mutation-wirkungslos` (offen, 1×) bindet ausgewählte Code-Mutationen an den Wegwerfstand.
`BEO-ALL/slice-ueber-der-grenze-der-liefer-punkte` (offen, 1×) hält die Grenze der Liefer-Punkte.
`BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung` (offen, 1×) bindet die Bezugsgröße an die Folge-ADR von Slice 328.
`BEO-ALL/verhalten-erst-im-ganzen-weg` (offen, 1×) trennt die Nachweise. §3 benennt die Integrationseinheit für
die Datenbankwirkung. `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (offen, Schwelle erreicht) geht an den
Lese-Schritt der Wellen-Closure. Aufnahme und Prüfmaßstab stehen in Welle §5, Regeln 6 und 7.
Verkörpert und weiter zu beachten sind `BEO-ALL/tragende-stelle-ohne-fall`,
`BEO-ALL/erwartungsmenge-aus-dem-ist-abgeleitet` und `BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`.
Die Zustandsmatrix nennt die beobachtbare Folge zu jedem Satz der Portverträge.

Alle berührten Sub-Areas GF.
