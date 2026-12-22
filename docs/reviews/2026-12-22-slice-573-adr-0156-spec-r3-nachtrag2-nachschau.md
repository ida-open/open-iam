# Review-Report: slice-573 — 2026-12-22

**Review-Art:** gemeinsames Spec-Review nach MR-005 (ADR mit Spec-Entwurf), gezielte unabhängige Nachschau zur Korrektur
von Q-1 und Q-2 des [Nachtrag-Berichts](2026-12-22-slice-573-adr-0156-spec-r3-nachtrag-nachschau.md).

**Gegenstand:** `88e0fb52b`, Differenz zu `634692c59` (Patch SHA-256
`a4749736d1b99a1a1a1f1c0f23c0bf501505e85da8dc072614998960727ed77b`).

**Skill:** `.harness/skills/reviewer.md` @ 12 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

**Eingangs-Kontext** (die Verträge, gegen die geprüft wurde):

- Plan `slice-573`, Bauanschluss in `slice-541`, R3-Bericht und Nachtrag-Bericht.
- [ADR-0156](../plan/adr/0156-situationsklassifikation-aus-nachgewiesenen-abgleichsfakten.md)
  (Proposed, im Delta nicht geändert).
- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs).
- Spezifikation: SPEC-119 Nr. 3, SPEC-225 Nr. 3, SPEC-675 Nr. 2, SPEC-676, SPEC-677, SPEC-679, SPEC-680, SPEC-682
  (`PRV-CT-17`, `-19`, `-46`, `-48`).
- `AGENTS.md` (Hard Rules), MR-005.

---

## Findings

Ausgang der Befunde des Nachtrags:

| Befund | Ausgang | Beleg |
|---|---|---|
| Q-1 HIGH | **behoben** | SPEC-676 Nr. 3 a) bis d) (Erweiterungssperre), Nr. 2 „ohne vorrangige Schutzmaßnahme“, SPEC-677 Nr. 1, SPEC-679 Nr. 1; `PRV-CT-19`, `PRV-CT-48`, Bau-Zellen mit roten Mutationen in `slice-541` |
| Q-2 INFO | **behoben** | `PRV-CT-46` nennt `REMOVAL_NOT_AUTHORIZED` allein bei REMOVE |

Neue Befunde der Nachschau:

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| S-1 | MEDIUM | Die Erweiterungssperre hält die ganze Ressource an, auch unbeteiligte Inhalte und im Fall a) (2) ohne bekannten Widerspruch. Das Lastenheft erlaubt das, schreibt diese Breite aber nicht vor. Die ADR nennt die Regel nicht; es fehlt also die Entscheidung dazu. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), i) | `spec/specification.md` · SPEC-676 Nr. 3 b) „die ganze Ressource kein erweiternder und kein neutraler Auftrag“ | nein, Entscheidung | Verhalten ohne Entscheidung zugesagt |
| S-2 | MEDIUM | Für andere Fachdomänen als `iam` steht nur mittelbar fest, dass ein jüngerer Auftrag wartet, bis ein gerade laufender Schreibaufruf des überholten beendet ist. SPEC-225 Nr. 3 b) sagt es für das Paar; SPEC-677 verweist allein über SPEC-119 dorthin. SPEC-676 Nr. 3 b) regelt nur den unbekannten Ausgang. Der Wortlaut in SPEC-677 Nr. 1 ist Bestand auf `main`. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) | `spec/specification.md` · SPEC-676 Nr. 3 b) „einen schon gesendeten Aufruf mit unbekanntem Ausgang“, SPEC-677 Nr. 1, SPEC-225 Nr. 3 b) „Der jüngere beginnt erst danach“ | ja, nach dem Bau; heute prüft es kein `PRV-CT-*` | Regel nur für einen Teil des Geltungsbereichs ausgeschrieben |
| S-3 | INFO | `PRV-CT-48` nennt den Vorrang der Schutzmaßnahme nicht. „ein belegter Entzug von Z läuft“ gilt nur, wenn sie unter den geführten Bedarfen allein die höchste `priority` trägt; sonst besteht die Konfliktsperre nach Nr. 2, und der Entzug von Z wartet. | Maintainability | `spec/specification.md` · `PRV-CT-48` „Erweiterungssperre ohne Beleg“, SPEC-676 Nr. 3 „Ist die Maßnahme nicht vorrangig“ | ja, `PRV-CT-48` nach dem Bau | Aufbau eines Falls unvollständig |

**Failure-Szenario S-1:** Eine Schutzmaßnahme gegen X steht dauerhaft neben einem Bedarf, der X und Y verlangt. Neue
berechtigte Mitglieder erhalten den Zugriff nicht, bis die Fachdomäne den Widerspruch auflöst. Der Betreiber hat das nie
entschieden und sucht den Fehler in der Verarbeitung.

**Failure-Szenario S-2:** Worker 1 hat `ADD_MEMBER` für X gesendet, die Antwort steht aus. Die Schutzmaßnahme wird
erfasst, Worker 2 beginnt den Entzug, liest X als abwesend und endet `VERIFIED`. Danach wirkt der Aufruf von Worker 1.
X hat Zugriff, bis die Bestandsaufnahme die Abweichung findet. Nach SPEC-225 Nr. 3 b) wartet Worker 2, und der Fall
entsteht nicht.

**Einordnung S-2:** MEDIUM statt HIGH, weil die schützende Regel über die Verweise erreichbar ist und keine Stelle ihr
widerspricht. Der Befund blockiert nicht: Er liegt im Bestand und gilt für jeden Entzug nach einem Hinzufügen.

### Antworten zu den Prüffragen

1. **Eine Lesart, das Szenario gewährt nicht mehr.** Drei Lagen decken jeden Widerspruch ab: vorrangig mit Widerspruch
   (a) (1)), ohne Beleg (a) (2)), nicht vorrangig mit Widerspruch (Konfliktsperre nach Nr. 2). In den ersten beiden
   überholt dieselbe Transaktion den ausstehenden `ADD_MEMBER`, und kein neuer entsteht. In der dritten weist SPEC-677
   Nr. 2 d) ihn ab. Bei unbekanntem Ausgang hält die Schreibsperre nach SPEC-677 Nr. 3 alles an. Wird der Aufruf doch
   noch wirksam, entzieht mit Beleg der einschränkende Auftrag X danach; ohne Beleg bleibt X bis zur Nachermittlung
   bestehen und ist als `PROTECTIVE_MEASURE_BLOCKED` gemeldet. Späte Wirkung nennt
   [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
   e) selbst als Grenze. Rest: S-2 für Aufrufe, deren Antwort noch aussteht.
2. **Breite: gedeckt, aber eine Wahl (S-1).**
   - Bei Widerspruch sperrt [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)
     e) „betroffene Änderungen“; das Kriterium „Negative (Konflikt)“ lässt keinen Schreibzugriff auf die Ressource zu.
     Ohne bekannten Widerspruch trägt i): „nicht sicher bestimmbare Änderungen werden abgewiesen“.
   - [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs)
     e) regelt Entfernungen und Einstufung; es gewährt keinen Anspruch auf Erweiterung.
   - Belegte Entzüge und die vorrangige Maßnahme laufen nach b) weiter. Allein die Konfliktsperre nach Nr. 2 hält andere
     Entzüge auf; das ist Bestand.
   - Das Ende ist immer erreichbar: durch Nachermittlung samt gelöstem Widerspruch oder durch Entfall der Maßnahme.
     Beides liegt allein bei der Fachdomäne; eine Frist gibt es nicht.
3. **`DISCARDED` mit `ORDER_SUPERSEDED`: vereinbar.** SPEC-119 Nr. 3 kennt den Übergang aus `PENDING`, `RETRYABLE`,
   `IN_PROGRESS`, `HELD` und nach dem Lesen aus `RECONCILING`. Ein überholter Auftrag in `QUARANTINED` bleibt dort
   (SPEC-225 Nr. 3 c)) und schreibt nicht; „vor seinem nächsten Schreibaufruf“ widerspricht dem nicht. SPEC-679 Nr. 2
   auditiert den Übergang. Ein belegter Entzug geht nicht verloren: SPEC-676 Nr. 1 e) (2) erhält ihn „auch in einer
   folgenden Ableitung“, Nr. 3 b) nennt den „mit dem überholten Auftrag noch offenen“ ausdrücklich.
4. **Zurückgehaltener, im Ziel fehlender Inhalt: richtig und widerspruchsfrei.** Kein geführter Bedarf verlangt ihn, ein
   Hinzufügen hätte keine Grundlage. „sein Fehlen ist keine Abweichung“ hält die Verifikation nach SPEC-677 Nr. 4 und
   die Drift nach SPEC-679 Nr. 1 stimmig. Ermittelt die Fachdomäne später einen Bedarf, leitet a) (3) neu ab.
5. **Q-2: behoben.**
6. **`Schärft:`** Gegenüber `main` (Merge-Basis `157e1baab`) geändert sind:
   - [LH-FA-63.a](../../spec/specification.md#lh-fa-63a--situationsklassifikation-des-vorab-abgleichs),
     SPEC-280, SPEC-674 Nr. 1, 2 und 4, SPEC-675 Nr. 1, 2 und 4 bis 6,
   - SPEC-676 Nr. 1, **2** und 3, SPEC-677 Nr. **1** bis 4, SPEC-678 Nr. 1 und 2, SPEC-679 Nr. 1 bis 3,
   - SPEC-680 Nr. 2, SPEC-681, SPEC-682 Nr. 1 und 3, ARC-222, ARC-223.

   Es fehlen genau die beiden fett gesetzten Stellen; der Vorschlag ist vollständig. Ohne eigene Kennung geändert sind
   der Einleitungssatz von §18b und die Zeile der Bibliothek unter „Security Invariants“ (dort ARC-222 und ARC-223).

   Der Entscheidungstext trifft unverändert zu; das Delta widerspricht keinem Satz. Er deckt die Erweiterungssperre aber
   nicht ab. Mit SPEC-676 Nr. 2 und SPEC-677 Nr. 1 im Feld deklarierte die ADR eine Wirkung, die ihre Entscheidung nicht
   nennt (S-1).

### Folge für den Operator

**Ja, er muss vor der Annahme eine Folge kennen, die in der freigegebenen Fassung R3 nicht stand:** Solange eine
Schutzmaßnahme ohne Beleg ist oder ihr ein lebender Bedarf widerspricht, erhält die ganze Ressource keine erweiternden
und keine neutralen Änderungen, auch nicht für unbeteiligte Mitglieder. Eine Frist gibt es nicht; allein die Fachdomäne
beendet die Sperre. `iam` ist nicht betroffen. Zu entscheiden ist die Breite (ganze Ressource) und ob die ADR die Regel
nennt. Auch die Ergänzung von `Schärft:` ändert den freigegebenen Text und gehört in dieselbe Vorlage.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| SPEC-676 Nr. 3 d) gegen SPEC-680 Nr. 2 und Nr. 3 (Restore, Freigabe) | geprüft, ohne Befund |
| SPEC-676 Nr. 1 g), Zusatz zur Erweiterungssperre | geprüft, ohne Befund |
| Text von `PRV-CT-42`, `-46`, `-48` in Spezifikation und `slice-541` | gleich (eigener Hash-Vergleich) |
| `PRV-CT-19` in `slice-541` | keine Fallzeile, dafür eine Bau-Zelle mit roter Mutation; ohne Befund |
| Decken-Regel in den neuen Spec-Zeilen | geprüft, keine ADR-, Slice- oder Wellen-Nennung |
| `docs/plan/adr/`, `spec/lastenheft.md`, `spec/architecture.md` | seit R3 `372fdb473` unverändert |
| `docs/plan/planning/` (Zeilen des Deltas) | geprüft, ohne Befund |

**Suchausdrücke:** `Erweiterungssperre`, `Konfliktsperre`, `überholt`, `ORDER_SUPERSEDED`, `SPEC-225`, `nacheinander`,
`beginnt erst`, `desiredVersion`.

**Nicht geprüft:** unveränderte Teile, Gates, Doku-Lauf und Produktläufe.

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 2 |
| LOW | 0 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Verhalten ohne Entscheidung zugesagt · Regel nur für einen Teil des Geltungsbereichs
ausgeschrieben · Aufbau eines Falls unvollständig.

## Verdikt

**Merge-blockierend:** nein — Q-1 und Q-2 sind behoben. S-1 ist kein Fehler der Spezifikation, gehört aber vor der
Annahme der ADR zum Operator. S-2 und S-3 gehen an den Verfasser oder in `slice-541`.

**Übergabe:** Die Findings gehen an den Verfasser des Entwurfs (Architect), S-1 über ihn an den Operator, die
Finding-Klassen zusätzlich in die Closure von `slice-573`. Der Report ersetzt keine Verifikation.
