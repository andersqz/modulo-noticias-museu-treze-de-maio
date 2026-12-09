
package inf.carvalho.museutrezedemaio.repository;

import inf.carvalho.museutrezedemaio.config.Conexao;
import inf.carvalho.museutrezedemaio.model.Noticia;
import inf.carvalho.museutrezedemaio.model.StatusNoticia;
import inf.carvalho.museutrezedemaio.model.Categoria;
import inf.carvalho.museutrezedemaio.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NoticiaRepository {

    Conexao conexao;
    Connection conn;

    public NoticiaRepository() {
        conexao = new Conexao();
        conn = conexao.getConexao();
    }

    public void inserir(Noticia n) {

        String query = "INSERT INTO noticias (titulo, resumo, texto, imagem_capa, status, destaque, data_publicacao, categoria_id, autor_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, n.getTitulo());
            stmt.setString(2, n.getResumo());
            stmt.setString(3, n.getTexto());
            stmt.setString(4, n.getImagemCapa());
            stmt.setString(5, n.getStatus().name());
            stmt.setBoolean(6, n.isDestaque());
            stmt.setObject(7, n.getDataPublicacao());
            stmt.setInt(8, n.getCategoria().getId());
            stmt.setInt(9, n.getAutor().getId());

            stmt.execute();

        } catch (SQLException e) {
            System.out.println("Erro ao inserir notícia! " + e.getMessage());
        }
    }

    public List<Noticia> listarTodos() {

        String query = "SELECT * FROM noticias";
        List<Noticia> listaNoticias = new ArrayList<>();

        try {
            PreparedStatement stmt = conn.prepareStatement(
                    query,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE
            );

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                Categoria categoria = new CategoriaRepository().buscarPorId(rs.getInt("categoria_id"));
                Usuario autor = new UsuarioRepository().buscarPorId(rs.getInt("autor_id"));

                Noticia noticia = new Noticia(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("resumo"),
                        rs.getString("texto"),
                        rs.getString("imagem_capa"),
                        categoria,
                        autor,
                        rs.getObject("data_publicacao", LocalDateTime.class),
                        StatusNoticia.valueOf(rs.getString("status")),
                        rs.getBoolean("destaque")
                );

                listaNoticias.add(noticia);
            }

            return listaNoticias;

        } catch (SQLException e) {
            System.out.println("Erro ao listar notícias! " + e.getMessage());
            return null;
        }
    }

    public Noticia buscarPorId(int id) {

        String query = "SELECT * FROM noticias WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(
                    query,
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE
            );

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                Categoria categoria = new CategoriaRepository().buscarPorId(rs.getInt("categoria_id"));
                Usuario autor = new UsuarioRepository().buscarPorId(rs.getInt("autor_id"));

                return new Noticia(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("resumo"),
                        rs.getString("texto"),
                        rs.getString("imagem_capa"),
                        categoria,
                        autor,
                        rs.getObject("data_publicacao", LocalDateTime.class),
                        StatusNoticia.valueOf(rs.getString("status")),
                        rs.getBoolean("destaque")
                );
            }

            return null;

        } catch (SQLException e) {
            System.out.println("Erro ao buscar notícia ID: " + id + " Erro: " + e.getMessage());
            return null;
        }
    }

    public void editar(Noticia n) {

        String query = "UPDATE noticias SET titulo = ?, resumo = ?, texto = ?, imagem_capa = ?, status = ?, destaque = ?, data_publicacao = ?, categoria_id = ?, autor_id = ? WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setString(1, n.getTitulo());
            stmt.setString(2, n.getResumo());
            stmt.setString(3, n.getTexto());
            stmt.setString(4, n.getImagemCapa());
            stmt.setString(5, n.getStatus().name());
            stmt.setBoolean(6, n.isDestaque());
            stmt.setObject(7, n.getDataPublicacao());
            stmt.setInt(8, n.getCategoria().getId());
            stmt.setInt(9, n.getAutor().getId());
            stmt.setInt(10, n.getId());

            stmt.execute();

        } catch (SQLException e) {
            System.out.println("Erro ao editar notícia! " + e.getMessage());
        }
    }

    public void excluir(int id) {

        String query = "DELETE FROM noticias WHERE id = ?";

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            stmt.setInt(1, id);
            stmt.execute();

        } catch (SQLException e) {
            System.out.println("Erro ao excluir notícia! " + e.getMessage());
        }
    }


    private List<Noticia> executarConsultaLista(String query, Integer categoriaId, String palavra) {

        List<Noticia> listaNoticias = new ArrayList<>();

        try {
            PreparedStatement stmt = conn.prepareStatement(query);

            // se a consulta for por categoria
            if (categoriaId != null) {
                stmt.setInt(1, categoriaId);
            }

            // se a consulta for por palavra
            if (palavra != null) {
                String termo = "%" + palavra.trim() + "%";

                stmt.setString(1, termo);
                stmt.setString(2, termo);
                stmt.setString(3, termo);
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {

                Categoria categoria = new CategoriaRepository().buscarPorId(rs.getInt("categoria_id"));
                Usuario autor = new UsuarioRepository().buscarPorId(rs.getInt("autor_id"));

                Noticia noticia = new Noticia(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("resumo"),
                        rs.getString("texto"),
                        rs.getString("imagem_capa"),
                        categoria,
                        autor,
                        rs.getObject("data_publicacao", LocalDateTime.class),
                        StatusNoticia.valueOf(rs.getString("status")),
                        rs.getBoolean("destaque")
                );

                listaNoticias.add(noticia);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao consultar notícias! " + e.getMessage());
        }

        return listaNoticias;
    }


    public List<Noticia> listarPublicadas() {

        String query = "SELECT * FROM noticias WHERE status = 'PUBLICADA' ORDER BY destaque DESC, data_publicacao DESC";

        return executarConsultaLista(query, null, null);
    }

    public List<Noticia> listarDestaques() {

        String query = "SELECT * FROM noticias WHERE status = 'PUBLICADA' AND destaque = TRUE ORDER BY data_publicacao DESC";

        return executarConsultaLista(query, null, null);
    }

    public List<Noticia> buscarPorCategoria(int id) {

        String query = "SELECT * FROM noticias WHERE status = 'PUBLICADA' AND categoria_id = ? ORDER BY data_publicacao DESC";

        return executarConsultaLista(query, id, null);
    }

    public List<Noticia> buscarPorPalavra(String palavra) {

        if (palavra == null || palavra.isBlank()) {
            return new ArrayList<>();
        }

        String query = "SELECT * FROM noticias WHERE status = 'PUBLICADA' AND (titulo LIKE ? OR resumo LIKE ? OR texto LIKE ?) ORDER BY data_publicacao DESC";

        return executarConsultaLista(query, null, palavra);
    }

}
