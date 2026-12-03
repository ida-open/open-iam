# Verifikations-Report: slice-125 Code — 2026-12-03

**Rolle:** Verifier (Modul 11). Frage: Bauen wir es richtig, gegen Plan und DoD. Kein zweites Review, keine Validierung.

**Vorbehalt:** gleiche Maschine, anderer Kontext. Kein Beleg des Bauers und kein Urteil des Reviews ist ungeprüft
übernommen: Die Mutationen sind neu gefahren, der Hash-Vektor gegen den Stand vor dem Diff gerechnet, die Leser der
Kette neu gesucht.

**Stand:** Commit `972b9cbd` auf `origin/main` (Arbeitsbaum `ver125code`, detached, nach dem Lauf entfernt; ein
zweiter auf `04e36b00` für den Vektor, ebenfalls entfernt). **Modell:** claude-sonnet-5-5.

**Gegenstand:** Plan `docs/plan/planning/in-progress/slice-125-eigentumsnachweis-bei-vorhandenem-account.md`;
Code-Commits `239cb870`, `a0ffe3e4`, Nacharbeit `972b9cbd`; Review `docs/reviews/2026-12-03-slice-125-code.md`;
frühere Verifikation und Zweitlesen zu slice-125.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 3 | 2 | 3 |

## Gefahrene Läufe

| Lauf | Ergebnis |
|---|---|
| `bash tools/repo/gradle.sh test` auf `972b9cbd` (Symlink `.harness/state/tools`) | Exit 0; 27 von 30 Einheiten per Stempel übernommen, drei per Stichprobe gefahren; die Stempel passen zum Hash des Baums (nicht von Hand erkennbar) |
| 15 Mutationen am Code, je `gradle.sh test`, danach zurückgesetzt | alle 15 rot, siehe unten |
| Hash-Vektor: Test mit `b39b3cb0…` auf `04e36b00` (Code vor dem Diff) | grün, `failures="0"`; der Vektor von `SecurityTest` ist der Hash vor dem Diff |
| `bash tools/repo/solid-check.sh` | Exit 0, 7 Befunde, 0 FAIL (alle `PASS` mit Ausnahme-Kennung) |
| Zeilen über 120 Zeichen in hinzugefügten Zeilen von `src/main` unter `blf/` und `iam/` | keine |
| `@Suppress`, `@SuppressWarnings` im Diff | keine |
| `git log -1 -- spec/specification.md` | `04e36b00`: die Spezifikation ist durch die Code-Commits nicht verändert |

**Nicht gefahren:** `make gates` als Ganzes (`environment-check` findet `d-check` im Arbeitsbaum nicht; der Lauf von
`gradle.sh test` und `solid-check` deckt die Code-Gates ab), `make architecture-check` und `make architecture-fixtures`
(a-check braucht Docker), alle drei Durchstiche (Docker, Auftrag). Ein Beleg des Bauers für `make gates` oder die
Durchstiche liegt im Repo nicht; Meldungen aus dem Kanal habe ich nicht gelesen.

## Mutationen (neu gefahren)

| # | Mutation | Rot | Soll nach DoD (1) |
|---|---|---|---|
| M1 | `everManaged` aus „geltend“ | genau `SEC-103 (g)` | ja (g) |
| M2 | `account_of` aus „geltend“ | beide Fälle `SEC-103 (d)` | ja (d) |
| M3 | `externalId` aus „geltend“ | `SEC-103 (b)`, (c), Lesarten, Erweiterungsattribut | ja (b) |
| M4 | `stableId` aus „geltend“ | genau `SEC-103 (e)` | ja (e) |
| M5 | immer neu schreiben | (h), (f), (i), `AuditTest`, Lesart state | ja (h) |
| M6 | nie neu schreiben | (b), erster Fall, Lesarten, Atomarität | ja |
| M7 | nach der Nachführung messen | genau `SEC-103 (i)` | ja (i) |
| M8 | `drift` nicht im kanonischen Inhalt | `SecurityTest` | ja |
| M9 | Adapter schreibt Spalte `drift` nicht | `PostgresAuditLogTest` | Review F-2 |
| M10 | `everManaged` nach dem Schreiben nicht gesetzt | (f), (g), `KontoTest`, `FehlerwegeKontoTest` | ja |
| M11 | `stableId` des Paars nicht nachgeführt | genau `SEC-103 (i)` | ja |
| M12 | `account_of` beim Neuschreiben nicht gesetzt | (d), `KontoTest`, `AuditTest` | ja |
| M13 | `externalId()` liest aus dem `account` | erster Fall, Fall 2, (b), Lesart, Erweiterung | Plan §3 Zeile 1 |
| M14 | `accountReplaced` schluckt den Fehler (statt gemeinsamer Transaktion) | genau der Fall „scheitert das Anfügen“ | Review F-1 |
| M15 | Streichung aller Paar-Attribute auch beim geltenden `account` | Fall „geltend behält state“ | Review F-8 |

Die 13 Mutationen aus der Meldung des Bauers sind damit nachvollzogen und um zwei (M13 am Leser, M14 an der
Atomarität) ergänzt. Offene Lücke: `sameStableId` ist nachsichtig, wenn eine Seite keine `stableId` führt
(`account == null || pair == null`); die Spezifikation sagt „wo beide eine führen“, der Code folgt ihr, ein Fall hält
die Nachsicht nicht (eine Mutation „strikt“ bliebe grün, ist aber kein Verstoß gegen die Festlegung).

## Befunde

### V-1 — MEDIUM

- **Klasse:** `dod-sagt-ungebautes-zu`; Grenze ohne Träger und ohne Trigger.
- **Stelle:** Plan §2 DoD (2) „**(b) bis (j)**: … die Bestandsaufnahme stuft ein fremdes Konto nicht `MANAGED` ein (b)
  … ein nicht geltendes `account` lässt das Löschen der Identität nicht zu (j)“; §1 „Zweite Linie — gemindert, mit
  diesem Slice: `SEC-103` (b) bis (g) und (j)“; §6 „zweite Linie … (b) bis (g)“; Roadmap, Zeile `wave-005-iam`
  „Pflichtfall `SEC-103` (b) bis (j)“; gegen §3 „Leser der Kennung ohne Code im Modul (Träger: Entscheidung des
  Planners, siehe Bericht des Implementers) … (b) und (d) sind deshalb nur am Auftrag, (j) gar nicht gehalten“.
- **Befund:** Die DoD sagt zu, was §3 als nicht gebaut führt: die Bestandsaufnahme (`SPEC-363` Nr. 3 und Nr. 7),
  Erstübernahme und Ablösen (`SPEC-365` Nr. 2 d), `SPEC-364` Nr. 2 a)), das Verschwundensein mit `ACCOUNT_MISSING`
  (`SPEC-450` Nr. 2 g)), das Löschen der Identität (`SPEC-125` i)) und den Bestand (`SPEC-225` Nr. 1) gibt es im Repo
  nicht (`git grep serviceExternalIds`, `SPEC-363` in `*.kt`: ohne Treffer). Ein Fall (b) an der Bestandsaufnahme und
  der Fall (j) sind deshalb nicht gebaut; die DoD-Zeile (2) lässt sich nicht abhaken, ohne enger gelesen zu
  werden. §1, §6 und Roadmap nennen drei verschiedene Reichweiten („bis (g) und (j)“, „bis (g)“, „bis (j)“). Der
  „Träger“ in §3 ist ein Verweis auf einen flüchtigen Bericht, kein Anker: Weder §6 noch die Roadmap führt eine Zeile,
  die den Fall (b) an der Bestandsaufnahme, (d) an ihr und (j) an den Bau des jeweiligen Lesers bindet, mit einem
  Trigger („der Slice, der den Leser baut“). Die Roadmap-Zeile führt für `ACCOUNT_MISSING` allein „die Umsetzung ohne
  Identität“; für Bestandsaufnahme, Löschen und Bestand fand ich keine Zeile (`grep` in `roadmap.md`). Der Ausgang
  „gemindert“ (Register `THR-085`: „jede Stelle, die sie braucht, liest die des Paars“) gilt damit für den Auftrag
  gebaut und für die übrigen Leser als Festlegung ohne Code.
- **Zu tun (Planner):** DoD (2) auf den gebauten Umfang kürzen (Auftrag: (b) am Auftrag, (c), (d) am Auftrag, (e) bis
  (i)) und für (b) an der Bestandsaufnahme, (d) an ihr, (j) und die übrigen Leser je Leser einen Ausgang „weiter
  offen“ mit Träger (Slice oder Zeile der Roadmap) und Trigger („Bau des Lesers“) in §6 und Roadmap; §1, §6 und
  Roadmap auf eine Reichweite bringen. Der Code ist nicht der Mangel.
- **Review F-4:** bestätigt, nicht eingearbeitet (Nacharbeit `972b9cbd` ändert allein §3).

### V-2 — MEDIUM

- **Klasse:** Überschneidung mit einem offenen Slice nicht benannt; Grenze der Zusage ohne Träger.
- **Stelle:** `blf/ports/blf-api/…/Audit.kt` · `val drift: Map<String, String> = emptyMap(),`;
  `docs/plan/planning/open/slice-055-audit-ereignis-nach-der-spezifikation.md` (Ziel: `AuditEventDraft` und
  kanonischer Inhalt); Plan §1, §3, §6 nennen `slice-055` nicht.
- **Befund:** slice-125 ändert `AuditEventDraft`, den kanonischen Inhalt (`ChainedAuditWriter.content`) und die
  Speicherform in `blf_audit` — den Gegenstand von `slice-055`. Beide Pläne schweigen über den anderen (`grep drift` in
  `slice-055`: kein Treffer; `grep slice-055` im Plan 125: kein Treffer). Zugleich legt `drift` als
  `Map<String, String>` die Typen fest, die `SPEC-123` g) für `count` (Zahl) und `found` (Wahrheitswert) anders führt;
  gebaut ist allein `ACCOUNT_REPLACED` (drei Zeichenketten), `OUTSIDE_MAPPING` und `ACCOUNT_MISSING` gehen mit
  Zeichenketten in den Hash, wenn sie kommen, abweichend von Manipulationserkennung a) (3). Das ist weder in §3 noch
  in §6 eine Grenze mit Träger. Rückwärtskompatibilität ist belegt (Vektor, V-Lauf oben): alte Ketten ändern sich
  nicht; die Gefahr liegt im Merge mit `slice-055` und im Typ.
- **Zu tun (Planner):** in `slice-055` §1 die Vorarbeit durch `slice-125` (Feld, Hash-Bedingung „nur wo nicht leer“,
  Spalte, vier Leser) und die offene Typfrage `count`/`found` aufnehmen, in slice-125 §6 die Typgrenze mit Träger
  `slice-055` und Trigger „Start von `slice-055` oder erster Bau von `OUTSIDE_MAPPING`/`ACCOUNT_MISSING`“ führen.
- **Review F-6:** bestätigt, nicht eingearbeitet.

### V-3 — MEDIUM

- **Klasse:** Beleg fehlt;
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a; Verifier-only.
- **Stelle:** `referenzanwendung/src/durchstich/…/KetteMitDriftTest.kt`, `DurchstichTest.kt`, `GanzerWegTest.kt`,
  `NeuberechnungTest.kt`, `…/messung/Pruefung.kt`, `schema/durchstich.sql` (`ALTER TABLE iam_target_pair ADD COLUMN IF
  NOT EXISTS stable_id`, `blf_audit.drift`).
- **Befund:** Der Slice ändert Code in `referenzanwendung` und das Schema; verlangt ist der Beleg der drei Targets
  (`make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`, Exit 0) auf dem verifizierten Stand.
  Im Repo liegt keiner, und ich fahre keinen (Docker nicht erlaubt). Damit sind ungeprüft: der Fall
  `KetteMitDriftTest` (Kette mit `ACCOUNT_REPLACED`, `UPDATE blf_audit SET drift`), die Lesart `drift` in vier Lesern
  der Kette (Review F-3, im Code gelesen: alle vier lesen `drift`, `git grep "FROM blf_audit"` zeigt keinen weiteren
  nachrechnenden Leser), das `ALTER` für eine bestehende Tabelle (F-10) und das Schreiben des Paars mit `stable_id`
  gegen PostgreSQL. DoD-Zeile und Closure-Trigger sind offen (Haken fehlen), der Stand ist also stimmig; die Closure
  bleibt gesperrt, bis die Belege auf einem Commit des Hauptzweigs stehen (AGENTS §6).
- **Zu tun:** drei Läufe auf dem Stand der Closure; `make gates` auf demselben Stand (nicht von mir gefahren).

### V-4 — LOW

- **Stelle:** `OrderWriter.accountReplaced` (`drift` ohne `accountRef`); `SPEC-123` g) „`accountRef` der Suchwert der
  `externalId` des Paars“.
- **Befund:** Das Ereignis trägt `accountRef` nie. Die Spezifikation lässt es fehlen, wenn `LookupKeyProvider` nicht
  verfügbar ist; das Modul bildet nie einen Suchwert (KDoc und §3 sagen es). Als Grenze mit Träger steht es nicht in §6.
- **Zu tun:** §6 oder Roadmap: Ausgang „weiter offen“ (Träger: der Slice, der den Suchwert im Modul bildet).

### V-5 — LOW

- **Stelle:** `KontoEigentumTest`: (g) ohne Nachweis der Anlage (`SEC-103` (g): „ein Nachweis der Anlage des Paars nennt
  die vorab gewählte Kennung `X3`“); (b) ohne `serviceAccount` wahr; (d) „viewer durch editor ersetzen“ statt der
  Aufbauten des Registers.
- **Befund:** Der Aufbau des Pflichtfalls ist enger als `SEC-103`; die Abweichungen stehen weder im Plan (§3 nennt
  allein
  die Leser) noch im Test-KDoc vollständig. (g) belegt „das Paar führt die Kennung, das `account` wird ersetzt“, nicht
  „verwaltet durch den Nachweis“ (`SPEC-365` Nr. 3 b)). Review F-11, nicht eingearbeitet.

### V-6 — INFO

- **Stelle:** `Accounts.verified`: `if (externalId == pair.externalId) pair else pair.copy(…, stableId = …)`.
- **Befund:** Bei gleicher `externalId` und fehlender `stableId` am Paar übernimmt das Paar eine später gemeldete
  `stableId` nicht; der Schutz (e) setzt voraus, dass das Paar sie beim ersten `VERIFIED` des Objekts bekam. Das folgt
  dem Wortlaut von `SPEC-451` Nr. 4 („anderes Zielobjekt“) und ist hier nur festgehalten.

### V-7 — INFO

- **Stelle:** neue Testdateien (`KontoEigentumTest`, `SecurityTest`, `PostgresAuditLogTest`, `KetteMitDriftTest`) und
  `Pruefung.kt`.
- **Befund:** Mehrere hinzugefügte Kotlin-Zeilen liegen über 120 Zeichen, alle in `src/test`, `src/durchstich`,
  `src/messung`;
  die Regel (`implement-slice` Nr. 14) gilt für `src/main` unter `blf/` und `iam/`: dort keine. `durchstich.sql` Zeile
  290 hat die Länge, die ihre Nachbarn haben (kein Gate).

### V-8 — INFO

- **Stelle:** Plan §3 gegen Diff.
- **Befund:** Der Diff bleibt in §3: `Accounts`, `OrderProcessor`, `OrderWriter`, `ProvisioningOrder`, `ObservedObject`,
  `AuditEventDraft`, `ChainedAuditWriter`, `PostgresStores`, `durchstich.sql`, die Tests und `Doubles`. Die neue Datei
  `Kette.kt` (Hilfsfunktion `driftFelder` der Durchstich-Tests) steht dort nicht ausdrücklich; die Zeile zu
  `KetteMitDriftTest` und den Lesern deckt sie dem Sinn nach. `spec/` ist unverändert (`04e36b00`), der Plan-Kopf
  nennt alle berührten Stellen (`SPEC-123` g), `SPEC-125` i), `SPEC-225` Nr. 1 u. a.). `docs/user/ziele-und-quellen.md`
  bleibt ungeändert, wie §3 sagt.

## Review-Befunde (`2026-12-03-slice-125-code.md`)

| F | Stand | Beleg |
|---|---|---|
| F-1 Atomarität | bestätigt eingearbeitet | Fall „scheitert das Anfügen von ACCOUNT_REPLACED“; M14 färbt genau ihn rot |
| F-2 Adapter schreibt `drift` | bestätigt eingearbeitet | `PostgresAuditLogTest`; M9 rot; Durchstich-Hälfte ungefahren (V-3) |
| F-3 Leser der Kette | bestätigt eingearbeitet (im Code) | `DurchstichTest`, `NeuberechnungTest`, `GanzerWegTest`, `Pruefung.kt` lesen `drift`; Lauf offen (V-3) |
| F-4 DoD weiter als gebaut | **nicht eingearbeitet** | V-1 |
| F-5 `VERIFIED` ohne `externalId` | bestätigt eingearbeitet | Fälle „ohne externalId …“ (Paar, beide fehlen); M3 rot |
| F-6 Überschneidung `slice-055`, Typ | **nicht eingearbeitet** | V-2 |
| F-7 fester Vektor | bestätigt | Vektor `b39b3cb0…` gegen `04e36b00` gerechnet: gleich |
| F-8 Streichung beim geltenden Konto | bestätigt eingearbeitet | Fall „geltend behält state“; M15 rot |
| F-9 Paar fehlt | bestätigt eingearbeitet | Fall „fehlt das Paar bei VERIFIED“ |
| F-10 `stable_id` per `ALTER` | bestätigt eingearbeitet | `durchstich.sql`, Zeile `ALTER TABLE iam_target_pair …`; Lauf offen (V-3) |
| F-11 Aufbau des Pflichtfalls | nicht eingearbeitet | V-5 |

## DoD, Zeile für Zeile

| DoD | Stand |
|---|---|
| (1) Schutz nach der Festlegung: Paar führt Kennung, „geltend“ mit vier Bedingungen, Neuschreibung; Fall und Mutation je Zusage | **gebaut und belegt** (M1 bis M7, M11, M13) |
| (2) Grenzen und Leser (b) bis (j) | **teilweise:** (b) und (d) am Auftrag, (c), (e), (f), (h), (i) gebaut; (b) und (d) an der Bestandsaufnahme, (j) nicht — V-1 |
| (3) Bedrohungsregister (`[x]`) | nicht neu geprüft; Zeilen `THR-085`/`SEC-103` stehen (`spec/specification.md`), frühere Verifikation hat sie geöffnet |
| `make gates` | von mir nicht gefahren; kein Beleg im Repo |
| drei Durchstiche | nicht gefahren, kein Beleg — V-3 |
| Review, Closure-Notiz, §6 mit Ausgängen | Review liegt vor; Closure-Notiz offen; §6 trägt nicht für alle Leser — V-1, V-2 |

## Hard Rules und Architektur

- `AGENTS.md` §3.2: keine Suppression im Diff. §3.7: Kommentare in `Accounts`, `OrderWriter`, `Audit.kt` im Indikativ,
  ohne Abwägung. §3.8: Stempel folgen dem Lauf (27 von 30 per Hash übernommen, kein Widerspruch).
- Schichtung ([ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md)):
  `Audit.kt` in `blf-api`, Hash in `blf-security`, Spalte im Adapter,
  Fachlogik in
  `open-iam-provisioning`; `make architecture-check` nicht gefahren (Docker), `solid-check` grün.
- Hash-Kompatibilität: `drift` geht nur ein, wo es nicht leer ist; Vektor gegen den Stand vor dem Diff gleich — alte
  Ketten bleiben nachrechenbar.

## Verdikt

Der Code folgt der Festlegung und ist an Fall und Mutation belegt; kein HIGH. Die Closure bleibt blockiert durch V-1
(DoD sagt Leser ohne Code zu, ohne Träger und Trigger), V-2 (Überschneidung mit `slice-055` nicht benannt) und V-3
(Belege von `make gates` und den drei Durchstichen fehlen). V-1 und V-2 sind Änderungen am Plan, nicht am Code.

**Übergabe:** V-1, V-2, V-4 an den Planner; V-3 und V-5 an den Implementer.
