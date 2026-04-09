package com.sofka.reservas.api.utils;

public final class TestEnvironment {
    public static final String API_BASE_URL = System.getProperty("api.base.url", "http://localhost:8080");
    public static final String USER_PASSWORD = System.getProperty("api.user.password", "Sofka123");
    public static final String ADMIN_EMAIL = System.getProperty("api.admin.email", "prueba.admin@demo.com");
    public static final String ADMIN_PASSWORD = System.getProperty("api.admin.password", "admin123");

    private TestEnvironment() {
    }
}
