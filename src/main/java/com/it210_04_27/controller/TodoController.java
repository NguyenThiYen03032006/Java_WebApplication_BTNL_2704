package com.it210_04_27.controller;

import com.it210_04_27.model.entity.Todo;
import com.it210_04_27.reponsitory.TodoRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/todos")
public class TodoController {

    @Autowired
    private TodoRepository todoRepository;

    @GetMapping("/")
    public String redirectToList() {
        return "redirect:/todos/list";
    }

    @GetMapping("/form")
    public String showForm(Model model) {
        model.addAttribute("todo", new Todo());
        return "form";
    }

    @PostMapping("/form")
    public String addTodo(@Valid @ModelAttribute("todo") Todo todo,
                          BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "form";
        }
        todoRepository.save(todo);
        return "redirect:/todos/list";
    }
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid todo Id: " + id));
        model.addAttribute("todo", todo);
        return "form";
    }

    @GetMapping("/delete/{id}")
    public String deleteTodo(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        todoRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Xóa thành công!");
        return "redirect:/todos/list";
    }
    @GetMapping("/list")
    public String listTodo(Model model, HttpSession session) {

        String ownerName = (String) session.getAttribute("ownerName");

        if (ownerName == null) {
            return "redirect:/todos/owner";
        }

        model.addAttribute("ownerName", ownerName);
        model.addAttribute("todos", todoRepository.findAll());

        return "listTodo";
    }
    @GetMapping("/owner")
    public String showOwnerForm() {
        return "ownerForm";
    }

    @PostMapping("/set-owner")
    public String setOwner(@RequestParam String ownerName,
                           HttpSession session) {
        session.setAttribute("ownerName", ownerName);
        return "redirect:/todos/list";
    }
}