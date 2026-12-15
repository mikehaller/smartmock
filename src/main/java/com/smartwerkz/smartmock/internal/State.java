package com.smartwerkz.smartmock.internal;

/**
 * The mock engine can be in two states: either recording calls or playback.
 * 
 * The recording mode is the setup phase, in which the developer explicitly
 * calls the interface methods which are expected to be called by the class
 * under test.
 * 
 * @author Mike Haller
 */
public enum State {
	RECORDING, PLAYBACK
}
