# Review-Report: slice-315 — Nachschau Teil D — 2026-12-22

**Review-Art:** Code — kurze Nachschau gegen Plan, Entscheidungen, Spezifikation und Hard Rules.

**Gegenstand:** Zweig `slice-315`, `b51e9506b..40efad430` (Korrekturen nach dem roten E2E-Lauf) und
`ca06922a5..9f432000b` (Fälle aus der Verifikation, Plan). Zweig-Stände, nicht auf `main`.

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

- Plan slice-315 (§1, DoD, §3 mit den Zellen S-1 bis S-9)
- `docs/reviews/2026-12-22-slice-315-verifikation.md`, V-1 bis V-6
- [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
- SPEC-125 g), SPEC-338 Nr. 2, SPEC-411 Nr. 2, SPEC-428, SPEC-441 Nr. 2 und 4
- `AGENTS.md` §3 (Hard Rules)
- Laufprotokolle und Klärung des Rollback-Falls vom Implementer; Behauptungen, nicht Beleg

---

## Antworten auf die Fragen des Auftrags

1. **`PostgresStores.kt`: Der Rückstand erscheint nicht still als null.**
   - *Suchpfad:* `to_regclass` löst den Namen ohne Schema genauso auf wie jede andere Anweisung dieses Speichers. Ist
     das Schema nicht im Suchpfad oder ohne `USAGE`, fehlen auch die übrigen Tabellen desselben Schemas, und der Start
     scheitert schon vorher an ihnen. Allein ein Löschprotokoll in einem anderen Schema als der Rest bliebe unbemerkt;
     so legt es kein Weg im Repo an.
   - *Rechte:* Fehlende Tabellenrechte ändern das Ergebnis nicht; die Tabelle gilt als vorhanden, der Aufruf endet mit
     der Ausnahme.
   - *Mandant:* `openAccess` prüft den Geltungsraum vor der Abfrage, ein Fall belegt es für beide Lesungen. Die Antwort
     hängt nicht vom Mandanten ab: Ohne Tabelle hat keiner einen Eintrag, weil `recordDeletion` hier nie schreibt.
   - *Kommentar:* stimmt mit dem Code überein.
2. **Zelle S-9 und der Absatz darunter: zutreffend.** `ArchivedObjectDeletion` setzt jede unerwartete Ausnahme in
   `PERSISTENCE_UNAVAILABLE` um, auch die aus `recordDeletion`; die Transaktion rollt zurück. Für den Bestandsaufbau ist
   das vertretbar: Der Start bleibt gesperrt, statt mit einem Objekt freizugeben, das gelöscht sein muss. Einen solchen
   Eintrag kann der Aufbau nicht selbst erzeugen, er stammt aus einer Installation mit Typregister. Der Satz hat keinen
   Fall (ND-1).
3. **`NeuberechnungTest`: gleich starke Aussage.** Gezählt wird an der Komposition „stale“ nur ein Rollback nach einer
   Anweisung mit `/* rights:`. Der Start ist beim Zurücksetzen abgeschlossen, die Aufträge der Probe beginnen danach.
   Der Hintergrundtransport sperrt den Rechtezähler nicht und zählt nicht mit. Erwartet bleibt genau einer.
4. **Aufbauten: keine Erwartung abgeschwächt.** Die drei Aufbauten legen Identitäten am Objektport vorbei an; ihnen
   fehlte der Datensatz, den der reguläre Weg in derselben Transaktion schreibt. Er ist jetzt nötig, weil jede Änderung
   einer Identität den Sollzustand ableitet. Art und Zustand passen, `SERVICE` steht an der Quelle von
   `identity_responsible`. Keine Prüfung ist entfernt oder geändert. Zu `BrokerSignalsProbe` siehe ND-3.
5. **V-1 bis V-6:** siehe Tabelle.

| Befund | Ausgang | Beleg |
|---|---|---|
| V-1 | geschlossen | S-6 in `ReplayStartupPostgresTest`: fünf `SET`, Weg des `CLEAR` in die Ablage, zweiter Start; dazu S-7 und S-8 für die Quellenvermerke |
| V-2 | im Code geschlossen, DoD-Zeile offen | Tag am Fall, Matrix führt die Position mit einem Fall. Die DoD-Zeile verlangt auch die Ergänzung der als „zu ergänzen“ geführten Träger; sie liegt als Patch vor und ist noch nicht committet |
| V-3 | geschlossen | Matrix nach dem Merge neu erzeugt (`aaa5178a0`), die drei Kriterien von [LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) stehen darin |
| V-4 | geschlossen | S-1 (Rückstand 3, auch aus einem Mandanten `DELETED`), S-2 (300 s und 301 s, ohne Inhalte), S-3 (zwei Instanzen zugleich) |
| V-5 | geschlossen | S-4 mit `PORT_NOT_CONFIGURED`, `ArchiveRestore` und unverändertem Bestand |
| V-6 | geschlossen | S-5 vergleicht die Revision beider Identitäten vor und nach der archivierten Löschung |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| ND-1 | LOW | Der Plan sagt zu, dass ohne Typregister eine archivierte Löschung zu einem vorhandenen Objekt den Start mit `PERSISTENCE_UNAVAILABLE` beendet und nichts schreibt. Kein Fall fährt das. Der Code verhält sich nach dem Lesen so. | Plan §3, Absatz nach S-9 | `ArchivedObjectDeletion.kt` · `removeObject`; `PostgresStores.kt` · `recordDeletion` | ja — `make test` mit dem Fall unten | Tragende Stelle ohne Fall |
| ND-2 | INFO | Führt das Schema ohne Typregister ein Löschprotokoll, endet der Start mit einer rohen `UnsupportedOperationException`, nicht mit `InitializationFailed`. Er bleibt gesperrt; betroffen ist allein eine Fehlkonfiguration des Bestandsaufbaus. | SPEC-411 Nr. 2, SPEC-428 | `Basiskomposition.kt` · `pendingArchiveEntries` | ja — Fall zu S-9 | Fehlerform am Start |
| ND-3 | INFO | `BrokerSignalsProbe.gauge` nimmt jetzt jeden Namen an; vorher war jede Momentmetrik ein Fehler. Eine unerwartete fiele nicht mehr auf. Keine Zusage eines Falls hängt daran; eine Prüfung auf `blf.archive.pending.age` stellte die alte Schärfe her. | — | `BrokerIntakePostgresFixture.kt` · „override fun gauge“ | ja — Name in der Probe prüfen | Probe weiter als nötig |

Fall zu ND-1, für `BasiskompositionTest`; nicht gefahren. Der Attributname der Anlage muss zum Bestandsschema passen:

```kotlin
val plain = Bestandsinstallation(typed = false)
val id = plain.create(1).single()
val before = plain.database.snapshot()

val failure = assertThrows<InitializationFailed> { plain.start(listOf(DeletionEntry(plain.tenant, id, plain.now))) }

assertEquals(ErrorCode.PERSISTENCE_UNAVAILABLE, failure.code)
assertEquals(before, plain.database.snapshot())
```

## Proben und Grenzen

Nur gelesen, nichts gefahren. Laut Protokollen des Implementers sind `make test`, `make contract-test` und
`make integration-test` nach der Korrektur grün. Die Mutationen an S-9 und an den PostgreSQL-Fällen S-5 bis S-8 enden
mit Fehlschlägen; die Zuordnung habe ich nur nach Fallnamen gelesen. Der vollständige Lauf von `make e2e-embedded` war
beim Schreiben noch nicht fertig; sein Ergebnis gehört zur Closure. `make docs-check` über diesen Bericht steht aus.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-persistence-postgresql`: `PostgresStores.kt` | geprüft, ohne Befund |
| Durchstich-Aufbauten: `IdentityLifecycleFixture.kt`, `ObjektFallbackFixture.kt`, `RegistryLegacyDurchstichTest.kt`, `SourcePseudonymEqualityDurchstichTest.kt` | geprüft, ohne Befund |
| `NeuberechnungTest.kt`, `TabellenDatenbank.kt` | geprüft, ohne Befund |
| Fälle S-1 bis S-8 | gegen Plan und Verifikation gelesen, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Tragende Stelle ohne Fall (wiederkehrend) · Fehlerform am Start · Probe weiter als
nötig. Zur wiederkehrenden Klasse sind alle Aussagen des Absatzes nach S-9 geprüft; ohne Fall ist allein die aus ND-1.

## Verdikt

**Merge-blockierend:** nein. Die Korrektur ist richtig, und V-1 sowie V-3 bis V-6 sind geschlossen. Vor der Closure
bleiben der grüne Lauf von `make e2e-embedded` und die Ergänzung der Trägerpläne, von der die DoD-Zeile zu V-2 abhängt.

**Übergabe:** ND-1 an den Implementer, ND-2 und ND-3 nach seinem Ermessen. Eine weitere Nachschau ist nicht nötig.
