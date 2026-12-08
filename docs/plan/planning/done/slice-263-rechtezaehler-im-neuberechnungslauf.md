# Slice slice-263: Rechtezähler im Neuberechnungslauf

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** `SPEC-386` Nr. 1 und Nr. 6 · `SPEC-441` Nr. 3 · `SPEC-203` Nr. 2.

**Verantwortlich:** Codex (Zweig slice-263).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

Der produktive Neuberechnungslauf nimmt den Rechtezähler vor den übrigen Sperren, bestimmt den Modus
aus den aktiven Ständen und prüft deren Versionen unter der Sperre vor dem Schreiben.

[slice-255](../done/slice-255-rechte-und-paketzaehler-in-postgresql.md) liefert den Speicheradapter.
[slice-049](../in-progress/slice-049-skalierungsmessung-mit-rechterelevanten-werten.md) misst den Durchsatz des gebauten
Pfads.
Die anderen schreibenden Anwendungsfälle übernehmen die Sperren in ihren produktiven Kern- und IAM-Slices.

## 2. Definition of Done

- [x] Übernehmen, Quarantäne und Rücksetzen nehmen den Zähler vor dem Mandantensatz geteilt. Das Zurückschreiben
      nimmt ihn geteilt oder erhöht ihn nach der Einordnung der berechneten Ausgaben und ihrer Eingaben.
- [x] Ein Versionswechsel zwischen Vorbereitung und Sperre erzwingt Neubeginn. Datenbankfälle prüfen geteilte
      Parallelität, Vorrang einer wartenden Erhöhung und erneute Einordnung nach Versionswechsel.
- [x] Die Referenzkomposition bindet den PostgreSQL-Zähler im laufenden Worker. Die Maßpunkte für Wartezeit und
      Haltezeit lassen sich je Sperrmodus für `slice-049` erfassen.
- [x] `make gates` und die Durchstiche sind grün. Unabhängiger Review und Verifikation sind belegt.
- [x] Doku, Closure-Notiz, Lerneintrag und Risikoausgänge liegen vor. Das Beobachtungs-Register ist gesichtet.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-engine`, Neuberechnung und Vorbereitung der Objektänderung | update | Sperrmodus und Versionsvergleich vor der Mutation |
| `blf-catalog`, Aktivierung | update | Aktiver Paketstand wechselt unter demselben Rechtezähler wie der Worker |
| `blf-persistence-postgresql` | update | Modusmarkierung an der ersten Rechtezähler-Anweisung |
| Referenzkomposition, Durchstich und Messquellsatz | update | Produktiver Zähler, reale Paketaktivierung und Versuchsprotokoll |
| `harness/README.md` | update | Geänderte Sensorbindung |

**Versionsquellen.** `CatalogView.activeStands` liefert die nach Paketkennung sortierte Liste aus Kennung,
Version, Digest und Sequenz. Der Auftrag rechnet mit seinem gebundenen Regelstand. Die Sperrentscheidung
liest dagegen die wirksamen aktiven Paketstände und deren `RuleDependency`-Graphen. Für das Modell zählt
seine aktive Kennung und Version oder die bestätigte Abwesenheit. Unlesbare Stände brechen den Versuch ab.
Die bestehende Referenzkomposition bindet eine Policy ohne aktiven Modellstand. Die statisch gebundenen
`ProvisioningTargetBinding` liefern je Ziel die Abbildung samt `mappingVersion`. Spätere produktive Aktivierungen
und Abbildungsfreigaben liefern ihren wirksamen Stand in derselben Transaktion und unter demselben Zähler.

**Vorbereitung und Reihenfolge.** In einer abgeschlossenen Lesetransaktion ermittelt der Worker die geänderten
Ausgaben aus Objekt, Auftrag und Regelstand. Modell, aktive Regelgraphen und Zielabbildungen bestimmen die
Relevanz einschließlich transitiver Eingaben nach SPEC-386 Nr. 1 und SPEC-404. In der Schreibtransaktion kommt
zuerst der Rechtezähler, `ADVANCE` bei einer relevanten Änderung, sonst `SHARED`. Danach liest sie den
Mandantensatz geteilt, prüft die aktiven Stände erneut und sperrt Auftrag und Objekt. Eine Versionsabweichung
oder eine für die Einordnung andere Berechnung beginnt mit neuer Vorbereitung innerhalb des Konfliktbudgets.
Eine fremde Lease hat keine Wirkung. Erst der erfolgreiche Versuch schreibt Objekt, Audit, Ereignisse und
Auftragsabschluss zusammen. Übernehmen, Quarantäne und Rücksetzen nehmen den Zähler geteilt.

**Aktivierung und Sensor.** Die echte Regelpaketaktivierung nimmt `ADVANCE` vor Mandant und Katalogschlüssel.
Eine idempotente Wiederholung erhöht den Zähler nicht dauerhaft. Der Durchstich beobachtet die geteilte
Parallelität,
den wartenden Aktivierer und den nachfolgenden Worker an ihren PostgreSQL-Sperren. Der vor dem Paketwechsel
vorbereitete Worker verwirft den ersten Schreibversuch. Gegenproben entziehen Aktivierungssperre,
Versionsvergleich und Rollback. Die Messung erfasst pro Versuch Modus, Sperranforderung, Erhalt der Sperre
und Commit mit Ergebnis. Fehlgeschlagene Versuche und erfolgreich festgeschriebene Erhöhungen bleiben
unterscheidbar.
Der produktive dynamische Versionswechsel im Durchstich ist die Regelpaketaktivierung. Eine Modellumschaltung im
Speichertest prüft getrennt den Wechsel von geteiltem zum erhöhenden Modus und die Abweisung unlesbarer Stände.

Die Vorbereitung liest den Auftrag und das Objekt ohne Zeilensperren. Der Schreibversuch gleicht Auftrag und
Objekt an ihren gesperrten Versionen ab und verwendet die vorbereiteten Werte. Der Konfliktversuch umfasst beide
Transaktionen. Fehlt das Objekt, schließt der Worker den gehaltenen Auftrag unter geteilter Sperre ab.
Eine idempotente Aktivierung kehrt nach dem Rollback ihrer vorläufigen Erhöhung zurück. Annahme eines Entwurfs
und das Audit einer fachlichen Abweisung halten den Zähler geteilt bis zum Commit.

Die ausgelieferte Zielabbildung kennt `ALL` und `ENTITLED`. Für `ENTITLED` und Zuordnungen gehen die
Rollenberechtigungen in die Relevanz ein. Das Abgleichsfeld ist eine Kennung des Zielobjekts. Modellaktivierung,
Änderungsfreigaben für Zielabbildungen und die Prüfung auf eigene Vorteile haben ihre Lieferpunkte in der
Policy und der Zielkonfiguration. Der Release-Vergleich der zwei Arbeitsbestände nach
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) folgt in Slice 049.

## 4. Trigger

**Start** (`next` → `in-progress`): `PostgresCounterStore` und der produktive Neuberechnungsspeicher
liegen auf `main`. Das aktive Regelpaket und die gebundenen Zielabbildungen haben eine auflösbare Version.
Die Modellquelle unterscheidet aktiven Stand, bestätigte Abwesenheit und Fehler. Die Referenz bindet die für ihren
produktiven Pfad vorhandenen Quellen.

- `in-progress` → `next`: Die Vorbereitung des Objekt-Schreibers braucht einen eigenen Lieferpunkt.
- `in-progress` → `open`: Eine benötigte Auskunft fehlt im Portvertrag und braucht eine fachliche Festlegung.

## 5. Closure-Trigger

Der produktive Worker und die Datenbankfälle belegen Sperrmodus, Reihenfolge und Wiederholung.
Gegenproben, Review und Lerneintrag liegen vor.

## 6. Risiken und offene Punkte

- Eine alte Vorbereitung stuft einen Auftrag nach einem Modell- oder Paketwechsel weiter als geteilt ein.
  Der Datenbankfall wechselt die Version, während der Auftrag auf die Sperre wartet. **Ausgang:** entfallen.
  Versionsvergleich und Rollback sind unabhängig rot unter Mutation.
- Die Messung vermischt Warte- und Haltezeit oder zählt fehlgeschlagene Sperrversuche als erfolgreiche Aufträge.
  Die Gegenprobe protokolliert jeden Versuch mit Ergebnis. **Ausgang:** entfallen im Messkanal. Der Gegenfall
  erkennt fehlende Commit-Zeitpunkte, der Mini-Lauf belegt SHARED.

## 7. Closure-Notiz

- **Was hat funktioniert.** Geteilte Worker laufen in PostgreSQL parallel. Ein wartendes `ADVANCE` erhält Vorrang.
  Ein zwischen Vorbereitung und Schreiben geänderter Stand erzwingt Wiederholung ohne fortgeschriebenen Zähler.
- **Was ging anders als geplant.** Die Messdatei enthält je Sperrversuch beide Commit-Zeitpunkte. Die Gegenprobe
  erhält
  die Datenzeilen und entzieht genau diese Spalten. So lässt sich ihre Auswirkung auf die Messung getrennt prüfen.
- **Steering-Loop-Eintrag.** Das Messorakel prüft Ende und Zeitfolge pro Versuch und unterscheidet bestätigte
  Aufrufe
  von einem Abbruch oder einer Rücknahme.
- **Beobachtungs-Register.** `BEO-ALL/aussage-ueber-den-messumfang-hinaus` ist gesichtet. Die Mini-Messung mit 24
  Aufträgen je Konfiguration bestätigt 53 geteilte Sperrversuche einschließlich 48 Schreibtransaktionen.
- **Folge-Slices.** Slice 049 misst den Durchsatz beider Bestände. Der zweite Bestand braucht einen produktiv
  aktivierten
  Modellstand. Die Mini-Messung verwendet den Stand ohne aktives Modell.
- **Belege auf `main` (`1acc8e21`).** `make gates` und die drei Durchstiche sind grün.
  Die XML-Berichte zählen 148 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Gesamtpfad.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-263-r3.md) ·
  [Verifikation](../../../reviews/2026-12-08-slice-263-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` betrifft die
beobachtbare Konkurrenzprobe. `BEO-ALL/aussage-ueber-den-messumfang-hinaus` betrifft die Messpunkte.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
