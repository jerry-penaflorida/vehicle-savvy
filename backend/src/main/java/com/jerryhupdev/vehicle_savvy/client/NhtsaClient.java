package com.jerryhupdev.vehicle_savvy.client;

import com.jerryhupdev.vehicle_savvy.dto.VpicDecodeResponse;
import com.jerryhupdev.vehicle_savvy.exception.UpstreamServiceException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class NhtsaClient {
    private final RestClient vpic;

    public NhtsaClient(RestClient.Builder builder,
        @Value("${app.nhtsa.vpic-base-url}") String vpicBaseUrl) {
        this.vpic = builder
                .baseUrl(vpicBaseUrl)
                .build();
    }

    public VpicDecodeResponse decodeVin(String vin) {
        try {
            return vpic.get()
                .uri("/vehicles/DecodeVinValues/{vin}?format=json", vin)
                .retrieve()
                .body(VpicDecodeResponse.class);
        } catch (RestClientException e) {
            throw new UpstreamServiceException("vPIC decode failed for VIN " + vin, e);
        }
    }
}