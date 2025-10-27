package com.bip.controller;

import com.bip.dto.BeneficioDTO;
import com.bip.dto.TransferenciaDTO;
import com.bip.service.BeneficioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/beneficios")
@Validated
@Tag(name = "Benefícios", description = "Endpoints para gerenciamento de benefícios")
public class BeneficioController {

    @Autowired
    private BeneficioService service;

    @PostMapping
    @Operation(summary = "Criar novo benefício", description = "Cria um novo benefício no sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Benefício criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<BeneficioDTO> criar(@Valid @RequestBody BeneficioDTO dto) {
        log.info("POST /beneficios - Criar: {}", dto);
        BeneficioDTO criado = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar benefício por ID", description = "Retorna um benefício específico")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Benefício encontrado"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado")
    })
    public ResponseEntity<BeneficioDTO> buscarPorId(@PathVariable Long id) {
        log.info("GET /beneficios/{} - Buscar", id);
        BeneficioDTO dto = service.buscarPorId(id);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    @Operation(summary = "Listar todos os benefícios", description = "Retorna lista de todos os benefícios")
    @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    public ResponseEntity<List<BeneficioDTO>> listarTodos() {
        log.info("GET /beneficios - Listar todos");
        List<BeneficioDTO> lista = service.listarTodos();
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar benefício", description = "Atualiza dados de um benefício existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Benefício atualizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos")
    })
    public ResponseEntity<BeneficioDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody BeneficioDTO dto) {
        log.info("PUT /beneficios/{} - Atualizar: {}", id, dto);
        BeneficioDTO atualizado = service.atualizar(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar benefício", description = "Remove um benefício do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Benefício deletado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado")
    })
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        log.info("DELETE /beneficios/{} - Deletar", id);
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/transferir")
    @Operation(summary = "Transferir saldo", description = "Transfere saldo entre dois benefícios")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transferência realizada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou saldo insuficiente"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado")
    })
    public ResponseEntity<Void> transferir(@Valid @RequestBody TransferenciaDTO dto) {
        log.info("POST /beneficios/transferir - Transferência: {}", dto);
        service.transferir(dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/saldo")
    @Operation(summary = "Consultar saldo", description = "Retorna o saldo de um benefício")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Saldo retornado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado")
    })
    public ResponseEntity<BigDecimal> consultarSaldo(@PathVariable Long id) {
        log.info("GET /beneficios/{}/saldo - Consultar saldo", id);
        BigDecimal saldo = service.consultarSaldo(id);
        return ResponseEntity.ok(saldo);
    }
}
