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

---

## Nachtrag: Typmodule der Referenzanwendung (`84e877ce2`)

**Gegenstand:** `84e877ce2` auf `spec-typmodul` (allein `spec/specification.md`): SPEC-283 Nr. 6 neu, dazu SPEC-542
Anm. 10, SPEC-054, SPEC-076 i), SPEC-107 und SPEC-279. Dazu gelesen: slice-605, `.a-check.yml` und die Quellsätze der
Referenzanwendung.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-4 | MEDIUM | „Keine Folge-ADR“ stimmt, aber ein Re-Evaluierungs-Trigger tritt mit der Umsetzung ein: „ein Modul mit der Rolle Deklaration entsteht, das kein IAM-Modul ist“. Das verlangt einen festgehaltenen Ausgang; slice-605 nennt ihn nicht. | [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md) §Re-Evaluierungs-Trigger | SPEC-283 Nr. 6 b) | nein | Trigger ohne Ausgang |
| F-5 | MEDIUM | d) regelt eine Richtung. Startet die Komposition für Messungen mit `referenzanwendung-identity-types` und den Typartefakten der IAM-Module im Classpath, lädt sie auch diese, und ihr Snapshot führt Typen, die sie heute nicht hat. Zudem ist sie dem Wort nach selbst „eine weitere Komposition“, der d) ihr eigenes Typmodul verbietet. Eine Prüfform fehlt. | SPEC-253 Nr. 4 | SPEC-283 Nr. 6 d) | nein | Regel nur in einer Richtung |
| F-6 | LOW | e) nimmt Testtypen allein von a) aus und lässt offen, was sonst gilt. Trüge ein Quellsatz einen Diensteintrag für sie, lüde ihn jede Komposition desselben Testlaufs. Heute gibt es keinen. | SPEC-253 Nr. 4 und Nr. 13 g) | SPEC-283 Nr. 6 e) | nein | Ausnahme ohne Rest |
| F-7 | MEDIUM | Die Tabelle führt einen Bauzustand statt des Zielbilds, und er ist überholt: `blf-archive-postgresql`, `open-iam-governance` und die drei `open-iam-*-types` haben Code. Umgekehrt nennt sie für `blf-security-proof` ein Paket, obwohl es im Repository kein solches Modul gibt. Der Bestand ist älter als dieser Diff; der Diff fügt eine Zeile hinzu. | Reviewer-Skill, Prüffrage 3 | SPEC-279 Nr. 2 f) | ja, Vergleich mit `src/` | Stand statt Zielbild |

### Antworten

**1. ADRs und Sicht.** Keine Folge-ADR nötig.

- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md): kein Widerspruch. Die Wurzel verdrahtet Typmodule; wo
  sie liegen, sagt die ADR nicht.
- [ADR-0068](../plan/adr/0068-rollen-der-schichten-und-regel-id-im-architecture-check.md): Der Trigger fragt, ob das
  Verbot Kern → Deklaration noch aus SPEC-076 a) folgt. SPEC-279 Nr. 5 verbietet die Kante aus dem Kern in jedes
  Typmodul ausdrücklich. Die Entscheidung bleibt also richtig; es fehlt nur der Ausgang (F-4).
- [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md): kein Widerspruch. Eine Datei unter
  `referenzanwendung-typen/` ohne Schicht wird ein Befund. Die zwei Pakete gehören nach SPEC-076 d) in die Liste der
  Importe.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) überlässt die geschlossene Liste der
  Auslöser der Spezifikation. Ohne den neuen Eintrag lösten die Typen nach dem Umzug keine E2E mehr aus.
- **Sicht:** zu Recht unverändert. `ARC-063` und `ARC-069` nennen das Typmodul der Anwendung ohne Ort und Projektname;
  je laufender Komposition bleibt es eines.

**2. Classpath.** d) ist nicht strenger als nötig. Es folgt aus SPEC-253 Nr. 4 (jedes Typmodul des Classpath wird
geladen) und [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) a) (ein Snapshot je
Installation). Im Classpath der Basiskomposition käme der Messtyp in deren Snapshot und Schema.

- **Messung:** Steuerung und Replikat teilen heute einen Classpath (`/messung/lib/*`); geladen werden die Profile
  aber in getrennten Aufrufen. Zwei Classpaths genügen.
- **Tests:** Die Quellsätze `test` und `durchstich` starten beide Kompositionen aus demselben Classpath
  (`KompositionsStartTest`, `BasiskompositionTest`, `RuleActivationPostgresTest`). Auch sie sind zu trennen. Das gehört
  in den Plan von slice-605 oder eines eigenen Slice und muss vor slice-595 fertig sein, der auf `ServiceLoader`
  umstellt. Heute registriert die Komposition ausdrücklich, deshalb schadet der gemeinsame Classpath noch nicht.

**3. Testtypen.** Verträglich. SPEC-253 Nr. 1 gilt für Typmodule, und SPEC-253 Nr. 13 g) kennt Testdeklarationen neben
ihnen. Es fehlt nur die Klarstellung aus F-6.

**4. Bauzustand.** Er gehört nicht in die Spezifikation. Die Tabelle entfällt ganz: Alle Pakete im Hauptquelltext folgen
der Namensregel, außer denen der drei `open-iam-*-types`. Unter `src/test` weicht `BuildNachweisTest` in `blf-api` ab
(Paket `io.github.pt9912.openiam`); den Umzug nimmt ein Slice mit, der `blf-api` ohnehin ändert.

### Wortlaut

**F-4**, Zeile in der Geschichte der ADR und Punkt in slice-605, keine Änderung der Entscheidung:

> Trigger „ein Modul mit der Rolle Deklaration, das kein IAM-Modul ist“ eingetreten durch die Typmodule der
> Referenzanwendung. Ausgang: bestätigt. Das Verbot der Kante Kern → Typmodul trägt SPEC-279 Nr. 5 für jedes Typmodul;
> die neuen Module stehen in der Schicht der Typmodule, ohne neue Kante aus dem Kern.

**F-5**, SPEC-283 Nr. 6 d), ab dem zweiten Satz:

> Ein Prozess, der die Komposition für Messungen und Proben startet, führt deshalb `referenzanwendung-messung-types` als
> einziges Typmodul im Classpath; im Classpath jedes Prozesses, der eine andere Komposition der Referenzanwendung
> startet, fehlt es. Das gilt auch für Messungen und Tests. Ein Fall je Komposition hält die Typen ihres Snapshots
> gegen die erwartete Menge.

**F-6**, SPEC-283 Nr. 6 e), Ende:

> für sie gilt a) nicht. SPEC-253 Nr. 2, Nr. 3 und Nr. 13 gelten auch für sie. Sie tragen keinen Diensteintrag; ihr Fall
> übergibt sie der Registrierung (SPEC-253 Nr. 4 e)).

**F-7**, SPEC-279 Nr. 2 f), ganz, ohne Tabelle:

> - f) **Modulpaket je Modul:** Das Basispaket nach SPEC-201 ist das Group-ID-Paket `io.github.pt9912.openiam`; das
>   Modulpaket ist das „Basispaket des Moduls“ nach a) und liegt darunter. Bei den Modulen der Matrizen folgt es auf
>   `blf` oder `iam` dem Namen des Artefakts, ohne das Präfix `blf-` bzw. `open-iam-` und mit Punkten statt
>   Bindestrichen: `blf-persistence-postgresql` hat `io.github.pt9912.openiam.blf.persistence.postgresql`. Davon weichen
>   allein die Typartefakte der IAM-Module ab: `open-iam-identity-types`, `open-iam-access-types` und
>   `open-iam-provisioning-types` haben `io.github.pt9912.openiam.iam.types.identity`, `.access` und `.provisioning`.
>   Die Referenzanwendung hat `io.github.pt9912.openiam.referenzanwendung`, ihre Typmodule haben die Pakete nach
>   SPEC-283 Nr. 6 b). Die Pakete der zweiten Rolle nach a) liegen unter dem Modulpaket. Die Regel gilt auch für den
>   Quelltext unter `src/test`. Ein abweichendes Paket ist ein Verstoß, den das Review hält.

### Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-283 Nr. 6 a) bis c), SPEC-107, SPEC-054, SPEC-542 Anm. 10 | geprüft, ohne Befund |
| SPEC-076 d) und i), SPEC-279 Nr. 1, Nr. 2 (Rollen) und Nr. 5 | geprüft, ohne Befund |
| Decken-Regel und Historie-Zeile | geprüft, ohne Befund |

Nicht gefahren: `make gates`, Proben mit a-check und mit getrenntem Classpath.

### Verdikt des Nachtrags

**Merge-blockierend:** nein. HIGH 0, MEDIUM 3, LOW 1; kein Widerspruch zu Lastenheft oder ADR, kein Verstoß gegen die
Decken-Regel. Die fehlende Prüfform in d) blockiert nicht, weil d) den Aufbau der Referenzanwendung festlegt und nichts
zusagt, was die Library ihren Anwendern schuldet. F-5 bis F-7 sollten mit dem Wortlaut oben vor dem Merge hinein. F-4
geht an den Architect und an slice-605. Eine Nachschau ist nicht nötig, wenn der Wortlaut übernommen wird.
