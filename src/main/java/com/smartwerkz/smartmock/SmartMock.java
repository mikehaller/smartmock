package com.smartwerkz.smartmock;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.IdentityHashMap;
import java.util.Map;

import com.smartwerkz.smartmock.exceptions.MockException;
import com.smartwerkz.smartmock.internal.Configuration;
import com.smartwerkz.smartmock.internal.Log;
import com.smartwerkz.smartmock.internal.MethodWrapper;
import com.smartwerkz.smartmock.internal.MockDetail;
import com.smartwerkz.smartmock.internal.SmartUtils;
import com.smartwerkz.smartmock.internal.State;

/**
 * SmartMock is a Java mock library similar to EasyMock or JMock, but with
 * additional functionality for supporting developers.
 * 
 * @author Mike Haller
 */
public final class SmartMock {

	/**
	 * Logging
	 */
	private static final Log log = new Log(SmartMock.class);

	/**
	 * The default state of SmartMock is the recording mode. In the recoding
	 * mode, all calls to the mock are stored for later verification.
	 */
	private State currentState = State.RECORDING;

	/**
	 * A list of created mocks
	 */
	private Map<Object, MockDetail> mocks = new IdentityHashMap<Object, MockDetail>();

	private Configuration configuration = new Configuration();

	/**
	 * The invocation handler records all invocation to the mocks and either
	 * delivers them in the recording mode or in the playback mode.
	 * 
	 */
	private class SmartInvocationHandler implements InvocationHandler {

		@Override
		public final Object invoke(final Object object, final Method method,
				final Object[] arguments) throws Throwable {
			// TODO: Method invocation counter
			final MockDetail mockDetail = mocks.get(object);
			if (currentState == State.RECORDING) {

				// TODO: Dont record stuff like Object.hashCode or
				// Object.toString() ?
				if (method.getDeclaringClass() != mockDetail
						.getMockedInterface()) {
					log.debug("Call ignored: " + method);
					return SmartUtils.defaultValueForType(method
							.getReturnType());
				}

				final MethodWrapper methodWrapper = new MethodWrapper(method,
						arguments);
				mockDetail.addExpectedMethodCall(methodWrapper);
				// TODO: Return values for primitive types
				// TODO: Log method call
				logRecordingMethodCall(mockDetail, methodWrapper);
				return SmartUtils.defaultValueForType(method.getReturnType());
			} else if (currentState == State.PLAYBACK) {
				final MethodWrapper methodWrapper = new MethodWrapper(method,
						arguments);
				mockDetail.addActualMethodCall(methodWrapper);
				// TODO: Instant verificaton of method call?
				// TODO: Return values from expected method call configuration
				logPlaybackMethodCall(mockDetail, methodWrapper);
				if (mockDetail.hasExpectedThrowable()) {
					throw mockDetail.getExpectedThrowable();
				}
				return mockDetail.getExpectedReturnValue();
			}
			throw new IllegalStateException("SmartMock is in unknown state");
		}
	}

	private final InvocationHandler invocationHandler = new SmartInvocationHandler();

	/**
	 * Creates a new, unnamed mock for the given interface.
	 * 
	 * @param <T>
	 *            the type of interface
	 * @param interfaceClass
	 *            the interface class
	 * @return an anonymous mock implementing the given interface
	 */
	@SuppressWarnings("unchecked")
	public final <T> T createMock(final Class<T> interfaceClass) {
		return createMock(interfaceClass, "Anonymous Mock");
	}

	/**
	 * Creates a new named mock.
	 * 
	 * @param <T>
	 * @param interfaceClass
	 * @param mockName
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public final <T> T createMock(final Class<T> interfaceClass,
			final String mockName) {
		final T mock = (T) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class[] { interfaceClass }, invocationHandler);
		final MockDetail mockDetail = new MockDetail();
		mockDetail.setMockName(mockName);
		mockDetail.setMockedInterface(interfaceClass);
		mockDetail.setConfiguration(configuration);
		mocks.put(mock, mockDetail);
		return mock;
	}

	private static void logRecordingMethodCall(final MockDetail mockDetail,
			final MethodWrapper methodWrapper) {
		log.debug("Method call encountered: #"
				+ mockDetail.getExpectedMethodCallsCount());
		log.debug("\tCurrent Mode:\tRECORDING");
		log.debug("\tMocked Interface:\t"
				+ mockDetail.getMockedInterface().getSimpleName() + " / "
				+ mockDetail.getMockedInterface());
		log.debug("\tMocked Method   :\t" + methodWrapper.getMethod().getName()
				+ " / " + methodWrapper.getMethod());
		log.debug("\tArguments: " + methodWrapper.printArgumentList());
	}

	private static void logPlaybackMethodCall(MockDetail mockDetail,
			MethodWrapper methodWrapper) {
		log.debug("Method call encountered: #"
				+ mockDetail.getActualMethodCallsCount());
		log.debug("\tCurrent Mode:\tPLAYBACK");
		log.debug("\tMocked Interface:\t"
				+ mockDetail.getMockedInterface().getSimpleName() + " / "
				+ mockDetail.getMockedInterface());
		log.debug("\tMocked Method   :\t" + methodWrapper.getMethod().getName()
				+ " / " + methodWrapper.getMethod());
		log.debug("\tArguments: " + methodWrapper.printArgumentList());
	}

	/**
	 * Switch to playback mode after you are done with recording calls to the
	 * mocks.
	 * 
	 */
	public final void replay() {
		if (currentState != State.RECORDING) {
			throw new IllegalStateException(
					"Cannot switch to playback mode from other than recording mode.");
		}
		currentState = State.PLAYBACK;
	}

	/**
	 * Verify the state of the mocks. You should probably call this method at
	 * the end of your unit test.
	 */
	public final void verify() {
		if (currentState != State.PLAYBACK) {
			throw new IllegalStateException(
					"You need to replay() before you can verify()");
		}
		for (final MockDetail mockDetail : mocks.values()) {
			MockException exception = mockDetail.verify();
			if (exception != null) {
				// exception.fillInStackTrace();
				throw exception;
			}
		}
	}

	/**
	 * Sets the return value of the last method call to the given object.
	 * 
	 * @param mock
	 * @param expectedReturnValue
	 */
	public void addExpectedReturnValue(final Object mock,
			Object expectedReturnValue) {
		mocks.get(mock).addExpectedReturnValue(expectedReturnValue);
	}

	public void addExpectedException(final Object mock, Throwable throwable) {
		mocks.get(mock).addExpectedException(throwable);

	}

	public void duplicateLastCall(final Object mock, int times) {
		mocks.get(mock).duplicateLastCall(times);
	}

	/**
	 * If set, SmartMock will not throw exception if there are no calls to the
	 * mocks. This is similar to EasyMocks NiceControl.
	 * 
	 * @param ignoreNoCalls
	 */
	public void setIgnoreNoCalls(boolean ignoreNoCalls) {
		configuration.setIgnoreNoCalls(ignoreNoCalls);
	}

}
