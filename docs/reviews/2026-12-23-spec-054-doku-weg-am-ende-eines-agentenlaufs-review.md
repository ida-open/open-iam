# Review-Report: SPEC-054, Doku-Weg am Ende eines Agentenlaufs — 2026-12-23

**Review-Art:** Spec-Review einer Klarstellung, vor dem Bau.

**Gegenstand:** SPEC-054, Absatz „Stufen vor dem Release“, samt Historie in `3aada0ece` (schon auf `main`),
`6cf21441c` und `f18fa9c09` (Zweig `plan-start`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:** Vorgabe des Operators laut Koordinator: Reine Doku-Stände verlangen kein `make gates` mehr.
[LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
`AGENTS.md` §3.6.

**Vorgehen:** Text gegen `.githooks/pre-push`, `.claude/hooks/stop-require-gates.sh`,
`tools/harness/record-gates.sh` und `working-tree-hash.sh` gelesen, Fälle daran hergeleitet. Nichts ausgeführt außer
dem Doku-Gate.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Der erste Satz sagt weiter, `make gates` sei „vor jeder Übernahme einer Änderung in den Hauptzweig Pflicht“. Der Doku-Weg steht erst darunter als „Grenze“ des Hooks. Nach dem Wortlaut verlangt also auch ein reiner Doku-Stand den Lauf | Vorgabe des Operators | SPEC-054, erster Satz | ja, Textvergleich | Regel und Ausnahme widersprechen sich |
| F-2 | MEDIUM | Am Ende eines Agentenlaufs fehlt die Basis, die der Push zuerst nimmt: der Stand von `main` auf dem Remote. Beispiel: Ein Doku-Zweig oder die Arbeitskopie von `main` holt Code, den ein anderer Arbeitsbaum geprüft hat. Gegenüber dem eigenen Nachweis ist dann Code geändert, und der Stop-Hook verlangt `make gates`, obwohl der Push desselben Stands nur das Doku-Gate braucht. Ohne eigenen Nachweis nennt der Text gar keinen Weg | SPEC-054, Weg beim Push | „Dieselbe Menge gilt am Ende …“ | ja, gestelltes Repo | Basis unvollständig |
| F-3 | LOW | „Liegt er nicht mehr vor, zählt beim Push der gestempelte HEAD“: Lief `make gates` mit einer nicht committeten Korrektur und wird diese verworfen, ist der gestempelte HEAD selbst nie geprüft. Ein Doku-Commit darauf brächte seinen Code durch, sobald der geprüfte Inhalt fehlt | „kein Code ungeprüft“ | „Geprüfter Inhalt ist …“ | ja, gestelltes Repo | Basis ungeprüft |
| F-4 | LOW | Nicht committete Änderungen erwähnt der Text am Laufende nicht. Heute blockiert ein neuer HEAD mit offenem Code; nach dem neuen Text geht er frei, wenn der HEAD nur Doku ändert. Das entspricht der heutigen Regel bei gleichem HEAD, gehört aber genannt | Stop-Hook, Kopf | wie F-2 | ja | Grenze nicht genannt |
| F-5 | INFO | Zwei Prüfungen in `make gates` lesen Markdown: `make stempel-check` die Liste der umgestellten Adapter in der Spezifikation, `make umzugsbilanz` die Tabellen „Fall → Ziel“ der Slice-Pläne. Auf dem Doku-Weg fallen Fehler dort erst beim nächsten `make gates` auf. Das gilt beim Push schon heute | `tools/repo/stempel.sh`, `umzugsbilanz.sh` | „diese Menge ist enger …“ | ja | Grenze nicht genannt |

## Wortlaut

**F-1**, erster Satz:

> Der Gate-Lauf ist jeder Lauf von `make gates`; er braucht weder Testumgebung noch Netz und ist vor jeder Übernahme
> einer Änderung in den Hauptzweig Pflicht, außer für einen reinen Doku-Stand nach dem Doku-Weg unten: Dort genügt
> `make docs-check-host`.

**F-2 und F-4**, statt „Dieselbe Menge gilt am Ende eines Agentenlaufs: … erst beim Push“:

> Dieselbe Menge gilt am Ende eines Agentenlaufs: Ein neuer HEAD braucht dort keinen neuen Lauf von `make gates`, wenn
> er gegenüber dem zuletzt grün geprüften Inhalt, dem gestempelten HEAD oder dem lokal bekannten Stand von `main` auf
> dem Remote allein solche Dateien ändert und keinen Dateimodus, Symlink oder Gitlink; liegt kein Nachweis vor, gilt
> allein der Stand von `main`. Eine der drei Basen genügt. Das Doku-Gate läuft dann erst beim Push. Nicht committete
> Änderungen hält am Laufende nichts auf; der Push verlangt einen sauberen Arbeitsbaum.

**F-3**, statt „liegt er nicht mehr vor, zählt beim Push der gestempelte HEAD“:

> liegt er nicht mehr vor, entfällt diese Basis beim Push

**F-5**, nach „in die Prüfungen eingehen“:

> `make stempel-check` und `make umzugsbilanz` lesen auch Markdown unter `spec/` und `docs/`; einen Fehler dort meldet
> auf dem Doku-Weg erst der nächste Lauf von `make gates`.

**Historie**, eigene neue Zeile, die beiden vorhandenen bleiben:

> Klargestellt: Ein reiner Doku-Stand braucht vor der Übernahme allein `make docs-check-host`; am Ende eines
> Agentenlaufs zählt auch der Stand von `main` auf dem Remote als Basis, und beim Push entfällt der gestempelte HEAD
> (SPEC-054)

## Antworten

- **Ohne ADR tragbar: ja.** Keine Schwelle sinkt und kein Gate entfällt. Für den geänderten Inhalt läuft das Doku-Gate,
  für den unveränderten Code gilt der frühere Lauf. Den Push-Weg gibt es seit slice-082, und keine ADR regelt ihn oder
  den Stop-Hook. Der Wortlaut zu F-1 zieht nur den Satz nach, den dieser Weg schon einschränkt.
- **Dateimenge: gleich.** Markdown unter `docs/` und `spec/` und in der Wurzel, dazu die Sperre für Modus, Symlink und
  Gitlink.
- **Basis:** Der geprüfte Inhalt ist richtig, auch bei einem Lauf vor dem Commit. Am Laufende fehlt eine Basis (F-2),
  beim Push ist der Ersatz unsicher (F-3).
- **Code ungeprüft:** Beim Push kommt außer im seltenen Fall F-3 keiner durch. Am Laufende geht nichts frei, was bei
  gleichem HEAD nicht schon heute frei ginge; das Netz bleibt der Push.
- **Historie: stimmt.** Die Zeile aus `3aada0ece` ist wortgleich wiederhergestellt, die Ergänzung hat eine eigene.

## Negativbefunde

- Der Umbruch des Absatzes in `3aada0ece` ändert außer den gemeinten Stellen keinen Satz.
- Decken-Regel eingehalten: keine ADR, kein Slice im Text.
- Der heutige Hook nimmt beim Push noch den gestempelten HEAD, und der Stop-Hook kennt keinen Doku-Weg. Das ist der
  Bau. Dazu gehören die Beschreibungen in `.claude/commands/implement-slice.md` und `close-welle.md`.

## Verdikt

**In Ordnung mit F-1 und F-2 vor dem Bau**; ohne sie erreicht der Text das Ziel des Operators nur teilweise. Kein
Befund ist HIGH, `3aada0ece` auf `main` muss nicht zurück. F-3 bis F-5 können im selben Zug mit.
