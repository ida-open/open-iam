# Slice slice-382: Teststufen in der Spezifikation festlegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität) ·
[LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) ·
[LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) ·
[LH-FA-21](../../../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) ·
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) (§Folgen für die Spezifikation) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) ·
[ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) ·
[ADR-0101](../../adr/0101-abdeckungsziel-allein-an-make-test.md).

**Berührte Spec-Stellen:** neuer Eintrag in `specification.md` §7 mit der nächsten freien `SPEC`-Kennung (Teststufen,
vergeben: `SPEC-542` mit Anm. 10) · `SPEC-024` · `SPEC-513` Anm. 6 · `SPEC-054` · `SPEC-088` · `SPEC-540` Anm. 9 ·
gefunden nach §3: `SPEC-537` Anm. 8 Nr. 10 · `SPEC-111` · `SPEC-280`.

**Verantwortlich:** Claude (Zweig `slice-382`).

**Autor:** Claude (Planner). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Spezifikation führt die drei Teststufen nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md)
als neuen Eintrag in §7 mit eigener `SPEC`-Kennung, `SPEC-024`, `SPEC-513` Anm. 6, `SPEC-054`, `SPEC-088` und `SPEC-540`
sind nach §Folgen für die Spezifikation der ADR nachgezogen, und die Liste der umgestellten Adapter steht leer. Ohne
diese Stellen wird nichts gestempelt (ADR §Übergang, Schritt 1). Den Text schreibt der Architect; der Slice hat keinen
Code.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Code, kein Target, kein Stempel — Rahmen und erste Integrationseinheit baut `slice-384`; die Zeilen in
  `harness/README.md` §Sensors entstehen mit den Targets, nicht mit ihrer Festlegung.
- Kein Eintrag in die Liste der umgestellten Adapter — ihn trägt der Slice, der die Bedingungen herstellt (§Übergang der
  ADR): `slice-384`, `slice-387`, `slice-388`.
- Keine Änderung am Lastenheft — der Change Request nach §Folgen für das Lastenheft der ADR ist ein eigener Vorgang des
  Menschen. Der neue Eintrag führt die Stufe „Integration“ neben dem Begriff „Integrations-E2E“ des Lastenhefts und
  schränkt dessen Wortlaut nicht ein: Jeder Pflichtfall, den das Lastenheft je Komposition verlangt, bleibt E2E.
- Keine Umbenennung der Durchstich-Targets — sie bestehen bis zur vollständigen Umstellung (`slice-389`); die Liste der
  E2E-Auslöser nennt Pfade, keine Targets, die es noch nicht gibt.
- Kein Verweis der Spezifikation auf ADR, Slice oder Welle, auch nicht in der Historie — Decken-Regel; die Kante zeigt
  über `Schärft:` der ADR aufwärts.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [x] Neuer Eintrag in §7 mit der nächsten freien `SPEC`-Kennung: Stufen nach Nr. 1 der ADR samt den Projekten des Core
      (`blf/core/`, `iam/application/`), Einheit und Eingänge der Integration nach Nr. 2, Stichprobe nach Nr. 3,
      Pflichtläufe nach Nr. 4 mit der geschlossenen Liste der E2E-Auslöser an der Slice-Closure, Targets je Stufe,
      DDL-Fixture, Ableitung und Generator-Einheit nach Nr. 8, die Bedingungen „umgestellt“ und „vollständige
      Umstellung“ nach §Übergang und die leere Liste der umgestellten Adapter.
- [x] Nachzug der fünf Stellen nach §Folgen für die Spezifikation der ADR: `SPEC-024` (Unit-Tests), `SPEC-513` Anm. 6
      (Einheitenart Integration, Stichprobe im Aggregat, `make stempel-check` nennt ungültige Integrationsstempel und
      ist rot für den Stempel eines E2E- oder Durchstich-Laufs), `SPEC-054` und `SPEC-088` (Slice-Closure nach Nr. 4 a)
      und b), Welle-Closure nach Nr. 4 c), Stufe „Main / Integration“ mit einem Namen ohne „Integration“, Zeile
      „Release“ mit den Integrationseinheiten ohne Stempel), `SPEC-540` (Gegenstand des Messlaufs nach Nr. 6); je eine
      Zeile in der Historie.
- [x] Übergang vollständig: §3 trägt vor dem Text die Matrix aus Umstellungsstand (kein Adapter · mindestens einer ·
      vollständig) und Diff-Art (allein Core · umgestellte Adapter und Core · übrige mit Code · allein Doku), je Zelle
      die Pflichtläufe der Slice-Closure; der neue Eintrag hat für jede Zelle einen Satz, und keine Zelle ist offen.
- [x] `make gates` grün: Exit 0 auf `7cc22b3f9` (Zweig `slice-382`), kein Stempel geändert. Vorgänger auf `main`:
      `012351320`; bis zum belegten Stand geändert allein `spec/specification.md`, dieser Plan und
      `docs/reviews/2026-12-11-slice-382-spec.md` (`AGENTS.md` §6). Der Diff ändert allein Dokumente; die
      Closure fährt keine Durchstiche
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt für Diffs außerhalb
      der Doku).
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` §7 | neu | Eintrag der Teststufen mit eigener `SPEC`-Kennung (§2, erster Punkt) |
| `spec/specification.md` (`SPEC-024`, `SPEC-513`, `SPEC-054`, `SPEC-088`, `SPEC-540`, Historie) | update | Nachzug nach §Folgen für die Spezifikation der ADR |
| Zuordnung der Anforderungen in `spec/specification.md` | update | Die Zeilen von [LH-QA-20](../../../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme) und [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung) nennen die neue Kennung, wenn die Tabelle die Stelle führt |

- Die Kennung vergibt der Architect beim Schreiben nach der höchsten in der Spezifikation vergebenen (`AGENTS.md` §5,
  Regel 2), nicht dieser Plan.
- Vor dem Text sucht der Lauf jede weitere Stelle der Spezifikation, die die Durchstich-Targets, den Pflichtlauf an der
  Closure, „Integrationstest“ oder die Stufe „Main / Integration“ nennt (etwa `SPEC-081`, `SPEC-136`, `SPEC-307`,
  `SPEC-089`), und nennt sie hier mit Ausgang: nachgezogen oder unberührt mit Grund. Die fünf Stellen der ADR sind die
  Untergrenze, nicht die Liste.
- Die Matrix des dritten Liefer-Punkts steht hier vor dem Text; ihre Zellen folgen aus §Übergang und Nr. 4 der ADR,
  nicht aus der Lesart des Lauf.

**Gewählte Form (Architect, 2026-12-11).** Der neue Eintrag ist eine Zeile der Tabelle in §7 mit Anmerkung, wie
`SPEC-513`, `SPEC-537` und `SPEC-540`: `SPEC-542` mit Anm. 10 „Teststufen“ in elf Nummern (Stufen und Core ·
Integrationseinheit und Targets · Eingänge · Lauf, Vorbedingungen und Stichprobe · `make stempel-check` · Pflichtläufe
a) bis d) · geschlossene Liste der E2E-Auslöser · DDL, Ableitung, Generator-Einheit · Übergang mit der geprüften Liste
der umgestellten Adapter · Proben · Grenze). Kennung: Die höchste Kennung auf `main` ist `SPEC-540`; `SPEC-541` war
vergeben und ist
zurückgenommen, die Review-Berichte nennen sie in anderer Bedeutung, und eine Lücke wird nicht nachbelegt
(Baseline-Regelwerk `grundlagen-source-precedence.md` §Vergabe) — deshalb `SPEC-542`. Was die ADR offen lässt und die
Spezifikation festlegt: Quellsatz `integration`, Kennungen `integration-<Projekt>-jdk<z>` und `ddl-<Projekt>`, Targets
`make integration-test`, `make integration-test-<Projekt>`, `make integration-ddl-schreiben-<Projekt>`, Compose-Dateien
`src/integration/compose.yaml` und `tools/repo/integration/compose-generator.yaml`, die Variable
`STICHPROBE_INTEGRATION`, die Menge der E2E-Targets (Anm. 10 Nr. 1 c)) und der neue Stufenname „Release-Kandidat“ statt
„Main / Integration“. Kein Name nennt „Integration“ für etwas, das E2E ist; die Integrations-E2E des Lastenhefts
ordnet Nr. 1 c) ausdrücklich der Stufe E2E zu.

**Matrix der Pflichtläufe an der Slice-Closure** (Anm. 10 Nr. 6 und Nr. 9; „6 a)“ heißt: jeder Stempel einer
Integrations- und Generator-Einheit ist gültig, sonst `make integration-test`; es gilt in jeder Zelle, nach Nr. 4 a)
der ADR ohne Ausnahme; „Durchstiche“ heißt `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`
auf dem Stand der Closure). Dateien der Doku-Ausnahme nach `SPEC-054` zählen in keiner Diff-Art mit.

| Umstellungsstand | Allein Core | Umgestellte Adapter und Core | Übrige mit Code | Allein Doku |
|---|---|---|---|---|
| Kein Adapter umgestellt | Durchstiche und 6 a) (ADR §Übergang, „jeder andere Slice mit Code“) | Zelle leer: ohne umgestellten Adapter ist ein solcher Diff einer allein im Core, es gilt die Zelle links | Durchstiche und 6 a); auch ein Diff allein unter `src/test/` eines Moduls | 6 a); keine Durchstiche, keine E2E (Doku-Ausnahme nach `SPEC-054` für Läufe mit Testumgebung) |
| Mindestens einer umgestellt | 6 a); keine Durchstiche; 6 b) löst ein solcher Diff nie aus (ADR §Übergang, erster Punkt) | 6 a); keine Durchstiche, keine E2E | Durchstiche und 6 a); auch ein Diff allein unter `src/test/` eines Moduls, das weder Core noch umgestellter Adapter ist | 6 a); keine Durchstiche, keine E2E |
| Vollständig umgestellt | 6 a) | 6 a) | 6 a) und, wenn der Diff einen Auslöser nach Anm. 10 Nr. 7 ändert, 6 b) alle E2E-Targets | 6 a); keine E2E |

Welle-Closure: bis zur vollständigen Umstellung Durchstiche auf frischem Klon und, wenn es eine Integrations- oder
Generator-Einheit gibt, `make integration-test`, danach Anm. 10 Nr. 6 c). Release: unverändert Release-Gate,
Integrations- und Generator-Einheiten ohne Stempel (Nr. 6 d)).
Jede Zelle hat ihren Satz in Anm. 10 Nr. 9 (Spiegelstriche eins bis vier, 6 a) im Satz davor), die Welle-Closure den
Satz darunter.

**Weitere Stellen (Suche nach Durchstich-Targets, Pflichtlauf an der Closure, „Integrationstest“, „Main /
Integration“, „nie gestempelt“, „mit Testumgebung“):**

| Stelle | Ausgang |
|---|---|
| `SPEC-537` Anm. 8 Nr. 10 | nachgezogen: Quellsatz `integration` zählt im Gate nicht, wie `durchstich` |
| `SPEC-111` (Satz unter der Regelmatrix) | nachgezogen: Contract-Fixtures mit Testumgebung an der Closure in den Läufen nach Anm. 10 Nr. 6 und 9 |
| `SPEC-280`, Zeilen der drei Anforderungen aus §3 oben | nachgezogen: Nachweis bzw. umsetzender Abschnitt nennt `SPEC-542` |
| `SPEC-054` „Ausnahme der Closure“ im Absatz zum Hook | nachgezogen: „Slice-Closure“ |
| `SPEC-088` Zeile „Nightly“ | nachgezogen: „Slice- oder Welle-Closure“ |
| `SPEC-081` „Gate-Lauf und Closure (Stufen nach SPEC-054, Umfang nach SPEC-111)“ | unberührt: verweist auf beide Stellen, die nachgezogen sind |
| `SPEC-089`, `SPEC-055` c) („Integrations-E2E“) | unberührt: Release-Pflicht nach dem Lastenheft; die Stufe nennt Anm. 10 Nr. 1 c) |
| `SPEC-307` (Tabelle, `START-E2E`, `MSG-E2E`, `PRC-E2E`, „je Integration“), `SPEC-299` Nr. 5 (`OWN-ADAPTER`), `SPEC-105` (`LIB-E2E`) | Text unberührt; Stufe und Auslöser stehen jetzt in Anm. 10 Nr. 1 a) bis c) und Nr. 7 (F-1, F-12), der Wortlaut dieser Stellen bleibt wahr |
| `SPEC-540` Anm. 9 Nr. 1 | nachgezogen (F-10): der Messlauf schreibt keinen Stempel |
| `SPEC-136` | unberührt: sagt allein, dass die Spezifikation das Soll der Gates beschreibt |
| `SPEC-441` Nr. 7 (5) „Der PostgreSQL-Durchstich liest …“, `ARCH-NEG-30` „Referenz-Durchstich“ | unberührt: nennen einen Fall bzw. eine Zone, keine Stufe oder Pflicht; die Stufe des Falls legt die Inventur fest |
| `SPEC-538` | unberührt: misst allein an `make test`, „Tests mit Testumgebung zählen nicht“ gilt für beide Quellsätze |

**Befunde des Reviews `docs/reviews/2026-12-11-slice-382-spec.md` und ihr Ausgang** (je Klasse, nicht je Zelle):

| Befund | Ausgang |
|---|---|
| F-1 Geschlossene Menge deckt die Bestandsstellen nicht | geschlossen in Anm. 10 Nr. 1: Was ein E2E-Target fährt, ist E2E, auch `START-E2E`, `MSG-E2E`, `PRC-E2E` an eigenem Testaufbau (Nr. 1 c) der ADR: „Ihre Targets sind die der Spezifikation“; `SPEC-307` nennt diese Targets); `LIB-E2E` ist E2E, sein Target läuft allein im Release; `OWN-ADAPTER` läuft im Testkit-Test und ist Unit (Nr. 1 a)). Testaufbauten liegen unter `referenzanwendung/` und sind damit Auslöser nach Nr. 7. Der Wortlaut „seine E2E“ für einen Testaufbau ist Teil des Change Requests (§6) |
| F-2 Eingang des Stempels mit zwei Lesarten | geschlossen in Nr. 3 c) und Nr. 8 b): Digest allein aus dem Text von `src/integration/compose.yaml` bzw. `tools/repo/integration/compose-generator.yaml`, beide Namen erfasst `make compose-pin-check`; er geht als Datei (Pfad, Art, SHA-256) nach `SPEC-513` Anm. 6 Satz 4 ein, ohne eigenen Wert |
| F-3 Ausnahme ohne Deckung in der ADR | geschlossen in Nr. 6 a), Nr. 9 und `SPEC-054`: Nr. 6 a) gilt an jeder Slice-Closure, auch der eines Doku-Diffs; die Doku-Ausnahme gilt allein für Läufe mit Testumgebung. Ein Doku-Diff kann einen Stempel ungültig machen (Markdown-Datei in einem Projektverzeichnis oder im Rahmen; heute liegt dort keine). Markdown aus den Eingängen zu nehmen widerspräche Nr. 2 b) der ADR („das ganze Verzeichnis jedes Projekts“); gewählt ist deshalb der Wortlaut von Nr. 4 a) |
| F-4 Vorbedingung ohne Exit-Zweig | geschlossen in Nr. 4: Lauf nach `make test`, Prüfung von Hülle und Bericht von `make contract-test` vor Docker, sonst Exit 2 ohne Lauf und ohne Stempeländerung |
| F-5 Zustand ohne Prüfung gegen seine Bedingung | geschlossen in Nr. 9 und Nr. 5: „umgestellt“ über die Bedingung der ADR; die Liste nennt genau die Projekte mit Quellsatz `integration`, `make stempel-check` ist rot bei Abweichung in beiden Richtungen; die Zeile „Stand“ entfällt, die vollständige Umstellung ist ein Zustand mit Bedingung (`make help` nach `SPEC-136`) |
| F-6 Pflichtlauf ohne Träger im Übergang | geschlossen in Nr. 6, Nr. 9, `SPEC-054` und `SPEC-088`: `make integration-test` ist Pflicht, wenn es eine Integrations- oder Generator-Einheit gibt |
| F-7 Wächter ohne Pflichtfall | geschlossen in Nr. 10: Proben in `make stempel-probe` (Docker im Test-Task, Klassenpfad direkt und transitiv, Vergleich der Vertragsfälle, Vorbedingungen, `make stempel-check` mit Liste), Gegenprobe des Byte-Vergleichs in Nr. 8 a) und vor dem Lauf der Generator-Einheit |
| F-8 Kennungsform mit zwei Lesarten | geschlossen in Nr. 2: „der Wert von `default` (etwa `jdk21`)“ |
| F-9 Geteilte Steuervariable | geschlossen in Nr. 4: `STICHPROBE_INTEGRATION`, fremde Kennung Exit 2, `STICHPROBE` wirkt nicht |
| F-10 Zwei Lesarten einer Schreibregel | geschlossen in Nr. 3 und `SPEC-540` Anm. 9 Nr. 1: Stempel schreibt allein ein Target nach Nr. 2; der Messlauf schreibt, ändert und löscht keinen |
| F-11 Target ohne Exit-Codes | geschlossen in Nr. 8: Exit 0 und 2, Dateien bei 2 unverändert |
| F-12 Begriff doppelt belegt | geschlossen in Nr. 1 b): Spring Boot und Micronaut sind Bausteine, keine Stufe; ihre `START-E2E` sind E2E |
| F-13 Commit löst auf `main` nicht auf | geschlossen in §2: der Beleg nennt den Vorgänger auf `main` und die Dateien bis zum belegten Stand (`AGENTS.md` §6) |
| F-14 Fitness Function ohne Festlegung | geschlossen in Nr. 2 (Allowlist der Projektkanten, `make architecture-check`) und Nr. 10 (Probe mit Docker-Aufruf in `make stempel-probe`) |
| F-15 Wiedervergabe einer Anmerkungsnummer | akzeptiertes Negativ: Eine Anmerkungsnummer ist eine Position in §7, keine Kennung; die Berichte zu slice-328 nennen „Anm. 10“ stets mit `SPEC-541`, das nicht wiederkehrt. Eine Umnummerierung brächte eine Lücke in der Folge der Anmerkungen und nichts Auflösbares |
| F-16 Grenze ohne ihren Träger | geschlossen in Nr. 11: die Pflichtläufe nach Nr. 6 a) bis c) und Nr. 9 hält die Verifikation der Slice- und Welle-Closure |

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) ist `Accepted`
(erfüllt am 2026-12-11); kein Slice in `in-progress/` ändert eine der berührten Spec-Stellen. Läuft neben `slice-383`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next` (zu groß, zurück zur Zerlegung): Die Suche nach weiteren Stellen (§3) findet so viele, dass der
  Nachzug nicht in einen Lauf passt; dann teilt der Planner in den neuen Eintrag und den Nachzug.
- `in-progress` → `open` (blockiert): Die ADR trägt eine Zelle der Matrix nicht eindeutig; dann entscheidet der
  Architect mit einer Folge-ADR oder der Mensch, bevor der Satz entsteht.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make docs-check` und `make gates` sind auf `main` grün, und die Closure-Notiz verankert Review und
Verifikation. Danach darf `slice-384` stempeln.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Weitere Stellen der Spezifikation hängen an der Pflicht der drei Durchstiche oder nutzen „Integration“ in einer
  anderen Bedeutung, und der Nachzug übersieht eine; die Spezifikation widerspricht sich dann selbst.
- Der neue Name der Stufe „Main / Integration“ und die Stufe „Integration“ kollidieren mit „Integrations-E2E“ des
  Lastenhefts, bis der Change Request entschieden ist; ein Leser liest die Integrationseinheit als Erfüllung einer
  Integrations-E2E.
- Lücken des Lastenhefts zu den Stufen, Teil des späteren Change Requests (ADR §Folgen für das Lastenheft); die
  Spezifikation schränkt keinen Wortlaut ein, jeder Pflichtfall je Komposition bleibt E2E im Release:
  - „Integrations-E2E“ in
    [LH-QA-24](../../../../spec/lastenheft.md#lh-qa-24--reproduzierbare-keycloak-integrations-e2e),
    [LH-QA-27](../../../../spec/lastenheft.md#lh-qa-27--reproduzierbare-scim-integrations-e2e),
    [LH-QA-28](../../../../spec/lastenheft.md#lh-qa-28--reproduzierbare-ldap-integrations-e2e),
    [LH-QA-29](../../../../spec/lastenheft.md#lh-qa-29--reproduzierbare-cloud--und-infrastruktur-integrations-e2e),
    [LH-QA-30](../../../../spec/lastenheft.md#lh-qa-30--reproduzierbare-datenbank-integrations-e2e),
    [LH-QA-36](../../../../spec/lastenheft.md#lh-qa-36--reproduzierbare-active-directory-integrations-e2e),
    [LH-QA-41](../../../../spec/lastenheft.md#lh-qa-41--reproduzierbare-sap-successfactors-integrations-e2e) und
    [LH-FA-05](../../../../spec/lastenheft.md#lh-fa-05--provisionierung) g): Der Begriff kollidiert mit der Stufe
    Integration; das Lastenheft hat keinen Begriff für den Integrationstest ohne Komposition. Anm. 10 Nr. 1 c) ordnet
    die Integrations-E2E der Stufe E2E zu; Glossar oder Umbenennung entscheidet der Change Request.
  - Messmethode derselben Anforderungen: alle Pflichtfälle des Connectors je Komposition, auch die, die allein den
    Connector gegenüber dem Ziel betreffen; die Integrationseinheit ersetzt davon nichts.
  - [LH-QA-34](../../../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung): zwei Nachweise in einem
    Satz (Gleichheit je Komposition, Schemadatei gegen reale Testdatenbank); die Spezifikation führt die DDL-Prüfung
    der Integration (Anm. 10 Nr. 8) zusätzlich, nicht statt des Nachweises je Komposition.
  - [LH-QA-21](../../../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme): „seine Testumgebung und
    seine E2E“ nennt den Integrationstest eines Bausteins nicht; `SPEC-307` bleibt beim Wortlaut. Die E2E je Baustein
    an einem eigenen Testaufbau (`START-E2E`, `MSG-E2E`) führt Anm. 10 Nr. 1 c) als E2E, weil ein E2E-Target sie
    fährt; ob das Lastenheft „E2E über eine Komposition oder einen Testaufbau“ sagt, entscheidet der Change Request
    (Vorschlag der ADR, Zeile zu dieser Anforderung).
  - [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), Messmethode:
    Konkurrenz- und Crash-Fixtures ohne Stufe; Anm. 10 Nr. 1 b) nennt Konkurrenz und Abbruch eines Adapters als Fälle
    der Integration, ohne die E2E-Assertions der Anforderung zu ersetzen.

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

Die Closure-Notiz entsteht aus den Lauf-, Review- und Verifikationsbelegen.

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

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Testquellen,
Build-Konvention, Skripte und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen. Treffer:
`BEO-ALL/spezifikation-schraenkt-den-wortlaut-des-lastenhefts-ein` (offen, 2×) — der neue Eintrag ergänzt die E2E je
Komposition, er ersetzt sie nicht; `BEO-ALL/spec-zeile-sagt-mehr-als-ihre-tragende-stelle` (offen, 2×) — jeder Satz
trägt sich aus einer Nummer der ADR; `BEO-ALL/pflichtgate-ohne-stufe` (offen, 1×) — jeder Pflichtlauf bekommt seine
Stufe; `BEO-ALL/folgestelle-der-zusage-nicht-benannt` (offen, 2×) — die Suche nach weiteren Stellen in §3.

Alle berührten Sub-Areas GF.
