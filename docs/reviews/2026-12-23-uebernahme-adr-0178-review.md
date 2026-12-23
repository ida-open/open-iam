# Review-Report: Übernahme von ADR-0178 in Spezifikation, Sicht und slice-539 — 2026-12-23

**Review-Art:** Design — Übernahme gegen die angenommene Entscheidung, das Lastenheft und den Bauplan.

**Gegenstand:** `f7791afc0`, `421474a3d` und `8766ac9f5` auf dem Zweig `plan-start` (nicht auf `main`), gelesen aus den
Commits, nicht aus dem Arbeitsbaum.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [ADR-0178](../plan/adr/0178-typartefakt-der-stellvertretungen.md),
  [ADR-0173](../plan/adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md)
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-FA-58](../../spec/lastenheft.md#lh-fa-58--fachdomänenunabhängige-zugriffsentscheidung),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)
- SPEC-059 bis SPEC-061, SPEC-076, SPEC-085, SPEC-107, SPEC-108, SPEC-110, SPEC-253, SPEC-279, SPEC-428, SPEC-646,
  SPEC-648, SPEC-677, SPEC-679; ARC-063, ARC-215; slice-539 und slice-541, je §3
- `AGENTS.md`

**Vorgehen:** Die längeren Sätze des Entwurfs hat ein Skript im Text des Stands gesucht, die übrigen Stellen sind am
Diff gelesen. Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Betreiberdoku zählt die verwalteten Typen auf, für die eine `REJECT`-Regel unzulässig ist. Mit dem Bau kommt `decision_delegation` hinzu; die Dateitabelle in slice-539 nennt die Stelle nicht. Bis dahin ist die Aufzählung richtig. | SPEC-253 Nr. 10 d); Maintainability | `docs/user/regelpakete.md` · „für verwaltete Typen (`role`, `account`, `org_unit`, `access_offer`)“ | nein, Review | Aufzählung außerhalb der Spezifikation nicht im Bauplan |
| F-2 | INFO | `E2E-066` gilt für beide Läufe. D-1 bis D-3 fahren allein `make e2e-embedded`; keine Zelle nennt, wer den verteilten Lauf übernimmt. | SPEC-085 | slice-539 §3 · Spalte „Lauf“ | nein, Review | Lauf ohne Träger |

Beides blockiert nicht. Für F-1 genügt eine Zeile in §3 von slice-539, für F-2 ein Satz zum Träger des verteilten Laufs.

## Antworten auf die Prüffragen

- **Wortlaut gegen den Entwurf:** Jede Stelle des Entwurfs ist übernommen, ohne Abweichung in der Sache. Der ADR-Text
  selbst änderte sich allein im Annahme-Commit: Status, Vermerk zur Übernahme und Geschichte.
- **Folgestellen, die der Entwurf nicht nannte:** Alle sind nötig und richtig.
  - [`LH-FA-01.a`](../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung) Nr. 1
    nennt die Typmodule der Installation und musste das neue mit nennen.
  - SPEC-085 nimmt `E2E-066` in die verbindliche Zielabdeckung auf und lässt `E2E-065` aus, das erst mit
    [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) kommt.
  - SPEC-110 begrenzt seine Aussage zum BOM auf die eigene Matrix; sonst stünde das neue Artefakt in zwei BOMs.
  - Beide Zuordnungszeilen nennen den Fall, und `ARC-063` lautet in Tabelle und beiden Diagrammen gleich.
- **`PRV-CT-100`, SPEC-677 Nr. 7 c) und SPEC-679 Nr. 1:** kein Widerspruch. Nr. 7 c) begrenzt, wie oft ein Auftrag
  fragt; SPEC-679 Nr. 1 sagt, dass jede Bestandsaufnahme neu fragt. Der Teilfall trennt beides: Er enthält genau einen
  Auftrag mit zwei Versuchen, danach zwei Läufe. Eine Vorlage je Versuch und eine übersprungene Bestandsaufnahme werden
  je für sich rot. Die Zelle mit beiden Mutationen steht seit `1635cb9fe` in slice-541.
- **`restoreId`:** überall Text. Die Suche über das ganze Repository findet kein `restoreId` mit dem Typ UUID mehr. Die
  Form legt SPEC-428 Nr. 6 fest.
- **Zellen D-1 bis D-4:** Sie decken `E2E-066` und die Build-Regeln der ADR ab, bis auf den Lauf aus F-2, und jede
  genannte Mutation
  wird rot. D-4 prüft zusätzlich die verbotene Kante von `blf-decision` auf das Typartefakt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Übrige Aufzählungen von Typen, Typartefakten und Modulen in Spezifikation und Sicht | geprüft, ohne Befund; sie meinen allein die IAM-Module oder die erweiterbaren Typen |
| SPEC-060, SPEC-061, SPEC-076 | geprüft, ohne Befund; unverändert richtig, wie die ADR sagt |
| SPEC-110 zu `open-iam-provisioning`, Verweis auf SPEC-674 Nr. 2 | geprüft, ohne Befund |
| SPEC-677 Nr. 7 a), Verweis auf die Regel zum Wechsel des Zugangs in Nr. 4 | geprüft, ohne Befund |
| Decken-Regel in Spezifikation und Sicht, Historie | geprüft, ohne Befund |
| ADR-Index | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 (F-1) |
| INFO | 1 (F-2) |

**Finding-Klassen dieses Laufs:** Aufzählung außerhalb der Spezifikation nicht im Bauplan · Lauf ohne Träger

## Verdikt

**Vorlagereif für `main`.** Nichts blockiert; eine Nachschau ist nicht nötig.
