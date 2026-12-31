package com.automation.tests.booking;

import static com.automation.tests.booking.BookingContractTests.BOOKING_LIST_SCHEMA;
import static com.automation.tests.booking.BookingContractTests.BOOKING_SCHEMA;
import static com.automation.tests.booking.BookingContractTests.CREATED_BOOKING_SCHEMA;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import com.automation.utils.JsonResource;
import com.fasterxml.jackson.core.JsonPointer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import java.util.Map;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Proves that the booking schemas reject broken responses, so that a passing contract test means something.
 *
 * <p>These tests make no API calls and need no credentials.
 */
public class BookingSchemaTests {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Object REMOVED = null;

    /** Each row breaks one field of a valid document: schema, field, and the invalid value. */
    @DataProvider
    public Object[][] contractViolations() {
        return new Object[][] {
            {BOOKING_SCHEMA, "/lastname", REMOVED},
            {BOOKING_SCHEMA, "/totalprice", "150"},
            {BOOKING_SCHEMA, "/totalprice", 150.75},
            {BOOKING_SCHEMA, "/depositpaid", "true"},
            {BOOKING_SCHEMA, "/bookingdates", REMOVED},
            {BOOKING_SCHEMA, "/bookingdates/checkin", REMOVED},
            {BOOKING_SCHEMA, "/bookingdates/checkout", "05-02-2030"},
            {BOOKING_SCHEMA, "/undocumented", "value"},
            {CREATED_BOOKING_SCHEMA, "/bookingid", REMOVED},
            {CREATED_BOOKING_SCHEMA, "/bookingid", "1"},
            {CREATED_BOOKING_SCHEMA, "/booking", REMOVED},
            {CREATED_BOOKING_SCHEMA, "/booking/bookingdates/checkin", 20300201},
            {BOOKING_LIST_SCHEMA, "/0/bookingid", REMOVED},
            {BOOKING_LIST_SCHEMA, "/0/bookingid", "1"}
        };
    }

    @Test(dataProvider = "contractViolations", description = "Schemas reject a document with one invalid field")
    public void schemaRejectsContractViolation(String schema, String field, Object invalidValue) {
        JsonNode document = validDocument(schema);
        assertThat(matchesSchema(document, schema)).as("unmodified document is valid").isTrue();

        breakField(document, JsonPointer.compile(field), invalidValue);

        assertThat(matchesSchema(document, schema)).as("document with invalid %s is valid", field).isFalse();
    }

    private static boolean matchesSchema(JsonNode document, String schema) {
        return matchesJsonSchemaInClasspath(schema).matches(document.toString());
    }

    private static JsonNode validDocument(String schema) {
        JsonNode booking = JsonResource.read("testdata/new-booking.json", JsonNode.class);
        return switch (schema) {
            case BOOKING_SCHEMA -> booking;
            case CREATED_BOOKING_SCHEMA -> MAPPER.valueToTree(Map.of("bookingid", 1, "booking", booking));
            case BOOKING_LIST_SCHEMA -> MAPPER.valueToTree(List.of(Map.of("bookingid", 1)));
            default -> throw new IllegalArgumentException("No valid document for schema: " + schema);
        };
    }

    private static void breakField(JsonNode document, JsonPointer field, Object invalidValue) {
        ObjectNode parent = (ObjectNode) document.at(field.head());
        String name = field.last().getMatchingProperty();
        if (invalidValue == REMOVED) {
            parent.remove(name);
        } else {
            parent.set(name, MAPPER.valueToTree(invalidValue));
        }
    }
}
