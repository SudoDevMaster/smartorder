package com.vulphex.smartorder.inventory.infraestructure.adapter.in.rest.handler;


import com.vulphex.smartorder.inventory.domain.exception.OnlyReservedStockException;
import com.vulphex.smartorder.inventory.domain.exception.OutOfStockException;
import com.vulphex.smartorder.inventory.infrastructure.adapter.in.rest.handler.RestControlAdvice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestControlAdviceTest {

    @InjectMocks
    private RestControlAdvice restControlAdvice;

    @Test
    void whenHandleValidationExceptions_thenReturnFieldErrors() {
        // Given
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        List<FieldError> fieldErrors = List.of(
                new FieldError("object", "field1", "error1"),
                new FieldError("object", "field2", "error2")
        );

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(fieldErrors);

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleValidationExceptions(ex);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("error1", response.getBody().get("field1"));
        assertEquals("error2", response.getBody().get("field2"));
    }

    @Test
    void whenHandleIllegalArgument_thenReturnBadRequest() {
        // Given
        String errorMessage = "Invalid argument";
        IllegalArgumentException ex = new IllegalArgumentException(errorMessage);

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleIllegalArgument(ex);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(errorMessage, response.getBody().get("error"));
    }

    @Test
    void whenHandleOutOfStock_thenReturnConflict() {
        // Given
        String errorMessage = "Out of stock";
        OutOfStockException ex = new OutOfStockException(errorMessage);

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleOutOfStock(ex);

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(errorMessage, response.getBody().get("error"));
    }

    @Test
    void whenHandleOnlyReservedStockException_thenReturnConflict() {
        // Given
        String errorMessage = "Only reserved stock available";
        OnlyReservedStockException ex = new OnlyReservedStockException(errorMessage);

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleOnlyReservedStockException(ex);

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(errorMessage, response.getBody().get("error"));
    }

    @Test
    void whenHandleGeneric_thenReturnInternalServerError() {
        // Given
        String errorMessage = "Unexpected error";
        Exception ex = new Exception(errorMessage);

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleGeneric(ex);

        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Error interno del servidor", response.getBody().get("error"));
    }

    @Test
    void whenHandleValidationExceptions_withEmptyFieldErrors_thenReturnEmptyMap() {
        // Given
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleValidationExceptions(ex);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    void whenHandleIllegalArgument_withNullMessage_thenReturnNullMessage() {
        // Given
        IllegalArgumentException ex = new IllegalArgumentException();

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleIllegalArgument(ex);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().get("error"));
    }

    @Test
    void whenHandleOutOfStock_withNullMessage_thenReturnNullMessage() {
        // Given
        OutOfStockException ex = new OutOfStockException(null);

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleOutOfStock(ex);

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().get("error"));
    }

    @Test
    void whenHandleOnlyReservedStockException_withNullMessage_thenReturnNullMessage() {
        // Given
        OnlyReservedStockException ex = new OnlyReservedStockException(null);

        // When
        ResponseEntity<Map<String, String>> response = restControlAdvice.handleOnlyReservedStockException(ex);

        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNull(response.getBody().get("error"));
    }
}