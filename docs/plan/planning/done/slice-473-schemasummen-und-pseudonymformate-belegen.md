# Slice slice-473: Schemasummen und Pseudonymformate belegen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-011-testabdeckung](../wave-011-testabdeckung.md).

**Bezug:** [LH-FA-07](../../../../spec/lastenheft.md#lh-fa-07--schemaversionierung-und-kompatibilitätsvergleich)
(Snapshot-Version), [LH-FA-33](../../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)
(Form), [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen) (Schemaableitung),
[ADR-0070](../../adr/0070-eingecheckte-stempel-je-pruefeinheit.md),
[ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md),
[ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md) und
[ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md).

**Berührte Spec-Stellen:** `SPEC-259` · `SPEC-255` Nr. 2 · `SPEC-256` Nr. 6 und 9 · `SPEC-263` · `SPEC-254` ·
`SPEC-235` Nr. 3 · `SPEC-236` Nr. 3 · `SPEC-243` · `SPEC-542` Anm. 10 Nr. 6 und 7 · `SPEC-545` Anm. 12.

**Verantwortlich:** Codex (Zweig `slice-473`).

**Autor:** Codex (Planner). **Datum:** 2026-12-16.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die bereits anerkannten Unit-Belege für Snapshot-Version und Schemadigest erhalten die direkte
Matrixbindung zu `SPEC-259`. Zwei reguläre Unit-Fälle belegen die abgeleiteten Pseudonym-Spalten und die
längste reguläre `D1`-Form für `SPEC-263`.

Der Quelltextdiff umfasst Fall-KDoc, Testorakel und eine begrenzte Fixture-Anpassung. Die Schemaprobe prüft die
erzeugte neutrale Schemadatei. Eine separate Messung im installierten PostgreSQL-Katalog hat ihren eigenen
nativen Träger. Die Formprobe beobachtet den regulären `D1`-Erzeuger. Die tatsächliche `T1`-Token-Erzeugung
mit Zufallsport bleibt bei `SPEC-245`. Die vorhandenen Format- und Versionsorakel gelten in ihrem belegten
Ausschnitt. Die direkte Zuordnung von `SPEC-259` ergänzt den schon in Welle 011 §3 verankerten Beleg.

## 2. Definition of Done

- [x] Die bestehende Snapshot-Methode prüft `sha256:` und die vollständigen 64 Hexziffern aus SHA-256 über
      unabhängig festgehaltene kanonische Bytes ohne Versionsfeld. Die bestehende Schemamethode berechnet
      SHA-256 über alle tatsächlich ausgegebenen Dateibytes und vergleicht den vollständigen Digest.
      Beide Fall-Tags tragen die jeweilige Hälfte von `SPEC-259` in der Matrix.
- [x] Die regulär erzeugte Schemadatei führt beide pseudonymisierten Objektattribute als `text` ohne
      `max_length`, obwohl ihre Eingabedefinitionen eine Längengrenze haben. Die konkrete Formtabelle zu
      `test.secret` führt `form` als Pflichtspalte `text` mit `max_length: 128`. Der Formfall erzeugt
      zu einer zulässigen Schlüsselkennung mit 64 Zeichen den vollständigen erwarteten `D1`-Wert.
      Er misst 111 Zeichen insgesamt und 43 ungepolsterte Zeichen für den MAC-Anteil.
- [x] `make test` belegt die vier vorgesehenen Methoden auf JDK 21 und 25. `make spec-abdeckung` erzeugt
      für `SPEC-259` und `SPEC-263` die direkten Unit-Zuordnungen mit `PASS`. Das Protokoll und der Abgleich
      der veröffentlichten Ausgangsmatrix belegen beide Abgänge aus *Ohne Nachweis* und 0 Befunde.
      `make coverage-check` belegt den laufenden Modulzustand.
- [x] Nach `make contract-test` erneuert `make integration-test-blf-persistence-postgresql` die Bindung der
      Generator- und Integrationsprüfung. Der Unit-Diff verändert den Eingang der Einheit
      `integration-blf-persistence-postgresql-jdk21`. Die erneut erzeugte Matrix führt für sie `Einheit PASS`
      mit dem echten Stempel. `make stempel-check` und `make gates` sind am Lieferstand belegt. Weitere
      fehlende oder ungültige Einheiten folgen `make integration-test` nach bestehender Bindung. §7 belegt
      den Auslöserabgleich für E2E nach `SPEC-542` Anm. 10 Nr. 7.
- [x] Reviewer und Verifier prüfen in getrennten Kontexten. §7 verankert ihre Berichte in `docs/reviews/`,
      den Lerneintrag, die Registersichtung und je Risiko einen belegten Ausgang.
- [x] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `blf/core/blf-catalog/src/test/` · `snapshot/SnapshotFormTest.kt` | update | Bestehendes Versionsorakel mit `SPEC-259` direkt zuordnen. |
| `blf/adapters/driven/blf-persistence-postgresql/src/test/` · `PostgresSchemaTest.kt` | update | Bestehendes Dateidigestorakel mit `SPEC-259` zuordnen. Regulären Fall für Objektspalten und Formspalte für `SPEC-263` ergänzen. |
| `blf/core/blf-security/src/test/` · `pseudonym/PseudonymEqualityFormsTest.kt` | update | `D1`-Form mit gültiger maximal langer Kennung vollständig prüfen. Testfixture gibt den dazu gewählten Schlüssel aus. |
| `harness/README.md` §Sensors und `harness/sensors/test.md` | update | Die Bindung von `make test` nennt die tatsächlich ergänzten Schema- und Formprüfungen im selben Commit. |
| `docs/developer/spec-abdeckung.md`, `stempel/` | erzeugt | Matrix nach erneuter nativer Bindung und echte Unit- sowie Integrationsstempel. |
| Wellenplan, Roadmap, `docs/reviews/` und Beobachtungs-Register | ergänzen | Folge, Messstand, getrennte Berichte und fällige Evidence verankern. |

### Bestandsabgleich vor der Zuordnung

Der Vorablauf verwendet den veröffentlichten Anspruch von Slice 472 `bb0563d7a` mit 500 Positionen im
Block *Ohne Nachweis*. Beide Schlüssel sind darin offen. Der Anspruch von Slice 473 gleicht den Bestand
nach der veröffentlichten Closure von Slice 472 ab. Deren technische Matrix weist 498 offene Positionen
nach. Der dokumentierte veröffentlichte Ausgang und seine tatsächliche Differenz sind für den Lieferlauf
maßgeblich.

| Datei | Fallannotationen | Kennungs-Tags | Erwartete zusätzliche Fallzuordnung |
|---|---:|---:|---|
| `SnapshotFormTest.kt` | 11 | 11 | `SPEC-259` an der bestehenden Methode zur Snapshot-Versionskennung. |
| `PostgresSchemaTest.kt` | 8 | 10 | `SPEC-259` am bestehenden Digestfall, `SPEC-263` am neuen Fall zu Objekt- und Formspalten. |
| `PseudonymEqualityFormsTest.kt` | 7 | 12 | `SPEC-263` am neuen Fall zur längsten regulären `D1`-Form. |

```bash
git ls-files -- '**/SnapshotFormTest.kt' '**/PostgresSchemaTest.kt' '**/PseudonymEqualityFormsTest.kt' |
while IFS= read -r pfad; do
    printf '%s\n' "$pfad"
    { rg '^\s*@(Test|TestFactory|ParameterizedTest)(\b|\()' "$pfad" || true; } | wc -l
    { rg '@spec\s+(SPEC|LH)-' "$pfad" || true; } | wc -l
done
```

### Satz- und Zustandsmatrix

| Festlegung / Satz | Orakel | Tragender Pfad oder Grenze |
|---|---|---|
| `SPEC-259` · Versionskennung des Snapshots | Der aus registrierten Typen erzeugte Golden-Snapshot liefert `sha256:` plus die 64 Hexziffern des SHA-256 über die unabhängigen kanonischen Bytes. Eine ausgetauschte Angabe von `version` ändert die errechnete Version nicht. | Vorhandener `SnapshotFormTest`, heute auf beiden JDKs belegt. Die benachbarte Golden-Formprüfung trägt die exakte kanonische Darstellung ohne Versionsfeld. |
| `SPEC-259` · Digest der Schemadatei | SHA-256 über die vollständigen ausgegebenen Dateibytes und Vergleich von Präfix plus Hexform. Kanonische Bytes und ihr Digest stimmen bei umgeordneter Eingabe überein. | Vorhandener `PostgresSchemaTest`. Welle 011 §3 nennt bereits beide anerkannten Unit-Orakel. |
| `SPEC-263` · gespeicherte Schemaform | Der erzeugte Block zu `obj_test` enthält `a_secret` und `a_token` als `text` ohne `max_length`. Die benannte Formtabelle `pfm_bb082f6f37798bb2` für `test.secret` führt `form` als erforderlichen Text mit `max_length: 128`. | Ausgabe der echten Schemaableitung. Der erwartete Tabellenname folgt unabhängig aus der Kennung `test.secret`. Installierte Datenbankspalten sind ein eigener nativer Träger. |
| `SPEC-263` · größte reguläre `D1`-Form | Ein gültiger aktiver MAC-Schlüssel mit 64-Zeichen-Kennung liefert aus synthetischem Klartext den vollständigen erwarteten Formwert. Länge 111, MAC-Anteil 43 ohne Auffüllzeichen. | Echter Generator und unabhängig gebildeter erwarteter Formwert. Die `T1`-Token-Erzeugung gehört zu `SPEC-245`. |

### Vorabmessung und Verifikation

Der Vorablauf auf `bb0563d7a` mit `versuchsquellen.diff` endete am 16.12.2026 um 15:31:04 MEZ mit Exit 0.
Je JDK bestanden elf Fälle in `SnapshotFormTest`, neun in `PostgresSchemaTest` und acht in
`PseudonymEqualityFormsTest`. Die sechs XML zeigen keine Auslassungen oder Fehler. Der Matrixabgleich
dieser Vorabbasis ergibt 500 → 498 und genau die Abgänge `SPEC-259` und `SPEC-263` ohne Zugänge und
Formbefunde. Nachweise liegen im Belegordner `matrix-schemaformen-entwurf` in `unit-exits.tsv`,
`unit.log`, `matrix-abgaenge.txt` und den JUnit-Suiten. Die Lieferung wiederholt den Abgleich nach Slice 472.

In `matrix.md` meldet die Vorabmessung `integration-blf-persistence-postgresql-jdk21` bei abweichendem
Eingangshash als `nicht bewertet`. Die Integrationsstempel für Archiv und Keycloak stehen als `Einheit PASS`.
Auf dem abgeglichenen Technikstand folgen nach dem Unit-Lauf `make contract-test` und
`make integration-test-blf-persistence-postgresql` für Generator- und Integrationseinheit. Danach
belegen `make stempel-check` und eine erneute `make spec-abdeckung` den echten Stempel und `Einheit PASS`
auch für die Persistenzeinheit.
Der Vorablauf bestätigte 558 Vertrags- und 143 native PostgreSQL-Fälle. Das Integrationstarget
endete um 15:35:15 MEZ mit Exit 0. Der Generator trägt einen gültigen Stempel (uebernommen).
Die Matrix meldet die Persistenzeinheit wieder als `Einheit PASS`.

Review prüft die Vollständigkeit des Digestvergleichs und die Satzgrenzen von Schemadatei, `D1` und
nativer DDL-Wirkung. Der Verifier kann in einer getrennten Prüfkopie gezielt einen falschen Digest,
eine falsche Spaltenlänge oder einen falschen Formwert erwarten. §7 nennt je tatsächlich gefahrener
Gegenprobe Soll, Ausgang, JDK und Stand. Der geplante Diff ändert Unit-Quellen, Harness-Markdown und
Messbelege. Dieser Pfadumfang löst kein E2E nach `SPEC-542` Anm. 10 Nr. 7 aus. Der erneute Adapterlauf
belegt die native Stempelbindung am abgeglichenen Stand. Das Unit-Orakel bleibt die Aussage zur Schemadatei.

## 4. Trigger

**Start** (`next` → `in-progress`):
[Slice 472](../done/slice-472-eingabebytegrenze-und-neuberechnungs-lease-belegen.md) liegt auf
veröffentlichtem `main` in `done/`. §3 verankert die kombinierte grüne Vorabmessung mit tatsächlichen
Unit-Quittungen beider JDKs und dem Abgleich der beiden beabsichtigten Matrixschlüssel. Die gemeinsame
Datei `PostgresSchemaTest.kt` ist frei. Der Anspruch prüft dafür die Arbeitskopien und die Pfade aus
[Slice 350](../open/slice-350-ausgang-policy-daten-und-mandanten-der-postgresql-persistenz-abdecken.md).
Der Pfadabgleich umfasst außerdem Matrix und gemeinsam erzeugte Stempel.

**Rückführungen**

- `in-progress` → `next`, falls eine Matrixzuordnung einen Produktumbau oder einen separaten Träger erfordert.
- `in-progress` → `open`, falls die kombinierte Messung oder der freie Schreibpfad entfallen.

## 5. Closure-Trigger

Die vollständigen Unit-Orakel sind auf dem zusammengeführten Stand mit echten Berichten beider JDKs,
Fallliste und Matrix bestätigt. Die erneut gebundene Generator- und Integrationseinheit trägt ihren
gültigen Stempel im Matrixbericht. Vollgate und der Diffabgleich zum E2E-Auslöser liegen vor.
§7 verankert die getrennten Rollenberichte, den Lerneintrag, die Registersichtung und die belegten
Risikoausgänge.

## 6. Risiken und offene Punkte

- Die Zuordnung von `SPEC-259` wird als neuer Fachnachweis gezählt. Der Matrixabgleich verankert die direkte
  Fallbindung an die vorhandenen und bereits anerkannten Orakel. **Ausgang** · bei Closure eintragen.
- Die Prüfaussage vermischt die abgeleitete neutrale Datei und die installierte Spalte oder beansprucht
  `T1`-Erzeugung. Review und Verifier verwenden die getrennten Orakel aus §3. **Ausgang** · bei Closure eintragen.
- Slice 350 berührt die gemeinsame Testdatei oder der Unit-Diff verändert den Eingang eines nativen Stempels.
  Der Anspruch prüft die Schreibpfade, die Verifikation die echten Stempel. **Ausgang** · bei Closure eintragen.

## 7. Closure-Notiz

**Lieferung.** Zwei vorhandene Digestorakel erhalten die direkte Matrixbindung zu `SPEC-259`. Die
Snapshot-Prüfung berechnet die Kennung aus den unabhängig festgehaltenen kanonischen Bytes. Die
Schema-Prüfung berechnet SHA-256 über die tatsächlich ausgegebenen Dateibytes. Beide vergleichen
`sha256:` und die vollständigen 64 Hexziffern. Welle 011 §3 nennt diese Fachbelege bereits.

Für `SPEC-263` vergleicht der Schema-Unit-Test in der ausgegebenen neutralen Datei die Textspalten
`a_secret` und `a_token` ohne `max_length`. Die Formtabelle für `test.secret` führt `form` als
Pflichtspalte `text` mit `max_length: 128`. Der Formtest vergleicht mit einer gültigen Schlüsselkennung
von 64 Zeichen den vollständigen synthetischen `D1`-Wert, 111 Zeichen insgesamt und 43 Zeichen im
MAC-Anteil ohne Auffüllzeichen. Die erneuerte native Einheit belegt ihre bestehende Generator- und
Integrationsbindung. Physische Katalogspalten und tatsächliche `T1`-Token-Erzeugung haben eigene Träger.

**Unit- und Vertragslauf.** Veröffentlichter Anspruch `0e938b8fa`. Auf Quellstand
`ef5bb0a9c1e63507f902012b183c88da894cfe9d` endete `make coverage-check spec-abdeckung` am 16.12.2026
um 15:38:58 MEZ mit Exit 0 (`technik-laeufe.tsv`). Die sechs JUnit-Sätze zeigen je JDK 21 und 25
elf bestandene Fälle in `SnapshotFormTest`, neun in `PostgresSchemaTest` und acht in
`PseudonymEqualityFormsTest`, jeweils ohne Auslassungen oder Fehler. Die Kopien tragen die Namen
`technik-{test,testJdk25}-{SnapshotFormTest,PostgresSchemaTest,PseudonymEqualityFormsTest}.xml`.
`make contract-test` meldete um 15:39:18 MEZ Exit 0 und 558 PASS aus gültig übernommenen Berichten
(`technik-vertrag.log`).

Der Unit-Lauf belegt 1.296/1.350 Zeilen für `blf-catalog`, 2.166/3.230 für
`blf-persistence-postgresql` und 993/1.017 für `blf-security`. Ihre Untergrenzen liegen bei 95 %, 65 %
und 95 %. Die vorläufige Matrix enthält 2.361 Fälle mit Kennung, 496 Festlegungen ohne Nachweis und
0 Befunde (`technik-matrix-vor-integration.md`). Der geänderte Eingang der PostgreSQL-Einheit wurde
zunächst als `nicht bewertet` geführt. Die Integration und der erneute Matrixlauf binden die
endgültige Zuordnung an den aktuellen Stempel.

**Native Bindung und Matrix.** `make integration-test-blf-persistence-postgresql` endete auf
`ef5bb0a9c` um 15:41:13 MEZ mit Exit 0. `technik-integration.log` belegt die Übernahme des gültigen
Generatorstempels `ddl-blf-persistence-postgresql`. Die PostgreSQL-Einheit lief neu. Die 30 Suiten in
`technik-native-junit/` ergeben 143 bestandene Fälle ohne Auslassungen oder Fehler. Der beobachtete
Stempel `integration-blf-persistence-postgresql-jdk21` trägt den Eingangshash
`7dc006ded3002bde0bffff6b76d736b952551b5a8b30294799427c397394eb92`.

`make spec-abdeckung` endete danach auf demselben Quellstand um 15:41:37 MEZ mit Exit 0. Die Matrix
meldet 2.361 Fälle mit Kennung, 496 offene Festlegungen und 0 Befunde. Sie führt die PostgreSQL-Einheit
mit `Einheit PASS`. Genau `SPEC-259` und `SPEC-263` verlassen den offenen Block von 498 auf 496.
Die Zugangsliste ist leer. Die Fallliste führt die bestehenden Digestmethoden und die beiden
Form-Orakel als bestandene Unit-Zuordnungen. Der technische Kandidat
`8da16bea6` übernimmt
die erzeugte Matrix, beobachtete Unit- und Integrationsstempel sowie die präzisierten Doku-Bindungen.

### Prüfbelege

- [Review](../../../reviews/2026-12-16-slice-473-abschluss-review.md)
  · auf `8da16bea6` freigegeben, drei LOW geschlossen.
- [Unabhängige Verifikation](../../../reviews/2026-12-16-slice-473-abschluss-verifikation.md)
  · technische DoD auf `8da16bea6` bestätigt.
- `make gates` · `8da16bea6`, 15:46:53 MEZ, Exit 0 (`technik-gates.tsv`).
  Stempel-Selbstprobe sowie Integrations- und Generatornachweise gültig.
- E2E-Auslöser · Der Diff vom Anspruch zum Technikstand betrifft Unit-Tests, Markdown und echte Prüfbelege.
  Dieser Umfang löst keine Pflichtläufe nach `SPEC-542` Anm. 10 Nr. 7 aus.
- Lieferstand und Gate-Prüfmarker · Pre-Push prüft Gate-Marker und Inhalts-Hash am finalen Liefercommit.

### Gegenproben

Die getrennte Prüfkopie verwendet `8da16bea6`. Die Varianten ändern je einen
erwarteten Vergleichswert im Testquellsatz.
`make test` endete um 15:47:00 MEZ mit dem erwarteten Exit 2 (`orakel-exits.tsv`).
Je JDK bestanden alle 28 regulären Fälle. Drei Gegenproben trafen die erwartete Assertion.
Die Belege liegen in `orakel-unit.log` und den JUnit-Sätzen für `test` und `testJdk25`.

| Orakel | Abweichende Erwartung | Beobachtung auf JDK 21 und 25 |
|---|---|---|
| `SnapshotFormTest` | Feste Versionskennung endet mit Hexziffer `8`. | Die tatsächliche Versionskennung endet mit Hexziffer `9`. |
| `PostgresSchemaTest` | Die deklarierte Formspalte hat `max_length: 127`. | Der ausgegebene Schemaabschnitt führt `max_length: 128`. |
| `PseudonymEqualityFormsTest` | Der vollständige Formwert hat 110 Zeichen. | Die tatsächliche reguläre Form hat 111 Zeichen. |

### Risikoausgänge zu §6

- **Direkte Bindung und vorhandene Digestbelege · entfallen.** `SPEC-259` bindet
  zwei vorhandene Orakel in der erzeugten Matrix.
  Die fachlichen Digest-Orakel bestanden bereits vor ihrer direkten Zuordnung.
- **Reichweite von Schemadatei und Formprobe · entfallen.** Der Sensor nennt den
  Schema-Unit-Test als Beobachter der ausgegebenen Schemadatei.
  Die native Einheit und die Unit-Orakel tragen jeweils ihren ausgewiesenen Prüfgegenstand.
- **Gemeinsamer Schreibpfad und geänderter Stempel · eingetreten.**
  Der gültige neue PostgreSQL-Stempel ist im Lauf beobachtet und in der Matrix bestätigt.

### Steering-Loop und Beobachtungs-Register

Eine Sensorbeschreibung nennt den Test, der eine Ausgabe prüft. Die Schemaableitung erzeugt die Datei.
Der Schema-Unit-Test prüft die Spaltendeklarationen, der Formtest den vollständigen `D1`-Wert. §8 nennt
14 Evidence-Dateien der gesichteten Klasse zum Anspruchsstand. Die Wellenzeile trägt den Bezug zur
Schemaableitung. [LH-FA-34](../../../../spec/lastenheft.md#lh-fa-34--persistenzschema-aus-den-typen)

- [Sensor-LOW](../observations/BEO-ALL/kommentar-beschreibt-nicht-den-code/evidence/slice-473.md)

**Drei Paarungen.** Die Wellen-Closure prüft Anker, Folge-Slice und Register.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Default-Sub-Area `*` gemäß
[Modus-Deklaration](../../../../harness/conventions.md#modus-deklaration-pro-sub-area).
Die drei Testdateien teilen die Zusage zum kanonischen Schema und zu Pseudonymformen. Die Unit-Bindungen
stehen je Modul in `make test`.

**Vorgelagert — offene Beobachtungen sichten.**
[Tag nennt mehr als der Fall prüft](../observations/BEO-ALL/tag-nennt-mehr-als-der-fall-prueft/state.md)
ist offen (33 Evidence-Dateien bei Sichtung). Die Satzmatrix bindet jede Fallzuordnung an ihren Teilbeleg.
[Messaussage und Messumfang](../observations/BEO-ALL/aussage-ueber-den-messumfang-hinaus/state.md)
ist verkörpert (14 Evidence-Dateien auf dem Anspruchsstand). Die Grenzen zu nativer Installation und `T1` sind benannt.
Etwaige Evidence steht in §7.

**Modus Greenfield.** Für alle berührten Pfade gilt der deklarierte Default-Modus.
