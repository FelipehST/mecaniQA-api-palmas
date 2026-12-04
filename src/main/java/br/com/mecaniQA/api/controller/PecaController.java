package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.service.PecaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pecas")
public class PecaController {

    private final PecaService service;

    public PecaController(PecaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Peca> cadastrar(@RequestBody Peca peca) {
        Peca novaPeca = service.salvar(peca);
        return ResponseEntity.status(HttpStatus.CREATED).body(novaPeca);
    }

    @GetMapping
    public ResponseEntity<List<Peca>> listar() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<Peca> buscar(@PathVariable Long codigo) {
        return ResponseEntity.ok(service.buscarPorCodigo(codigo));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<Peca> atualizar(@PathVariable Long codigo, @RequestBody Peca peca) {
        Peca atualizada = service.atualizar(codigo, peca);
        return ResponseEntity.ok(atualizada);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> excluir(@PathVariable Long codigo) {
        service.excluir(codigo);
        return ResponseEntity.noContent().build();
    }
}