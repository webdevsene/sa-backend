package tech.chilo.sa.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.chilo.sa.dto.SentimentRequestDto;
import tech.chilo.sa.entites.Sentiment;
import tech.chilo.sa.enums.TypeSentiment;
import tech.chilo.sa.service.SentimentProducerService;
import tech.chilo.sa.service.SentimentService;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@Slf4j
@RestController
@RequestMapping(path = "sentiment", produces = APPLICATION_JSON_VALUE)
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true", maxAge = 3600)
public class SentimentController {

    private final SentimentService sentimentService;

    @Autowired
    private SentimentProducerService sentimentProducerService;

    @Autowired
    public SentimentController(SentimentService sentimentService) {
        this.sentimentService = sentimentService;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(consumes = APPLICATION_JSON_VALUE)
    public void creer(@RequestBody Sentiment sentiment) {
        this.sentimentService.creer(sentiment);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<Sentiment> rechercher(@RequestParam(required = false) TypeSentiment type) {

        return  this.sentimentService.rechercher(type);
    }

    @ResponseStatus(HttpStatus.ACCEPTED)
    @DeleteMapping(path = "{id}")
    public void supprimer(@PathVariable UUID id) {

        this.sentimentService.supprimer(id);
    }


    @PostMapping("/share")
    public ResponseEntity<String> shareSentiment(@RequestBody SentimentRequestDto request) {

        log.warn("j'entre ici pour tester le send sentiment request");
        try {
            sentimentProducerService.sendSentiment(request);

            return ResponseEntity.ok("Sentiment partagé avec succès!");

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur: " + e.getMessage());
        }
    }
}
