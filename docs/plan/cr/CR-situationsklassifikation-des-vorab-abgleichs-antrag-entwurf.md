# CR — Situationsklassifikation des Vorab-Abgleichs

**Projekt:** ida-open/open-iam

**Status:** Antrag (überarbeitete Fassung, 2026-12-20; Erstentwurf 2026-12-19)

**Vergebene Kennung:** vorzuschlagen als nächstfreie funktionale Anforderung des Lastenhefts
(Stand der Analyse: höchste bekannte Kennung
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)); endgültige Kennung vergibt
die Annahme.

**Änderungsart:** Funktionale Ergänzung ohne Änderung der Port-Verträge und der
Signatur-Baseline

## 1. Ausgangssituation und Motivation

Die Adapter-Lastenhefter der Zielprojekte (Zitadel, Authentik, Auth0, OpenAM und die geplanten
Open-NET- und Open-PAM-Ziele) formulieren in ihren Happy-/Boundary-/Negative-Pfaden durchgängig
dieselben Beziehungszustände zwischen Framework-Bestand und Zielbestand: vorhanden und
eindeutig zugeordnet, im Ziel fehlend, mehrdeutig zugeordnet, ohne Eigentumsnachweis, außerhalb
des Verwaltungsbereichs, verwaist. Diese Zustände sind bisher nur implizit in den
Einzelanforderungen und Negativfällen benannt; eine benannte, vollständige und testbare
Klassifikation des Vorab-Abgleichs ist nicht gefordert.

Eine Analyse des Reconciliation-Ansatzes von OpenIDM (ForgeRock-OpenIDM, Situationen wie `ABSENT`,
`CONFIRMED`, `AMBIGUOUS`, `UNQUALIFIED`, `SOURCE_MISSING` mit Qualifier-Zählern und je Mapping
konfigurierten Aktionen) zeigt zwei Dinge: erstens, dass eine benannte Situationsklassifikation
mit verpflichtenden Schutzaktionen der deutlich belastbarere Ansatz ist als implizite
Einzelfälle; zweitens, dass OpenIDM diese Stärke mit ausführbarem Kundencode
(`correlationQuery`, Hooks) erkauft — ein Modell, das Open IAM begründet ablehnt
([LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik): ausschließlich
deklarative Kundenlogik).

Die Lücke liegt nicht in den Ports: `ProvisioningTarget` liefert mit Vorab-Abgleich, stabiler
Kennung, Eigentumsmerkmalen und Istzustandsablesung bereits alle Fakten. Die Lücke ist, dass die
Klassifikation dieser Fakten zu benannten Situationen und ihre verpflichtenden Mindestaktionen
nicht als Kernverhalten gefordert, dokumentiert und geprüft sind.

## 2. Ziel und Abgrenzung

Das Framework klassifiziert das Ergebnis des Vorab-Abgleichs je verwaltetem Objekt in benannte,
vollständige Situationen und sichert die Schutzaktionen vertraglich ab, ohne die Port-Verträge,
die Signatur-Baseline oder die Connector-Verträge zu ändern. Die Klassifikation ist Teil der
fachdomänenunabhängigen Provisionierung
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)) und damit auch für
künftige Fachdomänen
(Open NET, Open PAM) nutzbar, ohne dass diese Gegenstand dieses Antrags sind.

Nicht Gegenstand sind: Änderungen an `blf-api` oder `open-iam-api` (Signatur-Baseline, Contract
Tests), neue Port-Methoden, eine Konfigurationssprache für Korrelationen, ausführbarer
Kundencode (ausdrücklich abgelehnt), fachliche Entscheidungslogik in der Engine, Änderungen an
bestehenden Connector-Verträgen, Open NET und Open PAM als Liefergegenstand oder Voraussetzung.

## 3. Beantragte Lastenheftänderung

#### Situationsklassifikation des Vorab-Abgleichs (vorgeschlagene Kennung: LH-FA-63)

**Beschreibung:** Das Framework klassifiziert das Ergebnis des Vorab-Abgleichs je verwaltetem
Objekt in benannte, vollständige Situationen und erzwingt die zugehörigen Schutzaktionen.
Situation und fachliche Aktion sind getrennt: die Klassifikation ist technisches Verhalten der
fachdomänenunabhängigen Provisionierung des BLF (nicht des BLF-Kerns, der ohne Provisionierung
nutzbar bleibt, und nicht der IAM-Bibliotheken), die Behandlung bleibt deklarative fachliche
Logik.

- a) Jedes verwaltete Objekt wird im Vorab-Abgleich genau einer der Situationen zugeordnet:
  **bestätigt** (eindeutig zugeordnet, verwaltet), **ziel-fehlend** (verwaltet, Ziel existiert
  nicht), **mehrdeutig** (Zuordnung nicht eindeutig oder nicht lesbar), **fremd** (gleicher Name
  oder gleiche Abgleichsmerkmale ohne Eigentumsnachweis), **außerhalb-der-Verwaltung** (Objekt
  erfüllt die Verwaltungskriterien nicht mehr) und **verwaist** (verwaltete Ressource ohne
  lebenden fachlichen Bedarf). Die Situationen sind dokumentiert, vollständig und schließen sich
  gegenseitig aus; nicht klassifizierbare Objekte gelten als mehrdeutig.
- b) Die Klassifikation trennt zwei Eingangsdaten: die **Zielbestandsfakten** des generischen
  Connectors (Treffer, Abwesenheit, Nicht-Lesbarkeit) und die **Bedarfsinformation** der
  Fachdomäne (besteht für die Ressource ein lebender fachlicher Bedarf?). Der Connector meldet
  nur Zielbestandsfakten, nie Bedarf. Die Bedarfsinformation liefert die Fachdomäne aus ihrem
  deklarierten Sollzustand. Die Klassifikation erfordert keine zusätzlichen Aufrufe, keine neuen
  Port-Methoden und kein Netzwerk; die Zuordnung wird aus den Eigentumsmerkmalen und der stabilen
  Kennung bestimmt, eine Treffermenge wird nicht vorausgesetzt. Die Signatur-Baseline bleibt
  unverändert.
- c) Der generische Connector liefert keine Treffermenge. Die Eindeutigkeit der Zuordnung wird
  stattdessen über die **Eigentumsmerkmale und die stabile Kennung** bestimmt: Ein Treffer mit
  eigenen Eigentumsmerkmalen und passender stabiler Kennung ist *bestätigt*. Ein Treffer ohne
  eigene Eigentumsmerkmale ist *fremd*, **sofern nicht der lokale Eigentumsbeleg des
  Framework-Bestands nach Entscheidung 1 (§6) trägt**; dann ist die Einstufung *bestätigt*, und
  die Zielmerkmale werden im selben Auftrag dokumentiert nachgezogen, **soweit der Connector
  Eigentumsmerkmale unterstützt**; unterstützt er sie nicht, trägt der lokale Eigentumsbeleg die
  Einstufung allein, und ein Nachzug wird nicht verlangt. Kein Treffer ist
  *ziel-fehlend*. **Mehrdeutig** entsteht
  nur aus beobachteten Widersprüchen: mehrere Objekte mit denselben Abgleichsmerkmalen,
  widersprüchliche Eigentumsmerkmale oder (bei fehlenden eigenen Merkmalen) widersprechende
  fremde Merkmale trotz lokalem Eigentumsbeleg. **Nicht lesbar** (etwa UNREADABLE) ist nicht
  klassifizierbar
  und wird wie mehrdeutig behandelt. Mehrdeutige und nicht klassifizierbare Objekte führen nie zu
  einem Schreibzugriff; betroffene Aufträge werden gesperrt und gemeldet. Ein „erster Treffer
  gewinnt" existiert nicht.
- d) **Fremd** begründet keine automatische Übernahme; das Objekt wird gemeldet, nicht verändert.
  Eine **Erstübernahme** ist allein möglich als ausdrücklich fachlich autorisierte und
  freigegebene Operation unter definierten Voraussetzungen: Ziel liegt im freigegebenen
  Verwaltungsbereich, das Zielobjekt trägt keine widersprechenden fremden Eigentumsmerkmale, und
  die Identität ist über die Abgleichsmerkmale nachgewiesen. Vor der Freigabe wird ausgewiesen,
  welche Felder und Zuordnungen das Zielobjekt durch die Übernahme erhalten würde. Die
  freigegebene Erstübernahme ist der **einzige erlaubte Schreibzugriff** auf das fremde Objekt:
  innerhalb dieser einen Operation werden die eigenen Eigentumsmerkmale gesetzt **und** die für
  den Sollzustand notwendigen Feldänderungen durchgeführt; danach wird das Ergebnis verifiziert
  und das Objekt neu klassifiziert. Außerhalb einer freigegebenen Erstübernahme bleibt ein
  fremdes Objekt unangetastet. **Außerhalb-der-Verwaltung** begründet keine Übernahme
  (in Verbindung mit [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i).
- e) **Verwaist** wird über den fachlichen Bedarf bestimmt, nicht über einzelne Quellen: Eine
  Ressource ist erst verwaist, wenn kein lebender fachlicher Bedarf für sie besteht. Entfällt
  bei einer geteilten Ressource nur einer von mehreren Bedarfen, ist sie **nicht verwaist** und
  wird nicht entfernt; ihr Sollzustand wird aber aus dem verbleibenden Bedarf **neu abgeleitet
  und abgeglichen**, sodass abgeleitete Inhalte der Ressource (etwa Mitgliedermengen) sich
  entsprechend dem verbleibenden Bedarf ändern können, ohne dass der verbleibende Bedarf
  beeinträchtigt wird (in Verbindung mit
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c). **Verwaist hat Vorrang
  vor bestätigt:**
  Entfällt der letzte lebende Bedarf einer eindeutig verwalteten Ressource, wird sie im nächsten
  Abgleich als *verwaist* eingestuft; die Regeln dazu trifft Entscheidung 3 (§6). Eine
  unvollständige Bestandsaufnahme
  begründet keine Verwaist-Einstufung (in Verbindung mit
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h). Ebenso begründet eine
  **unvollständige Bedarfsermittlung** keine Verwaist-Einstufung: Die Ressource bleibt in ihrer
  bisherigen Einstufung und ist für Entfernungen gesperrt. Verwaiste Ressourcen werden
  erkannt und gemeldet (Bestandsaufnahme und verwaiste Konten nach
  [LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)); die
  Behandlung
  (Entzug, Neubewertung, Meldung) bleibt fachlich autorisiert und auditiert. Eine stillschweigende
  Löschung oder Übernahme findet nicht statt.
- f) **Gewünschte Abwesenheit:** Ist Abwesenheit der Sollzustand, ist ein fehlendes Ziel bereits
  der erfüllte Zustand; *ziel-fehlend* löst in diesem Fall keinen Schreibzugriff aus. Nach einem
  Schreibversuch mit unbekanntem Ausgang wird der Zielzustand **über die Eigentumsmerkmale und
  die Auftragsreferenz** abgeglichen: Trägt ein Zielobjekt die Eigentumsmerkmale dieses Auftrags,
  ist der frühere Versuch wirksam geworden; sein Zustand wird verifiziert statt wiederholt.
  Lässt sich verspätete Wirksamkeit nicht ausschließen, bleibt die Wiederholung unzulässig,
  **die sich allein auf die Schlüsselgleichheit stützt** (in Verbindung mit
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f); der
  Auftrag bleibt gesperrt oder quarantänisiert, und die Fortsetzung erfolgt allein durch eine
  autorisierte, auditierte Freigabe, die keine Schutzgrenze aufhebt. Eine fehlende
  Schlüsselgarantie sperrt nur diese Form der Wiederholung: Sicher ist eine Wiederholung auch,
  wenn sie als **bedingtes Schreiben gegen eine gelesene Version** ausgeführt wird und ein
  verspätet wirksam werdender Erstaufruf die Bedingung scheitern lässt. Sicher ist eine
  Wiederholung ferner bei nachgewiesenem **`CONVERGENT_SET`**: Der Worker liest nach Ablauf von
  `lateEffectBound` seit Ende des Schreibaufrufs erneut; weicht der gelesene Zustand vom
  freigegebenen Soll ab, darf der Worker unter den geltenden Schreibprüfungen ohne manuelle
  Freigabe fortsetzen. Die Regeln dazu trifft Entscheidung 2 (§6). Ein Wiederholen allein nach
  Zeitablauf ist unzulässig.
- g) Die Klassifikation ist fachdomänenunabhängig nutzbar und Teil der generischen
  Provisionierung ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung)); die
  Fachdomäne entscheidet über die Behandlung je Situation
  deklarativ. Die Engine entscheidet keine fachlichen Konflikte.
- h) Je Situation ist die verpflichtende Mindestaktion dokumentiert und durch Kern-Tests
  gesichert: bestätigt (Abgleich und Ausführung), ziel-fehlend (Anlage nach Freigabe, sofern
  Anwesenheit verlangt ist), mehrdeutig (Sperre und Meldung, kein Schreiben), fremd (Meldung,
  kein Schreiben; Erstübernahme nur nach Buchstabe d), außerhalb-der-Verwaltung (Meldung, kein
  Schreiben), verwaist (Meldung, fachliche Behandlung). Negativfälle je Situation sind
  Bestandteil der Tests.
- i) Ausführbarer Kundencode ist an keiner Stelle der Klassifikation zulässig; Korrelationen
  beruhen ausschließlich auf deklarativen Abgleichsmerkmalen und Eigentumsmerkmalen
  (in Verbindung mit
  [LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)).

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Ein verwaltetes Objekt mit Eigentumsmerkmalen, dessen Zielobjekt unter
  den Abgleichsmerkmalen existiert. Wenn: der Vorab-Abgleich läuft. Dann: wird die Situation
  *bestätigt* klassifiziert und der Auftrag nach Freigabe ausgeführt und verifiziert.
- **Boundary (ziel-fehlend):** Gegeben: Ein verwaltetes Objekt ohne Zielobjekt. Wenn: der
  Vorab-Abgleich läuft. Dann: wird *ziel-fehlend* klassifiziert und nur nach Freigabe angelegt;
  ein zweites Zielobjekt entsteht nicht.
- **Negative (mehrdeutig):** Gegeben: Zwei Zielobjekte passen zu den Abgleichsmerkmalen. Wenn: der
  Vorab-Abgleich läuft. Dann: wird *mehrdeutig* klassifiziert, es findet kein Schreiben statt,
  und der Auftrag wird gesperrt und gemeldet.
- **Negative (fremd):** Gegeben: Ein Zielobjekt mit gleichem Namen ohne Eigentumsmerkmale. Wenn:
  der Vorab-Abgleich läuft. Dann: wird *fremd* klassifiziert und das Objekt nicht verändert.
- **Boundary (außerhalb-der-Verwaltung):** Gegeben: Ein vormals verwaltetes Objekt erfüllt die
  Verwaltungskriterien nicht mehr. Wenn: der Abgleich läuft. Dann: wird *außerhalb-der-Verwaltung*
  klassifiziert; eine Übernahme findet nicht statt, die Behandlung bleibt der fachlichen
  Entscheidung überlassen.
- **Boundary (verwaist, geteilte Ressource):** Gegeben: Eine verwaltete Ressource, die zwei
  lebende fachliche Bedarfe bedient, und einer der Bedarfe entfällt. Wenn: der Abgleich läuft.
  Dann: wird die Ressource **nicht** als *verwaist* klassifiziert und nicht entfernt; ihr
  Sollzustand wird aus dem verbleibenden Bedarf neu abgeleitet, und der Abgleich darf abgeleitete
  Inhalte der Ressource (etwa Mitgliedermengen) entsprechend dem verbleibenden Bedarf ändern.
- **Boundary (verwaist, vollständiger Bedarfsfall):** Gegeben: Ein Zielobjekt mit
  Eigentumsmerkmalen, für das kein lebender fachlicher Bedarf mehr besteht. Wenn: die
  Bestandsaufnahme läuft. Dann: wird *verwaist* klassifiziert und gemeldet; eine stillschweigende
  Löschung oder Übernahme findet nicht statt.
- **Boundary (verwaist, unvollständige Inventur):** Gegeben: Eine unvollständige
  Bestandsaufnahme. Wenn: sie ausgewertet wird. Dann: begründet sie keine Verwaist-Einstufung.
- **Boundary (gewünschte Abwesenheit):** Gegeben: Abwesenheit ist der Sollzustand, das Ziel
  existiert nicht. Wenn: der Abgleich läuft. Dann: gilt der Sollzustand als erfüllt; es findet
  kein Schreibzugriff statt.
- **Boundary (Wiederholung mit Eigentumsmerkmalen):** Gegeben: Eine Anlage wurde abgeschickt, der
  Ausgang ist unbekannt, und der Abgleich findet ein Zielobjekt mit den Eigentumsmerkmalen dieses
  Auftrags. Wenn: der Auftrag wiederaufgenommen wird. Dann: wird nicht erneut angelegt, sondern
  der Zustand des Treffers verifiziert und fortgefahren.
- **Negative (Wiederholung ohne Nachweis):** Gegeben: Der Ausgang ist unbekannt, das Ziel sichert
  keine Idempotenz zu, ein Abgleich schließt verspätete Wirksamkeit nicht aus, und ein bedingtes
  Schreiben ist nicht verfügbar. Wenn: dieselbe Anlage allein über die Schlüsselgleichheit
  wiederholt werden soll. Dann: bleibt der Auftrag gesperrt oder quarantänisiert; die Fortsetzung
  erfolgt nur durch autorisierte, auditierte Freigabe, nie durch Zeitablauf.
- **Boundary (bedingtes Schreiben, Entscheidung 2):** Gegeben: Der Ausgang einer Anlage ist
  unbekannt, das Ziel sichert keine Schlüsselgarantie zu, aber bedingtes Schreiben gegen eine
  gelesene Version ist verfügbar. Wenn: die Wiederholung als bedingtes Schreiben ausgeführt wird
  und der Erstaufruf verspätet wirksam wurde. Dann: scheitert die Bedingung, es entsteht keine
  zweite Wirkung, und der Istzustand wird verifiziert.
- **Boundary (CONVERGENT_SET, Entscheidung 2):** Gegeben: Der Ausgang einer Anlage ist
  unbekannt, das Ziel weist `CONVERGENT_SET` nach, und `lateEffectBound` ist seit Ende des
  Schreibaufrufs abgelaufen. Wenn: der Worker erneut liest und der gelesene Zustand vom
  freigegebenen Soll abweicht. Dann: setzt der Worker unter den geltenden Schreibprüfungen ohne
  manuelle Freigabe fort; entspricht der gelesene Zustand dem Soll, wird er verifiziert statt
  geschrieben.
- **Boundary (Erstübernahme):** Gegeben: Ein Zielobjekt ohne fremde Eigentumsmerkmale, im
  Verwaltungsbereich, mit ausdrücklich autorisierter und freigegebener Übernahme, die
  notwendige Feldänderungen am Zielobjekt erfordert. Wenn: die Übernahme ausgeführt wird. Dann:
  werden die eigenen Eigentumsmerkmale und die Feldänderungen in dieser einen Operation
  durchgeführt, das Ergebnis verifiziert und das Objekt danach neu klassifiziert.
- **Negative (Erstübernahme ohne Freigabe):** Gegeben: Ein Zielobjekt mit widersprechenden
  fremden Eigentumsmerkmalen. Wenn: eine Übernahme ohne ausdrückliche Freigabe ansteht. Dann:
  bleibt das Objekt *fremd* und wird nicht verändert.
- **Boundary (Bestimmung ohne Treffermenge):** Gegeben: Der Connector liefert keine Treffermenge;
  der Abgleich findet genau ein Objekt mit eigenen Eigentumsmerkmalen und passender Kennung.
  Wenn: der Vorab-Abgleich läuft. Dann: wird *bestätigt* klassifiziert; die fehlende
  Treffermenge allein begründet keine Mehrdeutigkeit.
- **Negative (nicht lesbar):** Gegeben: Der Connector meldet das Zielobjekt als nicht lesbar.
  Wenn: der Vorab-Abgleich läuft. Dann: gilt das Objekt als nicht klassifizierbar und wird wie
  *mehrdeutig* behandelt; es findet kein Schreiben statt.
- **Negative (nicht klassifizierbar):** Gegeben: Ein Objekt lässt sich keiner Situation eindeutig
  zuordnen. Wenn: der Vorab-Abgleich läuft. Dann: gilt es als *mehrdeutig*; es findet kein
  Schreiben statt.
- **Boundary (Merkmalsnachzug, Entscheidung 1):** Gegeben: Ein eindeutig identifizierter Treffer
  ohne eigene Zielmerkmale, mit lokalem Eigentumsbeleg, ohne widersprechende fremde Merkmale, und
  ein Connector, der Eigentumsmerkmale unterstützt. Wenn: der Vorab-Abgleich läuft. Dann: wird
  *bestätigt* klassifiziert, und die Zielmerkmale werden im selben Auftrag dokumentiert
  nachgezogen.
- **Boundary (ohne Markerunterstützung, Entscheidung 1):** Gegeben: Ein Connector ohne
  Unterstützung für Eigentumsmerkmale, ein eindeutig identifizierter Treffer und ein lokaler
  Eigentumsbeleg. Wenn: der Vorab-Abgleich läuft. Dann: wird *bestätigt* klassifiziert; ein
  Nachzug wird nicht verlangt.
- **Negative (Merkmalsverlust mit fremden Merkmalen, Entscheidung 1):** Gegeben: Ein Treffer ohne
  eigene Zielmerkmale, aber mit widersprechenden fremden Eigentumsmerkmalen, trotz lokalem
  Eigentumsbeleg. Wenn: der Vorab-Abgleich läuft. Dann: wird *mehrdeutig* klassifiziert; es findet
  kein Schreiben statt.
- **Boundary (sichere Wiederholung, Entscheidung 2):** Gegeben: Der Ausgang einer Anlage ist
  unbekannt, und das Ziel sichert für denselben Idempotenzschlüssel verbindliche
  at-most-once-Semantik zu, die verspätete Wirksamkeit des Erstaufrufs einschließt. Wenn: dieselbe
  Anlage wiederholt wird. Dann: entsteht keine zweite Wirkung, und das Ergebnis wird über den
  Schlüssel oder den Zielzustand festgestellt.
- **Boundary (unvollständige Bedarfsermittlung, Entscheidung 3):** Gegeben: Eine eindeutig
  verwaltete Ressource, deren Bedarf nicht vollständig ermittelbar ist. Wenn: der Abgleich läuft.
  Dann: erfolgt keine Verwaist-Einstufung; die bisherige Einstufung bleibt, und die Ressource ist
  für Entfernungen gesperrt.

## 4. Prüfform und Nachweise

1. **Bibliothekstests der Provisionierung:** Unit-Tests je Situation ohne Testumgebung, in der
   fachdomänenunabhängigen Provisionierungsbibliothek des BLF, einschließlich der Negativfälle
   (mehrdeutig, fremd, nicht klassifizierbar) und der Vollständigkeit der Zuordnung
   (jedes Testobjekt erhält genau eine Situation).
2. **Dokumentation:** Die Situationsnamen und ihre Mindestaktionen werden in der technischen
   Spezifikation dokumentiert; die Adapter-Lastenhefter verweisen künftig auf die benannten
   Situationen statt sie implizit zu wiederholen.
3. **Keine Port-Änderung:** Nachweis, dass `blf-api`/`open-iam-api` und die Contract-Tests
   unverändert bleiben; `make gates` bleibt ohne Anpassung der Signatur-Baseline grün.
4. **Abgrenzungstest:** Nachweis, dass keine Korrelations- oder Hook-Schnittstelle entsteht, die
   ausführbaren Kundencode zulässt (Prüfung gegen
   [LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)).
5. **Entscheidungstests:** Die fachlichen Entscheidungen (§6) sind gesondert geprüft:
   dokumentierter Merkmalsnachzug nach Entscheidung 1 nur bei Connector-Unterstützung für
   Eigentumsmerkmale (einschließlich der Negativfälle widersprechender fremder Merkmale und
   fehlender Markerunterstützung), die drei sicheren Wiederholungswege nach Entscheidung 2
   (at-most-once-Zusicherung; bedingtes Schreiben gegen eine gelesene Version; `CONVERGENT_SET`
   mit erneutem Lesen nach Ablauf von `lateEffectBound` und Fortsetzen ohne manuelle Freigabe bei
   Abweichung vom freigegebenen Soll) und der
   konservative Fallback bei unvollständiger Bedarfsermittlung nach Entscheidung 3.

## 5. Einordnung und Reihenfolge

Der Antrag ist unabhängig von Open NET und Open PAM annehmbar. Er bindet die geteilte
fachdomänenunabhängige Provisionierungsbibliothek des BLF: Open NET und Open PAM, die diese
Bibliothek einbinden, erben die Situationsklassifikation und ihre verpflichtenden Mindestaktionen
dadurch vollständig, ohne sie selbst zu spezifizieren, zu kopieren oder abweichend zu
implementieren. Eine Abweichung wäre nur durch eine eigene, ausdrückliche fachliche Anforderung
der jeweiligen Fachdomäne möglich; die Schutzaktionen (kein Schreiben bei mehrdeutig, fremd,
nicht klassifizierbar) sind nicht abdingbar. Da die Port-Verträge von Open NET und Open PAM noch
nicht entworfen sind, können die Situationsnamen dort unverändert als geteiltes Vokabular
übernommen werden.

Er greift einschränkend in keine bestehende Anforderung ein; alle Schutzgrenzen
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e, i;
[LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten);
[LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)) bleiben
unverändert gültig und werden durch die Klassifikation ausdrücklich
gestützt.

## 6. Fachliche Entscheidungen (Antrag)

**Entscheidung 1 — Lokaler Eigentumsbeleg bei fehlendem Zielmarker:** Fehlen am eindeutig
identifizierten Treffer die eigenen Zielmerkmale, gilt der lokale Eigentumsbeleg des
Framework-Bestands (Referenz und stabile Kennung) als tragfähig, wenn der Abgleich das Objekt
eindeutig identifiziert und das Objekt keine widersprechenden fremden Eigentumsmerkmale trägt.
Die Einstufung ist *bestätigt*. Die fehlenden Zielmerkmale werden im selben Auftrag dokumentiert
nachgezogen, **soweit der Connector Eigentumsmerkmale unterstützt**; unterstützt er sie nicht,
trägt der lokale Eigentumsbeleg die Einstufung allein, und ein Nachzug wird nicht verlangt. Trägt
das Objekt widersprechende fremde Merkmale oder bleibt die Identität
mehrdeutig, gilt *mehrdeutig*. Ohne lokalen Eigentumsbeleg gilt das Objekt als *fremd*.
*Begründung:* Ohne diese Regel würde ein Verlust der Zielmerkmale (Restore im Ziel, manuelles
Entfernen) jede verwaltete Ressource unverwaltbar machen; die Sicherheit bleibt gewahrt, weil
Identitätsprüfung und Fremdmerkmal-Prüfung erhalten bleiben und der Nachzug — wo möglich —
dokumentiert ist.

**Entscheidung 2 — Sichere Wiederholung nach unbekanntem Ausgang:** Es gibt drei sichere Wege
der Wiederholung. **Erstens** ist eine Wiederholung mit demselben Idempotenzschlüssel sicher
genau dann, wenn das Ziel für diesen Schlüssel verbindliche at-most-once-Semantik zusichert, die
auch einen verspätet wirksam werdenden Erstaufruf einschließt, und das Ergebnis der Operation über
den Schlüssel oder den Zielzustand feststellbar ist. **Zweitens** ist eine Wiederholung ohne
Schlüsselgarantie sicher, wenn sie als bedingtes Schreiben gegen eine gelesene Version ausgeführt
wird und ein verspätet wirksam werdender Erstaufruf die Bedingung scheitern lässt; das
Bedingungsergebnis ist verifiziert feststellbar. **Drittens** gilt bei nachgewiesenem
`CONVERGENT_SET`: Der Worker liest nach Ablauf von `lateEffectBound` seit Ende des Schreibaufrufs
erneut; weicht der gelesene Zustand vom freigegebenen Soll ab, darf der Worker unter den
geltenden Schreibprüfungen ohne manuelle Freigabe fortsetzen. Eine fehlende Schlüsselgarantie
sperrt allein die Wiederholung, die sich auf die Schlüsselgleichheit stützt; jede andere
Wiederholung bleibt den drei genannten Wegen oder der autorisierten, auditierten Freigabe nach
Sperre oder Quarantäne vorbehalten.
*Begründung:* Alle drei Wege schließen eine zweite Wirkung strukturell aus — At-most-once über
den Schlüssel, Bedingungsverletzung über die gelesene Version, und bei `CONVERGENT_SET` macht die
zeitliche Schranke `lateEffectBound` verspätete Wirksamkeit beobachtbar, bevor fortgesetzt wird;
jedes weichere Kriterium wäre ein Wahrscheinlichkeitsurteil über einen unbekannten Ausgang.

**Entscheidung 3 — Vorrang bei Entfall des letzten Bedarfs:** *Verwaist* hat Vorrang vor
*bestätigt*: *Bestätigt* setzt einen lebenden fachlichen Bedarf voraus; entfällt der letzte
lebende Bedarf einer eindeutig verwalteten Ressource, wird sie im nächsten Abgleich als
*verwaist* eingestuft. *Verwaist* begründet keine automatische Entfernung; sie wird gemeldet,
und die Entfernung erfolgt nur mit ausdrücklich fachlich autorisierter Vorgabe und Löschfreigabe
([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) c: erst der Wegfall des
letzten Bedarfs kann eine Entfernung auslösen, ist allein aber
keine Löschfreigabe). Ist die Bedarfsermittlung nicht vollständig, erfolgt keine
Verwaist-Einstufung; die Ressource bleibt in ihrer bisherigen Einstufung und für Entfernungen
gesperrt. *Begründung:* Die Präzedenz ist eindeutig (Bedarf vor Bestand), und der Fallback ist
konservativ: eine unvollständige Bedarfsermittlung darf nie in eine Entfernung münden.

## 7. Verweise

- Analysegrundlage: „Der Reconciliation-Ansatz von OpenIDM" (Zusammenfassung und Übertragbarkeit
  auf IDA, Dezember 2026) — Situationstabellen und Prüfaufträge
- ForgeRock-OpenIDM-Wiki, „Situation Handling for Sync"
- ida-open/open-iam: `spec/lastenheft.md`
  ([LH-FA-46](../../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik)),
  `docs/plan/cr/CR-fachdomaenenunabhaengige-provisionierung.md` (Formatvorlage und Bezug)