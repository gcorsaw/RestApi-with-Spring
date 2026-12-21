package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GiftController.class)
class GiftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GiftRepository giftRepository;

    @Test
    void sayHello_Returns200AndGreeting() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello from Gift!"))
                .andExpect(jsonPath("$.giftName").value("Book"));
    }

    @Test
    void createUser_ValidPayload_Returns201() throws Exception {
        when(giftRepository.addUser("grace@example.com", "secret123", "Grace")).thenReturn(1);

        String payload = """
                {
                    "user_account": "grace@example.com",
                    "user_password": "secret123",
                    "username": "Grace"
                }
                """;

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.account_id").value(1));
    }

    @Test
    void createUser_Failure_Returns400() throws Exception {
        when(giftRepository.addUser(any(), any(), any())).thenReturn(null);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Failed to create user"));
    }

    @Test
    void createRecipient_ValidPayload_Returns201() throws Exception {
        when(giftRepository.addGiftRecipient(1, "Alex")).thenReturn(10);

        String payload = """
                {
                    "account_id": 1,
                    "recipient_name": "Alex"
                }
                """;

        mockMvc.perform(post("/recipients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recipient_id").value(10));
    }

    @Test
    void createGift_ValidPayload_Returns201() throws Exception {
        when(giftRepository.addGift(eq(1), eq(10), eq("Book"), eq("https://example.com"),
                eq(1), eq(new BigDecimal("19.99")), eq("Blue"), eq("Medium")))
                .thenReturn(100);

        String payload = """
                {
                    "account_id": 1,
                    "recipient_id": 10,
                    "gift_name": "Book",
                    "gift_url": "https://example.com",
                    "requested_gift_amount": 1,
                    "cost_of_gift": 19.99,
                    "gift_color": "Blue",
                    "gift_size": "Medium"
                }
                """;

        mockMvc.perform(post("/gifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gift_id").value(100));
    }

    @Test
    void fetchGifts_Returns200AndList() throws Exception {
        when(giftRepository.findGiftsByRecipient(10, 1)).thenReturn(List.of(
                Map.of("gift_id", 100, "gift_name", "Book", "recipient_name", "Alex")
        ));

        mockMvc.perform(get("/gifts")
                        .param("recipientId", "10")
                        .param("accountId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].gift_id").value(100))
                .andExpect(jsonPath("$[0].gift_name").value("Book"));
    }

    @Test
    void modifyGift_WhenFound_Returns200() throws Exception {
        when(giftRepository.updateGift(eq(100), eq(1), anyString(), anyString(),
                anyInt(), any(BigDecimal.class), anyString(), anyString()))
                .thenReturn(true);

        String payload = """
                {
                    "account_id": 1,
                    "gift_name": "Updated Book",
                    "gift_url": "https://example.com",
                    "requested_gift_amount": 2,
                    "cost_of_gift": 24.99,
                    "gift_color": "Red",
                    "gift_size": "Large"
                }
                """;

        mockMvc.perform(put("/gifts/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Gift updated successfully"));
    }

    @Test
    void modifyGift_WhenMissing_Returns404() throws Exception {
        when(giftRepository.updateGift(anyInt(), anyInt(), anyString(), anyString(),
                anyInt(), any(BigDecimal.class), anyString(), anyString()))
                .thenReturn(false);

        String payload = """
                {
                    "account_id": 1,
                    "gift_name": "Updated Book",
                    "gift_url": "https://example.com",
                    "requested_gift_amount": 2,
                    "cost_of_gift": 24.99,
                    "gift_color": "Red",
                    "gift_size": "Large"
                }
                """;

        mockMvc.perform(put("/gifts/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Gift not found or unauthorized"));
    }

    @Test
    void removeGift_WhenFound_Returns200() throws Exception {
        when(giftRepository.deleteGift(100, 1)).thenReturn(true);

        mockMvc.perform(delete("/gifts/100")
                        .param("accountId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Gift deleted successfully"));
    }

    @Test
    void removeGift_WhenMissing_Returns404() throws Exception {
        when(giftRepository.deleteGift(999, 1)).thenReturn(false);

        mockMvc.perform(delete("/gifts/999")
                        .param("accountId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Gift not found or unauthorized"));
    }
}
