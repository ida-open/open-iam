# Validierungsbeleg zu slice-736

**Urteil am 29.12.2026** — Der fachliche Bedarf aus
[LH-FA-04](../../spec/lastenheft.md#lh-fa-04--ereignisse-und-deklarative-prozesse)
und [LH-FA-14](../../spec/lastenheft.md#lh-fa-14--integrität-und-freigabe-deklarativer-regelpakete) ist im
geprüften Umfang erfüllt. Die Validierung ist anwendbar, weil Anwendungsentwickler und Regelautoren Folgeprozesse
nun über eigene Ereignisse verbinden können.

**Grundlage** — Lieferbaum `2df5904fc`, Lastenheft, Anwenderanleitungen in `docs/user/komposition.md` und
`docs/user/regelpakete.md`, beobachtbare Fallausgänge aus `ProzessEreignisDurchstichTest` und `ProcessEmitEventTest`
sowie die [Nachverifikation](2026-12-29-slice-736-nachverifikation.md).

## Bedarf und Ergebnis

- Eine Anwendung deklariert vor der Initialisierung einen Meldungstyp. Ein Regelautor kann daran sowohl einen
  Ablauf für Identitäten als auch einen allgemeinen Ablauf knüpfen. Bei der Meldung zu einer Identität starten beide
  am selben Objekt. Die Definition für Organisationseinheiten und der zweite Mandant bleiben unberührt. Scheitert das
  Senden beim Festschreiben, entstehen keine Folgeinstanzen. Nach erfolgreicher Wiederholung und erneuter Zustellung
  gibt es je passender Definition eine Instanz. Ein weiteres eigenständiges Ereignis darf erneut auslösen. Am
  Brokereingang zählt der Entstehungszeitpunkt ab dem Wirkbeginn einschließlich.
- Wer ein zweites Paket freigibt, kann eine ungewollte endlose Folge von Starts erkennen und korrigieren. Beim
  Rückweg zum ursprünglichen Ereignis nennt `PROCESS_DEFINITION_INVALID` das Feld des Sendeschritts. Die Ablehnung
  ist im Audit sichtbar, der bisherige Stand bleibt aktiv. Das gilt auch bei offenem Rückfilter. Eine Selbstschleife
  scheitert bereits bei der Übergabe. Verschiedene feste Objekttypen und getrennte Mandanten bleiben unabhängig
  nutzbar. Bei gleichzeitiger Aktivierung beider Richtungen wird nur eine wirksam.

## Hinweis zur Anleitung

In „Beginn durch ein deklariertes Ereignis“ in `docs/user/regelpakete.md` sollte die Anleitung zwei
Fehlerzeitpunkte unterscheiden. Bei einem deklarierten Auslöser brauchen `EVALUATE_RULE` und Zugriffe auf
`resource` eine feste `typeId`. Fehlt sie, scheitert schon die Paketübergabe mit `PROCESS_DEFINITION_INVALID`
(SPEC-462 Nr. 2 b). Liest ein zugelassener Schritt ein inzwischen gelöschtes Objekt, scheitert dieser Schritt mit
`EVALUATION_ERROR`. Dieser redaktionelle Hinweis ändert das fachliche Urteil nicht.

**Grenze** — Der Beleg stützt sich auf die dokumentierten Anforderungen und ausgeführten Fälle. Es gab keine
gesonderte Kundenabnahme und keinen eigenen Build oder Testlauf. Die vollständigen E2E-Belege und §7 bleiben gemäß
Nachverifikation beim Planner. Rückkopplungen durch Datenänderungen, Activities oder externe Verbraucher liegen
außerhalb der zugesagten Kreisprüfung.
