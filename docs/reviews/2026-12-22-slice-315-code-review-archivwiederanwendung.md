# Review-Report: slice-315 — 2026-12-22 (Code-Review Teil A: Archivwiederanwendung, Start, Komposition)

**Review-Art:** Code — gegen Plan, Entscheidungen, Spezifikation und Hard Rules. Teil B (Kontoausnehmungen,
[ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md),
Schreibpfad, `matchKey`, Keycloak) prüft ein
eigener Lauf.

**Gegenstand:** slice-315, Diff `3a66920be..611c16baf` (Zweig `slice-315`).

**Skill:** `.harness/skills/reviewer.md` @ Version 12 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- Slice-Plan slice-315 (§1 bis §8) und die Übergabe r2 des Implementers, als Behauptung gelesen.
- [ADR-0129](../plan/adr/0129-folgen-der-loeschung-beim-anwenden-des-loeschprotokolls.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit).
- Spezifikation: SPEC-125 d), e), g), SPEC-225, SPEC-308 Nr. 1 a), SPEC-341, SPEC-362, SPEC-366, SPEC-386 Nr. 6,
  SPEC-402 Nr. 7 und 8, SPEC-411, SPEC-428, SPEC-451 Nr. 6.
- `AGENTS.md` (Hard Rules).

**Maßstab:** Die Spezifikation ist das Zielbild. Eine Abweichung des Codes ist ein Befund am Code; wo die Spezifikation
schweigt oder sich widerspricht, steht eine offene Norm.

**Proben** (Wegwerfkopie des Stands, zwei Gradle-Läufe, 2 min 4 s und 37 s):

- P1, `BasiskompositionTest` mit registriertem Typ `role`: `commands.update` einer Identität ohne Zuweisung gelingt,
  mit Zuweisung endet sie in `ClassCastException` aus `DesiredStateRecorder.permissions`.
- P2, `SourceMarkArchiveReplayTest`: Ein `SET` `DELETED` mit anderem `keyId` zur selben `markId` beendet die
  Wiederanwendung mit `IllegalStateException` als Ursache.
- P3, Mutation `if (outcome.failed) return` in `ArchiveTransport.loop`: Alle Fälle von `:referenzanwendung:test`
  bleiben grün.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Der neue Teilnehmer leitet bei jeder Änderung einer Identität, ihrer Relationen oder ihrer Rolle den Sollzustand ab, und der Recorder wandelt `permissions` nach Text, obwohl der registrierte Typ und SPEC-308 Nr. 1 a) eine Liste führen. Jede solche Änderung an einer Identität mit Rolle scheitert mit `ClassCastException` (P1), auf `main` gelang sie; in der Wiederanwendung verhindert derselbe Fehler dauerhaft den Start. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung), SPEC-308 Nr. 1 a), SPEC-451 Nr. 6 | `DesiredStateRecorder.kt` · `get(PERMISSIONS) as TypedValue.Text?`; `ProvisioningMutationParticipant.kt` · `desired.changed(tx, tenantId, survivors.sorted()` | ja — `make e2e-embedded` (nicht gefahren) | Teilnehmer erweitert Reichweite einer bekannten Formabweichung |
| F-2 | MEDIUM | Zu einem vorhandenen Sperrvermerk verlangt `check` gleiches `keyId` und gleichen Suchwert. Hat ein Lauf den Suchwert nach der Sicherung unter neuem Schlüssel fortgeschrieben, legt die Löschung nach dem Restore den Vermerk mit altem Schlüssel an, und der archivierte `SET` bricht jeden Start ab (P2); SPEC-362 Nr. 6 verlangt eine allein verschärfende Änderung. | SPEC-362 Nr. 2, 4 b) und 6 | `RecordSourceMarks.kt` · `check(before.copy(kind = block.kind, createdAt = block.createdAt) == block)` | ja — ein Fall in `make test` | Wiederanwendung scheitert an zulässig verschiedenem Suchwert |
| F-3 | MEDIUM | Kein Fall fährt die Schleife des Transports nach einem Fehler. Endet sie beim ersten Ablagefehler, bleibt `make test` grün (P3); der Rückstand bliebe bis zum Neustart liegen und fehlte nach einem Verlust der Datenhaltung in der Ablage. | SPEC-411 Nr. 2 | `ArchiveTransport.kt` · `val delay = if (outcome.failed) {` | ja — Mutation unter `make test` | Tragende Stelle ohne Fall |
| F-4 | MEDIUM | Offene Norm: Das Lastenheft sagt nach dem Restore Attributwerte „in Aufträgen“ als nicht mehr vorhanden zu, SPEC-125 d) lässt den Scanner in Aufträgen nichts finden, SPEC-125 e) und g) nennen allein nicht abgeschlossene. Der Code folgt e) und g): Ein Auftrag in `VERIFIED` oder überholt in `DISCARDED` behält den Abgleichswert der gelöschten Person, etwa ihre E-Mail-Adresse. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) Boundary (Löschen nach Restore), SPEC-125 d), e), g) | `OrderWriter.kt` · `if (current.state == OrderState.VERIFIED` | nein — Entscheidung nötig | zwei Stellen derselben Festlegung ohne Abgleich |
| F-5 | LOW | Neue Zeilen in `src/main` unter `blf/` und `iam/` sind länger als 120 Zeichen, gezählt 81 im ganzen Diff, Teil B eingeschlossen. | Reviewer-Skill, „Kotlin-Zeile über 120 Zeichen“ | `ObjectComponent.kt`, `ArchivedObjectDeletion.kt`, `SourceMarkRecords.kt`, `ProvisioningMutationParticipant.kt` und weitere | nein — kein Gate | Kotlin-Zeile über 120 Zeichen |
| F-6 | INFO | Offene Norm: Je wirksamem Vermerk entsteht ein `CAUSES_UNKNOWN`, bei einem `CLEAR` ohne Fachdatensatz am Mandanten. SPEC-402 Nr. 8 und SPEC-125 g) (9) legen das nur für Entzug und Löschprotokoll fest; für Vermerke nennt die Spezifikation weder Ereignis noch Bezug. | SPEC-362 Nr. 6, SPEC-402 Nr. 7 i) und Nr. 8 | `SourceMarkArchiveReplay.kt` · `"CAUSES_UNKNOWN", reference` | nein | Spezifikation schweigt zu gebautem Audit |
| F-7 | INFO | Scheitert die Lieferung eines Mandanten dauerhaft, wartet der gemeinsame Backoff für alle: je Mandant dann eine Seite in bis zu 300 s. SPEC-411 Nr. 2 legt den Umfang des Backoffs nicht fest. | SPEC-411 Nr. 2 | `ArchiveTransport.kt` · `failed = failed \|\| deletionResult.isFailure` | nein | Backoff über Mandanten geteilt |

### Reichweite von F-1

- **Auslöser:** Komposition mit `AccessTypeModule` und `open-iam-provisioning`, Identität mit bestehender Relation
  `role_assignment`. Dann scheitern Objektbefehl, Rückschreiben einer Berechnung, Prozessbefehl und Relationsbefehl
  an dieser Identität sowie jede Änderung der Rolle. Ein Ziel muss nicht gebunden sein.
- **Wie die Zuweisung entsteht:** mit gebundenem `assignmentParticipant` oder in einer Zeit mit
  `provisioningEnabled = false`. Mit dem Recorder an der Zuweisungsschranke scheitert schon die Zuweisung, auch auf
  `main`. Der neue Teilnehmer benutzt stets den Recorder, auch wenn `assignmentParticipant` gebunden ist.
- **Bestehender Fall:** `MutationRightsBackgroundPostgresTest` „bei einer bestehenden regulären Rolle wird die eigene
  begünstigende Berechnung zurückgehalten“ ändert eine Identität mit dieser Relation. Aus dem Code gelesen wird er rot;
  gefahren ist er nicht. Die Übergabe meldet die Durchstichfälle nur als übersetzt.
- **Einordnung:** Die Formabweichung besteht auf `main` und gehört zu slice-246. Das Scheitern der gewöhnlichen
  Änderung entsteht erst mit diesem Diff und ist deshalb in slice-315 zu beheben. Der Plan nennt die Form als Grenze,
  nicht diese Folge.

F-2 ist heute nicht erreichbar: Kein Weg im Produktcode legt `iam_source_link` an (slice-460, slice-510).

## Konstruktor der Basiskomposition nach ADR-0145

Die zwei geänderten Zeilen in `tools/repo/process-proof/soll.tsv` sind aus der gebauten Form übernommen. Eigenständig
verglichen wurden die Rümpfe aus `jvm-bodies.txt` (JDK 25) von `main` und Zweig, um Sprungziele und Slots bereinigt,
und mit der Quelle gelesen. **Ergebnis: bestätigt, ohne Befund an den geschützten Relationen.**

- Dieselbe Instanz `standCauses` geht an die Zuweisungsschranke (unverändert) und neu an `IdentityMutationParticipant`,
  `AccessMutationParticipant` und `SourceMarkArchiveReplay`.
- Prozesskern, Katalog, Broker-Empfang, Ressourcenspeicher und Löschspeicher stehen nicht im Unterschied. Alle übrigen
  geführten Zeilen der Sollform sind unverändert.
- Neu sind allein: die Teilnehmer für Zugriff und Provisionierung, die drei Wiederanwendungen, der Transport, das
  Argument
  `assignsRoles`, ein geändertes Argument von `OrderProcessor` (Teil B) und der Startabschnitt.
- Startabschnitt: Wiederanwendung in `initialize`, danach `pendingCount`, danach `ModuleRegistry.start`. Jede
  `RuntimeException` führt zu `close()` und wird weitergeworfen.
- Der synthetische Konstruktor unterscheidet sich allein im neuen Parameter; sein Default ist
  `calculationMessaging?.observability`.
- Beide Hashwerte sind für JDK 21 und JDK 25 gleich den Einträgen der Sollform.

Die Bestätigung gilt der Struktur. F-1 ist eine Folge der neuen Teilnehmerbindung, die dieser Prüfer nicht sieht.

## Angleichung von Spezifikation und Sollform an den Code

- `spec/` ändern allein `1774b9809` und `705b763d0`, je zusammen mit
  [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md) bzw.
  [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md), beide `Accepted`.
  Die Stellen aus Teil A (SPEC-082, SPEC-125, SPEC-341, SPEC-440, SPEC-451, SPEC-653, SPEC-362, SPEC-364) stehen in
  `Schärft:` der ersten. Eine Angleichung ohne tragende Entscheidung ist in Teil A nicht gefunden.
- `soll.tsv` ändert `d6c92535a` nach dem Code. Das trägt
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md) Nr. 5 nur mit unabhängiger
  Bestätigung; sie steht im Abschnitt darüber.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Reihenfolge je Mandant: Löschprotokoll, Ausnehmungen, Sperren und Zurückhaltungen, Registrierung, Freigabe | geprüft, ohne Befund |
| Teilfehler, `CONFLICT`, erneuter Start, mehrere Mandanten, `DELETED`-Mandant, unlesbare oder fremde Ablage | geprüft, ohne Befund außer F-1 und F-2 (beide schließen die Freigabe) |
| Transaktionsgrenze je Eintrag, Sperrreihenfolge nach SPEC-386 Nr. 6, Mandantentrennung | gelesen, ohne Befund; kein Lauf gegen PostgreSQL |
| `SET`/`CLEAR`, `ClosedMark`, `DELETED` vor `UNLINKED`, Vereinigung der Zurückhaltung | geprüft, ohne Befund außer F-2 |
| Schemaressourcen von Identity und Access, Audit der Löschung mit genau einem `CAUSES_UNKNOWN` | gelesen, ohne Befund |
| Neue Testfälle in Identity (9), `blf-testing`, Access, Transport und `BasiskompositionTest`: KDoc gegen Rumpf | geprüft, ohne Befund außer der Lücke F-3 |
| Inline-Suppression in Kotlin und Java, reiner Move in `ca96fcba4` | geprüft, ohne Befund |
| Umzugsbilanz: Ziel und Rest des umbenannten Durchstichfalls bestehen | geprüft, ohne Befund |
| Beispiel B39 gegen `blf/testing/blf-testing/build.gradle.kts` | geprüft, gemeinsamer Teil gleich, ohne Befund |
| Stempel | Herkunft nicht nachgefahren; Hinweise auf Handänderung nicht gesucht |
| Durchstich- und Integrationsfälle | nur gelesen, nicht gefahren |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 1 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Teilnehmer erweitert Reichweite einer bekannten Formabweichung · Wiederanwendung
scheitert an zulässig verschiedenem Suchwert · Tragende Stelle ohne Fall · zwei Stellen derselben Festlegung ohne
Abgleich · Kotlin-Zeile über 120 Zeichen · Spezifikation schweigt zu gebautem Audit · Backoff über Mandanten geteilt

## Verdikt

**Merge-blockierend:** ja, wegen F-1. F-2 und F-3 blockieren nicht: F-2 hat heute keinen Erzeuger, F-3 ist eine
Testlücke ohne beobachteten Fehler. F-4 blockiert den Code nicht, er folgt SPEC-125 e) und g).

**Übergabe:** F-1, F-2, F-3 und F-5 an den Implementer, F-4 und F-6 als offene Norm an den Architect. Die Korrektur
von F-1 bis F-3 braucht eine gezielte Nachschau. Der Report ersetzt keine Verifikation.
