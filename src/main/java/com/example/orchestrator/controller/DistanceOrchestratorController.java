package com.example.orchestrator.controller;

import com.example.orchestrator.dto.OrchestratedDistanceResponse;
import com.example.orchestrator.service.DistanceOrchestratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api-com/orchestrator")
@Tag(name = "Orquestrador de Distância", description = "Orquestra chamadas aos microsserviços de CEP, geocoding e cálculo de distância")
public class DistanceOrchestratorController {

    private final DistanceOrchestratorService service;

    public DistanceOrchestratorController(DistanceOrchestratorService service) {
        this.service = service;
    }

    @GetMapping("/distance")
    @Operation(
            summary = "Calcula a distância entre dois CEPs",
            description = "Recebe dois CEPs, consulta os endereços, obtém as coordenadas geográficas de cada um e retorna a distância calculada entre eles."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Distância calculada com sucesso",
                    content = @Content(schema = @Schema(implementation = OrchestratedDistanceResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "CEP inválido ou parâmetro ausente",
                    content = @Content(schema = @Schema(example = "{\"erro\": \"CEP inválido: 1234. Deve conter exatamente 8 dígitos numéricos\"}"))
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "Falha ao chamar um microsserviço externo",
                    content = @Content(schema = @Schema(example = "{\"erro\": \"Falha ao chamar microsserviço externo: ...\"}"))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro inesperado no servidor",
                    content = @Content(schema = @Schema(example = "{\"erro\": \"Erro inesperado: ...\"}"))
            )
    })
    public ResponseEntity<OrchestratedDistanceResponse> calcularDistancia(
            @Parameter(description = "CEP de origem (8 dígitos numéricos, ex: 25020010)", example = "25020010", required = true)
            @RequestParam String cepOrigem,

            @Parameter(description = "CEP de destino (8 dígitos numéricos, ex: 01001000)", example = "01001000", required = true)
            @RequestParam String cepDestino) {

        OrchestratedDistanceResponse response = service.calcularDistancia(cepOrigem, cepDestino);
        return ResponseEntity.ok(response);
    }
}
