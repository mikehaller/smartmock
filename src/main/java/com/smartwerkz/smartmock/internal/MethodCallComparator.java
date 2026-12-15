package com.smartwerkz.smartmock.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.smartwerkz.smartmock.exceptions.MockArgumentComparisonException;
import com.smartwerkz.smartmock.exceptions.MockException;

/**
 * Compares two method calls (expected method call and actual method call).
 * 
 * Either provides detailed information on the differences or throws an
 * exception.
 * 
 * @author Mike Haller
 */
public final class MethodCallComparator {

	private static final Log log = new Log(MethodCallComparator.class);

	// TODO: Analyse differences and provide details

	private final MethodWrapper expectedCall;
	private final MethodWrapper actualCall;

	private final MockDetail mockDetail;

	public MethodCallComparator(final MockDetail mockDetail,
			final MethodWrapper expectedCall, final MethodWrapper actualCall) {
		this.mockDetail = mockDetail;
		this.expectedCall = expectedCall;
		this.actualCall = actualCall;
	}

	public void compareAndThrow() {
		MockException exception = compare();
		if (exception != null) {
			throw exception;
		}
	}

	public MockException compare() {
		final Object[] expectedArguments = expectedCall.getArguments();
		final Object[] actualArguments = actualCall.getArguments();

		if (expectedArguments == null || expectedArguments.length == 0) {
			log.warn("No expected arguments, nothing to verify.");
			// TODO: If there are actual calls, throw exception to tell
			// developer
			return null;
		}

		final List<MockException> failures = new ArrayList<MockException>();
		for (int i = 0; i < expectedArguments.length; i++) {
			final Object expected = expectedArguments[i];
			final Object actual = actualArguments[i];
			List<ObjectDiffResult> compare = ObjectGraphDiff.compare(expected,
					actual);
			if (!compare.isEmpty()) {
				for (ObjectDiffResult objectDiffResult : compare) {
					log.debug("Diff: " + objectDiffResult.toString());
				}
			}
			if (expected == null && actual == null) {
				continue;
			}
			if (expected.getClass().isArray()) {
				if (!Arrays.deepEquals((Object[]) expected, (Object[]) actual)) {
					log.debug("Array argument comparison failed: "
							+ SmartUtils.printComparison(expected, actual));
					failures.add(new MockArgumentComparisonException(
							mockDetail, expectedCall.getMethod(), expected,
							actual));
				}
				continue;
			}
			if (!expected.equals(actual)) {
				log.debug("Argument comparison failed: "
						+ SmartUtils.printComparison(expected, actual));
				failures.add(new MockArgumentComparisonException(mockDetail,
						expectedCall.getMethod(), expected, actual));
			}
		}
		if (!failures.isEmpty()) {
			return failures.get(0);
		}
		return null;
	}

}
