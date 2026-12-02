# ADR-0074: Was `architecture-check` von a-check v0.25.0 übernimmt

**Status:** Proposed

**Datum:** 2026-12-02

**Autor:** Claude Code (Architect, w1)

**Supersedes:** [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), allein in den Stellen, die §Umfang der
Ablösung einzeln mit dem Ausgang „abgelöst“ oder „geschärft“ nennt: die Regelquellen für ausgeschriebene Namen der
JDK-Technik und für die Sperrliste der Typmodule (Nr. 3 c)), die geprüften Schlüssel der Ausnahmefreiheit (Nr. 3 f)),
Beispiel 17 und die Zahl der Beispiele (Nr. 4), die Form des Ausgangs für `THR-031` (Nr. 7), der erste
Re-Evaluierungs-Trigger und die Folgepflicht an a-check. Alles Übrige gilt unverändert.

**Bezug:**
[`LH-QA-04`](../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
[`LH-QA-15`](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene),
[`LH-QA-19`](../../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
[`LH-FA-20`](../../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md),
[ADR-0068](0068-rollen-der-schichten-und-regel-id-im-architecture-check.md),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md),
[ADR-0063](0063-gepinnte-werkzeuge-und-testumgebungen.md), [ADR-0021](0021-workflow-engine.md)

**Schärft:** [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check),
[`SPEC-080`](../../../spec/specification.md#spec-080--architektur-ausnahmevertrag),
[`SPEC-082`](../../../spec/specification.md#spec-082--negative-architecture-fixtures),
[`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis),
[`SPEC-253`](../../../spec/specification.md#spec-253--typdeklaration-und-registrierung),
[`SPEC-057`](../../../spec/specification.md#spec-057--security-testkatalog-und-erwartete-orakel),
[`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister),
[`ARC-035`](../../../spec/architecture.md#1-komponenten-übersicht)

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Bedrohung, Grenze, Ausgang.

---

## Kontext

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Accepted) macht a-check zum einzigen Prüfer von
`make architecture-check` und nennt in §Re-Evaluierungs-Trigger als ersten Punkt: a-check liefert eines der Issues #13,
#14, #15, #16, #17, #18, #19, #20 oder #23. a-check v0.25.0 liefert #14, #15, #16, #19 (Teil 1), #20, #21 und #23; der
Pin steht seit der Hebung auf diesem Release (`a-check.mk`). **Der Trigger ist eingetreten; diese ADR beantwortet ihn**
für jedes Issue einzeln (Nr. 1). Nicht geliefert sind #13, #17, #18, #22, #24 und #19 Teil 2.

Die Probe [`belege/0014/a-check-issues/probe-0.25/`](belege/0014/a-check-issues/probe-0.25/README.md) zeigt die Schalter
je Entwurf und am Baum dieses Repositories; die Probe [`belege/0074/`](belege/0074/README.md) ergänzt, was die
Entscheidung braucht und die erste nicht prüft (Beleg-Namen im Folgenden in Backticks). Gemessen:

- Die bestehende `.a-check.yml` läuft mit v0.25.0 unverändert (Exit 0, 0 Befunde). Mit der neuen Konfiguration nach
  Nr. 2 (`strings: ignore`, `qualified_names`, `allowed_imports`) läuft sie ebenso (`repo-neu`), und die neunzehn
  Beispiele ergeben genau einen geänderten Befund (Beispiel 17, Nr. 6).
- Laufzeit, warm: v0.24.0 0,79 s, v0.25.0 mit der bestehenden Konfiguration 0,83 s, mit allen Schaltern 1,19 s
  (`probe-0.25/repo/zeit.txt`); in `zeit.txt` dieser ADR liegen bestehende und neue Konfiguration gleichauf. Ein
  Zeitgewinn entsteht nicht: Die Entscheidung gründet auf Schärfe, nicht auf Zeit. Der Trigger der Dauer aus
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (3 s) gilt unverändert.
- `build_edges` beurteilt von 1522 Kanten zwischen Modulen, die die Allowlists unter `shapes` verbieten, 1175 (77 %);
  347 (23 %) liegen innerhalb einer Schicht oder über eine Schichtgrenze, die `edges` erlaubt. Der Pin des Plugins, der
  Alias des Versionskatalogs und die Sollform von `settings.gradle.kts` bleiben bei `shapes`. Ohne `modules:` bleiben
  30 Kanten unbeurteilt, weil `tools/repo/architecture/beispiele/baum/` drei Modulnamen wiederholt; mit `modules:` sind
  es drei Einträge. Auf den Beispielen meldet `build_edges` B11 und B12 zusätzlich (Doppelbefund), B14 allein die
  Allowlist.
- `cycles: fail` meldet auf dem Baum nichts, über die Beispiele aber zwei zusätzliche Zeilen (`zyklen-beispiele`): einen
  Kreis `driven -> driving -> driven` aus B08 und B09 und einen Kreis `iam-app -> iam-domain -> kern -> iam-app`, dessen
  Fundstelle eine echte Quelle (`IdentityLifecycleRecorder.kt`) ist, nicht ein Beispiel. Die Beispiele bilden die
  verbotenen Kanten, die sie belegen, und damit Zyklen.
- `strict: true` meldet auf dem Baum 72 `root-unmatched` (28 Wurzeln für Kotlin, 44 für Java ohne Datei), weil die
  Wurzeln vor dem ersten Quelltext eines Moduls eingetragen sind.
- `coverage: fail` ohne `build_edges` macht eine gescannte Quelldatei in keiner Schicht zum Befund
  (`abdeckung-ohne-schicht`; ohne den Schalter ein Hinweis auf stderr und Exit 0, `ohne-schicht-ohne-schalter`) und
  ergibt auf dem Baum und den
  Beispielen keinen Befund. Ein Modul ohne Quelltext (die Typmodule, beide BOMs, elf von zwölf Connectoren) sieht es
  nicht; dafür braucht es `build_edges`.

Vorgaben des Operators wie in [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md): mit a-check auskommen, ein
Framework statt 80 % der Zeit mit Gates; ein Gate ausreichend statt perfekt. Das Lastenheft bleibt, wie es ist; die
Lesart nach [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 6 wird an einer Stelle strenger erfüllt
(Name ohne Import hinter einer erlaubten Kante, für Kotlin), nirgends weicher.

**Bedrohung.** [`SPEC-113`](../../../spec/specification.md#spec-113--stride-risikoregister) führt `THR-031` (Hoch): ein
Typmodul mit eingeschleuster Logik oder mit einer Abhängigkeit auf ein Adaptermodul. Die Grenze ist die Schicht
`iam-types` der Komponente `ARC-035` (`architecture-check`). Von der Sperrliste nach
[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 7 ist mit `allowed_imports` der Teil „Import“ wieder eine
geschlossene Liste; Nr. 7 dieser ADR gibt der Bedrohung ihren Ausgang erneut.

## Entscheidung

Wir wählen **die gezielte Übernahme der Schalter von v0.25.0, die Schärfe ohne neue Pflege bringen — `strings: ignore`,
`qualified_names` und `allowed_imports` —, und lassen `build_edges`, `coverage`, `cycles`, `strict` und `implements`
aus, mit Trigger je Schalter** (Option B). Grund ist die Vorgabe „Framework vor Gates“: Die drei Schalter ersetzen
Zeilen von `.a-check.yml` oder schließen akzeptierte Negative, ohne dass eine zweite Regelquelle, ein Hinweis auf
stderr als Zusatzpflicht oder ein Doppelbefund entsteht; die übrigen Schalter kosten Pflege oder Beispiele und
schließen kein Negativ, das heute trägt. Der Pin bleibt v0.25.0.

1. **Antwort auf den Trigger von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md), je Issue.** „Übernommen“
   heißt: Nr. 2; „nicht übernommen“: Nr. 3 mit Grund und Trigger; „offen“: Nr. 4.

   | Issue | Geliefert als | Ausgang | Grund |
   |---|---|---|---|
   | #14 (F7, Abdeckung als Befund) | `coverage: fail`, `strict: true` | nicht übernommen | Nr. 3 b) und e) |
   | #15 (F5, Kanten aus Build-Dateien) | `build_edges` | nicht übernommen | Nr. 3 a) |
   | #16 (F9, Liste je Schicht) | `allowed_imports`, `forbidden_constructs` je Schicht | übernommen, `allowed_imports` | Nr. 2 c); `forbidden_constructs` für die Pakete verworfen (Alternativen) |
   | #19 Teil 1 (F10, „implementiert“) | `implements` | nicht übernommen | Nr. 3 f) |
   | #19 Teil 2 („ruft auf“, inferierte Typen) | nicht geliefert | offen | Nr. 4 |
   | #20 (F4, Name ohne Import) | `qualified_names: [kotlin]` | übernommen | Nr. 2 b) |
   | #21 (F6, Zyklen) | `cycles: fail` | nicht übernommen | Nr. 3 c) |
   | #23 (Zeichenkette in `constructs`) | `strings: ignore` | übernommen | Nr. 2 a) |
   | #13, #17, #18, #22, #24 | nicht geliefert | offen | Nr. 4 |

2. **Übernommen.** `.a-check.yml` bekommt:
   - a) **`strings: ignore`** an jedem Eintrag unter `constructs` (nach Nr. 2 b) fünf: Port-Namen, Paket der zweiten
     Rolle, Import in ein Paket der zweiten Rolle, die beiden Sperrlisten der Typmodule). Der Fehlbefund in
     Zeichenketten ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen, „Heuristik von
     `constructs`“) entfällt für Kotlin (`zeichenkette-neu`). **Akzeptierte Grenze:** Ein Name, den Code nur als
     Zeichenkette nutzt (`Class.forName("java.sql.Driver")`), fällt für diese Muster heraus; in einem Typmodul trifft
     `Class.forName` selbst weiter die Sperrliste, im Kern und in den Fachmodulen ist der Name in der Zeichenkette
     ungesehen. Warum tragbar: Ein Treiber, der per Name geladen wird, kommt über eine Laufzeit-Abhängigkeit, die die
     Allowlist der Build-Datei kennt; der Name in der Zeichenkette ist kein Import und keine Kante. In Java-Dateien
     wirkt der Schalter nicht (der Treffer bleibt ein Befund, mit Hinweis); gescannt wird heute keine (`tools/**` ist
     ausgenommen).
   - b) **`qualified_names: [kotlin]`** zusammen mit `tech`. Ein ausgeschriebener Name ohne `import` ist eine Kante wie
     ein Import, wenn er mit dem `package_base` beginnt oder ein Muster von `tech` trifft. Die vier Einträge unter
     `constructs` für ausgeschriebene Namen der JDK-Technik (`java.sql`, `javax.sql`, `javax.naming`, `com.sun.jndi`)
     entfallen: `tech` führt dieselben Muster mit denselben Adaptern als Zone. Das schließt zwei akzeptierte Negative
     von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen für Kotlin: einen Namen ohne Import
     zu einem Modul hinter einer erlaubten, aber rollenwidrigen Kante (sofern er mit dem `package_base` beginnt) und
     einen ausgeschriebenen Namen jeder anderen Technik aus `tech`. **Bleibt offen:** ein über Zeilen umbrochener Name
     (a-check nennt ihn in einem Hinweis, der den Exit nicht ändert), ein Name ohne `package_base` und ohne
     `tech`-Muster (`java.util.concurrent.Executor`, `typmodul-neu`, `Fqn.kt`) und die Namen aus `java.lang`.
   - c) **`allowed_imports`** an der Schicht `iam-types` der Typmodule. Jeder Import einer Datei der Schicht auf ein
     fremdes Ziel, den kein Eintrag trifft, ist `import-unlisted`; die Sperrliste für Importe ist damit eine
     **geschlossene Liste**. Erlaubt sind genau, was
     [`SPEC-076`](../../../spec/specification.md#spec-076--modulgraph--und-dependency-inversion-check) d) für ein
     Typmodul zulässt:
     - Annotationen in `blf-api`: ein Import in die Schicht `kern-port` regelt `edges` (die Kante `iam-types` zu
       `kern-port`), nicht die Liste;
     - die JDK-Datentypen nach
       [`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung), je Typ ein genauer Eintrag
       (`java.math.BigDecimal`, `java.time.LocalDate`, `java.time.Instant`, `java.util.UUID`) — **kein Paketpräfix**:
       `java.util.` ließe `java.util.concurrent` zu;
     - die Kotlin-Standardbibliothek, soweit ein Typmodul einen Import braucht; ein Eintrag lässt nie `kotlin.io`,
       `kotlin.reflect`, `kotlin.concurrent` oder ein Präfix zu, das sie enthält (`kotlin.` allein ist zu weit). Die
       meisten Typen der Standardbibliothek sind ohne Import sichtbar (`kotlin.*`, `kotlin.collections.*`,
       `kotlin.jvm.*`).

     Ein Eintrag außerhalb dieser Menge ist eine Änderung der Regel nach SPEC-076 d) und braucht deren Änderung, keine
     Ausnahme: Er nimmt keine einzelne Datei aus einer Regel, er ändert, was ein Typmodul darf. **Bleibt als Sperrliste
     in `constructs`** (Zone wie bisher, weil `forbidden_constructs` kein `strings: ignore` und keine Wortgrenzen
     kennt, Alternativen): die Pakete der Sperrliste für ausgeschriebene Namen ohne Import (`java.io`, `java.nio`,
     `java.net`, `java.lang.reflect`, `java.lang.invoke`, `kotlin.reflect.full`, `jdk`, `sun`, `com.sun`) und die Namen
     aus `java.lang`, die ohne Import Wirkung haben (`Thread`, `Runtime`, `ProcessBuilder`, `System`, `ClassLoader`,
     `Class.forName`). Ein Import auf der Sperrliste ist nun zwei Befunde in einer Zeile (`import-unlisted` und
     `construct-leak`, `typmodul-neu`, `Gesperrt.kt`); das ist Rauschen, kein Fehler.
3. **Nicht übernommen.** `.a-check.yml` bleibt in diesen Punkten, wie sie ist.
   - a) **`build_edges`.** `shapes` bleibt die einzige Quelle für Build-Dateien: Es hält die Matrix je Modul, die feiner
     ist als jede Schicht (347 der 1522 verbotenen Paare), den Pin des Plugins, den Alias des Versionskatalogs und, mit
     `mode: exact`, die Sollform von `settings.gradle.kts`, die `build_edges` nicht liest. Wer ein Modul oder eine Kante
     hinzufügt, ändert allein die Allowlist unter `shapes` und die Sollform; die 30 unbeurteilten Kanten ohne
     `modules:`-Einträge zeigen, dass `build_edges` die Allowlisten nicht überflüssig macht, sondern eine zweite
     Pflegestelle mit eigenen Einträgen (`modules:`, Schicht für die BOMs, Wurzel unter `composition_root`) und
     Doppelbefunden (B11, B12) danebenstellt. Gewinn wäre die Kante samt Zeile statt des Blocks im Befund und die
     Abdeckung nach Nr. 3 b); der Befund nennt heute Datei, Zeile und Block, und das Lastenheft verlangt nicht mehr.
     **Trigger:** ein Fall, in dem die Allowlist einer
     Build-Datei eine erlaubte Kante nicht ausdrücken kann, die `edges` ausdrückt; oder a-check beurteilt Kanten
     innerhalb einer Schicht (Release-Notes beim Wechsel des Pins).
   - b) **`coverage: fail`.** Ein Modul mit Quelltext, das `.a-check.yml` keiner Schicht zuordnet, wäre damit ein Befund
     statt eines Hinweises; ein Modul ohne Quelltext sieht der Schalter nur mit `build_edges`. Der Teil, der allein
     trägt, bleibt ein akzeptiertes Negativ von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)
     (§Konsequenzen, Prüfaufbau): Ein neues Modul ändert vier Stellen in einem Diff (Sensor-Beschreibung), und der
     Hinweis steht in `a-check.err`. **Trigger:** ein Modul mit Quelltext, das ohne Schicht durch das Review ging (ein
     Fall); dann ist der Schalter eine Zeile und trägt auf dem Baum (`abdeckung-repo`).
   - c) **`cycles: fail`.** Die Beispiele bilden selbst Zyklen (zwei zusätzliche Zeilen, eine mit einer echten Quelle
     als Fundstelle, die a-check wählt); sie in `erwartet.txt` festzuhalten, wäre fragil, ein zweiter Lauf mit eigenem
     Baum widerspräche [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4. `ARCH-NEG-02` belegt Beispiel
     11 an der Allowlist; Zyklen innerhalb einer Schicht beurteilt der Schalter nicht. **Trigger:** ein Review findet
     einen Zyklus zwischen Schichten über erlaubte Kanten, den kein Gate gemeldet hat (ein Fall).
   - d) **`strict: true`** bei `resolution.*.roots`. Heute nicht tragbar: 72 `root-unmatched`, weil die Wurzeln vor dem
     ersten Quelltext eingetragen sind (Kopplung in `.a-check.yml`). **Trigger:** eine Probe mit `strict: true` meldet
     auf dem Baum keinen `root-unmatched` (Messgröße: ein Lauf).
   - e) **`implements`** (`HEX-05` „implementiert“,
     [`SPEC-279`](../../../spec/specification.md#spec-279--hexagonale-struktur-und-nachweis) Nr. 5). Eine Regel ohne
     Fall im Bestand: Sie entsteht nach
     [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 mit ihrem Beispiel in dem Slice,
     der sie baut; die zweiten Rollen (zehn Pakete `adapter.driving` in Kern und Anwendungsschicht) sind nicht
     geprobt. **Trigger:** eine Klasse außerhalb des Hexagons implementiert eine
     Schnittstelle der Anwendungsschicht oder des Kerns, ohne dass das Review sie fand (ein Fall).
   - f) **`ignore_configurations` und `acknowledge`** sind Schlüssel, die eine Konfiguration oder einen Hinweis aus der
     Prüfung nehmen. Sie gehören zu keinem übernommenen Schalter; sie sind eine Ausnahme im Sinn von
     [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) und der Aufruf weist sie ab (Nr. 5).
4. **Weiter offen, weil nicht geliefert, und nicht gebraucht.** #13 (Ausnahmen), #17 (JSON/JUnit), #18 (Regel-ID je
   Kante), #22 (Treffer im `construct-leak`) und #24 (`**` in der Mitte eines Schicht-Globs) sind mit v0.25.0 nicht
   geliefert; `architecture-check` braucht sie nicht, das Lastenheft verlangt sie nicht
   ([ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) und §Konsequenzen). **Keine Ausnahme** bleibt:
   [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) gilt unverändert. #19 Teil 2 („ruft auf“,
   inferierte Typen) bleibt beim Review. Der Trigger ist je Issue die Lieferung (Release-Notes beim Wechsel des Pins).
5. **Keine Ausnahme: der Aufruf prüft vier Schlüssel.** Das Aufrufskript von `architecture-check` weist wie `allow` auf
   oberster Ebene und `markers.ignore_symbols` auch `ignore_configurations` und `acknowledge` ab (Exit 2 vor dem Start
   von a-check, jede Quotung), und die Schlüsselprobe im Lauf der Beispiele deckt sie mit je einer Schreibweise ab.
   Das ist [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 3 f) mit zwei Schlüsseln mehr, keine
   Lockerung.
6. **Beispiele.** Ein Lauf, [ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 1 als Regel:
   - **17** (ausgeschriebener `java.sql.Connection` ohne Import im Kern): Der Befund an `B17JdbcOhneImport.kt:3` ist
     nicht mehr `construct-leak`, sondern `app-impurity` (`beispiele-neu`); dieselbe Zeile, `erwartet.txt` ändert sich
     in dieser einen Zeile.
   - **18** (je Typmodul ein ausgeschriebener Name): unverändert, `construct-leak` in drei Dateien.
   - **20** (neu): ein Typmodul importiert einen JDK-Typ außerhalb der geschlossenen Liste, der nicht auf der Sperrliste
     steht (`java.util.concurrent.atomic.AtomicLong`); der Befund ist allein `import-unlisted` (`typmodul-neu`,
     `Unlisted.kt`). Es belegt die Zeile `allowed_imports`: Beispiel 18 trifft Namen ohne Import, nicht sie. Nach dem
     Wortlaut von ADR-0073 Nr. 1 wäre es nicht verlangt (`ARCH-NEG-12` hat Beispiel 18); diese ADR trägt es, weil ohne
     es kein Lauf hält, dass die Liste anschlägt. Die Zahl der Beispiele folgt ADR-0073 Nr. 2; solange diese ADR nicht
     angenommen ist, löst diese ADR „neunzehn“ in [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) Nr. 4
     durch „zwanzig“ ab.
   - `strings: ignore` und `qualified_names` bekommen kein eigenes Beispiel: `qualified_names` trägt Beispiel 17,
     `strings: ignore` nimmt eine Form aus und ist durch ein negatives Beispiel nicht zu belegen; die Probe
     `zeichenkette-neu` ist sein Beleg.
7. **Ausgang für `THR-031`: gemindert mit Grenze**
   ([`SPEC-039`](../../../spec/specification.md#spec-039--threat-record)), die Form ändert sich, `residualRisk` nicht.
   Die Abhängigkeit auf ein Adaptermodul bleibt voll geprüft (Allowlist der Build-Datei, Kanten der Schicht). Der
   Teil „Zugriff auf Datei, Netz, Datenbank, Reflection“ ist für **Importe** eine
   geschlossene Liste (Nr. 2 c)), für **ausgeschriebene Namen** weiter die Sperrliste, jetzt mit `qualified_names` über
   `tech` für die Technik und `strings: ignore` gegen Fehlbefunde. Es bleiben unentdeckt: ein ausgeschriebener Name
   eines JDK-Typs, den weder die Sperrliste noch `tech` nennt, ein Name aus `java.lang` außer den gesperrten, ein
   gesperrter Name als bloßer Typ ohne Aufruf, ein umbrochener Name, ein inferierter Typ, ein Name nur in einer
   Zeichenkette und Logik im Typmodul. Letztere bleibt ein Test
   ([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3 a)). Nach bestandenem `SEC-26`
   setzt der Security Owner `residualRisk` nach SPEC-039 fest; die Annahme dieser ADR ist keine Risikoakzeptanz.
   Warum die Grenze tragbar ist, steht wie in
   [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) §Konsequenzen: Ein Typmodul ist eine Datenklasse, eine
   Änderung daran im Diff klein und sichtbar, die Kanten sind voll geprüft, und der Import — die Form, die ein Agent
   natürlich schreibt — ist geschlossen.
8. **`ProcessStepPort` ([ADR-0021](0021-workflow-engine.md)).** Der Trigger „a-check drückt das Importverbot für
   `ProcessStepPort` aus“ aus ADR-0021 §Re-Evaluierungs-Trigger ist mit v0.25.0 eingetreten: `forbidden_constructs` je
   Schicht trifft ein Driving-Adapter-Modul (`processstepport-forbidden`). Die Regel entsteht nicht mit dieser ADR,
   sondern mit dem Slice, der sie baut, **samt Beispiel** (ADR-0073 Nr. 1, `ARCH-NEG-20`); bis dahin trägt ADR-0021 die
   Hinnahme („Negativ, akzeptiert“), und das Review hält die Regel. Zwei Hinweise für den Slice: `forbidden_constructs`
   nimmt Dateien unter `composition_root` aus, und das Beispiel von `ARCH-NEG-20` ist der REST-Driving-Adapter einer
   Komposition; `constructs` mit Zone und `composition_root: forbid` trifft beide (`processstepport-constructs`).
   Ob ADR-0021 nachgezogen wird, steht in §Konsequenzen.

## Verglichene Alternativen

**Umfang der Übernahme.**

| Option | Pro | Contra |
|---|---|---|
| A — Nichts übernehmen, Pin bleibt, `.a-check.yml` unverändert | Kein Aufwand; die Konfiguration läuft unverändert | Der Trigger bliebe unbeantwortet; Fehlbefund in Zeichenketten, Name ohne Import hinter erlaubter Kante und Kotlin-Standardimporte außerhalb der Sperrliste blieben akzeptierte Negative, obwohl a-check sie heben kann |
| **B — Gezielt: `strings`, `qualified_names`, `allowed_imports` (gewählt)** | Drei Schalter, null Befunde auf dem Baum, drei Negative gehoben, vier Zeilen weniger in `constructs`; keine zweite Regelquelle | Ein Beispiel ändert seinen Befund, ein neues kommt dazu; zwei Schlüssel mehr in der Prüfung des Aufrufs; die Grenze der Zeichenkette |
| C — Alles einschalten (`build_edges`, `coverage`, `cycles`, `strict`, `implements` dazu) | Schärfste Prüfung; Kanten mit Zeile; Modul ohne Schicht ein Befund | Doppelbefunde, `modules:`-Einträge, Schichten für die BOMs; `cycles` und `strict` heute nicht tragbar; `implements` ohne Fall; Laufzeit 1,19 s statt 0,83 s |
| D — `build_edges` statt der Allowlisten | Eine Pflegestelle für Kanten, Befund je Kante | Ersetzt nur 77 % der verbotenen Paare; Plugin-Pin, Katalog-Alias und Sollform fehlen; B14 fällt heraus |

**Zeichenketten (Nr. 2 a)).**

| Option | Pro | Contra |
|---|---|---|
| A — Zeichenkette umschreiben, wenn ein Fehlbefund blockiert | Kein Schalter | Ein Fehlbefund blockiert ohne Ausnahmeweg, bis Code oder Regel ändern (Trigger von ADR-0069) |
| **B — `strings: ignore` an jedem Eintrag (gewählt)** | Der Fehlbefund entfällt für Kotlin; Vorlagen-Ausdrücke bleiben Code | Ein Name nur in einer Zeichenkette entgeht (`Class.forName("java.sql.Driver")`); in Java wirkt der Schalter nicht |
| C — Ausnahme: `exclude` oder Zone für die Datei | Löst den Einzelfall | Eine Ausnahme nach ADR-0069 Nr. 3 f) |

**Namen ohne Import (Nr. 2 b)).**

| Option | Pro | Contra |
|---|---|---|
| A — Die vier `constructs`-Einträge behalten, `qualified_names` nicht einschalten | Kein Wechsel; Beispiel 17 unverändert | Name hinter erlaubter Kante und jede andere Technik aus `tech` bleiben ohne Befund |
| **B — `qualified_names` mit `tech`, die vier Einträge entfallen (gewählt)** | Eine Quelle (`tech`) für Import und Name; schließt zwei Negative; Beispiel 17 trifft dieselbe Zeile | Der Befund heißt `app-impurity` statt `construct-leak`; Kotlin allein, Umbruch nur als Hinweis |
| C — `qualified_names` und die vier Einträge behalten | Beide Wege | Doppelbefund je Name (`construct-leak` und `app-impurity`), zwei Pflegestellen für dasselbe Muster |

**Typmodule (Nr. 2 c)).**

| Option | Pro | Contra |
|---|---|---|
| A — Sperrliste unverändert | Kein Wechsel | Ein JDK-Typ als Import außerhalb der Sperrliste und Kotlin-Standardimporte bleiben unentdeckt; Trigger #16 von ADR-0069 bliebe unbeantwortet |
| **B — `allowed_imports` für Importe, Sperrliste in `constructs` für Namen (gewählt)** | Der Import — die Form, die ein Agent schreibt — ist geschlossen und folgt `SPEC-076` d) wörtlich; Schichtbindung ohne Zone | Zwei Befunde für einen gesperrten Import; die Zone der Sperrliste bleibt ein Teilstring des Pfads |
| C — Die Pakete der Sperrliste als `forbidden_constructs` der Schicht statt als `constructs` | Keine Zone, die ein Pfad stillschalten kann; kein Nachzug je neuer Schicht | Teilstring ohne Wortgrenze, kein `strings: ignore`: ein Name in einer Zeichenkette ist im Typmodul wieder ein Befund (`typmodul-sperr`, `Zeichen.kt`), die Namen aus `java.lang` brauchen weiter `constructs` |
| D — Sperrliste streichen, `allowed_imports` allein | Eine Regel statt zwei | Ein ausgeschriebener Name ohne `tech`-Muster (`java.io.File`) und die Namen aus `java.lang` blieben unentdeckt (`typmodul-neu`, `Fqn.kt`) |

## Umfang der Ablösung

„Abgelöst“ heißt: die Stelle gilt nicht mehr, an ihre Stelle tritt die genannte Nummer dieser ADR. „Geschärft“: die
Stelle gilt mit dem Zusatz. „Beantwortet“: ein Trigger, der eingetreten ist. Alles, was nicht genannt ist, gilt
unverändert, darunter Nr. 1, 2, 3 a) bis b), d) und e), Nr. 5, die Option D, die Fitness Function der Allowlists und
der Sollform, die Re-Evaluierungs-Trigger der Dauer, der Ausnahme, der Einstufung von `THR-031` und der
Lastenheft-Lesart.

[ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) (Accepted):

| Stelle | Ausgang |
|---|---|
| Nr. 3 c), Punkt „je JDK-Paket, das `tech` führt (`java.sql`, …), ein Muster auf den ausgeschriebenen Namen“ | abgelöst durch Nr. 2 b): `qualified_names` über `tech`; der Befund heißt `app-impurity` |
| Nr. 3 c), Punkt „Sperrliste der Typmodule: Muster auf Pakete und Namen“ | geschärft durch Nr. 2 c): Importe über `allowed_imports`; die Muster für Pakete und Namen ohne Import bleiben, die Zone und der Nachzug je neuer Schicht auch |
| Nr. 3 f), „Die beiden Schlüssel `allow` … und `markers.ignore_symbols` prüft der Aufruf“ | abgelöst durch Nr. 5: vier Schlüssel; Bestimmung von „Ausnahme“ unverändert |
| Nr. 4, Beispiel 17 | geschärft durch Nr. 6: Befund `app-impurity` an derselben Zeile |
| Nr. 4, „Das sind neunzehn Beispiele“ und „Schlüsselprobe“ | abgelöst durch Nr. 6: Beispiel 20 kommt dazu (Zahl nach ADR-0073 Nr. 2, sonst „zwanzig“); die Schlüsselprobe deckt vier Schlüssel |
| Nr. 6, zweiter Punkt, „Nicht erfüllt für: … einen Namen ohne Import zu einem Modul hinter einer erlaubten, aber rollenwidrigen Kante“ | abgelöst für Kotlin durch Nr. 2 b), sofern der Name mit dem `package_base` beginnt oder `tech` ihn trifft; die übrigen Formen bleiben nicht erfüllt |
| Nr. 7, „von der geschlossenen Liste zulässiger Typen im Bytecode auf eine **Sperrliste im Quelltext**“ | abgelöst durch Nr. 7: für Importe geschlossen, für ausgeschriebene Namen Sperrliste; der Ausgang „gemindert mit Grenze“ bleibt |
| §Konsequenzen, „Negativ (Quelle Spezifikation): Kein Bytecode“, Trigger „a-check-Issue #20 (F4) oder #19 (F10)“ | beantwortet durch Nr. 1: #20 übernommen, #19 Teil 1 nicht übernommen (Nr. 3 e)); der Name hinter erlaubter Kante und Kotlin-Standardimporte sind für Kotlin gehoben (Nr. 2 b), c)) |
| §Konsequenzen, „Negativ (Quelle Spezifikation, Heuristik von `constructs`)“ | geschärft durch Nr. 2 a): Fehlbefund in Zeichenketten entfällt für Kotlin; der Trigger „Issue #23 oder #20“ ist beantwortet |
| §Konsequenzen, „Negativ (Sicherheit, `THR-031`, …)“, Trigger „Issue #16 (F9)“ | beantwortet durch Nr. 2 c) und 7; ein JDK-Typ außerhalb der Sperrliste ist als Import ein Befund |
| §Konsequenzen, „Negativ: Die Ausnahmefreiheit prüft der Aufruf nur an den Schlüsseln `allow` und `markers.ignore_symbols`“ | abgelöst durch Nr. 5 |
| §Konsequenzen, „Negativ (Quelle Spezifikation): Kein Prüfaufbau“ und die beiden Negative zu Plugin und Versionskatalog, Trigger „Issue #14 (F7)“ und „#15 (F5)“ | beantwortet durch Nr. 3 a) und b): Negativ akzeptiert, neuer Trigger dort |
| §Konsequenzen, Folgepflicht (Spezifikation): `SPEC-076` d), `SPEC-253` Nr. 1 a) und b), `SPEC-082`, `SPEC-057` `SEC-26` (a), `SPEC-113` `THR-031` Anm. 2, `SPEC-279` Nr. 3 und 4 | geschärft durch die Folgepflicht Spezifikation dieser ADR |
| §Konsequenzen, Folgepflicht (an a-check, Issues angelegt), nach Priorität | abgelöst durch Nr. 1 und 4: geliefert sind #14, #15, #16, #19 Teil 1, #20, #21, #23; offen #13, #17, #18, #22, #24, #19 Teil 2 |
| §Fitness Function, Zeile „Aufruf von a-check“ und Zeile „Negative Beispiele, ein Lauf“ | geschärft durch die Fitness Function dieser ADR (vier Schlüssel, Beispiel 20) |
| §Re-Evaluierungs-Trigger, erster Punkt (Issues #13 bis #20 und #23) | beantwortet und abgelöst durch Nr. 1; an seine Stelle treten die Trigger dieser ADR |

## Konsequenzen

- Positiv: Drei akzeptierte Negative von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) sind für Kotlin
  gehoben (Fehlbefund in Zeichenketten, Name hinter erlaubter Kante und andere Technik ohne Import, Import eines
  JDK-Typs oder Kotlin-Standardtyps außerhalb der Sperrliste in einem Typmodul); `.a-check.yml` hat vier
  `constructs`-Einträge weniger. Der Pin bleibt, die Zeit auch.
- Negativ, akzeptiert (Zeichenkette, Nr. 2 a)): Ein Name nur in einer Zeichenkette entgeht. Trigger: ein Review findet
  einen Verstoß, den `strings: ignore` durchließ, oder eine Java-Quelle im Scan trägt einen Treffer in einer
  Zeichenkette (je ein Fall).
- Negativ, akzeptiert (Typmodul, Nr. 2 c) und 7): Ein ausgeschriebener Name eines JDK-Typs ohne `tech`-Muster und ohne
  Sperrliste (`java.util.concurrent.Executor`) bleibt unentdeckt, ebenso ein gesperrter Name als bloßer Typ ohne Aufruf.
  Trigger: ein Review findet einen solchen Verstoß in einem Typmodul (ein Fall), oder a-check macht den
  ausgeschriebenen Namen ohne `tech`-Eintrag zur Kante für `allowed_imports` (Release-Notes); dann entfällt die
  Sperrliste für Pakete.
- Negativ, akzeptiert (Liste): Wer einen Typ in die Liste von `allowed_imports` aufnimmt, ändert die Regel; dass der
  Eintrag zu [`SPEC-254`](../../../spec/specification.md#spec-254--datentypen-und-typabbildung) passt, liest das Review
  im Diff an `.a-check.yml`. Trigger: ein Eintrag, der nicht in SPEC-254 steht, ging durch (ein Fall).
- Negativ, akzeptiert (Ausnahme): Die Prüfung des Aufrufs nennt vier Schlüssel; ein künftiger Schlüssel von a-check, der
  etwas aus der Prüfung nimmt, fällt erst im Review auf. Trigger: ein Review findet einen solchen Schlüssel in
  `.a-check.yml` (ein Fall).
- Negativ, akzeptiert (nicht übernommen): Nr. 3 nennt je Schalter Grund und Trigger; die Grenzen 4 und 5 der
  Sensor-Beschreibung (Kanten aus Plugin und Versionskatalog, Modul ohne Schicht) bleiben.
- Negativ: Ein gesperrter Import ist zwei Befundzeilen; ein Name aus `tech` im Typmodul drei (`Fqn.kt`). Rauschen, keine
  Falschmeldung.
- Folgepflicht (Spezifikation, vor der Umsetzung): Die Spezifikation folgt der Entscheidung —
  - `SPEC-076` Einleitung und d): ausgeschriebene Namen über `tech` (Kotlin) und Textmuster; Typmodul: Importe über die
    geschlossene Liste (`SPEC-254`, Kotlin-Standardbibliothek, Kante zu `blf-api`), Sperrliste nur für ausgeschriebene
    Namen und `java.lang`; der Satz „Ein JDK-Typ außerhalb der Sperrliste … bleibt unentdeckt“ nennt nur noch den Namen
    ohne Import;
  - `SPEC-080`: die Schlüssel, bei denen `architecture-check` mit Exit 2 endet, sind vier;
  - `SPEC-082`: Beispiel 20 in der Tabelle der Beispiele (Zeile `ARCH-NEG-12`: Import außerhalb der Liste), Zeile
    „ausgeschriebener Name einer JDK-Technik ohne Import“ mit dem Befund über `tech`; die Zahl der Beispiele nach
    ADR-0073;
  - `SPEC-279` Nr. 3 (`HEX-02`) und Nr. 4 (Zeile `HEX-02` und `HEX-01`): Name ohne Import über `tech` statt über
    Textmuster; die Grenze „Ein Modul, dem die Konfiguration keine Schicht zuordnet, prüft das Gate nicht“ bleibt;
  - `SPEC-253` Nr. 1 a) und b): die Abhängigkeitsregel über Allowlist und geschlossene Importliste, die Zugriffe auf
    ausgeschriebene Namen über die Sperrliste;
  - `SPEC-057` `SEC-26` (a): das Orakel bleibt; die Eingabe nennt zusätzlich einen Import außerhalb der Liste
    (Beispiel 20);
  - `SPEC-113` `THR-031` Anm. 2: Kanten voll über die Allowlist, Importe über die geschlossene Liste, ausgeschriebene
    Namen über Sperrliste und `tech`, mit der Grenze aus Nr. 7; `residualRisk` setzt der Security Owner (unverändert).
- Folgepflicht (Konfiguration und Skripte, die Umsetzung; ein Slice in `open/` trägt sie): `.a-check.yml`: Kopfkommentar
  mit dieser ADR, `qualified_names: [kotlin]`, die vier `constructs`-Einträge entfernt, `strings: ignore` an den fünf
  übrigen, `allowed_imports` für `iam-types`, der Kommentar zur Kopplung („eine neue Schicht … kommt in die Zone“)
  bleibt; `tools/repo/architecture-check.sh`: Prüfung und Kommentar um `ignore_configurations` und `acknowledge`;
  `tools/repo/architecture-fixtures.sh`: Liste `schluessel` um je eine Schreibweise beider Schlüssel, `beispiele_soll`
  nach ADR-0073, Kommentar „v0.24.0“ auf den Pin; `tools/repo/architecture/beispiele/`: die Datei von Beispiel 20 in
  einem Typmodul und in `erwartet.txt` die geänderte Zeile von B17 (`app-impurity`) und die neue von B20
  (`import-unlisted`).
- Folgepflicht (Sensor-Beschreibung und Index): `harness/sensors/architecture-check.md`: §Vertrag (vier Schlüssel),
  Tabelle „Prüfer und Regelquellen“ (Zeilen „JDK-Technik ohne Import“ und „Sperrliste der Typmodule“), §Ein Modul oder
  eine Kante nachtragen (Liste nur nach SPEC-254), §Beispiele (Zeile 17, Zeile 20, die Zahl), §Grenze (Nr. 1 bis 3 und
  6 nach dem Stand dieser ADR, neue Grenze „ein Name ohne `tech`-Muster“); `harness/README.md` §Sensors: die Zeilen von
  `architecture-check` und `architecture-fixtures` nennen diese ADR und keine feste Zahl; `repo.mk` (Hilfetext) und
  `docs/developer/bauen-und-testen.md`: keine Zahl, soweit kein Lauf sie hält (nach ADR-0073).
- Folgepflicht (Reviewer-Skill, nach ADR-0073): Die Zeile „Regel, die kein Gate hält“ nennt `allowed_imports` unter den
  verbietenden Zeilen; ein Eintrag außerhalb von SPEC-254 ist ein Diff an der Regel (HIGH).
- Folgepflicht ([ADR-0021](0021-workflow-engine.md), Proposed, bei der nächsten Durchsicht): Der letzte Trigger und die
  Zeile „Architekturtest (Soll, nicht gebaut)“ nennen, dass a-check das Importverbot seit v0.25.0 ausdrückt und der
  Slice die Regel samt Beispiel baut (Nr. 8); eine Folge-ADR ist nicht nötig. ADR-0021 trägt die Hinnahme bis dahin
  unverändert.
- Folgepflicht (Security Owner, nach der Umsetzung): `residualRisk` und `status` von `THR-031` nach SPEC-039 neu
  bewerten; die Freigabeschwelle nach SPEC-202 Nr. 5 bleibt wie in
  [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md).
- Folgepflicht (bei Annahme): Der ADR-Index vermerkt bei [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md)
  „teils abgelöst“ auch durch diese ADR. Überschneiden sich diese ADR und ADR-0073 in Nr. 4 von ADR-0069 (Zahl der
  Beispiele), gilt ADR-0073 Nr. 2.
- Die Stempel unter `stempel/` ändern sich mit `.a-check.yml` von selbst (Eingang nach ADR-0070); sie schreibt
  allein der Lauf ihrer Einheit.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| a-check über den Arbeitsbaum | Grün auf dem Baum mit `strings: ignore`, `qualified_names` und `allowed_imports` | `make architecture-check` |
| Aufruf von a-check | `ignore_configurations` oder `acknowledge` in `.a-check.yml` ergibt Exit 2 vor dem Start von a-check, wie `allow` und `markers.ignore_symbols`; belegt durch die Schlüsselprobe im Lauf der Beispiele. Rot macht sie etwa: ein Schlüssel aus der Prüfung entfernt | `make architecture-check`, `make architecture-fixtures` |
| Beispiel 17 | Der Befund an `B17JdbcOhneImport.kt:3` ist `app-impurity`. Rot macht ihn etwa: `qualified_names` entfernt (dann kein Befund), die Zeile `java.sql` aus `tech` entfernt | `make architecture-fixtures` |
| Beispiel 20 | Ein Import außerhalb der Liste in einem Typmodul ist `import-unlisted`. Rot macht ihn etwa: `java.util.concurrent.atomic.AtomicLong` in die Liste aufgenommen, `allowed_imports` entfernt, die Schicht `iam-types` in der Liste vertippt (Exit 2 von a-check) | `make architecture-fixtures` |
| Beispiel 18 | Je Typmodul ein Befund `construct-leak`. Rot macht ihn etwa: das Muster `java.io` aus der Sperrliste entfernt | `make architecture-fixtures` |

`strings: ignore` hat keine Fitness Function: Eine Form, die ein Schalter ausnimmt, belegt kein negatives Beispiel; die
Probe `zeichenkette-neu` ist der Beleg, der Trigger in §Konsequenzen die Beobachtung. Review ist keine Fitness Function
([ADR-0073](0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) Nr. 3).

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- a-check eines der Issues #13, #17, #18, #22 oder #24 liefert (Messgröße: Release-Notes beim Wechsel des Pins); dann
  prüft diese ADR, ob die zugehörige Form zurückkehrt (bei #24 das Muster für die zweite Rolle als Schicht-Glob, bei #22
  der Treffer im Befund);
- ein Fall nach Nr. 3 eintritt: eine Kante, die die Allowlist nicht ausdrückt, a-check beurteilt Kanten innerhalb einer
  Schicht (`build_edges`); ein Modul mit Quelltext ohne Schicht geht durch das Review (`coverage`); ein Zyklus zwischen
  Schichten über erlaubte Kanten bleibt ungemeldet (`cycles`); eine Probe mit `strict: true` meldet auf dem Baum keinen
  `root-unmatched`; eine Klasse außerhalb des Hexagons implementiert eine Schnittstelle des Hexagons ohne Befund
  (`implements`) — je ein Fall bzw. eine Probe;
- ein Review einen Verstoß findet, den eine Grenze nach Nr. 2 durchließ: einen Namen nur in einer Zeichenkette, einen
  ausgeschriebenen Namen in einem Typmodul ohne `tech`-Muster und ohne Sperrliste, einen Eintrag in `allowed_imports`
  außerhalb von SPEC-254, einen neuen Schlüssel von a-check, der etwas aus der Prüfung nimmt (je ein Fall);
- a-check den ausgeschriebenen Namen ohne `tech`-Eintrag für `allowed_imports` zur Kante macht (Messgröße:
  Release-Notes); dann entfallen die Pakete der Sperrliste;
- eine Java-Quelle in den Scan kommt, deren Zeichenketten einen Treffer tragen (Messgröße: ein Fall; `tools/**` ist
  heute ausgenommen).

Die Trigger von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) zur Dauer (3 s), zu Ausnahmen, zur
Einstufung von `THR-031` und zu einer strengeren Lesart des Lastenhefts gelten unverändert.

## Belege

[`belege/0074/`](belege/0074/README.md) (Proben dieser ADR, `lauf.sh` und je Probe `.out`, `.err`, `.exit`) und
[`belege/0014/a-check-issues/probe-0.25/`](belege/0014/a-check-issues/probe-0.25/README.md) (die Probe zu v0.25.0 je
Entwurf und am Baum). Image von a-check:
`ghcr.io/pt9912/a-check@sha256:c7a81ebad61c6a9d134bc215288660a44334f22f908a2877867ade701231d776` (v0.25.0).

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-02 | Proposed. Anlass: der erste Re-Evaluierungs-Trigger von [ADR-0069](0069-a-check-allein-als-architektur-pruefer.md) ist mit a-check v0.25.0 eingetreten. Architect-Lauf auf w1 | [`belege/0074/`](belege/0074/README.md) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
