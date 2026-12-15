package javax.mock;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * A basic implementation of a mock controller. Can create mocks and verify
 * their method call count. Does not take arguments into count.
 */
final class SimpleMockController implements MockController, InvocationHandler {

	private static enum State {
		Recording, Playback
	}

	private static class MockDetail {

		private final List<Method> expectedCalls = new ArrayList<Method>();
		private final List<Method> actualCalls = new ArrayList<Method>();
		private final Class<?> mockedInterface;

		public MockDetail(Class<?> mockedInterface) {
			this.mockedInterface = mockedInterface;
		}

		public void addExpected(final Method method) {
			expectedCalls.add(method);
		}

		public void addActual(final Method method) {
			actualCalls.add(method);
		}

		public void verify() {
			if (expectedCalls != actualCalls) {
				throw new MockVerificationException("Mock for interface "
						+ mockedInterface + " expected " + expectedCalls.size()
						+ " calls, but got " + actualCalls.size());
			}
		}

	}

	private final Map<Object, MockDetail> mocks = new IdentityHashMap<Object, MockDetail>();

	private State state = State.Recording;

	@SuppressWarnings("unchecked")
	@Override
	public final <T> T createMock(final Class<T> mockedInterface) {
		if (mockedInterface == null) {
			throw new IllegalArgumentException(
					"Interface to be mocked must not be null.");
		}
		if (!mockedInterface.isInterface()) {
			throw new IllegalArgumentException(
					"Only interfaces are supported to be mocked.");
		}
		final T mock = (T) Proxy.newProxyInstance(getClass().getClassLoader(),
				new Class[] { mockedInterface }, this);
		mocks.put(mock, new MockDetail(mockedInterface));
		return mock;
	}

	@Override
	public final void replay() {
		state = State.Playback;
	}

	@Override
	public final void verify() throws MockVerificationException {
		for (MockDetail mockDetail : mocks.values()) {
			mockDetail.verify();
		}
	}

	@Override
	public final Object invoke(final Object mock, final Method method,
			final Object[] args) throws Throwable {
		if (state == State.Recording) {
			mocks.get(mock).addExpected(method);
		} else {
			mocks.get(mock).addActual(method);
		}
		return MockUtils.defaultValueForType(method.getReturnType());
	}

}