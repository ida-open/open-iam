# Zusage: Vergleicht paarweise die Summe der Replikatzeiten pro bestätigtem Schreib-Commit.
BEGIN { FS = OFS = "\t" }

function median(k, r,    i, j, v, zahlen) {
    for (i = 1; i <= 5; i++) {
        v = wert[k, r, i]
        for (j = i - 1; j >= 1 && zahlen[j] > v; j--) zahlen[j + 1] = zahlen[j]
        zahlen[j + 1] = v
    }
    minimum = zahlen[1]
    maximum = zahlen[5]
    return zahlen[3]
}

NR == 1 {
    for (i = 6; i <= 18; i++) klasse[i] = $i
    klasse[20] = "katalog_summe_ns"
    next
}
{
    paar = $1
    replikate = $2
    commits[replikate, paar] += $5
    for (i = 6; i <= NF; i++) {
        if (i in klasse) summe[i, replikate, paar] += $i
    }
}
END {
    print "klasse", "r1_median_ns", "r1_min_ns", "r1_max_ns", "r2_median_ns", "r2_min_ns", "r2_max_ns", "r2_minus_r1"
    for (i = 6; i <= 20; i++) {
        if (!(i in klasse)) continue
        richtung = ""
        for (p = 1; p <= 5; p++) {
            if (commits[1, p] != 10000 || commits[2, p] != 10000) exit 2
            for (r = 1; r <= 2; r++) wert[i, r, p] = summe[i, r, p] / commits[r, p]
            diff = wert[i, 2, p] - wert[i, 1, p]
            richtung = richtung (diff > 0 ? "+" : (diff < 0 ? "-" : "="))
        }
        m1 = median(i, 1)
        min1 = minimum
        max1 = maximum
        m2 = median(i, 2)
        printf "%s\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f\t%.4f\t%s\n", klasse[i], m1, min1, max1, \
            m2, minimum, maximum, richtung
    }
}
