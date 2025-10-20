package com.example.lilbrary.model.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import org.springframework.http.HttpStatus;

import java.io.Serializable;

@Builder
@JsonPropertyOrder({"status", "message", "result"})
public record BaseResponse(
        Integer status,

        @JsonIgnore
        HttpStatus code,

        String message,

        Object result
) implements Serializable {
}

