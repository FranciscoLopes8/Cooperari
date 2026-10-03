package com.github.FranciscoLopes8.cooperari.repository;

import com.github.FranciscoLopes8.cooperari.model.Document;
import com.github.FranciscoLopes8.cooperari.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByFolderId(Long folderId);
}
