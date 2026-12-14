# Verifikations-Report: slice-441 — 2026-12-14

**Art:** Verifikation nach Modul 11 — Konformität gegen DoD (§2), Plan (§1 bis §3, §6),
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 1 und Nr. 5,
[ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
[ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0109](../plan/adr/0109-umzugsbilanz-als-gate.md) und die Hard Rules (`AGENTS.md` §3.7, §3.8). Gefragt ist „Bauen
wir es richtig?“, nicht „das Richtige?“ (Validator) und nicht der Diff-Review (Reviewer, Report
`2026-12-14-slice-441-review.md`). Es folgt keine weitere Nachschau; Spitzfindigkeiten sind INFO und blockieren nicht.

**Gegenstand:** slice-441, Zweig `slice-441`, Kopf `ac1a96389`; `main` steht auf `485ee278b` und liegt im Zweig
(`96f72d3ce`). Anspruchs-Commit `c8b9b363e`. Die Nacharbeit zum Review liegt in `34bbab72c` (KDoc, Stempel) und
`ac1a96389` (Plan §3).

**Rolle:** Verifier, frischer Kontext. **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-14

**Eingang:** Plan, Review, Diff, `spec/specification.md` (Stellen selbst geöffnet). Die Läufe unten habe ich selbst
gefahren, unter `systemd-run --scope` mit `MemoryMax` und `timeout`; vor jedem Lauf `free -g` (10 bis 11 GB frei) und
`pgrep -ax make` (ein bis zwei fremde `make gates` anderer Slices, kein weiteres schweres `make` von mir parallel).
Kein `make gates`, kein E2E-Target, kein Docker-Lauf, kein Push.

**Zur Beschreibung des Auftrags.** Der Slice ist kein Nachtag von Fällen ohne Kennung: Alle 98 Fälle trugen schon am
Start ein `@spec` (Plan §3 Messung). Die Zahlen 1+1+12+0+19 des Auftrags sind `@spec`-Zeilen minus Fälle je Datei
(32−31, 4−3, 45−33, 7−7, 43−24), also Mehrfach-Tags. Der Slice stellt die Ränder dieser Tags und drei Rümpfe auf die
Festlegung.

> **Zitier-Form.** Dieser Report friert ein. Kennung statt Adresse, `make <target>` statt Link auf die Sensor-Datei.

---

## Läufe

| Lauf | Ergebnis |
|---|---|
| `git diff --stat c8b9b363e..HEAD -- ':!docs' ':!stempel'` und gegen `main` | gleich: 5 Testdateien (`JavaCallersTest.java`, vier Keycloak-Dateien), 94 Zeilen hinzu, 39 weg; kein `src/main`, nichts unter `tools/repo/solid/`, keine Spezifikation, kein Auslöser für E2E |
| Nur-Kommentare-Vergleich, vier Keycloak-Dateien, `main` gegen Kopf (geänderte Zeilen ohne `/**`, `*`, `*/`, `//` am Anfang) | 0 Zeilen; Gegenprobe: ein geändertes Literal liefert 2 Zeilen, eine geänderte KDoc-Zeile 0 |
| dasselbe für `JavaCallersTest.java` | genau die drei Rümpfe laut Plan: `keineOperationTraegtEineVoreinstellung` (Liste `PORTS` → `PORTS_MIT_VOREINSTELLUNGSSATZ`, Schleife), `keinPortTraegtMehrAlsElfOperationen` (`assertEquals(10, …)` → `assertFalse(… isEmpty())`), `tenantIdIsAClassWithValueEquality` (Hash-Vergleich entfällt; `Modifier.isFinal`, `assertThrows`, sieben `isValid`); dazu der Import `assertThrows`; sonst nur Kommentare |
| Fälle (`@Test` am Zeilenanfang) und `@spec` je Fall | 31 / 3 / 33 / 7 / 24 = 98 an `main` und Kopf gleich; jeder der 98 Fälle hat ein `@spec` im KDoc davor; `@spec`-Zeilen `c8b9b363e` → Kopf: 32→35, 4→4, 45→47, 7→7, 43→43; kein Fall entfernt, verschoben oder hinzugefügt |
| `bash tools/repo/spec-abdeckung.sh` (das Werkzeug allein, ohne `make test`; liest die Herkunft des letzten `make test`) | Exit 0, „1111 Faelle mit Kennung, 563 Festlegungen ohne Nachweis, 0 Befunde“; erzeugt die Matrix `docs/developer/spec-abdeckung.md` byte-gleich zur committeten (`git status` sauber); `faelle.tsv`: 1111 eindeutige Fälle, davon 31/3/33/7/24 in den fünf Dateien |
| `make stempel-check` | Exit 0, „Selbstprobe und Stempel gueltig“; 46 von 48 Einheiten übernommen, Stichprobe `test-open-iam-access-jdk21`, `test-open-iam-identity-types-jdk25`; kein Hinweis auf `integration-open-iam-connector-keycloak-jdk21` (der Review nannte ihn ungültig; `34bbab72c` schreibt ihn neu: Hash `5585b886…` → `e3bcf932…`, `PASS`) |
| `git diff --diff-filter=D c8b9b363e..HEAD -- stempel` | leer: kein Stempel gelöscht; 23 Stempel geändert (22 der Test-Einheiten und der Integrationsstempel) |
| `make solid-check` | Exit 0, 1 Befund, 0 FAIL (`SOLID-ZEIT-01` PASS einer bestehenden Ausnahme in `TenantModelPolicyTest`, nicht im Diff) |
| `make umzugsbilanz` | PASS; Basis `485ee278b`; Fälle der Basis 2309, des Arbeitsbaums 2309; bilanzpflichtig 0, Befunde 0, Hinweise 0 |
| `make spec-abdeckung-selbsttest` | Exit 0; PASS, 24 Beispiele, 47 Mutationen |
| `make docs-check-host` | Exit 0, 2556 Dateien, 0 Befunde (vor Anlage dieses Reports) |
| `git merge-tree --write-tree HEAD main` | Baum `9e839940…`, keine Konflikte |
| `git status` | sauber |
| `.harness/state/gates-passed.head` / `.diffsha` | Kopf-Datei `043e672a3` (nicht `ac1a96389`); `tools/harness/working-tree-hash.sh` liefert jetzt `7e0169a4…`, die Datei trägt `f337c3d1…`: der Nachweis gehört zu einem älteren Stand, siehe Closure-Punkt 1 |
| Mutationen, eigene Wegwerfkopie (`git worktree add --detach` auf `ac1a96389`, Gradle `:open-iam-api:test --tests '*JavaCallersTest'` mit den gepinnten JDKs unter `systemd-run` 8 GB, nur Hauptcode mutiert, Kopie danach entfernt) | siehe nächster Abschnitt |

---

## Mutationsproben (eigener Lauf)

| Mutation im Hauptcode | Fall | Farbe | Erwartung laut Plan §3 |
|---|---|---|---|
| keine (Grundlauf) | 31 Fälle | grün | grün |
| `TenantAdministrationPort.get(…, tenantId: String = "")` | `keineOperationTraegtEineVoreinstellung` | rot | rot |
| `TenantId` als `open class` | `tenantIdIsAClassWithValueEquality` | rot | rot |
| `PrincipalLinkPort.get(…, linkId: UUID? = null)` (Port ohne Satz zur Voreinstellung) und eine elfte Operation an `AccessRequestPort` | `keineOperationTraegtEineVoreinstellung`, `keinPortTraegtMehrAlsElfOperationen` | beide grün; allein `accessRequestPort` (Aufzeichnungsfall) rot | grün |
| zwölfte Operation an `AccessRequestPort` (zwei Operationen zu den zehn) | `keinPortTraegtMehrAlsElfOperationen` | rot (dazu `accessRequestPort`) | rot |

Die Farben stimmen mit der Mutationstabelle in §3 überein; die Rümpfe werden unter „Wert der Zahl oder Voreinstellung
geändert, der Wortlaut hält“ nicht rot und unter „Verletzung der Stelle“ rot (DoD Zeile 2).

---

## DoD je Punkt

| # | Punkt (Kurzform) | Stand | Beleg |
|---|---|---|---|
| 1 | Klasse gelesen: Zustandsraum und Satztabelle in §3 vor dem Eingriff | erfüllt | §3 trägt Zustandsraum (zwei Tabellen), Satztabelle (14 Zeilen mit Zelle, Fall, Probe oder Ausnahme mit Grund) und die Lesarten; die Sätze von `SPEC-301` Nr. 1 a), Nr. 8, `SPEC-314` Nr. 8, `SPEC-341` Nr. 10, `SPEC-181`, `SPEC-104`, `SPEC-300` Nr. 2 b) stehen darin; an der Spezifikation gegengelesen (unten) |
| 2 | Fälle und Tags umgestellt, `isValid("a b")` mit Tag, Hash-Vergleich gestellt, Stellennummern gelesen; Mutationsfarben | erfüllt | Tags und Rümpfe am Diff; `tenantIdIsAClassWithValueEquality` trägt `SPEC-301` Nr. 1 a) und prüft `isValid("a b")`; Hash-Vergleich ist durch Wertgleichheit ersetzt, kein Fall entfällt (Umzugsbilanz 0); Mutationsproben oben. Mangel nur an einer KDoc-Stelle (A-1) |
| 3 | Matrix: `make spec-abdeckung` Exit 0 ohne Befund; Matrix nach letztem Merge; `make umzugsbilanz` ohne Wegfall | erfüllt | das Werkzeug allein: Exit 0, 0 Befunde, Matrix byte-gleich; Matrix im Commit nach `96f72d3ce`; Umzugsbilanz PASS. Die drei Tag-Texte der Nacharbeit ändern nur Freitext, nicht die Kennung (Matrix unberührt) |
| 4 | `make gates` grün; Auslöser für E2E | **offen (Closure)** | Gate-Nachweis gehört zu `043e672a3` (Hash-Vergleich oben); `make test` für den Stand ist belegt durch die gültigen, von `34bbab72c` neu geschriebenen Stempel; vollständiger `make gates` auf dem Stand, der nach `main` geht, steht aus. Kein Auslöser nach `SPEC-542` Anm. 10 Nr. 7 im Diff: kein E2E-Lauf |
| 5 | Review durchgeführt, Report liegt vor | erfüllt | `docs/reviews/2026-12-14-slice-441-review.md` (F-1 bis F-7) |
| 6 | Doku-Update bei Änderung eines öffentlichen Vertrags | entfällt | nur Testquellen, Matrix, Stempel, Plan, Review |
| 7 | Closure-Notiz mit Steering-Loop-Lerneintrag | offen (Closure) | §7 „Offen bis zur Closure“ |
| 8 | Beobachtungs-Register fortgeschrieben | offen (Closure) | nichts unter `docs/plan/planning/observations/` im Diff |
| 9 | Jedes Risiko aus §6 trägt einen Ausgang | offen (Closure) | siehe Closure-Punkte |
| 10 | Drei Paarungen von der Wellen-Closure geprüft | offen (Wellen-Closure) | nicht Gegenstand dieses Laufs |

**DoD gegen „Ausdrücklich NICHT“ (§1) und Vorgänger-Grenzen:** Keine DoD-Zeile sagt zu, was §1 ausschließt: kein
`src/main`, keine Festlegung in der Spezifikation (`spec/` unberührt), keine Entscheidung über die Abweichungen (sie
bleiben als Nummern in slice-440 und als Lesart (1) offen), kein Werkzeugrand von `make spec-abdeckung` (slice-442),
keine neuen Fälle. slice-440 und slice-448 sind unverändert gegenüber `main`.

---

## Ausgang je Befund des Reviews

Gelesen am Diff `384e4a9f4..HEAD`, an §3 und an `spec/specification.md`, nicht aus dem Bericht des Implementers.

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 (MEDIUM) Klassen-KDoc `JavaCallersTest` nennt Voreinstellung an allen Ports | **behoben** | Klassen-KDoc: „Keine Operation der Ports trägt eine Voreinstellung, für die die Spezifikation es sagt (die Ports stehen am Fall; eine Voreinstellung an einem anderen Port oder Vertrag bleibt grün)“; Fall-KDoc nennt die vierzehn Ports mit Satz (Liste hat 14: 1 + 4 + 9) und die Lesart; „neunundzwanzig“, „fünfzehn“, „Typen der API“ kommen nicht mehr vor (`grep`: leer); die Kontrolle `PrincipalLinkPort.get` mit Voreinstellung bleibt grün (Probe oben) |
| F-2 (MEDIUM) Ist-Hinweise ohne Träger | **behoben**, ein Träger steht aus (Closure-Punkt 2, 3) | (a) `TGT-CT-12` zweiter Fall: §3 „Träger offen, Koordinator oder Architect, die Closure ordnet zu“; **in slice-440 steht nichts neu** (Datei gegen `main` unverändert, Nr. 1 bis 8 ohne diese Stelle), keine erfundene Nummer. (b) Lesart (1) steht als „Lesart ohne Votum des Architects“ mit Träger `slice-448`; die Träger-Tabelle (acht Zeilen) ist gegen die Texte gelesen: slice-440 Nr. 3 (Abbildung ohne Feld, `MAPPING_VIOLATION`), Nr. 4 (Realm `master`, `readState`), Nr. 5 (Schreibweise Rolle, Client, Gruppenpfad), Nr. 7 (`SourcePort`, `SPEC-441` Nr. 10 b)), Nr. 8 („Vertrag“ in `SPEC-104`) führen jeweils diese Abweichung; die übrigen Zeilen sagen „das Ist ist die Festlegung“ (Art der Ausnahme von `TenantId`, Zahl je Port) mit passendem Wortlaut. **`slice-448` existiert, seine Nummern 1 bis 8 führen die Stelle nicht** (persistence, archive); §3 sagt das ausdrücklich („die Closure ordnet sie dort zu“): offen, nicht Fehler |
| F-3 (LOW) Klassen-KDoc zu den Verträgen | **behoben** | „sie belegt dort den Parametertyp und `suspend`. Die Spezifikation sagt die Java-Nutzbarkeit den Ports zu (SPEC-104) und für einen Vertrag nur diese beiden Punkte“; stimmt mit dem Absatz „Java-Nutzbarkeit der Ports“ in `SPEC-104` (…„kein Typ in der Signatur eines Ports oder eines Vertrags“, „keine Operation ist `suspend`“) |
| F-4 (LOW) `keinPortTraegtMehrAlsElfOperationen` KDoc | **behoben** | „Der Fall verlangt nur, dass die Liste von `AccessRequestPort` nicht leer ist; für die übrigen Ports bleibt eine leere Liste grün“; deckt sich mit dem Rumpf (`assertFalse(… isEmpty())`) |
| F-5 (INFO) Integrationsstempel | **behoben** | `stempel/integration-open-iam-connector-keycloak-jdk21` im Commit `34bbab72c` neu (`PASS`); `make stempel-check` ohne Hinweis |
| F-6 (INFO) `SourcePort` | offen wie im Review (Architect, slice-440 Nr. 7) | `sourcePortBestehtAusDreiTeilenOhneEigeneOperation` unverändert; Hinweis auf `SPEC-366` Nr. 10 gehört in die Entscheidung |
| F-7 (INFO) Pfad-Fälle rot unter Schreibweise | offen wie im Review (slice-440 Nr. 5) | Freitexte der beiden Tags nennen „der Fall hält das Ist fest“ |

Die Klasse „Ist-Hinweis ohne Träger“ (Review: dritter Lauf) ist mit der Träger-Tabelle an allen acht KDoc-Stellen
abgedeckt, nicht nur an F-2; die Suche nach „nennt … nicht“, „nicht geprüft“, „legt … nicht fest“, „Lesart“ in den fünf
Dateien findet keine Aussage außerhalb der Tabelle.

---

## Stichprobe der Tags und Aussagen gegen die Spezifikation (selbst gelesen, zehn Stellen)

| Fall | Tag, Aussage | Gelesene Stelle | Urteil |
|---|---|---|---|
| fünf Vertragsfälle | `SPEC-104`: „kein Parametertyp des Vertrags ist eine JvmInline Value Class, keine Operation ist suspend“ | `SPEC-104` „Java-Nutzbarkeit der Ports“: „kein Typ in der Signatur eines Ports oder eines Vertrags … `@JvmInline` …, keine Operation ist `suspend`“ | trägt (der Tag nennt weniger als der Satz: nur den Parametertyp, den der Rumpf übersetzt) |
| `keinPortTraegtMehrAlsElfOperationen` | `SPEC-181` „höchstens elf Operationen je Interface“ | Tabelle der Konstanten: `MAX_FUNCTIONS_PER_INTERFACE` 11, „öffentliche Funktionen, die ein Interface selbst deklariert“ | trägt |
| `keineOperationTraegtEineVoreinstellung` | `SPEC-301` Nr. 8 | „Jede Operation nimmt den Sicherheitskontext als ersten Parameter, ohne Voreinstellung eines Parameters“ | trägt |
| dito | `SPEC-301` Nr. 3 c) „permitted von list ohne Voreinstellung“ | „`PermittedTenants = ALL \| ONLY(…)` aus `blf-api`, ohne Voreinstellung“ | trägt |
| dito | `SPEC-314` Nr. 8 „die neun Ports nach Nr. 1“ | „Jede Operation der Ports nach Nr. 1 … ohne Voreinstellung eines Parameters“ | trägt |
| dito | `SPEC-341` Nr. 10 „die vier Driving Ports“ | „Jede Operation der Driving Ports nimmt … ohne Voreinstellung eines Parameters“ | trägt; „Typen und Kennungen nach `SPEC-341` Nr. 10“ in `SPEC-349` Nr. 7 und `SPEC-366` Nr. 10 nennt den Satz nicht: Lesart (1) stimmt gegen den Wortlaut |
| `tenantIdIsAClassWithValueEquality` | `SPEC-300` Nr. 2 b) „finale Klasse mit Wertgleichheit, `null` aus Java ist ein Programmfehler“; `SPEC-301` Nr. 1 a) „1 bis 64 Zeichen `[A-Za-z0-9_-]`“ | beide Stellen im Wortlaut; Rumpf prüft `isFinal`, `assertThrows(RuntimeException)`, `isValid` an 0, 1, 64, 65, `Az09_-`, `a b`, `a.b` | trägt; die Art der Ausnahme nennt keine der Stellen (Tabelle: „das Ist ist die Festlegung“) |
| `KeycloakTargetKindsTest` Pfad-Fälle | `SPEC-452` Nr. 3, Nr. 2 e) | Nr. 3 „Je Ziel“ (Tabelle: `keycloak` … `GROUP` (Pfad)); Nr. 2 e) „Zuordnungen eines Subjekts sind die Vereinigung …“ nach den Vergleichsregeln | trägt |
| `KeycloakTargetOwnershipTest` „jede Anlage wählt ein anderes Kennzeichen“ | `SPEC-365` Nr. 3 c) | „Das … Feld `ownershipMarker` trägt einen Zufallswert (mindestens 128 Bit)“; KDoc nennt „notwendig, nicht hinreichend“, die 128 Bit prüft der Fall davor | trägt |
| `KeycloakTargetTest` „Realm master ist kein Ziel“ | `SPEC-220` Nr. 1 a); KDoc „`readState` … nennt sie nicht“ | Nr. 1 a): „Realm `master` (Vergleich ohne Groß-/Kleinschreibung) ist kein Ziel … `checkMapping` meldet … Verstoß, Vorlegen und Freigeben `CONNECTOR_CONFIGURATION_INVALID`, eine Verbindung entsteht nicht“; Nr. 9 c) nennt keine Reaktion von `readState`; `grep master` findet keine | trägt, die Aussage stimmt |

KDoc `KeycloakTargetVergleichTest` („Für Keycloak nennt `SPEC-220` sie beim Benutzernamen (Nr. 3), beim Realm `master`
(Nr. 1 a)) und bei der Standard-Rolle (Nr. 6 a))“) stimmt gegen Nr. 3 („Der Vergleich ignoriert die
Groß-/Kleinschreibung“), Nr. 1 a) und Nr. 6 a); `TGT-CT-12`: der Hauptcode des Connectors nennt `emailVerified` nicht
(`grep`: leer), die Festlegung nennt das freigeschaltete Feld im zweiten Fall. Kein hinzugefügter KDoc-Text nennt eine
Slice-, Befund-, Review-, ADR- oder Wellen-Kennung (`AGENTS.md` §3.7), kein Konjunktiv über eine verworfene Alternative.

---

## Befunde und Auflagen

| ID | Klasse | Befund | Stelle | Auflage |
|---|---|---|---|---|
| A-1 | Kommentar sagt etwas Unvollständiges (`AGENTS.md` §3.7) | Das KDoc von `tenantIdIsAClassWithValueEquality` trägt zwei Trümmerzeilen ohne Subjekt, wortgleich doppelt: „nennt dort keine Art, das Ist ist die Festlegung: eine Ausnahme genügt.“ Die Aussage aus der Träger-Tabelle („Art der Ausnahme von `TenantId`“) steht damit nicht als Satz im KDoc | `iam/ports/open-iam-api/src/test/java/io/github/pt9912/openiam/iam/api/JavaCallersTest.java` Zeilen 184 und 185 | Eine Zeile streichen, die andere zum Satz machen („Welche Ausnahme ein `null` auslöst, nennen `SPEC-300` und `SPEC-301` nicht; das Ist ist die Festlegung: eine Ausnahme genügt.“). Danach `make test` (Stempel von `open-iam-api` ändern sich) und Stempel committen |
| A-2 | Plan sagt etwas anderes als der Code | §3 „Lesarten und Grenzen“ (4): „Die fünf Rümpfe sind geändert“; die Aufzählung nennt drei, der Diff hat drei (Auftrag, Review und DoD sagen drei) | Plan, `docs/plan/planning/in-progress/slice-441-*.md` §3 (4) | „fünf“ durch „drei“ ersetzen |

Beide sind Ein-Zeilen-Änderungen an Text; kein Fall, kein Tag und kein Rumpf ändert sich, eine weitere Nachschau ist
nicht nötig. A-1 ändert eine Testquelle und zieht deshalb den Lauf von `make test` und die Stempel nach (`AGENTS.md`
§3.8); die Closure fährt `make gates` ohnehin auf dem Stand, der nach `main` geht.

## Closure-Punkte (nur benannt)

1. **Gate-Nachweis:** `.harness/state/gates-passed.head` nennt `043e672a3`; der Hash des Arbeitsbaums stimmt nicht mit
   `gates-passed.diffsha` überein. Nach A-1 und A-2 `make gates` auf dem Stand, der nach `main` geht; der Nachweis
   gehört dann zum Kopf.
2. **`TGT-CT-12` zweiter Fall, Teil „Feld ungeschrieben“:** Träger offen (Koordinator oder Architect; die Roadmap-Zeile
   von `wave-006-adapter` trägt den Fall 2 nicht). Die Closure vergibt eine Nummer oder
   schließt mit Begründung; slice-441
   erfindet keine.
3. **Lesart (1), `SPEC-349` Nr. 7 und `SPEC-366` Nr. 10, und `SourcePort`:** Frage an den Architect, ob der Verweis
   „Typen und Kennungen nach `SPEC-341` Nr. 10“ den Satz zur Voreinstellung einschließt. Träger `slice-448`, dessen
   Nummern 1 bis 8 die Stelle nicht führen; die Closure nimmt sie dort als eigene Nummer auf. `SourcePort` und
   `SPEC-441` Nr. 10 b): slice-440 Nr. 7 (Hinweis auf `SPEC-366` Nr. 10 gehört in die Entscheidung).
4. **Abweichungen in slice-440:** Nr. 3 (Abbildung ohne Feld, `MAPPING_VIOLATION`), Nr. 4 (Realm `master`,
   `readState`), Nr. 5 (Schreibweise Rolle, Client, Gruppenpfad), Nr. 7 (`SourcePort`), Nr. 8 („Vertrag“ in
   `SPEC-104`); hängt die Entscheidung zu Nr. 8 anders aus, ändert sie die Tags der fünf Vertragsfälle.
5. Closure-Notiz mit Lerneintrag (Klasse „Ist-Hinweis ohne Träger“, dritter Lauf: vollständige Abdeckung durch die
   Träger-Tabelle belegt), Beobachtungs-Register, Risiken aus §6.

## Verdikt

**erfüllt mit Auflagen.** Die DoD ist am Code erfüllt: Tags und Rümpfe stehen auf der Festlegung, die Mutationsproben
färben die Fälle wie §3 sagt (selbst gefahren), die Matrix ist reproduzierbar, die Stempel sind gültig, Umzugsbilanz,
`make solid-check`, Selbsttest und Doku-Gate sind grün, der Diff liegt in fünf Testdateien ohne Fall hinzu oder weg,
und alle sieben Befunde des Reviews sind geschlossen oder haben den benannten offenen Ausgang. Zwei Auflagen vor der
Closure: **A-1** (`JavaCallersTest.java` Zeilen 184 und 185) und **A-2** (Plan §3 (4), „fünf“ → „drei“). Die offenen
Punkte der Closure stehen oben; keiner ist ein Fehler dieses Slice.
