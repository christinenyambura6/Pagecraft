package com.pagecraft.service;

import com.pagecraft.dto.PageView;
import com.pagecraft.entity.Page;
import com.pagecraft.entity.Workspace;
import com.pagecraft.repository.PageRepository;
import com.pagecraft.repository.WorkspaceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PageService {

    private final PageRepository pageRepository;
    private final WorkspaceRepository workspaceRepository;

    public PageService(
            PageRepository pageRepository,
            WorkspaceRepository workspaceRepository
    ) {
        this.pageRepository = pageRepository;
        this.workspaceRepository = workspaceRepository;
    }

    @Transactional(readOnly = true)
    public List<PageView> findByWorkspaceId(Long workspaceId) {
        getWorkspace(workspaceId);

        return pageRepository.findByWorkspaceId(workspaceId)
                .stream()
                .map(this::toView)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PageView> searchByWorkspaceId(Long workspaceId, String query) {
        getWorkspace(workspaceId);

        if (query == null || query.isBlank()) {
            return findByWorkspaceId(workspaceId);
        }

        return pageRepository.searchByWorkspaceId(workspaceId, query.trim())
                .stream()
                .map(this::toView)
                .toList();
    }

    @Transactional(readOnly = true)
    public PageView findById(Long workspaceId, Long pageId) {
        return toView(getPage(workspaceId, pageId));
    }

    public PageView create(
            Long workspaceId,
            String title,
            String content
    ) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Page title is required.");
        }

        Workspace workspace = getWorkspace(workspaceId);

        Page page = new Page();
        page.setWorkspace(workspace);
        page.setTitle(title.trim());
        page.setContent(PageContentSanitizer.sanitize(content));

        return toView(pageRepository.save(page));
    }

    public PageView update(
            Long workspaceId,
            Long pageId,
            String title,
            String content
    ) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Page title is required.");
        }

        Page page = getPage(workspaceId, pageId);
        page.setTitle(title.trim());
        page.setContent(PageContentSanitizer.sanitize(content));

        return toView(pageRepository.save(page));
    }

    public void delete(Long workspaceId, Long pageId) {
        pageRepository.delete(getPage(workspaceId, pageId));
    }

    private Workspace getWorkspace(Long workspaceId) {
        return workspaceRepository.findById(workspaceId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Workspace not found: " + workspaceId
                        ));
    }

    private Page getPage(Long workspaceId, Long pageId) {
        Page page = pageRepository.findById(pageId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Page not found: " + pageId
                        ));

        if (!page.getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(
                    "Page " + pageId + " does not belong to workspace "
                            + workspaceId
            );
        }

        return page;
    }

    private PageView toView(Page page) {
        return new PageView(
                page.getId(),
                page.getWorkspace().getId(),
                page.getTitle(),
                PageContentSanitizer.sanitize(page.getContent()),
                page.getCreatedAt(),
                page.getUpdatedAt()
        );
    }
}
