# Slice slice-316: Explizite Archivabschaltung und Wiederanschluss anbinden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
Boundary (Ablage abgeschaltet) ·
[LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) ·
[LH-QA-08](../../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ·
[ADR-0052](../../adr/0052-ablage-ausserhalb-der-datenhaltung-restore-und-betreiber-eingaenge.md).

**Berührte Spec-Stellen:** SPEC-411 Nr. 2 und Nr. 10 · SPEC-428 Nr. 1 und Nr. 3 a), e) und f) · SPEC-352 Nr. 6 ·
SPEC-354 · SPEC-422 · SPEC-446 Nr. 1 und Nr. 5 · SPEC-341 Nr. 1 i) · SPEC-085 (E2E-029) — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-316.

**Autor:** Codex (Planner). **Datum:** 2026-12-09, Matrix und Startbedingung am 2026-12-22 (Claude, Planner).

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Referenzinstallation kann die Ablage ausdrücklich über die Betriebsrichtlinie abschalten
und wieder anbinden. Bericht, Kette und ausstehende Archivarbeit zeigen den tatsächlichen Betriebszustand.

**Abgrenzung**

- Aktive Archivwiederanwendung ist der Standard und liegt bei
  [Slice 315](../done/slice-315-archivwiederanwendung-vor-freigabe-anbinden.md). Die explizite Abschaltung
  ist ein
  eigenständiger Betriebsmodus nach SPEC-411 Nr. 10.
- Der Slice entscheidet nicht für Betreiber über die Abschaltung. Er liefert deren spezifizierte Konfiguration
  und die verifizierten Betriebsfolgen.
- Kein `FrameworkLifecycle.initialize` mit Zustand und vollständigem Bericht — das baut
  [slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md). Hier führt die Komposition den
  Teil `archive` (`ArchiveReport`) neben dem vorhandenen `pendingArchiveEntries`, und 522 übernimmt beide in den
  Bericht.
- Kein Mandantenlöschlauf und damit kein `purge`: Er hat im Hauptcode noch keinen Aufrufer. „Mandant wird ohne `purge`
  `DELETED`“ aus E2E-029 belegt
  [slice-458](slice-458-mandantenloeschlauf-im-e2e-belegen.md), sobald `wave-005-iam` den Lauf baut (§6).
- Kein Einschränkungsprotokoll bei abgeschalteter Ablage (SPEC-983 Nr. 2, SPEC-984) — Träger ist
  [slice-534](slice-534-einschraenkungsprotokoll-in-der-ablage-fuehren-und-nach-dem-restore-anwenden.md).
- Kein `ArchiveMarkRepairPort` bei abgeschalteter Ablage (SPEC-978 Nr. 2 a)) — den Port und den Fall baut
  [slice-590](slice-590-werkzeug-des-betreibers-fuer-fehlerhafte-vermerke-bauen.md).
- Keine Abweisung mit `blf-decision` (SPEC-646 Nr. 1 c)) — das Modul gibt es noch nicht.
- START-E2E-004 — die Integrationen für Spring Boot und Micronaut gibt es noch nicht; Träger ist
  [slice-512](slice-512-weitere-komposition-verteilte-adapter-und-paritaet-bauen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] Die Initialisierung prüft Policy, Begründung, `INSTALLATION_ID` und die Aktiv-/Portkombinationen
      nach SPEC-411 Nr. 10. Das aktive Profil ohne erforderliche Bindung bleibt abgewiesen.
- [ ] Die abgeschaltete Initialisierung erfasst den Zustand im Bericht, Log und Installationsaudit und
      erhält die ausstehenden Löschungen und Vermerke in der Datenhaltung. E2E-029 belegt die wiederholte
      Initialisierung mit gültiger Abschaltung.
- [ ] Die Wiederanbindung wendet mit der aktiven Ablage die vorgesehenen Daten erneut an und behandelt
      den gespeicherten Abschaltzustand und Rückstand nach SPEC-411 Nr. 10 e).
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec` im KDoc der Klasse oder des
      Falls ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5;
      [Sensor](../../../../harness/sensors/spec-abdeckung.md#der-tag)); `make spec-abdeckung` endet mit Exit 0 ohne
      Befund der Form, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main` in den Zweig.
      Den Bestand der angefassten Dateien taggt der Nachtag-Slice des Moduls
      ([wave-011-testabdeckung](../done/wave-011-testabdeckung/wave-011-testabdeckung.md) §4), nicht dieser Slice.
- [ ] Ändert der Diff den Start oder die Verdrahtung der Komposition, fährt der Implementer `make e2e-embedded` einmal
      zusätzlich vor dem Review und nennt Exit und Commit im Bericht. Das ist eine Vorgabe des Operators vom 2026-12-22
      nach dem roten Closure-Lauf von slice-315; die E2E-Läufe an der Closure bleiben geschuldet. Nach §3 ist das hier
      der Fall.
- [ ] Der Diff ändert Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt alle E2E-Targets nacheinander auf dem
      Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] **E2E-Szenarien:** `E2E-043` läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts hat einen
      Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der Slice
      nach `in-progress/` geht.
- [ ] **Security-Fall:** `SEC-70` (`SPEC-057`) läuft vollständig in `make e2e-embedded`. Jeder Teilfall des Wortlauts
      hat einen Fall mit roter Mutation; sein `@spec`-Tag nennt die Kennung. §3 führt je Teilfall eine Zelle, bevor der
      Slice nach `in-progress/` geht.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Betroffene öffentliche Verträge und Bedienung dokumentiert.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben.
      Neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder Beleg in dessen `evidence/`. Der Ausgang steht in §7.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-api/src/main/` (`ArchivePolicy`), Signaturstand | neu, update | Richtlinienobjekt nach SPEC-411 Nr. 10; `make port-signaturen-schreiben` |
| `blf/core/blf-engine/src/main/` (Prüfung der Angaben; Zustand der abgeschalteten Ablage über `RecordStore`) | neu | SPEC-411 Nr. 10 a) und e) |
| `blf/core/blf-engine/src/main/resources/META-INF/open-iam/schema/blf-engine.yaml` | update | Tabelle `blf_installation_archive_state`, eine Zeile |
| `iam/application/open-iam-identity/src/main/` (`IdentityInitializationPorts`) | update | `DurableMarkArchive` ist bei abgeschalteter Ablage keine Pflicht |
| `referenzanwendung/src/main/.../komposition/` (`Basiskomposition.kt`, `ArchiveTransport.kt`, `IdentityArchiveStartup.kt`) | update | Bindung ohne Ablage, Schritt e) vor f), Audit, WARN, `ArchiveReport`, Zählung ohne Transport |
| `referenzanwendung/src/main/resources/schema/durchstich.sql`, DDL-Fixtures der Persistenz | update | Neue Tabelle; neu erzeugt, soweit ein Generator sie schreibt |
| `referenzanwendung/src/test/` (`BasiskompositionTest`, `KompositionsStartTest`, `IdentityArchiveStartupTest`), `blf/core/blf-engine/src/test/`, `iam/application/open-iam-identity/src/test/` | update, neu | Zellen A und T (Unit) |
| `blf/testing/blf-testing/` (`LifecycleScenarios.kt`, `MemoryLifecycle.kt`, `EntryDefect`, `DrivingViolationTest`) | update | Fehlende Kombinationen aus A am Vertrag; heute steht allein A2 |
| `referenzanwendung/src/durchstich/` (neue Testklasse neben `ArchivwiederanwendungPostgresTest`) | neu | E2E-029, Zellen E |
| `docs/user/betrieb-restore.md`, `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | Abschalten, Wiederanschluss und Grenzen für Betreiber; Beschreibung des neuen Falls |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | Matrix neu erzeugt (`make spec-abdeckung`), nach dem letzten Merge von `main` in den Zweig; Tags der neuen Fälle; Stempel aus den Läufen |

**Angaben.** Die Komposition nimmt die zwei Schlüssel `archive.disabled` und `archive.disabledJustification` als
Konfiguration und `ArchivePolicy` als Angabe im Code. Fehlt eine Seite, gilt die andere; führen beide, müssen beide
Felder gleich sein. `parameter` nennt den Schlüssel, der falsch ist, bei einem angebundenen Port `archive.disabled`.

### Matrix

Teststufen: **U** = Unit (`make test`), **V** = Vertrag gegen das Double (`make test`), **E** = `make e2e-embedded`.

**Prüfung vor jedem Zugriff auf die Datenhaltung** (SPEC-428 Nr. 3 a)). Jede Abweisung legt kein Ereignis, keinen
Zustand und keine Bindung an.

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| A1 | keine Angabe, keine Ablage gebunden | `PORT_NOT_CONFIGURED` mit dem Port | U, E | fehlende Ablage gilt als Abschaltung |
| A2 | abgeschaltet, ohne Begründung | `ARCHIVE_CONFIGURATION_INVALID` | U, V (vorhanden), E | Begründung nicht verlangt |
| A3 | abgeschaltet, Begründung leer, mit 129 Zeichen, mit Leerzeichen, mit Umlaut | wie A2 | U, V, E (eine) | Länge bzw. Zeichenmenge nicht geprüft |
| A4 | abgeschaltet, Begründung mit 1 und mit 128 Zeichen, jedes erlaubte Sonderzeichen | gültig | U, V | Grenze um eins verschoben; ein Zeichen fehlt in der Menge |
| A5 | Begründung ohne Abschaltung, mit und ohne gebundene Ablage | `ARCHIVE_CONFIGURATION_INVALID` | U, V | Begründung ohne Abschaltung übergangen |
| A6 | abgeschaltet und gebunden: Löschprotokoll, Vermerke, `ArchiveDatabaseConfiguration`, je allein | `ARCHIVE_CONFIGURATION_INVALID` | U, E (eine) | je Bindung die Prüfung entfernt |
| A7 | Konfiguration und Code verschieden: `disabled`; allein die Begründung | `ARCHIVE_CONFIGURATION_INVALID` | U | Code gewinnt still; Begründung nicht verglichen |
| A8 | beide gleich; allein Konfiguration; allein Code | gültig, gleiche Wirkung | U | eine Seite übergangen |
| A9 | abgeschaltet, `INSTALLATION_ID` fehlt, ist ungültig | `INSTALLATION_CONFIGURATION_INVALID` | U, E (eine) | Kennung allein bei einer Allowlist geprüft |
| A10 | nicht abgeschaltet, allein eine der zwei nötigen Ablagen gebunden | `PORT_NOT_CONFIGURED` mit dem fehlenden Port | U (vorhanden) | Pflicht entfällt für `DurableMarkArchive` auch ohne Abschaltung |
| A11 | Bindung vorhanden, Ablage nicht erreichbar | `ARCHIVE_UNAVAILABLE`, nie Abschaltung | U (vorhanden) | Verbindungsfehler gilt als Abschaltung |

**Abgeschaltete Initialisierung und Wiedereinschalten.** Zustand davor (Zeile in `blf_installation_archive_state`) mal
Angabe:

| Zelle | Zustand davor, Angabe | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| T1 | keine Zeile, abgeschaltet | Zeile mit `disabledAt` und Begründung; `Disabled(justification)`; ein WARN; ein `ARCHIVE_DISABLED` in der Kette der Installation mit `objectRef`, `archiveChange`, `EXECUTED` und `system`/`bootstrap` | U, E | Ereignis fehlt; WARN fehlt; Ereignis in der Kette eines Mandanten |
| T2 | Zeile, abgeschaltet, dieselbe Begründung | wieder Bericht, WARN und ein weiteres Ereignis; weiter eine Zeile | U, E | Meldung allein beim ersten Mal; zweite Zeile |
| T3 | Zeile, abgeschaltet, andere Begründung | Bericht und Ereignis mit der neuen Begründung; eine Zeile | U | alte Begründung gemeldet |
| T4 | Zeile, Ablage gebunden | Zeile entfernt; `Enabled(reenabled = true)`; ein WARN; danach Anwenden, danach Transport; kein `ARCHIVE_DISABLED` | U, E | Zeile bleibt; Transport vor dem Anwenden |
| T5 | keine Zeile, Ablage gebunden | `Enabled(reenabled = false)`, kein WARN | U, E | `reenabled` immer wahr |
| T6 | Schreiben von Zeile oder Ereignis scheitert | Initialisierung scheitert, keines von beiden steht, kein Worker läuft | U | Zeile und Ereignis in getrennten Transaktionen; Fehler verschluckt |

**Betrieb während der Abschaltung:**

| Zelle | Eingang | Ausgang | Stufe | Rote Mutation |
|---|---|---|---|---|
| B1 | Objekt löschen; Vermerk setzen und beenden | gelingt; je ein ausstehender Eintrag; Löschprotokoll, Vermerk und `ClosedMark` in der Datenhaltung | E | ausstehender Eintrag allein mit gebundener Ablage |
| B2 | Start mit ausstehenden Einträgen aus A und B | `pendingArchiveEntries` nennt die volle Zahl; nichts wird angewandt | U, E | Zählung 0 bei Abschaltung; allein ein Mandant gezählt |
| B3 | ältester Eintrag älter als 300 s | kein `blf.archive.pending.age`, kein Logeintrag zum Rückstand, kein Transport-Thread | U | Metrik bleibt angemeldet; Logeintrag bleibt |
| B4 | Abschaltung mit registrierter `identity` | `DurableMarkArchive` ist keine Pflicht, die übrigen Ports bleiben es | U | Pflicht bleibt; alle Ports entfallen |

**E2E-029** als ein Lauf: A1, A2, A3, A6 und A9 je einmal; zwei gültige Starts (T1, T2); Sicherung; B1 in A, B2;
Datenhaltung auf die Sicherung zurücksetzen, die Löschung ist rückgängig (SPEC-411 Nr. 10 f)); erneut löschen und
Vermerk setzen; zwei Starts mit Ablage (T4, T5), jeder ausstehende Eintrag steht genau einmal in der Ablage; allein die
Datenhaltung zurücksetzen, der nächste Start wendet beide an. Rote Mutationen zusätzlich: Wiedereinschalten verwirft den
Rückstand; Anwenden bleibt nach dem Wiedereinschalten aus.

### Satztabelle

| Satz | Träger |
|---|---|
| SPEC-411 Nr. 10, Schlüssel, Default, Richtlinienobjekt und Form der Begründung | A3, A4, A7, A8 |
| SPEC-411 Nr. 10 a) | A1, A2, A3, A5, A6, A7, A9 |
| SPEC-411 Nr. 10 b) „bei jeder Initialisierung“ | T1, T2, T3 |
| SPEC-411 Nr. 10 c) Ports, Schreiben, Anwenden | B2, B3, B4; `purge` Ausnahme: slice-458 |
| SPEC-411 Nr. 10 d) | B1, B2, B3; Einschränkungsprotokoll Ausnahme: slice-534 |
| SPEC-411 Nr. 10 e) | T1, T4, T5 |
| SPEC-411 Nr. 10 f) Restore während der Abschaltung | E2E-029; die übrigen Sätze Ausnahme: Pflichten des Betreibers, `docs/user/betrieb-restore.md` |
| SPEC-411 Nr. 2 Zählung „auch `DELETED`“ | Ausnahme: vorhandene Fälle zu `pendingCount`, unverändert |
| SPEC-428 Nr. 3 a) Reihenfolge der Prüfungen | A1 bis A10; Ports vor Konfiguration: A1 mit zusätzlich falscher Begründung in einem Fall |
| SPEC-428 Nr. 3 e) vor f) | T4 |
| SPEC-352 Nr. 6, SPEC-123 `archiveChange` nur bei `ARCHIVE_DISABLED` | T1, T4 |
| SPEC-354 Pflicht bei abgeschalteter Ablage | A9 |
| SPEC-446 Nr. 1 und Nr. 5, eine Zeile je Installation | T1, T2, T3 |
| [LH-FA-02](../../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary (Ablage abgeschaltet) | A1, T1, E2E-029 |
| E2E-029 „Mandanten löschen“, „der Mandant wird `DELETED`“ | Ausnahme: slice-458 |
| START-E2E-004 | Ausnahme: slice-512 |

### Überschneidungen

| Slice | Gemeinsam | Folge |
|---|---|---|
| [slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md) | `Basiskomposition.kt`, `BasiskompositionTest` | dieser Slice startet danach (§4) |
| [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md), [slice-302](../done/slice-302-validierungsregeln-am-objektpfad-anbinden.md) | `Basiskomposition.kt` in ihren späteren Abschnitten | nicht zugleich; wer als Zweiter beginnt, wartet auf den Merge des Ersten |
| [slice-571](../done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md), [slice-582](../done/slice-582-neuberechnung-mit-unbekannten-urhebern-gegen-jede-identitaet-pruefen.md) | DDL-Fixtures, `durchstich.sql`, `blf-testing` (andere Dateien außer Signaturstand) | slice-571 ist abgeschlossen; neben slice-582 läuft dieser Slice, wer später nach `main` geht, erzeugt die Dateien neu |

- **Planänderung 2026-12-13** (Planner): Haken „Tags“ in §2 und Zeile der Matrix in §3 ergänzt; kein Liefer-Punkt,
  weil er mit der Zahl der Fälle nicht wächst und die Grenze von drei Liefer-Punkten nicht berührt. Anlass: Die Matrix
  der Festlegungen zeigt die Unit-Fälle kaum; neue Fälle entstanden ohne `@spec`, und der Nachtag des Bestands liefe
  ihnen sonst hinterher ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5: ab
  der Annahme tragen neue Fälle ihre Kennungen in Tag-Form). Der Slice ist nicht gestartet; Gegenstand, Liefer-Punkte
  und Abgrenzung bleiben.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-566](../done/slice-566-urheber-ueber-relationspfade-im-prozessschritt-lesen.md)
liegt in `done/`, und kein Slice ändert zugleich `Basiskomposition.kt`. Bei slice-317 und slice-302 zählt der Beginn
des Abschnitts, der diese Datei ändert (Ort: ihre Pläne in `in-progress/` und ihre Zweige). Der aktive Archivpfad aus
slice-315 liegt auf `main`; die Auditkette der Installation und das Grundschema sind gebunden (erfüllt am 2026-12-22).

**Bindung nach außen:** Dieser Slice liegt vor
[slice-522](slice-522-lesende-kern-ports-archivseiten-und-herunterfahren-bauen.md)
in `done/`; 522 übernimmt `archive` und `pendingArchiveEntries` in den Bericht.

**Rückführungen**

- `in-progress` → `next`: Der Zustand der abgeschalteten Ablage braucht über die Tabelle hinaus eine Änderung am Port
  der Persistenz; sie geht in einen eigenen Slice davor.
- `in-progress` → `open`: Wiederanwendung oder Installationsaudit sind nicht aufrufbar.

## 5. Closure-Trigger

Der produktive Pfad und sein PostgreSQL-Nachweis liegen auf `main`. `make gates` besteht.
Unabhängiger Review und Verifikation sind verankert. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Bindungsfehler der aktiven Ablage könnte als Abschaltung fehlgedeutet werden (Zellen A1, A10, A11).
  **Ausgang:** bei Closure.
- E2E-029 bleibt ohne den Teil zum Löschen des Mandanten unvollständig; die Abdeckungsmatrix führt den Fall nur mit
  dieser Grenze im KDoc. **Ausgang:** bei Closure.
- Eine Datenhaltung aus der Entwicklung ohne die neue Tabelle startet nicht. Es gibt kein Release; der Implementer nennt
  im Bericht, ob ein vorhandenes Upgrade-Target sie anlegt. **Ausgang:** bei Closure.

Fragen an den Architect: keine.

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

- **Was hat funktioniert:** offen bis zur Closure.
- **Was ging anders als geplant:** offen bis zur Closure.
- **Steering-Loop-Eintrag:** offen bis zur Closure.
- **Beobachtungs-Register:** offen bis zur Closure.
- **Folge-Slices:** offen bis zur Closure.
- **Risiken aus §6:** offen bis zur Closure.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`).
Die Pfade gehören zum bestehenden BLF-Kern.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus`
Die Durchstichfälle prüfen Paketannahme und tatsächliche Schrittwirkung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
