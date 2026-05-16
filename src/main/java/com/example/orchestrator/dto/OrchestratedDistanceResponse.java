package com.example.orchestrator.dto;

public record OrchestratedDistanceResponse(
        String cepOrigem,
        String cepDestino,
        CepResponse enderecoOrigem,
        CepResponse enderecoDestino,
        CoordinateResponse coordenadaOrigem,
        CoordinateResponse coordenadaDestino,
        DistanceResponse distancia
) {}
