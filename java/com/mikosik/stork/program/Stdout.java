package com.mikosik.stork.program;

import static com.mikosik.stork.common.BigIntegers.isUnsignedByte;
import static com.mikosik.stork.compile.Bridge.REDUCE_EAGER;
import static com.mikosik.stork.compile.op.StackOperator.EAGER;
import static com.mikosik.stork.compute.Computation.computation;
import static com.mikosik.stork.compute.err.ComputerException.exception;
import static com.mikosik.stork.compute.err.Miscomputation.miscomputation;
import static com.mikosik.stork.compute.err.Miscomputations.cannotCompute;
import static com.mikosik.stork.model.exp.Application.application;

import com.mikosik.stork.common.io.Output;
import com.mikosik.stork.compute.Computation;
import com.mikosik.stork.compute.Stack;
import com.mikosik.stork.compute.Stack.Argument;
import com.mikosik.stork.compute.Stack.Function;
import com.mikosik.stork.model.exp.Expression;
import com.mikosik.stork.model.exp.Integer;
import com.mikosik.stork.model.exp.Operator;

// TODO why @snippet gives warning?.
@SuppressWarnings("javadoc")
public class Stdout {
  /**
   * {@snippet :
   *   writeStream {
   *     reduceEager(close)(eager(writeByte))
   *   }
   * }
   */
  public static Expression writeStreamTo(Output output) {
    return application(
        REDUCE_EAGER,
        CLOSE,
        application(EAGER, writeByteTo(output)));
  }

  public static Expression writeByteTo(Output output) {
    return new Operator() {
      public Computation compute(Stack stack) {
        int nArguments = 2;
        var arguments = new Expression[nArguments];
        for (int iArgument = 0; iArgument < nArguments; iArgument++) {
          if (stack instanceof Argument argument) {
            arguments[iArgument] = argument.expression;
            stack = argument.previous;
          } else {
            throw exception(cannotCompute());
          }
        }
        var value = ((Integer) arguments[0]).value;
        if (!isUnsignedByte(value)) {
          throw exception(miscomputation("illegal value written to stdout")
              .set("value", value)
              .build());
        }
        output.write(value.byteValue());
        return computation(arguments[1], stack);
      }

      public String toString() {
        return "WRITE";
      }
    };
  }

  public static final Expression CLOSE = new Operator() {
    public Computation compute(Stack stack) {
      if (!(stack instanceof Function function)) {
        throw exception(cannotCompute());
      }
      return computation(
          application(function.expression, this),
          function.previous);
    }

    public String toString() {
      return "CLOSE";
    }
  };
}
