# Review-Report: slice-199, Nachschau zur Kampagnenberechtigung — 2026-12-07

**Review-Art:** Code. Nachschau zu REC-F1 und zur Umsetzung der geprüften Entscheidung.

**Gegenstand:** `slice-199`, Korrekturcommit `cfbfab64`, Architekturentscheidung im Diff von `8aa30de3`.
Erbstand auf `main` ist `74c4df6a7`. Die Nachschau zu REC-F2 bis REC-F6 bezog sich auf `40a9b788`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10.
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-07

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

- `slice-199` §1 und §3 sowie [AGENTS.md](../../AGENTS.md).
- [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität) und
  [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung).
- [SPEC-299, SPEC-312, SPEC-382, SPEC-383 und SPEC-443](../../spec/specification.md).
- [ADR-0095](../plan/adr/0095-mittel-des-aufrufers-in-den-vertragsfaellen-der-iam-ports.md) Nr. 3.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| REC-F7 | MEDIUM | Die neuen Orakel in `REC-SC-02` verlangen beim erfolgreichen Anlegen und beim Wiederverwenden der Kennung exakt die Eingabereihenfolge der Prüfenden im ausgegebenen `CampaignView`. Ein Adapter, der dieselben Prüfenden mit korrekter Policy-Bindung in stabil normalisierter Reihenfolge zurückgibt, fällt durch, obwohl der Port-Vertrag für dieses Feld keine Ausgabereihenfolge vorgibt. | [LH-FA-42](../../spec/lastenheft.md#lh-fa-42--rezertifizierung), SPEC-312 Nr. 1 und 9, SPEC-299 Nr. 2 c) | [CreateScenarios.kt](../../iam/testing/open-iam-testing/src/main/kotlin/io/github/pt9912/openiam/iam/testing/CreateScenarios.kt) · `saved.reviewers == first.reviewers` und `retry.reviewers == first.reviewers`; auch `REC-SC-01` nutzt den Listenvergleich | nein, das Double liefert Prüfende in Eingabereihenfolge | Orakel verlangt unbelegte Ausgabereihenfolge |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| REC-F1 · Form und fachliche Zielbindung der Erlaubnis | Behoben. Die öffentliche Fixture bindet die Erlaubnis an Principal, Aktion und Ressourcenziel. Das Double erwartet die Mandantenzuordnung, `RECORD`/`CAMPAIGN`, `DRAFT`, die `REVIEWER`-Verknüpfung des geprüften Principals zum selben Vorschlag und fehlende Aufrufangaben. Es vergleicht die vollständige Prüfer-Multimenge. |
| Abgrenzung der vier neuen Gegenproben | Geprüft, ohne weiteren Befund. Der Fall ändert den Prüferkreis bei gleicher Aktion, prüft umgekehrte Reihenfolge positiv und unterscheidet im negativen Fall einen mehrfachen bzw. ruhenden Eintrag. Der Katalog ordnet jede dieser Verletzungen `REC-SC-02` zu. |
| Wiederverwenden einer abgewiesenen Kennung | Geprüft, ohne Befund. Nur der unzulässige Vorschlag verwendet die Kennung zuerst. Ein zulässiger anderer Inhalt mit derselben Kennung legt eine andere Kampagne an. Die Bestandszählung nach der Abweisung ist im Teil-Vermerk ausdrücklich ausgenommen. |
| Fixture-Dokumentation und Umfang | Geprüft, ohne Befund. API und Anwenderdokumentation nennen die drei Ressourcenziele und die Lebensdauer der Erlaubnisse. `REC-SC-02` verwendet den Kampagnenvorschlag. Die zustandsabhängige ruhende Benennung sowie Rollen und Systemrollen bleiben im Teil-Vermerk ausgenommen. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Orakel verlangt unbelegte Ausgabereihenfolge.

## Verdikt

**Merge-blockierend:** ja. REC-F1 ist behoben. REC-F7 betrifft die Eignung des öffentlichen Vertragsfalls für Adapter.

**Übergabe:** Lokal an den Implementer per Review-Report. Die Nachschau war statisch. Die drei Durchstich-Läufe
und die separate Verifikation sind Closure-Nachweise.
