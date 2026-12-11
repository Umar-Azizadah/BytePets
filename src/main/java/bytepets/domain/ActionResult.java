package bytepets.domain;

/** Expected action outcomes are values; invalid construction arguments are exceptions. */
public record ActionResult(boolean success, String message) {
}
