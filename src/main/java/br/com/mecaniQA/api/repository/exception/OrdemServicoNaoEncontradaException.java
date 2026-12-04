package br.com.mecaniQA.api.repository.exception;

public class OrdemServicoNaoEncontradaException extends RuntimeException {
    public OrdemServicoNaoEncontradaException(Long id) {
        super("Ordem de Serviço não encontrada com o ID: " + id);
    }
}