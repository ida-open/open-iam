# Review-Report: slice-545 · Positionsnachweis je Objektversion — 2026-12-20

**Review-Art:** Code

**Gegenstand:** `f307c2243..f660eb247`, Vertragsfreigabe `afcce0cd8`, Implementierung `f660eb247`.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-20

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

- `slice-545-eigenaenderungen-mit-positionsbelegen`, §3, Ergänzung zur Positionsmenge. Maßgeblich sind
  [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) und
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), ARC-004 und ARC-087,
  AGENTS.md §§3–6, Harness-Konventionen und Reviewer-Skill.
- Suche in der Spezifikation nach `changedAttributeIds`, `Positionsmenge`, `Versionsherkunft`,
  `ObjectVersionProvenanceStore`, `PROVENANCE_MISSING`, `PORT_NOT_CONFIGURED` und `equalityForms`.
  Gelesen wurden insbesondere SPEC-401 Nr. 3 und 4, SPEC-440 Nr. 2, SPEC-441 Nr. 4 a) und f),
  SPEC-446 Nr. 1 und SPEC-428 Nr. 3 a).
- [Design-Nachschau](2026-12-20-slice-545-positionsnachweis-spec-nachschau.md). Die freigegebene Einschränkung
  der Feldbelege auf das endgültige Kandidaten-`apply` und der positive Altbestandsfall waren Eingaben.

## Findings

### F-1 · HIGH · Pflichtvertrag beim Schreiber optional

**Quelle:** [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) Nr. 1–3,
SPEC-441 Nr. 4 f) (3) und (4), SPEC-428 Nr. 3 a).

**Pfad:** `EngineObjectWriter.kt` · `versionProvenance?.record(`; `ObjectComponent.kt` ·
`versionProvenance: ObjectVersionProvenanceStore? = null`;
[Adapteranleitung](../user/eigenen-adapter-schreiben.md) · „schreibt keine Belege“.

**Befund:** Eine eigene Komposition kann den Herkunftsport weglassen und dennoch eine Objektversion samt
Outbox-Ereignis festschreiben. Der Versionsleser erhält für die frische Version denselben fehlenden Beleg wie für
Altbestand und ein Prozess kann bereits an der Herkunft seiner Ereignisversion scheitern.

**Verifizierbar:** Statisch am optionalen Konstruktorargument, an der Weitergabe und am bedingten Aufruf.
Die Basiskomposition bindet den Port in beiden Speicherzweigen.

### F-2 · HIGH · Entfernte Position bleibt im Suchindex

**Quelle:** SPEC-440 Nr. 2 c) und d), SPEC-441 Nr. 4 a) (1),
[ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md) Nr. 1.

**Pfad:** `EngineObjectWriter.kt` · `objects.update(tx, after.tenantId, after, before.version)`;
`PostgresRegisteredObjectStore.kt` · `for ((attribute, forms) in equalityForms)`.

**Befund:** Das nun zugelassene Entfernen eines regulär schreibbaren optionalen Attributwerts mit
`DETERMINISTIC` schreibt den neuen Stand, übergibt dem Speicher aber keine zu entfernenden Gleichheitsformen.
Eine anschließende Suche am alten Indexeintrag liefert weiterhin die Objektkennung samt neuer Version.

**Verifizierbar:** Statisch am leeren Default der Update-Map, am Löschpfad in `writeVersion` und an
`formSelection`. Die Entfernungsprobe in `EngineObjectWriterTest` prüft Version und Positionsmenge.

### F-3 · MEDIUM · Veränderliche Eingabe bleibt an festgeschriebener Herkunft gebunden

**Quelle:** SPEC-441 Nr. 4 f) (2),
[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).

**Pfad:** `MemoryVersionProvenance.kt` · `written.copy(provenance = provenance)`;
`ObjectVersionProvenance.kt` · `val changedAttributeIds: Set<String>?`.

**Befund:** Der Vertragsspeicher übernimmt die übergebene Positionsmenge per Referenz. Verwendet der Schreiber
ein veränderliches Set und leert es nach dem Commit zur Wiederverwendung, liefert die nächste Transaktion für
die bereits festgeschriebene Version eine leere Menge.

**Verifizierbar:** Statisch an `record`, `MemoryTransaction.put` und der Rückgabe der gespeicherten Zeile in
`read`. Der Vertragsfall verwendet einwertige, unveränderte Eingabemengen.

### F-4 · MEDIUM · Testfälle trennen vollständige Menge und fremden Prozessbeleg

**Quelle:** [ADR-0135](../plan/adr/0135-positionsnachweis-je-objektversion.md),
Fitness Function „Eigener und fremder APPLY_COMMAND“, SPEC-401 Nr. 4 g).

**Pfad:** `ProcessOwnWritesTest.kt` · `fun ordinary(positions: Set<String>?)` und
`fun history(fields: List<ProcessFieldProvenance>, declared: Set<String>?)`;
`ProcessVersionHistory.kt` · `write.fields.count { it.attributeId == id } != expected`.

**Befund:** Der Leserfall zur gleichen Fremdform verwendet die vollständige Menge bei gewöhnlichen
Schreibungen und den fremden Prozessbeleg bei Altbestandsversionen. Eine frische Fremdprozessversion mit
belegter Berührung von P und fehlendem zugehörigen Feldbeleg erreicht das neue Zählorakel in keinem dieser Fälle.

**Verifizierbar:** Statisch an den beiden Aufbauten. Der gesonderte Writer-Test prüft die Ablehnung vor dem
Speichern, der Fehlertest des Prozessschritts gibt die Ablehnung im Handler vor.

### F-5 · HIGH · Nennung einer leeren Pseudonymposition bleibt ohne Version

**Quelle:** SPEC-440 Nr. 2 c) und d), SPEC-441 Nr. 4 f) (3).

**Pfad:** `EngineObjectWriter.kt` · `change.properties[it.attributeId] != null` in der Berechnung von
`forced`.

**Befund:** Ein frisches reguläres Update, das ein bereits fehlendes optionales pseudonymisiertes Attribut
ausdrücklich mit `null` nennt, fällt bei sonst gleichem Objektstand unter den frühen Rücksprung ohne Version.
SPEC-440 Nr. 2 d) erklärt die Nennung stets zur Änderung, während Nr. 2 c) die explizite Entfernung von einem
ausgelassenen Attribut unterscheidet.

**Verifizierbar:** Statisch an der Bedingung für `forced` und dem Vergleich von `before.properties` mit
`values`. Die bestehende Entfernungsprobe beginnt mit vorhandenem Wert.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| blf-api, blf-persistence-postgresql | Fehlende Herkunft, fehlendes Mengenfeld, leere und gefüllte Menge sind unterscheidbar. Der JSON-Codec sortiert nur zur Ausgabe. |
| blf-engine | Die Menge entsteht unabhängig von den gelieferten Feldbelegen. Der Writer prüft diese vor dem Objekt-Update. Die Rückschreibung berechneter Werte verwendet denselben Wertvergleich. |
| blf-engine, gewöhnliche Werte | Dezimalwerte und Dezimallisten vergleichen normalisierte Werte, Listen nach Inhalt und Reihenfolge. Zeitwerte werden am Writer auf Mikrosekunden normalisiert. |
| blf-process | Beim endgültigen Anwenden geht die gemeldete fehlende Herkunft vor Aufzeichnung und Folgeanlage in den Fehlerpfad. Positive Altbelege für die relevante Fremdposition bleiben lesbar. |
| blf-testing | Der Vertragsfall unterscheidet die vier Herkunftsformen und prüft Rollback, fremden Mandanten und Löschung. |
| referenzanwendung, harness | Beide PostgreSQL-Speicher der Basiskomposition reichen den Herkunftsport weiter. Der Durchstich liest die Positionsmenge nach Outbox-Bereinigung erneut. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Pflichtvertrag beim Schreiber optional · Entfernte Position bleibt im Suchindex ·
Veränderliche Eingabe bleibt an festgeschriebener Herkunft gebunden · Testfälle trennen vollständige Menge und
fremden Prozessbeleg · Nennung einer leeren Pseudonymposition bleibt ohne Version.

## Verdikt

**Merge-blockierend:** ja. F-1, F-2 und F-5 betreffen den produktiven Schreibpfad, F-3 den Speichervertrag
und F-4 den Negativnachweis für den Leser.

**Übergabe:** Zurück an den Implementer. Statische Prüfung am eingefrorenen Stand. `git diff --check` für
`f307c2243..f660eb247` war erfolgreich. Build, Tests und Gates liefen im Review nicht.
