package com.biblioteca.config;

public record Config(String dbUrl, String dbUser, String dbPassword, int porta) {

    public static Config doAmbiente() {
        return new Config(
                env("DB_URL", "jdbc:postgresql://localhost:5432/biblioteca"),
                env("DB_USER", "biblioteca"),
                env("DB_PASSWORD", "biblioteca"),
                Integer.parseInt(env("PORT", "7070")));
    }

    private static String env(String nome, String padrao) {
        String valor = System.getenv(nome);
        return (valor == null || valor.isBlank()) ? padrao : valor;
    }
}
