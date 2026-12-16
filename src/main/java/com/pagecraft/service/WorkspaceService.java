package com.pagecraft.service;

import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.entity.Workspace;
import com.pagecraft.repository.PageRepository;
import com.pagecraft.repository.WorkspaceRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final PageRepository pageRepository;

    public WorkspaceService(
            WorkspaceRepository workspaceRepository,
            PageRepository pageRepository
    ) {
        this.workspaceRepository = workspaceRepository;
        this.pageRepository = pageRepository;
    }

    @Transactional(readOnly = true)
    public List<WorkspaceView> findAll() {
        return workspaceRepository.findAll()
                .stream()
                .map(this::toView)
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkspaceView findById(Long id) {
        return toView(getWorkspace(id));
    }

    public WorkspaceView create(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Workspace name is required.");
        }

        Workspace workspace = new Workspace();
        workspace.setName(name.trim());
        workspace.setDescription(description);

        return toView(workspaceRepository.save(workspace));
    }

    public WorkspaceView update(Long id, String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Workspace name is required.");
        }

        Workspace workspace = getWorkspace(id);
        workspace.setName(name.trim());
        workspace.setDescription(description);

        return toView(workspaceRepository.save(workspace));
    }

    public void delete(Long id) {
        workspaceRepository.delete(getWorkspace(id));
    }

    private Workspace getWorkspace(Long id) {
        return workspaceRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Workspace not found: " + id
                        ));
    }

    private WorkspaceView toView(Workspace workspace) {
        return new WorkspaceView(
                workspace.getId(),
                workspace.getName(),
                workspace.getDescription(),
                pageRepository.countByWorkspaceId(workspace.getId()),
                workspace.getCreatedAt(),
                workspace.getUpdatedAt()
        );
    }
}
