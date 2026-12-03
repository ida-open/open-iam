# Verifikation slice-010: Fehlerklassen und Abgleich der Connectoren — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), den Plan (§1,
§3, §6), [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) (`Proposed`) und
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e) mit
[LH-FA-28](../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel),
[LH-FA-30](../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) und
[LH-FA-31](../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel). Gegenstand sind die
Commits von `fb073474` bis `389fc821` mit dem Spec-Commit `5b377dbd` des Architect; Grundlage ist der Review
[`2026-12-03-slice-010.md`](2026-12-03-slice-010.md) (w2, F-1 bis F-12).

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Es lag kein Sensor-Beleg des Implementers vor; keine Aussage
einer Commit-Nachricht oder des Plans ist ohne eigenes Lesen übernommen. Jede Aussage über die Antwort eines Ziels ist
gegen die Proben unter [`belege/0018/`](../plan/adr/belege/0018/README.md) und
[`belege/0024/`](../plan/adr/belege/0024/README.md) gelesen. Gefahren ist `make docs-check-host`;
`make gates` und die drei Durchstich-Targets sind **nicht** gefahren: Der Gegenstand liegt allein in `spec/`, `docs/`
(Markdown), und [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt
den Beleg nur für Dateien außerhalb von `docs/`, `spec/`, `stempel/`, `.claude/`, `.harness/` und Markdown; die
Dateiliste der Commits (`spec/specification.md`, `docs/plan/adr/`, `docs/user/`, Plan, Roadmap, Review) enthält keine.

**Stand:** `34ecbe43` = `origin/main` (der letzte Commit des Slice ist `389fc821`). Arbeitsbaum detached, sauber.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Alle Punkte der Liste in §1 haben einen Ausgang an einem Ort, der trägt; die zwölf Befunde des Reviews
sind bis auf F-6 (teils), F-10 (offen, wie geplant) und F-11 (Lücke mit Träger) behoben. Die erste DoD-Zeile ist wegen
der Annahme von
[ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) durch den Operator noch nicht
abgeschlossen; Closure-Notiz, Register, Risiken und Paarungen stehen aus.
Befunde: keine HIGH, keine MEDIUM; vier LOW an DoD, Plan-Kopf, `Schärft:` und einem Pflichtfall.

## Zählung

| HIGH | MEDIUM | LOW | INFO |
|---|---|---|---|
| 0 | 0 | 4 | 6 |

## DoD Zeile für Zeile

Die DoD setzt keine Kästchen der Verifikation; „bestätigt“ ist das Ergebnis dieser Prüfung, die Kästchen setzt der
Implementer.

| Nr. | Zusage | Beleg (selbst geprüft) | bestätigt |
|---|---|---|---|
| 1 | Je Punkt der Liste in §1 ein Ausgang | Punkt für Punkt gegen Spec, ADR, Roadmap gelesen, Tabelle unten. „Hingenommen“ gilt erst mit der Annahme von [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) (`Proposed`); Plan §3 und §6 sagen es, die Zeile ist offen | teils (offen bis zur Annahme) |
| 2 | [x] Fehlerklassen und Testfälle entsprechen dem Ausgang | Alle Fälle der Tabelle vorhanden und im Wortlaut gelesen; Lücke: kein Fall zur Wiederaufnahme (LOW-4) | ja |
| 3 | [x] Beleg je neue Erprobung unter `belege/` | Keine neue Erprobung; kein Diff unter `docs/plan/adr/belege/`; jeder Fall stützt sich auf eine vorhandene Probe (Zeilen von `run.out`: `42710` 767, `42704` 1075, `23505` 1147, `XX000` 1163, `2BP01` 182 und 1245; `A-cred` 137 bis 139; `R1` 60 bis 65) | ja (leer erfüllt) |
| 4 | `make gates` grün | nicht gefahren (nur Doku, [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a); `make docs-check-host` Exit 0, 829 Dateien, 0 Befunde, `linelength` ohne Befund | teils |
| 5 | Review, Report unter `docs/reviews/` | `2026-12-03-slice-010.md` liegt (`89d449f1`), Rolle w2, nicht der Implementer; Einarbeitung siehe unten | ja |
| 6 | Doku-Update | `ziele-und-quellen.md` (Ursachencodes, SCIM, PostgreSQL, Wiederaufnahme) und `betrieb-rechte-im-ziel.md` (SCIM, AWS IAM, Identity Center) stimmen mit der Spec überein | ja |
| 7 | Closure-Notiz mit Lerneintrag | §7 lautet „Offen.“ | nein (offen) |
| 8 | Beobachtungs-Register fortgeschrieben oder „keine Beobachtung“ | §7 leer; §8 nennt nur `BEO-ALL/urheberregeln-oeffnen-ketten` | nein (offen) |
| 9 | Jedes Risiko aus §6 mit Ausgang | Alle vier ohne Ausgang; das vierte (Klasse XX) kann entfallen: `SPEC-165` = 8 Versuche, danach `RETRIES_EXHAUSTED` (`SPEC-165`, `SPEC-013`) | nein (offen) |
| 10 | Drei Paarungen geprüft | nicht belegt | nein (offen) |

### Ausgang je Punkt aus §1

| Punkt | Ausgang | Stelle im Stand | bestätigt |
|---|---|---|---|
| PostgreSQL `42710`, `42704`, `23505`, `XX000` | Festlegung mit Fall | `SPEC-149` (vier Zeilen), `JDBC-E2E-017` (a) bis (f); (e) deckt den dritten Zweig von `42704`, (f) den dauerhaften Fehler der Klasse XX als `notApplicable` mit Grund (Fault-Proxy auf TCP-Ebene, `SPEC-155` Nr. 7; die Kennzeichnung gibt es) | ja |
| PostgreSQL `2BP01` | Festlegung mit Fall | `SPEC-149`, `SPEC-148` Nr. 10 („nie mit `CASCADE`“) und Nr. 3 (`DROP OWNED`, `REASSIGN OWNED`), `JDBC-E2E-018` (a) und (b); `REVOKE` mit `2BP01` belegt `run.out` 1245, 1249 | ja |
| SCIM fehlende Gruppe | Festlegung mit Fall | `SPEC-143` (Zeile geht der 404-Zeile vor), `SCIM-E2E-011` (a) | ja |
| SCIM Mitglied ohne Benutzer | Festlegung mit Fall; Rest hingenommen | `SPEC-142` Nr. 2, `SCIM-E2E-011` (b), (c); [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) Zeile 3; Anleitung „Bleibt stehen“ nennt den Angriffsweg | ja (Hinnahme offen bis Annahme) |
| SCIM behaltenes Attribut | Festlegung mit Fall | `SPEC-143`, `SCIM-E2E-006` (Fault-Proxy), Orakel `VERIFICATION_MISMATCH` nach `SPEC-138` Nr. 7 | ja |
| AWS IAM, Codes ungültiger Zugangsdaten | Festlegung mit Fall | `SPEC-146` (Code geht dem Status vor), `CLOUD-E2E-008` mit Gegenprobe `AccessDenied`; Probe `A-cred` | ja |
| AWS Identity Center und SSO-Admin, Codes | weiter offen; Interimsregel `OPERATION_REJECTED` | `SPEC-146`, `CLOUD-E2E-015` (Identity Center: 403 ohne Code, `OPERATION_REJECTED`), [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) „Nicht Gegenstand, offen“; Träger: Zeile `wave-006-adapter` der Roadmap nennt die Erprobung mit `SPEC-146` und Ablage unter `belege/` | ja |
| AWS Token nur beim STS | Festlegung mit Fall | `SPEC-205`, `CLOUD-E2E-015` getrennt je Ziel (behebt F-4) | ja |
| AWS alte Kennung | Festlegung mit Fall | `SPEC-206` Nr. 6 a), `CLOUD-E2E-020` (mit Negativ) | ja |
| AWS doppelte Zuordnung, nie angelegter Berechtigungssatz | Festlegung mit Fall | `SPEC-206` Nr. 6 b), c), `CLOUD-E2E-002`, `CLOUD-E2E-007` | ja |
| AWS ersetzte Rolle oder Policy | hingenommen | `SPEC-146` Nr. 1 (Grenze), [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) Zeile 2 mit Trigger, Anleitung (AWS IAM, Identity Center) | ja (Hinnahme offen bis Annahme) |
| AWS Gruppennamen, Schreibweise | akzeptiertes Negativ | Plan §3, `SPEC-206` Nr. 3 a) | ja, vierter Ausgang (LOW-1) |
| Cloud Eskalationsschutz und fehlendes Recht | Festlegung mit Fall; hingenommen | `SPEC-139`, `SPEC-146` Nr. 2, `SPEC-147`, `CLOUD-E2E-006` (a) bis (c); Register `THR-020` „Nicht verhindert“; [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) Zeile 1 | ja (Hinnahme offen bis Annahme) |
| Cloud fehlender Namespace | weiter offen | Roadmap-Halbsatz `wave-006-adapter`, Erprobung vor dem Code des Connectors `kubernetes` | ja |

## Die Entscheidungen des Architect im Stand

| Entscheidung | Beleg | bestätigt |
|---|---|---|
| `PRIVILEGE_EXCEEDED` gilt nur für die Feststellung vor dem Aufruf, die Verweigerung durch das Ziel ist `INSUFFICIENT_RIGHTS` | `SPEC-139`-Zeile (`5b377dbd`: „nach der Feststellung des Connectors vor dem Aufruf … verweigert erst das Ziel die Operation, ist es `INSUFFICIENT_RIGHTS`“), `SPEC-146` Nr. 2, `SPEC-147`, `CLOUD-E2E-006`, Register, Anleitung (Zeilen `INSUFFICIENT_RIGHTS` und `PRIVILEGE_EXCEEDED`); die übrigen Nennungen (`SPEC-137` Nr. 8, `SPEC-220`, `SPEC-148` Nr. 5, `SEC-15`, Keycloak) sprechen von Positivliste oder Vorabprüfung, keine nennt die Verweigerung durch das Ziel | ja (F-1 behoben) |
| Wiederaufnahme nach Behebung zulässig, kein Eskalationsversuch | `SPEC-119` Nr. 3 c) schließt allein `PRIVILEGE_EXCEEDED` und `SCOPE_VIOLATION` aus; Anleitung: „wiederaufnehmbar, nachdem Sie die Rechte … behoben haben“; [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) Konsequenz Negativ | ja, ohne Fall (LOW-4) |
| [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) Alternative D trägt die Lesart von e) als Absatz | Absatz „Lesart von [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e)“ im Kontext; Zeile D „nach der Lesart von e) oben“; Gegenstück im Lastenheft e) und Negative gelesen: e) nennt die Zuordnung außerhalb der Positivliste und an die Identität selbst als Beispiele, das Negative verlangt „ohne dass das Verletzende … aufgerufen wird“ | ja (INFO-3) |
| Interimsregel `OPERATION_REJECTED` für 403 ohne Code bei Identity Store und SSO-Admin | `SPEC-146` („bis eine Erprobung sie nennt“), `CLOUD-E2E-015`, [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md), Roadmap-Träger; Probe `A-ic` zeigt den Code `403` auch bei fehlendem Recht | ja (INFO-4) |
| Klasse XX wiederholbar, `SPEC-165` begrenzt | `SPEC-149`-Zeile „`RETRYABLE` … erschöpfte Versuche enden in der Quarantäne nach `SPEC-139`“; `SPEC-165` = 8, `RETRIES_EXHAUSTED` | ja |
| `THR-020` allein Rechte-Eskalation, Fehlklassifikation ohne Kennung | Plan §1 („keine Kennung im Register“); Register `THR-020` führt nur Eskalationsversuch, ersetzte Definition und erneute Vergabe der `id` (Angriffswege) | ja (F-3 behoben) |

## Einarbeitung des Reviews (F-1 bis F-12)

| Befund | Stand | Beleg |
|---|---|---|
| F-1 Definition `PRIVILEGE_EXCEEDED` | behoben | `5b377dbd`, Anleitung `389fc821` |
| F-2 Lesart von e) | behoben | [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) Absatz und Zeile D |
| F-3 Kennung `THR-020` | behoben | Plan §1 |
| F-4 `CLOUD-E2E-015` gegen Identity Center | behoben | `bff2183f` |
| F-5 Zweige ohne Fall | behoben | `c0117472`: `JDBC-E2E-017` (e), (f), `JDBC-E2E-018` (b) |
| F-6 Ausgang „offen“ ohne Slice, vierter Ausgang | teils | LOW-1 |
| F-7 Verweis `SPEC-148` Nr. 3 | behoben | Nr. 3 nennt `DROP OWNED` und `REASSIGN OWNED` |
| F-8 Plan-Kopf, Zeile `belege/` | behoben bis auf `SPEC-139` | LOW-2 |
| F-9 Anleitung | behoben | Zeilen für Identity Center, SCIM-Gruppe, `2BP01`; Kubernetes und Vault führt die Anleitung unter „Nicht begrenzt“ (INFO-6) |
| F-10 Hinnahme vor der Annahme | offen, wie geplant | INFO-1 |
| F-11 Vault und Kubernetes ohne Version | Lücke mit Träger | INFO-2 |
| F-12 elliptischer Satz | behoben | `bff2183f` |

## Zweitlesen je Commit

| Commit | Ein Satz |
|---|---|
| `fb073474` Plan §3 | Ausgang je Punkt steht vor den Änderungen; die Tabelle stimmt mit den Orten im Stand überein (nach `389fc821` korrigiert). |
| `9fb3e5e7` PostgreSQL | Fünf Zeilen in `SPEC-149` und die Fälle `JDBC-E2E-017`, `-018` schließen `42710`, `23505`, `42704`, `XX000`, `2BP01` an Proben an, die im `run.out` stehen; Nr. 10 verbietet `CASCADE`. |
| `15df10dc` SCIM | Die Zeile für die fehlende Gruppe geht der 404-Zeile vor, Mitglieder nur mit gelesener `id`, das behaltene Attribut ist eine Abweichung nach `SPEC-138` Nr. 7; `SCIM-E2E-011` und `-006` prüfen es. |
| `0306f70a` AWS | Code vor Status, die Codes `InvalidClientTokenId` und `SignatureDoesNotMatch` und die Grenzen der Emulation (`SPEC-206` Nr. 6) stimmen mit `A-cred`, `R-role`, `R-policy`, `L-ic`, `S-ic` überein. |
| `6e174431` Verweigerung durch das Ziel | `INSUFFICIENT_RIGHTS` an `SPEC-146` Nr. 2, `SPEC-147`, `CLOUD-E2E-006` und Register konsistent, belegt für Vault und Kubernetes. |
| `9243b244` Register | Die Zeile `THR-020` nennt das Mitglied ohne Benutzer als nicht verhindert, sieben Zellen wie die Nachbarn, Historie-Zeile mit zwei Zellen. |
| `5b377dbd` `SPEC-139` | Die Definition zieht die Kernentscheidung nach und schließt die Doppelung, die F-1 fand; die Historie-Zeile hat zwei Zellen. |
| `c0117472` Pflichtfälle PostgreSQL | Drei Zweige ohne Fall bekommen einen (`42704` mit Nachlesen, Klasse XX als `notApplicable`, `2BP01` beim `REVOKE`), und `SPEC-148` Nr. 3 trägt den Verweis. |
| `bff2183f` Anmeldung der AWS-Ziele | `CLOUD-E2E-015` trennt IAM (`CREDENTIALS_INVALID`) von Identity Center (403 ohne Code, `OPERATION_REJECTED`); der Satz zu `SPEC-206` Nr. 6 a) hat sein Verb. |
| `ce7d7462` Angriffsweg | Das Register nennt die erneute Vergabe der `id` als Weg; die Probe `R1` zeigt für beide Instanzen keine Wiederverwendung (`ids=0`). |
| `e1af5906`, `389fc821` [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) | Drei Bedrohungen mit Grenze, Grund und Trigger, vier Alternativen, Fitness Function mit zwei Fällen; der Absatz zu e) und die Gleichziehung von Anleitung und Plan sind nachgezogen, Index vollständig. |

Der Auftrag nennt sieben Spec-Commits; `git log -- spec/specification.md docs/plan/adr` zeigt für den Gegenstand neun
Commits an der Spec (die fünf der ersten Lieferung, `5b377dbd`, `c0117472`, `bff2183f`, `ce7d7462`) und zwei an der
ADR. Alle sind gelesen.

## Plan gegen Code und Straten

- §3: `spec/specification.md`, `docs/plan/adr/` samt Index, Roadmap, `docs/user/` geändert wie geplant; `belege/`
  unverändert; kein Code, kein Makefile, kein Skript im Diff.
- „Ausdrücklich NICHT“ (§1): Kein Code gebaut, die Rechtebegrenzung der Ziele bleibt bei `slice-006` (die ADR nimmt
  Grenzen hin und beschließt keine Begrenzung im Ziel). Keine DoD-Zeile sagt zu, was dort steht; eine DoD-Zeile
  sagt anderes als §3 (LOW-1).
- Straten: In den hinzugefügten Zeilen aller neun Spec-Commits kein Treffer für ADR-, Slice-, Wellen-Kennung oder Hash;
  `spec/lastenheft.md` und `spec/architecture.md` unberührt. Die neun Historie-Zeilen haben je zwei Zellen. Keine
  `Accepted`-ADR berührt (`AGENTS.md` §3.5), kein `git mv` im Diff (§3.3).
- Zählungen: Die Reihen sind lückenlos (`CLOUD-E2E-001` bis `-020`, `JDBC-E2E-001` bis `-018`, `SCIM-E2E-001` bis
`-011`); keine Zeile der Spec und keine Anleitung nennt eine Zahl der Fälle.
  [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) „drei Bedrohungen“ und „vier
  Alternativen“ stimmen.
- Zeilenlänge: Die hinzugefügten Zeilen außerhalb von Tabellen sind höchstens 120 Zeichen; `linelength` grün.

## Befunde

**HIGH, MEDIUM:** keine.

**LOW**

- **LOW-1 DoD-Zeile 1 sagt zu, was Plan §3 anders ausweist.** Die DoD kennt drei Ausgänge, darunter „weiter offen in
  einem Folge-Slice“. §3 sagt „Ein eigener Slice entsteht nicht“; der Träger ist ein Halbsatz der Roadmap-Zeile
  `wave-006-adapter`, der Punkt „Gruppennamen, Schreibweise“ trägt einen vierten Ausgang („akzeptiertes Negativ“). Der
  Architect hat den Träger angenommen; der Befund liegt an der DoD, nicht am Code. Zu schließen mit einer Zeile in der
  Closure-Notiz oder dem Wortlaut der DoD („Träger“ statt „Folge-Slice“). Quelle: Review F-6.
- **LOW-2 Plan-Kopf ohne `SPEC-139`.** `Berührte Spec-Stellen` nennt 12 `SPEC-*`; der Diff berührt auch `SPEC-139`
  (`5b377dbd`, Definition `PRIVILEGE_EXCEEDED`); die zwölf übrigen berührten Stellen stehen im Kopf, `ARC-054` (JDBC)
  trägt die Fälle zu `SPEC-148` und `SPEC-149`.
- **LOW-3 `Schärft:` von [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) ohne
  `SPEC-139`.** Die Entscheidung („Eine Verweigerung des Ziels ist
  `INSUFFICIENT_RIGHTS`; `PRIVILEGE_EXCEEDED` steht für den Verstoß … vor dem Aufruf“) ist der Wortlaut der
  `SPEC-139`-Zeile; die ADR schärft nur `ARC-051`, `ARC-053`, `SPEC-142`, `SPEC-146`, `SPEC-147`. Die Kante „welche ADR
  hat diese Stelle bewegt“ fehlt für `SPEC-139`. Die ADR ist `Proposed`, die Nachtragung vor der Annahme ist frei.
- **LOW-4 Die Wiederaufnahme nach `INSUFFICIENT_RIGHTS` hat keinen Fall.** Die Lesart von e) trägt Alternative D mit
  „Wiederaufnahme nach Behebung zulässig“. `CLOUD-E2E-006` (c) belegt den Code, nicht die Wiederaufnahme; die Fitness
  Function der ADR nennt sie nicht; `SPEC-119` Nr. 3 c) sagt sie nur durch Ausschluss. Eine tragende Stelle ohne Fall
  (vgl. `BEO-ALL/tragende-stelle-ohne-fall`). Keine DoD-Zeile sagt den Fall zu.

**INFO**

- **INFO-1 Hinnahme vor der Annahme (F-10).** Register `THR-020`, `SPEC-146` Nr. 1 und Nr. 2 und die Anleitung führen
die Hinnahmen, [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) ist `Proposed`. Plan §3
  und §6 sagen es, die DoD-Zeile 1 bleibt offen. Offen ist der Vermerk
  in der Closure-Notiz „gilt erst mit der Annahme; Ausgang liegt beim Operator“ wie bei slice-008 und slice-009;
  §7 ist noch leer. Lehnt der Operator ab, stehen die Sätze der Spec ohne ADR.
- **INFO-2 Vault und Kubernetes ohne Version (F-11): Lücke mit Träger.** Die Aussage „Vault antwortet in jedem Fall mit
  `permission denied`“ gilt für `hashicorp/vault:2.2.2` und `kube-apiserver v1.37.3` (Proben `vault-rechte-2.2.2`,
  `kubernetes-rechte-1.37.3`); die Spec nennt keine Version, weil sie Verhalten festlegt und die Versionen in den Pins
stehen. Träger: [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) nennt beide Proben im
  Kontext, ihr Trigger (zweite Zeile der Tabelle und Sammelliste) greift
  bei einer Version mit unterscheidendem Merkmal, und der Endpunkt-Abgleich je Release (`SPEC-205`) vergleicht
  Felder und Statuscodes von OpenBao mit Vault. Grenze: Die Testumgebung ist OpenBao, die Probe lief gegen Vault; der
  Abgleich liest Statuscodes, nicht die Eigenschaft „kein Unterschied zwischen Eskalationsschutz und fehlendem Recht“.
  Das Risiko ist klein (`CLOUD-E2E-006` (c) fährt es in der Testumgebung und erwartet `INSUFFICIENT_RIGHTS` in beiden
  Fällen). Kein Befund an der Spec.
- **INFO-3 [ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) trägt die Entscheidung noch
  als Annahme.** Der Absatz heißt „Lesart von [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) e)
  (Annahme; die
  Entscheidung trifft der Architect)“, und die Trigger-Liste nennt „der Architect e) anders liest“. Der Architect hat
  entschieden (Auftrag dieser Verifikation); der Wortlaut sagt es nicht. Bei der Annahme zu bereinigen. Ferner liest e)
  die Zuordnung „im Zielsystem Rechte erweitern würde“ weit; die Lesart schränkt auf die Handlung ein, die das Ziel
  ausführt. Das ist die Entscheidung des Architect, keine Abweichung des Wortlauts.
- **INFO-4 Wort „Interimsregel“.** `CLOUD-E2E-015` und die Historie-Zeile sprechen von der „Interimsregel von
  `SPEC-146`“; `SPEC-146` trägt das Wort nicht, es sagt „bis eine Erprobung sie nennt“. Der Verweis löst auf. Zudem
  zeigt die Probe `A-ic` den Code `403` auch bei fehlendem Recht am Identity Store: In der Emulation ist dort nicht
  `INSUFFICIENT_RIGHTS` erreichbar; kein Pflichtfall verlangt es für Identity Center.
- **INFO-5 Annahme der ADR ohne Beleg im Text.** „Ein SCIM-Dienst vergibt die `id` nicht erneut“ stützt die Probe
  `R1` (`ids=0`, `scim-kennungen/run.out` 65 und 110); die ADR zitiert nur `M2`, `M5`. Der Trigger steht.
- **INFO-6 Zählung außerhalb des Slice.** [ADR-0024](../plan/adr/0024-testumgebungen-der-cloud-ziele.md) (`Accepted`)
  nennt „`CLOUD-E2E-001` bis `CLOUD-E2E-018`“; mit `-019` und `-020` (dieser Slice) ist die Zahl überholt. Keine
  Folge für den Slice (die Datei ist immutabel). Zur ersetzten Definition bei Kubernetes und Vault führt die Anleitung
keinen eigenen Satz, nur „Nicht begrenzt“
  ([ADR-0080](../plan/adr/0080-hingenommene-grenzen-der-fehlerklassen-der-ziele.md) Zeile 2 nennt sie über `SPEC-212`).

## Grenzen dieser Verifikation

- `make gates` und die Durchstiche nicht gefahren (Begründung oben,
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a).
- Die Aussagen über die Ziele sind gegen die Proben im Repo gelesen, nicht neu erprobt; AWS ist nicht belegt, die
  Codes stammen aus der Emulation (Risiko 1 in §6, offen).
- Das Lastenheft ist nicht neu bewertet; die Lesart von e) ist als Entscheidung des Architect übernommen, nicht
  geprüft.
- Keine DoD-Kästchen gesetzt, nichts nach `done/` bewegt.

