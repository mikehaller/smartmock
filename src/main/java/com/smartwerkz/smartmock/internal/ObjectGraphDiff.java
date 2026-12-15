package com.smartwerkz.smartmock.internal;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Calculates the differences between two objects.
 * 
 * @author Mike Haller
 */
public final class ObjectGraphDiff {

	private static final Log log = new Log(ObjectGraphDiff.class);

	public static List<ObjectDiffResult> compare(final Object object1,
			final Object object2) {
		return compare(null, object1, object2);
	}

	public static List<ObjectDiffResult> compare(final String prefix,
			final Object object1, final Object object2) {
		final List<ObjectDiffResult> result = new ArrayList<ObjectDiffResult>();

		final Field[] declaredFields = object1.getClass().getDeclaredFields();
		for (int i = 0; i < declaredFields.length; i++) {
			final Field field = declaredFields[i];
			field.setAccessible(true);
			try {
				final Object leftValue = field.get(object1);
				final Object rightValue = field.get(object2);
				if (leftValue == null && rightValue == null) {
					continue;
				}
				if (leftValue == null) {
					result.add(new ObjectDiffResult(prefix, object1.getClass(),
							field.getName(), null, rightValue));
					continue;
				}
				if (leftValue.equals(rightValue)) {
					continue;
				}
				result.add(new ObjectDiffResult(prefix, object1.getClass(),
						field.getName(), leftValue, rightValue));
				// Attention! Same toString() output for different objects
				if (leftValue.toString().equals(rightValue.toString())) {
					final StringBuilder nestedPrefix = new StringBuilder();
					if (prefix != null) {
						nestedPrefix.append(prefix);
						nestedPrefix.append(".");
					}
					nestedPrefix.append(field.getName());
					List<ObjectDiffResult> nestedCompare = compare(nestedPrefix
							.toString(), leftValue, rightValue);
					if (!nestedCompare.isEmpty()) {
						result.addAll(nestedCompare);
					}
				}
			} catch (IllegalArgumentException e) {
				log.debug("Error reading fields");
			} catch (IllegalAccessException e) {
				log.debug("Error reading fields");
			}
		}

		return result;
	}

}
