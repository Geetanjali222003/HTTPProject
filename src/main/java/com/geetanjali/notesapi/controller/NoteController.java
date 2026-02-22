//package com.geetanjali.notesapi.controller;
//
//import com.geetanjali.notesapi.model.Note;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import jakarta.servlet.http.Cookie;
//import jakarta.servlet.http.HttpServletResponse;
//
//import java.util.*;
//
//@RestController
//@RequestMapping("/notes")
//public class NoteController {
//
//    private Map<Long, Note> notes = new HashMap<>();
//    private Long idCounter = 1L;
//
//    // ------------------- CRUD ENDPOINTS -------------------
//
//    @GetMapping
//    public Collection<Note> getAllNotes() {
//        return notes.values();
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<Note> getNote(@PathVariable Long id) {
//        if (!notes.containsKey(id)) {
//            return ResponseEntity.notFound().build();
//        }
//        return ResponseEntity.ok(notes.get(id));
//    }
//
//    @PostMapping
//    public ResponseEntity<Note> createNote(@RequestBody Note note) {
//        note.setId(idCounter++);
//        notes.put(note.getId(), note);
//        return ResponseEntity.status(201).body(note);
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<Note> updateNote(@PathVariable Long id, @RequestBody Note note) {
//        if (!notes.containsKey(id)) {
//            return ResponseEntity.notFound().build();
//        }
//        note.setId(id);
//        notes.put(id, note);
//        return ResponseEntity.ok(note);
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
//        if (!notes.containsKey(id)) {
//            return ResponseEntity.notFound().build();
//        }
//        notes.remove(id);
//        return ResponseEntity.noContent().build();
//    }
//
////    // ------------------- LOGIN ENDPOINT -------------------
////
////    @PostMapping("/login")
////    public ResponseEntity<String> login(@RequestBody Map<String, String> body,
////                                        HttpServletResponse response) {
////
////        String username = body.get("username");
////        String password = body.get("password");
////
////        if ("admin".equals(username) && "1234".equals(password)) {
////
////            Cookie cookie = new Cookie("session_id", "abc123");
////            cookie.setHttpOnly(true);
////            response.addCookie(cookie);
////
////            return ResponseEntity.ok("Login successful");
////        }
////
////        return ResponseEntity.status(401).body("Invalid credentials");
////    }
//
//    // ---------------- LOGIN ----------------
//
//    @PostMapping("/login")
//    public ResponseEntity<String> login(@RequestBody Map<String, String> body,
//                                        HttpServletResponse response) {
//
//        String username = body.get("username");
//        String password = body.get("password");
//
//        if ("admin".equals(username) && "1234".equals(password)) {
//
//            Cookie cookie = new Cookie("session_id", "abc123");
//            cookie.setHttpOnly(true);
//            response.addCookie(cookie);
//
//            return ResponseEntity.ok("Login successful");
//        }
//
//        return ResponseEntity.status(401).body("Invalid credentials");
//    }
//
////    // ------------------- PROTECTED ENDPOINT -------------------
////
////    @GetMapping("/profile")
////    public ResponseEntity<String> profile(
////            @CookieValue(value = "session_id", required = false) String sessionId) {
////
////        if (sessionId == null || !"abc123".equals(sessionId)) {
////            return ResponseEntity.status(401).body("Unauthorized");
////        }
////
////        return ResponseEntity.ok("Welcome to your profile!");
////    }
//
//    // ---------------- PROTECTED PROFILE ----------------
//
//    @GetMapping("/profile")
//    public ResponseEntity<String> profile(
//            @CookieValue(value = "session_id", required = false) String sessionId) {
//
//        if (sessionId == null || !"abc123".equals(sessionId)) {
//            return ResponseEntity.status(401).body("Unauthorized");
//        }
//
//        return ResponseEntity.ok("Welcome to your profile!");
//    }
//
//}

package com.geetanjali.notesapi.controller;

import com.geetanjali.notesapi.model.Note;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.io.File;
import java.util.*;

@RestController
@RequestMapping("/notes")
public class NoteController {

    private Map<Long, Note> notes = new HashMap<>();
    private Long idCounter = 1L;

    private Map<String, Map<String, String>> users;

    public NoteController() {
        loadUsers();
    }

    // Load users from users.json
    private void loadUsers() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            users = mapper.readValue(
                    new File("users.json"),
                    Map.class
            );
        } catch (Exception e) {
            users = new HashMap<>();
        }
    }

    // ---------------- CRUD ----------------

    @GetMapping
    public Collection<Note> getAllNotes() {
        return notes.values();
    }

    @PostMapping
    public ResponseEntity<Note> createNote(@RequestBody Note note) {
        note.setId(idCounter++);
        notes.put(note.getId(), note);
        return ResponseEntity.status(201).body(note);
    }

    // ---------------- LOGIN ----------------

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Map<String, String> body,
                                        HttpServletResponse response) {

        String username = body.get("username");
        String password = body.get("password");

        if (!users.containsKey(username) ||
                !users.get(username).get("password").equals(password)) {

            return ResponseEntity.status(401).body("Invalid username or password");
        }

        String token = "1234:" + username;
        Cookie cookie = new Cookie("token", token);
        cookie.setHttpOnly(true);
        cookie.setMaxAge(900); // 15 minutes
        response.addCookie(cookie);

        return ResponseEntity.ok("Login successful");
    }

    // ---------------- PROFILE ----------------

    @GetMapping("/profile")
    public ResponseEntity<?> profile(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return ResponseEntity.status(401).body("Token does not exist");
        }

        String token = null;

        for (Cookie cookie : cookies) {
            if ("token".equals(cookie.getName())) {
                token = cookie.getValue();
            }
        }

        if (token == null) {
            return ResponseEntity.status(401).body("Token missing");
        }

        String username = token.split(":")[1];

        Map<String, String> userData = users.get(username);

        if (userData == null) {
            return ResponseEntity.status(401).body("Invalid user");
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User fetched successfully");
        response.put("username", username);
        response.put("email", userData.get("email"));

        return ResponseEntity.ok(response);
    }
}
