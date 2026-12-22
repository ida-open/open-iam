# Review-Report: Spezifikation, Daten und Logik im Typmodul — 2026-12-22

**Review-Art:** Design — Spezifikationsänderung gegen Lastenheft, übrige Spezifikation und ADRs.

**Gegenstand:** `499cbd554` auf `spec-typmodul` (allein `spec/specification.md`)

**Skill:** `.harness/skills/reviewer.md` @ Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) d) und Negative (Logik im Typmodul)
- [LH-QA-44](../../spec/lastenheft.md#lh-qa-44--portabilität-betrieb-im-nativen-image)
- SPEC-057, SPEC-076 d) und i), SPEC-082, SPEC-253, SPEC-254, SPEC-995
- [ADR-0002](../plan/adr/0002-code-first-objektmodell.md)
- [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md)
- [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
- slice-075 (Prüfer und Code-Review), slice-598

---

## Findings

Alle Stellen liegen in `spec/specification.md`.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die Aufzählung der Verstöße schließt nicht. Ein bloßer Name als Standardwert (`val b: Int = a`, `= x.Y.wert`) ist kein fester Wert, trägt aber weder Aufruf noch Operator; hinter dem Namen kann ein Getter stehen. Ebenso nennt (4) vor `::class.java` nur den Aufruf, nicht den Operator (`(1 + 1)::class.java`). Allein der Einleitungssatz trägt das Verbot. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) d) | SPEC-253 Nr. 1 e) (5) · „Jede andere Form mit Aufruf, Operator“; (4) · „vor denen kein Aufruf steht“ | nein | Aufzählung schließt nicht |
| F-2 | LOW | Zulässig ist der Aufruf jeder Oberklasse. Der Konstruktor einer fremden Klasse führt Code aus (`: java.util.Timer("x")` startet einen Thread), und die Sperrliste nennt diesen Typ nicht. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative | SPEC-253 Nr. 1 e) (2) · „Zulässig sind allein der Aufruf der Oberklasse“ | nein | Wächter-Rand |
| F-3 | LOW | Die Begründung der Grenze trägt für `getConstructor` und `getField` nicht: Beide kommen im Hauptquelltext unter `blf/` und `iam/` nicht vor. Gewöhnlicher Code trägt dort `getFields` (`ProcessStateFacts.java`) und `fields`. | SPEC-995 Nr. 3 | SPEC-076 i) · „den auch gewöhnlicher Code trägt“ | ja, `make architecture-check` nach slice-598 | Begründung der Grenze trifft nicht zu |

### Wortlaut

**F-1**, Nr. 1 e) (4), letzter Satz:

> Ihre Elemente sind Namen oder Klassenliterale; vor `::class.java` bzw. `.class` steht allein der Name eines Typs.

und Nr. 1 e) (5), Anfang:

> **Verstoß:** Jeder andere Standardwert, jedes andere Argument und jedes andere Element der Liste verletzt
> `ARCH-NEG-12`, auch ein bloßer Name wie der eines anderen Parameters im Standardwert oder der einer Property.
> Dasselbe gilt für jede andere Form mit Aufruf, Operator, Initialisierer, Delegation oder Rumpf, für eine Methode mit
> `external` oder `native`, …

**F-2**, Nr. 1 e) (2), nach dem ersten Satz:

> Die Oberklasse steht im selben Typmodul oder ist `Object` bzw. `Any`.

**F-3**, SPEC-076 i): `getConstructor`, `getConstructors` und `getField` in die Liste der Aufrufe aufnehmen. Die Grenze
lautet dann:

> ein Zugriff auf `Class` unter einem Namen, den auch gewöhnlicher Code trägt (`getFields`, in Kotlin `fields`,
> `methods`, `constructors`), solange kein genannter Name dazukommt,

## Antworten auf die Fragen des Auftrags

**1. Herleitung und Baubarkeit.** Punkt e) folgt aus
[LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code)
d): Feste Werte und weitergereichte Werte sind Daten, Aufrufe
und Berechnungen sind Logik. Kotlin und Java, Klasse, Record und Aufzählung sind gleich behandelt.

- Einen Parameter unverändert weiterzureichen, `this(a, null)`, `super(a)` und `super()` sind richtig zugelassen.
- `this.a = b` ist richtig abgewiesen: Die Beschreibung ordnet nach dem Namen zu (Nr. 4 g) (2)), ein vertauschtes Feld
  ergäbe still falsche Werte.
- Offen für Code beim Laden oder Bauen sind nur die Ränder F-1 und F-2.

**2. Widersprüche.** Keiner. Nr. 1 b), Nr. 4 a), c) und g), Nr. 13 und SPEC-254 passen zu e).

- SPEC-082 und `SEC-26` in SPEC-057 verweisen auf Nr. 1 und bleiben richtig.
- [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md)
  überlässt die Logik in Nr. 7 b) dem Test nach SPEC-253 Nr. 1 b).
- [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
  nennt `types` als Liste der Beschreibungen. Klassenliterale in (4) decken den heutigen Bestand; nach dem Umbau
  verlangt Nr. 4 a) Beschreibungen.
- Es ist eine Präzisierung. Neue Namen im Textmuster verschärfen die Regel, und
  [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
  verweist für die Zone auf
  SPEC-076 i), ohne die Namen aufzuzählen. Eine Folge-ADR ist nicht nötig.

**3. Drei Namen.** Die Aussage trägt: `loadClass`, `getRecordComponents` und `getEnumConstants` kommen im
Hauptquelltext unter `blf/` und `iam/` nicht vor. Die Kotlin-Formen `recordComponents` und `enumConstants` stehen in
`blf-catalog`; das Muster nannte sie schon, und der Umbau auf Beschreibungen entfernt sie. Zu den Grenzen siehe F-3.

## Folge für slice-075

Der Prüfer ist strenger als e) und zieht nach:

- **zulassen:** Zahl mit Vorzeichen, Klammern, einzeln importierte Aufzählungskonstante, weitergereichter Parameter,
  `super()` und `super(a)`, leerer oder zuweisender Konstruktor im Record und als sekundärer Konstruktor in Kotlin
- **enger fassen:** Die Ausnahme des Kotlin-Providers gilt der Property `types`; heute gilt sie der ersten
  überschreibenden Property gleich welchen Namens.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-253 Nr. 1 bis 4, 8, 13 | geprüft, ohne Befund außer F-1 und F-2 |
| SPEC-076 i), SPEC-995 Nr. 3, `ARCH-NEG-43` | geprüft, ohne Befund außer F-3 |
| SPEC-254, SPEC-082, SPEC-057 | geprüft, ohne Befund |
| Decken-Regel, Historie | geprüft, ohne Befund |

Gesucht nach `loadClass`, `getRecordComponents`, `getEnumConstants`, `getConstructor`, `getField`, „Methode mit Rumpf“
und „Initialisierer“. Nicht gefahren: `make gates`, eigene Proben mit a-check.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Aufzählung schließt nicht · Wächter-Rand · Begründung der Grenze trifft nicht zu

## Verdikt

**Merge-blockierend:** nein. Kein Befund widerspricht Lastenheft oder ADR; der Einleitungssatz von e) verbietet die
Formen aus F-1 schon. F-1 sollte vor dem Nachzug in slice-075 eingearbeitet sein, damit der Prüfer nach dem
geschlossenen Wortlaut gebaut wird.

**Übergabe:** Alle Befunde gehen an den Architect. Eine Nachschau ist nicht nötig, wenn der Wortlaut übernommen wird.
