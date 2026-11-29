package com.mikosik.stork.common.text.block;

import static com.mikosik.stork.common.col.ImmutableList.join;
import static com.mikosik.stork.common.col.ImmutableList.toList;
import static com.mikosik.stork.common.err.Throwables.check;
import static com.mikosik.stork.common.text.block.Block.block;
import static java.lang.String.join;
import static java.util.Collections.nCopies;
import static java.util.stream.Collectors.joining;
import static java.util.stream.IntStream.range;

import java.util.ArrayList;
import java.util.List;

public class Blocks {
  public static Block column(Block... blocks) {
    return column(toList(blocks));
  }

  public static Block column(List<Block> blocks) {
    return block(blocks.stream()
        .flatMap(block -> block.lines.stream())
        .toList());
  }

  public static Block row(Block... blocks) {
    return row(toList(blocks));
  }

  public static Block row(List<Block> blocks) {
    var height = blocks.stream()
        .mapToInt(block -> block.height)
        .max()
        .orElse(0);
    var paddedBlocks = blocks.stream()
        .map(block -> marginBottom(height, block))
        .toList();
    var lines = range(0, height)
        .mapToObj(iRow -> paddedBlocks.stream()
            .map(block -> block.lines.get(iRow))
            .collect(joining()))
        .toList();
    return block(lines);
  }

  public static Block marginBottom(int height, Block block) {
    check(0 <= height);
    return block(join(
        block.lines,
        nCopies(height, "")));
  }

  public static Block marginLeft(int width, Block block) {
    check(0 <= width);
    return block(block.lines.stream()
        .map(line -> " ".repeat(width) + line)
        .toList());
  }

  public static Block frame(Block block) {
    var lines = new ArrayList<String>();
    lines.add(join("", "┌" + "─".repeat(block.width) + "┐"));
    lines.addAll(block.lines.stream()
        .map(line -> "│" + line + "│")
        .toList());
    lines.add(join("", "└" + "─".repeat(block.width) + "┘"));
    return block(lines);
  }

  public static Block property(String key, Block value) {
    return switch (value.height) {
      case 0 -> block(key + ":");
      case 1 -> block(key + ": " + value.lines.getFirst());
      default -> chapter(key + ":", value);
    };
  }

  public static Block chapter(String caption, Block content) {
    return column(
        block(caption),
        marginLeft(2, content));
  }
}
