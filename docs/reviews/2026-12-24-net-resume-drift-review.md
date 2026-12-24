# Review-Report: Wiederaufnahme, `DriftHandler` und nicht deklarierte Inhalte (ADR-0219, ADR-0220) — 2026-12-24

**Review-Art:** Design — ADR-Entwürfe und Spec-Entwurf gemeinsam, gegen Lastenheft, Spezifikation und ADRs.

**Gegenstand:** Entwurf zu drei Fragen von Open NET samt
[ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) und
[ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) (beide `Proposed`) und Antworttext,
gelesen gegen `main` `061dc64fe`. Der spätere Stand `e5a2a0fb5` ändert weder Spezifikation noch ADRs.

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-24

**Eingangs-Kontext:** [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung),
[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j),
[LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung), SPEC-119 Nr. 3, SPEC-348 Nr. 1
bis 3, SPEC-386 Nr. 6, SPEC-441 Nr. 2, SPEC-446 Nr. 7, SPEC-674 Nr. 2 und 3, SPEC-675 Nr. 1, 4, 5 und 7, SPEC-677 Nr. 1
bis 7, SPEC-678 Nr. 1 und 2, SPEC-679 Nr. 1, SPEC-682,
[ADR-0173](../plan/adr/0173-abweichung-und-aenderung-getrennt-ausfuehren.md),
[ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md).

**Belege:** Alles aus Text hergeleitet. Kein Test und kein Gate gefahren; keine der Mutationen ist erprobt.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| N-1 | HIGH | `PRV-CT-209` verlangt, dass der ungeklärte Aufruf von Auftrag 1 den Auftrag 2 aufhält. Auftrag 2 trägt aber einen Entzug, und ein Entzug beginnt trotz der Sperre, wenn `PTC-CT-15` bestanden ist. Szenario: Wer den Fall grün macht, lässt den Entzug bis zum Ende der Frist warten, ohne Frist für immer. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e) „trotz der Sperre sofort ausgeführt“, SPEC-677 Nr. 3 e) und f) | Thema 1, `PRV-CT-209`, „Überholt“ | ja, im Test | Fall widerspricht der Zusage |
| N-2 | HIGH | Die zwei neuen Sätze widersprechen sich. Nach SPEC-119 gelten a) und b) auch extern, nach SPEC-674 gilt „allein SPEC-677 Nr. 5“. Mit dem zweiten entfällt die Bedingung für entscheidende Handlungen. Szenario: Die Identitätsverwaltung ist eingebunden, ein Principal ohne Person mit `ORDER_DECISION` nimmt einen externen Auftrag wieder auf; heute weist b) ihn ab. Mit dem ersten gälte extern das Ereignis `PROVISIONING_DECISION`, das SPEC-679 Nr. 2 anders festlegt. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) j), SPEC-348 Nr. 1 und 2 | Thema 1, Wortlaut SPEC-119 Nr. 3 und SPEC-674 Nr. 2 | ja, im Test | Spec-Stellen widersprechen sich |
| N-3 | MEDIUM | Das Lastenheft enthält zwei Sätze, die wörtlich gegen die Annahme sprechen: „seine Wiederaufnahme wird abgewiesen, solange der Auftrag die Grenze verletzt“ und „nur bei weiterhin erfüllten Schutzgrenzen ausgeführt“. Die Auslegung steht allein im Entwurf, nicht in der Spezifikation. Szenario: Die Abnahme liest den zweiten Satz und wertet die angenommene Wiederaufnahme bei fortbestehender Ursache als Fehler. | [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) Negative (Rechtegrenze), [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) Boundary (manuelle Entscheidung) | Thema 1, Wortlaut SPEC-677 Nr. 5 | nein | Auslegung nicht festgehalten |
| N-4 | MEDIUM | Erschöpfte Wiederholungen gelten als `REPORT_ONLY`, erreichbar sind sie nun durch einen umkämpften Datensatz des Moduls. Szenario: Im Ziel steht ein unverlangtes Mitglied, die Fachdomäne hätte `RESTRICT` geantwortet. Das Audit zeigt `REPORT_ONLY`, eine Antwort, die sie nie gab, ein Befund fehlt, und der Zugang bleibt bis zur nächsten Bestandsaufnahme. SPEC-441 stellt erschöpfte Wiederholungen dem Ausfall gleich, ebenso SPEC-677 Nr. 6 f). Offen ist außerdem, was gilt, wenn `decide` eine Schlüsselverletzung abfängt und normal zurückkehrt. | SPEC-441 Nr. 2 a) und e) | Thema 2, [ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) Ablauftabelle, Wortlaut SPEC-679 Nr. 1, `PRV-CT-210` | ja, im Test | Ausfall gilt als Antwort |
| N-5 | MEDIUM | `resourceId` und `desiredVersion` bestimmen eine Vorlage nicht eindeutig. In derselben Sollversion kann eine zweite, andere Abweichung entstehen, und jede Bestandsaufnahme fragt erneut. Szenario: Open NET folgt dem Rat, findet zu diesem Paar einen Befund und legt für die neue Abweichung keinen an oder gibt die alte Antwort zurück. | SPEC-677 Nr. 7 c) „ist eine spätere eine neue“, SPEC-679 Nr. 1 | Thema 2, [ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) Ablauftabelle, Antwort 2 b) | ja, im Test | Anleitung lückenhaft |
| N-6 | LOW | `PRV-CT-210` soll auch an PostgreSQL laufen. SPEC-682 zählt diese Fälle in der Einleitung abschließend auf, und der Entwurf ergänzt sie nicht. Für den Teil zu `RestoreHold.state` fehlt eine Mutation. | SPEC-682, Einleitung | Thema 2, [ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) Fitness Function | ja | Liste nicht nachgezogen |
| N-7 | MEDIUM | Der letzte Prüfsatz der Bibliothek macht `fullyManaged` für viele Connectoren unbrauchbar. Szenario: Der Deskriptor kennt zehn Felder, die Klasse deklariert sechs, das Ziel liefert die übrigen vier immer mit Standardwert. Die Bibliothek wertet das „gleich was der Connector nennt“ als `PRESENT`. Jede Ressource ist direkt nach der eigenen Anlage eine Abweichung, und `inSync` wird nie wahr. Derselbe Absatz nimmt Standardwerte aus, und `PTC-CT-31` verlangt nach der Anlage `NONE`. | Wortlaut SPEC-678 Nr. 1, Ausnahme für Standardwerte | Thema 3, SPEC-678 Nr. 1, `PRV-CT-211` | ja, im Test | Regel widerspricht ihrer Ausnahme |
| N-8 | MEDIUM | Jedes Anmeldegeheimnis darf Ausnahme sein. Szenario: Jemand hinterlegt an einem Konto einen zweiten Schlüssel. Der Connector meldet `NONE`, `inSync` ist wahr, und der Zugang besteht. Der Entwurf sagt an anderer Stelle, `inSync` mit `NONE` trage die Aussage, dass kein weiterer Zugang besteht. | [ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) Nr. 2 „die einzige starke Aussage“ | Thema 3, Abschnitt Wirkungen, SPEC-678 Nr. 1, `PTC-CT-31` | ja, im Test | Ausnahme hebt Zusage auf |
| N-9 | MEDIUM | Ein deklariertes, aber nicht verwaltetes Feld fällt durch beide Raster. Szenario: Eine Ressource wird mit einem Teil der Felder in `managedFields` übernommen, oder eine Ablösung bringt neue Felder. Jemand ändert ein solches Feld am Gerät. Es ist keine Abweichung, weil es außerhalb des verwalteten Umfangs liegt, und nicht undeklariert. `inSync` bleibt trotz `fullyManaged` wahr. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i), SPEC-675 Nr. 4 c) und Nr. 7 c) | Thema 3, SPEC-675 Nr. 1 | ja, im Test | Lücke im verwalteten Umfang |
| N-10 | MEDIUM | Nutzerfrage 3 nennt die wichtigste Folge nicht: Ein bestätigter Entzug heißt nicht, dass die Ressource keinen Zugang mehr gibt. Es fehlt auch, dass ohne Nachweis des Connectors nie Übereinstimmung gemeldet wird und welche Fälle die Meldung nicht sieht. Szenario: Der Nutzer stimmt zu und verlässt sich auf `VERIFIED` als Nachweis des entzogenen Zugangs. | [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) | Entscheidungen für den Nutzer, 3; [ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) „Zur Annahme“ | nein | Restrisiko unvollständig vorgelegt |
| N-11 | LOW | Vier Stellen in Thema 3 sind nachzuziehen: Die Liste „unverändert“ kennt `fullyManaged` nicht. Der Ersatzsatz zu `inSync` lässt offen, ob er zu Änderungen nach dem letzten Lesen für jede Klasse nichts sagt. Zwei Mutationen nennen kein Target, das es gibt. Das Kennzeichen eines aufgegebenen Entzugs bleibt bei fremdem Inhalt dauerhaft stehen, was der Entwurf nicht nennt. | SPEC-675 Nr. 7 b) (1), SPEC-677 Nr. 7 a) | Thema 3, Wortlaut und Fitness Function | teils | Liste nicht nachgezogen |

## Wortlaut zu den Findings (vom Auftraggeber verlangt)

- **N-1: `PRV-CT-209`,** statt „Ebenso mit einem ungeklärten Aufruf von 1: Er bleibt offen und hält 2 auf, bis er nach
  SPEC-677 Nr. 3 geklärt ist.“:

  > Ebenso mit einem ungeklärten Aufruf von 1, der den Zugang herstellt: Er bleibt in `calls`. Mit bestandenem
  > `PTC-CT-15` sendet 2 seinen Entzug sofort und ist erst `VERIFIED`, wenn der Aufruf geklärt ist; ohne den Nachweis
  > sendet 2 bis dahin nichts. Ein erweiternder Auftrag 2 sendet in beiden Läufen bis dahin nichts.

  Die Mutation „Ungeklärter Aufruf gilt mit dem Ende als erledigt“ wird damit an der zu frühen Bestätigung rot. Neue
  Mutation: „Entzug wartet mit `PTC-CT-15` auf die Klärung“, rot in „Überholt, ungeklärter Aufruf“.

- **N-2: SPEC-119 Nr. 3, „Manuelle Entscheidung“,** statt des vorgeschlagenen Satzes:

  > Für jede andere Fachdomäne als `iam` gilt SPEC-677 Nr. 5; Berechtigung und Ereignis folgen dort und SPEC-679 Nr. 2.
  > Von a) bis f) gelten für sie allein zwei Regeln aus b): Zustandswechsel und Ereignis entstehen gemeinsam oder gar
  > nicht, und bei eingebundener Identitätsverwaltung ist die Entscheidung eine entscheidende Handlung mit der Bedingung
  > nach SPEC-348 Nr. 2.

  **SPEC-674 Nr. 2,** statt des vorgeschlagenen Satzes:

  > Für die manuelle Entscheidung über einen Auftrag gilt außer für `iam` SPEC-677 Nr. 5 und aus SPEC-119 Nr. 3 allein,
  > was dort für andere Fachdomänen genannt ist.

  **`PRV-CT-209`,** am Ende:

  > **Identitätsverwaltung eingebunden,** gestelltes `PrincipalIdentity`: Ein berechtigter Principal ohne Identität
  > erhält bei `RESUME` und `DISCARD` `IDENTITY_CONTEXT_MISSING`, einer mit einer Dienstidentität `ACCESS_DENIED`; je
  > unverändert `QUARANTINED`, auditiert.

  Neue Mutation: „Bedingung nach SPEC-348 Nr. 2 entfällt für andere Fachdomänen“, rot in diesem Teil.

- **N-3: SPEC-677 Nr. 5,** nach „… ohne einen Aufruf, den sie nicht zulassen.“:

  > Lesart zu [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) und seinem
  > Kriterium
  > „Boundary (manuelle Entscheidung)“: Ausgeführt ist die Wiederaufnahme mit dem Schreibaufruf; bei verletzter Grenze
  > beginnt keiner. Dass die Wiederaufnahme selbst abgewiesen wird
  > ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) „Negative (Rechtegrenze)“), gilt für die Abbildung
  > der
  > IAM-Provisionierung. Eine Grenze, die allein der Connector prüft, prüft er in jedem `apply` vor `beforeWrite`
  > erneut.

- **N-4: SPEC-679 Nr. 1,** statt der letzten zwei Sätze des vorgeschlagenen Absatzes („Wirft `decide` etwas anderes …“):

  > Wirft `decide` etwas anderes, kehrt es nach einer Verletzung zurück, die die Transaktion abgebrochen hat (SPEC-441
  > Nr. 2 a)), scheitert das Anlegen eines Auftrags aus einem anderen Grund oder fehlt eine Umsetzung, gilt
  > `REPORT_ONLY`, erfasst in eigener Transaktion; ein Datensatz aus `decide` besteht dann nicht. Erschöpfte
  > Wiederholungen, `UNAVAILABLE` und `OUTCOME_UNKNOWN` sind keine Antwort: Der Lauf oder Auftrag endet wie bei jedem
  > Ausfall der Datenhaltung, und die Abweichung wird erneut vorgelegt; war der Auftrag schon `VERIFIED`, mit der
  > nächsten Bestandsaufnahme.

  **`PRV-CT-210`,** statt „bei erschöpften Wiederholungen `REPORT_ONLY` ohne Befund“:

  > bei erschöpften Wiederholungen weder Antwort noch Befund, kein Audit-Ereignis mit `REPORT_ONLY`, danach erneute
  > Vorlage. **Abgefangene Verletzung:** `decide` legt einen vorhandenen Schlüssel erneut an und fängt den Fehler:
  > `REPORT_ONLY`, nichts aus `decide` besteht

  **[ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md),** Ablauftabelle, Zeile „Wiederholungen
  erschöpft“: „keine Antwort, kein Befund, erneute Vorlage“. Erster
  Re-Evaluierungs-Trigger: „… dass Vorlagen wegen erschöpfter Wiederholungen ausfallen.“

- **N-5: [ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md),** Ablauftabelle, Zeile „Ausgang
  des Commits unbekannt“, Spalte „Ergebnis“:

  > erneute Vorlage möglich; das Modul erkennt seinen Befund an `resourceId`, `desiredVersion` und dem Inhalt von
  > `Drift`. Diese Angaben unterscheiden eine Wiederholung nicht sicher von einer neuen, gleichen Abweichung; ein
  > doppelter Befund ist unschädlich, und `decide` antwortet jedes Mal nach dem aktuellen Stand

- **N-6: SPEC-682, Einleitung:** „`PRV-CT-104`, `PRV-CT-135` bis `PRV-CT-140` und `PRV-CT-210` laufen auch an
  PostgreSQL.“ Neue Mutation in [ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md):
  „`RestoreHold.state` liest ohne Sperre“, rot in `PRV-CT-210`, Target
  `make e2e-embedded`.

- **N-7, N-8: SPEC-678 Nr. 1, „Nicht deklarierter Inhalt“,** ganzer Absatz neu:

  > **Nicht deklarierter Inhalt:** `undeclared` sagt, ob das Objekt im Ziel einen wirksamen Inhalt trägt, den seine
  > Klasse in `session.binding` nicht deklariert, auch einen in einem Feld, das der Deskriptor nennt, die Klasse aber
  > nicht. Nicht dazu zählen die Angaben, die Kennung, Eigentum oder Teile belegen, Angaben, die das Ziel selbst
  > fortschreibt, ein Wert, den das Ziel jeder Anlage ohne diese Angabe gibt, und die Ausnahmen, die die Beschreibung
  > des Connectors abschließend mit Grund nennt. Eine Ausnahme kann keinen Zugang erweitern, etwa eine Notiz, oder ist
  > das eine Anmeldegeheimnis, das zu jedem Objekt dieser Art gehört. Ein zusätzlich hinterlegtes, etwa ein weiterer
  > Schlüssel, ist keine. Ob jenes eine geändert wurde, sagt die Angabe nicht. `NONE` nennt der Connector allein, wenn
  > er das Objekt ganz gelesen und jeden Inhalt eingeordnet hat. Einen Inhalt, den er nicht einordnen kann, meldet er
  > als `PRESENT`. Kann er das Objekt nicht ganz lesen und kennt er keinen solchen Inhalt, nennt er `UNDETERMINED`.
  > Namen und Werte solcher Inhalte nennt er nirgends. Die Reihenfolge von Objekten, der Inhalt eines Objekts, auf das
  > ein Feld verweist, und andere Objekte zählen nicht. Ohne bestandenen Fall `PTC-CT-31` für die Klasse gilt die Angabe
  > als `UNDETERMINED`; das hindert weder die Freigabe der Bindung noch eine Operation. Für `iam` ist die Angabe
  > `UNDETERMINED` und ohne Wirkung.

  **`PTC-CT-31`,** im Aufbau ergänzt:

  > dazu ein zweiter Lauf mit einer Bindung, deren Klasse ein änderbares Feld des Deskriptors nicht deklariert, erst mit
  > dem Standardwert des Ziels, dann mit einem anderen; soweit das Ziel es zulässt, ein zusätzliches Anmeldegeheimnis

  und im Ergebnis:

  > Feld mit Standardwert `NONE`, mit anderem Wert `PRESENT`; zusätzliches Anmeldegeheimnis `PRESENT`

  In `PRV-CT-211` entfällt der Teil „Feld des Deskriptors, das die Klasse nicht deklariert …“. In
  [ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) zeigt die
  Mutation „Vom Connector gelesenes, nicht deklariertes Feld gilt als `NONE`“ auf `PTC-CT-31`; dazu kommt „Standardwert
  gilt als `PRESENT`“. In der Tabelle der Wirkungen, Zeile „Entzug“, endet der letzte Satz: „… `undeclaredContent =
  NONE`, auch dann ohne Aussage über ein geändertes Anmeldegeheimnis und die in SPEC-678 Nr. 1 ausgenommenen Fälle“.

- **N-9: SPEC-675 Nr. 1,** am Ende des neuen Absatzes zu `fullyManaged`:

  > Umfassen `managedFields` und `managedMembers` einer Ressource nicht jedes Feld und die Mitglieder, die ihre Klasse
  > deklariert, gilt `NONE` für sie als `UNDETERMINED`. Ein Feld nach `partField` mit `written = false` zählt dabei
  > nicht.

  **`PRV-CT-211`,** ergänzt:

  > **Teilweise übernommen:** Klasse mit `fullyManaged`, `managedFields` ohne ein Feld der Klasse, `NONE` gemeldet:
  > Lesesicht `UNDETERMINED`, `inSync` falsch; nach erneuter Übernahme mit allen Feldern `NONE` und wahr

  Neue Mutation: „`managedFields` bleibt unbeachtet“, rot in diesem Teil, `make contract-test`.

- **N-10:** Fragen im nächsten Abschnitt. In
  [ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md) ersetzt Frage 3 den Abschnitt „Zur
  Annahme durch den Operator“.

- **N-11: SPEC-675 Nr. 7 b) (1),** nach „ein hinzukommendes `partField`“:

  > und ein anderes `fullyManaged`

  **SPEC-675 Nr. 5,** Ersatz des Satzes zu `inSync`:

  > `undeclaredContent` nennt die Angabe `undeclared` des letzten eindeutigen Lesens (SPEC-678 Nr. 1), ohne ein solches
  > `UNDETERMINED`. Bei einer Klasse mit `fullyManaged` ist `inSync` allein mit `NONE` wahr; bei jeder anderen sagt es
  > über Inhalte außerhalb des verwalteten Umfangs nichts. Über Änderungen im Ziel nach dem letzten Lesen sagt `inSync`
  > bei keiner Klasse etwas.

  **[ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md):** Target beider Mutationen zu
  `PTC-CT-31` ist `make contract-test`, wie bei den übrigen `PTC-CT-*`. Unter
  „Konsequenzen“: „Negativ, akzeptiert: Nach einem aufgegebenen Entzug bleibt das Kennzeichen einer vollständig
  verwalteten Ressource bestehen, solange sie fremden Inhalt trägt.“

## Berichtigte Fragen an den Nutzer

Am Lastenheft ist bei keinem Thema etwas zu ändern. Alle drei Fragen betreffen die Technik.

1. **Wiederaufnahme.** Ein Auftrag einer externen Fachdomäne wurde gesperrt, etwa weil er mehr Rechte verlangt hätte als
   erlaubt. Darf eine berechtigte Person ihn wieder starten, ohne dass die Bibliothek das sofort ablehnt?
   Empfehlung: ja.
   Vor jedem Schreiben wird erneut geprüft. Besteht das Problem noch, wird nichts Unerlaubtes geschrieben, und der
   Auftrag ist wieder gesperrt. Gibt es schon einen neueren Auftrag, endet der alte beim Neustart sofort; ein
   ausstehender Entzug geht dabei nicht verloren. Für die IAM-Provisionierung ändert sich nichts.
2. **Befund zur Abweichung ([ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md)).** Weicht das
   Ziel ab, fragt die Bibliothek die Fachdomäne, was geschehen soll.
   Darf die Fachdomäne ihren eigenen Vermerk im selben Schritt speichern, in dem ihre Antwort gilt? Empfehlung: ja. Dann
   gibt es nie eine Antwort ohne Vermerk. Preis: Bei gleichzeitigen Änderungen wird der Schritt wiederholt, und bei
   dauerndem Konflikt kommt die Frage später noch einmal.
3. **Fremde Einstellungen ([ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md)).** Jemand
   ändert eine von uns verwaltete Regel direkt am Gerät und nutzt eine
   Einstellung, die wir nicht kennen. Soll die Bibliothek das melden? Empfehlung: ja, bei Ressourcen, die die Fachdomäne
   als vollständig verwaltet angibt. Gemeldet wird nur, dass etwas Fremdes da ist; entfernt wird nichts. Bitte beachte
   drei Folgen:
   - Ein bestätigter Entzug heißt nur, dass das Entzogene weg ist. Die Ressource kann über eine fremde Einstellung
     weiter Zugang geben. Das ist heute schon so und bleibt so; neu ist, dass man es sieht.
   - Kann ein Connector nicht nachweisen, dass er fremde Einstellungen erkennt, gelten seine vollständig verwalteten
     Ressourcen nie als übereinstimmend.
   - Nicht erfasst werden die Reihenfolge von Regeln, der Inhalt verwiesener Objekte und ein geändertes Passwort. Eine
     Änderung fällt erst beim nächsten Lesen auf.

   Kleinere Wahl: nur anzeigen, wie Open NET vorschlägt. Dann meldet die Bibliothek trotz fremder Einstellung weiter
   Übereinstimmung.

## Geprüfter Antworttext an Open NET (vorläufig, bis zur Annahme)

> Danke für die drei Fragen. Unsere Antworten sind vorläufig. Bis wir sie bestätigen, bleibt bitte bei euren jetzigen
> Lösungen.
>
> **1. RESUME bei externen Fachdomänen**
>
> Der Widerspruch besteht. Die Abweisung mit PROVISIONING_RESUME_REJECTED ist für iam gedacht. Für externe Fachdomänen
> planen wir:
>
> - a) RESUME wird auch bei einem überholten Auftrag angenommen. Er endet dabei sofort in DISCARDED mit
>   ORDER_SUPERSEDED, ohne das Ziel zu lesen. Darin weichen wir von eurem Vorschlag ab: Würde er erst lesen, hielte er
>   den jüngeren Auftrag auf, auch einen Entzug. Aufgegeben wird dadurch kein Entzug. War der Ausgang eines seiner
>   Aufrufe unbekannt, bleibt dieser offen, bis er geklärt ist.
> - b) PRIVILEGE_EXCEEDED und SCOPE_VIOLATION sind kein Grund zur Abweisung. Unsere Prüfungen laufen vor jedem Schreiben
>   erneut. Die Grenze hinter diesen beiden Gründen kennt aber nur euer Connector; er muss sie in jedem apply vor dem
>   Schreiben selbst prüfen.
> - c) Ein neuer Auftrag ist nicht nötig. Nach behobener Ursache läuft derselbe Entzug weiter. Besteht die Ursache
>   fort, steht er wieder in QUARANTINED. DISCARD solltet ihr für einen Entzug nicht nutzen.
>
> Ist die Identitätsverwaltung der IAM-Module eingebunden, darf nur ein Principal entscheiden, dem eine aktive Person
> zugeordnet ist.
>
> **2. DriftHandler**
>
> - a) Lesen in der übergebenen Transaktion ist in Ordnung.
> - b) Schreiben ist heute nicht erlaubt. Wir wollen es zulassen, so wie bei OrderStore. Befund, Antwort und Aufträge
>   gelten dann gemeinsam oder gar nicht. Wirft decide, gilt REPORT_ONLY, und euer Datensatz besteht nicht. Bei einem
>   Konflikt läuft decide noch einmal. Es darf deshalb nichts außerhalb der Transaktion bewirken.
>
> Legt am besten je Vorlage einen neuen Datensatz an. resourceId und desiredVersion allein genügen nicht, um eine
> Wiederholung zu erkennen: In derselben Sollversion kann eine andere Abweichung folgen. Vergleicht auch den Inhalt von
> Drift, und antwortet jedes Mal nach dem aktuellen Stand. Der Befund nennt eure Antwort, nicht ihre Wirkung.
>
> **3. Nicht deklarierte Inhalte**
>
> - a) Ihr lest das richtig. Eine Meldung dafür gibt es nicht.
> - b) Wir wollen sie vorsehen, mit euren drei Werten und ohne Namen und Werte. Dazu gebt ihr je Klasse an, ob ihr die
>   Ressource vollständig oder nur teilweise verwaltet. Bei vollständiger Verwaltung ist ein fremder Inhalt eine
>   Abweichung, und inSync ist falsch. Ist er nicht bestimmbar, ist inSync ebenfalls falsch, ohne Vorlage. Bei
>   teilweiser Verwaltung steht er nur in der Lesesicht. Die Bibliothek ändert solche Inhalte nicht, auch nicht nach
>   RESTORE; allein ein DELETE entfernt sie mit der Ressource.
>
> Ob ein Connector solche Inhalte erkennt, belegt ein eigener Vertragsfall. Ohne ihn gilt die Angabe als nicht
> bestimmbar. Dasselbe gilt für eine Ressource, die ihr nur mit einem Teil ihrer Felder übernommen habt.
>
> Bitte beachtet: VERIFIED heißt bei einem Entzug nur, dass das Entzogene fehlt. Ob die Ressource sonst Zugang gibt,
> sagt es nicht. Nicht erfasst werden die Reihenfolge der Regeln, der Inhalt verwiesener Objekte, etwa einer
> Adressgruppe, und ein geändertes Anmeldegeheimnis. Eine Änderung am Gerät sehen wir erst beim nächsten Lesen. Eure
> vorläufige Regel für isolierte Bereiche bleibt deshalb richtig.
>
> Eine Frage an euch: Liefern eure Ziele eine Regel beim Lesen vollständig, sodass ein Connector jeden Inhalt einordnen
> kann?

## Antworten auf die Fragen des Auftraggebers

- **1, `iam` unverändert:** ja. `SEC-15`, `SEC-18`, `PROV-E2E-009` und SPEC-365 Nr. 5 e) gelten weiter, die Abweisung
  bleibt dort. Die Auflösung für andere Fachdomänen ist erst mit N-2 widerspruchsfrei.
- **1, Sicherheitsaussage:** Sie trägt für die Prüfungen nach SPEC-677 Nr. 2. `PRIVILEGE_EXCEEDED` und
  `SCOPE_VIOLATION` meldet extern der Connector; dort trägt seine Pflicht nach
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i). N-3 hält beides fest.
- **1, sofort `DISCARDED`:** zulässig. SPEC-677 Nr. 3 g) erlaubt das Ende vor der Klärung. Der Aufruf bleibt in `calls`,
  Schreibsperre und Aufrufkontext bleiben, und ohne offenen Auftrag liest der Arbeitslauf zur Klärung. Nr. 1 e) verlangt
  das Lesen allein für `IN_PROGRESS` und `RECONCILING`.
- **2:** Umgekehrte Sperrreihenfolge, Verklemmung und Wiederholung samt Rückfrage, auch nach abgefangenem `CONFLICT`,
  sind richtig gelöst; SPEC-677 Nr. 6 f) macht es bei `causeFor` ebenso. Die Ablösung nennt genau die zwei Sätze aus
  [ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) Nr. 4. Der Widerspruch bei `RestoreHold.state`
  ist geschlossen. Falsch zugeordnet sind allein die erschöpften Wiederholungen (N-4).
- **3, Lastenheft:** `fullyManaged` setzt i) um. „`VERIFIED` heißt nicht, dass jeder Zugang beendet ist“ folgt aus f):
  Weicht das Ziel in anderen Teilen ab, ist die einzelne Änderung mit ihrem Teil ausgeführt, der Sollzustand aber nicht
  erreicht. Ein neuer Satz im Lastenheft ist nicht nötig. Dem Nutzer war es nicht klar genug vorgelegt (N-10).
- **3, Wiederholung:** keine Schleife. Ein Auftrag fragt je `desiredVersion` einmal, jede Bestandsaufnahme erneut, wie
  bei jeder anderen Abweichung. `RESTORE` erzeugt für fremden Inhalt keinen Auftrag.

## Negativbefunde

- Kennungen: `PRV-CT-209` bis `PRV-CT-211`, `PTC-CT-31` und beide ADR-Nummern sind im Repo und auf allen lokalen Zweigen
  unter `spec/` und `docs/` frei.
- Decken-Regel: Kein vorgeschlagener Spec-Text nennt ADR, Slice, Welle oder Commit.
- `PTC-CT-23`: verträglich. Er verlangt, dass Ungenanntes unverändert bleibt; die neue Angabe liest nur.
- `partsGuarded`, `unguardedClasses`: nicht berührt. Angaben zu den Teilen zählen nicht als fremder Inhalt.
- `peerTrust` und
  [ADR-0218](../plan/adr/0218-angehaltene-erweiternde-entfernung-hindert-stilllegung-nicht.md): keine Überschneidung.
  `peerTrust` steht in `BindingView`, die neue Angabe in `ResourceView`. Fremder Inhalt macht eine Ressource nicht offen
  und hindert keine Stilllegung.
- `inSync` steuert keinen Ablauf der Bibliothek; ein dauerhaft falscher Wert hält keinen Entzug und keinen Auftrag auf.
- Die übrigen Mutationen beider ADRs treffen den genannten Teil ihres Falls.

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 2 |
| MEDIUM | 7 |
| LOW | 2 |
| INFO | 0 |

## Verdikt

- **Thema 1, Wiederaufnahme: blockiert** durch N-1 und N-2, beide mit fertigem Wortlaut behebbar. Die gewählte Lösung
  trägt.
- **Thema 2, [ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md): nicht blockiert.** N-4 und N-5
  vor der Annahme einarbeiten.
- **Thema 3, [ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md): nicht blockiert.** N-7
  bis N-9 ändern den Vertrag des Connectors und gehören vor die Annahme;
  N-10 gehört vor die Vorlage an den Nutzer.

Eine Nachschau genügt an den geänderten Stellen.

## Nachschau 2026-12-24 (einmalig, geänderte Stellen)

Geprüft: Gesamt- und Einzelpatches gegen `e5a2a0fb5`, beide ADR-Entwürfe, Index, Nutzerfragen, Antworttext. Bis
`d7f272a67` haben sich `spec/` und `docs/plan/adr/` nicht geändert. Kein Gate-Lauf.

**N-1 bis N-11: alle behoben.**

| Befund | Beleg im neuen Stand |
|---|---|
| N-1, N-2, N-3 | SPEC-119 Nr. 3, SPEC-120, SPEC-674 Nr. 2, SPEC-677 Nr. 5, `PRV-CT-209` |
| N-4, N-5, N-6 | SPEC-446 Nr. 7, SPEC-386 Nr. 6, SPEC-679 Nr. 1, `PRV-CT-210`, Liste der PostgreSQL-Fälle in SPEC-682 |
| N-7, N-8, N-9 | SPEC-678 Nr. 1, SPEC-675 Nr. 1, `PRV-CT-211`, `PTC-CT-31` |
| N-10, N-11 | Nutzerfragen und [ADR-0219](../plan/adr/0219-nicht-deklarierten-inhalt-einer-ressource-melden.md); SPEC-675 Nr. 5 f) und Nr. 7 b) (1) |

**Ergänzungen des Architect: ohne Widerspruch.**

- SPEC-679 Nr. 3 speichert das Gelesene; ob `NONE` gilt, entscheiden SPEC-675 Nr. 1 und SPEC-678 Nr. 1. `PRV-CT-211`
  prüft den Neustart.
- `PRV-CT-76` ohne `fullyManaged` folgt der Liste in SPEC-675 Nr. 7 b) (1); der Teilfall „Ablösung“ prüft die Freigabe.
- SPEC-677 Nr. 4 stimmt mit SPEC-675 Nr. 5 f) überein und ändert `VERIFIED` nicht.
- „Kein Lesen für 1“ in `PRV-CT-209` passt zu SPEC-677 Nr. 3 g): Einen ungeklärten Aufruf von 1 klärt der Abgleich von
  Auftrag 2.
- Die Ausnahme für `CONFLICT` beim Anlegen steht in SPEC-679 Nr. 1 und in `PRV-CT-210` gleich.

**Einzelpatches:** Jeder ist für sich anwendbar und nennt keinen Begriff und keinen Fall eines anderen Themas; ebenso
die drei Paare und der Gesamtpatch. Kein neuer Spec-Text nennt ADR, Slice, Welle oder Commit.

### N-12 — LOW: Die Abdeckungszeile zu LH-FA-62 nennt die neuen Fälle nicht

Die Zeile zu [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) in der Tabelle der
Spezifikation endet weiter bei `PRV-CT-208` und `PTC-CT-30`. Wer die Prüfungen der Anforderung dort abliest, übersieht
die neuen. Kein Patch ändert die Zeile. Wortlaut, wenn alle drei Themen gelten:

- „`PRV-CT-200` bis `PRV-CT-208`“ wird „`PRV-CT-200` bis `PRV-CT-211`“.
- „`PTC-CT-26` bis `PTC-CT-30`“ wird „`PTC-CT-26` bis `PTC-CT-31`“.

Gilt nur ein Teil, kommt nach „bis `PRV-CT-208`“ allein der jeweilige Fall hinzu: `PRV-CT-209` (Thema 1), `PRV-CT-210`
(Thema 2), `PRV-CT-211` und bei den Connector-Fällen `PTC-CT-31` (Thema 3).

**Hinweis zur Annahme:** Wird [ADR-0220](../plan/adr/0220-befund-zur-abweichung-im-rueckruf-schreiben.md) angenommen,
bekommt
[ADR-0179](../plan/adr/0179-arbeitsbereich-eines-externen-moduls.md) im Index den Vermerk „teils abgelöst
durch 0220“ neben 0215; die ADR selbst bleibt unverändert. Solange 0220 `Proposed` ist, fehlt er zu Recht.

### Verdikt der Nachschau

Thema 1, 2 und 3: nicht blockiert, gemeinsam oder einzeln annehmbar. N-12 beim Einbau mitnehmen; eine weitere Nachschau
ist nicht nötig. Nutzerfragen und Antworttext gelten unverändert.
