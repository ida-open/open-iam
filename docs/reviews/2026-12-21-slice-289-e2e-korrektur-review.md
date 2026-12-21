# Review-Report: slice-289 — Korrekturen aus dem tatsächlichen Durchstich — 2026-12-21

**Review-Art:** Gezielter Code- und Testträgerabgleich der Korrekturen aus E2E.

**Gegenstand:** `0f32d1c2891cb0d4f1a117e980915fb7dfb840f8` mit archiviertem Laufbericht und den beiden festen
Korrekturpatches auf `60ad75c31588d927cc2899038d0c5cf3362aa830`, SHA-256
`f9afd48b2183553a72f7d3ad54deacc599782f75a3491fbb2648046ace19996e` und
`9a6bce97f1b80bf60b76d414b80bedf76a1d92f64dd4e76b8d6078a040fac6ae`, sowie der gezielten Nachschau
der Zeitfixture `92cad4a2c58994da1cad1ed639e696ff43bb3b19`, Patch SHA-256
`0d42036bb88673fadddca43acd0acd6be0ee53e518451e24e767b60112a6c16e`.
Die tatsächlichen Code-Diffs entsprechen dateiweise den drei geprüften Patches.

**Skill:** `.harness/skills/reviewer.md` @ Version 12
**Modell:** GPT-6 · **Datum:** 2026-12-21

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

- `slice-289` §3, [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  SPEC-005, SPEC-256, SPEC-386 Nr. 6, SPEC-402 Nr. 3 e), SPEC-441 Nr. 3 a) (2), SPEC-462 Nr. 6 e).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), AGENTS.md §§3–6.
- Der erste tatsächliche Durchstichlauf auf `0f32d1c28` beobachtete 202 Fälle mit 41 Fehlern; der neue
  Prozessaktivierungsträger bestand seine acht Fälle. Die Review-Rolle hat die archivierten JUnit-Berichte,
  den regulären Diagnosebericht, eingefrorene Produktquellen und die tatsächlichen Korrekturdiffs gelesen.
- Der zweite archivierte Durchstichlauf auf `60ad75c31` beobachtete 201 bestandene von 202 Fällen.
  Der neue Prozessaktivierungsträger bestand erneut alle acht Fälle. Ein älterer Vormerkungs-Zeitfall blieb offen.

---

## Findings

Keine neuen fachlichen oder korrektheitsrelevanten Findings an den vier vorgeschlagenen Korrekturen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Schemaergänzung | Die Legacy-Basis des Durchstichs enthält den Paketzähler noch nicht. Die kanonische Adapterressource enthält die erforderliche Tabelle `blf_package_counter` einschließlich Mandanten-/Paketschlüssel und Zählerwert. `Referenzschema.legacy` nimmt genau diese vorhandene Ressource in seine neutrale Ableitung auf; das bisherige vollständige Tabellenmengenorakel in `ReferenzschemaTest` schließt sie ausdrücklich ein. |
| Beide Rights-Sperrorakel | Die tatsächlichen archivierten JUnit-Berichte zeigen die frühere Sperrfolge mit je zwei weiteren geteilten Wiedererwerben. Der reguläre `OutboxEventWriter` übergibt jedes erzeugte Ereignis an den gebundenen Prozesseingang derselben Transaktion; die neue Prozess-Autorität bindet dessen gehaltenen Rights-Schlüssel erneut. Die angepassten Assertions prüfen die jeweilige vollständige Folge. Die Zustands-, Zähler-, Relation-, Auftrags-, Outbox-, Befehls- und Auditaussagen der bestehenden Durchstiche bleiben durchgängig erhalten. |
| Zeit-/Aufbewahrungsorakel | Der archivierte Broker-Durchstich scheitert an seiner abschließenden Instanzanzahl. Die neue gestellte Uhr gilt bereits bei der regulären Aktivierung; das danach erzeugte Ereignis liegt eindeutig nach dem Wirkbeginn. Der reservierte Freigeberzeitraum erlaubt die gestellte Uhr. Zustellung, Aufbewahrung bis zur tatsächlichen Grenze, Wiederzustellung, `CAUSES_MISSING`, Bereinigung und abschließende Instanzanzahl werden weiter unverändert geprüft. |
| Frühvormerkung · Nachschau `92cad4a2c` | Der zweite JUnit-Bericht weist die fehlende gestartete Instanz im älteren Vormerkungsfall aus. Der tatsächliche Testdiff bestimmt die Triggerzeit nach der regulären Aktivierung und übergibt die spätere UPDATE-Ereigniszeit mit 100 ms Abstand in umgekehrter Zustellfolge. Die für die Zustellung vorgerückte Uhr und der spätere 31-Tage-Zeitsprung stehen gemeinsam unter der vorhandenen Rücksetzung im `finally`. Die beiden persistierten Empfangseinträge, einmalige verbrauchte Ereigniskennung, `consumedBy`-Schritt, Continue-/Wait-/Done-Ausgänge sowie vollständige Bereinigung sind weiterhin geprüft. Der Korrekturcommit enthält keine Produktquellenänderung. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

Die vier konkreten Korrekturen entsprechen den vorgefundenen Abweichungen und den geschuldeten Zusagen.
Der zweite reguläre Lauf bestätigt die Erledigung der vierzig bisherigen Fehler. Die gezielte Nachschau des
verbleibenden Zeitfalls bestätigt die erhaltenen Frühvormerkungs- und Bereinigungsorakel. Die tatsächliche Abnahme
aller zuvor fehlerhaften und übrigen Fälle folgt im regulären vollständigen Durchstich.
Kein neuer Produkt- oder Testträgerbefund aus diesem statischen Korrekturabgleich.
