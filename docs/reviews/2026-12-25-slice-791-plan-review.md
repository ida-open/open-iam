# Review-Report: slice-791 — 2026-12-25

**Review-Art:** Plan — gegen Spezifikation, ADR, Hard Rules und den Code.

**Gegenstand:** Plan zu slice-791 (fremde Zeilen außerhalb der Engine verwerfen), Commit `54aa0657a`; Code auf `main`
und den Zweigen slice-434 (`9a57481d9`), slice-296 (`625794d91`), slice-775 (`182e2498e`), slice-280 (`b5823049b`).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt ihres Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein
> `pfad`-Feld auf den **geprüften Gegenstand** ist davon nicht betroffen.

**Eingangs-Kontext:**

- SPEC-300 Nr. 4 bis 6; SPEC-441 Nr. 1 a) und b), Nr. 4 c) und f);
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) c)
- `CheckedStores.kt` auf slice-434; die Aufrufer der Speicher in `blf-process`, `blf-security`, `blf-catalog`, den
  IAM-Modulen und der Referenzanwendung; `.a-check.yml`; die Build-Dateien
- Pläne zu slice-783, slice-785 und slice-788

**Nicht gefahren.** Kein Gradle-Lauf, kein Test und keine Mutation.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | I7 lässt auch das Abschalten eines Kontos scheitern. `changed` liest die Berechtigungen immer, auch bei `LEFT` und `DELETED`, wo der Sollzustand sie nicht verwendet. Führt ein Speicher eine Zuweisung ohne Rolle, behielte eine ausgeschiedene Person künftig ihr Konto; heute wird es abgeschaltet. | SPEC-441 Nr. 1 b); SPEC-225 Nr. 2 | Plan §3, I7; `DesiredStateRecorder.kt` · `changed`, `intent` | ja — Fall unten | Folge für den Entzug fehlt |
| F-2 | MEDIUM | „Relation ohne Ende“ hängt allein an der Rolle. Ändert sich eine Rolle, folgt `ProvisioningMutationParticipant` ihren Zuweisungen zu den Identitäten, und `DesiredStateRecorder` übergeht eine fehlende still. I7 verlangt für eine fremde Identität „kein Auftrag“; nach SPEC-441 Nr. 1 b) endet der Versuch als `CONFLICT`. Die übrigen Relationen, denen die Module folgen, haben keinen Ausgang. | SPEC-441 Nr. 1 b) | Plan §3, I7, I8, Satztabelle; `DesiredStateRecorder.kt` · `?: continue` | ja — Fall unten | Satz ohne vollständigen Ausgang |
| F-3 | MEDIUM | Der Umfang ist zu klein angesetzt. Im Hauptcode sind es etwa 23 Dateien statt 12: neben den 13 genannten der IAM-Module, Prozess und Sicherheit `CheckedStores.kt` und neun Aufrufer in `blf-engine`. Mit den Tests sind es um 40. Der IAM-Teil hängt am Rest nur über die Hülle und berührt die Dateien von slice-785 und slice-788. | Plan §2, Obergrenze; Modul 5 | Plan §3, „Größe“ | ja — `git grep` auf slice-434 | Schnitt |
| F-4 | LOW | Die Liste der Aufrufer ist nicht vollständig: Es fehlen der Tresor (`VaultEntry.context` trägt den Mandanten) und die Ablage der Vermerke (`MarkEntry.tenantId`). Beide prüfen den Mandanten schon und brechen ab; aus der Zeile entsteht nichts. Auch der Ist-Satz stimmt nicht: `ProcessVersionHistory` prüft ihn ebenso. | Plan §3, Liste der Aufrufer | `PseudonymEqualityForms.kt` · `checkEntry`; `SourceMarkArchiveReplay.kt`; `AccountExemptionArchiveReplay.kt`; `ProcessVersionHistory.kt` · `init` | ja — `git grep` | Liste unvollständig |
| F-5 | LOW | S1 nennt nur den fremden Mandanten. Liefert der Speicher die Aufzeichnung eines anderen Aufrufers oder einer anderen Kennung desselben Mandanten, gäbe `lookup` deren Antwort ebenso wieder. Das ist eine vertragswidrige Antwort und an derselben Stelle zu prüfen. | SPEC-441 Nr. 1 a) | Plan §3, S1; `DefaultCommandLedger.kt` · `lookup` | ja — Fall unten | Zustand ohne Zelle |
| F-6 | LOW | S2 fehlt die volle Seite. Filtert der Bau die Seite vor dem Vergleich mit `PAGE_SIZE`, endet die Suche nach einer Seite mit einer fremden Zeile, und die Aufzeichnung entsteht ein zweites Mal. | SPEC-300 Nr. 5 | Plan §3, S2; `AuditIssuerKeyRecord.kt` · `search` | ja — Fall unten | Zustand ohne Zelle |
| F-7 | LOW | I7 bricht bestehende Fälle, die der Plan nicht nennt: `FehlerwegeKontoTest` legt bis zu 1000 Zuweisungen zu Rollen ohne Objekt an, und der Name eines Falls in `KontoTest` sagt für eine unbekannte Rolle „keine Zuordnung“ zu. Umbenannte oder verlegte Fälle verlangen die Tabelle „Fall → Ziel“. | SPEC-544 Anm. 11 | `FehlerwegeKontoTest.kt` · `assignOthers`; `KontoTest.kt` | ja — `make umzugsbilanz` | Bestand nicht genannt |

## Antworten auf die Fragen

**Antwort eines fremden Mandanten in `DefaultCommandLedger`: am Code bestätigt, im regulären Betrieb nicht erreichbar.**
`lookup` prüft den Schlüssel der gelieferten Aufzeichnung nicht. `PostgresCommandStore.lock` weist einen Schlüssel eines
anderen Mandanten ab, sucht mit `tenant_id`, Aufrufer, Operation und Kennung und setzt in die Antwort den angefragten
Schlüssel ein. Es braucht also einen anderen Speicher, der seinen Vertrag verletzt. Bei PostgreSQL könnte die Prüfung
einen solchen Verstoß auch nicht erkennen.

**`AuditIssuerKeyRecord`: ebenso.** `matches` prüft den Mandanten nicht. `PostgresAuditChainStore` liest allein die
Kette des Mandanten und setzt ihn in die Antwort ein. Folge eines Verstoßes: Eine Abweichung der Schlüssellänge gilt
als aufgezeichnet und fehlt im Audit. Ein Zugriff entsteht nicht.

**Tragweite:** zweite Verteidigungslinie für eigene Adapter, keine offene Lücke am mitgelieferten. Kein Grund, den
Slice vorzuziehen.

**I7:** Dauerhaft ist die Lage regulär nicht erreichbar. `role_assignment` trägt Fremdschlüssel auf Rolle und
Identität, `ObjectStore.delete` meldet `OBJECT_REFERENCED`, und der Nachvollzug einer Löschung beendet die Zuweisungen
der Rolle. Regulär möglich ist allein der Wettlauf: Eine andere Transaktion entfernt Zuweisung und Rolle zwischen
den beiden Lesungen. Dann führt `CONFLICT` zur Wiederholung, und diese gelingt. Bei einem Speicher, der die Zusage
bricht, scheitert jede Meldung zu der Identität, also Zuweisung, Entzug einer anderen Rolle und ohne F-1
auch das Abschalten. Der Prozess kann die Zuweisung nicht selbst beenden: `END_ASSIGNMENT` verlangt das Objekt der
Rolle.

**`CheckedStores` nach `blf-model`: tragfähig.** Die Datei braucht nur `blf-api`; die Kante `kern-domain` → `kern-port`
ist erlaubt. `blf-process`, `blf-security` und `open-iam-identity` nennen `blf-model`, `open-iam-access` und
`open-iam-provisioning` erreichen es über `open-iam-api`. Eine Hülle um `AuditChainStore` darf dort nicht liegen
(`.a-check.yml` bindet den Namen an `audit/chain/`); S2 filtert an der Stelle selbst.

## Schnitt

| Slice | Inhalt | Start |
|---|---|---|
| slice-791 | H1, H2, V1 bis V4, S1, S2 | nach slice-434 und slice-296, wie geplant |
| neu (P): „Fremde Zeilen in den IAM-Modulen verwerfen“, `wave-004-kern` | I1 bis I8 | nach slice-791; nicht neben slice-785 oder slice-788 |

## Wortlaut

**F-1, F-2 und F-7, Matrix von P:** I7 ersetzen, I8 ergänzen

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| I7 | Sollzustand: a) Zuweisungen fremd, auch mehr als die Grenze; b) eigene Zuweisung, deren Rolle fremd oder nicht vorhanden ist, Identität `ACTIVE`; c) wie b), Identität `DISABLED` mit `LEFT` bzw. `DELETED`; d) wie b), die Rolle fehlt nur beim ersten Versuch | a) fremde zählen nicht, auch nicht gegen die Grenze; b) `CONFLICT`, kein Auftrag mit weniger Berechtigungen; c) Auftrag mit `DISABLED` ohne Zuordnung, die Rollen werden nicht gelesen; d) der zweite Versuch gelingt | Unit | fremde Berechtigung im Auftrag; Rolle ohne Objekt gilt als leer; Berechtigungen auch bei `LEFT` gelesen |
| I8 | Mitwirkung der Provisionierung: a) Löschung, fremde Beziehung neben eigenen; b) geänderte Rolle, deren Zuweisung zu einer fremden oder fehlenden Identität führt | a) allein die eigenen, kein `ScopeViolation`; b) `CONFLICT` | Unit | Abbruch; fremde übernommen; fehlende Identität still übergangen |

**F-2, Satztabelle von P:** Zeile zu SPEC-441 Nr. 1 b) ersetzen

| Satz | Ausgang |
|---|---|
| SPEC-441 Nr. 1 b): Relation ohne Ende | I7 b) bis d), I8 b); `account_of` und `identity_responsible`: Ausnahme, die Module lesen dort allein die Kennung bzw. den Datensatz des Lebenszyklus, nicht das Objekt am Ende |

**F-1, §6 von P:** Risiko ersetzen

> - **Verhalten bei fehlender Rolle:** Heute gilt eine zugewiesene Rolle ohne Objekt im Sollzustand als leer. Künftig
>   scheitert der Versuch (I7). Mit einem Speicher, der SPEC-441 Nr. 4 c) hält, entsteht das nur durch eine
>   gleichzeitige Löschung, und die Wiederholung gelingt. Bei einem anderen scheitern Zuweisung und Entzug für diese
>   Identität, bis der Bestand bereinigt ist; das Abschalten bei Austritt und Löschung nicht. — **Ausgang:** bei der
>   Closure.

**F-7, §3 von P, Dateitabelle:** ergänzen

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `FehlerwegeKontoTest.kt`, `KontoTest.kt` | update | Rollen der zusätzlichen Zuweisungen als Objekte anlegen; der Fall zur unbekannten Rolle erhält Namen und Erwartung aus I7, mit Zeile unter „Fall → Ziel“ |

**F-3, §1 von slice-791:** Ziel ersetzen, Ausschluss ergänzen

> **Ziel:** Liefert ein Speicher `blf-process` oder `blf-security` eine Zeile eines anderen Mandanten, verwerfen sie
> sie, bevor etwas daraus entsteht. Sie lesen über dieselbe Prüfung wie die Objektpfade.
>
> - Keine IAM-Module — P, direkt danach; er braucht die Hülle aus diesem Slice.

Dazu in slice-791 den dritten Liefer-Punkt, I1 bis I8 und ihre Zeilen in Dateitabelle, Aufruferliste und Satztabelle,
das Risiko und die Rückführung „zu groß“ nach P verschieben. **Größe von slice-791:** „etwa 25 Kotlin-Dateien, davon 15
im Hauptcode, neun davon nur mit geändertem Import. Die Tests der Hülle bleiben in `blf-engine`.“

**F-4, §1, „Ist“:** zweiten Teil ersetzen

> Von den Aufrufern unten prüfen den Mandanten `ProvisioningMutationParticipant`, der abbricht, `ProcessVersionHistory`
> für die Versionen nach dem Ereignis und die unten genannten Leser des Tresors und der Ablage.

**F-4, Liste der Aufrufer:** ergänzen

| Aufrufer | Ausgang |
|---|---|
| `PseudonymEqualityForms.kt`, `PseudonymWriteForms.kt`: `PseudonymVault.find`, `get`, `getForUpdate` | Ausnahme: Ein Eintrag mit anderem Kontext bricht ab; bei der Wahl eines neuen Tokens gilt es allein als vergeben. Kein Wert daraus wird verwendet |
| `SourceMarkArchiveReplay.kt`, `AccountExemptionArchiveReplay.kt`: `DurableMarkArchive.list` | Ausnahme: Ablage außerhalb der Datenhaltung; ein fremder Vermerk bricht den Start ab |
| `StandCauseUpgradePlan.kt` | Ausnahme: reicht den Speicher an das Einrichtungswerkzeug durch |

**F-5 und F-6, Matrix von slice-791:** ersetzen

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| S1 | Kommando-Aufzeichnung a) eines anderen Mandanten zur selben Kennung, b) desselben Mandanten mit anderem Aufrufer, anderer Operation oder anderer Kennung | a) keine Wiedergabe, das Kommando läuft als neues; b) `PERSISTENCE_UNAVAILABLE` | Unit | fremde Antwort wiedergegeben; nur der Mandant verglichen |
| S2 | a) der einzige passende Eintrag trägt einen anderen Mandanten; b) eine volle Seite mit einem fremden Eintrag, der passende eigene steht auf der nächsten | a) nicht aufgezeichnet; b) aufgezeichnet | Unit | fremder Eintrag unterdrückt die Aufzeichnung; Ende nach der ersten Seite |

**§4, Start:** Namen ergänzen. slice-791: „slice-642, slice-648, slice-767, slice-787 und slice-790“. P: „slice-785 und
slice-788“. Die allgemeine Bedingung deckt sie schon ab.

## Negativbefunde

| Geprüft | Ergebnis |
|---|---|
| Aufrufer von `ObjectStore`, `RelationStore`, `ObjectVersionProvenanceStore`, `CommandStore`, `AuditChainStore`, `OutboxStore`, `LockedObjects` auf `main` und den vier Zweigen | außer F-4 vollständig; `OutboxStore` liest allein `blf-engine`, und seine Zeilen tragen keinen Mandanten |
| neue Aufrufer auf slice-280 | allein `RecordStore` und `TenantRegistry`; beide ausgenommen |
| V1 bis V4 gegen SPEC-300 Nr. 5 und 6 | gedeckt |
| H1, falsche Ordnung | SPEC-441 Nr. 4 f) (1) verlangt aufsteigende Versionen; Lücken sind zulässig |
| I3, Rolle der Seite ohne lesbares Objekt | Verwerfen folgt SPEC-300 Nr. 5; kein bestehender Fall verlangt dort `POLICY_UNAVAILABLE` |
| Log aus `blf-model` | `System.getLogger` ist dort schon in Gebrauch |

## Summary

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 3 | 4 | 0 |

**Finding-Klassen:** Folge für den Entzug, Satz ohne vollständigen Ausgang, Schnitt, unvollständige Liste, Zustand ohne
Zelle, Bestand nicht genannt.

## Verdikt

**Baubar nach Einarbeitung und Schnitt.** slice-791 trägt Prüfung, Prozess und Sicherheit, P die IAM-Module. In der
heutigen Fassung nicht baubar, wegen F-1 bis F-3. Eine Nachschau genügt für P; für slice-791 ist keine nötig, wenn die
Wortlaute übernommen sind.

**Übergabe:** an den Planner.
