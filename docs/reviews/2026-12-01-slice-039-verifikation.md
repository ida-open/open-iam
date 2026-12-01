# Verifikation slice-039: Identität anlegen und ändern bis zur Datenbank — 2026-12-01

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3) und die
Spezifikation, nicht gegen den Diff; das hat das Review getan.

**Gegenstand:** Commits `8b84404` bis `c0cfccd` (Welle `wave-010-durchstich`), Stand `c0cfccd`, Arbeitsbaum
`verif-039`. Eine Implementer-Datei liegt nicht vor; die Behauptung ist die DoD selbst und die Commit-Folge.

**Modell:** claude-opus-5-5 · **Datum:** 2026-12-01 · ohne Anteil an Code, Review oder ADR.

**Eingang:**

- Slice-Plan `docs/plan/planning/in-progress/slice-039-identitaet-bis-zur-datenbank.md` (§1, §2, §3, §6)
- Reviews [2026-12-01-slice-039.md](2026-12-01-slice-039.md) und
  [2026-12-01-slice-039-nachschau.md](2026-12-01-slice-039-nachschau.md)
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) (dort e)),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)
- `SPEC-042` h), `SPEC-107`, `SPEC-110`, `SPEC-123` e) und f), `SPEC-253` Nr. 2, `SPEC-262`, `SPEC-279` Nr. 2 e),
  `SPEC-283`, `SPEC-338` Nr. 1 und 2, `SPEC-382` Nr. 1 b), `SPEC-440` Nr. 5, `SPEC-441`, `SPEC-442`
- [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) (Proposed); erprobt nach §3:
  [ADR-0002](../plan/adr/0002-code-first-objektmodell.md), [ADR-0006](../plan/adr/0006-transaktionale-outbox.md),
  [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md),
  [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md),
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md),
  [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md); Accepted:
  [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md),
  [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)
- `AGENTS.md` §3

## Urteil

**Die drei Liefer-Punkte der DoD und `make gates` sind bestätigt, jeder kritische Punkt mit eigenem Rot-Beleg.**
N1 und N2 der Nachschau sind behoben, wie der Auftrag sie fasst. Die Zusage hinter N1 hält aber nicht ganz: Ein
Ereignis `REJECTED` (und jedes andere) übernimmt die `correlationId` des Aufrufers ohne Formprüfung (V-1, MEDIUM).
Vor der Closure braucht V-1 einen Ausgang, entweder Korrektur oder Benennung in §3 mit Folge-Slice. Die übrigen
Befunde sind LOW und INFO.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| Modulzuschnitt: `blf-api`, `open-iam-api` in `ports/`; drei IAM-Ports in `open-iam-api`; `open-iam-domain` innen allein `blf-model`, `blf-api`; Spezifikation und Sicht nachgezogen | bestätigt | `settings.gradle.kts` (`blf/ports`, `iam/ports`, `iam/domain`); `8b84404` drei Umbenennungen R100; `iam/domain/open-iam-domain/build.gradle.kts` allein `api(project(":blf-model"))`, `api(project(":blf-api"))`; die IAM-Adapter hängen allein an `open-iam-api`, die Quellen zusätzlich an `blf-api`; Spec Z. 6629, 6662–6668 (`SPEC-279` Nr. 2 e)), 8858–8859 (`SPEC-110`), 10136, 10804, 15212; Sicht Z. 207, 261, 487–488. Code der drei Ports gibt es nicht, wie §3 Block 1 sagt (kein `.kt` unter `iam/ports/`) |
| Anlegen und Ändern gegen PostgreSQL: Objekt, Kettenglied, Outbox in einer Transaktion mit Policy-Entscheidung; ein Fehler hinterlässt nichts; Nachweis über ein `make`-Target | bestätigt (Grenze siehe V-1) | `ObjectComponent.kt` Z. 69–111: `authorize`, Schreiben, `write` (Outbox Z. 188, Mitschreibende Z. 205, Audit zuletzt Z. 206) in einem `unitOfWork.execute`; `make durchstich` 7/7 grün (Tabelle Sensoren); Rot-Belege D2 und D3 |
| Zweiter Mandant liest und ändert nichts, durch Test belegt | bestätigt | `DurchstichTest.kt` Z. 177–204 (`get` und `update` aus fremdem Mandanten `OBJECT_NOT_FOUND`, Zeile unverändert) und Z. 206–224 (Adapter `update` ohne vorheriges Lesen); Rot-Beleg D1 |
| `make gates` grün | bestätigt | Exit 0, Tabelle Sensoren |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt bis `62489b2` | Report und Nachschau liegen vor, andere Läufe als der Implementer. `c0cfccd` hat keinen Report (V-4) |
| Doku-Update, falls ein öffentlicher Vertrag berührt ist | bestätigt | `docs/developer/bauen-und-testen.md` (Verzeichnisse, Targets, Durchstich); `harness/README.md` §Sensors mit `make compose-pin-check` und §Werkzeuge mit `make durchstich` |
| Closure-Notiz mit Lerneintrag | offen bis Closure | §7 „Offen.“ |
| Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | offen bis Closure | — |
| Jedes Risiko aus §6 mit Ausgang | offen bis Closure | vier Risiken, je „Ausgang: bei Closure“ |
| Drei Paarungen | offen bis Closure der Welle | — |

## Rot-Belege (bewusstes Brechen)

Jede Mutation vorübergehend, danach mit `git checkout --` zurückgesetzt; `git diff` war danach leer.

| ID | Mutation | Sensor | Ergebnis |
|---|---|---|---|
| D1 | `PostgresStores.kt` Z. 67: `WHERE (tenant_id = ? OR true) AND id = ?` in `find` | `make durchstich` | Exit 2; 7 Tests, 1 rot: „ein zweiter Mandant kann die Identitaet weder lesen noch aendern“ — „Expected BlfException to be thrown, but nothing was thrown“ |
| D2 | `PostgresUnitOfWork.kt` Z. 39: `it.commit()` statt `rollback(it)` bei einer Ausnahme aus `work` | `make durchstich` | Exit 2; 1 rot: „ein Fehler nach dem Schreiben hinterlaesst nichts …“ — „obj_identity ==> expected: <0> but was: <1>“ |
| D3 | `ObjectComponent.kt` Z. 73 auskommentiert (`authorize` bei `create`) | `make durchstich` | Exit 2; 1 rot: derselbe Fall — „Expected BlfException to be thrown“ (keine `ACCESS_DENIED`) |
| M-N1 | `ObjectComponent.kt` Z. 141: Formprüfung von `typeId` und `attributeId` abgeschaltet | `make test` | Exit 2; `blf-engine`, 15 Tests, 1 rot: „typeId und attributeId ausserhalb der Form …“ — „expected: <0> but was: <9>“ (Zugriffe auf `UnitOfWork`) |
| M-N2 | `DefaultAuthorizationStep.kt` Z. 69: `decision.code ?: POLICY_UNAVAILABLE` (jeder Code geht durch) | `make test` | Exit 2; `blf-security`, 6 Tests, 1 rot: erwartet `[POLICY_LIMIT_EXCEEDED, POLICY_UNAVAILABLE, POLICY_UNAVAILABLE, POLICY_UNAVAILABLE]`, war `[POLICY_LIMIT_EXCEEDED, OBJECT_NOT_FOUND, ACCESS_DENIED, POLICY_UNAVAILABLE]` |

Alle fünf werden aus dem behaupteten Grund rot, nicht irgendwie.

## N1 und N2 der Nachschau, eigene Proben

Probe-Tests vorübergehend in `blf-engine` und `blf-security` angelegt, mit `make test` gefahren (Exit 0), Ausgabe aus
den Testberichten gelesen, danach gelöscht.

**N1 (Formprüfung vor jedem Zugriff, kein `REJECTED` mit freiem Inhalt) — für `typeId` und `attributeId` bestätigt:**

| Eingabe | Code | Zugriffe `UnitOfWork` | Ereignis |
|---|---|---|---|
| `typeId` 40 × `a` (Form gültig, Typ unbekannt) | `SCHEMA_VALIDATION_FAILED` | 2 | `REJECTED`, `typeId` der Kennung — zulässig nach `SPEC-123` e) |
| `typeId` 41 × `a`, `Identity`, `1dentity`, `identität`, `identity` + Zeilenende, `identi-ty`, leer, `_identity` | `SCHEMA_VALIDATION_FAILED` | 0 | keines |
| `update` mit Attribut `e-mail` | `SCHEMA_VALIDATION_FAILED` | 0 | keines |
| `update` mit Attribut `kontostand` (Form gültig, unbekannt) | `SCHEMA_VALIDATION_FAILED` | 2 | `REJECTED`, `objectRef` mit `typeId` und Objektkennung; weder Attributkennung noch Wert |
| unbekannter Typ, `correlationId` = `Ada Lovelace <ada@example.org>` | `SCHEMA_VALIDATION_FAILED` | 2 | `REJECTED` mit dieser `correlationId` wortgleich (V-1) |
| unbekannter Typ, `correlationId` mit 100 000 Zeichen | `SCHEMA_VALIDATION_FAILED` | 2 | `REJECTED` mit 100 000 Zeichen (V-1) |
| gelungene Anlage, `correlationId` = Name und E-Mail | — | 1 | `EXECUTED` mit dieser `correlationId`; Outbox-Body enthält sie (V-1) |

**N2 (FAILED-Codes) — bestätigt:** Von den zehn Werten von `ErrorCode` gehen bei `FAILED` allein
`POLICY_UNAVAILABLE` und `POLICY_LIMIT_EXCEEDED` unverändert durch; `FAILED` ohne Code wird `POLICY_UNAVAILABLE`,
`HIDE` und `FAILED` bei `object.update` werden `POLICY_UNAVAILABLE`, `DENY` wird `ACCESS_DENIED`. Rand: eine Umsetzung,
die `null` liefert, endet in `NullPointerException` (V-3).

## Befunde

| ID | Schwere | Befund | Quelle | Pfad | Fehlerbild |
|---|---|---|---|---|---|
| V-1 | MEDIUM | Die `correlationId` des Sicherheitskontexts wird an den Objektports nicht auf ihre Form geprüft. Sie geht wortgleich in jedes Audit-Ereignis (`REJECTED` wie `EXECUTED`) und in den Body der Outbox; die Spalte `correlation_id` ist `text` ohne Länge. Plan §3 nennt die Prüfung nicht unter „benannt statt gebaut“. Damit hält die Korrektur zu N1 ihre Zusage „in ein Ereignis gelangt allein eine Kennung“ nur für `typeId` und `attributeId`. | `SPEC-042` h) (Prüfung an jedem Driving Port vor jedem Zugriff, ohne Audit; Spalte `max_length` 128), `SPEC-123` f), `SPEC-440` Nr. 5; [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) | `blf/core/blf-engine/src/main/kotlin/io/github/pt9912/openiam/blf/engine/ObjectComponent.kt` · `checkForm` Z. 130–145 (prüft `correlationId` nicht), Z. 217 und 273; `referenzanwendung/src/main/resources/schema/durchstich.sql` Z. 63 | Ein Aufrufer setzt Name und E-Mail-Adresse oder Megabytes in die Korrelationskennung. Beides steht danach in der unveränderlichen Kette (`SPEC-123` d)), auch bei einer abgewiesenen Anfrage. Die Grant-Policy der Basiskomposition fängt das nicht ab, sie bewertet die Kennung nicht. Probe oben |
| V-2 | LOW | „Übrige Ablehnungen protokolliert das Log ohne sensitive Payload“ — auf dem Weg entsteht kein Log (`ACCESS_DENIED`, Versionskonflikt, Pflichtattribut, Werttyp), auch nicht der Code bei `PERSISTENCE_UNAVAILABLE` nach gescheitertem Ereignis. Weder gebaut noch in §3 benannt; die Nachschau hat die Frage an den Verifier gegeben. | `SPEC-123` e) letzter Halbsatz, `SPEC-442` Nr. 3, `SPEC-128` | `ObjectComponent.kt` · `transaction` Z. 230–238; kein Logger in `blf/`, `iam/`, `referenzanwendung/` | Plan-Liste „benannt statt gebaut“ unvollständig (gleiche Klasse wie F-9) |
| V-3 | LOW | Liefert eine Umsetzung von `PolicyPort` `null` (Java oder Proxy), endet `authorize` mit `NullPointerException` statt `POLICY_UNAVAILABLE`. Die Transaktion rollt zurück, der Aufrufer bekommt keinen Code der Fehlerliste. | `SPEC-382` Nr. 1 b) („unvollständige oder unbekannte Antwort“) | `blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/DefaultAuthorizationStep.kt` Z. 58–67 | Fail-closed, aber mit falschem Fehlerbild; Probe mit `java.lang.reflect.Proxy` |
| V-4 | LOW | `c0cfccd` (Korrektur N1, N2) hat keinen Review-Report; Report und Nachschau decken den Stand bis `62489b2`. Die Mutationen oben belegen die Tests der Korrektur, ein Review ersetzen sie nicht. | DoD §2 „Review durchgeführt“; Baseline-Regelwerk `modul-11-verification.md` | `docs/reviews/` | Ob eine Nachschau der Korrektur nötig ist, entscheidet der Planner vor der Closure |
| V-5 | INFO | Der erste Lauf von `make durchstich` endete hier mit Exit 2: „No cached version of org.postgresql:postgresql:42.7.7 available for offline mode“. Der Werkzeug-Cache dieses Rechners war älter als `d8c900d`. Nach `make build-fetch` (Exit 0, Treiber im Cache) ist er grün. Die Entwicklerdoku nennt diesen Schritt nach geänderten Abhängigkeiten (Z. 33); die Korrektur zu F-3 ist damit bestätigt. | [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) | `tools/repo/gradle.sh` · `fetch)` | Die Meldung von Gradle nennt `make build-fetch` nicht |
| V-6 | INFO | `make doc-immutable` und `make doc-commits` laufen in einem `git worktree` nicht: „kein lesbares git-Repository … `.git/config`: not a directory“ (Exit 2). Immutabilität und Kennungen habe ich von Hand geprüft (Entscheidungs-Konformität). | — | `d-check.mk` Z. 53, 57 | Werkzeuggrenze dieses Arbeitsorts, kein Befund am Slice |

Offen aus dem Review und nicht Gegenstand dieser Verifikation: F-7 liegt bei `slice-004` und ist Folgepflicht in
[ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md). F-10 und F-13 sind an Planner bzw. die Bestätigung
von [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md) übergeben, N3 an den Architect.

## Plan gegen Code

| Plan §3 | Code | Stand |
|---|---|---|
| Block 1 Zuschnitt | wie geplant; Code der drei IAM-Ports entsteht nicht | konform |
| `blf-api`: Ports und Verträge des Wegs, `TenantRegistry` mit `find` und `insert`, `RecordStore` mit `insert` | `Objects.kt`, `Persistence.kt`, `Audit.kt`, `Authorization.kt`, `Catalog.kt`, `Context.kt`: genau diese Operationen, keine weitere | konform (F-9 nachgezogen) |
| `blf-engine`: Teilmenge `SPEC-440` Nr. 5, Wiederholung bei `CONFLICT`, `REJECTED` in eigener Transaktion | `ObjectComponent.kt` Z. 69–123, 230–252 | konform; Form der Anfrage ohne `correlationId` (V-1) |
| `blf-security`: `HIDE` allein bei `attribute.read`, Kette nach `SPEC-249` | `DefaultAuthorizationStep.kt`, `ChainedAuditWriter.kt` | konform (V-3 am Rand) |
| `blf-policy`, `blf-catalog` | `GrantPolicy.kt` (Deny-by-default), `StaticCatalog.kt` | konform |
| `open-iam-domain` Datensatz und Anfangszustand; `open-iam-identity` schreibt als `MutationParticipant`, reicht Attribute durch | `IdentityLifecycle.kt` (`PERSON`, `ACTIVE`), `IdentityLifecycleRecorder.kt` (nur Anlage von `identity`); Spec Z. 8859 führt das Ergebnis der Klärung | konform |
| Persistenzadapter, Mandant in jeder Abfrage; Schema als Datei der Referenzanwendung | `PostgresStores.kt` (jede Abfrage mit `tenant_id`), `durchstich.sql` | konform (F-13 übergeben) |
| `referenzanwendung/`, `make durchstich`, `make compose-pin-check` | `Basiskomposition.kt`, `compose.yaml` (Digest, `127.0.0.1`), `durchstich.sh` (Projektname je Lauf), `repo.mk` | konform |
| Tests ohne Datenbank in `make test`, Gut-, Fehler-, Mandantenfall in `make durchstich` | `ObjectComponentTest.kt`, `SecurityTest.kt`, `DurchstichTest.kt` | konform |
| „Benannt statt gebaut“ | `CommandLedger`, Zähler und Sperren, Relationen, Regeln, Pseudonymisierung, Eindeutigkeit, Schema-Ableitung, Migration, Modelle, Annotation, `SPEC-346`, Systemrollen, `CauseSet` — keines gebaut | konform, aber unvollständig: Formprüfung der `correlationId` (V-1) und Log der übrigen Ablehnungen (V-2) fehlen in der Liste |

Jede Abweichung, die das Review fand (F-9), ist in §3 nachgezogen. Neu ohne Nachzug sind V-1 und V-2.

## Entscheidungs-Konformität

| Entscheidung bzw. Regel | Ergebnis |
|---|---|
| [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 1 (Ports allein in Port-Modulen) | gehalten: Außerhalb von `blf/ports/` und `iam/ports/` deklariert kein Modul eine Schnittstelle (Suche nach `interface` und `abstract class`) |
| [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 2 (`open-iam-domain` → allein `blf-model`, `blf-api`; kein Port, kein Anwendungsfall) | gehalten; `IdentityLifecycle.kt` ist Datensatz und Anfangszustand, Schreiben in `open-iam-identity` |
| [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) Nr. 4 (Adapter an `open-iam-api`) | gehalten: 12 Connectoren an `open-iam-api`, 2 Quellen zusätzlich an `blf-api` |
| [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md), [ADR-0006](../plan/adr/0006-transaktionale-outbox.md), [ADR-0022](../plan/adr/0022-mandantenfaehigkeit-gemeinsame-tabellen.md), [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md), [ADR-0043](../plan/adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md), [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md) (Proposed, erprobt) | an den berührten Stellen ohne Widerspruch: Transaktionsskript im Kern, Outbox in der Transaktion, `tenant_id` in jeder Zeile und Abfrage, Kette je Mandant mit gesperrtem Kopf, Policy im Prozess mit Deny-by-default; Abweichung F-13 übergeben |
| [ADR-0002](../plan/adr/0002-code-first-objektmodell.md), [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md) (Proposed) | berührt allein im Rahmen der Grenzen in §3 (Typ als Snapshot der Komposition statt Annotation, von Hand geschriebenes Schema); kein Widerspruch |
| Accepted [ADR-0001](../plan/adr/0001-hexagonale-kotlin-module.md), [ADR-0008](../plan/adr/0008-generischer-framework-kern.md), [ADR-0063](../plan/adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) | nicht verletzt: Kern ohne IAM- und Adapterkante; Compose-Image per Digest, `make compose-pin-check` in `make gates` |
| `AGENTS.md` §3.2 Suppression | gehalten: kein `@Suppress`/`@SuppressWarnings` in `blf/`, `iam/`, `referenzanwendung/` |
| §3.3 `git mv` | gehalten: `8b84404` drei Umbenennungen R100, kein Inhalt |
| §3.4 Sicht ohne ADR, Slice, Welle | gehalten (Doku-Gate `spec-straten` grün) |
| §3.5 Accepted-ADRs | gehalten: geändert sind allein [ADR-0018](../plan/adr/0018-provisionierungsziele-connector-vertrag.md) und [ADR-0051](../plan/adr/0051-fuehrende-quellen-und-bestandsaufnahme.md), vor und nach der Änderung `Proposed` (`git show 8b84404:…`), dazu neu [ADR-0067](../plan/adr/0067-port-module-und-domain-modelle.md) |
| §3.1 gepinnte Werkzeuge, §3.6 Gates | gehalten: neue Skripte bestehen `make environment-check-repo`; keine Schwelle gesenkt |
| Kennungen in Commits | gehalten: jeder Commit nennt `slice-039`, die Inhalts-Commits zusätzlich eine `LH-*`- oder `ADR-*`-Kennung (von Hand, V-6) |

## Sensoren

Alle Läufe im Arbeitsbaum `verif-039`; Gradle begrenzt mit `taskset -c 4-7`. Die Container von Docker Compose
begrenzt `taskset` nicht, denn sie startet der Docker-Daemon.

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `taskset -c 4-7 make gates` (Stand `c0cfccd`, sauber) | 0 | `environment-check: grün — 5/5` und `15/15`; `baseline-verify: v7.0.0 OK — 55 Dateien`; `d-check: 258 Datei(en) geprüft, 0 Befund(e)`; `BUILD SUCCESSFUL`, 82 Tasks ausgeführt, darunter `:referenzanwendung:compileDurchstichKotlin`; `compose-pin-check: 5 Image-Zeile(n) geprueft` |
| `taskset -c 4-7 make durchstich` (erster Lauf) | 2 | `Could not resolve org.postgresql:postgresql:42.7.7` … `No cached version … offline mode` (V-5) |
| `taskset -c 4-7 make build-fetch` | 0 | `BUILD SUCCESSFUL`; Treiber danach im Gradle-Cache |
| `taskset -c 4-7 make durchstich` | 0 | Container `healthy`; `:referenzanwendung:durchstichTest`, `tests="7" skipped="0" failures="0" errors="0"` |
| `taskset -c 4-7 make test` mit Probe-Tests | 0 | Ausgaben der Proben oben |
| D1, D2, D3 mit `make durchstich`; M-N1, M-N2 mit `make test` | je 2 | Tabelle Rot-Belege |
| `make doc-immutable` bzw. `make doc-commits` `RANGE=8b84404^..c0cfccd` | 2 | `kein lesbares git-Repository` (V-6) |
| `taskset -c 4-7 make docs-check` mit diesem Bericht | 0 | `d-check: 259 Datei(en) geprüft, 0 Befund(e)` |
| `taskset -c 4-7 make gates` mit diesem Bericht, Mutationen zurückgesetzt | 0 | `d-check: 259 Datei(en) geprüft, 0 Befund(e)`; `BUILD SUCCESSFUL`; `compose-pin-check: 5 Image-Zeile(n) geprueft` |

## Nicht geprüft

- Lauf auf JDK 25 außerhalb dessen, was `make test` als `testJdk25` fährt; `make durchstich` läuft allein auf der
  Standard-JDK.
- `make durchstich` parallel aus zwei Klonen (Zusage von `durchstich.sh`).
- Herkunft der Prüfsummen von `postgresql` 42.7.7 und `checker-qual` 3.49.3 (Risiko §6 Nr. 3, Ausgang bei Closure).
- Ein Fehler zwischen dem Schreiben des Kettenglieds und dem Commit: Der Fehlerfall des Durchstichs scheitert vor dem
  Audit. Die Rücknahme gilt aber für jede Ausnahme aus `work` (`PostgresUnitOfWork.kt` Z. 38–40), und D2 zeigt, dass
  der Test auf eine fehlende Rücknahme reagiert.
- Inhalt und Form des kanonischen Hashes der Kette (F-10, Spec-Lücke) und `SPEC-249` über das hinaus, was
  `DurchstichTest.chain` nachrechnet.
- Ob die Formprüfung der `correlationId` nach `SPEC-042` h) in den Kern oder in einen Driving Adapter gehört. Die
  Spezifikation sagt „an einem Driving Port“, und auch ein unmittelbarer Aufruf des Kerns ist ein solcher
  (`SPEC-042` d)). Driving Adapter gibt es auf dem Weg nicht.

## Übergabe

An den Planner: V-1 braucht vor der Closure einen Ausgang, Korrektur im Slice oder Benennung in §3 mit Folge-Slice.
V-2 gehört in die Liste „benannt statt gebaut“ oder wird gebaut. Über V-4 entscheidet der Planner. Die
Closure-Pflichten in §2 sind offen bis Closure.

## Nachtrag (517242e)

**Gegenstand:** `517242e` („Befunde V-1 bis V-3 der Verifikation“), geprüft auf dem Zweig `verif-039-nachtrag`, Stand
`origin/main` `8a3e58c`. Die Commits von `slice-004` danach sind nicht Gegenstand.

**Nicht gelaufen in diesem Nachtrag:** `make gates` und `make durchstich`. Auf diesem Rechner lief eine Latenzmessung
mit Docker, deshalb keine Docker-Läufe. Beide fahren vor dem Merge auf einer anderen Maschine; ihr Ergebnis ist hier
nicht belegt. Gelaufen sind allein Gradle (`tools/repo/gradle.sh`, das `make test` ruft) und `make docs-check`, Gradle
begrenzt mit `taskset -c 4-7`.

| Befund | Urteil | Beleg |
|---|---|---|
| V-1 | behoben, bestätigt | `ObjectComponent.kt` `checkForm`: `correlationId` gegen `[0-9a-f]{8}-…-[0-9a-f]{12}` vor `commandId`, `typeId` und jedem Zugriff; gilt für `create`, `update` und `get`, weil alle drei `checkForm` rufen. Die Form ist die UUID-Textform nach `SPEC-460` Nr. 4 (Kleinschreibung). Probe und Mutation M-V1 unten |
| V-2 | behoben, bestätigt | Plan §3, Liste „benannt statt gebaut“: „das Log der Ablehnungen ohne Audit-Ereignis (`SPEC-123` e), `SPEC-128`)“; dazu benannt die Form nach `CORRELATION_ID_TOKEN_MAX_LENGTH` (`SPEC-494`) |
| V-3 | behoben, bestätigt | `DefaultAuthorizationStep.kt`: Ausnahme und `null` werden beide `FAILED` mit `POLICY_UNAVAILABLE`. Probe und Mutation M-V3 unten |
| V-4 | offen, beim Planner | Für `c0cfccd` und `517242e` liegt kein Review-Report vor (`git log bb4a595..origin/main -- docs/reviews` leer) |

**Proben** (Probe-Tests vorübergehend in `blf-engine` und `blf-security`, `gradle.sh test` Exit 0, danach gelöscht):

- V-1: Neun Formen der `correlationId` — Name mit E-Mail-Adresse, 100 000 Zeichen, UUID in Großschreibung, mit
  führendem Leerzeichen, mit Zeilenende, in geschweiften Klammern, ohne Striche, Token-Form `abc.def:1`, leer — je an
  `create`, `update`, `get` und `create` mit unbekanntem Typ: alle 36 Aufrufe `SCHEMA_VALIDATION_FAILED`, 0 Zugriffe
  auf `UnitOfWork`, 0 Ereignisse, 0 Outbox-Einträge. Die Meldung lautet stets „correlationId hat nicht die Form nach
  SPEC-042 h)“ und nennt den Wert nicht. Gegenprobe mit gültiger UUID: Anlage gelingt (1 Ereignis, 1 Outbox-Eintrag);
  ein unbekannter Typ erzeugt weiter genau ein `REJECTED`.
- V-3: `null` bei `object.update` und bei `attribute.read`, `ALLOW` und danach `null` in einer Anfrage sowie eine per
  Reflection gebaute `PolicyDecision` mit `outcome = null` ergeben je `POLICY_UNAVAILABLE`. Die letzte scheitert
  schon im Konstruktor, also innerhalb von `decide`, und läuft über den `catch`.

**Rot-Belege** (Mutation vorübergehend, mit `git checkout --` zurückgesetzt; `git diff` danach leer):

| ID | Mutation | Sensor | Ergebnis |
|---|---|---|---|
| M-V1 | `ObjectComponent.kt`: Prüfung der `correlationId` abgeschaltet (`if (false && …)`) | `taskset -c 4-7 bash tools/repo/gradle.sh test` | Exit 1; `blf-engine` 16 Tests, 1 rot: „correlationId ausserhalb der UUID-Form …“ — „expected: <0> but was: <4>“ (Zugriffe auf `UnitOfWork`) |
| M-V3 | `DefaultAuthorizationStep.kt`: `decision!!` statt Rückfall auf `POLICY_UNAVAILABLE` | ebenso | Exit 1; `blf-security` 7 Tests, 2 rot: „eine Policy, die null liefert …“ und „DENY ist ACCESS_DENIED, eine Ausnahme der Policy …“ — „expected: BlfException but was: java.lang.NullPointerException“ |

Beide rot aus dem behaupteten Grund. Der Testfall zu V-1 ruft allein `create`, und sein Code-Vergleich schlägt unter
der Mutation nicht an (die Anlage ohne Pflichtattribut ist ohnehin `SCHEMA_VALIDATION_FAILED`). Rot macht ihn der
Zählerstand von `UnitOfWork`. `update` und `get` deckt die eigene Probe.

**Rest, kein neuer Befund:**

- INFO: Die Spalte `correlation_id` in `durchstich.sql` (Z. 63) ist weiter `text` ohne `max_length` 128
  (`SPEC-042` h)). Seit V-1 erreicht sie über die Objektports allein eine UUID. Die Ableitung der Schemadatei
  (`SPEC-256`) ist in §3 als nicht gebaut benannt.
- INFO: Eine Policy, die einen `Error` wirft (Probe: `StackOverflowError`), wird nicht abgefangen; der `Error` geht
  weiter, geschrieben wird nichts. Das liegt außerhalb von V-3 und galt schon vorher.

**Sensoren des Nachtrags:**

| Befehl | Exit | Maßgebliche Ausgabe |
|---|---|---|
| `taskset -c 4-7 bash tools/repo/gradle.sh test` (erster Lauf) | 1 | `Could not resolve com.tngtech.archunit:archunit:1.5.1` … `No cached version … offline mode`. Die Abhängigkeit kam mit `slice-004`; der Cache dieses Rechners war älter |
| `taskset -c 4-7 make build-fetch` (Gradle mit Netz, ohne Docker) | 0 | `BUILD SUCCESSFUL`, 83 Tasks |
| `taskset -c 4-7 bash tools/repo/gradle.sh test` mit Probe-Tests | 0 | Ausgaben der Proben oben |
| M-V1, M-V3 | je 1 | Tabelle Rot-Belege |
| `taskset -c 4-7 bash tools/repo/gradle.sh test` (sauber, Proben gelöscht) | 0 | `BUILD SUCCESSFUL`; je JDK `ObjectComponentTest` 15/15, `SecurityTest` 6/6 grün |
| `taskset -c 4-7 make docs-check` mit diesem Nachtrag | 0 | `d-check: 260 Datei(en) geprüft, 0 Befund(e)` |

**Urteil des Nachtrags:** V-1, V-2 und V-3 sind behoben und bestätigt, V-4 bleibt beim Planner. Aus Sicht der
Verifikation sind die Liefer-Punkte der DoD ohne offenen Befund über LOW. Vor dem Merge stehen der Lauf von
`make gates` und `make durchstich` auf `517242e` oder später aus, auf der anderen Maschine. Die Closure-Pflichten
bleiben offen bis Closure.
