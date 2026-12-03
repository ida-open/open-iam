# Slice 104: Kleine Lücken — Paketnamen je Modul und Ort der Pins in AGENTS.md

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese Datei liegt (`open/`, `next/`,
`in-progress/`, `done/`); er wechselt nur durch `git mv`.

**Welle:** ohne Welle — es gibt keine Closure-Bedingung, die von der DoD verschieden ist.

**Bezug:**
[LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)
(Modulgrenzen und Dependency-Hygiene),
[LH-QA-04](../../../../spec/lastenheft.md#lh-qa-04--architekturkonformität-schichtung-und-abhängigkeitsrichtung)
(Architekturkonformität),
[ADR-0063](../../adr/0063-gepinnte-werkzeuge-und-testumgebungen.md) (gepinnte Werkzeuge),
[ADR-0017](../../adr/0017-open-iam-library-first.md) (Basispaket, Folgepflicht),
[ADR-0001](../../adr/0001-hexagonale-kotlin-module.md) (Module und Pakete).

**Berührte Spec-Stellen:** `SPEC-201` (Basispaket gleich Group-ID) · `SPEC-279` Nr. 2 a), b) und f)
(Basispaket des Moduls; Tabelle der Module mit zweiter Rolle)
— Abschnitt `specification.md` §3 und das Modulverzeichnis zu `SPEC-279`.
`AGENTS.md` §3.1 ist keine Spec-Stelle, sondern eine Hard Rule.

**Verantwortlich:** Claude Code (Maschine w2, Zweig `slice-104`)

**Autor:** Planner. **Datum:** 2026-12-02.

---

## 1. Ziel und Abgrenzung

**Ziel:** Zwei Lücken aus der Nachverifikation (`docs/plan/planning/nacharbeit-dod-2026-12-02.md`, Paket P7) haben
ihre Lieferung: die Spezifikation nennt den Paketnamen je Modul (Z-10), und `AGENTS.md` §3.1 nennt die
Build-Konfiguration als Ort der Pins (Z-77).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- **Die Anleitung zur eigenen Policy (Z-38, dritter Punkt von P7)** — fällt aus P7 heraus: Der geplante `slice-096`
  (Doku) führt sie als „017 X-1“ (Rechte der auslösenden Personen) und liefert sie; ein zweiter Träger wäre doppelter
  Anspruch auf dieselbe Datei `docs/user/autorisierung-einrichten.md`. (`slice-096` liegt auf `main` ggf. noch nicht,
  daher nur die Kennung.)
- **Umbenennen oder Verschieben von Code-Paketen** — die Spec hält fest, was der Code schon trägt
  (`io.github.pt9912.openiam.blf.api`, `...blf.model`, `...iam.domain` u. a.); weicht ein Modul ab, ist das ein
  eigener Befund und kein Teil dieser Lieferung.
- **Neue Prüfung (Gate) für Paketnamen oder für den Ort der Pins** — `make architecture-check` prüft Importe und
  Modulliste (`SPEC-076`); ein Paketnamen-Wächter wäre eine eigene Entscheidung mit ADR (AGENTS.md §3.6 gilt für
  Senkungen, nicht für Neues; hier fehlt der Anlass, die Lücke ist Doku).
- **Weitere Hard Rules in AGENTS.md** — nur der eine Satz in §3.1; Durchsetzung und Auflösungs-Trigger bleiben, wie sie
  stehen.

## 2. Definition of Done

Zwei Liefer-Punkte:

- [ ] **(1) Paketnamen je Modul (Z-10, 003 L-4):** `spec/specification.md` führt je Modul den Paketnamen als Tabelle
      (Modul → Basispaket) bei `SPEC-279` Nr. 2, geliefert als Nr. 2 f), unter einer eigenen `SPEC-<NNN>` oder dort
      als Tabelle; die
      Zeilen sind aus dem Code gelesen (z. B. `blf-api` → `io.github.pt9912.openiam.blf.api`, `blf-model` →
      `…blf.model`, `open-iam-domain` → `…iam.domain`), je Modul der Settings-Liste (`settings.gradle.kts`), das
      Quelltext hat; Module ohne Code stehen mit „kein Code“ oder fehlen mit Grund. `SPEC-201` („Basispaket gleich der
      Group-ID“) bleibt gültig und die Tabelle widerspricht ihr nicht (Basispaket des Moduls ist ein Unterpaket der
      Group-ID). Die Spec nennt keinen Slice und keine ADR.
- [ ] **(2) `AGENTS.md` §3.1 (Z-77, 038 L-1):** der erste Absatz nennt die Build-Konfiguration als vierten Ort der Pins:
      „…steht im Repo: `d-check.mk`, `tools/repo/tool-pins.txt`, die Inventare der Umgebungsprüfung und die
      Build-Konfiguration (`gradle/libs.versions.toml`, `gradle/jvm-targets.properties`,
      `gradle/wrapper/gradle-wrapper.properties`, `gradle/verification-metadata.xml`).“ Der Absatz zu
      `verification-metadata.xml` bleibt unberührt. Der Architect liest gegen (Hard Rule geändert).

Dazu, ohne zu zählen:

- [ ] `make gates` und `make docs-check` grün.
- [ ] Review durchgeführt (Reviewer-Skill), Report unter `docs/reviews/`; für Punkt (2) mit dem Architect als
      Gegenleser, kein Self-Review.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag; Z-10 und Z-77 sind damit geschlossen — der Lerneintrag nennt die
      `LH-*`-Kennung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `spec/specification.md` (`SPEC-279` Nr. 2 f), nach e)) | update | Paketname je Modul; Tabelle nach [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene); Stand aus dem Code |
| `AGENTS.md` §3.1 | update | ein Satz; Hard Rule geändert, Architect als Gegenleser |
| `docs/reviews/<datum>-slice-104-….md` | neu | Review-Report |

Test: kein Code. Der engste Sensor ist `make docs-check` (Verweise, Zeilenlänge `SPEC-286`); `make architecture-check`
läuft mit, weil `SPEC-279` berührt wird.

**Benannt statt gebaut:** ein Wächter, der Paketnamen im Code gegen die Tabelle hält — der Code folgt der Spec, die
Spec dem Code; ohne Abweichung im Bestand kein Anlass. Kommt er, ist es ein eigener Slice mit ADR. **Trigger:** Ein
Review oder eine Verifikation findet ein Modul, dessen Modulpaket oder dessen „kein Code“ nicht mehr zum Quelltext
passt, zum zweiten Mal; bis dahin hält allein das Review die Tabelle (akzeptiertes Negativ: ein einzelner Fund
wird dort korrigiert, kein Wächter dafür).

## 4. Trigger

**Start** (`next` → `in-progress`): frei — der Slice ist von allen anderen unabhängig (P7 ist laut Liste unabhängig;
er berührt keine Datei eines offenen Slice außer `spec/specification.md`, dort nur `SPEC-279`).

**Rückführungen — vorab benennen:**

- `in-progress` → `next` (zu groß): Die Tabelle zeigt, dass Module im Code von den Namen der Spec abweichen und der
  Code angepasst werden müsste — der Fund wird ein eigener Slice, dieser liefert die Tabelle des Ist-Stands.
- `in-progress` → `open` (blockiert): Der Architect lehnt den Satz in §3.1 ab oder fordert eine ADR — zurück bis zur
  Entscheidung.

## 5. Closure-Trigger

DoD vollständig, Review und Gegenlesung des Architect liegen vor, `make gates` mit Commit auf frischem Klon grün,
Closure-Notiz geschrieben. Lerneintrag: benannte Spec-Lücke geschlossen (Paketnamen), Guide geschärft (§3.1).

## 6. Risiken und offene Punkte

- Ein Modul hat mehrere Basispakete oder keines einheitlich — **Ausgang:** offen bis zum Lesen des Codes; entfällt
  mit der Tabelle oder wird ein Folge-Slice.
- Neue `SPEC-<NNN>` oder Tabelle in `SPEC-279`: Eine Änderung an der Nummerierung kann Verweise verschieben —
  **Ausgang:** entfällt, die Tabelle steht bei `SPEC-279` Nr. 2 f), keine neue Kennung.
- Beobachtung (kein Befund an der Tabelle): `blf-security` steht in Tabelle b) mit `adapter.driving`, im Quelltext
  fehlt das Paket; b) ist Zielbild, f) nennt das Modulpaket. **Ausgang:** akzeptiert; das Paket kommt mit dem Worker.

## 7. Closure-Notiz

*(wird bei Closure gefüllt)*

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Berührt ist die Default-Sub-Area `*` (`ALL`); sie ist nicht zu grob, weil nur
Dokumente berührt werden.

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen; kein Treffer für `spec/specification.md`
§Paketnamen oder `AGENTS.md` §3.1 außer den beiden Befunden der Nachverifikation (Z-10, Z-77).

Alle berührten Sub-Areas GF.
