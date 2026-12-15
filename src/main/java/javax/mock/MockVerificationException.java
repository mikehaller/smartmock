package javax.mock;

/**
 * Exception representing a failure in the verification process of a mock.
 * 
 * @author Mike Haller
 */
public class MockVerificationException extends RuntimeException {

	/**
	 * SUID
	 */
	private static final long serialVersionUID = 3193855566437445779L;

	public MockVerificationException() {
		super();
	}

	public MockVerificationException(String message, Throwable cause) {
		super(message, cause);
	}

	public MockVerificationException(String message) {
		super(message);
	}

	public MockVerificationException(Throwable cause) {
		super(cause);
	}

}
