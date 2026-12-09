package inf.carvalho.museutrezedemaio.repository;

import inf.carvalho.museutrezedemaio.config.Conexao;
import inf.carvalho.museutrezedemaio.model.Perfil;
import inf.carvalho.museutrezedemaio.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UsuarioRepository {

    Conexao conexao;
    Connection conn;

    public UsuarioRepository() {
        conexao = new Conexao();
        conn = conexao.getConexao();
    }

    public void inserir(Usuario u) {

        String query = "INSERT INTO usuarios (nome, email, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, u.getNome());
            stmt.setString(2, u.getEmail());
            stmt.setString(3, u.getSenhaHash());
            stmt.setString(4, u.getPerfil().name());
            stmt.setBoolean(5, u.getAtivo());

            stmt.execute();

        } catch (SQLException e) {
            System.out.println("Erro ao inserir usuário! " + e.getMessage());
        }
    }


    public List<Usuario> listarTodos() {

        String query = "SELECT * FROM usuarios";
        List<Usuario> listaUsuarios = new ArrayList<>();

        try {

            PreparedStatement stmt = conn.prepareStatement(query,  ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                listaUsuarios.add(new Usuario(rs.getInt("id"), rs.getString("nome"), rs.getString("email"), rs.getString("senha_hash"), Perfil.valueOf(rs.getString("perfil")), rs.getBoolean("ativo"), rs.getObject("criado_em", LocalDateTime.class)));
            }

            return listaUsuarios;

        } catch (SQLException e) {
            System.out.println("Erro ao listar usuários! " + e.getMessage());
            return null;
        }
    }


    public Usuario buscarPorId(int id) {

        String query = "SELECT * FROM usuarios WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Usuario(rs.getInt("id"), rs.getString("nome"), rs.getString("email"), rs.getString("senha_hash"),
                        Perfil.valueOf(rs.getString("perfil")), rs.getBoolean("ativo"), rs.getObject("criado_em", LocalDateTime.class));
            }

            return null;

        } catch (SQLException e) {
            System.out.println("Erro ao buscar usuário ID: " + id + " Erro: " + e.getMessage());
            return null;
        }
    }


    public void editar(Usuario u) {

        String query = "UPDATE usuarios SET nome = ?, email = ? WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, u.getNome());
            stmt.setString(2, u.getEmail());
            stmt.setInt(3, u.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erro ao editar usuário! " + e.getMessage());
        }
    }

    public void excluir(int id) {

        String query = "DELETE FROM usuarios WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setInt(1, id);
            stmt.execute();
        } catch (SQLException e) {
            System.out.println("Erro ao excluir usuário! " + e.getMessage());
        }
    }

    public void alterarSenha(int id, String senhaHash) {

        String query = "UPDATE usuarios SET senha_hash = ? WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, senhaHash);
            stmt.setInt(2, id);

            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erro ao alterar senha!");
        }
    }

    /** melhorar todos os metodos de todos os repositorios para usar try-with-resources como esse abaixo
    public Usuario buscarPorEmail(String email) {
        String query = "SELECT * FROM usuarios WHERE email = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getString("email"),
                            rs.getString("senha_hash"),
                            Perfil.valueOf(rs.getString("perfil")),
                            rs.getBoolean("ativo"),
                            rs.getObject("criado_em", LocalDateTime.class)
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar e-mail no banco: " + e.getMessage());
        }

        return null;
    }**/

    public Usuario buscarPorEmail(String email) {

        String query = "SELECT * FROM usuarios WHERE email = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, email);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Usuario(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("email"),
                        rs.getString("senha_hash"),
                        Perfil.valueOf(rs.getString("perfil")),
                        rs.getBoolean("ativo"),
                        rs.getObject("criado_em", LocalDateTime.class)
                );
            }

            return null;

        } catch (SQLException e) {
            System.out.println("Erro ao buscar usuário por email! " + e.getMessage());
            return null;
        }
    }

    public void alterarStatus(int id, boolean ativo) {

        String query = "UPDATE usuarios SET ativo = ? WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setBoolean(1, ativo);
            stmt.setInt(2, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao alterar status! " + e.getMessage());
        }
    }
}
