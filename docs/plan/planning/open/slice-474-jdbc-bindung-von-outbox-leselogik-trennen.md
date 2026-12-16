# Slice slice-474: JDBC-Bindung von der Outbox-Leselogik trennen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) ·
[LH-QA-02](../../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf) ·
[ADR-0038](../../adr/0038-postgresql-als-produkt-des-persistenzadapters.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 und 6.

**Berührte Spec-Stellen:** [SPEC-441](../../../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler)
Nr. 5 als bestehender Outbox-Vertrag.
[SPEC-537 und SPEC-542](../../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge)
als bestehende Nachweisregeln.

**Verantwortlich:** —.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Auswertung vorhandener Outbox-Zeilen lässt sich in ausstehenden Leseseiten und bei der
Einzelspur mit fachlichen Eingaben prüfen. Der schmale PostgreSQL-Zugriff kommt als physische Klassenausnahme
in Betracht, wenn der konkrete Klassenpfad alle bestehenden Nachweisbedingungen erfüllt.

Die PostgreSQL-Persistenz verwendet bereits lokale Nähte aus Slice 338, 339, 340, 347, 348 und 349.
Das Inventar in §3 erfasst Statement-Aufrufe über das Modul. Der erste Schnitt liefert eine funktionierende
Beispielstruktur für Kundennutzen und Testbarkeit an zwei zusammengehörigen Lesepfaden der Outbox.

**Abgrenzung**

- Die Änderung zieht bestehende Auswahl, Zeit- und Wertabbildung aus dem JDBC-Lesecode heraus. SQL-Aussagen,
  Schema, Portvertrag, Verbindungsherkunft, Transaktionsgrenzen und Fehlerausgänge folgen dem Bestand.
- Einfügen, Versand- und Bearbeitungsmarken sowie Löschzugriffe verbleiben im Bestand. Sie haben eigene
  fachliche Orakel und würden den vorbereitenden Leseschnitt ausweiten.
- Eine JDBC-Klassenausnahme richtet sich nach
  [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 7 und 8 sowie SPEC-537 Anm. 8 Nr. 5 a). Fachliche
  Logik zählt in der Unit-Messung, die Moduluntergrenze folgt dem Bestand. Das 80-%-Ziel und der Starttrigger von
  [Slice 350](slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md#4-trigger) gelten.
- Die modulweite Umstellung ist ein separater Planungsgegenstand. Der Schnitt liefert ein überprüftes Muster.
  [Welle 011 §6](../wave-011-testabdeckung.md#6-out-of-scope-für-diese-welle) begrenzt die Welle auf ihre Testarbeit.
  Die beschlossene Anlage erfolgt als eigener offener Slice außerhalb dieser Welle.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Ausstehende und noch nicht bearbeitete Seiten sowie die Einzelspur verwenden ein typisiertes internes
      Kotlin-Interface. Die JDBC-Implementierung führt den bestehenden Zugriff aus und liefert Rohwerte.
      Fachliche Auswahl, Grenz- und Wertabbildung bleiben in reinen, ohne JDBC ausführbaren Regeln.
- [ ] Unit-Fälle belegen die Übernahme zulässiger Zeilen bis zum fachlichen Limit, das Fortsetzen beim bestandsmäßig
      übersprungenen Ursprungswert, die Abbildung der Bestandsformate und die vorhandene Spur oder `null`.
      `make coverage-check` hält Vorher- und Nachherwerte auf der bestehenden Messbasis fest. Der Verifier
      prüft für eine mögliche Ausnahme den eindeutigen Klassenpfad, tatsächlich null JaCoCo-Zweige und den
      konkreten nativen Träger. Bei fehlender Qualifikation bleibt die Klasse im Modulzähler.
- [ ] Die echte PostgreSQL-Integration bestätigt bestehende Datenbankwirkungen für Keyset, Unter-Mikrosekunden,
      Altformate und Einzelspur nach dem Versand. Die betroffenen Operationen nutzen dieselbe mandantengebundene,
      vom Aufrufer gehaltene Transaktionsverbindung. Cursor- und Ressourcenlebensdauer entsprechen dem Bestand.
- [ ] `make gates` ist auf dem exakten Lieferstand grün.
      Unit-Stempel und alle Integrations- und Generatorstempel sind gültig.
- [ ] Eigenständige Review- und Verifier-Berichte liegen in `docs/reviews/`.
- [ ] Die Sensoren weisen geänderte Fallbindungen im selben Commit aus. Die öffentliche Schnittstelle bleibt stabil.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag und dem Ausgang der Registerprüfung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang. Die drei Paarungen prüft die nächste zuständige Wellen-Closure.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

Alle Kotlin-Pfade in der Tabelle beziehen sich auf das Modul `blf-persistence-postgresql` und sein bestehendes
Paket `io.github.pt9912.openiam.blf.persistence.postgresql`. Neue Dateinamen sind Vorschläge für den Architect.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `src/main/…/PostgresOutboxStore.kt` | refactor | Bestandsaufrufe von `unsent`, `unhandled` und `trace` an die interne Lesenaht anschließen. |
| `src/main/…/OutboxReadAccess.kt` und `src/main/…/JdbcOutboxReadAccess.kt` | neu | Internes Kotlin-Interface und separat übersetzte JDBC-Implementierung. Die vorhandenen Selects, Parameterbindung, JDBC-Cursorsteuerung sowie Spalten- und Metadatenbindung am Adapterrand halten. |
| `src/main/…/OutboxReadValues.kt` | neu | Rohwerte für Zeit, Ursprünge und Bestandsformate fachlich auswerten. Nur die zwei gewählten Zugriffe verwenden die tatsächlich gemeinsamen Projektionsschritte. |
| `src/test/…/PostgresOutboxReadTest.kt` | neu | Reiner Fake der Lesenaht und eigenständige Orakel für die bestehende Auswahl und Abbildung nach SPEC-441 Nr. 5. |
| `src/integration/…/PostgresOutboxStoreIntegrationTest.kt` | bei Beleglücke ergänzen | Vorhandene native Keyset-, Altformat- und Versandfälle ausführen. Datenbankwirkung einer in §2 verlangten Operation ergänzen, falls sie kein bestehender Fall beobachtet. |
| [Sensorindex](../../../../harness/README.md#sensors-feedback-gates) und [Unit-Sensor](../../../../harness/sensors/test.md) | update | Neue Fallbindung dokumentieren. Wird ein nativer Fall ergänzt, zusätzlich den [Integrationssensor](../../../../harness/sensors/integration-test.md) nachziehen. |
| [`tools/repo/coverage/jdbc-ausnahmen.tsv`](../../../../tools/repo/coverage/jdbc-ausnahmen.tsv) | bedingt | Ausschließlich eine tatsächlich qualifizierte und nativ belegte Klasse nach SPEC-537 mit Quellenpfad und Grund eintragen. |
| `stempel/` | Läufe schreiben | Aktuelle, ausschließlich vom bestandenen Target erzeugte Einheiten liefern. |

| Bestehender Eingang | Unit-Orakel | PostgreSQL-Orakel |
|---|---|---|
| Seite ohne Cursor oder Fortsetzung, zulässige Zeile und übersprungener Ursprungswert, Limit 0 und positives Limit | Reihenfolge, Filterergebnis und exakte Abbruchgrenze auf typisierten Werten prüfen. | Der Keyset-Bestandsfall beobachtet Zeit- und UUID-Reihenfolge. Portfälle prüfen den vorhandenen Filter für auszuwählende Zeilen. |
| Einzelspur fehlt oder ist nach dem Versand noch vorhanden | Abwesendes Ergebnis, vorhandene fachliche Ursprünge, exakte Zeitwerte und persistierten Digest prüfen. | Der Versand-Bestandsfall beobachtet den vorhandenen Spurbestand mit entferntem Nutzinhalt. |
| Gültiges Text-, JSONB- oder Bytea-Bestandsformat der jeweiligen Spalten | Gültige Nutzwerte und vorhandene Regeln für die Herkunftsabbildung aus Rohwerten prüfen. | Bestehende JSONB-/Bytea-Läufe lesen die tatsächlichen PostgreSQL-Spaltentypen einschließlich der bestehenden Konvertierung. |

Das Interface bietet die bestehenden Leseoperationen mit typisierten Eingaben und Rohwerten an. `PostgresOutboxStore`
nutzt produktiv die JDBC-Implementierung an der Verbindung der laufenden Transaktion. Unit-Tests setzen einen Fake
ein, der dieselben Rohwerte liefert. `Connection`, `PreparedStatement` und `ResultSet` bleiben auf JDBC-Seite.
Die Leseseite wertet die geordnete Folge aus, bis genug fachlich verwendbare Zeilen vorliegen. Der Zugriff auf
diese Folge bleibt an den Ressourcenbereich von Statement und Resultset gebunden. Der Architect
bestätigt die SQL-Aussagen und Parameterreihenfolge, die vorhandene Abbruchgrenze, `fetchSize`, die Cursorbindung,
die Fehlerabbildung und die gleiche Transaktion. Rohwerte überleben den Cursor nur im fachlich benötigten Umfang.

**Bestandsinventar.** Auf dem veröffentlichten Stand `4fab466a3` verwenden 17 Kotlin-Hauptquelldateien im
konkreten Adapterpaket einen der drei Statement-Aufrufe. Die Suchtreffer zählen auch schon getrennte
JDBC-Implementierungen und belegen keine Eignung für Ausnahmen.

```bash
git grep -lE '[.](prepareStatement|createStatement|prepareCall)\(' 4fab466a3 -- \
  blf/adapters/driven/blf-persistence-postgresql/src/main/kotlin/io/github/pt9912/openiam/blf/persistence/postgresql
```

**Mögliche JDBC-Klassenausnahme.** Der Pfadname `JdbcOutboxReadAccess.kt` ist ein Plankandidat. Eine Aufnahme in
die bestehende Liste verlangt den eindeutigen repo-relativen Hauptquellpfad und den dazu passend aufgelösten
vollständigen JVM-Namen. JaCoCo weist der tatsächlich übersetzten Klasse null Zweige zu. Der Reviewer bestätigt,
dass sie den physischen Zugriff und die Zuordnung der Spalten trägt und fachliche Bedingungen oberhalb der Naht
gemessen werden. Der Verifier bindet den tatsächlich bestandenen PostgreSQL-Lauf mit Testmethode und Operation pro
ausgenommener Klasse. Die Messung hält Zeilen und Zweige je Klasse mit und ohne Ausschluss getrennt fest.

Sobald mehr als zehn JDBC-Klassen ausgenommen wären oder eine ausgenommene Klasse mehr als 50 gemessene Zeilen
hätte, ist die Reevaluierung nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) fällig.
Die Freigabe einer neuen Ausnahme ist bis zur Klassifikation
ein offener Ausgang. Die Neuordnung qualifiziert die Klasse erst durch die tatsächlichen Prüfbelege.

Der offene Slice 350 benennt den Outbox-Lesepfad bereits als möglichen Test- und Nahtträger. Vor dem Anspruch
dieses Slice halten Planner und Architect die konkrete Zuständigkeit für diese Quellpfade fest.
Im Testplan von 350 verbleiben die zugehörigen noch offenen vertragsbezogenen Orakel und seine eigene
Coverage-Abnahme. Die sechs lokalen Nähte aus den bereits abgeschlossenen Slices dienen als vorhandene Beispiele.

Der lokale 350-Versuch mit 2.279 von 3.206 Zeilen (71,0 %) und einem Rest von 286 Zeilen ist ein separater
Messstand. Darin sind bereits sechs Versuchsklassen mit insgesamt 92 ungedeckten Zeilen und null Zweigen
getrennt erfasst. Bei gleichen 2.279 gedeckten Zeilen läge der Nenner ohne diese sechs Einträge bei 3.298 und
der rechnerische Rest bei 360. Die Differenz von 74 Zeilen ist damit im Rest 286 bereits enthalten. §7 übernimmt
ausschließlich die Abnahmemessung dieses Umbaus. Slice 350 beurteilt die eigene Startfähigkeit am veröffentlichten
Stand.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Priorisierung als eigenständiger Slice liegt vor. Der Architect hat den
Leseschnitt gegen den veröffentlichten Bestand bestätigt. Die bestehende Outbox-Integration liefert einen
grünen Ausgangsbeleg und die erzeugte Coverage-Messung liefert Zähler, Nenner und Untergrenze desselben
Hauptzweigstands. Der Pfad- und Orakelabgleich mit Slice 350 ist verlinkt; kein beanspruchter Lauf schreibt auf
denselben Pfaden.

**Rückführungen**

- `in-progress` → `next`: Die JDBC-Naht lässt sich nur mit geänderter SQL-, Cursor- oder Transaktionssemantik
  bilden, oder ein weiterer fachlicher Pfad wird zur Voraussetzung. Der Planner und Architect schneiden erneut.
- `in-progress` → `open`: Eine nicht klassifizierte Differenz zum Ausgangsverhalten blockiert den Nachweis, oder
  der vorgesehene Bestandsträger ist fachlich ungeeignet. Ursache und Rückführungsbedingung in §6 festhalten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Alle drei Lieferpunkte sind belegt. `make test` und `make coverage-check` liefern die Unit- und Modulmessung.
Der technisch gebundene Lauf `make integration-test-blf-persistence-postgresql` prüft die echten Zugriffe.
Vorher und nachher stehen Zähler, Nenner, Untergrenze, beobachtete Testmethoden, Exit und Commits in §7.
Für jede eingetragene Klassenausnahme nennt §7 zusätzlich den Klassenpfad, die übersetzten JaCoCo-Werte und
den nativen Träger.
Das exakte Vollgate und der Stempelabgleich sind grün. `make integration-test` erneuert ungültige Stempel
der Integrations- und Generator-Einheiten nach SPEC-542 Anm. 10 Nr. 6 a). E2E-Pflichten folgen dem finalen Diff
nach SPEC-542 Anm. 10 Nr. 7. Nach unabhängiger Review und Verifikation schließt §7 mit einem Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine vorgezogene Projektion könnte SQL-Reihenfolge, Auswahlgrenze oder die Cursor-Lebensdauer verändern.
  Native Keyset-Fälle und Datei-Review prüfen die tatsächliche Abfolge. **Ausgang:** offen bis zur Closure.
- Die Formate der Bestandszeilen unterscheiden sich in der physischen Spaltenbindung. Native Altformat-Fälle
  binden die Interpretation an dieselben fachlichen Werte. **Ausgang:** offen bis zur Closure.
- Ein Messbericht kann die Wirkung bereits eingerechneter Versuchsausnahmen doppelt zuschreiben. Der getrennte
  Vorher-Nachher-Vergleich führt den Zähler, Nenner und die Einträge je Messstand. **Ausgang:** offen bis zur Closure.
- Eine Überschneidung mit Slice 350 würde dieselbe Änderung zweimal beanspruchen. Der Pfad- und Orakelabgleich
  vor dem Start hält die Zuständigkeit fest. **Ausgang:** offen bis zur Closure.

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

- **Was hat funktioniert:** Nach den Läufen befüllen.
- **Was ging anders als geplant:** Nach Review und Verifikation befüllen.
- **Steering-Loop-Eintrag:** Mit beobachtetem Ausgang befüllen.
- **Beobachtungs-Register:** Vorhandene Kennung und Beleg anführen oder Prüfung ohne Beobachtung vermerken.
- **Risiken aus §6:** Jeweils genau einen Ausgang ergänzen.
- **Nachweis:** Basis- und Technikstand, Tests, echte Exit-/Zeitangaben und Coverage-Zähler aus den Läufen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Repo-Sub-Area `*` (ALL) umfasst die Adapterpfade und die bereits
gebundenen Unit- und Integrationsprüfungen. Ports, Architektur und Sensorbindung bleiben Teil derselben Sub-Area.
Die einzige vorgesehene Änderung in der Sensorbeschreibung führt die neuen Fälle.

**Vorgelagert — offene Beobachtungen sichten:**
[`BEO-ALL/verhalten-erst-im-ganzen-weg`](../observations/BEO-ALL/verhalten-erst-im-ganzen-weg/state.md) ist offen
und führt einen Beleg. Die Beobachtung bindet die Datenbankwirkung an den nativen Lauf. Die bereits verkörperte
Regel
[`BEO-ALL/tragende-stelle-ohne-fall`](../observations/BEO-ALL/tragende-stelle-ohne-fall/state.md)
führt die Orakel für den bestehenden Zustand und seine Bedingungen.

Alle Sub-Areas sind GF gemäß [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
