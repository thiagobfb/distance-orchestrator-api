package com.example.orchestrator.client;

import com.example.orchestrator.dto.CoordinateResponse;
import com.example.orchestrator.dto.DistanceResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DistanceClient {

    private final RestClient restClient;

    public DistanceClient(@Qualifier("distanceRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public DistanceResponse calcular(CoordinateResponse origem, CoordinateResponse destino) {
        return restClient.get()
                .uri("/distancia?lat1={lat1}&lon1={lon1}&lat2={lat2}&lon2={lon2}",
                        origem.lat(), origem.lon(), destino.lat(), destino.lon())
                .retrieve()
                .body(DistanceResponse.class);
    }
}
