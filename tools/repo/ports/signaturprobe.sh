# Die Selbstprobe verwendet dieselbe Ableitung und dieselben Ausgänge wie das Gate (SPEC-532 Nr. 8).
pruefbaum() {
    local vorher=$1
    rm -rf -- "$probe"
    cp -R "$vorher" "$probe"
}

ersetzen() {
    local datei=$1 muster=$2
    sed "$muster" "$probe/$datei" > "$tmp/geaendert"
    mv "$tmp/geaendert" "$probe/$datei"
}

orakel() {
    local kennung=$1 erwartet=$2 gesehen=0
    shift 2
    ("$@") > "$tmp/beobachtung" 2>&1 || gesehen=$?
    if [[ $gesehen != "$erwartet" ]]; then
        cat "$tmp/beobachtung" >&2
        die "$kennung erwartet Exit $erwartet, beobachtet $gesehen"
    fi
}

selbstprobe() {
    local grund=$tmp/grund probe=$tmp/probe art
    local blf=blf/ports/blf-api/src/main/kotlin/p
    local provisionierung=blf/ports/blf-provisioning-api/src/main/kotlin/p
    local iam=iam/ports/open-iam-api/src/main/kotlin/p
    local port=$blf/Port.kt
    for art in cat chmod cmp cp grep sed; do werkzeug "$art"; done
    mkdir -p "$grund/$blf" "$grund/$provisionierung" "$grund/$iam"
    cat > "$grund/$port" <<'KOTLIN'
package p

import q.Work

/** Ein Port. */
interface Port {
    // zählt
    fun runDue(work: Work, scope: Scope): Result

    fun count(): Int {
        return 0 // "//" im Rumpf
    }
}
KOTLIN
    cat > "$grund/$provisionierung/Klasse.kt" <<'KOTLIN'
package p

data class Klasse(
    val name: String,
    val absent: Boolean,
)
KOTLIN
    cat > "$grund/$iam/Iam.kt" <<'KOTLIN'
package p

fun interface IamPort {
    fun go(): Int
}
KOTLIN
    cat > "$tmp/soll" <<'TEXT'
format 1
modul blf-api
datei blf/ports/blf-api/src/main/kotlin/p/Port.kt
package p
import q.Work
interface Port {
fun runDue(work: Work, scope: Scope): Result
fun count(): Int {}
}
modul blf-provisioning-api
datei blf/ports/blf-provisioning-api/src/main/kotlin/p/Klasse.kt
package p
data class Klasse( val name: String, val absent: Boolean, )
modul open-iam-api
datei iam/ports/open-iam-api/src/main/kotlin/p/Iam.kt
package p
fun interface IamPort {
fun go(): Int
}
TEXT
    orakel SIG-01 0 schreiben "$grund"
    cmp -s "$grund/$stand" "$tmp/soll" || die "SIG-01 Soll-Stand weicht ab"
    orakel SIG-01 0 pruefen "$grund"
    orakel SIG-01 0 schreiben "$grund"
    cmp -s "$grund/$stand" "$tmp/soll" || die "SIG-01 zweiter Stand weicht ab"

    pruefbaum "$grund"
    ersetzen "$port" 's/scope: Scope/scope: Scope, flag: Boolean/'
    orakel SIG-02 1 pruefen "$probe"
    grep -Fxq -- '-fun runDue(work: Work, scope: Scope): Result' "$tmp/beobachtung" || die "SIG-02 Minuszeile"
    grep -Fxq -- '+fun runDue(work: Work, scope: Scope, flag: Boolean): Result' "$tmp/beobachtung" || die "SIG-02 Pluszeile"
    [[ $(sed -n '$p' "$tmp/beobachtung") == 'make port-signaturen-schreiben' ]] || die "SIG-02 Abhilfe"
    orakel SIG-07 0 schreiben "$probe"
    orakel SIG-07 0 pruefen "$probe"
    cp "$probe/$stand" "$tmp/vorher"
    printf '\n{\n' >> "$probe/$port"
    orakel SIG-07 2 schreiben "$probe"
    cmp -s "$probe/$stand" "$tmp/vorher" || die "SIG-07 Schreiben hat den alten Stand verändert"

    pruefbaum "$grund"
    ersetzen "$port" 's/): Result$/): Result?/'
    orakel SIG-03 1 pruefen "$probe"

    for art in entfernung schnittstelle portname datei pfad folge import annotation stand voreinstellung; do
        pruefbaum "$grund"
        case $art in
            entfernung) ersetzen "$port" '/fun count()/,/^    }/d' ;;
            schnittstelle) printf '\ninterface Andere {}\n' >> "$probe/$port" ;;
            portname) ersetzen "$port" 's/interface Port/interface Andere/' ;;
            datei) printf 'package p\n' > "$probe/$blf/Andere.kt" ;;
            pfad) mv "$probe/$iam/Iam.kt" "$probe/$iam/Andere.kt" ;;
            folge)
                sed '/fun runDue/d; /^}/i\
    fun runDue(work: Work, scope: Scope): Result
' "$grund/$port" > "$probe/$port"
                ;;
            import) ersetzen "$port" 's/import q.Work/import r.Work/' ;;
            annotation)
                sed '/fun runDue/i\
    @JvmName("x")
' "$grund/$port" > "$probe/$port"
                ;;
            voreinstellung) ersetzen "$provisionierung/Klasse.kt" 's/absent: Boolean/absent: Boolean = false/' ;;
            stand) printf '\ninterface Fremd {}\n' >> "$probe/$stand" ;;
        esac
        orakel "SIG-04 $art" 1 pruefen "$probe"
    done

    for art in kdoc kommentar leerraum rumpf private internal; do
        pruefbaum "$grund"
        case $art in
            kdoc) ersetzen "$port" 's/Ein Port/Neue Beschreibung/' ;;
            kommentar) ersetzen "$port" 's/zählt/zählt anders/' ;;
            leerraum) ersetzen "$port" 's/^    /        /; /^$/d' ;;
            rumpf) ersetzen "$port" 's/return 0/return 1/' ;;
            private|internal) printf '\n%s fun hidden(): Int {\nreturn 1\n}\n' "$art" >> "$probe/$port" ;;
        esac
        orakel "SIG-05 $art" 0 pruefen "$probe"
    done

    for art in fehlt unlesbar format klammer kommentar baum modul java template diff; do
        pruefbaum "$grund"
        case $art in
            fehlt) rm "$probe/$stand" ;;
            unlesbar)
                chmod 000 "$probe/$stand"
                if [[ -r $probe/$stand ]]; then
                    rm "$probe/$stand"
                    mkdir "$probe/$stand"
                fi
                ;;
            format) ersetzen "$stand" '1s/format 1/format 2/' ;;
            klammer) printf '\n{\n' >> "$probe/$port" ;;
            kommentar) printf '\n/*\n' >> "$probe/$port" ;;
            modul) rm "$probe/$provisionierung/Klasse.kt" ;;
            baum) rm "$probe/$iam/Iam.kt" ;;
            java)
                mkdir -p "$probe/iam/ports/open-iam-api/src/main/java"
                printf 'class Fremd {}\n' > "$probe/iam/ports/open-iam-api/src/main/java/Fremd.java"
                ;;
            template)
                cat >> "$probe/$port" <<'KOTLIN'
val template = "${'}' + "abc"}"
KOTLIN
                ;;
            diff) PATH="$tmp/leer" orakel SIG-06 2 pruefen "$probe"; continue ;;
        esac
        orakel "SIG-06 $art" 2 pruefen "$probe"
    done

    pruefbaum "$grund"
    cat > "$probe/$blf/Rand.kt" <<'KOTLIN'
package p

@Marker
private fun hidden() {
    val a = "{ // /*"
}

fun interface Edge {
    fun call(
        a: Int,
        b: String,
    ): Result
}

val limit = compute(
    1,
) + 2 // x
const val RAW = """ } // """
KOTLIN
    cat > "$tmp/rand-soll" <<'TEXT'
datei blf/ports/blf-api/src/main/kotlin/p/Rand.kt
package p
fun interface Edge {
fun call( a: Int, b: String, ): Result
}
val limit = compute( 1, ) + 2
const val RAW = """ } // """
TEXT
    orakel SIG-08 0 schreiben "$probe"
    sed -n '/^datei .*\/Rand.kt$/,/^modul /{ /^modul /!p; }' "$probe/$stand" > "$tmp/rand-ist"
    cmp -s "$tmp/rand-soll" "$tmp/rand-ist" || die "SIG-08 Soll-Stand weicht ab"
    orakel SIG-08 0 pruefen "$probe"

    cat > "$probe/$blf/WeitererRand.kt" <<'KOTLIN'
package p

@[Marker OtherMarker]
private fun groupedAnnotation() {
    val a = "{ // /*"
}
val quoted = """A""""
val charTemplate = "${'{'}"

class LineBreaks {
    fun publicCall(): Int
    {
        return 7
    }

    private fun hiddenCall(): Int
    {
        return 8
    }

    val value: Int
        get()
        {
            return 9
        }
}
KOTLIN
    cat > "$tmp/rand-soll" <<'TEXT'
datei blf/ports/blf-api/src/main/kotlin/p/WeitererRand.kt
package p
val quoted = """A""""
val charTemplate = "${'{'}"
class LineBreaks {
fun publicCall(): Int
{}
val value: Int
get()
{}
}
TEXT
    orakel Lexik-Rand 0 schreiben "$probe"
    sed -n '/^datei .*\/WeitererRand.kt$/,/^modul /{ /^modul /!p; }' "$probe/$stand" > "$tmp/rand-ist"
    cmp -s "$tmp/rand-soll" "$tmp/rand-ist" || die "Lexik-Rand Soll-Stand weicht ab"
    orakel Lexik-Rand 0 pruefen "$probe"

    cat >> "$probe/$blf/WeitererRand.kt" <<'KOTLIN'
val ambiguousTemplate = "${/* } */ "abc"}"
KOTLIN
    orakel Lexik-Rand 2 schreiben "$probe"
}
