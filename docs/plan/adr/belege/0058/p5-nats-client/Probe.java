import io.nats.client.*;
import io.nats.client.api.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;

/** Proben mit jnats gegen den Cluster aus run.sh. Aufruf: java -cp '/jars/*' Probe.java <Modus> [Argumente]. */
public class Probe {
  static final long T0 = System.nanoTime();
  static void out(String s) { System.out.printf("  [%6.2f s] %s%n", (System.nanoTime() - T0) / 1e9, s); }

  static Connection connect() throws Exception {
    Options.Builder b = new Options.Builder().servers(System.getenv("SERVERS").split(","))
        .userInfo(System.getenv("NUTZER"), System.getenv("KENNWORT"))
        .connectionTimeout(Duration.ofSeconds(5)).maxReconnects(-1).reconnectWait(Duration.ofMillis(300))
        .errorListener(new ErrorListener() {
          public void errorOccurred(Connection c, String e) { out("ErrorListener.errorOccurred: " + e); }
          public void exceptionOccurred(Connection c, Exception e) { out("ErrorListener.exceptionOccurred: " + e); }
        });
    String prefix = System.getenv("PRAEFIX");
    if (prefix != null && !prefix.isEmpty()) b.inboxPrefix(prefix);
    return Nats.connect(b.build());
  }

  static String ausnahme(Throwable t) {
    String s = t.getClass().getName() + ": " + String.valueOf(t.getMessage()).replace('\n', ' ');
    if (t instanceof JetStreamApiException j) s += " [apiErrorCode=" + j.getApiErrorCode() + ", errorCode=" + j.getErrorCode() + "]";
    return s;
  }

  interface Schritt { Object run() throws Exception; }
  static void versuch(String name, Schritt s) {
    long t = System.nanoTime();
    try { Object r = s.run(); out(name + ": ok " + (r == null ? "" : r) + " (" + (System.nanoTime() - t) / 1000000 + " ms)"); }
    catch (Throwable e) { out(name + ": " + ausnahme(e) + " (" + (System.nanoTime() - t) / 1000000 + " ms)"); }
  }

  static ConsumerConfiguration konsument(String name, int maxAckPending) {
    return ConsumerConfiguration.builder().durable(name).ackPolicy(AckPolicy.Explicit).deliverPolicy(DeliverPolicy.All)
        .filterSubject("ev.a").maxDeliver(-1).ackWait(Duration.ofSeconds(30)).maxAckPending(maxAckPending).build();
  }

  public static void main(String[] a) throws Exception {
    String modus = a[0];
    try (Connection nc = connect()) {
      JetStreamManagement jsm = nc.jetStreamManagement();
      JetStream js = nc.jetStream();
      switch (modus) {
        case "rechte" -> rechte(nc, jsm, js);
        case "fremdes-praefix" -> versuch("Abonnement auf fremdes Antwortpräfix", () -> { nc.subscribe("_INBOX.adapter.>"); Thread.sleep(800); return ""; });
        case "zuordnung" -> zuordnung(nc, jsm, js);
        case "nak" -> nak(jsm, js);
        case "bereit" -> bereit(jsm, js);
        case "fluss" -> fluss(jsm, js, Integer.parseInt(a[1]));
        default -> throw new IllegalArgumentException(modus);
      }
    }
  }

  static void rechte(Connection nc, JetStreamManagement jsm, JetStream js) throws Exception {
    out("Bibliothek " + Nats.CLIENT_VERSION);
    versuch("Stream lesen", () -> jsm.getStreamInfo("EV").getConfiguration().getReplicas() + " Kopien");
    versuch("Consumer anlegen", () -> jsm.addOrUpdateConsumer("EV", konsument("C1", 100)).getName());
    for (int i = 1; i <= 3; i++) { int n = i; versuch("Versand r-" + n, () -> "Folge " + js.publish("ev.a", ("r-" + n).getBytes()).getSeqno()); }
    JetStreamSubscription[] sub = new JetStreamSubscription[1];
    versuch("Abonnement binden", () -> { sub[0] = js.subscribe("ev.a", PullSubscribeOptions.bind("EV", "C1")); return ""; });
    if (sub[0] == null) return;
    versuch("Abholen und bestätigen", () -> {
      List<Message> ms = sub[0].fetch(3, Duration.ofSeconds(3));
      StringBuilder sb = new StringBuilder(ms.size() + " Nachrichten:");
      for (Message m : ms) { m.ackSync(Duration.ofSeconds(3)); sb.append(' ').append(new String(m.getData())); }
      return sb;
    });
    versuch("Consumer lesen", () -> sub[0].getConsumerInfo().getNumAckPending() + " unbestätigt");
  }

  static void zuordnung(Connection nc, JetStreamManagement jsm, JetStream js) throws Exception {
    versuch("Stream lesen (Recht zum Veröffentlichen fehlt oder Antwort nicht abonnierbar)", () -> jsm.getStreamInfo("EV").getConfiguration().getReplicas() + " Kopien");
    Thread.sleep(500);
    versuch("Versand", () -> "Folge " + js.publish("ev.a", "z".getBytes()).getSeqno());
    versuch("Stream lesen, zweiter Aufruf", () -> jsm.getStreamInfo("EV").getConfiguration().getReplicas() + " Kopien");
    Thread.sleep(500);
  }

  static void nak(JetStreamManagement jsm, JetStream js) throws Exception {
    jsm.addOrUpdateConsumer("EV", konsument("N1", 5));
    ConsumerInfo ci = jsm.getConsumerInfo("EV", "N1");
    out("Consumer N1: maxDeliver=" + ci.getConsumerConfiguration().getMaxDeliver() + ", inactiveThreshold="
        + ci.getConsumerConfiguration().getInactiveThreshold() + ", maxAckPending=" + ci.getConsumerConfiguration().getMaxAckPending()
        + ", ackWait=" + ci.getConsumerConfiguration().getAckWait());
    for (int i = 1; i <= 12; i++) js.publish("ev.a", ("n-" + i).getBytes());
    JetStreamSubscription sub = js.subscribe("ev.a", PullSubscribeOptions.bind("EV", "N1"));

    out("-- 1: Höchstzahl unbestätigter Nachrichten (5) erreichen");
    List<Message> ms = sub.fetch(5, Duration.ofSeconds(3));
    out("abgeholt: " + ms.size() + "; weiterer Abruf mit 12 offenen Nachrichten im Stream: " + sub.fetch(1, Duration.ofSeconds(2)).size() + " Nachrichten");

    out("-- 2: Zurückweisen mit Frist bei erreichter Höchstzahl (alle fünf unbestätigt)");
    Message erste = ms.get(0);
    long t = System.nanoTime();
    erste.nakWithDelay(Duration.ofSeconds(3));
    List<Message> r = sub.fetch(1, Duration.ofSeconds(8));
    long ms2 = (System.nanoTime() - t) / 1000000;
    out("Abruf nach nak(3 s): " + r.size() + " Nachricht(en) nach " + ms2 + " ms"
        + (r.isEmpty() ? "" : ": " + new String(r.get(0).getData()) + ", Zustellung " + r.get(0).metaData().deliveredCount()));
    for (Message m : ms) m.ack();
    for (Message m : r) m.ack();
    Thread.sleep(500);

    out("-- 3: Fristen 1 s und 3 s und unbegrenzte Zustellungen (Stream geleert, eine Nachricht, ein eigener Consumer)");
    jsm.purgeStream("EV");
    jsm.addOrUpdateConsumer("EV", konsument("N2", 5));
    js.publish("ev.a", "einzeln".getBytes());
    JetStreamSubscription s2 = js.subscribe("ev.a", PullSubscribeOptions.bind("EV", "N2"));
    Message x = s2.fetch(1, Duration.ofSeconds(2)).get(0);
    out("erste Zustellung: " + x.metaData().deliveredCount());
    long[] fristen = {1000, 3000};
    for (long f : fristen) {
      long t0 = System.nanoTime();
      x.nakWithDelay(Duration.ofMillis(f));
      List<Message> y = s2.fetch(1, Duration.ofSeconds(8));
      if (y.isEmpty()) { out("Frist " + f + " ms: keine erneute Zustellung innerhalb von 8 s"); return; }
      x = y.get(0);
      out("Frist " + f + " ms: erneut zugestellt nach " + (System.nanoTime() - t0) / 1000000 + " ms, Zustellung " + x.metaData().deliveredCount());
    }
    long z = x.metaData().deliveredCount();
    for (int i = 0; i < 60; i++) {
      x.nakWithDelay(Duration.ofMillis(100));
      List<Message> n = s2.fetch(1, Duration.ofSeconds(3));
      if (n.isEmpty()) { out("keine erneute Zustellung nach Zustellung " + z); break; }
      x = n.get(0); z = x.metaData().deliveredCount();
    }
    ConsumerConfiguration cc = jsm.getConsumerInfo("EV", "N2").getConsumerConfiguration();
    out("nach 60 weiteren Zurückweisungen: Zustellung " + z + ", maxDeliver " + cc.getMaxDeliver() + ", inactiveThreshold " + cc.getInactiveThreshold());
    x.ack();
  }

  static void bereit(JetStreamManagement jsm, JetStream js) throws Exception {
    versuch("Stream lesen", () -> jsm.getStreamInfo("EV").getConfiguration().getReplicas() + " Kopien, Führung " + jsm.getStreamInfo("EV").getClusterInfo().getLeader());
    versuch("Versand", () -> "Folge " + js.publish("ev.a", "b".getBytes()).getSeqno());
    versuch("Consumer lesen", () -> jsm.getConsumerInfo("EV", "N1").getName());
    versuch("Consumer anlegen", () -> jsm.addOrUpdateConsumer("EV", konsument("B" + System.nanoTime() % 100000, 10)).getName());
    versuch("Abonnement binden und abholen", () -> {
      JetStreamSubscription s = js.subscribe("ev.a", PullSubscribeOptions.bind("EV", "N1"));
      return s.fetch(1, Duration.ofSeconds(2)).size() + " Nachrichten";
    });
  }

  /** Sendet n Ereignisse nacheinander und holt sie mit einem dauerhaften Consumer ab; Ausfälle der Knoten laufen dazwischen. */
  static void fluss(JetStreamManagement jsm, JetStream js, int n) throws Exception {
    jsm.addOrUpdateConsumer("EV", konsument("F1", 1000));
    Map<Integer, Integer> erhalten = new ConcurrentHashMap<>();
    Map<String, Integer> fehler = new ConcurrentHashMap<>();
    int[] bestaetigt = {0};
    Thread sender = new Thread(() -> {
      for (int i = 1; i <= n; i++) {
        for (int v = 0; v < 120; v++) {
          try { js.publish("ev.a", ("f-" + i).getBytes()); bestaetigt[0]++; break; }
          catch (Exception e) { fehler.merge("Versand " + e.getClass().getSimpleName() + ": " + String.valueOf(e.getMessage()).split("\n")[0], 1, Integer::sum); try { Thread.sleep(500); } catch (InterruptedException x) { return; } }
        }
        try { Thread.sleep(250); } catch (InterruptedException x) { return; }
      }
    });
    sender.start();
    JetStreamSubscription sub = js.subscribe("ev.a", PullSubscribeOptions.bind("EV", "F1"));
    long ende = System.nanoTime() + 240_000_000_000L;
    while (erhalten.size() < n && System.nanoTime() < ende) {
      try {
        for (Message m : sub.fetch(10, Duration.ofSeconds(2))) {
          int i = Integer.parseInt(new String(m.getData()).substring(2));
          if (erhalten.merge(i, 1, Integer::sum) == 1 && i % 10 == 0) out("empfangen bis f-" + i);
          m.ackSync(Duration.ofSeconds(5));
        }
      } catch (Exception e) { fehler.merge("Empfang " + e.getClass().getSimpleName() + ": " + String.valueOf(e.getMessage()).split("\n")[0], 1, Integer::sum); Thread.sleep(300); }
    }
    sender.join();
    int doppelt = 0; List<Integer> luecken = new ArrayList<>();
    for (int i = 1; i <= n; i++) { Integer c = erhalten.get(i); if (c == null) luecken.add(i); else if (c > 1) doppelt++; }
    out("gesendet und bestätigt: " + bestaetigt[0] + "; empfangen verschieden: " + erhalten.size() + "; mehrfach: " + doppelt + "; fehlend: " + luecken);
    new TreeMap<>(fehler).forEach((k, v) -> out("Fehler " + v + "x: " + k));
  }
}
