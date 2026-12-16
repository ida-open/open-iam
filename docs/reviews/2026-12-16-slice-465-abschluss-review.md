# Review-Report: slice-465 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3, Spezifikation und Repo-Konventionen.

**Gegenstand:** `10ffbe0aa6027c696692f5539f00d08ba51c5cb6..3b5ccd2385105f13a45d8a4529080fafdd6292cf`.
Erstsichtung der Messkopie auf `0765c3b90`, Nachschau auf `ea4048dec`, Abgleich des offiziellen Plans auf `10ffbe0aa`
und Prüfung der Implementierung auf `cdf25e3a1` und `e99d8c710`. Der technische Kandidat `3b5ccd238` ergänzt Matrix,
Stempel und den Roadmap-Abgleich.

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

- `slice-465` §1 und §3, `wave-011-testabdeckung` §5 sowie die vorausgehenden Referenz-Slices 351, 352, 353 und 459.
- `SPEC-101`, `SPEC-428`, `SPEC-441` Nr. 2 h) (1), `SPEC-453` Nr. 1 und 2, `SPEC-514`, `SPEC-538`, `SPEC-539`,
  `SPEC-542` Anm. 10 und `SPEC-545` Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-010`, `ARC-069`, `ARC-102` und `ARC-103` für die Komposition, die PostgreSQL-Bindung und den ausdrücklichen
  Lebenszyklus. [Architektur](../../spec/architecture.md)
- [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-09](../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework),
  [LH-FA-25](../../spec/lastenheft.md#lh-fa-25--keycloak-als-provisionierungsziel),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) und
  [LH-QA-09](../../spec/lastenheft.md#lh-qa-09--betrieb-in-einem-jvm-prozess-ohne-verteilte-infrastruktur).
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0056](../plan/adr/0056-ausdrueckliche-initialisierung-und-integrationen.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- `AGENTS.md` §3.6 bis §3.9, §4 und §6. Vorgängerbefunde zum selben Modul in den Reviews für
  [Slice 351](2026-12-16-slice-351-abschluss-review.md), [Slice 352](2026-12-16-slice-352-abschluss-review.md),
  [Slice 353](2026-12-16-slice-353-abschluss-review.md) und [Slice 459](2026-12-16-slice-459-abschluss-review.md).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · MEDIUM · Tag nennt mehr als der Fall prüft

- **Befund.** Die Modellprobe beobachtet das Argument am Callback und bleibt grün, wenn die Komposition den
  Callback-Rückgabewert bei `RuleStands` ignoriert. Der Ziel-Tag führt zusätzlich Nr. 2 für eine Probe der statischen
  Zielprojektion.
- **Quelle.** `AGENTS.md` §3.7, `SPEC-101`, `SPEC-453`.
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.
- **Pfad.** `KompositionsStartTest.kt` auf `0765c3b90` · `bindet den Katalog an den Worker` und `SPEC-453 Nr. 1 und 2`.
- **Durch ein Gate verifizierbar.** Nein. Die Matrix prüft die Tag-Stelle.

### F-2 · MEDIUM · Fall schreibt Ist fest, wo die Spezifikation schweigt

- **Befund.** Beide Snapshot-Orakel fordern Referenzgleichheit. Ein wertgleicher, neu erzeugter Snapshot würde
  den Fall rot machen.
- **Quelle.** `AGENTS.md` §3.9, Maintainability.
- **Pfad.** `KompositionsStartTest.kt` auf `0765c3b90` · `assertSame(Basiskomposition.IDENTITY` und
  `assertSame(BlfModelComposition.snapshot`.
- **Durch ein Gate verifizierbar.** Nein. Der Fehlerfall ergibt sich beim Lesen des Orakels.

### F-3 · LOW · Commit löst auf `main` nicht auf

- **Befund.** Der Drift-Eintrag nennt einen Messcommit, der nur im Messzweig erreichbar ist.
- **Quelle.** `AGENTS.md` §6, Reviewer-Skill „Commit löst auf `main` nicht auf“.
- **Pfad.** `roadmap.md` auf `10ffbe0aa` · `Die Vorabmessung auf` mit `ea4048dec`.
- **Durch ein Gate verifizierbar.** Nein. Der Git-Abgleich mit `origin/main` liefert Exit 1.

### Nachschau

- **F-1 geschlossen.** `ea4048dec` entfernt den `SPEC-101`-Tag und begrenzt den Ziel-Tag auf `SPEC-453` Nr. 1.
  Der Fall prüft die Bindungskennung mit einem eigenen, von der Zielkennung verschiedenen Wert. `10ffbe0aa` benennt
  in der Satzmatrix die Callback-Übergabe und dieselbe Zielstelle.
- **F-2 geschlossen.** `ea4048dec` vergleicht beide Snapshots nach Wert und prüft das Fehlen von `identity` im neutralen
  Katalog. Die `assertSame`-Prüfung gilt in beiden Fällen für den am Callback beobachteten Katalog der gestarteten
  Komposition.
- **F-3 geschlossen.** `3b5ccd238` verweist im Drift-Eintrag auf Slice 465 §3. Der Plan verankert die Messkopien am
  veröffentlichten Hauptstand `113504fae` und nennt die einzige abweichende Quelldatei.

### Geltung der Belege

- Beide Fälle verwenden den regulären Konstruktor und den echten `PostgresConnectionPool`. Der JDBC-Ersatz macht
  den Verbindungsbezug und das physische Schließen beobachtbar. Bei konfigurierter Größe eins öffnet jede Wurzel eine
  Verbindung. Der Pool erreicht den Lease-Decorator einmal, im geprüften Profil bleibt er beim Bau unverliehen und
  schließt die gehaltene Verbindung beim Verlassen von `use`. Der Tag zu `SPEC-441` Nr. 2 h) (1) trägt den initialen
  Bezug aus der konfigurierten Quelle.
- Der Callback erhält einmal den jeweils veröffentlichten Katalog. Der Basisfall liest `identity`, der Modellfall
  liest `blf_messperson` und prüft die Abwesenheit von `identity`. Die Beobachtung endet an der Callback-Übergabe und
  vor `initialize(tenant)` oder `attach(tenantId)` der Modellkomposition. Die Ausführung eines Workers, der
  Framework-Lebenszyklus und der SQL- und Transaktionspfad bleiben bei ihren eigenen Trägern.
- Die Zielprobe beobachtet den statischen Referenzeintrag einschließlich Mandant, Zielkennung, Bindungskennung,
  Adresse und Keycloak-Zieltyp. Zielzugriff, Betreiberübernahme, Secret-Auflösung und Verhalten an der Gegenstelle
  liegen bei den Produktfällen. Der enge Tag entspricht diesem Schnitt.
- Die Zeile zu `make test` und die Sensorbeschreibung bilden denselben neuen Umfang ab. Der Zellinhalt im Sensorindex
  umfasst auf `e99d8c710` 192 von höchstens 200 Zeichen. `SPEC-539`, seine Historie und die Gate-Konfiguration setzen
  die Untergrenze der Referenzanwendung auf 65 %. Der Wert folgt der Regel für 814/1.187 gedeckte Zeilen. Der Zuwachs
  beträgt 217 bei gleichem Nenner, bis zu `SPEC-538` fehlen 136 Zeilen.

## Negativbefunde

- `referenzanwendung/src/test/` ist geprüft, ohne offenen Befund. Der Testblob im Kandidaten ist identisch mit der
  geschärften Messfassung.
- `harness/`, `spec/` und `tools/repo/coverage/` sind geprüft, ohne Befund. Sensorbeschreibung und Sensorindex
  entsprechen den Testkörpern. Die Konfigurationszeile und der Wert in `SPEC-539` stimmen bytegleich überein.
- `docs/plan/planning/` ist geprüft, ohne offenen Befund. Die Satzmatrix entspricht den Fallgrenzen und die
  Vorabmessung löst über §3 auf.
- `docs/developer/` und `stempel/` sind geprüft, ohne Befund. Die Matrix zählt zwei neue Unit-Fälle für `SPEC-441`
  und einen für `SPEC-453`. Die Stempel-Köpfe entsprechen den Hashes der gelaufenen Einheiten im vorliegenden
  Protokoll.

## Gelesene Laufbelege

- Der reguläre Lauf auf `e99d8c7107088f210d14a6f65bd78656e5ad227c` endete um 12:04:32 MEZ mit Exit 0. Die XML-Berichte
  zeigen für beide neuen Fälle auf JDK 21 und 25 jeweils null Fehler und null Übersprünge. Die beiden Unit-Stempel
  tragen das protokollierte `PASS`. Die Messdatei von JDK 21 trägt den Eingangs-Hash ihres Unit-Stempels.
- Der Abdeckungsbericht auf diesem Stand weist 814/1.187 Zeilen (68,5 %) bei 65 % Untergrenze aus. Der Matrixlauf
  meldet 2.340 Fälle mit Kennung und null Formbefunde. Für den vollständigen Kandidatendiff blieb
  `git diff --check` leer.
- Das statische Review hat die vorliegenden Laufbelege gelesen. Der Verifier prüft die technische DoD, das Vollgate
  und die Stempel. Die Slice-Closure fährt die beiden durch die Pfadänderung ausgelösten E2E-Läufe und belegt Exit
  und Commit. [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

## Summary

| Kategorie | Gefunden | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 2 | 0 |
| LOW | 1 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Tag nennt mehr als der Fall prüft · Fall schreibt Ist fest, wo die Spezifikation
schweigt · Commit löst auf `main` nicht auf.

## Verdikt

**Merge-blockierend:** nein. Die Nachschau am technischen Kandidaten `3b5ccd238` schließt alle drei Findings.

**Übergabe:** Dieser Bericht begleitet den geprüften Diff zur unabhängigen Verifikation. Die Finding-Klassen gehen
in die Closure von Slice 465 §7 ein.
