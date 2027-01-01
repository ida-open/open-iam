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

**Berührte Spec-Stellen:** `SPEC-677` Nr. 2 und Nr. 9 · `SPEC-678` Nr. 1 und Nr. 2 · `SPEC-675` Nr. 5 b) · `SPEC-674`
Nr. 3 · `SPEC-679` Nr. 2 · `SPEC-428` Nr. 3 a) · `SPEC-013`, `SPEC-166`, `SPEC-210` · `SPEC-681` ·
`SPEC-682` (`PRV-CT-163`, `PRV-CT-144`, `PRV-CT-145` und
`PRV-CT-157` ohne die Teilfälle späterer Slices, `PTC-CT-01` je Feld, `PTC-CT-17` ohne (a) bis (k), `PTC-CT-18`, je ohne
`iam`)

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-23.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Vor jedem schreibenden Zielaufruf fragt der Connector die Bibliothek. Danach steht fest, was gesendet wurde,
was unbekannt ist, warum das Ziel ablehnte und wann es wieder gefragt werden darf. Ein Feld, das das Ziel nicht zeigt,
wird nicht freigegeben.

**Herkunft:** einer von vierzig Teilen des bisherigen
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), am 2026-12-23 mit
[ADR-0188](../../adr/0188-ergebnisse-des-connectors-mit-grund.md) angelegt. Die Typen legt slice-824 an. Das Verhalten
steht hier, weil slice-541 schon zu groß war und die Tabelle der Ausgänge die Klassifikation (slice-673) und den
unbekannten Ausgang (slice-674) voraussetzt.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Fremde Übernahme eines Entwurfs im Ziel, Verwerfen, Abbruch und verlorene Sperre (`PTC-CT-17` (a) bis (j)) —
  [slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md), direkt danach; Ende einer Sperre am Ziel
  ((k)) — [slice-741](slice-741-sperre-am-ziel-endet-von-selbst.md); offener Aufruf nach
  verlorener Lease — [slice-734](slice-734-offenen-aufruf-nach-verlorener-lease-fuehren.md). Bis dahin gilt
  „Unvollständiger `PTC-CT-17`“ aus §3.
- Neue Typen — `WriteGuard`, die Ergebnisse und ihre Angaben stehen seit
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) im Signaturstand.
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
- Zeitgrenze am Connector, Prüfung der Zeitgrenzen beim Start und zu kurzer Rest der Lease (`PTC-CT-28`,
  `PRV-CT-204`, ZL-5, ZL-7) — [slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md), nach slice-734.
- `PRV-CT-146`, `TGT-CT-13`, `TGT-CT-14` und der Keycloak-Connector —
  [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md).
- Wartezeit nach Dauer, `waitingSince` und Meldung bei `STOPPED` ohne `STOP` —
  [slice-688](slice-688-warten-auf-ein-belegtes-ziel.md).
- Warten nach `TRANSPORT_NOT_SECURED` — [slice-721](slice-721-warten-auf-ein-nicht-gesichertes-ziel.md); bis dahin
  der Übergangsfall in §3.
- `AttemptValues` und behaltener Wert — [slice-669](slice-669-werte-eines-auftrags-je-versuch-in-der-bibliothek.md).

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Ausgang:** Freigabe je Zielaufruf, Zustand, Zähler und offener Aufruf je Ergebnis; X-1 bis X-11 und X-26
      sind grün, ihre Mutationen rot.
- [ ] **Grund, Wartezeit und Felder:** X-12 bis X-18 sind grün, ihre Mutationen rot.
- [ ] **Connector-Vertrag und Dokumentation:** X-19 bis X-25 und der Übergangsfall zu `PTC-CT-17` sind grün, ihre
      Mutationen rot. Die Connector-Dokumentation nennt, wann `beforeWrite` zu rufen ist, jedes Ergebnis mit seiner
      Bedeutung, `reasonCodes`, `retryAfter` und welche Felder in `fields` stehen dürfen.

### Abnahme- und Closure-Pflichten

- [ ] Zustands- und Satztabelle: §3 nennt vor `next` → `in-progress` die Matrix und jeden Satz der DoD und der zitierten
      Stellen mit Zelle, Teststufe und roter Mutation oder Ausnahme mit Grund, dazu jede Zeile der Fitness Function der
      zitierten ADRs mit ihrer Teststufe.
      Jeder Satz und jeder Teilfall der Fallkennungen hat eine Zelle oder einen anderen Slice, der ihn auch nennt.
- [ ] Bestand: Die Fälle aus slice-541, 839, 840, 681, 673, 675 und 674 bleiben grün, auch G-1 bis G-4 und der
      Übergangsfall „Rest der Lease und Startprüfung bis slice-716“. Die Übergangsfälle „Ausgang eines Zielaufrufs bis
      slice-678“ aus slice-839 und „Gründe und Felder des Deskriptors bis slice-678“ aus slice-541 ersetzen X-1 bis
      X-18; „Fall → Ziel“ nennt beide (`make umzugsbilanz`).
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

Das Port-Modul `blf-provisioning-api` mit `TargetConnector` und den Connector-Vertrag legt
[slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) an, die übrigen Pfade in
`blf-provisioning` und `blf-provisioning-api`
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) und slice-839; vor
`next/` wird die Tabelle
gegen den Bestand gelesen.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-provisioning/src/main/kotlin/io/github/pt9912/openiam/blf/provisioning/ProvisioningWorker.kt` <!-- d-check:ignore (geplante Datei) --> | update | `WriteGuard`, Folge je Ergebnis, Zähler, Grund, Wartezeit, `visibleUntil`; Freigabe einer Bindung und Prüfung des Deskriptors nach dem Bestand: `fields` mit Nachweis, Form von `reasonCodes` |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) --> | update | `visibleUntil` und Grund am Auftrag, soweit slice-541 sie nicht anlegt |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-144`, `PRV-CT-145` und `PRV-CT-157` ohne die Teilfälle späterer Slices; `PRV-CT-163` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) -->, Fake-Connector | update | Zwei Zielaufrufe je `apply`, jedes Ergebnis mit und ohne `PROCEED`, Entwurf mit Commit, Wartezeit, Fehlertext mit synthetischem Wert |
| Connector-Vertrag des Testkits der Bibliothek und sein Lauf gegen den Fake-Connector | update | `PTC-CT-01` je Feld, `PTC-CT-17` ohne (a) bis (k) und noch ohne Eintrag im Bericht, `PTC-CT-18`; das Testkit zeichnet die Folge aus `beforeWrite` und Zielaufrufen auf |
| `docs/user/eigenen-adapter-schreiben.md`, `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `docs/developer/spec-abdeckung.md` | update | Neue Fälle in `make contract-test`; Matrix neu erzeugt |

Der Slice löst NW-4 (slice-839) ab, soweit danach schon die Freigabe einer Klasse mit Feldern ohne Nachweis scheitert.

Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, C der
Connector-Vertrag am Fake-Connector in `make contract-test`. „Ohne“ und „mit“ heißt: ohne und mit `PROCEED` in dieser
Übernahme; je ein eigener Lauf. Jede Zelle zu `PRV-CT-144` prüft Zustand, `attempts`, `readRetries`, `calls` und
`outcomeUnknown`.

**Ausgang** (`SPEC-677` Nr. 9 a) und b)):

| Zelle | Träger, Fall | Erwartung im regulären Nachweis | Rote Mutation |
|---|---|---|---|
| X-1 `APPLIED` | B, `PRV-CT-144` | Ohne: gelesen, kein Zähler steigt, kein Eintrag in `calls`; fehlt das zu entziehende Mitglied unter gleichem Zugang, `VERIFIED`. Mit: gelesen, ein Versuch. Wechsel des Zugangs: slice-657 | `APPLIED` ohne `PROCEED` zählt einen Versuch; `APPLIED` gilt ohne Lesen als `VERIFIED` |
| X-2 `STOPPED` nach `STOP` | B, `PRV-CT-144` | Zwischen beiden Aufrufen eine neue Sollversion: Der zweite ist nicht gesendet, der Auftrag `DISCARDED`, kein offener Aufruf. War der erste unbekannt: `calls` behält ihn. `STOP` schon beim ersten: kein Versuch; eine abgewiesene Prüfung zählt nach ihrer eigenen Regel; zu kurzer Rest der Lease: slice-716 (ZL-5) | Zweites `beforeWrite` prüft Nr. 2 nicht; `STOPPED` ohne `PROCEED` zählt einen Versuch; Verwerfen leert `calls` trotz unbekannten Ausgangs |
| X-3 `STOPPED` ohne `STOP` | B, `PRV-CT-144` | Ohne: `RETRYABLE`, kein Zähler. Mit: `RECONCILING`, ein Versuch | Ohne `PROCEED` steigt `readRetries`; mit `PROCEED` folgt kein Lesen |
| Belegtes Ziel bis slice-688 | B, Übergangsfall ohne Kennung | `STOPPED` ohne `STOP` mit Grund, länger als 300 s: wie X-3 ohne `PROCEED`, `waitingSince` leer, keine Meldung. In slice-688 ersetzen BZ-1 und BZ-3 den Fall | Zähler steigt; Auftrag endet in `QUARANTINED` |
| Nicht gesichertes Ziel bis slice-721 | B, Übergangsfall ohne Kennung | `UNREADABLE` und `REJECTED` mit `TRANSPORT_NOT_SECURED` vor dem ersten `PROCEED` folgen der allgemeinen Regel ihres Ergebnisses, `waitingSince` leer, keine Meldung `TARGET_NOT_SECURED`. In slice-721 ersetzen TW-1 und TW-3 den Fall | `waitingSince` gesetzt, ohne dass jemand es auswertet |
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
| X-21 Entwurf und Commit | C, `PTC-CT-17` | Ein `PROCEED`, unmittelbar vor dem Commit; nach `STOP` ist das Ziel unverändert, auch nachdem ein anderer seinen eigenen Entwurf übernommen hat | Entwurf bleibt nach `STOP` für andere übernehmbar stehen; fragt vor dem Füllen statt vor dem Commit; übernimmt trotz `STOP` |
| X-22 Nicht gezeigter Inhalt | C, `PTC-CT-17` | Entfernen zweier Inhalte, das Lesen zeigt einen nicht: Der sichtbare ist danach entfernt; blieb der andere ungesendet, ist das Ergebnis nicht `APPLIED` | Meldet `APPLIED`, obwohl ein Teil ungesendet blieb; sendet wegen des nicht gezeigten Inhalts nichts |
| X-23 Vorhandenes Objekt | C, `PTC-CT-17` | Anlage auf ein vorhandenes Objekt: `ALREADY_PRESENT`, Objekt unverändert | Vorhandenes Objekt überschrieben; `APPLIED` gemeldet |
| Unvollständiger `PTC-CT-17` bis slice-733 | C, Übergangsfall ohne Kennung | X-20 bis X-23 laufen in `make test`, ihre Tags nennen `SPEC-678`. Sind alle grün, führt weder der Bericht der Vertragsfälle noch die Matrix `PTC-CT-17` als bestanden, auch nicht an einem Ziel ohne Entwurf; der Lauf nennt (a) bis (k) als ausstehend. In slice-733 ersetzt X-34 den Fall, (k) bleibt bis slice-741 ausstehend | Bericht führt `PTC-CT-17` als `PASS`, sobald X-20 bis X-23 grün sind |
| X-24 Grund und Wartezeit | C, `PTC-CT-18` | Je Fehler des Ziels mit synthetischem Wert in der Antwort: Der Grund fehlt oder steht in `reasonCodes`, der Wert steht in keinem Ergebnis; eine genannte Wartezeit trägt `retryAfter` | Übernimmt den Text des Ziels als Grund; Wartezeit geht verloren |
| X-25 Rang | C, `PTC-CT-18` | Zwei Zielaufrufe, einer vorübergehend, einer unbekannt, in beiden Reihenfolgen: `UNKNOWN` | Vorübergehender Fehler verdeckt einen unbekannten Ausgang |

**Stand bis slice-663:** `PTC-CT-17` gilt als nicht bestanden, und keine Umsetzung hat ihn als Nachweis (`SPEC-678` Nr.
2). Die Bibliothek hält deswegen nichts an. Die Folge ist auf Tests begrenzt: Vor slice-663 führt allein der
Fake-Connector den Vertrag der Bibliothek aus, slice-660 zieht Keycloak erst später um, und vor slice-687 gibt es kein
Release.

**Zustandsraum (vorläufig):**

| Achse | Stände |
|---|---|
| Ergebnis | `APPLIED` · `STOPPED` nach · ohne `STOP` · `ALREADY_PRESENT` · `RETRYABLE` · `REJECTED` · `UNKNOWN` · Ausnahme |
| `PROCEED` in der Übernahme | keines · eines · mehrere; im selben · in einem anderen `apply` |
| Grund | fehlt · deklariert · nicht deklariert · Form ungültig |
| Wartezeit | fehlt · kleiner als das Backoff · größer · über der Höchstwartezeit |
| Feld einer Vorlage | genannt und belegt · genannt ohne Beleg · nicht genannt; je mit und ohne `secret` |
| Zielaufrufe je `apply` | einer · zwei · Entwurf mit Commit |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Ein Reviewer hat X-1 bis X-26 gegen die Spezifikation gelesen; der Bericht liegt
nach der Vorlage unter `docs/reviews/`.

**Start** (`next` → `in-progress`): [slice-674](slice-674-restore-sperre-und-unbekannter-ausgang-der-bibliothek.md)
liegt in `done/`. Über jede vorgelegte ADR, die `SPEC-677` Nr. 9 oder `SPEC-678` Nr. 1 oder Nr. 2 ändert, ist
entschieden. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning`. Der Nutzer hat den Bau am 2027-01-01
freigegeben (erfüllt).

Die Closure von [wave-004-kern](../wave-004-kern.md) ist keine Bedingung. Kein Slice in `in-progress/` ändert eine
Hauptcode-Datei, die auch dieser Slice ändert.

**Bindung nach außen:** in `done/`, bevor [slice-733](slice-733-entwurf-im-ziel-gegen-fremde-uebernahme-schuetzen.md)
beginnt; kein Release der Bibliothek vor slice-687.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Ausgang und Grund gehen nicht in einem Review durch; die
  Naht liegt zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Fall ist nach dem Wortlaut der Spezifikation nicht herstellbar, und die
  Präzisierung verlangt eine neue Entscheidung des Architects.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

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
