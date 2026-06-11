package com.newbee.mall.model.bean;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Category {
    @SerializedName("categoryId")
    private long categoryId;

    @SerializedName("categoryName")
    private String categoryName;

    @SerializedName("secondLevelCategoryVOS")
    private List<SecondLevelCategory> secondLevelCategoryVOS;

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public List<SecondLevelCategory> getSecondLevelCategoryVOS() {
        return secondLevelCategoryVOS;
    }

    public void setSecondLevelCategoryVOS(List<SecondLevelCategory> secondLevelCategoryVOS) {
        this.secondLevelCategoryVOS = secondLevelCategoryVOS;
    }

    public static class SecondLevelCategory {
        @SerializedName("categoryId")
        private long categoryId;

        @SerializedName("categoryName")
        private String categoryName;

        @SerializedName("thirdLevelCategoryVOS")
        private List<ThirdLevelCategory> thirdLevelCategoryVOS;

        public long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }

        public List<ThirdLevelCategory> getThirdLevelCategoryVOS() {
            return thirdLevelCategoryVOS;
        }

        public void setThirdLevelCategoryVOS(List<ThirdLevelCategory> thirdLevelCategoryVOS) {
            this.thirdLevelCategoryVOS = thirdLevelCategoryVOS;
        }
    }

    public static class ThirdLevelCategory {
        @SerializedName("categoryId")
        private long categoryId;

        @SerializedName("categoryName")
        private String categoryName;

        public long getCategoryId() {
            return categoryId;
        }

        public void setCategoryId(long categoryId) {
            this.categoryId = categoryId;
        }

        public String getCategoryName() {
            return categoryName;
        }

        public void setCategoryName(String categoryName) {
            this.categoryName = categoryName;
        }
    }
}
