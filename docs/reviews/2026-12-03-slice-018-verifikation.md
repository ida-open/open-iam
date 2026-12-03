# Verifikation slice-018: Bedrohungsmodell der Zustellung im Prozess und der neuen Ports — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6),
den Report des Reviews (`docs/reviews/2026-12-03-slice-018.md`, F-1 bis F-8, I-1 bis I-7) und
[LH-FA-13](../../spec/lastenheft.md#lh-fa-13--nachvollziehbares-threat-modeling),
[LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität).
Gegenstand sind `aad6e285`, `9f40a0dc` (Spec), `6eeea15c` (Doku), `5613f625`
([ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md))
und die Einarbeitung des Reviews
in `752aa36c`, `89d7fbc3`, `ad2ebd33`, `cf596bb0`, `35dd4459` (Spec), `49710ded`
([ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)),
`9b727430` (Sicht) und
`c5aafdd9` (Plan). Es gibt keinen Produktcode im Diff.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Keine Aussage des Reviews ist übernommen: Register, Tabellen
und Zählungen sind mit einem Skript über `spec/specification.md` nachgezählt, die Sätze der Spec-Commits im Diff
gelesen, die Begründungen von
[ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
gegen den Wortlaut des Lastenhefts und der Spezifikation. Es lag kein
Sensor-Beleg des Implementers vor (kein Code); gefahren ist `make docs-check-host`. `make gates` ist nicht gefahren.

**Stand:** `c5aafdd9` (Arbeitsbaum detached, außerhalb des Repos, nach den Läufen sauber); `origin/main` ist inzwischen
weiter, hat aber an den hier geprüften Stellen nichts geändert, was diesen Bericht berührt.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Der Gegenstand trägt: 13 von 13 Bedrohungen haben einen Ausgang mit Ort, das Register ist lückenlos und
zählt stimmig, die Straten-Regeln halten, alle acht Spec-Commits sind stratenrein, das Review ist eingearbeitet (zwei
Befunde nur teilweise, siehe unten). Offen bleiben die Punkte, die vor der Closure nicht erfüllbar sind (Annahme von
[ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) und
[ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md), Closure-Notiz, Register,
Risiken, Paarungen). Ein MEDIUM: Die Security-Impact-Bewertung trägt
`reviewer` und `reviewedAt` nicht, obwohl der Review gelaufen ist.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 6 | 6 |

## 1. Zweitlesen der Spec-Commits

Maßstab: Decken-Regel (keine ADR, kein Slice, keine Welle, kein Commit-Hash in `spec/`), Historie-Zeilen mit zwei
Zellen, Lastenheft unberührt, Spezifikation präzisiert nur. Gesucht per Skript über alle `+`-Zeilen des Diffs
von `spec/`: kein Treffer auf `ADR-<Ziffer>`, `slice-`, `wave-`, „Welle“ oder Hash; alle neuen Historie-Zeilen
haben zwei Zellen (eine davon ändert `9f40a0dc` nachträglich, L-6); `spec/lastenheft.md` ist in keinem der acht Commits
berührt (letzte Änderung `80acba0a`, älter).

- **`aad6e285`** — Ein Satz: Register `THR-064` bis `THR-076`, `SEC-87` bis `SEC-98`, `A-19`, `A-20`, `TB-16` bis
  `TB-18`, `DF-26` bis `DF-29`, Sicht, Zuordnungen in `SPEC-053`, Nachweis-Verweise in vier Abschnitten, Logeinträge der
  Prüfpunkte; stratenrein, jede Verschärfung (`object.read` zusätzlich, Logeintrag je Prüfpunkt) steht als technische
  Festlegung in der Spezifikation, nicht im Lastenheft (I-4).
- **`9f40a0dc`** — Ein Satz: Satz „Ein Eintrag trifft allein eine Instanz desselben Mandanten“ in `SPEC-462` Nr. 6 c),
  Nachweis-Verweis, Schärfung von `SEC-89`/`SEC-95`/`THR-070`/`THR-073` (ersetzt den Verweis auf `SPEC-025` durch
  `SPEC-456` Nr. 7, „kein Driving Adapter“ durch „nicht über das Netz“, gedeckt von `SPEC-454` Nr. 9 und `ARCH-NEG-20`);
  präzisiert nur, Historie-Zeile zweizellig.
- **`752aa36c`** — Ein Satz: Logfeld `scope` mit dem Wert `installation` in der Feldliste von `SPEC-128`,
  Historie-Zeile; schließt eine Lücke zwischen `SPEC-222` Nr. 2 e) und der Feldliste, keine neue Zusage.
- **`89d7fbc3`** — Ein Satz: Scope von `THR-066` von „Beide“ auf „Weitere“, gleich dem Lauf von `SEC-89` (`distributed`,
  `SPEC-053` c); Zeile und Historie stimmig.
- **`ad2ebd33`** — Ein Satz: Spalte „Threat“ von `SEC-02` führt `THR-002, THR-072`; Zuordnung `THR-072` ↔ `SEC-02` nun
  in beide Richtungen (die Zeile `THR-066` ↔ `SEC-86` ist es nicht, L-2).
- **`cf596bb0`** — Ein Satz: `THR-075` nennt unter „Nicht verhindert“ den verworfenen Export mit Adapter (`SPEC-455` Nr.
  4 gelesen: begrenzter Puffer, Verwerfen bei Überlauf), plus gleichlautender Absatz in `betrieb-audit.md`; Maßnahme und
  `SEC-97` bleiben bei „ohne Adapter“ (L-4).
- **`35dd4459`** — Ein Satz: `THR-076` nennt den in den Bestand gelegten Schlüssel als Grenze (gegen `SPEC-222` Nr. 4 b)
  und Nr. 6 gelesen: Prüfung verifiziert allein mit dem Bestand); als Grenze, nicht als Fall (I-5).
- **`9b727430`** — Ein Satz: Sicht nennt `object.read` neben `recalculation.resume`; die Sicht sagt nichts Neues (die
  Spezifikation führt es seit `aad6e285`), kein ADR-, Slice- oder Wellen-Bezug.

Dazu `6eeea15c` (Doku): fünf Dateien unter `docs/user/`, wie §3 sie nennt; nur Ist-Zustand, keine Chronik.

## 2. DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung. Im Plan ist kein Kästchen
gesetzt; es wird nichts nach `done/` bewegt.

- **(1)** — Zusage: Je Punkt der Liste in §1 ein Ausgang: gemindert, hingenommen (ADR mit Begründung und Trigger) oder
  offen; Beleg (selbst geprüft): Inhalt: 13 von 13, siehe Abschnitt 4. Die Hinnahmen sind in
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  geschrieben (zehn, a bis j), der Ausgang zu `THR-066` in
  [ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md). Beide ADRs sind
  `Proposed`; der Plan sagt selbst, „hingenommen“ gelte erst mit der Annahme; bestätigt: **nein, offen bis zur Annahme**
  von
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  und [ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) (wie bei
  `slice-008`/`slice-009`)
- **(2)** — Zusage: Register, Datenflüsse und Negativtests entsprechen dem Ausgang; Beleg (selbst geprüft): `THR-064`
  bis `THR-076` mit 7 Zellen; jede Zeile trägt „Nicht verhindert“ und einen Fall; `SEC-87` bis `SEC-98` mit 5 Zellen, je
  eine `THR`-Kennung der Zeile 064 bis 076 (`SEC-95` zu `THR-073`, `SEC-02` zu `THR-072`); `TB-16` bis `TB-18`, `DF-26`
  bis `DF-29`, `A-19`, `A-20` in mindestens einer Zeile; Stufe der Zeile stimmt mit dem Plan (fünf „Hoch“). Die Fälle
  sind beschrieben, nicht gebaut (Plan sagt es); bestätigt: ja, als Beschreibung; mit L-2 (Rückverweis `SEC-86`)
- **(3)** — Zusage: Security-Impact-Bewertung liegt vor; Beleg (selbst geprüft): Der Plan trägt sie in der Form von
  `SPEC-040`, aber `reviewer` und `reviewedAt` stehen auf „offen: Review nach Handoff“; der Review ist gelaufen, sein
  Report nennt keinen der beiden Werte, der Plan wurde danach nicht nachgezogen (M-1). `SPEC-040`: „Ohne Review kein
  Freigabestatus“; bestätigt: **teils**: Entwurf liegt vor, Form unvollständig
- **(4)** — Zusage: `make gates` grün; Beleg (selbst geprüft): nicht gefahren. Alle Änderungen sind Markdown unter
  `docs/` und `spec/` (`git diff --name-only`: keine andere Endung), der Weg ist der der Doku in `harness/README.md`
  §Sensors. `make docs-check-host` Exit 0, 843 Dateien, 0 Befunde. Kein Durchstich-Beleg verlangt: keine Datei außerhalb
  der Ausnahmen von [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a);
  bestätigt: **teils** (nicht gefahren; Doku-Gate grün)
- **(5)** — Zusage: Review durchgeführt, Report liegt vor, kein Self-Review; Beleg (selbst geprüft):
  `docs/reviews/2026-12-03-slice-018.md` (Skill Version 9, Reviewer w2 laut Auftrag; Stand `89d449f1`, 0 HIGH, 3 MEDIUM,
  5 LOW, 7 INFO); Befunde eingearbeitet, siehe Abschnitt 3; bestätigt: ja
- **(6)** — Zusage: Doku-Update, falls ein öffentlicher Vertrag berührt; Beleg (selbst geprüft): `komposition.md`,
  `betrieb-audit.md`, `betrieb-restore.md`, `regelpakete.md`, `autorisierung-einrichten.md`, gegen die Spezifikation
  gelesen: `object.read` zusätzlich, Logeintrag der Prüfpunkte, Grenzen der Zustellung, „Korrelationskennung ist keine
  Berechtigung“, keine Obergrenze beim Audit je Abweisung; bestätigt: ja
- **(7)** — Zusage: Closure-Notiz mit Steering-Loop-Lerneintrag; Beleg (selbst geprüft): §7 „Offen.“; bestätigt: nein
  (offen bis Closure)
- **(8)** — Zusage: Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ in §7; Beleg (selbst geprüft): nicht
  geschrieben; bestätigt: nein (offen bis Closure)
- **(9)** — Zusage: Jedes Risiko aus §6 trägt einen Ausgang; Beleg (selbst geprüft): alle vier tragen „bei Closure“;
  bestätigt: nein (offen bis Closure)
- **(10)** — Zusage: Die drei Paarungen geprüft; Beleg (selbst geprüft): nicht prüfbar vor der Closure; bestätigt: nicht
  prüfbar

Die DoD hat drei Liefer-Punkte (1 bis 3); die Grenze von drei hält. Keine DoD-Zeile sagt zu, was „Ausdrücklich NICHT“
(§1) ausschließt: Code und eine Änderung der Mechanik von Zustellung, Vormerken und Merkmal des Brokers kommen im Diff
nicht vor.

## 3. Befunde des Reviews: wirklich behoben?

- **F-1** (Stufe und Weg nach [`LH-QA-12`](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates)
  in der ADR)
  — Beleg: ADR „Stufe und Weg“: Stufe inhärent (`SPEC-113`), fünf Zeilen „Hoch“ genannt; „geprüfte Gegenmaßnahme oder
  ausdrückliche, befristete Risikoakzeptanz des Security Owners (höchstens 90 Tage, einmal um höchstens 90 Tage
  verlängerbar, durch Signatur nachgewiesen)“, deckt sich wörtlich mit dem Lastenheft
  ([`LH-QA-12`](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) Anforderung); „bleibt
  `residualRisk` hoch, blockiert das Release-Gate“ steht nicht im Lastenheft, sondern in `SPEC-114` Nr. 4 und
  `SPEC-113`, und so führt die ADR es (I-3); Option A zitiert nun „hoch oder kritisch“ und die 90 Tage; Stand: behoben
- **F-2 (Rest je Hoch-Zeile ohne Ausgang)** — Beleg: je Hoch-Bedrohung genau ein Ausgang mit Ort: `THR-068` (d),
  `THR-071` (g), `THR-073` (h), `THR-075` (i), `THR-076` (j), alle in
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  mit Warum und Trigger; der Plan führt sie in der Spalte „Stelle“ und in §3; Stand: behoben
- **F-3 (`THR-075` beide Ursachen)** — Beleg: „Nicht verhindert“ nennt den verworfenen Export mit Adapter; ADR (i) und
  `betrieb-audit.md` tragen ihn; die Spalte „Maßnahme“ und `SEC-97` decken weiter allein „ohne Adapter“ und sagen es
  (`SEC-97` fährt allein den Fall ohne Adapter); Stand: teils (L-4)
- **F-4 (`SPEC-128` Logfeld `scope`)** — Beleg: Satz mit `scope` = `installation` statt `tenant_id` in der Feldliste,
  Historie-Zeile; Stand: behoben
- **F-5 (`THR-066` Scope)** — Beleg: „Weitere“; `SEC-89` läuft `distributed`, `SPEC-053` c nennt `SEC-89`; Stand:
  behoben
- **F-6 (`SEC-02` / `THR-072`)** — Beleg: Spalte „Threat“ von `SEC-02` führt `THR-002, THR-072`; Plan nennt die
  Mutation; Stand: behoben (Klasse bleibt bei `SEC-86`, L-2)
- **F-7 (Trigger mit Schwelle)** — Beleg: ADR (a) „ein Betreiber meldet …“, (e) „meldet … als Ursache“ oder
  `EVENT_CAUSES_RETENTION` über 30 Tage (`SPEC-418`: 30 Tage, gegen die Tabelle geprüft); alle zehn Trigger sind
  Ereignisse im Betrieb mit Messgröße „ein Fall“; Stand: ADR behoben; die Vorschlagsliste im Plan trägt noch die alten
  Trigger (L-1)
- **F-8 (Plan „Vorschlag 1“)** — Beleg: Spalte „Stelle“ führt je Hinnahme
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  mit Buchstabe; Stand: behoben
- **I-1 (Sicht nennt `object.read`)** — Beleg: `spec/architecture.md`: „zusätzlich zu `object.read`“; Stand: behoben
- **I-2 (`THR-076` untergeschobener Schlüssel)** — Beleg: als Grenze unter „Nicht verhindert“, ohne Fall; Stand: behoben
  als Grenze (I-5)
- **I-3 (`THR-073` ohne Fall für TLS)** — Beleg: unverändert; `SEC-17` gilt je Verbindung, die Zeile sagt es nicht;
  Stand: offen, INFO, nicht verlangt
- **I-4, I-7** — Beleg: §6 nennt, dass `E2E-038` die Verschärfung schon trägt; `Bezug:` führt
  [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung),
  [`LH-RB-12`](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), `ARC-008` steht in „Berührte
  Spec-Stellen“; Stand: behoben

## 4. Ausgang je Bedrohung (Baseline-Regelwerk `modul-04-adrs.md`)

13 von 13, lückenlos: hingenommen allein `THR-064`, `-065`, `-067`, `-068`, `-069`, `-072`
([ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) a
bis f); gemindert
mit Rest-Hinnahme `THR-071` (g), `THR-073` (h), `THR-075` (i), `THR-076` (j); gemindert `THR-070`, `THR-074`; `THR-066`
gemindert, Weg zurück in [ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md).
Gegen die Form geprüft:

- **[ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  (MADR):** Kopf mit `Bezug:` (nur `LH-*` und ADR) und `Schärft:` (`ARC-*`, `SPEC-*`); Kontext verweist
  aufwärts; sieben Alternativen A bis G mit Pro und Contra; Entscheidung je Hinnahme mit Grenze, Warum, Trigger;
  Fitness Function mit der Zeile „was kein Fall prüft“; Trigger je Hinnahme mit Messgröße; Geschichte mit dem Vermerk,
  dass der Verweis auf den Report mit ihm verfällt. Keine Slice-Kennung im Text. Status `Proposed`, nichts
überschrieben.
- **Index:** `docs/plan/adr/README.md` führt
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  mit Status und `Bezug:`.
- **Verweise:** `make docs-check-host` Exit 0, 0 Befunde (Verweise, Zeilenlänge, gepinnte Werte, Review-Zusagen).
- **Wortlaut gegen das Lastenheft gelesen:**
  [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) (dieselbe Hülle, erneute
  Zustellung, Zählung), [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
  („Warten auf ein Ereignis“: vor oder nach dem Beginn; „Inhalt der Ereignisse“),
[`LH-QA-12`](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md) (Absprache zweier
  Personen kommt durch die Vier-Augen-Regeln, Wiederaufnahme nicht genannt): die Begründungen tragen.

## 5. Zählungen (Skript über `spec/specification.md`)

- **`THR-001` bis `THR-078`** — Ergebnis: 78 Zeilen, lückenlos, keine Doppelte (`THR-077`, `THR-078` stammen von
  `slice-020`); `THR-064` bis `THR-076` = 13
- **Zellen** — Ergebnis: jede `THR`-Zeile 7, jede `SEC`-Zeile 5
- **`SEC-87` bis `SEC-98`** — Ergebnis: je genau einmal in der Tabelle der Security-Tests; keine Doppelte unter allen
  `SEC`
- **`A-01` bis `A-20`, `DF-01` bis `DF-29`** — Ergebnis: lückenlos, keine Doppelte
- **`TB-01` bis `TB-18`** — Ergebnis: Lücke `TB-08`, `TB-09` (stehen in `SPEC-115`, wie der Text sagt), keine Doppelte
- **Hoch** — Ergebnis: fünf Zeilen (`068`, `071`, `073`, `075`, `076`), jede mit Maßnahme, Fall, „Nicht verhindert“ und
  ADR-Hinnahme
- **`THR` → `SEC`** — Ergebnis: alle Verweise der Zeilen 064 bis 076 lösen auf; Rückrichtung stimmt bis auf `THR-066` →
  `SEC-86` (L-2)
- **geänderte Spec-Abschnitte je Commit** — Ergebnis: `SPEC-042`, `053`, `057`, `085`, `112`, `113`, `128`, `222`,
  `352`, `383`, `462`, `489`, `491`, `492` = die 14 der Liste „geändert“ im Plan; die Liste „gelesen“ ist unberührt
- **Dateien in §3** — Ergebnis: `spec/specification.md`, `spec/architecture.md`,
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md),
  fünf Dateien unter `docs/user/` = Diff

## Findings

- **M-1** — Stufe: MEDIUM; Stelle: Plan §3 „Security-Impact-Bewertung“, `SPEC-040`; Befund: `reviewer` und `reviewedAt`
  stehen auf „offen: Review nach Handoff“; der Review ist gelaufen (Report liegt vor), aber weder der Report noch der
  Plan tragen die zwei Felder, und `SPEC-040` sagt „Ohne Review kein Freigabestatus“. DoD (3) „liegt vor“ ist damit nur
  als Entwurf erfüllt. Rolle: Planner (Felder aus dem Report nachtragen oder die Zeile als offen bis zur Closure
  führen).
- **L-1** — Stufe: LOW; Stelle: Plan §3 „Vorschläge an den Architect“; Befund: Die Liste gibt die Hinnahmen a bis f noch
  mit den alten Triggern wieder („angemeldet werden soll“, „messbar belastet“), die
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  seit `49710ded` nicht mehr trägt (F-7). Zwei Fassungen desselben Triggers driften; der Plan sollte auf die ADR
  verweisen statt wiederholen.
- **L-2** — Stufe: LOW; Stelle: `spec/specification.md`, Zeile `SEC-86`; Befund: `THR-066` nennt `SEC-86` in der Spalte
  „Fall“; die Spalte „Threat“ von `SEC-86` führt allein `THR-063`. Dieselbe Klasse wie F-6, dort nur für `SEC-02`
  behoben. Rolle: Planner.
- **L-3** — Stufe: LOW; Stelle:
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  `Schärft:`; Befund: Die Grenze (i) nennt `ARC-058`, und `SPEC-455` Nr. 4 trägt die Begründung; beide fehlen im Feld
  `Schärft:`, obwohl der Kontext sagt, die Grenze sei „je Zeile die Komponente aus `Schärft:`“. Auch `ARC-015` (Engine,
  h) steht nicht darin. Eine ADR ändert allein, was sie dort nennt.
- **L-4** — Stufe: LOW; Stelle: `spec/specification.md`, `THR-075`; Befund: F-3 nur teils: Die zweite Ursache
  (verworfener Export mit Adapter) steht unter „Nicht verhindert“, in
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  (i) und in der Anwenderdoku; die Spalte „Maßnahme“ nennt sie nicht, und `SEC-97` fährt sie ausdrücklich nicht. Der
  Ausgang ist akzeptiert mit Trigger, aber ohne Prüfung; das ist ehrlich geführt, nur schwächer als „beide Ursachen in
  Maßnahme und Fall“.
- **L-5** — Stufe: LOW; Stelle:
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  „Folgepflicht“; Befund: Die Anwenderdoku wird für (a) bis (f) und (i) genannt, nicht für (g), (h), (j). Zu (j) steht
  „Bestand und Verwahrung der Schlüssel sind Pflicht des Betreibers“ als tragender Satz; die Pflicht steht nur verteilt
  in `eigenen-adapter-schreiben.md` und `betrieb-audit.md`, nicht als Betreiberpflicht zum Bestand.
- **L-6** — Stufe: LOW; Stelle: `spec/specification.md`, Historie, `9f40a0dc`; Befund: Der Commit hängt an die Zeile
  „Neuberechnungsaufträge: Auflisten und Wiederaufnahme …“ aus `aad6e285` einen Halbsatz an. Eine Historie-Zeile ist ein
  Protokoll und wird nicht rückwirkend geändert; richtig wäre eine eigene Zeile gewesen. Schaden gering (gleicher Slice,
  gleicher Tag), die Zeile bleibt zweizellig.
- **I-1** — Stufe: INFO; Stelle: DoD (4); Befund: `make gates` nicht gefahren; Doku-Gate `make docs-check-host` Exit 0
  (843 Dateien, 0 Befunde); alle geänderten Dateien Markdown, kein Durchstich-Beleg verlangt.
- **I-2** — Stufe: INFO; Stelle: Plan §3, §6; Befund: Ein überzähliges `)` hinter `SPEC-494` in „Gelesen wurden“; in §6
  steht eine Zeile `-  - Die Ausgänge …` (zwei Aufzählungszeichen). Der Wortlaut ist lesbar.
- **I-3** — Stufe: INFO; Stelle: Wortlaut
  [`LH-QA-12`](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates); Befund: Die Zeile „bleibt
  `residualRisk` hoch, blockiert das Release-Gate“ steht nicht im Lastenheft;
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  führt sie richtig als `SPEC-114` Nr. 4 und gibt den Wortlaut des Lastenhefts (Frist, Verlängerung, Signatur) gesondert
  und deckungsgleich wieder.
- **I-4** — Stufe: INFO; Stelle: `SPEC-489` Nr. 1, `SPEC-222` Nr. 2 e); Befund: `object.read` zusätzlich und der
  Logeintrag je Prüfpunkt sind Verschärfungen der Technik, nicht Präzisierungen eines Satzes; das Lastenheft sagt dazu
  nichts Widersprechendes ([`LH-FA-51`](../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen) g),
  [`LH-QA-13`](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) c)),
  und „Ausdrücklich NICHT“ schließt sie nicht aus. Vertretbar im Rahmen der fortschreibbaren Spezifikation.
- **I-5** — Stufe: INFO; Stelle: `THR-076`, `THR-070`, `THR-074`; Befund: `THR-076` nennt den untergeschobenen Schlüssel
  als Grenze, nicht als Fall (`SEC-98` prüft ihn nicht; ADR (j) sagt es). `THR-070` und `THR-074` (Mittel) tragen „Nicht
  verhindert“ ohne eigene Hinnahme;
  [`LH-QA-12`](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) verlangt sie nur für Hoch
  und Kritisch.
- **I-6** — Stufe: INFO; Stelle: Review-Report „Summary“; Befund: Die Zahlen („sechs in
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)“)
  gelten für den Stand `89d449f1`;
  [ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  trägt jetzt zehn. Der Report ist ein Protokoll und wird nicht nachgeführt.

## Negativbefunde

Gesucht und nicht gefunden:

- eine ADR-, Slice-, Wellen- oder Commit-Hash-Referenz in `spec/` (alle `+`-Zeilen der Spec-Commits, auch Historie);
- eine Historie-Zeile mit drei Zellen; eine nachträglich geänderte fand sich genau einmal (L-6);
- eine Änderung am Lastenheft in einem der Commits;
- eine `SPEC-*` oder `ARC-*` in einer Commit-Meldung der Commits des Slice;
- eine Lücke oder Doppelte in `THR`, `SEC`, `A`, `DF`, `TB` (außer der erklärten Lücke `TB-08`, `TB-09`);
- eine Hoch-Zeile ohne ADR-Hinnahme, ohne Fall oder ohne „Nicht verhindert“;
- eine ADR-Zeile mit zwei Ausgängen für dieselbe Bedrohung, einen Ausgang „offen“ ohne Slice in `open/` (keiner
  behauptet);
- ein Überschreiben einer `Accepted`-ADR
  ([ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md)
  und [ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) sind `Proposed`,
  [ADR-0040](../plan/adr/0040-governance-rollen-anfragen-funktionstrennung.md) und
  [ADR-0011](../plan/adr/0011-threat-modeling-und-security-architecture.md) unberührt);
- eine Zusage der DoD, die der Liste „Ausdrücklich NICHT“ widerspricht;
- einen Sensor-Beleg des Implementers, der zu prüfen wäre (kein Code; die Behauptung „`docs-check-host` grün“ ist
  selbst gefahren: Exit 0);
- eine Kollision mit `slice-020` (`SPEC-492` Nr. 8, `THR-077`): `THR-064`, `THR-065` und `DF-26` gelten ohne
  Messaging-Adapter, der erklärte Verbraucher neben dem Broker steht in `THR-077` (`DF-09`); kein Widerspruch.

Nicht geprüft: `make gates`; kein Fall ist gebaut oder rot gesehen (kein Code; das Bewusste Brechen gilt für die
Pflichtfälle erst, wenn der Bau sie erfüllt); ob das Soll-Target `make security-negative-test` aus `SPEC-136` existiert
(es existiert nicht, wie bei
[ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md) und `I-6` des Reviews).

## Summary

0 HIGH, 1 MEDIUM, 6 LOW, 6 INFO. Bestätigt: DoD (2), (5), (6). Nicht bestätigt: (1) bis zur Annahme von
[ADR-0081](../plan/adr/0081-hingenommene-bedrohungen-der-zustellung-im-prozess-der-korrelation-und-der-vorgaenge.md) und
[ADR-0079](../plan/adr/0079-rueckkehr-zur-zustellung-im-prozess-als-angabe-des-betreibers.md); (3) teils wegen
`reviewer`/`reviewedAt`; (4) nicht gefahren; (7) bis (9) offen bis zur Closure; (10) nicht
prüfbar. Die Closure des Slice hängt an der Annahme beider ADRs und an der Entscheidung des Security Owners je
Hoch-Zeile
(`residualRisk` oder befristete Risikoakzeptanz).
