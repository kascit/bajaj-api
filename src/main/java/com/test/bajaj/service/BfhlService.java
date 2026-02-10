package com.test.bajaj.service;

import com.test.bajaj.dto.BfhlRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BfhlService {

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final RestClient restClient;

    public BfhlService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public Object processRequest(BfhlRequest request) {
        if (request.getFibonacci() != null) return calculateFibonacci(request.getFibonacci());
        if (request.getPrime() != null) return filterPrimes(request.getPrime());
        if (request.getLcm() != null) return calculateLCM(request.getLcm());
        if (request.getHcf() != null) return calculateHCF(request.getHcf());
        if (request.getAi() != null) return getAIResponse(request.getAi());
        throw new IllegalArgumentException("No valid key found");
    }

    private List<Long> calculateFibonacci(int n) {
        if (n < 0) throw new IllegalArgumentException("Fibonacci input must be a non-negative integer");
        if (n > 92) throw new IllegalArgumentException("Fibonacci input exceeds maximum supported value of 92");
        List<Long> fib = new ArrayList<>();
        if (n >= 1) fib.add(0L);
        if (n >= 2) fib.add(1L);
        for (int i = 2; i < n; i++) {
            fib.add(fib.get(i - 1) + fib.get(i - 2));
        }
        return fib;
    }

    private List<Integer> filterPrimes(List<Integer> numbers) {
        if (numbers.isEmpty()) return new ArrayList<>();
        List<Integer> primes = new ArrayList<>();
        for (Integer num : numbers) {
            if (num == null) throw new IllegalArgumentException("Array elements must not be null");
            if (isPrime(num)) primes.add(num);
        }
        return primes;
    }

    private boolean isPrime(int n) {
        if (n <= 1) return false;
        if (n <= 3) return true;
        if (n % 2 == 0 || n % 3 == 0) return false;
        for (int i = 5; (long) i * i <= n; i += 6) {
            if (n % i == 0 || n % (i + 2) == 0) return false;
        }
        return true;
    }

    private long calculateLCM(List<Integer> numbers) {
        if (numbers.isEmpty()) throw new IllegalArgumentException("LCM input must be a non-empty array");
        for (Integer num : numbers) {
            if (num == null) throw new IllegalArgumentException("Array elements must not be null");
            if (num <= 0) throw new IllegalArgumentException("LCM requires all positive integers");
        }
        long result = numbers.get(0);
        for (int i = 1; i < numbers.size(); i++) {
            result = lcm(result, numbers.get(i));
        }
        return result;
    }

    private long lcm(long a, long b) {
        return Math.multiplyExact(a / gcd(a, b), b);
    }

    private long calculateHCF(List<Integer> numbers) {
        if (numbers.isEmpty()) throw new IllegalArgumentException("HCF input must be a non-empty array");
        for (Integer num : numbers) {
            if (num == null) throw new IllegalArgumentException("Array elements must not be null");
        }
        long result = Math.abs(numbers.get(0));
        for (int i = 1; i < numbers.size(); i++) {
            result = gcd(result, Math.abs(numbers.get(i)));
        }
        return result;
    }

    private long gcd(long a, long b) {
        while (b != 0) {
            long temp = b;
            b = a % b;
            a = temp;
        }
        return a;
    }

    @SuppressWarnings("unchecked")
    private String getAIResponse(String prompt) {
        if (prompt.isBlank()) {
            throw new IllegalArgumentException("AI question must not be empty");
        }

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + geminiApiKey;

        Map<String, Object> body = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", "Answer the following question with EXACTLY ONE word. No punctuation. Question: " + prompt)
                ))
            )
        );

        try {
            Map<String, Object> response = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response == null) {
                throw new RuntimeException("AI service returned empty response");
            }

            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                throw new RuntimeException("AI service returned no candidates");
            }

            Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
            List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
            String text = ((String) parts.get(0).get("text")).trim();
            text = text.replaceAll("[.!?,;:\\s]+$", "").trim();

            return text;
        } catch (Exception e) {
            throw new RuntimeException("AI service unavailable: " + e.getMessage());
        }
    }
}
