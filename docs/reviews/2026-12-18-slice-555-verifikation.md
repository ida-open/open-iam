# Verifikation für Slice 555 vom 2026-12-18

**Gegenstand:** `3621f767f` auf Zweig `slice-555`, Diff `5693688ca..3621f767f` (Code nach Teil A); Teil A
`d086fc533` bis `5693688ca`. Das Code-Review `2026-12-18-slice-555-code.md` entstand parallel und ist weder gelesen
noch geprüft.
**Rolle:** Verifier · **Modell:** Claude (claude-opus-5-5) · **Datum:** 2026-12-18.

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

## Prüfgrundlage

- slice-555 §1 bis §8 am Stand `3621f767f`: Ziel, „Ausdrücklich NICHT“, DoD, Teil A Fragen 1 bis 4, Datei-Tabelle,
  Zustands- und Satztabelle, Fälle je Zelle, Mutationsproben, §4 Trigger, §6 Risiken.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) (Boundary und Negative);
  `SPEC-124`, `SPEC-401` Nr. 4 f), `SPEC-454` Nr. 11, `SPEC-446` Nr. 3 f) und g), `SPEC-542` Anm. 10 Nr. 6 und 7.
- [ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Nr. 1 bis 4 und Fitness
  Function, [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) (fort außer Nr. 6),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) und b),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md); `AGENTS.md` §3.7, §3.8, §4, §6;
  `v7.0.0` · `regelwerk/modul-11-verification.md`.
- Belege des Implementers in §3 und unter `.harness/state/` des Arbeitsbaums `open-iam-555`.

## Laufbelege

Selbst gefahren in einer Wegwerfkopie (`git worktree --detach`) von `3621f767f`, jeder schwere Lauf unter
`systemd-run` mit `MemoryMax=6G`, vor jedem 11 GB verfügbar und kein anderer schwerer `make`-Lauf sichtbar:

- **`make stempel-check`** Exit 0, „Selbstprobe und Stempel gueltig“, 47 von 49 stempelbaren Einheiten übernommen,
  darunter `test-blf-process-jdk21/25` und `test-referenzanwendung-jdk21/25`; Stichprobe `test-blf-engine-jdk21` und
  `test-blf-rules-jdk21`. Keine Zeile nennt eine Integrations- oder Generator-Einheit ohne gültigen Stempel
  ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- **`make spec-abdeckung`** Exit 0, „0 Befunde“; die erzeugte Matrix gleicht der eingecheckten (`git status` leer).
- **`make gates`** Exit 0 auf `3621f767f`; `tools/harness/working-tree-hash.sh` ergibt danach
  `ae06efd6…2a9e`, gleich `gates-passed.diffsha` des Implementers (`gates-passed.head` `578282dc1`, der Stand vor dem
  Stempel-Commit). `make umzugsbilanz` darin: Basis `bb026fb5a`, Fälle 3097 → 3104, bilanzpflichtig 0, Befunde 0; die
  sieben neuen sind einer in `ProcessStandwahlTest`, zwei in `ProcessWegwechselTest` und vier in
  `NeutralesUpgradeIntegrationTest`.
- **`make contract-test`** Exit 0 (Vorbedingung des Integrationslaufs), 560 Fälle PASS.
- **Eigene Mutationen**, je einzeln, danach zurückgesetzt:
  - M1 (`insertFollowUp` bildet den Schlüssel aus `parent.triggerEventId` statt der Ereigniskennung der gesperrten
    Version): `:blf-process:test` mit `ProcessStandwahlTest`, `ProcessWegwechselTest`, `ProcessInstancesTest` rot,
    44 Fälle, 3 rot: „Folgeinstanz bleibt eindeutig“, „hinzugekommene Identitaet …“, „erneut erreichter Schritt …“.
  - M2 (Zeile `if (existing.records.isNotEmpty()) return null` gestrichen, Bestehen nur noch über die Abweisung der
    Einfügung): derselbe Lauf rot, 44 Fälle, 3 rot: „Folgeinstanz bleibt eindeutig“, „zweiter Befehlsschritt …“,
    „Befehl nach dem Wegwechsel …“. Das belegt den Abbruchzustand des Ersatz-Speichers (Zelle 14).
  - M3 am Nachschritt-SQL (Ordnung vorzeichenbehaftet: `ORDER BY` zuerst nach den ersten vier Bytes als `int`):
    `make integration-test-blf-persistence-postgresql` rot, 151 Fälle, 1 rot: „Nachschritt vergibt einen
    Folgeschluessel an die kleinste Kennung …“ an der ersten Prüfung nach dem Upgrade. Die Zeilen `80…01`/`00…02` und
    `ff…`/`80…`/`7f…` trennen vorzeichenlos von vorzeichenbehaftet, wie das KDoc sagt.
  - Die unmutierte Kopie ist durch die übernommenen Stempel und `make gates` grün belegt. Kopie und Laufverzeichnisse
    sind entfernt; der Integrationslauf hinterließ keinen Container.

## Zustandstabelle gegen Code und Fälle

Orakel aus dem durchgerechneten `ProcessCommandStep.insertFollowUp`, `StartKey.followUp`, dem Ersatz-Speicher
`StandwahlFixture` und `postgresql-process-follow-up-key.sql`:

| Zelle | Rechnung | Fall | Rot | Ergebnis |
|---|---|---|---|---|
| 1 | `event` = `objectEvent` der gesperrten Version 2; Schlüssel `["followUp",id,lockedEvent]`; `find` leer → Einfügung mit `nameUUIDFromBytes("t1|key")`, Audit mit Kennung | „hinzugekommene Identitaet …“ prüft Text, Kennung, Auslöser, Version, Urheber, Audit | M1 | stimmt |
| 2 | `first_cmd` legt an; `second_cmd` bei derselben Version 2 findet den Schlüssel, `null` → Audit ohne Kennung, Zeile unberührt | „zweiter Befehlsschritt …“ (`anlage` vorher = nachher, `followUpOf` = `first_cmd`); Wegwechsel-Fall `t_cmd`→`r_cmd` | M2 | stimmt; D an der Closure |
| 3 | Rückwechsel legt die Folgeinstanz zu V2 an; V3, V4 öffnen den N-Zweig; an `t_cmd` gesperrt V4 → neuer Schlüssel, `find` leer → zweite Instanz | „erneut erreichter Schritt …“ (V4, Version 4, `followUpOf` `t_cmd`, Text, Audit) | M1 | stimmt |
| 4 | Zeile mit alter Kennung `nameUUID(t1\|[followUp,id,assign])` und neuem Schlüssel; `find` trifft sie → keine Anlage | „Folgeinstanz bleibt eindeutig“ (`rows.keys` = {id, oldId}) | M1, M2 | stimmt |
| 5 | Rollback: `execute` stellt `committed` her, der nächste Lauf legt einmal an; Replay läuft ohne Standwahl | „zurueckgerollter Wegwechsel …“, „Replay ohne Standwahl“, „Replay nach Rueckwechsel …“ | — | stimmt; INFO F-3 |
| 6, 7 | Index `(tenant_id, start_key)` eindeutig; zweiter Schritt gleicher Schlüssel → `RecordViolation` mit Indexname; anderes Ereignis gelingt | „Folgeanlage aus einem zweiten Schritt …“ | laut §3 | stimmt |
| 8, 10, 13 | Kandidat jede Zeile mit `follow_up_of`, jeder Status, `IS DISTINCT FROM` Folgeschlüssel; gewöhnliche Zeile ohne `follow_up_of` kein Kandidat | „Nachschritt bindet Folgezeilen jedes Status …“ (Text gegen `CanonicalJson`, danach Abweisung) | laut §3 | stimmt |
| 9, 11 | `DISTINCT ON (tenant_id, follow_up_key)` mit `ORDER BY … instance_id` (`uuid`, bytweise); zweiter Lauf: Gewinner trägt den Schlüssel → `NOT EXISTS` sperrt die übrigen | „… kleinste Kennung, ein zweiter Lauf …“ | M3 | stimmt |
| 12 | `NOT EXISTS` findet den belegten Schlüssel → kein Kandidat | „Nachschritt vergibt einen belegten …“ | laut §3 | stimmt |
| 14 | Ersatz-Speicher wirft bei belegtem `start_key` und rollt danach allein zurück, auch abgefangen | Zellen 2 und 4 | M2 | stimmt |

## Spezifikation Satz für Satz

- `SPEC-401` Nr. 4 f): Eindeutigkeit je Mandant, Elterninstanz, Ereigniskennung der gesperrten Version — Schlüssel
  aus `parent.instanceId` und `folge.locked.provenance.objectEvent.eventId`, Mandant über `find(tx, parent.tenantId,
  …)` und den Index. Weiterer Schritt bei derselben Version legt keine an, trägt keine den Schlüssel, legt er an —
  `find` am Schlüssel, nicht an `follow_up_of`; der Schlüssel enthält die Elterninstanz, also gleichwertig. Neuere
  Version legt zu deren Ereignis an (Zelle 3). `followUpOf` erste Anlage, unverändert (Zelle 2, 3). Rollback (Zelle
  5). `followUpInstanceId` allein im anlegenden Commit (Zelle 1, 2, 3).
- `SPEC-124`: Anlage eindeutig je Mandant, Elterninstanz, `triggerEventId`; Anlageschlüssel, nicht Kennung (Zelle 4).
  Weitere Folgeinstanzen allein mit fremdem `start_key` (Zellen 9, 12). `followUpOf` erste Anlage.
- `SPEC-454` Nr. 11: Textform aus `CanonicalJson` (`ProcessInstancesTest` mit Großschreibung der Eingabe); `find` am
  eindeutigen Index ohne Sperre (`RecordQuery` ohne `lock`, `limit` 1; `equals` nennt die Spalte nach `tenant_id`
  nach `SPEC-446` Nr. 3 f)); Abweisung keine Prüfung (M2). Nachschritt: jeder Status, Folgeschlüssel aus
  `lower(follow_up_of ->> 'instanceId')` und `trigger_event_id`, `LOCK TABLE … ACCESS EXCLUSIVE` (scheitert außerhalb
  einer Transaktion), kleinste `instance_id` vorzeichenlos (M3), belegter Schlüssel nicht vergeben, übrige behalten
  Schlüssel, Kennung, Status, kein `DELETE`, zweiter Lauf ohne Änderung. Lauf bei angehaltener Anwendung und
  Reihenfolge zum gewöhnlichen Nachschritt: Betriebsanweisung in der Anleitung zum Registry-Upgrade, wie die
  Satztabelle als Ausnahme führt. Folge eines Kerns vor dem Nachschritt: Anleitung und `docs/user/regelpakete.md`
  nennen sie, Zelle 12 hält den Nachzustand.
- [ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md): Nr. 1 Schlüssel (Zelle 1 bis
  3), Nr. 2 Herkunft und Audit (Zelle 1, 2), Nr. 3 Bestand mit Regel aus der Spezifikation (Zellen 8 bis 13), Nr. 4
  Bestehen am Schlüssel (Zelle 4, 14). Fitness Function: Befehlsschritt in `make test` (Zellen 1 bis 5); Referenzpaket
  im Kern-Fall `revoke` in `make test` und im geänderten `ProzessStandwahlPostgresTest` an der Closure; PostgreSQL in
  `make integration-test-blf-persistence-postgresql` (Zellen 6 bis 13, Stempel gültig).
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Boundary (erneute Zustellung ohne
  doppelten Effekt): Rollback hinterlässt keine Folgeinstanz, der Lauf danach legt genau eine an; ein aufgezeichneter
  Befehl spielt ohne Standwahl ab. Die Negative-Kriterien (Validierung, Freigabe, Nachricht, Inhalt, Broker) berührt
  der Diff nicht.

## DoD Punkt für Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Teil A vor dem Code | erfüllt | `d086fc533`, `5bef7d108`, `5693688ca` vor `4c1f35759`; `spec/architecture.md` nennt weder Schlüssel noch Folgeinstanz |
| Kern und Fälle in `make test` | erfüllt bis auf D | Zellen 1 bis 5 und 14; M1, M2 rot; Stempel `test-blf-process-*` gültig; der Fall in `make e2e-embedded` läuft an der Closure |
| PostgreSQL in der Integrationseinheit | erfüllt | Zellen 6 bis 13; M3 rot; Stempel `integration-blf-persistence-postgresql-jdk21` gültig |
| Zustands- und Satztabelle | erfüllt | §3 vor `4c1f35759` (`74430bd3a`), Zellen 12 bis 14 aus Teil A |
| Mutationen | teilweise | 15 Zeilen in §3 auf `4c1f35759`; M1/M3 hier mit anderer Form, M2 entspricht Zelle 14; die Ergebnisse stehen in §3, die DoD verlangt sie in §7 (Closure) |
| Tags, `make spec-abdeckung`, Matrix | erfüllt am Zweig | `@spec` an jedem neuen und geänderten Fall; Exit 0, Matrix gleich; Merge von `main` steht aus (F-2) |
| E2E an der Closure | offen, Auslöser ja | `referenzanwendung/src/durchstich/…/ProzessStandwahlPostgresTest.kt` liegt unter `referenzanwendung/` (`SPEC-542` Anm. 10 Nr. 7) |
| `make stempel-check` | erfüllt am Zweig | Exit 0, keine Einheit ohne gültigen Stempel |
| `make gates` grün | erfüllt | eigener Lauf Exit 0; Hash gleich dem Nachweis |
| Review | Code-Review liegt parallel vor, nicht gelesen | — |
| Doku-Update | erfüllt, mit F-1 | Anleitung zum Registry-Upgrade, `harness/sensors/integration-test.md`, `docs/user/regelpakete.md` |
| Closure-Notiz, Register, Risiken, Paarungen | offen | Closure |

Abgleich mit „Ausdrücklich NICHT“ und den Grenzen von slice-544: Keine DoD-Zeile sagt Alternative D, ein
Zusammenführen doppelter Bestandszeilen, die Kette V1→V2 oder Eigenänderungen zu; der Nachschritt löscht und beendet
nichts. Plan gegen Diff: Jede Datei des Diffs steht in der Datei-Tabelle; `spec/specification.md` liegt vor dem Diff
in Teil A. Der Kopf nennt die berührten Stellen. Start-Bedingungen §4:
[ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) `Accepted` auf `main`, slice-544
in `done/`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | LOW | Die Einheit fährt vier neue Fälle (Folgeanlage aus zweitem Schritt, Nachschritt der Folgeschlüssel); die Zeile des Targets in `harness/README.md` §Sensors ist unverändert und nennt kein Upgrade. | `AGENTS.md` §4 (Zeile und Sensor-Beschreibung im selben Commit) | `harness/README.md` · „Schemaableitung/DML, BOOLEAN `false`, SQL-NULL …“ | ja — `git diff 5693688ca..3621f767f -- harness/README.md` leer | Sensors-Zeile nach neuen Fällen nicht nachgezogen |
| F-2 | INFO | `main` ist seit der Basis `bb026fb5a` um 39 Commits weiter und ändert `ProcessKernelFixture.kt` (auch hier geändert), `spec/specification.md` und Stempel; Matrix, Stempel, `make stempel-check`, `make gates` und die E2E-Läufe gehören auf den Stand nach dem Merge. | DoD §2 Tags und E2E; `AGENTS.md` §6 | `git log bb026fb5a..main` | ja — `git merge-base HEAD main` | Closure-Stand weicht von der Basis ab |
| F-3 | INFO | Zelle 5 „Replay legt keine an“: kein Fall prüft nach einem Replay die Zahl der Folgeinstanzen; getragen ist es dadurch, dass der Replay-Pfad keine Standwahl erreicht. Zustand vor dem Slice, §3 nennt die Zelle „unverändert“. | [ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Fitness Function | `ProcessStandwahlTest` · „Replay ohne Standwahl“ | ja — Lesen | Orakel prüft die zugesagte Größe nicht direkt |
| F-4 | INFO | Den Mandantenbezug des Nachschritts (`tenant_id` in `DISTINCT ON` und `NOT EXISTS`) hält kein Fall, alle Fälle haben einen Mandanten. Wirkungsgleich, solange Elterninstanzen ihre Kennung aus dem Mandanten ableiten (`ProcessKernel.kt` Z. 209, `ProcessCommandStep.kt` Z. 329). | `SPEC-454` Nr. 11 („eines Mandanten“) | `postgresql-process-follow-up-key.sql` · `holder.tenant_id = candidate.tenant_id` | ja — Mutation ohne Bedingung bliebe grün | Satzteil ohne eigene Zelle |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `ProcessCommandStep.insertFollowUp`, `StartKey`, `ProcessKernel.START_INDEX` gegen `SPEC-401` Nr. 4 f), `SPEC-454` Nr. 11, `SPEC-446` Nr. 3 f) | geprüft, ohne Befund |
| `postgresql-process-follow-up-key.sql` gegen `SPEC-454` Nr. 11 und [ADR-0122](../plan/adr/0122-folgeinstanz-je-elterninstanz-und-ausloeseereignis.md) Nr. 3 | geprüft, ohne Befund außer F-4 |
| Ersatz-Speicher `StandwahlFixture`, `ProcessKernelFixture` (Grenze im KDoc, Abbruchzustand allein für den Index) | geprüft, ohne Befund |
| `ProzessStandwahlPostgresTest`: zwei Abweisungs-Audits, vier Status, eine Folgeinstanz, Audit von `route` mit, von `revoke` ohne Kennung — rechnerisch stimmig, Lauf an der Closure | geprüft, ohne Befund |
| Tags `@spec` an den sieben neuen und den geänderten Fällen | geprüft, ohne Befund |
| Doku: Anleitung, Sensor-Beschreibung, Nutzerdoku gegen Spezifikation | geprüft, ohne Befund außer F-1 |
| Kommentare (`AGENTS.md` §3.7): KDoc und SQL-Kopf beschreiben die Stelle im Indikativ | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 1 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Sensors-Zeile nach neuen Fällen nicht nachgezogen · Closure-Stand weicht von der
Basis ab · Orakel prüft die zugesagte Größe nicht direkt · Satzteil ohne eigene Zelle

## Verdikt

**Merge-blockierend:** nein. Code und Fälle folgen der Spezifikation; keine Abweichung des Codes von `SPEC-124`,
`SPEC-401` Nr. 4 f) oder `SPEC-454` Nr. 11 gefunden. Die Liefer-Punkte 2 und 3 sind belegt bis auf den Lauf von
`make e2e-embedded`, der an die Closure gehört; drei eigene Mutationen sind rot, `make gates` und `make stempel-check`
sind auf `3621f767f` grün. F-1 ist im Slice behebbar und gehört vor die Closure; F-2 erledigt die Closure mit dem
Merge von `main`.

**E2E an der Closure:** ja — Auslöser nach `SPEC-542` Anm. 10 Nr. 7 ist `ProzessStandwahlPostgresTest.kt` unter
`referenzanwendung/`. Jedes E2E-Target nach Nr. 1 (`make help` nennt sie, darunter `make e2e-embedded` und
`make keycloak-e2e-embedded`) läuft einmal, nacheinander, auf dem Stand nach dem letzten Merge von `main`; Exit und
Commit in §7.

**Übergabe:** an den Planner zur Closure; die Finding-Klassen gehen in §7 und von dort ins Beobachtungs-Register.
