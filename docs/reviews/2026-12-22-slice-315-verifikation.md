# Review-Report: slice-315 — Verifikation — 2026-12-22

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Lastenheft, Spezifikation und angenommene Entscheidungen.

**Gegenstand:** Zweig `slice-315` @ `ca06922a5` (nicht auf `main`), verglichen mit seinem Vorgänger `7850d3dad` auf
`main`. Alle Dateien des Unterschieds nennt `git diff --name-only 7850d3dad ca06922a5`.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- Plan slice-315 (§1, §2, §3, §6) und die Übergabe des Implementers samt Lauf- und Mutationsprotokollen
- Code-Reviews und Nachschauen A bis C zu slice-315 vom selben Tag
- [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md),
  [ADR-0155](../plan/adr/0155-vollstaendige-schreiberpruefung-und-ursprung-der-ausnehmung.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md)
- [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)
- SPEC-125, SPEC-301 Nr. 7, SPEC-362, SPEC-364, SPEC-365, SPEC-411, SPEC-424 Nr. 3, SPEC-428, SPEC-545
- `AGENTS.md` §3 (Hard Rules), `harness/conventions.md` (Kritikalität)

---

## DoD-Punkte

Stand *belegt* heißt: ein bestandener Fall prüft die Zusage. *Ausstehend* heißt: Der Punkt gehört an die Closure.

| DoD-Punkt | Stand | Kritikalität | Beleg |
|---|---|---|---|
| Nr. 1: Wiederanwendung vor `READY` | erfüllt in `make test`; PG-Lauf ausstehend | korrektheitskritisch: Gelöschtes kehrte zurück | `BasiskompositionTest` „Ein archivierter Löscheintrag wirkt vor der Freigabe genau einmal“ und „Ein Fehler der Wiederanwendung verhindert den Start …“, `IdentityArchiveStartupTest`; eigene Mutation v2 rot |
| Nr. 2: SPEC-125 g), Schreiber, `Link`, Korrelation | erfüllt in `make test`, `make contract-test`, `make integration-test`; PG-Fachfälle ausstehend; Rest V-6 | sicherheitskritisch: beendeter Zugriff lebte wieder auf | `ArchiveDeletionReplayTest`, `ArchivedIdentityDeletionTest`, `AuftragLoeschungTest`, `AssignmentGateTest`, `WriterFitnessTest`, `PERS-CT-29` in beiden Adaptern; PG-Fälle in `PrincipalIdentityDurchstichTest` geschrieben |
| Nr. 3: Vermerke, Ausnehmungsschutz am Speicher-Double | erfüllt | sicherheitskritisch: ausgenommenes Konto würde verändert | `AccountExemptionArchiveStartTest`, `SourceMarkArchiveReplayTest`, `AusnehmungsschutzTest`, `GelieferteKennungTest`, `BasiskompositionTest`; `TGT-CT-16` an Keycloak und Memory |
| Nr. 3: Restore-/PG-Nachweis der Ausnehmungen | **offen** | sicherheitskritisch | kein Fall, V-1 |
| Nr. 3: Archivtransport | **offen** in drei Teilzusagen | korrektheitskritisch: Ein nicht versandter Löscheintrag fehlt nach dem Restore | Ausbuchen nach `append`, Nachholen und Backoff belegt (`ArchiveTransportTest`, `ArchiveRetriesTest`; Mutation v1 rot); Rest V-1 und V-4 |
| Tags und Matrix | **offen** | unkritisch | Form geprüft (`make spec-abdeckung` Exit 0), Matrix vor dem letzten Merge erzeugt, V-3 |
| Positionen [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | **offen** | korrektheitskritisch, Nachweis der Wiederherstellung | kein Tag, V-2 |
| `make gates` | erfüllt | — | Lauf des Aufrufers auf `ca06922a5` bis `stempel-check`, Gate-Nachweis nennt `ca06922a5` |
| `make stempel-check` | erfüllt | — | im selben Lauf: „Selbstprobe und Stempel gueltig“, keine Einheit genannt |
| `make e2e-embedded`, `make keycloak-e2e-embedded` | ausstehend | — | an der Closure auf dem Stand, der nach `main` geht |
| Review | erfüllt | — | Berichte liegen vor; Nachschau C blockiert nicht, ihre Lücken NC-1 und NC-2 sind in `8042ba3c1` geschlossen |
| Verträge und Bedienung dokumentiert | erfüllt | unkritisch | `docs/user/betrieb-restore.md`, `docs/user/ziele-und-quellen.md` (`MATCH_VALUE_UNDETERMINED`), `docs/referenzanwendung/registry-text-upgrade.md` |
| Closure-Notiz, Register, Ausgänge der Risiken, Paarungen | ausstehend | — | §6 und §7 stehen auf „bei Closure“ |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | HIGH | Die DoD sagt den Restore-/PG-Nachweis zu Herkunft der Vergleichsform und unbekanntem Altbestand zu (allein mit Kennung, `SET` ohne `matchComparisonId`, fehlende Angabe des Handelnden). Kein Durchstich- und kein Integrationsfall wendet ein `SET` einer Ausnehmung auf PostgreSQL an. Auch den Weg eines Vermerks bis zur Ablage und den Rückstand nach Neustart prüft dort kein Fall. | DoD Nr. 3, Plan §3 „Nachweisweg“, SPEC-364 Nr. 5 und 7 | `referenzanwendung/src/durchstich/` | ja — `make e2e-embedded` mit dem Fall unten | Zugesagter PG-Nachweis fehlt |
| V-2 | MEDIUM | Kein Fall trägt den Tag [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit); die Matrix führt die Position weiter unter „Ohne Nachweis“. Die DoD-Zeile sagt zudem den ganzen Wortlaut zu, von dem dieser Slice nur das erneute Anwenden von Löschungen und Vermerken baut. | DoD „Positionen“, SPEC-545 Anm. 12 | `docs/developer/spec-abdeckung.md` · „Ohne Nachweis“ | ja — `make spec-abdeckung` | DoD-Zusage weiter als der Umfang |
| V-3 | MEDIUM | Die Matrix stammt aus `b0f37e2cf`, der letzte Merge von `main` ist `ca06922a5`. Die drei Kriterien von [LH-FA-64](../../spec/lastenheft.md#lh-fa-64--fehlerhafte-vermerke-der-ablage) fehlen in ihr. | DoD „Tags“ | `docs/developer/spec-abdeckung.md` | ja — `make spec-abdeckung` | Erzeugnis vor dem letzten Merge |
| V-4 | MEDIUM | Drei Zusagen zum Transport haben keinen Fall: Rückstand über null am Initialisierungseinstieg, Logeintrag ab 300 s ohne Inhalte, zwei Instanzen mit demselben Eintrag. `pendingCount() * 0` und eine nie erfüllte Meldebedingung lassen alle vorhandenen Fälle grün. Der Code ist an allen drei Stellen richtig. | DoD Nr. 3, SPEC-411 Nr. 2 | `Basiskomposition.kt` · `pendingArchiveEntries`; `ArchiveTransport.kt` · `reportBacklog` | ja — `make test` mit den Fällen unten | Tragende Stelle ohne Fall |
| V-5 | LOW | Plan §3 verlangt einen Startfall für einen Löschprotokolleintrag ohne `objectId`. `IdentityArchiveStartupTest` erreicht den Ausgang nur über die Vorprüfung ohne Wiederanwendung. Der Code verhält sich richtig. | Plan §3 „Mandanteneintrag vor Freigabe“, SPEC-301 Nr. 7 | `ArchivedObjectDeletion.kt` · `ArchiveRestore` | ja — `make test` mit dem Fall unten | Tragende Stelle ohne Fall |
| V-6 | LOW | Endet beim Wiederanwenden ein vorgemerkter Zugriff, erhöht der Code die `assignmentRevision` der Identität. Ohne diesen Aufruf bleiben die gefahrenen Unit-Fälle grün, und kein PG-Fall liest den Zähler. | SPEC-424 Nr. 3 | `AccessMutationParticipant.kt` · `advanceGrantRevisions` | ja — `make e2e-embedded` mit der Ergänzung unten | Tragende Stelle ohne Fall |

Die Klasse „Tragende Stelle ohne Fall“ trugen schon F-3, N-1 und NC-1 der Code-Reviews. Die Abdeckung ist deshalb als
Klasse zu schließen: Neben V-4 bis V-6 fehlen aus dem Nachweisweg in Plan §3 auf PostgreSQL noch ein `SET` zu
`SOURCE_HOLDBACK` und ein `CLEAR`, das einen bestehenden Vermerk aus `SOURCE_BLOCK` beendet, je mit zweitem Start.

### Fertige Fälle

Der Patch `/tmp/2026-12-22-slice-315-verifikation-faelle.patch` passt auf `ca06922a5` und ändert nur Testquellen.
Er ist flüchtig; die Tabelle nennt deshalb Aufbau und Erwartung.

| Zu | Fall | Aufbau und Erwartung | Stand |
|---|---|---|---|
| V-1 | `ReplayStartupPostgresTest`, neu | Fünf `SET` in getrennter Ablage: mit Kennung der Vergleichsform, ohne sie, allein mit `accountMac`, Frist mit Nanosekunden, Frist abgelaufen. Erster Start: `pendingArchiveEntries` 1, danach Rückstand 0 und genau ein `CLEAR` in der Ablage; vier `ACTIVE`, eine `ENDED`; `match_comparison_id` allein beim ersten; `exempted_by` leer; Urheber `unknown`; zweiter Mandant leer. Zweiter Start: Rückstand 0, Datensätze unverändert | kompiliert, nicht gefahren |
| V-4 | `BasiskompositionTest`, neu | Drei ausstehende Löschungen, eine davon in einem Mandanten `DELETED`: `pendingArchiveEntries` 3 | grün; rot unter v3 |
| V-4 | `ArchiveTransportTest`, neu | Dauerhaft scheiternde Ablage, Alter 300 s: kein Logeintrag; 301 s: einer, `WARN`, ohne Kennung und Mandant | grün; rot unter v4 |
| V-4 | `ArchiveTransportTest`, neu | Zwei Instanzen senden denselben Eintrag gleichzeitig: ein Eintrag in der Ablage, Rückstand 0 | grün |
| V-5 | `BasiskompositionTest`, neu | Eintrag ohne `objectId`: `PORT_NOT_CONFIGURED` mit `ArchiveRestore`, Bestand unverändert | grün |
| V-6 | `PrincipalIdentityDurchstichTest`, Ergänzung | `iam_assignment_revision` beider Identitäten vor und nach der archivierten Löschung des Zielobjekts: gestiegen | kompiliert, nicht gefahren |

Zu V-2 genügt am Fall „Ein archivierter Löscheintrag wirkt vor der Freigabe genau einmal“ ein `@spec` mit
[LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) und dem Freitext „a) erneut
angewendete Löschung nach dem Stand der Sicherung“. Der Planner grenzt dazu die DoD-Zeile
auf diesen Teil ein. Für Restore-Angabe und Audit-Ereignis des Restore, Einschränkungen (slice-534), Messung von RPO
und RTO nach b) sowie Ausfall und Rückkehr nach d) nennt er je einen Träger.

## Eigene Stichprobe

Wegwerfkopie von `ca06922a5` mit den Unit-Fällen des Patches. Gefahren sind die Tests von `referenzanwendung`,
`open-iam-identity`, `open-iam-access` und `blf-engine`; ohne Mutation 779 Fälle grün.

| Mutation | Ergebnis |
|---|---|
| v1: Löscheintrag vor dem `append` ausbuchen | rot, auch in vorhandenen Fällen |
| v2: Prüfung der Modulbindung beim Start auslassen | rot, vorhandener Fall |
| v3: `pendingArchiveEntries` immer null | rot allein im neuen Fall, V-4 |
| v4: Rückstand nie melden | rot allein im neuen Fall, V-4 |
| v5: erste Person nach der Löschung behalten | rot, vorhandener Fall |
| v6: `assignmentRevision` bei vorgemerktem Zugriff nicht erhöhen | **grün**, V-6 |

## Als gleichwertig benannte Mutationen

| Mutation | Begründung trägt | Grund am Code |
|---|---|---|
| `z-ledger-mandant` | ja | Entfällt die Prüfung in `closeOnce`, weist der Datensatzspeicher den fremden Mandanten selbst mit `ScopeViolation` ab |
| `z-satz-jeder-aufruf` | ja, für den gelieferten Connector | `KeycloakTarget` ruft je Anlage einmal `beforeWrite` und danach `recordDelivered`. Ein Connector mit zwei Aufrufen vor der Lieferung bräuchte einen eigenen Fall |
| `z-aus-markid-nutzlast` | ja | `applyArchived` prüft dieselbe Form der `markId` schon vor dem Lesen der Nutzlast; `read(entry, …)` hat keinen weiteren Aufrufer |
| M-8, `ClosedMark` vor der Prüfung schreiben | ja | Prüfung und Schreiben liegen in einer Transaktion; die Ausnahme rollt beides zurück |

## Regeln allein im Code

L-26 ist kein Fall davon: SPEC-365 Nr. 3 legt fest, wann der Satz der Anlage entfällt. Weitere fachlich wirksame Regeln
ohne Stelle in der Spezifikation habe ich im geprüften Teil nicht gefunden.

## Abgrenzung gegen Plan §1

SPEC-362 Nr. 6 f), SPEC-363 Nr. 9 (slice-510) und die Zuordnungen als Stellen (slice-577) stehen im Plan. Nicht in §1
stehen die Textform von `principalKey` und die Folgen der Lastenhefte 0.115.0 und 0.116.0. Keine DoD-Zeile sagt sie zu,
also kein Befund; §1 sollte sie mit ihrem Träger nennen. Eine offene Zusage durch den geschlossenen Umfang entsteht
allein in V-2.

## Läufe

- Die Protokolle zu `make test`, `make contract-test`, `make process-proof-check`, `make integration-test`, der
  Integration des Archivs, `make spec-abdeckung` und `make gates` enden mit Exit 0. Den Commit nennen sie nicht selbst;
  die Zuordnung stammt aus der Übergabe.
- Von `b0f37e2cf` bis `ca06922a5` ändern sich `spec/lastenheft.md`, zwei Berichte zum Lastenheft und zwei Dateien unter
  `stempel/`; die Aussage des Implementers stimmt. Ab `dc34ec4d3` kommt die Matrix hinzu.
- Beide E2E-Targets habe ich nicht gefahren.
- Dieser Bericht entstand nach dem Gate-Lauf; der Gate-Nachweis gilt für den Baum ohne ihn.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf-engine`: `ArchiveDeletionReplay.kt`, `ArchivedObjectDeletion.kt`, `DeletionArchiveDelivery.kt` | gegen SPEC-125 g) und SPEC-411 Nr. 2 geprüft, ohne Abweichung |
| `open-iam-provisioning`: Ausnehmungen, `OrderProcessor.kt`, `Accounts.kt`, `OrderWriter.kt`, Teilnehmer | gegen SPEC-364, SPEC-365 und [ADR-0157](../plan/adr/0157-zielgebundene-vergleichsform-fuer-ausnehmungen.md) geprüft, ohne Abweichung |
| `open-iam-identity`: Quellenvermerke, `RecordDurableMarkLedger.kt`, `IdentityArchiveCleanup.kt`, `MarkArchiveDelivery.kt` | gegen SPEC-362 und SPEC-125 g) geprüft, ohne Abweichung |
| `open-iam-access`: `AccessMutationParticipant.kt` | außer V-6 ohne Befund |
| `referenzanwendung`: Start, Transport, Bindung | außer V-4 und V-5 ohne Befund |
| `tools/repo/process-proof/soll.tsv` | unabhängiges Review liegt vor |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Zugesagter PG-Nachweis fehlt · DoD-Zusage weiter als der Umfang · Erzeugnis vor dem
letzten Merge · Tragende Stelle ohne Fall (wiederkehrend).

## Verdikt

**Merge-blockierend:** ja. Einen Fehler im Verhalten habe ich nicht gefunden. V-1 bis V-4 lassen aber DoD-Zeilen offen,
V-1 eine sicherheitskritische. V-5 und V-6 blockieren nicht allein, gehören aber in dieselbe Korrektur.

**Vor der Closure, in dieser Reihenfolge:**

1. Planner: DoD-Zeile zu V-2 eingrenzen, Träger des Rests nennen; §1 ergänzen.
2. Implementer: Fälle zu V-1 und V-4 bis V-6 übernehmen, die beiden fehlenden PG-Fälle der Quellenvermerke ergänzen,
   Tag zu V-2 setzen.
3. `make spec-abdeckung` nach dem letzten Merge von `main`, Matrix und Stempel committen, danach `make gates`.
4. `make e2e-embedded` und `make keycloak-e2e-embedded` seriell auf dem Stand, der nach `main` geht. Erst dieser Lauf
   belegt die PG-Anteile von Nr. 1 bis Nr. 3.
5. Closure-Notiz, Register, Ausgänge der drei Risiken aus §6, Häkchen, Paarungen.

**Übergabe:** V-2 an den Planner, die übrigen an den Implementer. Bleibt der Hauptcode unverändert, reicht als Nachschau
der Blick auf die neuen Fälle, die Matrix und das Ergebnis der E2E-Läufe.
