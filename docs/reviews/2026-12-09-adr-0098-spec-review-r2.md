# Review-Report: ADR-0098 Spezifikationsnachzug, Nachschau — 2026-12-09

**Review-Art:** Unabhängige Nachschau der neun Befunde und des Korrekturdiffs.

**Gegenstand:** `32d51306f..3da8b1356`.

**Skill:** `.harness/skills/reviewer.md` @ Version 10
**Modell:** GPT-6 · **Datum:** 2026-12-09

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

- [Erstbericht](2026-12-09-adr-0098-spec-review.md) und
  [angenommene Entscheidung](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).
- `slice-295` vor `slice-057`, `AGENTS.md` §3 und `ARC-004`, `ARC-087`.
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-38](../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-6 | HIGH | Bei einem über `result` berechneten Feld kann `fieldReads` leer sein. Der Port liefert nicht, welche früheren Regelergebnisse dieses Feld oder eine Regel tatsächlich verwendet hat. | [ADR-0098 Nr. 1–2](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-457](../../spec/specification.md#spec-457--verträge-zwischen-prozesskern-katalog-und-auswertung) · `CandidateStepInputs` | Ja, später `make durchstich` | Handlung ohne Port |
| F-10 | HIGH | Die Abweisung des schreibenden N-Handlers gibt den laufenden `tx` ohne zugesicherten Teilrollback zurück. Ein gefangener Fehler kann beim erfolgreichen O die vor der Abweisung geschriebene N-Teilwirkung mitfestschreiben. | [ADR-0098 Nr. 5](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-401](../../spec/specification.md#spec-401--befehle-eines-prozesses) · `Weist sie N mit OWN_ADVANTAGE_REJECTED ab` | Ja, später `make durchstich` | Ersatzwirkung ohne isolierten Erstversuch |
| F-11 | MEDIUM | Die Rückwechselgrenze speichert Branch und Versionsnummer, aber kein N-Ziel. Wenn eine belegte Eigenänderung die Kandidatenziele am selben Branch vertauscht, kann der Kern beim Wiederanlauf den gesperrten Zweig nicht bestimmen. | [ADR-0098 Nr. 6](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md) | [SPEC-124](../../spec/specification.md#spec-124--prozessinstanz) · `branchReturns[] { branchId, throughObjectVersion }` | Ja, später `make durchstich` | Rückwechselbeleg ohne Zielkennung |

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| F-1, Fehler-Audit | Geschlossen. Bei Herkunftsmangel trägt das Ereignis nur belegte Versionen, erfolgreiche Auswahl führt beide. |
| F-2, Eindeutigkeit | Geschlossen. Die gewöhnliche und die Folgeanlage haben getrennte kanonische Schlüssel. Eindeutigkeit und Upgrade liegen beim autoritativen Speicherkatalog. |
| F-3, Branch ohne Regellauf | Geschlossen. Ein Besuch hat eine Wegwechselzahl und kann `NOT_EVALUATED` ohne `decisionId` festhalten. |
| F-4, Vorrang | Geschlossen. Ist der N-Zweig gesperrt, gilt O auch bei verschiedenen Effekten. F-11 betrifft die darstellbare Identität des gesperrten Ziels. |
| F-5, Zuweisung | Geschlossen. Die frische Eigengunstprüfung läuft ausdrücklich vor `NO_EFFECT` und dem möglichen Fallback. |
| F-6, Auswertungsvertrag | Der Port trägt Modell und Positionsversionen für O und N, bewahrt den bisherigen ABI und ergänzt die Schreibseite. Die Abhängigkeit von verwendeten Regelergebnissen bleibt offen. |
| F-7, Folgekorrelation | Geschlossen. Ereigniskennung, fachliche Zeit und Korrelation stammen aus dem Versionsbeleg. Der Folgeschritt benutzt deren Korrelationssperre. |
| F-8, Zuordnung | Geschlossen. Die Herkunft je Objektversion hat ihren eigenen Port im abschließenden Datensatzkatalog. |
| F-9, Trace | Geschlossen. Die Auswertungsgrundlage nennt tatsächlich überlagerte Versionen und Attributpositionen. |
| Compiler und Audit-Hashes | Geprüft, ohne neuen Befund in Erreichbarkeit, Scope und kanonischer Form bestehender Ereignisse. |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 1 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Handlung ohne Port · Ersatzwirkung ohne isolierten Erstversuch ·
Rückwechselbeleg ohne Zielkennung.

## Verdikt

**Merge-blockierend:** ja. Offene Punkte betreffen die Herkunft von Regelergebnissen, den Ausschluss von
Teilwirkungen beim Fallback und die feste Identität des gesperrten Zweigs.

**Übergabe:** Statische Nachschau und Dokumentationsprüfung. Der neue Stand braucht einen kurzen Abgleich der drei
offenen Befunde.
