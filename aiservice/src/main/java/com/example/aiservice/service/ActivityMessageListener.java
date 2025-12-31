package com.example.aiservice.service;
import com.example.aiservice.model.Activity;
import com.example.aiservice.model.Recommendation;
import com.example.aiservice.repository.RecommendationRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@AllArgsConstructor
public class ActivityMessageListener {
private ActivityAIService activityAIService;
private RecommendationRepository repository;
    @KafkaListener(
            topics = "${spring.kafka.topic.name}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void processActivity(Activity activity) {
        try {
            log.info("Received activity for processing: {}", activity.getUserId());
           Recommendation recommendation= activityAIService.generateRecommendation(activity);
           repository.save(recommendation);
        } catch (Exception e) {
            log.error("Error processing activity {}", activity.getUserId(), e);
            // send to DLQ or ignore
        }
    }
}
