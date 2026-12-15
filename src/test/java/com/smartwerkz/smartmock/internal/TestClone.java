/**
 * 
 */
package com.smartwerkz.smartmock.internal;

import java.io.Serializable;

@SuppressWarnings("serial")
public class TestClone implements Serializable {

	String test;

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((test == null) ? 0 : test.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		final TestClone other = (TestClone) obj;
		if (test == null) {
			if (other.test != null)
				return false;
		} else if (!test.equals(other.test))
			return false;
		return true;
	}

}