# Verifikation slice-076: Zustandsmaschinen, Abläufe, Telemetrie in der Sicht — 2026-12-02

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen die DoD (§2), den Plan (§3, §6)
und die Spezifikation, nicht gegen den Diff; den Diff hat das Review getan.

**Gegenstand:** `slice-076-sicht-zustandsmaschinen-verlinkung-ablaeufe-telemetrie` (`in-progress/`). Bau durch w1:
Abgleich `185562d`, Folge-Slices `2160725`, Diagramme `dd5c741`, `e9ebafe`, `ec7e737`, `9651c94`, `427a5d0`,
`6cc5297`, Nachzug nach dem Review `005a96a` (Sicht), `ed20132` und `aebc5e9` (Plan). Geprüft auf `origin/main`
`18ebb30` im Arbeitsbaum `verif-076`. Eine Implementer-Datei liegt nicht vor; die Behauptung sind die DoD, die
Commit-Folge und die Commit-Texte. §7 des Plans steht auf „offen bis zur Closure“.

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-02 · Rechner open-iam-w2.

**Vorbehalt:** Gebaut hat `slice-076` die Maschine w1, reviewt hat w3 (`2026-12-02-slice-076.md`). w2 war an Plan,
Bau und Review nicht beteiligt; w2 ist als Nehmer von `slice-077` (Verlinkung der Kennungen) betroffen. Das ist hier
kein Bewertungsmaßstab: Die Verlinkung ist Ausschluss aus `slice-076` und wurde nicht verlangt.

**Eingang:**

- Plan §1 bis §3, §6, §7; die vier Geber `slice-024` bis `slice-027` in `done/` samt Berichten
  `2026-12-02-slice-024.md` bis `-027.md`; `2026-12-02-slice-076.md` (Review); `2026-12-02-umschnitt-sicht-slices.md`
- `spec/architecture.md` (alle Diagramme der Slice-Commits, dazu die Bestandsdiagramme Z5 bis Z7)
- `SPEC-004`, `SPEC-005`, `SPEC-026`, `SPEC-119` Nr. 3, `SPEC-124`, `SPEC-239` Nr. 3, `SPEC-279`, `SPEC-310`,
  `SPEC-454`, `SPEC-455`, `SPEC-462` Nr. 6, `SPEC-486`, `SPEC-489`, `SPEC-491`, `SPEC-492`, `SPEC-531` im Wortlaut
- [ADR-0033](../plan/adr/0033-zeilenlaenge-der-dokumente-als-gate.md),
  [ADR-0065](../plan/adr/0065-pruefung-der-review-zusagen.md),
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md),
  [ADR-0075](../plan/adr/0075-offene-dod-haken-in-abgeschlossenen-plaenen-als-gate.md) (Status Proposed)
- `AGENTS.md` §3.4, §3.5; [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
  [LH-RB-03](../../spec/lastenheft.md#lh-rb-03--telemetrie-über-otlp)

## Urteil

**Die drei Liefer-Punkte der DoD sind bestätigt, `make gates` ist grün (Exit 0).** Jedes der acht neuen Diagramme
stimmt in Zuständen und Kanten mit der Spezifikation überein; die Kanten habe ich in beiden Richtungen gezählt
(Spezifikation gegen Diagramm und umgekehrt) und finde weder eine fehlende noch eine erfundene. Beide Befunde des
Reviews zu den Kanten (F-1, Verwerfen aus `QUARANTINED`; F-2, Fälligkeit bei vorgemerktem Ereignis) sind im Stand
`005a96a` bzw. durch `slice-093` mit einem Ausgang versehen. Der Abgleich in §3 stimmt (13 und 23 Zeilen, jede Lücke
hat einen Träger in `open/`, der sie nennt). Die Sicht bleibt im Stratum. Die vier Geber liegen mit
`Gegenstand:`-Zeile, leeren Liefer-Punkten und Bericht in `done/`; keine Regel des Doku-Gates ist gelockert.

**Kein HIGH, kein MEDIUM, kein LOW.** Zwei INFO-Befunde (kein Renderer; die Sicht nennt eine offene Frage der
Spezifikation). Die Kästchen der Liefer-Punkte (Zustandsmaschinen, Abläufe, Telemetrie) und `make gates` kann der
Planner bei der Closure setzen; alle übrigen Zeilen der DoD sind offen und nicht Gegenstand dieser Verifikation
(Closure-Pflichten, Abschnitt „Offen bis Closure“).

**Diff berührt nur `spec/` und `docs/`:** Die Commits von `slice-076` ändern allein `spec/architecture.md` und
Dokumente; kein Durchstich-Target ist nach
[ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md) Nr. 3 a) verlangt und keines gefahren.

## DoD je Punkt

| DoD-Punkt | Urteil | Beleg |
|---|---|---|
| **Zustandsmaschinen a)** Auftragsarten, `ARC-003` nach `SPEC-004`, `ARC-043` nach `SPEC-119` Nr. 3 | bestätigt | Diagramm `ARC-003` (Zeile 669 bis 693): Zustände `PENDING`, `IN_PROGRESS`, `COMPLETED`, `QUARANTINED` = `SPEC-004` a); sechs Kanten = b), c), d), e) (zwei), f). `ARC-043` (Zeile 1481 bis 1521): sieben Zustände, 19 Kanten plus `[*] → PENDING` und zwei Endkanten; die Aufzählung in `SPEC-119` Nr. 3 ergibt dieselben 19 Paare (Nachweis in der Tabelle unten) |
| **Zustandsmaschinen b)** Prozessinstanz, Ablaufdiagramm Start, Warten, Wecken; Verweis `SPEC-005`, `SPEC-124`, `SPEC-454`, `SPEC-491` | bestätigt | Zustandsdiagramm `ARC-004` (Zeile 844): vier Zustände, `RUNNING → COMPLETED/FAILED/ABORTED` = `SPEC-124`, dazu die Schleife `RUNNING → RUNNING` für „Wiederholungen innerhalb von `RUNNING`“. Die vier Kennungen stehen in der Prosa darunter. Sequenz Start, Ausführen, Warten, Wecken gegen `SPEC-454` Nr. 3, 4, 7 und `SPEC-462` Nr. 6 Zeile für Zeile gelesen: stimmt, auch beide Zweige mit/ohne Prozess-Adapter |
| **Zustandsmaschinen c)** Rückführung stimmt mit `SPEC-239` überein | bestätigt | Diagramm an `ARC-061` (Zeile 2265 bis 2275): fünf Zustände, fünf Kanten = `SPEC-239` Nr. 3 a) (`REQUESTED → APPROVED/REJECTED`, `APPROVED → USED`, `REQUESTED/APPROVED → EXPIRED`) |
| **Abläufe a)** Zustellung ohne Messaging-Adapter nach `SPEC-492`, beide Hintergrundarbeiten, Broker-Merkmal; Outbox nennt `SPEC-026` | bestätigt | Sequenz „Zustellung ohne Messaging-Adapter“ (Zeile 725): `par` mit `EVENT_PROCESSING` und `EVENT_DELIVERY`, `alt` Datensatz `blf_installation_messaging` (Nr. 7), `sentAt` nach Nr. 3 f), Backoff und `WARN` nach Nr. 3 d), e). `SPEC-026` steht an vier Stellen der Outbox-Diagramme (Zeilen 632, 654, 723, 761) und an der Messaging-Stelle (1650) |
| **Abläufe b)** Hintergrundarbeit nach `SPEC-486`: welcher Worker welche Arbeit auslöst | bestätigt | Flussbild `ARC-008` (Zeile 923): 12 Arbeiten des Kerns und 15 der IAM-Module, jede genau einmal, an dem Modul, das die Tabellen in `SPEC-486` und `SPEC-531` als Umsetzung nennen (`blf-engine` 6, `blf-process` 4, `blf-security` 2; `open-iam-identity` 6, `-access` 2, `-governance` 2, `-provisioning` 5). Worker-Zuordnung zu `ARC-060`, `ARC-081`, `ARC-098` gegen deren Tabellenzeilen: stimmt |
| **Abläufe c)** Abgleich in §3 gegen die Diagramme; jede Lücke geschlossen oder Slice in `open/` | bestätigt | Siehe „Abgleich §3“ unten: 13 + 23 Zeilen, 14 Lücken-Zeilen (Z6, Z8 bis Z13, A17 bis A23) mit Träger in `open/`, die ihn nennen |
| **Telemetrie** Diagramm an `ARC-058` vom Kern über Port und OTLP-Adapter zum Collector nach `SPEC-455`, auch ohne Adapter | bestätigt | Flussbild (Zeile 972 bis 990): `ObservabilityPort` mit den fünf schreibenden Operationen von Nr. 1, Zweig „Adapter gebunden → OTLP → `ARC-012`“ (Nr. 6), Zweig „kein Adapter“ mit `System.Logger`, Metriken und Spans entfallen, Kontext unverändert (Nr. 5); Prosa: Fehlersemantik Nr. 4, Spans Nr. 3, Audit nie über den Port (Nr. 4) |
| `make gates` grün | bestätigt | Exit 0, 69 s Wandzeit im Arbeitsbaum `verif-076` auf `18ebb30` (`gesamt: 0 Befund(e)`, `stempel-check: Selbstprobe und Stempel gueltig`, `solid-check: 8 Befund(e), davon 0 FAIL`); `git status` danach leer |
| Review durchgeführt, Report liegt vor, kein Self-Review | bestätigt | `2026-12-02-slice-076.md` von w3, Bau w1. Die Befunde F-1 bis F-6 haben ihren Ausgang im Stand (siehe „Review-Befunde“) |
| Doku-Update in `docs/user/` | offen bis Closure | Kein Eintrag nötig: §3 begründet, die Sicht liege in `spec/`; die Closure hakt die Zeile mit diesem Grund ab |
| Closure-Notiz, Register, Ausgänge der Risiken (§6), Paarungen | offen bis Closure | §7 steht auf „offen bis zur Closure“; kein Risiko aus §6 trägt einen Ausgang |

## Zustandsmaschine `ARC-043` gegen `SPEC-119` Nr. 3, Paar für Paar

| Nr | Paar nach `SPEC-119` Nr. 3 | Im Diagramm |
|---|---|---|
| 1 | `PENDING → IN_PROGRESS` | ja |
| 2 | `IN_PROGRESS → VERIFIED` | ja |
| 3 | `IN_PROGRESS → RETRYABLE` | ja |
| 4 | `IN_PROGRESS → RECONCILING` | ja |
| 5 | `RETRYABLE → IN_PROGRESS` | ja |
| 6 | `RECONCILING → VERIFIED` | ja |
| 7 | `RECONCILING → IN_PROGRESS` | ja |
| 8 | `RECONCILING → RECONCILING` | ja |
| 9 | `RECONCILING → RETRYABLE` | ja |
| 10 bis 12 | `IN_PROGRESS`, `RETRYABLE`, `RECONCILING → QUARANTINED` | ja, drei Kanten |
| 13 | `QUARANTINED → RECONCILING` | ja |
| 14 | `QUARANTINED → DISCARDED` | ja, Label nennt beide Auslöser (nach `005a96a`) |
| 15 bis 17 | `PENDING`, `RETRYABLE`, `IN_PROGRESS → DISCARDED` | ja, drei Kanten |
| 18 | `RETRYABLE → RECONCILING` | ja |
| 19 | `RECONCILING → DISCARDED` | ja |
| — | `PENDING`, `RETRYABLE`, `RECONCILING`, `QUARANTINED → DISCARDED` (Quelle gelöscht, Ziel entfernt) | in 14, 15, 16, 19 enthalten |
| — | `VERIFIED`, `DISCARDED` terminal | zwei Endkanten |

Eine Kante, die die Spezifikation nicht kennt, führt das Diagramm nicht (etwa `PENDING → QUARANTINED`).

## Stichproben je Diagramm: ein Zustand, eine Kante, mit Zeile

| Diagramm | Zustand | Kante | Spec-Stelle |
|---|---|---|---|
| Neuberechnungsauftrag | `QUARANTINED` (Zeile 681) | `QUARANTINED --> PENDING : ResumeRecalculationJob, auditiert` (Zeile 683) | `SPEC-004` a), f) |
| Provisionierungsauftrag | `RECONCILING` (Zeile 1495) | `RECONCILING --> RECONCILING : Sichtbarkeitsfenster …` (Zeile 1500) | `SPEC-119` Nr. 3, Übergang zu `SPEC-138` Nr. 5 |
| Prozessinstanz | `ABORTED` (Zeile 860) | `RUNNING --> ABORTED : Abbruch durch einen Stand des Pakets` (Zeile 857) | `SPEC-124`, `SPEC-005` Nr. 4 c) |
| Rückführung | `EXPIRED` (Zeile 2272) | `APPROVED --> USED : Ausführung durch den Anfordernden vor expiresAt` (Zeile 2271) | `SPEC-239` Nr. 3 a), d) |
| Start, Warten, Wecken | `WAIT` im Kommentar „CONTINUE … WAIT nach delay oder früher nach wake“ | `W->>P: runDue PROCESS_STEP` ohne Prozess-Adapter | `SPEC-454` Nr. 3 d), Nr. 7 |
| Zustellung | `sentAt` setzen (Bedingung `handledAt` und alle Verbraucher) | `par … and …` der beiden Teile | `SPEC-492` Nr. 3 a), b), f) |
| Hintergrundarbeit | Kern-Zweig `WS` mit `AUDIT_CHECKPOINT`, `PSEUDONYMIZATION_RUN` | `WV -->|PROVISIONING_ORDER, …, DRIFT_CHECK, …| IP` | `SPEC-486`, `SPEC-531` |
| Telemetrie | `ARC-012` OpenTelemetry Collector | `OP -->|kein Adapter| LG` | `SPEC-455` Nr. 5, Nr. 6 |

## Abgleich §3

13 Zeilen Zustandsmaschinen (Z1 bis Z13) und **23** Zeilen Abläufe (A1 bis A23; A1 bis A16 gedeckt oder geschlossen,
A17 bis A23 Lücke). Die Zahl 21 aus dem Auftrag und aus dem Review stimmt für den Stand vor `ed20132`; A22 und A23
kamen danach (V-4).

**Was ich nachgelesen habe.** Eine unabhängige Suche in `spec/specification.md` nach Übergangstabellen
(`| Übergang | Von | Nach |`) findet sieben: `SPEC-301` (Z8), `SPEC-408` (Z11), `SPEC-224` (Z5), `SPEC-308` (Z11),
`SPEC-310` (Z6), `SPEC-312` (Z12), `SPEC-346` (Z11). Alle sieben stehen im Abgleich. Zustandsmengen mit `state` bzw.
`status`: `SPEC-004` (Z1), `SPEC-124` (Z3), `SPEC-239` (Z4), `SPEC-119` (Z2), `SPEC-027`/`SPEC-008` (Z9),
`SPEC-347` (Z10), `SPEC-241` (Z13): auch dort fehlt keine. Das Threat-Register (`OPEN`, `MITIGATED`) ist keine
Zustandsmaschine eines Laufs. Gedeckte Zeilen: Z5 (Diagramm an `ARC-059`), Z6 (`ARC-077`), Z7 (`ARC-103`) liegen als
`stateDiagram-v2` an den genannten Stellen (Zeilen 1702, 1860, 1014). Z6: die Spezifikation führt `APPROVAL_LAPSED` aus
`REQUESTED` **und** `APPROVED`; das Diagramm trägt allein `genehmigt → beantragt`; die Einordnung „gedeckt bis auf die
Kante aus `REQUESTED`“ trifft.

**Träger der Lücken in `open/`** (alle mit `ls` bestätigt; jeder nennt die Lücke in Ziel und DoD):

| Lücke | Träger | Nennt die Lücke |
|---|---|---|
| Z8, Z9, Z10 | `slice-088-sicht-zustaende-installation-und-katalog` | ja, drei Liefer-Punkte (Mandant, Regelpaket, Öffnung) |
| Z11 | `slice-089-sicht-zustaende-der-freigaben` | ja, fünf Freigaben in drei Punkten |
| Z12 und die Kante `APPROVAL_LAPSED` aus `REQUESTED` (Z6) | `slice-090-sicht-zustaende-der-governance` | ja, dritter Punkt „Anfrage“ |
| Z13 | `slice-091-sicht-zustaende-der-laeufe` | ja, vier Läufe in drei Punkten |
| A17 bis A21 | `slice-092-sicht-ablaeufe-ohne-sequenzdiagramm` | ja, fünf Abläufe in drei Punkten |
| A22, A23 | `slice-105-sicht-ablaeufe-drift-und-quarantaene` | ja; beide Ablaufpunkte, dazu der Abgleich |
| Anfangszustand Z1, Z3, Z4 und die Frage der Fälligkeit bei vorgemerktem Ereignis | `slice-093-anfangszustaende-in-der-spezifikation` | ja (Stand `2ff2265`) |

Jeder dieser sieben Pläne trägt höchstens drei Liefer-Punkte (Größenregel). `slice-104` und `slice-100` bis `-103`
sind in dieser Sache nicht beteiligt. `slice-105` ist nicht, wie die Aufgabe nannte, „088 bis 093, 105“ übersehen: er
steht in §3 bei A22 und A23 (`aebc5e9`).

**Herkunft der Liefer-Punkte (10 Zeilen).** Die vier Geber tragen zusammen genau zehn Liefer-Punkte (024: 3, 025: 3,
026: 3, 027: 1); §3 führt zehn Zeilen. Die Zuordnung stimmt Zeile für Zeile, auch die Wegführung der Verlinkung (025)
an `slice-077-sicht-verlinkung-der-kennungen`. Die übrigen drei Zeilen (`make gates`, Review, Doku-Update) sind
beschrieben.

## Review-Befunde: Ausgang im Stand

| Befund | Ausgang | Beleg |
|---|---|---|
| F-1 MEDIUM Kante `QUARANTINED → DISCARDED` | geschlossen | Label und Prosa nennen beide Auslöser; gegen `SPEC-119` Nr. 3 gelesen |
| F-2 MEDIUM Fälligkeit bei vorgemerktem Ereignis | Träger | `slice-093`, dritter Punkt „Wartende Instanz“ (`2ff2265`); die Sicht nennt die Frage als offen |
| F-3 LOW Abgleich unvollständig | geschlossen | A22 und A23 in §3 → `slice-105` |
| F-4 LOW Bezug und Berührte Spec-Stellen | geschlossen | Kopf des Plans nennt jetzt die Anforderungen der Provisionierung, der Mandanten und der Telemetrie sowie `SPEC-279`, `SPEC-462`, `SPEC-531` |
| F-5 LOW `ARC-078` in `slice-090` | geschlossen | `ARC-078` steht unter „Berührte Spec-Stellen“ |
| F-6 LOW Reihenfolge-Begründung überholt | geschlossen | §3 begründet die Reihenfolge neu (Kennungen in Diagrammen ohne Link) |

## Sicht-Stratum

`grep -nE 'Slice|slice-|Welle|ADR-|[0-9a-f]{7,}' spec/architecture.md` trifft allein Zeile 8 (die Hard Rule des Kopfs,
die das Verbot nennt). In den hinzugefügten Zeilen (`git diff` über die Commits des Slice, Filter auf die Muster):
kein Treffer. Keine eigene Anforderung: Die Sätze unter den Diagrammen geben Festlegungen der Spezifikation wieder und
zählen Kennungen auf; keiner führt „muss“ oder „darf nicht“ als neue Zusage. Die Datei trägt kein Historie-Protokoll
(Kopf: `Letzte Änderung: 2026-12-02`). `spec/specification.md` und `spec/lastenheft.md` sind unverändert (der
Ausschluss aus §1 gilt).

## Die vier Geber in `done/`

| Prüfung | Ergebnis |
|---|---|
| Zeile `Gegenstand:` in §7 | `slice-024`, `-026`, `-027`: „übernommen von `slice-076-…`“; `slice-025`: dazu „von dort weiter an `slice-077-sicht-verlinkung-der-kennungen`“. Trifft |
| Liefer-Punkte der DoD | in allen vier leer (`[ ]`); abgehakt sind nur die Closure-Pflichten, nicht die Liefer-Punkte |
| Ehrlichkeit | keiner behauptet Lieferung; „übernommen“ und „aufgegangen“, kein „erledigt“. Das Drift-Log der Roadmap sagt dasselbe |
| Bericht je Geber | `2026-12-02-slice-024.md` bis `-027.md` liegen vor, je mit Nummer im Dateinamen, Verweis auf `2026-12-02-umschnitt-sicht-slices.md` und eigenem Ergebnis |
| Doku-Gate nicht gelockert | Im Bereich der Slice-Commits ändern sich weder `.d-check.yml` noch `d-check.mk`, `tools/`, `harness/` noch `repo.mk`; `make docs-check` meldet `550 Datei(en) geprüft, 0 Befund(e)`. [ADR-0065](../plan/adr/0065-pruefung-der-review-zusagen.md) (Zusage über den Dateinamen) wird eingehalten; [ADR-0075](../plan/adr/0075-offene-dod-haken-in-abgeschlossenen-plaenen-als-gate.md) ist Proposed und noch nicht Gate |

## Sensoren

| Befehl | Erwartet | Exit | Maßgebliche Zeilen |
|---|---|---|---|
| `git fetch origin && git rebase origin/main` | Stand `18ebb30` | 0 | `verif-076` auf `18ebb30` |
| `make docs-check` (ohne diesen Bericht) | grün | 0 | `550 Datei(en) geprüft, 0 Befund(e)`, 2,5 s |
| `make gates` | grün | 0 | 69 s; `26 von 28 stempelbaren Einheiten uebernommen`; `compose-pin-check: 11 Image-Zeile(n)`; `gesamt: 0 Befund(e)`; `solid-check: 8 Befund(e), davon 0 FAIL` |
| Mermaid von Hand: Blöcke, Fences | wohlgeformt | — | 46 Fences, alle geschlossen (kein `fence-unclosed`), 45 `mermaid`-Blöcke (37 vorher, 8 neu); in den 11 Blöcken der Slice-Commits kein `;`, keine ungeraden Anführungszeichen, `rect`/`alt`/`par` paarig mit `end` (Zustellung 4/4, Prozess 3/3), `subgraph` je mit `end` |
| `make docs-check` mit diesem Bericht | grün | 0 | `551 Datei(en) geprüft, 0 Befund(e)` |

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad |
|---|---|---|---|---|
| V-1 | INFO | Mermaid ist nicht gerendert, weder vom Gate noch hier: Auf diesem Rechner gibt es keinen Renderer und kein Netz. Die Syntax ist mit einem Skript auf Klammern, Anführungszeichen, `end`-Paare und verbotene Zeichen geprüft; die Muster entsprechen den 37 Bestandsdiagrammen. Ein Renderer-Fehler ist damit nicht ausgeschlossen (wie Review I-2). | [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) nicht berührt; `harness/README.md` §Sensors | `spec/architecture.md` · neue Blöcke ab „### ARC-003 — Zustandsmaschine des Neuberechnungsauftrags“ |
| V-2 | INFO | Die Prosa unter der Sequenz an `ARC-004` nennt eine offene Frage der Spezifikation („Ob ein vorgemerktes Ereignis die Instanz ohne Prozess-Adapter vor `nextRunAt` fällig macht, legt die Spezifikation nicht fest“). Das ist keine Anforderung, aber Aussage über den Stand der Spezifikation in einer Sicht, die sich aus ihr ableitet. Der Satz gilt, bis `slice-093` die Festlegung bringt und ihn nach seiner DoD entfernt; bleibt `slice-093` liegen, bleibt der Hinweis. | `slice-093` DoD „Wartende Instanz“ | `spec/architecture.md` · „vor `nextRunAt` fällig macht, legt die Spezifikation nicht fest“ |
| V-3 | INFO | `ARC-098` nennt in seiner Tabellenzeile Verfall, Quellenläufe, Bestandsaufnahmen, Ausnehmungen und Neuableitung; das Worker-Bild ordnet auch `PROVISIONING_ORDER` und `DRIFT_CHECK` demselben Worker `open-iam-provisioning (ARC-098)` zu, wie `SPEC-531` es verlangt. Die Zeile der Komponentenliste ist schmaler als das Bild, widerspricht ihm aber nicht. | `SPEC-531` Tabelle | `spec/architecture.md` · Zeile `ARC-098` |
| V-4 | INFO | Die Zeilenzahl der Abläufe in §3 ist 23 (A1 bis A23), nicht 21: Das Review zählte vor dem Nachzug `ed20132`, der A22 und A23 ergänzte; der Auftrag dieser Verifikation übernahm die 21. Der Plan nennt selbst keine Zahl, es entsteht kein Widerspruch im Repo. | Plan §3 | `slice-076` §3 · Tabelle „Abläufe“ |

## Nicht geprüft

- Rendern der Mermaid-Blöcke (V-1).
- Inhalt der gedeckten Sequenzen A9 bis A16 und der Zustandsdiagramme Z5 bis Z7 gegen ihre Spezifikation: Es sind
  Bestandsdiagramme, die dieser Slice nicht ändert; geprüft ist ihre Existenz, bei Z6 auch die Kante gegen die
  Tabelle in `SPEC-310`.
- Die Prosa der Sicht außerhalb der neuen Abschnitte; die Links der `SPEC-*`- und `ARC-*`-Nennungen (Ausschluss,
  `slice-077`).
- Der Inhalt der sieben Folge-Pläne über ihre Zuordnung, Größe und Lückennennung hinaus (Gegenstand des Reviews und der
  jeweiligen Nehmer).
- Durchstiche: nicht verlangt, weil der Diff nur `spec/` und `docs/` berührt (siehe Urteil).

## Offen bis Closure

- Kästchen setzen kann der Planner: **Zustandsmaschinen** (a, b, c), **Abläufe** (a, b, c), **Telemetrie**,
  `make gates` grün, Review durchgeführt. Beim Setzen ist V-2 zu wissen.
- Offen: Doku-Update in `docs/user/` (Begründung „Sicht liegt in `spec/`“ aus §3 eintragen), Closure-Notiz mit
  Steering-Loop-Lerneintrag und den Finding-Klassen des Reviews („Kante der Sicht schmaler als die Festlegung“,
  „Spec-Lücke ohne Träger, Diagramm schweigt“, „Abgleich unvollständig“, „Kopf des Plans hinter Diff und DoD“,
  „Reihenfolge-Begründung überholt“), Beobachtungs-Register (`BEO-ALL/umschnitt-verliert-entschiedenes` ist laut §8
  anzukündigen), Ausgang der fünf Risiken aus §6, Paarungen der Welle.
- Die Risiken 1 bis 3 aus §6 (Diagramme veralten mit Zuständen, Abläufen, Port) haben in `slice-077` bis `-093` und
  `-105` einen Träger für Folgeänderungen; ihr Ausgang „bei Closure“ ist zu schreiben.
