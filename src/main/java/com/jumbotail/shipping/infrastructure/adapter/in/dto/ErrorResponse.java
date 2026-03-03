package com.jumbotail.shipping.infrastructure.adapter.in.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    String code;
    String message;
    String correlationId;

    @Builder.Default
    Instant timestamp = Instant.now();
}
