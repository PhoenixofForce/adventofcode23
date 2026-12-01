package dev.phoenixofforce.adventofcode.meta;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.reactive.JdkClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Slf4j
@Service
@RequiredArgsConstructor
public class InputFetcher {

    @Value("${aoc.session}")
    private String sessionToken;

    public String getInputFromSite(int day, int year, boolean logFile) {
        log.info("Fetching Input from Site...");
        if(sessionToken.isEmpty()) {
            log.warn("Session token is empty");
            return "";
        } else {
            log.info("Found session token");
        }


        WebClient client = WebClient.builder()
                .clientConnector(new JdkClientHttpConnector())
                .build();
        WebClient.ResponseSpec responseSpec = client.post()
                .uri("https://adventofcode.com/" + year + "/day/" + day + "/input")
                .header("User-Agent", "Private Tool from phoenixofforce@gmail.com")
                .cookie("session", sessionToken)
                .retrieve();

        try {
            ResponseEntity<String> response = responseSpec
                    .toEntity(String.class)
                    .onErrorResume(e -> null)
                    .block();

            if(response != null && response.getStatusCode().is2xxSuccessful()) {
                if(logFile) log.info("Found input file: \r\n{}", response.getBody());
                return response.getBody();
            }
        } catch(Exception ignored) { }
        log.error("Failed to fetch input");

        return "";
    }

    public String postAnswer(int day, int year, int level, String answer) {
        if(sessionToken.isEmpty()) {
            log.warn("Session token is empty");
            return "";
        } else {
            log.info("Found session token");
        }

        WebClient client = WebClient.builder()
                .clientConnector(new JdkClientHttpConnector())
                .build();
        WebClient.ResponseSpec responseSpec = client.post()
            .uri("https://adventofcode.com/" + year + "/day/" + day + "/answer")
            .header("User-Agent", "Private Tool from phoenixofforce@gmail.com")
            .cookie("session", sessionToken)
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .bodyValue("level=" + level + "&answer=" + answer)
            .retrieve();

        try {
            ResponseEntity<String> response = responseSpec
                .toEntity(String.class)
                .block();

            if(response == null) {
                return "";
            }

            if (response.getStatusCode().is2xxSuccessful()) {
                String responseText = response.getBody();
                int start = responseText.indexOf("<p>");
                int end = responseText.indexOf("</p>", start);

                String htmlTagRegex = "<[^>]*>";
                return responseText.substring(start, end).substring(3)
                    .replaceAll(htmlTagRegex, "");
            } else {
                log.error("Failed to upload answer:");
                log.error("[{}] {}", response.getStatusCode(), response.getBody());
            }

        } catch(WebClientResponseException e) {
            log.error("Failed to upload answer:");
            log.error("[{}] {}", e.getStatusCode(), e.getResponseBodyAsString());
        } catch(Exception e) {
            log.error("Failed to upload answer:");
            log.error(e.getMessage());
        }

        return "";
    }


}
