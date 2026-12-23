# Slice slice-546: Zugangsdaten aus Fehlern der Upgrade-Werkzeuge heraushalten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** ohne Welle — die Closure-Bedingung ist die DoD.

**Bezug:**
[LH-FA-15](../../../../spec/lastenheft.md#lh-fa-15--durchsetzung-von-sicherheitsgrenzen-und-missbrauchsschutz).

**Berührte Spec-Stellen:** —

**Verantwortlich:** Claude (Implementer), Zweig slice-546.

**Autor:** Claude (Architect). **Datum:** 2026-12-17.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die Betriebswerkzeuge der Referenzanwendung in `Referenzschema.kt` (Registry-Upgrade, Upgrade der
Versionsherkunft, Upgrade der Berechnungsstände) geben die JDBC-Adresse aus den Variablen `OPENIAM_…_JDBC_URL` bei
einem Fehler nicht aus. Heute ruft jedes Profil `DriverManager.getConnection(<Adresse>)` ohne Fang auf; eine ungültige
Adresse ergibt „No suitable driver found for“ mit der ganzen Adresse, und der Stacktrace zeigt ein Kennwort, das in
ihr steht. Der Befund stammt aus dem Review der Überschussrechte vom 2026-12-17 (F-4).

**Ausdrücklich NICHT in diesem Slice** — je Punkt mit Begründung:

- `AuditChainVerification` — fängt jeden Fehler und gibt allein `NOT_EXECUTED` aus; dort ist nichts zu tun.
- Keine neue Art, das Kennwort zu übergeben — die Kennwortdatei des Treibers (`PGPASSFILE`) gibt es schon; der Slice
  ändert allein, was im Fehlerfall erscheint.
- Fehlertexte des PostgreSQL-Treibers nach einem gelungenen Aufbau der Verbindung — sie nennen die Adresse nicht; der
  Fall unten prüft das für die Anmeldung mit.

## 2. Definition of Done

- [ ] Jedes Profil in `Referenzschema.kt` öffnet die Verbindung über eine gemeinsame Stelle, die einen Fehler fängt und
      ihn mit dem Namen der Variablen meldet, ohne Adresse oder mit maskiertem Kennwort, ohne die ursprüngliche
      Ausnahme als Ursache weiterzugeben.
- [ ] Ein Fall in `make test` ruft die Stelle mit einer ungültigen Adresse und einer Adresse mit Kennwort
      (`password=` und Benutzerinformation) auf und prüft, dass das Kennwort weder in der Meldung noch im Stacktrace
      samt Ursachen erscheint (Negative-Kriterium des Bezugs).
- [ ] Der Hinweis in `docs/referenzanwendung/registry-text-upgrade.md` nennt den behobenen Zustand.
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`); unabhängige
      Verifikation belegt die DoD.
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `referenzanwendung/src/main/kotlin/io/github/pt9912/openiam/referenzanwendung/Referenzschema.kt` | update | gemeinsame Stelle für den Verbindungsaufbau aller Upgrade-Profile, Fehler ohne Adresse |
| `referenzanwendung/src/test/kotlin/io/github/pt9912/openiam/referenzanwendung/ReferenzschemaTest.kt` | update | Negative-Kriterium des Bezugs: Kennwort nicht in Meldung und Stacktrace |
| `docs/referenzanwendung/registry-text-upgrade.md` | update | Hinweis auf den behobenen Zustand |

## 4. Trigger

**Start** (`next` → `in-progress`): jederzeit; keine Abhängigkeit.

- `in-progress` → `next`: Der Fang verändert den Exit-Status, auf den sich `make registry-text-upgrade` oder ein
  anderes Upgrade-Target stützt.
- `in-progress` → `open`: Ein anderer Lauf baut die Upgrade-Profile um.

## 5. Closure-Trigger

Die DoD ist bestätigt, und die Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

- Der Treiber nennt in einer anderen Fehlerart Teile der Adresse, die der Fall nicht trifft. **Ausgang** · siehe §7.

## 7. Closure-Notiz

Entsteht bei der Closure.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen.** Berührt ist allein die Referenzanwendung; das Framework ändert sich nicht.

**Vorgelagert — offene Beobachtungen sichten.** Das [Beobachtungs-Register](../observations/README.md) wird beim
Übergang nach `next/` gesichtet.

Alle berührten Sub-Areas sind nach den [Konventionen](../../../../harness/conventions.md#modus-deklaration-pro-sub-area)
Greenfield geführt.
