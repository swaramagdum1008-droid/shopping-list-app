package com.example.shopping.web;

import com.example.shopping.dto.AddItemRequest;
import com.example.shopping.dto.PurchasedRequest;
import com.example.shopping.dto.ReorderRequest;
import com.example.shopping.dto.LimitRequest;
import com.example.shopping.dto.ShareRequest;
import com.example.shopping.dto.ListResponse;

import com.example.shopping.service.CurrentUser;
import com.example.shopping.service.EmailService;
import com.example.shopping.service.ShoppingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ShoppingController {

    private final ShoppingService shopping;
    private final EmailService email;
    private final CurrentUser currentUser;

    public ShoppingController(ShoppingService shopping, EmailService email, CurrentUser currentUser) {
        this.shopping = shopping;
        this.email = email;
        this.currentUser = currentUser;
    }

    @GetMapping("/list")
    public ListResponse list() {
        return shopping.getList(currentUser.username());
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ListResponse add(@Valid @RequestBody AddItemRequest r) {
        return shopping.addItem(currentUser.username(), r.name(), r.price(), r.quantity());
    }

    @PatchMapping("/items/{id}/purchased")
    public ListResponse setPurchased(@PathVariable Long id, @Valid @RequestBody PurchasedRequest r) {
        return shopping.setPurchased(currentUser.username(), id, r.purchased());
    }

    @DeleteMapping("/items/{id}")
    public ListResponse remove(@PathVariable Long id) {
        return shopping.removeItem(currentUser.username(), id);
    }

    @PutMapping("/items/order")
    public ListResponse reorder(@Valid @RequestBody ReorderRequest r) {
        return shopping.reorder(currentUser.username(), r.ids());
    }

    @PutMapping("/limit")
    public ListResponse setLimit(@Valid @RequestBody LimitRequest r) {
        return shopping.setSpendingLimit(currentUser.username(), r.limit());
    }

    @PostMapping("/share")
    public Map<String, String> share(@Valid @RequestBody ShareRequest r) {
        email.shareList(currentUser.username(), r.to());
        return Map.of("message", "Shopping list sent to " + r.to());
    }
}
