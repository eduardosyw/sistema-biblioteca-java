package com.biblioteca.repository;

import java.sql.SQLException;

@FunctionalInterface
public interface SqlFunction<T, R> {

    R aplicar(T valor) throws SQLException;
}
