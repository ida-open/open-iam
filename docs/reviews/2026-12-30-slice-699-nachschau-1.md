# Review-Report: slice-699 — 2026-12-30

**Review-Art:** Code, unabhängige Nachschau nach dem ersten Review.

**Gegenstand:** slice-699, Basis auf main `2b630e52bff72b04f8d9646126cc53626e5e96b9`.
Die folgenden Hashes bezeichnen lokale Prüfstände auf dem Zweig `slice-699`.
Der Gesamtvergleich bezieht sich auf den genannten Vorgänger auf main und die in §3 des Slice genannten Dateien.

| Stand | Geprüfter Commit |
|---|---|
| Erstes Review | `ded8dbe76c54c723faace57905712150340f0ece` |
| Abgleich der Prüfstellen | `8b76be4776e3a6eb6ea14bdc6604fb53c10aa348` |
| Gemeinsame Prüfung | `25c3224b1baa7f3f617e2f3354b7cd6329348faf` |
| Korrekturen und Fälle | `0ebde11933cb3190eb428dfdf678690a31c38be5` |
| Lieferstand | `0baed27c21e019b012e79f16f760fad654b8ce5f` |

Dateiliste und beide Diffs ohne `stempel/` stimmen mit dem eigenen Git-Vergleich überein.
Der Gesamtvergleich hat SHA-256 `e862be0c6d3015478306b29a9d5932b8b258653f93aec97b46ed54399a7ba7c4`.
Der Nachtrag hat SHA-256 `b1ab1603d57335a86108be2e5cb72b366552887a4d06455989dc3bc3be07cf7b`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext**

- slice-699 §§1 bis 4, Satz- und Falltabelle, §6, erste Befunde F-1 bis F-13, Übergaben und Laufbelege.
  Frühere Befunde zu slice-303, slice-648, slice-651, slice-696 und slice-787. Abgrenzung zu slice-297,
  slice-616, slice-621, slice-622, slice-703, slice-750 und slice-780.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), h) und Boundary zum Scheitern nach
  späterer Änderung, [ARC-004](../../spec/architecture.md#arc-004).
- [ADR-0021](../plan/adr/0021-workflow-engine.md), [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md),
  [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md),
  [ADR-0212](../plan/adr/0212-weiterlaufen-bei-unbestimmtem-attribut.md), jeweils in geltendem Umfang.
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §§3 bis 6, `harness/README.md`, `.claude/agents/reviewer.md` und
  `.claude/commands/implement-slice.md` Schritte 14 und 17 bis 22 samt „Läufe und Speicher“.

**Abgleich der Spezifikation**

Suche im gesamten Dokument nach `SPEC-(123|124|386|401|402|457|462)`, `POL-E2E-064`, `CommandRejected`,
`REPLACE_RELATION`, `OWN_ADVANTAGE_REJECTED`, `EVALUATION_BUDGET_EXCEEDED`, `PROVENANCE_MISSING`,
`RETURN_LIMIT`, `PROCESS_STEP_SELECTION`, `processSelection`, `REJECTED_FALLBACK`, `rejectedCode`,
`branchReturns`, `afterRejection`, `originalState`, `adoptedCauses`, `omitted`, „liest“ und „gelesen“.
Maßgeblich für die Nachschau waren
[SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) Z. 3922–3944,
[SPEC-124](../../spec/specification.md#spec-124--prozessinstanz) Z. 4723–4754,
[SPEC-401](../../spec/specification.md#spec-401--befehle-eines-prozesses) Nr. 4 a) bis h), i) bis k),
insbesondere Z. 6001–6025, 6061–6117 und 6355–6411, SPEC-402 Nr. 7 d) bis f),
SPEC-457 Nr. 5 b) bis d), SPEC-462 Nr. 1 bis 4 und POL-E2E-064 in SPEC-399.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-14 | HIGH | Wirft in der Variante zu F-4 die noch ausstehende Regel hinter dem Timer einen Auswertungsfehler, scheitert der fällige Schritt vor dem Wechsel zum Timer. Der Filter der bekannten Resultate greift erst nach erfolgreicher Vorschau. | SPEC-401 Nr. 4 c), e), k) (1), (7), [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) Nr. 4 | `ProcessStandwahl.kt` Z. 212 · `if (failed != null) throw failed` vor `return choose(tx, current, bound, ground, step, o, walked)` | nein, der Test gibt der künftigen Regel ein Ergebnis | Vorschau legt eine künftige Verzweigung vorzeitig fest |
| F-15 | HIGH | Scheitert N an einem fehlenden ausgelassenen Pflichtfeld des letzten Entzugs und weist O wegen eigenen Vorteils ab, endet die Instanz sofort. Der Versuch mit dem Fehler von N und der zusätzlichen Abweisung von O entfällt. | SPEC-401 Nr. 4 k) (5), (6), SPEC-123, [ADR-0208](../plan/adr/0208-weiterlaufen-nach-scheitern-am-geaenderten-stand.md) Nr. 5 | `ProcessStandwahl.kt` Z. 258 · `failure.takeUnless { omitted }`, `ProcessCommandStep.kt` Z. 332 · `if (failure == null) throw source` | nein, Z4 prüft eine auslassbare Vergabe | Fehler von N bei der Zählung nach ausgelassener Position verloren |
| F-16 | HIGH | Eine frühere Lesung im Feld eines abgeschlossenen Befehls genügt für den Rückgriff bei einem späteren, unabhängigen Regelfehler. Die letzte Regel kann ohne weiteren Entzug mit einer Auswahl ohne Fehlercode abschließen. | SPEC-401 Nr. 4 k) (1), (3) bis (5), SPEC-462 Nr. 3 | `ProcessStandwahl.kt` Z. 370–372 · `val positions = ground.gelaufen.path.flatMapTo(mutableSetOf())`, Z. 256 · `val omitted = ground.versions.readOmitted(current, positions)` | nein, der Fall trennt die frühere Feldlesung von der fälligen Regel | Genannte Position als tatsächliche Lesung gewertet |
| F-17 | MEDIUM | Zu F-8 fehlen die getrennten Proben an `replace` und `route.later`. Ohne die erste Bedingung lässt die Mutation einen auf beiden Ständen abgewiesenen Rollenentzug vor einem weiteren Entzug aus, während die neuen Fälle nur die Ersetzung prüfen. | Implementierung Schritt 19, SPEC-401 Nr. 4 k) (2), (6) | `ProcessCommandStep.kt` Z. 329 · `if (replace && route.later && rejection != null)` | nein, die abgegebene Mutation hält beide Glieder fest | Tragende Stelle ohne Fall |

### Einordnung der Gegenfälle

Die drei fachlichen Gegenfälle folgen aus dem eingefrorenen Code. Für sie liegen hier keine roten Läufe vor.

- **F-14.** Im Aufbau von `ProcessFallbackRouteTest.kt` Z. 117–135 führt N zur Kopie, O zu `pause`.
  Die Kopie endet auf ihrem eigenen Zweig. Ein Divisor auf einem Relationspfad der Regel `zusatz` steht
  jetzt auf 0 und kann vor Ablauf des Timers wieder auf 1 stehen. In `ProcessStandwahl.kt` Z. 473 und
  553–556, 763–772 läuft O auf der Suche nach der Kopie über die Pause hinweg. Der Fehler erreicht Z. 212
  schon vor der Vorbereitung von N. `ProcessRejection.kt` Z. 40–46 kann ihn nicht mehr von der Entscheidung
  fernhalten. Für die Klasse aus F-4 sind der gesamte Weg bis zum Wechsel, beide Ergebnisse und die
  fehlgeschlagene Vorschau einer ausstehenden Regel abzudecken.
- **F-15.** Wie in Z4 trägt O nach der ausgelassenen Kopie eine gültige Rollenkennung. Im Objekt fehlt sie.
  Diesmal liest `END_ASSIGNMENT` sie. N scheitert mit `EVALUATION_ERROR` nach SPEC-462 Nr. 4. Die Aufhebung
  eines Verbots wäre zum Vorteil eines Urhebers. O meldet `OWN_ADVANTAGE_REJECTED`. Die Regel zum fehlenden
  `rejectedCode` betrifft die Auswahl beim Weiterlaufen. Für den hier erfolglosen Entzug gilt k) (6).
  Das leere Fehlerfeld erreicht über `ProcessCommandStep.kt` Z. 237–238 und 332 den endgültigen Fehlerweg
  von `StepFailure.kt` unter `FINAL_CODES`.
- **F-16.** Die ausgelassene Kopie betrifft `ziel`. Ein folgender Entzug liest `ziel` und wirkt auf O.
  Die letzte Regel ohne weitere Verzweigung liest ausschließlich `teiler`, der auf N 0 und auf O 1 ist.
  Der abgeschlossene Entzug hat den Weg zur Regel weder über ein Resultat noch über eine Weiche bestimmt.
  In Z. 370–372 zählen seine Befehlsfelder mit. Z. 259 lässt dadurch die Fortsetzung ohne ausstehenden
  Entzug zu. Für die Herkunft nach k) (3) und die Sperre nach k) (5) gelten verschiedene Bedingungen.
- **F-17.** Die Mutation zur Ersetzung beschränkt die Abweisung auf eigene Begünstigung und unterdrückt
  zugleich das zusätzliche Ereignis. Beide Varianten werden rot. Für die Klasse aus F-8 verlangt die
  Nachschau die vollständige Abdeckung aller Glieder einschließlich Befehlsart, weiterem Entzug und
  Abweisung gegenüber einem sonstigen Fehler. Die Schlussfälle Z2 und R9b tragen den Fall ohne Folgeentzug.

### Ausgang je Befund des ersten Reviews

| ID | Ausgang | Nachvollzogener Beleg |
|---|---|---|
| F-1 | behoben | `ProcessFallbackRouteTest.kt` Z. 53–84, bestehende und fehlende Zuweisung, zusätzlich Fehler auf N. Z. 72–78 prüfen fehlende Entscheidung, Rolle und beide Auditgründe. |
| F-2 | behoben | Z. 156–182 derselben Datei. Nur die tatsächlich besuchte Zusatzregel bringt U in die Vorbereitung, auch bei Abbruch. `ProcessStandwahl.kt` Z. 203 und 554 erfassen den Besuch vor der Auswertung. |
| F-3 | behoben | Z. 191–217 derselben Datei. Die Fremdänderung vor dem eigenen Literal zählt in Vorbereitung und Eintrag. `ProcessVersionHistory.kt` Z. 244–260 erfasst jede einschlägige Fremdversion. |
| F-4 | teilweise behoben | Beide Ziele hinter der Wartezeit zählen trotz vorausberechnetem Ende. Bei gescheiterter Vorschau bleibt F-14. |
| F-5 | Ausgangsfall behoben | Z. 93–108 in `ProcessFallbackRouteTest.kt` prüfen das Fehlen des Codes bei auslassbarer Vergabe. Gegenfälle F-15 und F-16 betreffen die Zählung und die Anwendbarkeit der Sperre. |
| F-6 | behoben | `ProzessfortsetzungDurchstichTest.kt` und Fallliste. Alle sechs Fälle führen [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), die vier zu POL-E2E-064 sowie der Neustartfall führen [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) Boundary. |
| F-7 | behoben | Neuer Fall Z. 182–211 mit der Personalstelle als Auslöser, zwei gültigen Zusatzrollen, Folgeinstanz und exakter Rollenfolge. Die Änderung der Wahl auf FOREIGN_CHANGE scheitert in Z. 193 an der fehlenden Folgeinstanz. |
| F-8 | teilweise behoben | `ProcessRejectionTest.kt` Z. 396–419 belegt beide Abweisungen der Ersetzung, zusätzliches Ereignis nur bei eigenem Vorteil und späteren Entzug. Die Proben aller Glieder fehlen gemäß F-17. |
| F-9 | behoben | Z. 282–301 derselben Datei. Ohne Liste gilt die neue Rollenkennung, anschließend endet die bisherige Rolle. Die erzwungene Wahl von O ergibt die alte Kennung. |
| F-10 | behoben | `ProcessUndeterminedAttributeTest.kt` Z. 97 und 501–540. V8/R4 nennt k) und die Ausgänge in Regel und Befehl. Die Fallliste weist ihm a) (7) nicht zu. |
| F-11 | behoben | `docs/user/regelpakete.md` Z. 596–600 nennt die gewöhnliche Wahl bei der späteren Lesung einer Instanz ohne Liste. Z5 hält diese Grenze. |
| F-12 | behoben | Im Gesamtdiff der Kotlin-Hauptquellen unter `blf/` und `iam/` keine neue Zeile über 120 Zeichen. |
| F-13 | behoben | Kopf und Dateitabellen des Slice Z. 22–24, 132–145 und 219–225 gegen die geänderten Dateien und SPEC-542 abgeglichen. |

### Laufbelege und Grenzen

Die Nachschau erfolgte in einem eigenen Abzug per `git archive`. Ich habe die übergebenen Diffs,
Laufprotokolle und XML-Berichte gelesen. Eigene Build-, Test- oder Mutationsläufe gab es in dieser Rolle keine.
Der isolierte Prüfstand `26b0e028b304ce4a0e480d9d2be2aa5335964afe` unterscheidet sich vom Lieferstand nur in
Stempeln, Matrix, Sliceplan und JVM-Sollform.

Die fünf neuen Fälle in `ProcessFallbackRouteTest` scheitern auf dem Erststand mit den neuen Tests auf beiden
JDKs. Für den Lieferstand melden die Berichte auf JDK 21 und 25 jeweils fünf grüne Fälle dort und 25 in
`ProcessRejectionTest`. Die Gegenprobe zu F-1, F-8 und F-9 trifft auf beiden JDKs alle drei Fälle.
Die gefilterte Diagnose der Referenzanwendung hat sechs grüne Fälle. Die Gegenprobe zu F-7 trifft genau den
neuen Fall zur Personalstelle. Die früheren Mutationen A, C, D, E, Z3, D1 und P2 decken F-17 nicht ab.

Der kombinierte Lauf auf dem Lieferstand mit `make gates` und `make stempel-check` endet mit Exit 0.
53 von 53 stempelbaren Einheiten wurden übernommen. `make contract-test` meldet 637 erfolgreiche Fälle,
`make spec-abdeckung` 4934 gekennzeichnete Fälle und null Befunde. Die Fallliste bewertet Durchstiche nicht.
`make process-proof-check` meldet je JDK 4042 geprüfte Formen und null Befunde. Die Eingänge für den Prozesskern
und die PostgreSQL-Integration der Persistenz stimmen stichprobenartig mit den übernommenen Stempeln überein.

Die Integrationsstempel für Archiv und Keycloak sind ausdrücklich ungültig. Der gemeinsame Stand mit slice-562,
`make integration-test`, die erneute Stempelprüfung und die E2E-Nachweise zur Closure stehen aus.
Der vollständige Vorlauf von `make e2e-embedded` lag während der Nachschau noch ohne Schlussmeldung vor.
Der Kompositionsstart ist im Diff unverändert. Die getrennte Prüfung dieser Pflichten bleibt beim Verifier.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process` · offene Regel mit belegtem Entzug, frühere Fremdversion, Besuch der Zusatzregel | geprüft, ohne Befund |
| `referenzanwendung/src/durchstich` · Auswahl der Personalstelle, Folgeinstanz und Rollenfolge | geprüft, ohne Befund |
| `docs/user` · Grenze der späteren Lesung ohne Liste | geprüft, ohne Befund |
| `docs/developer` · Matrix und Zuordnung der korrigierten Tags | geprüft, ohne Befund |
| `docs/plan/planning` · Abgleich der betroffenen Dateien und Kennungen | geprüft, ohne Befund |
| `harness/` und `harness/sensors/` · Bindung der geänderten Fälle und JVM-Prüfung | geprüft, ohne Befund |
| `tools/repo/process-proof` · zusätzliche Auswahl und zugehörige Sollform | geprüft, ohne Befund |
| `stempel/` · übernommene Einheiten im genannten Umfang | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 3 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Vorschau legt eine künftige Verzweigung vorzeitig fest ·
Fehler von N bei der Zählung nach ausgelassener Position verloren ·
Genannte Position als tatsächliche Lesung gewertet · Tragende Stelle ohne Fall

## Verdikt

**Merge-blockierend:** ja. F-14 bis F-16 betreffen Wahl, Fehlerzählung und Audit des produktiven Prozessschritts.
F-17 betrifft die vollständige Absicherung des Auslassens.

**Übergabe:** Zurück an den Implementer. Die Klassen gehen in §7 der Closure und den Zähler.
Die Prüfung der Lieferpunkte und der abschließenden Laufbelege erfolgt in getrenntem Kontext beim Verifier.
