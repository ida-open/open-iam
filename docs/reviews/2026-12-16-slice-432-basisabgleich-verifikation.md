# Verifikation des Basisabgleichs: slice-432 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done auf dem zusammengeführten Prüfstand.

**Gegenstand:** `slice-432`, Erstverifikation `2c34ea631`, Hauptbasis `38c99b67e`,
Merge `25121eecc49cf654ead44f844fe3248497ec99a8`.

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
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md).
- [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme), `AGENTS.md` §3.8, §4 und §6.
- [Erstverifikation](2026-12-16-slice-432-verifikation.md),
  `v7.0.0` · `regelwerk/modul-11-verification.md`.

## Findings

Die bisher geprüften fachlichen Zusagen entsprechen dem zusammengeführten Stand.

## Prüfung auf dem Merge-Stand

- **Abgrenzung.** Beide direkten Eltern stimmen mit dem freigegebenen 432-Kandidaten und der veröffentlichten
  338-Basis überein. Alle durch den Merge übernommenen 338-Dateien wurden gegen den Git-Bestand der Basis
  verglichen. Die generierte Matrix und die zusammengeführte Sensor-Tabelle wurden getrennt geprüft. Im
  Harness-Index wurde die 338-Beschreibung der Persistenzintegration übernommen. Die 432-Sensorbindung
  ist erhalten. `git diff --check` ist grün.
- **Betroffene Einheiten.** Die echte Matrix meldet 2.198 Fälle mit Kennung, 508 Festlegungen ohne Nachweis
  und 0 Befunde. Sie ergänzt gegenüber der veröffentlichten Hauptbasis genau den zehnzeiligen Integrationsteil.
  Ein unabhängiger Vergleich ohne diesen Block ergibt bytegleiche Git-Matrizen. Archiv, Persistenz und Keycloak
  stehen mit `Einheit PASS` und stabilen relativen Stempellinks in der Tabelle. Die tatsächliche Registrierung,
  beide Hashspalten auf Linux x86_64 und der jeweilige Git-Stempel stimmen für alle drei Einheiten überein.
  Der aktualisierte Persistenzeingang beginnt mit `62c67d8d`.
- **Fallliste und E2E.** Der gesicherte Lauf mit dem Werkzeug aus `38c99b67e` endete mit Exit 0. Die daraus
  erzeugte Fallliste und die erneuerte 432-Fallliste sind im unabhängigen `cmp` bytegleich. Beide tragen SHA-256
  `d66efcfe29982b7069c25db8d4c64f4e3cb788b37c01363a6ee5bca312d17983`. Make-Verknüpfung, E2E-Bericht und
  sein Sensor entsprechen der Hauptbasis. Der 432-Diff gegenüber `38c99b67e` löst keinen E2E-Lauf aus.
- **Vertrauensgrenze und Fixtures.** Hashleser, vorbereitender Fixture-Treiber, Beispielsatz, Spec und
  Fixture-Stempel haben dieselben Git-Blobs wie im bereits verifizierten `2c34ea631`. Die geprüfte Begrenzung
  auf den eigenen Werkzeugbaum und die Behandlung expliziter Fixture-Daten gelten für denselben Code.
  Die 59 beobachteten Beispiele und 110 Gegenproben gehören zum unveränderten Fixture-Eingang.

## Gate und Übergabe

Das Protokoll `gates-25121eecc.log` meldet 2.733 Dokumentationsdateien ohne Befund, gültige Stempel,
Übernahme des passenden Fixture-Stempels und 60 bestandene E2E-Berichtsbeispiele mit 76 Gegenproben.
Der HEAD-Stempel entspricht dem Prüfcommit. Der unabhängig nachgerechnete Arbeitsbaumhash
`fd713fe5816a6c9a8388f470fb09548ce884849fbe751458527680782f7b8e82`
stimmt mit dem Vollgate-Stempel überein. Der Arbeitsbaum ist sauber. Die
[Code-Nachschau](2026-12-16-slice-432-basisabgleich-review.md) gibt denselben Stand frei.

**Verdikt.** Die fachliche DoD und ADR-Konformität bleiben am geprüften Basisabgleich `25121eecc` bestätigt.
Die spätere Zusammenführung mit dem veröffentlichten 341-Abschluss braucht einen frischen Matrix-,
Stempel- und Gate-Nachweis auf ihrem Liefercommit.
