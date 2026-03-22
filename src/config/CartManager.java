package config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CartManager {

    private static final Map<Integer, CartItem> CART_ITEMS = new LinkedHashMap<>();

    private CartManager() {
    }

    public static void addItem(int productId, String productName, double price, int quantity) {
        CartItem existing = CART_ITEMS.get(productId);

        if (existing == null) {
            CART_ITEMS.put(productId, new CartItem(productId, productName, price, quantity));
            return;
        }

        existing.setQuantity(existing.getQuantity() + quantity);
    }

    public static void updateItemQuantity(int productId, int quantity) {
        if (quantity <= 0) {
            CART_ITEMS.remove(productId);
            return;
        }

        CartItem existing = CART_ITEMS.get(productId);
        if (existing != null) {
            existing.setQuantity(quantity);
        }
    }

    public static void removeItem(int productId) {
        CART_ITEMS.remove(productId);
    }

    public static List<CartItem> getItems() {
        return new ArrayList<>(CART_ITEMS.values());
    }

    public static int getQuantity(int productId) {
        CartItem item = CART_ITEMS.get(productId);
        return item == null ? 0 : item.getQuantity();
    }

    public static int getTotalQuantity() {
        int total = 0;
        for (CartItem item : CART_ITEMS.values()) {
            total += item.getQuantity();
        }
        return total;
    }

    public static double getTotalAmount() {
        double total = 0;
        for (CartItem item : CART_ITEMS.values()) {
            total += item.getSubtotal();
        }
        return total;
    }

    public static boolean isEmpty() {
        return CART_ITEMS.isEmpty();
    }

    public static void clear() {
        CART_ITEMS.clear();
    }
}
