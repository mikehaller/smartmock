package genmock;

import genmock.GenMock.MethodWrapper;

import com.smartwerkz.smartmock.internal.Log;

public class MockWrongMethodCallException extends MockVerifyException
{

    private static final Log log = new Log(MockWrongMethodCallException.class);

    /**
     * SUID 
     */
    private static final long serialVersionUID = 1L;
    private final MethodWrapper expected;
    private final MethodWrapper actual;

    public MockWrongMethodCallException(final MethodWrapper expected, final MethodWrapper actual)
    {
        super("Wrong arguments on method call:" + compare(expected, actual));
        this.expected = expected;
        this.actual = actual;
        log.debug(getMessage());
    }

    private static String compare(final MethodWrapper expected, final MethodWrapper actual)
    {
        final StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("Method Argument Details\n");
        sb.append("Left: Expected  /  Right: Actual\n");

        sb.append(expected.compareArguments(actual));

        return sb.toString();
    }

}
