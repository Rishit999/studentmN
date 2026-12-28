package com.sms.controller;

import com.sms.dao.StudentDAO;
import com.sms.model.Student;
import com.sms.util.ValidationUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;

/**
 * Spring MVC Controller for Administrator CRUD operations on Student records.
 * Access is restricted to role "ADMIN" by AuthFilter.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final StudentDAO studentDAO;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection by Spring IoC Container
    public AdminController(StudentDAO studentDAO, PasswordEncoder passwordEncoder) {
        this.studentDAO = studentDAO;
        this.passwordEncoder = passwordEncoder;
    }

    // READ ALL
    @GetMapping("/dashboard")
    public String dashboard(Model model) throws SQLException {
        model.addAttribute("students", studentDAO.findAll());
        return "admin-dashboard";
    }

    // READ ONE
    @GetMapping("/students/view")
    public String viewStudent(@RequestParam("id") int id, Model model, RedirectAttributes ra) throws SQLException {
        Student student = studentDAO.findById(id);
        if (student == null) {
            ra.addFlashAttribute("error", "Student not found.");
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("student", student);
        return "admin-student-view";
    }

    // SHOW ADD FORM
    @GetMapping("/students/new")
    public String showAddForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("isEdit", false);
        return "admin-student-form";
    }

    // CREATE
    @PostMapping("/students/save")
    public String saveStudent(@ModelAttribute("student") Student student,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes ra) throws SQLException {
        model.addAttribute("isEdit", false);
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Please enter a valid number for Age.");
            return "admin-student-form";
        }
        String error = ValidationUtil.validateStudent(student, true, true);
        if (error == null && studentDAO.existsUsername(student.getUsername())) {
            error = "Username is already taken.";
        }
        if (error == null && studentDAO.existsEmailForOtherStudent(student.getEmail(), 0)) {
            error = "Email address is already registered.";
        }
        if (error != null) {
            model.addAttribute("error", error);
            return "admin-student-form";
        }

        student.setPassword(passwordEncoder.encode(student.getPassword()));
        studentDAO.insert(student);
        ra.addFlashAttribute("success", "Student added successfully.");
        return "redirect:/admin/dashboard";
    }

    // SHOW EDIT FORM
    @GetMapping("/students/edit")
    public String showEditForm(@RequestParam("id") int id, Model model, RedirectAttributes ra) throws SQLException {
        Student student = studentDAO.findById(id);
        if (student == null) {
            ra.addFlashAttribute("error", "Student not found.");
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("student", student);
        model.addAttribute("isEdit", true);
        return "admin-student-form";
    }

    // UPDATE
    @PostMapping("/students/update")
    public String updateStudent(@ModelAttribute("student") Student student,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes ra) throws SQLException {
        model.addAttribute("isEdit", true);
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Please enter a valid number for Age.");
            return "admin-student-form";
        }
        boolean changingPassword = !ValidationUtil.isBlank(student.getPassword());
        String error = ValidationUtil.validateStudent(student, false, changingPassword);
        if (error == null && studentDAO.existsEmailForOtherStudent(student.getEmail(), student.getStudentId())) {
            error = "Email address is already used by another student.";
        }
        if (error != null) {
            model.addAttribute("error", error);
            return "admin-student-form";
        }

        student.setPassword(changingPassword ? passwordEncoder.encode(student.getPassword()) : null);
        studentDAO.updateByAdmin(student);
        ra.addFlashAttribute("success", "Student record updated successfully.");
        return "redirect:/admin/dashboard";
    }

    // DELETE (POST only for safety)
    @PostMapping("/students/delete")
    public String deleteStudent(@RequestParam("id") int id, RedirectAttributes ra) throws SQLException {
        studentDAO.deleteById(id);
        ra.addFlashAttribute("success", "Student record deleted successfully.");
        return "redirect:/admin/dashboard";
    }
}
