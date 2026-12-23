# ADR-0176: Eigene Typen einer Fachdomäne für Erweiterungen freigeben

**Status:** Accepted

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) a), c),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) b), i),
[LH-FA-07](../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich),
[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
[ADR-0002](0002-code-first-objektmodell.md) — teilweise abgelöst, siehe `Supersedes`

**Supersedes:** [ADR-0002](0002-code-first-objektmodell.md) teilweise, im letzten Absatz der Entscheidung und in der
Teilentscheidung „Eigene Felder an Framework-Typen“, in drei Punkten: Auch ein Typ außerhalb des Frameworks ist
erweiterbar; ihn gibt das Typmodul frei, das ihn deklariert; erweitern darf jedes andere Typmodul, nicht allein das der
Anwendung. Für Typen des Frameworks bleibt die geschlossene Menge `identity`, `role`, `account` und `access_offer`.
Alles Übrige dort gilt weiter.

**Setzt voraus:** den Textvorschlag zum Lastenheft unten. Ohne ihn widerspricht die Freigabe
[LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c). Unabhängig ist sie von
[ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md): Der Teil zu geschützten Typen ist
gekennzeichnet und gilt allein, wenn beide angenommen sind.

**Schärft:** [SPEC-253](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung) Nr. 8 und 9; weitere
Stellen im Entwurf: `SPEC-024`, `SPEC-366` Nr. 1 a),
[`LH-FA-01.a`](../../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung), `SPEC-085`,
`SPEC-255`; [`ARC-063`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Eine Fachdomäne außerhalb des Frameworks deklariert eigene Typen, etwa Endpunkte. Eine Anwendung, die sie einbindet,
will daran eigene Felder führen, etwa eine Kostenstelle. Heute geht das allein an vier Typen des Frameworks; jede
Freigabe an einem anderen Typ weist die Registrierung ab. Die Anwendung müsste das Typmodul der Fachdomäne ändern oder
einen zweiten Typ mit einer Beziehung daneben führen.

**Technik oder Zusage:** Beides.
[LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c) nennt allein Typen, die das
Framework liefert und freigibt, und sein Negative-Kriterium weist jede andere Erweiterung ab. Das ist eine neue Zusage;
der Text dazu steht getrennt unten.

## Entscheidung

Wir wählen **die vorhandene Typerweiterung auch für Typen, die ein anderes Typmodul selbst freigibt**. Es gibt keine
neue Annotation, keinen neuen Port, keinen Zustand und keinen Fehlercode.

- **Freigabe:** Allein die Typklasse selbst trägt `@Extensible`. Ohne sie ist ein Typ nicht erweiterbar. Niemand gibt
  einen fremden Typ frei.
- **Typen des Frameworks:** Kein weiterer wird erweiterbar. Freigegeben bleiben genau `identity`, `role`, `account` und
  `access_offer`. An jedem anderen Typ mit `@Managed` weist die Registrierung `@Extensible` ab. Ein neuer verwalteter
  Typ braucht dafür also weiter eine Entscheidung.
- **Wer erweitert:** jedes andere Typmodul als das deklarierende, also die Anwendung und auch eine andere Fachdomäne.
  Das gilt ebenso für die vier Typen des Frameworks (Frage 1). Im selben Typmodul wird ein Typ geändert, nicht
  erweitert. Die Typregistratur unterscheidet Fachdomäne und Anwendung nicht. Welche Typmodule eine Installation
  enthält, bestimmt die Anwendung, die sie einbindet.
- **Mehrere Erweiterungen** desselben Typs sind zulässig. Gleiche Feldnamen weist die Registrierung ab, wie heute.
- **`x_`:** Der Präfix gehört den Erweiterungen. Ein Typ mit `@Extensible` deklariert keinen Namen damit; das prüft die
  Registrierung. So kann ein neues Feld der Fachdomäne nie mit einer Erweiterung zusammenstoßen. Ein Typ ohne Freigabe
  darf `x_` weiter verwenden.
- **Unverändert** gelten: nur nullbare Felder, keine Relationen, nichts überschreiben oder entfernen, ein Snapshot und
  eine Tabelle, Regeln, Eindeutigkeit und Pseudonymisierung wie bei jedem Feld. Auch das Löschen: Leitet die Fachdomäne
  aus einem Feld der Erweiterung einen Bedarf ab, entfällt er mit seinem Objekt wie jeder andere
  ([ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md)).
- **Nicht erweiterbar** sind Datensätze, die keine Typen sind: die internen des Frameworks und die eigenen eines Moduls
  nach [ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md).
- **Nachträgliche Freigabe** ändert den Snapshot nicht und braucht keine Migration, solange der Typ kein Feld mit `x_`
  führt.
- **Rücknahme:** Entfällt `@Extensible` in einer neuen Version, solange eine Erweiterung besteht, startet die
  Installation nicht, und Daten ändern sich nicht. Die Anwendung entfernt zuerst ihre Erweiterung. Das ist eine
  inkompatible Änderung mit ihrer eigenen Migration, wie heute bei einem Typ des Frameworks.
- **Geschützte Typen** (nur mit [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md)): Felder einer
  Erweiterung umgehen den Wächter nicht. Die Fachdomäne genehmigt sie mit Name und Wert, auch wenn sie deren Bedeutung
  nicht kennt; was die Genehmigung nicht nennt, weist der Wächter ab. Er vergleicht dafür die vollständige Form des
  Objekts, nicht die Sicht seiner eigenen Typklasse: Diese kennt die Felder nicht. Eine Genehmigung kann so auch
  personenbezogene Werte einer Erweiterung enthalten; sie steht in einem eigenen Datensatz der Fachdomäne und wird mit
  ihm beim Löschen des Objekts entfernt. Berechnete und pseudonymisierte Attribute sind dort auch in einer Erweiterung
  unzulässig; das legt [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) schon fest.

**Geprüfte Abläufe** — gesucht nach unbemerkt geöffneten Typen, verlorenen Werten und umgangenen Prüfungen:

| Ablauf | Ergebnis | Fall |
|---|---|---|
| Fachdomäne gibt Typ frei, zwei Typmodule erweitern ihn | ein Typ, alle Felder nutzbar | `E2E-068` (a) |
| Fachdomäne ändert das Objekt über ihre eigene Klasse | Felder der Erweiterung bleiben | `E2E-068` (a) |
| Erweiterung eines nicht freigegebenen oder verwalteten Typs | Start scheitert | `E2E-068` (b) |
| Verwalteter Typ trägt versehentlich `@Extensible` | Registrierung scheitert | Unit-Test |
| Neue Version der Fachdomäne führt ein Feld mit `x_` ein | Start scheitert | `E2E-068` (b) |
| Neue Version nimmt die Freigabe zurück | Start scheitert, Daten unverändert | `E2E-068` (c) |
| Nur ein Feld der Erweiterung ändert sich am geschützten Typ | ohne Genehmigung abgewiesen | `E2E-065` |

## Fragen an den Operator

1. **Wer darf einen freigegebenen Typ erweitern?** Mit der empfohlenen Fassung darf es **nicht nur die Anwendung,
   sondern auch jede andere Fachdomäne**, die die Anwendung einbindet. Das betrifft auch die vier freigegebenen Typen
   des Frameworks: `identity`, `role`, `account` und `access_offer`. Eine Netz-Fachdomäne könnte also etwa an der
   Identität ein Feld `x_net_zone` führen. Das heutige Lastenheft nennt allein die Anwendung.

   In beiden Fassungen gilt: Eine Erweiterung ergänzt nur nullbare Felder mit `x_` und ändert, überschreibt oder
   entfernt kein vorhandenes. Welche Module eine Installation enthält, bestimmt die Anwendung.

   | Fassung | Folge für den Betrieb | Folge für Technik und Fälle |
   |---|---|---|
   | **1a — Anwendung und andere Fachdomänen (empfohlen)** | Eine Fachdomäne bringt ihre Felder selbst mit. Wer sie einbindet, bekommt sie an jedem Objekt des Typs, in jedem Mandanten, auch an der Identität; sie können Personendaten tragen und werden mit dem Objekt gelöscht. Sie wieder zu entfernen ist eine inkompatible Änderung mit Migration. Zwei Fachdomänen mit demselben Feldnamen schließen einander aus | Kein neues Element; der Entwurf unten gilt wie geschrieben |
   | 1b — allein die Anwendung | Jedes fremde Feld steht im Typmodul der Anwendung und damit in ihrer Hand. Braucht eine Fachdomäne ein Feld an einem Typ des Frameworks oder einer anderen Fachdomäne, muss jede Anwendung es selbst deklarieren, oder die Fachdomäne führt einen eigenen Typ mit Beziehung | Neu zu bauen: Die Typregistratur kann Anwendung und Fachdomäne heute nicht unterscheiden. Die Komposition müsste ihr das Typmodul der Anwendung nennen, eine Ergänzung ihrer öffentlichen Schnittstelle, und die Prüfung im Build ebenso. Eine Erweiterung aus einem anderen Typmodul wäre `TYPE_REGISTRATION_INVALID`. Jede Anwendung mit einer Erweiterung müsste die Angabe nachtragen, sonst startet sie nicht mehr |

   Bei 1b ändern sich außerdem:
   - im Lastenheft: Die Sätze zu „auch ein anderes fachliches Modul“ in c), im Happy Path und im Glossar entfallen; das
     Erweiternde bleibt das Typmodul der Anwendung;
   - in `E2E-068`: In (a) erweitert allein die Anwendung. Die Erweiterung durch das dritte Typmodul wandert als
     Abweisung nach (b), je an einem Typ der Fachdomäne und an `identity`. Der doppelte Feldname wird mit zwei
     Erweiterungsklassen der Anwendung geprüft. Rote Mutation: „Eine Erweiterung aus einem fremden Typmodul gelingt“;
   - im Kopf dieser ADR: der dritte Punkt der Ablösung entfällt.

   Die ADR wird dann vor der Annahme so geändert und noch einmal gelesen.
2. **Lastenheft:** Annahme des Textvorschlags unten in der gewählten Fassung, als eigene Änderung mit der dann nächsten
   freien Version.
3. **Technik:** Annahme dieser Entscheidung. Ohne 2 entfällt sie; dann bleibt der Weg über einen eigenen Typ mit
   Beziehung. Teil e) des Entwurfs gilt erst, wenn auch
   [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) angenommen ist.

## Textvorschlag zum Lastenheft

Angenommen in der Fassung 1a und als Version 0.121.0 ins Lastenheft übernommen; maßgeblich ist seitdem sein Text. Die
Links stehen nur hier; im Lastenheft stehen die Kennungen ohne Link.

**Einleitung,** Ende des Satzes:

> … aus dem Typmodul der Anwendung, aus den Typmodulen seiner fachlichen Module und aus denen fachlicher Module
> außerhalb des Frameworks ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)).

**c), am Ende angefügt:**

> Dasselbe gilt für einen Typ eines fachlichen Moduls außerhalb des Frameworks
> ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)), den dieses Modul freigibt:
> Er ist erweiterbar, ohne dass das Modul geändert wird, und die Erweiterung verändert, überschreibt oder
> entfernt kein Feld des Moduls. Ein Typ, den das Modul, das ihn deklariert, nicht freigibt, ist nicht erweiterbar.
> Einen freigegebenen Typ, auch einen des Frameworks, kann außer der Anwendung auch ein anderes fachliches Modul
> erweitern, das die Anwendung einbindet.

**Neue Kriterien:**

> - **Happy Path (Typerweiterung, Modul außerhalb des Frameworks):** Gegeben: Ein fachliches Modul außerhalb des
>   Frameworks gibt einen eigenen Typ für Erweiterungen frei, und das Typmodul der Anwendung und das eines weiteren
>   fachlichen Moduls deklarieren dazu je ein weiteres nullbares Feld. Wenn: das Framework mit diesen Typen
>   initialisiert wird und das Modul danach ein Objekt ändert, dessen Felder der Erweiterungen gesetzt sind. Dann: Die
>   Felder gehören zum Snapshot des Typs und sind nutzbar wie jedes andere, weder Framework noch Modul wurden geändert,
>   und die Änderung lässt die Werte der Felder unverändert.
> - **Negative (Typerweiterung, Freigabe entfällt):** Gegeben: Eine Erweiterung eines Typs, den das deklarierende Modul
>   in einer neuen Version nicht mehr freigibt. Wenn: die Erweiterung registriert wird. Dann: Die Registrierung wird mit
>   einem strukturierten Fehler samt Feldpfad abgewiesen, die Initialisierung scheitert (fail-closed), und kein
>   Bestandsobjekt ist geändert.

**Folgestellen:** Im bestehenden Kriterium „Negative (Typerweiterung)“ steht statt „ein Feld des Frameworks
überschreibt“: „ein Feld des erweiterten Typs überschreibt“, statt „mit einem Feldnamen des Frameworks kollidiert (auch
nach einem Versionssprung des Frameworks)“: „mit einem Feldnamen des erweiterten Typs kollidiert (auch nach einem
Versionssprung des Moduls, das ihn deklariert)“, und statt „den das Framework nicht freigibt“: „den das Modul, das ihn
deklariert, nicht freigibt“. Out-of-Scope: „von Feldern des Frameworks oder des freigebenden Moduls durch eine
Typerweiterung“. Glossar „Typmodul“: „von der Anwendung und von fachlichen Modulen“. Glossar „Typerweiterung“:

> Zusätzliche Felder eines freigegebenen Typs, deklariert im Typmodul der Anwendung oder eines anderen fachlichen Moduls
> als dessen, das den Typ deklariert; sie werden mit den Feldern des Typs zu einem Typ mit einem Snapshot und einer
> Tabelle zusammengeführt ([LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code))

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| Eigener Typ der Anwendung mit Beziehung zum Typ der Fachdomäne (heute möglich) | Nichts zu bauen, kein neuer Text im Lastenheft | Zwei Objekte je Endpunkt; Löschen und Eindeutigkeit über beide muss die Anwendung selbst sichern |
| Freies Zusatzfeld der Fachdomäne für beliebige Werte | Keine Freigabe nötig | Ohne Typprüfung, Eindeutigkeit und Pseudonymisierung je Feld; widerspricht der typisierten Deklaration |
| Geschlossene Menge je Fachdomäne im Framework verlängern | Prüfung bleibt eine Liste | Jede Fachdomäne bräuchte ein Release des Frameworks |
| Jeder Typ ist ohne Freigabe erweiterbar | Einfachste Regel | Verwaltete und geschützte Typen wären unbemerkt offen; das deklarierende Modul könnte Namen nicht mehr sicher vergeben |
| **Freigabe durch das deklarierende Typmodul (gewählt)** | Vorhandener Weg, bewusste Freigabe | Freigabe bindet: Rücknahme bricht Installationen mit Erweiterung |

## Konsequenzen

- Positiv: Eine Anwendung ergänzt Felder an Typen einer Fachdomäne, ohne deren Module zu ändern.
- Negativ: Eine Freigabe ist eine dauerhafte Zusage der Fachdomäne. Ihre Rücknahme und ein nachträgliches `@Extensible`
  an einem Typ, der schon ein Feld mit `x_` führt, brauchen eine Migration. Die Anwenderdokumentation sagt das.
- Negativ, akzeptiert: Erweitern zwei fremde Module denselben Typ mit demselben Feldnamen, startet die Installation
  nicht, und keines der beiden lässt sich von der Anwendung umbenennen. Wer eine Erweiterung ausliefert, nimmt deshalb
  ein eigenes Kürzel in den Namen (`x_<kürzel>_…`). Eine Pflicht entsteht nicht; der Fehler zeigt sich im Build.
- Negativ, akzeptiert: Dass der Wächter einer Fachdomäne nicht genehmigte Felder abweist, kann das Framework nicht
  erzwingen; es ist Pflicht der Fachdomäne wie der übrige Vergleich.
- Folgepflicht: Anwenderdokumentation für Fachdomänen: Freigabe, `x_`, Rücknahme und Genehmigung fremder Felder.
- Mit der Annahme vermerkt der ADR-Index bei [ADR-0002](0002-code-first-objektmodell.md) die teilweise Ablösung.

## Fitness Function

| Tooling | Regel | Make-Target |
|---|---|---|
| E2E | `E2E-068`; mit geschützten Typen ein Teilfall in `E2E-065` | `make e2e-embedded` |
| Unit-Test der Registrierung | Freigabe an verwalteten Typen, `x_`, dasselbe Typmodul, Reihenfolge der Typmodule | `make test` |

## Entwurf der Spezifikation

Mit der Annahme in die Spezifikation übernommen, ausgenommen Teil e); maßgeblich ist seitdem ihr Text. Teil e) und der
Teilfall in `E2E-065` stehen aus, bis auch [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md)
angenommen ist. Stellen, die der Entwurf nicht nennt, sind dabei nachgezogen: die Aufzählung der Typmodule in
[`LH-FA-01.a`](../../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung) und die Zuordnung zu
den Anforderungen.

**SPEC-253 Nr. 8,** Einleitung sowie a), b), c) (a), (c), (d) und d) lauten:

> 8. **Erweiterung eines Typs:** Ein Typmodul gibt einen Typ, den es deklariert, mit `@Extensible` an seiner Typklasse
>    frei; ohne sie ist der Typ nicht erweiterbar. Von den Typen des Frameworks sind genau `identity`, `role`, `account`
>    und `access_offer` freigegeben. An jedem anderen Typ mit `@Managed` ist `@Extensible` `TYPE_REGISTRATION_INVALID`
>    mit dem Feldpfad `typeId`. Die internen Datensätze des Grundschemas und die eigenen Datensätze eines Moduls sind
>    keine Typen und nicht erweiterbar.
>    - a) Ein Typ wird nicht im selben Typmodul erweitert, sondern geändert: Eine Erweiterung, deren Provider (Nr. 4 a))
>      auch den Zieltyp nennt, ist `TYPE_REGISTRATION_INVALID` mit dem Feldpfad `typeId`. Die Typregistratur
>      unterscheidet das Typmodul der Anwendung nicht von dem eines fachlichen Moduls außerhalb des Frameworks. Welche
>      Typmodule eine Installation enthält, bestimmt die Anwendung.
>    - b) Ein freigegebener Typ wird mit einer Datenklasse in einem anderen Typmodul erweitert, die
>      `@ExtendsType(typeId = "identity")` trägt: …
>    - c) (a) Die `attributeId` einer Erweiterung beginnt mit `x_` (Setzung dieser Spezifikation). Das Framework vergibt
>      nie einen Namen mit diesem Präfix, und ein Typ mit `@Extensible` deklariert keinen, sonst
>      `TYPE_REGISTRATION_INVALID` mit dem Feldpfad `typeId.attributeId`. So kollidiert ein späteres Attribut des Typs
>      nicht mit einer Erweiterung.
>    - c) (c) … ein Attribut mit dem Namen eines Attributs des erweiterten Typs (Überschreiben), `@Extensible` an einer
>      Klasse mit `@ExtendsType` …
>    - c) (d) Attribute des erweiterten Typs sind nicht überschreibbar, nicht änderbar und nicht entfernbar.
>    - d) Dieselbe Prüfung läuft bei jeder Registrierung; eine neue Version des Frameworks oder des deklarierenden
>      Typmoduls, die den Zieltyp nicht mehr freigibt oder ein Attribut mit dem Namen einer Erweiterung einführt, wird
>      bei der Registrierung fail-closed erkannt …

Neu, allein mit der Annahme von [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md):

>    - e) **Geschützter Typ:** Ist der erweiterte Typ geschützt (Nr. 12 e)), `identity` ist es nicht, deckt eine
>      Genehmigung auch die Erweiterungsattribute. Die Fachdomäne nimmt sie mit `attributeId` und Wert auf, auch wenn
>      ihr Typmodul sie nicht kennt. Der Wächter vergleicht `properties` (SPEC-001), nicht die Sicht der eigenen
>      Typklasse (Nr. 9), und weist ein gesetztes, geändertes oder entferntes Erweiterungsattribut, das die Genehmigung
>      nicht so nennt, mit `MANAGED_TYPE_WRITE_REJECTED` ab.

**SPEC-253 Nr. 9:** Statt „die Attribute des Frameworks“ steht „die Attribute des Typs“, statt „im Typmodul der
Anwendung“ „in ihrem Typmodul“, statt „wie die Klasse des Frameworks“ „wie die Typklasse“.

**SPEC-366 Nr. 1 a),** nach dem Satz zu Vorher und Nachher; er gilt auch ohne geschützte Typen:

> Beide tragen alle Attribute des Objekts, auch die einer Erweiterung (SPEC-253 Nr. 8), gleich über welche Sicht der
> Aufruf schreibt.

**SPEC-024:** statt „der Erweiterungen von Framework-Typen“ „der Erweiterungen von Typen“.

**SPEC-255 Nr. 1,** letzter Satz: „die Attribute des Typs und die Erweiterungen“.
[`LH-FA-01.a`](../../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung): „Ein erweiterter Typ
ergibt einen Snapshot“.

## Fälle

| Fall | Inhalt |
|---|---|
| `E2E-068` | Testfachdomäne mit eigenem Typmodul und Anwendung mit einem weiteren. (a) Der Typ ist freigegeben; Anwendung und ein drittes Typmodul erweitern ihn um je ein Feld, eines mit `@Unique`, das dritte auch `identity`: Initialisierung endet `READY`, Snapshot, Objektport und Regel kennen beide Felder. Die Fachdomäne ändert ein Objekt über ihre eigene Typklasse: beide Werte bleiben. Zweites Objekt mit gleichem Wert: `UNIQUENESS_VIOLATED`. (b) Je Lauf `TYPE_REGISTRATION_INVALID` mit Feldpfad, kein Snapshot: Typ ohne `@Extensible`; `org_unit`; freigegebener Typ mit einem Attribut `x_a`; zwei Typmodule mit demselben Feldnamen; Pflichtfeld; Erweiterung im Typmodul der Fachdomäne selbst. (c) Bestand aus (a), danach dieselbe Komposition ohne `@Extensible`: `TYPE_REGISTRATION_INVALID`, Datenhaltung unverändert; wieder mit Freigabe: Werte lesbar. Danach Komposition ohne die Erweiterung: Der Vergleich der Snapshots meldet das entfernte Feld als inkompatibel |
| `E2E-065` (nur mit geschützten Typen) | Zusätzlich im Teil Genehmigung: Eine Änderung allein an einem Erweiterungsattribut ohne Genehmigung und mit einer, die es nicht nennt: abgewiesen; mit Name und Wert genehmigt: gelingt. Im Teil Einrichtung: `@Calculated` und `@Pseudonymized` an einer Erweiterung: `TYPE_REGISTRATION_INVALID` |
| Unit-Test der Registrierung | `@Extensible` an einem Typ mit `@Managed` außerhalb der vier: abgewiesen. Typ ohne Freigabe mit `x_a`: registriert. Zwei Erweiterungen in beiden Reihenfolgen der Typmodule: gleiche Version |

Der bisherige Fall der Unit-Tests, der `@Extensible` an einem Typ der Anwendung abweist, entfällt; der Fall zu
`@Extensible` an einer Erweiterungsklasse bleibt. Die Unit-Tests zu ungültigen Erweiterungen legen Typ und Erweiterung
in zwei Provider, weil sonst der kleinere Feldpfad `typeId` der neuen Regel gemeldet wird und den geprüften Fehler
verdeckt. `E2E-060` bleibt; er prüft `@Extensible` nicht.

## Rote Mutationen

| Mutation | Fall |
|---|---|
| Eine Erweiterung gelingt auch ohne `@Extensible` | `E2E-068` (b), (c) |
| `@Extensible` gilt an jedem Typ mit `@Managed` | Unit-Test |
| Ein Attribut `x_a` am freigegebenen Typ wird angenommen | `E2E-068` (b) |
| Das Verbot von `x_` gilt auch ohne Freigabe | Unit-Test |
| Die Prüfung auf dasselbe Typmodul entfällt | `E2E-068` (b) |
| Die Sicht der Fachdomäne leert unbekannte Attribute | `E2E-068` (a) |
| Der doppelte Name wird allein innerhalb einer Erweiterung geprüft | `E2E-068` (b) |
| `@Extensible` an der Erweiterungsklasse gibt den Zieltyp frei, bei einem Typ ohne eigene Freigabe | Unit-Test |
| Der Wächter übergeht Attribute, die er nicht kennt | `E2E-065` |
| Der Kern übergibt dem Wächter nur die Attribute der Typklasse | `E2E-065` |

## Sicht

`ARC-063` nennt Typmodule „je eines der Anwendung, der IAM-Module mit Typen, der Entscheidungskomponente und fachlicher
Module außerhalb des Frameworks“, ebenso der Einleitungssatz des Abschnitts zur Typregistrierung und die beiden
Diagramme, die `ARC-063` zeigen; „das Typmodul der Anwendung kann freigegebene Framework-Typen erweitern“ wird zu „ein
Typmodul kann freigegebene Typen eines anderen erweitern“. Dieselbe Änderung im Abschnitt zur Typregistrierung a). In
der Tabelle der Regeln steht „ein freigegebener Typ wird nur erweitert, nie verändert“.

## Gesucht nach

`@Extensible`, `@ExtendsType`, `erweiterbar`, `Typerweiterung`, `Framework-Typ`, `Erweiterungsattribut`,
`Erweiterungsklasse`, `x_`, `@Managed`, `ARC-063`, in Lastenheft, Spezifikation und Sicht. Gelesen:
[LH-FA-01](../../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), Glossar,
[`LH-FA-01.a`](../../../spec/specification.md#lh-fa-01a--typregistrierung-und-snapshot-ableitung), `SPEC-121` Nr. 1,
`SPEC-253`, `SPEC-254`, `SPEC-255`, `SPEC-256` Nr. 1 bis 6, `SPEC-366` Nr. 1, `SPEC-646` Nr. 1, `SPEC-024`, die Fälle
`E2E-030`, `E2E-035`, `E2E-036` und `E2E-060`, dazu die Entwürfe von
[ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md),
[ADR-0179](0179-arbeitsbereich-eines-externen-moduls.md) und
[ADR-0182](0182-loeschumfang-in-der-provisionierungsbibliothek.md). Die geschlossene Menge steht allein in `SPEC-253`
Nr. 8; `SPEC-121` führt sie nicht auf.

## Trigger für Re-Evaluierung

- Zwei ausgelieferte Module erweitern denselben Typ mit demselben Feldnamen, und eine Anwendung braucht beide.
- Eine Fachdomäne will eigene Relationen an ihrem Typ durch Anwendungen ergänzen lassen.

Ort für beide: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`; bis dahin Teil des Entwurfs zu
  [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md).
- 2026-12-23: Befunde F-1 bis F-6 des Reviews eingearbeitet: Lastenheft-Text, Technik und Reichweite der Ablösung nennen
  dieselben Erweiternden, und der Operator wählt, ob auch andere Fachdomänen dazugehören.
- 2026-12-23: `Accepted` durch den Operator, Frage 1 mit 1a. Teil e) des Entwurfs gilt erst mit
  [ADR-0174](0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md).

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
