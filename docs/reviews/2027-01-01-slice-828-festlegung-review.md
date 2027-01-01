# Review-Report: Festlegung zur verifizierten Beendigung (slice-828, Patch A) und Satz zu LH-FA-61 — 2027-01-01

**Review-Art:** Spec- und Plan-Review vor dem Bau

**Gegenstand:** Entwurf „Patch A“ (Spezifikation `SPEC-646`, `SPEC-652`, `SPEC-653`, `SPEC-657`, `SPEC-659`, `SPEC-670`;
Pläne slice-828 und slice-540) gegen `main` bei `ac2b9f594`, dazu der klärende Satz zu
[`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) e)

**Skill:** `.harness/skills/reviewer.md` @ Version 19 · **Modell:** claude-opus-5-6 · **Datum:** 2027-01-01

**Eingangs-Kontext:** Gelesen, kein Test und kein Gate gefahren. Der Patch lässt sich auf `ac2b9f594` anwenden.
Grundlage sind [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung), `SPEC-646`,
`SPEC-650` bis `SPEC-655`, `SPEC-657`, `SPEC-659`, `SPEC-660` und die Pläne slice-828 und slice-540. Vom Nutzer
bestätigt und nicht Gegenstand des Reviews: `TERMINATION_VERIFIED` heißt, dass über den Enforcement Point nachweislich
nichts mehr möglich ist, und die Sperre endet auch bei `POSSIBLE`.

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | HIGH | An `validUntil` kann ein eröffneter Zugriff ohne Anforderung der Beendigung und ohne Eskalation offen bleiben. Bisher ging jeder nicht beendete Zugriff nach `EXPIRED`, und die Beendigung wurde angefordert. Nach dem Patch bleibt ein eröffneter Zugriff in `INVALIDATED` mit „Zustand und Maßnahme“ stehen, auch wenn es keine Maßnahme `TERMINATE` oder `RESTRICT` gibt. Drei Fälle: (a) Die Neubewertung verlangt `DURABLE`. Deren Nachweis beendet nach Nr. 5 e) keinen Zugriff, hebt aber die Sperre auf; der Zugriff steht danach unbefristet in `INVALIDATED`, und eskaliert wird nach Nr. 5 b) allein eine Maßnahme ohne Nachweis. (b) Die Neubewertung ist noch nicht gelaufen. (c) `report` setzt den Zugriff nach dem neuen Nr. 5 b) selbst nach `EXPIRED`; dass die Fristprüfung für ihn die Beendigung noch anfordert, steht nirgends | [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) e) und i) („sichtbar und eskaliert“, Sperre bis zum Nachweis); `DPOL-E2E-009` („Fristprüfung beendet spätestens an `validUntil`“) | `SPEC-653` Nr. 4, `SPEC-652` Nr. 5 b); slice-540 VE-5 | ja, drei Fälle in VE-5 | Lücke durch geänderten Übergang |
| F-2 | MEDIUM | „Eröffnet“ ist nicht bestimmt, trägt jetzt aber drei Regeln: Ablauf, verifiziertes Ende und Exposition. Ein mit `INVENTORY` gemeldeter laufender Zugriff kann im Bestand unbekannt oder nach einem Restore nur `ISSUED` sein; `open` ist für ihn nicht vermerkt. Wörtlich gelesen fehlt er dann in der Exposition, und sein Nachweis führt nicht nach `TERMINATED_VERIFIED`; Maßnahme und Sperre enden zwar nach `SPEC-653` Nr. 5 e), der Zustand aber nicht. Nach `EXPIRED` ohne Eröffnung wäre er sogar in einem Endzustand | [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) j) („ermittelt und nachverfolgt; … bleibt Exposition“) | `SPEC-652` Nr. 2, Nr. 3 c), Nr. 4 | ja | Begriff ohne Bestimmung |
| F-3 | MEDIUM | `observedAt` ordnet Berichte über Uhren verschiedener Replikate. Geht die Uhr des Replikats, das `POSSIBLE` meldet, nach, oder die des Replikats mit verspätet zugestelltem `NONE` vor, gewinnt das sachlich ältere `NONE`, und die Exposition verschwindet. Die Begrenzung auf den Eingang fängt allein Zeitpunkte in der Zukunft ab. Zustand und Sperre sind nicht betroffen | [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) e) und h) | `SPEC-652` Nr. 6 d); slice-540 VE-4 | ja | Zeitvergleich ohne Toleranz |
| F-4 | MEDIUM | Eine wirksame Einschränkung lässt sich nicht berichten. `RESTRICT` ist erst mit dem Ende des Zugriffs `VERIFIED`; bis dahin sperrt sie das Paar, und der Zugriff steht nach `TERMINATION_VERIFY_DEADLINE` in `EFFECT_UNKNOWN`, obwohl die Einschränkung wirkt. Das ist vorsichtig und mit [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) d), e) und i) vereinbar: kein Erfolg ohne Nachweis, keine unveränderte Fortsetzung. Mit dem Default von 300 s endet der Zugriff vor der Eskalation nach 15 min, bei längerer Gültigkeit wird eine wirksame Einschränkung eskaliert. Die Spezifikation nennt diese Grenze nicht | [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) d) und e) | `SPEC-653` Nr. 5 e) | ja | Grenze nicht genannt |
| F-5 | LOW | Der Übergang nach `EFFECT_UNKNOWN` zählt Anlässe auf und lässt `report(TERMINATION_FAILED)` und `report(EFFECT_UNKNOWN)` aus, obwohl Nr. 6 a) den zweiten Bericht jetzt ausdrücklich verlangt. `SPEC-666` meint jeden Fall ohne verifizierte Wirkung | `SPEC-666` | `SPEC-652` Nr. 2 | ja | Aufzählung unvollständig |
| F-6 | LOW | `SPEC-653` Nr. 5 führt von `INVALIDATED` nach `EXTENDED`, die Tabelle in `SPEC-652` Nr. 2 nennt diesen Übergang nicht. Der Widerspruch steht schon auf `main`. Er betrifft keinen Typ aus slice-828: `AccessState` enthält `EXTENDED`, und die Gegenseite bewertet nicht neu. Zu klären vor slice-540 | — | `SPEC-652` Nr. 2 | ja | Widerspruch im Bestand |
| F-7 | LOW | Der Patch ändert die Spezifikation ohne Zeile in ihrer Historie | Baseline-Regelwerk Modul 3, Ziel-Form Spezifikation | `spec/specification.md` §Historie | ja | Formpflicht |
| F-8 | LOW | Der Lastenheft-Satz sagt etwas Neues zu (neue Freigabe trotz verbleibender Exposition), ohne dass ein Akzeptanzkriterium es prüft | Baseline-Regelwerk Modul 3, Ziel-Form Akzeptanzkriterium | [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) | ja | Zusage ohne Kriterium |
| F-9 | INFO | Die Begründung zum Satz nennt als Folge einer Ablehnung `SPEC-652` Nr. 6 c), `SPEC-653` Nr. 5 e) und VE-2. Es kämen `PEP-CT-05`, P-10, E-12 und die Gegenseite hinzu, wenn `POSSIBLE` auch den Zustand ändern soll. Bliebe allein die Sperre bestehen, genügt die genannte Liste | — | Begründung zum Satz | — | Folgenliste |
| F-10 | INFO | Wechseln `NONE` und `POSSIBLE` dauernd, beginnt die Frist immer neu, und es wird nie eskaliert. Jeder Wechsel steht als Bericht im Audit | — | `SPEC-652` Nr. 6 e) | — | Grenze |

## Korrekturvorschläge

**Zu F-1,** `SPEC-653` Nr. 4, statt „steht er eröffnet schon in … bleiben Zustand und Maßnahme“:

> Jeder eröffnete Zugriff mit erreichtem `validUntil`, der nicht beendet ist, hat danach eine Maßnahme `TERMINATE` oder
> `RESTRICT`. Besteht keine, fordert die Fristprüfung `TERMINATE` an, und er geht nach `TERMINATION_REQUESTED`; das gilt
> auch in `INVALIDATED`, neben einer Maßnahme `DURABLE` gleich welchen Zustands und für einen Zugriff, den `report` nach
> `EXPIRED` gesetzt hat. Besteht eine, bleiben Zustand und Maßnahme.

Dazu in VE-5 drei Fälle, je mit Eskalation nach der Frist: `INVALIDATED` mit verifizierter `DURABLE`, `INVALIDATED` vor
der Neubewertung, `EXPIRED` durch `report`. Rote Mutation: Die Fristprüfung wählt allein `ISSUED` bis `EXTENDED`. In
E-11 genügt der Zusatz „durch einen Bericht“ bei „bleibt an `validUntil` in seinem Zustand“; `INVALIDATED` verlässt die
Fristprüfung in slice-540.

**Zu F-2,** `SPEC-652` Nr. 2:

> Eröffnet ist ein Zugriff, dessen `open` gelang oder den ein Bericht `INVENTORY` als laufend meldet, auch wenn er zuvor
> unbekannt, nur ausgestellt oder ohne Eröffnung abgelaufen war.

Dazu ein Fall in E-10: `INVENTORY` zu einem nicht eröffneten Zugriff, danach `TERMINATION_VERIFIED`.

**Zu F-3,** `SPEC-652` Nr. 6 d): `NONE` gilt allein, wenn sein `observedAt` um mehr als `DECISION_CLOCK_SKEW` nach dem
jedes angenommenen `POSSIBLE` liegt; sonst gilt `POSSIBLE`. Eine größere Abweichung der Uhren ist als Grenze zu nennen.
VE-4 prüft genau auf und über der Toleranz. Ein Enforcement Point meldet `NONE` dann gegebenenfalls erneut.

**Zu F-4:** In `SPEC-653` Nr. 5 e) als Grenze nennen: Eine wirksame Einschränkung allein ist nicht nachweisbar; der
Zugriff steht bis zu seinem Ende in `EFFECT_UNKNOWN`, sperrt das Paar und wird nach der Frist eskaliert. Ein eigener
Bericht für die Einschränkung wäre eine neue Art in `EnforcementReport`; vor dem ersten Release ist sie nachtragbar.

**Zu F-5:** Auslöser „bis `TERMINATION_VERIFY_DEADLINE` nach der Anforderung kein `report(TERMINATION_VERIFIED)`, oder
vorher `MeasureAck.UNKNOWN` oder `report(EFFECT_UNKNOWN)`“.

**Zu F-8,** Vorschlag für [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung):

> **Boundary (verbleibende Exposition):** Gegeben: Ein entzogener Zugriff, der beim Ziel einen noch laufenden Vorgang
> ausgelöst hat. Wenn: der Enforcement Point nachweist, dass über ihn mit diesem Zugriff nichts mehr möglich ist. Dann:
> ist der Zugriff verifiziert beendet, der Vorgang als verbleibende Exposition ausgewiesen und nach der vereinbarten
> Frist eskaliert, und eine neue Entscheidung für dasselbe Subjekt und dieselbe Ressource wird nicht wegen des
> beendeten Zugriffs gesperrt. Ohne diesen Nachweis bleibt sie gesperrt.

## Antworten auf die Schwerpunkte

- **`TERMINATION_REQUESTED` über `validUntil` hinaus:** in Ordnung. Die Maßnahme bleibt, ihre Frist läuft weiter, und
  Exposition, Sperre und Eskalation bestehen. Die Lücke liegt bei `INVALIDATED` und `EXPIRED` ohne Maßnahme (F-1).
- **Früher Nachweis, Neubewertung, offene `DURABLE`:** in Ordnung. Ein veralteter Bericht beendet nichts, die
  Neubewertung läuft dennoch, `DURABLE` entsteht und sperrt bis zu ihrem eigenen Nachweis, und `PERMIT` belebt den
  Zugriff nicht.
- **`RESTRICT`:** mit [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung)
  vereinbar; ein Bericht fehlt, aber nicht aus Sicherheitsgründen (F-4).
- **Falsche Uhr:** Ja, sie kann eine Exposition verdecken, aber weder Zustand noch Sperre ändern (F-3).
- **`INVALIDATED` nach `EXTENDED`:** betrifft keinen Typ aus slice-828 (F-6).
- **Lastenheft-Satz:** passt zu Patch A, sagt allein das Was und nennt keine Technik. Er widerspricht i) nicht, sondern
  legt „Sicherheitsgrenze“ aus. slice-828 kann ohne ihn beginnen; die Sperre und ihr Ende baut slice-540.

## Negativbefunde

- Kein Verweis auf ADR oder Slice in den geänderten Stellen der Spezifikation.
- Keine neue ADR nötig: Modul, Lage der Ports und Ablage ändern sich nicht.
- `residualExposure` und `evidenceRef` sind an genau einer Art Pflicht; T-7 prüft Fehlen und falsche Stelle.
- `PEP-CT-05` mit Mittel (4) hat eine Prüfform; die Erklärung ohne solchen Vorgang steht als `teil` im Bericht.
- Der Ablauf im `report` nach dem Vergleich mit `basedOnSequence` weist keinen Bericht mit aktuellem Stand ab.
- `DISMISS` hebt die Sperre weiterhin nicht auf; erst der Nachweis tut es.

## Verdikt

**Patch A: nicht übernehmen, bevor F-1 behoben ist.** F-2 gehört in denselben Patch, weil die Gegenseite von slice-828
den Begriff „eröffnet“ braucht. F-3 und F-4 sind vor slice-540 zu entscheiden; F-5 bis F-8 gesammelt nachziehen.

**slice-828:** F-1 ändert keinen Typ und keinen Vertragsfall. Nach Übernahme des Patches mit F-1 und F-2 steht von
dieser Festlegung her nichts mehr dem Beginn entgegen, auch nicht der offene Lastenheft-Satz.

## Nachtrag: letzte Nachschau — 2027-01-01

Gelesen gegen `main` bei `b2a87037c`; kein Test und kein Gate gefahren. Patch A und der Patch zum Lastenheft lassen sich
dort anwenden.

| Gegenstand | Übernehmen | Ergebnis |
|---|---|---|
| Patch A | ja, mit N-1 | F-1 bis F-8 sind erledigt |
| Patch A2, `RESTRICTION_VERIFIED` | ja, mit N-3, wenn der Nutzer ihn will | stimmig, gefahrlos, mit [`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) vereinbar |
| Lastenheft 0.139.0 | ja | Satz und Kriterium passen zusammen und sagen allein das Was; N-4 mitnehmen |

**F-1:** behoben. Ab `validUntil` hat jeder eröffnete Zugriff eine Maßnahme `TERMINATE`. `RESTRICT` allein nicht genügen
zu lassen, ist richtig: Nach
[`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) c) endet die Freigabe an
der Grenze, eine Einschränkung beendet sie nicht. Nr. 5 f) deckt auch die Fristprüfung, die der Neubewertung zuvorkommt.

**F-2:** behoben. Dass `INVENTORY` zu einem nicht eröffneten Zugriff trotz veralteter `sequence` wirkt, ist richtig: Der
Bericht kann nur einschränken.

**N-1, HIGH, mit Patch A zu beheben:** `INVENTORY` zu `CLOSED` und `TERMINATED_VERIFIED` ohne jede Wirkung kann einen
laufenden Zugriff verbergen. Der Restore selbst ist nicht die Ursache: Was im älteren Stand beendet war, war es auch
davor. Der Fall entsteht, wenn das gemeldete Ende falsch war, etwa wenn ein Ersatzreplikat das Ende meldet und das
frühere Replikat danach wieder erscheint. Sein Bericht fiele ohne Maßnahme, Exposition und Meldung weg;
[`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) e) und j) verlangen das
Gegenteil. Ein verspätet eingetroffener älterer Bericht darf dagegen nichts ändern. Ersatz für den letzten Satz von
`SPEC-652` Nr. 3 c):

> Zu einem Zugriff in `CLOSED` oder `TERMINATED_VERIFIED` gilt dasselbe, wenn `observedAt` des Berichts, höchstens sein
> Eingang, um mehr als `DECISION_CLOCK_SKEW` (SPEC-664) nach dem des Berichts liegt, der das Ende meldete: Der Zugriff
> wird `INVALIDATED`, und eine neue Maßnahme `TERMINATE` entsteht, auch neben einer verifizierten. Sonst ändert
> `INVENTORY` dort nichts. Liegt der Zeitpunkt innerhalb der Toleranz, zeigt erst die nächste Meldung den Widerspruch.

Dazu in der Tabelle von Nr. 2: „— und jeder“ statt „— und jeder außer `CLOSED` und `TERMINATED_VERIFIED`“, und bei den
Endzuständen: „Aus ihnen führt allein Nr. 3 c) heraus.“ In E-10 und VE-7 je zwei Läufe für beide Zustände: genau
`DECISION_CLOCK_SKEW` nach dem Ende bleibt der Zustand; eine Millisekunde mehr führt zu `TERMINATION_REQUESTED`, und das
Paar ist gesperrt. Rote Mutation: `INVENTORY` nach gemeldetem Ende ohne Wirkung. Kein Typ ändert sich.

**N-2, MEDIUM, vor slice-540:** Zu einem unbekannten Zugriff kennt das Framework nach einem Restore weder Subjekt noch
Ressource; `EnforcementReport` nennt sie nicht, `MeasureView.subject` ist aber Pflicht, und VE-7 verlangt eine Sperre
des Paars. Ersatz: `MeasureView.subject` ist leer, wenn die Entscheidung im Mandanten nicht geführt ist.
`SPEC-653` Nr. 5 c) sperrt dann kein Paar; der Zugriff steht in der Exposition und wird eskaliert.
VE-7 verlangt die Sperre allein bei bekannter Entscheidung. slice-828 ist nicht betroffen,
denn `DecisionAdminPort` entsteht erst danach.

**N-3, LOW, zu Patch A2:** Die neue Entscheidung kann vor dem Bericht schon abgelaufen sein. In `SPEC-652` Nr. 6 f)
statt „und ist `validUntil` nicht erreicht“:

> und ist weder das alte `validUntil` noch das der neuen Entscheidung erreicht

Sonst gilt: Nach `DENY`, nach `onFailure` und neben `TERMINATE` ändert der Bericht nichts; eine offene `DURABLE` sperrt
weiter; ein veralteter Bericht ist abgewiesen.
[`LH-FA-61`](../../spec/lastenheft.md#lh-fa-61--neubewertung-und-kontrollierte-durchsetzung) d), e) und i) sind
eingehalten, denn die Neubewertung ist eine vollständige neue Prüfung und die Wirkung ist belegt. Weil A2
`EnforcementReport` und `PEP-CT-02` ändert, ist vor dem Start von slice-828 darüber zu entscheiden.

**N-4, LOW, zum Lastenheft:** Das Datum im Kopf bleibt auf 2026-12-31; die Historienzeile nennt 2027-01-01.

**Verdikt:** Mit N-1 kann Patch A auf `main`. Danach steht von dieser Festlegung her dem Beginn von slice-828 allein die
Entscheidung über A2 entgegen. Keine weitere Nachschau.
