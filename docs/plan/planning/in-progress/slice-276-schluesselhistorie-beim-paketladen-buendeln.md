# Slice slice-276: Schlüsselhistorie beim Laden eines Regelpakets bündeln

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt.
Er wechselt per `git mv` zwischen `open/`, `next/`, `in-progress/` und `done/` (Baseline-Modul 5).

**Welle:** ohne Welle.

**Bezug:** [LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) (Messkontext) ·
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md).

**Berührte Spec-Stellen:** `SPEC-041` d), e), f), i) · `SPEC-185` Anm. 2 · `SPEC-336` Nr. 4–5 ·
`SPEC-441` Nr. 2 · `SPEC-446` Nr. 3 · `SPEC-463` Nr. 5–7.

**Verantwortlich:** Codex (Zweig slice-276).

**Autor:** Codex (Architect-Entwurf). **Datum:** 2026-12-09.

## 1. Ziel und Abgrenzung

**Ziel:** Den produktiven Aufruf `standContent` nach Datenbankzugriffen und Laufzeit aufschlüsseln und die
nachgewiesenen Wiederholungen beim Lesen derselben historischen Freigabeliste im einzelnen Ladeaufruf bündeln.

Die [Diagnose aus Slice-275](../../adr/belege/0023/messbericht-slice-275.md) erfasst das Ladefenster, trennt
seine SQL-Abfragen, Inhaltsverarbeitung und Laufzeit der Signaturprüfung aber noch nicht. Der Betreiber hat
diesen Pfad zur weiteren Untersuchung freigegeben. Bereits veröffentlichte Skalierungsergebnisse bleiben
Referenzbefunde mit ihrem jeweiligen Messprofil.

**Ausdrücklich außerhalb des Slice:**

- Änderungen an Signatur-, Digest-, Typ-, Geltungsbereichs- oder Aktivierungsprüfungen. Diese binden den Ladepfad.
- Zusammenziehen von Zustands-, Lifecycle- und Empfangstabellen, neuer Bulk-Port, neues Schema, Adapter-SQL in
  `blf-catalog` und d-migrate-Arbeit. Eine sichere Einzelbündelung nutzt den bestehenden `RecordStore.get`.
- Ladeübergreifender Cache, geänderte Snapshot- oder Revisionssicht, neuer Transaktionsmodus, Änderungen an
  Audit und Rechtezähler. Die Optimierung endet am Rücksprung aus der Nachweisprüfung.
- Vollständige Skalierungsreihe und Release-Lastgate. Der kurze Vergleich begründet nur Aussagen zum Ladepfad.

## 2. Definition of Done

- [x] Der unveränderte Bezugsstand ist im produktiven PostgreSQL-Pfad gemessen. Der Beleg nennt
      Laufzeit und Messgrenze sowie getrennt die Zugriffs-Gegenprobe und die tatsächlich gespeicherten Versionen.
- [x] Bei nachgewiesenen Wiederholungen liest der Kandidat jede referenzierte versionierte Liste im
      selben Ladeaufruf höchstens einmal. Die Einzelprüfung jeder gespeicherten Signatur, Fehlerreihenfolge,
      Scope und Datenkonsistenz sind mit Gegenproben belegt. Fehlt der Beleg für einen tragfähigen Eingriff,
      liefert der Slice die reproduzierbare Eingrenzung und die begründete Entscheidung zum Code.
- [x] Der kurze Vorher/Nachher-Beleg nennt reproduzierbare Historienzugriffe und beobachtete Ladedauern.
      Jedes Profil erfüllt seine Orakel. Der Beleg legt die Vergleichsgrenzen offen.
- [x] `make gates` und unabhängiger Review und Verifikation unter `docs/reviews/`, jeweils mit geprüftem Commit.
- [x] Doku aktualisiert, soweit ein öffentlicher Vertrag oder seine Bedienung berührt ist.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [x] Beobachtungs-Register fortgeschrieben oder kein Fund in §7 benannt.
- [x] Jedes Risiko aus §6 trägt genau einen Ausgang.
- [x] Die nächste Welle-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Komponente | Änderungs-Art | Begründung |
|---|---|---|
| [Belege zu ADR-0023](../../adr/belege/0023/README.md) | Ergänzen | Historienzugriffe und Ladezeit mit unverändertem fachlichem Pfad |
| `blf-catalog`, `PackageApprovals.kt` | Kandidat | Historie je Revision und Nachweisprüfung einmal lesen |
| Katalog-Tests und PostgreSQL-Probe | Ergänzen | Nachweisintegrität, Präzedenz und erwartete SQL-Einsparung |

**Istpfad.** Ein erfolgreiches reguläres `standContent` erledigt `STATE.get` für die Paketart,
`LIFECYCLE.find` für Paket/Version und `RECEIPT.get` für den gewählten Digest. Die Versionssuche
verwendet `RecordQuery.equals` über einen Schlüsselpräfix. `loaded` prüft Digest und liest den
gespeicherten Nachweis. `PackageApprovals.checkLoad` prüft Scope und Pflichtrollen. Für jede Signatur
mit historischer Version ruft es anschließend `TenantAllowlist.historical` auf, das ein
`RecordStore.get` für `blf_allowlist` mit `LockMode.NONE` ausführt und die ganze Liste dekodiert.
`PostgresRecordStore` liest den Primärschlüssel in einer SQL-Anweisung bei warmer Metadatenauflösung.
Unversionierte Signaturen benutzen die bereitgestellte Altschlüsselquelle. Fehlende Stände und
Modellpfade haben andere Präfixe. Kalte JDBC-Metadatenabfragen und äußere TX-Befehle separat ausweisen.

`RuleStands.of` geht auf seinem produktiven Referenzpfad weiterhin über `standContent`. Einzelne
andere Zugriffe in Vorbereitung und Abschluss benutzen aktive Stände, Policy-Revision oder Snapshot.
Ihre Abfragen gehören nicht zum Aufruf und dürfen seinen Einsparungen nicht zugerechnet werden.
Das A-Profil bindet vor Paketübernahme eine versionierte Allowlist. Unabhängig vom Zeitmarker prüft die
Verifikation die gespeicherten Autor-/Freigeber-Versionen im tatsächlich geladenen Empfangsdatensatz jedes
Seeds. Der Beleg nennt Profil, Mess-Commit und erwartete Versionen. Die Rezeptur allein belegt die Zeilen nicht.

**Baseline und Zugriffsnachweis.** `RULE_LOAD REFERENCE` aus dem produktiven A-Diagnosemodus auf
`b6fa282d4` belegt allein lokale Ladezeit. Das Zugriffsorakel erweitert gezielt `TenantAllowlistPostgresTest`:
`receiptVersions` bestätigt den Fixture-Bestand, und die vorhandene `lease`-Naht zählt im warmen
`standContent` nur die ausgeführten Historien-`SELECT`s auf `blf_allowlist`. Alt beobachtet zwei,
der Kandidat einen bei zwei gespeicherten Signaturen derselben Version. Belege diesen Rotfall vor
Produktivcode, ohne neue öffentliche Instrumentierung und ohne Export von SQL oder Parametern.
Die Anzahl anderer fachlicher Anweisungen stammt aus dem Adaptercode. Der Diagnosemodus liefert
keine Abfragezählung. Der unabhängige Verifier prüft Fixture, Ausführungsfilter, Warmzustand und
die versionierten Signaturen der Mess-Seeds auch außerhalb des dedizierten Zählfalls.

**Kandidat.** Bündele nur gleiche positive Allowlist-Versionen, und nur innerhalb eines Aufrufs von
`checkLoad` mit unverändertem `tx` und Mandanten. Löse jede Version beim ersten Auftreten der Signatur
auf. Die gespeicherten Signaturen werden in ihrer bisherigen Reihenfolge einzeln verifiziert. Jede
behält Tupel, Algorithmus, Principal-Bindung und vollständige Kandidatenauswahl. Ein späterer
Historienzugriff kann einen früher feststehenden Integritätsfehler dadurch weiterhin nicht verdrängen.
Unversionierte Signaturen und eine fehlende versionierte Quelle folgen dem Bestandspfad.
Speichere allein gelesene historische Listen bis Rückkehr oder Ausnahme. Fehlende Liste bleibt ein
Integritätsfehler und bewirkt keinen Rückgriff auf den aktuellen Stand. Bei zwei versionierten Signaturen
derselben Version erwartet der warme reguläre Erfolgsfall 5 → 4 fachliche Datenbankanweisungen.
Bei `S` versionierten Signaturen aus `V` Versionen werden `S` zu `V` Historienabfragen.

**Bestandsschutz.** Historische Allowlist-Zeilen werden versionsweise eingefügt und durch Übernahme
eines neuen Stands nicht umgeschrieben. Ein späterer Widerruf, Ablauf, Principal-Wechsel oder eine
gescheiterte Übernahme beeinflusst bereits aktivierte Pakete gemäß SPEC-185 Anm. 2 und SPEC-336 Nr. 4–5
nicht. Bei der Aktivierung gilt die aktuelle übernommene Liste. Diese Pfade bleiben getrennt. Es
gibt keine Änderung an Revisions-, Aktivierungs-, Fencing- oder Snapshot-Prüfung, an der Zuordnung von
Modellkandidaten oder am Laden eines bereits abgelösten Pins. Der Scope-Check bleibt vor der Historie.
Bei erfolgreichem Lesen gelten die bestehenden Prüfstellen für kanonische Bytes und Typen weiter.
`PostgresUnitOfWork` verwendet `READ COMMITTED`. Separate SQL-Anweisungen können verschiedene Stände sehen.
Eine Prüfung verwendet deshalb je historischer Versionsnummer einmal den zuerst gelesenen Wert.
Eine folgende Prüfung liest die Historie erneut, auch für denselben Paketstand in derselben TX.
Es gibt keine gemeinsame Snapshot-Zusage zwischen Paketart, Lifecycle, Empfang oder verschiedenen Versionen.

Das reguläre Schreiben und Löschen bleibt an seine bestehenden Mandanten-Fences gebunden. Die Allowlist-
Übernahme prüft den aktiven Mandanten unter `EXCLUSIVE` und fügt eine neue Version ein. Der spezifizierte
Löschlauf nimmt zuerst den Rechtezähler und dann den Mandantensatz exklusiv (SPEC-301 Nr. 5 b)).
Der produktive Worker nimmt im Abschluss zuerst den Rechtezähler, prüft den Mandantensatz unter
`SHARED` auf `ACTIVE` und gleicht Eingaben, Lease und Objektversion vor dem Schreiben ab.
Seine lesende Vorbereitung trägt diesen
Schreibschutz noch nicht. Der Plan setzt für die Aktiv- und Löschpfade voraus, dass diese Fences bestehen;
sie sind keine Eigenschaft von `checkLoad`. Dessen Garantie bleibt die konsistente Verwendung der
einmal gelesenen historischen Version für die Signaturen dieses Aufrufs.

**Falsifizierer.** Der reproduzierbare Fixture-Rotfall auf der Baseline und sein grüner Kandidat belegen die
Einsparung.
Gleiche Version mit zwei verschiedenen Signaturen und mehrere historische Versionen belegen die exakte
Bündelung. Eine fehlerhafte frühere Signatur neben gültiger späterer Signatur desselben Stands muss
weiter abweisen. Ein injizierter Ausfall beim späteren historischen Zugriff darf einen früheren
Signaturfehler nicht verdecken. Eine fehlende historische Version bleibt ungültig, auch wenn ein
aktueller Schlüssel passen würde. Kombiniere abweichenden Digest mit Scope-Fehler, und falsch gebundenen
Nachweis mit fehlender Historie, um die bisherige Reihenfolge zu belegen. Belege spätere gültige Übernahme
mit Widerruf und unverändert gültigem bereits aktiviertem Paket. Prüfe getrennte Aufrufe, getrennte
Mandanten mit derselben Versionsnummer und die Bestandssemantik unversionierter Belege. Nutze bestehende
Katalog-Fixtures, ergänze nur fehlende Orakel. Eine kontrollierte Löschung der Historienzeile nach dem
ersten Lesezugriff lässt denselben Aufruf die bereits gelesene Version verwenden. Der Folgeaufruf sieht
die fehlende Zeile und weist ab. Die PostgreSQL-Probe synchronisiert Löschung und Sichtbarkeit unter
`READ COMMITTED`. Sie beschreibt die Lesegrenze ohne Zuordnung zu einem regulären Löschlauf.
Der unabhängige Verifier beobachtet die tragenden Gegenproben.

**Vergleich.** Nutze für das Zugriffsorakel dieselbe dedizierte Fixture auf Baseline und Kandidat.
Für Zeitbeobachtungen nutze denselben geklonten Messbestand, wenn er vorliegt. Werden die Profile getrennt
gesät, protokolliere je Stand Seed, Warmup, Konfiguration und eigenes Ergebnis-Orakel. Prüfe je Lauf den
erwarteten Bestand, Zahl der abgeschlossenen Aufträge, Revision, Audit-Kettenglieder und Duplikatfreiheit.
Ein Digest bindet den jeweiligen Seed und das fachliche Ergebnis dieses Laufs. Bei getrennten Seeds
gibt es keinen Digest-Gleichheitsanspruch über Läufe hinweg. Zeige Ladezeiten samt Streuung als Kontext.
Aus diesen kurzen Reihen folgt kein belastbarer Speedup. Maßgeblich für den kleinen Eingriff sind die
erwiesenen eingesparten Historienzugriffe und die unveränderten fachlichen Orakel. Fehlen diese Belege,
liefert der Slice die reproduzierbare Eingrenzung ohne Codeeingriff.

## 4. Trigger

**Start** (`next` → `in-progress`): Slice-275 liegt in `done/`; Beleg und produktiver Messpfad sind
reproduzierbar. Der Claim kann die Messvorbereitung aufnehmen. Produktivcode beginnt erst nach festgehaltener
Baseline, beobachtetem Zugriffs-Rotfall und bestätigter Seed-Bindung. Für ein abweichendes Feststellungsbild
trägt dieser Slice die Diagnose. Ein weitergehender Kandidat braucht eine eigene Scope-Entscheidung.

**Rückführungen:**

- `in-progress` → `next`: Ein für den Nutzen notwendiger Eingriff überschreitet die Ladeprüfung und
  braucht einen neuen Port, Schemawechsel oder eine andere Sicht. Der schmale Diagnosebeleg bleibt lieferbar.
- `in-progress` → `open`: Eine nicht ersetzbare Messgrundlage oder die Reproduzierbarkeit der
  PostgreSQL-Umgebung fehlt. Rückführung nennt den konkreten Träger.

## 5. Closure-Trigger

Der geprüfte Katalog-Beleg und die Gegenproben liegen auf dem gemeinsamen Stand. Der korrigierte oder
begründet unveränderte Aufrufpfad ist festgehalten. §7 enthält den Lerneintrag.

## 6. Risiken und offene Punkte

- Ein vermeintlicher Roundtrip gehört zur Metadaten- oder Modellprüfung außerhalb der Messgrenze.
  **Ausgang:** entfallen. Der Zählfall beobachtet die ausgeführte Historienabfrage im warmen Ladepfad.
- Ein vorgezogener Zugriff ändert die Fehlerpräzedenz, oder der Betriebsvorteil ist im gewählten
  Profil nicht messbar. **Ausgang:** weiter offen für den Betriebsvorteil. Fehlerreihenfolge und SQL-Einsparung sind
  belegt.

## 7. Closure-Notiz

- **Was hat funktioniert.** Der produktive PostgreSQL-Pfad liest die Historie für zwei Signaturen
  derselben Version einmal pro Ladeaufruf. Der unabhängige Nachweis hält die getrennte Prüfung beider
  Signaturen, Fehlerreihenfolge, Mandantenbindung und die Sichtgrenze je Aufruf.
  [Messbericht](../../adr/belege/0023/messbericht-slice-276.md) ·
  [Verifikation](../../../reviews/2026-12-09-slice-276-verifikation.md).
- **Was ging anders als geplant.** Die drei beobachteten Ladezeit-Mediane sind im Kandidaten geringer.
  Der Vergleich der getrennt erzeugten Bestände begrenzt diese Aussage auf die Messreihe.
- **Steering-Loop-Eintrag.** Bei der Bündelung von Lesezugriffen hält ein Zählfall die Abfrage im
  produktiven Adapterpfad. Die Herkunft der SQL-Anzahl und die Herkunft der Ladezeit bleiben prüfbar.
- **Beobachtungs-Register.** `BEO-ALL/aussage-ueber-den-messumfang-hinaus`.
- **Folge-Slices.** Die übrige Schreibzeit aus `slice-274` bleibt ein eigener Messgegenstand.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** `*` (Default `ALL` in `harness/conventions.md`). Der bestehende
Katalog- und Messpfad trägt die Änderung.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/aussage-ueber-den-messumfang-hinaus`,
`BEO-ALL/messung-unter-fremdlast`, `BEO-ALL/beleg-und-gelaufener-stand-getrennt` binden die Messung.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF.
