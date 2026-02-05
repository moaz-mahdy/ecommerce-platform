package com.ecommerce.modules.order.domain.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class OrderNumberGenerator {

    private static final String PREFIX = "ORD";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private OrderNumberGenerator() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String generate() {
        String datePart = LocalDateTime.now().format(DATE_FORMATTER);
        String randomPart = generateRandomNumber(5);

        return String.format("%s-%s-%s", PREFIX, datePart, randomPart);
    }

    public static String generateWithDate(LocalDateTime dateTime) {
        String datePart = dateTime.format(DATE_FORMATTER);
        String randomPart = generateRandomNumber(5);

        return String.format("%s-%s-%s", PREFIX, datePart, randomPart);
    }

    private static String generateRandomNumber(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }

        int min = (int) Math.pow(10, length - 1);
        int max = (int) Math.pow(10, length) - 1;
        int random = ThreadLocalRandom.current().nextInt(min, max + 1);

        return String.valueOf(random);
    }

    public static boolean isValid(String orderNumber) {
        if (orderNumber == null || orderNumber.isBlank()) {
            return false;
        }

        String pattern = "^ORD-\\d{8}-\\d{5}$";
        return orderNumber.matches(pattern);
    }

    public static LocalDateTime extractDate(String orderNumber) {
        if (!isValid(orderNumber)) {
            throw new IllegalArgumentException("Invalid order number format: " + orderNumber);
        }

        String datePart = orderNumber.substring(4, 12);

        return LocalDateTime.parse(datePart + "0000",
                DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
    }
}
