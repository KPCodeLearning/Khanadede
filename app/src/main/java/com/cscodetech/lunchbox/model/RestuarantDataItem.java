package com.cscodetech.lunchbox.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;

public class RestuarantDataItem implements Parcelable {

	@SerializedName("rest_charge")
	private String restCharge;

	@SerializedName("rest_dcharge")
	private String restDcharge;

	@SerializedName("rest_costfortwo")
	private String restCostfortwo;

	@SerializedName("rest_distance")
	private String restDistance;

	@SerializedName("rest_id")
	private String restId;

	@SerializedName("rest_img")
	private String restImg;

	@SerializedName("rest_title")
	private String restTitle;

	@SerializedName("rest_rating")
	private String restRating;

	@SerializedName("rest_morder")
	private String restMorder;

	@SerializedName("rest_sdesc")
	private String restSdesc;

	@SerializedName("rest_deliverytime")
	private String restDeliverytime;

	@SerializedName("rest_is_veg")
	private int restIsVeg;

	@SerializedName("rest_full_address")
	private String restFullAddress;

	@SerializedName("cou_title")
	private String couTitle;

	@SerializedName("cou_subtitle")
	private String couSubtitle;

	@SerializedName("rest_landmark")
	private String restLandmark;

	@SerializedName("IS_FAVOURITE")
	private int isfavourite;

	@SerializedName("rest_licence")
	private String restLicence;

	@SerializedName("rest_is_open")
	private int restIsopen;


	@SerializedName("rest_mobile")
	private String mobile;

	@SerializedName("rest_lats")
	private String restLats;

	@SerializedName("rest_longs")
	private String restLongs;

	@SerializedName("rest_dzone_id")
	private String restDzoneId;

	@SerializedName("rest_cover_img")
	private String restCoverImg;

	@SerializedName("rest_subscribe")
	private int restSubscribe;

	protected RestuarantDataItem(Parcel in) {
		restCharge = in.readString();
		restDcharge = in.readString();
		restCostfortwo = in.readString();
		restDistance = in.readString();
		restId = in.readString();
		restImg = in.readString();
		restTitle = in.readString();
		restRating = in.readString();
		restMorder = in.readString();
		restSdesc = in.readString();
		restDeliverytime = in.readString();
		restIsVeg = in.readInt();
		restFullAddress = in.readString();
		couTitle = in.readString();
		couSubtitle = in.readString();
		restLandmark = in.readString();
		isfavourite = in.readInt();
		restLicence = in.readString();
		restIsopen = in.readInt();
		mobile = in.readString();
		restLats = in.readString();
		restLongs = in.readString();
		restDzoneId = in.readString();
		restCoverImg = in.readString();
		restSubscribe = in.readInt();
	}

	public static final Creator<RestuarantDataItem> CREATOR = new Creator<RestuarantDataItem>() {
		@Override
		public RestuarantDataItem createFromParcel(Parcel in) {
			return new RestuarantDataItem(in);
		}

		@Override
		public RestuarantDataItem[] newArray(int size) {
			return new RestuarantDataItem[size];
		}
	};

	public String getRestCharge(){
		return restCharge;
	}

	public String getRestDcharge(){
		return restDcharge;
	}

	public String getRestCostfortwo(){
		return restCostfortwo;
	}

	public String getRestDistance(){
		return restDistance;
	}

	public String getRestId(){
		return restId;
	}

	public String getRestImg(){
		return restImg;
	}

	public String getRestTitle(){
		return restTitle;
	}

	public String getRestRating(){
		return restRating;
	}

	public String getRestMorder(){
		return restMorder;
	}

	public String getRestSdesc(){
		return restSdesc;
	}

	public String getRestDeliverytime(){
		return restDeliverytime;
	}

	public int getRestIsVeg(){
		return restIsVeg;
	}

	public String getRestFullAddress(){
		return restFullAddress;
	}

	public String getCouTitle() {
		return couTitle;
	}

	public void setCouTitle(String couTitle) {
		this.couTitle = couTitle;
	}

	public String getCouSubtitle() {
		return couSubtitle;
	}

	public void setCouSubtitle(String couSubtitle) {
		this.couSubtitle = couSubtitle;
	}

	public String getRestLandmark() {
		return restLandmark;
	}

	public void setRestLandmark(String restLandmark) {
		this.restLandmark = restLandmark;
	}

	public String getRestLicence() {
		return restLicence;
	}

	public void setRestLicence(String restLicence) {
		this.restLicence = restLicence;
	}

	public int getIsfavourite() {
		return isfavourite;
	}

	public void setIsfavourite(int isfavourite) {
		this.isfavourite = isfavourite;
	}

	public int getRestIsopen() {
		return restIsopen;
	}

	public void setRestIsopen(int restIsopen) {
		this.restIsopen = restIsopen;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getRestLats() {
		return restLats;
	}

	public void setRestLats(String restLats) {
		this.restLats = restLats;
	}

	public String getRestLongs() {
		return restLongs;
	}

	public void setRestLongs(String restLongs) {
		this.restLongs = restLongs;
	}

	public String getRestDzoneId() {
		return restDzoneId;
	}

	public void setRestDzoneId(String restDzoneId) {
		this.restDzoneId = restDzoneId;
	}

	public String getRestCoverImg() {
		return restCoverImg;
	}

	public int getRestSubscribe() {
		return restSubscribe;
	}

	@Override
	public int describeContents() {
		return 0;
	}

	@Override
	public void writeToParcel(Parcel parcel, int i) {
		parcel.writeString(restCharge);
		parcel.writeString(restDcharge);
		parcel.writeString(restCostfortwo);
		parcel.writeString(restDistance);
		parcel.writeString(restId);
		parcel.writeString(restImg);
		parcel.writeString(restTitle);
		parcel.writeString(restRating);
		parcel.writeString(restMorder);
		parcel.writeString(restSdesc);
		parcel.writeString(restDeliverytime);
		parcel.writeInt(restIsVeg);
		parcel.writeString(restFullAddress);
		parcel.writeString(couTitle);
		parcel.writeString(couSubtitle);
		parcel.writeString(restLandmark);
		parcel.writeInt(isfavourite);
		parcel.writeString(restLicence);
		parcel.writeInt(restIsopen);
		parcel.writeString(mobile);
		parcel.writeString(restLats);
		parcel.writeString(restLongs);
		parcel.writeString(restDzoneId);
		parcel.writeString(restCoverImg);
		parcel.writeInt(restSubscribe);
	}
}