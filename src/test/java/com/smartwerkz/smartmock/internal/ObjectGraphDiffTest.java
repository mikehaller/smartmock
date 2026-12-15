package com.smartwerkz.smartmock.internal;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import junit.framework.TestCase;

public class ObjectGraphDiffTest extends TestCase {

	public static class SomeBean {
		int number;
		String string;
		Date date;
		BigDecimal bigDecimal;
		SomeBean otherBean;

		@Override
		public String toString() {
			return "ToStringHidesSomeStuff";
		}
	}

	public void testDiffInt() throws Exception {
		SomeBean object1 = new SomeBean();
		object1.number = 1;
		object1.string = "Foo";
		object1.date = new Date(1);
		object1.bigDecimal = BigDecimal.valueOf(1L);
		SomeBean object2 = new SomeBean();
		object2.number = 2;
		object2.string = "Foo";
		object2.date = new Date(1);
		object2.bigDecimal = BigDecimal.valueOf(1L);

		List<ObjectDiffResult> results = ObjectGraphDiff.compare(object1,
				object2);
		assertEquals(1, results.size());
		ObjectDiffResult result = results.get(0);
		assertEquals("SomeBean", result.getTargetClass());
		assertEquals("number", result.getTargetPropertyName());
		assertEquals("1", result.getLeftValueString());
		assertEquals("2", result.getRightValueString());
	}

	public void testDiffDate() throws Exception {
		SomeBean object1 = new SomeBean();
		object1.number = 1;
		object1.string = "Foo";
		object1.date = new Date(1);
		object1.bigDecimal = BigDecimal.valueOf(1L);
		SomeBean object2 = new SomeBean();
		object2.number = 1;
		object2.string = "Foo";
		object2.date = new Date(2);
		object2.bigDecimal = BigDecimal.valueOf(1L);

		List<ObjectDiffResult> results = ObjectGraphDiff.compare(object1,
				object2);
		System.out.println(results);
		assertEquals(3, results.size());
		{
			ObjectDiffResult result = results.get(0);
			assertEquals(
					"SomeBean.date: [Thu Jan 01 01:00:00 CET 1970] => [Thu Jan 01 01:00:00 CET 1970]",
					result.toString());
			assertEquals("SomeBean", result.getTargetClass());
			assertEquals("date", result.getTargetPropertyName());
			assertEquals("Thu Jan 01 01:00:00 CET 1970", result
					.getLeftValueString());
			assertEquals("Thu Jan 01 01:00:00 CET 1970", result
					.getRightValueString());
		}
		{
			ObjectDiffResult result = results.get(1);
			assertEquals("Date.date.fastTime: [1] => [2]", result.toString());
			assertEquals("Date", result.getTargetClass());
			assertEquals("fastTime", result.getTargetPropertyName());
			assertEquals("1", result.getLeftValueString());
			assertEquals("2", result.getRightValueString());
		}
		{
			ObjectDiffResult result = results.get(2);
			assertEquals(
					"Date.date.cdate: [1970-01-01T01:00:00.001+0100] => [1970-01-01T01:00:00.002+0100]",
					result.toString());
			assertEquals("Date", result.getTargetClass());
			assertEquals("cdate", result.getTargetPropertyName());
			assertEquals("1970-01-01T01:00:00.001+0100", result
					.getLeftValueString());
			assertEquals("1970-01-01T01:00:00.002+0100", result
					.getRightValueString());
		}
	}

	public void testNestedBeans() throws Exception {
		SomeBean object1 = new SomeBean();
		object1.otherBean = new SomeBean();
		object1.otherBean.bigDecimal = new BigDecimal("123.456");
		SomeBean object2 = new SomeBean();
		object2.otherBean = new SomeBean();
		object2.otherBean.bigDecimal = new BigDecimal("456.123");

		List<ObjectDiffResult> results = ObjectGraphDiff.compare(object1,
				object2);
		System.out.println(results);
		assertEquals(2, results.size());
		{
			/*
			 * The result contains the following ObjectDiffResult, because the
			 * nested property "bigDecimal" is related to it.
			 */
			ObjectDiffResult result = results.get(0);
			assertEquals(
					"SomeBean.otherBean: [ToStringHidesSomeStuff] => [ToStringHidesSomeStuff]",
					result.toString());
			assertEquals("SomeBean", result.getTargetClass());
			assertEquals("otherBean", result.getTargetPropertyName());
			assertEquals("ToStringHidesSomeStuff", result.getLeftValueString());
			assertEquals("ToStringHidesSomeStuff", result.getRightValueString());
		}
		{
			ObjectDiffResult result = results.get(1);
			assertEquals(
					"SomeBean.otherBean.bigDecimal: [123.456] => [456.123]",
					result.toString());
			assertEquals("SomeBean", result.getTargetClass());
			assertEquals("bigDecimal", result.getTargetPropertyName());
			assertEquals("123.456", result.getLeftValueString());
			assertEquals("456.123", result.getRightValueString());
		}
	}

}
