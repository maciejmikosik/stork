package com.mikosik.stork.common;

import static java.math.BigInteger.ZERO;

import java.math.BigInteger;

public class BigIntegers {
  public static BigInteger big(long value) {
    return BigInteger.valueOf(value);
  }

  public static boolean areOrdered(BigInteger... values) {
    for (int i = 0; i < values.length - 1; i++) {
      var previous = values[i];
      var next = values[i + 1];
      if (previous.compareTo(next) > 0) {
        return false;
      }
    }
    return true;
  }

  public static boolean isUnsignedByte(BigInteger value) {
    return areOrdered(ZERO, value, big(255));
  }

}
