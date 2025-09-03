package com.cscodetech.lunchbox.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Subscribe{

	@SerializedName("subscribecatlist")
	private List<SubscribecatlistItem> subscribecatlist;

	@SerializedName("ResponseCode")
	private String responseCode;

	@SerializedName("ResponseMsg")
	private String responseMsg;

	@SerializedName("Result")
	private String result;

	public List<SubscribecatlistItem> getSubscribecatlist(){
		return subscribecatlist;
	}

	public String getResponseCode(){
		return responseCode;
	}

	public String getResponseMsg(){
		return responseMsg;
	}

	public String getResult(){
		return result;
	}
}