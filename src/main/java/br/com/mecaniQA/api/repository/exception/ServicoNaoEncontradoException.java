package br.com.mecaniQA.api.repository.exception;

public class ServicoNaoEncontradoException extends RuntimeException {
    public ServicoNaoEncontradoException(Long codigo) {
        super("Serviço não encontrado com o código: " + codigo);
    }
}