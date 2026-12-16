# Review-Report: slice-341-postgresql-archiv-abdecken — 2026-12-16

**Review-Art:** Code und gezielte Nachschau gegen Plan, Entscheidungen und Konventionen.

**Gegenstand:** JDBC-Schreibträger, Klassenausnahme und Lieferabgleich auf
`c773308a7..783c7fabced5d259db3145d457c4bbcab247aa2d`. Die Vorprüfungen betreffen `956875caf`,
`23b8f16f1`, `165f4c25c`, `a20c5587f` und `8b8f9cef6`. Der technische E2E-Commit ist `16b6bf246`.
Das Vollgate startete auf `de1b13c44`. Die Stichprobenmessdatei wurde anschließend zurückgenommen.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- `slice-341-postgresql-archiv-abdecken` §1–§7 und `wave-011-testabdeckung`.
- `SPEC-411` Nr. 4 und 6, `SPEC-513` Anm. 6 Nr. 3, `SPEC-537`, `SPEC-538`, `SPEC-539`, `SPEC-540`
  und `SPEC-542` Anm. 10 Nr. 6 und 7.
- [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7 und 8,
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md) Nr. 6–8,
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) und `AGENTS.md` §3, §4 und §6.
- Die veröffentlichten [Teillieferungsprüfung](2026-12-16-slice-341-teillieferung-review.md),
  [Teillieferungsverifikation](2026-12-16-slice-341-teillieferung-verifikation.md) und
  [Prüfung der 75-%-Sperrklinke](2026-12-16-slice-341-untergrenze-review.md) belegen den früheren Stand.

---

## Findings

Die statische Schluss-Nachschau auf `783c7fabc` hat keine offenen Code-Review-Befunde.
Die Vorprüfung und ihre Korrekturen bleiben unten als Prüfverlauf verankert.

## Nachschau der Befunde

| Befund | Korrektur und Prüfbeleg |
|---|---|
| F-1 · MEDIUM · Quellpfadbindung | `23b8f16f1` verlangt eine reguläre, kanonische Datei im gemeldeten Gradle-Projekt. |
| F-2 · LOW · Widersprüchliche E2E-Pflicht | `23b8f16f1` benennt den Auslöser in `build-logic/` auch in §2. |
| F-3 · LOW · Reichweite des Test-Tags | `23b8f16f1` trennt die Zeitspaltenzusage vom Submikrorest-Orakel. |
| F-4 · LOW · Pfadtabelle der Gradle-Hülle | `a20c5587f` führt die geänderte Hülle im Plan §3. |
| F-5 · LOW · Eingangskommentar der Modulliste | `a20c5587f` benennt das Projektverzeichnis als zweites Feld. |
| F-6 · LOW · Zeilenlänge des Liefernachweises | `de1b13c44` bricht die Prosa um. Doku-Prüfung mit 0 Befunden. |

F-1 betraf `Abdeckung.java`, Methode `leseJdbcAusnahmen`. Der erste Stand konnte eine Klassenausnahme
über einen Pfad ohne zugehörige Quelldatei auflösen. Der geänderte Auswerter vergleicht den vollständigen
JVM-Namen, das Modul, die Quelldatei und deren Gradle-Projektverzeichnis. Für fehlende Quelle und fremdes
Projekt belegen die vorhandenen Fixtures Exit 2. Die gültige Ausnahme erhält ihren nativen Schreibbeleg.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Archivadapter | Ausgelagerte Schreibanweisungen, Bindungsindizes und gemeinsamer Transaktionsrahmen geprüft. |
| JDBC-Ausnahme | Pfad-, Modul-, Klassen- und Zweigbindung geprüft. Gate und Diagnose zählen gleich. |
| Spezifikation und Sensoren | Untergrenzen, Format der Modulliste und E2E-Pflicht geprüft. |
| Slice-Plan | Operatorfreigabe, Nachweiszuordnungen und 80-%-Ziel geprüft. |
| Zusammenführung | Veröffentlichter Vorgänger, Matrixdelta, Pins und Stempelpfade geprüft. |

Der Plan weist 67 beobachtete rote Unit-Proben, 27 reguläre Orakel und drei separat verankerte Dubletten aus.
Die regulären Orakel passen zu den zugesagten Aussagen. Die Zuordnung führt keine zusätzlichen roten Beobachtungen.
Die Quelle des neuen Zeilenorakels ist die native Archivprüfung. Der Code-Review prüft den Plan und den Diff.

## Laufbelege

- `messung.log` bestätigt auf dem Abgleich mit `c773308a7` 300/371 Archivzeilen (80,8 %) und 1618/3190
  Persistenzzeilen (50,7 %). Die Untergrenzen 80 % und 50 % stehen in der Konfiguration und in `SPEC-539`.
  Der Schreibträger wird getrennt mit 0/29 Unit-Zeilen und 0/0 Zweigen berichtet. Der gemeinsam verwendete
  Zeitbinder bleibt in der Modulwertung.
- Die neu erzeugte Matrix enthält 2.199 Fälle mit Kennung und meldet 0 Formbefunde. Gegen die veröffentlichte
  Basis `c773308a7` nimmt der Integrationswert zu `SPEC-411` von 7 auf 8 zu. Die übrigen Zeilen sind bytegleich.
- Die zwei DDL-Stempel und die nativen Archiv- und Keycloak-Stempel halten denselben Hash wie auf dem Stand
  vor dem Basisabgleich. `integrationseingaenge.tsv` weist die vier gleichen Eingänge aus. Die vorhandenen
  Archiv- und Keycloak-Läufe auf `a20c5587f` belegen 8 und 6 native Fälle.
- Die Persistenz hat nach dem Basisabgleich einen neuen Eingang. Der reguläre Lauf
  `integration-test-blf-persistence-postgresql` auf `ee0450ffe118f87498a7916b6366c1f7f5c2f4a6`
  endete am 16. Dezember von 05:24:18 bis 05:26:18 MEZ mit Exit 0 und 142 Fällen ohne Fehler oder Skips.
  Der frische Eingang `b7dccbb9…` steht im Buildprotokoll und im eingecheckten Stempel. Zwischen `ee0450ffe`
  und dem Technikstand `16b6bf246` änderte sich allein dieser Stempel. Alle fünf eingecheckten PASS-Stempel
  stimmen mit `native-stempel.tsv` überein.
- `e2e-embedded` lief auf dem sauberen Technikstand `16b6bf246` von 05:26:34 bis 05:30:55 MEZ und endete
  mit Exit 0. `durchstichTest-lauf.tsv` bestätigt Commit, Sauberkeit und Exit.
  `keycloak-e2e-embedded` lief von 05:31:07 bis 05:33:29 MEZ auf demselben sauberen Stand, ebenfalls
  mit Exit 0. Die Belege für
  `keycloakTest` und `ganzerWegTest` bestätigen Commit, Sauberkeit und ihren jeweiligen Exit 0.
  Die E2E-XML zählt 172 Embedded-Fälle, 12 Keycloak-Fälle und einen Ganzer-Weg-Fall. Es gab keine
  Fehler oder Auslassungen. `6a4e5d28f` ergänzt die Nachweise, `de1b13c44` korrigiert ihren Zeilenumbruch.
  Seit dem E2E-Commit ändert sich allein der Slice-Plan als Markdown-Datei. Der Beleg bleibt gültig.
- Das Vollgate startete auf `de1b13c44`, lief von 05:36:37 bis 05:41:15 MEZ und endete mit Exit 0.
  Es meldete 2.732 Dokumentationsdateien, 0 Dokumentationsbefunde und gültige Stempel. Die Stichprobe
  für `test-blf-testing-jdk21` erzeugte eine neue Messdatei bei gleichem Einheitenstempel. Der beobachtete
  Inhalts-Hash des Laufbaums lautet `88c448e1328168bee89856fff8fd67fc0e77efde2111c2c5e5d538aaa0072a44`.
  `a2f2dbc69` nahm diese Messdatei zunächst auf. Gemäß §18 von `.claude/commands/implement-slice.md`
  nimmt `783c7fabc` die einzige Änderung wieder zurück. Der Git-Baum stimmt bytegleich mit `de1b13c44`
  überein. Das exakte Vollgate folgt auf dem endgültigen Liefercommit.
- `git diff --check` ist für den Basisabgleich und den Lieferdiff grün. Die Nachschau verwendet feste Git-Objekte
  und vorhandene Laufbelege.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine offenen.

## Verdikt

**Merge-blockierend:** nein für den geprüften Quellstand `783c7fabc`. Die Code- und Plan-Nachschau ist grün.

**Übergabe:** Der Verifier prüft die DoD separat. Auf dem nach Berichten und Lifecycle gebildeten Liefercommit
folgt das exakte Vollgate. Die E2E-Belege bleiben an `16b6bf246` gebunden.
