package com.cscodetech.lunchbox.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ProductDataItem {

	@SerializedName("sub_id")
	@Expose
	private String subId;
	@SerializedName("subcat_title")
	@Expose
	private String subcatTitle;
	@SerializedName("Menuitem_Data")
	@Expose
	private List<MenuitemDataItem> menuitemData = null;

	public String getSubId() {
		return subId;
	}

	public void setSubId(String subId) {
		this.subId = subId;
	}

	public String getSubcatTitle() {
		return subcatTitle;
	}

	public void setSubcatTitle(String subcatTitle) {
		this.subcatTitle = subcatTitle;
	}

	public List<MenuitemDataItem> getMenuitemData() {
		return menuitemData;
	}

	public void setMenuitemData(List<MenuitemDataItem> menuitemData) {
		this.menuitemData = menuitemData;
	}

}
