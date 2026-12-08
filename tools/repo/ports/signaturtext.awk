# Die Markierung verwendet # für Literalbytes und trägt dieselben Positionen wie der normalisierte Text.
function fail(message) {
    print "port-signaturen: " source ":" lineNumber ": " message > "/dev/stderr"
    exit 2
}

function put(c, token) {
    if (space && length(text)) {
        text = text " "
        marks = marks " "
    }
    space = 0
    text = text c
    marks = marks token
}

function bracket(c,    opening) {
    if (index("([{", c)) {
        stack = stack c
        if (c == "(") round++
        if (c == "[") square++
    } else if (index(")]}", c)) {
        opening = substr("([{", index(")]}", c), 1)
        if (substr(stack, length(stack)) != opening) fail("unausgewogene Klammer " c)
        stack = substr(stack, 1, length(stack) - 1)
        if (c == ")") round--
        if (c == "]") square--
    }
}

function literalMarks(count,    tags) {
    while (count-- > 0) tags = tags "#"
    return tags
}

# Die Klammern innerhalb von Zeichen und Kommentaren zählen auch in einer Template-Einfügung nicht.
function template(c, following) {
    if (c == "\"") fail("Anführungszeichen in einer Template-Einfügung")
    if (templateLine) return 1
    if (templateBlock) {
        if (following == "/*") { templateBlock++; return 2 }
        if (following == "*/") { templateBlock--; return 2 }
    } else if (templateEscape) templateEscape = 0
    else if (templateChar && c == "\\") templateEscape = 1
    else if (c == "'") templateChar = !templateChar
    else if (!templateChar) {
        if (following == "/*") { templateBlock = 1; return 2 }
        if (following == "//") { templateLine = 1; return 2 }
        if (c == "{") interpolation++
        if (c == "}") interpolation--
    }
    return 1
}

function literal(c, following, three, tail,    used) {
    if (interpolation) {
        used = template(c, following)
        put(substr(following, 1, used), literalMarks(used))
        return used
    } else if (escaped) {
        escaped = 0
    } else if (mode != "raw" && c == "\\") {
        escaped = 1
    } else if (mode != "char" && following == "${") {
        interpolation = 1
        put(following, "##")
        return 2
    } else if (mode == "raw" && three == "\"\"\"") {
        match(tail, /^"+/)
        put(substr(tail, 1, RLENGTH), literalMarks(RLENGTH))
        mode = ""
        return RLENGTH
    } else if ((mode == "string" && c == "\"") || (mode == "char" && c == "'")) {
        mode = ""
    }
    put(c, "#")
    return 1
}

function scan(line,    i, c, two, three) {
    text = marks = ""
    space = templateLine = 0
    sub(/\r$/, "", line)
    for (i = 1; i <= length(line);) {
        c = substr(line, i, 1)
        two = substr(line, i, 2)
        three = substr(line, i, 3)
        if (comment) {
            if (two == "/*") { comment++; i += 2 }
            else if (two == "*/") { comment--; i += 2 }
            else i++
        } else if (mode != "") {
            i += literal(c, two, three, substr(line, i))
        } else if (two == "//") {
            break
        } else if (two == "/*") {
            comment = 1
            space = 1
            i += 2
        } else if (three == "\"\"\"") {
            mode = "raw"
            put(three, "###")
            i += 3
        } else {
            if (c == "\"" || c == "'") {
                mode = c == "\"" ? "string" : "char"
                put(c, "#")
            } else if (c ~ /[[:space:]]/) {
                space = 1
            } else {
                bracket(c)
                put(c, c)
            }
            i++
        }
    }
    if ((mode == "string" && !interpolation) || mode == "char") fail("nicht abgeschlossenes Literal")
}

function annotationEnd(code,    depth, i, c, opening, closing) {
    if (substr(code, 1, 2) == "@[") i = 2
    else if (match(code, /^@[[:alnum:]_.:]+/)) i = RLENGTH + 1
    else return 0
    while (substr(code, i, 1) == " ") i++
    opening = substr(code, i, 1)
    if (opening != "(" && opening != "[") return i - 1
    closing = opening == "(" ? ")" : "]"
    for (; i <= length(code); i++) {
        c = substr(code, i, 1)
        if (c == opening) depth++
        if (c == closing && --depth == 0) return i
    }
    return 0
}

function afterAnnotations(code,    i, count) {
    i = 1
    while ((count = annotationEnd(substr(code, i))) > 0) {
        i += count
        while (substr(code, i, 1) == " ") i++
    }
    return i
}

# Ab der ersten äußeren Blockklammer unterdrückt der Filter Inhalt bis zur passenden schließenden Klammer.
function blockEnd(code,    i, c) {
    for (i = 1; i <= length(code); i++) {
        c = substr(code, i, 1)
        if (c == "{") hiddenBlock++
        if (c == "}" && --hiddenBlock == 0) return i
    }
    return length(code)
}

function blockStart(code, start, privateEntry,    i, c, depth, equals) {
    for (i = start; i <= length(code); i++) {
        c = substr(code, i, 1)
        if (c == "(" || c == "[") depth++
        else if (c == ")" || c == "]") depth--
        else if (depth == 0 && c == "=") equals = 1
        else if (depth == 0 && c == "{") return (!equals || privateEntry) ? i : -1
        else if (depth == 0 && c == "}") return -1
    }
    return equals ? -1 : 0
}

function emit(value, code,    i, head, modifiers, hidden, strip, start, stop, rest, result) {
    if (hiddenBlock) {
        i = blockEnd(code)
        value = substr(value, i + 1)
        code = substr(code, i + 1)
        sub(/^ +/, "", value)
        sub(/^ +/, "", code)
        if (!length(value)) return
    }
    if (pendingCode != "") {
        if (substr(code, 1, 1) == "{") {
            value = pendingText "\n" value
            code = pendingCode " " code
        } else if (!pendingHidden) print pendingText
        pendingText = pendingCode = ""
    }
    i = afterAnnotations(code)
    head = substr(code, i)
    sub(/[({=:].*$/, "", head)
    modifiers = ""
    while (match(head, /^(public|protected|private|internal|final|open|abstract|sealed|data|value|annotation|expect|actual|override|inline|noinline|crossinline|tailrec|operator|infix|external|suspend|lateinit|const|companion) +/)) {
        modifiers = modifiers substr(head, 1, RLENGTH)
        head = substr(head, RLENGTH + 1)
    }
    hidden = modifiers ~ /(^| )(private|internal) /
    if (match(head, /^(class|interface|object|enum|fun +interface)( |$)/)) strip = 0
    else strip = head ~ /^(fun|init|get|set|constructor)( |$)/
    if (!(hidden || strip)) {
        print value
        return
    }
    start = blockStart(code, i, hidden)
    if (start == 0) {
        pendingText = value
        pendingCode = code
        pendingHidden = hidden
        return
    }
    if (start < 0) {
        if (!hidden) print value
        return
    }
    stop = start + blockEnd(substr(code, start)) - 1
    if (hidden) {
        rest = substr(value, stop + 1)
        sub(/^ +/, "", rest)
        if (length(rest)) print rest
    } else {
        result = substr(value, 1, start - 1) "{}" substr(value, stop + 1)
        print result
    }
}

function readSource(file,    status, line, joined, joinedMarks, separator, literalBefore) {
    source = file
    lineNumber = hiddenBlock = round = square = comment = interpolation = escaped = templateEscape = templateChar = templateBlock = 0
    stack = mode = pendingText = pendingCode = ""
    print "datei " file
    while ((status = (getline line < file)) > 0) {
        lineNumber++
        literalBefore = mode != ""
        scan(line)
        if (!length(text) && !literalBefore) continue
        joined = separator != "" ? joined separator text : text
        joinedMarks = separator != "" ? joinedMarks separator marks : marks
        if (mode != "") separator = "\n"
        else if (round || square || joinedMarks ~ /=$/ ||
            (length(joinedMarks) && afterAnnotations(joinedMarks) > length(joinedMarks))) separator = " "
        else {
            separator = ""
            emit(joined, joinedMarks)
        }
    }
    if (status < 0) fail("Quelle nicht lesbar")
    close(file)
    if (comment || mode != "" || length(stack)) fail("Quelle enthält einen nicht abgeschlossenen Bereich")
    if (separator != "") emit(joined, joinedMarks)
    if (pendingCode != "" && !pendingHidden) print pendingText
}

BEGIN { print "format 1" }
/^modul / { print; next }
{ readSource($0) }
