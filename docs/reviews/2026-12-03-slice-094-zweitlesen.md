# Review-Report: slice-094 (Zweitlesen) — 2026-12-03

**Review-Art:** Code (Spec-Diff) — geprüft wird gegen Plan, Entscheidungen und Hard Rules, nicht gegen die DoD.

**Rolle und Vorbehalt:** zweiter Leser einer anderen Maschine als der Bauer (Bauer w2, Leser w3, frischer Kontext);
kein Umbau, nur Befunde. Keine Einschätzung des Implementers, Planners oder Architects ist ungeprüft übernommen.

**Gegenstand:** die Spec-Korrekturen nach Review und Verifikation `a158e3f8`, `16c16dc3`, `e1bb6f83`; zusätzlich die
übrigen Commits von `slice-094` (`git log --grep=slice-094`, Stand `75f8a0c5` auf `origin/main`), schwerpunktmäßig die
drei genannten.

**Skill:** `.harness/skills/reviewer.md` @ Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:** `spec/lastenheft.md`
([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung),
[LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte),
[LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l),
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
[LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h),
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)), `spec/architecture.md` (Sequenz zur
Rezertifizierung), `spec/specification.md`
(`SPEC-312`, `SPEC-314`, `SPEC-338`, `SPEC-346`, `SPEC-348`, `SPEC-361`, `SPEC-363`, Fehlercode-Tabellen), Plan
`slice-094` (done), Roadmap-Drift-Zeile, `docs/user/zugriffe-verwalten.md`, `AGENTS.md` §3.4, §3.7.

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` im Wegwerfbaum auf `75f8a0c5` | Exit 0, 0 Befunde |
| `grep -oE "^\| (THR\|SEC\|E2E\|IDN-E2E\|PERS-CT\|PSEUDO-E2E)-[0-9]+ " spec/specification.md \| sort \| uniq -d` | leer |
| `git diff 98ea3b49..75f8a0c5 -- spec` auf ADR-, Slice-, Wellen-, Hash-, `LF-094`-Treffer in Zugängen | keine |
| `git diff 98ea3b49..75f8a0c5 -- spec/lastenheft.md` | leer |

`make gates` lief nicht (nicht Teil des Auftrags).

## Je Commit

- `a158e3f8` (Vorrang, Kontoname, Fälle): Vorrang `CAMPAIGN_INVALID` › `SELF_APPOINTMENT_REJECTED` › `ACCESS_DENIED` ›
  Policy steht in `SPEC-312` Nr. 2 a), d) und c), in der Sicht und in `IDN-E2E-052` gleich; der Kontoname im Klartext
  folgt dem Wortlaut von
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e); Befund M-1,
  L-1, L-2, I-1.
- `16c16dc3` (Plan, Roadmap, Lesart-Fragen): berührt `spec/` nicht; Plan und Drift-Zeile tragen `LF-094-1` bis
  `LF-094-4`; Befunde M-2, L-3, I-2.
- `e1bb6f83` (Verifikation: `IDN-E2E-015`, Sicht, Nutzerdoku): die Anlegende in `IDN-E2E-015` ist eine dritte Person,
  Sequenz und Nutzerdoku nennen die Selbstbenennung; Befund L-1, I-3.
- Übrige Commits (`d1792b08`, `02714eca`, `fc2c0dc2`, `0d9fe4e9`, `04840734`, `8bbe1c9d` und die Moves): ohne Befund
  über die Befunde unten hinaus; `slice-mv`-Commits sind reine Moves.

## Findings

### HIGH

Keine.

### MEDIUM

**M-1**
- `kategorie`: MEDIUM
- `quelle`: [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) (Negative „Principal mit
  Dienstidentität“), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
  Spec-Straten-Regel „präzisiert nur“
- `pfad`: `spec/specification.md` · „die Selbstbenennung ist die speziellere Abweisung“ (`SPEC-312` Nr. 2 d))
- `befund`: Das Lastenheft verlangt für eine Kampagne mit einem Principal einer Dienstidentität als Prüfendem eine
  „eindeutige Zugriffsverweigerungs-Fehlerkennung“; die Spezifikation liefert für die vom Anlegenden verantwortete
  Dienstidentität `SELF_APPOINTMENT_REJECTED` und pinnt es in `IDN-E2E-052` (Fälle 2 und 6). Das ist eine begründete
  Lesart ([LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) c), `SPEC-348` Nr. 10), steht
  aber weder in der Spezifikation als „Lesart der Spezifikation“ noch
  als Lesart-Frage; `IDN-E2E-015` weicht dem Fall durch eine dritte Anlegende aus. Eine Umsetzung nach dem Wortlaut des
  Negative-Kriteriums gäbe `ACCESS_DENIED` und bräche `IDN-E2E-052`.
- `verifizierbar`: nein (Wortlautfrage zwischen Lastenheft und Spezifikation)
- `klasse`: Abweichende Fehlerkennung zum Wortlaut eines Akzeptanzkriteriums nicht als Lesart geführt

**M-2**
- `kategorie`: MEDIUM
- `quelle`: Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang (Ausgang „offen“ = Slice in `open/`)
- `pfad`: `docs/plan/planning/in-progress/roadmap.md` · „Lesart-Fragen `LF-094-1`“
- `befund`: `LF-094-1` hält eine Offenlegung offen: Ein Kontoname oder Distinguished Name aus einem pseudonymisierten
  Attribut steht im Bericht im Klartext, auch beim Lesen ohne Leserecht an diesem Attribut (Datenschutz,
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)). Ihr Ausgang ist eine Zeile im
  Drift-Log der Roadmap, nicht ein Slice in `open/`; `LF-094-n` ist
  zudem keine in `harness/conventions.md` (MR-000) deklarierte Kennung. Die Roadmap-Zeile trägt keine Schließung, ist
  aber auch keine Umplanung (AGENTS.md §3.7, Zustandsfelder).
- `verifizierbar`: nein
- `klasse`: Offener Ausgang einer Bedrohung ohne Slice in `open/`

### LOW

**L-1**
- `kategorie`: LOW
- `quelle`: Maintainability (Wortlaut, Prüfbarkeit der Fälle)
- `pfad`: `spec/specification.md` · „bei der Kampagne die Anlegende (SPEC-312 Nr. 2 d))“ (`IDN-E2E-015`) und
  „Anlegende P, ihr Principal und der Principal einer von ihr verantworteten Dienstidentität S“ (`IDN-E2E-052`)
- `befund`: Der Satz der erwarteten Zelle von `IDN-E2E-015` lässt das Subjekt offen („erhält … bei der Kampagne die
  Anlegende“); beide Fälle nennen die Erlaubnis `recertification.manage` der Anlegenden im Aufbau nicht. `IDN-E2E-052`
  hat keinen Fall, der die Folge „nach a)“ für `SELF_APPOINTMENT_REJECTED` belegt (S als Prüfender mit Frist in der
  Vergangenheit ergäbe `CAMPAIGN_INVALID`); nur `ACCESS_DENIED` nach a) ist belegt.
- `verifizierbar`: nein
- `klasse`: Aufbau eines Pflichtfalls ohne Erlaubnis der Anlegenden und mit einer ungeprüften Stufe der Reihenfolge

**L-2**
- `kategorie`: LOW
- `quelle`: Maintainability
- `pfad`: `spec/specification.md` · „gilt der erste Satz: Das Lastenheft setzt sie der Person gleich“
- `befund`: „Der erste Satz“ verweist auf den ersten Satz von d) und steht nach einem zweiten Satz mit
  `ACCESS_DENIED`; ein Leser nimmt ihn leicht für den `ACCESS_DENIED`-Satz.
- `verifizierbar`: nein
- `klasse`: Rückverweis auf einen Satz ohne Kennung

**L-3**
- `kategorie`: LOW
- `quelle`: Maintainability (Historie)
- `pfad`: `spec/specification.md` · „Ein Prüfender mit einer Dienstidentität ist `ACCESS_DENIED`, nicht
  `CAMPAIGN_INVALID`, gleich“
- `befund`: Die ältere Historie-Zeile nennt den Ort der Prüfung als `SPEC-312` Nr. 2 a); seit der Korrektur steht sie
  in Nr. 2 d). Die Zeile ist ein Protokoll und bleibt; die folgende Zeile („Nachbesserung nach dem Review“) nennt die
  Verschiebung nicht ausdrücklich.
- `verifizierbar`: nein
- `klasse`: Historie-Zeile mit überholtem Anker ohne Verweis der Folgezeile

### INFO

**I-1** — Unter der Lesart „Klartext“ (`BES-E2E-051`) erwartet der Fall den Abgleichswert `masked`, den Kontonamen aus
demselben Attribut im Klartext; stimmen beide überein, hält die Maskierung des Abgleichswerts nichts. Zuständig:
Operator mit `LF-094-1`; im Bedrohungsregister (`THR-028`, `THR-035`) ist die Offenlegung über den Kontonamen nicht
genannt.

**I-2** — Die Spezifikation führt nur `LF-094-1` erkennbar als Lesart („wie es
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) wörtlich sagt“).
Zu
`LF-094-2` (Zugriffe aus Angeboten bei fehlender Verantwortlicher) sagt sie nichts; `LF-094-3` und `LF-094-4` stehen
als Ist-Zustand ohne Kennzeichnung (`SPEC-311` Nr. 4 c), `SPEC-359` Nr. 8). Die Decken-Regel verbietet die Kennung
`LF-094-n` dort; ein Satz „Lesart der Spezifikation“ wie bei `SPEC-359` Nr. 7 a) (1) wäre die zulässige Form.
Zuständig: Architect.

**I-3** — Das Lesen von
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) trägt: „Die
Maskierung gilt nicht für Kontonamen, Distinguished Names, nicht
abgebildete Werte und die Werte verwaister Konten.“ Der Auftrag nennt die Stelle als
„[LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e)“;
[LH-FA-43](../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) hat nur
a) bis d), die Maskierung steht in
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e).

## Prüfung je Auftragspunkt

- (a) Spec-Straten: keine ADR-, Slice-, Wellen-, Hash- oder `LF-094`-Nennung in den Zugängen von `spec/`; die
  Historie-Zeilen sind zweizellig mit Datum; `spec/lastenheft.md` unberührt; die Spec erweitert nichts über
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e),
  [LH-FA-49](../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l) hinaus (Befund M-1
  betrifft die Lesart, nicht eine Erweiterung).
- (b) Vorrang: gleiche Reihenfolge in `SPEC-312` Nr. 2 a), d), c), in der Sicht und in `IDN-E2E-052`; `SPEC-314` Nr. 4
  a)
  nennt Abweisung und Audit der Anlage mit `SELF_APPOINTMENT_REJECTED` (allgemein) und `ACCESS_DENIED` (Nr. 2 d));
  keine Stelle nennt `ACCESS_DENIED` vor `SELF_APPOINTMENT_REJECTED` oder vor einer Policy-Abweisung; `SPEC-338`,
  `SPEC-346`, `SPEC-402` tragen keine Abweisungsfolge der Kampagnen-Anlage; die Codes stehen in den Fehlertabellen.
- (c) Kontoname/DN: trägt nach dem Wortlaut (I-3); Kollision mit
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) nur über die Gegenlesart in
  `LF-094-1` (M-2, I-1).
- (d) `IDN-E2E-015`/`052`: herstellbar, sechs Fälle und sechs Ergebnisse in `052`, keine Dubletten (`uniq -d` leer);
  Befund L-1.
- (e) Sicht-Sequenz: Mermaid ohne Semikolon in Nachrichten, gleiche Reihenfolge wie die Spec; die Nachricht nennt die
  Dienstidentität, die Codes stehen im Text darunter.
- (f) `docs/user/zugriffe-verwalten.md`: nennt `ACCESS_DENIED` für eine Dienstidentität und
  `SELF_APPOINTMENT_REJECTED` für eine verantwortete; im Indikativ, ohne Lockerung; die Reihenfolge nennt sie nicht.

## Geprüft, ohne Befund (Negativbefund)

Gesucht und nicht gefunden: ADR-, Slice-, Wellen- oder Hash-Nennung in `spec/` (auch Historie); eine Stelle mit
`ACCESS_DENIED` vor `SELF_APPOINTMENT_REJECTED` oder vor der Policy beim Anlegen einer Kampagne; ein Semikolon in einer
Nachricht der Sequenz; doppelte Kennungen der Fall-Reihen; eine geänderte Zeile im Lastenheft; ein Fehlercode ohne
Eintrag in der Tabelle; Kommentar mit Konjunktiv über die verworfene Alternative in den geänderten Zeilen; ein
Widerspruch zwischen Nutzerdoku und Spec.

- `spec/lastenheft.md`: geprüft, ohne Befund (unberührt)
- `spec/architecture.md`: geprüft, ohne Befund
- `docs/user/`: geprüft, ohne Befund
- `docs/plan/planning/` (Plan, Roadmap, Register): Befund M-2
- `spec/specification.md`: Befunde M-1, L-1 bis L-3
