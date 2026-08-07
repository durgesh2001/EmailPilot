package com.email.EmailPilot.dto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)

public class EmailAnalysisResult {
    private String sentiment;        // POSITIVE, NEGATIVE, or NEUTRAL
    private String priority;         // URGENT or NORMAL
    private String extractedPhone;   // Extracted structural numbers, otherwise "N/A"
    private String extractedAltEmail;// Secondary email context discovered, otherwise "N/A"
    private String keyRequirements;  // Concise structural intent summary of user problem
}
