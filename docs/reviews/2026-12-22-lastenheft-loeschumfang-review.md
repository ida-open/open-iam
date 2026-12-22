# Review-Report: Lastenheft 0.114.0, Löschumfang in Aufträgen — 2026-12-22

**Review-Art:** Review einer Lastenheft-Änderung gegen die Entscheidung des Operators und das übrige Lastenheft.

**Gegenstand:** Diff `7164d833d..31748d4b9` (`spec/lastenheft.md`), Zweigstand vor der Übernahme; dazu der noch nicht
eingebaute Vorschlag zu bestätigten Kontozuordnungen.

**Skill:** `.harness/skills/reviewer.md` Version 13 ·
**Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

> **Zitier-Form** *(dieser Block bleibt stehen — er ist Norm, kein
> Ausfüll-Hinweis; die `<Platzhalter>` darin sind Formbeispiele)*. Dieser
> Report friert ein; was er zitiert, bewegt sich
> weiter. Deshalb: **Kennung, nicht Adresse** — `slice-<Kennung>` statt seines
> Lifecycle-Pfads, `make <target>` statt eines Links auf die Sensor-Datei, eine
> Baseline-Stelle als **Tag + Pfad in Inline-Code** statt als Link
> (`v<X.Y.Z>` · `regelwerk/<datei>.md` §<Abschnitt>). Der vendored Baum trägt
> genau einen Tag; der Sprung löscht den alten, und ein Link darauf färbt beim
> nächsten Bump ein Artefakt rot, das niemand mehr anfassen darf. Ein `pfad`-Feld
> auf den **geprüften Gegenstand** ist davon nicht betroffen — es zitiert den
> Stand des Laufs und darf ihn festhalten (`v<X.Y.Z>` ·
> `regelwerk/grundlagen-harness-dateien.md` §harness/README.md als
> Einstiegspunkt — diese Zeile ist selbst ein Beispiel der Form).

**Eingangs-Kontext:**

- Entscheidung des Operators vom 2026-12-22: Attributwerte und externe Kennungen verschwinden aus Aufträgen jedes
  Zustands, regulär wie nach Restore; interne Kennungen, Status und Zeitpunkte bleiben; ein nicht abgeschlossener
  Auftrag wird wie bisher verworfen und auditiert, ein abgeschlossener behält seinen Zustand
- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
  [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) und Glossar; in Auszügen
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit),
  [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d),
  [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität),
  [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung),
  [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen),
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
  [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore),
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung),
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs),
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
  [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit),
  [LH-QA-23](../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion),
  [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e),
  [LH-QA-38](../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten)
- Zum Verständnis, nicht als Maßstab: `SPEC-119`, `SPEC-125`, `SPEC-186`, `SPEC-364`, `E2E-002`
- `AGENTS.md` (Hard Rules); `v7.0.0` · `regelwerk/modul-03-spec.md`

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | Verworfen wird jeder nicht abgeschlossene Auftrag, „dessen Werte entfernt wurden“, ohne Bindung an den eigenen Auftrag von O. Wörtlich gelesen fällt auch der offene Entzug einer anderen Identität weg, wenn er einen Wert oder die externe Kennung von O trägt. Die neuen externen Kennungen und „jedes Zustands“ vergrößern diese Menge. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) p) und „Boundary (Entzug)“ | `spec/lastenheft.md` · „abgeschlossener Provisionierungsauftrag, dessen Werte entfernt wurden, wird verworfen“ | nein — Lesen | Zwei Lesarten einer Löschregel mit Verlust eines Entzugs |
| F-2 | MEDIUM | Ob ein Wert von O auch aus Versionen und Aufträgen anderer Objekte verschwindet, sagen zwei Stellen verschieden: Umfang und Glossar binden an O, der Nachweis verlangt über den ganzen Bestand „ohne Treffer“. Ein Test nach dem Nachweis wird rot bei einem System, das den Umfang wörtlich erfüllt. | [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), [LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) | `spec/lastenheft.md` · „Versionshistorie, Ereignisse und Aufträge jedes Zustands ohne Treffer“ gegen „bis zum Löschen des Objekts, zu dem er gehört“ | nein — Lesen | Nachweis weiter als die Zusage |
| F-3 | MEDIUM | Der Vorschlag zu Kontozuordnungen hat keine Prüfform: Weder ein Kriterium noch der Scanner in [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) erfasst diese Aufzeichnungen. „Aufzeichnungen über Zuordnungen“ trifft wörtlich auch die Audit-Ereignisse, die nach [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a) bleiben. | [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e), [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) a) | Vorschlag · „die Aufzeichnungen über Zuordnungen von Konten zu ihr, offene wie vollzogene“ | nein — Lesen | Zusage ohne Prüfform |
| F-4 | LOW | Das Lastenheft bestimmt „abgeschlossen“ nicht. Für Quarantäne, dauerhaften Fehlerstatus und Zurückhalten nennt das Kriterium keinen Ausgang; allein die Spezifikation legt ihn fest. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | `spec/lastenheft.md` · „nicht abgeschlossene, erfolgreiche und verworfene Provisionierungsaufträge“ | nein — Lesen | Zustandsmenge nicht benannt |
| F-5 | LOW | Die Entscheidung sagt, interne Kennungen, Status und Zeitpunkte „bleiben“; der Text sagt „bleiben dürfen“. Damit ist ihr Erhalt nicht zugesagt, und offen ist, ob Angaben ohne Personenbezug wie der Fehlercode bleiben. | Entscheidung vom 2026-12-22 | `spec/lastenheft.md` · „bleiben dürfen dort interne Kennungen, Status und Zeitpunkte“ | nein — Lesen | Erlaubnis statt Zusage |
| F-6 | INFO | Nach dem Löschen lässt sich aus den Aufträgen nicht mehr feststellen, welches Konto im Ziel zu der Person gehörte. Das betrifft vor allem Löschungen mit Bestätigung, bei denen ein Konto aktiv bleiben kann. | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | `spec/lastenheft.md` · „dass beim Löschen kein Konto der Person mehr aktiv ist“ | nein | Folge der Entscheidung |

### Szenario zu F-1

Eine Organisationseinheit O ist im Ziel als Gruppe abgebildet
([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) a) lässt das zu). Identität I verlässt O; der Auftrag,
der I aus der Gruppe nimmt, steht noch aus und nennt die Gruppe mit ihrer externen Kennung. Die Referenz auf O ist weg,
O wird gelöscht. Nach dem Wortlaut verliert der Auftrag die Kennung und wird verworfen. Gruppen löscht das System nie,
I bleibt also Mitglied. Die Lücke bestand für Attributwerte schon; die Änderung dehnt sie auf Kennungen aus.

Formulierungsvorschlag, Kriterium „Boundary (Löschumfang)“: „… ein nicht abgeschlossener Provisionierungsauftrag **zu
O** wird verworfen und führt zu keiner Operation im Zielsystem; ein abgeschlossener behält seinen Zustand und führt
ebenfalls zu keiner; **ein Auftrag zu einem anderen Objekt wird deshalb nicht verworfen, und seine Entzüge werden
ausgeführt**; …“

## Werte des gelöschten Objekts in anderen Objekten (F-2)

**Entscheidet das Lastenheft das? Nein.** Dass ein berechnetes Attribut ein anderes Objekt lesen darf, sagt die
Spezifikation (`SPEC-186` Nr. 3, `E2E-002`);
[LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung) schließt es nicht aus
(„Änderungen an Objekten und Relationen
stoßen dauerhafte, deduplizierbare Neuberechnungen an“).

| Stelle | Wortlaut | Spricht für |
|---|---|---|
| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) | „seine Attributwerte und externen Kennungen … in Aufträgen jedes Zustands“ | offen: „seine“ nach Herkunft oder nach Träger |
| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), Löschumfang | „sind O, seine Versionshistorie und die Attributwerte und externen Kennungen in allen diesen Aufträgen entfernt“ | eng bei Versionen, offen bei Aufträgen |
| [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Vorgabe | „Das Löschen personenbezogener Daten ist das Löschen des Objekts … einschließlich seiner Versionshistorie“ | eng |
| [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Nachweis | „über Objektspeicher, Versionshistorie, Ereignisse und Aufträge jedes Zustands ohne Treffer“ | weit |
| Glossar Provisionierungsauftrag | „bis zum Löschen des Objekts, zu dem er gehört“ | eng |
| [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute) a) | „entfernt sein Pseudonym und das nur zu ihm gehörende Zusatzwissen“ | eng |

Pseudonymisierte Attribute sind nicht betroffen: Regeln sehen sie „nur als Existenz und als Gleichheit …, nie als
Klartext“ ([LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute)). Den aktuellen
Wert des anderen Objekts erneuert die Neuberechnung. Offen sind seine früheren
Versionen und seine Aufträge.

| Möglichkeit | Folge | Scanner „ohne Treffer“ |
|---|---|---|
| A: nur eigene Versionen und Aufträge von O | Der Name der gelöschten Person kann beim anderen Objekt stehen, bis dieses gelöscht wird. Die Grenze muss genannt und vom Datenschutzbeauftragten bestätigt sein. | nur mit ausdrücklicher Ausnahme erfüllbar |
| B: auch berechnete Werte anderer Objekte, in die ein Attribut von O einging | Das Löschen reicht so weit wie die Daten. Frühere Versionen des anderen Objekts bleiben, verlieren aber den Wert. Offene Aufträge anderer dürfen dabei nicht verworfen werden. | erfüllbar mit zwei benannten Ausnahmen |
| C: berechnete Attribute dürfen personenbezogene Angaben anderer Objekte nicht lesen | Es entsteht keine Kopie. Das Lastenheft kennt kein Kennzeichen „personenbezogen“; das wäre eine neue Anforderung und nähme Regeln eine Fähigkeit. | erfüllbar |

**Empfehlung: B.** [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) regelt das Löschen
personenbezogener Daten, und sein Nachweis verlangt schon heute, dass im
Bestand nichts gefunden wird. A senkt diesen Nachweis, C schränkt Regeln ein, die niemand beanstandet hat. B ist eine
zusätzliche Zusage über die Entscheidung vom 2026-12-22 hinaus und braucht das Ja des Operators.

Formulierungsvorschlag für [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), nach „Status
und Zeitpunkte“:

> „Das gilt auch für Werte berechneter Attribute anderer Objekte
> ([LH-FA-03](../../spec/lastenheft.md#lh-fa-03--berechnete-attribute-und-dauerhafte-neuberechnung)), in die ein
> Attribut des gelöschten Objekts
> eingegangen ist, auch über mehrere Berechnungen: Das Löschen entfernt sie aus deren früheren Versionen und aus deren
> Aufträgen; die Versionen selbst bleiben, und der geltende Wert wird neu berechnet. Ein nicht abgeschlossener Auftrag
> eines anderen Objekts wird deshalb nicht verworfen; er verliert solche Werte und externe Kennungen des gelöschten
> Objekts, sobald er abgeschlossen oder ersetzt ist. Die externe Kennung des anderen Objekts bleibt, auch wenn sie so
> berechnet ist.“

Dazu im Nachweis von [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) nach „ohne
Treffer“: „ausgenommen nicht abgeschlossene Aufträge und externe Kennungen
anderer Objekte ([LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung))“, und ein Kriterium:

> „**Boundary (Löschumfang, berechneter Wert):** Gegeben: Objekt X mit einem berechneten Attribut, in das ein Attribut
> von O einging, mit früheren Versionen, einem erfolgreichen und einem offenen Auftrag, der auch eine Zuordnung
> entzieht. Wenn: die Beziehung zu O entfernt, O gelöscht und der offene Auftrag ausgeführt wird. Dann: ist der Entzug
> im Ziel umgesetzt, X und seine Versionen bestehen, und keine Version und kein Auftrag von X enthält den Wert.“

Entscheidet sich der Operator für A, lautet der Satz: „Nicht entfernt werden Werte berechneter Attribute anderer
Objekte in deren früheren Versionen und Aufträgen, in die ein Attribut des gelöschten Objekts eingegangen ist“; der
Nachweis nimmt sie aus.

**Aufwand, getrennt von der Empfehlung:** B verlangt, dass zu jedem berechneten Wert feststellbar ist, aus welchen
Objekten er stammt; ein Vergleich der Zeichenfolge genügt nicht, weil Regeln Werte umformen. A verlangt Text und eine
Ausnahme im Test. C verlangt ein Kennzeichen am Attribut und eine Prüfung bei der Veröffentlichung.

## Bestätigte Kontozuordnungen (F-3)

Die Aussage des Architect trifft zum größeren Teil zu.

- Für eine mit einer führenden Quelle verknüpfte Identität ist das Löschen entschieden:
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) sagt, es „bleiben außer
  den Aufträgen … **allein** ein Sperrvermerk …, und die Zuordnungen ihrer Principals …“. Eine Kontozuordnung gehört
  nicht dazu.
- Für jede andere Identität fehlt ein klarer Satz.
  [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) entfernt „die Aufzeichnungen dieser
  Konten mit der
  Identität“; ob die Zuordnung dazugehört, ist nicht gesagt.
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) nennt „die sie
  treffenden Einträge“ im Satz
  über den Bericht.

Der Vorschlag ist inhaltlich richtig und beseitigt den Unterschied. Es fehlen die Abgrenzung zum Audit und eine
Prüfung. Formulierungsvorschlag:

> [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e): „… das
> Löschen einer Identität entfernt die sie treffenden Einträge und die Aufzeichnungen über
> Zuordnungen von Konten zu ihr nach b), offene wie vollzogene, auch bei der erneut angewendeten Löschung nach einem
> Restore ([LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)); die Audit-Ereignisse dazu
> bleiben ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit)), …“

> [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Vorgabe: wie vorgeschlagen.
> Nachweis: „… Ereignisse, Aufträge jedes Zustands **und Aufzeichnungen über
> Zuordnungen von Konten** ohne Treffer, in **beiden** auch nicht für externe Kennungen des Objekts …“

> [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), „Negative (Löschumfang gehaltener
> Bestände)“: im Gegeben „und je einer offenen und einer vollzogenen
> Zuordnung eines Kontos
> ([LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) b))“, im Dann
> „und keine Aufzeichnung über eine Zuordnung nennt sie oder ihr Konto,
> ausgenommen das Audit“.

## Formulierungsvorschläge zu F-4 und F-5

- F-4, im Kriterium: „nicht abgeschlossene (auch in Quarantäne, im dauerhaften Fehlerstatus oder zurückgehalten),
  erfolgreiche und verworfene Provisionierungsaufträge“.
- F-5, in [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung): „interne Kennungen, Status und
  Zeitpunkte bleiben dort“. Sollen auch Fehlercodes ausdrücklich
  bleiben, nennt der Satz sie; das ist eine Klarstellung für den Operator.

## Antworten auf die Prüffragen

1. **Entscheidung umgesetzt?** Im Kern ja: jeder Zustand, beide Arten von Angaben, regulär und nach Restore, Verwerfen
   mit Audit, abgeschlossener Zustand bleibt. Abweichungen: F-1 (Verwerfen nicht an O gebunden) und F-5. Keine
   vorhandene Zusage ist verengt.
2. **Andere Stellen?** Kein weiterer Widerspruch außer F-2. Die Kriterien, nach denen ein Auftrag die externe Kennung
   speichert ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
   [LH-FA-28](../../spec/lastenheft.md#lh-fa-28--scim-20-als-provisionierungsziel) bis
   [LH-FA-31](../../spec/lastenheft.md#lh-fa-31--jdbc-datenbank-connector-als-provisionierungsziel),
   [LH-FA-44](../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel)), gelten bis zum Löschen;
   das Glossar sagt das jetzt. [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung)
   entfernt Aufträge ganz, [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit) a) verweist
   auf [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). Suchausdrücke: `Attributwert`,
   `extern… (Kennung|Korrelation|ID)`, `Kennung im Ziel`, `nicht abgeschlossen`, `offene Aufträge`, `Löschumfang`,
   `[LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung)`, `Aufzeichnung`, `aufbewahr`,
   `Löschen einer Identität`, `nach dem Löschen`, `Löschprotokoll`,
   `Distinguished`, `berechnet`, `Personendaten`, `Auftrag` mit `speichert` oder `trägt`.
3. **Prüfbar?** Für Aufträge zu O ja, mit F-4 als Lücke. Für Aufträge anderer Objekte nein (F-1, F-2).
4. **Schaden?** Für Aufträge anderer Objekte ja (F-1). Für die eigenen nicht: Eine Identität lässt sich erst löschen,
   wenn ihre Konten bestätigt deaktiviert sind oder eine Bestätigung vorliegt; danach sind die Konten nicht mehr
   verwaltet, es gibt also weder Entzug noch Abweichungsprüfung. Nach einem Restore gewinnt die Löschung wie bisher. Das
   Audit bleibt vollständig. Folge für den Betrieb: F-6.
5. **Kontozuordnungen:** siehe oben, teils bestätigt; der Vorschlag trägt mit den Ergänzungen aus F-3.
6. **Form:** Decken-Regel eingehalten, allein `LH-*` und Glossar genannt. Historie-Zeile vorhanden, Version und Datum
   stimmen, Verweis „—“ ist im Entwurf üblich. Keine neue Fließtextzeile über 120 Zeichen.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Kopf, Historie, Glossar „Provisionierungsauftrag“ | geprüft, ohne eigenen Befund |
| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), Kriterien „Löschen nach Restore“ und „mit Beziehungen“ | geprüft, ohne Befund |
| [LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung) d), [LH-FA-32](../../spec/lastenheft.md#lh-fa-32--lebenszyklus-der-identität), [LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute), [LH-FA-37](../../spec/lastenheft.md#lh-fa-37--mandantenverwaltung), [LH-FA-45](../../spec/lastenheft.md#lh-fa-45--übernahme-von-identitäten-aus-führenden-quellen) i) und m), [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel), [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore) | geprüft auf Widerspruch, ohne Befund |
| [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz), [LH-QA-08](../../spec/lastenheft.md#lh-qa-08--betrieb-und-wiederherstellbarkeit), [LH-QA-23](../../spec/lastenheft.md#lh-qa-23--sicherheit-sicherheitsgrenzen-und-secret-redaktion), [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e), [LH-QA-38](../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten) | geprüft auf Widerspruch, ohne Befund |
| Spezifikation und Sicht | nicht geprüft; der Nachzug ist nicht Gegenstand |
| Gates | nicht gefahren, wie beauftragt |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 1 |
| MEDIUM | 2 |
| LOW | 2 |
| INFO | 1 |

**Finding-Klassen dieses Laufs:** Zwei Lesarten einer Löschregel mit Verlust eines Entzugs · Nachweis weiter als die
Zusage · Zusage ohne Prüfform · Zustandsmenge nicht benannt · Erlaubnis statt Zusage · Folge der Entscheidung

## Verdikt

**Merge-blockierend:** ja — F-1 und F-2. F-1 ist eine Textkorrektur. F-2 braucht eine Entscheidung des Operators
zwischen A, B und C. F-3 blockiert allein den Einbau des Vorschlags in der vorliegenden Fassung. F-4 bis F-6 blockieren
nicht.

**Übergabe:** Findings gehen an den Verfasser der Änderung, F-2 mit der Empfehlung an den Operator. Dieser Report ist
ein Lauf-Beleg und ersetzt keine Verifikation.
