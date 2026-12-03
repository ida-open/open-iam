# Review-Report: slice-103, Schließung der Funde des Folgeberichts — 2026-12-03

**Review-Art:** Plan und Dokumente (gegen Plan, Entscheidungen und Hard Rules); es gibt keinen Produktcode im Diff.
Die DoD ist nicht geprüft; das ist die Frage der Verifikation.

**Vorbehalt:** Gleiche Maschine, anderer Kontext: Gebaut hat der Architect-Subagent von w2, geprüft hat der
Reviewer-Subagent von w2 in frischem Kontext (Vorbehalt nach Modul 8). Keine Einschätzung des Implementers ist
ungeprüft übernommen: Die Aussage des Architect, die Roadmap habe noch „Zone des Mandanten“ gesagt und sei
nachgeführt, ist gegen den Diff und eine Suche über das Repo gelesen (Befund: stimmt). Kein Docker, kein `make gates`;
gefahren ist `make docs-check-host` im Arbeitsbaum `/Development/open-iam-rev103` (Zweig `rev-103`, Stand
`origin/main` `f2b0ca83`): 1083 Dateien, 0 Befunde. Die Prüfung auf doppelte Kennungen (`THR`, `SEC`, `E2E`,
`PERS-CT`, `PSEUDO-E2E`, `SC`, `PERF-GATE`, `SF-E2E`, `TGT-CT`, `SRC-CT`) ist leer; `TGT-CT-15` kommt einmal vor.

**Gegenstand:** die sieben Commits mit „slice-103“ von `b9a1e8f6` bis `f2b0ca83` (alle auf `origin/main`; `git
merge-base --is-ancestor` je Hash ok): `SPEC-231`, `SPEC-358` Nr. 1, `SPEC-450` Nr. 2 i) und Nr. 10 (`TGT-CT-15`),
`SPEC-507` Nr. 4, `SF-E2E-018`, die sieben Familienzeilen „Zustand bereits erreicht“ (`SPEC-135`, `SPEC-139`,
`SPEC-143`, `SPEC-145` zweimal, `SPEC-147`, `SPEC-149`), `SPEC-239` Nr. 2 e) (1), `SPEC-506` Nr. 3, `ARC-043`,
Roadmap, `slice-131` O-3, Plan. Das Lastenheft, die Anwenderdoku und
[`ADR-0066`](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) sind im Diff der sieben Commits unberührt (`git
show --stat` je Commit, Suche nach `adr/`, `lastenheft`, `docs/user`: leer).

**Skill:** `.harness/skills/reviewer.md` Version 9 · **Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Eingangs-Kontext:**

- Plan `slice-103` (§1, §2, §3, §6), Berichte `docs/reviews/2026-12-03-slice-103-nachschau.md` und `-folgelauf.md`
  (F-1 bis F-13), Report `docs/reviews/2026-12-03-slice-102.md` (F-6) und `-102-verifikation.md` (V-1, V-3)
- [`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [`LH-FA-48`](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) a),
  [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) b), c),
  [`LH-FA-54`](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) (nur gelesen)
- `SPEC-119` Nr. 3, `SPEC-226` Nr. 4, `SPEC-239` Nr. 2, `SPEC-339` Nr. 2, `SPEC-428` Nr. 2 und 3, `SPEC-506`,
  `SPEC-507`; `spec/architecture.md` (`ARC-043`);
  [`ADR-0049`](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) (Zeitzone
  der Datierung), [`ADR-0066`](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md) (`Proposed`); `slice-120`,
  `slice-126`, `slice-131`; `AGENTS.md` §3

---

## Findings

| # | Kat. | Quelle | Pfad · Anker | Befund | verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Skill (Korrektur erzeugt neue Lücke); Folgelauf F-6 | `spec/specification.md` · „derselbe Aufbau mit `LIFECYCLE_TIME_ZONE` `UTC` und einem Mandanten, dessen erfasste Zone noch `Europe/Berlin` ist (die Anpassung scheitert durch Fehlerinjektion, SPEC-339 Nr. 2)“ (`SF-E2E-018` (2)) | Die Richtung ist jetzt die von `SPEC-231` zugelassene (Konfiguration neu, Mandant alt). Der Weg dorthin ist es nicht: Scheitert die Anpassung eines Mandanten, scheitert die Initialisierung (`SPEC-339` Nr. 2), `state` bleibt nicht `READY`, jede Operation weist `NOT_INITIALIZED` ab, und Worker starten erst nach `READY` (`SPEC-428` Nr. 2 und 3). Ein Lauf der Quelle oder ein Auftrag des Connectors in dieser Instanz ist damit nicht herzustellen; ich finde in `SPEC-339`/`SPEC-428` keinen Weg zu „Lauf mit abweichender erfasster Zone“. Der Teil des Falls, der die zwei Lesarten von O-3 trennt, hat keinen herstellbaren Aufbau. | nein | Aufbau eines Falls gegen eine Lage, die die Spezifikation nicht zulässt |
| F-2 | MEDIUM | Skill (Wächter-Rand, Aufbau je Pflichtfall); Plan §2 Punkt 1 | `spec/specification.md` · „Auftrag des Connectors für eine Person wie in (7), die steuerbare Uhr (SPEC-087) eine Minute vor Mitternacht“ (`SF-E2E-018` (9)) | „Wie in (7)“ heißt: das als vorrangig gekennzeichnete Verhältnis mit `endDate` gleich dem Vortag. Am Tag der Übernahme ist es damit schon beendet, und der Auftrag schreibt nach dem Orakel von (7) auf den Benutzer des anderen Verhältnisses; das Orakel von (9) verlangt den Benutzer des vorrangigen und kippt erst mit dem neuen Tag, wenn `endDate` gleich dem Tag der Übernahme ist. Der Aufbau sagt das nicht; wer ihn wörtlich herstellt, hat einen Fall, der mit und ohne Prüfstück grün bleibt. | ja (am Text) | Aufbau widerspricht dem Orakel desselben Falls |
| F-3 | MEDIUM | Plan §6 „F-1, Rest“ (Ausgang „akzeptiert“); `SPEC-119` Nr. 3; Modul 4 (akzeptiert braucht Warum und Trigger mit Träger) | Plan · „Der Fall braucht einen Absturz in der Spanne zwischen Schreiben und Verifikation um Mitternacht“; `spec/specification.md` · „Eine neue Übernahme bildet ihn neu, etwa nach dem Absturz eines Workers in `RECONCILING`“ (`SPEC-450` Nr. 2 i)) | Die Begründung der Akzeptanz nennt zu wenig Auslöser: `IN_PROGRESS → RECONCILING` entsteht auch bei Timeout, unbekanntem Ausgang und abweichendem Istzustand (`SPEC-119` Nr. 3), und `RETRYABLE` wartet auf `Retry-After`; jede neue Übernahme nach Mitternacht bildet `runDate` neu. Der Fall ist so häufiger als „ein Absturz“, und die Spezifikation nennt seine Folge (zwei Benutzer derselben Person mit Werten) nicht als benannte Grenze. Der Trigger („ein Betreiber meldet Werte an einem Benutzer eines beendeten Verhältnisses“) ist beobachtbar, hat aber keinen Träger außerhalb dieses Plans, der mit der Closure nach `done/` geht; `listAccounts` (I-3) hat ihn in der Roadmap, dieser Rest nicht. | nein | Akzeptanz mit zu enger Begründung und Trigger ohne Träger |
| F-4 | MEDIUM | Plan §6 F-13; Skill (Wiederholung eines Musters, das schon zweimal LOW war: Folgelauf F-10, F-11, Ausgang ohne Träger-Eintrag) | Plan · „**Ausgang:** weiter offen, Träger `slice-120` (offen); Punkt für dessen DoD“ | `slice-120` liegt in `in-progress/` (Anspruch von w3, `e3ad1744`), nicht in `open/`; der Klammerzusatz stimmt nicht. Seine DoD und sein §6 nennen den Punkt nicht (`SPEC-450` Nr. 2 i), `SPEC-231`, `SPEC-358` Nr. 1, `SPEC-359`, `SPEC-507` Nr. 4, `SPEC-506` Nr. 3, die Zahl „Drei Stellen“ gegen vier Typen in [`ADR-0066`](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md)): Er steht allein in diesem Plan und geht mit dessen Closure ins Archiv. Der allgemeine Satz „`Schärft:` stimmt mit den Stellen überein“ findet die Zahl-Abweichung der Konsequenz nicht. | ja | Träger trägt den Punkt nicht |
| F-5 | LOW | Folgelauf F-11 (nicht herabgestuft); Modul 4 (Ausgang „offen“: Slice in `open/`) | Plan · „die Lesart-Frage zu [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) steht in der Closure-Notiz von `slice-101` und hier, ohne Kennung (ausdrücklich so vorgegeben)“ | Zur Frage (4): Tragbar ist das als Übergang, nicht als Ausgang. Der Operator ist der Akteur, nicht der Träger; eine Vorgabe des Operators ersetzt keinen auflösbaren Eintrag, den die Welle-Closure bei der Archivierung noch findet. Der Fund F-11 schlug `slice-126` oder eine Roadmap-Zeile mit Kennung und Trigger vor; geändert ist nichts, der Plan nimmt die Vorgabe als Grund. Es ist der dritte Rest (mit F-3, F-4) ohne Träger-Eintrag. | nein | Träger ohne Kennung |
| F-6 | LOW | Plan §6 F-9; Modul 5 (Kopf nach Diff und DoD) | Plan · „**F-9** (Kopf von `slice-131`): **Ausgang:** entfallen: Der Kopf ist berichtigt, nichts zu ändern.“ gegen `slice-131` · „über die zwei Punkte hinaus“, „einen der zwei Punkte zurück“, „die Fragen heißen in slice-102 §6 O-1 und O-2“ | `1989e8e7` hat das Ziel auf drei Punkte gebracht; zwei Stellen der Abgrenzung und der Rückführung sagen weiter „zwei“, und die Herkunft nennt O-3 (Verifikation V-3) nicht. „Entfallen, nichts zu ändern“ trägt die Stelle nicht; `9b47eea3` hat O-3, nicht den Kopf geändert. | ja | Ausgang „entfallen“ gegen verbliebene Stelle |
| F-7 | LOW | Skill (Behauptung gegen die tragende Stelle); Modul 5 | `slice-131` · „Empfehlung (Architect, 2026-12-03): Option 1.“ (O-3); Kopf „**Berührte Spec-Stellen:**“ | `9b47eea3` tauscht die Optionen (vorher 1 = Zone des Mandanten lassen, jetzt 1 = Zone der Installation lassen) und lässt die Empfehlung „Option 1“ unverändert: Sie hängt an der Nummer, ihr Inhalt hat sich umgekehrt, ohne Satz dazu. Der Kopf nennt `SPEC-358` und `SPEC-507`, aber nicht `SPEC-450` Nr. 2 i) und `SPEC-231`, die Option 2 nach dem neuen Text ändert. | ja | Empfehlung an Nummer statt an Inhalt |
| F-8 | LOW | Plan §1 „Maßstab“, §6 „Zone (F-5, F-6)“; Skill (Aussage ohne Bedingung); [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) | Plan · „Die Spezifikation führt die Zone der Installation nach dem Wortlaut von [`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität)“ gegen `slice-131` O-3 · „sagt das Lastenheft nichts“ | Der Satz „Zeitzone“ in [`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) nennt vier Kalendertage (Rückkehr, Eintritt, Austritt, Wiedereintritt); der Tag des Laufs von [`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) c) steht nicht darunter. Der Plan sagt „Wortlaut“, `slice-131` richtig „sagt nichts“. Die Spezifikation selbst behauptet keine Lastenheft-Stütze. | nein | Wortlaut-Anspruch größer als die Stelle |
| F-9 | LOW | Skill (Behauptung gegen die tragende Stelle) | `spec/specification.md` · „die steuerbare Uhr (SPEC-087) eine Minute vor Mitternacht“ (`SF-E2E-018` (9)) | `SPEC-087` („Asynchronität, Fehler und Recovery“) führt Fehlerinjektion beim Commit, aber keine steuerbare Uhr; die Uhr der Tests steht in `SPEC-226` Nr. 4 („die Tests setzen ihn“) und `SPEC-084` (fixierter `Clock`). Der Verweis zeigt auf eine Stelle ohne die Aussage. | ja | Verweis ohne die benannte Aussage |
| F-10 | INFO | Skill (Behauptung gegen die tragende Stelle); Zuständigkeit Architect | `spec/specification.md` · „Die Zone der Installation ist Konfiguration, die jedes Modul liest“ (`SPEC-450` Nr. 2 i)) | Die Stellen, die `LIFECYCLE_TIME_ZONE` lesen, sind Lebenszyklus und Identität; dass `open-iam-provisioning` sie über die Konfiguration erhält, steht nicht. Die Wahl der Zone der Installation hängt (neben der Frage nach dem Port zur erfassten Zone) daran. Kein Gate sieht es. | nein | Begründung ohne Beleg |
| F-11 | INFO | Maintainability | `spec/specification.md` · Zeile „`entryAlreadyExists` bei `Add` eines Benutzers“ der Tabelle von `SPEC-320` (Active Directory) | Die achte Zeile „Zustand bereits erreicht“ trägt den Vorbehalt nicht, sie sagt aber auch nicht `VERIFIED` („nicht gefunden: Quarantäne“); `VERIFIED` folgt dort allein aus der allgemeinen Zeile von `SPEC-139`, die den Vorbehalt führt. Kein Befund, nur der Grund, warum es sieben sind. | nein | — |

## Prüffragen der Anfrage

**(1) Zone: Lesart und eine Zone an allen Stellen.** Nach dem Lastenheft ist „Zone der Installation“ die vertretbare
Lesart, nicht die erzwungene: [`LH-FA-32`](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität) kennt „eine
Zeitzone der Installation“ für die vier Kalendertage,
[`LH-FA-48`](../../spec/lastenheft.md#lh-fa-48--vorab-datierter-eintritt-und-austritt) a) hängt Eintritt und Austritt
an dieselbe, und
[`ADR-0049`](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) hat „Zeitzone
je Mandant“ als Option B mit „Wechselregeln, die das Lastenheft nicht verlangt“ verworfen; eine Zone je Mandant für
den Tag des Laufs hätte keinen Rückhalt, den die engere Lesart von `slice-102` F-6 behauptete. Der Tag des Laufs
selbst steht in keinem Satz des Lastenhefts (F-8). Alle Stellen sind auf **eine** Zone gezogen (Suche „Zone“,
`LIFECYCLE_TIME_ZONE`, `iam_tenant_time_zone`, `runDate`, „Ortszeit“ über `spec/`, `docs/user/`, `docs/plan/`,
`harness/`): `SPEC-231` („anders als die Kalendertage rechnet `runDate` nie in der je Mandant erfassten Zone“),
`SPEC-358` Nr. 1, `SPEC-450` Nr. 2 i), `SPEC-507` Nr. 4, `SF-E2E-018` (2), (7), (9), `docs/user/ziele-und-quellen.md`
(„Zeitzone der Installation“), `slice-131` O-3, Roadmap (Halbsatz „`runDate` in der Zone der Installation“; der Satz
der Architect-Meldung stimmt: der Diff `7c9a78a5` ersetzt „des Mandanten“). `SPEC-339` Nr. 2 sagt nichts zu `runDate`
und widerspricht nicht; die erfasste Zone bleibt dort Zwischenstand der Daten des Mandanten. Verblieben ist „Zone des
Mandanten“ nur in Historie-Zeilen („`runDate` gilt in der Zeitzone des Mandanten“, „je Aufruf in der Zeitzone des
Mandanten“: Protokoll, nicht rückwirkend geändert; die neuen Zeilen darunter wenden es) und in Berichten und
`done/slice-102` (Zeitdokumente). Rest der Lücke: der zweite Aufbau von `SF-E2E-018` (2) (F-1) und die Empfehlung von
`slice-131` (F-7).

**(2) `SPEC-450` Nr. 2 i), `TGT-CT-15`, `SF-E2E-018` (9).** Der Satz trägt Bedingung (je Übernahme, `leaseVersion`
steigt, aus `Clock`, in allen Aufrufen der Übernahme gleich, auch über Mitternacht) und eine benannte Grenze
(`listAccounts`, Drift-Prüfung); die Roadmap trägt I-3 mit Kennung und beobachtbarem Trigger. `TGT-CT-15` prüft die
Connector-Seite (Ignorieren von `runDate`, keine eigene Uhr) mit Gegenprobe; die Bildung im Framework prüft allein (9)
mit einem Prüfstück, das den Tag je Aufruf neu bildet, das ist die Mutation der tragenden Stelle. Offen: Aufbau von
(9) (F-2), Verweis der Uhr (F-9). Das akzeptierte Negativ: Trigger beobachtbar, Träger fehlt, Begründung zu eng (F-3).

**(3) Die sieben Familienzeilen und `SPEC-239` Nr. 2 e) (1).** Sieben Zeilen mit „bereits erreicht“, aus denen
`VERIFIED` folgt, tragen „(bei Tresor oder Policy nach SPEC-239 Nr. 2 d) und e))“ (`SPEC-135`, `SPEC-139`, `SPEC-143`,
`SPEC-145` zweimal, `SPEC-147`, `SPEC-149`). Suche nach „Istzustand dem Sollzustand, `VERIFIED`“ und „Übereinstimmung:
`VERIFIED`“ ohne den Vorbehalt: leer. Die weiteren Treffer „bereits erreicht“ (Nr. 3 der Leistungsmessung, Prosa von
`SPEC-139`, `SPEC-239` Nr. 2 „bereits erreicht“) führen kein `VERIFIED`; die achte Zeile ist F-11. `SPEC-239` Nr. 2 e)
(1) nennt jetzt „(1) und (3) (dort bestimmt (3), was ausstehend heißt)“; (3) trägt das, was die Zeile behauptet.
`ARC-043` gegen `SPEC-239` Nr. 2 e): „verweigert oder nicht möglich: dauerhaft nach den Entzügen“ (e) (1)), „nicht
auswertbar: wiederholt“ (e) (2)): stimmt.

**(4) F-8, F-10, F-13, F-11.** F-8 „akzeptiert“ (Plan §6) trägt:
[`LH-FA-53`](../../spec/lastenheft.md#lh-fa-53--sap-successfactors-als-führende-quelle) sagt „ausgelieferter Adapter“,
[`LH-FA-45`](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) a) liefert zwei, ein
eigener Adapter wählt einen anderen `adapterType`; Rest und Trigger sind genannt. F-10: Roadmap-Zeile trägt
„`slice-102` I-3“ mit Trigger („geht nach `in-progress/`, vor dem ersten Code“), beobachtbar und mit Träger. F-13:
`git diff` auf `docs/plan/adr/0066-*` ist leer; der Träger trägt den Punkt nicht (F-4). F-11: nicht tragbar als
Ausgang (F-5).

**(5) Plan.** Titel „Nachschau und Schließung …“; drei Liefer-Punkte; Vorlauf als geliefert geführt; „Berührte
Spec-Stellen“ und §3 stimmen mit dem Diff überein (alle Zeilen des Diffs sind genannt, die Historie ist Beiwerk); alle
DoD-Kästchen offen; kein Kästchen sagt zu, was §3 nicht baut; „Ausdrücklich NICHT“ schließt Lastenheft,
[`ADR-0066`](../plan/adr/0066-sap-successfactors-quelle-und-ziel.md), Code aus, und der Diff berührt keines. Ausgang
je Fund in §6: F-8, F-9, F-10 mit Ausgang; F-9 trägt nicht (F-6).

**(6) Straten.** Lastenheft unberührt. In den hinzugefügten Zeilen von `spec/` steht weder ADR noch Slice noch Welle
noch Hash (Suche über den Diff der sieben Commits: leer); die fünf neuen Historie-Zeilen (`runDate` zweimal,
Familienzeilen mit Ausnahme `e) (1)` zweimal, `isPrimaryAssignment`) tragen zwei Zellen; keine frühere Historie-Zeile
ist geändert. `ARC-043` nennt `SPEC-239` aufwärts, keine ADR. Commits: `LH-*` in allen sieben, keine
`SPEC-`/`ARC-`-Kennung im Betreff; Attribution in allen sieben.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `spec/lastenheft.md` | unberührt, geprüft, ohne Befund |
| `spec/architecture.md` (`ARC-043`) | geprüft, ohne Befund; Aussage gegen `SPEC-239` Nr. 2 e) gelesen |
| `spec/specification.md`, Decken-Regel und Historie | geprüft, ohne Befund |
| `spec/specification.md`, sieben Familienzeilen, `SPEC-239` Nr. 2 e) (1) | geprüft, ohne Befund (F-11 INFO) |
| `spec/specification.md`, `SPEC-506` Nr. 3 (`isPrimaryAssignment`) | geprüft, ohne Befund; `SF-E2E-018` (5) nennt sie |
| `spec/specification.md`, `SPEC-231`, `SPEC-358` Nr. 1, `SPEC-507` Nr. 4 | geprüft, ohne Befund (Zone: eine) |
| `spec/specification.md`, `SPEC-450` Nr. 2 i), `TGT-CT-15`, `SF-E2E-018` | Befund F-1, F-2, F-3, F-9, F-10 |
| `docs/plan/adr/0066-...md` | unberührt, geprüft, ohne Befund |
| `docs/user/` | unberührt; „Zeitzone der Installation“ deckt sich mit der Spezifikation, ohne Befund |
| `docs/plan/planning/in-progress/roadmap.md` | geprüft, ohne Befund |
| `docs/plan/planning/open/slice-131-...md` | Befund F-6, F-7 |
| `docs/plan/planning/in-progress/slice-103-...md` | Befund F-3, F-4, F-5, F-8 |
| `docs/plan/planning/in-progress/slice-120-...md` | Befund F-4 (Träger trägt den Punkt nicht) |
| Hard Rules `AGENTS.md` §3.1 bis §3.8 | nicht verletzt |
| Gesucht, nicht gefunden | ein Satz zur Folge des Tags nach der neuen Übernahme (F-3); ein Weg der Provisionierung zu `LIFECYCLE_TIME_ZONE` (F-10); ein Aufbau für „Lauf mit abweichender erfasster Zone“ (F-1) |

## Summary

0 HIGH, 4 MEDIUM, 5 LOW, 2 INFO. Die Zone der Installation ist an allen Stellen die eine, und die Vorbehalte der
sieben Familienzeilen und die Sicht stimmen. Offen sind zwei Aufbauten von `SF-E2E-018` ((2) zweiter Teil nicht
herstellbar, (9) „wie in (7)“ widerspricht seinem Orakel), die zu enge Begründung des akzeptierten Rests (F-3) und der
Träger `slice-120`, der den Punkt von F-13 nicht trägt (F-4).

