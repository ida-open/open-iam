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
gefunden nach §3: `SPEC-537` Anm. 8 Nr. 10 · `SPEC-111` · `SPEC-280` · `SPEC-307`.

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
- [x] `make gates` grün: Exit 0 auf `da30f9a3f` (Zweig `slice-382`), kein Stempel geändert. Vorgänger auf `main`:
      `012351320`; bis zum belegten Stand geändert allein Dokumente: `spec/specification.md`, dieser Plan, die drei
      Review-Berichte zu slice-382 unter `docs/reviews/`, die ADR zur Slice-Closure je Komposition samt Index und die
      Pläne von slice-383, slice-384 und slice-389 (`AGENTS.md` §6). Der Diff ändert allein Dokumente; die
      Closure fährt keine Durchstiche
      ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) gilt für Diffs außerhalb
      der Doku).
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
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
`STICHPROBE_INTEGRATION`, die geschlossene Tabelle der Targets mit Testumgebung samt den E2E-Targets (Anm. 10 Nr. 1),
die geschlossene Form der Compose-Datei (Nr. 3), die Zeile „Vollständige Umstellung“ (Nr. 9) und der neue Stufenname
„Release-Kandidat“ statt „Main / Integration“. Kein Name nennt „Integration“ für etwas, das E2E ist; die
Integrations-E2E des Lastenhefts ordnet Nr. 1 c) ausdrücklich der Stufe E2E zu.

**Matrix der Pflichtläufe an der Slice-Closure** (Anm. 10 Nr. 6 und Nr. 9; „6 a)“ heißt: jeder Stempel einer
Integrations- und Generator-Einheit ist gültig, sonst `make integration-test`; es gilt in jeder Zelle, nach Nr. 4 a)
der ADR ohne Ausnahme; „Durchstiche“ heißt `make durchstich`, `make durchstich-keycloak`, `make durchstich-ganzer-weg`
auf dem Stand der Closure). Dateien der Ausnahme der Slice-Closure nach `SPEC-054` zählen in keiner Diff-Art und in
keinem Umstellungsstand mit; sie lösen keinen Lauf nach Nr. 9 aus, 6 a) gilt für sie wie für jeden Diff. Eine Datei
unter `referenzanwendung/`, auch Markdown, ist Auslöser nach Nr. 7.

| Umstellungsstand | Allein Core | Umgestellte Adapter und Core | Übrige mit Code | Allein Doku |
|---|---|---|---|---|
| Kein Adapter umgestellt | Durchstiche und 6 a) (ADR §Übergang, „jeder andere Slice mit Code“) | Zelle leer: ohne umgestellten Adapter ist ein solcher Diff einer allein im Core, es gilt die Zelle links | Durchstiche und 6 a); auch ein Diff allein unter `src/test/` eines Moduls | 6 a), auch mit `make integration-test`, wenn ein Stempel ungültig ist; keine Durchstiche, keine E2E (Dateien der Ausnahme sind kein Auslöser nach Nr. 6 b) und Nr. 9) |
| Mindestens einer umgestellt | 6 a); keine Durchstiche; 6 b) löst ein solcher Diff nie aus (ADR §Übergang, erster Punkt) | 6 a); keine Durchstiche, keine E2E | Durchstiche und 6 a); auch ein Diff allein unter `src/test/` eines Moduls, das weder Core noch umgestellter Adapter ist | 6 a); keine Durchstiche, keine E2E |
| Vollständig umgestellt | 6 a) | 6 a) | 6 a) und, wenn der Diff einen Auslöser nach Anm. 10 Nr. 7 ändert, 6 b) alle E2E-Targets der Tabelle in Nr. 1, darunter `make security-negative-test` | 6 a); keine E2E |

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
| `SPEC-307` (Spalte „E2E“, `START-E2E`, `MSG-E2E`, `PRC-E2E`, „je Integration“) | nachgezogen (N-3, N-6): „je Starter“, `PRC-E2E` in der weiteren Komposition, jeder Fall der Spalte hat die Stufe seiner Bindung nach Anm. 10 Nr. 1 d) |
| `SPEC-299` Nr. 5 (`OWN-ADAPTER`), `SPEC-105` (`LIB-E2E`), `SPEC-455` Nr. 7 (`OBS-CT`) | unberührt: die Stufe folgt aus der Bindung (Anm. 10 Nr. 1 c) und d)), der Wortlaut nennt keine Stufe |
| `SPEC-050`, `SPEC-098`, `SPEC-036`, `SPEC-037`, `SPEC-064`, `SPEC-203`, `SPEC-065` | unberührt: Stufe und Pflichtlauf jedes ihrer Targets stehen in der Tabelle von Anm. 10 Nr. 1 (N-2); `SPEC-054` nennt `make security-negative-test` an beiden Closure-Arten statt „schneller Negativtests“ |
| `SPEC-513` Anm. 6 Satz 6 | nachgezogen (N-9): `STICHPROBE` mit einer Kennung einer Integrations- oder Generator-Einheit ist Exit 2; das tut `tools/repo/stempel.sh` heute schon, weil `make test` diese Einheiten nicht kennt |
| `SPEC-399` `POL-E2E-019` (Orakel `POL-CT-05` über `OWN-ADAPTER-04`) | unberührt; Träger slice-383 (R-5) |
| `SPEC-540` Anm. 9 Nr. 1 | nachgezogen (F-10): der Messlauf schreibt keinen Stempel |
| `SPEC-136` | unberührt: sagt allein, dass die Spezifikation das Soll der Gates beschreibt |
| `SPEC-441` Nr. 7 (5) „Der PostgreSQL-Durchstich liest …“, `ARCH-NEG-30` „Referenz-Durchstich“ | unberührt: nennen einen Fall bzw. eine Zone, keine Stufe oder Pflicht; die Stufe des Falls legt die Inventur fest |
| `SPEC-538` | unberührt: misst allein an `make test`, „Tests mit Testumgebung zählen nicht“ gilt für beide Quellsätze |

**Befunde des Reviews `docs/reviews/2026-12-11-slice-382-spec.md` und ihr Ausgang** (je Klasse, nicht je Zelle):

| Befund | Ausgang |
|---|---|
| F-1 Geschlossene Menge deckt die Bestandsstellen nicht | in der Nachschau wiedergefunden (N-1, N-2, N-6) und dort geschlossen |
| F-2 Eingang des Stempels mit zwei Lesarten | in der Nachschau wiedergefunden (N-4) und dort geschlossen |
| F-3 Ausnahme ohne Deckung in der ADR | geschlossen in Nr. 6 a), Nr. 9 und `SPEC-054`: Nr. 6 a) gilt an jeder Slice-Closure, auch der eines Doku-Diffs; die Doku-Ausnahme gilt allein für Läufe mit Testumgebung. Ein Doku-Diff kann einen Stempel ungültig machen (Markdown-Datei in einem Projektverzeichnis oder im Rahmen; heute liegt dort keine). Markdown aus den Eingängen zu nehmen widerspräche Nr. 2 b) der ADR („das ganze Verzeichnis jedes Projekts“); gewählt ist deshalb der Wortlaut von Nr. 4 a) |
| F-4 Vorbedingung ohne Exit-Zweig | geschlossen in Nr. 4: Lauf nach `make test`, Prüfung von Hülle und Bericht von `make contract-test` vor Docker, sonst Exit 2 ohne Lauf und ohne Stempeländerung |
| F-5 Zustand ohne Prüfung gegen seine Bedingung | in der Nachschau wiedergefunden (N-7) und dort geschlossen; die Liste der umgestellten Adapter hält `make stempel-check` gegen die Projekte mit Quellsatz `integration` in beiden Richtungen |
| F-6 Pflichtlauf ohne Träger im Übergang | geschlossen in Nr. 6, Nr. 9, `SPEC-054` und `SPEC-088`: `make integration-test` ist Pflicht, wenn es eine Integrations- oder Generator-Einheit gibt |
| F-7 Wächter ohne Pflichtfall | geschlossen in Nr. 10: Proben in `make stempel-probe` (Docker im Test-Task, Klassenpfad direkt und transitiv, Vergleich der Vertragsfälle, Vorbedingungen, `make stempel-check` mit Liste), Gegenprobe des Byte-Vergleichs in Nr. 8 a) und vor dem Lauf der Generator-Einheit |
| F-8 Kennungsform mit zwei Lesarten | in der Nachschau wiedergefunden (N-5) und dort geschlossen |
| F-9 Geteilte Steuervariable | in der Nachschau wiedergefunden (N-9) und dort geschlossen |
| F-10 Zwei Lesarten einer Schreibregel | geschlossen in Nr. 3 und `SPEC-540` Anm. 9 Nr. 1: Stempel schreibt allein ein Target nach Nr. 2; der Messlauf schreibt, ändert und löscht keinen |
| F-11 Target ohne Exit-Codes | geschlossen in Nr. 8: Exit 0 und 2, Dateien bei 2 unverändert |
| F-12 Begriff doppelt belegt | in der Nachschau wiedergefunden (N-3) und dort geschlossen |
| F-13 Commit löst auf `main` nicht auf | geschlossen in §2: der Beleg nennt den Vorgänger auf `main` und die Dateien bis zum belegten Stand (`AGENTS.md` §6) |
| F-14 Fitness Function ohne Festlegung | geschlossen in Nr. 2 (Allowlist der Projektkanten, `make architecture-check`) und Nr. 10 (Probe mit Docker-Aufruf in `make stempel-probe`) |
| F-15 Wiedervergabe einer Anmerkungsnummer | akzeptiertes Negativ: Eine Anmerkungsnummer ist eine Position in §7, keine Kennung; die Berichte zu slice-328 nennen „Anm. 10“ stets mit `SPEC-541`, das nicht wiederkehrt. Eine Umnummerierung brächte eine Lücke in der Folge der Anmerkungen und nichts Auflösbares |
| F-16 Grenze ohne ihren Träger | geschlossen in Nr. 11: die Pflichtläufe nach Nr. 6 a) bis c) und Nr. 9 hält die Verifikation der Slice- und Welle-Closure |

**Befunde der Nachschau `docs/reviews/2026-12-11-slice-382-nachschau.md` und ihr Ausgang** (je Klasse):

| Befund | Ausgang |
|---|---|
| N-1, N-6 Geschlossene Menge deckt die Bestandsstellen nicht (Stufe) | geschlossen in Anm. 10 Nr. 1: einziges Kriterium ist die Bindung, nicht Name, Ort oder Target (Nr. 1 Satz 2 der ADR). Ein Test, der Core und mindestens einen Adapter gegen eine Testumgebung bindet, ist weder Unit noch Integration und damit E2E (`START-E2E`, `MSG-E2E`, `LIB-E2E`); Nr. 1 d): ein Fall anderer Bindung im Quellsatz der E2E oder in einem Target der Tabelle ist ein Befund der Inventur, kein E2E. `PRC-E2E` steht nicht mehr unter den Testaufbauten |
| N-2 Geschlossene Menge deckt die Bestandsstellen nicht (Targets) | geschlossen in Anm. 10 Nr. 1: geschlossene Tabelle aller Targets mit Testumgebung der Spezifikation mit Stufe und Pflichtlauf an Slice-Closure, Welle-Closure und Release, darunter `make security-negative-test`, `make oidc-security-check`, `make embedded-smoke`, `make conformance-check` (E2E-Targets, bei Auslöser), `make library-first-e2e`, `make consumer-smoke`, `make performance-test` (allein Release, mit Grund); Targets ohne Test einer Stufe benannt. `SPEC-054` und `SPEC-088` nennen an beiden Closure-Arten „alle E2E-Targets nach Anm. 10 Nr. 1, darunter `make security-negative-test`“; eine Lesart je Closure-Art |
| N-3 Begriff doppelt belegt | geschlossen in Anm. 10 Nr. 1 d) und `SPEC-307`: Ein Vertragsfall ist gegen Fake oder Beispiel-Adapter Unit, gegen das echte System Integration; `OWN-ADAPTER` ist Unit, `OBS-CT` Integration; die Spalte „E2E“ in `SPEC-307` nennt den Nachweis des Bausteins, jeder Fall hat die Stufe seiner Bindung. Die übrigen Bedeutungen von „Integration“ (Starter, Schnittstellen, „Integrations-E2E“) nennt Nr. 1 d). Der Widerspruch zum Wortlaut „seine E2E“ des Lastenhefts steht in §6 als Teil des Change Requests |
| N-4 Eingang des Stempels mit zwei Lesarten | geschlossen in Anm. 10 Nr. 3: geschlossene Menge der Formen, die eine Datei einbringen (`volumes` kurz und lang mit `bind`, `env_file`, `file` unter `configs` und `secrets`), und geschlossene Form der Compose-Datei (Schlüssel oberster Ebene und je Dienst). `build`, `extends`, `include`, `name`, Volumes mit `driver_opts` und jeder andere Schlüssel verletzen sie: Lauf Exit 2 vor Docker, `make stempel-check` rot (Nr. 5), also ein Wächter in `make gates`; Compose läuft allein mit `-f` auf diese Datei. Proben in Nr. 10. Abgewiesen statt gehasht sind `build` (das `FROM` eines Dockerfiles hält `make compose-pin-check` nicht) und `extends`/`include` (eine zweite Compose-Datei, deren Name das Pin-Gate nicht sicher erfasst) |
| N-5 Kennungsform mit zwei Lesarten | geschlossen in Nr. 2: `jdk<z>` mit `<z>` dem Wert des Eintrags, sonst von `default`; Beispiel aus `default=21`: `integration-blf-archive-postgresql-jdk21` |
| N-7 Zustand ohne Prüfung gegen seine Bedingung | geschlossen in Nr. 9: die vollständige Umstellung ist die Slice-Closure, nach der die Bedingung gilt (Ereignis wie in der ADR); ihr Diff setzt die Zeile „Vollständige Umstellung“ auf `erfolgt`, die Verifikation dieser Closure hält die Bedingung, ein später falsch abgelegter Fall ist ein Befund der Inventur und macht sie nicht rückgängig |
| N-8 Ausnahme mit Geltung nur in einer Phase | geschlossen in Nr. 6 (Einleitung), Nr. 7 und `SPEC-054`: dieselbe Ausnahme, auch Markdown unter `referenzanwendung/`, in jedem Zustand; Nr. 11 nennt die Grenze (Markdown, das ein Szenario liest) |
| N-9 Geteilte Steuervariable ohne Abgrenzung | geschlossen in Nr. 4 und `SPEC-513` Anm. 6 Satz 6: in beiden Richtungen Exit 2 für eine Kennung der anderen Stufe, Probe in Nr. 10 |
| N-10 Adressform uneinheitlich | geschlossen: Historie nennt „Satz 8“ |
| N-11 Begründung weiter als die Regel | geschlossen in der Matrix oben: Spalte „Allein Doku“ nennt 6 a) samt `make integration-test` bei ungültigem Stempel und begründet allein die fehlenden Läufe nach Nr. 6 b) und Nr. 9 |
| N-12 Wächter ohne Pflichtfall | geschlossen in Nr. 2 und Nr. 10: die Allowlist gilt auch für die Konfigurationen des Quellsatzes, ein Beispiel nach `SPEC-082` mit einer Kante außerhalb ist Befund von `make architecture-check`. Das Beispiel legt slice-384 an, der den Rahmen baut |
| N-13 Pin an zwei Orten | akzeptiertes Negativ: Grenze in Nr. 11, die Gleichheit beider Pins hält das Review, solange beide Dateien ihn tragen; ein Wechsel des Pins ist selten und berührt beide Dateien im selben Diff, ein eigenes Gate dafür trägt mehr als der Fehler kostet |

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
    seine E2E“ verlangt für jeden Baustein E2E und nennt den Integrationstest eines Bausteins nicht. Nach der Bindung
    (Anm. 10 Nr. 1 d)) hat das Testkit keine E2E: `OWN-ADAPTER` ist Unit, und die Gegenprobe „ein Baustein ohne
    E2E-Lauf lässt das Gate fehlschlagen“ hätte für `blf-testing` und `open-iam-testing` keinen E2E-Lauf, den sie
    zählt. `OBS-CT` in der Spalte „E2E“ von `blf-observability-otel` ist Integration; E2E bleibt dort E2E-015. Die
    E2E je Baustein an einem eigenen Testaufbau (`START-E2E`, `MSG-E2E`) ist E2E nach der Bindung (Core und Adapter
    gegen eine Testumgebung), das Lastenheft sagt aber „Komposition“. Die Spezifikation schränkt den Wortlaut nicht
    ein: `SPEC-307` behält die Spalte „E2E“ als Nachweis des Bausteins und nennt die Stufe jedes Falls. Ob das
    Lastenheft „Nachweis“ statt „E2E“ je Baustein sagt und „E2E über eine Komposition oder einen Testaufbau“,
    entscheidet der Change Request (Vorschlag der ADR, Zeile zu dieser Anforderung).
  - [LH-QA-22](../../../../spec/lastenheft.md#lh-qa-22--nachweis-vollständiger-prozesswirkungen), Messmethode:
    Konkurrenz- und Crash-Fixtures ohne Stufe; Anm. 10 Nr. 1 b) nennt Konkurrenz und Abbruch eines Adapters als Fälle
    der Integration, ohne die E2E-Assertions der Anforderung zu ersetzen.

- Befunde der dritten Runde `docs/reviews/2026-12-11-slice-382-review-r3.md` und ihr Träger:
  - R-3: slice-384, §2.
  - R-5 und R-6: slice-383, §2.
  - R-8: slice-389, §2.
  - R-7: Change Request zum Lastenheft (Testkit ohne E2E-Lauf nach dem Wortlaut „seine E2E“).
  - R-12: Hinweis an [ADR-0103](../../adr/0103-e2e-an-der-slice-closure-je-betroffener-komposition.md) vor der Annahme.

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

- **Ergebnis:** `SPEC-542` (Anm. 10) legt die drei Teststufen nach
  [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) fest; `SPEC-024`, `SPEC-513`, `SPEC-054`, `SPEC-088`
  und `SPEC-540` sind nachgezogen. Kein Code, kein Target, kein Stempel.
- **Belege:** `make gates` Exit 0 auf `68c364c09` (Verifikation; Vorgänger auf `main` `012351320`). Durchstiche
  entfallen: Der Diff ändert allein Dokumente
  ([ADR-0071](../../adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).
- **Doku-Update:** Die Spezifikation ist der Gegenstand; kein weiterer öffentlicher Vertrag berührt.
- **Review:** [r1](../../../reviews/2026-12-11-slice-382-spec.md) ·
  [Nachschau](../../../reviews/2026-12-11-slice-382-nachschau.md) ·
  [r3](../../../reviews/2026-12-11-slice-382-review-r3.md); die blockierenden Befunde R-1, R-2 und R-4 sind in
  `da30f9a3f` behoben. **Verifikation:** [bestanden](../../../reviews/2026-12-11-slice-382-verifikation.md), ein LOW
  ohne Auflage.
- **[ADR-0103](../../adr/0103-e2e-an-der-slice-closure-je-betroffener-komposition.md)** bleibt `Proposed`; die
  Spezifikation folgt ihr nicht.
- **Risiken aus §6:**
  - Übersehene Stellen: eingetreten (R-4 behoben; R-5 und R-6) → slice-383.
  - Begriff „Integration“ gegen „Integrations-E2E“ und Lücken des Lastenhefts: weiter offen bis zum Change Request →
    `BEO-ALL/lastenheft-wortlaut-wartet-auf-change-request`.
  - Befunde der dritten Runde: R-3 eingetreten → slice-384; R-5 und R-6 → slice-383; R-8 → slice-389; R-7 weiter
    offen, Change Request zum Lastenheft → derselbe Register-Eintrag; R-12 entfallen für diesen Slice: Die
    Spezifikation folgt der ADR zur Slice-Closure je Komposition nicht, der Hinweis gilt ihrer Annahme und steht im
    Review r3.
- **Steering-Loop-Eintrag (geschärfte Regel, verkörpert):** Drei Review-Runden an der Spezifikation brachten vor allem
  Formulierungsbefunde. Bei einem Review an einer Spezifikation blockieren allein ein Widerspruch zu ADR oder
  Lastenheft, ein Verstoß gegen die Decken-Regel und eine Zusage ohne Prüfform.
  — liegt in `.claude/agents/reviewer.md`, „In diesem Repo“ · seit slice-382.
- **Beobachtungs-Register:** `BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder`
  ([Beleg](../observations/BEO-ALL/befundklasse-kehrt-in-nachrunden-wieder/evidence/slice-382.md); 2×) · neu
  `BEO-ALL/lastenheft-wortlaut-wartet-auf-change-request`
  ([Beleg](../observations/BEO-ALL/lastenheft-wortlaut-wartet-auf-change-request/evidence/slice-382.md); 1×). Kein
  Eintrag erreicht mit diesem Slice 3×.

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
