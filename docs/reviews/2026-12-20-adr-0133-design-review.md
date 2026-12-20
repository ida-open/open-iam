# Review-Report ADR-0133 — 2026-12-20

**Review-Art:** Design-Review der vorgeschlagenen Entscheidung gemeinsam mit dem Spezifikations- und Sichtentwurf.

**Gegenstand:** Hauptzweigstand `ce7afe3fd`, darauf die Änderungen an
[ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) und
ADR-Index sowie an
`spec/specification.md` und `spec/architecture.md` im Zweig `lh-nativ` bis `0cc44ac75`. Gelesen in einer isolierten
Kopie.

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

- Lastenheft 0.111.0, [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) samt
  Messmethode und Gegenproben, [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a).
- [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) samt
  `Schärft:`, [ADR-0002](../plan/adr/0002-code-first-objektmodell.md) zum Typmodell,
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) zur Regelform, Architektur ARC-063, AGENTS.md
  §§3–4.
- Bestandsbericht und Review mit Nachschau `docs/reviews/2026-12-19-native-image-{bestand,review}.md`. Der Reviewstand
  des Lastenhefts allein deckt den neuen technischen Entwurf nicht.
- Quersuche nach `TypeModuleProvider`, `Reflection`, `blf-type-processor`, `ARCH-NEG-43`, `einzelne Datei`,
  `native-e2e`, `NativeRunReport`, `Truststore`, `eigener Testaufbau`. Abgeglichen insbesondere SPEC-076, SPEC-080,
  SPEC-082, SPEC-253, SPEC-283, SPEC-432, SPEC-446 und SPEC-995 mit ARC-063 und den Entscheidungen Nr. 1–11.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Die geforderte Zone erlaubt Konstrukte in einzelnen Dateien bis hin zu `TypeRegistry.kt`. Genau eine solche `constructs`-Zone zählt die akzeptierte [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) zu den verbotenen Ausnahmen. Eine Konfiguration nach dem Entwurf verletzt damit die geltende Entscheidung. | [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f), [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung) | `spec/specification.md` · „und in `blf-catalog` der Datei“ | nein, die Einhaltung dieser Bestimmung hält nach [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) das Review | Widerspruch zu aktiver ADR |
| F-2 | HIGH | Der Release-Lauf verlangt die Basiskomposition und den Typmodul-Testaufbau. Dadurch kann er z. B. ohne nativen Lauf des Kafka-Adapters bestehen, selbst wenn dieser keine dokumentierte Grenze hat. [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) verlangt für genau solche Artefakte eigene native Testaufbauten mit ihrer E2E. | [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Messmethode, [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 10 | `spec/specification.md` · „und eines aus dem Testaufbau nach Nr. 7 b)“ | nein, Designabgleich | Quantor der Prüfung enger als die Zusage |
| F-3 | HIGH | Die Beschreibung muss für jedes Attribut einen lesenden Zugriff erzeugen. Das als bei der Umstellung gleichbleibend benannte Java-Beispiel `JavaClassTypes.Distinct` hat private Felder ohne Getter. Eine im selben Paket erzeugte Klasse hat keinen Zugriff darauf. Der Entwurf verspricht zugleich Übersetzbarkeit, den Zugriff ohne Reflection und Erhalt dieser gültigen Deklaration. | [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 1 e), Nr. 2, SPEC-253 Nr. 13 a), e) | `spec/specification.md` · „und je Attribut eine, die seinen Wert liest“; `JavaClassTypes.java` · „private final String code“ | aktuell nein, Prozessor im Entwurf | Zugesagter Zugriff bei zulässiger Deklaration unmöglich |
| F-4 | HIGH | Die Pflicht-Gegenprobe zur fehlenden Angabe für den Namen der Verletzung fehlt in Nr. 7 e). Mit dem typisierten Zugriff aus [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 3 existiert kein solcher Eintrag, den der Lauf weglassen könnte. Die ADR benennt den Konflikt vor der Annahme. | [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Gegenproben | `spec/specification.md` · „je ein eigenes Image ohne genau eine Angabe“ | nein, Vertragsabgleich | Gegenprobe ohne Gegenstand |
| F-5 | MEDIUM | Die Prüfform vergleicht Ergebnisse der vorhandenen Fälle, verlangt aber weder eine Abweisung der TLS-Verbindung ohne gesetzten Truststore noch einen Fehlschlag bei abweichender Treiberversion oder bei fehlendem Release-Nachweis einer dokumentierten Grenze. Alle drei Auslassungen können nach den Bedingungen des technischen Entwurfs grün bleiben. | [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) Messmethode und Gegenproben | `spec/specification.md` · „TLS mit einem Truststore, der allein zur Laufzeit gesetzt ist“ sowie Nr. 4 und 7 f) | nein, Designabgleich | Zusage ohne vollständige Prüfform |
| F-6 | MEDIUM | Nr. 13 g) verlangt für **jede** ungültige Deklaration Code und Feldpfad aus der Referenzdatei. Dieselbe Datei enthält laut ADR ausdrücklich früher ungültige Fälle wie `Ambiguous`, die nach dem neuen Verfahren erfolgreich registriert werden. Nr. 13 g) übernimmt die Ausnahme für diese erwartete Abweichung aus [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 2 nicht. | [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) Nr. 2 | `spec/specification.md` · „für eine ungültige Deklaration Code und“ | aktuell nein, Vergleich beim Übergang vorgesehen | Zwei Stellen derselben Festlegung ohne Abgleich |
| F-7 | INFO | [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) a) nennt die veröffentlichten Artefakte, der neue Build-Prozessor steht in SPEC-107. Ob [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image) für dieses zusätzliche Artefakt einen Nachweis verlangt, ist die ausdrücklich vorgelegte erste Operatorfrage. | [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image), [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) | [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) · „Prozessor und Quantor des Lastenhefts“ | nein, Freigabeentscheidung | Offene Vertragsauslegung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `docs/plan/adr/` · Status und Index | Geprüft, ohne Befund. [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) ist Proposed. |
| `spec/architecture.md` · ARC-063 | Geprüft, ohne Befund zur Decken-Regel und zur Herkunft der Typbeschreibung. |
| `spec/specification.md` · Laufzeitvergleich | Geprüft, ohne Befund zur Wahl der JVM desselben Bau-JDK und zur eigenen Berichtsform für den nativen Lauf. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 4 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Widerspruch zu aktiver ADR · Quantor der Prüfung enger als die Zusage · Zugesagter
Zugriff bei zulässiger Deklaration unmöglich · Gegenprobe ohne Gegenstand · Zusage ohne vollständige Prüfform · Zwei
Stellen derselben Festlegung ohne Abgleich · Offene Vertragsauslegung.

## Verdikt

**Merge-blockierend:** ja. F-1 bis F-6 betreffen Widersprüche zu einer Entscheidung, zum Lastenheft oder einen
unvollständigen Abnahmenachweis. Die vom Operator zu klärenden Vertragspunkte sind F-4 und F-7.

**Übergabe:** Architect und Operator. Geprüft wurde der Entwurf durch Dokument- und Quellvergleich. Ein Build des
Prozessors, ein nativer Lauf oder ein Gate-Ergebnis sind keine Belege dieses Reviews.
