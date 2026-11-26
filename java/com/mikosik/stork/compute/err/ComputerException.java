package com.mikosik.stork.compute.err;

public class ComputerException extends RuntimeException {
  public final Miscomputation miscomputation;

  private ComputerException(Miscomputation miscomputation) {
    this.miscomputation = miscomputation;
  }

  public static ComputerException exception(Miscomputation miscomputation) {
    return new ComputerException(miscomputation);
  }
}
