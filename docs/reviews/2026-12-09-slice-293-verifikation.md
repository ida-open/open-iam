# Verifikation von Slice 293 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** `slice-293` auf `ba8ca8eeb3bcbbc1f111bea653c04fdd812a97df`.
Vergleichsstände sind `3717f8ed47ca4ee384d4af32abdfd4496bf9f917` und
`c4cd794815e6e14fae86bca4a23cb00e356956a2`. Die Mutation basiert auf `3717f8ed`.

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

**Eingangs-Kontext**

- `slice-293` §§1–7, Löschport aus `slice-181` und Berechnungsstandmarker in `slice-286`.
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) ·
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten).
- [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- SPEC-125 d), f) und g), SPEC-240 Nr. 1, SPEC-386, SPEC-440 Nr. 2, SPEC-443 Nr. 7 und 8,
  SPEC-465 Nr. 3 sowie E2E-011 (SPEC-466).
- `AGENTS.md`, `.claude/agents/verifier.md` und
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Löschumfang und Transaktion

`ObjectComponent.delete` ruft `ObjectDeletionCleanup` nach Autorisierung, Versions- und
Relationsprüfung auf. Die Bereinigung liest alle dem gesperrten Objekt zugehörigen Versionen und
sortiert gespeicherte `T1`-Referenzen nach Attributkennung und Token. Eine Freigabe erfolgt je
Referenz und in ihrem Attributkontext. Die `D1`-Gleichheitsformen übernimmt die Löschung im
Objektspeicher. Scheduler und Adapter entfernen eigene offene Urheber und Vermerke mit Basiswert.
Der bestehende Pfad schreibt Löschprotokoll, Ereignis und Auditereignis, entzieht werttragende
Digests und speichert das Ergebnis des Löschbefehls in derselben Mandantentransaktion.

`ObjectDeletionCleanupDurchstichTest` benutzt die öffentliche Komposition mit der Anwendungsrolle
und dem gebundenen Tresor. Vier Historienstände, synthetische Personendaten, ein expliziter
Neuberechnungsbasiswert und ein vorher vorhandener Outbox-Bestand unterscheiden den Ausgang vom
Löschergebnis. Die Tokenzähler `3` und `1` werden zu `1` und entfernt. Das Löschen des verbleibenden
Objekts entfernt dessen letzte Referenz. Die Probe vergleicht Objekt- und Historienzeilen vollständig,
scannt Persistenzzeilen nach den synthetischen Werten und prüft je einen Zugang in Audit,
Löschprotokoll und Outbox. Die bisherige Outbox bleibt zeilengleich erhalten. Der wertfreie Auftrag
bleibt stehen und schließt anschließend mit gepinntem Regelstand ohne Rückschreiben ab. Die
wiederholte Löschung liefert das gespeicherte Ergebnis, der ursprüngliche Wertbefehl
`COMMAND_ID_CONFLICT`.

Der Fall injiziert den Fehler einmal in der Tresorfreigabe und einmal im letzten Audit-Append.
Beide Fehlerpfade verbrauchen die jeweilige Injektion und prüfen ihren Fehlercode. Beim
Tresorfehler erscheint einzig das erwartete Ablehnungsaudit. Nach dem Auditfehler ist das gesamte
Mandantenabbild unverändert, einschließlich Tresor, Befehlsledger, Löschprotokoll, Urhebern,
Vermerken und Outbox. Die anschließende gleiche Löschanfrage gelingt. Das deckt den lokalen
Kern von E2E-011 ab. Provisionierungsfolgen liegen bei der IAM-Welle, die Wiederanwendung nach
Restore folgt SPEC-125 g) und den eigenen Initialisierungsfällen.

## Sperrfolge mit zwei Objekten

`ObjectDeletionCauseLockDurchstichTest` legt die späte und dann die frühe Zeile physisch an und
verifiziert die Reihenfolge per `ctid`. Beide Ursachen von A referenzieren denselben Auftrag
für B. Eine eigene Verbindung hält die späte Zeile. PostgreSQL meldet die wartende Löschung
von A. Ein unmittelbarer `FOR UPDATE NOWAIT` mit SQLSTATE `55P03` belegt, dass die Löschung
schon die frühe Zeile hält. Anschließend beobachtet `pg_blocking_pids` den Abschluss von B,
der auf die Löschung wartet. Nach Freigabe schließen beide Aufrufe ab, A fehlt und B behält
seine Version. Die produktive Löschung und der Abschluss sperren über je eine
`MATERIALIZED`-Auswahl in der Reihenfolge `change_id`, `object_id`, `input_key COLLATE "C"`.

Der unabhängige zweite Code-Review `2026-12-09-slice-293-code-r2.md` prüft F-1 und den Standpin
auf `7ec5fa6d`. Beide Löschproben nutzen den tatsächlich signierten und aktivierten Stand vom
Katalog. Die Tests, die SQL-Sortierung und die Löschbindung bleiben auf dem gemeinsamen Stand
erhalten. Der Sensorindex nennt die beiden Löschfälle. Die Aufnahme der separaten
Berechnungsstandmarker in den Löschpfad folgt in `slice-286`.

## Sensorbelege und bewusste Gegenproben

Das Roh-XML von `3717f8ed` belegt die bestandene Sperrprobe und einen Aufbaufehler in der
Löschkern-Probe. Dort verweist das Abbild auf `pfm_c43b2bb18e8596777`. SPEC-256 Nr. 9 und
`RegisteredTableNames` verwenden die ersten 16 SHA-256-Hexziffern von `deletion_probe.email`,
also `pfm_c43b2bb18e859677`. Die Korrektur des Testbezeichners ist bis `c4cd7948` das einzige
Delta außerhalb der Stempel. Die Sperrprobe und ihre Produktbindung bleiben bis `ba8ca8ee` dateigleich.

Die drei Durchstichtargets enden auf `c4cd7948` jeweils mit Exit 0. Die Rohberichte
weisen 240 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Fall über den ganzen Weg aus.
Fehlschläge, Fehler und ausgelassene Fälle sind jeweils null. Das Vollgate endet in
`solid-check` wegen der Funktionslänge im Löschtest mit Exit 2. Die Auslagerung der beiden
Abbruchassertionen auf `a235b79c` lässt diesen Befund bestehen. `ba8ca8ee` zieht zusätzlich den
Aufbau der Tresorrollen und die Prüfungen des Workerabschlusses in eigene Methoden. Die fachlichen
Prüfungen laufen in derselben Reihenfolge mit denselben Assertions. Die 42 Stempelübernahmen aus
dem bestandenen R2-Testlaufteil stimmen einzeln in Kennung und Hash mit dessen Log überein.

`make gates` endet auf `ba8ca8ee` mit Exit 0. Start- und Nachweis-Hash stimmen überein.
Der Vertragsbericht weist 556 bestandene Fälle aus. Architektur und SOLID melden null Befunde.
Der Lauf übernimmt 40 von 44 stempelbaren Einheiten und ändert ausschließlich die beiden
Stempel der Referenzanwendung.

Die drei Durchstichtargets enden auf `ba8ca8ee` mit Exit 0. Die Rohberichte
weisen 240 PostgreSQL-Fälle, 13 Keycloak-Fälle sowie den Fall über den ganzen Weg aus.
Es gibt jeweils null Fehler, Fehlschläge und ausgelassene Fälle.

Die isolierte Gegenprobe `990db2984060601753a736fcdfd57009c4efda0e` dreht für den
Löschpfad `ORDER BY change_id` auf `DESC`. Die Löschung wartet weiterhin an der späten
Zeile. Die frühe Zeile bleibt für den Beobachter sperrbar. JUnit meldet in
`assertEarlyCauseLocked`, dass die erwartete `SQLException` ausbleibt. Die Probe scheitert damit
am `NOWAIT`-Orakel. Der fokussierte Lauf endet mit Exit 2 nach drei JUnit-Fehlschlägen, darunter
die Sortier- und Decoderproben für `slice-285`.

## Verdikt

Die technischen Lieferpunkte aus §2 sind auf `ba8ca8ee` belegt. Der korrigierte Aufbau
ermöglicht den Nachweis der gemeinsamen PostgreSQL-Transaktion. Sperrfolge, wiederholbare
Löschung und Bereinigung der letzten Tokenreferenz sind belegt. Die Closure verankert die
unabhängigen Prüfberichte, hält die Risikoausgänge fest und vermerkt die Registersichtung.
Die Wellen-Closure prüft die Bezüge zwischen Anker, Folge-Slice und Register.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
