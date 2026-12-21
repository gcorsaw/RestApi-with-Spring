package com.example.demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GiftRegistryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void fullGiftLifecycle_CreateFetchUpdateDelete_SucceedsAgainstPostgres() throws Exception {
        String uniqueEmail = "grace+" + UUID.randomUUID() + "@example.com";

        // 1. Create User
        String userPayload = """
                {
                    "user_account": "%s",
                    "user_password": "hashedpassword123",
                    "username": "Grace"
                }
                """.formatted(uniqueEmail);

        MvcResult userResult = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.account_id").isNumber())
                .andReturn();

        int accountId = objectMapper.readTree(userResult.getResponse().getContentAsString())
                .get("account_id").asInt();

        // 2. Create Recipient
        String recipientPayload = """
                {
                    "account_id": %d,
                    "recipient_name": "Alex"
                }
                """.formatted(accountId);

        MvcResult recipientResult = mockMvc.perform(post("/recipients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recipientPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recipient_id").isNumber())
                .andReturn();

        int recipientId = objectMapper.readTree(recipientResult.getResponse().getContentAsString())
                .get("recipient_id").asInt();

        // 3. Create Gift
        String giftPayload = """
                {
                    "account_id": %d,
                    "recipient_id": %d,
                    "gift_name": "Mechanical Keyboard",
                    "gift_url": "https://example.com",
                    "requested_gift_amount": 1,
                    "cost_of_gift": 129.99,
                    "gift_color": "Black",
                    "gift_size": "TKL"
                }
                """.formatted(accountId, recipientId);

        MvcResult giftResult = mockMvc.perform(post("/gifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(giftPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gift_id").isNumber())
                .andReturn();

        int giftId = objectMapper.readTree(giftResult.getResponse().getContentAsString())
                .get("gift_id").asInt();

        // 4. Fetch Gifts & Verify
        mockMvc.perform(get("/gifts")
                        .param("recipientId", String.valueOf(recipientId))
                        .param("accountId", String.valueOf(accountId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gift_id").value(giftId))
                .andExpect(jsonPath("$[0].gift_name").value("Mechanical Keyboard"))
                .andExpect(jsonPath("$[0].recipient_name").value("Alex"));

        // 5. Update Gift
        String updatePayload = """
                {
                    "account_id": %d,
                    "gift_name": "Wireless Mechanical Keyboard",
                    "gift_url": "https://example.com",
                    "requested_gift_amount": 2,
                    "cost_of_gift": 149.99,
                    "gift_color": "White",
                    "gift_size": "Full"
                }
                """.formatted(accountId);

        mockMvc.perform(put("/gifts/" + giftId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Gift updated successfully"));

        // 6. Verify Updated Values
        mockMvc.perform(get("/gifts")
                        .param("recipientId", String.valueOf(recipientId))
                        .param("accountId", String.valueOf(accountId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gift_name").value("Wireless Mechanical Keyboard"))
                .andExpect(jsonPath("$[0].requested_gift_amount").value(2));

        // 7. Delete Gift
        mockMvc.perform(delete("/gifts/" + giftId)
                        .param("accountId", String.valueOf(accountId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Gift deleted successfully"));

        // 8. Verify Gift Was Removed
        mockMvc.perform(get("/gifts")
                        .param("recipientId", String.valueOf(recipientId))
                        .param("accountId", String.valueOf(accountId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
