# Slice slice-465: Lokalen Start der Referenzkompositionen belegen

**Lifecycle:** Das Verzeichnis zeigt den Zustand dieses Slice. Ein reines `git mv` wechselt ihn.
Maßgeblich ist das Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
[LH-FA-25](../../../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
[LH-FA-36](../../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
[ADR-0099](../../adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) und
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).

**Berührte Spec-Stellen:** `SPEC-101` · `SPEC-441` Nr. 2 h) (1) · `SPEC-453` Nr. 1 · `SPEC-514`
· `SPEC-538` · `SPEC-539` · `SPEC-542` Anm. 10 Nr. 6 und 7.

**Verantwortlich:** Codex · Zweig: `slice-465`.

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

Zwei Unit-Fälle belegen den regulären lokalen Aufbau und das Schließen von
`Basiskomposition` und `BlfModelComposition` an ihren normalen Konstruktoren.

[Slice 351](../done/slice-351-basiskomposition-der-referenzanwendung-abdecken.md) belegt Startvorprüfung
und Pflichtports bis zum ersten Verbindungsbezug.
[Slice 352](../done/slice-352-ziele-freigabe-und-modellkomposition-der-referenzanwendung-abdecken.md)
belegt vorbereitete Modell-, Ziel- und Fehlerpfade einschließlich der Betreiberbindung.
[Slice 353](../done/slice-353-versionswechsel-und-auditpruefung-der-referenzanwendung-abdecken.md)
belegt Versionswechsel, neutrale Schemaeingänge und Offline-Audit. Aus dessen veröffentlichtem Lauf stehen
597 von 1.187 gedeckten Unit-Zeilen (50,2 %) bei 50 % Untergrenze fest. Das Wellenziel bleibt 80 % nach
`SPEC-538`. Grundlage für eine selbständige Etappe sind beide fachlichen Orakel und der gemessene Nettozuwachs.

**Abgrenzung**

- Die Basiswurzel nutzt die vorhandene lokale Konfiguration mit Prozesspfad in derselben JVM.
  Legacy-Migration, Archivstart und produktive Modell-Policy haben ihre bestehenden Träger. Die neutrale
  Modellkomposition wird vor `initialize(tenant)` oder `attach(tenantId)` beobachtet.
- Die Zielkonfiguration belegt die dem eigenen Mandanten zugeordnete statische Bindung bei der Verdrahtung.
  Zielzugriff, Betreiberübernahme, Autorisierung, Secret-Auflösung, tatsächliche Gegenstelle, Transaktion
  und Verleihverhalten bleiben bei ihren vorhandenen Produktfällen. Die Unit-Probe arbeitet mit einer
  beobachteten JDBC-Verbindungsquelle ohne ausgeführtes SQL und mit einem Provider ohne Aufruf.

## 2. Definition of Done

- [x] Die lokale Basiswurzel öffnet mit Vorratgröße eins genau eine physische Verbindung. Der echte
      `PostgresConnectionPool` erreicht den Lease-Decorator einmal. Beim Aufbau bleibt der Vorrat unverliehen.
      `workerCatalog` erhält den über `rules` veröffentlichten Katalog. Eine konfigurierte Keycloak-Bindung
      trägt ihre Kennungen, Adresse und ihren eigenen Mandanten. Beim Schließen wird die gehaltene Verbindung
      genau einmal geschlossen.
- [x] Die neutrale Modellkomposition öffnet denselben Vorrat über ihre eigene Verbindungsquelle und bindet
      ihren tatsächlichen Katalog einmal an `workerCatalog`. Der reguläre Katalog liefert den Snapshot von
      `blf_messperson`. Lease-Zähler und Schließprobe beobachten dieselben Bedingungen wie beim Basisfall.
- [x] Der Vergleich aus regulären Unit-Läufen hält je Lauf Commit, gedeckte und gesamte Modulzeilen, Nettozuwachs,
      den verbleibenden Abstand zu 80 % und den nach `SPEC-539` berechneten Wert fest. Eine fällige Anhebung erscheint
      mit identischem Wert in Spec, Historie und Gate-Konfiguration. Der veröffentlichte Ausgang wertet die
      Messung aus und erhält das Wellenziel.
- [x] Die neuen Fälle tragen nur Tags für tatsächlich beobachtete Zusagen. Die Matrix aus `make spec-abdeckung`
      wird aus den bestandenen Läufen erzeugt. Sensorindex und Beschreibung nennen die neue Bindung.
- [x] `make gates` und `make stempel-check` sind auf dem Lieferstand belegt. Bei fehlendem oder ungültigem
      Integrations- oder Generatorstempel stellt `make integration-test` den belegten Stand her.
- [x] Die Änderung unter `referenzanwendung/` löst die Slice-E2E aus. Die derzeitigen Targets
      `make e2e-embedded` und `make keycloak-e2e-embedded` laufen nacheinander nach dem letzten Merge von
      `main` in den Zweig und vor dem Merge nach `main`. §7 nennt je Target Exit 0 und Commit. Jeder weitere
      bestehende Auslöser wird nach `SPEC-542` Anm. 10 Nr. 6 b) und 7 behandelt.
- [x] Separat beauftragter Review und unabhängige Verifikation prüfen die beobachteten Zusagen,
      die Satz- und Zustandsmatrix sowie den Lauf- und Hauptstand. Beide Berichte liegen unter `docs/reviews/`.
- [x] §7 hält Lerneintrag, Registersichtung und belegte Risikoausgänge fest.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Der Unit-Quellsatz erhält
`referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/KompositionsStartTest.kt`.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `KompositionsStartTest.kt` | neu | Beide regulären Konstruktorfälle und die lokale Verbindungsprobe. |
| `harness/README.md` §Sensors, Zeile `make test` | update | Neue Bindung der Referenz-Kompositionsfälle verankern. |
| `harness/sensors/test.md` | update | Lokale Starts im Abschnitt zur Referenzkomposition beschreiben. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Matrix und Laufstempel aus beobachtetem PASS übernehmen. |
| `tools/repo/coverage/untergrenzen.txt`, `spec/specification.md` | bei Anhebung | Sperrklinke, Historie. |
| Wellenplan und Roadmap | bei Anlage | Messgestützte Etappe und Rest bis zum Wellenziel führen. |
| `docs/reviews/`, Beobachtungs-Register | ergänzen | Getrennte Berichte und beobachtete Abweichungen ablegen. |

### Satz- und Zustandsmatrix

| Festlegung / Ausgang | Basiswurzel | Neutrale Modellkomposition |
|---|---|---|
| Katalog am Konfigurations-Callback `workerCatalog` | Identisch mit `rules`. | Identisch mit `app.catalog`. |
| Registrierter Typ am Katalog | `identity` | `blf_messperson`, `identity` fehlt. |
| `SPEC-441` Nr. 2 h) (1) und `SPEC-514`, Vorratgröße eins | Ein Bezug. | Ein Bezug. |
| Lease-Decorator beim Aufbau | Ein echter Pool, null Ausleihen. | Ein echter Pool, null Ausleihen. |
| Abschalten über `close` | Ein physischer Schließaufruf. | Ein physischer Schließaufruf. |
| `SPEC-453` Nr. 1, Ziel | Ziel- und Bindungskennung, Mandant, Zieltyp und Adresse. | — |
| Unerwarteter Zugriff | SQL und Provider-Aufruf führen zum Testfehler. | SQL führt zum Testfehler. |
| Fehler und Infrastruktur | Slices 351/352, E2E. | Modell-Lifecycle und Schema getrennt. |

Prüfe für den Zielentwurf die Codes an den bestehenden Fällen und der Spec. Für fehlende Pflichtports nennt
`SPEC-101` `PORT_NOT_CONFIGURED`; der Fall für einen nötigen fehlenden Secret-Provider trägt denselben Code.
Ungültige oder doppelte Zielkonfiguration führt nach `SPEC-453` Nr. 2 zu `CONNECTOR_CONFIGURATION_INVALID`.
In den zwei regulären Fällen wird jeweils der Erfolg beobachtet. Tags für diese Fehler, ausgeführte Zielaufträge,
Secret-Verwendung, vollständige Initialisierung oder Transaktions- und Verleihregeln bleiben bei den jeweiligen Belegen.

Für das Ziel einen reservierten Testhost und synthetische Mandanten-, Ziel- und Bindungskennungen verwenden.
Die Bindungskennung unterscheidet sich im Fall von der Zielkennung und bekommt ein eigenes Orakel.
Die vorhandene Keycloak-Konfiguration bindet ihre fachlichen Testrollen. Die Probe verwendet synthetische
Werte und beobachtet die Konfiguration vor dem ersten Netzwerk- und Provider-Aufruf.

Die Verbindungsprobe benutzt die produktive Pool-Verdrahtung und einen beobachtenden JDBC-Ersatz.
Das Orakel liest Katalogidentität, registrierte Typen und die gebundenen Werte. Gezielte Gegenproben
in einer separaten Kopie prüfen die Orakel am geänderten Katalogwert, an der Anzahl der geöffneten
Verbindungen, an einer synthetisch geänderten Bindungskennung und am Schließzähler.

### Isolierte Vorabmessung

Die Kopien verwenden den veröffentlichten Hauptstand `113504fae`. Der einzige Quellunterschied
ist `KompositionsStartTest.kt` am in §3 benannten Pfad.

| Stand | Unit-Zeilen | Untergrenze im Lauf | Rest bis 80 % |
|---|---:|---:|---:|
| Ausgang `113504fae` | 597/1.187 (50,2 %) | 50 % | 353 Zeilen |
| Erste Messkopie auf `113504fae` | 814/1.187 (68,5 %) | 50 % | 136 Zeilen |
| Messkopie mit geschärften Orakeln auf `113504fae` | 814/1.187 (68,5 %) | 50 % | 136 Zeilen |

Beide Läufe endeten mit Exit 0. Der zweite belegt zusätzlich die getrennte Bindungskennung und die
Abwesenheit des Typs `identity` im neutralen Katalog. Die 217 zusätzlichen Zeilen bei gleichem Nenner
tragen den eigenen Etappenschnitt. `make coverage-check` nennt 65 % als Sperrklinkenwert.
Der Startabgleich und die Closure ermitteln Abdeckung, Zielrest und fällige Untergrenze erneut auf
ihren jeweiligen Ständen. Die Vorabmessung belegt den Unit-Umfang der Etappe. Die Pflichtläufe erfolgen
auf dem Lieferstand.

## 4. Trigger

**Start** (`next` → `in-progress`): Auf aktuellem Hauptstand gilt der Referenz-Modulplatz nach §5 der Welle.
Der isolierte Unit-Lauf belegt beide regulären Wege und einen Nettozuwachs auf vergleichbarer Messbasis.
Startabgleich, Dateiliste und die verbleibende Reichweite bis 80 % stehen im Plan.

**Rückführungen**

- `in-progress` → `next`, wenn ein Fall für einen eigenständigen Produktpfad einen eigenen Schnitt braucht.
- `in-progress` → `open`, wenn der reguläre Start nur mit Ausweitung auf eine produktive SQL- oder Policy-Strecke
  beobachtbar ist oder die gemeinsame Messbasis wegfällt.

## 5. Closure-Trigger

Die zwei Fälle bestehen im regulären Unit-Lauf. Die gemessene Abdeckung und der Fortschritt der Untergrenze
sind am Lieferstand belegbar. Die getrennten Review- und Verifikationsberichte, Matrix, Stempelabgleich, Pflichtläufe
und der Lerneintrag sind verankert. §7 nennt die weitere Arbeit bis zum Wellenziel.

## 6. Risiken und offene Punkte

- Ein Katalog-Callback wird aufgerufen, doch sein Orakel unterscheidet den gebundenen Katalog nicht.
  **Ausgang** — bei Closure festhalten.
- Der gemessene Zuwachs fällt nach Zusammenführung anders aus als in der Messkopie.
  **Ausgang** — bei Closure festhalten.
- Ein Tag verspricht den produktiven Zielzugriff oder vollständigen Modell-Lifecycle. **Ausgang** — bei Closure
  gegen die Satz- und Zustandsmatrix festhalten.

## 7. Closure-Notiz

**Lieferung.** Zwei reguläre Unit-Fälle beobachten an der lokalen Basiswurzel und der neutralen
Modellkomposition den Verbindungsbezug, die Übergabe des echten Pools an den Lease-Decorator und das
physische Schließen. Der Konfigurations-Callback erhält je Wurzel den veröffentlichten Katalog. Die
Snapshots werden nach Wert verglichen. Der neutrale Katalog führt den Typ `blf_messperson`. Die
statische Keycloak-Bindung hält Mandant, Ziel- und Bindungskennung, Adresse und Zieltyp. Die Liefergrenze
liegt beim Konstruktor und der statischen Zuordnung.

**Messung.** Ausgang `113504fae` 597/1.187 gedeckte Zeilen (50,2 %) bei 50 % Untergrenze.
Der reguläre Lauf auf `e99d8c710` endete mit Exit 0 und ergibt 814/1.187 gedeckte Zeilen (68,5 %)
sowie 375/749 Zweige (50,0 %). Beide Fälle bestanden auf JDK 21 und 25. Der Gewinn beträgt 217 Zeilen
bei gleichem Nenner. `SPEC-539` und die Gate-Konfiguration führen 65 %. Die Matrix zählt 2.340 Fälle
mit Kennung, 504 Festlegungen ohne Nachweis und 0 Formbefunde. `3b5ccd238` übernimmt Matrix und
Unit-Stempel zu unveränderten Testquellen. 136 Zeilen fehlen bis zum
[80-%-Ziel der Welle 011](../wave-011-testabdeckung.md#3-closure-trigger-welle-schließt).

### Prüfbelege

- [Review](../../../reviews/2026-12-16-slice-465-abschluss-review.md), Nachschau auf `3b5ccd238` mit
  geschlossenen Findings F-1 bis F-3.
- Die [unabhängige Verifikation](../../../reviews/2026-12-16-slice-465-abschluss-verifikation.md)
  bestätigt technische DoD, Plan-vs-Code-Abgleich und Unit-Prüfungen auf `3b5ccd238`.
- Vollgate `make gates` auf `3b5ccd238`, Exit 0 am 2026-12-16 um 12:11:17 MEZ.
- `make stempel-check` meldete im Vollgate gültige Integrations- und Generatorstempel.
- Lieferstand und Gate-Prüfmarker · der Pre-Push prüft Gate-Marker und Inhalts-Hash am finalen Liefercommit.
- `make e2e-embedded` · Exit 0 auf `3b5ccd238` um 12:17:53 MEZ, 172 bestandene Fälle.
- `make keycloak-e2e-embedded` · Exit 0 auf `3b5ccd238` um 12:20:41 MEZ,
  12 Keycloak-Fälle und 1 Fälle des ganzen Wegs.
- Validator n/a. Die Lieferung ergänzt Unit-Fälle und Messnachweise für bestehendes Produktverhalten.

### Gegenproben

In einer separaten Kopie von `3b5ccd238` lief `make test` mit vier Varianten des Basisfalls
und Produktquelltext aus dem Prüfstand. Der Lauf endete mit dem erwarteten Exit 2. Die XML-Suiten
auf JDK 21 und 25 belegen je vier fehlgeschlagene Assertions und zwei bestandene reguläre Fälle.

| Orakel | Geänderter Eingang oder beobachteter Zustand | Ausgang in beiden JVM-Läufen |
|---|---|---|
| Katalogwert | Abfrage eines unregistrierten Typs | Der Vergleich mit `IDENTITY` erhält null. |
| Vorratgröße | Zwei physische Bezüge | Der Bezugszähler meldet zwei statt eins. |
| Zielbindung | Synthetisch geänderte Bindungskennung | Die Assertion weist die geänderte Kennung ab. |
| Schließung | Zweiter beobachteter physischer Schließaufruf | Der Schließzähler meldet zwei statt eins. |

### Risikoausgänge zu §6

- **Katalogübergabe · entfallen.** Der Callback erhält einmal den jeweils veröffentlichten Katalog.
  Die Snapshot-Orakel prüfen dessen beobachtete Werte unabhängig von der Referenzgleichheit des Snapshots.
- **Messabweichung · entfallen am regulären Messstand.** 814/1.187 Zeilen stimmen mit der Messkopie
  überein. Abgleich mit dem Lieferstand · Das Vollgate auf `3b5ccd238` bestätigt diesen Wert..
- **Zu breite Tags · entfallen am geprüften Stand.** Die Tags nennen den initialen Verbindungsbezug
  und die statische Zielkonfiguration. Produktiver Zielzugriff und Modell-Lifecycle behalten ihre
  vorhandenen Träger.

### Steering-Loop und Beobachtungs-Register

Die Katalogprobe ordnet am Callback die Identität des veröffentlichten Katalogs zu. Für die fachliche
Aussage vergleicht sie die gelesenen Snapshots nach Wert. Der Tag endet an der beobachteten Übergabe
oder Konfiguration. Nachgelagerte Nutzung bekommt ihren eigenen Nachweis.

- [F-1 · Reichweite des Tags](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/evidence/slice-465.md)
- [F-2 · Snapshot](../observations/BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt/evidence/slice-465.md)
- F-3 folgt der bereits in [AGENTS.md §6](../../../../AGENTS.md#6-minimal-agent-workflow) verkörperten
  Belegregel. Die Roadmap verweist auf §3, der den veröffentlichten Ausgangsstand `113504fae` und die
  abweichende Testquelle der Messkopie nennt.

**Weitere Arbeit.** Den gemessenen Rest von 136 Zeilen trägt die Closure von Welle 011 §3. Die Wellen-Closure
prüft die drei Paarungen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Die Unit-Fälle betreffen zwei Kompositionswurzeln im selben Modul.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist für die schmalen Aussagen zu Zielbindung, Pool und Modell-Lifecycle einschlägig.
Der Planabgleich liest den aktuellen Registerstand und verankert einen neuen Beleg in §7, falls einer entsteht.

**Modus Greenfield.** Für die betroffene Sub-Area gilt der deklarierte Default-Modus.
