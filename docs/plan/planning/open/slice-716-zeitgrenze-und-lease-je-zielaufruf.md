# Slice slice-716: Zeitgrenze und Lease je Zielaufruf

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) ·
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (Ergebnis je Ablauf),
[ADR-0195](../../adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (Zeitgrenze als Nachweis)

**Berührte Spec-Stellen:** `SPEC-678` Nr. 1 (Zeitgrenze, Senden nach `beforeWrite`, Zeitgrenzen je Ziel) · `SPEC-119`
Nr. 3 (Lease, verlorene Lease) · `SPEC-128` (Logfelder) · `SPEC-1008` · `SPEC-057` (`SEC-539`) mit `THR-518` ·
`SPEC-428` Nr. 3 a) · `SPEC-013`, `SPEC-162` bis `SPEC-164`, `SPEC-210` · `SPEC-682` (`PTC-CT-28`, `PRV-CT-204` ohne
den Teil „Session“ und die Teilfälle ZL-5, ZL-7, ZL-9, ZL-10 und ZL-12 aus `PRV-CT-05`, je ohne `iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Jeder Zielaufruf endet innerhalb der Zeitgrenze seines Ziels mit dem Ergebnis, das die Spezifikation je Art
von Aufruf nennt. Kein schreibender Aufruf beginnt, für den die Lease nicht reicht, und eine Einstellung, mit der sie
nie reichen könnte, scheitert beim Start. Nach Ablauf der Zeitgrenzen geht nichts mehr hinaus, und eine verlorene
Lease nennt dem Betreiber die Instanz, die er beenden muss.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-24 aus
[slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md) herausgelöst: Mit eigenen Läufen je Ziel war er für ein
Review zu groß. Am selben Tag kamen die Senderegel nach `beforeWrite` und die Meldung einer verlorenen Lease hinzu. Die
Typen des Connectors legt slice-824 an, `BindingTimeouts` slice-541.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Typen — geliefert mit [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md),
  `BindingTimeouts` mit slice-541;
  die Werte in der Session (ZG-10) — geliefert mit
  [slice-839](slice-839-auftraege-der-provisionierungsbibliothek-ausfuehren.md).
- Verlängern der Lease und Ablauf ohne schreibenden Aufruf — geliefert mit slice-839; hängender Aufruf nach der
  Übernahme — geliefert mit [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) (ZL-4).
- Ausgang, Zähler und Grund je Ergebnis — geliefert mit
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md).
- Fremde Übernahme eines Entwurfs und abgewiesenes Verwerfen (`PTC-CT-17` (a) bis (j)) — geliefert mit
  [slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md).
- Ende einer Sperre, auch wenn `beforeWrite` nicht zurückkehrt (`PTC-CT-17` (k)) — geliefert mit
  [slice-741](slice-741-sperre-am-ziel-endet-von-selbst.md); hier gilt die Grenze je Zielaufruf.
- Offener Aufruf nach `UNKNOWN` ohne `PROCEED` und wieder geschuldeter Entzug — geliefert mit
  [slice-734](slice-734-offenen-aufruf-nach-verlorener-lease-fuehren.md); hier allein der Logeintrag dazu
  ([Review](../../../reviews/2026-12-24-offener-aufruf-ohne-lease-review.md)).
- Kennung der Instanz in `leaseOwner` und ihr Logeintrag bei der Initialisierung — geliefert mit slice-839 (ZL-11).
- Folge eines fehlenden `PTC-CT-28` für die Operationen einer Zielbindung —
  [slice-684](slice-684-nicht-nachgewiesene-operationen-in-der-zielbindung.md) (NN-16 bis NN-18). Bis dahin entsteht
  der Nachweis, aber sein Fehlen hält nichts an.
- Zeitgrenze am Keycloak-Connector, `PRV-CT-204` und `PRV-CT-05` für `iam` (ZG-8, ZG-9, ZG-16, ZL-6) —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Zeitgrenzen nach einer Ablösung — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md); erst dort gibt
  es eine Ablösung.
- TLS je Ziel — [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Bibliothek:** Prüfung der Zeitgrenzen beim Start und des Rests der Lease vor dem Schreiben; ZG-7, ZL-5 und ZL-7
      sind grün, ihre Mutationen rot.
- [ ] **Connector-Vertrag und Dokumentation:** ZG-1 bis ZG-6, ZG-13 bis ZG-15 und ZG-17 sind grün, ihre
      Mutationen rot.
      Die Connector-Dokumentation nennt die Zeitgrenze aus `TargetSession.timeouts` mit dem Ergebnis je Art von Aufruf
      und die Senderegel: Prüfung unmittelbar vor dem Senden, dafür eine Uhr, die bei angehaltenem Prozess weiterläuft
      (in Java `System.nanoTime`, nie Prozessorzeit), jedes erneute Senden mit eigenem `beforeWrite`, Wiederholung im
      Zielclient abgeschaltet, nichts nach dem Ende von `apply`.
- [ ] **Verlorene Lease:** Logeinträge und Zähler; ZL-9, ZL-10 und ZL-12 sind grün, ihre Mutationen rot. Die
      Betreiberanleitung nennt die Schritte und die Grenze nach §3 *Anleitung zur Meldung*.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673, 675, 674, 678, 733, 741 und 734 bleiben grün, auch G-1 bis
      G-4 und ZG-10. Den Übergangsfall „Rest der Lease und Startprüfung bis slice-716“ ersetzen ZL-5 und ZG-7; „Fall →
      Ziel“ nennt ihn (`make umzugsbilanz`). Aus „Übrige Nachweise bis zu ihrem Slice“ (slice-839) entfällt hier der
      Teil zu `PTC-CT-28`, soweit ein Fall dieses Slice ihn verlangt.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit dem Fall, der rot wird.
- [ ] Tags: Jeder neue oder geänderte Fall trägt die Kennungen, die er prüft, als `@spec`
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5);
      `make spec-abdeckung` endet mit Exit 0, und die Matrix liegt mit Commit vor, erzeugt nach dem letzten Merge von
      `main` in den Zweig.
- [ ] `make port-signaturen-check` zeigt den Signaturstand unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)).
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure jedes E2E-Target nacheinander auf
      dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Doku-Update für die geänderten öffentlichen Verträge (§3).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

Die Pfade in `blf-provisioning` legen slice-541 und slice-839 an; vor `next/` wird die Tabelle gegen den Bestand
gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | `WriteGuard` prüft vor jedem schreibenden Aufruf den Rest der Lease mit den Zeitgrenzen der Zielbindung |
| `blf/core/blf-provisioning/src/main/` (Übernahme und Rückkehr eines Auftrags), Metriken von `blf-engine` | update | Logeinträge `WARN` und Zähler `blf.provisioning.lease.lost` nach dem Commit (ZL-9, ZL-10), Eintrag nach gescheitertem Speichern (ZL-12) |
| `blf/core/blf-provisioning/src/main/` (Teilnehmer der Initialisierung) | update | Zeitgrenzen größer als null, keine widersprüchlichen Einträge in `bindingTimeouts`, danach Summe je Angabe in `ConnectorBinding` gegen `ORDER_LEASE_DURATION` in `validateConfiguration` (`SPEC-164`, `SPEC-428` Nr. 3 a)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-204`, Teilfälle aus `PRV-CT-05` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) -->, Fake-Connector | update | Lesedauer je `apply` über die gestellte Uhr, zwei Ziele mit eigenen Zeitgrenzen |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-28`; das Ziel des Fake-Connectors verstummt je Art von Aufruf an steuerbarer Stelle, hält eine Antwort oberhalb von TCP beim Aufbau zurück und trennt nach dem Empfang; `beforeWrite` hält je Aufruf steuerbar an |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | zweiter und dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle in `make contract-test`; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, C der
Connector-Vertrag am Fake-Connector in `make contract-test`.

**Zeitgrenze und Lease** (`SPEC-678` Nr. 1, `SPEC-119` Nr. 3, `SPEC-164`). Uhr gestellt; Aufbau 5 s, Aufruf 30 s,
Lease 300 s.

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| ZG-1 Ziel verstummt | C, `PTC-CT-28` (a) bis (c) | Ende innerhalb von 35 s; schreibend `UNKNOWN`, sonst `UNREADABLE` in `read` und `list`, `RETRYABLE` in `apply`, je `CONNECTOR_RETRYABLE`; der nächste Aufruf gelingt. Eigener Lauf: zwei Sessions mit verschiedenen `timeouts`, beide abweichend von den Vorgaben: Jeder Aufruf endet innerhalb der Grenzen seiner Session | Frist endet mit dem ersten Teil; Frist beginnt mit jedem Teil neu; Ablauf beim Schreiben ist `RETRYABLE`; Connector rechnet mit den Vorgaben; Werte der ersten Session gelten für beide |
| ZG-2 Verbindungsaufbau | C, `PTC-CT-28` (d) | Ende innerhalb von 5 s; auch vor einem schreibenden Aufruf `RETRYABLE`. Eigener Lauf mit zwei Sessions wie in ZG-1 | Aufbau ohne eigene Grenze; Ablauf beim Aufbau ist `UNKNOWN`; wie ZG-1 zu den Werten der Session |
| ZG-3 Ausgang steht fest | C, `PTC-CT-28` (e) | Es gilt der festgestellte Ausgang | Connector wartet auf den Rest und meldet `UNKNOWN` |
| ZG-4 Übrige Aufrufe in `apply` | C, `PTC-CT-28` | Lesen nach dem Schreiben, Anmeldung, Sperre, Entwurf: `RETRYABLE`, solange kein anderer Ausgang vorgeht | Ablauf ist `UNKNOWN`; Ablauf beim Sperren ist `STOPPED` |
| ZG-5 Aufräumen | C, `PTC-CT-28` | Ablauf allein beim Freigeben oder Verwerfen, und es steht fest, dass der Entwurf nicht mehr wirksam werden kann: nach gelungenem Commit, nach bestätigtem Verwerfen oder weil das Ziel ihn belegt mit dem Ende der Sperre verwirft. Ausgang unverändert | Aus `APPLIED` wird `RETRYABLE`; jeder Ablauf beim Aufräumen ergibt `UNKNOWN` |
| ZG-17 Aufräumen läuft ab, Entwurf steht womöglich noch | C, Zusatz nach `SPEC-678` Nr. 1 (Zeitgrenze) | Ziel, das den Entwurf nach dem Ende der Sperre behält; je nach `STOP`, nach einem Fehler beim Füllen und nach abgewiesenem Commit läuft das Verwerfen ab: `UNKNOWN`, auch ohne `PROCEED`. Abgewiesenes Verwerfen: slice-733 (X-30, X-31) | Ausgang bleibt `STOPPED`, `RETRYABLE` oder `REJECTED`, je Anlass |
| ZG-6 Nicht anwendbar | C, `PTC-CT-28` | Fehlender Teil, fehlende Art von Aufruf, kein Netzaufruf: `notApplicable` mit Grund im Nachweis; (f) und (h) allein bei einem Connector ohne Netzaufruf | Nachweis lässt den Grund weg; (f) oder (h) trotz Netzaufruf als `notApplicable` angenommen |
| ZG-7 Startprüfung | B, `PRV-CT-204` | Summe gleich der Lease, größer, oder allein beim zweiten Ziel verletzt, je eigener Lauf allein im Eintrag in `bindingTimeouts` und allein in `timeouts` der zweiten `ConnectorBinding`: `INSTALLATION_CONFIGURATION_INVALID` mit `ORDER_LEASE_DURATION` in `parameter`, kein Zugriff auf Datenhaltung und Ziel; 1 ms kleiner: gelingt. `connect` gleich null und `request` gleich null, je eigener Lauf: `INSTALLATION_CONFIGURATION_INVALID` mit dem Namen der Zeitgrenze in `parameter`. Zwei Einträge derselben Zielbindung mit verschiedenen Werten: `CONNECTOR_CONFIGURATION_INVALID`; mit gleichen gelingt der Start | Gleichheit zugelassen; allein das erste Ziel geprüft; Prüfung entfällt; Prüfung nach dem Verbinden; null angenommen; `bindingTimeouts` nicht geprüft; letzter Eintrag gilt still |
| ZG-13 Angehalten vor dem Senden | C, `PTC-CT-28` (f) | Je schreibendem Zielaufruf ein eigener Lauf, `beforeWrite` davor kehrt erst nach 35 s mit `PROCEED` zurück, jedes frühere sofort, und jeder frühere Aufruf gelingt: Das Ziel zeichnet den angehaltenen und jeden weiteren schreibenden bis weitere 35 s später nicht auf, auch nicht nach dem Ende von `apply`; `RETRYABLE` mit `CONNECTOR_RETRYABLE`, soweit kein anderer Ausgang vorgeht; der nächste Aufruf gelingt | Prüfung vor dem Senden entfällt, je schreibendem Aufruf; Zeit zählt ab der Antwort von `beforeWrite`; ein Thread sendet nach dem Ende von `apply` |
| ZG-14 Aufbau dauert zu lange | C, `PTC-CT-28` (g) | Das Ziel gibt bei neuer Verbindung die Antwort oberhalb von TCP erst nach dem Ende von `apply`: kein schreibender Aufruf über diese Verbindung, `RETRYABLE`; der nächste Aufruf gelingt | Sendender Thread läuft nach dem Ende von `apply` weiter; Prüfung allein vor dem Aufbau der Verbindung |
| ZG-15 Verbindung getrennt | C, `PTC-CT-28` (h) | Das Ziel empfängt den schreibenden Aufruf ganz und trennt ohne Antwort, `beforeWrite` liefert danach `STOP`: genau ein schreibender Aufruf, `UNKNOWN`; der nächste Aufruf gelingt | Zielclient wiederholt nach dem Abbruch selbst; Connector sendet erneut ohne eigenes `beforeWrite` |
| ZL-5 Rest reicht nicht | B, `PRV-CT-05` | `apply` liest je Übernahme 270 s: kein schreibender Aufruf, `RETRYABLE` mit `CONNECTOR_RETRYABLE`, `readRetries` steigt je Übernahme um eins, `attempts` bleibt 0; danach `QUARANTINED` mit `code` `RETRIES_EXHAUSTED` und `reasonCode` `CONNECTOR_RETRYABLE`. Eigener Lauf: zwei Zielbindungen derselben Art mit 35 s und 100 s, `apply` liest je 230 s: Die erste sendet, die zweite nicht | Kein Zähler steigt; Code fehlt am Auftrag; `attempts` steigt; Verlängerung bei `beforeWrite` vor der Prüfung des Rests; Rest mit `timeouts` der Einbindung statt mit dem Eintrag geprüft |
| ZL-7 Rest reicht nicht, früherer Aufruf ungeklärt | B, `PRV-CT-05` | Umsetzung mit `CONVERGENT_SET`, `lateEffectBound` länger als der ganze Lauf, etwa 24 h. Ein früherer Aufruf desselben Auftrags (`SPEC-677` Nr. 3 d)) endete `UNKNOWN`, danach liest `apply` 270 s: `RECONCILING` mit `CONNECTOR_RETRYABLE`, `readRetries` plus eins, `attempts` unverändert, der frühere Aufruf bleibt in `calls`. Nach Erschöpfung `QUARANTINED` mit `code` `RETRIES_EXHAUSTED` und `reasonCode` `CONNECTOR_RETRYABLE`; der frühere Aufruf bleibt in `calls` | Auftrag geht nach `RETRYABLE`; `calls` wird geleert, auch erst mit der Quarantäne; kein Zähler steigt |
| ZL-9 Übernahme nach verlorener Lease | B, `PRV-CT-05`, „Hängender Aufruf“ | Je eigener Lauf hängt der Aufruf von Worker 1 oder endet Worker 1 ohne Rückkehr: Worker 2 schreibt nach dem Commit der Übernahme genau einen Eintrag `WARN` mit `tenant_id`, `order_id` und der Kennung von Worker 1 als `lease_owner`, und `blf.provisioning.lease.lost` steigt um eins, ohne Kennung an der Metrik. Scheitert der Commit: weder Eintrag noch Zahl. Ein regulär beendeter Auftrag schreibt und zählt nichts, auch wenn er danach erneut übernommen wird. Zustand, Zähler und Code des Auftrags wie ohne Meldung | Eintrag nennt den neuen Halter; Eintrag fehlt nach einem Absturz; Eintrag vor dem Commit; jede Übernahme zählt; Kennung an der Metrik |
| ZL-10 Rückkehr nach der Übernahme | B, `PRV-CT-05`, „Hängender Aufruf“ und „Entwurf ohne `PROCEED`“ | Der erste `apply` kehrt nach der Übernahme zurück: Seine Instanz schreibt genau einen Eintrag `WARN` mit `tenant_id`, `order_id`, sich selbst als `lease_owner` und `result` `SENT_POSSIBLE`. Eigener Lauf ohne `PROCEED` mit `UNKNOWN`: `SENT_POSSIBLE`; ohne `PROCEED` mit jedem anderen Ergebnis: `NOT_SENT`. Der Zähler steigt nicht erneut, der Auftrag bleibt unverändert | `SENT_POSSIBLE` immer; allein `PROCEED` entscheidet; Eintrag nennt den neuen Halter; Rückkehr zählt ein zweites Mal |
| ZL-12 Eintrag ohne Übernahme | B, `PRV-CT-05`, Speichern scheitert | `apply` kehrt mit gültiger Lease ohne `PROCEED` mit `UNKNOWN` zurück, und das erste Speichern des offenen Aufrufs scheitert: genau ein Eintrag mit `SENT_POSSIBLE`, der Zähler steigt nicht, danach steht der Aufruf in `calls` (OA-7 aus slice-734). Gelingt das Speichern sofort: kein Eintrag. Nicht mehr geführte Ressource: slice-666 (E-29); Bindung `RETIRED`: slice-659 | Kein Eintrag ohne Übernahme; Eintrag je Wiederholung; Eintrag trotz gelungenen Speicherns; Zähler steigt |

**Satztabelle zu Zeitgrenze und Lease:**

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-678` Nr. 1, Satz 1 | Aufbau und Aufruf enden je in ihrer Grenze | ZG-1, ZG-2 |
| Satz 2 | Die Grenze schließt den gebrauchten Teil der Antwort ein und beginnt nicht neu | ZG-1 |
| Satz 3 | Beide Werte stehen in `TargetSession.timeouts`, und die Bibliothek rechnet mit ihnen | ZG-1, ZG-2 (eigener Lauf), ZL-5; Inhalt der Session: slice-839 (ZG-10) |
| Satz 4 | Für `iam` dieselben Werte je Ziel | Ausnahme: slice-660 (ZG-9) |
| Satz 5 | Ein feststehender Ausgang gilt | ZG-3 |
| Satz 6 | sonst `UNKNOWN`, sobald etwas gesendet sein kann | ZG-1 |
| Satz 7 und 8 | jeder andere Ablauf ist vorübergehend, je Art von Aufruf | ZG-1, ZG-2, ZG-4 |
| Satz 9 | `CONNECTOR_RETRYABLE` an jedem dieser Ergebnisse | ZG-1; ZG-2 und ZG-4 prüfen den Code mit |
| Satz 10 | Ablauf beim Freigeben und Verwerfen ändert den Ausgang nicht, soweit feststeht, dass der Entwurf nicht mehr wirksam werden kann | ZG-5; Gegenfall: ZG-17 |
| Satz 11 | Keycloak nach `SPEC-135` | Ausnahme: slice-660 (ZG-8) |
| Senderegel | Ein schreibender Aufruf beginnt und endet innerhalb der Summe seit `beforeWrite`; geprüft unmittelbar vor dem Senden; danach nichts, `RETRYABLE` mit `CONNECTOR_RETRYABLE`, soweit kein anderer Ausgang vorgeht | ZG-13, ZG-14; Ende innerhalb der Grenze: ZG-1 |
| Senderegel | Uhr, die bei angehaltenem Prozess weiterläuft | Ausnahme: Der Vertragslauf kann den Prozess nicht anhalten; Dokumentation im zweiten Liefer-Punkt, das Review jedes Connectors prüft die Uhr |
| Senderegel | Erneutes Senden mit eigenem `beforeWrite`; Wiederholung im Zielclient abgeschaltet | ZG-15 |
| Senderegel | Nach dem Ende von `apply` nichts mehr, auch nicht aus einem eigenen Thread | ZG-13, ZG-14 |
| Senderegel | Gilt auch für `iam` | Ausnahme: slice-660 (ZG-16) |
| „Nachweis der Zeitgrenze“ | Ohne `PTC-CT-28` für die Operation oder `read` nicht nachgewiesen; `notApplicable` allein mit Grund bestanden | Ausnahme: slice-684 (NN-16 bis NN-18); `iam`: slice-660 (U-66) |
| letzter Absatz | Connector hält die Grenze nicht ein | geliefert mit slice-839 (ZL-2) und slice-674 (ZL-4); Senden nach dem Ende der Frist, Stillstand zwischen Prüfung und Senden oder der ganzen Maschine, Auftrag bleibt `VERIFIED`: Ausnahme, benannte Grenze ohne Fall; sie steht in der Betreiberanleitung |
| „Zeitgrenzen je Ziel“ | Eintrag vor `timeouts`; Werte größer als null, geprüft vor der Summe; widersprüchliche Einträge abgewiesen; Eintrag ohne Zielbindung wird geprüft | ZG-7, ZL-5; Vorrang in der Session: slice-839 (ZG-10); Eintrag der Vorgängerin bei einer Ablösung: slice-659, „Zeitgrenzen nach der Ablösung“ |
| `SPEC-119` Nr. 3 | zu kurzer Rest vor dem ersten `PROCEED`: `RETRYABLE`, bei unbekanntem früherem Ausgang `RECONCILING`; Code und Zählung | ZL-5, ZL-7 |
| `SPEC-210`, `SPEC-013` | zählt als lesende Wiederholung, auch nach `RECONCILING`; nach Erschöpfung `QUARANTINED` | ZL-5, ZL-7 |
| `SPEC-119` Nr. 3, „Verlorene Lease“; `SPEC-128` | Eintrag und Zahl bei der Übernahme; Eintrag bei der Rückkehr mit `result`; Eintrag ohne Übernahme, wenn der offene Aufruf nicht sofort gespeichert ist; kein Eintrag ändert am Auftrag etwas | ZL-9; ZL-10; ZL-12, dazu als Ausnahme slice-666 (E-29) und slice-659; ZL-9, ZL-10 und ZL-12 |
| `SPEC-1008` | Zahl der Übernahmen nach verlorener Lease, nach dem Commit, ohne Kennungen; Alarm bei jedem Anstieg | ZL-9; Alarm: Ausnahme, Einrichtung des Betreibers, Betreiberanleitung |
| `SEC-539`, `THR-518` | Kein Senden nach Ablauf; verlorene Lease mit Instanz gemeldet; ohne Nachweis kein Schreibaufruf | ZG-13 bis ZG-15; ZL-9, ZL-10, ZL-12; Ausnahme: slice-684 (NN-16 bis NN-18). `iam`: slice-660 (ZG-16, ZL-6) |
| `SPEC-162` bis `SPEC-164`, `SPEC-428` Nr. 3 a) | Summe je Ziel kleiner als die Lease, sonst Abbruch ohne Zugriff | ZG-7 |
| `SPEC-682` Nr. 2, `PTC-CT-28` | nicht anwendbare Teile stehen mit Grund im Nachweis; der nächste Aufruf gelingt | ZG-6, ZG-1 |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ablauf der Zeitgrenze | beim Aufbau · vor der Antwort · mitten in einem gebrauchten Teil · nach feststehendem Ausgang; Aufruf ist Anmeldung · Sperre · Lesen · Entwurf · Schreiben · Freigeben · Verwerfen; Entwurf danach sicher weg · womöglich noch da |
| Rest der Lease vor dem ersten `PROCEED` | reicht · reicht nicht; früherer Ausgang geklärt · unbekannt |
| Senden nach `beforeWrite` | sofort · nach der Summe · Aufbau endet erst nach `apply` · getrennt nach dem Empfang; erster · weiterer schreibender Aufruf |
| Verlorene Lease | Halter hängt · endet ohne Rückkehr · beendet regulär; Rückkehr mit `PROCEED` · ohne mit `UNKNOWN` · ohne mit anderem Ergebnis; offener Aufruf sofort · nicht sofort gespeichert, mit · ohne Übernahme; Commit der Übernahme gelingt · scheitert |
| Summe der Zeitgrenzen gegen die Lease | kleiner · gleich · größer; null; Angabe in `timeouts` · in `bindingTimeouts`; erstes · zweites Ziel; ein · zwei gleiche · zwei verschiedene Einträge |

**Anleitung zur Meldung** (dritter Liefer-Punkt, Anwenderdokumentation der Provisionierung): Der Betreiber alarmiert
bei jedem Anstieg von `blf.provisioning.lease.lost` und geht dann so vor:

1. Die Instanz zur gemeldeten Kennung über den Logeintrag ihrer Initialisierung finden und einen noch laufenden
   Prozess beenden; nach einem Absturz oder harten Neustart ist hier nichts zu tun. Den Eintrag so lange aufbewahren,
   wie die Instanz läuft.
2. `lateEffectBound` des Ziels und sein Sichtbarkeitsfenster abwarten.
3. Die Zielbindung mit einer Bestandsaufnahme prüfen; über eine Abweichung entscheidet die Fachdomäne. Den
   Bestandslauf ergänzt slice-671, vor dem ersten Release.

Bei `NOT_SENT` entfallen Schritt 2 und 3; bei `SENT_POSSIBLE` und ohne zweiten Eintrag sind sie nötig. Ein Eintrag mit
`SENT_POSSIBLE` ohne Anstieg von `blf.provisioning.lease.lost` ist ein eigener Anlass für die Schritte 2 und 3: Der
offene Aufruf war nicht sofort gespeichert, oder die Bibliothek führt ihn nicht mehr. Die Anleitung
nennt auch die Grenze: Steht der Prozess zwischen Prüfung und Senden oder die ganze Maschine, kann ein später Aufruf
einen Entzug zurücknehmen; dessen Auftrag bleibt `VERIFIED`, und allein die Bestandsaufnahme zeigt die Abweichung.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat ZG-1 bis ZG-7, ZG-13 bis ZG-15, ZG-17, ZL-5, ZL-7, ZL-9,
ZL-10 und ZL-12 gegen die Spezifikation gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`. ZL-10 und
ZL-12 sind noch ungeprüft.

**Start** (`next` → `in-progress`): [slice-734](slice-734-offenen-aufruf-nach-verlorener-lease-fuehren.md) liegt in
`done/`. Über jede vorgelegte ADR, die `SPEC-119` Nr. 3 oder die Zeitgrenze in `SPEC-678` Nr. 1 ändert, ist entschieden.
Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`. Der Nutzer hat den Bau am 2027-01-01 freigegeben (erfüllt).

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) beginnt,
und damit vor slice-660; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Liefer-Punkte gehen nicht in einem Review durch; die
  Naht liegt vor dem dritten, danach zwischen den ersten beiden.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Der Vertragsfall sieht am echten Ziel allein die Arten von Aufruf, die der Connector dem Testkit nennt. Eine nicht
  genannte findet erst das Review seines Slice. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
