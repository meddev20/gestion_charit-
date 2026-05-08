package com.charity.app.controller;

import com.charity.app.model.CharityAction;
import com.charity.app.model.Donation;
import com.charity.app.model.MediaDocument;
import com.charity.app.model.enums.Category;
import com.charity.app.repository.DonationRepository;
import com.charity.app.service.CharityActionService;
import com.charity.app.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/actions")
@RequiredArgsConstructor
public class CharityActionController {

    private final CharityActionService charityActionService;
    private final MediaService mediaService;
    private final DonationRepository donationRepository;

    @GetMapping("/{id}")
    public String showActionDetail(@PathVariable Long id, Model model) {
        CharityAction action = charityActionService.findById(id);
        List<MediaDocument> media = mediaService.findByActionId(id);
        List<Donation> recentDonations = donationRepository.findTop5ByCharityActionIdOrderByCreatedAtDesc(id);
        
        model.addAttribute("action", action);
        model.addAttribute("mediaList", media);
        model.addAttribute("recentDonations", recentDonations);
        return "actions/detail";
    }

    @GetMapping
    public String listAllActions(Model model,
                                 @RequestParam(required = false) Category category,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "9") int size) {
        
        Page<CharityAction> actionPage = charityActionService.searchActions(category, keyword, PageRequest.of(page, size));
        
        model.addAttribute("actions", actionPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", actionPage.getTotalPages());
        model.addAttribute("categories", Category.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("keyword", keyword);
        
        return "public/actions";
    }
}
