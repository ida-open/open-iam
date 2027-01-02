# Slice slice-812: Basiskomposition als eigenständigen Dienst starten

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-018-aufteilung-der-referenzanwendung](../in-progress/roadmap.md#nächste-wellen) (geplant).

**Bezug:** [LH-FA-10](../../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) ·
[LH-FA-24](../../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) ·
[LH-RB-07](../../../../spec/lastenheft.md#lh-rb-07--authentisierung-über-oidc) ·
[ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md) ·
[ADR-0056](../../adr/0056-ausdrueckliche-initialisierung-und-integrationen.md) ·
[ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)

**Berührte Spec-Stellen:** `SPEC-187` Nr. 1 bis 3, `SPEC-428`, `SPEC-434`, `SPEC-542` Anm. 10 und die durch
[slice-811](slice-811-dienstgrenze-der-referenzanwendung-festlegen.md) bestätigten Stellen vor dem Start.

**Verantwortlich:** —

**Autor:** Codex (Planner). **Datum:** 2026-12-27.

---

## 1. Ziel und Abgrenzung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — Schnitt nach Lieferwert, nicht nach Schichten; jeder Slice
ist einzeln lieferbar. **§1 nennt Ziel und Abgrenzung** (Out-of-Scope-Disziplin
des Lastenhefts, auf den Slice-Plan angewandt); die vier Klassen des
Ausschlusses stehen in **eben diesem Abschnitt** des Baseline-Regelwerks,
zusammen mit der Begründungs-Pflicht je Punkt.

**Ziel:** Der Betreiber startet das ausgelieferte Programm in einer eigenen JVM. Es liest die Betriebskonfiguration,
initialisiert die Basiskomposition, startet die Worker und meldet seine Bereitschaft. Der Betreiber kann den Prozess
geordnet beenden und am Ausgang erkennen, ob die Initialisierung gelang.

**Ausdrücklich NICHT in diesem Slice:**

- [slice-811](slice-811-dienstgrenze-der-referenzanwendung-festlegen.md) legt zuerst Konfiguration, Auskunft,
  Betriebszustände und Exit fest. Ktor ist nach `SPEC-187` Nr. 1 für den REST-Adapter gebunden.
  [ADR-0019](../../adr/0019-web-framework-referenzanwendung-betriebsadapter.md) hat den Status `Proposed`.
  Die Bindung folgt der Spezifikation. Version und Herkunft sind vor dem Bau zu klären. Der Stack bleibt
  auf Bootstrap und Web-Adapter der Referenzanwendung beschränkt.
- [slice-813](slice-813-rest-adapter-der-basiskomposition-am-laufenden-dienst-pruefen.md) trägt den fachlichen
  REST-Zugang. Hier dient allein die in 811 festgelegte Betriebsauskunft der Beobachtung des Diensts.
- [slice-814](slice-814-befristete-rolle-am-laufenden-dienst-belegen.md) belegt die befristete Rolle. Der Dienst
  bindet die vorhandenen IAM-Module, weil der Lieferwert deren Betrieb ist.
- Messkomposition und verteilte Adapter haben eigene Laufwege. Die Basiskomposition läuft mit lokalen Workern.

## 2. Definition of Done

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Slice — **≤ 3 Liefer-Punkte**; mehr heißt: der Slice ist zu groß und
gehört zurück zur Zerlegung. Gezählt wird nur, was mit dem Umfang wächst — die
Gate-Läufe und die fünf Closure-Pflichten darunter zählen nicht mit.

### Liefer-Punkte

- [ ] **Start:** Das ausgelieferte Programm startet mit Betriebskonfiguration, PostgreSQL und OIDC gegen Keycloak
      ohne Testklassen. Fehler vor dem Betrieb sind am Exit und an einer bereinigten Meldung erkennbar.
- [ ] **Bereitschaft:** Der Dienst meldet Bereitschaft nach erfolgreichem Bootstrap und Start der geforderten
      Worker. Ein persistierter Auftrag wird ohne Anstoß durch einen Testtreiber verarbeitet.
- [ ] **Abschalten:** Das Betriebssignal nimmt die Bereitschaft zurück. Der Prozess beendet Annahme, Worker und
      Komposition in der bestätigten Reihenfolge. Die Anleitung belegt Aufruf, Auskunft, Fehler und Wiederanlauf.

### Abnahme- und Closure-Pflichten

- [ ] Satztabelle: §3 nennt vor `next` → `in-progress` jeden Satz der DoD und der berührten Spec-Stellen mit Zelle,
      Teststufe und roter Mutation oder als Ausnahme mit Grund; jede Zelle wird unter ihrer Mutation rot.
- [ ] Der Implementer fährt `make e2e-embedded` einmal zusätzlich vor dem Review und nennt Exit und Commit im Bericht:
      Dieser Slice ändert Start oder Verdrahtung der Komposition. Die Läufe an der Closure bleiben geschuldet.
- [ ] Neue Fälle tragen `@spec` ([ADR-0111](../../adr/0111-abdeckung-der-festlegungen-aus-tags-im-testquelltext.md));
      die [Matrix](../../../developer/spec-abdeckung.md) ist mit `make spec-abdeckung` neu erzeugt.
- [ ] `make stempel-check` nennt keine Integrations- oder Generator-Einheit ohne gültigen Stempel; nennt es eine,
      fährt die Closure `make integration-test` und committet die Stempel
      ([ADR-0102](../../adr/0102-teststufen-unit-integration-e2e.md) Nr. 4 a)).
- [ ] Ändert der Diff einen Auslöser nach `SPEC-542` Anm. 10 Nr. 7, fährt die Closure alle E2E-Targets nacheinander
      auf dem Stand für `main`; §7 nennt je Target Exit und Commit
      ([ADR-0112](../../adr/0112-stand-und-traeger-des-e2e-laufs-an-der-slice-closure.md)).
- [ ] `make gates` grün.
- [ ] Review durchgeführt, Report unter `docs/reviews/` liegt vor (`.harness/skills/reviewer.md`) — Rollenwechsel nach
      Schritt 8 des Minimal Agent Workflow (`AGENTS.md` §6), kein Self-Review (Modul 8).
- [ ] Closure-Notiz mit Steering-Loop-Lerneintrag.
- [ ] Beobachtungs-Register (`../observations/`) fortgeschrieben. §7 nennt den Beleg oder den Ausgang ohne
      Beobachtung.
- [ ] Jedes Risiko aus §6 trägt einen Ausgang (eingetreten / entfallen / weiter offen).
- [ ] Die drei Paarungen (Anker · Folge-Slice · Register) sind von der Wellen-Closure geprüft.

## 3. Plan (vor Code)

Regeln dieser Sektion: Baseline-Regelwerk `grundlagen-bootstrap.md`
§Was ist eine Sub-Area? — diese Liste liefert die **Pfad-Kandidaten** für §8,
nicht die Antwort: Pfad-Berührung ist nicht hinreichend, und eine
Aussagen-Berührung steht hier gar nicht.

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| Basismodul der Referenzanwendung nach 606, Laufzeitpaket und Build | ergänzen | Startklasse, Laufzeit-Classpath, Betriebsparameter und Auflösung von Secret-Referenzen |
| Kompositionswurzel bei `Basiskomposition.kt` und Betriebsadapter | ergänzen | ausdrückliche Initialisierung, OIDC, Bereitschaft, Worker-Schleifen, Signal und Exit |
| Durchstich der Referenzanwendung und E2E-Rahmen | ergänzen | Programm als Kindprozess mit eigenem Port, echter Datenbank und Keycloak starten, von außen beobachten und beenden |
| `tools/repo/solid/`, `harness/sensors/solid-check.md` | update | `SOLID-E2E-01` erkennt Startklasse und Startskript des Dienstes (`SPEC-111`); Beispiel dazu in `ARCH-NEG-45` |
| `docs/user/`, `harness/README.md`, `harness/sensors/durchstich.md`, Matrix und Stempel | update | Betriebsweg, Sensorbindung und Laufbelege |

**Ansatz.** Nach 811 dessen Eingaben, Reihenfolge, Fristen, Auskunft und Exitwerte in die Tabelle übernehmen.
Das Programm besitzt seinen Lebenszyklus. Die Probe stellt nur Infrastruktur und Anfangsdaten bereit,
startet das ausgelieferte Programm mit dessen Laufzeit-Classpath und beobachtet es über Prozess, Auskunft und
persistierte Wirkung. Sie ruft weder die Komposition noch Worker direkt auf. Eigene Wartepunkte lesen Zustände
mit Frist. Die Schlüssel und Passwörter stammen aus dem vorgesehenen Provider.

| Lieferpunkt | Probe und Orakel | Stufe | Rote Mutation |
|---|---|---|---|
| Start | Start aus dem entpackten Paket ohne Test- und Messklassen. PostgreSQL enthält den Bootstrap-Stand. Bei fehlendem Pflichtwert, ungültiger Secret-Referenz und abgewiesener Datenbankverbindung je Fehlerausgang ohne Bereitschaft und ohne Geheimnis in beiden Ausgabekanälen | E2E | Testklasse als Einstieg, Default statt Pflichtwert, Fehler mit Erfolgsexit, Secret in der Ursache |
| Start | Betriebskonfiguration des Ausstellers laden. Ein nicht erreichbarer Pflichtanbieter wird nach der bestätigten Startregel behandelt. | Dienststart | Dienst ignoriert fehlende Bindung |
| Bereitschaft | Initialisierung am Datenbankzugriff anhalten, vorher keine positive Auskunft, nach Freigabe bereit. Persistierter fälliger Auftrag wechselt durch den Dienst in den erwarteten Endstand | E2E | bereit vor Initialisierung, Worker fehlt |
| Abschalten | Betriebssignal im Leerlauf und bei laufendem Auftrag. Ab Abschaltbeginn keine neue Übernahme, laufender Fall innerhalb und über der Frist gemäß 811. Prozess endet, Port und Verbindungen werden frei, Neustart am selben Bestand gelingt | E2E | Annahme läuft weiter, Schließen vor Ende der Arbeit, JVM bleibt hängen |
| Test am Ganzen | Beispiel, das Startklasse oder Startskript außerhalb von `GanzerWegTest` nennt: Befund; in `GanzerWegTest`: keiner | `make solid-fixtures` | Erkennung der Startklasse oder des Startskripts entfernen |
| Dokumentation | Aufruf aus der Anleitung mit leeren Umgebungswerten außer den dokumentierten Eingaben | Validierung | nötige Eingabe fehlt in der Anleitung |

**Ort der E2E-Fälle.** Nach [ADR-0253](../../adr/0253-ein-test-am-ganzen-je-komposition.md)
startet allein `GanzerWegTest` das Ganze, auch als eigenen Prozess. Die E2E-Zeilen oben sind Fälle dieser Klasse in
`make keycloak-e2e-embedded`; eine eigene Testklasse gibt es nicht. Der Plan legt vor dem Bau fest, welche Schritte
des vorhandenen Wegs den Dienst außerhalb der Test-JVM ansprechen (`SPEC-283` Nr. 2 c)).

Die Startprobe verwendet Keycloak aus der Testumgebung. Die Prüfung einzelner Anfragen übernimmt 813.
Der Aufruf aus der Betriebsanleitung ist auch der Startweg der Probe. In der Gegenprobe bleibt die Datenbank
bis zur beobachteten Startphase gesperrt. Die Probe erfasst Prozesskennung, Exit und den letzten Zustand der
Auskunft. Sie prüft nach dem Neustart, dass der erledigte Auftrag seine Wirkung behält.

**Fitness Functions** · [ADR-0037](../../adr/0037-aufbau-der-referenzanwendung.md): HEX-01 bis HEX-06
mit `make architecture-check` (Fachregel im Adapter). SPV-CT im Vertragstest und Dateitausch sowie defekte Dateien
im Unit-Test bleiben beim vorhandenen Provider. Die Parität der weiteren Komposition bleibt außerhalb des
Einzelstarts. [ADR-0056](../../adr/0056-ausdrueckliche-initialisierung-und-integrationen.md): Initialisierung
und Ende wie E2E-028 am Dienst. Die verteilte Komposition, START-E2E-001 bis -004 je Integration, SEC-70
und der Abhängigkeitsnachweis der Integrationsmodule bleiben bei ihren Trägern, da kein Integrationsmodul entsteht.

**Stempel je Testklasse:**

| Angabe | `GanzerWegTest` |
|---|---|
| Träger | je Klasse ein Eintrag am Target `make keycloak-e2e-embedded`, sobald es mit [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) Ergebnisse übernimmt; bis dahin fährt die Klasse in jedem Lauf |
| Eingang | das Ganze, Startklasse und Startskript, Laufzeitpaket und Konfigurationsdatei; was die JVM des Dienstes lädt und liest, samt Argumenten und Umgebung; PostgreSQL und Keycloak mit Digest |
| Wechselnde Werte | Port des Dienstes, Ordner des entpackten Pakets, Pfad der Konfigurationsdatei, Anfangsgeheimnisse: je eine Zeile in `wechselnd-e2e.tsv` mit Grund, Geheimnisse nie unter `wert` oder `verzeichnis`. Prozesskennung und Zeiten bleiben im Test |
| Daten | eigener Mandant; der Neustart benutzt allein den Bestand dieses Falls |
| Teile | das Ganze (`SPEC-283` Nr. 2) |
| Beleg, gleicher Stand | Übernimmt das Target schon, nennt ein zweiter Aufruf am selben Stand die Klasse in `auswahl.txt` als `uebernommen`. Vorher entfällt er; der Freigabelauf aus [slice-863](slice-863-zwei-gruppen-und-keycloak-mit-uebernahme.md) belegt es |
| Beleg, geänderter Eingang | rote Mutationen zu Start, Bereitschaft und Abschalten: Die Klasse fährt und ist rot, ohne weiteren Lauf |

**Offen vor `next`:** Die Sonde sieht eine JVM nicht, die ein Skript startet
([Grenze](../../../../harness/sensors/aufzeichnung.md#grenze)). Startet die Probe den Dienst über das Startskript, fehlt
dessen Code im Eingang, und die Klasse würde nach einer Änderung daran zu Unrecht übernommen. Der Architect legt fest,
wie die Aufzeichnung die JVM des Dienstes erfasst oder dass die Klasse immer fährt.

## 4. Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Trigger je Lifecycle-Übergang und WIP-Limit.

**Einplanung** (`open` → `next`): Die Welle ist eröffnet, der Nutzer hat das Ergebnis von
[slice-811](slice-811-dienstgrenze-der-referenzanwendung-festlegen.md) bestätigt und dessen Vertrag liegt auf `main`.

**Start** (`next` → `in-progress`): Die Bestätigung aus 811 liegt vor.
[slice-605](slice-605-typmodul-der-referenzanwendung-als-eigene-bibliothek.md),
[slice-607](slice-607-gemeinsame-bausteine-der-referenzanwendung-als-eigenes-projekt.md) und
[slice-606](slice-606-kompositionen-der-referenzanwendung-mit-getrenntem-classpath-starten.md) liegen in `done/`.
Das Planreview ist eingearbeitet. §3 nennt die konkreten Dateien nach der Teilung, die bestätigten Spec-Sätze
und die Herkunft neuer Abhängigkeiten nach `AGENTS.md` §3.1. Kein paralleler Slice ändert die Kompositionswurzel.

**Betriebsprofil:** Als Eingabe dient die freigegebene Policy. Der Nachweis liest deren Version und prüft
einen verweigerten Aufruf. Solange die feste Erlaubnisliste den Fachweg trägt, bleibt dessen Außenabnahme in 813
gesperrt. Die erste fachliche Tokenprobe ist dort belegt. Bei der Startprobe in 812 reicht die Prüfung der
Betriebskonfiguration. Die Befehlszeile in der Anleitung nennt Paket, Konfigurationsdatei und Verweise auf
Betriebsgeheimnisse. Die Ausgabe verrät keine Geheimnisse. Die Betriebsprobe nutzt dieselben Parameter.
Der Dienst selbst initialisiert den Lebenszyklus und startet die erforderlichen Worker nach `SPEC-428` genau einmal.

**Folge:** 813 und 814 verwenden dasselbe Laufzeitpaket und dieselbe Betriebskonfiguration.

**Rückführungen:**

- `in-progress` → `open`, wenn der bestätigte Vertrag den Umgang mit einem Startfehler offenlässt.
- `in-progress` → `next`, wenn das Anbinden eines Workers einen eigenen Fachport erfordert.

## 5. Closure-Trigger

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Closure- und Lerneintrag-Regeln — zwei beobachtbare Kriterien **und** ein
Lerneintrag; ohne ihn ist der Slice nur abgelegt.

Die Liefer-Punkte sind belegt, `make gates` ist auf `main` grün, Review und Verifikation liegen vor, und die
Closure-Notiz nennt den Lerneintrag.

## 6. Risiken und offene Punkte

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Offene Risiken werden bei Closure aufgelöst — **jedes** Risiko bekommt genau
**einen** Ausgang, und kein Slice geht nach `done/`, während eines ohne Ausgang
dasteht.

- Ein Test startet versehentlich seine eigene Verdrahtung. Die Gegenprobe entfernt die Startklasse aus dem
  Laufzeitpaket und muss am Prozessstart scheitern. — **Ausgang:** bei der Closure.
- Die Frist der Komposition erfasst allein Prozess-Worker. §3 ordnet jedem weiteren Worker den Aufrufer zu,
  der seine Schleife vor dem Schließen beendet. — **Ausgang:** bei der Closure.

## 7. Closure-Notiz

- **Was gelang:** bei der Closure anhand der Nachweise.
- **Was wich ab:** bei der Closure gegen §3 prüfen.
- **Lerneintrag:** Gegenprobe, Fundstelle und Konsequenz bei der Closure festhalten.
- **Register:** Bei der Closure Beleg oder Ausgang ohne neue Beobachtung nennen.
- **Risiken:** In §6 jeden Ausgang mit Befund oder Beleg abschließen.
- **Prüfläufe:** In dieser Notiz bei der Closure Stand, Exit und Grenzen je Lauf nennen.

## 8. Sub-Area-Prüfungen und Modus-Begründung

Regeln dieser Sektion: Baseline-Regelwerk `modul-05-planning-harness.md`
§Ziel-Form: Sub-Area-Modus-Begründung — dort die **zwei vorgelagerten
Schritte** (sie stehen in jedem Slice-Plan, unabhängig von Modus und
Slice-Typ) und die **vier Pflichtkriterien** (Konventionen-Dichte ·
Phase-Reife · Evidenz-/Diskrepanz-Risiko · Reconciliation-Aufwand), vier und
nicht mehr.

**Der Abschnitt selbst entfällt nie.** Die zwei vorgelagerten Prüfungen laufen
in **jedem** Slice-Plan — sie hängen weder am Modus noch am Slice-Typ. Bedingt
ist allein der Modus-Begründungsblock am Ende; deshalb nennt der Titel beide
Hälften.

**Vorgelagert — Sub-Area-Wahl prüfen:** Das Repo führt eine Sub-Area (`*`). Berührt sind Referenzanwendung,
Laufzeitpaket und E2E.

**Vorgelagert — offene Beobachtungen sichten:** Am 2026-12-27 gegen das
[Register](../observations/README.md) gesichtet, beim Start wiederholen.
`BEO-ALL/start-vor-erfuelltem-trigger` betrifft die Bestätigung in §4.
`BEO-ALL/test-belegt-nicht-was-sein-name-sagt` betrifft den Nachweis am laufenden Prozess in §3.

Alle berührten Sub-Areas GF.
