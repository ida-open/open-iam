# CR — Personen im Berechtigungsexport

**Projekt:** ida-open/open-iam  
**Status:** Angenommen (2026-12-17), Lastenheft 0.101.0  
**Entscheidung des Auftraggebers (2026-12-17):** alle Vorschläge angenommen.  
**Änderungsart:** Funktionale Erweiterung  

## 1. Ausgangssituation und Motivation

Der Berechtigungsbericht nach [LH-FA-43](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) nennt je Zuweisung
die Identität, ihre Art und bei einer Dienstidentität die verantwortliche Identität (a),
[LH-FA-49](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f)); er ist nach Identität und nach
Rolle maschinenlesbar exportierbar (b)). Wer dieselbe Person ist, bestimmt der Glossareintrag „Dieselbe Person“: eine
Identität der Art `PERSON`, die Dienstidentitäten, für die sie verantwortlich ist, und alle Principals dieser
Identitäten. Diese Zusammenfassung ist Maßstab der Vier-Augen- und Selbstausschlussregeln und der Funktionstrennung
([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k),
[LH-FA-40](../../../spec/lastenheft.md#lh-fa-40--funktionstrennung-sod)), aber der Export zeigt sie nicht: Er nennt
keine Principals, und die Identitäten einer Person stehen in ihm unverbunden nebeneinander.
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) lässt Principals zuordnen, ändern und
lösen (a) bis h)); eine Abfrage, die die Zuordnungen liest, nennt es nicht.

Motivation: Das Lastenheft der Zero-Trust-Reference verlangt in
`ZTR-LH-FA-04`, dass die Prüfung kombinierter Zugriffe <!-- d-check:ignore (Kennung der Zero-Trust-Reference) -->
mehrere Principals einer Person und die ihr zugeordneten Dienstidentitäten einbezieht; ihr Abnahmefall `ZTR-AT-03` prüft
das. Dafür braucht sie die Zusammenfassung zur Person aus dem IAM. Die Zero-Trust-Reference ist Anlass, keine
Voraussetzung: Dieser Antrag steht für sich, und weder seine Annahme noch seine Abnahme hängt von ihr ab.

## 2. Ziel und Abgrenzung

Der Export nennt je Identität ihre Person und die ihr zugeordneten Principals; die Zuordnungen nach
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) werden berechtigt lesbar. Nicht
Gegenstand: eine Funktionstrennung über Fachdomänen hinweg oder die Berechnung kombinierter Zugriffswirkung (Sache der
Anwendung, die den Export liest); Rechte aus Beziehungen oder Bedingungen (Abfragen dazu:
[LH-FA-51](../../../spec/lastenheft.md#lh-fa-51--berechtigungsabfragen)); ein Bericht zu einem zurückliegenden Stichtag;
Personen über Mandantengrenzen hinweg; eine Benutzeroberfläche.

## 3. Beantragte Lastenheftänderungen

### Ergänzung des Berechtigungsberichts: Person und Principals im Export

**Beschreibung:** Neuer Punkt e) in [LH-FA-43](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte):

- e) Person und Principals: Abruf und Export nach b) nennen je Identität ihre Person nach dem Glossareintrag „Dieselbe
  Person“ und die ihr zugeordneten Principals mit Aussteller und Kennung
  ([LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) a)); ein Bericht nach Identität
  enthält die Identitäten ihrer Person, zusammengefasst unter der Person, und ein Bericht nach Rolle nennt je Zuweisung
  die Person.

  Die Person einer Identität der Art `PERSON` ist sie selbst; die einer Dienstidentität ist die als Verantwortliche
  benannte Identität ([LH-FA-49](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b)), auch während
  diese Verantwortung nicht wirksam ist
  ([LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) k)). Fällt die
  Verantwortliche nach [LH-FA-49](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) b) weg, steht die
  Dienstidentität ohne Person und ist als ohne Verantwortliche
  ausgewiesen. Eine weitere Identität der Person erscheint mit ihren Zuweisungen, Zugriffen aus Zugriffsangeboten und
  Principals, auch ohne Zuweisung, nur, wenn der Aufrufende den Bericht auch zu ihr abrufen darf; sonst erscheint sie
  nicht, und der Bericht weist nicht aus, dass etwas fehlt. Die Person benennt er mit der Kennung ihrer Identität der
  Art `PERSON`, wie a) die verantwortliche Identität nennt. Vollständig ist die Zusammenfassung damit nur für einen
  Principal, der den Bericht zu jeder Identität der Person abrufen darf.

  Aussteller und Kennung eines Principals stehen nur im Bericht eines Principals, der auch die Zuordnungen lesen darf
  ([LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) j)); sonst nennt der Bericht die
  Person ohne Principals und weist das aus. Der Bericht fügt einer Identität
  kein Attribut außer ihrer Kennung hinzu; pseudonymisierte Attribute erscheinen nach c) als Pseudonym
  ([LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)). Eine
  Zuordnung zu einer gelöschten Identität
  ([LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d)) erscheint nicht, weil sie
  keine Identität und keine Person hat;
  die Abfrage nach [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) j) weist sie aus,
  damit sie gelöst werden kann. Ist die Kennung eines Principals selbst ein
  Personendatum, etwa eine E-Mail-Adresse, steht sie im Bericht; die Einordnung nach
  [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) schließt das ein.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Im Mandanten A eine Person mit zwei Identitäten, der Identität I1 der Art `PERSON` mit den
  Principals P1 und P2 und der von I1 verantworteten Dienstidentität I2 mit dem Principal P3, je mit einer Zuweisung,
  und ein Principal, der Bericht und Zuordnungen lesen darf. Wenn: er den Bericht nach I2 und nach I1 abruft und
  exportiert. Dann: enthalten beide Exporte und die beiden Abrufe übereinstimmend I1 und I2 geschlossen unter einer
  Person mit der Kennung von I1, je mit ihrer Zuweisung, P1 und P2 bei I1 und P3 bei I2 mit Aussteller und Kennung.
- **Boundary (Rolle):** Gegeben: Der Fall des Happy Path, I1 und I2 tragen dieselbe Rolle. Wenn: nach dieser Rolle
  exportiert wird. Dann: nennt der Export bei beiden Zuweisungen dieselbe Person.
- **Boundary (Verantwortung):** Gegeben: Der Fall des Happy Path. Wenn: I1 unter `SECURITY_HOLD` steht, danach die
  Verantwortung für I2 auf I3 wechselt und danach I3 gelöscht wird. Dann: steht I2 zuerst unter der Person von I1, dann
  unter der von I3 und nicht mehr unter der von I1, und zuletzt ohne Person, so ausgewiesen.
- **Boundary (Austritt der Verantwortlichen):** Gegeben: Der Fall des Happy Path. Wenn: I1 austritt und danach nach I1
  und nach I2 exportiert wird. Dann: steht I2 ohne Person, als ohne Verantwortliche ausgewiesen, und der Export nach I1
  enthält I2 nicht.
- **Boundary (Leserecht je Identität):** Gegeben: Der Fall des Happy Path und ein Principal, der den Bericht zu I2 und
  die Zuordnungen, aber nicht den Bericht zu I1 abrufen darf. Wenn: er nach I2 exportiert und nach I1 exportiert. Dann:
  enthält der erste Export I2 unter der Person mit der Kennung von I1, ohne Zuweisungen, Zugriffe und Principals von I1
  und ohne Hinweis, dass etwas fehlt; der zweite wird mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung
  abgewiesen.
- **Boundary (ohne Leserecht auf Zuordnungen):** Gegeben: Ein Principal, der den Bericht, aber nicht die Zuordnungen
  lesen darf. Wenn: er nach I1 exportiert. Dann: enthält der Export I1 und I2 unter einer Person, keinen Aussteller und
  keine Kennung eines Principals, und er weist das aus.
- **Boundary (Pseudonym bei Person):** Gegeben: Der Fall des Happy Path, I1 mit einem pseudonymisierten Attribut. Wenn:
  nach I2 exportiert wird. Dann: nennt der Export I1 als Person und als weitere Identität der Person mit ihrer Kennung
  und mit keinem anderen ihrer Attribute; das pseudonymisierte Attribut steht weder als Pseudonym noch als Klartext
  darin. Für den Export nach I1 gilt das bestehende Kriterium „Boundary (Pseudonym)“ von
  [LH-FA-43](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte).
- **Negative (Mandant):** Gegeben: P1 ist auch im Mandanten B einer Identität zugeordnet, und ein in A berechtigter
  Principal. Wenn: er nach I1 exportiert und nach einer Identität von B exportiert. Dann: nennt der erste Export bei P1
  allein I1 und keine Identität von B, und der zweite verhält sich wie bei einer nicht vorhandenen Identität; es werden
  keine Daten von B offengelegt
  ([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)).
- **Negative (Deny-by-default):** Gegeben: Ein Principal ohne die Berechtigung zum Abruf. Wenn: er nach I1 exportiert.
  Dann: wird er mit einer eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen; es werden keine Daten offengelegt.
- **Negative (gelöschte Identität):** Gegeben: Eine gelöschte Identität mit fortbestehender Zuordnung
  ([LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d)) und synthetischen Kennungen.
  Wenn: der ganze Mandant exportiert und der Export mit einem Payload-Scanner geprüft wird. Dann: findet der Scanner
  weder Aussteller noch Kennung dieser Zuordnung.

**Out-of-Scope:** Personen über Mandantengrenzen; die Verbindung mehrerer Identitäten der Art `PERSON` desselben
Menschen, die das Modell als verschiedene Personen führt; ein Abgleich, ob die Kennung eines Principals ein
Personendatum ist; Principals ohne Zuordnung.

### Ergänzung der Authentisierung: Abfrage der Zuordnungen

**Beschreibung:** Neuer Punkt j) in [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung):

- j) Abfrage: Ein berechtigter Principal (Deny-by-default,
  [LH-FA-06](../../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)) liest die Zuordnungen seines
  Mandanten, je Identität ihre Principals und je Principal seine Identität, mit Aussteller und Kennung; nur Daten des
  Mandanten des Aufrufs ([LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung)).
  Eine Zuordnung zu einer gelöschten Identität erscheint ohne Aussteller und Kennung (d)). Lesen ändert nichts.

**Akzeptanzkriterien:**

- **Happy Path:** Gegeben: Der Fall des Happy Path von
  [LH-FA-43](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e). Wenn: ein berechtigter Principal die
  Zuordnungen von I1 und von P3 liest. Dann: erhält er P1 und P2 bzw. I2.
- **Negative:** Gegeben: Ein Principal ohne die Berechtigung und ein in A berechtigter Principal. Wenn: der erste die
  Zuordnungen von I1 und der zweite die eines Principals im Mandanten B liest. Dann: wird der erste mit einer
  eindeutigen Zugriffsverweigerungs-Fehlerkennung abgewiesen, der zweite verhält sich wie bei einem Principal ohne
  Zuordnung; es werden keine Daten von B offengelegt.
- **Boundary (gelöschte Identität):** Gegeben: Eine gelöschte Identität mit fortbestehender Zuordnung zum Principal P4
  ([LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d)). Wenn: ein berechtigter
  Principal die Zuordnungen des Mandanten liest. Dann: erscheint die Zuordnung ohne Aussteller und Kennung als Verweis
  auf eine nicht vorhandene Identität und kann gelöst werden.

## 4. Folgeänderungen

| Referenz | Änderungsauftrag |
| --- | --- |
| [LH-FA-43](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) | Neuer Punkt e); in b) Abruf und Export um Person und Principals nach e) ergänzen; Kriterien nach Abschnitt 3; Out-of-Scope „Auswertungen und Kennzahlen über die Zuweisungen hinaus“ ergänzen um „Person und Principals nach e) zählen nicht dazu“ |
| [LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) | Neuer Punkt j) Abfrage der Zuordnungen; Beschreibung „führt das Framework selbst (a) bis h))“ um j) ergänzen |
| [LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog) | Lesen der Zuordnungen als eigene Berechtigung |
| [LH-FA-49](../../../spec/lastenheft.md#lh-fa-49--nicht-menschliche-identitäten) f) | „Die Berichte nennen Art und Verantwortliche“ um die Person nach [LH-FA-43](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) ergänzen |
| [LH-FA-23](../../../spec/lastenheft.md#lh-fa-23--wiederanlauf--sicherheits--release--und-mandantentrennungs-e2e) | Zugriffe über die Mandantengrenze umfassen auch die Abfrage der Zuordnungen und die Personen im Export |
| [LH-QA-37](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e) | Pflichtfall: Export mit Person und Principals, ohne Leserecht auf Zuordnungen und über die Mandantengrenze; Payload-Scanner über den Export auch für die Zuordnung einer gelöschten Identität |
| [LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | Nachweis: Die Bestätigung der rechtlichen Einordnung durch den Datenschutzbeauftragten schließt die Kennungen der Principals im Export ein |
| Abschnitt 6 des Lastenhefts (Glossar) | Eintrag „Berechtigungsbericht“ um Person und Principals ergänzen; Eintrag „IAM-Anwendungsfall“ um das Lesen der Zuordnungen |

[LH-FA-33](../../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) und
[LH-FA-36](../../../spec/lastenheft.md#lh-fa-36--mandantenfähigkeit-und-mandantentrennung) gelten unverändert auch für
die neuen Angaben; ein Änderungsauftrag entsteht daraus nicht.

## 5. Verfahren

**Verhältnis zu anderen Anträgen** (Verfahren, kein Text für das Lastenheft): Dieser Antrag ist von den übrigen Anträgen
unabhängig und kann vor oder nach ihnen angenommen werden; berührt ein später angenommener Antrag dieselbe Anforderung,
führt er die Änderungen im selben Commit zusammen. Der Antrag [CR — Einschränkungen überdauern den
Restore](CR-einschraenkungen-ueberdauern-den-restore.md) ändert
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung),
[LH-FA-38](../../../spec/lastenheft.md#lh-fa-38--rollen--und-berechtigungskatalog),
[LH-QA-37](../../../spec/lastenheft.md#lh-qa-37--reproduzierbare-governance-e2e),
[LH-RB-12](../../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und das Glossar ebenfalls, an
anderen Stellen: Er ersetzt den letzten Satz von
[LH-FA-24](../../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d), dieser Antrag ergänzt j); die
übrigen Stellen bekommen je einen weiteren Eintrag.

## 6. Entscheidungen

Der Auftraggeber hat am 2026-12-17 alle Vorschläge angenommen; damit sind die beiden offenen Fragen entschieden:

- Aussteller und Kennung im Export sind an das Leserecht auf die Zuordnungen gebunden, nicht an das Recht zum Abruf des
  Berichts allein (Abschnitt 3,
  [LH-FA-43](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte) e) dritter Absatz).
- Principals ohne Zuordnung erscheinen im Export nicht (Abschnitt 3, Out-of-Scope der Ergänzung von
  [LH-FA-43](../../../spec/lastenheft.md#lh-fa-43--berechtigungsberichte)).
