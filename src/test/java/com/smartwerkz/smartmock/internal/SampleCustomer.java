package com.smartwerkz.smartmock.internal;

public class SampleCustomer {

	long customerID;

	SampleAddress address;

	
	
	public long getCustomerID() {
		return customerID;
	}

	public SampleAddress getAddress() {
		return address;
	}

	public static SampleCustomer createSample1() {
		SampleCustomer sampleCustomer = new SampleCustomer();
		sampleCustomer.customerID = 123L;
		sampleCustomer.address = new SampleAddress();
		sampleCustomer.address.street = "Foo";
		sampleCustomer.address.city = "New Jork";
		return sampleCustomer;
	}

	public static SampleCustomer createSample2() {
		SampleCustomer sampleCustomer = new SampleCustomer();
		sampleCustomer.customerID = 124L;
		sampleCustomer.address = new SampleAddress();
		sampleCustomer.address.street = "Foo";
		sampleCustomer.address.city = "New York";
		return sampleCustomer;
	}

}
