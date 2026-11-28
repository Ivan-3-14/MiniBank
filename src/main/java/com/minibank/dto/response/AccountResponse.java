package com.minibank.dto.response;

import java.math.BigDecimal;

public record AccountResponse(Long id, String accountNumber, BigDecimal balance, Long clientId) {
}
