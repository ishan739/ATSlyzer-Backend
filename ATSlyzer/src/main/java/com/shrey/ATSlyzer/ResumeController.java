package com.shrey.ATSlyzer;


import com.shrey.ATSlyzer.service.GeminiService;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/resume")
public class ResumeController {

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jobRole") String jobRole) {
        try {
            String extractedText = extractTextFromPDF (file);

            String prompt = """
You are an ATS resume analyzer.

Given a resume and job role, return only a **strict JSON** with the following keys:
- atsScore (int out of 100)
- foundKeywords (array of strings)
- missingKeywords (array of strings)
- grammarMistakes (array of strings)
- suggestions (array of strings)

Only return JSON. No explanation or intro.

Resume for role: %s

%s
""".formatted(jobRole, extractedText);

            String rawJson = geminiService.getGeminiResponse(prompt);

            String cleaned = rawJson.replaceAll("(?s)```json\\s*|```", "").trim();

            return ResponseEntity.ok(cleaned);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/health")
    public Map<String, String> healthCheck() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "ATSlyzer Resume API");
        status.put("time", LocalDateTime.now().toString());
        return status;
    }

    private String extractTextFromPDF(MultipartFile file) throws Exception {
        Tika tika = new Tika();
        return tika.parseToString(file.getInputStream());
    }
}


