# Verifikation von slice-827 am Stand 917dbc8bc — 2027-01-01

**Review-Art:** Unabhängige Verifikation von DoD, Spezifikation und Plan gegen Diff vor der Closure.

**Gegenstand:** `a819cbe46..917dbc8bc` auf dem Zweig `slice-827`. Der Nachfolger `14f36c4ba` ergänzt allein den
Review-Bericht um die Nachschau.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan, Plan- und Spec-Review r1 und r2, Code-Review mit Nachschau von slice-827; Mutationsprotokolle des Implementers
- [LH-FA-16](../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom),
  [LH-FA-17](../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)
- `SPEC-1015`, `SPEC-062`, `SPEC-107`, `SPEC-513` Anm. 6 Satz 3, `SPEC-542` Anm. 10 Nr. 6 und Nr. 7
- `AGENTS.md` (Hard Rules)

---

## Verdikt

**Bestanden.** Die drei Liefer-Punkte sind am Stand `917dbc8bc` belegt. Kein Befund blockiert. Offen sind allein die
Läufe und Einträge der Closure.

| DoD | Verdikt | Beleg |
|---|---|---|
| Bereitstellen | bestätigt | Eigene Ablage mit `make vorabversion`, Inhalt unabhängig vom Ablageprüfer gelesen; V-1 bis V-9 und V-14 bis V-19 `PASS`; Mutationen unten |
| Unabhängiger Verbraucher | bestätigt | Vollständige Probe: V-10 bis V-13 mit allen sechs Gegenproben `PASS`, Exit 0 |
| Anleitung | bestätigt | Jede verlangte Angabe steht im Abschnitt „Lokale Vorabversion“; beide Beispiele wörtlich übernommen und übersetzt |
| Plan- und Spec-Review | bestätigt | Berichte r1 und r2 liegen vor, r2 ohne blockierenden Befund |
| Mutationen aus §3 | bestätigt | Protokolle des Implementers zu jeder Mutation der Tabelle gelesen, jede rot in ihrer Zelle; sieben selbst gefahren |
| Bestand | bestätigt | Ohne die Eigenschaft ist die neue Bedingung falsch, die Publikation `vertrag` also unverändert; der Gate-Lauf des Implementers fährt ihre Tasks und die Verbraucher des Testkits |
| `harness/README.md` im selben Commit | bestätigt | `3fe1c7d25` ändert beide Dateien |
| `make stempel-check` | bestätigt | Selbst gefahren an `14f36c4ba`: Exit 0, keine Integrations- oder Generator-Einheit genannt |
| E2E-Auslöser | offen, Closure | siehe „Geschuldete Läufe“ |
| `make gates` | bestätigt | Protokoll des Implementers und Gate-Nachweis an `8e240391b`; danach ändern sich fünf Stempel und der Review-Bericht. Nicht neu gefahren |
| Review | bestätigt | F-1 bis F-3 und F-5 behoben, F-4 als Grenze beschrieben; Nachschau gibt frei |
| Closure-Notiz, Register, Risiken, Paarungen | offen | Closure und Wellen-Closure |

**Einstufung nach `harness/conventions.md`:**

- **Bereitstellen, V-5 bis V-7: korrektheitskritisch.** Geschützt ist, dass eine Version genau den Inhalt ihres Commits
  trägt und sich nie ändert. Verletzt prüft ein Verbraucher gegen einen Stand, den es nicht gibt, und gibt ihn frei.
  Deshalb sind alle drei selbst durch Mutation belegt.
- **Bereitstellen, übrige Zellen: unkritisch.** Ein fehlendes Modul, eine falsche Kante oder Lizenzangabe fällt beim
  Auflösen auf oder betrifft eine Angabe. Kein Release und keine Berechtigung hängt daran (`SPEC-1015` Nr. 1).
- **Unabhängiger Verbraucher: korrektheitskritisch allein in V-13.** Stammt ein JAR nicht aus der Ablage, belegt die
  Probe nichts. Die Gegenproben mit leerer Ablage sind rot.
- **Anleitung: unkritisch.** Ein Fehler darin zeigt sich beim ersten Build des Verbrauchers.

**Abgrenzung.** Keine Zeile der DoD sagt etwas zu, was §1 ausschließt. Das BOM der Vorabversion ist nicht das des
Release; `SPEC-1015` Nr. 1 nimmt `SPEC-060` zum vollständigen BOM ausdrücklich aus.

## Eigene Ablage

`make vorabversion` mit `VORABVERSION_ABLAGE` und leerem `HOME`: Exit 0, Version `0.0.0-dev.14987.g917dbc8bca48`; die
Commitzahl stimmt mit `git rev-list --count` überein. Unter `HOME` entstand nichts, in der Ablage blieb kein
Zwischenverzeichnis.

| Gegenstand | Ergebnis |
|---|---|
| Modulmenge | elf Module und `blf-bom`, wie im Plan; `blf-model-tests` fehlt; dreizehn Module der Matrix als ohne Hauptquelle genannt |
| BOM | elf Einträge, je JAR einer, alle mit derselben Version; Lizenztext als Kommentar vor dem Wurzelelement |
| POM | drei gelesen (`blf-bom`, `blf-policy`, `blf-testing`): Koordinaten, MIT, Adresse in `url` und `scm/url`, jede Abhängigkeit mit Version; `0-vertrag` kommt in keiner Datei vor |
| Gradle-Metadaten | je Modul Varianten für Übersetzen, Laufzeit und Quellen |
| Quellen-JAR | Dateimenge je Modul gleich den versionierten Hauptquellen |
| Lizenz und Versionsangabe | in jedem JAR gleich `LICENSE`, auch im Quellen-JAR; `part=BLF` und die abgelegte Version |
| Lokale Pfade, persönliche Angaben | keine; die einzige E-Mail-Adresse ist ein Beispielwert unter `example.org` in `blf-testing` |
| Überzählige Dateien im JAR | keine außer Klassen, versionierten Ressourcen, Lizenz und Versionsangabe |

**Anleitung nachgespielt.** Die Blöcke aus `docs/developer/bauen-und-testen.md` wurden maschinell übernommen, die Ablage
lag unter der Vorgabe eines gestellten Benutzers.

- Gradle: übersetzt und startet ein Programm mit `blf-policy` und dem Persistenzadapter, das Testkit läuft mit drei
  bestandenen Fällen und erkennt die verletzende Umsetzung. Exit 0. `blf-api` kam aus der Ablage.
- Maven: Auflösen und Übersetzen, Exit 0.

## Mutationen

Je Mutation ein eigener Commit in einer Wegwerfkopie, Lauf `vorabversion-probe.sh ablage`.

| Mutation | Rot |
|---|---|
| V-5: beide persönlichen Ignore-Quellen beachtet (`--exclude-standard`) | V-5 für `core.excludesFile` und V-5 für `.git/info/exclude`, je Exit 0 und abgelegt; die übrigen Fälle grün |
| V-6: vorhandene Version entfernt und neu geschrieben | V-6, ohne Meldung und Dateien geändert |
| V-7: unmittelbar in die Ablage gebaut | V-7, das Verzeichnis der Version bleibt liegen |
| V-1: Prüfung gegen die Matrix entfernt | V-1 „ohne Zeile in der Matrix“, Exit 0 und abgelegt |
| V-3: BOM-Eintrag von `blf-catalog` fehlt | V-3 |
| V-8: andere Lizenzadresse | V-8 |
| V-9: Versionsangabe fehlt | V-9 |
| V-10 bis V-13 | Gegenproben der Probe, jede scheitert aus dem genannten Grund |

V-5 und V-6, V-1 und V-3 sowie V-8 und V-9 liefen je in einem Lauf; ihre Zellen überschneiden sich nicht.

**Vollständige Probe ohne Mutation:** `vorabversion-probe.sh` mit Verbrauchern an `917dbc8bc`, Exit 0, „jede Zelle
PASS“. Es ist das Skript, das `make vorabversion-probe` ohne weitere Angaben ruft. Maven begann ohne Cache und lud seine
Plugins. Ein erster Versuch scheiterte an V-7, weil die Platte voll war; er zählt nicht.

## Geschuldete Läufe der Closure

- **Integration (`SPEC-542` Anm. 10 Nr. 6 a)):** kein Lauf. Alle Stempel passen zum Endstand.
- **E2E (Nr. 6 b), Nr. 7):** geschuldet. `build-logic/` und `build.gradle.kts` gehören zum Rahmen nach `SPEC-513`
  Anm. 6 Satz 3. Die Closure fährt `make e2e-embedded` und `make keycloak-e2e-embedded` je einmal nacheinander über den
  Budget-Runner, nach dem letzten Einbeziehen von `main` und vor dem Merge.
- **Vorabtest:** keiner. Der Diff ändert weder Start noch Verdrahtung der Komposition; eine Anrechnung entfällt damit.
- Bringt das Einbeziehen von `main` Änderungen an Modulen mit, sind `make gates` und `make stempel-check` neu fällig.

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | INFO | Ein Teil der Mutationen lief an `a046200bf`, nicht am Endstand: V-2, V-4, V-14 bis V-18, `blf-model-tests` abgelegt (V-1), überzähliger BOM-Eintrag (V-3), fehlende Projektkante (V-8), gekürzte Historie (V-5). Das Plugin ist seitdem unverändert; in `vorabversion.sh` änderte sich die Prüfung des Stands, in der Probe V-5 und der Nachfolger mit gestelltem Modul. Die Belege tragen; §7 nennt beide Stände. | DoD „Mutationen aus §3“ | Plan §2 | nein | Beleg an früherem Stand |

## Plan gegen Code

Jede Zeile der Datei-Tabelle aus §3 hat ihre Änderung im Diff, und der Diff enthält darüber hinaus allein Roadmap,
Plan, Berichte und Stempel. Keine Abweichung.
