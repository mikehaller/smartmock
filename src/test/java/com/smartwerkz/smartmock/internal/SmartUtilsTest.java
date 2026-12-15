package com.smartwerkz.smartmock.internal;


import java.math.BigDecimal;
import java.util.Date;

import junit.framework.TestCase;

public class SmartUtilsTest extends TestCase {

	public void testCloneObject() {
		TestClone object = new TestClone();
		object.test="foo";
		TestClone clone = (TestClone) SmartUtils.clone(object);
		assertEquals(object, clone);
		assertNotSame(object, clone);
		assertEquals("foo",object.test);
		assertEquals("foo",clone.test);
	}

	public void testPrintComparison() {
		assertEquals("[foo] => [bar]", SmartUtils.printComparison("foo", "bar"));
	}

	public void testDefaultValueForType() {
		assertEquals((Integer) 0, (Integer) SmartUtils.defaultValueForType(int.class));
	}
	
	public void testPrintDeepComparison_Date() throws Exception {
		StringBuilder sb = new StringBuilder();
		sb.append("Date.time\n");
		sb.append("\tExpected: [1]\n");
		sb.append("\tActual:   [2]\n");
		assertEquals(sb.toString(),SmartUtils.printDeepComparison(new Date(1),new Date(2)));
	}
	
	public void testPrintDeepComparison_SampleCustomer() throws Exception {
		StringBuilder sb = new StringBuilder();
		sb.append("SampleCustomer.address\n");
		sb.append("\tExpected: [Foo/New Jork]\n");
		sb.append("\tActual:   [Foo/New York]\n");
		sb.append("SampleAddress.city\n");
		sb.append("\tExpected: [New Jork]\n");
		sb.append("\tActual:   [New York]\n");
		sb.append("SampleCustomer.customerID\n");
		sb.append("\tExpected: [123]\n");
		sb.append("\tActual:   [124]\n");
		assertEquals(sb.toString(),SmartUtils.printDeepComparison(SampleCustomer.createSample1(),SampleCustomer.createSample2()));
	}

}
