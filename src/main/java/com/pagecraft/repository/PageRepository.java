package com.pagecraft.repository;

import com.pagecraft.entity.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PageRepository extends JpaRepository<Page, Long> {

    List<Page> findByWorkspaceId(Long workspaceId);

    long countByWorkspaceId(Long workspaceId);

    @Query("""
            SELECT p
            FROM Page p
            WHERE p.workspace.id = :workspaceId
              AND (
                  LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%'))
                  OR LOWER(p.content) LIKE LOWER(CONCAT('%', :query, '%'))
              )
            ORDER BY p.updatedAt DESC
            """)
    List<Page> searchByWorkspaceId(
            @Param("workspaceId") Long workspaceId,
            @Param("query") String query
    );
}
