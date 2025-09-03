package com.cscodetech.lunchbox.model;

import com.google.gson.annotations.SerializedName;

public class DayListItem{

	@SerializedName("selectable")
	private boolean selectable;

	@SerializedName("dname")
	private String dname;

	public boolean isSelectable(){
		return selectable;
	}

	public String getDname(){
		return dname;
	}

	public void setSelectable(boolean selectable) {
		this.selectable = selectable;
	}

	public void setDname(String dname) {
		this.dname = dname;
	}
}