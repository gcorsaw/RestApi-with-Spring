package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SpringBootApplication
@RestController
public class DemoApplication {
	private static final String URL = "jdbc:postgresql://localhost:8081/gifts_registry";
	private static final String USER = "Test User";
	private static final String PASSWORD = "TestPassword";

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

	@GetMapping("/hello")
	public ResponseEntity<Map<String, String>> sayHello(){
		Gift gift = new Gift("Book", 19.99, false);
		return ResponseEntity.ok(Map.of(
			"message", gift.getGreeting(),
			"giftName", gift.getName()
		));
	}

	@PostMapping("/users")
	public ResponseEntity<?> createUser(@RequestBody Map<String, String> payload){
		Integer accountId = addUser(
			payload.get("user_account"),
			payload.get("user_password"),
			payload.get("username")
		);

		if (accountId != null){
			return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("account_id", accountId));
		}
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Failed to create user"));
	}

	private Integer addUser(String userAccount, String passwordHash, String username) {
		String sql = "INSERT INTO user_account (user_account, user_password, username) VALUES (?, ?, ?) RETURNING account_id";

		try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
			PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, userAccount);
			pstmt.setString(2, passwordHash);
			pstmt.setString(3, username);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("account_id");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return null;
	}

	@PostMapping("/recipients")
	public ResponseEntity<?> createRecipient(@RequestBody Map<String, Object> payload){
		Integer recipientId = addGiftRecipient(
			((Number) payload.get("account_id")).intValue(),
			(String) payload.get("recipient_name")
		);

		if(recipientId != null){
			return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("recipient_id", recipientId));
		}
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Failed to add recipient"));
	}

	private Integer addGiftRecipient(int accountId, String recipientName) {
        String sql = "INSERT INTO gift_recipient (account_id, recipient_name) VALUES (?, ?) RETURNING recipient_id";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);
            pstmt.setString(2, recipientName);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("recipient_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

	@PostMapping("/gifts")
	public ResponseEntity<?> createGift(@RequestBody Map<String, Object> payload){
		Integer giftId = addGift(
			((Number) payload.get("account_id")).intValue(),
            ((Number) payload.get("recipient_id")).intValue(),
            (String) payload.get("gift_name"),
            (String) payload.get("gift_url"),
            ((Number) payload.get("requested_gift_amount")).intValue(),
            new BigDecimal(payload.get("cost_of_gift").toString()),
            (String) payload.get("gift_color"),
            (String) payload.get("gift_size")
		);
		if (giftId != null){
			return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("gift_id", giftId));
		}
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Failed to add gift"));
	}

	private Integer addGift(int accountId, int recipientId, String giftName, String giftUrl, 
	int requestedAmount, BigDecimal costOfGift, String giftColor, String giftSize){
		String sql = """
		INSERT INTO gift (account_id, recipient_id, gift_name, gift_url,
		requested_gift_amount, cost_of_gift, gift_color, gift_size)
		VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING gift_id""";

		try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);
            pstmt.setInt(2, recipientId);
            pstmt.setString(3, giftName);
            pstmt.setString(4, giftUrl);
            pstmt.setInt(5, requestedAmount);
            pstmt.setBigDecimal(6, costOfGift);
            pstmt.setString(7, giftColor);
            pstmt.setString(8, giftSize);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("gift_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
	}

	@GetMapping("/gifts")
	public ResponseEntity<List<Map<String, Object>>> fetchGifts(@RequestParam int recipientId, @RequestParam int accountId){
		String sql = """
			SELECT g.gift_id, g.gift_name, g.gift_url, g.requested_gift_amount,
            g.cost_of_gift, g.gift_color, g.gift_size, r.recipient_name
            FROM gift g
            JOIN gift_recipient r ON r.recipient_id = g.recipient_id
            WHERE g.recipient_id = ? AND g.account_id = ?
            ORDER BY g.gift_name 
		""";
		List<Map<String, Object>> gifts = new ArrayList<>();
		
		try(Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
			PreparedStatement pstmt = conn.prepareStatement(sql)){
				pstmt.setInt(1, recipientId);
				pstmt.setInt(2, accountId);

				try(ResultSet result = pstmt.executeQuery()){
					while(result.next()){
						Map<String, Object> gift = new HashMap<>();
						gift.put("gift_id", result.getInt("gift_id"));
						gift.put("gift_name", result.getString("gift_name"));
						gift.put("gift_url", result.getString("gift_url"));
						gift.put("requested_gift_amount", result.getInt("requested_gift_amount"));
						gift.put("cost_of_gift", result.getBigDecimal("cost_of_gift"));
						gift.put("gift_color", result.getString("gift_color"));
						gift.put("gift_size", result.getString("gift_size"));
						gift.put("recipient_name", result.getString("recipient_name"));
						gifts.add(gift);
					}
				}
		} catch (SQLException e){
			e.printStackTrace();
		}
		return ResponseEntity.ok(gifts);
	}

	@PutMapping("/gifts/{giftId}")
	public ResponseEntity<?> modifyGift(@PathVariable int giftId, @RequestBody Map<String, Object> payload){
		boolean updated = updateGift(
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
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Gift not found or unauthorized"));
	}

	private boolean updateGift(int giftId, int accountId, String giftName, String giftUrl,
                               int requestedAmount, BigDecimal costOfGift, String giftColor, String giftSize) {
        String sql = """
            UPDATE gift
            SET gift_name = ?,
                gift_url = ?,
                requested_gift_amount = ?,
                cost_of_gift = ?,
                gift_color = ?,
                gift_size = ?
            WHERE gift_id = ? AND account_id = ?
            """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, giftName);
            pstmt.setString(2, giftUrl);
            pstmt.setInt(3, requestedAmount);
            pstmt.setBigDecimal(4, costOfGift);
            pstmt.setString(5, giftColor);
            pstmt.setString(6, giftSize);
            pstmt.setInt(7, giftId);
            pstmt.setInt(8, accountId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

	@DeleteMapping("/gifts/{giftId}")
	public ResponseEntity<?> removeGift(@PathVariable int giftId, @RequestParam int accountId){
		if (deleteGift(giftId, accountId)){
			return ResponseEntity.ok(Map.of("message", "Gift deleted successfully"));
		}
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Gift not found or unauthorized"));
	}

	private boolean deleteGift(int giftId, int accountId){
		String sql = "DELETE FROM gift WHERE gift_id = ? AND account_id = ?";

		try (Connection connect = DriverManager.getConnection(URL, USER, PASSWORD);
			PreparedStatement pstmt = connect.prepareStatement(sql)){
				pstmt.setInt(1, giftId);
				pstmt.setInt(2, accountId);

				return pstmt.executeUpdate() > 0;
		}catch (SQLException e){
			e.printStackTrace();
			return false;
		}
	}
}