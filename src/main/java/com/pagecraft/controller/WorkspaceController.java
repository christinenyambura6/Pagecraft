package com.pagecraft.controller;

import com.pagecraft.dto.form.WorkspaceForm;
import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.service.PageService;
import com.pagecraft.service.WorkspaceService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WorkspaceController {

    private final WorkspaceService workspaceService;
    private final PageService pageService;

    public WorkspaceController(
            WorkspaceService workspaceService,
            PageService pageService
    ) {
        this.workspaceService = workspaceService;
        this.pageService = pageService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("workspaces", workspaceService.findAll());

        if (!model.containsAttribute("workspaceForm")) {
            model.addAttribute("workspaceForm", new WorkspaceForm());
        }

        return "index";
    }

    @PostMapping("/workspaces")
    public String createWorkspace(
            @Valid @ModelAttribute("workspaceForm") WorkspaceForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("workspaces", workspaceService.findAll());
            return "index";
        }

        WorkspaceView workspace = workspaceService.create(
                form.getName(),
                form.getDescription()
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
            Model model
    ) {
        model.addAttribute(
                "workspace", workspaceService.findById(workspaceId)
        );
        model.addAttribute(
                "pages", pageService.searchByWorkspaceId(workspaceId, q)
        );
        model.addAttribute("query", q);

        return "workspace";
    }

    @PostMapping("/workspaces/{workspaceId}/delete")
    public String deleteWorkspace(
            @PathVariable Long workspaceId,
            RedirectAttributes redirectAttributes
    ) {
        workspaceService.delete(workspaceId);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Workspace deleted successfully."
        );

        return "redirect:/";
    }
}
