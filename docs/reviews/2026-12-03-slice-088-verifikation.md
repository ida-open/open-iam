# Verifikation slice-088: Sicht der Zustände von Mandant, Regelpaket und Öffnung — 2026-12-03

**Rolle:** Verifier (Baseline-Regelwerk `modul-11-verification.md`). Geprüft wird gegen DoD (§2), Plan (§3, §6) und
die Zusagen von `SPEC-301` Nr. 2 und Nr. 7, `SPEC-027`, `SPEC-008`, `SPEC-041`, `SPEC-347`, `ARC-073`, `ARC-025`,
`ARC-090` mit [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung) und
[LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung), nicht gegen den Diff; den hat das
[Review](2026-12-03-slice-088.md) getan.

**Vorbehalt:** Der Verifier hat weder gebaut noch reviewt. Gebaut hat slice-088 w1 (architect), reviewt hat w2
(0 HIGH, 3 MEDIUM, 2 LOW, 3 INFO) mit einer Nachschau ohne Report. Keine Aussage daraus ist ohne eigene Lesung der
Spec-Stellen oder eigenen Lauf übernommen.

**Stand:** `19ef0bf` (Sicht `520c77d`, Nachführung `7b54480`, Spec `4dac5e6`, Plan `19ef0bf`), Arbeitsbaum
`/Development/open-iam-verif-088` (detached).

**Modell:** claude-sonnet-5-5 · **Datum:** 2026-12-03

**Ergebnis:** Alle drei Liefer-Punkte sind bestätigt; jede Aussage der Sicht hat eine Spec-Stütze. `make
architecture-check`: 0 Befunde. `make docs-check-host`: 723 Dateien, 0 Befunde. Befunde: 0 HIGH, 0 MEDIUM, 2 LOW,
1 INFO. Offen sind die Closure-Punkte. slice-088 ist aus Sicht der Verifikation verifiziert, bis auf die Closure.

## DoD-Zeilen gegen die Spec

**Mandant (bestätigt).** Das Diagramm an `ARC-073` trägt `ACTIVE`, `SUSPENDED`, `DELETION_PENDING`, `DELETED` und
sieben Kanten. Die Tabelle `SPEC-301` Nr. 2 hat sechs Zeilen; `REQUEST_DELETION` gilt von `ACTIVE` und von
`SUSPENDED`, das gibt sieben Kanten: `CREATE`, `SUSPEND`, `RESUME`, zweimal `REQUEST_DELETION`, `CANCEL_DELETION`
(Bedingung „vor Fristende, vor Löschlauf" gleich Tabelle: `now` < `deletionDueAt`, `erasureStartedAt` fehlt),
`DELETE_DUE` (Fristende, Löschlauf, vernichtete Schlüssel: Nr. 5 c) und e) (1)). `DELETED` ohne Ausgang und
„Mandantensatz bleibt": Nr. 5 d). Gesperrt in `SUSPENDED` und `DELETION_PENDING`: Nr. 1 b), Nr. 6. `DELETE_DUE` allein
durch das System, `DELETION_PENDING` bei nicht vernichtetem Schlüssel: Nr. 2, Nr. 5 e) (1). Eigener Mandant durch
einen Principal im Mandantenkontext: Nr. 3 d). Zusatzübergang nach einem Restore in der Prosa: Nr. 7 (bestätigt, siehe
V-1 zur Formulierung). Der Abschnitt ist genannt und verlinkt.

**Regelpaket (bestätigt).** `DRAFT`, `PUBLISHED`, `RETIRED`; `[*] → DRAFT` bei Entgegennahme mit gültiger Unterschrift
des Erstellers (`SPEC-041` g) (1)); `DRAFT → PUBLISHED` mit `activate` nach Prüfung beider Unterschriften (`SPEC-041`
Prüfung beider Rollen; `SPEC-027`: „allein mit `activate`"); `PUBLISHED → RETIRED` durch Aktivierung eines späteren
Stands in derselben Transaktion (`SPEC-027`, `SPEC-041` f) (2)). `SPEC-008`: Übergänge nur vorwärts, bei Regelpaketen
allein durch die Aktivierung. Kein Rückzug, keine Beendigung: wörtlich `SPEC-027`. Anderes `packageId` beim
Berechtigungsmodell: `SPEC-041` f) (2). `sequence`-Regel: f).

**Öffnung (bestätigt).** `OPEN` mit `open` (Mandant aktiv `SPEC-347` Nr. 2 a), `until` innerhalb der Höchstdauer
Nr. 2 c)); `OPEN → CLOSED` mit `close` und je Öffnung erfasst (Nr. 3); `OPEN → CLOSED` bei Restore mit `RestoreNotice`
vor der Annahme von Anfragen (Nr. 6). Kein Übergang nach `until`; die Prosa sagt, der Datensatz bleibe `OPEN`, bis
`close` oder Restore ihn setzt: gleich Nr. 6 Satz 2 und Nr. 4 (4dac5e6). Sicht und Spec stimmen überein. Prosa
(gleiches `open` ohne Wirkung, `close` auch bei Sperre, Framework öffnet nie): Nr. 2 b), Nr. 3, Nr. 6.

**`make gates` grün.** Kein Beleg vom Implementer-Lauf im Repo geprüft; das Review (w2) nennt ihn. Eigen gefahren
habe ich allein `architecture-check` und `docs-check-host` (unten); `make gates` und `make test` nicht, Grund: der
Slice ändert allein `spec/` und `docs/plan/`, keine Gate-Eingabe außerhalb dieser Läufe. Die DoD-Zeile steht offen.

**Review durchgeführt (bestätigt).** Report `docs/reviews/2026-12-03-slice-088.md` liegt vor, von einer anderen Rolle;
die Nachschau (F-1, F-2, F-4 ok, F-3 durch `4dac5e6` geschlossen) hat keinen Report, ihr Gegenstand ist am Stand
`7b54480` lesbar und von mir geprüft.

## Sensoren

- `make architecture-check` (a-check, Docker, `docker ps` zeigte nur ein fremdes Durchstich-Projekt, kein Konflikt):
  `gesamt: 0 Befund(e)`; Umgebung 31/31.
- `make docs-check-host`: pinsync 2 Pins, linelength 713 Dateien, 79844 Zeilen, gesamt 723 Dateien, 0 Befunde.
- Durchstiche: nicht erforderlich nach [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md)
  Nr. 3 a), denn die Änderung liegt allein unter `spec/` und `docs/`.
- Mermaid von Hand gelesen (kein Renderer im Repo): drei `stateDiagram-v2`-Blöcke, je mit dem vorhandenen
  `%%{init}%%`-Kopf und `state " " as BGBOX { ... }` (zehn solche Blöcke in der Datei, sieben schon vor dem Slice);
  Zustandsnamen ohne Leerzeichen, Pfeile `-->`, Kanten-Labels nach `:` ohne Semikolon, Klammern gepaart, Fences
  geschlossen. Kein Syntaxfehler gefunden; gerendert ist nichts.

## Sichtregeln

`git diff` der Sicht seit `520c77d~1` (72 Zeilen): keine Welle, kein Slice, kein ADR, kein Commit-Hash, kein
Meilenstein (gesucht und nichts gefunden). Kein Historie-Block; `**Letzte Änderung:**` steht auf 2026-12-03. Die
`ARC-*` tragen Adressen, keine Anforderungen; die Prosa formuliert Zustandsfolgen der Spec, keine neue Zusage.
Die Überschrift `### [ARC-025](#arc-025)` folgt der Form der Nachbarabschnitte (`ARC-058`, `ARC-008`).

## Plan gegen Diff

§3 nennt als Datei allein `spec/architecture.md`; der Diff der Slice-Commits ändert allein sie und den Plan. §6: ein
Risiko, Ausgang „bei Closure"; das ist ein Termin, noch kein Ausgang (offene Closure-Zeile). „Benannt statt gebaut"
steht im Plan nicht; §1 schließt Spec-Änderungen aus, und der Slice ändert `spec/specification.md` nicht (`4dac5e6`
war ein eigener Vorgang). Die DoD sagt nichts zu, was §1 ausschließt.

## Befunde

- **V-1 (LOW) Prosa zu Restore enger formuliert als die Spec.** Die Sicht (`ARC-073`) sagt, das Framework setze einen
  Mandanten, „den das Löschprotokoll als gelöscht ausweist", nach `DELETION_PENDING`. `SPEC-301` Nr. 7 schränkt auf
  einen Mandanten ein, „den der wiederhergestellte Stand nicht als `DELETED` führt". Ohne diese Bedingung liest sich
  die Aussage auch auf einen schon gelöschten Mandanten. Ein Nachzug in der Sicht: „... und den der wiederhergestellte
  Stand nicht als `DELETED` führt".
- **V-2 (LOW) Kopf des Plans nennt nicht alle zitierten Stellen (Review F-5 nicht nachgeführt).** „Berührte
  Spec-Stellen" führt `SPEC-301` Nr. 1 und Nr. 2, `SPEC-027`, `SPEC-008`, `SPEC-347` Nr. 2 d). Die Prosa der Sicht
  zitiert zusätzlich `SPEC-041` f) und g), `SPEC-301` Nr. 3 d), Nr. 5 und Nr. 7 sowie `SPEC-347` Nr. 3 bis Nr. 6; §3
  „Gelesen wurden" nennt `SPEC-301` Nr. 2 bis Nr. 5, nicht Nr. 7. Der Kopf ist die Zusage des Plans über den Umfang.
- **V-3 (INFO) „Installationsverwalter" ohne Definition in der Spec.** Die Prosa nennt „alle anderen Übergänge der
  Installationsverwalter"; die Spec sagt „Verwaltungskontext mit `tenant.manage`". Die Sicht führt den Begriff mehrfach
  (acht Treffer in der Datei), er ist dort Sprachgebrauch; die Spec trägt ihn nur in einer Historie-Zeile.

## Offene Closure-Zeilen (ohne Wertung)

`make gates` grün (Beleg der Closure) · Doku-Update in `docs/user/` (kein Diff dort seit dem Anspruch; die DoD-Zeile
ist weder erfüllt noch als nicht anwendbar vermerkt) · Closure-Notiz mit Lerneintrag (§7 durchgehend „offen") ·
Beobachtungs-Register · Ausgang des Risikos aus §6 · die drei Paarungen · Verschiebung des Slice nach `done/`.
