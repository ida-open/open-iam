# Review-Report: ADR-0074 und Spezifikationsentwurf — 2026-12-22

**Review-Art:** Design — ADR (Proposed) und Spezifikationsentwurf gemeinsam, geprüft gegen Lastenheft und geltende ADRs.

**Gegenstand:** `git diff b049d1788..fe1ef2dea` auf dem Zweig `adr-0074`

**Skill:** `.harness/skills/reviewer.md` @ Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
  [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-15](../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)
- [ADR-0014](../plan/adr/0014-solid-und-architecture-fitness-functions.md),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
  [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md)
- SPEC-057, SPEC-076, SPEC-080, SPEC-082, SPEC-113 Anm. 2, SPEC-253, SPEC-254, SPEC-279
- `.a-check.yml`, `tools/repo/architecture-check.sh`, Belege unter `belege/0074/`, slice-075 (Plan und Arbeitsstand)
- `AGENTS.md` (Hard Rules, §3.6)

**Eigene Proben:** a-check v0.26.0 mit dem gepinnten Digest, in Wegwerfkopien des Stands `fe1ef2dea`; „alt“ ist die
bestehende `.a-check.yml`, „neu“ die Konfiguration, die `konfig.py` aus `belege/0074/lauf.sh` daraus erzeugt.

| Probe | alt | neu |
|---|---|---|
| P-1 Kern: `Class.forName` mit `"javax.naming.InitialContext"`, `"com.sun.jndi.ldap.LdapCtxFactory"`, `"java.sql.DriverManager"` | je ein Befund | kein Befund |
| P-2 Kern: `Class.forName("…blf.engine.adapter.driving.Worker")` | Befund | kein Befund |
| P-3 Typmodul: `P1::class.java.classLoader.loadClass("java.net.Socket")` | Befund | kein Befund |
| P-4 Typmodul: `Class.forName("java.io.File")`, `ClassLoader.getSystemClassLoader()` | Befund | Befund |
| P-5 Echter Code nach Zeichen `'"'`, `"\""`, Rohtext, Vorlage, `"http://x"`, `"/* "` | Befund | Befund, je Stelle |
| P-6 Paket `adapter.driving` von `open-iam-governance` importiert eine Kotlin-Klasse aus `open-iam-access` | nicht gefahren | Kotlin `wrong-direction`, Java kein Befund |
| P-7 Java-Worker importiert die Hauptrolle des eigenen Moduls (`blf-engine`, `blf-process`, `open-iam-access`) | nicht gefahren | `wrong-direction` |
| P-8 Java-Record in `open-iam-access-types` importiert ein Kotlin-`enum` aus einem Unterpaket desselben Moduls | nicht gefahren | `import-unlisted` |
| P-9 Kotlin-Import in den Typmodulen: `blf.api.UnitOfWork`, `blf.api.*` | nicht gefahren | kein Befund |
| P-10 Kern: `"${org.springframework.core.SpringVersion.getVersion()}"` | nicht gefahren | kein Befund; derselbe Name außerhalb der Vorlage `app-impurity` |

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die ADR sagt „an keiner weicher“ und „ohne dass … eine Lockerung entsteht“. P-1 bis P-3 waren rot und sind grün: Reflexion auf JDK-Technik im Kern, auf ein Paket der zweiten Rolle und, im Typmodul, auf das Netz. Auch der Grund stimmt nicht: Klassen des JDK brauchen keine Laufzeit-Abhängigkeit, die eine Allowlist kennen könnte. | `AGENTS.md` §3.6; [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) Negative „Logik im Typmodul“ | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Kontext „und an keiner weicher“, Entscheidung „oder eine Lockerung entsteht“, Nr. 2 a) „Warum tragbar“ | ja — `make architecture-check` mit P-1 bis P-3 | Lockerung nicht als solche benannt |
| F-2 | MEDIUM | Für den Java-Import sagen ADR und Spezifikation, die Allowlist halte die Kante. Sie hält nur verbotene Modulkanten. Ist die Modulkante erlaubt und nur die Rolle falsch, bleibt der Verstoß in Java grün (P-6): Ein Java-Worker der Governance ruft an den Driving Ports vorbei Klassen von `open-iam-access` auf. | [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung); SPEC-279 `HEX-03` | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Konsequenzen „Negativ, akzeptiert (Java-Import)“; SPEC-076 „hält auch dann die Allowlist der Build-Datei“ | ja — `make architecture-check` mit P-6 | Schutzwirkung weiter zugesagt als belegt |
| F-3 | LOW | Die Liste ist für Java enger als für Kotlin: Ein Java-Typ, der ein Kotlin-`enum` aus einem Unterpaket seines eigenen Typmoduls nutzt, ist ein Befund ohne Ausnahmeweg (P-8). Die ADR spricht von „einem fremden Ziel“. Im Bestand tritt das nicht auf, jedes Typmodul hat ein Paket. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) („Java-Typen über Annotationen“); SPEC-254 (`enum`) | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 c); SPEC-076 d) „Jeder andere Import ist ein Befund“ | ja — P-8 | Gleichbehandlung von Kotlin und Java unvollständig |
| F-4 | LOW | SPEC-076 d) nennt jeden Wildcard-Import einen Befund; `blf.api.*` ist keiner (P-9). Der Eintrag lässt das ganze Paket zu, auch Ports wie `UnitOfWork`, während SPEC-253 Nr. 1 a) nur die Annotationen erlaubt. Wer den Rest hält, steht nirgends. | SPEC-253 Nr. 1 a) | SPEC-076 d) „auch ein Wildcard-Import“ | ja — P-9 | zwei Stellen derselben Festlegung ohne Abgleich |
| F-5 | LOW | Der neue Satz „ein Ausdruck in einer Kotlin-Vorlage zählt als Code“ gilt nur für die Textmuster. Für jede andere Technik entgeht der Name in der Vorlage (P-10). Die ADR nennt die Grenze, die Spezifikation nicht. | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 b); SPEC-279 `HEX-02` | SPEC-076 „zählt als Code“ | ja — P-10 | Grenze nur in einem der beiden Texte |
| F-6 | LOW | Die ADR spricht vom „Eintrag zu `ARCH-NEG-43`“, als bestünde er. `.a-check.yml` führt ihn nicht, und kein Slice unter `docs/plan/planning/` nennt die Regel. | SPEC-076 i) | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 2 a) „bleibt ohne den Schalter“ | nein — Review | Soll als Bestand beschrieben |
| F-7 | LOW | Der Spezifikationsentwurf ändert acht Stellen und führt keine Zeile in der Historie. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation | `spec/specification.md`, Historie | nein — Review | Historie-Zeile fehlt |
| F-8 | LOW | `SEC-26` (a) bekommt den Import als dritte Eingabe, das Orakel verlangt weiter eine Befundzeile. Fällt die Prüfung der Abhängigkeit aus, besteht der Fall allein über den Import. | SPEC-057 `SEC-26`; SPEC-113 `THR-031` | SPEC-057 „einer Befundzeile in einer Datei des Typmoduls“ | ja — Lauf von `SEC-26` | Orakel unterscheidet die Eingaben nicht |
| F-9 | LOW | slice-075 baut den Test für Logik im Typmodul gerade. Geht er zuerst nach `main`, sind Nr. 7 b), eine Konsequenz und der Satz unter der Fitness Function bei der Annahme falsch und danach nicht mehr änderbar. | `AGENTS.md` §3.5 | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Nr. 7 b) „bis der Test läuft zugleich“ | nein — Review | Folgetext ohne Träger |
| F-10 | INFO | Die Grenze von 3 s ist seit dem Wachsen des Quelltexts gerissen (Median 6,0 s, neu 7,1 s, unter Last). Die Folge-ADR ist nur ein Vorschlag, niemand trägt sie. | [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md) §Re-Evaluierungs-Trigger | [ADR-0074](../plan/adr/0074-was-architecture-check-von-a-check-uebernimmt.md) Konsequenzen „Dauer“ | ja — Messung ohne Last | eingetretener Trigger ohne Träger |

### Fertiger Wortlaut

**F-1**, drei Stellen der ADR und eine Empfehlung.

Kontext, ab „und an keiner weicher“ bis „(Nr. 2 a))“:

> und an einer weicher: Was eine Abhängigkeit im Modul ist — Import, ausgeschriebener Name, Kante in der Build-Datei —,
> meldet die neue Konfiguration in jeder Form weiter, die die bestehende meldet (`java-alt` gegen `java-doppelt`). Ein
> Name, den Kotlin-Code nur als Zeichenkette nutzt, war bisher ein Befund und ist keiner mehr. Damit entgeht ein
> Zugriff über Reflexion, den das Gate heute zufällig meldet. Das ist eine Lockerung im Sinn von `AGENTS.md` §3.6;
> diese ADR entscheidet sie (Nr. 2 a)).

Entscheidung: „ohne dass eine zweite Regelquelle oder eine Lockerung entsteht“ wird

> ohne dass eine zweite Regelquelle entsteht; die eine Lockerung nennt Nr. 2 a)

Nr. 2 a), ab „**Akzeptierte Grenze:**“ bis „kein Import und keine Kante.“:

> **Lockerung, akzeptiert:** Ein Name, den Code nur als Zeichenkette nutzt, fällt für diese Muster heraus. Im Kern und
> in den Fachmodulen entgehen so `Class.forName("java.sql.DriverManager")`,
> `Class.forName("javax.naming.InitialContext")`
> und der Name einer Klasse aus einem Paket der zweiten Rolle. In einem Typmodul trifft `Class.forName` selbst weiter
> die Sperrliste, `loadClass("java.net.Socket")` an einem vorhandenen Klassenlader entgeht. Klassen des JDK brauchen
> keine Abhängigkeit, die Allowlist der Build-Datei hält das nicht. Warum tragbar: `Class.forName` im
> Hauptquelltext von `blf/` und `iam/` verbietet SPEC-076 i) unabhängig vom Text; bis die Regel in `.a-check.yml`
> steht, hält sie das Review. `loadClass` nennt SPEC-076 i) nicht; das hält allein das Review.

Empfehlung an den Architect, nicht Bedingung: Die beiden Einträge der Sperrliste der Typmodule bleiben ohne den
Schalter. Dann bleibt P-3 rot und `THR-031` verliert nichts. Der Baum hat dort heute keinen Fehlbefund (`repo-alt`,
0 Befunde). Dann entfallen in SPEC-076 d) und SPEC-113 Anm. 2 „in Kotlin ein Name allein in einer Zeichenkette“ und in
SPEC-076 lautet die Ausnahme „außer dem nach i) und der Sperrliste nach d)“.

**F-2**, ADR, Konsequenz „Java-Import“, „Warum tragbar“:

> Warum tragbar: Eine verbotene Kante zwischen Modulen hält die Allowlist der Build-Datei, und ein Paket der zweiten
> Rolle trifft das Textmuster auch in Java. Nicht gehalten ist eine Klasse hinter einer erlaubten Modulkante, die nur
> die Rolle verbietet, etwa `adapter.driving` der Governance zur Hauptrolle von `open-iam-access`; das hält das Review.
> Java-Dateien liegen heute nur in `blf-model`, `blf-engine` und `blf-persistence-postgresql`, keine davon in einem
> Paket der zweiten Rolle.

SPEC-076, letzter Satz des neuen Absatzes:

> Der Import einer Kotlin-Klasse eines anderen Moduls in einer Java-Datei kann unentdeckt bleiben; eine verbotene Kante
> zwischen den Modulen hält auch dann die Allowlist der Build-Datei, einen Verstoß allein gegen die Rolle hinter einer
> erlaubten Kante (`HEX-03`) das Review.

**F-3 und F-4**, ein Eintrag mehr in `allowed_imports` (geprobt: P-8 wird grün) und ein Text.

ADR Nr. 2 c), nach dem Satz zum Paket von `blf-api`:

> Aus demselben Grund steht das Paket `io.github.pt9912.openiam.iam.types.` in der Liste: Ein Java-Typ, der eine
> Kotlin-Klasse seines eigenen Typmoduls importiert, wäre sonst ein Befund, derselbe Import in Kotlin nicht. Die Kante
> zu einem anderen Typmodul hält die Allowlist der Build-Datei.

SPEC-076 d), ab „Jeder andere Import ist ein Befund“ bis „Schichten erlauben.“:

> Dazu führt sie das Paket von `blf-api` und die Pakete der Typmodule, damit ein Typmodul in Java dasselbe importieren
> darf wie eines in Kotlin. Dass ein Typmodul aus `blf-api` allein die Annotationen, den Provider und die Beschreibung
> nutzt (SPEC-253), hält das Review; die Kante zu einem anderen Typmodul hält die Allowlist der Build-Datei. Jeder
> andere Import ist ein Befund, auch ein Wildcard-Import eines JDK-Pakets und ein Import aus der
> Kotlin-Standardbibliothek: Ihre Typen sind in Kotlin ohne Import sichtbar und tragen keinen Eintrag; die Abhängigkeit
> von der Standardbibliothek in der Build-Datei bleibt zulässig.

Die Folgepflicht zum Reviewer-Skill und der Re-Evaluierungs-Trigger zu `allowed_imports` nennen dann „noch zu `blf-api`
noch zu den Typmodulen“.

**F-5**, SPEC-076, statt „ein Ausdruck in einer Kotlin-Vorlage (`${…}`) zählt als Code“:

> in einem Ausdruck einer Kotlin-Vorlage (`${…}`) treffen die Textmuster, ein ausgeschriebener Name einer Technik ohne
> Textmuster bleibt dort unentdeckt

**F-6**, ADR Nr. 2 a): „Der Eintrag zu `ARCH-NEG-43` … bleibt ohne den Schalter“ wird

> Der Eintrag zu `ARCH-NEG-43` steht noch nicht in `.a-check.yml`; wer ihn baut, setzt den Schalter dort nicht, denn er
> sucht auch `"sslfactory"` und `"socketFactory"`

**F-7**, Zeile der Historie (nach dem Einarbeiten der übrigen Befunde):

```text
| 2026-12-22 | Architekturprüfung: Namen in Kotlin-Zeichenketten sind kein Befund der Textmuster, Grenze beim Import aus Java, Pakete von `blf-api` und der Typmodule in der Importliste, vier gesperrte Schlüssel, Quelldatei ohne Schicht als Befund, Beispiele dazu (SPEC-057, SPEC-076, SPEC-080, SPEC-082, SPEC-113 Anm. 2, SPEC-253 Nr. 1 a), SPEC-279 Nr. 2 und Nr. 4) ([LH-FA-01](lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code), [LH-QA-04](lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung), [LH-QA-19](lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung)) |
```

**F-8**, Orakel von `SEC-26` (a); „das Orakel bleibt“ in der Folgepflicht der ADR entfällt:

> (a) `architecture-check` endet mit Exit 1 und je einer Befundzeile für die Abhängigkeit in der Build-Datei und für den
> Import in der Quelldatei des Typmoduls

**F-9**, falls slice-075 zuerst auf `main` liegt, ADR Nr. 7 b):

> **Logik im Typmodul** (Methoden mit Rumpf, `init`-Blöcke, Getter mit Rumpf, SPEC-253 Nr. 1 b)): **gemindert.** Ein
> Test in `make test` hält die Regel
> ([ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
> Nr. 3 a)). `architecture-check` meldet sie nicht. Trigger: ein Typmodul trägt Logik, die der Test durchließ
> (ein Fall).

Dazu entfallen die Konsequenz „Logik im Typmodul, Nr. 7 b)“ und der Satz „Die Logik im Typmodul hat bis zum Test keine
Fitness Function“; die Tabelle bekommt eine Zeile für den Test. In der Folgepflicht zum Reviewer-Skill entfällt die
Logik im Typmodul, in der Tabelle der Ablösung (Zeile Nr. 7) „Logik offen und akzeptiert“.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Regeln, die in Texten suchen (alle Einträge unter `constructs` und `forbidden_constructs`, SPEC-076, SPEC-082, SPEC-279 Nr. 4) | geprüft: Literale sucht allein die Regel zu `ARCH-NEG-43`, die Ausnahme stimmt (`literal-ohne`, `literal-mit`). `ARCH-NEG-41` und `-42` laufen in `make test`. Die Verbotslisten der Worker treffen Zeichenketten weiter |
| Maskierung der Zeichenketten durch a-check | geprüft, ohne Befund: Kein Code verschwindet hinter Anführungszeichen, Rohtext oder Kommentarzeichen in Text (P-5) |
| Importliste gegen SPEC-254 und [ADR-0133](../plan/adr/0133-selbstbeschreibende-typmodule-und-mitgelieferte-angaben-zum-nativen-image.md) | geprüft: Alle Datentypen gedeckt; Beschreibung und Provider liegen in `blf-api`, die erzeugte Beschreibung im Paket der Klasse. Enger nur nach F-3 |
| Eintrag für das Paket von `blf-api` | geprüft: gedeckt durch [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) (Java-Typen). Kotlin darf über die Schichten dasselbe (P-9), die Aussage der ADR stimmt |
| Java-Import, Allowlist | geprüft: `api`-Kanten führen nur zu `blf-api`, `blf-model`, `open-iam-api`, `open-iam-domain` und `blf-testing`; heute entsteht darüber keine verbotene Schichtkante. Rolle im eigenen Modul wird auch in Java gemeldet (P-7). Rest nach F-2 |
| Zeitgrenze | geprüft: Mediane aus `zeit.txt` nachgerechnet (6,04 s, 7,11 s, 1,17 s). Die ADR nennt den Trigger eingetreten, hebt die Grenze nicht an und verschweigt den eigenen Anteil nicht |
| Vier gesperrte Schlüssel, `coverage: fail` | geprüft, ohne Befund: beides verschärft |
| Übrige Folgestellen der Spezifikation (Suche nach „Sperrliste“, `ignore_symbols`, „Schicht“, „Textmuster“, `architecture-check`) | geprüft, ohne weitere Stelle; SPEC-279 Nr. 4 und SPEC-253 Nr. 1 a) stimmen mit der ADR überein |
| Decken-Regel | geprüft, ohne Befund: Der Entwurf nennt weder ADR noch Slice |
| Überschneidung mit slice-075 | geprüft: kein inhaltlicher Widerspruch. Beide ändern SPEC-076 d) und den Vorspann der Beispiele in SPEC-082 an benachbarten Zeilen; beim Merge gelten beide Fassungen zusammen |

Nicht gefahren: `make gates`, `lauf.sh` als Ganzes und eine Zeitmessung ohne Last.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 7 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Lockerung nicht als solche benannt · Schutzwirkung weiter zugesagt als belegt ·
Gleichbehandlung von Kotlin und Java unvollständig · zwei Stellen derselben Festlegung ohne Abgleich · Grenze nur in
einem der beiden Texte · Soll als Bestand beschrieben · Historie-Zeile fehlt · Orakel unterscheidet die Eingaben nicht ·
Folgetext ohne Träger · eingetretener Trigger ohne Träger

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2. Beide verlangen Text, keine andere Entscheidung: Der Operator gibt sonst eine
Lockerung frei, die die ADR verneint, und einen Schutz, den es für Java nicht gibt. Nach der Annahme ist der Text nicht
mehr änderbar. Die LOW blockieren nicht; der Verfasser nimmt sie sinnvoll im selben Zug mit, F-9 je nach Reihenfolge.

**Übergabe:** Findings gehen an den Architect (Verfasser). Nach dem Einarbeiten genügt eine Nachschau der geänderten
Stellen.

## Nachtrag: Nachschau — 2026-12-22

**Gegenstand:** `git diff b8639bbdc..5b4a3775d` (Belege, ADR, Spezifikation). Der Verfasser hat neu entschieden:
`strings: ignore` kommt an keinen weiteren Eintrag; es bleiben drei Schalter und keine Lockerung.

| Befund | Stand | Beleg |
|---|---|---|
| F-1 | geschlossen | Die Lockerung entfällt mit dem Schalter (Nr. 3 f)). `zeichenkette-neu` meldet dieselben sieben Zeilen wie `zeichenkette-alt`, darunter `loadClass("java.net.Socket")` im Typmodul. „An keiner weicher“ stimmt jetzt. |
| F-2 | geschlossen | ADR und SPEC-076 nennen die Rolle hinter einer erlaubten Kante als Sache des Reviews; `java-rolle` belegt es. |
| F-3 | geschlossen | Pakete der Typmodule in der Liste, `typmodul-liste` lässt `JavaEigen.java` zu, `typmodul-liste-ohne-api` meldet es. |
| F-4 | geschlossen | SPEC-076 d) beschränkt den Wildcard-Befund auf JDK-Pakete und gibt den Rest dem Review. |
| F-5 | geschlossen | SPEC-076 nennt die Grenze der Vorlage. |
| F-6 | geschlossen | Nr. 3 f) sagt, dass der Eintrag zu `ARCH-NEG-43` noch fehlt. |
| F-7 | geschlossen | Zeile der Historie vorhanden, ohne ADR und Slice. |
| F-8 | geschlossen | `SEC-26` (a) verlangt je Eingabe einen Befund, siehe unten. |
| F-9 | geschlossen | Nr. 7 b) gilt vor und nach dem Test aus slice-075. |

**`SEC-26` (a) mit der Methode:** trägt. `architecture-check` sieht Methoden mit Rumpf nicht; SPEC-253 Nr. 1 b) gibt sie
einem Test, slice-075 baut ihn. Das Orakel weist jetzt jeder der drei Eingaben ihre Prüfung zu. Solange der Test nicht
auf dem Hauptzweig liegt, kann `SEC-26` nicht `PASS` werden, und `THR-031` bleibt offen; so sagt es auch die ADR.

**Neu, blockiert nicht:**

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-11 | LOW | Die ADR zählt den zur Laufzeit zusammengesetzten Namen zu dem, was im Typmodul unentdeckt bleibt; SPEC-076 d) und SPEC-113 Anm. 2 führen ihn nicht. | SPEC-113 `THR-031` | SPEC-113 Anm. 2 „und ein inferierter Typ“ | nein — Review | Grenze nur in einem der beiden Texte |

Wortlaut für beide Stellen, statt „ein über Zeilen umbrochener Name und ein inferierter Typ“:

> ein über Zeilen umbrochener Name, ein inferierter Typ und ein zur Laufzeit zusammengesetzter Name

Die Mediane aus `zeit.txt` sind nachgerechnet (5,55 s, 6,45 s, 1,16 s) und stimmen mit der ADR überein.

**Hinweis zur Reihenfolge:** Der Plan von slice-078 sieht `strings: ignore` an zwei neuen Einträgen vor. Das
widerspricht Nr. 3 f) und SPEC-076; der Befund steht im Bericht zu slice-078 und ändert an dieser ADR nichts.

**Verdikt der Nachschau:** Merge-blockierend: nein. Die ADR und der Spezifikationsentwurf sind vorlagereif.
