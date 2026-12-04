# Review-Report: slice-175 (Verifikation) — 2026-12-04

**Rolle:** Verifier (Modul 11), frischer Kontext. **Frage:** Bauen wir es richtig, gemessen an Plan und DoD?
**Gleiche Maschine, anderer Kontext:** Bau, Review und Verifikation sind Subagenten derselben Maschine w1. Der Kontext
ist neu, die Maschine nicht. Eine unabhängige Zweitmaschine ist das nicht.
**Gegenstand:** `slice-175` (Spec-Slice, Lifecycle `in-progress/`). Bau: `af3b5c8a`, `b55e455f`, `ebcaae9b`,
`27cf6a24`. Review: Bericht `2026-12-04-slice-175` (`docs/reviews/`) (`6d2fa2bf`; 0 HIGH, 6 MEDIUM, 6 LOW, 3 INFO).
Einarbeitung: `78069497` (Spec und Sicht), `bfa78174` (ADR), `1eb56c01` (Doku), `f179c149` (Plan, `slice-179`,
`wave-002`, Roadmap).
**Stand:** `origin/main` nach Abgleich, Spitze `f179c149`. Der Arbeitsbaum von `/Development/open-iam` war sauber.
Geprüft habe ich in einem eigenen Wegwerf-Worktree (`../open-iam-ver175`, inzwischen entfernt), `.harness/state/bin`
und der Symlink `tools` kopiert. Kein Commit, kein Push, keine Datei im Repo geschrieben.
**Modell:** claude-sonnet-5-5. **Skill/Rolle:** `.claude/agents/verifier`.

**Eingangs-Kontext (Verträge, gegen die geprüft wurde):**
- Slice-Plan `slice-175` (§1 Ziel und Abgrenzung, §2 DoD, §3 Plan mit „gebaut“ und „benannt statt gebaut“, §6 Risiken).
- Lastenheft 0.100.0, Historie 0.98.0 bis 0.100.0, mit
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und n),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) und dem Glossar „Audit
  der Installation“. Der Slice ändert das Lastenheft nicht (`git diff` auf `spec/lastenheft.md` leer).
- Die Antworten des Operators `LF-129-1` bis `LF-129-5`.
- [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) (Proposed),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a), `AGENTS.md` §3.4, §3.5,
  §3.7, §4, §6.
- Baseline `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation und Architektur-Sicht,
  `regelwerk/modul-04-adrs.md`.
- Review-Report des Slice (F-1 bis F-15).

**Sensor-Belege.** Der Implementer meldet `make docs-check-host` grün mit 0 Befunden und `make gates` offen bis zur
Closure.
- Ich habe `make docs-check-host` selbst gefahren: `d-check: 1497 Datei(en) geprüft, 0 Befund(e)`, Zeilenlänge `1487
  Dateien, 127264 Zeilen`, Pin-Abgleich ohne Befund. Die Aussage ist bestätigt.
- **Durchstiche:** Die acht Slice-Commits ändern ausschließlich Markdown-Dateien. Sie liegen in `spec/` und `docs/`;
  `git show --name-only` lieferte keine Nicht-`.md`-Datei. Der Beleg der drei Durchstich-Targets nach
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) entfällt, kein Befund.
- `make gates` habe ich nicht gefahren. Die DoD-Zeile ist ausdrücklich offen und wird so geführt.

---

## Findings

Kein Finding behauptet etwas gegen den Code, denn es gibt keinen. Alle beziehen sich auf Text gegen Text.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Das Verzeichnis `docs/developer/auftraege-und-warteschlangen.md` führt „je Eintrag“ jede Art von `SPEC-486` mit Spezifikations- und Lastenheft-Stelle, von `RECALCULATION` bis `PSEUDONYMIZATION_RUN`. `ISSUER_REJECTION_SUMMARY` fehlt dort, obwohl `SPEC-486` die Art nun führt. Die DoD nennt nur zwei Dokumente unter `docs/user/`, die DoD-Zeile ist also nicht verletzt; die Doku-Kette ist trotzdem unvollständig. | `slice-175` §2 DoD Zeile 4 („Doku = Spezifikation“), `AGENTS.md` §6 Schritt 7 | `docs/developer/auftraege-und-warteschlangen.md` · „`PSEUDONYMIZATION_RUN` (`blf-security`): Spezifikation“ | ja, Suche nach `ISSUER_REJECTION_SUMMARY` in `docs/developer/` ohne Treffer | Verzeichnis der Doku nicht mit der Spezifikation nachgezogen |
| V-2 | LOW | Die Roadmap-Zeile `wave-005-iam` sagt, die Mandantenverwaltung zähle ihre Abweisungen „über `IssuerRejectionPort`“. `SPEC-300` Nr. 2 e) lässt `record` allein `ISSUER_TENANT_REJECTED` anfügen. Der Verwaltungsweg erzeugt `TENANT_CHANGE` mit `REJECTED` (`SPEC-301` Nr. 4). `SPEC-352` Nr. 7 e) nennt für diesen Weg keinen Port. Die Träger-Zeile sagt mehr als die Spezifikation. | `slice-175` §3 („benannt statt gebaut, Träger“), Quelle-vor-Zeile (`SPEC-352` Nr. 7 e), `SPEC-301` Nr. 4) | `docs/plan/planning/in-progress/roadmap.md` · „Zählen der abgewiesenen Aktionen der Mandantenverwaltung ohne vorhandenen Mandanten über `IssuerRejectionPort`“ | ja, Lesen von `SPEC-300` Nr. 2 e) gegen die Roadmap-Zeile | Träger-Zeile benennt einen Mechanismus, den die Spezifikation nicht festlegt |
| V-3 | LOW | `SPEC-352` Nr. 7 g) lässt die Hintergrundarbeit jede fällige Zeile „nach e) (1) und f)“ bearbeiten. Es sagt nicht, dass nach der Sperre `over_count > 0` und die Fälligkeit neu geprüft werden. e) (2) prüft beides, f) setzt es voraus. Hat die nächste Abweisung das Sammelereignis zwischenzeitlich angefügt, stünde nach dem Wortlaut ein Sammelereignis mit `count` 0. `SEC-113` (b) und `E2E-056` (d) schließen das als Fall aus, der Text nennt die Wiederholung der Prüfung nicht. | Maintainability (Präzision der Technik), `slice-175` DoD Zeile 2 („Zeitpunkt und Ausfall … entschieden“) | `spec/specification.md` · „jede in einer eigenen Transaktion nach e) (1) und f)“ | nein, Lesart des Textes | Wiederholung der Bedingung nach der Sperre nicht ausgeschrieben |
| V-4 | LOW | Die Sicht ist nur in `ARC-008` und `ARC-101` nachgezogen. `ARC-056` sagt, die Kette der Installation führe „Abweisungen am Aussteller“. `ARC-073` sagt, eine abgewiesene Aktion gegen einen nicht vorhandenen Mandanten „steht in der Kette der Installation“. Oberhalb der Zahl steht sie nur im Sammelereignis, nicht einzeln. Das ist dieselbe Klasse wie Review F-2: Sicht und Technik lassen zwei Lesarten zu. Die ADR schärft beide ARC-Einträge. | `AGENTS.md` §3.4, `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Architektur-Sicht (derivativ, Konfliktregel) | `spec/architecture.md` · „eine abgewiesene Aktion gegen einen nicht vorhandenen Mandanten steht in der Kette der Installation“ (`ARC-073`) | ja, Vergleich mit `SPEC-352` Nr. 7 | Sicht nicht vollständig auf die Technik abgestimmt |
| V-5 | INFO | Die Fehlertabelle in `docs/user/komposition.md` nennt „je Aussteller und Stunde bis zu 100 einzeln“ als Festwert. Beide Werte sind einstellbar. Die Zelle verweist auf den Abschnitt mit Voreinstellung und Bereich. Die Lage ist gemildert, Review F-7 ist im Kern behoben. | `slice-175` DoD Zeile 4 | `docs/user/komposition.md` · „je Aussteller und Stunde bis zu 100 einzeln, danach im Sammelereignis“ | ja | Voreinstellung als Festwert genannt |
| V-6 | INFO | `E2E-056` und `SEC-113` nennen als erwartetes Ergebnis das Ereignis `TENANT_CHANGE` mit `REJECTED`, aber nicht die Antwort `TENANT_UNKNOWN` der 43 bzw. des `SUSPEND` von X. Der Code folgt aus `SPEC-301` Nr. 3 (1). Die Zeilen stehen ohne ihn nicht im Widerspruch. | Maintainability (Beleg des Falls) | `spec/specification.md` · „rufen 43 Mal die Mandantenverwaltung gegen X auf“ | ja | Antwortcode des Verwaltungswegs nicht im erwarteten Ergebnis |
| V-7 | INFO | Das DoD-Kästchen „Review durchgeführt, Report liegt vor“ ist offen, obwohl der Report (`6d2fa2bf`) und seine Einarbeitung vorliegen. Das ist für diese Stufe in Ordnung; das Häkchen kommt bei der Closure. | `slice-175` §2 | `slice-175` Plan · „Review durchgeführt, Report unter `docs/reviews/` liegt vor“ | ja | — |
| V-8 | INFO | `### SPEC-367` ist in `spec/specification.md` doppelt (Zeile 18790 und 18791). Das Doppel ist auf `main` vor dem Slice vorhanden (zwei Treffer bei `06bfaa7d`) und kein Befund dieses Slice. Dieselbe Zeile wie Review F-15, Zuständig: Planner. | Maintainability | `spec/specification.md` · „### SPEC-367“ | ja | — |

## Bestätigte DoD-Zeilen

Alle bestätigten Zeilen habe ich gegen den Stand `f179c149` im Text nachgelesen, nicht nur der Behauptung geglaubt.

| DoD-Zeile | Beleg | Ergebnis |
|---|---|---|
| 1. Spezifikation führt Sammelereignis, Zähler und zwei Werte; keine Folgestelle sagt „je Abweisung ein Ereignis“ ohne Obergrenze; Liste der Ereignisarten bleibt abschließend | `SPEC-352` Nr. 7 a) bis l), `SPEC-533` (100), `SPEC-534` (1 h), `SPEC-535`, `SPEC-536` (60 s); `SPEC-300` Nr. 2 e), `SPEC-301` Nr. 4, `SPEC-123` (Feld `rejectionSummary?`, Aktion, `objectRef.kind = ISSUER`; Liste weiter „abschließend“), `SPEC-222`, `ISO-09`, `SEC-80`; Suche nach „je Abweisung/jede Abweisung“ findet keine veraltete Stelle | bestätigt |
| 2. Zähler je Aussteller für beide Wege; Zeitpunkt, Ausfall und Zugehörigkeit entschieden, ohne das Lastenheft zu erweitern; Pflichtfall mit mehr als N und Zähler als Fälle der Spezifikation | `SPEC-352` Nr. 7 a), g), h), j); `E2E-056`, `SEC-113`; `git diff` auf `spec/lastenheft.md` leer | bestätigt |
| 3. Register und Pflichtfälle mit auflösendem Verweis; Nummern gegen Bestand geprüft | `THR-091`, `THR-092`, `SEC-112` bis `SEC-114`, `E2E-056` in der Rückverfolgbarkeit der Zeilen [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) und [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und in `SPEC-057`/`SPEC-085`; Kennungen ohne Doppel (siehe unten); die Nummern kommen in keiner Branch mit anderem Gegenstand vor (nur `origin/slice-170` führt dieselben Zeilen, nach Merge von `main`) | bestätigt |
| 4. ADR im Index mit Trigger; zwei Dokumente unter `docs/user/` wie die Spezifikation | [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) (Proposed) in `docs/plan/adr/README.md`; Re-Evaluierungs-Trigger vorhanden; `komposition.md`, `mandanten-verwalten.md` gegen `SPEC-352` Nr. 7 gelesen | bestätigt, bei V-5 mit Hinweis |
| 5. `make docs-check` und `make gates` grün | `make docs-check-host` von mir gefahren, 0 Befunde. `make gates` offen, so geführt | halb bestätigt: `docs-check` ja, `gates` bewusst offen |
| 6. bis 10. Review, Closure-Notiz, Register, Risiken, Paarungen | offen bis zur Closure, so im Plan deklariert | nicht Gegenstand dieser Stufe |

**Vergleich mit „Benannt statt gebaut“ und „Ausdrücklich NICHT“.** Keine DoD-Zeile sagt zu, was dort steht. Code des
Zählers, Sammelereignis und Hintergrundarbeit, `SPEC-203` Nr. 1 und eine Lastenheft-Änderung bleiben ausgeschlossen.
Der Slice ändert `spec/lastenheft.md` nicht und `SPEC-203` nicht. Die Träger tragen den Code mit Datei und Trigger
(`slice-179` in `open/`, `wave-004-kern`, `wave-005-iam`). Die DoD-Zeile ist also keine Zusage ungebauten Codes. Zu
V-2 gilt der Vorbehalt oben.

## Lastenheft zuerst: verengt oder erweitert die Spezifikation?

Quelle: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) (Zeilen 913 bis 915 des
Lastenhefts), n); [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) (Zeilen
3001, 3087 bis 3089); Glossar „Audit der Installation“; Historie 0.99.0 und 0.100.0 (0.100.0 ändert allein
[LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance)).

- **Zusage des Lastenhefts:** je Aussteller und Zeitfenster bis zu einer festgelegten Zahl einzeln im Audit der
  Installation, jede weitere Abweisung im Fenster erfasst ein Sammelereignis je Aussteller und Fenster mit Anzahl und
  Zeitbereich, ein Zähler als Metrik zählt. Das gilt für beide Wege (Abweisungen am Aussteller, abgewiesene Aktionen
  der Mandantenverwaltung ohne vorhandenen Mandanten). Die Zusage ist erfüllt.
- **LF-129-1 bis -5:** Der gemeinsame Zähler steht in `SPEC-352` Nr. 7 a). Zeitpunkt und Ausfall stehen in g) und h).
  Die Zugehörigkeit steht in j), mit Verweis auf f) und das Glossar. Der Verweis in
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) trägt in `SPEC-300` Nr. 2
  e) die Obergrenze. Pflichtfall und Zähler sind Fälle der Spezifikation (`E2E-056`, `SEC-113`).
- **Verengt oder erweitert?** Keine Erweiterung und keine Verengung der Zusage. Jede Stelle, an der die Spezifikation
  etwas festlegt, was das Lastenheft offen lässt, trägt „Lesart der Spezifikation“. Das sind elf Marker im Diff. Der
  Review-Befund F-3 ist damit behoben. Gekennzeichnet sind:
  - Untergrenzen der zwei Werte (`SPEC-352` Nr. 7 b), `SPEC-533`, `SPEC-534`);
  - Zuschnitt des Fensters (c);
  - `count` nur oberhalb der Zahl (f);
  - `outcome` `REJECTED` ohne `reasonCode` (f);
  - Zeitpunkt und Ausfall (g);
  - Ausfall bei der Abweisung (h);
  - Metrik je Aussteller und Weg, nach dem Commit (i);
  - Zugehörigkeit (j);
  - Abstand 60 s (`SPEC-536`).
  Die Gruppe der Hintergrundarbeit und die Zählung des Verwaltungswegs „nur für einen Aussteller, der den Mandanten
nennt oder für alle gilt“ sind als aus Bestehendem folgend deklariert (`SPEC-420`, `SPEC-480` Nr. 5). Das stimmt:
`permitsTenant` stand schon in der Fassung von `06bfaa7d`.
- Die Lesart in h) („oberhalb der Zahl `PERSISTENCE_UNAVAILABLE`“) ist die weitestgehende. Sie stützt sich auf
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) und ist ausdrücklich begründet.

## Nachrechnung der Fälle

**`E2E-056`** mit den Werten der Voreinstellung, N = 100:
- (a) Für I stehen 60 Abweisungen am Aussteller und 43 Aktionen der Mandantenverwaltung gegen X, zusammen 103. I nennt
  X, der Mandant fehlt, also `TENANT_UNKNOWN` und `TENANT_CHANGE` mit `REJECTED` (`SPEC-301` Nr. 3 (1) und Nr. 4;
  nicht im erwarteten Ergebnis genannt, siehe V-6). Die ersten 100 stehen einzeln, die 101. bis 103. stehen nicht. Die
  Uhr um 1 h − 1 s lässt keine Zeile fällig werden, also kein Sammelereignis.
- (b) Nach 1 s weiter ist `summary_due_at ≤ now`. Es entsteht genau ein Sammelereignis mit `count` 3 (103 − 100),
  `from` und `to` an der 101. und 103. Abweisung, ohne Principal und Mandant. J hat I-getrennt einen Zähler: Der
  Aufruf für A weist J am Aussteller ab, J gilt allein für X, also 1 Abweisung, einzeln. Die Metrik ist für I 103 (60
  `ISSUER`, 43 `TENANT_ADMINISTRATION`) und für J 1.
- (c) Die nächste Abweisung von P öffnet ein neues Fenster, `total` 1, einzeln.
- (d) Genau 100 Abweisungen: `over_count` bleibt 0, `summary_due_at` ist ohne Wert. Weder die Hintergrundarbeit noch
  e) (2) erzeugt ein Sammelereignis, auch keines mit `count` 0.
- (e) Zahl 0, −1, 1,5 und Fenster 0, −1 s, ohne Einheit: je `INSTALLATION_CONFIGURATION_INVALID` (`SPEC-533` „ganze
  Zahl, mindestens 1“, `SPEC-534` „mehr als 0“; Fehlercode-Tabelle führt beide). Sechs Initialisierungen, der Zustand
  nicht `READY`.
- Der Aufbau trägt den Befund aus Review F-1 (I für A und X, J allein für X; kein Verwaltungsweg ohne Nennung).
  Ergebnis: bestätigt.

**`SEC-112`** (N = 3):
- (a) drei einzeln, nichts fällig;
- (b) fünf Abweisungen (3 einzeln, 2 darüber): nach 1 h − 1 s kein, nach +1 s genau ein Sammelereignis mit `count` 2,
  ein dritter Lauf ohne weiteres;
- (c) neues Fenster, einzeln;
- (d) die nächste Abweisung erfasst nach e) (2) zuerst das Sammelereignis des alten Fensters, die Abweisung steht
  einzeln danach;
- (e) die 4. 1 s vor Ende zählt im alten Fenster (`count` 1), die zum Zeitpunkt Beginn plus Fenster beginnt ein neues
  Fenster, mit dem Sammelereignis davor (Ende des Fensters ist „Beginn plus Dauer“, `SPEC-352` Nr. 7 c));
- (f) zehn gleichzeitige Abweisungen: 3 einzeln, `count` 7.

Alles stimmig mit der Sperre der Zeile vor dem Kettenkopf.

**`SEC-113`** (N = 3):
- I: 2 Abweisungen am Aussteller (`total` 2), `SUSPEND` von X (nennt I, der Mandant fehlt, 3. und einzeln), Aktion mit
  ungültiger `tenantId` (I nennt sie nicht, Abweisung am Aussteller, 4., `over_count` 1), Aktion gegen A in der Kette
  von A (zählt nicht). Genau ein Sammelereignis mit `count` 1.
- J: Abweisung am Aussteller und Aktion gegen X, `total` 2, beide einzeln, kein Sammelereignis.
- Metrik: I 3 `ISSUER` und 1 `TENANT_ADMINISTRATION`, J 1 und 1, die Aktion gegen A in keiner. Das stimmt mit dem
  erwarteten Ergebnis.
- Teil (b): Nebenläufigkeit mit Verwaltungsweg, Hintergrundarbeit und Prüfpunkt, mehrere Fenster. Behebt F-11
  (Sperrreihenfolge `SPEC-386` Nr. 6).

**`SEC-114`:** Ausfall (a) und (b) mit `PERSISTENCE_UNAVAILABLE` ohne Wirkung; (c) Sammelereignis nicht schreibbar,
die Zeile bleibt, der Lauf endet mit `PERSISTENCE_UNAVAILABLE`, danach genau ein Ereignis mit dem Stand der Zeile; (d)
Neustart, die Metrik beginnt neu (als Lesart i) gekennzeichnet); (e) Abbruch zwischen Abweisung und Erfassung ohne
Spur (`SPEC-442` Nr. 6). Stimmig.

**`THR-091`/`THR-092`:** Die Hinnahme „rund 885.000 je Aussteller und Jahr“ stimmt mit 101 Ereignissen × 8.760 Stunden
= 884.760. `THR-092` nennt die Verdrängung des Verwaltungswegs durch den Weg am Aussteller und die Grenze nach
`ARC-073`.

## Weitere Prüfungen

- **`SPEC-352` Nr. 7 a) bis l):** Im Text stehen zwölf Buchstaben (a bis l), l) ist „Nachweis“. Die geprüfte Liste a)
  bis k) ist darin vollständig.
- **`SPEC-486` Nr. 1:** Die Art `ISSUER_REJECTION_SUMMARY` ist in der Zeilen-Tabelle (Bereich `INSTALLATION`) und in
  der Liste der Arten geführt. Sie bildet Gruppen von höchstens `EVENT_CAUSES_CLEANUP_BATCH_SIZE` (`SPEC-420`)
  Einheiten. Die Einheit ist eine fällige Zeile. `SPEC-420` nennt die Gruppengröße der Hintergrundarbeiten nach
  `SPEC-486` Nr. 1 schon. Review F-6 ist behoben.
- **Nachzug:**
  - `SPEC-300`: Nr. 2 e) mit Obergrenze, Ausfall und Zähler je Aussteller.
  - `SPEC-301` Nr. 4: dieselbe Regel für die Verwaltung.
  - `SPEC-222` Nr. 1 b): die neue Aktion in der Liste mit Zuständigem.
  - `SPEC-123`: Aktion, Feld `rejectionSummary`, `objectRef.kind = ISSUER`.
  - `SPEC-386` Nr. 6: Zeile des Zählers vor dem Kettenkopf.
  - `SPEC-446` Nr. 5: Tabelle `blf_installation_issuer_rejection` (Präfix `blf_installation_`, kein `tenantId`) mit
    Schlüssel `issuer`, Index `summary_due_at`.
  - Fehlercode-Tabelle: beide Werte.
  - `SPEC-053`/`SPEC-057`: die Fälle `SEC-112` bis `SEC-114` für den OIDC-Adapter.
  - `SPEC-085`: Szenarien bis `E2E-056`.
- **Sicht** (`spec/architecture.md`): `ARC-101` und das Diagramm der Hintergrundarbeit nennen
  `ISSUER_REJECTION_SUMMARY` am Worker von `blf-security`; der Bereich `INSTALLATION` gilt auch dafür. Der Diff der
  Sicht trägt weder ADR-Kennung noch Slice, Welle oder Hash. Die geänderte Mermaid-Kante enthält weder `;` noch `#`.
  Offen ist V-4.
- **Straten:** In `spec/` ist im Diff keine Kennung einer ADR, eines Slice oder einer Welle neu (Suche in den
  hinzugefügten Zeilen ohne Treffer). Die Historie der Spezifikation führt die drei Zeilen zweizellig (Datum, Text).
  Die Korrekturzeile sagt richtig, die Obergrenze folge Lastenheft 0.99.0 und 0.100.0 ändere allein
  [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance). Review F-8 ist behoben, ohne die frühere Zeile zu
  überschreiben.
- **[ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md)** (Proposed, `Accepted`
  wird nicht überschrieben): sechs verglichene Alternativen mit Trade-off, Fitness Function (`SEC-112` bis `SEC-114`,
  `E2E-056` mit `make test`, `ISO-09` mit `make contract-test`) mit ehrlichem „Nicht rot gesehen“, Hinnahmen mit
  Trigger, Re-Evaluierungs-Trigger, `Schärft:` mit `ARC-008`, `ARC-055`, `ARC-056`, `ARC-073`, `ARC-101` und
  `SPEC-123`, `-222`, `-300`, `-301`, `-304`, `-352`, `-386`, `-446`, `-486`, `-533` bis `-536`, `-057`, `-085`. Keine
  Slice- oder Wellen-Verweise (Suche ohne Treffer). F-9 behoben. Die Datei trägt nach `Accepted` keine Änderung an
  einer anderen ADR: Die Slice-Commits berühren nur die
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) und den Index.
- **Plan und Träger:** `slice-179` liegt in `open/`, mit zwei Liefer-Punkten (höchstens drei), Welle `wave-002-ports`,
  einzeilig in `wave-002` §4 und im Absatz dort begründet. Die Halbsätze in `wave-004-kern` (Zählerdatensatz,
  Sammelereignis, Metrik, Werte; „liest vor dem Bauen `SEC-112` bis `SEC-114` und `E2E-056`; Trigger“) und
  `wave-005-iam` (Zählen im Verwaltungsweg; „liest vor dem Bauen `SEC-113` und `E2E-056`; Trigger“) liegen vor (Suche
  in der Roadmap). Das Drift-Log trägt die Zeile vom 2026-12-04. F-5 ist behoben, bis auf V-2.
- **Review F-1 bis F-15:** F-1, F-2, F-3, F-4, F-5, F-6, F-8, F-9, F-10, F-11 und F-12 sind im Text eingearbeitet; F-7
  im Kern (siehe V-5). F-13 steht als Grenze in `SPEC-352` Nr. 7 k) und in der ADR. F-14 hat `slice-097` als Träger.
  F-15 ist V-8.
- **Kennungen ohne Doppel:** Es gibt keine doppelte `SPEC-*`-Zeile, kein doppeltes `THR-*`, `SEC-*`, `E2E-*`, `ISO-*`,
  `DF-*`, keine doppelte `ARC-*`-Zeile und keine doppelte ADR-Nummer. Ein scheinbares Doppel bei `SEC-07` war ein
  Fehlgriff meiner ersten Suche: die zweite, enger gefasste Suche fand nichts. `### SPEC-367` ist das alte Doppel
  (V-8).
- **Zeilenlänge, Verweise, Kennungen:** über `make docs-check-host` grün (0 Befunde). Dieser Lauf prüft auch die
  Review-Zusagen (`SPEC-504`).

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` | geprüft, im Diff unverändert; die Zusage ist weder verengt noch erweitert |
| `spec/specification.md` (`SPEC-352` Nr. 7, `SPEC-533` bis `SPEC-536`, `SPEC-486`) | geprüft, bis auf V-3 ohne Befund |
| `spec/specification.md` (Pflichtfälle, Register, Historie) | Rechnung nachvollzogen, ohne Befund |
| `spec/architecture.md` (`ARC-008`, `ARC-101`, Mermaid) | geprüft, ohne Befund (offen: V-4) |
| [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md) und ADR-Index | geprüft, ohne Befund |
| `docs/user/komposition.md`, `docs/user/mandanten-verwalten.md` | geprüft, sagen dasselbe wie die Spezifikation (V-5 INFO) |
| Wellen- und Roadmap-Träger | geprüft (V-2) |
| Kennungen, Zeilenlänge, Verweise | geprüft, ohne Befund |
| Durchstiche | entfallen, Doku-/Spec-Slice nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); die Diff-Dateien sind nur `.md` |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 4 |
| INFO | 4 |

**Bestätigte DoD-Zeilen:** 4 von 4 inhaltlichen Zeilen (Zeilen 1 bis 4); Zeile 5 halb (`docs-check` von mir bestätigt,
`make gates` bewusst offen); Zeilen 6 bis 10 sind Closure-Pflichten und stehen offen, wie der Plan sie führt.

**Finding-Klassen dieses Laufs:** Verzeichnis der Doku nicht nachgezogen · Träger-Zeile sagt mehr als die
Spezifikation · Wiederholung der Bedingung nach der Sperre nicht ausgeschrieben · Sicht nicht vollständig auf die
Technik abgestimmt

## Verdikt

**Merge-blockierend:** nein. Es gibt kein HIGH und kein MEDIUM. Der Slice erfüllt seine DoD-Zeilen 1 bis 4, und das
Lastenheft wird weder verengt noch erweitert. Die vier LOW-Befunde (V-1 bis V-4) sind vor oder bei der Closure zu
nehmen, denn die Zeilen sind einzeln billig:
- V-1: `docs/developer/auftraege-und-warteschlangen.md` nachziehen.
- V-2: die Roadmap-Zeile an die Spezifikation angleichen oder `SPEC-352` Nr. 7 e) den Weg der Verwaltung nennen lassen.
- V-3: die Prüfung nach der Sperre in g) ausschreiben.
- V-4: `ARC-056` und `ARC-073` auf die Technik abstimmen.

Bis zur Closure bleibt `make gates` zu fahren.

**Übergabe an den Planner:** Dieser Bericht ist die Datei-Vorlage für `docs/reviews/`. Der Planner legt ihn ab; ich
durfte keine Datei schreiben. Der Name nach Vorlage wäre `docs/reviews/2026-12-04-slice-175-verifikation.md`.

**Ausgänge der Lesarten (Frage an den Operator):** Die Lesarten der Spezifikation bleiben nach `slice-175` §6 weiter
offen. Eine andere Lesart ändert die Spezifikation, nicht das Lastenheft.

---

## Nachtrag des Planners (Closure, 2026-12-04)

Der Nachtrag steht außerhalb des Berichts des Verifiers; sein Text oben ist unverändert (Kennungen als Anker-Links,
Zeilen umbrochen). Ausgang je Befund:

| ID | Ausgang |
|---|---|
| V-1 | behoben in `3678150b` (Verzeichnis der Aufträge nennt `ISSUER_REJECTION_SUMMARY`) |
| V-2 | behoben in `c42c13b6` (Roadmap-Zeile ohne festgelegten Mechanismus) |
| V-3 | behoben in `0918f46f` (Sammelereignis nach der Sperre mit erneuter Prüfung von Zähler und Fälligkeit) |
| V-4 | behoben in `66f70184` (Sicht an die Obergrenze der Abweisungen angeglichen) |
| V-5, V-6, V-7 | INFO; V-7 mit der Closure erledigt (Häkchen nach Report), V-5 und V-6 ohne Handlung |
| V-8 | `### SPEC-367` doppelt, besteht auf `main` vor dem Slice; Hinweis an w2 und w3, kein Slice angelegt |

**Vorbehalt:** V-1 bis V-4 hat der Architect behoben; sie sind **nicht nachverifiziert**. Der Vorbehalt steht in §7 des
Slice. Alle Rollen dieses Slice sind Subagenten der Maschine w1 (gleiche Maschine, anderer Kontext).
