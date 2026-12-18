package com.pagecraft.controller;

import com.pagecraft.dto.PageView;
import com.pagecraft.dto.PageAutosaveRequest;
import com.pagecraft.dto.PageAutosaveResponse;
import com.pagecraft.dto.form.PageForm;
import com.pagecraft.service.PageContentSanitizer;
import com.pagecraft.service.PageService;
import com.pagecraft.service.WorkspaceService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PageController {

    private final PageService pageService;
    private final WorkspaceService workspaceService;

    public PageController(
            PageService pageService,
            WorkspaceService workspaceService
    ) {
        this.pageService = pageService;
        this.workspaceService = workspaceService;
    }

    @GetMapping("/workspaces/{workspaceId}/pages/new")
    public String newPage(
            @PathVariable Long workspaceId,
            Model model
    ) {
        model.addAttribute(
                "workspace", workspaceService.findById(workspaceId)
        );
        model.addAttribute("pageForm", new PageForm());
        model.addAttribute("formAction",
                "/workspaces/" + workspaceId + "/pages");

        return "page-form";
    }

    @PostMapping("/workspaces/{workspaceId}/pages")
    public String createPage(
            @PathVariable Long workspaceId,
            @Valid @ModelAttribute("pageForm") PageForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            form.setContent(PageContentSanitizer.sanitize(form.getContent()));
            model.addAttribute(
                    "workspace", workspaceService.findById(workspaceId)
            );
            model.addAttribute("formAction",
                    "/workspaces/" + workspaceId + "/pages");
            return "page-form";
        }

        PageView page = pageService.create(
                workspaceId, form.getTitle(), form.getContent()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage", "Page created successfully."
        );

        return "redirect:/workspaces/" + workspaceId
                + "/pages/" + page.id();
    }

    @GetMapping("/workspaces/{workspaceId}/pages/{pageId}")
    public String showPage(
            @PathVariable Long workspaceId,
            @PathVariable Long pageId,
            Model model
    ) {
        model.addAttribute(
                "workspace", workspaceService.findById(workspaceId)
        );
        model.addAttribute(
                "page", pageService.findById(workspaceId, pageId)
        );

        return "page-view";
    }

    @GetMapping("/workspaces/{workspaceId}/pages/{pageId}/edit")
    public String editPage(
            @PathVariable Long workspaceId,
            @PathVariable Long pageId,
            Model model
    ) {
        PageView page = pageService.findById(workspaceId, pageId);

        PageForm form = new PageForm();
        form.setTitle(page.title());
        form.setContent(page.content());

        model.addAttribute(
                "workspace", workspaceService.findById(workspaceId)
        );
        model.addAttribute("page", page);
        model.addAttribute("pageForm", form);
        model.addAttribute("formAction",
                "/workspaces/" + workspaceId + "/pages/" + pageId);

        return "page-form";
    }

    @PostMapping("/workspaces/{workspaceId}/pages/{pageId}")
    public String updatePage(
            @PathVariable Long workspaceId,
            @PathVariable Long pageId,
            @Valid @ModelAttribute("pageForm") PageForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            form.setContent(PageContentSanitizer.sanitize(form.getContent()));
            model.addAttribute(
                    "workspace", workspaceService.findById(workspaceId)
            );
            model.addAttribute(
                    "page", pageService.findById(workspaceId, pageId)
            );
            model.addAttribute("formAction",
                    "/workspaces/" + workspaceId + "/pages/" + pageId);
            return "page-form";
        }

        pageService.update(
                workspaceId, pageId, form.getTitle(), form.getContent()
        );

        redirectAttributes.addFlashAttribute(
                "successMessage", "Page updated successfully."
        );

        return "redirect:/workspaces/" + workspaceId
                + "/pages/" + pageId;
    }

    @PostMapping("/workspaces/{workspaceId}/pages/{pageId}/delete")
    public String deletePage(
            @PathVariable Long workspaceId,
            @PathVariable Long pageId,
            RedirectAttributes redirectAttributes
    ) {
        pageService.delete(workspaceId, pageId);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Page deleted successfully."
        );

        return "redirect:/workspaces/" + workspaceId;
    }

    @PostMapping(
            value = "/workspaces/{workspaceId}/pages/autosave",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseBody
    public PageAutosaveResponse autosaveNewPage(
            @PathVariable Long workspaceId,
            @Valid @RequestBody PageAutosaveRequest request
    ) {
        PageView page = pageService.create(
                workspaceId, request.title(), request.content()
        );

        return new PageAutosaveResponse(page.id());
    }

    @PostMapping(
            value = "/workspaces/{workspaceId}/pages/{pageId}/autosave",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseBody
    public PageAutosaveResponse autosaveExistingPage(
            @PathVariable Long workspaceId,
            @PathVariable Long pageId,
            @Valid @RequestBody PageAutosaveRequest request
    ) {
        PageView page = pageService.update(
                workspaceId, pageId, request.title(), request.content()
        );

        return new PageAutosaveResponse(page.id());
    }

}
