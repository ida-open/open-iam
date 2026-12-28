# Slice slice-280: Schlüsselbestand abgleichen und Pseudonymisierungsläufe anlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) (c),
Wechsel des Schlüssels) · [LH-RB-12](../../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ·
[ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md) ·
[ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md)

**Berührte Spec-Stellen:** `SPEC-236` Nr. 3 bis 7 · `SPEC-241` Nr. 2 a) · `SPEC-242`
(`PSEUDO-E2E-015`) · `SPEC-301` Nr. 6 a) · `SPEC-486` · `SPEC-495` (Träger nach
[slice-492](../done/wave-015-restabdeckung/slice-492-positionen-der-spezifikation-ab-spec-200-ohne-nachweis-traegern-zuordnen.md))
· `ARC-061` — gelesen, nicht geändert.

**Verantwortlich:** Claude (Implementer), Zweig slice-280.

**Autor:** Codex (Planner), Claude (Planner). **Datum:** 2026-12-09, geteilt am 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Das Framework gleicht den Schlüsselbestand je Mandant mit dem Port ab: Es erfasst jede Änderung mit einem
Audit-Ereignis, stellt die Siegelzeile um und legt in derselben Transaktion die Läufe an, die daraus folgen.

**Zuschnitt:** Der Slice trug auch das Ausführen der Läufe. Das
[Planreview](../../../reviews/2026-12-24-slice-280-plan-review.md) hat ihn geteilt; hier bleibt Teil A.

| Teil | Slice | Liefert |
|---|---|---|
| A | dieser | Abgleich, Audit-Ereignis, Siegelzeile, Lauftabelle, Anlage beider Laufarten |
| B | [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) | Laufpfad, `PURGE_KEY_FORMS`, `list`, `read`, `resume`, Neuanlage nach einem Restore |
| C | [slice-740](../open/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) | `REKEY_VAULT`, Audit der Umstellung |

**Grenze dieses Teils, für Plan und Doku:** Die Läufe entstehen in `PENDING` und bleiben dort, bis B und C gebaut sind.
Niemand arbeitet sie ab, und kein Port zeigt sie. Bis dahin gilt:

- Der Betreiber vernichtet keinen Schlüssel, ausgenommen die eines gelöschten Mandanten. `SPEC-241` Nr. 3 verlangt
  vorher abgeschlossene Läufe, und die gibt es erst mit C.
- Ein Wechsel ohne Vernichtung ist sicher: Der alte Schlüssel bleibt lesbar, neue Werte entstehen unter dem neuen.
  Einträge unter einem widerrufenen oder kompromittierten Tresorschlüssel lassen sich bis C nicht zurückführen.
- `docs/user/pseudonymisierung.md` nennt beim Wechsel die dauerhafte Regel: vernichten erst nach abgeschlossenen Läufen,
  ein Lauf in `PENDING` genügt nicht. Den Baustand nennt die Anwenderdokumentation nicht; er steht hier.
- Weder DoD noch Tags noch Matrix führen hier den Migrationsauftrag aus
  [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) als belegt.

A darf ohne B auf `main`: Ein Lauf in `PENDING` ist ein gültiger Zustand, B und C arbeiten die angelegten Läufe später
ab. Ein Release zwischen A und C gibt es nicht (Entscheidung des Nutzers, 2026-12-24).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Ausführen eines Laufs und kein `PseudonymizationRunPort` —
  [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) und
  [slice-740](../open/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md); ein Befund dort hält den Abgleich nicht
  auf.
- Nicht die Regel `eq` aus `PSEUDO-E2E-015` — sie trägt
  [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md), der ohnehin nach
  [slice-615](../done/slice-615-pseudonymisierte-attribute-in-regeln-ueber-gleichheitsformen-vergleichen.md)
  startet.
- Nicht die Gleichheitsauswahl nach K aus `PSEUDO-E2E-015`, solange `findByAttribute` fehlt — wer von diesem Slice und
  [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md) später schließt, fährt sie.
- Keine einzelne Rückführung — [slice-279](../done/slice-279-produktive-rueckfuehrung-anbinden.md).
- Keine Schlüsselverwahrung — sie ist Sache des Betreibers hinter dem Port.
- Keine Behandlung von `java.lang.Error` im Worker (`SPEC-486` Nr. 5) —
  [slice-567](../open/slice-567-fehlerbehandlung-der-worker-nach-java-lang-error.md).
- Kein Überspringen eines Mandanten, der anders als mit `PERSISTENCE_UNAVAILABLE` scheitert (`SPEC-486` Nr. 1 b)
  und c)) — [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [x] **Abgleich:** Jede Änderung des Bestands ist je Mandant genau einmal erfasst, mit ihrem Ereignis; eine veraltete
      oder ausgefallene Sicht ändert nichts (A1, A2, A4 bis A6, A8, A10 bis A13, A17).
- [x] **Läufe:** Jeder Anlass legt seine Läufe in derselben Transaktion an; sie bleiben in `PENDING`
      (A3, A5, A12, A14, A15).
- [x] **Komposition:** Ein Worker führt den Abgleich nach der Initialisierung und im Abstand
      `PSEUDONYM_KEY_CHECK_INTERVAL` aus (A7, A9, A16).

### Abnahme- und Closure-Pflichten

- [x] Jede Zelle aus §3 hat ihren Fall in der genannten Teststufe und wird unter ihrer Mutation rot, auf committetem
      Stand in einer Wegwerfkopie; die Satztabelle in §3 stimmt mit dem gebauten Stand überein.
- [x] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5); `make
      spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von `main`
      in den Zweig.
- [x] `SPEC-495` trägt mindestens einen bestandenen Fall mit `@spec`-Tag, der ihren Wortlaut prüft; die
      [Matrix](../../../developer/spec-abdeckung.md#ohne-nachweis) führt sie nicht mehr unter „Ohne Nachweis“.
- [x] `docs/user/pseudonymisierung.md` nennt die Regel zum Vernichten aus §1, ohne Baustand.
- [x] `make port-signaturen-check` ist grün; der Signaturstand ändert sich allein um den Eintrag
      `PSEUDONYMIZATION_CONFIGURATION_INVALID` in `ErrorCode`
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) Nr. 4).
- [x] Der Slice ändert die Verdrahtung der Komposition: Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor
      dem Review und nennt Exit und Commit im Bericht. Die Läufe an der Closure bleiben geschuldet.
- [x] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [x] Der Diff ändert `referenzanwendung/` und damit einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt
      jedes E2E-Target nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [x] `make gates` grün. — Exit 0 auf `9fe7764c2`; auf `main` Exit 0 (`724ce65de`), siehe §7.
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
| `blf/core/blf-security/src/main/` · `…/security/pseudonym/` | neu | `PseudonymKeyView` liest die Sicht des Ports, `PseudonymKeyReconciliation` erfasst sie, `PseudonymizationRunRecords` legt die Läufe über `RecordStore` an, `PseudonymKeyWork` setzt `BackgroundWorkPort` um |
| `PseudonymSealBinding.kt` (`…/security/pseudonym/`) | update | teilt mit dem Abgleich die Prüfung, ob ein Schlüssel aktiv sein kann; das Verhalten bleibt |
| `blf/core/blf-security/src/main/` · `…/security/adapter/driving/` | neu | `PseudonymizationRunWorker`: ein Faden wie in `RecalculationWorker.kt` |
| `Errors.kt`, `ErrorCodeTest.kt` (`blf-api`) | update | Eintrag `PSEUDONYMIZATION_CONFIGURATION_INVALID` nach `SPEC-236` Nr. 6; der Test nennt ihn |
| `tools/repo/ports/signaturstand.txt` | update | `make port-signaturen-schreiben` |
| `RecordPseudonymKeyStore.kt` | lesen | Bestand und Siegelzeile sind gebaut; der Abgleich ist ihr erster Schreiber im Produkt |
| `META-INF/open-iam/schema/blf-security.yaml` (`blf-security`) | update | Lauftabelle `blf_pseudonymization_run`; `seal_key_id`, `destroyed_key_id`, `total`, `unreadable` und `cursor` nullbar, dazu Lease, Versuche und Fälligkeit für B und C |
| `DdlFixtureQuellen.kt` und `src/integration/fixtures/ddl/` (`blf-persistence-postgresql`) | update | früheres Modul `pseudonymization-run-upgrade-before` und Migrationspaar `pseudonymization-run-upgrade`; `pseudonym-state-upgrade` endet an ihm; Stände neu erzeugt |
| `NeutralesUpgradeIntegrationTest.kt` (`blf-persistence-postgresql`) | update | A15 |
| `ReferenzschemaTest.kt` (`referenzanwendung`) | update | Tabellenmenge des Referenzschemas |
| `blf/core/blf-security/src/test/`, `blf/testing/blf-testing/src/test/` | neu | Unit-Zellen: `PseudonymAbgleichTest`, `PseudonymLaufanlageTest` und `PseudonymKeyWorkTest` am Speicher der Tests (`AbgleichWelt`), `PseudonymizationRunWorkerTest` im Kern |
| `komposition/Basiskomposition.kt` (`referenzanwendung`) | update | Abgleich, Worker und Intervall binden; kommt zuletzt |
| `referenzanwendung/src/durchstich/` | neu | A5, A9 und A16: `PseudonymSchluesselabgleichDurchstichTest` an `ProtectedValuesFixture`; `heldAtCommit` scheitert, wenn der Halter ohne Schreibung endet |
| `KompositionsStartTest.kt` (`referenzanwendung`) | update | A16 ohne Schlüsselverwaltung, A7 an der Komposition |
| `Hintergrundarbeit.kt`, `docs/user/komposition.md` | update | Beispiel und Anleitung starten auch den Worker des Abgleichs |
| `PseudonymEqualityFormsTest.kt`, `ObjectCommandContentTest.kt` | update | A9: Marke, Länge und Zweck des aktiven Schlüssels an jeder der beiden Prüfstellen |
| `tools/repo/process-proof/soll.tsv` | update | abgeleiteter Stand nach geänderter Komposition |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Nachrüsten der Lauftabelle |
| `docs/user/pseudonymisierung.md`, `docs/referenzanwendung/identity-provider-und-active-directory.md` | update | Regel zum Vernichten aus §1; Worker und Abstand der Komposition |
| `harness/README.md`, `harness/sensors/durchstich.md`, `harness/sensors/integration-test.md`, `harness/sensors/test.md` | update | neue Fälle der Targets (`AGENTS.md` §4) |
| `docs/developer/spec-abdeckung.md` | update | Matrix neu erzeugt |
| `stempel/` | update | schreibt allein der Lauf (`AGENTS.md` §3.8) |

**Matrix nach Klassen.** Alle Zellen sind im
[Planreview](../../../reviews/2026-12-24-slice-280-plan-review.md) und seiner Nachschau gelesen.
Unit läuft in `make test`, Integration in der PostgreSQL-Einheit, E2E in `make e2e-embedded`.

| Zelle | Klasse | Erwartung | Teststufe | Rote Mutation |
|---|---|---|---|---|
| A1 | erste Erfassung: nur aktive Schlüssel; mit abgelöstem, widerrufenem, vernichtetem | je Schlüssel ein Datensatz mit `version` 1, Marke ohne `activatedAt`; kein Lauf `REKEY_VAULT` außer bei Wechsel der Zeile; `PURGE_KEY_FORMS` bei `destroyedAt` | Unit | erste Erfassung legt immer Läufe an; `activatedAt` trotz Marke |
| A2 | je eine Änderung: eingeführt, abgelöst, widerrufen, kompromittiert, vernichtet, erste Aktivierung; eine Fortschreibung mit zwei Marken; ein früheres `compromisedFrom` als das erfasste | je Änderung genau ein Ereignis mit ihrem Grund, bei der Aktivierung keines; kein Schlüsselmaterial; je Marke ein Ereignis in der Reihenfolge der Aufzählung, `version` um eins höher; das frühere `compromisedFrom` gilt, ein Ereignis `COMPROMISED` | Unit | Ereignis fehlt; Aktivierung erzeugt eines; nur das erste Ereignis; allein ein fehlendes `compromisedFrom` wird erfasst |
| A3 | Anlässe der Läufe: Wechsel der Zeile, neuer aktiver `MAC`, Marke am `VAULT`, `MAC` vernichtet; daneben Änderungen ohne Anlass (Ablösen, Widerruf eines `MAC`-Schlüssels, neuer nicht aktiver); ein `VAULT`-Schlüssel jünger als beide `MAC`-Schlüssel, der aktive `MAC` wechselt; die fehlende Zeile entsteht mit dem Abgleich eines anderen Anlasses, oder es besteht auch danach keine; erster Abgleich ohne bestimmbaren aktiven `MAC`-Schlüssel, der zweite nennt S2 als aktiven | die Läufe nach `SPEC-241` Nr. 2 a) je Attribut in `PENDING`; `sealKeyId` allein bei `REKEY_VAULT`, bei Wechsel der neue, bei der eben angelegten Zeile deren Schlüssel, ohne Zeile fehlt er; nach diesem ersten kein Lauf, nach dem zweiten je `TOKENIZED`-Attribut ein Lauf `REKEY_VAULT`; `processed` ist 0, `total`, `unreadable` und `cursor` fehlen bei jeder Laufart; `destroyedKeyId` allein bei `PURGE_KEY_FORMS` | Unit | ein Anlass fehlt; `total` bzw. `cursor` ist 0 statt leer; `destroyedKeyId` auch bei `REKEY_VAULT`; `sealKeyId` der alten Zeile; Wechsel verlangt einen früheren erfassten aktiven Schlüssel; der erfasste aktive `MAC` ist der jüngste jedes Zwecks; `sealKeyId` aus dem Stand vor dem Anlegen |
| A4 | veraltete Sicht: nennt einen abgelösten Schlüssel als aktiv; ein erfasster fehlt; die Sicht nennt einen erfassten Schlüssel mit anderem Zweck bzw. mit späterem `compromisedFrom`, daneben einen neuen Schlüssel; sie nennt einen mit Marke erfassten Schlüssel ohne Marke als aktiven | Stand, Zeile, Ereignisse und Läufe unverändert; steht daneben ein neuer Schlüssel, bleibt der erfasste Datensatz, und der neue wird erfasst | Unit | Wechsel der Zeile ohne Vergleich von `validFrom`; die Sicht geht ungeprüft an den Bestand |
| A5 | zwei gleichzeitige Abgleiche; Abbruch nach dem Stand; eine zweite Transaktion setzt `erasureStartedAt`, während der Abgleich offen ist | der E2E-Fall zu den gleichzeitigen Abgleichen belegt Warten und Endstand: je Änderung ein Datensatz, ein Ereignis, ein Satz Läufe; beim Abbruch nichts; die zweite Transaktion wartet, bis der Abgleich festgeschrieben ist, und der nächste erfasst nichts | E2E; Compare-and-Set Unit | Läufe in eigener Transaktion; Mandantensatz ohne Sperre gelesen; am Unit-Test: Ergebnis des Vergleichs am Schlüsselsatz bzw. an der Siegelzeile übergangen |
| A6 | Mandant `ACTIVE`, `SUSPENDED`, `DELETION_PENDING` vor und nach `erasureStartedAt`, `DELETED`; der Mandant geht nach dem Auflisten in den Löschlauf | erfasst in den ersten drei, nach geteilter Sperre des Rechtezählers und danach des Mandantensatzes, Läufe je Anlass in `PENDING` angelegt; in den übrigen nichts | Unit | nur `ACTIVE`; auch nach `erasureStartedAt`; Zustand in der Transaktion nicht erneut geprüft; Rechtezähler bzw. Mandantensatz ohne Sperre |
| A7 | Intervall 1 s, 300 s, 0 s, 301 s | die letzten beiden `PSEUDONYMIZATION_CONFIGURATION_INVALID`, die bisherige Konfiguration bleibt | Unit | Grenze verschoben |
| A8 | Provider fällt aus | kein Datensatz; der nächste Abgleich erfasst | Unit | Ausnahme von `keys` beendet den Aufruf; Ausfall zählt nicht als bearbeitet (ein leerer Bestand wirkt gleich: Der erfasste Stand wächst nur) |
| A9 | `PSEUDO-E2E-015` ohne Regel und Auswahl, zwei Instanzen, Scanner; Teilfälle: Widerruf, Kompromittierung, S1 als aktiv genannt, Schlüssel mit 64 Bit, S2 fehlt in `keys`, abwechselnde und gleichzeitige Abgleiche, je aktiver, gesperrter und vorgemerkter Mandant | nach `SPEC-242` ohne das Ruhen der Läufe; je Teilfall eine eigene Prüfung | E2E | je Teilfall eine: Formen allein unter S2; Grund vertauscht; Marke bzw. Länge weder in `PseudonymEqualityForms` noch in `ObjectCommandContent` geprüft, jede Stelle allein am Unit-Test; Fehlen nicht geprüft; veraltete Sicht schreibt; gesperrter Mandant übergangen |
| A10 | S1, S2 ohne Marke; B erfasst S2 als aktiven, danach nennt A erstmals S1 | S2 bleibt der erfasste aktive; kein Lauf | Unit | `activatedAt` = Uhrzeit |
| A11 | erster Datensatz mit je einer Marke, mit zweien; `activeKeyId` nennt ihn | kein `activatedAt`; `INTRODUCED` und je Marke ein Ereignis | Unit | `activatedAt` trotz Marke; nur ein Ereignis |
| A12 | einziger `MAC`-Schlüssel vernichtet, `activeKeyId` wirft; daneben `keys` wirft | `DESTROYED` erfasst, Lauf je Attribut mit `destroyedKeyId`; bei `keys` nichts | Unit | Abgleich bricht bei `activeKeyId` ab |
| A13 | Siegelzeile, offen aus slice-409: Sicht führt V2 lesbar, aber nicht aktiv; `keys` nennt zur `keyId` der Zeile einen anderen Zweck; Zeile fehlt | die Zeile bleibt; kein erster Datensatz mit anderem Zweck als `VAULT`; die fehlende Zeile entsteht mit dem aktiven Schlüssel; jede andere Änderung derselben Sicht wird erfasst | Unit | Wechsel auf den jüngsten statt den aktiven; Zweck ungeprüft |
| A14 | `runDue`: Abgleich fällig, daneben Läufe in `PENDING`, auch fremder Mandanten; Abgleich nicht fällig; zweiter Aufruf derselben Instanz, während der erste läuft; Faden während eines Aufrufs am Provider unterbrochen | `WorkResult(1, false)`, dann `WorkResult(0, false)`; der zweite Aufruf bearbeitet nichts; nach dem Unterbrechen folgt kein weiterer Mandant, und der Faden bleibt unterbrochen; Läufe unverändert | Unit | `more` zählt Läufe, die noch niemand ausführt; der Worker dreht leer; Anspruch ohne Wirkung; Unterbrechen verschluckt |
| A15 | Datenbank ohne Lauftabelle nachgerüstet, mit erfasstem Bestand | Schema gleich dem neu erzeugten, samt der nullbaren Spalten `total`, `unreadable` und `cursor`; Bestand und Zeile unverändert | Integration | Spalte `destroyed_key_id` bzw. `unreadable` fehlt im Paar |
| A16 | Start der Komposition mit und ohne Provider; Schlüsselwechsel im laufenden Betrieb | mit Provider erfasst der Worker nach dem Start und nach dem Intervall (gesteuerte Uhr); ohne gibt es weder Abgleich noch Worker | E2E; ohne Schlüsselverwaltung Unit | Worker ruft nicht auf; Abgleich allein beim Start; Komposition gibt den Abstand nicht weiter |
| A17 | `keys` nennt eine Kennung doppelt, einmal mit `destroyedAt`, und eine außerhalb der Form; daneben ein vernichteter `MAC`-Schlüssel; danach ist die Liste richtig | für die doppelte und die ungültige kein Datensatz, kein Ereignis, kein Lauf; der andere vernichtete ist mit Ereignis und Läufen erfasst; der nächste Abgleich holt die Vernichtung der doppelten nach | Unit | erster Eintrag gewinnt; die ganze Liste wird verworfen |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| `SPEC-236` Nr. 4: jede Änderung erkannt; Abgleich nach der Initialisierung und im Abstand | A2, A16 |
| Nr. 4: Operationen mit Formen lesen und erfassen nichts | Probe: A9, der Stand ändert sich allein durch den Abgleich |
| Nr. 4 a): eigene Transaktion je Mandant, Sperre des Mandantensatzes, Zustände | A5, A6; angelegte Läufe ruhen: B9 in [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) |
| Nr. 4 b): was erfasst wird, einmalige Aktivierung, veraltete Sicht, erfasster aktiver Schlüssel | A1, A2, A4, A10 |
| Nr. 4 b) (1) bis (3): Wert von `activatedAt`, erster Datensatz, kein aktiver Schlüssel, übergangene Einträge | A10, A11, A12, A17 |
| Nr. 4 c): genau einmal, Ereignis und Läufe in einer Transaktion, `reasonCode`, kein Schlüsselmaterial | A2, A5 |
| Nr. 4 c), d): Abweisungen des Bestands, Geltungsraum | Probe: `PseudonymSchluesselstandTest`, `PseudonymKeyStoreTest`, gebaut mit slice-318 und slice-409 |
| Nr. 5: `activeKeyId` nicht bestimmbar, gebrauchter Schlüssel fehlt, Aufruf scheitert | A9; je Mutation belegt in [slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md) |
| Nr. 6: Grenzen des Intervalls; `REIDENTIFICATION_GRANT_TTL` | A7; die zweite trägt [slice-279](../done/slice-279-produktive-rueckfuehrung-anbinden.md) |
| Nr. 7 a) bis c): Mutation und Zeile | Ausnahme: gebaut mit slice-317 |
| Nr. 7 d): allein der Abgleich wechselt, Bedingungen, Läufe in derselben Transaktion | A3, A4, A5, A13; Abweisung des Bestands: `PseudonymSiegelTest` |
| Nr. 7 e): Vorrang der wartenden Sperre | Ausnahme: `PSEUDO-E2E-021` ([slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md)); hier ändert sich keine Sperre |
| `SPEC-241` Nr. 2: Felder des Laufs, `PENDING`, `sealKeyId`, `destroyedKeyId`; `total`, `unreadable` und `cursor` bei der Anlage leer | A3, A12, A15 |
| Nr. 2: `total` zählen, `unreadable` und `cursor` fortschreiben | Ausnahme: Träger [slice-740](../open/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) |
| Nr. 2 a): Anlässe; nicht bei der ersten Erfassung | A1, A3 |
| Nr. 2 a): Gruppen, Lease, Quarantäne | Ausnahme: Teil B und C (§1) |
| `SPEC-486` Nr. 1: Abgleich zählt eine Einheit, bleibt im gesperrten Mandanten bearbeitbar; `more` | A6, A14 |
| `SPEC-486` Nr. 4: Szenarien `BGW-SC` | Ausnahme: sie bereiten Läufe vor; Träger [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) |
| `SPEC-495`: 60 s, 1 s bis 300 s | A7, A16 |
| `PSEUDO-E2E-015`: alles außer Regel, Auswahl und dem Ruhen der Läufe | A9, 301 s auch A7 |
| `PSEUDO-E2E-015`: Läufe gesperrter und vorgemerkter Mandanten ruhen | Ausnahme: Hier führt niemand Läufe aus; Träger [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md), B9 |
| `PSEUDO-E2E-015`: Regel `eq` | Ausnahme: Träger [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md), Zelle E11 |
| `PSEUDO-E2E-015`: Gleichheitsauswahl | Ausnahme mit Bedingung nach §1: [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md), wenn er später schließt; sonst Teilfall in A9 |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md), Fitness Function: `make pseudonymization-e2e-*`, Berichtsprüfung, `make security-negative-test`, `make conformance-check` | Ausnahme: Diese Targets gibt es noch nicht; die Fälle liegen in den Stufen oben. Den formalen Nachweis schneidet [slice-463](../open/slice-463-prozess-broker-tresor-und-keycloak-nachweise-zuschneiden.md) zu |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md): Kern IAM-frei (`ARCH-NEG-09`); [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): kein Datenbanktreiber im Kern | `make architecture-check` und `make architecture-fixtures` in `make gates` |
| [ADR-0027](../../adr/0027-pseudonymisierung-im-framework.md): `ARCH-NEG-11`, Zugriff auf Provider und Tresor allein aus `ARC-061`; Abgleich der Verfahren | Review; der Slice führt kein neues Verfahren ein |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): `PERS-CT` | `make contract-test`; der Port der Persistenz ändert sich nicht |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): E2E-031 bis -034 | Ausnahme: anderer Gegenstand |
| [ADR-0060](../../adr/0060-kern-ports-und-transaktionsfuehrung.md): Driving-Port-Szenarien je Umsetzung | [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) |
| DoD Abgleich / Läufe / Komposition | A1, A2, A4 bis A6, A8, A10 bis A13, A17 / A3, A5, A12, A14, A15 / A7, A9, A16 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Freigabe:** Der Nutzer hat den Bau am 2026-12-24 nach Angabe des Koordinators freigegeben, nach bestandener Prüfung;
die Nachschau blockiert den Start nicht. Entschieden ist auch: kein Release zwischen slice-280 und slice-740.

**Start** (`next` → `in-progress`), erfüllt: `SPEC-236` Nr. 4 b) legt auf `main` fest, welchen Wert `activatedAt` trägt
und was der erste Datensatz eines Schlüssels mit Marke festhält, `SPEC-241` Nr. 2 führt `destroyedKeyId`.

**Bindung vor `main`, erfüllt:** `SPEC-241` Nr. 2 legt auf `main` fest, dass `total`, `unreadable` und `cursor` allein
bei `REKEY_VAULT` stehen und bis zur ersten festgeschriebenen Gruppe fehlen; `destroyedKeyId` trägt allein
`PURGE_KEY_FORMS`. Der Abgleich legt den Lauf ohne die drei Felder an, und A3 prüft das.

Die Vorgänger [slice-318](../done/slice-318-schluesselbestand-und-siegelzeile-persistieren.md),
[slice-317](../done/slice-317-pseudonymisierte-objektwerte-produktiv-schreiben.md),
[slice-630](../done/slice-630-gleichheitsformen-je-wert-speichern-und-entfernen.md) und slice-634 liegen in `done/`.
[slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md) und slice-615 sind keine Startbedingung:
Was sie brauchen, trägt nach §1 ein anderer Slice.

**Reihenfolge auf `main`:** slice-735, slice-296, dann dieser. Gemeinsam sind `Basiskomposition.kt`, `soll.tsv` und
`durchstich.md`; der Kern in `blf-security` lässt sich vorher bauen, die Verdrahtung kommt zuletzt. slice-632 geht
möglichst zuerst (`DdlFixtureQuellen.kt`, DDL-Stände), slice-615 gleicht mit dem Zweiten ab.

**Rückführungen**

- `in-progress` → `next` (Zerlegung): Der Abgleich verlangt an einem Port in `blf-api` eine neue oder geänderte
  Operation, einen Typ oder ein Feld. Ein Fehlercode, den die Spezifikation schon festlegt und der im Enum `ErrorCode`
  fehlt, gehört nicht dazu.
- `in-progress` → `open` (blockiert): `SPEC-241` Nr. 2 ändert sich so, dass die Lauftabelle andere
  Felder braucht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Closure- und Lerneintrag-Regeln.

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Offene Risiken werden bei Closure aufgelöst.

- `PSEUDONYMIZATION_CONFIGURATION_INVALID` fehlte im Enum `ErrorCode`. Entschieden: Der Eintrag kommt mit diesem
  Slice, der Portvertrag ändert sich sonst nicht. — **Ausgang:** eingetreten und behoben. Der Eintrag ist gebaut, der
  Signaturstand ändert sich allein um ihn.
- Akzeptiert: Nennt `keys` eine Kennung doppelt oder außerhalb der Form, übergeht der Abgleich sie ohne eigene Meldung;
  eine Vernichtung ist dann erst nach der Korrektur erfasst. Mutationen, die einen pseudonymisierten Wert setzen, enden
  bis dahin mit `PSEUDONYMIZATION_UNAVAILABLE`. — **Ausgang:** weiter offen, wie akzeptiert, ohne Folge-Slice. A17
  belegt, dass der nächste Abgleich nach der Korrektur die Vernichtung nachholt und andere Schlüssel nicht warten.
- Zwischen A und C stehen Läufe in `PENDING`, und ein Betreiber hält den Wechsel für abgeschlossen. — **Ausgang:**
  weiter offen bis [slice-740](../open/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md). Der Satz in
  `docs/user/pseudonymisierung.md` steht: Ein Lauf in `PENDING` erlaubt keine Vernichtung. Ein Release gibt es bis
  dahin nicht (§1).
- Die Lauftabelle trägt Felder für Lease und Versuche, die erst B benutzt; passen sie nicht, braucht B ein weiteres
  Migrationspaar. — **Ausgang:** weiter offen; das trägt
  [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md) §4 als
  Rückführung.
- Bei vielen Anlässen sammeln sich bis C mehrere Läufe je Attribut. Jeder wird später abgearbeitet; der Aufwand ist
  nicht gemessen. — **Ausgang:** weiter offen; das trägt
  [slice-740](../open/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md) §6.
- Der Umfang bleibt groß (17 Zellen). Reicht er für einen Lauf nicht, geht der Worker mit A7, A14 und A16 in einen
  eigenen Slice. — **Ausgang:** entfallen; der Worker ist hier gebaut, kein Teil ist abgespalten.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

**Closure am 2026-12-25.** Das Framework gleicht den Schlüsselbestand je Mandant mit dem Port ab. Jede Änderung ist
genau einmal erfasst, mit Audit-Ereignis, Siegelzeile und den Läufen, die daraus folgen, in einer Transaktion. Die Läufe
bleiben in `PENDING`, bis slice-739 und slice-740 sie ausführen (§1).

- **Auf `main` nach dem Merge (`724ce65de`):** `make test`, `make spec-abdeckung` und `make gates` Exit 0, 2026-12-25.
- **E2E und Matrix:** Beide E2E-Targets liefen gemeinsam für slice-280 und slice-775. Nach `9fe7764c2` ändern sich
  allein Markdown-Dateien außerhalb von `referenzanwendung/`, auch durch den letzten Merge von `main`; sie lösen nach
  `SPEC-542` Anm. 10 Nr. 6 keinen Lauf aus. Die Matrix ist nach diesem Merge neu erzeugt und unverändert.
- **Was hat funktioniert:** Der Teilreview prüfte Abgleich, Läufe und Worker, bevor die Komposition sie band. Seine
  Befunde waren behoben, als die E2E-Fälle entstanden.
- **Was ging anders als geplant:**
  - Der Code hielt an mehreren Stellen, die kein Fall traf: der Filter auf `MAC`, die zweite Prüfung des Mandanten und
    die Sperre des Rechtezählers (Teilreview F-1), danach der Vergleich an der Siegelzeile (Review F-1). Die Fälle kamen
    dazu, der Code dieser Stellen blieb.
  - §3 A5 schrieb dem E2E-Fall eine Mutation zu, die ihn nicht rot macht (Review F-2). Sie steht jetzt beim Unit-Fall.
  - Die Anleitung zur Hintergrundarbeit entstand zugleich in slice-742 und kannte den neuen Worker nicht. Wer ihr
    gefolgt wäre, hätte den Bestand nie abgeglichen (Verifikation V-2). Beispiel und Tabelle nennen ihn jetzt.
- **Review und Verifikation:** [Planreview](../../../reviews/2026-12-24-slice-280-plan-review.md),
  [Teilreview](../../../reviews/2026-12-24-slice-280-teilreview.md),
  [Review zum `reasonCode`](../../../reviews/2026-12-24-slice-280-reasoncode-review.md),
  [Review](../../../reviews/2026-12-25-slice-280-review.md),
  [Verifikation](../../../reviews/2026-12-25-slice-280-verifikation.md) und
  [Nachschau](../../../reviews/2026-12-25-slice-280-775-nachschau.md) frei. F-1 bis F-3 und V-1 bis V-4 sind behoben. Zu
  V-3 liefen die drei Mutationen in einer Wegwerfkopie an `PseudonymSchluesselabgleichDurchstichTest`; jede machte die
  erwarteten Fälle rot.
- **Lerneintrag, benannte Lücke:** Zwei bedingte Schreibungen in derselben Transaktion verdecken einander. Fällt der
  Vergleich an der einen weg, weist die andere den Konflikt ab, und der Fall bleibt grün. Ein Wettlauf belegt nur die
  Schreibung, die in ihm allein verliert.
- **Vorschlag für die Wellen-Closure, nicht eingetragen:** Schreibt eine Transaktion mehrere Zeilen je mit Vergleich,
  nennt §3 je Zeile einen Fall, in dem allein sie verliert. Bringt ein Slice einen Worker, nennt §3 jede Anleitung, die
  alle Worker aufzählt, auch wenn sie noch auf einem anderen Zweig liegt.
- **Verkörpert:** nichts. Die Regel zur tragenden Stelle ohne Fall besteht schon.
- **Beobachtungs-Register:** Beleg zu
  [Tragende Stelle ohne Fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-280.md) (Teilreview F-1,
  Review F-1); neu [Anleitung nach dem Merge
  falsch](../observations/BEO-ALL/anleitung-nach-dem-zusammenfuehren-falsch/evidence/slice-280.md) (V-2).
  `BEO-ALL/eingabepruefung-vor-berechtigung` ohne Beleg: Der Abgleich nimmt keine Eingabe eines Aufrufers. Review F-2,
  F-3, V-1, V-3 und V-4 ohne Eintrag: im Slice behoben.
- **Folge-Slices:**
  - Läufe ausführen:
    [slice-739](../in-progress/slice-739-laeufe-der-pseudonymisierung-ausfuehren-und-suchformen-entfernen.md)
    und [slice-740](../open/slice-740-tresor-auf-den-neuen-schluessel-umstellen.md).
  - Übrige Mandanten bei jedem anderen Fehler (Review F-3) und die Frist in `heldAtCommit` (Nachschau F-1):
    [slice-777](../in-progress/slice-777-gestoerten-mandanten-in-den-uebrigen-laeufen-ueberspringen.md).
  - Aus `PSEUDO-E2E-015` die Gleichheitsauswahl:
    [slice-797](../done/slice-797-objekte-nach-gleichem-wert-auswaehlen.md), er schließt später; die Regel `eq`:
    [slice-636](../open/slice-636-szenarien-zur-gleichheit-pseudonymisierter-werte-in-regeln.md).
- **Drei Paarungen:** Anker entfällt, es ist keine Regel verkörpert. Folge-Slices und Belege im Register liegen vor. Die
  Prüfung der Wellen-Closure steht aus.
- **Risiken aus §6:** eines eingetreten, eines entfallen, vier weiter offen; Ausgänge dort.

### Läufe

| Target | Commit | Exit |
|---|---|---|
| `make e2e-embedded`, vor dem Review | `69bfb73bd` | 0 |
| `make process-proof-check`, `make test`, `make contract-test`, `make integration-test` | `dc8c25af3` | 0 |
| `make gates` | `9fe7764c2` | 0 |
| `make e2e-embedded` | `9fe7764c2` | 0 |
| `make keycloak-e2e-embedded` | `9fe7764c2` | 0 |
| `make test`, `make spec-abdeckung`, nach dem letzten Merge von `main` | `5eaede9e7` | 0 |
| `make gates` auf `main` | `724ce65de` | 0 |

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)); der Slice ändert
`blf-security`, `blf-persistence-postgresql`, `blf-testing` und die Referenzanwendung.

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md). Keine Eingabe eines Aufrufers: `BEO-ALL/eingabepruefung-vor-berechtigung`
trifft erst B.

Alle berührten Sub-Areas GF.
