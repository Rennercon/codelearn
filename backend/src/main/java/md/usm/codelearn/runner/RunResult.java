package md.usm.codelearn.runner;

public record RunResult(String output, String error, int exitCode, boolean timeout) {
}
