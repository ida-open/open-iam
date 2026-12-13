# Verifikation: slice-342 — 2026-12-13

**Gegenstand:** slice-342, Zweig `slice-342`, Stand `9207c77a1` auf der Basis `f667c39ad`. `main` steht auf der Basis.
Der Stand enthält die Nacharbeit zum Review (`b9e02ad2a`) und die Nachschau (`9207c77a1`).

**Prüfgrundlage:** DoD, §1, §3 und §4 des Plans;
[ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Proposed) Nr. 1 bis 6;
`SPEC-545` mit Anm. 12 in §7 der Spezifikation; `SPEC-121` Nr. 4; `SPEC-542` Anm. 10 Nr. 1;
[ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4; das Review von slice-342 mit F-1 bis F-7 und
seiner Nachschau.

**Modell:** claude-opus-5-5 · **Rolle:** Verifier

## Läufe (selbst gefahren)

Alle Läufe liefen im Arbeitsbaum des Zweigs auf `9207c77a1`, mit `systemd-run --user --scope -p MemoryMax`. Parallel
lief ein Gradle-Lauf von slice-363.

- **`make spec-abdeckung-selbsttest`** (4G): Exit 0, „PASS; 22 Beispiele, 45 Mutationen“. Jede Mutation der Liste ist
  rot und nennt ihr Beispiel.
- **`make spec-abdeckung`** (8G): Der Lauf fährt zuerst `make test`. Dabei wurden 46 von 48 Einheiten übernommen. Die
  Stichprobe `test-blf-archive-postgresql-jdk25` und `test-open-iam-connector-keycloak-jdk21` ist `PASS`. Danach endet
  das Werkzeug mit Exit 0: „12 Faelle mit Kennung, 674 Festlegungen ohne Nachweis, 0 Befunde“.
- **Byte-Gleichheit:** Nach diesem Lauf zeigt `git status` keinen Unterschied. Die Matrix aus frischem `make test`
  ist also byte-gleich mit der committeten. Ein zweiter Lauf von `tools/repo/spec-abdeckung.sh` schreibt Matrix und
  Fallliste byte-gleich mit dem ersten (`cmp`).
- **`make stempel-check`** (8G), ohne Docker: Exit 0, „Selbstprobe und Stempel gueltig“. Das Werkzeug nennt keine
  Integrations- oder Generator-Einheit ohne gültigen Stempel. Damit ist die Bedingung aus
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a) für diesen Stand erfüllt.
- **Eigene Mutationen (V-P):** Ich habe zehn Mutationen außerhalb der Liste über dieselben Beispiele laufen lassen.
  Dafür diente eine Kopie des Selbsttests im Scratchpad mit ersetzter Liste. Acht Mutationen sind rot:
  - `-jdk<z>` wird nicht abgeschnitten;
  - eine Zeile des Berichts ohne `ergebnis` bleibt ohne Abbruch;
  - ein Zeilenkommentar hält ein KDoc offen;
  - `@Disabled` an der Klasse wird übersehen;
  - der Link einer Verfeinerung fehlt;
  - der Hinweis „Klasse ohne Fall“ fehlt;
  - ein anderer Quellsatz bleibt ohne Hinweis;
  - Contract zählt nicht als innen.

  Zwei bleiben grün (V-2).
- **Gate-Nachweis:** `.harness/state/gates-passed.diffsha` ist `6cae5287…`. Diesen Hash liefert
  `tools/harness/working-tree-hash.sh` in einem Wegwerf-Arbeitsbaum auf `b9e02ad2a`; der Arbeitsbaum ist entfernt.
  Damit lief `make gates` grün über genau dem Inhalt von `b9e02ad2a`. Von dort bis `9207c77a1` ändert sich allein
  `docs/reviews/2026-12-13-slice-342-review.md`. Für diese Datei fährt die Abgabe dieses Berichts
  `make docs-check-host`.
- **Herkunft gegen Bestand:** Jedes Projekt mit `src/test` hat eine Zeile in `build/stempel/abdeckung/herkunft`.
  Ausgenommen sind die zwei Verbraucher-Beispiele der Testkits und `tools/repo/solid/fixtures/beispiel`, wie es der
  Kontext der ADR nennt.

Nicht gefahren habe ich `make gates`, die E2E-Targets und `make integration-test`. Die E2E-Targets gehören der
Closure (V-3).

## Nachschau der Review-Befunde

Das Review nennt F-1 bis F-7, und die Nachschau hat alle geschlossen. Was ihre Korrekturen am Werkzeug zusagen, halten
die Mutationen der Liste. Rot sind `ohne-nachweis-ohne-kriterium` (F-1), `katalog-immer-gueltig` und
`lh-in-tabelle-als-katalog` (F-2), `fallname-als-klasse` und `schlusszeile-verworfen` (F-3) sowie
`quellenliste-ohne-exit-2` (F-7). F-4 und F-5 stehen im Text von ADR und Spezifikation. F-6 steht in der
Sensor-Beschreibung.

## DoD

- **ADR, Spezifikation, Index:** erfüllt bis auf die Annahme der ADR. Sie ist offene Bedingung der Closure, kein Befund
  gegen die Umsetzung.
  - [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) beantwortet a) bis f). Die
    Zahl der verglichenen Wege ist 6, 4, 5, 4, 4 und 3. Die Fitness Function steht in der Tabelle der ADR.
  - Für e) (Bestand) und f) (Urteil im Review) gibt es keine maschinelle Fitness Function. f) nennt das ausdrücklich
    als Grenze. Das ist kein Befund, weil beides Ablaufentscheidungen ohne Architektur-Wirkung sind.
  - Die Spezifikation trägt `SPEC-545` in der Tabelle von §7 und Anm. 12 mit Nr. 1 bis 6. Die Historie hat zwei
    Zeilen. Weder Anm. 12 noch die Historienzeilen nennen eine ADR, einen Slice oder eine Welle.
  - Der ADR-Index hat Zeile 116, Status `Proposed`.
- **Erzeuger und Selbsttest:** erfüllt.
  - Die Skripte sind `tools/repo/spec-abdeckung.sh`, `tools/repo/spec-abdeckung-selbsttest.sh` und
    `tools/repo/spec-abdeckung/beispiele.sh`.
  - `repo.mk` Zeilen 188 bis 197: `spec-abdeckung: | test` und `GATE_CHECKS += spec-abdeckung-selbsttest`.
  - `harness/README.md` §Sensors hat zwei Zeilen: den Selbsttest als Gate und `make spec-abdeckung` unter den
    Werkzeugen. Die Beschreibung liegt in `harness/sensors/spec-abdeckung.md`.
  - Jede Mutation der festen Liste ist rot (Lauf oben). Zwei eigene Mutationen bleiben grün (V-2).
- **Probe und erste Matrix:** erfüllt.
  - Unit: `SecretValueTest` in `blf-api`, mit Tag an der Klasse und an vier Fällen.
  - Integration: `PostgresCounterStoreIntegrationTest` in `blf-persistence-postgresql`, mit Tag an der Klasse und
    Annotationen zwischen KDoc und Deklaration.
  - E2E: `MultiRelationPathDurchstichTest` in `referenzanwendung/src/durchstich`, mit drei Tags an einem Fall.
  - Keine Probe liegt in `blf-policy` oder `blf-security`.
  - Die Tags habe ich gegen die Stellen gelesen. `SPEC-441` Nr. 3 ist „Mandantensatz, Sperren und Zähler“.
    `SPEC-460` Nr. 3 c) nennt „Nachweis: REG-E2E-016“. `REG-E2E-016` steht in der ersten Spalte der Tabelle von
    `SPEC-466`. `SPEC-095` f) ist der Port `SecretProvider`.
  - Die Matrix `docs/developer/spec-abdeckung.md` liegt mit Commit vor. Sie hat die fünf Blöcke nach Nr. 2 c) und
    unter *Befunde* den Eintrag „Keine.“
- **`make gates` grün:** belegt für den Inhalt von `b9e02ad2a` (Gate-Nachweis oben). Der Rest bis zum Kopf ist das
  Review-Dokument.
- **Review-Report:** erfüllt, `docs/reviews/2026-12-13-slice-342-review.md` mit Nachschau.
- **Doku bei öffentlichem Vertrag:** erfüllt. `docs/developer/bauen-und-testen.md` hat zwei Zeilen in der Tabelle der
  Targets und den Abschnitt „Festlegungen am Testfall“.
- **Closure-Notiz, Register, Risiken, Paarungen:** stehen aus und gehören zur Closure.
- **DoD gegen „Ausdrücklich NICHT“:** Keine Zeile der DoD sagt zu, was §1 ausschließt: keine neuen Fälle, kein
  Nachtaggen über die Probe hinaus, keinen strengen Modus, keinen Umbau von `stempel.sh` und kein Ergebnis für
  Integration und E2E. Der Diff hält sich ebenfalls daran: `tools/repo/stempel.sh` ist unverändert, und
  `tools/repo/umzugsbilanz.sh` ändert allein einen Kommentar. Ohne Befund.

## Entscheidungs-Konformität (ADR-0111, SPEC-545 Anm. 12)

- **Tag-Form (Nr. 1):**
  - Den Tag erkennt `kdoc()` am Anfang der Zeile nach `/**` bzw. `*` (`spec-abdeckung.sh` Zeilen 171 bis 189).
  - Das Kriterium gilt allein nach `LH-FA-<NN>` (Zeile 184). Der Rest der Zeile ist Freitext.
  - Die Klasse gilt für jeden ihrer Fälle, mit Vereinigung (`sammeln`, Zeilen 293 bis 306).
  - Eine Kennung im Zeilen- oder Blockkommentar zählt nicht. Das halten die Mutationen `spec-mitten-in-der-zeile` und
    `blockkommentar-als-kdoc`.
- **Ergebnisquelle (Nr. 2 / ADR Nr. 3):**
  - Unit liest das Ergebnis aus `build/stempel/abdeckung/herkunft` (Zeile 65), je Projekt ohne `-jdk<z>`.
  - Contract liest `ruleId` und `ergebnis` je Modul aus `build/reports/contract-test/<modul>/contract-test.json`. Die
    Module stehen in `build/reports/contract-test/herkunft` (Zeilen 68 bis 87).
  - Integration und E2E bekommen `nicht bewertet`. `@Disabled` ergibt `nicht gelaufen`.
  - Keine Ablage neben dem Stempel.
- **Exit 0/1/2 (Nr. 4):**
  - Exit 2 entsteht über `die`, bevor eine Ausgabe geschrieben ist. Fallliste und Matrix entstehen erst mit `mv`
    (Zeilen 431 und 432). Damit geht Exit 2 vor Exit 1.
  - Exit 1 allein bei Befunden (Zeile 442). Festlegungen ohne Nachweis ändern den Exit nicht (Lauf oben: 674, Exit 0).
- **Selbsttest in `GATE_CHECKS`:** `repo.mk` Zeile 197. Der Selbsttest braucht weder Docker, Netz noch Gradle und
  trägt keinen Stempel. Er liest allein gestellte Bäume und `tools/repo/umzugsbilanz.sh` als Programm der Erkennung.
- **Werkzeuge:** Jedes Werkzeug, das die Skripte rufen, steht im Inventar. `xargs` ist für `spec-abdeckung.sh`
  nachgetragen.
- **Matrix byte-gleich reproduzierbar:** belegt (Lauf oben).
- **Sensor-Zeile und Sensor-Doku gegen das Skript:**
  - Die Zeile in `harness/README.md` nennt keine Zahl aus dem Bestand.
  - Die Abschnitte der Sensor-Beschreibung stimmen mit dem Skript überein: Tag, Art und Ergebnis, Matrix, Grenze
    Nr. 1 bis 5, Exit-Tabelle und Beispiele. Das umfasst Freitext des Falls bei doppelter Kennung, `@Disabled` an der
    Klasse, Hinweise und den Block *Festlegungen eines Werkzeugs* aus der ersten Tabelle nach `## 7.`.
- **Folge-Slice:** `docs/plan/planning/open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md` liegt in
  `open/`.
  - §4 nennt als Start: slice-342 in `done/`, die ADR `Accepted`, Werkzeug und Selbsttest auf `main`, kein
    konkurrierender Slice im selben Modul.
  - §4 nennt zwei Rückführungen.
  - wave-011 führt ihn in Zeile 103.

## Plan gegen Code

Jede Zeile der Tabelle in §3 hat ihre Änderung im Diff. Dazu gehören die Probe mit genau den genannten Tags und die
Stempel aus `make gates`. Die Nacharbeit F-1 bis F-7 steht in §3. Eine Abweichung gibt es (V-4).

## Befunde

### V-1 — LOW: „genau einmal in Tabelle oder Block“ stimmt nicht mit dem Block *Allein außerhalb von `make test`*

`spec/specification.md` Zeile 8752 sagt: „Jede Festlegung steht damit genau einmal in Tabelle oder Block.“ Derselbe
Absatz definiert *Allein außerhalb von `make test`* als Festlegungen, die allein Integration oder E2E nennen. Diese
Festlegungen haben einen Fall und stehen deshalb auch in der Tabelle. In der committeten Matrix stehen so
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung), `REG-E2E-016`,
`SPEC-441` und `SPEC-460` zweimal: in der Tabelle und im Block.

Der Code folgt der Definition des Blocks und hat damit recht. Die Sensor-Beschreibung (Zeile 66) sagt es genau: „in der
Tabelle, unter *Ohne Nachweis* oder unter *Festlegungen eines Werkzeugs*“. Ungenau ist allein die Spezifikation. Weil
die ADR noch `Proposed` ist, kostet die Korrektur einen Satz in Anm. 12 Nr. 3 b), etwa in der Fassung der
Sensor-Beschreibung. Das Ergebnis ist ein Befund an der Spezifikation, nicht am Code, und blockiert nicht.

### V-2 — LOW: zwei Zweige ohne Beispiel; Klasse „Zweig von Exit 2 ohne eigenes Beispiel“

Zwei eigene Mutationen machen kein Beispiel rot:

- `bericht-ohne-eintrag`: Ohne `END { if (n == 0 && NR > 0) exit 3 }` (`spec-abdeckung.sh` Zeile 85) bleibt ein
  Bericht mit Kopf und ohne Eintrag lesbar. Er liefert dann Exit 0 statt Exit 2.
- `pipe-nicht-escaped`: `zelle()` (Zeile 381) maskiert `|` in Datei, Klasse und Fall der Blöcke *Getaggt, nicht
  bestanden* und *Befunde*. Ohne die Maskierung bleibt jedes Beispiel grün.

Anm. 12 Nr. 5 verlangt ein Beispiel je Grund für Exit 2, nicht je Zweig. Den Grund „unlesbarer Bericht“ belegen
`bericht_fremder_kopf` und `bericht_ohne_ergebnis`. Die Spezifikation ist also erfüllt. Die Nachschau des Reviews hat
dieselbe Klasse schon als INFO genannt: Die übrigen `|| die` hält kein Beispiel einzeln. Hier taucht sie zum zweiten
Mal auf. Deshalb benenne ich die Klasse: **ein Zweig von Exit 2 oder der Ausgabe, den kein Beispiel einzeln hält**.

Verlangt ist ihre vollständige Abdeckung, nicht eine Einzelkorrektur. Jeder Abbruch im `awk` des Berichts und die
Maskierung bekommen je ein Beispiel und je eine Mutation in der Liste. Das kann an der Closure oder in
[slice-410](../plan/planning/open/slice-410-bestand-der-testkommentare-in-tag-form-bringen.md) geschehen. Die
Matrix des Bestands trifft keiner der beiden Zweige. Deshalb blockiert V-2 nicht.

### V-3 — Läufe an der Closure

Der Diff ändert `referenzanwendung/src/durchstich/` mit einem KDoc in `MultiRelationPathDurchstichTest`. Damit greift
ein Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die E2E-Targets nach `make help` fahren deshalb einmal an der Closure, auf
dem Stand, der nach `main` geht ([ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 b)). Die
Integrationsstempel sind gültig (`make stempel-check` oben). `make stempel-check` läuft an der Closure noch einmal.

### V-4 — LOW: §3 sagt „erst dann beginnt der Code“, der Code entstand vor der Annahme

Plan §3 „Entscheidung“, Zeile 233: „Nach der Annahme schreibt der Architect den `SPEC`-Eintrag in §7; erst dann
beginnt der Code.“ Der Ablauf war anders: Anm. 12 und Code entstanden mit der ADR im Zustand `Proposed`.
`Schärft:` der ADR sagt jetzt „gilt mit ihrer Annahme“, und der Auftrag macht die Annahme zur Bedingung der Closure.
Die Reihenfolge ist also bewusst geändert, aber der Plan hält die Änderung nicht fest.

Folge: Ändert der Mensch bei der Annahme Nr. 1 bis 4, muss das Werkzeug nachgezogen werden. Die Closure-Notiz oder
§3 nennt die geänderte Reihenfolge und ihren Grund. Das blockiert nicht.

## Verdikt

**Die DoD ist bis zur Closure erfüllt; kein Befund verlangt Nacharbeit am Code.** Erfüllt sind:

- der Liefer-Punkt Erzeuger und Selbsttest;
- die Probe mit der ersten Matrix;
- `make gates`;
- das Review;
- die Doku.

Anm. 12 und die ADR sind im Code eingehalten: Tag-Form, Ergebnisquelle, Exit 0/1/2, Selbsttest in `GATE_CHECKS` und
eine byte-gleich reproduzierbare Matrix. Selbst gefahren habe ich den Selbsttest, das Werkzeug nach frischem
`make test` und `make stempel-check`.

Offen für die Closure:

- **Annahme der ADR durch den Menschen.** Sie ist die Bedingung von DoD-Punkt 1 und von §5.
- V-3: die E2E-Targets auf dem Stand für `main`, danach erneut `make stempel-check`.
- V-1: einen Satz in Anm. 12 Nr. 3 b) berichtigen, solange die ADR `Proposed` ist.
- V-4: die geänderte Reihenfolge festhalten.
- V-2: die Klasse vollständig abdecken, an der Closure oder in slice-410.
- Die Pflichten der Closure aus der DoD: Notiz, Register, Ausgang der drei Risiken aus §6 und Paarungen.
