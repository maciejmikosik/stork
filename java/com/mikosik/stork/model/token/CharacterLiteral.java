package com.mikosik.stork.model.token;

public final class CharacterLiteral implements Token {
  public final byte character;

  private CharacterLiteral(byte character) {
    this.character = character;
  }

  public static CharacterLiteral literal(byte character) {
    return new CharacterLiteral(character);
  }

  public boolean equals(Object that) {
    return that instanceof CharacterLiteral
        && equals((CharacterLiteral) that);
  }

  private boolean equals(CharacterLiteral that) {
    return this.character == that.character;
  }

  public int hashCode() {
    return Byte.hashCode(character);
  }
}
