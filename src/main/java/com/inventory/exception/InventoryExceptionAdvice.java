package com.inventory.exception;

import com.order_service.controller.response.ErrorResponse;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import java.time.LocalDateTime;


@RestControllerAdvice
@Order(0)
public class InventoryExceptionAdvice {

    @ExceptionHandler(InventoryNotFoundException.class)
    public ResponseEntity<Object> handleNotFound(InventoryNotFoundException ex, ServerWebExchange exchange) {
        String path = exchange.getRequest().getPath().value();
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), ex.getMessage(), path);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }
}
