package com.pagecraft.controller;

import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.dto.form.WorkspaceForm;
import com.pagecraft.service.PageService;
import com.pagecraft.service.UserService;
import com.pagecraft.service.WorkspaceService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class WorkspaceController {

    private final WorkspaceService workspaceService;
    private final PageService pageService;
    private final UserService userService;

    public WorkspaceController(
            WorkspaceService workspaceService,
            PageService pageService,
            UserService userService
    ) {
        this.workspaceService = workspaceService;
        this.pageService = pageService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        Long ownerId = currentUserId(principal);
        model.addAttribute("workspaces", workspaceService.findAll(ownerId));

        if (!model.containsAttribute("workspaceForm")) {
            model.addAttribute("workspaceForm", new WorkspaceForm());
        }

        return "index";
    }

    @PostMapping("/workspaces")
    public String createWorkspace(
            @Valid @ModelAttribute("workspaceForm") WorkspaceForm form,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Long ownerId = currentUserId(principal);

        if (bindingResult.hasErrors()) {
            model.addAttribute("workspaces", workspaceService.findAll(ownerId));
            return "index";
        }

        WorkspaceView workspace = workspaceService.create(
                ownerId, form.getName(), form.getDescription()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage", "Workspace created successfully."
        );

        return "redirect:/workspaces/" + workspace.id();
    }

    @GetMapping("/workspaces/{workspaceId}")
    public String showWorkspace(
            @PathVariable Long workspaceId,
            @RequestParam(defaultValue = "") String q,
            Principal principal,
            Model model
    ) {
        Long ownerId = currentUserId(principal);

        model.addAttribute(
                "workspace", workspaceService.findById(workspaceId, ownerId)
        );
        model.addAttribute(
                "pages", pageService.searchByWorkspaceId(
                        workspaceId, ownerId, q
                )
        );
        model.addAttribute("query", q);

        return "workspace";
    }

    @PostMapping("/workspaces/{workspaceId}/delete")
    public String deleteWorkspace(
            @PathVariable Long workspaceId,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        workspaceService.delete(workspaceId, currentUserId(principal));
        redirectAttributes.addFlashAttribute(
                "successMessage", "Workspace deleted successfully."
        );

        return "redirect:/";
    }

    private Long currentUserId(Principal principal) {
        return userService.getRequiredUserIdByEmail(principal.getName());
    }
}
