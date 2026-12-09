package inf.carvalho.museutrezedemaio.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Noticia {

    private int id;
    private String titulo;
    private String resumo;
    private String texto;
    private String imagemCapa;

    private Categoria categoria;
    private Usuario autor;

    private LocalDateTime dataPublicacao;

    private StatusNoticia status;
    private boolean destaque;

    public Noticia() {}

    public Noticia(int id, String titulo, String resumo, String texto, String imagemCapa,
                   Categoria categoria, Usuario autor, LocalDateTime dataPublicacao, StatusNoticia status, boolean destaque) {
        this.id = id;
        this.titulo = titulo;
        this.resumo = resumo;
        this.texto = texto;
        this.imagemCapa = imagemCapa;
        this.categoria = categoria;
        this.autor = autor;
        this.dataPublicacao = dataPublicacao;
        this.status = status;
        this.destaque = destaque;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumo() {
        return resumo;
    }

    public void setResumo(String resumo) {
        this.resumo = resumo;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getImagemCapa() {
        return imagemCapa;
    }

    public void setImagemCapa(String imagemCapa) {
        this.imagemCapa = imagemCapa;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public LocalDateTime getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDateTime dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    public StatusNoticia getStatus() {
        return status;
    }

    public void setStatus(StatusNoticia status) {
        this.status = status;
    }

    public boolean isDestaque() {
        return destaque;
    }

    public void setDestaque(boolean destaque) {
        this.destaque = destaque;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Noticia noticia = (Noticia) o;
        return id == noticia.id && destaque == noticia.destaque && Objects.equals(titulo, noticia.titulo) && Objects.equals(resumo, noticia.resumo) && Objects.equals(texto, noticia.texto) && Objects.equals(imagemCapa, noticia.imagemCapa) && Objects.equals(categoria, noticia.categoria) && Objects.equals(autor, noticia.autor) && Objects.equals(dataPublicacao, noticia.dataPublicacao) && status == noticia.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, titulo, resumo, texto, imagemCapa, categoria, autor, dataPublicacao, status, destaque);
    }

    @Override
    public String toString() {
        return "Noticia{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", resumo='" + resumo + '\'' +
                ", texto='" + texto + '\'' +
                ", imagemCapa='" + imagemCapa + '\'' +
                ", categoria=" + categoria +
                ", autor=" + autor +
                ", dataPublicacao=" + dataPublicacao +
                ", status=" + status +
                ", destaque=" + destaque +
                '}';
    }
}
