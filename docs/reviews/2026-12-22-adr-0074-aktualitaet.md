# Review-Report: ADR-0074, Aktualität am heutigen Bestand — 2026-12-22

**Review-Art:** Design — die vorgelegte Fassung von
[ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) (Proposed) gegen Spezifikation,
angenommene ADRs, die Konfiguration und den Quelltext des Repositories.

**Gegenstand:** `docs/plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md` mit `belege/0074/` am Stand
`b63020241`; Spezifikation, `.a-check.yml` und Skripte sind bis `b049d1788` unverändert.

**Skill:** `.harness/skills/reviewer.md` @ `8ed8d0aff` · <!-- d-check:ignore (Skill-Pfad als Kennung) -->
**Modell:** `claude-opus-5-6` · **Datum:** 2026-12-22

**Grenze dieses Laufs:** Der Lauf stammt vom Architect, der die ADR danach überarbeitet hat. Er ist kein unabhängiges
Review. Das gemeinsame Review von ADR und Spezifikationsentwurf steht aus.

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) (Proposed) mit Belegen,
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md),
  [ADR-0021](../plan/adr/0021-workflow-engine.md)
- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- SPEC-057, SPEC-076, SPEC-080, SPEC-082, SPEC-113, SPEC-253, SPEC-254, SPEC-279
- `.a-check.yml`, `a-check.mk` (v0.26.0), Beispiele und Skripte des Architekturchecks, Release-Notes von a-check
- `AGENTS.md` (Hard Rules)

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Die Spalten sind gespiegelt; bei Abweichung gilt der
Skill bzw. `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die ADR setzt den Schalter für Zeichenketten an jeden Eintrag unter `constructs`. SPEC-076 i) verlangt für `ARCH-NEG-43` den Fund der Literale `"sslfactory"` und `"socketFactory"`; mit dem Schalter gibt es dort keinen Befund. | SPEC-076 i), SPEC-082 | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 a) · „an jedem Eintrag unter `constructs`“ | ja — Proben `literal-ohne`, `literal-mit` | Regel hebt eine andere Festlegung auf |
| F-2 | MEDIUM | Die Nummern 20 und 21 der neuen Beispiele sind vergeben; der Bestand führt 41 Beispiele, die ADR rechnet mit 19. | [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 2 | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 6 · „**20** (neu)“ | ja — `make architecture-fixtures` | Aussage zum Bestand veraltet |
| F-3 | MEDIUM | #22 und #24 stehen als nicht geliefert; der Pin v0.26.0 liefert beide. | [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) §Re-Evaluierungs-Trigger | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 4 | ja — Release-Notes v0.26.0 | Aussage zum Werkzeug veraltet |
| F-4 | MEDIUM | Die ADR sagt, der Scan enthalte keine Java-Quelle; Kern, Domain-Modell und Persistenz führen welche. Ihr Trigger „eine Java-Quelle in den Scan kommt“ ist damit bei der Vorlage schon eingetreten. | Modul 4, Re-Evaluierungs-Trigger | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 a), §Re-Evaluierungs-Trigger | ja — Dateiliste | Trigger bei Vorlage schon eingetreten |
| F-5 | MEDIUM | Der Import einer Kotlin-Klasse einer anderen Schicht aus einer Java-Datei bleibt ohne Kantenbefund; die ADR nennt diese Grenze nicht. | [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), SPEC-279 | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen | ja — Probe `java-kante` | Grenze des Gates nicht benannt |
| F-6 | MEDIUM | Ein Typmodul in Java mit einem Import der Annotationen aus `blf-api` ist mit der vorgelegten Liste ein Befund; das Lastenheft sagt Java-Typen über Annotationen zu. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen · „Java-Typmodul“ | ja — Probe `typmodul-liste-ohne-api` | Regel weist zugesagten Fall ab |
| F-7 | MEDIUM | Der Trigger von [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) zur Dauer (3 s) ist unter der Last der Messung überschritten, schon mit der bestehenden Konfiguration; die ADR nennt die Zeit unverändert. | [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) §Re-Evaluierungs-Trigger | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen · „die Zeit auch“ | ja — `zeit.txt` | Messwert veraltet |
| F-8 | MEDIUM | SPEC-080, SPEC-082, SPEC-279 Nr. 2, SPEC-057 und SPEC-113 beschreiben den Stand ohne die Entscheidung; ein Entwurf fehlt. | AGENTS.md §2 | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Konsequenzen, Folgepflicht Spezifikation | nein — Review | Spezifikationsentwurf fehlt |
| F-9 | LOW | Zahlen zu `strict`, `cycles` und die Fundstelle in einer Projektquelle stimmen am heutigen Baum nicht; die Typmodule heißen leer und tragen Quelltext. | Maintainability | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) §Kontext, Nr. 3 b) und c) | ja — Proben `strict-repo`, `zyklen-beispiele` | Aussage zum Bestand veraltet |
| F-10 | LOW | Das Skript der Belege läuft am heutigen Baum nicht vollständig: Sollform der Referenzanwendung fehlt in der Kopie, zwei Schlüssel entstehen doppelt. | MR-001 | `belege/0074/lauf.sh` | ja — Aufruf des Skripts | Beleg nicht wiederholbar |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Baum mit bestehender und neuer Konfiguration, v0.26.0 | geprüft, 0 Befunde |
| Beispiele des Bestands mit neuer Konfiguration | geprüft; allein die erwartete zweite Zeile an Beispiel 17 |
| Schlüssel `ignore_configurations` und `acknowledge` | geprüft, Fundort und Exit wie in der ADR |
| Sperre für `ProcessStepPort`: Abhängigkeit von dieser ADR | geprüft, keine; die Regel läuft mit der bestehenden Konfiguration |
| Findings des Reviews vom 2026-12-02 | geprüft, eingearbeitet |
| Kantenzahlen zu `build_edges` (1522, 1175, 347) | nicht nachgerechnet; Messung vom 2026-12-02 |
| `make gates`, `make architecture-fixtures` | nicht gefahren; `.a-check.yml` und Beispiele sind nicht geändert |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 7 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Regel hebt eine andere Festlegung auf · Aussage zum Bestand veraltet · Aussage zum
Werkzeug veraltet · Trigger bei Vorlage schon eingetreten · Grenze des Gates nicht benannt · Regel weist zugesagten
Fall ab · Messwert veraltet · Spezifikationsentwurf fehlt · Beleg nicht wiederholbar

## Verdikt

**Merge-blockierend:** ja — die geprüfte Fassung ist nicht annahmereif; die Richtung der Entscheidung trägt am heutigen
Baum. Das Verdikt gilt der geprüften Fassung, nicht der Überarbeitung danach.

**Übergabe:** Die Findings gehen an den Architect. ADR und Spezifikationsentwurf liest danach ein Reviewer gemeinsam in
getrenntem Kontext. Dieser Report ist ein Lauf-Beleg und ersetzt keine Verifikation.
