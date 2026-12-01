package com.example.shopping.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "shopping_items",
       uniqueConstraints = @UniqueConstraint(name = "uq_item_name_per_user", columnNames = {"user_id", "name"}))
public class ShoppingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, precision = 9, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private boolean purchased;

    /** Position in the list, 0-based. Used for reordering. */
    @Column(name = "sort_order", nullable = false)
    private int position;

    protected ShoppingItem() {}

    public ShoppingItem(User user, String name, BigDecimal price, int quantity, int position) {
        this.user = user;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.position = position;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public boolean isPurchased() { return purchased; }
    public int getPosition() { return position; }
    public void setPurchased(boolean purchased) { this.purchased = purchased; }
    public void setPosition(int position) { this.position = position; }
}
