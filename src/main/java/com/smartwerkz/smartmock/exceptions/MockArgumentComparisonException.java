package com.smartwerkz.smartmock.exceptions;

import java.lang.reflect.Method;
import java.util.List;

import com.smartwerkz.smartmock.internal.MockDetail;
import com.smartwerkz.smartmock.internal.ObjectDiffResult;
import com.smartwerkz.smartmock.internal.ObjectGraphDiff;
import com.smartwerkz.smartmock.internal.SmartUtils;

public class MockArgumentComparisonException extends MockException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private final Object expectedObject;
	private final Object actualObject;
	private final Method method;

	public MockArgumentComparisonException(final MockDetail mockDetail,
			final Method method, final Object expectedObject,
			final Object actualObject) {
		super(mockDetail, printCompareString(expectedObject, actualObject));
		this.method = method;
		this.expectedObject = expectedObject;
		this.actualObject = actualObject;
	}

	private static String printCompareString(final Object expectedObject,
			final Object actualObject) {
		return SmartUtils.printComparison(expectedObject, actualObject);
	}

	public String getExpectedString() {
		if (expectedObject == null) {
			return "null";
		}
		return expectedObject.toString();
	}

	public String getActualString() {
		if (actualObject == null) {
			return "null";
		}
		return actualObject.toString();
	}

	public String getMethodShortName() {
		return method.getName();
	}

	public String getMethodName() {
		return method.toGenericString();
	}

	public String getInterfaceShortName() {
		return method.getDeclaringClass().getSimpleName();
	}

	public String getInterfaceName() {
		return method.getDeclaringClass().getName();
	}

	public String getExpectedDeepString() {
		return SmartUtils.deepToString(expectedObject,actualObject);
	}

	public String getActualDeepString() {
		return SmartUtils.deepToString(actualObject,expectedObject);
	}

}
