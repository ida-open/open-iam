# Verifikation slice-120: Folgepflicht und Schärft-Feld der ADR-0066 — 2026-12-03

**Vorbehalt:** gleiche Maschine, anderer Kontext: Der Bauer ist ein w3-Subagent, der Reviewer ein w3-Subagent und der
Verifier ein w3-Subagent, je in frischem Kontext (Baseline-Regelwerk `modul-08-agentenrollen.md`). Keine Aussage des
Bauers oder des Reviews ist ungeprüft übernommen.

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), den Plan (§1, §3,
§6), [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md),
[ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md),
[ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md) und die Spezifikation (Stellen unten). Kein zweites Review
des Diffs; der Report des Reviews (`docs/reviews/2026-12-03-slice-120.md`, `7bbfb464`) ist Eingabe, F-1 bis F-9 sind
einzeln nachgeprüft.

**Gegenstand:** Commits `1d04e9d3`, `52407e2e`, `b568b639` (Einarbeitung des Reviews), `2c295ba6` (Zeilenlänge), alle
auf `origin/main`. Reine ADR- und Plan-Änderung.
**Stand:** `2c295ba6`, zugleich `origin/main`. Arbeitsbaum detached außerhalb des Repos.
Anforderung: [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die zwei im Stand abgehakten DoD-Zeilen sind belegt. Die übrigen sieben sind offen und nicht abgehakt; das
ist der Stand vor der Closure, kein Verstoß. Keine DoD-Zeile hängt an der Annahme von
[ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md), keine sagt Ungebautes zu. Alle neun Review-Befunde
sind behoben; die Gegenprobe der Fundstellen deckt sich mit meiner eigenen. Kein HIGH, kein MEDIUM; zwei LOW
(Supersedes-Satz gegen die Konvention des Index, eine falsche Zahl in §6), drei INFO.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 2 | 3 |

## Findings

| # | Stufe | Pfad · Anker | Befund |
|---|---|---|---|
| F-1 | LOW | `docs/plan/adr/0066-…md` §Konsequenzen, Folgepflicht · „`Supersedes` trägt sie nur, wenn sie die ganze ADR ablöst“ | Der Satz entscheidet gegen den Wortlaut von drei Quellen: `docs/plan/adr/README.md` §Konventionen („Schärfungen entstehen als neue ADR mit `Supersedes ADR-NNNN`“), `AGENTS.md` §3.5 („Korrekturen entstehen als neue ADR mit `Supersedes ADR-NNNN`“) und `modul-04-adrs.md` („Was mehr ist als das, bleibt bei der Hard Rule: Folge-ADR mit `supersedes`“). Gedeckt ist er nur von dem Halbsatz „expliziter Verweis auf die abgelöste oder geschärfte Vorgängerin“ (`modul-04-adrs.md` §Hard Rule). Beide Lesarten sind vertretbar; die ADR wählt eine, ohne den Widerspruch zur Konvention des Index zu nennen. Kein Schaden, solange `Proposed`; bei Annahme gilt der Satz neben einer entgegenstehenden Konvention. Zuständig: Architect (Konvention im Index klären, siehe Frage 6). |
| F-2 | LOW | `docs/plan/planning/in-progress/slice-120-…md` §6 · „vier sind aufgenommen (SPEC-137, SPEC-451, SPEC-212 und die Nummern von SPEC-450)“ | Die Zahl stimmt mit keinem Bestand: `Schärft:` trägt sechs Stellen, die dieser Slice ergänzt (SPEC-450, SPEC-359, SPEC-125, SPEC-137, SPEC-451, SPEC-212), die Gegenprobe in §3 nennt dieselben sechs. SPEC-359 und SPEC-125 fehlen in der Aufzählung des Risikos. Der Ausgang „entfallen“ ist davon nicht berührt (die Gegenprobe trägt ihn), die Zahl ist falsch. |
| F-3 | INFO | `docs/plan/planning/in-progress/slice-120-…md` Kopf · „Berührte Spec-Stellen“ | Der Kopf zählt die `SPEC-*` des `Schärft:` auf, nicht `ARC-113` und `ARC-114`, die `Schärft:` ebenfalls trägt. Die Klammer sagt „zeigt auf“, ist also nicht vollständig. Kein Befund am Code; `kopf-des-plans-hinter-diff-und-dod` in leichter Form. |
| F-4 | INFO | `docs/plan/adr/0066-…md` §Konsequenzen · Satz zu Nr. 4 und 5; Plan §3 | Zwei Grenzfälle des Maßstabs „legt fest“, beide vertretbar, beide nicht mechanisch: (a) Die Qualifikation von [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 31 („entfernt keinen Wert“) hängt auch an Nr. 4 der ADR („kein Entfernen eines Werts“); der Satz lässt sie allein an Nr. 5 hängen und mit ihr entfallen. (b) `SPEC-359` Nr. 7 a) (Austritt trotz Validierung bei `defect`) bleibt mit Grund draußen, `SPEC-359` Nr. 8 (`runDate`) steht drin; die ADR nennt `defect` wie den Tag des Laufs als Änderung des Ports. Wer die Grenze anders zieht, kommt zu einer anderen Liste; ein Befund ist es nicht. |
| F-5 | INFO | `docs/plan/planning/in-progress/slice-120-…md` §6 · zwei Risiken mit „Ausgang: bei Closure“ | Keiner der drei Werte (eingetreten, entfallen, weiter offen). Der Planner setzt sie bei der Closure; das dritte Risiko ist mit SPEC-138, SPEC-453, SPEC-121 und den vier Stellen der Gegenprobe eingetreten. Nur benannt. |

## 1. DoD Zeile für Zeile

| # | Zeile | Haken im Stand | Verifikation | Beleg |
|---|---|---|---|---|
| 1 | Konsequenzen nennen die Folgepflicht gegenüber [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md) mit Nummern und sagen, was bei Annahme vor oder nach den beiden zu tun ist | [x] | bestätigt | [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) §Konsequenzen, Punkt „Folgepflicht gegenüber [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md)“: [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 1, 31; [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md) Nr. 2, 4, 8; „vor ihnen angenommen: trägt sie die Qualifikation“, „vorher angenommen: Folge-ADR, die die Vorgängerin mit diesen Nummern ausdrücklich nennt“. Die Nummern stimmen mit den Zeigern in [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) (Kontext, Z. 132 bis 135; Nr. 31, Z. 904) und [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md) (Z. 88 bis 91, Trigger zu Nr. 8) überein; beide ADRs sagen von ihrer Seite dasselbe („nur noch durch eine Folge-ADR“). Rand: F-1, F-4 |
| 2 | `Schärft:` stimmt mit den Stellen überein, die Nr. 1 bis Nr. 7 festlegen (Maßstab); Abgleich in der Closure-Notiz nennt je Stelle den Beleg | [ ] | nicht bestätigt, offen bis zur Closure | Die Zeile verlangt den Abgleich in der Closure-Notiz; §7 steht auf „offen bis zur Closure“. Der Sachstand ist belegt: Jede Stelle von `Schärft:` ist gegen den Text gelesen (Abschnitt 2 und 3 unten), und §3 trägt je Stelle Beleg und Begründung. Der Haken gehört nach der Closure-Notiz. Die Zeile ist an der Annahme von [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) nicht offen: Sie verlangt Übereinstimmung des `Proposed`-Texts mit der Spezifikation |
| 3 | ADR-Index bleibt stimmig | [x] | bestätigt | `docs/plan/adr/README.md` Zeile 0066: Titel, `Proposed`, Bezug ([LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle), [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel), [LH-RB-17](../../spec/lastenheft.md#lh-rb-17--sap-successfactors-schnittstelle)) wie im Kopf der ADR (eine Teilmenge der `LH-*`, wie bei anderen ADRs); `git diff --stat e3ad1744..origin/main -- docs/plan/adr` nennt allein `0066-…md` |
| 4 | `make gates` grün | [ ] | nicht bestätigt | Kein Gate-Lauf in dieser Verifikation (reiner Doku-Diff, Auftrag). Gefahren: `make docs-check-host`, 1085 Dateien, 0 Befunde. Der Nachweis `make gates` gehört dem Implementer zur Closure |
| 5 | Review durchgeführt, Report liegt vor | [ ] | nicht bestätigt (Haken fehlt), Beleg liegt vor | `docs/reviews/2026-12-03-slice-120.md` (`7bbfb464`), anderer Kontext; der Haken fehlt, die Einarbeitung (`b568b639`) ist erfolgt. Der Bauer setzt ihn |
| 6 | Closure-Notiz mit Steering-Loop-Lerneintrag | [ ] | nicht bestätigt | §7 „offen bis zur Closure“ |
| 7 | Beobachtungs-Register fortgeschrieben oder „keine angefallen“ | [ ] | nicht bestätigt | §7 offen; §8 nennt `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` (liegt, `state.md` vorhanden) |
| 8 | Jedes Risiko aus §6 trägt einen Ausgang | [ ] | nicht bestätigt | zwei von drei „bei Closure“ (F-5); F-2 für das dritte |
| 9 | Die drei Paarungen sind getragen — von der nächsten Welle-Closure | [ ] | nicht bestätigt, nicht Sache dieses Laufs | Die Zeile wartet auf die nächste Welle-Closure, Standardzeile der Slice-Vorlage |

**Annahme von [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md):** Keine DoD-Zeile hängt an ihr. §1
schließt die Annahme aus („hängt an der Entscheidung E1 des Menschen“); der Status ist in allen drei ADRs `Proposed`.
Die Zeilen bleiben nicht „offen bis zur Annahme“, sondern bis zur Closure.

**Ungebautes (`dod-sagt-ungebautes-zu`):** DoD gegen „Ausdrücklich NICHT“ in §1 (Annahme, Abschwächungen von
[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p), Wortlaut von
[ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und
[ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md), Spec-Befunde `slice-120` nicht — gemeint sind die
SuccessFactors-Stellen von `slice-102`) verglichen: keine Zeile sagt davon etwas zu. Der Plan führt keine Liste „Benannt
statt gebaut“. Die Klasse trifft nicht zu.

## 2. Review-Befunde F-1 bis F-9

| Befund | Behoben? | Beleg |
|---|---|---|
| F-1 (Gegenprobe, fünf Stellen) | ja | §3 trägt eine Gegenprobe mit Fundstellen-Liste. Meine eigene Suche (`successfactors`, `SF-E2E`, `personIdExternal`, ohne Groß-/Kleinschreibung, je Abschnitt zugeordnet) trifft in `spec/specification.md` und `spec/architecture.md` Abschnitte, von denen jeder steht in einer der drei Listen von §3 oder in der Historie. Nicht gefunden: eine Fundstelle ohne Zuordnung. Die fünf Stellen: SPEC-212 aufgenommen (Zeile SuccessFactors: Pflichtkonfiguration der Client-Bindung ist Nr. 2 der ADR, Ansichtsrecht auf `hiringNotCompleted` ihre Konsequenz). SPEC-365 Nr. 3 (`ownershipMarker = NONE`, „legt keine Personen an“) folgt aus Nr. 4, die ADR sagt nichts zum Eigentumsnachweis: stimmt. SPEC-363 Nr. 4 (Zeile SuccessFactors: Grundmenge nach SPEC-506 Nr. 3) verweist; Nr. 5 der ADR nennt die Grundmenge „für Lesen und Schreiben“: stimmt. SPEC-239 Nr. 2 d) verweist auf SPEC-225 Nr. 8 (in `Schärft:`) für die Folge des Tresors: stimmt. SPEC-359 Nr. 7 a): Der Austritt trotz Validierung ist eine Regel des Laufs, die ADR legt das Feld `defect` fest (SPEC-358): stimmt, F-4 b) |
| F-2 (Begründung SPEC-137 Nr. 10) | ja | §3: „allein ändern, nie löschen, nie aktivieren oder deaktivieren = Nr. 4 der ADR; ‚zuordnen‘ und das Anlegen eines fehlenden Satzes trägt [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a), nicht die ADR“. Gegen den Text der Zeile in SPEC-137 Nr. 10 gelesen: stimmt |
| F-3 (Kopf) | ja, mit Rest | Der Kopf nennt SPEC-450, SPEC-359, SPEC-125, SPEC-137, SPEC-451, SPEC-212; `ARC-113`, `ARC-114` fehlen (F-3 oben) |
| F-4 (DoD ohne Platzhalter, Maßstab) | ja | DoD Zeile 2: „Nr. 1 bis Nr. 7“, Maßstab „die Stelle sagt, was eine Nummer der ADR bestimmt; eine Stelle, die nur verweist, aufzählt oder folgert, zählt nicht“ |
| F-5 (Klammer) | ja | `Schärft:` trägt „`SPEC-125`](…) i) (4),“ mit einer schließenden Klammer |
| F-6 (Qualifikation von [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 1) | ja | „Entfallen die Ausnahmen aus Nr. 5, bleibt die Qualifikation von [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) Nr. 1 bestehen (sie beruht auf Nr. 4); die der übrigen Nummern beruht auf Nr. 5 und entfällt mit ihr.“ Rand: F-4 a) |
| F-7 (Supersedes-Satz) | ja, mit neuem Befund | Der Satz sagt: Folge-ADR nennt die Vorgängerin mit den Nummern ausdrücklich, löst nicht ab, `Supersedes` nur bei ganzer Ablösung, angenommene ADR wird nicht überschrieben. Mit `modul-04-adrs.md` stimmt er im Halbsatz „Verweis auf die abgelöste oder geschärfte Vorgängerin“ überein, nicht im Wortlaut „Folge-ADR mit `supersedes`“; mit dem Index und `AGENTS.md` §3.5 nicht im Wortlaut: F-1 oben |
| F-8 (`writtenFields`) | ja | `Schärft:`: „Nr. 1 Typ von `writtenFields`, Nr. 2 `runDate`, Nr. 3 Bedeutung von `writtenFields`“; SPEC-450 Z. 11053 (Typ in der Signatur von Nr. 1) und Z. 11217 (Bedeutung in Nr. 3) |
| F-9 („bei Closure“) | benannt | Siehe F-5; der Planner setzt die Ausgänge |

## 3. `Schärft:` Stelle für Stelle (eigene Lesung)

| Stelle | Sagt, was eine Nummer der ADR bestimmt? | Urteil |
|---|---|---|
| SPEC-505 bis SPEC-509 | Artefakte, Zugang, Felder, Kreislaufsperre, Testumgebung (Nr. 1, 2, 3, 6, 7) | ja |
| SPEC-358, SPEC-225 (Nr. 8), SPEC-452 | Port der Quelle mit `defect`; Ausnahme Lebenszyklus; Abbildung (Nr. 3, 5) | ja |
| SPEC-450 Nr. 1, 2, 3 | `writtenFields`, `runDate` (Konsequenz „Drei Stellen des Frameworks“) | ja |
| SPEC-359 Nr. 8 | „liest die Quelle erneut, mit dem `runDate` des Laufs“ | ja |
| SPEC-125 i) (4) | „Ziel `successfactors` … hindert in keinem Fall“ (Nr. 5) | ja |
| SPEC-137 Nr. 10, Zeile SuccessFactors | allein ändern, nie löschen, nie (de)aktivieren (Nr. 4); „zuordnen“ trägt [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) a) | ja, mit Rest nach F-2 des Reviews (behoben) |
| SPEC-451 Nr. 4 | Ausnahmen „gelten allein, wenn `targetType` `successfactors` ist“ (Nr. 5) | ja |
| SPEC-212, Zeile SuccessFactors | Pflichtkonfiguration „OAuth-Client an die technische Identität binden“ (Nr. 2), Ansichtsrecht (Konsequenz). Die Stelle trägt keine Nummer; die Tabellenzeile ist gemeint, die ADR sagt es | ja |
| ARC-113, ARC-114 | Quell-Adapter, Connector der Sicht; Richtung stimmt (ADR nennt `ARC-*`, die Sicht nennt keine ADR) | ja |

Nicht aufgenommen, gegen den Text gelesen: SPEC-231 (die Zone steht nirgends in der ADR), SPEC-138 Nr. 1 und Nr. 2
(Verweis auf SPEC-507 Nr. 4), SPEC-453 Nr. 2 (allgemeiner Vorbehalt der `targetType`, Nr. 5 setzt ihn voraus), SPEC-121
Nr. 5 a) (geschlossene Menge, das Ziel kommt dazu), SPEC-365 Nr. 3, SPEC-363 Nr. 4, SPEC-239 Nr. 2 d), SPEC-359 Nr. 7
a): Jede Begründung stimmt mit dem Text der Stelle und der ADR überein. Der Abschnitt „Aufzählung oder Verweis“
(SPEC-057, SPEC-113, SPEC-110, SPEC-150, SPEC-155, SPEC-234, SPEC-242, SPEC-279, SPEC-280, SPEC-307, SPEC-357, SPEC-141,
SPEC-500 und die Verfeinerungen zu [LH-FA-53](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle)
und [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel)) ist stichprobenweise
gelesen (SPEC-500 `SRC-CT-02` nennt den Fehler bei leerer Grundmenge mit Verweis auf SPEC-506 Nr. 3, die ADR legt ihn in
Nr. 5 fest; die Stelle verweist).

## 4. Hard Rule, Decken-Regel, Index, Referenz-Richtung

| Prüfpunkt | Ergebnis |
|---|---|
| Status | `**Status:** Proposed` in [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md), [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md) und [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md); Index führt `Proposed` |
| Umfang der vier Commits des Slice | `1d04e9d3`, `52407e2e`, `b568b639`: `docs/plan/adr/0066-…md` und der Slice; `2c295ba6`: allein der Slice; `7bbfb464`: allein der Review-Report. [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md), [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md), Index und `spec/` unberührt. `git diff --stat e3ad1744..origin/main -- docs/plan/adr spec` zeigt zusätzlich `spec/specification.md` und `spec/architecture.md`: Das sind Änderungen anderer Slices, nicht dieses |
| Berührung einer `Accepted`-ADR | nicht gefunden |
| Decken-Regel | Der Slice berührt `spec/` nicht; die ADR nennt `SPEC-*` und `ARC-*` aufwärts, die Spezifikation nennt in den SuccessFactors-Stellen weder ADR noch Slice |
| `Schärft:`, `Bezug:`, `Supersedes:` | `Bezug:` unverändert; `Schärft:` um sechs Einträge, jeder Link löst auf (`make docs-check-host` grün); ein `Supersedes:` trägt [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) nicht und braucht keines |
| Geschichte der ADR | Zeile 2026-12-03 „Nachzug, weiter Proposed“ nennt die Folgepflicht und alle sechs Stellen; Verweisspalte „—“ |
| Commit-Betreffzeilen | tragen [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) und [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md), keine `SPEC-*`/`ARC-*`-Kennung |

## 5. Plan §3 und Kopf

§3 führt allein „Gelesen und festgestellt“, die Dateitabelle nennt
[ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (update), Index (keine Änderung) und den Report. Der
Kopf stimmt mit dem Diff bis auf F-3 überein. Die Gegenprobe in §3 deckt sich mit der Suche des Verifiers; F-2 betrifft
die Zahl in §6.

## 6. Sensor

| Sensor | Ergebnis |
|---|---|
| `make docs-check-host` im Arbeitsbaum (Stand `2c295ba6`) | grün: 1085 Dateien, 0 Befunde (Zeilenlänge, gepinnte Werte, Referenzen) |
| `make gates` | nicht gefahren (reiner Doku-Diff, Auftrag); DoD Zeile 4 bleibt offen |
| Durchstich-Targets | nicht verlangt: Der Slice ändert keine Datei außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` und keine Nicht-Markdown-Datei |

## 7. Frage des Architects: Feld für die Qualifikation einzelner Nummern in der ADR-Vorlage?

Ein neues Pflichtfeld braucht die Vorlage nicht, und das vendored Template ist nicht von Hand zu ändern. Die
Qualifikation einzelner Nummern einer anderen ADR ist nach `modul-04-adrs.md` eine Schärfung (`Bezug:` mit Nummern,
ausdrücklicher Verweis auf die geschärfte Vorgängerin); das trägt der Text der Folgepflicht schon, und ein Feld gäbe nur
die Nummern ein zweites Mal wieder. Ein Träger ist trotzdem nötig, an anderer Stelle: der Widerspruch aus F-1 zwischen
dem Index (`Schärfungen … mit Supersedes`) und dem Satz „Supersedes nur bei ganzer Ablösung“. Vorschlag, Beobachtung
ohne Slice: unter der bestehenden `BEO-ALL/folgepflicht-einer-adr-ohne-traeger` die Frage festhalten, ob die Konvention
im `docs/plan/adr/README.md` eine zweite Zeile braucht („Qualifikation einzelner Nummern: Folge-ADR nennt Vorgängerin
und Nummern in `Bezug:`; `Supersedes` nur bei ganzer Ablösung“). Entschieden wird das bei der Annahme der Paket-ADRs,
nicht vorher; der Zähler der Beobachtung bleibt, der Verifier setzt keinen.

## 8. Negativbefund (was gesucht und nicht gefunden wurde)

| Gesucht | Ergebnis |
|---|---|
| Berührung einer `Accepted`-ADR im Diff des Slice | nicht gefunden |
| Wortlaut-Änderung an [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) oder [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md) durch den Slice | nicht gefunden |
| Fundstelle von `successfactors`, `SF-E2E`, `personIdExternal` in `spec/specification.md` und `spec/architecture.md` ohne Zuordnung in §3 | nicht gefunden |
| Stelle in `Schärft:`, die ihre Nummer der ADR nicht trägt | nicht gefunden |
| DoD-Zeile, die an der Annahme von [ADR-0066](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) hängt | nicht gefunden |
| DoD-Zeile, die Ungebautes zusagt (Vergleich mit „Ausdrücklich NICHT“) | nicht gefunden |
| Haken ohne Beleg (Zeilen 1 und 3) | nicht gefunden |
| Weitere Nummern von [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) oder [ADR-0026](../plan/adr/0026-lebenszyklus-der-identitaet.md), die für `successfactors` zu qualifizieren wären (Review geprüft, Nr. 9, 13, 20 und 5 bis 7) | nicht gefunden |
| `SPEC-*`/`ARC-*` in einer Commit-Betreffzeile des Slice | nicht gefunden |
| Spec-Dokument, das für diese Stellen eine ADR oder einen Slice nennt | nicht gefunden |
| Konjunktiv über verworfene Alternativen in den neuen Sätzen der ADR | nicht gefunden |

**DoD-Zeilen nicht bestätigt:** Zeilen 2 und 4 bis 9 (Zeilen 2, 6, 7, 8, 9 offen bis zur Closure; Zeile 4 nicht
gefahren; Zeile 5: Beleg liegt vor, Haken fehlt). Bestätigt: Zeilen 1 und 3.
