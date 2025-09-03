package com.cscodetech.lunchbox.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class SubscribecatlistItem{

	@SerializedName("sub_name")
	private String subName;

	@SerializedName("sub_id")
	private String subId;

	@SerializedName("day_list")
	private List<DayListItem> dayList;

	public String getSubName(){
		return subName;
	}

	public String getSubId(){
		return subId;
	}

	public List<DayListItem> getDayList(){
		return dayList;
	}

	public void setSubName(String subName) {
		this.subName = subName;
	}

	public void setSubId(String subId) {
		this.subId = subId;
	}

	public void setDayList(List<DayListItem> dayList) {
		this.dayList = dayList;
	}
}