# Slice slice-739: Läufe der Pseudonymisierung ausführen und Suchformen entfernen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (c),
Boundary „Löschen und Vernichten“) ·
[LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-240` Nr. 1 bis 4 · `SPEC-241` Nr. 2 · `SPEC-004` ·
`SPEC-213` · `SPEC-242` (`PSEUDO-E2E-008`, `-012`) · `SPEC-248` (Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md))
· `SPEC-443` · `SPEC-484` ·
`SPEC-486` · `SPEC-256` Nr. 9 · `ARC-061` — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-739)

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein Worker führt die Läufe aus, die
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) anlegt, und entfernt mit
`PURGE_KEY_FORMS` die Suchformen eines vernichteten Schlüssels. Der Betreiber liest den Fortschritt und nimmt einen Lauf
aus der Quarantäne wieder auf.

**Herkunft:** Teil B aus dem [Planreview](../../../reviews/2026-12-24-slice-280-plan-review.md) zu slice-280 (F-2).

**Grenze dieses Teils, für Plan und Doku:** `REKEY_VAULT` führt erst
[slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md)
aus. Bis dahin zeigt `list` diese Läufe in
`PENDING`; der Worker übernimmt sie nicht, zählt keinen Versuch und stellt sie nicht in die Quarantäne.
`docs/user/pseudonymisierung.md` sagt danach: Einen `MAC`-Schlüssel darf vernichten, wessen Mandant kein rückführbares
Attribut hat; jeder andere wartet auf C. Einen Tresorschlüssel vernichtet bis C niemand. B darf ohne C auf `main`; der
Migrationsauftrag aus [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
c) gilt hier nicht als belegt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein `REKEY_VAULT`, kein Ereignis `MIGRATION`, keine Zellen M1 und M2 —
  [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md).
  Auch M2 (b) gehört dorthin: `PURGE_KEY_FORMS`
  ruft den Provider nicht auf.
- Nicht die Szenarien des Laufports mit der Fixture des Kerns (`PSEUDO-E2E-009.*`) —
  [slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md)
  führt sie in seiner DoD; hier
  liegen eigene Fälle zu `list`, `read` und `resume`.
- Nicht die Wirkung auf Regeln nach der Vernichtung —
  [slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).
- Keine REST-Abbildung der Läufe — `SPEC-252` gehört zum REST-Adapter.
- Keine gemeinsame Behandlung von `java.lang.Error` im Worker —
  [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).
  Der Lauf mit Lease entsteht hier; B17 und
  B18 trägt, wer als Zweiter auf `main` geht.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Laufpfad:** Der Worker führt `PURGE_KEY_FORMS` in Gruppen mit Lease und Fencing bis `COMPLETED` oder
      `QUARANTINED` aus, auditiert Anfang und Ende und lässt `REKEY_VAULT` liegen; ohne die Formtabelle der Werte
      endet kein Lauf `COMPLETED` (B1 bis B9, B16a, B16b, B17 bis B19).
- [x] **Sicht:** `list`, `read` und `resume` sind in der Basiskomposition gebunden (B10 bis B12).
- [x] **Restore und Komposition:** Nach einem Restore legt der erste Abgleich den Lauf erneut an (`PSEUDO-E2E-012`, Teil
      „vernichteter `MAC`-Schlüssel“); `PSEUDO-E2E-008` und `BGW-SC-01` bis
      `BGW-SC-09` laufen gegen den Kern (B13a bis B15).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot, auf committetem
      Stand in einer Wegwerfkopie; die Satztabelle in §3 stimmt mit dem gebauten Stand überein.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [x] `SPEC-248` und [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
      Boundary „Löschen und Vernichten“ tragen je mindestens einen bestandenen Fall mit `@spec`-Tag, der den Wortlaut
      prüft; die [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt `SPEC-248` nicht mehr unter „Ohne
      Nachweis“.
- [x] `docs/user/pseudonymisierung.md` nennt den Fortschritt je Laufart, die Grenze aus §1 und den Lauf, der nach einem
      Restore mit 0 entfernten Formen endet, und die Übernahme der
      Formtabellen als Abhilfe, wenn ein Lauf ohne `pfv_` in `QUARANTINED` steht.
- [x] `make port-signaturen-check` ist grün; der Stand ändert sich allein um die Felder aus `SPEC-484`
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [x] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      jedes E2E-Target nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-security/src/main/` · `…/security/pseudonym/` | neu | Laufpfad, `PURGE_KEY_FORMS`, Umsetzung von `PseudonymizationRunPort` |
| `PseudonymKeyWork.kt`, `PurgeGroups.kt` (`blf-security`) | update | Unterbrechung vor der Übernahme beachten, beim Backoff auf `PENDING` setzen |
| `Reidentification.kt`, `AuditIdentityChanges.kt` (`blf-api`) | update | `destroyedKeyId`, `total` nullbar, nach `SPEC-484` und `SPEC-123`; in `AuditIdentityChanges.kt` gilt die Prüfung `total >= 0` nur, wenn `total` vorhanden ist |
| `AuditIdentitySupplement.kt`, `AuditStoredDraft.kt` (`blf-model`) | update | Lesen des Ereignisses ohne `total` |
| `tools/repo/ports/driving.tsv` und Signaturstand | update | `make port-signaturen-schreiben` |
| `PseudonymizationRunScenarios.kt`, `BackgroundWorkScenarios.kt`, `MemoryPseudonymizationRuns.kt` (`blf-testing`) | update | neue Felder; Fixture des Abgleichs für `BGW-SC-04` |
| `blf/core/blf-security/src/test/`, `blf/testing/blf-testing/src/test/` | neu | Unit-Zellen und Bindung der Szenarien an den Kern, B7, B7a und B19 in `PurgeGroupsTest.kt`, B9 und B15 in `PseudonymizationWorkContractTest.kt`, B11 und B12 in `PseudonymizationRunPortTest.kt` |
| `komposition/Basiskomposition.kt` (`referenzanwendung`) | update | Port und Laufpfad binden. `requirePseudonymizationStart` prüft Providerpflicht, Abstand und Gruppengröße vor der ersten Verbindung. |
| `referenzanwendung/src/durchstich/` | neu | E2E-Zellen, darunter B14 in `PseudonymPurgeDurchstichTest.kt` |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/` | update | B16a neben den Fällen der Übernahme aus slice-632 |
| `tools/repo/process-proof/soll.tsv` | update | abgeleiteter Stand nach geänderter Komposition |
| `docs/user/pseudonymisierung.md` | update | Fortschritt, Grenze aus §1, Übernahme der Formtabellen als Abhilfe |
| `harness/README.md`, `harness/sensors/` für Unit, Integration, Embedded und Verträge | update | neue Fälle der Targets (`AGENTS.md` §4) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Matrix nach Klassen.** Die Zellen sind im
[Planreview](../../../reviews/2026-12-24-slice-739-740-plan-review.md) gelesen, B13a bis B13d im
[Spec-Review](../../../reviews/2026-12-24-pseudonymisierungslaeufe-spec-review-2.md).
B16a und B16b kamen danach vom Architect aus slice-632 hinzu; der
[Bericht](../../../reviews/2026-12-24-slice-739-nachtrag-plan-review.md) liegt vor. Unit läuft in `make test`,
Integration in der PostgreSQL-Einheit, E2E in `make e2e-embedded`. B19 und B7a prüfen F-1 und F-2 aus dem
[Merge-Review](../../../reviews/2026-12-29-slice-739-merge-review.md).
Jeder Prüffall trägt je `@spec`-Zeile eine Kennung. B9 ordnet den Teilfall der Mandantensperre über `BGW-SC-04`
zu. B7 wechselt die Fehlerart vor dem letzten Versuch in beiden Richtungen.

B14 prüft die Freigabe je Version zusätzlich mit dem bestehenden Fall „die Zahl der Verweise folgt den Versionen
und das Löschen gibt sie frei“ in `ProtectedValuesDurchstichTest`. In `pin` tragen vier Versionen das geteilte Token,
die fünfte ein eigenes Token und die sechste keines. Beim Löschen sinkt `refCount` des geteilten Tokens von 5 auf 1.
Der Eintrag des eigenen Tokens entfällt. Eine Freigabe je Token und Objekt lässt vier Verweise auf das geteilte Token.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| B1 | Gruppengröße 2; 3 geltende Formen, 2 je Wert; zweiter Schlüssel daneben | `processed` 2, 4, 5, dann `COMPLETED`; `total` fehlt; Formen des anderen Schlüssels bleiben | Unit | Ende nach der geltenden Ablage; Zählung in Objekten |
| B2 | Abbruch in Gruppe 2 vor dem Commit; `QUARANTINED`, dann `resume` | `processed` am Ende 5 | E2E | Zähler außerhalb der Transaktion |
| B3 | zwei vernichtete Schlüssel | zwei Läufe je Attribut, jeder entfernt allein die Formen seines `destroyedKeyId` | Unit | Lauf nimmt die Formen beider |
| B4 | Formen am geltenden Stand und je Wert, auch früherer Werte, zweiter Schlüssel daneben, PostgreSQL; der Provider fällt nach der Anlage des Laufs aus | nach dem Lauf keine Zeile des vernichteten Schlüssels in beiden Ablagen, die anderen und der Objektzustand unverändert; der Lauf endet trotzdem `COMPLETED` | E2E | der Lauf endet, sobald die Formen des geltenden Stands leer sind; der Lauf liest `keys` |
| B5 | abgelaufene Lease: ein zweites Replikat übernimmt, der alte Halter schreibt danach fest | der alte Halter ändert nichts; `processed` zählt jede Form einmal, ein Ereignis am Ende | E2E | Commit ohne Vergleich der `leaseVersion` |
| B6 | Bestand 0, 499, 500, 501 Formen mit der Vorgabe der Konfiguration | 500 je Transaktion; der Lauf endet erst mit der Gruppe, die 0 nennt | Unit | Grenze verschoben; Ende bei einer nicht vollen Gruppe |
| B7 | jeder Versuch scheitert, je Lauf: `TransactionFailed` der Objektablage; Ablauf der Lease; zuletzt das andere von beiden | nach `MAX_RECALC_ATTEMPTS` `QUARANTINED` mit `reasonCode` des letzten Versuchs: `PERSISTENCE_UNAVAILABLE` bzw. `RECALCULATION_ATTEMPTS_EXHAUSTED`; keine Meldung im Ereignis | Unit | Code des ersten Versuchs; Meldung der Ausnahme im Ereignis |
| B7a | `TransactionFailed` oder `PERSISTENCE_UNAVAILABLE` beim ersten Löschversuch | `read` und `list` zeigen `PENDING`, eine gezählte Übernahme, keine Lease, erneute Übernahme erst bei Fälligkeit, `startedAt` bleibt der Anlagezeitpunkt | Unit | während des Backoffs bleibt `RUNNING` |
| B8 | Läufe `REKEY_VAULT` in `PENDING` neben `PURGE_KEY_FORMS` und allein | bleiben in `PENDING`, `attempts` 0, kein Ereignis; allein `WorkResult(0, false)` | Unit | Worker übernimmt jede Laufart; `more` dauernd wahr |
| B9 | Lauf im Mandanten `SUSPENDED`, `DELETION_PENDING`, nach der Entsperrung; Audit am Anfang und Ende | ruht, danach läuft er zu Ende; je ein Ereignis `PSEUDONYMIZATION_RUN` am Anfang und Ende mit Anzahl, ohne Form und Wert | Unit | gesperrter Mandant läuft; Ereignis je Gruppe |
| B10 | `list`: keine, eine, mehrere Seiten; `limit` an der Grenze; Kennung mit gesetztem höchstem Bit; `cursor` fremd oder verändert; fremder Mandant; ohne Recht | aufsteigend als vorzeichenlose Folge, ohne Lücke und Doppel; sonst der Code nach `SPEC-484` Nr. 6 | Unit | vorzeichenbehafteter Vergleich; Mandant nicht geprüft |
| B11 | `read` je Laufart und Zustand; unbekannte und fremde `runId`; ohne Recht | `destroyedKeyId` allein bei `PURGE_KEY_FORMS`, `sealKeyId` allein bei `REKEY_VAULT`; `OBJECT_NOT_FOUND`; `ACCESS_DENIED` vor der Suche; ein Lauf `REKEY_VAULT` vor der ersten Gruppe nennt in `PENDING` kein `total`, auch nach `resume`; `startedAt` ist der Zeitpunkt der Anlage, auch nach Übernahme und `resume` | Unit | Felder vertauscht; fremder Lauf sichtbar; fehlendes `total` als 0; Übernahme oder `resume` setzt `startedAt` |
| B12 | `resume`: Form der `commandId`, Recht, Lauf, Zustand, je Paar aufeinanderfolgender Prüfungen; Wiederholung mit gleicher und abweichender Eingabe | Reihenfolge nach `SPEC-484` Nr. 4 und Nr. 8; `PENDING`, gespeicherte Versuche von 8 auf 0, Ereignis `RESUMED`, Abweisung `REJECTED`; Wiederholung ohne zweite Wirkung bzw. `COMMAND_ID_CONFLICT` | Unit | Zustand vor Recht; Versuche nicht zurückgesetzt; Wiederholung wirkt zweimal |
| B13a | `PSEUDO-E2E-012`, Teil `MAC`-Schlüssel: Sicherung, danach Schlüssel vernichtet, Restore mit Formen am geltenden Stand und je Wert | der erste Abgleich erfasst die Vernichtung und legt je `DETERMINISTIC`-Attribut einen Lauf mit `processed` 0 an; nach `COMPLETED` keine Form des Schlüssels in beiden Ablagen | E2E | Abgleich überspringt die Erfassung nach einem Restore; der Lauf entfernt allein die Formen des geltenden Stands |
| B13b | wie B13a, ohne Formen des Schlüssels; dazu ein Schlüssel, den der wiederhergestellte Stand nicht führt | der Lauf entsteht und endet `COMPLETED` mit `processed` 0 | Unit | Anlage hängt an vorhandenen Formen; der Lauf entsteht allein bei der Fortschreibung eines Datensatzes, nicht bei seinem ersten |
| B13c | Vernichtung vor der Sicherung erfasst; Lauf offen, in `QUARANTINED`, abgeschlossen | setzt fort; bleibt bis `resume`; kein neuer Lauf | Unit | Anlage je vernichtetem Schlüssel bei jedem Start |
| B13d | zweite Initialisierung mit derselben `restoreId` | kein zweiter Lauf, kein zweites Ereignis | Unit | Anlage an die Restore-Angabe gebunden |
| B14 | `PSEUDO-E2E-008`: ein Token von O1 und O2, O1 löschen, O2 löschen, `MAC`-Schlüssel vernichten, Prüfung der Kette | nach `SPEC-242`: `refCount` 1, dann entfernt; Scanner ohne Fund; bei zwei weiteren Objekten mit gleichem Kandidatenwert liefert die Suche zuerst beide Treffer, nach Vernichtung vor der Bereinigung nur den Treffer und die Form des verbliebenen Schlüssels; Kette ohne Befund | E2E | `release` je Objekt statt je Version; `equalityForms` bildet weiter für den Schlüssel |
| B15 | `BGW-SC-01` bis `BGW-SC-09` mit dem Kern, `BGW-SC-04` mit vorbereitetem Abgleich | Im lokalen Bericht `core` bestehen alle Fälle mit `partial == null`. Der gesonderte Bericht von `make contract-test` führt diese Szenarien für das Testdouble `memory` mit `(Teil)` | Unit (`make test`) | gesperrter Mandant läuft; `ALL_TENANTS` vermischt Mandanten |
| B16a | Fehlende `pfv_` am Speicher: ein Attribut mit Formen des vernichteten Schlüssels in `pfm_` und in früheren Versionen, `pfv_` nicht angelegt; danach die Übernahme aus slice-632 | volle Gruppen aus `pfm_` dürfen gelingen; die erste Gruppe, die `pfm_` nicht mehr füllt, scheitert ohne Wirkung, auch bei leerer `pfm_`: nie 0; nach der Übernahme führt `pfv_` die Formen des Schlüssels aus früheren Versionen; die Gruppen bis 0 entfernen jede Zeile mit seiner `key_id` aus `pfm_` und `pfv_`; Zeilen eines zweiten Schlüssels bleiben, auch wenn ihre `value_form` unter dem vernichteten steht | Integration | `removeForms` fragt vor dem Zugriff den Katalog ab und zählt eine fehlende `pfv_` als leer |
| B16b | derselbe Stand in eigener Datenbank mit dem Lauf `PURGE_KEY_FORMS`; keine Instanz in `RUNNING`, jedes `ObjectChanged.v2` verarbeitet; danach bei ruhendem Worker die Übernahme aus slice-632 über `Referenzschema.installValueForms` mit dem DDL des gepinnten Generators, dann `resume` | der Lauf endet nicht `COMPLETED`, nach den Versuchen ist er `QUARANTINED` mit `reasonCode` `PERSISTENCE_UNAVAILABLE`; nach Übernahme und `resume` `COMPLETED`, und keine Zeile mit der `key_id` des vernichteten Schlüssels liegt in `pfm_` und `pfv_` | E2E | `removeForms` fragt vor dem Zugriff den Katalog ab und zählt eine fehlende `pfv_` als leer |
| B17 | ein anderer `Error` aus einem Lauf mit Lease | die Arbeit läuft weiter; der Lauf kommt nach Ablauf der Lease wieder und endet nach `MAX_RECALC_ATTEMPTS` `QUARANTINED` | Unit | Arbeit hält an; Ablauf zählt nicht |
| B18 | ein Aufruf mit `ALL_TENANTS`: a) zwei fällige Läufe in zwei Mandanten, ein anderer `Error` fällt beim ersten; b) wie a), dazu ein zweiter fälliger Lauf im Mandanten des ersten; c) wie a) mit `OutOfMemoryError`; d) ein Aufruf mit `TENANT`, zwei fällige Läufe `PURGE_KEY_FORMS` dieses Mandanten, kein Fehler | a) der zweite läuft im selben Aufruf und verliert keinen Versuch, danach endet der Aufruf mit dem `Error`; b) der weitere Lauf bleibt `PENDING` und fällig, `attempts` unverändert, der nächste Aufruf übernimmt ihn; c) der Aufruf endet sofort, der zweite bleibt `PENDING` mit unverändertem `attempts`; d) eine Gruppe eines Laufs, der andere behält `PENDING` und `attempts`, `more` ist wahr, der nächste Aufruf bearbeitet weiter | Unit | Abbruch nach dem ersten; der Aufruf übernimmt im Mandanten beide Läufe; `OutOfMemoryError` läuft weiter; d) der Aufruf übernimmt beide Läufe; `more` ist falsch |
| B19 | `keys` unterbricht bei fälliger Gruppe den Faden, je mit `TENANT` und `ALL_TENANTS` | Unterbrechungszeichen bleibt gesetzt, kein Versuch, keine Löschung, Gruppe beim nächsten Aufruf bearbeitbar | Unit | nach unterbrochenem Abgleich folgt die Übernahme |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-240` Nr. 1: `release` je Version, letzte Referenz entfernt den Eintrag, Formen entfernt, Scanner | B14 in `PseudonymPurgeDurchstichTest` und für die Freigabe je Version in `ProtectedValuesDurchstichTest` |
| Nr. 2: erneute Löschung nach dem Restore | Ausnahme: gebaut; Träger ist der Löschweg nach dem Restore |
| Nr. 2: erster Abgleich erfasst die Vernichtung erneut und legt die Läufe an, ohne nach Formen zu fragen | B13a, B13b |
| Nr. 2: kein eigener Schritt im Restore | B13d; Probe: der Diff ändert den Restore nicht |
| Nr. 2: bis zum Ende des Laufs gilt Nr. 3 | B14; die Nutzung hängt an `keys`, nicht am Lauf |
| Nr. 2: Schlüssel fehlt in `keys`: nichts erfasst, kein Lauf | [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md), Zelle A4 |
| Nr. 2: Vernichtung vor der Sicherung erfasst | B13c |
| `PSEUDO-E2E-012`: vernichteter `MAC`-Schlüssel | B13a |
| `PSEUDO-E2E-012`: vernichteter `VAULT`-Schlüssel; übriger Ablauf | Ausnahme: Träger [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md), Zelle C19; [slice-707](../open/slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) |
| Nr. 3: Nutzung endet, Formen entfallen, der Lauf entfernt sie | B4, B14; Regeln [slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| Nr. 3: Reihenfolge bei `TOKENIZED` und Tresorschlüssel | Ausnahme: Grenze aus §1; Träger [slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) |
| Nr. 4: Kette unverändert prüfbar | B14 |
| `SPEC-241` Nr. 2 a): Gruppen, eine Transaktion je Gruppe, Wiederholung, Lease, Fencing, Quarantäne | B1, B2, B5 bis B7a; mehrere fällige Läufe eines Mandanten B18 b) und d) |
| Nr. 2 b), letzter Satz: beide Ablagen, Objektzustand und andere Formen unberührt | B4 |
| Nr. 2 c): idempotent, Fortschritt abfragbar, Ereignis am Anfang und Ende, `reasonCode` | B2, B7, B9, B11 |
| Nr. 2 d): Gruppe in Formen, `processed`, kein `total`, Ende bei 0, Übernahme, kein Provider | B1 bis B3, B6, B13a, B13b; Provider: B4 mit ausgefallenem Provider |
| `SPEC-256` Nr. 9 e), f): zweite Ablage je Attribut, Bestand erst mit der Übernahme | B16a, B16b; die Übernahme selbst: [slice-632](../done/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md) |
| Nr. 2 d), Grenze: Transaktion aus der Zeit vor der Vernichtung | Ausnahme: ausgewiesene Grenze, keine Zusage |
| `SPEC-236` Nr. 4 a) und `PSEUDO-E2E-015`: angelegte Läufe gesperrter und vorgemerkter Mandanten ruhen | B9 |
| `SPEC-248`: 500 | B6 |
| `SPEC-484` Nr. 3 bis 6, 8: Sicht, Wiederaufnahme, Mandant, Fehler, `commandId` | B10 bis B12 |
| `SPEC-484` Nr. 7: Worker in `blf-security` über `BackgroundWorkPort` | B15 |
| `SPEC-486` Nr. 1 bis 3: Gruppe, `processed`, `more`, alle Mandanten, Fehler | B8, B9, B15, B18, B19 |
| `SPEC-486` Nr. 1 b): `Error` beendet allein die Arbeit in seinem Mandanten, Unterbrechung vor der Gruppe | B18, B19 |
| `SPEC-486` Nr. 4 und 4 a) | B15 |
| `SPEC-486` Nr. 5 | B17, B18 am Lauf mit Lease; die gemeinsame Behandlung im Worker: Ausnahme, [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md) |
| `PSEUDO-E2E-008` | B14 |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md), Fitness Function: `make pseudonymization-e2e-*`, Berichtsprüfung, `make security-negative-test`, `make conformance-check` | Ausnahme: Diese Targets gibt es noch nicht; die Fälle liegen in den Stufen oben. Den formalen Nachweis schneidet [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) zu |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md): Kern IAM-frei (`ARCH-NEG-09`); [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): kein Datenbanktreiber im Kern | `make architecture-check` und `make architecture-fixtures` in `make gates` |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md): `ARCH-NEG-11`, Zugriff auf Provider und Tresor allein aus `ARC-061`; Abgleich der Verfahren | Review; der Slice führt kein neues Verfahren ein |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): Driving-Port-Szenarien je Umsetzung | B15; die des Laufports [slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md) |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): `PERS-CT` | `make contract-test`; der Port der Persistenz ändert sich nicht |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): E2E-031 bis -034 | Ausnahme: anderer Gegenstand |
| DoD Laufpfad / Sicht / Restore und Komposition | B1 bis B9, B16a, B16b, B17 bis B19 / B10 bis B12 / B13a bis B15 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2026-12-24 nach Angabe des Koordinators freigegeben, nach bestandener Prüfung.
Das [Planreview](../../../reviews/2026-12-24-slice-739-740-plan-review.md) blockiert den Start nicht. Die Antwort des
Architects zum Restore liegt vor und ändert den Schnitt nicht. Entschieden ist auch: kein Release zwischen
slice-280 und slice-740.

**Start** (`next` → `in-progress`):
[slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) und
[slice-632](../done/slice-632-bestand-in-die-formtabelle-der-werte-uebernehmen.md) liegen in `done/`. B16a und
B16b brauchen die Übernahme aus slice-632; ihr
[Review](../../../reviews/2026-12-24-slice-739-nachtrag-plan-review.md) liegt vor und blockiert den Start nicht.

Erfüllt sind: `SPEC-241` Nr. 2 d) legt auf `main` fest, was eine Gruppe entfernt und was `processed` zählt; der Nutzer
hat am 2026-12-24 entschieden, dass der Lauf allein die Zahl der entfernten Formen und die Kennung des vernichteten
Schlüssels zeigt. `SPEC-240` Nr. 2 legt fest, dass der erste Abgleich nach einem Restore die Vernichtung erneut erfasst
und den Lauf anlegt, auch wenn es keine Formen gibt.

slice-304 und slice-615 sind keine Startbedingung: Keine Zelle braucht Auswahl oder Regel.

**Rückführungen**

- `in-progress` → `next` (zu groß): Die Sicht (B10 bis B12) geht in einen eigenen Slice; der Laufpfad braucht sie nicht.
- `in-progress` → `open` (blockiert): Die Lauftabelle aus slice-280 trägt Lease, Versuche oder Fälligkeit nicht so, wie
  der Laufpfad sie braucht, und ein zweites Migrationspaar genügt nicht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst.

- Eine übernommene Lease verdoppelt Fortschritt oder Ereignis. **Entfallen.** In B5 kann der alte Halter nach der
  Übernahme keine Gruppe mehr festschreiben. Der Lauf zählt jede Form einmal und hat ein Abschlussereignis.
  Ohne den Vergleich der Lease schreibt auch der alte Halter.
- Die Laufzeit von `removeForms` an einem großen Bestand ist **weiter offen**. Jede Gruppe sucht zuerst in der
  Formtabelle des geltenden Stands. Sie hat keinen Index auf `key_id` (`SPEC-256` Nr. 9).
  Die [Beobachtung](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-739.md)
  geht an die Wellen-Closure.
- Der Betreiber verwechselt den Abschluss der Bereinigung mit dem Abschluss des Schlüsselwechsels.
  **Entfallen.** Schritt 5 der [Anleitung](../../../user/pseudonymisierung.md#einen-schlüssel-wechseln-oder-vernichten)
  trennt die Laufarten. In einem Mandanten mit rückführbarem Attribut bleibt der abgelöste MAC-Schlüssel
  erhalten, solange die zugehörigen Tresorläufe noch ausstehen. In diesem Stand bleiben alle Tresorschlüssel erhalten.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Ergebnis.** Die Suche in B14 liefert nach der Vernichtung des ersten MAC-Schlüssels noch einen von zwei
Treffern, obwohl die alte Suchform noch gespeichert ist. Nach dem Restore einer älteren Kopie erfasst der erste
erfolgreiche Abgleich die Vernichtung erneut. B13a belegt die Bereinigung beider Ablagen. Bei leerem Bestand
endet der neue Lauf mit `processed = 0` (B13b).

**Was funktioniert hat.** `PurgeGroups.kt` verbindet in `purge` die Löschung, den Fortschritt und bei leerer Gruppe
das Abschlussereignis in einer Transaktion. `PseudonymizationJobs.kt` vergleicht in `update` die Version,
den Status und die Ablaufzeit der Lease. Das schützt die Übernahme (B5). Nach dem Abbruch in B2 sieht der Betreiber
zwei entfernte Formen, nach der Wiederaufnahme insgesamt fünf.
Eine fehlende Wertformtabelle führt zur Quarantäne (B16b).

**Was anders lief.** Beim erneuten `resume` nach Rechteentzug fehlte das Audit der Abweisung. Beim
Erstaufruf blieb die ursprüngliche Transaktion während des Audits offen.
In `DefaultPseudonymizationRuns.kt` prüft `resumeOnce` auch bei der Wiederholung das Recht.
`recordRejection` schreibt die Abweisung nach dem Zurückrollen in einer eigenen Transaktion.
Beim Zusammenführen mit slice-777 kamen B19 zur Unterbrechung vor der Übernahme und B7a zum sichtbaren Zustand
`PENDING` während der Wartezeit hinzu.

**Review und Verifikation.** Die [Nachschau](../../../reviews/2026-12-29-slice-739-nachschau.md) schließt
F-1 bis F-3 des [Reviews](../../../reviews/2026-12-29-slice-739.md), die
[Merge-Nachschau](../../../reviews/2026-12-29-slice-739-merge-nachschau.md) die drei Befunde des
[Merge-Reviews](../../../reviews/2026-12-29-slice-739-merge-review.md).
Nach der [Erstverifikation](../../../reviews/2026-12-29-slice-739-verifikation.md) ergab die
[Nachverifikation](../../../reviews/2026-12-29-slice-739-nachverifikation.md) Lücken bei den Kennungen,
der Kandidatensuche und den Zustandswechseln. Die
[Nachschau](../../../reviews/2026-12-29-slice-739-nachschau-verifikationsbefunde.md) und die
[zweite Nachverifikation](../../../reviews/2026-12-29-slice-739-nachverifikation-2.md) bestätigen die Korrekturen.
§3 ordnet die Freigabe je Version dem bestehenden Durchstich mit sechs Versionen zu.

**Validierung.** Die [Nutzprobe](../../../reviews/2026-12-29-slice-739-validierung.md) bestätigt Bereinigung,
Quarantäne und Wiederaufnahme. Der Abgleich der Anleitung mit `SPEC-241` Nr. 2 a) klärt die Wartebedingung.
Hat der Mandant kein rückführbares Attribut, entsteht beim MAC-Wechsel kein Tresorlauf.
`PURGE_KEY_FORMS` entsteht erst mit der Erfassung der Vernichtung. Sein Abschluss belegt die leere Gruppe
zum Prüfzeitpunkt. Bereits offene Schreibvorgänge können noch ungenutzte Formen hinterlassen.

**Lerneintrag für den Steering Loop.** Nennt eine Zusage die Einheit einer Zählung, muss der Prüffall die
Zählung je Einheit von der je Objekt unterscheiden. In B14 blieb der Fall mit einer Version je Objekt unter
der Mutation grün. In `ProtectedValuesDurchstichTest` tragen vier Versionen desselben Objekts das geteilte
Token. Gibt die Löschung das Token einmal je Objekt frei, bleiben vier Verweise anstelle eines übrig.
Für die Suche ist der Prüfzeitpunkt ebenso wichtig. Erst der Aufruf vor der Bereinigung deckt auf,
dass ohne den Filter auf `destroyedAt` beide Objekte auffindbar bleiben.

**Beobachtungs-Register.** Die Wellen-Closure von [wave-004-kern](../wave-004-kern.md) liest die Belege
zum [Aufwand je Wert](../observations/BEO-ALL/aufwand-der-formen-je-wert-ungemessen/evidence/slice-739.md)
aus slice-615, slice-630 und slice-739. Sie prüft auch T3 aus
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) und die drei Paarungen.
Der Lese-Schritt bleibt bei der Welle. Weitere Belege betreffen

- [E2E-Dauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-739.md),
- [Portvertrag](../observations/BEO-ALL/umsetzung-laesst-zusage-des-port-vertrags-aus/evidence/slice-739.md),
- [fehlende Gegenproben](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-739.md),
- [Sensorbeschreibung](../observations/BEO-ALL/target-zeile-hinter-dem-inhalt/evidence/slice-739.md),
- [Falltabelle](../observations/BEO-ALL/falltabelle-beschreibt-anderen-ablauf/evidence/slice-739.md) und
- [Anleitung](../observations/BEO-ALL/behauptung-ohne-bedingung-der-tragenden-stelle/evidence/slice-739.md).

**Folge-Slices.** Die Abgrenzung aus §1 bleibt bestehen.
[slice-740](../done/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) trägt die Tresorumstellung,
[slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md)
die Szenarien des Laufports am Kern,
[slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md)
die Gleichheit in Regeln nach Vernichtung und
[slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md)
die gemeinsame Fehlerbehandlung der Worker.

**Laufbelege.** Der Zusatzlauf von `make e2e-embedded` vor dem Abschlussreview auf `b8c61385a` endete nach
1352,28 s mit Exit 0. Nach dem Abgleich mit `main` meldete `make spec-abdeckung` 4563 Fälle mit Kennung
und 0 Befunde. Die [Matrix](../../../developer/spec-abdeckung.md) liegt mit `a92247b59` vor.
`make gates` einschließlich `make port-signaturen-check` endete mit Exit 0. `make stempel-check` bestätigte die
Integrations- und Generatorstempel. Die zweite Nachverifikation belegt diese Läufe.

### E2E-Läufe der Closure

[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) und
[ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) gelten für die Abschlussläufe.

| Target | Commit | Exit | Fälle | Laufzeit |
|---|---|---|---|---|
| `make e2e-embedded` | `900b40f3a` | 0 | 398 | 1520 s |
| `make keycloak-e2e-embedded` | `900b40f3a` | 0 | 15 | 210 s |

Die beiden Läufe folgten aufeinander und dauerten zusammen 1730 Sekunden. Der Rechner hatte 20 logische CPUs
und 31 GiB RAM. Nach Abzug von zwei Kernen und 2 GiB Reserve blieben 18 Kerne und 29 GiB RAM.
Je Scope galten 300 % CPU, 3 GiB RAM, 0 Swap und 3600 s Zeitlimit. PostgreSQL erhielt 200 % und 1 GiB,
jeder Archivdienst 100 % und 512 MiB. Embedded reservierte vier Archivdienste, der zweite Lauf zwei
Archivdienste und Keycloak mit 200 % und 1536 MiB. Arbeitsbäume, Gradle-Verzeichnisse, Berichte,
Compose-Projekte, Ports, Netze und Volumes waren von den anderen Läufen getrennt.

Mit Embedded überschnitten sich zeitweise `make test` und `make e2e-embedded` in den Mutationsproben von
slice-736 sowie `make test contract-test integration-test spec-abdeckung gates` in slice-446 und slice-745.
Während beider Läufe liefen zeitweise `make test` in der Reviewkopie von slice-446,
`make test contract-test integration-test-blf-persistence-postgresql` in der Mutationskopie von slice-745
und `make gates` im Arbeitsbaum zur Entscheidung 0240. Dort lief während Embedded auch `make docs-check-host`.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-security`, `blf-api`, `blf-model`, `blf-testing` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md). `BEO-ALL/eingabepruefung-vor-berechtigung` trifft `list`, `read` und
`resume`: B10 bis B12 belegen die Reihenfolge der Prüfungen.

Alle berührten Sub-Areas GF.
