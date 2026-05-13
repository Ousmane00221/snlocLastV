package com.snloc.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public String handleAnyException(Exception ex, HttpServletRequest request, Model model) {

        ex.printStackTrace();

        model.addAttribute("message",
                "Une erreur inattendue est survenue. Veuillez réessayer dans quelques instants.");

        return "error/error";
    }
}
