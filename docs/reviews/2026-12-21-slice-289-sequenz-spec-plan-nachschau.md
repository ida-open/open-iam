# Review-Report: slice-289 — Sequenzzuordnung und Ladefehler — Nachschau 2026-12-21

**Review-Art:** Design- und Plan-Review, gezielte Nachschau der Befunde F-1 bis F-3.

**Gegenstand:** R2 `spec-sicht-r2.patch` und `plan-r2-bereinigt.patch` im Entwurf `slice-289-sequenz-entwurf`,
Basis `3a38f85a1`, nach dem R1-Review vom selben Tag.

**Skill:** `.harness/skills/reviewer.md` Version 12 · **Modell:** GPT-6 · **Datum:** 2026-12-21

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

- R1-Review von slice-289, [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
- SPEC-005 Nr. 3 und 4, SPEC-041 d), i), SPEC-440 Nr. 6, SPEC-441 Nr. 2 g), SPEC-454 Nr. 11,
  SPEC-462 Nr. 7 und SPEC-486 Nr. 1, vorhandene reguläre Fehler- und Ablaufträger.
- [ADR-0021](../plan/adr/0021-workflow-engine.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- AGENTS.md §§3–6, Eindeutigkeit der Planträger nach `v7.0.0` · `regelwerk/modul-05-planning-harness.md`.

---

## Findings

Die drei inhaltlichen Befunde des R1-Reviews sind geschlossen.

## Negativbefunde

- **F-1.** Die R2-Spezifikation unterscheidet den unveränderten Instanzstand vor Übernahme, den bereits
  übernommenen Versuch und die erschöpfte Instanz mit abgelaufener Lease. Die normierte Fehlerbuchung
  setzt keine erfolgreiche Sequenzzuordnung voraus. Das `LOADED`-Audit ist an die tatsächliche Ladeabweisung
  nach SPEC-041 i) gebunden. Der explizite Fall ladbaren Inhalts bei unklarer Zuordnung führt zu
  `RULE_SNAPSHOT_UNAVAILABLE`; §3 nennt dessen Beobachtung in allen drei Ablaufphasen sowie den Fall C1 in
  `ProcessKernelLoadRejectionTest` und das bestehende Orakel in `ProcessKernelGrundlageTest`.
- **F-2.** §3 nennt Fehlzuordnungen je Paketkennung, Version, Digest und den anderen Mandanten in dessen Scope
  sowie die Abweisung einer Transaktion mit unpassendem Geltungsraum. Positive Entgegennahme, Aktivierung und
  Ablösung bleiben erhalten. Die Portzusage ist vollständig als reguläre Beobachtung beschrieben.
- **F-3.** Die R2-Spezifikation bindet den Gruppenworker an SPEC-486 Nr. 1 und verlangt die Bearbeitung eindeutig
  betroffener weiterer Instanzen. §3 nennt die offen bleibende ungeklärte Instanz, Fortschritt der bestimmbaren
  Instanzen, `processed`, `more` und das ruhende Ergebnis `WorkResult(0, false)`. Der Wiederanlauf nach erneut
  verfügbarer Zuordnung bleibt ausdrücklich Prüfgegenstand.
- Der getrennte Metadatenvertrag wahrt die Geltungs- und Modulgrenzen, die normale Inhaltsprüfung und das Audit
  der ersten maßgeblichen Abbruchfestlegung. Die Architektursicht gibt diese Trennung wieder.

- Die Planbereinigung enthält genau die neue Datei-Tabellenzeile und den Sequenzabsatz. Der inzwischen
  ergänzte PostgreSQL-Durchstichträger bleibt beim Anwenden erhalten. Beide Patches sind per
  `git apply --check --whitespace=error-all` auf der Kopie des committeten Stands `3a38f85a1` geprüft.
  Die Prüfsummen in `sha256-r2-bereinigt.txt` stimmen überein.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 0 |
| LOW | 0 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** keine neuen

## Verdikt

**Freigabefähig.** Die korrigierte Spezifikation und die beabsichtigte Ergänzung des Plans konkretisieren
bestehende Pflichten. Die spätere unabhängige Verifikation des gebauten Stands bleibt erforderlich.
Keine Produktänderungen oder Testläufe.
