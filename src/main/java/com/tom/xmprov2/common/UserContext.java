package com.tom.xmprov2.common;

public class UserContext {

    //线程池

    //ThreadLocal盒子
    private static final ThreadLocal<Integer> TL = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void set(Integer userId, String role) {
        TL.set(userId);
        ROLE.set(role);
    }
    public static Integer get() { return TL.get(); }
    public static String getRole() { return ROLE.get(); }
    public static void remove() { TL.remove(); ROLE.remove(); }

}

