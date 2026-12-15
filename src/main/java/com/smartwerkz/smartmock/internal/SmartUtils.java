package com.smartwerkz.smartmock.internal;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SmartUtils {

	private final static Log log = new Log(SmartUtils.class);

	private final static Map<Class<?>, Object> emptyReturnValues = new HashMap<Class<?>, Object>();

	static {
		emptyReturnValues.put(Void.TYPE, null);
		emptyReturnValues.put(Boolean.TYPE, Boolean.FALSE);
		emptyReturnValues.put(Byte.TYPE, Byte.valueOf((byte) 0));
		emptyReturnValues.put(Short.TYPE, Short.valueOf((short) 0));
		emptyReturnValues.put(Character.TYPE, Character.valueOf((char) 0));
		emptyReturnValues.put(Integer.TYPE, Integer.valueOf(0));
		emptyReturnValues.put(Long.TYPE, Long.valueOf(0));
		emptyReturnValues.put(Float.TYPE, Float.valueOf(0));
		emptyReturnValues.put(Double.TYPE, Double.valueOf(0));
	}

	public static Object clone(final Object arguments) {
		return deserialize(serialize(arguments));
	}

	private static Object deserialize(final byte[] serialized) {
		final ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
		try {
			final ObjectInputStream ois = new ObjectInputStream(bais);
			return ois.readObject();
		} catch (IOException e) {
			throw new RuntimeException(e);
		} catch (ClassNotFoundException e) {
			throw new RuntimeException(e);
		}
	}

	private static byte[] serialize(final Object object) {
		try {
			final ByteArrayOutputStream baos = new ByteArrayOutputStream();
			final ObjectOutputStream oos = new ObjectOutputStream(baos);
			oos.writeObject(object);
			return baos.toByteArray();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public static String printComparison(final Object expected,
			final Object actual) {

		final List<ObjectDiffResult> compare = ObjectGraphDiff.compare(
				expected, actual);
		if (!compare.isEmpty()) {
			final StringBuilder sb = new StringBuilder();
			for (final ObjectDiffResult objectDiffResult : compare) {
				sb.append(compare.toString());
			}
			return sb.toString();
		}

		// if (expected != null && actual != null) {
		//
		// if (expected.getClass().isArray()) {
		// final StringBuffer sb = new StringBuffer();
		// final Object[] expectedArray = (Object[]) expected;
		// final Object[] actualArray = (Object[]) actual;
		// for (int i = 0; i < expectedArray.length; i++) {
		// sb.append("\n");
		// final Object expectedElement = expectedArray[i];
		// final Object actualElement = actualArray[i];
		// sb
		// .append(deepCompareObjects(expectedElement,
		// actualElement));
		// }
		// return sb.toString();
		// }
		//
		// if (expected.toString().equals(actual.toString())) {
		// if (!expected.equals(actual)) {
		// return "["
		// + expected
		// + "] => ["
		// + actual
		// + "] (Warning: equals() is false, but toString() is same)";
		// }
		// }
		// }
		// // TODO: If toString() is equal, but object not equal, print detailed
		// // message
		return "[" + expected + "] => [" + actual + "]";
	}

	/**
	 * Returns the default value of a type.
	 * 
	 * @param returnType
	 *            the class
	 * @return the default value of the class.
	 */
	public static Object defaultValueForType(final Class<?> returnType) {
		return emptyReturnValues.get(returnType);
	}

	public static String printDeepComparison(final Object expected,
			final Object actual) {
		return deepCompareObjects(expected, actual);
	}

	private static String deepCompareObjects(final Object expected,
			final Object actual) {
		final StringBuilder sb = new StringBuilder();
		try {
			BeanInfo beanInfo = Introspector.getBeanInfo(expected.getClass());
			PropertyDescriptor[] propertyDescriptors = beanInfo
					.getPropertyDescriptors();
			for (PropertyDescriptor propertyDescriptor : propertyDescriptors) {
				if ("class".equals(propertyDescriptor.getName())) {
					continue;
				}
				Method readMethod = propertyDescriptor.getReadMethod();
				if (readMethod == null) {
					// Property cant be read (private?)
					continue;
				}
				Object expectedValue = readMethod.invoke(expected,
						new Object[0]);
				Object actualValue = readMethod.invoke(actual, new Object[0]);
				if (expectedValue == null && actualValue == null) {
					continue;
				}
				if (expectedValue instanceof byte[]) {
					sb.append(deepComparePrimitiveArray(expectedValue,
							actualValue));
					continue;
				}
				if (expectedValue.getClass().isArray()) {
					Object[] expectedArray = (Object[]) expectedValue;
					Object[] actualArray = (Object[]) actualValue;
					for (int i = 0; i < expectedArray.length; i++) {
						Object expectedElement = expectedArray[i];
						Object actualElement = actualArray[i];
						sb.append(deepCompareObjects(expectedElement,
								actualElement));
					}
					continue;
				}
				if (expectedValue != null && actualValue != null) {
					if (expectedValue.equals(actualValue)) {
						continue;
					}
					if (expectedValue.toString().equals(actualValue.toString())) {
						sb
								.append("Attention! Following property's toString() produces same output, but equals() returns false. Indication for hidden information:");
					}
				}
				sb.append(expected.getClass().getSimpleName());
				sb.append(".");
				sb.append(propertyDescriptor.getName());
				sb.append("\n\tExpected: [");
				sb.append(expectedValue);
				sb.append("]\n\tActual:   [");
				sb.append(actualValue);
				sb.append("]\n");
				if (!propertyDescriptor.getPropertyType().isPrimitive()) {
					if (!propertyDescriptor.getPropertyType().getName()
							.startsWith("java")) {
						sb
								.append(deepCompareObjects(expectedValue,
										actualValue));
					}
				}
				// More detailed if toString() looks similar/same
				if (expectedValue != null && actualValue != null) {
					if (expectedValue.toString().equals(actualValue.toString())) {
						sb.append("\t");
						sb
								.append(deepCompareObjects(expectedValue,
										actualValue));
					}
				}
			}
		} catch (IntrospectionException e) {
			log.warn("Error inspecting beans: " + expected);
		} catch (IllegalArgumentException e) {
			log.warn("Error inspecting beans: " + expected);
		} catch (IllegalAccessException e) {
			log.warn("Error inspecting beans: " + expected);
		} catch (InvocationTargetException e) {
			log.warn("Error inspecting beans: " + expected);
		}
		return sb.toString();
	}

	private static String deepComparePrimitiveArray(final Object expectedValue,
			final Object actualValue) {
		final StringBuffer sb = new StringBuffer();
		if (expectedValue.getClass() == int.class) {
			int[] expectedArray = (int[]) expectedValue;
			int[] actualArray = (int[]) actualValue;
		}
		if (expectedValue.getClass() == byte.class) {
			byte[] expectedArray = (byte[]) expectedValue;
			byte[] actualArray = (byte[]) actualValue;
			for (int i = 0; i < expectedArray.length; i++) {
				byte expectedElement = expectedArray[i];
				byte actualElement = actualArray[i];
				sb.append("[");
				sb.append((byte) expectedElement);
				sb.append("] => [");
				sb.append((byte) expectedElement);
				sb.append("]\n");
			}
		}
		return sb.toString();
	}

	public static String deepToString(final Object expected, final Object actual) {
		final StringBuilder sb = new StringBuilder();
		try {
			BeanInfo beanInfo = Introspector.getBeanInfo(expected.getClass());
			PropertyDescriptor[] propertyDescriptors = beanInfo
					.getPropertyDescriptors();
			for (PropertyDescriptor propertyDescriptor : propertyDescriptors) {
				if ("class".equals(propertyDescriptor.getName())) {
					continue;
				}
				Method readMethod = propertyDescriptor.getReadMethod();
				if (readMethod == null) {
					// Property cant be read (private?)
					continue;
				}
				Object expectedValue = readMethod.invoke(expected,
						new Object[0]);
				if (expectedValue == null) {
					continue;
				}
				Object actualValue = readMethod.invoke(actual,
						new Object[0]);
				if (expectedValue.equals(actualValue)) {
					continue;
				}
				if (sb.length()>0) {
					sb.append("\n");
				}
				sb.append(expected.getClass().getSimpleName());
				sb.append(".");
				sb.append(propertyDescriptor.getName());
				sb.append(": [");
				sb.append(expectedValue);
				sb.append("]");
			}
		} catch (IntrospectionException e) {
			log.warn("Error inspecting beans");
		} catch (IllegalArgumentException e) {
			log.warn("Error inspecting beans");
		} catch (IllegalAccessException e) {
			log.warn("Error inspecting beans");
		} catch (InvocationTargetException e) {
			log.warn("Error inspecting beans");
		}
		return sb.toString();
	}

}
