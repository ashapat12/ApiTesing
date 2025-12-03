package testCases;

import util.ConfigReader;


import static io.restassured.RestAssured.*;

import java.io.File;
import java.util.concurrent.TimeUnit;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;


public class Authentication extends ConfigReader {
	String baseURI;
	String authEndPoint;
	String authFilePath;
	String headerContentType;
	String responseBody;
	
	long responseTime;
	String authGetAllAccount;
	String bearerToken;

	//define above variables inside constructor
	public Authentication() {
		baseURI = getProperty("base_uri");
		authEndPoint = getProperty("auth_endpoint");
		authFilePath = "src\\main\\java\\data\\authPayload.json";
		headerContentType = getProperty("header_content_type");

	}
	
	public boolean validateResponseTime() {
		boolean withinRange = false;
		if (responseTime<=3000) {
			withinRange = true;
			System.out.println("Response time is within range.");
		}else {
			System.out.println("Response time is out of range");
		}
		return withinRange;
	}
	
//	@Test
	public String authenticateBearerToken() {

		Response response = //this variable will hold the response value from line 67 and Response is an interface

		given()
			.baseUri(baseURI)
			.header("Content-Type", headerContentType)
			.body(new File(authFilePath))
			//.relaxedHTTPSValidation();		//this will ignore any ssl certificate that's invalid or URL not secured
			.log().all().
			
		when()
			.post(authEndPoint).
		
		then()
			.log().all()
			.statusCode(201)
			.header("Content-Type", headerContentType)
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
		
		responseBody = response.getBody().asString();  //getBody() gives ResponsebodyDatatype and need to chage to string
		System.out.println("responseBody:" + responseBody);
		
		JsonPath jp = new JsonPath(responseBody);
		bearerToken = jp.getString("access_token");
		System.out.println("Bearer Token: "+ bearerToken);
		return bearerToken;
		
	} 
	
//	public String generateBearerToken() {
//		JsonPath jp = new JsonPath(responseBody);
//		bearerToken = jp.getString("access_token");
//		System.out.println("Bearer Token: "+ bearerToken);
//	
//		return bearerToken;
//
//}
}