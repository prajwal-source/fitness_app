package com.example.aiservice.service;
import com.example.aiservice.model.Activity;
import com.example.aiservice.model.Recommendation;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class ActivityAIService {
    private final GeminiService geminiService;
    public ActivityAIService(GeminiService geminiService){
        this.geminiService=geminiService;
    }
    public Recommendation generateRecommendation(Activity activity){
    String prompt=createPromptForActivity(activity);
    String aiResponse=geminiService.getRecommendation(prompt);
    log.info("Recommendation from AI : {}",aiResponse);

    return processAiResponse(activity,aiResponse);
    }

    private Recommendation processAiResponse(Activity activity, String aiResponse) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(aiResponse);

            String rawText = rootNode
                    .path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text")
                    .asText();

            // Clean Markdown wrapper
            String cleanedJson = rawText
                    .replace("```json", "")
                    .replace("```", "")
                    .replace("\\n","")
                    .trim();

            // log.info("Cleaned AI JSON: {}", cleanedJson);
              // Analysis
              JsonNode analysisJson=mapper.readTree(cleanedJson);
              JsonNode analysisNode=analysisJson.path("analysis");
              StringBuilder fullAnalysis=new StringBuilder();
            addAnalysisSection(fullAnalysis,analysisNode,"overall","Overall :");
            addAnalysisSection(fullAnalysis,analysisNode,"pace","Pace :");
            addAnalysisSection(fullAnalysis,analysisNode,"heartRate","Heart Rate :");
            addAnalysisSection(fullAnalysis,analysisNode,"caloriesBurned","Calories Burned :");

            // improvements
            List<String> improvements=extractImprovements(analysisJson.path("improvements"));
            // Suggestions
            List<String> suggestions=extractSuggestions(analysisJson.path("suggestions"));
            // Safety
            List<String> safety=extractSafety(analysisJson.path("safety"));

            return Recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .type(activity.getType().toString())
                    .recommendations(fullAnalysis.toString().trim())
                    .improvement(improvements)
                    .suggestions(suggestions)
                    .safety(safety)
                    .createdAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return createDefaultRecommendation(activity);
        }
    }

    private Recommendation createDefaultRecommendation(Activity activity) {
        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .type(activity.getType().toString())
                .recommendations("Unable to generate recommendation")
                .improvement(Collections.singletonList("No improvement suggestions"))
                .suggestions(Collections.singletonList("No Suggestions"))
                .safety(Collections.singletonList("No safety"))
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<String> extractSafety(JsonNode safetyNode) {
        List<String> safety=new ArrayList<>();
        if(safetyNode.isArray()){
            safetyNode.forEach(item->safety.add(item.asText()));
        }
        return safety.isEmpty()?
                Collections.singletonList("No specific Safety provided "):
                safety;
    }

    private List<String> extractSuggestions(JsonNode suggestionsNode) {
        List<String> suggestions=new ArrayList<>();
        if(suggestionsNode.isArray()){
            suggestionsNode.forEach(suggestion->{
                String workout=suggestion.path("workout").asText();
                String description=suggestion.path("description").asText();
                suggestions.add(String.format("%s: %s",workout,description));
            });
        }
        return suggestions.isEmpty()?
                Collections.singletonList("No specific Suggestions provided "):
                suggestions;
    }

    private List<String> extractImprovements(JsonNode improvementsNode) {
        List<String> improvements=new ArrayList<>();
        if(improvementsNode.isArray()){
            improvementsNode.forEach(improvement->{
                String area=improvement.path("area").asText();
                String detail=improvement.path("recommendation").asText();
                improvements.add(String.format("%s: %s",area,detail));
            });
        }
        return improvements.isEmpty()?
                Collections.singletonList("No specific improvements provided "):
                improvements;
    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String prefix) {

        if(!analysisNode.path(key).isMissingNode()){
            fullAnalysis.append(prefix)
                    .append(analysisNode.path(key).asText())
                    .append("\n\n");
        }
    }

    private String createPromptForActivity(Activity activity) {
        return String.format("""
        Analyze this fitness activity and provide detailed recommendation in the following exact JSON format:
        {
          "analysis":{
            "overall":"Overall analysis here",
            "pace":"Pace analysis here",
            "heartRate":"Heart rate analysis here",
            "caloriesBurned":"Calories analysis here"
          },
          "improvements":[
            {
              "area":"Area name",
              "recommendation":"Detailed recommendation"
            }
          ],
          "suggestions":[
            {
              "workout":"Workout name",
              "description":"Detail workout description"
            }
          ],
          "safety":[
            "Safety point 1",
            "Safety point 2"
          ]
        }

        Analyze this activity:
        Activity Type: %s
        Duration: %d minutes
        Calories Burned: %d
        Additional Metrics: %s

        Ensure the response follows the exact JSON format shown above.
        """,
                activity.getType(),
                activity.getDuration(),
                activity.getCaloriesBurn(),
                activity.getAdditionalMatrics()
        );
    }

}
