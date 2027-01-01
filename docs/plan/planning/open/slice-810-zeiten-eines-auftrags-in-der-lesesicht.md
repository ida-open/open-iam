# Slice slice-810: Zeiten eines Auftrags in der Lesesicht

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-62](../../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f) ·
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) ·
[ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) ·
[ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)

**Berührte Spec-Stellen:** `SPEC-674` Nr. 3 und 3 a) · `SPEC-675` Nr. 5 und 5 f) · `SPEC-679` Nr. 3 und Nr. 4 b) ·
`SPEC-682` (`PRV-CT-228`) · `SPEC-119` Nr. 3 · `SPEC-441` Nr. 4 e) · `SPEC-446` Nr. 3 f) · `SPEC-451` — gelesen, nicht
geändert.

**Verantwortlich:** —

**Autor:** Claude (Planner). **Datum:** 2026-12-26.

---

## 1. Ziel und Abgrenzung

**Ziel:** Eine Fachdomäne sieht je Auftrag, wann er entstand, wann er das Ziel zuerst aufrief, wann er endete und wie
lange die Zielaufrufe dauerten. Das gilt für laufende und abgeschlossene Aufträge. So trennt sie die Zeit am Ziel vom
Warten in der Bibliothek.

**Anlass:** `OrderSummary` nannte allein `waitingSince`, und abgeschlossene Aufträge waren nicht lesbar
([Review](../../../reviews/2026-12-26-auftragszeiten-in-der-lesesicht-spec-review.md)). Der Text der Spezifikation ist
seit dem 2026-12-26 ergänzt; er gehört nicht zum Diff dieses Slice.

**Ist:** Bibliothek und Lesesicht sind noch nicht gebaut. Auftrag, Tabelle und Speicher kommen mit
[slice-541](slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md), die Ausführung mit slice-839,
offener Aufruf und verlorene Lease mit [slice-734](slice-734-offenen-aufruf-nach-verlorener-lease-fuehren.md) und
[slice-716](slice-716-zeitgrenze-und-lease-je-zielaufruf.md), die Leseoperationen mit
[slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md). Vor `next/` wird §3 gegen den
dann gebauten Bestand gelesen.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Teilfall „Fremdes Ende“ aus `PRV-CT-228` — die Stilllegung mit Rest entsteht erst mit
  [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md); dort steht die Zelle (SR-29). Hier entsteht der
  gemeinsame Übergang, der `closedAt` setzt.
- Keine getrennte Summe für Lesen und Schreiben und keine Dauer je Aufruf — die Spezifikation legt eine Summe fest.
- Keine Metrik und kein Audit-Feld — Messwerte gehören nicht in die Beweiskette; eine Verteilung nennt keinen Auftrag.
- Keine Frist für abgeschlossene Aufträge — sie enden mit dem Löschlauf des Mandanten (`SPEC-679` Nr. 4).
- Keine neuen Zeiten für `iam`, keine geänderte Tabelle nach `SPEC-451` und kein geändertes `open-iam-api` — dort sind
  sie leer, 0 und falsch (`SPEC-674` Nr. 3).

## 2. Definition of Done

### Liefer-Punkte

- [ ] **Zeiten am Auftrag:** ZT-1 bis ZT-15.
- [ ] **Abgeschlossene Aufträge lesen:** ZT-16 bis ZT-23.
- [ ] **Dokumentation:** Die Anwenderdokumentation (§3) nennt die Angaben, was `timesComplete` bedeutet, dass ein
      lesender Aufruf zählt, welche Differenz sich auswerten lässt und was nach einem Restore gilt.

### Abnahme- und Closure-Pflichten

- [ ] Jede Zelle aus §3 wird unter ihrer Mutation rot; die Satztabelle stimmt mit dem gebauten Stand überein.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)). Schema und DDL der Integration ändern
      sich.
- [ ] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7 (ZT-19 und ZT-22 unter `referenzanwendung/`): Die
      Closure fährt alle E2E-Targets nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] Signaturstand der Ports nachgezogen, `open-iam-api` unverändert
      ([ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)); `JAV-01` deckt
      `orders`.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/ports/blf-provisioning-api/` <!-- d-check:ignore (geplante Datei) --> | update | fünf Felder an `ProvisioningOrder` und `OrderSummary`; `orders` am `DomainProvisioningPort`; `history` am `OrderStore` |
| `blf/core/blf-provisioning/` <!-- d-check:ignore (geplante Datei) --> | update | Anlage, Worker, gemeinsamer Übergang ins Ende, Übernahme nach abgelaufener Lease, Lesesicht, Speicher |
| `blf/core/blf-provisioning/src/main/resources/META-INF/open-iam/schema/blf-provisioning.yaml` <!-- d-check:ignore (geplante Datei) -->, DDL der Integration | update | fünf Spalten an `blf_prov_order`; Index, siehe Lösung |
| `iam/application/open-iam-provisioning/` | update | Abbildung im `OrderStore` von `iam` (ZT-15) |
| `blf/testing/blf-testing/src/main/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContract.kt` <!-- d-check:ignore (geplante Datei) --> | update | `PRV-CT-228` |
| `blf/testing/blf-testing/src/test/kotlin/io/github/pt9912/openiam/blf/testing/ProvisioningLibraryContractTest.kt` <!-- d-check:ignore (geplante Datei) -->, Beispiel-Fachdomäne mit ihrem `OrderStore` | update | Lauf gegen Bibliothek und Fake-Connector mit fester Dauer je Aufruf; steuerbare monotone Quelle |
| `referenzanwendung/src/durchstich/` | update | Träger P: ZT-19 und ZT-22 an PostgreSQL |
| `tools/repo/ports/signaturstand.txt` | update | `make port-signaturen-schreiben` |
| `docs/user/ressourcen-provisionieren.md` <!-- d-check:ignore (geplante Datei) --> | update | dritter Liefer-Punkt |
| `harness/README.md` §Sensors, `harness/sensors/durchstich.md` | update | Beschreibung der Läufe an PostgreSQL |
| `docs/developer/spec-abdeckung.md`, `stempel/` | update | schreibt der Lauf |

**Lösung:**

- **Messen:** Der Worker nimmt die Dauer aus einer monotonen Quelle, die sein Konstruktor als Parameter mit der
  Voreinstellung `System::nanoTime` erhält. Um `beforeWrite` hält er die Messung an. Die Summe rundet er erst beim
  Speichern auf ganze Millisekunden.
- **Speichern:** Zeiten gehen allein mit einem Schreiben mit, das der Auftrag ohnehin bekommt. Der Worker verwirft
  seine Werte erst nach dem bestätigten Commit. Nach `OUTCOME_UNKNOWN` liest er den Auftrag und erkennt an der
  `version`, ob sie schon stehen.
- **Ende:** Ein Übergang setzt `closedAt` für `VERIFIED` und `DISCARDED`, gleich wer ihn auslöst. Beendet er eine
  Bearbeitung ohne das Ergebnis ihres Workers, setzt er `timesComplete` auf falsch; ebenso die Übernahme nach
  abgelaufener Lease.
- **Index:** Mandant, Ressource, `desiredVersion`, `orderId` an `blf_prov_order`. Er beginnt mit den Spalten, über die
  `byResource` sucht: Der Bau erweitert dessen Index, statt einen zweiten anzulegen. Führt `byResource` dort den
  Zustand, bleibt sein Index bestehen, und der Bau nennt in §7, warum es zwei sind.
- **Ordnung:** `desiredVersion` fällt, `orderId` steigt. Der `RecordStore` kehrt mit `descending` die ganze Ordnung um
  und kennt keine Richtung je Spalte. `history` liest deshalb je `desiredVersion` aufsteigend nach `orderId` und sucht
  danach die nächstkleinere mit `descending` und `limit` 1. Das kostet eine Suche je `desiredVersion` auf der Seite.
- **`cursor`:** Er nennt `desiredVersion` und `orderId` des letzten Auftrags. `orders` nimmt ihn allein an, wenn
  dieser Auftrag zur Ressource gehört.

**Aufwand:** höchstens 33 Byte Nutzdaten je Auftrag, keine weitere Transaktion und keine weitere Sperre.

**Matrix.** Träger B ist der Vertragslauf der Bibliothek mit Beispiel-Fachdomäne und Fake-Connector in `make test`, P
derselbe Fall an PostgreSQL in `make e2e-embedded`, I der Lauf mit `iam` in `make test`. Ohne andere Angabe gehört
jede Zelle zu `PRV-CT-228`, je Lauf mit steuerbarer Uhr und steuerbarer monotoner Quelle.

| Zelle | Träger, Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| ZT-1 | B: Anlage bei T0, Übernahme bei T0 + 40 s, erster Aufruf `read` | `createdAt` T0, `firstTargetCallAt` T0 + 40 s, `closedAt` der Zeitpunkt des Übergangs, `timesComplete` wahr | `firstTargetCallAt` erst beim ersten `PROCEED` gesetzt; `createdAt` bei der Übernahme gesetzt |
| ZT-2 | B: `read` 200 ms, `apply` 800 ms mit 500 ms in `beforeWrite`, `read` 100 ms | `targetTime` 600 ms | Zeit in `beforeWrite` zählt: 1100 ms |
| ZT-3 | B: wie ZT-2, die Uhr springt während `apply` um eine Stunde zurück | `targetTime` 600 ms | Dauer aus zwei Werten von `Clock` |
| ZT-4 | B: erste Übernahme endet nach einem `read` von 200 ms mit `UNREADABLE`, die zweite gelingt | Dauern addiert, `firstTargetCallAt` aus der ersten | letzte Übernahme ersetzt die Summe; jede überschreibt den ersten Aufruf |
| ZT-5 | B: `apply` mit `UNKNOWN` nach 35 s | 35 s zählen | allein bekannte Ausgänge zählen |
| ZT-6 | B: Ende in `VERIFIED` und in `DISCARDED` | `closedAt` je der Zeitpunkt des Übergangs | `closedAt` allein bei `VERIFIED` |
| ZT-7 | B: in `PENDING` vor jeder Übernahme überholt | `DISCARDED`, `firstTargetCallAt` leer, `targetTime` 0, `timesComplete` wahr, `closedAt` gesetzt | Ende setzt `firstTargetCallAt`; Ende ohne Übernahme setzt `timesComplete` auf falsch |
| ZT-8 | B: erster `read` `UNREADABLE` mit `CONNECTOR_RETRYABLE` und, eigener Lauf, `CONNECTOR_PERMANENT_FAILURE` | vor jeder weiteren Übernahme nennen `orders` und `openOrders` ersten Aufruf und Summe, `timesComplete` wahr, `closedAt` leer | Zeiten allein nach gelungenem Aufruf gespeichert; erst mit der nächsten Übernahme |
| ZT-9 | B: erster `apply` `STOPPED` und, eigener Lauf, `UNKNOWN` | wie ZT-8 | Zeiten bei `STOPPED` bzw. `UNKNOWN` nicht gespeichert |
| ZT-10 | B: die erste schreibende Transaktion nach dem `read` wird zurückgerollt, die nächste gelingt | `firstTargetCallAt` ist der des `read`, seine Dauer zählt einmal | Werte vor dem Commit verworfen |
| ZT-11 | B: wie ZT-10, der Commit wirkt, sein Ausgang ist `OUTCOME_UNKNOWN` | wie ZT-10 | Dauer erneut addiert |
| ZT-12 | B: die Instanz endet während des ersten `read`, eine andere übernimmt nach Ablauf der Lease, die erste kehrt zurück | `timesComplete` falsch, auch nach `VERIFIED`; Summe allein aus der zweiten | Kennzeichen nicht gesetzt; späte Rückkehr trägt nach; das Ende setzt es auf wahr |
| ZT-13 | B: im Lauf ZT-1 jedes Schreiben des Auftrags mitgelesen | jedes ändert außer den Zeiten mindestens eine weitere Angabe | Speichern nach jedem Aufruf |
| ZT-14 | B: Warten zwischen zwei Lesungen, `list` und ein Lesen ohne Auftrag | `targetTime` zählt keines davon; Zusatz nach `SPEC-674` Nr. 3 | Dauer vom ersten bis zum letzten Aufruf gemessen; jede Messung am Connector zählt |
| ZT-15 | I: Auftrag von `iam` über seinen `OrderStore`; Zusatz nach `SPEC-674` Nr. 3 | `createdAt` ist das nach `SPEC-451`, `firstTargetCallAt` und `closedAt` leer, `targetTime` 0, `timesComplete` falsch, vor und nach einem Lauf; die Tabellen bleiben unverändert. `history` endet mit einer Ausnahme und liest nichts | `timesComplete` wahr; `createdAt` aus der Uhr beim Lesen |
| ZT-16 | B: Ressource mit je einem Auftrag in `VERIFIED`, `DISCARDED` und `PENDING`, `limit` 1 | genau diese drei, höchste `desiredVersion` zuerst | Filter auf offene Zustände |
| ZT-17 | B: zwischen zwei Seiten entsteht ein Auftrag mit höherer `desiredVersion` und, eigener Lauf, einer mit der des `cursor` und kleinerer `orderId` | die drei früheren je einmal, der neue fehlt | Seite über einen Versatz statt über den `cursor` |
| ZT-18 | B: wie ZT-17 mit gleicher `desiredVersion` und größerer `orderId` | die drei früheren und der neue je einmal | `cursor` vergleicht allein `desiredVersion` |
| ZT-19 | P: Seiten über drei Werte von `desiredVersion` mit je zwei Aufträgen, `limit` 1 und 3; `orderId` mit gesetztem höchstem Bit | feste Ordnung nach `SPEC-441` Nr. 4 e), jeder Auftrag einmal | `orderId` mit Vorzeichen verglichen; `descending` über beide Spalten |
| ZT-20 | B: mit `READ` `limit` 0 und, eigener Lauf, `cursor` einer anderen Ressource | `SCHEMA_VALIDATION_FAILED` | `limit` nicht geprüft; fremder `cursor` angenommen |
| ZT-21 | B, für `iam` I: ohne `READ`, `iam`, unbekannte Ressource, Ressource eines anderen Mandanten, auch mit `limit` 0 | `ACCESS_DENIED`, in allen Fällen gleich | `limit` vor dem Recht geprüft; Mandant nicht geprüft |
| ZT-22 | P: die fünf Angaben offen und abgeschlossen gespeichert und gelesen | leere bleiben leer, Zeitpunkte und Millisekunden unverändert; Zusatz nach `SPEC-679` Nr. 3 | leerer Zeitpunkt als 0 gespeichert |
| ZT-23 | B: nach dem Ende der Ressource (`SPEC-679` Nr. 4 f)), Quellobjekt gelöscht | `resource` leer, `orders` nennt die abgeschlossenen weiter, ohne Feldwert und Kennung des Ziels | Suche über den Bestand der Ressourcen; `operations` in der Sicht; Zeiten mit den Angaben geleert |

**Satztabelle:**

| Satz | Ausgang |
|---|---|
| DoD Zeiten / Abgeschlossene Aufträge / Dokumentation | ZT-1 bis ZT-15 / ZT-16 bis ZT-23 / Review |
| `SPEC-674` Nr. 3: `createdAt` in der anlegenden Transaktion, von `Clock`; für `iam` nach `SPEC-451`, übrige leer, 0, falsch | ZT-1; ZT-15 |
| ebenda: keine Entscheidung der Bibliothek hängt an diesen Angaben | Ausnahme: kein Fall zeigt das Fehlen einer Abhängigkeit; Review |
| `firstTargetCallAt`: vor dem ersten `read` oder `apply`, gleich wie er ausgeht | ZT-1, ZT-4, ZT-8, ZT-9 |
| `closedAt`: Übergang nach `VERIFIED` oder `DISCARDED`; danach ändert sich nichts | ZT-6, ZT-7; späte Rückkehr nach dem Ende: [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-29) |
| `targetTime`: Summe, auch gescheiterte und unbekannte; ohne `beforeWrite`; ohne Warten, `list` und Lesen ohne Auftrag; monotone Quelle | ZT-2 bis ZT-5, ZT-14 |
| Speichern: mit dem nächsten Schreiben, spätestens am Ende der Bearbeitung; keine eigene Transaktion | ZT-8, ZT-9, ZT-13 |
| Speichern: gescheiterte Transaktion, unbekannter Ausgang, keine Dauer doppelt | ZT-10, ZT-11 |
| `timesComplete`: beim Anlegen wahr; falsch auf Dauer nach abgelaufener Lease | ZT-1, ZT-7; ZT-12 |
| `timesComplete`: sonst eine Bearbeitung ohne das Ergebnis ihres Workers beendet | [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-29) |
| `SPEC-674` Nr. 3 a): `history` in der Ordnung von `orders`; für `iam` ruft es niemand auf; ein eigener Speicher setzt beides um | ZT-16 bis ZT-19, ZT-15; Beispiel-Fachdomäne |
| `SPEC-675` Nr. 5 f): Recht wie `resource`, dann `limit`; auch zu einer entfallenen Ressource | ZT-20, ZT-21, ZT-23 |
| ebenda: jeder gespeicherte Auftrag, Ordnung, keiner doppelt, keiner fehlt; `cursor` ohne Auftrag der Ressource | ZT-16 bis ZT-20 |
| ebenda: Deutung der Zeiten, Unterschied der Uhren, Restore | Ausnahme: beschreibt die Auswertung; Dokumentation, Review |
| `SPEC-679` Nr. 3: gespeicherte Angaben; Nr. 4 b): Zeiten bleiben, wenn `operations` geleert wird | ZT-22; ZT-23 |
| `PRV-CT-228` | ZT-1 bis ZT-13, ZT-16 bis ZT-18, ZT-20, ZT-21, ZT-23; „Fremdes Ende“ [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) (SR-29) |
| [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md), Fitness Function, `ARCH-NEG-38`, `ARCH-NEG-39` | `make architecture-check`; keine neue Kante |
| [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md), Fitness Function, Testkit `PRV-CT-01` bis `PRV-CT-27`, `PTC-CT-01` bis `PTC-CT-05` | `make test`, Bestand bleibt grün |
| [ADR-0120](../../adr/0120-provisionierung-als-optionale-blf-bibliothek.md) und [ADR-0091](../../adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md), Fitness Function, Signaturstand | `make port-signaturen-check`, §2 |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Stand der Freigabe:** Der Nutzer hat nach Angabe des Koordinators am 2026-12-26 den Text der Spezifikation und
diesen Plan freigegeben. Den Bau hat er noch nicht freigegeben.

**Start** (`next` → `in-progress`): Der Nutzer hat den Bau freigegeben, und das Planreview ist bestanden und
eingearbeitet. [slice-656](slice-656-lesesichten-bericht-und-fehlender-connector-der-zielbindungen.md) liegt in
`done/`. Kein Slice in `in-progress/` nennt in §3 `blf-provisioning` oder `open-iam-provisioning`.

**Bindung nach außen:** in `done/`, bevor [slice-657](slice-657-zugangsdaten-je-zielbindung-zuordnen.md) beginnt; kein
Release der Bibliothek vor [slice-687](slice-687-zielbindung-ohne-ressourcenklassen.md).

**Berührungen:**

- [slice-660](slice-660-iam-provisionierung-auf-die-bibliothek-umziehen.md) liegt davor und baut den `OrderStore` von
  `iam` ohne die fünf Felder; ZT-15 ergänzt sie.
- [slice-659](slice-659-zielbindungen-abloesen-und-stilllegen.md),
  [slice-697](slice-697-zielbindung-mit-rest-stilllegen.md) und
  [slice-802](slice-802-warten-wenn-die-fachdomaene-nicht-antwortet.md) liegen danach. 659 und 697 beenden Aufträge
  über denselben Übergang und erben `closedAt`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Die Zeiten am Auftrag gehen zuerst, `orders` und `history` folgen; die Naht liegt
  zwischen den ersten beiden Liefer-Punkten.
- `in-progress` → `open` (blockiert): Ein Weg beendet eine Bearbeitung, ohne dass der Auftrag geschrieben wird. Dann
  sind die Zeiten ohne eigene Transaktion nicht lesbar, und der Architect entscheidet.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Viele Werte von `desiredVersion` mit je einem Auftrag kosten je Seite so viele Suchen wie Zeilen; eine Seite mit
  1000 Aufträgen dauert spürbar. — **Ausgang:** bei der Closure.
- Eine schon angelegte Entwicklungstabelle braucht die Spalten nachträglich. Es gibt noch kein Release, das sie führt.
  — **Ausgang:** bei der Closure.
- Rundet der Worker je Aufruf statt je Speichern, verschwinden viele Aufrufe unter 1 ms aus der Summe. — **Ausgang:**
  bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register (vorhandene `BEO-<KUERZEL>/<slug>` **zitieren** statt neu
formulieren — sonst zählt das Register zwei Namen getrennt) ·
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln (das
Feld `liegt in` steht **nur**, wenn mit diesem Slice wirklich etwas verkörpert
wurde; Feld und Zielort auf **einer** Zeile, Sektionsangabe innerhalb der
Backticks). Ging der Gegenstand an einen anderen Slice oder entfiel er, trägt
diese Sektion die Zeile `Gegenstand:` mit Kennung oder Grund und jedes Risiko
aus §6 seinen Ausgang; die Liefer-Punkte der DoD bleiben leer
(`modul-05-planning-harness.md` §Ein Slice, dessen Gegenstand ein anderer
übernimmt).

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`); der Slice ändert `blf-provisioning-api`,
`blf-provisioning`, `open-iam-provisioning`, Testkit, Referenzanwendung und Anleitung.

**Vorgelagert — offene Beobachtungen sichten:** Beim Anlegen gesichtet am 2026-12-26, beim Start gegen das
[Register](../observations/README.md) zu wiederholen: `BEO-ALL/double-und-adapter-weichen-an-randform-ab` (Ordnung der
`orderId`; ZT-19 läuft deshalb an PostgreSQL).

Alle berührten Sub-Areas GF.
