# Verifikationsbericht: slice-012-review-objektmodell-prozesse — 2026-11-30

**Rolle:** Verifier (DoD- und Entscheidungs-Konformität, Plan gegen Diff). Kein Review.

**Gegenstand:** nicht festgeschriebener Arbeitsbaum über `a6f6175` auf `main`: `git diff` (20 Dateien) und fünf
unversionierte Dateien (drei Berichte, `slice-018`, `slice-019`).

**Eingang:** Slice-Plan, die drei Berichte vom 2026-11-30, `AGENTS.md`, `harness/README.md`, `harness/conventions.md`
samt MR-004 und MR-005, Leitfaden Version 4, Baseline `v7.0.0`. Sensor-Belege des Implementers liegen im Repo nicht
vor; die Sensoren sind selbst gefahren.

**Freigaben laut Auftraggeber dieses Laufs** (im Gespräch, nicht von mir prüfbar): die vierte Prüffrage (ab `slice-013`
auch kritische Festlegungen), die Begrenzung für `slice-012` auf Zusagen des Lastenhefts, I-1 als HIGH, die
Festlegungen des Bearbeiters und die Behebung von N-1 bis N-7.

## Definition of Done

| DoD-Punkt | Ergebnis | Beleg |
|---|---|---|
| 1 je Anforderung Befund oder Negativbefund | bestätigt | Erster Bericht §„Je Kennung“: alle elf Anforderungen aus §Bezug; Folgelauf §„Je Kennung“ ebenso |
| 2 HIGH und MEDIUM behoben oder geführt | bestätigt, mit Grenze | Nachschau §„Stand der früheren Findings“; Textprüfung unten. Kein MEDIUM verschoben. Die Behebung von N-1 bis N-6 hat kein Reviewer gesehen (V-2); N-7 ist durch Bestätigung ohne Änderung erledigt und gehört so in §7 |
| 3 Bericht der Nachschau | bestätigt | `2026-11-30-slice-012-nachschau.md` |
| 4 `make gates` grün | bestätigt | selbst gefahren, Exit 0 (Abschnitt „Sensoren“) |
| 5 Review, Report liegt vor | bestätigt | erster Bericht und Folgelauf; die Trennung der Kontexte ist aus den Artefakten nicht nachweisbar |
| 6 Doku-Update `docs/user/` | **nicht bestätigt** | fünf Dateien nachgezogen, zwei beschriebene Verhalten fehlen (V-1) |
| 7 Closure-Notiz mit Lerneintrag | nicht erfüllt | §7: alle sechs Zeilen „offen bis zur Closure“ |
| 8 Beobachtungs-Register | nicht erfüllt | `observations/BEO-ALL/` führt keinen Beleg `slice-012` |
| 9 Risiken mit Ausgang | nicht erfüllt | beide Zeilen in §6 „bei Closure“ |
| 10 Drei Paarungen | nicht fällig | Repo mit Wellen: Träger ist die Welle-Closure |

## Stichprobe der als behoben gemeldeten Findings

| Finding | Im Text |
|---|---|
| H-1 | Lastenheft „Warten auf ein Ereignis“; `SPEC-462` Nr. 6 c) bis f); `REG-E2E-015` |
| H-2 | `SPEC-002`, `SPEC-255` Nr. 1 (`elementType`) und Nr. 3 b); `E2E-035` |
| H-3 | `SPEC-489`, `SPEC-004` f), `E2E-038`; Sicht Fehlermodell |
| H-4 | `SPEC-041` e), `SPEC-185` Anm. 2, `SEC-02`; Anwenderdoku zwei Stellen |
| H-5 | `SPEC-041` i), `SPEC-456` Nr. 1, `SPEC-044`, `SEC-02` |
| F2-H-1 | Lastenheft Typerweiterung c); `E2E-036` |
| I-1 | Lastenheft „Aufbewahrung“ und [`LH-QA-08`](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit); [`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation) Nr. 5; `SPEC-402` Nr. 3 f); `E2E-042` |
| N-1 | Lastenheft Voraussetzung gleicher Verbraucher; `SPEC-492` Nr. 3 g); `komposition.md` |
| N-2 | Lastenheft Installation mit Broker; `SPEC-492` Nr. 7, `SPEC-428` Nr. 3 e); `E2E-045` |
| N-3 | `SPEC-492` Nr. 3 d) und e), `SPEC-493`, `SPEC-128`; `E2E-044` |
| N-4 | `SPEC-462` Nr. 6 e), `SPEC-486` (`PROCESS_CLEANUP`), `SPEC-428` Nr. 3 h), `REG-E2E-015` |
| N-5 | `SPEC-386` Nr. 6 führt Korrelationskennung, Instanz und Merkmal; kein zweites „zuerst“ in `SPEC-462` Nr. 6 d) |
| N-6 | Lastenheft und `SPEC-462` Nr. 6 c): Grenze allein bei abweichenden Uhren und Aufbewahrungsfrist |
| N-7 | Lastenheft Korrelationskennung als UUID, unverändert |
| Sortierregel, Prozesskern | Zahlen numerisch, `REG-E2E-016`; Lastenheft und `SPEC-492` Nr. 3 g) |

Zwischen diesen Stellen ist kein Widerspruch gefunden. Die MEDIUM M-1 bis M-11 und F2-M-1 bis F2-M-18 sind an Port,
Abschnitt, Prüffall bzw. Sicht auffindbar; die Prüffälle sind je einmal definiert, ihr Inhalt ist nur stichprobenhaft
gelesen. N-8 bis N-10 und die übrigen LOW bleiben nach dem Leitfaden; `SPEC-454` Nr. 9 und
[`ADR-0021`](../plan/adr/0021-workflow-engine.md) führen die Ausnahme aus N-9 weiter.

## Plan §3 gegen den Diff

| Datei | In §3 | Stand |
|---|---|---|
| `spec/` (drei Dateien) | ja | Korrekturen; Historie und Kopfdaten nachgezogen |
| `docs/plan/adr/` (neun Dateien) | ja | alle `Proposed` |
| `docs/user/` (fünf Dateien) | ja | unvollständig (V-1) |
| `.harness/skills/reviewer.md`, Welle-Datei | ja, „Weitere Dateien“ | wie beschrieben |
| `slice-018` | ja | angelegt |
| `slice-019` | **nein** | im Diff, in §3 nicht genannt (nur die allgemeine Zeile „verschobene Befunde“, die nicht passt) |
| drei Berichte unter `docs/reviews/` | erster Bericht | Folgelauf und Nachschau folgen aus dem Leitfaden |

Kein Code, keine Testdatei, kein Wächter geändert, wie in §3 zugesagt.

## Befunde der Verifikation

### MEDIUM

- **V-1 — Anwenderdoku nicht vollständig nachgezogen (DoD 6).**
  - `docs/user/regelpakete.md` beschreibt `WAIT_FOR_EVENT`, die Frist und als einzige Uhren-Grenze die „nahe der
    Aktivierung“. Dass ein vor der Instanz verarbeitetes Ereignis zählt, ein früher entstandenes nicht, und die beiden
    neuen Grenzen (abweichende Uhren nahe dem auslösenden Ereignis, Aufbewahrungsfrist) fehlen (H-1, N-6).
  - Dieselbe Datei führt unter „Prüfen, was Regeln zu einer Änderung sagen“ die Fehler von `validate` und `evaluate`
    ohne `UNSUPPORTED_CONTRACT_VERSION`; `SPEC-456` Nr. 1 und Nr. 4 führen ihn seit diesem Slice.
  - Nebenbei, ohne DoD-Bezug: Die neue Aktion `process.read` und das Wiederaufnehmen von Neuberechnungsaufträgen nennt
    `docs/user/` nicht.
- **V-2 — Änderungen nach der Nachschau sind ungeprüft, darunter Zusagen des Lastenhefts.** Nach der Nachschau kamen
  die Sätze zu N-1, N-2, N-3, N-6 und zum Prozesskern ins Lastenheft und mit N-2 eine neue Mechanik (Merkmal des
  Brokers, Tabelle, `E2E-045`). `harness/README.md` §Safety verlangt für das Lastenheft „eine eigene, reviewte Änderung
  — nicht Nebenprodukt eines Slice“. Der Leitfaden verlangt keine weitere Nachschau; die Regel des Harness-Einstiegs
  ist damit für diese Sätze nicht belegt, und die Änderung ist Teil des Slice. Die inhaltlichen Entscheidungen sind
  laut Auftraggeber freigegeben; die Abweichung gehört entschieden und in §7.
- **V-3 — Der Plan widerspricht dem Gelieferten.**
  - §1 (und Welle §6) schließt „Neue Zusagen und Funktionen“ aus; geliefert sind neue Ports, die Zustellung im
    Prozess, die UUID-Form und weitere Zusagen. §1 ist unverändert, §3 sagt „Out-of-Scope wie §1“.
  - §3 sagt zum Lastenheft „`H-1`, `M-6`, `M-9`, `M-10`, `M-11`, `I-1`, `F2-H-1`; sonst keine geänderte Zusage“. Die
    Änderungen aus der Nachschau und der Satz zum Prozesskern stehen dort nicht; der Absatz „Nachschau“ nennt weder
    den Satz noch `slice-019`.

### LOW

- **V-4 — Freigaben sind nicht festgehalten.** I-1 steht im Bericht als INFO; dass es als HIGH gilt, sagt keine Datei.
  §3 führt „Festlegungen“, ohne ihre Freigabe zu vermerken.
- **V-5 — „ohne Netzwerk“ an einer weiteren Stelle.**
  [`LH-FA-09.a`](../../spec/specification.md#lh-fa-09a--framework-als-eingebundene-bibliothek) bindet den gewählten
  Persistenzadapter ein und ruft `evaluate`/`validate` „ohne Netzwerk“ auf; nach M-10 gilt das allein für den Kern.
  Die Stelle liegt im Gebiet; `SPEC-118` (X-1 der Nachschau) ist schon an `slice-017` verwiesen.

## Entscheidungs-Konformität

- Entscheidungen zu H-1, H-4, M-9, M-10, M-11, I-1, F2-H-1 und N-1 bis N-7: im Text wie in §3 beschrieben.
- Vierte Prüffrage: im Leitfaden mit „ab `slice-013`“, die Begrenzung für diesen Slice in §3; Welle §1 nachgezogen.
- Ende-Regeln des Leitfadens: ein Lauf, ein Folgelauf vor den Korrekturen, eine Nachschau; kein HIGH offen.
- ADRs: neun geändert, alle `Proposed` (`AGENTS.md` §3.5 nicht berührt); keine neue ADR, der Index bleibt.
- `AGENTS.md` §3.2, §3.3, §3.6: ohne Befund (kein Code, kein Move, keine Schwelle). §3.4: die hinzugefügten Zeilen in
  `spec/` nennen weder ADR noch Slice noch Welle. §3.7: ohne Befund in der Stichprobe.
- `harness/conventions.md`: MR-005 deckt das Spec-Review. MR-004: das Register ist zu den neuen Wegen nicht
  fortgeschrieben; `slice-018` führt die Bedrohungen in `open/` (Ausgang „offen“).
- Befunde außerhalb des Gebiets aus den drei Läufen sind LOW oder INFO; nach Ende-Regel 6 ist nichts einzutragen.

## Was zur Closure fehlt

1. V-1 beheben (oder DoD 6 begründet offen entscheiden); V-3 in §1 und §3 nachziehen; V-2 entscheiden.
2. §7 vollständig: was funktionierte, was anders ging (Folgelauf, Nachschau mit sieben MEDIUM, Änderungen danach),
   Steering-Loop-Eintrag (naheliegend: die vierte Prüffrage, liegt in `.harness/skills/reviewer.md` §Spec-Review),
   Register, Folge-Slices `slice-018` und `slice-019`, Risiken; dazu die Freigaben (V-4) und N-7.
3. Beobachtungs-Register, je Beobachtung ein Beleg `slice-012`, oder die begründete Antwort „keine“. Finding-Klassen
   der Berichte:
   - erster Lauf: Zugesagte Handlung ohne Port; Zustellreihenfolge ändert das fachliche Ergebnis; Merkmal der
     Deklaration fehlt in der kanonischen Form; Ablauf eines Schlüssels wirkt still nicht; Zugesagtes Audit eines
     Angriffs ohne Schreibweg; Zusage ohne Kriterium. In den Tabellen zusätzlich unter anderem: Geschlossene
     Klassifikation mit Lücken, Randfall der zweiten Sprache, Verweis auf fehlenden Vertrag, Weg ohne Adapter
     unbestimmt, Fachlicher Wert hängt an technischer Kennung, Freies Eingabefeld am Rand, Port trägt die Arbeit nicht
   - Folgelauf: Zusage ohne Kriterium (16); Spezifikation weist ab, was das Lastenheft zulässt; Diagramm widerspricht
     Verbraucherrollen; Sicht lässt eine benannte Grenze weg; Diagramm lässt Komponente weg
   - Nachschau: Zustellstand installationsweit aus der Sicht einer Instanz; Rückstau ohne Eingrenzung und Signal;
     Aufräumen ohne Auslöser; Zwei Sperren je „zuerst“; Unbestimmte Grenze schwächt Zusage; Neue Zusage ohne
     Entscheidung
   - Kandidat für den vorhandenen Eintrag `regel-verweist-auf-fehlende-zuordnung` (dann 2×): „Verweis auf fehlenden
     Vertrag“ (M-4). Die übrigen Einträge treffen nach den Titeln nicht.
4. Risiken aus §6, Vorschlag:
   - Gebiet zu groß: weiter offen. Der Folgelauf nennt als ungeprüft die Festlegungen (`SPEC-*`) des Gebiets gegen
     Prüffälle und nur nach Stichworten durchsuchte Testfallreihen; die vierte Prüffrage gilt für Festlegungen erst ab
     `slice-013`, und kein Slice in `open/` führt den Rest dieses Gebiets. Er braucht einen Träger.
   - Korrekturen erzeugen Fehler: eingetreten (N-1 bis N-6 entstanden an den Korrekturen); für die Behebungen danach
     ist nichts geprüft (V-2).
5. DoD-Häkchen; Commits mit Kennung; Inhalt vor dem reinen Move nach `done/` (`make slice-mv`), danach Welle-Link
   und Ruhe-Marker der Roadmap prüfen.

## Sensoren

- `make gates` vor Anlage dieses Berichts: Exit 0 (environment-check 5/5 und 11/11, `baseline-verify` OK, `pinsync` und
  `linelength` ohne Befund, d-check 159 Dateien, 0 Befunde).
- `make doc-trace`: Exit 0, 106 Anforderungen, 0 Waisen (advisory).
- `make baseline-verify` einzeln: Exit 0.
- Kein Gate prüft die fachlichen Aussagen; die Prüffälle der Spezifikation sind ohne Code nicht ausführbar.
