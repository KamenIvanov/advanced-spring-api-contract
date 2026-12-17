package com.pe.advanced.api.rest.pub.category;

import com.pe.advanced.api.dto.category.CategoriesDescriptionsDto;
import com.pe.advanced.api.rest.RestUrl;
import com.pe.advanced.api.rest.search.CategorySearchParametersDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * The categories, as anyone may read them.
 * <p>
 * There is no operation here to create one, and that is deliberate rather than unfinished.
 * Categories are the platform's, not a seller's: a caller puts its own products into one, and
 * creating or retiring one is an administrative act that belongs to a surface this API is not.
 * What a client needs from here is the list it chooses from.
 */
@Tag(name = "Categories (public)", description = "Reading the categories, without a session.")
@RequestMapping(value = RestUrl.CATEGORIES, produces = MediaType.APPLICATION_JSON_VALUE)
public interface CategoriesFilteringRestService {

    @Operation(summary = "Loads categories in pages, filtered and sorted.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The requested page of categories."),
            @ApiResponse(responseCode = "400", description = "Invalid paging, sorting or filtering arguments.", content = @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    CategoriesDescriptionsDto getCategories(@Valid @ModelAttribute CategorySearchParametersDto parameters);
}
