# Slice slice-827: Module als lokale Vorabversion bereitstellen

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt — eines von `open/`, `next/`,
`in-progress/`, `done/`. Er wechselt nur durch `git mv`, siehe Baseline-Regelwerk `modul-05-planning-harness.md`
§Lifecycle als State Machine. Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei aus `open/`
oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:` Kennung oder Grund, die Liefer-Punkte der DoD bleiben
leer (§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-016-fachdomaenenunabhaengiges-blf](../wave-016-fachdomaenenunabhaengiges-blf.md).

**Bezug:** [LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) ·
[LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) ·
[LH-FA-09](../../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
·
[LH-RB-13](../../../../spec/lastenheft.md#lh-rb-13--veröffentlichung-über-cloudsmith),
[LH-RB-15](../../../../spec/lastenheft.md#lh-rb-15--lizenz-mit) ·
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md)

**Berührte Spec-Stellen:** `SPEC-1015` · `SPEC-060`, `SPEC-062`, `SPEC-064`, `SPEC-107`, `SPEC-108`, `SPEC-201`
(gelesen, nicht geändert)

**Verantwortlich:** pt9912, Zweig `slice-827`.

**Autor:** Claude (Planner). **Datum:** 2027-01-01.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice.

**Ziel:** Ein anderes Repository auf demselben Rechner baut gegen die BLF-Module eines bestimmten Commits und setzt
daraus
eine lauffähige Anwendung zusammen, ohne dass es ein Release gibt.

**Nutzen an Beispielen:** Eine Fachdomäne übersetzt ihre Typmodule und fährt ihre Fälle gegen das Testkit; eine
Anwendung
verdrahtet Kern, Policy und Persistenzadapter; ein Adapterprojekt übersetzt allein gegen `blf-api`.

**Modulliste:** alle BLF-Module mit Quellen, nach der Regel aus `SPEC-1015` Nr. 2. Heute sind das `blf-api`,
`blf-model`, `blf-rules`, `blf-engine`, `blf-process`, `blf-catalog`, `blf-security`, `blf-policy`, `blf-testing`,
`blf-persistence-postgresql` und `blf-archive-postgresql`, dazu `blf-bom`. Die Gründe:

- Eine Anwendung braucht neben `blf-api`, `blf-model` und `blf-security` zur Laufzeit Engine, Regeln, Katalog und
  Prozess, eine Umsetzung des Policy-Ports und einen Persistenzadapter. Bis auf die Ablage sind das schon alle Module.
- Eine Auswahl von Hand müsste jeder spätere Slice pflegen. Nach der Regel kommt `blf-provisioning-api` mit
  [slice-824](../in-progress/slice-824-connector-vertrag-der-provisionierungsbibliothek.md) und `blf-provisioning` mit
  [slice-541](../open/slice-541-provisionierung-als-optionale-blf-bibliothek-herausloesen.md) von selbst hinzu.
- Ein Modul ohne Quellen fehlt: Sein leeres JAR täuschte eine Funktion vor.

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- Release, Signatur, SBOM, Provenienz, `-javadoc.jar`, Veröffentlichung in einem Repository und der Inhalt des BOM im
  Release — `wave-008-release`. Die Vorabversion ist nach `SPEC-1015` kein Release-Kandidat und ersetzt keinen Nachweis
  davon.
- Zusage zur Kompatibilität zwischen zwei Vorabversionen — der Verbraucher nennt genau eine Version und wechselt sie
  selbst.
- Weitergabe auf einen anderen Rechner — dafür ist das Release da.
- IAM-Module — kein Verbraucher braucht sie heute; ihre Regel wäre dieselbe.
- Anpassung der anderen Repositorys — sie binden die Version selbst ein.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Ziel-Form: Slice — **≤ 3 Liefer-Punkte**.

### Liefer-Punkte

- [ ] **Bereitstellen:** `make vorabversion` legt alle Module nach `SPEC-1015` Nr. 2 mit BOM aus einem sauberen Commit
      als unveränderliche Version ab; die Zellen V-1 bis V-9 und V-14 bis V-19 sind
      grün, ihre Mutationen rot
      ([LH-FA-16](../../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom)).
- [ ] **Unabhängiger Verbraucher:** `make vorabversion-probe` übersetzt und startet je einen Verbraucher mit Gradle und
      Maven außerhalb dieses Checkouts allein aus der Ablage; die Zellen V-10 bis V-13 sind grün, ihre Mutationen rot
      ([LH-FA-17](../../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases)).
- [ ] **Anleitung:** `docs/developer/bauen-und-testen.md` nennt Ablegen, Einbinden mit Gradle und Maven, Wechsel und
      Entfernen einer Version, das JDK-Ziel der Module, die Kotlin-Version, mit der sie übersetzt sind, und die Grenze
      zum Release. Beide Versionen nennt sie über ihre Quelle im Build.

### Abnahme- und Closure-Pflichten

- [ ] Plan- und Spec-Review: Ein Reviewer hat diesen Plan und `SPEC-1015` gegen Lastenheft, `SPEC-060`, `SPEC-062` und
      `SPEC-201` gelesen; der Bericht liegt unter `docs/reviews/`.
- [ ] Mutationen aus §3 auf committetem Stand in einer Wegwerfkopie, je mit der Zelle, die rot wird.
- [ ] Bestand: Ohne die Eigenschaft der Vorabversion entsteht dieselbe Publikation `vertrag` wie bisher, und die
      Verbraucher des Testkits in `make test` bleiben grün.
- [ ] `harness/README.md` §Sensors führt beide Targets im selben Commit wie `repo.mk`.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine, fährt
      die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Der Diff ändert einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7: Die Closure fährt jedes E2E-Target einmal
      nacheinander auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`), kein Self-Review;
      unabhängige Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die Wellen-Closure prüft die drei Paarungen (Anker · Folge-Slice · Register).

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md` §Was ist eine Sub-Area?

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `build-logic/src/main/kotlin/openiam.vorabversion.gradle.kts` | neu | Publikation je Modul, Auswahl nach `SPEC-1015` Nr. 2, POM und JAR nach Nr. 4, Einträge des BOM; wirkt allein mit gesetzter Gradle-Eigenschaft |
| `build-logic/src/main/kotlin/openiam.vertragsverbraucher.gradle.kts` | update | keine Publikation `vertrag`, wenn die Eigenschaft gesetzt ist. Gradle 9.9.3 bricht bei zwei Publikationen mit verschiedenen Koordinaten an einem Modul ab, sobald es eine Projektkante in eine Koordinate umsetzt |
| `build.gradle.kts` | update | Plugin anwenden |
| `tools/repo/vorabversion.sh` | neu | Stand prüfen, Version bilden, Matrix lesen, in ein Zwischenverzeichnis der Ablage bauen, in einem Schritt umbenennen |
| `tools/repo/vorabversion-probe.sh` | neu | Zellen am Klon des Commits, Verbraucher mit Gradle und Maven, Gegenproben |
| `tools/repo/vorabversion/Ablagepruefer.java` | neu | hält den Inhalt der Ablage gegen Verzeichnisse und Build-Dateien des Checkouts, unabhängig von Gradle |
| `tools/repo/vorabversion/verbraucher/` | neu | ein Satz Quellen für beide Verbraucher: `anwendung`, `alle`, `testkit` |
| `tools/repo/gradle.sh` | update | Aufruf für die Publikation ohne Netz |
| `tools/repo/environment-inventory.txt` | update | `sha1sum` neu; `mv` und `realpath` nennen den Aufrufer |
| `repo.mk`, `harness/README.md`, `harness/sensors/vorabversion.md` | update, neu | `make vorabversion` und `make vorabversion-probe`, beide kein Gate |
| `docs/developer/bauen-und-testen.md` | update | Anleitung |

**Gemessen vor dem Bau:** Ein Build aus zwei Modulen mit einer Projektkante und je zwei Publikationen verschiedener
Version endet in Gradle 9.9.3 mit „Publishing is not able to resolve a dependency on a project with multiple
publications that have different coordinates“. Die Änderung an `openiam.vertragsverbraucher` bleibt deshalb nötig.

**Regel der Modulmenge:** `vorabversion.sh` liest die erste Spalte der Matrix `SPEC-107`; der Build legt daraus jedes
Projekt mit Hauptquellen ab. Ausgelassen und genannt ist jedes andere Modul der Matrix, auch eines ohne Gradle-Projekt.
Ein internes Testprojekt steht nicht in der Matrix und braucht keine Ausnahme. Ein Projekt unter `blf/` mit Hauptquellen
außerhalb der Matrix bricht den Lauf ab, statt still zu fehlen.

**Kriterien der Anforderungen:** Die Boundary- und Negative-Kriterien der beiden im Kopf zuerst genannten Anforderungen
sprechen über das Release und sein Gate; die Vorabversion ist keines (`SPEC-1015` Nr. 1). Ihr Träger ist
`wave-008-release`.

**Gelesen wurden:** `SPEC-059`, `SPEC-065`, `SPEC-542` Anm. 10 Nr. 6 und Nr. 7.

**Bau-Zellen:** Lauf ist, wo nicht anders genannt, `make vorabversion-probe`.
Die Mutationen zu V-10 bis V-13 ändern die Ablage, nicht den Code; die Probe fährt sie in jedem Lauf als Gegenprobe.

| Zelle | Träger, Fall | Erwartung | Rote Mutation |
|---|---|---|---|
| V-1 | Modulliste, Nr. 2 | abgelegt ist jedes Modul der Matrix mit Hauptquellen, ohne `blf-model-tests`; ein gestelltes neues Projekt mit Quelle kommt mit seiner Zeile der Matrix hinzu, ohne sie endet der Lauf mit Exit 1, nichts abgelegt | feste Liste; `blf-model-tests` abgelegt; Prüfung gegen die Matrix entfernt |
| V-2 | Modul ohne Hauptquellen, Nr. 2 | weder abgelegt noch im BOM | leeres JAR abgelegt |
| V-3 | BOM, Nr. 2 | genau ein Eintrag je abgelegtem JAR, alle mit derselben Version | Eintrag für ein fehlendes Modul; fehlender Eintrag |
| V-4 | Version, Nr. 3 | `0.0.0-dev.<Commitzahl>.g<zwölf Hex-Zeichen>`; die eines Nachfolgers ordnen Gradle und Maven höher ein, beide unter `0.1.0` | Kennung ohne Commitzahl; `-SNAPSHOT` |
| V-5 | geänderte, neue oder gelöschte Datei im Arbeitsbaum, auch eine, die allein `core.excludesFile` oder `.git/info/exclude` nennt; unvollständige Historie, Nr. 3 | Exit 2, nichts abgelegt | Prüfung auf Änderungen entfernt; neue Dateien übersehen; persönliche Ignore-Quellen beachtet |
| V-6 | dieselbe Version erneut, Nr. 5 | Meldung, Exit 0, jede Datei byteweise und im Zeitstempel unverändert | erneut geschrieben |
| V-7 | Abbruch beim Bauen, Nr. 5 | kein Verzeichnis der Version; der nächste Lauf gelingt | unmittelbar in die Ablage geschrieben |
| V-8 | POM, Nr. 4 | Abhängigkeiten eines Moduls mit Version, MIT-Lizenz nach `SPEC-062`, kein Verweis auf eine andere Version oder auf `0-vertrag` | transitive Projektkante fehlt; Lizenz fehlt |
| V-9 | JAR, Nr. 4 | `META-INF/LICENSE` und Versionsangabe mit der abgelegten Version | Versionsangabe fehlt |
| V-10 | Verbraucher mit Gradle in einem Verzeichnis außerhalb des Checkouts | löst über das BOM auf, übersetzt gegen jedes Modul, startet ein Programm, das eine Policy-Frage an `blf-policy` stellt und Persistenzadapter samt JDBC-Treiber lädt | ein transitives Modul aus der Ablage entfernt |
| V-11 | Verbraucher mit Maven | dasselbe Ergebnis | BOM-Eintrag entfernt |
| V-12 | Testkit, beide Verbraucher | ein Vertragsfall läuft gegen eine eigene Umsetzung und besteht; gegen eine verletzende scheitert er | Testkit ohne seine transitiven Abhängigkeiten |
| V-13 | Herkunft | beide Verbraucher nehmen `io.github.pt9912.openiam` allein aus der Ablage; weder `~/.m2` noch dieser Checkout trägt bei | Ablage leer, Version in `~/.m2` |
| V-14 | Quellen, Nr. 4 | je JAR ein `-sources.jar` mit `META-INF/LICENSE` und den Hauptquellen des Moduls | `-sources.jar` fehlt; Lizenz darin fehlt |
| V-15 | Adresse im POM, Nr. 4 | jedes POM, auch das des BOM, nennt die Adresse des Repositorys in `url` und `scm/url` | Adresse fehlt |
| V-16 | Gradle Module Metadata, Nr. 4 | an der Datei geprüft: je JAR eine `.module` mit denselben Koordinaten und einer Variante für Übersetzen und Laufzeit; das POM trägt den Verweis, mit dem Gradle sie liest. Der Verbraucher aus V-10 belegt das nicht, weil Gradle ohne die Datei das POM nimmt | Erzeugen der Metadaten abgeschaltet |
| V-17 | anderer Ort, Nr. 5 | die Version liegt allein am genannten Ort; unter der Vorgabe entsteht nichts. Der Lauf setzt `HOME` auf ein leeres Verzeichnis und fährt einmal mit und einmal ohne genannten Ort | Angabe übergangen; an beide Orte geschrieben |
| V-18 | ausgelassene Module, Nr. 2 | die Ausgabe nennt genau die Module der Matrix ohne Hauptquelle; `blf-model-tests` nennt sie nicht | Ausgabe ohne Nennung; internes Testprojekt genannt |
| V-19 | ignorierte Datei, Nr. 3 | eine nicht versionierte Datei, die `.gitignore` nennt, hält das Ablegen nicht auf | Prüfung zählt ignorierte Dateien mit |

**Grenze des Nachweises:** Die Probe braucht keine Datenbank und belegt deshalb Auflösen, Übersetzen, Laden und einen
Aufruf, nicht den Betrieb gegen PostgreSQL. Den belegen die E2E-Läufe der Referenzanwendung auf denselben Modulen. Maven
lädt beim ersten Lauf seine Plugins aus dem Netz; deshalb ist die Probe kein Gate.

**Keine ADR:** Die Bereitstellung ändert weder Schichtung noch Vertrag eines Moduls, lockert kein Gate und ist ohne
Folge
rückbaubar. Die Festlegungen stehen in `SPEC-1015`.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md` §Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Das Plan- und Spec-Review liegt vor, und seine blockierenden Befunde sind behoben.

**Start** (`next` → `in-progress`):

- In höchstens drei anderen Arbeitsbäumen wird gearbeitet.
- Der Nutzer hat Planung und Bau am 2027-01-01 freigegeben. Die Closure von [wave-004-kern](../wave-004-kern.md) ist
  keine Bedingung.

**Reihenfolge:** Der Slice wartet auf keinen anderen. Die Modulliste folgt einer Regel; 661, 541, 824 und 828 gehen
deshalb ohne Änderung hier in spätere Vorabversionen ein. 824 ändert ebenfalls
`openiam.vertragsverbraucher.gradle.kts` an einer Zeile: Wer später integriert, übernimmt `main`. Nutzen für andere
Repositorys entsteht ab der ersten Vorabversion auf `main`, deshalb geht 827 vor 541 und 828.

**Rückführungen — vorab benennen, nicht erst im Nachhinein begründen:**

- `in-progress` → `next`: Die Probe braucht für V-10 eine Komposition, die das Framework heute nicht öffentlich
  anbietet; dann geht der zweite Liefer-Punkt in einen eigenen Slice.
- `in-progress` → `open`: Ein Modul lässt sich ohne Änderung seines öffentlichen Vertrags nicht von außen verwenden.

## 5. Closure-Trigger

Die Liefer-Punkte sind belegt, `make gates` und die Läufe nach §2 sind grün, und die Closure-Notiz nennt Review,
Verifikation und Lerneintrag.

## 6. Risiken und offene Punkte

- Ein Verbraucher bleibt auf einer alten Vorabversion stehen und merkt eine Änderung spät. Die Anleitung nennt den
  Wechsel; eine Zusage zur Kompatibilität gibt es nicht. — **Ausgang:** bei der Closure.
- Jede Änderung an `build-logic/` und `repo.mk` entwertet alle Stempel; die Läufe der Closure dauern entsprechend. —
  **Ausgang:** bei der Closure.
- Eine Vorabversion gerät in einen ausgelieferten Stand. Ihre Version liegt unter jedem Release, und `SPEC-1015` Nr. 6
  schließt sie als Kandidaten aus. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

Regeln dieser Sektion: Baseline-Regelwerk `modul-06-roadmap.md` §Das Beobachtungs-Register und
`grundlagen-traceability.md` §Herkunfts-Anker für Steering-Loop-Regeln.

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`,
[harness/conventions.md](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)).

**Vorgelagert — offene Beobachtungen sichten:** beim Übergang nach `next/` gegen das
[Register](../observations/README.md).

Alle berührten Sub-Areas GF.
