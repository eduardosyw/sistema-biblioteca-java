package com.biblioteca.repository;

import com.biblioteca.model.Livro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LivroRepositoryJdbc implements LivroRepository {

    private static final String COLUNAS =
            "id, titulo, autor, isbn, exemplares_total, exemplares_disponiveis";

    private final Database db;

    public LivroRepositoryJdbc(Database db) {
        this.db = db;
    }

    @Override
    public Livro salvar(Livro livro) {
        return livro.getId() == null ? inserir(livro) : atualizar(livro);
    }

    private Livro inserir(Livro l) {
        String sql = "INSERT INTO livro (titulo, autor, isbn, exemplares_total, exemplares_disponiveis) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id";
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, l.getTitulo());
                ps.setString(2, l.getAutor());
                ps.setString(3, l.getIsbn());
                ps.setInt(4, l.getExemplaresTotal());
                ps.setInt(5, l.getExemplaresDisponiveis());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return new Livro(rs.getLong("id"), l.getTitulo(), l.getAutor(), l.getIsbn(),
                            l.getExemplaresTotal(), l.getExemplaresDisponiveis());
                }
            }
        });
    }

    private Livro atualizar(Livro l) {
        String sql = "UPDATE livro SET titulo = ?, autor = ?, isbn = ?, "
                + "exemplares_total = ?, exemplares_disponiveis = ? WHERE id = ?";
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, l.getTitulo());
                ps.setString(2, l.getAutor());
                ps.setString(3, l.getIsbn());
                ps.setInt(4, l.getExemplaresTotal());
                ps.setInt(5, l.getExemplaresDisponiveis());
                ps.setLong(6, l.getId());
                ps.executeUpdate();
                return l;
            }
        });
    }

    @Override
    public Optional<Livro> buscarPorId(Long id) {
        return buscar("SELECT " + COLUNAS + " FROM livro WHERE id = ?", id);
    }

    @Override
    public Optional<Livro> buscarPorIdComTravamento(long id) {
        return buscar("SELECT " + COLUNAS + " FROM livro WHERE id = ? FOR UPDATE", id);
    }

    private Optional<Livro> buscar(String sql, long id) {
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Livro> listarTodos() {
        return db.comConexao((Connection c) -> {
            List<Livro> livros = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT " + COLUNAS + " FROM livro ORDER BY titulo");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    livros.add(mapear(rs));
                }
            }
            return livros;
        });
    }

    @Override
    public void remover(long id) {
        db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM livro WHERE id = ?")) {
                ps.setLong(1, id);
                return ps.executeUpdate();
            }
        });
    }

    private Livro mapear(ResultSet rs) throws SQLException {
        return new Livro(rs.getLong("id"), rs.getString("titulo"), rs.getString("autor"),
                rs.getString("isbn"), rs.getInt("exemplares_total"), rs.getInt("exemplares_disponiveis"));
    }
}
