package inf.carvalho.museutrezedemaio.repository;

import inf.carvalho.museutrezedemaio.config.Conexao;
import inf.carvalho.museutrezedemaio.model.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CategoriaRepository {

    Conexao conexao;
    Connection conn;

    public CategoriaRepository() throws SQLException {
        conexao = new Conexao();
        conn = conexao.getConexao();
    }

    public void inserir(Categoria c) {

        String query = "INSERT INTO categorias (nome, descricao) VALUES (?, ?)";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, c.getNome());
            stmt.setString(2, c.getDescricao());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao inserir categoria! " + e.getMessage());
        }
    }

    public Categoria buscarPorId(int id) {

        String query = "SELECT * FROM categorias WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Categoria(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("descricao")
                );
            }

            return null;

        } catch (SQLException e) {
            System.out.println("Erro ao buscar categoria por id! " + e.getMessage());
            return null;
        }
    }

    public List<Categoria> listarTodas() {

        String query = "SELECT * FROM categorias";
        List<Categoria> listaCategorias = new ArrayList<>();

        try {

            PreparedStatement stmt = conn.prepareStatement(query, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                listaCategorias.add(new Categoria(rs.getInt("id"), rs.getString("nome"), rs.getString("descricao")));
            }

            return listaCategorias;

        } catch (SQLException e) {
            System.out.println("Erro ao listar categorias! " + e.getMessage());
            return null;
        }
    }


    public void editar(Categoria c) {

        String query = "UPDATE categorias SET nome = ?, descricao = ? WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, c.getNome());
            stmt.setString(2, c.getDescricao());
            stmt.setInt(3, c.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao editar categoria! " + e.getMessage());
        }
    }

    public void excluir(int id) {

        String query = "DELETE FROM categorias WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erro ao excluir categoria! " + e.getMessage());
        }
    }

    public boolean existeNome(String nome) {

        String query = "SELECT COUNT(*) FROM categorias WHERE nome = ?";

        try {

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, nome);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Erro ao verificar existencia de categoria! " + e.getMessage());
            return false;
        }

        return false;
    }

}
