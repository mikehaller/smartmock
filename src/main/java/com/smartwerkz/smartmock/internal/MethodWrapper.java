package com.smartwerkz.smartmock.internal;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * Wraps a method call including it's arguments.
 * 
 * The arguments are serialized to prevent later modification due to reference.
 * 
 * @author Mike Haller
 */
public final class MethodWrapper {

	private final Method method;
	private final Object[] arguments;
	private Object expectedReturnValue;
	private Throwable expectedThrowable;

	public MethodWrapper(final Method method, final Object[] arguments) {
		this.method = method;
		this.arguments = (Object[]) SmartUtils.clone(arguments);
	}

	public void setExpectedReturnValue(Object expectedReturnValue) {
		// TODO: Do we need to serialize this, too?
		this.expectedReturnValue = expectedReturnValue;
	}

	public String printShortMethodName() {
		return method.getDeclaringClass().getSimpleName() + "."
				+ method.getName();
	}

	public String printArgumentList() {
		return Arrays.deepToString(arguments);
	}

	public Object[] getArguments() {
		return arguments;
	}

	public Object getExpectedReturnValue() {
		return expectedReturnValue;
	}

	public Method getMethod() {
		return method;
	}

	public void setExpectedExceptuib(final Throwable throwable) {
		this.expectedThrowable = throwable;
	}

	public boolean hasThrowable() {
		return expectedThrowable != null;
	}

	public Throwable getThrowable() {
		return expectedThrowable;
	}

}
