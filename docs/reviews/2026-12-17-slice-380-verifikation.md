# Verifikation zu Slice 380 — 2026-12-17

**Review-Art:** Verifikation gegen Definition of Done, Plan und Spezifikation (Modul 11), kein Code-Review.

**Gegenstand:** `slice-380`, Implementer-Stand `567bd3cb4` (Merge von `main`, letzter grüner `make gates` laut
`gates-passed.head`), Prüfstand `cb2c84d92`. Der Prüfstand fügt allein den Bericht des Code-Reviews hinzu.

**Rolle:** `.claude/agents/verifier.md` · **Modell:** claude-opus-5-5 · **Datum:** 2026-12-17.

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

- `slice-380` §1 bis §4 und §6, die Listen „Ausdrücklich NICHT“ und „Benannt statt gebaut“, die Vorgänger
  `slice-323` (§3, §6) und `slice-354` (§1), der [Code-Review](2026-12-17-slice-380-review.md).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung).
- [ADR-0045](../plan/adr/0045-aenderungen-zu-eigenen-gunsten.md),
  [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `SPEC-401` Nr. 1 bis 3, `SPEC-386` Nr. 1 bis 9, `SPEC-388` Nr. 1 b), `SPEC-402` Nr. 8 und 9, `SPEC-123` e).
- `AGENTS.md` §3 und `.claude/commands/implement-slice.md` Schritte 18, 19 und 22.

## Abgleich mit der Definition of Done

| Liefer-Punkt | Bestätigt | Beleg am Code |
|---|---|---|
| 1 Handler, Bindung, Lesen und Aktivieren, Fälle je Befehl, Modus des Zählers | nein | Handler und `DECLARATIONS` in `ObjectProcessRelationCommands` und Bindung in `Basiskomposition` liegen vor. Wirkung und `NO_EFFECT` je Befehl sowie `REPLACE_RELATION` mit und ohne bisherige Relation haben Fälle. `MANAGED_TYPE_WRITE_REJECTED` fehlt für `REPLACE_RELATION` (V-1). Lesen hat einen Unit-Fall. Aktivieren und die Bindung der Komposition hält kein Fall in `make test` (V-2). |
| 2 Prüfung mit den Urhebern, Zustandsraum je Befehl | teilweise | `CREATE_RELATION` ist in beiden Zuständen vollständig belegt. Bei `DELETE_RELATION` und `REPLACE_RELATION` prüft der Fall zu eigenen Gunsten allein den Code, nicht das Ereignis `REJECTED` (V-5). `FAILED` ohne Wiederholung hält der Bestand von `ProcessKernelTest` über `FINAL_CODES`. |
| 3 Fall im PostgreSQL-Durchstich | offen bis Closure | Beide Fälle in `MutationRightsBackgroundPostgresTest` sind am Quelltext nachgerechnet (unten). Der Lauf gehört nach [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) an die Closure. |
| Tags und Matrix | nein | Die neuen Fälle tragen `@spec`, mehrere Tags nennen mehr, als der Rumpf prüft (V-3). Die Matrix stammt aus `ea75d8097` vor dem letzten Merge; dieser ändert nur eine Messdatei unter `stempel/` (V-10). |
| `make gates` grün | ja | `gates-passed.head` nennt `567bd3cb4`; der Prüfstand ändert allein `docs/reviews/`. `make stempel-check` hier: Exit 0. |
| Review | ja | Bericht in `cb2c84d92`, ein HIGH und drei MEDIUM offen. |
| Closure-Pflichten (Doku, Notiz, Register, Risiken, Paarungen) | offen | Gehören an die Closure. |

## Aufbau der Fälle, nachgerechnet

**`ObjectProcessRelationCommandsTest`.** Modell mit `relations = {link}`, `owner` hat `max` 1. Die Instanz trägt
`TRIGGER` ohne `onlyBy` und `ACTIVATOR` mit `ACTIVATION`.

- *CREATE.* `prepareRelation` liefert `ADVANCE`, `triggering` ergibt `[TRIGGER]`, `mutations.rejection` und
  `check` erhalten `[TRIGGER]` im Kontext `PROCESSING`. Die Relation `note→person` entsteht. Das Audit nennt
  `system/process`, Paket `paket` `1.2.0`, `decisionId` und `rightsChange = ([], [link])`. Die Outbox trägt
  das ganze `CauseSet` mit `ACTIVATOR` (`SPEC-386` Nr. 8 d)). Im zweiten Lauf ist `plan.changes` falsch, damit
  `NO_EFFECT` vor `checkRights`. Orakel `checked.size == 1` und ein Audit stimmen.
- *DELETE.* `previous` findet `n→p` und plant die Entfernung mit `after = null`. `Reject` lässt die Zeile stehen,
  `Allow` entfernt sie. Danach findet `previous` nichts, `NO_EFFECT` ohne `resourceId`. Das entspricht der
  Tabelle in Nr. 1.
- *REPLACE.* Aus `n→p` (`owner`) wird `n→q`. Ein zweiter Aufruf findet die bisherige nicht, die neue besteht:
  `NO_EFFECT` nach der Tabelle. Nach dem Leeren entsteht `n→q` allein. Die Orakel stimmen.
- *Enden.* „Ziel“ `n→n` hat den falschen Zieltyp, „Quelle“ `p` den falschen Quelltyp, „Kardinalität“ ein
  zweites `owner`. Alle drei ergeben `RELATION_INVALID` ohne Ereignis, „Form“ `SCHEMA_VALIDATION_FAILED` ohne.
- *Sperrwahl.* `link` liegt in `model.relations` (`ADVANCE`), `owner` nicht (`SHARED`). Ohne Modell `SHARED`,
  `ASSIGN_ROLE` `null`. Die Orakel stimmen.

**`ProcessKernelTest`.** Nicht `END_ASSIGNMENT`, also Start mit `SHARED`. `executeCommand` wertet die Felder aus,
die Sperrwahl verlangt `ADVANCE`, `ChangeRightsMode` rollt zurück. Der zweite Versuch sperrt `ADVANCE`, der Handler
läuft einmal, `revision` wird 1. Die Sperrfolge `SHARED, tenant, ledger, ADVANCE, tenant, ledger` und zwei
Abfragen mit denselben Feldern folgen daraus. Die Wiederholung mit Aufzeichnung kehrt vor der Sperrwahl zurück
und sperrt allein `SHARED`. Das stimmt mit `SPEC-386` Nr. 6 („nach der Sperre vergleicht sie … und beginnt bei
einer Abweichung neu“) und `SPEC-401` Nr. 3 c) überein.

**`RightsChangeGuardTest`.** Das Dokument hat `name = frei` und noch kein `document_owner`. Die neue Beziehung zur
Identität von `OWN` macht die Erlaubnis nachher sicher und vorher unmöglich, also `OWN_ADVANTAGE_REJECTED`. Für
`THIRD` ändert sich am Weg zu `OTHER_IDENTITY` nichts, also `Allow({0})`. Ohne `PROCESSING` in `COMPARED` wäre
es `POLICY_UNAVAILABLE`.

**Durchstich.** Fall 1: Der Befehl setzt `x_department` von `O`. Der erste Prozess endet ohne Verzweigung, weil
`x_display_name` noch nicht gesetzt ist. Das Rückschreiben (Schritt 1) erzeugt das Ereignis, der zweite Prozess
legt `Z→O` an (Schritt 2). Fall 2 mit `A` endet mit `FAILED` und `OWN_ADVANTAGE_REJECTED`. Die Orakel
`COMPLETED, COMPLETED` bzw. `COMPLETED, FAILED` folgen aus diesem Ablauf.

## Mutationen

Auf einer Wegwerfkopie von `cb2c84d92`, je Mutation der engste Gradle-Lauf, danach Kopie und Zweig entfernt.
Die Liste m1 bis m9 des Implementers steht nicht im Plan, sondern nur in der Ablage seiner Sitzung (V-9).

| Mutation | Änderung | Ergebnis |
|---|---|---|
| m8 Moduswechsel | `ProcessKernel` · `if (false && required != held)` | rot: `ProcessKernelTest` „ein Befehl mit verlangtem ADVANCE beginnt erhoehend neu und laeuft einmal“ |
| m9 Guard | `PROCESSING` aus `COMPARED` entfernt | rot: `RightsChangeGuardTest` „im Kontext PROCESSING vergleicht der Guard eine neue Beziehung wie einen Befehl“ |
| m5 auslösend (enger) | in `triggering` allein `TargetChange` ausgenommen | rot: zwei Fälle, „CREATE_RELATION wirkt …“ und „ein MutationGuard weist mit seinem Code ab“ |
| v1 Bindung Modus | `Basiskomposition` · `commandModes = ProcessCommandModes { _, _, _, _ -> null }` | überlebt: `:referenzanwendung:test` 152 Fälle grün |
| v2 Bindung Handler | `Basiskomposition` ohne `+ objects.processRelations.handlers` | überlebt: `:referenzanwendung:test` 152 Fälle grün |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | MEDIUM | Die DoD sagt `MANAGED_TYPE_WRITE_REJECTED` je Befehl zu. Der Fall prüft allein `CREATE_RELATION` und `DELETE_RELATION`, für `REPLACE_RELATION` gibt es keinen. | DoD Liefer-Punkt 1; `SPEC-401` Nr. 1 | `ObjectProcessRelationCommandsTest.kt` · `for (command in listOf(CREATE, DELETE))` | ja — `make test` mit Fall für `REPLACE` | Zusage der DoD je Befehl ohne Fall je Befehl |
| V-2 | MEDIUM | Die Bindung der Handler und der Sperrwahl in der Komposition hält kein Fall in `make test`: v1 und v2 überleben. Das Aktivieren eines Pakets belegt allein der Durchstich, und nur für `CREATE_RELATION`. Für `DELETE_RELATION` und `REPLACE_RELATION` belegt kein Lauf Bindung oder Aktivierung, für den Modus auch der Durchstich nicht. Code-Review F-2 nennt die Sperrwahl; die Klasse umfasst beide Bindungen. | DoD Liefer-Punkt 1; `SPEC-401` Nr. 3 b), `SPEC-386` Nr. 6 | `Basiskomposition.kt` · `listOf(access.assign, access.end) + objects.processRelations.handlers` und `commandModes = ProcessCommandModes(objects.processRelations::mode)` | ja — Mutationen v1, v2 gegen `make test` | Tragende Stelle ohne Fall |
| V-3 | MEDIUM | Tags nennen mehr, als der Rumpf prüft. `SPEC-386 Nr. 4 d)` und `Nr. 8 c)` stehen an Fällen mit Guard-Double, die weder die Wahl der `x` noch die Vereinigung der Ursachen ausführen. `SPEC-401 Nr. 3 e) (3)` und `SPEC-386 Nr. 9 b)` stehen an Unit-Fällen ohne Instanz. `SPEC-402 Nr. 8` steht ganz, obwohl das Unterbleiben eines entziehenden Befehls bei einem Verbot fehlt und das KDoc keinen Träger nennt (`slice-354`). `RightsChangeGuardTest` nennt `Nr. 8 c)` ohne Ursachen im Rumpf. | `implement-slice.md` Schritt 18 (Tag-Regel); [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) | `ObjectProcessRelationCommandsTest.kt` · `@spec SPEC-386 Nr. 4 d) und Nr. 8 c), d)`; `RightsChangeGuardTest.kt` · `@spec SPEC-386 Nr. 4 d) und Nr. 8 c)` | nein — Lesung Satz für Satz | Tag nennt mehr als der Rumpf prüft |
| V-4 | MEDIUM | Zwei Kriterien von [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell), die der neue Weg berührt, haben weder Fall noch Zeile in „Gegen die Kriterien im Bezug“. „Boundary (Wechsel durch Prozess)“: Ein Prozess entfernt die alte Beziehung und setzt die neue. „Negative (Mandant)“: Eine Beziehung über die Mandantengrenze soll Rechte verschaffen; kein Fall nennt ein Ende in einem anderen Mandanten. | `implement-slice.md` Schritt 13 | Plan `slice-380` §3 · „Gegen die Kriterien im Bezug“ | nein — Lesung | Kriterium des Bezugs ohne Fall und ohne Listeneintrag |
| V-5 | LOW | Die Matrix der Stände sagt für `DELETE_RELATION` und `REPLACE_RELATION` zu eigenen Gunsten „Audit `REJECTED`“ zu. Diese Fälle prüfen allein `reasonCode`, nicht das Ereignis. Der Fall „andere Person“ bei `REPLACE` prüft nur die Aktionen, weder Ausgang noch Handelnden. | DoD Liefer-Punkt 2; Plan §3 Matrix | `ObjectProcessRelationCommandsTest.kt` · `assertEquals("OWN_ADVANTAGE_REJECTED", rejected(DELETE, …).reasonCode)` | ja — `make test` | Zelle der Matrix ohne Orakel |
| V-6 | LOW | Die Datei-Tabelle in §3 nennt `ObjectMutationRights` (Parameter `context`), `Freigabe` (Deklarationen) und `RightsChangeGuardTest` in `blf-policy` nicht. Der Diff ändert alle drei. | `implement-slice.md` Schritt 17 | Plan `slice-380` §3 · `Tests in blf-engine und blf-process` | nein — Lesung | Datei-Tabelle folgt nicht dem gebauten Stand |
| V-7 | LOW | Der Kopf nennt `SPEC-386 Nr. 6` nicht, obwohl Liefer-Punkt 1 ihn zitiert. §3 Weg 6 stützt sich auf `SPEC-388 Nr. 1 b)`, „Gelesen wurden“ nennt allein `Nr. 1 a)`. | `implement-slice.md` Schritt 18 (Kopf gegen Diff) | Plan `slice-380` Kopf · `Berührte Spec-Stellen` | nein — Lesung | Kopf nennt zitierte Stelle nicht |
| V-8 | MEDIUM | Die herausgenommenen `CREATE_OBJECT` und `UPDATE_OBJECT` haben keinen Ausgang mit Kennung. „Benannt statt gebaut“ nennt „der eigene Slice nach §1“, ein solcher Slice liegt nicht vor. Code-Review F-4 nennt dasselbe mit Titel und Welle. Sonst ist die Rückführung stimmig: Keine DoD-Zeile sagt die Objektbefehle oder einen Punkt aus „Ausdrücklich NICHT“ zu. | `implement-slice.md` Schritt 24 (Ausgang mit Kennung) | Plan `slice-380` §3 · `Träger der eigene Slice nach §1` | nein — Lesung | Herausgenommener Teil ohne Träger mit Kennung |
| V-9 | LOW | Die Sensor-Belege des Implementers (m1 bis m9, Gate-Läufe) stehen in keinem Artefakt im Repo, weder in §3 noch in einem Commit. Der Verifier fand sie in der Ablage der Sitzung. | `implement-slice.md` Schritt 18 | Plan `slice-380` §3 | nein | Behauptung ohne Artefakt |
| V-10 | INFO | Die Matrix aus `ea75d8097` liegt vor dem Merge `567bd3cb4`. Der Merge ändert allein eine Messdatei unter `stempel/`, keine Test- oder Spec-Quelle. Am Inhalt der Matrix ändert sich nichts. | DoD Tags | `docs/developer/spec-abdeckung.md` | ja — `make spec-abdeckung` | — |
| V-11 | INFO | `triggering` und die Grenze von `SPEC-402` Nr. 9 bewertet Code-Review F-3. F-1 (`REPLACE_RELATION` mit gleichem Ziel) betrifft den Zustandsraum von Liefer-Punkt 2. Beide bleiben beim Review, ohne zweite Zählung hier. | Code-Review F-1, F-3 | — | — | — |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| „Ausdrücklich NICHT“ gegen DoD (`REQUEST_ASSIGNMENT`, Activity, Standwahl, Relationspfade, `DELETE_RELATION` mit `unknown`, Objektbefehle, Port-Frage) | geprüft, ohne Befund: keine DoD-Zeile sagt sie zu; `DELETE_RELATION` mit `unknown` führt aus, die Grenze trägt `slice-354` |
| „Benannt statt gebaut“ gegen DoD (`SPEC-404`, `open` vor dem ersten Lesen) | geprüft, ohne Befund |
| [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Boundary (Absturz) und Negative (nicht erlaubte Aktion) | geprüft, ohne Befund: Wiederholung mit Aufzeichnung im neuen Kernfall, Lesen ohne Deklarationen weist ab |
| [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary (Hintergrundverarbeitung), Negative (Zuordnung im Ziel) | geprüft, ohne Befund: Durchstich Fälle 1 und 2; `SPEC-404` unter „Benannt statt gebaut“ |
| Übrige Kriterien von [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) (Modell, Aktivierung, Anfragen, Rollen, Zugriffe) | geprüft: der neue Weg berührt sie nicht |
| Rückfall bei `unknown`, `CAUSES_MISSING` mit Ereignis, `FAILED` ohne Wiederholung | geprüft, ohne Befund (`FINAL_CODES`) |
| Handelnder `system/process`, Paket und `decisionId` in `EXECUTED` und `REJECTED` | geprüft, ohne Befund |
| `make stempel-check` (Integrations- und Generator-Einheiten) | Exit 0, keine Einheit ohne gültigen Stempel; 47 von 49 übernommen, zwei Stichproben `PASS` |
| E2E | nicht gefahren, nach [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b) an der Closure |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 5 |
| LOW | 4 |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zusage der DoD je Befehl ohne Fall je Befehl · Tragende Stelle ohne Fall ·
Tag nennt mehr als der Rumpf prüft · Kriterium des Bezugs ohne Fall und ohne Listeneintrag · Zelle der Matrix
ohne Orakel · Datei-Tabelle folgt nicht dem gebauten Stand · Kopf nennt zitierte Stelle nicht · Herausgenommener
Teil ohne Träger mit Kennung · Behauptung ohne Artefakt

## Verdikt

**Merge-blockierend:** ja. Liefer-Punkt 1 und der Haken „Tags“ sind nicht bestätigt (V-1 bis V-3), dazu der
offene HIGH des Code-Reviews. V-1 bis V-7 kann der Implementer im Slice schließen. V-8 verlangt den Träger mit
Kennung vor der Closure.

**Übergabe:** Die Findings gehen an den Implementer, die Klassen in §7. Die Closure fährt den Durchstich auf dem
Lieferstand und verankert ihn mit Commit.
