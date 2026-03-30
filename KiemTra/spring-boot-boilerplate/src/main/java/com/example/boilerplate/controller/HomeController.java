package com.example.boilerplate.controller;

import com.example.boilerplate.entity.Item;
import com.example.boilerplate.repository.CategoryRepository;
import com.example.boilerplate.repository.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    public HomeController(ItemRepository itemRepository, CategoryRepository categoryRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping({"", "/", "/home"})
    public String home(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String sort,
            Model model) {
        
        Sort pageSort = Sort.unsorted();
        if ("priceAsc".equals(sort)) {
            pageSort = Sort.by(Sort.Direction.ASC, "priceOrCredit");
        } else if ("priceDesc".equals(sort)) {
            pageSort = Sort.by(Sort.Direction.DESC, "priceOrCredit");
        }
        
        Pageable pageable = PageRequest.of(page, size, pageSort);
        Page<Item> itemPage;
        
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null;

        if (hasCategory && hasKeyword) {
            itemPage = itemRepository.findByCategoryIdAndNameContainingIgnoreCase(categoryId, keyword.trim(), pageable);
        } else if (hasCategory) {
            itemPage = itemRepository.findByCategoryId(categoryId, pageable);
        } else if (hasKeyword) {
            itemPage = itemRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        } else {
            itemPage = itemRepository.findAll(pageable);
        }

        model.addAttribute("itemPage", itemPage);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sort", sort);
        
        return "home";
    }
}
