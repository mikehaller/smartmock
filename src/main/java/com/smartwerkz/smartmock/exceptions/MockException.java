package com.smartwerkz.smartmock.exceptions;

import com.smartwerkz.smartmock.internal.MockDetail;

public class MockException extends RuntimeException {

	/**
	 * SUID
	 */
	private static final long serialVersionUID = 1L;

	public MockException(final MockDetail mockDetail,
			final String message) {
		super(message);
	}

}
