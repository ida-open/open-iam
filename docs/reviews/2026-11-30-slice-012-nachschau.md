# Review-Report: slice-012-review-objektmodell-prozesse — 2026-11-30, Nachschau

**Review-Art:** Spec-Review, Nachschau nach Ende-Regel 4 des Leitfadens. Sie prüft allein, ob die HIGH und MEDIUM der
Berichte `2026-11-30-slice-012.md` und `2026-11-30-slice-012-folgelauf.md` sowie I-1 behoben sind und ob die im Slice
geänderten Stellen Neues brechen. Kein zweites volles Review.

**Gegenstand:** der nicht festgeschriebene Arbeitsbaum über `a6f6175` auf `main` (`git diff`: `spec/`, ADRs,
`docs/user/`, Slice, Welle, Leitfaden).

**Skill:** `.harness/skills/reviewer.md` Version 4 (Arbeitsbaum über `a6f6175`)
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

- `slice-012-review-objektmodell-prozesse` (Plan, §3 mit den Entscheidungen des Nutzers) und beide Berichte
- Entscheidungen des Nutzers: H-1 erwartete Ereignisse vormerken; H-4 abgelaufener Freigeberschlüssel wird abgewiesen;
  M-9 Zustellung im Prozess ohne Messaging-Adapter; M-10 „ohne Netzwerk“ gilt für den Kern; M-11 Stufe „Prüfung“
  gestrichen; I-1 der Fristablauf betrifft nie die Neuberechnung; F2-H-1 Pflichtfeld in einer Typerweiterung wird
  abgewiesen; vierte Prüffrage allein für Zusagen des Lastenhefts
- Der Diff samt den Abschnitten, auf die die neue Mechanik wirkt (`SPEC-041`, `SPEC-386`, `SPEC-402`, `SPEC-428`,
  `SPEC-429`, `SPEC-442`, `SPEC-446`, `SPEC-462`, `SPEC-486`, `SPEC-492`)
- ADRs im Diff (alle `Proposed`), darunter
  [`ADR-0046`](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [`ADR-0050`](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [`ADR-0055`](../plan/adr/0055-messaging-port-ohne-produktvorgabe.md),
  [`ADR-0061`](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)
- `AGENTS.md` (Hard Rules)

---

## Stand der früheren Findings

| Finding | Stand |
|---|---|
| H-1, H-2, H-3, H-4, H-5, F2-H-1 | behoben |
| M-1, M-2, M-3, M-4, M-5, M-6, M-7, M-8, M-9, M-10, M-11 | behoben |
| F2-M-1 bis F2-M-16 (Prüffall nachgetragen) | behoben |
| F2-M-17, F2-M-18 (Sicht) | behoben |
| I-1 | behoben |

Offen ist keines. Was die Korrekturen zu H-1, M-6 und M-9 neu aufwerfen, steht unten als eigenes Finding.

## Findings

Pfad-Kürzel: S = `spec/specification.md`, L = `spec/lastenheft.md`. Das Zitat ist der Anker. „Gate: nein“ heißt: kein
vorhandener Lauf bestätigt den Befund.

### HIGH

Keine.

### MEDIUM

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | MEDIUM | `sentAt` setzt die Instanz, die zustellt, nach ihren eigenen Verbrauchern. **Szenario:** Bei rollierendem Update meldet die neue Instanz einen Verbraucher an; die alte schließt danach die Zustellung einer Zeile ab, und er erhält sie nie. Das Lastenheft nimmt allein aus, was vor der Anmeldung abgeschlossen war; die Voraussetzung gleicher Verbraucher steht allein in der Spezifikation, weder im Lastenheft noch in `docs/user/komposition.md`. Entscheidung: Voraussetzung ins Zielbild oder Zusage halten. | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | L · „dessen Zustellung abgeschlossen war, bevor er angemeldet wurde“; S · „Mehrere Instanzen einer Komposition melden dieselben Verbraucher an“ | Gate: nein; `E2E-041` prüft eine Instanz | Zustellstand installationsweit aus der Sicht einer Instanz |
| N-2 | MEDIUM | `EVENT_DELIVERY` nimmt alle Zeilen ohne `sentAt`, nicht allein eigene. **Szenario:** In einer Installation mit Broker initialisiert ein Prozess ohne Messaging-Adapter (fehlende Konfiguration, Wartungslauf); er stellt den Rückstand im Prozess zu und setzt `sentAt`. Prozessauslöser und Verbraucher am Broker erhalten diese Ereignisse nie; die Initialisierung erkennt es nicht, und keine Stelle nennt die Folge. Nicht HIGH: `SPEC-429` Nr. 1 verlangt für alle Prozesse denselben Broker. Entscheidung: benannte Grenze oder Verhinderung. | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | S · „ohne Messaging-Adapter Zeilen der Outbox ohne `sentAt` (SPEC-492)“ | Gate: nein | Zustellstand installationsweit aus der Sicht einer Instanz |
| N-3 | MEDIUM | Eine dauerhaft scheiternde Zustellung „kann spätere aufhalten“, ohne Eingrenzung auf denselben Verbraucher und ohne Metrik oder Logeintrag. **Szenario:** Ein Verbraucher der Anwendung liefert dauerhaft `RETRY`; eine Umsetzung hält damit auch wartende Instanzen auf, die nach Fristablauf `FAILED` werden, und die Outbox wächst unbemerkt. Mit Broker hat die Rolle `process` ein eigenes Abonnement. Entscheidung: Reichweite des Aufhaltens und Signal. | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), [`LH-FA-11`](../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) | S · „Höchstzahl; nichts wird verworfen. Eine dauerhaft scheiternde Zustellung kann spätere aufhalten.“ | Gate: nein | Rückstau ohne Eingrenzung und Signal |
| N-4 | MEDIUM | `PROCESS_CLEANUP` hat weder Zeitpunkt oder Abstand noch Gruppengröße noch Regel für gesperrte Mandanten, und `SPEC-428` nimmt ihn nicht ausdrücklich auf. **Szenario:** Eine Umsetzung führt die Arbeit am Port, ruft sie aber nie; erwartete Ereignisse samt Urhebern wachsen ohne Grenze, und `REG-E2E-015` besteht. Entscheidung: wann und wo der Worker entfernt. | [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | S · „Abgelaufene Einträge entfernt `PROCESS_CLEANUP` (SPEC-486).“ | Gate: nein | Aufräumen ohne Auslöser |
| N-5 | MEDIUM | Widerspruch der Sperrordnung: `SPEC-462` Nr. 6 d) sperrt die `correlationId` „zuerst“, `SPEC-386` Nr. 6 verlangt den Rechtezähler als erste Anweisung und führt eine Sperrreihenfolge ohne die `correlationId`. **Szenario:** Die Mutation, die ohne Adapter die Instanz anlegt, hält den Zähler schon, die Verarbeitung eines Ereignisses nimmt zuerst die `correlationId`; mit einer wartenden Erhöhung des Zählers entsteht ein Deadlock, der nach erschöpften Wiederholungen als `PERSISTENCE_UNAVAILABLE` endet. Entscheidung: Platz der Sperre in der Reihenfolge. | `SPEC-386` Nr. 6 | S · „sperren in ihrer Transaktion zuerst die“; S · „sperrt den Zähler als erste Anweisung“ | Gate: nein | Zwei Sperren je „zuerst“ |
| N-6 | MEDIUM | Die neue Grenze „nahezu gleichzeitig“ ist unbestimmt, gilt auch bei gleichen Uhren und ist schwächer als die Regel der Spezifikation (es zählt, was nicht vor dem auslösenden entstand). **Szenario:** Eine Änderung unmittelbar nach „Objekt angelegt“, der Fall aus H-1, darf nach dem Lastenheft ausbleiben, und kein Fall misst die Spanne. Die Entscheidung H-1 trägt diese Abschwächung nicht ausdrücklich. Entscheidung: bestätigen oder auf abweichende Uhren begrenzen. | [`LH-FA-04`](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse), [`LH-FA-11`](../../spec/lastenheft.md#lh-fa-11--fachliche-parität-zwischen-kompositionen) | L · „Ereignis zählt, das nahezu gleichzeitig mit dem auslösenden“ | Gate: nein | Unbestimmte Grenze schwächt Zusage |
| N-7 | MEDIUM | Das Lastenheft sagt neu und enger zu, dass eine Korrelationskennung eine UUID ist und sonst abgewiesen wird. Die Entscheidungen des Nutzers nennen M-6 nicht, und §1 des Slice schließt neue Zusagen aus. **Szenario:** Ein Aufrufer mit eigenem Kennungsformat wird an jedem Driving Port abgewiesen, ohne dass der Auftraggeber das entschieden hat. Entscheidung: Zusage bestätigen. | [`LH-FA-08`](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) | L · „Die Korrelationskennung, die ein Aufrufer mitgibt, ist eine UUID“ | Gate: nein | Neue Zusage ohne Entscheidung |

### LOW

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-8 | LOW | `SPEC-041` h) zählt `transition` als `RECEIVED` oder `ACTIVATED` auf, i) führt `LOADED` ein; `SPEC-123` verweist für `ruleApproval` allein auf h). | `SPEC-041` | S · „`ruleApproval { transition: RECEIVED \| ACTIVATED, version, digest, author?, approver? }`“ | Gate: nein | Aufzählung nicht nachgezogen |
| N-9 | LOW | Ohne Prozess-Adapter ruft der Worker in `blf-process` `ProcessStepPort` nicht mehr (`SPEC-279`), die Ausnahme dafür steht noch in `SPEC-454` Nr. 9, `ARCH-NEG-20` und [`ADR-0021`](../plan/adr/0021-workflow-engine.md). | [`ADR-0021`](../plan/adr/0021-workflow-engine.md) | S · „außer den Paketen `adapter.driving` von `blf-process` und eines Prozess-Adapters“ | Gate: nein | Ausnahme ohne Nutzer |
| N-10 | LOW | §3 des Slice führt die geänderten Dateien `.harness/skills/reviewer.md` und die Welle-Datei nicht. | `v7.0.0` · `regelwerk/modul-09-implementierung.md` §Minimal Agent Workflow | `slice-012-review-objektmodell-prozesse` · „allein Stellen mit HIGH oder MEDIUM“ | Gate: nein | Plan führt Änderung nicht |

### INFO

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-11 | INFO | Das Audit beim Laden entsteht je abgewiesenem Vorgang ohne Obergrenze, auch für lesende Aufrufe. [`ADR-0050`](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) nennt diese Folge. | [`ADR-0050`](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md) | S · „entsteht je abgewiesenem Vorgang `RULE_PACKAGE_CHANGE`“ | nein | Benannte Folge |
| N-12 | INFO | Die Neuberechnung wird erst nach Ablauf der Frist nachgeholt (Voreinstellung 30 Tage); bis dahin bleibt nach einem Verlust im Broker ein am alten Wert hängendes Recht. Das entspricht der Entscheidung I-1, die keine Dauer zusagt. | [`LH-FA-03`](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | S · „Die Aufgaben der Neuberechnung entstehen nach Ablauf der Frist“ | nein | Benannte Folge |

## Befunde außerhalb des Gebiets

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| X-1 | LOW | `SPEC-118` verlangt weiter IAM-Funktionen der Basiskomposition „ohne Netzwerk“; nach der Entscheidung M-10 gilt das allein für den Kern, und der mitgelieferte Adapter braucht eine Datenbank. Zuständig: `slice-017` (Abschnitt ohne Zuordnung in `SPEC-280`). | [`LH-FA-10`](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | S · „in dem IAM-Funktionen in einer Anwendung ohne Netzwerk“ | nein | Alte Aussage nicht nachgezogen |

## Zusagen des Lastenhefts über die Entscheidungen hinaus

| Stelle | Bewertung |
|---|---|
| Warten auf ein Ereignis, Grenze „nahezu gleichzeitig“ | schwächer, N-6 |
| Korrelationskennung als UUID | neu und enger, N-7 |
| Verbraucher bei gebundenem Messaging-Adapter lässt die Initialisierung scheitern | neu, folgt aus M-9; kein Finding |
| Pflichtfeld, Prüfstufe, „ohne Netzwerk“, Fristablauf (§1, LH-QA-Texte eingeschlossen) | wie entschieden |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md`, geänderte Stellen | geprüft; Decken-Regel ohne Befund; über N-1, N-6, N-7 hinaus ohne Befund |
| `spec/specification.md`, Vormerken erwarteter Ereignisse | geprüft: doppelte Zustellung wirkt je `eventId` einmal; über N-4, N-5 hinaus ohne Befund |
| `spec/specification.md`, Nachholen der Neuberechnung | geprüft: Eintrag, Fälligkeit, Zusammenfassen mit dem Consumer; ohne Befund über N-12 hinaus |
| `spec/specification.md`, Zustellung im Prozess | geprüft; über N-1 bis N-3 hinaus ohne Befund |
| `spec/specification.md`, Audit beim Laden und Ablauf der Schlüssel | geprüft; über N-8 und N-11 hinaus ohne Befund |
| `spec/specification.md`, neue Ports, Snapshot, Sammlung, Fehlercodes, Pflichtfälle | geprüft, ohne Befund über N-9 hinaus |
| `spec/architecture.md` | geprüft, ohne Befund |
| `docs/plan/adr/`, geänderte Stellen | geprüft: alle `Proposed`; über N-9 hinaus ohne Befund |
| `docs/user/`, geänderte Stellen | geprüft, ohne Befund über N-1 hinaus |
| `.harness/skills/reviewer.md`, Welle-Datei | geprüft: vierte Prüffrage wie entschieden; über N-10 hinaus ohne Befund |

## Grenzen des Laufs

- Geprüft sind der Diff und die Abschnitte aus dem Eingangs-Kontext; unveränderte Stellen nur, soweit eine Korrektur auf
  sie wirkt.
- Mermaid ist als Text gelesen. Kein Verhalten eines Fremdsystems ist nachgemessen; kein Netz, keine Container.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 7 |
| LOW | 4 (davon 1 außerhalb des Gebiets) |
| INFO | 2 |

**Finding-Klassen dieses Laufs:** Zustellstand installationsweit aus der Sicht einer Instanz (N-1, N-2) · Rückstau ohne
Eingrenzung und Signal · Aufräumen ohne Auslöser · Zwei Sperren je „zuerst“ · Unbestimmte Grenze schwächt Zusage · Neue
Zusage ohne Entscheidung

## Verdikt

**Merge-blockierend:** ja, wegen der MEDIUM: Alle früheren HIGH und MEDIUM sowie I-1 sind behoben, ein HIGH ist nicht
offen, eine letzte Nachschau nach Ende-Regel 5 ist nicht verlangt. N-1 bis N-7 sind nach Ende-Regel 3 zu beheben oder
begründet zu verschieben.

**Entscheidung des Nutzers nötig:** N-6, N-7; N-1 und N-2, soweit die Antwort eine Voraussetzung oder Grenze im
Lastenheft ist.

**Übergabe:** Findings gehen an den Autor der Korrekturen; die Finding-Klassen in die Closure-Notiz des Slice. Der
Report ersetzt keine Verifikation.
