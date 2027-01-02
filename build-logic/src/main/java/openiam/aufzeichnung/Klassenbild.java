package openiam.aufzeichnung;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ConstantDynamic;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.Type;
import org.objectweb.asm.TypePath;

/**
 * Aufbau und Rümpfe einer übersetzten Klasse. Der Aufbau nennt Quelldatei, Oberklasse, Schnittstellen, erlaubte
 * Unterklassen, innere Klassen, Nest, Felder samt Konstante, Record-Komponenten, Signaturen, Parameter, Zugriff und
 * Annotationen. Was die Klassendatei davon mehrfach enthält, steht zusätzlich in ihrer Reihenfolge darin. Ein Rumpf nennt
 * seine Anweisungen ohne Zeilennummern, Namen lokaler Variablen und Annotationen an Anweisungen; die Spiegelung liefert
 * sie nicht. Annotationen, in die der Übersetzer Zeilennummern schreibt, zählen nicht; {@code kotlin.Metadata} steht
 * getrennt. Ein Attribut, das ASM nicht kennt, lässt die ganze Klassendatei zählen.
 */
final class Klassenbild {
    /** Steht unter den Nennungen eines Rumpfs, der {@code ClassLoader.loadClass} nennt. */
    static final String LADEN = "ClassLoader.loadClass";
    private static final String METADATEN = "Lkotlin/Metadata;";
    private static final Set<String> MIT_ZEILEN = Set.of("Lkotlin/jvm/internal/SourceDebugExtension;",
        "Lkotlin/coroutines/jvm/internal/DebugMetadata;");

    record Rumpf(String summe, Set<String> verweise) {
    }

    String name;
    final Set<String> aufbau = new TreeSet<>();
    final Set<String> verweise = new TreeSet<>();
    final Map<String, Rumpf> methoden = new TreeMap<>();
    String metadaten = "-";
    private final Map<String, List<String>> folgen = new TreeMap<>();
    private final StringBuilder metadatenText = new StringBuilder();

    static Klassenbild lesen(byte[] bytes) {
        Klassenbild bild = new Klassenbild();
        new ClassReader(bytes).accept(bild.new Leser(bytes), ClassReader.SKIP_FRAMES);
        if (!bild.metadatenText.isEmpty()) {
            bild.metadaten = Text.summe(bild.metadatenText.toString());
        }
        bild.verweise.remove(bild.name);
        return bild;
    }

    /** Die Projektklassen, die ein interner Name, Deskriptor oder eine Signatur nennt. */
    private static void nennen(Set<String> ziel, String text) {
        if (text == null) {
            return;
        }
        for (int i = text.indexOf(Umbau.PROJEKT); i >= 0; i = text.indexOf(Umbau.PROJEKT, i + 1)) {
            int ende = i;
            while (ende < text.length() && ";<>:.)[ ".indexOf(text.charAt(ende)) < 0) {
                ende++;
            }
            ziel.add(text.substring(i, ende));
        }
    }

    private static void laden(Set<String> ziel, String methode, String deskriptor) {
        if (methode.equals("loadClass") && deskriptor.endsWith(")Ljava/lang/Class;")) {
            ziel.add(LADEN);
        }
    }

    private static String liste(String[] werte) {
        return werte == null ? "" : String.join(",", werte);
    }

    private final class Leser extends ClassVisitor {
        private final byte[] bytes;

        Leser(byte[] bytes) {
            super(Opcodes.ASM9);
            this.bytes = bytes;
        }

        private void angabe(String text) {
            aufbau.add(Text.einzeilig(text));
        }

        /** Merkt den Platz eines Eintrags unter den Einträgen seiner Art. */
        private void folge(String art, String eintrag) {
            folgen.computeIfAbsent(art, a -> new ArrayList<>()).add(eintrag);
        }

        private void unbekannt(Attribute attribut) {
            angabe("Attribut " + attribut.type + " " + Text.summe(bytes));
        }

        @Override
        public void visitEnd() {
            folgen.forEach((art, eintraege) -> {
                if (eintraege.size() > 1) {
                    angabe("Reihenfolge " + art + ": " + String.join(" ", eintraege));
                }
            });
        }

        @Override
        public void visitAttribute(Attribute attribut) {
            unbekannt(attribut);
        }

        /** Den Namen der Quelldatei nennt ein Stacktrace; {@code zeilen} enthält Zeilennummern und zählt nicht. */
        @Override
        public void visitSource(String quelle, String zeilen) {
            angabe("Quelldatei " + quelle);
        }

        @Override
        public void visitNestHost(String klasse) {
            angabe("Nest von " + klasse);
        }

        @Override
        public void visitNestMember(String klasse) {
            angabe("Nestmitglied " + klasse);
            folge("Nest", klasse);
        }

        @Override
        public RecordComponentVisitor visitRecordComponent(String komponente, String typ, String signatur) {
            angabe("Komponente " + komponente + " " + typ + (signatur == null ? "" : " " + signatur));
            folge("Komponenten", komponente);
            nennen(verweise, typ);
            nennen(verweise, signatur);
            return new RecordComponentVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitAnnotation(String annotation, boolean sichtbar) {
                    return annotation("Komponente " + komponente, annotation, sichtbar);
                }

                @Override
                public AnnotationVisitor visitTypeAnnotation(int art, TypePath pfad, String annotation, boolean b) {
                    return annotation("Komponente " + komponente + " Typ " + art + " " + pfad, annotation, b);
                }

                @Override
                public void visitAttribute(Attribute attribut) {
                    unbekannt(attribut);
                }
            };
        }

        @Override
        public void visit(int version, int zugriff, String klasse, String signatur, String ober, String[] schnittstellen) {
            name = klasse;
            angabe("Fassung " + version);
            angabe("Zugriff " + zugriff);
            angabe("Oberklasse " + ober + (signatur == null ? "" : " " + signatur));
            nennen(verweise, ober);
            nennen(verweise, signatur);
            for (String schnittstelle : schnittstellen) {
                angabe("Schnittstelle " + schnittstelle);
                folge("Schnittstellen", schnittstelle);
                nennen(verweise, schnittstelle);
            }
        }

        @Override
        public void visitPermittedSubclass(String unterklasse) {
            angabe("Unterklasse " + unterklasse);
            folge("Unterklassen", unterklasse);
            nennen(verweise, unterklasse);
        }

        /** JUnit und Spiegelung finden eine innere Klasse über ihre äußere und umgekehrt. */
        @Override
        public void visitInnerClass(String innere, String aeussere, String kurz, int zugriff) {
            if (name.equals(aeussere)) {
                angabe("Innere Klasse " + innere + " " + kurz + " " + zugriff);
                folge("Innere Klassen", innere);
                nennen(verweise, innere);
            } else if (name.equals(innere)) {
                angabe("In Klasse " + aeussere + " " + kurz + " " + zugriff);
                nennen(verweise, aeussere);
            }
        }

        @Override
        public void visitOuterClass(String aeussere, String m, String d) {
            angabe("In Methode " + aeussere + "." + m + d);
            nennen(verweise, aeussere);
        }

        @Override
        public AnnotationVisitor visitAnnotation(String typ, boolean sichtbar) {
            return annotation("Klasse", typ, sichtbar);
        }

        @Override
        public AnnotationVisitor visitTypeAnnotation(int art, TypePath pfad, String typ, boolean sichtbar) {
            return annotation("Typ " + art + " " + pfad, typ, sichtbar);
        }

        @Override
        public FieldVisitor visitField(int zugriff, String feld, String typ, String signatur, Object wert) {
            folge("Felder", feld + " " + typ);
            angabe("Feld " + feld + " " + typ + " " + zugriff + (signatur == null ? "" : " " + signatur)
                + (wert == null ? "" : " = " + konstante(wert, null)));
            nennen(verweise, typ);
            nennen(verweise, signatur);
            return new FieldVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitAnnotation(String annotation, boolean sichtbar) {
                    return annotation("Feld " + feld, annotation, sichtbar);
                }

                @Override
                public AnnotationVisitor visitTypeAnnotation(int art, TypePath pfad, String annotation, boolean b) {
                    return annotation("Feld " + feld + " Typ " + art + " " + pfad, annotation, b);
                }

                @Override
                public void visitAttribute(Attribute attribut) {
                    unbekannt(attribut);
                }
            };
        }

        @Override
        public MethodVisitor visitMethod(int zugriff, String m, String d, String signatur, String[] ausnahmen) {
            folge("Methoden", m + d);
            angabe("Methode " + m + d + " " + zugriff + (signatur == null ? "" : " " + signatur)
                + (ausnahmen == null ? "" : " throws " + liste(ausnahmen)));
            nennen(verweise, d);
            nennen(verweise, signatur);
            nennen(verweise, liste(ausnahmen));
            return new Rumpfleser(m + d);
        }

        /** Sammelt Typ und Werte; der Text wird mit dem Ende der äußersten Ebene eine Angabe des Aufbaus. */
        private AnnotationVisitor annotation(String stelle, String typ, boolean sichtbar) {
            if (MIT_ZEILEN.contains(typ)) {
                return null;
            }
            folge("Annotationen " + stelle, typ);
            boolean kotlin = typ.equals(METADATEN);
            StringBuilder text = kotlin ? metadatenText
                : new StringBuilder("Annotation " + stelle + " " + typ + (sichtbar ? "" : " unsichtbar"));
            if (!kotlin) {
                nennen(verweise, typ);
            }
            return new Werte(text, kotlin ? null : verweise, () -> {
                if (!kotlin) {
                    angabe(text.toString());
                }
            });
        }

        private final class Werte extends AnnotationVisitor {
            private final StringBuilder text;
            private final Set<String> ziele;
            private final Runnable amEnde;

            Werte(StringBuilder text, Set<String> ziele, Runnable amEnde) {
                super(Opcodes.ASM9);
                this.text = text;
                this.ziele = ziele;
                this.amEnde = amEnde;
            }

            @Override
            public void visit(String feld, Object wert) {
                text.append(' ').append(feld).append('=').append(konstante(wert, ziele));
            }

            @Override
            public void visitEnum(String feld, String typ, String wert) {
                text.append(' ').append(feld).append('=').append(typ).append(wert);
                if (ziele != null) {
                    nennen(ziele, typ);
                }
            }

            @Override
            public AnnotationVisitor visitAnnotation(String feld, String typ) {
                text.append(' ').append(feld).append("=@").append(typ).append('(');
                if (ziele != null) {
                    nennen(ziele, typ);
                }
                return new Werte(text, ziele, () -> text.append(')'));
            }

            @Override
            public AnnotationVisitor visitArray(String feld) {
                text.append(' ').append(feld).append("=[");
                return new Werte(text, ziele, () -> text.append(']'));
            }

            @Override
            public void visitEnd() {
                amEnde.run();
            }
        }

        private final class Rumpfleser extends MethodVisitor {
            private final String methode;
            /** Je Anweisung ihr Text, dazwischen die Marken. */
            private final List<Object> folge = new ArrayList<>();
            private final Set<String> ziele = new TreeSet<>();
            private final Map<Label, Integer> marken = new IdentityHashMap<>();
            private boolean mitRumpf;

            Rumpfleser(String methode) {
                super(Opcodes.ASM9);
                this.methode = methode;
            }

            private void anweisung(Object... teile) {
                StringBuilder text = new StringBuilder();
                for (Object teil : teile) {
                    text.append(teil).append(' ');
                }
                folge.add(text.toString());
            }

            private String marke(Label label) {
                return "L" + marken.computeIfAbsent(label, l -> marken.size());
            }

            @Override
            public AnnotationVisitor visitAnnotation(String typ, boolean sichtbar) {
                return annotation("Methode " + methode, typ, sichtbar);
            }

            @Override
            public AnnotationVisitor visitTypeAnnotation(int art, TypePath pfad, String typ, boolean sichtbar) {
                return annotation("Methode " + methode + " Typ " + art + " " + pfad, typ, sichtbar);
            }

            @Override
            public AnnotationVisitor visitParameterAnnotation(int parameter, String typ, boolean sichtbar) {
                return annotation("Methode " + methode + " Parameter " + parameter, typ, sichtbar);
            }

            @Override
            public void visitAnnotableParameterCount(int anzahl, boolean sichtbar) {
                angabe("Parameter mit Annotation " + methode + " " + anzahl + " " + sichtbar);
            }

            @Override
            public void visitParameter(String parameter, int zugriff) {
                folge("Parameter " + methode, parameter + "/" + zugriff);
                angabe("Parameter " + methode + " " + parameter + " " + zugriff);
            }

            @Override
            public void visitAttribute(Attribute attribut) {
                unbekannt(attribut);
            }

            @Override
            public AnnotationVisitor visitAnnotationDefault() {
                StringBuilder vorgabe = new StringBuilder("Vorgabe " + methode);
                return new Werte(vorgabe, verweise, () -> angabe(vorgabe.toString()));
            }

            @Override
            public void visitCode() {
                mitRumpf = true;
            }

            @Override
            public void visitInsn(int op) {
                anweisung(op);
            }

            @Override
            public void visitIntInsn(int op, int wert) {
                anweisung(op, wert);
            }

            @Override
            public void visitVarInsn(int op, int platz) {
                anweisung(op, platz);
            }

            @Override
            public void visitTypeInsn(int op, String typ) {
                nennen(ziele, typ);
                anweisung(op, typ);
            }

            @Override
            public void visitFieldInsn(int op, String klasse, String feld, String typ) {
                nennen(ziele, klasse);
                nennen(ziele, typ);
                anweisung(op, klasse, feld, typ);
            }

            @Override
            public void visitMethodInsn(int op, String klasse, String m, String d, boolean schnittstelle) {
                laden(ziele, m, d);
                nennen(ziele, klasse);
                nennen(ziele, d);
                anweisung(op, klasse, m, d, schnittstelle);
            }

            @Override
            public void visitInvokeDynamicInsn(String m, String d, Handle start, Object... argumente) {
                nennen(ziele, d);
                List<String> werte = new ArrayList<>();
                for (Object argument : argumente) {
                    werte.add(konstante(argument, ziele));
                }
                anweisung("indy", m, d, konstante(start, ziele), werte);
            }

            @Override
            public void visitJumpInsn(int op, Label label) {
                anweisung(op, marke(label));
            }

            @Override
            public void visitLabel(Label label) {
                folge.add(label);
            }

            @Override
            public void visitLdcInsn(Object wert) {
                anweisung("ldc", konstante(wert, ziele));
            }

            @Override
            public void visitIincInsn(int platz, int schritt) {
                anweisung("iinc", platz, schritt);
            }

            @Override
            public void visitTableSwitchInsn(int min, int max, Label sonst, Label... labels) {
                anweisung("tableswitch", min, max, marke(sonst), marken(labels));
            }

            @Override
            public void visitLookupSwitchInsn(Label sonst, int[] werte, Label[] labels) {
                anweisung("lookupswitch", marke(sonst), java.util.Arrays.toString(werte), marken(labels));
            }

            private List<String> marken(Label[] labels) {
                List<String> namen = new ArrayList<>();
                for (Label label : labels) {
                    namen.add(marke(label));
                }
                return namen;
            }

            @Override
            public void visitMultiANewArrayInsn(String typ, int stufen) {
                nennen(ziele, typ);
                anweisung("multianewarray", typ, stufen);
            }

            @Override
            public void visitTryCatchBlock(Label von, Label bis, Label ziel, String typ) {
                nennen(ziele, typ);
                anweisung("catch", marke(von), marke(bis), marke(ziel), typ);
            }

            @Override
            public void visitEnd() {
                if (!mitRumpf) {
                    return;
                }
                StringBuilder fertig = new StringBuilder();
                for (Object teil : folge) {
                    if (!(teil instanceof Label)) {
                        fertig.append(teil).append('\n');
                    } else if (marken.containsKey(teil)) {
                        // Eine Marke, auf die nur Zeilennummern oder lokale Variablen zeigen, zählt nicht.
                        fertig.append('L').append(marken.get(teil)).append(":\n");
                    }
                }
                methoden.put(methode, new Rumpf(Text.summe(fertig.toString()), ziele));
            }
        }
    }

    private static String konstante(Object wert, Set<String> ziele) {
        if (wert instanceof Type typ) {
            if (ziele != null) {
                nennen(ziele, typ.getDescriptor());
            }
            return "Typ " + typ.getDescriptor();
        }
        if (wert instanceof Handle handle) {
            if (ziele != null) {
                nennen(ziele, handle.getOwner());
                nennen(ziele, handle.getDesc());
                laden(ziele, handle.getName(), handle.getDesc());
            }
            return "Handle " + handle.getTag() + " " + handle.getOwner() + "." + handle.getName() + handle.getDesc();
        }
        if (wert instanceof ConstantDynamic dynamisch) {
            if (ziele != null) {
                nennen(ziele, dynamisch.getDescriptor());
            }
            StringBuilder text = new StringBuilder("Condy " + dynamisch.getName() + dynamisch.getDescriptor()
                + konstante(dynamisch.getBootstrapMethod(), ziele));
            for (int i = 0; i < dynamisch.getBootstrapMethodArgumentCount(); i++) {
                text.append(' ').append(konstante(dynamisch.getBootstrapMethodArgument(i), ziele));
            }
            return text.toString();
        }
        if (wert.getClass().isArray()) {
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < Array.getLength(wert); i++) {
                text.append(konstante(Array.get(wert, i), null)).append(',');
            }
            return text.toString();
        }
        String text = wert.toString();
        return wert.getClass().getSimpleName() + " " + (wert instanceof String ? text.length() + " " : "")
            + surrogate(Text.einzeilig(text));
    }

    /** Ein Surrogat steht als Nummer da; ohne Partner hat es in UTF-8 keine eigene Form. */
    private static String surrogate(String text) {
        StringBuilder fertig = new StringBuilder();
        for (char zeichen : text.toCharArray()) {
            fertig.append(Character.isSurrogate(zeichen) ? "\\u" + Integer.toHexString(zeichen) : zeichen);
        }
        return fertig.toString();
    }
}
