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

public class YatraAutomationScript2 {

	public static void main(String[] args) throws InterruptedException {

		ChromeOptions cp = new ChromeOptions();
		cp.addArguments("--disable-notifications");
		WebDriver wd = new ChromeDriver(cp);
		WebDriverWait wait = new WebDriverWait(wd, Duration.ofSeconds(20));
		wd.get("https://www.yatra.com");
		wd.manage().window().maximize();
		closepopup(wait);
		clickonDepartreDate(wait);
		WebElement currentmonthWebElement = selectTheMonthFromCalendar(0, wait); // CurrentMonth
		WebElement nextMonthWebElement = selectTheMonthFromCalendar(1, wait); // NextMonth
		Thread.sleep(2000);
		String lowestpriceForCurrentMonth = getMeLowestPrice(currentmonthWebElement); // Current Month
		String lowestpriceForNextMonth = getMeLowestPrice(nextMonthWebElement); // Next Month
		compareTwoMonthsPrices(lowestpriceForCurrentMonth, lowestpriceForNextMonth);

	}

	private static void clickonDepartreDate(WebDriverWait wait) {
		By departureDateButtonLocator = By.xpath("//div[@aria-label=\"Departure Date inputbox\" and @role=\"button\"]");
		WebElement departureDateButton = wait
				.until(ExpectedConditions.elementToBeClickable(departureDateButtonLocator));
		departureDateButton.click();
	}

	private static void closepopup(WebDriverWait wait) {
		By popuplocator = By.xpath("//div[contains(@class,\"style_popup\")][1]");
		try {
			WebElement popup = wait.until(ExpectedConditions.visibilityOfElementLocated(popuplocator));
			WebElement crossbutton = popup.findElement(By.xpath(".//img[@alt=\"cross\"]"));
			crossbutton.click();
		} catch (Exception e) {

			System.out.println("Popup is not shown");
		}
	}

	private static String getMeLowestPrice(WebElement monthWebElement) {
		By PriceLocator = By.xpath(".//span[contains(@class,\"custom-day-content\")]");
		List<WebElement> currentmonthPricelist = monthWebElement.findElements(PriceLocator);
		int lowestprice = Integer.MAX_VALUE;
		WebElement priceElement = null;
		for (WebElement Price : currentmonthPricelist) {
			String priceamount = Price.getText();
			if (priceamount.length() > 0) {
				priceamount = priceamount.replace("₹", "").replace(",", "");
				int priceint = Integer.parseInt(priceamount);
				if (priceint < lowestprice) {
					lowestprice = priceint;
					priceElement = Price;
				}
			}
		}
		WebElement dateElement = priceElement.findElement(By.xpath(".//../.."));
		String result = dateElement.getAttribute("aria-label") + "--- Price is Rs" + lowestprice;
		return result;
	}

	public static WebElement selectTheMonthFromCalendar(int index, WebDriverWait wait) {
		By calenderMonthsLocator = By.xpath("//div[@class=\"react-datepicker__month-container\"]");
		List<WebElement> calenderMonthsList = wait
				.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(calenderMonthsLocator));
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
