package com.sanjaynaidu.inventory.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAndFetchProduct() throws Exception {
        String payload = """
                {"sku":"SKU-1","name":"Keyboard","price":49.99,"stockQuantity":10}
                """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.stockQuantity").value(10));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("SKU-1"));
    }

    @Test
    void reservesStockWhenAvailable() throws Exception {
        String payload = """
                {"sku":"SKU-2","name":"Mouse","price":19.99,"stockQuantity":5}
                """;

        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andReturn().getResponse().getContentAsString();

        Long id = Long.valueOf(response.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mockMvc.perform(post("/api/products/" + id + "/reserve").param("quantity", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stockQuantity").value(2));
    }

    @Test
    void rejectsReserveWhenInsufficientStock() throws Exception {
        String payload = """
                {"sku":"SKU-3","name":"Monitor","price":199.99,"stockQuantity":1}
                """;

        String response = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andReturn().getResponse().getContentAsString();

        Long id = Long.valueOf(response.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mockMvc.perform(post("/api/products/" + id + "/reserve").param("quantity", "5"))
                .andExpect(status().isConflict());
    }
}
