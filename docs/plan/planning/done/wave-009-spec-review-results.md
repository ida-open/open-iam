# Welle wave-009-spec-review — Review der Spec-Dokumente — Closure-Notiz

> **Zitier-Form** *(bleibt stehen — Norm, kein Ausfüll-Hinweis).* Dieses
> Artefakt friert ein; was es zitiert, bewegt sich weiter. Deshalb: **Kennung,
> nicht Adresse** — `slice-<Kennung>` statt seines Lifecycle-Pfads, `make <target>`
> statt eines Links auf die Sensor-Datei, eine Baseline-Stelle als
> `v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt> statt als Link
> (Baseline-Regelwerk `grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — beim Ausfüllen mit dem adoptierten Tag schreiben).

**Welle:** wave-009-spec-review
**Abschluss:** 2026-11-30
**Verantwortlich:** Claude Code, Entscheidungen beim Nutzer

## Was wurde geliefert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — *was gelernt wurde*: geliefert · was
funktionierte · was anders lief. Mit ID-Bezug, wo es einen gibt.

- Alle 106 Anforderungen des Lastenhefts stehen mit Befund oder Negativbefund in den Berichten zu `slice-012` bis
  `slice-017` (mechanisch nachgezählt).
- Lastenheft von 0.84.0 auf 0.89.0; die HIGH der Berichte sind behoben oder in Slices in `open/`.
- Spec-Review als vierte Review-Art im Reviewer-Leitfaden.

## Was hat funktioniert?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3.

- Reine Prüf-Slices, die gleichzeitig laufen, ein einziger Korrektur-Slice, eine Nachschau, danach Schluss.
- Ein festes Budget je Gebiet: `slice-014` bis `slice-017` und `slice-031` rund 124 Agentenminuten gegen 186.

## Was ging anders als geplant?

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — jede Zeile moeglichst mit der Konsequenz,
die daraus schon gezogen wurde (Folge-Slice, Spec-Version).

- Vor der Budget-Regel brauchten `slice-012` und `slice-013` Folgeläufe und bis zu fünf Nachschauen.
- Jeder Bericht zu `slice-014` bis `slice-017` nennt Ungelesenes; ein eigener Verifikationslauf fand für
  `slice-014` bis `slice-017` und `slice-031` nicht statt.
- `slice-031` brachte über die Korrekturen hinaus zwei neue Zusagen und eine Messung.
- Aus der Welle kamen Slices `slice-018` bis `slice-030` und `slice-032` bis `slice-034` nach `open/`.
- Das Archivierungswerkzeug schreibt Zeilen über 120 Zeichen in die Kurzfassungen; sie wurden von Hand umbrochen.

## Entscheidungen der Closure

Der Nutzer hat die Closure am 2026-11-30 der ausführenden Session überlassen und ihre Empfehlung angenommen.

**Leitfaden:** Der Abschnitt „Spec-Review“ bleibt (Festlegung der Session); `harness/conventions/MR-005-spec-review.md`
ist damit dauerhaft.

**MEDIUM:** 59 in den Berichten zu `slice-014` bis `slice-017` und `slice-031`, gesichtet am Stand `f4719cb` von
einem Lauf mit gezielter Suche: 8 erledigt, 5 mit Folge für Sicherheit, Audit oder Mandantentrennung, 46 für den Bau.
`slice-034` führt N-M-7 und N-M-5 (Nachschau); N-M-5 stufte der Lauf als „für den Bau“ ein. Die übrigen liest der
Slice, der den Teil baut. Kein Slice führt diese vier mit Folge für eine zugesagte Eigenschaft:

| Finding | Folge | Liest vor dem Bauen |
|---|---|---|
| `slice-015` M-6 | Ein überholter Auftrag lässt eine verspätet sichtbare Zuordnung bestehen. | Provisionierung |
| `slice-017` M-16 | Ohne Observability-Adapter bleibt das Löschen des jüngsten Prüfpunkts unerkannt. | Audit |
| `slice-031` N-M-4 | Einige LDAP-Attribute für Anmeldung und Gültigkeit sind nicht gesperrt. | LDAP-Connector |
| `slice-031` N-M-6 | Das Audit eines Verweis-Entfernens nennt unter Umständen weder Konto noch Gruppen. | LDAP-Connector |

Die übrigen für den Bau, je Teil (Bericht: Kennungen):

| Teil | Findings |
|---|---|
| Identitäten, Governance, Quellen | 014: M-1 bis M-10 |
| Provisionierung und Connectoren | 015: M-3, M-4, M-5, M-8, M-10, M-11; 031: N-M-1, N-M-5, N-M-8, N-M-10 |
| Gates, Release, Lieferkette | 016: M-1 bis M-5, M-8 bis M-10; 017: M-1, M-4; 031: N-M-2, N-M-3, N-M-9 |
| Persistenz und Restore | 016: M-6; 017: M-10, M-11, M-13 |
| Threat Model, Sicherheitsfälle, Nachweise | 017: M-5, M-7, M-8, M-14 |
| Leistung, Usability, Observability, Keycloak-E2E | 017: M-9, M-12, M-15, M-17 |
| Anleitung eigene Policy | 017: X-1 |

Die Volltexte der Berichte liegen im Archiv der Welle:
`unzip -p docs/plan/planning/done/wave-009-spec-review/archive.zip docs/reviews/<datei>.md`.

## Trigger-Audit

- **Carveouts:** 0 offen.
- **Gates mit Reifestufen:** `.d-check.yml` führt das Modul `reviews` mit einem Aktivierungs-Trigger (Nachtrag).
- **ADRs:** 61 geprüft, alle `Proposed`. Eingetreten und bestätigt:
  [ADR-0002](../../adr/0002-code-first-objektmodell.md),
  [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md),
  [ADR-0015](../../adr/0015-end-to-end-teststrategie-und-paritaet-der-kompositionen.md),
  [ADR-0033](../../adr/0033-zeilenlaenge-der-dokumente-als-gate.md); fehlende Einträge zu
  [ADR-0011](../../adr/0011-threat-modeling-und-security-architecture.md) führt `slice-018`. Nicht geprüft: Bedingungen,
  die Netz, Code, Gates oder Betrieb brauchen, und ein Teil der Bedingungen „Das Lastenheft verlangt …“.

## Steering-Loop-Einträge

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 (hier stehen **nur** Beobachtungen, die im
Register 3× erreicht haben; jeder Eintrag nennt seine `BEO-<KUERZEL>/<slug>`) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (Feld
und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der Backticks; die
**Spec-Lücke** trägt statt `liegt in` ihre `LH-*`-ID — das ist kein Versehen).

- **Reviewer-Leitfaden** geschärft: Ein Gebiet über 3.000 Zeilen wird geteilt.
  — liegt in `.harness/skills/reviewer.md §Spec-Review: Prüfung bestehender Spec-Dokumente`.
  Auslöser: `BEO-ALL/gebiet-fuer-einen-lauf-zu-gross` (5×).
- **Reviewer-Leitfaden** ergänzt: eine Nachschau, danach keine Korrektur.
  — liegt in `.harness/skills/reviewer.md §Spec-Review: Prüfung bestehender Spec-Dokumente`.
  Auslöser: `BEO-ALL/korrektur-erzeugt-neue-luecke` (3×).
- **Reviewer-Leitfaden** ergänzt: vollständige Zuordnung prüfen.
  — liegt in `.harness/skills/reviewer.md §Spec-Review: Prüfung bestehender Spec-Dokumente`.
  Auslöser: `BEO-ALL/regel-verweist-auf-fehlende-zuordnung` (4×).
- **Reviewer-Leitfaden** geschärft: jede Zusage braucht Kriterium oder Pflichtfall (Prüffrage 4).
  — liegt in `.harness/skills/reviewer.md §Spec-Review: Prüfung bestehender Spec-Dokumente`.
  Auslöser: `BEO-ALL/zusage-ohne-prueffall` (6×).

## Beobachtungs-Register (Zeiger)

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register — der Zähler wird **nicht** hier gepflegt; diese
Sektion ist ein Zeiger und trägt keine Daten.

Der Zähler steht in [`../observations/`](../observations/).
Was in dieser Welle **3×** erreicht hat, steht oben unter
*Steering-Loop-Einträge*.

## Folge-Slices

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 3 — **derivativ**: Diese Liste zeigt nur,
das Original ist die Slice-Datei. Jeder genannte Folge-Slice muss als Datei im
Planning-Lifecycle existieren; genannt ohne angelegt ist dieselbe Klasse wie
ein halluziniertes Gate.

- `slice-034` (Grenze der Verweis-Funktionen und Rücknahme) — als nächster.
- `slice-018` bis `slice-030`, `slice-032`, `slice-033`.
- Danach `slice-001` aus `wave-001-geruest-und-gates`.

## Verifikation

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Wellen-Closure-Prozedur, Schritt 1 — keine Behauptung ohne nachprüfbaren
Anker (Hash, Lauf, Zahl).

- Alle acht Slices der Welle liegen in `done/` (Stand `f4719cb`).
- `make gates` grün; `make doc-trace`: 106 Anforderungen, 0 Waisen.
- Offene HIGH stehen in `slice-005`, `slice-009`, `slice-030` und `slice-033`.

## Nachtrag vom 2026-11-30: Konformität der Archivierung

- **Review-Reports ohne Kurzfassung:** Der Träger legt für Berichte Kurzfassungen an; das Regelwerk sieht keine vor.
  Die 22 Kurzfassungen sind entfernt, die Verweise der Slices zeigen auf das Archiv.
- **Kurzfassungen der Slices:** `Hervorgegangen:` um die Beobachtungen ergänzt, bei `slice-002` das Datum.
- **Wellenlose Slices vor der ersten Closure:** `done/altbestand/` ist ihr Sammel-Archiv.
- **Geltungsbereich der Sensoren:** vor der Archivierung nicht geprüft. `make doc-trace` führt archivierte Slices
  nicht mehr in der Spalte „Slices“.
- **Prüfung der Review-Zusagen:** Der Trigger in `.d-check.yml` war eingetreten; das Modul `reviews` ist aktiviert
  ([ADR-0065](../../adr/0065-pruefung-der-review-zusagen.md)). Die Angabe „Gates mit Reifestufen: keine“ war falsch.

## Nachtrag (Nachverifikation)

Nachverifiziert am 2026-12-02 von einem anderen Kontext je Slice: `slice-014`, `slice-015`, `slice-016`, `slice-017`
und `slice-031` (Berichte `*-verifikation.md` unter `docs/reviews/`). Ausgang je Befund: 53 Einheiten, davon 5 mit
Träger, 5 mit Nachtrag, 22 nicht nachholbar, 10 akzeptiert, 5 offen für den Menschen und 6 ohne Träger. Die
Ausgänge eines Befunds sind eingetreten, entfallen oder offen; offen heißt ein Slice in `open/` mit Kennung. Die
sechs Einheiten ohne Träger haben keinen Slice und damit keinen Ausgang; sie stehen als Lücke unter „Ohne Träger“.
Kein Befund ist hier geschlossen; ein Slice in `open/` schließt erst mit seiner Closure. Code weicht in keinem Befund
von der Spezifikation ab, ein Carveout entsteht nicht. Die Aussage „alle 106 Anforderungen mit Befund oder
Negativbefund“ oben gilt nur für die zählbare Hälfte; die ungelesenen Teile stehen unter E4.

Die Nacharbeitsliste vom 2026-12-02 ([nacharbeit-dod-2026-12-02.md](../nacharbeit-dod-2026-12-02.md), Kurzform: die
Liste) führt Pakete P1 bis P9 und Entscheidungen des Menschen E1 bis E6; E4 betrifft die Teile der Spec-Reviews, die
kein Lauf gelesen hat. Die Verweise auf Pakete und E4 lösen nur in der Liste auf. Verschwindet sie, verfallen diese
Verweise; die Ausgänge in diesem Nachtrag bleiben davon unberührt gültig.

**Träger: Slice in `open/`** (Commit `a702f6d` vom 2026-12-02 hat die Befunde in fünf Pläne gesetzt; je Plan nennt
das Ziel oder die DoD den Befund)

- `slice-014` V-2 (H-4 offen; `SPEC-356` Nr. 3 f) steht in den Spec-Stellen des Plans, Verantwortlich ist „—“) und
  `slice-031` N-L-2 (Deckung der Sperrvermerke in `SPEC-356` Nr. 3 f)): `slice-009`.
- `slice-015` V-9: M-6 (überholter Auftrag, `SPEC-225` und `SPEC-451`) in `slice-060`; N-M-8 (Rest von H-4,
  `SPEC-123`) in `slice-051`. Der Ausgang der Einheit ist der Träger; `N-I-2` (Vault-Variante N) gehört nicht zu
  V-9, sondern zur Gruppe der Nachschau-Befunde von `slice-031` unter „Ohne Träger“, wo der Bericht zu
  `slice-031` es führt.
- `slice-031` N-M-1 (`SPEC-137` Nr. 11 c), `reasonCode` bei zwei Teilen): `slice-065`.
- `slice-031` L-3 (N-M-2: `approvalMode` und `approvals[]` fehlen in `SPEC-079` und `SPEC-074`): `slice-069`.

**Nicht nachholbar, benannt** (die Slices liegen in einem eingefrorenen Archiv; ein Beleg ist nicht rückwirkend zu
schreiben, der Bericht der Nachverifikation ist die Nachholung)

- `make gates` grün ohne Lauf und Stand der Closure: `slice-014` V-1, `slice-015` V-2, `slice-016` V-6 (dort auch
  „13 Agentenminuten“ und die Freigaben), `slice-017` V-4, `slice-031` DoD 4. Die Slices ändern allein Markdown; die
  Verifikationen fuhren `make docs-check` auf ihren Ständen und fanden keinen Befund, den Lauf am Stand der Closure
  ersetzt das nicht.
- Aufwandsangaben ohne Messung oder mit falscher Vergleichshälfte: `slice-014` V-4, `slice-015` V-6, `slice-017` V-8.
- Lerneintrag „benannte Spec-Lücke“ ohne `LH-*`-Kennung: `slice-014` V-3, `slice-015` V-3, `slice-016` V-5 und
  `slice-017` V-5 ([LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) bzw. die Anforderungen des
  Gebiets). `slice-031` M-1: Der Plan von `slice-032` nennt
  [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) und
  [LH-FA-29](../../../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel); am Eintrag fehlt die Kennung.
- Kästchen „drei Paarungen“ offen in einem Plan in `done/`: `slice-014` V-3, `slice-015` V-1, `slice-016` V-4,
  `slice-017` V-5. Die Liste führt sie als „nicht nachholbar“, und das gilt für das Kästchen: Der Plan liegt im
  Archiv und bleibt, wie er ist. Die Prüfung selbst haben die Berichte nachgeholt, siehe „Paarungen“ unten.
- Closure ohne Verifikation: `slice-017` V-1; die Nachverifikation ist die Nachholung. Die Regel steht in
  `.claude/commands/implement-slice.md` Schritt 22 und 24.
- Unabhängigkeit des Review-Laufs und Wortgleichheit der Ablage nicht belegbar: `slice-015` V-4.
- Form von Bericht und Plan-Kopf gegen Leitfaden und Vorlage: `slice-015` V-7, `slice-016` V-9 (die Kennung `SPEC-280`
  fehlt unter „Berührte Spec-Stellen“).
- Negativbefund-Tabelle ist kein vollständiger Index der Findings: `slice-016` V-3.
- Zwei Ausgänge für ein Risiko und Stand der Nachschau ohne Commit: `slice-031` L-1 und L-2.

**Nachtrag mit Satz**

- `slice-014` V-9: Die Zusage aus §8 (Nachschau prüft auf geöffnete Ketten) steht in keinem Plan; die Beobachtung
  `BEO-ALL/urheberregeln-oeffnen-ketten` führt sie und steht offen.
- `slice-015` V-5: Das Risiko „Gebiet zu groß“ ist eingetreten; der Ausgang „weiter offen“ im Register trägt in der Form
  und sagt weniger als der Beleg.
- `slice-016` V-8: „Behoben“ gilt für `spec/`; das Makefile führt von den Gates `threat-model-check`,
  `supply-chain-check`, `dependency-check`, `library-first-e2e`, `release-evidence-check`, `publication-check` und
  `api-compatibility-check` keines. Kein Slice baut sie; zu welcher Welle sie gehören, steht aus (siehe „Zuordnung
  Teil → Welle“).
- `slice-017` V-9: M-2, M-3 und M-6 stehen in keiner Tabelle der Notiz; sie fallen unter die „8 erledigt“. Am Stand
  vom 2026-12-02 sind M-2 und M-6 behoben, M-3 deckt `SC-13` im Wesentlichen.
- `slice-031` L-4: N-M-4 und N-M-6 sind nicht „kein Slice“: `slice-034` hat sie am 2026-11-30 mit Commit `6f9a931`
  behoben; die Notiz (Commit `1d13af5`, ebenfalls 2026-11-30) führt sie als „kein Slice“.

**Akzeptiert mit Begründung**

- `slice-014` V-7, `slice-016` V-7: Review und Bericht sind dieselbe Datei; die Trennung der Rollen ist am Artefakt
  nicht zeigbar. Der Slice liefert allein einen Bericht, der Mangel ist die fehlende Verifikation, und die ist
  nachgeholt.
- `slice-014` V-8 (46 von 71 Abschnitten ohne Namen im Bericht) und V-10 (Prüffragen P2, P3 ohne Gegenprobe): Zusage,
  kein Beleg; nichts widerlegt, und der Lesenachweis je Abschnitt ist nicht Teil der DoD.
- `slice-015` V-8: Der Zähler im Register zählt Dateien, der Beleg ist enger als der Bericht; der Zähler bleibt.
- `slice-015` V-11: 3.329 Zeilen liegen über der Grenze von 3.000, die erst dieser Lauf hervorbrachte; keine Verletzung.
- `slice-017` V-7: Der Boundary-Fall von
[LH-FA-19](../../../../spec/lastenheft.md#lh-fa-19--software-supply-chain-prüfung-und-nachvollziehbare-release-herkunft)
  ist eine Teilmenge von
  [LH-QA-18](../../../../spec/lastenheft.md#lh-qa-18--supply-chain-gates-und-ausnahmedisziplin) b); kein Widerspruch,
  `SC-08` prüft die Schwelle.
- `slice-031` I-1 bis I-3: Die Änderung des Lastenhefts (0.84.0 auf 0.89.0) ist der Gegenstand des Slice und von der
  Nachschau gelesen; die Messung in der zweiten Entscheidungstabelle ist in §7 festgehalten; die halbe Gegenlesart trägt
  die Beobachtung `BEO-ALL/empfehlung-auf-ungepruefter-annahme`.

**Offen, Entscheidung des Menschen E4** (ungelesene Teile der Spec-Reviews; die Entscheidung steht in der
Liste, hier wird kein Ausgang vorgeschrieben)

- `slice-014` V-5: `SPEC-333`, `SPEC-343`, `SPEC-334`, `SPEC-380`, Fehlercode-Tabellen und ADR-Alternativen.
- `slice-015` V-10: Negativzeilen zu [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) bis 44 tragen
  nur so weit wie „Ungeprüft“ (`SPEC-067`, `120`, `121`, `202`, `401`, `407`, `485`).
- `slice-016` V-1: `SPEC-298` und `SPEC-405` hat bis 2026-12-02 kein Lauf gelesen; die Negativzeile zu
  [LH-FA-27](../../../../spec/lastenheft.md#lh-fa-27--öffentliche-iam-library-api-und-weitere-kompositionen) sagt mehr
  als gelesen.
- `slice-017` V-2: Fünf Kennungen ohne Negativbefund:
  [LH-RB-08](../../../../spec/lastenheft.md#lh-rb-08--scim-20-standard),
  [LH-RB-09](../../../../spec/lastenheft.md#lh-rb-09--ldap-v3-standard),
  [LH-RB-11](../../../../spec/lastenheft.md#lh-rb-11--jdbc-als-zugriffsschnittstelle-der-datenbank-ziele),
  [LH-RB-16](../../../../spec/lastenheft.md#lh-rb-16--active-directory-zugriff),
  [LH-QA-07](../../../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- `slice-017` V-6: zwölf Pflichtfall-Reihen und `SPEC-057` ungelesen; der Leitfaden
  ([MR-005](../../../../harness/conventions/MR-005-spec-review.md)) kennt keinen Folgelauf.

### Ohne Träger

Sechs Einheiten sind offen und haben keinen Slice. Geprüft am Plan jedes Slice in `open/`, `next/` und
`in-progress/` (Stand `main` vom 2026-12-02): Kein Plan trägt sie. `slice-088` bis `slice-093` zeichnen Zustände und
Abläufe in die Sicht, `slice-100`, `slice-101` und `slice-102` tragen die Befunde der Verifikationen zu `slice-034`,
`slice-035` und `slice-037`, `slice-070` ändert `SPEC-203` Nr. 1 für den Rechtezähler, `slice-032` die Objektklassen
des LDAP-Ziels; keiner nennt einen dieser Befunde. Jede Einheit nennt die Art des Slice, der sie trägt. Die Planung
legt diese Slices ab Nummer 094 an; hier steht keine Kennung, weil keine vergeben ist.

- `slice-014` V-6: M-1 bis M-10, LOW und INFO des Reviews zu `slice-014` stehen unverändert im Bestand, „für den Bau“
  ohne Slice-Kennung (Teil „Identitäten, Governance, Quellen“). Art: ein Spec-Slice, der je Befund einen Ausgang
  schreibt (Fassung in der Spezifikation, eigener Slice oder entfallen). M-3 ist ein Widerspruch zu
  [LH-FA-49](../../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten): Für eine Kampagne mit einer
  Dienstidentität als Prüfendem verlangt das Lastenheft eine Zugriffsverweigerungs-Fehlerkennung, `SPEC-312` Nr. 2 a)
  liefert `CAMPAIGN_INVALID`. Nach der Konfliktregel gilt das Lastenheft; der Spec-Slice gleicht `SPEC-312` an. Soll
  stattdessen das Lastenheft weichen, ist das ein Change Request mit Version-Bump und die Entscheidung des Menschen;
  bis eine der beiden Antworten steht, trägt M-3 niemand.
- `slice-016` V-2: Zwölf von fünfzehn Finding-Klassen des Laufs stehen nicht im Register, darunter „Abschließende
  Liste unvollständig“ und „Prüfumfang eines Gates kleiner als die Zusage“. Das ist ausstehende Arbeit, kein Satz:
  Unter `docs/plan/planning/observations/BEO-ALL/` liegt kein Verzeichnis dazu. Art: ein Register-Slice der
  Planner-Rolle, der die Klassen nach Abgleich mit den vorhandenen Namen einträgt; das Paket P1 der Liste führt die
  Arbeit, ist aber kein Träger.
- `slice-017` V-3: X-1 (die Anleitung zur eigenen Policy nennt die Rechte der auslösenden Personen nicht). Art: ein
  kleiner Doku-Slice an `docs/user/autorisierung-einrichten.md` (Paket P7 der Liste).
- `slice-017` V-10: M-9 (keine Obergrenze der Fehlerrate, `SPEC-203` Nr. 1) ist nicht behoben, nur „für den Bau“
  (Teil „Leistung, Usability, Observability, Keycloak-E2E“). Art: ein Spec-Slice; er berührt dieselbe Stelle wie
  `slice-070`, ob beide zusammen geschnitten werden, entscheidet der Schnitt.
- `slice-031` N-L-3: Anwenderdoku `docs/user/ziele-und-quellen.md`, „Teilweise ausgeführt“, Wortlaut unverändert,
  „ohne Folge“. Art: ein Doku-Slice (Paket P6 der Liste).
- `slice-031` Nachschau-Befunde „im Bericht, Teil …“ ohne Slice: N-M-3 (`SPEC-071` Nr. 2 c) zählt archivierte
  Nachweise, deren Ablage nirgends steht) und N-M-9 (`SPEC-198` nennt den Ablageort des Vertrauensankers nicht, den
  `SC-14` gegen `SPEC-127` Nr. 2 a) abweist), beide Teil „Gates, Release, Lieferkette“: Art: ein Spec-Slice. N-M-10
  (Anleitung `docs/user/betrieb-rechte-im-ziel.md` zu `refint` gegen die nicht gemessene zweite Datenbank, Teil
  „Provisionierung und Connectoren“): Art: ein Doku-Slice. N-I-1 und N-I-2 (Vault-Variante N mit `deny` nicht als
  eine Form gemessen) sind INFO und gehen mit.

### Paarungen (Kästchen 7 bzw. 10 der Pläne)

Die Ergebnisnotiz oben nennt die Prüfung der drei Paarungen (Anker · Folge-Slice · Register) nicht. Die Nachverifikation
hat sie für `slice-014` bis `slice-017` und `slice-031` nachgeholt (Berichte: V-3 zu `slice-014`, V-1 zu `slice-015`,
V-4 zu `slice-016`, V-5 zu `slice-017`, M-1 zu `slice-031`). Folge-Slice und Register tragen in allen fünf Fällen; beim
Anker trägt `liegt in` nirgends, weil die Einträge benannte Spec-Lücken sind, und ihr Gegenstück, die `LH-*`-Kennung,
fehlt am Eintrag (siehe „nicht nachholbar“). Das ist ein Mangel der Form, nicht der Substanz, soweit die Lücke
geschlossen ist: Für `slice-014` bis `slice-017` sind die Lücken durch die Korrekturen geschlossen. Für `slice-031`
gilt das nicht: Die benannte Spec-Lücke sind die Objektklassen neuer LDAP-Einträge, und ihr Plan, `slice-032`, liegt
in `open/`; die Lücke ist offen, der Bericht zu `slice-031` sagt zur Anker-Paarung allein „nicht getragen“. Das
Kästchen bleibt in den eingefrorenen Plänen offen; Beleg ist diese Notiz.

### HIGH-Auflösung in `slice-031`

Die Nachverifikation hat die 29 HIGH der vier Berichte am Wortlaut von `main` gelesen: 26 behoben, 2 getragen
(014 H-4 in `slice-009` in `open/`, 016 H-12 in `slice-005` in `done/`), 1 teilweise (015 H-1), über N-H-1 in
`slice-034` (Commit `6f9a931`, 2026-11-30) vollständig behoben. Die Verifikation selbst führt keinen HIGH. Offen
bleibt allein 014 H-4, Träger `slice-009`, dort ohne Verantwortlichen und ohne erfüllten Punkt.

### Zuordnung Teil → Welle

Die Tabelle „Die übrigen für den Bau“ oben nennt Teile, keine Wellen. Die Zuordnung steht aus; sie liegt bei der
Maschine w1 (Paket P2 (1) der Liste). Nachweisbar sagen die Berichte der Nachverifikation dazu allein dies: Die
Roadmap führt die Gates `threat-model-check`, `supply-chain-check`, `dependency-check`, `library-first-e2e`,
`release-evidence-check`, `publication-check` und `api-compatibility-check` unter `wave-008-release` (`slice-016`
V-8). Das hält die Roadmap nicht: Die Zeile von `wave-008-release` in der Tabelle „Nächste Wellen“ nennt
Leistungs-, Skalierungs- und Wiederherstellungsmessung, BOMs, Publikation, ABI-Vergleich, SBOM, Lieferkette,
Anwenderdokumentation und Quickstart; keines der sieben Gates steht dort beim Namen, und in `roadmap.md` findet
sich kein Treffer auf sie. Die Aussage ist deshalb nicht übernommen. Eine Welle ist außerdem kein Träger: Die MEDIUM
des Teils „Gates, Release, Lieferkette“ betreffen Festlegungen in `spec/` und brauchen einen Slice (siehe „Ohne
Träger“), nicht die Lieferung der Gates. Für die übrigen Teile (Identitäten, Governance, Quellen; Provisionierung und
Connectoren; Persistenz und Restore; Threat Model, Sicherheitsfälle, Nachweise; Leistung, Usability, Observability,
Keycloak-E2E; Anleitung eigene Policy) nennt kein Bericht eine Welle; sie ist hier nicht erfunden. Die Roadmap-Zeilen
sind in diesem Nachtrag nicht berührt.
