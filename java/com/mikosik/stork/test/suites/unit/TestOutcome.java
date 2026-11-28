package com.mikosik.stork.test.suites.unit;

import static com.mikosik.stork.common.col.ImmutableList.list;
import static com.mikosik.stork.common.col.ImmutableList.single;
import static com.mikosik.stork.compile.err.Miscompilation.miscompilation;
import static com.mikosik.stork.test.Outcome.Miscompiled.outcome;
import static com.mikosik.stork.test.Outcome.Printed.outcome;
import static com.mikosik.stork.test.QuackeryHelper.assertException;
import static java.util.Objects.deepEquals;
import static org.quackery.Case.newCase;
import static org.quackery.Suite.suite;

import org.quackery.Suite;
import org.quackery.Test;

import com.mikosik.stork.compile.err.Miscompilation;
import com.mikosik.stork.test.Outcome;

//TODO add tests for stdout outcome and miscomputations
public class TestOutcome {
  public static Test testOutcome() {
    return suite("outcome")
        .add(testEquals());
  }

  private static Suite testEquals() {
    return suite("equals")
        .add(suite("stdout")
            .add(newCase("accepts same stdout", () -> {
              assertEqual(
                  outcome(new byte[] { 1, 2, 3 }),
                  outcome(new byte[] { 1, 2, 3 }));
            }))
            .add(newCase("rejects different stdout", () -> {
              assertNotEqual(
                  outcome(new byte[] { 1, 2, 3 }),
                  outcome(new byte[] { 1, 0, 3 }));
            })))
        .add(suite("compiler miscompilations")
            .add(newCase("accepts same miscompilation", () -> {
              assertEqual(
                  outcome(single(mis(1))),
                  outcome(single(mis(1))));
            }))
            .add(newCase("rejects different miscompilation", () -> {
              assertNotEqual(
                  outcome(single(mis(1))),
                  outcome(single(mis(2))));
            })))
        .add(newCase("rejects different count", () -> {
          assertNotEqual(
              outcome(list(mis(1), mis(1))),
              outcome(single(mis(1))));
          assertNotEqual(
              outcome(single(mis(1))),
              outcome(list(mis(1), mis(1))));
        }))
        .add(newCase("accepts different order", () -> {
          assertEqual(
              outcome(list(mis(1), mis(2), mis(3))),
              outcome(list(mis(3), mis(2), mis(1))));
        }))
        .add(newCase("rejects different cardinality", () -> {
          assertNotEqual(
              outcome(list(mis(1), mis(1), mis(2))),
              outcome(list(mis(1), mis(2), mis(2))));
          assertNotEqual(
              outcome(list(mis(1), mis(2), mis(2))),
              outcome(list(mis(1), mis(1), mis(2))));
        }));
  }

  private static Miscompilation mis(int id) {
    return miscompilation(Integer.toString(id)).build();
  }

  private static void assertEqual(Outcome outcomeA, Outcome outcomeB) {
    if (!deepEquals(outcomeA, outcomeB)) {
      throw assertException("not equal");
    }
    if (!deepEquals(outcomeA.hashCode(), outcomeB.hashCode())) {
      throw assertException("equal but different hashes");
    }
  }

  private static void assertNotEqual(Outcome outcomeA, Outcome outcomeB) {
    if (deepEquals(outcomeA, outcomeB)) {
      throw assertException("equal");
    }
  }
}
