package se.lexicon.springaiws.model;

import java.util.List;

public record ResumeEval(
        int matchScore,
        String summary,
        List<SkillMatch> matchedSkills,
        List<String> missingSkills,
        List<String> strengths,
        List<String> recommendations
)
{}
