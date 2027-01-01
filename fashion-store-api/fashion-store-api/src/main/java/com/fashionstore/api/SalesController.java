
package com.fashionstore.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
@CrossOrigin(origins = "*")
public class SalesController {

    private final JdbcTemplate jdbcTemplate;

    public SalesController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Order request classes
    public record SaleItem(int productId, int quantity) {}

    public record SaleRequest(
        String customerName,
        List<SaleItem> items
    ) {}

    // Place customer order
    @PostMapping
    @Transactional
    public ResponseEntity<?> placeOrder(
            @RequestBody SaleRequest request) {

        try {
            if (request.customerName() == null ||
                request.customerName().isBlank() ||
                request.items() == null ||
                request.items().isEmpty()) {

                return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid order details"));
            }

            BigDecimal grandTotal = BigDecimal.ZERO;

            for (SaleItem item : request.items()) {

                if (item.productId() <= 0 || item.quantity() <= 0) {
                    throw new IllegalArgumentException(
                        "Invalid product or quantity");
                }

                // Get product price
                List<BigDecimal> prices = jdbcTemplate.query(
                    "SELECT price FROM products WHERE product_id = ?",
                    (rs, rowNum) -> rs.getBigDecimal("price"),
                    item.productId()
                );

                if (prices.isEmpty()) {
                    throw new IllegalArgumentException(
                        "Product not found");
                }

                BigDecimal price = prices.get(0);

                // Reduce stock only when enough stock is available
                int updated = jdbcTemplate.update(
                    """
                    UPDATE products
                    SET stock = stock - ?
                    WHERE product_id = ? AND stock >= ?
                    """,
                    item.quantity(),
                    item.productId(),
                    item.quantity()
                );

                if (updated == 0) {
                    throw new IllegalArgumentException(
                        "Not enough stock for product ID: "
                        + item.productId());
                }

                // Calculate item total
                BigDecimal itemTotal = price.multiply(
                    BigDecimal.valueOf(item.quantity())
                );

                grandTotal = grandTotal.add(itemTotal);

                // Save sale into database
                jdbcTemplate.update(
                    """
                    INSERT INTO sales
                    (product_id, customer_name, quantity, total)
                    VALUES (?, ?, ?, ?)
                    """,
                    item.productId(),
                    request.customerName(),
                    item.quantity(),
                    itemTotal
                );
            }

            return ResponseEntity.ok(
                Map.of(
                    "message", "Order placed successfully!",
                    "total", grandTotal
                )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest()
                .body(Map.of("message", e.getMessage()));
        }
    }


    // Get customer order history
    @GetMapping("/history")
    public List<Map<String, Object>> getOrderHistory() {

        String sql = """
            SELECT
                s.sale_id,
                s.customer_name,
                p.name AS product_name,
                s.quantity,
                s.total,
                s.sale_date
            FROM sales s
            JOIN products p
                ON s.product_id = p.product_id
            ORDER BY s.sale_date DESC
            """;

        return jdbcTemplate.queryForList(sql);
    }

}
