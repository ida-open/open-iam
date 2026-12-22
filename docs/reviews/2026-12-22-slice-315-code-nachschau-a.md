# Review-Report: slice-315 — 2026-12-22 (Nachschau Teil A: Korrekturen und Löschen des Quellobjekts)

**Review-Art:** Code — gezielte Nachschau zu F-1, F-2, F-3 und F-5 aus dem Code-Review Teil A, dazu Erstprüfung des
Codes zum Löschen des Quellobjekts (C1). Teil B (Kontoverlust, Vermerke, gelieferte Kennung, Komposition) prüft ein
eigener Lauf.

**Gegenstand:** slice-315, fester Stand `b499022f0` (Zweig `slice-315`). Korrekturen `44efd7dd9`, `6305fe1b9`,
`243ef1310`, `202c59090`; C1 mit Zellen `af74d9f5b`, Code `7a66bbf0d`, Text der Spezifikation `a5d279625`; Sollform
`ba5f2decb`.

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

- Code-Review Teil A vom selben Tag, Slice-Plan slice-315 (Zellen K-1 bis K-8 und L-1 bis L-15), Übergabe r2 des
  Implementers, als Behauptung gelesen.
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- SPEC-119 Nr. 3, SPEC-125 d), e), g), SPEC-308 Nr. 1 a), SPEC-319 Nr. 6, SPEC-341 Nr. 1, SPEC-362, SPEC-364 Nr. 7,
  SPEC-365 Nr. 3, SPEC-411 Nr. 2, SPEC-451.
- `AGENTS.md` (Hard Rules).

**Schon entschieden, hier kein Befund:** `causes` und `correlationId` eines durch die Löschung verworfenen Auftrags und
die Geltung einer abgelaufenen Lease beim Festhalten der gelieferten Kennung. Der Code am Stand `b499022f0` ersetzt
beide Angaben und misst den Ablauf; die Festlegungen `27e8a9ba4` und `1f6965a38` sagen es anders. Die Anpassung des
Codes ist nicht Teil dieses Laufs.

**Proben** (Wegwerfkopie, je Lauf `:open-iam-provisioning:test`, `RecordSourceMarksTest`, `ArchiveTransportTest` und
`BasiskompositionTest`): unverändert grün; Mutationen siehe unten. Keine Integration, kein E2E, kein voller Gate-Lauf.

---

## Ausgang der früheren Befunde

| ID | Kategorie | Ausgang | Beleg |
|---|---|---|---|
| F-1 | HIGH | geschlossen | Der Recorder liest `permissions` als Liste und weist jeden anderen Wert ab. Zwei Fälle fahren die Basiskomposition mit registrierter Rolle, einer die Änderung, einer die Wiederanwendung. Abweisen der Liste macht beide rot. |
| F-2 | MEDIUM | geschlossen | `sameMark` vergleicht den Suchwert allein unter gleichem Schlüssel, für Sperrvermerk und Zurückhaltung; andere Quelle, Identität oder anderer Suchwert desselben Schlüssels bleiben abgewiesen. Der alte Vergleich macht den Fall für beide Arten rot. |
| F-3 | MEDIUM | geschlossen | Die Schleife ist seither auf Backoff je Mandant und Art umgebaut. Ihr Ende nach einem Fehler macht zwei Fälle rot, auch wenn allein ein Fehler der Ablage sie beendet. Die Wartezeit auf das Ereignis ist begrenzt. |
| F-4 | MEDIUM | geschlossen | Lastenheft 0.114.0 und SPEC-125 e) entscheiden die Norm; der Code bereinigt auch `VERIFIED` und `DISCARDED`. |
| F-5 | LOW | geschlossen | Im Diff gegen `42dc79d51` keine neue Zeile über 120 Zeichen in `src/main`, auch nicht aus C1. `202c59090` ist reiner Umbruch. |
| F-6, F-7 | INFO | geschlossen | SPEC-362 Nr. 6 a) und b) legen das Audit fest, SPEC-411 Nr. 2 den Backoff je Mandant und Art. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | Drei Sicherungen aus C1 bleiben unter Bruch grün, Einzelheiten unten. Bricht die erste, verliert ein Worker ohne Lease die Kennung seines eben angelegten Kontos, sobald der Satz schon eine ältere trägt: Das eigene Konto gilt als fremd, und der Auftrag endet mit `SCOPE_VIOLATION`. Der Code am Stand ist richtig; es fehlt der Fall. Dieselbe Klasse trug F-3, deshalb ist die ganze Klasse für C1 abzudecken, nicht nur diese Stelle. | SPEC-365 Nr. 3 a) und Satz zum Entfallen von `AccountCreation`, SPEC-319 Nr. 6 | `OrderProcessor.kt` · `if (creates) deliveredBefore =`; `Accounts.kt` · `if (delivered != null && delivered != externalId) return`; `OrderProcessor.kt` · `alreadyPresent` | ja — Mutation unter `make test` | Tragende Stelle ohne Fall |
| N-2 | INFO | Offene Norm: Wann ein `SET` einer Sperre oder Zurückhaltung dem vorhandenen Vermerk widerspricht, steht allein im Code. SPEC-362 Nr. 6 c) verweist für alle drei Kategorien auf SPEC-364 Nr. 7, und der beschreibt nur Ausnehmungen. Ebenso ungeschrieben ist, dass ein Suchwert unter anderem Schlüssel kein Widerspruch ist und die vorhandene Suchform bleibt. | SPEC-362 Nr. 2 und 6 c), SPEC-364 Nr. 7 | `SourceMarkRecords.kt` · `fun sameMark` | nein | Spezifikation schweigt zu gebautem Verhalten |

### Mutationen zu N-1

| Mutation | Ergebnis | Fehlender Fall |
|---|---|---|
| Die beim Aufruf eingetragene Kennung wird nicht gemerkt | grün | späte Antwort ohne Lease, der Satz trug schon vor dem Aufruf eine Kennung und trägt sie noch |
| Der Satz `AccountCreation` entfällt auch, wenn er eine andere Kennung trägt als das verifizierte Objekt | grün | `VERIFIED` an einem anderen Objekt als dem mit der gelieferten Kennung |
| Nach „besteht schon“ hält der Lauf `activationPending` nicht fest | grün | Active Directory, eigenes Konto erst in der Konfliktantwort gefunden; Wirkung gering, der nächste Lauf holt es vor dem Schreiben nach |

Die 30 Mutationen des Implementers sind aus seinem Protokoll gelesen, nicht nachgefahren; keine trifft diese drei
Stellen.

## Konstruktor der Basiskomposition nach ADR-0145

`ba5f2decb` übernimmt einen neuen Hash aus der gebauten Form. Verglichen ist der Rumpf in `jvm-bodies.txt` (JDK 25, Bau
von 14:29 Uhr) mit dem im ersten Lauf bestätigten, um Sprungziele und Slots bereinigt. **Bestätigt, ohne Befund.**

- Neu sind allein die Fabrik des Objektspeichers und die Anwendung der Vermerke je Kategorie samt ihrer Übergabe an
  den Start; der Aufruf des Transports hat einen Parameter mehr.
- `standCauses` kommt im Unterschied nicht vor; die Bindung an die Zuweisungsschranke ist unverändert. Prozesskern,
  Broker-Empfang und Löschspeicher ebenso.
- Der neue Hash steht für JDK 21 und JDK 25 in der gebauten Form; der des synthetischen Konstruktors ist unverändert.

## Herleitung der Spezifikation

`a5d279625` folgt Lastenheft 0.114.0 (Boundary „Löschumfang“ und „Löschen nach Restore“) und ist nicht aus dem
Code hergeleitet: Der Code kam erst mit `7a66bbf0d`. Durchsucht nach `nicht abgeschlossene
Aufträge`, `offene Aufträge`, `Attributwerte in`, `AccountCreation`, `SOURCE_OBJECT_DELETED` und `correlationId`: keine
zweite Stelle mit altem Umfang gefunden.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Offene, laufende und abgeschlossene Aufträge: entfernte Felder, Zustand, Ereignis, Lease und Version, zweite Anwendung | geprüft, ohne Befund außer den schon entschiedenen Angaben |
| `replayDeletion` bei anderem Typ: Aufträge, Paar und Nachweis; gleiche Kennung unter anderem Typ | geprüft, ohne Befund |
| Späte Antwort nach dem Löschen: kein Paar, kein `account`, keine `AccountCreation`, kein zweiter Aufruf | geprüft, ohne Befund |
| `AccountCreation`: entsteht vor dem ersten anlegenden Aufruf, entfällt mit dem `account`, eine späte Antwort legt sie nicht an | geprüft, ohne Befund außer N-1 |
| Prüfung der `leaseVersion` in jeder schreibenden Transaktion des Workers | gelesen, ohne Befund |
| Leser eines Auftrags ohne `desired`: Übernahme, Ableitung des Sollzustands, Konto | gelesen, ohne Befund; ein verworfener Auftrag wird nicht übernommen |
| Regulärer Löschbefehl für Identitäten, Zuordnungen als Stellen, Zuordnungen von Konten | im Plan als Grenze mit slice-460, slice-577 und slice-510 benannt |
| Optionale Spalte `desired`, Hinweg und Beschreibung | gelesen, nicht gegen PostgreSQL gefahren |
| Sperrreihenfolge | gelesen; das Festhalten der Kennung sperrt Auftrag vor Paar, die Ableitung Paar vor Auftrag. Dieselbe Folge hat `VERIFIED` schon auf `main`; ein Konflikt wird wiederholt |
| Inline-Suppression, Kommentare gegen Code in C1 | geprüft, ohne Befund |
| Stempel, Integration, Durchstich | nicht nachgefahren |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall · Spezifikation schweigt zu gebautem Verhalten

## Verdikt

**Merge-blockierend:** nein. F-1 bis F-7 sind geschlossen, C1 zeigt am Stand `b499022f0` keinen Fehler im Code außer den
schon entschiedenen Angaben.

**Übergabe:** N-1 an den Implementer, als behebbare Testlücke in diesem Slice. N-2 an den Architect. Die Anpassung an
`27e8a9ba4` und `1f6965a38` braucht eine eigene Prüfung. Der Report ersetzt keine Verifikation.
