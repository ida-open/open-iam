# Slice slice-570: Abweichungen zwischen Fällen und Festlegungen von `blf-security` angleichen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-004-kern](../wave-004-kern.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Nr. 5).

**Berührte Spec-Stellen:** `SPEC-222` Nr. 2 c) · `SPEC-440` Nr. 6 d) · `SPEC-314` Nr. 4 c) · `SPEC-382` Nr. 1 b) und
Nr. 2 f) · `SPEC-128`.

**Verantwortlich:** Codex (Implementer), Zweig slice-570.

**Autor:** Claude (Planner, Schnitt aus
[slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)).
**Datum:** 2026-12-19.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

Herkunft: die Nummern **9 bis 12** der Liste in §1 von
[slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
(Festlegungen F58 bis F61 in [slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md)
§3), geschnitten bei der Einsortierung am 2026-12-19 (Eingang: der
[Einordnungsbericht](../../../reviews/2026-12-19-slice-558-einordnung-wave-004.md), Teil 448b). Frage, Lesarten und
Festlegung stehen dort unter derselben Nummer; dieser Plan wiederholt sie nicht.

**Ziel:** Hauptcode und Fälle von `blf-security` stimmen mit F58 (Long-Darstellung der Prüfpunkte), F59 (I-JSON-Werte,
Kettengeltungsraum, `before`/`after` des Audits), F60 (Feldwerte des Abbruchs im Log) und F61 (werfender Handler des
Loggers) überein; je Nummer trägt der Fall den Tag der festgelegten Stelle.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Die übrigen Nummern —
  [slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
  (Nr. 2, 4, 13, 14, 15, 18) und [slice-571](../done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md)
  (Nr. 1, 3, 5 bis 8, 16, 17, 19 bis 21).
- Keine Fälle über die hinaus, die die Festlegung je Nummer nennt, und keine Änderung der Spezifikation.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Angleichung: Hauptcode und Fälle von `blf-security` stimmen für Nr. 9 bis 12 mit F58 bis F61 überein; je Nummer
      trägt der Fall den Tag der festgelegten Stelle; eine Mutation je geänderter Reaktion wird in einem eigenen
      Arbeitsbaum rot gesehen (`AGENTS.md` §6).
- [x] Tags: `make spec-abdeckung` endet mit Exit 0 ohne Befund der Form
      ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5).
- [x] `make gates` grün; die Stempel sind committet. `make stempel-check` nennt keine Integrations- oder
      Generator-Einheit ohne gültigen Stempel ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a));
      ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure die E2E-Targets nach Nr. 1 dort.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor
      (`.harness/skills/reviewer.md`) — Rollenwechsel nach Schritt 8 des
      Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update, falls ein öffentlicher Vertrag berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben — neues Verzeichnis `BEO-<KUERZEL>/<slug>/` oder eine
      weitere Datei in dessen `evidence/`; **kein Zähler wird gesetzt**, er folgt aus den Dateien. Keine Beobachtung
      angefallen ist ebenfalls eine Antwort und wird in §7 notiert.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [specification.md](../../../../spec/specification.md) | lesen | Die fünf Vertragsstellen im Kopf bestimmen die Orakel. SPEC-441 Nr. 2 g) ergänzt für F59 den Ausnahmetyp. |
| [AuditCheckpointSignatures.kt](../../../../blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/audit/chain/AuditCheckpointSignatures.kt) | lesen | F58: die vorhandene Formatfunktion ist der Aufrufpunkt für die Long-Darstellung. |
| [AuditCheckpointSignaturesTest.kt](../../../../blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/AuditCheckpointSignaturesTest.kt) | ändern | F58: Tag, Fallname und KDoc auf die belegte Darstellung und den tatsächlichen Aufruf abstimmen. |
| [ChainedAuditWriter.kt](../../../../blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/audit/append/ChainedAuditWriter.kt) | ändern | F59: Die Vorprüfung der Ereignisse läuft bereits gesammelt. Der Geltungsraumvergleich in validate benutzt require. Den Ausnahmetyp an SPEC-440 Nr. 6 d) angleichen. |
| [AuditJson.kt](../../../../blf/domain/blf-model/src/main/kotlin/io/github/pt9912/openiam/blf/model/AuditJson.kt), [Audit.kt](../../../../blf/ports/blf-api/src/main/kotlin/io/github/pt9912/openiam/blf/api/Audit.kt) | lesen | F59: bestehende I-JSON-Prüfung sowie Prüfung von before und after beim Bilden der Governance-Daten. |
| [ChainedAuditWriterTest.kt](../../../../blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/ChainedAuditWriterTest.kt) | ändern | F59: ScopeViolation, Ausbleiben sämtlicher Anhänge und Konstruktorgrenzen mit den richtigen Stellen taggen und belegen. |
| [DefaultAuthorizationStep.kt](../../../../blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/DefaultAuthorizationStep.kt), [AuthorizationLog.kt](../../../../blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/AuthorizationLog.kt), [SystemRolesAtDecision.kt](../../../../blf/core/blf-security/src/main/kotlin/io/github/pt9912/openiam/blf/security/frist/SystemRolesAtDecision.kt) | lesen | F60/F61: Der strukturierte Abbrucheintrag trägt bereits beide ABORTED-Felder. Die vorhandenen Aufrufstellen fangen Fehler beim Schreiben des Logeintrags ab. |
| [SecurityTest.kt](../../../../blf/core/blf-security/src/test/kotlin/io/github/pt9912/openiam/blf/security/SecurityTest.kt) | ändern | F60/F61: Herkunft des Abbruchs, Logfelder und vier Kombinationen aus Abweisung und Verhalten des Handlers am vorhandenen Einstieg prüfen. |
| [README.md](../../../../harness/README.md), [test.md](../../../../harness/sensors/test.md) | ändern | Die Beschreibungen von make test nennen die neu geprüften Fälle. |
| [spec-abdeckung.md](../../../../docs/developer/spec-abdeckung.md) | ändern (erzeugt) | Matrix mit make spec-abdeckung nach dem letzten Merge von main erzeugen und committen. |
| [test-blf-security-jdk21](../../../../stempel/test-blf-security-jdk21), [test-blf-security-jdk25](../../../../stempel/test-blf-security-jdk25), [test-blf-security-jdk21.abdeckung](../../../../stempel/test-blf-security-jdk21.abdeckung) | ändern (erzeugt) | Die Einheiten schreiben ihre Stempel und Abdeckungsdatei selbst. Weitere betroffene Einheiten ergeben sich aus dem Lauf. |

### Bestand vor dem ersten Tag

Messung auf `f0cbd40fe` mit `git ls-files` und den Testannotationen des Quellsatzes.
Der Schnitt verwendet die vorhandenen Projektabhängigkeiten.

| Datei | Fälle | Kennungen im Bestand | Erwartete Festlegungen dieses Schnitts |
|---|---:|---|---|
| `AuditCheckpointSignaturesTest.kt` | 2 | SPEC-222 | SPEC-222 Nr. 2 c), Formatfunktion |
| `ChainedAuditWriterTest.kt` | 10 | SPEC-123, SPEC-268, SPEC-314, SPEC-352, SPEC-441 | SPEC-440 Nr. 6 d), SPEC-441 Nr. 2 g), SPEC-314 Nr. 4 c) |
| `SecurityTest.kt` | 19 | SPEC-041, SPEC-128, SPEC-300, SPEC-382, SPEC-383, SPEC-393 | SPEC-382 Nr. 1 b) und Nr. 2 f), SPEC-128 |
| `AuditKopplungCoreTest.kt` (Review F-1) | 3 | keine Tags | SPEC-440 Nr. 6 d), SPEC-441 Nr. 2 g) |

### Fall → Ziel

| Fall | Ziel | Rest gehalten von |
|---|---|---|
| `AuditCheckpointSignaturesTest` „Unterschiede in exakter Long-Darstellung und ungültiger Unicode werden sichtbar“ | `AuditCheckpointSignaturesTest` „Prüfpunktbytes unterscheiden benachbarte Long-Werte und weisen ungültigen Unicode ab“ | Ziel hält alles |
| `SecurityTest` „Provider-Ausfall bleibt POLICY_UNAVAILABLE wenn der Log-Handler wirft“ | `SecurityTest` „Provider-Ausfall bleibt POLICY_UNAVAILABLE bei normalem und werfendem Log-Handler“ | Ziel hält alles |
| `AuditKopplungCoreTest` „beide Schreiber brechen an denselben Entwürfen ohne Glied ab“ | `AuditKopplungCoreTest` „beide Schreiber weisen ein Ereignis aus einer fremden Kette mit ScopeViolation ab“ | `AuditKopplungCoreTest` „beide Schreiber weisen eine zu große I-JSON-Zahl mit IllegalArgumentException ab“ · `AuditKopplungCoreTest` „beide Schreiber weisen fehlende Installation und fremde Transaktion ab“ |

### Satztabelle und Fallmatrix

| Festlegung und Eingang | Beobachtung am Aufruf | Gegenfall oder abweichender Befund |
|---|---|---|
| F58 · SPEC-222 Nr. 2 c), kanonische Darstellung zulässiger Long-Werte. Der vorhandene Fall ruft `AuditCheckpointSignatures.bytes` mit den Folgenummern 2^53, 2^53 + 1 und `Long.MAX_VALUE` auf. | Die vorhandenen Formatvektoren belegen die exakten dezimalen Zeichenketten. Auch die benachbarten Werte oberhalb der sicheren Ganzzahlgrenze für JSON-Zahlen bleiben unterscheidbar. Tag und KDoc benennen die tatsächlich aufgerufene Formatfunktion. | Ein gleich dargestelltes Nachbarpaar widerspricht den Formatvektoren. Der Test beobachtet die Byteform. Der Fall am Erzeuger einschließlich Signiereraufruf und persistierter Wirkungen gehört zu 514. |
| F59 · SPEC-440 Nr. 6 d), SPEC-441 Nr. 2 g): alle Ereignisse einer Liste passen zur angegebenen Kette; der Aufruf kommt aus einer zulässigen Mandanten- oder Installationstransaktion. | Die korrekte Mandanten- bzw. Installationskette erhält die Ereignisse. Eine Installationstransaktion darf für den explizit gewählten Mandanten schreiben. | Auf derselben Transaktion gültiges erstes Ereignis, zweites aus anderem Mandanten bzw. Mandantenereignis für die Installationskette: genau `ScopeViolation`; die Zahl der Aufrufe von `AuditLog.append` wächst für das gesamte Paket um null. Ein anderer Ausnahmetyp oder ein erstes sichtbares Ereignis verletzt den Vertrag. |
| F59 · SPEC-440 Nr. 6 d), I-JSON: zulässige ganze Zahlen bis einschließlich ±(2^53 − 1) und gültige Unicode-Zeichen, einschließlich eines ergänzenden Zeichens. | Zulässige Daten werden angefügt. Die Prüfung umfasst jeden Entwurf der Liste. | Nach einem zulässigen Entwurf folgt einer mit ±2^53 oder einer Zeichenkette mit einzelnem Surrogat. `IllegalArgumentException`, kein Anfügen aus dieser Liste. Bereits früher angefügte Ereignisse bleiben erhalten. |
| F59 · SPEC-314 Nr. 4 c), `governance.before` und `after`: Text, ganzzahliger Wert, Boolean sowie Listen und Objekte mit Textschlüsseln aus diesen Werten. | Beide Felder lassen sich mit verschachtelten, zyklenfreien Werten bilden. Der Fall beobachtet den Konstruktor getrennt vom späteren Anfügen. | Zyklus in `before`, Bruchzahl und sonstiger Nicht-JSON-Wert in `before` bzw. `after`: `IllegalArgumentException` schon beim Bilden der Governance-Daten; kein Audit-Anfügen. |
| F60 · SPEC-382 Nr. 1 b), SPEC-128: Laufzeitabbruch aus der Lesesicht bzw. aus der Policy. | Derselbe Fehler erreicht den Aufrufer; Abbruch ohne fachliche Wirkung und ohne Audit-Ereignis. Soweit das Log schreibt, trägt es `timestamp`, `correlation_id`, `tenant_id` beim Mandanten, `operation`, `duration_ms`, `action`, `outcome=ABORTED`, `result=ABORTED` und `code` ohne Wert. | Je Herkunft prüfen: strukturierte Logfelder und Korrelations-ID des Aufrufs, kein Fehlertyp, keine Meldung, kein Stapel und kein angehängter Throwable. Einen bloßen Logeintrag als Beleg für einen Transaktionsrollback zu taggen wäre zu weitgehend. |
| F61 · SPEC-382 Nr. 2 f): inaktive Identität (DENY) oder Ausfall des Rollenproviders (FAILED), jeweils mit normalem bzw. werfendem Log-Handler. | In den beiden DENY-Fällen bleibt die Abweisung `ACCESS_DENIED`, in den beiden FAILED-Fällen bleibt sie `POLICY_UNAVAILABLE`. Der Versuch, den Eintrag zu schreiben, ist auch beim werfenden Handler beobachtbar. | Je fachlichem Ausgang beide Handler vergleichen: Eine durchgereichte Loggerausnahme, ein geänderter Code oder eine zusätzliche Policy-Entscheidung verletzt die Zusage. Beim normalen DENY-Eintrag den vorhandenen Fall mit und ohne Policyfrage erhalten. |

**Nacharbeit zu F-1.** Der Kopplungsfall in `AuditKopplungCoreTest.kt` nimmt beide Schreiber über
`AuditWriter.append` in Anspruch. Getrennte Fälle prüfen für ein Paket mit zulässigem erstem Ereignis
die genaue Ausnahme bei einer zu großen I-JSON-Zahl sowie bei einem Ereignis aus einer fremden Kette.
`Kettenglieder.kt` erhält den Ausnahmetyp des Core sowohl für Mandanten- als auch für Installationsketten.
Der Pfad `referenzanwendung/src/test/` des Kopplungsfalls löst die E2E an der Closure nach
SPEC-542 Anm. 10 Nr. 6 b) und Nr. 7 aus.

**Rotprobe zur geänderten Reaktion.** Im eigenen Arbeitsbaum warf
`ChainedAuditWriter.validate` bei derselben fehlgeschlagenen Geltungsraumprüfung
eine `IllegalArgumentException`. Der Fall „der übergebene Kettengeltungsraum gilt auch aus einer
Installationstransaktion“ meldete auf JDK 21 und 25 den falschen Ausnahmetyp. Die unveränderte Prüfung weist
die Ereignisliste in beiden Ständen vor dem ersten Aufruf des Audit-Ports ab.

Die Rotprobe zu F-1 lief in einer Wegwerfkopie des mit der Closure von Slice 435 integrierten Stands.
`Kettenglieder.append` wies das Paket weiterhin ab und warf bei einer fremden Kette
`IllegalArgumentException`. Der Kopplungsfall „beide Schreiber weisen ein Ereignis aus einer fremden Kette
mit ScopeViolation ab“ meldete auf JDK 21 und 25 den falschen Ausnahmetyp. `make test` endete mit Exit 2.

**Abnahmegrenze F58.**
[Slice 514](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md)
§2 übernimmt mit der Prüfpunkt-Erzeugung die Prüfung unzulässiger Zeichenketten vor `sign` und den Nachweis, dass
Signiereraufruf, Prüfpunkt und Ereignis `AUDIT_CHECKPOINT` dabei ausbleiben. 570 ordnet den bestehenden Formatfall
seiner Aussage zu. In §7 stehen je Nummer Fallname, betroffene Vertragsstelle und beobachtetes Ergebnis.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): kein Slice in `in-progress/` ändert Haupt- oder Testquelltext von `blf-security`
(Ort: die Pläne in `in-progress/`). Die Festlegungen stehen seit
[slice-558](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md) auf `main`; dieser Slice teilt
keine Datei mit
[slice-448](../in-progress/slice-448-abweichungen-zwischen-faellen-und-festlegungen-von-api-persistenz-und-archiv-entscheiden.md)
oder [slice-571](../done/slice-571-abweichungen-von-persistenz-und-archiv-angleichen.md).

Startabgleich auf `f80f31f2d`: Die laufenden Slices 377, 435 und 545 führen in ihren Dateitabellen keinen
Haupt- oder Testquelltext von `blf-security`. Der fachliche Starttrigger ist erfüllt. Die gemeinsam erzeugte
Abdeckungsmatrix wird am integrierten Stand neu geschrieben.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß): Eine Nummer zieht eine Änderung an einem Port in `blf-api` nach sich; sie geht in
  einen eigenen Slice davor.
- `in-progress` → `open` (blockiert): Ein Fall widerspricht einer Festlegung so, dass sie eine Änderung des
  Lastenhefts verlangt.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Jede der Nummern 9 bis 12 hat einen Träger außerhalb des Codes, Hauptcode und Fälle entsprechen ihm, `make gates` ist
grün, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Eine Festlegung ändert das Ist des Hauptcodes von `blf-security`; dann ändern sich die Stempel jeder Einheit, die das
  Modul im Klassenpfad nennt. — **Ausgang: eingetreten.** Die Änderung in `ChainedAuditWriter`
  änderte die Eingänge der Unit-Einheiten von `blf-security`, `blf-testing` und der Referenzanwendung. Die
  Nacharbeit am Testschreiber betraf auch die PostgreSQL-Einheiten. Die PASS-Stempel der betroffenen Einheiten
  sind in slice-570 eingecheckt. Die [Verifikation](../../../reviews/2026-12-20-slice-570-verifikation.md)
  bestätigt die PostgreSQL-Integration und die gültigen Stempel am integrierten Stand.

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

**Ergebnisse zu den Nummern 9 bis 12.** Die Vertragsstellen folgen den Festlegungen F58 bis F61 in
[slice-558 §3](../done/slice-558-spezifikation-der-offenen-slices-von-wave-004-festlegen.md).

| Nr. | Vertragsstelle | Fall und beobachtetes Ergebnis |
|---|---|---|
| 9 · F58 | SPEC-222 Nr. 2 c) | „Prüfpunktbytes unterscheiden benachbarte Long-Werte und weisen ungültigen Unicode ab“ vergleicht die Prüfsummen der Formatbytes für 2⁵³, 2⁵³ + 1 und `Long.MAX_VALUE` mit festen Sollwerten. Ein einzelnes Surrogat im Schlüsselbezeichner löst beim Bilden der Bytes `IllegalArgumentException` aus. |
| 10 · F59 | SPEC-440 Nr. 6 d), SPEC-441 Nr. 2 g) | „beide Schreiber weisen ein Ereignis aus einer fremden Kette mit ScopeViolation ab“ und „beide Schreiber weisen eine zu große I-JSON-Zahl mit IllegalArgumentException ab“ prüfen den exakten Typ am öffentlichen Port. Ein gültiges erstes Ereignis mit einem solchen zweiten Entwurf führt zu keinem Aufruf von `AuditLog.append`. „Audit prüft alle I-JSON-Werte vor dem ersten Append eines Pakets“ belegt im Core zusätzlich beide zulässigen Zahlgrenzen, ungültigen Unicode und den Erhalt früherer Ereignisse. |
| 10 · F59 | SPEC-314 Nr. 4 c) | „before und after tragen nur JSON-Werte“ prüft verschachtelte zulässige Werte und die Abweisung von Zyklen, Bruchzahlen und weiteren unzulässigen Werten beim Bilden der Governance-Daten. |
| 11 · F60 | SPEC-382 Nr. 1 b), SPEC-128 | „Laufzeitabbrueche aus Lesesicht und Policy bleiben unveraendert und tragen die Korrelations-ID im Log“ erhält bei beiden Ursprüngen denselben Fehler zurück. Die Lognachricht enthält die Korrelations-ID, zweimal `ABORTED` und einen leeren Code. Parameterwerte und angehängter Fehler fehlen. |
| 12 · F61 | SPEC-382 Nr. 2 f) | „Abweisung inaktiver Identitaet wird auch ohne Policyfrage korreliert protokolliert“ und „Provider-Ausfall bleibt POLICY_UNAVAILABLE bei normalem und werfendem Log-Handler“ beobachten den Schreibversuch bei beiden Handlern. Der Aufrufer erhält bei inaktiver Identität jeweils `ACCESS_DENIED`, beim Ausfall des Rollenproviders jeweils `POLICY_UNAVAILABLE`. |

**Review und Lerneintrag.** Im
[Erstbericht F-1](../../../reviews/2026-12-20-slice-570-abweichungen-von-blf-security-angleichen.md#findings)
blieb der falsche Ausnahmetyp des PostgreSQL-Testschreibers im gemeinsamen Fall grün. Als neue Prüffälle in
`make test` unterscheiden die beiden Kopplungsfälle zu Nr. 10 am selben Port die genauen Ausnahmetypen
und beobachten den ersten möglichen Aufruf des Speicherports. Die Rotproben in §3 zeigen für jeden Schreiber
den falschen Typ auf JDK 21 und 25. Die [Nachschau](../../../reviews/2026-12-20-slice-570-nachschau.md#findings)
schließt F-1. Die [Verifikation](../../../reviews/2026-12-20-slice-570-verifikation.md)
bestätigt beide Lieferpunkte. Sensorindex und Beschreibung von [`make test`](../../../../harness/sensors/test.md)
führen die Prüfungen. Die bestehenden Portsignaturen und die Spezifikation bleiben gültig.

**Laufbelege.** Auf Basis von `ff91ed37f` auf `main` bestätigt die Verifikation den integrierten
Lieferstand mit den Änderungen an beiden Schreibern, den vier Testdateien, den Sensorbeschreibungen,
der Abdeckungsmatrix und den Stempeln. `make gates` bestand. `make spec-abdeckung` endete mit Exit 0
und meldete 2828 Fälle mit Kennung, 592 Festlegungen ohne Nachweis und null Formbefunde.
`make stempel-check` bestätigte gültige Integrations- und Generatorstempel. `make integration-test`
führte die PostgreSQL-Integrationseinheit aus und meldete PASS.

**E2E an der Slice-Closure.** Der Kopplungsfall unter `referenzanwendung/src/test/` löste die Läufe nach
SPEC-542 Anm. 10 Nr. 6 b) und Nr. 7 aus. Beide Targets liefen nacheinander auf dem sauberen
Zweigstand `7a8d1f3ce` nach Integration des Hauptzweig-Vorgängers `ff91ed37f`. Gegenüber dem geprüften
Lieferstand `aa7290750` enthält dieser Stand zusätzlich den Bericht der Nachschau.
[Entscheidung zum E2E-Beleg](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

| Target in Laufreihenfolge | Commit | Exit | Wandzeit | JUnit-Ergebnis |
|---|---|---:|---:|---|
| `make e2e-embedded` | `7a8d1f3ce` | 0 | 360,81 s | `durchstichTest` 184 Fälle |
| `make keycloak-e2e-embedded` | `7a8d1f3ce` | 0 | 160,12 s | `keycloakTest` 12 Fälle und `ganzerWegTest` 1 Fall |

Alle drei Laufnachweise nennen denselben Commit, `sauber=ja` und Exit 0. Die 197 Fälle bestanden ohne
übersprungene Fälle. Zusammen dauerten die Targets 520,93 s. Der Slice änderte den Unit-Kopplungsfall.

**Beobachtungs-Register.** F-1 ergänzt die vorhandene Klasse
[`BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest`](../observations/BEO-ALL/fall-legt-verstoss-gegen-die-spezifikation-fest/evidence/slice-570.md).
Die drei Paarungen prüft die Closure von [wave-004-kern](../wave-004-kern.md).

**Folge-Slices.**
[Slice 514 §2](../open/slice-514-aufbewahrungsverfahren-berechtigungsabfragen-und-tls-pruefung-bauen.md)
trägt den Fall am Prüfpunkt-Erzeuger zu F58. Er beobachtet, dass bei unzulässigen Zeichen der Aufruf von
`sign`, der Prüfpunkt und das Ereignis `AUDIT_CHECKPOINT` ausbleiben. Die übrigen Nummern von slice-448
bleiben gemäß §1 bei slice-448 und slice-571.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*` (Default des Repos, `harness/conventions.md`).

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-19 durchgegangen. Treffer:
`BEO-ALL/fall-schreibt-ist-fest-wo-die-spezifikation-schweigt` — die Klasse dieses Slice.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
