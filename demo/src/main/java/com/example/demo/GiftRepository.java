package com.example.demo;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Repository
public class GiftRepository {

    private final JdbcClient jdbcClient;

    public GiftRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Integer addUser(String userAccount, String passwordHash, String username) {
        String sql = """
                INSERT INTO user_account (user_account, user_password, username)
                VALUES (?, ?, ?) RETURNING account_id
                """;
        try {
            return jdbcClient.sql(sql)
                    .params(userAccount, passwordHash, username)
                    .query(Integer.class)
                    .optional()
                    .orElse(null);
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Integer addGiftRecipient(int accountId, String recipientName) {
        String sql = """
                INSERT INTO gift_recipient (account_id, recipient_name)
                VALUES (?, ?) RETURNING recipient_id
                """;
        try {
            return jdbcClient.sql(sql)
                    .params(accountId, recipientName)
                    .query(Integer.class)
                    .optional()
                    .orElse(null);
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Integer addGift(
            int accountId,
            int recipientId,
            String giftName,
            String giftUrl,
            int requestedAmount,
            BigDecimal costOfGift,
            String giftColor,
            String giftSize
    ) {
        String sql = """
                INSERT INTO gift (account_id, recipient_id, gift_name, gift_url,
                                  requested_gift_amount, cost_of_gift, gift_color, gift_size)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING gift_id
                """;
        try {
            return jdbcClient.sql(sql)
                    .params(accountId, recipientId, giftName, giftUrl,
                            requestedAmount, costOfGift, giftColor, giftSize)
                    .query(Integer.class)
                    .optional()
                    .orElse(null);
        } catch (DataAccessException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Map<String, Object>> findGiftsByRecipient(int recipientId, int accountId) {
        String sql = """
                SELECT g.gift_id, g.gift_name, g.gift_url, g.requested_gift_amount,
                       g.cost_of_gift, g.gift_color, g.gift_size, r.recipient_name
                FROM gift g
                JOIN gift_recipient r ON r.recipient_id = g.recipient_id
                WHERE g.recipient_id = ? AND g.account_id = ?
                ORDER BY g.gift_name
                """;
        return jdbcClient.sql(sql)
                .params(recipientId, accountId)
                .query()
                .listOfRows();
    }

    public boolean updateGift(
            int giftId,
            int accountId,
            String giftName,
            String giftUrl,
            int requestedAmount,
            BigDecimal costOfGift,
            String giftColor,
            String giftSize
    ) {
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
        try {
            return jdbcClient.sql(sql)
                    .params(giftName, giftUrl, requestedAmount, costOfGift,
                            giftColor, giftSize, giftId, accountId)
                    .update() > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteGift(int giftId, int accountId) {
        String sql = "DELETE FROM gift WHERE gift_id = ? AND account_id = ?";
        try {
            return jdbcClient.sql(sql)
                    .params(giftId, accountId)
                    .update() > 0;
        } catch (DataAccessException e) {
            e.printStackTrace();
            return false;
        }
    }
}
