# Review-Report: ADR-Nachzüge Governance-Paket (0040, 0043, 0044, 0045, 0054, 0059) — 2026-12-02

**Review-Art:** Design — Nachzüge von sechs `Proposed`-ADRs und die Regel zu Zuweisungen gegen die Pflichtpunkte der
Entscheidungsvorlage [`2026-12-02-adr-annahme-wave-002.md`](2026-12-02-adr-annahme-wave-002.md) §3.4, gegen
Spezifikation, Lastenheft, Sicht und die ADRs
[0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
[0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md),
[0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) Nr. 7,
[0021](../plan/adr/0021-workflow-engine.md) Nr. 5 und
[0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md), und gegen die Form nach `v7.0.0` ·
`regelwerk/modul-04-adrs.md`. Nicht geprüft wird gegen die DoD (Verifier).

**Gegenstand:** `0800146` ([ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md)), `3c9fef1`
([ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md)), `09d6cba`
([ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md)), `b01098d`
([ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md)), `f337c21`
([ADR-0054](../plan/adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md)), `56bbcda`
([ADR-0059](../plan/adr/0059-sammelanfrage-als-gebuendelte-einzelanfragen.md)) und `a149ec3` (Reviewer-Skill,
`spec/specification.md`, Sensor-Beschreibung); Stand `a149ec3`. Gelesen zum Maßstab: die Berichte
`2026-12-02-adr-paket-kern.md`, `-persistenz.md`, `-iam.md` (`origin/main`) und `2026-12-02-adr-0073.md`, besonders F-9.
`.a-check.yml`, die Beispiele und die Sensor-Beschreibung sind zwischen `a149ec3` und `origin/main` (Pin v0.25.0)
unverändert; die Aussagen über a-check gelten am heutigen Stand.

**Skill:** `.harness/skills/reviewer.md` @ Version 8 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02

**Vorbehalt:** Der Auftraggeber (w3) hat keine der sechs ADRs und keinen der Nachzüge geschrieben. Er hat `slice-054`
gebaut und mit seinem Architect die Nr. 7 in [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md)
verfasst, auf die [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) und
[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) aufbauen können. Keiner der Diffs berührt Nr. 7 von 0060 oder
Nr. 5 von 0021; die Worker der Zeitsteuerung in 0040 (Nr. 6, `ARC-081`) bleiben unverändert.

**Eingangs-Kontext:**

- die sieben Diffs (`git show <hash>`), die Vorlage §3.4
- - `Schärft:` je ADR, maschinell gegen `spec/specification.md` und `spec/architecture.md` gelesen; `SPEC-076`,
  `SPEC-082`, `SPEC-309`, `SPEC-315`, `SPEC-382`, `SPEC-413`, `SPEC-424`, `SPEC-436`
- [`LH-FA-38`](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung),
  [`LH-FA-50`](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell),
  [`LH-FA-52`](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
  [`LH-QA-06`](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)
- `.a-check.yml`, `tools/repo/architecture/beispiele/`, `harness/sensors/architecture-check.md`,
  `docs/plan/adr/belege/0023/messbericht-slice-001.md`, `CO-008`
- `AGENTS.md` §3; Skill Version 8

---

## Maßstab und Ergebnis je Frage

1. 1. **Präzisiert oder verschiebt?** Keiner der sechs Nachzüge verschiebt eine Entscheidung. 0040 stellt die Zeile der
   Fitness Function auf das, was a-check hält, und führt den Rest als akzeptiertes Negativ; die Wahl von Nr. 1 und Nr. 2
   bleibt. 0043 und 0044 gleichen die Fitness Function an die Spezifikation an und fügen Trigger hinzu; 0044 Nr. 1 gibt
   `SPEC-382` Nr. 1 b) wieder (Ausnahme des Adapters → Scheitern, Fehler der Laufzeit → Abbruch ohne Wirkung und ohne
   Audit). 0045 fügt Zeilen für Folgen hinzu, die schon unter Konsequenzen standen. 0054 schränkt die Abweisung von
   Gewinnen auf die ausgelieferte Policy ein, wie
   [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 5 und
   [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 4 es schon sagen. 0059 Nr. 4 stimmt mit
   [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) n) und `SPEC-436` Nr. 2 (Art
   `ASSIGN`, `roleId` oder `offerId`) überein.
2. **Pflichtpunkte der Vorlage:**

| ADR | Pflichtpunkt der Vorlage | Stand |
|---|---|---|
| 0040 | Fitness Function auf [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md)/a-check, je Regel sagen, was a-check prüft | geschlossen: Kante `ARCH-NEG-18` (Allowlist der Build-Datei, Beispiel 14 in `erwartet.txt`), Importverbote und Allowlist der Governance |
| 0040 | „Nur `open-iam-access` schreibt …“ als Negativ statt als Regel der Tabelle | geschlossen als Form; Wortlaut weicht von `SPEC-076` e) ab (F-2) |
| 0040 | Trigger zu den hingenommenen Folgen des `AllowlistPort` | geschlossen (zwei Zeilen, `ARC-025`, Messgröße „ein Fall“) |
| 0040 | Trigger zur Zeitsteuerung | geschlossen als Form; erste Klausel für Zugriffe schon erfüllt (F-1) |
| 0043 | `POL-CT-01` bis `-19` | geschlossen (`SPEC-382` führt 01 bis 19, geprüft) |
| 0043 | Trigger zu Nr. 4 und zur Liste der Freigeberschlüssel | geschlossen |
| 0044 | `POL-CT-01` bis `-19`, `-19` prüft `proposedProtected` aus Nr. 8 | geschlossen |
| 0044 | Nr. 1 „Ausnahme des Adapters“, Abbruch bei einem Fehler der Laufzeit | geschlossen am Wortlaut; kein Prüffall (L-3) |
| 0044 | Trigger zu Nr. 4 und Nr. 8 | geschlossen |
| 0045 | drei hingenommene Folgen als Zeilen mit Trigger | geschlossen |
| 0045 | Trigger „Serialisierung verfehlt [`LH-QA-06`](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung)“ mit Messgröße | teilweise: Messgröße steht, trifft aber schon zu (F-3) |
| 0054 | Zeile „Offenlegung über den Bestellkatalog“ mit Trigger (`THR-054`, `ARC-110`) | geschlossen |
| 0054 | „bei der ausgelieferten Policy“ in Option A und in der Zeile zu `THR-056` | geschlossen; Nr. 5 und Bezug nicht nachgezogen (L-4) |
| 0059 | Nr. 4 auf „nur Anfragen der Art Zuweisung (keine Entzüge), auf Rollen und Zugriffe“ | geschlossen |

3. **Neue Fehler:** keiner gegen Spezifikation, Lastenheft oder eine Accepted-ADR.
   - Alle `Schärft:`-Kennungen der sechs ADRs lösen auf eine vorhandene Section oder Zeile auf (maschinell geprüft).
     `SPEC-076` fehlt in `Schärft:` von 0040 (L-1).
   - - Die Aussagen über a-check in 0040 stimmen am heutigen Stand: `ARCH-NEG-18` ist Beispiel 14 (`B14`,
     `shape-unlisted`, Build-Datei von `open-iam-access` mit Kante zu `open-iam-governance`) in
     `tools/repo/architecture/beispiele/erwartet.txt` und in der Sensor-Beschreibung; die Allowlist von
     `open-iam-access` in `.a-check.yml` nennt `open-iam-governance` nicht, die von `open-iam-governance` nennt
     `open-iam-access`; `io.temporal` ist auf `blf-process-temporal`, `org.camunda`, `io.camunda` und `org.flowable` auf
     Adapter, die Connector-Bibliotheken auf ihre Connector-Module begrenzt. Der Name `ARCH-NEG-18` steht in
     `.a-check.yml` nicht; die Zeile ist die Allowlist, das Beispiel trägt den Namen.
   - - Kein Widerspruch zu [ADR-0072](../plan/adr/0072-entscheiden-und-wirken-in-einer-transaktion.md): Sie nennt keine
     der sechs ADRs; ihre Sperren folgen der Reihenfolge nach `SPEC-386` Nr. 6, die auch
     [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 5 meint. Die Zeilen von 0045 betreffen andere
     Fälle (Principals einer Person, abgeleitete Rechte, Freigebende).
   - 0043 Nr. 4 behauptet nicht, der Code erfülle es; die Abweichung der Basiskomposition (`CO-008` R-32) berührt der
     Diff nicht (I-3).
4. **Form nach Modul 4:** Trigger je Teilentscheidung bzw. je hingenommener Folge in allen sechs, mit Messgröße „ein
   Fall“; Historie-Zeile mit Verfallsvermerk bei allen sechs; Kopf-Datum gleich der letzten Historie-Zeile; kein
   `slice-`-Kennzeichen im ADR-Text, allein der Dateiname des Berichts in der Historie trägt `wave-002`, wie in den
   früheren Paketen.
5. **Fitness Function:** siehe F-1, F-2, L-3 und I-1 bis I-3.

### Zu den Besonderheiten laut w1

- - **0040, „Review“ als Ausgang:** Die Mindestbedingungen aus
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 b) und F-9 sind erfüllt,
  bis auf den Wortlaut (F-2): Warum (a-check drückt „schreibt“ nicht aus, kein Import trägt es), Trigger „ein Verstoß,
  den das Review übersehen hat (Messgröße: ein Fall)“, Träger (die Zeile im Reviewer-Skill, `SPEC-076` e), Sensor-Grenze
  7), Spezifikation nachgezogen (`SPEC-076` e) sagt „diesen Satz hält das Review, kein Import trägt ihn“,
  Historie-Zeile). Ein Slice für ein Interim ist nicht nötig: Die ADR verspricht keinen Test „bis dahin“. Die Regel
  steht nicht in der Tabelle der Fitness Functions. Die Spezifikation im Diff nennt weder ADR noch Slice (Decken-Regel
  gewahrt). Offen bleibt, dass [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
  selbst `Proposed` ist (I-1).
- **0044 Nr. 1 gegen `SPEC-382` Nr. 1 b):** stimmt. Beide trennen „Ausnahme des Adapters“ (→ `FAILED` mit
  `POLICY_UNAVAILABLE`) von `java.lang.Error` (Abbruch samt Transaktion, ohne Wirkung, ohne Audit-Ereignis, Log mit
  `correlationId`). Der Satz „erreicht den Aufrufer unverändert“ der Spezifikation fehlt in der ADR; das ist keine
  Abweichung.
- - **[ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md) in der Fitness-Zeile:** nur 0043 nennt es
  (Zeile „Architekturtest“); 0044 enthält keinen Verweis auf
  [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md). Bewertung: I-2, kein Befund jetzt.
- - **0045, Trigger zu [`LH-QA-06`](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung):** Er hat
  eine Messgröße, die erste Klausel ist an die Ursache gebunden. Die zweite nicht (F-3).
- - **0054:** Die Hinnahme trägt Trigger und Messgröße und stimmt mit
  [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) m) („Er setzt keine Erlaubnis zum
  Lesen … voraus und nennt nur diese Angaben“, Anzeigeangabe je Zielobjekt), `SPEC-413` Nr. 1 und dem Register
  (`THR-054`, `SEC-64`) überein. Der Satz „bei der ausgelieferten Policy“ steht an den zwei Stellen der Vorlage (L-4 für
  den Rest).
- - **0059 Nr. 4:** stimmt mit [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) n) und
  `SPEC-436` Nr. 2. Der Trigger („mehrere Identitäten oder Entzüge“) deckt die Grenzen der Nummer ab.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die erste Klausel des Triggers zur Zeitsteuerung („ein Recht über sein Ende hinaus wirkt, weil die Zeitsteuerung ausfiel“) ist für Zugriffe auf einzelne Objekte durch die Spezifikation schon erfüllt: Die Beziehung eines Zugriffs besteht bis zum Lauf und wirkt bis dahin in Policy, Regeln und Zielen, „höchstens um den Rückstand der Zeitsteuerung“. Die Spalte „Warum tragbar“ nennt allein die Zuweisung. Bei jedem Ausfall des Workers gilt der Trigger damit als eingetreten, ohne dass etwas versagt hat; das Trigger-Audit meldet ihn oder übergeht ihn als Rauschen. Nur die zweite Klausel (Alarmschwelle der Metrik `iam.access.due.age`) ist eine kippende Annahme. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee (Trigger als beobachtbare Bedingung); `SPEC-424` Nr. 4; `SPEC-315` Nr. 6 | `docs/plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md` · „ein Recht über sein Ende hinaus wirkt, weil die Zeitsteuerung ausfiel“ | nein | Trigger-Bedingung durch eine Festlegung der Spezifikation schon erfüllt |
| F-2 | MEDIUM | Der Träger der Regel nennt einen anderen Gegenstand als die Stelle, auf die er sich beruft: [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md) (Negativ, Tabellen-Hinweis, Historie) und die neue Zeile im Reviewer-Skill sagen „Rollen und Zuweisungen“ und zitieren `SPEC-076` e); `SPEC-076` e) und die Sensor-Grenze 7 sagen „Zuweisungen und Ausnahmen“ (`SPEC-309`). Ein Lauf, der den Skill anwendet, sucht ein Schreiben von Rollen und Zuweisungen, nicht von Ausnahmen; die Spezifikation (Rang 2) gilt, und die Ausnahmen der Funktionstrennung führt [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md) Nr. 1 in `open-iam-access` (`ARC-076`), die Genehmigung in `open-iam-governance`. Schreibt ein Use Case der Governance einen Ausnahmedatensatz am Port vorbei, fiele das nach dem Wortlaut des Skills nicht auf. | `SPEC-076` e); [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 b) (Träger im Skill); Skill, MEDIUM „Regel, die kein Gate hält“ | `.harness/skills/reviewer.md` · „Schreiben von Rollen und Zuweisungen außerhalb von `open-iam-access`“; `spec/specification.md` · „schreibt Zuweisungen und Ausnahmen (SPEC-309); diesen Satz hält das Review“ | nein | Träger der Review-Regel nennt anderen Gegenstand als die zitierte Festlegung |
| F-3 | MEDIUM | Der Trigger zur Serialisierung hat zwei Klauseln; die zweite („eine Beschleunigung mit zwei Workern unter dem 1,6-Fachen“) ist nicht an den Rechtezähler gebunden und durch einen Beleg schon erfüllt: `messbericht-slice-001.md` weist für Basisarbeit, also ohne rechterelevante Werte, „Nicht erreicht“ mit 1,32 bzw. 1,23 aus (Prototyp, nicht die Messung nach `SPEC-203`). Beim ersten Trigger-Audit nach der Annahme gilt der Trigger damit als eingetreten, auch wenn die Ursache die Audit-Kette ist (deren Trigger [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) trägt) und die Folge-Prüfung von Option B nichts mit ihr zu tun hat. Die Hälfte „[`LH-QA-05`](../../spec/lastenheft.md#lh-qa-05--api-performance)“ des Satzes hat keine Messgröße. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee; [`LH-QA-06`](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) | `docs/plan/adr/0045-aenderungen-zu-eigenen-gunsten.md` · „eine Beschleunigung mit zwei Workern unter“; `docs/plan/adr/belege/0023/messbericht-slice-001.md` · „Nicht erreicht** bei Basisarbeit“ | nein | Trigger-Messgröße ohne Bindung an die Ursache, durch Beleg schon erfüllt |
| L-1 | LOW | 0040 trägt nach dem Nachzug eine Aussage über `SPEC-076` e) (und `SPEC-082`), nennt aber keine der beiden in `Schärft:`; die Kante „ADR schärft Spezifikation“ ist die einzige und fehlt. Der ADR-Index führt in der Zeile 0040 die neuen Bezüge [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) und [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) nicht, die im Kopf stehen. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation (Kein ADR-Verweis); `docs/plan/adr/README.md` Kopf („bei jeder Statusänderung mitziehen“) | `docs/plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md` · „**Schärft:** [`ARC-006`]“; `docs/plan/adr/README.md` · „Governance: Rollenkatalog, Zugriffsanfragen, Funktionstrennung und Rezertifizierung“ | nein | Schärft- und Index-Eintrag nach Nachzug nicht ergänzt |
| L-2 | LOW | Die neue Zeile zur Liste der Freigeberschlüssel in 0043 begründet mit [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md) Nr. 7; der Kopf `Bezug:` von 0043 nennt 0040 nicht. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Ziel-Form: ADR | `docs/plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md` · „Die Liste verantwortet der Security Officer des Mandanten“ | nein | Verweis im Text, nicht im Bezug |
| L-3 | LOW | 0044 Nr. 1 und `SPEC-382` Nr. 1 b) sagen, ein `java.lang.Error` breche die Operation ohne Wirkung und ohne Audit-Ereignis ab. Weder ein `POL-CT`, noch ein `POL-E2E`, noch ein `SEC`-Fall prüft den Zweig; die Fitness Function von 0044 führt keinen. Eine Umsetzung, die `Throwable` fängt und als `FAILED` mit Audit meldet, bestünde alle Fälle. Spec-Lücke („fehlender Fall“), zuständig Architect. | `SPEC-382` Nr. 1 b); `v7.0.0` · `regelwerk/modul-04-adrs.md` §Ziel-Form: ADR (Fitness Function je Entscheidung) | `docs/plan/adr/0044-vertrag-des-policy-ports.md` · „ist keine Ausnahme des Adapters: Die Operation bricht samt Transaktion ohne Wirkung und ohne Audit-Ereignis ab“ | nein | Zusage der Entscheidung ohne Prüffall |
| L-4 | LOW | 0054 schränkt die Abweisung von Gewinnen an anderen Objekten in Option A und in der Zeile zu `THR-056` auf die ausgelieferte Policy ein; Nr. 5 (Entscheidung) sagt „entfallende Verbote und neu verlangte Konten oder Zuordnungen werden abgewiesen“ ohne die Einschränkung, und der Kopf `Bezug:` nennt [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) nicht; das Warum („mit eigener Policy entfällt die Rechteprüfung“) steht allein in der Historie-Zeile. Nr. 5 verweist auf [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md), das die Einschränkung in Nr. 4 trägt; deshalb LOW. | [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) Nr. 5; [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md) Nr. 4 | `docs/plan/adr/0054-zugriffsangebote-auf-einzelne-objekte-und-bestellkatalog.md` · „entfallende Verbote und neu verlangte Konten oder“ | nein | Einschränkung an zwei Stellen nachgezogen, an der Entscheidung nicht |
| I-1 | INFO | 0040 beruft sich für das akzeptierte Negativ auf [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3, die `Proposed` ist (Bericht `2026-12-02-adr-0073.md` blockiert die Annahme). Ändert sich Nr. 3 b), ist der Verweis in 0040 nachzuziehen; die Mindestbedingungen (Warum, Trigger, Träger, Spezifikation) erfüllt 0040 auch ohne sie nach Modul 4. Zuständig: Architect, bei der Annahmereihenfolge. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Bedrohung, Grenze, Ausgang | `docs/plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md` · „als akzeptiertes Negativ nach“ (Historie) | nein | Abhängigkeit einer ADR von einer `Proposed` |
| I-2 | INFO | Beantwortet die Frage des Architects: Die Fitness-Zeile von 0043 nennt für den Architekturtest weiter [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md), dessen Prüftechnik [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) teils ablöst; 0044 nennt es nicht. Die Aussage der Zeile stimmt (`blf-policy` hängt allein von `blf-api`, `blf-model`, `blf-rules`, `blf-engine` ab, nur `blf-testing` nennt `blf-policy`; Make-Target stimmt). Reiner Werkzeugverweis ohne behauptete Technik, wie I-2 im IAM-Paket; kein Befund jetzt, beim nächsten Durchgang mitnehmen. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Kernidee | `docs/plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md` · „Architekturtest (“ | nein | Werkzeugverweis auf teilweise abgelösten Teil |
| I-3 | INFO | Zwei Randstellen ohne Aktion. (a) `SPEC-076` e) nennt `ARCH-NEG-18` für beide Sätze (Kante und „kein Modul der Governance importiert …“); das Beispiel 14 trifft allein die Kante, für den Importteil gibt es keines (der Bestand wird nach [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 nicht nachgetragen; die Regel steht in `.a-check.yml`). (b) Der Trigger zu Nr. 4 in 0043 („ein Mandant ohne Modell erreicht ein Recht“) trifft den Code der Basiskomposition heute (feste `GrantPolicy`, `CO-008` R-32); das ist die erklärte Abweichung des Codes, nicht der ADR. | `SPEC-082`; `CO-008` R-32 | `harness/sensors/architecture-check.md` · „`ARCH-NEG-18` | `build.gradle.kts` von `open-iam-access` mit Kante zu `open-iam-governance`“ | nein | Beispiel trägt eine Hälfte der zitierten Regel |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| 0040: Fitness-Zeile 1 gegen `.a-check.yml` (Allowlist `open-iam-access`, Allowlist `open-iam-governance`, Importverbote Workflow und Connector) und Beispiel 14 | geprüft, ohne Befund |
| 0040: Trigger der zwei `AllowlistPort`-Zeilen (`ARC-025`) gegen den Text von Nr. 7 und den Konsequenzen; Zeile Zeitsteuerung gegen `SPEC-315` Nr. 6 und Nr. 8 (Metrik `iam.access.due.age`) | geprüft, bis auf F-1 ohne Befund |
| 0040: Negativ gegen `SEC-33` und die Port-Contract-Fixtures (Schreiben über Objekt-, Relationsports und Regelpaket); „ungeprüft“ benennt den Rest (Driven Port) | geprüft, ohne Befund |
| a149ec3: Spezifikation (Decken-Regel: kein ADR, kein Slice, auch nicht in der Historie), Sensor-Grenze 7, Skill; kein Gate gesenkt (`AGENTS.md` §3.6), `.a-check.yml` unverändert | geprüft, bis auf F-2 ohne Befund |
| 0043: `POL-CT-01` bis `-19` gegen `SPEC-382`; Zeilen zu Nr. 4 und zur Liste der Freigeberschlüssel gegen Nr. 4, die Konsequenzen und [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md) Nr. 7 | geprüft, bis auf L-2 ohne Befund |
| 0044: Nr. 1 gegen `SPEC-382` Nr. 1 b); `POL-CT-19` gegen Nr. 8 und `SPEC-382` Nr. 1 h); Trigger zu Nr. 4 und Nr. 8 gegen die Nummern | geprüft, bis auf L-3 ohne Befund |
| 0045: drei Zeilen gegen Konsequenzen, [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md) Nr. 1 und Nr. 5 (`Accepted`), [ADR-0047](../plan/adr/0047-zielaenderungen-mit-zweiter-person.md) | geprüft, ohne Befund |
| 0054: Zeile `THR-054` gegen [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) m), `SPEC-413` Nr. 1 bis 3, Register und `SEC-64`; `Schärft:` mit `ARC-110` | geprüft, ohne Befund |
| 0059: Nr. 4 gegen [`LH-FA-39`](../../spec/lastenheft.md#lh-fa-39--zugriffsanfragen-und-genehmigung) n), `SPEC-436` Nr. 1 und Nr. 2; Trigger | geprüft, ohne Befund |
| `Schärft:` aller sechs ADRs: jede `ARC-*`- und `SPEC-*`-Kennung löst auf | geprüft, ohne Befund |
| Decken-Regel: kein Spec-Dokument im Diff nennt eine ADR oder einen Slice | geprüft, ohne Befund |
| Hard Rule `AGENTS.md` §3.5: alle sechs `Proposed`, keine Accepted-ADR berührt | geprüft, ohne Befund |
| Zeilen und Verweise: `make docs-check` mit diesem Bericht | grün, Exit 0 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 4 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Trigger-Bedingung durch eine Festlegung der Spezifikation schon erfüllt · Träger der
Review-Regel nennt anderen Gegenstand als die zitierte Festlegung · Trigger-Messgröße ohne Bindung an die Ursache, durch
Beleg schon erfüllt · Schärft- und Index-Eintrag nach Nachzug nicht ergänzt · Verweis im Text, nicht im Bezug · Zusage
der Entscheidung ohne Prüffall · Einschränkung an zwei Stellen nachgezogen, an der Entscheidung nicht · Abhängigkeit
einer ADR von einer `Proposed` · Werkzeugverweis auf teilweise abgelösten Teil · Beispiel trägt eine Hälfte der
zitierten Regel

## Verdikt je ADR

| ADR | Verdikt |
|---|---|
| 0040 | mit Nachzug: der Trigger zur Zeitsteuerung für Zugriffe (F-1) und der Wortlaut „Rollen und Zuweisungen“ in ADR und Skill gegen `SPEC-076` e) (F-2); L-1 und I-1 blockieren nicht |
| 0043 | annehmbar (L-2, I-2, I-3 blockieren nicht) |
| 0044 | annehmbar (L-3 blockiert nicht) |
| 0045 | mit Nachzug: die zweite Klausel des Triggers zur Serialisierung (F-3) |
| 0054 | annehmbar (L-4 blockiert nicht) |
| 0059 | annehmbar |

**HIGH:** keines. **Annahme-blockierend:** F-1, F-2 und F-3, je ein Satz in 0040 bzw. 0045 (und die Zeile im Skill).

**Übergabe:** Die Findings gehen an den Architect (w1). Dieser Report ersetzt keine Verifikation.
