package testCases;

import static io.restassured.RestAssured.given;


import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

public class UpdateAccount extends Authentication{
	
		String baseURI;
		String headerContentType;
		String updateAccountEndPOint;
		String allAccountEndPoint;
		String oneAccountEndPoint;
		Map<String, String> uploadAccountPayloadMap;

		public UpdateAccount()  {
			baseURI = getProperty("base_uri");
			headerContentType = getProperty("header_content_type");
			updateAccountEndPOint = getProperty("update_account_end_point");
			oneAccountEndPoint = getProperty("get_one_account_end_point");
			uploadAccountPayloadMap = new HashMap <String, String>();
			allAccountEndPoint = getProperty("get_all_account_end_point");

		}
		
		public Map<String, String> updateAccountBodyMap(){
			uploadAccountPayloadMap.put("account_id", "788");
			uploadAccountPayloadMap.put("account_name", "XYZTechFios");
			uploadAccountPayloadMap.put("account_number", "1234658");
			uploadAccountPayloadMap.put("description", "Test");
			uploadAccountPayloadMap.put("balance", "56.25");
			uploadAccountPayloadMap.put("contact_person", "xyz");
			
			return uploadAccountPayloadMap;
		}
		
		@Test (priority=1)
		public void createAccount() {
			
			Response response = 
					
					given()
					.baseUri(baseURI)
					.header("Content-Type", headerContentType)
					.header("Authorization", "Bearer " + authenticateBearerToken())
					.body(updateAccountBodyMap())
					.log().all().
					
				when()
					.put(updateAccountEndPOint).
					
				then()
					.log().all()
					.extract().response();
			
			int statusCode = response.getStatusCode();
			System.out.println("Status code" + statusCode);
			Assert.assertEquals(statusCode, 200, "Status codes are not matching");
			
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
			Assert.assertEquals(accountCreatedMessage, "Account updated successfully.");
		}
		
		@Test (priority=2)
		public void getOneAccount() {
			Response response=
					
					given()
						.baseUri(baseURI)
						.header("Content-Type", headerContentType)
						.header("Authorization", "Bearer "+ bearerToken)
						.queryParam("account_id", updateAccountBodyMap().get("account_id"))
						.log().all().
						
					when()
						.get(oneAccountEndPoint).
						
					then()
						.log().all()
						.extract().response();
			
			String responseBody = response.getBody().asString();
			System.out.println("responseBody:" + responseBody);
			
			JsonPath jp = new JsonPath(responseBody);
			String actualAccountName = jp.get("account_name");
			String actualAccount_number = jp.get("account_number");
			String actualDescription = jp.get("description");
			String actualBalance = jp.get("balance");
			String actualContact_person = jp.get("contact_person");
			
			String expectedAccountName=	updateAccountBodyMap().get("account_name");
			String expectedaccount_number = updateAccountBodyMap().get("account_number");
			String expectedDescription= updateAccountBodyMap().get("description");
			String expectedbalance = updateAccountBodyMap().get("balance");
			String expectedContactPerson = updateAccountBodyMap().get("contact_person");
	
			
			Assert.assertEquals(actualAccountName, expectedAccountName);
	}
	}

