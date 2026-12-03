# Review-Report: Zweitlesen 7c166c66 (SPEC-532, SPEC-279 Nr. 2 d),
[ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md)) — 2026-12-03

**Review-Art:** Design/Plan — gegen Spec (Lastenheft, Spezifikation, Sicht), ADR und Hard Rules; Spec-Änderung ohne
Code-Diff.

**Gegenstand:** Commit 7c166c66 (`spec/specification.md`, `docs/plan/adr/README.md`, slice-146, slice-147) und
[ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) (Proposed)

**Skill:** `.harness/skills/reviewer.md` @ Version 9 · <!-- d-check:ignore (Skill-Pfad) -->
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde — ohne
diese Liste ist der Lauf nicht reproduzierbar):

- Diff von 7c166c66; slice-146 (in-progress) und slice-147 (open) in der Fassung nach dem Commit
- [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0069](../plan/adr/0069-a-check-allein-als-architektur-pruefer.md),
  [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md)
- [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung),
  [LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)
- `SPEC-279`, `SPEC-082`, `SPEC-079`, `SPEC-121`, `SPEC-486`, `SPEC-531` und Anm. 6 in `spec/specification.md`;
  `.a-check.yml` und der Bestand der drei Worker-Klassen (gelesen, kein Gate gefahren)
- `AGENTS.md` (Hard Rules)

---

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**; die Spalten spiegeln es.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Nr. 2 d) sagt selbst, die Beschränkung auf einen Port verlange das Lastenheft nicht; die Regel steht als Verbot ohne Ausnahmeweg im Gate. Kein Lastenheft-Kriterium und keine ADR trägt sie (`Schärft:` nennt sie nirgends). Ein Worker, der einen zweiten Driving Port zu Recht braucht, bräche das Gate dauerhaft. | `v7.0.0` · `regelwerk/modul-03-spec.md` §Ziel-Form: Spezifikation; [LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung) | spec/specification.md · „die Beschränkung auf einen Port ist die Festlegung von Nr. 2 d), das Lastenheft verlangt sie nicht" | nein — Lesart, kein Gate | Spezifikation erweitert statt zu präzisieren |
| F-2 | MEDIUM | „Die Menge der verbotenen Namen ist die Aufzählung der Zeile `HEX-05`": diese Zeile enthält keine Aufzählung. Nr. 1 nennt „jeder Port-Name" (offen: Use-Case-Verträge von `open-iam-api`, Speicher nach `SPEC-441`); der Ausdruck in `.a-check.yml` führt `OutboxStore` und `IssuerKeyRecordPort` nicht. Zwei Umsetzungen prüften verschiedene Mengen. | `SPEC-279` Nr. 1, Nr. 4 | spec/specification.md · „ist die Aufzählung der Zeile `HEX-05`, ohne den erlaubten" | ja — `make architecture-fixtures` mit einem Worker, der `OutboxStore` nennt | Menge über Verweis ohne Aufzählung bestimmt |
| F-3 | MEDIUM | Der Geltungsbereich nennt sieben Module, die Fälle `ARCH-NEG-23` und `-24` stehen in `blf-engine` und `open-iam-provisioning`. Entfällt die Liste von `blf-process`, `blf-security`, `open-iam-identity` oder `open-iam-access` oder greift ihr Pfad nicht, bleibt jeder Fall grün. | `SPEC-082`, [ADR-0073](../plan/adr/0073-satz-der-architektur-beispiele-waechst-mit-der-regel.md) | spec/specification.md · „Nimmt man die Verbotsliste der Schicht des Beispiels" | ja — Mutation je Schicht auf committetem Stand | Tragende Stelle ohne Fall |
| F-4 | MEDIUM | Geprüft wird der Name als Text. `Clock` ist ein Port-Name der Liste und zugleich `java.time.Clock`; ein Worker mit dem JDK-Typ hätte einen Fund ohne Ausnahmeweg. Der Port des Kerns steht in den IAM-Listen voll qualifiziert: ein Sternimport oder Alias von `blf.api` in einem IAM-Worker trifft ihn nicht, und die Detekt-Konfiguration führt `WildcardImport` nicht. Weder Fall noch benannte Grenze. | `SPEC-279` Nr. 4 | spec/specification.md · „nennt darum den Port des Kerns als voll qualifizierten Namen" | ja — Fixture mit Sternimport bzw. `java.time.Clock` | Wächter-Rand ohne Fall |
| F-5 | MEDIUM | Der Mini-Baum der Selbstprobe führt allein `blf-api`; Nr. 3 verlangt je Lauf beide Module, und Nr. 5 macht ein Port-Modul ohne Hauptquelldatei zu Exit `2`. `SIG-01` (Exit `0`) und `SIG-06` (Modul ohne Hauptquelldatei, Exit `2`) lassen sich so nicht beide erfüllen. | `SPEC-532` Nr. 3, 5, 8 | spec/specification.md · „das Modul `blf-api` mit einer Datei, die" | ja — `make port-signaturen-check` | Pflichtfall widerspricht Prüfregel |
| F-6 | MEDIUM | Abweichungsklassen ohne Pflichtfall: Exit `2` bei nicht lesbarer Datei, nicht abgeschlossenem Kommentar, fehlendem Werkzeug und fehlgeschlagener Selbstprobe; Exit `1` bei Handänderung der Datei ohne Änderung der Quellen, hinzugefügter oder entfernter Datei, umgeordneten Operationen (Nr. 9 nennt sie Fehlalarm). Die letzte Berichtszeile steht in keinem Orakel. | `SPEC-532` Nr. 5, 8 | spec/specification.md · „Eine Änderung der Datei ohne Änderung der Quellen ist ebenso rot." | ja — je Klasse eine Mutation | Zusage ohne Pflichtfall |
| F-7 | MEDIUM | Die Ableitung ist unterbestimmt: Wo eine Zeile je Deklaration endet (mehrzeilige Parameterliste, Annotation auf eigener Zeile, `=` über Zeilengrenze), ob `//` oder `{` in Zeichenkette oder Raw-String zählt, ob Kommentare verschachteln, welche Locale die Byte-Ordnung trägt, bleibt offen. Kein Orakel nennt den erwarteten Text des Mini-Baums; `SIG-01` vergleicht die Ableitung mit sich selbst. | `SPEC-532` Nr. 3, 4, 8 | spec/specification.md · „eine Zeile je Deklaration, je Operation, je Eigenschaft und je" | ja — zwei Ableitungen auf demselben Quelltext | Determinismus der Ableitung nicht festgelegt |
| F-8 | MEDIUM | `import`-Zeilen entfallen, `SIG-05` verlangt dafür Exit `0`. Ein umgelenkter Import ändert den Typ einer Signatur (`Instant`, `Result`, `Clock`) ohne Textänderung; Nr. 9 nennt das nicht als Grenze. Ein Adapter bräche, der Stand bliebe grün. | `SPEC-532` Nr. 3 a), 9 | spec/specification.md · „`import`-Zeilen entfallen, die" | ja — Fixture mit umgelenktem Import | Stille Lücke des Textstands |
| F-9 | MEDIUM | Die Lesart „versioniert heißt vor dem ersten Release: Änderung im Diff sichtbar" deutet die Zusage von [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) um; kein Kriterium trägt sie. Die Rückverfolgbarkeit führt `make port-signaturen-check` in der Nachweis-Spalte von [LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität), obwohl Nr. 1 den Stand ausdrücklich keine Kompatibilitätsaussage nennt. | `[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)`, `[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)` | spec/specification.md · „„versioniert“ heißt vor dem ersten" | nein — Lesart | Lesart engt Lastenheft-Zusage ein |
| F-10 | LOW | Der Kontext der ADR beruft sich auf die Roadmap („Die Roadmap verlangt … Meilenstein der Ports"); ADR zu Roadmap ist in der Referenz-Matrix ein ❌, und die ADR zeigt damit abwärts. | `v7.0.0` · `regelwerk/modul-04-adrs.md` §Ziel-Form: ADR (MADR) | [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) · „Die Roadmap verlangt für den Meilenstein" | nein | Referenz zeigt abwärts |
| F-11 | LOW | `ARCH-NEG-23` und `-24` nennen `HEX-03` als Regel; die Prüfmatrix führt sie in einer eigenen Zeile „Nr. 2 d)" ohne `ruleId`, und die Zeile `HEX-03` nennt sie nicht. Nr. 3 hält die Menge der Regeln für geschlossen. | `SPEC-279` Nr. 3, 4 | spec/specification.md · „Regel nach SPEC-279 Nr. 2 d) (`HEX-03`)" | nein | Kennung der Regel uneinheitlich |
| F-12 | LOW | Die ADR nennt das Skript „ohne eigenen Fixture-Satz und Stempel"; die Spezifikation führt `SIG-01` bis `SIG-07` als Pflichtfälle. [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) Nr. 2 c) macht den Fixture-Satz eines Gates zur Einheit; [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) nennt diese Abweichung nicht. | [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md) | [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) · „ein Prüfer ohne eigenen Fixture-Satz und Stempel" | nein | ADR und Spezifikation widersprechen sich im Wortlaut |
| F-13 | LOW | Nr. 9 nennt `@JvmName` unbemerkt; Nr. 3 lässt Annotationen im Text stehen, also sähe der Stand sie. Ebenso nennt die ADR es unter den Negativen. | `SPEC-532` Nr. 3, 9 | spec/specification.md · „Kotlin-Metadaten und `@JvmName`" | ja — Fixture mit `@JvmName` | Grenze sagt anderes als die Ableitung |
| F-14 | LOW | „Hauptquelldatei (`src/main`)" nennt weder Endung noch Verzeichnis (`resources`, `.java`); der Normalisierer ist für Kotlin beschrieben. | `SPEC-532` Nr. 2 | spec/specification.md · „jede Hauptquelldatei (`src/main`) beider Module" | ja | Umfang der Dateimenge offen |
| F-15 | INFO | Bestand gegen die Regel gelesen: Die drei Worker nennen keinen Port-Namen außer ihrem eigenen; die „0 Funde" aus slice-146 stimmen. Der Plan hält die Rechnung mit a-check ohne Beleg im Repository fest. | Maintainability | slice-146 · „trägt 0 Funde" | ja — `make architecture-fixtures` nach dem Bau | Messung ohne Beleg |
| F-16 | INFO | Die Spec nennt als Befund die Regel `forbidden-construct`; die Beispiele des Nachbarn führen `construct-leak`. Welche Regel `forbidden_constructs` meldet, belegt kein Bestandteil des Repositories. | `SPEC-082` | spec/specification.md · „(Regel `forbidden-construct` von a-check)" | ja — erste Zeile in `erwartet.txt` | Regelname ungeprüft |
| F-17 | INFO | Die Spezifikation legt Option E fest, während [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) `Proposed` ist; wird eine andere Option angenommen, fällt `SPEC-532` mit. slice-147 trägt das Risiko. Zuständig: Architect. | [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) | slice-147 · „steht auf `Proposed`" | nein | Spec vor Annahme der ADR |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Decken-Regel: Zusätze in `spec/specification.md` nennen keine ADR, keinen Slice, keine Welle, keinen Hash | geprüft, ohne Befund |
| Zeilenlänge der Prosa im Diff (≤ 120; nur Tabellenzeilen darüber, wie im Bestand) | geprüft, ohne Befund |
| Historie-Zeile: zwei Zellen, Datum und Änderung, ohne Verweisspalte | geprüft, ohne Befund |
| `SPEC-532`: einmal vergeben, Zeile in §7, Anker `#7-festlegungen-der-harness-werkzeuge` löst auf | geprüft, ohne Befund |
| Rückverfolgbarkeit: `[LH-FA-20](../../spec/lastenheft.md#lh-fa-20--durchsetzbare-architektur--und-solid-regeln)`, `[LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)`, `[LH-QA-04](../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)`, `[LH-QA-20](../../spec/lastenheft.md#lh-qa-20--adapter-vertragskonformität-und-abi-stabilität)` ziehen `ARCH-NEG-23/-24` und `SPEC-532` nach | geprüft, ohne Befund |
| `SPEC-079`: Zusatz zeigt auf `SPEC-532`, keine fiktive Referenzversion | geprüft, ohne Befund |
| Rechnung Teilstring: `IamBackgroundWorkPort` enthält den Namen `BackgroundWorkPort`, nicht umgekehrt; Kern-Liste und IAM-Liste (voll qualifiziert) treffen den eigenen Port nicht | geprüft, ohne Befund |
| [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md): fünf Alternativen mit Trade-off, `Schärft:`, Re-Evaluierungs-Trigger, Fitness Function, Geschichte | geprüft, ohne Befund |
| ADR-Index: Zeile für [ADR-0091](../plan/adr/0091-signaturstand-der-ports-als-textstand-aus-dem-quelltext.md) ergänzt (AGENTS.md §5 Nr. 3) | geprüft, ohne Befund |
| slice-146 und slice-147: Start-Bedingung, Rückführung und Risiken stimmen mit der Spec überein | geprüft, ohne Befund |
| `harness/README.md` §Sensors (Zeile der neuen Targets) | nicht Gegenstand; die Targets entstehen mit slice-147 |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 8 |
| LOW | 5 |
| INFO | 3 |

**Finding-Klassen dieses Laufs:** Spezifikation erweitert statt zu präzisieren · Menge über Verweis ohne Aufzählung
bestimmt · Tragende Stelle ohne Fall · Wächter-Rand ohne Fall · Pflichtfall widerspricht Prüfregel · Zusage ohne
Pflichtfall · Determinismus der Ableitung nicht festgelegt · Stille Lücke des Textstands · Lesart engt
Lastenheft-Zusage ein · Referenz zeigt abwärts · Kennung der Regel uneinheitlich · Grenze sagt anderes als die
Ableitung

## Verdikt

**Merge-blockierend:** ja — F-1 (HIGH) und die MEDIUM-Findings F-2 bis F-9. Der Commit liegt bereits auf `main`; die
Blockade gilt für den Start von slice-146 (Fall `ARCH-NEG-23/-24`) und slice-147 (`SPEC-532`).

**Übergabe:** Findings gehen an den Implementer bzw. Architect (F-1 braucht dessen Entscheidung zwischen
Lastenheft-Bezug und ADR); die Finding-Klassen gehen in die Slice-Closure §7.
Dieser Report ist ein Lauf-Beleg und ersetzt keine
Verifikation gegen die DoD.

