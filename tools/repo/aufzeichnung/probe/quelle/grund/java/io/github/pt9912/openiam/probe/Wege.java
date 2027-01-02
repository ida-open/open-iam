package io.github.pt9912.openiam.probe;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.AccessDeniedException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SecureDirectoryStream;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** Je Aufruf des JDK, der einen Pfad ändert oder nach ihm fragt, ein eigener Ordner oder eine eigene Datei. */
final class Wege {
    /** Hier fehlt danach ein Name. */
    static final List<String> NAMEN = List.of("delete", "file-delete", "rmdir", "sicher-delete", "move", "file-rename",
        "sicher-move", "umweg");
    /** Hier steht danach etwas anderes in der Datei, oder sie ist nicht mehr lesbar. */
    static final List<String> INHALT = List.of("link", "symlink", "sicher-write", "chmod", "fchmod", "file-rechte",
        "file-nurlesen");

    private Wege() {
    }

    /** Steht in der Liste einmaliger Arbeit. */
    static void vorbereiten(Path ort) throws IOException {
        Files.createDirectory(ort);
        for (List<String> alle : List.of(NAMEN, INHALT, List.of("ordner"))) {
            for (String weg : alle) {
                Files.createDirectory(ort.resolve(weg));
                Files.writeString(ort.resolve(weg).resolve("datei"), "einmalig");
            }
        }
        Files.createDirectory(ort.resolve("rmdir/innen"));
        Files.createDirectory(ort.resolve("ordner/innen"));
        Files.writeString(ort.resolve("ordner/innen/datei"), "einmalig");
    }

    static void eingreifen(Path ort) throws IOException {
        Files.delete(ort.resolve("delete/datei"));
        gelungen(ort.resolve("file-delete/datei").toFile().delete());
        Files.delete(ort.resolve("rmdir/innen"));
        Files.move(ort.resolve("move/datei"), ort.resolve("weg-move"));
        gelungen(ort.resolve("file-rename/datei").toFile().renameTo(new File(ort.toFile(), "weg-rename")));
        Files.delete(Files.createSymbolicLink(ort.resolve("weg-umweg"), ort.resolve("umweg")).resolve("datei"));
        Files.move(ort.resolve("ordner/innen"), ort.resolve("weg-ordner"));
        try (SecureDirectoryStream<Path> loeschen = sicher(ort.resolve("sicher-delete"));
             SecureDirectoryStream<Path> bewegen = sicher(ort.resolve("sicher-move"));
             SecureDirectoryStream<Path> ziel = sicher(ort);
             SecureDirectoryStream<Path> schreiben = sicher(ort.resolve("sicher-write"));
             SeekableByteChannel kanal = schreiben.newByteChannel(Path.of("datei"), Set.of(StandardOpenOption.WRITE))) {
            loeschen.deleteFile(Path.of("datei"));
            bewegen.move(Path.of("datei"), ziel, Path.of("weg-sicher"));
            kanal.write(ByteBuffer.wrap("anders".getBytes()));
        }
        Files.writeString(Files.createLink(ort.resolve("weg-link"), ort.resolve("link/datei")), "anders");
        Files.writeString(Files.createSymbolicLink(ort.resolve("weg-symlink"), ort.resolve("symlink/datei")), "anders");
        // Diese beiden schreibt danach niemand: Den Namen in der Liste erklärt allein das Anlegen.
        Files.createLink(ort.resolve("weg-zweiter"), ort.resolve("link/datei"));
        Files.createSymbolicLink(ort.resolve("weg-verweis"), ort.resolve("symlink/datei"));
        Files.setPosixFilePermissions(ort.resolve("chmod/datei"), Set.of());
        Files.getFileAttributeView(ort.resolve("fchmod/datei"), PosixFileAttributeView.class, LinkOption.NOFOLLOW_LINKS)
            .setPermissions(Set.of());
        gelungen(ort.resolve("file-rechte/datei").toFile().setReadable(false));
        gelungen(ort.resolve("file-nurlesen/datei").toFile().setReadOnly());
    }

    static void nachsehen(Path ort) throws IOException {
        try (Stream<Path> alle = Files.list(ort)) {
            alle.forEach(Path::getFileName);
        }
        for (String weg : NAMEN) {
            try (Stream<Path> alle = Files.list(ort.resolve(weg))) {
                alle.forEach(Path::getFileName);
            }
        }
        for (String weg : INHALT) {
            try {
                Files.readString(ort.resolve(weg).resolve("datei"));
            } catch (AccessDeniedException e) {
                // Auch das ist ein Ergebnis.
            }
        }
        Files.exists(ort.resolve("ordner/innen/datei"));
    }

    static void fragen(Path ort) throws IOException {
        Files.exists(ort.resolve("exists"));
        Files.isRegularFile(ort.resolve("art"));
        Files.isReadable(ort.resolve("lesbar"));
        Files.isExecutable(ort.resolve("ausfuehrbar"));
        Files.isSymbolicLink(ort.resolve("verweis"));
        ort.resolve("file-exists").toFile().exists();
        ort.resolve("file-lesbar").toFile().canRead();
        ort.resolve("file-alter").toFile().lastModified();
        ort.resolve("file-groesse").toFile().length();
        ort.resolve("file-ort").toFile().getCanonicalPath();
        Files.exists(Path.of("dateien/frage"));
        System.load(ort.resolve("bibliothek.so").toString());
        Files.size(ort.resolve("groesse"));
        Files.readSymbolicLink(ort.resolve("ziel"));
        ort.resolve("ort").toRealPath();
        try (SecureDirectoryStream<Path> sicher = sicher(ort)) {
            sicher.getFileAttributeView(Path.of("sicher-groesse"), BasicFileAttributeView.class).readAttributes();
            try (SecureDirectoryStream<Path> innen = sicher.newDirectoryStream(Path.of("sicher"));
                 SeekableByteChannel kanal = innen.newByteChannel(Path.of("datei"), Set.of(StandardOpenOption.READ))) {
                innen.forEach(Path::getFileName);
                kanal.read(ByteBuffer.allocate(1));
            }
        }
        Files.walkFileTree(ort.resolve("baum"), new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path datei, BasicFileAttributes angaben) {
                angaben.size();
                return FileVisitResult.CONTINUE;
            }
        });
        // Nicht gezählt: das Alter, und was ein Aufruf zum Anlegen oder Löschen vorfindet.
        Files.getLastModifiedTime(ort.resolve("alter"));
        Files.createDirectories(ort.resolve("anlegen"));
        Files.deleteIfExists(ort.resolve("loeschen"));
    }

    /** Ohne {@code Files.find} bleibt die Größe außen vor: Der Aufrufer bekommt allein Pfade. */
    static void gehen(Path ort, boolean suchen) throws IOException {
        try (Stream<Path> alle = suchen ? Files.find(ort.resolve("gehen"), 1, (p, a) -> a.size() > 0)
            : Files.walk(ort.resolve("gehen"))) {
            alle.forEach(Path::getFileName);
        }
    }

    private static SecureDirectoryStream<Path> sicher(Path ordner) throws IOException {
        return (SecureDirectoryStream<Path>) Files.newDirectoryStream(ordner);
    }

    private static void gelungen(boolean ja) {
        if (!ja) {
            throw new IllegalStateException("nicht gelungen");
        }
    }
}
