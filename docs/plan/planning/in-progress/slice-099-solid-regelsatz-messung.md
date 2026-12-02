# Slice 099: Messung — Welche Detekt-Regeln trennen SOLID-Anzeichen am Bestand trennscharf?

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`.

**Welle:** ohne Welle — es gibt keine Closure-Bedingung, die von der DoD verschieden ist.

**Bezug:**
[LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)
(Durchsetzbare Architektur- und SOLID-Regeln),
[LH-QA-19](../../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
(prüfbare Ausnahmen und Durchsetzung),
[ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md) (SOLID und Architecture Fitness Functions).

**Berührte Spec-Stellen:** — (nur gelesen: `SPEC-077`, `SPEC-111`, `SPEC-121` Nr. 4, `SPEC-178` bis `SPEC-181`; der
Slice ändert keine).

**Verantwortlich:** open-iam-w2 (Agent), Zweig slice-099.

**Autor:** Implementer (open-iam-w2). **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der Mensch hat gefordert, SOLID stärker durchzusetzen („Detekt kann doch noch viel mehr“). Dieser Slice misst
am Bestand, welche Regeln von Detekt (und was Konsist und a-check) ein SOLID-Anzeichen mit wenigen echten Funden
anzeigen, und legt die Zahlen vor, auf denen der Architect mit dem Menschen den Regelsatz entscheidet.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Kein Eingriff in `tools/repo/solid/`, `repo.mk`, `spec/` und `.d-check.yml`** — Die Messung ändert das Gate nicht;
  was ein Gate prüft, entscheidet eine ADR (`AGENTS.md` §3.6), und ein Bericht ohne Entscheidung darf keinen Wert
  vorwegnehmen. Die Messläufe liegen in einer Kopie der Konfiguration außerhalb des Repos.
- **Die Änderung der Spezifikation (`SPEC-178` ff.) und die ADR** — schreibt der Architect nach der Messung; die
  Spezifikation steht im Rang über der ADR und gehört nicht in einen Messbericht.
- **Umbau der Funktionen, die eine strengere Schwelle träfe** — Folge von `slice-064` bzw. eines Folge-Slice nach der
  Entscheidung; die Messung zählt nur.
- **Ein neues Gate für Konsist- oder a-check-Regeln** — Der Bericht benennt, was sie leisten würden, und misst, wo es
  billig geht; bauen ist eine eigene Entscheidung.

## 2. Definition of Done

Drei Liefer-Punkte:

- [x] **(1) Messbericht je Regel:**
      `docs/plan/adr/belege/0014/solid-messung/README.md`
      führt je Kandidat Buchstabe,
      Befunde am Bestand, Verteilung, Schwelle für höchstens fünf Befunde, Laufzeit des Detekt-Laufs und Urteil
      (trennscharf, rauschig, nutzlos), belegt an gelesenen Fundstellen; Rohdaten liegen daneben.
- [x] **(2) Empfehlung:** ein Regelsatz von höchstens zehn Regeln mit Schwellen aus dem Bestand, Zahl der neuen
      Ausnahmen, Gate-Laufzeit und ein Zielwert je Buchstabe; dazu, was Konsist und a-check für D, L, O tragen.
- [x] **(3) Offene Entscheidungen des Menschen** stehen in §3 und §7 dieses Slice.

Dazu, ohne zu zählen:

- [x] `make docs-check` und `make gates` grün. Beleg: `make gates` auf `a7779e9` von w3 gefahren (Verifikation), die
      Messung ist dort enthalten; zusätzlich im Closure-Lauf grün.
- [x] Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review. **Mit Vorbehalt:** kein eigener Report zu
      diesem Slice, siehe §7.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/belege/0014/solid-messung/README.md` | neu | Messbericht und Empfehlung | [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) |
| `docs/plan/adr/belege/0014/solid-messung/*.txt` | neu | Rohdaten, Befunde als `pfad:zeile:regel`, höchstens 1 MB |
| dieser Slice | update | Stand (§3) und offene Entscheidungen (§7) |

Messweise: `tools/repo/gradle.sh solid` mit einer Kopie der Konfiguration im Scratchpad (Prüfmenge wie
`make solid-check`: 86 Kotlin-Dateien); die Laufzeit des Detekt-Laufs allein mit dem Klassenpfad des Prüfers.
Test: keine; Beleg ist der Bericht samt Rohdaten.

**Stand (2026-12-02):** Gemessen sind 69 Regeln der Messkonfiguration am Bestand (86 Kotlin-Dateien); der Bericht liegt
unter `docs/plan/adr/belege/0014/solid-messung/README.md`, Rohdaten daneben. Kurz: Bestand heute 8 Befunde in 7
Funktionen. Die Empfehlung (neun Regeln, `light`) bringt 8 neue Ausnahmen und 0,2 s; `make solid-check` liegt bei 9,7
bis 10,0 s und damit schon an der Grenze von 10 s aus slice-005. Typauflösung (+17,5 s Grundlast, 38 s Übersetzen)
sprengt sie. „Standard ohne Senkung“ (Alternative E) brächte 1113 Befunde und 164 Ausnahmen, von denen etwa 1000 keine
SOLID-Anzeichen sind. D, L und O trägt Detekt kaum: D liegt bei a-check, L und O haben im Bestand keinen Fund.
Konstruktor-Abhängigkeiten zählt ein Konsist-Stein billig. ktlint ist netzlos nicht messbar (kein Pin).

## 4. Trigger

**Start** (`next` → `in-progress`): Anspruch erteilt am 2026-12-02 (Forderung des Menschen); kein `slice-mv`.

**Rückführungen — vorab benennen:**

- `in-progress` → `open` (blockiert): Der Prüfer lässt sich nicht mit eigener Konfiguration fahren, ohne das Skript zu
  ändern — dann Wrapper im Scratchpad, andernfalls zurück.

## 5. Closure-Trigger

Bericht und Empfehlung liegen vor, der Architect hat die offenen Entscheidungen aus §7 mit dem Menschen getroffen oder
weitergegeben, Review und `make gates` grün.

## 6. Risiken und offene Punkte

- Eine Metrik bleibt ein Indikator, kein Beweis
  ([ADR-0014](../../adr/0014-solid-und-architecture-fitness-functions.md)); die Urteile „trennscharf“ gelten für
  diesen Bestand und diese Größe (86 Dateien) — **Ausgang:** weiter offen, im Bericht benannt.

## 7. Closure-Notiz

**Ergebnis.** Gemessen sind 69 Regeln am Bestand (86 Kotlin-Dateien, 8 Befunde heute). Empfohlen ist ein Satz von
neun Regeln mit 8 neuen Ausnahmen und 0,2 s Mehrlaufzeit; Typauflösung sprengt die Laufzeit. Die Entscheidung über den
Regelsatz fällt in
[ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) Nr. 5 und ist nicht Bedingung für
`done/`; die offenen Entscheidungen unten wandern dorthin.

**Belege:** [Verifikation](../../../reviews/2026-12-02-slice-099-verifikation.md),
[Review ADR-0076](../../../reviews/2026-12-02-adr-0076.md),
[Nachschau ADR-0076](../../../reviews/2026-12-02-adr-0076-nachschau.md).

**Vorbehalt zum Review (V-2).** Einen eigenen Review-Report zu diesem Slice gibt es nicht, weil er nur Doku und
Messdaten liefert. Den Review der ADR und seine Nachschau führte w3, eine andere Rolle als der Bauende; sie haben
die Zahlen des Messberichts gegen Rohdaten und Jar geprüft. Das Kästchen ist darauf gestützt gesetzt, nicht auf einen
Review des Slice selbst.

**Bekannte Grenzen.**

- V-1: Die Urteile zu `ComplexCondition`, `ReturnCount`, `ThrowsCount` und `TooManyFunctions` je Klasse stützen sich
  auf Zähldaten, nicht auf gelesene Fundstellen.
- V-3: Die Gate-Laufzeit von 9,7 bis 10,0 s ist nur eine Größenordnung; andere Rechner maßen 7,0 s und 8,3 s.

**Lerneintrag.** Ein Mess-Slice nennt Prüfmenge und Rechner im Bericht und legt die Prüfmenge vor der Messung fest;
die Messung wurde durch die Vorgabe des Menschen „Framework, nicht Test“ neu geschnitten.

**Risiken aus §6.** Metrik bleibt Indikator: *weiter offen*, Träger
[ADR-0076](../../adr/0076-solid-durchsetzen-mit-detekt-und-aufnahmeregel.md) und der Umsetzungs-Slice zu dieser ADR
(Kennung folgt, noch nicht angelegt).

**Validation:** n/a — interne Messung, kein Nutzerwert. **Beobachtungen:** keine Beobachtung angefallen.

**Offene Entscheidungen des Menschen** (der Architect legt sie mit ihm vor und schreibt danach Spezifikation und ADR):

1. **Regelsatz:** die neun Regeln der Empfehlung (vier des Gates plus `CognitiveComplexMethod` 19, `NestedBlockDepth` 3,
   `ComplexCondition` 3, `ComplexInterface` 6, `NotImplementedDeclaration`), nur ein Teil davon, oder Alternative E
   (Standard ohne Senkung, 164 Ausnahmen in `light`)?
2. **Schwellen:** die Werte der Empfehlung sind die höchsten mit höchstens fünf Befunden; strenger heißt mehr Ausnahmen
   (zyklomatisch 10: 31 Funde, `LongMethod` 40: 11 Funde).
3. **Neue Befunde:** die acht neuen Ausnahmen als befristete Ausnahmen genehmigen (Frist wie `slice-064`, 2027-03-31)
   oder die Funktionen umbauen (`slice-064` erweitern)?
4. **Rauschige Regeln** (`LargeClass` unter 600, `TooManyFunctions` je Klasse und Interface unter 11, `ReturnCount`):
   weglassen oder nur als Hinweis ausweisen? Das Gate kennt heute keinen Hinweis ohne Rotfärbung.
5. **Typauflösung:** ja oder nein? `LongParameterList` und andere gibt es nur mit ihr; sie kostet 38 s Übersetzen und
   17,5 s Analyse und braucht eine neue Grenze für die Laufzeit oder ein eigenes Ziel außerhalb von `make gates`.
6. **Gate-Laufzeit:** `make solid-check` hat bei 10 s keinen Spielraum; Grenze anheben oder Spielraum schaffen?
7. **D:** `ForbiddenImport` mit `includes` nein (das Gate lehnt `includes` ab, a-check trägt Importe schon)? Ein
   Konsist-Stein für konkrete Abhängigkeiten und Konstruktoren mit mindestens zehn Parametern bauen?
8. **ktlint:** Pin und Messung nachholen (braucht Netz und eine ADR zum Pin) oder verzichten?
9. **Zielwerte je Buchstabe** (Bericht §6) als Ziel festschreiben, oder nur als Beobachtung stehen lassen?

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Berührt ist die Default-Sub-Area `*` (`ALL`); nur Dokumente.

**Vorgelagert — offene Beobachtungen sichten:** kein Treffer für `solid-check`.

Alle berührten Sub-Areas GF.
