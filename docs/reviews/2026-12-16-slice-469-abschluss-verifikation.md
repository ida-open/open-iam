# Verifikation zu Slice 469 — 2026-12-16

**Review-Art:** Verifikation der Definition of Done gegen Plan und Spezifikation.

**Gegenstand:** `slice-469`, veröffentlichte Anspruchsbasis `484e042c21dcc374a19fb7a39e88e268aba831ed`,
technischer Prüfstand `ae435def0f41a38dd3a974283afa29c741665253`.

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

- Slice 469 §1–3 und §5–7, Welle 011 §3 und §5 sowie die Grenzen von Slice 465 bis Slice 468.
  `SPEC-386` Nr. 6, `SPEC-387` Nr. 9 b), `SPEC-388` Nr. 1 c) und e) (1), `SPEC-453` Nr. 1,
  `SPEC-511`, `SPEC-512`, `SPEC-537` bis `SPEC-539` und `SPEC-542` Anm. 10.
- Neuberechnung und Berechtigungsmodell.
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell).
- Referenzkomposition, Stempel, Abdeckung, Kennungen und E2E-Träger.
  [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §4 und §6 sowie
  `v7.0.0` · `regelwerk/modul-11-verification.md` §Bewusstes Brechen für DoD-Testbehauptungen.

## Plan- und DoD-Abgleich

- **Rollenquelle.** Beide Identitätsfälle binden dieselbe Transaktion mit identischem Mandanten
  und der aufgelösten Identität. Vorhandene Aufrufzeit macht einen Uhrzugriff zum Testfehler.
  Bei fehlendem Aufruf beobachten die Assertions genau einen Uhrzugriff und die gebundene Zeit.
  Ohne Identität bleiben Quelle und Uhr unberührt, die vorbefüllte Rollenliste wird leer.
  Der Vergleich des gesamten Anfrageobjekts hält alle übrigen Werte fest.
- **Modell- und Zielstände.** Der gebundene Fall vergleicht Anzahl und Menge der beiden Zugriffe
  einschließlich Transaktion und Mandant. Der Mengenvergleich akzeptiert beide Reihenfolgen.
  Modellstand, Attribute je Typ und beide Zielversionen stimmen vollständig. Ohne Modell
  bleibt die Zielversion des Mandanten erhalten. Der ungebundene Fall liefert leeren Modell-
  und Zielstand.
- **Worker-Factory und Zugriffslesesicht.** Die Factory nimmt Vorgaben und den geprüften,
  gültigen Fall mit einem Faden und 1 ms an. Beide Worker schließen vor dem Start.
  Null Fäden und `Duration.ZERO` lösen einzeln `IllegalArgumentException` aus. Der
  unregistrierte Zugriff meldet `PORT_NOT_CONFIGURED`. Der Verbindungs-Leihzähler bleibt in
  beiden Tests null. Der Worker-Fall beobachtet auch das Schließen der gehaltenen Verbindung.
- **Messpakete.** Die festen Kontroll- und Folgemodelle tragen Version `1.0.0`. Der Parser und
  die separat berechnete SHA-256-Prüfsumme bestätigen Paketkennung, Version und Digest.
  Die Fall-Daten prüfen unter anderem `object.create`, `object.read`, Ressourcenart und
  feste Objekt- und Anzeigeattribute. Der produktive Kandidatenprüfer meldet keine Inhaltsfehler
  und liefert die erwarteten Berichte für `anlage`, `richtiger_name` und `anderer_name`.
- **Unit-Läufe, Kennungen und Sensoren.** Beide JDKs führen die zehn neuen Fälle aus. Die Kennungen
  binden Rolle, Modell-/Zielstände und Grenzen des Worker-Aufbaus. Beide Sensorstellen nennen
  die Testgegenstände und ihre jeweiligen Grenzen. Die Matrix enthält keine Formbefunde.
- **Modulziel.** 982/1.218 gedeckte Unit-Zeilen entsprechen 80,6 %. Mindestens 975 gedeckte
  Zeilen sind erforderlich. Die nach der Sperrklinke fälligen 80 % stehen in Spezifikation,
  Historie und Gate-Konfiguration. Der modulbezogene Zielrest ist null.
- **Vollgate und Stempel.** Vollgate und Stempelabgleich auf dem technischen Prüfstand sind bestätigt.
  Die Closure prüft den endgültigen Liefercommit erneut.
- **E2E.** Der Diff unter `referenzanwendung/` erfüllt den Auslöser. Die Closure fährt die
  beiden Targets nacheinander nach dem Hauptstandsabgleich und belegt Exit, Commit und die
  Einzelberichte von `TenantPolicyGraphDurchstichTest`, `ModelRecalculationPostgresTest`,
  `AccessReadDurchstichTest`, `BetreibergebundenesKeycloakZielTest` und `KeycloakDurchstichTest`.
- **Berichte und Closure.** Reviewer und Verifier prüfen getrennt. §7 verankert die beiden
  Berichte, Lerneintrag, Registersichtung und belegte Risikoausgänge. Die drei Paarungen prüft
  die Wellen-Closure.

## Produktbindung und Liefergrenzen

Die Basiskomposition bindet dieselbe Rollenquelle und dieselbe Uhr. Abwesende Identität ergibt
direkt eine leere Rollenliste. Die Projektion übernimmt den bisherigen Modell- und Zielzugriff
im selben Lesestand. Worker-Factory und Zugriffslesesicht behalten ihre öffentlichen Signaturen.
Die beiden Methoden des Messpaketgenerators sind nach
Abzug von Einrückung und Sichtbarkeitswechsel zeilengleich zur veröffentlichten Basis.
Kontroll- und Folgemodell verwenden dieselben Konstanten, Regeln, Testfälle und kanonischen Bytes.

Die Unit-Orakel belegen Bindung, Aufbaugrenzen und die eingebetteten Kandidatenberichte.
Aktive Autorisierung, Datenbanksperren, Katalogaktivierung, laufende Worker und Ergebniswirkung
bleiben bei ihren fachlichen und nativen Trägern.

## Messung und Laufbelege

- Der technische Ausgang `7a94687d6` hält 924/1.212 gedeckte Zeilen. Bis zur veröffentlichten
  Anspruchsbasis ändern sich ausschließlich Planungs-, Closure-, Beobachtungs- und Reviewdokumente.
  Der kombinierte Vorablauf mit dem festgehaltenen Quelldiff endete um 13:49:15 MEZ mit Exit 0.
- Die offizielle reguläre Messung auf `34590bd1ce3fb5880eaa9830643e57316ef08d03` endete um
  13:58:31 MEZ mit Exit 0. Die archivierten JUnit-Suiten belegen je JDK alle zehn neuen Fälle
  ohne Fehler, Fehlschläge oder Auslassungen. `ae435def0` übernimmt Matrix und echte Stempel
  bei bytegleichen Unit- und Hauptquellen. Die JDK-21-Messdatei führt die Eingabekennung ihres PASS-Stempels.
- Die offizielle Messung ergibt 982/1.218 Zeilen und 470/749 Zweige (62,7 %). Zähler und Nenner steigen
  um 58 beziehungsweise sechs Zeilen. Der Abstand sinkt von 46 auf null Zeilen.
  Die Matrix nennt 2.353 Fälle mit Kennung, 504 Festlegungen ohne Nachweis und null Befunde.
  Die Unit-Fallzahlen von `SPEC-386`, `SPEC-388`, `SPEC-453`, `SPEC-511` und `SPEC-512` steigen.
- Das Vollgate lief am 16. Dezember von 13:59:10 bis 14:03:38 MEZ auf dem sauberen Stand
  `ae435def0` und endete mit Exit 0. Das Doku-Gate prüfte 2.792 Dateien ohne Befund.
  Die Inhaltsprüfung ermittelte erneut
  `4f58c924c773543147348c1bd10176c67e959b095ed07b767710e376123cf5f5`.
  Der Wert und die Commit-ID stimmen mit den beiden Gate-Quittungen überein.
  `make stempel-check` meldete gültige Stempel und keine fehlenden oder ungültigen
  Integrations- beziehungsweise Generatoreinheiten. Die drei Integrationsstempel und die zwei
  DDL-Stempel sind gegenüber der veröffentlichten Anspruchsbasis bytegleich.

## Empfindlichkeit der Orakel

Die Prüfkopie basiert auf `ae435def0`. Der Diff ergänzt allein vier Testvarianten und lässt
die regulären Methoden bestehen. `make test` endete um 14:05:11 MEZ mit dem erwarteten Exit 2.
Die archivierten XML-Suiten belegen je JDK vier gezielte `org.opentest4j.AssertionFailedError`
und 13 weiterhin bestandene reguläre Fälle der vier Suiten, darunter alle zehn neuen Fälle.
Beide JDKs melden in diesen Suiten null Laufzeitfehler und null Auslassungen.

- **Rollenzeit.** Zeile 99 in `ReferencePolicyRolesTest` erwartet 09:31 UTC und erhält in
  demselben Lookup 09:30 UTC aus der unveränderten gebundenen Uhr.
- **Zielversion.** Zeile 101 in `ReferenceRecalculationRightsTest` erwartet für `archiv-portal`
  die Version 8. Das Orakel liest Version 7 aus der unveränderten Projektion.
- **Worker.** Ein Faden und 1 ms sind regulär gültig. Die Probe erzeugt und schließt den Worker
  innerhalb von `assertThrows<IllegalArgumentException>`. Beide XML melden ausdrücklich, dass
  keine Ausnahme ausgelöst wurde. Der JUnit-Stack benennt Zeile 272 in `KompositionsStartTest`.
- **Modellbericht.** Der Vergleich in Zeile 108 von `BlfModelMeasurementTest` erwartet für
  `anlage` den Ergebniswert `DENY` mit `passed=false`. Der produktive Kandidatenprüfer meldet
  für unveränderte Paketbytes `ALLOW` mit `passed=true`.

## Verdikt

**Verdikt.** Die technische DoD, der Plan-vs-Code-Abgleich und die belegten Unit-Prüfungen sind bestätigt.
Der unabhängige Code-Review prüfte denselben technischen Stand. Die Closure verankert die beiden
Berichte, den Lerneintrag, die Risikoausgänge, das Vollgate auf dem Liefercommit und beide E2E-Belege.
Die E2E-Zuordnung folgt [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
