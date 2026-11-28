package com.mikosik.stork.compute.err;

import static com.mikosik.stork.compute.err.Miscomputation.miscomputation;

public class Miscomputations {
  // TODO define specific miscomputations
  public static Miscomputation cannotCompute() {
    return miscomputation("generic miscomputation").build();
  }
}
