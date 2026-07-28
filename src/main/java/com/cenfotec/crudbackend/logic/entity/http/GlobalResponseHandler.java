package com.cenfotec.crudbackend.logic.entity.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class GlobalResponseHandler {

    public <T> ResponseEntity<HttpResponse<T>> handleResponse(
            String message,
            T data,
            HttpStatus status,
            HttpServletRequest request
    ) {
        Meta meta = new Meta(
                request.getMethod(),
                request.getRequestURL().toString()
        );

        return new ResponseEntity<>(
                new HttpResponse<>(message, data, meta),
                status
        );
    }

    public <T> ResponseEntity<HttpResponse<T>> handleResponse(
            String message,
            T data,
            HttpStatus status,
            Meta meta
    ) {
        return new ResponseEntity<>(
                new HttpResponse<>(message, data, meta),
                status
        );
    }
}
