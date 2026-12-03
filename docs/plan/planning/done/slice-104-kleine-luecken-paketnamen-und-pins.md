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

**Ziel:** Zwei Lücken aus der Nachverifikation (Nacharbeitsliste vom 2026-12-02, Paket P7; entfernt, Stand in
`docs/reviews/2026-12-03-nacharbeit-inventur.md`) haben ihre Lieferung: die Spezifikation nennt den
Paketnamen je Modul (Z-10), und `AGENTS.md` §3.1 nennt die Build-Konfiguration als Ort der Pins (Z-77).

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

- [x] **(1) Paketnamen je Modul (Z-10, 003 L-4):** `spec/specification.md` führt je Modul den Paketnamen als Tabelle
      (Modul → Basispaket) bei `SPEC-279` Nr. 2, geliefert als Nr. 2 f), unter einer eigenen `SPEC-<NNN>` oder dort
      als Tabelle; die
      Zeilen sind aus dem Code gelesen (z. B. `blf-api` → `io.github.pt9912.openiam.blf.api`, `blf-model` →
      `…blf.model`, `open-iam-domain` → `…iam.domain`), je Modul der Settings-Liste (`settings.gradle.kts`), das
      Quelltext hat; Module ohne Code stehen mit „kein Code“ oder fehlen mit Grund. `SPEC-201` („Basispaket gleich der
      Group-ID“) bleibt gültig und die Tabelle widerspricht ihr nicht (Basispaket des Moduls ist ein Unterpaket der
      Group-ID). Die Spec nennt keinen Slice und keine ADR.
- [x] **(2) `AGENTS.md` §3.1 (Z-77, 038 L-1):** der erste Absatz nennt die Build-Konfiguration als vierten Ort der Pins:
      „…steht im Repo: `d-check.mk`, `tools/repo/tool-pins.txt`, die Inventare der Umgebungsprüfung und die
      Build-Konfiguration (`gradle/libs.versions.toml`, `gradle/jvm-targets.properties`,
      `gradle/wrapper/gradle-wrapper.properties`, `gradle/verification-metadata.xml`).“ Der Absatz zu
      `verification-metadata.xml` bleibt unberührt. Der Architect liest gegen (Hard Rule geändert).

Dazu, ohne zu zählen:

- [x] `make gates` und `make docs-check` grün.
- [x] Review durchgeführt (Reviewer-Skill), Report unter `docs/reviews/`; für Punkt (2) mit dem Architect als
      Gegenleser, kein Self-Review.
- [x] Closure-Notiz mit Steering-Loop-Lerneintrag; Z-10 und Z-77 sind damit geschlossen — der Lerneintrag nennt die
      `LH-*`-Kennung.
- [x] Jedes Risiko aus §6 trägt einen Ausgang.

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

- Ein Modul hat mehrere Basispakete oder keines einheitlich — **Ausgang:** entfallen; der Review las jede
  `package`-Zeile unter `src/main`: ein Modulpaket je Modul, keines uneinheitlich (die Annahme trat nicht ein).
- Neue `SPEC-<NNN>` oder Tabelle in `SPEC-279`: Eine Änderung an der Nummerierung kann Verweise verschieben —
  **Ausgang:** entfallen, die Tabelle steht bei `SPEC-279` Nr. 2 f), keine neue Kennung.
- Beobachtung (kein Befund an der Tabelle): `blf-security` steht in Tabelle b) mit `adapter.driving`, im Quelltext
  fehlt das Paket; b) ist Zielbild, f) nennt das Modulpaket. **Ausgang:** akzeptiert; das Paket kommt mit dem Worker.
- Der Wächter für Paketnamen bleibt ungebaut (§3, benannt statt gebaut) — **Ausgang:** weiter offen; Trigger: ein
  Review oder eine Verifikation findet zum zweiten Mal ein Modul, dessen Modulpaket oder dessen „kein Code“ nicht
  mehr zum Quelltext passt. Bis dahin hält das Review die Tabelle.

## 7. Closure-Notiz

- **Was hat funktioniert:** `SPEC-279` Nr. 2 f) führt je Modul das Modulpaket (16 Module mit Code, 28 Zeilen „kein
  Code“, zusammen die 44 Module der Settings-Liste); Review und Verifikation lasen die Tabelle gegen den Quelltext, alle
  Zeilen stimmen. `AGENTS.md` §3.1 nennt die Build-Konfiguration als vierten Ort der Pins, mit vier Dateien
  (`gradle/jvm-targets.properties` kam mit `1fcd4dea` zu den drei der ersten Fassung; alle vier existieren und tragen
  Pins). Der Architect (w1) las `AGENTS.md` gegen: stimmig; die Einarbeitung der Spezifikation las er ohne Befund.
- **Was ging anders als geplant:** Die Spezifikation brauchte eine Einarbeitung (`b2035eaa`, siehe die zwei MEDIUM);
  `AGENTS.md` wurde in zwei Commits geliefert (`0f8a5d85`, `1fcd4dea`). Der Plan nannte Nr. 2 a) als Ort, geliefert ist
  Nr. 2 f) (Review INFO-1).
- **Berichte:** [Review](../../../reviews/2026-12-03-slice-104.md) (w3; 0 HIGH, 2 MEDIUM, 0 LOW, 2 INFO),
  [Verifikation](../../../reviews/2026-12-03-slice-104-verifikation.md) (w1; 0 HIGH, 0 MEDIUM, 0 LOW, 3 INFO).
- **Review-Funde und ihre Behebung (`b2035eaa`):**
  - MEDIUM „Basispaket“ trug zwei Bedeutungen (`SPEC-201`: das Paket der Group-ID; Nr. 2 a): das Paket des Moduls):
    Nr. 2 f) heißt jetzt „Modulpaket je Modul“; das Basispaket nach `SPEC-201` ist das Group-ID-Paket, das Modulpaket
    das „Basispaket des Moduls“ nach a) und liegt darunter. `SPEC-201` bleibt unverändert.
  - MEDIUM Die Zeilen „kein Code“ standen als Zustand in einer Spec-Tabelle ohne Kennzeichnung: Nr. 2 f) trägt „Stand
    des Quelltexts“ im Kopf und sagt, dass die Tabelle den Stand gibt, ein Modul ohne Code mit „kein Code“ steht und ein
    abweichendes Modulpaket ein Befund dieser Tabelle ist, den kein Gate hält.
- **Verifikation:** N-1 (Wortlaut der Regel) und N-2 (Zusatz `jvm-targets.properties`) ohne Folge; N-3 (offene
  Nebenpunkte) ist mit dieser Notiz geliefert. Die Verifikation fuhr `make docs-check-host`; `make gates` fährt der
  Closure-Lauf (siehe unten).
- **Z-10 und Z-77** aus der Nacharbeitsliste vom 2026-12-02 (jetzt
  `docs/reviews/2026-12-03-nacharbeit-inventur.md`) sind geschlossen (Z-10 durch `5750a237` und
  `b2035eaa`, Z-77 durch `0f8a5d85` und `1fcd4dea`); die Liste führt weder Kästchen noch Zustandsspalte und bleibt
  unberührt.
- **Steering-Loop-Eintrag (gezählt, nicht verkörpert; benannte Spec-Lücke geschlossen, Paketnamen,
  [LH-QA-15](../../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene)):**
  (a) Benutzt ein neuer Satz
  der Spezifikation einen Begriff, den eine andere Stelle schon belegt („Basispaket“), sucht der Schreiber vorher mit
  einer Suche über `spec/` nach den Stellen und benennt den Gegenstand neu, statt das Wort zu teilen. (b) Eine Zeile in
  einer Spec-Tabelle, die einen Zustand nennt („kein Code“), trägt im Satz davor die Kennzeichnung als Stand und sagt,
  was bei Abweichung gilt; sonst liest sie sich als Zusage. Verkörpert ist nichts, deshalb steht kein Feld `liegt in`.
- **Beobachtungs-Register (`../observations/`):** keine Beobachtung angefallen; keine der bestehenden Klassen trifft
  die beiden MEDIUM, und ein Wiederauftreten ist nicht belegt, deshalb keine neue Klasse und keine Evidenz-Datei.
- **Folge-Slices:** Keiner. Der Wächter für Paketnamen ist benannt, nicht gebaut (§6).
- **Carveouts:** keine.
- **Validation:** nicht nötig. Der Slice ändert zwei Dokumente (Tabelle der Modulpakete, Ort der Pins); ein
  End-Nutzer-Wert, gegen den sich das Richtige prüfen ließe, entsteht nicht.
- **Risiken aus §6:** alle mit Ausgang: „mehrere Basispakete“ entfallen (der Review fand je Modul genau ein Modulpaket;
  der Begriff „Basispaket“ ist seither getrennt), „Nummerierung“ entfallen, `blf-security` `adapter.driving` akzeptiert
  (kommt mit dem Worker), Wächter für Paketnamen weiter offen mit Trigger.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Berührt ist die Default-Sub-Area `*` (`ALL`); sie ist nicht zu grob, weil nur
Dokumente berührt werden.

**Vorgelagert — offene Beobachtungen sichten:** Register durchgegangen; kein Treffer für `spec/specification.md`
§Paketnamen oder `AGENTS.md` §3.1 außer den beiden Befunden der Nachverifikation (Z-10, Z-77).

Alle berührten Sub-Areas GF.
