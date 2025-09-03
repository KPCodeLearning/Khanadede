package com.cscodetech.lunchbox.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class PackagelistItem implements Parcelable {

	@SerializedName("price")
	private String price;

	@SerializedName("cdesc")
	private String cdesc;

	@SerializedName("kid")
	private String kid;

	@SerializedName("day_limit")
	private String dayLimit;

	@SerializedName("id")
	private String id;

	@SerializedName("title")
	private String title;

	@SerializedName("pack_img")
	private String packImg;

	@SerializedName("status")
	private String status;

	protected PackagelistItem(Parcel in) {
		price = in.readString();
		cdesc = in.readString();
		kid = in.readString();
		dayLimit = in.readString();
		id = in.readString();
		title = in.readString();
		packImg = in.readString();
		status = in.readString();
	}

	public static final Creator<PackagelistItem> CREATOR = new Creator<PackagelistItem>() {
		@Override
		public PackagelistItem createFromParcel(Parcel in) {
			return new PackagelistItem(in);
		}

		@Override
		public PackagelistItem[] newArray(int size) {
			return new PackagelistItem[size];
		}
	};

	public String getPrice(){
		return price;
	}

	public String getCdesc(){
		return cdesc;
	}

	public String getKid(){
		return kid;
	}

	public String getDayLimit(){
		return dayLimit;
	}

	public String getId(){
		return id;
	}

	public String getTitle(){
		return title;
	}

	public String getPackImg(){
		return packImg;
	}

	public String getStatus(){
		return status;
	}

	@Override
	public int describeContents() {
		return 0;
	}

	@Override
	public void writeToParcel(Parcel parcel, int i) {
		parcel.writeString(price);
		parcel.writeString(cdesc);
		parcel.writeString(kid);
		parcel.writeString(dayLimit);
		parcel.writeString(id);
		parcel.writeString(title);
		parcel.writeString(packImg);
		parcel.writeString(status);
	}
}