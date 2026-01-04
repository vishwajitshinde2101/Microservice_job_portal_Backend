package com.jobportal.auth.client;

import com.jobportal.auth.dto.UserCredentials;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class UserServiceClient {

    private final RestTemplate restTemplate;

    @Value("${services.user-service.url:http://user-service}")
    private String userServiceUrl;

    public UserServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public UserCredentials getUserCredentials(String email) {
        String url = userServiceUrl + "/internal/users/credentials?email=" + email;
        return restTemplate.getForObject(url, UserCredentials.class);
    }
}
