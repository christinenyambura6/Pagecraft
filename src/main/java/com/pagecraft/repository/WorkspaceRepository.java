package com.pagecraft.repository;

import com.pagecraft.entity.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceRepository
        extends JpaRepository<Workspace, Long> {
}
