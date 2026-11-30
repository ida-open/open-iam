# Review-Report: slice-012-review-objektmodell-prozesse — 2026-11-30, letzte Nachschau

**Review-Art:** Spec-Review, letzte Nachschau nach Ende-Regel 5 des Leitfadens: allein `T-1` aus
`2026-11-30-slice-012-nachschau-2.md`. Kein volles Review.

**Gegenstand:** der nicht festgeschriebene Arbeitsbaum über `a6f6175` auf `main`: Zeitpunkt, zu dem das Merkmal des
Brokers entsteht.

**Skill:** `.harness/skills/reviewer.md` Version 4 (Arbeitsbaum über `a6f6175`)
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

**Eingangs-Kontext:** gezielte Prüfung (`nachschau-2`), Lastenheft zu
[`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), `SPEC-428`, `SPEC-492`,
`E2E-047`, [`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) (`Proposed`),
`docs/user/komposition.md`;
für die Wirkungen der Verschiebung zusätzlich gelesen: `SPEC-026`, `SPEC-125` g), `SPEC-411` Nr. 8,
[`LH-FA-03.a`](../../spec/specification.md#lh-fa-03a--recalculation).

Pfad-Kürzel: S = `spec/specification.md`, A = `docs/plan/adr/0055-messaging-port-ohne-produktvorgabe.md`. Das Zitat ist
der Anker. „Gate: nein“ heißt: kein vorhandener Lauf bestätigt den Befund.

## Stand zu T-1

**Behoben.**

| Stelle | Aussage |
|---|---|
| Lastenheft, [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | Nutzend erst mit erfolgreich abgeschlossener Initialisierung; gescheitert oder abgebrochen ändert nichts; benannte Grenze für den Abbruch während des Abschlusses; eigenes Negative-Kriterium |
| `SPEC-428` Nr. 3 h), Nr. 4, Nr. 7 | Merkmal als letzter Schritt, der scheitern kann, nach Restore, Ablage und Prüfoperation; `shutdown` bricht danach nicht mehr ab |
| `SPEC-492` Nr. 7 a) | Commit des Merkmals ist der Erfolg der Initialisierung; unbekannter Ausgang wird gelesen; Versand und Empfang erst danach |
| `E2E-047` | Fehler beim Anwenden der Ablage, `shutdown`, Abbruch vor dem Commit, Zurückrollen, Abbruch danach, unbekannter Ausgang |
| [`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md), `docs/user/komposition.md` | wie oben; die Anwenderdoku nennt die Grenze |

- **Verlust und doppelte Zustellung beim Anlegen:** Was ein Prozess ohne Adapter vor dem Commit des Merkmals nicht
  abschließt, bleibt ohne `sentAt` und geht an den Broker; Zustellung mindestens einmal. Über `U-1` hinaus kein Befund.
- **Verklemmung:** Die Transaktion des Merkmals hält keine weitere Sperre; die geteilten Sperrer folgen der Reihenfolge
  nach `SPEC-386` Nr. 6. Kein Verklemmungspfad gefunden.

## Findings

### HIGH

Keine.

### MEDIUM

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| U-1 | MEDIUM | Mit dem Merkmal in Schritt h) liegen die Schreibschritte d) bis f) davor; neu davor ist f). Der Satz der ADR, der Prozess schreibe nichts fest, während andere noch im Prozess zustellen dürfen, trifft nicht zu. **Szenario:** Nach einem Restore auf einen Stand ohne Merkmal wendet ein Prozess mit Adapter eine Löschung aus der Ablage an (`RelationChanged.v2`, Aufträge allein aus dem Ereignis); ein schon bereiter Prozess ohne Adapter stellt die Zeile im Prozess zu und setzt `sentAt`. Der Broker erhält sie nie: Die Neuberechnung folgt erst mit dem Nachholen nach Ablauf der Aufbewahrungsfrist, ein Prozess mit diesem Auslöser beginnt nicht. Nicht HIGH: Es braucht zugleich Restore, fehlendes Merkmal und einen parallelen Prozess ohne Adapter; Entzüge der Löschung selbst wirken im Commit, die Neuberechnung geht nicht verloren. | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) | A · „und der Prozess schreibt nichts fest, während andere noch im Prozess zustellen“; S · „entsteht zuerst das Merkmal des Brokers, als letzter Schritt,“ | Gate: nein; `E2E-047` läuft ohne Restore | Schreibschritte der Initialisierung vor dem Merkmal |

### LOW

Keine.

### INFO

Keine.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md`, Stellen zu `T-1` | geprüft, ohne Befund |
| `spec/specification.md`: `SPEC-428`, `SPEC-492` Nr. 7, `SPEC-386` Nr. 6, `E2E-045`, `E2E-047` | geprüft, über `U-1` hinaus ohne Befund |
| `spec/architecture.md` | nicht geprüft: nicht Gegenstand |
| `docs/plan/adr/` ([`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md)) | geprüft, über `U-1` hinaus ohne Befund |
| `docs/user/komposition.md` | geprüft, ohne Befund |
| `docs/plan/planning/open/` | allein nach `U-1` durchsucht: kein Slice führt den Gegenstand |

## Grenzen des Laufs

- Der Stand der gezielten Prüfung ist nicht festgeschrieben; die Behebung ist über den Gegenstand bestimmt, nicht über
  einen Diff zwischen beiden Ständen.
- Kein Verhalten eines Fremdsystems ist nachgemessen; die Pflichtfälle sind ohne Code nicht ausführbar.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Schreibschritte der Initialisierung vor dem Merkmal

## Verdikt

**Merge-blockierend:** nein. `T-1` ist behoben, kein neues HIGH. `U-1` geht nach Ende-Regel 7 in einen Slice in `open/`.

**Übergabe:** Das Finding geht an den Autor der Korrekturen; die Finding-Klasse in die Closure-Notiz des Slice. Der
Report ersetzt keine Verifikation.
