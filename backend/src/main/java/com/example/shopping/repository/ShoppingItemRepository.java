package com.example.shopping.repository;

import com.example.shopping.model.ShoppingItem;
import com.example.shopping.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ShoppingItemRepository extends JpaRepository<ShoppingItem, Long> {
    List<ShoppingItem> findByUserOrderByPositionAsc(User user);
    Optional<ShoppingItem> findByIdAndUser(Long id, User user);
    boolean existsByUserAndNameIgnoreCase(User user, String name);

    @Query("select coalesce(max(i.position), -1) from ShoppingItem i where i.user = :user")
    int maxPosition(@Param("user") User user);
}
