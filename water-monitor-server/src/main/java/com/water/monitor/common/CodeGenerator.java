package com.water.monitor.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class CodeGenerator {

    private static final DateTimeFormatter DAY_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private CodeGenerator() {
    }

    public static String next(String prefix) {
        String day = LocalDateTime.now().format(DAY_FMT);
        int random = ThreadLocalRandom.current().nextInt(100, 999);
        return prefix + day + random;
    }
}
