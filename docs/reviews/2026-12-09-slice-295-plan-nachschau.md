# Review-Report: slice-295 — 2026-12-09

**Review-Art:** Plan gegen Spezifikation und Liefergrenzen.
**Gegenstand:** `slice-295` im Stand `ff74d3e6`.
**Skill:** `.harness/skills/reviewer.md` · **Modell:** Codex · **Datum:** 2026-12-09.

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

- Plan von `slice-295`, Startbedingung in `slice-057`, SPEC-441 Nr. 4 f) und SPEC-256 Nr. 2 c).
- [ADR-0098](../plan/adr/0098-ereignisgrundlage-bei-prozessbefehlen-erhalten.md).

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | Die geplanten Orakel prüfen das einmalige Schreiben in derselben Unit of Work nicht ausdrücklich. Eine alte vorhandene Zeile mit fehlender Herkunft unterscheidet sich bei diesem Schreibvertrag von einer gerade geschriebenen Version. | SPEC-441 Nr. 4 f) (2) | `slice-295` §2 und §3 | Ja, Altversion, fehlende Version und doppelter Beleg müssen abgewiesen werden. Ein Rollback beobachtet Objekt, Historie, Provenance und Outbox. | Transaktionszugehörigkeit der Version unbelegt |
| F-2 | MEDIUM | Die Umsetzungstabelle führt nur die registrierte Historie. Der Kern führt Anlage und Änderung durch `EngineObjectWriter` sowie Neuberechnung durch `ObjectComponent.writeBack`. Die Basiskomposition kann auch den Legacy-Speicher binden. | SPEC-441 Nr. 4 f) (3) | `slice-295` §3, `EngineObjectWriter.kt`, `ObjectComponent.kt`, `Basiskomposition.kt` | Ja, die Planbindung nennt die Schreiber und ihren Adapterumfang. Fälle vergleichen Urheber, Ereignis-ID, Zeit und Korrelation. | Produktionsschreibwege im Plan unvollständig |
| F-3 | MEDIUM | Die DoD nennt den Objektlöschpfad und den Erhalt der Altversion. Die Mandantentilgung und der Schutz gebundener Urheber sind im Prüfplan ohne eigenes Orakel. Der erwartete Altwert SQL-NULL ist nicht benannt. | SPEC-441 Nr. 4 f) (4), SPEC-256 Nr. 2 c) | `slice-295` §2 und §3 | Ja, neutrale nullbare JSON-Spalte, physisches SQL-NULL nach Upgrade, Objekt- und Mandantenlöschung sowie pseudonymisierte Historie prüfen. | Historien- und Upgrade-Orakel unvollständig |

## Negativbefunde

Die Grenze zu `slice-057` ist vorhanden. Slice 295 persistiert und liest vollständige
vorbereitete Belege. Slice 057 erzeugt Positions- und Wegbelege im produktiven Prozessschritt
und ist bis zum Abschluss von Slice 295 gesperrt. Die Trennung Altversion, fehlende Version
und Lesefehler steht im Lieferpunkt. Sie gehört zusammen mit der produktiven Bindung in den
Abschlussbeleg für die Übergabe an Slice 057.

## Verdikt

F-1 bis F-3 vor Implementierungsstart im Plan schließen. Die Prüfung umfasst Plan, kanonische
Spezifikation und vorhandene Schreibpfade. Sie enthält keinen Build- oder Datenbanklauf.
