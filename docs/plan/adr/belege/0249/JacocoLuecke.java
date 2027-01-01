/** Eine Methode, deren erster Aufruf wirft: `a` in `H` laeuft, JaCoCo verzeichnet sie nicht. */
public class JacocoLuecke { static class H { static int a(){ int x=JacocoLuecke.wirft(); return x+1; } }
 static int wirft(){ throw new IllegalArgumentException(); } public static void main(String[] a){ try{H.a();}catch(RuntimeException e){System.out.println("gefangen");} } }
