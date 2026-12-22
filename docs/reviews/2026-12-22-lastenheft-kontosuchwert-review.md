# Review-Report: Lastenheft 0.115.0 (Entwurf), Kontosuchwert im Audit — 2026-12-22

**Review-Art:** Spec-Review eines Bausteins vor der Entscheidung des Operators.

**Gegenstand:** `audit-suchwert.patch` auf `2730e5398` (passt ohne Konflikt); dazu die Übernahme der gekürzten Regel in
`2730e5398`.

**Skill:** `.harness/skills/reviewer.md` Version 13 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-22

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

- [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
  [LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) o),
  [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) und f),
  [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h),
  [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten),
  [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel),
  [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz),
  [LH-QA-38](../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten),
  [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Glossar
- Zum Verständnis, nicht als Maßstab: `SPEC-346` Nr. 2, `SPEC-364` Nr. 5, `SPEC-501` Nr. 7
- Report `2026-12-22-lastenheft-berechnete-werte-nachschau.md` mit C-1 bis C-3

Der Operator hat nicht entschieden, ob Kontosuchwerte im Audit bleiben dürfen. Dieser Report nimmt das nicht vorweg.

---

## Antworten auf die Prüffragen

| Frage | Ergebnis |
|---|---|
| Verlangt [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) das schon heute? | Ja, für das Entfernen von Verweisen bei LDAP. Das Audit muss Namen und Distinguished Names ohne Klartext zuordenbar machen, solange der Schlüssel geführt wird. Für Zuordnen, Ablösen, Ausnehmen und Abweichungen verlangt es das nicht; dort ist der Baustein eine neue Erlaubnis. |
| Widerspricht [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e) dem? | Dem Wortlaut nach ja: „nur Kennungen“ mit einer einzigen Ausnahme. Mit „keine Klartext-Personendaten“ verträgt es sich. Eine Klärung ist nötig, gleich wie der Operator über die übrigen Ereignisse entscheidet. |
| Ist die Aussage ehrlich? | Im Kern ja: nicht anonym, mit Schlüssel prüfbar. Zwei Folgen fehlen, und ein Satz verspricht zu viel, siehe K-2. |
| Sind alle Stellen erfasst? | [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung), [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) und [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) ja. [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel), [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) und [LH-QA-38](../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten) brauchen keine Änderung: [LH-FA-54](../../spec/lastenheft.md#lh-fa-54--sap-successfactors-als-provisionierungsziel) sagt nichts zum Audit, [LH-QA-03](../../spec/lastenheft.md#lh-qa-03--observability-und-datenschutz) betrifft Telemetrie, [LH-QA-38](../../spec/lastenheft.md#lh-qa-38--reproduzierbare-e2e-zu-quellen-bestandsaufnahme-organisation-datierung-und-dienstidentitäten) sucht Klartext. In [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) fehlt der Verweis, siehe K-5. |
| Ist der Nachweis prüfbar? | Ja, mit einem bekannten Testschlüssel; die Liste der gesuchten Angaben ist unvollständig, siehe K-3. |
| Geht es kürzer? | Ja: Die Erklärung steht dreimal. Sie genügt im Glossar, siehe Vorschlag. |

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| K-1 | MEDIUM | Der erste Satz von e) bleibt bei „nur Kennungen“ mit der Korrelationskennung als einziger Ausnahme, ebenso [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten). Der neue Satz erlaubt danach mehr. Der Widerspruch, den der Baustein auflösen soll, steht damit weiter im Text. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `spec/lastenheft.md` · „Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten“ | nein — Lesen | Widerspruch zweier Stellen |
| K-2 | MEDIUM | Prüfen lässt sich eine Angabe, nicht die Zugehörigkeit zu einem Konto: Ein neu vergebener Name ergibt denselben Wert für eine andere Person. Es fehlt, dass gleiche Werte Ereignisse auch ohne Schlüssel verbinden. Und „dieselbe Angabe“ ergibt nach dem Glossar über alle Ziele denselben Wert; das ist mehr Verknüpfbarkeit, als nötig ist. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) | `audit-suchwert.patch` · „ob er zu einem bekannten oder vermuteten Konto gehört“ | nein — Lesen | Aussage weiter als die Eigenschaft |
| K-3 | MEDIUM | Das Glossar lässt auch das Abgleichsmerkmal zu, oft eine E-Mail-Adresse. [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) braucht es nicht, das Verbot im Klartext in e) nennt es nicht, und der Nachweis sucht keinen Hash davon. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `audit-suchwert.patch` · „oder dem Wert des Abgleichsmerkmals eines Kontos“ | nein — Lesen | Nachweis enger als die Zusage |
| K-4 | LOW | „Er bleibt auch nach dem Löschen“ hat kein Ende. Audit-Ereignisse entfallen nach der Aufbewahrung. | [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) | `audit-suchwert.patch` · „Er bleibt auch nach dem Löschen der Identität und des Kontos“ | nein — Lesen | Unklarer Bezug |
| K-5 | LOW | [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) beschreibt denselben Wert, ohne ihn zu nennen. [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) sagt „tragen“, wo e) „darf“ sagt. | [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h), [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) | `spec/lastenheft.md` · „und so, dass sich ein Name oder Distinguished Name“ | nein — Lesen | Zwei Namen für eine Sache |

**Szenario zu K-2:** Das Konto `mmeier` wird gelöscht, ein Jahr später erhält eine andere Person denselben Namen. Eine
Prüfung mit dem Schlüssel trifft die alten Ereignisse. Wer den Satz im Lastenheft beim Wort nimmt, ordnet sie der
falschen Person zu.

**Szenario zu K-3:** Eine Umsetzung trägt beim Zuordnen SHA-256 der E-Mail-Adresse ins Audit ein. Jeder kann ihn mit
einer Adressliste ohne Schlüssel auflösen. Der Nachweis bleibt grün.

## Formulierungsvorschlag

Er schließt K-1 bis K-5 und ist kürzer.

**[LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e)**, Anfang; der eingefügte Absatz
des Bausteins entfällt, „Kontosuchwerte“ verweist auf das Glossar:

> „Audit-Ereignisse tragen nur Kennungen, keine Klartext-Personendaten, ausgenommen zwei Angaben: Ereignisse zu einem
> Konto im Zielsystem oder zu einem Verweis darauf ([LH-FA-05](../../spec/lastenheft.md#lh-fa-05--provisionierung) o),
> [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h),
> [LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten)) dürfen
> Kontosuchwerte tragen, auch nach dem Löschen der Identität und des Kontos, bis das Ereignis nach seiner Aufbewahrung
> entfällt. Die Korrelationskennung, die der Aufrufer in einer bei der Initialisierung festgelegten anderen Form mitgibt
> ([LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung)), steht in
> Ereignissen, Audit, Protokoll, Telemetrie (Span-Attribut `correlation_id`) und Fehlermeldungen auch nach dem Löschen.
> Jede Rückführung …“

**Glossar:**

> „Mit einem Schlüssel des Mandanten gebildeter Wert, der im Audit die externe Kennung, den Namen oder den Distinguished
> Name eines Kontos im Zielsystem oder eines Eintrags mit einem Verweis darauf vertritt. Er ist nicht anonym: Dieselbe
> Angabe in derselben Schreibweise ergibt je Ziel und Schlüssel denselben Wert, sodass sich Ereignisse auch ohne
> Schlüssel verbinden lassen, und wer den Schlüssel nutzen kann, kann eine bekannte oder vermutete Angabe gegen ihn
> prüfen. Ohne den Schlüssel lässt sich die Angabe aus ihm nicht bestimmen. Verschieden vom Suchwert einer
> Gleichheitsabfrage und vom Pseudonym
> ([LH-FA-33](../../spec/lastenheft.md#lh-fa-33--pseudonymisierung-konfigurierbarer-attribute))“

**[LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h):** hinter „ohne Namen und
Distinguished Names im Klartext“ einfügen: „, sondern mit Kontosuchwerten
([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e))“.

**[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Vorgabe:** statt des neuen
Halbsatzes hinter der Ausnahme für die Korrelationskennung:

> „ebenso ausgenommen sind Kontosuchwerte in Audit-Ereignissen; sie sind nicht anonym und bleiben auch nach dem Löschen
> ([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e));“

**[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten), Nachweis:**

> „ebenso wenig einen mit dem Schlüssel des Mandanten gebildeten Kontosuchwert in Audit-Ereignissen, wohl aber jeden
> ohne Schlüssel gebildeten Hash einer externen Kennung, eines Namens, eines Distinguished Name oder eines
> Abgleichsmerkmals; Gegenprobe: eine Umsetzung, die einen solchen Hash (SHA-256) einträgt, lässt den Nachweis
> fehlschlagen;“

Die Änderungen in [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung),
[LH-FA-46](../../spec/lastenheft.md#lh-fa-46--bestandsaufnahme-der-zielsysteme-und-verwaiste-konten) e) und an der
Bestätigung des Datenschutzbeauftragten passen unverändert.

## Folge für den Operator

Nach dem Löschen einer Person bleibt im Audit eine Spur ihres Kontos, die jemand mit dem Schlüssel und einem Verdacht
prüfen kann. Dafür lässt sich später nachweisen, an welchem Konto das System etwas geändert hat. Lehnt der Operator das
ab, muss [LH-FA-29](../../spec/lastenheft.md#lh-fa-29--ldap-als-provisionierungsziel) h) geändert werden, weil es solche
Werte heute verlangt.

## Übernahme der gekürzten Regel in `2730e5398`

Vollständig und wortgleich in beiden Absätzen der Fassung „Ja“; C-3 ist geschlossen. Kriterium,
[LH-FA-50](../../spec/lastenheft.md#lh-fa-50--berechtigungsmodell) l) und
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) sind gegenüber `0654b9af3` unverändert
und passen dazu. C-1 und C-2 betreffen allein die Fassung „Nein“, die hier nicht eingebaut ist.

## Negativbefunde

| Bereich | Ergebnis |
|---|---|
| Weitere Stellen mit „nur Kennungen“ ([LH-FA-24](../../spec/lastenheft.md#lh-fa-24--providerneutrale-authentisierung), [LH-FA-47](../../spec/lastenheft.md#lh-fa-47--organisationsstruktur-und-vorgesetzte), [LH-FA-55](../../spec/lastenheft.md#lh-fa-55--einschränkungen-überdauern-den-restore)) | geprüft, sie betreffen keine Konten im Zielsystem |
| [LH-FA-02](../../spec/lastenheft.md#lh-fa-02--objekt--und-relationsverwaltung) „Boundary (Löschumfang)“ | geprüft; das Ereignis zur Verwerfung braucht keinen Kontosuchwert |
| Zusagen über Protokolle und Telemetrie | geprüft; der Baustein erlaubt den Wert allein im Audit |
| Decken-Regel, Historie-Zeile, Zeilenlänge | geprüft, ohne Befund |
| Gates | `make docs-check-host` für diesen Report; sonst keine |

## Summary

| Kategorie | Anzahl |
|---|---|
| HIGH | 0 |
| MEDIUM | 3 |
| LOW | 2 |
| INFO | 0 |

**Finding-Klassen dieses Laufs:** Widerspruch zweier Stellen · Aussage weiter als die Eigenschaft · Nachweis enger als
die Zusage · Unklarer Bezug · Zwei Namen für eine Sache

## Verdikt

**Merge-blockierend:** ja, K-1 bis K-3. Wird der Vorschlag so übernommen, ist keine weitere Nachschau nötig. Der Entwurf
in `2730e5398` ohne den Baustein ist davon nicht berührt.

**Übergabe:** Die Findings gehen an den Verfasser, die Entscheidung über Kontosuchwerte an den Operator. Dieser Report
ist ein Lauf-Beleg und ersetzt keine Verifikation.
