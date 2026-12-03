# Verifikation slice-089: Sicht der Zustände der Freigaben — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§1, §3, §6) und
die Zusagen von `SPEC-308` Nr. 2, `SPEC-423`, `SPEC-408`, `SPEC-356`, `SPEC-346` Nr. 5, `SPEC-357` Nr. 4 b) und
`SPEC-366` Nr. 8 mit [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) und
[LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte), nicht gegen den Diff; den
hat das [Review](2026-12-03-slice-089.md) getan.

**Vorbehalt:** Gleiche Maschine (open-iam-w1), anderer Kontext. Der Verifier hat weder gebaut noch reviewt. Keine
Aussage des Reviews ist ohne eigene Lesung der Spec-Stellen übernommen; gelesen sind `SPEC-346` Nr. 1 bis Nr. 5 g),
`SPEC-356` Nr. 1 bis Nr. 7, `SPEC-408` Nr. 1 bis Nr. 8, `SPEC-308` Nr. 1 und Nr. 2, `SPEC-423` Nr. 2 bis Nr. 4,
`SPEC-357` Nr. 4 und `SPEC-366` Nr. 8. Mermaid ist nicht gerendert (kein Renderer im Repo).

**Stand:** detached auf `origin/main` `44e566e1`, eigener Arbeitsbaum. Die Sicht (`spec/architecture.md`) ist seit
`88a253f4` unverändert; der Plan seit `44e566e1`.

## Läufe

| Lauf | Ergebnis |
|---|---|
| `make docs-check-host` | 915 Dateien, 0 Befunde |
| `make gates` | Exit 0 (84 s), `solid-check` 0 FAIL, `stempel-check` gültig, 28 von 30 Einheiten übernommen |
| `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg` | **entfallen**: Die Commits des Slice (`cea60146`, `88a253f4`, `979beedd`, `44e566e1`) ändern allein Markdown unter `spec/` und `docs/plan/planning/`, keine Datei außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` ohne Markdown-Endung; kein Beleg nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt |

## DoD-Zeilen

| Zeile | Urteil | Beleg |
|---|---|---|
| Rollen und Angebote: Diagramme `ARC-075`/`SPEC-308` Nr. 2, `ARC-109`/`SPEC-423` | **erfüllt** | Vier Kanten je Diagramm = Tabelle `SPEC-308` Nr. 2; `SPEC-423` Nr. 2 setzt „wie `SPEC-308` Nr. 2“; Prosa (Nr. 2 a), b), Nr. 3 c), Nr. 4, `SPEC-348` Nr. 12) trägt |
| Abbildung und Quelle: `ARC-096`/`SPEC-408`, `ARC-093`/`SPEC-356` | **erfüllt, mit F-1** | Zielkonfiguration: alle sieben Kanten gestützt (Tabelle Nr. 4; `DISABLE` Nr. 4 a); `TARGET_REMOVED`/`RESTORE` Nr. 8). Quelle: Kanten gestützt, aber Anfangskante fehlt, die die Spezifikation jetzt festlegt (F-1) |
| Zuordnung: `ARC-089`/`SPEC-346` Nr. 5 mit sechs Zuständen | **erfüllt** | Sechs Zustände, alle sechs Tabellenzeilen gezeichnet, vier `LAPSE`-Auslöser gegen Nr. 5 g), Nr. 7, Nr. 8 |
| `make gates` grün | **erfüllt** | siehe Läufe |
| Review durchgeführt, Report liegt vor | **erfüllt** | `docs/reviews/2026-12-03-slice-089.md`, 0 HIGH, 0 MEDIUM, 1 LOW, 6 INFO; Rollenwechsel nach Schritt 8 |
| Doku-Update in `docs/user/` | **offen** (Closure-Pflicht) | Kästchen nicht gesetzt; kein Diff unter `docs/user/` im Slice. Nicht Gegenstand dieser Bestätigung |
| Closure-Notiz, Beobachtungs-Register, Risiken §6, drei Paarungen | **offen** (Closure-Pflicht) | §7 trägt „offen bis zur Closure“; das Risiko aus §6 trägt noch keinen Ausgang |

Keine DoD-Zeile sagt zu, was „Ausdrücklich NICHT“ oder „Benannt statt gebaut“ ausschließt: Die DoD verlangt keine
Änderung der Spezifikation, keine Neuableitung, kein Diagramm darüber hinaus. Die Spezifikationsänderung `44e566e1`
liegt außerhalb der DoD und folgt Option A des Reviews (eigener Commit an `spec/specification.md`, kein Slice).

## Sicht gegen Spezifikation (Stichprobe je Diagramm, alle Kanten)

Die Sicht zeichnet nichts, was die Spezifikation nicht trägt.

* **Rolle:** `[*]→PENDING`, `APPLIED`, `REJECTED`, `WITHDRAWN` (nur `requestedBy`) = `SPEC-308` Nr. 2; „Rollenobjekt
  entsteht erst mit `APPLIED`“ = Nr. 2 b); „höchstens ein Vorschlag“ = Nr. 2 a).
* **Angebot:** identisch nach `SPEC-423` Nr. 2; `CREATE` wie nicht vorhanden, `UPDATE`/`DELETE` bisherige Definition
  = Nr. 4; Abweisung lässt `PENDING` = Nr. 3 c).
* **Zuordnung:** `REQUEST`, `APPROVE`, `REJECT`, `WITHDRAW` (nur Anfordernder, Nr. 5 d)), `EXPIRE` (`now` ≥ `dueAt`,
  Nr. 5 f)), `LAPSE` mit vier Auslösern. Die Aufnahme der Lücke 2 stimmt: Nr. 5 g) nennt jetzt als Auslöser der „anderen
  wirksamen Änderung“ die Änderung der Zuordnung des Principals oder der Zeile durch direkte Änderung (Nr. 4) oder
  Zustimmung zu einer anderen Anforderung (e)). Die Beschriftung der Kante („andere wirksame Änderung am Principal
  oder an der Zeile“) ist weiter gefasst als der Satz, aber nicht falsch (I-1).
* **Quelle:** Zielzustände von `approve`, `reject`, Rücknahme und `LAPSED` stehen jetzt ausdrücklich in Nr. 4 und Nr. 6;
  die vier Kanten stimmen. Die Spezifikation sagt außerdem „Ein Vorschlag entsteht in `PENDING`“: das Diagramm hat dafür
  keine Kante (F-1).
* **Zielkonfiguration:** `PROPOSE`, `APPROVE`, `REJECT`, `WITHDRAW` = Tabelle Nr. 4; `EXPIRED` aus `PENDING`
  über `DISABLE` nur für `AUTO_ADOPT` (Nr. 4 a)), über `TARGET_REMOVED` und `RESTORE` (Nr. 8; `SPEC-357` Nr. 4 b);
  `SPEC-366` Nr. 8). Die
  Kante `TARGET_REMOVED` ohne Einschränkung auf eine Art ist seit `44e566e1` wörtlich die Festlegung („jede offene
  Änderung der Zielkonfiguration dieses Ziels, gleich welcher Art“).

## Die drei in der Spezifikation geschlossenen Lücken (`44e566e1`)

| Lücke | Stelle nach Commit | Übereinstimmung mit der Sicht |
|---|---|---|
| Anfangszustand und Zielzustände einer Quellenänderung | `SPEC-356` Nr. 4: „entsteht in `PENDING`; `approve` … `APPROVED`, `reject` … `REJECTED`, Rücknahme … `WITHDRAWN`, Entfernen … `LAPSED`“ | Zielzustände stimmen; **Anfangskante fehlt in der Sicht (F-1)** |
| Auslöser „andere wirksame Änderung“ | `SPEC-346` Nr. 5 g) (Änderung der Zuordnung, direkt oder durch Zustimmung zu anderer Anforderung) | Kante vorhanden, Beschriftung allgemeiner (I-1) |
| Art bei `TARGET_REMOVED` | `SPEC-408` Nr. 8 und `SPEC-357` Nr. 4 b): jede offene Änderung, gleich welcher Art | Sicht stimmt wörtlich |

Die Spezifikationsänderung trägt in der Historie eine Zeile ohne ADR-, Slice- oder Wellen-Nennung. Die Aussage von
`SPEC-408` Nr. 8 und `SPEC-357` Nr. 4 b) ist in sich und gegen die Fundstellen (`SPEC-408` Nr. 4 a), `SPEC-366` Nr. 8,
Historie) widerspruchsfrei; `grep` der übrigen Stellen zu „offene Änderung“ findet keinen Satz, der die Art einschränkt.

## Pflichtfälle: Aufbau trägt das Orakel

* **GOV-E2E-017:** Aufbau nennt jetzt „Änderung der Zuordnung eines Principals der Anforderung zwischen Anforderung und
  Zustimmung, einmal direkt in einer Öffnung (`SPEC-347`), einmal durch die Zustimmung zu einer anderen Anforderung mit
  demselben Principal“; Orakel „die betroffene Anforderung ist `LAPSED`, Zustimmung `PRINCIPAL_REQUEST_STATE_INVALID`“.
  Beide Auslöser aus Nr. 5 g) sind im Aufbau, das Orakel gilt für beide. **Trägt.**
* **POL-E2E-053:** Aufbau „Ziel entfernen, je einmal mit offener Änderung der Abbildung und der Erstübernahme, und
  Restore mit offener Änderung“; Orakel `EXPIRED`. Beide Arten bei `TARGET_REMOVED` im Aufbau. **Trägt.**
* **QUE-E2E-014:** Aufbau „Ablehnen und Zurückziehen“; Orakel „nach Ablehnen `REJECTED`, nach Zurückziehen `WITHDRAWN`“.
  **Trägt** für die zwei Zustände. Offen bleibt, was keine Zusage des Slice ist: `APPROVED`, `LAPSED` (Entfernen der
  Quelle mit offenem Vorschlag) und „entsteht in `PENDING`“ haben kein Orakel (I-2).

## Review-Befunde

| Befund | Behandlung | Urteil |
|---|---|---|
| F-1 (LOW, Lücken ohne Träger) | Option A: die drei Lücken stehen in der Spezifikation (`44e566e1`), Plan §3 nennt sie als geschlossen, „ohne Träger-Slice“ | behandelt für Lücke 1 bis 3; Lücke 4 siehe F-2 |
| I-1 (Lücke 4 keine Lücke) | Plan §3 führt Punkt 4 unverändert („Keine Aussage der Spezifikation zu offenen Vorschlägen … bei Restore: keine Kante gezeichnet“) | **nicht behandelt**, F-2 |
| I-2 (Lücke 1 kleiner als beschrieben) | durch die Spezifikation erledigt (Nr. 4 trägt die Zielzustände); der Plan-Text nennt sie „nannte … nicht“ | erledigt |
| I-3 (Prosa „einer Handlung“) | unverändert; enger als `SPEC-408` Nr. 4, nicht falsch | akzeptiert |
| I-4 (Mermaid nicht gerendert) | unverändert; Gate rendert nicht | bleibt (I-3 unten) |
| I-5 (121 Zeichen, Plan „≤ 120“) | unverändert; Gate nimmt Zeilen mit einem Wort über der Grenze aus, `docs-check-host` grün | akzeptiert |
| I-6 (Reichweite der Stützen) | unverändert; Aussage richtig | akzeptiert |

## Sichtregeln und Plan-Kopf

* Hinzugefügte Zeilen der Sicht: 0 Treffer auf ADR, Slice, Welle, Commit-Hash; 0 auf `muss`, `darf nicht`, `soll`; alle
  neuen `SPEC-`/`ARC-`-Nennungen sind Links. Frische-Marker `Letzte Änderung: 2026-12-03`, keine Historie in der Sicht.
* Plan-Kopf gegen Diff: Bezug (fünf `LH-FA`), „Berührte Spec-Stellen“, „Stand der Umsetzung“ (Abschnitte,
  Reihenfolge) und
  „Gelesen wurden“ stimmen mit `88a253f4` und `44e566e1` überein. Commit-Message von `44e566e1`:
  nennt
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-52](../../spec/lastenheft.md#lh-fa-52--zugriffsangebote-zugriff-auf-einzelne-objekte),
  `slice-089`, keine `SPEC-`/`ARC-`-Kennung, endet mit der Attribution.

## Befunde

| ID | Klasse | Befund | Stelle |
|---|---|---|---|
| F-1 | LOW | **Die Sicht ist schmaler als die Spezifikation (Diagramm-Nachzug).** `SPEC-356` Nr. 4 legt seit `44e566e1` fest „Ein Vorschlag entsteht in `PENDING`“. Das Quellen-Diagramm hat keine Kante `[*] → PENDING`, die Prosa sagt es nicht (Rolle, Angebot, Zielkonfiguration und Zuordnung zeichnen ihre Anfangskante). Plan §3 hält „keine Anfangskante“ als Stand der Umsetzung, obwohl die Begründung (Lücke) entfallen ist. Kein falscher Inhalt, ein fehlender. Nachzug: Anfangskante `[*] → PENDING` (Vorschlag über `SourcePort.propose`) und ein Satz in der Prosa, dazu Plan §3 Quelle/Lücke 1; gehört zum Architect/Planner, nicht zum Verifier | `spec/architecture.md` · Diagramm `ARC-093`; Plan §3 Punkt „Quelle“ und Lücke 1 |
| F-2 | LOW | **Plan §3 führt Lücke 4 weiter, ohne Träger und ohne Ausgang.** Der Plan sagt „Lücke 1 bis 3 sind … geschlossen … der Plan führt sie nicht fort“ und lässt Punkt 4 („keine Aussage … bei Restore“) stehen. Das Review (I-1) hielt Punkt 4 für keine Lücke (eine Spezifikation, die einen Übergang nicht nennt, hat ihn nicht). Verifier liest dasselbe: `SPEC-366` Nr. 8 nennt für Quelle, Rolle und Angebot keinen aktiven Übergang bei Restore. Bei der Closure braucht der Punkt einen Ausgang (streichen mit Begründung); sonst entsteht dieselbe Klasse „Lücke ohne Träger“ ein viertes Mal | Plan §3, Lücke 4 |
| I-1 | INFO | Beschriftung der Kante `OPEN → LAPSED` „andere wirksame Änderung am Principal oder an der Zeile“ ist allgemeiner als `SPEC-346` Nr. 5 g) („allein die Änderung der Zuordnung“). Nicht falsch; ein Nachzug zusammen mit F-1 schärft sie | `spec/architecture.md` · Zuordnung |
| I-2 | INFO | Pflichtfall-Reichweite der Quellen-Zustände: `QUE-E2E-014` belegt `REJECTED` und `WITHDRAWN`; `LAPSED` beim Entfernen der Quelle mit offenem Vorschlag (`SPEC-356` Nr. 6, im Diagramm gezeichnet) hat in keinem Fall ein Orakel (`QUE-E2E-010` entfernt mit angehaltenem Lauf, nicht mit offenem Vorschlag). Vor diesem Slice schon so; keine Zusage der DoD | `spec/specification.md` · `QUE-E2E-010`, `QUE-E2E-014` |
| I-3 | INFO | Mermaid ist nicht gerendert; das Gate rendert nicht. Die Syntax entspricht den Vorgänger-Diagrammen (gleiche `init`-Zeile, Rahmen `BGBOX`, Beschriftungen mit einem Doppelpunkt). Neu gegenüber den Vorgängern: ein Diagramm ohne `[*]` (Quelle) und parallele Kanten desselben Paares (`OPEN → LAPSED`, `PENDING → EXPIRED`), beides in `stateDiagram-v2` gültig | `spec/architecture.md` · fünf Blöcke |
| I-4 | INFO | Die Spezifikationsänderung `44e566e1` hat kein eigenes Review. Lücke 3 entscheidet Verhalten (jede offene Änderung verfällt, nicht nur `AUTO_ADOPT`); im Repo steht dafür allein die Commit-Message und die Begründung im Satz („nichts bleibt, was sich freigeben ließe“), keine Entscheidung des Menschen als Beleg. Die Festlegung ist in sich schlüssig und mit `SPEC-408` Nr. 4 a) vereinbar | `spec/specification.md` · `SPEC-408` Nr. 8 |
| I-5 | INFO | Die DoD-Kästchen und §7 sind noch offen; die Closure-Pflichten (Doku-Update `docs/user/`, Notiz, Register, Ausgang des Risikos §6) folgen nach dieser Bestätigung und sind nicht Gegenstand von ihr | Plan §2, §7 |

## Negativbefunde (geprüft, ohne Befund)

| Gegenstand | Ergebnis |
|---|---|
| Kanten von Rolle und Angebot gegen `SPEC-308` Nr. 2 und `SPEC-423` Nr. 2 | geprüft, ohne Befund |
| Sieben Kanten der Zielkonfiguration gegen `SPEC-408` Nr. 2, 4, 5, 8; `SPEC-357` Nr. 4 b); `SPEC-366` Nr. 8 | geprüft, ohne Befund |
| Sechs Zustände und alle Tabellenzeilen der Zuordnung gegen `SPEC-346` Nr. 5, Endzustände endgültig | geprüft, ohne Befund |
| Zustandsmenge, vier Kanten der Quelle gegen `SPEC-356` Nr. 1, 4, 5, 6 | geprüft, ohne Befund (Anfangskante F-1) |
| „Jeder andere Übergang ist … `_STATE_INVALID`“ der Prosa (Rolle, Angebot, Zuordnung, Zielkonfiguration) | geprüft, ohne Befund |
| Widerspruch zwischen `44e566e1` und der übrigen Spezifikation (Suche „offene Änderung“, `TARGET_REMOVED`, `SOURCE_CHANGE`) | geprüft, ohne Befund |
| Decken-Regel der Sicht (`AGENTS.md` §3.4): ADR, Slice, Welle, Hash, Closure-Daten | geprüft, ohne Befund |
| Neue Anforderung unter einer `ARC-*` | geprüft, ohne Befund |
| Frische-Marker der Sicht | geprüft, ohne Befund |
| Spezifikation ohne ADR-/Slice-Verweis (auch Historie); Commit-Regeln (`LH-FA`, keine Struktur-ID) | geprüft, ohne Befund |
| Plan-Kopf gegen Diff | geprüft, ohne Befund |
| Verzeichnis `docs/user/`: nicht Gegenstand dieser Bestätigung | nicht geprüft (Closure-Pflicht) |
| Durchstich-Targets | entfallen (nur Markdown geändert), siehe Läufe |

## Verdikt

**DoD-Liefer-Punkte 1 bis 3, `make gates` und Review: erfüllt.** Sicht und Spezifikation stimmen überein; die Sicht
zeichnet nichts, was die Spezifikation nicht trägt. Kein HIGH, kein MEDIUM. Zwei LOW: F-1 ist ein Diagramm-Nachzug
(Anfangskante der Quelle), F-2 ein offener Punkt im Plan. Beide verhindern die Closure nicht, F-2 braucht bei ihr einen
Ausgang. Die übrigen DoD-Zeilen (Doku-Update, Notiz, Register, Risiko §6, Paarungen) sind Closure-Pflichten und offen.

Der Verifier hat nichts geändert; der Nachzug der Sicht liegt beim Planner/Architect.
