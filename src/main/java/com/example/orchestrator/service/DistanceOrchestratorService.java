package com.example.orchestrator.service;

import com.example.orchestrator.client.CepClient;
import com.example.orchestrator.client.DistanceClient;
import com.example.orchestrator.client.GeocodingClient;
import com.example.orchestrator.dto.CepResponse;
import com.example.orchestrator.dto.CoordinateResponse;
import com.example.orchestrator.dto.DistanceResponse;
import com.example.orchestrator.dto.OrchestratedDistanceResponse;
import org.springframework.stereotype.Service;

@Service
public class DistanceOrchestratorService {

    private final CepClient cepClient;
    private final GeocodingClient geocodingClient;
    private final DistanceClient distanceClient;

    public DistanceOrchestratorService(CepClient cepClient,
                                       GeocodingClient geocodingClient,
                                       DistanceClient distanceClient) {
        this.cepClient = cepClient;
        this.geocodingClient = geocodingClient;
        this.distanceClient = distanceClient;
    }

    public OrchestratedDistanceResponse calcularDistancia(String cepOrigem, String cepDestino) {
        validarCep(cepOrigem);
        validarCep(cepDestino);

        CepResponse enderecoOrigem = cepClient.buscarPorCep(cepOrigem);
        CepResponse enderecoDestino = cepClient.buscarPorCep(cepDestino);

        CoordinateResponse coordenadaOrigem = geocodingClient.buscarCoordenadas(enderecoOrigem);
        CoordinateResponse coordenadaDestino = geocodingClient.buscarCoordenadas(enderecoDestino);

        DistanceResponse distancia = distanceClient.calcular(coordenadaOrigem, coordenadaDestino);

        return new OrchestratedDistanceResponse(
                cepOrigem,
                cepDestino,
                enderecoOrigem,
                enderecoDestino,
                coordenadaOrigem,
                coordenadaDestino,
                distancia
        );
    }

    private void validarCep(String cep) {
        if (cep == null || cep.isBlank()) {
            throw new IllegalArgumentException("CEP não pode ser vazio");
        }
        if (!cep.matches("\\d{8}")) {
            throw new IllegalArgumentException("CEP inválido: " + cep + ". Deve conter exatamente 8 dígitos numéricos");
        }
    }
}
