package com.pe.advanced.api.rest.secured.category;

import com.pe.advanced.api.dto.category.assignment.AssignProductsDto;
import com.pe.advanced.api.dto.category.assignment.ProductAssignmentResultsDto;
import com.pe.advanced.api.rest.RestUrl;
import com.pe.advanced.api.rest.secured.SecuredRestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.UUID;

/**
 * A caller's own products, placed in the platform's categories.
 * <p>
 * The batch is the reason this resource exists at all. Assigning products one at a time would
 * be a simpler contract and a worse one: a seller categorising a season's stock sends dozens of
 * identifications at once, and a request per product turns one intention into dozens of chances
 * to half finish.
 */
@Tag(name = "Category assignments", description = "Placing one's own products in categories.")
@RequestMapping(value = RestUrl.SECURED_CATEGORIES, produces = MediaType.APPLICATION_JSON_VALUE)
public interface CategoryAssignmentsRestService extends SecuredRestService {

    /**
     * Assigns a batch of the caller's products to one category.
     * <p>
     * The two kinds of failure in a batch are answered differently, and the line between them
     * is whether anything was attempted. A malformed request is refused whole, before any
     * product is looked at, and the answer is a single 400 describing the request. Once the
     * request is accepted every product is attempted, and each one gets its own outcome: it was
     * assigned, it was already there, it is not the caller's or does not exist, or it is
     * archived. Only one of those four is a failure in any ordinary sense.
     * <p>
     * That mixture is what the 207 says. A single status code cannot describe a response whose
     * entries disagree with each other, and answering 200 would tell a client that read no
     * further that everything it asked for happened.
     * <p>
     * A repeated identification is collapsed rather than refused, so the response carries one
     * outcome per distinct product and may be shorter than the request.
     */
    @Operation(summary = "Assigns products to the category, reporting the outcome of each.")
    @ApiResponses({
            @ApiResponse(responseCode = "207", description = "One outcome per distinct product in the request."),
            @ApiResponse(responseCode = "400", description = "The batch is empty, too large, or contains a value that is not an identification.", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "401", description = "The caller did not identify itself.", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "No category with the supplied identification.", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "The category is archived and accepts no new products.", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping(value = RestUrl.CATEGORY_PRODUCTS, consumes = MediaType.APPLICATION_JSON_VALUE)
    ProductAssignmentResultsDto assignProducts(
            @Parameter(description = "The category's identification.")
            @PathVariable("id") UUID id,

            @Valid
            @Parameter(description = "The products to assign.")
            @RequestBody AssignProductsDto assignProductsDto
    );

    /**
     * Removes one product from the category.
     * <p>
     * It answers 204 whether or not the product was in the category, because the caller's
     * intention is that it should not be there afterwards, and it is not. An archived category
     * still allows removal: a product may always be taken out of somewhere it can no longer be
     * put into.
     */
    @Operation(summary = "Removes the product from the category.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "The product is not in the category."),
            @ApiResponse(responseCode = "401", description = "The caller did not identify itself.", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "403", description = "The caller does not own this product.", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "No category with the supplied identification.", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping(RestUrl.CATEGORY_PRODUCT)
    void unassignProduct(
            @Parameter(description = "The category's identification.")
            @PathVariable("id") UUID id,

            @Parameter(description = "The product's identification.")
            @PathVariable("productId") UUID productId
    );
}
