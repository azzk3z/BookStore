package bookstore;

import com.codeborne.selenide.Configuration;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Map;

final class TestBrowserLanguage {

	private TestBrowserLanguage() {}

	static void configureDefaultBrowser() {
		var preferences = Map.of("intl.accept_languages", "vi-VN,vi");
		var capabilities = switch (Configuration.browser.toLowerCase(java.util.Locale.ROOT)) {
			case "chrome" -> new ChromeOptions().setExperimentalOption("prefs", preferences).addArguments("--lang=vi-VN");
			case "edge" -> new EdgeOptions().setExperimentalOption("prefs", preferences).addArguments("--lang=vi-VN");
			case "firefox" -> new FirefoxOptions().addPreference("intl.accept_languages", "vi-VN,vi");
			default -> Configuration.browserCapabilities;
		};
		Configuration.browserCapabilities = Configuration.browserCapabilities.merge(capabilities);
	}
}
