package com.biblioteca.repository;

import com.biblioteca.model.TipoUsuario;
import com.biblioteca.model.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioRepositoryJdbc implements UsuarioRepository {

    private final Database db;

    public UsuarioRepositoryJdbc(Database db) {
        this.db = db;
    }

    @Override
    public Usuario salvar(Usuario u) {
        return u.getId() == null ? inserir(u) : atualizar(u);
    }

    private Usuario inserir(Usuario u) {
        String sql = "INSERT INTO usuario (nome, email, tipo) VALUES (?, ?, ?) RETURNING id";
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, u.getNome());
                ps.setString(2, u.getEmail());
                ps.setString(3, u.getTipo().name());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return u.getTipo().criar(rs.getLong("id"), u.getNome(), u.getEmail());
                }
            }
        });
    }

    private Usuario atualizar(Usuario u) {
        String sql = "UPDATE usuario SET nome = ?, email = ?, tipo = ? WHERE id = ?";
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, u.getNome());
                ps.setString(2, u.getEmail());
                ps.setString(3, u.getTipo().name());
                ps.setLong(4, u.getId());
                ps.executeUpdate();
                return u;
            }
        });
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id, nome, email, tipo FROM usuario WHERE id = ?")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Usuario> listarTodos() {
        return db.comConexao(c -> {
            List<Usuario> usuarios = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id, nome, email, tipo FROM usuario ORDER BY nome");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(mapear(rs));
                }
            }
            return usuarios;
        });
    }

    @Override
    public void remover(long id) {
        db.comConexao(c -> {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM usuario WHERE id = ?")) {
                ps.setLong(1, id);
                return ps.executeUpdate();
            }
        });
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return TipoUsuario.valueOf(rs.getString("tipo"))
                .criar(rs.getLong("id"), rs.getString("nome"), rs.getString("email"));
    }
}
