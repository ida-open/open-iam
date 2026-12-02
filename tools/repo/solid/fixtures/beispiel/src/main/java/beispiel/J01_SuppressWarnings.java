package beispiel;

// @SuppressWarnings("kommentar")
/* @SuppressWarnings("block") */
/**
 * @SuppressWarnings("javadoc")
 */
public class J01_SuppressWarnings {
    @SuppressWarnings("a")
    void a() {}

    @java.lang.SuppressWarnings("b")
    void b() {}

    @ SuppressWarnings("c")
    void c() {}

    void d() {} // @SuppressWarnings("dahinter")
}
