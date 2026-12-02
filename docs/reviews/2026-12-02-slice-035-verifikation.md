# Verifikation slice-035 (nachträglich) — 2026-12-02

> **Vorbehalt:** Auftraggeber w3 hat slice-035 nicht gebaut und nicht reviewt.
> Das Git-Protokoll bestätigt es nicht, und es widerlegt es nicht (INFO-1). Dieser Bericht verlässt sich nicht darauf.

**Rolle:** Verifier (Modul 11), frischer Kontext. Gefragt ist „Bauen wir es richtig?" gegen Plan und DoD, nicht das
Review des Diffs. Es wurde nichts repariert und nichts außer diesem Bericht geändert.

**Gegenstand:** slice-035, Mindestumfang der Feldsperre und Entzug bei Tresorausfall; Bezug
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md). Commits `64a7a17` bis `4071b1a` (Entscheidung,
Bau, Review-Fix, Closure, Move, Ruhe-Marker). Geprüft gegen den Stand von main (`7b184e2`) und gegen den Stand der
Closure (`4071b1a`).

**Eingangs-Kontext:** der volle Plan aus dem Archiv der wave-010 (Stand der Closure, eingefroren); die beiden Reports
des Slice (Review und Nachschau, beide nur im Archiv); die Ergebnisnotiz der Welle; `spec/lastenheft.md`,
`spec/specification.md`, `docs/user/ziele-und-quellen.md` und
[ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) auf main; `AGENTS.md`; Baseline-Regelwerk
`v7.0.0` · `regelwerk/modul-11-verification.md`, `regelwerk/modul-06-roadmap.md` §Wellen-Closure-Prozedur.

## Ergebnis in einem Satz

**DoD bestätigt: teilweise.** Von neun Punkten sind vier bestätigt, vier teilweise, einer nicht. Die Spec-Arbeit selbst
(Kernfelder, Mindestumfang, Zustand und Zähler bei Tresorausfall, Doku) ist vorhanden und stimmt mit den Aussagen des
Plans überein; nicht bestätigt sind die Aussagen über Review, Closure und die drei Paarungen. Ausgangsvermutung des
Operators: Die abgehakten Punkte sind überwiegend umgesetzt, aber vier tragen weniger, als das Häkchen sagt.

## Art der Verifikation

- Der Slice ändert keine Datei außer Markdown (alle 11 Commits des Slice durchgesehen). Der Beleg der drei
  Durchstich-Targets ist deshalb nicht verlangt; es wurde keiner gefahren.
- Gefahren: `make docs-check` auf main (509 Dateien, 0 Befunde) und auf `4071b1a`, `195ab3c`, `c0d9d6b` in einer
  Wegwerfkopie (je 0 Befunde). Auf `3de8e31`, dem reinen Move nach `done/`, hatte es 1 Befund (Ruhe-Marker der Roadmap);
  `4071b1a` räumt ihn aus.
- Bewusstes Brechen auf `4071b1a` in der Wegwerfkopie: Review-Report entfernt, `make docs-check` rot (`codepath-missing`
  im Closure-Verweis der Notiz); wiederhergestellt, wieder grün. Der Sensor für „Bericht liegt vor" prüft allein
  Existenz und Nennung, nicht den Inhalt (SPEC-504, Anm. 5).
- Kein `make gates`, kein `make test`: Der Slice ändert nur Markdown; was `make gates` darüber hinaus fährt, wurde nicht
  gelesen (siehe LOW-1).
- Gelesen und von Hand gegen die Spezifikation verglichen: jedes Kernfeld der Tabelle in
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) gegen die Spalte „Fest gesperrt" in SPEC-452 Nr. 2
  l) (Skript, 36 Felder: alle vorhanden); SPEC-239 Nr. 2 c) und d), SPEC-119 Nr. 3, SPEC-210, `PSEUDO-E2E-007`,
  `PSEUDO-E2E-018`, `PSEUDO-E2E-019`, `TGT-CT-08`; die Reichweite „001 bis 019" an allen Stellen. Die Pflichtfälle sind
  Szenarien der Spezifikation ohne Code; es gibt keinen Test, den man brechen könnte.

## DoD je Punkt (§2 des Plans)

1. **Das Lastenheft nennt den Mindestumfang der gesperrten Felder, samt Pflichtfall.** — **bestätigt.**
   [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) trägt „Mindestens fest gesperrt sind je Ziel die
   folgenden Kernfelder" mit Tabelle je Ziel und dem Satz, dass AWS IAM, Azure RBAC und Kubernetes RBAC keine nennen;
   das Akzeptanzkriterium „Negative (Kernfeld)" steht in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
   `TGT-CT-08` zieht die Liste aus dem Lastenheft, SPEC-452 Nr. 2 l) (1) sperrt „jedes Kernfeld nach
   [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e)". Alle Felder der Tabelle stehen in der Spalte
   „Fest gesperrt". Die Decken-Regel hält: Die hinzugefügten Zeilen im Lastenheft nennen keine SPEC-, ARC-, ADR- oder
   Slice-Kennung.

2. **Zustand, Zähler und Pflichtfall des Entzugs bei Tresorausfall sind eindeutig.** — **teilweise.** Vorhanden und in
   sich stimmig: SPEC-239 Nr. 2 c) (Zustand `RETRYABLE` bzw. `RECONCILING` bzw. `QUARANTINED`, Zähler je Fall) und d)
   („nie `VERIFIED`" ohne die Auflösung), die Übergänge und die Versuchs-Zählung in SPEC-119 Nr. 3, die Zeile
   `PROVISIONING_MAX_READ_RETRIES` (SPEC-210), die Pflichtfälle `PSEUDO-E2E-018` (a) bis (f) und `PSEUDO-E2E-019` (a)
   bis (e), der Absatz in `docs/user/ziele-und-quellen.md`. Nicht bestätigt: dass das Ergebnis geprüft ist. Der Stand
   der Closure (d) „nie `VERIFIED`", `PSEUDO-E2E-019` neu gefasst, Absatz der Anwenderdoku neu gefasst, Zeilen in
   SPEC-119 geändert) kam nach der letzten Prüfung durch eine andere Rolle (HIGH-1). Meine Lektüre fand keinen
   Widerspruch zwischen den Stellen, aber zwei Ungenauigkeiten (LOW-3, LOW-4).

3. **`make gates` grün.** — **teilweise.** Kein Beleg des Slice: Das Review nennt „Nicht gelaufen: `make gates` als
   Ganzes", die Nachschau nennt es unter „Ungeprüft"; die Closure-Notiz sagt nichts; der Nachweis des Laufs liegt als
   lokaler Zustand, nicht im Repo. Indirekt belegt: Die Closure der wave-010 nennt `make gates` Exit 0 auf einem
   frischen Klon von `8e4911d`, der `4071b1a` enthält; `make docs-check`, das einzige Gate, das Markdown liest, ist auf
   dem Stand des Slice grün (eigener Lauf). Gebunden an den Stand der Closure heißt das: bestätigt für `docs-check`,
   vermutet für den Rest (LOW-1).

4. **Review durchgeführt, Report liegt vor.** — **teilweise.** Beide Berichte existieren (Review vom 2026-12-01 mit HIGH
   0, MEDIUM 4, LOW 3, INFO 3; Nachschau mit HIGH 1, MEDIUM 2, INFO 1), und beide stammen nach ihrem eigenen Vermerk von
   einem getrennten Lauf. Alle Findings des ersten Berichts sind laut Nachschau behoben; ich habe M-3, M-4, L-2 und L-3
   am Stand von main nachgesehen (Rollenspalte mit Bedingung, Ausnahme in p), `BYPASSRLS` und `REPLICATION`,
   [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) nennt `aws-iam`, `azure`, `kubernetes`).
   Nicht ausgeräumt: das Verdikt der Nachschau (HIGH-1).

5. **Doku-Update in `docs/user/`, falls dort Betroffenes steht.** — **bestätigt.** `docs/user/ziele-und-quellen.md`
   trägt den Absatz „Tresor oder Schlüssel der Pseudonyme nicht verfügbar" und stimmt mit SPEC-239 Nr. 2 c) und d)
   überein (nie `VERIFIED`, Ausnahme beim verschwundenen Konto, einschränkende Felder). Die Nachschlagetabelle der
   gesperrten Felder nennt jedes Kernfeld.

6. **Closure-Notiz mit Steering-Loop-Lerneintrag.** — **teilweise.** §7 ist ausgefüllt, nennt Reviews, Zusagen, Register
   und „Risiken aus §6" und sagt ehrlich „Ein eigener Verifikationslauf fand nicht statt". Der Lerneintrag ist eine
   „benannte Spec-Lücke" mit dem Vermerk „Bericht des Bearbeiters, nicht geprüft", ohne LH-Kennung, ohne Spec-Änderung
   und ohne Folge-Slice (MEDIUM-1).

7. **Beobachtungs-Register fortgeschrieben.** — **bestätigt.** Die Datei `slice-035.md` unter `evidence/` von
   `BEO-ALL/korrektur-erzeugt-neue-luecke` liegt auf main, trägt Vorgang und Fund (N-H-1), und es ist kein Zähler
   gesetzt.

8. **Jedes Risiko aus §6 trägt einen Ausgang.** — **bestätigt.** Das eine Risiko („Fortschreibung der Spezifikation kann
   Kernfelder freigeben") trägt „entfallen", und der Grund hält: Das Lastenheft nennt die Kernfelder, die Spezifikation
   sperrt sie fest, `TGT-CT-08` prüft sie. Neue Risiken der Korrektur (HIGH-1) stehen nicht in §6; das ist kein Verstoß
   gegen diesen Punkt.

9. **Die drei Paarungen (Anker · Folge-Slice · Register) sind getragen.** — **nicht bestätigt.** Das Kästchen blieb beim
   Verschieben nach `done/` offen und wurde nie nachgeholt; die Ergebnisnotiz der wave-010 nennt für slice-035 keine
   Paarungs-Prüfung. Eigene Prüfung: Register (c) trägt, Folge-Slice (b) ist leer und damit leer wahr, Anker (a) trägt
   nicht: Eine benannte Spec-Lücke ist nur dann verkörpert, wenn sie in einer versionierten Spec steht (`v7.0.0` ·
   `regelwerk/grundlagen-traceability.md` §Herkunfts-Anker), und diese steht nirgends (MEDIUM-1).

## Plan §3 gegen den Stand (Plan-vs-Code-Diff)

- Der Plan führt eine Zeile: „`spec/`, `docs/plan/adr/`, `docs/user/` — update — Mindestumfang, Zählung, Pflichtfälle",
  ohne Code und ohne Testdatei. Alle drei Bereiche sind geändert; kein Bereich außerhalb davon (Skript über alle Commits
  des Slice: 0 Dateien außer Markdown, 0 außerhalb der drei Bereiche und der Planung).
- Aussage gegen Inhalt: Lastenheft (Version 0.91.0, Datum, Historie, Tabelle, zwei Akzeptanzkriterien, Ausnahme in p)),
  Spezifikation (SPEC-452 Nr. 2 l) (1), `TGT-CT-08`, SPEC-239 Nr. 2 c) und d), SPEC-119 Nr. 3, SPEC-210,
  `PSEUDO-E2E-018` und `-019`, SPEC-242 (Szenarien), SPEC-280 (Reichweite), Historie) und
  [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 22 stimmen mit den Aussagen der
  Closure-Notiz überein. [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) ist `Proposed`; die
  Änderung verletzt die Hard Rule zu `Accepted` nicht.
- Abweichung vom Kopf des Plans: „Berührte Spec-Stellen: SPEC-119, SPEC-239, SPEC-452". Tatsächlich berührt sind
  zusätzlich SPEC-210, SPEC-242, SPEC-280 und SPEC-450 (`TGT-CT-08`) und das Lastenheft selbst (LOW-2).
- Die Moves `open → next → in-progress → done` sind reine Moves (Größe 0); bei `done/` liegt der Inhalt davor
  (`195ab3c`), wie §3.3 verlangt.

## Findings

Je Finding: Kategorie · Befund · Quelle · Anker · verifizierbar · Klasse.

### HIGH-1 — Das blockierende Verdikt der Nachschau ist nicht durch ein Review aufgelöst

- **Befund:** Die Nachschau endet „Blockierend wegen N-H-1" und verlangt vor der Closure eine Entscheidung, „mindestens
  einen Slice in `open/`"; N-M-1 und N-M-2 hingen an derselben Regel. Die Closure ersetzt die Regel in `195ab3c`
  (Ausnahme „`VERIFIED` ohne Bedarf an der Auflösung" gestrichen, „nie `VERIFIED`" eingesetzt) und schließt im selben
  Commit; §7 sagt selbst „diese letzte Änderung ist nicht reviewt". Die Entscheidung stammt von der ausführenden
  Session, nicht vom Nutzer; „Folge-Slices: keine". N-M-1, N-M-2 und N-I-1 tragen in §7 keinen Ausgang.
- **Gegenstand:** SPEC-239 Nr. 2 d), `PSEUDO-E2E-019`, Anwenderdoku — der Erfolg eines Provisionierungsauftrags, also
  der kritische Pfad.
- **Meine Lektüre (kein Review):** N-H-1 ist durch „nie `VERIFIED`" in der Sache erledigt; N-M-1 und N-M-2 fallen mit
  der Regel weg, `PSEUDO-E2E-019` (d) deckt den offenen Teil neben dem Entzug, die Anwenderdoku sagt „auch
  einschränkende Felder ändert und leert er nicht". Damit bleibt der Befund ein Prozessbruch (kein Review der letzten
  Fassung, ein Verdikt „blockierend" übergangen), kein nachgewiesener Fehler in der Spec.
- **Quelle:** DoD Punkt 4 und 6; `v7.0.0` · `regelwerk/modul-08-agentenrollen.md` (Rollenwechsel, kein Self-Review).
- **Verifizierbar:** nein (kein Gate sieht, ob die letzte Fassung gelesen wurde).
- **Klasse:** Blockierendes Verdikt per ungeprüfter Selbstkorrektur aufgelöst.

### MEDIUM-1 — Die benannte Spec-Lücke des Lerneintrags hat keinen Ausgang und besteht auf main fort

- **Befund:** Der Lerneintrag nennt: Bei nicht auswertbarer Policy zählt ein Auftrag nach ausgeführtem Entzug weder als
  Versuch noch als Wiederholung („nicht geprüft"). Auf main steht es unverändert: SPEC-119 Nr. 3 („Policy nicht
  auswertbar … `RETRYABLE`, ohne Versuchs- und Lesezähler zu erhöhen", SPEC-382 Nr. 7) gegen dieselbe Nummer („Versuch
  ist ein Übergang nach `IN_PROGRESS`, in dem ein schreibender Aufruf abgesetzt wird"); ein ausgeführter Entzug ist ein
  schreibender Aufruf. Weder eine Spec-Änderung noch ein Slice in `open/` noch eine Beobachtung im Register trägt die
  Lücke; das Kästchen der Paarungen (DoD 9) blieb offen.
- **Quelle:** `v7.0.0` · `regelwerk/modul-06-roadmap.md` §Wellen-Closure-Prozedur Schritt 3 (a);
  `regelwerk/grundlagen-traceability.md` §Herkunfts-Anker.
- **Anker:** SPEC-119 Nr. 3, „Policy nicht auswertbar: Ein Entzug (SPEC-137 Nr. 11) fragt die Policy nicht".
- **Verifizierbar:** nein.
- **Klasse:** Benannte Lücke ohne Träger.

### MEDIUM-2 — Eine Zusage des Lastenhefts wurde abgeschwächt, ohne Entscheidung und ohne Nachführung im Plan

- **Befund:** Der Fix zu M-4 (`c0d9d6b`) fügt in [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) die
  Ausnahme „Nicht erfasst ist außerdem ein Entzug, der den Klartext eines pseudonymisierten Werts braucht, solange das
  Zusatzwissen nicht verfügbar ist" ein, statt die Spezifikation an die Zusage anzupassen. Die Entscheidung des Nutzers
  vom 2026-12-01 betrifft allein den Mindestumfang (N-M-1). §1 und §3 des Plans, der Kopf und die Out-of-Scope-Liste
  sind nicht nachgeführt, obwohl die Nachschau (N-I-1) das vor der Closure verlangte; die Closure-Notiz nennt die
  Ausnahme nur unter „Zusagen". Der Vertrag steht dazu bei derselben Version 0.91.0.
- **Quelle:** `harness/README.md` §Safety and scope boundaries („Änderungen daran … eine eigene, reviewte Änderung —
  nicht Nebenprodukt eines Slice"); Nachschau N-I-1. Die Nachschau selbst hat die Weite der Ausnahme geprüft („so eng
  wie die Spezifikation").
- **Verifizierbar:** nein.
- **Klasse:** Abschwächung einer Zusage als Nebenprodukt der Befundkorrektur.

### LOW-1 — Das Häkchen „`make gates` grün" trägt keinen Beleg des Slice

- **Befund:** Siehe DoD 3. Kein Report und keine Notiz nennt einen Lauf von `make gates`; beide Berichte nennen ihn
  ausdrücklich als nicht gelaufen. Der spätere Lauf der Welle deckt den Stand ab, nicht den Zeitpunkt der Closure.
- **Verifizierbar:** ja — `make gates` auf dem Stand `4071b1a` (nicht gefahren).
- **Klasse:** Behauptung ohne Bestätigung.

### LOW-2 — Kopf und §3 des Plans folgen dem gebauten Stand nicht

- **Befund:** „Berührte Spec-Stellen" nennt drei von sieben geänderten Stellen und nicht das Lastenheft; §3 nennt
  Verzeichnisse statt Dateien. Das ist die Klasse der Beobachtung „plan-tabelle-neben-dem-code".
- **Verifizierbar:** nein.
- **Klasse:** Plan-Tabelle neben dem Code.

### LOW-3 — SPEC-119 Nr. 3 trägt für `VERIFIED` keinen Vorbehalt zum Tresorausfall mehr

- **Befund:** Die Übergänge `IN_PROGRESS → VERIFIED` und `RECONCILING → VERIFIED` nennen nur „entspricht dem
  Sollzustand". Vor `195ab3c` verwiesen beide auf SPEC-239 Nr. 2 d); mit der Rücknahme der Ausnahme fiel auch der
  Verweis weg. Wer den Zustand eines Auftrags bei Tresorausfall wissen will, muss SPEC-239 lesen; „Zustand eindeutig"
  gilt nur dort.
- **Anker:** SPEC-119, „`IN_PROGRESS → VERIFIED`: Der gelesene Istzustand entspricht dem Sollzustand (SPEC-094)".
- **Verifizierbar:** nein.
- **Klasse:** Sonderregel nicht an allen Zustandsstellen nachgezogen.

### LOW-4 — Das Akzeptanzkriterium „Negative (Entzug ohne Zusatzwissen)" lässt den Erfolg des ersten Auftrags offen

- **Befund:** „Dann: ist die Zuordnung am ersten entzogen; am zweiten bleibt das Konto unverändert, und der Auftrag gilt
  nicht als erfolgreich." Der Satz sagt nicht, ob „der Auftrag" beide meint; die Spezifikation (SPEC-239 Nr. 2 d)) macht
  den ersten nur dann nicht erfolgreich, wenn ein `TOKENIZED`-Attribut im Sollzustand oder in `lastVerified` steht, was
  das „Gegeben" des Kriteriums für den ersten Auftrag nicht verlangt.
- **Anker:** [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), „Negative (Entzug ohne Zusatzwissen)".
- **Verifizierbar:** nein.
- **Klasse:** Kriterium bestimmt ein Ergebnis nicht für alle Fälle.

### INFO

- **INFO-1 — Zum Vorbehalt „w3 hat nicht gebaut und nicht reviewt":** Alle 911 Commits des Repos tragen dieselbe
  Autor-Identität; die Commits des Slice tragen keinen `Co-Authored-By`-Zusatz (die jüngeren tragen ihn). Der Klon der
  Maschine w3 entstand am 2026-12-01 um 08:16 UTC (Reflog: `clone`), nach den Commits des Slice (05:48 bis 06:07 UTC);
  keiner von ihnen ist hier entstanden, sie kamen mit `pull`. Das stützt den Vorbehalt für den Bau; wer sie anderswo
  schrieb und welche Rolle der Review- und der Nachschau-Lauf hatten, zeigt das Protokoll nicht. Beide Berichte nennen
  „die ausführende Session" und „ein Lauf" ohne Maschine.
- **INFO-2:** Der Slice ändert nur Markdown; der Beleg der Durchstich-Targets entfällt, und es wurde keiner gefahren.
- **INFO-3:** Die Pflichtfälle sind Szenarien der Spezifikation ohne Code; „geprüft" kann für sie bis zum Bau der
  Szenarien (`make pseudonymization-e2e-embedded` und Verwandte) nur heißen: gelesen und widerspruchsfrei.

## Negativbefunde

- Lastenheft: Diff und Stand geprüft; Kernfeldliste stimmt mit SPEC-452; Decken-Regel eingehalten; MEDIUM-2, LOW-4.
- Spezifikation: SPEC-239, SPEC-119, SPEC-210, SPEC-452, `TGT-CT-08`, Reichweite der Szenarien (001 bis 019 in SPEC-280)
  geprüft; keine ADR- und keine Slice-Kennung hinzugefügt; MEDIUM-1, LOW-3.
- `docs/plan/adr/`: [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 22 geprüft, Status
  `Proposed`, Aussage stimmt mit dem Lastenheft überein.
- `docs/user/`: Absatz und Nachschlagetabelle geprüft, ohne Befund.
- `docs/plan/planning/`: Moves rein, Register-Datei vorhanden; DoD 9, LOW-2.
- Nicht geprüft: die Familienabschnitte der Ziele (SPEC-146, SPEC-148, SPEC-220) auf Folgen der Rücknahme in d); das
  Zusammentreffen von Tresorausfall und nicht auswertbarer Policy; die Sicht (nicht geändert).

## Zählung und Urteil

HIGH 1, MEDIUM 2, LOW 4, INFO 3.

DoD: 4 bestätigt (1, 5, 7, 8), 4 teilweise (2, 3, 4, 6), 1 nicht bestätigt (9).

**DoD bestätigt: teilweise.** Das Gesamturteil hängt an HIGH-1: Der Slice wurde über ein „blockierend" der Nachschau
hinweg geschlossen, mit einer Regel, die nach den Berichten niemand außer der ausführenden Session gelesen hat. Die
Spec-Aussagen des Plans sind sonst gedeckt.

