package com.bip.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para transferência entre benefícios")
public class TransferenciaDTO {

    @NotNull(message = "ID de origem é obrigatório")
    @Schema(description = "ID do benefício de origem", example = "1", required = true)
    private Long origemId;

    @NotNull(message = "ID de destino é obrigatório")
    @Schema(description = "ID do benefício de destino", example = "2", required = true)
    private Long destinoId;

    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
    @Schema(description = "Valor a ser transferido", example = "100.00", required = true)
    private BigDecimal valor;
}
