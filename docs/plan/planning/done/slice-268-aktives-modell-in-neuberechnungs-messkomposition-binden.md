# Slice slice-268: Aktives Modell in Neuberechnungs-Messkomposition binden

**Lifecycle:** Der Zustand dieses Slice ist das Verzeichnis, in dem diese
Datei liegt — eines von `open/`, `next/`, `in-progress/`, `done/`. Er
wechselt nur durch `git mv`, siehe
Baseline-Regelwerk `modul-05-planning-harness.md` §Lifecycle als State Machine.
Übernimmt ein anderer Slice den Gegenstand oder entfällt er, geht diese Datei
aus `open/` oder `next/` nach `done/` — §7 nennt in der Zeile `Gegenstand:`
Kennung oder Grund, die Liefer-Punkte der DoD bleiben leer
(§Ein Slice, dessen Gegenstand ein anderer übernimmt).

**Welle:** [wave-003-persistenz](../wave-003-persistenz.md).

**Bezug:**
[LH-FA-14](../../../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ·
[LH-FA-50](../../../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) ·
[LH-QA-06](../../../../spec/lastenheft.md#lh-qa-06--skalierbarkeit-und-queue-verarbeitung) ·
[ADR-0043](../../adr/0043-eigene-autorisierung-mit-ausgelieferter-policy.md) ·
[ADR-0044](../../adr/0044-vertrag-des-policy-ports.md) ·
[ADR-0045](../../adr/0045-aenderungen-zu-eigenen-gunsten.md).

**Berührte Spec-Stellen:** SPEC-041 · SPEC-123 · SPEC-203 Nr. 2 · SPEC-382 · SPEC-384 bis 386 ·
SPEC-388 · SPEC-402 · SPEC-463.

**Verantwortlich:** Codex (Zweig slice-268).

**Autor:** Codex. **Datum:** 2026-12-08.

---

## 1. Ziel und Abgrenzung

**Ziel:** Die regulären Ports der Messkomposition entscheiden aus einem tatsächlich aktiven Modell
und der PostgreSQL-Worker entnimmt demselben Stand die Relevanz des berechneten Werts.
Das Profil nutzt einen neutralen, registrierten BLF-Objekttyp ohne Identity-Typartefakt.

Der Slice belegt den produktiven Weg mit kleinem Datenbestand. Die zweimal fünf Läufe je Bestand,
Durchsatzquote und Betreiberentscheidung zu den ADR-Triggern bleiben in Slice 049.
Slice 073 wechselt die allgemeine Referenzkomposition mit den weiteren Modellformen, Rollen,
Beziehungswegen, universeller Vorteilsprüfung und vollständigen Weg-Durchstichen.

## 2. Definition of Done

- [x] Steuerung und Replikate starten dieselbe produktive Basiskomposition mit Policy aus
      `blf-policy`, Katalogsicht und mandantengebundener Lesesicht auf PostgreSQL-Objekte.
      Kein aktiver Stand bedeutet `DENY`; das signierte Kontrollmodell erlaubt die echte
      Bestandsanlage. Ein signierter Folgestand entscheidet lesend anhand des gespeicherten
      `x_display_name`; der Gegenfall mit anderem Namen wird verweigert.
- [x] Eine einzige transaktionale Modellquelle liefert verifizierten Stand und aus dem Ausdruck
      ermittelte Attribute. Vorbereitungs- und Schreibtransaktion prüfen denselben Stand.
      Der kleine Lauf belegt `SHARED` beim Kontrollmodell und `ADVANCE` beim tatsächlich
      geänderten berechneten Wert unter dem Folgemodell. Eine Modellablösung zwischen diesen
      Schritten erzwingt Neubeginn ohne alte Wirkung.
- [x] Der Worker prüft die für sein Profil nachweisbare Vorteilsgrenze aus realen Urhebern
      und Datenstand vor dem Schreiben. Der erfolgreiche relevante Lauf schreibt
      wertfreies `rightsChange` im bestehenden verketteten Audit. Ein verknüpfter,
      unbekannter oder nicht auflösbarer Urheber passiert den begrenzten Workerpfad nur,
      wenn seine Behandlung nach SPEC-386 vollständig nachgewiesen ist. Eine fehlende
      Sicherheitsgrundlage führt zum Abbruch, ohne Wert oder Erfolg zu verbuchen.
- [x] `make gates` und der produktive PostgreSQL-Fall sind grün.
- [x] Unabhängiger Review und Verifikation sind belegt.
- [x] Betroffene Bindung und Anwenderdokumentation sind aktualisiert.
- [x] Closure-Notiz, Steering-Loop-Lerneintrag, Register und Risikoausgänge liegen vor.
- [x] Die Wellen-Closure prüft die drei Paarungen.

## 3. Plan (vor Code)

| Datei / Komponente | Änderungs-Art | Begründung |
|---|---|---|
| `Basiskomposition`, `ReferenceRecalculationRights` | update | Gemeinsamer aktiver Katalogstand für Autorisierung und Worker |
| `RecalculationRunner`, `ObjectComponent`, Lesebindung | update | Provenienzprüfung, Relevanz und transaktionales Audit |
| `referenzanwendung/src/messung`, PostgreSQL-Durchstich | update | Reale Aktivierung, unterschiedliche Sperrpfade und Gegenproben |

Ein eigener Kompositionseinstieg bindet den `DefaultAuthorizationStep` und die
ausgelieferte Policy für den zweiten Messbestand. Er registriert einen neutralen BLF-Typ
mit `x_given_name`, `x_family_name` und `x_display_name`. Die Policy liest `PolicyReadView.find` im
`tx` über den echten `ObjectStore`; insbesondere keine `NoPolicyData`-Sicht und kein
direkter Zugriff aus der Policy auf SQL. Außerhalb des fachlich gebundenen Profils bleiben
Fragen und Modellmerkmale bis zum Anschluss verweigert. Mehrmandantige Profile
und normale Produktionswege brauchen ihre vollständigen Datenlieferanten in Wave 004/005.
Für ein gemessenes Objekt stellt ein read-only Portfall vor bzw. nach dem Zurückschreiben
fest, ob eine Bedingung seines aktiven Modells tatsächlich zutrifft.

Die Steuerung übergibt und aktiviert zuerst ein signiertes Kontrollmodell ohne
`resource.x_display_name`. Das Modell vergibt die minimalen Ladeberechtigungen
über `call.permissions`. Die Referenzanwendung liefert für den neutralen Typ ein
Regelpaket mit derselben Berechnung `display_name`. Die Steuerung übernimmt das
signierte Paket und die Objekte und Aufträge über die Driving Ports. Der kleine
Durchstich verwendet diesen Ladeweg. Für den Vollbestand aktiviert die Steuerung erst nach
Bestandsaufbau und vor Beginn der gemessenen Worker das signierte Folgemodell.
So bleibt die Rechtezählerpflicht für die transitiven Eingänge
`x_given_name` und `x_family_name` erfüllt. Keine beschreibende
Objektoperation des Messpfads verändert sie unter dem neuen Modell.
Die Worker laden den übernommenen Schlüsselstand, das Modell und die Regel aus der Datenbank. Suspendierte bzw.
fremde
Mandanten und nicht aktivierte
Stände zählen nicht als verkürzte Messbasis. Der Bericht weist Modelle,
Ladeweg und Aktivierungen getrennt von den Replikatzeiten aus.

`ReferenceRecalculationRights` liest aus der gleichen
`CatalogView.activeModel`-Quelle den geprüften Stand und seine
unveränderlichen Lesereferenzen nach Typ. `RecalculationPreparation`
erweitert wie in Slice 263 transitiv aus dem aktiven Regelgraphen.
`RecalculationRunner` verwendet dieselbe Transaktion für Sperre,
Versionsprüfung, Urheberprüfung, Schreiben und Audit. Neu:
`rightsChange` nennt die tatsächlich geänderten relevanten Attributkennungen.
Der Gegenfall bei nur vorgespiegelter Modellrelevanz vergleicht den
ausgewerteten Ausdruck, Modellkennung, Rechtezählermodus und das Audit;
der 043-Durchstichvergleich verwendet die bisherige Komposition mit Rechtezähler.

Der Messbestand nutzt die Erstbestimmungsregel nach SPEC-386 Nr. 4 e).
Der Auftrag entsteht bei Version 1 des über den Driving Port angelegten
Objekts, und seine Werteingänge sind ausschließlich Attribute desselben
Objekts. Der `RecalculationScheduler` ergänzt die bislang fehlenden
`OpenInputCause`-Einträge für diesen Fall mit Zuordnung aller angelegten
Aufträge in derselben Transaktion. Der Worker liest unter der Sperre den
persistierten Anlage- und Ursachenbezug. Er prüft die erste Bestimmung
und dass sämtliche Ursachen des Auftrags, seiner gelesenen Eingänge und
etwaiger Vermerke die Anlage-Ursachen sind (SPEC-386 Nr. 8 b), e)).
Nach Abschluss entfernt er nur die Bezüge des abgeschlossenen Auftrags
und lässt Einträge mit anderen offenen Aufträgen bestehen. Nur mit diesem
vollständigen Beleg zählt das Objekt
wie bei der Anlage und fällt für die reine Ressourcenwert-Regel nicht
als Vergleichsobjekt an. Die Modellprüfung des Messprofils erlaubt
diesem Pfad keine Regel über `subject`-Attribute, Wege oder Zielwerte;
die Komposition führt keine Zielabbildung. Tests entfernen den Anlagebezug,
ändern die Objektversion oder ergänzen einen weiteren offenen Urheber.
Dabei wird die Ausnahme nicht angewendet. Ein unbekannter Aufrufer oder
`identityId = null` ist allein kein Nachweis. Das vollständige
Gegenfallverhalten für andere reguläre Prozesse und intrinsisch betroffene
Identitäten bleibt bei der allgemeinen Policy. Können die wirksamen
Einschränkungen im Messprofil nicht gegen dessen reale Ports durchgesetzt
werden, braucht der Guard als eigener Vorläufer einen weiteren Slice.

Die neutrale Komposition weist Objektbefehle ab, wenn sich unter dem aktiven Modell
ein direkter oder indirekter Eingabewert mit Rechtewirkung ändert und eine
vollständige Vorschau samt Vergleich der eigenen Vorteile fehlt. Unveränderte
Eingaben und die Anlage im versionierten Kontrollmodell bleiben zulässig.

## 4. Trigger

**Start** (`next` → `in-progress`):
[slice-267](../done/slice-267-signierten-mandantenmodellstand-aktivieren.md)
ist auf `main` und am realen Mandantenmodellstand belegt. Slice 263 belegt die Worker-Sperre,
Snapshot-Prüfung und ausgelieferte CSV. Das Sicherheitsprofil legt die zulässige Erstbestimmungsregel fest;
der Implementer belegt sie mit Open-Input-Cause-Daten des realen
Objektports. Steuerung und Worker verwenden die gleiche neutrale Typregistrierung.

- `in-progress` → `next`, wenn ein eigenständiger Principal-/Personen- oder
  Ursachenspeicher vorgezogen werden muss.
- `in-progress` → `open`, wenn der beobachtete Guard, die Policy-Auswertung
  oder einer der Pflichtbelege nicht produktiv erreichbar ist.

## 5. Closure-Trigger

Beide Modellstände bewirken nachweislich unterschiedliche Sperrmodi im
realen Worker. Fehlender oder falsch geladener Stand, Fehler des
Sicherheitsprofils und Modellwechsel werden im produktiven Orakel erkannt.
Slice 049 kann die zugesagten Vollbestände messen.

## 6. Risiken und offene Punkte

- Ein Modellwechsel macht vorbereitete Arbeit ungültig. PostgreSQL-Fall für
  Neubeginn ohne Wirkung der alten Version. **Ausgang:** entfallen, Wechsel und Neubeginn sind belegt.
- Der Lauf lädt Modell und Regel über unterschiedliche Autorisierungswege.
  Steuerung und Replikat verwenden die verifizierte Modellquelle.
  **Ausgang:** entfallen, der getrennte Prozesslauf hält Stand und beide ADVANCE-Commits fest.

## 7. Closure-Notiz

- **Was hat funktioniert.** Der produktive PostgreSQL-Fall verwendet signiertes Kontroll- und Folgemodell,
  Anlage und Urheber aus dem Objektport sowie den Rechtezähler je wirksamer Änderung. Der getrennte Lauf
  von Steuerung und Replikat bestätigt die beiden Aufträge, den Zähleranstieg und wertfreie Audit-Ereignisse.
  [Verifikation](../../../reviews/2026-12-08-slice-268-verifikation.md).
- **Was ging anders als geplant.** Modellladeabweisungen erhalten den konkreten Auditgrund mit dem Retry-CAS.
  Der begrenzte Objektpfad weist Änderungen eigener Modell-Eingaben ab. Die Gegenproben halten direkte und
  transitive Modellreferenzen auseinander.
- **Steering-Loop-Eintrag.** Die Probe für eine Commit-Sperrfolge beobachtet den realen Modellworker, den
  Job-CAS, die Bereinigung offener Kausalzeilen und den Audit-Kettenkopf in derselben Transaktion.
- **Beobachtungs-Register.** `BEO-ALL/tragende-stelle-ohne-fall` erhält den Beleg der Sperrfolge.
- **Folge-Slices.** Slice 049 misst die beiden Vollbestände. Slice 073 trägt in Wave 004 die vollständige
  Referenzkomposition und die Voraussetzungen zur Auflösung von CO-008 R-32.

## 8. Sub-Area-Prüfungen und Modus-Begründung

**Vorgelagert — Sub-Area-Wahl prüfen:** Default-Sub-Area `*`.

**Vorgelagert — offene Beobachtungen sichten:** `BEO-ALL/tragende-stelle-ohne-fall`
trägt Sperrmodus-, Auswertungs- und Vorteilsgrenzen-Orakel. Registerstand vor Start prüfen.

**Modus-Begründungsblock — Umfang.** Alle berührten Sub-Areas GF nach `harness/conventions.md`.
