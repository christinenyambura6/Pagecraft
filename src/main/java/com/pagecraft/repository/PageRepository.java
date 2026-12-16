package com.pagecraft.repository;

import com.pagecraft.entity.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PageRepository extends JpaRepository<Page, Long> {

    List<Page> findByWorkspaceId(Long workspaceId);

    long countByWorkspaceId(Long workspaceId);
}
