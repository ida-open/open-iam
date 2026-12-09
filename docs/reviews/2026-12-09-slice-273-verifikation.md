# Verifikation: slice-273 — 2026-12-09

**Review-Art:** Verifikation gegen Definition of Done, Spezifikation und Liefergrenzen.

**Gegenstand:** `slice-273`, integrierter Prüfstand `0fb17aef28f2aa7fec07fb2abfad898abc1de784`.
Der Produktstand `8a7b9335` ist sein Vorgänger. Ihr Baumvergleich enthält allein die Planänderungen
zu `slice-284` und `slice-285`.

**Skill:** `.claude/agents/verifier.md` · **Datum:** 2026-12-09.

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

- Definition of Done und Liefergrenzen aus `slice-273` auf dem Prüfstand.
- [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-QA-13](../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
  SPEC-123, SPEC-207, SPEC-222, SPEC-314, SPEC-352, SPEC-441, SPEC-458 und SPEC-482.
- [ADR-0023](../plan/adr/0023-audit-aufbewahrung-und-manipulationserkennung.md) und
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- W003-Speicherbeleg aus `slice-265`, Betreibervertrag aus `CO-004 Teil 4b`, unabhängige Code-Reviews bis R3.
- `AGENTS.md` und `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Findings zur Definition of Done

| ID | Ergebnis | Beobachtung | Plananker |
|---|---|---|---|
| V-1 | offen | Alle acht festen Signaturen werden im Kern geprüft. Der PostgreSQL-Fall verwendet separat neu signierte Werte und prüft beim Rücklesen große Sequenzen und Nanosekunden. | §3 „Erste gezielte Orakel“ verlangt feste Signaturvektoren beider Verfahren nach PostgreSQL-Rücklesen, für Mandant und Installation je mit und ohne Gap. |
| V-2 | offen | Die Operator-JVM belegt Exit 0 bei OK. AVR-SC-02 beobachtet CHECKPOINT_OVERDUE als NOTICE, aber prüft Beginn, Ende und Sequenz dieses Fensters nicht. | §3 fordert Exit 0 bei ausschließlich NOTICE und die genauen Fenster. |

Ein kleiner, eigenständiger Betreiberfall kann zwei gültig signierte Prüfpunkte mit mehr als 24 Stunden
Abstand schreiben. Nach einer Prüfung über dieselbe Bedienung belegt er ausschließlich
`CHECKPOINT_OVERDUE`, Exit 0, den verursachenden Scope sowie beide Fenstergrenzen und die Sequenz.

## Planabgleich

| Lieferpunkt | Beleg und Grenze |
|---|---|
| Gemeinsame Governance-Hashprojektion | Verifier und Writer verwenden dasselbe `eventHash`. Der PG-Fall vergleicht leere und fehlende Berechtigungen gegen einen festen Projektionshash. Der W003-Fall verifiziert die fest vorgegebene Altzeile und den archivierten Governance-Satz mit Siegel `c896e471…` bis zum erwarteten Kopf. |
| Schlüsselscope und Befunde | AVR-SC-01–03 bedienen den produktiven Verifier auf PostgreSQL. Weitere Fälle trennen fremde Schlüssel, falsches Material mit gleicher Kennung, geladene leere und ungeladene Bestände, fehlende Initialisierung, unbekannte Mandanten und gelöschte Mandanten. |
| Konsistenz und Schreibfreiheit | Der PG-Fall überschreitet eine Seitengrenze und hängt zwischen beiden Seiten über eine andere Transaktion an. Nach der Prüfung ist der neue Kopf in einem neuen Lesebild sichtbar. Eine leere Prüfung erzeugt keinen Kopf, der schreibfreie Adapter verweigert Kopf-Anlage und der Testschlüsselbestand verweigert Signaturerzeugung. |
| Manipulation und SQL-Ausfall | Ein beschädigter Datensatz meldet seine UUID und die Prüfung liest über die Seite hinaus. Ein beschädigtes Gap meldet die Prüfpunktsequenz. Der gewöhnliche Lesepfad behält seine Fehlerantwort. Eine unlesbare Tabelle meldet ausschließlich die Nichtausführung. |
| Schutzfenster und Anker | Die PG-Fälle unterscheiden ungültige Signatur, signierten abweichenden Kopf und einen lesbaren Kopf mit falschem Inhalt bei unverändert abgelegtem Hash. Ein früherer Befund verschiebt einen später bestätigten Kopf nicht. Legitime Kürzung nutzt den separat authentischen Anker. |
| Signaturprofil | Feste SPKI-/Signaturvektoren für Ed25519 und ECDSA-P-256-DER prüfen Scope, Gap und jedes signierte Feld. PostgreSQL liefert unabhängig signierte Werte für beide Verfahren mit Nanosekunden und `Long.MAX_VALUE` exakt zurück. Für den fest gespeicherten PostgreSQL-Vektor gilt V-1. |
| Betreiber | Der produktive JDBC-/Schlüsseldateipfad prüft mehrere Mandanten und die Installationskette in einem Aufruf. Ein JVM-Prozess beobachtet 0, 1 und 2, inklusive SQL- und Datenfehlertrennung sowie datenfreier JSON-Befundzeilen. Die Betriebsdoku beschreibt Berechtigungen, Periodik und den gepinnten direkten Aufruf. Für den ausschließlichen NOTICE-Lauf gilt V-2. |

Der Slice verwendet Restore-Lücken und Aufbewahrungszustände als Prüfdaten. Die Erzeugung und
regelmäßige Signatur von Prüfpunkten, die Aufbewahrungsausführung und die Restore-Orchestrierung
liegen außerhalb seiner Delivery-Grenze. Das Lesen und die Prüfung benötigen keinen dieser späteren Pfade.

## Laufbelege

- Der Vorgängerlauf des direkt gepinnten Operators auf `34d168d1b` führt drei Prozesse mit Exit 0,
  1 und 2. Die Rohdateien `operator-{0,1,2}.{log,exit}` tragen die Scope-Zeilen. Die aktuell
  erwartete numerische Befundsequenz ist zusätzlich Bestandteil des exakten PostgreSQL-Falls.
- Die kontrollierte Vorläufermutation von `34d168d1b` ersetzt `REPEATABLE READ` durch
  `READ COMMITTED`. Der Zieltest endet rot, weil der Schlusskopf die nach dem ersten Lesen
  eingefügte Ereigniskennung enthält. Exit 2 und ein Assertion-Fehler stehen im Mutations-XML.
- Auf `0fb17aef` liefen `make gates` und alle drei Durchstiche mit Exit 0.
  Die vollständigen Roh-XML belegen 222 PostgreSQL-Fälle, 13 Keycloak-Fälle und einen Gesamtdurchstich.
  Darunter sind im Audit-PG-Lauf 11 Verifier- und 8 Lesepfadfälle. Alle liefen ohne Fehler oder Skips.
  Die Signaturvektoren liefen auf JDK 21 und 25 mit je zwei bestandenen Tests.
  Das Gate meldet zugleich 556 bestandene Vertragsfälle und null SOLID-Befunde.

## Verdikt

Die drei technischen Testsensoren und das Vollgate für R3 sind bestätigt. Die §3-Belege V-1 und V-2
stehen auf R3 aus. Damit bleibt die Auflösung von `CO-004 Teil 4b` bis zur ergänzenden Verifikation offen.

`62102917` adressiert beide Lücken im statischen Nachzug. Seine PG-Tests übernehmen dieselben acht
festen TSV-Vektoren mit öffentlichen Schlüsseln in die PostgreSQL-Fixture und isolieren den
Signaturbefund durch eine Nanosekundenabweichung. Der Operatorfall verlangt zwei Scope-Berichte,
genau einen NOTICE-Befund mit Sequenz und Zeitfenster und den Prozess-Exit 0. Das Vollgate und die
Rohbelege für diesen Folgestand gehören in eine getrennte Nachschau.
