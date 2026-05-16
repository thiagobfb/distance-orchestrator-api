package com.example.orchestrator.client;

import com.example.orchestrator.dto.CepResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CepClient {

    private final RestClient restClient;

    public CepClient(@Qualifier("cepRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public CepResponse buscarPorCep(String cep) {
        return restClient.get()
                .uri("/cep/{cep}", cep)
                .retrieve()
                .body(CepResponse.class);
    }
}
