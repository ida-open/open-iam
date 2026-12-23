# Review-Report: Plan slice-695 und Folgestellen — 2026-12-23

**Review-Art:** Plan — Slice-Pläne gegen Spezifikation und Entscheidung, vor `next/`.

**Gegenstand:** Zweig `plan-start`, Stand `e07e7d0ff`: slice-695 ganz; die Änderungen in slice-541, 658, 659, 660, 673,
684, 690 und 691 aus `793b54367` und `e07e7d0ff`; als Stichprobe zu `d37053e91` die Zellen AB-25 und AB-27 bis AB-30
(slice-686), B-32 bis B-37 (slice-682) und LU-17 (slice-691).

**Skill:** `.harness/skills/reviewer.md` @ Version 18 · **Modell:** claude-opus-5-6 · **Datum:** 2026-12-23

> **Zitier-Form.** Dieser Report friert ein; was er zitiert, bewegt sich weiter. Deshalb Kennung statt Adresse.

**Eingangs-Kontext:**

- [ADR-0206](../plan/adr/0206-auftraege-einer-uebernahme.md)
- SPEC-675 Nr. 2 c), Nr. 4, Nr. 5 c), d) und Nr. 6, SPEC-676 Nr. 3, SPEC-677 Nr. 1, 2 und 5, SPEC-679 Nr. 2 bis 4,
  SPEC-682 (`PRV-CT-58`, `PRV-CT-177`, `PRV-CT-178`, `PRV-CT-182`)

**Vorgehen:** Jeder Teilfall der vier Fälle und jeder Satz in SPEC-675 Nr. 5 d) (1) bis (7) ist einer Zelle zugeordnet,
danach je Mutation geprüft, ob ihre Zelle rot wird. Nichts ist ausgeführt.

---

## Findings

| ID | Kategorie | Befund | Quelle | Pfad | Verifizierbar | Klasse |
|---|---|---|---|---|---|---|
| F-1 | MEDIUM | „Bis `ADOPTED` bleibt zu entfernen und hinzuzufügen, was die Freigabe ausweist“ steht nicht in der Satztabelle. EA-5 bis EA-8 lassen allein Entzogenes zurückkehren; ein weiterer erweiternder Auftrag hat keine Zelle | SPEC-675 Nr. 5 d) (4) | slice-695 §3 | ja, Zelle | Satz ohne Zelle |
| F-2 | MEDIUM | Der Übergangsfall nennt `DISCARD` und die neue Sollversion. Ein Auftrag endet aber auch durch eine entzogene Freigabe `DISCARDED`. Was dann mit dem anderen Auftrag und der Absicht geschieht, sagt bis slice-695 keine Zelle | SPEC-677 Nr. 2 c) | slice-673 §3 | ja, Zelle | Übergang |
| F-3 | MEDIUM | L-25 erwartet das Ende der Übernahmeabsicht nach dem Löschen des Quellobjekts. Verlangt ein zweites Objekt die Ressource, bleibt die Absicht bis slice-695 offen, die Erwartung ist in slice-666 nicht herstellbar. Herstellbar ist sie, wenn die Ressource selbst endet; der Aufbau sagt es nicht | SPEC-679 Nr. 4 a), e), f) | slice-666 §3 | ja, Zelle | Übergang |
| F-4 | MEDIUM | EA-29 läuft im gemeinsamen Aufbau an einem fremden Objekt ohne Eigentumsnachweis. `RELEASE` ist dort auch ohne Sperre `OWNERSHIP_MISSING`; „nicht mehr `WRITE_LOCKED`“ kann mit der Mutation grün bleiben | SPEC-675 Nr. 2 c) | slice-695 §3 | ja, Mutation | Orakel |
| F-5 | LOW | Der Zähler je Inhalt gilt nur, solange die Absicht offen ist. Sein Ende hat keine Zelle; überdauerte er, scheiterte eine neue Übernahme zu früh | SPEC-679 Nr. 3 | slice-695 §3 | ja, Zelle | Satz ohne Zelle |
| F-6 | LOW | Unter der Erweiterungssperre gehört allein ein neutraler Marker zur Übernahme. EA-10 prüft den erweiternden ohne Sperre, EA-15 allein den neutralen | SPEC-675 Nr. 5 d) (1), (3) | slice-695 §3 | ja, Zelle | Satz ohne Zelle |
| F-7 | LOW | Bei einer Teilung an der genannten Naht läge EA-9 im ersten Teil, verlangt aber den Abbruch aus dem zweiten | — | slice-695 §4 | nein, Review | Naht |

Keiner blockiert. Kein Befund betrifft slice-541. F-2 ist vor `next/` von slice-673 zu beheben, F-3 vor `next/` von
slice-666, die übrigen vor `next/` von slice-695.

**Klasse „Satz ohne Zelle“:** Sie trat schon im Bericht zu slice-688 bis 694 auf. Verlangt ist deshalb die ganze
Abdeckung: Die Sätze (1) bis (7) sind hier vollständig durchgesehen, offen sind allein F-1, F-5 und F-6.

## Korrekturen

**F-1,** slice-695, EA-5:

- Erwartung, am Ende: „Eigener Lauf: Der Test entfernt b nach dem Hinzufügen, bevor der Marker-Auftrag liest: ein
  zweiter erweiternder Auftrag, `ADOPTED` erst danach“.
- Mutation, am Ende: „; ein weiterer Auftrag entsteht allein für einen Entzug“.
- Satztabelle, neue Zeile vor „(4) Je Art höchstens ein offener“:

> | (4) Bis `ADOPTED` bleibt zu entfernen und hinzuzufügen, was die Freigabe ausweist und die Übernahme umfasst | EA-5 |

**F-2,** slice-673, Übergangsfall „Abbruch einer Übernahme bis slice-695“:

- Erwartung, vor „In slice-695“: „Eigener Lauf, die Freigabe wird nach der Aufnahme entzogen: Der Auftrag, der an der
  Reihe ist, endet `DISCARDED` mit `RELEASE_WITHDRAWN`, kein anderer der Übernahme sendet, die Absicht bleibt offen.“
- Danach: „In slice-695 ersetzen EA-17, EA-19 und EA-20 den Fall“; ebenso in §2 von slice-695.
- Mutation, am Ende: „; nach der entzogenen Freigabe sendet ein anderer Auftrag der Übernahme“.

**F-3,** slice-666, L-25, Erwartung:

> Allein O verlangt die Ressource; O wird gelöscht, während ein Auftrag der Übernahme in `IN_PROGRESS` steht: Die
> stabile Kennung steht in der Übernahmeabsicht, bis die Ressource endet, danach nirgends mehr. Verlangt auch P die
> Ressource: slice-695 (EA-22)

Mutation: „Kennung überdauert das Ende der Ressource“. Dazu slice-695, EA-22:

- Erwartung: „O und P verlangen die Ressource, O wird bei offener Übernahme gelöscht: alle Aufträge `DISCARDED`, Absicht
  beendet, gemeldet, kein weiterer Aufruf; die stabile Kennung der Absicht steht nirgends mehr“.
- Mutation, am Ende: „; die Kennung überdauert das Ende der Absicht“.

**F-4,** slice-695, EA-29, Erwartung:

> Aufbau wie LU-1 (slice-691), die Ressource trägt also einen Eigentumsnachweis: Während der Übernahme ist
> `releaseRemoval` mit `RELEASE` `WRITE_LOCKED`. Nach dem Abbruch besteht keine Freigabe, und ein neues `RELEASE` wird
> angenommen; am fremden Objekt kein `DELETE`

**F-5,** slice-695, EA-6:

- Erwartung, am Ende: „Danach `DISCARD` und eine neue Übernahme, a kehrt einmal zurück: ein weiterer Auftrag,
`ADOPTED`“.
- Mutation, am Ende: „; der Zähler überdauert die Absicht“.
- Bei einer Teilung gehört dieser Zusatz zum zweiten Teil.

**F-6,** slice-695, EA-15:

- Erwartung, am Ende: „Eigener Lauf, das Feld des Markers trägt `grants`: Er wird unter der Sperre nicht geschrieben“.
- Mutation, am Ende: „; ein erweiternder Marker wird unter der Sperre geschrieben“.

**F-7,** slice-695 §4, nach „den ersten beiden Liefer-Punkten“: „; der Abbruch in EA-9 gehört zum zweiten Teil“.

## Antworten

1. **Träger:** Jeder Teilfall hat einen Träger, keiner fehlt.

   | Fall | Träger |
   |---|---|
   | `PRV-CT-58` | slice-673; unbekannter Ausgang und keine zweite Absicht slice-674 |
   | `PRV-CT-177` | EA-1 bis EA-6, EA-9, EA-11, EA-17 bis EA-20; ohne Nachweis slice-684 (NN-14); erweiternde Entfernung slice-658; `iam` slice-660 (U-70) |
   | `PRV-CT-178` | EA-12 bis EA-15, EA-26; eigene Ressource, auch ohne Nachweis für `ADD_MEMBER`, slice-659 |
   | `PRV-CT-182` | slice-690 (AQ-6) für das fremde Objekt; die eigene Ressource als Zusatz in slice-659 |

   EA-14 und LU-8 prüfen beide einen anderen laufenden Auftrag. Das ist gewollt: LU-8 baut die Sperre und ist dort
   Zusatz, EA-14 trägt den Teilfall. Hinter den Sammelzeilen „übrige Sätze“ fehlt außer F-1, F-5 und F-6 nichts.
2. **Zwischenstand:** Ja, ein Entzug kann liegen bleiben. Nach einer neuen Sollversion bleibt die Absicht offen, ein
   neues `adopt` ist `WRITE_LOCKED`, und am fremden Objekt endet auch ein neuer Entzug mit `OWNERSHIP_MISSING`. Wirksam
   ist das vor slice-695 nirgends: Bis slice-657 schreibt außer `iam` keine Fachdomäne in ein Zielsystem, `iam` zieht
   erst mit slice-660 um, und vor slice-687 gibt es kein Release, also auch keinen Bestand mit offener Absicht. Eine
   eigene Ressource wird erst ab slice-659 erneut übernommen. Die Reihenfolge ist richtig.
3. **Mutationen, Größe, Naht:** Die Mutationen treffen ihre Zelle, außer in EA-29 (F-4). 29 Zellen sind vertretbar;
   slice-682 und slice-686 sind ähnlich groß. Die Naht zwischen den ersten beiden Liefer-Punkten ist sicher, weil der
   Übergangsfall bis zum zweiten Teil bleibt, mit F-2 auch bei entzogener Freigabe.
4. **Stichprobe:** in Ordnung. Die Ausnahme zu AB-25 trägt: Mit gespeicherter Kennung ist ein Treffer ohne Kennung nach
   SPEC-675 Nr. 4 a) nicht eindeutig eigen; die Zelle prüft den Zweig ohne gespeicherte Kennung am Merkmalsbefund. B-32
   bis B-37, AB-27 bis AB-30 und LU-17 sind nach dem Wortlaut herstellbar, und ihre Mutationen werden rot.

## Negativbefunde

- Die Änderungen in slice-541, 658, 659, 660, 684, 690 und 691 stimmen mit der Spezifikation überein.
- slice-663 trägt die offene Übernahme bei einer Klasse in `unguardedClasses` schon; dort ist nichts nachzuziehen.
- Reihenfolge und Startbedingungen von slice-691, 695 und 667 passen zueinander, auch in `wave-016` und Roadmap.
- [ADR-0207](../plan/adr/0207-zielbindung-mit-unausfuehrbarem-rest-stilllegen.md) ist nicht Gegenstand.

## Verdikt

Kein blockierender Befund. Der Planstand trägt; F-1 bis F-7 sind mit dem Wortlaut oben zu den genannten Zeitpunkten
nachzuziehen.
