package com.example.demo.controller;


import java.util.Enumeration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PutMapping;


@RestController
@RequestMapping("/api")
public class GatewayController {

     private final RestTemplate restTemplate = new RestTemplate();

    @Value("${book.service.url}")
    private String bookServiceUrl;

    @GetMapping("/**")
    public ResponseEntity<String> getBook(HttpServletRequest request) {
        ResponseEntity<String> response = respFunction(request,null,HttpMethod.GET);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @PostMapping("/**")
    public ResponseEntity<String> proxyPost(HttpServletRequest request, @RequestBody(required = false) String body) {
        ResponseEntity<String> response = respFunction(request,body,HttpMethod.POST);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @PutMapping("/**")
    public ResponseEntity<String> proxyPut(HttpServletRequest request, @RequestBody(required = false) String body) {
        ResponseEntity<String> response = respFunction(request,body,HttpMethod.PUT);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    @DeleteMapping("/**")
    public ResponseEntity<String> proxyDelete(HttpServletRequest request) {
        ResponseEntity<String> response = respFunction(request,null,HttpMethod.DELETE);
        return ResponseEntity.status(response.getStatusCode()).body(response.getBody());
    }

    private ResponseEntity<String> respFunction(HttpServletRequest request,String body, HttpMethod method) {
        
        String url = bookServiceUrl + request.getRequestURI();
        HttpHeaders headers = new HttpHeaders();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            headers.set(headerName, request.getHeader(headerName));
        }

        HttpEntity<String> httpEntity = new HttpEntity<>(body, headers);

        return restTemplate.exchange(
                url,
                method,
                httpEntity,
                String.class
        );
    }
}
