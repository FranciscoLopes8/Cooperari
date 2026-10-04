package com.github.FranciscoLopes8.cooperari.service;

import com.github.FranciscoLopes8.cooperari.model.Document;
import com.github.FranciscoLopes8.cooperari.repository.DocumentRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    public DocumentService(DocumentRepository documentRepository){
        this.documentRepository = documentRepository;
    }

    public Boolean createFile(String name){

        Document file = new Document(name);

        try {
            documentRepository.save(file);
            return true;
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return false;
    }

    public Optional<Document> getDocById(long id){
        return documentRepository.findById(id);
    }
}
