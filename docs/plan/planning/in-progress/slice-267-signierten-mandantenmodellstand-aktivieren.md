# Slice slice-267: Signierten Mandantenmodellstand aktivieren

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:**
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** SPEC-027 · SPEC-041 · SPEC-336 · SPEC-382 · SPEC-384 · SPEC-385 · SPEC-386 Nr. 6 ·
SPEC-388 · SPEC-440 Nr. 6 · SPEC-463.

**Verantwortlich:** Codex (Zweig slice-267).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Ein Mandant nimmt über den Katalog ein signiertes deklaratives Modell entgegen und aktiviert
es nach realer Inhaltsprüfung und real ausgeführten Prüffällen. Die aktiven Bytes sind mandantenbezogen
verifiziert lesbar. Das Messprofil startet einen BLF-Mandanten mit neutralem
registriertem Objekttyp. Die Komposition prüft den tatsächlichen Registrierungsbestand
auf die Abwesenheit des Typartefakts `open-iam-identity-types`.

Der Slice baut die wiederverwendbare Katalog- und Policy-Grundlage für den Messlauf. Der
Modellumfang für die Messung trägt Mandanten-/Objektfragen ohne Rollen und Beziehungswege,
explizite Attributfragen, passende Erlaubnisse/Verbote, Text-/Bool-Werte, Zugriff auf
`call.permissions` sowie eine skalare Bedingung über ein `resource`-Attribut. Zulässige Formen
folgen SPEC-384/385/460. Der Compiler benennt Felder einer vom Profil noch nicht getragenen
Form als Fehler. Der normale Referenzeinstieg wird durch diesen Lieferpunkt noch nicht umgebunden.

Die Worker-Anbindung und der reale Leseweg der Messkomposition folgen in Slice 268.
Vollständige Modell- und Sprachabdeckung, Installation, Rechteabfragen und dauerhafte
Regelkomposition bleiben bei Slice 073 und seinen Folgepfaden.

## 2. Definition of Done

- [x] Der produktive Parser/Katalog verwendet die kanonische Paketform und echte Freigaben.
      Modellart je Paketkennung, mandantenweise Sequenz und genau ein aktiver Stand je Mandant
      halten auch über verschiedene Modellpaketkennungen. Aktivierung und Audit laufen atomar
      mit `CounterKey.Rights` und `ADVANCE` als erster Anweisung.
      Der aktive Inhalt ist samt Digest und Signaturen lesbar.
- [x] Ein echter `PolicyModelCompiler` prüft Katalogsnapshots, Ausdruckstyp, Prüfzustand und
      die Ergebnisse mit derselben Auswertung wie die produktive Policy. Ohne Modell gilt `DENY`.
      Zulassung, Verbot, fehlender/unbestimmter Wert, Attributschutz und Fehlerpräzedenz sind für
      die unterstützten Formen belegt. Der Compiler liefert aus der geprüften Struktur die Lesereferenzen.
- [x] Ein produktiver PostgreSQL-Fall variiert Modell, Signatur, Reihenfolge und Testausgang.
      Kaputte oder fremde Signaturen, Paketartwechsel, scheiternder oder fehlender Prüffall,
      Audit-Rollback und ein Rückschritt ändern keinen aktiven Stand. Ein defekter aktiver Inhalt
      erscheint als Ladefehler mit Ablehnungs-Audit, nicht als Modellabwesenheit.
- [x] `make gates` und der produktive PostgreSQL-Fall sind grün.
- [x] Unabhängiger Review und Verifikation sind belegt.
- [x] Betroffene Bindung und Anwenderdokumentation sind aktualisiert.
- [x] Closure-Notiz, Steering-Loop-Lerneintrag, Register und Risikoausgänge liegen vor.
- [x] Die Wellen-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-model`, `RulePackageReader` und Freigabe | update | Gemeinsame kanonische Paketform und signierter Modellinhalt |
| `blf-catalog`, `blf-api` | update | Modellslot im vorhandenen Katalog, geschützte Aktivierung und Lesesicht |
| `blf-policy`, PostgreSQL-Durchstich | neu / update | Compiler, gemeinsame Auswertung, reale Freigabe- und Speicherproben |

Modellstand als `policyModel` nach SPEC-384 Nr. 1 speichern und von `RuleStands`
und Prozessdefinitionen getrennt auslesen. Gemeinsame Nutzlastprüfung via
`PackageJson`, `Jcs`, `PackageApprovals`, bestehende Receipt-/Lifecycle-/Sequenz-
Tabellen und der modellweite Schlüssel in `blf_rule_package_state`.
`CatalogView.activeModel` liefert verifizierte Modellreferenz und Inhalt je
Transaktion. Ausgabe für die Policy und später für die Relevanz stammen aus
demselben Stand. Bei Wechsel der Paketkennung archiviert der Katalog den
bisherigen Stand unter dessen Kennung. Der Katalog vermeidet eine Abhängigkeit zu `blf-policy`, etwa
über bereits vorhandenen `PolicyModelCompiler`; Komposition bindet die Komponenten.

Das Profil aktiviert mit beiden gültigen Unterschriften ohne Entscheidung des
Policy-Ports. Mandant, aufgelöster Aufrufer, Allowlist, Identitäts- und
Personentrennung gelten weiter. Ein aktives Modell bindet eine einseitige
Einreichung an `rulepackage.submit`. Die vorhandenen `PackageApprovals` decken
die Kryptografie, den Geltungsbereich und verschiedene Principals ab. Die
Entgegennahme hält die `ActorRecord`-Angaben der Freigeber. In der BLF-Komposition
ohne Identity-Typartefakt gilt SPEC-346 Nr. 3 f). Der Autorisierungsschritt weist
eine im Aufruf behauptete Identität vor der Policy mit `IDENTITY_CONTEXT_MISMATCH` ab.
Der PostgreSQL-Fall verwendet dafür ein korrekt signiertes Paket und prüft den
unveränderten Modellstand. Die Messung verwendet den aus Slice 269 übernommenen
Schlüsselstand und seine Historie.
Allgemeine `HIDE`/Schutz- und Fehlerregeln liefern
für abgedeckte Formen dieselben Ergebnisse in Testzustand und Laufzeit.
Unbekannte Modelldaten bzw. technische Lesefehler ergeben `FAILED` statt
bestätigter Abwesenheit und erfüllen SPEC-041 i) und SPEC-382.

Die Compiler-Prüffälle verwenden je Fall ihren isolierten typgeprüften
Testzustand. Unbekannte Typen, Attribute und Funktionen sowie leere oder
fehlgeschlagene Fälle verhindern eine Aktivierung. Die für den Messweg
vorgesehene Modellform enthält echte Logik aus `call.permissions` und
einen für ein Objektmerkmal auswertbaren Ausdruck, etwa `eq(resource.x_display_name, erwarteterText)`
in der kanonischen Ausdrucksform nach SPEC-460. Ausdrucksgrenzen und die
Priorität `FAILED`, Verbot, Erlaubnis, `DENY` gelten auch im Profil.

## 4. Trigger

**Start** (`next` → `in-progress`): Vorziehung ist durch den Betreiber entschieden.
[slice-269](../done/slice-269-uebernommene-freigabeschluessel-fuer-modellaktivierung.md)
liefert die übernommene Allowlist und
die Schlüsselhistorie.
Slice 263 und der Regelkatalog sind auf `main`. Die Typregistrierung und die
Freigebertrennung des BLF-Messprofils sind vor Start geprüft. Der produktive
Modellnachweis bindet den Registry-Objektspeicher aus
[slice-257](../done/slice-257-objekt-und-relationsspeicher-am-abgeleiteten-schema.md)
an dieselbe Typregistrierung wie die Schemaableitung.

- `in-progress` → `next`, wenn das Compiler-Profil Beziehungs- oder Rollenlogik für den Messvertrag braucht.
- `in-progress` → `open`, wenn das Messprofil die Freigeber-/Aufrufertrennung oder
  den Ausschluss einer behaupteten Identität nicht produktiv belegen kann.

## 5. Closure-Trigger

Verifizierter Modellstand und Abweisungsfälle sind im PostgreSQL-Durchstich belegt.
Die Folgebindung in Slice 268 referenziert die geprüfte Katalogsicht und den
Policy-Port.

## 6. Risiken und offene Punkte

- Eine zweite Policy-Auswertung im Compiler führt zu abweichenden Entscheidungen. Gemeinsame Evaluator-Probe.
  **Ausgang:** entfallen. Dieselbe Auswertung entscheidet Laufzeit- und Prüffälle einschließlich Verbot und
  Fehlergrenze.
- Ein Modellstand ist neben den Regelständen sichtbar und wird als Rechenregel ausgewertet.
  Standwechsel mit unterschiedlicher Paketkennung und gemeinsamem Katalog belegen die Trennung.
  **Ausgang:** entfallen. Paketart, unabhängiger Modellslot und der kontrollierte Wechsel der Paketkennung sind
  belegt.

## 7. Closure-Notiz

- **Was hat funktioniert:** Der Mandantenkatalog nimmt den signierten Modellstand mit echter
  Freigebertrennung an und aktiviert ihn unter dem Rechtezähler. Der gemeinsame Compiler
  und die ausgelieferte Policy verwenden die Registry-Lesesicht. Die PostgreSQL-Fälle belegen
  den kontrollierten Standwechsel und die Wirksamkeit des Modellausdrucks.
  [Verifikation](../../../reviews/2026-12-08-slice-267-verifikation.md).
- **Was ging anders als geplant:** Die Nachschauen ergänzten typweite Fragen, Aktivierung ohne
  Policy-Frage für bekannte Modellkennungen und genaue Codes und Referenzen beim
  Abweisungsaudit. Die Regel-AST-Klasse behält ihre JVM-Signatur.
- **Steering-Loop-Eintrag:** Modell-Ladeproben verändern neben dem Inhalt auch den Scope eines
  gespeicherten Freigabenachweises und die Signaturbytes eines noch nicht aktivierten Entwurfs.
  Sie prüfen den tatsächlichen Kataloggrund und die Form der abgewiesenen Policy-Entscheidung.
- **Beobachtungs-Register:** `BEO-ALL/tragende-stelle-ohne-fall`, mit dem historischen Nachweis des Autorenentwurfs.
- **Folge-Slices:** Slice 268 bindet den Stand an Steuerung und Worker für Slice 049.
  Slice 073 übernimmt die allgemeine Modell-, Policy- und Identitätsanbindung in Wave 004.
- **Risiken aus §6:** Gemeinsame Auswertung und Trennung der Modell- und Regelstände sind belegt.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Default-Sub-Area `*`.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall`
trägt Parser-, Policy- und Aktivierungs-Gegenproben. Registerstand vor Start prüfen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF nach `harness/conventions.md`.
