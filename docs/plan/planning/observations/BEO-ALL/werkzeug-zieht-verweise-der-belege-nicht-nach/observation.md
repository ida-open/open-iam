# Ein Werkzeug des Lifecycles zieht Verweise aus den Belegen nicht nach

**Sub-Area:** `*`

`make slice-mv` und `make archive-welle` bewegen eine Slice-Datei und ziehen die Verweise im Planning-Baum nach, nicht
die unter `docs/plan/adr/belege/`. Ein Messbericht dort zeigt danach auf eine Adresse, die es nicht mehr gibt, oder
auf einen Umzugs-Stub; der Nachzug geschieht von Hand.
