# Zweitlesen: slice-129 Lastenheft 0.98.0 bis 0.100.0 — 2026-12-04

**Zählung:** HIGH 0, MEDIUM 2, LOW 6, INFO 4.


**Review-Art:** Zweitlesen Lastenheft — Diff `origin/main...slice-129` von `spec/lastenheft.md` gegen die Freigabe des
Operators (Wortlaut, Plan §1 und §4), Decken-Regel, Versionsfolge, Prüfbarkeit (`v7.0.0` · `regelwerk/modul-03-spec.md`)
und Hard Rules. Nicht geprüft: DoD (Verifier). Der Report `docs/reviews/2026-12-04-slice-129.md` ist gegengelesen, nicht
übernommen.

**Gegenstand:** Worktree `/Development/open-iam-zweitlesen-129`, detached, `origin/slice-129` @ `9c687519`; Lastenheft-
Commits `7bd8ee8e`/`46582ff5` (0.98.0), `6d5de2fc` (0.99.0), `5f5e37d9` (0.100.0).

**Skill:** `.harness/skills/reviewer.md` @ Version 10
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-04

**Eingangs-Kontext:**

- Plan `slice-129` (§1 bis §4, §6); Freigabe des Operators im Wortlaut der Beauftragung ((a) Option 1, (b) Option 1 mit
  N in der Spec, keine Summen-Obergrenze, (c) Option 2 mit 1 % und Gegenprobe)
- `[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)` f) und n),
  `[LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)` a) und Negative,
  `[LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)`,
  `[LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance)`, Glossar „Audit der Installation“, Historie
- `spec/specification.md` (`ISSUER_TENANT_REJECTED`) nur als Gegenprobe der Folge
- `AGENTS.md` (Hard Rules, §3.4 Decken-Regel)

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der Satz „erfasst das Audit der Installation die Abweisung ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f))“ steht unverändert und sagt je Abweisung ein Ereignis; die Negative derselben Anforderung und [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) sagen jetzt „bis zur Zahl einzeln, darüber Sammelereignis“. Zwei Lesarten in derselben Anforderung: Wer nach a) baut, schreibt ein Ereignis je Abweisung und bricht die Obergrenze, wer nach der Negative baut, hält sie. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) (Vergleich mit [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f)) | `spec/lastenheft.md` · „erfasst das Audit der Installation die Abweisung ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f))“ | nein — kein Gate liest das; ein Doku-Review des Absatzes | Folgestelle der Zusage nicht nachgezogen |
| F-2 | MEDIUM | Die neue Zusage (Obergrenze, Sammelereignis, Zähler) hat kein Akzeptanzkriterium: Die Negative nennt sie nur im „Dann“-Satz; es fehlt ein Fall mit mehr Abweisungen als die festgelegte Zahl (Boundary: letzte einzelne, erste im Sammelereignis; Anzahl und Zeitbereich; Zähler stimmt mit allen Abweisungen überein) und eine Messmethode für den Zähler. Ohne Fall kann ein stiller Verlust der Zählung oder ein falscher Schnitt bei N unbemerkt bleiben. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Akzeptanzkriterium (Boundary, Negative); [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) | `spec/lastenheft.md` · „Jede Abweisung am Aussteller“ bzw. „je Aussteller und Zeitfenster bis zur festgelegten Zahl einzeln, darüber als Sammelereignis“ ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Negative) | nein | Zusage ohne Prüffall am Rand |
| F-3 | LOW | „je Aussteller und Zeitfenster“ gilt in einem Satz für Abweisungen am Aussteller und für abgewiesene Aktionen der Mandantenverwaltung; offen ist, ob beide einen Zähler teilen (N insgesamt) oder je Weg einen (bis 2N), und was der Aussteller einer Aktion der Mandantenverwaltung ist, wenn der Aufrufer keinen nennt. Die Freigabe („Schlüssel ist der Aussteller“) lässt beides zu; die Wahl braucht die Spezifikation oder den Operator. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) | `spec/lastenheft.md` · „stehen je Aussteller und Zeitfenster bis zu einer festgelegten Zahl einzeln im Audit der Installation“ | nein | Reichweite einer Obergrenze offen |
| F-4 | LOW | Der Satz sagt nicht, wann das Sammelereignis entsteht (je weitere Abweisung oder am Ende des Fensters) und was gilt, wenn es nicht erfasst werden kann; [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) greift nur „für eine abgewiesene Operation“ mit verlangtem Ereignis. Bei append-only-Audit ist „ein Sammelereignis mit Anzahl“ entweder verspätet oder mehrfach. Die Lesart „n) bleibt unberührt“ ist eine Auslegung, die Freigabe trägt sie nicht. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n); Glossar „Audit-Trail“ (append-only) | `spec/lastenheft.md` · „jede weitere Abweisung im Fenster erfasst ein Sammelereignis je Aussteller und Fenster“ | nein | Zeitpunkt und Ausfall einer Sammelerfassung offen |
| F-5 | LOW | „ein Zähler als Metrik zählt die Abweisungen“ — ob alle (auch die einzeln erfassten) oder nur die darüber, und je was (Aussteller, Weg), steht nicht da; „alle“ ist die natürliche Lesart, aber nicht ausgeschrieben. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) | `spec/lastenheft.md` · „Zähler als Metrik zählt die Abweisungen“ | nein | Reichweite eines Zählers offen |
| F-6 | LOW | Die Aufzählung der Ereignisse der Installation in f) („Ausgenommen sind die Ereignisse der Installation: …“) nennt das Sammelereignis nicht; der neue Satz sagt nicht, in welchem Audit es steht. Nur das Glossar sagt es. Nach dem ersten Satz von f) („Jedes Audit-Ereignis gehört genau einem Mandanten“) wäre ein Ereignis je Aussteller, das mehrere Mandanten umfasst, ohne Glossar nicht zuordenbar. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) | `spec/lastenheft.md` · „Abweisungen am Aussteller ([LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a)) und das Entfernen der Audit-Ereignisse eines gelöschten Mandanten“ | nein | Vollständige Zuordnung der Ausnahmeliste |
| F-7 | LOW | Das Glossar trägt vor dem letzten Glied zwei „und“ („…, und zu den Abweisungen oberhalb … als Sammelereignis, und zum Entfernen …“); die Aufzählung schließt beim ersten „und“, das zweite hängt an. Zugleich steht „zu Abweisungen, weil ein Aussteller … nicht gilt“ schon in der Liste; das Sammelereignis ist ein zusätzliches Glied, kein Ersatz. Inhalt unberührt. | Maintainability | `spec/lastenheft.md` · „als Sammelereignis, und zum Entfernen der Audit-Ereignisse“ | nein | Aufzählung mit doppeltem „und“ |
| F-8 | LOW | Plan §1 („Lastenheft (Draft 0.93.0)“) und §4 („Stand 0.93.0“) nennen einen Versionsstand, den der Kopf (0.100.0) längst überholt hat; §3 nennt „ADR 0088 zur Obergrenze“, vergeben ist 0088 an eine andere Entscheidung. Zustandsangabe im Plan unaufgelöst. | AGENTS.md §3.7 (Zustandsfelder); Wiederholung eines LOW aus dem Report vom 2026-12-03 | `docs/plan/planning/in-progress/slice-129-…` · „Stand 0.93.0“ | nein | Versionsstand im Plan veraltet |
| F-9 | INFO (bestätigt, Rolle Spec-Folge) | Die Spezifikation widerspricht oberhalb der Zahl dem Lastenheft (`ISSUER_TENANT_REJECTED` je Abweisung; die Liste der Ereignisarten ist „abschließend“); ein Träger für die Spec-Folge zu (b) fehlt: `slice-028` ist in `done/`, ein Slice in `open/` oder `next/` nennt sie nicht, und die im Plan reservierten Nummern (ADR 0088) sind vergeben. Ich stufe nicht höher als der Vorgänger-Report (dort MEDIUM, außerhalb des Lastenhefts); Lastenheft sticht, kein Defekt dieser Änderung — aber ohne Träger geht die Folge verloren. | Source Precedence; `v7.0.0` · `regelwerk/modul-04-adrs.md` §Hard Rule für Accepted-ADRs | `spec/specification.md` · „ISSUER_TENANT_REJECTED“ (Z. 1947, 2348) | nein | Spec-Folge ohne Träger |
| F-10 | INFO | Die Gegenprobe von [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) nennt nur den Extremfall („jede Anfrage schnell scheitert“) wörtlich nach Freigabe; eine Gegenprobe an der Grenze (Fehlerrate 1 % bzw. knapp darunter) fehlt wie bei den Zielwerten. Eine Erweiterung ist eine Zusage mehr und wäre vom Operator freizugeben; die Spec kann den Fall tragen. | [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance) | `spec/lastenheft.md` · „Ein Lauf, in dem jede Anfrage schnell scheitert, lässt das Gate fehlschlagen.“ | nein | Gegenprobe ohne Grenzfall |
| F-11 | INFO | Die Änderung zu (a) schreibt in der Ausnahmeliste auch die vorhandenen Glieder um (Wegfall zweier „und“ vor „die Fortsetzung“ bzw. „die Ausführung“). Nur Zeichensetzung, kein Inhalt; die Klausel selbst ist wörtlich die Option 1. | [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) | `spec/lastenheft.md` · „die Ausführung fälliger Hintergrundarbeit des Kerns … ; und die Erfassung einer Abweisung am Aussteller“ | nein | Umformung bestehender Glieder |
| F-12 | INFO | `make docs-check-host` ist im Wegwerf-Worktree nicht lauffähig: `environment-check` meldet `d-check` fehlend (`make: *** … Error 1`). Zeilenlänge der neuen Fließtextzeilen von Hand geprüft (≤120; die Tabellenzeilen von Glossar und Historie sind länger wie ihre Vorgänger). Die grüne Docs-Prüfung ist damit nicht von mir belegt. | `SPEC-286` (Zeilenlänge) | `spec/lastenheft.md` · Glossar und Historie 0.98.0 bis 0.100.0 | ja — `make docs-check-host` mit eingerichtetem d-check | Gate im Zweitlese-Worktree nicht fahrbar |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| (1) Wortlaut (a): Klausel der Ausnahmeliste | geprüft, ohne Befund — wortgleich mit Option 1, keine Erweiterung |
| (1) Wortlaut (b): Obergrenze, Sammelereignis mit Anzahl und Zeitbereich, Zähler, je Aussteller und Fenster | geprüft, ohne Befund — jedes Glied der Freigabe da; keine Zahl (N, Fenster) im Lastenheft („festgelegte Zahl“, Muster 0.95.0); keine Summen-Obergrenze |
| (1) Wortlaut (c): Anforderung und Gegenprobe | geprüft, ohne Befund — beide Sätze wortgleich mit Option 2; Zahl 1 % ist die des Operators; „Versionskonflikt zählt als Fehler“ steht bereits im Satz zu den Perzentilen |
| (2) Decken-Regel | geprüft, ohne Befund — hinzugefügte Zeilen nennen keine `SPEC-*`, `ARC-*`, ADR, Slice, Welle, Commit; auch Historie 0.98.0 bis 0.100.0 nicht |
| (3) Kopf und Historie | geprüft, ohne Befund — Kopf 0.100.0 und 2026-12-04; Folge 0.97.0 (Hauptzweig) → 0.98.0 → 0.99.0 → 0.100.0, je Zeile mit Datum, Änderung, Kennungen, Spalte `—`; je Bump ein Commit |
| (4) „je Aussteller“ für die Abweisung am Aussteller; Ort der Klausel in [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) | geprüft, ohne Befund für den Weg „Aussteller“; Ort trägt (Regel einmal in f), Verweis aus [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) Negative); Restpunkte siehe F-3 bis F-6 |
| (4) [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) n) bzw. [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) n) | geprüft; Wortlaut von n) unberührt; Reichweite oberhalb der Zahl siehe F-4 |
| (6) Querverweise und Anker | geprüft, ohne Befund — `#glossar-audit-installation` und Verweise auf [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f), [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) lösen auf |
| (6) LH-QA zu Last ([LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung), [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) u. a. „im Lastprofil von [LH-QA-05](../../spec/lastenheft.md#lh-qa-05--api-performance)“) | geprüft, ohne Befund — sie nehmen das Lastprofil, nicht die Fehlerrate-Grenze; kein Widerspruch ([LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) Fehler als Messgröße) |
| (7) Zeilenlänge | geprüft, ohne Befund (siehe F-12) |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 6 |
| INFO | 4 |

**Finding-Klassen dieses Laufs:** Folgestelle der Zusage nicht nachgezogen · Zusage ohne Prüffall am Rand · Reichweite
einer Obergrenze offen · Zeitpunkt und Ausfall einer Sammelerfassung offen · Reichweite eines Zählers offen ·
Vollständige
Zuordnung der Ausnahmeliste · Aufzählung mit doppeltem „und“ · Versionsstand im Plan veraltet · Spec-Folge ohne Träger ·
Gegenprobe ohne Grenzfall

## Verdikt

**Merge-blockierend:** ja für F-1 (eine Zeile; ändert keinen Operator-Entscheid, zieht die Folgestelle nach). F-2 ist
eine Zusage mehr (Prüffall) und braucht die Entscheidung des Operators, ob das Lastenheft den Fall trägt oder die
Spezifikation; bis dahin gilt MEDIUM offen. HIGH: keine.

**Übergabe:** F-1 und F-2 an den Implementer bzw. den Operator; F-3 bis F-6 sind Fragen an den Operator oder Aufträge
der
Spec-Folge (kein Eingriff ohne neue Freigabe); F-8 an den Planer. Die Finding-Klassen gehen in die Closure §7. Der
Report
ist Lauf-Beleg und ersetzt keine Verifikation.

