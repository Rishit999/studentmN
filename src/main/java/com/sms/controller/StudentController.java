package com.sms.controller;

import com.sms.dao.StudentDAO;
import com.sms.model.Student;
import com.sms.util.ValidationUtil;
import jakarta.servlet.http.HttpSession;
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
 * Spring MVC Controller for Student registration, viewing own profile,
 * and updating only permitted personal fields (mobile number and address).
 */
@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentDAO studentDAO;
    private final PasswordEncoder passwordEncoder;

    public StudentController(StudentDAO studentDAO, PasswordEncoder passwordEncoder) {
        this.studentDAO = studentDAO;
        this.passwordEncoder = passwordEncoder;
    }

    // SHOW REGISTRATION PAGE (public route allowed by AuthFilter)
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("student", new Student());
        return "student-register";
    }

    // REGISTER NEW STUDENT
    @PostMapping("/register")
    public String register(@ModelAttribute("student") Student student,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes ra) throws SQLException {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Please enter a valid number for Age.");
            return "student-register";
        }
        String error = ValidationUtil.validateStudent(student, true, true);
        if (error == null && studentDAO.existsUsername(student.getUsername())) {
            error = "Username is already taken. Please choose another.";
        }
        if (error == null && studentDAO.existsEmailForOtherStudent(student.getEmail(), 0)) {
            error = "Email address is already registered.";
        }
        if (error != null) {
            model.addAttribute("error", error);
            return "student-register";
        }

        student.setPassword(passwordEncoder.encode(student.getPassword()));
        studentDAO.insert(student);
        ra.addFlashAttribute("success", "Registration successful! Please log in with your credentials.");
        return "redirect:/student/login";
    }

    // VIEW OWN PROFILE (reads student ID strictly from HttpSession)
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) throws SQLException {
        int studentId = (Integer) session.getAttribute("userId");
        Student student = studentDAO.findById(studentId);
        if (student == null) {
            session.invalidate();
            return "redirect:/student/login?error=deleted";
        }
        model.addAttribute("student", student);
        return "student-dashboard";
    }

    // UPDATE PERMITTED FIELDS ONLY (mobileNumber and address)
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam("mobileNumber") String mobileNumber,
                                @RequestParam("address") String address,
                                HttpSession session,
                                RedirectAttributes ra) throws SQLException {
        int studentId = (Integer) session.getAttribute("userId");
        mobileNumber = ValidationUtil.trim(mobileNumber);
        address = ValidationUtil.trim(address);

        String error = ValidationUtil.validateProfileUpdate(mobileNumber, address);
        if (error != null) {
            ra.addFlashAttribute("error", error);
            return "redirect:/student/dashboard";
        }

        int updated = studentDAO.updateProfileByStudent(studentId, mobileNumber, address);
        if (updated == 0) {
            session.invalidate();
            return "redirect:/student/login?error=deleted";
        }
        ra.addFlashAttribute("success", "Your mobile number and address have been updated.");
        return "redirect:/student/dashboard";
    }
}
