package com.biblioteca.repository;

import java.util.function.Supplier;

public interface Transacao {

    <T> T executar(Supplier<T> acao);
}
