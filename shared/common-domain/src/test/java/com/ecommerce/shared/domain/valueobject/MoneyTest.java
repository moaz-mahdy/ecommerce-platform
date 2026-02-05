package com.ecommerce.shared.domain.valueobject;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

/**
 * اختبارات لـ Money Value Object
 */
class MoneyTest {

    @Test
    void shouldCreateMoneySuccessfully() {

        BigDecimal amount = new BigDecimal("100.50");

        Money money = Money.egp(amount);

        assertEquals(new BigDecimal("100.50"), money.amount());
        assertEquals(Money.EGP, money.currency());
    }

    @Test
    void shouldAddMoneyWithSameCurrency() {

        Money money1 = Money.egp(new BigDecimal("100"));
        Money money2 = Money.egp(new BigDecimal("50"));

        // When
        Money result = money1.add(money2);

        // Then
        assertEquals(new BigDecimal("150.00"), result.amount());
    }

    @Test
    void shouldThrowExceptionWhenAddingDifferentCurrencies() {
        // Given
        Money egp = Money.egp(new BigDecimal("100"));
        Money usd = Money.usd(new BigDecimal("50"));

        assertThrows(IllegalArgumentException.class, () -> {
            egp.add(usd);
        });
    }

    @Test
    void shouldMultiplyByQuantity() {
        Money price = Money.egp(new BigDecimal("50"));

        Money total = price.multiply(3);

        assertEquals(new BigDecimal("150.00"), total.amount());
    }
}