package com.learning.java.lld.shoppingcart.model;

import com.learning.java.lld.onlineshopping.domain.CartItem;

import java.util.List;
import java.util.UUID;

public class Cart {
    private UUID cartId;
    private UUID userId;
    List<CartItem> cartItems;
}
