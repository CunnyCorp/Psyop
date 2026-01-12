package monster.psyop.client.command.util;

import java.util.List;

/**
 * Result of an abbreviation resolution attempt.
 * @param <T> The type of candidate being resolved
 */
public record ResolveResult<T>(
    T value,
    List<T> matches,
    ResolveStatus status
) {
    /**
     * @return true if resolution was successful (EXACT or UNIQUE match)
     */
    public boolean isSuccess() {
        return status == ResolveStatus.EXACT || status == ResolveStatus.UNIQUE;
    }
    
    /**
     * @return true if multiple candidates matched (ambiguous)
     */
    public boolean isAmbiguous() {
        return status == ResolveStatus.AMBIGUOUS;
    }
    
    /**
     * @return true if no candidates matched
     */
    public boolean isNotFound() {
        return status == ResolveStatus.NOT_FOUND;
    }
}
