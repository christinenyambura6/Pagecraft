package com.pagecraft.service;

import com.pagecraft.dto.WorkspaceView;
import com.pagecraft.entity.AppUser;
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
    private final UserService userService;

    public WorkspaceService(
            WorkspaceRepository workspaceRepository,
            PageRepository pageRepository,
            UserService userService
    ) {
        this.workspaceRepository = workspaceRepository;
        this.pageRepository = pageRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<WorkspaceView> findAll(Long ownerId) {
        return workspaceRepository.findAllByOwnerId(ownerId)
                .stream().map(this::toView).toList();
    }

    @Transactional(readOnly = true)
    public WorkspaceView findById(Long id, Long ownerId) {
        return toView(getWorkspace(id, ownerId));
    }

    public WorkspaceView create(
            Long ownerId, String name, String description
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Workspace name is required.");
        }

        AppUser owner = userService.findById(ownerId);
        Workspace workspace = new Workspace();
        workspace.setOwner(owner);
        workspace.setName(name.trim());
        workspace.setDescription(description);

        return toView(workspaceRepository.save(workspace));
    }

    public WorkspaceView update(
            Long id, Long ownerId, String name, String description
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Workspace name is required.");
        }

        Workspace workspace = getWorkspace(id, ownerId);
        workspace.setName(name.trim());
        workspace.setDescription(description);
        return toView(workspaceRepository.save(workspace));
    }

    public void delete(Long id, Long ownerId) {
        workspaceRepository.delete(getWorkspace(id, ownerId));
    }

    private Workspace getWorkspace(Long id, Long ownerId) {
        return workspaceRepository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Workspace not found: " + id));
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
