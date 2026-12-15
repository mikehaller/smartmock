package genmock;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.smartwerkz.smartmock.internal.Log;

/**
 * Same as EasyMock, but with additional logging.
 *  
 * @author Mike Haller
 */
public final class GenMock implements InvocationHandler
{
    public class MethodWrapper
    {

        private final Method method;
        private final Object[] args;
        private Object expectedReturnValue;
        private boolean ignoreArguments;

        public MethodWrapper(Method method, Object[] args)
        {
            this.method = method;
            this.args = (Object[]) deserialize(serialize(args));
        }

        @Override
        public int hashCode()
        {
            final int prime = 31;
            int result = 1;
            result = prime * result + Arrays.hashCode(args);
            result = prime * result + ((method == null) ? 0 : method.hashCode());
            return result;
        }

        @Override
        public boolean equals(Object obj)
        {
            if (this == obj)
                return true;
            if (obj == null)
                return false;
            if (getClass() != obj.getClass())
                return false;
            final MethodWrapper other = (MethodWrapper) obj;
            if (method == null)
            {
                if (other.method != null)
                    return false;
            }
            else if (!method.equals(other.method))
                return false;
            if (!Arrays.equals(args, other.args))
            {
                // TODO: Find exactly the problematic case and check if its a Date or Calendar
                if (!deepArrayEqualsIgnoringDates(args, other.args))
                {
                    return false;
                }
            }
            return true;
        }

        public Method getMethod()
        {
            return method;
        }

        public Object[] getArgs()
        {
            return args;
        }

        public String compareArguments(final MethodWrapper actual)
        {
            if (args == null || args.length == 0)
            {
                return "Method has no arguments";
            }
            final StringBuilder sb = new StringBuilder();
            Class<?>[] parameterTypes = getMethod().getParameterTypes();
            for (int i = 0; i < args.length; i++)
            {
                Object expectedArg = args[i];
                Object actualArg = null;
                if (actual.getArgs() != null && actual.getArgs().length > i)
                {
                    actualArg = actual.getArgs()[i];
                }
                if (expectedArg == null && actualArg == null)
                {
                    continue;
                }
                if (expectedArg.equals(actualArg))
                {
                    continue;
                }
                sb.append(parameterTypes[i].getSimpleName());
                sb.append(":\t[");
                sb.append(expectedArg);
                sb.append("] => [");
                sb.append(actualArg);
                sb.append("]");
                sb.append("\n");
                if (!parameterTypes[i].isPrimitive())
                {
                    if (!parameterTypes[i].getName().startsWith("java"))
                    {
                        sb.append(deepCompareObjects(expectedArg, actualArg));
                    }
                }
            }
            return sb.toString();
        }

        private String deepCompareObjects(final Object expected, final Object actual)
        {
            final StringBuilder sb = new StringBuilder();
            try
            {
                BeanInfo beanInfo = Introspector.getBeanInfo(expected.getClass());
                PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
                for (PropertyDescriptor propertyDescriptor : propertyDescriptors)
                {
                    if ("class".equals(propertyDescriptor.getName()))
                    {
                        continue;
                    }
                    Method readMethod = propertyDescriptor.getReadMethod();
                    Object expectedValue = readMethod.invoke(expected, new Object[0]);
                    Object actualValue = readMethod.invoke(actual, new Object[0]);
                    if (expectedValue == null && actualValue == null)
                    {
                        continue;
                    }
                    if (expectedValue != null && actualValue != null)
                    {
                        if (expectedValue.equals(actualValue))
                        {
                            continue;
                        }
                        if (expectedValue.toString().equals(actualValue.toString()))
                        {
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
                    if (!propertyDescriptor.getPropertyType().isPrimitive())
                    {
                        if (!propertyDescriptor.getPropertyType().getName().startsWith("java"))
                        {
                            sb.append(deepCompareObjects(expectedValue, actualValue));
                        }
                    }
                    // More detailed if toString() looks similar/same
                    if (expectedValue != null && actualValue != null)
                    {
                        if (expectedValue.toString().equals(actualValue.toString()))
                        {
                            sb.append("\t");
                            sb.append(deepCompareObjects(expectedValue, actualValue));
                        }
                    }
                }
            }
            catch (IntrospectionException e)
            {
                log.warn("Error inspecting beans: " + expected);
            }
            catch (IllegalArgumentException e)
            {
                log.warn("Error inspecting beans: " + expected);
            }
            catch (IllegalAccessException e)
            {
                log.warn("Error inspecting beans: " + expected);
            }
            catch (InvocationTargetException e)
            {
                log.warn("Error inspecting beans: " + expected);
            }
            return sb.toString();
        }

        protected void setExpectedReturnValue(Object expectedReturnValue)
        {
            this.expectedReturnValue = expectedReturnValue;
        }

        protected Object getExpectedReturnValue()
        {
            return expectedReturnValue;
        }

        public void setIgnoreArguments(boolean ignoreArguments)
        {
            this.ignoreArguments = ignoreArguments;
        }

        public boolean isIgnoreArguments()
        {
            return ignoreArguments;
        }
    }

    private static final Log log = new Log(GenMock.class);

    public enum Mode {
        RECORDING, REPLAYING
    }

    private final Map<Object, MockDetails> mocks = new IdentityHashMap<Object, MockDetails>();

    private Mode currentMode = Mode.RECORDING;

    private class MockDetails
    {

        private final List<MethodWrapper> actualMethodCalls = new ArrayList<MethodWrapper>();
        private final List<MethodWrapper> expectedMethodCalls = new ArrayList<MethodWrapper>();

        private Class<?> mockedInterface;

        public long getActualMethodCalls()
        {
            return actualMethodCalls.size();
        }

        public long getExpectedMethodCalls()
        {
            return expectedMethodCalls.size();
        }

        protected void setMockedInterface(Class<?> mockedInterface)
        {
            this.mockedInterface = mockedInterface;
        }

        public Class<?> getMockedInterface()
        {
            return mockedInterface;
        }

        protected void addExpectedMethodCall(Method method, Object[] args)
        {
            expectedMethodCalls.add(new MethodWrapper(method, args));
        }

        public void addActualMethodCall(Method method, Object[] args)
        {
            actualMethodCalls.add(new MethodWrapper(method, args));
        }

        /**
         * @throws MockVerifyException when the mock was not called correctly
         */
        public void verify()
        {
            if (expectedMethodCalls.size() != actualMethodCalls.size())
            {
                final String message = "Number of method calls differ between expected ("
                        + expectedMethodCalls.size()
                        + ") and actual ("
                        + actualMethodCalls.size()
                        + ")";
                log.error(message);
                throw new MockVerifyException(message);
            }
            for (int i = 0; i < expectedMethodCalls.size(); i++)
            {
                MethodWrapper expected = expectedMethodCalls.get(i);
                if (expected.isIgnoreArguments())
                {
                    log.warn("Method call is set to ignore arguments. Will not verify #" + i);
                    continue;
                }
                MethodWrapper actual = actualMethodCalls.get(i);
                if (!expected.equals(actual))
                {
                    log.error("Wrong Method calls");
                    throw new MockWrongMethodCallException(expected, actual);
                }
            }
        }

        public void verifyLatestMethodCall()
        {
            if (actualMethodCalls.size() < 1)
            {
                throw new IllegalStateException("No actual method calls yet, nothing to verify.");
            }
            int i = actualMethodCalls.size() - 1;
            MethodWrapper expected = expectedMethodCalls.get(i);
            if (expected.isIgnoreArguments())
            {
                log.warn("Latest method call is set to ignore arguments. Will not verify.");
                return;
            }
            MethodWrapper actual = actualMethodCalls.get(i);
            if (!expected.equals(actual))
            {
                log.error("Wrong Method calls");
                throw new MockWrongMethodCallException(expected, actual);
            }
        }

        public MethodWrapper getLastExpectedMethodCall()
        {
            return expectedMethodCalls.get(expectedMethodCalls.size() - 1);
        }

        public Object getExpectedReturnValue()
        {
            if (expectedMethodCalls.size() == 0)
            {
                throw new GenMockException("No expected method calls");
            }
            if (actualMethodCalls.size() == 0)
            {
                throw new GenMockException("No actual method calls");
            }
            if (actualMethodCalls.size() > expectedMethodCalls.size())
            {
                throw new GenMockException("More actual method calls than expected method calls");
            }
            return expectedMethodCalls.get(actualMethodCalls.size() - 1).getExpectedReturnValue();
        }

    }

    /**
     * Creates a new Mock.
     * 
     * @param <T> the interface to mock
     * @param clazz the interface class to mock
     * @return a Mock object
     */
    @SuppressWarnings("unchecked")
    public final <T> T createMock(final Class<T> clazz)
    {
        final Object mock = Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{clazz}, this);
        final MockDetails mockDetails = new MockDetails();
        mockDetails.setMockedInterface(clazz);
        mocks.put(mock, mockDetails);
        return (T) mock;
    }

    /**
     * Performs a deep array comparison with equals(), but ignored Dates and Calendars.
     *  
     * @param args
     * @param other
     * @return
     */
    public boolean deepArrayEqualsIgnoringDates(Object[] args, Object[] args2)
    {
        for (int i = 0; i < args.length; i++)
        {
            Object object = args[i];
            Object other = args2[i];
            if (object.getClass().isArray())
            {
                if (!deepArrayEqualsIgnoringDates((Object[]) object, (Object[]) other))
                {
                    return false;
                }
                continue;
            }
            if (object == null && other == null)
            {
                continue;
            }
            {
                if (!deepEqualsIgnoringDates(object, other))
                {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean deepEqualsIgnoringDates(Object object, Object other)
    {
        try
        {
            BeanInfo beanInfo = Introspector.getBeanInfo(object.getClass());
            PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
            for (PropertyDescriptor propertyDescriptor : propertyDescriptors)
            {
                if ("class".equals(propertyDescriptor.getName()))
                {
                    continue;
                }
                Method readMethod = propertyDescriptor.getReadMethod();
                Object expectedValue = readMethod.invoke(object, new Object[0]);
                Object actualValue = readMethod.invoke(other, new Object[0]);
                if (expectedValue == null && actualValue == null)
                {
                    continue;
                }
                if (expectedValue != null && actualValue != null)
                {
                    if (!expectedValue.equals(actualValue))
                    {
                        // Ignore stuff which is probably changing all the time
                        if (propertyDescriptor.getPropertyType().isAssignableFrom(java.util.Date.class))
                        {
                            log.debug("Ignoring Dates in equal check");
                            continue;
                        }
                        if (propertyDescriptor.getPropertyType().isAssignableFrom(java.sql.Date.class))
                        {
                            log.debug("Ignoring Dates in equal check");
                            continue;
                        }
                        if (propertyDescriptor.getPropertyType().isAssignableFrom(java.util.Calendar.class))
                        {
                            log.debug("Ignoring Dates in equal check");
                            continue;
                        }
                        return false;
                    }
                }
            }
        }
        catch (IntrospectionException e)
        {
            log.warn("Error inspecting beans");
        }
        catch (IllegalArgumentException e)
        {
            log.warn("Error inspecting beans");
        }
        catch (IllegalAccessException e)
        {
            log.warn("Error inspecting beans");
        }
        catch (InvocationTargetException e)
        {
            log.warn("Error inspecting beans");
        }
        return true;
    }

    /**
     * Internal only
     */
    public final Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable
    {
        final MockDetails mockDetails = mocks.get(proxy);

        {
            if (currentMode == Mode.RECORDING)
            {
                log.debug("Method call encountered: #" + mockDetails.getExpectedMethodCalls());
            }
            else if (currentMode == Mode.REPLAYING)
            {
                log.debug("Method call encountered: #" + mockDetails.getActualMethodCalls());
            }
            log.debug("\tCurrent Mode:\t" + currentMode);
            log.debug("\tMocked Interface:\t" + mockDetails.getMockedInterface().getSimpleName() + " / " + mockDetails.getMockedInterface());
            log.debug("\tMocked Method   :\t" + method.getName() + " / " + method);
            if (args != null)
            {
                log.debug("\tArguments:");
                for (Object arg : args)
                {
                    log.debug("\t\t[" + arg + "]");
                }
            }
        }

        // If in recording mode
        if (currentMode == Mode.RECORDING)
        {
            mockDetails.addExpectedMethodCall(method, args);
            // TODO: If return value is a primitive type, proxies are required to return something
            Class<?> returnType = method.getReturnType();
            if (returnType.isPrimitive())
            {
                log.debug("Returning default value while in recording mode: " + returnType);
                if (returnType == int.class)
                {
                    return Integer.valueOf(0);
                }
            }
            return null;
        }
        else if (currentMode == Mode.REPLAYING)
        {
            mockDetails.addActualMethodCall(method, args);
            if (mockDetails.getExpectedMethodCalls() < mockDetails.getActualMethodCalls())
            {
                throw new GenMockException("Less expected method calls than actual method calls. You need to add a method call before the replay() command.");
            }
            Class<?> returnType = method.getReturnType();
            if (returnType == void.class)
            {
                log.debug("\tMethod without return value (void return type)");
                mockDetails.verifyLatestMethodCall();
                return null;
            }
            final Object returnValue = mockDetails.getExpectedReturnValue();
            if (returnValue == null)
            {
                log.warn("Attention: No explicit return value, might be hard to find when primitives are used (default values, autoboxing)");
            }
            {
                log.debug("Returning instance " + returnValue.hashCode() + ": " + returnValue);
            }
            mockDetails.verifyLatestMethodCall();
            return returnValue;
        }
        throw new IllegalStateException("Neither in recording mode nor on replay mode.");
    }

    /**
     * Switches to replay mode
     */
    public void replay()
    {
        if (currentMode == Mode.RECORDING)
        {
            currentMode = Mode.REPLAYING;
        }
        else
        {
            throw new IllegalStateException("Previously not in recording mode");
        }
    }

    public void verify()
    {
        if (currentMode != Mode.REPLAYING)
        {
            throw new IllegalStateException("Must be in replay mode");
        }
        // TODO: Check if previously in replay() mode
        // All mocks must have been call
        final Collection<MockDetails> mockDetails = mocks.values();
        for (final MockDetails mockDetail : mockDetails)
        {
            mockDetail.verify();
        }
    }

    public long getActualMethodCalls(final Object object)
    {
        final MockDetails mockDetails = mocks.get(object);
        return mockDetails.getActualMethodCalls();
    }

    public long getExpectedMethodCalls(final Object object)
    {
        final MockDetails mockDetails = mocks.get(object);
        return mockDetails.getExpectedMethodCalls();
    }

    public void addExpectedReturnValue(final Object object, final Object returnValue)
    {
        addExpectedReturnValue(object, returnValue, false);
    }

    public void addExpectedReturnValue(final Object object, final Object returnValue, boolean serialize)
    {
        if (currentMode != Mode.RECORDING)
        {
            throw new IllegalStateException("Must be in recording mode");
        }
        final MockDetails mockDetails = mocks.get(object);
        MethodWrapper methodWrapper = mockDetails.getLastExpectedMethodCall();
        if (serialize)
        {
            methodWrapper.setExpectedReturnValue(deserialize(serialize(returnValue)));
        }
        else
        {
            methodWrapper.setExpectedReturnValue(returnValue);
        }
        {
            log.debug("Setting return value instance " + returnValue.hashCode());
        }
    }

    private final static byte[] serialize(final Object object)
    {

        final ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try
        {
            final ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(object);
            oos.close();
            return baos.toByteArray();
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    private final static Object deserialize(final byte[] bytes)
    {

        final ByteArrayInputStream baos = new ByteArrayInputStream(bytes);
        try
        {
            final ObjectInputStream oos = new ObjectInputStream(baos);
            return oos.readObject();
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
        catch (ClassNotFoundException e)
        {
            throw new RuntimeException(e);
        }
    }

    public void ignoreArguments(final Object object)
    {
        if (currentMode != Mode.RECORDING)
        {
            throw new IllegalStateException("Must be in recording mode");
        }
        final MockDetails mockDetails = mocks.get(object);
        MethodWrapper methodWrapper = mockDetails.getLastExpectedMethodCall();
        methodWrapper.setIgnoreArguments(true);
        {
            log.debug("Ignoring the arguments on the last method call for: " + methodWrapper);
        }
    }

}
