**Stand:** offen

**Wirkung seit slice-701:** Der Nachweis hält auch den geprüften Inhalt als git-Tree. Der Push-Hook nimmt ihn statt des
gestempelten HEAD als Basis des Doku-Wegs; der Fall aus slice-082 wird damit abgewiesen (S11 in `make pre-push-probe`).
Offen bleibt der Fall aus slice-576: Schreibt oder verwirft jemand nach dem Lauf eine Datei, passt der Hash nicht mehr.
