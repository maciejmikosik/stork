package com.mikosik.stork.model.token;

public sealed interface Token permits
    Identifier,
    Punctuator,
    StringLiteral,
    CharacterLiteral,
    IntegerLiteral {}
