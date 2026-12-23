# Review-Report: slice-702 — Verifikation — 2026-12-23

**Review-Art:** Verifikation (Modul 11) — gegen DoD, Spezifikation und Entscheidung, dazu Plan gegen Diff.

**Gegenstand:** Zweig `slice-702` @ `1662bf4ac`, Basis `8b4a7a800`; aus den Merges von slice-700 und `main` zählt hier
allein, ob sie den Gegenstand ändern.

**Rolle:** Verifier, ohne eigenen Skill · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse** —
> die Slice-Kennung statt des Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei. Ein Pfad auf den
> geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-702, §1 bis §8, und das Review vom selben Tag
- [ADR-0211](../plan/adr/0211-lokale-stempel-fuer-build-werkzeuge-und-doku.md)
- SPEC-513 Anm. 6 Nr. 1, 3, 10 und 11 im Text von `main` (mit `gradle/gradle-daemon-jvm.properties`), SPEC-487 Anm. 4
- eigene Läufe in Wegwerfkopien (unten). Vom Implementer lag mir die Liste seiner Mutationen vor, nicht ihr Ergebnis;
  ich habe sie gelesen, selbst gefahren und um eigene ergänzt

---

## DoD-Punkte

Ein Stempel, der trotz geänderten Eingangs gilt, wäre eine falsche Freigabe. Die ersten beiden Liefer-Punkte brauchen
deshalb rote Belege.

| DoD-Punkt | Stand | Beleg |
|---|---|---|
| Stempel | erfüllt | L1 bis L13 grün (156 Fälle), jede Mutation der Tabelle rot; Ablage unter `.harness/state/`, von git ignoriert |
| Verdrahtung | erfüllt | `make -n` von `stempel-probe` und `docs-check-host` am echten Baum; L12 rot ohne `private` und ohne die Zeile. Siehe V-1 |
| Texte | erfüllt | `harness/README.md` und beide Sensor-Beschreibungen nennen Übernahme und Grenze wie Nr. 11 |
| Jede Zelle mit Fall und roter Mutation | erfüllt | „Läufe“ |
| Messung am Gebauten, Werte in §7 | offen | O-4 |
| `make stempel-check` ohne ungestempelte Integrations-Einheit | offen | O-1 |
| E2E | geschuldet, offen | O-2 |
| `make gates` | offen | O-3 |
| Review | liegt vor | annehmbar; F-1 und F-2 behoben (`e3df5a4ef`) |
| Closure-Notiz, Register, Risiken, Paarungen | ausstehend | Closure |

Die DoD sagt nichts zu, was §1 ausschließt: kein weiterer Stempel, `harness/mk/doc-gate.mk` und `make docs-check`
unverändert. Die Hooks ändert allein der Merge von slice-701.

## Die zwei gestellten Fragen

**Deckt L3 das Entstehen von `gradle/gradle-daemon-jvm.properties`?** Ja. Der Fall „neu“ legt die Datei an, bevor ein
zweiter Fall sie ändert. Meine Mutation, die allein das Entstehen übersieht, macht genau den Fall „neu“ rot. Mit den
echten Werkzeugen fuhr `make build-tools-verify` nach dem Entstehen, nach dem Ändern und nach dem Entfallen; ein
ungültiger Wert endete zweimal hintereinander mit Exit 1 und ohne Stempel. Das Entfallen hat keinen Fall in der Probe,
folgt aber aus demselben Vergleich.

**Hat der Bau `plan`, `satz`, `integration` oder `abschluss` geändert?** Nein. In `stempel.sh` kommen allein das
Laufskript und die Eingänge des dritten Satzes dazu. Weil sich `stempel-probe.sh` geändert hat, habe ich die 17
Mutationen aus der Verifikation von slice-700 trotzdem auf `d09b62823` gefahren: Alle sind weiter rot. Bis `1662bf4ac`
ändert sich an `stempel.sh`, `gradle.sh`, `integration-test.sh` und ihren drei Probeskripten nichts.

## Satztabelle

Die Tabelle deckt jeden Satz aus Nr. 11 und die Ergänzungen in Nr. 1, 3 und 10. Die Ausnahme „weitere Prüfungen gibt es
nicht“ ist begründet: Kein Lauf kann sie finden. Das Merkmal habe ich mit `strace` gegen die echten Prüfungen gehalten:

- `make build-tools-verify` liest im Baum keine Datei, die in Nr. 11 fehlt.
- d-check öffnet nichts unter `.git`; ein Commit ohne Inhaltsänderung darf also übernommen werden (L6).

## Plan gegen Diff

Jede Datei des Slices steht in §3. Aus §3 fehlt allein `stempel/`; diese Dateien schreiben erst die Läufe an der
Closure. Der Befund zu `gradle/gradle-daemon-jvm.properties` steht jetzt in der Spezifikation und im Plan gleich.
Ein Probe-Merge mit `main` hat keine Konflikte.

**Delta seit `d09b62823`:**

- F-1: Mit einem eigenen git-Repository im Baum fährt die Dokuprüfung und hinterlässt keinen Stempel. Am echten d-check
  belegt: Ein kaputter Link darin endet mit Exit 1, vorher wurde übernommen.
- F-2: Ein Verweis ins Leere unter `.cache-gradle/init.d/` lässt die Prüfung der Build-Werkzeuge fahren, Exit 1. Ich
  hatte die Lücke auf `d09b62823` unabhängig gefunden.
- F-3 (leeres verlinktes Verzeichnis) ist INFO und liegt als Text beim Architect.
- `repo.mk`: Hilfetext und Kommentar von `make pre-push-probe` nennen den Stop-Hook, wie §3 es verlangt.

## Läufe

| Lauf | Stand | Ergebnis |
|---|---|---|
| `lokaler-stempel-probe.sh` | `1662bf4ac` | 156 Fälle, 0 anders, Exit 0 |
| `stempel-kernprobe.sh` | `1662bf4ac` | 11 Fälle, Exit 0 |
| `stempel-probe.sh` | `1662bf4ac` | 1799 Fälle, 0 anders, Exit 0 |
| `pre-push-probe.sh` | `1662bf4ac` | 211 Prüfungen, 0 rot, Exit 0 |
| `integration-probe.sh` | `d09b62823` | Fälle vor dem Gradle-Teil ohne Abweichung; dort endet die Wegwerfkopie ohne Werkzeuge mit Exit 2. Die gemeldeten 287 Fälle habe ich nicht selbst gesehen |

Mutationen der Zellen, alle auf `1662bf4ac`; in Klammern die Zahl der abweichenden Fälle:

| Zelle | Mutationen |
|---|---|
| L1 | Vergleich trifft nie zu (58), Übernahme mit Exit 1 (38), Übernahme ohne Ausgabe (1), Stempel wird nie geschrieben (119, dazu Abbruch der Probe) |
| L2 | ohne Größe (2), Änderungszeit (2), Zeit der Statusänderung (1), Rechte (3), Art (2), Name (1; mit Statuszeit 2), aufgelösten Pfad (1), Werkzeugverzeichnisse (17), Distribution (1) |
| L3 | je Eintrag der Liste entfernt (je 1 bis 6), ohne Modus (1), ohne Inhalt (17), Entstehen übersehen (1), Verweis ins Leere übersehen (1) |
| L4 | allein HEAD (26), allein `*.md` (10), ohne neue Dateien (4), ohne Pfad (1), ohne Modus (2), ohne Ziel des Verweises (2), eigenes Repository übersehen (2), siehe V-2 |
| L5 bis L7 | `stempel/` mit Inhalt (1), `stempel/` ganz weg (2), HEAD im Merkmal (2), ohne Prüfsumme von d-check (1), Git-Umgebung bleibt (1) |
| L8 | je Prüfung: Stempel vor dem Lauf (5, 5), Exit verworfen (5, 3); Exit immer 1 (2); alter Stempel bleibt (20) |
| L9 bis L11 | ohne Merkmal danach (2), leeres Merkmal gilt (6), Fehler beim Bilden gilt (6), jeder Stempel gilt (77), allein die Zeile des Merkmals zählt (4) |
| L12, L13 | ohne `private` (1), ohne die Zeile (1), `make docs-check` gestempelt (1); Argumente verworfen (4), nicht weitergereicht (1), ohne Programm Exit 0 (1) |
| Eingänge des Satzes | auf `d09b62823`, je einer der sieben eigenen entfernt: rot (3, bei `*.mk` 6). Laufskript vertauscht: **grün**, siehe V-1 |

Zwei weitere eigene Mutationen blieben grün und sind kein Befund: Der Name eines Werkzeug-Unterverzeichnisses steckt
schon im Pfad jeder Datei darin, und ein Verweis, der über sein Ziel gelesen wird, ändert das Merkmal in jedem Fall der
Tabelle ebenso.

## Befunde

**V-1, LOW, blockiert nicht: Kein Fall hält, welches Laufskript ein Satz startet.** Zeigt in `SATZ_LAUF` der Eintrag
`fixtures-lokaler-stempel-probe` auf `stempel-probe.sh`, bleibt `stempel-probe.sh` mit 1799 Fällen grün. Der Satz fährt
dann das falsche Skript und stempelt dessen Grün. Der Eintrag ist heute richtig. Die Lücke ist älter als dieser Slice:
Mit vertauschtem Laufskript von `fixtures-coverage-check` bleibt die Probe ebenso grün. Ursache: Die Stellvertreter
aller Laufskripte setzen dieselbe leere Marke.

*Vorschlag:* `stellvertreter` in `stempel-probe.sh` schreibt seinen Dateinamen in die Marke, und die Fälle je Satz
halten ihn gegen das erwartete Skript. Am besten vor den gemeinsamen Läufen, weil die Änderung den Stempel von
`fixtures-stempel-probe` ungültig macht.

**V-2, LOW, blockiert nicht: Die im Plan genannte Mutation zu F-1 ist nicht rot.** §3 nennt „Die Prüfung auf ein
Verzeichnis entfällt“. Fällt allein dieser Zweig aus `merkmal_docs` weg, bleibt die Probe mit 156 Fällen grün: Das
Verzeichnis gelangt dann in `sha256sum`, das scheitert, und das Merkmal ist ebenso nicht bildbar. Das Verhalten ist also
doppelt gesichert. Rot (2 Fälle) wird die Probe erst, wenn dazu wieder allein reguläre Dateien in den Inhalt eingehen,
wie vor F-1.

*Vorschlag für §3:* „Die Prüfung auf ein Verzeichnis entfällt, und in den Inhalt gehen allein reguläre Dateien ein“.

## Offen, keine Befunde

- **O-1:** `make integration-test` und danach `make stempel-check`, gemeinsam mit slice-700.
- **O-2:** Alle E2E-Targets je einmal auf dem Stand für `main`: `repo.mk` und `tools/repo/stempel.sh` sind Auslöser.
- **O-3:** `make gates` auf dem gemeinsamen Stand.
- **O-4:** §7 braucht die Messwerte. Meine drei Läufe auf `1662bf4ac` bei einer Last um 30 sind nur ein Anhalt:
  Dokuprüfung gefahren 7,0 bis 7,4 s, übernommen 0,8 bis 1,0 s; Build-Werkzeuge gefahren 1,5 bis 1,9 s, übernommen 0,05
  bis 0,08 s. Die Probe brauchte auf `d09b62823` 3,8 bis 7,6 s. Die Übernahme liegt damit über der Erwartung der ADR
  (0,2 bis 0,4 s zusammen); §7 nennt die Abweichung, wenn sie ohne Last bleibt. Die Erwartung ist keine Schwelle.

## Verdikt

**Die drei Liefer-Punkte sind erfüllt.** Zwei kleine Befunde (V-1, V-2) blockieren nicht. Vor der Closure stehen O-1
bis O-4 aus.
