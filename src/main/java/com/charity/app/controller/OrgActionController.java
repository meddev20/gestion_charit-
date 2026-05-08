package com.charity.app.controller;

import com.charity.app.dto.CharityActionDto;
import com.charity.app.model.CharityAction;
import com.charity.app.model.Organisation;
import com.charity.app.model.User;
import com.charity.app.model.enums.Category;
import com.charity.app.repository.OrganisationRepository;
import com.charity.app.repository.UserRepository;
import com.charity.app.service.CharityActionService;
import com.charity.app.service.MediaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/org/actions")
@RequiredArgsConstructor
public class OrgActionController {

    private final CharityActionService charityActionService;
    private final OrganisationRepository organisationRepository;
    private final UserRepository userRepository;
    private final MediaService mediaService;

    @GetMapping
    public String listActions(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Organisation org = getOrganisation(userDetails);
        List<CharityAction> actions = charityActionService.findByOrganisation(org.getId());
        model.addAttribute("actions", actions);
        model.addAttribute("isApproved", org.isApproved());
        return "org/actions/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Organisation org = getOrganisation(userDetails);
        model.addAttribute("action", new CharityActionDto());
        model.addAttribute("categories", com.charity.app.model.enums.Category.values());
        model.addAttribute("mediaTypes", com.charity.app.model.enums.MediaType.values());
        return "org/actions/create";
    }

    @PostMapping("/new")
    public String createAction(@Valid @ModelAttribute("action") CharityActionDto dto,
                               BindingResult result,
                               @RequestParam(value = "file", required = false) MultipartFile file,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        Organisation org = getOrganisation(userDetails);
        
        if (file == null || file.isEmpty()) {
            result.rejectValue("mediaType", "error.action", "You must upload a media file (Image or Video) from your device.");
        }
        
        if (result.hasErrors()) {
            model.addAttribute("categories", com.charity.app.model.enums.Category.values());
            model.addAttribute("mediaTypes", com.charity.app.model.enums.MediaType.values());
            return "org/actions/create";
        }
        
        CharityAction savedAction = charityActionService.create(dto, org.getId());
        
        if (file != null && !file.isEmpty()) {
            try {
                mediaService.uploadMedia(savedAction.getId(), file);
            } catch (IOException | RuntimeException e) {
                return "redirect:/org/actions?success=created&error=media_failed";
            }
        }
        
        return "redirect:/org/actions?success=created";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        CharityAction action = charityActionService.findById(id);
        CharityActionDto dto = CharityActionDto.builder()
                .title(action.getTitle())
                .description(action.getDescription())
                .date(action.getDate())
                .location(action.getLocation())
                .fundingGoal(action.getFundingGoal())
                .category(action.getCategory())
                .mediaType(action.getMediaType())
                .build();
        model.addAttribute("action", dto);
        model.addAttribute("actionId", id);
        model.addAttribute("categories", com.charity.app.model.enums.Category.values());
        model.addAttribute("mediaTypes", com.charity.app.model.enums.MediaType.values());
        return "org/actions/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateAction(@PathVariable Long id,
                               @Valid @ModelAttribute("action") CharityActionDto dto,
                               BindingResult result,
                               Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", com.charity.app.model.enums.Category.values());
            model.addAttribute("mediaTypes", com.charity.app.model.enums.MediaType.values());
            model.addAttribute("actionId", id);
            return "org/actions/edit";
        }
        charityActionService.update(id, dto);
        return "redirect:/org/actions?success=updated";
    }

    @PostMapping("/{id}/archive")
    public String archiveAction(@PathVariable Long id) {
        charityActionService.archive(id);
        return "redirect:/org/actions?success=archived";
    }

    @PostMapping("/{id}/media")
    public String uploadMedia(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            mediaService.uploadMedia(id, file);
            return "redirect:/org/actions/" + id + "/edit?success=media_uploaded";
        } catch (IOException | RuntimeException e) {
            return "redirect:/org/actions/" + id + "/edit?error=" + e.getMessage();
        }
    }

    private Organisation getOrganisation(UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return organisationRepository.findByOwnerId(user.getId())
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("No organisation found for this user"));
    }
}
