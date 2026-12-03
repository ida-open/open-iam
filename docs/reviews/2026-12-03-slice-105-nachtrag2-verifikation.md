# Verifikation slice-105, Nachtrag 2: Drift-Ereignisse, Lesefehler, bezifferte Fälle

**Rolle:** Verifier. **Lauf:** gleiche Maschine, anderer Kontext (frischer Kontext, Wegwerfkopie von `origin/main`,
Stand `219802b4`). **Datum:** 2026-12-03.

**Gegenstand:** der Commit `219802b4` „slice-105 Nachtrag 2“ (Spezifikation, Sicht, Anwenderdoku, Roadmap) gegen die
Funde N-1 bis N-11 aus `docs/reviews/2026-12-03-slice-105-zweitlesen2.md`. Bezug
[LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit). `slice-105` ist `done/` und
eingefroren, ihn bewertet dieser Bericht nicht. Nur der Diff der Korrektur zählt.

**Urteil: nicht bestätigt.** HIGH 0, MEDIUM 2 (V-1, V-2), LOW 3 (V-3 bis V-5), INFO 1.
N-1 bis N-8 und N-10 sind behoben; die Korrektur von N-1 und N-3 lässt je eine Lücke offen (V-1, V-2), die ein
Pflichtfall nicht abdeckt. Kein Produktcode im Diff, deshalb ist kein Beleg der drei Durchstich-Targets geschuldet
([ADR-0071](../../docs/plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a)).

## 1. Je Fund des Zweitlesens

| Fund | Stufe | Behoben | Beleg | Neue Lücke |
|---|---|---|---|---|
| N-1 | HIGH | ja | [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) g) nennt zwei Mengen; das „nie daneben“ entfällt; „beide nebeneinander“ gilt nur, wo [SPEC-450](../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 2 f) und g) (3) beide nennen; Keycloak-Anm. 6 („`DRIFT_REPORTED` und `DRIFT_DETECTED`“) ist dazu widerspruchsfrei; Sicht folgt | V-1 |
| N-2 | MEDIUM | ja | „für die Werte von `finding` unten“ statt „drei“; vier Werte aufgezählt; Anwenderdoku führt `ACCOUNT_REPLACED` | keine |
| N-3 | MEDIUM | teilweise | „je Abweichung“ ist definiert als Befund je Objekt und Attribut bzw. je Zuordnung; `PROV-E2E-006` nennt genau zwei je Ausprägung, herstellbar (ein Attribut, eine Zuordnung, ein verwaltetes Objekt) | V-2 |
| N-4 | MEDIUM | ja | [SPEC-450](../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 8, Orakel, Sicht und Anwenderdoku sagen dasselbe: Wiederholung offen; kein Satz „liest erneut“ mehr (grep über `spec/` und `docs/user/`) | keine |
| N-5 | MEDIUM | ja | Das Feld des Signals ist ausdrücklich nicht festgelegt (Lesart), das Orakel verlangt es nicht mehr | V-4 |
| N-6 | MEDIUM | ja | „bis ein Slice“ entfällt; in den hinzugefügten Zeilen von `spec/` steht weder Slice, Welle, Roadmap noch Kennung `LF-`; die Frage steht in der Roadmap mit Feld des Signals | keine |
| N-7 | LOW | ja | [SPEC-531](../../spec/specification.md#spec-531--driving-port-der-hintergrundarbeit-der-iam-module) Nr. 1 und Sicht: „Ziel mit seiner Abbildung“; „Paar“ heißt in Nr. 8, `PROV-E2E-006` und Sicht nur noch Identität und Ziel | keine |
| N-8 | LOW | ja | `PROV-E2E-016` führt den Principal ohne Berechtigung und ohne Identität mit `ACCESS_DENIED`, nicht `IDENTITY_CONTEXT_MISSING`; [SPEC-483](../../spec/specification.md#spec-483--port-der-provisionierungsaufträge) Nr. 6 f) nennt die Reihenfolge Bedingung vor Ausschluss (steht schon in [SPEC-119](../../spec/specification.md#spec-119--resilienz--provisionierungszustands--und-ausführungsgrenzen) Nr. 3 e)) | V-5 |
| N-9 | LOW | teilweise | `count` 2 bzw. 4 ist herstellbar (nicht verwaltetes Konto plus eine bzw. drei fremde Zuordnungen), „nennt“ ist ersetzt; „liest die Prüfung nicht“ hat weiter keinen Messweg | V-3 |
| N-10 | INFO | ja | [SPEC-138](../../spec/specification.md#spec-138--externe-kennung-abgleichsmerkmal-vorab-abgleich-und-verifikation) Nr. 6 „Konten, die sie liest“; Anwenderdoku mit Signal, `ACCOUNT_REPLACED` und „Konten oder Zuordnungen“ | keine |
| N-11 | INFO | nicht bewertet | Plan eingefroren, kein Befund am Nachtrag | keine |

## 2. Neue Funde

| ID | Stufe | Befund | Fundstelle |
|---|---|---|---|
| V-1 | MEDIUM | Das verschwundene Konto: [SPEC-123](../../spec/specification.md#spec-123--audit-ereignis) g) lässt beide Ereignisse nebeneinander entstehen, „soweit die Drift-Policy einen Auftrag zulässt“. [SPEC-450](../../spec/specification.md#spec-450--port-provisioningtarget-operationen-und-datentypen) Nr. 2 g) (3) bindet den Auftrag an den Sollzustand (`DISABLED` und `DELETED` kein Auftrag) und sonst an die Policy. Offen bleibt, ob bei `REPORT_ONLY` mit Sollzustand `ACTIVE` ein `DRIFT_DETECTED` neben `DRIFT_REPORTED` entsteht (bei `REPORT_ONLY` kein Auftrag; „je Abweichung in jeder Ausprägung“ spräche dafür, der Bedingungssatz dagegen) und ob bei `DISABLED`/`DELETED` eines entsteht (die Sicht sagt „ebenso, für das bei Sollzustand `DISABLED` oder `DELETED` kein Auftrag entsteht“, was „neben `DRIFT_DETECTED`“ mitliest). Kein Pflichtfall: `PROV-E2E-018` und Anm. 7 erfassen nur `DRIFT_REPORTED`, und kein Fall hat ein verschwundenes Konto mit Sollzustand `ACTIVE`. Zwei Umsetzungen schreiben verschiedenes Audit. | `spec/specification.md` `SPEC-123` g) „soweit die Drift-Policy einen Auftrag zulässt“; `spec/architecture.md` „ein verschwundenes verwaltetes Konto ebenso“ |
| V-2 | MEDIUM | Die Einheit „Abweichung“ („Befund je Objekt und Attribut der Abbildung bzw. je Zuordnung“) kennt den Zustand nicht: `SPEC-450` Nr. 2 f) und die Differenzen `ACTIVATE`, `DEACTIVATE` und `DELETE` sind weder Attribut noch Zuordnung. Ein im Ziel wieder aktiviertes gesperrtes Konto ohne weitere Abweichung hat nach dem Wortlaut null `DRIFT_DETECTED`; die Keycloak-Anm. 6 verlangt eines. Dasselbe gilt für ein verschwundenes Konto (Anlage). Die Zahl ist also nur für `PROV-E2E-006` und `SF-E2E-016` festgelegt. | `spec/specification.md` `SPEC-123` g) „Eine Abweichung ist ein Befund je Objekt und Attribut“ gegen Anm. 6 |
| V-3 | LOW | `PROV-E2E-007`: Der Aufbau trennt die fremde Gruppe als Zuordnung (gezählt) nicht von der als Objekt (nicht gezählt); sind es dieselbe Gruppe, liest man `count` als 3 oder 4. „Liest nicht“ ist durch `count` nicht gemessen, weil ein Objekt ohne Konto und Zuordnung auch gelesen nicht zählt. | `spec/specification.md` `PROV-E2E-007` „`count` zählt sie nicht mit“ |
| V-4 | LOW | Der Lesefehler hat nach der Lesart weder Feld noch Wiederholung: Ein dauerhafter Fehler ist im Betrieb unsichtbar ([LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz)). Das ist ehrlich offen gehalten und in der Roadmap als Frage getragen; die Spezifikation nennt dafür, anders als ihre übrigen Lesarten, kein Lastenheft-Kriterium. | `SPEC-450` Nr. 8 „Lesart der Spezifikation“ ohne Zeiger auf [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) |
| V-5 | LOW | „Bedingung vor Ausschluss der eigenen Person“ hat keinen Fall: Der Principal ohne Identität hat keine eigene Person, der Fall mit Identität erreicht die Bedingung. | `SPEC-483` Nr. 6 f) letzter Satz |
| INFO | INFO | Sicht: „prüft ein Ziel mit seiner Abbildung eines Mandanten“ bezieht den Genitiv auf die Abbildung. | `spec/architecture.md` Sequenz Drift-Prüfung, Prosa |

## 3. Querprüfungen

- Lastenheft unverändert (`git show --stat`, keine Zeile in `spec/lastenheft.md`).
- `spec/`: keine ADR-Kennung, keine `slice-`/`wave-`-Kennung, kein Hash und kein Planungsbezug in den hinzugefügten
  Zeilen; „Lesart der Spezifikation“ trägt keine `LF-`-Kennung.
- Sicht: Mermaid der Drift-Prüfung ohne Semikolon in Nachricht oder Notiz (Zeichen `;` in den Blöcken gesucht, kein
  Treffer); `alt`/`else`/`end` und `opt` balanciert gelesen; das `;` steht allein in der Prosa.
- Zellen: `SPEC-182` 4, `PROV-E2E-006`, `-007`, `-016`, `SF-E2E-016` je 3, Historie 2, Anwenderdoku-Zeile 3;
  `uniq -d` über die Kennungsspalten leer.
- `make docs-check-host` im Wegwerfbaum: 1167 Dateien, 0 Befunde (Zeilenlänge, Referenzen, Pins). Kein `make gates`.
- Roadmap: `LF-105-1` führt das Feld des Signals und die Wiederholung als Frage mit Trigger und Antwortstelle.

## 4. Grenze

Gelesen gegen den Wortlaut, nichts ausgeführt: Die Fälle `PROV-E2E-006`, `-007` und `-016` sind gegen die Tabelle
auf Herstellbarkeit gelesen, nicht gelaufen. Der Nachtrag liefert keinen Code.
