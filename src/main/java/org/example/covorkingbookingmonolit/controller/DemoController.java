package org.example.covorkingbookingmonolit.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DemoController {

    // Класс для моковых данных
    public static class Customer {
        private Long id;
        private String name;
        private String email;

        public Customer(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        // Геттеры и сеттеры
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    @GetMapping("/api/customers")
    public List<Customer> getMockCustomers() {
        return List.of(
                new Customer(1L, "Alice Smith", "alice@example.com"),
                new Customer(2L, "Bob Johnson", "bob@example.com"),
                new Customer(3L, "Carol Williams", "carol@example.com")
        );
    }
}

