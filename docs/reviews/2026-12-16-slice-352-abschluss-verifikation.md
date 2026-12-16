# Verifikation zu Slice 352 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done und der Liefergrenzen.

**Gegenstand:** `slice-352`, veröffentlichte Anspruchsbasis `b48212c2a`, technischer
Prüfstand `5708ad8ce4306b153d1cb8c42c885e2941a954e7`.

**Rolle:** `.claude/agents/verifier.md` · **Datum:** 2026-12-16.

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

- Slice 352 §1–3 und §5–7, Welle 011 §5. `SPEC-041`, `SPEC-137`, `SPEC-139`, `SPEC-256`,
  `SPEC-300`, `SPEC-346`, `SPEC-349`, `SPEC-357`, `SPEC-385`, `SPEC-388`, `SPEC-428`, `SPEC-429`,
  `SPEC-463`, `SPEC-494`, `SPEC-538`, `SPEC-539` und `SPEC-542` Anm. 10.
- Prozesse, Provisionierung, Freigabenachweis und Mandantengrenze.
  [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Aufbau der Referenzanwendung, Signaturbindung, Abdeckung und E2E-Träger.
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0050](../plan/adr/0050-regelpakete-unterschriften-bindung-und-reihenfolge.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- Unabhängiger Code-Review auf `5708ad8ce`, `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Kernidee. Die Verifikation liest feste
  Git-Objekte, Test-XML und beobachtete Laufquittungen im Slice-Worktree.

## Abgleich mit der Definition of Done

- **Zielbindung.** Sieben Fälle beobachten Lese- und Apply-Aufträge. Beim gültigen Auftrag
  bleiben Zielobjekt, Adressen, Nutzdaten und Sitzung erhalten, und die wirksame Betreiberbindung
  liefert die Referenzen. Fremder Mandant wird auch bei abweichender Zielkennung vor dem Lookup
  mit `PERMANENT/SCOPE_VIOLATION` abgewiesen. Die Konfigurationsprobe variiert Kennung, Referenz
  und einzeln Schema, Host und Port. Fehlender Stand ergibt `RETRYABLE`, abweichende Konfiguration
  `CONNECTOR_CONFIGURATION_INVALID`, technischer Datenhaltungsausfall `TransactionFailed(UNAVAILABLE)`.
  In diesen Fällen bleibt der Connector unberührt. `BetreibergebundenesKeycloakZielTest`
  trägt die reale Referenzauflösung. `slice-250` trägt die tatsächlich angesprochene Gegenstelle
  mit `BINDING_VIOLATION` nach `SPEC-357` Nr. 5.
- **Freigabenachweis.** Die vier Fälle prüfen zulässige Regel- und Modellpakete. Digest und
  Unterschriftentupel stammen aus einer eigenen kanonischen Referenz. Die regulären Signaturen
  sind anhand der öffentlichen Ed25519-Schlüssel zweier verschiedener Principals nachprüfbar.
  Der Vergleich bindet Rolle, Mandant und Installation. Zeitform und kanonische Base64-Darstellung
  sind beobachtet. Ein Erstellernachweis hat die gültige Erstellerunterschrift und keinen
  Freigabeteil. `TenantModelPostgresTest` und der Katalog tragen Übergabe, Aktivierung und
  die Annahmebedingungen. Die Unit-Reichweite ist der TENANT-Nachweis des Helpers.
- **Modellprofil.** Die Vorprüfung beobachtet Null-/Grenzwerte bis zum ersten Verbindungsaufruf.
  Vorhandene Fehlerfälle zu Korrelationslänge und Aktivierungsgruppe halten ihre Abweisung.
  Registrierter Snapshot und erzeugte Spalten tragen den neutralen Typ nach `SPEC-256` Nr. 2.
  Eine fehlende Identitätsangabe lässt den Caller identitätsfrei. Ein abgewiesener Kontext
  trägt die beobachteten Auditfelder, einschließlich einer Identitätskennung nur in kanonischer Form.
  Echter Verbindungsaufbau, Transaktionen und gespeichertes Audit bleiben bei `TenantModelPostgresTest`.
- **Policy-Lesesicht.** Die Fälle beobachten Treffer, fehlendes Objekt und eine begrenzte
  Seite mit Anker in derselben Mandantentransaktion. Eine widersprechende oder installationsweite
  Scope-Angabe endet vor einer Objektabfrage. Die nicht vorhandenen Relationsports melden ihren
  Konfigurationsausgang. Die feste Policy erhält die leere Sicht der gebundenen Transaktion.
  Die vollständige Modell-Objekt-/Relationssicht liegt im PostgreSQL-Adapter. Der
  `ObjectVersionProvenancePostgresTest` trägt die Bindung der festen Policy im Produktpfad.
- **Brokeraufnahme.** Der Verifikationsaufruf trägt die gebundenen Rollen und die konfigurierte
  Dauerhaftigkeit. Die reguläre Zustellung bleibt vor `VERIFIED` und nach dem Stopp bei `RETRY`.
  Die Zwischenzustellung ergibt `ACKNOWLEDGE`, liest den Trace in der gebundenen Transaktion und
  liefert Ereignis und Ursachen an den richtigen Handler. Der Unit-Fall beobachtet einen erneuten
  Portaufruf. Kernseitige Wiederprüfung, verdrahteter Transportpfad und offene Katalogfälle haben eigene Träger
  in `BrokerMessageIntakeTest`, `ProzessBrokerDurchstichTest` und `slice-463`.
- **Umfang.** Der technische Nettodiff umfasst 16 Dateien (+1.083/−43). `git diff --check` meldet
  keine Befunde. Die Quellenänderungen verwenden die vorhandene Methode `activeTarget` an einer
  internen Konstruktornaht und erweitern die Modulsichtbarkeit von `IdentityFreeAuthorization`.
  Die übrigen Quelländerungen sind Unit-Fälle. Der Slice führt keine Klassenausnahme ein.

## Messung und Laufbelege

- Der fachliche Prüfstand `7fd3d760b` endete am 16. Dezember um 09:24:02 MEZ im Lauf
  `lieferkandidat/` mit Exit 0. Die XML-Suiten belegen je JDK 21 und 25 21 bestandene neue Fälle
  (sieben Ziel, vier Freigabe, vier Modell, vier Lesesicht, zwei Broker). Fehler, Fehlschläge und
  Auslassungen zählen jeweils null. `5708ad8ce` übernimmt nur erzeugte Matrix und Unit-Stempel.
- Für `referenzanwendung` misst `make coverage-check` 422/1.187 Zeilen (35,5 %) und 184/749 Zweige
  (24,5 %). Der Ausgang lag bei 301/1.186 Zeilen (25,3 %). Die Sperrklinke ergibt Untergrenze
  35 % statt 25 %. Gate-Konfiguration, `SPEC-539` und Historieneintrag stimmen überein. Bis zum
  Modulziel von 80 % fehlen bei diesem Nenner 528 Zeilen. Der Slice hält den vollständigen Nenner.
- Die Matrix weist 2.306 Fälle mit Kennung und 506 Festlegungen ohne Nachweis bei 0 Formbefunden
  aus. Die drei Integrationseinheiten zeigen `Einheit PASS`; deren Stempel und beide DDL-Stempel
  sind gegenüber der veröffentlichten Basis unverändert.
- Das Vollgate auf `5708ad8ce` endete von 09:24:22 bis 09:29:44 MEZ mit Exit 0. Die gespeicherten
  Laufquittungen belegen 2.760 Doku-Dateien ohne Befund, 558 bestandene Vertragsfälle, 22 bestandene
  Modulprüfungen, alle fünf gültigen Integrations- und DDL-Einheiten und bestandene Sensor-Selbsttests.
  Die Umzugsbilanz meldet 2.688 Methoden an der Basis, 2.709 am Ziel, null Umzüge und null Befunde.
  Der unabhängig nachgerechnete Inhalts-Hash `14c6e2254f82a549461a526ab606e4deda49474c953732e781827b733bf8423f`
  stimmt mit dem Gate-Stempel des sauberen Arbeitsbaums überein.

## Verdikt

Die fachlichen Zusagen, die Nachweisregel und die technischen Laufbelege sind verifiziert. Die
Planner-Closure schließt die Risikoausgänge, den Register-/Lerneintrag und die Belege zum Lieferstand.

Der Diff unter `referenzanwendung/` löst die beiden bestehenden E2E-Targets aus. Nach dem letzten
Main-Abgleich führt der Planner `make e2e-embedded` und anschließend `make keycloak-e2e-embedded` auf dem
festen Lieferstand aus. §7 verankert je Target den echten Commit und Exit 0. Vor Veröffentlichung
ist zusätzlich das Vollgate auf dem tatsächlichen sauberen Lifecycle-Liefercommit nachzuweisen.
