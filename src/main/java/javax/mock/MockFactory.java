package javax.mock;

/**
 * A factory for instantiating a Mock engine.
 * 
 * @author Mike Haller
 */
public final class MockFactory {

	/**
	 * The factory helper performs various kinds of lookup procedures to find
	 * MockController implementations
	 */
	private static final FactoryHelper<MockController> helper = new FactoryHelper<MockController>(
			MockController.class, SimpleMockController.class);

	private MockFactory() {
		// Singleton
	}

	/**
	 * Creates a new Mock Controller
	 * 
	 * @return a new Mock Controller
	 */
	public static final MockController createMockController() {
		return helper.newInstanceOrNull();
	}

}
