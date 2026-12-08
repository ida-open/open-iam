# Slice slice-253: Auditkette und Ausstellerschlüssel lesen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:** [LH-FA-06](../../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
[LH-QA-13](../../../../spec/lastenheft.md#lh-qa-13--regelpaket-integrität-privilegientrennung-und-audit-integrität),
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[ADR-0023](../../adr/0023-audit-aufbewahrung-und-manipulationserkennung.md).

**Berührte Spec-Stellen:** `SPEC-123` · `SPEC-222` · `SPEC-441` Nr. 2 und 7 · `SPEC-480` Nr. 6 f) ·
`SPEC-445` · `SPEC-470` Nr. 4.

**Verantwortlich:** Codex (Zweig slice-253).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Der PostgreSQL-Adapter liest Audit-Ketten einschließlich Prüfpunkten und Archivpräfix. Der Leseweg für
`IssuerKeyRecordPort` findet den zuständigen Stand der RSA-Mindestbitzahl im richtigen Mandanten.

Schreiben und kanonische Audit-Kodierung trägt
[slice-252](../done/slice-252-audit-ketten-in-postgresql-schreiben.md).
Den periodischen Verifier und das Aufbewahrungsverfahren trägt Wave 004. Das Auditarchiv bleibt in der gemeinsamen
transaktionalen Datenhaltung nach `SPEC-222` Nr. 1. `DeletionLogArchive` und `DurableMarkArchive` nach `SPEC-411`
tragen Löschprotokoll und dauerhafte Vermerke außerhalb dieser Datenhaltung.

Die PostgreSQL-Datenform der auditierbaren Kennungen gehört zum gemeinsamen Schreib- und Lesepfad.
Der Durchstich belegt, dass ein gültiger I-JSON-Text mit U+0000 in `actor.principalId` und `objectRef.id`
exakt zurücklesbar bleibt und der Hash die ursprünglichen Werte belegt.

## 2. Definition of Done

- [x] `AuditChainStore` liest die Kette mit Fortsetzung über das Archivpräfix und behandelt einen unbekannten
      Cursor neutral. `PERS-CT-16` läuft gegen PostgreSQL. Die SQL-Probe der Archivzugehörigkeit erkennt auch eine
      unterbliebene Überführung, die `records` allein nicht erkennen kann.
- [x] `IssuerKeyRecordPort` liest den passenden Eintrag für Mandant, Aussteller und Mindestbitzahl aus Online-Speicher
      und Archiv. Ein fehlender Treffer ergibt `false`. Eine Lesestörung ergibt `PERSISTENCE_UNAVAILABLE`,
      auch nach einer vorigen Bestätigung.
- [x] Schreib- und Lesepfad halten U+0000 in beiden Kennungen. Ein Altwert mit wörtlichem `\u0000` bleibt
      unterscheidbar. Ein Alt- und ein neu gespeichertes Kettenglied behalten ihre ursprünglichen Hashwerte.
- [x] `make gates` und die für den Code-Slice vorgesehenen Durchstiche sind grün.
- [x] Review und Verifikation sind belegt. Die Closure hält Lerneintrag, Risiken und Beobachtungen fest.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf-persistence-postgresql` | update | Kopf, Archivgrenze, Prüfpunkte, Seiten und gekennzeichnete Textkodierung |
| `blf-model` | update | Fachfelder der in PostgreSQL gespeicherten Audit-Zeilen dekodieren |
| `blf-api` | update | Tiefe JSON-Wertstrukturen im vorhandenen Governance-Modell prüfen |
| `blf-security` | update | Ausstellerschlüsselstand über `AuditChainStore.records` lesen |
| `referenzanwendung` | update | PostgreSQL-Nachweis für Archivreihenfolge, Rohwerte, Altbestand und Hashkontinuität |

**Archivpräfix.** Eine additive nullable Spalte am Kettenkopf speichert die höchste archivierte Kettensequenz.
Eine nie gesetzte Grenze bezeichnet einen leeren Archivbereich. Sequenzen bis zur Grenze bilden das Archivpräfix,
die nachfolgenden den Online-Bestand. `archive` prüft die Kennung in der Kette und erhöht die Grenze unter der
Kopfzeilensperre monoton. Eine bereits überführte Kennung ist idempotent. `remove` löscht nach `SPEC-441` Nr. 7 d)
den Abschnitt bis zur genannten Kennung. Der archivierte Grenzwert sowie ID, Hash und Sequenz des Kopfes bleiben
bestehen, auch wenn keine Zeile übrig ist. Das nächste Append erhält den bisherigen Kopf und eine höhere Sequenz.
Eine unbekannte oder entfernte Kennung ist für `archive` und `remove` ein neutraler Programmfehler.

**Leser und Sperre.** `records` führt Archivpräfix und Online-Suffix in einem konsistenten SQL-Lesebild derselben
Kette zusammen. Die Sequenz bestimmt die Reihenfolge. Eine Seite wendet `limit` auf die gemeinsame Auswahl an.
`after` wird im selben Lesebild aus der `auditId` der Kette aufgelöst. Nach Scope-Prüfung ergibt ein unbekannter,
entfernter oder fremder Cursor unabhängig von der Ursache `AuditCursorNotFound`. Ein gültiger Cursor am Ende
liefert `[]`. Die Kopfoperation, `archive` und `remove` verwenden dieselbe Kopfzeile und exklusive Sperre wie
`append`. Beim fachlichen Prüfpunkt bleiben Kopflesen, Signieren, `saveCheckpoint` und das zugehörige Append in
derselben Transaktion unter dieser Sperre. Der Speicher liest Prüfpunkte nach numerischer `sequence`.
Die gespeicherte Installationsbindung und die zugehörigen Prüfpunkte stammen aus demselben SQL-Lesebild.

**Aussteller.** `blf-security` prüft `policyChange` des passenden Ereignisses in begrenzten Seiten der Kette des
genannten Mandanten. Der vollständige lesbare Bestand ohne Treffer ergibt `false`. Bei einem Konflikt beginnt
ein vollständiger neuer Versuch bis zur Grenze nach SPEC-445. Ein Speicherausfall oder ein ausgeschöpftes
Konfliktbudget ergibt `PERSISTENCE_UNAVAILABLE`. Eine während der Folgeabfrage entfernte interne Cursorposition
trägt keine Aussage über das Vorhandensein des Ereignisses. Die neutrale Abweisung eines öffentlichen Audit-Cursors
gehört
zu `AuditQueryPort` nach `SPEC-481` Nr. 3.

**Kennungen.** Bei U+0000 in mindestens einer der beiden direkt gespeicherten Kennungen schreibt PostgreSQL beide
als kanonische JSON-Stringliterale in `text` und setzt ein additives Kodierungsmerkmal. Ohne Merkmal sind beide
roher Text. Die Installations-Payload ist kanonischer JSON-Text. `records` dekodiert zu den Fachwerten aus `seal`.
Das Kodierungsmerkmal gehört zur Speicherung. Der fachliche Hash bleibt der durch `SPEC-123` bestimmte Hash.

**Feldtreue.** Die Zusatzspalten tragen allein den Submillisekunden- oder Submikrosekundenrest. Ein Lesezugriff hält
die ursprünglichen Zeitwerte aus dem versiegelten Datensatz. Millisekunden im Audit-Hash und gespeicherter Altbestand
bleiben stabil. Gespeicherte Governance-Werte behalten leere und tief verschachtelte Teilstrukturen. Der Decoder
führt den Zustand offener Container auf dem Heap. Für den Hash entfallen leere Teilstrukturen nach SPEC-123.

**PostgreSQL-Orakel.** Im Fall e1 bis e5 liest die SQL-Probe nach `archive(e2)` die Rohgrenze der angefragten Kette.
Sie muss die Sequenz von e2 bezeichnen. Die SQL-Probe zählt e1/e2 als archiviert und e3–e5 als online, prüft die
unveränderten Ereigniswerte und prüft nach Rollback der Überführung die vorige Grenze. Ein weggelassenes Update
der Grenze fällt auch dann auf, wenn die vereinigte Seite weiter alle fünf Ereignisse liefert. Nach `remove(e5)`
prüft die Probe alten Kopf und Grenzwert sowie den Vorgängerhash des nächsten Appends.

## 4. Trigger

**Start** (`next` → `in-progress`):
[slice-252](../done/slice-252-audit-ketten-in-postgresql-schreiben.md) ist abgeschlossen.
Der vorhandene ausführbare Portvertrag `PERS-CT-16` ist bestätigt. Der PostgreSQL-Aufbau und die gesondert
beobachtbare Archivzugehörigkeit mit No-op-Gegenprobe stehen im Plan.

- `in-progress` → `next`: Der produktive Vertrag braucht einen eigenständig lieferbaren zusätzlichen Schnitt.
- `in-progress` → `open`: Ein erforderlicher Vertrag des Ketten- oder Archivspeichers ist ungeklärt.

## 5. Closure-Trigger

Der produktive PostgreSQL-Fall, seine Gegenprobe und die unabhängige Verifikation liegen vor.
Die Closure-Notiz führt den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein gültig aussehender, aber fremder Cursor oder eine fehlende Lesesicht wird als leerer Erfolg behandelt.
  Die Fälle prüfen die Trennung von Abwesenheit, Abweisung und Speicherausfall. **Ausgang:** entfallen.
  Die Fälle trennen fehlenden Treffer und Speicherausfall. Die Retry-Gegenprobe fällt beim ersten Konflikt aus.

## 7. Closure-Notiz

- **Was hat funktioniert:** Der produktive Lesepfad hält Cursor, Archivgrenze, Prüfpunkte und
  Ausstellerschlüsselstand. Neue und alte Fachwerte sind mit den ursprünglichen Hashes lesbar.
- **Was ging anders als geplant:** Die unabhängige Nachschau fand zwei getrennte SQL-Lesebilder und eine zu enge
  JSON-Grenze. Der korrigierte Pfad liest zusammenhängend und wiederholt den ganzen Versuch bei Konflikten.
- **Steering-Loop-Eintrag:** Ein Archivfall prüft die gespeicherte Grenze unmittelbar per SQL. Ein
  Nebenläufigkeitsfall hält den Zustand zwischen zwei Datenbanksitzungen fest.
- **Beobachtungs-Register:**
  [BEO-ALL/tragende-stelle-ohne-fall](../observations/BEO-ALL/tragende-stelle-ohne-fall/evidence/slice-253.md).
- **Folge-Slices:** Slice 265 übernimmt die übrigen Feldgruppen. Audit-Verifikation, Aufbewahrung und Restore folgen
  in Wave 004.
- **Risikoausgang zum Testaufbau:** Der Wartepunkt des Erstbindungs-Testproxies aus R2 F-4 ist begrenzt.
  Der Befund betrifft den Testaufbau und bleibt dokumentiert.
- **Belege auf `main` (`f4f0eca3`):** `make gates` und die drei Durchstiche.
  Der PostgreSQL-Lauf enthält 122 bestandene Fälle.
  [Unabhängige Nachschau](../../../reviews/2026-12-08-slice-253-verifikation-r2.md) ·
  [Verifikation des Hauptstands](../../../reviews/2026-12-08-wave-003-hauptstand-verifikation.md).

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** allein `*`, Default des Repos.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall` und
`BEO-ALL/szenario-der-nachweisliste-ohne-fall` tragen die Gegenprobe und den Abgleich der Vertragsfälle.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
