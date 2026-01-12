package monster.psyop.client.command.exception;

/**
 * Types of errors that can occur during command execution.
 */
public enum CommandErrorType {
    /** Command name doesn't match any registered command */
    UNKNOWN_COMMAND,
    /** Input matches multiple candidates */
    AMBIGUOUS_MATCH,
    /** Argument value is invalid */
    INVALID_ARGUMENT,
    /** Required argument was not provided */
    MISSING_ARGUMENT,
    /** Module name doesn't resolve to any module */
    MODULE_NOT_FOUND,
    /** Setting name doesn't resolve to any setting */
    SETTING_NOT_FOUND,
    /** Value type doesn't match setting type */
    INVALID_VALUE,
    /** General execution error */
    EXECUTION_ERROR
}
