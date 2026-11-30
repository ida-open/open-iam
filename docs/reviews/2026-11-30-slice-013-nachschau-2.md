# Review-Report: slice-013-review-autorisierung-audit-mandanten — 2026-11-30, Nachschau 2

**Review-Art:** Spec-Review, ein Lauf für Ende-Regel 5 und Ende-Regel 7 des Leitfadens. Gegenstand sind allein NS-H-1
aus `2026-11-30-slice-013-nachschau.md` und die nach der Nachschau entstandenen Änderungen am Lastenheft samt den
Stellen, die sie ausführen. Kein volles Review.

**Gegenstand:** Arbeitskopie auf `ab8cdcd` (`main`), nicht festgeschriebene Änderungen und unversionierte Dateien.

**Skill:** `.harness/skills/reviewer.md` Version 4 @ `ab8cdcd`
**Modell:** claude-sonnet-5-5 · **Datum:** 2026-11-30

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

**Eingangs-Kontext:**

- Plan `slice-013-review-autorisierung-audit-mandanten` mit „Zweite Korrektur nach der Nachschau“
- Bericht der Nachschau; Entscheidungen des Nutzers zu NS-H-1 und NS-M-5, wie im Auftrag genannt
- Lastenheft: [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [`LH-FA-36`](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a),
  [`LH-FA-06`](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) und n), Glossar, Historie
- Spezifikation (`SPEC-123`, `SPEC-235` bis `SPEC-241`, `SPEC-300`, `SPEC-352`, `SPEC-442`, `SPEC-480` Nr. 5), die
  Pflichtfälle dazu, Sicht, ADRs und `docs/user/`, soweit sie die beiden Änderungen ausführen

## NS-H-1

**Behoben.** Lastenheft c) mit beiden Kriterien, `SPEC-236` Nr. 3 d) und Nr. 5, `SPEC-237` Nr. 4, `PSEUDO-E2E-014`,
[`ADR-0027`](../plan/adr/0027-pseudonymisierung-im-framework.md) und `docs/user/pseudonymisierung.md` verlangen für
denselben Fall dasselbe: Die Anlage gelingt, wo alle Instanzen den neuen Schlüssel lesen, und scheitert, wo er einer
entgegen der Voraussetzung fehlt, sobald er als aktiv erfasst ist.

Ohne Befund blieben dabei:

- **Zwei Pseudonyme für einen Klartext:** Suchschlüssel und Gleichheitsformen entstehen unter jedem lesbaren
  `MAC`-Schlüssel; Instanzen mit verschiedenen aktiven Schlüsseln, während der Einführung und im Fenster bis zur
  Erfassung teilen den früheren. Die verschiedene Form im Objektzustand eines stabilen Attributs ist zugesagt.
- **Suchschlüssel:** `REKEY_VAULT` entfernt allein die vernichteter Schlüssel (`SPEC-241` Nr. 2 b)).
- **Aussperrung:** Ein bloß eingeführter Schlüssel hält keine Instanz an; Rest siehe NS2-L-1.

Die Siegelung des Tresors ist davon nicht gedeckt, siehe NS2-H-1.

## Neue Findings

### HIGH

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS2-H-1 | HIGH | Instanzen dürfen während der Umstellung verschiedene Schlüssel als aktive führen, auch während des Laufs; eine Instanz mit dem früheren `VAULT`-Schlüssel siegelt neue Einträge unter ihm. Geprüft ist der aktive Schlüssel allein für die Instanz, die eine Gruppe ausführt; ein Eintrag, der hinter dem `cursor` oder nach `COMPLETED` so entsteht, wird nie neu gesiegelt, und nach der erlaubten Vernichtung scheitert seine Rückführung. | [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Boundary (Wechsel des Schlüssels, rückführbar; gleichzeitige Anlage), `SPEC-236` Nr. 3 d), `SPEC-241` Nr. 2 und Nr. 3 | `spec/specification.md` · „Instanzen, die danach verschiedene Schlüssel als“ und „Eine Gruppe läuft nur, wenn“; `spec/lastenheft.md` · „scheitert keine Rückführung“; `docs/user/pseudonymisierung.md` · „wenn alle Instanzen den neuen als aktiven führen“ | nein — erst ein Pflichtfall am Code | Lauf schließt ab, während der alte Schlüssel noch schreibt |

Versagen: A führt den neuen `VAULT`-Schlüssel V2 als aktiv, B noch V1. Der Lauf entsteht mit der Erfassung durch A. B
legt ein Objekt an, dessen Kennung vor dem `cursor` liegt; der Eintrag trägt `sealKeyId` V1. Der Lauf endet
`COMPLETED`, B wird umgestellt, der Betreiber vernichtet V1, genau nach der Anleitung. Die Rückführung des Objekts ist
`REIDENTIFICATION_NOT_POSSIBLE`, der Klartext verloren. Bei einem als kompromittiert erfassten V1 siegelt B weiter
unter ihm, solange sein Provider ihn als aktiv nennt, entgegen dem Orakel von `SEC-25` (b). `PSEUDO-E2E-009` läuft mit
einer Instanz, `PSEUDO-E2E-014` vernichtet allein einen `MAC`-Schlüssel.

### MEDIUM

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS2-M-1 | MEDIUM | Jeder Principal eines konfigurierten Ausstellers erzeugt ohne jede Berechtigung je Aufruf ein Ereignis in der einen Kette der Installation, mindestens 12 Monate aufbewahrt, ohne regulatorische Frist unbegrenzt. Wachstum und Stau am Kettenkopf, an dem auch Ereignisse der Initialisierung und der Aufbewahrung warten, haben weder Grenze noch Ausgang im Bedrohungsregister; `SPEC-300` Nr. 11 nennt allein geteilte Betriebsmittel. | [`LH-FA-36`](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a), [`MR-004`](../../harness/conventions/MR-004-bedrohungsregister.md) | `spec/specification.md` · „erfasst er das vor seiner Antwort über den Driving“ | nein | Bedrohung an einer Vertrauensgrenze ohne Ausgang |
| NS2-M-2 | MEDIUM | Das Lastenheft führt abschließend, welche Aufrufe eines Driving Ports ohne Mandantenkontext in Eingabe und Sicherheitskontext sind; die Erfassung der Abweisung steht nicht darunter. Spezifikation und Sicht führen dafür einen Driving Port ohne Sicherheitskontext, mit wahlfreiem Mandanten. | [`LH-FA-36`](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) a) | `spec/lastenheft.md` · „Ausgenommen vom Mandantenkontext in Eingabe und“; `spec/specification.md` · „`IssuerRejectionPort`, der keinen“ | nein | Abschließende Ausnahmeliste nicht nachgezogen |
| NS2-M-3 | MEDIUM | Ein Worker, der noch den früheren Schlüssel als aktiven führt, beendet jeden übernommenen Versuch mit Fehler; nach 8 Versuchen mit zusammen wenigen Minuten Backoff steht der Lauf in `QUARANTINED`, obwohl die zugelassene Umstellung den Fehler selbst behebt. Das Lastenheft unterbricht einen Lauf durch Fehler, die die Wiederholung nicht behebt; weder Anleitung noch Pflichtfall nennen den Ausgang. | [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) Rückführung, `SPEC-213` | `spec/specification.md` · „sonst endet der Versuch mit“ | nein | Erwarteter Zwischenzustand zählt als Fehlversuch |

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| NS2-L-1 | LOW | `SPEC-236` Nr. 5 hält Instanzen auch für einen nie aktivierten Schlüssel an, der ruht, widerrufen oder kompromittiert ist, und auch für die Gleichheitsauswahl; das Lastenheft nennt Anlagen und Änderungen ab der Erfassung als aktiv. | [`LH-FA-33`](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) c) | `spec/specification.md` · „fehlt einer Operation, die Formen oder“ | nein | Festlegung weiter als der Vertrag |
| NS2-L-2 | LOW | Nach dem Semikolon beginnt ein großgeschriebener Satz; der Absatz ist ungleich umbrochen. | Maintainability | `spec/lastenheft.md` · „bezieht das Framework über einen Port;“ | nein | Tippfehler |
| NS2-L-3 | LOW | „melden Sie ihn als Teilnehmer“ liest sich auf `IssuerRejectionPort` statt auf den Adapter. | Maintainability | `docs/user/komposition.md` · „melden Sie ihn als Teilnehmer“ | nein | Bezug mehrdeutig |

## Geprüft auf Verklemmung und Sperrwirkung des neuen Audit-Ereignisses

Ohne Befund blieben:

- Verklemmung: Die Erfassung hält allein den Kettenkopf der Installation; die einzige Transaktion mit zwei Köpfen
  sperrt erst den Mandanten, dann die Installation (`SPEC-123` e)).
- Nicht schreibbares Audit: Betroffen sind allein Aufrufe, die ohnehin abgewiesen werden (`PERSISTENCE_UNAVAILABLE`
  statt `ACCESS_DENIED`); berechtigte Aufrufe erreichen den Port nicht. `SEC-80` prüft beides.
- Fremde Ketten: kein Ereignis und kein Zugriff in der Kette des genannten Mandanten (`SEC-80`, `ISO-09`).
- Ungültige Tokens erzeugen kein Ereignis.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` — Decken-Regel der geänderten Stellen | geprüft, ohne Befund |
| `spec/specification.md` — `SPEC-123`, `SPEC-300`, `SPEC-352`, `SPEC-480` Nr. 5 zur Abweisung | geprüft, ohne Befund über NS2-M-1 und NS2-M-2 hinaus |
| `spec/architecture.md` — `ARC-055`, `ARC-056`, `ARC-061`, Driving Ports | geprüft, ohne Befund |
| `docs/plan/adr/` — 0022 (Abweisung am Aussteller), 0027 (Schlüsselwechsel), beide `Proposed` | geprüft, ohne Befund über NS2-H-1 hinaus |
| `docs/user/` — `pseudonymisierung`, `komposition`, `mandanten-verwalten`, `eigenen-adapter-schreiben` | geprüft, ohne Befund über NS2-H-1, NS2-M-3 und NS2-L-3 hinaus |
| `docs/plan/planning/` — Plan des Slice | gelesen, nicht geprüft |

**Grenzen:** Vom Lastenheft liegt kein Stand zum Zeitpunkt der Nachschau vor; abgegrenzt ist nach Auftrag, Plan und den
Zitaten der Nachschau. Die Korrekturen zu NS-M-1 bis NS-M-6 sind nicht geprüft, soweit sie nicht unter die beiden
Änderungen fallen; die Änderung an [`ADR-0029`](../plan/adr/0029-zulassung-von-rs256-trotz-tr-02102-1.md) ebenso.
Kein Netz, keine Container.

## Verdikt

**Merge-blockierend:** ja — NS-H-1 ist behoben, NS2-H-1 ist neu und offen. Nach Ende-Regel 7 wird allein NS2-H-1
behoben, danach gilt Ende-Regel 5. NS2-M-1 bis NS2-M-3 gehen in einen Slice in `open/`; LOW bleibt im Bericht.

**Übergabe:** Findings gehen an den Autor der Korrekturen; die Finding-Klassen in die Closure-Notiz des Slice. Der
Report ersetzt keine Verifikation.
