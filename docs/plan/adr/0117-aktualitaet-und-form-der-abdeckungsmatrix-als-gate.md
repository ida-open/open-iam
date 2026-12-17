# ADR-0117: Aktualität und Form der Abdeckungsmatrix als Gate, ohne strengen Modus für Festlegungen ohne Nachweis

**Status:** Accepted

**Datum:** 2026-12-17

**Autor:** Claude (Architect)

**Supersedes:** [ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 4, soweit dort die
Befunde der Form allein im Werkzeug außerhalb von `make gates` stehen, und die Konsequenz „Kein Gate hält sie gleich“
zur Matrix im Repo; [ADR-0113](0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Nr. 4 letzter Satz und
[ADR-0114](0114-kennungen-aus-vertragsberichten-pruefen.md) Nr. 4 Satz „bleibt ein Diagnosewerkzeug außerhalb von
`make gates`“, je allein für die Prüfung nach Nr. 1 dieser ADR. Das schreibende Werkzeug, Exit 0 bei Festlegungen
ohne Nachweis und alle übrigen Zusagen der drei ADRs gelten fort.

**Bezug:** keine Anforderung des Lastenhefts; die Matrix ist ein Werkzeug der Entwicklung. Rahmen:
[ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) (Tag-Form, Erzeuger, erster
Re-Evaluierungs-Trigger), [ADR-0113](0113-existenz-von-stellen-in-abdeckungstags-pruefen.md),
[ADR-0114](0114-kennungen-aus-vertragsberichten-pruefen.md) (Formbefunde),
[ADR-0115](0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) (Integrationsnachweis je Einheit),
[ADR-0070](0070-eingecheckte-stempel-je-pruefeinheit.md) (Stempel und ihr Merge-Treiber),
[ADR-0102](0102-teststufen-unit-integration-e2e.md) (Integrationsstempel an der Slice-Closure),
[ADR-0109](0109-umzugsbilanz-als-gate.md) (Wegfall von Fällen als Gate)

**Schärft:** [`SPEC-545`](../../../spec/specification.md#7-festlegungen-der-harness-werkzeuge) Anm. 12 Nr. 4 bis 6
und die Zeile von `SPEC-545` in der Tabelle von §7. Die Spezifikation zieht im selben Commit nach, der das Prüfziel
anlegt: Vorher nennte sie ein Target, das es nicht gibt (`AGENTS.md` §4).

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md`
§Ziel-Form: ADR (MADR) und §Kernidee (Modul 4).

---

## Kontext

[ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) machte `make spec-abdeckung` zum Werkzeug
ohne strengen Modus und verlangte die Entscheidung darüber, sobald das Nachtaggen des Bestands geschlossen ist. Das
ist eingetreten. Drei Fragen stehen offen: ob die Matrix oder ihre Formprüfung ein Gate wird, welche Festlegungen
dafür eine eigene Klasse brauchen, und wie ein Gate eine eingecheckte Matrix erkennt, die nach einem Merge veraltet
ist. Dazu ist Alternative F3 der ADR-0111 (Mutationsproben als Beleg der Tags) zu wägen.

Gemessen (Architect, Stand `3744d2605`, `make test` und danach `bash tools/repo/spec-abdeckung.sh` im eigenen
Arbeitsbaum):

- Der Erzeuger endet mit Exit 0: 2383 Fälle mit Kennung, 488 Festlegungen ohne Nachweis, 0 Befunde, kein Hinweis.
  Er schreibt die eingecheckte Matrix byte-gleich neu; sie ist auf diesem Stand aktuell. Der Lauf dauert nach
  `make test` rund 6 s.
- Die eingecheckte Matrix führt 702 Festlegungen mit Fällen und 488 Positionen unter *Ohne Nachweis* (303
  `SPEC`-Kennungen, 147 Kriterien zu `LH-FA`, 38 `LH-QA`). Viele hängen an Produktpfaden, die noch nicht gebaut sind.
- Der Block *Integrationsnachweis je Einheit* hängt am Hash der Integrationsstempel. Dieser bindet den Quelltext der
  Einheit und `uname -s`/`uname -m`
  ([ADR-0115](0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) Nr. 4). Zwischen zwei Closures ist ein
  Integrationsstempel nach einer Codeänderung ungültig, ohne dass ein Gate rot wird
  ([ADR-0115](0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md), Konsequenzen).

Beobachtet:

- `BEO-ALL/erzeugte-matrix-nach-dem-merge-veraltet` (sechs Belege): Nach einem konfliktfreien Merge zeigt die Matrix
  auf `main` den Stand vor dem anderen Zweig. Sichtbar wurde es erst, als `make e2e-report` einen sauberen
  Arbeitsbaum verlangte, oder als Konflikt in der Matrix, den beide Seiten schreiben.
- `BEO-ALL/gate-ueber-rotem-bestand-ohne-entscheidung`: Ein Gate über rotem Bestand ohne vorherige Entscheidung
  über Umbau, Ausnahmen oder Carveout blieb ohne Träger.
- `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` (33 Belege): Ein Tag nennt eine Festlegung, deren Gegenstand der Fall
  nicht prüft. Jeder Beleg nennt als Quelle Review, Nachschau oder Verifikation vor einer Closure; keiner einen
  Fund nach der Closure des Slice, der den Tag setzte.

Annahmen, mit denen die Entscheidung kippt:

- `make gates` fährt `make test` mit Ergebnis `PASS` vor dem Prüfziel; Herkunft und Berichte der Vertragsfälle
  liegen danach vor ([ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 3).
- Der Erzeuger ist bei gleichem Eingang byte-gleich (`SPEC-545` Anm. 12 Nr. 3), auch ohne den Integrationsblock.

## Entscheidung

Wir wählen **ein Prüfziel in `make gates`, das die Matrix ohne den Integrationsblock neu erzeugt und mit der
eingecheckten vergleicht und jeden Formbefund rot macht; Festlegungen ohne Nachweis bleiben Hinweis; sechs Klassen
für die Zuordnung dieser Festlegungen, ohne Eingang in die Matrix; keine Mutationsproben als Beleg der Tags**
(a: A3, b: B1, c: C1, d: D1).

1. **Prüfziel (a, Frage 1 und 3).** `make spec-abdeckung-check` in `repo.mk`, in `make gates`, nach `make test`
   wie `make spec-abdeckung`. Es fährt `tools/repo/spec-abdeckung.sh` in einem Prüfmodus mit denselben Eingängen und
   derselben Erkennung.
   - a) **Ausgaben:** Die Fallliste entsteht wie bisher unter `build/spec-abdeckung/`. Die erzeugte Matrix entsteht
     unter `build/spec-abdeckung/`; `docs/developer/spec-abdeckung.md` schreibt der Prüfmodus nie.
   - b) **Vergleich:** Erzeugte und eingecheckte Matrix werden byteweise verglichen, beide ohne den Block
     *Integrationsnachweis je Einheit* (von seiner Überschrift bis vor die nächste Überschrift gleicher Ebene). Der
     Prüfmodus ruft den Hash der Integrationsstempel nicht und schreibt den Block nicht.
   - c) **Exit:** 1 bei jedem Formbefund nach `SPEC-545` Anm. 12 Nr. 4 und bei einer Abweichung nach b). Die
     Abweichung ist ein Befund `docs/developer/spec-abdeckung.md:<zeile>: matrix-veraltet` mit der ersten
     abweichenden Zeile der eingecheckten Matrix (bei fehlender Datei Zeile 1); der Lauf nennt `make spec-abdeckung`
     als Abhilfe. Entsteht wegen `matrix-linkziel-ungueltig` keine Matrix
     ([ADR-0114](0114-kennungen-aus-vertragsberichten-pruefen.md) Nr. 3), entfällt der Vergleich: Die Befundmenge
     ist genau die der Formbefunde, ohne `matrix-veraltet`. Exit 2 wie beim Werkzeug, mit Vorrang. Exit 0 auch mit
     Festlegungen ohne Nachweis und mit Hinweisen.
   - d) **Selbsttest:** `make spec-abdeckung-selbsttest` bekommt Beispiele für gleiche, abweichende, fehlende und
     allein im Integrationsblock abweichende Matrix, für einen Formbefund im Prüfmodus und für einen Linkbefund
     ohne erzeugte Matrix (Befundmenge ohne `matrix-veraltet`), dazu Mutationen am Vergleich und am Ausschnitt des
     Blocks.
2. **Merge (a).** Die Matrix bekommt in `.gitattributes` den Merge-Treiber von `stempel/`: Ein Konflikt behält die
   eigene Seite. Aufgelöst wird nie von Hand, sondern durch `make spec-abdeckung`; das Prüfziel macht den Merge rot,
   bis das geschehen ist.
3. **Kein strenger Modus für Festlegungen ohne Nachweis (b, Frage 1).** Eine Festlegung unter *Ohne Nachweis* ist
   kein Befund, weder im Werkzeug noch im Prüfziel. Der Block bleibt Arbeitsliste.
4. **Klassen (c, Frage 2).** Wer eine Position unter *Ohne Nachweis* einem Träger zuordnet, wählt genau eine dieser
   sechs Klassen. Jede Klasse hat eine Trägerform:
   - a) **Test:** Der Code ist gebaut; ein Fall fehlt. Träger ist ein Slice, der den Fall schreibt.
   - b) **Produkt:** Der Code ist nicht gebaut; der Fall kommt mit dem Bau. Träger ist der Produkt-Slice.
   - c) **Spec-Lücke:** Kein Satz der Spezifikation oder des Lastenhefts ist so geschrieben, dass ein Fall ihn
     prüfen kann. Träger ist ein Slice an den Architect, beim Lastenheft der Weg über den Change Request.
   - d) **Gate:** Ein Gate oder Werkzeug von `make gates` hält die Festlegung, kein Testfall. Träger ist sein
     Target, genannt mit Namen und mit seiner Zeile in `harness/README.md` §Sensors; der Grund nennt die Prüfung,
     die die Festlegung hält.
   - e) **Verfahren:** Eine Handlung außerhalb von Test und Gate hält die Festlegung (Review, Abnahme, Abgleich mit
     einer Norm). Träger ist die Stelle, die die Handlung vorschreibt, genannt mit ihrer Kennung (`SPEC-*`,
     `LH-*`) oder mit Datei und Abschnitt (`AGENTS.md`, ein Skill unter `.harness/skills/`).
   - f) **Zurückgezogen:** Die Spezifikation oder das Lastenheft führt die Stelle als zurückgezogen; die Kennung
     bleibt vergeben, eine Festlegung gibt es nicht mehr. Ein Träger entfällt; die Zuordnung nennt den Status mit
     dem Link auf die Überschrift der Stelle.

   Einen Slice als Träger nennt die Zuordnung erst, wenn er die Position annimmt (Bezug oder Berührte Spec-Stellen
   und DoD). Target und Stelle nehmen nichts an; sie werden mit Kennung genannt und müssen bestehen. Test, Produkt
   und Spec-Lücke sind Zustände auf dem Weg zu einem Fall; Gate, Verfahren und Zurückgezogen bleiben. Die Matrix
   führt keine dieser Klassen und liest keine Zuordnung. *Festlegungen eines Werkzeugs* bleiben, wie sie sind.
5. **Urteil über den Tag (d, F3).** Ob ein Fall die Festlegung seines Tags prüft, urteilt weiter das Review
   ([ADR-0111](0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 6,
   [ADR-0113](0113-existenz-von-stellen-in-abdeckungstags-pruefen.md) Nr. 4). Mutationsproben werden kein Beleg der
   Tags.
6. **Bestand.** Der Slice, der das Prüfziel baut, misst vor dem Einhängen in `make gates` den Bestand: Formbefunde
   und Abweichung der Matrix auf dem Stand seines Starts. Eine veraltete Matrix erzeugt er im selben Slice neu;
   das ist kein roter Bestand, der eine Ausnahme braucht. Ein Formbefund im Bestand geht vor dem Einhängen an den
   Menschen.

## Verglichene Alternativen

**a) Aktualität der eingecheckten Matrix**

| Option | Pro | Contra |
|---|---|---|
| A1 — nichts tun, Prosa-Regel an der Closure | Kein Bau, keine Gate-Zeit | Sechs Belege trotz Regel; die Veraltung zeigt erst ein späterer Lauf |
| A2 — Prüfziel vergleicht die ganze Matrix | Kein Ausschnitt; jede Zeile gilt | Rot nach jeder Codeänderung an einer Integrationseinheit und auf anderer Plattform; Integrationsstempel gelten erst an der Closure ([ADR-0102](0102-teststufen-unit-integration-e2e.md) Nr. 4 a)) |
| **A3 — Prüfziel vergleicht die Matrix ohne Integrationsblock (gewählt)** | Fängt jeden veralteten Tag, jede neue Festlegung und jeden geänderten Anker; unabhängig von Plattform und Integrationsstempeln | Der Integrationsblock bleibt Stand seines Commits; die Gate-Zeit wächst um einen Lauf des Erzeugers |
| A4 — Matrix nicht einchecken, nur unter `build/` | Kann nicht veralten | Lesbar nur nach `make test`; Links aus Planung und Welle zeigen ins Leere; `make e2e-report` und [ADR-0115](0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md) bauen auf der eingecheckten Matrix |
| A5 — Hash der Eingänge im Kopf der Matrix | Billiger Vergleich ohne Erzeugen | Zweite Definition der Eingänge neben dem Erzeuger, die gegen ihn driftet; der Erzeuger läuft trotzdem, um die Matrix zu schreiben |

**b) Strenger Modus für Festlegungen ohne Nachweis**

| Option | Pro | Contra |
|---|---|---|
| **B1 — kein strenger Modus (gewählt)** | Kein Gate über 488 roten Positionen; keine Ausnahmeliste | Eine Festlegung, die ihren einzigen Fall verliert, fällt allein im Diff der Matrix auf |
| B2 — strenger Modus mit Ausnahmeliste aller Positionen | Neue Festlegungen ohne Fall werden sofort rot | Die Liste kopiert die Matrix; jede neue Festlegung der Spezifikation braucht einen Eintrag, bevor ihr Bau-Slice existiert |
| B3 — Sperrklinke: eine Festlegung mit Fall auf der Basis darf ihn nicht verlieren | Nicht rot über dem Bestand; fängt verlorene Tags | Kein Beleg, dass Tags verloren gehen; den Wegfall von Fällen hält schon `make umzugsbilanz` ([ADR-0109](0109-umzugsbilanz-als-gate.md)) |

**c) Klassen der Festlegungen ohne Nachweis**

| Option | Pro | Contra |
|---|---|---|
| **C1 — sechs Klassen mit Trägerform für die Zuordnung, nicht in der Matrix (gewählt)** | Jede Position bekommt einen Träger oder ihren Status; kein Bau am Werkzeug | Die Zuordnung steht neben der Matrix, nicht in ihr |
| C2 — Klassen als Liste, die die Matrix liest | Ein späterer strenger Modus hätte seine Ausnahmen schon | Pflege einer zweiten Liste, bevor ein strenger Modus entschieden ist |
| C3 — nur die bestehende Klasse *Festlegungen eines Werkzeugs* | Nichts Neues | Review, Abnahme und Produkt-Slices haben keinen Ort; die Zuordnung presst sie in Test oder Spec-Lücke |

**d) Beleg, dass ein Fall die Festlegung seines Tags prüft**

| Option | Pro | Contra |
|---|---|---|
| **D1 — Urteil im Review, wie bisher (gewählt)** | Liest Tag gegen Wortlaut der Festlegung; jeder der 33 Belege wurde so vor einer Closure gefunden | Prosa-Regel allein hält die Klasse nicht; jeder Fund kostet eine Nachschau |
| D2 — Mutationsproben je Modul (F3) | Findet Fälle ohne wirksame Prüfung | Eine Mutante trägt keine Kennung einer Festlegung: Ein Fall, der irgendeine Mutante tötet, bestünde, auch wenn er eine andere Stelle prüft als sein Tag — die Klasse der 33 Belege; neue Abhängigkeit, Speicher und Laufzeit je Modul |
| D3 — Mutation je Tag von Hand im Review | Gezielt an der Stelle der Festlegung | Gilt schon als Mittel des Reviews, wo die Welle es verlangt; als Pflicht für jeden Tag zu teuer |

## Konsequenzen

- Positiv: Eine nach dem Merge veraltete Matrix ist auf dem Stand rot, der sie veraltet; der Lauf nennt Zeile und
  Abhilfe. Nach `make hooks-install` hält ein Konflikt in der Matrix den Merge nicht
  mehr auf.
- Positiv: Formbefunde werden rot, bevor ein Zweig nach `main` geht, nicht erst beim nächsten Lauf des Werkzeugs.
- Negativ, akzeptiert: Jeder Slice, der Tags, Fälle, Lastenheft oder Spezifikation ändert, erzeugt die Matrix neu und
  committet sie; auch ein Slice, der allein eine `SPEC`-Kennung anlegt.
- Negativ, akzeptiert: Der Block *Integrationsnachweis je Einheit* zeigt den Stand des Commits, der die Matrix
  zuletzt schrieb. Grund: Integrationsstempel gelten erst an der Closure und hängen an der Plattform; ein Gate auf
  dem Block wäre zwischen zwei Closures rot, ohne dass etwas zu tun ist.
- Negativ, akzeptiert: Die Gate-Zeit wächst um einen Lauf des Erzeugers nach `make test`, gemessen rund 6 s.
- Negativ, akzeptiert: Eine Festlegung, die ihren einzigen Fall verliert, wird kein Befund; sie erscheint im Diff
  der Matrix unter *Ohne Nachweis* und fällt im Review auf.
- Negativ, akzeptiert: Die Klasse der falschen Tags bleibt beim Review; die Matrix zählt einen Tag, den der Fall
  nicht prüft.
- Lastenheft: Ein Change Request ist nicht nötig.
- Folgepflicht (Implementer, Bau-Slice): Prüfmodus, Target, Eintrag in `.gitattributes`, Beispiele und Mutationen
  des Selbsttests, `SPEC-545` mit Historienzeile, Zeile in `harness/README.md` §Sensors und
  `harness/sensors/spec-abdeckung.md` im selben Commit.

## Fitness Function (falls maschinell prüfbar)

| Tooling | Regel | Make-Target (Soll, [`SPEC-136`](../../../spec/specification.md#spec-136--zielbild-der-gates)) |
|---|---|---|
| Prüfmodus des Erzeugers | Formbefund oder abweichende Matrix ohne Integrationsblock ist Exit 1 | `make spec-abdeckung-check` (in `make gates`) |
| Gestellte Bäume und Mutationen | Gleiche, abweichende, fehlende und allein im Integrationsblock abweichende Matrix; jede Mutation am Vergleich rot | `make spec-abdeckung-selbsttest` (in `make gates`) |
| Grenze, kein Gate | Klasse und Träger einer Position ohne Nachweis; ob ein Fall seinen Tag prüft: Review | — |

## Re-Evaluierungs-Trigger

Erneut prüfen, wenn

- eine Ergebnisnotiz einer Welle für jede Position unter *Ohne Nachweis* eine Klasse nach Nr. 4 und einen Träger
  nachweist. Dann ist der strenge Modus für diese Positionen zu entscheiden: ob Gate, Verfahren und Zurückgezogen eine
  Liste bekommen, die die Matrix liest (C2), und ob eine neue Position ohne Klasse ein Befund wird;
- ein Review oder eine Verifikation eine Festlegung findet, die ihren einzigen Fall verlor, ohne dass ihr Plan es
  nannte — ein Beleg im Beobachtungs-Register. Dann ist B3 zu wägen;
- eine Evidence-Datei von `BEO-ALL/tag-nennt-mehr-als-der-fall-prueft` als Quelle einen Lauf nach der Closure des
  Slice nennt, der den Tag setzte. Dann hält das Review die Klasse nicht mehr, und D2 oder D3 sind zu wägen;
- eine Entscheidung zur Laufzeit von `make gates` das Prüfziel als Anteil nennt, der zu kürzen ist;
- das Format der Matrix einen weiteren Block bekommt, dessen Inhalt nicht allein aus Quelltext, Spezifikation,
  Lastenheft und den Ablagen von `make test` folgt.

## Geschichte

| Datum | Ereignis | Verweis |
|---|---|---|
| 2026-12-17 | Proposed | [Slice 485](../planning/in-progress/slice-485-strengen-modus-der-abdeckung-der-festlegungen-entscheiden.md) |
| 2026-12-17 | Accepted | Architect; kein Gate über rotem Bestand, keine Lockerung (Nr. 6) |

Nach `Accepted` wird diese Datei **nicht mehr inhaltlich überschrieben**.
Spätere Korrekturen oder Schärfungen entstehen als neue ADR mit
`Supersedes ADR-NNNN` (Baseline-Regelwerk `modul-04-adrs.md`
§Hard Rule für Accepted-ADRs).
