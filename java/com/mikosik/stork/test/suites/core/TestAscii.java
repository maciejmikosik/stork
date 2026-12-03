package com.mikosik.stork.test.suites.core;

import static com.mikosik.stork.test.ProgramTest.programTest;
import static com.mikosik.stork.test.SnippetSuite.snippetSuite;
import static org.quackery.Suite.suite;

import org.quackery.Suite;
import org.quackery.Test;

public class TestAscii {
  public static Test testAscii() {
    return suite("ascii")
        .add(definesControlCodes())
        .add(testIsAscii())
        .add(testIsPrintable());
  }

  private static Test definesControlCodes() {
    return suite("control codes")
        .add(definesConstant("NUL", 0))
        .add(definesConstant("SOH", 1))
        .add(definesConstant("STX", 2))
        .add(definesConstant("ETX", 3))
        .add(definesConstant("EOT", 4))
        .add(definesConstant("ENQ", 5))
        .add(definesConstant("ACK", 6))
        .add(definesConstant("BEL", 7))
        .add(definesConstant("BS", 8))
        .add(definesConstant("HT", 9))
        .add(definesConstant("LF", 10))
        .add(definesConstant("VT", 11))
        .add(definesConstant("FF", 12))
        .add(definesConstant("CR", 13))
        .add(definesConstant("SO", 14))
        .add(definesConstant("SI", 15))
        .add(definesConstant("DLE", 16))
        .add(definesConstant("DC1", 17))
        .add(definesConstant("DC2", 18))
        .add(definesConstant("DC3", 19))
        .add(definesConstant("DC4", 20))
        .add(definesConstant("NAK", 21))
        .add(definesConstant("SYN", 22))
        .add(definesConstant("ETB", 23))
        .add(definesConstant("CAN", 24))
        .add(definesConstant("EM", 25))
        .add(definesConstant("SUB", 26))
        .add(definesConstant("ESC", 27))
        .add(definesConstant("FS", 28))
        .add(definesConstant("GS", 29))
        .add(definesConstant("RS", 30))
        .add(definesConstant("US", 31));
  }

  private static Test definesConstant(String name, int value) {
    return programTest("%s = %d")
        .imports("""
            lang/ascii/%s
            lang/integer/format
            """
            .formatted(name))
        .source("""
            main(stdin) {
              format(%s)
            }
            """
            .formatted(name))
        .stdout(Integer.toString(value));
  }

  private static Suite testIsAscii() {
    return snippetSuite("isAscii")
        .importing("lang/ascii/isAscii")
        .test("isAscii(-1)", false)
        .test("isAscii(0)", true)
        .test("isAscii(31)", true)
        .test("isAscii(32)", true)
        .test("isAscii(126)", true)
        .test("isAscii(127)", true)
        .test("isAscii(128)", false)
        .build();
  }

  private static Suite testIsPrintable() {
    return snippetSuite("isPrintable")
        .importing("lang/ascii/isPrintable")
        .test("isPrintable(-1)", false)
        .test("isPrintable(0)", false)
        .test("isPrintable(31)", false)
        .test("isPrintable(32)", true)
        .test("isPrintable(126)", true)
        .test("isPrintable(127)", false)
        .test("isPrintable(128)", false)
        .build();
  }
}
