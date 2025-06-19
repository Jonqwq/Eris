package org.eris.utils;

import java.util.concurrent.ThreadLocalRandom;

public final class StringUtils {
    public static String replace(String s2, Object ... o2) {
        for (int i = 0; i < o2.length; ++i) {
            s2 = s2.replace(StringUtils.build("{", i, "}"), o2[i].toString());
        }
        return s2;
    }

    public static String build(Object ... objects) {
        StringBuilder stringBuilder = new StringBuilder();
        for (Object o2 : objects) {
            stringBuilder.append(o2);
        }
        return stringBuilder.toString();
    }

    public static String randomString(String pool, int length) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < length; ++i) {
            builder.append(pool.charAt(ThreadLocalRandom.current().nextInt(0, pool.length())));
        }
        return builder.toString();
    }

    public static boolean isNullOrEmpty(String s2) {
        return s2 == null || s2.isEmpty();
    }
}

