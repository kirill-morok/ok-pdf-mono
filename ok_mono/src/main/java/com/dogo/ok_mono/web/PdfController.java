package com.dogo.ok_mono.web;

import com.dogo.ok_mono.parser.OkPdfParser;
import com.dogo.ok_mono.parser.ParsedOk;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PdfController {

    private final OkPdfParser parser;

    public PdfController(OkPdfParser parser) {
        this.parser = parser;
    }

    @PostMapping(value = "/parse", consumes = "multipart/form-data")
    public ParsedOk parse(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Файл порожній");
        }
        return parser.parse(file.getInputStream());
    }
}