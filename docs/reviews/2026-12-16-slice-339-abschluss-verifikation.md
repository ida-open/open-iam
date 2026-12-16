# Verifikation zu Slice 339 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done und der Liefergrenzen.

**Gegenstand:** `slice-339`, veröffentlichte Anspruchsbasis `aa37f7574`, technischer
Prüfstand `fd15ee96b6f0d8777dc5e1887b00ffa3ce784493`.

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

- Slice 339 §1–3 und §5–7, Welle 011 §5 zur gezielten Nachweiswahl. `SPEC-001`, `SPEC-004` j),
  `SPEC-300`, `SPEC-441` Nr. 2 g), 3 a), 4 d) und 6 h)–i), `SPEC-539` und `SPEC-542` Anm. 10.
- Nachweis der Neuberechnung und Mandantentrennung.
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-36](../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung).
- Persistenznaht, Unit-Messung, Teststufen und Matrix.
  [ADR-0038](../plan/adr/0038-postgresql-als-produkt-des-persistenzadapters.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0115](../plan/adr/0115-integrationsnachweis-je-einheit-in-der-abdeckungsmatrix.md).
- Unabhängiger Code-Review auf `fd15ee96b`. Laufbelege unter `.harness/state/runs/slice-339/`
  im Arbeitsbaum. `AGENTS.md` §4 und §6. `v7.0.0` · `regelwerk/modul-11-verification.md` §Kernidee.
- Betreiberentscheidung vom 16. Dezember zu 63,3 % Ist, fortgeltenden 60 % und der nächsten
  Anhebung in der Persistenzfolge.

## Abgleich mit der Definition of Done

- **Berechnungsstände.** Fünf Unit-Fälle beobachten gebundene Schlüssel, gelieferte Attributfolgen,
  leere und vollständige Schreibaufträge sowie `CONFLICT` bei unvollständigem Ergebnis. Der
  Unit-Mitschnitt belegt die Argumentbindung. Die native Vertragsprüfung `PERS-CT-18` belegt den
  echten Geltungsraum und die neutrale Abweisung. `PERS-CT-25` trägt die Wiederholung der Folge,
  die Schlüsseldimensionen und den Konflikt ohne festgeschriebene Teilwirkung. Der technische
  Upgrade-Einstieg hat seinen bestehenden PostgreSQL-Träger.
- **Registrierte Tilgung.** Ein begrenzter Schritt meldet genau ein gelöschtes Objekt. Der Fall
  liest anschließend den tatsächlichen Bestand und ordnet den fehlenden Marker der entfernten
  Kennung zu. Der Marker des verbliebenen Objekts und beide Marker des anderen Mandanten bleiben
  lesbar. Die native XML nennt den genauen Fall als PASS. Das Orakel leitet die entfernte Kennung
  aus den Ergebnissen des Speichers ab.
- **Ausgangswerte.** Sechs Unit-Fälle prüfen abwesende, skalare und portable Formen, geordnete
  und leere Listen, gleiche zulässige Dezimaldarstellungen und gültigen Unicode. Fehlerproben
  beobachten unbestimmte Werte, ungültigen Text und ungültige interne JSON-Formen. Der positive
  Zeitpunkt hält die Mikrosekundengrenze. Das Codec-Orakel bleibt auf die Wertform begrenzt.
  Die vorhandenen nativen Fälle tragen physische Speicherung und den Vermerk-Port-Rundlauf.
- **Zähler.** Acht Unit-Fälle beobachten Schlüssel, Sperrmodus und Reihenfolge, Wiederverwendung
  des geteilten Rechtezugriffs, Anfangsstand, Vergleich und neuen Rückgabestand. Konflikt und
  Überlauf brechen vor dem Schreibauftrag ab. Die Bereinigung reicht das Restbudget weiter.
  PostgreSQL trägt Sperrwirkung, Vorrang, Rollback und Mandantenisolation.
- **Nachweisgrenzen.** §3 verankert die konkreten regulären Fälle und Laufstände. Die beiden
  technischen Proben zur internen Codec-Form und zur Löschgrenze null behalten ihre dokumentierte
  Prüfgrenze. Die fachlichen Markierungen entsprechen ihren beobachteten Orakeln. Produktionscode
  ändert sich an den beiden internen Testnähten. Öffentliche Portsignaturen, DDL, Upgrade und
  Build-Rahmen bleiben erhalten. Der Diff enthält keinen E2E-Auslöser nach `SPEC-542` Anm. 10 Nr. 7.

## Messwert und dokumentarische Closure-Auflage

Der technische Prüfstand erreicht 1985 von 3133 Zeilen (63,3 %) und 1258 von 1976 Zweigen.
Die vier Klassenfamilien steigen zusammen von 26/229 auf 86/256. Damit entspricht ihre Veränderung
dem Moduldelta von 60 gedeckten und 27 Gesamtzeilen. Die eigenständige Markerlogik misst 14/14,
die Zählerlogik 23/26 und der Codec 47/49. Die übrigen größeren Blöcke tragen JDBC, Sitzungsfreigabe
und den nativen Upgrade-Einstieg. Alle Persistenzklassen bleiben im Nenner.

Der Plan auf `fd15ee96b` führt eine Anhebung als Abschlussbedingung. Die gültige Sperrklinke ergibt
60 % und erfüllt damit den vom Operator bestätigten Abschlusswert. Die Planner-Closure gleicht
§1, §2 und §5 des Slice sowie dessen Tabellenzeile in Welle 011 §5 an. Sie verankert die nächste
Anhebung in der Persistenzfolge und hält das Ziel von 80 %, die Gate-Regel und den Nenner fest.
Archiv 80 % und Persistenz 60 % stimmen in Gate-Konfiguration und `SPEC-539` überein.

## Laufbelege

- Die drei neuen Unit-Klassen enthalten je JDK zusammen 19 bestandene Fälle (5 Marker, 6 Codec,
  8 Zähler) ohne Fehler oder Auslassungen. `5aab782c3` enthält dieselben Produktions- und
  Testquellen wie `fd15ee96b`.
- `make integration-test` meldete auf `d56dd991b` Exit 0 und fünf bestandene Einheiten. Die
  frische Persistenzstichprobe trägt `66d91648…`. Die PostgreSQL-XMLs enthalten 143 bestandene
  Fälle in 30 Suiten. Archiv und Keycloak sowie beide DDL-Einheiten übernahmen gültige Stempel.
  Alle fünf Stempel und der frische Persistenz-Hash stimmen mit dem Prüfstand überein.
- Die Matrix zählt 2.240 Fälle mit Kennung, 508 Festlegungen ohne Nachweis und 0 Formbefunde.
  Die drei Integrationseinheiten zeigen `Einheit PASS`. `make contract-test` meldet 558 PASS.
  Die eingelesenen Laufbelege stammen aus `zaehler/`, `postgresql/` und `abschluss/`.
- `make gates` endete am 16. Dezember von 06:47:06 bis 06:52:55 MEZ auf `fd15ee96b` mit Exit 0.
  Die Doku-Prüfung meldet 2.747 Dateien und 0 Befunde. Alle 22 Modulprüfungen, die gültigen Stempel
  und der E2E-Berichtsselbsttest sind im Gate-Protokoll belegt. Der unabhängig nachgerechnete
  Inhalts-Hash `393d438fb40ece5a952618945d9a0e3325a86471047a7275b5ab09d98169cdc0` stimmt
  mit dem Gate-Stempel des sauberen Arbeitsbaums überein. `git diff --check` ist grün.

## Verdikt

Die fachlichen Zusagen, die Nachweisregel und die technischen Laufbelege sind verifiziert.
Die Planner-Closure übernimmt die entschiedene Plananpassung und die Risikoausgänge.
Vor Veröffentlichung ist das Vollgate auf dem tatsächlichen Lifecycle-Liefercommit nachzuweisen.
