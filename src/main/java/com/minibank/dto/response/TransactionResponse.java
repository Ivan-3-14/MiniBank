package com.minibank.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(Long id, BigDecimal amount, String type, LocalDateTime transactionDate) {
}
