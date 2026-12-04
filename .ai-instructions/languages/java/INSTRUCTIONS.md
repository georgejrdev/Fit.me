- Every Java project uses the default groupId `dev.georgejr`.
- Every Java project uses Maven; Gradle is not used.
- Java 21 is the project's default version.

## COMPLEX TYPES

Domain concepts are types, not primitives. Every such type implements `ComplexType<T>`:

```java
public interface ComplexType<T> {
    T value();

    ComplexType<T> withValue(T value);

    void validate();

    boolean isValid();
}
```

- Construction goes through a static factory or a constructor that calls `validate()` and rejects invalid input with `IllegalArgumentException`.
- There is no public setter. `withValue` returns a new instance, and the type is immutable.
- `equals`, `hashCode`, and `toString` derive from `value()`. A value type that changes identity when used as a map key is a bug.
- Primitives are allowed at the boundary (JSON, SQL, HTTP, environment, form) and are converted once, at the entry point.
- Every implementation has tests for a valid value, an invalid value, and the rejection on construction.

Reference implementation:

```java
public final class Email implements ComplexType<String> {

    private static final Pattern PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String value;

    private Email(String value) {
        this.value = value;
    }

    public static Email of(String raw) {
        Email email = new Email(raw == null ? "" : raw.trim());
        email.validate();
        return email;
    }

    @Override
    public String value() {
        return value;
    }

    @Override
    public Email withValue(String next) {
        return Email.of(next);
    }

    @Override
    public void validate() {
        if (!isValid()) {
            throw new IllegalArgumentException("invalid email");
        }
    }

    @Override
    public boolean isValid() {
        return PATTERN.matcher(value).matches();
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Email email && value.equals(email.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
```

Use `Email.of(raw)` in the service signature, never `String email`.
