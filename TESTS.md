# MecâniQA API - Testes cURL

Este documento contém uma sequência de requisições cURL para testar todo o CRUD da API MecâniQA após a migração para Spring Data JPA.

**Base URL:** `http://localhost:8080`

---

## 1. PEÇAS (`/api/pecas`)

### 1.1 Criar uma peça
```bash
curl -X POST http://localhost:8080/api/pecas \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Filtro de Óleo",
    "codigoBarras": "7891234567890",
    "fornecedorMarca": "Mann Filter",
    "quantidadeEstoque": 50,
    "precoCusto": 25.00,
    "precoVenda": 45.00,
    "tamanho": "Padrão",
    "cor": "Amarelo",
    "categoria": "MOTOR"
  }'
```

### 1.2 Listar todas as peças
```bash
curl -X GET http://localhost:8080/api/pecas
```

### 1.3 Buscar peça por código
```bash
curl -X GET http://localhost:8080/api/pecas/1
```

### 1.4 Atualizar peça
```bash
curl -X PUT http://localhost:8080/api/pecas/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Filtro de Óleo Premium",
    "codigoBarras": "7891234567890",
    "fornecedorMarca": "Mann Filter",
    "quantidadeEstoque": 40,
    "precoCusto": 30.00,
    "precoVenda": 55.00,
    "tamanho": "Padrão",
    "cor": "Amarelo",
    "categoria": "MOTOR"
  }'
```

### 1.5 Excluir peça
```bash
curl -X DELETE http://localhost:8080/api/pecas/1
```

### 1.6 Testar validações (erro 400)
```bash
# Nome em branco
curl -X POST http://localhost:8080/api/pecas \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "",
    "codigoBarras": "7891234567891",
    "precoVenda": 10.00
  }'

# Código de barras duplicado
curl -X POST http://localhost:8080/api/pecas \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Outra Peça",
    "codigoBarras": "7891234567890",
    "precoVenda": 10.00
  }'

# Preço negativo
curl -X POST http://localhost:8080/api/pecas \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Peça Teste",
    "codigoBarras": "7891234567892",
    "precoVenda": -5.00
  }'
```

---

## 2. SERVIÇOS (`/api/servicos`)

### 2.1 Criar um serviço
```bash
curl -X POST http://localhost:8080/api/servicos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Troca de Óleo",
    "tempoEstimadoMinutos": 30,
    "custoTabelado": 80.00
  }'
```

### 2.2 Listar todos os serviços
```bash
curl -X GET http://localhost:8080/api/servicos
```

### 2.3 Buscar serviço por código
```bash
curl -X GET http://localhost:8080/api/servicos/1
```

### 2.4 Atualizar serviço
```bash
curl -X PUT http://localhost:8080/api/servicos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Troca de Óleo Completa",
    "tempoEstimadoMinutos": 45,
    "custoTabelado": 120.00
  }'
```

### 2.5 Excluir serviço
```bash
curl -X DELETE http://localhost:8080/api/servicos/1
```

### 2.6 Testar validações (erro 400)
```bash
# Nome em branco
curl -X POST http://localhost:8080/api/servicos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "",
    "tempoEstimadoMinutos": 30,
    "custoTabelado": 50.00
  }'

# Tempo inválido
curl -X POST http://localhost:8080/api/servicos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Serviço Teste",
    "tempoEstimadoMinutos": 0,
    "custoTabelado": 50.00
  }'
```

---

## 3. ORDENS DE SERVIÇO (`/ordens`)

### 3.1 Criar uma ordem de serviço
```bash
curl -X POST http://localhost:8080/ordens \
  -H "Content-Type: application/json" \
  -d '{
    "descricaoProblema": "Cliente relatou barulho no motor ao acelerar",
    "status": "ABERTA"
  }'
```

### 3.2 Listar todas as ordens de serviço
```bash
curl -X GET http://localhost:8080/ordens
```

### 3.3 Buscar ordem de serviço por ID
```bash
curl -X GET http://localhost:8080/ordens/1
```

### 3.4 Atualizar ordem de serviço
```bash
curl -X PUT http://localhost:8080/ordens/1 \
  -H "Content-Type: application/json" \
  -d '{
    "descricaoProblema": "Cliente relatou barulho no motor ao acelerar - diagnosticado: correia desgastada",
    "status": "EM_ANDAMENTO"
  }'
```

### 3.5 Excluir ordem de serviço
```bash
curl -X DELETE http://localhost:8080/ordens/1
```

### 3.6 Testar validações (erro 400)
```bash
# Descrição em branco
curl -X POST http://localhost:8080/ordens \
  -H "Content-Type: application/json" \
  -d '{
    "descricaoProblema": "",
    "status": "ABERTA"
  }'
```

---

## 4. TESTES DE ERRO 404 (Recurso não encontrado)

```bash
# Peça não existe
curl -X GET http://localhost:8080/api/pecas/999

# Serviço não existe
curl -X GET http://localhost:8080/api/servicos/999

# Ordem de serviço não existe
curl -X GET http://localhost:8080/ordens/999

# Atualizar peça inexistente
curl -X PUT http://localhost:8080/api/pecas/999 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Teste",
    "codigoBarras": "1234567890123",
    "precoVenda": 10.00
  }'

# Excluir peça inexistente
curl -X DELETE http://localhost:8080/api/pecas/999
```

---

## 5. FLUXO COMPLETO DE TESTE (Sugestão de ordem)

```bash
# 1. Criar peças
curl -X POST http://localhost:8080/api/pecas \
  -H "Content-Type: application/json" \
  -d '{"nome": "Pastilha de Freio", "codigoBarras": "1111111111111", "fornecedorMarca": "Bosch", "quantidadeEstoque": 20, "precoCusto": 80.00, "precoVenda": 150.00, "tamanho": "Dianteira", "cor": "Preto", "categoria": "FREIOS"}'

curl -X POST http://localhost:8080/api/pecas \
  -H "Content-Type: application/json" \
  -d '{"nome": "Vela de Ignição", "codigoBarras": "2222222222222", "fornecedorMarca": "NGK", "quantidadeEstoque": 100, "precoCusto": 15.00, "precoVenda": 35.00, "tamanho": "Padrão", "cor": "Branco", "categoria": "MOTOR"}'

# 2. Criar serviços
curl -X POST http://localhost:8080/api/servicos \
  -H "Content-Type: application/json" \
  -d '{"nome": "Revisão de Freios", "tempoEstimadoMinutos": 60, "custoTabelado": 200.00}'

curl -X POST http://localhost:8080/api/servicos \
  -H "Content-Type: application/json" \
  -d '{"nome": "Troca de Velas", "tempoEstimadoMinutos": 40, "custoTabelado": 150.00}'

# 3. Criar ordem de serviço
curl -X POST http://localhost:8080/ordens \
  -H "Content-Type: application/json" \
  -d '{"descricaoProblema": "Revisão completa de freios e troca de velas", "status": "ABERTA"}'

# 4. Listar tudo
curl -X GET http://localhost:8080/api/pecas
curl -X GET http://localhost:8080/api/servicos
curl -X GET http://localhost:8080/ordens

# 5. Atualizar status da ordem
curl -X PUT http://localhost:8080/ordens/1 \
  -H "Content-Type: application/json" \
  -d '{"descricaoProblema": "Revisão completa de freios e troca de velas", "status": "CONCLUIDA"}'

# 6. Verificar resultado final
curl -X GET http://localhost:8080/ordens/1
```

---

## 6. COLEÇÃO POSTMAN/INSOMNIA (JSON)

Para importar no Postman ou Insomnia, use o arquivo `MecaniQA API - OAT 1 - Palmas.postman_collection.json` que já existe no projeto, ou crie uma nova coleção com os endpoints acima.

---

## 7. VERIFICAÇÕES IMPORTANTES PÓS-MIGRAÇÃO

Após rodar os testes, verifique:

1. **Tabelas criadas automaticamente** (ddl-auto=update):
   - `peca`
   - `servico`
   - `ordem_servico`
   - `pedido`
   - `item_pedido`

2. **Relacionamentos funcionando**:
   - OrdemServico → Pedido (OneToMany)
   - Pedido → ItemPedido (OneToMany)
   - ItemPedido → Peca (ManyToOne)
   - ItemPedido → Servico (ManyToOne)

3. **Datas automáticas** (@PrePersist/@PreUpdate):
   - `data_cadastro` e `data_ultima_atualizacao` em `peca`
   - `data_criacao` e `data_ultima_atualizacao` em `servico`
   - `data_abertura` em `ordem_servico`

4. **Cascade e orphanRemoval**:
   - Ao excluir OrdemServico, Pedidos e Itens devem ser excluídos automaticamente
   - Ao excluir Pedido, Itens devem ser excluídos automaticamente

5. **Tratamento global de exceções**:
   - 400 para `DadosInvalidosException`
   - 404 para `*NaoEncontradaException`
   - 500 para erros genéricos
   - Payload JSON padronizado: `{"erro": "mensagem"}`

6. **Lazy Loading** (spring.jpa.open-in-view=false):
   - Relacionamentos LAZY não devem causar LazyInitializationException fora da transação
   - Controllers retornam DTOs para OrdemServico, evitando serialização de entidades completas