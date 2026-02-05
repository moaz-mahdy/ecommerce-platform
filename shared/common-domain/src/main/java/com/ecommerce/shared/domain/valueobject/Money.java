package com.ecommerce.shared.domain.valueobject;

import com.ecommerce.shared.domain.model.ValueObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public record Money(BigDecimal amount, Currency currency) implements ValueObject {

    public static final Currency EGP = Currency.getInstance("EGP");
    public static final Currency USD = Currency.getInstance("USD");

    public Money {
        if (amount == null) {
            throw new IllegalArgumentException("The amount cannot be null");
        }
        if (currency == null) {
            throw new IllegalArgumentException("The currency cannot be null");
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money egp(BigDecimal amount) {
        return new Money(amount, EGP);
    }

    public static Money usd(BigDecimal amount) {
        return new Money(amount, USD);
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "You can't collect different currencies: " +
                            this.currency.getCurrencyCode() + " , " +
                            other.currency.getCurrencyCode()
            );
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money subtract(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("You can't offer different currencies");
        }
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    public Money multiply(int quantity) {
        return new Money(
                this.amount.multiply(BigDecimal.valueOf(quantity)),
                this.currency
        );
    }

    public boolean isPositive() {
        return this.amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isGreaterThan(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("You can't compare different currencies");
        }
        return this.amount.compareTo(other.amount) > 0;
    }

    public String format() {
        return String.format("%s %.2f", currency.getCurrencyCode(), amount);
    }

    @Override
    public String toString() {
        return format();
    }
}