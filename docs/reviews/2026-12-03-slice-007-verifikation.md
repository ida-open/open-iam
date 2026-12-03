# Verifikation slice-007: Nachweise zu Messaging-Brokern, Integrationen und Transportprofil — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), den Plan (§1, §3,
§6), den Review-Report `docs/reviews/2026-12-03-slice-007.md` (F-1 bis F-16) und
[LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates),
[LH-RB-14](../../spec/lastenheft.md#lh-rb-14--orientierung-an-dsgvo-und-bsi-vorgaben),
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse). Gegenstand: `64d47e0d`, `00172686`,
`bbdf50ba`, `e4078261`, `20b75646`, die Einarbeitung des Reviews in `6c6ecf9e` und die Entscheidung von w1 in
`be537861`.

**Vorbehalt:** gleiche Maschine, anderer Kontext. Der Bauer ist ein w3-Subagent, der Verifier ein w3-Subagent in
frischem Kontext. Der Verifier hat weder gebaut noch reviewt und kein Docker gestartet; keine Probe ist wiederholt.
Zahlen und Pins sind gegen die abgelegten `ausgabe.txt`, `jars.sha256` und Skripte gelesen (lesen, nicht fahren).
Gefahren sind `make docs-check-host`, `make compose-pin-check` und `make environment-check-repo`. Ein Sensor-Beleg des
Bauers zu `make gates` (Exit 0) lag nicht als Datei vor; `make gates` ist nicht gefahren.

**Stand:** `be537861`, zugleich `origin/main` bei Beginn. Arbeitsbaum detached, außerhalb des Repos.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Die Liefer-Punkte der DoD sind im Stand erfüllt, soweit sie vor der Closure prüfbar sind. Die Zahlen von
Text und Ausgabe stimmen (keine Abweichung gefunden), alle Images und Bibliotheken tragen einen Pin, die Befunde des
Reviews sind bis auf Reste eingearbeitet. DoD-Zeile 1 bleibt bis zur Annahme von
[ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) (`Proposed`) offen.
Ein MEDIUM: Der erste Lauf von `p6` brach ohne Meldung ab, die abgelegte Ausgabe ist die des zweiten, und weder §6
noch das README sagen es.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 1 | 3 | 5 |

## Befunde

| # | Stufe | Pfad · Anker | Befund |
|---|---|---|---|
| V-1 | MEDIUM | `docs/plan/adr/belege/0058/README.md` (P6), `slice-007-…md` §6 | Klasse „Beleg eines flackernden Standes“: `p6` brach beim ersten Lauf nach dem Anlegen der Topics ohne Fehlermeldung ab, die Ursache ist nicht gefunden, der zweite Lauf lief durch, und die abgelegte `ausgabe.txt` (Lauf 08:19:06Z) ist die des zweiten. README, Skript und §6 nennen den Abbruch nicht (gesucht: „brach“, „abgebrochen“, „erster/zweiter Lauf“, „flackert“ in README, `p6`, Plan, [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md), Anwenderdoku: kein Treffer); `p3` legt dagegen `ausgabe-lauf1.txt` ab und benennt zwei Läufe. Ohne Vermerk belegt der zweite Lauf einen Stand, dessen Wiederholbarkeit unbekannt ist; die Aussagen zu Kafka (`SPEC-430` Nr. 5 und Nr. 8: `Read` genügt, 80 von 80 bei Verlust des Führenden und des Koordinators) stützen sich auf ihn. Fix an Plan §6 als Risiko „flackert“ mit Ausgang und Trigger (wiederholt sich: Probe mit Wiederholung 3 von 3 oder Ursache klären) und im README von P6 ein Satz zum ersten Lauf. |
| V-2 | LOW | `spec/specification.md` `SPEC-431` Nr. 8 und `THR-058` („Nicht verhindert“); `docs/user/betrieb-messaging.md` (NATS, Absatz nach Nr. 3) | F-1 des Reviews ist in [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) eingearbeitet (Verlustbedingung „beide Halter gleichzeitig“, gemeinsamer Stromausfall und Ausfall mit zeitlichem Abstand als „nicht gefahren“, Trigger 4); die drei Texte, die ein Betreiber liest, sagen weiter „und danach der andere Halter ausfällt, bevor jener aufgeholt hat“ und nennen die Grenze „nicht gefahren“ nicht. `p4` S3 setzt beide Ausfälle im selben Schritt (Skript: `kill_ A; revert A; kill_ L`), also gleichzeitig, nicht „danach“. Der Leser der Spezifikation hält die Bedingung für vollständig und für gefahren. |
| V-3 | LOW | `p4-nats-quorum/ausgabe.txt` A „ohne Mehrheit: keine Antwort (leere Ausgabe; Exit 0 )“ | Rest von F-7: „Antwort bleibt aus“ belegt allein die leere Ausgabe; der Austrittscode 0 eines Aufrufs mit Frist 8 s ohne Antwort ist nicht erklärt (Skript: `${PIPESTATUS[0]}` in `$( … )`), und das README sagt „bleibt aus“ ohne diesen Vorbehalt. Die Folge 2 im Stream (Zustand danach: 3 Nachrichten) stützt die Aussage mittelbar. |
| V-4 | LOW | `spec/specification.md` `SPEC-431` Nr. 7 a) („die Probe wird je Release mit der gepinnten Version des Servers wiederholt“) | Eine Zusage ohne Träger: Kein Gate fährt die Proben (`harness/README.md` §Sensors: „kein Gate“), und weder die Zeile von `wave-006-adapter` noch die von `wave-008-release` nennt die Wiederholung (gesucht in der Roadmap: nur `MSG-CT` und `SEC-17` bei `wave-006-adapter`). Bis der Vertragsfall `MSG-CT` liegt, hält die Zusage niemand. |
| V-5 | INFO | `p4/run.sh`, `p5/run.sh`, `p6/run.sh` (`od`, `seq`, `head`, `sleep`) | F-5 ist behoben: Kein Skript ruft am Rechner `jq`, `bc` oder `sha256sum` (gesucht: nur `docker exec … jq` im Image und `sha256sum` in `docker run … $IMG`); `make environment-check-repo` grün (31 von 31), `make compose-pin-check` grün (11 Image-Zeilen). `od`, `seq`, `head`, `sleep` stehen in keinem Inventar; Coreutils wie bei den früheren Proben, in `AGENTS.md` §3.1 nicht ausdrücklich ausgenommen. |
| V-6 | INFO | `p5/ausgabe.txt` (07:57:40Z), `p4/ausgabe.txt` (07:59:55Z) | Die Läufe von `p5` und `p4` können sich überschnitten haben (Containernamen und Netze sind verschieden, `slice007-natsc` und `slice007-nats`). Die Messzeiten (12,4 s in `p4` A, 1001 und 3001 ms in `p5` E) gelten dann unter gemeinsamer Last; nicht entscheidbar aus den Dateien. Der Text nennt sie als „gemessen“, nicht als Grenzwert. |
| V-7 | INFO | Plan §6; `belege/0058/README.md`; [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) Trigger 3 | Reste von F-11, F-14, F-15: Das Risiko „Stromausfall nicht herstellbar“ trägt „bei Closure“ als Ausgang, obwohl P4 und [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) ihn tragen; der dritte Trigger von [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) teilt den von [ADR-0058](../plan/adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md), nennt aber keinen Träger; das README von `belege/0058` nennt [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) nicht zurück. Alle drei liegen vor der Closure und sind dort aufzulösen. |
| V-8 | INFO | `belege/0057/README.md` (P2) | Das Skript nutzt für das Aufräumen `alpine@sha256:f59abe65…`; die Tabelle des README nennt das Image nicht. Gepinnt ist es. |
| V-9 | INFO | [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) „Fitness Function“ | „Keine“ ist ausdrücklich benannt (Einstellung nicht prüfbar, Probe ist kein Gate); die Spezifikation und `THR-058` stehen bis zur Annahme der ADR voraus (Plan §3 sagt es). Rolle: Architect / Operator. |

## DoD Zeile für Zeile

Die Verifikation setzt kein Kästchen; „bestätigt“ ist das Ergebnis dieser Prüfung. Kein Slice bewegt.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| (1) | Je Punkt der Liste in §1 ein Ausgang | Die vier Punkte tragen einen Ausgang in §3: NATS Bestätigung und Führung „gemindert“ (`SPEC-431` Nr. 8; `p4` A, F1 bis F3), Stromausfall „hingenommen“ ([ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md), `Proposed`), Kafka und NATS-Rechte „gemindert“, Micronaut „gemindert“, TLS „gemindert“ mit „abweichend“ am Abgleich. Die Hinnahme gilt mit Annahme der ADR; kein Folge-Slice nötig | **nicht bestätigt** bis zur Annahme von [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) (wie slice-008/009/018/029/030); alle anderen Ausgänge stehen |
| (2) | Jeder Nachweis als Probe unter `belege/` mit gepinntem Image bzw. Version | Alle fünf Proben: `p4` Server `nats@sha256:4b83…`, Box `natsio/nats-box@sha256:5162…`; `p5` dazu `eclipse-temurin@sha256:c861…`, `jnats` 2.27.0 mit `jars.sha256` (3 Zeilen); `p6` `apache/kafka@sha256:77e3…`, `kafka-clients` 4.3.1, `jars.sha256` (6 Zeilen); `0030/p2` JDK-Digest und `jars.sha256` (34 Zeilen), `maven@sha256:99e6…` in allen `fetch.sh`; `0057/p2` zwei `gradle@sha256`, `alpine@sha256`, Micronaut 5.2.26, Spring Boot 4.2.0, KSP 2.3.15 als Parameter. Digests in Skript und README stimmen (je gleiche Zeichenkette, 64 Hex); keine Version mit Bereich (`pom.xml`, `build.gradle.kts`). Grenze: die Signatur der Jars ist nicht geprüft und so benannt; Maven-/Gradle-Transitive von `0057/p2` tragen keine Prüfsumme | bestätigt, mit V-1 für `p6` (Stand des Laufs) |
| (3) | Spezifikation und ADRs entsprechen den Ergebnissen | Zahlen und Aussagen gegen die Ausgaben (unten); Abweichung in V-2 (Grenze „nicht gefahren“ fehlt in Spec und Doku), V-4 | bestätigt, mit V-2, V-4 |
| (4) | `make gates` grün | Nicht gefahren, Beleg des Bauers (Exit 0) nicht eingesehen. Alle geänderten Dateien liegen unter `docs/` und `spec/`; die Durchstich-Targets verlangt [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) damit nicht. Eigene Läufe: `make docs-check-host` Exit 0, 894 Dateien, 0 Befunde; `make compose-pin-check` Exit 0; `make environment-check-repo` Exit 0 | teils (kein eigener `make gates`-Lauf) |
| (5) | Review, Report liegt vor, kein Self-Review | `docs/reviews/2026-12-03-slice-007.md` (w2, anderer Kontext, 0 HIGH, 5 MEDIUM, 6 LOW, 5 INFO); Einarbeitung in `6c6ecf9e` und `be537861` (Tabelle unten) | bestätigt |
| (6) | Doku-Update bei öffentlichem Vertrag | `docs/user/betrieb-messaging.md` trägt Rechte zum Empfang bei Kafka und die Folge des Schreibzeitpunkts bei NATS; Grenze „nicht gefahren“ fehlt (V-2) | bestätigt, mit V-2 |
| (7) | Closure-Notiz mit Lerneintrag | §7 „Offen.“ | nein (offen) |
| (8) | Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ in §7 | nicht geschrieben; V-1 (flackernder Beleg) wäre ein Kandidat neben `beleg-und-gelaufener-stand-getrennt` | nein (offen) |
| (9) | Jedes Risiko aus §6 mit Ausgang | beide „bei Closure“; V-1 fehlt als Risiko | nein (offen) |
| (10) | Paarungen (Anker, Folge-Slice, Register) | nicht prüfbar vor der Closure | nicht prüfbar |

Keine DoD-Zeile sagt Ungebautes zu: §1 schließt „Umsetzung in Code“ aus, die Liste „Benannt statt gebaut“ nennt
Produktcode, Adapter, Compose-Dateien und Gates; die DoD verlangt allein Proben, Spec, ADR, Review, Doku (Register
`dod-sagt-ungebautes-zu`: Zeile für Zeile verglichen, keine Zeile widerspricht). `SPEC-431` Nr. 7 a) sagt je Release
wiederholte Probe zu (V-4), das steht in der Spec, nicht in der DoD.

## Zahlen und Pins gegen die abgelegten Ausgaben

Gesucht wurde jede Zahl der Texte (README,
[ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md), Plan, `SPEC-430` bis
`SPEC-432`, `SPEC-267`, `SPEC-251`,
Anwenderdoku) in der Ausgabe. **Keine Abweichung zwischen Text und Ausgabe gefunden.**

| Zahl | Ausgabe | Text |
|---|---|---|
| p4 A: 7,49 s | steht in der Ausgabe nicht mehr; sie führt „n1 läuft nach 6.1 s weiter“ und „Antwort nach 12.4 s“ (Folge 3) | kein Text nennt 7,49 s oder 12,4 s (gesucht in `spec/`, `docs/` ohne Reports); der Review-Report nennt 7,49 s vom früheren Lauf, das ist der Stand vor dem Neulauf |
| 10 von 10 (S1, S2) | `nachrichten: 10, letzte_folge: 10` | README P4 „zehn von zehn“, [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) „alle zehn“ |
| 0 von 10 (S3), S4 10 | `nachrichten: 0`, „Folge 1 lesbar: 0“; S4 10 und 1 | README „null Nachrichten“, [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) „null Nachrichten“, „zehn (S4)“ |
| Führung F1 bis F3 | `n3`, `n3`, `n1` (jeweils der Knoten mit allen fünf, nie der zurückliegende) | README „führt der Knoten mit allen fünf Ereignissen“; keine Nennung eines Namens |
| Zustand A | 3 Nachrichten (`alle-1`, `ohne-mehrheit`, `spaet`) | README „ein Versand ohne Antwort kann später dennoch im Stream stehen (A, Folge 2)“ |
| p5 E: 1001/3001 ms | 1001 ms bei 1 s, 3001 ms bei 3 s; Abruf nach `nak(3 s)` 3001 ms; Zustellung 63 bei `maxDeliver` -1, `inactiveThreshold null` | `SPEC-431` Nr. 7 c) „gemessen nach 1001 ms … 3001 ms“, „über 60 hinaus“, „trägt keinen `inactive_threshold`“ |
| p5 F: 503/10008 | `JetStreamApiException … [apiErrorCode=10008, errorCode=503]`; Versand `IOException` nach 5001 ms | `SPEC-431` Nr. 7 d), README P5 |
| p5 G: 80 von 80 | „empfangen verschieden: 80; mehrfach: 0; fehlend: []“, „Fehler 12x … 503 No Responders“ | Texte nennen 80 von 80 und „503 No Responders“, keine Fehlerzahl |
| p6 D: 80 von 80 | beide Fälle 80, mehrfach 0; `TimeoutException` 3x bzw. 1x, `retriable=true` | `SPEC-430` Nr. 8 b) „mit wiederholbaren `TimeoutException`s“ |
| p6 B | u1 bis u5 je 20 empfangen und festgeschrieben; u3 `GroupAuthorizationException` | `SPEC-430` Nr. 8 c) „`Read` auf Topic und Gruppe genügt“ (u5 fährt es), README „fünf Stufen“ |
| `0030/p2` | je Client `standard`, `profil`, `brainpool`: „außerhalb des Profils (0)“ in `profil` und `brainpool` (je 5 Listen, nichtnull 0); Brainpool-Werte stehen nicht im `ClientHello`; CCM-Suiten in „Suiten des Profils, die die Plattform nicht kennt“ | README P2 und `SPEC-251` Nr. 28 („abweichend … Brainpool, CCM … JDK 25 nicht gefahren“) |
| `0057/p2` | A: `StartupEvent` mit Server aus, `ServerStartupEvent` mit Server an, Exit 1 bei Fehler; B: Micronaut JDK 21 scheitert beim Auflösen, Spring Boot auf vier Achsen Exit 0 | README P2, `SPEC-432` Nr. 5 und Nr. 8 |

Jars: `jars.sha256` hat 3 (p5), 6 (p6) und 34 Zeilen (`0030/p2`); `bcprov-lts8on-2.73.13.jar` trägt in p5, p6 und
`0030` dieselbe Summe (`a0c940ec…`).

## Befunde des Reviews: Stand im Verifikationsstand

| Review | Stand | Beleg |
|---|---|---|
| F-1 | ADR ja, Spec und Doku nein | [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) Kontext, Tabelle, Trigger 4; Rest: V-2 |
| F-2 | behoben | [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md) „Stufe und Weg“ (Wortlaut wie [ADR-0089](../plan/adr/0089-vernichtung-des-tresorschluessels-beim-betreiber-wechsel-der-zeile-wartet.md), gegen [LH-QA-12](../../spec/lastenheft.md#lh-qa-12--threat-model-abdeckung-und-security-gates) und `SPEC-114` Nr. 4 gelesen: geprüfte Gegenmaßnahme oder befristete signierte Akzeptanz, höchstens 90 Tage, einmal verlängerbar, blockiert das Release-Gate); Roadmap `wave-008-release`: „ebenso `THR-058` ([ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md), Abschnitt „Stufe und Weg“)“ |
| F-3 | behoben | `be537861`: `SPEC-431` Nr. 7 a) liest das Subject aus dem Text, fail-closed, Probe je Release (V-4) |
| F-4 | behoben | `be537861`: `SPEC-267` Nr. 1 b) und `SPEC-251` Nr. 28 „abweichend (Grund … Security Owner entscheidet, `SPEC-202` Nr. 10)“, „JDK 25 nicht gefahren“; „konform, soweit“ zurückgenommen (gesucht: kein Treffer für Broker und Workflow-Engine) |
| F-5 | behoben | V-5 |
| F-6 | behoben | README 0030 nennt die Ausnahme nicht mehr; Brainpool-Fall in `ausgabe.txt` |
| F-7 | teils | Fristen als „Abstand etwa 3 s“, `inactiveThreshold=null`; Rest: V-3 |
| F-8 | behoben | `p6` B u5 (Topic nur `Read`, Gruppe nur `Read`) |
| F-9 | behoben | Plan-Kopf nennt [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) und [ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md); §3 nennt vier ADRs, „nur Abschnitt „Belege““; Diff: [ADR-0030](../plan/adr/0030-pkcs1-v15-signaturen-in-zertifikatsketten.md) 3, [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md) 4, [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md) 3, [ADR-0058](../plan/adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md) 3 Zeilen, [ADR-0055](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md) unberührt |
| F-10 | behoben | Tabelle P1 bis P6 ohne Leerzeile |
| F-11 | offen bis Closure | V-7 |
| F-12 | bleibt INFO | V-9 |
| F-13 | bestätigt kein Befund | [ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md): die Änderung von slice-007 ist die Zeile „Belege“ (Nachzug, `bbdf50ba`); Status und Entscheidung stammen aus anderen Commits |
| F-14 | teils | gemeinsamer Trigger mit [ADR-0058](../plan/adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md) benannt; Träger fehlt (V-7) |
| F-15, F-16 | teils | V-7; „Was nicht belegt ist“ steht in den READMEs, §6 führt die Lücken mit Träger-Vorschlag und Trigger für das JDK |

## Ausgang je Punkt, Form, Straten

- **Ausgang je Punkt** (Baseline-Regelwerk `modul-04-adrs.md` §Bedrohung, Grenze, Ausgang): `THR-058` ist
  „hingenommen“ mit ADR (Bezug [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [`LH-QA-02`](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
  [`LH-QA-08`](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), Re-Evaluierungs-Trigger, Grenze
  `ARC-104`,
  `ARC-105`); die übrigen Punkte „gemindert“ mit Kriterium und Beleg. Ein „offen“ ohne Slice in `open/` kommt nicht vor.
- **[ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md):** MADR-Form,
  drei Alternativen A bis C mit Pro und Contra, `Bezug:` aufwärts (`LH-*`) und
  [ADR-0058](../plan/adr/0058-dauerhaftigkeit-versandter-ereignisse-im-broker.md),
  `Schärft:` `ARC-014`, `ARC-104`, `ARC-105`, `SPEC-431` (stimmt mit dem Diff: `SPEC-431` Nr. 8, `THR-058`,
  Anwenderdoku); Index führt `0090`; Verweise lösen auf (`make docs-check-host`: 894 Dateien, 0 Befunde).
- **[ADR-0057](../plan/adr/0057-laufzeitversionen-je-baustein.md):** `git diff` des slice-007-Commits `bbdf50ba` ändert
  allein die Zeile „Belege“. Hard Rule gewahrt.
- **Straten:** `grep` nach `ADR-`, `slice-`, `wave-` und Hashes in den hinzugefügten Zeilen von `spec/specification.md`
  (slice-007-Commits): kein Treffer; die Historie-Zeilen (`bbdf50ba`, `e4078261`, `20b75646`, `be537861`)
  tragen zwei Zellen; `spec/lastenheft.md` und `spec/architecture.md` sind in keinem der neun Commits berührt; die
  Spezifikation präzisiert (Festgestelltes, Grenzen, „abweichend“), erweitert keine Zusage über V-4 hinaus.

## Zweitlesen zu `be537861`

`be537861` ändert allein `spec/specification.md` (16 Zeilen neu, 11 ersetzt): `SPEC-431` Nr. 7 a) liest das Subject
aus dem Text des Servers und scheitert ohne lesbares Subject geschlossen, `SPEC-267` Nr. 1 b) und `SPEC-251` Nr. 28
führen die Verkürzung als `abweichend` mit „JDK 25 nicht gefahren“, `SPEC-431` Nr. 7 c) und `SPEC-430` Nr. 8 b) tragen
die gemessenen Werte der Ausgabe (1001/3001 ms, wiederholbare `TimeoutException`s); die Historie-Zeile ist zweizellig
und frei von ADR, Slice und Welle, die Zeilen der Vorcommits bleiben als Protokoll. Die Entscheidung von w1 ist
umgesetzt, gelesen gegen `p5` und `0030/p2`; offen bleibt allein, dass die zugesagte Wiederholung der Probe je Release
keinen Träger hat (V-4).

## Negativbefunde

| Gesucht | Ergebnis |
|---|---|
| Abweichung zwischen Zahl im Text und Ausgabe | nicht gefunden (Tabelle oben) |
| Ungepinntes Image oder Jar ohne Summe in den fünf Proben | nicht gefunden; kein `latest` ohne Digest, kein Versionsbereich |
| Host-Werkzeug `jq`, `bc`, `sha256sum` in einem Skript | nicht gefunden |
| Zugangsdaten im Repo | nicht gefunden; Kennwörter entstehen je Lauf (`pw`), kein Wert in Ausgaben |
| ADR/Slice/Welle/Hash in `spec/` (slice-007-Zeilen); Lastenheft und Architektur im Diff | nicht gefunden |
| DoD-Zeile, die „Benannt statt gebaut“ oder „Ausdrücklich NICHT“ widerspricht | nicht gefunden |
| Vermerk des ersten, abgebrochenen Laufs von `p6` | nicht gefunden (V-1) |
| Träger der je Release wiederholten Probe von `SPEC-431` Nr. 7 a) | nicht gefunden (V-4) |
| Grenze „gemeinsamer Stromausfall nicht gefahren“ in Spec, `THR-058`, Anwenderdoku | nicht gefunden (V-2) |
| Nicht-Markdown-Datei außerhalb `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` im Diff | nicht gefunden; der Beleg der drei Durchstich-Targets ist nicht verlangt |

## Summary

0 HIGH, 1 MEDIUM, 3 LOW, 5 INFO. Nicht bestätigt: DoD-Zeile 1 (bis zur Annahme von
[ADR-0090](../plan/adr/0090-bestaetigte-nats-ereignisse-vor-dem-schreiben-auf-den-datentraeger.md)) und die
Closure-Zeilen
(7) bis (9); (4) teils (kein eigener `make gates`-Lauf). Zu beheben vor der Closure: V-1 als Risiko „flackert“ mit
Trigger in §6 und Satz im README von P6, V-2 die Grenze in `SPEC-431` Nr. 8, `THR-058` und Anwenderdoku, V-4 ein
Träger für die Wiederholung der Probe.
