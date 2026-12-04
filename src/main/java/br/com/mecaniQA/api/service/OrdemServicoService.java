package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.OrdemServicoRequestDTO;
import br.com.mecaniQA.api.dto.OrdemServicoResponseDTO;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.OrdemServicoBuilder;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.exception.DadosInvalidosException;
import br.com.mecaniQA.api.repository.exception.OrdemServicoNaoEncontradaException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrdemServicoService {

    private final OrdemServicoRepository repository;

    public OrdemServicoService(OrdemServicoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OrdemServicoResponseDTO criar(OrdemServicoRequestDTO dto) {
        if (dto.getDescricaoProblema() == null || dto.getDescricaoProblema().isBlank()) {
            throw new DadosInvalidosException("A descrição do problema é obrigatória.");
        }

        OrdemServico os = new OrdemServicoBuilder()
                .comDescricao(dto.getDescricaoProblema())
                .comStatus(dto.getStatus() != null ? dto.getStatus() : "ABERTA")
                .comValorTotal(0.0)
                .build();

        os = repository.save(os);
        return converterParaResponse(os);
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponseDTO> listarTodas() {
        List<OrdemServicoResponseDTO> lista = new ArrayList<>();
        for (OrdemServico os : repository.findAll()) {
            lista.add(converterParaResponse(os));
        }
        return lista;
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponseDTO buscarPorId(Long id) {
        OrdemServico os = repository.findById(id)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(id));
        return converterParaResponse(os);
    }

    @Transactional
    public OrdemServicoResponseDTO atualizar(Long id, OrdemServicoRequestDTO dto) {
        OrdemServico os = repository.findById(id)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(id));

        if (dto.getDescricaoProblema() == null || dto.getDescricaoProblema().isBlank()) {
            throw new DadosInvalidosException("A descrição do problema é obrigatória.");
        }

        os.setDescricaoProblema(dto.getDescricaoProblema());
        os.setStatus(dto.getStatus());

        OrdemServico atualizada = repository.save(os);
        return converterParaResponse(atualizada);
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new OrdemServicoNaoEncontradaException(id);
        }
        repository.deleteById(id);
    }

    private OrdemServicoResponseDTO converterParaResponse(OrdemServico os) {
        OrdemServicoResponseDTO response = new OrdemServicoResponseDTO();
        response.setId(os.getId());
        response.setDescricaoProblema(os.getDescricaoProblema());
        response.setStatus(os.getStatus());
        response.setValorTotal(os.getValorTotal());
        return response;
    }
}