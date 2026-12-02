# Verifikation slice-037: SAP SuccessFactors als führende Quelle und Zielsystem — 2026-12-02 (nachträglich)

**Vorbehalt:** Auftraggeber w3 hat slice-037 nicht gebaut und nicht reviewt. Diese Angabe stammt vom Auftraggeber. Der
Git-Verlauf belegt sie nicht und widerlegt sie nicht: Alle Commits des Slice (`d691e10` bis `47387fa`) tragen denselben
Autor, keine Rechnerangabe; der Plan nennt als Verantwortliche „Claude Code (Zweig `main`)“, die beiden Reports nennen
keinen Rechner. Belegt ist allein, dass w3 als Planner die Closure von `wave-010-durchstich` schrieb (Kopf der
Ergebnisnotiz), die `slice-037` danach archivierte.

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und die
Spezifikation, nicht gegen den Diff; das haben Review und Nachschau getan. Ein eigener Verifikationslauf fand bei der
Closure nicht statt (§7 des Plans); dieser Bericht holt ihn nach.

**Gegenstand:** die Commits mit `slice-037` vom 2026-12-01: Anlage `d691e10`, Bau `e16de13` (07:28), Review-Bericht
`ff870f6` (07:36), HIGH-Behebung `edf460c` (07:41), Nachschau samt Korrektur und Closure-Notiz `29b8246` (07:46),
Move nach `done/` `6a70a53` und `3138e0a`, Roadmap `47387fa`. Der Plan und beide Reports liegen seit der Archivierung
von `wave-010-durchstich` in `docs/plan/planning/done/wave-010-durchstich/archive.zip`; der Plan im Archiv ist der Stand
bei der Closure und byte-gleich mit dem gelesenen Plan, ebenso beide Reports. Geprüft auf `origin/main` `7b184e2`
im Arbeitsbaum `open-iam-verif-037`, der Closure-Stand `29b8246` zusätzlich in einer Wegwerfkopie.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w3.

**Eingang:**

- Plan `slice-037` (§1 bis §8) aus dem Archiv; Stub unter
  [slice-037](../plan/planning/done/wave-010-durchstich/slice-037-successfactors-quelle-und-ziel.md)
- Review `2026-12-01-slice-037.md` (4 HIGH, 9 MEDIUM, 6 LOW, Verdikt „nicht abnahmefähig“) und Nachschau
  `2026-12-01-slice-037-nachschau.md` (H1, H2, H4 behoben, N1 HIGH neu, „Mit offenem N1 nicht abnahmefähig“), beide aus
  dem Archiv
- [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
  [LH-QA-41](../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e),
  [LH-RB-17](../../spec/lastenheft.md#lh-rb-17--sap-successfactors-schnittstelle),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen)
- `SPEC-505` bis `SPEC-509`, `SPEC-057`, `SPEC-125`, `SPEC-137`, `SPEC-155`, `SPEC-225`, `SPEC-356`, `SPEC-450`,
  `SPEC-452`, `SPEC-453`; `ARC-113`, `ARC-114`
- [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md),
  [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md); `docs/plan/adr/belege/0066/`
- `docs/user/` (Quelle anbinden, Zurückschreiben, Rechte), `docs/plan/planning/in-progress/roadmap.md`
- Beobachtungs-Register `BEO-ALL/korrektur-erzeugt-neue-luecke`, `BEO-ALL/empfehlung-auf-ungepruefter-annahme`
- `AGENTS.md` §3, `harness/README.md` §Safety and scope boundaries

## Urteil

**Die drei Liefer-Punkte sind in der Sache geliefert; die Kästchen der DoD stehen überwiegend zu Recht.** Das
Lastenheft führt [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
[LH-QA-41](../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e) und
[LH-RB-17](../../spec/lastenheft.md#lh-rb-17--sap-successfactors-schnittstelle) mit Akzeptanzkriterien (Happy,
Boundary, Negative,
Out-of-Scope); Spezifikation, Sicht, ADR und Anwenderdoku tragen jede Zusage, und die Prüffälle `SF-E2E-001` bis
`SF-E2E-015` decken jedes Akzeptanzkriterium. `make docs-check` und `make doc-trace` sind auf dem Closure-Stand und
heute grün. Es gibt keinen Code und keine Datei, die die Durchstich-Targets verlangte.

**Der Slice ist trotzdem nicht so geschlossen, wie die DoD es sagt.** Das gesetzte Kästchen „Review durchgeführt“ gilt
für den Stand vor der Schlusskorrektur, nicht für den geschlossenen: Die Nachschau verneinte die Abnahmefähigkeit
wegen N1 (HIGH), und die Neufassung der Austrittsregel samt zwei weiteren Änderungen entstand im Closure-Commit selbst,
ungeprüft (V-1). Die übrigen Befunde des Reviews, die der Slice nicht behob, haben keinen Träger: Die Closure-Notiz
verweist auf „den Slice, der den Adapter baut“, den es nicht gibt (V-2). Der im Plan benannte Rückführungs-Trigger
(„eine Ausnahme im Lastenheft ist nicht entschieden“) ist eingetreten, ohne dass etwas ihn aufnahm (V-3), und der
Ausgang
des einen Risikos in §6 landet in einem Register, das den Slice nicht zählt (V-4).

## DoD je Punkt

- **Lastenheft sagt Quelle und Ziel mit Akzeptanzkriterien zu; „genau ein Quell-Adapter“ angepasst** · Urteil:
  bestätigt (Rest V-1, V-3) · Beleg:
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle): 10 Kriterien,
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel): 12, je mit Out-of-Scope;
  [LH-RB-17](../../spec/lastenheft.md#lh-rb-17--sap-successfactors-schnittstelle) mit Nachweis,
  [LH-QA-41](../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e) mit Messmethode;
  Version 0.92.0 in der Historie (heute 0.93.0). §1 und §5 des Lastenhefts nennen „CSV-Datei und SAP SuccessFactors“,
  der Satz „Zurück schreibt das System in eine Quelle allein als Provisionierungsziel“ ersetzt den früheren
  Ausschluss; kein verbliebener Satz „allein CSV“ in `spec/`, `docs/user/`, ADRs. Keine ADR-, Slice- oder
  Wellen-Nennung im Lastenheft (Decken-Regel)
- **Spezifikation, Sicht und ADR legen Anmeldung, Lesen, Zurückschreiben, Grenzen, gesperrte Felder, Prüffälle und
  Testumgebung fest; jede Aussage hat einen Beleg oder ist offen genannt** · Urteil: teilweise (V-2, V-5, V-6) ·
  Beleg: Anmeldung `SPEC-505` Nr. 2; Lesen `SPEC-506`; Zurückschreiben `SPEC-507`; Grenzen `SPEC-505` Nr. 5 bis 7;
  gesperrte Felder `SPEC-507` Nr. 2 und `SPEC-452`; Prüffälle `SPEC-508` (15 Fälle); Testumgebung ebenda (Emulation,
  Bericht `EMULATION`); Sicht `ARC-113`, `ARC-114` mit Vertrauensgrenze;
  [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) mit sieben Entscheidungen, sechs Alternativen,
  Trigger. Alle 31 im Plan genannten `SPEC` sind im Slice geändert (Abschnittsvergleich `e16de13^`..`29b8246`),
  `SPEC-505` bis `SPEC-509` neu. „Offen genannt“: `SPEC-505` Nr. 8 führt 16 nicht dokumentierte Annahmen. Mängel:
  sechs MEDIUM und fünf LOW des Reviews stehen unverändert im Text; zwei Aussagen gegen den eigenen Beleg; der Beleg
  ist aus dem Repo nicht erneuerbar
- **Anwenderdoku zu Quelle und Ziel in `docs/user/`** · Urteil: bestätigt (Rest V-2: L1) · Beleg:
  `ziele-und-quellen.md` („SAP SuccessFactors als führende Quelle anbinden“, „Angaben nach SAP SuccessFactors
  zurückschreiben“, Nachschlage-Tabellen), `betrieb-rechte-im-ziel.md` (Abschnitte „OAuth-Client an die technische
  Identität binden“, „Rechte im Quellsystem begrenzen“, „SAP SuccessFactors (`successfactors`)“ — die zwei
  Pflichtabschnitte, die `SPEC-067` e) vom Gate verlangt), `komposition.md`, `eigenen-adapter-schreiben.md`,
  `README.md`. Die Tabelle „Wird ein fehlendes Feld geleert?“ führt das Ziel nicht
- **`make gates` grün** · Urteil: bestätigt (Rest V-7) · Beleg: Im Slice kein Beleg (kein Lauf, kein Hash).
  Nachträglich: `make docs-check` 0 Befunde und `make doc-trace` 110 Anforderungen, 0 Waisen auf `29b8246` und auf
  `7b184e2`. Der Slice ändert allein `docs/` und `spec/` (Dateiliste der drei Commits), `make gates` kann dort nur das
  Doku-Gate und die Spur berühren. Den Volllauf habe ich nicht gefahren; die Ergebnisnotiz der Welle nennt `make
  gates` Exit 0 auf `8e4911d`, einem Stand nach `29b8246`
- **Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review** · Urteil: teilweise (V-1) · Beleg: Review
  (Stand `e16de13`) und Nachschau (Stand `edf460c`) laufen in eigenem Kontext, getrennt von der ausführenden Session;
  beide Reports liegen im Archiv (der Slice-Report wurde laut Kopf von der Session abgelegt, nicht vom Reviewer). Der
  geschlossene Stand `29b8246` ist kein geprüfter Stand: Nachschau-Verdikt „Mit offenem N1 nicht abnahmefähig“,
  Korrektur von N1 bis N3 ungeprüft
- **Closure-Notiz mit Steering-Loop-Lerneintrag** · Urteil: bestätigt · Beleg: §7 vollständig: was funktionierte, was
  anders ging (N1), Offenes, Reviews, Steering-Loop-Eintrag „Benannte Spec-Lücke: Verhalten von SuccessFactors, das
  nur ein Test-Mandant belegt“ — in `SPEC-505` Nr. 8 und `SPEC-508` verkörpert (die Spec-Lücke ist der eine Fall ohne
  `liegt in`). Die Notiz sagt selbst, dass die Korrektur nicht reviewt ist und dass es keinen Verifikationslauf gab
- **Beobachtungs-Register fortgeschrieben** · Urteil: bestätigt (Rest V-4) · Beleg:
  `BEO-ALL/korrektur-erzeugt-neue-luecke/evidence/slice-037.md` vorhanden (Fund N1); kein Zähler gesetzt (`state.md`
  unverändert, `29b8246` fasst allein die Evidence-Datei an). Nicht eingetragen: die Empfehlung ohne Beleg (V-4)
- **Jedes Risiko aus §6 trägt einen Ausgang** · Urteil: teilweise (V-4) · Beleg: Das eine Risiko hat die Form „weiter
  offen“ mit Verweis auf `BEO-ALL/empfehlung-auf-ungepruefter-annahme`. Der Ausgang trägt nicht: die Beobachtung führt
  allein `evidence/slice-031.md`, keine Datei zu `slice-037`; „der Adapter-Slice der Welle“ existiert nicht als Datei
- **(unbestätigt gelassen) Die drei Paarungen sind getragen** · Urteil: in der Sache bestätigt; Kästchen bleibt beim
  Planner · Beleg: Anker: die Notiz trägt kein `liegt in`, die Spec-Lücke ist in `SPEC-505` Nr. 8 verkörpert.
  Folge-Slices: keine genannt. Register: beide genannten Beobachtungen existieren als Verzeichnis und tragen je
  mindestens eine Evidence-Datei. Die Ergebnisnotiz der nächsten Welle-Closure erwähnt die Paarungen für `slice-037`
  nicht; das Kästchen wurde nie gesetzt und ist es auch hier nicht

## Plan §3 gegen den Stand

- **`spec/lastenheft.md` (0.92.0), `spec/specification.md`, `spec/architecture.md`** · Befund: vorhanden und
  inhaltlich wie genannt; Lastenheft heute 0.93.0 durch einen anderen Slice, die SuccessFactors-Stellen sind seit
  `29b8246` unverändert; Sicht trägt `ARC-113`, `ARC-114`, keine Anforderung, keine ADR-Nennung
- **`docs/plan/adr/0066-…md`, `docs/plan/adr/belege/0066/`** · Befund: vorhanden; Status `Proposed`; die Belege sind
  Auszüge (`auszug.out`, 96 Stellen, keine „nicht gefunden“), PDF und Textfassung liegen nicht im Repo (V-5)
- **[ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md), `docs/plan/adr/README.md`** · Befund:
  beide nachgezogen (zweiter Quell-Adapter, Zeile für
  [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md))
- **`docs/plan/planning/in-progress/roadmap.md`** · Befund: Zeile `wave-006-adapter` nennt
  `open-iam-source-successfactors`, zwölf Connectoren und
  [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) als Startbedingung
- **`docs/user/`** · Befund: vorhanden (siehe DoD)
- **„Kein Code, keine Testdatei“** · Befund: stimmt: keine Datei außerhalb `docs/` und `spec/`; die einzigen
  Nicht-Markdown-Dateien (`auszug.py`, `run.sh`, `auszug.out`) liegen unter `docs/`, ein Durchstich-Beleg wird nicht
  verlangt

Nicht in §3 und nicht in „Berührte Spec-Stellen“ genannt, aber geändert: im Lastenheft
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
[LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
[LH-QA-32](../../spec/lastenheft.md#lh-qa-32--reproduzierbare-lebenszyklus-e2e), §1, §5 und Glossar (nur
[LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
[LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) stehen im Kopf;
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) nennt §1 des Plans als Abschwächungen). Das ist eine
Lücke im Kopf, kein Fehler im Stand.

## Entscheidungs-Konformität: [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) gegen Spezifikation

- **Nr. 1 zwei Artefakte hinter `IdentitySource` und `ProvisioningTarget`** · Spezifikation: `ARC-113`, `ARC-114`,
  `SPEC-506`, `SPEC-507` · Urteil: konform
- **Nr. 2 OAuth 2.0 mit SAML-Assertion, Bindung des Clients als Pflicht** · Spezifikation: `SPEC-505` Nr. 2 a), c),
  b); [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) e),
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) h) · Urteil: konform; die
  Unterpunkte stehen in der Folge a), c), b) (N4)
- **Nr. 3 Feldadressen aus der Abbildung, Prüfung gegen Metadaten beim Lauf** · Spezifikation: `SPEC-505` Nr. 3 und 4,
  `SPEC-507` Nr. 6 · Urteil: konform
- **Nr. 4 allein ändern, `MERGE` auf `User`, `upsert` ohne `purgeType`** · Spezifikation: `SPEC-507` Nr. 2 und 7 ·
  Urteil: konform
- **Nr. 5 Ausnahmen hängen am vorbehaltenen `targetType`** · Spezifikation: `SPEC-225` Nr. 8, `SPEC-453` Nr. 2,
  `SPEC-125` i) (4) · Urteil: konform; kein `changeOnly` mehr in `spec/`, `docs/user/`, ADRs
- **Nr. 6 produktneutrale Kreislaufsperre** · Spezifikation: `SPEC-509` · Urteil: konform
- **Nr. 7 Emulation bis zum Test-Mandanten** · Spezifikation: `SPEC-508` · Urteil: konform
- **Fitness Function `SF-E2E-001` bis `-015`, Targets `successfactors-e2e-*`** · Spezifikation: `SPEC-508`, `SPEC-155`
  · Urteil: Text konform; die Targets gibt es nicht und sind als geplant gekennzeichnet
- **Kopf `Schärft:`** · Spezifikation: nennt `SPEC-505` bis `-509`, `-358`, `-225`, `-452`, `ARC-113`, `ARC-114` ·
  Urteil: unvollständig: `SPEC-125`, `-137`, `-356`, `-357`, `-450`, `-453` ändert der Slice für diese Entscheidung,
  ohne dass die ADR sie schärft (L2 des Reviews, offen, in V-2)

Die Prüffälle decken die Akzeptanzkriterien: je Kriterium von
[LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) (10) und
[LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) (12) steht ein Fall in
`SF-E2E-001` bis `-015` (Seiten und Ratengrenze `-003`, Teilbestand `-004`, nur lesend `-005`, Austritt und beendete
Verhältnisse `-001`/`-002`, Lebenszyklus und leeres Attribut `-011`, Kreislauf `-012`, eigener Connector `-014`,
inaktiver Benutzer und ohne Employee Central `-015`); die Betreiberanleitung deckt `SEC-84`/`SEC-85` mit
`make operator-guide-check` (`SPEC-067` e), ein Target, das es noch nicht gibt). Die Pflichtinhalte von
[LH-QA-41](../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e)
„Drift, Fremdbestand, Rechtegrenze, Quarantäne und manuelle Entscheidung“ stehen nicht als eigene Fälle in `SPEC-508`,
sondern über den Satz „die familienübergreifenden Fälle (`SPEC-155` Nr. 6) gelten, soweit sie weder Anlage noch Entzug …
voraussetzen“ (M5, in V-2).

## Sensoren

- **`make docs-check` auf `7b184e2`** · Ergebnis: 0 Befunde, 509 Dateien
- **`make doc-trace` auf `7b184e2`** · Ergebnis: 110 Anforderungen, 0 Waisen;
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle),
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
  [LH-QA-41](../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e) mit ADR, ohne
  Slice in der Spalte „Slices“ (archivierter Slice, und kein Adapter-Slice)
- **`make docs-check` und `make doc-trace` auf `29b8246` (`git archive`, Wegwerfkopie)** · Ergebnis: 0 Befunde, 110
  Anforderungen, 0 Waisen
- **Abschnittsvergleich der Spezifikation `e16de13^`..`29b8246` gegen die genannten `SPEC`** · Ergebnis: alle 31
  genannten geändert, `SPEC-505` bis `-509` neu; zusätzlich nur `SPEC-156` und `SPEC-283`, beides Verschiebung bzw.
  Historie-Zeile
- **Stand der Review-Befunde auf `7b184e2` (Textstellen der Reports gegen den Text)** · Ergebnis: H1 bis H4 und N1 bis
  N3 im Text behoben; M2 bis M7, L1, L2, L4 bis L6 und N4 unverändert vorhanden; L3 hinfällig (`changeOnly` entfällt)
- **Quelle der Belege: PDF von `help.sap.com` abgerufen** · Ergebnis: SHA-256
  `3e793e9e13f1be363f376c6cd697f1c3be00b9c2e9eac6ea417d099b4a9d2ff4`, gleich der Angabe in `belege/0066/README.md`.
  Die Seitenauszüge selbst habe ich nicht neu erzeugt (kein Werkzeug für PDF-Text; Textfassung nicht im Repo)
- **`make gates`** · Ergebnis: nicht gefahren (kein Anlass jenseits der zwei Probe-Targets; reiner Doku- und Spec-Slice)
- **Durchstich-Targets** · Ergebnis: nicht verlangt (Dateiliste)
- **Bewusstes Brechen (Modul 11)** · Ergebnis: nicht anwendbar: Die DoD beruft sich auf keinen Test; `SF-E2E-*` sind
  Spezifikationstext, kein lauffähiger Test

## Befunde

Schema nach `.harness/skills/reviewer.md` §Output-Schema. Ein Befund der Verifikation ist eine DoD-Differenz oder eine
Behauptung ohne Bestätigung, kein Stil- oder Review-Finding.

**V-1 · HIGH** — Der geschlossene Stand ist nicht reviewt; ein HIGH der Nachschau wurde im Closure-Commit selbst
„behoben“
- quelle: DoD §2 „Review durchgeführt“; Nachschau-Verdikt; `.harness/skills/reviewer.md` §Spec-Review Nr. 4 (ein
  offenes HIGH führt einen Slice in `open/`); `BEO-ALL/korrektur-erzeugt-neue-luecke`
- pfad: Plan §7 · „die Korrektur dazu ist nicht reviewt“; spec/lastenheft.md · „Beendet ist ein
  Beschäftigungsverhältnis, dessen in Employee Central geführtes Enddatum“; spec/specification.md · „**Zusammengefasste
  Spalten:**“
- befund: Die Nachschau (Stand `edf460c`) fand N1 (HIGH, Austritt bleibt nach früherem Beschäftigungsverhältnis still
  aus; ein Entzugspfad) und schloss mit „Mit offenem N1 nicht abnahmefähig“. Der Commit `29b8246` (07:46) trägt im
  selben
  Atemzug den Nachschau-Bericht, die Neufassung der Austrittsregel in
  [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) samt neuem Kriterium, die
  Änderung
  von [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) und f) (N2, N3),
  die Fassung von `SPEC-506` Nr. 5 und `SF-E2E-002` sowie die Closure-Notiz; der Move
  nach `done/` folgt in derselben Minute. Kein Lauf prüfte diesen Stand, kein Slice in `open/` trägt die Nachschau der
  Korrektur. Dieselbe Folge (Korrektur erzeugt neue Lücke) ist in diesem Slice schon einmal eingetreten (H3 → N1) und
  steht als Evidence im Register.
- gegenlesen: Ich habe die neue Regel auf Konsistenz gelesen
  ([LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c), Kriterium „Austritt nach
  beendeten
  Verhältnissen“, `SPEC-506` Nr. 5 a) bis e), `SF-E2E-002`) und keinen Widerspruch gefunden. Das ist kein Review: Die
  Kombination aus mehreren Verhältnissen, Zeitzone des Laufs und Auswahlregel nach `SPEC-506` Nr. 4 bleibt ungeprüft.
- verifizierbar: nein · klasse: Review deckt nicht den Stand, der geschlossen wird

**V-2 · MEDIUM** — Befunde des Reviews ohne Ausgang und ohne Träger
- quelle: DoD §2 (Review, Befunde); Plan §7 „Folge-Slices: keine“;
  `.harness/baseline/v7.0.0/regelwerk/modul-05-planning-harness.md`
  §Offene Risiken werden bei Closure aufgelöst (sinngemäß für übergebene Befunde)
- pfad: Plan §7 · „sie liest der Slice, der den Adapter baut“
- befund: §7 überlässt M2 bis M7 (6 MEDIUM), L1, L2, L4 bis L6 (5 LOW) und N4 „dem Slice, der den Adapter baut“. Diesen
  Slice gibt es nicht: In `open/`, `next/` und `in-progress/` nennt keine Datei SuccessFactors; die Roadmap führt allein
  die Zeile `wave-006-adapter`; kein `BEO` und keine Ergebnisnotiz trägt die Befunde. Die Stellen stehen auf `7b184e2`
  unverändert (u. a. `SPEC-508` ohne Fall für OData-Literale, DTD und „höchstens ein Schreiben je Person“, M6;
  `SPEC-507` Nr. 5 „Ein Entzug allein sendet nichts“ gegen `SPEC-137` Nr. 11, M3; `SPEC-225` Nr. 8 `VERIFIED` ohne
  Lesen, M7; Tabellen zu Konto und Subjekt und zum Leeren ohne Zeile für das Ziel, L1). Sie gehen so mit der DoD-Zeile
  „Spezifikation … legen … Prüffälle … fest“ als bestätigt durch, obwohl der Reviewer sie als offen führte.
- verifizierbar: nein · klasse: Übergebener Befund ohne Träger (Muster `BEO-ALL/uebergebener-befund-ohne-traeger`)

**V-3 · MEDIUM** — Der im Plan benannte Rückführungs-Trigger ist eingetreten und blieb ohne Folge
- quelle: Plan §4 „`in-progress` → `open` (blockiert): … eine Ausnahme im Lastenheft ist nicht entschieden“; Plan §1;
  `harness/README.md` §Safety and scope boundaries (Änderung am Lastenheft ist eine eigene, reviewte Änderung)
- pfad: Plan §1 · „Festlegungen der ausführenden Session im Lauf, widerrufbar; der Nutzer kann widersprechen“
- befund: Die Abschwächungen von [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) und
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) (Konten hindern das Löschen nicht, Gründe und
  Löschfrist wirken nicht, kein erfasster Entzug) sind laut §1 keine Entscheidung des Nutzers, sondern der Session; der
  Nutzer hat nur Lesen und Zurückschreiben entschieden. Das ist genau der Zustand, den §4 als Rückführungs-Trigger vorab
  benannte. Die Nachschau nahm M8 als „kein Widerspruch“, weil §1 sie „widerrufbar“ nennt; eine Entscheidung wurde
  weder festgehalten noch eingeholt, und der Slice ging nach `done/`. Gemildert wird das durch den Status: Das
  Lastenheft ist `Draft`, [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) ist `Proposed`, und die
  Roadmap macht seine Annahme zur Startbedingung von
  `wave-006-adapter`; die Annahme ist damit die Stelle, die entscheidet, und hat sie bisher nicht getroffen. Dasselbe
  gilt für die Voraussetzung „Mandant mit Employee Central“ (M1, N3: ohne Beleg, „Empfehlung der Session“).
- verifizierbar: nein · klasse: Eingetretener Trigger ohne Folge

**V-4 · MEDIUM** — Der Ausgang des Risikos trägt nicht, die Empfehlung ohne Beleg ist nicht gezählt
- quelle: Plan §6; `modul-05-planning-harness.md` §Offene Risiken (weiter offen → wandert ins Register, Schwelle zählt
  die Evidence-Dateien); `BEO-ALL/empfehlung-auf-ungepruefter-annahme`
- pfad: Plan §6 · „→ `BEO-ALL/empfehlung-auf-ungepruefter-annahme`“
- befund: Das Risiko verweist auf eine Beobachtung, die allein `evidence/slice-031.md` führt. Es wanderte nicht hinein;
  der Zähler (Zahl der Evidence-Dateien) zählt `slice-037` nicht. Der Fall, den die Beobachtung beschreibt, trat in
  diesem Slice auf (die Voraussetzung Employee Central ist laut M1 „Belegt: nein“, laut N3 „Verhalten ohne Beleg
  unbedingt
  zugesagt“), und eine Evidence-Datei dafür fehlt. Die Paarung (Register) ist trotzdem erfüllt, weil die Beobachtung
  existiert und einen Beleg trägt; sie prüft die Deckung nicht.
- verifizierbar: ja (Datei fehlt) · klasse: Ausgang ohne Eintrag im Zähler

**V-5 · LOW** — Der Beleg ist aus dem Repo nicht erneuerbar
- quelle: DoD §2 „abgelegter Beleg“; `docs/plan/adr/belege/0066/README.md`
- pfad: docs/plan/adr/belege/0066/README.md · „Der Abruf und der Aufruf, der aus dem PDF die Textfassung erzeugte: nicht
  abgelegt“
- befund: `auszug.py` erzeugt `auszug.out` allein aus einer Textfassung, die weder im Repo liegt noch reproduzierbar
  erzeugt wird. Das PDF ist abrufbar und trägt den genannten SHA-256 (von mir geprüft); die Seitenfolge der Textfassung
  (Seite = Index + 1) hängt vom nicht abgelegten Konverter ab. Wer den Beleg erneuern will, kann das nicht ohne die
  Rechnerumgebung des Slice. Ich konnte die 96 Auszüge deshalb nicht selbst nachziehen.
- verifizierbar: nein · klasse: Beleg ohne Erzeugungsweg

**V-6 · LOW** — Zwei Zahlen der Spezifikation gehen über den abgelegten Beleg hinaus
- quelle: DoD §2 „jede Aussage … hat einen abgelegten Beleg“; INFO des Reviews
- pfad: spec/specification.md · „mit `customPageSize` 1000 bei der Quelle“ (`SPEC-505` Nr. 5); · „Liefert eine Abfrage
  300 000 Sätze oder mehr, gilt sie als unvollständig“ (`SPEC-505` Nr. 7)
- befund: `auszug.out` (S. 144): „The custom page size must be smaller than 1000. Page size larger than 1000 is
  ignored.“; die Spezifikation setzt 1000. Der Auszug zu 300 000 (S. 141) lautet „Maximum number of records expanded in
  a single query“, die Spezifikation behandelt es als Grenze für jede Abfrage. Der Review nannte den ersten Punkt als
  INFO; er steht unverändert.
- verifizierbar: nein · klasse: Wert der Spezifikation gegen den eigenen Beleg

**V-7 · LOW** — „`make gates` grün“ ohne Beleg im Slice
- quelle: DoD §2; Modul 9 Schritt 8 (keine Erfolgsmeldung ohne Gate-Ausführung)
- pfad: Plan §5 · „`make gates` ist grün“
- befund: Weder Plan noch Closure-Notiz nennen einen Lauf, einen Stand oder ein Ergebnis. Die Nachschau meldet allein
  `make docs-check-host` und `make doc-trace` für `edf460c`; die Änderungen von `29b8246` (Lastenheft, Spezifikation,
  Anwenderdoku) nennt kein Bericht als gelaufen. Nachträglich bestätigt (siehe Sensoren) für die zwei
  Targets, die die Dateien berühren.
- verifizierbar: ja · klasse: Gate-Behauptung ohne Stand

**I-1 · INFO** — Zeitverlauf: Bau, Review, Behebung, Nachschau, Korrektur und Closure liegen zwischen 07:28 und 07:46
(18 Minuten) für rund 1.400 im Bau-Commit hinzugefügte Zeilen in `spec/` und `docs/`; zwischen Nachschau und
Closure-Commit liegen
fünf Minuten. Das erklärt V-1, belegt aber kein Fehlverhalten.

**I-2 · INFO** — Der Review-Slice-Report trägt den Vermerk, die Session habe den Text des Reviewers abgelegt „wortgleich
bis auf verlinkte Kennungen und umbrochene Zeilen“; ob das stimmt, ist nicht prüfbar.

**I-3 · INFO** — [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) ist weiter `Proposed`. Ihre
Folgepflicht gegenüber [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und
[ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md) (Ausnahmen für
`successfactors`, Review `2026-12-02-adr-paket-iam.md`, I-4) und die Annahme gehören dem Architect.

## Zählung

| Kategorie | Anzahl | Befunde |
|---|---|---|
| HIGH | 1 | V-1 |
| MEDIUM | 3 | V-2, V-3, V-4 |
| LOW | 3 | V-5, V-6, V-7 |
| INFO | 3 | I-1, I-2, I-3 |

## Gesamturteil

**DoD bestätigt: teilweise.**

- Bestätigt: Lastenheft-Zusage mit Akzeptanzkriterien, Anwenderdoku, Closure-Notiz, Beobachtungs-Register (Rest V-4),
  `make gates` (nachträglich, Rest V-7), Paarungen (in der Sache).
- Teilweise: Spezifikation, Sicht, ADR und Belege (V-2, V-5, V-6); Review (V-1); Ausgang des Risikos (V-4).
- Nicht bestätigt als Zusage der DoD: dass der geschlossene Stand reviewt ist (V-1) und dass die offenen Befunde ein
  Ziel haben (V-2).

Was der Planner entscheiden muss, nicht diese Rolle: ob die Korrektur von N1 bis N3 eine Nachschau bekommt und in
welchem
Slice, ob die Befunde aus V-2 einen Slice in `open/` oder einen Eintrag im Register erhalten, und ob die Abschwächungen
aus V-3 beim Nutzer eingeholt werden, bevor [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md)
angenommen wird. Diese Verifikation ändert nichts und schließt
keinen Befund.

**Nicht geprüft:** `make gates` als Ganzes; der Text des Handbuchs (PDF abgerufen und gehasht, keine Seite gelesen);
die Anwenderdoku Satz für Satz gegen die Spezifikation; die Spezifikation außerhalb der genannten Abschnitte; eine
Rechnerangabe zu Bau und Review von `slice-037` (kein Beleg im Repo).

