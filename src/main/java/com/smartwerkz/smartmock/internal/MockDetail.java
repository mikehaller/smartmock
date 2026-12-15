package com.smartwerkz.smartmock.internal;

import java.util.ArrayList;
import java.util.List;

import com.smartwerkz.smartmock.exceptions.MockException;

/**
 * Details about a specific mock, including all expected and actual method calls
 * to the mock. This is the internal representation of a mock instance (As the
 * mocks itself are thin proxies and have no behaviour).
 * 
 * @author Mike Haller
 */
public final class MockDetail {

	private static final Log log = new Log(MockDetail.class);

	private final List<MethodWrapper> expectedMethodCalls = new ArrayList<MethodWrapper>();
	private final List<MethodWrapper> actualMethodCalls = new ArrayList<MethodWrapper>();

	private Configuration configuration;

	private Class<?> mockedInterface;

	private String mockName;

	public void setConfiguration(Configuration configuration) {
		this.configuration = configuration;
	}

	public String getMockName() {
		return mockName;
	}

	public Class<?> getMockedInterface() {
		return mockedInterface;
	}

	public void setMockedInterface(Class<?> mockedInterface) {
		this.mockedInterface = mockedInterface;
	}

	public void addExpectedMethodCall(final MethodWrapper methodWrapper) {
		expectedMethodCalls.add(methodWrapper);
	}

	public void addActualMethodCall(final MethodWrapper methodWrapper) {
		actualMethodCalls.add(methodWrapper);
	}

	public MockException verify() {
		if (expectedMethodCalls.isEmpty() && actualMethodCalls.isEmpty()) {
			if (!configuration.isIgnoreNoCalls()) {
				return new MockException(this, "No calls to mocks recorded");
			}
		}
		if (expectedMethodCalls.size() > actualMethodCalls.size()) {

			log.debug("Method calls on " + mockedInterface
					+ ": Expected => Actual");
			for (int i = 0; i < expectedMethodCalls.size(); i++) {
				String left = "";
				String right = "";
				if (expectedMethodCalls.size() > i) {
					MethodWrapper expectedCall = expectedMethodCalls.get(i);
					left = expectedCall.printShortMethodName();
				}
				if (actualMethodCalls.size() > i) {
					MethodWrapper actualCall = actualMethodCalls.get(i);
					right = actualCall.printShortMethodName();
				}
				log.debug("#" + i + "\t" + left + "\t=>\t" + right);
			}

			return new MockException(this,
					"Missing method calls. Expected amount of calls: "
							+ expectedMethodCalls.size() + ", actual called: "
							+ actualMethodCalls.size());
		}
		for (int i = 0; i < expectedMethodCalls.size(); i++) {
			MethodWrapper expectedCall = expectedMethodCalls.get(i);
			MethodWrapper actualCall = actualMethodCalls.get(i);
			MethodCallComparator comparator = new MethodCallComparator(this,
					expectedCall, actualCall);
			MockException exception = comparator.compare();
			if (exception != null) {
				return exception;
			}
		}
		return null;
	}

	public void addExpectedReturnValue(final Object expectedReturnValue) {
		getLastExpectedMethodCall().setExpectedReturnValue(expectedReturnValue);
	}

	private MethodWrapper getLastExpectedMethodCall() {
		return expectedMethodCalls.get(expectedMethodCalls.size() - 1);
	}

	public Object getExpectedReturnValue() {
		return getCurrentExpectedMethodCall().getExpectedReturnValue();
	}

	private MethodWrapper getCurrentExpectedMethodCall() {
		return expectedMethodCalls.get(actualMethodCalls.size() - 1);
	}

	public long getActualMethodCallsCount() {
		return actualMethodCalls.size();
	}

	public long getExpectedMethodCallsCount() {
		return expectedMethodCalls.size();
	}

	public void addExpectedException(final Throwable throwable) {
		getLastExpectedMethodCall().setExpectedExceptuib(throwable);
	}

	public boolean hasExpectedThrowable() {
		return getCurrentExpectedMethodCall().hasThrowable();
	}

	public Throwable getExpectedThrowable() {
		return getCurrentExpectedMethodCall().getThrowable();
	}

	public void duplicateLastCall(int times) {
		MethodWrapper lastExpectedMethodCall = getLastExpectedMethodCall();
		for (int i = 0; i < times; i++) {
			addExpectedMethodCall(lastExpectedMethodCall);
		}
		log.debug("Recorded method call " + times + " times: "
				+ lastExpectedMethodCall.printShortMethodName());
	}

	public void setMockName(String mockName) {
		this.mockName = mockName;
	}

}
