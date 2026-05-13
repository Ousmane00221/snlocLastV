package com.snloc.controller;

import com.snloc.entity.Message;
import com.snloc.repository.ClientRepository;
import com.snloc.repository.HoteRepository;
import com.snloc.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private HoteRepository hoteRepository;

    @GetMapping
    public String getAllMessages(Model model) {
        model.addAttribute("messages", messageService.findAll());
        return "message/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("message", new Message());
        model.addAttribute("clients", clientRepository.findAll());
        model.addAttribute("hotes", hoteRepository.findAll());
        return "message/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Message message) {
        messageService.save(message);
        return "redirect:/messages";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Message message = messageService.findById(id).orElseThrow();
        model.addAttribute("message", message);
        model.addAttribute("clients", clientRepository.findAll());
        model.addAttribute("hotes", hoteRepository.findAll());
        return "message/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        messageService.deleteById(id);
        return "redirect:/messages";
    }
}
