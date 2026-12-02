# Slice slice-036-latenzmessung-million-objekte: Latenzen von Autorisierung und Audit im Lastprofil

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** wave-001-geruest-und-gates.

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
[LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
[LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung);
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** `SPEC-123`, `SPEC-188`, `SPEC-189`, `SPEC-190`, `SPEC-203`, `SPEC-284`, `SPEC-285`,
`SPEC-386`, `SPEC-399`, `SPEC-400`, `SPEC-404`.

**Verantwortlich:** Claude Code auf open-iam-w2 (Zweig `slice-036`)

**Autor:** Claude Code. **Datum:** 2026-12-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Vor dem Bau ist gemessen, ob Entscheidungen, Listen und die Prüfungen auf eigene Vorteile im Lastprofil
tragen.

Aus `slice-001` herausgeschnitten am 2026-12-01 (Entscheidung des Nutzers: Stufe 2 klein).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die Skalierung mit einem und zwei Workern — Gegenstand von `slice-001`.
- Produktiver Code — der Prototyp wird verworfen.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Latenzen im Lastprofil `PERF_LOAD_PROFILE` mit `PERF_POLICY_PROFILE` auf einem Messbestand, der über die Driving
      Ports des Prototyps geladen ist: Mutationen mit Vorteilsprüfung, Zielvergleich, Vorabberechnung und
      Serialisierung über den Rechtezähler gegen `API_MUTATION_P95_MS`, Lesen gegen `API_READ_P95_MS`, dazu
      Einzelentscheidung, Stapel und beide Listenabfragen
      ([LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance),
      [LH-FA-51](../../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen),
      [LH-QA-40](../../../../spec/lastenheft.md#lh-qa-40--nachweis-der-autorisierung)).
      Beleg: [Messbericht](../../adr/belege/0023/messbericht-slice-036.md) §5 und §6, Nachmessung auf dem Bestand,
      den §3 allein über die Ports lädt; Verifikation, DoD-Tabelle Zeile 1 „bestätigt“, jede Zahl gegen
      `nachmessung.txt` nachgerechnet.
- [x] Ein Bericht nennt je Zusage, ob sie hält; für jede, die nicht hält, Alternative und Preis.
      Beleg: Messbericht §7, keine gemessene Zusage hält nicht; Verifikation Zeile 2. Die Lücke V-3 (eine Zeile zu
      [LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)) schließt `d8d1936`.
- [x] `make gates` grün. Beleg: Verifikation auf `eed1cc5`, Exit 0. Danach ändern `80bc5cb`, `d8d1936` und diese
      Closure allein Markdown unter `docs/`; `make docs-check` ist auf dem Closure-Stand grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
      Beleg: `docs/reviews/2026-12-01-slice-036.md`, frischer Kontext ohne den des Implementers, Stand bis
      `a577cb9`; zu den Korrekturen ohne Report siehe §7 (V-4).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist. Beleg: kein Vertrag berührt, `spec/` und die ADRs in
      keinem Commit geändert (Verifikation Zeile 5); der Beleg-Index `docs/plan/adr/belege/0023/README.md` ist
      nachgezogen.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zaehler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) prüft die Closure der Welle `wave-001-geruest-und-gates`.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Prototyp in einem verworfenen Verzeichnis; Proben unter `docs/plan/adr/belege/` | neu | Messbestand und Lastprofil |
| Messbericht unter `docs/plan/adr/belege/` | neu | Beleg zu den Leistungszusagen |

Ansatz (Festlegung der ausführenden Session, 2026-12-01; Budget 180 Agentenminuten für Bau und Probe, die Messläufe
zählen nicht mit):

- Wegwerf-Prototyp in Kotlin unter `docs/plan/adr/belege/0023/latenz-kotlin-pg19/`, gebaut wie der aus `slice-001`
  (Maven-Image, feste Versionen, Docker Compose, Images per Digest). Kein Modul des Frameworks, kein Gradle-Projekt.
- **Driving Ports** als HTTP-Schnittstelle der Anwendung nach den Operationen der Spezifikation: Objekt anlegen mit
  Relation, Objekt lesen, Objekt ändern mit erwarteter Version, Relation anlegen, Einzelentscheidung, Stapel,
  Objektliste und Identitätenliste. Jeder Aufruf trägt ein signiertes Token, das die Anwendung prüft.
- **Umgebung** nach `PERF_TEST_ENVIRONMENT`: Anwendung und Datenbank teilen 3 Kerne, der Lastgenerator hat einen
  eigenen. Der Rechner ist der Entwicklungsrechner, nicht der CI-Runner; der Bericht nennt Zuteilung und Last.
- **Bestand** nach `PERF_LOAD_PROFILE` und `PERF_POLICY_PROFILE`, allein über die Ports geladen: 1000 Einheiten in
  zehn Bäumen der Tiefe 4, 100 Gruppen in zwei Ebenen, 10000 Identitäten, Zuweisungen, 1.000.000 Objekte zu je 10
  Attributen, je an einer Einheit. Der Ladeweg erzeugt Audit-Kette und Outbox wie jede Mutation.
- **Modell:** 20 Rollenregeln, 2 Erlaubnisse über Beziehungswege, 2 Verbote, 2 Bedingungen, im Code des Prototyps
  ausgewertet. Die Anfragen stellen Principals, denen das Modell sie erlaubt.
- **Mutation:** Rechtezähler (geteilt oder exklusiv), Prüfung auf eigene Vorteile vorher und nachher mit Zählung des
  Aufwands, Zielvergleich für die Handelnde, Vorabberechnung eines berechneten Attributs, Objekt mit Version, Outbox,
  Audit-Kette mit SHA-256; jede zehnte erzeugt einen Provisionierungsauftrag.
- **Läufe:** je 15 Minuten mit 100 Requests/s nach Warmup, 90 % Lesen und 10 % Ändern, gleichverteilt. Ein Lauf ändert
  ein rechterelevantes Attribut, einer ein nicht rechterelevantes; ein dritter misst die vier Abfragearten neben dem
  Lastprofil.
- Was nachgebildet ist und was nicht, nennt der Bericht wie in `slice-001`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): `slice-001` liegt in `done/`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Der Messbestand lässt sich nicht in einem Lauf laden.
- `in-progress` → `open` (blockiert — Carveout?): Die Messumgebung steht nicht zur Verfügung.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Definition of Done ist erfüllt, `make gates` ist grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Das Laden über die Driving Ports dauert so lange, dass der Lauf nicht wiederholbar ist. — **Ausgang:** entfallen
  (Begründung in §7).
- Große Änderungen werden häufig an der Aufwandsgrenze abgewiesen (aus `slice-001`). — **Ausgang:** weiter offen: →
  `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze` im Register (Begründung in §7).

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

- **Was hat funktioniert:** Der Bestand von 1.000.000 Objekten entstand allein über die Ports in einem Lauf (39
  Minuten) und trug Hauptlauf und Nachmessung. Beide Zielwerte von
  [LH-QA-05](../../../../spec/lastenheft.md#lh-qa-05--api-performance) halten im Prototyp mit Abstand Faktor 35 bis
  55 (Messbericht §5, §7). Review und Verifikation rechneten die Zahlen gegen die Protokolle nach; nach den
  Korrekturen zu F-6 trägt jede, und die Verifikation fuhr den abgelegten Stand auf einer anderen Maschine mit
  20.000 Objekten erneut. Der offen getaktete Lastgenerator (Zeit ab dem geplanten Sendezeitpunkt) hielt beiden
  Prüfungen stand.
- **Was ging anders als geplant:**
  - Der Hauptlauf maß mit der Policy-Entscheidung in einer eigenen Lesetransaktion vor der ändernden, gegen `SPEC-385`
    Nr. 10, und ohne `commandId` und Versionshistorie; das Review fand es (F-2, F-3). Die Nachmessung lief mit dem
    korrigierten Stand auf demselben Bestand; die Entscheidung unter dem Zähler kostet im Median 0,7 ms.
  - Die Obergrenze je Mandant stand zuerst als 470/s, abgeleitet aus der Laderate (F-1). Die Korrektur setzte den
    Kehrwert der gemessenen Haltezeit (rund 115/s) und ließ die Haltezeit der Neuberechnung aus (V-1, Rest von F-5);
    `d8d1936` benennt sie als ungemessen.
  - Der Abfragen-Lauf lief 600 s statt 900 s (F-10) und wurde in der Nachmessung nach Plan wiederholt.
  - Der Messbericht lag zuerst unter `docs/plan/planning/`, obwohl §3 die Belege nannte; Vorbild war der Bericht von
    `slice-001`, der damals dort lag. `eb5234a` verschob ihn nach
    [MR-001](../../../../harness/conventions/MR-001-belege-der-adrs.md).
  - Auf demselben Rechner liefen beim Laden und in je einem Lauf von Hauptlauf und Nachmessung Läufe anderer
    Sitzungen ohne Bindung an die Kerne; der Bericht nennt sie, das Protokoll nicht (F-12).
  - Ohne `TCP_NODELAY` hing jede Antwort rund 40 ms; vor der Messung behoben, die Probeläufe davor verworfen.
  - Das aus `slice-001` übernommene Risiko der großen Änderungen hatte in §3 keinen Lauf.
- **Reviews:** `docs/reviews/2026-12-01-slice-036.md` (Stand bis `a577cb9`), Verifikation
  `docs/reviews/2026-12-01-slice-036-verifikation.md` (Stand `eed1cc5`, auf `open-iam-w1`).
- **Korrekturen ohne Review-Report (V-4):** Entschieden: keine Nachschau für `97f6552` und `d8d1936`.
  - `97f6552` (Entscheidung in der Transaktion, `commandId`, Historie, Haltezeit, Nachmessung, Bericht) hat die
    Verifikation geprüft, ein anderer Kontext auf einer anderen Maschine: jeden Befund des Reviews gegen Code und
    Protokoll, jede Zahl des Berichts gegen `nachmessung.txt`, den Plan gegen den Code, dazu einen Probelauf des
    abgelegten Stands. Was eine Nachschau prüfte, die behobenen Findings, ist damit geprüft; gefunden hat sie V-1 bis
    V-3, je LOW. Kein Befund berührt die Aussage, auf die sich die Welle stützt (Abstand Faktor 35 bis 55).
  - `d8d1936` hat kein anderer Kontext geprüft. Es ändert allein den Bericht (22 Zeilen) und verengt Aussagen auf V-1
    bis V-3, V-6 und V-7. Neu sind zwei Zahlen, beide aus der Verifikation: 5629 = 14.614 − 8985 und 1,02 ms. Ein
    Fehler darin fasste eine Einschränkung falsch, kippte aber kein Urteil in §7.
  - Die DoD-Zeile „Review“ stützt sich auf den Report; die Prüfung von `97f6552` ist Verifikation, nicht Review.
    Dass die Korrektur neue Befunde trug, zählt das Register (`korrektur-erzeugt-neue-luecke`).
- **Übrige offene Punkte aus Review und Verifikation:**
  - F-12 (übergeben): Der Bericht weist die Nebenlast in §2 als nicht protokolliert aus; die Beobachtung steht im
    Register (`messung-unter-fremdlast`). Ein gemeinsamer Datenträger bleibt als Grenze unbenannt; der Prototyp wird
    nicht mehr gemessen.
  - F-5 (zur Hälfte): Die Rechnung steht; die Haltezeit der Neuberechnung ist seit `d8d1936` als ungemessen benannt
    (§8). Die Frage geht mit dem Steering-Loop-Eintrag an die Spezifikation.
  - V-1 bis V-3: behoben in `d8d1936` (Messbericht §1, §5, §7, §8).
  - V-5: Die im Review genannten Commits gibt es nach dem Rebase nicht; die Zeilenverweise treffen `ce11337`. Kein
    Ausgang im Slice; Register (`review-zitiert-stand-vor-dem-rebase`).
  - V-6: Messbericht §7 benennt es. Commit und Zusammensetzung des Modells im Protokoll verlangt `SPEC-203` Nr. 1
    vom Bericht des Gates; der Slice, der `make performance-test` baut, hat die Anforderung. Kein Ausgang im Slice.
  - V-7: Messbericht §7 benennt es; siehe Risiko 1 unten.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke: `SPEC-203` Nr. 1 führt als serielle Grenze je Mandant allein den
  Kettenkopf (Obergrenze der Append-Rate gleich Kehrwert der Commit-Latenz) und verlangt im Bericht des Gates
  Commit-Latenz und Wartezeit am Kettenkopf. Enger bindet bei rechterelevanten Änderungen der exklusive Rechtezähler
  (`SPEC-386` Nr. 6): Im Prototyp hält eine solche Änderung ihn p50 8,6 ms, vom Kettenkopf bis nach dem Commit
  vergehen p50 1,6 ms (Messbericht §5), und die Neuberechnung nimmt ihn zusätzlich (§8). Haltezeit und Wartezeit am
  Rechtezähler muss der Bericht des Gates nicht nennen; die Grenze je Mandant für rechterelevante Änderungen bliebe
  damit auch nach `make performance-test` unbelegt. Geschlossen wird sie durch eine Präzisierung der Spezifikation.
  Kein Zielort und kein Herkunfts-Anker: Verkörpert ist mit diesem Slice nichts, und keine Beobachtung hat dafür die
  Schwelle erreicht (`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln).
- **Beobachtungs-Register (`../observations/`):**
  - `evidence/slice-036.md` in `BEO-ALL/auslassung-ohne-benennung` ergänzt (F-2, F-3: die Liste „Nicht
    nachgebildet“ ließ zwei Abweichungen aus) — 2×.
  - `evidence/slice-036.md` in `BEO-ALL/korrektur-erzeugt-neue-luecke` ergänzt (V-1, V-2 aus der Korrektur zu F-1 und
    der Nachmessung) — 8×, Stand bleibt `verkörpert`. Für den Lese-Schritt der Welle benannt: Die verkörperte Regel
    steht im Abschnitt Spec-Review des Reviewer-Skills; dieses Auftreten ist ein Messbericht.
  - `evidence/slice-036.md` in `BEO-ALL/zwei-gegenstaende-in-einer-arbeitskopie` ergänzt (während des Gate-Laufs der
    Verifikation legte eine andere Sitzung im selben Arbeitsbaum einen Report an) — 2×.
  - `BEO-ALL/aussage-ueber-den-messumfang-hinaus/` neu angelegt, Belege `evidence/slice-036.md` (F-1, F-4, F-7, V-2)
    und `evidence/slice-001.md` (Klasse der Nachschau von `slice-001`, dort nicht eingetragen) — 2×.
  - `BEO-ALL/messung-unter-fremdlast/` neu angelegt, Belege `evidence/slice-036.md` (F-12, Probelauf der
    Verifikation) und `evidence/slice-001.md` (Messbericht §2 und Nachschau, dort nicht eingetragen) — 2×.
  - `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze/` neu angelegt für Risiko 2, Belege `evidence/slice-036.md` und
    `evidence/slice-001.md` (dort in §6, ungemessen übergeben) — 2×.
  - `BEO-ALL/review-zitiert-stand-vor-dem-rebase/` neu angelegt, Beleg `evidence/slice-036.md` (V-5) — 1×.
  - Geprüft und nicht zitiert: `BEO-ALL/messaufbau-legt-offene-entscheidung-fest` — die Lage der Entscheidung legt
    `SPEC-385` Nr. 10 fest, der Prototyp wich ab, statt eine offene Frage zu entscheiden; das zählt
    `auslassung-ohne-benennung`. `BEO-ALL/waechter-zusage-gilt-am-rand-nicht` — kein Wächter beteiligt.
    `BEO-ALL/urheberregeln-oeffnen-ketten` (Sichtung in §8) — an den Regeln zu auslösenden Personen änderte der Slice
    nichts.
  - Kein Eintrag für den falschen Ablageort: Seit `slice-001` nennen
    [MR-001](../../../../harness/conventions/MR-001-belege-der-adrs.md) und die Regeln der Ablage den Ort eines
    Messberichts, und das Vorbild unter `docs/plan/planning/` ist verschoben; die Ursache besteht nicht mehr.
  - Über der Schwelle steht allein `korrektur-erzeugt-neue-luecke`, und die ist schon verkörpert.
- **Folge-Slices:** keine.
- **Risiken aus §6:**
  1. Das Laden dauert so lange, dass der Lauf nicht wiederholbar ist — **entfallen:** Der Bestand lud in einem Lauf
     in 39 Minuten (Messbericht §3) und trug vier Profilläufe und zwei Abfragen-Läufe; die Rückführung aus §4 trat
     nicht ein, und `SPEC-203` Nr. 1 erlaubt, den Stand zu sichern. Die 39 Minuten gelten für den ersten Stand; der
     abgelegte schreibt je Anlage eine Zeile Versionshistorie mehr und ist nur mit 20.000 Objekten geladen (V-7,
     Probelauf der Verifikation). Den Ladeweg des Frameworks misst das Gate selbst; der Prototyp wird verworfen.
  2. Große Änderungen werden häufig an der Aufwandsgrenze abgewiesen — **weiter offen:** →
     `BEO-ALL/grosse-aenderung-an-der-aufwandsgrenze`. Nicht eingetreten: Gemessen ist es nicht (Messbericht §8).
     Kein Folge-Slice, weil der Prototyp es nicht messen kann: Er zählt den Aufwand mit Konstanten statt nach
     `SPEC-386` Nr. 5 (F-13), und ein neuer Prototyp mäße seine eigene Suche, nicht die des Frameworks. Entscheiden
     kann es der Pflichtfall POL-E2E-035 der Spezifikation (Änderung an einer oberen Einheit über einem Bestand vom
     Zehnfachen der Grenze gelingt für Unbeteiligte), sobald die Prüfung auf eigene Vorteile gebaut ist. Der
     Closure-Trigger der Welle verlangt Folgen für Zusagen, die nicht halten; eine ungemessene ist keine.
- **Drei Paarungen:** prüft die Closure der Welle.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/urheberregeln-oeffnen-ketten`.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
