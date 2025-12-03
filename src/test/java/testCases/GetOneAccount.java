package testCases;

import static io.restassured.RestAssured.given;


import org.apache.http.auth.AuthOption;
import org.testng.Assert;
import org.testng.annotations.Test;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

public class GetOneAccount extends Authentication {
	String baseURI;
	String oneAccountEndPoint;
	String headerContentType;
	long responseTime;


	public GetOneAccount() {
		baseURI = getProperty("base_uri");
		oneAccountEndPoint = getProperty("get_one_account_end_point");
		headerContentType = getProperty("header_content_type");
	}
	
	@Test
	public void getOneAccount() {
		Response response=
				
				given()
					.baseUri(baseURI)
					.header("Content-Type", headerContentType)
					.header("Authorization","Bearer "+ authenticateBearerToken())
				//	.header("Authorization", "Bearer " + generateBearerToken())
					.queryParam("account_id", "788")
					.log().all().
					
					
				when()
					.get(oneAccountEndPoint).
					
				then()
					.log().all()
					.extract().response();
		
		String responseBody = response.getBody().asString();
		System.out.println("responseBody:" + responseBody);
		
		JsonPath jp = new JsonPath(responseBody);
		//int actualId = jp.getInt("account_id"); 
		String actualAccountName = jp.get("account_name");
		System.out.println("NAME" + actualAccountName);
		String actualDescription = jp.get("description");
		String actualBalance = jp.get("balance");
		String actualAccount_number = jp.get("account_number");
		String actualContact_person = jp.get("contact_person");
		
		Assert.assertEquals(actualAccountName, "Tech Fios ABP");
}
}