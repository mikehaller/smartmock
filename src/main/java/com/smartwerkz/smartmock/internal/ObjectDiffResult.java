package com.smartwerkz.smartmock.internal;

/**
 * Contains a single comparison result of two object properties.
 * 
 * @author Mike Haller
 */
public final class ObjectDiffResult {

	private Class<?> targetClass;
	private String targetProperty;
	private final Object leftValue;
	private final Object rightValue;
	private final String prefix;

	public ObjectDiffResult(final String prefix, final Class<?> targetClass,
			final String fieldName, final Object leftValue,
			final Object rightValue) {
		this.prefix = prefix;
		this.targetClass = targetClass;
		this.targetProperty = fieldName;
		this.leftValue = leftValue;
		this.rightValue = rightValue;
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder();
		sb.append(targetClass.getSimpleName());
		sb.append(".");
		if (prefix != null) {
			sb.append(prefix);
			sb.append(".");
		}
		sb.append(targetProperty);
		sb.append(": [");
		sb.append(leftValue);
		sb.append("] => [");
		sb.append(rightValue);
		sb.append("]");
		return sb.toString();
	}

	public String getTargetClass() {
		return targetClass.getSimpleName();
	}

	public String getTargetPropertyName() {
		return targetProperty;
	}

	public String getLeftValueString() {
		return leftValue.toString();
	}

	public String getRightValueString() {
		return rightValue.toString();
	}

}
