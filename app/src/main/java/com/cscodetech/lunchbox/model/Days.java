package com.cscodetech.lunchbox.model;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class Days {
    @SerializedName("dname")
    @Expose
    private String dname;
    @SerializedName("isselect")
    @Expose
    private boolean isSelect;

    public Days(String dname, boolean isSelect) {
        this.dname = dname;
        this.isSelect = isSelect;
    }

    public String getDname() {
        return dname;
    }

    public void setDname(String dname) {
        this.dname = dname;
    }

    public boolean isSelect() {
        return isSelect;
    }

    public void setSelect(boolean select) {
        isSelect = select;
    }
}

