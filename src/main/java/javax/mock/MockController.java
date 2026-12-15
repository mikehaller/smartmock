package javax.mock;

/**
 * A {@link MockController} is the central interface for the Java Mock API.
 * 
 * This controller is responsible for controlling a single mock instance.
 * 
 * @author Mike Haller
 */
public interface MockController {

	/**
	 * Switches the mock controller to replay mode. In replay mode, the calls to
	 * the mock are made by the class under test. They are called the "actual"
	 * method calls.
	 * 
	 */
	void replay();

	/**
	 * Verifies the state of the mocks and the method call history.
	 * 
	 */
	void verify() throws MockVerificationException;

	/**
	 * Creats a new mock for the given interface.
	 * 
	 * Implementations are required to support at least interfaces to be mocked.
	 * Implementations may support classes to be mocked.
	 * 
	 * @param <T>
	 *            the interface type
	 * @param mockedInterface
	 *            the interface to mock, must not be <code>null</code> and
	 *            should be an interface.
	 * @return a mock implementation for the given interface
	 * @throws IllegalArgumentException
	 *             if mockedInterface is not mockable, e.g. it is not an
	 *             interface.
	 */
	<T> T createMock(Class<T> mockedInterface);

}
