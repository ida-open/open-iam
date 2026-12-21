# Slice slice-560: Austragen eines Moduls gegen laufende Prozesse sperren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) (Löschen eines Mandanten),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten);
[ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md) Nr. 7 und
Re-Evaluierungs-Trigger („ein laufender Prozess lässt sich technisch gegen das Austragen sperren“).

**Berührte Spec-Stellen:** `SPEC-101`, `SPEC-256`, `SPEC-279`, `SPEC-299`, `SPEC-386`, `SPEC-428`, `SPEC-441`,
`SPEC-514`, Sicht `ARC-008`, `ARC-009`, `ARC-103`; gelesen: `SPEC-125`, `SPEC-301`, `SPEC-446`, `SPEC-982`, `SPEC-984`.

**Verantwortlich:** Codex (Architect), Zweig slice-560.

**Autor:** Claude (Planner). **Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: Review CR-Abgleich von
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md), Finding N-3
(`docs/reviews/2026-12-19-slice-558-review-cr-abgleich.md`). `ModuleRegistry.deregister` entfernt den Eintrag eines
Moduls aus `blf_installation_module`, wenn keine seiner Tabellen in irgendeinem Mandanten einen Datensatz führt
(`SPEC-428` Nr. 8 b)). Ob ein anderer laufender Prozess das Modul bindet, prüft der Lauf nicht; gehalten ist das allein
durch die Betreiberanleitung. Schreibt ein solcher Prozess nach der Prüfung, nennt das Verzeichnis das Modul nicht mehr,
und ein Löschlauf ohne das Modul erkennt dessen Daten nicht (fail-open gegen
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)).

**Ziel:** Die Entscheidung zum Austragen gegen laufende Instanzen festlegen, einschließlich der Belege für eine
leere Installationstabelle bzw. ein Altbestand-Layout, der Lebensdauer der Bindung und des gemeinsamen Portvertrags.
Der eigenständige Bau mit Port, Migration, Kompositionen, Nachweisen und Betriebsanleitung liegt in
[slice-572](../open/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Bau des Modulverzeichnisses und von `ModuleRegistry.deregister` selbst — sie baut
  [slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md) nach
  [ADR-0132](../../adr/0132-angebotslage-beim-loeschprotokoll-und-schutzlage-geschuetzter-merkmale.md); dieser Slice
  setzt sie voraus (§4).
- Kein DDL beim Austragen — das Framework führt kein DDL aus (`SPEC-256`); die leeren Tabellen entfernt der Betreiber.
- Keine Änderung am Lastenheft — [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c) und
  [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) tragen die Sperre schon.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] [ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md),
      Spec und Sicht sind gemeinsam reviewt und nachgeschaut. Die Annahme durch den Operator, die dann fällige
      Historienzeile und der ADR-Index belegen die Festlegung.
- [ ] Der getrennte Bauplan übernimmt die Erwartung und Gegenprobe je Zusage aus §3, einschließlich des Altbestands,
      der beiden Lebenszykluspfade beim Bindungsverlust und der Vertragsfälle.
- [ ] `make gates` grün. `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)); ändert der Diff einen Auslöser nach
      `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; kein Zähler wird gesetzt, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` und `spec/architecture.md` | update | Port, Lebensdauer, Tabellenherkunft und Prüforakel mit allen betroffenen Listen und Kanten |
| `docs/plan/adr/` | neu und Index | Teilweise Ablösung der bisherigen Entscheidung zum Austragen |
| Plan für 560 und [slice-572](../open/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) | Planschnitt | §4 verlangt bei Änderung an einem Port getrennte Festlegung und Umsetzung |

**Abgleich 2026-12-21:** Der Operator hat die Entscheidung R2 mit
[ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) angenommen und den
Start von 560 freigegeben. Der angenommene Stand liegt auf `adr-0137` (`367d32777`).
Der Ausgangsstand `2eda1897d` und der Anspruchsstand `f767598ac` enthalten den abgeschlossenen
Modulnachweis aus 564. Bei der Übernahme sind
die gemeinsamen Port- und Vertragslisten, die Eintragungsfreigabe, der installationsweite
Verzeichnissperrpunkt, die aktuelle Layoutprüfung und die zusätzlichen Zusagen zu Laufzeitbindung und
historischer Herkunft im gemeinsamen Normstand zu halten. Die unabhängige Prüfung der integrierten Fassung
hält die angenommenen Entscheidungen sowie die benannten Nachweise in 572 gegen diesen Stand.
Die parallelen Läufe 289 und 308 bearbeiten ihre eigenen Produkt- und Prüfpfade. Die hier berührten Norm-,
Index- und Planänderungen werden in der Integrationsfolge abgestimmt; 560 liefert ausschließlich Dokumente.

**Gegenstand des Bauplans.** Die folgenden Erwartungen gehören zur Entscheidung. Ihre Ausführung und Nachweise
liegen bei [slice-572](../open/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md).

| Bestand / Vertrag | Erwartung an den Bau | Gegenprobe im Bau |
|---|---|---|
| `blf-api`, `ModuleUseStore`, Signaturstand und Vertrag `PERS-CT-30` | Im selben Speicher blockieren zwei getrennte Halter A und B desselben Moduls unabhängig. Nach Ende von A bleibt `IN_USE`, nach Ende von B sind leere Tabellen austragbar. Ein drittes, anderes Modul blockiert nicht. | Eine gemeinsame Freigabe für beide Halter lässt das Werkzeug zu früh austragen. |
| `blf-engine`, Registrierung, Aufrufe, Worker und Abschalten, beide Referenzkompositionen | Bindung vor der Registrierung. Während eines Schreibvorgangs in Installation oder Mandant bleibt Austragen bis Commit oder Rollback ausgeschlossen, auch bei Verlust der Laufzeitsitzung. Nach Commit eines Moduldatensatzes ist die Tabellenprüfung weiter `IN_USE`. | Fehlt der Transaktionsschutz, kann ein offener Schreibvorgang die Prüfung überleben. |
| PostgreSQL, zwei Instanzen und unabhängiges Werkzeug | Nach erkennbarer Trennung der Sitzung scheitern weitere reguläre Schreibvorgänge des betroffenen Replikats ohne Fachwirkung, auch mit intaktem Arbeitsvorrat und wenn B das gleiche Modul neu gebunden hat. Nach Neustart registriert sich A vor dem ersten Schreiben neu. Ein offener Werkzeugcommit verhindert die erste Modulschreibung auch bei vorher fehlendem Eintrag. | Bloße Prüfung auf einen vorhandenen Verzeichniseintrag lässt eine alte Instanz wieder zu. |
| Fehler und Lebenszyklus | Fehler bzw. Abbruch der Initialisierung gibt alle Bindungen dieses Versuchs frei. Geordneter Stopp und Crash lösen allein den eigenen Anteil. Ein Prozess mit intakter Sitzung bleibt auch in einer Arbeitspause gebunden. | Bleibt eine Teilsperre bestehen, kann das Werkzeug nach Ende der letzten Instanz das leere Modul nicht austragen. |
| Betrieb und Adapter anderer Anbieter | Eigene Verbindungsquelle und Arbeitsvorrat der Größe eins erlauben die gesonderte Sitzung. Fehlender Pflichtport oder ungesicherte Bindung verhindert den Start. Vor erstmaligem Austragen mit dem neuen Werkzeug alle Schreiber ohne den neuen Vertrag beenden. | Bei nichtleerer Modulmenge sperrt der fehlende Port den Start. |
| Schemawechsel und Restore | Der Installationsstand belegt die Zuordnung aller Ressourcen-, Typ-, Historien- und Relationstabellen zu den liefernden Artefakten. Nur Altzeile oder fehlende Herkunft: `IN_USE`. Nachgewiesen vollständig und leer: `DEREGISTERED`. | Die bloße aktuelle Deklaration lässt das verbliebene frühere Layout aus. |
| Lebenszyklus und Port | Leere Modulmenge ohne Pflichtport, Sitzung und Registrierung. Nach Verlust beim Start: `CREATED`, neuer Versuch auf derselben Komposition erwirbt eigene Bindung. Nach `READY`: `SHUTTING_DOWN`, dann `CLOSED`, neue Komposition. Doppeltes Schließen lässt Fremdbindung bestehen. Ausschluss und Leerheitsprüfung im Mandantenraum: `ScopeViolation`. | Ein lokaler Zustand für alle Versuche erlaubt eine entwertete Bindung erneut oder verhindert den zulässigen zweiten Versuch. |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`):
[slice-564](../done/slice-564-modulverzeichnis-und-bindung-beim-loeschprotokoll-bauen.md)
liegt in `done/`; mit ihm stehen
das Modulverzeichnis und `ModuleRegistry.deregister` im Hauptquelltext von `blf/core/blf-engine`.

**Rückführungen.** Der im Ausgangsplan genannte Portbedarf ist eingetreten.
[slice-572](../open/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) übernimmt den Bau.

- `in-progress` → `next`, wenn das gemeinsame Review einen weiteren eigenständigen Entscheidungsgegenstand feststellt.
- `in-progress` → `open`, wenn der Operator die Folgeentscheidung nach Review und Nachschau nicht annimmt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Operator hat die gemeinsam reviewte Festlegung nach Nachschau angenommen, und der getrennte Bauplan übernimmt
die Vertrags- und Integrationsorakel aus §3. §7 enthält die Belege und den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Sitzungskosten und zusätzlicher Abgleich je Schreibtransaktion: Der Bauplan übernimmt die Prüfung am
  Arbeitsvorrat der Größe eins und die Messung der schreibenden Referenzkomposition. **Ausgang:** bei Closure.
- Fehlende belastbare Artefaktherkunft nach Restore: Die Entscheidung legt `IN_USE` fest. Im Bauplan stehen
  der nicht belegbare Altbestand und der positiv belegte Leerfall. **Ausgang:** bei Closure.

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
- **Folge-Slices:** [slice-572](../open/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) übernimmt Port,
  Installation und Nachweise.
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

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (`ALL` in `harness/conventions.md`), die einzige deklarierte Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/aufrufer-oder-sperre-ohne-vertrag` — 1, offen; die Sperre gegen laufende Prozesse gehört zu dieser Klasse, und
die Festlegung nennt ihren Träger im Vertrag.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
