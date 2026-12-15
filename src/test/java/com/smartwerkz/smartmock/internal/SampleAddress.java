package com.smartwerkz.smartmock.internal;

public class SampleAddress {

	String street;

	String city;

	public String getStreet() {
		return street;
	}

	public String getCity() {
		return city;
	}

	@Override
	public String toString() {
		return street + "/" + city;
	}

}
