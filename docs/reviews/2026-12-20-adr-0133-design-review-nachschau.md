# Review-Report ADR-0133 — gezielte Nachschau vom 2026-12-20

**Review-Art:** Design-Review, Nachschau zum gemeinsamen Entwurf von Lastenheft, Entscheidung und Spezifikation.

**Gegenstand:** Hauptzweigstand `ce7afe3fd`, darauf im Zweig `lh-nativ` die vorgeschlagene ADR mit Index,
Spezifikations- und Sichtentwurf, Design-Review und Korrektur an `spec/lastenheft.md`, `spec/specification.md` und
[ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) bis
`557c3a1d4`. Der Vergleich lief in einer isolierten Kopie dieses Stands.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-20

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

**Eingangs-Kontext**

- Gemeinsames Design-Review zu
  [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) vom
  2026-12-20 mit F-1 bis F-7.
- [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) im Entwurf 0.112.0
  einschließlich Messmethode, Gegenproben und Quantor zu
  [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a).
- [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f), Proposed
  [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md), SPEC-076
  i), SPEC-082, SPEC-253 Nr. 4 und 13, SPEC-446 Nr. 3 g), SPEC-995.
- Operatorentscheidungen zur Reichweite der Ausnahme für Bauwerkzeuge und zur Prüfform des typisiert gelesenen
  Verletzungsnamens.

## Findings

| Gegenstand | Ausgang der Nachschau |
|---|---|
| F-1 · Einzeldatei-Zone | Behoben. SPEC-076 i) grenzt die Technik auf vollständige Paketverzeichnisse ein. [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md), Negativ-Fixture und [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) passen hierzu. |
| F-2 · Abdeckung veröffentlichter Artefakte | Behoben. SPEC-995 Nr. 6 a) verlangt den Abgleich mit dem veröffentlichten Bestand im Geltungsbereich der Anforderung. Für ein ungebundenes erfasstes Artefakt ohne zulässige Grenze sind eigener nativer Testaufbau und E2E vorgeschrieben. Ein fehlender Pflichtfall blockiert. |
| F-3 · Private Java-Felder | Behoben im Entwurf. SPEC-253 Nr. 13 e) legt den direkten Zugriff in der deklarierenden Klasse fest. Der Bauschritt bindet den Mapper daran und wird vor Test, Veröffentlichung und Imagebau angewendet. Die Abnahme verwendet zwei gleich typisierte private Felder ohne Getter mit verschiedenen Werten und prüft beide Zuordnungen. |
| F-4 · Name der Verletzung | Behoben. [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) begrenzt das Weglassen auf eine tatsächlich mitgelieferte Angabe. SPEC-446 Nr. 3 g) erhält den typisierten Zugriff. SPEC-995 Nr. 7 c) verlangt auch für ein Textmerkmal den erwarteten Verletzungsnamen. |
| F-5 · TLS, Treiberversion und Grenznachweis | Behoben. SPEC-995 Nr. 7 d) prüft Aufbau und Ablehnung derselben TLS-Verbindung mit und ohne gesetzten Truststore. Nr. 7 f) verlangt den Abgleich der tatsächlichen Treiberversion und benennt die Ausfälle der beiden erforderlichen Einträge einer Grenze. |
| F-6 · Referenzvergleich | Behoben. SPEC-253 Nr. 13 g) verlangt für die durch die neue Zuordnung oder Pflichtbestimmung veränderten Fälle alten und neuen Ausgang samt Grund. Der Test prüft den neuen Ausgang. |
| F-7 · Operatorfrage zum Prozessor | Entschieden und umgesetzt. Der Quantor in [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) nimmt zusätzlich Werkzeuge aus, die ausschließlich beim Bau laufen. Das gilt auch für den Bauschritt für die erzeugten Zugriffe. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/` | Geprüft, ohne verbleibenden Befund zu F-1 bis F-7. |
| `docs/plan/adr/` | Geprüft, ohne verbleibenden Widerspruch der korrigierten Entscheidung zu den benannten Vertragsstellen. |

## Summary

| Kategorie | Anzahl offener Befunde |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine offenen Klassen in der gezielten Nachschau.

## Verdikt

**Merge-blockierend aus Review:** nein. Der korrigierte Entwurf kann gemeinsam zur Entscheidung vorgelegt werden.

**Übergabe:** Operator zur Freigabe. Geprüft wurden die Dokumentkorrekturen. Die Funktionsnachweise für Prozessor,
Bytecode-Schritt und nativen Lauf sind Gegenstand der Umsetzung.
