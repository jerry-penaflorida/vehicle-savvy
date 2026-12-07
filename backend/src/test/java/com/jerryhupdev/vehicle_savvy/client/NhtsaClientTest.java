package com.jerryhupdev.vehicle_savvy.client;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import com.jerryhupdev.vehicle_savvy.dto.VpicDecodeResponse;
import com.jerryhupdev.vehicle_savvy.dto.VpicDecodeResponse.VpicResult;
import com.jerryhupdev.vehicle_savvy.exception.UpstreamServiceException;
import java.net.SocketTimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;

@RestClientTest(
    components = NhtsaClient.class,
    properties = "app.nhtsa.vpic-base-url=" + NhtsaClientTest.BASE_URL
)
class NhtsaClientTest {
    static final String BASE_URL = "https://vpic.test";
    private static final String VALID_VIN = "1HGCM82633A004352";
    private static final String INVALID_VIN = "INVALIDVIN123456";

    private static String decodeUrl(String vin) {
        return BASE_URL + "/vehicles/DecodeVinValues/" + vin + "?format=json";
    }

    @Autowired
    private NhtsaClient client;

    @Autowired 
    private MockRestServiceServer mockServer;

    @AfterEach
    void verifyAllExpectedRequestsWereMade() {
        mockServer.verify();
    }

    @Test
    void decodeVinSucceeds() {
        // test request side
        mockServer.expect(requestTo(decodeUrl(VALID_VIN)))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(new ClassPathResource("vpic/decode-valid-vin-response.json"), MediaType.APPLICATION_JSON));

        // test response side
        VpicDecodeResponse response = client.decodeVin(VALID_VIN);
        assertThat(response.results()).hasSize(1);
        VpicResult r = response.results().get(0);
        assertThat(r.make()).isEqualTo("HONDA");
        assertThat(r.model()).isEqualTo("Accord");
        assertThat(r.modelYear()).isEqualTo("2003");
        assertThat(r.errorCode()).isEqualTo("0");
    }

    @Test
    void decodeVinSucceedsWithError() {
        mockServer.expect(requestTo(decodeUrl(INVALID_VIN)))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(new ClassPathResource("vpic/decode-invalid-vin-response.json"), MediaType.APPLICATION_JSON));

        VpicDecodeResponse response = client.decodeVin(INVALID_VIN);
        assertThat(response.results()).hasSize(1);
        VpicResult r = response.results().get(0);
        assertThat(r.errorCode()).isNotEqualTo("0");
        assertThat(r.errorText()).isNotBlank();
    }

    @Test
    void decodeVinThrowsUpstreamServiceExceptionWhenVpicReturns5xx() {
        mockServer.expect(requestTo(decodeUrl(VALID_VIN)))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.decodeVin(VALID_VIN))
                .isInstanceOf(UpstreamServiceException.class)
                .hasCauseInstanceOf(HttpServerErrorException.class);
    }
    
    @Test
    void decodeVinThrowsUpstreamServiceExceptionWhenVpicTimesOut() {
        mockServer.expect(requestTo(decodeUrl(VALID_VIN)))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withException(new SocketTimeoutException("Simulated timeout")));

        assertThatThrownBy(() -> client.decodeVin(VALID_VIN))
                .isInstanceOf(UpstreamServiceException.class)
                .hasRootCauseInstanceOf(SocketTimeoutException.class);
    }
}
