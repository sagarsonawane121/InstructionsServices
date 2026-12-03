package com.bank.instruction;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record InstructionRequest(@NotBlank String customerId,@NotBlank String type,@NotNull @Positive BigDecimal amount) {}
