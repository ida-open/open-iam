# Slice slice-716: Zeitgrenze und Lease je Zielaufruf

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) ·
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz) ·
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) (Ergebnis je Ablauf)

**Berührte Spec-Stellen:** `SPEC-678` Nr. 1 (Zeitgrenze, Zeitgrenzen je Ziel) · `SPEC-119` Nr. 3 (Lease) · `SPEC-428`
Nr. 3 a) · `SPEC-013`, `SPEC-162` bis `SPEC-164`, `SPEC-210` · `SPEC-682` (`PTC-CT-28`, `PRV-CT-204` ohne den Teil
„Session“ und die Teilfälle ZL-5 und ZL-7 aus `PRV-CT-05`, je ohne `iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-24.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Jeder Zielaufruf endet innerhalb der Zeitgrenze seines Ziels mit dem Ergebnis, das die Spezifikation je Art
von Aufruf nennt. Kein schreibender Aufruf beginnt, für den die Lease nicht reicht, und eine Einstellung, mit der sie
nie reichen könnte, scheitert beim Start.

**Herkunft:** einer von fünfunddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-24 aus
[slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md) herausgelöst: Mit eigenen Läufen je Ziel war er für ein
Review zu groß. Die Typen legt slice-541 an. Der Operator hat Schnitte als Planung freigegeben, nicht den Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Typen und die Werte in der Session (ZG-10) — geliefert mit
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md).
- Verlängern der Lease und Ablauf ohne schreibenden Aufruf — geliefert mit slice-541; hängender Aufruf nach der
  Übernahme — geliefert mit [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md) (ZL-4).
- Ausgang, Zähler und Grund je Ergebnis — geliefert mit
  [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md).
- Zeitgrenze am Keycloak-Connector, `PRV-CT-204` und `PRV-CT-05` für `iam` (ZG-8, ZG-9, ZL-6) —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Zeitgrenzen nach einer Ablösung — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md); erst dort gibt
  es eine Ablösung.
- TLS je Ziel — [slice-720](slice-720-tls-je-zielbindung-fuer-andere-fachdomaenen.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Bibliothek:** Prüfung der Zeitgrenzen beim Start und des Rests der Lease vor dem Schreiben; ZG-7, ZL-5 und ZL-7
      sind grün, ihre Mutationen rot.
- [ ] **Connector-Vertrag und Dokumentation:** ZG-1 bis ZG-6 sind grün, ihre Mutationen rot. Die
      Connector-Dokumentation nennt die Zeitgrenze aus `TargetSession.timeouts` mit dem Ergebnis je Art von Aufruf.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 681, 673, 675, 674 und 678 bleiben grün, auch G-1 bis G-4 und ZG-10. Den
      Übergangsfall „Rest der Lease und Startprüfung bis slice-716“ ersetzen ZL-5 und ZG-7; „Fall → Ziel“ nennt ihn
      (`make umzugsbilanz`).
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

Die Pfade in `blf-provisioning` legt slice-541 an; vor `next/` wird die Tabelle gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | `WriteGuard` prüft vor jedem schreibenden Aufruf den Rest der Lease mit den Zeitgrenzen der Zielbindung |
| `blf/core/blf-provisioning/src/main/` (Teilnehmer der Initialisierung) | update | Zeitgrenzen größer als null, keine widersprüchlichen Einträge in `bindingTimeouts`, danach Summe je Angabe in `ConnectorBinding` gegen `ORDER_LEASE_DURATION` in `validateConfiguration` (`SPEC-164`, `SPEC-428` Nr. 3 a)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-204`, Teilfälle aus `PRV-CT-05` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) -->, Fake-Connector | update | Lesedauer je `apply` über die gestellte Uhr, zwei Ziele mit eigenen Zeitgrenzen |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-28`; das Ziel des Fake-Connectors verstummt je Art von Aufruf an steuerbarer Stelle |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | zweiter Liefer-Punkt |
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
| ZG-5 Aufräumen | C, `PTC-CT-28` | Ablauf allein beim Freigeben oder Verwerfen: Ausgang unverändert | Aus `APPLIED` wird `RETRYABLE` |
| ZG-6 Nicht anwendbar | C, `PTC-CT-28` | Fehlender Teil, fehlende Art von Aufruf, kein Netzaufruf: `notApplicable` mit Grund im Nachweis | Nachweis ohne Grund gilt als bestanden |
| ZG-7 Startprüfung | B, `PRV-CT-204` | Summe gleich der Lease, größer, oder allein beim zweiten Ziel verletzt, je eigener Lauf allein im Eintrag in `bindingTimeouts` und allein in `timeouts` der zweiten `ConnectorBinding`: `INSTALLATION_CONFIGURATION_INVALID` mit `ORDER_LEASE_DURATION` in `parameter`, kein Zugriff auf Datenhaltung und Ziel; 1 ms kleiner: gelingt. `connect` gleich null und `request` gleich null, je eigener Lauf: `INSTALLATION_CONFIGURATION_INVALID` mit dem Namen der Zeitgrenze in `parameter`. Zwei Einträge derselben Zielbindung mit verschiedenen Werten: `CONNECTOR_CONFIGURATION_INVALID`; mit gleichen gelingt der Start | Gleichheit zugelassen; allein das erste Ziel geprüft; Prüfung entfällt; Prüfung nach dem Verbinden; null angenommen; `bindingTimeouts` nicht geprüft; letzter Eintrag gilt still |
| ZL-5 Rest reicht nicht | B, `PRV-CT-05` | `apply` liest je Übernahme 270 s: kein schreibender Aufruf, `RETRYABLE` mit `CONNECTOR_RETRYABLE`, `readRetries` steigt je Übernahme um eins, `attempts` bleibt 0; danach `QUARANTINED` mit `code` `RETRIES_EXHAUSTED` und `reasonCode` `CONNECTOR_RETRYABLE`. Eigener Lauf: zwei Zielbindungen derselben Art mit 35 s und 100 s, `apply` liest je 230 s: Die erste sendet, die zweite nicht | Kein Zähler steigt; Code fehlt am Auftrag; `attempts` steigt; Verlängerung bei `beforeWrite` vor der Prüfung des Rests; Rest mit `timeouts` der Einbindung statt mit dem Eintrag geprüft |
| ZL-7 Rest reicht nicht, früherer Aufruf ungeklärt | B, `PRV-CT-05` | Umsetzung mit `CONVERGENT_SET`, `lateEffectBound` länger als der ganze Lauf, etwa 24 h. Ein früherer Aufruf desselben Auftrags (`SPEC-677` Nr. 3 d)) endete `UNKNOWN`, danach liest `apply` 270 s: `RECONCILING` mit `CONNECTOR_RETRYABLE`, `readRetries` plus eins, `attempts` unverändert, der frühere Aufruf bleibt in `calls`. Nach Erschöpfung `QUARANTINED` mit `code` `RETRIES_EXHAUSTED` und `reasonCode` `CONNECTOR_RETRYABLE`; der frühere Aufruf bleibt in `calls` | Auftrag geht nach `RETRYABLE`; `calls` wird geleert, auch erst mit der Quarantäne; kein Zähler steigt |

**Satztabelle zu Zeitgrenze und Lease:**

| Stelle | Aussage | Zelle oder Ausnahme mit Grund |
|---|---|---|
| `SPEC-678` Nr. 1, Satz 1 | Aufbau und Aufruf enden je in ihrer Grenze | ZG-1, ZG-2 |
| Satz 2 | Die Grenze schließt den gebrauchten Teil der Antwort ein und beginnt nicht neu | ZG-1 |
| Satz 3 | Beide Werte stehen in `TargetSession.timeouts`, und die Bibliothek rechnet mit ihnen | ZG-1, ZG-2 (eigener Lauf), ZL-5; Inhalt der Session: slice-541 (ZG-10) |
| Satz 4 | Für `iam` dieselben Werte je Ziel | Ausnahme: slice-660 (ZG-9) |
| Satz 5 | Ein feststehender Ausgang gilt | ZG-3 |
| Satz 6 | sonst `UNKNOWN`, sobald etwas gesendet sein kann | ZG-1 |
| Satz 7 und 8 | jeder andere Ablauf ist vorübergehend, je Art von Aufruf | ZG-1, ZG-2, ZG-4 |
| Satz 9 | `CONNECTOR_RETRYABLE` an jedem dieser Ergebnisse | ZG-1; ZG-2 und ZG-4 prüfen den Code mit |
| Satz 10 | Freigeben und Verwerfen ändern den Ausgang nicht | ZG-5 |
| Satz 11 | Keycloak nach `SPEC-135` | Ausnahme: slice-660 (ZG-8) |
| letzter Absatz | Connector hält die Grenze nicht ein | geliefert mit slice-541 (ZL-2) und slice-674 (ZL-4) |
| „Zeitgrenzen je Ziel“ | Eintrag vor `timeouts`; Werte größer als null, geprüft vor der Summe; widersprüchliche Einträge abgewiesen; Eintrag ohne Zielbindung wird geprüft | ZG-7, ZL-5; Vorrang in der Session: slice-541 (ZG-10); Eintrag der Vorgängerin bei einer Ablösung: slice-659, „Zeitgrenzen nach der Ablösung“ |
| `SPEC-119` Nr. 3 | zu kurzer Rest vor dem ersten `PROCEED`: `RETRYABLE`, bei unbekanntem früherem Ausgang `RECONCILING`; Code und Zählung | ZL-5, ZL-7 |
| `SPEC-210`, `SPEC-013` | zählt als lesende Wiederholung, auch nach `RECONCILING`; nach Erschöpfung `QUARANTINED` | ZL-5, ZL-7 |
| `SPEC-162` bis `SPEC-164`, `SPEC-428` Nr. 3 a) | Summe je Ziel kleiner als die Lease, sonst Abbruch ohne Zugriff | ZG-7 |
| `SPEC-682` Nr. 2, `PTC-CT-28` | nicht anwendbare Teile stehen mit Grund im Nachweis; der nächste Aufruf gelingt | ZG-6, ZG-1 |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ablauf der Zeitgrenze | beim Aufbau · vor der Antwort · mitten in einem gebrauchten Teil · nach feststehendem Ausgang; Aufruf ist Anmeldung · Sperre · Lesen · Entwurf · Schreiben · Freigeben · Verwerfen |
| Rest der Lease vor dem ersten `PROCEED` | reicht · reicht nicht; früherer Ausgang geklärt · unbekannt |
| Summe der Zeitgrenzen gegen die Lease | kleiner · gleich · größer; null; Angabe in `timeouts` · in `bindingTimeouts`; erstes · zweites Ziel; ein · zwei gleiche · zwei verschiedene Einträge |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat ZG-1 bis ZG-7, ZL-5 und ZL-7 gegen die Spezifikation gelesen; der
Bericht liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-678](slice-678-ausgang-und-grund-eines-zielaufrufs.md) liegt in `done/`.
Über jede vorgelegte ADR, die `SPEC-119` Nr. 3 oder die Zeitgrenze in `SPEC-678` Nr. 1 ändert, ist entschieden. Kein
Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) beginnt,
und damit vor slice-660; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die beiden Liefer-Punkte gehen nicht in einem Review durch;
  die Naht liegt zwischen ihnen.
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
