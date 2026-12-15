package com.smartwerkz.smartmock.internal;

/**
 * Holds configuration options of SmartMock
 * 
 * @author Mike Haller
 */
public final class Configuration {

	private boolean ignoreNoCalls;

	public void setIgnoreNoCalls(boolean ignoreNoCalls) {
		this.ignoreNoCalls = ignoreNoCalls;
	}

	public boolean isIgnoreNoCalls() {
		return ignoreNoCalls;
	}

}
