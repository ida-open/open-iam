# Verifikation von Slice 283 — 2026-12-09

**Rolle:** Verifier · **Modell:** Codex · **Datum:** 2026-12-09.

**Prüfgegenstand:** `slice-283` auf dem integrierten Stand `7c4f79595352777afd67225b1214db0b3943b2c5`.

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

- `slice-283` §§1–7, Vorgänger `slice-292`, Anschlüsse `slice-286` und `slice-289`.
- `AGENTS.md`, `.claude/agents/verifier.md` und
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.
- [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) ·
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
  [LH-QA-02](../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf).
- [ADR-0010](../plan/adr/0010-transaktionaler-betrieb-lokale-auftragsverarbeitung.md) ·
  [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md) ·
  [ADR-0071](../plan/adr/0071-tests-mit-testumgebung-ausserhalb-von-make-gates.md).
- SPEC-041 b) bis g), SPEC-402 Nr. 1, 7 und 9, SPEC-087, SPEC-441 Nr. 6 und 7 und E2E-053 (SPEC-466).

## Lieferpunkte

1. **Aktivierung je betroffenem Typ und Audit-Atomarität:** `RulePackageCatalog.checkActivation` vergleicht
   die eingelesenen Berechnungsregeln des Kandidaten mit dem Vorgänger und bildet je Typ eine
   `ActivationJob`-Zeile. `activate` schreibt sie vor dem Audit im selben Mandanten-Commit. Im Fall
   „Audit und Abbruch vor dem Commit lassen Aktivierung und Gruppe vollstaendig zurueckrollen“ bleiben
   Stand, Audit-Anzahl und Auftragsbestände bei den zwei Fehlern unverändert. Im Überlappungsfall
   bleibt der unveränderte Typ beim zweiten Stand ohne Zusatzauftrag. Der dritte Stand ändert allein
   die Prozessdefinition und lässt die Menge der offenen Aufträge unverändert.
2. **Gruppen-Atomarität, Überlappung und Neustart:** Der Worker liest den historischen Stand anhand
   von Paket, Mandant und Sequenz. Er prüft die Quittung, liest hinter dem gespeicherten Cursor und
   schreibt dessen Compare-and-Set und die Einzelfälle in derselben Transaktion. Die Fälle beobachten
   getrennte Ursachen beider Stände, zwei Worker am selben Startcursor und Rollback nach der ersten
   Einfügung einer Gruppe. Der vollständige Produktneustart aus E2E-053 Lauf 2 bleibt offen (V-1).

## V-1 · Neustart im Produktpfad

Der zweite Lieferpunkt bindet die vollständige Anlage an Neustart und Überschneidung zweier Stände nach
E2E-053. Lauf 2 fordert einen Prozessabbruch nach der ersten Gruppe und die Wiederaufnahme nach
Initialisierung. Die Tests erzeugen ein neues `RulePackageCatalog`- und `RuleActivationWork`-Objekt
auf derselben `Scene` mit denselben Store- und Unit-of-Work-Objekten. Der Worker erhält
`initialized = { true }` und der Test ruft die Gruppen direkt auf. Das beobachtet den haltbaren
Cursor und die Wiederaufnahme über ausgetauschte Kotlin-Instanzen. Der Initialisierungsfall der
öffentlichen Komposition testet einen leeren eigenen Mandanten. Der Prozessabbruch, das Anbinden
frischer Verbindungen an einen vorhandenen Mandanten und der produktive Workerstart mit offenen
Aufträgen bleiben unbelegt.

Die gezielte Ergänzung legt in einem abgeleiteten PostgreSQL-Schema mehr als eine Gruppe für einen
Typ und einen kleineren zweiten Typ an. Sie schreibt die erste Gruppe über den öffentlichen
Aktivierungsport fest, hält Cursor und Einzelfälle fest und beendet den ersten Prozess. Ein neuer
Prozess bindet eine frische Referenzkomposition mit eigener Verbindungsfactory an den vorhandenen
Datenbestand und startet `worker()` nach Initialisierung. Die Probe löst keine weitere Aktivierung aus
und beobachtet direkt im Store mit monotoner Deadline den unabhängigen Abschluss je Typ, die
unveränderten Kennungen der ersten Gruppe und fachlich genau einen Einzelfall je Objekt und Stand.
Für das bestehende Modellreplikat braucht dieser Nachweis den öffentlichen Anschluss an einen schon
angelegten Mandanten. `initialize(tenant)` legt in diesem Stand einen neuen Mandanten an.

## Grenzen und Folgearbeit

Der Worker materialisiert typisierte Paketursachen und gibt den festgehaltenen `CauseSet` weiter.
Der PostgreSQL-Fall belegt die Principals für Ersteller, Freigebenden und Aktivierenden jeweils
ohne belegte Identitäts-/Personenbindung und ohne `onlyBy`. Die Regel dafür ist konditional
(SPEC-402 Nr. 9 b). Der Plan bindet die Folgearbeit an die Personenauflösung in `PackageApprovals`
mit historischen Zuordnungen in `ReceivedSignature` und aktueller Auflösung bei der Aktivierung.
Die späteren Fachfälle heißen `CAU-E2E-19` und `GOV-E2E-021`. In der Closure bleibt hierfür ein
expliziter Risikoausgang erforderlich. Eine konkrete Slice-Kennung für diese Bindung steht noch aus.

Die Entscheidung zum Rückschreiben abgelöster Stände und der zweite Teil von E2E-053 betreffen
`slice-286`. [ADR-0061](../plan/adr/0061-neuberechnung-ueber-den-abhaengigkeitsgraphen.md)

Wirkbeginn und Prozessabbrüche bleiben bei `slice-289`. Die Belege dieses Slice gelten für die
vollständige Anlage der Aufträge. Der Auftrags-Ursachenvertrag aus `slice-292` bleibt unverändert.
Das Entwicklungsdokument und der Sensor beschreiben die produktive Bindung und die Prüfgegenstände.

## Lauf- und Gegenbelege

`make gates` endete auf `7c4f7959` mit Exit 0. Der authentische Gate-Nachweis nennt denselben Kopf.
Die Vertragsprüfung meldet 556 PASS und null FAIL. Architektur und SOLID melden null Befunde.
Erstbericht und beide Nachschauen liegen getrennt vor. Der Detekt-Lauf belegt die Behebung von F-7.

Die Exitdatei für `make durchstich` meldet auf dem exakten Smoke-Commit `7c4f7959` Exit 0.
Die PostgreSQL-JUnit-Berichte enthalten 217 bestandene Fälle ohne Auslassung. Darunter sind alle
sechs Fälle von `RuleActivationPostgresTest`. Sie prüfen Initialisierung des Aktivierungsports,
Sperrreihenfolge, veränderte historische Quittung, Rollback, Überlappung und Konkurrenz am Cursor.

Die Exitdateien von `make durchstich-keycloak` und `make durchstich-ganzer-weg` melden im selben
Smoke-Lauf ebenfalls Exit 0. Die XML-Suites `keycloakTest` und `ganzerWegTest` enthalten 13 bzw.
einen bestandenen Fall. Alle drei Suites haben null Fehler, Fehlschläge und ausgelassene Fälle.
Die Kopien späterer XML-Verzeichnisse führen auch frühere Suites, die hier nur einmal zählen.

Die isolierte Doku-Prüfung mit dem kanonischen Host-Rezept und `git diff --check` sind grün.

Der frühere gezielte PostgreSQL-Lauf auf `d05a2f25b` war grün. Bei der Mutationsprobe auf diesem
Stand fielen die Typmenge des Folgestands, die erwartete Audit-Abweisung und die beobachteten
Gruppenergebnisse zweier Worker an den jeweiligen Assertionen. Eine getrennte Mutationsprobe
belegte den falschen historischen Stand und den verlorenen Gruppenabbruch. Die XML-Dateien
`slice-283-mutation.xml` und `slice-283-mutation-rollback.xml` nennen die betroffenen Methoden.
Seit diesem Stand sind Initialisierungs- und Sperrgrenzen, die Gegenprobe zur veränderten Quittung
und die Extraktion des Paketlesers hinzugekommen. Diese Gegenmutationen sind Belege für die
benannten Teilzusagen und enthalten keinen Prozessneustart.

## Verdikt

**Technische DoD offen:** Lieferpunkt 2 braucht den Produktneustart nach der ersten festgeschriebenen
Gruppe. Die bestehenden Prüfungen belegen den Cursor und die Transaktionen. Der rote Gegenbeleg zum
Produktneustart bzw. der überprüfbare vollständige Wiederanlauf fehlt. Abschlussnotiz, Risikoausgänge
und Register werden durch den Planner ergänzt.

**Verifiziert durch:** Codex in unabhängiger Verifier-Rolle.
