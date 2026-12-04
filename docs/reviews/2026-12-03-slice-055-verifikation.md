# Verifikation slice-055: Audit-Ereignis nach der Spezifikation

**Rolle:** Verifier w3 (Subagent, frischer Kontext, andere Maschine als der Bauer). **Zählung:** 0 HIGH, 4 MEDIUM, 3
LOW, 3 INFO. **Beleg-Stand (V-1):** Die drei Durchstiche laufen auf `main` 48157c18 mit Exit 0, `make gates` ebenfalls
Exit 0 (Hauptbaum w3, 2026-12-03).

# Verifikation slice-055 (Stand d55af845, Bau aaa736d6..358aad7e, Review 8bee527b)

Gelesen, nichts gefahren. Gegen DoD §2, Plan §1/§3/§6, SPEC-123, SPEC-314 Nr. 4, SPEC-268.
Anforderungen: [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität).

## Zählung: 0 HIGH, 4 MEDIUM, 3 LOW, 3 INFO

## MEDIUM

### V-1 — Beleg von `make gates` und den drei Durchstichen nennt einen Commit, den es auf dem Hauptzweig nicht gibt

- **Stelle:** AGENTS.md §6 („Ein Beleg mit Commit nennt einen Commit, der auf dem Hauptzweig liegt“); Meldung des
  Bauers.
- **Befund:** `c757df88` ist in diesem Klon kein Objekt (`git cat-file`: ungültig) und kein Vorfahr von `origin/main`;
  er lief vor dem Rebase. Der Beleg nennt weder den Vorgänger auf dem Hauptzweig noch die Dateien bis zum belegten
  Stand. Seit dem Bau (`358aad7e`) haben `65d819ed`, `ec9b4da3` (slice-052) und `ca96ae29` (slice-072) Dateien
  geändert, die die Durchstiche fahren: `AssignmentGate.kt`, `durchstich.sql`, `GanzerWegTest`, `ProzessTest`,
  `DurchstichTest`, `NeuberechnungTest`, `KeycloakDurchstichTest`, `Basiskomposition.kt`, `Freigabe.kt`,
  `PostgresStores.kt`, `ProvisionierungsspeicherTest` (`git diff 358aad7e..d55af845 --stat`, ohne stempel/docs/spec:
  63 Dateien). Ein Stempel-Commit (`d55af845`) belegt allein `make test`, nicht `make gates` und nicht die Durchstiche.
- **Folge:** Der Beleg gilt nicht für `d55af845`. Gilt erst mit dem Neulauf des Hauptbaums (Ergebnis: ausstehend, von
  der Verifikation nicht gefahren). Bis dahin ist DoD „`make gates` grün“ (slice-055 Z. 82) unbestätigt.

### V-2 — Träger der Zusage „`installationId`“ trägt sie nicht

- **Stelle:** slice-055 Z. 132–134 (Träger `slice-136`);
  `in-progress/slice-136-audit-und-aussteller-ports.md` ganze Datei;
  slice-135 Z. 103–105 („Träger benannt“).
- **Befund:** `slice-136` führt weder `installationId` noch `AuditEventDraft` noch die Kette der Installation (Treffer
  für „installation“, „Draft“, „slice-055“: keiner; §1 Z. 36–47 nennt sechs Ports, §3 nennt keine Änderung am
  Entwurf). `slice-135` verlässt sich auf „Träger benannt“. Die Zusage hängt an einem Namen ohne Feld und ohne
  Trigger; die Roadmap-Zeile `wave-003-persistenz` (Z. 36) nennt allein „die übrigen Felder“, nicht `installationId`.
- **Folge:** Beim Start des ersten Slice, der ein Ereignis der Installation schreibt, trägt niemand den Wechsel von
  `tenantId` und Kettenwurzel (`ChainedAuditWriter.kt:25,38`). Träger mit Feld und Trigger nachtragen (in `slice-136`
  §1/§3 oder in der Roadmap-Zeile), vor Closure.

### V-3 — Träger der Hüllform von `RoleAssignmentChanged.v1` trägt sie nicht; Verweise laufen im Kreis

- **Stelle:** slice-055 Z. 73–76 und 128–131 (Träger `slice-071`); `open/slice-071-…md` Z. 47, 55–70;
  CO-008 Z. 124 (R-14).
- **Befund:** `slice-071` §1 Z. 47 schließt den „Inhalt von `RoleAssignmentChanged.v1` (`validFrom`)“ aus und weist
  ihn `slice-055` zu; `slice-055` weist die Hüllform (`payload`, `aggregateVersion`, `occurredAt` nach `SPEC-268`)
  `slice-071` zu. In der DoD und in §3 von `slice-071` steht keines der drei Felder (kein Treffer für `payload`,
  `aggregateVersion`, `SPEC-465` Nr. 1/2). Gebaut ist `validFrom` im flachen Body (`AssignmentGate.kt:205`), daneben
  `occurredAt` als `now.toString()` (`:207`), beides ohne Träger für die Rest-Form.
- **Folge:** R-14 in CO-008 (Z. 124) kann bei Closure nicht „aufgelöst“ werden und braucht den Rest als eigene Zeile
  mit Träger; `slice-071` §1/§2 muss die Hüllform nennen.

### V-4 — CO-004 Teil 4 sagt mehr zu, als der Slice baut; der Slice löst ihn „mit seinem Teil 4“ auf

- **Stelle:** slice-055 Z. 50; CO-004 Z. 88–90 und 114.
- **Befund:** Teil 4 verlangt `ChainedAuditWriter.content` nach `SPEC-123` a) (1) bis (3) ohne Einschränkung. §3 führt
  Ereignis der Installation und die übrigen Felder von `AuditEvent` als „Benannt statt gebaut“ (Z. 132–138). Wer CO-004
  nach `done/` legt, ohne Teil 4 einzugrenzen, behauptet mehr als gebaut. Zeile 114 („Je Zusage aus `slice-055` ein
  Fall, rot unter Mutation“) hält für `AssignmentGate` unter `make test` den neuen `AssignmentGateTest`; die Mutation
  gegen `transition` ist Review F-7 an die Verifikation und läuft nur unter `make durchstich` (ausstehend, V-1).
- **Folge:** Eine Änderung am Carveout (Teil 4 auf den gebauten Umfang, Rest als eigener Teil oder Folge-Carveout mit
  Träger aus V-2) gehört in die Closure; sonst Befund an der Zusage, nicht am Code.

## LOW

### V-5 — Lesart „leere Objekte und Listen in `before`/`after` entfallen auf jeder Tiefe“ steht in keinem Plan

- **Stelle:** `AuditJson.kt:105–118`; slice-055 Z. 139–140 (Lesart nennt nur UUID und `CREATE`); Review F-1.
- **Befund:** Die Einarbeitung von F-1 entfernt jedes leere Objekt und jede leere Liste unter `before`/`after`, auch
  `permissions` oder `owners` einer Rolle. `SPEC-123` a) (2) streicht nur *optionale*; ob diese Felder optional sind,
  sagt `SPEC-314` Nr. 4 c) nicht (Spec-Lücke 2 aus dem Review). Die Prüfoperation (`SPEC-123` a) (4), `wave-003`)
  bildet den Inhalt neu; weicht ihre Lesart ab, entsteht ein Hashfehler an unverändertem Ereignis.
- **Folge:** Lesart in §3 „Benannt statt gebaut“ nennen, Träger: der Slice der Prüfoperation.

### V-6 — Typ von `drift` ist gebaut, steht aber in keiner DoD-Zeile, und die Nachzüge fehlen

- **Stelle:** slice-055 Z. 46–48 und 104 gegen Z. 69–81; Roadmap Z. 38 (`wave-005-iam`: „der Typ von `drift` …
  Überschneidung mit slice-055“); `done/slice-125-…md` Z. 275, 279; Evidenz
  `observations/BEO-ALL/uebergebener-befund-ohne-traeger/evidence/slice-125.md` Z. 4.
- **Befund:** Das Ziel aus slice-125 V-2 (`count` Zahl, `found` Wahrheitswert, `Drift` statt `Map<String, String>`)
  ist gebaut (`Audit.kt:62–70`, `OrderWriter.kt:82`) und im Vektor belegt (`SecurityTest.kt:175–202`), aber keine
  DoD-Zeile sagt es zu. Die Evidenz zu slice-125 nennt „§6“ von slice-055; Vorarbeit und Träger stehen in §1/§3.
- **Folge:** bei Closure die Zeile `wave-005-iam` der Roadmap und die Ausgänge in slice-125 §7 auf „erledigt durch
  slice-055“ ziehen; Zusage in die DoD oder als Teil von Zeile 3 benennen.

### V-7 — Der Test gegen die Spalte fehlt unter `make test`; §6 trägt es, ohne Träger

- **Stelle:** slice-055 §6 (Risiko 2); `PostgresAuditLogTest.kt:27–31,118–132`.
- **Befund:** DoD Z. 70 verlangt „jedes Feld unverändert zurück“ (`SPEC-441` Nr. 7). Belegt ist der gebundene Parameter
  (Proxy) und unter `make durchstich` `KetteMitDriftTest`; Test und KDoc nennen die Grenze ehrlich. Der
  Auflösungs-Trigger („ein Adapter-Test mit Testumgebung“) nennt keinen Träger-Slice.
- **Folge:** bei Closure Ausgang „weiter offen“ mit Träger (Slice des Adapter-Tests, `wave-003-persistenz`).

## INFO

### V-8 — Plan gegen Code

§3 deckt jede geänderte Datei der Bau-Commits (`aaa736d6`, `f21a0893`, `97d9e11c`, `8bee527b`): `Audit.kt`,
`AuditJson.kt` (neu), `CanonicalJson.kt`, `ChainedAuditWriter.kt`, `PostgresStores.kt` und `build.gradle.kts`,
`AssignmentGate.kt`, `OrderWriter.kt`, die Leser (`Kette.kt` gelöscht), Tests. Nicht in §3, nicht Gegenstand:
`stempel/`,
Roadmap Z. 120 und `slice-135` (Nachzug). §3 wurde im Bau-Commit fortgeschrieben (Schritt 5→4, zulässig).

### V-9 — DoD gegen Code (Befund: keiner)

- `Governance` nach `SPEC-314` Nr. 4 b) und c): alle 26 Felder, `approver`, nur JSON-Werte (`Audit.kt:18–56`);
  `transition` immer, Rest ohne Wert fehlt samt Schlüssel (`AuditJson.kt:24–45`).
- Hash: `ChainedAuditWriter.content` (`:37–54`) trägt `governance` und `drift` nur, wo gesetzt; `occurredAt` nach
  `SPEC-268` (`AuditJson.kt:19–22`, Test `AuditJsonTest.kt:12–16`); Maskierung `CanonicalJson.kt:51–67`.
- Spalten: `governance`, `drift` als `text` per `ALTER … IF NOT EXISTS` (`durchstich.sql:313–314`, unverändert aus
  slice-125); `occurred_at` in der Form des Hashes (`PostgresStores.kt:271`). Der ALTER-Pfad trägt; Altzeilen im Format
  `Schlüssel=Wert` liest keiner (§1 „Umrechnen“ ausgeschlossen).
- `AssignmentGate`: `transition` `CREATE`/`END` mit `endReason`, auch bei Abweisung (`:228–255`);
  `GanzerWegTest.kt:252` unterscheidet daran; `AssignmentGateTest` (neu, drei Fälle) unter `make test`.
- Review F-1 bis F-11 (3 MEDIUM, 3 LOW, 5 INFO): F-1 eingearbeitet (`AuditJson.kt:105`, Fall `AuditJsonTest.kt:28–46`),
  F-2/F-3/F-4/F-9 über §3 und DoD-Wortlaut (Träger siehe V-2, V-3), F-5 Millisekunden in `occurred_at`, F-6 KDoc,
  F-7 `AssignmentGateTest`, F-8/F-10/F-11 INFO, F-11 in §6. Keiner offen außer den Träger-Mängeln V-2, V-3.

### V-10 — Stand der Closure

DoD (Z. 69–93) alle offen, §6 ohne Ausgänge, §7 „offen bis zur Closure“; Register ohne Datei für slice-055
(`BEO-ALL/tragende-stelle-ohne-fall/evidence/` hat keine `slice-055.md`). Erwartet vor der Closure; zu leisten: Ausgang
je Risiko (fünf), Register, Closure-Notiz, CO-004 (V-4), CO-008 R-14 (V-3), Roadmap/slice-125 (V-6), Neulauf (V-1).

