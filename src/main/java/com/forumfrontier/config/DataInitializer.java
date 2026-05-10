package com.forumfrontier.config;

import com.forumfrontier.model.Category;
import com.forumfrontier.model.User;
import com.forumfrontier.repository.CategoryRepository;
import com.forumfrontier.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default admin
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@forumfrontier.edu");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("System Administrator");
            admin.setRole(User.Role.ADMINISTRATOR);
            admin.setActive(true);
            admin.setVerified(true);
            userRepository.save(admin);
        }

        // Create sample educator
        if (!userRepository.existsByUsername("professor")) {
            User educator = new User();
            educator.setUsername("professor");
            educator.setEmail("professor@forumfrontier.edu");
            educator.setPassword(passwordEncoder.encode("prof123"));
            educator.setFullName("Prof. Jane Smith");
            educator.setRole(User.Role.EDUCATOR);
            educator.setBio("Computer Science Professor with 15 years of experience.");
            educator.setActive(true);
            educator.setVerified(true);
            educator.setReputationPoints(500);
            userRepository.save(educator);
        }

        // Create sample student
        if (!userRepository.existsByUsername("student")) {
            User student = new User();
            student.setUsername("student");
            student.setEmail("student@forumfrontier.edu");
            student.setPassword(passwordEncoder.encode("student123"));
            student.setFullName("John Doe");
            student.setRole(User.Role.STUDENT);
            student.setActive(true);
            student.setVerified(true);
            student.setReputationPoints(50);
            userRepository.save(student);
        }

        // Create default categories
        if (categoryRepository.count() == 0) {
            List<Category> categories = List.of(
                createCategory("General Discussion", "Open discussions on any educational topic", "fas fa-comments", "#4F46E5", 1),
                createCategory("Mathematics", "Algebra, Calculus, Statistics and more", "fas fa-calculator", "#7C3AED", 2),
                createCategory("Computer Science", "Programming, Algorithms, Data Structures", "fas fa-laptop-code", "#2563EB", 3),
                createCategory("Natural Sciences", "Physics, Chemistry, Biology discussions", "fas fa-flask", "#059669", 4),
                createCategory("Humanities", "History, Literature, Philosophy, Arts", "fas fa-book-open", "#D97706", 5),
                createCategory("Announcements", "Important notices from educators and admin", "fas fa-bullhorn", "#DC2626", 6),
                createCategory("Resources & Materials", "Share study materials and resources", "fas fa-folder-open", "#0891B2", 7),
                createCategory("Q&A Sessions", "Real-time question and answer sessions", "fas fa-question-circle", "#7C3AED", 8)
            );
            categoryRepository.saveAll(categories);
        }
    }

    private Category createCategory(String name, String desc, String icon, String color, int order) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(desc);
        c.setIconClass(icon);
        c.setColorCode(color);
        c.setDisplayOrder(order);
        c.setActive(true);
        return c;
    }
}
