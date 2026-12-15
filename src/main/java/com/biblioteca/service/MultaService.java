package com.biblioteca.service;

import com.biblioteca.exception.EntidadeNaoEncontradaException;
import com.biblioteca.model.Multa;
import com.biblioteca.model.MultaDetalhada;
import com.biblioteca.repository.MultaRepository;

import java.util.List;

public class MultaService {

    private final MultaRepository multas;

    public MultaService(MultaRepository multas) {
        this.multas = multas;
    }

    public List<MultaDetalhada> listar() {
        return multas.listarDetalhadas();
    }

    public Multa pagar(long id) {
        Multa multa = multas.buscarPorId(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Multa", id));
        multa.pagar();
        return multas.salvar(multa);
    }
}
