# Slice slice-396: Gradle-Daemon je Klon in den Gates

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-012-teststufen](../wave-012-teststufen.md).

**Bezug:** die zweite ADR zum Gradle-Daemon, die die erste ablöst, im Folgenden „Daemon-ADR“ (beide `Deprecated`;
Kennungen und Links in §Geschichte) ·
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md) (Nr. 4 a), Nr. 6, Nr. 8).

**Berührte Spec-Stellen:** keine auf `main`. Geplant waren `SPEC-513` (Anm. 6) und eine neue Kennung in §7 der
Spezifikation; ihre Schärfung liegt allein auf dem Zweig `slice-396`.

**Verantwortlich:** Claude (Zweig `slice-396`; Abschluss auf Zweig `slice-396-abschluss`).

**Autor:** Claude (Architect). **Datum:** 2026-12-11.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Die Gradle-Aufrufe von `make gates` laufen nach der
Daemon-ADR auf einem Daemon je Klon, der am Ende von
`make gates` endet; eine Prüfung meldet einen fremden und einen überlebenden Daemon.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Kein Configuration Cache — Daemon-ADR, Alternative D,
  erst nach ihrem Trigger.
- Kein Daemon für Durchstiche, `fetch`, `checksums`, `schema`, `messung`, `audit-chain-verify` —
  Daemon-ADR Nr. 1.
- Keine Zusammenlegung von Gates in einen Gradle-Aufruf —
  Daemon-ADR, Alternative C.
- Keine Änderung an Eingängen, Hash-Funktion oder Stichprobe der Stempel —
  [ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md); gelesen, nicht geändert.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

- [ ] `gradle.sh` nach der Daemon-ADR Nr. 1 bis 5
      (Kennung des Klons, `in-process`, feste Umgebung für jeden Aufruf mit Daemon, Leerlaufzeit zwei Minuten),
      gezieltes Beenden als letzter Schritt vor dem Gate-Nachweis; die Bedingungen Nr. 6 a) bis c) sind in §7 je mit
      Beleg genannt; Spec-Stellen aus `Schärft:` nachgezogen.
- [ ] Fitness Function nach der Daemon-ADR
      (Prüfung in den Settings, `make gradle-daemon-check` in `make gates`) mit Mutationsprobe in einem eigenen
      Arbeitsbaum des committeten Stands (`AGENTS.md` §6): Beenden ausgelassen → Exit 1; Daemon mit anderer Kennung →
      Exit 2; Kotlin-Strategie `daemon` → Exit 1. Zwei Klone laufen zugleich `make gates`; danach lebt kein Daemon,
      und keiner nutzte den des anderen.
- [ ] Messbar schneller: `make gates` mit `time` vorher (`main` vor dem Slice) und nachher, je auf einem Stand ohne
      Codeänderung und auf einem mit geänderter Testquelle eines Moduls; gleicher Rechner, gleiche Last, je zwei Läufe;
      §7 nennt die Dauern. Nachher ist in beiden Fällen kürzer; spart der Stand ohne Codeänderung weniger als ein
      Viertel, greift der erste Trigger der Daemon-ADR.
- [x] `make gates` grün.
- [x] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [x] Doku-Update bei Änderung eines öffentlichen Vertrags (`harness/README.md` §Sensors, Sensor-Beschreibung).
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
| `tools/repo/gradle.sh` | update | Daemon-ADR Nr. 1 bis 5: `test` und `solid` mit `--daemon`, Kennung, Leerlaufzeit, `env -i` und Meldung der Settings |
| `settings.gradle.kts`, `tools/repo/architecture-settings.gradle.kts`, `tools/repo/solid/pruefer/settings.gradle.kts` | update | Prüfung der Kennung; die Sollform von `settings.gradle.kts` zieht mit, `make architecture-check` vergleicht exakt |
| `tools/repo/gradle-daemon.sh` | neu | Beenden und Prüfen nach Nr. 5 |
| `repo.mk` | update | `make gradle-daemon-check` als letztes Gate vor dem Gate-Nachweis |
| `tools/repo/solid-fixtures.sh` | update | Der Fall über der Argumentgrenze fährt eine eigene Wurzel und damit einen eigenen Daemon; das Skript beendet ihn nach der Daemon-ADR Nr. 7 |
| `spec/specification.md` | update | `SPEC-513` Anm. 6 Satz 5, neue `SPEC-543` mit Anm. 11 |
| `harness/README.md` §Sensors, `harness/sensors/gradle-daemon-check.md`, `docs/developer/bauen-und-testen.md` | update, neu | neues Gate; der Satz über den Daemon in der Entwicklerdoku | <!-- d-check:ignore (Pfad allein auf dem Zweig slice-396, nicht übernommen) -->
| `stempel/` | update | Der Rahmen ändert sich, jede Test-Einheit fährt einmal |
| `harness/sensors/solid-check.md` | — | fällt heraus: der Vertrag des Gates ändert sich nicht, die Zeile in `harness/README.md` nennt die Bindung |

Tabelle, Verfeinerung und Proben beschreiben den Stand des Zweigs `slice-396`; keine dieser Änderungen liegt auf
`main`, und das Target `gradle-daemon-check` gibt es allein dort (§7).

Gelesen wurden `tools/repo/stempel.sh` (Rahmen, Eingänge der Fixture-Sätze), `tools/repo/solid-check.sh`,
`build-logic/` und `tools/repo/solid/pruefer/` (Zustand zwischen Builds).

**Messung.** `make gates` als Ganzes unter `systemd-run --user --scope -p MemoryMax=12G`, mit fester
`STICHPROBE=test-open-iam-access-types-jdk21,fixtures-coverage-check`, damit die Stichprobe vorher und nachher dieselbe
ist. „Ohne Codeänderung“: der committete Stand; „mit geänderter Testquelle“: je Lauf eine andere Kommentarzeile am Ende
von `SecurityTest.kt` in `blf-security`, danach Testquelle und `stempel/` zurück. Je Fall ein Lauf zum Anwärmen, dann
zwei gemessene. Vor jedem Lauf wartet die Messung, bis kein anderes `make gates`, kein Durchstich und kein Gradle-Client
läuft.

**Belege der Bedingungen Nr. 6.** a) Nach einem Lauf von `make test` lebt neben dem Daemon kein Test-Worker
(`Gradle Test Executor`); b) `tools/repo/gradle.sh` ist Rahmen jeder Test-Einheit und Eingang von
`fixtures-solid-check`, die einzigen Einheiten, deren Lauf den Daemon nutzt; c) `build-logic/` und der Prüfer führen
kein `object`, keinen Begleiter, kein nicht finales statisches Feld und keinen Build-Service.

**Mutationsproben** in einem Wegwerf-Arbeitsbaum des committeten Stands: Beenden im Rezept ausgelassen → Exit 1;
Kennung in `gradle.sh` auf einen anderen Pfad → Exit 2; Strategie `daemon` mit geänderter Kotlin-Quelle → Exit 1.
Zwei Wegwerf-Arbeitsbäume fahren zugleich `make gates`; danach lebt kein Daemon, und jeder Daemon trug die Kennung
seines Baums.

Die Messung „vorher“ lief vor dem ersten Code auf dem Stand des Slice-Starts (`main` c8f4158e0).

**Verfeinerung im Lauf (2026-12-12).** Die Kennung ist das Argument nach
Daemon-ADR Nr. 2; `gradle.sh` übergibt es mit den Werten von
`org.gradle.jvmargs` (`DAEMON_JVMARGS`, Kopplung im Kopf) über `-Dorg.gradle.jvmargs`, für Wurzel und Prüfer dieselben,
und legt `build/gradle-daemon/` an. Die Settings vergleichen `openiam.klon` und das Argument mit dem physischen Pfad
ihrer Wurzel. `OPENIAM_KLON=<Wurzel>` in der festen Umgebung macht Worker und einen Kotlin-Daemon für die Prüfung
sichtbar. `make gradle-daemon-check` hängt mit einer Ordnungskante an jedem anderen Gate aus `GATE_CHECKS` (Block am
Ende von `repo.mk`). Das Beenden in `solid-fixtures.sh` liegt im `trap` und ändert den Exit nicht; damit ist
`tools/repo/gradle-daemon.sh` kein Eingang von `fixtures-solid-check`, und die Eingangslisten bleiben, wie §1 sagt.
Stufen nach [ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md): keine neuen Testfälle; die Proben sind
Mutationen in Wegwerf-Arbeitsbäumen.

**Messung nach dem Code (2026-12-12).** Vorher auf `e1e36e875` (gemergter `main` ohne Code des Slice,
Wegwerf-Arbeitsbaum), nachher auf `108c3439d`, je `make gates` ohne Codeänderung mit fester Stichprobe, Zeitstempel
je Ausgabezeile; Phase = Zeilen eines Gates, Dauer ab dem Ende der vorigen Phase, in Sekunden. Am Ende von vorher 1,
am Start und am Ende von vorher 2 und am Ende von nachher 2 lief ein `make gates` eines anderen Slices.

| Phase | vorher 1 | vorher 2 | nachher 1 | nachher 2 |
|---|---|---|---|---|
| Gradle-Build von `make test` | 19,2 | 16,5 | 18,7 | 19,6 |
| Stempel (Plan, Abschluss, Fixtures) | 19,4 | 19,8 | 21,0 | 20,6 |
| `solid-check` | 12,8 | 14,0 | 10,8 | 11,4 |
| `integration-probe` | 39,2 | 41,8 | 37,1 | 42,8 |
| `coverage-check` und `coverage-fixtures` | 7,0 | 6,9 | 5,7 | 5,7 |
| `gradle-daemon-check` | — | — | 0,6 | 0,6 |
| Gate-Nachweis | 7,3 | 7,3 | 7,2 | 7,2 |
| übrige | 13,6 | 13,0 | 12,2 | 12,0 |
| **gesamt** | **118,5** | **119,3** | **113,3** | **119,9** |

Der Daemon spart allein im zweiten Gradle-Aufruf (`solid-check`) rund 2–3 s; `make test` startet ihn kalt, weil
`make gradle-daemon-check` ihn am Ende jedes `make gates` beendet, und `solid-fixtures` läuft übernommen. Die
Gesamtzeit ändert sich innerhalb der Streuung von `integration-probe` (37–43 s, einzeln auf beiden Ständen 45–58 s)
nicht; der erste Trigger der Daemon-ADR greift. Die erste Fassung
von `make gradle-daemon-check` las `/proc` je Prozess und brauchte 3,7 s und 7,4 s; `108c3439d` liest mit einem `grep`.
Zwei Läufe nachher mit dieser ersten Fassung (`nachher-ohne-1t`, `nachher-ohne-2t`) brauchten 144,1 s und 140,1 s;
sie stehen nicht in der Tabelle und stützen den Befund ohne Gewinn.
Mit geänderter Testquelle liegen allein Läufe auf verschiedenen Ständen von `main` vor (vorher `c8f4158e0` 647 s und
646 s, nachher `d742bb521` 702 s und 706 s, der erste neben einem fremden `make gates`); ein Vergleich auf
`e1e36e875` steht aus.

**Halt vor dem Code (Gradle 9.9.3, 2026-12-11):** Ein `-D` in `org.gradle.jvmargs` steht nicht in der Kommandozeile des
Daemons, und Gradle nimmt einen Daemon mit anderem `-Dopeniam.klon` an: drei Aufrufe mit `/probe/a`, `/probe/a`,
`/probe/b` liefen auf einem Daemon. Die Trennung über `-D` hält so nicht. Ein Argument ohne `-D` trennt:
mit `-XX:ErrorFile=<Pfad>/hs_err_pid%p.log` liefen `/tmp/probe-a` zweimal auf einem und `/tmp/probe-b` auf einem
zweiten Daemon, beide mit dem Argument in der Kommandozeile. Der Träger der Kennung steht nun in
Daemon-ADR Nr. 2.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Start** (`next` → `in-progress`): Die Daemon-ADR ist `Accepted`
— erfüllt am 2026-12-12. Startet vor allen übrigen offenen Slices der Welle; kein anderer Slice ändert
zugleich `tools/repo/gradle.sh` oder `repo.mk`.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `open` (blockiert): Eine Bedingung aus
  Daemon-ADR Nr. 6 lässt sich nicht belegen (etwa Zustand in
  `build-logic/`); dann geht die Frage an den Architect.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die DoD ist erfüllt, `make gates` ist auf `main` grün, und die Closure-Notiz verankert Messung, Review und Verifikation.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Mehrere Daemons unter `make -j` erhöhen den Spitzenspeicher; §7 nennt ihn.
- Der Gewinn bleibt unter einem Viertel, weil die Konfiguration den Anlauf überwiegt.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md`
§Das Beobachtungs-Register · `grundlagen-traceability.md` §Herkunfts-Anker.

Die Closure-Notiz entsteht aus den Lauf-, Mess-, Review- und Verifikationsbelegen.

**Belege der Bedingungen Nr. 6 aus der Umsetzung** (Daemon-ADR):

- a) Nach jedem grünen `make gates` des Laufs meldete `make gradle-daemon-check` keinen Prozess mit
  `OPENIAM_KLON=<Wurzel>`; Test-Worker erben die Umgebung des Daemons, also lebte nach `make test` keiner.
- b) `tools/repo/gradle.sh` steht in der Eingangsliste des Rahmens (`RAHMEN` in `tools/repo/stempel.sh`) und von
  `fixtures-solid-check`; JVM-Argumente, Umgebung und Leerlaufzeit des Daemons stehen allein dort.
- c) `build-logic/` führt allein vorkompilierte Skript-Plugins und `Abdeckung.java`, der Prüfer allein
  `Suppression.java`: kein `object`, kein Begleiter, kein Build-Service; jedes statische Feld ist `final` und
  unveränderlich (`Pattern`, `Comparator`).

**Gegenstand:** entfallen: Die Messung zeigt keinen Gewinn, der erste Re-Evaluierungs-Trigger der Daemon-ADR ist
eingetreten, und der Mensch hat entschieden, den Code nicht nach `main` zu übernehmen. Der Zweig `slice-396` liegt
lokal; maßgeblicher Beleg ist die Messtabelle in §3 mit den Logs. Die offenen Kästchen der DoD sind auf `main` nicht
erfüllt.

- **Ergebnis:** kein Gewinn. `make gates` auf einem Stand ohne Codeänderung brauchte vorher 118,5 s und 119,3 s,
  nachher 113,3 s und 119,9 s (Tabelle in §3). Der Daemon spart allein im zweiten Gradle-Aufruf (`solid-check`)
  2–3 s; die Streuung von `integration-probe` (37–43 s) ist größer als der Gewinn. Gefordert war ein Viertel. Der
  Gradle-Anteil an `make gates` liegt bei rund 30 von 119 s (Build von `make test` und `solid-check`); auch die
  Alternative D (Configuration Cache) könnte nur aus diesem Anteil sparen und wird nicht weiterverfolgt.
- **Was hat funktioniert:** Der Halt vor dem Code: Die Probe mit drei Aufrufen zeigte, dass ein `-D` keine Daemons
  trennt, bevor Code darauf baute; die zweite Daemon-ADR ersetzte das Trennmittel der ersten. Auf dem Zweig war die
  Umsetzung korrekt: `make gates` grün, die Mutationsproben (Beenden ausgelassen, Kennung auf anderen Pfad, Strategie
  `daemon`) wurden rot.
- **Was ging anders als geplant:** Eine frühere Auswertung nannte „+40 s“ nach der Umsetzung und suchte die Ursache im
  Daemon. Das war ein Messfehler: Die Basis hatte noch kein `integration-probe`. Erst die Messung auf derselben Basis
  (`e1e36e875`, Code gleich `main` `b46a09612`) mit Zeitstempel je Ausgabezeile trennte die Phasen und zeigte, dass
  sich allein `solid-check` bewegt. Den größeren Gewinn an der Laufzeit der Gates brachte
  [slice-401](../in-progress/slice-401-steuerbare-uhr-im-testkit.md) mit der steuerbaren Uhr.
- **DoD:** Liefer-Punkt 1 und 2 sind auf dem Zweig erfüllt (`fea3c7c62`, `d742bb521`, `108c3439d`), nicht auf `main`;
  Liefer-Punkt 3 („messbar schneller“) ist nicht erfüllt (Messung in §3). Das Review des Abschlusses liegt vor:
  [Review](../../../reviews/2026-12-12-slice-396-review.md). Das Doku-Update entfällt, weil sich kein öffentlicher
  Vertrag auf `main` ändert; der ADR-Index führt beide Daemon-ADRs als `Deprecated`.
- **ADRs:** Beide Daemon-ADRs sind `Deprecated` mit Vermerk (§Geschichte). Die erste ging vollständig in der zweiten
  auf, kein Teil von ihr gilt unabhängig. `tools/repo/gradle.sh` ruft Gradle weiter mit `--no-daemon`. Spezifikation
  und Sicht sind unberührt. Die Verweise auf beide ADRs stehen in §Geschichte, weil das Doku-Gate eine Referenz auf
  eine ADR mit Status `Deprecated` im Körper eines Plans abweist.
- **Belege mit Commit:** Die Messung lief auf dem Zweig `slice-396`: vorher `e1e36e875`, nachher `108c3439d`; beide
  liegen nicht auf `main`. Der Zweig `slice-396` liegt lokal; maßgeblicher Beleg ist die Messtabelle in §3 mit den
  Logs. Der Abschluss ändert allein Dateien unter `docs/`; die Closure
  fährt deshalb keinen Durchstich.
- **Lauf des Abschlusses:** Auf `7d0aae010` nannte `make stempel-check`
  `integration-blf-persistence-postgresql-jdk21` mit ungültigem Stempel; `make integration-test` Exit 0 (5 Einheiten
  PASS). Nach dem Merge von `main` `383692591` in `cbbb7bf8b` (bei `stempel/` die Seite von `main`):
  `make docs-check-host` Exit 0, `make gates` Exit 0, `make stempel-check` nennt keine Einheit ohne gültigen Stempel,
  kein Stempel änderte sich. Danach ändern die Commits des Zweigs allein `docs/`.
- **Risiken aus §6:**
  - Mehrere Daemons unter `make -j` erhöhen den Spitzenspeicher: **entfallen** — auf `main` läuft kein Daemon.
  - Der Gewinn bleibt unter einem Viertel: **eingetreten** — 2–3 s im zweiten Gradle-Aufruf; die Messung trennt
    Anlauf und Konfiguration nicht, der erste Aufruf läuft kalt, weil jedes `make gates` den Daemon am Ende beendet.
- **Lerneintrag (geschärfte Regel):** Eine Messung braucht dieselbe Basis und Zeitstempel je Phase, bevor sie eine
  Ursache nennt. Ein Vergleich zweier Gesamtzeiten auf verschiedenen Ständen mischt jede Änderung zwischen ihnen in den
  Unterschied; erst die Phasen zeigen, wo die Zeit liegt.
- **Beobachtungs-Register:** neue Beobachtung `BEO-ALL/ursache-vor-gleicher-messbasis-genannt`
  ([Eintrag](../observations/BEO-ALL/ursache-vor-gleicher-messbasis-genannt/observation.md)) mit Evidenz `slice-396`.
  `BEO-ALL/messung-unter-fremdlast` (verkörpert) und `BEO-ALL/aussage-ueber-den-messumfang-hinaus` (verkörpert) passen
  nicht: Die Fremdlast stand im Protokoll, und die Aussage ging nicht über den Umfang, sondern über die Basis hinaus.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`, Kürzel `ALL`); der Slice berührt Skripte,
Build-Konvention und Dokumente dieser einen Sub-Area.

**Vorgelagert — offene Beobachtungen sichten:** Register am 2026-12-11 durchgegangen; kein Treffer zu Daemon oder
Laufzeit der Gates.

Alle berührten Sub-Areas GF.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-11 | Plan nach der ersten Daemon-ADR | [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) |
| 2026-12-12 | Plan auf die zweite Daemon-ADR umgestellt, sie löst die erste ab | [ADR-0105](../../adr/0105-trennung-der-gradle-daemons-je-klon.md) |
| 2026-12-12 | Beide Daemon-ADRs `Deprecated`; Abschluss ohne Code auf `main` | [ADR-0105](../../adr/0105-trennung-der-gradle-daemons-je-klon.md), [ADR-0104](../../adr/0104-ausfuehrung-von-gradle-in-den-gates.md) |
