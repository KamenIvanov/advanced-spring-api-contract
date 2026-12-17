package com.pe.advanced.api.dto.category.assignment;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pe.advanced.api.dto.AbstractDto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * Every outcome in one batch.
 * <p>
 * Partial success is the normal case here rather than an exception, which is why the outcomes
 * are the response rather than an error: one request, two hundred answers, and a status code
 * cannot describe them all.
 * <p>
 * This type was written in Chapter 12, before there was an endpoint to return it from, and it
 * said then that the batch answers 200. Building the endpoint changed that to 207. The
 * reasoning that produced 200 was sound and incomplete: it is true that the outcomes belong in
 * the body, and 200 additionally tells a client that reads no further that everything it asked
 * for happened. 207 says that the entries disagree with each other and have to be read.
 */
@Schema(description = "The outcomes of a batch assignment.")
public class ProductAssignmentResultsDto extends AbstractDto {

    @Schema(description = "One entry per distinct product in the request, in the order it was first sent. A repeated identification is collapsed, so this can be shorter than the request.")
    @JsonProperty(value = "results")
    private List<ProductAssignmentResultDto> results = new ArrayList<>();

    public ProductAssignmentResultsDto() {
        // POJO
    }

    public ProductAssignmentResultsDto(List<ProductAssignmentResultDto> results) {
        this.results = results;
    }

    public List<ProductAssignmentResultDto> getResults() {
        return results;
    }

    public void setResults(List<ProductAssignmentResultDto> results) {
        this.results = results;
    }
}
