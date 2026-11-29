package com.mikosik.stork.compute.err;

import static com.mikosik.stork.common.text.block.Block.block;
import static com.mikosik.stork.common.text.block.Blocks.chapter;
import static com.mikosik.stork.common.text.block.Blocks.column;
import static com.mikosik.stork.common.text.block.Blocks.property;
import static com.mikosik.stork.compile.Decompiler.decompile;

import java.util.Map.Entry;

import com.mikosik.stork.common.text.block.Block;
import com.mikosik.stork.model.exp.Phrase;

public class DescribeMiscomputation {
  public static Block describe(Miscomputation miscomputation) {
    return chapter("cannot compute",
        chapter(miscomputation.message,
            column(miscomputation.attributes.entrySet().stream()
                .map(DescribeMiscomputation::describe)
                .toList())));
  }

  private static Block describe(Entry<String, Object> entry) {
    return property(
        entry.getKey(),
        block(format(entry.getValue())));
  }

  private static String format(Object arg) {
    return switch (arg) {
      case Phrase phrase -> decompile(phrase);
      default -> arg.toString();
    };
  }
}
