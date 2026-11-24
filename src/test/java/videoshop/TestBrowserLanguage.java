package videoshop;

import java.util.Map;

import com.codeborne.selenide.Configuration;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Sets the browser's preferred languages to match the German UI tests.
 */
public final class TestBrowserLanguage {

	private static final String LANGUAGES = "de-DE,de";

	private TestBrowserLanguage() {}

	public static void configureDefaultBrowser() {
		if ("chrome".equalsIgnoreCase(Configuration.browser)) {
			Configuration.browserCapabilities = Configuration.browserCapabilities.merge(chromeOptions());
		} else if ("firefox".equalsIgnoreCase(Configuration.browser)) {
			Configuration.browserCapabilities = Configuration.browserCapabilities.merge(firefoxOptions());
		} else {
			throw new IllegalArgumentException("German UI tests require Chrome or Firefox: " + Configuration.browser);
		}
	}

	public static ChromeOptions chromeOptions() {
		var options = new ChromeOptions();
		options.setExperimentalOption("prefs", Map.of("intl.accept_languages", LANGUAGES));
		options.addArguments("--lang=de-DE");
		return options;
	}

	public static FirefoxOptions firefoxOptions() {
		var options = new FirefoxOptions();
		options.addPreference("intl.accept_languages", LANGUAGES);
		return options;
	}
}
