package com.pe.advanced.api.dto.category.assignment;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.pe.advanced.api.dto.AbstractDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The products a caller wants placed in one category.
 * <p>
 * The constraints here are about the request as a whole rather than about any one product. An
 * empty batch is a request that asks for nothing, and a batch of a hundred thousand is the same
 * hole on the writing side that an unbounded page size is on the reading side, so both are
 * refused before anything is attempted. What happens to each product once the request is
 * accepted is not a constraint at all: it is an outcome, and it travels in the response.
 * <p>
 * The bound on the elements catches exactly one thing. A null in the list is well-formed JSON,
 * so it arrives here and is reported with the position it arrived in. A value that is not a
 * UUID never reaches validation, because the body fails to parse first and the whole request is
 * refused with no per-element detail available to anybody.
 * <p>
 * A repeated identifier is not refused. It is collapsed, and the response carries one outcome
 * for each distinct product.
 */
@Schema(description = "The products to assign to a category.")
public class AssignProductsDto extends AbstractDto {

    public static final int MAX_BATCH = 100;

    @Schema(description = "The products to assign. Repeated identifications are collapsed.")
    @JsonProperty(value = "productIds")
    @NotEmpty
    @Size(max = MAX_BATCH)
    private List<@NotNull UUID> productIds = new ArrayList<>();

    public AssignProductsDto() {
        // POJO
    }

    public AssignProductsDto(List<UUID> productIds) {
        this.productIds = productIds;
    }

    public List<UUID> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<UUID> productIds) {
        this.productIds = productIds;
    }
}
