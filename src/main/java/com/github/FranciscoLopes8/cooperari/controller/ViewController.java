package com.github.FranciscoLopes8.cooperari.controller;

import com.github.FranciscoLopes8.cooperari.model.Document;
import com.github.FranciscoLopes8.cooperari.model.Folder;
import com.github.FranciscoLopes8.cooperari.model.User;
import com.github.FranciscoLopes8.cooperari.repository.FolderRepository;
import com.github.FranciscoLopes8.cooperari.service.DocumentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Optional;

@Controller
public class ViewController {

    private final DocumentService documentService;

    public ViewController(DocumentService documentService){
        this.documentService = documentService;
    }

    @GetMapping("/")
    public String login(){
        return "login";
    }

    @GetMapping("/Dashboard")
    public String home(HttpSession session, Model model){
        User user = (User) session.getAttribute("user");

        if (user == null) return "redirect:/";

        model.addAttribute("userName", user.getName());
        return "dashboard";
    }

    @GetMapping("/Document/{id}")
    public String document(@PathVariable Long id, HttpSession session, Model model){
        User user = (User) session.getAttribute("user");

        if (user == null) return "redirect:/";


        Optional<Document> docOpt = documentService.getDocById(id);
        if (docOpt.isEmpty()) {
            return "redirect:/Dashboard";
        }

        model.addAttribute("document", docOpt.get());
        return "document";
    }
}
