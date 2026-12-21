package com.pe.advanced.api.openapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.pe.advanced.api.rest.HeaderConstants;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.core.util.Yaml;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Runs after the documentation server has stopped, against the files the build produced.
 * <p>
 * A generated document is not self-evidently correct. It is produced by a tool reading
 * annotations, and a tool reading annotations is exactly the thing that quietly produces
 * something plausible when one is missing. Every assertion here is a claim this chapter makes
 * about the published contract.
 */
class OpenApiDocumentationIT {

    private static Path output;
    private static JsonNode spec;

    @BeforeAll
    static void loadGeneratedSpecification() throws Exception {
        output = Path.of(System.getProperty("documentation.directory"));
        spec = Json.mapper().readTree(output.resolve("openapi.json").toFile());
    }

    @Test
    void publishesMatchingFormatsWithTheApiVersionAndAPortableServerUrl() throws Exception {
        assertEquals(spec, Yaml.mapper().readTree(output.resolve("openapi.yaml").toFile()));
        assertEquals(System.getProperty("documentation.version"), spec.at("/info/version").asText());
        assertEquals("/", spec.at("/servers/0/url").asText(),
                "The build server's random port must not reach the published document");
    }

    /**
     * Every operation reached the document. The number of them is deliberately not asserted: a
     * count has to be updated by hand on every API change, which teaches everybody to update it
     * without reading it.
     */
    @Test
    void documentsBothProductResources() {
        final var paths = spec.path("paths");
        assertTrue(paths.path("/v1/products").has("get"));
        assertTrue(paths.path("/v1/products/{id}").has("get"));
        assertTrue(paths.path("/v1/secured/products").has("get"));
        assertTrue(paths.path("/v1/secured/products").has("post"));
        assertTrue(paths.path("/v1/secured/products/{id}").has("get"));
        assertTrue(paths.path("/v1/secured/products/{id}").has("put"));
        assertTrue(paths.path("/v1/secured/products/{id}").has("delete"));
        assertTrue(paths.path("/v1/secured/products/{id}/status").has("post"));
    }

    /** A contract without @Tag appears as "<name>-rest-service-controller": a class nobody wrote. */
    @Test
    void groupsEveryOperationUnderADeclaredTag() {
        spec.path("paths").forEach(path -> path.forEach(operation -> operation.path("tags").forEach(tag ->
                assertFalse(tag.asText().endsWith("-controller"), "Missing @Tag: " + tag.asText()))));
    }

    @Test
    void hasUniqueOperationIds() {
        final var ids = new HashSet<String>();
        spec.path("paths").forEach(path -> path.forEach(operation -> {
            final var id = operation.path("operationId").asText();
            assertFalse(id.isBlank());
            assertTrue(ids.add(id), "Duplicate operationId: " + id);
        }));
        assertFalse(ids.isEmpty());
    }

    /**
     * The two projections stayed two. If the generator ever collapsed them into one schema, the
     * published contract would have stopped describing the API.
     */
    @Test
    void keepsThePublicAndTheOwnersProjectionApart() {
        assertEquals("#/components/schemas/ProductsDescriptionsDto", responseSchema("/v1/products", "get"));
        assertEquals("#/components/schemas/ProductDescriptionDto", responseSchema("/v1/products/{id}", "get"));
        assertEquals("#/components/schemas/ProductsDto", responseSchema("/v1/secured/products", "get"));
        assertEquals("#/components/schemas/ProductDto", responseSchema("/v1/secured/products/{id}", "get"));

        final var publicProjection = spec.at("/components/schemas/ProductDescriptionDto/properties");
        assertFalse(publicProjection.has("version"), "An anonymous reader cannot use a concurrency token");
        assertFalse(publicProjection.has("updatedAt"));
        assertTrue(spec.at("/components/schemas/ProductDto/properties").has("version"));
    }

    /**
     * The generic CrudRestService resolved to real types rather than to Object. This is the thing
     * most likely to break quietly when the interface hierarchy changes.
     */
    @Test
    void resolvesTheInheritedCrudRequestAndResponseTypes() {
        final var create = spec.path("paths").path("/v1/secured/products").path("post");
        assertEquals("#/components/schemas/NewProductDto",
                create.at("/requestBody/content/application~1json/schema/$ref").asText());
        assertTrue(create.path("requestBody").path("required").asBoolean());
        assertEquals("#/components/schemas/ProductDto", responseSchema("/v1/secured/products", "post"));

        final var update = spec.path("paths").path("/v1/secured/products/{id}").path("put");
        assertEquals("#/components/schemas/UpdateProductDto",
                update.at("/requestBody/content/application~1json/schema/$ref").asText());
    }

    /** Errors are problem+json, which is what the service actually returns. */
    @Test
    void describesFailuresAsProblemDetail() {
        final var responses = spec.path("paths").path("/v1/secured/products/{id}").path("put").path("responses");
        for (var status : Set.of("400", "401", "403", "404", "409")) {
            assertTrue(responses.has(status), "Missing response " + status);
            assertEquals("#/components/schemas/ProblemDetail",
                    responses.path(status).at("/content/application~1problem+json/schema/$ref").asText(), status);
        }
        assertTrue(responses.path("409").path("description").asText().contains("changed by somebody else"));
    }

    /**
     * Where a parameter travels and whether it is required, checked against what the document
     * actually says rather than against what any one mechanism was supposed to produce.
     * <p>
     * Three mechanisms end up in the same parameter list here, which is the reason this is one
     * test. The path variable and the flattened search fields are read from the Spring bindings,
     * so a wrong answer would mean the generator ignored a binding that is right there in the
     * signature. {@code If-Match} is a declaration on the operation, because a precondition is
     * not an argument the method was sent. {@code X-Requester-Id} is added by the customizer in
     * the documentation application, since it is required by every secured operation and nothing
     * is gained by repeating it on each one.
     */
    @Test
    void describesEveryParameterWhereItActuallyTravels() {
        final var update = spec.path("paths").path("/v1/secured/products/{id}").path("put");

        final var id = parameter(update, "id");
        assertEquals("path", id.path("in").asText());
        assertTrue(id.path("required").asBoolean());

        final var requester = parameter(update, HeaderConstants.REQUESTER_ID);
        assertEquals("header", requester.path("in").asText());
        assertTrue(requester.path("required").asBoolean());
        assertEquals("uuid", requester.at("/schema/format").asText());

        final var ifMatch = parameter(update, HeaderConstants.IF_MATCH);
        assertEquals("header", ifMatch.path("in").asText());
        assertTrue(ifMatch.path("required").asBoolean());
        assertEquals("integer", ifMatch.at("/schema/type").asText());

        final var catalogue = spec.path("paths").path("/v1/products").path("get");
        for (var name : Set.of("page", "size", "sort", "direction", "query", "createdAfter", "createdBefore")) {
            final var flattened = parameter(catalogue, name);
            assertEquals("query", flattened.path("in").asText(), name);
            assertFalse(flattened.path("required").asBoolean(),
                    name + " has a default, so a listing with no arguments is a valid request");
        }
        assertEquals("1", parameter(catalogue, "page").at("/schema/default").asText());
        assertEquals("20", parameter(catalogue, "size").at("/schema/default").asText());

        // The bounds are constraints on the parameter object rather than a sentence in its
        // description, which is the only reason they are here at all.
        assertEquals("1", parameter(catalogue, "page").at("/schema/minimum").asText());
        assertEquals("1", parameter(catalogue, "size").at("/schema/minimum").asText());
        assertEquals("100", parameter(catalogue, "size").at("/schema/maximum").asText());
    }

    /**
     * The rule between the two instants is declared on the class, so no field carries it and the
     * document cannot state it. A client learns the order from the descriptions and from the 400,
     * which is a real limit of a specification rather than an oversight here.
     */
    @Test
    void describesTheRangeEndsAsOptionalInstants() {
        final var catalogue = spec.path("paths").path("/v1/products").path("get");

        for (var name : Set.of("createdAfter", "createdBefore")) {
            final var parameter = parameter(catalogue, name);
            assertEquals("string", parameter.at("/schema/type").asText(), name);
            assertEquals("date-time", parameter.at("/schema/format").asText(), name);
            assertFalse(parameter.path("required").asBoolean(), name + " narrows a listing and is never required");
        }
    }

    /**
     * A declared schema replaces the one springdoc would have inferred, which is easy to do by
     * accident: writing {@code @Schema(defaultValue = "1")} to document a default also throws
     * away the type, and the parameter arrives in the document as a string.
     * <p>
     * That is not cosmetic. A {@code minimum} on a string constrains nothing, and an enumeration
     * without its values becomes a free-text field in every generated client. The earlier test
     * asserted the defaults and would have passed through all of it.
     */
    @Test
    void keepsTheTypeOfEveryParameterThatDeclaresItsOwnSchema() {
        final var catalogue = spec.path("paths").path("/v1/products").path("get");

        for (var name : Set.of("page", "size")) {
            assertEquals("integer", parameter(catalogue, name).at("/schema/type").asText(),
                    name + " carries a minimum, which constrains nothing unless it is a number");
        }

        for (var name : Set.of("sort", "direction")) {
            final var values = parameter(catalogue, name).at("/schema/enum");
            assertTrue(values.isArray() && !values.isEmpty(),
                    name + " is a closed set and the document has to list it");
        }
    }

    @Test
    void leavesTheAnonymousOperationsWithoutACallerHeader() {
        for (var path : Set.of("/v1/products", "/v1/products/{id}")) {
            spec.path("paths").path(path).path("get").path("parameters").forEach(parameter ->
                    assertNotEquals(HeaderConstants.REQUESTER_ID, parameter.path("name").asText(), "An anonymous operation must not require a caller identification: " + path));
        }
    }

    @Test
    void declaresEveryParameterOnce() {
        spec.path("paths").properties().forEach(path -> path.getValue().properties().forEach(operation -> {
            final var names = new HashSet<String>();
            operation.getValue().path("parameters").forEach(parameter ->
                    assertTrue(names.add(parameter.path("name").asText()),
                            "Duplicate parameter " + parameter.path("name").asText() + " on " + path.getKey()));
        }));
    }

    /**
     * The search parameters are one argument in Java, split over a base type and a subtype, and
     * seven query parameters in the document. The inherited half must flatten exactly like the
     * declared half.
     * <p>
     * If springdoc ever stopped flattening them, a client generator would start asking callers to
     * build an object and send it as a single value, which is not what the server reads.
     */
    @Test
    void flattensTheSearchParameterObjectRatherThanPublishingItAsASchema() {
        for (var type : Set.of("ProductSearchParametersDto", "AbstractSearchParametersDto")) {
            assertFalse(spec.at("/components/schemas").has(type),
                    "A parameter object must not reach the document as a schema: " + type);
        }
        final var names = new HashSet<String>();
        spec.path("paths").path("/v1/products").path("get").path("parameters")
                .forEach(parameter -> names.add(parameter.path("name").asText()));
        assertEquals(Set.of("page", "size", "sort", "direction", "query", "createdAfter", "createdBefore"), names);
    }

    @Test
    void describesEveryDecimalAsAStringRatherThanANumber() {
        assertEquals("string", spec.at("/components/schemas/ProductDto/properties/price/type").asText());
        assertFormatlessNumbersAbsent(spec.path("components").path("schemas"), "components.schemas");
    }

    @Test
    void preparesSwaggerUiAroundTheGeneratedSpecification() throws Exception {
        for (var file : Set.of("index.html", "swagger-ui.css", "swagger-ui-bundle.js",
                "swagger-ui-standalone-preset.js", "swagger-initializer.js", "openapi.json", "openapi.yaml")) {
            assertTrue(Files.isRegularFile(output.resolve(file)), "Missing Swagger UI file: " + file);
        }
        final var initializer = Files.readString(output.resolve("swagger-initializer.js"));
        assertTrue(initializer.contains("url: \"./openapi.json\""));
        assertFalse(initializer.contains("petstore"), "The webjar's demo specification must be replaced");
    }

    private static String responseSchema(String path, String method) {
        return spec.path("paths").path(path).path(method)
                .at("/responses/200/content/application~1json/schema/$ref").asText();
    }

    private static JsonNode parameter(JsonNode operation, String name) {
        for (var parameter : operation.path("parameters")) {
            if (name.equals(parameter.path("name").asText())) {
                return parameter;
            }
        }
        return fail("Missing parameter: " + name);
    }

    private static void assertFormatlessNumbersAbsent(JsonNode node, String path) {
        if (node.isObject()) {
            if ("number".equals(node.path("type").asText()) && !node.has("format")) {
                fail("A number with no format is a decimal that was not converted to a string: " + path);
            }
            node.properties().forEach(field ->
                    assertFormatlessNumbersAbsent(field.getValue(), path + "." + field.getKey()));
        } else if (node.isArray()) {
            for (var index = 0; index < node.size(); index++) {
                assertFormatlessNumbersAbsent(node.get(index), path + "[" + index + "]");
            }
        }
    }
}
