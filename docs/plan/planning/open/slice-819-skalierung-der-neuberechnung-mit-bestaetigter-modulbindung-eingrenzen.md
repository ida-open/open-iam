# Slice slice-819: Skalierung der Neuberechnung mit bestätigter Modulbindung eingrenzen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle.

**Bezug:** [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
(Neuberechnung), [LH-FA-37](../../../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) c),
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten),
[ADR-0137](../../adr/0137-bindung-eines-moduls-bis-zum-letzten-schreiben.md) Nr. 2 und 3 und Messauslöser,
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 4.

**Berührte Spec-Stellen:** `SPEC-203` Nr. 2 und 8 · `SPEC-188` · `SPEC-190` · `SPEC-428` Nr. 8 ·
`SPEC-441` Nr. 2 h) und i) · `SPEC-514` · `ARC-103`. Alle bleiben unverändert.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-31.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Messung zeigt, welche Skalierung in Profil A bei aktivem Schutz reproduzierbar ist und
welchen Anteil der Schreibzeit die Transaktionssperren und die Sitzungsbestätigung belegen.

**Anlass.** [slice-572](../in-progress/slice-572-schreibbindung-und-austragung-von-modulen-bauen.md) §7
belegt drei getrennte Reihen für Profil A. Die Durchsätze sind in Aufträgen pro Sekunde angegeben.

| Stand | Ein Replikat | Zwei Replikate | Quote bei Ziel 1,6 |
|---|---:|---:|---:|
| Vor der Anbindung `d5a7ba804` | 50,05 | 76,81 | 1,53459254 |
| Erster Nachlauf `2cbbde5ff` | 60,31 | 81,28 | 1,34783763 |
| Zweiter Nachlauf `0411455de` | 56,18 | 96,98 | 1,72620230 |

Bei aktivem Schutz unterschritt die erste Nachreihe das Ziel, die zweite erreichte es. Gegenüber der
ersten Nachreihe sank der Durchsatz mit einem Replikat und stieg mit zweien. Produktstand und Fremdlast
unterschieden sich. Die Reihen bleiben getrennt. Der Anteil der Bestätigung ist offen. Bei einem Faden
je Replikat und eigener Bindung pro Replikat teilen zwei Worker keine Bindungssitzung.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Der Schutz bleibt in allen Messungen aktiv. Die Transaktion erwirbt die geteilten Sperren. Anschließend
  bestätigt die ursprüngliche Sitzung die Bindung. Erst dann beginnt die Facharbeit. Die Sperren gelten bis
  zum Transaktionsende und sichern das Austragen gegen weitere Schreibvorgänge.
- Der Slice liefert Messbelege. Änderungen am Produkt, am regulären Messwerkzeug oder am Vertrag brauchen
  eine eigene Begründung aus dem Befund. Ein Versuch mit mehreren Fäden je Sitzung ändert das Profil.
- Die Release-Prüfung einschließlich der Gegenproben und der Provisionierungsdauer trägt
  [slice-513](../open/slice-513-veroeffentlichung-sbom-und-release-gates-bauen.md).
  Eine ausstehende, ungültige oder zielverfehlende Pflichtmessung sperrt die Veröffentlichung.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] **Wiederholung.** Das unveränderte `make skalierungsmessung` auf dem geschützten Stand liefert das
      vollständige Raster nach §3 mit Ergebnisprüfungen, bestätigten Schreibvorgängen, Gegenproben und Archivprüfung.
      Der Bericht berechnet die Quote allein für A aus den regulären Läufen.
- [ ] **Diagnose.** Getrennte Läufe in A weisen je Replikat Erwerb des geteilten Schutzes, Antwort der
      ursprünglichen Sitzung und übrige Schreibzeit aus. Der Bericht belegt die Zuordnung zu den Schreibvorgängen,
      die Behandlung überlappender Zeiträume und den Aufwand der zusätzlichen Messung.
- [ ] **Ausgang.** Der Bericht benennt die belegten Zeitanteile und ihre Aussagegrenzen. Verfehlt A erneut
      das Ziel, nennt §7 das Urteil des Architects zum Messauslöser und einen Folge-Slice mit konkretem
      Korrekturauftrag. Ist die Ursache noch offen, benennt dieser Auftrag den nächsten Versuch, der zwischen
      den verbliebenen Erklärungen unterscheiden kann.
      Erreicht A das Ziel, stehen die Unterschiede zu 572 und die Grenze der Reproduktion im Bericht.
- [ ] `make gates` grün. Die Closure belegt gültige Integrations- und Generatorstempel mit `make stempel-check`.
      Bei Lücken fährt sie `make integration-test` und committet die erzeugten Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben oder in §7 festgehalten, dass keine
      Beobachtung angefallen ist.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Anker, Folge-Slices und Register sind für die nächste Wellen-Closure zugeordnet.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/belege/0137/README.md` und eigenes Probenverzeichnis | ergänzen oder anlegen | Aufrufe, Stand auf `main`, Dateien der Diagnose, Images mit Tag und Digest, Eingaben, Rohbelege und Ausgaben nach den [Ablageregeln](../../adr/belege/README.md) |
| `docs/plan/adr/belege/0137/messbericht-skalierung-modulbindung.md` <!-- d-check:ignore (Bericht der geplanten Diagnose) --> | neu | Raster, Felder, Rechnungen, Streuung, Störungen, Aussagegrenzen und Auslöser |
| `referenzanwendung/src/messung/` mit `Verbindungen.kt` und `Replikat.kt` | Diagnose allein in Wegwerfkopie | Zeitgrenzen an den Arbeitsverbindungen und an `Messbindung`, Zuordnung zur Ausleihe und zum Replikat. Die Probe im Belegverzeichnis macht den Unterschied zum regulären Lauf nachvollziehbar. |
| Dieser Plan §7 und bei Bedarf `docs/plan/planning/open/` | ergänzen | Ausgang der Diagnose und konkreter Träger des verbleibenden Befunds |

**Reguläres Raster.** Für A und B je fünf Läufe mit einem und zwei Replikaten bei 10.000 unabhängigen
Aufträgen je Lauf. Innerhalb jedes Profils stammen die Kopien aus demselben Bestand. Audit-Kette und
Grundeinstellungen nach `SPEC-203` Nr. 2 bleiben aktiv. Der Bericht nennt Rechner, CPU- und RAM-Zuteilung,
Fäden, Übernahmegröße, Verbindungsvorrat, Bindungssitzungen und gleichzeitige Arbeit je Messfenster.
Möglichst konstante Fremdlast halten. Gestörte Reihen wiederholen oder die Aussage auf den Aufbau begrenzen.

Die Auswertung nennt je Lauf Dauer, Durchsatz, Fehler, Rest, Mehrfachwirkungen, Ergebnisvergleich,
Zeiten innerhalb und außerhalb der Schreibtransaktion, seriellen Append-Anteil und getrennt Warte- und
Haltezeiten. Je Replikat die bestätigten Rückschreibungen mit Outbox gegen die Schreib-Commits halten.
Für A gilt Median von `LAUF dauer_ns` bei einem Replikat geteilt durch den bei zweien, Ziel mindestens 1,6.
B schreibt rechterelevante Werte. Den Durchsatz für B getrennt je Konfiguration ohne Quotenziel ausweisen.
Auswertungen und Gegenproben beider Profile, Archivprüfung, `ENDE` mit Sensorstatus und Make-Exit belegen.
Eine isolierte Quotenverfehlung ist ein Messbefund. Abbruch, Datenfehler, fehlende Bestätigung oder
unvollständige Prüfung lassen die Messung offen. Ursache klären und den betroffenen Lauf gültig wiederholen.

**Getrennte Diagnose.** Den Stand für das reguläre Raster und die Diagnose in getrennten Arbeitsbäumen
festhalten. Für A bei einem und zwei Replikaten auf gleichen Bestandskopien paarweise mit und ohne zusätzliche
Zeitnahme messen. Reihenfolge wechseln und Laufzeitdifferenzen je Paar ausweisen. Der vorhandene
[Diagnosemodus](../../../../harness/sensors/skalierungsmessung.md) vergleicht A nur mit zwei Replikaten.

Je festgeschriebener Rückschreibung mit Outbox die Dauer des Erwerbs der geteilten Modulsperren auf der
Arbeitsverbindung und die Dauer von `isValid` auf der ursprünglichen Sitzung messen. Reihenfolge, Zugehörigkeit und
Vollständigkeit gegen die Zählungen der Ausleihen prüfen. Eine ausgelassene Zeitmarke und eine falsche
Zuordnung müssen die Auswertung der Probe scheitern lassen. Schutz und Bestätigung selbst bleiben erhalten.
Wartezeit vor dem Aufruf gehört nicht zur Antwortzeit. Für die Restzeit die Vereinigung der Intervalle
im Schreibfenster abziehen. Überlappungen kennzeichnen, Summen je Replikat und Laufzeit getrennt ausweisen.
Die Messung erlaubt keine Vorhersage des Durchsatzes bei Wegfall des Schutzes.

**Einordnung.** Einen belegten Architekturengpass mit den Messdaten dem Architect vorlegen.
Auch bei offenem Engpass löst eine erneute Zielverfehlung in A die Neubewertung aus.
Ein ungeschützter Schreibweg löst sie unabhängig von der Quote aus und verlangt eine eigene Fehlerklärung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Sobald `slice-572` in `done/` liegt, sein §7 das vollständige Raster
und den Messauslöser in A belegt und `main` Schutz, Bestätigung und die Zählung je Replikat enthält.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`, wenn eine dauerhafte Erweiterung des Messwerkzeugs oder ein Umbau des Adapters
  nötig wird. Den Bau als eigenen Auftrag schneiden.
- `in-progress` → `open`, wenn das reguläre Raster nach technischer Fehlerklärung auf dem verfügbaren
  Rechner nicht vollständig ausführbar ist. Abbruch und fehlende Voraussetzung im Plan festhalten.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Der Reviewer kann die Quote und die getrennten Zeiten aus den abgelegten Rohbelegen nachrechnen.
Die Verifikation bestätigt §2 einschließlich des Ausgangs für die gemessene Quote. §7 trägt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Fremdlast oder der Aufwand der Zeitnahme verdecken den Unterschied zwischen einem und zwei Replikaten.
  §3 trennt Laufpaare und dokumentiert die Last je Fenster. **Ausgang:** bei Closure.
- Ein Zeitanteil kann mit dem Engpass verwechselt werden. §3 grenzt die Messung je Replikat gegen
  die Laufzeit und eine gemeinsame Sitzung mehrerer Fäden ab. **Ausgang:** bei Closure.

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

Bei Closure mit Messbericht, Belegen, Review, Verifikation, Lerneintrag, Register, Folge-Slices und
Risikoausgängen ausfüllen.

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

**Sub-Area-Wahl.** Die Skalierungsmessung hat unter `referenzanwendung/src/messung/` eine eigene
Dateifamilie und ist gegen den [Sensor](../../../../harness/sensors/skalierungsmessung.md) prüfbar.
Die Modulbindung im PostgreSQL-Adapter hat mit `PostgresModuleUseStore.kt` und den Vertragsfällen eine
eigene Dateifamilie und ist gegen `SPEC-441` Nr. 2 i) prüfbar. Die Messbelege haben mit
`docs/plan/adr/belege/` und den dortigen Ablageregeln eine eigene Struktur und Konvention.

**Register-Sichtung am 2026-12-31 vor der Closure von 572.** Offen sind
`BEO-ALL/aufwand-der-modulschreibbindung-ungemessen` (2 Belege),
`BEO-ALL/aufschlag-einer-beobachtung-ungemessen` (1),
`BEO-ALL/ursache-vor-gleicher-messbasis-genannt` (1) und
`BEO-ALL/dod-messung-auf-anderem-weg-erhoben` (5). Je ein Beleg liegt zu
`BEO-ALL/vorrat-ohne-bindung-an-fadenzahl`, `BEO-ALL/messprogramm-endet-nach-einer-ausnahme-nicht` und
`BEO-ALL/messaufbau-legt-offene-entscheidung-fest` vor. §3 trennt reguläre Messung und Diagnose, §6 führt
die Risiken. Für `BEO-ALL/messung-unter-fremdlast` gelten die [Ablageregeln](../../adr/belege/README.md).

Alle berührten Sub-Areas sind GF gemäß [Konventionen](../../../../harness/conventions.md).
