# Verifikation zu Slice 349 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done und der Liefergrenzen.

**Gegenstand:** `slice-349`, veröffentlichte Basis `3e48d79a5` und verifizierter Lieferkandidat
`68b81c25c4d828ba8112548b5009b173ccc52115`.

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

- Slice 349 §1–3 und §5–7. Bestätigte Nachweisregel in Welle 011 §5. `SPEC-004`, `SPEC-300`,
  `SPEC-386`, `SPEC-402`, `SPEC-441` Nr. 2 g) und Nr. 6, `SPEC-539` und `SPEC-542` Anm. 10.
- Dauerhafte Neuberechnung und Mandantentrennung.
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Persistenz, Testnaht, Unit-Messung, Teststufen und Matrix.
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0060](../plan/adr/0060-kern-ports-und-transaktionsfuehrung.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
- Unabhängiger Code-Review und Nachschau des Kandidaten. Implementer-Belege unter
  `.harness/state/runs/slice-349/main-3e48d79a5/` im Arbeitsbaum. `AGENTS.md` §4 und §6.
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Kernidee.

## Abgleich mit der Definition of Done

- **Aufträge.** Die Unit-Fälle beobachten Schlüssel und Wiederholung der Ursachenzuordnung,
  getrennte alte und neue Lease-Version, Status, Fälligkeitsparameter und exklusive Seitenposition.
  Die Konfliktprobe variiert auch die Paketkennung unabhängig vom Regelstand. `PERS-CT-06`,
  `PERS-CT-12` und `PERS-CT-24` am echten Adapter halten Lease-CAS, Auswahl, Sortierung, Zustand
  und Sperrwirkung. Der native Fall hält die zusätzliche Nanosekunde nach Lease-Ablauf und lässt
  den zeitlich passenden Zustand `DISCARDED` aus. Die native Einfügung prüft Konkurrenz.
- **Aktivierungen und offene Urheber.** Die Unit-Fälle halten Schlüssel, Werte, Version und den
  jeweiligen Schreibauftrag. Die Budgetprobe beobachtet Restmengen und zurückgegebene Zeilenzahl.
  Das PostgreSQL-Orakel belegt die Typtrennung der Aktivierung, den Schlüssel der offenen Eingänge,
  die Restliste und das atomare Änderungsergebnis. Es belegt die mengenbegrenzte Tilgung kompletter
  Zeilen und den unveränderten anderen Mandanten. Die Ordnung der vier Löscharten bleibt frei.
- **Vermerke.** Die Unit-Fälle beobachten Neuanlage, Austauschversion, Löschung und exklusiven
  Anker sowie den getrennten skalaren und portablen Leseausgang. Native Fälle prüfen tatsächliche
  Seiten, Version, Form und Wertgleichheit zweier zulässiger Dezimaldarstellungen. Der skalare
  Aufruf weist den vorhandenen portablen Ausgangswert ab. Ein fehlender Ausgangswert bleibt fehlend.
- **Gegenproben.** §3 führt 13 Fehlerklassen mit regulären Fehler- oder Grenzausgängen. Die
  tatsächlichen Fälle umfassen Konflikt, ausbleibenden CAS, Zeit- und Seitengrenze, vollständige
  Schlüssel und Mengen, unzulässigen Werttyp und gespeicherten Urhebertext. Die native Bereichsprobe
  bestätigt den erhaltenen JDBC-Lesefehler `UNAVAILABLE` mit SQLSTATE `22003`. Das ist ein Befund
  zum bisherigen Adapterverhalten am synthetischen Zähler außerhalb seines Int-Bereichs.
- **F-4 zur Trägerzuordnung.** Die Unit-Fälle beobachten Weitergabe des passenden Mandanten und
  Abweisung abweichender Argumente. Der native `PERS-CT-18` belegt erlaubte Zugriffe in
  `INSTALLATION` und `TENANT(A)`, neutrale `ScopeViolation` und unveränderte Daten. Die beiden
  benannten nativen Fälle belegen die Abweisung des fremden Transaktionsbereichs und die
  Schlüsselbindung der Seitenanker. Die Korrektur dieser Zuordnung in §3 gehört zur Planner-Closure.
- **Liefergrenzen.** Die internen Nähte führen Bindewerte, gelesene Felder und Ergebniszahlen in
  der bisherigen Transaktion. Öffentliche Portsignaturen, DDL, Compose und Build-Rahmen bleiben
  erhalten. Der Diff enthält keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7. Die Prüfung
  ergab keine konkrete offene Spec-Lücke im gewählten Schnitt. Worker und Driving-Port sowie
  Kodek-Einzelfälle und Berechnungsstände tragen die in §1 benannten Slices.

## Laufbelege

- Die 23 benannten Unit-Methoden stehen in den grünen XMLs der drei neuen Klassen auf beiden
  JDKs. Alle 46 Methodenläufe bestanden ohne Fehler und Auslassungen. Der Merge-Prüfstand
  `78e0cc7ed` enthält dieselben Produktions- und Testquellen wie `68b81c25c`.
- `make integration-test` lief von 06:02:50 bis 06:04:43 MEZ auf `694026180` mit Exit 0.
  Die Persistenzstichprobe lief frisch mit Eingang `74880629…`. Die PostgreSQL-XMLs melden 142
  bestandene Fälle in 30 Suiten, einschließlich der Fälligkeits- und Bereichsprobe. Archiv
  und Keycloak sowie beide DDL-Einheiten übernahmen ihre gültigen Stempel. Alle fünf Belege
  passen zum Kandidaten. Der committete Persistenzstempel hält den frischen Eingang.
- `make coverage-check` misst 1925 von 3106 Zeilen (61,9 %) und 1189 von 1974 Zweigen für die
  Persistenz. Sie zählt sämtliche Klassen. Die Regel ergibt 60 % Untergrenze. Das Archiv
  bleibt bei 80 % mit seinem veröffentlichten JDBC-Eintrag. Gate-Konfiguration und
  `SPEC-539` sind bytegleich. Die Historie verankert die Persistenz-Anhebung.
- `make contract-test` meldete 558 PASS. Die auf dem neuen Eingang erzeugte Matrix enthält
  2.222 Fälle mit Kennung, 508 Festlegungen ohne Nachweis und 0 Formbefunde. Drei Einheiten
  stehen auf PASS. Index und Sensorbeschreibungen halten die Unit- und Integrationsbindung fest.
- `make -j3 --keep-going gates` endete von 06:07:20 bis 06:14:28 MEZ auf `68b81c25c` mit Exit 0.
  2.742 Doku-Dateien blieben ohne Befund. Alle 22 Modulprüfungen, beide Report-Selbsttests
  und `make stempel-check` sind grün. Unabhängig nachberechnet stimmt der Arbeitsbaum-Hash
  `187a68928a2249cea521248c5941be863186abbe6ae951363618dc4e27f2ce49` mit dem Gate-Stempel überein.
  `git diff --check 3e48d79a5..68b81c25c` ist grün.

## Verdikt

Die fachlichen Zusagen, der gewählte Nachweisumfang und die regulären Laufbelege sind verifiziert.
Die Planner-Closure zieht die Trägerzuordnung in §3 nach und übernimmt die Risikoausgänge.
Vor Veröffentlichung ist das Vollgate auf dem tatsächlichen Lifecycle-Liefercommit nachzuweisen.
