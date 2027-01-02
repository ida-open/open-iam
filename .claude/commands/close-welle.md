# Welle schließen (Harness)

Argument: $ARGUMENTS

Dieser Command führt die **Planner**-Rolle für die **Wellen-Closure** (Modul 6). Eine Welle schließt
**nicht** durch einen einzelnen Slice-Übergang, sondern durch einen geordneten Ablauf, der alle ihre
Slices bündelt — **sechs Schritte, jeder hinterlässt einen Beleg, keiner ein Datum.** Erst wenn alle
sechs Belege vorliegen, ist die Welle *auditierbar* geschlossen.

**Die Welle-Plan-Datei wandert bei Closure per `git mv` nach `done/`** (neben ihre Results-Notiz) —
der Zustand ist die **Verzeichnis-Position, kein `Status:`-Feld** (wie beim Slice). Die Closure
erzeugt **zusätzlich** eine *separate* Results-Notiz (`done/<wave-id>-results.md`).

Kanonische Quellen (vendored Regelwerk, `.harness/baseline/<tag>/regelwerk/`): Modul 6 (Roadmap /
Wellen-Closure), Modul 7 (Carveouts), Modul 5 (Lifecycle). Bei Konflikt gilt der Kurs.

## Repo-lokale Adaptionen, die du beachten MUSST (ANPASSEN an dein Repo)

<!-- ANPASSEN: die Adaptionen DEINES Repos gegenüber der Baseline (dein
     `harness/conventions.md`, „MR-Block"). Die closure-relevanten aus der
     emittierten Schicht stehen unten; ergänze/streiche nach deinem Repo. -->

- **Docker-only + Gate-Nachweis/Stop-Hook.** Nur `make`-Targets; `make gates` endet mit
  `record-gates`. Ein neuer Commit, der mehr als Dokumentation ändert und den kein grüner Lauf deckt, lässt den
  Stop-Hook rot (streng jeder ungedeckte Inhalt, wenn `.harness/stop-gate-streng` liegt oder `STOP_GATE_STRENG=1`
  gesetzt ist). Einen reinen Doku-Commit hält er nicht auf; `make gates` nach dem Wave-Self-Close-Commit ist
  deshalb ein eigenes Kriterium der Closure (Schritt 8).
- **Strenges Doc-Gate.** `LH-`/`ADR-`/`MR-`-Kennungen in gescannten `.md` als klickbare Anker-Links —
  die Results-Notiz und die Roadmap werden gescannt.
- **Neue Artefakte per `cp` aus den vendored Templates** — die Results-Notiz entsteht per `cp` aus
  `.harness/baseline/<tag>/templates/docs/plan/planning/wave-results.template.md` und wird danach
  ausgefüllt; die Welle-Datei bleibt Quelle der Plan-Struktur für alles, was das Template offenlässt.
- **Commit via Message-Datei** (`git commit -F <datei>`).

## Vorbedingung: Kontext lesen

1. `CLAUDE.md` (falls vorhanden), `harness/README.md`, `AGENTS.md`, `harness/conventions.md`,
   **Modul 6** on-demand und die Welle-Plan-Datei (`docs/plan/planning/<wave-id>.md`, v. a. §3
   Closure-Kriterien) lesen.

## Die sechs Schritte (Modul 6 — jeder mit Beleg, keiner mit Datum)

2. **Schritt 1 — Trigger prüfen.** Alle Slices der Welle liegen in `done/`; `make gates` grün; die
   welle-spezifischen Closure-Kriterien aus der Welle-Datei §3 sind erfüllt (z. B. ein benannter Smoke).
   Das ist die **beobachtbare** Bedingung, nicht der Kalendertag. Fehlt ein Beleg (ein Slice nicht
   `done`, ein Gate rot), **schließt die Welle nicht** — kein halbfertiges `done/`. Erzeuge die Belege
   **real** (Gate-Ausgabe, Smoke-Lauf), behaupte sie nicht.
   **In diesem Repo:** Jedes bestehende E2E-Target nach `SPEC-542` Anm. 10 Nr. 1 (`make help` nennt sie) läuft je
   einmal auf einem frischen Klon des Closure-Stands, dazu
   `VOLLER_LAUF=welle-closure make integration-test`, wenn es eine Integrations- oder Generator-Einheit gibt. Ist das
   Überspringen je Testklasse freigegeben, fährt jede Testklasse, und keine wird übernommen. Ohne Freigabe gelten die
   Stempel der Einheiten
   ([ADR-0249](../../docs/plan/adr/0249-ergebnisse-je-testklasse-uebernehmen.md)). Beleg ist Exit 0 mit Commit, ein
   roter Lauf hält die Closure auf
   ([ADR-0102](../../docs/plan/adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 c)).
   `make e2e-embedded` startet dabei über den
   [Budget-Runner](../../docs/developer/bauen-und-testen.md#embedded-mit-zwei-testprozessen) im Modus `auto` mit
   `--closure`. Der Beleg nennt Betriebsart und Grund aus dessen Ausgabe. Durchsetzung: Review; Auflösungs-Trigger:
   [ADR-0241](../../docs/plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md) wird abgelöst oder
   `Deprecated`. · seit slice-567
   **Verifikation je Slice:** Jeder Slice der Welle trägt einen Bericht der Rolle Verifier unter `docs/reviews/`
   (Nummer im Dateinamen), den ein anderer Kontext schrieb als der des Implementers. Fehlt er, ist der Slice nicht
   `done` im Sinn dieses Schritts, und die Welle schließt nicht, außer der Operator nimmt ihn ausdrücklich aus; die
   Ausnahme steht dann in der Closure-Notiz. Ein Slice, dessen Gegenstand ein anderer übernimmt, braucht keinen
   Bericht, trägt aber die Zeile `**Gegenstand:**` in §7 (Modul 5).
3. **Schritt 2 — Trigger-Audit der Welle.** Vier Artefaktklassen tragen einen Trigger, alle vier
   werden geprüft: **Carveout** (Modul 7) → aufgelöst · verlängert (mit Folge-Slice) · permanent ·
   **bootstrap-aware Gate** (Modul 13) → Stufe hochschalten, oder Carveout eröffnen, wenn die neue
   Schwelle rot ist · **Entscheidung/ADR** (Modul 4) → Re-Evaluierungs-Trigger bestätigen oder
   Folge-Entscheidung mit `supersedes` · **Hard Rule** (Modul 13) → Auflösungs-Trigger prüfen und die fällige
   Regel durch den auslösenden Slice aus `AGENTS.md` entfernen, oder *permanent* bestätigen.
   Die Welle darf *mit* dokumentiertem Carveout schließen —
   **nie** mit einem stillen roten Gate, einer stehengebliebenen Reifestufe oder einer Entscheidung,
   deren Re-Evaluierungs-Bedingung vor drei Wellen eintrat, oder einer weiterhin geltenden Hard Rule mit
   eingetretenem Auflösungs-Trigger. Keine fälligen Trigger → je Klasse eine belegte „0 offen"-Feststellung.
   **Ein Trigger ohne Wächter ist eine Absichtserklärung mit
   Verfallsdatum.**
   Der Carveout-Audit-Slice nach Modul 7 schließt vor dem Wellen-Move. Er prüft alle aktiven Carveouts,
   hält deren Prüfdatum und den Statusausgang fest und trägt seinen Audit-Block in die Results-Notiz ein.
4. **Schritt 3 — Closure-Notiz `done/<wave-id>-results.md` schreiben** (per `cp` aus dem vendored
   `wave-results.template.md`, dann füllen). Hält fest, *was gelernt wurde*: geliefert · was
   funktionierte · was anders lief · **Steering-Loop-Einträge** (geschärfte Regel / neuer Sensor /
   benannte Spec-Lücke) · Zeiger aufs Beobachtungs-Register · Folge-Slices · Verifikation (die Belege
   aus Schritt 1). **Ohne Lerneintrag ist die Welle nicht „fertig", nur „weg".**
   **Der Lese-Schritt des Beobachtungs-Registers gehört hierher** (`docs/plan/planning/observations/README.md`,
   Modul 6): jeder Eintrag, dessen `evidence/` **≥ 3** Dateien führt, wandert in die
   Steering-Loop-Einträge und wird zur **verkörperten Regel** mit Herkunfts-Anker
   (`seit wave-<Kennung>`). Der Ausgang steht danach in seiner `state.md`, das Verzeichnis bleibt liegen;
   *gestrichen* trägt dieselbe `state.md`, mit Begründung — still löschen macht die Beobachtung
   ununterscheidbar von einer, die es nie gab.
   Erreicht kein Eintrag 3×, ist *„kein Eintrag über der Schwelle"* die Feststellung, die in die
   Results-Notiz gehört — Auslassen ist keine Antwort. Was **unter** 3× steht, liest diese Closure
   **nicht**; dafür ist der Sichtungs-Schritt der Slice-Planung zuständig (`/plan-welle`).
   **Zugleich gehört die Welle-Plan-Datei per `git mv` nach `done/`** — wegen der repo-lokalen Hard
   Rule 3.3 (Move ≠ Inhalt) als **eigener reiner Move-Commit** (s. Schritt 5). Der Move bricht die
   Inbound-Links (Roadmap + die Welle-Verweise der Slices) **und** die eigenen `../`-Links der Datei
   (jetzt eine Ebene tiefer) → im selben Zug reconcilen, bis `docs-check` grün ist.
   **Paarungen-Kästchen setzen:** Sind die drei Paarungen grün, setzt die Closure in jedem Slice der Welle und in
   jedem Slice ohne Welle, der mit archiviert wird, soweit er etwas geliefert hat, das Kästchen „Die drei
   Paarungen … prüft die Closure der Welle“. Das geschieht im **Inhalt-Commit** der Closure (zusammen mit der Results-Notiz), **vor** dem reinen Move der Welle-Datei und vor
   `archive-welle`: Die Archive sind danach eingefroren, und ein Kästchen in `done/` ohne Haken lässt die Prüfung der
   offenen Kästchen rot werden
   ([ADR-0075](../../docs/plan/adr/0075-offene-dod-haken-in-abgeschlossenen-plaenen-als-gate.md)).
   **Zum Schluss die drei Paarungen prüfen** — erst jetzt, weil sie die gerade entstandenen Einträge
   prüfen: (a) *Anker* — wo ein Steering-Loop-Eintrag das Feld `liegt in <Zielort>` trägt, existiert
   der Zielort und trägt `seit wave-<Kennung>` bzw. `seit slice-<Kennung>`; (b) *Folge-Slice* — jeder genannte
   Folge-Slice existiert als Datei irgendwo im Planning-Lifecycle, nicht nur in `open/`;
   (c) *Register* — jede genannte Kennung `BEO-<KUERZEL>/<slug>` existiert als Verzeichnis im
   Register, und jedes Verzeichnis trägt ein nicht leeres `evidence/`. Rot heißt in allen drei
   Fällen: etwas wurde versprochen und nicht angelegt.
5. **Schritt 4 — Zeitdokumente der Welle archivieren.** Ihre Slice-Dateien, ihr Plan und die
   Review-Reports dieser Slices wandern nach `done/<wave-id>/archive.zip`; an ihrer Stelle bleiben
   gekürzte Stubs — per `cp` aus den vendored Vorlagen `archive-stub-slice.template.md` bzw.
   `archive-stub-wave.template.md`; ein Stub trägt keine Abschnittsüberschriften, Review-Reports
   bekommen keinen. Die **Ergebnisnotiz bleibt vollständig und flach**. Eingesammelt wird nach der
   Welle, nicht nach dem Verzeichnis: die Slices, deren `Welle:` diese Welle nennt, **und** die
   wellenlosen seit der letzten Closure; Slices einer noch offenen Welle bleiben liegen.
   **In diesem Repo:** Der Träger legt für Review-Reports trotzdem Kurzfassungen unter `docs/reviews/` an. Nach
   dem Lauf werden sie entfernt (`git rm`), Verweise auf sie zeigen auf das Archiv, und `Hervorgegangen:` jeder
   Slice-Kurzfassung wird gegen das Beobachtungs-Register abgeglichen.
   **Die Operation gehört in ein Werkzeug, nicht in Handarbeit** — dass das Archiv vollständig ist,
   bezeugt allein der Archivierungs-Commit, und der Move bricht die Verweise auf die bewegten
   Dateien. Liegt der Träger im Repo, führt `make archive-welle WAVE=<wave-id>` ihn; fehlt er,
   sagt das Kommando das selbst.
   **Gibt es noch kein `done/*/archive.zip`, sperrt die Vorprüfung mit `[untergrenze]`:** erst
   `make archive-welle WAVE=altbestand KENNUNG=<K>` (die wellenlosen Slices, gesammelt unter
   `done/altbestand/`), dann die erste Wellen-Archivierung. `KENNUNG` ist Pflicht: eine Kennung
   deines Repos, die beide Commits des Laufs tragen und die dein `commit-msg`-Träger annimmt —
   ohne sie bricht der Lauf ab, bevor er etwas bewegt. Ein Träger ohne Schreibpfad weist den
   Schlüssel `altbestand` mit `[kein-schreib-pfad]` ab; dann bleibt der Altbestand, wo er ist, und
   die Sperre für die Wellen-Archivierung besteht fort — ohne `done/*/archive.zip` gibt es keinen
   Weg an ihr vorbei.
   **Die Grenze zieht die Commit-Abstammung.** Liegt eine Ergebnisnotiz in `done/`, nimmt ein Lauf
   nur die wellenlosen Slices, deren Add-Commit Vorfahr des Add-Commits einer Ergebnisnotiz ist
   oder gleich: `altbestand` die vor irgendeiner Closure, `<wave-id>` die, deren früheste Closure
   in der Abstammung diese Welle ist. Später geschlossene bleiben flach liegen; die Vorprüfung
   zählt sie unter *„bleibt liegen (nach der Grenze)"*. Ein flacher Klon sperrt mit
   `[flacher-klon]` (`git fetch --unshallow` holt die Historie), ein Pfad ohne Add-Commit mit
   `[add-commit]`.
   <!-- ANPASSEN: der Weg zum Träger ist die repo-spezifische Stelle; nenne hier den deines Repos.
        Der Ziel-NAME `archive-welle` ist es nicht. Er kommt aus einem tool-eigenen Fragment, das
        jeder Bootstrap kanonisch neu schreibt — ein umbenanntes Ziel hält darum nicht, und diese
        Anleitung bleibt auf einem Namen stehen, den `make` nach dem nächsten Lauf nicht mehr kennt.
        Der Aufruf endet dann laut statt still; er endet nicht erfolgreich. -->
   Hat dein Repo das Werkzeug nicht, ist die Bedingung nicht eingetreten; **das** gehört als
   Feststellung in die Results-Notiz, nicht in einen Handlauf. Wellen, die vor der Einführung
   schlossen, müssen nicht nachgerüstet werden.
   **Vor der ersten Archivierung den Geltungsbereich deiner Sensoren prüfen:** was auf `done/*.md`
   keilt, sieht die Stubs eine Ebene tiefer nicht mehr und bleibt grün, ohne noch etwas zu prüfen.
   Prüfe ebenso, ob die Link-/ID-Pflichten deines Doku-Gates im Stub gelten — er trägt Kennungen.
6. **Schritt 5 — Wave-Self-Close-Commit + Move.** Der **Self-Close-Commit** (Inhalt) trägt: die
   Results-Notiz + die Welle-Datei §7 (Verweis auf die Results-Notiz; **kein `Status:`-Feld** — der
   Zustand ist die Position) + die Roadmap-Fortschreibung (Schritt 6). **Danach** der reine
   **`git mv`-Commit** der Welle-Plan-Datei nach `done/` und der **Link-Reconciliation-Commit** (Schritt 3):
   Hard Rule 3.3 trennt Move und Inhalt, daher mehrere Commits statt des einen Baseline-Self-Close-Commits
   — die Bewegung bleibt beobachtbar (ein zusammenhängender Zug). Commits via `-F`.
7. **Schritt 6 — Roadmap fortschreiben** (`in-progress/roadmap.md`, im selben Commit): die Welle
   bekommt ihre Zeile in *Abgeschlossene Wellen* (mit Zeiger auf die Results-Notiz), ihr Zeiger
   verlässt *Offene Wellen*. **Befördert wird niemand** — welche Wellen offen sind, sagen die flachen
   Welle-Dateien; die Zeilen unter *Nächste Wellen* bleiben stehen, bis ihre Welle eröffnet wird. Den
   zugehörigen Meilenstein auf *erreicht* setzen, falls die Welle ihn erfüllt; löste ein Trigger eine
   Umplanung aus, bekommt *Historische Trigger-Verschiebungen* ihren Eintrag — eine Schließung ist
   keine Umplanung und gehört nicht dorthin.

## Abschluss

8. `make gates` grün nach dem Commit bestätigen (der Stop-Hook verlangt den Lauf bei einem reinen Doku-Commit
   nicht). Erst wenn **alle sechs Belege** vorliegen — Trigger · Carveout-Audit · Results-Notiz ·
   Archivierung (oder ihre nicht eingetretene Start-Bedingung) · Self-Close-Commit ·
   fortgeschriebene Roadmap — ist die Welle auditierbar geschlossen.

**Merke (Modul 6):** Datum ist *Output*, nie *Trigger*. Wer die Welle am Kalendertag schließt, kappt
halbfertige Slices und produziert genau die Auditierbarkeits-Lücke, die der Harness verhindert.

Gates nicht überspringen. Keine Erfolgsmeldung ohne Command-Ausgabe.
