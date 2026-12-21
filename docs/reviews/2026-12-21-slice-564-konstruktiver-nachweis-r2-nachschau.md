# Review-Report: slice-564, konstruktiver Quellen- und Wirkungsnachweis R2 — Nachschau 2026-12-21

**Review-Art:** Design und Plan, gezielte Nachschau.

**Gegenstand:** eingefrorener R2-Entwurf und `564-adr-0144-r2/adr-0144-spec-plan.patch` auf `84d58336f`.
SHA-256 der endgültigen geprüften Patchfassung
`28c19e6cf73c8edbbe417854a1344b90b7448640ded36d446eaaea7d1463a1bf` unabhängig bestätigt.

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

R2-Planreview mit F-1 bis F-3, korrigierter R2-Entwurf und gemeinsam vorgelegter Proposed-ADR-/Spec-/Plan-Patch.
SPEC-428 Nr. 8, SPEC-341 Nr. 1 i), SPEC-441, SPEC-446, SPEC-256, SPEC-470 und SPEC-076. Die Vertragsgrundlage
für austauschbare Adapter ist [LH-FA-21](../../spec/lastenheft.md#lh-fa-21--port-contracts-und-api-kompatibilität).
Die bereits vorhandenen kausalen generischen Vertragsbelege und die geltende Nachweisregel bleiben maßgeblich.

---

## Findings

Die drei vorherigen Befunde und die letzte Präzisierung des öffentlichen Port- und Quellenanschlusses sind
geschlossen. In der exakt benannten endgültigen Fassung verbleibt kein Designbefund.

## Negativbefunde

- **F-1.** SPEC-428 Nr. 8 c) und f) im korrigierten Entwurf bestimmen, dass der aktive Lese-/Leerheitsbeleg
  allein in der zugehörigen Transaktion gilt. Bestätigter Rücklauf erlaubt eine Diagnose bzw. Registrierung;
  die tatsächliche spätere Wirkung wird in ihrer eigenen passenden Transaktion erneut gebunden.
- **F-2.** SPEC-428 Nr. 8 f) im korrigierten Entwurf führt alle aus den Ressourcen und Snapshots abgeleiteten
  Tabellen einschließlich Formen und Historie. Die aktuelle Layoutverpflichtung wird von der zukünftigen
  Herkunfts- und Laufzeitbindung abgegrenzt; deren bestehende zusätzliche Norm gilt weiterhin.
- **F-3.** Die neue Regel zu SPEC-341 Nr. 1 i) konstruiert die unveränderliche Soll-Verpflichtungsstruktur
  ausdrücklich vor Auflösung der Instanzen. `requiredPorts()` projiziert sie auch bei fehlender Instanz.
  Der produktive Start verlangt den erfolgreichen typisierten Bindungswert derselben Verpflichtungen und
  tatsächlichen Instanzen. Der unabhängige finite 15er-Regeltabellenvergleich und echte Startfälle sind
  als konkrete Prüfträger benannt.
- **Port- und Quellenanschluss.** `InstallationManifestStore` besitzt explizite öffentliche
  Operations-/Beobachtungs-/Fehlerformen und transaktionsgebundene Lese-/Schreibzugänge. Der öffentliche
  unveränderliche `EmptyModuleProof` besitzt private Konstruktion und eine geschlossene fachliche Fabrik.
  Die tatsächliche Adapterherkunft, aktive Transaktion, Artefakt, Layout und gesperrte Zeile sind verpflichtend
  gebunden. Die Solltabellenmenge stammt aus der bestätigten wirklichen Layout-/Schemaquelle; die erzeugte
  Schemadatei wird unabhängig geprüft und eigene Adapter weisen entsprechende vollständige logische Zuordnung
  nach. Beobachtete Tabellen erzeugen die Sollmenge nicht. Die öffentlichen Port- und Testkitverträge
  `PERS-CT-31`, `PERS-CT-32` und `PERS-CT-33` und das Portinventar sind enthalten. Die Kennung `PERS-CT-30`
  der auf Zweig `adr-0137` (`367d32777`) angenommenen Folgeentscheidung bleibt erhalten.
- **Vollständiger Bau-/Prüfweg.** Der erweiterte technische Entwurf verbindet die realen autoritativen
  Quellen, den stabilen Sperr-/Transaktionsbezug, die konkrete lokale JDK-Formprüfung und deren kausale
  Struktur-Fixtures, die vorhandenen generischen Portbelege und die neuen tatsächlichen Adapter- und
  Kompositionsfälle. Die Baupfade der tatsächlichen Empfänger sind bezeichnet. Alle sechs technischen
  Zusicherungen besitzen einen konkret ausführbaren Weg zu ihrer stärkeren Prüfung. Der tatsächliche
  Abschlussbeleg ist erst nach der Implementierung durch unabhängige Review-/Verifier-Läufe zu führen.
  Die bisherigen sechs konkreten Fitness-Aussagen bleiben bis zum nachgewiesenen Stärkebeweis und der
  gemeinsam geprüften und angenommenen präzisen Teilablösung verbindlich.

## Verdikt

**Freigabefähig.** Die technische Machbarkeit des vollständigen konstruktiven Bau-/Prüfwegs ist unabhängig
bestätigt. Die drei bisherigen Befunde und die ergänzende öffentliche Operations-/Ergebnisnorm des Driven
Ports einschließlich Quellenanschluss sind geschlossen. Die gemeinsam geprüfte endgültige Spec-/ADR-/Plan-
Fassung ist zur ausdrücklichen Operatorfreigabe und anschließenden Ausführung nach Schreibübergabe bereit.
Es bestehen keine weiteren Designbefunde. Diese Nachschau bescheinigt keinen ausgeführten Kausalbeleg und keine
Closure. Die geltenden Baseline-Regeln, Fachanforderungen, regulären Vertrags-, Integrations-, Gate- und
Closure-E2E-Pflichten bleiben vollständig maßgeblich. Keine Produktänderungen, neuen Tests oder
Repositoryänderungen vorgenommen.
