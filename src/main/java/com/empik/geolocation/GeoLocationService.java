package com.empik.geolocation;


import com.empik.exceptions.GeoLocationException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class GeoLocationService {

    private final RestTemplate restTemplate;

    @Value("${geolocation.api.url}")
    private String apiUrl;

    public String getCountryCodeFromIp(String ipAddress) {
        String url = apiUrl + ipAddress;

        try {
            IpApiResponse response = restTemplate.getForObject(url, IpApiResponse.class);

            if (!"success".equals(response.status())) {
                throw new GeoLocationException("Failed to geolocate IP: " + ipAddress + ". Invalid response from provider.");
            }
            return response.countryCode();
        } catch (RestClientException e) {
            throw new GeoLocationException("Error while contacting geolocation service: " + e.getMessage());
        }
    }
}