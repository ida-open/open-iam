# Nachverifikation von slice-648 am 30.12.2026

**Review-Art:** Unabhängige Nachverifikation von V-1, V-2 und der ausgelagerten Testfixture.

**Gegenstand:** Eigene Archivabzüge auf der Basis von `f83995433` auf `main`.
Verglichen wurden der Git-Baum der ersten Verifikation `64a22ea18f12dfa92672b1b4175b8157e3adf5e9`,
der korrigierte Teststand `6f15f36ce73ccbd8c681978379ed038b0043ef54` und der Lieferbaum
`ece6f0a1bf47d3f6d96c6a66278b7bf62ec45ccb` mit den zugehörigen Stempeln.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`.
**Berichtsform:** `.harness/skills/reviewer.md` @ 18 · **Modell:** GPT-6 (Codex) · **Datum:** 2026-12-30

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

- Plan von slice-648 §§1–3, erste Verifikation, Ergänzung zur Übergabe für Z5, Diff,
  Mutationsaufbau, JUnit-Berichte beider JDKs, Gate-Protokoll und eingecheckte Stempel.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) g),
  SPEC-401 Nr. 1 a) und Nr. 4 a) (5), SPEC-462 Nr. 4, SPEC-123, SPEC-542 Anm. 10.
- [ADR-0164](../plan/adr/0164-wirkung-einer-eigenschreibung-auf-die-ereignisgrundlage-im-beleg.md) Nr. 6,
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
  AGENTS.md §§3–6, `harness/README.md`, `.claude/commands/implement-slice.md` Schritte 17 bis 22.

## Ausgang der Befunde

**V-1 geschlossen.** Im neuen Z5-Fall liest die Kopie auf der Ereignisgrundlage bei `quelle = alt`
die Rollenkennung mit der Endung b3 über die Beziehung. Die fremde Änderung auf `neu` führt beim
Schreiben zur UUID mit der Endung b2. Der Test prüft diesen Wert und den Eingabebeleg für `rolle`.
Nach der Löschung des Pfadziels ergibt die Rekonstruktion des Eintrags `RecordedValue.Open`.
Am gesperrten Stand steht die ausdrücklich als UUID geprüfte Rollenkennung mit der Endung b1.
Die Regel vergleicht mit b3 und führt am aktuellen Stand zu `behalten`.
Die betroffene Identität schließt die Vergabe aus. Der mögliche Entzug liest ein offenes Rollenfeld.
Der Schritt endet mit `FAILED` und `PROVENANCE_MISSING`. Es gibt weder einen vorbereiteten Kontext
noch eine letzte Vorbereitung, eine Anwendung, einen Befehlseintrag oder einen Zähleranstieg.

Der Patch `648-z5-gegenprobe.patch` ersetzt allein für die Befehlsauswertung die Quelle durch
den gesperrten Stand. Die Regel bleibt auf O. Der Handler beobachtet als erste Vorbereitung
`entzug` mit `roleId = 00000000-0000-0000-0000-0000000000b1`. Das JUnit-Protokoll in
`648-z5mutation` zeigt `STEPPED` statt `FAILED` und 37 bestandene Kontrollen. Der Rumpf von Z5
unterscheidet sich im geprüften Stand nur durch den Umbruch und das abschließende Komma beim
Konstruktoraufruf. Der Fall prüft die Standwahl im Kern mit Doubles für Auswertung und Handler.
Die Paketaktivierung mit Typkatalog und ein Datenbankzugriff liegen außerhalb dieses Unit-Falls.

**V-2 geschlossen.** §3 führt `OpenRevocations.kt` als neu. Der Dateistatus gegenüber
dem Hauptzweig ist `A`. Die Tabelle nennt die offene Rollenkennung, die UUID am gesperrten Stand
und die ausbleibende Vorbereitung.

## Findings

Keine neuen Befunde.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| `blf/core/blf-process` | `ProcessRevocationFixture` hält Aufbau, Handler und gemeinsame Prüfungen. Die UUID-Literale für Rollen, Identitäten und Relationsziele tragen den Typ UUID. Alle 37 Testnamen stimmen mit den Kontrollen und den Berichten beider JDKs überein. |
| `ProcessRevocationTest.kt` | Die direkte Ausführung führt die Ergebnisse je Weg. `ObservedSteps` zählt den beobachteten Eintrag nach dem Zurücksetzen für die Auswahl. Die Erwartungen an Reihenfolge, sichtbare Ergebnisse und Zugriffszahl bleiben erhalten. |
| `docs/plan`, `harness` | Dateitabelle, Matrix, Sensorindex und Beschreibung der Prüfung stimmen mit dem Test überein. Die Hauptquellen bleiben unverändert. |
| `stempel` | Der letzte Commit ändert nur die sechs Teststempel und drei Messdateien. Die Eingangs-Hashes entsprechen den sechs PASS-Zeilen. Die drei Prüfsummen stimmen mit den Messdateien überein. |

## Sensorbelege

`648-z5fixture.log` belegt am 30.12.2026 von 12.40 bis 12.46 Uhr MEZ Exit 0 für
`make -k solid-check docs-check-host test contract-test integration-test spec-abdeckung stempel-check gates`.
Die zuvor beanstandete Klassengröße ist ohne Änderung der Schwelle behoben.
`648-z5jdk21.xml` und `648-z5jdk25.xml` bestätigen je 37 Fälle ohne Fehler oder Auslassung.
637 Vertragsfälle bestanden. Die drei Integrations- und zwei Generatorstempel stimmen einzeln
mit den übernommenen PASS-Hashes überein. `make stempel-check` nennt keine fehlende Einheit.
Die Matrix weist 4871 Fälle mit Kennung, 576 Festlegungen ohne Nachweis und null Befunde aus.
Je JDK sind 3968 Formen ohne Befund. Alle 23 Module erreichen die Untergrenze.
`git diff --check` blieb leer. Die Nachverifikation hat die vorliegenden Laufbelege ausgewertet.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen.

## Verdikt

**Merge-blockierend:** nein. Beide Lieferpunkte und die Abnahmematrix sind zusammen mit der
ersten Verifikation bestätigt. Die Befunde F-1 bis F-9 bleiben geschlossen.

**Übergabe:** Die vollständigen Läufe von `make e2e-embedded` und `make keycloak-e2e-embedded`
stehen für die Closure noch aus. Die übrigen Abschluss- und Wellenpflichten gelten wie im Erstbericht.
