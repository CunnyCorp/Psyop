package monster.psyop.client.command.util;

/**
 * Status of an abbreviation resolution attempt.
 */
public enum ResolveStatus {
    /** Exact match found (input equals candidate name exactly) */
    EXACT,
    /** Single prefix match found (input is unique prefix of one candidate) */
    UNIQUE,
    /** Multiple candidates match the input prefix */
    AMBIGUOUS,
    /** No candidates match the input */
    NOT_FOUND
}
