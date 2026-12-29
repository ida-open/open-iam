# Review-Report: slice-745 — 2026-12-29

**Review-Art:** Code, gezielte unabhängige Nachschau vor dem Fortschreiben der JVM-Sollformen.

**Gegenstand:** slice-745, §3 R21, Zweig `slice-745`. Bezug auf `main` ist `c783a9ad1`.
Geprüft sind die Änderungen an `Basiskomposition.kt`, die Bindung an `IssuerRejections.kt`,
`JvmProofPolicy.java`, der Kandidat für `tools/repo/process-proof/soll.tsv` sowie die zugehörigen Sensorangaben.
Die SHA-256 der geprüften vollständigen Soll-Datei ist
`7b2649142fde6c4be6b2c067920f7cd25833955285d625f23f8bf01197d7054e`.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-29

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

- slice-745 §3 R21, `AGENTS.md` §3.6 und §4, `make process-proof-check` mit Sensorbeschreibung.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  [LH-QA-19](../../spec/lastenheft.md#lh-qa-19--architekturkonformität-prüfbare-ausnahmen-und-durchsetzung).
  ARC-004, ARC-008, ARC-025, ARC-055, ARC-056, ARC-073, ARC-101.
  [ADR-0093](../plan/adr/0093-obergrenze-der-abweisungen-je-aussteller-und-zeitfenster.md),
  [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0148](../plan/adr/0148-vollstaendiger-konstruktiver-prozessnachweis.md) und
  [ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md).
- Suchbegriffe in der Spezifikation waren `Struktur-Fitness der Prozesswirkung`, `Sollform`,
  `ISSUER_REJECTION_LIMIT`, `EVENT_CAUSES_RETENTION` und `EVENT_CAUSES_CLEANUP_INTERVAL`.
  Gelesen sind SPEC-082, SPEC-352 Nr. 7 b), SPEC-418, SPEC-419, SPEC-533 und SPEC-534.
- Ausgaben des roten Laufs in `proof745a.log`, `actual.tsv`, `shapes-21.txt` und `shapes-25.txt`,
  Auszüge `ctor-*.tsv` und `settings-*.tsv`, Vorschlag `soll.patch` samt `soll.tsv`.
  Die alten Instruktionen stammen aus vorhandenen Berichten der Arbeitskopie `open-iam-adr240`.
  Für jeden einzelnen verwendeten Körper stimmt seine SHA-256 mit dem bisherigen Soll überein.

## Findings

Keine Findings im geprüften Ausschnitt.

## Nachschau zu R21

1. **Auswahl.** Die Auswahl von `Basiskomposition.<init>` trifft weiterhin auf Haupt- und Maskenkonstruktor.
   Die einzige Änderung der Auswahl nimmt zusätzlich `WorkAndRestoreSettings.validate` auf. Damit bleiben auch
   die ausgelagerten Prüfungen erfasst, obwohl der alte Konstruktorname weiterhin trifft
   ([ADR-0237](../plan/adr/0237-eintrag-der-auswahlliste-ohne-treffer.md)).
   Die Prüfung auf leere Einträge, Ortsregeln, Vergleich und JDK-spezifische Sollwerte bleiben unverändert.
2. **Hauptkonstruktor.** Hinzu kommt der letzte Parameter `issuerRejectionLimits` in Slot 43 samt Nullprüfung.
   Die Sequenz 1713–1755 verdrahtet `IssuerRejections` mit Unit of Work, Sicherheitsspeicher, Audit, Installation,
   Uhr, Bereitschaft, diesen Grenzen, Gruppengröße aus Slot 18 und Observability aus Slot 40. Die gemeinsame
   Standursacheninstanz bleibt an die Zuweisungsschranke gebunden. Nach Zuordnung der verschobenen lokalen Slots
   und Sprungziele bleiben die übrigen Ausführungspfade einschließlich beider Ausnahmebereiche erhalten.
3. **Startprüfung.** Beide erfolgreichen Wege der Prüfung des Pseudonymschlüssels führen zu 542. Der Aufruf
   bei 565 liegt vor dem Poolbau bei 796. In Reihenfolge und Quelle erhalten sind Prüfintervall, Threadzahl,
   Gruppengröße, Aufbewahrungstage, Restore, Audit-Schlüssel und Bereinigungsintervall. Die ersten drei
   Prüfaufrufe und die vier bedingten Sprünge im ausgelagerten Körper entsprechen den alten Prüfungen.
   Tage kleiner eins, Restore ohne Audit-Schlüssel und ein Intervall unter einer Sekunde führen jeweils zu
   denselben Ausnahmen, Fehlercodes und Parameter- bzw. Portnamen. Kotlin prüft beide Dauern erneut auf null.
4. **Maskenkonstruktor.** Das Bit 1024 der zweiten Maske (Slot 45) steuert den neuen Parameter. Bei gesetztem
   Bit erzeugt die Maske 3 beide Standardwerte von `RejectionLimits` (100 und eine Stunde). Bei gelöschtem Bit
   bleibt der übergebene Wert erhalten. Der Aufruf bei 682 erhält ihn in beiden Fällen aus Slot 43.
5. **Geschlossene Menge.** Auf JDK 21 und 25 meldet der rote Lauf jeweils genau die beiden alten Konstruktoren
   als fehlend und die drei neuen Formen als zusätzlich. Die SHA-256 aller drei Körper wurde je JDK aus den
   gelesenen Instruktionen neu bestimmt. Der Patch entspricht dem exakten Dateivergleich. Alle übrigen 3952
   gemeinsamen Einträge sind unverändert. Je JDK stimmen die 3955 gemeinsamen und der eine spezifische Eintrag
   in beiden Richtungen mit allen 3956 tatsächlichen Formen überein.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `tools/repo/process-proof/` einschließlich Auswahl, Prüfer und Sollformen | geprüft, ohne Befund |
| `referenzanwendung/src/main/` einschließlich beider Konstruktoren und Startprüfung | geprüft, ohne Befund |
| `blf/core/blf-security/src/main/` für Parameterbindung und Standardwerte | geprüft, ohne Befund |
| `harness/` und `harness/sensors/` für die Auswahl der Startprüfung | geprüft, ohne Befund |
| `docs/plan/planning/`, `docs/plan/adr/` und `spec/` für die Maßstäbe von R21 | geprüft, ohne Befund |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine.

## Verdikt

**Merge-blockierend:** nein für die geprüfte Solländerung. Die Auswahl wächst und die bewahrten Prüfungen
bleiben wirksam. Für diesen Patch ergibt sich aus §3.6 keine zusätzliche ADR- oder Operatorfreigabe.

**Übergabe:** Der Implementer kann den geprüften Patch übernehmen. Die Nachschau nutzte vorhandene
Laufausgaben ohne eigenen Build. Der grüne Lauf von `make process-proof-check` nach dem Fortschreiben,
der vollständige Slice-Review und die Verifikation bleiben gesonderte Belege.
