
package quiz;

import java.io.IOException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.json.JSONArray;
import org.json.JSONObject;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.nio.charset.StandardCharsets;


public class AIQuestionGenerator {

    /**
     * Extracts readable text from an uploaded PDF.
     *
     * @param pdfBytes PDF file contents
     * @return Extracted text
     * @throws IOException if the PDF cannot be read
     */
    public String extractTextFromPdf(byte[] pdfBytes)
            throws IOException {

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new IOException("The uploaded PDF is empty.");
        }

        try (PDDocument document = PDDocument.load(pdfBytes)) {

            if (document.isEncrypted()) {
                throw new IOException(
                    "Password-protected PDFs are not supported."
                );
            }

            PDFTextStripper stripper = new PDFTextStripper();

            String extractedText = stripper.getText(document);

            if (extractedText == null ||
                    extractedText.trim().isEmpty()) {

                throw new IOException(
                    "No readable text found in the PDF. "
                    + "The PDF may contain scanned images."
                );
            }

            return extractedText.trim();
        }
    }
    

/**
 * Cleans and validates extracted PDF text.
 */
public String prepareTextForAI(String extractedText)
        throws IOException {

    if (extractedText == null ||
            extractedText.trim().isEmpty()) {

        throw new IOException("PDF text is empty.");
    }

    // Remove unnecessary whitespace
    String cleanedText = extractedText
            .replaceAll("[\\t\\x0B\\f\\r]+", " ")
            .replaceAll(" {2,}", " ")
            .trim();

    if (cleanedText.length() < 50) {
        throw new IOException(
            "The PDF does not contain enough readable text."
        );
    }

    return cleanedText;
}

// Add these methods inside AIQuestionGenerator class.

/**
 * Reads text uploaded from a TXT file.
 */
public String extractTextFromTxt(byte[] fileBytes)
        throws IOException {

    if (fileBytes == null || fileBytes.length == 0) {
        throw new IOException("The TXT file is empty.");
    }

    String text = new String(
        fileBytes,
        StandardCharsets.UTF_8
    );

    return prepareTextForAI(text);
}

/**
 * Validates manually entered topic text.
 */
public String prepareTopic(String topic)
        throws IOException {

    if (topic == null || topic.trim().isEmpty()) {
        throw new IOException("Please enter a quiz topic.");
    }

    String cleanedTopic = topic.trim();

    if (cleanedTopic.length() < 3) {
        throw new IOException(
            "Topic must contain at least 3 characters."
        );
    }

    if (cleanedTopic.length() > 500) {
        throw new IOException(
            "Topic must not exceed 500 characters."
        );
    }

    return cleanedTopic;
}


/**
 * Sends a prompt to Gemini and returns its generated text.
 */
public String generateWithGemini(String prompt)
        throws IOException {

    String apiKey = GeminiConfig.getApiKey();

    if (apiKey == null) {
        throw new IOException(
            "Gemini API key is not configured."
        );
    }

    if (prompt == null || prompt.trim().isEmpty()) {
        throw new IOException("Prompt cannot be empty.");
    }

    try {

        JSONObject requestBody = new JSONObject();

        JSONArray parts = new JSONArray();

        parts.put(new JSONObject()
                .put("text", prompt));

        JSONArray contents = new JSONArray();

        contents.put(new JSONObject()
                .put("parts", parts));

        requestBody.put("contents", contents);

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(60))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GeminiConfig.getApiUrl()))
                .timeout(Duration.ofMinutes(3))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(
                        requestBody.toString(),
                        StandardCharsets.UTF_8
                ))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {

            System.err.println("Gemini HTTP Status: "
                    + response.statusCode());

            System.err.println("Gemini Error Details: "
                    + response.body());

            throw new IOException(
                "Gemini API error. HTTP status: "
                + response.statusCode()
                + ". Details: "
                + response.body()
            );
        }

        JSONObject responseJson =
                new JSONObject(response.body());

        JSONArray candidates =
                responseJson.optJSONArray("candidates");

        if (candidates == null || candidates.length() == 0) {
            throw new IOException(
                "Gemini returned no generated content."
            );
        }

        JSONObject content =
                candidates.getJSONObject(0)
                        .getJSONObject("content");

        JSONArray responseParts =
                content.getJSONArray("parts");

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < responseParts.length(); i++) {
            result.append(
                responseParts.getJSONObject(i)
                        .optString("text", "")
            );
        }

        if (result.toString().trim().isEmpty()) {
            throw new IOException(
                "Gemini returned empty text."
            );
        }

        return result.toString().trim();

    } catch (InterruptedException e) {

        Thread.currentThread().interrupt();

        throw new IOException(
            "Gemini request was interrupted.", e
        );

    } catch (org.json.JSONException e) {

        throw new IOException(
            "Failed to parse Gemini response.", e
        );
    }
}


/**
 * Generates quiz questions using Gemini.
 */
public JSONArray generateQuestions(
        String sourceText,
        int numberOfQuestions,
        String difficulty) throws IOException {

    if (sourceText == null || sourceText.trim().isEmpty()) {
        throw new IOException("Quiz source cannot be empty.");
    }

    if (numberOfQuestions != 10
            && numberOfQuestions != 20
            && numberOfQuestions != 30) {
        throw new IOException(
            "Question count must be 10, 20, or 30."
        );
    }

    if (!"Easy".equals(difficulty)
            && !"Medium".equals(difficulty)
            && !"Hard".equals(difficulty)) {
        throw new IOException("Invalid difficulty level.");
    }

    String prompt = """
        You are an educational quiz generator.

        Create exactly %d multiple-choice questions
        using ONLY the supplied learning material.

        Difficulty: %s

        Each question must have exactly four options.

        Return ONLY a valid JSON array.
        Do not use Markdown code fences.

        Required JSON format:

        [
          {
            "question": "Question text",
            "options": [
              "Option A",
              "Option B",
              "Option C",
              "Option D"
            ],
            "answer": 0,
            "explanation": "Explanation"
          }
        ]

        The answer must be an integer from 0 to 3.
        Do not include information unsupported by the source.

        LEARNING MATERIAL:
        %s
        """.formatted(
            numberOfQuestions,
            difficulty,
            sourceText
        );

    String response = generateWithGemini(prompt);

    try {

        // Remove optional Markdown code fences.
        String cleaned = response.trim();

        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceFirst(
                    "^```(?:json)?\\s*", "");
            cleaned = cleaned.replaceFirst(
                    "\\s*```$", "");
        }

        JSONArray questions = new JSONArray(cleaned);

        if (questions.length() != numberOfQuestions) {
            throw new IOException(
                "Gemini generated an incorrect number of questions."
            );
        }

        // Validate every generated question.
        for (int i = 0; i < questions.length(); i++) {

            JSONObject q = questions.getJSONObject(i);

            String question = q.optString("question", "").trim();
            JSONArray options = q.optJSONArray("options");
            int answer = q.optInt("answer", -1);

            if (question.isEmpty()
                    || options == null
                    || options.length() != 4
                    || answer < 0
                    || answer > 3) {

                throw new IOException(
                    "Invalid question format at question "
                    + (i + 1) + "."
                );
            }

            for (int j = 0; j < 4; j++) {
                if (options.optString(j).trim().isEmpty()) {
                    throw new IOException(
                        "Empty option in question " + (i + 1) + "."
                    );
                }
            }
        }

        return questions;

    } catch (org.json.JSONException e) {

        throw new IOException(
            "Gemini returned invalid quiz JSON.", e
        );
    }
}

/**
 * Generates questions from an uploaded PDF.
 */
public JSONArray generateFromPdf(
        byte[] pdfBytes,
        int numberOfQuestions,
        String difficulty) throws IOException {

    String extractedText = extractTextFromPdf(pdfBytes);

    String preparedText = prepareTextForAI(extractedText);

    return generateQuestions(
        preparedText,
        numberOfQuestions,
        difficulty
    );
}

/**
 * Generates questions from an uploaded TXT file.
 */
public JSONArray generateFromTxt(
        byte[] txtBytes,
        int numberOfQuestions,
        String difficulty) throws IOException {

    String preparedText = extractTextFromTxt(txtBytes);

    return generateQuestions(
        preparedText,
        numberOfQuestions,
        difficulty
    );
}

/**
 * Generates questions from a manually entered topic.
 */
public JSONArray generateFromTopic(
        String topic,
        int numberOfQuestions,
        String difficulty) throws IOException {

    String preparedTopic = prepareTopic(topic);

    return generateQuestions(
        preparedTopic,
        numberOfQuestions,
        difficulty
    );
}


public JSONArray generateSampleQuestions(
        String sourceText,
        int numberOfQuestions,
        String difficulty) {

    if (sourceText == null || sourceText.trim().isEmpty()) {
        throw new IllegalArgumentException("Source text is empty.");
    }

    if (numberOfQuestions != 10
            && numberOfQuestions != 20
            && numberOfQuestions != 30) {
        throw new IllegalArgumentException("Invalid question count.");
    }

    if (!"Easy".equals(difficulty)
            && !"Medium".equals(difficulty)
            && !"Hard".equals(difficulty)) {
        throw new IllegalArgumentException("Invalid difficulty.");
    }

    String text = sourceText.trim().replaceAll("\\s+", " ");

    // Make short topics usable too.
    if (text.length() < 50) {
        text = "The topic is " + text + ".";
    }

    String[] sentences = text.split("(?<=[.!?])\\s+");

    // Remove empty sentences.
    java.util.List<String> sentenceList =
            new java.util.ArrayList<>();

    for (String sentence : sentences) {
        if (sentence.trim().length() >= 15) {
            sentenceList.add(sentence.trim());
        }
    }

    // Randomize sentence order.
    java.util.Collections.shuffle(sentenceList);
    
    java.util.List<String> allWords = new java.util.ArrayList<>();

    java.util.regex.Matcher matcher =
            java.util.regex.Pattern
                    .compile("\\b[A-Za-z][A-Za-z'-]{2,}\\b")
                    .matcher(text);

    while (matcher.find()) {
        String word = matcher.group();

        boolean exists = allWords.stream()
                .anyMatch(w -> w.equalsIgnoreCase(word));

        if (!exists) {
            allWords.add(word);
        }
    }

    if (allWords.size() < 4) {
        throw new IllegalArgumentException(
                "Please provide more source text.");
    }

    String[] fallbackWords = {
        "Science", "Knowledge", "Technology", "Information",
        "Planet", "Energy", "System", "Process"
    };

    JSONArray questions = new JSONArray();

    java.util.Random random = new java.util.Random();

    for (int i = 0; i < numberOfQuestions; i++) {

    	// Randomly select a sentence.
    	// Reuse shuffled sentences only if more questions are requested
    	// than there are available sentences.
    	if (i > 0 && i % sentenceList.size() == 0) {
    	    java.util.Collections.shuffle(sentenceList);
    	}

    	String sentence = sentenceList.get(i % sentenceList.size());

        java.util.regex.Matcher wordMatcher =
                java.util.regex.Pattern
                        .compile("\\b[A-Za-z][A-Za-z'-]{2,}\\b")
                        .matcher(sentence);

        java.util.List<String> sentenceWords =
                new java.util.ArrayList<>();

        while (wordMatcher.find()) {
            String word = wordMatcher.group();

            if (("Easy".equals(difficulty) && word.length() >= 4)
                    || ("Medium".equals(difficulty) && word.length() >= 5)
                    || ("Hard".equals(difficulty) && word.length() >= 6)) {
                sentenceWords.add(word);
            }
        }

        if (sentenceWords.isEmpty()) {
            sentenceWords.addAll(allWords);
        }

        String answerWord =
                sentenceWords.get(i % sentenceWords.size());

        String questionText = sentence.replace(
                answerWord, "________");

        java.util.List<String> options =
                new java.util.ArrayList<>();

        options.add(answerWord);

     // Create a fresh shuffled list of incorrect options.
        java.util.List<String> wrongOptions =
                new java.util.ArrayList<>(allWords);

        wrongOptions.removeIf(word ->
                word.equalsIgnoreCase(answerWord));

        java.util.Collections.shuffle(wrongOptions, random);

        // Select different incorrect options for each question.
        for (String word : wrongOptions) {

            if (options.size() >= 4) {
                break;
            }

            options.add(word);
        }

        for (String word : fallbackWords) {
            if (options.size() >= 4) {
                break;
            }

            boolean exists = options.stream()
                    .anyMatch(w -> w.equalsIgnoreCase(word));

            if (!exists) {
                options.add(word);
            }
        }

        java.util.Collections.shuffle(options, random);

        int answerIndex = options.indexOf(answerWord);

        JSONObject question = new JSONObject();

        question.put("question",
                "Complete the sentence: " + questionText);

        question.put("options", new JSONArray(options));

        question.put("answer", answerIndex);

        question.put("explanation",
                "The missing word is " + answerWord
                + ", as it appears in your provided source text.");

        questions.put(question);
    }

    return questions;
}

}
