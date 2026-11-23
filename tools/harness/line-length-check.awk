# line-length-check.awk — meldet Prosazeilen ueber max Zeichen in Markdown-Dateien.
#
# Aufruf nur ueber tools/harness/line-length-check.sh; der Wrapper setzt LC_ALL=C, die Schwelle
# und den Pruefbereich.
#
# Rang-Zeiger: Zaehlregel und Ausnahmen legt SPEC-286 fest (spec/spezifikation.md, Abschnitt 7,
# Anm. 2); dieses Programm setzt sie um und fuehrt keine eigene Liste. Umzaeunter Code-Block,
# Ueberschrift und Link-Referenzdefinition liest es als die Bloecke, die ein CommonMark-Parser
# daraus bildet; Tabellenzeile und Ein-Element-Zeile prueft es am Wortlaut von SPEC-286.
#
# Zusage zur Zaehlung: gezaehlt wird byteweise unter LC_ALL=C; die Folgebytes eines UTF-8-Zeichens
# (0x80-0xBF) fallen vor der Laengenmessung weg, ein abschliessendes CR zaehlt nicht mit.
# Voraussetzung ist UTF-8-Text.
#
# Zusage zu den Containern: Zitate und Listenpunkte stehen auf einem Stapel, in beliebiger
# Schachtelung; je Zeile gelten die Container, deren Marker bzw. Einrueckung sie traegt, und eine
# faule Fortsetzung laesst den Stapel stehen. HTML-Bloecke (Arten 1 bis 7 nach CommonMark) liest
# es als Block: ihre Zeilen zaehlen als Prosa, und ein Zaun, eine Ueberschrift oder eine
# Definition darin ist keiner.
#
# Grenze: Einrueckung zaehlt es mit Tabulatorstopps im Abstand 4 ab dem Rest der Zeile nach den
# Containern, nicht ab dem Zeilenanfang.
#
# Ausgabe: je Befund "datei:zeile: laenge Zeichen (hoechstens max)"; mit probe=1 nur die
# Zeilennummer, in Zeilenfolge. Die letzte Zeile ist immer "__ENDE__ <anzahl>": fehlt sie, ist
# der Lauf nicht bis zum Ende gekommen. Exit 1 bei mindestens einem Befund, sonst 0.
#
# Zusage zur Reihenfolge: Eine Zeile, die erst ein spaeterer Block als Ueberschrift oder
# Definition ausweist (Setext-Unterstreichung, Titel auf der Folgezeile), steht bis dahin
# vorgemerkt; ausgeben() meldet Vorgemerktes, bevor eine spaetere Zeile gemeldet wird.

function zeichen(s) {
	gsub(/[\200-\277]/, "", s)
	return length(s)
}

function einzug(s,    i, c, n) {
	n = 0
	for (i = 1; i <= length(s); i++) {
		c = substr(s, i, 1)
		if (c == " ") n++
		else if (c == "\t") n += 4 - n % 4
		else break
	}
	return n
}

# s ohne die ersten k Spalten Einrueckung.
function abschneiden(s, k,    i, c, n) {
	n = 0
	for (i = 1; i <= length(s) && n < k; i++) {
		c = substr(s, i, 1)
		if (c == " ") n++
		else if (c == "\t") n += 4 - n % 4
		else break
	}
	return substr(s, i)
}

function melden(nr, n) {
	befunde++
	if (probe == 1) print nr
	else printf "%s:%d: %d Zeichen (hoechstens %d)\n", datei, nr, n, max
}

function vormerken(nr, n) {
	vz++
	vnr[vz] = nr
	vn[vz] = n
}

function verwerfen() {
	vz = 0
}

function ausgeben(    i) {
	for (i = 1; i <= vz; i++) melden(vnr[i], vn[i])
	vz = 0
}

# Art des offenen Titels am Anfang von s: 1 ", 2 ', 3 (, sonst 0.
function titel_offen(s) {
	if (s ~ ("^" offen1 "$")) return 1
	if (s ~ ("^" offen2 "$")) return 2
	if (s ~ ("^" offen3 "$")) return 3
	return 0
}

# Art des HTML-Blocks, den s (ohne Einrueckung) beginnt, nach CommonMark: 1 bis 7, sonst 0.
function html_art(s,    k) {
	if (s !~ /^</) return 0
	k = tolower(s)
	if (k ~ /^<(pre|script|style|textarea)([ \t>]|$)/) return 1
	if (k ~ /^<!--/) return 2
	if (k ~ /^<\?/) return 3
	if (k ~ /^<![a-z]/) return 4
	if (s ~ /^<!\[CDATA\[/) return 5
	if (k ~ ("^</?(" blockname ")([ \t]|/?>|$)")) return 6
	if (k ~ ("^(" offentag "|" schlusstag ")[ \t]*$")) return 7
	return 0
}

function merkmale() {
	kern = inhalt
	sub(/^[ \t]+/, "", kern)
	atx = kern ~ /^#{1,6}([ \t]|$)/
	hr = kern ~ /^((\*[ \t]*){3,}|(-[ \t]*){3,}|(_[ \t]*){3,})$/
	unterstrich = kern ~ /^(=+|-+)[ \t]*$/
	zitat = kern ~ /^>/
	html = html_art(kern)
	zaunauf = 0
	if (match(kern, /^(```+|~~~+)/)) {
		zaunlauf = substr(kern, 1, RLENGTH)
		zaunauf = !(substr(zaunlauf, 1, 1) == "`" && index(substr(kern, RLENGTH + 1), "`") > 0)
	}
	marker = 0
	if (!hr && match(kern, /^([-+*]|[0-9]{1,9}[.)])([ \t]|$)/)) {
		marker = 1
		mtext = substr(kern, 1, RLENGTH)
		sub(/[ \t]$/, "", mtext)
		mrest = substr(kern, length(mtext) + 1)
		mleer = mrest ~ /^[ \t]*$/
		meins = mtext ~ /^[-+*]$/ || mtext ~ /^0*1[.)]$/
	}
}

function zuruecksetzen() {
	ausgeben()
	zaun = ""
	block = 0
	absatz = 0
	def = 0
	tiefe = 0
}

BEGIN {
	if (max == "") max = 120
	befunde = 0
	vor = "^[ \t]*[([{\"'*_]*"
	nach = "[])}.,;:!?\"'*_]*[ \t]*$"
	code1 = "`[^`]+`"
	code2 = "``([^`]|`[^`])+``"
	link = "!?\\[[^]]*\\]\\([^ \t()]+\\)"
	autolink = "<https?://[^ \t<>]+>"
	url = "https?://[^ \t]+"
	element = vor "(" code1 "|" code2 "|" link "|" autolink "|" url ")" nach

	marke = "\\[([^]\\[\\\\]|\\\\.)*[^] \t\\[\\\\]([^]\\[\\\\]|\\\\.)*\\]:"
	ziel = "(<[^<>]*>|[^ \t<][^ \t]*)"
	titel = "(\"([^\"\\\\]|\\\\.)*\"|'([^'\\\\]|\\\\.)*'|\\(([^()\\\\]|\\\\.)*\\))"
	offen1 = "\"([^\"\\\\]|\\\\.)*"
	offen2 = "'([^'\\\\]|\\\\.)*"
	offen3 = "\\(([^()\\\\]|\\\\.)*"
	schluss[1] = "^([^\"\\\\]|\\\\.)*\"[ \t]*$"
	schluss[2] = "^([^'\\\\]|\\\\.)*'[ \t]*$"
	schluss[3] = "^([^()\\\\]|\\\\.)*\\)[ \t]*$"
	bruch[1] = "^([^\"\\\\]|\\\\.)*\""
	bruch[2] = "^([^'\\\\]|\\\\.)*'"
	bruch[3] = "^([^()\\\\]|\\\\.)*[()]"

	blockname = "address|article|aside|base|basefont|blockquote|body|caption|center|col|colgroup|dd|" \
		"details|dialog|dir|div|dl|dt|fieldset|figcaption|figure|footer|form|frame|frameset|" \
		"h1|h2|h3|h4|h5|h6|head|header|hr|html|iframe|legend|li|link|main|menu|menuitem|nav|" \
		"noframes|ol|optgroup|option|p|param|search|section|summary|table|tbody|td|tfoot|th|" \
		"thead|title|tr|track|ul"
	attribut = "[ \t]+[a-z_:][a-z0-9_.:-]*([ \t]*=[ \t]*([^ \t\"'=<>`]+|'[^']*'|\"[^\"]*\"))?"
	offentag = "<[a-z][a-z0-9-]*(" attribut ")*[ \t]*/?>"
	schlusstag = "</[a-z][a-z0-9-]*[ \t]*>"
	blockende[1] = "</(pre|script|style|textarea)>"
	blockende[2] = "-->"
	blockende[3] = "\\?>"
	blockende[4] = ">"
	blockende[5] = "\\]\\]>"
}

FNR == 1 {
	zuruecksetzen()
	datei = FILENAME
}

# Container der Zeile: m ist die Zahl der offenen Container, die die Zeile fortsetzt; inhalt ist
# der Rest der Zeile dahinter, ein dessen Einrueckung.
{
	zeile = $0
	sub(/\r$/, "", zeile)
	n = zeichen(zeile)
	lang = n > max && zeile !~ /^[ \t]*\|/ && zeile !~ element

	inhalt = zeile
	off = 0
	for (m = 0; m < tiefe; m++) {
		if (art[m + 1] == "q") {
			if (!match(inhalt, /^ ? ? ?>/)) break
			inhalt = substr(inhalt, RLENGTH + 1)
			sub(/^ /, "", inhalt)
			off = 0
		} else {
			if (inhalt !~ /^[ \t]*$/) {
				if (off + einzug(inhalt) < spalte[m + 1]) break
				inhalt = abschneiden(inhalt, spalte[m + 1] - off)
			}
			off = spalte[m + 1]
		}
	}
	leer = inhalt ~ /^[ \t]*$/
	ein = einzug(inhalt)
	merkmale()
}

# Umzaeunter Code-Block: endet an einer Zaunzeile desselben Zeichens, mindestens so lang wie die
# oeffnende, oder mit seinem Container.
zaun != "" {
	if (m >= tiefe) {
		if (ein <= 3 && kern ~ /^(```+|~~~+)[ \t]*$/) {
			z = kern
			gsub(/[ \t]/, "", z)
			if (substr(z, 1, 1) == substr(zaun, 1, 1) && length(z) >= length(zaun)) zaun = ""
		}
		next
	}
	zaun = ""
}

# HTML-Block: die Arten 1 bis 5 enden an der Zeile mit ihrer Endmarke, 6 und 7 vor einer
# Leerzeile; jeder endet mit seinem Container.
block != 0 {
	if (m >= tiefe && !(block >= 6 && leer)) {
		if (lang) melden(FNR, n)
		if (block <= 5 && tolower(inhalt) ~ blockende[block]) block = 0
		next
	}
	block = 0
}

# Link-Referenzdefinition ueber mehrere Zeilen: 1 Ziel erwartet, 2 Titel moeglich, 3 Titel offen.
def == 3 {
	if (leer) {
		ausgeben()
		def = 0
		absatz = 0
		next
	}
	if (inhalt ~ schluss[deftyp]) {
		verwerfen()
		def = 0
		next
	}
	if (inhalt !~ bruch[deftyp]) {
		if (lang) vormerken(FNR, n)
		next
	}
	def = 0
	absatz = 1
}

def == 1 {
	def = 0
	if (leer) {
		ausgeben()
		absatz = 0
		next
	}
	if (inhalt ~ ("^[ \t]*" ziel "[ \t]*$")) {
		verwerfen()
		def = 2
		next
	}
	if (inhalt ~ ("^[ \t]*" ziel "[ \t]+" titel "[ \t]*$")) {
		verwerfen()
		next
	}
	if (match(inhalt, ("^[ \t]*" ziel "[ \t]+")) && (t = titel_offen(substr(inhalt, RLENGTH + 1)))) {
		def = 3
		deftyp = t
		if (lang) vormerken(FNR, n)
		next
	}
	absatz = 1
}

def == 2 {
	def = 0
	if (inhalt ~ ("^[ \t]*" titel "[ \t]*$")) next
	if ((t = titel_offen(kern))) {
		def = 3
		deftyp = t
		if (lang) vormerken(FNR, n)
		next
	}
}

leer {
	ausgeben()
	absatz = 0
	next
}

{
	if (absatz == 1) {
		# Ein Absatz steht im innersten Container; voll heisst, die Zeile setzt alle fort.
		voll = m == tiefe
		if (voll && ein <= 3 && unterstrich) {
			verwerfen()
			absatz = 0
			next
		}
		unterbricht = zeile ~ /^[ \t]*\|/
		if (ein <= 3) {
			unterbricht = unterbricht || zitat || atx || zaunauf || hr || (html && (html <= 6 || !voll))
			if (marker && (!voll || (meins && !mleer))) unterbricht = 1
		}
		if (!unterbricht) {
			# Fortsetzung, auch faul: der Stapel bleibt stehen.
			if (lang) vormerken(FNR, n)
			next
		}
		ausgeben()
		absatz = 0
	} else if (absatz == 2) {
		weiter = (absatzart == "code") ? ein >= 4 : kern ~ /^\|/
		tiefe = m
		if (weiter) {
			if (lang) melden(FNR, n)
			next
		}
		absatz = 0
	}
	tiefe = m

	# Neue Container abnehmen, Zitat-Marker und Listenmarker in beliebiger Folge; ein Listenpunkt
	# legt seine Inhaltsspalte ab dem Inhalt des umgebenden Zitats auf den Stapel.
	while (ein <= 3 && (zitat || marker)) {
		tiefe++
		if (zitat) {
			art[tiefe] = "q"
			inhalt = substr(kern, 2)
			sub(/^ /, "", inhalt)
			off = 0
		} else {
			sp = einzug(mrest)
			art[tiefe] = "l"
			spalte[tiefe] = off + ein + length(mtext) + ((mleer || sp >= 5) ? 1 : sp)
			if (sp >= 5) inhalt = substr(mrest, 2)
			else {
				inhalt = mrest
				sub(/^[ \t]+/, "", inhalt)
			}
			off = spalte[tiefe]
		}
		leer = inhalt ~ /^[ \t]*$/
		ein = einzug(inhalt)
		merkmale()
	}
	if (leer) next

	if (ein >= 4) {
		absatz = 2
		absatzart = "code"
		if (lang) melden(FNR, n)
		next
	}
	if (atx) next
	if (zaunauf) {
		zaun = zaunlauf
		next
	}
	if (html) {
		block = html
		if (lang) melden(FNR, n)
		if (block <= 5 && tolower(inhalt) ~ blockende[block]) block = 0
		next
	}
	if (hr) {
		if (lang) melden(FNR, n)
		next
	}
	if (kern ~ /^\|/) {
		absatz = 2
		absatzart = "tabelle"
		if (lang) melden(FNR, n)
		next
	}
	if (match(kern, ("^" marke))) {
		r = substr(kern, RLENGTH + 1)
		if (r ~ /^[ \t]*$/) {
			def = 1
			if (lang) vormerken(FNR, n)
			next
		}
		if (r ~ ("^[ \t]*" ziel "[ \t]*$")) {
			def = 2
			next
		}
		if (r ~ ("^[ \t]*" ziel "[ \t]+" titel "[ \t]*$")) next
		if (match(r, ("^[ \t]*" ziel "[ \t]+")) && (t = titel_offen(substr(r, RLENGTH + 1)))) {
			def = 3
			deftyp = t
			if (lang) vormerken(FNR, n)
			next
		}
	}
	absatz = 1
	if (lang) vormerken(FNR, n)
}

END {
	ausgeben()
	print "__ENDE__ " befunde
	exit (befunde > 0) ? 1 : 0
}
