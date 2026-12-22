# Review-Report: slice-315 — 2026-12-22 (Review der Spezifikation r7) <!-- d-check:ignore -->

**Review-Art:** Review einer Änderung der Spezifikation gegen Lastenheft, ADRs und die übrige Spezifikation
(MR-005, Modul 10). <!-- d-check:ignore -->

**Gegenstand:** Commit `27e8a9ba4` gegen `b499022f0`, Zweig slice-315, nicht auf dem Hauptzweig. <!-- d-check:ignore -->
Der Commit ändert allein `spec/specification.md`.

**Skill:** `.harness/skills/reviewer.md` @ Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- Lastenheft 0.114.0:
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) k),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) und j),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md)
  und [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md).
- Spezifikation: SPEC-119 Nr. 3, 125 e) und g), 225 Nr. 3, 319 Nr. 6, 346 Nr. 2, 361 Nr. 3, 362, 364, 365 Nr. 3,
  402 Nr. 2, 3 und 7 i), 411, 446 Nr. 3, 451.
- Suchausdrücke: `leaseVersion`, „abgelaufen“ mit „Lease“, `deliveredId`, `ClosedMark`, `DurableMarkLedger`, `CLEAR`,
  `markId`, `payload`, „Nutzlast“, `ARCHIVE_CONFIGURATION_INVALID`, „base64“, „Suchwert“.
- Der Code war kein Maßstab und wurde nicht gelesen. Keine Gates, keine Testläufe.

---

## Endet durch ein ungültiges `SET` mit `CLEAR` ein Schutz?

Nein. Den Schutz beendet der `CLEAR`, nicht das `SET`.

- **Berechtigung:** Das Framework schreibt einen `CLEAR` allein in der Transaktion eines Endes. Dieses Ende ist
  berechtigt (`source.block.lift`, `inventory.exemption.lift`), folgt aus der Frist oder aus SPEC-361 Nr. 3 b) bis d).
  Ein `SET` mit gültiger Nutzlast bliebe daneben ebenso ohne Wirkung (SPEC-362 Nr. 6).
- **Audit:** Führt der Stand den Vermerk noch, entsteht beim Entfernen das Ereignis nach SPEC-362 Nr. 6 a) bzw.
  `END_RESTORED`. Führt er ihn nicht, endet nichts.
- **Bisherige Regel:** Sie hielt keinen Vermerk, sondern den Start des ganzen Systems an, dauerhaft, denn die Ablage ist
  nur anhängend.
- **Fremder `CLEAR`:** Er trifft nicht. Mandant und Kategorie stehen im Schlüssel der Ablage und in `closed`, und jeder
  Vermerk führt seine eigene Kennung als `markId`.
- **Ungültiger `CLEAR`:** Die Spezifikation sagt nicht, welche Form er hat (R7-1). Schreiben kann ihn allein, wer die
  schreibende Rolle der Ablage hat; das gilt für einen formgerechten genauso und bestand schon vorher.

## Kann nach Ablauf der Lease eine fremde Kennung eingetragen werden?

Nein, soweit die Regeln der Spezifikation reichen.

- `leaseVersion` steigt mit jeder Übernahme und mit dem Löschen des Quellobjekts (SPEC-119 Nr. 3). Trägt der Auftrag
  noch die des Workers, hat ihn seitdem niemand bearbeitet.
- Ein jüngerer Auftrag desselben Paars beginnt erst, wenn der frühere abgeschlossen oder in Quarantäne ist (SPEC-225
  Nr. 3). Einen laufenden Auftrag bringt nach Ablauf der Lease nur eine Übernahme dorthin, und sie erhöht
  `leaseVersion`.
- Danach gilt unverändert: Eine inzwischen eingetragene andere Kennung überschreibt der frühere Worker nicht.
- Eingetragen wird immer die Kennung, die das Ziel auf die Anlage dieses Workers geliefert hat.

## Ist die Tabelle in SPEC-364 Nr. 7 a) ohne Sinnänderung gekürzt?

Ja. Alle sechs Zeilen sind einzeln verglichen. Akteur, `principalId`, „Frist offen oder ohne Frist“ und die `causes`
stehen jetzt im Satz davor und ergeben je Zeile dasselbe wie vorher.

## Übrige Punkte

- **Urheber und `correlationId`:** stimmig mit SPEC-402 Nr. 2, 3 und 7 i) und SPEC-451 Nr. 6; Prüfform `PROV-E2E-011`.
- **`close` und kein erneut ausstehender Eintrag:** stimmig mit SPEC-411 Nr. 2. Der gelesene Eintrag steht schon in der
  Ablage; der `CLEAR` nach Fristablauf ist neu und wird ausstehend. Prüfform `QUE-E2E-054` und `BES-E2E-054`.
- **Base64url:** 32 Bytes ergeben 43 Zeichen, stimmig mit SPEC-346 Nr. 2 b). Die strenge Form schützt, weil ein anders
  kodierter Suchwert nie träfe. Prüfform `QUE-E2E-054`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R7-1 | LOW | Für `CLEAR` der drei Kategorien steht nirgends, ob er eine Nutzlast trägt. Ein `CLEAR` mit Nutzlast kann als ungültig gelten oder als wirksam; im zweiten Fall macht er ein gültiges `SET` ohne Ereignis wirkungslos, wenn der Stand den Vermerk nicht führt. Vorschlag für SPEC-362 Nr. 6 c): „Ein `CLEAR` trägt keine Nutzlast. Einer mit Nutzlast ist außerhalb der Form und beendet die Initialisierung, auch wenn kein Vermerk besteht; er macht kein `SET` wirkungslos.“ | SPEC-362 Nr. 5, SPEC-411 Nr. 1 | `spec/specification.md` · SPEC-362 Nr. 6 c) | ja, mit einem Eintrag in `QUE-E2E-054` | Form eines Eintrags nicht festgelegt |
| R7-2 | LOW | Zwei Sätze in SPEC-365 Nr. 3 a) widersprechen sich für die abgelaufene Lease ohne Übernahme: „sein weiteres Ergebnis bleibt dann verworfen“ und neu „sein Ergebnis gilt“. Beide Lesarten sind sicher, aber verschieden baubar. Vorschlag für den älteren Satz: „auch wenn seine Lease inzwischen abgelaufen ist oder ein anderer Worker den Auftrag übernommen hat; nach einer Übernahme bleibt sein weiteres Ergebnis verworfen“. Ebenso in SPEC-119 Nr. 3 (Fencing) „(abgelaufene Lease, Pause, Netzpartition)“ zu „(Übernahme nach abgelaufener Lease, Pause oder Netzpartition)“. | SPEC-119 Nr. 3 | `spec/specification.md` · SPEC-365 Nr. 3 a) | ja | Neuer Satz neben altem Wortlaut |
| R7-3 | INFO | Ein Widerspruch der Vergleichskennung zu einer beendeten Ausnehmung beendet die Initialisierung nicht mehr. SPEC-364 Nr. 7 und die ADR nennen den Fehler ohne diese Einschränkung. Kein Verstoß: Die ADR meint die Wiederanwendung, und ein `SET` mit `CLEAR` wird nicht angewandt. Vorschlag für SPEC-364 Nr. 7: „für dieselbe nicht beendete Ausnehmung“. `BES-E2E-054` prüft den Widerspruch bisher nur ohne `CLEAR`. | [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md) „Entscheidung“ | `spec/specification.md` · SPEC-364 Nr. 7, SPEC-362 Nr. 6 c) | ja | Neuer Satz neben altem Wortlaut |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Widerspruch zu Lastenheft | geprüft, ohne Befund |
| Widerspruch zu den beiden ADRs | geprüft, ohne Befund; [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md) berührt der Commit nicht |
| Decken-Regel in hinzugefügten Zeilen | geprüft, ohne Befund |
| Zeilenlänge neuer Prosazeilen (120 Zeichen) | geprüft, ohne Befund |
| Zusagen ohne Prüfform | geprüft, ohne blockierenden Befund (R7-3) |
| Eigener Testfall für die abgelaufene Lease ohne Übernahme | nicht vorhanden; `PROV-E2E-004` prüft den Fall mit Übernahme |
| Code des Slice | nicht geprüft, nicht Gegenstand |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Form eines Eintrags nicht festgelegt · Neuer Satz neben altem Wortlaut

## Verdikt

**Nicht blockiert.** Die drei Vorschläge gehen an den Verfasser; keiner braucht eine weitere Nachschau.

**Übergabe:** an den Verfasser der Spezifikation. Der Report ersetzt keine Verifikation.

## Nachtrag 69d10f393

**Gegenstand:** Commit `69d10f393`, Zweig slice-315, nicht auf dem Hauptzweig: <!-- d-check:ignore -->
SPEC-364 Nr. 5 (`until`) und Nr. 7 f)
(Widerspruch), `BES-E2E-054`. Gelesen über `git show`, ohne Gates.

**Sperrt ein regulärer Weg den Start?** Nach den Regeln der Spezifikation nein:

| Weg | Ergebnis |
|---|---|
| Wechsel des Suchschlüssels | Die Ausnehmung behält `keyId` und Suchwerte; anders als bei der Verknüpfung (SPEC-362 Nr. 2) schreibt sie nichts fort. |
| Restore eines älteren Stands | Die verglichenen Angaben ändern sich nie, also führt jeder ältere Stand dieselben wie das `SET`. |
| `SUPPLEMENTED` | Ergänzt nur `matchComparisonId`. Eine Kennung, die auf einer Seite fehlt, ist kein Widerspruch. |
| Vervollständigen, neues Ausnehmen | Eigene `exemptionId`, also eigenes `SET`. |
| Aus der Ablage wieder angelegt | `externalId`, Begründung und `exemptedBy` fehlen, werden aber nicht verglichen. |
| Frist mit feinerem Anteil als Mikrosekunden | Beide Seiten werden gekürzt verglichen. |
| Umzug eines Mandanten | Die Spezifikation kennt keinen solchen Vorgang. |

Gegen [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b),
[ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md) und SPEC-362 Nr. 5 bis 7
besteht kein Widerspruch.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| R7-4 | LOW | „Eine andere Frist entsteht durch neues Ausnehmen und Aufheben der bisherigen“ ist in dieser Reihenfolge nicht möglich: Nr. 5 verlangt ein Konto ohne gültige Ausnehmung und weist das neue Ausnehmen mit `EXEMPTION_INVALID` ab, außer in den dort genannten Fällen. Vorschlag: „Eine andere Frist entsteht durch Aufheben der bisherigen und neues Ausnehmen, mit eigener `exemptionId`; dazwischen ist das Konto nicht ausgenommen.“ | SPEC-364 Nr. 5 und 5 e) | `spec/specification.md` · SPEC-364 Nr. 7 f) | ja | Neuer Satz neben altem Wortlaut |
| R7-5 | INFO | `BES-E2E-054` prüft abweichende `targetId`, `keyId`, Frist und Vergleichskennung, nicht aber abweichende `accountMac` und `matchMac` oder eine Angabe, die nur auf einer Seite steht. | SPEC-364 Nr. 7 f) | `spec/specification.md` · `BES-E2E-054` | ja | Prüfform unvollständig |

**Verdikt zum Nachtrag:** nicht blockiert.

## Nachtrag 1576af8c3

**Gegenstand:** Commit `1576af8c3`, Zweig slice-315, nicht auf dem Hauptzweig: <!-- d-check:ignore -->
SPEC-362 Nr. 6 c), e) und f), `QUE-E2E-055`. Gelesen über `git show`, ohne Gates.

**Geht ein Schutz verloren?** Nein.

- **Anderer Schlüssel:** „Beide Suchwerte gehören zum selben Wert“ trägt. Ein Lauf findet die Verknüpfung über den
  Suchwert von `v` und schreibt allein dessen Schlüssel fort; weicht der Wert ab, ist der Datensatz `AMBIGUOUS`
  (SPEC-359 Nr. 5 c) und d)). Der ältere Suchwert sperrt also denselben Datensatz, und sein Schlüssel bleibt
  vorgehalten.
- **Zusammenführen:** Die Personen werden vereinigt, die Zurückhaltung wird dadurch höchstens strenger. Das passt zu
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) l)
  und SPEC-361 Nr. 3. Unter verschiedenen Schlüsseln bleiben zwei Vermerke der Art `create` bestehen, und beide halten
  zurück.
- **Sperre und Sperrvermerk:** `DELETED` geht weiter vor `UNLINKED`, und die Verknüpfung entfällt gleich mit welcher
  `linkId`. Das passt zu i) und j).

**Kann ein regulärer Weg den Start sperren?** Nach der Spezifikation nein: Die verglichenen Angaben stehen je `markId`
fest, und f) lässt zuerst alle `CLEAR` wirken. Die Ordnung nach SPEC-411 Nr. 5 allein leistet das nicht, weil sie
`CLEAR` nur je `markId` vor `SET` stellt.

**Bis f) gebaut ist,** gilt das nicht: Wird im Verlustfenster eine Zurückhaltung beendet und dieselbe Angabe erneut
zurückgehalten, steht das `SET` der neuen vor dem `CLEAR` der alten, sobald ihre `markId` kleiner ist. Es trifft
dann den eindeutigen Index von `iam_source_holdback`, und der Start scheitert. Heute legt kein Lauf eine
Zurückhaltung an; der Plan des Slice weist f) deshalb dem Slice zu, der sie anlegt. Seine Risikozeile „blieben
nebeneinander bestehen“ trifft wegen des Index nicht zu, und der tragende Slice ist dort nicht mit Kennung genannt.

**Verdikt zum Nachtrag:** nicht blockiert, kein Befund an der Spezifikation. Risikozeile und Kennung des tragenden
Slice gehen an den Planner.
