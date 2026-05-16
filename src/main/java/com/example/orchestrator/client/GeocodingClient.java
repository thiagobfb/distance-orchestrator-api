package com.example.orchestrator.client;

import com.example.orchestrator.dto.CepResponse;
import com.example.orchestrator.dto.CoordinateResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GeocodingClient {

    private final RestClient restClient;

    public GeocodingClient(@Qualifier("geocodingRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public CoordinateResponse buscarCoordenadas(CepResponse endereco) {
        return restClient.get()
                .uri("/api/geocoding/search?street={street}&city={city}&state={state}",
                        endereco.street(), endereco.city(), endereco.state())
                .retrieve()
                .body(CoordinateResponse.class);
    }
}
