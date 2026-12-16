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

- [ ] Die bestehende Snapshot-Methode prüft `sha256:` und die vollständigen 64 Hexziffern aus SHA-256 über
      unabhängig festgehaltene kanonische Bytes ohne Versionsfeld. Die bestehende Schemamethode berechnet
      SHA-256 über alle tatsächlich ausgegebenen Dateibytes und vergleicht den vollständigen Digest.
      Beide Fall-Tags tragen die jeweilige Hälfte von `SPEC-259` in der Matrix.
- [ ] Die regulär erzeugte Schemadatei führt beide pseudonymisierten Objektattribute als `text` ohne
      `max_length`, obwohl ihre Eingabedefinitionen eine Längengrenze haben. Die konkrete Formtabelle zu
      `test.secret` führt `form` als Pflichtspalte `text` mit `max_length: 128`. Der Formfall erzeugt
      zu einer zulässigen Schlüsselkennung mit 64 Zeichen den vollständigen erwarteten `D1`-Wert.
      Er misst 111 Zeichen insgesamt und 43 ungepolsterte Zeichen für den MAC-Anteil.
- [ ] `make test` belegt die vier vorgesehenen Methoden auf JDK 21 und 25. `make spec-abdeckung` erzeugt
      für `SPEC-259` und `SPEC-263` die direkten Unit-Zuordnungen mit `PASS`. Das Protokoll und der Abgleich
      der veröffentlichten Ausgangsmatrix belegen beide Abgänge aus *Ohne Nachweis* und 0 Befunde.
      `make coverage-check` belegt den laufenden Modulzustand.
- [ ] Nach `make contract-test` erneuert `make integration-test-blf-persistence-postgresql` die Bindung der
      Generator- und Integrationsprüfung. Der Unit-Diff verändert den Eingang der Einheit
      `integration-blf-persistence-postgresql-jdk21`. Die erneut erzeugte Matrix führt für sie `Einheit PASS`
      mit dem echten Stempel. `make stempel-check` und `make gates` sind am Lieferstand belegt. Weitere
      fehlende oder ungültige Einheiten folgen `make integration-test` nach bestehender Bindung. §7 belegt
      den Auslöserabgleich für E2E nach `SPEC-542` Anm. 10 Nr. 7.
- [ ] Reviewer und Verifier prüfen in getrennten Kontexten. §7 verankert ihre Berichte in `docs/reviews/`,
      den Lerneintrag, die Registersichtung und je Risiko einen belegten Ausgang.
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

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

- **Liefermessung und Matrix** · Stand, Unit-Quittungen, Fallbezug und tatsächliche Matrixdifferenz.
- **Review, Verifikation und Gates** · Berichte, Gegenproben, gültige Stempel und Diffprüfung zum E2E-Auslöser.
- **Steering-Loop-Eintrag, Registersichtung und Risikoausgänge** · bei Closure belegen.
- **Drei Paarungen** · Prüfung durch die Wellen-Closure.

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
