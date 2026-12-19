# Review-Report: slice-558 — 2026-12-19 (Prüfung des Neuentwurfs ADR-0125)

**Review-Art:** Design-Review vor der Vorlage an den Operator. Geprüft wird der Neuentwurf von
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) („wachsende Urhebermenge
je gelesenem Stand“) gegen Lastenheft, Spezifikation, die angenommenen ADRs und `AGENTS.md`, dazu die Zeilen F01/F02
in slice-558 §3 und §6. Unabhängiger Lauf in frischem Kontext; vierte Runde zu dieser Entscheidung.

**Gegenstand:** Commit `aa4ac2993` auf dem Zweig `slice-558` (liegt nicht auf `main`), gelesen mit `git show` am Stand
`aa4ac2993`: [ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) (`Proposed`),
ADR-Index und slice-558 §3 (F01, F02) und §6 (F01/F02). Die Spezifikation ist am
selben Commit gelesen; die ungesicherten Änderungen anderer Läufe im Arbeitsbaum sind nicht Gegenstand.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 (`3ec2742b8`) ·
**Modell:** claude-opus-5-5 · **Datum:** 2026-12-19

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

- Vorbericht `2026-12-18-slice-558-adr-0125-pruefung.md` (Q-1 bis Q-10)
- [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) a) bis l) vollständig, besonders g) und h);
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
- `SPEC-386` Nr. 8 und 9; `SPEC-401` Nr. 4; `SPEC-402` Nr. 1 bis 9; `SPEC-441` Nr. 4 a) bis f); `SPEC-460` Nr. 3;
  `SPEC-462` Nr. 2 bis 6; `SPEC-465` Nr. 4; `SPEC-340` Nr. 1 bis 4; `SPEC-309` Nr. 3 und 8; `SPEC-406`
- [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md),
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) (`Accepted`),
  [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) (`Accepted`)
- `AGENTS.md` §3 (Hard Rules, besonders §3.5 und §3.9)

---

## Durchgerechnete Abläufe

Jeder Ablauf ist gegen den Wortlaut der ADR gerechnet, nicht gegen ihre Absicht. „Menge(S, v)“ ist die Urhebermenge
des Stands S zur Version v nach Nr. 2.

**A-1 — Beispiel 1 der Bedrohung, mit Ersetzen und Löschen (hält).**
1. P2 legt an der eigenen Identität I die Relation `x_abteilung` → Abteilung B an. `RelationStore.insert` nimmt das
   `CauseSet` {P2} und vereinigt es in den Träger (I, `x_abteilung`) (Nr. 5 b)).
2. P3 entfernt die Relation und legt sie neu an; der Träger wird zweimal vereinigt, nichts ersetzt (Nr. 2 c)).
3. P1 ändert `standort` an I; das Ereignis löst die Instanz mit den Urhebern {P1} aus.
4. Der Schritt liest über den Pfad `x_abteilung` das Attribut `zielrolle` an B. Nr. 3 bringt Menge(I/`x_abteilung`)
   ∋ P2, P3 und Menge(B.`zielrolle`) mit.
5. `ASSIGN_ROLE` an I mit den Urhebern {P1, P2, P3, …}: `OWN_ADVANTAGE_REJECTED` (`SPEC-309` Nr. 3 h)).
Ergebnis: fail-closed. Ebenso, wenn B gelöscht wird: `ObjectStore.delete` meldet `OBJECT_REFERENCED`, solange eine
Relation besteht (`SPEC-441` Nr. 4 c)); das Entfernen läuft also über `RelationStore` und vereinigt.

**A-2 — Eigenänderung der Instanz unter dem Kandidaten O (fail-open, W-1).**
1. U setzt `zielrolle` an Abteilung B (das Modell liest den Wert nicht; keine Prüfung nach h)). I ist Us Identität
   mit `x_abteilung` → B.
2. V ändert `abteilung_kurz` an I; `ObjectChanged.v2` mit {V} löst eine Instanz aus; Ereignisversion e.
3. Schritt 1, `APPLY_COMMAND` `UPDATE_OBJECT` an I: `wunschrolle := attr(path [x_abteilung], zielrolle)`. Urheber
   der Wirkung nach Nr. 3 a): {V} ∪ Menge(I/`x_abteilung`) ∪ Menge(B.`zielrolle`) ∋ U. Die Prüfung auf eigene Vorteile
   besteht, weil das Modell `wunschrolle` nicht liest. Version e+1 trägt diese Urheber als Herkunft.
4. Schritt 2, `APPLY_COMMAND` `ASSIGN_ROLE`, `identityId := $id`, `roleId := wunschrolle`. Kandidaten nach `SPEC-401`
   Nr. 4: O = e, ergänzt um die belegte Eigenänderung e+1; N = gesperrte Version e+1.
5. Nr. 3 b): O liest „die Mengen zur Ereignisversion“. Menge(I.`wunschrolle`, e) enthält Schritt 1 nicht; die
   Klammer der ADR erklärt, die Eigenänderung trage allein die Urheber der Instanz. Die Pfadlesung aus Schritt 1 steht
   nicht in `reads` des Belegs (`SPEC-441` Nr. 4 f) (3): allein direkte Lesungen am auslösenden Objekt). O trägt {V}.
6. N trägt Menge(I.`wunschrolle`, e+1) ∋ U. Weg und Befehlsfelder von O und N sind gleich, also wirkt O
   (`SPEC-401` Nr. 4 c)); wäre N zuerst gewählt, wiese die Prüfung N ab und der Schritt nähme O (Nr. 4 d)).
7. `ASSIGN_ROLE` an I mit {V}: besteht. U erhält die Rolle aus der eigenen, nicht geprüften Änderung.

**A-3 — Gespeichertes berechnetes Attribut (fail-open, W-2).**
1. An Us Identität I ist `c` berechnet als `if(flag, x, y)`. `flag` ist falsch.
2. U setzt `x` (vom Modell nicht gelesen). Der Neuberechnungsauftrag mit {U} ergibt denselben Wert von `c`; die
   gespeicherte Form von `c` ändert sich nicht, Nr. 2 a) zählt die Transaktion für `c` nicht. Der offene Eintrag von U
   entfällt mit dem Abschluss des Auftrags (`SPEC-386` Nr. 8 e)).
3. V setzt `flag`. Der Auftrag trägt {V} (`SPEC-386` Nr. 8 b)); seine Prüfung läuft mit {V} und den dann offenen
   Einträgen, U ist nicht darunter. Zurückgeschrieben wird `c = x`; Version mit Herkunft {V}.
4. Eine Instanz reagiert und liest `c`. Menge(I.`c`) = Anlage ∪ {V}; Nr. 3 bringt allein diese mit. Nr. 3 kennt die
   Eingaben eines berechneten Attributs nur, wenn die Auswertung es selbst berechnet (`SPEC-340` Nr. 3 d)).
5. `ASSIGN_ROLE` nach `c` an I mit {V, …}: besteht. U gewinnt durch die eigene Änderung von `x` eine Rolle. Genau diesen
   Fall nennt [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g): „wenn ein Prozess auf einen
   berechneten Wert reagiert, in den selbst gesetzte Angaben gemeinsam eingehen … gewinnt sie auch dann nicht“.

**A-4 — `unknown` über `DELETE_RELATION` in ein neues Objekt (hält).**
1. Instanz J liest einen Bestandsstand (`unknown`); J darf allein entziehen (`SPEC-402` Nr. 8).
2. J entfernt die Relation `sperre` an einem nach der Einrichtung angelegten Objekt X. Nr. 4 a) vereinigt `unknown`
   in den Träger (X, `sperre`).
3. Instanz K liest später über `sperre` an X, `BRANCH` „keine Sperre“ → `ASSIGN_ROLE`. Nr. 3 a) nimmt das
   Regelresultat mit `unknown` mit; `ASSIGN_ROLE` endet mit `CAUSES_MISSING` in `FAILED`.
Ergebnis: fail-closed; die Folge steht in Nr. 4 a), in den Konsequenzen (iii) und in §6 Frage 2 Quelle (3).

**A-5 — Bestätigen eines Ruheeintrags (hält im Wortlaut, Durchsetzung W-4).**
1. Ps Vorgesetzte M tritt aus; `SPEC-340` Nr. 1 a) schreibt einen Ruheeintrag zu (P, `identity_manager`, M). Nr. 2 b)
   vereinigt die Urheber des Übergangs in den Träger (P, `identity_manager`).
2. Nach Ms Rückkehr bestätigt Q den Eintrag; die Relation wirkt wieder. Nr. 2 b) zählt das Bestätigen, Q kommt in den
   Träger.
3. Ein Schritt liest über `identity_manager` an P; Q steht in der Menge. Ergebnis: fail-closed, sofern der
   Schreibweg des Ruheeintrags den Träger tatsächlich ruft (W-4).

**A-6 — Mandanten (hält).** Zwei Mandanten führen dieselbe Objekt- und Relationsartkennung. Der Träger ist je Mandant,
Quelle und Art bestimmt (Nr. 5 b)), die Historie ist mandantengebunden (`SPEC-441` Nr. 4 f) (1), `SPEC-300` Nr. 5),
und der Port-Contract-Fall prüft die Trennung. Kein Urheber wandert über die Mandantengrenze, keiner geht verloren.

**A-7 — Pseudonymisierter gleicher Wert nach Schlüsselwechsel (hält).** U setzt `a`; ein Lauf der Pseudonymisierung
schreibt die Form unter neuem Schlüssel (`OPERATION`, `actors` ggf. leer); V schreibt denselben Klartext. Jede
abweichende Form fügt hinzu (Nr. 2 a)); U bleibt in jedem Fall. Q-3 ist geschlossen.

## Ergebnis je Prüffrage

| Frage | Ergebnis | Grund |
|---|---|---|
| (1) fail-closed? | Befund | Ersetzen, Löschen, `DELETE_RELATION`, neue Objekte, Ruheeinträge, Regelresultate, Mandanten und Schlüssellagen: hält (A-1, A-4 bis A-7). Fail-open: Kandidat O über eine Eigenänderung (A-2, W-1) und gespeicherte berechnete Attribute (A-3, W-2). Lücken in der Festlegung: Lesereihenfolge der Kantenmenge (W-3), Durchsetzung am Ruheeintrag (W-4), Ausnahme des Befehls-Handlers (W-5). |
| (2) Q-1 bis Q-10 | hält mit Rest | Q-1 (Nr. 3 und 3 b)), Q-2 (Nr. 4 a), §6 Quelle (3)), Q-3 (Nr. 2 a)), Q-4, Q-5 (Nr. 2 b)), Q-6, Q-7 (Nr. 4 b)) und Q-10 (Nr. 5 a)) sind geschlossen. Q-8 und Q-9 stehen in §6 F03 unverändert (W-9); die ADR verweist zu Recht auf die andere Frage. |
| (3) wiederkehrende Klassen | Befund | Quantor enger als die Grundmenge: W-1 (O liest nicht die Version, die er verwendet), W-2 (Stand eines berechneten Attributs ohne seine Eingaben). Ausnahme weiter als ihre Begründung: W-5. Aufrufer, der den Vertrag nicht ruft: W-4. Schärft-Feld: W-7. Mandantenfall: ohne Befund (A-6). Lastenheft-Punkt: ohne Befund; zur Lesart W-8. |
| (4) Schärfung von [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | hält | Die ADR fügt den Urhebern beider Kandidaten Summanden hinzu und lässt Bildung, Wahl, hinzugekommene Identität, Fallback, Wegwechsel und Folgeinstanz unverändert. [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) nennt im Kontext die über Relationen gelesenen Objekte als „getrennte Regeln“ und schließt weitere Urheber nicht aus; keine ihrer Festlegungen wird aufgehoben. Die Wirkung (mehr Abweisungen von O) steht in den Konsequenzen und in §6 Frage 3. Kein Verstoß gegen §3.5. |
| (5) Fitness Function und Trigger | hält mit Befund | Die Targets bestehen (`make e2e-embedded`, `make contract-test`, `make test`), die Mutationen sind benannt, der Trigger ist beobachtbar. Es fehlen Fälle zu W-1 bis W-6 (dort genannt) und zum Entfernen eines Ruheeintrags ohne Bestätigen (W-4). |

## Findings

Jedes Finding folgt dem **§Output-Schema des Reviewer-Skills**. Quelle der Spalten:
`v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| W-1 | HIGH | Nr. 3 b) lässt O die Mengen „zur Ereignisversion“ lesen und begründet das mit „seine Eigenänderungen tragen die Urheber der Instanz“. Nach Nr. 3 a) trägt eine Eigenänderung aber zusätzlich die Mengen der Werte, die ihr Schritt las, und O verwendet ihren Wert. Liest der schreibende Schritt über einen Pfad (nicht in `reads` des Belegs, `SPEC-441` Nr. 4 f) (3)), fehlen diese Urheber in O; bei gleichen Kandidaten wirkt O (`SPEC-401` Nr. 4 c)), sonst nach Abweisung von N ebenfalls (Nr. 4 d)). Ablauf A-2: U erhält die Rolle aus der eigenen, nicht geprüften Änderung von `zielrolle`. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), Halbsatz „gewinnt sie auch dann nicht“; `SPEC-401` Nr. 4 a) bis d) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „seine Eigenänderungen tragen die Urheber der Instanz, die nach a) schon zählen“ | nein — die Fitness Function hat keinen Fall, in dem eine Eigenänderung einen über einen Pfad gelesenen Wert in eine von O gelesene Position schreibt | Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren |
| W-2 | HIGH | Die Menge eines gespeicherten berechneten Attributs enthält nach Nr. 2 a) allein die Urheber der Transaktionen, die seine Form änderten; das Zurückschreiben trägt die Ursachen seines Auftrags (`SPEC-386` Nr. 8 b)), nicht die Mengen seiner Eingaben. Eine eigene Eingabeänderung, die den Wert zunächst nicht ändert, geht verloren, sobald eine fremde Änderung sie wirksam macht. Nr. 3 deckt nur das Selbstberechnen nach `SPEC-340` Nr. 3 d). Ablauf A-3. Der Halbsatz, auf den die Lesart sich stützt, nennt gerade diesen Fall; `SPEC-386` Nr. 8 b) und `SPEC-404` stehen nicht in `Schärft:`. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g), „wenn ein Prozess auf einen berechneten Wert reagiert, in den selbst gesetzte Angaben gemeinsam eingehen“; `SPEC-402` Nr. 9 i) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Berechnet die Auswertung ein berechnetes Attribut selbst“ | nein — kein Fall liest ein gespeichertes berechnetes Attribut, dessen Eingabe die begünstigte Person ohne Wertänderung gesetzt hat | Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren |
| W-3 | MEDIUM | Eine Kantenmenge hat keine Version; Nr. 3 bindet ihre Menge an „die Version, die sie liest“, und keine Stelle legt fest, dass der Träger im selben Lesestand oder nach den Relationen gelesen wird. Ein Prozessschritt sperrt allein das auslösende Objekt (`SPEC-441` Nr. 4 f) (1)), Isolation ist nicht festgelegt. Liest der Bau zuerst den Träger und dann `bySource`, sieht er eine dazwischen festgeschriebene Relation von P2 ohne P2 in der Menge. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); `SPEC-441` Nr. 4 b) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „bringt die Menge seines Stands zu der Version mit, die sie liest“ | nein — die Fälle laufen mit erzwungener Reihenfolge, keiner nebenläufig | Lesestand eines unversionierten Trägers nicht festgelegt |
| W-4 | MEDIUM | `RelationStore` vereinigt selbst und lässt keinen Aufrufer vorbei; für Ruheeinträge steht allein „ein Ruheeintrag vereinigt über den Träger“. Ruheeinträge schreiben die IAM-Module über `MutationParticipant`, `DormancyRecorder` und `DormancyPort.confirm` (`SPEC-340` Nr. 1 und 1 d)), nicht über einen Port in `blf-api`, der das `CauseSet` als Pflichtangabe nimmt. Ein Schreibweg, der den Träger nicht ruft, macht eine ruhende Relation wirksam, ohne dass der Bestätigende in die Menge kommt (A-5). Der Port-Contract-Fall nennt Anlegen, Erneuern und Bestätigen, nicht das Entfernen, das Nr. 2 b) ebenfalls zählt. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); `SPEC-340` Nr. 1 und 5 c) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „ein Ruheeintrag vereinigt über den Träger“ | nein — ein Vertragsfall am Port sieht keinen Aufrufer, der den Träger auslässt | Aufrufer, der den Vertrag nicht ruft |
| W-5 | MEDIUM | Nr. 3 a) zählt die Werte, von denen „Wirkung oder Erreichen“ abhängen; Nr. 3 c) nimmt Lesungen eines Befehls-Handlers aus, die prüfen, ob die Wirkung „zulässig ist“, weil sie „weder Begünstigten noch Wert“ wählen. Eine Zulässigkeitsprüfung entscheidet aber, ob die Wirkung eintritt. Beispiel: U beendet selbst eine Rolle A, die mit B in Funktionstrennung steht (`SPEC-309` Nr. 3 g)); danach weist die Instanz aus Vs Ereignis U die Rolle B zu, die vorher mit `SOD_CONFLICT` scheiterte. Unter der Lesart der ADR hat Us eigene Änderung die Wirkung ausgelöst. Für „schon besteht“ trägt g) die Ausnahme; für „zulässig“ fehlt Begründung, Grenze oder Fall. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g); `SPEC-309` Nr. 3 b) bis g) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „die nur prüfen, ob die bestimmte Wirkung schon besteht oder zulässig ist“ | nein | Ausnahme weiter als ihre Begründung |
| W-6 | MEDIUM | Nr. 4 macht „eine Kantenmenge ohne Träger“ zu `unknown`, und Nr. 5 b) führt den Träger je Quelle und Relationsart. Fügt eine spätere Schemaversion einem Typ eine Relationsart hinzu, hat jedes schon bestehende Objekt dafür keinen Träger. Ob die Menge dann `unknown` ist (Nr. 4, dauerhaft nach Nr. 2 c)) oder mit den Urhebern der Anlage beginnt (Fitness Function „beginnt mit den `causes` der Anlage“), muss der Bau raten. Unter der ersten Lesart scheitert nach dem ersten Release jeder Prozess, der die neue Art an einem alten Objekt liest, dauerhaft; diese Quelle von `unknown` fehlt in den Konsequenzen und in §6 Frage 2, die der Operator annehmen soll. | `SPEC-402` Nr. 8; [LH-FA-07](../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „eine Kantenmenge ohne Träger“ | nein | Folge der Operator-Wahl unvollständig dargestellt |
| W-7 | LOW | Nr. 3 a) erweitert die Urheber von `EMIT_EVENT` um die Mengen der gelesenen Werte. `SPEC-386` Nr. 8 d) legt fest, dass Ereignisse aus `EMIT_EVENT` „die Ursachen … ihrer Instanz“ tragen; die Stelle steht nicht in `Schärft:` und nicht in der Folgepflicht (dort allein Nr. 8 c)). | Maintainability; `SPEC-386` Nr. 8 d) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Urheber einer Wirkung (Befehl, Activity samt ihren `ProcessCommands`, `EMIT_EVENT`)“ | nein | Schärft-Feld deckt bewegte Stellen nicht |
| W-8 | INFO | Die Lesart stützt den Halbsatz „gewinnt sie auch dann nicht“ auf berechnete Werte und erklärt die Übertragung auf gelesene Werte zur Lesart. Der Satz in g) nennt zwei Fälle („… gemeinsam eingehen, oder eine frühere eigene Änderung nicht auf eigene Vorteile geprüft wurde“); der zweite ist nicht auf berechnete Werte beschränkt. Die Lesart ist damit enger begründet als nötig; das Ergebnis ändert sich nicht. Zuständig: Architect. | [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g) | `docs/plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md` · „Der Halbsatz steht im Zusammenhang berechneter Werte“ | nein | Lesart enger begründet als der Wortlaut |
| W-9 | LOW | Q-8 und Q-9 der Abschlussprüfung stehen unverändert: §6 F03 belegt die Lease von `PSEUDONYMIZATION_RUN` weiter mit `SPEC-241` Nr. 3 a), und die Zeile „übrige Arbeiten“ nennt die Arbeiten aus `SPEC-486` und `SPEC-531` weiter nicht. Sie betreffen F03, nicht diese ADR. | Maintainability | slice-558 §6 · „ja (`SPEC-241` Nr. 3 a))“ | nein | Falsche Stelle zitiert |
| W-10 | LOW | §6 Frage 1 nennt die empfohlene Lesart „(B)“, die ADR nennt den Vorentwurf „B'“ und die Lesarten „A, C oder diese“; Option A und C der ADR sind zugleich Lesarten A und C des Plans. Wer die Frage beantwortet, liest zwei B für verschiedene Dinge. | Maintainability | slice-558 §6 · „(B) Jede gelesene Änderung löst aus.“ | nein | Kennung doppelt belegt |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Nr. 1 gegen `SPEC-460` Nr. 3 | geprüft, ohne Befund: In einer Prozessdefinition ist `source` allein `resource`, `name` eine `attributeId` oder `$id`, `path` vorwärts; Activities liefern kein Ergebnis (`SPEC-462` Nr. 5 d)); weitere Leseformen gibt es nicht |
| Nr. 2 a) Position, auch pseudonymisiert und nach Schlüsselwechsel | geprüft, ohne Befund außer W-2: jede abweichende Form fügt hinzu, keine entfernt (A-7); §3.9 ist nicht berührt, weil der Vergleich nur hinzufügen kann |
| Nr. 2 b) Kantenmenge: Anlegen, Entfernen, Löschen, Ruheeintrag am Ziel | geprüft, ohne Befund außer W-3, W-4 und W-6: das Löschen eines Objekts läuft über `RelationStore` (`OBJECT_REFERENCED`), der Ruheeintrag einer Relation, deren Ziel austritt, zählt für die Quelle |
| Nr. 3 Regelresultate, `BRANCH`, `result`, Auslöser, `RelationChanged.v2` | geprüft, ohne Befund: das Regelresultat trägt die Vereinigung und geht in jede abhängige Wirkung ein; bei `RelationChanged.v2` ist die Quelle das auslösende Objekt (`SPEC-465` Nr. 4) |
| Nr. 4 `unknown`, Weitergabe und Alarm | geprüft, ohne Befund: A-4; Alarm beim Entstehen und je Mandant beim Upgrade |
| Nr. 5 a) Herkunft an jeder Version | geprüft, ohne Befund: die Zusage ist neu und am Port gefasst; `OPERATION` lässt leere `actors` zu, die Version hat dennoch eine Herkunft |
| Mandantentrennung | geprüft, ohne Befund (A-6) |
| Ausnahmen von g) (`onlyBy`, `checked`, `exemptAt`) | geprüft, ohne Befund: die Einträge wandern unverändert (`SPEC-402` Nr. 9 d)), die Geltung von `onlyBy` liest die Prüfung nach [ADR-0124](../plan/adr/0124-geltung-von-onlyby-aus-dem-bezug-zur-pruefzeit.md) |
| [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) h), i), l) und [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) | geprüft, ohne Befund: die ADR ändert weder Prüfung noch Ausnahme von h), keine Mandantengrenze und keine Zusage zu Ereignissen; mehr Abweisungen widersprechen keinem Kriterium |
| Verhältnis zu [ADR-0046](../plan/adr/0046-urheber-und-prozessbefehle.md) und [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | geprüft, ohne Befund: Schärfung, keine Ablösung (Frage 4) |
| Alternativen A bis K | geprüft, ohne Befund: jede mit Trade-off; G und H mit CR-Pfad bzw. fail-open begründet |
| Decken-Regel: Spec-Stellen dieses Commits | geprüft, ohne Befund: der Commit ändert kein Spec-Dokument |
| Plan §3 F01/F02 gegen die ADR | geprüft, ohne Befund außer W-10: dieselben Regeln, dieselben Fälle, „neue Objekte nie `unknown`“ steht nicht mehr |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 4 |
| LOW | 3 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Urheber eines gelesenen Stands gehen durch eine spätere Schreibung verloren (W-1,
W-2; vierte Wiederkehr nach N-2, P-1/P-3, Q-1/Q-3) · Lesestand eines unversionierten Trägers nicht festgelegt ·
Aufrufer, der den Vertrag nicht ruft · Ausnahme weiter als ihre Begründung · Folge der Operator-Wahl unvollständig
dargestellt (Wiederkehr aus Q-6/Q-7) · Schärft-Feld deckt bewegte Stellen nicht · Lesart enger begründet als der
Wortlaut · Falsche Stelle zitiert (Wiederkehr aus Q-8) · Kennung doppelt belegt

## Verdikt

**Merge-blockierend:** ja für die Vorlage von
[ADR-0125](../plan/adr/0125-urheber-gelesener-objekte-und-kanten-eines-prozessschritts.md) zur Annahme; nein für den
übrigen Inhalt des Commits.

- Der Neuentwurf schließt Q-1 bis Q-7 und Q-10, und das Grundmodell trägt: Für jeden Stand, den ein Ausdruck liest,
  wächst die Menge nur, und die Wege Ersetzen, Löschen, `DELETE_RELATION`, neues Objekt, Ruheeintrag, Regelresultat,
  Mandant und Schlüssellage verlieren keinen Urheber.
- **Klasse, vierte Wiederkehr:** W-1 und W-2 gehören zur Klasse „Urheber eines gelesenen Stands gehen verloren“. Beide
  Lücken liegen nicht im Modell, sondern an Trägern, die einen Wert in die gelesene Position bringen, ohne dass ihre
  Urheber in deren Menge eingehen: die Eigenänderung der Instanz unter O und das Zurückschreiben einer Berechnung.
  Verlangt ist die vollständige Abdeckung der Klasse, nicht zwei Einzelkorrekturen: jeder Weg, auf dem ein Wert in
  eine Position kommt (fremde Transaktion, eigene Prozessschreibung, Zurückschreiben einer Berechnung), und jede Stelle,
  an der eine Menge zu einer anderen Version als der verwendeten gelesen wird.
- W-3 bis W-6 sind Festlegungen derselben Entscheidung und gehen an den Architect vor der Vorlage; W-7 bis W-10 sind
  Korrekturen ohne Einfluss auf die Entscheidung.
- Die Behauptung „Schärfung, keine Ablösung von
  [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md)“ hält. Fitness Function und Trigger
  sind prüfbar; ihnen fehlen
  die Fälle zu W-1 bis W-6.

**Übergabe:** Die Befunde gehen an den Architect von slice-558 (Rückkante Review → ADR); ob nach dieser Runde
weitergearbeitet oder der Rest als Slice in `open/` geführt wird, entscheidet der Operator. Die **Finding-Klassen**
gehen in die Closure-Notiz von slice-558.
