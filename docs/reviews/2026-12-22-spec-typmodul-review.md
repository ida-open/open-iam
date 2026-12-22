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

---

## Nachtrag 2: Projekte der Referenzanwendung (`6f4aed5c9`)

**Gegenstand:** `6f4aed5c9` auf `spec-typmodul` (allein `spec/specification.md`): SPEC-283 Nr. 6 d) und Nr. 7, dazu
SPEC-061, SPEC-076, SPEC-279 Nr. 2 f), SPEC-513 und SPEC-542 Anm. 10 Nr. 2. SPEC-513 und SPEC-542 ändern außer
Umbrüchen allein die Nennung der Projekte. Dazu gelesen: slice-605, slice-606 und die Quellsätze der Referenzanwendung.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-8 | HIGH | SPEC-061 erlaubt die Testkante auf die Test-Fixtures „der Referenzanwendung“. Seit SPEC-283 Nr. 7 sind das drei Projekte; damit wäre sie auch in den zwei neuen zulässig. Die ADR erlaubt sie „ausschließlich“ in `referenzanwendung/build.gradle.kts`. | [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) Nr. 1 | SPEC-061 · „und der Referenzanwendung für speichergebundene Kompositionsproben“ | ja, Sollform je Projekt | Begriff geweitet, Erlaubnis wächst mit |
| F-9 | MEDIUM | `referenzanwendung-bausteine` ist allein über den Bedarf bestimmt („Quelltext, den a) und b) beide brauchen“). Verboten sind Typmodule und IAM-Module, der Inhalt bleibt offen; so wird es ein Sammelbecken. | [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) §Entscheidung | SPEC-283 Nr. 7 c) | nein | Grenze nur über den Bedarf |
| F-10 | MEDIUM | Nr. 6 d) ändert das Verhalten der Basiskomposition, slice-606 schließt das aus („Kein geändertes Verhalten der Kompositionen“). Mit `account` verlangt der Start `DerivedEffectGuard` bzw. `DesiredStateParticipant`, und mit `role_assignment` liest die Komposition Zuordnungen anders. | SPEC-253 Nr. 11 | slice-606 §1 | ja, `BasiskompositionTest` | Folge ohne Plan |
| F-11 | LOW | `ManifestWiringTest` soll nach slice-606 die Ausgaben beider Kompositionen lesen. Nr. 7 d) erlaubt allein b), Testausgaben von a) zu lesen. | SPEC-283 Nr. 7 d) | slice-606 §3 | nein | Plan gegen Regel |

### Antworten

**1. ADRs und Sicht.** Keine Folge-ADR nötig, sobald F-8 behoben ist.

- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md) Nr. 1 und Nr. 2 regeln die Basiskomposition und die
  weitere Komposition. Die Mess-Komposition gab es schon daneben; Nr. 7 b) grenzt sie jetzt ab. Nr. 3 (REST-Adapter in
  einem eigenen Modul) übernimmt Nr. 7.
- [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md): kein Widerspruch. Die neuen Projekte
  liegen unter `referenzanwendung/**` und damit in `composition_root`. Importe zwischen ihnen meldet a-check deshalb
  nicht; die Kanten hält die Sollform je Build-Datei.
- [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b) hält `:referenzanwendung` aus dem
  Klassenpfad der Integration. SPEC-542 dehnt das auf die neuen Projekte aus, das ist strenger.
- **Sicht:** zu Recht unverändert. Sie nennt keine Projekte der Referenzanwendung.

**2. Typartefakte der Basiskomposition.** Nr. 6 d) folgt aus SPEC-253 Nr. 11: `open-iam-access` verlangt `role` und
`access_offer`, `open-iam-provisioning` verlangt `account`, sobald `identity` registriert ist. Das Lastenheft verlangt
in [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c) die Lieferung dieser Typen, nicht
ihre Einbindung; ein Widerspruch besteht nicht.

Die Typen fehlen heute wirklich. `referenzanwendung/build.gradle.kts` bindet `open-iam-access-types` und
`open-iam-provisioning-types` allein unter `testImplementation`, und `Basiskomposition.registry()` registriert nur
`IdentityTypeModule` und `ReferenceIdentityTypes`. Die Module `open-iam-access` und `open-iam-provisioning` stehen
dagegen unter `implementation`.

**3. Umfang der Aufteilung.** Sie ist nicht zwingend, aber vertretbar. Einfacher ginge es mit einem eigenen Quellsatz
im Projekt `referenzanwendung`, der die Ausgabe von `main` als Dateien ohne deren Abhängigkeiten liest; auch das erfüllt
Nr. 6 d). Zwei Gründe sprechen für eigene Projekte:

- Stempel und `make test` kennen je Projekt nur `test` und `testJdk<n>`. Ein zweiter Test-Task bräuchte dort eine
  Sonderform.
- Ein eigenes Projekt übersetzt nicht, wenn die Mess-Komposition ein IAM-Modul nutzt. Beim Quellsatz fiele das erst zur
  Laufzeit auf.

`referenzanwendung-bausteine` folgt daraus, weil beide Kompositionen heute `referenceModuleRegistry`, `Freigabe` und den
Einrichtungsplan der Urheberträger nutzen. `referenceModuleRegistry` nennt IAM-Klassen und Typmodule und muss beim
Umzug geteilt werden. Die Grenze braucht den Wortlaut zu F-9.

**4. Testausgabe.** Nein. Unter `referenzanwendung/src` liegt kein Diensteintrag, und SPEC-283 Nr. 6 e) verbietet ihn.
Die Testausgabe enthält allein Klassen und Ressourcen der Testquellen, nicht `main` und keine Abhängigkeiten; Typmodule
sind nach slice-605 eigene Projekte. Testtypen darin lädt der `ServiceLoader` nicht. Eine Hilfsklasse, die IAM-Klassen
nutzt, scheitert in b) laut mit `NoClassDefFoundError`. Eine Verletzung zeigt der Fall nach Nr. 6 d).

### Wortlaut

**F-8**, SPEC-061, der Satz zur zulässigen Kante:

> zulässig ist allein die Kante `testImplementation(testFixtures(project(":blf-testing")))` der IAM-Module der
> Anwendungsschicht (SPEC-110) und des Projekts `referenzanwendung` (SPEC-283 Nr. 7 a)) für speichergebundene
> Kompositionsproben nach SPEC-542 Anm. 10 Nr. 1 a).

**F-9**, SPEC-283 Nr. 7 c), ab dem Doppelpunkt:

> Hilfen der Verdrahtung, die a) und b) beide nutzen, geschlossen: Aufbau des Modulverzeichnisses, Einrichtung und
> Upgrade des Schemas, Freigabe von Regelpaketen. Es bildet keine Komposition, enthält keine Fachregel, kennt keinen
> Driving Adapter und hängt von keinem Typmodul und keinem IAM-Modul ab. Was nur eine Komposition nutzt, steht bei ihr.

**F-10**, slice-606 §1 oder ein eigener Slice vor slice-595: Die Basiskomposition registriert `role`, `access_offer` und
`account` auch im Betrieb und bindet die Ports, die ihr Start dann verlangt; Schema und bisherige Speicherung der Rollen
sind mitzuplanen.

**F-11**, slice-606 §3: `ManifestWiringTest` teilen, je Projekt ein Fall über die eigene Ausgabe.

### Verdikt des Nachtrags 2

**Merge-blockierend:** ja, allein F-8. HIGH 1, MEDIUM 2, LOW 1. Mit dem Wortlaut zu F-8 ist der Stand mergebereit; eine
Nachschau ist nicht nötig. F-9 sollte im selben Zug hinein, F-10 und F-11 gehen an den Planner. Nicht gefahren:
`make gates` und Proben mit getrenntem Classpath.

---

## Nachtrag 3: Klarstellungen (`3b17f22e1`)

F-8 und F-9 sind übernommen. Zu den übrigen Klarstellungen:

- **SPEC-646 Nr. 5, `ARCH-NEG-37`:** Präzisierung, keine Abweichung.
  [ADR-0119](../plan/adr/0119-externe-zugriffsentscheidung-als-optionales-blf-modul.md) verbietet die Kante
  außerhalb der Ausnahme und sagt sie keinem Teilprojekt zu.
- **`ARCH-NEG-29` und `ARCH-NEG-30`:** Für den Append-Port keine Lockerung; `StandCauseUpgrade` nutzt `PostgresAuditLog`
  schon heute in der Zone und zieht um. Für den Kettenport ist die Zone weiter als nötig (F-12).
- **SPEC-203 Nr. 1 und Nr. 6:** richtig. Lastprofil und Quellenlauf nennen im Lastenheft die Basiskomposition und jede
  weitere. [LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) decken Nr. 2 und Nr. 3
  ab, beide unverändert.
- **`ARCH-NEG-33`, SPEC-110, SPEC-542 Anm. 10 Nr. 1 a) und Nr. 10:** entsprechen
  [ADR-0140](../plan/adr/0140-speichergebundene-kompositionsproben.md) Nr. 1 und Nr. 3 und
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 1 b); Nr. 10 prüft mehr als zuvor.

**F-12, LOW, SPEC-082:** Kein Baustein braucht `AuditChainStore`. Wortlaut für den Satz zur Zone:

> Diese Zone ist die Verdrahtung in den Projekten nach SPEC-283 Nr. 7 a) und b); in `referenzanwendung-bausteine` gilt
> sie allein für `ARCH-NEG-30` und allein im Paket für Einrichtung und Upgrade des Schemas.

**Merge-blockierend:** nein. HIGH 0, MEDIUM 0, LOW 1.

---

## Nachtrag 4: Quellsatz `messung` der Bausteine (`d03f7c950`)

Mergebereit, ohne Befund; F-12 ist übernommen. Die Liste aus F-9 bleibt für `main` geschlossen, der Quellsatz ist über
Zweck und Verbote begrenzt. In `main` gerät er nur über eine ausdrückliche Kante: Die hält die genaue Sollform je
Build-Datei, ohne sie übersetzt ein Import nicht. SPEC-203 und
[LH-QA-06](../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) legen keinen Ort der Messung fest.
Für slice-607: `Replikat.kt` nutzt `RecalculationWorker`, einen Driving Adapter; er bleibt bei der Komposition.
