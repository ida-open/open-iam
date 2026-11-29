# Reviewer-Skill — open-iam

* Status: Accepted
* Bezug: AGENTS.md §3 „Harte Regeln", `harness/conventions.md` (MR-000)
* Gilt für: die Reviewer-Rolle (`.claude/agents/reviewer.md`); ein eigenes Make-Target dafür gibt es nicht

## Kontext-Eingang (Pflicht)

Was der Reviewer *immer* mitbringt, bevor er den Diff liest:

- Diff des PR
- `spec/lastenheft.md` (für referenzierte `LH-*`-IDs)
- `spec/architecture.md` (Vertrauensgrenzen, `ARC-*`)
- ADRs, deren ID im PR oder in der Commit-Message vorkommt, und aktive ADRs,
  deren `Schärft:` eine berührte `ARC-*` nennt
- Slices in `open/`, die eine berührte `ARC-*` nennen
- `AGENTS.md` §"Hard Rules"
- vorherige Findings am gleichen Modul (letzte ~5 PRs)

Ohne diesen Block sieht der Reviewer den Code, aber nicht *die Verträge, gegen
die er prüft*.

## Klassifikation

Jeder Anker HIGH/MEDIUM/LOW hat eine *konkrete* Liste — nicht generisch. INFO ist
bewusst kurz (Ergänzungs-Kanal, nicht Hauptkanal).

**HIGH** — eines der folgenden:
- ADR-Verstoß (Layer, Tool, Hard Rule)
- Sicherheits-Anti-Pattern (Injection, fehlende Auth-Prüfung) — es sei denn, eine
  aktive ADR akzeptiert genau diese Bedrohung an der berührten `ARC-*` und nennt
  sie im Kontext (Baseline-Regelwerk `modul-10-review-harness.md`
  §Finding-Kategorien)
- Korrektheitsfehler im *kritischen* Pfad (Schreibpfad über den autoritativen
  Writer, Autorisierung über die Policy-Ports, Audit, Provisionierungsauftrag)
- Suppression eines Gates (`@Suppress`, `@SuppressWarnings`) ohne ADR
- **Norm nur im Template-Kommentar** — eine Regel steht im `<!-- -->`-Block
  eines `.template.md` und nirgends sonst. Sie ist beim Adopter weg, sobald er
  die Kommentare entfernt. Kein Gate fängt das (siehe Baseline-Regelwerk
  `grundlagen-harness-dateien.md` §Template-Schichtung)
- **Kommentar trägt keine der Kommentar-Klassen** — ein Kommentar in Code, Config
  oder Skript beschreibt die verworfene Alternative („Ohne X wäre …"), einen
  abwesenden Text („früher stand hier …") oder bricht mitten im Satz ab, weil
  eine Teilersetzung den Rest stehen ließ. Kein Gate fängt das (siehe
  Baseline-Regelwerk `grundlagen-harness-dateien.md` §Was ein Kommentar trägt)
- **Zustandsfeld trägt Chronik** — eine `Stand`-/`Status`-Zelle (Roadmap,
  Beobachtungs-Register, Meilenstein) erzählt, wie der Zustand entstand, statt
  Zustand und Beleg als Anker zu nennen; oder ein Drift-Log protokolliert
  Schließungen und erreichte Meilensteine. Kein Gate fängt das (siehe
  Baseline-Regelwerk `grundlagen-harness-dateien.md` §Was ein Kommentar trägt,
  *Dieselbe Regel für Zustandsfelder*)
- **Decken-Regel verletzt** — ein Spec-Stratum nennt etwas außerhalb der
  Straten: das Lastenheft eine `SPEC-*`/`ARC-*`-Kennung, Spezifikation oder
  Sicht eine ADR, einen Slice, eine Welle oder einen Commit-Hash (auch in der
  Historie), eine Datei außerhalb von `spec/`. Das Doku-Gate fängt nur die
  Kennungsformen, nicht die umschriebene Nennung (AGENTS.md §3.4)
- **Anforderung am falschen Ort** — unter einer `SPEC-*` oder `ARC-*` steht
  eine neue Zusage („muss", „darf nicht"), die das Lastenheft nicht trägt: die
  Spezifikation erweitert statt zu präzisieren, die Sicht führt eigene
  Anforderungen (`modul-03-spec.md`)
- **Gate ohne ADR gelockert** — eine Schwelle, Linter-Regel oder
  Architekturregel wird gesenkt oder ausgenommen (AGENTS.md §3.6), oder eine
  `Accepted`-ADR wird inhaltlich überschrieben statt per Folge-ADR abgelöst
  (§3.5)
- **Host-Toolchain** — der Diff oder sein Bericht setzt einen lokalen JDK-,
  Gradle- oder Maven-Lauf voraus statt eines `make`-Targets (AGENTS.md §3.1)
- **`git mv` und Inhaltsänderung im selben Commit** (AGENTS.md §3.3)

**MEDIUM** — eines der folgenden:
- unklare Fehlerbehandlung am Rand des Spec-Bereichs
- fehlende Negativtests bei neuem öffentlichem Vertrag
- Wiederholung eines Musters, das schon zweimal LOW war
- im Plan- oder Design-Review: Schnitt berührt eine Vertrauensgrenze (`ARC-*`),
  und eine Bedrohung dort hat keinen Ausgang — `LH-*` mit Prüfung, ADR, Slice in
  `open/` oder Eintrag im Bedrohungsregister der Spezifikation (`harness/conventions/MR-004-bedrohungsregister.md`)

**LOW** — *mit Konventions-Anker* (ADR, Hard Rule, Linter-Regel, Eintrag im
Reviewer-Skill): stilistisch unschön ohne semantische Auswirkung, einmalige
Tippfehler, unbenutzte Imports.

**INFO** — Hinweis ohne erwartete Aktion (z. B. „diese Stelle hat ein passendes
ArchUnit-Pendant, das du nicht kennst").

> **Pflicht beim Ausfüllen (Modul 10 §Übungen):** Die HIGH-Liste muss mindestens
> *zwei* repo-spezifische Regeln nennen, die ein generischer Skill nicht abdeckt.
> Ist der Skill ohne sie, ist er noch nicht scharf genug — dann kommt bei einem
> Lauf auf einem realen Diff keines deiner Repo-HIGHs zur Anwendung.

## Was dieser Skill NICHT macht

- Keine Lösungsvorschläge („schreib das so") — Reviewer kategorisiert,
  Implementer entscheidet.
- Kein Refactoring-Vorschlag, der über den Diff hinausgeht.
- Keine Verifikation gegen DoD — das ist Verifier-Aufgabe (Modul 11).
- Keine Validation gegen reale Bedürfnisse — das ist Validator-Aufgabe.
- **Kein Stil-Polizist:** Formatierung oder Benennung ohne Konventions-Anker ist
  kein Finding.
- **Kein HIGH- oder MEDIUM-Finding ohne Failure-Szenario:** was sich nicht als
  konkretes Versagen erzählen lässt, wird nicht als HIGH oder MEDIUM gemeldet.

Wenn etwas auffällt, das in diese Kategorien gehört: ein INFO-Finding mit Verweis
auf die zuständige Rolle.

## Output-Schema

Jedes Finding:

- `kategorie`: HIGH | MEDIUM | LOW | INFO
- `quelle`: ADR-ID, `LH-*`-ID, Hard-Rule-Name oder „Maintainability"
- `pfad`: Datei · wörtliches, in der Datei eindeutig auffindbares Kurzzitat
  der Stelle als Anker; die Zeile darf als Lesehilfe dazu, ist aber nicht der Anker
- `befund`: 1–2 Sätze, beobachtbar, ohne Lösungsvorschlag
- `verifizierbar`: ja/nein — gibt es einen Gate-Lauf, der es bestätigen würde?
- `klasse`: stabile Kurz-Bezeichnung des Fehlermusters, z. B. „Tie-Break in
  sortierender Operation nicht dokumentiert" — speist den
  Steering-Loop-Zähler (siehe §Pflege)

Zusätzlich am Ende: eine Zeile „geprüft, ohne Befund" pro betrachtetem
Verzeichnis (Negativbefund-Zeile — sonst ist „keine Findings" nicht von „nicht
geprüft" unterscheidbar). Report-Gerüst für den ganzen Lauf:
`.harness/baseline/v7.0.0/templates/docs/reviews/review-report.template.md`, ein Report pro Lauf, Folgeläufe als
neue Datei statt Überschreibung.

## Pflege (Steering-Loop)

Bei dreimaligem Auftreten desselben Findings:

- ist die Kategorie noch richtig? → Klassifikation schärfen
- gibt es einen ADR/`AGENTS.md`-Eintrag, der das verhindert hätte?
  → Folge-ADR oder `AGENTS.md`-Update
- gibt es eine Fitness Function, die das prüfen würde? → Modul 13, Gate hinzufügen

Diese Skill-Datei wird **nicht** überschrieben, sondern versioniert
(ADR-Hard-Rule, Modul 4).
