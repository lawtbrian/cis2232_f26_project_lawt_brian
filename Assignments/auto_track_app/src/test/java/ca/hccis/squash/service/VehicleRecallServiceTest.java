
package ca.hccis.squash.service;

import ca.hccis.squash.entity.VehicleRecallResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests JSON processing for the NHTSA Vehicle Recalls API.
 *
 * @author Brian Lawt
 * @since 20261207
 * Course: CIS-2232
 * Assignment 4 - External API Integration
 */
class VehicleRecallServiceTest {

    @Test
    void testEmptyRecallResults() {

        VehicleRecallService service =
                new VehicleRecallService();

        String json = """
                {
                    "Count": 0,
                    "Message": "Results returned successfully",
                    "results": []
                }
                """;

        VehicleRecallResponse response =
                service.processJson(json);

        assertEquals(0, response.getCount());
        assertNotNull(response.getResults());
        assertTrue(response.getResults().isEmpty());

        assertEquals("Results returned successfully",
                response.getMessage());
    }
}
