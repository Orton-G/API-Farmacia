# Farmácia Recebimento — Spring Boot

Sistema REST que implementa o fluxo de recebimento de mercadorias conforme o diagrama BPMN,
com três raias: **Recebedor/Estoquista**, **Farmacêutico** e **Sistema/Integração**.

## Pré-requisitos

- Java 21+
- Maven 3.8+

## Como rodar

```bash
# Na raiz do projeto:
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.  
Console H2 (banco em memória): `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:farmaciadb`
- User: `sa` / senha: *(vazio)*

## Como rodar os testes

```bash
mvn test
```

---

## Endpoints

### Recebedor/Estoquista

#### `POST /api/recebimento` — Registrar chegada de mercadoria

```json
{
  "nomeProduto": "Dipirona 500mg",
  "numeroLote": "LOT-2024-001",
  "dataValidade": "2026-12-31",
  "numeroNotaFiscal": "NF-00123",
  "tipoProduto": "MEDICAMENTO_COMUM_MIP"
}
```

**Valores de `tipoProduto`:**
| Valor | Descrição |
|---|---|
| `MEDICAMENTO_COMUM_MIP` | MIP — vai para prateleiras/gaveteiros |
| `CONVENIENCIA_COSMETICOS` | Conveniência/Cosméticos — etiquetado em gavetas |
| `MEDICAMENTO_CONTROLADO` | Controlado — exige ação do farmacêutico |

Para MIP e Conveniência, o produto já fica `DISPONIVEL_PARA_VENDA` automaticamente.  
Para Controlado, fica aguardando o farmacêutico.

---

### Farmacêutico

#### `POST /api/recebimento/{id}/conferir-controlado`
Confere lote/validade e retém via para o SNGPC.

```json
{
  "observacoesFarmaceutico": "Via retida para SNGPC. Lote e validade conferidos."
}
```

#### `POST /api/recebimento/{id}/guardar-com-chave`
Guarda no armário com chave. Após isso, o sistema atualiza o saldo automaticamente.

*(sem corpo — só o ID na URL)*

---

### Consultas

| Método | URL | Descrição |
|---|---|---|
| GET | `/api/recebimento` | Listar todas as mercadorias |
| GET | `/api/recebimento/{id}` | Buscar por ID |
| GET | `/api/recebimento/status/{status}` | Filtrar por status |
| GET | `/api/recebimento/tipo/{tipo}` | Filtrar por tipo de produto |

**Valores de `status`:**
`MERCADORIA_CHEGOU`, `NOTA_FISCAL_REGISTRADA`, `LOTE_VALIDADE_CONFERIDOS`,
`ETIQUETADO_E_ARMAZENADO`, `CONFERIDO_PELO_FARMACEUTICO`, `GUARDADO_COM_CHAVE`, `DISPONIVEL_PARA_VENDA`

---

## Fluxo completo (exemplo com Postman/curl)

```bash
# 1. Registrar chegada de controlado
curl -X POST http://localhost:8080/api/recebimento \
  -H "Content-Type: application/json" \
  -d '{"nomeProduto":"Ritalina 10mg","numeroLote":"L001","dataValidade":"2026-06-01","numeroNotaFiscal":"NF-999","tipoProduto":"MEDICAMENTO_CONTROLADO"}'

# 2. Farmacêutico confere (use o id retornado, ex: 1)
curl -X POST http://localhost:8080/api/recebimento/1/conferir-controlado \
  -H "Content-Type: application/json" \
  -d '{"observacoesFarmaceutico":"Lote OK. Via retida SNGPC."}'

# 3. Guardar com chave
curl -X POST http://localhost:8080/api/recebimento/1/guardar-com-chave

# 4. Verificar status
curl http://localhost:8080/api/recebimento/1
```

---

## Estrutura do projeto

```
src/
├── main/java/com/farmacia/recebimento/
│   ├── RecebimentoApplication.java       ← ponto de entrada
│   ├── controller/
│   │   ├── RecebimentoController.java    ← endpoints REST
│   │   └── GlobalExceptionHandler.java  ← tratamento de erros
│   ├── service/
│   │   └── RecebimentoService.java      ← lógica do fluxo BPMN
│   ├── model/
│   │   └── Mercadoria.java              ← entidade JPA
│   ├── repository/
│   │   └── MercadoriaRepository.java    ← acesso ao banco
│   ├── dto/
│   │   └── MercadoriaDTO.java           ← objetos de entrada/saída
│   └── enums/
│       ├── TipoProduto.java             ← tipos de produto
│       └── StatusRecebimento.java       ← etapas do fluxo
└── test/
    └── RecebimentoApplicationTests.java ← testes dos 3 fluxos
```
