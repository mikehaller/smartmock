package com.smartwerkz.smartmock.internal;

/**
 * Thin logging class to prevent runtime dependencies to other logging framework
 * such as commons-logging, log4j, slf4j etc.
 * 
 * @author Mike Haller
 */
public final class Log {

	private String prefix;
	private long startup;

	public Log(Class<?> clazz) {
		startup = System.currentTimeMillis();
		prefix = clazz.getSimpleName();
	}

	public void debug(final String message) {
		long time = System.currentTimeMillis() - startup;
		System.out.println(time + "  " + prefix + " DEBUG " + message);
	}

	public void warn(String message) {
		long time = System.currentTimeMillis() - startup;
		System.out.println(time + "  " + prefix + " WARNING " + message);
	}

	public void error(String message) {
		long time = System.currentTimeMillis() - startup;
		System.out.println(time + "  " + prefix + " ERROR " + message);
	}

}
