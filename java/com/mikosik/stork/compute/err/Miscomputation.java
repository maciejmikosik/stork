package com.mikosik.stork.compute.err;

import static java.util.Collections.unmodifiableMap;
import static java.util.Objects.deepEquals;
import static java.util.Objects.hash;

import java.util.LinkedHashMap;
import java.util.Map;

public class Miscomputation {
  public final String message;
  public final Map<String, Object> attributes;

  private Miscomputation(String message, Map<String, Object> attributes) {
    this.message = message;
    this.attributes = attributes;
  }

  public boolean equals(Object that) {
    return that instanceof Miscomputation miscomputation
        && equals(miscomputation);
  }

  private boolean equals(Miscomputation that) {
    return deepEquals(this.message, that.message)
        && deepEquals(this.attributes, that.attributes);
  }

  public int hashCode() {
    return hash(message, attributes);
  }

  public static MiscomputationBuilder miscomputation(String message) {
    return new MiscomputationBuilder(message, new LinkedHashMap<>());
  }

  public static class MiscomputationBuilder {
    private final String message;
    private final Map<String, Object> attributes;

    public MiscomputationBuilder(String message, Map<String, Object> attributes) {
      this.message = message;
      this.attributes = attributes;
    }

    public MiscomputationBuilder set(String key, Object value) {
      attributes.put(key, value);
      return this;
    }

    public Miscomputation build() {
      return new Miscomputation(message, unmodifiableMap(attributes));
    }
  }
}
