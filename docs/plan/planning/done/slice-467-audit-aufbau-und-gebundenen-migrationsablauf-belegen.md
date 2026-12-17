# Slice slice-467: Audit-Zugangsgrenze und gebundene Migrationsübergaben belegen

**Lifecycle:** Das Verzeichnis zeigt den Zustand dieses Slice. Ein reines `git mv` wechselt ihn.
Maßgeblich ist das Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung),
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md),
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-482` Nr. 7 · `SPEC-458` Nr. 1 · `SPEC-256` Nr. 2 b)
(gebundene Planartefakte) · `SPEC-538` · `SPEC-539` · `SPEC-542` Anm. 10 Nr. 6 und 7.

**Verantwortlich:** Codex · Zweig: `slice-467`.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Vier Unit-Fälle belegen die öffentliche Auditkomposition vor der Initialisierung, einen verwendbaren
öffentlichen P-256-Prüfpunktschlüssel und die normalen Übergaben der gebundenen Migrationsvorbereitung
und -installation. Für die Migrationsübergaben bindet die Anwendung ihre vorhandenen JDBC-Operationen
über eine interne Katalog- und Sitzungsnaht an den bestehenden Ablauf.

[Slice 353](../done/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
trägt die bisherigen Offline-Audit- und Versionswechsel-Orakel. Slice 466 trägt Profil-Dateien und die
Erreichbarkeit des Quelllieferanten bei passenden Herkunftsplan-Dateien. Die neue Etappe beobachtet
die vollständige Vorbereitung bis zum Manifest sowie den Ablauf der Installation an der internen
Sitzungsnaht. Das Modulziel bleibt in [Welle 011 §3](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt)
bei 80 %.

Die bestehenden öffentlichen Java- und Kotlin-Aufrufe, der DDL-Einstieg und das Betriebsverhalten sind
die Vergleichsbasis für die interne Umstellung. Die Anwendung behält den regulären JDBC-Pfad. Reale
Sperren, Abfragen und Kataloggleichheit, SQL-/DDL-Wirkung, Commit und Rollback sowie Revisions- und
Installationswirkung zeigen die bestehenden Produktfälle. Der öffentliche Audit-Aufruf in diesem
Schnitt endet an der Initialisierungsprüfung. Die Signaturprobe zu den öffentlichen Schlüsseldaten
arbeitet mit einem vorhandenen Prüfvektor und Java-Signaturprüfung.

## 2. Definition of Done

- [x] Die über ihren öffentlichen Konstruktor aufgebaute Auditkomposition meldet vor der Initialisierung
      `NOT_INITIALIZED`. Die beobachteten Verbindungs- und Schlüsselzugriffe bleiben leer. Aus einem gültigen
      Betreiberbestand liefert der Dateileser den öffentlichen P-256-Schlüssel als X.509/SPKI mit Mandant,
      Schlüsselkennung, Algorithmus und den angegebenen Gültigkeitsdaten. Der Installationsbestand bleibt
      für diesen Mandantenschlüssel leer. Die Java-Signaturprüfung bestätigt den vorhandenen Prüfpunktvektor.
- [x] Die reguläre Migrationsvorbereitung öffnet an der internen Naht erst den Quell- und dann den Zielkatalog,
      prüft und schließt beide und schreibt das erwartete Manifest. Dieses enthält Revision, Quell- und
      Zielschema-Digests, die von der Naht gelieferten Katalogdigests sowie DDL- und Berichtsdigest.
      Die Installation verarbeitet die gebundenen Dateien an einer Sitzung. Die Probe beobachtet
      ausgeschaltetes Auto-Commit, den Aufruf für exklusiven Zugang mit der Tabellenmenge, die Reihenfolge
      Ausgangskatalog, unveränderter DDL-Text und Zielkatalog sowie Commit-Aufruf und Schließen.
- [x] `make test` belegt vier neue reguläre Fälle auf JDK 21 und 25. Die Matrix aus `make spec-abdeckung`
      und die Stempel stammen aus bestandenen Läufen. Sensorindex und Beschreibung nennen die Fallgrenzen.
      `make coverage-check` hält je Stand Zähler, Nenner, Zielrest und fällige Untergrenze fest.
      Bei unverändertem Ergebnis der Sperrklinke gilt 70 % weiter. Eine anhand des Lieferlaufs fällige
      Fortschreibung folgt dem bestehenden Verfahren.
- [x] `make gates` und `make stempel-check` sind für den Lieferstand belegt. Bei fehlendem oder ungültigem
      Integrations- oder Generatorstempel folgt `make integration-test` nach der bestehenden Regel.
- [x] Die Änderungen unter `referenzanwendung/` lösen die Slice-E2E aus. Die derzeitigen Targets
      `make e2e-embedded` und `make keycloak-e2e-embedded` laufen je einmal und nacheinander nach dem
      letzten Merge von `main` in den Zweig und vor dem Merge nach `main`. Die vorhandenen Berichte
      belegen die Registry- und Herkunfts-Durchstiche mit ihrem regulären JDBC-Pfad. §7 nennt je Target
      Exit 0 und Commit. Weitere Eingangsänderungen lösen die Wiederholung nach `SPEC-542` aus.
- [x] Reviewer und Verifier prüfen aus getrennten Kontexten. Beide Berichte unter `docs/reviews/`
      nennen ihren Stand, die Orakelgrenzen und den Abgleich der JDBC-Adapterstrecke. Die Verifikation
      hält erwartete und tatsächlich beobachtete Ausgänge der Gegenproben sowie Gate-Herkunft fest.
- [x] §7 trägt den Lerneintrag, den Ausgang der Registersichtung und je Risiko einen belegten Ausgang.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Alle vier technischen Dateien liegen unter
`referenzanwendung/src/{main,test}/kotlin/io/github/pt9912/openiam/referenzanwendung/`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `src/main/` · `RegistryTextUpgrade.kt` | update | Interne Katalog- und Sitzungsnaht für die bestehende JDBC-Strecke. |
| `src/test/` · `RegistryTextUpgradeTest.kt` | update | Manifestbindung und regulärer Sitzungsablauf. |
| `src/test/` · `AuditOfflinePruefungTest.kt` | update | Öffentlicher P-256-Bestand und Prüfpunktvektor. |
| `src/test/` · `komposition/AuditVerificationCompositionTest.kt` | update | Öffentlicher Weg vor Initialisierung. |
| `harness/README.md` §Sensors, `make test` | update | Bindung der neuen Audit- und Migrationsfälle. |
| `harness/sensors/test.md` §Testbindung der Referenzkomposition | update | Unit-Orakel und ihre Grenze. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Matrix und Stempel aus gültigen Läufen. |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` | bei Anhebung | Sperrklinke und Historie. |
| Wellenplan und Roadmap | bei Anlage | Messbasis, Reihenfolge und Zielrest. |
| `docs/reviews/` und Beobachtungs-Register | ergänzen | Getrennte Berichte und fällige Evidence. |

Die bestehenden `RegistryTextUpgrade.prepare` und `install` sowie der gemeinsame Herkunftspfad
über `prepareBound` und `installBound` binden die interne Naht an ihre JDBC-Verbindung.
Die vorhandene Operation für exklusiven Zugang hält Arbeit und DDL-Übergabe in derselben
Statement-Klammer. Der Review vergleicht die Reihenfolge von Kataloglesungen, Sperranforderung,
DDL, Commit, Rollback und Ressourcenfreigabe gegen den bisherigen JDBC-Ablauf. Fehlerbehandlung und
Revisionsprüfung behalten ihre bestehenden Träger und Fehlergrenzen. Die Naht ist modulinternes
Testmittel für den vorhandenen Pfad.

### Satz- und Zustandsmatrix

| Eingang und Gegenstand | Orakel im Unit-Fall | Tragende Stelle oder Grenze |
|---|---|---|
| Audit vor Initialisierung | `NOT_INITIALIZED`, ohne Verbindung und Schlüsselabfrage. | `SPEC-482` Nr. 7. |
| Öffentlicher P-256-Eintrag | SPKI, Kennung, Geltungsraum, Algorithmus, Gültigkeitsdaten. | `SPEC-458` Nr. 1. |
| Vorhandener Prüfpunkt | Der gelesene Schlüssel verifiziert den Vektor. | Java-Signaturprüfung. |
| Normale Vorbereitung | Beide Katalogübergaben und gebundene Manifestfelder. | `SPEC-256` Nr. 2 b). |
| Normale Installation | Eine Sitzung für Ausgang, DDL, Ziel, Commit und Schließen. | Sitzungsnaht. |
| JDBC-, Fehler- und Transaktionswirkung | Physischer Katalog, Sperren, DDL und Rollback. | Native Pflichtfälle. |

Beim Schlüsselbestand beobachtet der Test die hinterlegten Gültigkeitswerte. Die zeitliche
Schlüsselwahl, Widerruf, Signierung durch den Betreiber und die Verifikation einer ganzen
Audit-Kette gehören zu den bestehenden Fällen. `AuditVerifierDurchstichTest` trägt die
Produktprüfung. Die Installationsprobe hält Ablaufschritte und DDL-Text an der beobachteten
Sitzungsnaht fest. `RegistryTextUpgradeDurchstichTest` und
`ObjectVersionProvenancePostgresTest` tragen die echte Katalog-, Installations- und
Rollback-Wirkung. Die Reviewer-Vorprüfung des Messdiffs meldete keinen fachlichen Blocker.
Für die Nahtbeobachtung der Installation entfiel der zu breite Tag vor dem kombinierten
Messlauf. Review und Verifikation des Lieferstands bleiben eigene Prüfschritte.

Gezielte Gegenproben in einer separaten Kopie prüfen die wesentlichen Orakel. Beispiele sind
ein abweichender Quell- oder Zieldigest in der Testbeobachtung des erzeugten
Manifest, eine veränderte DDL-Übergabe und eine beim uninitialisierten Audit aufgerufene
Zugriffsnaht. Die Gegenproben prüfen die vorhandenen Orakel. Reale Datenbankwirkung bleibt
Gegenstand der Durchstiche.

### Vorabmessung und Zielrest

| Stand | Gedeckte Unit-Zeilen | Untergrenze | Rest bis 80 % |
|---|---:|---:|---:|
| Veröffentlichter Stand `2df74c336`, technisch auf `a8f98681b` vermessen | 857/1.187 (72,1 %) | 70 % | 93 |
| Isolierter Audit-Versuch auf derselben Basis | 865/1.187 (72,8 %) | 70 % | 85 |
| Isolierter kombinierter Versuch mit interner Migrationsnaht | 899/1.209 (74,3 %) | 70 % | 69 |

Beide Vorabläufe endeten mit Exit 0. Der kombinierte Versuch enthält die vier regulären
Fälle auf beiden JDKs. Die Nachschau vergleicht die gelesenen Manifestwerte und bestätigt denselben Messwert.
Der Veröffentlichungscommit ergänzt zur Messbasis die Closure-Dokumentation. Gegenüber dem technischen
Ausgang wachsen Zähler und Nenner um 42 und 22 Zeilen. Bei 1.209 gemessenen Zeilen sind 968 gedeckte Zeilen
für 80 % nötig.
Damit sinkt der Zielrest netto um 24 Zeilen auf 69. Die Matrix des kombinierten Laufs
meldet 2.347 Fälle mit Kennung, 504 Festlegungen ohne Nachweis und 0 Befunde.
Die Sperrklinke bleibt mit 70 % erfüllt. Startabgleich und Lieferlauf bestimmen die Werte
erneut anhand des veröffentlichten beziehungsweise zusammengeführten Stands.

## 4. Trigger

**Start** (`next` → `in-progress`): Slice 466 liegt in `done/` auf dem veröffentlichten `main`;
der Referenz-Modulplatz nach [Welle 011 §5](../wave-011-testabdeckung.md#5-abhängigkeiten) ist frei.
Der Pfadabgleich hält die Migrationsquelle und die gemeinsam erzeugten Nachweise gegen den
veröffentlichten Stand und die laufenden Slices. Der Startabgleich verankert die Vergleichsmessung
und den gemessenen Modulrest.

**Rückführungen**

- `in-progress` → `next`, wenn das Orakel eine eigene öffentliche Betriebsart oder eine
  Änderung am Migrationsvertrag braucht.
- `in-progress` → `open`, solange der Modulplatz oder ein gemeinsamer Schreibpfad belegt
  ist oder die vergleichbare Startmessung fehlt.

## 5. Closure-Trigger

Beide Lieferpunkte sind mit regulären Unit-Fällen und getrennt geprüften Orakeln belegt.
Die gemeinsame JDBC-Strecke ist im E2E-Lauf geprüft. Matrix, Stempelabgleich, Vollgate
und E2E-Quittungen nennen ihre gültigen Stände. Das veröffentlichte Messergebnis hält
Untergrenze und Rest bis 80 % fest. Beide unabhängigen Berichte und der Lerneintrag sind verankert.

## 6. Risiken und offene Punkte

- Die interne Naht verändert Reihenfolge, Statement-Lebensdauer oder Fehlerweitergabe.
  Review und E2E halten den bestehenden JDBC-Pfad einschließlich Registry und Herkunft gegen den Diff.
  **Ausgang** — bei Closure festhalten.
- Ein Tag beansprucht einen physischen Katalogvergleich, zeitliche Schlüsselwahl oder vollständige
  Audit-Prüfung. Das Orakel und der jeweilige Produktträger bestimmen seine Reichweite.
  **Ausgang** — bei Closure festhalten.
- Die zusätzliche Hauptquelle erhöht den Nenner. Der zusammengeführte Lauf rechnet den Zielrest
  mit diesem Nenner neu. **Ausgang** — bei Closure mit Messstand, Untergrenze und Rest festhalten.

## 7. Closure-Notiz

**Lieferung.** Zwei Auditfälle beobachten `NOT_INITIALIZED` vor Verbindungs- und Schlüsselzugriff
über den öffentlichen Installationsprüfpfad und den öffentlichen P-256-Schlüssel des Mandanten
aus dem Betreiberbestand. Die Java-Signaturprüfung nutzt den gelesenen Schlüssel und den vorhandenen Prüfpunktvektor.
Die Migrationsfälle beobachten die gebundenen Manifestwerte sowie die Katalog-, Sitzungs- und
DDL-Übergaben an der internen Naht. Die öffentlichen Registry- und Herkunftspfade nutzen weiter
die standardmäßige JDBC-Sitzung für physischen Katalogvergleich, Sperre und Transaktionswirkung.

**Messung.** Die veröffentlichte Anspruchsbasis ist `b79f0ce77`. Gegen den Ausgang `2df74c336`
mit 857/1.187 gedeckten Unit-Zeilen erreichte der reguläre Lauf auf `2a7fe95ac` 899/1.209 Zeilen
(74,3 %) und 416/749 Zweige. Er endete am 2026-12-16 um 13:01:12 MEZ mit Exit 0. Die vier
neuen Fälle bestanden auf JDK 21 und 25. Zähler und Nenner steigen um 42 beziehungsweise 22 Zeilen.
Die Untergrenze nach `SPEC-539` bleibt 70 %. Die Matrix zählt 2.347 Fälle mit Kennung, 504
Festlegungen ohne Nachweis und 0 Befunde. `3cd881b1e` übernimmt Matrix und echte Unit-Stempel
bei unveränderten Testquellen. 968 Zeilen sind mit dem neuen Nenner nötig.
Der Rest zum [80-%-Ziel](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt) sinkt netto um 24 auf 69 Zeilen.

### Prüfbelege

- [Review](../../../reviews/2026-12-16-slice-467-abschluss-review.md) · F-1 und F-2 auf `3cd881b1e` geschlossen.
- [Unabhängige Verifikation](../../../reviews/2026-12-16-slice-467-abschluss-verifikation.md)
  · technische DoD auf `3cd881b1e` bestätigt.
- `make gates` auf `3cd881b1e` endete um 13:06:11 MEZ mit Exit 0. Der enthaltene
  Stempelabgleich meldete gültige Selbstprobe und Stempel.
- Lieferstand und Gate-Prüfmarker · der Pre-Push prüft Gate-Marker und Inhalts-Hash am finalen Liefercommit.
- Validator n/a. Die Lieferung belegt bestehendes Verhalten und prüft die Übergaben an einer internen Naht.

| E2E-Target | Commit und Exit | Native Prüfberichte |
|---|---|---|
| `make e2e-embedded` | Exit 0 auf `3cd881b1e` um 13:12:25 MEZ | 172 bestandene Fälle |
| `make keycloak-e2e-embedded` | Exit 0 auf `3cd881b1e` um 13:15:02 MEZ | 12 Keycloak-Fälle und 1 ganzer Weg bestanden |

Der JDBC-Migrationsbeleg stammt aus den beiden konkreten JUnit-Suiten des `durchstichTest`-Laufs.

- `e2e-RegistryTextUpgradeDurchstichTest.xml` · `3cd881b1e`, 1 bestanden.
- `e2e-ObjectVersionProvenancePostgresTest.xml` · `3cd881b1e`, 3 bestanden.

### Gegenproben

In der separaten Kopie von `3cd881b1e` ergänzte allein der Testdiff drei Gegenproben.
`make test` endete um 13:06:26 MEZ mit dem erwarteten Exit 2. Die Suiten auf JDK 21
und 25 melden dieselben drei fehlgeschlagenen Assertions.

| Orakel | Abweichung im Unit-Test | Beobachteter Ausgang auf beiden JDKs |
|---|---|---|
| Zielkatalogdigest | Der synthetische Zielkatalog liefert einen anderen Digest. | Der Manifestvergleich schlägt fehl. |
| DDL-Übergabe | Zusätzliches LF ausschließlich im gelesenen Testwert. | Der Textvergleich schlägt fehl. |
| Audit-Vorprüfung | Probe meldet Initialisierung abgeschlossen. | Die abweisende Verbindung wird aufgerufen. |

Der DDL-Produktaufruf bleibt in der Gegenprobe unverändert.

### Risikoausgänge zu §6

- **Abweichung im JDBC-Ablauf · entfallen.** Das statische Review hält Reihenfolge,
  Statement-Lebensdauer und Fehlerweitergabe gegen den bisherigen JDBC-Pfad. Die Registry- und
  Herkunftssuiten tragen die Prüfung am realen Zugriff · beide Suiten sind auf `3cd881b1e` grün.
- **Überdehnte Tags · entfallen.** An der Sitzungsnaht stehen Katalog- und DDL-Übergaben.
  Der Manifest-Tag belegt die gelesenen Bindungswerte. Die Audit-Tags halten die öffentliche
  Vorprüfung und den P-256-Bestand im Umfang ihrer jeweiligen Orakel fest.
- **Unberücksichtigter Nennerwechsel · entfallen am regulären Messstand.** Die Rechnung mit
  1.209 Modulzeilen ergibt 70 % Untergrenze und 69 Zeilen Rest.
  Das Vollgate auf `3cd881b1e` bestätigt 899/1.209 und 70 %.

### Steering-Loop und Beobachtungs-Register

Ein Manifest-Orakel prüft alle Bindungswerte, die das Einlesen liefert. Der Wertvergleich
hält damit die Aussage unabhängig von Zeilenreihenfolge und abschließendem Zeilenende.
Das Installationsorakel beobachtet die Weitergabe der unveränderten DDL und die Aufrufe am
selben Sitzungsträger. Der Vergleich physischer Kataloge und die Transaktionswirkung haben
ihren Nachweis im regulären JDBC-Durchstich.

- [F-1 · Reichweite des Tags](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-467.md)
- [F-2 · Manifest](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-467.md)

**Weitere Arbeit.** Den gemessenen Rest von 69 Zeilen trägt die Closure von Welle 011 §3.
Die Wellen-Closure prüft die drei Paarungen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Die vier Fälle und die interne Naht liegen in der Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist für die Grenzen der Migrations- und Audit-Tags einschlägig.
[Fall schreibt das Ist fest](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/state.md)
ist für die beobachtete Ablaufreihenfolge einschlägig. Die Reihenfolge am Unit-Orakel folgt der
Vertragswirkung oder einer benannten Übergabegrenze. Aktuelle Belege und etwaige neue Evidence
sind in §7 zu verankern.

**Modus Greenfield.** Für die betroffene Sub-Area gilt der deklarierte Default-Modus.
