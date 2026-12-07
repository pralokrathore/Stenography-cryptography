package com.example.stego;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class StegoController {

    private final CryptoService cryptoService;
    private final SteganographyService steganographyService;

    public StegoController(CryptoService cryptoService, SteganographyService steganographyService) {
        this.cryptoService = cryptoService;
        this.steganographyService = steganographyService;
    }

    @PostMapping("/encrypt")
    public Map<String, String> encrypt(@RequestBody Map<String, String> body) {
        return Map.of("result", cryptoService.encrypt(body.get("message"), body.get("key")));
    }

    @PostMapping("/decrypt")
    public Map<String, String> decrypt(@RequestBody Map<String, String> body) {
        return Map.of("result", cryptoService.decrypt(body.get("message"), body.get("key")));
    }

    @PostMapping(value = "/hide", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> hide(@RequestParam("image") MultipartFile image,
                                       @RequestParam("message") String message) throws IOException {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Please enter a message to hide in image!");
        }
        byte[] png = steganographyService.encode(image.getBytes(), message.strip());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("encoded.png").build().toString())
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    @PostMapping(value = "/extract", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> extract(@RequestParam("image") MultipartFile image) throws IOException {
        return Map.of("result", steganographyService.decode(image.getBytes()));
    }

    // ---- error handling: same messages the Tkinter messageboxes showed ----

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<Map<String, String>> handleAuth(SecurityException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadInput(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<Map<String, String>> handleIo(IOException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Error processing image: " + e.getMessage()));
    }
}
