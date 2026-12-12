# Verifikation: slice-360 — 2026-12-12

**Gegenstand:** slice-360, Zweig `slice-360`, Stand `64f5d7ee3` auf der Basis `bfa8af1f8`. Der Stand enthält die
Nacharbeit zum Review (`8caec7346`, `43a934ba7`, `3480d071d`, `64f5d7ee3`). `main` ist noch nicht hineingemergt.

**Prüfgrundlage:** DoD, §1, §3 (Matrix der Stände, „Benannt statt gebaut“, `Fall → Ziel`, Mutationstabelle) und §6 des
Plans; [ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md);
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell); `SPEC-387` Nr. 9 b) (1) bis (3) in der Endfassung,
`SPEC-463` Nr. 1 bis 4, `SPEC-460`, `SPEC-384` Nr. 3 und 4, `SPEC-388` Nr. 1 c), `SPEC-542` Anm. 10 Nr. 9; das Review
von slice-360 mit F-1 bis F-6.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Die Gradle-Läufe liefen in einem Wegwerf-Arbeitsbaum auf `64f5d7ee3`, je Lauf `:blf-policy:test` mit
`ModelPackageReadTest` und `ModelCaseReadTest`, mit `MemoryMax=6G`. Der Arbeitsbaum ist entfernt. Parallel liefen
Gradle-Läufe anderer Slices.

- **V-M0, Grundlauf:** Exit 0, 26 und 20 Fälle ohne Fehler.
- **V-M1 bis V-M10:** je eine Mutation, danach zurückgesetzt. Jede endet mit Exit 1 und genau einem roten Fall:

| Probe | Mutation | Stelle aus §3 | Roter Fall |
|---|---|---|---|
| V-M1 | `checkedEnvelope` prüft die Felder der Wurzel vor dem Abgleich (Gegenprobe zu F-1, andere Stelle als P08) | (3), P7 | „unbekanntes Feld wird erst nach dem Abgleich mit dem Stand geprueft“ |
| V-M10 | bei Abweichung `$.extra` statt `$`, wenn die Wurzel `extra` führt | (3), P7 | dito |
| V-M2 | Abgleich ohne `content != envelope.canonical` | (3), P4 | „Inhalt der nicht zum Stand passt nennt allein die Wurzel“ (`nicht kanonisch`) |
| V-M3 | `objectId` fehlt bei `OBJECT`: Pfad `resource` statt `resource.objectId` | (1), F4 | „Verweise der Anfrage auf nicht gefuehrte Objekte werden abgewiesen“ |
| V-M4 | doppelte Berechtigung am ersten Vorkommen | (1), F5 | „Rolle wird mit Berechtigungen Verantwortlichen und Zuordnung gelesen“ |
| V-M5 | `ruleId`, die keine Zeichenkette ist, als Text gemeldet | (2), R2 | „ein Verstoss ohne ruleId als Zeichenkette nennt keine Regel“ |
| V-M6 | `typeId` eines geschützten Attributs am Eintrag | (1), F3 | „geschuetztes Attribut ausserhalb der Struktur wird abgewiesen“ |
| V-M7 | `path` bei `TENANT` ungeprüft | (1), F2 | „Pfad ausserhalb der Typen und Relationen wird abgewiesen“ |
| V-M8 | doppelte `ruleId` am ersten Vorkommen | (1), (2), F5, R4 | „doppelte ruleId nennt die Kennung an ihrem spaeteren Vorkommen“ |
| V-M9 | unbekanntes `targetId` einer Beziehung am Eintrag | (1), F4 | „Verweise der Ausgangslage auf nicht gefuehrte Objekte werden abgewiesen“ |

- **`make stempel-check`** im Arbeitsbaum des Zweigs, ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“, 46 von 48
  stempelbaren Einheiten übernommen, die Stichprobe (`test-blf-rules-jdk25`, `test-blf-security-jdk25`) `PASS`. Keine
  Integrations- oder Generator-Einheit ist ohne gültigen Stempel genannt. Der Arbeitsbaum blieb danach sauber.
- **Gate-Nachweis:** `tools/harness/working-tree-hash.sh` auf dem sauberen Stand `64f5d7ee3` ergibt `d970acd1…`, gleich
  `.harness/state/gates-passed.diffsha`. `gates-passed.head` nennt `3480d071d`. Der Lauf fand auf dessen Arbeitsbaum
  mit den Stempeln und der Planzeile statt, die `64f5d7ee3` danach committet; der Inhalt ist derselbe.

Gelesen habe ich die folgenden Belege des Implementers, ohne sie zu wiederholen:

- `gates2.log`: Die Kette läuft durch. d-check meldet „0 Befund(e)“, solid-check „0 FAIL“, `blf-policy` 96,0 % Zeilen
  bei Untergrenze 95 %, die Umzugsbilanz `PASS` mit einem bilanzpflichtigen Fall und dem Hinweis „Ziel haelt alles“.
- `mut/results.txt` und `mut/mutations.py`: P08 rot am neuen Fall. Für die Mutationstabelle auf `b63fbf949` (X01 bis
  P07) liegt im Belegverzeichnis kein Lauf mehr vor; `results.txt` enthält allein P08. V-M1 bis V-M10 belegen eine
  Stichprobe der Zeilen selbst (V-3).

Nicht gefahren habe ich `make gates`, die Durchstiche und `make integration-test`.

## Wortlaut der Spezifikation

Das Review sah die Endfassung von (1) und (3) nicht. Geprüft habe ich sie gegen `PackageJson.parse`,
`PackageEnvelope.read`, `TenantModelPolicy.checkedEnvelope` und `SPEC-463`.

- **Nur Präzisierung:** (1) bis (3) legen die Form des Berichts fest, den `SPEC-384` Nr. 3 („mit Regel und Feldpfad
  ohne Wert“) und `SPEC-463` Nr. 2 („mit Feldpfad“) schon verlangen. Keine neue Prüfung entsteht, kein Verstoß wird
  zugesagt, den die Spezifikation vorher nicht nannte. Das Lastenheft ist unberührt. (3) ordnet allein die Prüfungen,
  die `SPEC-463` und `SPEC-388` Nr. 1 c) schon tragen.
- **`SPEC-463` Nr. 1 und 2:** widerspruchsfrei.
  - Der Kopf in (3) ist `formatVersion` nach Nr. 1 und `packageId` und `version` nach Nr. 1 a). Das ist genau, was
    `PackageEnvelope.read` liest; `metadata` und `schemaRefs` prüft erst `ModelPackageReader` nach dem Abgleich.
  - Bei fremdem Stand fällt die Meldung des unbekannten Felds weg, abgewiesen wird trotzdem mit
    `RULE_PACKAGE_REJECTED` und Feldpfad. Nr. 2 verlangt nicht, jeden Verstoß zu melden; „allein“ in (3) ist die
    ausdrückliche Festlegung dafür.
- **„Form der Datei“ gegen `PackageJson.parse`:** deckungsgleich. Vor dem Kopf prüft der Leser Byte-Order-Mark, UTF-8,
  die JSON-Syntax, Zahl und `null`, Zeichen der Schlüssel, doppelte Schlüssel, U+007F und einzelne Surrogate, Inhalt
  nach dem Wert, die Wurzel als Objekt. Das sind Nr. 1 und Nr. 2 ohne das unbekannte Feld.
  - Syntaxfehler nennen das Objekt oder die Liste, deren Wert nicht schließt oder kein Trennzeichen hat
    („Objekt nicht geschlossen“, „',' oder '}' erwartet“, „Schlüssel erwartet“). Das folgt (1) in der Lesart
    „ein Wert außerhalb seiner Form nennt das Feld, das ihn trägt“. Der fehlerhafte Wert ist das Objekt selbst,
    nicht ein Feld darin. „Wert fehlt“ und „':' erwartet“ nennen das Feld, die Wurzel-Fehler `$`.
  - Ein Schlüssel mit U+007F, Steuerzeichen oder Surrogat scheitert vor der Zeichenprüfung am Objekt. Er liegt
    außerhalb von `[A-Za-z0-9_]`, also greift die Ausnahme in (1).
  - Ein Syntaxfehler erreicht `checkCandidate` nur von einem fehlerhaften Aufrufer: `canonicalContent` ist die
    kanonische Form des schon gelesenen Kandidaten (`SPEC-388` Nr. 1 c)). Kein Befund.
- **Historie:** Die beiden neuen Zeilen und der übrige Diff an `spec/specification.md` nennen weder ADR noch Slice,
  Welle oder Commit.

## Nachschau der Review-Befunde

| Befund | Ergebnis | Beleg |
|---|---|---|
| F-1 MEDIUM | **Behoben, Spezifikation folgt dem Code.** (3) begrenzt das Lesen vor dem Abgleich auf Form und Kopf, das unbekannte Feld folgt danach. Der neue Fall legt alle drei Ausgänge fest: `$.extra` bei passendem Stand, allein `$` bei fremdem, `$.extra` für eine JSON-Zahl auch bei fremdem. Meine Gegenprobe an anderer Stelle (V-M1) und die umgekehrte Richtung (V-M10) sind rot. | V-M1, V-M10, P08 |
| F-2 MEDIUM | **Behoben.** §3 „Benannt statt gebaut“ nennt die Attributgrenze im Listenwert mit heutigem und künftigem Pfad. Der Übernahme-Absatz in slice-362 nennt `….amounts[<Index>]` (heute `….attributes.amounts`) und den Fall in `ModellKatalogTest`, den slice-362 mit dem Leser abstimmt. Die Klasse kommt dennoch ein zweites Mal vor (V-1). | Plan §3, slice-362 §1 |
| F-3 LOW | **Behoben.** (1) nimmt den Schlüssel außerhalb von `[A-Za-z0-9_]` aus, er nennt das Objekt; §3 nennt die Entscheidung. | `SPEC-387` Nr. 9 b) (1) |
| F-4 INFO | **Als Risiko geführt** in §6, mit Zuständigkeit des Architects. | Plan §6 |
| F-5 INFO | **Nichts verlangt.** Der Merge-Zusammenhang ist über slice-362 übergeben. | slice-362 §1 |
| F-6 INFO | **Als Risiko geführt** in §6, mit Verweis auf slice-363. | Plan §6 |

## DoD

- **Entscheidung des Architects:** erfüllt. `SPEC-387` Nr. 9 b) (1) bis (3) legt den Feldpfad, die `ruleId` innerhalb,
  außerhalb und bei Doppel und den Bericht bei fremdem Stand fest, mit zwei Zeilen in der Historie. Keine ADR, die
  Begründung steht in §3; der Satz berührt weder Modulgrenze noch Abhängigkeit.
- **Code und Fälle:** erfüllt.
  - `rejected` vergleicht die ganze `ModelContentError`, ohne `ruleId` erwartet er keine.
  - Jede Zeile der Matrix hat einen Fall; die Code-Stellen der Liste in §3 sind im Diff. Für (3) gibt es drei Fälle
    (P0 bis P5, P6, P7). Die Fälle nennen `SPEC-387` Nr. 9 b), nicht die Anforderung im Text; die Bindung an
    [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) trägt der Plan.
  - X01, X03, X10, X25 und T05: X03 ist gleichwertig. `requestSubject` scheitert bei leerer `request` vor jedem
    Pflichtfeld an `F.request`, mit Code, Pfad und ohne `ruleId` wie das fehlende Feld. Ich habe es im Quelltext
    nachvollzogen.
  - `Fall → Ziel`: Der alte Fall „doppelte ruleId wird abgewiesen“ fehlt, das Ziel besteht und ist unter V-M8 rot. Die
    Umzugsbilanz ist `PASS`.
- **`make gates` grün:** belegt durch `gates2.log` und den gleichen Inhalts-Hash. Zu den Durchstichen: V-2.
- **Review:** erfüllt, `docs/reviews/2026-12-12-slice-360-review.md`.
- **Doku bei öffentlichem Vertrag:** erfüllt. `docs/user/autorisierung-einrichten.md` beschreibt (1) und (2) für
  `checkModel`. (3) betrifft allein die Entgegennahme und steht dort nicht; das ist zutreffend.
- **Closure-Notiz, Register, Risiken und Paarungen:** stehen noch aus und gehören zur Closure.
- **DoD gegen „Benannt statt gebaut“ und „Ausdrücklich NICHT“:** Keine Zeile der DoD sagt einen benannten Verstoß zu,
  keine meldet „je Verstoß“, keine ändert das Lastenheft, keine verlangt Fälle zur Auswertung. Jede benannte Stelle
  meldet im Code den Pfad, den die Liste als „heute“ nennt (`ModelPackageReader` Zeilen 35, 40, 136, 159;
  `ModelCaseReader` Zeilen 58, 160, 179, 195, 288). Ohne Befund, bis auf die Lücke in V-1.

## Entscheidungs-Konformität

- **[ADR-0044](../plan/adr/0044-vertrag-des-policy-ports.md):** Der Port reicht den Bericht des Compilers weiter. Der
  Diff ändert den Compiler-Leser in `blf-policy` und keinen Port-Typ. `TenantModelPolicy` ist unverändert und folgt (2)
  und (3) schon (V-M2, V-M5, V-M10).
- **[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell):** Kein Kriterium ändert sich. Die Abweisungen
  bleiben dieselben, nur ihr Pfad ist genauer.
- **`AGENTS.md` §3.8:** Die Stempel im Diff stammen vom Gate-Lauf; `make stempel-check` ist grün.

## Plan gegen Code

Jede Zeile der Tabelle in §3 hat ihre Änderung im Diff. Spec `1dc0c7bdf` und Plan `2df62183c` liegen vor dem Code
`b63fbf949`. Die Nacharbeit zu F-1 ändert die Spezifikation (`8caec7346`) und den Plan (`43a934ba7`) vor dem Fall
(`3480d071d`). Die Code-Änderungen sind genau die Liste „Code, der dem Satz folgt“. `requireObject` prüft jetzt
`field != null` statt `id != null`; das ist gleichwertig, weil `uuid` bei vorhandenem Feld eine Kennung liefert oder
scheitert. Abweichungen vom Plan habe ich nicht gefunden.

## Befunde

### V-1 — LOW: „doppeltes Objekt“ fehlt in der Übergabe (Klasse von F-2)

`ModelCaseReader` meldet ein doppeltes Objekt (gleiche `typeId` und `objectId` in `state.objects`) mit
`malformed(entry.path, "doppeltes Objekt")`, also am Eintrag `….state.objects[<Index>]`. `SPEC-384` Nr. 4 nennt diesen
Verstoß nicht. Nach (1) („ein Doppel nennt … das Feld, das die doppelte Kennung trägt“) wäre es
`….objects[<Index>].objectId`, gleich wie bei der doppelten Identität, für die §3 `identityId` übergibt. Liest man
`typeId` und `objectId` als Bedingung über zwei Felder, ist es der Eintrag. Das sind zwei Lesarten.

Weder §3 „Benannt statt gebaut“ noch das Ziel oder der Übernahme-Absatz von slice-362 nennen den Verstoß. Kein Fall
legt seinen Pfad fest. Das ist dieselbe Klasse wie F-2: **Übergabeliste „Benannt statt gebaut“ unvollständig.**

Wegen der Wiederholung habe ich die Klasse vollständig abgedeckt: jede Meldung in `ModelPackageReader`,
`ModelCaseReader` und `ModelRelations` gegen `SPEC-384` Nr. 3 und 4 und gegen (1). Außer dem doppelten Objekt fehlt
keine Stelle. Der doppelte Principal (`unique`, Eintrag) hat einen Schlüssel aus zwei Feldern (`issuer`,
`principalId`); der Eintrag folgt der Regel für Bedingungen über mehrere Felder. slice-362 führt ihn im Ziel. Ein
Wert, der zugleich konkret und unbestimmt ist, nennt den späteren Eintrag in `undetermined`, ebenfalls nach (1).

**Verlangt vor der Closure:** eine Zeile in §3 „Benannt statt gebaut“ (doppeltes Objekt, heute der Eintrag, nach (1)
`objectId` des späteren Eintrags oder der Eintrag, je nach Entscheidung in slice-362). Dazu der Verstoß im Ziel und im
Übernahme-Absatz von slice-362. Am Code ist nichts zu ändern.

### V-2 — INFO: Die DoD-Zeile zu den Durchstichen verlangt mehr als `SPEC-542`

Die DoD sagt: „ändert sich Hauptcode, fährt die Closure die drei Durchstiche“. Der Code-Diff liegt allein unter
`blf/core/blf-policy/`, also im Core. Nach `SPEC-542` Anm. 10 Nr. 9 ist mindestens ein Adapter umgestellt, und ein
Diff allein im Core fährt keine Durchstich-Targets. Die Spezifikation steht über dem Plan. Die Closure kann die
Durchstiche trotzdem fahren; schuldig ist sie sie nicht. Die Closure-Notiz nennt, welche der beiden Möglichkeiten sie
nimmt.

### V-3 — INFO: Belege der Mutationstabelle auf `b63fbf949`

Für die Zeilen X01 bis P07 der Mutationstabelle in §3 liegt im Belegverzeichnis kein Lauf mehr vor. `results.txt`
wurde vom Lauf zu P08 überschrieben. Das Review fuhr drei eigene Proben auf `30c6e6045`. Ich habe zehn Stellen der
Tabelle und die Gegenprobe zu F-1 selbst gefahren (V-M1 bis V-M10), alle rot. Eine Zeile, die damit falsch wäre, habe
ich nicht gefunden. Die Closure-Notiz zitiert als Beleg dieser Verifikation V-M1 bis V-M10, nicht das
Belegverzeichnis.

## Verdikt

**Die DoD ist bis zur Closure erfüllt.** Erfüllt sind beide Liefer-Punkte, `make gates` und das Review. F-1 ist
behoben und durch zwei eigene Gegenproben bestätigt. Jede Stelle, die §3 für gehalten erklärt und die ich mutiert habe,
wird rot. F-2 bis F-6 sind erledigt. Der Wortlaut von (1) und (3) präzisiert, ist widerspruchsfrei zu `SPEC-463`
Nr. 1 und 2 und deckt sich mit dem, was `PackageJson.parse` und `PackageEnvelope.read` vor dem Abgleich prüfen.

Den Slice blockiert keine Nacharbeit am Code. Offen für die Closure sind:

- V-1: das doppelte Objekt in §3 „Benannt statt gebaut“ und in slice-362 nachtragen;
- V-2: in der Closure-Notiz festhalten, ob die Durchstiche laufen; nach `SPEC-542` sind sie nicht geschuldet;
- V-3: als Beleg der Mutationen diese Verifikation zitieren;
- die Pflichten der Closure aus der DoD: Notiz mit Lerneintrag, Register, Ausgang der zwei Risiken aus §6 und
  Paarungen.

**Finding-Klassen dieses Laufs:** Übergabeliste „Benannt statt gebaut“ unvollständig (zweites Vorkommen nach F-2,
Klasse vollständig abgedeckt) · DoD-Zeile verlangt mehr als die Spezifikation · Beleg einer Tabelle nicht mehr im
Belegverzeichnis
