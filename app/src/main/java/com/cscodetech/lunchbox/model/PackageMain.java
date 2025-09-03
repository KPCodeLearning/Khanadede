package com.cscodetech.lunchbox.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PackageMain{

	@SerializedName("ResponseCode")
	private String responseCode;

	@SerializedName("ResponseMsg")
	private String responseMsg;

	@SerializedName("packagelist")
	private List<PackagelistItem> packagelist;

	@SerializedName("Result")
	private String result;

	public String getResponseCode(){
		return responseCode;
	}

	public String getResponseMsg(){
		return responseMsg;
	}

	public List<PackagelistItem> getPackagelist(){
		return packagelist;
	}

	public String getResult(){
		return result;
	}
}