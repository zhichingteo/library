package com.example.lilbrary.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;

import java.io.Serializable;

@Builder
@JsonPropertyOrder({"items", "total_pages", "total_items", "current_page", "page_size"})
public record PagingResponse(
        Object items,

        @JsonProperty(value = "total_pages")
        Integer totalPages,

        @JsonProperty(value = "total_items")
        Long totalItems,

        @JsonProperty(value = "current_page")
        Integer currentPage,

        @JsonProperty(value = "page_size")
        Integer pageSize
) implements Serializable {
}
