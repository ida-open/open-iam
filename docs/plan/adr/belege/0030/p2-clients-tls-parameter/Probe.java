import java.io.*;
import java.net.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import javax.net.ssl.*;

/**
 * Liest das ClientHello, das ein Client an einen Server sendet, der keine Antwort gibt, und vergleicht es mit dem
 * TLS-Profil. Aufruf: java -cp '/jars/*' Probe.java <jnats|kafka|temporal> <standard|profil>.
 */
public class Probe {
  static final String[] GRUPPEN_PROFIL = {"secp256r1", "secp384r1", "secp521r1", "ffdhe3072", "ffdhe4096"};
  static final String[] SIGNATUREN_PROFIL = {"rsa_pss_rsae_sha256", "rsa_pss_rsae_sha384", "rsa_pss_rsae_sha512",
      "rsa_pss_pss_sha256", "rsa_pss_pss_sha384", "rsa_pss_pss_sha512", "ecdsa_secp256r1_sha256", "ecdsa_secp384r1_sha384",
      "ecdsa_secp521r1_sha512"};
  static final String[] PROTOKOLLE_PROFIL = {"TLSv1.3", "TLSv1.2"};
  static final String[] SUITEN_PROFIL = {"TLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256", "TLS_AES_128_CCM_SHA256",
      "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256",
      "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
      "TLS_ECDHE_ECDSA_WITH_AES_256_CCM", "TLS_ECDHE_ECDSA_WITH_AES_128_CCM"};

  static final Map<Integer, String> GRUPPEN = new HashMap<>(), SIG = new HashMap<>(), SUITEN = new HashMap<>();
  static {
    int[] g = {0x17, 0x18, 0x19, 0x1d, 0x1e, 0x100, 0x101, 0x102, 0x103, 0x104, 0x1a, 0x1b, 0x1c, 0x1f, 0x20, 0x21, 0x11ec, 0x11eb, 0x11ed};
    String[] gn = {"secp256r1", "secp384r1", "secp521r1", "x25519", "x448", "ffdhe2048", "ffdhe3072", "ffdhe4096", "ffdhe6144",
        "ffdhe8192", "brainpoolP256r1", "brainpoolP384r1", "brainpoolP512r1", "brainpoolP256r1tls13", "brainpoolP384r1tls13",
        "brainpoolP512r1tls13", "X25519MLKEM768", "SecP256r1MLKEM768", "SecP384r1MLKEM1024"};
    for (int i = 0; i < g.length; i++) GRUPPEN.put(g[i], gn[i]);
    int[] s = {0x201, 0x203, 0x202, 0x301, 0x303, 0x401, 0x402, 0x403, 0x501, 0x503, 0x601, 0x603, 0x804, 0x805, 0x806, 0x807, 0x808,
        0x809, 0x80a, 0x80b, 0x81a, 0x81b, 0x81c};
    String[] sn = {"rsa_pkcs1_sha1", "ecdsa_sha1", "dsa_sha1", "rsa_sha224", "ecdsa_sha224", "rsa_pkcs1_sha256", "dsa_sha256",
        "ecdsa_secp256r1_sha256", "rsa_pkcs1_sha384", "ecdsa_secp384r1_sha384", "rsa_pkcs1_sha512", "ecdsa_secp521r1_sha512",
        "rsa_pss_rsae_sha256", "rsa_pss_rsae_sha384", "rsa_pss_rsae_sha512", "ed25519", "ed448", "rsa_pss_pss_sha256",
        "rsa_pss_pss_sha384", "rsa_pss_pss_sha512", "ecdsa_brainpoolP256r1tls13_sha256", "ecdsa_brainpoolP384r1tls13_sha384",
        "ecdsa_brainpoolP512r1tls13_sha512"};
    for (int i = 0; i < s.length; i++) SIG.put(s[i], sn[i]);
    int[] c = {0x1301, 0x1302, 0x1303, 0x1304, 0x1305, 0xc02c, 0xc02b, 0xc030, 0xc02f, 0xc0ad, 0xc0ac, 0xcca9, 0xcca8, 0x9f, 0x9e,
        0xc024, 0xc023, 0xc028, 0xc027, 0xc00a, 0xc009, 0xc014, 0xc013, 0x9d, 0x9c, 0x3d, 0x3c, 0x35, 0x2f, 0xff};
    String[] cn = {"TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256", "TLS_AES_128_CCM_SHA256",
        "TLS_AES_128_CCM_8_SHA256", "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256",
        "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_ECDSA_WITH_AES_256_CCM",
        "TLS_ECDHE_ECDSA_WITH_AES_128_CCM", "TLS_ECDHE_ECDSA_WITH_CHACHA20_POLY1305_SHA256",
        "TLS_ECDHE_RSA_WITH_CHACHA20_POLY1305_SHA256", "TLS_DHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_DHE_RSA_WITH_AES_128_GCM_SHA256",
        "TLS_ECDHE_ECDSA_WITH_AES_256_CBC_SHA384", "TLS_ECDHE_ECDSA_WITH_AES_128_CBC_SHA256", "TLS_ECDHE_RSA_WITH_AES_256_CBC_SHA384",
        "TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA256", "TLS_ECDHE_ECDSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_ECDSA_WITH_AES_128_CBC_SHA",
        "TLS_ECDHE_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_GCM_SHA384",
        "TLS_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA256", "TLS_RSA_WITH_AES_128_CBC_SHA256",
        "TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_EMPTY_RENEGOTIATION_INFO_SCSV"};
    for (int i = 0; i < c.length; i++) SUITEN.put(c[i], cn[i]);
  }

  static int u16(byte[] b, int p) { return ((b[p] & 0xff) << 8) | (b[p + 1] & 0xff); }
  static String name(Map<Integer, String> m, int v) { String s = m.get(v); return s != null ? s : String.format("0x%04x", v); }

  /** Das Ergebnis des Mitlesens: Listen der angebotenen Werte je Erweiterung. */
  static class Hello { List<String> suiten = new ArrayList<>(), gruppen = new ArrayList<>(), sig = new ArrayList<>(), sigCert = new ArrayList<>(),
      versionen = new ArrayList<>(), alpn = new ArrayList<>(), erweiterungen = new ArrayList<>(); }

  static Hello parse(byte[] b) {
    Hello h = new Hello();
    int p = 5 + 4 + 2 + 32;
    p += 1 + (b[p] & 0xff);
    int cs = u16(b, p); p += 2;
    for (int i = 0; i < cs; i += 2) h.suiten.add(name(SUITEN, u16(b, p + i)));
    p += cs; p += 1 + (b[p] & 0xff);
    int end = p + 2 + u16(b, p); p += 2;
    while (p + 4 <= end) {
      int t = u16(b, p), l = u16(b, p + 2), d = p + 4;
      h.erweiterungen.add(String.valueOf(t));
      switch (t) {
        case 0x0a -> { for (int i = 2; i < l; i += 2) h.gruppen.add(name(GRUPPEN, u16(b, d + i))); }
        case 0x0d -> { for (int i = 2; i < l; i += 2) h.sig.add(name(SIG, u16(b, d + i))); }
        case 0x32 -> { for (int i = 2; i < l; i += 2) h.sigCert.add(name(SIG, u16(b, d + i))); }
        case 0x2b -> { for (int i = 1; i < l; i += 2) { int v = u16(b, d + i); h.versionen.add(v == 0x0304 ? "TLSv1.3" : v == 0x0303 ? "TLSv1.2" : String.format("0x%04x", v)); } }
        case 0x10 -> { int q = d + 2; while (q < d + l) { int n = b[q] & 0xff; h.alpn.add(new String(b, q + 1, n)); q += 1 + n; } }
        default -> { }
      }
      p = d + l;
    }
    return h;
  }

  static void melde(String titel, Hello h) {
    System.out.println("  " + titel);
    zeile("Versionen (supported_versions)", h.versionen, PROTOKOLLE_PROFIL);
    zeile("Suiten", h.suiten, SUITEN_PROFIL);
    zeile("Gruppen (supported_groups)", h.gruppen, GRUPPEN_PROFIL);
    zeile("Signaturverfahren (signature_algorithms)", h.sig, SIGNATUREN_PROFIL);
    if (!h.sigCert.isEmpty()) zeile("Signaturverfahren Zertifikate (signature_algorithms_cert)", h.sigCert,
        concat(SIGNATUREN_PROFIL, "rsa_pkcs1_sha256", "rsa_pkcs1_sha384", "rsa_pkcs1_sha512"));
    System.out.println("    ALPN: " + h.alpn + "; Erweiterungen: " + h.erweiterungen);
  }
  static String[] concat(String[] a, String... b) { List<String> l = new ArrayList<>(Arrays.asList(a)); l.addAll(Arrays.asList(b)); return l.toArray(new String[0]); }
  static void zeile(String was, List<String> angeboten, String[] profil) {
    Set<String> p = new HashSet<>(Arrays.asList(profil));
    List<String> aussen = new ArrayList<>();
    for (String s : angeboten) if (!p.contains(s) && !s.equals("TLS_EMPTY_RENEGOTIATION_INFO_SCSV")) aussen.add(s);
    System.out.println("    " + was + " (" + angeboten.size() + "): " + angeboten);
    System.out.println("      außerhalb des Profils (" + aussen.size() + "): " + aussen);
  }

  /** Server, der das erste ClientHello liest; für NATS sendet er zuvor die INFO-Zeile mit tls_required. */
  static class Mitleser implements AutoCloseable {
    final ServerSocket ss; final CompletableFuture<Hello> hello = new CompletableFuture<>();
    Mitleser(boolean nats) throws IOException {
      ss = new ServerSocket(0, 5, InetAddress.getLoopbackAddress());
      Thread t = new Thread(() -> {
        try {
          while (!hello.isDone()) {
            Socket s = ss.accept();
            try {
              if (nats) { s.getOutputStream().write(("INFO {\"server_id\":\"x\",\"version\":\"2.15.3\",\"proto\":1,\"headers\":true,"
                  + "\"max_payload\":1048576,\"tls_required\":true,\"tls_verify\":false}\r\n").getBytes()); s.getOutputStream().flush(); }
              InputStream in = s.getInputStream(); byte[] buf = new byte[16384]; int n = 0;
              while (n < 5) { int r = in.read(buf, n, 5 - n); if (r < 0) break; n += r; }
              if (n < 5 || buf[0] != 22) { s.close(); continue; }
              int len = u16(buf, 3);
              while (n < 5 + len) { int r = in.read(buf, n, 5 + len - n); if (r < 0) break; n += r; }
              hello.complete(parse(buf));
            } finally { s.close(); }
          }
        } catch (Exception e) { hello.completeExceptionally(e); }
      });
      t.setDaemon(true); t.start();
    }
    int port() { return ss.getLocalPort(); }
    public void close() throws IOException { ss.close(); }
  }

  /** Setzt die Parameter des Profils auf einen Socket bzw. eine Engine. */
  static String[] suitenDerPlattform() {
    try {
      Set<String> plattform = new HashSet<>(Arrays.asList(SSLContext.getDefault().getSupportedSSLParameters().getCipherSuites()));
      return Arrays.stream(SUITEN_PROFIL).filter(plattform::contains).toArray(String[]::new);
    } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
  }

  /** Schnittmenge aus dem Profil und den Suiten der Plattform (Schnittmengen-Regel des Profils). */
  static boolean BRAINPOOL;

  static SSLParameters profil(SSLParameters p) {
    p.setProtocols(PROTOKOLLE_PROFIL);
    p.setCipherSuites(suitenDerPlattform());
    p.setNamedGroups(BRAINPOOL ? concat(new String[] {"brainpoolP256r1", "brainpoolP384r1", "brainpoolP512r1"}, GRUPPEN_PROFIL) : GRUPPEN_PROFIL);
    p.setSignatureSchemes(BRAINPOOL ? concat(new String[] {"ecdsa_brainpoolP256r1tls13_sha256", "ecdsa_brainpoolP384r1tls13_sha384",
        "ecdsa_brainpoolP512r1tls13_sha512"}, SIGNATUREN_PROFIL) : SIGNATUREN_PROFIL);
    return p;
  }

  /** SSLContext, dessen Sockets und Engines die Parameter des Profils tragen. */
  static class ProfilKontext extends SSLContext {
    ProfilKontext(SSLContext basis) { super(new SSLContextSpi() {
      protected void engineInit(KeyManager[] k, TrustManager[] t, SecureRandom r) { }
      protected SSLSocketFactory engineGetSocketFactory() {
        SSLSocketFactory f = basis.getSocketFactory();
        return new SSLSocketFactory() {
          SSLSocket p(Socket s) { SSLSocket x = (SSLSocket) s; x.setSSLParameters(profil(x.getSSLParameters())); return x; }
          public String[] getDefaultCipherSuites() { return f.getDefaultCipherSuites(); }
          public String[] getSupportedCipherSuites() { return f.getSupportedCipherSuites(); }
          public Socket createSocket(Socket s, String h, int po, boolean a) throws IOException { return p(f.createSocket(s, h, po, a)); }
          public Socket createSocket(String h, int po) throws IOException { return p(f.createSocket(h, po)); }
          public Socket createSocket(String h, int po, InetAddress la, int lp) throws IOException { return p(f.createSocket(h, po, la, lp)); }
          public Socket createSocket(InetAddress h, int po) throws IOException { return p(f.createSocket(h, po)); }
          public Socket createSocket(InetAddress h, int po, InetAddress la, int lp) throws IOException { return p(f.createSocket(h, po, la, lp)); }
        };
      }
      protected SSLServerSocketFactory engineGetServerSocketFactory() { return basis.getServerSocketFactory(); }
      protected SSLEngine engineCreateSSLEngine() { SSLEngine e = basis.createSSLEngine(); e.setSSLParameters(profil(e.getSSLParameters())); return e; }
      protected SSLEngine engineCreateSSLEngine(String h, int po) { SSLEngine e = basis.createSSLEngine(h, po); e.setSSLParameters(profil(e.getSSLParameters())); return e; }
      protected SSLSessionContext engineGetServerSessionContext() { return basis.getServerSessionContext(); }
      protected SSLSessionContext engineGetClientSessionContext() { return basis.getClientSessionContext(); }
    }, basis.getProvider(), basis.getProtocol()); }
  }

  /** Engine-Fabrik für kafka-clients: Voreinstellung der Bibliothek, danach die Parameter des Profils. */
  public static class Fabrik extends org.apache.kafka.common.security.ssl.DefaultSslEngineFactory {
    @Override public SSLEngine createClientSslEngine(String peerHost, int peerPort, String endpointIdentification) {
      SSLEngine e = super.createClientSslEngine(peerHost, peerPort, endpointIdentification);
      e.setSSLParameters(profil(e.getSSLParameters()));
      return e;
    }
  }

  public static void main(String[] a) throws Exception {
    String client = a[0]; BRAINPOOL = a[1].equals("brainpool"); boolean mitProfil = a[1].equals("profil") || BRAINPOOL;
    if (mitProfil) System.out.println("Suiten des Profils, die die Plattform nicht kennt: " + Arrays.stream(SUITEN_PROFIL)
        .filter(x -> !Arrays.asList(suitenDerPlattform()).contains(x)).toList());
    System.out.println("Client " + client + ", Einstellung " + (mitProfil ? "Parameter des Profils gesetzt" : "Voreinstellung der Bibliothek")
        + ", JDK " + System.getProperty("java.version"));
    try (Mitleser m = new Mitleser(client.equals("jnats"))) {
      switch (client) {
        case "jnats" -> {
          io.nats.client.Options.Builder b = new io.nats.client.Options.Builder().server("nats://localhost:" + m.port())
              .maxReconnects(0).connectionTimeout(java.time.Duration.ofSeconds(3));
          SSLContext c = SSLContext.getDefault();
          b.sslContext(mitProfil ? new ProfilKontext(c) : c);
          Thread t = new Thread(() -> { try { io.nats.client.Nats.connect(b.build()).close(); } catch (Exception e) { } });
          t.setDaemon(true); t.start();
        }
        case "kafka" -> {
          Properties p = new Properties();
          p.put("bootstrap.servers", "localhost:" + m.port()); p.put("security.protocol", "SSL");
          p.put("default.api.timeout.ms", "4000"); p.put("request.timeout.ms", "2000");
          if (mitProfil) {
            p.put("ssl.enabled.protocols", String.join(",", PROTOKOLLE_PROFIL));
            p.put("ssl.cipher.suites", String.join(",", suitenDerPlattform()));
            p.put("ssl.engine.factory.class", Fabrik.class);
          }
          Thread t = new Thread(() -> { try (org.apache.kafka.clients.admin.Admin ad = org.apache.kafka.clients.admin.Admin.create(p)) {
            ad.listTopics().names().get(5, TimeUnit.SECONDS); } catch (Exception e) { } });
          t.setDaemon(true); t.start();
        }
        case "temporal" -> {
          io.temporal.serviceclient.WorkflowServiceStubsOptions.Builder b = io.temporal.serviceclient.WorkflowServiceStubsOptions.newBuilder()
              .setTarget("localhost:" + m.port());
          if (mitProfil) {
            io.grpc.netty.shaded.io.netty.handler.ssl.ApplicationProtocolConfig apn = new io.grpc.netty.shaded.io.netty.handler.ssl.ApplicationProtocolConfig(
                io.grpc.netty.shaded.io.netty.handler.ssl.ApplicationProtocolConfig.Protocol.ALPN,
                io.grpc.netty.shaded.io.netty.handler.ssl.ApplicationProtocolConfig.SelectorFailureBehavior.NO_ADVERTISE,
                io.grpc.netty.shaded.io.netty.handler.ssl.ApplicationProtocolConfig.SelectedListenerFailureBehavior.ACCEPT, "h2");
            b.setSslContext(new io.grpc.netty.shaded.io.netty.handler.ssl.JdkSslContext(new ProfilKontext(SSLContext.getDefault()), true,
                Arrays.asList(suitenDerPlattform()), io.grpc.netty.shaded.io.netty.handler.ssl.SupportedCipherSuiteFilter.INSTANCE, apn,
                io.grpc.netty.shaded.io.netty.handler.ssl.ClientAuth.NONE, null, false));
          } else b.setEnableHttps(true);
          Thread t = new Thread(() -> { try { io.temporal.serviceclient.WorkflowServiceStubs.newConnectedServiceStubs(b.build(),
              java.time.Duration.ofSeconds(5)).shutdownNow(); } catch (Throwable e) { } });
          t.setDaemon(true); t.start();
        }
        default -> throw new IllegalArgumentException(client);
      }
      Hello h = m.hello.get(20, TimeUnit.SECONDS);
      melde("angebotenes ClientHello:", h);
    }
    System.exit(0);
  }
}
