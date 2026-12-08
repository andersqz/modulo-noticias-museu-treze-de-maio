package inf.carvalho.museutrezedemaio.model;

import java.time.LocalDateTime;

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
}
