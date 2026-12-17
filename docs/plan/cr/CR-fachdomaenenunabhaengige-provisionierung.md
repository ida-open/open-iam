# CR — Fachdomänenunabhängige Provisionierung

**Projekt:** ida-open/open-iam  
**Status:** Angenommen (2026-12-17), Lastenheft 0.105.0  
**Vergebene Kennung:** Abschnitt 3 „Fachdomänenunabhängige Provisionierung“
[LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung);
die Restore-Anforderung in l) ist
[LH-FA-55](../../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore),
die Anforderung der dynamischen Policy in §4
[LH-FA-61](../../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)  
**Entscheidung des Auftraggebers (2026-12-17):** alle Vorschläge angenommen, mit zwei Änderungen: l) verweist für die
Sperre erlaubender Aufträge und ihre Freigabe auf die Anforderung, die der Antrag zu den Einschränkungen nach dem
Restore anlegt, statt deren Text zu wiederholen; dieser Antrag wird zuletzt angenommen (§6).  
**Änderungsart:** Funktionale Erweiterung und architektonische Generalisierung

## 1. Ausgangssituation und Motivation

Open IAM baut auf dem eigenständig nutzbaren Business Logic Framework (BLF) auf. Der Driven Port `ProvisioningTarget`
ist bereits weitgehend generisch; Sollzustandsableitung, Kontomodell und Teile der Auftragsverarbeitung sind jedoch an
IAM gebunden. Andere Fachdomänen können die Provisionierung nicht unabhängig von IAM nutzen.

Ein motivierender Anwendungsfall ist Open NET als eigenständige Fachdomäne für Network Access Governance, etwa für
Kommunikationsberechtigungen, Ingress, Egress und Firewall-Regeln. Open NET ist weder Liefergegenstand noch
Voraussetzung für die Abnahme dieses CR.

## 2. Ziel und Abgrenzung

Das BLF erhält eine optional nutzbare, fachdomänenunabhängige Provisionierung. IAM nutzt die gemeinsamen technischen
Mechanismen unter Erhalt sämtlicher bestehender fachlicher und sicherheitsbezogener Zusagen. Fachdomänen bestimmen den
Sollzustand; die Provisionierung gleicht ihn kontrolliert mit dem Ziel ab.

Nicht Gegenstand sind Open NET und seine Connectoren, allgemeine Infrastrukturverwaltung, zusätzliche Operationen
bestehender IAM-Connectoren, Änderungen an IAM-Lebenszyklen, ein verpflichtender Server oder die Auslagerung des BLF in
ein eigenes Repository.

## 3. Beantragte Lastenheftänderung

#### Fachdomänenunabhängige Provisionierung

**Beschreibung:** Das Framework stellt eine eigenständig nutzbare, fachdomänenunabhängige Provisionierung bereit, die
deklarativ bestimmte Sollzustände fachlicher Ressourcen über austauschbare Connectoren mit externen Zielsystemen
abgleicht.

- a) Die generische Provisionierung ist ohne IAM-spezifische Module, Typen, Regeln und Lebenszyklen nutzbar.
- b) Fachdomänen können eigene Quellobjekttypen, Zielobjektklassen, Sollzustände, Lebenszyklen und zulässige
  Zieloperationen definieren. Ein IAM-Kontolebenszyklus wird nicht vorausgesetzt. Löschung bedarf einer ausdrücklichen
  autorisierten Vorgabe und einer freigegebenen Zieloperation.
- c) Ein Quellobjekt kann mehrere Zielressourcen in einem oder mehreren Zielen benötigen; eine Zielressource kann
  mehreren Quellobjekten dienen. Ressourcen sind innerhalb ihrer Mandanten- und Zielbindung eindeutig unterscheidbar.
  Verwaltungsbereiche sind auch über Zielbindungen, Mandanten und Fachdomänen hinweg eindeutig abgegrenzt oder
  nachweislich koordiniert. Nicht sicher abgrenzbare oder koordinierbare Bereiche werden nicht zum Schreiben
  freigegeben. Bei unabhängigen Installationen ist die nachweisbare Abgrenzung eine Betreiberpflicht; eine globale
  Erkennung unbekannter Bindungen wird nicht zugesagt. Der Wegfall eines Bedarfs darf verbleibende berechtigte Bedarfe
  nicht beeinträchtigen. Erst der Wegfall des letzten Bedarfs kann eine fachlich autorisierte Entfernung auslösen; er
  allein ist keine Löschfreigabe.
- d) Die fachliche Ableitung und Zusammenführung des Sollzustands liegt in der jeweiligen Fachdomäne. Kundenspezifische
  Ableitungen, Abbildungen und Entscheidungen unterliegen
  [LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik).
  Implementierungen von Fachdomänen und Connectoren über veröffentlichte Ports sind davon zu unterscheiden; beliebiger
  ausführbarer Kundencode wird nicht zugelassen.
  Connectoren enthalten keine fachliche Entscheidungslogik.
- e) Je verwalteter Ressource liegt höchstens ein zur Ausführung freigegebener Sollzustand vor. Nicht aufgelöste
  Konflikte sperren betroffene Änderungen und werden gemeldet. Eine Ausnahme ist allein eine eindeutige, deklarativ
  priorisierte und fachlich autorisierte Schutzmaßnahme, deren sichere Ausführung nachgewiesen ist; die Engine
  entscheidet keine fachlichen Konflikte. Vor jedem Schreibaufruf werden Aktualität des Auftrags, gültige fachliche
  Freigabe und technische Ausführungsberechtigung einschließlich Zielbindung und Verwaltungsumfang geprüft. Erkennbar
  überholte oder nicht mehr freigegebene Aufträge beginnen keinen weiteren Schreibaufruf. Bereits abgesendete Aufrufe
  können nachträglich wirksam werden; bei unbekanntem Ausgang bleibt die betroffene Ressource für weitere
  Schreibzugriffe gesperrt, bis eine sichere Fortsetzung nachgewiesen ist. Eine Schutzmaßnahme hebt diese technische
  Sperre nicht auf; nicht ausführbare Schutzmaßnahmen werden als Sicherheitsproblem gemeldet.
- f) Auftragsverarbeitung, Wiederholungen, Verifikation durch Lesen, Behandlung unbekannter Ausgänge, Quarantäne,
  Eigentumsnachweis, Mandantentrennung und Audit sind fachdomänenunabhängig nutzbar. Eine Schreibbestätigung allein gilt
  nicht als Verifikation. Teilweise ausgeführte Änderungen werden erfasst; Erfolg setzt die vollständige Verifikation
  des freigegebenen Sollzustands voraus. Kompensation ist nur bei eigener fachlicher Autorisierung und nachgewiesener
  technischer Sicherheit zulässig. Systemübergreifende Atomarität wird nicht zugesagt. Wiederholungen dürfen nur
  erfolgen, wenn eine doppelte fachliche Wirkung durch nachgewiesene Zielsystemfähigkeiten ausgeschlossen werden kann;
  andernfalls bleibt der Auftrag gesperrt oder quarantänisiert. Ein einmaliges Lesen genügt nicht, wenn ein früherer
  Aufruf noch verspätet wirksam werden kann. Dauerhafte Fehler und ausgeschöpfte Wiederholungen werden kontrolliert
  behandelt; manuelle Entscheidungen sind autorisiert und auditiert und umgehen keine Schutzgrenzen.
- g) Fachliche Änderungen und die dauerhafte Erfassung der daraus entstehenden Provisionierungsabsicht werden atomar
  gespeichert. Externe Zieloperationen erfolgen außerhalb dieser Transaktion. Bei verzögerter Ableitung muss die
  dauerhaft gespeicherte Absicht nach Neustart vollständig und ohne doppelte fachliche Wirkung verarbeitet werden. Eine
  zurückgerollte Änderung darf keinen ausführbaren Auftrag erzeugen.
- h) Bestandsaufnahme, Erkennung von Soll-Ist-Abweichungen und kontrollierte Wiederherstellung des Sollzustands sind
  fachdomänenunabhängig nutzbar. Die Fachdomäne entscheidet über die Behandlung von Abweichungen. Unvollständige
  Bestandsaufnahme gilt nicht als Nachweis der Abwesenheit einer Ressource. Fremdbestand bleibt unverändert, solange
  keine zulässige Übernahme erfolgt ist.
- i) Die Fachdomäne verantwortet die fachliche Autorisierung und Freigabe. Die generische Provisionierung erzwingt
  Mandanten- und Zielbindung, freigegebene Verwaltungsgrenzen, Eigentumsnachweis und Ausführungsberechtigung. Der
  Connector erzwingt die zielsystemspezifischen technischen Schutzgrenzen, Transportabsicherung und zulässigen
  Operationen. Unzulässige oder nicht sicher bestimmbare Änderungen werden abgewiesen. Eigentumsnachweis und
  freigegebener Verwaltungsumfang sind getrennt zu prüfen: Eigentum an einer Ressource berechtigt nicht automatisch zur
  Änderung aller Attribute oder Zuordnungen. Lesender Fremdbestand, verwaltete Teilbereiche und vollständig verwaltete
  Ressourcen sind zu unterscheiden. Die unterstützten Operationen und Garantien eines Connectors (einschließlich
  Verifikation, Sichtbarkeit, Bestandsumfang, Eigentumsnachweis und Konkurrenzkontrolle) sind dokumentiert und
  nachgewiesen; nicht unterstützte oder nicht sicher ausführbare Operationen werden vor dem Schreiben abgewiesen. Ein
  allgemeiner CRUD-Vertrag wird nicht vorausgesetzt. Zugangsdaten und geschützte Werte werden gemäß den bestehenden
  Sicherheits- und Datenschutzanforderungen behandelt; sie dürfen nicht unzulässig in Audit, Fehlern oder Diagnose
  erscheinen.
- j) Die Provisionierung unterstützt kontrollierte Wiederaufnahme nach Neustart und Restore. Ein Restore, den der
  Betreiber bei der Initialisierung nach
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  angibt, darf nicht als gewöhnlicher Neustart behandelt werden. Bis zur sicheren Feststellung der maßgeblichen Vorgaben
  und Eigentumsnachweise werden Änderungen gesperrt, die veraltete Berechtigungen wiederherstellen, Ressourcen
  unzulässig entfernen oder andere Sicherheitsgrenzen verletzen könnten. Die maßgebliche Grundlage muss nachweislich
  gültig sein; weder der externe Istzustand noch die wiederhergestellte Datenhaltung allein beweisen die Gültigkeit
  fachlicher Freigaben. Die bestehende Ablage außerhalb der wiederherzustellenden Datenhaltung und die Restore-Zusagen
  nach [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
  und [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) sind einzubeziehen. Fehlt die
  gültige Grundlage, bleibt die Sperre bestehen. Fachliche Freigaben verbleiben in der Fachdomäne. Führt eine Fachdomäne
  Einträge zu ihren Einschränkungen in der Ablage nach
  [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), gilt nach dem Anwenden bei der
  Initialisierung als festgestellt, was diese Einträge enthalten. Gesperrt sind allein Änderungen, die eine Berechtigung
  oder einen Zugang herstellen oder erweitern, für jede Vorgabe ohne solchen Eintrag und in einer Fachdomäne ohne solche
  Einträge für alle; ein Entzug, ein Deaktivieren und ein Löschen einer Ressource, deren Eigentum nachgewiesen ist,
  laufen sofort. Das Entfernen einer Ressource ohne Eigentumsnachweis ist kein Entzug und wird abgewiesen, nicht
  zurückgehalten. Aufgelöst wird die Sperre durch eine berechtigte, auditierte Freigabe im laufenden Betrieb; wer mit
  welcher Berechtigung freigibt, legt die Fachdomäne fest. Ohne Restore-Angabe gilt der Restore als Neustart, und die
  Sperre greift nicht.
- k) Die generische Provisionierung wird als optional einbindbare, versionierte Bibliothek mit dokumentierten
  öffentlichen Ports ausgeliefert. Der BLF-Kern bleibt ohne Provisionierung und ohne Netzwerk nutzbar.
- l) Die bestehenden fachlichen Anforderungen und Sicherheitsgrenzen der IAM-Provisionierung bleiben unverändert gültig.
  Die generische Erweiterbarkeit begründet keine zusätzlichen zulässigen Operationen für ausgelieferte IAM-Connectoren.
  Die Restore-Regel nach j) gilt auch für die IAM-Provisionierung. Welche Aufträge dort gesperrt sind und wer die Sperre
  wie auflöst, regelt die Anforderung des Lastenhefts zu Einschränkungen über den Restore (eingeführt mit dem Antrag
  ‚Einschränkungen überdauern den Restore‘) mit ihrer Wiederanlaufsperre und deren Freigabe, auch für Aufträge zu einer
  Identität der Person des Freigebenden. Eine Zuordnung eines Principals nach
  [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d), die allein die
  wiederhergestellte Datenhaltung führt, ist keine gültige Grundlage für einen gesperrten Auftrag.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Eine unabhängige Kotlin/JVM-Anwendung ohne IAM-Abhängigkeiten definiert einen eigenen
  Ressourcentyp, deklarative Ableitung und einen Connector. Wenn: Eine autorisierte Änderung verarbeitet wird. Dann:
  Wird der Sollzustand umgesetzt, durch Lesen verifiziert und auditiert.
- **Boundary (Lebenszyklus):** Gegeben: Ein Ziel kennt nur Vorhandensein und Abwesenheit. Wenn: Eine autorisierte Anlage
  bzw. ausdrücklich freigegebene Entfernung verlangt wird. Dann: Wird der jeweilige Zustand ohne IAM-Kontolebenszyklus
  verifiziert.
- **Boundary (mehrere Ressourcen):** Gegeben: Ein Quellobjekt benötigt zwei Ressourcen im selben Ziel. Wenn: Eine
  geändert wird. Dann: Bleibt die andere unverändert.
- **Boundary (gemeinsame Ressource):** Gegeben: Zwei gültige Bedarfe verlangen dieselbe Ressource. Wenn: Einer entfällt.
  Dann: Bleibt der andere wirksam. Entfällt der letzte, erfolgt eine Entfernung nur bei ausdrücklicher zulässiger
  Vorgabe.
- **Boundary (Konkurrenz):** Gegeben: Zwei Worker und aufeinanderfolgende Sollversionen derselben Ressource. Wenn:
  Aufträge überlappen. Dann: Wird nach Erkennen der neueren Vorgabe kein weiterer alter Schreibaufruf begonnen; ein
  ungewisser Aufruf sperrt weitere Schreibzugriffe bis zum Nachweis sicherer Fortsetzung. Danach wird der aktuelle
  Sollzustand verifiziert.
- **Boundary (unbekannter Ausgang):** Gegeben: Ein Schreibaufruf wurde im Ziel ausgeführt, seine Antwort ging verloren.
  Wenn: Der Auftrag wiederaufgenommen wird. Dann: Erfolgt vor erneutem Schreiben ein Abgleich; Wiederholung erfolgt nur
  bei nachgewiesener Sicherheit, sonst bleibt der Auftrag gesperrt.
- **Boundary (Drift):** Gegeben: Eine verwaltete Ressource weicht vom bestätigten Soll ab. Wenn: Der Abgleich erfolgt.
  Dann: Wird die Abweichung erkannt und gemäß autorisierter fachlicher Entscheidung behandelt.
- **Boundary (Restore):** Gegeben: Ein Restore stellt einen Sollzustand vor einem bereits vollzogenen Entzug wieder her.
  Wenn: Die Verarbeitung startet. Dann: Wird der entzogene Zugriff nicht allein aufgrund des alten Sollzustands wieder
  eingerichtet; die Sperre und ihre autorisierte Auflösung sind nachvollziehbar.
- **Boundary (Restore ohne Einträge in der Ablage):** Gegeben: Eine Fachdomäne ohne IAM, die keine Einschränkungen in
  der Ablage führt, und ein im Verlustfenster vollzogener Entzug. Wenn: Nach dem Restore die Verarbeitung startet.
  Dann: Bleibt die Änderung, die den Zugriff wieder einrichten würde, bis zur autorisierten Auflösung der Sperre
  gesperrt.
- **Boundary (Zuordnung nach Restore):** Gegeben: Eine Zuordnung eines Principals, die im Verlustfenster gelöst wurde
  und die die wiederhergestellte Datenhaltung führt, und ein offener Auftrag des Sicherungsstands, der eine andere
  Zuordnung im Ziel entzieht. Wenn: Nach dem Restore mit Restore-Angabe ein Auftrag aus der ersten Zuordnung ein Recht
  im Ziel herstellen würde und danach der Security Officer freigibt. Dann: Läuft der Entzug sofort; der erste Auftrag
  bleibt bis zur Freigabe gesperrt und läuft danach mit dem dann geltenden Sollzustand.
- **Boundary (Entzug ohne Einträge in der Ablage):** Gegeben: Eine Fachdomäne ohne IAM, die keine Einschränkungen in der
  Ablage führt, und ein offener Auftrag des Sicherungsstands, der einen Zugriff auf eine Ressource mit nachgewiesenem
  Eigentum entzieht. Wenn: Nach dem Restore mit Restore-Angabe die Verarbeitung startet. Dann: Läuft der Entzug sofort,
  und ein Auftrag, der eine Ressource ohne Eigentumsnachweis entfernen würde, wird abgewiesen.
- **Boundary (Restore ohne Angabe):** Gegeben: Ein Restore, den der Betreiber bei der Initialisierung nicht angibt.
  Wenn: Die Verarbeitung startet. Dann: Gilt er als Neustart, und kein Auftrag wird nach j) gesperrt.
- **Negative (Transaktion):** Gegeben: Eine fachliche Änderung wird zurückgerollt. Wenn: Worker laufen. Dann: Wird kein
  daraus abgeleiteter Zielschreibzugriff ausgeführt. Bei Commit und anschließendem Prozessabbruch bleibt die Absicht
  wiederaufnehmbar.
- **Negative (Konflikt):** Gegeben: Widersprüchliche Vorgaben ohne fachliche Auflösung oder eindeutig autorisierte
  Schutzmaßnahme. Wenn: Die betroffene Ressource verarbeitet wird. Dann: Erfolgt kein Schreibzugriff auf sie; der
  Konflikt wird erfasst.
- **Negative (Verwaltungsgrenze):** Gegeben: Fremdbestand, fehlender Eigentumsnachweis oder nicht freigegebene
  Operation. Wenn: Ein Auftrag eine unzulässige Änderung verlangt. Dann: Erfolgt kein Zielschreibzugriff; die Abweisung
  wird erfasst.
- **Negative (Mandantengrenze):** Gegeben: Ein Auftrag verweist auf eine fremde Mandantenbindung. Wenn: Er verarbeitet
  wird. Dann: Erfolgt kein Zugriff auf deren Ziel oder Zugangsdaten; die Abweisung wird auditiert.
- **Negative (Bestandsaufnahme):** Gegeben: Eine Bestandsseite kann nicht gelesen werden. Wenn: Der Abgleich erfolgt.
  Dann: Wird die fehlende Seite nicht als Abwesenheit interpretiert; keine darauf gestützte Entfernung erfolgt.
- **Negative (Kundenlogik):** Gegeben: Eine kundenspezifische Abbildung verlangt nicht zulässigen ausführbaren Code.
  Wenn: Sie validiert wird. Dann: Wird sie abgewiesen.

- **Boundary (verspätete Wirkung):** Gegeben: Ein Schreibaufruf endet mit Timeout und kann noch wirksam werden. Wenn:
  Ein neuer Sollzustand vorliegt und ein erstes Lesen keine Änderung zeigt. Dann: Bleibt weiteres Schreiben gesperrt,
  bis sichere Fortsetzung nachgewiesen ist; ohne Nachweis erfolgt kein weiterer Schreibaufruf.
- **Boundary (Teilausführung):** Gegeben: Eine von mehreren Zieloperationen gelingt, eine weitere scheitert dauerhaft.
  Wenn: Der Auftrag ausgewertet wird. Dann: Wird die Teilwirkung erfasst, kein vollständiger Erfolg gemeldet und keine
  nicht autorisierte Kompensation ausgeführt.
- **Boundary (Schutzmaßnahme):** Gegeben: Ein Sollkonflikt und ein eindeutig autorisierter, sicher ausführbarer
  Sicherheitsentzug. Wenn: Die Ressource verarbeitet wird. Dann: Kann der Entzug gemäß fachlicher Priorisierung
  ausgeführt werden, ohne andere Konfliktänderungen freizugeben. Bei technisch ungewissem Ausgang bleibt die
  Schreibsperre bestehen und der blockierte Entzug wird gemeldet.
- **Negative (überlappende Bindungen):** Gegeben: Zwei Bindungen beanspruchen dieselbe externe Ressource ohne
  nachgewiesene Koordination. Wenn: Die Schreibfreigabe geprüft wird. Dann: Wird die unkoordinierte Verwaltung
  abgewiesen, auch bei unterschiedlichen Mandanten oder Fachdomänen.
- **Negative (entzogene Freigabe):** Gegeben: Eine fachliche Freigabe oder technische Ausführungsberechtigung entfällt
  zwischen zwei Schreibaufrufen. Wenn: Der nächste Aufruf ansteht. Dann: Wird er nicht begonnen und die Abweisung
  erfasst.
- **Negative (Capability):** Gegeben: Eine Operation verlangt eine nicht nachgewiesene Zielfähigkeit. Wenn: Die Freigabe
  oder Ausführung geprüft wird. Dann: Erfolgt kein Schreibaufruf.
- **Negative (Teilverwaltung):** Gegeben: Eine verwaltete Ressource enthält fremdverwaltete Attribute und Zuordnungen.
  Wenn: Ein Auftrag deren Änderung verlangt. Dann: Bleiben diese unverändert und die unzulässige Änderung wird
  abgewiesen.
- **Negative (Fehler und Quarantäne):** Gegeben: Ein dauerhafter Fehler beziehungsweise ausgeschöpfte Wiederholungen.
  Wenn: Die Verarbeitung endet. Dann: Wird der Fehler nachvollziehbar erfasst beziehungsweise der Auftrag
  quarantänisiert; kein weiterer automatischer Schreibversuch erfolgt ohne zulässige Wiederaufnahme.
- **Negative (Redaction):** Gegeben: Eine Zielantwort enthält Zugangsdaten und geschützte Werte. Wenn: Fehler, Audit und
  Diagnose erzeugt werden. Dann: Enthalten sie keine unzulässig offengelegten Werte.
- **Boundary (manuelle Entscheidung):** Gegeben: Ein quarantänisierter Auftrag. Wenn: Eine unberechtigte und
  anschließend eine berechtigte Person die Wiederaufnahme beantragt. Dann: Wird die erste Entscheidung abgewiesen und
  die zweite nur bei weiterhin erfüllten Schutzgrenzen ausgeführt; beide Entscheidungen werden auditiert.
- **Negative (Restore-Grundlage):** Gegeben: Nach Restore sind externe Sicherungsnachweise nicht verfügbar und der
  Istzustand ist lesbar. Wenn: Eine alte Freigabe erneut wirksam werden könnte. Dann: Bleibt die Änderung gesperrt; das
  Lesen allein hebt die Sperre nicht auf.

## 4. Folgeänderungen am Lastenheft

| Anforderung                               | Prüf- bzw. Änderungsauftrag                                                             |
| ----------------------------------------- | --------------------------------------------------------------------------------------- |
| [LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) / [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) | Bestehende externe Ablage und Restore-Schutz auf generische Nutzung prüfen.             |
| [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) | IAM-spezifischen Geltungsbereich ausdrücklich abgrenzen; gemeinsame Garantien erhalten. |
| [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d) | Eine wiederhergestellte Zuordnung trägt nach einem Restore keine Änderung, die ein Recht herstellt, vor der autorisierten Auflösung der Sperre nach j). |
| [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) g) | Keine eigene Änderung: Die Freigabe nach l) ist die Freigabe der Anforderung zu Einschränkungen über den Restore; beide Stellen nennen sie mit deren Annahme |
| Anforderung der dynamischen Policy (eingeführt mit dem Antrag [‚Fachdomänenunabhängige dynamische Policy-Entscheidungen‘](CR-dynamische-blf-policy.md)), Neubewertung d) und k) | Neben der Provisionierung nach [LH-FA-05](../../../spec/lastenheft.md#lh-fa-05--provisionierung) die fachdomänenunabhängige über die Kennung nennen, die sie mit der Annahme dieses Antrags erhält (§6) |
| [LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework) | Optionale eigenständige Provisionierung und unabhängigen Verbraucher berücksichtigen.   |
| [LH-FA-10](../../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) | Initialisierung, dauerhafte Absicht, Worker und Transaktionsgrenzen konsistent halten.  |
| [LH-FA-16](../../../spec/lastenheft.md#lh-fa-16--modulare-maven-publikation-und-bom) | Generische Artefakte dem Publikationsumfang und BLF-BOM zuordnen.                       |
| [LH-FA-17](../../../spec/lastenheft.md#lh-fa-17--kompatibilität-und-reproduzierbare-framework-releases) | BLF/IAM-Kompatibilität und API-Migration prüfen.                                        |
| [LH-QA-01](../../../spec/lastenheft.md#lh-qa-01--sicherheit-ausschließlich-deklarative-kundenlogik) | Deklarative Kundenlogik unverändert durchsetzen.                                        |
| [LH-QA-15](../../../spec/lastenheft.md#lh-qa-15--modulgrenzen-und-dependency-hygiene), [LH-QA-16](../../../spec/lastenheft.md#lh-qa-16--veröffentlichungsqualität-und-kompatibilität) | Abhängigkeitsgrenzen und isolierte Maven-/Gradle-Consumer-Nachweise ergänzen.           |
| [LH-FA-30](../../../spec/lastenheft.md#lh-fa-30--cloud--und-infrastruktur-ziele-als-provisionierungsziele) und übrige IAM-Zielanforderungen | Bestehende Operationsgrenzen unverändert erhalten.                                      |

Die Liste ist nicht abschließend. Vor Umsetzung ist eine vollständige Traceability- und Widerspruchsanalyse
einschließlich Restore, Audit, Datenschutz und Release-Gates erforderlich.

## 5. Architekturauftrag

Eine Folge-ADR zu [ADR-0018](../adr/0018-provisionierungsziele-connector-vertrag.md) legt die Extraktionsgrenze fest.
Vorgeschlagen wird eine optionale BLF-Erweiterung im
bestehenden BLF-Release-Train; die Entscheidung über Artefaktzuschnitt, Ports und interne Datenmodelle bleibt der
Architektur vorbehalten. IAM soll die gemeinsamen Mechanismen nutzen, ohne fachliche Logik in die generische Engine zu
verlagern. Keine Abhängigkeit von IAM oder NET in der generischen Provisionierung; keine Pflichtabhängigkeit des
BLF-Kerns auf Provisionierung.

Zu prüfen sind insbesondere SPEC-137, -225, -253, -365, -450, -451, -452, -483 und -146 sowie alle transitiv betroffenen
Verträge. Bestandsaufnahme, Drift, Eigentumsnachweis, Autorisierung, Restore, Audit, Persistenz, Migration und
Contract-Tests sind einzubeziehen.

## 6. Verfahren

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Der Antrag
[CR — Einschränkungen überdauern den Restore](CR-einschraenkungen-ueberdauern-den-restore.md), der Antrag
[CR — Providerneutrale kryptografische Identitätsnachweise](CR-kryptografische-identitaetsnachweise.md) und der Antrag
[CR — Fachdomänenunabhängige dynamische Policy-Entscheidungen](CR-dynamische-blf-policy.md) ändern
[LH-FA-02](../../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-09](../../../spec/lastenheft.md#lh-fa-09--wiederverwendbares-deploymentunabhängiges-business-logic-framework)
und [LH-QA-08](../../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) ebenfalls. Angenommen wird
zuerst der Antrag zu den Einschränkungen nach dem Restore, danach der zu den Identitätsnachweisen, danach der zur
dynamischen Policy, zuletzt dieser; er führt die Änderungen derselben Anforderung im selben Commit zusammen. Der Antrag
[CR — Personen im Berechtigungsexport](CR-personen-im-berechtigungsexport.md) ist davon unabhängig.
Die Freigabe nach l) ist die Freigabe zurückgehaltener Aufträge nach der Anforderung, die der Antrag zu den
Einschränkungen nach dem Restore anlegt.

Bei der Annahme fällt jeder Verweis auf einen Antrag aus dem Text für das Lastenheft weg; einen Antrag nennt im
Lastenheft allein die Spalte „Verweis“ der Historie, mit seinem Titel. In l) nennt der Text die Restore-Anforderung
allein über ihre `LH-FA`-Kennung, die dann vergeben ist; der Klammerzusatz „eingeführt mit dem Antrag …“ entfällt.
Ebenso nennt die Folgeänderung zur dynamischen Policy (§4) deren Anforderung und die fachdomänenunabhängige
Provisionierung allein über ihre Kennungen.
