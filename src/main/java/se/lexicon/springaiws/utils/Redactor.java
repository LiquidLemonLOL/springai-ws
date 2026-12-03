package se.lexicon.springaiws.utils;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class Redactor {

    public static final String REDACT_TEXT = "[REDACTED]";

    // list of patterns for address, email, per.number, social links, phone number, street, postal number
    // + check for non-phone numbers (popular patterns)

    private static final Pattern ADDRESS = Pattern.compile("(?im)^(\\s*(?:home\\s+)?(?:address|adress)\\s*:\\s*).+$");

    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private static final Pattern LINKEDIN = Pattern.compile("(?i)(?:https?://)?(?:[a-z]{2,3}\\.)?linkedin\\.com/\\S+");

    private static final Pattern PERS_NUMBER = Pattern.compile("\\b(?:19|20)?\\d{6}[-+]?\\d{4}\\b");

    private static final Pattern PHONE_NUMBER = Pattern.compile("(?<![\\w@])(?:\\+\\d{1,3}[ .-]?)?(?:\\(\\d{1,4}\\)[ .-]?)?\\d{1,4}(?:[ .-]?\\d{2,4}){1,4}(?!\\w)");

    private static final Pattern SE_STREET = Pattern.compile("\\b[A-ZÅÄÖ][a-zåäöé]+(?:gatan|gata|vägen|väg|gränd|torget|torg|backen|stigen|allén|plan|leden|stråket)\\s+\\d{1,4}\\s?[A-Za-z]?\\b");

    private static final Pattern EN_STREET = Pattern.compile("\\b\\d{1,5}\\s+(?:[A-Z][a-z]+\\s+){1,3}(?:Street|St|Avenue|Ave|Road|Rd|Boulevard|Blvd|Lane|Ln|Drive|Dr|Court|Ct|Way|Place|Pl)\\b\\.?");

    private static final Pattern SE_POSTAL_NUMBER = Pattern.compile( "\\b\\d{3}\\s?\\d{2}\\s+[A-ZÅÄÖ][a-zåäö]+");

    // check for date + year numbers
    private static final Pattern DATE = Pattern.compile("\\d{4}[-./]\\d{2}[-./]\\d{2}");

    private static final Pattern YEAR = Pattern.compile("(?:19|20)\\d{2}\\D{1,3}(?:19|20)\\d{2}");

    // match each text to see if and what to redact
    public String redact(String text) {
        if (text == null || text.isBlank()) {
            return text;
        }

        // clears all longer spacing, trim and empty lines
        String res = text.
                replaceAll("[ \\t\\u00A0]+", " ").
                replaceAll("(?m)^ | $", "").
                replaceAll("\n{3,}", "\n\n");

        // email before phone number => digits in email not caught as number
        res = ADDRESS.matcher(res).replaceAll("$1" + Matcher.quoteReplacement(REDACT_TEXT));
        res = EMAIL.matcher(res).replaceAll(Matcher.quoteReplacement(REDACT_TEXT));
        res = LINKEDIN.matcher(res).replaceAll(Matcher.quoteReplacement(REDACT_TEXT));
        res = PERS_NUMBER.matcher(res).replaceAll(Matcher.quoteReplacement(REDACT_TEXT));
        // extra check to not catch numbers not connected to phone number
        res = PHONE_NUMBER.matcher(res).replaceAll(m -> isProbablyPhone(m.group()) ? Matcher.quoteReplacement(REDACT_TEXT) : Matcher.quoteReplacement(m.group()));
        res = SE_STREET.matcher(res).replaceAll(Matcher.quoteReplacement(REDACT_TEXT));
        res = EN_STREET.matcher(res).replaceAll(Matcher.quoteReplacement(REDACT_TEXT));
        res = SE_POSTAL_NUMBER.matcher(res).replaceAll(Matcher.quoteReplacement(REDACT_TEXT));

        return res;
    }

    private boolean isProbablyPhone(String numberString) {
        long digits = numberString.chars().filter(Character::isDigit).count();
        // if too short or too long, not a phone number
        if (digits < 8 || digits > 15) {
            return false;
        }

        // ex 2019-2023 for a job is ignored and not redacted
        return !DATE.matcher(numberString).matches() && !YEAR.matcher(numberString).matches();
    }

}
