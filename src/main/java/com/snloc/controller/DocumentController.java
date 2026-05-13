package com.snloc.controller;

import com.snloc.entity.Document;
import com.snloc.repository.ClientRepository;
import com.snloc.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private ClientRepository clientRepository;

    @GetMapping
    public String getAllDocuments(Model model) {
        model.addAttribute("documents", documentService.findAll());
        return "document/list";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("document", new Document());
        model.addAttribute("clients", clientRepository.findAll());
        return "document/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Document document) {
        documentService.save(document);
        return "redirect:/documents";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Document doc = documentService.findById(id).orElseThrow();
        model.addAttribute("document", doc);
        model.addAttribute("clients", clientRepository.findAll());
        return "document/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        documentService.deleteById(id);
        return "redirect:/documents";
    }
}
