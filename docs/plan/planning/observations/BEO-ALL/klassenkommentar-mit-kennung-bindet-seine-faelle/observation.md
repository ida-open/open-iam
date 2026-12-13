# Ein Klassenkommentar nannte eine Kennung; nach seiner Kürzung trägt kein Fall sie

**Sub-Area:** `*`

Ein Klassen-KDoc nennt eine Kennung für die Fälle der Klasse. Beim Umformen in die Tag-Form entfällt sie aus dem
Kommentar, und ein Fall, der sie trug, steht weder mit Tag noch mit Ausnahme da: Der Plan schließt „Fälle ohne Kennung
im Kommentar“ aus und liest dabei nur den Kommentar am Fall. Das Review führt ihn als Fall ohne Tag, den ein Satz
trägt (INFO), die Verifikation als DoD-Zusage ohne Träger. Nahe bei `BEO-ALL/zusage-ohne-prueffall`.
