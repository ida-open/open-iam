package beispiel;

public class J02_Raender {
    /* vorher */ @SuppressWarnings("a")
    void a() {}

    /*
     * mehrzeilig
     */ @SuppressWarnings("b")
    void b() {}

    @
    SuppressWarnings("c")
    void c() {}

    String s = "a//b"; @SuppressWarnings("d") void d() {}

    String t = "@SuppressWarnings(\"in Zeichenkette\")";
    char q = '"'; @SuppressWarnings("e") void e() {}
    String u = """
        @SuppressWarnings("im Textblock")
        """;
}
