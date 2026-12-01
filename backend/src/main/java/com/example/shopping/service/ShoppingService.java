package com.example.shopping.service;

import com.example.shopping.dto.ItemDto;
import com.example.shopping.dto.ListResponse;
import com.example.shopping.exception.DuplicateItemException;
import com.example.shopping.exception.InvalidOrderException;
import com.example.shopping.exception.ItemNotFoundException;
import com.example.shopping.exception.UserNotFoundException;
import com.example.shopping.model.ShoppingItem;
import com.example.shopping.model.User;
import com.example.shopping.repository.ShoppingItemRepository;
import com.example.shopping.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * All shopping-list rules live here. Every method takes the username and only
 * ever touches that user's data, so one user can never read or change another's list.
 * Every method returns the full, up-to-date list so the UI stays simple.
 */
@Service
@Transactional
public class ShoppingService {

    private final UserRepository users;
    private final ShoppingItemRepository items;

    public ShoppingService(UserRepository users, ShoppingItemRepository items) {
        this.users = users;
        this.items = items;
    }

    @Transactional(readOnly = true)
    public ListResponse getList(String username) {
        return toResponse(findUser(username));
    }

    public ListResponse addItem(String username, String name, BigDecimal price, Integer quantity) {
        User user = findUser(username);
        String cleanName = name.trim();
        if (items.existsByUserAndNameIgnoreCase(user, cleanName)) {
            throw new DuplicateItemException(cleanName);
        }
        BigDecimal safePrice = (price == null ? BigDecimal.ZERO : price).setScale(2);
        int safeQuantity = quantity == null ? 1 : quantity;
        items.save(new ShoppingItem(user, cleanName, safePrice, safeQuantity, items.maxPosition(user) + 1));
        return toResponse(user);
    }

    public ListResponse setPurchased(String username, Long itemId, boolean purchased) {
        User user = findUser(username);
        findItem(user, itemId).setPurchased(purchased);
        return toResponse(user);
    }

    public ListResponse removeItem(String username, Long itemId) {
        User user = findUser(username);
        items.delete(findItem(user, itemId));
        return toResponse(user);
    }

    /** Expects the ids of ALL of the user's items, in the new order. */
    public ListResponse reorder(String username, List<Long> orderedIds) {
        User user = findUser(username);
        Map<Long, ShoppingItem> byId = items.findByUserOrderByPositionAsc(user).stream()
                .collect(Collectors.toMap(ShoppingItem::getId, Function.identity()));
        if (orderedIds.size() != byId.size() || !byId.keySet().equals(new HashSet<>(orderedIds))) {
            throw new InvalidOrderException();
        }
        for (int i = 0; i < orderedIds.size(); i++) {
            Long itemId = orderedIds.get(i);
            ShoppingItem item = byId.get(itemId);
            item.setPosition(i);
        }
        return toResponse(user);
    }

    /** A null limit removes the limit. */
    public ListResponse setSpendingLimit(String username, BigDecimal limit) {
        User user = findUser(username);
        user.setSpendingLimit(limit == null ? null : limit.setScale(2, RoundingMode.HALF_UP));
        return toResponse(user);
    }

    // ---------- helpers ----------

    private User findUser(String username) {
        return users.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    private ShoppingItem findItem(User user, Long itemId) {
        // Looking up by id AND user means other people's items simply look like "not found".
        return items.findByIdAndUser(itemId, user)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
    }

    private ListResponse toResponse(User user) {
        List<ShoppingItem> list = items.findByUserOrderByPositionAsc(user);
        BigDecimal total = list.stream()
                .map(i -> i.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal limit = user.getSpendingLimit();
        boolean over = limit != null && total.compareTo(limit) > 0;
        List<ItemDto> dtos = list.stream()
                .map(i -> new ItemDto(i.getId(), i.getName(), i.getPrice(), i.getQuantity(), i.isPurchased(), i.getPosition()))
                .toList();
        return new ListResponse(dtos, total, limit, over);
    }
}