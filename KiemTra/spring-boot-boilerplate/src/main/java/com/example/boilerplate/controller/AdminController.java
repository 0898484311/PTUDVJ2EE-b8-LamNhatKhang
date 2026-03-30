package com.example.boilerplate.controller;

import com.example.boilerplate.entity.Item;
import com.example.boilerplate.entity.Category;
import com.example.boilerplate.repository.ItemRepository;
import com.example.boilerplate.repository.CategoryRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/items")
public class AdminController {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    public AdminController(ItemRepository itemRepository, CategoryRepository categoryRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("item", new Item());
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/item-form";
    }

    @PostMapping("/create")
    public String createItem(@ModelAttribute Item item, @RequestParam(required = false) String newCategoryName) {
        handleNewCategory(item, newCategoryName);
        itemRepository.save(item);
        return "redirect:/home";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Item item = itemRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid item Id:" + id));
        model.addAttribute("item", item);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/item-form";
    }

    @PostMapping("/update/{id}")
    public String updateItem(@PathVariable Long id, @ModelAttribute Item item, @RequestParam(required = false) String newCategoryName) {
        handleNewCategory(item, newCategoryName);
        item.setId(id);
        itemRepository.save(item);
        return "redirect:/home";
    }

    private void handleNewCategory(Item item, String newCategoryName) {
        if (newCategoryName != null && !newCategoryName.trim().isEmpty()) {
            String name = newCategoryName.trim();
            Category cat = categoryRepository.findByNameIgnoreCase(name).orElse(null);
            if (cat == null) {
                cat = new Category();
                cat.setName(name);
                cat = categoryRepository.save(cat);
            }
            item.setCategory(cat);
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteItem(@PathVariable Long id) {
        itemRepository.deleteById(id);
        return "redirect:/home";
    }

    @GetMapping("/categories/create")
    public String showCreateCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category-form";
    }

    @PostMapping("/categories/create")
    public String createCategory(@ModelAttribute Category category) {
        categoryRepository.save(category);
        return "redirect:/home";
    }
}
