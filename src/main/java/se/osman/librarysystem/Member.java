package se.osman.librarysystem;

import java.util.Objects;

/**
 * A registered library member who can borrow books.
 */
public class Member {
    /** Number of simultaneous loans a member gets unless told otherwise. */
    public static final int DEFAULT_MAX_LOANS = 5;

    private final String id;
    private final String name;
    private final String email;
    private final int maxLoans;

    public Member(String id, String name, String email) {
        this(id, name, email, DEFAULT_MAX_LOANS);
    }

    public Member(String id, String name, String email, int maxLoans) {
        if (maxLoans < 1) {
            throw new IllegalArgumentException("maxLoans must be at least 1");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.email = Objects.requireNonNull(email, "email");
        this.maxLoans = maxLoans;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getMaxLoans() {
        return maxLoans;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Member other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format("%s - %s <%s> (max %d loans)", id, name, email, maxLoans);
    }
}
