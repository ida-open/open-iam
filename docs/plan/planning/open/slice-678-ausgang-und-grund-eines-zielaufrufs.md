# Slice slice-678: Ausgang und Grund eines Zielaufrufs

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), i),
Negative (Redaction) · [ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md),
[ADR-0193](../../adr/0193-anfangsgeheimnis-bei-der-anlage.md) (deaktivierte Anlage)

**Berührte Spec-Stellen:** `SPEC-677` Nr. 2 und Nr. 9 · `SPEC-678` Nr. 1 und Nr. 2 · `SPEC-675` Nr. 5 b) ·
`SPEC-674` Nr. 3 · `SPEC-679` Nr. 2 · `SPEC-119` Nr. 3 (Lease) · `SPEC-428` Nr. 3 a) · `SPEC-013`, `SPEC-162` bis
`SPEC-164`, `SPEC-166`, `SPEC-210` · `SPEC-681` · `SPEC-682` (`PRV-CT-163`, `PRV-CT-144`, `PRV-CT-145` und
`PRV-CT-157` ohne die Teilfälle späterer Slices, `PTC-CT-01` je Feld, `PTC-CT-17`, `PTC-CT-18`,
`PTC-CT-28`, `PRV-CT-204` und die Teilfälle ZL-5 und ZL-7 aus `PRV-CT-05`, je ohne `iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Vor jedem schreibenden Zielaufruf fragt der Connector die Bibliothek. Danach steht fest, was gesendet wurde,
was unbekannt ist, warum das Ziel ablehnte und wann es wieder gefragt werden darf. Ein Feld, das das Ziel nicht zeigt,
wird nicht freigegeben. Jeder Zielaufruf endet innerhalb seiner Zeitgrenze, und kein schreibender Aufruf beginnt, für
den die Lease nicht reicht.

**Herkunft:** einer von vierunddreißig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) angelegt. Die Typen legt slice-541 an.
Das Verhalten steht hier, weil slice-541 schon zu groß war und die Tabelle der Ausgänge die Klassifikation (slice-673)
und den unbekannten Ausgang (slice-674) voraussetzt. Der Operator hat Schnitte als Planung freigegeben, nicht den
Bau.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Neue Typen — `WriteGuard`, die Ergebnisse und ihre Angaben stehen seit
  [slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) im Signaturstand.
- Schreibsperre, Frist und Fortsetzung nach unbekanntem Ausgang —
  [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md); hier kommt allein hinzu,
  welches Ergebnis als unbekannt gilt.
- Nicht lesbare Seite eines Bestandslaufs aus `PRV-CT-145` —
  [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md) (V-21).
- Klasse in `unguardedClasses` aus `PTC-CT-17`, „geltende Fassung unverändert“ und beobachtetes `partField` aus
  `PRV-CT-157` — [slice-663](slice-663-umfang-und-konfiguration-einer-zielbindung.md). Bis dahin gilt „Umfang und
  Konfiguration“ aus slice-541.
- Wechsel des Zugangs aus `PRV-CT-144` — [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md).
- `DELETE` ohne `PROCEED` neben einer Ablösung — [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md).
- Zeitgrenze am Keycloak-Connector und `PRV-CT-204` und `PRV-CT-05` für `iam` (ZG-8, ZG-9, ZL-6) — ebenfalls
  slice-660. Verlängern der Lease und Ablauf ohne schreibenden Aufruf — geliefert mit slice-541; hängender Aufruf nach
  der Übernahme — geliefert mit slice-674 (ZL-4).
- `PRV-CT-146`, `TGT-CT-13`, `TGT-CT-14` und der Keycloak-Connector —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Wartezeit nach Dauer, `waitingSince` und Meldung bei `STOPPED` ohne `STOP` —
  [slice-688](slice-688-warten-auf-ein-belegtes-ziel.md).
- `AttemptValues` und behaltener Wert — [slice-669](slice-669-werte-eines-auftrags-je-versuch-in-der-bibliothek.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ausgang:** Freigabe je Zielaufruf, Zustand, Zähler und offener Aufruf je Ergebnis, zu kurzer Rest der Lease
      und Prüfung der Zeitgrenzen beim Start; X-1 bis X-11, X-26, ZG-7, ZL-5 und ZL-7 sind grün, ihre Mutationen rot.
- [ ] **Grund, Wartezeit und Felder:** X-12 bis X-18 sind grün, ihre Mutationen rot.
- [ ] **Connector-Vertrag und Dokumentation:** X-19 bis X-25 und ZG-1 bis ZG-6 sind grün, ihre Mutationen rot. Die
      Connector-Dokumentation nennt die Zeitgrenze aus `TargetSession.timeouts` mit dem Ergebnis je Art von Aufruf, wann
      `beforeWrite` zu rufen ist, jedes Ergebnis mit seiner Bedeutung, `reasonCodes`, `retryAfter` und welche Felder in
      `fields` stehen dürfen.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 681, 673, 675 und 674 bleiben grün, auch G-1 bis G-4. Den Übergangsfall
      „Ausgang eines Zielaufrufs bis slice-678“ ersetzen X-1 bis X-18, „Rest der Lease und Startprüfung bis slice-678“
      ersetzen ZL-5 und ZG-7; „Fall → Ziel“ nennt beide (`make umzugsbilanz`).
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

Die Pfade in `blf-provisioning` und `blf-provisioning-api` legt
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) an; vor `next/` wird die Tabelle
gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | `WriteGuard` mit Prüfung des Rests der Lease, Folge je Ergebnis, Zähler, Grund, Wartezeit, `visibleUntil`; Freigabe einer Bindung und Prüfung des Deskriptors nach dem Bestand: `fields` mit Nachweis, Form von `reasonCodes` |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | `visibleUntil` und Grund am Auftrag, soweit slice-541 sie nicht anlegt |
| `blf/core/blf-provisioning/src/main/` (Teilnehmer der Initialisierung) | update | Zeitgrenzen größer als null, keine widersprüchlichen Einträge in `bindingTimeouts`, danach Summe je Angabe in `ConnectorBinding` gegen `ORDER_LEASE_DURATION` in `validateConfiguration` (`SPEC-164`, `SPEC-428` Nr. 3 a)) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-144`, `PRV-CT-145` und `PRV-CT-157` ohne die Teilfälle späterer Slices; `PRV-CT-163`, `PRV-CT-204`, Teilfälle aus `PRV-CT-05` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) -->, Fake-Connector | update | Zwei Zielaufrufe je `apply`, jedes Ergebnis mit und ohne `PROCEED`, Entwurf mit Commit, Wartezeit, Fehlertext mit synthetischem Wert; Lesedauer je `apply` über die gestellte Uhr, zwei Ziele mit eigenen Zeitgrenzen |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-01` je Feld, `PTC-CT-17`, `PTC-CT-18`, `PTC-CT-28`; das Ziel des Fake-Connectors verstummt je Art von Aufruf an steuerbarer Stelle; das Testkit zeichnet die Folge aus `beforeWrite` und Zielaufrufen auf |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle in `make contract-test`; Matrix neu erzeugt |

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, C der
Connector-Vertrag am Fake-Connector in `make contract-test`. „Ohne“ und „mit“ heißt: ohne und mit `PROCEED` in dieser
Übernahme; je ein eigener Lauf. Jede Zelle zu `PRV-CT-144` prüft Zustand, `attempts`, `readRetries`, `calls` und
`outcomeUnknown`.

**Ausgang** (`SPEC-677` Nr. 9 a) und b)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| X-1 `APPLIED` | B, `PRV-CT-144` | Ohne: gelesen, kein Zähler steigt, kein Eintrag in `calls`; fehlt das zu entziehende Mitglied unter gleichem Zugang, `VERIFIED`. Mit: gelesen, ein Versuch. Wechsel des Zugangs: slice-657 | `APPLIED` ohne `PROCEED` zählt einen Versuch; `APPLIED` gilt ohne Lesen als `VERIFIED` |
| X-2 `STOPPED` nach `STOP` | B, `PRV-CT-144` | Zwischen beiden Aufrufen eine neue Sollversion: Der zweite ist nicht gesendet, der Auftrag `DISCARDED`, kein offener Aufruf. War der erste unbekannt: `calls` behält ihn. `STOP` schon beim ersten: kein Versuch; bei zu kurzem Rest der Lease steigt zusätzlich `readRetries` (ZL-5), eine andere abgewiesene Prüfung zählt nach ihrer eigenen Regel | Zweites `beforeWrite` prüft Nr. 2 nicht; `STOPPED` ohne `PROCEED` zählt einen Versuch; Verwerfen leert `calls` trotz unbekannten Ausgangs |
| X-3 `STOPPED` ohne `STOP` | B, `PRV-CT-144` | Ohne: `RETRYABLE`, kein Zähler. Mit: `RECONCILING`, ein Versuch | Ohne `PROCEED` steigt `readRetries`; mit `PROCEED` folgt kein Lesen |
| Belegtes Ziel bis slice-688 | B, Übergangsfall ohne Kennung | `STOPPED` ohne `STOP` mit Grund, länger als 300 s: wie X-3 ohne `PROCEED`, `waitingSince` leer, keine Meldung. In slice-688 ersetzen BZ-1 und BZ-3 den Fall | Zähler steigt; Auftrag endet in `QUARANTINED` |
| X-4 `ALREADY_PRESENT` | B, `PRV-CT-144` | Ohne und mit: gelesen und klassifiziert; Ziel gleich Soll und eigenes Objekt: `VERIFIED`, sonst `RECONCILING`. Ein früherer offener Aufruf bleibt in `calls`, `outcomeUnknown` bleibt wahr | `ALREADY_PRESENT` klärt einen früheren offenen Aufruf; es gilt ohne Lesen als Erfolg |
| X-5 Fremdes Objekt | B, `PRV-CT-144` | Anlage trifft ein fremdes Objekt: kein Eigentum, `OWNERSHIP_MISSING`, Objekt unverändert | `ALREADY_PRESENT` setzt Eigentum |
| X-6 `RETRYABLE` und `REJECTED` | B, `PRV-CT-144` | `RETRYABLE` ohne: `readRetries` plus eins; mit: allein `attempts`. `REJECTED` ohne: kein Versuch; mit: ein Versuch; Zustand je nach `SPEC-677` Nr. 2 e) und Nr. 4. `RETRYABLE` mit `CONNECTOR_CONFIGURATION_INVALID`: slice-663 | `REJECTED` ohne `PROCEED` zählt einen Versuch; `RETRYABLE` mit `PROCEED` erhöht auch `readRetries` |
| X-7 `UNKNOWN` | B, `PRV-CT-144` | Ohne und mit: `RECONCILING`, ein Versuch, der Aufruf steht in `calls`, `outcomeUnknown` wahr | `UNKNOWN` ohne `PROCEED` gilt als nicht gesendet |
| X-8 Ausnahme aus `apply` | B, `PRV-CT-144` | Mit: wie `UNKNOWN`. Ohne: wie `RETRYABLE`. Je `CONNECTOR_RETRYABLE`; ein synthetischer Wert im Text der Ausnahme steht in keinem Log, Fehler oder Audit-Ereignis | Ausnahme nach `PROCEED` gilt als `RETRYABLE`; Text der Ausnahme protokolliert |
| X-9 Eintrag vor dem Senden | B, `PRV-CT-144` | Der Worker endet zwischen `PROCEED` und Antwort: Der Eintrag steht schon in `calls`. Zwei `PROCEED` in einem `apply` und zwei `apply` in einer Übernahme zählen je einen Versuch | Eintrag in `calls` erst nach dem Senden; jedes `PROCEED` zählt einen Versuch |
| X-10 Sichtbarkeitsfenster | B, `PRV-CT-144` | `readAfterWrite = BOUNDED`: Vor `visibleUntil` kein erneutes Schreiben, kein Zähler steigt; danach entscheidet das Lesen | `visibleUntil` bleibt unbeachtet; Warten zählt |
| X-11 Mehrere Operationen | B, Zusatz nach `SPEC-677` Nr. 9 d) | Zwei Operationen einer Übernahme scheitern verschieden, je Reihenfolge ein Lauf: unbekannt vor vorübergehend vor abgewiesen; `code` und `reasonCode` sind die des vorgehenden Ergebnisses | Das letzte Ergebnis gilt |
| X-26 Deaktivierte Anlage | B, `PRV-CT-163` | Das Ziel legt ohne Passwort allein deaktiviert an, Bedarf `PRESENT`: `CREATE` `APPLIED`, das Ziel weist `ENABLE` ab: `QUARANTINED`, Eigentum `CREATED`. Der Test setzt ein Passwort; `RESUME`: genau ein `ENABLE`, kein `CREATE`, `VERIFIED` | Connector aktiviert innerhalb von `CREATE` und meldet `REJECTED`; `RESUME` legt erneut an |

**Grund, Wartezeit und Felder** (`SPEC-677` Nr. 9 c) und d), `SPEC-678` Nr. 2, `SPEC-675` Nr. 5 b)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| X-12 Deklarierter Grund | B, `PRV-CT-145` | Je an `REJECTED`, `RETRYABLE`, `UNKNOWN` und am `UNREADABLE` eines `read`: `reasonCode` am Auftrag und `cause` im Audit-Ereignis. Nach erschöpften Wiederholungen trägt der Auftrag `RETRIES_EXHAUSTED` und als `reasonCode` den `code` des letzten Versuchs | Grund fehlt im Audit-Ereignis; Grund des Ziels ersetzt den `code` des letzten Versuchs |
| X-13 Nicht deklarierter Grund | B, `PRV-CT-145` | Ein Grund mit synthetischem Zielwert steht in keiner Tabelle, keinem Audit-Ereignis, Log, Fehler, Trace und Metrikwert; Zustand wie ohne Grund | Nicht deklarierter Grund wird übernommen |
| X-14 Form im Deskriptor | B, `PRV-CT-145` | Grund mit Kleinbuchstaben, Leerzeichen und mit 65 Zeichen: je `CONNECTOR_CONFIGURATION_INVALID` beim Start; mit 64 Zeichen gelingt er | Form nicht geprüft; Grenze bei 65 |
| X-15 Wartezeit | B, `PRV-CT-145` | `retryAfter` kleiner als das Backoff, größer und über der Höchstwartezeit, je bei `RETRYABLE` und `UNKNOWN`: Wartezeit nach `SPEC-166` | `retryAfter` über der Höchstwartezeit wird ganz abgewartet; kleinerer Wert verkürzt das Backoff |
| X-16 Wartezeit beim Lesen | B, `PRV-CT-145` | Wie X-15 bei `UNREADABLE` eines `read` | `retryAfter` wirkt bei `UNREADABLE` nicht |
| X-17 Feld ohne Lesen | B, `PRV-CT-157` | Je eigener Lauf: Vorlage mit einem Feld, das der Deskriptor nicht nennt; mit einem genannten Feld ohne bestandenen `PTC-CT-01`; mit einem nicht genannten Feld mit `secret`: Freigabe `CAPABILITY_MISSING`, kein Aufruf. Dieselbe Vorlage ohne das Feld: `ACTIVE` | Freigabe prüft `fields` nicht; prüft allein den Deskriptor, nicht den Nachweis; nimmt `secret` aus |
| X-18 Feld mit `secret` | B, `PRV-CT-157` | Belegt: `ACTIVE`. Geänderter Sollwert, das Ziel zeigt noch den alten: nicht `VERIFIED`; danach den neuen: `VERIFIED`. Der gelesene Wert steht in keiner Tabelle, soweit er nicht der Sollwert ist | Feld mit `secret` gilt ohne Vergleich als bestätigt; gelesener Wert gespeichert |

**Connector-Vertrag** (`SPEC-678` Nr. 1; der Fake-Connector trägt je Mutation den Fehler):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| X-19 Jedes Feld | C, `PTC-CT-01` | Je Feld aus `fields` Setzen, Ändern und Entfernen, soweit die Beschreibung die Operation nennt und das Feld änderbar ist; `read` zeigt es danach mit dem verlangten Inhalt; der Nachweis nennt, was entfiel | Fake-Connector nennt ein Feld, das er beim Lesen weglässt |
| X-20 Frage vor jedem Aufruf | C, `PTC-CT-17` | Jede Operation; `STOP` beim ersten und beim zweiten Aufruf, auch nach unbekanntem Ausgang und nach vorübergehendem Fehler des ersten: Zahl der `PROCEED` gleich der Zahl der schreibenden Aufrufe, jedes unmittelbar davor; nach `STOP` keiner mehr; `STOPPED`, nach unbekanntem Ausgang `UNKNOWN` | Fragt nur einmal je `apply`; vorübergehender Fehler vor `STOP` ergibt `RETRYABLE`; `STOPPED` verschweigt einen unbekannten Ausgang |
| X-21 Entwurf und Commit | C, `PTC-CT-17` | Ein `PROCEED`, unmittelbar vor dem Commit; nach `STOP` ist das Ziel unverändert, auch nachdem ein anderer seinen eigenen Entwurf übernommen hat | Entwurf bleibt nach `STOP` für andere übernehmbar stehen |
| X-22 Nicht gezeigter Inhalt | C, `PTC-CT-17` | Entfernen zweier Inhalte, das Lesen zeigt einen nicht: Der sichtbare ist danach entfernt; blieb der andere ungesendet, ist das Ergebnis nicht `APPLIED` | Meldet `APPLIED`, obwohl ein Teil ungesendet blieb; sendet wegen des nicht gezeigten Inhalts nichts |
| X-23 Vorhandenes Objekt | C, `PTC-CT-17` | Anlage auf ein vorhandenes Objekt: `ALREADY_PRESENT`, Objekt unverändert | Vorhandenes Objekt überschrieben; `APPLIED` gemeldet |
| X-24 Grund und Wartezeit | C, `PTC-CT-18` | Je Fehler des Ziels mit synthetischem Wert in der Antwort: Der Grund fehlt oder steht in `reasonCodes`, der Wert steht in keinem Ergebnis; eine genannte Wartezeit trägt `retryAfter` | Übernimmt den Text des Ziels als Grund; Wartezeit geht verloren |
| X-25 Rang | C, `PTC-CT-18` | Zwei Zielaufrufe, einer vorübergehend, einer unbekannt, in beiden Reihenfolgen: `UNKNOWN` | Vorübergehender Fehler verdeckt einen unbekannten Ausgang |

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
| „Zeitgrenzen je Ziel“ | Eintrag vor `timeouts`; Werte größer als null, geprüft vor der Summe; widersprüchliche Einträge abgewiesen; Eintrag ohne Zielbindung wird geprüft | ZG-7, ZL-5; Vorrang in der Session: slice-541 (ZG-10); Eintrag der Vorgängerin bei einer Ablösung: Ausnahme, slice-659 baut die Ablösung |
| `SPEC-119` Nr. 3 | zu kurzer Rest vor dem ersten `PROCEED`: `RETRYABLE`, bei unbekanntem früherem Ausgang `RECONCILING`; Code und Zählung | ZL-5, ZL-7 |
| `SPEC-210`, `SPEC-013` | zählt als lesende Wiederholung, auch nach `RECONCILING`; nach Erschöpfung `QUARANTINED` | ZL-5, ZL-7 |
| `SPEC-162` bis `SPEC-164`, `SPEC-428` Nr. 3 a) | Summe je Ziel kleiner als die Lease, sonst Abbruch ohne Zugriff | ZG-7 |
| `SPEC-682` Nr. 2, `PTC-CT-28` | nicht anwendbare Teile stehen mit Grund im Nachweis; der nächste Aufruf gelingt | ZG-6, ZG-1 |

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ergebnis | `APPLIED` · `STOPPED` nach · ohne `STOP` · `ALREADY_PRESENT` · `RETRYABLE` · `REJECTED` · `UNKNOWN` · Ausnahme |
| `PROCEED` in der Übernahme | keines · eines · mehrere; im selben · in einem anderen `apply` |
| Grund | fehlt · deklariert · nicht deklariert · Form ungültig |
| Wartezeit | fehlt · kleiner als das Backoff · größer · über der Höchstwartezeit |
| Feld einer Vorlage | genannt und belegt · genannt ohne Beleg · nicht genannt; je mit und ohne `secret` |
| Zielaufrufe je `apply` | einer · zwei · Entwurf mit Commit |
| Ablauf der Zeitgrenze | beim Aufbau · vor der Antwort · mitten in einem gebrauchten Teil · nach feststehendem Ausgang; Aufruf ist Anmeldung · Sperre · Lesen · Entwurf · Schreiben · Freigeben · Verwerfen |
| Rest der Lease vor dem ersten `PROCEED` | reicht · reicht nicht; früherer Ausgang geklärt · unbekannt |
| Summe der Zeitgrenzen gegen die Lease | kleiner · gleich · größer; null; Angabe in `timeouts` · in `bindingTimeouts`; erstes · zweites Ziel; ein · zwei gleiche · zwei verschiedene Einträge |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat X-1 bis X-26, ZG-1 bis ZG-7, ZL-5 und ZL-7 gegen die
Spezifikation gelesen; der Bericht liegt nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md)
liegt in `done/`. Über jede vorgelegte ADR, die `SPEC-677` Nr. 9 oder `SPEC-678` Nr. 1 oder Nr. 2 ändert, ist
entschieden. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`, und der Operator hat den Bau freigegeben.

**Bindung nach außen:** in `done/`, bevor [slice-671](slice-671-bestandslauf-und-vorlage-von-abweichungen.md)
beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ausgang und Grund gehen nicht in einem Review durch;
  die Naht liegt zwischen den ersten beiden Liefer-Punkten. Reicht das nicht, trägt ein eigener Slice direkt danach
  „Zeitgrenze und Lease“ (ZG-1 bis ZG-7, ZL-5, ZL-7) und liegt vor slice-660.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Umfang: Mit Zeitgrenze und Lease kommen neun Zellen hinzu, mehrere davon mit eigenen Läufen je Ziel; es bleibt bei
  drei Liefer-Punkten, die Naht nennt §4. — **Ausgang:** bei der Closure.
- Der Vertragsfall sieht am echten Ziel allein die Aufrufe, die das Testkit aufzeichnen kann. Hält ein Connector einen
  schreibenden Aufruf für lesend, findet das erst das Review seines Slice. — **Ausgang:** bei der Closure.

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
