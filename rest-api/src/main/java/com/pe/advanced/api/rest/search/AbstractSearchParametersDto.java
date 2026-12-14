package com.pe.advanced.api.rest.search;

import com.pe.advanced.api.rest.search.validation.DateRange;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.Instant;

/**
 * What every listing is asked, whatever it lists: which page, and created when.
 * <p>
 * Paging is here because no collection is returned whole, and the creation range because every
 * resource in this API is created at some point and somebody eventually wants the ones from last
 * week. What is not here is sorting, whose field is an enumeration particular to each resource,
 * and the filters that only mean something for one kind of thing.
 * <p>
 * The bounds are constraints rather than prose, so the generated document states them as
 * {@code minimum} and {@code maximum} and a client reads them without reading this class. The
 * schema spells out its own type, because an explicit {@code @Schema} replaces the one springdoc
 * would have inferred, and a {@code minimum} on a parameter the document calls a string is a
 * promise no generator can keep. The type is written out rather than referenced through
 * {@code implementation}, which resolves the type but discards every other attribute, the
 * default included.
 * <p>
 * The rule between the two instants is declared here, once, and applies to every subtype. It sits
 * on the class rather than on a field because neither instant is wrong on its own and only their
 * order is, which is something a constraint handed one field at a time cannot see.
 * <p>
 * The instants are converted from the query string by Spring rather than by the mapper this
 * contract pins, because a query parameter never reaches Jackson. The accepted spelling is
 * therefore ISO-8601 as {@code Instant} parses it, which happens to be the format the pinned
 * mapper writes in bodies - a coincidence worth knowing about rather than relying on.
 */
@DateRange(from = "createdAfter", to = "createdBefore")
public abstract class AbstractSearchParametersDto {

    @Parameter(description = "The requested page index. The first page is 1.", schema = @Schema(type = "integer", format = "int32", defaultValue = "1"))
    @Min(1)
    private Integer page = 1;

    @Parameter(description = "The number of elements on the page.", schema = @Schema(type = "integer", format = "int32", defaultValue = "20"))
    @Min(1)
    @Max(100)
    private Integer size = 20;

    @Parameter(description = "Only entries created at or after this instant. Everything matches when it is absent.", schema = @Schema(type = "string", format = "date-time", example = "2026-01-02T03:04:05.006Z"))
    private Instant createdAfter;

    @Parameter(description = "Only entries created at or before this instant. Everything matches when it is absent.", schema = @Schema(type = "string", format = "date-time", example = "2026-03-04T05:06:07.008Z"))
    private Instant createdBefore;

    protected AbstractSearchParametersDto() {
        // Bound from the query string
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getSize() {
        return size;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public Instant getCreatedAfter() {
        return createdAfter;
    }

    public void setCreatedAfter(Instant createdAfter) {
        this.createdAfter = createdAfter;
    }

    public Instant getCreatedBefore() {
        return createdBefore;
    }

    public void setCreatedBefore(Instant createdBefore) {
        this.createdBefore = createdBefore;
    }
}
