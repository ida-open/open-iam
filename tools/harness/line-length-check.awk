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
# Grenze: Container verfolgt das Programm ueber Zitat-Marker am Zeilenanfang und einen Stapel der
# Inhaltsspalten von Listenpunkten. Ein Zitat hinter einem Listenmarker liest es nicht als Zitat;
# HTML-Bloecke erkennt es nicht, ihre Zeilen zaehlen als Prosa.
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

function merkmale() {
	kern = inhalt
	sub(/^[ \t]+/, "", kern)
	atx = kern ~ /^#{1,6}([ \t]|$)/
	hr = kern ~ /^((\*[ \t]*){3,}|(-[ \t]*){3,}|(_[ \t]*){3,})$/
	unterstrich = kern ~ /^(=+|-+)[ \t]*$/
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
}

FNR == 1 {
	zuruecksetzen()
	datei = FILENAME
}

{
	zeile = $0
	sub(/\r$/, "", zeile)
	n = zeichen(zeile)
	lang = n > max && zeile !~ /^[ \t]*\|/ && zeile !~ element

	inhalt = zeile
	q = 0
	while (match(inhalt, /^ ? ? ?>/)) {
		inhalt = substr(inhalt, RLENGTH + 1)
		sub(/^ /, "", inhalt)
		q++
	}
	leer = inhalt ~ /^[ \t]*$/
	ein = einzug(inhalt)
	merkmale()
}

# Umzaeunter Code-Block: endet an einer Zaunzeile desselben Zeichens, mindestens so lang wie die
# oeffnende, oder mit seinem Container.
zaun != "" {
	if (q >= zaunq && (leer || ein >= zaunbasis)) {
		if (ein - zaunbasis <= 3 && kern ~ /^(```+|~~~+)[ \t]*$/) {
			z = kern
			gsub(/[ \t]/, "", z)
			if (substr(z, 1, 1) == substr(zaun, 1, 1) && length(z) >= length(zaun)) zaun = ""
		}
		next
	}
	zaun = ""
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
	absatzq = q
	absatztiefe = tiefe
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
	absatzq = q
	absatztiefe = tiefe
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
	# Container dieser Zeile, wenn sie keine faule Fortsetzung ist.
	t2 = tiefe
	while (t2 > 0 && (ein < stk[t2] || q < stkq[t2])) t2--
	basis = t2 > 0 ? stk[t2] : 0
	rel = ein - basis

	if (absatz == 1) {
		if (q == absatzq && t2 == absatztiefe && rel <= 3 && unterstrich) {
			verwerfen()
			absatz = 0
			next
		}
		unterbricht = q > absatzq || zeile ~ /^[ \t]*\|/
		if (rel <= 3) {
			unterbricht = unterbricht || atx || zaunauf || hr
			if (marker && (t2 < absatztiefe || (meins && !mleer))) unterbricht = 1
		}
		if (!unterbricht) {
			if (lang) vormerken(FNR, n)
			next
		}
		ausgeben()
		absatz = 0
	} else if (absatz == 2) {
		weiter = (absatzart == "code") ? rel >= 4 : kern ~ /^\|/
		tiefe = t2
		if (weiter) {
			if (lang) melden(FNR, n)
			next
		}
		absatz = 0
	}
	tiefe = t2

	# Listenmarker abnehmen; jeder legt die Inhaltsspalte seines Punkts auf den Stapel.
	while (rel <= 3 && marker) {
		sp = einzug(mrest)
		spalte = ein + length(mtext) + ((mleer || sp >= 5) ? 1 : sp)
		tiefe++
		stk[tiefe] = spalte
		stkq[tiefe] = q
		if (mleer) next
		if (sp >= 5) {
			inhalt = substr(mrest, 2)
			rel = sp - 1
		} else {
			inhalt = mrest
			sub(/^[ \t]+/, "", inhalt)
			rel = 0
		}
		ein = spalte + rel
		basis = spalte
		merkmale()
	}

	if (rel >= 4) {
		absatz = 2
		absatzart = "code"
		if (lang) melden(FNR, n)
		next
	}
	if (atx) next
	if (zaunauf) {
		zaun = zaunlauf
		zaunq = q
		zaunbasis = basis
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
	absatzq = q
	absatztiefe = tiefe
	if (lang) vormerken(FNR, n)
}

END {
	ausgeben()
	print "__ENDE__ " befunde
	exit (befunde > 0) ? 1 : 0
}
