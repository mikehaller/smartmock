package com.smartwerkz.smartmock;

import java.math.BigDecimal;
import java.util.Date;

import junit.framework.TestCase;

import com.smartwerkz.smartmock.exceptions.MockArgumentComparisonException;
import com.smartwerkz.smartmock.exceptions.MockException;

public class SmartMockTest extends TestCase {

	public void testSmartMock() throws Exception {
		SmartMock smartMock = new SmartMock();
		TestInterface1 mock = smartMock.createMock(TestInterface1.class);
		mock.doSomething();
		smartMock.replay();
		// This would be called by some other class
		mock.doSomething();
		smartMock.verify();
	}

	public void testMissingCall() throws Exception {
		SmartMock smartMock = new SmartMock();
		TestInterface1 mock = smartMock.createMock(TestInterface1.class);
		mock.doSomething();
		smartMock.replay();
		// This would be called by some other class
		// mock.doSomething();
		try {
			smartMock.verify();
			fail("MockVerificationException expected");
		} catch (MockException expected) {
			assertEquals(
					"Missing method calls. Expected amount of calls: 1, actual called: 0",
					expected.getMessage());
		}
	}

	public void testWithParameters() throws Exception {
		SmartMock smartMock = new SmartMock();
		TestInterface2 mock = smartMock.createMock(TestInterface2.class);
		mock.doSomething(5);
		smartMock.replay();
		mock.doSomething(5);
		smartMock.verify();
	}

	public void testWithWrongParameters() throws Exception {
		SmartMock smartMock = new SmartMock();
		TestInterface2 mock = smartMock.createMock(TestInterface2.class);
		mock.doSomething(5);
		smartMock.replay();
		mock.doSomething(6);
		try {
			smartMock.verify();
			fail("MockArgumentComparisonException expected");
		} catch (MockArgumentComparisonException expected) {
			assertEquals("[Integer.value: [5] => [6]]", expected.getMessage());
			assertEquals("5", expected.getExpectedString());
			assertEquals("6", expected.getActualString());
			assertEquals("doSomething", expected.getMethodShortName());
			assertEquals(
					"public abstract void com.smartwerkz.smartmock.TestInterface2.doSomething(int)",
					expected.getMethodName());
			assertEquals("TestInterface2", expected.getInterfaceShortName());
			assertEquals("com.smartwerkz.smartmock.TestInterface2", expected
					.getInterfaceName());
		}
	}

	public void testWithReturnValues() throws Exception {
		SmartMock smartMock = new SmartMock();
		TestInterface3 mock = smartMock.createMock(TestInterface3.class);
		mock.doSomething(5);
		smartMock.addExpectedReturnValue(mock, 25);
		smartMock.replay();
		int result = mock.doSomething(5);
		assertEquals(25, result);
		smartMock.verify();
	}

	public void testMoreParameters() throws Exception {
		SmartMock smartMock = new SmartMock();
		TestInterface4 mock = smartMock.createMock(TestInterface4.class);
		mock.doSomething("Foo", 123, new Date(1));
		smartMock.addExpectedReturnValue(mock, BigDecimal.valueOf(123L));
		smartMock.replay();
		BigDecimal result = mock.doSomething("Foo", 123, new Date(2));
		assertEquals(BigDecimal.valueOf(123L), result);
		try {
			smartMock.verify();
			fail("MockArgumentComparisonException expected");
		} catch (MockArgumentComparisonException expected) {
			assertEquals(
					"[Date.fastTime: [1] => [2], Date.cdate: [1970-01-01T01:00:00.001+0100] => [1970-01-01T01:00:00.002+0100]][Date.fastTime: [1] => [2], Date.cdate: [1970-01-01T01:00:00.001+0100] => [1970-01-01T01:00:00.002+0100]]",
					expected.getMessage());
			assertEquals("Date.time: [1]", expected.getExpectedDeepString());
			assertEquals("Date.time: [2]", expected.getActualDeepString());
		}
	}

	public void testMethodThrowsException() throws Exception {
		SmartMock smartMock = new SmartMock();
		TestInterface1 mock = smartMock.createMock(TestInterface1.class);
		mock.doSomething();
		smartMock.addExpectedException(mock, new RuntimeException("Test"));
		smartMock.replay();
		try {
			mock.doSomething();
			fail("RuntimeException expected");
		} catch (RuntimeException expected) {
			assertEquals("Test", expected.getMessage());
		}
		smartMock.verify();
	}

	public void testConfigurationOptions() throws Exception {
		{
			SmartMock smartMock = new SmartMock();
			smartMock.createMock(TestInterface1.class);
			// No expected method calls
			smartMock.replay();
			// No actual method calls
			try {
				// No calls to mock is a failure by default
				smartMock.verify();
				fail("MockException expected");
			} catch (MockException expected) {
				assertEquals("No calls to mocks recorded", expected.getMessage());
			}
		}
		// Now same test, but with different configuration allows no-calls
		{
			SmartMock smartMock = new SmartMock();
			smartMock.setIgnoreNoCalls(true);
			smartMock.createMock(TestInterface1.class);
			// No expected method calls
			smartMock.replay();
			// No actual method calls
			// Verify is ok due to config change
			smartMock.verify();
		}
		

	}

}
