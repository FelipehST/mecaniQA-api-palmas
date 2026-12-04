package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.exception.DadosInvalidosException;
import br.com.mecaniQA.api.repository.exception.PecaNaoEncontradaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PecaService {

    private final PecaRepository repository;

    public PecaService(PecaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Peca salvar(Peca peca) {
        validarDados(peca);
        if (repository.existsByCodigoBarras(peca.getCodigoBarras())) {
            throw new DadosInvalidosException("Já existe uma peça cadastrada com este código de barras.");
        }
        return repository.save(peca);
    }

    @Transactional(readOnly = true)
    public List<Peca> listarTodas() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Peca buscarPorCodigo(Long codigo) {
        return repository.findById(codigo)
                .orElseThrow(() -> new PecaNaoEncontradaException(codigo));
    }

    @Transactional
    public Peca atualizar(Long codigo, Peca peca) {
        validarDados(peca);
        Peca existente = repository.findById(codigo)
                .orElseThrow(() -> new PecaNaoEncontradaException(codigo));

        if (!existente.getCodigoBarras().equals(peca.getCodigoBarras())
                && repository.existsByCodigoBarras(peca.getCodigoBarras())) {
            throw new DadosInvalidosException("Já existe uma peça cadastrada com este código de barras.");
        }

        peca.setCodigo(codigo);
        peca.setDataCadastro(existente.getDataCadastro());
        return repository.save(peca);
    }

    @Transactional
    public void excluir(Long codigo) {
        if (!repository.existsById(codigo)) {
            throw new PecaNaoEncontradaException(codigo);
        }
        repository.deleteById(codigo);
    }

    private void validarDados(Peca peca) {
        if (peca.getNome() == null || peca.getNome().isBlank()) {
            throw new DadosInvalidosException("O nome da peça é obrigatório.");
        }
        if (peca.getCodigoBarras() == null || peca.getCodigoBarras().isBlank()) {
            throw new DadosInvalidosException("O código de barras é obrigatório.");
        }
        if (peca.getPrecoVenda() == null || peca.getPrecoVenda() < 0) {
            throw new DadosInvalidosException("O preço de venda não pode ser nulo ou negativo.");
        }
    }
}