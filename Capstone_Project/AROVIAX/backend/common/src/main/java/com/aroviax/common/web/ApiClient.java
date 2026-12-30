package com.aroviax.common.web;

import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
@Component
public class ApiClient {
    private final LoadBalancerClient balancer;
    private final RestClient rest = RestClient.create();
    public ApiClient(LoadBalancerClient balancer) { this.balancer = balancer; }

    public <T> T call(HttpMethod method, String service, String path, String token, Class<T> type) {
        var instance = balancer.choose(service);
        if (instance == null) throw Errors.fail(HttpStatus.SERVICE_UNAVAILABLE, service + " is unavailable");
        try {
            return rest.method(method).uri(instance.getUri() + path)
                .header("Authorization", "Bearer " + token).retrieve().body(type);
        } catch (RestClientResponseException e) {
            throw Errors.fail(HttpStatus.valueOf(e.getStatusCode().value()), service + " rejected the request");
        }
    }
}
