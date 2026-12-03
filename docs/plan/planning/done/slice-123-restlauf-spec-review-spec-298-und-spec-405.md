# Slice slice-123: Restlauf des Spec-Reviews über SPEC-298 und SPEC-405

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.

**Welle:** ohne Welle.

**Bezug:** [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen),
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).

**Berührte Spec-Stellen:**
[SPEC-298](../../../../spec/specification.md#spec-298--produktbindung-der-adapter-und-bestückung-weiterer-kompositionen)
(geändert) ·
`SPEC-405` (Tabellenzeile der REST-Pfade unbestimmter Werte; trägt keine eigene Überschrift; geändert) ·
[SPEC-403](../../../../spec/specification.md#spec-403--bestätigen-unbestimmter-berechneter-werte) Nr. 2 bis Nr. 4
(geändert, die Seiten der Liste, die Vorschau ohne Vermerk und der fehlende Digest, die `SPEC-405` trägt) ·
Verweise auf `SPEC-298` in `SPEC-187`, `SPEC-254` Nr. 3, `SPEC-283` Nr. 2 und in zwei Zeilen von §Transportabsicherung
und Testmatrix (geändert) · Register `THR-082`, `THR-083`, `SEC-102`, `SEC-110`, `E2E-054` (neu).

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-123`)

**Autor:** Claude Code (Planner). **Datum:** 2026-12-03.

---

## 1. Ziel und Abgrenzung

**Ziel:** `SPEC-298` und `SPEC-405` sind im Sinne von
[MR-005](../../../../harness/conventions/MR-005-spec-review.md) gegen das Lastenheft gelesen; je Abschnitt steht ein
Befund oder ein Negativbefund im Review-Report. Beide hat in den Spec-Reviews von `wave-009-spec-review` kein Lauf
gelesen (Nachverifikation `slice-016` V-1). Gebiet: **31 Zeilen** in `spec/specification.md` — `SPEC-298` 30 Zeilen
(Überschrift bis zur Leerzeile vor `SPEC-429`, ermittelt mit `awk`), `SPEC-405` 1 Tabellenzeile; weit unter der
Grenze von 3.000 Zeilen des Leitfadens. Der Review-Lauf folgt `.harness/skills/reviewer.md` §Spec-Review; Rolle
Reviewer.

**Der Architect-Lauf** (Rolle Architect, vor dem Review) legt je Punkt den Ausgang fest: Spec-Festlegung, Hinnahme in
einer `Proposed`-ADR oder weiter offen mit Träger (§6). Das Lastenheft (Entwurf 0.93.0) ändert er nicht; was eine
Änderung bräuchte, steht in §6 als „weiter offen, Lastenheft-Bedarf“.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen ungelesenen Stellen (fünf Kennungen des Lastenhefts ohne Negativbefund, zwölf Pflichtfall-Reihen) — sie
  liest die bauende Welle vor dem Bauen (Roadmap, „liest vor dem Bauen“); ein Review ohne Diff vor dem Bau wäre dort
  unverhältnismäßig.
- Das Beheben von Befunden, die der Review danach findet — sie bekommen ihren Ausgang im Report (Träger, Nachtrag oder
  akzeptiert); ein Slice mit Änderungen in `spec/` entsteht je Befundgruppe. Behoben sind in diesem Slice allein die
  Punkte aus §6, deren Ausgang „Spec-Festlegung“ ist.
- Eine Änderung des Lastenhefts — sie verlangt eine eigene, reviewte Änderung mit Version-Bump (§6, Lastenheft-Bedarf).

## 2. Definition of Done

- [x] Review-Report unter `docs/reviews/` mit Befund oder Negativbefund je `SPEC-298` und `SPEC-405` gegen die
      zugeordneten Anforderungen, auch gegen die Änderungen aus §3, Ungeprüftes genannt.
- [x] Je Befund ein Ausgang mit Träger (Spec-Festlegung, `Proposed`-ADR, Slice in `open/`, Nachtrag oder akzeptiert).
- [x] Der Nachtrag in `done/wave-009-spec-review-results.md` nennt den Stand beider Abschnitte.
- [x] `make gates` grün.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben oder „keine angefallen“ notiert; kein Zähler wird
      gesetzt.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen — von der nächsten Welle-Closure.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` · `SPEC-298` | update | Nr. 2 bis Nr. 5 nennen die Bedingung der Aussage („ohne Adapter“ nur ohne Broker bzw. mit gleichem Adapter aller Prozesse; Konformität eines eigenen Adapters, die Fixtures prüfen Schema, DDL und Ablageort nicht); neu Nr. 6 (übrige Adapter), damit der Satz der Modulmatrix, `SPEC-298` lege das Produkt je Adapter fest, trägt |
| `spec/specification.md` · `SPEC-187`, `SPEC-254` Nr. 3, `SPEC-283` Nr. 2, Transportabsicherung, Testmatrix | update | Verweise auf `SPEC-298` für Aussagen, die dort nicht stehen (drei Broker, mTLS am Broker, Bestückung der weiteren Komposition, „gilt, sobald“), auf den tragenden Abschnitt gesetzt |
| `spec/specification.md` · `SPEC-403` Nr. 2 a), Nr. 3, Nr. 4 und die Zeile `SPEC-405` | update | Seiten der Liste (Ordnung, `cursor`, `limit`, nichts Unlesbares), Vorschau ohne Vermerk, fehlender `previewDigest` als Formfehler, `Cache-Control: no-store` an jeder Antwort des REST-Driving-Adapters (`SPEC-129`) |
| `spec/specification.md` · Register | update | `THR-082` (Hinnahme, `Hoch`), `THR-083` (gemindert, `Hoch`), `SEC-102`, `SEC-110`, `E2E-054`, Zeilen der Rückverfolgbarkeit zu [LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), Historie |
| `spec/architecture.md` · Betriebsmodelle | update | Spalte „ohne Adapter“ nennt die Bedingung „Installation ohne Broker“ |
| `docs/plan/adr/0086-…`, `docs/plan/adr/README.md` | neu / update | Entscheidung (`Accepted`) zu `THR-082` mit vier Alternativen, herstellbarem Aufbau und Trigger; Index |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/autorisierung-einrichten.md` | update | Ist-Zustand: was die Vertragsfälle nicht prüfen; Seiten, Fehler und Köpfe der unbestimmten Werte |
| `docs/reviews/<datum>-slice-123-….md` | neu | Report des Spec-Reviews (Reviewer, nicht der Planner) |
| `docs/plan/planning/done/wave-009-spec-review-results.md` | update | Nachtrag zum Stand beider Abschnitte |

**Nummernblock:** die ADR `0086` (siehe §6), `THR-082` bis `THR-089`, `SEC-102` bis `SEC-110`, `E2E-054` und
`E2E-055`; vergeben sind die ADR `0086`, `THR-082`, `THR-083`, `SEC-102`, `SEC-110` (`SEC-103` hat ein anderer Slice
belegt), `E2E-054`. Am Stand `514b4e60` von `main` waren sie frei: Das Register führt `THR-079`, dann `THR-090`
(`THR-080` und `THR-081` stehen im Register der Lieferkette), `SEC-101`, dann `SEC-111`, `E2E-053` als letzte Zeile,
der Index der ADRs `0085`, dann `0087`. `E2E-053` war schon vergeben; der Block beginnt deshalb bei `E2E-054`.

## 4. Trigger

**Start** (`open` → `next`): Entscheidung des Operators; der Slice hängt an keiner Welle.

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Zuordnungen von `SPEC-298` und `SPEC-405` verlangen das Lesen weiterer
  Abschnitte jenseits von 3.000 Zeilen — dann Teilung nach Leitfaden.

## 5. Closure-Trigger

DoD vollständig und `make gates` ist grün.

## 6. Risiken und offene Punkte

- Der Lauf liest eine Abhängigkeit (etwa den Broker nach `SPEC-298` Nr. 3) nicht mit — **Ausgang:** bei Closure;
  der Report nennt sie unter „Ungeprüft“. Der Architect-Lauf las dazu `SPEC-429` Nr. 1 und Nr. 2, `SPEC-492` Nr. 3 g)
  und Nr. 7, `SPEC-454` Nr. 7, `SPEC-411` Nr. 3, `SPEC-299`, `SPEC-441` Nr. 1, `SPEC-122` a), `SPEC-222` Nr. 1,
  `SPEC-126`, `SPEC-129` und `SPEC-443` Nr. 1; nicht gelesen sind die Kafka- und NATS-Abschnitte `SPEC-430` und
  `SPEC-431` über Nr. 5 bzw. Nr. 6 hinaus.
- „Ohne Adapter“ galt in `SPEC-298` Nr. 3 und Nr. 4 ohne Bedingung; die tragenden Abschnitte binden es an eine
  Installation ohne Broker bzw. an gleiche Bestückung aller Prozesse. — **Ausgang:** entfallen; Träger: `SPEC-298` Nr.
  3 und Nr. 4 mit den Zeigern auf `SPEC-492` Nr. 7 b) und `SPEC-454` Nr. 7, geprüft von `E2E-045` und `E2E-048`.
- „Ein eigener Adapter gilt, sobald er die Fixtures besteht“ (`SPEC-298` Nr. 2 und Nr. 5, `SPEC-254` Nr. 3) sagte mehr
  als [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) und `SPEC-299` Nr. 3. —
  **Ausgang:** entfallen; Träger: die Fassung „weist seine Konformität nach“ mit den Grenzen der Fixtures;
  `OWN-ADAPTER-01` prüft die Fixtures. Dass Schema, DDL und Ablageort eines eigenen Adapters kein Fall prüft, ist ein
  **akzeptiertes Negativ**; Träger: `SPEC-298` Nr. 2 und Nr. 5, `SPEC-411` Nr. 3. Das Lastenheft sagt es selbst (der
  Adapter leitet sein Schema selbst ab; ob die Ablage getrennt liegt, prüft das System nicht), und ein Fall kann den
  Ablageort eines fremden Adapters nicht sehen.
- Verweise anderer Abschnitte auf `SPEC-298` Nr. 3 für drei Broker und mTLS am Broker (zwei Stellen, davon die
  Testmatrix des Laufs `distributed`) und auf `SPEC-298` Nr. 4 für die Workflow-Engine der weiteren Komposition;
  `SPEC-107` nennt `SPEC-298` als Stelle des Produkts je Adapter, das für Beobachtbarkeit, OIDC, Integrationen,
  Quellen und Connectoren dort fehlte. — **Ausgang:** entfallen; Träger: `SPEC-298` Nr. 6 und die Verweise auf
  `SPEC-187` Nr. 10 und Nr. 12, `SPEC-430` Nr. 5 und `SPEC-431` Nr. 6; `grep -n 'SPEC-298 Nr. 3\|SPEC-298 Nr. 4'
  spec/specification.md` trifft allein `SPEC-187` Nr. 12 und die Zeile der Transportabsicherung, die beide tragen.
- `ARCH-NEG-01` führt je ein Beispiel für die fünf Techniken aus
  [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln), nicht für Ktor,
  Temporal und den PostgreSQL-Treiber, die `SPEC-298` nennt. — **Ausgang:** akzeptiertes Negativ; Träger: `SPEC-061`
  und die Regel `HEX-02` (`SPEC-279`), die alle drei in ihrer Liste der Techniken im Kern tragen; Grund: Das
  Lastenheft verlangt ein Beispiel je genanntem Produkt nicht, und ein Beispiel mehr ändert die Befundmenge der
  Fixtures von `make architecture-check`. Trigger: ein Import von Ktor, Temporal oder des PostgreSQL-Treibers im Kern,
  den `make architecture-check` nicht meldet; dann kommt das Beispiel.
- Zwei Prozesse einer Installation mit verschiedenen Brokern: Die Pflicht gleicher Broker (`SPEC-429` Nr. 1) hatte
  weder eine Prüfung noch einen Eintrag im Register. Die Stufe `Hoch` folgt aus der Folge: Ein Dienst, der aufgrund
  des Ereignisses Rechte entzieht, erhält es nie (wie `THR-079`, Hoch). — **Ausgang:** weiter offen; Träger: `THR-082`
  im Register mit dem Rest „Nicht verhindert“,
  [ADR-0086](../../adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md) (`Accepted`) und die
  Zeile `wave-008-release` der Roadmap (Entscheidung des Security Owners zu `residualRisk` bzw. befristete
  Risikoakzeptanz nach [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
  Trigger: das Release-Gate); die ADR ist angenommen (Freigabe des Operators, 2026-12-03), die Hinnahme gilt.
- Produktbindungen, die nur eine `Proposed`-ADR trägt: Ktor
  ([ADR-0019](../../adr/0019-web-framework-referenzanwendung-betriebsadapter.md)), im Lastenheft nicht genannt;
  Temporal ([ADR-0021](../../adr/0021-workflow-engine.md)), Kafka
  ([ADR-0036](../../adr/0036-kafka-als-produkt-des-broker-adapters.md)) und NATS
  ([ADR-0055](../../adr/0055-messaging-port-ohne-produktvorgabe.md)) sind es im Lastenheft
  ([LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a)). — **Ausgang:** weiter
  offen; Träger: die Start-Bedingungen der Roadmap (`wave-002-ports` für die Workflow-Engine, `wave-006-adapter` für
  Kafka, `wave-007-kompositionen` für Ktor; die Entscheidung zu NATS an `slice-019`, `slice-020` und `slice-022`
  gebunden).
  Wird eine abgelehnt, ändern `SPEC-298` und `SPEC-187`; die Ablehnung zu Ktor trifft allein die Referenzanwendung.
- Eine gemischte Bestückung, ein Prozess mit Prozess-Adapter (Temporal) neben einem Prozess mit dem Worker des Kerns,
  kann dieselbe Instanz zweimal oder nie ausführen (`SPEC-298` Nr. 4, `SPEC-454` Nr. 7). Lease und Compare-and-Set
  (`SPEC-454` Nr. 3 b) und c)) lassen einen doppelten Aufruf wirkungslos, `wake` und der Worker des Kerns decken die
  Instanzen des anderen Prozesses; ob das für jede Mischung trägt, ist nicht belegt. — **Ausgang:** weiter offen;
  Träger: die Zeile `wave-006-adapter` der Roadmap (Trigger: der Start des Slice von `blf-process-temporal`; Ausgang
  dort: eine Zeile `THR-084` im Register, `THR-084` ist reserviert, oder die Feststellung, dass die Mischung trägt).
  Das Register führt keine Zeile mit Ausgang „offen“, deshalb die Zeile der Roadmap.
- Die Vorschau ohne Vermerk, die Seiten der Liste und der fehlende `previewDigest` (ein Formfehler,
  `SCHEMA_VALIDATION_FAILED`; ein Digest einer früheren Vorschau ist `UNDETERMINED_VALUE_CHANGED`) von `SPEC-405`
  waren offen. — **Ausgang:** entfallen; Träger: `SPEC-403` Nr. 2 a), Nr. 3 und Nr. 4, geprüft von `E2E-054`.
- Antwort der Vorschau und Seiten der Liste verraten oder legen ab, was die Person nicht sehen oder behalten darf
  (`THR-083`). Die Stufe `Hoch` folgt aus der Offenlegung wie bei `THR-048` (Existenz und Werte über Listen und
  Fehlercodes). — **Ausgang:** gemindert; Träger: `SEC-102`, `SEC-110` und `E2E-054` (Aufbau: Vermerke an O1 bis O5,
  Leserecht der Person auf O2 und O4; Gegenprobe: dieselbe Person an O1 und an einer unbekannten Kennung, beide
  `ACCESS_DENIED`; `SEC-110` zählt `no-store` über jede Route des Adapters mit einer Gegenprobe). Die geprüfte
  Gegenmaßnahme deckt die Hoch-Zeile nach
  [LH-QA-12](../../../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates). Was ein Client oder
  Zwischenspeicher mit der Antwort tut, ist eine Grenze der Zusage, die das Framework nicht prüft (wie `THR-048`: „ob
  ein Aufrufer das beachtet, prüft das Framework nicht“); sie ist keine Hinnahme und braucht keine Risikoakzeptanz.
- Keine Antwort der Schnittstelle außer der Vorschau trug eine Cache-Regel, auch nicht `GET /v1/objects/{id}` mit
  Attributwerten. — **Ausgang:** entfallen; Träger: `SPEC-129` (jede Antwort des REST-Driving-Adapters trägt
  `Cache-Control: no-store`), geprüft von `SEC-102` und `E2E-054`; das ersetzt das akzeptierte Negativ.
- `Cache-Control: no-store` an jeder Antwort des REST-Driving-Adapters (`SPEC-129`): Das Lastenheft sagt nichts zu
  Zwischenspeichern der Antworten; die Regel ist eine technische Festlegung, die die Zusagen zu Berechtigungsisolation
  und Offenlegung ([LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation)) schützt. — **Ausgang:**
  entschieden (Lesart-Frage `LF-123-2`, Operator, 2026-12-03): Die Regel ist Präzisierung der Zusagen zu
  [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation), keine Erweiterung; sie bleibt Technik,
  kein Lastenheft-Slice. Träger: `SPEC-129`, gehalten von `SEC-110` und `E2E-054`.
- Das Glossar des Lastenhefts nennt als IAM-Anwendungsfall das Bestätigen eines unbestimmten Werts
  ([LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l)) nicht;
  [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) prüft ihn
  deshalb nicht über jede weitere Komposition. — **Ausgang:** entschieden (Lesart-Frage `LF-123-1`, Operator,
  2026-12-03): Das Bestätigen eines unbestimmten Werts zählt nicht zum Glossar „IAM-Anwendungsfall“; die Zuordnung von
  `SPEC-405` zu
  [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) in der
  Rückverfolgbarkeit der Spezifikation entfällt, kein Eingriff ins Lastenheft. Die Parität trägt
  [LH-FA-11](../../../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) über `POL-E2E-044` in
  beiden Läufen.

## 7. Closure-Notiz

**Stand und Belege.** Review des Plans [`2026-12-03-slice-123`](../../../reviews/2026-12-03-slice-123.md), Zweitlesen
[`-zweitlesen`](../../../reviews/2026-12-03-slice-123-zweitlesen.md), Verifikation
[`-verifikation`](../../../reviews/2026-12-03-slice-123-verifikation.md). Geändert sind allein Markdown-Dateien unter
`docs/` und `spec/`; das Lastenheft ist unverändert.
[ADR-0086](../../adr/0086-prozesse-einer-installation-mit-verschiedenen-brokern-hingenommen.md) ist `Accepted` (Freigabe
des Operators, 2026-12-03); damit gilt die Hinnahme von `THR-082`. Beide Lesart-Fragen hat der Operator am 2026-12-03
beantwortet. Gefahren ist `make docs-check-host` (0 Befunde); `make gates` lief am 2026-12-03 im Hauptcheckout auf
`main` grün (Exit 0), gefahren vom Aufrufer; der Slice ändert allein Markdown unter `docs/` und `spec/`.

- **Was hat funktioniert:** Das Zweitlesen einer anderen Maschine fand `THR-083` als Grenze der Zusage und die
  Cache-Regel ohne Lastenheft-Satz; beides ging als benannte Lesart-Frage mit Kennung an den Menschen, statt im Plan
  als Annahme zu stehen. Die Verifikation fing `F-3` (Bedrohung der gemischten Bestückung ohne Ausgang).
- **Was ging anders als geplant:** Der Slice sollte lesen und festlegen; er trug zwei Entscheidungen des Operators und
  eine ADR bis zur Annahme. Die Closure wartete auf die Annahme der ADR und auf zwei Antworten; die Zuordnung von
  `SPEC-405` zu einer Anforderung des Lastenhefts war von Anfang an ohne Kriterium und fiel erst mit der Antwort.
- **Steering-Loop-Eintrag:** Benannte Spec-Lücke, geschlossen: Die Rückverfolgbarkeit führte eine Zuordnung, die ein
  Lesen der Anforderung nicht trug. Geschärfte Prüffrage beim Spec-Review: Bei jeder Zuordnung Abschnitt →
  Anforderung prüft der Reviewer, ob ein Kriterium der Anforderung den Abschnitt nennt oder trägt; trägt keines, ist
  die Zuordnung ein Befund mit Lesart-Frage und Kennung, kein stilles Mitführen. Kein neuer Sensor; Träger bleibt
  `.harness/skills/reviewer.md` §Spec-Review.
- **Beobachtungs-Register (`../observations/`):** keine Beobachtung angefallen;
  `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross`
  bleibt ohne neue Evidence-Datei (der Slice schnitt das Gebiet klein, kein Zähler gesetzt).
- **Folge-Slices:** keiner angelegt. Träger offener Punkte sind die Zeilen `wave-008-release` (Entscheidung des
  Security Owners zu `THR-082`) und `wave-006-adapter` (gemischte Bestückung, `THR-084` reserviert) der Roadmap und
  die Start-Bedingungen der Produktbindungen (Ktor, Temporal, Kafka, NATS).
- **Risiken aus §6:** Abhängigkeit nicht mitgelesen — entfallen, der Report nennt sie unter „Ungeprüft“. „Ohne
  Adapter“ ohne Bedingung — entfallen. „Gilt, sobald die Fixtures bestehen“ — entfallen; Schema, DDL und Ablageort
  eines eigenen Adapters — akzeptiertes Negativ. Verweise auf `SPEC-298` Nr. 3 und Nr. 4 — entfallen.
  `ARCH-NEG-01` — akzeptiertes Negativ, Trigger genannt. Verschiedene Broker (`THR-082`) — weiter offen,
  `wave-008-release`, ADR angenommen. Produktbindungen mit `Proposed`-ADR — weiter offen, Start-Bedingungen der
  Roadmap. Gemischte Bestückung — weiter offen, `wave-006-adapter`. Vorschau, Seiten, Digest — entfallen. `THR-083` —
  gemindert. Cache-Regel an jeder Antwort — entfallen, `LF-123-2` entschieden (Präzisierung). `LF-123-1` entschieden,
  Zuordnung entfällt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` trifft den Gegenstand; der
Slice schneidet das Gebiet klein und setzt keinen Zähler.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
