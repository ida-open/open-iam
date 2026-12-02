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

- [ ] **(1) Messbericht je Regel:**
      `docs/plan/adr/belege/0014/solid-messung/README.md` <!-- d-check:ignore (zweiter Commit) -->
      führt je Kandidat Buchstabe,
      Befunde am Bestand, Verteilung, Schwelle für höchstens fünf Befunde, Laufzeit des Detekt-Laufs und Urteil
      (trennscharf, rauschig, nutzlos), belegt an gelesenen Fundstellen; Rohdaten liegen daneben.
- [ ] **(2) Empfehlung:** ein Regelsatz von höchstens zehn Regeln mit Schwellen aus dem Bestand, Zahl der neuen
      Ausnahmen, Gate-Laufzeit und ein Zielwert je Buchstabe; dazu, was Konsist und a-check für D, L, O tragen.
- [ ] **(3) Offene Entscheidungen des Menschen** stehen in §3 und §7 dieses Slice.

Dazu, ohne zu zählen:

- [ ] `make docs-check` und `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/`, kein Self-Review.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `docs/plan/adr/belege/0014/solid-messung/README.md` | neu | Bericht <!-- d-check:ignore (zweiter Commit) --> | [LH-FA-20](../../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln) |
| `docs/plan/adr/belege/0014/solid-messung/*.txt` | neu | Rohdaten, Befunde als `pfad:zeile:regel`, höchstens 1 MB |
| dieser Slice | update | Stand (§3) und offene Entscheidungen (§7) |

Messweise: `tools/repo/gradle.sh solid` mit einer Kopie der Konfiguration im Scratchpad (Prüfmenge wie
`make solid-check`: 86 Kotlin-Dateien); die Laufzeit des Detekt-Laufs allein mit dem Klassenpfad des Prüfers.
Test: keine; Beleg ist der Bericht samt Rohdaten.

**Stand:** *(wird mit dem Bericht gefüllt)*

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

*(wird bei Closure gefüllt)*

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Berührt ist die Default-Sub-Area `*` (`ALL`); nur Dokumente.

**Vorgelagert — offene Beobachtungen sichten:** kein Treffer für `solid-check`.

Alle berührten Sub-Areas GF.
