# ADR-0193: Verlangt ein Ziel beim Anlegen ein Passwort, erzeugt der Connector einen Wert, den niemand erfährt

**Status:** Proposed

**Datum:** 2026-12-23

**Autor:** Claude (Architect)

**Bezug:** [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d), e), f), i), l),
[LH-QA-02](../../../spec/lastenheft.md#lh-qa-02--zuverlässigkeit-und-wiederanlauf),
[ADR-0120](0120-provisionierung-als-optionale-blf-bibliothek.md),
[ADR-0186](0186-schutz-der-teile-beim-schreiben.md) — bleiben, werden ergänzt;
[ADR-0188](0188-ergebnisse-des-connectors-mit-grund.md) — vorgelegt, der Entwurf unten setzt dessen Text voraus

**Supersedes:** —

**Schärft:** [SPEC-675](../../../spec/specification.md#spec-675--ressourcen-bedarfe-und-verwaltungsbereiche) Nr. 3 und
Nr. 5 a),
[SPEC-677](../../../spec/specification.md#spec-677--auftrag-prüfungen-vor-dem-schreiben-und-schreibsperre) Nr. 3,
[SPEC-678](../../../spec/specification.md#spec-678--connector-vertrag-der-bibliothek) Nr. 2 und Nr. 3,
[SPEC-681](../../../spec/specification.md#spec-681--fehlercodes-der-fachdomänenunabhängigen-provisionierung),
[SPEC-682](../../../spec/specification.md#spec-682--vertragsfälle-der-bibliothek) und das Bedrohungsregister

**Regeln:** Baseline-Regelwerk `modul-04-adrs.md` §Ziel-Form: ADR (MADR).

---

## Kontext

Manche Ziele legen ein Konto nur an, wenn der Aufruf ein Passwort enthält. Eine Fachdomäne außer `iam` kann es nicht
mitgeben: Ein Feld, das das Ziel nie zurückgibt, ist nicht verwaltbar (ADR-0188). Ohne Regelung kann die Bibliothek
solche Konten nicht anlegen, oder jeder Connector löst es auf eigene Weise, ohne dass es jemand sieht.

Die Fachdomäne Open PAM setzt das nutzbare Passwort danach über einen eigenen Vertrag außerhalb der Aufträge. Gefragt
ist allein der Wert für den anlegenden Aufruf.

**Das Lastenheft trägt das ohne Änderung:**

| Stelle | Warum sie nicht entgegensteht |
|---|---|
| [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f): Erfolg setzt die Verifikation des freigegebenen Sollzustands voraus | Der Wert gehört nicht zum Sollzustand. Verifiziert wird das Konto mit seinen Feldern |
| [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) d): keine fachliche Entscheidung im Connector | Dass ein Wert nötig ist, bestimmt das Ziel; der Wert selbst hat keine fachliche Bedeutung |
| [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) f): Wiederholung nur ohne doppelte Wirkung; i): Unsicheres wird vor dem Schreiben abgewiesen | Beides sind Bedingungen dieser Entscheidung (Nr. 3) |
| [LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) i): keine Zugangsdaten in Audit, Fehlern, Diagnose | Bedingung dieser Entscheidung (Nr. 4) |
| Abgrenzung „Kein Privileged Access Management“: kein Tresor, keine Passwortrotation | Der Wert wird weder aufbewahrt noch gewechselt |
| „Verwaltung oder Synchronisation von Passwörtern der Zielbenutzer“ ist nicht Gegenstand; [LH-FA-44](../../../spec/lastenheft.md#lh-fa-44--active-directory-als-provisionierungsziel) d): kein Passwort | Beides steht bei den Zielen von `iam`; dort ändert sich nichts ([LH-FA-62](../../../spec/lastenheft.md#lh-fa-62--fachdomänenunabhängige-provisionierung) l)) |

**Bedrohung:** Eine wiederholte oder verspätet wirkende Anlage setzt ein inzwischen gesetztes Passwort zurück, oder
jemand erfährt oder errät den Wert und meldet sich an, bevor das nutzbare Passwort gesetzt ist.

## Entscheidung

Wir wählen: **Der Connector erzeugt für den anlegenden Aufruf ein zufälliges Anfangsgeheimnis, benutzt es einmal und
behält es nicht.** Die Ausnahme ist eng.

1. **Nur wo nötig.** Allein bei `CREATE`, allein wenn das Ziel die Anlage ohne diesen Wert ablehnt, und allein für ein
   Geheimnis, mit dem sich das angelegte Konto selbst anmeldet. Nie beim Ändern, Aktivieren oder Übernehmen. Für andere
   Pflichtfelder gilt das nicht: Sie sind lesbar und gehören in den Sollzustand.
2. **Sichtbar und freigegeben.** Der Connector nennt es je Klasse (`initialSecret`). Beim Vorlegen trägt die Bibliothek
   diese Klassen in die Zielbindung ein (`initialSecretClasses`), und die zweite Person gibt sie mit frei. Der Connector
   erzeugt den Wert nur für eine dort genannte Klasse.
3. **Ein vorhandenes Konto bleibt, wie es ist.** Zulässig ist das nur an einem Ziel, das eine Anlage auf ein
   vorhandenes Objekt ablehnt, ohne daran etwas zu ändern, in einem Schritt mit der Anlage. Dann ist auch eine
   verspätete oder wiederholte Anlage harmlos: Sie trifft das Konto und endet mit `ALREADY_PRESENT`. Vorheriges Lesen
   allein genügt nicht.
4. **Niemand erfährt den Wert.** Er stammt aus einem kryptografischen Zufallsgenerator, mit mindestens 128 Bit Zufall
   innerhalb der Passwortregeln des Ziels. Er geht allein an das Ziel und erscheint in keiner Ausgabe, auch wenn das
   Ziel ihn wiederholt. Ein Ziel, das ihn etwa per E-Mail weitergibt und bei dem sich das nicht abschalten lässt,
   scheidet aus.
5. **Nachweis.** Ein neuer Vertragsfall belegt Nr. 1 bis 4. Ohne ihn gilt die Anlage dieser Klasse als nicht
   nachgewiesen; alles andere läuft weiter.

**Wiederholung mit anderem Wert.** Jeder Aufruf erhält einen neuen Wert; einen alten aufzubewahren hieße, ein Passwort
zu speichern. Für die Bibliothek ist die Wiederholung derselbe Aufruf, denn sie kennt den Wert nicht. Ein Ziel mit
Idempotenzschlüssel kann sie dagegen als anderen Inhalt ablehnen. Dann trägt der Schlüssel die Wiederholung nicht, und
der Connector darf `IDEMPOTENCY_KEY` nicht zusagen. Er kann eine andere Garantie nachweisen, etwa
`CONVERGENT_SET`: Nach Nr. 3 ändert die zweite Anlage nichts. Hat er keine, bleibt die Ressource nach unbekanntem
Ausgang wie bisher gesperrt.

**Zugang vor dem ersten nutzbaren Passwort.** Das Konto ist ab der Anlage aktiv, denn `PRESENT` verlangt das bei einer
Klasse mit `DISABLE`, und `DISABLED` legt nichts an (`SPEC-675` Nr. 2). Mit dem Anfangsgeheimnis meldet sich niemand an,
weil niemand es kennt. Andere Anmeldewege, etwa Single Sign-on oder „Passwort vergessen“, bestehen wie bei jedem
aktiven Konto; ob das Vorhandensein einen Zugang herstellt, sagt weiter `presenceGrants`. „Deaktiviert anlegen“ wird
nicht verlangt: Der Auftrag müsste das Konto gleich danach aktivieren, gewonnen wäre nichts.

**`iam`** bleibt unverändert: `initialSecretClasses` ist leer, und kein IAM-Connector sendet ein Passwort.

## Frage an den Operator

**Anforderung:** keine. Das Lastenheft bleibt, wie es ist.

**Technik:** Darf ein Connector außerhalb der IAM-Provisionierung beim Anlegen eines Kontos ein zufälliges Passwort
erzeugen, wenn das Ziel sonst kein Konto anlegt?

- **Ja (Empfehlung):** Solche Konten lassen sich anlegen. Niemand erfährt das Passwort, es wird nicht gespeichert, und
  ein vorhandenes Konto wird nie überschrieben. Wer die Zielbindung freigibt, sieht, für welche Arten von Konten das
  gilt. Das Konto ist sofort aktiv; anmelden kann sich über das Passwort erst jemand, wenn die Fachdomäne ein eigenes
  gesetzt hat.
- **Nein:** An solchen Zielen legt die Fachdomäne die Konten selbst an, und die Bibliothek übernimmt sie danach.

## Verglichene Alternativen

| Option | Pro | Contra |
|---|---|---|
| A — Nein: Die Fachdomäne legt solche Konten selbst an, die Bibliothek übernimmt sie (`adopt`) | Keine Änderung am Vertrag | Die Fachdomäne baut Wiederholung, unbekannten Ausgang und Audit der Anlage ein zweites Mal; jede Anlage braucht danach eine Übernahme |
| B — Die Fachdomäne gibt den Wert mit dem Auftrag oder je Versuch mit | Die Fachdomäne kennt das erste Passwort und braucht keinen zweiten Schritt | Ein Geheimnis läuft durch die Bibliothek; es ist nicht durch Lesen verifizierbar, das verlangt eine Änderung des Lastenhefts; Open PAM braucht es nicht |
| **C — Der Connector erzeugt einen Wert und behält ihn nicht (gewählt)** | Kein Geheimnis außerhalb des einen Aufrufs; kleine Ergänzung | Das Ziel muss vorhandene Konten bei der Anlage unverändert lassen; zwei Angaben und ein Vertragsfall mehr |
| D — Wert aus Auftrag und Schlüssel ableiten, damit jede Wiederholung gleich ist | Passt zu Zielen mit Idempotenzschlüssel | Ohne geheimen Schlüssel vorhersagbar; mit einem lässt sich jedes Anfangsgeheimnis später nachrechnen |
| E — Allgemeine Regel: Der Connector füllt jedes Pflichtfeld des Ziels selbst | Deckt mehr Ziele ab | Der Connector entscheidet über Inhalte, die niemand freigegeben hat; lesbare Felder gehören in den Sollzustand |

## Konsequenzen

- Positiv: Ein vergessener oder abgebrochener Folgeschritt hinterlässt ein Konto, dessen Passwort niemand kennt.
- Negativ, akzeptiert: Ein Ziel, das bei der Anlage ein vorhandenes Konto ersetzt, oder dessen Passwortregeln keine 128
  Bit zulassen, etwa höchstens acht Zeichen, scheidet aus. Dort bleibt Option A.
- Negativ, akzeptiert: `retrySafety` gilt je Connector, nicht je Klasse. Lehnt ein Ziel die Wiederholung mit anderem
  Wert ab, verliert der Connector `IDEMPOTENCY_KEY` für alle Klassen.
- Negativ, akzeptiert: Die Laufzeitumgebung kann Reste im Arbeitsspeicher nicht sicher löschen. Zugesagt ist, dass der
  Connector den Wert nach dem Aufruf nicht weiter hält.
- Folge für die Fachdomäne: Jede Anlage hinterlässt ein unbekanntes Passwort, auch die erneute nach einem Löschen im
  Ziel. Sie setzt das nutzbare Passwort nach jeder verifizierten Anlage, nicht nur nach der ersten.
- Aufwand: je ein Feld in `ConnectorClass` und `TargetBinding`, eine Prüfung im Connector, zwei Vertragsfälle. Beide
  Felder gehören in den ersten Signaturstand von `blf-provisioning-api`; später wären Connectoren neu zu übersetzen.

## Fitness Function

| Zusage | Prüfung |
|---|---|
| Erzeugung nur bei nötiger Anlage, vorhandenes Konto unverändert, Güte, kein Wert in einer Ausgabe | `PTC-CT-21` in `make contract-test` |
| Anzeige und Freigabe in der Zielbindung, fehlender Nachweis sperrt allein die Anlage | `PRV-CT-159` in `make contract-test` |

## Entwurf der Spezifikation

**SPEC-678 Nr. 2,** `ConnectorClass` erhält nach `partsGuarded` das Feld `initialSecret: Boolean`, dazu als Absatz:

> **Anfangsgeheimnis:** `initialSecret` sagt, dass das Ziel die Anlage einer Ressource dieser Klasse ohne ein Geheimnis
> ablehnt, mit dem sie sich selbst anmeldet, und dass der Connector es dafür erzeugt. Das geschieht allein in `apply`
> mit `CREATE` und allein, wenn `session.binding.initialSecretClasses` die Klasse nennt; sonst ist eine Anlage, die es
> bräuchte, `REJECTED` mit `CAPABILITY_MISSING` ohne schreibenden Zielaufruf. Der Wert steht in keinem Feld der Klasse
> und keinem Ergebnis. Für ihn gilt:
> - a) Der Connector sendet ihn allein in einem Zielaufruf, der das Objekt anlegt und den das Ziel ablehnt, wenn es
>   schon besteht, ohne daran etwas zu ändern; Prüfung und Anlage sind im Ziel ein Schritt. Ein vorheriges Lesen ersetzt
>   das nicht. Trifft die Anlage auf ein vorhandenes Objekt, ist das Ergebnis `ALREADY_PRESENT`.
> - b) Er stammt aus einem kryptografischen Zufallsgenerator, enthält mindestens 128 Bit Zufall und erfüllt die Regeln
>   des Ziels. Er ist für jeden `apply` neu und aus keiner Angabe des Auftrags, der Ressource oder der Bindung
>   abgeleitet. Lassen die Regeln des Ziels das nicht zu, gilt die Anlage als nicht nachgewiesen.
> - c) Der Connector gibt ihn an niemanden als das Ziel und hält ihn nach dem Ende des Aufrufs nicht weiter. Gibt das
>   Ziel ihn an andere weiter, etwa mit einer Benachrichtigung, unterbindet der Connector das im selben Aufruf; kann er
>   es nicht, gilt die Anlage als nicht nachgewiesen.
>
> `CREATE` einer Klasse mit `initialSecret` ist nur mit bestandenem Fall `PTC-CT-21` nachgewiesen. Die Garantie
> `IDEMPOTENCY_KEY` umfasst eine solche Anlage nur, wenn das Ziel die Wiederholung mit demselben Schlüssel und einem
> anderen Anfangsgeheimnis wie eine gleiche behandelt; sonst gilt sie für den Connector als nicht nachgewiesen. Für
> `iam` ist `initialSecret` stets falsch.

**SPEC-678 Nr. 3,** am Ende:

> Das Anfangsgeheimnis (Nr. 2) steht in keiner Tabelle, keinem Ergebnis, keiner Ausnahme, keinem Audit-Ereignis, Log,
> Trace und keiner Metrik, auch nicht aus einer Antwort des Ziels, die es wiederholt.

**SPEC-677 Nr. 3,** nach „Unterscheidet sich sein Inhalt vom ersten, ist er ein eigener Aufruf mit eigenem Schlüssel und
beginnt außer nach e) erst, wenn der Ausgang des ersten feststeht.“:

> Ein Anfangsgeheimnis (SPEC-678 Nr. 2) zählt nicht zum Inhalt.

**SPEC-675 Nr. 3,** `TargetBinding` erhält nach `unguardedClasses` das Feld `initialSecretClasses: List<Text>`, dazu:

> `initialSecretClasses` nennt aufsteigend jede Klasse der Bindung, für die der Deskriptor `initialSecret` angibt, auch
> ohne Nachweis dafür. Die Bibliothek trägt sie bei jeder Vorlage ein; eine Angabe des Aufrufers gilt nicht. Für `iam`
> ist die Liste leer.

**SPEC-675 Nr. 5 a),** der Satz zu `unguardedClasses` beginnt:

> `unguardedClasses` und `initialSecretClasses` bestimmt die Bibliothek je Vorlage neu; eine andere Liste ist […]

**SPEC-681,** `CAPABILITY_MISSING`, Auslöser ergänzt um: „Anlage mit einem Anfangsgeheimnis, das die Bindung nicht nennt
(SPEC-678 Nr. 2)“.

**SPEC-682 Nr. 1:**

| Kennung | Kriterium | Fall und Orakel |
|---|---|---|
| `PRV-CT-159` | i) | Fake-Connector mit einer Klasse mit und einer ohne `initialSecret`. Vorlage: `initialSecretClasses` nennt allein die erste, auch wenn der Aufrufer anderes angibt; die zweite Person liest sie vor der Freigabe. Neue Umsetzung, die auch die zweite angibt: Die erneute Vorlage nennt beide und gilt als anderer Inhalt. Ohne bestandenen `PTC-CT-21`: Die Freigabe gelingt; `CREATE` der ersten Klasse geht ohne Aufruf mit `CAPABILITY_MISSING` nach `QUARANTINED`, ihr `UPDATE` und `CREATE` der zweiten laufen. Fachdomäne `iam`: Liste leer |

**SPEC-682 Nr. 2:**

| Kennung | Fall | Orakel |
|---|---|---|
| `PTC-CT-21` | Klasse mit `initialSecret`; das Journal des Ziels zeichnet die Aufrufe auf, das Ziel wiederholt den Wert in Erfolgs- und Fehlerantwort. (a) Anlage ohne den Wert, unmittelbar am Ziel. (b) Zwei Anlagen verschiedener Ressourcen und eine nach Löschen wiederholte. (c) Anlage mit verlorener Antwort; der Test setzt ein eigenes Passwort; danach derselbe `CREATE` erneut, auch wenn das Lesen davor das Objekt noch nicht zeigt, und eine verspätet wirkende erste Anlage nach der zweiten. (d) `UPDATE`, `ENABLE`, `DISABLE` und Mitgliedsänderungen, soweit beschrieben. (e) Klasse fehlt in `session.binding.initialSecretClasses`. (f) Bei `IDEMPOTENCY_KEY`: Wiederholung mit demselben Schlüssel vor und nach der Wirkung der ersten. Ein Connector ohne solche Klasse führt den Fall als `notApplicable` | (a) Das Ziel lehnt ab. (b) Drei verschiedene Werte, die die Regeln des Ziels erfüllen; die Dokumentation des Connectors nennt Generator, Länge und Zeichenvorrat, daraus ergeben sich mindestens 128 Bit; keine Benachrichtigung verlässt das Ziel. (c) Das vom Test gesetzte Passwort gilt weiter, das Objekt ist unverändert, es gibt kein zweites. (d) Kein Aufruf enthält ein Anmeldegeheimnis. (e) `REJECTED` mit `CAPABILITY_MISSING`, kein schreibender Zielaufruf. (f) Kein Fehler wegen des anderen Werts, ein Objekt. In allen Fällen steht kein Wert in Ergebnis, Ausnahme, Log, Trace, Metrik oder Audit |

**Bedrohungsregister,** neue Zeile; Kennung des Sicherheitstests bei der Übernahme vergeben:

| Kennung | Klasse | Bedrohung | Maßnahme |
|---|---|---|---|
| `THR-511` | S/T/I | Das Anfangsgeheimnis eines angelegten Kontos wird bekannt oder erraten, oder eine wiederholte Anlage setzt ein inzwischen gesetztes Passwort zurück, bei DF-135; A-123 | Zufallswert je Aufruf ohne Ausgabe, Anlage ohne Wirkung auf vorhandene Objekte, Nennung in der freigegebenen Bindung (SPEC-678 Nr. 2, `PTC-CT-21`) |

## Rote Mutationen

| Mutation | Rot in |
|---|---|
| Wert ist fest, zu kurz oder aus dem Namen der Ressource abgeleitet (je eine) | `PTC-CT-21` (b) |
| Wert der ersten Anlage wird für die nächste wiederverwendet | `PTC-CT-21` (b) |
| Benachrichtigung des Ziels bleibt eingeschaltet | `PTC-CT-21` (b) |
| Anlage ersetzt ein vorhandenes Objekt, oder der Connector liest allein vorher (je eine) | `PTC-CT-21` (c) |
| Nach „besteht schon“ setzt der Connector das Passwort mit einem zweiten Aufruf | `PTC-CT-21` (c) |
| `UPDATE` oder `ENABLE` sendet einen neuen Wert (je eine) | `PTC-CT-21` (d) |
| Connector beachtet die Liste der Bindung nicht | `PTC-CT-21` (e) |
| Connector sagt `IDEMPOTENCY_KEY` zu, obwohl das Ziel den anderen Wert ablehnt | `PTC-CT-21` (f) |
| Wert steht in Ausnahme, Log oder Ergebnis, auch aus der Antwort des Ziels (je eine) | `PTC-CT-21` |
| Liste des Aufrufers wird übernommen; geänderte Liste gilt als gleicher Inhalt (je eine) | `PRV-CT-159` |
| Klasse ohne Nachweis fehlt in der Liste | `PRV-CT-159` |
| Anlage läuft ohne bestandenen `PTC-CT-21`; auch das Ändern wird abgewiesen (je eine) | `PRV-CT-159` |

## Sicht

Die Sicht ändert sich nicht: Weder Komponente noch Vertrauensgrenze kommen hinzu.

## Gesucht nach

„Passwort“, „Kennwort“, „Privileged“, „Zufall“, „128 Bit“, `CREATE`, `ALREADY_PRESENT`, `ConnectorClass`,
`unguardedClasses`, `partsGuarded`, `presenceGrants`, `DISABLED`, `IDEMPOTENCY_KEY`, „gleichen Inhalts“,
`CAPABILITY_MISSING`, `THR-`, `PTC-CT-2`, `PRV-CT-15` in Lastenheft, Spezifikation, Sicht, ADRs und Plänen. Gelesen:
`SPEC-138`, `SPEC-141`, `SPEC-319` Nr. 4 und 6, `SPEC-675` Nr. 1 bis 5, `SPEC-677` Nr. 1 bis 3, `SPEC-678`, `SPEC-681`,
`SPEC-682`, ADR-0186 und ADR-0188.

Unverändert bleiben:

- die Aussagen zum BSI-Grundschutz und zur Kryptografie, das System verarbeite keine Passwörter der Zielbenutzer: Sie
  betreffen die ausgelieferten Connectoren, und die gehören alle zu `iam`;
- `SPEC-141` Nr. 1: Er regelt die Zugangsdaten, mit denen sich das Framework am Ziel anmeldet;
- `PTC-CT-05` und `PTC-CT-15`: Sie gelten daneben auch für diese Anlage.

## Trigger für Re-Evaluierung

- Eine Fachdomäne meldet ein Ziel, das nach der Konsequenz oben ausscheidet und an dem Option A nicht trägt.
- Eine Fachdomäne meldet, dass ein anderes nicht lesbares Pflichtfeld als ein Anmeldegeheimnis die Anlage verhindert.
- Das Lastenheft lässt Felder zu, die ein Ziel nie zurückgibt.

Ort: Beobachtungs-Register unter `docs/plan/planning/observations/`.

## Geschichte

- 2026-12-23: Vorgelegt als `Proposed`, Anlass ist eine Rückfrage der externen Fachdomäne Open PAM. Das Review gemeinsam
  mit dem Entwurf der Spezifikation steht aus.

---

**Accepted-ADRs werden nicht überschrieben.** Spätere Schärfungen entstehen als neue ADR mit explizitem Verweis.
