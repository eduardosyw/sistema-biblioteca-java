package com.biblioteca.repository;

import com.biblioteca.model.Multa;
import com.biblioteca.model.MultaDetalhada;

import java.util.List;

public interface MultaRepository extends Repository<Multa, Long> {

    boolean existeMultaPendenteDoUsuario(long usuarioId);

    List<MultaDetalhada> listarDetalhadas();
}
