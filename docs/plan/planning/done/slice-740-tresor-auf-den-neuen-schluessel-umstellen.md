# Slice slice-740: Tresor auf den neuen Schlüssel umstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (c),
Boundary „Wechsel des Schlüssels“, „gleichzeitige Anlage“ und „Vernichtung nach dem Wechsel“, Negative „neuer Schlüssel
fehlt einer Instanz“) · [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md) ·
[ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) ·
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

**Berührte Spec-Stellen:** `SPEC-236` Nr. 5, 7 und 8 j) · `SPEC-239` Nr. 7 ·
`SPEC-237` Nr. 5 · `SPEC-240` Nr. 3 · `SPEC-486` Nr. 1 b) ·
`SPEC-241` Nr. 2 b), c), e), f) und Nr. 3 · `SPEC-242` (`PSEUDO-E2E-012`, `-014`, `-020`) · `SPEC-123` · `SPEC-484` ·
`SPEC-542` Anm. 10 Nr. 1 und 7 ·
`SPEC-004` · `SPEC-057` (`SEC-25`, `SEC-116`) · `ARC-061` — gelesen, nicht geändert.

**Verantwortlich:** Codex (slice-740)

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Der Lauf `REKEY_VAULT` stellt Siegelung und Suchschlüssel der Tresoreinträge auf die neuen Schlüssel um, ohne
den Objektzustand zu ändern. Das Audit nennt je Lauf die Zahl der Objekte, und der Betreiber erkennt den Fortschritt,
die Objekte mit endgültig unlesbaren Einträgen und wann er den alten Schlüssel vernichten darf.

**Herkunft:** Teil C aus dem [Planreview](../../../reviews/2026-12-24-slice-280-plan-review.md) zu slice-280 (F-2).

**Zusage:** Mit diesem Teil ist der Migrationsauftrag aus
[LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) gebaut. Der Slice
entfernt die Grenze, die [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) und
[slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
in der Anwenderdokumentation
gesetzt haben. Die Gleichheitsauswahl aus [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md)
gehört bei der Umstellung zu C8, C10 und M1. Die vollständige Folge von Rückführungen am Port liegt bei slice-795.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Nicht die Regel `eq` aus `PSEUDO-E2E-014` —
  [slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).
- Nicht die vollständige Folge von Rückführungen über `ReidentificationPort` in `PSEUDO-E2E-009` —
  [slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md) folgt auf
  [slice-168](../done/slice-168-szenarien-der-rueckfuehrung-mit-dem-kern-und-im-e2e.md) und auf diesen Slice.
  C11, C19 und C21 prüfen nach Umstellung und Vernichtung am Port aus slice-279. C18 prüft die Rückführung
  des ursprünglichen Objekts nach der Reparatur im Unit-Test desselben Ports.
  Die Rückführung aus slice-279 prüft in `GrantVault.recoverOne` den Schlüssel auf Widerruf und
  Kompromittierung. Der Lauf öffnet über denselben Provider mit eigener Schlüsselprüfung nach `SPEC-241` Nr. 2 b).
- Nicht der Lauf über 501 Objekte (`PSEUDO-E2E-009`) —
  [slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md).
  Der Typ seiner Fixture führt
  genau 501 Objekte, sonst stimmt `total` nicht; hier liegen mehrere Gruppen mit kleiner Gruppengröße (C12 bis C15).
- Keine REST-Abbildung von `total` und `unreadable` — `SPEC-252` gehört zum REST-Adapter.
- Nicht `PSEUDO-E2E-017` und `-021` —
  [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md)
  schneidet sie zu.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Umstellung:** `REKEY_VAULT` siegelt jeden Eintrag neu und ergänzt seine Suchschlüssel, ohne einen gültigen zu
      verlieren und ohne den Objektzustand zu ändern; einen Eintrag unter einem vernichteten Schlüssel lässt er liegen
      und zählt ihn (C1 bis C5, C16 bis C18).
- [x] **Versuche, Fortschritt und Audit:** Gezählte und nicht gezählte Versuche sind getrennt; Laufereignis und Ereignis
      `MIGRATION` nennen Ausgang und Zahl ohne Werte; die Sicht nennt `processed`, `total` und `unreadable`
      (C6, C6a, C7, C12 bis C15, C20, M1, M2).
- [x] **Betrieb:** `PSEUDO-E2E-014` mit Auswahl, ohne Regel und `PSEUDO-E2E-020` laufen in der Basiskomposition; `make
      e2e-embedded` belegt `SEC-25`, `SEC-116` und aus `PSEUDO-E2E-012` den Teil „vernichteter `VAULT`-Schlüssel“ (C8
      bis C11, C19, C21).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot, auf committetem
      Stand in einer Wegwerfkopie; die Satztabelle in §3 stimmt mit dem gebauten Stand überein.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [x] Die Kriterien aus **Bezug** tragen je mindestens einen bestandenen Fall mit `@spec`-Tag, der Kennung, Kriterium
      und Teil nennt; den Teil Anlage von „neuer Schlüssel fehlt einer Instanz“ belegt
      [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) (L7).
- [x] `docs/user/pseudonymisierung.md` führt die Grenze aus slice-280 und slice-739 nicht mehr. Sie nennt `total` als
      Richtwert und die Folge von `unreadable` größer 0: Solche Werte findet allein der frühere `MAC`-Schlüssel, bis
      jemand den Wert neu setzt; wird auch er vernichtet, entsteht für denselben Klartext ein neues Token, und die
      Eindeutigkeit gilt gegenüber dem alten nicht mehr.
- [x] `make port-signaturen-check` ist grün; der Stand ändert sich allein um `unreadable` nach `SPEC-484` und `SPEC-123`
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
| `blf/core/blf-security/src/main/` · `…/security/pseudonym/` | update | Laufart `REKEY_VAULT` im Laufpfad aus slice-739 |
| `RekeyVault.kt`, `PseudonymEqualityForms.kt` | update | Unterbrechung der Gruppe geht unverändert an die Mandantensteuerung |
| `…/security/pseudonym/`, `GrantVault` | lesen | Freigaben aus slice-279, abweichende Prüfung im Lauf |
| `blf/core/blf-security/src/main/resources/META-INF/open-iam/schema/blf-security.yaml` | update | `opened_count` nullbar an der Lauftabelle für das Ereignis je Lauf des Auftrags |
| `blf/adapters/driven/blf-persistence-postgresql/src/integration/`, `DdlFixtureQuellen.kt`, `NeutralesUpgradeIntegrationTest.kt`, `ddl/`, `docs/referenzanwendung/registry-text-upgrade.md` | update | Nachrüstung der Spalte am Bestand, Migrationspaar und erzeugte Stände |
| `PseudonymVault` (`getForUpdate`, `reseal`), gemeinsame Bildung der Siegelung | lesen | gebaut mit [slice-638](../done/slice-638-tresoreintrag-fuer-eine-aenderung-gesperrt-lesen.md) und slice-317 |
| `PseudonymizationRunView` (`Reidentification.kt`) | lesen | Die Sicht führt `unreadable` bereits |
| `PseudonymizationJobs.kt` | update | Fälligkeit beider Laufarten und Zähler für das Migrationsereignis |
| `AuditPseudonymizationRun` (`AuditIdentityChanges.kt`, `blf-api`) | update | Feld `unreadable`, darf fehlen; kein Driven Port ändert sich |
| `AuditIdentitySupplement.kt` (`blf-model`) | update | `unreadable` schreiben und lesen; frühere Ereignisse ohne das Feld bleiben lesbar |
| Signaturstand des API-Moduls | update | `make port-signaturen-schreiben` |
| `PseudonymizationRunScenarios.kt`, `MemoryPseudonymizationRuns.kt` (`blf-testing`), `AuditSupplementVectors.kt` (`blf-persistence-postgresql`, Integration) | update | Sicht behält den Zähler beim Fortsetzen, Ereignis mit und ohne das neue Feld |
| `blf/testing/blf-testing/src/test/` | neu und update | `RekeyWorld`, `RekeyEntriesTest`, `RekeyProgressTest`, `RekeyAttemptTest`, Fälligkeit im `PurgeGroupsTest` und Gegenprobe im `PseudonymViolationTest` |
| `blf/testing/blf-testing/src/testFixtures/`, `PseudonymDefect.kt` | update | Verlust von `unreadable` als Gegenprobe |
| `referenzanwendung/src/durchstich/` | neu und update | `PseudonymRekeyDurchstichTest`, `ProtectedValuesFixture`, Halt nach Abgleich und eigene Fälligkeit im `PseudonymSchluesselabgleichDurchstichTest` und `PseudonymPurgeDurchstichTest` |
| `komposition/Basiskomposition.kt` (`referenzanwendung`) | update | Tresor und Provider am Laufpfad binden |
| `tools/repo/process-proof/soll.tsv` | update | abgeleiteter Stand, falls sich die Komposition ändert |
| `docs/user/pseudonymisierung.md` | update | Grenze entfernen; `total`, `unreadable` und ihre Folge |
| `harness/README.md`, `harness/sensors/` (Test, Vertrag, Integration und Durchstich) | update | neue Fälle der Targets (`AGENTS.md` §4) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Abgleich mit dem Bestand.** `PseudonymizationJobs.ready` prüft die Fälligkeit beider Laufarten.
`PseudonymizationGroups.claim` zählt den Versuch bei der Übernahme. `release` stellt bei abweichendem aktivem
Schlüssel dieselbe Zeile per Versionsvergleich zurück. `processed` enthält auch Objekte ohne Wert, und
ein Objekt kann zugleich lesbare und unlesbare Einträge haben. Die Gruppe schreibt daher zusätzlich
`opened_count` für die seit dem Start oder der letzten Wiederaufnahme geöffneten Objekte mit dem Cursor fest.
Nur dieser Zähler beginnt bei Wiederaufnahme erneut bei null. C3 und C7 prüfen die Grenze über Instanzwechsel
und Wiederaufnahme hinweg. Die Nachrüstung prüft die Integration an einer vorhandenen Laufzeile, die ihren
Fortschritt behält und noch keinen Zähler hat.

**Benannt statt gebaut.** Die Grenze des Workers aus slice-739 entfällt mit allen drei Lieferpunkten.
Die ausgeschlossenen Teile aus §1 (Regel, vollständige Folge über 501 Objekte und REST) gehören keinem
Lieferpunkt an. Den Wechsel stabiler Schlüssel belegt C8, den rückführbaren C3, C7 und C9 bis C11, die
gleichzeitige Anlage unter verschiedenen aktiven MAC-Schlüsseln C8 und C9. C1 betrifft die Bindung eines
Eintrags zwischen Anlage und Gruppe. C11 belegt die Rückführung des Bestands nach geordneter Vernichtung und
die Abweisung bei veralteter Siegelkennung. Die Anlagen und Löschungen während und nach dem Lauf sowie das
Nebeneinander verschiedener aktiver Siegelschlüssel bei gleichzeitiger Anlage gehören zu `PSEUDO-E2E-017`
in [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md).
C19 prüft die Unumkehrbarkeit unter einem bereits verlorenen Schlüssel nach Restore.
Das entspricht [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) a).
C10 und M1 prüfen den fehlenden Schlüssel. Die Vertraulichkeit im Lauf belegen C7, C10 und C21.

**Matrix nach Klassen.** Die Zellen sind im
[Planreview](../../../reviews/2026-12-24-slice-739-740-plan-review.md) gelesen, C12 bis C20 im
[Spec-Review](../../../reviews/2026-12-24-pseudonymisierungslaeufe-spec-review-2.md). Die Nachschau im Planreview
hat die späteren Ergänzungen gelesen. Unit läuft in `make test`, Integration in der
PostgreSQL-Einheit nach `make test` (Eingangsstand für die Integration), E2E in `make e2e-embedded`.

M1 und M2 stammen aus dem ungeteilten slice-280. M1 trägt die Vorbedingung aus F-5. Die Auswahl nach K läuft
über `findByAttribute` aus slice-797. Jede der drei Teilproben hat eine eigene Gegenprobe.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| C1 | gebundene Lesung in beiden Reihenfolgen: (a) eine andere Transaktion hält den Eintrag mit geänderter Referenz, dann bindet ihn die Gruppe; (b) die Gruppe hält ihn, dann will ihn die andere ändern | der jeweils Zweite wartet und arbeitet auf dem festgeschriebenen Stand; am Ende neue Siegelung, vollständige Suchschlüssel und die Zahl der Referenzen beider Wirkungen | E2E | `get` statt `getForUpdate` |
| C2 | Erhalt der Suchschlüssel: je ein lesbarer, ein mit `destroyedAt` genannter, ein in dieser Instanz unbekannter | lesbare ergänzt; allein der vernichtete entfernt; der unbekannte bleibt | Unit | Suchschlüssel durch die eigenen ersetzt |
| C3 | Objekt mit mehreren Versionen und Token; Token von zwei Objekten; mehrere Gruppen; Abbruch und Übernahme nach Gruppe 1 | jeder Eintrag einmal umgestellt, Fortsetzung am `cursor`, alter Halter ohne Wirkung; Objektversionen unverändert; `total` bleibt nach der Übernahme | E2E | nur die geltende Version; `cursor` vor dem Commit |
| C4 | bisheriger Schlüssel mit `revokedAt`, mit `compromisedFrom`; mit `destroyedAt`: O1 unter V0 (vernichtet), O2 unter V1, O3 mit Versionen unter V0 und V1, davon zwei Einträge unter V0; die Vernichtung nennt je Fall allein `keys` oder allein der erfasste Stand | die ersten beiden öffnet der Lauf; beim dritten `COMPLETED`, `attempts` nicht erhöht, `unreadable` 2, `objectCount` 2, Siegelung, Token und Referenzzahl unter V0 bytegleich | Unit | widerrufener Schlüssel öffnet nicht; vernichteter wird geöffnet; still übergangen (`unreadable` 0); Quarantäne; Zählung je Eintrag (`unreadable` 3) |
| C5 | Eintrag zu einer gespeicherten Version fehlt; Konflikt am gelesenen Bestand | nach `SPEC-235` Nr. 3 ohne Wirkung; Konflikt: Gruppe zurückgerollt und wiederholt | Unit | fehlender Eintrag übersprungen |
| C6 | nur der aktive Schlüssel weicht ab, je `MAC` und `VAULT`, öfter als `MAX_RECALC_ATTEMPTS`; danach stellt die Instanz um; Paar: zugleich fehlt ein gebrauchter Schlüssel | `PENDING`, `attempts` wie vor der Übernahme, `nextRunAt` um das Intervall später; danach `COMPLETED`; im Paar zählt der Versuch; vor der ersten Gruppe keine Zählung, `total` fehlt | Unit | Versuch zählt; abweichender Schlüssel geht vor; Zählung vor der Prüfung der Schlüssel |
| C6a | Unterbrechung bei `getForUpdate`, `open`, `mac`, `seal` oder `reseal` während der Gruppe, ein weiterer Mandant hat fällige Arbeit | `ALL_TENANTS` bricht mit derselben Ausnahme und gesetztem Unterbrechungszeichen ab, die Gruppe rollt zurück und der zweite Mandant bleibt unberührt | Unit | Unterbrechung als Ausfall der Pseudonymisierung behandelt |
| C7 | Ereignis `MIGRATION`: ohne Quarantäne; Quarantäne nach Gruppe 1 und Wiederaufnahme; Quarantäne ohne Gruppe | je Lauf des Auftrags genau eines, `objectCount` je committete Objekte, Summe gleich der Zahl der geöffneten Objekte; ohne Klartext und Pseudonym; jedes Laufereignis nennt `processed`; `total` und `unreadable` nennt es, sobald die erste Gruppe festgeschrieben ist, also am Ende nach mindestens einer Gruppe und bei der Wiederaufnahme danach; am Anfang und am Ende der Quarantäne ohne Gruppe fehlen beide | Unit | Ereignis je Gruppe; Zählung aus `processed`; `total` 0 am Anfang oder bei Quarantäne ohne Gruppe |
| M1 | Der Abgleich auf B hat den Schlüssel als aktiven erfasst (`activatedAt`), bei `VAULT` auch die Zeile; danach fehlt er in `keys` von A, je `MAC` und `VAULT`. A führt den Lauf `REKEY_VAULT` bis `MAX_RECALC_ATTEMPTS` aus; danach Auswahl nach K und Anlage mit demselben Klartext auf Instanz B, je stabil und rückführbar | Jeder Versuch endet mit `PSEUDONYMIZATION_UNAVAILABLE` und zählt (`SPEC-241` Nr. 2 b)), am Ende steht `QUARANTINED`; `cursor` der Laufzeile, `processed` und alle Zeilen beider Tresortabellen bleiben unverändert, `total` und `unreadable` fehlen; die Auswahl auf B findet weiterhin die bisherigen Treffer, die Anlage auf B trägt dasselbe Pseudonym wie zuvor; nach `resume` auf B erreicht der Lauf das letzte Objekt mit vollständigem Fortschritt und `COMPLETED`, beide Einträge haben das erwartete Siegel und alle Suchschlüssel und bleiben rückführbar | E2E | A verarbeitet die Gruppe mit ihrem kürzeren Schlüsselbestand; der Versuch zählt nicht; die Auswahl auf B verliert einen Treffer; vorgerückter Cursor; abweichende Referenzzahl am zweiten Eintrag; Wiederaufnahme überspringt ein Objekt |
| M2 | Ein Lauf endet nach `MAX_RECALC_ATTEMPTS` in `QUARANTINED`, je eigener Lauf: (a) jeder Versuch scheitert mit `TransactionFailed` aus dem Tresor, je eigener Lauf mit `UNAVAILABLE`, mit `OUTCOME_UNKNOWN` und mit `CONFLICT` bis `TRANSACTION_MAX_ATTEMPTS`; (b) der Provider ist jedes Mal nicht verfügbar, je eigener Lauf mit ausgefallenem Aufruf und mit erreichter Siegelungsgrenze (`SPEC-246`); (c) zuerst (b), beim letzten Versuch (a); (d) zuerst (a), beim letzten (b); (e) zuerst (a), beim letzten läuft die Lease ab. Die Ausnahmen der Fälle tragen einen erkennbaren Text | Genau ein Laufereignis am Ende mit `outcome` `QUARANTINED` und `reasonCode` (a) `PERSISTENCE_UNAVAILABLE`, (b) `PSEUDONYMIZATION_UNAVAILABLE`, (c) `PERSISTENCE_UNAVAILABLE`, (d) `PSEUDONYMIZATION_UNAVAILABLE`, (e) `RECALCULATION_ATTEMPTS_EXHAUSTED`; keine Meldung, keine Ursache, kein Wert (`SPEC-241` Nr. 2 c), `SPEC-236` Nr. 5 und Nr. 8, `SPEC-004` e)) | Unit | Jeder Ausfall ist `PSEUDONYMIZATION_UNAVAILABLE`; es gilt der Code des ersten Versuchs; bei (e) gilt der Code des vorletzten; immer `RECALCULATION_ATTEMPTS_EXHAUSTED`; allein `UNAVAILABLE` ergibt `PERSISTENCE_UNAVAILABLE`; die Meldung der Ausnahme steht im Ereignis |
| C8 | `PSEUDO-E2E-014`, stabil: weiteres Objekt mit K, gleichzeitige Anlagen mit K und mit neuem Klartext, O3 ohne `@Unique`, S1 vernichtet | die Auswahl nach K findet O1 und O3, nach Vernichtung von S1 und `PURGE_KEY_FORMS` allein O3; keine Zeile unter S1, K wird angenommen | E2E | Eindeutigkeit allein unter dem aktiven Schlüssel; Auswahl allein unter S2 vor der Vernichtung |
| C9 | `PSEUDO-E2E-014`, rückführbar: Anlage mit K, gleichzeitige Anlagen je eines neuen Klartexts vor und während des Laufs mit S1 und S2 als aktiven MAC-Schlüsseln, ohne Eindeutigkeit in beiden Reihenfolgen, auch mit K während des Laufs | je Klartext ein Eintrag und ein Token; mit `@Unique` nur eine Anlage des neuen Werts und `UNIQUENESS_VIOLATED` für die andere | E2E | Suche allein unter dem aktiven Schlüssel; zusätzliche Referenz beim neuen Wert während des Laufs |
| C10 | `PSEUDO-E2E-014`, Umstellung: Anlage während der Einführung; S2 fehlt in `keys` einer Instanz: Anlage, Auswahl nach K und Gruppe, auch eines Laufs aus dem Wechsel des Tresorschlüssels; Instanz mit S1 als aktivem | die Einführung hält niemanden an; danach scheitern bei fehlendem S2 Anlage, Auswahl und Gruppe mit `PSEUDONYMIZATION_UNAVAILABLE`, der Versuch zählt bei fehlendem S2 und zählt nicht bei S1 als aktivem; Scanner ohne Fund; kein Tresoreintrag verliert einen Suchschlüssel unter einem nicht vernichteten Schlüssel | E2E | noch nicht erfasster Schlüssel gilt als gebraucht; Auswahl trotz fehlendem S2 zugelassen |
| C11 | `PSEUDO-E2E-020` (a) bis (g), `SEC-116` | `list` und `read` nennen je Schritt die Läufe, aus denen `SPEC-241` Nr. 3 die Vernichtung erlaubt oder nicht; nach V0 und V1 öffnet `reidentify` jeden Eintrag | E2E | `sealKeyId` der aktuellen statt der Zeile bei der Anlage |
| C12 | 5 Objekte des Typs, 3 mit Wert, Gruppengröße 2 | vor Gruppe 1 fehlen `total` und `unreadable`; danach `processed` 2, 4, 5, `total` 5, `unreadable` 0; `objectCount` 3 | Unit | `total` 0 bei der Anlage; Zählung nur der Objekte mit Wert; Zählung in der Transaktion der Gruppe, geprüft an der Zahl der Transaktionen |
| C13 | nach Gruppe 1, je eigener Fall: zwei Objekte hinter dem `cursor` angelegt; zwei gelöscht; eines vor dem `cursor` angelegt | nie `processed` größer `total`; bei `COMPLETED` gleich; das Objekt vor dem `cursor` trägt schon die neuen Schlüssel, der Lauf fasst es nicht an | Unit | `total` bleibt starr; der Lauf liest nach Gruppe 1 ohne `cursor` von vorn |
| C14 | (a) Quarantäne nach Gruppe 1, neue Objekte, `resume`; (b) Quarantäne nach der Zählung, vor dem Commit der ersten Gruppe, ein neues Objekt, `resume` | (a) `total` und `processed` unverändert bis zur nächsten Gruppe, Fortsetzung am `cursor`; (b) `total` fehlt, danach zählt es das neue Objekt mit | Unit | (a) Neuzählung oder Rücksetzen bei `resume`; (b) die Zahl des gescheiterten Versuchs bleibt |
| C15 | Typ ohne Objekte | `COMPLETED`, `processed` und `total` 0 | Unit | Lauf bleibt offen |
| C16 | Eintrag unter V0 (vernichtet) mit Suchschlüssel eines vernichteten und eines lesbaren `MAC`-Schlüssels | allein der vernichtete entfällt; es entsteht kein neuer | Unit | Eintrag ganz übersprungen |
| C17 | V0 fehlt in `keys`, keine Vernichtung erfasst | der Versuch zählt, `unreadable` unverändert | Unit | als vernichtet gewertet |
| C18 | nach C4 eine Mutation mit demselben Klartext, der frühere `MAC`-Schlüssel ist lesbar | dasselbe Token, neu gesiegelt, das ursprüngliche Objekt liefert nach Antrag und Freigabe am `ReidentificationPort` wieder den Klartext | Unit | neues Token oder falsche Zusatzdaten der Siegelung |
| C19 | `PSEUDO-E2E-012`, Teil `VAULT`-Schlüssel: Restore, V0 seit der Sicherung vernichtet, die Zeile nennt V0, der Provider einen späteren Schlüssel als aktiven | der erste Abgleich wechselt die Zeile; die Läufe enden `COMPLETED` mit `unreadable` gleich der Zahl der Objekte mit einem Eintrag unter V0; `reidentify` ist für diese `REIDENTIFICATION_NOT_POSSIBLE`, für die übrigen gelingt es | E2E | Lauf in Quarantäne; `unreadable` 0 |
| C20 | Quarantäne nach Gruppe 1 mit einem Objekt unter V0, `resume` | `unreadable` zählt es einmal | Unit | Zähler außerhalb der Transaktion |
| C21 | `SEC-25`: (a) Schlüsselverwaltung bzw. Tresor nicht verfügbar; (b) `VAULT`-Schlüssel mit `compromisedFrom`, danach `REKEY_VAULT`; (c) Schlüssel vernichtet; (d) Siegelungsgrenze erreicht | (a), (d) keine Mutation, kein Klartext, `PSEUDONYMIZATION_UNAVAILABLE`, beim Tresor in der Datenhaltung `PERSISTENCE_UNAVAILABLE`; (b) `PSEUDONYM_KEY_CHANGE` erfasst, danach öffnet der kompromittierte Schlüssel nichts mehr; (c) Formen nicht mehr bestätigbar bzw. rückführbar, die Auditkette ohne Befund | E2E | Ausfall speichert Klartext; ein Eintrag bleibt unter dem kompromittierten Schlüssel; Grenze nicht geprüft |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-486` Nr. 1 b) · Abbruch während der Gruppe | C6a |
| `SPEC-237` Nr. 5 · Bindung der Zusatzdaten bei der erneuten Mutation | C18 |
| `SPEC-239` Nr. 7: Systemkontext, Klartext nur im Speicher der Gruppe, keine Ausgabe | C7, C10 (Scanner) |
| Nr. 7 a): keine Freigabe je Objekt; kein anderer Lauf öffnet einen Eintrag | C3; Probe: Review der Aufrufer von `open` und Tresor |
| Nr. 7 b): ein Ereignis je Lauf des Auftrags, `objectCount`, Summe | C7 |
| `SPEC-241` Nr. 2 b): Bindung, neue Siegelung, Suchschlüssel, Objektzustand | C1 bis C3 |
| Nr. 2 b): fehlender Eintrag, Konflikt | C5 |
| Nr. 2 b): Voraussetzungen der Gruppe, Vorrang des fehlenden Schlüssels, nicht gezählter Versuch, `nextRunAt` | C6, C10, M1 |
| Nr. 2 b): bleibt ohne umgestellte Instanz in `PENDING` | C6; das fehlende Signal ist die ausgewiesene Grenze |
| Nr. 2 b): Ausfall von Provider oder Tresor und Siegelungsgrenze zählen | M2 (a) und (b) |
| Nr. 2 b): widerrufener und kompromittierter Schlüssel öffnet | C4 |
| Nr. 2 c): Laufereignis, `reasonCode`, `total` und `unreadable` abfragbar | M2, C7, C12 |
| Nr. 2 e): `processed` zählt vorbeigekommene Objekte, `total` alle des Typs, gezählt vor der ersten Gruppe ohne Sperre | C12, C6 |
| Nr. 2 e): keine zweite Zählung; vor der ersten Gruppe zählt der nächste Versuch erneut | C3, C14 |
| Nr. 2 e): `total` steigt mit, am Ende gleich; ohne Objekte beide 0; Objekt vor dem `cursor` | C13, C15 |
| Nr. 2 e) und f): `objectCount` zählt allein geöffnete Objekte | C4, C12 |
| Nr. 2 f): Eintrag bleibt, kein Versuch, `unreadable` je Objekt einmal | C4, C20 |
| Nr. 2 f): Suchschlüssel vernichteter `MAC`-Schlüssel entfallen auch hier | C16 |
| Nr. 2 f): wieder lesbar nach einer Mutation mit demselben Klartext | C18 |
| Nr. 2 f): fehlt der Schlüssel ohne erfasste Vernichtung, zählt der Versuch | C17 |
| Nr. 3: Folge von `unreadable` größer 0 für die Vernichtung des früheren `MAC`-Schlüssels | Ausnahme: Hinweis an den Betreiber, Anwenderdokumentation nach §2 |
| `SPEC-123` und `SPEC-484`: `unreadable` in Ereignis und Sicht | C7, C12, C19 |
| `PSEUDO-E2E-012`: vernichteter `VAULT`-Schlüssel | C19; übriger Ablauf [slice-707](../open/slice-707-objekte-mandanten-und-pseudonyme-im-e2e-belegen.md) |
| Nr. 3: Formen unter neuem und altem Schlüssel, Eindeutigkeit | C8, C9 |
| Nr. 3: gleiche Ergebnisse vor, während und nach dem Lauf | C9, C11; Auswahl nach §1, Rückführung über den Port [slice-795](../in-progress/slice-795-laeufe-der-pseudonymisierung-mit-dem-kern-und-im-e2e-belegen.md) |
| Nr. 3 (1) bis (3) und Beispiel | C11 |
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary „gleichzeitige Anlage beim Schlüsselwechsel, rückführbar“ | C9 für MAC vor und während des Laufs, Siegelwechsel in `PSEUDO-E2E-017` bei slice-463 |
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary „Vernichtung nach dem Wechsel“ | C11 für Abweisung vor der Umstellung und Rückführung danach, Anlagen und Löschungen bei slice-463 |
| `SPEC-236` Nr. 8 j): gebundene Lesung | C1 |
| `PSEUDO-E2E-014`: Regel `eq` | Ausnahme: Träger [slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md), Zelle E2 |
| `PSEUDO-E2E-014`: Gleichheitsauswahl | C8 und C10 mit `findByAttribute` aus slice-797 |
| [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) „neuer Schlüssel fehlt einer Instanz“: Migrationsauftrag und Pseudonym auf den anderen Instanzen | C10 für den fehlenden MAC-Schlüssel auch bei einem Wechsel der Siegelzeile, M1 für beide Zwecke einschließlich der Auswahl auf B |
| [ADR-0152](../../adr/0152-gebundener-tresoreintrag-bei-mutationen.md), Fitness Function: `VLT-CT-07`; im Lauf Objektzustand und Gruppenfortschritt | erster Teil gebaut mit slice-638; zweiter C1 und C3 |
| [ADR-0163](../../adr/0163-gleichheit-pseudonymisierter-werte-in-regeln.md), Fitness Function, Zeile E2E zu `PSEUDO-E2E-014` | [slice-636](../in-progress/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md) |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md), Fitness Function: `make pseudonymization-e2e-*`, Berichtsprüfung, `make security-negative-test`, `make conformance-check` | Ausnahme: Diese Targets gibt es noch nicht; die Fälle liegen in den Stufen oben. Den formalen Nachweis schneidet [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) zu |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md): Kern IAM-frei (`ARCH-NEG-09`); [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): kein Datenbanktreiber im Kern | `make architecture-check` und `make architecture-fixtures` in `make gates` |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md): `ARCH-NEG-11`, Zugriff auf Provider und Tresor allein aus `ARC-061`; Abgleich der Verfahren | Review; der Slice führt kein neues Verfahren ein |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): `PERS-CT`, Driving-Port-Szenarien | `make contract-test`; kein Driven Port ändert sich. Die Sicht des Laufports führt `unreadable` bereits; die Szenarien prüfen den Erhalt |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): E2E-031 bis -034 | Ausnahme: anderer Gegenstand |
| DoD Umstellung / Versuche, Fortschritt und Audit / Betrieb | C1 bis C5, C16 bis C18 / C6, C6a, C7, C12 bis C15, C20, M1, M2 / C8 bis C11, C19, C21 |

### Fall → Ziel

Der Fall zur Trennung zweier Löschläufe prüft weiter denselben Ablauf und denselben Rest.
Der dritte Lauf ist erst nach dem Aufruf fällig. Für bereits fällige Tresorläufe gilt die Ausführung nach
`SPEC-241` Nr. 2, die C12 über mehrere Gruppen prüft.

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `PurgeGroupsTest` „zwei Schlüssel bleiben getrennt, allein der nächste löschbare Lauf ist Rest“ | `PurgeGroupsTest` „zwei Schlüssel bleiben getrennt, der erst später fällige Tresorlauf ist kein Rest“ | `RekeyProgressTest` „fünf Objekte mit drei Werten haben getrennte Zähler und genau ein Migrationsereignis“ |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2026-12-24 nach Angabe des Koordinators freigegeben, nach bestandener Prüfung.
Das [Planreview](../../../reviews/2026-12-24-slice-739-740-plan-review.md) blockiert den Start nicht. Die Antworten des
Architects liegen vor, die Nachschau ist bestanden. Entschieden ist auch: kein Release zwischen slice-280 und
slice-740.

**Start** (`next` → `in-progress`), beide:

1. [slice-739](../done/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
   liegt in `done/`.
2. Die Lauftabelle aus [slice-280](../done/slice-280-produktive-pseudonymisierungslaeufe-anbinden.md) führt auf
   `main` die nullbare Spalte `unreadable` (`META-INF/open-iam/schema/blf-security.yaml`). Dieser Slice schreibt sie
   nur.

Erfüllt sind: `SPEC-241` Nr. 2 e) legt auf `main` fest, was `total` zählt und wann es feststeht, Nr. 2 f), was der Lauf
mit einem Eintrag unter einem vernichteten Tresorschlüssel tut. Der Nutzer hat am 2026-12-24 nach Angabe des
Koordinators beides angenommen: Der Lauf wird fertig und nennt die Zahl der betroffenen Objekte, `total` ist ein
Richtwert.

[slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md) und slice-615 sind keine Startbedingung.
Da slice-797 in `done/` liegt, übernimmt dieser Slice die Auswahl in C8, C10 und M1.

**Rückführungen**

- `in-progress` → `next` (Zerlegung): Die Fälle mit zwei Instanzen (C8 bis C11) passen nicht in einen Lauf; dann bilden
  sie einen eigenen Slice, und die Grenze in der Anwenderdokumentation bleibt bis zu seinem Ende.
- `in-progress` → `open` (blockiert): Der Laufpfad aus slice-739 trennt gezählte und nicht gezählte Versuche nicht und
  braucht dafür eine andere Tabelle.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst.

- **Doppelte Zählung nach Übernahme entfällt.** C3 belegt die Fortsetzung am gespeicherten Cursor und die
  wirkungslose Rückkehr des früheren Halters. C7 trennt die geöffneten Objekte vor und nach Wiederaufnahme.
- **Verwechslung von Abschluss und Wechsel entfällt.** C11 unterscheidet abgeschlossene Läufe unter V0 von
  den Läufen des Wechsels auf V1. Die
  [Anleitung](../../../user/pseudonymisierung.md#einen-schlüssel-wechseln-oder-vernichten)
  verlangt den Abgleich je Attribut und berücksichtigt Sicherungen.
- **Aufwand für mehrere wartende Läufe je Attribut weiter offen.** Auch Aufträge mit früherer Siegelkennung
  beanspruchen Gruppen. Die [Beobachtung](../observations/BEO-ALL/aufwand-der-tresorlaeufe/evidence/slice-740.md)
  erfasst den Rückstand.
- **Dauer bis zur ersten Gruppe bei hoher Last weiter offen.** §7 belegt eine Messung innerhalb der Lease.
  Viele Versionen und aufwendige Provider bleiben in derselben
  [Beobachtung](../observations/BEO-ALL/aufwand-der-tresorlaeufe/evidence/slice-740.md).
  Wiederholter Ablauf der Lease kann bis zur Quarantäne führen. Eine Zähloperation am Port braucht eine eigene ADR.
- **Fehlender Träger der Auswahl entfällt.** C8, C10 und M1 belegen die Auswahl aus slice-797 mit den Gegenproben
  in §7.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Ergebnis.** In `RekeyVault.kt` liest `migrate` alle Versionen je Objekt. `migrateEntry` bindet den Eintrag mit
`getForUpdate`. Bei einem vernichteten Siegelschlüssel bleibt der Eintrag ungeöffnet. Der Lauf zählt das
betroffene Objekt in `unreadable`. In `PseudonymizationGroups.kt` schreibt `commit` den Fortschritt mit der
Gruppe fest. C3 ergibt nach der Übernahme die Folge 2, 4, 5. C7 trennt im Audit die geöffneten Objekte von
den erreichten. Bestehende Schemata brauchen vor dem Workerstart die Spalte `opened_count`.

**Review und Verifikation.** Die [Nachschau](../../../reviews/2026-12-29-slice-740-nachschau.md) schließt
beide Befunde des [Reviews](../../../reviews/2026-12-29-slice-740.md) auf `e990dc272`. In C6a brechen alle fünf
Unterbrechungen den Mandantenlauf ab. In C18 liefert der Port nach der Reparatur den Klartext am ursprünglichen
Objekt. Beide JDKs erkannten das verschluckte Signal an jeder Stelle und die falsche Bindung der Zusatzdaten.
Die [Verifikation](../../../reviews/2026-12-29-slice-740-verifikation.md) fand Lücken beim Vergleich des
Tresors und der Zuordnung der Kriterien. Die
[Nachverifikation](../../../reviews/2026-12-29-slice-740-nachverifikation.md)
bestätigt die Korrekturen. In C9 erkennt die Probe drei statt zwei Referenzen, wie in §3 auf `e4bff7855`
präzisiert. Die [Validierung](../../../reviews/2026-12-30-slice-740-validierung.md) bestätigt den Nutzen im
Betrieb und die Grenze nach einem Restore mit vernichtetem Schlüssel.

**Auswahl und Gegenproben.** Bei C8 findet die Suche vor der Vernichtung auch das ältere Objekt. Die
Beschränkung auf den neuen Schlüssel verliert diesen Treffer. C10 verweigert die Suche bei fehlendem S2.
Eine zugelassene Suche macht den Fall rot. Bei M1 findet B die bisherigen Treffer. Der Verlust des Tokens
auf B fällt auf. Bei MAC und VAULT erkennt M1 jeweils einen vorgezogenen Cursor, eine geänderte Referenz am
zweiten Eintrag und drei statt vier verarbeitete Objekte nach der Wiederaufnahme.

**Lerneintrag für den Steering Loop.** Bei zugesagtem Stillstand prüft der Fall nach jedem Versuch auch die
gespeicherte Position und alle betroffenen Zeilen. Die Sicht am Port lässt den Cursor aus. Ein Vergleich des
ersten Tokens übergeht Änderungen am zweiten. Der Abschluss nach Wiederaufnahme muss zusätzlich belegen,
dass der Lauf das letzte Objekt erreicht hat und kein Objekt dazwischen übersprang.

**Messung.** Auf `4da7591eb` dauerte die Zählung mit Schlüsselprüfung auf PostgreSQL bei 10.001 Objekten
ohne Wert im Zielattribut 42,21 ms. Der gesamte Aufruf einschließlich der ersten 500 Objekte dauerte
141,16 ms bei 300 s Lease. Das ist eine Einzelmessung.

**Register und Folgepflichten.** Die Closure der [Welle](../wave-004-kern.md) prüft die drei Paarungen und
wägt T3 nach [ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md) erneut ab.
Mit dem Beleg zu den Kriteriums-Tags erreicht diese Klasse drei Vorgänge. Die Welle liest die Belege zu

- [Kriteriums-Tags](../observations/BEO-ALL/kriteriums-tag-an-einem-baustein-fall/evidence/slice-740.md),
- [Prüflücken](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-740.md),
- [Fadenabbruch](../observations/BEO-ALL/weitere-einheit-nach-fadenabbruch/evidence/slice-740.md),
- [Umzugsplanung](../observations/BEO-ALL/plan-nach-code/evidence/slice-740.md),
- [Plankopf](../observations/BEO-ALL/kopf-des-plans-hinter-diff-und-dod/evidence/slice-740.md),
- [Laufaufwand](../observations/BEO-ALL/aufwand-der-tresorlaeufe/evidence/slice-740.md) und
- [Durchstichdauer](../observations/BEO-ALL/dauer-der-durchstiche-naehert-sich-dem-trigger/evidence/slice-740.md).

Die Aufteilung aus §1 bleibt bestehen. slice-795 trägt die vollständige Folge mit 501 Objekten, slice-636
die Gleichheit in Regeln und slice-463 die weiteren konkurrierenden Anlagen und Löschungen beim Siegelwechsel.

**Laufbelege.** Der Zusatzlauf von `make e2e-embedded` vor dem Review auf `d7988ef3c` bestand mit Exit 0
und 424 Fällen. Nach Übernahme von `db49db37c` aus `main` endeten `make docs-check-host umzugsbilanz test`,
`make contract-test integration-test spec-abdeckung` und `make gates` im gemeinsamen Aufruf auf `a1d07332c`
mit Exit 0. Die 626 Vertragsfälle bestanden. Beide JDKs bestätigten 3.960 Formen. Der Hauptkonstruktor
von `Basiskomposition` übergibt den Tresor aus Platz 58 an `PseudonymKeyWork`. Der Vergleich mit slice-448
bestätigte die zusätzlichen Anweisungen, Sprünge und Ausnahmegrenzen auf beiden JDKs.
Die [Matrix](../../../developer/spec-abdeckung.md) in `d391d4769` hat 4.732 Fälle mit Kennung,
577 Festlegungen ohne Nachweis und 0 Befunde. Archiv, PostgreSQL und Keycloak liefen frisch, beide
DDL-Stempel galten. Auf diesem Stand bestätigte `make stempel-check port-signaturen-check` mit Exit 0
alle Integrations- und Generatorstempel und die Signaturen.

### E2E-Läufe der Closure

Die Targets liefen am 30.12.2026 nacheinander auf sauberem Stand. Beide Läufe hatten keine Auslassungen.

| Target | Commit | Exit | Fälle | Wartezeit ab Anfrage | Laufzeit | RAM samt Diensten |
|---|---|---|---|---|---|---|
| `make keycloak-e2e-embedded` | `d391d4769` | 0 | 15 | 0,237 s | 185 s | 6,5 GiB |
| `make e2e-embedded` | `d391d4769` | 0 | 427 | 0,230 s | 1.516 s | 6 GiB |

Der Rechner hatte 20 logische CPUs und nach 2 GiB Reserve 31.215.067.136 Byte RAM-Budget. Je Scope galten
300 % CPU und 3 GiB RAM. PostgreSQL erhielt 200 % und 1 GiB, jedes Archiv 100 % und 512 MiB, Keycloak
200 % und 1,5 GiB. Die Messung im Scope ergab bei Keycloak 154,44 s CPU-Zeit und 5,31 s Drosselung,
bei Embedded 609,01 s und 4,38 s. Arbeitsbäume, Gradle-Ablagen, Compose-Projekte und Berichte waren getrennt
gemäß [ADR-0239](../../adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md) und
[ADR-0240](../../adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md).

Beim Start beider Läufe lief die Embedded-Probe von slice-787. Bei Keycloak liefen außerdem
`make gates` von slice-788 und `make process-proof-check docs-check-host` von slice-787.
Bei Embedded liefen außerdem `make e2e-embedded` von slice-788 und
`make test contract-test integration-test spec-abdeckung port-signaturen-check gates` von slice-787.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-security`, `blf-api`, `blf-model`, `blf-testing`, die Integration der Persistenz und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md). Beim Anlegen keine passende offene Beobachtung zugeordnet.

Alle berührten Sub-Areas GF.
