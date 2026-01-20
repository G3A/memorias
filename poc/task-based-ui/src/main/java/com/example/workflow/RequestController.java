package com.example.workflow;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @GetMapping
    public String getRequests(Model model) {
        model.addAttribute("requests", requestService.getAllRequests());
       // model.addAttribute("content", "requests/list :: task-list");
        return "requests/list :: task-list";
    }

    @GetMapping("/new")
    public String getNewRequestForm(Model model) {
        //model.addAttribute("content", "requests/new :: new-requests-form");
        return "requests/new :: new-requests-form";
    }

    @PostMapping
    public String createRequest(@ModelAttribute Request request, Model model) {
        requestService.createRequest(request);
        model.addAttribute("requests", requestService.getAllRequests());
        model.addAttribute("content", "requests/list :: task-list");
        return "layout";
    }

    @GetMapping("/{id}")
    public String getRequestDetails(@PathVariable Long id, Model model) {
        model.addAttribute("requests", requestService.getRequestById(id));
        model.addAttribute("content", "requests/details :: requests-details");
        return "layout";
    }

    @PostMapping("/{id}/approve")
    public String approveRequest(@PathVariable Long id, Model model, HttpServletResponse response) {
        requestService.approveRequest(id);
        response.addHeader("HX-Trigger", "refreshTaskList");
        model.addAttribute("requests", requestService.getAllRequests());
        return "requests/list :: task-list";
    }

    @PostMapping("/{id}/reject")
    public String rejectRequest(@PathVariable Long id, Model model, HttpServletResponse response) {
        requestService.rejectRequest(id);
        response.addHeader("HX-Trigger", "refreshTaskList");
        model.addAttribute("requests", requestService.getAllRequests());
        return "requests/list :: task-list";
    }
}