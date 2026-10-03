package com.github.FranciscoLopes8.cooperari.controller;

import com.github.FranciscoLopes8.cooperari.model.Document;
import com.github.FranciscoLopes8.cooperari.model.User;
import com.github.FranciscoLopes8.cooperari.service.DocumentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final DocumentService documentService;

    public ApiController(DocumentService documentService){
        this.documentService = documentService;
    }

    @PostMapping("/Documents")
    public ResponseEntity<?> createDocument(@RequestBody Map<String, String> body, HttpSession session) {
        User user = (User) session.getAttribute("user");

        String name = body.get("name");

        if (user == null) return ResponseEntity.status(401).build(); // 401 Unauthorized, empty body

        if (name == null || name.isBlank()) return ResponseEntity.status(400).build(); // 400 Bad Request, empty body

        Boolean valid = documentService.createFile(name);

        if (valid)  {
            return ResponseEntity.ok().build();
        }

        return ResponseEntity.status(400).build();
    }

}
