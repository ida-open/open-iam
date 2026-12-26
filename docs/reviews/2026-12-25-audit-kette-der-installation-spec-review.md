# Review-Report: Spec-Entwürfe zur Audit-Kette (slice-807, slice-808) — 2026-12-25

**Review-Art:** Spec — Entwürfe gegen Lastenheft, benachbarte Festlegungen und Code; dazu die beiden Slice-Skizzen.

**Gegenstand:** gegen `main` `a08fa85a2`, beide Patches ändern allein `spec/specification.md`:

- **807:** `audit-eigene-kennung.md` und `.patch`
- **808:** `audit-fremde-zeilen.md` und `.patch`, aufgesetzt auf 807

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen. Die Kennungen sind auf Wunsch des Auftrags
> verlinkt; die Ziele stehen gesammelt am Ende.

**Eingangs-Kontext:**

- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
- [SPEC-123][sp123], [SPEC-222][sp222], [SPEC-352][sp352], [SPEC-354][sp354], [SPEC-440][sp440], [SPEC-441][sp441],
  [SPEC-542][sp542]
- `AuditEventDraft`, `ChainedAuditWriter`, `PostgresAuditLog`, `PostgresAuditChainStore`, `AuditRecordChecks`,
  `StoredAuditVerifier`, `RestoredChain`, `StoredAuditRecovery`, `MemoryAuditLog` und ihre Fälle

**Selbst gefahren:** zwei Proben an einem eigenen PostgreSQL 19 (Image der Integrationseinheit) mit dem DDL des
Referenzschemas und den auf `main` gebauten Klassen, darunter Prüfer und Restore; danach entfernt. Für 808 lief das SQL
der Notiz als Ersatz für `verificationRecords` der Installation. Beide Patches lassen sich nacheinander anwenden.

**Nicht gefahren:** `make gates`, `make docs-check`, Integration, E2E. Für Mandanten lief allein der heutige Leseweg.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | **807:** Abweichung A besteht nicht. `AuditEventDraft` weist ein Ereignis mit `tenantId` und `installationId` schon beim Bau ab, auch über `copy`. Szenario: K2 und K3 enden mit `IllegalArgumentException` im Aufbau, nie mit `ScopeViolation`; ihre Mutation wird nie rot, und die Änderung an `ChainedAuditWriter` hätte keinen Fall, der sie hält | [SPEC-123][sp123] a) „statt dessen“; `AuditEventDraftTest` prüft genau das | `audit-eigene-kennung.md` · §1 „A, klein“, Tabelle, „Akzeptiertes Negativ“; §3 K2, K3, `ChainedAuditWriter.kt` | ja — `require((tenantId == null) != (installationId == null))` in `Audit.kt` | Aussage stimmt nicht mit dem Code überein |
| F-2 | MEDIUM | **808:** Das „akzeptierte Negativ“ ist zu eng beschrieben und braucht eine Entscheidung. Unsichtbar ist jede Kette, deren Mandantensatz fehlt, nicht nur die eines nie angelegten Mandanten. Szenario: Wer in den Speicher schreibt, löscht den Satz von A aus `blf_tenant`; das Gate übergeht A, und Änderungen in dessen Kette meldet niemand | [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität) b) „jede“; [SPEC-222][sp222] Nr. 4 a) „jedes Mandanten“ | `audit-fremde-zeilen.md` · §1 „Akzeptiertes Negativ“ | ja — Probe T3; `tenantIds()` liest allein `tenants.list`, das DDL hat keinen Fremdschlüssel auf `blf_tenant`. Der Löschfall ist daraus abgeleitet, nicht gefahren | Eingriff außerhalb jeder geprüften Kette |
| F-3 | LOW | **808:** „Beide Lesewege“ hat den falschen Bezug. Der Satz davor nennt `verificationRecords` und `verificationCheckpoints`; gemeint sind `records` und `verificationRecords` | [SPEC-441][sp441] Nr. 7 | `audit-fremde-zeilen.patch` · erster Abschnitt | nein — Lesart | Mehrdeutiger Bezug |
| F-4 | LOW | **807 und 808:** Die Skizzen nennen die Sensor-Beschreibungen nicht, obwohl die Targets neue Fälle fahren | `AGENTS.md` §4 | `audit-eigene-kennung.md` · §3; `audit-fremde-zeilen.md` · §5 „Dateien“ | ja — `harness/sensors/contract-test.md`, `integration-test.md`, `durchstich.md` | Sensor-Beschreibung nicht nachgezogen |
| F-5 | LOW | **807:** `PERS-CT-18` verlangt, dass die Meldung keine Installation nennt. Die Regel dazu verbietet nur die Kennung eines Mandanten. Die Lücke ist älter, der Entwurf ändert aber genau diesen Absatz | [SPEC-441][sp441] Nr. 2 g) (2) | `audit-eigene-kennung.patch` · zweiter Abschnitt | nein — Lesart | Prüfform ohne Regel |
| F-6 | INFO | **808:** Das Framework entfernt eine fremde Zeile nie, jede Prüfung meldet sie weiter. Der Betreiber erfährt das nirgends | `AGENTS.md` §6 Schritt 7 | `docs/user/betrieb-audit.md` · Zeile `CHAIN_BROKEN` | ja — Tabelle der Befunde | Anwenderdoku nicht nachgezogen |

## Vorschlag

**F-1:** In §1 entfallen Abweichung A und der Absatz „Akzeptiertes Negativ“. An ihre Stelle tritt:

> Ein Ereignis mit beiden Kennungen oder mit keiner gibt es nicht: `AuditEventDraft` weist es beim Bau ab, belegt in
> `AuditEventDraftTest`. Der Vergleich einer Kennung im Kern genügt deshalb.

In der Tabelle steht beim Kern statt „`tenantId` ungeprüft“ und „`installationId` ungeprüft“ jeweils „die andere
Kennung schließt `AuditEventDraft` aus“; „beide Kennungen zugleich nein“ entfällt. In §3 entfallen K2, K3 und die Zeile
zu `ChainedAuditWriter.kt`. Dafür:

> Der Produktcode bleibt unverändert; der Slice ergänzt Fälle, Vertrag und Double.

Der Spec-Text bleibt, auch „und keine `installationId`“. Er sagt dasselbe wie [SPEC-123][sp123] a).

**F-2:** In §1 von 808 statt des Absatzes „Akzeptiertes Negativ“:

> **Nicht in diesem Slice:** Zeilen in `blf_audit`, deren `tenant_id` keinen Mandantensatz hat, meldet niemand. Das gilt
> auch, wenn jemand den Satz eines Mandanten löscht; dessen ganze Kette bleibt dann ungeprüft. Ob das Gate solche
> Kennungen meldet, entscheidet der Mensch.

Frage an den Menschen, mit Empfehlung ja:

> Soll die Audit-Prüfung auch melden, wenn Audit-Ereignisse zu einem Mandanten vorliegen, den die Installation nicht
> führt?

Einen Mandantensatz löscht das Framework nie, auch nicht in `DELETED`. Ein solcher Rest ist also immer ein Eingriff
oder ein Schaden. Bei ja entsteht ein eigener Slice mit Festlegung in [SPEC-222][sp222] Nr. 4; bei nein steht die Grenze
dort als Lesart. 808 wartet darauf nicht.

**F-3:** In [SPEC-441][sp441] Nr. 7 statt „Beide Lesewege liefern …“:

> `records` und `verificationRecords` liefern jedes Ereignis der Kette, gleich welche Position es trägt.

und am Ende statt „In `TENANT(t)` liefern beide allein Ereignisse von t.“:

> In `TENANT(t)` liefern `records` und `verificationRecords` allein Ereignisse von t.

**F-4:** Unter den berührten Dateien ergänzen, für 807:

> `harness/sensors/contract-test.md`: Der Satz zu `PERS-CT-18` nennt auch das Ereignis einer anderen Installation.

und für 808:

> `harness/sensors/integration-test.md` (Absatz zum Lesebild der Prüfung) und `harness/sensors/durchstich.md` (Absatz
> zum Audit-Verifier): fremde Zeilen und Zeilen mit `sequence` 0 oder kleiner.

**F-5:** In [SPEC-441][sp441] Nr. 2 g) (2), im Patch zu 807:

> Meldung und Ausnahme nennen keine Kennung eines Mandanten oder einer Installation und nichts über deren Daten
> (SPEC-300 Nr. 6).

**F-6:** In `docs/user/betrieb-audit.md` nach der Tabelle, mit 808:

> Eine eingefügte Zeile entfernt open-iam nicht. Jede Prüfung meldet sie, bis der Betreiber sie bereinigt hat.

## Ergebnisse der Proben

Jede Probe beginnt mit drei Ereignissen, einem Prüfpunkt und dessen Ereignis. „Neu“ ist das SQL aus der Notiz zu 808.

| Probe | Heute | Neu |
|---|---|---|
| Kette der Installation unverändert | `OK` | `OK` |
| Installation, eigene Kennung, `sequence` 0 | **`OK`** | `HASH_MISMATCH` an der Zeile, `CHAIN_BROKEN` an ihr und am Nachfolger |
| Installation, eigene Kennung, `sequence` −1 | **`OK`** | wie bei 0 |
| Mandant, `sequence` 0 | **`OK`** | nicht gefahren |
| Mandant, `sequence` −1 | **`OK`** | nicht gefahren |
| Installation, fremde Kennung in der Mitte, kleiner oder größer als die eigene, gleiche `sequence` | **`OK`** | `CHAIN_BROKEN` und `HASH_MISMATCH` an der Zeile |
| Installation, fremde Kennung am Ende | **`OK`** | dieselben, dazu `CHAIN_BROKEN` am Kopf |
| Installation, fremde Zeile mit unlesbarem Inhalt | **`OK`** | `HASH_MISMATCH` an der Zeile |
| Installation, Kennung des letzten Glieds geändert | `CHAIN_BROKEN` an ihm | `CHAIN_BROKEN` und `HASH_MISMATCH` an ihm |
| Installation, Kennung des ersten oder zweiten Glieds geändert | `CHAIN_BROKEN` am Nachfolger | nicht gefahren |
| Mandant, Zeile von a mit `tenant_id` b eingefügt | a `OK`; b `CHAIN_BROKEN` und `HASH_MISMATCH` an ihr | unverändert |
| Zeile mit einer `tenant_id` ohne Mandantensatz (T3) | alle Mandanten `OK`; für die Kennung `TENANT_UNKNOWN` | unverändert |

**Seitenwechsel:** 26 Zeilen, davon 20 fremde aus vier Kennungen und zwei eigene mit `sequence` 0 und −1; bis zu fünf
Zeilen je Position, eine beschädigt. Mit `limit` 1, 2, 3, 5, 26 und 100 kam jede genau einmal und in fester Reihenfolge.

**Restore:** Mit einem fremden `AUDIT_RESTORE` derselben `restoreId` entsteht heute das eigene Ereignis. Mit dem neuen
Leseweg ohne Filter entsteht keines.

**Aufwand:** Bei rund 200.000 eigenen Zeilen und keiner fremden liest eine Seite zu 100 in weniger als 1 ms. Alle drei
Bereiche nutzen den Primärschlüssel, der Cursor den Index auf `audit_id`.

## Antworten zu 807

1. **Wortlaut: stimmt, Präzisierung ohne ADR.** Dass die Ereignisse der Installation deren eigene Kennung tragen, folgt
   schon aus [SPEC-352][sp352] Nr. 1, [SPEC-354][sp354] und [SPEC-222][sp222] Nr. 4 e). Der Adapter prüft es heute. Das
   Lastenheft bleibt unberührt. Außer F-5 fehlt keine Stelle.
2. **Abweichung A: nicht nachvollziehbar,** siehe F-1.
3. **Abweichung B: bestätigt und belegt.** `eventRows` filtert Seite und Cursor mit der eigenen `installation_id`. Für
   Mandanten gilt B nicht, solange die `tenant_id` einen Mandantensatz hat (F-2).
4. **Skizze:** Schnitt richtig, ohne K2 und K3 kleiner. K1, K4, A1, V1 und D1 sind sinnvoll, ihre Mutationen passen. Die
   Auslöser stimmen: `blf-testing` macht die Stempel der Integration ungültig, und `RestoreStartReihenfolgeTest` muss
   die Kennung `werk` übergeben. Jede Datei unter `referenzanwendung/` löst nach [SPEC-542][sp542] Anm. 10 Nr. 7 alle
   E2E-Targets aus.

## Antworten zu 808

1. **`sequence` 0 und −1: ja, die Prüfung meldet heute `OK`,** für Installation und Mandant.
2. **Restore: ja, die Ableitung stimmt.** `recorded` vergleicht allein die `restoreId`. Der Filter in `RestoredChain`
   ist nötig. Er darf erst nach der Bildung des Cursors greifen, sonst bleibt die Schleife an einer Seite aus lauter
   fremden Zeilen stehen oder endet zu früh. U1 sollte deshalb auch eine volle Seite fremder Zeilen enthalten.
3. **Die Lösung trägt.** Das Paar (`sequence`, `installation_id`) ist eindeutig, die `audit_id` bestimmt genau eines,
   und jede Seite beginnt echt dahinter. Verlust und Endlosschleife sind damit ausgeschlossen, solange der Bestand
   während der Prüfung feststeht; das sichern das Lesebild und beim Restore die Sperre des Kopfs.
4. **Offenlegung: keine.** Ein Befund trägt nur Code und `auditId`. Für Mandanten bleibt der Filter auf `tenant_id`.
5. **Ohne ADR: richtig.** Port, DDL und Zuständigkeiten bleiben; der Adapter erfüllt [SPEC-222][sp222] Nr. 4 e).
6. **„Akzeptiertes Negativ“: nicht eindeutig gedeckt.** Das Glossar bindet die Prüfung an einen Mandanten,
   [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität)
   b) verlangt aber die Meldung jeder Einfügung. Es braucht eine Entscheidung (F-2).
7. **Skizze:** Schnitt, Fälle und Auslöser richtig, mit F-4 und der Ergänzung zu U1. Die Reihenfolge nach 807 stimmt.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| 807, [SPEC-440][sp440] Nr. 6 d), [SPEC-441][sp441] Nr. 7, `PERS-CT-18`, Historie-Zeile | geprüft, ohne Befund |
| 808, [SPEC-222][sp222] Nr. 5 (a) und Historie-Zeile | geprüft, ohne Befund |
| Decken-Regel in beiden Patches | geprüft, ohne Befund |
| Weitere Nutzer von `records` und `verificationRecords` | geprüft, ohne Befund |
| Schreibwege in beide Ereignistabellen | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Aussage stimmt nicht mit dem Code überein · Eingriff außerhalb jeder geprüften
Kette · Mehrdeutiger Bezug · Sensor-Beschreibung nicht nachgezogen · Prüfform ohne Regel · Anwenderdoku nicht
nachgezogen

## Verdikt

**807:** frei. F-1 betrifft allein Notiz und Skizze und ist zu beheben, bevor der Plan entsteht. F-5 passt in den Patch.

**808:** frei. F-3 gehört vor dem Merge in den Patch. F-2 geht als Frage an den Menschen und hält 808 nicht auf.

**Übergabe:** an den Verfasser für F-1 und F-3 bis F-6, an den Menschen für F-2. Dieser Report ist ein Lauf-Beleg.

[sp123]: ../../spec/specification.md#spec-123--audit-ereignis
[sp222]: ../../spec/specification.md#spec-222--audit-kette-prüfpunkte-prüfoperation-restore-und-schlüssel
[sp352]: ../../spec/specification.md#spec-352--audit-der-installation
[sp354]: ../../spec/specification.md#3-defaults-und-konstanten
[sp440]: ../../spec/specification.md#spec-440--objekt--und-relationsports
[sp441]: ../../spec/specification.md#spec-441--persistenz-ports-sperren-und-zähler
[sp542]: ../../spec/specification.md#7-festlegungen-der-harness-werkzeuge
