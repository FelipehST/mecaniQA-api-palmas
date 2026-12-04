package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.repository.ServicoRepository;
import br.com.mecaniQA.api.repository.exception.DadosInvalidosException;
import br.com.mecaniQA.api.repository.exception.ServicoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ServicoService {

    private final ServicoRepository repository;

    public ServicoService(ServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Servico salvar(Servico servico) {
        validarDados(servico);
        return repository.save(servico);
    }

    @Transactional(readOnly = true)
    public List<Servico> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Servico buscarPorCodigo(Long codigo) {
        return repository.findById(codigo)
                .orElseThrow(() -> new ServicoNaoEncontradoException(codigo));
    }

    @Transactional
    public Servico atualizar(Long codigo, Servico servico) {
        validarDados(servico);
        Servico existente = repository.findById(codigo)
                .orElseThrow(() -> new ServicoNaoEncontradoException(codigo));

        servico.setCodigo(codigo);
        servico.setDataCriacao(existente.getDataCriacao());
        return repository.save(servico);
    }

    @Transactional
    public void excluir(Long codigo) {
        if (!repository.existsById(codigo)) {
            throw new ServicoNaoEncontradoException(codigo);
        }
        repository.deleteById(codigo);
    }

    private void validarDados(Servico servico) {
        if (servico.getNome() == null || servico.getNome().isBlank()) {
            throw new DadosInvalidosException("O nome do serviço é obrigatório.");
        }
        if (servico.getTempoEstimadoMinutos() == null || servico.getTempoEstimadoMinutos() <= 0) {
            throw new DadosInvalidosException("O tempo estimado deve ser maior que zero.");
        }
    }
}