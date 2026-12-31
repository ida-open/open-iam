# Verifikation von slice-821 am Stand ce760e0d0 — 2026-12-31

**Review-Art:** Unabhängige Verifikation von DoD, Entscheidungen und Plan gegen Code vor der Closure.

**Gegenstand:** `b46aaa000..ce760e0d0` auf dem Zweig `slice-821`.

**Rolle:** Verifier nach `.claude/agents/verifier.md` und `v7.0.0` · `regelwerk/modul-11-verification.md`
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-31

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb: **Kennung, nicht Adresse**.
> Ein `pfad`-Feld auf den geprüften Gegenstand zitiert den Stand des Laufs.

**Eingangs-Kontext:**

- Plan von slice-821, `SPEC-542` Anm. 10 Nr. 1 „Freigabe für zwei Gruppen“ a) bis e)
- [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md),
  [ADR-0239](../plan/adr/0239-parallele-e2e-laeufe-nach-rechnerbudget.md),
  [ADR-0240](../plan/adr/0240-cpu-limits-ohne-reservierung-bei-e2e-laeufen.md),
  [ADR-0241](../plan/adr/0241-zwei-isolierte-gruppen-in-einem-embedded-lauf.md),
  [LH-QA-21](../../spec/lastenheft.md#lh-qa-21--reproduzierbare-end-to-end-abnahme)
- Code-Report und Nachschau zu slice-821 (`review-821`, Stand `a6aa1adeb`)
- Protokoll, Laufdaten und Abtastung des Freigabelaufs, die Freigabe auf dem Rechner (nur gelesen)

E2E-Läufe, `make gates` und Gradle fuhr die Verifikation nicht.

---

## Lieferpunkte

| DoD | Verdikt | Beleg |
|---|---|---|
| A. Geltung | bestätigt | Eigene Probe gegen die echte Freigabe, zwei Mutationen rot, unten |
| B. Erlöschen | bestätigt | `startprobe.py` mit 36 Fällen grün, zehn Mutationen rot, Digest des Runners gegen den Laufnachweis |
| C. Speicher | bestätigt | Rohdaten des Freigabelaufs nachgerechnet, Freigabe passt zu `ce760e0d0` |
| `make gates`, `make stempel-check` | offen | Lauf nach `ce760e0d0` mit Exit 0 im Protokoll, danach kam ein Merge. Am Übernahmestand neu |
| Abschlussläufe Embedded und Keycloak | offen | Closure, [ADR-0112](../plan/adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md) |
| Review und Verifikation | bestätigt | Nachschau ohne blockierenden Befund, dieser Report |
| Bauanleitung und Sensor | bestätigt mit V-1 | Beide gegen a) bis e) gelesen |
| §7 | offen | Closure |

**Einstufung.** A bis C schützen den Abschlussbeleg: Eine zu Unrecht geltende Freigabe ließe zwei Gruppen ohne Nachweis
der Trennung laufen. Die Verifikation hat den Rot-Beleg deshalb selbst erbracht.

### A. Geltung

Die Probe lief in einer Wegwerfkopie von `ce760e0d0` mit `deviations` des Runners gegen die Freigabe des Rechners.

| Änderung am committeten Stand | Abweichungen |
|---|---|
| keine | keine |
| alle 94 nicht gebundenen Testdateien des Quellsatzes `durchstich` zugleich | keine |
| neue Testdatei | keine |
| `compose-archive.yaml`: 256 auf 300 MiB | `referenzanwendung/compose-archive.yaml` |
| `compose.yaml`: Grenze von PostgreSQL | `referenzanwendung/compose.yaml` |
| neue Datei mit `"docker"` | die neue Datei |

Die Vorgabe „geänderte Tests heben die Freigabe nicht auf“ ist erfüllt.

### B. Erlöschen

`startprobe.py` lief mit eigenem `XDG_RUNTIME_DIR`: 36 Fälle, Exit 0. Eigene Mutationen an `embedded.py` in einer
Wegwerfkopie, jede rot in dem Fall, der die Stelle nennt:

| Zelle | Mutation | Roter Fall |
|---|---|---|
| Geänderter Test | Quellsatz als Ganzes gebunden | `test_tests_keep_approval` |
| Geänderte Compose-Grenze | `compose-archive.yaml` nicht gebunden | `test_bound_files` |
| Ende beim Warten | Ausnahme in `book` löscht | `test_end_while_waiting` |
| Verstoß | Port ohne Ausnahmetyp, Dienst mit fremder Grenze ohne Ausnahmetyp, Entscheidung entfällt | `test_violation` |
| Rote Gruppe | jeder Fehler löscht | `test_failed_case` |
| Kontrolle | grün löscht nicht, läuft nicht seriell, rot verliert die Zeile | `test_failed_case` |
| Kontrolle | Digest nicht verglichen | `test_other_digest` |
| Ohne Wirkung | Vermerk auch vor Beginn der Gruppen | `test_without_effect` |

`startprobe.py` stellt den Digest. Die Kontrolle greift im Betrieb nur, wenn der Runner denselben Wert berechnet wie der
Laufnachweis. Das trifft zu: Eine Kopie von `d8f51f9c5` ergibt `775f7d8f…25628` wie alle drei Aufrufe.

### C. Speicher und Freigabelauf

- **Laufzeiten:** 178,66 s, 1.017,40 s und 1.892,71 s, `qualify` mit Exit 0. Protokoll, Laufdaten und Messbericht
  stimmen überein.
- **Fälle:** Beide Falllisten sind gleich, je 478 Fälle aus 92 Klassen, SHA-256 `79044833…e6ce03` nachgerechnet.
- **Spitzen:** `dienstmessungen-freigabe.tsv` entsteht bytegleich aus den Laufdaten. Die Tabelle der Spitzen und die
  Werte des ersten Versuchs stimmen.
- **Speicherabbruch:** `oom_kill` ist in allen Abtastungen 0, das Kernelprotokoll des Zeitraums nennt keinen. Gradle bei
  der Übersetzung und PostgreSQL erreichen ihre Grenze durch Seitencache.
- **Übersetzung:** 33 Übersetzungen liefen, alle im Gradle-Aufruf des Schemas der Abbruchprobe. In jedem Testaufruf
  waren alle `UP-TO-DATE` oder ohne Quelle.
- **Freigabe:** Ihre gebundenen Eingänge gleichen `ce760e0d0` vollständig. Der Lauf fuhr an `d8f51f9c5`; bis
  `ce760e0d0` ändern sich nur Messbericht, Messwerte, `startprobe.py`, Plan und Spezifikation. Auch am Merge-Stand
  `5c486709a` gilt sie ohne Abweichung.
- **10 GiB:** Bei genau 10 GiB verfügbarem RAM wählt der Runner zwei Gruppen, ein Byte darunter eine. `qualify` bucht
  ebenfalls ab 10 GiB. Die Profile ergeben 8 GiB und 5.760 MiB, die Reserve von 2 GiB ist enthalten.

**F-6, Abbau ohne Container.** Der Beleg genügt. Der Messbericht nennt Befehle, Stände, Reste vorher und nachher und
das Ergebnis rot und grün. Das Protokoll der Probe stimmt damit überein, und die geprüften Skripte sind bytegleich mit
`b77b48325` und `90854f550`. Bis `ce760e0d0` blieb `durchstich.sh` unverändert. Die Verifikation hat die Probe nicht
wiederholt.

## Plan gegen Diff

| Teil | Ergebnis |
|---|---|
| Kopf | Bezug, Spec-Stellen und Verantwortung passen |
| Dateitabelle | jede Zeile im Diff, zwei Dateien fehlen (V-2) |
| Out-of-Scope | eingehalten: `gradle.sh` unverändert, Systemstart gebunden, kein Paarnachweis, keine Port- und Pfadprüfung |
| DoD gegen Out-of-Scope | keine Zeile sagt zu, was §1 ausschließt |
| §6 | fünf Risiken ohne Ausgang, wie vor der Closure vorgesehen. Zum ersten liegt der Beleg vor: Die Übersetzung kam mit 3 GiB aus |
| Entscheidungen | Beleg je Rechner und neue Prüfung nach geänderten Grenzen liegen vor. Ein anderes E2E-Target sperrt den Start weiter |

## Befunde

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| V-1 | LOW | Bestätigt N-1 der Nachschau: Die Bauanleitung lässt den Freigabelauf ersetzen, „sobald er beginnt“, und sagt ohne Ausnahme, ein Ende durch den Aufrufer verändere die Freigabe nicht. Nach d) gilt die Buchung, und `qualify` ist ausgenommen. | `SPEC-542` Anm. 10 Nr. 1 d) | `docs/developer/bauen-und-testen.md` · „sobald er beginnt“ | nein | Zwei Stellen derselben Festlegung ohne Abgleich |
| V-2 | LOW | Die Dateitabelle in §3 führt `spec/specification.md` (Satz zu d)) und `dienstmessungen-freigabe.tsv` nicht. Beide sind im Diff. | Plan §3 | Plan von slice-821 · „Datei / Komponente“ | nein | Datei im Diff fehlt im Plan |
| V-3 | INFO | Der Übersetzung blieben nach `anon` und `kernel` rund 300 MiB bis zur Grenze. Wächst der Quelltext, kann ein Lauf in einem frischen Arbeitsbaum am Speicher scheitern. Bei zwei Gruppen erlischt dann die Freigabe. | Plan §6, erstes Risiko | `docs/plan/adr/belege/0241/messbericht.md` · „rund 300 MiB“ | nein | Knappe Reserve |

V-1 und V-2 lassen sich ohne Änderung an einem Eingang der Freigabe beheben. N-2 der Nachschau hat die Verifikation
nicht eigens geprüft.

## Offen für die Closure

- V-1, V-2 und N-2 beheben, die beiden Reports übernehmen.
- `make gates` am Übernahmestand. `make stempel-check` darf keine Integrations- oder Generator-Einheit nennen.
- `make e2e-embedded` über den Runner mit `--closure`, danach `make keycloak-e2e-embedded`, beide mit Exit 0 am selben
  Stand. Embedded meldet `Profil Freigabe`. Vorher startet dort kein Lauf mit einem Runner ohne diesen Slice (F-5).
- `slice-821` geht per Merge nach `main`, nicht per Rebase, damit `d8f51f9c5` aus dem Messbericht dort liegt.
- §7 mit Lerneintrag, Register und Ausgang der fünf Risiken. Bei der Übersetzung den Rest von V-3 nennen.

## Verdikt

A, B und C sind erfüllt, beide Vorgaben des Auftraggebers eingehalten. Kein Befund blockiert die Closure. Der Slice ist
erst mit den offenen Zeilen fertig.
