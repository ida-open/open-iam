package io.github.pt9912.openiam.blf.engine.beispiel;

class B47SchluesselbestandJava {
    Object aufruf(B47Provider provider) { return provider.keys("mandant"); }
    java.util.function.Function<String, ?> verweis(B47Provider provider) { return provider::keys; }
    java.util.List<String> keys(String tenantId) { return java.util.List.of(); }
}
