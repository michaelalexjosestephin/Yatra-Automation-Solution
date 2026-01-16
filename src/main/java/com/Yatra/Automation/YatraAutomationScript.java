package com.Yatra.Automation;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class YatraAutomationScript {

	public static void main(String[] args) throws InterruptedException {

		// Disable browser notifications

		ChromeOptions cp = new ChromeOptions();
		cp.addArguments("--disable-notifications");

		// Launch Web Browser
		WebDriver wd = new ChromeDriver(cp);

		// Synchronizing Webdriver
		WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(20));

		// Navigate WebPage URL
		wd.get("https://www.yatra.com");

		// maximize browser window
		wd.manage().window().maximize();

		// Check for the Popup
		By popuplocator = By.xpath("//div[contains(@class,\"style_popup\")][1]");
		try {
			WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(popuplocator));
			WebElement crossbutton = popup.findElement(By.xpath(".//img[@alt=\"cross\"]"));
			crossbutton.click();
		} catch (Exception e) {

			System.out.println("Popup is not shown");
		}

		// Departure Date WebElement
		// By is the Class , Locators are By type . Locators are methods inside By
		// Class.Loactors are Static Methods and so no need of oject creation directly
		// called with Class.Method way

		By departureDateButtonLocator = By.xpath("//div[@aria-label=\"Departure Date inputbox\" and @role=\"button\"]");
		WebElement departureDateButton = wait
				.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));
		departureDateButton.click();
		WebElement currentmonthWebElement = selectTheMonthFromCalendar(0, wait); // CurrentMonth
		WebElement nextMonthWebElement = selectTheMonthFromCalendar(1, wait); // NextMonth
		Thread.sleep(2000);
		String lowestpriceForCurrentMonth = getMeLowestPrice(currentmonthWebElement); // Current Month
		String lowestpriceForNextMonth = getMeLowestPrice(nextMonthWebElement); // Next Month
		compareTwoMonthsPrices(lowestpriceForCurrentMonth, lowestpriceForNextMonth);

	}

	private static String getMeLowestPrice(WebElement monthWebElement) {
		By PriceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");
		List<WebElement> currentmonthPricelist = monthWebElement.findElements(PriceLocator);

		int lowestprice = Integer.MAX_VALUE;
		WebElement priceElement = null;
		for (WebElement Price : currentmonthPricelist) {

			// Which is the Lowest Price!!
			// System.out.println(Price.getText());
			String priceamount = Price.getText();
			if (priceamount.length() > 0) {
				priceamount = priceamount.replace("₹", "").replace(",", "");
				// System.out.println(priceamount);

				// Find the Smallest price
				int priceint = Integer.parseInt(priceamount); // convert String to Integer
				if (priceint < lowestprice) {
					lowestprice = priceint;
					priceElement = Price;
				}
			}
		}

		// System.out.println(lowestprice);
		WebElement dateElement = priceElement.findElement(By.xpath(".//../.."));
		// System.out.println(dateElement.getAttribute("aria-label"));

		String result = dateElement.getAttribute("aria-label") + "--- Price is Rs" + lowestprice;
		return result;
	}

	public static WebElement selectTheMonthFromCalendar(int index, WebDriverWait wait) {
		// Calander Month Picker WebElement
		By calenderMonthsLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");

		// List <WebElement>
		// calenderMonthsWebElement=wd.findElements(calenderMonthsLocator); ------Non
		// Synchronized
		List<WebElement> calenderMonthsList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calenderMonthsLocator)); // Synchronized to
																									// avoid flaky tests

		WebElement monthCalanderWebElement = calenderMonthsList.get(index);
		return monthCalanderWebElement;
	}

	public static void compareTwoMonthsPrices(String current, String next) {

		int currentmonthRsindex = current.indexOf("Rs");
		int nextmonthRsindex = next.indexOf("Rs");

		String currentprice = current.substring(currentmonthRsindex + 2);
		String nextprice = next.substring(nextmonthRsindex + 2);

		int currentmonthprice = Integer.parseInt(currentprice);
		int nextmonthprice = Integer.parseInt(nextprice);

		if (currentmonthprice < nextmonthprice) {
			System.out.println("The Lowest price for two months is " + currentmonthprice);
		} else if (currentmonthprice == nextmonthprice) {
			System.out.println("Two Months Prices are same");
		} else {
			System.out.println("The Lowest price for two months is " + nextmonthprice);
		}

	}

}
