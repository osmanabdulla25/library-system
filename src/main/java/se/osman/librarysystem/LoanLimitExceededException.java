package se.osman.librarysystem;

/**
 * Thrown when a member already has as many active loans as they are allowed.
 */
public class LoanLimitExceededException extends Exception {
    private final transient Member member;

    public LoanLimitExceededException(Member member) {
        super(member.getName() + " already has the maximum of " + member.getMaxLoans() + " loans");
        this.member = member;
    }

    public Member getMember() {
        return member;
    }
}
