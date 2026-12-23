# Review-Report: slice-302 — 2026-12-22

**Review-Art:** Gezielte Entwurfsnachschau F-1 der konkreten additiven Formfortschreibung.

**Gegenstand:** R8 auf dem festen Produktstand `da480d025` und der Arbeitsbasis `f2cdb8e83`.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex · **Datum:** 2026-12-22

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

- R7-Formreview `2026-12-22-slice-302-formfortschreibung-review.md`, F-1.
- R8-Entwurf `/tmp/302-form-r8.keSM4A`, `r8-entwurf.patch`, `r8-gegen-r7.patch`, `entscheidung.md`.
  SHA-256 des Entwurfs `5ba6be6a699b4ee7787287a2a216ebf061da757ec4062143286d792d099647ef`, des Deltas
  `38c169ef71e87bf43c4f79506480701312c4e0713753ae0a9f0c80edadb735e7` und des Manifests
  `fdb159814104c7c2f7d15ebc052abcb79b2325bc17cf16ef1935acc559d4dd55`.
- [ADR-0145](../plan/adr/0145-autoritative-prozessuebergaenge-und-konstruktiver-nachweis.md),
  [ADR-0149](../plan/adr/0149-konstruktiver-nachweis-von-namen-und-datensatzwerten.md),
  SPEC-456, SPEC-460 Nr. 12, AGENTS.md §§3.6 und 4, Sensorvertrag `make process-proof-check` und slice-302 §3.

## Findings der Nachschau

| ID | Ausgang | Konkret geprüft |
|---|---|---|
| F-1 | geschlossen im Entwurf | Die R8-Ergänzung umfasst die vollständige konkrete API-Wertfamilie `AttributeRead` im bestehenden Klassen-/Memberselektor. Die Erzeugungsbrücke und der Rückgabeträger bleiben in der vollständig geprüften R7-Auswahl. Der reguläre Checkerfall projiziert die drei tatsächlich zurückgegebenen Felder auf unabhängige Tripel und vergleicht direkt vorgegebene Werte. Die beiden Positionen unterscheiden sich in Endtyp, Attributkennung und Pfad. Anzahl, Zuordnung zur Regelkennung, der bisherige Berechnungsgraph samt unabhängig beobachteter Feldprojektion und die unbedingte leere Lesemenge bleiben belegt. |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Feste Prüfbasis | Geprüft. Beide Patch-Prüfsummen und Manifest-SHA stimmen. Alle 14 Manifestdateien sind gültig; jede der fünf Basisdateien stimmt bytegleich mit `f2cdb8e83` überein. `git apply --check --whitespace=error-all` für den konkreten R8-Patch gegen den unveränderten Worktree endet erfolgreich. |
| Tatsächlicher Umfang R7 → R8 | Geprüft. Die zusätzliche konkrete Wertfamilie im vorhandenen vollständigen Selektor erfasst ihre Klassen-, Konstruktor-, Feld- und Memberformen. Der Entwurf enthält die eng begrenzte Vertiefung eines normalen Checkerfalls und die zugehörigen Sensor- und Planbeschreibungen. Der Produktcode, die Sollformdateien, Ortsregeln, Vergleichsfunktion und neutralen Belege bleiben unverändert. |
| Fachliches Erwartungsorakel | Geprüft. Die erwarteten Werte werden durch direkt vorgegebene Tripel unabhängig von den Konstruktoren der beobachteten Wertklasse gebildet. Die tatsächliche neue Feldprojektion ist im Entwurf nachvollziehbar; sie erfordert noch ihren ausgeführten regulären JDK-Testbeleg. |
| Freigabe und tatsächlicher Nachweis | Geprüft. `entscheidung.md` hält die genaue zusätzliche Formauswahl, die Prüfung der tatsächlichen R8-Artefakte beider JDKs und ihre unabhängige Bestätigung vor dem Sollfortschrieb sowie das nachfolgende vollständige Gate fest. Die vorhandenen R7-Berichte sind als frühere Beobachtungen benannt. Die R8-Ausführung und die tatsächliche Bestätigung der neu aufgenommenen Formen stehen aus. Die spätere produktive Reader-/Writer-/Auditbindung sowie vollständige PG- und E2E-Abnahme gehören weiter zu slice-302. |
| Ausgeführte Arbeit dieses Reviews | Ausschließlich feste Lesekopie, Hash-/Manifestprüfung, Quell- und Patchvergleich sowie lesender Apply-Check. Keine Sensor- oder Testausführung. Keine Repository-, Soll- oder Prüfpolicyänderung. Der Worktree ist sauber. |

## Summary

| Kategorie | Anzahl |
|---|---:|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

## Verdikt

F-1 ist am konkret geprüften Entwurf fachlich geschlossen. R8 ist die freigabefähige konkrete Ausführungsgrundlage
für die additive Formfortschreibung. Die ausdrückliche Entscheidung des Operators und die erforderliche
Genehmigung der zuvor abgelehnten Prüfpolicyänderung stehen weiterhin aus.
Nach ihrer Erteilung folgen der tatsächliche reguläre Unit- und Formlauf auf beiden gepinnten JDKs, die
unabhängige vollständige Bestätigung der konkreten gebauten Formdelta gegen die vorherigen Prüfaussagen und
erst danach der zugehörige Sollfortschrieb. Die vollständigen regulären Gates auf dem konkreten HEAD bleiben
maßgeblich. Dieser Bericht bestätigt den Entwurf und enthält weder eine Freigabe noch einen tatsächlichen
R8-Laufbeleg.
