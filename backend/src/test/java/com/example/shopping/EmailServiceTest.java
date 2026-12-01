package com.example.shopping;

import com.example.shopping.dto.ItemDto;
import com.example.shopping.dto.ListResponse;
import com.example.shopping.service.EmailService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailServiceTest {

    @Test
    void bodyListsItemsTotalAndLimit() {
        ListResponse list = new ListResponse(
                List.of(new ItemDto(1L, "Milk", new BigDecimal("1.50"), 2, true, 0),
                        new ItemDto(2L, "Bread", new BigDecimal("2.00"), 1, false, 1)),
                new BigDecimal("5.00"), new BigDecimal("10.00"), false);

        String body = EmailService.buildBody("sam", list);

        assertTrue(body.contains("[x] Milk x2"));
        assertTrue(body.contains("[ ] Bread x1"));
        assertTrue(body.contains("Total: £5.00"));
        assertTrue(body.contains("limit £10.00"));
    }
}
