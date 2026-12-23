# Review-Report: ADR-0197, Abwesenheit einer Ressource bestätigen — 2026-12-23

**Review-Art:** Design — Entscheidung und Entwurf der Spezifikation vor der Vorlage.

**Gegenstand:** [ADR-0197](../plan/adr/0197-abwesenheit-einer-ressource-bestaetigen.md) in `9f8b7e0f3` auf dem Zweig
`plan-start`, Status `Proposed`, gelesen gegen Spezifikation und Lastenheft desselben Stands, gemeinsam mit
[ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse. Ein
> `pfad`-Feld auf den geprüften Gegenstand hält den Stand des Laufs fest.

**Eingangs-Kontext:**

- [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) e), f), h), i);
  [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a) bis f), h)
- SPEC-674 Nr. 3 und 4; SPEC-675 Nr. 2 bis 7; SPEC-677 Nr. 3 bis 5, 7; SPEC-679 Nr. 1 bis 4; SPEC-682 Nr. 1
- [ADR-0185](../plan/adr/0185-pruefwert-nach-dem-restore.md) und
  [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md)

**Vorgehen:** Abläufe, Fälle und Mutationen sind am Text hergeleitet, nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH, blockiert | Die Widerlegung entfernt mehr, als je zu entziehen war. „Jeder gezeigte Inhalt …, den der Sollzustand nicht verlangt“, geht ohne Vorlage. **Ablauf 1:** Der letzte Bedarf einer Gruppe ist entfallen, das Löschen freigegeben, das Fehlen wird irrtümlich bestätigt, der Auftrag ist `VERIFIED`. Danach zeigt ein Lesen die Gruppe. Der Sollzustand verlangt nichts mehr, also werden alle Mitglieder entfernt, ohne neue Löschfreigabe. Das Lastenheft sagt für eine verwaiste Ressource: Auch der Entzug ist fachlich autorisiert, eine Entfernung braucht Vorgabe und Freigabe. `PRV-CT-173` prüft in diesem Lauf nur, dass kein `DELETE` kommt. **Ablauf 2:** Allein Anwesenheit ist verlangt, nichts ist zu entziehen. Ein von Hand ergänztes Mitglied hat die Fachdomäne mit `REPORT_ONLY` stehen lassen. Nach irrtümlicher Bestätigung und Widerlegung verschwindet es, ohne dass sie gefragt wird | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) e); [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) h) | Entscheidung Nr. 5; Entwurf zu SPEC-675 Nr. 6, „Widerlegung“; `PRV-CT-173` | ja, am Text | Entfernen ohne Autorisierung |
| F-2 | MEDIUM, blockiert | Taucht das Objekt nach der Bestätigung unter anderem Namen auf, geschieht nichts. Beide Personen sagen aus, dass es „auch unter anderem Namen“ fehlt. Ein Bestandslauf zeigt danach die bisherige Kennung unter anderem Namen. Der Umbenennungsbefund entsteht, der Entzug bleibt aber `VERIFIED`, nichts wird gemeldet, und nach `RESTORE` entsteht ein zweites Objekt. Die Bibliothek kennt den Gegenbeweis und nutzt ihn nur vor der Bestätigung (Entscheidung Nr. 7) | Bedrohung der ADR; `THR-513`; SPEC-675 Nr. 4 e) | Entwurf zu SPEC-675 Nr. 6, „Widerlegung“ | ja, am Text | Entzug gilt unbemerkt als erledigt (wie [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md), F-2) |
| F-3 | LOW | Die Lesart nennt [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) a), nicht c). Dort steht der stärkste Einwand: Notwendige Tatsachen müssen im Rahmen des Connector-Vertrags nachweisbar sein. Die Antwort trägt, gehört aber in die Lesart | [LH-FA-63](../../spec/lastenheft.md#lh-fa-63--situationsklassifikation-des-vorab-abgleichs) c) | Entwurf, Lesart | ja, am Text | — |
| F-4 | LOW | Die Zeile „Nach der Bestätigung wechselt der Zugang erneut“ begründet mit „die Abwesenheit ist verifiziert“. Zwischen der zweiten Bestätigung und dem erneuten Lesen stimmt das noch nicht. Das Ergebnis ist trotzdem richtig: Die Aussage gilt dem Ziel, nicht dem Leseweg, und ohne ein neues `ABSENT` wird nichts `VERIFIED` | Entwurf zu SPEC-675 Nr. 6 | Geprüfte Abläufe | ja, am Text | — |

**Klasse „Entzug gilt unbemerkt als erledigt“** (F-2, in
[ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) F-2). Für die Zeit nach der
Bestätigung vollständig durchgegangen:

| Was sich zeigt | Folge |
|---|---|
| bisherige Kennung unter der `ResourceRef`, Auftrag oder Bestandslauf | Widerlegung |
| bisherige Kennung unter anderem Namen, Bestandslauf | mit W-2 Widerlegung |
| andere Kennung unter der `ResourceRef` | mehrdeutig, Weg nach [ADR-0194](../plan/adr/0194-eigentumsbeleg-eines-ersetzten-objekts-aufgeben.md) |
| nicht lesbar | kein Entzug wird `VERIFIED`, der Vermerk bleibt |
| Ressource schon entfallen | genannte Grenze; der Bestandslauf führt das Objekt als nicht geführt |

## Wortlaut

**W-1 (F-1).** SPEC-675 Nr. 6, „Widerlegung“, statt „Die Bibliothek leitet mit neuer `desiredVersion` neu ab; jeder
gezeigte Inhalt …“ bis „wenn `DISABLED` verlangt ist.“:

> Die Bibliothek leitet mit neuer `desiredVersion` neu ab. Lebt ein Bedarf ohne `protective` und galt seit der
> Bestätigung ein Entzug auf ein `ABSENT` hin als erledigt, ist jeder gezeigte Inhalt des verwalteten Umfangs, den der
> Sollzustand nicht verlangt, ohne Vorlage nach SPEC-677 Nr. 7 c) zu entfernen; dass es einen solchen Entzug gab, hält
> der Vermerk ohne Namen und Werte fest. In jedem anderen Fall ist ein nicht verlangter Inhalt eine Abweichung nach
> dort c). Was eine Schutzmaßnahme oder ein Bedarf mit `DISABLED` ausschließt, ist immer zu entfernen. Ohne Bedarf
> ohne `protective` gilt Nr. 2 b): Die Ressource ist verwaist und gemeldet, und die Bibliothek entfernt an ihr sonst
> nichts.

Der Satz „Eine beendete Löschfreigabe lebt nicht auf.“ bleibt. Der erste Fall kann auch einen fremden Inhalt treffen,
weil die Bibliothek entzogene Inhalte nicht mehr nennen kann (SPEC-679 Nr. 4 a)); SPEC-677 Nr. 7 a) entscheidet beim
aufgegebenen Entzug ebenso. Entscheidung Nr. 5:

> **Widerlegt:** Zeigt ein späteres Lesen das Objekt mit der bisherigen Kennung, gilt die Bestätigung nicht mehr, und
> die Bibliothek meldet es. Galt durch sie ein Entzug als erledigt und braucht noch jemand das Objekt, entfernt sie
> sofort alles, was niemand verlangt. Eine Schutzmaßnahme wirkt ebenfalls sofort. Braucht niemand das Objekt mehr, ist
> es verwaist: Sein Entfernen braucht eine neue Freigabe. Alles andere legt sie der Fachdomäne vor.

Frage, unter „Ja“, statt „Taucht das Objekt später auf, meldet sie es und entzieht erneut.“:

> Taucht das Objekt später auf, meldet sie es und holt den Entzug nach. Braucht es niemand mehr, muss das Löschen neu
> freigegeben werden.

`PRV-CT-173`, statt „War es gelöscht verlangt: kein `DELETE` ohne neue Freigabe, `ORPHANED` gemeldet.“:

> War es nach dem letzten Bedarf gelöscht verlangt: kein Aufruf, auch kein Entzug eines Mitglieds, ohne neue Freigabe;
> `ORPHANED` gemeldet. War allein Anwesenheit verlangt und kein Entzug offen: Ein nicht verlangtes Mitglied wird dem
> `DriftHandler` vorgelegt und bleibt bei `REPORT_ONLY`.

Mutationen: „An der verwaisten Ressource werden Mitglieder ohne Freigabe entfernt“ und „Ohne erledigten Entzug wird
ein nicht verlangter Inhalt ohne Vorlage entfernt“, je rot in `PRV-CT-173`.

**W-2 (F-2).** SPEC-675 Nr. 6, „Widerlegung“, als weiterer Absatz:

> Entsteht, solange der Vermerk besteht, ein Umbenennungsbefund (Nr. 4 e)), ist die Bestätigung ebenso widerlegt: Der
> Vermerk entfällt, auditiert und gemeldet, und die Ressource ist wieder mehrdeutig, bis ein Lesen sie unter ihrer
> `ResourceRef` zeigt oder ihre Abwesenheit nach dem Ende des Befunds neu bestätigt ist. Die Bibliothek leitet mit
> neuer `desiredVersion` neu ab; galt seit der Bestätigung ein Entzug auf ein `ABSENT` hin als erledigt, steht er
> wieder aus und wird gemeldet. Es wird nichts angelegt.

Im Absatz „Abwesenheit bestätigen“ zählt dieser Zustand als Abwesenheitszweifel: nach „der vorige Absatz“ „oder eine
Widerlegung durch einen Umbenennungsbefund“. In Entscheidung Nr. 7 nach „ist der Aufruf abgewiesen“: „; zeigt er es
erst danach, ist die Bestätigung widerlegt“. `PRV-CT-173`:

> Zeigt ein Bestandslauf nach der Wirkung die bisherige Kennung unter anderem Namen: `ABSENCE_REFUTED`, gemeldet,
> Entzug nicht mehr erledigt, nach `RESTORE` keine Anlage; endet der Befund, ist eine neue Bestätigung möglich.

Mutation: „Ein Umbenennungsbefund nach der Bestätigung ändert nichts“, rot in `PRV-CT-173`.

**W-3 (F-3, blockiert nicht).** Lesart, nach „a)“ „und c)“, am Ende: „Die Tatsache `ABSENT` kommt aus dem
Connector-Vertrag; die Personen fügen keine hinzu.“

**W-4 (F-4, blockiert nicht).** Tabelle: „Kein neuer Zweifel: Die Aussage gilt dem Ziel, nicht dem Leseweg. `VERIFIED`
folgt erst aus dem Lesen unter dem neuen Zugang“.

## Antworten auf die gestellten Fragen

- **Trägt das Lastenheft?** Ja, ohne neuen Satz. Abwesenheit meldet weiter allein der Connector, und `VERIFIED` folgt
  allein aus einem Lesen. Den Zweifel nach einem Wechsel setzt die Spezifikation, nicht das Lastenheft; sie darf auch
  regeln, wie er endet. Manuelle Entscheidungen sind nach
  [LH-FA-62](../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f) zulässig, wenn sie
  autorisiert und auditiert sind und keine Schutzgrenze umgehen. Ungeklärte Aufrufe, Schreibprüfungen und
  Löschfreigabe bleiben. [ADR-0185](../plan/adr/0185-pruefwert-nach-dem-restore.md) beruht auf derselben Lesart. Ein
  eigener Satz wäre nötig, wenn die Aussage selbst ohne Lesen genügte; das tut sie nicht.
- **Nur für bestätigten Stand und Kontext?** Ja. Die erste Aussage entfällt mit neuer `desiredVersion`, Freigabe (auch
  allein wegen der Version), Ablösung, Zugangswechsel und dem Ende des Zweifels, auch durch ein nicht lesbares
  Ergebnis. Nach der zweiten bleibt die Aussage über einen Wechsel hinaus gültig; das ist richtig (F-4).
- **Abweisungen:** Vollständig für offene Aufrufe, laufende Aufträge, Übernahmeabsicht, Warten nach einem Restore und
  Umbenennung. Kein Fall ist ohne Code.
- **Neuanlage:** Eine bestätigte Ressource entsteht erst nach `RESTORE` (SPEC-677 Nr. 7 e)).
- **`iam`:** Abgewiesen mit `ACCESS_DENIED`. Richtig, solange
  [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) `iam` nicht erfasst (dort
  F-1).
- **Audit:** Beide Aussagen und die Widerlegung mit Person und Grund, ohne Namen und Kennung.
- **Löschumfang:** Mit `VERIFIED` entfällt die Ressource nach SPEC-679 Nr. 4 f). W-1 speichert allein eine Tatsache,
  keine Namen.
- **Verhältnis zu `releaseOwnership`:** Getrennt und vollständig. Dort steht ein anderes Objekt unter dem Namen, hier
  keines; beide Abweisungen schließen sich gegenseitig aus.
- **Frage an den Operator:** Verständlich und einzeln entscheidbar. Wird Teil A von
  [ADR-0196](../plan/adr/0196-abwesenheit-nach-einem-versionswechsel-des-connectors.md) abgelehnt, entfällt „oder
  die Version“; Konfiguration und Konto tragen die Frage allein.

## Negativbefunde

- `PRV-CT-171` bis `-173` und `THR-513` sind in Spezifikation und Entwürfen frei.
- Keine Überschneidung mit [ADR-0195](../plan/adr/0195-nicht-nachgewiesene-operationen-in-der-zielbindung.md) oder
  [ADR-0198](../plan/adr/0198-daten-der-installation-einer-externen-fachdomaene.md) in SPEC-675 Nr. 6.
- Die übrigen Mutationen treffen den genannten Fall.
- Die Spezifikationsentwürfe nennen weder ADR noch Slice.

## Verdikt

Noch nicht vorlagereif. Mit W-1 und W-2 im Wortlaut ja, ohne weitere Nachschau.
