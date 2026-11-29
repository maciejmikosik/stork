package com.mikosik.stork.test;

import static com.mikosik.stork.common.col.Collections.unorderedEquals;
import static com.mikosik.stork.common.text.block.Block.block;
import static java.lang.String.format;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Objects.deepEquals;

import java.util.Arrays;
import java.util.List;

import com.mikosik.stork.common.text.block.Block;
import com.mikosik.stork.compile.err.DescribeMiscompilation;
import com.mikosik.stork.compile.err.Miscompilation;
import com.mikosik.stork.compute.err.DescribeMiscomputation;
import com.mikosik.stork.compute.err.Miscomputation;

public sealed interface Outcome {
  Block describe();

  record Miscompiled(List<Miscompilation> miscompilations) implements Outcome {
    public static Outcome outcome(List<Miscompilation> miscompilations) {
      return new Miscompiled(miscompilations);
    }

    public Block describe() {
      return DescribeMiscompilation.describe(miscompilations);
    }

    public boolean equals(Object object) {
      return object instanceof Miscompiled that
          && unorderedEquals(
              this.miscompilations,
              that.miscompilations);
    }

    public int hashCode() {
      return miscompilations.stream()
          .mapToInt(Miscompilation::hashCode)
          .sum();
    }
  }

  record Miscomputed(Miscomputation miscomputation) implements Outcome {
    public static Outcome outcome(Miscomputation miscomputation) {
      return new Miscomputed(miscomputation);
    }

    public Block describe() {
      return DescribeMiscomputation.describe(miscomputation);
    }

    public boolean equals(Object object) {
      return object instanceof Miscomputed that
          && deepEquals(
              this.miscomputation,
              that.miscomputation);
    }

    public int hashCode() {
      return miscomputation.hashCode();
    }
  }

  record Printed(byte[] stdout) implements Outcome {
    public static Outcome outcome(byte[] stdout) {
      return new Printed(stdout);
    }

    public Block describe() {
      return block(format("[%s]", new String(stdout, UTF_8)));
    }

    public boolean equals(Object object) {
      return object instanceof Printed that
          && Arrays.equals(
              this.stdout,
              that.stdout);
    }

    public int hashCode() {
      return Arrays.hashCode(stdout);
    }
  }
}
