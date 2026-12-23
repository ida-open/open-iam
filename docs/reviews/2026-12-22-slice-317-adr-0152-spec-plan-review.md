# Review-Report: slice-317 · ADR-0152 R1 — 2026-12-22

**Review-Art:** Gemeinsames Design-/Spezifikations- und Plan-Review gegen Lastenheft, bestehende ADRs, Architektur
und Transaktionsvertrag.

**Gegenstand:** [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) Proposed, `gesamt.patch` in
`/tmp/317-vaultbindung-r1.S3aQGO/` , mit den Plänen 317, 280 und 279.

**Skill:** `.harness/skills/reviewer.md` @ Version 12 ·
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-22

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

- Plan 317 R3 auf `00ed7c1be` , beide offenen Pläne 279 und 280. Zusammengesetzte feste Prüfgrundlage `base/` gemäß
  Architect-Übergabe, Revisionsstand 061 `ab254a46c` einschließlich
  [ADR-0150](../plan/adr/0150-gebundene-schreibmenge-der-objektpersistenz.md) und die ausdrücklich freigegebene
  566-R2-Fassung von [ADR-0151](../plan/adr/0151-aufrufgebundene-standursachen-der-prozessauswertung.md). Die
  SQL-/Port-/Memory-/UOW-/Vertragsquellen des Tresors sind im Vergleich zwischen `00ed7c1be` und `ab254a46c` gleich.
  Die Formbildung auf `36fa096bc` in 317 wurde als Anschlusskontext gelesen.
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
  [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md), SPEC-235 Nr. 3/4/7, SPEC-236 Nr. 1/2/5/7/8,
  SPEC-237 Nr. 4/5, SPEC-239, SPEC-240 Nr. 1, SPEC-241 Nr. 2/3, SPEC-386 Nr. 6, SPEC-401 Nr. 3/4, SPEC-441 Nr. 1/2,
  SPEC-500, SPEC-532, ARC-061/062/072, bestehende REKEY_VAULT-Sequenz. Vorangegangene Code- und Verifikationsbefunde
  zu 314, insbesondere versionsbezogene Referenzwirkung und Fehlerabbildung.
- `AGENTS.md` , `harness/README.md` , `harness/conventions.md` , `.claude/agents/reviewer.md` und Reviewer-Skill.
  Baseline v7.0.0, Modul 10, Finding-Kategorien und Normabgleich.
- `sha256sum -c SHA256SUMS` und `git apply --check ../gesamt.patch` auf der festen Basis erfolgreich. SHA-256
  Gesamtpatch `8079f8c765f47487423bd7ffc8d6e3465fcebe26a20b86984f4494593ffcd57d` , Spec-/ADR-Patch
  `94571854739504cff16841a8bf4425e0dc8f632226fb30b93601473654305a26` , Planpatch
  `ec247f3eb2a18dc9207db54c2c5c863525dc57e711cc24c29cf343d87288ad7e` . Die §2-Lieferpunkte stimmen in allen drei
  Plänen bytegleich mit der festen Prüfbasis überein.

## Findings

Jedes Finding folgt §Output-Schema des Reviewer-Skills und v7.0.0 · `regelwerk/modul-10-review-harness.md`
§Ziel-Form: Reviewer-Skill.

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die neue Prüfung bezeichnet gültigen Commit, Abbruch und Wiederlesen, ohne einen tatsächlich zeitlich überlappenden Vertragsfall zu verlangen. Rein nacheinander durchgeführte Transaktionen erfüllen das angegebene Orakel auch ohne die zugesagte Eintragsbindung bis Transaktionsende. | [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität), SPEC-236 Nr. 8 j), SPEC-441 Nr. 2 c), Reviewer-Skill §Prüfungen im Plan- und Code-Review | `spec/specification.md` · VLT-CT-07 „anschließend Commit bzw. Abbruch und Wiederlesen“; [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) · Fitness Function; slice-317 §3 · „führt VLT-CT-07 in der regulären Memory-Vertragsbindung“ | ja, regulärer zeitlicher Eintragsvertrag in den gemeinsamen Memory- und PostgreSQL-Fällen, kontrollierte Beobachtung bis Commit/Abbruch mit endlicher Frist und vollständigem anschließenden Bestand | Tragende zeitliche Zusage ohne hinreichende Prüfform |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Anlass und gewählter Portvertrag | Geprüft, ohne Befund. Bestehende reine `find`-/`get`-Lesung und vollständige Ersetzung durch `reseal` sind im Port, in `PostgresPseudonymVault` und in `MemoryPseudonymVault` unabhängig voneinander verkörpert. Der lesbare Stand einer vollständigen Fortschreibung ist im bestehenden Vertrag nicht über die ganze Mutation gebunden. Der Entwurf ergänzt diese Bindung innerhalb der vorhandenen UOW und Datenform. |
| Normrang, bestehende Entscheidungen | Geprüft, ohne Befund. Die gemeinsame Transaktionsklammer, geschützte persistierte Form, vollständige Fortschreibung und öffentliche Adapterverträge folgen [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität)/33 und [ADR-0027](../plan/adr/0027-pseudonymisierung-im-framework.md)/0060. Die bestehenden Entscheidungen bleiben unverändert. Die vor dem ersten Release geltende Signaturstandpflicht bleibt erhalten (SPEC-532). [ADR-0152](../plan/adr/0152-gebundener-tresoreintrag-bei-mutationen.md) steht im Index als Proposed. |
| Fachlicher Eintragsvertrag | Geprüft, ohne weiteren Befund. Vollständiger aktueller Stand nach der Sperre, unbekannter Eintrag, Geltungsraum, reine Lesungen und vollständige Referenz-/Suchschlüsselwirkung sind mit SPEC-236 Nr. 2/5/7/8 und SPEC-237 Nr. 4/5 abgeglichen. Der Entwurf hält den bestehenden Konflikt-/Ausfallvertrag und die engere Wiederholung des Anlegens. Die gemeinsame Sperrreihenfolge aus SPEC-386 Nr. 6 erhält den Vorrang der Siegelschlüsselzeile. |
| Versionen, Writer und Prozesswahl | Geprüft, ohne weiteren Befund. Der Entwurf bindet die Referenzänderung und Siegelung an die tatsächlich geschriebene Version. Der Plan hält die bestehende Prüf- und Vorbereitungsreihenfolge nach SPEC-235 Nr. 4 und SPEC-401 Nr. 3/4, einschließlich Herkunft, Eindeutigkeit, Audit/Outbox und gemeinsamer Rücknahme. Der reine Formvergleich und die schreibfreie Vorbereitung bleiben geschuldet. |
| Worker, Rückführung und Folgen | Geprüft, ohne Befund. SPEC-241 Nr. 2 b) verpflichtet zur vollständigen aktuellen Eintragslesung im Lauf. Die bisherige Behandlung der Schlüsselzustände, Gruppe, Fehler, Versuch, Lease, Fencing, Wiederanlauf und unveränderte Objektversionen bleibt bestehen. 280 erhält die konkrete Übergabe aus 317, 279 den normalen Lesevertrag und die gemeinsame AAD-Bildung unter den bestehenden Rückführungsregeln. |
| Prüfform und Bestand | Geprüft, abgesehen von F-1. Beide konkreten Vertragsanbindungen bestehen tatsächlich. `PseudonymContracts` führt den Memory-Vertrag mit der vorhandenen steuerbaren Zeitform, `PersistenzVertragsfaelleTest` führt den PostgreSQL-Vertrag mit eingeschränktem Anwendungslogin. Beide führen feste Sollkennungsmengen. `PseudonymVaultContract` und `PostgresPseudonymVaultIntegrationTest` sind reale Träger. Die vorhandenen VLT-CT-01–06 bleiben im Wortlaut vollständig erhalten. Die regulären Fach- und E2E-Pflichten verbleiben in den Plänen. |
| Planung und Dateibesitz | Geprüft, ohne Befund. 317 bleibt im reservierten disjunkten Pseudonym-Bauabschnitt. Der gemeinsame Port-, Adapter-, Writer-, Prozess- und Prüfabschnitt folgt erst der tatsächlichen Übergabe. Die Lieferpunkte aus §2 aller drei Pläne bleiben unverändert, §3 konkretisiert die neuen Verträge. Die vorhandenen Make-Targets sind in `repo.mk` definiert. |

Der Quervergleich der Spezifikationsstellen nutzte die Suchausdrücke `PseudonymVault` , `Tresoreintrag` , `reseal` ,
`VLT-CT` , `Sperrreihenfolge` , `getForUpdate` , `TOKENIZED` , `REKEY_VAULT` und die Kennungen
SPEC-235/236/237/239/240/241/386/401/441/500. Die Eintragsbindung, das Transaktionsende, die Rückführung, die
vollständige Suchschlüsselmenge und die bereits vorgesehenen E2E-Fälle sind mit den oben genannten Stellen
abgeglichen.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Tragende zeitliche Zusage ohne hinreichende Prüfform.

## Verdikt

**Merge-blockierend:** ja. F-1 betrifft die Abnahmeform der zentralen neuen normativen Zusage. Der vorgeschlagene
fachliche Vertrag und die ergänzende Portoperation sind inhaltlich tragfähig. Die ausdrückliche zeitliche Prüfung
muss in der gemeinsamen Entwurfsfassung vor ihrer Freigabe mit den vorhandenen Prüfanbindungen verbunden werden.

**Übergabe:** F-1 an Architect und Planner, danach gezielte unabhängige Nachschau des gemeinsam korrigierten
Entwurfs. Dies war ein statischer Review der festen Entwurfsfassung. Kein Produktcode wurde geändert,
Produktprüfungen und Verifikation sind Teil der späteren Implementierung und Closure.
