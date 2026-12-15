package javax.mock;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Properties;
import java.util.ServiceLoader;
import java.util.prefs.Preferences;

/**
 * A helper for Factory classes which intend to provide a flexible yet
 * standardized way to create factories for APIs, libraries and tools.
 * 
 * The helper will support the creator of a factory with the various lookup
 * mechanism available today to make factory instantiation dynamic and
 * configurable.
 * 
 * The helper will provide the lookup for a single implementation of a service
 * in the following order of lookups:
 * <ol>
 * <li>Service Provider mechanism (requires Java 6)</li>
 * <li>Command Line Argument / System Property</li>
 * <li>A configuration file (<code>&lt;keyname&gt;.properties</code>)</li>
 * <li>A configuration file (<code>&lt;keyname&gt;.xml</code>)</li>
 * <li>User Preferences</li>
 * <li>Fallback: default implementation</li>
 * </ol>
 * 
 * Usage of the factory helper: <blockquote> public class MyFactory { private
 * static final FactoryHelper&lt;MyService> helper = new
 * FactoryHelper&lt;MyService>(MyService.class, DefaultImpl.class); }
 * 
 * <pre> </pre>
 * 
 * </blockquote>
 * 
 * @author Mike Haller
 * @param <T>
 *            The Service Interface class
 */
final class FactoryHelper<T> {

	private final Class<? extends T> defaultImplementation;
	private final String keyname;
	private final Class<T> serviceInterface;

	public FactoryHelper(final Class<T> serviceInterface,
			final Class<? extends T> defaultImplementation) {
		if (serviceInterface == null) {
			throw new NullPointerException(
					"The service interface class must not be null");
		}
		if (defaultImplementation == null) {
			throw new NullPointerException(
					"The default implementation class must not be null");
		}
		this.serviceInterface = serviceInterface;
		this.defaultImplementation = defaultImplementation;
		this.keyname = serviceInterface.getName();
	}

	/**
	 * Creates a new implementation
	 * 
	 * @return an implementation of the service interface found in one of the
	 *         lookup places
	 * @throws IllegalAccessException
	 *             if not even the default implementation could be instantiated
	 * @throws InstantiationException
	 *             if not even the default implementation could be instantiated
	 */
	public final T newInstance() throws InstantiationException,
			IllegalAccessException {
		// 1. Service Provider mechanism
		if (isJDK6()) {
			final ServiceLoader<T> services = ServiceLoader
					.load(serviceInterface);
			final Iterator<T> iterator = services.iterator();
			if (iterator.hasNext()) {
				return iterator.next();
			}
		}
		// 2. Command Line args
		{
			final String property = System.getProperty(keyname);
			if (property != null) {
				final T instance = instantiate(property);
				if (instance != null) {
					return instance;
				}
			}
		}
		// 3: properties file / xml configuration
		{
			final Properties props = new Properties();
			final InputStream propertiesStream = FactoryHelper.class
					.getResourceAsStream(keyname + ".properties");
			if (propertiesStream != null) {
				try {
					props.load(propertiesStream);
					final String property = props.getProperty(keyname);
					if (property != null) {
						final T instance = instantiate(property);
						if (instance != null) {
							return instance;
						}
					}
				} catch (IOException e) {
					// Dont care, as we fall back to next lookup type
				}
			}
			final InputStream xmlStream = FactoryHelper.class
					.getResourceAsStream(keyname + ".xml");
			if (xmlStream != null) {
				try {
					props.load(xmlStream);
					final String property = props.getProperty(keyname);
					if (property != null) {
						final T instance = instantiate(property);
						if (instance != null) {
							return instance;
						}
					}
				} catch (IOException e) {
					// Dont care, as we fall back to next lookup type
				}
			}
		}
		// 4: Preference list
		{
			final Preferences preferences = Preferences
					.userNodeForPackage(serviceInterface);
			final String property = preferences.get(keyname, null);
			if (property != null) {
				final T instance = instantiate(property);
				if (instance != null) {
					return instance;
				}
			}
		}
		// 5: default simple implementation
		return defaultImplementation.newInstance();
	}

	private boolean isJDK6() {
		// TODO:
		return true;
	}

	/**
	 * Instantiates a new object of the given clazz name
	 * 
	 * @param clazzName
	 *            the implementation class name
	 * @return the instance or <code>null</code> if not found
	 */
	private T instantiate(final String clazzName) {
		try {
			return serviceInterface
					.cast(Class.forName(clazzName).newInstance());
		} catch (ClassNotFoundException e) {
			// Ignored, as we always fall back to next type of lookup
		} catch (InstantiationException e) {
			// Ignored, as we always fall back to next type of lookup
		} catch (IllegalAccessException e) {
			// Ignored, as we always fall back to next type of lookup
		}
		return null;
	}

	/**
	 * Convenience method for creating a new implementation or returning
	 * <code>null</code> if not found.
	 * 
	 * @return an implementation or <code>null</code>
	 */
	public T newInstanceOrNull() {
		try {
			return newInstance();
		} catch (InstantiationException e) {
			// Ignored, as we always fall back to next type of lookup
		} catch (IllegalAccessException e) {
			// Ignored, as we always fall back to next type of lookup
		}
		return null;
	}

}
