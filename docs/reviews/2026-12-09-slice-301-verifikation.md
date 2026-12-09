# Verifikation zu slice-301 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-301`, Quellstand `0cc97ab17f3129612cce46412231d965b79e02af`.
Gemeinsamer Prüfstand `2bd399616d62a4af8add19ce3ad62e84f07f8694` auf Hauptstand `bfb77af94`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-09.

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

- Definition of Done und Liefergrenzen in `slice-301`, Principal- und Ruhenssicht aus `slice-298`.
- [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) und
  [LH-QA-07](../../spec/lastenheft.md#lh-qa-07--berechtigungsisolation).
- [ADR-0048](../plan/adr/0048-zuordnung-der-principals-zweite-person-und-startzustand.md),
  [ADR-0049](../plan/adr/0049-vertraege-fuer-mitwirkende-module-organisation-und-dienstidentitaeten.md) und
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md).
- SPEC-338 Nr. 2, SPEC-341, SPEC-348 Nr. 4, SPEC-356 Nr. 7 und SPEC-440. `AGENTS.md` §3.9 und §6.
- Erstreview und Nachschauen R2 und R3 des gemeinsamen Stands von `slice-301` und `slice-314`.

## Abgleich mit der Definition of Done

| Lieferpunkt | Beleg |
|---|---|
| Mutationsphasen, fachliche Anlage und Abweisung | `ObjectMutationHooksTest` beobachtet Mandant, Ledger und Teilnehmersperre vor der ersten Objektlesung. Guard und Mitschreiben folgen auf die Fachprüfung. Der reguläre PostgreSQL-Einstieg belegt die fachliche Anlage einer Person, die wertfreie Abweisung eines geführten Merkmals und dieselbe Objektversion bei unverändertem Fachzustand. Die geschützte Form aus Slice 314 bleibt erhalten. |
| Lifecycle, Revisionen und transaktionale Mitschreibung | PostgreSQL belegt den initialen Lifecycle, Organisationszähler, Zuordnungsrevision und gespeicherte Zuordnungsakteure. Die konkurrierende Relationsmutation wartet an der Revisionszeile. Relation, Ruheeintrag, neue Zählerstände und Audit werden gemeinsam sichtbar. Die fachliche Organisationsanlage bleibt bei Befehlswiederholung einmalig. Die neutrale Migration erhält den vorhandenen Identity-Bestand und ergänzt die Revisionen. |
| Pflichtbindungen und Start | Eine unvollständige Bindung liefert `PORT_NOT_CONFIGURED` vor der Anfrage. Mit den gebundenen Ports und leerem Archiv wird das registrierte Profil freigegeben. Der PostgreSQL-Aufbau belegt die verpflichtende Startlesung und die ausstehende Freigabe bei belegtem oder unerreichbarem Archiv. Die Registrierung von `account` ohne ihren Pflichtwächter wird abgewiesen. |

Die ursprüngliche PostgreSQL-Sperrprobe scheiterte am veralteten Cast hinter der Fassade. Der final
geprüfte `ObjectDeletionCauseLockDurchstichTest` nutzt die gebundene zweite Referenzkomposition und
belegt weiterhin die Abfolge der Urhebersperren und den resultierenden Auftragszustand. Damit ist F-8
geschlossen. Auf dem vorigen kombinierten Stand `9731b321` betrafen alle drei PostgreSQL-Fehler
die Initialisierung der zusätzlichen Korrelationsprobe. Der qualifizierte Stand verwendet dafür den
neutralen registrierten Fachtyp und hält die Identity-Pflichtbindungen aufrecht.

Die Deklarationen von `Caller` und `PlannedObjectChange` sind beim Vergleich mit dem Hauptstand
`bfb77af94` identisch. Die gebauten Klassen halten die bisherigen Konstruktoren, `copy` und
`copy$default`. Die zusätzlichen Mutationsangaben laufen über die neuen Mutationswerte.
`MutationParticipant.apply` bleibt die einzige abstrakte JVM-Methode. Die vier zusätzlichen Methoden
sind JVM-Defaults. Damit ist F-7 geschlossen. Der Vergleich bezieht sich auf den lokalen Hauptstand
und die gebauten Klassen des Prüfstands.

Die Wiederanwendung bei vorhandenem Archivbestand folgt in `slice-315`, die ausdrückliche
Betriebsoption in `slice-316`. Der Identity-Objektpfad läuft im Referenzprofil ohne Governance.
Slice 291 trägt die dynamische Sperrwahl bei Rechteänderungen. Die produktive Account-Bearbeitung,
Governance und vollständige Quellenläufe behalten ihre fachlichen Träger.

## Laufbelege

- `make gates` liefert auf `2bd39961` Exit 0. Das JUnit-Archiv enthält 13694 Fälle
  in 254 Gate-Suiten. Der Vertragsbericht zählt 556 bestandene Fälle. SOLID meldet null Befunde
  und die Stempelprüfung besteht.
- Auf demselben Prüfstand liefern `make durchstich` 339 bestandene PostgreSQL-Fälle in
  62 Suiten, `make durchstich-keycloak` 13 und `make durchstich-ganzer-weg` 1.
  Alle vier Läufe liefern Exit 0 und ihre Rohberichte weisen null Fehlschläge, Fehler und Auslassungen aus.
- Der OOM-Kill-Zähler bleibt über alle vier Läufe bei 268. Der Arbeitsbaum-Inhaltshash
  bleibt nach den Durchstichen gleich. Der erzeugte Git-Diff enthält nur von den Prüfläufen geschriebene Stempel.

## Verdikt

Die drei technischen Lieferpunkte im abgegrenzten Identity-Objektpfad sind bestätigt.
Die formale Closure verankert Integration, Review, Risikoausgänge und den Lerneintrag.
