# Zweitlesen Lastenheft 0.94.0 (Commit 7938e07a, Zweig slice-128)

**Rolle:** Zweitleser w3, gleiche Maschine, anderer Kontext. **Zählung:** 0 HIGH, 3 MEDIUM, 3 LOW, 3 INFO.
**Nicht gefahren:** `make docs-check-host` (d-check fehlt in der Wegwerfkopie).

# Zweitlesen 7938e07a (Lastenheft 0.93.0 -> 0.94.0, slice-128) — nur Befunde
Zeilen = spec/lastenheft.md auf origin/slice-128. Zählung: HIGH 0 · MEDIUM 3 · LOW 3 · INFO 3

## MEDIUM
M1 [LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) Nachweis, Z. 6192-6194, "der
Scanner wertet die Korrelationskennung ... in Audit, Telemetrie und
   Fehlermeldungen nicht als Treffer".
   Die Vorgabe (Z. 6171-6173) nennt Ereignisse, Audit, Protokoll, Telemetrie, Fehlermeldungen. Der Nachweis nennt nur
   drei davon. Derselbe Nachweis verlangt weiter "Ereignisse und Aufträge ohne Treffer" (Z. 6187) und Logs/Ereignisse
   in [LH-QA-33](../../spec/lastenheft.md#lh-qa-33--reproduzierbare-pseudonymisierungs-e2e)/-38.
   Szenario: Eine Kennung `max.mustermann:42` steht byte-gleich in einem Ereignis
([LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) erlaubt es jetzt) und im
   Protokoll. Der Scanner findet sie dort und fällt durch; die Abnahme verneint, die Zusage des Lastenhefts bejaht.
   Das ist genau die Lücke, die E-a schließen sollte. Der Wortlaut folgt dem Slice (§1 E "in Audit, Telemetrie und
   Fehlermeldungen"), der Slice selbst ist unvollständig. Rückfrage an den Operator nötig, kein Implementer-Fehler.
M2 [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen), Z. 1236-1237, "Ein
Absturz des Prozesses vor der Rücknahme lässt das beim Restore angelegte Merkmal des
   Messaging-Brokers bis zur Rückkehr bestehen."
   Das Lastenheft führt an keiner Stelle ein Merkmal des Brokers, das beim Restore angelegt wird, noch eine
   "Rücknahme" (Grep: keine Fundstelle außer Historie). "Rückkehr" verweist auf die Rückkehr zur Zustellung im Prozess,
   die der nächste Satz (Z. 1238) "nicht zugesagt" nennt. Der Satz hängt an undefinierten Begriffen und an einer
   nicht zugesagten Rückkehr.
   Szenario: Zwei Lesarten (Rückkehr = Betreiberhandlung; Rückkehr = Ende des Merkmals), die Abnahme kann den Satz
   nicht ohne Spezifikation prüfen. Decken-Regel: Das Lastenheft muss ohne die Spezifikation lesbar sein.
M3 Prüfbarkeit D, D-c, C: [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)
Akzeptanzkriterien (Z. 1247-1275) führen keinen Fall für
   (a) den ausdrücklich erklärten Verbraucher neben Messaging-Adapter (Happy: empfängt über den Broker, beeinflusst
   den Versand nicht; Negative: nicht erklärter Verbraucher lässt die Initialisierung scheitern, heute ohne Fall),
   (b) den Absturz vor der Rücknahme (Boundary), (c) das Audit-Ereignis der Rückkehr
([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) /
[LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen);
   Vorbild: [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Z. 443 "Negative
(Dauerhaftigkeit im Broker)" erfasst die Abweichung im Audit der Installation).
   Szenario: Eine Umsetzung, die den erklärten Verbraucher nie zustellt oder die Rückkehr nicht auditiert, besteht
   die Abnahme. Der Slice nennt keine Kriterien; die Freigabe deckt nur den Wortlaut. Vorschlag gehört dem Operator.

## LOW
L1 [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) Z. 902 / Glossar Z. 6332 nennt
"([LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen))" als Quelle der
Rückkehr, [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) beschreibt aber
keine
   Rückkehr als Handlung, nur "nach Beginn der Nutzung nicht zugesagt". Das Ereignis hat keinen im Lastenheft
   benannten Auslöser. Wortlaut folgt der Freigabe; Hinweis auf die Lesbarkeit.
L2 [LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen) Z. 1236: "Merkmal des
Messaging-Brokers" — "des Messaging-Brokers" steht nicht im freigegebenen
   Wortlaut ("das beim Restore angelegte Merkmal bis zur Rückkehr bestehen"). Kleine Ergänzung gegenüber der
   Entscheidung (§4: "im Wortlaut der Vorschläge"); inhaltlich eine Präzisierung, aber nicht wortgleich.
L3 [LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) f) Z. 900-905: Der Umbruch nach
dem Einfügen ist unregelmäßig ("im Prozess
([LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen)), die Abweichungen
   der Transportabsicherung, die" endet kurz, Z. 903). Wirkung: keine; ≤120 gehalten.

## INFO
I1 Zeilenlänge: Alle geänderten Fließtext-Zeilen ≤120 (maschinell geprüft, nur `+`-Zeilen des Diffs). Die Tabellenzeilen
   Glossar Z. 6332 und Historie Z. 6560 liegen darüber; ebenso schon vor dem Commit andere Tabellen-/Kopfzeilen
   (Z. 110-114, 6323-6327), also vorbestehend. `make docs-check-host` konnte hier nicht laufen (d-check fehlt am
   Rechner: environment-check meldet UMFELD-BEFUND); d-check-Regeln (Links, ids mit link-policy always) nicht
   maschinell bestätigt. Manuell: kein neues `LH-*` ohne Link nötig (neue Nennungen stehen im Fließtext ohne
   Kennungs-Neueinführung, Z. 902
"([LH-FA-10](../../spec/lastenheft.md#lh-fa-10--vollwertiger-betrieb-im-modularen-monolithen))" ist Klartext-Kennung
ohne Link und fällt unter die Regel `link-policy:
   always`; Vorbild Z. 6332 ebenfalls unverlinkt, im selben Absatz also gleiche Form wie Bestand — vom Gate
   prüfen lassen).
I2 Decken-Regel: kein ADR-, Slice-, Wellen-, SPEC-, ARC- oder Hash-Verweis im Diff (geprüft). "Span-Attribut
   `correlation_id`" (Z. 893, 6172) ist ein Feldname der Spezifikations-Ebene (Tracing-Felder) im Lastenheft; der
   Wortlaut stammt aus der Freigabe, die Ebenen-Frage bleibt dem Operator.
I3 Version/Historie: Kopf 0.94.0 und Datum 2026-12-03 stimmen mit Historienzeile (Z. 6560) und Slice-§4 überein;
   Zeile hat die vier Spalten der Tabelle ("—" in der Verweis-Spalte), nennt nur LH-* und "Glossar".
   Zusage-Abgleich Slice §1: C (Wortlaut f) + Glossar), D1 (Satz wortgleich) und E-a
([LH-FA-06](../../spec/lastenheft.md#lh-fa-06--governance-autorisierung-und-audit) e),
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten)
   Vorgabe, [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse),
[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) Nachweis) sind vollständig
umgesetzt; nichts Zusätzliches außer L2 und der
   Umbruch-Neuformatierung in [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)/-06
e)/[LH-RB-12](../../spec/lastenheft.md#lh-rb-12--datenschutz-personenbezogene-daten) (Reflow, Inhalt gleich).
   [LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) Z. 377-379 und
[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) Z. 1141-1146
widersprechen sich nicht
([LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) "nicht zugesagt"
bleibt
   verträglich mit der Ausnahme). Negative-Scanner-Kriterien von
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse) betreffen die Ausnahme nicht
   ausdrücklich (kein Widerspruch, aber ohne Fall für die Ausnahme:
[LH-FA-08](../../spec/lastenheft.md#lh-fa-08--integrationsschnittstellen-und-vertragsversionierung) Boundary Z. 1157
prüft nur Form,
   nicht das Auftreten in Ereignis/Audit/Löschen).
