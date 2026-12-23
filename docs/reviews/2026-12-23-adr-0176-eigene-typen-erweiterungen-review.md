# Review-Report: ADR-0176 (eigene Typen einer Fachdomäne für Erweiterungen freigeben) — 2026-12-23

**Review-Art:** Design — Entwurf gegen Lastenheft, Spezifikation, Bestand und die Nachbar-ADRs.

**Gegenstand:** [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) in `9563657c4` auf dem Zweig
`plan-start`, Textvorschlag zum Lastenheft und Technik getrennt.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) und das Glossar
- SPEC-024, SPEC-085, SPEC-121, SPEC-253 Nr. 1 bis 12, SPEC-255, SPEC-366 Nr. 1 a), ARC-063
- [ADR-0002](../plan/adr/0002-code-first-objektmodell.md), Entwurf von
  [ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) in `234daf451`
- Bestand: Typregistratur in `blf-catalog` mit ihren Tests, `MutationGuard` in `blf-api`

Alle Abläufe sind aus Text und Quelltext hergeleitet, keiner ist ausgeführt.

---

## A. Findings

„Blockiert“ heißt: vor der Vorlage an den Operator einarbeiten. Die übrigen Befunde kann der Verfasser mitnehmen.

| ID | Teil | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|---|
| F-1 | Lastenheft | HIGH, blockiert | Der Text nennt als Erweiternden allein die Anwendung, die Technik lässt jedes andere Typmodul zu. Ablauf: Eine Fachdomäne liefert ein Typmodul, das `identity` um ein Feld erweitert. Nach dem Entwurf zu SPEC-253 Nr. 8 b) startet die Installation. Nach c) und dem Glossar „Typerweiterung“ steht das Recht allein dem Typmodul der Anwendung zu. `E2E-068` (a) verlangt sogar ein drittes Typmodul, das erweitert. Die Spezifikation sagt damit mehr zu als das Lastenheft, und der Operator sieht am Text nicht, dass auch fremde Module Felder an der Identität führen dürfen. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) c); Konfliktregel Lastenheft vor Spezifikation | [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) · „Die Anwendung kann ihn erweitern“ gegen „ein anderes Typmodul als das deklarierende“ | ja, `E2E-068` (a) | Technik weiter als die Zusage |
| F-2 | Technik | HIGH, blockiert | Die Ablösung ist zu eng beschrieben. Abgelöst ist „allein die geschlossene Menge“, „alles Übrige gilt weiter“. Weiter gälten damit zwei Sätze, denen der Entwurf widerspricht: Ein Typmodul der Anwendung erweitert, und das Framework gibt mit `@Extensible` frei. Nach der Annahme stünden zwei `Accepted`-ADRs gegeneinander, und ein Review müsste das erweiternde Modul aus `E2E-068` (a) abweisen. Umgekehrt klingt der Satz, als entfiele die Menge ganz; für Typen des Frameworks bleibt sie. | [ADR-0002](../plan/adr/0002-code-first-objektmodell.md), Entscheidung (letzter Absatz) und Teilentscheidung | [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) · Kopf, `Supersedes` | nein, Textvergleich | Reichweite der Ablösung |
| F-3 | Technik | MEDIUM | „Niemand gibt einen fremden Typ frei“ steht in der Entscheidung, aber nicht im Entwurf der Spezifikation. Heute folgt die Abweisung von `@Extensible` an einer Erweiterungsklasse aus der geschlossenen Menge, und die Unit-Tests prüfen sie. Fällt die Menge für fremde Typen weg, fehlt dem Test die Grundlage. | SPEC-253 Nr. 8 c) (c) | [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) · Entwurf zu Nr. 8 | ja, Unit-Test | Regel nur in der ADR |
| F-4 | Technik | MEDIUM | Der Vergleich der vollständigen Form hängt daran, dass der Kern sie übergibt. Das sagt kein Satz ausdrücklich: SPEC-366 Nr. 1 a) nennt „Vorher und Nachher“, nicht deren Umfang. Die Mutation „Der Wächter übergeht Attribute, die er nicht kennt“ ändert den Wächter der Testfachdomäne, also Testcode. Ein Fehler des Kerns bräuchte eine eigene Mutation. | SPEC-366 Nr. 1 a) | [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) · Entwurf zu Nr. 8 e), Rote Mutationen | ja, `E2E-065` | Mutation trifft nicht das Framework |
| F-5 | Lastenheft | LOW | Zwei Kleinigkeiten: Der Text verlinkt über `../../../spec/`, im Lastenheft stehen Kennungen ohne Link. Der Fall „Freigabe fehlt“ steht nach der Änderung in zwei Negative-Kriterien. | [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code) | [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) · Textvorschlag | nein | Form |
| F-6 | Technik | LOW | Folgestellen fehlen: ARC-063 verlöre das Typmodul der Entscheidungskomponente, SPEC-024 spricht nur von Erweiterungen von Framework-Typen, und die bestehenden Unit-Tests legen Typ und Erweiterung in denselben Provider. | ARC-063, SPEC-024, SPEC-253 Nr. 4 f) (4) | [ADR-0176](../plan/adr/0176-eigene-typen-fuer-erweiterungen-freigeben.md) · Sicht, Fälle | ja | Unvollständige Folgestellen |

## B. Wortlaut zu den Befunden

**F-1,** [LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code). Einleitung:

> … aus dem Typmodul der Anwendung, aus den Typmodulen seiner fachlichen Module und aus denen fachlicher Module
> außerhalb des Frameworks
> ([LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)).

Am Ende von c), statt des vorgeschlagenen Absatzes:

> Dasselbe gilt für einen Typ eines fachlichen Moduls außerhalb des Frameworks
> ([LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)), den dieses Modul freigibt:
> Er ist erweiterbar, ohne dass das Modul geändert wird, und die Erweiterung verändert, überschreibt oder entfernt kein
> Feld des Moduls. Ein Typ, den das Modul, das ihn deklariert, nicht freigibt, ist nicht erweiterbar. Einen
> freigegebenen Typ, auch einen des Frameworks, kann außer der Anwendung auch ein anderes fachliches Modul erweitern,
> das die Anwendung einbindet.

Happy Path, in „Gegeben“:

> … und das Typmodul der Anwendung und das eines weiteren fachlichen Moduls deklarieren dazu je ein weiteres nullbares
> Feld.

„Wenn“ und „Dann“ stehen dort in der Mehrzahl („dessen Felder der Erweiterungen gesetzt sind“, „Die Felder gehören …“).

Glossar „Typerweiterung“:

> Zusätzliche Felder eines freigegebenen Typs, deklariert im Typmodul der Anwendung oder eines anderen fachlichen Moduls
> als dessen, das den Typ deklariert; sie werden mit den Feldern des Typs zu einem Typ mit einem Snapshot und einer
> Tabelle zusammengeführt ([LH-FA-01](../../spec/lastenheft.md#lh-fa-01--typisiertes-objektmodell-im-code))

Will der Operator fremden Modulen das Erweitern nicht erlauben, reicht der vorgeschlagene Absatz des Lastenhefts. Dann
müsste die Technik es einschränken. Das kann sie heute nicht, weil die Typregistratur Anwendung und Fachdomäne nicht
unterscheidet.

**F-2,** Kopf:

> **Supersedes:** [ADR-0002](../plan/adr/0002-code-first-objektmodell.md)
> teilweise, im letzten Absatz der Entscheidung und in der Teilentscheidung „Eigene Felder an
> Framework-Typen“, in drei Punkten: Auch ein Typ außerhalb des Frameworks ist erweiterbar; ihn gibt das Typmodul frei,
> das ihn deklariert; erweitern darf jedes andere Typmodul, nicht allein das der Anwendung. Für Typen des Frameworks
> bleibt die geschlossene Menge `identity`, `role`, `account` und `access_offer`. Alles Übrige dort gilt weiter.

In `Bezug:` kommt wie bei den anderen Teilablösungen
„[ADR-0002](../plan/adr/0002-code-first-objektmodell.md) — teilweise abgelöst, siehe `Supersedes`“ hinzu.

**F-3,** SPEC-253 Nr. 8 c) (c), in der Aufzählung:

> `@Extensible` an einer Klasse mit `@ExtendsType`

Der bestehende Fall der Unit-Tests bleibt. Rote Mutation: „`@Extensible` an der Erweiterungsklasse gibt den Zieltyp
frei“, mit einem Typ ohne eigene Freigabe.

**F-4,** SPEC-366 Nr. 1 a), nach dem Satz zu Vorher und Nachher:

> Beide tragen alle Attribute des Objekts, auch die einer Erweiterung (SPEC-253 Nr. 8), gleich über welche Sicht der
> Aufruf schreibt.

Rote Mutation in `E2E-065`: „Der Kern übergibt dem Wächter nur die Attribute der Typklasse“. Der Satz gilt auch ohne
geschützte Typen und kann deshalb unabhängig von
[ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md) stehen.

**F-5:** Im Lastenheft stehen die Kennungen des Wortlauts oben in Klammern und ohne Link.
Das neue Negative-Kriterium heißt „Negative (Typerweiterung, Freigabe entfällt)“ und nennt allein die neue Version;
der fehlende Fall steht im bestehenden Kriterium.

**F-6:** ARC-063: „je eines der Anwendung, der IAM-Module mit Typen, der Entscheidungskomponente und fachlicher Module
außerhalb des Frameworks“; ebenso im Einleitungssatz des Abschnitts zur Typregistrierung. SPEC-024: „der Erweiterungen
von Typen“. Unter „Fälle“: Die Unit-Tests zu ungültigen Erweiterungen legen Typ und Erweiterung in zwei Provider, weil
sonst der kleinere Feldpfad `typeId` der neuen Regel gemeldet wird und den geprüften Fehler verdeckt.

## C. Antworten auf die gestellten Fragen

1. **Lastenheft:** Der Absatz ist eine Anforderung. Er nennt keine Annotation, kein Präfix und keinen Port. Happy Path,
   Negative, Out-of-Scope und die geänderten Teile des bestehenden Kriteriums passen zueinander; das bestehende
   Boundary-Kriterium gilt ohne Änderung mit. Nicht passend ist allein, wer erweitern darf (F-1).
2. **SPEC-253 Nr. 8:** a) ist prüfbar, denn die Registrierung erhält die Provider und nicht nur die Typen. c) (a)
   schließt Zusammenstöße in beide Richtungen aus; `X_` ist schon durch die Namensform ausgeschlossen. Vom Framework
   bleiben genau die vier Typen frei: `role`, `account`, `org_unit`, `access_offer` und `decision_delegation` tragen
   `@Managed`, das kein anderes Modul verwenden darf, und `identity` ist freigegeben. e) siehe Punkt 4.
3. **[ADR-0002](../plan/adr/0002-code-first-objektmodell.md):** Eine neue ADR mit teilweisem `Supersedes` ist der
   richtige Weg, und der alte Text bleibt unverändert. Die Reichweite ist aber falsch beschrieben (F-2).
4. **Geschützte Typen:** Ein Weg am Wächter vorbei ist nicht gefunden. Objektport, Prozessbefehl und Regelpaket rufen
   ihn nach der Spezifikation mit Vorher und Nachher auf. Berechnete und pseudonymisierte Felder sind auch in
   Erweiterungen verboten, und Relationen kann eine Erweiterung nicht deklarieren. Der Vergleich der vollständigen Form
   deckt den Fall, sofern der Kern sie zusagt (F-4). Unveränderte Felder deckt die erwartete Version der Genehmigung.
   Weist ein Wächter trotz allem nicht ab, ist das eine Grenze, die der Entwurf offen nennt.
5. **Rücknahme, Upgrade, Migration:** Schlüssig. Der Start scheitert vor jeder Änderung, das nachträgliche Freigeben
   ändert den Snapshot nicht, und das Entfernen der Erweiterung meldet der Vergleich als inkompatibel. Zwei gleiche
   Namen fremder Module bleiben eine offen genannte Grenze.
6. **Fälle und Mutationen:** `E2E-068`, die Unit-Tests und `E2E-065` decken die Abläufe der Tabelle, auch die Rücknahme
   mit Bestand. Die Nummer `E2E-068` ist in diesem Arbeitsbaum sonst nicht vergeben. Zu ergänzen sind die Mutationen
   aus F-3 und F-4.

## D. Negativbefunde

- Gesucht nach einem verwalteten Typ, der unbemerkt erweiterbar wird: keiner. `org_unit` und `decision_delegation`
  bleiben geschlossen.
- Gesucht nach verlorenen Werten beim Schreiben über die Klasse der Fachdomäne: SPEC-253 Nr. 9 lässt unbekannte
  Attribute unverändert, und `E2E-068` (a) prüft es.
- Gesucht nach Widersprüchen zum Entwurf der geschützten Typen: keine. Er ändert SPEC-253 Nr. 10 d) und Nr. 12, dieser
  Nr. 8 und Nr. 9.
- Gesucht nach einem Verstoß gegen die Decken-Regel: keiner in den Entwürfen zu Lastenheft, Spezifikation und Sicht.

## E. Summary

| Teil | HIGH | MEDIUM | LOW | blockiert |
|---|---|---|---|---|
| Lastenheft | 1 | 0 | 1 | 1 |
| Technik | 1 | 2 | 1 | 1 |

## Verdikt

**Textvorschlag zum Lastenheft: vorlagereif, nein.** F-1 zuerst einarbeiten.

**Technik: vorlagereif, nein.** F-2 zuerst einarbeiten. Der gewählte Weg trägt.

Beide Befunde sind mit dem Wortlaut in Abschnitt B behoben. Wird er unverändert übernommen, ist kein weiteres Gegenlesen
nötig, und beide Teile sind vorlagereif. Teil e) des Entwurfs gilt weiter erst mit
[ADR-0174](../plan/adr/0174-externe-fachdomaenen-typen-datensaetze-vertragsmodul.md).
