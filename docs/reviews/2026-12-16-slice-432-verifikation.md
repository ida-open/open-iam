# Verifikation: slice-432 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Spezifikation und Plan.

**Gegenstand:** `slice-432`, Basis `5e1bb0858`, Kandidat `2c34ea6313867a49a1e90ad41e1ddf2bfdda45c4`.

**Rolle:** `.claude/agents/verifier.md` · Codex · **Datum:** 2026-12-16.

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

- Slice 432 §1–3 und §5–7, `SPEC-545` Anm. 12 Nr. 2 c), 3 b) und 4–6, `SPEC-542` Anm. 10 Nr. 7.
- [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md),
  [ADR-0114](../plan/adr/0114-kennungen-aus-vertragsberichten-pruefen.md) und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md).
- [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md) und
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme).
- `AGENTS.md` §3.8, §4 und §6, `.claude/commands/implement-slice.md`,
  `v7.0.0` · `regelwerk/modul-11-verification.md`.

## Findings

Die bisher geprüften fachlichen Zusagen entsprechen dem Kandidatenstand.

## Abgleich der Lieferpunkte

- **Entscheidung.** Die Folge-ADR steht in Datei und Index auf `Accepted`. Ihre Teilablösung umfasst ausdrücklich
  den zusätzlichen Matrixblock und den Einheitenstatus. Die geschärften Stellen `SPEC-545` Anm. 12 Nr. 2 c),
  3 b) und 4–6 sowie die Historienzeile sind im Diff vorhanden. Die bisherigen Kennungslinks folgen weiterhin
  der geltenden Entscheidung.
- **Leser und Status.** `build/stempel/einheiten` bestimmt die registrierten Integrationskennungen. Das Werkzeug
  prüft Form, Eindeutigkeit, vier Stempelzeilen und den berechneten Hash. Es unterscheidet den passenden Stempel,
  fehlende Datei, ungültige Form, abweichenden Hash und nicht stempelbare Einheit. Die Integrationstabelle sortiert
  nach Kennung. Fehlende oder fehlerhafte Auswertungseingänge ergeben Exit 2 vor der Ausgabe. Hinweise zu
  einzelnen Integrationsbelegen lassen einen ansonsten befundfreien Lauf mit Exit 0 enden.
- **Testbelege.** `integrationsstatus` hält die sortierte Statusmenge und den Fallstatus `nicht bewertet`. `voll`
  hält die leere Integrationstabelle. `integrationsregister_*` und die gezielten Hash-/Leseproben belegen Exit 2,
  dessen Vorrang und den Erhalt der Ausgaben bei Eingangsfehlern. Das Protokoll `matrix-5f0468e35.log` führt
  59 bestandene Beispiele und 110 beobachtete rote Gegenproben. Der Lauf schrieb den Fixture-Stempel
  `ae889a68c252e3cc4a689bb1a022dd509379d321f0cc444535e8952d85598503`. Der Kandidat enthält diesen Stempel.
- **Werkzeuggrenze.** Der einzige neue Skriptaufruf nutzt den physischen eigenen Werkzeugbaum. Im getrennten
  Prüfbaum liest der neue Pfad explizite Hashdaten aus Dateien. Die statische Prüfung bestätigt die Begrenzung
  auf den eigenen Werkzeugbaum. `kanonische-wurzel.log` belegt Exit 2 bei Fixture-Daten im kanonischen Lauf
  sowie bytegleichen Erhalt bereits erzeugter Fallliste und Matrix. Dieser Verifikationslauf liest Belege.
- **Matrix und Stempel.** Der tatsächliche Lauf auf Linux x86_64 meldet 2.195 Fälle mit Kennung,
  508 Festlegungen ohne Nachweis und 0 Befunde. Archiv, Persistenz und Keycloak stehen als `Einheit PASS` in der
  versionierten Tabelle. Jede Kennung wurde gegen die tatsächliche Registrierung geprüft. Beide Hashspalten
  des Laufprotokolls stimmen je Einheit mit der vierzeiligen Stempeldatei des Kandidaten überein. Alle drei
  Matrixlinks zeigen relativ auf die zugehörige Datei. Der Git-Diff der Matrix ergänzt genau zehn Zeilen.
- **Fallliste und E2E.** Der unabhängige `cmp` der erzeugten und gesicherten alten Fallliste ergibt Exit 0.
  Beide führen SHA-256 `a5aa62113b1a284ed8d514154e56dd15a1297d42f5d6b57ccd45bc8ca51d5b11`. Die tabulatorgetrennte
  Fallliste behält ihren bisherigen Vertrag. Die Make-Verknüpfung und das
  E2E-Berichtsskript sind unverändert. Die Doku führt Stempel und aktualisierte Matrix für diesen Bericht auf
  demselben sauberen Commit. Der Pfadabgleich nach `SPEC-542` Anm. 10 Nr. 7 ergibt keinen E2E-Auslöser.
- **Plan-vs-Code.** Der Diff enthält die Folge-ADR und ihren Index, Spec, Sensoren, Entwicklerdoku, das Werkzeug,
  seine Fixtures, die erzeugte Matrix und den neuen Fixture-Stempel. Die Lieferpunkte von §2 stimmen mit den
  Abgrenzungen aus §1 überein. Fallberichte behalten ihre bestehende Ablage, und der Matrixlauf bleibt ein
  Diagnosewerkzeug. Der zugehörige Selbsttest ist ein Gate. `git diff --check` ist grün.

## Gate und Übergabe

Das Vollgate-Protokoll `gates-2c34ea631.log` bestätigt den Fixture-Stempel, 2.729 geprüfte Dateien
mit 0 Dokumentationsbefunden, die gültigen Stempel und den bestandenen E2E-Berichtsselbsttest
mit 60 Beispielen und 76 Gegenproben. `gates-passed.head` nennt den vollständigen Kandidatenhash.
Der mit diesem Nachweis geschriebene Arbeitsbaumhash lautet
`edac99b6c1c35a54ecd7c9541192d80753ab5d80f6d3318996757cac0cbd81a2`.
Beim Ablesen des exakten Nachweises war der Zweig auf dem Kandidatenstand sauber.
Die [Code-Review-Freigabe](2026-12-16-slice-432-review.md) gilt für denselben Kandidaten. Beide früheren
Review-Befunde wurden unabhängig nachgeschaut.

**Verdikt.** Die fachliche DoD und ADR-Konformität sind auf `2c34ea631` bestätigt. Slice 432 ist auf diesem
Stand für die Planner-Closure freigegeben. Der nachfolgende Merge `25121eecc` übernimmt den veröffentlichten
338-Abschluss mit neuen Integrationsdaten. Die Matrix und Gate-Belege auf dem späteren Liefercommit sind daher
neu zu prüfen. Die Planner-Rolle führt Abschlussnotiz, Risikoausgang, Registerzuordnung und getrennten
Lifecycle-Wechsel. Die Paarungsprüfung gehört zur Wellen-Closure. Für diese interne Werkzeugänderung ist
der Validator nicht anwendbar.
