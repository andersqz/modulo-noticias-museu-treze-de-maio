package inf.carvalho.museutrezedemaio.service;

import inf.carvalho.museutrezedemaio.model.Categoria;
import inf.carvalho.museutrezedemaio.repository.CategoriaRepository;

import java.util.List;

public class CategoriaService {

    private final CategoriaRepository categoriaRepository;


    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public void cadastrar(Categoria categoria) {

        validarCategoria(categoria);

        if (categoriaRepository.existeNome(categoria.getNome().trim())) {
            throw new IllegalArgumentException("Já existe uma categoria com esse nome!");
        }

        categoriaRepository.inserir(categoria);
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.listarTodas();
    }

    public Categoria buscarPorId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID da categoria inválido!");
        }

        Categoria categoria = categoriaRepository.buscarPorId(id);

        if (categoria == null) {
            throw new IllegalArgumentException("Categoria não encontrada!");
        }

        return categoria;
    }


    public void editar(Categoria categoria) {

        validarCategoria(categoria);

        if (categoria.getId() <= 0) {
            throw new IllegalArgumentException("ID da categoria inválido!");
        }

        Categoria categoriaExistente = categoriaRepository.buscarPorId(categoria.getId());

        if (categoriaExistente == null) {
            throw new IllegalArgumentException("Categoria não encontrada!");
        }

        String nomeAtual = categoriaExistente.getNome().trim();
        String novoNome = categoria.getNome().trim();

        // verifica duplicidade somente se o nome foi alterado
        if (!nomeAtual.equalsIgnoreCase(novoNome) && categoriaRepository.existeNome(novoNome)) {
            throw new IllegalArgumentException("Já existe outra categoria com esse nome!");
        }

        categoriaRepository.editar(categoria);
    }

    public void excluir(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException("ID da categoria inválido!");
        }

        Categoria categoria = categoriaRepository.buscarPorId(id);

        if (categoria == null) {
            throw new IllegalArgumentException("Categoria não encontrada!");
        }

        categoriaRepository.excluir(id);
    }

    private void validarCategoria(Categoria categoria) {

        if (categoria == null) {
            throw new IllegalArgumentException("A categoria não pode ser nula!");
        }

        if (categoria.getNome() == null || categoria.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório!");
        }
    }
}
