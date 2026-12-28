# Slice slice-811: Dienstgrenze der Referenzanwendung festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-018-aufteilung-der-referenzanwendung](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:**
[LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) ·
[LH-FA-22](../../../../spec/lastenheft.md#lh-fa-22--end-to-end-tests-für-die-kompositionen-des-nachweises) ·
[LH-FA-39](../../../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) Nr. 1, 3 und 8.

**Berührte Spec-Stellen:** `SPEC-086`, `SPEC-283` Nr. 2 und `ARC-069` (Entwurf). Gelesen: `SPEC-084`,
`SPEC-085`, `SPEC-129`, `SPEC-187`, `SPEC-298`, `SPEC-310`, `SPEC-329`, `SPEC-335` und `SPEC-428`.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-27.

---

## 1. Ziel und Abgrenzung

**Ziel:** Wer die Basiskomposition betreibt, kann sie mit ihrem Laufzeitpaket ohne Testklassen starten.
Wer sie abnimmt, kennt den Weg vom authentisierten Aufruf bis zur beobachtbaren Wirkung. Der Architect prüft
den Entwurf zum Start beider Kompositionen und hält fest, was einen Nachweis von außen trägt.

**Anlass:** Der Quellsatz `durchstich` bindet heute unter anderem die Kompositionswurzel direkt. Die
[Kompositionsanleitung](../../../user/komposition.md#alles-in-einem-jvm-prozess-betreiben)
zeigt den Aufruf der Worker durch die einbettende Anwendung.
Damit kann ein Test die Portwirkung zeigen und trotzdem den Ausfall des regulären Starts übersehen.

**Ausdrücklich nicht enthalten:**

- Kein Hauptcode oder Testumbau. Dienst, Adapter und Betreiberfall haben eigene, einzeln prüfbare Lieferungen.
- Kein neuer REST-Vertrag für interne Funktionen. Funktionen ohne Transportvertrag bleiben Portfälle im Prozess.
- Keine neue Teststufe, keine Umbenennung bestehender Sensoren und keine Lockerung von Release-Gates.
  Die Zuordnung folgt dem Szenario und der tatsächlich geprüften Strecke.
- Kein Eingriff in die Fachregeln für die Rolle. Der Fall in 814 nutzt die geltenden IAM-Verträge.

## 2. Definition of Done

### Liefer-Punkte

- [ ] **Betrieb:** Spezifikation und Sicht bestimmen für das ausgelieferte Paket Eingaben, Start, Bereitschaft,
      Verantwortung der Worker, Stopp und Wiederanlauf. Die Bibliothek bekommt keinen eigenen Server.
- [ ] **Zugang:** Ein REST-Adapter der Anwendung bedient beide Kompositionen. Die Nachweise für Mandant,
      Authentisierung, Entscheidung und Ergebnis sind eindeutig einer Schnittstelle zugeordnet.
- [ ] **Abnahme:** Für den Rollenfall sind die Wirkungen am Prozess, am Ziel und im Audit sowie die
      erlaubten Eingriffe des Runners und die Grenze der Messung vereinbart.

### Abnahme- und Closure-Pflichten

- [ ] Die Zellen in §3 stimmen mit dem freigegebenen Wortlaut überein. Änderungen an Anforderungen gehen
      vor dem Bau an den Nutzer.
- [ ] `make gates` ist grün; für den reinen Dokumentenstand gilt `make docs-check-host`.
- [ ] Unabhängiges Review unter `docs/reviews/` und Verifikation mit Gegenlesung zur Anforderung liegen vor.
- [ ] Der Status der betroffenen Entscheidungen ist gegen den Index geprüft und die Sicht ist nachgezogen.
- [ ] §7 nennt den Lerneintrag, den Registerausgang und die Ausgänge aller Risiken. Die Wellen-Closure prüft
      die Zuordnung von Anker, Folge-Slice und Register.

## 3. Plan (vor Code)

| Ort | Art | Prüfung |
|---|---|---|
| `spec/specification.md` | präzisieren | Betrieb, Außenabnahme und bestehende Vertragsgrenzen |
| `spec/architecture.md` | nachführen | Dienst und Runner getrennt; gleicher Adapter in beiden Kompositionen |
| `docs/plan/adr/` und Index | abgleichen | Bindung des REST-Adapters im Vorschlag, Entscheidung durch den Menschen |
| Pläne 605 bis 608, 812 bis 814 und 512 | prüfen | jede Lieferung hat einen Träger und eine Startbedingung |

Der Architect gleicht den Entwurf mit dem Lastenheft ab. Er prüft vor dem Bau die erforderlichen
Konfigurationsquellen, das Betriebssignal, die Bereitschaftsauskunft, die Fehlerausgänge und die Abschaltfrist.
Die Auskunft verrät weder Schlüssel noch Token oder Mandantendaten. Der Sicherheitskontext stammt
aus der geprüften Identität. Eine Abweichung vom Lastenheft erfordert einen Änderungsantrag.

Die Festlegung zur Dienstgrenze ist im Entwurf von `SPEC-283` Nr. 2 a) bis c) und `SPEC-086` eingetragen.
Der Vorschlag bindet die Bereitschaft an `READY`. Der Laufzeitvertrag aus `SPEC-428` bestimmt Aufbau,
Start der Worker und die Behandlung laufender Aufträge. Die Bestätigung hält den Betreiberweg fest:
Konfiguration und Geheimnisreferenzen nach `SPEC-187`, Prüfung der Bereitschaft, Fehler beim Start, regulärer
Stopp und erneuter Start mit denselben Daten. Der Betreiber braucht dafür keine Testklassen.
Die erste Strecke aus `SPEC-329` umfasst Anlegen, Lesen und Entscheiden. `SPEC-310` Nr. 6 überlässt die
Ausführung dem System. Audit und Wirkung am Ziel sind Orakel. Die technische Probe ersetzt weder Governance
noch die Prüfung der weiteren Komposition.

Zur Prüfung gehört die erste Betriebsauskunft aus 812: §3 von 812 übernimmt aus dem Vertrag die konkrete
Abfrage, die Wirkung bei blockierter Initialisierung und das Verhalten beim Stopp. Sie liefert keine Fachinhalte.
Die Betreiberanleitung muss Konfiguration, geschützte Verbindungen, möglichen Entzug und Fehlerdiagnose
für die Basiskomposition nennen. Die bisherigen Szenariokennungen und die Pflichtläufe bleiben bestehen.

| Zelle | Erwartung im Spec-Review | Rote Gegenprobe am Text |
|---|---|---|
| D1 | Eigene JVM, Betriebskonfiguration, reguläre Initialisierung. Erst nach `READY` kommen Fachaufrufe an. Der Dienst verarbeitet fällige Aufträge selbst und schließt geordnet. | Die Testklasse ist der einzige Startweg oder sie ruft den Worker anstelle der Anwendung auf. |
| D2 | Beide Betriebsformen benutzen denselben REST-Adapter für dieselbe Operation mit identischer Mandantenprüfung und Fehlerantwort. | Ein Test übergibt die Identität als ungeprüftes Feld oder ruft die Fachoperation am Adapter vorbei auf. |
| D3 | Für Ablauf und Neuanlauf führt ein Client den Rollenfall von außen. Aufbau, Beobachtung und Fehlereinbringung sind je Schritt getrennt. | Der Runner schreibt die Genehmigung oder setzt die Verarbeitung nach dem Start selbst fort. |
| D4 | Ein öffentlicher Portfall ohne REST-Vertrag behält sein fachliches Orakel. Die technische Probe eines einzelnen Adapters ersetzt keinen Anwendungsfall. | Ein HTTP-Endpunkt nur für den Test oder ein zweiter Matrixeintrag für denselben Fall gilt als Nachweis. |

Die Prüfungen sind Gegenlesungen mit dem Reviewer. Die Laufbelege für D1 bis D3 folgen in
[slice-812](slice-812-basiskomposition-als-eigenstaendigen-dienst-starten.md),
[slice-813](slice-813-rest-adapter-der-basiskomposition-am-laufenden-dienst-pruefen.md) und
[slice-814](slice-814-befristete-rolle-am-laufenden-dienst-belegen.md).
D4 trennt den öffentlichen Portfall, etwa `E2E-030`, vom Dienstnachweis. Ein Integrationstest eines einzelnen
Adapters behält die Stufe aus [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b).
Die [Aufteilung in zwei Wurzeln](../../adr/0037-aufbau-der-referenzanwendung.md) bleibt bestehen.

## 4. Trigger

**Einplanung** (`open` → `next`): Der Nutzer priorisiert die Welle. Die Vorlage für den Dienst liegt zum
unabhängigen Review vor. Die offenen Fragen aller acht Pläne sind gegen die Vorgaben des Lastenhefts gelesen.

**Start** (`next` → `in-progress`): Die Welle ist eröffnet, das Planreview ist eingearbeitet und ein WIP-Platz
für den Architect frei. Kein anderer Plan im Bau ändert die berührten Festlegungen.

**Bindung:** Erst die dokumentierte Bestätigung des Dienstvertrags und der Abschluss dieses Slice erlauben den
ersten Bau der Welle. Der
[Vorschlag zum Web-Framework](../../adr/0019-web-framework-referenzanwendung-betriebsadapter.md)
steht auf `Proposed`. Die zuständige Person entscheidet über seine Annahme. Der Entwurf allein
gibt keinen Bau frei.

**Rückführungen:** Bei zusätzlichen Verträgen zurück nach `next/` zur Zerlegung. Erweitert der Weg eine fachliche
Zusage des Lastenhefts, zurück nach `open/` bis zur Entscheidung des Nutzers.

## 5. Closure-Trigger

Die drei Punkte in §2 und die Gegenlesung sind belegt. §7 nennt die bestätigte Fassung, das Review, die
Sensorergebnisse und einen Lerneintrag. Der nachgeführte Stand liegt auf `main`.

## 6. Risiken und offene Punkte

- Eine als `Proposed` geführte Wahl könnte wie eine Annahme wirken. Vor dem Bau Status und normativen Text
  getrennt prüfen. **Ausgang:** bei Closure.
- Ein grüner Porttest kann einen ausgefallenen Eingangsadapter übersehen. D2 und D3 prüfen die Reichweite des
  Nachweises. **Ausgang:** bei Closure.

## 7. Closure-Notiz

- **Was gelang:** bei der Closure anhand der Nachweise.
- **Was wich ab:** bei der Closure gegen §3 prüfen.
- **Lerneintrag:** Gegenprobe, Fundstelle und Konsequenz bei der Closure festhalten.
- **Register:** Bei der Closure Beleg oder Ausgang ohne neue Beobachtung nennen.
- **Risiken:** In §6 jeden Ausgang mit Befund oder Beleg abschließen.
- **Prüfläufe:** In dieser Notiz bei der Closure Stand, Exit und Grenzen je Lauf nennen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Die Dienstgrenze führt die Referenzanwendung und die Abnahme zusammen.
Verträge und Abhängigkeiten bilden einen gemeinsamen Prüfgegenstand.

**Vorgelagert — offene Beobachtungen sichten:** Das [Register](../observations/README.md) nennt
beim Entwurf
`BEO-ALL/abweichung-gedeckt-von-proposed-adr` (14 Belege) und
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` (9 Belege).
Die erste Regel ist verkörpert. Der zweite Befund bleibt im Register offen.
§3 belegt die Gegenproben, §4 bindet den Bau an die Entscheidung.
Beim Start die Sichtung wiederholen.

### Sub-Area: Festlegungen zur Referenzanwendung

- **Modus:** GF. Es gibt vor dem ersten Release keine zu migrierende Installation.
- **Konventionen-Dichte:** Die drei Spec-Dokumente und die Gliederung der Abnahmen tragen dieselbe Dienstgrenze.
- **Phase-Reife:** Phase 2. Die Komposition ist gebaut; die Außenabnahme am eigenständigen Prozess fehlt.
- **Evidenz-/Diskrepanz-Risiko:** Ein Start aus Testquellen verdeckt eine fehlende Initialisierung der Anwendung.
- **Reconciliation-Aufwand:** Vergleich der vier Zellen mit den Verträgen bei jedem Wechsel des Trägers.
