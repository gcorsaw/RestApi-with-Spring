package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
public class GiftController {

    private final GiftRepository giftRepository;

    public GiftController(GiftRepository giftRepository) {
        this.giftRepository = giftRepository;
    }

    @GetMapping("/hello")
    public ResponseEntity<Map<String, String>> sayHello() {
        Gift gift = new Gift("Book", 19.99, false);
        return ResponseEntity.ok(Map.of("message", gift.getGreeting(), "giftName", gift.getName()));
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> payload) {
        Integer accountId = giftRepository.addUser(
                payload.get("user_account"),
                payload.get("user_password"),
                payload.get("username")
        );

        if (accountId != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("account_id", accountId));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Failed to create user"));
    }

    @PostMapping("/recipients")
    public ResponseEntity<?> createRecipient(@RequestBody Map<String, Object> payload) {
        Integer recipientId = giftRepository.addGiftRecipient(
                ((Number) payload.get("account_id")).intValue(),
                (String) payload.get("recipient_name")
        );

        if (recipientId != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("recipient_id", recipientId));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Failed to add recipient"));
    }

    @PostMapping("/gifts")
    public ResponseEntity<?> createGift(@RequestBody Map<String, Object> payload) {
        Integer giftId = giftRepository.addGift(
                ((Number) payload.get("account_id")).intValue(),
                ((Number) payload.get("recipient_id")).intValue(),
                (String) payload.get("gift_name"),
                (String) payload.get("gift_url"),
                ((Number) payload.get("requested_gift_amount")).intValue(),
                new BigDecimal(payload.get("cost_of_gift").toString()),
                (String) payload.get("gift_color"),
                (String) payload.get("gift_size")
        );

        if (giftId != null) {
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("gift_id", giftId));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Failed to add gift"));
    }

    @GetMapping("/gifts")
    public ResponseEntity<List<Map<String, Object>>> fetchGifts(
            @RequestParam int recipientId,
            @RequestParam int accountId
    ) {
        return ResponseEntity.ok(giftRepository.findGiftsByRecipient(recipientId, accountId));
    }

    @PutMapping("/gifts/{giftId}")
    public ResponseEntity<?> modifyGift(@PathVariable int giftId, @RequestBody Map<String, Object> payload) {
        boolean updated = giftRepository.updateGift(
                giftId,
                ((Number) payload.get("account_id")).intValue(),
                (String) payload.get("gift_name"),
                (String) payload.get("gift_url"),
                ((Number) payload.get("requested_gift_amount")).intValue(),
                new BigDecimal(payload.get("cost_of_gift").toString()),
                (String) payload.get("gift_color"),
                (String) payload.get("gift_size")
        );

        if (updated) {
            return ResponseEntity.ok(Map.of("message", "Gift updated successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("error", "Gift not found or unauthorized")
        );
    }

    @DeleteMapping("/gifts/{giftId}")
    public ResponseEntity<?> removeGift(@PathVariable int giftId, @RequestParam int accountId) {
        if (giftRepository.deleteGift(giftId, accountId)) {
            return ResponseEntity.ok(Map.of("message", "Gift deleted successfully"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                Map.of("error", "Gift not found or unauthorized")
        );
    }
}
