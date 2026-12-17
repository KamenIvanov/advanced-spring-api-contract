package com.pe.advanced.api.rest.search;

import com.pe.advanced.api.dto.SortDirectionDto;
import com.pe.advanced.api.dto.category.CategorySortOptionDto;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Everything that narrows a category listing.
 * <p>
 * It is the second thing to extend {@link AbstractSearchParametersDto}, and it is the reason
 * that base type exists. The paging bounds, the creation range and the rule between its two
 * ends are inherited without being written again, so a listing that did not exist when they
 * were declared enforces all of them and documents all of them.
 * <p>
 * What it adds is the sort field, which is an enumeration of this resource's own columns, and
 * the text to match a name against.
 */
public class CategorySearchParametersDto extends AbstractSearchParametersDto {

    @Parameter(description = "The field the page is sorted by. Defaults to NAME.", schema = @Schema(implementation = CategorySortOptionDto.class))
    private CategorySortOptionDto sort = CategorySortOptionDto.NAME;

    @Parameter(description = "The direction the page is sorted in. Defaults to ASC.", schema = @Schema(implementation = SortDirectionDto.class))
    private SortDirectionDto direction = SortDirectionDto.ASC;

    @Parameter(description = "Text contained in the category's name, case insensitive. Everything matches when it is absent.")
    private String query;

    public CategorySearchParametersDto() {
        // Bound from the query string
    }

    public CategorySortOptionDto getSort() {
        return sort;
    }

    public void setSort(CategorySortOptionDto sort) {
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
