package se.lexicon.springaiws.model;

import java.util.List;

// gives a "imagined" match score, recognizes the matched and missing skills + gives recommendations for further matching
public record ResumeEval(
        int matchScore,
        String summary,
        List<SkillMatch> matchedSkills,
        List<String> missingSkills,
        List<String> strengths,
        List<String> recommendations
)
{}
