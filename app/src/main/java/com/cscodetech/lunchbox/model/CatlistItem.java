package com.cscodetech.lunchbox.model;

import com.google.gson.annotations.SerializedName;

public class CatlistItem{

	@SerializedName("cover_img")
	private String coverImg;

	@SerializedName("cat_img")
	private String catImg;

	@SerializedName("id")
	private String id;

	@SerializedName("title")
	private String title;

	public String getCatImg(){
		return catImg;
	}

	public String getId(){
		return id;
	}

	public String getTitle(){
		return title;
	}

	public String getCoverImg() {
		return coverImg;
	}

	public void setCoverImg(String coverImg) {
		this.coverImg = coverImg;
	}
}