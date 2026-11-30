# Review-Report: slice-013-review-autorisierung-audit-mandanten — 2026-11-30, Nachschau 3

**Review-Art:** Spec-Review, letzte Nachschau nach Ende-Regel 5. Gegenstand ist allein NS2-H-1 aus
`2026-11-30-slice-013-nachschau-2.md` und was seine Behebung neu bricht. Kein volles Review.

**Gegenstand:** Arbeitskopie auf `ab8cdcd` (`main`), nicht festgeschriebene Änderungen und unversionierte Dateien.

**Skill:** `.harness/skills/reviewer.md` Version 4 @ `ab8cdcd`
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30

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

- Plan `slice-013-review-autorisierung-audit-mandanten` mit „Dritte Korrektur nach der Nachschau 2“
- Bericht der Nachschau 2
- [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), `SPEC-236`,
  `SPEC-237`, `SPEC-239` bis `SPEC-242`, `SPEC-386` Nr. 6, `SPEC-441`, `SPEC-446`, `SPEC-484`, `SPEC-486`, `ARC-061`
- [`ADR-0027`](../plan/adr/0027-pseudonymisierung-im-framework.md) (`Proposed`)
- `docs/user/pseudonymisierung.md`, `docs/user/eigenen-adapter-schreiben.md`

## NS2-H-1

**Behoben.** Eine Instanz mit früherem Tresorschlüssel kann nach dem Wechsel der Zeile keinen Eintrag mehr unter ihm
erzeugen, und was sie davor erzeugt, erreicht die Vernichtungsbedingung der Spezifikation.

- Anlegen, Wiederverwenden und Neusiegeln sperren die Zeile geteilt und fahren allein mit ihrem Schlüssel fort
  (`SPEC-236` Nr. 7 a)).
- Die Zeile wechselt allein vorwärts, unter ausschließlicher Sperre, und dieselbe Transaktion legt die Läufe an
  (Nr. 7 d)). Was unter dem früheren Schlüssel gesiegelt hat, ist vor den Läufen festgeschrieben.
- Ein Verweis auf einen noch nicht verarbeiteten Eintrag von einem Objekt vor dem `cursor` siegelt ihn neu (Nr. 7 c)).
  Eine Version, die den Wert fortführt, bleibt an ihrem Objekt, das der Lauf erreicht.
- Der Ablauf aus NS2-H-1 endet damit, dass B nach dem Wechsel mit `PSEUDONYMIZATION_UNAVAILABLE` scheitert.
- Ein als kompromittiert erfasster Schlüssel der Zeile siegelt nichts mehr.

[`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) mit seinen Kriterien,
`SPEC-236` Nr. 7, `SPEC-241` Nr. 3, `PSEUDO-E2E-017` (a) bis (d), `ARC-061` und
[`ADR-0027`](../plan/adr/0027-pseudonymisierung-im-framework.md) verlangen dafür dasselbe. Die Anleitung führt die
Vernichtungsbedingung schwächer, siehe NS3-M-1.

## Verbleibende Fenster

| Fenster | Lässt NS2-H-1 offen | Selbst HIGH | Grund |
|---|---|---|---|
| Vernichtung des aktuellen Schlüssels | nein | nein | `SPEC-241` Nr. 3 erlaubt sie nicht, solange die Zeile ihn nennt; die Wirkung einer Vernichtung sagt [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) a). Es entsteht kein Eintrag unter einem früheren Schlüssel. |
| Die Bedingung prüft allein der Betreiber | nein | nein | Die verbindliche Bedingung der Spezifikation deckt jeden Eintrag. Was dem Betreiber dafür fehlt, ist NS3-M-1. |
| Nicht mehr rückführbar deklarierte Attribute | nein | nein | Hängt am Release, nicht an einer Instanz mit altem Schlüssel. Das Kriterium zum Wechsel setzt ein rückführbares Attribut voraus, `SPEC-241` Nr. 3 sagt die Wirkung allein für `TOKENIZED`-Attribute zu, und die Anleitung nennt den Verlust. |
| Rückwechsel | nein | nein | Scheitert geschlossen: Kein Ablegen gelingt, kein Eintrag entsteht (`SPEC-236` Nr. 4 b) und Nr. 7); die Anleitung nennt den Ausweg. |

## Neue Findings

### HIGH

Keine.

### MEDIUM

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS3-M-1 | MEDIUM | Die Anleitung erlaubt die Vernichtung nach Läufen, die „nach Ihrer Aktivierung“ entstanden sind, die Spezifikation erst nach Läufen ab dem Wechsel der Zeile. Diesen Wechsel zeigt dem Betreiber weder `PseudonymizationRunView` noch ein Audit-Ereignis; ein Lauf aus anderem Anlass vor dem Wechsel erfüllt allein die Bedingung der Anleitung. | [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary (Wechsel des Schlüssels, rückführbar), `SPEC-241` Nr. 3, `SPEC-484` | `docs/user/pseudonymisierung.md` · „nach Ihrer Aktivierung entstanden ist (`startedAt`)“; `spec/specification.md` · „die Zeile nach SPEC-236 Nr. 7 einen anderen nennt“ | nein | Vernichtungsbedingung für den Betreiber nicht beobachtbar |
| NS3-M-2 | MEDIUM | Der Abgleich braucht die Zeile ausschließlich, jede rückführbare Mutation hält sie geteilt. Anders als für Zähler und Mandantensatz ist kein Vorrang der wartenden ausschließlichen Sperre zugesagt (`RecordStore`), und die Zeile fehlt in der Sperrreihenfolge jeder Transaktion. | `SPEC-236` Nr. 7 a) und d), `SPEC-446` Nr. 3 d), `SPEC-441` Nr. 3, `SPEC-386` Nr. 6 | `spec/specification.md` · „unter ausschließlicher Sperre und nur auf den“; „mit `lock` sperrt den Schlüssel bis zum Ende der Transaktion“ | nein — erst ein Pflichtfall am Code | Neue Sperre ohne Vorrang und Reihenfolge |

Versagen zu NS3-M-1: A führt V2 als aktiv, B noch V1; vor dem ersten Abgleich einer umgestellten Instanz erfasst B eine
Aktivierung eines neuen `MAC`-Schlüssels, während `retiredAt` von V1 noch nicht erfasst ist. Die Läufe entstehen,
laufen auf B und siegeln unter V1; sie stehen auf `COMPLETED`, der Betreiber vernichtet V1 nach der Anleitung. MEDIUM
statt HIGH, weil das Versagen mehrere Bedingungen zugleich braucht: den zweiten Anlass in diesem Abstand, ein V1 ohne
erfasste Ruhestellung entgegen Schritt 2 der Anleitung und die Vernichtung, bevor die Läufe des Wechsels erscheinen.

Versagen zu NS3-M-2: Ein Adapter lässt später angeforderte geteilte Sperren an der wartenden ausschließlichen vorbei
und hält damit den Vertrag ein. Unter fortlaufender Schreiblast wechselt die Zeile nicht; umgestellte Instanzen weisen
jedes rückführbare Ablegen ab. `PSEUDO-E2E-017` (b) prüft allein eine angehaltene Transaktion. Fail-closed, kein
Datenverlust. Eine Verklemmung ist daneben nicht belegt: Abgleich und Mutation nehmen den Kettenkopf nach der Zeile.

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS3-L-1 | LOW | Erfasst eine noch nicht umgestellte Instanz die Ruhestellung des alten Schlüssels vor dem Wechsel der Zeile, legt bis zum Wechsel keine Instanz einen Klartext ab; die Anleitung sagt, bis zur Erfassung gelinge es auf Instanzen mit dem alten. | `SPEC-236` Nr. 7 a) | `docs/user/pseudonymisierung.md` · „Bis zur Erfassung gelingt das allein auf Instanzen mit dem alten“ | nein | Anleitung weiter als die Festlegung |
| NS3-L-2 | LOW | Beide Zeilen der Zuordnung nennen die Szenarien bis `PSEUDO-E2E-016`; der neue Pflichtfall `PSEUDO-E2E-017` fehlt dort. | Maintainability | `spec/specification.md` · „PSEUDO-E2E-001 bis PSEUDO-E2E-016“ | nein | Aufzählung nicht nachgezogen |
| NS3-L-3 | LOW | `PSEUDO-E2E-017` (e) setzt „V2 noch nicht eingeführt“, der Aufbau führt V2 ein, und das Schlussorakel verlangt abgeschlossene Läufe und die Vernichtung von V1; ob (e) und (f) eigene Aufbauten haben, steht nicht da. | Maintainability | `spec/specification.md` · „(e) V1 als kompromittiert gemeldet, V2 noch nicht eingeführt“ | nein | Szenario mit widersprüchlichen Vorbedingungen |
| NS3-L-4 | LOW | Die Beschreibung des Ports nennt für `reseal` allein den Lauf `REKEY_VAULT`; auch die Mutation ruft es. | `SPEC-236` Nr. 7 c) | `spec/specification.md` · „ersetzt Siegelung und Suchschlüssel eines Eintrags (Lauf `REKEY_VAULT`“ | nein | Port-Beschreibung nicht nachgezogen |

### INFO

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS3-I-1 | INFO | Das Neusiegeln beim Wiederverwenden macht auch einen Eintrag wieder rückführbar, dessen Schlüssel schon vernichtet ist, für alle Objekte mit seinem Token. Die Gleichheit der Token verband diese Objekte schon vorher. | `SPEC-236` Nr. 7 c), `SPEC-240` Nr. 3 | `spec/specification.md` · „Trägt ein wiederverwendeter Eintrag einen anderen `sealKeyId`“ | nein | Nebenwirkung des Neusiegelns |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` — [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) und Kriterien zum Wechsel | geprüft, ohne Befund |
| `spec/specification.md` — Reihenfolge über `validFrom`, Anlage der fehlenden Zeile, `PKP-CT-01` | geprüft, ohne Befund |
| `spec/specification.md` — `SPEC-241` Nr. 3, Hinlänglichkeit der Vernichtungsbedingung | geprüft, ohne Befund |
| `spec/architecture.md` — `ARC-061` | geprüft, ohne Befund |
| `docs/plan/adr/` — 0027 zum Siegelschlüssel | geprüft, ohne Befund |
| `docs/user/eigenen-adapter-schreiben.md` — `validFrom` | geprüft, ohne Befund |
| `docs/user/pseudonymisierung.md` — Wechsel und Vernichtung | geprüft, ohne Befund über NS3-M-1 und NS3-L-1 hinaus |
| `docs/plan/planning/` — Plan des Slice | gelesen, nicht geprüft |

**Grenzen:** Kein Code, kein Netz, keine Container; das Sperrverhalten eines Adapters ist nicht ausgeführt. Alles
außerhalb von NS2-H-1 und seiner Behebung ist nicht geprüft, auch nicht NS2-M-1 bis NS2-M-3.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 4 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Vernichtungsbedingung für den Betreiber nicht beobachtbar · Neue Sperre ohne Vorrang
und Reihenfolge · Anleitung weiter als die Festlegung · Aufzählung nicht nachgezogen · Szenario mit widersprüchlichen
Vorbedingungen · Port-Beschreibung nicht nachgezogen · Nebenwirkung des Neusiegelns

## Verdikt

**Merge-blockierend:** nein — NS2-H-1 ist behoben, kein neues HIGH. NS3-M-1 und NS3-M-2 werden nach dem Leitfaden nicht
mehr in diesem Slice behoben, sondern in einen Slice in `open/` getragen; LOW und INFO bleiben im Bericht.

**Übergabe:** Findings gehen an den Autor der Korrekturen; die Finding-Klassen in die Closure-Notiz des Slice. Der
Report ersetzt keine Verifikation.
