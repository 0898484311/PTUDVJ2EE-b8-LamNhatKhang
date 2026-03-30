package com.example.boilerplate.controller;

import com.example.boilerplate.dto.CartItem;
import com.example.boilerplate.entity.Item;
import com.example.boilerplate.entity.Order;
import com.example.boilerplate.entity.OrderDetail;
import com.example.boilerplate.repository.ItemRepository;
import com.example.boilerplate.repository.OrderDetailRepository;
import com.example.boilerplate.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final ItemRepository itemRepository;
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;

    public CartController(ItemRepository itemRepository, OrderRepository orderRepository, OrderDetailRepository orderDetailRepository) {
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
    }

    @SuppressWarnings("unchecked")
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
        }
        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        model.addAttribute("cart", cart);
        model.addAttribute("total", total);
        return "cart";
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/add")
    public String addToCart(@RequestParam Long itemId, @RequestParam(defaultValue = "1") int quantity, HttpSession session, RedirectAttributes redirectAttributes) {
        if (quantity < 1) quantity = 1;

        Optional<Item> itemOpt = itemRepository.findById(itemId);
        if (itemOpt.isPresent()) {
            Item item = itemOpt.get();
            List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
            if (cart == null) {
                cart = new ArrayList<>();
                session.setAttribute("cart", cart);
            }

            boolean exists = false;
            for (CartItem ci : cart) {
                if (ci.getId().equals(itemId)) {
                    ci.setQuantity(ci.getQuantity() + quantity);
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                cart.add(new CartItem(item.getId(), item.getName(), item.getImage(), item.getPriceOrCredit(), quantity));
            }
            redirectAttributes.addFlashAttribute("successMessage", "Added " + item.getName() + " to cart");
        }
        return "redirect:/home";
    }

    @SuppressWarnings("unchecked")
    @PostMapping("/checkout")
    public String checkout(HttpSession session, RedirectAttributes redirectAttributes) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cart is empty!");
            return "redirect:/cart";
        }

        double total = cart.stream().mapToDouble(CartItem::getSubtotal).sum();

        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(total);
        orderRepository.save(order);

        for (CartItem ci : cart) {
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setItem(itemRepository.findById(ci.getId()).orElse(null));
            detail.setPrice(ci.getPrice());
            detail.setQuantity(ci.getQuantity());
            orderDetailRepository.save(detail);
        }

        session.removeAttribute("cart");
        redirectAttributes.addFlashAttribute("successMessage", "Checkout successful!");
        return "redirect:/home";
    }
}
