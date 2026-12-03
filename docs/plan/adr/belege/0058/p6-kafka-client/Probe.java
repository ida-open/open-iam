import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.*;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.errors.*;
import org.apache.kafka.common.serialization.*;

/** Proben mit kafka-clients gegen den Cluster aus run.sh. Aufruf: java -cp '/jars/*' Probe.java <Modus> [Argumente]. */
public class Probe {
  static final long T0 = System.nanoTime();
  static void out(String s) { System.out.printf("  [%6.2f s] %s%n", (System.nanoTime() - T0) / 1e9, s); }

  static Properties props() {
    Properties p = new Properties();
    p.put("bootstrap.servers", System.getenv("BOOTSTRAP"));
    p.put("security.protocol", "SASL_PLAINTEXT");
    p.put("sasl.mechanism", "PLAIN");
    p.put("sasl.jaas.config", "org.apache.kafka.common.security.plain.PlainLoginModule required username=\""
        + System.getenv("NUTZER") + "\" password=\"" + System.getenv("KENNWORT") + "\";");
    p.put("default.api.timeout.ms", "8000");
    p.put("request.timeout.ms", "4000");
    return p;
  }

  /** Einordnung nach der Klasse der Ausnahme, wie ein Adapter sie treffen müsste. */
  static String einordnung(Throwable t) {
    Throwable c = t;
    while ((c instanceof ExecutionException || c instanceof java.util.concurrent.CompletionException) && c.getCause() != null) c = c.getCause();
    String art = c instanceof AuthorizationException ? "abweisend (AuthorizationException)"
        : c instanceof AuthenticationException ? "abweisend (AuthenticationException)"
        : c instanceof org.apache.kafka.common.errors.TimeoutException || c instanceof DisconnectException ? "nicht erreichbar (Timeout/Disconnect)"
        : "andere";
    return c.getClass().getName() + " retriable=" + (c instanceof RetriableException) + " -> " + art + ": "
        + String.valueOf(c.getMessage()).replace('\n', ' ');
  }

  public static void main(String[] a) throws Exception {
    switch (a[0]) {
      case "werte" -> werte(a[1]);
      case "senden" -> senden(a[1], Integer.parseInt(a[2]));
      case "empfang" -> empfang(a[1], System.getenv("GRUPPE"), Integer.parseInt(a[2]));
      case "fluss" -> fluss(a[1], Integer.parseInt(a[2]));
      default -> throw new IllegalArgumentException(a[0]);
    }
  }

  static void werte(String topic) {
    try (Admin ad = Admin.create(props())) {
      try {
        TopicDescription td = ad.describeTopics(List.of(topic)).allTopicNames().get().get(topic);
        int kopien = td.partitions().stream().mapToInt(p -> p.replicas().size()).min().orElse(0);
        out("describeTopics: Partitionen " + td.partitions().size() + ", kleinste Zahl Kopien " + kopien);
      } catch (Exception e) { out("describeTopics: " + einordnung(e)); }
      try {
        ConfigResource r = new ConfigResource(ConfigResource.Type.TOPIC, topic);
        Config c = ad.describeConfigs(List.of(r)).all().get().get(r);
        for (String k : List.of("min.insync.replicas", "unclean.leader.election.enable"))
          out("describeConfigs " + k + " = " + c.get(k).value() + " (Quelle " + c.get(k).source() + ")");
      } catch (Exception e) { out("describeConfigs: " + einordnung(e)); }
    }
  }

  static void senden(String topic, int n) throws Exception {
    Properties p = props();
    p.put("acks", "all"); p.put("enable.idempotence", "true");
    p.put("key.serializer", StringSerializer.class.getName()); p.put("value.serializer", StringSerializer.class.getName());
    try (Producer<String, String> pr = new KafkaProducer<>(p)) {
      for (int i = 1; i <= n; i++) {
        try { RecordMetadata m = pr.send(new ProducerRecord<>(topic, "k", "e-" + i)).get(); if (i == n) out("gesendet bis Offset " + m.offset()); }
        catch (Exception e) { out("Versand " + i + ": " + einordnung(e)); return; }
      }
    }
  }

  static Properties konsumentProps(String gruppe) {
    Properties p = props();
    p.put("group.id", gruppe); p.put("enable.auto.commit", "false"); p.put("auto.offset.reset", "earliest");
    p.put("key.deserializer", StringDeserializer.class.getName()); p.put("value.deserializer", StringDeserializer.class.getName());
    return p;
  }

  static void empfang(String topic, String gruppe, int erwartet) {
    try (Consumer<String, String> c = new KafkaConsumer<>(konsumentProps(gruppe))) {
      c.subscribe(List.of(topic));
      List<String> ms = new ArrayList<>();
      long ende = System.nanoTime() + 25_000_000_000L;
      while (ms.size() < erwartet && System.nanoTime() < ende) {
        for (ConsumerRecord<String, String> r : c.poll(Duration.ofSeconds(2))) ms.add(r.value());
      }
      out("empfangen: " + ms.size() + " " + ms);
      try { c.commitSync(Duration.ofSeconds(8)); out("Offsets festgeschrieben"); }
      catch (Exception e) { out("commitSync: " + einordnung(e)); }
      try {
        Map<TopicPartition, OffsetAndMetadata> o = c.committed(c.assignment(), Duration.ofSeconds(8));
        out("festgeschrieben: " + o);
      } catch (Exception e) { out("committed: " + einordnung(e)); }
    } catch (Exception e) { out("Empfang: " + einordnung(e)); }
  }

  /** Sendet n Ereignisse und holt sie mit einer Gruppe ab; ein Broker fällt dazwischen aus. */
  static void fluss(String topic, int n) throws Exception {
    Map<Integer, Integer> erhalten = new ConcurrentHashMap<>();
    Map<String, Integer> fehler = new ConcurrentHashMap<>();
    int[] bestaetigt = {0};
    Properties sp = props();
    sp.put("acks", "all"); sp.put("enable.idempotence", "true"); sp.put("delivery.timeout.ms", "30000");
    sp.put("key.serializer", StringSerializer.class.getName()); sp.put("value.serializer", StringSerializer.class.getName());
    Thread sender = new Thread(() -> {
      try (Producer<String, String> pr = new KafkaProducer<>(sp)) {
        for (int i = 1; i <= n; i++) {
          for (int v = 0; v < 20; v++) {
            try { pr.send(new ProducerRecord<>(topic, "k", "f-" + i)).get(); bestaetigt[0]++; break; }
            catch (Exception e) { fehler.merge("Versand " + einordnung(e).split(":")[0], 1, Integer::sum); }
          }
          try { Thread.sleep(250); } catch (InterruptedException x) { return; }
        }
      }
    });
    sender.start();
    try (Consumer<String, String> c = new KafkaConsumer<>(konsumentProps(System.getenv("GRUPPE")))) {
      c.subscribe(List.of(topic));
      long ende = System.nanoTime() + 200_000_000_000L;
      while (erhalten.size() < n && System.nanoTime() < ende) {
        try {
          for (ConsumerRecord<String, String> r : c.poll(Duration.ofSeconds(2))) {
            int i = Integer.parseInt(r.value().substring(2));
            if (erhalten.merge(i, 1, Integer::sum) == 1 && i % 10 == 0) out("empfangen bis f-" + i);
          }
          c.commitSync(Duration.ofSeconds(8));
        } catch (Exception e) { fehler.merge("Empfang " + einordnung(e).split(":")[0], 1, Integer::sum); }
      }
    }
    sender.join();
    int doppelt = 0; List<Integer> luecken = new ArrayList<>();
    for (int i = 1; i <= n; i++) { Integer c = erhalten.get(i); if (c == null) luecken.add(i); else if (c > 1) doppelt++; }
    out("gesendet und bestätigt: " + bestaetigt[0] + "; empfangen verschieden: " + erhalten.size() + "; mehrfach: " + doppelt + "; fehlend: " + luecken);
    new TreeMap<>(fehler).forEach((k, v) -> out("Fehler " + v + "x: " + k));
  }
}
