package com.tom.xmprov2.utils;

public class UserContext {

    //线程池
    private static final ThreadLocal<Long> TL = new ThreadLocal<>();

    public static void set(Long userId) {
        TL.set(userId);
    }

    public static Long get() {
        return TL.get();
    }

    public static void remove() {
        TL.remove();
    }
}
