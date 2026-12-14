package com.pe.advanced.api.rest.search;

import com.pe.advanced.api.dto.SortDirectionDto;
import com.pe.advanced.api.dto.product.ProductSortOptionDto;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Everything that narrows a product listing, as one argument.
 * <p>
 * It is bound with {@code @ModelAttribute}, so Spring fills it from the query string and the
 * generated document flattens it back into separate query parameters. A client sees exactly what
 * it saw when these were five parameters on the method, what changes is the signature of
 * everything that has to carry them - the interface, the controller, and the service behind it.
 * <p>
 * It lives in {@code rest-api} rather than in {@code dto} because it is never serialized. It is a
 * description of a query string, which is a fact about the HTTP surface rather than a shape that
 * travels in a body.
 * <p>
 * What it adds to {@link AbstractSearchParametersDto} is what only a product listing can be
 * asked: the sort field, which is an enumeration of this resource's columns, and the text to
 * match a name against. The paging and the creation range are inherited, including the rule
 * between the two instants, which is declared on the parent and applies here without being
 * repeated.
 * <p>
 * Both enumerations are referenced through {@code implementation}, and that is the only way to
 * get their values into the document: without a declared schema springdoc describes them as
 * plain strings, and a generated client offers a free-text field for a closed set. The price is
 * that {@code implementation} resolves the type and discards everything else, so the default
 * cannot be declared alongside it and is stated in the description instead. A closed set a
 * generator can use is worth more than a default only a human reads, but it is a trade rather
 * than a solution, and the two numbers above avoid it only because a type can be spelled out by
 * hand where an enumeration cannot.
 * <p>
 * The defaults are here rather than in the caller. A listing with no arguments is a reasonable
 * request, and answering it with a 400 teaches clients to send boilerplate.
 */
public class ProductSearchParametersDto extends AbstractSearchParametersDto {

    @Parameter(description = "The field the page is sorted by. Defaults to CREATED_AT.", schema = @Schema(implementation = ProductSortOptionDto.class))
    private ProductSortOptionDto sort = ProductSortOptionDto.CREATED_AT;

    @Parameter(description = "The direction the page is sorted in. Defaults to DESC.", schema = @Schema(implementation = SortDirectionDto.class))
    private SortDirectionDto direction = SortDirectionDto.DESC;

    @Parameter(description = "Text contained in the product's name, case insensitive. Everything matches when it is absent.")
    private String query;

    public ProductSearchParametersDto() {
        // Bound from the query string
    }

    public ProductSortOptionDto getSort() {
        return sort;
    }

    public void setSort(ProductSortOptionDto sort) {
        this.sort = sort;
    }

    public SortDirectionDto getDirection() {
        return direction;
    }

    public void setDirection(SortDirectionDto direction) {
        this.direction = direction;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }
}
