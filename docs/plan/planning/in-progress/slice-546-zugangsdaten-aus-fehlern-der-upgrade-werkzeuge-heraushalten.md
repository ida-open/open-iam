# Slice slice-546: Zugangsdaten aus Fehlern der Upgrade-Werkzeuge heraushalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle — die Closure-Bedingung ist die DoD.

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz).

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude (Implementer), Zweig slice-546.

**Autor:** Claude (Architect). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Betriebswerkzeuge der Referenzanwendung in `Referenzschema.kt` und die Audit-Prüfung in
`AuditChainVerification.kt` geben die JDBC-Adresse aus den Variablen `OPENIAM_…_JDBC_URL` bei einem Fehler nicht aus.
Vor dem Bau rief jedes Profil `DriverManager.getConnection(<Adresse>)` ohne Fang auf; eine ungültige Adresse ergab „No
suitable driver found for“ mit der ganzen Adresse, und der Stacktrace zeigte ein Kennwort, das in ihr steht. Der Befund
stammt aus dem Review der Überschussrechte vom 2026-12-17 (F-4). Die Profile und ihre Variablen stehen in §3.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Ausgabe und Status von `AuditChainVerification` — sie fängt jeden Fehler und gibt allein `NOT_EXECUTED` aus. Zum
  Slice gehört dort nur der Verbindungsaufbau, weil der Treiber Teile der Adresse neben der Ausnahme auch über
  `java.util.logging` auf die Fehlerausgabe schreibt (§3).
- Keine neue Art, das Kennwort zu übergeben — die Kennwortdatei des Treibers (`PGPASSFILE`) gibt es schon; der Slice
  ändert allein, was im Fehlerfall erscheint.
- Fehlertexte des PostgreSQL-Treibers nach einem gelungenen Aufbau der Verbindung — sie nennen die Adresse nicht; der
  Fall unten prüft das für die Anmeldung mit.

## 2. Definition of Done

- [ ] Jedes Profil in `Referenzschema.kt` öffnet die Verbindung über eine gemeinsame Stelle, die einen Fehler fängt und
      ihn mit dem Namen der Variablen meldet, ohne Adresse oder mit maskiertem Kennwort, ohne die ursprüngliche
      Ausnahme als Ursache weiterzugeben.
- [ ] Ein Fall in `make test` ruft die Stelle mit einer ungültigen Adresse und einer Adresse mit Kennwort
      (`password=` und Benutzerinformation) auf und prüft, dass das Kennwort weder in der Meldung noch im Stacktrace
      samt Ursachen erscheint (Negative-Kriterium des Bezugs).
- [ ] Der Hinweis in `docs/referenzanwendung/registry-text-upgrade.md` nennt den behobenen Zustand.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

**Profile mit Verbindung** (alle in `Referenzschema.main`, Aufruf über `tools/repo/gradle.sh schema`):

| Profil | Variablen (`OPENIAM_…_JDBC_URL`) |
|---|---|
| `registry-upgrade-plan`, `registry-upgrade` | `REGISTRY_PLAN_SOURCE`, `REGISTRY_PLAN_TARGET`; `REGISTRY_UPGRADE` |
| `provenance-upgrade-plan`, `provenance-upgrade` | `PROVENANCE_UPGRADE_SOURCE`, `PROVENANCE_UPGRADE_TARGET`; `PROVENANCE_UPGRADE` |
| `recalculation-stand-upgrade` | `RECALCULATION_UPGRADE` |
| `recalculation-block-upgrade` | `RECALCULATION_BLOCK_UPGRADE` |
| `process-activation-upgrade` | `PROCESS_ACTIVATION_UPGRADE` |
| `stand-cause-upgrade-plan`, `stand-cause-upgrade` | `STAND_CAUSE_SOURCE`, `STAND_CAUSE_TARGET`; `STAND_CAUSE_UPGRADE` |
| `replay-catalog-upgrade` | `REPLAY_CATALOG` |

Dazu kommt `audit-chain-verify` mit `AUDIT_VERIFY`. Die Skripte unter `tools/repo/` prüfen allein, ob die Variable
gesetzt ist, und geben sie nicht aus. `JdbcArchiveSessions` baut die Adresse ohne Kennwort.

**Wo der Treiber (pgjdbc 42.7.7) das Kennwort nennt**, gemessen vor dem Bau: in der Meldung bei unbekanntem Schema,
ungültigem Port und ungültiger Kodierung; allein in der Ursache (`UnknownHostException`) bei Benutzerinformation mit
Port; zusätzlich als Warnung des Loggers `org.postgresql…` bei einem Port, der keine Zahl ist. Ein Fang allein hält die
Warnung nicht auf.

**Bau:** `ToolConnection.open(variable, url)` ersetzt jede Ausnahme des Aufbaus durch eine `SQLException` mit Variable
und SQLSTATE, ohne Text und Ursache des Treibers, und hält dessen Logger während des Aufbaus an. Die Ausnahme verlässt
`main` wie vorher; der Exit-Status bleibt. Sie bleibt eine `SQLException`, weil `PostgresUnitOfWork` (Profil
`stand-cause-upgrade`) danach einordnet. Preis: Den Grund nennt allein der SQLSTATE.

| Fall (`ToolConnectionTest`) | Mutation, die ihn rot macht |
|---|---|
| Ungültige Adressen mit `password=` und Benutzerinformation: Kennwort nicht in Meldung, Stacktrace, Ursache | Meldung des Treibers übernehmen; Ausnahme als Ursache weitergeben |
| Warnungen des Treibers erscheinen nicht; danach gilt die vorige Stufe des Loggers | Logger nicht anhalten; Stufe nicht zurücksetzen |
| Gültige Adresse, Server nicht erreichbar: Variable und SQLSTATE 08001 | SQLSTATE weglassen |
| Anmeldung abgewiesen, Servertext nennt das Kennwort: Variable und SQLSTATE 28P01 | Meldung des Treibers übernehmen |
| Gültige Adresse: Der Treiber erhält sie unverändert, seine Verbindung kommt an | Adresse kürzen |
| Der Treiber wirft eine andere Ausnahme als `SQLException`: Variable, `unbekannt`, kein Text, keine Ursache | allein `SQLException` fangen |
| Kein anderer Code der Referenzanwendung ruft `DriverManager` auf (gelesen aus den Klassendateien) | `Referenzschema` oder `AuditChainVerification` ruft `DriverManager` |
| Start als Prozess: Profile, die nur eine DDL-Datei brauchen, enden mit Status 1, die Audit-Prüfung mit 2, ohne Kennwort | wie Zeile 1 und 2; Fehler im Profil verschlucken |

Grenze: Die Profile mit Migrationspaket (Registry, Versionsherkunft, Urheberträger) startet der letzte Fall nicht; für
sie belegt der Fall zu den Klassendateien, dass sie keinen zweiten Weg zur Verbindung haben.

**Läufe**, je Exit 0. Der erste `make test` lief mit Stichprobe, jeder weitere Lauf ohne (`STICHPROBE` als leere Liste,
Vorgabe des Koordinators vom 2026-12-23): Ein gültiger Stempel wird übernommen.

| Lauf | Stand |
|---|---|
| `make solid-check`, `make process-proof-check` | `c89e289dd` |
| `make test` | `16135fe39`, `56426436f` |
| `make gates` | `c087b9bc1` |
| `make test`, `make spec-abdeckung` nach dem Review | `8b049dd5a` |
| `make test`, `make spec-abdeckung` nach der Verifikation | `868d32129` |

`make e2e-embedded` lief vor dem Review nicht, weil Start und Verdrahtung der Komposition unverändert sind und kein
E2E-Skript die Upgrade-Profile oder die Audit-Prüfung startet; beide E2E-Targets laufen zur Closure.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/ToolConnection.kt` | neu | gemeinsame Stelle für den Verbindungsaufbau, Fehler und Warnungen ohne Adresse |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Referenzschema.kt` | update | alle Profile öffnen über die Stelle |
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/AuditChainVerification.kt` | update | Verbindungsaufbau über die Stelle, Ausgabe und Status unverändert |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/ToolConnectionTest.kt` | neu | Negative-Kriterium des Bezugs, Fälle oben |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Hinweis auf den behobenen Zustand, Bedeutung der SQLSTATE |
| `harness/sensors/test.md` | update | Beschreibung der neuen Fälle |

## 4. Trigger

**Start** (`next` → `in-progress`): jederzeit; keine Abhängigkeit.

- `in-progress` → `next`: Der Fang verändert den Exit-Status, auf den sich `make registry-text-upgrade` oder ein
  anderes Upgrade-Target stützt.
- `in-progress` → `open`: Ein anderer Lauf baut die Upgrade-Profile um.

## 5. Closure-Trigger

Die DoD ist bestätigt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Treiber nennt in einer anderen Fehlerart Teile der Adresse, die der Fall nicht trifft. Die Stelle übernimmt beim
  Aufbau keinen Treibertext; offen bleibt der Text späterer Fehler. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Berührt ist allein die Referenzanwendung; das Framework ändert sich nicht.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
