package com.example.orchestrator.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

// Adjust field names with @JsonProperty if the CEP API returns different keys
public record CepResponse(
        String cep,

        @JsonProperty("logradouro")
        String street,

        @JsonProperty("localidade")
        String city,

        @JsonProperty("uf")
        String state
) {}
