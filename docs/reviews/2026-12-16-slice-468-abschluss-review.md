# Review-Report: slice-468 — 2026-12-16

**Review-Art:** Code-Review gegen Slice-Plan §3, Spezifikation und Repo-Konventionen.

**Gegenstand:** Veröffentlichter Planstand `fc11a4a09f48af11d63a13ac3aa5ed2bf452c0ef` bis zum technischen
Kandidaten `7a94687d6943e8e7ec9baca0efbb83e8b4816de0`.
Die Erstsichtung prüfte die drei Entwürfe auf der technischen Basis `3cd881b1e`, veröffentlicht über `d78025267`.
Die Nachschau prüfte die für den Vorablauf vorbereiteten Quellen. Der offizielle Quellstand `f28751a9e` übernimmt
denselben Quellunterschied. Der technische Kandidat ergänzt die Matrix und die im Lauf geschriebenen Stempel.

**Skill:** `.harness/skills/reviewer.md` @ `3ec2742b8` · <!-- d-check:ignore (Repo-spezifischer Skill) -->
**Modell:** Codex (GPT-6) · **Datum:** 2026-12-16.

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

- Slice 468 §1 und §3, Welle 011 §3 und §5 sowie die Referenznachweise der Slices 465, 466 und 467.
- `SPEC-256` Nr. 2 c), `SPEC-429` Nr. 5 d) und e) und Nr. 9, `SPEC-538`, `SPEC-539`, `SPEC-542` Anm. 10
  und `SPEC-545` Anm. 12. [Spezifikation](../../spec/specification.md)
- `ARC-056`, `ARC-069` und `ARC-103` für Audit, Referenzanwendung und Lebenszyklus.
  [Architektur](../../spec/architecture.md)
- [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-34](../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen),
  [LH-QA-34](../../spec/lastenheft.md#lh-qa-34--reproduzierbare-schema-ableitung).
- [ADR-0037](../plan/adr/0037-aufbau-der-referenzanwendung.md),
  [ADR-0070](../plan/adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md),
  [ADR-0101](../plan/adr/0101-abdeckungsziel-allein-an-make-test.md),
  [ADR-0102](../plan/adr/0102-teststufen-unit-integration-e2e.md),
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md),
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).
- `AGENTS.md` §3.6 bis §3.9, §4 und §6 sowie die vorangegangenen Reviews für
  [Slice 465](2026-12-16-slice-465-abschluss-review.md), [Slice 466](2026-12-16-slice-466-abschluss-review.md)
  und [Slice 467](2026-12-16-slice-467-abschluss-review.md).
- Betreiberverträge für die [Audit-Prüfung](../referenzanwendung/audit-pruefung.md) und die
  [Herkunftsmigration](../referenzanwendung/registry-text-upgrade.md#upgrade-der-versionsherkunft).

---

## Findings

Die Klassifikation folgt `v7.0.0` · `regelwerk/modul-10-review-harness.md` §Ziel-Form: Reviewer-Skill.

### F-1 · MEDIUM · Tag nennt mehr als der Fall prüft

- **Befund.** Der frühe Brokerfall beobachtete die Anfrage erst nach seinem ausdrücklichen Prüfaufruf. Entfiele die
  Prüfung beim Bau der Komposition und fragte erst dieser Aufruf den Adapter, bliebe der Fall grün.
- **Quelle.** `AGENTS.md` §3.7, `SPEC-429` Nr. 9 und
  [ADR-0111](../plan/adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) Nr. 5.
- **Pfad.** `KompositionsStartTest.kt` in `broker-kompositionsbindung.patch` auf `3cd881b1e` · die Reihenfolge
  `app.verifyCalculationBroker()` und `publisher.requests.single()`.
- **Durch ein Gate verifizierbar.** Nein. Die Reichweite ergibt sich aus der Reihenfolge im Test.
- **Nachschau.** Geschlossen vor dem Vorablauf und auf `7a94687d6` bestätigt. Der Fall liest die einzige Anfrage
  unmittelbar nach dem Konstruktoraufruf. Der anschließende Aufruf liefert `VERIFIED` und lässt dieselbe Anfrage
  allein im Adapterprotokoll. Die Zuordnung zu Erstprüfung und gespeichertem Erfolg stimmt mit §3 des Plans überein.

### F-2 · LOW · Fall schreibt Ist fest, wo die Spezifikation schweigt

- **Befund.** Der frühe Vergleich von `SubscriptionRequest` hielt die Reihenfolge der Typenliste fest.
  Zudem wechselten Prozessrolle und Dauerhaftigkeit gemeinsam, sodass der Fall bei einem aus der Rolle
  abgeleiteten Dauerhaftigkeitswert grün bliebe.
- **Quelle.** `AGENTS.md` §3.9, `SPEC-429` Nr. 5 d) und Maintainability.
- **Pfad.** `KompositionsStartTest.kt` in `broker-kompositionsbindung.patch` auf `3cd881b1e` ·
  `assertEquals(expected, request.subscriptions.toSet())` und `assertBrokerBinding(true, Durability.DEVIATION`.
- **Durch ein Gate verifizierbar.** Nein. Die Kopplung ergibt sich beim Lesen der Vergleichswerte.
- **Nachschau.** Geschlossen vor dem Vorablauf und auf `7a94687d6` bestätigt. Der Fall vergleicht Abonnementnamen
  und Typenmengen und hält die Anzahl der Abonnements separat fest. Er kombiniert jede Rollenvariante mit beiden
  Dauerhaftigkeitswerten.

### F-3 · LOW · Beschreibung reicht über das Orakel hinaus

- **Befund.** Die frühe Beschreibung bezog den exakten Unterschied der Herkunftsspalte auf beide Ausgabedateien.
  Das Orakel liest die geparsten Historientabellen. Eine Abweichung außerhalb von `tables` könnte unbemerkt bleiben.
- **Quelle.** `AGENTS.md` §3.7 und `SPEC-256` Nr. 2 c).
- **Pfad.** `pruefgrenzen.md` im Entwurf auf `3cd881b1e` · `Beide Ausgaben unterscheiden Quelle und Ziel genau`.
- **Durch ein Gate verifizierbar.** Nein. Der Vergleichsumfang ist aus dem Quelltext ersichtlich.
- **Nachschau.** Geschlossen im offiziellen Plan `fc11a4a09` und gegen `7a94687d6` geprüft. Die Satzmatrix bezieht
  die Aussage auf Historientabellen, Schlüssel und Spaltensätze. Bytegleich verglichen wird das Dateipaar der
  fehlenden und der leeren Pfadangabe. Der Fall führt keinen zusätzlichen Spec-Tag.

### Öffentliche Einstiege und Prüfumfang

- `AuditChainVerification.main` bindet weiterhin Systemumgebung, JDBC über `DriverManager.getConnection`, Ausgabe
  über `println` und den Prozess-Exit. Die interne Funktion liest dieselben Pflichtwerte in derselben Reihenfolge,
  bildet daraus den Schlüsselpfad und verwendet bei fehlender Intervallvariable dieselbe Vorgabe. Der reguläre
  Aufruf delegiert an die bestehende Prüfkomposition. Die Ausnahmegrenze und das `NOT_EXECUTED`-Laufobjekt mit
  Status 2 bleiben gleich. Die Unit-Probe beobachtet Status und Ausgabe bis zum gescheiterten Verbindungsbezug.
  Den tatsächlichen Prozess und fachliche Audit-Ausgänge trägt der bestehende Produktfall.
- `Referenzschema.main` wählt das Profil weiterhin über dasselbe Argument. Im Herkunftspfad liest die interne
  Funktion zuerst das konfigurierte Schema oder die Legacy-Ressource. Erst danach wertet sie die übergebene
  Funktion für den Dateipfad aus und ruft denselben Projektor auf. Der Fall prüft Legacy- und Modellhistorien,
  ihre Primärschlüssel sowie die nullbare JSON-Herkunftsspalte in `tables`. Die native Migration behält ihre Träger.
- Die Brokerprobe nutzt reguläre Komposition und Unit-Publisher. Sie liest Abonnementnamen, Rollentypen und
  Dauerhaftigkeit am Adapteraufruf und beobachtet den gespeicherten Prüfwert. Das Orakel endet vor Empfang,
  Versand, Adapterkonfiguration und physischer Prüfung des Brokers. Der Tag zu `SPEC-429` hat diese Reichweite.

### Sensoren und Sperrklinke

- Die Zeile `make test` in `harness/README.md` §Sensors nennt „Referenzeinstiege“ und umfasst 199 von höchstens
  200 Zeichen im Beschreibungsfeld. `harness/sensors/test.md` nennt die Audit-CLI-Grenze, Broker-Erstprüfung und
  Wiederaufruf sowie die neutralen Ausgabedateien der Herkunftsprojektion.
- `SPEC-539`, die Spezifikationshistorie und `tools/repo/coverage/untergrenzen.txt` führen 75 % für die
  Referenzanwendung. Die Konfigurationszeile und der Wert in `SPEC-539` stimmen bytegleich überein. 75 % ist das
  größte Vielfache von fünf unter 924 von 1.212 gedeckten Unit-Zeilen (76,2 %). Gegenüber 899 von 1.209 Zeilen
  steigen Zähler und Nenner um 25 und 3. Bis zur Zielmarke von 80 % nach `SPEC-538` fehlen 46 Zeilen.
  [ADR-0099](../plan/adr/0099-testabdeckung-mit-jacoco-aus-den-gestempelten-test-tasks.md) Nr. 7.

## Negativbefunde

- `referenzanwendung/src/main/` ist geprüft, ohne Befund. Öffentliche Bindungen, Auswertungsreihenfolge und
  Fehlerausgabe entsprechen den bisherigen Einstiegen.
- `referenzanwendung/src/test/` ist geprüft, ohne offenen Befund. Der Quellunterschied des Kandidaten stimmt mit
  dem reviewgeschärften Vorablauf überein.
- `harness/`, `spec/` und `tools/repo/coverage/` sind geprüft, ohne Befund. Sensorbeschreibung, Index, Regel,
  Historie und Konfiguration sind aufeinander abgestimmt.
- `docs/plan/planning/`, `docs/developer/` und `stempel/` sind geprüft, ohne Befund. Die Satzmatrix entspricht den
  Fallgrenzen. Die Abdeckungsmatrix zählt einen zusätzlichen Unit-Fall für `SPEC-429`. Die Stempel-Köpfe entsprechen
  den protokollierten Eingängen beider gelaufenen Einheiten.

## Gelesene Laufbelege

- Der reguläre Lauf auf `f28751a9e84b5178a6fae9ddcb95953420f06da2` endete um 13:33:46 MEZ mit Exit 0. Die XML-Suiten
  weisen die fünf neuen Fälle auf JDK 21 und 25 aus, jeweils ohne Fehler oder Auslassungen. Beide Unit-Stempel
  tragen `PASS`. Die Messdatei von JDK 21 trägt den Eingangs-Hash ihres Unit-Stempels.
- Der Abdeckungsbericht weist 924 von 1.212 Zeilen und 447 von 749 Zweigen aus. Der Matrixlauf meldet 2.348 Fälle
  mit Kennung und null Formbefunde. `git diff --check` für den vollständigen Kandidatendiff blieb leer.
- Das statische Review hält den fachlichen Diff und die gelesenen Unit-Belege fest. Die unabhängige Verifikation
  prüft technische DoD, Gate und Stempel. Die Slice-Closure trägt die E2E-Belege.
  [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)

## Summary

| Kategorie | Gefunden | Offen |
|---|---:|---:|
| HIGH | 0 | 0 |
| MEDIUM | 1 | 0 |
| LOW | 2 | 0 |
| INFO | 0 | 0 |

**Finding-Klassen dieses Laufs:** Tag nennt mehr als der Fall prüft · Fall schreibt Ist fest, wo die Spezifikation
schweigt · Beschreibung reicht über das Orakel hinaus.

## Verdikt

**Merge-blockierend:** nein. F-1, F-2 und F-3 sind am technischen Kandidaten `7a94687d6` geschlossen.

**Übergabe:** Dieser Bericht begleitet den geprüften Diff zur unabhängigen Verifikation. Die Finding-Klassen gehen
in die Closure von Slice 468 §7 ein.
