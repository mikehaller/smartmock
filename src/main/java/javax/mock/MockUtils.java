package javax.mock;

import java.util.HashMap;
import java.util.Map;

/**
 * Utilities to be used only for the default implementation.
 * 
 * @author Mike Haller
 */
class MockUtils {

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
}
