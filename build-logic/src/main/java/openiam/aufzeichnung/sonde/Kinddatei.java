package openiam.aufzeichnung.sonde;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Trefferdatei einer weiteren JVM: ein eingeblendeter Bereich, in den sie jede Zeile schreibt, sobald sie entsteht. Der
 * Inhalt überlebt ein hartes Ende des Prozesses. Aufbau: Kennung, Prozessnummer, Länge, Überlauf, dann UTF-8-Zeilen.
 */
final class Kinddatei {
    private static final long KENNUNG = 0x4f49414d4b494e44L;
    private static final int KOPF = 24;
    private static final int PLATZ = 1 << 26;
    private static final int STELLE_PID = 8;
    private static final int STELLE_LAENGE = 16;
    private static final int STELLE_UEBERLAUF = 20;

    private final MappedByteBuffer puffer;
    private int laenge;

    Kinddatei(Path datei) throws IOException {
        try (RandomAccessFile zugriff = new RandomAccessFile(datei.toFile(), "rw")) {
            puffer = zugriff.getChannel().map(FileChannel.MapMode.READ_WRITE, 0, PLATZ);
        }
        puffer.putLong(STELLE_PID, ProcessHandle.current().pid());
        puffer.putLong(0, KENNUNG);
    }

    synchronized void zeile(String zeile) {
        byte[] inhalt = (zeile + "\n").getBytes(StandardCharsets.UTF_8);
        if (KOPF + laenge + inhalt.length > PLATZ) {
            puffer.putInt(STELLE_UEBERLAUF, 1);
            return;
        }
        puffer.put(KOPF + laenge, inhalt);
        laenge += inhalt.length;
        puffer.putInt(STELLE_LAENGE, laenge);
    }

    /** Die Zeilen einer beendeten JVM; leer ohne lesbare Datei, bei Überlauf oder solange die JVM noch läuft. */
    static List<String> lesen(Path datei) {
        try {
            if (!Files.isRegularFile(datei) || Files.size(datei) < KOPF) {
                return null;
            }
            byte[] bytes;
            long pid;
            try (FileChannel kanal = FileChannel.open(datei)) {
                ByteBuffer kopf = ByteBuffer.allocate(KOPF);
                kanal.read(kopf, 0);
                pid = kopf.getLong(STELLE_PID);
                if (kopf.getLong(0) != KENNUNG || kopf.getInt(STELLE_UEBERLAUF) != 0) {
                    return null;
                }
                ByteBuffer inhalt = ByteBuffer.allocate(kopf.getInt(STELLE_LAENGE));
                while (inhalt.hasRemaining() && kanal.read(inhalt, KOPF + inhalt.position()) > 0) {
                    continue;
                }
                bytes = inhalt.array();
            }
            if (ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false)) {
                return null;
            }
            return new String(bytes, StandardCharsets.UTF_8).lines().toList();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
