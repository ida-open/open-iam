# Nachverifikation: slice-434 mit slice-742 und slice-782 — 2026-12-25

**Review-Art:** Verifikation, Nachtrag zum Report vom 2026-12-25 zu `slice-434`
(`v7.0.0` · `regelwerk/modul-11-verification.md`).

**Gegenstand:** Zweig `slice-434`, Stand `50482f7a6`; `main`, `slice-742` und `slice-782` sind eingemischt. Geprüft sind
V-1 bis V-4, die Fälle dazu und die Wirkung der Merges.

**Skill:** Rolle Verifier, ohne eigene Skill-Datei · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-25

**Nicht gefahren:** `make gates`, `make test`, Integrationseinheiten und E2E-Targets.

---

## Offene Befunde

| ID | Stand | Beleg |
|---|---|---|
| V-1 | behoben | `RecalculationBlockJobsTest`: Ersetzen geht einmal verloren, der zweite Versuch gelingt, der Vermerk führt beide Aufträge und Urheber mit der nächsten Version; N1 und N2 rot |
| V-2 | behoben | `CandidateReadStandTest` trägt R11 a) bis d), `RecalculationMissingEndTest` R11 e); N4 rot |
| V-3 | behoben | Zelle R12: jede der fünf Klassen und die Wiederanwendung haben einen Fall; N3 rot |
| V-4 | behoben | `PERS-CT-25` führt einen zweiten Vermerk desselben Objekts, der das Entfernen übersteht; zwei Verletzungen färben ihn rot |

Der Hauptcode von `blf-engine` ist seit `54c6de901` unverändert.

## Fälle gegen Plan

| Fall | Zusage im Plan | Urteil |
|---|---|---|
| `RecalculationBlockJobsTest`, Zelle V1 | zweiter Versuch gelingt, der ersetzte Vermerk führt beide Aufträge | belegt |
| `CandidateReadStandTest`, R11 a) bis d) | fremde Kante, fremdes und fehlendes Ende, doppelte Kante, Objekt anderer Kennung, je am Kandidaten und am gespeicherten Objekt; fremdes auslösendes Objekt gespeichert | belegt, mit Grundfall ohne Störung |
| `RecalculationMissingEndTest`, R11 e) | Wert wie ohne die fremde Kante | belegt, mit Gegenprobe an der eigenen Kante |
| R12, `RecalculationScheduler` | kein Auftrag über eine fremde Relation | belegt, mit Gegenprobe |
| R12, `EngineObjectWriter` | fremd `OBJECT_NOT_FOUND`, andere Kennung `PERSISTENCE_UNAVAILABLE`, nichts geschrieben | belegt |
| R12, `RecalculationCatchup` und `CalculationBrokerRole` | fremde Zeile legt keinen Auftrag an | belegt |
| R12, `RuleActivationWork` | vertragswidrige Seite ohne Wirkung | belegt, außer der Ordnung und doppelt |
| R12, `ArchiveDeletionReplayTest` | fehlendes Objekt und Nebenobjekt: Wiederholung, eine Wirkung | belegt |
| `PERS-CT-25` | Entfernen neben einem zweiten Vermerk | belegt, am Double und in der Integrationseinheit der Persistenz `PASS` |

**Eigene Stichprobe**, Wegwerfkopie von `50482f7a6`, JDK 21, drei Testklassen; ohne Mutation 40 Fälle grün:

| Nr. | Mutation | Ergebnis |
|---|---|---|
| N1 | Beim Ersetzen entfallen die früheren Aufträge des Vermerks | rot, 3 Fälle, darunter der zu V1 |
| N2 | `false` beim Ersetzen übergangen (die Mutation aus V-1) | rot, allein der Fall zu V1 |
| N3 | Fehlendes Objekt gilt in der Wiederanwendung als erledigt | rot, allein der neue Fall |
| N4 | Prüfung der Relationen im Prozessschritt entfällt (die Mutation aus V-2) | rot, allein der neue Fall |

## V-3 und slice-791

Aus V-3 bleibt nichts für `slice-791`. Alle acht Klassen in `blf-engine`, die einen Speicher mit `checked()` annehmen,
haben jetzt einen Fall, dazu die Wiederanwendung. `slice-791` schließt die Objekt- und Relationspfade von `blf-engine`
selbst aus. Er trägt F-2 des Reviews: dieselbe Prüfung in `blf-process` und `blf-security`, dazu den Umzug der Hülle.

## Merges

**slice-742:** unberührt. `docs/user/komposition.md` und alle Quellen der Beispiele gleichen dem Zweig, die Prüfung der
Ausschnitte gilt also weiter. V-1 und V-2 seiner Verifikation sind eingearbeitet, `slice-296` liegt auf `main`.

**slice-782:** Hauptcode in `blf-catalog`, `ActingPrincipal`, Double und `TenantAllowlistPostgresTest` gleichen dem
Zweig. Die umgebaute Anleitung zur Autorisierung enthält alle Sätze des Slice zu `changedBy` und unzulässigen Zeichen.
SPEC-336 und SPEC-382 sind seit `f91eb3fed` unverändert.

**Die beiden V-1-Fälle sind noch nicht gelaufen.** `TenantAllowlistPostgresTest` liegt im Quellsatz `durchstich` und
läuft allein mit `make e2e-embedded`. `make integration-test` fährt ihn nicht; sein Bericht auf `45ed2e7b8` nennt
Archiv, Persistenz und Keycloak-Connector, alle `PASS`, aber keinen dieser Fälle. Ihr erster Lauf steht damit noch aus:

- `ungueltiger Auditwert wird zur Persistenzabweisung und der bisherige Stand bleibt wirksam`
- `changedBy ohne handelnden Principal wird mit dem Systemakteur uebernommen und sperrt keine Aktivierung`

**Spezifikation:** Der Merge bringt neue Zusagen in SPEC-300 Nr. 3, SPEC-386 Nr. 4 bis 6, SPEC-388 Nr. 1 d) und
SPEC-440, darunter `EVALUATION_TIMEOUT` in der Vorschau. Sie sind Zielbild für spätere Slices und widersprechen keiner
Zusage von `slice-434`. SPEC-387, SPEC-441 und SPEC-461 sind seit `f91eb3fed` unverändert.

## Nachweise auf `50482f7a6`

- `make gates`: Der Nachweis nennt diesen Commit und seinen Baum.
- `make stempel-check`: Skript selbst gefahren, Exit 0, keine ungültige Einheit.
- `make umzugsbilanz`: 0 Befunde.
- E2E: Der gemeinsame Diff ändert `referenzanwendung/`. Beide Targets sind deshalb Pflicht, anders als im ersten Report
  für `slice-434` allein.

## Verdikt

| Slice | Closure frei |
|---|---|
| `slice-434` | ja, E2E vorbehalten |
| `slice-742` | ja, E2E vorbehalten; der Lauf belegt auch B5 und B6 |
| `slice-782` | ja, E2E vorbehalten; `make e2e-embedded` muss die beiden Fälle oben grün zeigen, sonst ist V-1 wieder offen |

Kommt vor dem Merge nach `main` noch eine Datei außerhalb der Ausnahme nach SPEC-542 Anm. 10 Nr. 6 dazu, laufen beide
E2E-Targets erneut.
