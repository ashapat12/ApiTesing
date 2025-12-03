package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import static io.restassured.RestAssured.*;

import java.io.File;
import java.util.concurrent.TimeUnit;


public class CreateAccount extends Authentication {
	String baseURI;
	String createOneAccountEndPoint;
	String createAccountAuthFilePath;
	String headerContentType;
	String allAccountEndPoint;
	String firstAccountId;
	String oneAccountEndPoint;

	public CreateAccount() {
		baseURI = getProperty("base_uri");
		authEndPoint = getProperty("create_account_end_point");
		createAccountAuthFilePath = "src\\main\\java\\data\\oneAccountPayloda.json";
		headerContentType = getProperty("header_content_type");
		allAccountEndPoint = getProperty("get_all_account_end_point");		
		oneAccountEndPoint = getProperty("get_one_account_end_point");
		createOneAccountEndPoint = getProperty("create_account_end_point");

	}
	
	@Test (priority=1)
	public void createAccount() {
		Response response = 
				given()
				.baseUri(baseURI)
				.header("Content-Type", headerContentType)
				.header("Authorization","Bearer "+ authenticateBearerToken())
				//.header("Authorization", "Bearer " + generateBearerToken())
				.body(new File(createAccountAuthFilePath)).	
			when()
				.post(createOneAccountEndPoint).		
			then()
				.log().all()
				.extract().response();
		
		int statusCode = response.getStatusCode();
		System.out.println("Status code" + statusCode);
		Assert.assertEquals(statusCode, 201, "Status codes are not matching");
		
		responseTime = response.getTimeIn(TimeUnit.MILLISECONDS);
		System.out.println("response Time:"+ responseTime);
		Assert.assertEquals(validateResponseTime(), true);
		
		String actualHeaderContentType = response.getHeader("Content-Type");
		System.out.println("Response headder content type: " + actualHeaderContentType);
		Assert.assertEquals(actualHeaderContentType, headerContentType);
		
		String responseBody = response.getBody().asString();
		System.out.println("responseBody:" + responseBody);
		
		JsonPath jp = new JsonPath(responseBody);
		String accountCreatedMessage = jp.getString("message");
		Assert.assertEquals(accountCreatedMessage, "Account created successfully.");
	}
	
	@Test (priority=2)
	public void getAllAccount() {
		
		Response response=
				
		given()
			.baseUri(baseURI)
			.header("Content-Type", headerContentType)
			.header("Authorization","Bearer "+ authenticateBearerToken())
			.log().all().
			
		when()
			.get(allAccountEndPoint).
			
		then()
			.log().all()
			.extract().response();
		
		String responseBody = response.getBody().asString();
		System.out.println("responseBody:" + responseBody);
		
		JsonPath jp = new JsonPath(responseBody);
		firstAccountId = jp.get("records[0].account_id");
		System.out.println("First account ID:"+ firstAccountId);
	
	}
	
	@Test (priority=2)
	public void getOneAccount() {
		Response response=
				
				given()
					.baseUri(baseURI)
					.header("Content-Type", headerContentType)
					.header("Authorization","Bearer "+ authenticateBearerToken())
					.queryParam("account_id", firstAccountId)
					.log().all().
					
				when()
					.get(oneAccountEndPoint).
					
				then()
					.log().all()
					.extract().response();
		
		String responseBody = response.getBody().asString();
		System.out.println("responseBody:" + responseBody);
		
		//this will read response body from readOneAccount
		JsonPath jp = new JsonPath(responseBody);
		String actualAccountName = jp.get("account_name");
		String actualDescription = jp.get("description");
		String actualBalance = jp.get("balance");
		String actualAccount_number = jp.get("account_number");
		String actualContact_person = jp.get("contact_person");
		
		//this will read the file path of expected account information from data file. 
		JsonPath jp2 = new JsonPath(new File("createAccountAuthFilePath"));
		String expectedAccountName = jp2.get("account_name");
		String expectedDescription = jp2.get("description");
		String expectedbalance = jp2.get("balance");
		String expectedaccount_number = jp2.get("account_number");
		String expectedcontact_person = jp2.get("contact_person");

		
		Assert.assertEquals(actualAccountName, expectedAccountName);
		Assert.assertEquals(actualDescription, expectedDescription);
		Assert.assertEquals(actualBalance, expectedbalance);
		Assert.assertEquals(actualAccount_number, expectedaccount_number);
		Assert.assertEquals(actualContact_person, expectedcontact_person);
}
}